// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Tasks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// The preview's carve(): a bowl dug from the middle out, everything above the floor taken (houses too, whole), a pillar
// left under Pain's feet. Spread over ticks (one pulse in 3, flags 2|16 and a budget, as Ruin does, so the client re-meshes
// once a pulse and the server never freezes). Each block taken goes through take (the moon, the dome or the flying
// blocks pick what they want of them) before it turns to air.
public final class PnCarve {
    public interface Take {
        void take(BlockPos pos, BlockState state, double u);
    }

    private static final int PULSE = 3, BUDGET = 7000, WOOD = 24, FLAGS = 2 | 16;

    private PnCarve() {
    }

    // cx, cz the middle; R the radius; depth the floor's depth in the middle (under the ground at the middle); dur ticks the
    // front takes from the middle to R (eased out like the preview's eOut); pillar the radius kept under the middle.
    public static void bowl(ServerLevel level, double cx, double cz, double R, double depth, int dur, int delay, double pillar, Take take) {
        bowl(level, cx, cz, R, depth, dur, delay, pillar, 2.4, Integer.MIN_VALUE, take);
    }

    // ease: the front's eOut power; ground: the ground's height to dig under (MIN_VALUE: the ground at the middle).
    public static void bowl(ServerLevel level, double cx, double cz, double R, double depth, int dur, int delay, double pillar, double ease, int ground,
            Take take) {
        if (!BlockRules.canBreak(level) || R < 1) {
            return;
        }
        int x0 = Mth.floor(cx), z0 = Mth.floor(cz);
        int[][] cells = disk(R);
        int[] k = {0};
        int[] base = {ground};
        Tasks.addLasting(age -> {
            int t = age - delay;
            if (t < 0 || level.getGameTime() % PULSE != 0) {
                return false;
            }
            if (base[0] == Integer.MIN_VALUE) {
                base[0] = level.hasChunk(x0 >> 4, z0 >> 4) ? Ruin.ground(level, x0, z0) : 64;
            }
            double kk = Math.min(1, (t + 1) / (double) Math.max(1, dur));
            double front = R * (1 - Math.pow(1 - kk, ease)) * 64;
            int spent = 0;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            while (k[0] < cells.length && cells[k[0]][2] <= front && spent < BUDGET) {
                int[] c = cells[k[0]++];
                double d = c[2] / 64.0;
                if (d < pillar) {
                    continue;
                }
                int x = x0 + c[0], z = z0 + c[1];
                if (!level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                double u = d / R;
                float n = Ruin.noise(x * 0.25, 0, z * 0.25, 7) - 0.5f;
                int h = Ruin.ground(level, x, z);
                int floor = (int) Math.round(Math.min(h, base[0]) - depth * Math.sqrt(Math.max(0, 1 - u * u)) * (0.9 + 0.25 * n));
                for (int y = floor < h ? Math.max(woodTop(level, p, x, h, z), Ruin.cover(level, x, h, z)) : h; y > floor && y > level.getMinBuildHeight(); y--) {
                    p.set(x, y, z);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir()) {
                        continue;
                    }
                    if (BlockRules.dissolve(level, p, s)) {
                        spent++;
                        continue;
                    }
                    if (BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                        continue;
                    }
                    if (take != null && !s.is(BlockTags.LEAVES)) {
                        take.take(p.immutable(), s, u);
                    }
                    if (!level.getBlockState(p).isAir()) {
                        BlockRules.air(level, p);
                    }
                    spent++;
                }
            }
            return k[0] >= cells.length;
        }, null);
    }

    // The highest log or leaf standing over the ground at (x, z). Ruin.ground looks through them, so the trees and the beams
    // of a column were left in the air over the hole.
    private static int woodTop(ServerLevel level, BlockPos.MutableBlockPos p, int x, int h, int z) {
        int top = h;
        for (int y = h + 1; y <= h + WOOD; y++) {
            BlockState s = level.getBlockState(p.set(x, y, z));
            if (s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)) {
                top = y;
            }
        }
        return top;
    }

    // Where the front of a bowl started at tick 0 is at tick t (in blocks): the clients copy the blocks a little ahead of it.
    static double front(double R, int dur, double ease, int t) {
        double kk = Math.min(1, Math.max(0, (t + 1) / (double) Math.max(1, dur)));
        return R * (1 - Math.pow(1 - kk, ease));
    }

    private static int[][] disk(double r) {
        int rr = Mth.ceil(r) + 1;
        List<int[]> out = new ArrayList<>();
        for (int dz = -rr; dz <= rr; dz++) {
            for (int dx = -rr; dx <= rr; dx++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= r) {
                    out.add(new int[] {dx, dz, (int) Math.round(d * 64)});
                }
            }
        }
        int[][] a = out.toArray(new int[0][]);
        Arrays.sort(a, (p, q) -> Integer.compare(p[2], q[2]));
        return a;
    }
}

