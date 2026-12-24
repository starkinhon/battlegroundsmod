// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// C, Hastes de Chakra (preview SCENES.hastes). Three black rods out of the sleeve, thrown at 0.38, 0.62 and 0.86 s at
// 60 blocks a second, each at the next foe in front (the aimed one again when there are fewer). Stuck: 5% of a life,
// held in place 1.5 s (renewed, not added) and 5% of the stamina gone per rod (the rods cut the chakra). Blockable: a
// guard bounces it off. A rod that misses stays stuck in the ground 10 s.
public final class Hastes {
    static final double RANGE = 30, SPEED = 3.0;
    static final int[] THROWS = {8, 12, 17};
    static final int PIN = 30, STUCK = 200, FLIGHT_MAX = 14;
    // Where on the body each rod goes (side, up), so three rods in one target stay three (test 2026-12-05: they all hit
    // the chest from the same angle and drew as one).
    static final double[][] SPOTS = {{0, 0.25}, {0.28, 0.6}, {-0.26, -0.15}};

    private Hastes() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity first = SubCommon.aimed(caster, RANGE);
        List<LivingEntity> targets = new ArrayList<>();
        if (first != null) {
            targets.add(first);
        }
        for (LivingEntity e : Combat.inCone(caster, RANGE, 0.6)) {
            if (targets.size() < 3 && !targets.contains(e)) {
                targets.add(e);
            }
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, 26);
        SubCommon.pose(caster, "pain.hastes");
        Pain.eyes(level, caster, 0.9f, 30);
        MoveSound.own(level, caster.position(), ModSounds.PAIN_HASTE_TIRA);
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                return true;
            }
            for (int i = 0; i < THROWS.length; i++) {
                if (age == THROWS[i]) {
                    LivingEntity t = targets.isEmpty() ? null : targets.get(Math.min(i, targets.size() - 1));
                    if (t == null && targets.size() > 0) {
                        t = targets.get(0);
                    }
                    Vec3 from = Combat.handPos(caster);
                    Vec3 look = caster.getLookAngle();
                    Vec3 side = new Vec3(-look.z, 0, look.x);
                    side = side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
                    Vec3 off = side.scale(SPOTS[i][0]).add(0, SPOTS[i][1], 0);
                    Vec3 to = t != null && t.isAlive() ? Combat.center(t).add(off) : from.add(look.scale(RANGE)).add(side.scale(SPOTS[i][0] * 4));
                    throwRod(caster, level, from, to, i, off);
                }
            }
            return age >= THROWS[THROWS.length - 1];
        });
        return true;
    }

    private static void throwRod(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 to, int n, Vec3 off) {
        Vec3 dir = to.subtract(from).normalize();
        int id = caster.getId() * 4 + n + 1_000_000;
        MoveSound.loose(level, from, ModSounds.PAIN_HASTE_LANCA, 1, MoveSound.vary());
        SubNet.send(level, PnNet.RING, caster.getId(), from.add(dir.scale(0.8)), to, 1.6f, 4, 0);
        Vec3[] at = {from};
        Tasks.add(age -> {
            Vec3 a = at[0], b = a.add(dir.scale(SPEED));
            // a foe on the way
            for (LivingEntity t : Combat.alongLine(level, a, b, 0.7, caster)) {
                Vec3 hitAt = Combat.center(t).add(off);
                if (Defense.check(t, caster) != Defense.Result.NONE) {
                    MoveSound.loose(level, hitAt, ModSounds.PAIN_DEFENDE, 1, MoveSound.vary());
                    SubNet.send(level, PnNet.ROD, id, hitAt, dir.scale(-1).add(0, 0.6, 0), 3, 0, 0);
                    return true;
                }
                Combat.hurt(caster, t, Pain.frac(0.05));
                Freeze.hold(t, PIN);
                Stamina.drain(t, 5);
                Pain.hit(level, hitAt, n == 2);
                MoveSound.loose(level, hitAt, ModSounds.PAIN_HASTE_CORPO, 1, MoveSound.vary());
                SubNet.send(level, PnNet.ROD, id, hitAt, dir, 1, t.getId(), PIN);
                return true;
            }
            // the ground (or a wall)
            var clip = level.clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
            if (clip.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                Vec3 p = clip.getLocation();
                MoveSound.loose(level, p, ModSounds.PAIN_HASTE_CHAO, 1, MoveSound.vary());
                SubNet.send(level, PnNet.ROD, id, p, dir, 2, 0, STUCK);
                return true;
            }
            at[0] = b;
            SubNet.send(level, PnNet.ROD, id, b, dir, 0, 0, 0);
            if (age >= FLIGHT_MAX) {
                SubNet.send(level, PnNet.ROD, id, b, dir, 3, 0, 0);
                return true;
            }
            return false;
        });
    }

}
