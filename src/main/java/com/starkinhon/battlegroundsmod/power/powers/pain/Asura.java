// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+C, Asura Path (preview SCENES.asura). Two mechanical arms out of his back (an effect on his body, no mob, no
// model) and eight missiles, one every 0.11 s from 0.7 s, each curving up and down onto a spot round the target in 0.85 s
// with its mark on the ground 0.4 s before (so it can be run from). Each bursts in radius 3: 3.5% of a life, a small
// crater, walls broken. Not blockable (area). The arms go after 3.3 s.
public final class Asura {
    static final int N = 8, FIRST = 14, EVERY = 2, FLIGHT = 17, ARMS = 66;
    static final double RANGE = 34, BLAST = 3;

    private Asura() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimedLoose(caster, RANGE, 0.85, e -> true);
        Vec3 aim = target != null ? target.position() : SubCommon.aimPoint(caster, RANGE);
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, FIRST + N * EVERY);
        SubCommon.pose(caster, "pain.asura");
        Pain.eyes(level, caster, 0.9f, ARMS);
        SubNet.send(level, PnNet.ARMS, caster.getId(), caster.position(), Vec3.ZERO, ARMS, 0, 0);
        SubCommon.sound(level, caster.position(), SoundEvents.PISTON_EXTEND, 1.6f, 0.6f);
        SubCommon.sound(level, caster.position(), SoundEvents.IRON_GOLEM_REPAIR, 1.4f, 0.7f);
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                SubNet.send(level, PnNet.ARMS, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
                return true;
            }
            for (int i = 0; i < N; i++) {
                if (age == FIRST + i * EVERY) {
                    Vec3 base = target != null && target.isAlive() ? target.position() : aim;
                    double a = i * 2.4, r = i < 3 ? 0.4 * i : 1.5 + SubCommon.RANDOM.nextDouble() * 3;
                    Vec3 spot = base.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    spot = new Vec3(spot.x, Ruin.ground(level, Mth.floor(spot.x), Mth.floor(spot.z)) + 1, spot.z);
                    missile(caster, level, i, spot);
                }
            }
            return age >= FIRST + N * EVERY;
        });
        return true;
    }

    private static void missile(LivingEntity caster, ServerLevel level, int i, Vec3 spot) {
        Vec3 fwd = Combat.flatLook(caster);
        Vec3 side = new Vec3(-fwd.z, 0, fwd.x).scale(i % 2 == 0 ? 0.9 : -0.9);
        Vec3 s0 = caster.position().add(0, 2.1, 0).add(side).add(fwd.scale(-0.3));
        Vec3 c1 = s0.lerp(spot, 0.4).add(0, 9 + i % 3 * 2, 0);
        int id = caster.getId() * 16 + i + 2_000_000;
        SubNet.send(level, PnNet.MARK, id, spot, Vec3.ZERO, FLIGHT + 4, 0, 0);
        SubCommon.sound(level, s0, SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.4f, 0.7f + i * 0.04f);
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) FLIGHT);
            double kk = Math.pow(k, 1.4);
            Vec3 p = bez(s0, c1, spot.add(0, 0.3, 0), kk), nx = bez(s0, c1, spot.add(0, 0.3, 0), Math.min(1, kk + 0.02));
            if (k < 1) {
                SubNet.send(level, PnNet.MISSILE, id, p, nx.subtract(p), 0, 0, 0);
                return false;
            }
            SubNet.send(level, PnNet.MISSILE, id, spot, Vec3.ZERO, 1, 0, 0);
            Pain.hit(level, spot.add(0, 0.5, 0), false);
            SubCommon.sound(level, spot, SoundEvents.GENERIC_EXPLODE.value(), 2f, 1.0f);
            for (LivingEntity t : Combat.inRadius(level, spot.add(0, 0.8, 0), BLAST, caster)) {
                Combat.hurt(caster, t, Pain.frac(0.035));
                Combat.pushFrom(t, spot, 0.7, 0.5);
                Stun.apply(t, 10);
            }
            PnCarve.bowl(level, spot.x, spot.z, 2.6, 1.5, 2, 0, 0, (pos, s, u) -> Chibaku.fling(level, pos, s, spot, 0.8, 0.5f));
            Pain.Shell walls = new Pain.Shell();
            walls.damageIn = 0;
            walls.damageOut = 0;
            walls.foePow = 0;
            walls.foeUp = 0;
            walls.stun = 0;
            walls.style = -1;
            walls.keep = 0.3;
            walls.skip.add(caster.getId());
            Pain.shinraBlocks(level, spot.add(0, 1, 0), 2.8, walls);
            return true;
        });
    }

    static Vec3 bez(Vec3 a, Vec3 c, Vec3 b, double k) {
        return a.lerp(c, k).lerp(c.lerp(b, k), k);
    }
}
