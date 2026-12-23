// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Z, Shinra Tensei (preview SCENES.shinra). 0.5 s of the ring on the ground closing in, then a shell from his chest to
// radius 24 in 0.55 s: everyone thrown out (12% of a life up close, 5% at the edge, stunned 1.25 s), the houses in it
// torn, and a crater of 12 with a pillar under his feet.
// With Bansho Ten'in holding someone (the combo): the shell comes out of the hand, small and fast, and the one held flies
// 58 blocks a second the way he faces, through whatever house is there (Hurl breaks the path).
public final class Shinra {
    static final int WINDUP = 10;

    private Shinra() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity held = Bansho.held(caster);
        if (held == null && Pain.gravityLocked(caster)) {
            return Pain.gravityNo(caster);
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        if (held != null) {
            return combo(caster, level, held);
        }
        SubCommon.busy(caster, WINDUP + 16);
        SubCommon.pose(caster, "pain.shinra");
        Pain.eyes(level, caster, 1f, 40);
        Vec3 feet = caster.position();
        SubNet.send(level, PnNet.RING, caster.getId(), feet, Vec3.ZERO, 9, WINDUP, 1);
        SubCommon.sound(level, feet, SoundEvents.BEACON_POWER_SELECT, 1.4f, 0.5f);
        Pain.lockGravity(caster, WINDUP);
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                return true;
            }
            if (age < WINDUP) {
                return false;
            }
            Vec3 o = caster.position().add(0, 1.2, 0);
            Pain.hit(level, o, true);
            SubCommon.sound(level, o, SoundEvents.GENERIC_EXPLODE.value(), 3f, 0.5f);
            SubCommon.sound(level, o, SoundEvents.WARDEN_SONIC_BOOM, 2.5f, 0.6f);
            Pain.Shell opt = new Pain.Shell();
            opt.keep = 0.45;
            Pain.shinra(caster, level, o, 24, 11, opt);
            Vec3 f = caster.position();
            PnCarve.bowl(level, f.x, f.z, 12, 4, 6, 0, 1.6, (pos, s, u) -> {
                if (SubCommon.RANDOM.nextFloat() < 0.4f) {
                    double dx = pos.getX() + 0.5 - f.x, dz = pos.getZ() + 0.5 - f.z, L = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
                    double pw = 1.1 * (0.6 + SubCommon.RANDOM.nextDouble() * 0.6);
                    BlocosVoando.launch(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s,
                            new Vec3(dx / L * pw, 0.35 + SubCommon.RANDOM.nextDouble() * 0.4, dz / L * pw));
                }
            });
            return true;
        });
        return true;
    }

    // X then Z: out of the hand, the held one flies through the house.
    private static boolean combo(LivingEntity caster, ServerLevel level, LivingEntity held) {
        SubCommon.busy(caster, 20);
        SubCommon.pose(caster, "pain.shinra_combo");
        Bansho.release(caster);
        Vec3 dir = Combat.flatLook(caster);
        Vec3 o = Combat.handPos(caster).add(dir.scale(0.4));
        Pain.hit(level, o, true);
        SubCommon.sound(level, o, SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.7f);
        SubCommon.sound(level, o, SoundEvents.WARDEN_SONIC_BOOM, 2f, 0.8f);
        SubNet.send(level, PnNet.SHELL, caster.getId(), o, dir, 6.5f, 6, 0);
        Combat.hurt(caster, held, Pain.frac(0.15));
        Combat.push(held, dir, 2.9, 0.25);
        Stun.apply(held, 30);
        Pain.lockGravity(caster, 0);
        Vec3 f = caster.position().add(dir.scale(4.5));
        PnCarve.bowl(level, f.x, f.z, 5.5, 2, 4, 0, 0, (pos, s, u) -> {
            if (SubCommon.RANDOM.nextFloat() < 0.8f) {
                BlocosVoando.launch(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s,
                        dir.scale(0.6 + SubCommon.RANDOM.nextDouble() * 0.5).add(0, 0.3 + SubCommon.RANDOM.nextDouble() * 0.3, 0));
            }
        });
        return true;
    }
}
