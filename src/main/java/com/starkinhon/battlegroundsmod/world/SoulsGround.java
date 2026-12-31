// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

// The ground of the biomes made anew (Stark 2026-12-31, the preview "biomas"; tools/mundo: naruto.py, jujutsu.py, dragao.py): what each
// column wears on top, what is under it, and the bands or the upright veins of its rock. SoulsSkin lays it. h is the height over the
// sea's surface as in the preview (the block at SEA is 0), drop how far the column stands over its lowest neighbour.
final class SoulsGround {
    // What a column is made of. head: its top block; bed: what a cliff shows; soil: what lies under the head where no cliff shows it (or
    // null); rock: the block that takes the colours of "bands" (every "thick" blocks of height, or in upright veins when "veins").
    static final class Column {
        BlockState head, bed, soil, rock;
        BlockState[] bands;
        int thick = 1;
        double sway = 2.2, thin, lean;
        boolean veins, mossy;
        // over the ground, up to the sea's surface: the ice on a lake; and fire standing over the column's own top, up to "up"
        BlockState lid;
        int up = Integer.MIN_VALUE;

        BlockState at(int x, int y, int z, BlockState block) {
            if (block != rock || bands == null) {
                return block;
            }
            int q, h = y - SoulsLand.SEA;
            if (veins) {
                if (veinAt == Double.MAX_VALUE) {
                    veinAt = wave(x, z, thin, 2, 955) * 1.6 + .25 * h32(x, z, 956);
                    veinTurn = wave(x, z, 20, 2, 957) * 5;
                }
                q = (int) Math.floor((veinAt + h * lean + .35 * Math.sin(h * .21 + veinTurn)) * 4);
            } else {
                if (bent == Integer.MAX_VALUE) {
                    bent = (int) Math.rint(wave(x, z, 26, 2, 951) * sway);
                }
                q = Math.floorDiv(h + bent, thick);
            }
            if (mossy) {
                // moss runs down the needles in stripes
                if (moss == Double.MAX_VALUE) {
                    moss = wave(x, z, 7, 2, 1540);
                }
                if (moss + .22 * Math.sin(h * .19 + x * .3) > .16) {
                    return MOSS;
                }
            }
            return bands[Math.floorMod(q, bands.length)];
        }

        private double veinAt = Double.MAX_VALUE, veinTurn, moss = Double.MAX_VALUE;
        private int bent = Integer.MAX_VALUE;
    }

    private static final Map<String, BlockState> STATES = new ConcurrentHashMap<>();

    // A block by its name; with no "minecraft:" or mod id, the mod's own when it has one so called. Leaves never wither.
    static BlockState of(String name) {
        return STATES.computeIfAbsent(name, n -> {
            ResourceLocation own = ResourceLocation.fromNamespaceAndPath("soulsbattlegrounds", n);
            ResourceLocation id = BuiltInRegistries.BLOCK.containsKey(own) ? own : ResourceLocation.withDefaultNamespace(n);
            if (!BuiltInRegistries.BLOCK.containsKey(id)) {
                throw new IllegalArgumentException("No block called " + n);
            }
            BlockState s = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
            return s.hasProperty(LeavesBlock.PERSISTENT) ? s.setValue(LeavesBlock.PERSISTENT, true) : s;
        });
    }

    static BlockState[] all(String names) {
        String[] n = names.split(" ");
        BlockState[] out = new BlockState[n.length];
        for (int i = 0; i < n.length; i++) {
            out[i] = of(n[i]);
        }
        return out;
    }

    private static final BlockState GRASS = of("grass_block"), MOSS = of("moss_block"), PODZOL = of("podzol"), DIRT = of("dirt"), SAND = of("sand"),
            GRAVEL = of("gravel"), CLAY = of("clay"), STONE = of("stone"), MUD = of("mud"), DRIPSTONE = of("dripstone_block"), WATER = of("water"),
            LAVA = of("lava"), STATUE = of("pedra_da_estatua"), PEAK = of("pedra_do_pico"), DEEPSLATE = of("deepslate"), SNOW = of("snow_block"),
            PACKED = of("packed_ice"), BLUE = of("blue_ice"), COARSE = of("coarse_dirt"), PACKED_MUD = of("packed_mud"), PATH = of("dirt_path"),
            SANDSTONE = of("sandstone"), SMOOTH = of("smooth_sandstone"), BLACKSTONE = of("blackstone"), GOLD = of("deserto_areia"),
            GOLD_ROCK = of("deserto_rocha"), GOLD_LIGHT = of("deserto_rocha_clara"), WET_SAND = of("areia_molhada"), METAL = of("metal_da_chuva_escuro"),
            BASALT = of("basalto_do_jogo"), BASALT_DARK = of("basalto_escuro_do_jogo"), MAGMA = of("basalto_rachado_de_magma"),
            BLACK_EARTH = of("terra_negra"), DAGON_SAND = of("areia_de_dagon"), MOSSY_COBBLE = of("mossy_cobblestone");
    static final BlockState[] FIRE_ROCK = all("dripstone_block dripstone_block granite packed_mud dripstone_block terracotta granite dripstone_block brown_terracotta"),
            SLABS = all("stone andesite andesite pedra_da_estatua pedra_da_estatua tuff stone pedra_da_estatua_escura pedra_da_estatua deepslate andesite pedra_da_estatua cobbled_deepslate"),
            NEEDLE = all("andesite mossy_cobblestone pedra_do_pico pedra_do_pico moss_block pedra_do_pico_clara andesite tuff moss_block pedra_do_pico"),
            PITCH = all("deepslate cobbled_deepslate deepslate tuff cobbled_deepslate deepslate tuff andesite tuff"),
            GOLDEN = all("deserto_areia deserto_rocha_clara deserto_areia deserto_areia deserto_rocha_clara smooth_sandstone deserto_areia deserto_rocha_clara deserto_rocha deserto_rocha_clara deserto_areia deserto_areia"),
            GRANITE = all("stone andesite stone andesite pedra_do_pico polished_andesite stone tuff andesite"),
            KYOTO = all("stone andesite mossy_cobblestone stone tuff"),
            VOLCANO = all("basalto_do_jogo basalto_do_jogo basalto_escuro_do_jogo basalto_do_jogo escoria basalto_do_jogo basalto_escuro_do_jogo basalto_escuro_do_jogo basalto_do_jogo cinza_vulcanica basalto_do_jogo"),
            BLACK = all("blackstone deepslate blackstone cobbled_deepslate basalt"),
            ICE_ROCK = all("stone andesite stone tuff stone andesite deepslate stone stone cobbled_deepslate"),
            STRIPES = all("smooth_sandstone smooth_sandstone terracotta sandstone smooth_sandstone orange_terracotta yellow_terracotta smooth_sandstone packed_mud terracotta white_terracotta smooth_sandstone light_gray_terracotta brown_terracotta sandstone orange_terracotta");

    private SoulsGround() {
    }

    // The biomes whose ground is made here.
    static boolean has(int b) {
        return b != SoulsLand.LANDS && b != SoulsLand.DESERT && b != SoulsLand.KARIN && b != SoulsLand.PAOZU && b != SoulsLand.SHIBUYA && b != SoulsLand.COLONY;
    }

    private static void bands(Column c, BlockState rock, BlockState[] of, int thick, double sway) {
        c.rock = rock;
        c.bands = of;
        c.thick = thick;
        c.sway = sway;
    }

    private static void veins(Column c, BlockState rock, BlockState[] of, double thin, double lean) {
        c.rock = rock;
        c.bands = of;
        c.veins = true;
        c.thin = thin;
        c.lean = lean;
    }

    // How much of the fire of the Terras do Jogo a column holds: 0 none, 1 within its bed, 2 it is fire.
    static int fire(SoulsLand land, SoulsLand.Tile t, int x, int z) {
        int i = (x & 15) << 4 | z & 15;
        if (t.biome[i] != SoulsLand.JOGO || t.whole[i] < .97f) {
            return 0;
        }
        double cx = x + land.landX, cz = z + land.landZ, d = t.far[i], a = Reliefs.fireFar(cx, cz, d);
        if (a < 34) {
            return 2;
        }
        if (a > 92 && Reliefs.fireVein(cx, cz) < .017) {
            return 2;
        }
        double q = a > 60 && a < 215 ? Reliefs.fireTongue(d, t.turn[i]) : 99;
        return q < 1.6 ? 2 : q < 3.4 ? 1 : 0;
    }

    // Whether a spot of the Terras do Jogo is off the volcano's mouth and has no fire within four blocks.
    static boolean cold(SoulsLand land, int x, int z) {
        SoulsLand.Tile t = land.tile(x >> 4, z >> 4);
        int i = (x & 15) << 4 | z & 15;
        if (t.biome[i] != SoulsLand.JOGO || Reliefs.fireFar(x + land.landX, z + land.landZ, t.far[i]) < 76) {
            return false;
        }
        for (int a = -4; a <= 4; a += 2) {
            for (int b = -4; b <= 4; b += 2) {
                if (Math.abs(a) + Math.abs(b) <= 6 && fire(land, land.tile(x + a >> 4, z + b >> 4), x + a, z + b) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    // The colour a bed of rock has at a block, for what is built of the same rock.
    static BlockState band(BlockState[] of, int thick, double sway, int x, int y, int z) {
        return of[Math.floorMod(Math.floorDiv(y - SoulsLand.SEA + (int) Math.rint(wave(x, z, 26, 2, 951) * sway), thick), of.length)];
    }

    static Column column(SoulsLand land, SoulsLand.Tile t, int x, int z, int i, int k, int top, int drop) {
        Column c = new Column();
        int h = top - SoulsLand.SEA;
        double cx = x + land.landX, cz = z + land.landZ, n2 = wave(x, z, 22, 3, 902), n3 = wave(x, z, 8, 2, 903);
        boolean cliff = drop > 3;
        switch (k) {
            case SoulsLand.LEAF -> {
                double wood = wave(x, z, 74, 3, 1104);
                c.head = h < -2 ? n2 > .05 ? CLAY : GRAVEL : h < 1 ? SAND : cliff ? n3 > .15 ? GRASS : DRIPSTONE
                        : drop < 3 && h > 1 && Math.abs(wave(x, z, 190, 2, 1105)) < .016 ? PATH
                        : drop >= 2 && n3 > -.3 ? MOSS : wood > .28 && n3 > .1 ? PODZOL : n2 > .22 ? MOSS : GRASS;
                c.bed = DRIPSTONE;
                c.soil = drop > 2 ? null : DIRT;
                bands(c, DRIPSTONE, FIRE_ROCK, 1, 2.2);
            }
            case SoulsLand.DEATH -> {
                c.head = h < 2 || wave(x, z, 40, 2, 901) + n3 * .3 > .42 ? MUD : n2 < -.22 ? of("rooted_dirt") : n2 > .12 ? MOSS : PODZOL;
                c.bed = n3 > .2 ? PACKED_MUD : MUD;
            }
            case SoulsLand.VALLEY -> {
                boolean high = h > 12;
                double g = high ? Reliefs.valleyRiver(cx, cz) : 0;
                c.head = h < -3 ? STONE : h < 1 ? GRAVEL : !high && n2 > 0 && !cliff ? GRAVEL : cliff ? n3 > .28 ? MOSS : STATUE
                        : !high ? GRASS : g < 70 && n3 > .1 ? STONE : n2 > .3 ? MOSS : GRASS;
                c.bed = STATUE;
                c.soil = drop < 2 ? DIRT : null;
                bands(c, STATUE, SLABS, 1, 3.2);
            }
            case SoulsLand.RAIN -> {
                boolean slab = wave(x, z, 46, 2, 1430) > .06, seam = Math.floorMod(x, 9) == 0 || Math.floorMod(z, 9) == 0;
                c.head = h < 0 ? h < -2 && n2 > 0 ? GRAVEL : MUD
                        : slab ? seam ? of("polished_deepslate") : n3 < -.32 ? of("polished_andesite") : n3 > .2 ? of("light_gray_concrete") : of("gray_concrete")
                        : n2 < -.2 ? MOSS : n2 > .15 ? GRAVEL : MUD;
                c.bed = n3 > .3 ? STONE : slab || drop > 2 ? METAL : MUD;
                if (h > 0 && drop <= 0 && n3 + n2 * .5 > .34) {
                    c.head = WATER;
                }
            }
            case SoulsLand.MYOBOKU -> {
                c.head = h < 1 ? n2 > 0 ? MUD : CLAY : cliff ? n3 > -.05 ? MOSS : PEAK : n2 > .05 ? MOSS : GRASS;
                c.bed = PEAK;
                c.soil = drop < 2 ? DIRT : null;
                bands(c, PEAK, NEEDLE, 2, 4);
                c.mossy = true;
            }
            case SoulsLand.MIST_SEA -> {
                c.head = h < -5 ? n2 > 0 ? GRAVEL : STONE : h < 3 ? n2 > .1 ? STONE : GRAVEL : cliff ? n3 > .3 ? MOSS : DEEPSLATE
                        : n2 < -.3 && h < 14 ? PODZOL : n2 > .05 ? MOSS : GRASS;
                c.bed = h < 1 ? STONE : DEEPSLATE;
                c.soil = h >= 1 && drop < 2 ? DIRT : null;
                veins(c, DEEPSLATE, PITCH, 7, .05);
            }
            case SoulsLand.WIND -> {
                double r = Reliefs.oasis(cx, cz), sail = h > 28 ? wave(x * .8 + z * .6, (z * .8 - x * .6) * .22, 9, 3, 1711) : 0;
                boolean green = r < 19 + n3 * 4;
                c.head = h < 1 ? WET_SAND : green ? n3 > .3 ? MOSS : GRASS : drop > 2 && h > 12 ? GOLD_ROCK
                        : h > 28 ? sail < -.30 ? GOLD_LIGHT : sail > .24 ? SAND : sail > .02 ? SMOOTH : GOLD : GOLD;
                c.bed = h > 24 || cliff ? GOLD_ROCK : GOLD;
                bands(c, GOLD_ROCK, GOLDEN, 2, 3);
            }
            case SoulsLand.TEMPLES -> {
                double pink = h < 34 && h > 0 && n3 > -.05 ? wave(x, z, 66, 2, 2130) : 0;
                c.head = h < 1 ? GRAVEL : cliff ? n3 > .18 ? MOSS : STONE : pink > .11 ? MOSS : n2 < -.2 ? PODZOL : n2 > .08 ? MOSS : GRASS;
                c.bed = STONE;
                c.soil = drop < 2 ? DIRT : null;
                veins(c, STONE, GRANITE, 9, .03);
            }
            case SoulsLand.KYOTO -> {
                double zone = wave(x, z, 74, 3, 2230);
                boolean bamboo = h > 2 && wave(x, z, 88, 2, 2231) > .20;
                c.head = h < 1 ? n2 > 0 ? CLAY : GRAVEL : cliff ? STONE : bamboo ? n3 > .1 ? MOSS : PODZOL
                        : Math.abs(zone) < .10 && n3 > .1 ? of("chao_de_folhas_laranjas") : zone < -.12 && n3 > -.1 ? of("chao_de_folhas_douradas")
                        : zone > .12 && n3 > -.1 ? of("chao_de_folhas_vermelhas") : n2 > 0 ? MOSS : GRASS;
                c.bed = STONE;
                c.soil = drop < 2 ? DIRT : null;
                veins(c, STONE, KYOTO, 8, .05);
            }
            case SoulsLand.VILLAGE -> {
                c.head = h < 1 || h == 1 && n3 > -.1 || n3 > .30 ? MUD : n2 < -.12 ? of("capim_morto") : n2 > .15 ? MOSS : of("capim_encharcado");
                c.bed = n3 > .1 ? PACKED_MUD : MUD;
            }
            case SoulsLand.DAGON -> {
                c.head = cliff ? SANDSTONE : h < -14 && n2 > 0 ? GRAVEL : h < -8 ? SAND : h == 0 || h == 1 ? WET_SAND
                        : h > 4 && n3 <= .3 ? n2 > .1 ? MOSS : GRASS : DAGON_SAND;
                c.bed = SANDSTONE;
                c.soil = drop < 2 ? DAGON_SAND : null;
            }
            case SoulsLand.JOGO -> volcano(c, land, t, x, z, i, h, n2, n3);
            case SoulsLand.HANAMI -> {
                boolean meadow = wave(x, z, 78, 2, 2620) > .06;
                c.head = h < 1 ? n2 > 0 ? SAND : CLAY : cliff ? n3 > 0 ? MOSSY_COBBLE : MOSS : !meadow && n2 < -.24 ? PODZOL : n2 > .12 ? MOSS : GRASS;
                c.bed = MOSSY_COBBLE;
                c.soil = DIRT;
            }
            case SoulsLand.BLACK -> {
                c.head = h < 1 ? BLACK_EARTH : cliff ? BLACKSTONE : n3 > -.12 && Math.abs(wave(x, z, 58, 3, 2720)) < .013 ? of("veio_amaldicoado")
                        : n3 > 0 && wave(x, z, 48, 3, 901) > .16 ? of("raiz_negra") : n2 < -.22 ? of("capim_morto") : n2 > .16 ? PODZOL : BLACK_EARTH;
                c.bed = drop > 2 ? BLACKSTONE : BLACK_EARTH;
                veins(c, BLACKSTONE, BLACK, 7, .05);
            }
            case SoulsLand.NORTH -> {
                boolean rock = drop > 2 && h > 14 && !(drop < 6 && wave(x, z, 48, 3, 901) + .5 * n2 > .02), ice = h > 3 && Reliefs.glacier(cx, cz) < .062;
                boolean fall = rock && h < 80 && wave(x, z, 26, 2, 3107) > .34;
                c.head = fall ? PACKED : ice && Math.abs(n3) < .05 ? BLUE : ice && n2 > -.05 ? PACKED : h < 0 ? GRAVEL : rock ? STONE : SNOW;
                c.bed = ice || fall ? n3 > .12 ? BLUE : PACKED : rock ? STONE : SNOW;
                veins(c, STONE, ICE_ROCK, 9, .04);
                if (h < 0) {
                    // the lake is shut by ice, the wind has swept part of it
                    c.lid = Math.abs(wave(x, z, 28, 3, 3108)) < .028 ? BLUE : n2 > .16 ? SNOW : PACKED;
                }
            }
            case SoulsLand.PEAKS -> {
                double[] mark = new double[1];
                Reliefs.peaks(cx, cz, t.whole[i] > .97f ? 1 : 0, mark);
                double m = mark[0], wheat = wave(x, z, 58, 2, 3203);
                c.head = h < 1 ? SAND : drop > 1 ? SMOOTH : m < .8 ? of("brown_terracotta") : m < 1.25 ? PACKED_MUD : m < 1.7 + .5 * n3 ? COARSE
                        : wheat > .30 && n3 > 0 ? COARSE : Math.abs(wheat) < .05 ? SMOOTH : n2 > .34 ? PACKED_MUD : GRASS;
                c.bed = SMOOTH;
                c.soil = drop < 1 ? DIRT : null;
                bands(c, SMOOTH, STRIPES, 2, 2.2);
            }
            default -> { // SOUTH_SEA
                c.head = h < -4 && n3 > .42 ? SMOOTH : h < -10 && n2 > .15 ? GRAVEL : h > 3 ? n2 > .22 ? MOSS : GRASS : SAND;
                c.bed = SANDSTONE;
                c.soil = drop < 3 ? SAND : null;
            }
        }
        return c;
    }

    private static void volcano(Column c, SoulsLand land, SoulsLand.Tile t, int x, int z, int i, int h, double n2, double n3) {
        double cx = x + land.landX, cz = z + land.landZ, n1 = wave(x, z, 48, 3, 901);
        boolean inside = t.biome[i] == SoulsLand.JOGO && t.whole[i] >= .97f;
        double d = inside ? t.far[i] : 999, a = inside ? Reliefs.fireFar(cx, cz, d) : 999, vein = inside ? Reliefs.fireVein(cx, cz) : 1;
        double q = a > 60 && a < 215 ? Reliefs.fireTongue(d, t.turn[i]) : 99;
        c.bed = n3 > .2 ? BASALT_DARK : BASALT;
        bands(c, BASALT, VOLCANO, 1, 4);
        if (a < 34 || a > 92 && vein < .017 || q < 1.6) {
            c.head = LAVA;
            c.up = SoulsLand.SEA + h;
            // the fire runs down each step: a lower column is full up to its neighbour that burns
            for (int s = 0; s < 4; s++) {
                int u = x + (s == 0 ? 1 : s == 1 ? -1 : 0), w = z + (s == 2 ? 1 : s == 3 ? -1 : 0);
                int y = land.top(u, w);
                if (y > c.up && y < SoulsLand.SEA + h + 12 && fire(land, land.tile(u >> 4, w >> 4), u, w) == 2) {
                    c.up = y;
                }
            }
            return;
        }
        c.head = h < 1 ? BASALT_DARK : q < 3 && n3 > .1 ? MAGMA : q < 3.4 ? of("obsidian")
                : a > 62 && a < 190 && Math.floorMod(Math.floorDiv(h, 3), 5) == 0 && h32(x, z, 2511) < .62 ? of("faixa_de_ferro")
                : a > 100 && wave(x, z, 30, 2, 2510) > .56 ? of("enxofre") : a < 42 ? of("rocha_derretida")
                : vein < .028 && a > 80 && n3 > 0 ? of("rocha_derretida") : vein < .034 && a > 80 || Math.abs(n1) < .025 && a > 60 ? MAGMA
                : n1 > .2 && n3 > 0 ? of("escoria") : n2 < -.18 ? of("cinza_vulcanica") : n2 > .12 ? BASALT_DARK : BASALT;
    }
}
