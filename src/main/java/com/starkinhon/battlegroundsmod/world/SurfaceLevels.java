// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.concurrent.atomic.AtomicLongArray;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import net.minecraft.world.level.levelgen.RandomState;

// The land's rough height in a column (NoiseChunk.preliminarySurfaceLevel), shared by all the chunks of a world. The
// game's underground water asks for it in a wide ring around each chunk and works it out again for every chunk, each time
// going down the whole column's noise; it depends only on the world and the column, so one answer serves all of them
// (mixin/SurfaceLevelsMixin). Most of a height search's time, and with Terralith and Tectonic many times heavier.
// A plain table with a slot per hash: a slot holds the column and its answer in one long, so threads need no lock, and a
// newer column simply takes the slot.
public final class SurfaceLevels {
    private static final int SIZE = 1 << 17;
    private static final Cache<RandomState, SurfaceLevels> WORLDS = CacheBuilder.newBuilder().weakKeys().build();
    public static final int UNKNOWN = Integer.MIN_VALUE;
    private static final int NO_LAND = 0xFFFF;

    private final AtomicLongArray slots = new AtomicLongArray(SIZE);

    private SurfaceLevels() {
    }

    public static SurfaceLevels of(RandomState random) {
        SurfaceLevels levels = WORLDS.getIfPresent(random);
        return levels != null ? levels : WORLDS.asMap().computeIfAbsent(random, r -> new SurfaceLevels());
    }

    // The columns are every 4 blocks: 24 bits each hold the world's 30 million on both sides.
    private static long column(int x, int z) {
        return ((long) (x >> 2) & 0xFFFFFF) << 40 | ((long) (z >> 2) & 0xFFFFFF) << 16;
    }

    private static int slot(long column) {
        long h = column * 0x9E3779B97F4A7C15L;
        return (int) (h >>> 47);
    }

    public int get(int x, int z) {
        long column = column(x, z), there = slots.get(slot(column));
        int v = (int) (there & 0xFFFF);
        if (v == 0 || (there & ~0xFFFFL) != column) {
            return UNKNOWN;
        }
        return v == NO_LAND ? Integer.MAX_VALUE : v - 0x4000;
    }

    public void put(int x, int z, int level) {
        long column = column(x, z);
        if (level == Integer.MAX_VALUE) {
            slots.set(slot(column), column | NO_LAND);
        } else if (level > -0x4000 && level < 0x4000) {
            slots.set(slot(column), column | level + 0x4000);
        }
    }
}
