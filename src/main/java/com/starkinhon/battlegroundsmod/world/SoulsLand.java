// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.smooth;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

// The making of the Souls world (Stark 2026-12-31: "gostaria de fazer um remake na geração de biomas"; the map and the border in 3D
// approved the same day): which biome stands where and how high its land is, for any column, from hashes of its position. It is
// tools/mundo/geracao.py in Java, the same numbers (tools/mundo/confere_geracao.py compares the two).
// Each universe is a country about 3400 blocks across, on a grid of hexagons of three colours: a country only touches the other two
// universes, and every corner is where the three meet. A country holds each biome of its universe once, one in the middle and the
// others round it in a fixed order, the cold ones to one side and the hot ones to the other. Every biome has its own relief, and near
// a border the reliefs melt into each other. The world's middle is always in Terras do Dragão, towards a corner of three universes.
// Over that, the ground is levelled where a place of WorldSites will stand (Spot), so no building is cut into a hill.
public final class SoulsLand {
    static final double COUNTRY = 3400, MIX = 200, BEND = 420;
    // The first air block over land of height 0 here is SEA + 1: heights are blocks over the water's surface.
    static final int SEA = 63;

    // A biome in its country: angle (90 the cold side, 270 the hot one), how far from the middle, size.
    private record Part(ResourceKey<Biome> biome, double angle, double far, double size) {
    }

    private static final Part[][] COUNTRIES = {
            {new Part(ModWorldgen.TERRAS_DO_DRAGAO, 0, 0, 1.12), new Part(ModWorldgen.NORTE_GELADO, 90, .36, 1.06),
                    new Part(ModWorldgen.PICOS_DO_DRAGAO, 148, .35, .92), new Part(ModWorldgen.DESERTO_VERMELHO, 206, .36, 1.0),
                    new Part(ModWorldgen.MAR_DO_SUL, 268, .37, 1.1), new Part(ModWorldgen.TERRA_SAGRADA, 330, .35, .94),
                    new Part(ModWorldgen.MONTANHAS_PAOZU, 32, .35, 1.0)},
            {new Part(ModWorldgen.FLORESTA_DA_FOLHA, 0, 0, 1.1), new Part(ModWorldgen.VILA_DA_CHUVA, 90, .35, .96),
                    new Part(ModWorldgen.MONTE_MYOBOKU, 146, .35, .94), new Part(ModWorldgen.MAR_DA_NEVOA, 204, .37, 1.08),
                    new Part(ModWorldgen.DESERTO_DO_VENTO, 268, .36, 1.06), new Part(ModWorldgen.FLORESTA_DA_MORTE, 326, .34, .9),
                    new Part(ModWorldgen.VALE_DO_FIM, 32, .35, .96)},
            {new Part(ModWorldgen.SHIBUYA, 0, 0, 1.06), new Part(ModWorldgen.TEMPLOS_ANTIGOS, 90, .36, 1.0),
                    new Part(ModWorldgen.OUTONO_DE_KYOTO, 138, .36, 1.0), new Part(ModWorldgen.ALDEIA_AMALDICOADA, 182, .35, .92),
                    new Part(ModWorldgen.MAR_DE_DAGON, 226, .38, 1.08), new Part(ModWorldgen.TERRAS_DO_JOGO, 270, .36, 1.0),
                    new Part(ModWorldgen.FLORESTA_DE_HANAMI, 314, .36, 1.0), new Part(ModWorldgen.COLONIA_DO_JOGO_DO_ABATE, 0, .35, .94),
                    new Part(ModWorldgen.FLORESTA_NEGRA, 44, .35, .94)}};
    static final int LANDS = 0, NORTH = 1, PEAKS = 2, DESERT = 3, SOUTH_SEA = 4, KARIN = 5, PAOZU = 6, LEAF = 7, RAIN = 8, MYOBOKU = 9,
            MIST_SEA = 10, WIND = 11, DEATH = 12, VALLEY = 13, SHIBUYA = 14, TEMPLES = 15, KYOTO = 16, VILLAGE = 17, DAGON = 18, JOGO = 19,
            HANAMI = 20, COLONY = 21, BLACK = 22, COUNT = 23;
    static final List<ResourceKey<Biome>> BIOMES = Arrays.stream(COUNTRIES).flatMap(Arrays::stream).map(Part::biome).toList();
    private static final int[] FIRST = {0, 7, 14};

    private static boolean sea(int b) {
        return b == SOUTH_SEA || b == MIST_SEA || b == DAGON;
    }

    // No wandering river crosses these.
    private static boolean dry(int b) {
        return b == DESERT || b == WIND || b == SHIBUYA || b == COLONY || b == JOGO || b == VALLEY || b == NORTH || b == PEAKS || sea(b);
    }

    // ---- one world

    // By the world's own number (from its noise, SoulsLandFunction); a server has one, a player going from world to world a few.
    private static final Map<Integer, SoulsLand> WORLDS = new ConcurrentHashMap<>();

    static SoulsLand of(int world) {
        SoulsLand land = WORLDS.get(world);
        if (land == null) {
            if (WORLDS.size() > 3) {
                WORLDS.clear();
            }
            land = WORLDS.computeIfAbsent(world, SoulsLand::new);
        }
        return land;
    }

    final int world;
    private final double cos, sin, ox, oz;
    private final double startX, startZ;
    final double landX, landZ;
    // The points of a country: x, z, size for each of its biomes.
    private final Map<Long, double[]> points = new ConcurrentHashMap<>();

    private SoulsLand(int world) {
        this.world = world;
        int m = world * 1000;
        double a = h32(m, 5, 6) * 2 * Math.PI;
        cos = Math.cos(a);
        sin = Math.sin(a);
        ox = Math.floor(h32(m, 1, 7) * 60000);
        oz = Math.floor(h32(m, 2, 7) * 60000);
        landX = Math.floor(h32(world, 1, 9) * 40000);
        landZ = Math.floor(h32(world, 2, 9) * 40000);
        int i = (int) (h32(world, 1, 7) * 64) - 32, j = (int) (h32(world, 2, 7) * 64) - 32;
        while (country(i, j) != 0) {
            i++;
        }
        double[] middle = points(i, j);
        double way = Math.toRadians(30 + 60 * (int) (h32(world, 3, 7) * 6));
        double[] o = new double[2];
        bend(0, 0, o);
        startX = middle[0] + Math.cos(way) * 380 - o[0];
        startZ = middle[1] + Math.sin(way) * 380 - o[1];
    }

    private static int country(int i, int j) {
        return Math.floorMod(i - (j - (j & 1)) / 2 - j, 3);
    }

    private double[] points(int i, int j) {
        long key = (long) i << 32 | j & 0xffffffffL;
        double[] p = points.get(key);
        if (p == null) {
            if (points.size() > 4096) {
                points.clear();
            }
            points.put(key, p = makePoints(i, j));
        }
        return p;
    }

    private double[] makePoints(int i, int j) {
        Part[] parts = COUNTRIES[country(i, j)];
        int s = world * 7;
        double cx = (i + .5 * (j & 1)) * COUNTRY + (h32(i, j, s + 1) - .5) * 200, cz = j * COUNTRY * .866 + (h32(i, j, s + 2) - .5) * 200;
        double turn = (h32(i, j, s + 3) - .5) * 36;
        int flip = h32(i, j, s + 4) < .5 ? -1 : 1, side = (j & 1) != 0 ? -1 : 1;
        double[] out = new double[parts.length * 3];
        for (int k = 0; k < parts.length; k++) {
            double a = Math.toRadians(parts[k].angle + turn), d = parts[k].far;
            double q = h32(i * 16L + k, j, s + 5) - .5, w = h32(i * 16L + k, j, s + 6) - .5;
            out[k * 3] = cx + Math.cos(a) * d * COUNTRY * flip + q * 150;
            out[k * 3 + 1] = cz - Math.sin(a) * d * COUNTRY * side + w * 150;
            out[k * 3 + 2] = parts[k].size;
        }
        return out;
    }

    private void bend(int x, int z, double[] out) {
        int m = world * 1000;
        out[0] = x * cos - z * sin + ox + BEND * wave(x, z, 1250, 3, m + 11) + 190 * wave(x, z, 470, 4, m + 15) + 44 * wave(x, z, 130, 4, m + 13);
        out[1] = x * sin + z * cos + oz + BEND * wave(x, z, 1250, 3, m + 12) + 190 * wave(x, z, 470, 4, m + 16) + 44 * wave(x, z, 130, 4, m + 14);
    }

    // How far a column is from the nearest point of each biome (d), by its bent place; returns the nearest biome.
    private int near(int x, int z, double[] d) {
        double[] p = new double[2];
        bend(x, z, p);
        double a = p[0] + startX, b = p[1] + startZ;
        Arrays.fill(d, 1e9);
        int j0 = (int) Math.floor(b / (COUNTRY * .866) + .5);
        for (int j = j0 - 1; j <= j0 + 1; j++) {
            int i0 = (int) Math.floor(a / COUNTRY - .5 * (j & 1) + .5);
            for (int i = i0 - 1; i <= i0 + 1; i++) {
                int first = FIRST[country(i, j)];
                double[] c = points(i, j);
                for (int k = 0; k < c.length; k += 3) {
                    double dx = a - c[k], dz = b - c[k + 1], q = Math.sqrt(dx * dx + dz * dz) - (c[k + 2] - 1) * 1100;
                    if (q < d[first + k / 3]) {
                        d[first + k / 3] = q;
                    }
                }
            }
        }
        int best = 0;
        for (int k = 1; k < COUNT; k++) {
            if (d[k] < d[best]) {
                best = k;
            }
        }
        return best;
    }

    // The column at the very middle of the biome of that kind nearest to (x, z), on a chunk's corner, or null when the country there
    // has none: the bent map turned back by a few steps towards the point. The same for every column of one country.
    int[] middle(int x, int z, int biome) {
        double[] p = new double[2];
        bend(x, z, p);
        double a = p[0] + startX, b = p[1] + startZ, least = 1e18;
        long at = 0;
        int j0 = (int) Math.floor(b / (COUNTRY * .866) + .5);
        for (int j = j0 - 1; j <= j0 + 1; j++) {
            int i0 = (int) Math.floor(a / COUNTRY - .5 * (j & 1) + .5);
            for (int i = i0 - 1; i <= i0 + 1; i++) {
                int k = (biome - FIRST[country(i, j)]) * 3;
                if (k < 0 || k >= COUNTRIES[country(i, j)].length * 3) {
                    continue;
                }
                double[] c = points(i, j);
                double dx = a - c[k], dz = b - c[k + 1], d = dx * dx + dz * dz;
                if (d < least) {
                    least = d;
                    at = (long) i << 32 | j & 0xffffffffL;
                }
            }
        }
        if (least == 1e18) {
            return null;
        }
        int[] known = middles.get(at * 31 + biome);
        return known != null ? known : keepMiddle(at, biome);
    }

    private final Map<Long, int[]> middles = new ConcurrentHashMap<>();

    // The same for a place: one that stands aside is as near to the great one as the two grounds allow, on the side where the biome goes on
    // the furthest (or any side with room enough, by the world's number), and the second of a biome keeps away from the first.
    int[] middle(int x, int z, Lugar place) {
        int[] m = middle(x, z, place.biome);
        if (m == null || !place.side()) {
            return m;
        }
        long key = ((long) m[0] << 32 | m[1] & 0xffffffffL) * 31 + place.id;
        int[] known = asides.get(key);
        if (known == null) {
            asides.put(key, known = aside(m, place));
        }
        return known;
    }

    private final Map<Long, int[]> asides = new ConcurrentHashMap<>();
    // CITY: ShibuyaCity's own radius (not asked from it: its blocks are not read for this)
    private static final int TURNS = 32, ROOM = 40, CITY = 328;

    private int[] aside(int[] m, Lugar place) {
        Lugar great = Lugar.of(place.biome);
        // the city of Shibuya is no Lugar, and its skirt (CitySkirt.MAX) is shorter than a place's edge
        int gap = (great == null ? CITY + CitySkirt.MAX + 12 : great.radius + Lugar.EDGE) + place.radius;
        List<int[]> others = new ArrayList<>();
        for (Lugar p : Lugar.ALL) {
            if (p == place) {
                break;
            }
            if (p.side() && p.biome == place.biome) {
                int[] o = middle(m[0], m[1], p);
                others.add(new int[] {o[0], o[1], p.radius});
            }
        }
        double[] d = new double[COUNT];
        int[] best = null;
        double most = -1e18, start = h32(m[0], m[1], world * 7 + place.id);
        for (int t = 0; t < TURNS; t++) {
            double a = (start + t / (double) TURNS) * 2 * Math.PI, cos = Math.cos(a), sin = Math.sin(a);
            double far = gap / Math.max(Math.abs(cos), Math.abs(sin));
            int x = (int) Math.round((m[0] + cos * far) / 16) * 16, z = (int) Math.round((m[1] + sin * far) / 16) * 16;
            // (the corner of a chunk may have come nearer)
            x += Math.abs(cos) >= Math.abs(sin) && Math.abs(x - m[0]) < gap ? cos > 0 ? 16 : -16 : 0;
            z += Math.abs(sin) > Math.abs(cos) && Math.abs(z - m[1]) < gap ? sin > 0 ? 16 : -16 : 0;
            double room = 1e18;
            for (int k = 0; k < 16; k++) {
                // round the square, a little out of it
                int q = k / 4, r = place.radius + 20, s = -r + (k % 4) * r / 2;
                int px = x + (q == 0 ? s : q == 1 ? r : q == 2 ? -s : -r), pz = z + (q == 0 ? -r : q == 1 ? s : q == 2 ? r : -s);
                near(px, pz, d);
                double other = 1e18;
                for (int b = 0; b < COUNT; b++) {
                    other = b == place.biome ? other : Math.min(other, d[b]);
                }
                room = Math.min(room, (other - d[place.biome]) / 2);
            }
            for (int[] o : others) {
                int apart = Math.max(Math.abs(x - o[0]), Math.abs(z - o[1])) - place.radius - o[2];
                room = Math.min(room, (apart - Lugar.EDGE - ROOM) * 4);
            }
            if (room > most) {
                most = room;
                best = new int[] {x, z};
            }
            if (room > ROOM) {
                break;
            }
        }
        return best;
    }


    private int[] keepMiddle(long at, int biome) {
        int i = (int) (at >> 32), j = (int) at, k = (biome - FIRST[country(i, j)]) * 3;
        double[] c = points(i, j), p = new double[2];
        double tx = c[k] - startX, tz = c[k + 1] - startZ, x = (tx - ox) * cos + (tz - oz) * sin, z = (tz - oz) * cos - (tx - ox) * sin;
        for (int n = 0; n < 60; n++) {
            bend((int) Math.round(x), (int) Math.round(z), p);
            double ex = tx - p[0], ez = tz - p[1];
            x += .5 * (ex * cos + ez * sin);
            z += .5 * (ez * cos - ex * sin);
        }
        int[] out = {(int) Math.round(x / 16) * 16, (int) Math.round(z / 16) * 16};
        middles.put(at * 31 + biome, out);
        return out;
    }

    // Which way the column lies from the nearest point of a biome (the tongues of fire of the Terras do Jogo run down from there).
    double angle(int x, int z, int biome) {
        double[] p = new double[2];
        bend(x, z, p);
        double a = p[0] + startX, b = p[1] + startZ, least = 1e18, out = 0;
        int j0 = (int) Math.floor(b / (COUNTRY * .866) + .5);
        for (int j = j0 - 1; j <= j0 + 1; j++) {
            int i0 = (int) Math.floor(a / COUNTRY - .5 * (j & 1) + .5);
            for (int i = i0 - 1; i <= i0 + 1; i++) {
                int k = (biome - FIRST[country(i, j)]) * 3;
                if (k < 0 || k >= COUNTRIES[country(i, j)].length * 3) {
                    continue;
                }
                double[] c = points(i, j);
                double dx = a - c[k], dz = b - c[k + 1], d = dx * dx + dz * dz;
                if (d < least) {
                    least = d;
                    out = Math.atan2(dz, dx);
                }
            }
        }
        return out;
    }

    // The biome of a column alone (a map, a search): no height worked out.
    int biome(int x, int z) {
        Tile t = tiles.get(slot(x >> 4, z >> 4));
        if (t != null && t.cx == x >> 4 && t.cz == z >> 4) {
            return t.biome[(x & 15) << 4 | z & 15];
        }
        Near p = place(x >> 4, z >> 4), l = loose(x >> 4, z >> 4);
        return p != null && p.place.out(x - p.x, z - p.z) == 0 ? p.place.biome : l != null && l.place.out(x - l.x, z - l.z) == 0 ? l.place.biome
                : near(x, z, new double[COUNT]);
    }

    // ---- the relief of each biome: blocks over the sea's surface. d: distance from the biome's middle; f: 0 at the border, 1 inside.

    private static double relief(int b, double x, double z, double d, double angle, double f) {
        switch (b) {
            case LANDS: {
                double n2 = wave(x, z, 46, 3, 502), h = 7 + wave(x, z, 190, 2, 501) * 8 + n2 * 1.3, w = Math.abs(wave(x + n2 * 12, z, 210, 2, 504));
                h = Math.min(h, 1 + (h - 1) * smooth(.012, .075, w) - 4.5 * (1 - smooth(.008, .024, w)));
                // rocks in broad steps with near upright faces
                double m = wave(x, z, 105, 2, 505) + .05 * n2 + .045 * wave(x, z, 9, 2, 503), q = 0;
                if (m > .30) {
                    q = (9 * smooth(.30, .31, m) + 12 * smooth(.37, .38, m) + 10 * smooth(.47, .48, m)) * smooth(.03, .10, w);
                }
                return h + 3 + 5 * wave(x, z, 520, 2, 21) + q * f;
            }
            case NORTH:
                return Reliefs.north(x, z, f);
            case PEAKS:
                return Reliefs.peaks(x, z, f, null);
            case DESERT: {
                double n2 = wave(x, z, 42, 3, 702), m = wave(x, z, 150, 3, 705) + .05 * n2;
                double q = 14 * smooth(.16, .18, m) + 18 * smooth(.24, .26, m) + 16 * smooth(.34, .36, m) + 14 * smooth(.45, .47, m);
                double v = Math.abs(wave(x + n2 * 20, z, 330, 3, 26));
                return 9 + 5 * wave(x, z, 170, 2, 701) + q * f * smooth(.03, .10, v) - 4 * (1 - smooth(.015, .05, v)) * f;
            }
            case KARIN:
                return 7 + 9 * wave(x, z, 230, 3, 24) + 2 * wave(x, z, 40, 2, 25);
            case PAOZU: {
                double[] v = needles(x + 5000, z + 5000);
                double h = v[0] + 26 * smooth(-.1, .6, wave(x, z, 420, 3, 22));
                return Math.max(h, h * .6 + v[1] * f * (1 + .35 * smooth(-.2, .5, wave(x, z, 380, 2, 23))));
            }
            case LEAF:
                return Reliefs.leaf(x, z, f);
            case RAIN:
                return Reliefs.rain(x, z, f);
            case MYOBOKU:
                return Reliefs.toads(x, z, f);
            case WIND:
                return Reliefs.wind(x, z, f);
            case DEATH:
                return Reliefs.death(x, z, f);
            case VALLEY:
                return Reliefs.valley(x, z, f);
            case SHIBUYA:
                return 5 + .8 * wave(x, z, 200, 2, 61);
            case TEMPLES:
                return Reliefs.temples(x, z, f);
            case KYOTO:
                return Reliefs.kyoto(x, z, f);
            case VILLAGE:
                return Reliefs.village(x, z, f);
            case JOGO:
                return Reliefs.fire(x, z, d, angle, f);
            case HANAMI:
                return Reliefs.hanami(x, z, f);
            case COLONY:
                return 7 + 3 * wave(x, z, 260, 2, 59) + 1.2 * wave(x, z, 40, 2, 60);
            case BLACK:
                return Reliefs.black(x, z, f);
            case SOUTH_SEA:
                return Reliefs.south(x, z, f);
            case MIST_SEA:
                return Reliefs.mist(x, z, f);
            default:
                return Reliefs.dagon(x, z, f);
        }
    }

    // The Montanhas Paozu (tools/mundo/paozu.py, chao): the valley with its river and, one to a cell of 58, the rock needles.
    private static final double NEEDLES = 58;

    private static double[] needles(double x, double z) {
        double n1 = wave(x, z, 110, 3, 401), n2 = wave(x, z, 34, 3, 402), n3 = wave(x, z, 8, 2, 403), h = 6 + n1 * 5 + n2 * 3;
        double w = Math.abs(wave(x + n2 * 10, z, 170, 2, 404));
        h = Math.min(h, 2 + (h - 2) * smooth(.05, .11, w) - 5 * (1 - smooth(.03, .085, w)));
        double needle = 0;
        long i0 = (long) Math.floor(x / NEEDLES), k0 = (long) Math.floor(z / NEEDLES);
        for (long i = i0 - 1; i <= i0 + 1; i++) {
            for (long k = k0 - 1; k <= k0 + 1; k++) {
                double c = h32(i, k, 13), nx = (i + .5) * NEEDLES + (h32(i, k, 11) - .5) * 34, nz = (k + .5) * NEEDLES + (h32(i, k, 12) - .5) * 34;
                if (c <= .16 || Math.hypot(nx, nz) < 86) {
                    continue;
                }
                double s = 10 + 10 * h32(i, k, 14), tall = 26 + 62 * c * c + s;
                double d = Math.hypot((x - nx) * (.85 + .3 * h32(i, k, 15)), z - nz) + n3 * 1.6 + n2 * 2.4;
                if (d < s) {
                    double q = d / s, q2 = q * q;
                    needle = Math.max(needle, tall * Math.pow(Math.min(1, Math.max(0, 1 - q2 * q2 * q)), .42));
                } else {
                    double q = Math.min(1, Math.max(0, 1 - (d - s) / 11));
                    needle = Math.max(needle, q * q * 9);
                }
            }
        }
        return new double[] {h, needle};
    }

    // The rivers run between the cells of a wide net, so they join and never close in small rings: how far (in blocks) the nearest is.
    static double river(double x, double z, double size) {
        double a = (x + 230 * wave(x, z, 640, 3, 82) + 34 * wave(x, z, 120, 2, 84)) / size;
        double b = (z + 230 * wave(x, z, 640, 3, 83) + 34 * wave(x, z, 120, 2, 85)) / size, d1 = 9, d2 = 9;
        long i = (long) Math.floor(a), k = (long) Math.floor(b);
        for (long p = i - 2; p <= i + 2; p++) {
            for (long q = k - 2; q <= k + 2; q++) {
                double dx = p + .1 + .8 * h32(p, q, 86) - a, dz = q + .1 + .8 * h32(p, q, 87) - b, d = Math.sqrt(dx * dx + dz * dz);
                d2 = Math.min(d2, Math.max(d, d1));
                d1 = Math.min(d1, d);
            }
        }
        return (d2 - d1) * size / 2;
    }

    // ---- a column

    // Everything about one column. w: how much of each biome is in it.
    static final class Column {
        final double[] d = new double[COUNT], w = new double[COUNT];
        int biome;
        double height;
    }

    // The column's biome and natural height (no place levelled yet), as geracao.mundo_.
    void natural(int x, int z, Column c) {
        c.biome = near(x, z, c.d);
        double p = c.d[c.biome], sum = 0, seas = 0, dry = 0;
        for (int b = 0; b < COUNT; b++) {
            double q = Math.min(1, Math.max(0, 1 - (c.d[b] - p) / MIX));
            c.w[b] = q * q;
            sum += c.w[b];
        }
        for (int b = 0; b < COUNT; b++) {
            c.w[b] /= sum;
            seas += sea(b) ? c.w[b] : 0;
            dry += dry(b) ? c.w[b] : 0;
        }
        double cx = x + landX, cz = z + landZ, h = 0;
        for (int b = 0; b < COUNT; b++) {
            if (c.w[b] > 0) {
                // between two seas there is no shore
                h += c.w[b] * relief(b, cx, cz, c.d[b], b == JOGO ? angle(x, z, b) : 0, smooth(.5, 1, sea(b) ? seas : c.w[b]));
            }
        }
        double f = smooth(.6, .15, dry);
        if (f > 0) {
            double r = river(cx, cz, 1900) / 1500, vale = smooth(.012, .10, r);
            boolean land = h > 0;
            if (land) {
                h = h * (1 - f * (1 - vale)) + f * (1 - vale) * 1.5;
            }
            if (h > -2) {
                h -= 6 * f * (1 - smooth(.005, .015, r));
            }
        }
        c.height = h;
    }

    // ---- the places made from zero (Lugar), one in the middle of each biome that has one

    // A place and where its middle is. other: one more whose edge reaches the same chunk (one that stands aside and the great one), or null.
    record Near(Lugar place, int x, int z, Near other) {
    }

    private static final Near NOWHERE = new Near(null, 0, 0, null);
    private final Map<Long, Near> nears = new ConcurrentHashMap<>();

    // The place whose ground reaches a chunk, the nearest if two do, or null.
    Near place(int cx, int cz) {
        long key = (long) cx << 32 | cz & 0xffffffffL;
        Near n = nears.get(key);
        if (n == null) {
            if (nears.size() > 65536) {
                nears.clear();
            }
            nears.put(key, n = findPlace(cx, cz));
        }
        return n == NOWHERE ? null : n;
    }

    private Near findPlace(int cx, int cz) {
        int x = (cx << 4) + 8, z = (cz << 4) + 8;
        double[] d = new double[COUNT];
        near(x, z, d);
        Near best = NOWHERE, next = null;
        double least = Lugar.EDGE + 12, after = least;
        for (Lugar p : Lugar.ALL) {
            // (the map is bent: a generous first look)
            if (d[p.biome] > (p.side() ? 1300 : 900)) {
                continue;
            }
            int[] m = middle(x, z, p);
            double far = m == null ? 1e9 : p.out(x - m[0], z - m[1]);
            if (far < least) {
                if (best != NOWHERE) {
                    after = least;
                    next = best;
                }
                least = far;
                best = new Near(p, m[0], m[1], null);
            } else if (far < after) {
                after = far;
                next = new Near(p, m[0], m[1], null);
            }
        }
        return next == null ? best : new Near(best.place, best.x, best.z, next);
    }

    // Whether a column is within a place, or within more blocks of it: nothing of the biome's own grows there.
    boolean placed(int x, int z, int more) {
        Near n = place(x >> 4, z >> 4), l = loose(x >> 4, z >> 4);
        return n != null && n.place.out(x - n.x, z - n.z) <= more || l != null && l.place.out(x - l.x, z - l.z) <= more;
    }

    // ---- the smaller places (Lugar.LOOSE), one of each to a biome of theirs, beside the biome's own place

    private final Map<Long, Near> looses = new ConcurrentHashMap<>();
    private final Map<Long, int[]> looseAt = new ConcurrentHashMap<>();
    private static final int[] NONE = {};

    // The one whose ground reaches a chunk, or null.
    Near loose(int cx, int cz) {
        long key = (long) cx << 32 | cz & 0xffffffffL;
        Near n = looses.get(key);
        if (n == null) {
            if (looses.size() > 65536) {
                looses.clear();
            }
            looses.put(key, n = findLoose(cx, cz));
        }
        return n == NOWHERE ? null : n;
    }

    private Near findLoose(int cx, int cz) {
        int x = (cx << 4) + 8, z = (cz << 4) + 8;
        double[] d = new double[COUNT];
        near(x, z, d);
        for (Lugar p : Lugar.LOOSE) {
            int[] m = d[p.biome] > 1000 ? null : loose(p, x, z);
            if (m != null && p.out(x - m[0], z - m[1]) < p.edge + 12) {
                return new Near(p, m[0], m[1], null);
            }
        }
        return NOWHERE;
    }

    // Where it stands in the country of its biome nearest to (x, z), on a chunk's corner, or null when it found no room there.
    int[] loose(Lugar p, int x, int z) {
        int[] m = middle(x, z, p.biome);
        if (m == null) {
            return null;
        }
        long key = ((long) m[0] << 32 | m[1] & 0xffffffffL) * 31 + Lugar.LOOSE.indexOf(p);
        int[] at = looseAt.get(key);
        if (at == null) {
            looseAt.put(key, at = findRoom(p, m));
        }
        return at == NONE ? null : at;
    }

    // Of the spots round the biome's middle, clear of its own place and of the smaller ones before this, the one most within the biome
    // whose land is nearest to the height of its rim.
    private int[] findRoom(Lugar p, int[] m) {
        List<int[]> taken = new java.util.ArrayList<>();
        for (Lugar o : Lugar.LOOSE.subList(0, Lugar.LOOSE.indexOf(p))) {
            int[] at = o.biome == p.biome ? loose(o, m[0], m[1]) : null;
            if (at != null) {
                taken.add(new int[] {at[0], at[1], o.radius});
            }
        }
        double rim = p.rim(), least = 1e9;
        int[] best = NONE;
        Column c = new Column();
        for (int t = 0; t < 1 + 16 * 10; t++) {
            double r = t == 0 ? 0 : 60 + 45 * ((t - 1) / 16), a = (t + h32(m[0], m[1], 31)) * Math.PI / 8;
            int x = m[0] + (int) Math.round(Math.cos(a) * r / 16) * 16, z = m[1] + (int) Math.round(Math.sin(a) * r / 16) * 16;
            boolean free = true;
            for (int[] o : taken) {
                free &= Math.max(Math.abs(x - o[0]), Math.abs(z - o[1])) > o[2] + p.radius + 40;
            }
            for (int k = 0; k < 9 && free; k++) {
                int px = x + (k % 3 - 1) * p.radius, pz = z + (k / 3 - 1) * p.radius;
                Near n = place(px >> 4, pz >> 4);
                free = n == null || n.place.out(px - n.x, pz - n.z) > 40;
            }
            if (!free) {
                continue;
            }
            double bad = 8 * h32(x, z, 32), off = 0;
            for (int k = 0; k < 9 && bad < least; k++) {
                int px = x + (k % 3 - 1) * p.radius, pz = z + (k / 3 - 1) * p.radius;
                natural(px, pz, c);
                off += 1 - c.w[p.biome];
                bad += (k == 4 ? 60 : 14) * (1 - c.w[p.biome]) + (k == 4 ? 0 : Math.abs(c.height - rim) * .5);
            }
            if (bad < least && off < 4.5) {
                least = bad;
                best = new int[] {x, z};
            }
        }
        return best;
    }

    // The height where a place's ground melts into the land's.
    private static double melted(Near n, int x, int z, double h) {
        if (n.other != null) {
            // always in the same order, whichever is nearer: no step where they change places
            boolean first = n.place.id < n.other.place.id;
            Near one = new Near(n.place, n.x, n.z, null);
            return melted(first ? n.other : one, x, z, melted(first ? one : n.other, x, z, h));
        }
        double out = n.place.out(x - n.x, z - n.z);
        if (out >= n.place.edge) {
            return h;
        }
        double own = n.place.height(x - n.x, z - n.z);
        return out == 0 ? own : own + (h - own) * smooth(0, n.place.edge, out);
    }

    // ---- the places of WorldSites

    // A cell's place: where, its kind (WorldSites) and the level of its ground, or null when nothing fits.
    record Spot(String kind, int x, int z, double level, double radius) {
    }

    static final int CELL = 448;
    private static final int MARGIN = 80, TRIES = 14;
    private static final double SLOPE = 26;
    private static final Spot NOTHING = new Spot(null, 0, 0, 0, 0);
    private final Map<Long, Spot> spots = new ConcurrentHashMap<>();

    Spot spot(int cx, int cz) {
        long key = (long) cx << 32 | cz & 0xffffffffL;
        Spot s = spots.get(key);
        if (s == null) {
            if (spots.size() > 65536) {
                spots.clear();
            }
            spots.put(key, s = findSpot(cx, cz));
        }
        return s == NOTHING ? null : s;
    }

    // Of a few tries in the cell, the flattest whole piece of one biome.
    private Spot findSpot(int cx, int cz) {
        Spot best = NOTHING;
        double least = 34;
        Column c = new Column();
        double[] at = new double[13];
        int s = world * 7;
        for (int t = 0; t < TRIES; t++) {
            int x = cx * CELL + MARGIN + (int) (h32(cx * 32L + t, cz, s + 21) * (CELL - 2 * MARGIN));
            int z = cz * CELL + MARGIN + (int) (h32(cx * 32L + t, cz, s + 22) * (CELL - 2 * MARGIN));
            int b = biome(x, z);
            // neighbours take turns in the list, so a biome has a bit of everything
            String kind = WorldSites.kindOf(BIOMES.get(b), Math.floorMod(cx + 2 * cz + (int) (h32(b, 3, s) * 12), 12));
            if (kind == null || WorldSites.onlyInside(kind) || placed(x, z, 70)) {
                continue;
            }
            double r = WorldSites.groundOf(kind), low = 1e9, high = -1e9;
            boolean whole = true;
            for (int k = 0; k < 13 && whole; k++) {
                double q = k == 0 ? 0 : k < 5 ? r * .5 : r + 8, a = k * Math.PI / (k < 5 ? 2 : 4);
                natural(x + (int) (Math.cos(a) * q), z + (int) (Math.sin(a) * q), c);
                whole = c.w[b] > .97;
                at[k] = c.height;
                low = Math.min(low, c.height);
                high = Math.max(high, c.height);
            }
            if (!whole) {
                continue;
            }
            boolean sea = b == SOUTH_SEA;
            double worst = sea ? high + 30 : high - low + (low < 1 ? 12 : 0);
            if (worst < least) {
                least = worst;
                double[] sorted = at.clone();
                Arrays.sort(sorted);
                best = new Spot(kind, x, z, sea ? Double.NaN : Math.max(3, Math.floor(sorted[6]) + .5), r);
            }
        }
        return best;
    }

    // Whether a column is on a place's level ground, or so near that a yard's square corner would cut a tree down there.
    boolean built(int x, int z) {
        if (placed(x, z, 9)) {
            return true;
        }
        for (int i = Math.floorDiv(x - 60, CELL); i <= Math.floorDiv(x + 60, CELL); i++) {
            for (int k = Math.floorDiv(z - 60, CELL); k <= Math.floorDiv(z + 60, CELL); k++) {
                Spot s = spot(i, k);
                if (s != null && Math.hypot(x - s.x, z - s.z) < s.radius + 8) {
                    return true;
                }
            }
        }
        return false;
    }

    // The height once the places near have their level ground.
    private double levelled(int x, int z, double h, Spot[] near) {
        for (Spot s : near) {
            if (s != null) {
                double d = Math.hypot(x - s.x, z - s.z) + wave(x, z, 42, 3, 702) * 5, k = smooth(s.radius, s.radius + SLOPE, d);
                h = s.level + (h - s.level) * k;
            }
        }
        return h;
    }

    // ---- a chunk

    // The columns of a chunk by x then z. top: the ground's highest block; skin: whose ground it wears, which near a border goes in
    // tongues and spots into the neighbour; whole: how much of the column is the biome most of it is.
    static final class Tile {
        final int cx, cz;
        final double[] height = new double[256];
        final short[] top = new short[256];
        final byte[] biome = new byte[256], skin = new byte[256];
        final float[] whole = new float[256];
        // 1 where the ground is shut over the caves, 0 where their mouths open to the sky (none by the world's start)
        final float[] shut = new float[256];
        int low = Integer.MAX_VALUE;
        // Terras do Jogo: how far each column is from the volcano's middle, and which way it lies from there (null out of that biome)
        float[] far, turn;

        Tile(int cx, int cz) {
            this.cx = cx;
            this.cz = cz;
        }
    }

    private static final int KEPT = 1 << 12;
    private final AtomicReferenceArray<Tile> tiles = new AtomicReferenceArray<>(KEPT);

    private static int slot(int cx, int cz) {
        return (int) ((cx * 0x9E3779B97F4A7C15L + cz * 0xC2B2AE3D27D4EB4FL) >>> 52);
    }

    Tile tile(int cx, int cz) {
        int slot = slot(cx, cz);
        Tile t = tiles.get(slot);
        if (t == null || t.cx != cx || t.cz != cz) {
            tiles.set(slot, t = make(cx, cz));
        }
        return t;
    }

    private Tile make(int cx, int cz) {
        Tile t = new Tile(cx, cz);
        int x0 = cx << 4, z0 = cz << 4;
        Spot[] near = new Spot[9];
        int n = spotsNear(x0, z0, near);
        Column c = new Column();
        Near[] places = {place(cx, cz), loose(cx, cz)};
        for (int i = 0; i < 256; i++) {
            int x = x0 + (i >> 4), z = z0 + (i & 15);
            natural(x, z, c);
            double h = n == 0 ? c.height : levelled(x, z, c.height, near);
            boolean within = false;
            for (Near place : places) {
                if (place == null) {
                    continue;
                }
                h = melted(place, x, z, h);
                if (place.place.out(x - place.x, z - place.z) > 0) {
                    continue;
                }
                within = true;
                if (c.biome != place.place.biome) {
                    c.biome = place.place.biome;
                    Arrays.fill(c.w, 0);
                    c.w[c.biome] = 1;
                }
            }
            t.height[i] = h;
            t.top[i] = (short) (SEA + (int) Math.floor(h));
            t.low = Math.min(t.low, t.top[i]);
            t.biome[i] = (byte) c.biome;
            t.shut[i] = within ? 1 : (float) Math.max(smooth(.54, .46, wave(x, z, 130, 2, 911)), smooth(420, 340, Math.hypot(x, z)));
            t.whole[i] = (float) c.w[c.biome];
            if (c.biome == JOGO) {
                if (t.far == null) {
                    t.far = new float[256];
                    t.turn = new float[256];
                }
                t.far[i] = (float) c.d[JOGO];
                t.turn[i] = (float) angle(x, z, JOGO);
            }
            t.skin[i] = (byte) (c.w[c.biome] > .999 ? c.biome : skin(x, z, c));
        }
        return t;
    }

    // The places whose ground reaches a chunk.
    private int spotsNear(int x0, int z0, Spot[] near) {
        int n = 0;
        for (int i = Math.floorDiv(x0 - 90, CELL); i <= Math.floorDiv(x0 + 105, CELL); i++) {
            for (int k = Math.floorDiv(z0 - 90, CELL); k <= Math.floorDiv(z0 + 105, CELL); k++) {
                Spot s = spot(i, k);
                if (s != null && !Double.isNaN(s.level) && Math.hypot(s.x - x0 - 8, s.z - z0 - 8) < s.radius + SLOPE + 18) {
                    near[n++] = s;
                }
            }
        }
        return n;
    }

    // The same as top, for columns far apart: only the column is worked out, not its chunk.
    int ground(int x, int z) {
        Tile t = tiles.get(slot(x >> 4, z >> 4));
        if (t != null && t.cx == x >> 4 && t.cz == z >> 4) {
            return t.top[(x & 15) << 4 | z & 15];
        }
        Column c = new Column();
        natural(x, z, c);
        Spot[] near = new Spot[9];
        double h = spotsNear(x & ~15, z & ~15, near) == 0 ? c.height : levelled(x, z, c.height, near);
        for (Near place : new Near[] {place(x >> 4, z >> 4), loose(x >> 4, z >> 4)}) {
            h = place == null ? h : melted(place, x, z, h);
        }
        return SEA + (int) Math.floor(h);
    }

    private static int skin(int x, int z, Column c) {
        double n2 = wave(x, z, 22, 3, 902), n3 = wave(x, z, 8, 2, 903), best = -9;
        int k = c.biome;
        for (int b = 0; b < COUNT; b++) {
            if (c.w[b] > 0) {
                double v = c.w[b] + .34 * (b == LANDS ? wave(x, z, 60, 3, 901) : wave(x, z, 48 + b % 4 * 3, 3, 908 + b))
                        + .16 * (b % 3 == 0 ? n3 : b % 3 == 1 ? -n3 : n2);
                if (v > best) {
                    best = v;
                    k = b;
                }
            }
        }
        return k;
    }

    // The lowest top block of the chunks that touch a chunk's corner, or of the column's own chunk.
    int low(int x, int z) {
        int cx = x >> 4, cz = z >> 4, low = tile(cx, cz).low;
        if ((x & 15) == 0) {
            low = Math.min(low, tile(cx - 1, cz).low);
        }
        if ((z & 15) == 0) {
            low = Math.min(low, tile(cx, cz - 1).low);
            if ((x & 15) == 0) {
                low = Math.min(low, tile(cx - 1, cz - 1).low);
            }
        }
        return low;
    }

    // The ground's highest block in a column (nothing dug by caves).
    int top(int x, int z) {
        return tile(x >> 4, z >> 4).top[(x & 15) << 4 | z & 15];
    }
}
