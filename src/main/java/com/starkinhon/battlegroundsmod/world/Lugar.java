// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.InflaterInputStream;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.pacote.ArenaCod;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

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
    // from this number on, the ones that stand aside (below)
    private static final int SIDES = 1000;
    private static final String FOLDER = "/data/soulsbattlegrounds/lugares/";
    private static final Lugar[] OF = new Lugar[SoulsLand.COUNT];
    public static final List<Lugar> ALL;
    // the smaller ones, a mission of Naruto each (NarutoSites), that stand alone in a biome, away from its own place (SoulsLand.loose)
    static final List<Lugar> LOOSE;
    // the one on the planet Namek, which has no biomes: its village, always round the world's own (0, 0) (NamekGenerator)
    public static final Lugar NAMEK;

    static {
        List<Lugar> all = new ArrayList<>(), loose = new ArrayList<>();
        Lugar namek = null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(Lugar.class.getResourceAsStream(FOLDER + "indice.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] q = line.split(" ");
                if (q.length >= 6) {
                    // a 7th word: "1" stands aside from the biome's place, "solto" stands alone in a biome
                    boolean lone = q.length > 6 && q[6].equals("solto");
                    Lugar p = new Lugar(Integer.parseInt(q[0]), q[1], Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4]), Integer.parseInt(q[5]),
                            q.length > 6 && !lone ? SIDES + all.size() : Integer.parseInt(q[0]), lone);
                    if (p.loose) {
                        loose.add(p);
                    } else if (p.biome < 0) {
                        namek = p;
                    } else {
                        all.add(p);
                        if (!p.side()) {
                            OF[p.biome] = p;
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        ALL = List.copyOf(all);
        LOOSE = List.copyOf(loose);
        NAMEK = namek;
    }

    public final int biome;
    // which of them it is: the biome's own number, or over SIDES
    public final int id;
    public final String name;
    // half its side, and the world's height of its own y 0
    public final int radius, base;
    // the lowest of its heights and how many there are
    private final int low, height;
    final boolean loose;
    // over how many blocks its ground turns into the land's
    final int edge;
    private volatile short[] ground;
    private volatile SoftReference<Data> data = new SoftReference<>(null);

    private Lugar(int biome, String name, int radius, int base, int low, int height, int id, boolean loose) {
        this.biome = biome;
        this.id = id;
        this.name = name;
        this.radius = radius;
        this.base = base;
        this.low = low;
        this.height = height;
        this.loose = loose;
        edge = loose ? 56 : EDGE;
    }

    // The place of a biome (SoulsLand's number), or null.
    public static Lugar of(int biome) {
        return OF[biome];
    }

    // By its own number (id).
    public static Lugar byId(int id) {
        for (Lugar p : ALL) {
            if (p.id == id) {
                return p;
            }
        }
        return null;
    }

    // Not the biome's great place in its middle, but one that stands aside from it, near the biome's end (the structures of Jujutsu with a
    // mission of their own, Stark 2027-01-01): SoulsLand.middle(Lugar) says where.
    public boolean side() {
        return id >= SIDES;
    }

    public static Lugar named(String name) {
        for (List<Lugar> list : List.of(ALL, LOOSE)) {
            for (Lugar p : list) {
                if (p.name.equals(name)) {
                    return p;
                }
            }
        }
        return NAMEK.name.equals(name) ? NAMEK : null;
    }

    // The same for the one of the country around (x, z), or null: cheap, for every player every second.
    public int[] middle(ServerLevel level, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        int[] m = land == null ? null : middle(land, x, z);
        return m == null ? null : new int[] {m[0], base, m[1]};
    }

    private int[] middle(SoulsLand land, int x, int z) {
        return loose ? land.loose(this, x, z) : land.middle(x, z, this);
    }

    // The place a spot is in, or null: only where it was really made (a world explored before the places came keeps what it had). Cheap enough
    // for every try of a spawn.
    public static Lugar at(ServerLevel level, int x, int z) {
        if (level.dimension() == NamekWorld.LEVEL) {
            return NAMEK.out(x, z) == 0 && here(level, VILLAGE_X, VILLAGE_Z) ? NAMEK : null;
        }
        SoulsLand land = SoulsWorld.land(level);
        SoulsLand.Near near = land == null ? null : land.place(x >> 4, z >> 4);
        return near != null && near.place().out(x - near.x(), z - near.z()) == 0 && here(level, near.x(), near.z()) ? near.place() : null;
    }

    private static final int VILLAGE_X = 85, VILLAGE_Z = -50;

    // The same, but only its level ground for a fight, this far round its middle.
    public static boolean arena(ServerLevel level, int x, int z, double r) {
        Lugar place = at(level, x, z);
        if (place == null) {
            return false;
        }
        int[] m = place == NAMEK ? new int[] {VILLAGE_X, 0, VILLAGE_Z} : place.middle(level, x, z);
        return m != null && Math.hypot(x - m[0], z - m[2]) < r;
    }

    // Where this place stands nearest to (x, z): {x, the height of its y 0, z}, or null in a world without the new land.
    public int[] find(ServerLevel level, int x, int z) {
        if (this == NAMEK) {
            return level.dimension() == NamekWorld.LEVEL ? new int[] {0, base, 0} : null;
        }
        SoulsLand land = SoulsWorld.land(level);
        int[] best = null;
        double least = 1e18;
        for (int k = 0; land != null && k < 49; k++) {
            int[] m = middle(land, x + (k % 7 - 3) * 2400, z + (k / 7 - 3) * 2400);
            double d = m == null ? 1e18 : Math.hypot(m[0] - x, m[1] - z);
            if (d < least) {
                least = d;
                best = new int[] {m[0], base, m[1]};
            }
        }
        return best;
    }

    // The nearest to (x, z) of those that are really there, or will be (here): the same, or null.
    int[] standing(ServerLevel level, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        Map<Long, int[]> all = new HashMap<>();
        for (int k = 0; land != null && k < 49; k++) {
            int[] m = middle(land, x + (k % 7 - 3) * 2400, z + (k / 7 - 3) * 2400);
            if (m != null) {
                all.put(ChunkPos.asLong(m[0], m[1]), m);
            }
        }
        return all.values().stream().sorted(java.util.Comparator.comparingDouble(m -> Math.hypot(m[0] - x, m[1] - z)))
                .filter(m -> here(level, m[0], m[1])).findFirst().map(m -> new int[] {m[0], base, m[1]}).orElse(null);
    }

    // Whether the one whose middle is at (x, z) was made with the world there, or will be: a middle explored before the places came keeps
    // what it had, and its people and signs must not show over it. Asked once for each; the chunk is read, never made.
    public static boolean here(ServerLevel level, int x, int z) {
        return HERE.computeIfAbsent(net.minecraft.core.GlobalPos.of(level.dimension(), new net.minecraft.core.BlockPos(x, 0, z)), k -> {
            ChunkPos at = new ChunkPos(x >> 4, z >> 4);
            var loaded = level.getChunkSource().getChunkNow(at.x, at.z);
            if (loaded != null) {
                return loaded.hasData(com.starkinhon.battlegroundsmod.ModAttachments.LUGAR);
            }
            try {
                var tag = level.getChunkSource().chunkMap.read(at).join().orElse(null);
                return tag == null || net.minecraft.world.level.chunk.status.ChunkStatus.byName(tag.getString("Status"))
                        .isBefore(net.minecraft.world.level.chunk.status.ChunkStatus.FEATURES)
                        || tag.getCompound("neoforge:attachments").contains("soulsbattlegrounds:lugar");
            } catch (java.util.concurrent.CompletionException e) {
                return false;
            }
        });
    }

    private static final Map<net.minecraft.core.GlobalPos, Boolean> HERE = new java.util.concurrent.ConcurrentHashMap<>();

    public static void forget() {
        HERE.clear();
    }

    private static final class Data {
        BlockState[] states;
        ArenaCod.Blocks blocks;
        // which of the blocks' columns, by x then z
        int[] column;
    }

    private Data data() {
        Data d = data.get();
        if (d == null) {
            synchronized (this) {
                d = data.get();
                if (d == null) {
                    try {
                        data = new SoftReference<>(d = read());
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
            }
        }
        return d;
    }

    private Data read() throws IOException {
        Data d = new Data();
        d.blocks = Pacote.arena(Lugar.class.getResourceAsStream(FOLDER + name + ".bin"));
        d.states = new BlockState[d.blocks.palette.length];
        for (int i = 0; i < d.states.length; i++) {
            String s = d.blocks.palette[i];
            BlockState b;
            try {
                b = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
            } catch (CommandSyntaxException e) {
                b = Blocks.AIR.defaultBlockState();
                BattlegroundsMod.LOGGER.warn("[lugar] {}: bloco desconhecido: {}", name, s);
            }
            d.states[i] = b.hasProperty(LeavesBlock.PERSISTENT) ? b.setValue(LeavesBlock.PERSISTENT, true) : b;
        }
        int side = 2 * radius + 1;
        d.column = new int[side * side];
        for (int c = 0; c < d.blocks.colX.length; c++) {
            d.column[(d.blocks.colX[c] + radius) * side + d.blocks.colZ[c] + radius] = c;
        }
        return d;
    }

    // The ground's top, in sixteenths, by x then z (kept as steps from the one before).
    private short[] ground() {
        short[] g = ground;
        if (g == null) {
            synchronized (this) {
                g = ground;
                if (g == null) {
                    int side = 2 * radius + 1, n = side * side;
                    byte[] raw;
                    try (InputStream in = new InflaterInputStream(Lugar.class.getResourceAsStream(FOLDER + name + ".chao"))) {
                        raw = in.readAllBytes();
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                    g = new short[n];
                    for (int i = 0; i < n; i++) {
                        int v = (raw[i] & 255) << 8 | raw[n + i] & 255;
                        g[i] = (short) (i % side == 0 ? v : g[i - 1] + v);
                    }
                    ground = g;
                }
            }
        }
        return g;
    }

    // The spots its mission looks for (NarutoActivities), by name, from its middle: written by exporta.py beside its blocks.
    Map<String, List<BlockPos>> marks() {
        Map<String, List<BlockPos>> out = new java.util.LinkedHashMap<>();
        InputStream in = Lugar.class.getResourceAsStream(FOLDER + name + ".marcas");
        if (in == null) {
            return out;
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] q = line.split(" ");
                List<BlockPos> list = out.computeIfAbsent(q[0], k -> new ArrayList<>());
                for (int i = 1; i + 2 < q.length; i += 3) {
                    list.add(new BlockPos(Integer.parseInt(q[i]), Integer.parseInt(q[i + 1]), Integer.parseInt(q[i + 2])));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }

    // Its block at a spot from its middle, or null where it has none of its own.
    BlockState block(int dx, int y, int dz) {
        if (Math.abs(dx) > radius || Math.abs(dz) > radius) {
            return null;
        }
        Data d = data();
        int at = d.column[(dx + radius) * (2 * radius + 1) + dz + radius];
        for (int r = d.blocks.runStart[at]; r < d.blocks.runStart[at + 1]; r++) {
            if (y >= d.blocks.runY[r] && y < d.blocks.runY[r] + d.blocks.runLen[r]) {
                return d.states[d.blocks.runBlock[r]];
            }
        }
        return null;
    }

    // The mean height (as height) of its rim, which should meet the land's.
    double rim() {
        double sum = 0;
        for (int i = 0; i < 64; i++) {
            int v = (i % 16 * 2 - 15) * radius / 16;
            sum += height(i < 16 ? v : i < 32 ? -v : i < 48 ? radius : -radius, i < 16 ? radius : i < 32 ? -radius : v);
        }
        return sum / 64;
    }

    // ---- its ground, for SoulsLand: dx, dz from its middle

    // 0 within the place, else how many blocks out of it.
    double out(int dx, int dz) {
        int a = Math.max(0, Math.abs(dx) - radius), b = Math.max(0, Math.abs(dz) - radius);
        return a == 0 && b == 0 ? 0 : Math.sqrt((double) a * a + (double) b * b);
    }

    // The height (SoulsLand's, over the sea) of its ground at a column; past its edge the ground goes on as in a mirror.
    double height(int dx, int dz) {
        return base + ground()[(mirror(dx) + radius) * (2 * radius + 1) + mirror(dz) + radius] / 16.0 - SoulsLand.SEA;
    }

    private int mirror(int v) {
        return Math.max(-radius, Math.min(radius, v > radius ? 2 * radius - v : v < -radius ? -2 * radius - v : v));
    }

    // ---- its blocks

    // The chunk's part of the place whose middle is at (ox, oz): what the land, the caves and the lakes left is put right, and over it the place.
    void put(WorldGenLevel level, ChunkPos chunk, int ox, int oz) {
        Data d = data();
        int side = 2 * radius + 1, bottom = base + low;
        int[] column = new int[height];
        BlockState air = Blocks.AIR.defaultBlockState(), stone = Blocks.STONE.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int c = 0; c < 256; c++) {
            int x = chunk.getMinBlockX() + (c >> 4), z = chunk.getMinBlockZ() + (c & 15), dx = x - ox, dz = z - oz;
            if (Math.abs(dx) > radius || Math.abs(dz) > radius) {
                continue;
            }
            int mine = d.column[(dx + radius) * side + dz + radius];
            if (this == NAMEK && d.blocks.runStart[mine] == d.blocks.runStart[mine + 1]) {
                continue;
            }
            int top = SoulsLand.SEA + (int) Math.floor(height(dx, dz)), deep = Math.max(top - 24, bottom);
            // near the edge the place's ground gives way to the biome's in spots, so no line shows
            boolean mixed = radius - Math.max(Math.abs(dx), Math.abs(dz)) < 14 * (.5 + .5 * LandNoise.wave(x, z, 9, 2, 3301));
            java.util.Arrays.fill(column, 0);
            for (int r = d.blocks.runStart[mine]; r < d.blocks.runStart[mine + 1]; r++) {
                int from = d.blocks.runY[r] - low;
                java.util.Arrays.fill(column, from, from + d.blocks.runLen[r], d.blocks.runBlock[r] + 1);
            }
            for (int y = 0; y < height; y++) {
                int t = column[y], h = bottom + y;
                pos.set(x, h, z);
                if (t != 0) {
                    BlockState b = d.states[t - 1];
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

    // The block it puts at (dx, y, dz) from its middle and its own y 0, or null where it leaves the land alone.
    public BlockState block(int dx, int y, int dz) {
        if (Math.abs(dx) > radius || Math.abs(dz) > radius) {
            return null;
        }
        Data d = data();
        int at = d.column[(dx + radius) * (2 * radius + 1) + dz + radius];
        for (int r = d.blocks.runStart[at]; r < d.blocks.runStart[at + 1]; r++) {
            if (y >= d.blocks.runY[r] && y < d.blocks.runY[r] + d.blocks.runLen[r]) {
                return d.states[d.blocks.runBlock[r]];
            }
        }
        return null;
    }

    public interface Run {
        void at(int y, int length, BlockState state);
    }

    // Everything it puts in the column (dx, dz) from its middle, from the bottom up, each stretch of one block at once.
    public void column(int dx, int dz, Run run) {
        if (Math.abs(dx) > radius || Math.abs(dz) > radius) {
            return;
        }
        Data d = data();
        int at = d.column[(dx + radius) * (2 * radius + 1) + dz + radius];
        for (int r = d.blocks.runStart[at]; r < d.blocks.runStart[at + 1]; r++) {
            run.at(d.blocks.runY[r], d.blocks.runLen[r], d.states[d.blocks.runBlock[r]]);
        }
    }

    // What a building of it is made of, for who mends it (WorldSites): its blocks within so many to each side, down and up of (dx, y, dz).
    void copy(Build b, int dx, int y, int dz, int reach, int down, int up) {
        copy(b, dx, y, dz, -reach, reach, -reach, reach, down, up, false);
    }

    // wet: with the rooms cut in the ground and the water that is its own.
    void copy(Build b, int dx, int y, int dz, int x0, int x1, int z0, int z1, int down, int up, boolean wet) {
        Data d = data();
        int side = 2 * radius + 1;
        for (int i = x0; i <= x1; i++) {
            for (int k = z0; k <= z1; k++) {
                int x = dx + i, z = dz + k;
                if (Math.abs(x) > radius || Math.abs(z) > radius) {
                    continue;
                }
                int at = d.column[(x + radius) * side + z + radius];
                for (int r = d.blocks.runStart[at]; r < d.blocks.runStart[at + 1]; r++) {
                    BlockState state = d.states[d.blocks.runBlock[r]];
                    if (!wet && (state.isAir() || !state.getFluidState().isEmpty())) {
                        continue;
                    }
                    int to = Math.min(d.blocks.runY[r] + d.blocks.runLen[r] - 1, y + up);
                    for (int h = Math.max(d.blocks.runY[r], y - down); h <= to; h++) {
                        b.set(i, h - y, k, state);
                    }
                }
            }
        }
    }
}
