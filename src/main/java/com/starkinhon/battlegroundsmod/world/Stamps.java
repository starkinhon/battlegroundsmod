// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.pacote.ArenaCod;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

// The trees, the rocks and the little buildings of the places made from zero (Lugar), one by one over the rest of their lands, so that what is
// walked through between them is as good as they are (Stark 2027-01-01: the biome must have "suas partes só de gerações naturais [...] só pro
// player andar, ver essa beleza"). The buildings are few, far apart and never the same for long. Each is drawn by the previews' own generators
// (tools/mundo/lugar/Estampas.java) and baked by exporta.py into lugares/estampas.bin; where each stands comes from the position alone.
final class Stamps {
    private static final String FILE = "/data/soulsbattlegrounds/lugares/estampas";
    private static final int SEA = SoulsLand.SEA, SIDE = 50, ROW = 16, FIRST = -400 + 25;
    private static final Rotation[] TURNS = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};

    // Whether the land's own great things leave room at a spot, so many blocks round.
    interface Room {
        boolean at(int x, int z, int r);
    }

    // One sort of them in a biome: at most one to a cell, by chance; level: how far round its foot the ground must be near level; low, high:
    // the heights over the sea where it stands.
    private record Sort(int cell, double chance, int level, int low, int high, int seed, String... names) {
    }

    private static final Map<Integer, List<Sort>> SORTS = new HashMap<>();

    private static void sorts(int biome, Sort... sorts) {
        SORTS.put(biome, List.of(sorts));
    }

    private static Sort tree(int cell, double chance, int seed, String... names) {
        return new Sort(cell, chance, 2, 2, 90, seed, names);
    }

    private static Sort rock(int cell, double chance, int seed, String... names) {
        return new Sort(cell, chance, 3, 1, 90, seed, names);
    }

    // What people left: about one in three hundred blocks of the way, each time another.
    private static Sort rare(String... names) {
        return new Sort(210, .62, 6, 2, 60, 9000, names);
    }

    static {
        sorts(SoulsLand.LANDS, tree(17, .42, 9010, "arvore"), tree(34, .35, 9020, "cipreste"), rock(74, .34, 9030, "pilar", "pedra_listrada"), rock(30, .3, 9040, "pedra"), rare("poco", "acampamento", "ruina", "totem"));
        sorts(SoulsLand.NORTH, tree(13, .55, 9010, "nevado"), rock(64, .4, 9020, "cristal"), rock(46, .3, 9030, "rocha"), rare("cabana", "acampamento", "ruina"));
        sorts(SoulsLand.PEAKS, tree(20, .4, 9010, "arvore", "pinho"), rock(50, .5, 9020, "pilar"), rock(28, .35, 9030, "pedra_listrada"), rare("acampamento", "totem", "poco", "ruina_clara"));
        sorts(SoulsLand.DESERT, tree(24, .5, 9010, "cacto"), rare("acampamento", "ruina_clara", "poco"));
        sorts(SoulsLand.SOUTH_SEA, new Sort(12, .6, 1, 1, 30, 9010, "palma"), new Sort(104, .42, 0, -12, -2, 9020, "rochedo"), new Sort(190, .6, 3, 1, 4, 9000, "bote", "naufragio", "bote"));
        sorts(SoulsLand.KARIN, tree(17, .4, 9010, "arvore", "pinho"), rock(28, .35, 9020, "pedra"), rare("totem", "acampamento", "totem", "poco"));
        sorts(SoulsLand.PAOZU, tree(18, .4, 9010, "pinho", "arvore"), rock(60, .3, 9020, "agulha"), rock(28, .35, 9030, "pedra"), rare("acampamento", "poco", "santuario", "minka"));
        sorts(SoulsLand.LEAF, rock(36, .4, 9010, "tora"), rock(32, .4, 9020, "pedra"), rare("santuario", "poco", "ruina", "acampamento"));
        sorts(SoulsLand.RAIN, rare("ruina_negra", "ruina", "santuario_velho"));
        sorts(SoulsLand.MIST_SEA, new Sort(13, .5, 1, 3, 60, 9010, "pinheiro"), new Sort(40, .4, 3, 3, 40, 9020, "pedra", "rocha"), new Sort(150, .6, 3, 1, 30, 9000, "bote", "santuario_velho", "ruina"));
        sorts(SoulsLand.WIND, tree(34, .35, 9010, "cacto"), rare("ruina_clara", "poco", "acampamento", "ruina_clara"));
        sorts(SoulsLand.DEATH, rock(34, .4, 9010, "tora_escura"), rare("santuario_velho", "ruina", "acampamento"));
        sorts(SoulsLand.VALLEY, tree(22, .5, 9010, "pinheiro", "cedro"), rock(30, .4, 9020, "pedra", "rocha"), rare("ruina", "santuario_velho", "acampamento"));
        sorts(SoulsLand.TEMPLES, tree(18, .5, 9010, "cedro", "sakura"), new Sort(88, .4, 3, 3, 60, 9020, "cedrao"), rock(30, .35, 9030, "pedra"), rare("santuario", "sino", "ruina"));
        sorts(SoulsLand.KYOTO, tree(20, .45, 9010, "bordo", "sakura", "bordo"), rock(34, .35, 9020, "pedra"), rare("santuario", "minka", "sino", "poco"));
        sorts(SoulsLand.VILLAGE, rock(34, .3, 9010, "tora_escura"), rare("minka_velha", "santuario_velho", "poco"));
        sorts(SoulsLand.DAGON, new Sort(14, .55, 1, 1, 6, 9010, "palma"), tree(14, .6, 9020, "selva"), new Sort(92, .42, 0, -14, 1, 9030, "torre_branca"), new Sort(190, .6, 3, 1, 5, 9000, "naufragio", "bote", "ruina_clara"));
        sorts(SoulsLand.JOGO, tree(21, .5, 9010, "queimada", "bordo_fogo", "queimada"), rock(64, .45, 9020, "orgao"), rock(58, .4, 9030, "fumarola"), rare("terma", "santuario_velho", "ruina_negra"));
        sorts(SoulsLand.HANAMI, tree(26, .5, 9010, "cogumelo"), tree(28, .5, 9020, "flor"), rock(34, .35, 9030, "pedra", "tora"), rare("santuario", "ruina", "santuario"));
        sorts(SoulsLand.BLACK, rock(24, .4, 9010, "pedra_negra", "tora_escura"), rare("ruina_negra", "santuario_velho", "ruina_negra"));
        sorts(SoulsLand.COLONY, tree(15, .5, 9010, "arvore"), rock(26, .45, 9020, "pedra"), rock(38, .5, 9030, "ruina"), rare("ruina_negra", "acampamento", "ruina"));
    }

    // ---- what they are made of

    private record Stamp(short[] dx, short[] dz, int[] from, short[] y, short[] length, short[] block, int reach, boolean built) {
    }

    private record All(Map<String, Stamp[]> stamps, BlockState[][] states) {
    }

    private static volatile All all;

    private static All all() {
        All a = all;
        if (a == null) {
            synchronized (Stamps.class) {
                a = all;
                if (a == null) {
                    try {
                        all = a = read();
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
            }
        }
        return a;
    }

    private static All read() throws IOException {
        ArenaCod.Blocks b = Pacote.arena(Stamps.class.getResourceAsStream(FILE + ".bin"));
        BlockState[][] states = new BlockState[4][b.palette.length];
        for (int i = 0; i < b.palette.length; i++) {
            BlockState s;
            try {
                s = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), b.palette[i], false).blockState();
            } catch (CommandSyntaxException e) {
                s = Blocks.AIR.defaultBlockState();
                BattlegroundsMod.LOGGER.warn("[lugar] estampas: bloco desconhecido: {}", b.palette[i]);
            }
            if (s.hasProperty(LeavesBlock.PERSISTENT)) {
                s = s.setValue(LeavesBlock.PERSISTENT, true);
            }
            for (int t = 0; t < 4; t++) {
                states[t][i] = s.rotate(TURNS[t]);
            }
        }
        // the columns of each one's square
        Map<Integer, List<Integer>> slots = new HashMap<>();
        for (int c = 0; c < b.colX.length; c++) {
            if (b.runStart[c + 1] > b.runStart[c]) {
                slots.computeIfAbsent(Math.floorDiv(b.colX[c] + 400, SIDE) + Math.floorDiv(b.colZ[c] + 400, SIDE) * ROW, k -> new ArrayList<>()).add(c);
            }
        }
        Map<String, Stamp[]> stamps = new HashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(Stamps.class.getResourceAsStream(FILE + ".txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] q = line.split(" ");
                if (q.length == 3) {
                    Stamp[] of = new Stamp[Integer.parseInt(q[1])];
                    for (int i = 0; i < of.length; i++) {
                        int slot = Integer.parseInt(q[2]) + i;
                        of[i] = stamp(b, states[0], slots.getOrDefault(slot, List.of()), FIRST + slot % ROW * SIDE, FIRST + slot / ROW * SIDE);
                    }
                    stamps.put(q[0], of);
                }
            }
        }
        return new All(stamps, states);
    }

    private static Stamp stamp(ArenaCod.Blocks b, BlockState[] states, List<Integer> columns, int cx, int cz) {
        int n = columns.size(), runs = 0, reach = 0;
        boolean built = false;
        for (int c : columns) {
            runs += b.runStart[c + 1] - b.runStart[c];
        }
        Stamp s = new Stamp(new short[n], new short[n], new int[n + 1], new short[runs], new short[runs], new short[runs], 0, false);
        for (int i = 0, at = 0; i < n; i++) {
            int c = columns.get(i);
            s.dx[i] = (short) (b.colX[c] - cx);
            s.dz[i] = (short) (b.colZ[c] - cz);
            reach = Math.max(reach, Math.max(Math.abs(s.dx[i]), Math.abs(s.dz[i])));
            for (int r = b.runStart[c]; r < b.runStart[c + 1]; r++, at++) {
                s.y[at] = b.runY[r];
                s.length[at] = b.runLen[r];
                s.block[at] = b.runBlock[r];
                built |= states[b.runBlock[r]].isAir();
            }
            s.from[i + 1] = at;
        }
        return new Stamp(s.dx, s.dz, s.from, s.y, s.length, s.block, reach, built);
    }

    // ---- where they stand

    // This chunk's part of every one of a biome's that reaches it.
    static void grow(WorldGenLevel level, SoulsLand land, int cx, int cz, int biome, Room room) {
        List<Sort> sorts = SORTS.get(biome);
        if (sorts == null) {
            return;
        }
        All a = all();
        int x0 = cx << 4, z0 = cz << 4, far = SIDE / 2;
        for (Sort sort : sorts) {
            for (int i = Math.floorDiv(x0 - far, sort.cell) - 1; i <= Math.floorDiv(x0 + 15 + far, sort.cell); i++) {
                for (int k = Math.floorDiv(z0 - far, sort.cell) - 1; k <= Math.floorDiv(z0 + 15 + far, sort.cell); k++) {
                    int seed = sort.seed + biome * 64;
                    if (h32(i, k, seed) >= sort.chance) {
                        continue;
                    }
                    int x = i * sort.cell + (int) (h32(i, k, seed + 1) * sort.cell * .8), z = k * sort.cell + (int) (h32(i, k, seed + 2) * sort.cell * .8);
                    if (x + far < x0 || x - far > x0 + 15 || z + far < z0 || z - far > z0 + 15) {
                        continue;
                    }
                    String name = sort.names[(int) (h32(i, k, seed + 3) * sort.names.length)];
                    Stamp[] of = a.stamps.get(name);
                    Stamp s = of == null ? null : of[(int) (h32(i, k, seed + 4) * of.length)];
                    if (s == null || x + s.reach < x0 || x - s.reach > x0 + 15 || z + s.reach < z0 || z - s.reach > z0 + 15 || !good(land, biome, sort, x, z, room, s)) {
                        continue;
                    }
                    put(level, land, a.states, s, x, z, (int) (h32(i, k, seed + 5) * 4), x0, z0);
                }
            }
        }
    }

    private static boolean good(SoulsLand land, int biome, Sort sort, int x, int z, Room room, Stamp s) {
        int y = land.ground(x, z);
        if (land.biome(x, z) != biome || y - SEA < sort.low || y - SEA > sort.high || land.placed(x, z, 12 + s.reach) || land.built(x, z)) {
            return false;
        }
        int n = sort.level;
        for (int q = n; q > 0; q -= 3) {
            for (int a = -q; a <= q; a += q) {
                for (int b = -q; b <= q; b += q) {
                    if (Math.abs(land.ground(x + a, z + b) - y) > (n > 3 ? 2 : 3)) {
                        return false;
                    }
                }
            }
        }
        return land.biome(x - s.reach, z) == biome && land.biome(x + s.reach, z) == biome && land.biome(x, z - s.reach) == biome && land.biome(x, z + s.reach) == biome
                && room.at(x, z, n + 2);
    }

    private static void put(WorldGenLevel level, SoulsLand land, BlockState[][] states, Stamp s, int ox, int oz, int turn, int x0, int z0) {
        int oy = land.ground(ox, oz), top = level.getMaxBuildHeight() - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < s.dx.length; i++) {
            int a = s.dx[i], b = s.dz[i], x = ox + (turn == 0 ? a : turn == 1 ? -b : turn == 2 ? -a : b), z = oz + (turn == 0 ? b : turn == 1 ? a : turn == 2 ? -b : -a);
            if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
                continue;
            }
            int last = 0;
            for (int r = s.from[i]; r < s.from[i + 1]; r++) {
                BlockState state = states[turn][s.block[r]];
                boolean solid = state.isSolid(), leaves = state.is(BlockTags.LEAVES);
                if (r == s.from[i] && s.y[r] <= 1 && solid && !leaves) {
                    // on a slope its foot goes on down to the ground
                    for (int y = oy + s.y[r] - 1, k = 0; k < 7 && y > land.ground(x, z); y--, k++) {
                        level.setBlock(pos.set(x, y, z), state, 2);
                    }
                }
                for (int y = oy + s.y[r]; y < oy + s.y[r] + s.length[r] && y < top; y++) {
                    BlockState there = level.getBlockState(pos.set(x, y, z));
                    if (state.is(Blocks.CACTUS) && !state.canSurvive(level, pos)) {
                        // off the sand, or against a block: it would break and drop at the first touch
                        break;
                    }
                    // leaves and plants only into the air; the rooms of a building are kept open over its own floor
                    if (solid && !leaves || !state.getFluidState().isEmpty() || there.isAir() || there.canBeReplaced() && there.getFluidState().isEmpty() || state.isAir()) {
                        if (there != state) {
                            level.setBlock(pos, state, 2);
                        }
                    }
                }
                last = oy + s.y[r] + s.length[r];
            }
            if (s.built && last > oy + 1) {
                // (the rest of a trunk that stood there)
                for (int y = last; y < top && level.getBlockState(pos.set(x, y, z)).is(BlockTags.LOGS); y++) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
