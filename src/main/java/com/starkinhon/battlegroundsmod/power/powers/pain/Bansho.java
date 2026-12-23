// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// X, Bansho Ten'in (preview SCENES.bansho). He aims (0.4 s, a ring in front of the target closing in), the target flies
// to a spot 1.55 in front of his hand in 0.38 s (eased in, the ground under the way torn up with it) and is held there
// 1 s. Z in that time is the combo (Shinra). Not blockable (it is force); counts as a gravity technique.
public final class Bansho {
    static final double RANGE = 26;
    static final int AIM = 8, PULL = 8, HOLD = 26, COOLDOWN = 400;

    private record Held(LivingEntity target, Runnable release, long until) {
    }

    private static final Map<Integer, Held> HELD = new HashMap<>();

    private Bansho() {
    }

    public static void resetStatics() {
        HELD.clear();
    }

    // Who Pain holds in his hand right now, or null.
    static LivingEntity held(LivingEntity caster) {
        Held h = HELD.get(caster.getId());
        if (h == null) {
            return null;
        }
        if (caster.level().getGameTime() > h.until || !h.target.isAlive()) {
            HELD.remove(caster.getId());
            return null;
        }
        return h.target;
    }

    public static boolean holding(LivingEntity caster) {
        return held(caster) != null;
    }

    static void release(LivingEntity caster) {
        Held h = HELD.remove(caster.getId());
        showCooldown(caster);
        if (h != null) {
            h.release.run();
            SubNet.send(Combat.level(caster), PnNet.PULL_ONE, caster.getId(), Combat.handPos(caster), Combat.center(h.target), 2, 0, 0);
        }
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        // pressed again with someone in the hand: pushed away (Stark 2026-12-05: "uma para puxar e a outra para repelir")
        LivingEntity inHand = held(caster);
        if (inHand != null) {
            return repel(caster, level, inHand);
        }
        if (Pain.gravityLocked(caster)) {
            return Pain.gravityNo(caster);
        }
        if (SubCommon.hasState(caster, "pain_bansho_cd")) {
            showCooldown(caster);
            return Pain.no(caster, "bansho_recarga", Pain.secs(SubCommon.remaining(caster, "pain_bansho_cd")));
        }
        LivingEntity target = SubCommon.aimed(caster, RANGE);
        if (target == null) {
            return Pain.no(caster, "bansho_sem_alvo", (int) RANGE);
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.setState(caster, "pain_bansho_cd", COOLDOWN);
        SubCommon.busy(caster, AIM + PULL + 4);
        SubCommon.pose(caster, "pain.bansho");
        Pain.eyes(level, caster, 1f, 40);
        SubNet.send(level, PnNet.RING, caster.getId(), Combat.center(target), Combat.center(caster), 3.5f, AIM, 1);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 1.2f, 0.6f);
        Pain.lockGravity(caster, AIM + PULL + HOLD);
        Vec3[] start = new Vec3[1];
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts || !target.isAlive()) {
                release(caster);
                return true;
            }
            if (age < AIM) {
                return false;
            }
            if (age == AIM) {
                start[0] = target.position();
                SubNet.send(level, PnNet.PULL_ONE, caster.getId(), Combat.handPos(caster), Combat.center(target), 0, PULL, 0);
                SubCommon.sound(level, target.position(), SoundEvents.ENDER_DRAGON_FLAP, 1.6f, 0.6f);
                Runnable rel = Freeze.holdLookFree(target, PULL + HOLD, a -> spot(caster, start[0], Math.min(1, a / (double) PULL)));
                HELD.put(caster.getId(), new Held(target, rel, level.getGameTime() + PULL + HOLD));
                Combat.hurt(caster, target, Pain.frac(0.03));
                return false;
            }
            if (age == AIM + PULL) {
                Pain.hit(level, Combat.handPos(caster), true);
                SubCommon.sound(level, caster.position(), SoundEvents.PLAYER_ATTACK_STRONG, 1.5f, 0.6f);
                SubNet.send(level, PnNet.PULL_ONE, caster.getId(), Combat.handPos(caster), Combat.center(target), 1, HOLD, 0);
            }
            if (held(caster) == null) {
                showCooldown(caster);
                return true;
            }
            if (age >= AIM + PULL + HOLD) {
                release(caster);
                return true;
            }
            return false;
        });
        return true;
    }

    // A player's X shows what is left of the 20 s once the hand is empty again (while holding, X is the push).
    private static void showCooldown(LivingEntity caster) {
        Pain.showCooldown(caster, 1, SubCommon.remaining(caster, "pain_bansho_cd"));
    }

    // The second press: a small Shinra out of the hand pushes the one held away (no house-breaking throw: that is Z's combo).
    private static boolean repel(LivingEntity caster, ServerLevel level, LivingEntity target) {
        release(caster);
        Vec3 dir = Combat.flatLook(caster);
        Vec3 o = Combat.handPos(caster).add(dir.scale(0.4));
        SubCommon.pose(caster, "pain.bansho_repele");
        Pain.hit(level, o, false);
        SubNet.send(level, PnNet.SHELL, caster.getId(), o, dir, 4f, 5, 0);
        SubCommon.sound(level, o, SoundEvents.WARDEN_SONIC_BOOM, 1.6f, 1.1f);
        Combat.hurt(caster, target, Pain.frac(0.06));
        Combat.push(target, dir, 1.7, 0.45);
        com.starkinhon.battlegroundsmod.combat.Stun.apply(target, 25);
        return true;
    }

    // Where the target is at share k of the pull: eased in towards the spot in front of his hand, a little arc up.
    private static Vec3 spot(LivingEntity caster, Vec3 from, double k) {
        Vec3 dir = Combat.flatLook(caster);
        Vec3 dest = caster.position().add(dir.scale(1.55)).add(0, 0.45, 0);
        double kk = Math.pow(k, 2.3);
        return from.lerp(dest, kk).add(0, Math.sin(k * Math.PI) * 1.2, 0);
    }
}
