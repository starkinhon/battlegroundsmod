// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+V, Tempestade do Bansho Ten'in (preview SCENES.tempestade, in place of Naraka and Animal). He pulls the ground,
// the walls and whoever is near (radius 3 to 12 in 1.75 s) into an orbit round him; at 2.6 s a Shinra Tensei lets it all
// go: the blocks become shrapnel in every direction (30 blocks, 7% of a life, houses broken) and the foes held in the
// orbit are thrown. Not blockable; a gravity technique.
public final class Tempestade {
    static final double PULL = 12, SHRAPNEL = 30;
    static final int RELEASE = 52, GROW = 35;

    private Tempestade() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        if (Pain.gravityLocked(caster)) {
            return Pain.gravityNo(caster);
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, RELEASE + 6);
        SubCommon.pose(caster, "pain.tempestade");
        Pain.eyes(level, caster, 1.1f, RELEASE + 20);
        Vec3 o = caster.position().add(0, 1.2, 0);
        int ground = Ruin.ground(level, Mth.floor(o.x), Mth.floor(o.z));
        SubNet.send(level, PnNet.STORM, caster.getId(), o, Vec3.ZERO, 0, (float) PULL, RELEASE);
        SubCommon.sound(level, o, SoundEvents.ELYTRA_FLYING, 2f, 0.5f);
        Pain.lockGravity(caster, RELEASE);
        PnCarve.bowl(level, o.x, o.z, PULL, 3, GROW, 3, 2.2, 1.6, ground, null);
        Set<Integer> caught = new HashSet<>();
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                SubNet.send(level, PnNet.STORM, caster.getId(), o, Vec3.ZERO, 2, 0, 0);
                return true;
            }
            if (age < RELEASE) {
                double R = 3 + (PULL - 3) * (1 - Math.pow(1 - Math.min(1, age / (double) GROW), 1.6));
                if (age % 2 == 0) {
                    SubNet.send(level, PnNet.PULL, caster.getId(), new Vec3(o.x, ground, o.z), o,
                            (float) (3 + (PULL - 3) * (1 - Math.pow(1 - Math.min(1, (age + 6) / (double) GROW), 1.6))), 3, 2);
                }
                for (LivingEntity t : Combat.inRadius(level, o, R, caster)) {
                    if (caught.add(t.getId())) {
                        int idx = caught.size();
                        double a0 = idx * 2.1, rr = 4.5 + idx % 3;
                        int start = age;
                        Freeze.hold(t, RELEASE - age, a -> {
                            double ang = a0 + (start + a) * 0.12;
                            return o.add(Math.cos(ang) * rr, 0.5 + Math.sin((start + a) * 0.2) * 0.6, Math.sin(ang) * rr);
                        });
                        Combat.hurt(caster, t, Pain.frac(0.02));
                    }
                }
                if (age % 10 == 0) {
                    SubCommon.sound(level, o, SoundEvents.GRAVEL_BREAK, 1.6f, 0.6f);
                }
                return false;
            }
            Pain.hit(level, o, true);
            SubNet.send(level, PnNet.STORM, caster.getId(), o, Vec3.ZERO, 1, (float) SHRAPNEL, 0);
            SubCommon.sound(level, o, SoundEvents.GENERIC_EXPLODE.value(), 4f, 0.6f);
            SubCommon.sound(level, o, SoundEvents.WARDEN_SONIC_BOOM, 3f, 0.7f);
            Pain.Shell opt = new Pain.Shell();
            opt.damageIn = Pain.frac(0.07);
            opt.damageOut = Pain.frac(0.04);
            opt.foePow = 2.4;
            opt.foeUp = 0.6;
            opt.style = 3;
            opt.keep = 0.35;
            Pain.shinra(caster, level, o, SHRAPNEL, 14, opt);
            return true;
        });
        return true;
    }
}
