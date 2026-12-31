// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.IntBinaryOperator;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.serialization.Codec;
import com.starkinhon.battlegroundsmod.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// The Deserto do Vento (Stark 2026-11-11, "que perfeição", from the approved preview), done like the forests'
// features: once per chunk of the biome, in this order (the preview's):
// 1. the dunes: DesertGen.duneHeight's sand over the ground, whole blocks and a top layer of eighths (camada_de_areia),
//    fading out toward the biome's edge so the dunes never end in a wall; where there's no dune, the ground's top is
//    sand, cut sandstone plates or red sand (DesertGen.groundTop);
// 2. the part of every mesa, arch, hoodoo group, mushroom rock, boulder, skeleton and dead tree that reaches the chunk
//    (DesertGen's cells, the same seed in every chunk so the pieces meet): rock takes the place of the sand, bones and
//    wood only go into the air (the dunes bury them as in the preview); whatever stands on the ground is poured down to
//    the real ground where the land falls away under it (a slope, a canyon);
// 3. dead bushes and dry grass on the hard ground.
// The terrain's own shape stays vanilla's (the heights come from the generator's noise, so every chunk agrees). Writes
// only inside its own chunk.
public final class WindDesertFeature extends Feature<NoneFeatureConfiguration> {
    private static final Cache<Long, int[]> PIECES = CacheBuilder.newBuilder().maximumSize(300).build();
    // the fade grid: one point every FADE blocks, the dunes' height scaled between them
    private static final int FADE = 8;
    // how far a piece's foot is poured down to the ground at most (a canyon is deep)
    private static final int FOOT_DEPTH = 64;

    public WindDesertFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkGenerator generator = context.chunkGenerator();
        RandomState random = ((ServerLevel) level.getLevel()).getChunkSource().randomState();
        long worldSeed = level.getSeed();
        int worldKey = (int) (worldSeed ^ (worldSeed >>> 32));
        int seed = worldKey ^ 0x5EED0D2E;
        ChunkPos chunk = new ChunkPos(context.origin());
        int x0 = chunk.getMinBlockX(), z0 = chunk.getMinBlockZ(), x1 = chunk.getMaxBlockX(), z1 = chunk.getMaxBlockZ();
        IntBinaryOperator height = (x, z) -> LeafForestFeature.height(generator, level, random, worldKey, x, z);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Map<Long, Double> fades = new HashMap<>();

        SoulsLand land = SoulsWorld.land(level.getLevel());
        boolean full = land != null;
        BlockState sandy = full ? GOLD_SAND : Blocks.SAND.defaultBlockState();

        // 1. Dunes and the hard ground.
        boolean[][] inside = new boolean[16][16];
        double[][] dune = new double[16][16];
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int foot = height.applyAsInt(x, z), g = foot - 1;
                if (!level.getBiome(pos.set(x, foot, z)).is(ModWorldgen.DESERTO_DO_VENTO)) {
                    continue;
                }
                inside[x - x0][z - z0] = true;
                BlockState ground = level.getBlockState(pos.set(x, g, z));
                if (!ground.getFluidState().isEmpty() || !(full ? ground.isSolid() : ground.is(BlockTags.SAND) || ground.is(Blocks.SANDSTONE))) {
                    continue;
                }
                double h = DesertGen.duneHeight(x, z, seed) * fade(fades, generator, random, x, z);
                if (full) {
                    h *= dunes(land, x, z, g);
                    if (Math.round(h * 8) < 1 && ground == GOLD_SAND) {
                        byte t = DesertGen.groundTop(x, z, seed);
                        if (t == DesertGen.CRACKED || t == DesertGen.RED_SAND) {
                            level.setBlock(pos, gold(t), 2);
                        }
                        continue;
                    }
                }
                dune[x - x0][z - z0] = h;
                int whole = (int) Math.floor(h), l = (int) Math.round((h - whole) * 8);
                if (whole == 0 && l == 0) {
                    if (ground.is(Blocks.SAND)) {
                        level.setBlock(pos.set(x, g, z), ground(DesertGen.groundTop(x, z, seed)), 2);
                    }
                    continue;
                }
                for (int k = 1; k <= whole; k++) {
                    if (!fill(level, pos.set(x, g + k, z), sandy)) {
                        break;
                    }
                }
                if (l == 8) {
                    fill(level, pos.set(x, g + whole + 1, z), sandy);
                } else if (l > 0) {
                    fill(level, pos.set(x, g + whole + 1, z), layer(l, full));
                }
            }
        }

        // 2. Rock, bones and dead trees.
        List<DesertGen.Obj> objs = DesertGen.objectsNear(x0, z0, x1, z1, seed, full ? o -> fits(land, o) : o -> good(o, generator, random, height));
        if (full) {
            // more of the fallen beasts
            objs.addAll(DesertGen.objectsNear(x0, z0, x1, z1, seed + 101, o -> o.kind() == DesertGen.Kind.SKELETON && fits(land, o)));
        }
        for (DesertGen.Obj o : objs) {
            int foot = height.applyAsInt(o.x(), o.z());
            int[] vox = voxels(o, foot);
            boolean rock = o.kind().rock();
            // the lowest voxel of each of this chunk's columns, and what it is
            int[] low = new int[256];
            int[] lowType = new int[256];
            Arrays.fill(low, Integer.MAX_VALUE);
            for (int i = 0; i < vox.length; i += 4) {
                int x = vox[i], y = vox[i + 1], z = vox[i + 2];
                if (x < x0 || x > x1 || z < z0 || z > z1 || y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
                    continue;
                }
                int c = ((x - x0) << 4) | (z - z0);
                if (y < low[c]) {
                    low[c] = y;
                    lowType[c] = vox[i + 3];
                }
                put(level, pos.set(x, y, z), vox[i + 3], rock, full);
            }
            // Every piece the thing stands on reaches the real ground (Stark 2026-12-04: sand and sandstone hanging in the
            // air all over the biome). The thing is built at the height of its middle, from the generator's noise, so where
            // the land falls away under it (a slope, or a canyon or cave the carvers opened, which the noise doesn't see)
            // the talus heaps, a rock's foot, an arch's leg or a skeleton's ribs were left over the void. A column whose
            // lowest block is meant to be on the ground (at the foot or under it) is poured down to whatever is solid;
            // the overhangs (a mushroom rock's head, an arch's span) start higher and stay as they are.
            for (int c = 0; c < 256; c++) {
                if (low[c] > foot) {
                    continue;
                }
                int x = x0 + (c >> 4), z = z0 + (c & 15);
                BlockState there = level.getBlockState(pos.set(x, low[c], z));
                if (there.canBeReplaced() && !sandLayer(there)) {
                    continue;
                }
                boolean sand = !rock || lowType[c] == DesertGen.SAND || DesertGen.isLayer(lowType[c]);
                for (int k = 1; k <= FOOT_DEPTH; k++) {
                    int y = low[c] - k;
                    if (y <= level.getMinBuildHeight()) {
                        break;
                    }
                    BlockState below = level.getBlockState(pos.set(x, y, z));
                    if (!below.canBeReplaced()) {
                        break;
                    }
                    byte of = sand ? k <= 2 ? DesertGen.SAND : DesertGen.SANDSTONE : DesertGen.stratum(x, y, z, o.seed());
                    BlockState state = full ? gold(of) : ground(of);
                    level.setBlock(pos, state, 2);
                }
            }
        }

        if (full) {
            bones(level, land, seed, x0, z0, x1, z1);
            return true; // its small plants are SoulsLooksFeature's
        }

        // 3. Plants on the hard ground.
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (!inside[x - x0][z - z0] || dune[x - x0][z - z0] > 0.05) {
                    continue;
                }
                int foot = height.applyAsInt(x, z);
                if (!level.getBlockState(pos.set(x, foot, z)).isAir()) {
                    continue;
                }
                byte deco = DesertGen.groundDeco(x, z, seed);
                if (deco == 0) {
                    continue;
                }
                BlockState under = level.getBlockState(pos.set(x, foot - 1, z));
                pos.set(x, foot, z);
                if (deco == DesertGen.DEAD_BUSH && under.is(BlockTags.SAND)) {
                    level.setBlock(pos, Blocks.DEAD_BUSH.defaultBlockState(), 2);
                } else if (deco == DesertGen.DRY_GRASS && (under.is(BlockTags.SAND) || under.is(Blocks.CUT_SANDSTONE))) {
                    level.setBlock(pos, ModBlocks.DRY_GRASS.get().defaultBlockState(), 2);
                }
            }
        }
        return true;
    }

    // Sand of the dunes into air and plants only (never over water, never into the land).
    private static boolean fill(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState there = level.getBlockState(pos);
        if (!there.canBeReplaced() || !there.getFluidState().isEmpty()) {
            return false;
        }
        level.setBlock(pos, state, 2);
        return true;
    }

    // ---- the new land

    private static final BlockState GOLD_SAND = SoulsGround.of("deserto_areia"), GOLD_ROCK = SoulsGround.of("deserto_rocha"), GOLD_LIGHT = SoulsGround.of("deserto_rocha_clara");

    private static BlockState gold(int type) {
        return switch (type) {
            case DesertGen.SAND, DesertGen.T_YELLOW -> GOLD_SAND;
            case DesertGen.SANDSTONE, DesertGen.T_WHITE, DesertGen.CRACKED -> GOLD_LIGHT;
            case DesertGen.RED_SAND, DesertGen.T_ORANGE, DesertGen.T_BROWN, DesertGen.RED_SS -> GOLD_ROCK;
            default -> ground((byte) type);
        };
    }

    private static boolean sandLayer(BlockState state) {
        return state.is(ModBlocks.SAND_LAYER.get()) || state.is(ModBlocks.GOLD_SAND_LAYER.get());
    }

    // How much of its height a dune keeps: none on the tableland or by the oasis.
    private static double dunes(SoulsLand land, int x, int z, int ground) {
        if (ground - SoulsLand.SEA >= 12) {
            return 0;
        }
        double cx = x + land.landX, cz = z + land.landZ;
        return LandNoise.smooth(.17, .10, Reliefs.mesas(cx, cz)) * LandNoise.smooth(17, 34, Reliefs.oasis(cx, cz));
    }

    private static boolean fits(SoulsLand land, DesertGen.Obj o) {
        if (Reliefs.oasis(o.x() + land.landX, o.z() + land.landZ) < 52) {
            return false;
        }
        return switch (o.kind()) {
            case MESA -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 26, 26, 9, 2, 20);
            case ARCH -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 18, 18, 9, 2, 20);
            case SKELETON -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 26, 26, 16, 2, 24);
            case HOODOO -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 12, 12, 7, 2, 20);
            case MUSHROOM -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 6, 6, 5, 2, 22);
            case TREE -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 8, 8, 5, 2, 22);
            case BOULDER -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 3, 3, 4, 2, 22);
        };
    }

    // The great bones (BonesGen): serpents that swim through the sand, skulls, claws; clear of the rocks and of the other skeletons.
    private static void bones(WorldGenLevel level, SoulsLand land, int seed, int x0, int z0, int x1, int z1) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (BonesGen.Obj o : BonesGen.objectsNear(x0, z0, x1, z1, seed, o -> bonesFit(land, o, seed))) {
            int foot = land.top(o.x(), o.z()) + 1;
            int[] vox = bones(land, o, foot);
            for (int i = 0; i < vox.length; i += 4) {
                if (vox[i] >= x0 && vox[i] <= x1 && vox[i + 2] >= z0 && vox[i + 2] <= z1) {
                    put(level, pos.set(vox[i], vox[i + 1], vox[i + 2]), vox[i + 3], false, true);
                }
            }
        }
    }

    private static int[] bones(SoulsLand land, BonesGen.Obj o, int foot) {
        long key = ((long) o.seed() << 20) ^ ((long) o.x() * 341873128712L) ^ ((long) o.z() * 132897987541L) ^ ((long) foot << 8) ^ o.kind().ordinal() + 32;
        try {
            return PIECES.get(key, () -> BonesGen.build(o, foot, land::ground).pack());
        } catch (ExecutionException e) {
            return new int[0];
        }
    }

    private static final Cache<Long, Boolean> BONES = CacheBuilder.newBuilder().maximumSize(4000).build();

    private static boolean bonesFit(SoulsLand land, BonesGen.Obj o, int seed) {
        try {
            return BONES.get(((long) o.x() << 32 | o.z() & 0xffffffffL) * 5 + o.kind().ordinal() ^ (long) seed * 0x9E3779B97F4A7C15L, () -> {
                boolean fits = switch (o.kind()) {
                    case SERPENT -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 38, 38, 18, 2, 24);
                    case SKULL -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 14, 14, 14, 2, 24);
                    case CLAW -> Looks.fits(land, SoulsLand.WIND, o.x(), o.z(), 10, 10, 14, 2, 24);
                };
                if (!fits || Reliefs.oasis(o.x() + land.landX, o.z() + land.landZ) < 52) {
                    return false;
                }
                int far = o.kind() == BonesGen.Kind.SERPENT ? 40 : 14;
                for (int s = 0; s <= 101; s += 101) {
                    for (DesertGen.Obj p : DesertGen.objectsNear(o.x() - far, o.z() - far, o.x() + far, o.z() + far, seed + s, q -> fits(land, q))) {
                        boolean big = p.kind() == DesertGen.Kind.MESA || p.kind() == DesertGen.Kind.ARCH || p.kind() == DesertGen.Kind.SKELETON;
                        if ((big || s == 0 && p.kind() == DesertGen.Kind.HOODOO) && Math.hypot(p.x() - o.x(), p.z() - o.z()) < (big ? 20 : 10) + far * .7) {
                            return false;
                        }
                    }
                }
                return true;
            });
        } catch (ExecutionException e) {
            return false;
        }
    }

    private static BlockState layer(int eighths, boolean full) {
        return (full ? ModBlocks.GOLD_SAND_LAYER : ModBlocks.SAND_LAYER).get().defaultBlockState().setValue(SnowLayerBlock.LAYERS, eighths);
    }

    // How far into the biome, 0 at its edge to 1 well inside: on a grid every FADE blocks, the share of the biome among
    // 9 points around (the middle and 8 at 16 blocks), eased; between grid points bilinear, so the dunes sink smoothly.
    private static double fade(Map<Long, Double> fades, ChunkGenerator generator, RandomState random, int x, int z) {
        int gx = Math.floorDiv(x, FADE), gz = Math.floorDiv(z, FADE);
        double tx = (x - gx * FADE) / (double) FADE, tz = (z - gz * FADE) / (double) FADE;
        double a = gridFade(fades, generator, random, gx, gz), b = gridFade(fades, generator, random, gx + 1, gz);
        double c = gridFade(fades, generator, random, gx, gz + 1), d = gridFade(fades, generator, random, gx + 1, gz + 1);
        double top = a + (b - a) * tx, bottom = c + (d - c) * tx;
        return top + (bottom - top) * tz;
    }

    private static double gridFade(Map<Long, Double> fades, ChunkGenerator generator, RandomState random, int gx, int gz) {
        long key = ((long) gx << 32) ^ (gz & 0xFFFFFFFFL);
        Double cached = fades.get(key);
        if (cached != null) {
            return cached;
        }
        int x = gx * FADE, z = gz * FADE, y = generator.getSeaLevel() + 8, in = 0;
        if (biomeAt(generator, random, x, y, z)) {
            in++;
        }
        for (int a = 0; a < 8; a++) {
            if (biomeAt(generator, random, x + (int) Math.round(Math.cos(a * Math.PI / 4) * 16), y,
                    z + (int) Math.round(Math.sin(a * Math.PI / 4) * 16))) {
                in++;
            }
        }
        double t = Math.max(0, Math.min(1, (in / 9.0 - 0.55) / 0.45));
        double v = t * t * (3 - 2 * t);
        fades.put(key, v);
        return v;
    }

    private static int[] voxels(DesertGen.Obj o, int foot) {
        long key = ((long) o.seed() << 20) ^ ((long) o.x() * 341873128712L) ^ ((long) o.z() * 132897987541L) ^ ((long) foot << 8)
                ^ o.kind().ordinal();
        try {
            return PIECES.get(key, () -> DesertGen.build(o, foot).pack());
        } catch (ExecutionException e) {
            return new int[0];
        }
    }

    private static boolean biomeAt(ChunkGenerator generator, RandomState random, int x, int y, int z) {
        return generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z),
                random.sampler()).is(ModWorldgen.DESERTO_DO_VENTO);
    }

    // Is the spot good: dry land above the sea, the biome all around as far as the thing reaches and, under a mesa or an
    // arch, ground not too steep.
    private static boolean good(DesertGen.Obj o, ChunkGenerator generator, RandomState random, IntBinaryOperator height) {
        int y = height.applyAsInt(o.x(), o.z());
        if (y <= generator.getSeaLevel() + 1 || !biomeAt(generator, random, o.x(), y, o.z())) {
            return false;
        }
        int reach = o.kind().reach();
        for (int a = 0; a < 8; a++) {
            int x = o.x() + (int) Math.round(Math.cos(a * Math.PI / 4) * reach);
            int z = o.z() + (int) Math.round(Math.sin(a * Math.PI / 4) * reach);
            if (!biomeAt(generator, random, x, y, z)) {
                return false;
            }
        }
        if (o.kind() == DesertGen.Kind.MESA || o.kind() == DesertGen.Kind.ARCH || o.kind() == DesertGen.Kind.SKELETON) {
            int lo = y, hi = y, d = reach / 2;
            for (int a = 0; a < 4; a++) {
                int h = height.applyAsInt(o.x() + (a % 2 == 0 ? d : -d), o.z() + (a < 2 ? d : -d));
                lo = Math.min(lo, h);
                hi = Math.max(hi, h);
            }
            if (hi - lo > 6 || lo <= generator.getSeaLevel()) {
                return false;
            }
        }
        return true;
    }

    // A voxel into the world. Rock takes the place of sand, dirt, stone and plants (never water); bones and wood only go
    // into air, plants and the dunes' top layer. Returns whether it went in.
    private static boolean put(WorldGenLevel level, BlockPos pos, int type, boolean rock, boolean full) {
        BlockState there = level.getBlockState(pos);
        if (!there.getFluidState().isEmpty()) {
            return false;
        }
        if (rock) {
            if (!(there.canBeReplaced() || there.is(BlockTags.SAND) || there.is(BlockTags.DIRT) || there.is(BlockTags.TERRACOTTA)
                    || there.is(BlockTags.BASE_STONE_OVERWORLD) || there.is(Blocks.SANDSTONE) || there.is(Blocks.SMOOTH_SANDSTONE)
                    || there.is(Blocks.CUT_SANDSTONE) || there.is(Blocks.RED_SANDSTONE) || sandLayer(there) || full && there.isSolid())) {
                return false;
            }
            // the talus's sand doesn't bury another rock's stone
            if ((type == DesertGen.SAND || DesertGen.isLayer(type)) && !(there.canBeReplaced() || sandLayer(there))) {
                return false;
            }
        } else if (!(there.canBeReplaced() || sandLayer(there))) {
            return false;
        }
        level.setBlock(pos, DesertGen.isLayer(type) ? layer(type - DesertGen.LAYER, full) : full ? gold(type) : ground((byte) type), 2);
        return true;
    }

    private static BlockState ground(byte type) {
        return switch (type) {
            case DesertGen.SAND -> Blocks.SAND.defaultBlockState();
            case DesertGen.SANDSTONE -> Blocks.SANDSTONE.defaultBlockState();
            case DesertGen.SMOOTH -> Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            case DesertGen.RED_SAND -> Blocks.RED_SAND.defaultBlockState();
            case DesertGen.T_ORANGE -> Blocks.ORANGE_TERRACOTTA.defaultBlockState();
            case DesertGen.T_YELLOW -> Blocks.YELLOW_TERRACOTTA.defaultBlockState();
            case DesertGen.T_WHITE -> Blocks.WHITE_TERRACOTTA.defaultBlockState();
            case DesertGen.T_BROWN -> Blocks.BROWN_TERRACOTTA.defaultBlockState();
            case DesertGen.RED_SS -> Blocks.RED_SANDSTONE.defaultBlockState();
            case DesertGen.BONE -> Blocks.BONE_BLOCK.defaultBlockState();
            case DesertGen.DEADWOOD -> Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState();
            case DesertGen.DEAD_BUSH -> Blocks.DEAD_BUSH.defaultBlockState();
            case DesertGen.DRY_GRASS -> ModBlocks.DRY_GRASS.get().defaultBlockState();
            case DesertGen.CRACKED -> Blocks.CUT_SANDSTONE.defaultBlockState();
            default -> Blocks.SAND.defaultBlockState();
        };
    }
}
