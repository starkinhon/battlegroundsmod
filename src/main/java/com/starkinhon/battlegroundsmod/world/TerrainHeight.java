// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.function.Predicate;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

// The natural ground's height (the first air block over the solid ground, before anything is built on it), the same
// number as the generator's getBaseHeight(x, z, OCEAN_FLOOR_WG), for a whole 16 by 16 area at once. getBaseHeight makes
// a new one-column NoiseChunk on every call (it rebuilds the whole density graph and evaluates the noise at the column's
// four cell corners all the way up), which was half the time of a Naruto biome's chunk on the PC test of 2026-11-12 (about
// 1 s a chunk in Myoboku and the Folha). Here one NoiseChunk for the area is filled the way the generator fills a
// chunk, cell by cell from the top, stopping a cell's columns as soon as they all have their ground: the same corners and
// the same interpolation, so the same heights, at a small part of the cost.
public final class TerrainHeight {
    // Per world: each dimension of each world has its own RandomState (compared by identity), so the Earth and Namek, that
    // share the world's seed, never mix their heights.
    private static final Cache<RandomState, World> WORLDS = CacheBuilder.newBuilder().weakKeys().build();

    // areas: whole chunks (by ChunkPos.asLong), 256 heights each; cells: single 4 by 4 noise cells (by their corner), 16 each.
    private record World(Cache<Long, int[]> areas, Cache<Long, int[]> cells) {
    }

    private TerrainHeight() {
    }

    private static World world(RandomState random) {
        World world = WORLDS.getIfPresent(random);
        if (world == null) {
            try {
                world = WORLDS.get(random, () -> new World(CacheBuilder.newBuilder().maximumSize(8192).build(),
                        CacheBuilder.newBuilder().maximumSize(32768).build()));
            } catch (ExecutionException e) {
                throw new IllegalStateException(e);
            }
        }
        return world;
    }

    // A chunk whose terrain was just made has these same heights in its own map: kept, so the features that stand on it
    // later don't work them out a second time, alone in the game's one decorating thread (mixin/TerrainKeepMixin).
    public static void keep(RandomState random, ChunkAccess chunk) {
        Heightmap map = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        int[] out = new int[256];
        for (int i = 0; i < 256; i++) {
            out[i] = map.getFirstAvailable(i >> 4, i & 15);
        }
        world(random).areas.put(chunk.getPos().toLong(), out);
    }

    // (seed: from when the heights were kept by it; the random state tells the worlds apart now)
    public static int at(ChunkGenerator generator, LevelHeightAccessor level, RandomState random, int seed, int x, int z) {
        if (!(generator instanceof NoiseBasedChunkGenerator noise)) {
            return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
        }
        int ax = x >> 4, az = z >> 4;
        long key = ChunkPos.asLong(ax, az);
        try {
            int[] area = world(random).areas.get(key, () -> area(noise, level, random, ax << 4, az << 4, 16));
            return area[((x & 15) << 4) | (z & 15)];
        } catch (ExecutionException e) {
            return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
        }
    }

    // The same height, for a search that looks at a few far apart columns (a place for a temple): works out only the
    // column's noise cell, not its whole chunk, unless the chunk is already known.
    public static int spot(ChunkGenerator generator, LevelHeightAccessor level, RandomState random, int x, int z) {
        if (!(generator instanceof NoiseBasedChunkGenerator noise)) {
            return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
        }
        SoulsLand land = SoulsWorld.land(generator, random);
        if (land != null) {
            // this land is a sum of its own (the mouth of a cave aside)
            return land.ground(x, z) + 1;
        }
        World world = world(random);
        int[] area = world.areas.getIfPresent(ChunkPos.asLong(x >> 4, z >> 4));
        if (area != null) {
            return area[((x & 15) << 4) | (z & 15)];
        }
        int w = noise.generatorSettings().value().noiseSettings().getCellWidth(), cx = Math.floorDiv(x, w), cz = Math.floorDiv(z, w);
        try {
            int[] cell = world.cells.get(ChunkPos.asLong(cx, cz), () -> area(noise, level, random, cx * w, cz * w, w));
            return cell[(x - cx * w) * w + z - cz * w];
        } catch (ExecutionException e) {
            return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
        }
    }

    // The heights of a square of that many blocks on a side (a chunk, or one noise cell), by x then z.
    private static int[] area(NoiseBasedChunkGenerator generator, LevelHeightAccessor level, RandomState random, int x0, int z0, int side) {
        NoiseGeneratorSettings settings = generator.generatorSettings().value();
        NoiseSettings ns = settings.noiseSettings().clampToHeightAccessor(level);
        int cellH = ns.getCellHeight(), cellW = ns.getCellWidth();
        int minCellY = Mth.floorDiv(ns.minY(), cellH), cellCountY = Mth.floorDiv(ns.height(), cellH);
        int[] out = new int[side * side];
        Arrays.fill(out, level.getMinBuildHeight());
        if (cellCountY <= 0) {
            return out;
        }
        int n = side / cellW;
        Predicate<BlockState> solid = Heightmap.Types.OCEAN_FLOOR_WG.isOpaque();
        BlockState stone = settings.defaultBlock();
        boolean[] found = new boolean[side * side];
        NoiseChunk chunk = new NoiseChunk(n, random, x0, z0, ns, DensityFunctions.BeardifierMarker.INSTANCE, settings,
                generator.globalFluidPicker.get(), Blender.empty());
        chunk.initializeForFirstCellX();
        for (int cx = 0; cx < n; cx++) {
            chunk.advanceCellX(cx);
            for (int cz = 0; cz < n; cz++) {
                int left = cellW * cellW;
                for (int cy = cellCountY - 1; cy >= 0 && left > 0; cy--) {
                    chunk.selectCellYZ(cy, cz);
                    for (int yy = cellH - 1; yy >= 0 && left > 0; yy--) {
                        int y = (minCellY + cy) * cellH + yy;
                        chunk.updateForY(y, (double) yy / cellH);
                        for (int xx = 0; xx < cellW; xx++) {
                            int lx = cx * cellW + xx;
                            chunk.updateForX(x0 + lx, (double) xx / cellW);
                            for (int zz = 0; zz < cellW; zz++) {
                                int lz = cz * cellW + zz;
                                int i = lx * side + lz;
                                if (found[i]) {
                                    continue;
                                }
                                chunk.updateForZ(z0 + lz, (double) zz / cellW);
                                BlockState state = chunk.getInterpolatedState();
                                if (solid.test(state == null ? stone : state)) {
                                    found[i] = true;
                                    out[i] = y + 1;
                                    left--;
                                }
                            }
                        }
                    }
                }
            }
            chunk.swapSlices();
        }
        chunk.stopInterpolation();
        return out;
    }
}
