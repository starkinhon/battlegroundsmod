// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.MapCodec;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModBlocks;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

// Puts NamekTerrain's land in the world. Everything, trees included, is drawn while the chunk is made, on the game's worker threads:
// nothing is left for the decoration, which runs on a single one. No caves nor vanilla structures.
public class NamekGenerator extends ChunkGenerator {
    public static final MapCodec<NamekGenerator> CODEC = BiomeSource.CODEC.fieldOf("biome_source")
            .xmap(NamekGenerator::new, ChunkGenerator::getBiomeSource);

    private static final int MIN_Y = -64, HEIGHT = 384, SEA = 63;
    // NamekTerrain's y 0 is the first block above the water.
    static final int SHIFT = SEA;
    // past this deep the cliffs' colours give way to plain stone
    private static final int BEDS = NamekTerrain.LOW + SHIFT;

    public NamekGenerator(BiomeSource biomes) {
        super(biomes);
    }

    // The world's y of NamekTerrain's y 0, for what is made outside this package (universe/namek).
    public static final int ZERO = SEA;

    // The y a body stands at on the untouched land of this column.
    public static int standing(int x, int z) {
        return NamekTerrain.ground(x, z) + SHIFT + 1;
    }

    // The y of the ground's top block of a flat place, in the world.
    static int groundOf(NamekTerrain.Flat flat) {
        return flat.level() + SHIFT;
    }

    private static final class States {
        static final BlockState[] OF = new BlockState[10];

        static {
            OF[NamekTerrain.AIR] = Blocks.AIR.defaultBlockState();
            OF[NamekTerrain.GRASS] = ModBlocks.NAMEK_GRASS.get().defaultBlockState();
            OF[NamekTerrain.SAND] = ModBlocks.NAMEK_SAND.get().defaultBlockState();
            OF[NamekTerrain.ROCK] = ModBlocks.NAMEK_ROCK.get().defaultBlockState();
            OF[NamekTerrain.LAYER] = ModBlocks.NAMEK_ROCK_LAYER.get().defaultBlockState();
            OF[NamekTerrain.PALE] = Blocks.WHITE_TERRACOTTA.defaultBlockState();
            OF[NamekTerrain.LEAF] = ModBlocks.NAMEK_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            OF[NamekTerrain.LOG] = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
            OF[NamekTerrain.WATER] = Blocks.WATER.defaultBlockState();
            OF[NamekTerrain.TUFT] = Blocks.SHORT_GRASS.defaultBlockState();
        }
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("namek_land", () -> fill(chunk)), Util.backgroundExecutor());
    }

    private static ChunkAccess fill(ChunkAccess chunk) {
        byte[] land = new byte[256 * NamekTerrain.TALL];
        NamekTerrain.chunk(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ(), land);
        Heightmap floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        int[] top = new int[256];
        for (int i = 0; i < 256; i++) {
            int y = NamekTerrain.TALL - 1;
            while (land[i * NamekTerrain.TALL + y] == NamekTerrain.AIR) {
                y--;
            }
            top[i] = BEDS + y;
        }
        BlockState stone = Blocks.STONE.defaultBlockState(), deep = Blocks.DEEPSLATE.defaultBlockState(), bedrock = Blocks.BEDROCK.defaultBlockState();
        for (int s = 0; s < chunk.getSectionsCount(); s++) {
            int y0 = chunk.getSectionYFromSectionIndex(s) << 4;
            LevelChunkSection section = chunk.getSection(s);
            section.acquire();
            try {
                for (int y = y0; y < y0 + 16; y++) {
                    for (int i = 0; i < 256; i++) {
                        if (y > top[i]) {
                            continue;
                        }
                        BlockState state = y < BEDS ? y == MIN_Y ? bedrock : y < 0 ? deep : stone
                                : States.OF[land[i * NamekTerrain.TALL + y - BEDS]];
                        if (!state.isAir()) {
                            section.setBlockState(i >> 4, y & 15, i & 15, state, false);
                        }
                    }
                }
            } finally {
                section.release();
            }
        }
        for (int i = 0; i < 256; i++) {
            boolean under = false;
            for (int y = top[i]; y >= BEDS && !under; y--) {
                BlockState state = States.OF[land[i * NamekTerrain.TALL + y - BEDS]];
                surface.update(i >> 4, y, i & 15, state);
                under = floor.update(i >> 4, y, i & 15, state);
            }
        }
        return chunk;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        int top = NamekTerrain.ground(x, z) + SHIFT;
        return type == Heightmap.Types.OCEAN_FLOOR || type == Heightmap.Types.OCEAN_FLOOR_WG ? top + 1 : Math.max(top, SEA - 1) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int top = NamekTerrain.ground(x, z) + SHIFT;
        BlockState[] states = new BlockState[level.getHeight()];
        for (int i = 0; i < states.length; i++) {
            int y = level.getMinBuildHeight() + i;
            states[i] = y <= top ? States.OF[NamekTerrain.ROCK] : States.OF[y < SEA ? NamekTerrain.WATER : NamekTerrain.AIR];
        }
        return new NoiseColumn(level.getMinBuildHeight(), states);
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
            ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk) {
    }

    // The village and the elder's house over the land (Lugar).
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        super.applyBiomeDecoration(level, chunk, structures);
        ChunkPos at = chunk.getPos();
        if (Lugar.NAMEK.out(at.getMiddleBlockX(), at.getMiddleBlockZ()) < 12) {
            Lugar.NAMEK.put(level, at, 0, 0);
            ModAttachments.mark(chunk);
        }
    }

    @Override
    public void createStructures(RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager structures, ChunkAccess chunk,
            StructureTemplateManager templates) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return SEA;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Namek: chão " + (NamekTerrain.ground(pos.getX(), pos.getZ()) + SHIFT));
    }
}
