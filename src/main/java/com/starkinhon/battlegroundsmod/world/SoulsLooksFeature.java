// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;
import static com.starkinhon.battlegroundsmod.world.Sculpt.mix;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.serialization.Codec;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

// What the new look of the biomes has and the mod's own features did not (Stark 2026-12-31, the preview "biomas"; tools/mundo: naruto.py,
// jujutsu.py, dragao.py): the bent pines on the walls, the bows of rock, the falls, the crystals of the north, the striped pillars, the
// reefs, the leaves large as roofs, and the small plants over it all. Runs last among what grows, once per chunk, and draws the chunk's
// part of each thing that reaches it, from the position alone. Only in the worlds with the new land.
public final class SoulsLooksFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEA = SoulsLand.SEA;
    // The places worth keeping (a fall, a ship), by cell; NONE where a cell has none.
    private static final Cache<Long, int[]> SPOTS = CacheBuilder.newBuilder().maximumSize(8192).build();
    private static final int[] NONE = {};
    private static final ResourceKey<LootTable> TREASURE = loot("chests/shipwreck_treasure"), SUPPLY = loot("chests/shipwreck_supply");

    private static ResourceKey<LootTable> loot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(name));
    }

    public SoulsLooksFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        SoulsLand land = SoulsWorld.land(level.getLevel());
        if (land == null) {
            return false;
        }
        int cx = context.origin().getX() >> 4, cz = context.origin().getZ() >> 4;
        SoulsLand.Tile t = land.tile(cx, cz);
        int near = 0, here = 0;
        for (byte b : t.biome) {
            here |= 1 << b;
        }
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                near |= 1 << land.biome((cx << 4) + 8 + a * 26, (cz << 4) + 8 + b * 26);
            }
        }
        near |= here;
        Pen pen = new Pen(level, land, t, context);
        for (int b = 0; b < 32; b++) {
            if ((near & 1 << b) != 0 && SoulsGround.has(b)) {
                pen.biome = b;
                pen.grow();
                Stamps.grow(level, land, cx, cz, b, pen::room);
            }
        }
        pen.plants();
        return true;
    }

    private interface Grower {
        void at(int x, int z, int y, double a, double b, double c, double d);
    }

    private interface Search {
        int[] find();
    }

    private static BlockState of(String name) {
        return SoulsGround.of(name);
    }

    // The small plants of a column, in the order they are sown: the first that takes stays.
    private static final class Sown {
        int x, z;
        BlockState out;

        void plant(boolean where, double chance, String name, int seed) {
            if (out == null && where && h32(x, z, seed) < chance) {
                out = of(name);
            }
        }

        void petals(boolean where, double chance, int amount, Direction way, int seed) {
            if (out == null && where && h32(x, z, seed) < chance) {
                out = Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, amount).setValue(PinkPetalsBlock.FACING, way);
            }
        }
    }

    private static final Sculpt.Paint RIVER_ROCK = mix("pedra_da_estatua 2 andesite 1 moss_block 1"), PITCH_ROCK = mix("deepslate 2 tuff 1 stone 1"),
            PITCH_MOSS = mix("deepslate 2 tuff 2 moss_block 1"), PITCH_BOW = mix("deepslate 3 tuff 2 stone 2 cobbled_deepslate 1"), TEMPLE_ROCK = mix("stone 2 mossy_cobblestone 2 andesite 1"),
            FALL_ROCK = mix("mossy_cobblestone 1 stone 1"), KYOTO_ROCK = mix("mossy_cobblestone 2 stone 2 moss_block 1"), SWAMP_ROCK = mix("mossy_cobblestone 2 moss_block 1 tuff 1"),
            WHITE_ROCK = mix("smooth_sandstone 2 sandstone 2 calcite 2 diorite 1"), FIRE_ROCK = mix("basalto_escuro_do_jogo 2 basalto_do_jogo 2 basalto_rachado_de_magma 1"),
            GARDEN_ROCK = mix("mossy_cobblestone 2 moss_block 2"), BLACK_ROCK = mix("blackstone 2 deepslate 2 veio_amaldicoado 1"), ICE = mix("packed_ice 3 blue_ice 1"),
            ICE_ROCK = mix("packed_ice 3 snow_block 2"), NORTH_ROCK = mix("stone 2 andesite 1 tuff 1"), CRATER_ROCK = mix("smooth_sandstone 2 packed_mud 1 terracotta 1"),
            PEAK_ROCK = mix("smooth_sandstone 3 terracotta 1 sandstone 2"), SEA_ROCK = mix("stone 3 andesite 2 mossy_cobblestone 1 calcite 1"), SAND_ROCK = mix("sandstone 2 smooth_sandstone 1"),
            ISLET = mix("moss_block 4 mossy_cobblestone 1");
    private static final BlockState WATER = Blocks.WATER.defaultBlockState(), MOSS = Blocks.MOSS_BLOCK.defaultBlockState();

    private static final class Pen {
        final WorldGenLevel level;
        final SoulsLand land;
        final SoulsLand.Tile t;
        final FeaturePlaceContext<NoneFeatureConfiguration> context;
        final Sculpt s;
        final int x0, z0, worldKey;
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int biome;
        private List<int[]> keep = List.of();

        Pen(WorldGenLevel level, SoulsLand land, SoulsLand.Tile t, FeaturePlaceContext<NoneFeatureConfiguration> context) {
            this.level = level;
            this.land = land;
            this.t = t;
            this.context = context;
            s = new Sculpt(level, land, t.cx, t.cz);
            x0 = t.cx << 4;
            z0 = t.cz << 4;
            long seed = level.getSeed();
            worldKey = (int) (seed ^ (seed >>> 32));
        }

        // Once to each cell, at a spot of its own; every spot of the biome within reach of the chunk. y: the land's top there.
        void grid(int cell, int wide, int seed, int reach, Grower grower) {
            for (int i = Math.floorDiv(x0 - reach - wide, cell); i <= Math.floorDiv(x0 + 15 + reach, cell); i++) {
                for (int k = Math.floorDiv(z0 - reach - wide, cell); k <= Math.floorDiv(z0 + 15 + reach, cell); k++) {
                    double a = h32(i, k, seed), b = h32(i, k, seed + 1);
                    int x = (int) Math.rint(i * cell + a * wide), z = (int) Math.rint(k * cell + b * wide);
                    if (!s.near(x, z, reach) || land.biome(x, z) != biome || land.built(x, z)) {
                        continue;
                    }
                    grower.at(x, z, land.ground(x, z) - SEA, a, b, h32(i, k, seed + 2), h32(i, k, seed + 3));
                }
            }
        }

        // The great places round here, that the small things keep off.
        private void keep(int reach) {
            keep = new ArrayList<>();
            ServerLevel world = level.getLevel();
            Ahead.Place p = new Ahead.Place(world, context.chunkGenerator(), world.getChunkSource().randomState(), worldKey, x0, z0, x0 + 15, z0 + 15);
            try {
                switch (biome) {
                    case SoulsLand.VALLEY -> EndValleyFeature.sites(p, reach, keep);
                    case SoulsLand.TEMPLES -> TemploFeature.sites(p, reach, keep);
                    case SoulsLand.KYOTO -> KyotoFeature.sites(p, reach, keep);
                    case SoulsLand.VILLAGE -> AldeiaFeature.sites(p, reach, keep);
                    case SoulsLand.DAGON -> DagonFeature.sites(p, reach, keep);
                    case SoulsLand.JOGO -> JogoFeature.sites(p, reach, keep);
                    case SoulsLand.HANAMI -> HanamiFeature.sites(p, reach, keep);
                    case SoulsLand.BLACK -> FlorestaNegraFeature.sites(p, reach, keep);
                    default -> {
                    }
                }
            } catch (ExecutionException e) {
                BattlegroundsMod.LOGGER.warn("The great places near {} {} are not known", x0, z0, e);
            }
        }

        private boolean clear(double x, double z, double more) {
            for (int[] k : keep) {
                if (Math.hypot(x - k[0], z - k[1]) < k[2] + more) {
                    return false;
                }
            }
            return true;
        }

        // For what the places made from zero lend to the rest of their lands (Stamps).
        private boolean room(int x, int z, int r) {
            return switch (biome) {
                case SoulsLand.LEAF -> LeafForestFeature.clear(land, level.getSeed(), x, z, r);
                case SoulsLand.DEATH -> DeathForestFeature.clear(land, level.getSeed(), x, z, 9 + r);
                default -> clear(x, z, r - 12);
            };
        }

        private int[] spot(int kind, long i, long k, Search search) {
            try {
                return SPOTS.get((i << 34) ^ ((k & 0x3FFFFFFL) << 8) ^ kind ^ worldKey * 0x9E3779B97F4A7C15L, search::find);
            } catch (ExecutionException e) {
                return NONE;
            }
        }

        private int drop(int x, int z) {
            return Looks.drop(land, x, z);
        }

        void grow() {
            keep = List.of();
            switch (biome) {
                case SoulsLand.DEATH -> grid(62, 44, 1260, 21, this::log);
                case SoulsLand.VALLEY -> valley();
                case SoulsLand.MYOBOKU -> {
                    grid(26, 20, 1550, 26, this::greatLeaf);
                    grid(12, 10, 1560, 14, this::toads);
                }
                case SoulsLand.MIST_SEA -> {
                    grid(9, 8, 1620, 14, this::mist);
                    grid(88, 60, 1630, 22, (x, z, y, a, b, c, d) -> {
                        if (c <= .5 && y > -40 && y < -3) {
                            double h = 20 + 12 * d;
                            s.bow(x, z, a * 6.28, 10 + 4 * b, -14, h * 1.35, h * 1.5, 5.2, 4, PITCH_BOW);
                        }
                    });
                }
                case SoulsLand.WIND -> oasis();
                case SoulsLand.TEMPLES -> {
                    keep(92);
                    grid(9, 8, 2140, 13, this::temples);
                    falls(60, 2150, 34, 13);
                }
                case SoulsLand.KYOTO -> {
                    keep(106);
                    grid(9, 8, 2250, 7, (x, z, y, a, b, c, d) -> {
                        if (c <= .66 || y < 2 || !clear(x, z, -12) || !s.level(x, z, 3, true)) {
                            return;
                        }
                        if (c > .86) {
                            s.rock(x, y, z, 1.6 + 2.2 * b, KYOTO_ROCK);
                        } else {
                            s.bush(x, y, z, a, b, d < .333 ? Sculpt.RED : d < .667 ? Sculpt.ORANGE : Sculpt.CEDAR);
                        }
                    });
                    islets();
                }
                case SoulsLand.VILLAGE -> {
                    keep(114);
                    grid(11, 9, 2340, 12, (x, z, y, a, b, c, d) -> {
                        if (c >= .40 || !clear(x, z, -16) || !s.level(x, z, 4, true)) {
                            return;
                        }
                        if (c < .16) {
                            double t = a * 6.28, e = 5 + 4 * b, w = Math.max(y, 0);
                            s.limb(1.5, 1, Sculpt.of("casca_de_cipreste"), Sculpt.p(x - Math.cos(t) * e, w + .6, z - Math.sin(t) * e), Sculpt.p(x + Math.cos(t) * e, w + 1.2, z + Math.sin(t) * e));
                        } else if (y > 0 && c < .30) {
                            s.bush(x, y, z, a, b, Sculpt.CYPRESS);
                        } else if (y > 0) {
                            s.rock(x, y, z, 1.6 + 2 * b, SWAMP_ROCK);
                        }
                    });
                }
                case SoulsLand.DAGON -> {
                    keep(86);
                    grid(60, 44, 2430, 20, this::whiteRock);
                }
                case SoulsLand.JOGO -> {
                    keep(50);
                    grid(12, 10, 2540, 11, (x, z, y, a, b, c, d) -> {
                        if (c >= .27 || !SoulsGround.cold(land, x, z) || !clear(x, z, 0) || !s.level(x, z, 3, true)) {
                            return;
                        }
                        if (c < .20) {
                            s.rock(x, y, z, 1.6 + 3 * b, FIRE_ROCK);
                        } else {
                            double h = 7 + d * 12, ct = Math.cos(a * 6.28) * .25, st = Math.sin(a * 6.28) * .25;
                            s.fill(x - 7, y - 2, z - 7, x + 7, y + h, z + 7, (X, Y, Z) -> Math.hypot(X - x - ct * (Y - y), Z - z - st * (Y - y)) < (2.6 + b) * (1.02 - (Y - y) / h),
                                    Sculpt.of("basalto_escuro_do_jogo"), Sculpt.Where.ANY);
                        }
                    });
                }
                case SoulsLand.HANAMI -> {
                    keep(62);
                    garden();
                }
                case SoulsLand.BLACK -> {
                    keep(66);
                    grid(11, 9, 2740, 9, this::black);
                }
                case SoulsLand.NORTH -> {
                    grid(46, 32, 3140, 24, (x, z, y, a, b, c, d) -> {
                        if (great(x, z, y)) {
                            s.crystal(x, z, Math.max(y, 0), 6 + (int) (b * 3), 17 + 9 * d, 2.7 + 1.1 * c, a * 6.28);
                        }
                    });
                    grid(8, 7, 3150, 15, this::north);
                    grid(54, 36, 3160, 20, (x, z, y, a, b, c, d) -> {
                        if (c <= .6 && (y < 0 || y > 3 && glacier(x, z))) {
                            double h = 13 + 7 * d;
                            s.bow(x, z, a * 6.28, 9 + 4 * b, Math.max(y, -3) - 6, y + h * 1.35, y + h * 1.5, 3.8, 2.8, ICE);
                        }
                    });
                }
                case SoulsLand.PEAKS -> peaks();
                case SoulsLand.SOUTH_SEA -> south();
                default -> {
                }
            }
        }

        // ---- Naruto

        // The Floresta da Morte's fallen giants, hollow, crossing the pools.
        private void log(int x, int z, int y, double a, double b, double c, double d) {
            if (c > .55) {
                return;
            }
            double t = a * 6.28, u = Math.cos(t) * 15, w = Math.sin(t) * 15;
            long seed = level.getSeed();
            if (!DeathForestFeature.clear(land, seed, x, z, 12) || !DeathForestFeature.clear(land, seed, (int) (x - u), (int) (z - w), 13)
                    || !DeathForestFeature.clear(land, seed, (int) (x + u), (int) (z + w), 13)) {
                return;
            }
            double y1 = Math.max(1, s.emRound(x - u, z - w)) + 2.2, y2 = Math.max(1, s.emRound(x + u, z + w)) + 2.2;
            double[] p = Sculpt.p(x - u, y1, z - w), q = Sculpt.p(x + u, y2, z + w), out = Sculpt.p(x - u * 1.08, y1, z - w * 1.08), far = Sculpt.p(x + u * 1.08, y2, z + w * 1.08);
            s.limb(3.2, 2.7, Sculpt.of("casca_ancestral_musgo"), p, q);
            s.limb(out, far, 1.9, 1.6, Sculpt.of(Blocks.AIR.defaultBlockState()));
        }

        private void valley() {
            keep(116);
            // moss hangs from the lips of the slabs
            for (int x = x0 - 1; x <= x0 + 16; x++) {
                for (int z = z0 - 1; z <= z0 + 16; z++) {
                    if (h32(x, z, 1311) >= .20 || drop(x, z) <= 5 || land.biome(x, z) != biome || !clear(x, z, 0)) {
                        continue;
                    }
                    int y = s.em(x, z);
                    vine(x + 1, z, y, VineBlock.WEST, x, z);
                    vine(x - 1, z, y, VineBlock.EAST, x, z);
                    vine(x, z + 1, y, VineBlock.NORTH, x, z);
                    vine(x, z - 1, y, VineBlock.SOUTH, x, z);
                }
            }
            grid(17, 12, 1330, 9, (x, z, y, a, b, c, d) -> {
                if (c < .5 && Reliefs.valleyRiver(x + land.landX, z + land.landZ) < 17 && clear(x, z, 4)) {
                    s.rock(x, -4, z, 3 + 3.4 * b, RIVER_ROCK, 1.6);
                }
            });
            // the falls from the rim
            for (int i = Math.floorDiv(x0 - 50, 84); i <= Math.floorDiv(x0 + 65, 84); i++) {
                for (int k = Math.floorDiv(z0 - 50, 84); k <= Math.floorDiv(z0 + 65, 84); k++) {
                    int ci = i, ck = k;
                    int[] f = spot(1, i, k, () -> lip(ci, ck));
                    if (f != NONE && s.near(f[0], f[1], 48) && clear(f[0], f[1], 20)) {
                        fall(f[0], f[1], f[2] / 1000., f[3] / 1000., 3.6 + 2.5 * h32(f[0], f[1], 1341));
                    }
                }
            }
        }

        private void vine(int x, int z, int y, BooleanProperty face, int ax, int az) {
            if (!s.in(x, z) || y - s.em(x, z) <= 5) {
                return;
            }
            BlockState v = Blocks.VINE.defaultBlockState().setValue(face, true);
            for (int m = 0; m < 2 + Math.floorMod(ax * 7 + az * 3, 6); m++) {
                if (s.get(x, y - m, z).isAir()) {
                    s.put(x, y - m, z, v);
                }
            }
        }

        // A spot of the gorge's rim where water could fall: from a point near the river, straight away from it, up to the wall.
        // {x, z, the way down to the river in thousandths}
        private int[] lip(int i, int k) {
            for (int t = 0; t < 24; t++) {
                double x = (i + h32(i * 31L + t, k, 1342)) * 84, z = (k + h32(i * 31L + t, k, 1343)) * 84, r = river(x, z);
                if (r > 26) {
                    continue;
                }
                double gx = river(x + 6, z) - river(x - 6, z), gz = river(x, z + 6) - river(x, z - 6), n = Math.hypot(gx, gz);
                if (n < 6) {
                    continue;
                }
                gx /= n;
                gz /= n;
                int last = s.em(x, z);
                for (int e = 2; e < 60; e++) {
                    int px = (int) Math.rint(x + gx * e), pz = (int) Math.rint(z + gz * e), y = s.em(px, pz);
                    if (y > 30 && y - last > 14) {
                        return land.biome(px, pz) == SoulsLand.VALLEY ? new int[] {px, pz, (int) (-gx * 1000), (int) (-gz * 1000)} : NONE;
                    }
                    if (e % 2 == 0) {
                        last = y;
                    }
                }
            }
            return NONE;
        }

        private double river(double x, double z) {
            return Reliefs.valleyRiver(x + land.landX, z + land.landZ);
        }

        // Water over the rim: the lip cut one deep, the sheet down the face, step by step, to the river.
        private void fall(int x, int z, double dx, double dz, double wide) {
            for (double t = -26; t < 44; t += .5) {
                for (double q = -wide; q < wide + .1; q += .5) {
                    double q2 = q + (t < 0 ? 1.6 * Math.sin(t * .23) : 0);
                    int a = (int) Math.rint(x + dx * t - dz * q2), b = (int) Math.rint(z + dz * t + dx * q2);
                    if (!s.in(a, b)) {
                        continue;
                    }
                    int y = s.em(a, b);
                    if (t <= 0) {
                        if (y < 30) {
                            continue;
                        }
                        for (int j = 1; j <= 5; j++) {
                            s.air(a, y + j, b);
                        }
                        s.put(a, y, b, WATER);
                        s.put(a, y - 1, b, of("gravel"));
                    } else if (y >= 0) {
                        int high = Math.max(y + 1, s.emRound(x + dx * (t - 1.6) - dz * q, z + dz * (t - 1.6) + dx * q));
                        for (int j = y + (y > 0 ? 0 : 1); j <= high; j++) {
                            s.put(a, Math.max(j, y + (y > 0 ? 1 : 0)), b, WATER);
                        }
                    }
                }
            }
        }

        private boolean greatLeafHere(int x, int z, int y, double c) {
            return y >= 1 && y <= 28 && c <= .80 && drop(x, z) <= 3 && MyobokuFeature.clear(land, level.getSeed(), x, z, 4);
        }

        private void greatLeaf(int x, int z, int y, double a, double b, double c, double d) {
            if (!greatLeafHere(x, z, y, c)) {
                return;
            }
            // water pours into a pond when one is in reach
            double far = 11 + 4 * b, turn = a * 6.28;
            boolean pours = false;
            for (int q = 0; q < 16 && !pours; q++) {
                double t = q * Math.PI / 8;
                if (s.emRound(x + Math.cos(t) * far, z + Math.sin(t) * far) < -1) {
                    turn = t;
                    pours = true;
                }
            }
            s.greatLeaf(x, z, 18 + (int) (d * 13), far, 6.2 + 2.4 * a, turn, y, pours, c > .70);
        }

        private void toads(int x, int z, int y, double a, double b, double c, double d) {
            if (y < 1) {
                return;
            }
            if (y > 32) {
                if (c < .75 && drop(x, z) < 4) {
                    s.crookedPine(x, z, 7 + (int) (d * 6), y, Sculpt.LEAF);
                }
                return;
            }
            if (c >= .72 || drop(x, z) > 3 || !MyobokuFeature.clear(land, level.getSeed(), x, z, 5)) {
                return;
            }
            for (int i = Math.floorDiv(x - 27, 26); i <= Math.floorDiv(x + 7, 26); i++) {
                for (int k = Math.floorDiv(z - 27, 26); k <= Math.floorDiv(z + 7, 26); k++) {
                    int u = (int) Math.rint(i * 26 + h32(i, k, 1550) * 20), w = (int) Math.rint(k * 26 + h32(i, k, 1551) * 20);
                    if (Math.hypot(x - u, z - w) < 7 && land.biome(u, w) == biome && greatLeafHere(u, w, s.em(u, w), h32(i, k, 1552))) {
                        return;
                    }
                }
            }
            if (c < .13) {
                s.ball(x, z, 3.6 + 4.4 * b, y, (int) (d * 3));
            } else if (c < .40) {
                s.roundTree(x, z, 8 + (int) (d * 7), 4 + 2.4 * b, y, Sculpt.LEAF);
            } else if (c < .52) {
                for (int q = 0; q < 3; q++) {
                    s.greatLeaf(x, z, 5 + 3 * b, 5 + a, 1.9, a * 6.28 + q * 2.09, y, false, d > .85);
                }
            } else if (c < .60) {
                s.mushroom(x, z, 4 + (int) (d * 7), 3 + 2.6 * b, y);
            } else {
                s.heads(Sculpt.LEAF, 1.15, new double[] {x, y + 1.3, z, 2 + b}, new double[] {x + 2, y + 1, z + 1, 1.4 + a});
            }
        }

        private void mist(int x, int z, int y, double a, double b, double c, double d) {
            if (y < 3) {
                if (y > -9 && c < .22) {
                    s.rock(x, y, z, 2.2 + 3 * b, PITCH_ROCK, 1.9);
                }
                return;
            }
            if (c >= .85 || drop(x, z) > 4) {
                return;
            }
            if (y > 24) {
                s.crookedPine(x, z, 7 + (int) (d * 6), y, Sculpt.PINE, .7 + a * .8);
            } else if (c < .50) {
                s.crookedPine(x, z, 9 + (int) (d * 8), y, Sculpt.PINE, .5 + a * 1.2);
            } else if (c < .64) {
                s.fir(x, z, 14 + (int) (d * 9), 3.4 + b, y);
            } else if (c < .74) {
                s.rock(x, y, z, 2 + 2.6 * b, PITCH_MOSS);
            } else if (c < .84) {
                s.heads(Sculpt.PINE, 1.15, new double[] {x, y + 1.2, z, 1.8 + b}, new double[] {x + 2, y + 1, z + 1, 1.3 + a});
            }
        }

        // The palms round each oasis, in clumps (its place: Reliefs.oasis).
        private void oasis() {
            for (long i = (long) Math.floor((x0 + land.landX - 40) / 420); i <= (long) Math.floor((x0 + land.landX + 56) / 420); i++) {
                for (long k = (long) Math.floor((z0 + land.landZ - 40) / 420); k <= (long) Math.floor((z0 + land.landZ + 56) / 420); k++) {
                    double cx = (i + .3 + .4 * h32(i, k, 1751)) * 420, cz = (k + .3 + .4 * h32(i, k, 1752)) * 420;
                    if (Reliefs.oasis(cx, cz) > 60 || !s.near(cx - land.landX, cz - land.landZ, 40)) {
                        continue;
                    }
                    for (int q = 0; q < 8; q++) {
                        double a = h32(q, i * 7 + k, 1740), b = h32(q, i * 7 + k, 1741), c = h32(q, i * 7 + k, 1742), t = q * .785 + a * .5, r = 14.5 + 7 * b;
                        int x = (int) Math.rint(cx - land.landX + Math.cos(t) * r), z = (int) Math.rint(cz - land.landZ + Math.sin(t) * r / 1.2);
                        if (land.biome(x, z) == biome && s.em(x, z) > 0) {
                            s.palm(x, z, s.em(x, z), 8 + (int) (c * 8), a * 6.28, 3 + 2 * b);
                        }
                    }
                }
            }
        }

        // ---- Jujutsu

        private void temples(int x, int z, int y, double a, double b, double c, double d) {
            if (y < 1 || c >= .5 && c <= .93 || !clear(x, z, 0)) {
                return;
            }
            if (drop(x, z) > 4) {
                if (c < .5 && s.level(x, z, 1, true)) {
                    s.crookedPine(x, z, 6 + (int) (d * 5), y, Sculpt.CEDAR);
                }
            } else if (y > 60) {
                if (c < .5) {
                    s.crookedPine(x, z, 7 + (int) (d * 6), y, Sculpt.CEDAR);
                }
            } else if (c > .93 && s.level(x, z, 3, true)) {
                s.rock(x, y, z, 1.8 + 2.8 * b, TEMPLE_ROCK);
            }
        }

        // Threads of water down the walls, one to a cell at most.
        private void falls(int cell, int seed, int high, int deep) {
            for (int i = Math.floorDiv(x0 - 16, cell); i <= Math.floorDiv(x0 + 31, cell); i++) {
                for (int k = Math.floorDiv(z0 - 16, cell); k <= Math.floorDiv(z0 + 31, cell); k++) {
                    int ci = i, ck = k;
                    int[] f = spot(2, i, k, () -> edge(ci, ck, cell, seed, high, deep));
                    if (f != NONE && s.near(f[0], f[1], 12) && clear(f[0], f[1], 10)) {
                        thread(f[0], f[1], f[2], f[3], (int) Math.rint(1 + 1.6 * h32(f[0], f[1], seed + 1)));
                    }
                }
            }
        }

        // The edge of a high wall in a cell: {x, z, the way down}
        private int[] edge(int i, int k, int cell, int seed, int high, int deep) {
            for (int t = 0; t < 30; t++) {
                int x = (int) ((i + h32(i * 31L + t, k, seed + 5)) * cell), z = (int) ((k + h32(i * 31L + t, k, seed + 6)) * cell);
                if (land.ground(x, z) - SEA < high || land.biome(x, z) != biome) {
                    continue;
                }
                for (int w = 0; w < 4; w++) {
                    int a = w == 0 ? 1 : w == 1 ? -1 : 0, b = w == 2 ? 1 : w == 3 ? -1 : 0, y = s.em(x, z);
                    for (int e = 1; e < 14; e++) {
                        int n = s.em(x + a * e, z + b * e);
                        if (y > high && y - n > deep) {
                            return new int[] {x + a * (e - 1), z + b * (e - 1), a, b};
                        }
                        y = n;
                    }
                }
            }
            return NONE;
        }

        // A narrow fall straight down one face, into a basin of stones at its foot.
        private void thread(int x, int z, int a, int b, int w) {
            int y = s.em(x, z);
            for (int q = -w; q <= w; q++) {
                int u = x + (b != 0 ? q : 0), v = z + (a != 0 ? q : 0);
                for (int t = -5; t < 7; t++) {
                    int px = u + a * t, pz = v + b * t;
                    if (!s.in(px, pz)) {
                        continue;
                    }
                    int e = s.em(px, pz);
                    if (t <= 0) {
                        if (e >= y - 2) {
                            for (int j = y; j <= y + 3; j++) {
                                s.air(px, j, pz);
                            }
                            s.put(px, Math.min(e, y), pz, WATER);
                        }
                    } else if (t == 1) {
                        for (int j = e + 1; j <= y; j++) {
                            s.put(px, j, pz, WATER);
                        }
                    } else if (e < y - 5) {
                        s.put(px, e, pz, WATER);
                    }
                }
            }
            double r = w + 4;
            for (int q = 0; q < 9; q++) {
                int px = (int) Math.rint(x + a * 4 + Math.cos(q * .7) * r), pz = (int) Math.rint(z + b * 4 + Math.sin(q * .7) * r), e = s.em(px, pz);
                if (e < y - 6) {
                    s.rock(px, e, pz, 1.3 + .8 * h32(q, x, 2160), FALL_ROCK);
                }
            }
        }

        // The islets of Kyoto's lakes (their places: Reliefs.lakes, as kyoto asks for them).
        private void islets() {
            for (long i = (long) Math.floor((x0 + land.landX - 60) / 260) - 1; i <= (long) Math.floor((x0 + land.landX + 76) / 260) + 1; i++) {
                for (long k = (long) Math.floor((z0 + land.landZ - 60) / 260) - 1; k <= (long) Math.floor((z0 + land.landZ + 76) / 260) + 1; k++) {
                    if (h32(i, k, 2220) >= .7) {
                        continue;
                    }
                    double g = .8 + .4 * h32(i, k, 2223);
                    int cx = (int) Math.rint((i + .5 + (h32(i, k, 2221) - .5) * .5) * 260 - land.landX), cz = (int) Math.rint((k + .5 + (h32(i, k, 2222) - .5) * .5) * 260 - land.landZ);
                    islet(cx - (int) (14 * g), cz - (int) (6 * g), 9);
                    islet(cx + (int) (22 * g), cz + (int) (10 * g), 5);
                }
            }
        }

        private void islet(int x, int z, int r) {
            if (!s.near(x, z, r + 12) || land.biome(x, z) != biome || s.em(x, z) > -2) {
                return;
            }
            s.fill(x - r - 2, -6, z - r - 2, x + r + 2, 4, z + r + 2, (X, Y, Z) -> {
                double d = Math.hypot(X - x, (Z - z) * 1.25) / r, v = (Y + 1) / 3.6;
                return d * d + v * v < 1 + .15 * Math.sin(Math.atan2(Z - z, X - x) * 3);
            }, ISLET, Sculpt.Where.ANY);
            if (r > 6) {
                s.spread(x, z, 8, 5.6, 2, Sculpt.CRIMSON, Sculpt.of("tronco_de_bordo"));
            }
            s.crookedPine(x + r / 2, z + 2, 7, 1, Sculpt.CEDAR);
        }

        // Stacks of white rock with green heads, and bows of it, in Dagon's sea.
        private void whiteRock(int x, int z, int y, double a, double b, double c, double d) {
            if (y <= -22 || y >= 2 || c >= .66 || !clear(x, z, 4)) {
                return;
            }
            if (c >= .42) {
                double h = 13 + 8 * d;
                s.bow(x, z, a * 6.28, 11 + 3 * b, y - 4, h * 1.5, h * 1.6, 4.6, 3.4, WHITE_ROCK);
                return;
            }
            double r = 5.5 + 3.5 * b, h = 15 + 13 * d;
            s.fill(x - r * 1.7, y - 3, z - r * 1.7, x + r * 1.7, h, z + r * 1.7, (X, Y, Z) -> {
                double e = Math.hypot(X - x, Z - z);
                if (e > r * 1.25) {
                    return false;
                }
                double t = Math.atan2(Z - z, X - x), w = (Y - 2) / 3.2, up = Math.max(0, Math.min(1, (Y - h * .55) / (h * .45)));
                return e < r * (1 + .16 * Math.sin(t * 3 + a * 6 + Y * .1) + .06 * Math.sin(t * 8 + Y * .5) - .34 * Math.exp(-w * w) - .30 * up * up);
            }, WHITE_ROCK, Sculpt.Where.ANY);
            s.fill(x - r, h - 2, z - r, x + r, h + 2, z + r, (X, Y, Z) -> {
                double e = Math.hypot(X - x, Z - z) / (r * .95), v = (Y - h + 1) / 2.6;
                return e * e + v * v < 1;
            }, Sculpt.of(MOSS), Sculpt.Where.ANY);
            s.palm(x, z, (int) (h + 1), 9 + (int) (d * 4), a * 6.28, 4);
            s.heads(Sculpt.PALM, 1.15, new double[] {x - 2, h + 2.5, z + 2, 2.4}, new double[] {x + 1, h + 2, z - 3, 1.8});
        }

        private void garden() {
            TemploGen.Vox flowers = new TemploGen.Vox(x0, z0, x0 + 15, z0 + 15);
            flowers.full = true;
            grid(11, 9, 2640, 12, (x, z, y, a, b, c, d) -> {
                if (y < 1 || c >= .44 || !clear(x, z, 0) || !s.level(x, z, 3, true)) {
                    return;
                }
                if (c < .26 && HanamiFeature.meadow(x, z)) {
                    HanamiGen.giantFlower(flowers, x, y + SEA + 1, z, JjkGen.hashInt(x, 1, z, 71));
                } else if (c < .36) {
                    s.bush(x, y, z, a, b, Sculpt.HANAMI);
                } else {
                    s.rock(x, y, z, 1.6 + 2 * b, GARDEN_ROCK);
                }
            });
            flowers.each((x, y, z, v) -> {
                if (v != TemploGen.CARVE && Sculpt.open(s.get(x, y - SEA, z))) {
                    s.put(x, y - SEA, z, Looks.closed(HanamiFeature.block(v, false, false)));
                }
            });
        }

        private void black(int x, int z, int y, double a, double b, double c, double d) {
            if (y < 1 || c >= .44 || !clear(x, z, 0) || !s.level(x, z, 3, true)) {
                return;
            }
            if (c < .22) {
                // brambles: hoops of black thorn
                for (int q = 0; q < 3; q++) {
                    double t = a * 6 + q * 2.1, e = 3 + 3 * h32(x, q, 2741), u = Math.cos(t) * e, w = Math.sin(t) * e;
                    s.limb(.8, .6, Sculpt.of("raiz_negra"), 9, Sculpt.p(x - u, s.emRound(x - u, z - w) - 1, z - w), Sculpt.p(x, y + e * 1.9, z), Sculpt.p(x + u, s.emRound(x + u, z + w) - 1, z + w));
                }
            } else if (c < .34) {
                s.fungus(x, z, 3 + (int) (d * 6), 2.2 + 2 * b, y);
            } else {
                s.rock(x, y, z, 1.6 + 2.4 * b, BLACK_ROCK, 1.3);
            }
        }

        // ---- Dragon Ball

        private boolean glacier(int x, int z) {
            return Reliefs.glacier(x + land.landX, z + land.landZ) < .062;
        }

        private boolean great(int x, int z, int y) {
            return y >= -9 && y <= 70 && s.level(x, z, 3, true);
        }

        private void north(int x, int z, int y, double a, double b, double c, double d) {
            for (int i = Math.floorDiv(x - 38, 46); i <= Math.floorDiv(x + 6, 46); i++) {
                for (int k = Math.floorDiv(z - 38, 46); k <= Math.floorDiv(z + 6, 46); k++) {
                    int u = (int) Math.rint(i * 46 + h32(i, k, 3140) * 32), w = (int) Math.rint(k * 46 + h32(i, k, 3141) * 32);
                    if (Math.hypot(x - u, z - w) < 6 && land.biome(u, w) == biome && great(u, w, s.em(u, w))) {
                        return;
                    }
                }
            }
            if (y < 0) {
                if (c < .05) {
                    s.crystal(x, z, 0, 4, 6 + 4 * d, 1.5, a * 6.28);
                }
                return;
            }
            if (y > 3 && glacier(x, z)) {
                if (c < .14) {
                    s.crystal(x, z, y, 4 + (int) (b * 2), 7 + 6 * d, 1.5 + .7 * a, a * 6.28);
                } else if (c < .20) {
                    s.rock(x, y, z, 1.6 + 2 * b, ICE_ROCK, .9);
                }
                return;
            }
            if (y > 74 || drop(x, z) > 3) {
                return;
            }
            double m = .30 + .9 * wave(x, z, 84, 3, 3109);
            if (c < m) {
                int h = (d < .82 ? 15 + (int) (d * 9) : 27 + (int) (b * 8)) - (y > 40 ? 5 : 0);
                s.snowyPine(x, z, h, 2.7 + h * .125, y, a > .92, 5 * Math.max(0, b - .6));
            } else if (c < m + .10) {
                s.snowyPine(x, z, 5 + (int) (d * 4), 2.4, y, false, 0);
            } else if (c > .93) {
                s.crystal(x, z, y, 3 + (int) (b * 3), 7 + 6 * d, 1.5 + .7 * a, a * 6.28);
            } else if (c > .89) {
                double r = 1.8 + 2.4 * b;
                s.rock(x, y, z, r, NORTH_ROCK, .9);
                s.snowCap(x, y, z, r, 0);
            } else if (c > .87 && s.level(x, z, 5, false)) {
                double t = a * 6.28, e = 5 + 3 * b, u = Math.cos(t) * e, w = Math.sin(t) * e;
                s.limb(1.2, .9, Sculpt.of(Sculpt.axis(Blocks.SPRUCE_LOG.defaultBlockState(), Math.abs(Math.cos(t)) > .7 ? Direction.Axis.X : Direction.Axis.Z)),
                        Sculpt.p(x - u, s.emRound(x - u, z - w) + 1.4, z - w), Sculpt.p(x + u, s.emRound(x + u, z + w) + 1.4, z + w));
                s.snowCap(x, y, z, e, 1);
            }
        }

        private double mark(int x, int z) {
            double[] m = new double[1];
            Reliefs.peaks(x + land.landX, z + land.landZ, 1, m);
            return m[0];
        }

        private record Pillar(int x, int z, int y, double tall, double r, double a, double b, int kind) {
        }

        // The pillar of a cell of 27, or null.
        private Pillar pillar(int x, int z, int top, double a, double b, double c, double d) {
            if (c > .80 || top < 2) {
                return null;
            }
            int y = top;
            for (int i = -4; i <= 4; i += 4) {
                for (int k = -4; k <= 4; k += 4) {
                    y = Math.min(y, s.em(x + i, z + k));
                }
            }
            if (y < 2 || top - y > 9) {
                return null;
            }
            for (int i = -6; i <= 6; i += 6) {
                for (int k = -6; k <= 6; k += 6) {
                    if (mark(x + i, z + k) <= 1.5) {
                        return null;
                    }
                }
            }
            int kind = c < .42 ? 0 : c < .54 ? 1 : c < .68 ? 2 : 3;
            double tall = kind == 0 ? 34 + 42 * d : kind == 1 ? 17 + 16 * d : kind == 2 ? 22 + 20 * d : 13 + 12 * d;
            return new Pillar(x, z, y, tall, kind == 0 ? 4.2 + 2.8 * b : kind == 1 ? 7 + 2.4 * b : kind == 2 ? 4.6 + 1.8 * b : 5 + 2.4 * b, a, b, kind);
        }

        private void peaks() {
            List<Pillar> all = new ArrayList<>();
            grid(27, 21, 3230, 36, (x, z, y, a, b, c, d) -> {
                Pillar p = pillar(x, z, y, a, b, c, d);
                if (p != null) {
                    all.add(p);
                }
            });
            for (Pillar p : all) {
                s.pillar(p.x, p.z, p.y, (int) Math.rint(p.tall), p.r, p.a, p.b, p.kind);
            }
            // two close spires sometimes hold a bridge of rock
            for (int i = 0; i < all.size(); i++) {
                for (int k = i + 1; k < all.size(); k++) {
                    Pillar p = all.get(i), q = all.get(k);
                    if (p.kind != 3 && q.kind != 3 && Math.abs(p.y - q.y) < 10 && Math.hypot(p.x - q.x, p.z - q.z) < 30) {
                        double y = Math.min(p.y + p.tall, q.y + q.tall) * .72;
                        s.limb(2.9, 2.9, Sculpt.SANDY, Sculpt.p(p.x, y, p.z), Sculpt.p((p.x + q.x) / 2., y + 5, (p.z + q.z) / 2.), Sculpt.p(q.x, y, q.z));
                    }
                }
            }
            grid(9, 8, 3240, 12, (x, z, y, a, b, c, d) -> {
                double m = .10 + .85 * Math.max(0, wave(x, z, 48, 3, 901) - .4 * wave(x, z, 22, 3, 902));
                if (y < 1 || c >= m && c >= .22 && c <= .85 || drop(x, z) > 2) {
                    return;
                }
                for (Pillar p : all) {
                    if (Math.hypot(p.x - x, p.z - z) < p.r * 1.5 + 2) {
                        return;
                    }
                }
                if (mark(x, z) < 1.5) {
                    if (c < .22) {
                        s.rock(x, y, z, 1.2 + 1.8 * b, CRATER_ROCK);
                    }
                } else if (c < m) {
                    s.cloudTree(x, z, 6 + (int) (d * 6), 3.6 + 2 * b, y);
                } else if (c > .92) {
                    s.rock(x, y, z, 1.6 + 2.8 * b, PEAK_ROCK, 1.1);
                } else if (c > .85) {
                    s.bush(x, y, z, a, b, Sculpt.LEAF);
                }
            });
        }

        // ---- Mar do Sul

        private void south() {
            keep = new ArrayList<>();
            List<int[]> ships = new ArrayList<>();
            for (int i = Math.floorDiv(x0 - 70, 380); i <= Math.floorDiv(x0 + 85, 380); i++) {
                for (int k = Math.floorDiv(z0 - 70, 380); k <= Math.floorDiv(z0 + 85, 380); k++) {
                    int ci = i, ck = k;
                    int[] at = spot(3, i, k, () -> anchorage(ci, ck));
                    if (at != NONE) {
                        ships.add(at);
                        keep.add(new int[] {at[0], at[1], 34});
                    }
                }
            }
            grid(50, 34, 3320, 20, (x, z, y, a, b, c, d) -> {
                if (y <= -20 || y >= 3 || c > .34 || !clear(x, z, 0)) {
                    return;
                }
                double r = 5 + 4 * b;
                int h = (int) Math.rint(15 + 18 * d);
                BlockState stone = of("stone"), andesite = of("andesite"), mossy = of("mossy_cobblestone");
                s.fill(x - r * 1.7, y - 3, z - r * 1.7, x + r * 1.7, h, z + r * 1.7, (X, Y, Z) -> {
                    double e = Math.hypot(X - x, Z - z);
                    if (e > r * 1.35) {
                        return false;
                    }
                    double t = Math.atan2(Z - z, X - x), w = (Y - 2) / 3, up = Math.max(0, Math.min(1, (Y - h * .72) / (h * .34)));
                    return e < r * (1 + .15 * Math.sin(t * 3 + a * 6 + Y * .09) + .06 * Math.sin(t * 7 + Y * .4) - .26 * Math.exp(-w * w) + .12 * Math.sin(Y * .33 + b * 6)) * Math.sqrt(Math.max(0, 1 - up * up));
                }, (X, Y, Z) -> Math.floorMod((int) (Math.floor(Math.atan2(Z - z, X - x) * 7) + Math.floor(Y / 6)), 4) < 1 ? andesite : Math.sin(Y * .8 + X * .5) > .82 ? mossy : stone, Sculpt.Where.ANY);
                s.cover(x, z, r * 1.7, 5, h + 1, v -> v == stone || v == andesite || v == mossy, MOSS, 0);
                double up = h * .72 + h * .34 * .97;
                int top = (int) Math.min(h, up);
                s.palm(x, z, top, 8 + (int) (d * 4), a * 6.28, 3.5);
                s.heads(Sculpt.LEAF, 1.15, new double[] {x - 2, top + 1.4, z + 2, 2.3}, new double[] {x + 2, top + 1, z - 2, 1.8}, new double[] {x + 3, top, z + 2, 1.7});
            });
            grid(84, 56, 3330, 21, (x, z, y, a, b, c, d) -> {
                if (y > -18 && y < -3 && c <= .5 && clear(x, z, 0)) {
                    double h = 13 + 7 * d;
                    s.bow(x, z, a * 6.28, 11 + 3 * b, -20, h * 1.5, h * 1.6, 4.6, 3.2, SEA_ROCK);
                    s.cover(x, z, 19, 4, (int) (h * 2), v -> v.is(Blocks.STONE) || v.is(Blocks.ANDESITE) || v.is(Blocks.MOSSY_COBBLESTONE) || v.is(Blocks.CALCITE), MOSS, 0);
                }
            });
            grid(9, 8, 3340, 14, (x, z, y, a, b, c, d) -> {
                if (y < 0) {
                    if (y > -14 && y < -3 && c < .20 + .8 * Math.max(0, wave(x, z, 48, 3, 901)) && clear(x, z, 0)) {
                        s.reef(x, z, a, b, y);
                    }
                    return;
                }
                if (c >= .70 || drop(x, z) > 3) {
                    return;
                }
                if (y > 3) {
                    if (c < .40) {
                        s.palm(x, z, y, 10 + (int) (d * 6), a * 6.28, 2 + 4 * b);
                    } else if (c < .62) {
                        s.bush(x, y, z, a, b, d < .5 ? Sculpt.PALM : Sculpt.LEAF);
                    } else {
                        s.rock(x, y, z, 1.6 + 2 * b, SEA_ROCK);
                    }
                } else if (y > 0) {
                    if (c < .62) {
                        s.palm(x, z, y, 8 + (int) (d * 5), a * 6.28, 4 + 3 * b);
                    } else if (c < .67) {
                        s.rock(x, y, z, 1.2 + 1.5 * b, SAND_ROCK);
                    }
                }
            });
            for (int[] at : ships) {
                if (s.near(at[0], at[1], 24)) {
                    ship(at[0], at[1], at[2]);
                }
            }
        }

        // Deep water with room for the ship, in some cells: {x, z, which way its bow looks}
        private int[] anchorage(int i, int k) {
            if (h32(i, k, 3360) > .6) {
                return NONE;
            }
            search: for (int t = 0; t < 16; t++) {
                int x = (int) ((i + .1 + .8 * h32(i * 31L + t, k, 3361)) * 380), z = (int) ((k + .1 + .8 * h32(i * 31L + t, k, 3362)) * 380);
                for (int a = -20; a <= 20; a += 5) {
                    for (int b = -20; b <= 20; b += 5) {
                        if (land.ground(x + a, z + b) - SEA > -7 || (a == 0 || b == 0) && land.biome(x + a, z + b) != SoulsLand.SOUTH_SEA) {
                            continue search;
                        }
                    }
                }
                return new int[] {x, z, (int) (h32(i, k, 3363) * 4)};
            }
            return NONE;
        }

        // The pirates' ship (PirateShipFeature's, larger), at anchor.
        private void ship(int cx, int cz, int turn) {
            int bx = turn == 0 ? 1 : turn == 2 ? -1 : 0, bz = turn == 1 ? 1 : turn == 3 ? -1 : 0, half = 14, deck = 2, keel = -5, stern = -half, castle = stern + 5;
            double beam = 5.2;
            Direction bow = turn == 0 ? Direction.EAST : turn == 1 ? Direction.SOUTH : turn == 2 ? Direction.WEST : Direction.NORTH;
            BlockState hull = of("dark_oak_planks"), trim = Sculpt.axis(of("stripped_dark_oak_log"), bow.getAxis()), floor = of("spruce_planks"), rail = fence("dark_oak_fence", bow),
                    yard = fence("spruce_fence", bow.getClockWise()), mast = of("dark_oak_log"), sail = of("white_wool"), flag = of("black_wool"), air = Blocks.AIR.defaultBlockState();
            Ship p = (u, y, v, b) -> s.set(cx + bx * u - bz * v, y, cz + bz * u + bx * v, b);
            for (int u = -half; u <= half + 1; u++) {
                for (int y = keel; y <= deck; y++) {
                    double w = breadth(u, y, half, beam, keel, deck);
                    int wi = (int) Math.floor(w + .5);
                    if (w < .4 && !(y == deck && u <= half)) {
                        continue;
                    }
                    for (int v = -wi; v <= wi; v++) {
                        boolean side = Math.abs(v) == wi;
                        p.put(u, y, v, y == deck ? side ? trim : floor : side || y == keel || u == stern || u == half + 1
                                || Math.abs(v) >= (int) Math.floor(breadth(u, y - 1, half, beam, keel, deck) + .5) && y > keel ? hull : air);
                    }
                }
                int wi = (int) Math.floor(breadth(u, deck, half, beam, keel, deck) + .5);
                if (u > castle && wi > 0) {
                    p.put(u, deck + 1, wi, rail);
                    p.put(u, deck + 1, -wi, rail);
                }
            }
            for (int u = stern; u <= castle; u++) {
                int wi = (int) Math.floor(breadth(u, deck, half, beam, keel, deck) + .5);
                for (int v = -wi; v <= wi; v++) {
                    boolean side = Math.abs(v) == wi, wall = side || u == stern || u == castle;
                    for (int y = deck + 1; y <= deck + 3; y++) {
                        if (wall && !(u == castle && v == 0 && y < deck + 3)) {
                            p.put(u, y, v, y == deck + 2 && (side && u % 2 == 0 || u == stern && v % 2 == 0) ? of("glass") : hull);
                        }
                    }
                    p.put(u, deck + 4, v, side ? trim : floor);
                    if (side || u == stern) {
                        p.put(u, deck + 5, v, rail);
                    }
                }
            }
            p.put(castle + 2, deck + 1, (int) beam - 1, of("barrel"));
            p.put(castle + 2, deck + 2, (int) beam - 1, of("barrel"));
            p.put(stern + 1, deck + 3, 1, of("lantern").setValue(LanternBlock.HANGING, true));
            for (int u = half - 1; u < half + 5; u++) {
                p.put(u, deck + 1, 0, trim);
            }
            int[][] masts = {{8, 18}, {0, 21}, {-7, 16}};
            for (int[] m : masts) {
                int u = m[0], h = m[1], w = (int) Math.floor(beam + .5);
                for (int y = deck - 2; y <= deck + h; y++) {
                    p.put(u, y, 0, mast);
                }
                int[][] sails = {{deck + 3, deck + 8, w + 3}, {deck + 10, deck + h - 6, w + 2}, {deck + h - 4, deck + h - 2, w}};
                for (int[] f : sails) {
                    if (f[1] < f[0]) {
                        continue;
                    }
                    for (int v = -f[2]; v <= f[2]; v++) {
                        if (v != 0) {
                            p.put(u, f[1] + 1, v, yard);
                        }
                        for (int y = f[0]; y <= f[1]; y++) {
                            double k = v / (f[2] + .5);
                            int e = (int) Math.floor(2.2 * (1 - k * k) * Math.sin(Math.PI * (y - f[0] + .5) / (f[1] - f[0] + 1)) + .5);
                            if (e > 0 || v != 0) {
                                p.put(u + e, y, v, sail);
                            }
                        }
                    }
                }
                for (int y = deck + h - 1; y <= deck + h; y++) {
                    p.put(u - 1, y, 0, flag);
                    p.put(u - 2, y, 0, flag);
                }
                p.put(u - 1, deck + h - 1, 0, of("bone_block"));
            }
            chest(cx + bx * (stern + 1), deck + 1, cz + bz * (stern + 1), TREASURE, bow);
            int v = -((int) beam - 1);
            chest(cx + bx * (castle + 3) - bz * v, deck + 1, cz + bz * (castle + 3) + bx * v, SUPPLY, bow.getClockWise().getOpposite());
        }

        private interface Ship {
            void put(int u, int y, int v, BlockState b);
        }

        private static double breadth(int u, int y, int half, double beam, int keel, int deck) {
            double k = u / (half + 1.), p = k > 0 ? 1 - Math.pow(k, 1.7) : 1 - Math.pow(-k, 4);
            return beam * Math.max(0, p) * (.45 + .55 * Math.min(1, (y - keel) / (double) (deck - keel)));
        }

        private static BlockState fence(String name, Direction way) {
            BlockState f = of(name);
            return way.getAxis() == Direction.Axis.X ? f.setValue(net.minecraft.world.level.block.FenceBlock.EAST, true).setValue(net.minecraft.world.level.block.FenceBlock.WEST, true)
                    : f.setValue(net.minecraft.world.level.block.FenceBlock.NORTH, true).setValue(net.minecraft.world.level.block.FenceBlock.SOUTH, true);
        }

        private void chest(int x, int y, int z, ResourceKey<LootTable> loot, Direction facing) {
            if (s.in(x, z)) {
                s.put(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
                RandomizableContainer.setBlockEntityLootTable(level, context.random(), new BlockPos(x, y + SEA, z), loot);
            }
        }

        // ---- the small plants: one to a column at most, on the land's own top, never where something stands

        void plants() {
            Sown p = new Sown();
            for (int i = 0; i < 256; i++) {
                int b = t.biome[i], k = t.skin[i];
                if (b != k || !SoulsGround.has(b)) {
                    continue; // at a border the two grounds enter one another: nothing is sown there
                }
                int x = x0 + (i >> 4), z = z0 + (i & 15), y = t.top[i], h = y - SEA;
                if (land.placed(x, z, 0)) {
                    continue;
                }
                BlockState over = level.getBlockState(pos.set(x, y + 1, z));
                boolean wet = over.is(Blocks.WATER);
                if (!wet && !over.isAir()) {
                    continue;
                }
                p.x = x;
                p.z = z;
                p.out = null;
                if (h < 0) {
                    shallows(p, b, x, z, y, h, wet);
                    continue;
                }
                sow(p, b, x, z, h, over);
                if (p.out == null) {
                    continue;
                }
                if (p.out.canSurvive(level, pos.set(x, y + 1, z))) {
                    level.setBlock(pos, p.out, Block.UPDATE_CLIENTS);
                }
            }
        }

        // What floats and what grows under the water.
        private void shallows(Sown p, int b, int x, int z, int y, int h, boolean wet) {
            boolean lily = b == SoulsLand.MYOBOKU && h < -1 && h32(x, z, 1541) < .05 || b == SoulsLand.HANAMI && h32(x, z, 2622) < .07
                    || b == SoulsLand.VILLAGE && h32(x, z, 2320) < .10 && wave(x, z, 22, 3, 902) > .02;
            if (lily) {
                if (level.getBlockState(pos.set(x, SEA - 1, z)).is(Blocks.WATER) && level.getBlockState(pos.set(x, SEA, z)).isAir()) {
                    level.setBlock(pos, Blocks.LILY_PAD.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                return;
            }
            if (b == SoulsLand.VILLAGE && h == -1 && wet && h32(x, z, 2321) < .20) {
                // reeds at the water's edge, on a clod of their own
                level.setBlock(pos.set(x, SEA - 1, z), of("capim_encharcado"), Block.UPDATE_CLIENTS);
                if (level.getBlockState(pos.set(x, SEA, z)).isAir()) {
                    level.setBlock(pos, of("junco"), Block.UPDATE_CLIENTS);
                }
                return;
            }
            boolean weed = b == SoulsLand.DAGON && h < -2 && h > -14 && h32(x, z, 46) < .22 || b == SoulsLand.SOUTH_SEA && h < -2 && h > -12 && h32(x, z, 45) < .25;
            if (weed && wet && wave(x, z, 22, 3, 902) > 0 && Blocks.SEAGRASS.defaultBlockState().canSurvive(level, pos.set(x, y + 1, z))) {
                level.setBlock(pos, Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }

        private void sow(Sown p, int b, int x, int z, int h, BlockState over) {
            double n2 = wave(x, z, 22, 3, 902), n3 = wave(x, z, 8, 2, 903);
            int y = h + SEA;
            BlockState top = level.getBlockState(pos.set(x, y, z));
            if (!top.getFluidState().isEmpty()) {
                return;
            }
            int drop = SoulsSkin.drop(land, t, x, z);
            boolean land0 = h > 0, flat = land0 && drop <= 3, shade = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) > y + 5;
            switch (b) {
                case SoulsLand.LEAF -> {
                    double wood = wave(x, z, 74, 3, 1104);
                    boolean v = land0 && (top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.MOSS_BLOCK));
                    p.plant(v, .13, "short_grass", 41);
                    p.plant(v && wood > .05, .11, "fern", 42);
                    p.plant(v && n2 < -.24, .06, "dandelion", 43);
                    p.plant(v && n3 > .32, .05, "azure_bluet", 44);
                    p.plant(top.is(Blocks.PODZOL), .16, "folhas_caidas", 45);
                    p.plant(v && shade && n3 > .02, .55, "folhas_caidas", 46);
                    p.plant(v && shade, .16, "fern", 47);
                    p.plant(v && shade && n2 > .15, .05, "red_mushroom", 48);
                }
                case SoulsLand.DEATH -> {
                    double n1 = wave(x, z, 40, 2, 901);
                    p.plant(land0 && n2 > -.1, .16, "fern", 42);
                    p.plant(land0 && n3 > .2, .10, "raizes_expostas", 43);
                    p.plant(land0 && n2 < 0, .16, "folhas_podres", 44);
                    p.plant(land0 && n1 < -.2 && n3 > 0, .05, "cogumelo_brilhante", 45);
                    p.plant(land0 && n3 < -.3, .05, "brown_mushroom", 46);
                    p.plant(land0 && shade && n3 > -.1, .10, "cogumelo_brilhante", 49);
                    p.plant(land0 && shade, .10, "fern", 50);
                }
                case SoulsLand.VALLEY -> {
                    boolean v = top.is(Blocks.GRASS_BLOCK) && land0;
                    p.plant(v, .16, "short_grass", 41);
                    p.plant(v && n2 < -.2, .05, "oxeye_daisy", 42);
                    p.plant(v && n3 > .3, .04, "cornflower", 43);
                }
                case SoulsLand.RAIN -> {
                    boolean v = land0 && wave(x, z, 46, 2, 1430) <= .06;
                    p.plant(v, .08, "dead_bush", 41);
                    p.plant(v && n2 < 0, .14, "short_grass", 42);
                    p.plant(v && n3 > .1, .06, "fern", 43);
                }
                case SoulsLand.MYOBOKU -> {
                    p.plant(flat, .15, "short_grass", 41);
                    p.plant(flat && n2 > 0, .10, "fern", 42);
                    p.plant(flat && n3 > .3, .06, "dandelion", 43);
                    p.plant(flat && n3 < -.35, .05, "orange_tulip", 44);
                }
                case SoulsLand.MIST_SEA -> {
                    boolean v = flat && h > 2;
                    p.plant(v, .20, "short_grass", 41);
                    p.plant(v && n2 > 0, .12, "fern", 42);
                }
                case SoulsLand.WIND -> {
                    boolean sand = top.is(of("deserto_areia").getBlock()), green = top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.MOSS_BLOCK);
                    p.plant(sand && land0, .02, "capim_seco", 41);
                    p.plant(sand && land0 && n2 > .1, .014, "dead_bush", 42);
                    p.plant(green && land0 && top.is(Blocks.GRASS_BLOCK), .4, "short_grass", 43);
                    p.plant(green && land0, .14, "fern", 44);
                }
                case SoulsLand.TEMPLES -> {
                    double pink = h < 34 ? LandNoise.smooth(.02, .20, wave(x, z, 66, 2, 2130)) : 0;
                    p.petals(flat && pink > .4, .55, 4, Direction.NORTH, 40);
                    p.petals(flat && pink > .1, .2, 2, Direction.EAST, 47);
                    p.plant(flat, .14, "fern", 41);
                    p.plant(flat && n2 > 0, .10, "short_grass", 42);
                    p.plant(flat && n3 > .3, .03, "azure_bluet", 43);
                }
                case SoulsLand.KYOTO -> {
                    p.plant(flat && wave(x, z, 88, 2, 2231) <= .20, .10, "short_grass", 41);
                    p.plant(flat, .07, "fern", 42);
                    p.plant(flat && n3 > .28, .05, "azure_bluet", 43);
                    p.plant(flat && Math.abs(wave(x, z, 74, 3, 2230)) < .2, .05, "folhas_caidas", 44);
                }
                case SoulsLand.VILLAGE -> {
                    p.plant(land0, .16, "junco", 41);
                    p.plant(land0 && n2 < 0, .12, "dead_bush", 42);
                    p.plant(land0 && n2 > 0, .16, "fern", 43);
                    p.plant(land0 && n3 < -.2, .10, "folhas_podres", 44);
                    p.plant(land0 && wave(x, z, 48, 3, 901) > .15, .05, "red_mushroom", 45);
                }
                case SoulsLand.DAGON -> {
                    boolean green = h > 4, beach = h > 1 && !green;
                    p.plant(green, .22, "short_grass", 41);
                    p.plant(green && n2 > 0, .16, "fern", 42);
                    p.plant(green && n3 < -.2, .08, "orange_tulip", 43);
                    p.plant(beach, .012, "concha", 44);
                    p.plant(beach, .006, "estrela_do_mar", 45);
                }
                case SoulsLand.HANAMI -> {
                    if (HanamiFeature.meadow(x, z)) {
                        double q = wave(x, z, 17, 2, 2621);
                        String flower = q <= -.22 ? "pink_tulip" : q <= -.06 ? "oxeye_daisy" : q <= .06 ? "orange_tulip" : q <= .2 ? "azure_bluet" : "allium";
                        p.plant(land0, .34, flower, q <= -.22 ? 41 : q <= -.06 ? 42 : q <= .06 ? 43 : q <= .2 ? 44 : 45);
                        p.petals(land0, .5, 4, Direction.NORTH, 50);
                    }
                    p.plant(land0, .22, "short_grass", 47);
                    p.plant(land0 && !HanamiFeature.meadow(x, z), .24, "fern", 48);
                }
                case SoulsLand.BLACK -> {
                    p.plant(land0, .10, "dead_bush", 41);
                    p.plant(land0 && n2 > 0, .12, "fern", 42);
                    p.plant(land0 && n3 < -.15 && wave(x, z, 48, 3, 901) > 0, .16, "fungo_amaldicoado", 43);
                    p.plant(land0 && n2 < 0, .12, "folhas_podres", 44);
                }
                case SoulsLand.PEAKS -> {
                    boolean v = top.is(Blocks.GRASS_BLOCK) && land0;
                    p.plant(v, .13, "short_grass", 41);
                    p.plant(v && n3 > .3, .06, "poppy", 42);
                    p.plant(v && n2 > .22, .05, "dandelion", 43);
                    p.plant(v && n2 < -.22, .05, "oxeye_daisy", 44);
                }
                case SoulsLand.SOUTH_SEA -> {
                    boolean green = h > 3;
                    p.plant(green, .26, "short_grass", 41);
                    p.plant(green && n2 > 0, .16, "fern", 42);
                    p.plant(green && n3 < -.2, .09, "orange_tulip", 43);
                    p.plant(green && n3 > .3, .09, "pink_tulip", 44);
                }
                default -> {
                }
            }
        }
    }
}
