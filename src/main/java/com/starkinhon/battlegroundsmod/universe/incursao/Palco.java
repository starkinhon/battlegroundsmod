// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Where a chapter happens: the middle of the real place and how many quarters it was turned (as world/NarutoSites turns them). A chapter is
// written in the place's own coordinates (x, z from its middle), so it falls on the same spot of it in every world.
public final class Palco {
    public final BlockPos o;
    public final int rot;
    private final Map<Long, Double> chao = new HashMap<>();

    // how far over its own floor the ground is looked for (little where there is a ceiling)
    private final int sobe;

    public Palco(BlockPos o, int rot) {
        this(o, rot, 7);
    }

    public Palco(BlockPos o, int rot, int sobe) {
        this.sobe = sobe;
        this.o = o;
        this.rot = rot & 3;
    }

    // The place itself changed (a ship came): the ground is looked for again.
    public void esquece() {
        chao.clear();
    }

    // Local to world; y is the world's already.
    public Vec3 em(double x, double y, double z) {
        double a = x - .5, b = z - .5;
        return switch (rot) {
            case 1 -> new Vec3(o.getX() + .5 - b, y, o.getZ() + .5 + a);
            case 2 -> new Vec3(o.getX() + .5 - a, y, o.getZ() + .5 - b);
            case 3 -> new Vec3(o.getX() + .5 + b, y, o.getZ() + .5 - a);
            default -> new Vec3(o.getX() + x, y, o.getZ() + z);
        };
    }

    public BlockPos bloco(int x, int y, int z) {
        return BlockPos.containing(em(x + .5, y + .5, z + .5));
    }

    // Standing at a local spot, on the ground nearest to the height asked for (looked for from sobe above it down). Kept as it was the
    // first time, before anything broke.
    public Vec3 pe(BlockGetter level, double x, double z, double y, int sobe) {
        Vec3 p = em(x, y, z);
        return new Vec3(p.x, chao(level, p.x, p.z, y, sobe), p.z);
    }

    public Vec3 pe(BlockGetter level, double x, double z) {
        return pe(level, x, z, o.getY(), sobe);
    }

    // The same for a place of the world.
    public double chao(BlockGetter level, double x, double z, double y, int sobe) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z), by = (int) Math.floor(y);
        return chao.computeIfAbsent(BlockPos.asLong(bx, by, bz), k -> {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int i = by + sobe; i > by - 80; i--) {
                BlockState s = level.getBlockState(p.set(bx, i, bz));
                if (s.getBlock() instanceof LeavesBlock || s.getCollisionShape(level, p).isEmpty()) {
                    continue;
                }
                double alto = s.getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
                if (level.getBlockState(p.set(bx, i + 1, bz)).getCollisionShape(level, p).isEmpty()) {
                    return i + Math.min(1, alto);
                }
            }
            return (double) by;
        });
    }

    public double chao(BlockGetter level, double x, double z) {
        return chao(level, x, z, o.getY(), sobe);
    }

    public double longe(double x, double z) {
        return Math.hypot(x - o.getX() - .5, z - o.getZ() - .5);
    }
}
