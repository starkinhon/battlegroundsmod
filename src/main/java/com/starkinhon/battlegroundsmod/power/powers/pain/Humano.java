// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+X, Human Path (preview SCENES.humano, v5). First the warning: a glowing outline on his body for 0.7 s (the target
// sees it and can guard). Then he dashes up to 7 blocks and grabs the head: with a guard up he is stunned 1.5 s and nothing
// happens; otherwise the soul is pulled out over 1 s into his hand and the target has no techniques for 10 s (only dash,
// combo, Barragem and the strong blow: pullSoul). 7% of a life. The soul goes back on its own.
public final class Humano {
    static final int WARN = 14, DASH = 6, PULLING = 21, SOUL = 200, BLOCKED_STUN = 30;
    static final double REACH = 7;

    private Humano() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimed(caster, REACH + 2);
        if (target == null) {
            return Pain.no(caster, "humano_sem_alvo", (int) (REACH + 2));
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, WARN + DASH + PULLING);
        SubCommon.pose(caster, "pain.humano");
        Pain.eyes(level, caster, 1.2f, WARN + DASH + PULLING);
        SubNet.send(level, PnNet.HULL, caster.getId(), caster.position(), Vec3.ZERO, WARN + 3, 0, 1);
        SubCommon.sound(level, caster.position(), SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 1.6f, 0.7f);
        boolean[] grabbed = {false};
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts || !target.isAlive()) {
                return true;
            }
            if (age < WARN) {
                return false;
            }
            if (age < WARN + DASH) {
                Vec3 to = target.position().subtract(caster.position());
                Vec3 flat = new Vec3(to.x, 0, to.z);
                double d = flat.length();
                if (d > 1.3) {
                    Glide.towards(caster, target.position().subtract(flat.normalize().scale(1.1)), Math.min(1.4, d / 2));
                }
                return false;
            }
            if (age == WARN + DASH) {
                if (caster.distanceTo(target) > 2.6) {
                    return true;
                }
                if (Defense.check(target, caster) != Defense.Result.NONE) {
                    // guarded: he is the one left open
                    Pain.hit(level, Combat.center(target), false);
                    SubCommon.sound(level, target.position(), SoundEvents.SHIELD_BLOCK, 1.6f, 0.6f);
                    Stun.apply(caster, BLOCKED_STUN, true);
                    return true;
                }
                grabbed[0] = true;
                Pain.hit(level, target.getEyePosition(), true);
                Combat.hurt(caster, target, Pain.frac(0.07));
                Freeze.hold(target, PULLING);
                SubNet.send(level, PnNet.SOUL, caster.getId(), target.getEyePosition(), Vec3.ZERO, PULLING, target.getId(), 0);
                SubCommon.sound(level, target.position(), SoundEvents.SOUL_ESCAPE.value(), 2f, 0.5f);
                SubCommon.sound(level, target.position(), SoundEvents.WITHER_HURT, 1.2f, 0.6f);
                return false;
            }
            if (age >= WARN + DASH + PULLING) {
                pullSoul(target);
                SubNet.send(level, PnNet.SOUL, caster.getId(), target.getEyePosition(), Vec3.ZERO, SOUL, target.getId(), 1);
                SubCommon.sound(level, target.position(), SoundEvents.SOUL_ESCAPE.value(), 2f, 0.4f);
                Tasks.add(a2 -> {
                    if (a2 < SOUL) {
                        return !target.isAlive();
                    }
                    SubNet.send(level, PnNet.SOUL, caster.getId(), target.getEyePosition(), Vec3.ZERO, 0, target.getId(), 2);
                    SubCommon.sound(level, target.position(), SoundEvents.SOUL_ESCAPE.value(), 1.5f, 1.2f);
                    return true;
                });
                return true;
            }
            return false;
        });
        return true;
    }

    // No soul: every technique key waits SOUL ticks; the punches, Forte, Barragem and the dash attack stay (Stark: "só dash,
    // combo, barragem e forte"). PowerLogic.seal would lock those too.
    private static void pullSoul(LivingEntity target) {
        PowerData data = target.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        for (int i = 0; i < data.cooldowns.length; i++) {
            if (!PowerLogic.isBaseAttack(i)) {
                data.cooldowns[i] = Math.max(data.cooldowns[i], SOUL);
            }
        }
        PowerLogic.interrupt(target);
        if (target instanceof net.minecraft.server.level.ServerPlayer player) {
            // the HUD shows the keys waiting right away (a player's Pain on another player, Stark 2026-12-23)
            PowerLogic.sync(player);
            SubCommon.warn(player, "pain.alma_arrancada", Pain.secs(SOUL));
        }
    }
}
