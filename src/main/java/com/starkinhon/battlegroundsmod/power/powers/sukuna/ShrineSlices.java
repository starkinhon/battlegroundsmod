// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The first cut of the open Domain (ShrineOpen): one slanted plane through everything tall ahead of Sukuna, and the pieces
// over it slide off (the preview's shibuya.js, pedacos). The server picks the blocks of each piece and takes them out of
// the world; the clients, told a second before, draw the same blocks sliding (client/fx/ult/AtoAberta).
// Everything here is in his own frame: x to his left, z ahead of him, y from the ground he opened it on.
final class ShrineSlices {
    private static final int NEAR = 16, FAR = 96, SIDE = 74, MOST = 16;
    // Taller than this over his ground is something to cut; a mass wider than CELL is cut in cells.
    private static final int TALL = 8, WORTH = 14, CELL = 26, HIGHEST = 72;
    private static final int LEAST = 40, PER_TICK = 14000, ALL = 160000;
    // The plane of the first cut (LINHA).
    static final Vec3 PLANE = new Vec3(Math.sin(.27), Math.cos(.27), .05).normalize();
    static final double PLANE_D = PLANE.y * 19 + PLANE.z * 58;

    private record Piece(BlockPos min, int sx, int sy, int sz, BitSet bits, float[] move, int parent) {
    }

    private record Column(int x, int z, int top) {
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final List<BlockPos> blocks = new ArrayList<>();
    private int taken;

    private ShrineSlices() {
    }

    private static Vec3 slide(Vec3 n) {
        return new Vec3(n.x * n.y, n.y * n.y - 1, n.z * n.y).normalize();
    }

    // The pieces of what stands ahead of him now, or null (nothing tall there, or the blocks are not to be broken).
    static ShrineSlices pick(ServerLevel level, Vec3 center, float yaw) {
        if (!BlockRules.canBreak(level)) {
            return null;
        }
        Vec3 f = Vec3.directionFromRotation(0, yaw), left = new Vec3(f.z, 0, -f.x);
        int base = Mth.floor(center.y - 0.01), reach = Mth.ceil(Math.hypot(SIDE, FAR)), w = 2 * reach + 1;
        int x0 = Mth.floor(center.x) - reach, z0 = Mth.floor(center.z) - reach;
        short[] tops = new short[w * w];
        for (int i = 0; i < w; i++) {
            for (int k = 0; k < w; k++) {
                double dx = x0 + i + .5 - center.x, dz = z0 + k + .5 - center.z, a = dx * f.x + dz * f.z, s = dx * left.x + dz * left.z;
                if (a > NEAR && a < FAR && Math.abs(s) < SIDE && level.hasChunk(x0 + i >> 4, z0 + k >> 4)) {
                    int h = Ruin.ground(level, x0 + i, z0 + k) - base;
                    tops[k * w + i] = (short) (h >= TALL ? Math.min(h, HIGHEST) : 0);
                }
            }
        }
        List<List<Column>> masses = masses(tops, w, x0, z0, center, f, left);
        ShrineSlices out = new ShrineSlices();
        RandomSource r = RandomSource.create(BlockPos.containing(center).asLong());
        Set<BlockPos> used = new HashSet<>();
        for (List<Column> mass : masses) {
            if (out.blocks.size() > ALL) {
                break;
            }
            double cx = 0, cz = 0, top = 0;
            for (Column c : mass) {
                double dx = c.x + .5 - center.x, dz = c.z + .5 - center.z;
                cx += dx * left.x + dz * left.z;
                cz += dx * f.x + dz * f.z;
                top = Math.max(top, c.top);
            }
            cx /= mass.size();
            cz /= mass.size();
            double side = cx > 0 ? -1 : 1, slant = .32 + r.nextDouble() * .5, turn = (r.nextDouble() - .5) * .9;
            Vec3 n = new Vec3(side * Math.sin(slant) * Math.cos(turn), Math.cos(slant), -Math.sin(slant) * Math.sin(turn)).normalize();
            double at = top * (.42 + r.nextDouble() * .2), d = n.x * cx + n.y * at + n.z * cz;
            int above = -1;
            if (r.nextDouble() < .55 && top > 26) {
                Vec3 n2 = new Vec3(-n.x * .7, n.y, n.z + .25).normalize();
                double d2 = n2.x * cx + n2.y * (at + top * .3) + n2.z * cz;
                if (out.take(level, center, f, left, mass, base, used, n2, d2, 1, 1.25 + r.nextDouble() * .5, 1.1 + r.nextDouble() * .5,
                        (r.nextDouble() - .5) * .25, (r.nextDouble() - .5) * .3, false)) {
                    above = out.pieces.size() - 1;
                }
            }
            // Where the first cut's own plane passes far from it, it gets a cut of its own, a little after.
            double y = (PLANE_D - PLANE.x * cx - PLANE.z * cz) / PLANE.y;
            boolean first = y > 5 && y < top - 4;
            boolean cut = out.take(level, center, f, left, mass, base, used, first ? PLANE : n, first ? PLANE_D : d, first ? 0 : 1,
                    first ? .05 + .0055 * (60 + cx) + r.nextDouble() * .16 : 1.2 + r.nextDouble() * .4, first ? .8 + r.nextDouble() * .35 : 1.2,
                    (r.nextDouble() - .5) * .1, first ? -.05 - r.nextDouble() * .09 : -side * (.08 + r.nextDouble() * .16), above >= 0);
            if (!cut && above >= 0) {
                Piece p = out.pieces.get(above);
                out.pieces.set(above, new Piece(p.min, p.sx, p.sy, p.sz, p.bits, p.move, -1));
            }
        }
        return out.pieces.isEmpty() ? null : out;
    }

    // The tall columns that touch each other, nearest first; a big mass (a hill, a wall of buildings) goes in cells.
    private static List<List<Column>> masses(short[] tops, int w, int x0, int z0, Vec3 center, Vec3 f, Vec3 left) {
        List<List<Column>> out = new ArrayList<>();
        ArrayDeque<Integer> open = new ArrayDeque<>();
        boolean[] seen = new boolean[tops.length];
        for (int s = 0; s < tops.length; s++) {
            if (seen[s] || tops[s] == 0) {
                continue;
            }
            long cell = cell(s, w, x0, z0, center, f, left);
            List<Column> mass = new ArrayList<>();
            int highest = 0;
            seen[s] = true;
            open.add(s);
            while (!open.isEmpty()) {
                int c = open.poll(), i = c % w, k = c / w;
                mass.add(new Column(x0 + i, z0 + k, tops[c]));
                highest = Math.max(highest, tops[c]);
                for (int q = 0; q < 4; q++) {
                    int ni = i + (q == 0 ? 1 : q == 1 ? -1 : 0), nk = k + (q == 2 ? 1 : q == 3 ? -1 : 0), nc = nk * w + ni;
                    if (ni >= 0 && nk >= 0 && ni < w && nk < w && !seen[nc] && tops[nc] > 0 && cell(nc, w, x0, z0, center, f, left) == cell) {
                        seen[nc] = true;
                        open.add(nc);
                    }
                }
            }
            if (highest >= WORTH && mass.size() >= 9) {
                out.add(mass);
            }
        }
        out.sort(Comparator.comparingDouble(m -> {
            Column c = m.get(m.size() / 2);
            return Mth.square(c.x - center.x) + Mth.square(c.z - center.z);
        }));
        return out.size() > MOST ? out.subList(0, MOST) : out;
    }

    private static long cell(int c, int w, int x0, int z0, Vec3 center, Vec3 f, Vec3 left) {
        double dx = x0 + c % w - center.x, dz = z0 + c / w - center.z;
        return BlockPos.asLong(Mth.floor((dx * left.x + dz * left.z) / CELL), 0, Mth.floor((dx * f.x + dz * f.z) / CELL));
    }

    private boolean take(ServerLevel level, Vec3 center, Vec3 f, Vec3 left, List<Column> mass, int base, Set<BlockPos> used, Vec3 n, double d,
            int second, double t0, double speed, double gx, double gz, boolean carries) {
        List<BlockPos> in = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double sx = 0, sy = 0, sz = 0;
        for (Column c : mass) {
            double dx = c.x + .5 - center.x, dz = c.z + .5 - center.z, x = dx * left.x + dz * left.z, z = dx * f.x + dz * f.z;
            int from = Math.max(1, Mth.floor((d - n.x * x - n.z * z) / n.y - .5) + 1);
            // what stands on its roof goes with it
            for (int y = from, gap = 0; y <= c.top + 12 && gap < 4; y++) {
                p.set(c.x, base + y, c.z);
                BlockState s = level.getBlockState(p);
                if (s.isAir()) {
                    gap += y > c.top ? 1 : 0;
                    continue;
                }
                if (!s.getFluidState().isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0 || used.contains(p)) {
                    continue;
                }
                in.add(p.immutable());
                sx += x;
                sy += base + y + .5 - center.y;
                sz += z;
            }
        }
        if (in.size() < LEAST) {
            return false;
        }
        int ax = Integer.MAX_VALUE, ay = ax, az = ax, bx = Integer.MIN_VALUE, by = bx, bz = bx;
        for (BlockPos b : in) {
            ax = Math.min(ax, b.getX());
            ay = Math.min(ay, b.getY());
            az = Math.min(az, b.getZ());
            bx = Math.max(bx, b.getX());
            by = Math.max(by, b.getY());
            bz = Math.max(bz, b.getZ());
        }
        int wx = bx - ax + 1, wy = by - ay + 1, wz = bz - az + 1;
        BitSet bits = new BitSet(wx * wy * wz);
        for (BlockPos b : in) {
            bits.set(((b.getZ() - az) * wx + b.getX() - ax) * wy + b.getY() - ay);
        }
        Vec3 e = slide(n);
        int k = in.size();
        float[] move = {(float) n.x, (float) n.y, (float) n.z, (float) d, (float) (sx / k), (float) (sy / k), (float) (sz / k), (float) e.x, (float) e.y, (float) e.z,
                (float) t0, (float) speed, (float) gx, (float) gz, second};
        // the piece over it (cut before) also moves with this one
        if (carries) {
            Piece q = pieces.get(pieces.size() - 1);
            pieces.set(pieces.size() - 1, new Piece(q.min, q.sx, q.sy, q.sz, q.bits, q.move, pieces.size()));
        }
        pieces.add(new Piece(new BlockPos(ax, ay, az), wx, wy, wz, bits, move, -1));
        blocks.addAll(in);
        used.addAll(in);
        return true;
    }

    void send(Iterable<ServerPlayer> players, int casterId) {
        for (int i = 0; i < pieces.size(); i++) {
            Piece q = pieces.get(i);
            ModPayloads.SukunaSlice payload = new ModPayloads.SukunaSlice(casterId, i, q.parent, q.min, q.sx, q.sy, q.sz, q.bits.toByteArray(), q.move);
            for (ServerPlayer p : players) {
                PacketDistributor.sendToPlayer(p, payload);
            }
        }
    }

    // Out of the world, a share each tick (all: at once): the clients already draw them in their place.
    void take(ServerLevel level, boolean all) {
        int end = all ? blocks.size() : Math.min(blocks.size(), taken + PER_TICK);
        for (; taken < end; taken++) {
            BlockPos p = blocks.get(taken);
            BlockState s = level.getBlockState(p);
            if (level.isLoaded(p) && !s.isAir() && !BlockRules.keeps(s)) {
                BlockRules.air(level, p);
            }
        }
    }
}
