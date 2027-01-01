// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

// What the biomes' own features ask in a world of the new land (SoulsWorld.land not null) and never in an older one: whether a tree or a
// rock fits a spot, by the rules of the preview (tools/mundo/mata.py, cresce), and the closed twin of a leaf.
final class Looks {
    private static final Map<Block, Block> CLOSED = new ConcurrentHashMap<>();

    private Looks() {
    }

    // Level enough round the spot (nine columns, no farther than 9 blocks), between two heights over the sea, and the biome all around at
    // "ring" blocks, so nothing comes out cut at the biome's edge.
    static boolean fits(SoulsLand land, int biome, int x, int z, int ring, int reach, int slope, int low, int high) {
        if (land.biome(x, z) != biome || land.built(x, z)) {
            return false;
        }
        for (int a = 0; a < 8 && ring > 0; a++) {
            if (land.biome(x + (int) Math.round(Math.cos(a * Math.PI / 4) * ring), z + (int) Math.round(Math.sin(a * Math.PI / 4) * ring)) != biome) {
                return false;
            }
        }
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, d = Math.min(reach, 9);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                int y = land.ground(x + a * d / 2, z + b * d / 2) - SoulsLand.SEA;
                lo = Math.min(lo, y);
                hi = Math.max(hi, y);
                if (hi - lo > slope || lo < low || hi > high) {
                    return false;
                }
            }
        }
        return true;
    }

    // The steepest the ground gets two blocks round a spot.
    static int slope(SoulsLand land, int x, int z) {
        int y = land.ground(x, z);
        return Math.max(Math.max(Math.abs(land.ground(x + 2, z) - y), Math.abs(land.ground(x - 2, z) - y)),
                Math.max(Math.abs(land.ground(x, z + 2) - y), Math.abs(land.ground(x, z - 2) - y)));
    }

    // Room for a great place: the biome all around at "reach", and the ground, on two rings inside it, never farther than "slope" from the
    // middle's, which stands between two heights over the sea.
    static boolean level(SoulsLand land, int biome, int x, int z, int reach, int slope, int low, int high) {
        if (!fits(land, biome, x, z, reach, 9, slope, low, high)) {
            return false;
        }
        int y = land.ground(x, z);
        for (int a = 0; a < 16; a++) {
            double t = a * Math.PI / 8, r = reach * (a % 2 == 0 ? .42 : .75);
            int g = land.ground(x + (int) Math.round(Math.cos(t) * r), z + (int) Math.round(Math.sin(t) * r));
            if (Math.abs(g - y) > slope || g < SoulsLand.SEA + low - 1) {
                return false;
            }
        }
        return true;
    }

    // Whether the biome's own things may take root at a place: in that biome, and clear of what was made from zero in its middle (Lugar).
    static boolean wild(net.minecraft.world.level.chunk.ChunkGenerator generator, net.minecraft.world.level.levelgen.RandomState random, int x, int y, int z,
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biome) {
        SoulsLand land = SoulsWorld.land(generator, random);
        return (land == null || !land.placed(x, z, 24)) && generator.getBiomeSource().getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(x),
                net.minecraft.core.QuartPos.fromBlock(y), net.minecraft.core.QuartPos.fromBlock(z), random.sampler()).is(biome);
    }

    // The same for a column already known to be in the biome.
    static boolean free(SoulsLand land, int x, int z) {
        return land == null || !land.placed(x, z, 24);
    }

    // How far a column stands over its lowest neighbour.
    static int drop(SoulsLand land, int x, int z) {
        int top = land.ground(x, z);
        return top - Math.min(Math.min(land.ground(x - 1, z), land.ground(x + 1, z)), Math.min(land.ground(x, z - 1), land.ground(x, z + 1)));
    }

    // The leaf with its holes shut (blocks "_cheia"), when it has one; any other block as it is.
    static BlockState closed(BlockState state) {
        Block to = CLOSED.computeIfAbsent(state.getBlock(), b -> {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b), full = id.withSuffix("_cheia");
            return BuiltInRegistries.BLOCK.containsKey(full) ? BuiltInRegistries.BLOCK.get(full) : b;
        });
        if (to == state.getBlock()) {
            return state;
        }
        BlockState out = to.withPropertiesOf(state);
        return out.hasProperty(LeavesBlock.PERSISTENT) ? out.setValue(LeavesBlock.PERSISTENT, true) : out;
    }
}
