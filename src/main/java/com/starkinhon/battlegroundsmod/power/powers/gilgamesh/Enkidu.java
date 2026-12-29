// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.SkillSwap;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// X, Enkidu, the Chains of Heaven (preview SCENES.enkidu). Seven portals open round the target, one in the ground, and out of
// each comes a chain, link by link. They arrive slack, wind round the body and pull tight at 1 s: it is lifted 2.9 blocks and
// stays bound for 3 s, and he is free to do something else with it hanging there. X again while it is bound (Stark 2026-12-28)
// and they pull it head first into the ground (crater 5.5); without it they let go and it drops, no slam. Until they pull tight
// the target can still walk out of them. 4%, and 13% of a life for the slam. A guard or a parry breaks the grab.
// The cooldown runs from the first X, so the second one is taken before tryUse looks at it (press).
// The boss does one or the other: the slam, or a technique on whoever is bound (mobPlan). His, when he is angry, open once more
// round whoever got out of the first ones (planChase).
public final class Enkidu {
    private static final int SLOT = 1;
    // TIGHT and BOUND: when they pull tight and for how long they hold. RISEN: from here on X slams. SLAM and BACK are counted
    // from that X. CAST: he is busy only until he has pulled them tight.
    private static final int TIGHT = 20, BOUND = 60, RISEN = 8, SLAM = 5, BACK = 20, CAST = 26;
    // The stun is given in short pieces while they hold, so whoever is let go early isn't left stunned.
    private static final int STUN = 25, STUN_EVERY = 5;
    private static final double RANGE = 32, LIFT = 2.9;
    // Someone carried this far from the chains by another move is out of them.
    private static final double TORN = 4;

    private static final class Bound {
        // the last tick it can be slammed (so one left behind by a cancelled task goes dark by itself)
        long until;
        boolean slam;
    }

    private static final Map<Integer, Bound> BOUNDS = new HashMap<>();
    private static final Set<Integer> CHASE = new HashSet<>();

    private Enkidu() {
    }

    static void resetStatics() {
        CHASE.clear();
        BOUNDS.clear();
    }

    public static void forget(LivingEntity caster) {
        CHASE.remove(caster.getId());
        BOUNDS.remove(caster.getId());
    }

    private static boolean able(LivingEntity caster) {
        PowerData data = caster.getData(ModAttachments.POWER);
        return caster.isAlive() && !caster.isSpectator() && data.busyTicks <= 0 && Stun.canAttack(caster) && !Freeze.isFrozen(caster)
                && !Defense.isGuarding(caster) && data.sealedUntil <= caster.level().getGameTime() && !(caster.getVehicle() instanceof Vimana);
    }

    private static Bound bound(LivingEntity caster) {
        Bound b = BOUNDS.get(caster.getId());
        return b != null && !b.slam && caster.level().getGameTime() <= b.until ? b : null;
    }

    // Someone hangs in the chains and X slams them (the HUD's "press again", power/PressAgain).
    public static boolean holding(LivingEntity caster) {
        return bound(caster) != null && able(caster);
    }

    // X again with someone bound. True: the press was for the chains (also when he can't right now).
    public static boolean press(ServerPlayer player, int slot) {
        Bound b = bound(player);
        if (b == null) {
            return false;
        }
        for (int key : SkillSwap.cooldownKeys(player, Gilgamesh.ID, SLOT)) {
            if (key == slot) {
                b.slam = able(player);
                return true;
            }
        }
        return false;
    }

    public static void planChase(LivingEntity caster) {
        CHASE.add(caster.getId());
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        boolean chase = CHASE.remove(caster.getId());
        // (a mob has no crosshair to keep on someone who runs sideways)
        LivingEntity t = caster instanceof Mob ? SubCommon.aimedLoose(caster, RANGE, .9, e -> true) : SubCommon.aimed(caster, RANGE);
        if (t == null) {
            return Gilgamesh.no(caster, "sem_alvo");
        }
        chain(caster, level, t, chase);
        return true;
    }

    private static void chain(LivingEntity caster, ServerLevel level, LivingEntity t, boolean chase) {
        SubCommon.busy(caster, CAST);
        SubCommon.pose(caster, "gilgamesh.enkidu");
        Vec3 foot = SubCommon.ground(level, t.position());
        GgNet.send(level, GgNet.ENKIDU, t.getId(), foot);
        Gilgamesh.sound(level, foot.add(0, 2, 0), ModSounds.GILGAMESH_X_CORRENTES, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Bound b = new Bound();
        Vec3[] at = {null, null};
        Runnable[] free = {null};
        // when the slam started, in ticks since they pulled tight
        int[] slam = {-1};
        int mob = caster instanceof Mob ? mobPlan() : -1;
        Tasks.add(age -> {
            int held = age - TIGHT;
            boolean gone = !t.isAlive() || t.isRemoved() || t.level() != level;
            boolean landed = slam[0] >= 0 && held >= slam[0] + SLAM;
            if (gone || guard.broken() && !landed) {
                drop(caster, b, free);
                back(level, t, foot);
                return true;
            }
            if (held == 0) {
                Vec3 now = t.position();
                boolean out = now.distanceTo(foot) > 5.5;
                if (out || Defense.blockGrab(t, caster)) {
                    back(level, t, foot);
                    if (out && chase && now.distanceTo(caster.position()) < RANGE + 12) {
                        chain(caster, level, t, false);
                    }
                    return true;
                }
                at[0] = now;
                at[1] = SubCommon.ground(level, now);
                Vec3 c = Combat.center(t);
                Combat.hurt(caster, t, Gilgamesh.frac(.04));
                Stun.apply(t, STUN);
                free[0] = Freeze.hold(t, BOUND + SLAM + 2, a -> {
                    int s = slam[0];
                    double up = s < 0 || a < s ? LIFT * (1 - Math.pow(1 - Math.min(1, a / 7.0), 2.6))
                            : LIFT * (1 - Math.pow(Math.min(1, (a - s + 1) / 4.5), 2.2));
                    return new Vec3(at[0].x, Math.max(at[1].y, at[0].y - (s < 0 ? 0 : Math.max(0, a - s)) * 3) + up, at[0].z);
                });
                Gilgamesh.hitstop(t, 2);
                Gilgamesh.hitstop(caster, 2);
                Gilgamesh.hitFx(level, c, true);
                GgNet.dust(level, c, GgNet.BALL, 26, GgNet.GOLDS, 7, .16, .7, 1, 0, -5);
                Gilgamesh.sound(level, c, ModSounds.GILGAMESH_X_ESTICA, 1);
                if (mob == SLAM_AT) {
                    // he waits for it instead of starting something else
                    SubCommon.busy(caster, SLAM_AT);
                }
            }
            if (held < 0) {
                return false;
            }
            if (slam[0] < 0) {
                if (held == RISEN) {
                    b.until = level.getGameTime() + BOUND - RISEN;
                    BOUNDS.put(caster.getId(), b);
                    SubCommon.warn(caster, "gilgamesh.enkidu_preso");
                }
                if (held > RISEN && t.position().distanceTo(at[0].add(0, LIFT, 0)) > TORN || held >= BOUND) {
                    drop(caster, b, free);
                    back(level, t, foot);
                    return true;
                }
                if (held > 0 && held % STUN_EVERY == 0) {
                    Stun.apply(t, Math.min(STUN, BOUND - held));
                }
                if (held % 2 == 0) {
                    GgNet.dust(level, Combat.center(t), GgNet.SPRAY, 1, GgNet.GOLD, 1, .12, .5, 1, .6, .4);
                }
                if (mob >= 0 && held >= mob && held > RISEN && (mob == SLAM_AT || !castSince(caster, held)) && Stun.canAttack(caster)) {
                    b.slam = true;
                }
                if (b.slam && held > RISEN) {
                    BOUNDS.remove(caster.getId(), b);
                    slam[0] = held;
                    SubCommon.busy(caster, SLAM + 14);
                    SubCommon.pose(caster, "gilgamesh.enkidu_chao");
                    Stun.apply(t, SLAM + STUN);
                    Gilgamesh.sound(level, Combat.center(t), ModSounds.GILGAMESH_X_PUXA, 1);
                }
                return false;
            }
            if (held == slam[0] + SLAM) {
                free[0].run();
                Vec3 c = at[1];
                t.teleportTo(c.x, c.y + .1, c.z);
                Combat.hurt(caster, t, Gilgamesh.frac(.13));
                Gilgamesh.hitstop(t, 3);
                Gilgamesh.hitstop(caster, 2);
                Gilgamesh.hitFx(level, c.add(0, .5, 0), true);
                Arsenal.crater(level, c.x, c.z, c.y, 5.5, 2.8, 3, 15, .4, 15, 0);
                RuinNet.dust(level, c, 6, 3, 52, 7, 0xA08A6C);
                RuinNet.ring(level, c, 16, 1.6, false, 22, 0xC9BBA5);
                GgNet.dust(level, c, GgNet.RING, 22, GgNet.LIGHT, 11, 2.2, 1.4, .5, 2.5, .4);
                for (LivingEntity e : Combat.inRadius(level, c, 5, caster)) {
                    if (e != t) {
                        Combat.hurt(caster, e, Gilgamesh.frac(.05));
                        Combat.pushFrom(e, c, .9, .5);
                    }
                }
                Gilgamesh.loose(level, c, ModSounds.GILGAMESH_X_CHAO, 1);
            }
            if (held >= slam[0] + BACK) {
                back(level, t, foot);
                return true;
            }
            return false;
        });
    }

    // When a mob slams, in ticks since they pulled tight: right away, or only near the end and only if it did nothing else with
    // whoever is bound (never both: the slam on top of the other technique would be one hit too many).
    private static final int SLAM_AT = 24, SLAM_LATE = 48;

    private static int mobPlan() {
        return SubCommon.RANDOM.nextBoolean() ? SLAM_AT : SLAM_LATE;
    }

    private static boolean castSince(LivingEntity caster, int held) {
        return caster.getData(ModAttachments.POWER).lastCastTime > caster.level().getGameTime() - held;
    }

    // Whoever is bound is let go.
    private static void drop(LivingEntity caster, Bound b, Runnable[] free) {
        BOUNDS.remove(caster.getId(), b);
        if (free[0] != null) {
            free[0].run();
        }
    }

    // The chains go back into the portals.
    private static void back(ServerLevel level, LivingEntity t, Vec3 foot) {
        GgNet.send(level, GgNet.ENKIDU_BACK, t.getId(), foot);
        Gilgamesh.loose(level, foot.add(0, 2, 0), ModSounds.GILGAMESH_X_VOLTA, 1);
    }
}
