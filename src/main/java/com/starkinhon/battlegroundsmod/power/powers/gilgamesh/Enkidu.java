// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// X, Enkidu, the Chains of Heaven (preview SCENES.enkidu). Seven portals open round the target, one in the ground, and out of
// each comes a chain, link by link. They arrive slack, wind round the body and pull tight at 1 s: it is lifted 2.9 blocks and
// held 1.5 s; then they pull it head first into the ground (crater 5.5). Until they pull tight the target can still walk out
// of them. 4% + 13% of a life. A guard or a parry breaks the grab.
// The boss's, when he is angry, open once more round whoever got out of the first ones (planChase).
public final class Enkidu {
    private static final int TIGHT = 20, PULL = 52, SLAM = 57, BACK = 72;
    private static final double RANGE = 32, LIFT = 2.9;

    private static final Set<Integer> CHASE = new HashSet<>();

    private Enkidu() {
    }

    static void resetStatics() {
        CHASE.clear();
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
        SubCommon.busy(caster, SLAM + 14);
        SubCommon.pose(caster, "gilgamesh.enkidu");
        Vec3 foot = SubCommon.ground(level, t.position());
        GgNet.send(level, GgNet.ENKIDU, t.getId(), foot);
        Gilgamesh.sound(level, foot.add(0, 2, 0), ModSounds.GILGAMESH_X_CORRENTES, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3[] at = {null, null};
        Runnable[] free = {null};
        Tasks.add(age -> {
            boolean gone = !t.isAlive() || t.isRemoved() || t.level() != level;
            if (gone || guard.broken() && age < SLAM) {
                if (free[0] != null) {
                    free[0].run();
                }
                back(level, t, foot);
                return true;
            }
            if (age == TIGHT) {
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
                Stun.apply(t, SLAM - TIGHT + 25);
                free[0] = Freeze.hold(t, SLAM - TIGHT, a -> {
                    double up = a < PULL - TIGHT ? LIFT * (1 - Math.pow(1 - Math.min(1, a / 7.0), 2.6))
                            : LIFT * (1 - Math.pow(Math.min(1, (a - (PULL - TIGHT) + 1) / 4.5), 2.2));
                    return new Vec3(at[0].x, Math.max(at[1].y, at[0].y - Math.max(0, a - (PULL - TIGHT)) * 3) + up, at[0].z);
                });
                Gilgamesh.hitstop(t, 2);
                Gilgamesh.hitstop(caster, 2);
                Gilgamesh.hitFx(level, c, true);
                GgNet.dust(level, c, GgNet.BALL, 26, GgNet.GOLDS, 7, .16, .7, 1, 0, -5);
                // the pull at PULL is in it too
                Gilgamesh.sound(level, c, ModSounds.GILGAMESH_X_ESTICA, 1);
            }
            if (age > TIGHT && age < PULL && age % 2 == 0) {
                GgNet.dust(level, Combat.center(t), GgNet.SPRAY, 1, GgNet.GOLD, 1, .12, .5, 1, .6, .4);
            }
            if (age == SLAM) {
                if (free[0] != null) {
                    free[0].run();
                }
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
            if (age == BACK) {
                back(level, t, foot);
                return true;
            }
            return false;
        });
    }

    // The chains go back into the portals.
    private static void back(ServerLevel level, LivingEntity t, Vec3 foot) {
        GgNet.send(level, GgNet.ENKIDU_BACK, t.getId(), foot);
        Gilgamesh.loose(level, foot.add(0, 2, 0), ModSounds.GILGAMESH_X_VOLTA, 1);
    }
}
