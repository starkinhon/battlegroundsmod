// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;

// The preview was flat, the world is not: how much higher (or lower) the ground is at a place than where a scene stands. Used by
// the server (where everyone goes) and by the client (where the effects go), so both walk the same ground.
public final class Terreno {
    static final int UP = 5, DOWN = 7;

    private Terreno() {
    }

    // The top of the ground near a height, or NaN: nothing within reach, or a wall going further up.
    public static double floor(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + .05), Mth.floor(z));
        if (!level.isLoaded(at)) {
            return Double.NaN;
        }
        double top = top(level, at);
        if (!Double.isNaN(top)) {
            for (int i = 0; i < UP; i++) {
                at.move(Direction.UP);
                double t = top(level, at);
                if (Double.isNaN(t)) {
                    return top;
                }
                top = t;
            }
            return Double.NaN;
        }
        for (int i = 0; i < DOWN; i++) {
            at.move(Direction.DOWN);
            double t = top(level, at);
            if (!Double.isNaN(t)) {
                return t;
            }
        }
        return Double.NaN;
    }

    private static double top(Level level, BlockPos at) {
        VoxelShape s = level.getBlockState(at).getCollisionShape(level, at);
        return s.isEmpty() ? Double.NaN : at.getY() + s.max(Direction.Axis.Y);
    }

    public static double lift(Level level, double x, double y, double z) {
        double f = floor(level, x, y, z);
        return Double.isNaN(f) ? 0 : f - y;
    }

    // The same all along somebody's way in a scene, one every STEP frames, taken as the ground is when it starts: what the move digs
    // meanwhile doesn't pull anyone down. Smoothed, so nobody hops at each block.
    public static final int STEP = 3;

    // hover: he keeps the height he started at over any hole (the base attacks: Stark 2026-12-25). Other moves only skip the short ones.
    private static final int GAP = 10;

    public static float[] lifts(Level level, double y, int frames, boolean hover, java.util.function.IntFunction<net.minecraft.world.phys.Vec3> place) {
        int n = frames / STEP + 2;
        float[] raw = new float[n], out = new float[n];
        for (int i = 0; i < n; i++) {
            net.minecraft.world.phys.Vec3 p = place.apply(i * STEP);
            raw[i] = (float) lift(level, p.x, y, p.z);
            if (hover) {
                raw[i] = Math.max(0, raw[i]);
            }
        }
        if (!hover) {
            float[] over = new float[n];
            for (int i = 0; i < n; i++) {
                float a = raw[i], b = raw[i];
                for (int k = 1; k <= GAP; k++) {
                    a = Math.max(a, raw[Math.max(0, i - k)]);
                    b = Math.max(b, raw[Math.min(n - 1, i + k)]);
                }
                over[i] = Math.min(a, b);
            }
            raw = over;
        }
        for (int i = 0; i < n; i++) {
            float sum = 0, w = 0;
            for (int k = -2; k <= 2; k++) {
                int j = Math.max(0, Math.min(n - 1, i + k));
                float q = 3 - Math.abs(k);
                sum += raw[j] * q;
                w += q;
            }
            out[i] = sum / w;
        }
        return out;
    }

    public static float at(float[] lifts, double frame) {
        double f = Math.max(0, Math.min(lifts.length - 1.001, frame / STEP));
        int i = (int) f;
        return lifts[i] + (lifts[i + 1] - lifts[i]) * (float) (f - i);
    }

    // He may start higher (or lower) than the scene stands: how much of that is left after some seconds.
    public static double rise(double rise, double seconds) {
        double k = Math.max(0, Math.min(1, seconds / .45));
        return rise * (1 - k * k * (3 - 2 * k));
    }

    // The preview's distances fitted to the real one: what happened between him and the target stretches, what happened past the target
    // moves along with it.
    public static double warp(double z, double was, double is) {
        if (was <= 0 || is <= 0 || z <= 0) {
            return z;
        }
        return z < was ? z * is / was : z + is - was;
    }

    // back: how far behind him the scene really begins (it needs more room than there is up to the target). At first everything near him is
    // where he stands; from the first dash on (LEAVES) it is all in the scene's own place.
    public static double warp(double z, double was, double is, double back, double seconds) {
        double k = Math.max(0, Math.min(1, (seconds - LEAVES) / .14));
        return warp(z, was, is) + (back <= 0 || was <= 0 ? 0 : back * (1 - k * k * (3 - 2 * k)) * (1 - Math.max(0, Math.min(1, z / was))));
    }

    private static final double LEAVES = .42;
}
