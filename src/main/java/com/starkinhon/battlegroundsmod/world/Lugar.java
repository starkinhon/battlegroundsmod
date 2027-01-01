// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

// The places made from zero (Stark 2027-01-01, on the 3D previews: "ta perfeito dmais vey, por mim, vc pd portar td"): one for each biome of the
// Souls world, standing once, in the very middle of it; all the rest of the biome is nature ("só pro player andar, ver essa beleza tb").
// Each is baked by tools/mundo/lugar/exporta.py out of the preview's own generator and kept in the jar by chunk. Its ground is part of the
// land itself (SoulsLand lays it, melting into the biome's relief over EDGE blocks), so here only what differs from plain land is set.
public final class Lugar {
    // over how many blocks round a place its ground turns into the land's
    static final int EDGE = 96;
    private static final String FOLDER = "/data/soulsbattlegrounds/lugares/";
    private static final Lugar[] OF = new Lugar[SoulsLand.COUNT];
    public static final List<Lugar> ALL;

    static {
        List<Lugar> all = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(Lugar.class.getResourceAsStream(FOLDER + "indice.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] q = line.split(" ");
                if (q.length == 4) {
                    Lugar p = new Lugar(Integer.parseInt(q[0]), q[1], Integer.parseInt(q[2]), Integer.parseInt(q[3]));
                    all.add(p);
                    OF[p.biome] = p;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        ALL = List.copyOf(all);
    }

    public final int biome;
    public final String name;
    // half its side, and the world's height of its own y 0
    public final int radius, base;
    private volatile Data data;

    private Lugar(int biome, String name, int radius, int base) {
        this.biome = biome;
        this.name = name;
        this.radius = radius;
        this.base = base;
    }

    // The place of a biome (SoulsLand's number), or null.
    public static Lugar of(int biome) {
        return OF[biome];
    }

    public static Lugar named(String name) {
        for (Lugar p : ALL) {
            if (p.name.equals(name)) {
                return p;
            }
        }
        return null;
    }

    // Where this place stands nearest to (x, z): {x, the height of its y 0, z}, or null in a world without the new land.
    public int[] find(ServerLevel level, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        int[] best = null;
        double least = 1e18;
        for (int k = 0; land != null && k < 49; k++) {
            int[] m = land.middle(x + (k % 7 - 3) * 2400, z + (k / 7 - 3) * 2400, biome);
            double d = m == null ? 1e18 : Math.hypot(m[0] - x, m[1] - z);
            if (d < least) {
                least = d;
                best = new int[] {m[0], base, m[1]};
            }
        }
        return best;
    }

    private static final class Data {
        int y0, height;
        BlockState[] states;
        // the ground's top, in sixteenths, by x then z
        short[] ground;
        final Map<Long, int[]> chunks = new HashMap<>();
        byte[] packed;
    }

    private Data data() {
        Data d = data;
        if (d == null) {
            synchronized (this) {
                d = data;
                if (d == null) {
                    try {
                        data = d = read();
                    } catch (IOException | DataFormatException e) {
                        throw new IllegalStateException("lugar " + name, e);
                    }
                }
            }
        }
        return d;
    }

    private Data read() throws IOException, DataFormatException {
        byte[] all;
        try (InputStream in = Lugar.class.getResourceAsStream(FOLDER + name + ".bin")) {
            all = in.readAllBytes();
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(all));
        Data d = new Data();
        in.readInt();
        d.y0 = in.readInt();
        d.height = in.readInt();
        d.states = new BlockState[in.readInt() + 1];
        for (int i = 1; i < d.states.length; i++) {
            String s = in.readUTF();
            BlockState b = Blocks.STONE.defaultBlockState();
            try {
                b = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
            } catch (CommandSyntaxException e) {
                BattlegroundsMod.LOGGER.error("[lugar] {}: bloco desconhecido: {}", name, s);
            }
            d.states[i] = b.hasProperty(LeavesBlock.PERSISTENT) ? b.setValue(LeavesBlock.PERSISTENT, true) : b;
        }
        byte[] land = in.readNBytes(in.readInt());
        int side = 2 * radius + 1, n = side * side;
        byte[] raw = inflate(land, 0, land.length, n * 2);
        d.ground = new short[n];
        for (int i = 0; i < n; i++) {
            int v = (raw[i] & 255) << 8 | raw[n + i] & 255;
            d.ground[i] = (short) (i % side == 0 ? v : d.ground[i - 1] + v);
        }
        int chunks = in.readInt();
        for (int i = 0; i < chunks; i++) {
            d.chunks.put(ChunkPos.asLong(in.readInt(), in.readInt()), new int[] {in.readInt(), in.readInt()});
        }
        d.packed = in.readAllBytes();
        return d;
    }

    private static byte[] inflate(byte[] from, int at, int length, int size) throws DataFormatException {
        byte[] raw = new byte[size];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(from, at, length);
            int n = 0;
            while (n < size && !inflater.finished()) {
                n += inflater.inflate(raw, n, size - n);
            }
        } finally {
            inflater.end();
        }
        return raw;
    }

    // ---- its ground, for SoulsLand: dx, dz from its middle

    // 0 within the place, else how many blocks out of it.
    double out(int dx, int dz) {
        int a = Math.max(0, Math.abs(dx) - radius), b = Math.max(0, Math.abs(dz) - radius);
        return a == 0 && b == 0 ? 0 : Math.sqrt((double) a * a + (double) b * b);
    }

    // The height (SoulsLand's, over the sea) of its ground at a column; past its edge the ground goes on as in a mirror.
    double height(int dx, int dz) {
        Data d = data();
        return base + d.ground[(mirror(dx) + radius) * (2 * radius + 1) + mirror(dz) + radius] / 16.0 - SoulsLand.SEA;
    }

    private int mirror(int v) {
        return Math.max(-radius, Math.min(radius, v > radius ? 2 * radius - v : v < -radius ? -2 * radius - v : v));
    }

    // ---- its blocks

    // The chunk's part of the place whose middle is at (ox, oz): what the land, the caves and the lakes left is put right, and over it the place.
    void put(WorldGenLevel level, ChunkPos chunk, int ox, int oz) {
        Data d = data();
        int[] at = d.chunks.get(ChunkPos.asLong(chunk.x - (ox >> 4), chunk.z - (oz >> 4)));
        byte[] raw = null;
        if (at != null) {
            try {
                raw = inflate(d.packed, at[0], at[1], 512 * d.height);
            } catch (DataFormatException e) {
                BattlegroundsMod.LOGGER.error("[lugar] {}: o pedaço {} não abre", name, chunk, e);
            }
        }
        int half = 256 * d.height, bottom = base + d.y0;
        BlockState air = Blocks.AIR.defaultBlockState(), stone = Blocks.STONE.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int c = 0; c < 256; c++) {
            int x = chunk.getMinBlockX() + (c >> 4), z = chunk.getMinBlockZ() + (c & 15), dx = x - ox, dz = z - oz;
            if (Math.abs(dx) > radius || Math.abs(dz) > radius) {
                continue;
            }
            int top = SoulsLand.SEA + (int) Math.floor(height(dx, dz)), deep = Math.max(top - 24, bottom);
            // near the edge the place's ground gives way to the biome's in spots, so no line shows
            boolean mixed = radius - Math.max(Math.abs(dx), Math.abs(dz)) < 14 * (.5 + .5 * LandNoise.wave(x, z, 9, 2, 3301));
            for (int y = 0; y < d.height; y++) {
                int i = c * d.height + y, t = raw == null ? 0 : (raw[i] & 255) << 8 | raw[half + i] & 255, h = bottom + y;
                pos.set(x, h, z);
                if (t != 0) {
                    BlockState b = d.states[t];
                    if (!mixed || h > top || b.isAir() || !b.getFluidState().isEmpty()) {
                        level.setBlock(pos, b, 2);
                    }
                } else if (h > top ? h <= top + 3 && h > 62 : h >= deep) {
                    BlockState there = level.getBlockState(pos);
                    if (h > top) {
                        if (!there.isAir()) {
                            level.setBlock(pos, air, 2);
                        }
                    } else if (there.isAir() || !there.getFluidState().isEmpty()) {
                        level.setBlock(pos, stone, 2);
                    }
                }
            }
        }
    }
}
