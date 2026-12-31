// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntBinaryOperator;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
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

    // The scramble's middle for the city nearest to (x, z), {x, street y, z}, or null: a world of before, another dimension, no city near.
    public static int[] origin(ServerLevel level, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        int[] m = land == null ? null : land.middle(x, z, SoulsLand.SHIBUYA);
        return m == null ? null : new int[] {m[0], ShibuyaFeature.cityY(level.getChunkSource().getGenerator()), m[1]};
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
        return c.put(level, chunk, ox, cityY, oz);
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
