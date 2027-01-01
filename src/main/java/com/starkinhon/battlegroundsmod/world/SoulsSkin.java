// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.RandomState;

// The ground of the Dragon Ball lands in the Souls world made anew, as in the pieces of the preview Stark approved (tools/mundo:
// terras.py, paozu.py, karin.py, deserto.py, fronteira.py): the tan rocks with green heads, the grey needles, the red desert in bands.
// The game has laid its own ground by then (the surface rules of the biomes); this goes over it, column by column. At a border the two
// grounds enter one another in tongues and spots (SoulsLand.Tile.skin). The other
// biomes' ground is SoulsGround's; the two cities make their own.
public final class SoulsSkin {
    // The bands of the desert's rock and of the peaks'.
    static final Block[] RED = {Blocks.RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
            Blocks.SMOOTH_RED_SANDSTONE, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
            Blocks.TERRACOTTA, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA,
            Blocks.SMOOTH_RED_SANDSTONE};

    private SoulsSkin() {
    }

    // The two cities make their own ground.
    private static boolean own(int b) {
        return b != SoulsLand.SHIBUYA && b != SoulsLand.COLONY;
    }

    public static void lay(ChunkGenerator generator, RandomState random, ChunkAccess chunk) {
        SoulsLand land = SoulsWorld.land(generator, random);
        if (land == null) {
            return;
        }
        SoulsLand.Tile t = land.tile(chunk.getPos().x, chunk.getPos().z);
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        for (int i = 0; i < 256; i++) {
            int b = t.biome[i], k = t.skin[i];
            if (!own(b) && !own(k)) {
                continue;
            }
            if (SoulsGround.has(k)) {
                made(land, t, chunk, x0 + (i >> 4), z0 + (i & 15), i, k);
                continue;
            }
            column(land, t, chunk, x0 + (i >> 4), z0 + (i & 15), i, k);
        }
    }

    // The first blocks of the ground, kept while the game digs its caves (mixin/SoulsSkinMixin), and put back after: the small holes that
    // broke the grass everywhere are closed, and the caves open to the sky only where the world has their mouths.
    private static final int ROOF = 6;

    public static BlockState[] roof(ChunkGenerator generator, RandomState random, ChunkAccess chunk) {
        SoulsLand land = SoulsWorld.land(generator, random);
        if (land == null) {
            return null;
        }
        SoulsLand.Tile t = land.tile(chunk.getPos().x, chunk.getPos().z);
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        BlockState[] kept = new BlockState[256 * ROOF];
        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int i = 0; i < 256; i++) {
            if (t.shut[i] < .5f) {
                continue;
            }
            for (int j = 0; j < ROOF; j++) {
                kept[i * ROOF + j] = chunk.getBlockState(pos.set(x0 + (i >> 4), t.top[i] - j, z0 + (i & 15)));
            }
        }
        return kept;
    }

    public static void roof(ChunkGenerator generator, RandomState random, ChunkAccess chunk, BlockState[] kept) {
        SoulsLand.Tile t = SoulsWorld.land(generator, random).tile(chunk.getPos().x, chunk.getPos().z);
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int k = 0; k < kept.length; k++) {
            int i = k / ROOF;
            if (kept[k] != null && !kept[k].isAir() && chunk.getBlockState(pos.set(x0 + (i >> 4), t.top[i] - k % ROOF, z0 + (i & 15))) != kept[k]) {
                chunk.setBlockState(pos, kept[k], false);
            }
        }
    }

    // How far a column's top stands over its lowest neighbour.
    static int drop(SoulsLand land, SoulsLand.Tile t, int x, int z) {
        int top = top(land, t, x, z);
        return top - Math.min(Math.min(top(land, t, x - 1, z), top(land, t, x + 1, z)), Math.min(top(land, t, x, z - 1), top(land, t, x, z + 1)));
    }

    private static int top(SoulsLand land, SoulsLand.Tile t, int x, int z) {
        return x >> 4 == t.cx && z >> 4 == t.cz ? t.top[(x & 15) << 4 | z & 15] : land.top(x, z);
    }

    private static void column(SoulsLand land, SoulsLand.Tile t, ChunkAccess chunk, int x, int z, int i, int k) {
        int top = t.top[i], drop = drop(land, t, x, z);
        double n2 = wave(x, z, 22, 3, 902), n3 = wave(x, z, 8, 2, 903);
        boolean wet = top < SoulsLand.SEA, shore = wet || top == SoulsLand.SEA && drop > 0, mixed = t.whole[i] < .8f;
        Block head = Blocks.GRASS_BLOCK, bed = Blocks.STONE;
        Block[] bands = null;
        int shift = 0;
        boolean soil = true;
        switch (k) {
            case SoulsLand.LANDS -> {
                double f = wave(x, z, 5, 1, 507);
                bed = f < -.5 ? Blocks.GRANITE : f > .45 ? Blocks.PACKED_MUD : f > .1 ? Blocks.SMOOTH_SANDSTONE : Blocks.SANDSTONE;
                if (shore) {
                    head = wet && n2 > 0 ? Blocks.GRAVEL : Blocks.SAND;
                } else if (drop > 2) {
                    head = Blocks.SMOOTH_SANDSTONE;
                } else if (mixed && n2 > .28 || wave(x, z, 26, 2, 506) > .60) {
                    head = n3 > .1 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT;
                }
            }
            case SoulsLand.DESERT -> {
                bands = RED;
                shift = (int) Math.rint(n2 * 2.2);
                soil = false;
                head = drop > 1 ? Blocks.RED_SANDSTONE : mixed && n3 > .3 ? Blocks.COARSE_DIRT
                        : wave(x, z, 30, 2, 706) > .45 ? Blocks.SMOOTH_RED_SANDSTONE : Blocks.RED_SAND;
            }
            case SoulsLand.PAOZU -> {
                double f = wave(x, z, 5, 1, 405);
                bed = f < -.55 ? Blocks.MOSSY_COBBLESTONE : f > .5 ? Blocks.CALCITE : f > .15 ? Blocks.ANDESITE : Blocks.STONE;
                if (shore) {
                    head = wet && n2 <= 0 ? Blocks.GRAVEL : Blocks.SAND;
                } else if (drop > 3 && n3 <= .25) {
                    head = Blocks.STONE;
                }
            }
            case SoulsLand.KARIN -> head = wet ? Blocks.SAND : mixed && n2 > .3 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK;
            default -> head = wet ? Blocks.GRAVEL : Blocks.GRASS_BLOCK;
        }
        int foot = top - drop, low = Math.max(chunk.getMinBuildHeight() + 6, Math.min(top - 7, foot - 3));
        LevelChunkSection section = null;
        int at = Integer.MIN_VALUE, lx = x & 15, lz = z & 15;
        for (int y = top; y >= low; y--) {
            if (y >> 4 != at) {
                at = y >> 4;
                section = chunk.getSection(chunk.getSectionIndex(y));
            }
            BlockState there = section.getBlockState(lx, y & 15, lz);
            if (there.isAir() || !there.getFluidState().isEmpty()) {
                continue;
            }
            Block block;
            if (y == top) {
                block = head == Blocks.RED_SANDSTONE ? RED[Math.floorMod(y + shift, RED.length)] : head;
            } else if (soil && y > top - 4 && y <= foot) {
                // earth under the grass, where no cliff shows it
                block = head == Blocks.SAND || head == Blocks.GRAVEL ? head : Blocks.DIRT;
            } else if (bands != null) {
                block = RED[Math.floorMod(y + shift, RED.length)];
            } else {
                block = bed;
            }
            section.setBlockState(lx, y & 15, lz, block.defaultBlockState(), false);
        }
    }

    // A column of the biomes made anew, as SoulsGround says.
    private static void made(SoulsLand land, SoulsLand.Tile t, ChunkAccess chunk, int x, int z, int i, int k) {
        int top = t.top[i], drop = drop(land, t, x, z), foot = top - drop, low = Math.max(chunk.getMinBuildHeight() + 6, Math.min(top - 7, foot - 3));
        SoulsGround.Column c = SoulsGround.column(land, t, x, z, i, k, top, drop);
        LevelChunkSection section = null;
        int at = Integer.MIN_VALUE, lx = x & 15, lz = z & 15;
        for (int y = top; y >= low; y--) {
            if (y >> 4 != at) {
                at = y >> 4;
                section = chunk.getSection(chunk.getSectionIndex(y));
            }
            BlockState there = section.getBlockState(lx, y & 15, lz);
            if (there.isAir() || !there.getFluidState().isEmpty()) {
                continue;
            }
            BlockState block = y == top ? c.head : c.soil != null && y > top - 4 && y <= foot ? c.soil : c.bed;
            section.setBlockState(lx, y & 15, lz, c.at(x, y, z, block), false);
        }
        if (c.lid != null) {
            section = chunk.getSection(chunk.getSectionIndex(SoulsLand.SEA - 1));
            section.setBlockState(lx, SoulsLand.SEA - 1 & 15, lz, c.lid, false);
        }
        for (int y = top + 1; y <= c.up; y++) {
            section = chunk.getSection(chunk.getSectionIndex(y));
            section.setBlockState(lx, y & 15, lz, c.head, false);
        }
    }
}
