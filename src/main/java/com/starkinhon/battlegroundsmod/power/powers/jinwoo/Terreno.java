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

    // The preview's distances fitted to the real one: what happened between him and the target stretches, what happened past the target
    // moves along with it.
    public static double warp(double z, double was, double is) {
        if (was <= 0 || is <= 0 || z <= 0) {
            return z;
        }
        return z < was ? z * is / was : z + is - was;
    }
}
