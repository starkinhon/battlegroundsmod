// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import com.mojang.serialization.Codec;
import com.starkinhon.battlegroundsmod.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// What grows and lies on the Dragon Ball lands of the Souls world made anew, as in the preview's pieces (tools/mundo: terras.py,
// paozu.py, karin.py, deserto.py, fronteira.py): round crowns, crooked pines on the needles, bushes, boulders, the desert's cactus,
// grass and flowers. Each chunk draws the ones that stand in it; none reaches past the next chunk. Everything comes from the position.
public final class SoulsWoodsFeature extends Feature<NoneFeatureConfiguration> {
    private static final Block[] TAN = {Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.PACKED_MUD,
            Blocks.PACKED_MUD, Blocks.SANDSTONE, Blocks.SANDSTONE};
    private static final Block[] RED = {Blocks.RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
            Blocks.SMOOTH_RED_SANDSTONE};

    public SoulsWoodsFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        SoulsLand land = SoulsWorld.land(level.getLevel());
        if (land == null) {
            return false;
        }
        SoulsLand.Tile t = land.tile(context.origin().getX() >> 4, context.origin().getZ() >> 4);
        boolean lands = false, karin = false, paozu = false, desert = false, colony = false;
        for (byte k : t.skin) {
            lands |= k == SoulsLand.LANDS;
            karin |= k == SoulsLand.KARIN;
            paozu |= k == SoulsLand.PAOZU;
            desert |= k == SoulsLand.DESERT;
            colony |= k == SoulsLand.COLONY;
        }
        if (!lands && !karin && !paozu && !desert && !colony) {
            return false;
        }
        Pen pen = new Pen(level, land, t);
        if (lands) {
            pen.grid(9, 7, 71, pen::lands);
        }
        if (karin) {
            pen.grid(7, 5, 81, pen::karin);
        }
        if (paozu) {
            pen.grid(8, 6, 51, pen::paozu);
        }
        if (desert) {
            pen.grid(11, 8, 91, pen::desert);
        }
        int seed = (int) (level.getSeed() ^ (level.getSeed() >>> 32));
        for (int b : new int[] {SoulsLand.LANDS, SoulsLand.KARIN, SoulsLand.PAOZU, SoulsLand.DESERT, SoulsLand.COLONY}) {
            Stamps.grow(level, land, t.cx, t.cz, b, (x, z, r) -> b != SoulsLand.COLONY || !ColoniaFeature.ruins(context.chunkGenerator(), level, x, z, r + 8));
        }
        pen.plants();
        return true;
    }

    private interface Grower {
        void at(int x, int y, int z, int skin, double a, double b, double c);
    }

    private static final class Pen {
        final WorldGenLevel level;
        final SoulsLand land;
        final SoulsLand.Tile t;
        final int x0, z0;
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        final BlockState leaf = ModBlocks.FULL_LEAVES.get().defaultBlockState(), light = ModBlocks.FULL_LEAVES_LIGHT.get().defaultBlockState();

        Pen(WorldGenLevel level, SoulsLand land, SoulsLand.Tile t) {
            this.level = level;
            this.land = land;
            this.t = t;
            x0 = t.cx << 4;
            z0 = t.cz << 4;
        }

        // One try to a cell of the grid, anywhere in its first "wide" blocks, for the cells whose spot is in this chunk.
        void grid(int cell, int wide, int seed, Grower grower) {
            for (int i = Math.floorDiv(x0 - cell, cell); i <= Math.floorDiv(x0 + 15, cell); i++) {
                for (int k = Math.floorDiv(z0 - cell, cell); k <= Math.floorDiv(z0 + 15, cell); k++) {
                    double a = h32(i, k, seed), b = h32(i, k, seed + 1), c = h32(i, k, seed + 2);
                    int x = (int) Math.rint(i * cell + a * wide), z = (int) Math.rint(k * cell + b * wide);
                    if (x >> 4 != t.cx || z >> 4 != t.cz) {
                        continue;
                    }
                    int n = (x & 15) << 4 | z & 15, y = t.top[n];
                    if (y <= SoulsLand.SEA || land.built(x, z) || !level.getBlockState(pos.set(x, y + 1, z)).canBeReplaced()
                            || level.getBlockState(pos.set(x, y, z)).isAir()) {
                        continue;
                    }
                    grower.at(x, y, z, t.skin[n], a, b, c);
                }
            }
        }

        private boolean grass(int x, int y, int z) {
            return level.getBlockState(pos.set(x, y, z)).is(Blocks.GRASS_BLOCK);
        }

        void lands(int x, int y, int z, int skin, double a, double b, double c) {
            if (skin != SoulsLand.LANDS || SoulsSkin.drop(land, t, x, z) > 2 || !grass(x, y, z)) {
                return;
            }
            double wood = wave(x, z, 60, 3, 901) - wave(x, z, 22, 3, 902) * .5;
            if (c < .05 + .75 * Math.max(0, wood)) {
                crown(x, y, z, 6 + (int) (a * 5), 3.6 + 2 * b);
            } else if (c > .90) {
                boulder(x, y, z, 1.4 + 2.2 * b, TAN);
            } else if (c > .84) {
                ball(x, y + 1, z, 1.4 + b * 1.4, 1.2, leaf);
                ball(x + 2, y + 1, z + 1, 1.1 + a, 1.2, light);
            }
        }

        void karin(int x, int y, int z, int skin, double a, double b, double c) {
            if (skin != SoulsLand.KARIN || !grass(x, y, z)) {
                return;
            }
            if (c < .62) {
                crown(x, y, z, 7 + (int) (a * 7), 3.4 + 1.8 * b);
            } else if (c < .74) {
                pine(x, y, z, 14 + (int) (a * 9), 63);
            } else if (c < .84) {
                ball(x, y + 1, z, 1.3 + b * 1.2, 1.2, light);
            }
        }

        void paozu(int x, int y, int z, int skin, double a, double b, double c) {
            if (skin != SoulsLand.PAOZU || !grass(x, y, z)) {
                return;
            }
            int drop = SoulsSkin.drop(land, t, x, z);
            boolean high = y - SoulsLand.SEA > 24;
            if (high && c < .62 && drop < 3) {
                pine(x, y, z, 8 + (int) (a * 7), 61);
            } else if (!high && c < .20 + .45 * Math.max(0, wave(x, z, 110, 3, 401) + wave(x, z, 34, 3, 402))) {
                crown(x, y, z, 7 + (int) (a * 6), 3.6 + 2 * b);
            } else if (!high && c > .93) {
                pine(x, y, z, 14 + (int) (a * 8), 61);
            } else if (c > .6 && drop < 6) {
                ball(x, y + 1, z, 1.3 + b * 1.3, 1.2, leaf);
            }
        }

        void desert(int x, int y, int z, int skin, double a, double b, double c) {
            if (skin != SoulsLand.DESERT || SoulsSkin.drop(land, t, x, z) > 2) {
                return;
            }
            if (c < .10) {
                boulder(x, y, z, 1.5 + 2.6 * b, RED);
            } else if (c < .17) {
                BlockState green = Blocks.GREEN_TERRACOTTA.defaultBlockState();
                for (int j = 1; j <= 4 + (int) (a * 4); j++) {
                    set(x, y + j, z, green);
                }
                for (int j = 1; j <= 2; j++) {
                    set(x - j, y + 3, z, green);
                    set(x + j, y + 2, z, green);
                    set(x - 2, y + 3 + j, z, green);
                    set(x + 2, y + 2 + j, z, green);
                }
            }
        }

        // Grass and flowers.
        void plants() {
            for (int i = 0; i < 256; i++) {
                int x = x0 + (i >> 4), z = z0 + (i & 15), y = t.top[i], k = t.skin[i];
                if (y <= SoulsLand.SEA || k != SoulsLand.LANDS && k != SoulsLand.KARIN && k != SoulsLand.PAOZU && k != SoulsLand.DESERT && k != SoulsLand.COLONY) {
                    continue;
                }
                Block plant = plant(x, z, k);
                if (plant == null || !level.isEmptyBlock(pos.set(x, y + 1, z)) || !level.getBlockState(pos.set(x, y, z)).is(k == SoulsLand.DESERT ? Blocks.RED_SAND : Blocks.GRASS_BLOCK)) {
                    continue;
                }
                level.setBlock(pos.set(x, y + 1, z), plant.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }

        private static Block plant(int x, int z, int k) {
            if (k == SoulsLand.DESERT) {
                return h32(x, z, 61) < .012 ? Blocks.DEAD_BUSH : null;
            }
            if (k == SoulsLand.COLONY && wave(x, z, 30, 2, 904) > -.1) {
                // nobody has cut it since the barrier fell
                double w = h32(x, z, 62);
                return w < .30 ? Blocks.SHORT_GRASS : w < .38 ? Blocks.FERN : w > .985 ? Blocks.DEAD_BUSH : null;
            }
            boolean karin = k == SoulsLand.KARIN;
            double r = h32(x, z, 41);
            if (r < (karin ? .16 : .11)) {
                return Blocks.SHORT_GRASS;
            }
            if (r > .93) {
                double n2 = wave(x, z, 22, 3, 902);
                if (karin) {
                    return n2 > .1 ? Blocks.FERN : r > .985 ? Blocks.OXEYE_DAISY : null;
                }
                return r > .95 ? n2 > .25 ? Blocks.DANDELION : n2 < -.25 ? Blocks.OXEYE_DAISY : null : null;
            }
            return r > .90 && wave(x, z, 8, 2, 903) > .3 ? Blocks.POPPY : null;
        }

        private void set(int x, int y, int z, BlockState state) {
            if (level.getBlockState(pos.set(x, y, z)).canBeReplaced()) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
        }

        // A ball of leaves (paozu.py, ball): only in the air.
        private void ball(double cx, double cy, double cz, double q, double squash, BlockState state) {
            for (int x = (int) Math.floor(cx - q); x <= (int) Math.ceil(cx + q); x++) {
                for (int z = (int) Math.floor(cz - q); z <= (int) Math.ceil(cz + q); z++) {
                    double dx = x + .5 - cx, dz = z + .5 - cz, r = q * q - dx * dx - dz * dz;
                    if (r <= 0) {
                        continue;
                    }
                    for (int y = (int) Math.floor(cy - q); y <= (int) Math.ceil(cy + q); y++) {
                        double dy = (y + .5 - cy) * squash;
                        if (dy * dy < r) {
                            set(x, y, z, state);
                        }
                    }
                }
            }
        }

        // The round tree (paozu.py, copa).
        private void crown(int x, int y0, int z, int tall, double q) {
            BlockState log = Blocks.OAK_LOG.defaultBlockState();
            int w = tall > 9 ? 1 : 0;
            for (int i = 0; i <= w; i++) {
                for (int k = 0; k <= w; k++) {
                    // down to the ground where it falls away under the thick trunk
                    for (int y = Math.min(y0, land.top(x + i, z + k)) + 1; y <= y0 + tall; y++) {
                        set(x + i, y, z + k, log);
                    }
                }
            }
            for (int k = 0; k < 5; k++) {
                double a = k * 1.257 + x;
                ball(x + Math.cos(a) * q * .55, y0 + tall + (k % 2) * q * .35, z + Math.sin(a) * q * .55, q * .72, 1.15, leaf);
            }
            ball(x + .5, y0 + tall + q * .55, z + .5, q * .75, 1.2, light);
        }

        // The crooked mountain pine (paozu.py, pinheiro): flat pads of needles on a bent trunk.
        private void pine(int x, int y0, int z, int tall, int seed) {
            BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
            double a = h32(x, z, seed) * 6.28, px = x + .5, pz = z + .5;
            for (int y = 1; y <= tall; y++) {
                double u = (double) y / tall, lean = Math.sin(u * 2.6) * tall * .16, qx = px + Math.cos(a) * lean, qz = pz + Math.sin(a) * lean;
                double r = tall > 14 && u < .5 ? .9 : .6;
                for (int i = (int) Math.floor(qx - 1); i <= (int) Math.ceil(qx + 1); i++) {
                    for (int k = (int) Math.floor(qz - 1); k <= (int) Math.ceil(qz + 1); k++) {
                        if (Math.abs(i + .5 - qx) < r && Math.abs(k + .5 - qz) < r) {
                            trunk(i, y0 + y, k, log);
                        }
                    }
                }
                if (u > .45 && y % Math.max(2, tall / 6) == 0) {
                    double b = a + y * 2.1, e = (1.25 - u) * tall * .34 + 1.4;
                    ball(qx + Math.cos(b) * e * .5, y0 + y + .5, qz + Math.sin(b) * e * .5, e, 2.4, leaf);
                }
            }
            double lean = Math.sin(2.6) * tall * .16;
            ball(px + Math.cos(a) * lean, y0 + tall + 1, pz + Math.sin(a) * lean, tall * .13 + 1.3, 1.7, light);
        }

        private void trunk(int x, int y, int z, BlockState log) {
            BlockState there = level.getBlockState(pos.set(x, y, z));
            if (there.canBeReplaced() || there == leaf || there == light) {
                level.setBlock(pos, log, Block.UPDATE_CLIENTS);
            }
        }

        private void boulder(int x, int y0, int z, double s, Block[] of) {
            double p0 = h32(x, z, 95) * 6, p1 = h32(x, z, 96) * 6;
            int q = (int) Math.ceil(s * 1.3);
            for (int i = x - q; i <= x + q; i++) {
                for (int k = z - q; k <= z + q; k++) {
                    double dx = (i + .5 - x) / s, dz = (k + .5 - z) / s, a = Math.atan2(dz, dx);
                    for (int y = y0 - 2; y <= y0 + (int) Math.ceil(s); y++) {
                        double dy = (y + .5 - y0) / (s * .8);
                        if (dx * dx + dy * dy + dz * dz < 1 + .22 * Math.sin(a * 3 + p0) + .12 * Math.sin(a * 5 + p1 + y)) {
                            if (y > y0) {
                                set(i, y, k, of[(int) (h32(i * 31L + y, k, 97) * of.length)].defaultBlockState());
                            } else {
                                // its foot: where the ground falls away beside it
                                set(i, y, k, of[0].defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
    }
}
