// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// B, Terremoto das Trevas (preview SCENES.ult, v4): both fruits, as in Marineford. Arms up, a black hole opens HIGH over his
// head (Stark: twice as high, bigger, growing faster) and pulls ground and roofs into it. Two punches: the LEFT drives the
// darkness into the ground (black fissures run out 118 blocks), the RIGHT lets the tremor go: a seismic dome of light grows
// round him, cracks all over and BURSTS into glass, and the ground turns into an earth wave rolling out 120 blocks.
// 16% in the middle down to 6% at the edge, stunned 30 ticks, a crater of 15. Not blockable; the wave can be jumped.
// Cooldown 120 s.
public final class Terremoto {
    static final int CORE_ON = 4, DROP = 38, DARK_PUNCH = 44, LIGHT_PUNCH = 51, BURST = 60, WAVE = 88, DOME = 15;

    private Terremoto() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, BURST + 30);
        SubCommon.pose(caster, "barbanegra.terremoto");
        Vec3 o0 = caster.position();
        BarbaNegra.grade(level, o0, 0.75, 0, 5);
        MoveSound.own(level, o0, ModSounds.BARBANEGRA_TERREMOTO_BURACO);
        Vec3[] gp = {null};
        List<Vec3> domeCracks = new ArrayList<>();
        Tasks.add(age -> {
            boolean cut = !caster.isAlive() || data.interrupts != interrupts;
            if (cut && age < DARK_PUNCH) {
                SubNet.send(level, BnNet.CORE, caster.getId(), caster.position(), Vec3.ZERO, 0, 2, 0);
                BarbaNegra.grade(level, caster.position(), 0, 0, 10);
                return true;
            }
            Vec3 fw = Combat.flatLook(caster), rt = BarbaNegra.right(fw);
            if (age >= CORE_ON && age < DARK_PUNCH) {
                double tt = (age - CORE_ON) / 18.0;
                double R = 0.4 + 3.1 * (1 - Math.pow(1 - Math.min(1, tt), 2));
                Vec3 core = caster.position().add(0, 2.5 + 4.6, 0);
                if (age > DROP) {
                    double k = Math.min(1, (age - DROP) / 6.0);
                    Vec3 g = caster.position().add(fw.scale(2.2)).add(rt.scale(-0.8));
                    int gy = BarbaNegra.groundNatural(level, Mth.floor(g.x), Mth.floor(g.z));
                    core = core.lerp(new Vec3(g.x, gy + 1.5, g.z), k * k);
                    R *= 1 - 0.6 * k * k;
                }
                SubNet.send(level, BnNet.CORE, caster.getId(), core, Vec3.ZERO, (float) R, 2, 0);
                if (age % 4 == 0) {
                    BarbaNegra.screen(level, core, 0, 0.08 + 0.12 * Math.min(1, tt), 0);
                }
                if (age < DROP) {
                    pull(level, caster, core);
                }
                BarbaNegra.inkStream(level, 0, core.add(BarbaNegra.rr(-7, 7), BarbaNegra.rr(-3, 3), BarbaNegra.rr(-7, 7)), core, 3, 1.5, 18);
                return false;
            }
            if (age == DARK_PUNCH) {
                // the first punch: the left hand drives the darkness into the ground
                Vec3 g = caster.position().add(fw.scale(2.4));
                int gy = BarbaNegra.groundNatural(level, Mth.floor(g.x), Mth.floor(g.z));
                gp[0] = new Vec3(g.x, gy + 1, g.z);
                SubNet.send(level, BnNet.CORE, caster.getId(), gp[0], Vec3.ZERO, 0, 2, 0);
                BarbaNegra.screen(level, gp[0], 2, 1.4, 0);
                BarbaNegra.hitstop(caster, 2);
                BarbaNegra.darkHit(level, gp[0].add(0, 1, 0), true);
                SubNet.send(level, BnNet.INK, 0, gp[0].add(0, 1, 0), Vec3.ZERO, 90, 2.4f, 2.4f);
                MoveSound.loose(level, gp[0], ModSounds.BARBANEGRA_TERREMOTO_TREVAS);
                Ruin.bowl(level, gp[0].x, gp[0].z, 6, 4, 5, 0, Ruin.opts());
                BlocosVoando.crater(level, gp[0], 6, 18, 40);
                fissures(level, gp[0], 10, 10, 118, 98);
                return false;
            }
            if (age == LIGHT_PUNCH) {
                Vec3 g = gp[0];
                BarbaNegra.screen(level, g, 2, 1.6, 0.4);
                BarbaNegra.hitstop(caster, 2);
                BarbaNegra.halo(level, g.add(0, 2, 0), 3, 20, 8);
                MoveSound.loose(level, g, ModSounds.BARBANEGRA_TERREMOTO_LUZ);
                for (int i = 0; i < 16; i++) {
                    double a = SubCommon.RANDOM.nextDouble() * Math.PI * 2, e = BarbaNegra.rr(0.08, 1.15);
                    Vec3 n = new Vec3(Math.cos(a) * Math.cos(e), Math.sin(e) * 0.62, Math.sin(a) * Math.cos(e)).normalize();
                    domeCracks.add(n);
                    Tasks.later(4 + i / 3, () -> BarbaNegra.crack(level, g.add(n.scale(DOME)), n, BarbaNegra.rr(5, 8), 20));
                }
            }
            if (age >= LIGHT_PUNCH && age < BURST) {
                double k = Math.min(1, (age - LIGHT_PUNCH + 1) / 10.0);
                double r = 1 + (DOME - 1) * (1 - Math.pow(1 - k, 2.4));
                BarbaNegra.bubble(level, -caster.getId(), gp[0], r, 2.4 * Math.min(1, k * 4), 0.62);
                if (age % 3 == 0) {
                    BarbaNegra.screen(level, gp[0], 0, 0.4 + 0.5 * k, 0);
                }
                return false;
            }
            if (age == BURST) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                Vec3 g = gp[0];
                BarbaNegra.screen(level, g, 3, 2.3, 0.6);
                BarbaNegra.hitstop(caster, 4);
                for (Vec3 n : domeCracks) {
                    SubNet.send(level, BnNet.SHARDS, 0, g.add(n.scale(DOME)), BarbaNegra.flat(n), 8, 1.4f, 0);
                }
                BarbaNegra.disk(level, g, 40, 18);
                BarbaNegra.halo(level, g.add(0, 4, 0), 10, 50, 12);
                MoveSound.loose(level, g, ModSounds.BARBANEGRA_TERREMOTO_ESTOURA);
                Ruin.bowl(level, g.x, g.z, 15, 7, 9, 0, Ruin.opts());
                BlocosVoando.crater(level, g, 15, 22, 140);
                wave(level, caster, g);
            }
            if (age >= BURST && age < BURST + 14) {
                double k = (age - BURST + 1) / 14.0;
                double r = DOME + 30 * (1 - Math.pow(1 - k, 2));
                BarbaNegra.bubble(level, -caster.getId(), gp[0], k >= 1 ? 0 : r, 2.4 * (1 - Math.pow(k, 1.3)), 0.5);
            }
            if (age == BURST + 56) {
                BarbaNegra.grade(level, gp[0], 0.45, 0, 20);
            }
            if (age >= BURST + 150) {
                BarbaNegra.grade(level, gp[0], 0, 0, 40);
                return true;
            }
            return false;
        });
        return true;
    }

    // The black hole pulls the ground (4 columns a tick, 9 to 32 round him) and the roofs into itself (into the bag).
    private static void pull(ServerLevel level, LivingEntity caster, Vec3 core) {
        for (int j = 0; j < 4; j++) {
            double a = SubCommon.RANDOM.nextDouble() * Math.PI * 2, r = BarbaNegra.rr(9, 32);
            int x = Mth.floor(caster.getX() + Math.cos(a) * r), z = Mth.floor(caster.getZ() + Math.sin(a) * r);
            int g = BarbaNegra.groundNatural(level, x, z);
            BarbaNegra.eat(level, caster, new BlockPos(x, g, z), 0, 0, core, BarbaNegra.rr(-14, 14), 5, true);
        }
        if (SubCommon.RANDOM.nextFloat() < 0.5f) {
            double a = SubCommon.RANDOM.nextDouble() * Math.PI * 2, r = BarbaNegra.rr(4, 34);
            int x = Mth.floor(caster.getX() + Math.cos(a) * r), z = Mth.floor(caster.getZ() + Math.sin(a) * r);
            int top = Ruin.ground(level, x, z), g = BarbaNegra.groundNatural(level, x, z);
            if (top > g) {
                BarbaNegra.eat(level, caster, new BlockPos(x, top, z), 0, 0, core, BarbaNegra.rr(-12, 12), 6, true);
            }
        }
    }

    // Which way each fissure goes and how it bends: from the place itself, so the clients paint the darkness on the same lines.
    public static double[][] ways(Vec3 c, int n) {
        java.util.Random r = new java.util.Random(Mth.floor(c.x) * 341873128712L + Mth.floor(c.z) * 132897987541L);
        double[][] out = new double[n][];
        for (int i = 0; i < n; i++) {
            out[i] = new double[] {(i + (r.nextDouble() - 0.5) * 0.6) / n * Math.PI * 2, r.nextDouble() * 9};
        }
        return out;
    }

    // The preview's fissures(c, n, len, t0, dur, {w: 1.2, dep: 6, ink: true, r0, lin: true}): n cracks out of c, from r0 to
    // len at an even speed, w wide, dep deep, black stains of darkness along them; what stands on them flies up.
    static void fissures(ServerLevel level, Vec3 c, int n, double r0, double len, int dur) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        double[] ang = new double[n], ph = new double[n], done = new double[n];
        double[][] way = ways(c, n);
        for (int i = 0; i < n; i++) {
            ang[i] = way[i][0];
            ph[i] = way[i][1];
            done[i] = r0;
        }
        int base = BarbaNegra.groundNatural(level, Mth.floor(c.x), Mth.floor(c.z));
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) dur);
            double reach = r0 + (len - r0) * k;
            for (int i = 0; i < n; i++) {
                for (double r = done[i]; r <= reach; r += 0.5) {
                    double a = ang[i] + 0.08 * Math.sin(r * 0.35 + ph[i]) + 0.04 * Math.sin(r * 1.3 + ph[i] * 2);
                    double cx = c.x + Math.cos(a) * r, cz = c.z + Math.sin(a) * r;
                    double w = 1.2 * (1 - r / (len * 1.3)) + 0.4;
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            int x = Mth.floor(cx) + dx, z = Mth.floor(cz) + dz;
                            if (Math.hypot(x + 0.5 - cx, z + 0.5 - cz) > w || !level.hasChunk(x >> 4, z >> 4)) {
                                continue;
                            }
                            int top = Ruin.ground(level, x, z);
                            int floor = Math.min(BarbaNegra.groundNatural(level, x, z), base + 2) - (int) Math.round(6 * (1 - r / (len * 1.4)) + 1);
                            for (int y = top > floor ? Ruin.cover(level, x, top, z) : top; y > floor; y--) {
                                BlockPos p = new BlockPos(x, y, z);
                                BlockState s = level.getBlockState(p);
                                if (s.isAir() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                                    continue;
                                }
                                if (SubCommon.RANDOM.nextFloat() > 0.2f || !BlocosVoando.tear(level, p, s,
                                        new Vec3(BarbaNegra.rr(-0.1, 0.1), BarbaNegra.rr(0.3, 0.7) * 0.7, BarbaNegra.rr(-0.1, 0.1)))) {
                                    BlockRules.air(level, p);
                                }
                            }
                        }
                    }
                    if (((int) (r * 2)) % 6 == 0) {
                        int gy = BarbaNegra.groundNatural(level, Mth.floor(cx), Mth.floor(cz));
                        SubNet.send(level, BnNet.STAIN, 0, new Vec3(cx, gy + 1.02, cz), Vec3.ZERO, (float) (w + 0.8), 260, 0);
                        if (SubCommon.RANDOM.nextFloat() < 0.5f) {
                            BarbaNegra.ink(level, new Vec3(cx, gy + 1.3, cz), new Vec3(0, 2.2, 0), 1, 0.6, 1.6);
                        }
                    }
                }
                done[i] = reach;
            }
            return k >= 1;
        });
    }

    // The earth wave: 4.4 s from 10 to 122 blocks. The clients draw the hump rolling; the server throws the houses the front
    // passes (out and up) and the foes it catches.
    private static void wave(ServerLevel level, LivingEntity caster, Vec3 g) {
        Set<Integer> hit = new HashSet<>();
        double[] lastR = {10};
        boolean blocks = BlockRules.canBreak(level);
        MoveSound.loose(level, g, ModSounds.BARBANEGRA_TERREMOTO_ONDA);
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / 88.0);
            double rf = 10 + 112 * k, amp = 10 * (1 - rf / 170);
            SubNet.send(level, BnNet.WAVE, caster.getId(), g, Vec3.ZERO, k >= 1 ? -1 : (float) rf, (float) amp, 0);
            if (blocks) {
                int budget = 900;
                int R = Mth.ceil(rf + 1.5);
                // the samples fall two or three times on the same column: the first one already took what stood there
                it.unimi.dsi.fastutil.longs.LongOpenHashSet seen = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
                for (double a = 0; a < Math.PI * 2 && budget > 0; a += 0.5 / Math.max(10, rf)) {
                    for (double r = lastR[0] - 1; r < rf + 1.5 && budget > 0; r += 0.8) {
                        int x = Mth.floor(g.x + Math.cos(a) * r), z = Mth.floor(g.z + Math.sin(a) * r);
                        if (!seen.add(BlockPos.asLong(x, 0, z)) || !level.hasChunk(x >> 4, z >> 4)) {
                            continue;
                        }
                        int gy = BarbaNegra.groundNatural(level, x, z), top = Ruin.ground(level, x, z);
                        top = Ruin.cover(level, x, Math.max(gy, top), z);
                        for (int y = gy + 1; y <= top && budget > 0; y++) {
                            BlockPos p = new BlockPos(x, y, z);
                            BlockState s = level.getBlockState(p);
                            if (s.isAir() || !s.getFluidState().isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                                continue;
                            }
                            // the grass and flowers it runs over go with it, off the budget of the houses
                            if (s.canBeReplaced() || s.getCollisionShape(level, p).isEmpty()) {
                                BlockRules.air(level, p);
                                continue;
                            }
                            budget--;
                            double pw = (20 * (1 - rf / 180) + 8) * 0.05, up = (12 * (1 - rf / 200) + 6) * 0.05;
                            Vec3 v = new Vec3(Math.cos(a) * pw * BarbaNegra.rr(0.7, 1.15), up * BarbaNegra.rr(0.5, 1.2), Math.sin(a) * pw * BarbaNegra.rr(0.7, 1.15));
                            if (!BlocosVoando.tear(level, p, s, v)) {
                                BlockRules.air(level, p);
                            }
                        }
                    }
                }
                if (R < 0) {
                    return true;
                }
            }
            for (LivingEntity t : Combat.inRadius(level, g, rf + 2, caster)) {
                Vec3 d = t.position().subtract(g);
                double L = Math.sqrt(d.x * d.x + d.z * d.z);
                if (L > rf || !hit.add(t.getId())) {
                    continue;
                }
                Combat.hurt(caster, t, Mth.lerp((float) Math.min(1, L / 120), BarbaNegra.frac(0.36), BarbaNegra.frac(0.12)));
                Combat.push(t, BarbaNegra.flat(d), 0.9, (20 * (1 - L / 160) + 8) * 0.05);
                Stun.apply(t, 30);
            }
            lastR[0] = rf;
            return k >= 1;
        });
    }
}
