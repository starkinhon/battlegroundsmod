// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntBinaryOperator;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.RandomState;

// Shibuya made anew (Stark 2026-12-31: "refizesse ela do zero, melhor, com mais coisa, mais viva"; the preview got "OLHA ISSO!!!!! Que
// absurdo"): one city, 657 blocks a side, with the scramble in its middle, in the very middle of each Shibuya of a world of the new
// making (SoulsLand; an older world goes on with ShibuyaGen's grid). It is made once, by tools/mundo/shibuya (Shibuya.java, the same
// generator the preview runs; exporta.py bakes it), and kept in the jar by chunk: making a chunk of it is reading 256 columns, nothing
// is worked out in the world. The blocks' y 0 is the street, x east and z south from the scramble.
public final class ShibuyaCity {
    private static final int KEEP = 0xFFFF;
    private static final String FILE = "/data/soulsbattlegrounds/cidade/shibuya.bin";
    private static volatile ShibuyaCity city;

    public final int radius;
    private final int y0, height;
    private final BlockState[] states;
    private final Map<Long, int[]> chunks = new HashMap<>();
    private final byte[] data;

    private ShibuyaCity() throws IOException {
        byte[] all;
        try (InputStream in = ShibuyaCity.class.getResourceAsStream(FILE)) {
            all = in.readAllBytes();
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(all));
        radius = in.readInt();
        y0 = in.readInt();
        height = in.readInt() - y0 + 1;
        states = new BlockState[in.readInt()];
        for (int i = 0; i < states.length; i++) {
            String name = in.readUTF();
            try {
                states[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), name, false).blockState();
            } catch (CommandSyntaxException e) {
                BattlegroundsMod.LOGGER.error("[shibuya] bloco desconhecido na cidade: {}", name);
                states[i] = Blocks.STONE.defaultBlockState();
            }
        }
        int n = in.readInt();
        for (int i = 0; i < n; i++) {
            chunks.put(ChunkPos.asLong(in.readInt(), in.readInt()), new int[] {in.readInt(), in.readInt()});
        }
        data = in.readAllBytes();
    }

    public static ShibuyaCity get() {
        ShibuyaCity c = city;
        if (c == null) {
            synchronized (ShibuyaCity.class) {
                c = city;
                if (c == null) {
                    try {
                        city = c = new ShibuyaCity();
                    } catch (IOException e) {
                        throw new java.io.UncheckedIOException(e);
                    }
                }
            }
        }
        return c;
    }

    // A world with this city (made with the new making of the land); an older one keeps ShibuyaGen's streets.
    public static boolean in(ServerLevel level) {
        return SoulsWorld.land(level) != null;
    }

    // The scramble's middle for the city nearest to (x, z), {x, street y, z}, or null: a world or a city of before, another dimension, no
    // city near.
    public static int[] origin(ServerLevel level, int x, int z) {
        int[] m = middle(level, x, z);
        return m == null || ofBefore(level, m) ? null : new int[] {m[0], ShibuyaFeature.cityY(level.getChunkSource().getGenerator()), m[1]};
    }

    // The Shibuya at (x, z) was already standing when this city came (PR #1080): its streets are ShibuyaGen's, and so is its crowd.
    public static boolean old(ServerLevel level, int x, int z) {
        int[] m = middle(level, x, z);
        return m == null ? !in(level) : ofBefore(level, m);
    }

    private static int[] middle(ServerLevel level, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        return land == null ? null : land.middle(x, z, SoulsLand.SHIBUYA);
    }

    // Which making stands in the middle of each Shibuya asked about since the server started. Only this city has the props of CenaBlocks;
    // a middle nobody has been to yet will be made with it. Read once, from the chunks in memory or from the world's file (nothing is
    // made for it).
    private static final Map<GlobalPos, Boolean> BEFORE = new ConcurrentHashMap<>();

    public static void forget() {
        BEFORE.clear();
    }

    private static boolean ofBefore(ServerLevel level, int[] middle) {
        GlobalPos key = GlobalPos.of(level.dimension(), new BlockPos(middle[0], 0, middle[1]));
        Boolean known = BEFORE.get(key);
        if (known == null) {
            known = true;
            for (int i = 0; i < 9 && known; i++) {
                // the middle one first: it alone settles a city nobody has been to
                int k = (i + 4) % 9;
                Boolean props = props(level, new ChunkPos((middle[0] >> 4) + k % 3 - 1, (middle[1] >> 4) + k / 3 - 1));
                known = props == null ? i > 0 : !props;
            }
            BEFORE.put(key, known);
        }
        return known;
    }

    // Whether the chunk has any prop of CenaBlocks, or null for a chunk whose blocks are still to be made.
    private static Boolean props(ServerLevel level, ChunkPos at) {
        LevelChunk loaded = level.getChunkSource().getChunkNow(at.x, at.z);
        if (loaded != null) {
            for (LevelChunkSection s : loaded.getSections()) {
                if (s.maybeHas(b -> PecaBlock.is(b.getBlock()))) {
                    return true;
                }
            }
            return false;
        }
        CompoundTag tag;
        try {
            tag = level.getChunkSource().chunkMap.read(at).join().orElse(null);
        } catch (CompletionException e) {
            BattlegroundsMod.LOGGER.warn("[shibuya] pedaço {} do mundo não abriu", at, e);
            return false;
        }
        if (tag == null || ChunkStatus.byName(tag.getString("Status")).isBefore(ChunkStatus.FEATURES)) {
            return null;
        }
        ListTag sections = tag.getList("sections", Tag.TAG_COMPOUND);
        for (int i = 0; i < sections.size(); i++) {
            ListTag palette = sections.getCompound(i).getCompound("block_states").getList("palette", Tag.TAG_COMPOUND);
            for (int k = 0; k < palette.size(); k++) {
                ResourceLocation name = ResourceLocation.tryParse(palette.getCompound(k).getString("Name"));
                if (name != null && PecaBlock.is(BuiltInRegistries.BLOCK.get(name))) {
                    return true;
                }
            }
        }
        return false;
    }

    // One chunk of the city (a feature of the Shibuya biome: a chunk with none of it is never asked, and the city ends there).
    static boolean place(WorldGenLevel level, ChunkGenerator generator, RandomState random, int worldKey, ChunkPos chunk, IntBinaryOperator ground,
            int cityY, SoulsLand land, CityBiome biome) {
        int[] m = land.middle(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(), SoulsLand.SHIBUYA);
        if (m == null) {
            return false;
        }
        ShibuyaCity c = get();
        int ox = m[0], oz = m[1], r = c.radius;
        Map<Long, Boolean> made = new HashMap<>();
        CitySkirt.level(level, generator, random, worldKey, chunk, ground, cityY, 8, cityY - 3, new CitySkirt.Plan() {
            @Override
            public boolean city(int x, int z) {
                if (Math.abs(x - ox) > r || Math.abs(z - oz) > r) {
                    return false;
                }
                return made.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), k -> {
                    for (int a = 0; a < 4; a++) {
                        for (int b = 0; b < 4; b++) {
                            if (biome.own((x >> 4) * 4 + a, (z >> 4) * 4 + b)) {
                                return true;
                            }
                        }
                    }
                    return false;
                });
            }

            @Override
            public boolean own(int qx, int qz) {
                return biome.own(qx, qz);
            }

            @Override
            public BlockState ground(int x, int z, int top, int h, double d) {
                return top != h ? Blocks.GRASS_BLOCK.defaultBlockState() : null;
            }
        });
        if (c.put(level, chunk, ox, cityY, oz)) {
            return true;
        }
        woods(level, land, chunk, cityY, ox, oz, r);
        return true;
    }

    // Around the city, up to the biome's end: a wood of round trees, cedars and cherries with clearings, bushes and rocks, and small plants
    // on its ground. Every tree from its cell alone, so the chunks it crosses agree.
    private static void woods(WorldGenLevel level, SoulsLand land, ChunkPos chunk, int cityY, int ox, int oz, int r) {
        Sculpt s = new Sculpt(level, land, chunk.x, chunk.z);
        for (int i = Math.floorDiv(s.x0 - 18, 10); i <= Math.floorDiv(s.x0 + 26, 10); i++) {
            for (int k = Math.floorDiv(s.z0 - 18, 10); k <= Math.floorDiv(s.z0 + 26, 10); k++) {
                double a = LandNoise.h32(i, k, 8810), b = LandNoise.h32(i, k, 8811), kind = LandNoise.h32(i, k, 8812);
                int x = i * 10 + (int) (a * 7), z = k * 10 + (int) (b * 7);
                double far = Math.max(Math.abs(x - ox), Math.abs(z - oz)) - r;
                if (far < 11 || !s.near(x, z, 11) || !ours(land, x, z) || land.placed(x, z, 9)) {
                    continue;
                }
                int y = top(land, x, z, cityY, ox, oz, r) - SoulsLand.SEA;
                if (y < 1) {
                    continue;
                }
                double open = LandNoise.wave(x, z, 70, 2, 8820);
                if (kind > .93) {
                    s.rock(x, y, z, 1.3 + 1.8 * b, ROCK);
                } else if (kind > .80 || open > .24 && kind > .66) {
                    s.bush(x, y, z, a, b, kind > .87 ? CHERRY : Sculpt.LEAF);
                } else if (open > .24 && far >= 26) {
                    continue;
                } else if (far < 26 || LandNoise.wave(x, z, 90, 2, 8830) > .22) {
                    s.spread(x, z, 7 + 3 * b, 4.6 + 1.2 * a, y, CHERRY, CHERRY_LOG);
                } else if (LandNoise.wave(x, z, 60, 2, 8840) > .12) {
                    s.fir(x, z, 13 + 8 * b, 3.4 + a, y);
                } else {
                    s.roundTree(x, z, 7 + 5 * b, 4.4 + 1.6 * a, y, Sculpt.LEAF);
                }
            }
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = s.x0; x < s.x0 + 16; x++) {
            for (int z = s.z0; z < s.z0 + 16; z++) {
                double q = LandNoise.h32(x, z, 8850);
                if (q > .30 || Math.max(Math.abs(x - ox), Math.abs(z - oz)) <= r || !ours(land, x, z) || land.placed(x, z, 0)) {
                    continue;
                }
                int y = top(land, x, z, cityY, ox, oz, r);
                // (the skirt rounds its own way: the ground is looked for a little up and down)
                for (int d = 3; d >= -3; d--) {
                    if (level.getBlockState(pos.set(x, y + d, z)).is(Blocks.GRASS_BLOCK)) {
                        if (level.getBlockState(pos.set(x, y + d + 1, z)).isAir()) {
                            level.setBlock(pos, (q < .20 ? Blocks.SHORT_GRASS : q < .25 ? Blocks.FERN : q < .27 ? Blocks.AZURE_BLUET : q < .28 ? Blocks.OXEYE_DAISY
                                    : Blocks.PINK_PETALS).defaultBlockState(), 2);
                        }
                        break;
                    }
                }
            }
        }
    }

    // (they never wither: a wide crown is far from its trunk)
    private static final BlockState PINK = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
    private static final Sculpt.Tones CHERRY = new Sculpt.Tones(PINK, PINK, PINK);
    private static final Sculpt.Paint CHERRY_LOG = Sculpt.of(Blocks.CHERRY_LOG.defaultBlockState()), ROCK = Sculpt.mix("mossy_cobblestone 2 stone 2 moss_block 1");

    private static boolean ours(SoulsLand land, int x, int z) {
        return land.biome(x, z) == SoulsLand.SHIBUYA;
    }

    // The ground outside the city with its skirt (CitySkirt.level's sum, for a column far from the biome's end).
    private static int top(SoulsLand land, int x, int z, int cityY, int ox, int oz, int r) {
        int h = land.ground(x, z);
        double d = Math.hypot(Math.max(0, Math.abs(x - ox) - r), Math.max(0, Math.abs(z - oz) - r));
        int w = Math.max(8, Math.min(CitySkirt.MAX, (int) Math.ceil(Math.abs(h - cityY) * 1.5)));
        if (d > w) {
            return h;
        }
        double k = 1 - d / (w + 1);
        return (int) Math.round(h + (cityY - h) * k * k * (3 - 2 * k));
    }

    interface CityBiome {
        boolean own(int qx, int qz);
    }

    private boolean put(WorldGenLevel level, ChunkPos chunk, int ox, int cityY, int oz) {
        int[] at = chunks.get(ChunkPos.asLong(chunk.x - (ox >> 4), chunk.z - (oz >> 4)));
        if (at == null) {
            return false;
        }
        byte[] raw = new byte[256 * height * 2];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(data, at[0], at[1]);
            int n = 0;
            while (n < raw.length && !inflater.finished()) {
                n += inflater.inflate(raw, n, raw.length - n);
            }
        } catch (DataFormatException e) {
            BattlegroundsMod.LOGGER.error("[shibuya] pedaço {} da cidade não abre", chunk, e);
            return false;
        } finally {
            inflater.end();
        }
        int half = raw.length / 2, i = 0, bottom = cityY + y0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < height; y++, i++) {
                    int t = (raw[i] & 255) << 8 | raw[half + i] & 255;
                    if (t == KEEP) {
                        continue;
                    }
                    pos.set(chunk.getMinBlockX() + x, bottom + y, chunk.getMinBlockZ() + z);
                    level.setBlock(pos, states[t], 2);
                }
            }
        }
        return true;
    }
}
