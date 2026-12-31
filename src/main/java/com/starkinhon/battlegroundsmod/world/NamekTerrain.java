// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.line;
import static com.starkinhon.battlegroundsmod.world.LandNoise.smooth;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import java.util.Arrays;

// The land of Namek (Stark 2026-12-31, the preview "Mundo Souls novo"): open blue plains cut by green rivers, pink cliffs with folds
// standing in terraces, drums of rock with flat heads, round trees on tall stems, and Guru's needle with the ledge winding up it.
// It is tools/mundo/planeta.py in Java, block for block (tools/mundo/confere_namek.py compares the two), with no game classes, one
// chunk at a time and nothing outside it. Heights here are the page's: y 0 is the first block above the water (NamekGenerator.SHIFT).
final class NamekTerrain {
    static final byte AIR = 0, GRASS = 1, SAND = 2, ROCK = 3, LAYER = 4, PALE = 5, LEAF = 6, LOG = 7, WATER = 8, TUFT = 9;
    // the slice of the world this class draws: under it only stone
    static final int LOW = -24, HIGH = 168, TALL = HIGH - LOW;

    // The places that stand on level ground: middle, radius and height of the ground (NamekWorld builds on them).
    record Flat(int x, int z, int radius, int level) {
    }

    static final Flat SHIP = new Flat(-80, -60, 44, 44), VILLAGE = new Flat(85, -50, 47, 9), CAPSULE = new Flat(65, 85, 20, 6),
            ARRIVAL = new Flat(0, 0, 16, 44), GURU = new Flat(-105, 90, 30, 7);
    private static final Flat[] FLATS = {SHIP, VILLAGE, CAPSULE, ARRIVAL, GURU};
    static final int NEEDLE = 50;

    private static final double[] PROFILE = {0, .12, .45, .8, .93, 1};
    private static final int DRUMS = 56, TREES = 9;

    // One column: height of the ground and the noises its blocks come from.
    private static final class Column {
        int h;
        double n2, n3, fold, near;
    }

    private NamekTerrain() {
    }

    private static Column column(int x, int z) {
        Column c = new Column();
        double n1 = wave(x, z, 150, 3, 301), n2 = wave(x, z, 42, 3, 302), n3 = wave(x, z, 9, 2, 303), h = 6 + n1 * 5 + n2 * 3.5;
        double fold = wave(x, z, 5, 1, 305), t = wave(x + n2 * 9, z - n2 * 9, 190, 3, 304) + n3 * .016 + fold * .013;
        // the terraces: the ground swells a little at the foot of each, then stands straight up
        h += terrace(t, .13, 13) + terrace(t, .25, 12) + terrace(t, .36, 13);
        double w = Math.abs(wave(x + n2 * 14, z + n2 * 14, 190, 2, 306)), river = 1 - smooth(.035, .075, w + fold * .004);
        if (river > 0) {
            h = Math.min(h, 1.5 + (h - 1.5) * smooth(.055, .075, w + fold * .006) - 6.5 * smooth(0, .7, river));
        }
        double near = 99;
        for (Flat f : FLATS) {
            double d = Math.hypot(x - f.x, z - f.z) + n2 * 4 + fold * .8;
            h = f.level + (h - f.level) * smooth(f.radius, f.radius + 9, d);
            near = Math.min(near, d - f.radius);
        }
        c.h = (int) Math.floor(h);
        c.n2 = n2;
        c.n3 = n3;
        c.fold = fold;
        c.near = near;
        return c;
    }

    private static double terrace(double t, double at, double tall) {
        if (t > at) {
            return tall;
        }
        double k = smooth(at - .035, at, t);
        return k * k * 3.2;
    }

    // The ground's top block at x, z (no drums of rock nor trees).
    static int ground(int x, int z) {
        return column(x, z).h;
    }

    // The columns of a chunk and a rim of 2 round it, which the edges of the cliffs look at; any other one when asked.
    private static final class Land {
        final int x0, z0;
        final Column[] near = new Column[400];

        Land(int x0, int z0) {
            this.x0 = x0 - 2;
            this.z0 = z0 - 2;
            for (int i = 0; i < 20; i++) {
                for (int k = 0; k < 20; k++) {
                    near[i * 20 + k] = column(this.x0 + i, this.z0 + k);
                }
            }
        }

        Column at(int x, int z) {
            int i = x - x0, k = z - z0;
            return i >= 0 && k >= 0 && i < 20 && k < 20 ? near[i * 20 + k] : column(x, z);
        }

        boolean edge(int x, int z, int h) {
            return h - at(x + 1, z).h > 3 || h - at(x - 1, z).h > 3 || h - at(x, z + 1).h > 3 || h - at(x, z - 1).h > 3;
        }

        boolean foot(int x, int z, int h) {
            for (int s = 1; s <= 2; s++) {
                if (at(x + s, z).h - h > 4 || at(x - s, z).h - h > 4 || at(x, z + s).h - h > 4 || at(x, z - s).h - h > 4) {
                    return true;
                }
            }
            return false;
        }

        byte top(int x, int z, Column c) {
            if (edge(x, z, c.h) && c.fold > .2) {
                return LAYER;
            }
            if (c.h < 1) {
                return c.h < -2 ? ROCK : SAND;
            }
            if (c.n3 > -.2 && foot(x, z, c.h)) {
                return SAND;
            }
            if (c.n2 > .40 && c.n3 > -.3) {
                return c.n3 > .45 ? ROCK : SAND;
            }
            return GRASS;
        }
    }

    static byte bed(double fold) {
        return fold < -.7 ? SAND : fold > .55 ? PALE : fold > .12 ? LAYER : ROCK;
    }

    // A chunk's blocks while it is drawn: out[(lx * 16 + lz) * TALL + y - LOW].
    private static final class Pen {
        final int x0, z0;
        final byte[] out;

        Pen(int x0, int z0, byte[] out) {
            this.x0 = x0;
            this.z0 = z0;
            this.out = out;
        }

        int at(int x, int z) {
            return ((x - x0) * 16 + z - z0) * TALL - LOW;
        }

        void ball(double cx, double cy, double cz, double q, double squash) {
            int xa = Math.max(x0, (int) Math.floor(cx - q - 1)), xb = Math.min(x0 + 15, (int) Math.ceil(cx + q + 1));
            int za = Math.max(z0, (int) Math.floor(cz - q - 1)), zb = Math.min(z0 + 15, (int) Math.ceil(cz + q + 1));
            for (int x = xa; x <= xb; x++) {
                for (int z = za; z <= zb; z++) {
                    double dx = x + .5 - cx, dz = z + .5 - cz, r = q * q - dx * dx - dz * dz;
                    if (r <= 0) {
                        continue;
                    }
                    int i = at(x, z);
                    for (int y = (int) Math.floor(cy - q - 1); y <= (int) Math.ceil(cy + q + 1); y++) {
                        double dy = (y + .5 - cy) * squash;
                        if (dy * dy < r && out[i + y] == AIR) {
                            out[i + y] = LEAF;
                        }
                    }
                }
            }
        }

        // An ajisa: the stem and its round crown (y0 = the ground's top block).
        void tree(int x, int z, int height, double q, int y0) {
            if (x >= x0 && z >= z0 && x < x0 + 16 && z < z0 + 16) {
                int i = at(x, z);
                for (int y = y0 + 1; y <= y0 + height; y++) {
                    out[i + y] = LOG;
                }
            }
            ball(x + .5, y0 + height + q * .6, z + .5, q, 1.08);
        }

        void drum(Drum d) {
            double q = d.s * 1.8 + 1;
            int xa = Math.max(x0, (int) Math.floor(d.x - q)), xb = Math.min(x0 + 15, (int) Math.ceil(d.x + q));
            int za = Math.max(z0, (int) Math.floor(d.z - q)), zb = Math.min(z0 + 15, (int) Math.ceil(d.z + q));
            for (int x = xa; x <= xb; x++) {
                for (int z = za; z <= zb; z++) {
                    double dx = x + .5 - d.x, dz = (z + .5 - d.z) * d.el, r = Math.hypot(dx, dz), t = Math.atan2(dz, dx);
                    double k = Math.sin(t * d.folds + d.p2), wide = d.s * (1 + .1 * Math.sin(t * 2 + d.p0) + .06 * Math.sin(t * 5 + d.p1));
                    byte wall = k > .8 ? PALE : k > .15 ? LAYER : ROCK;
                    int i = at(x, z), top = d.y0 + d.tall - 1;
                    for (int y = d.y0 - 7; y <= top; y++) {
                        double u = Math.min(1, Math.max(0, (y + .5 - d.y0) / d.tall));
                        if (r < wide * line(u, PROFILE, d.profile) - (k > .3 && u < .97 ? .9 : 0)) {
                            out[i + y] = y == top ? GRASS : wall;
                        }
                    }
                }
            }
        }
    }

    // A drum of rock with folds: wide foot, thin waist, a flat head that hangs over.
    private static final class Drum {
        final int x, z, y0, tall, folds;
        final double s, el, p0, p1, p2;
        final double[] profile;

        Drum(int x, int z, int y0, double s, int tall, int seed, double mouth, double waist) {
            this.x = x;
            this.z = z;
            this.y0 = y0;
            this.s = s;
            this.tall = tall;
            p0 = h32(0, seed, 7) * 6;
            p1 = h32(1, seed, 7) * 6;
            p2 = h32(2, seed, 7) * 6;
            el = .88 + .26 * h32(seed, 1, 7);
            folds = Math.max(8, (int) Math.rint(s * 2.4));
            profile = new double[] {1.45, 1.05, waist, waist * 1.12, mouth, mouth * .97};
        }

        boolean holds(int x, int y, int z) {
            double dx = x + .5 - this.x, dz = (z + .5 - this.z) * el, r = Math.hypot(dx, dz);
            if (r > s * 1.8 + 1 || y < y0 - 7 || y > y0 + tall - 1) {
                return false;
            }
            double t = Math.atan2(dz, dx), u = Math.min(1, Math.max(0, (y + .5 - y0) / tall));
            double wide = s * (1 + .1 * Math.sin(t * 2 + p0) + .06 * Math.sin(t * 5 + p1));
            return r < wide * line(u, PROFILE, profile) - (Math.sin(t * folds + p2) > .3 && u < .97 ? .9 : 0);
        }
    }

    // The drum of a cell of 56 blocks, or null.
    private static Drum drumOf(int i, int k, Land land) {
        double a = h32(i, k, 41), b = h32(i, k, 42), c = h32(i, k, 43);
        if (c < .22) {
            return null;
        }
        int x = (int) Math.rint(i * DRUMS + (a - .5) * 34), z = (int) Math.rint(k * DRUMS + (b - .5) * 34);
        double s = 5 + 8 * a * c + 2 * b;
        for (Flat f : FLATS) {
            if (Math.hypot(x - f.x, z - f.z) - f.radius < s * 1.6 + 5) {
                return null;
            }
        }
        return new Drum(x, z, land.at(x, z).h, s, (int) Math.rint(18 + 30 * c + s), i * 31 + k, 1.12, .74);
    }

    // Guru's needle, four smaller rocks at its foot and the ledge that winds up to the house.
    private static void needle(Pen pen) {
        int gx = GURU.x, gz = GURU.z, gy = GURU.level;
        if (pen.x0 > gx + 48 || pen.x0 + 15 < gx - 48 || pen.z0 > gz + 48 || pen.z0 + 15 < gz - 48) {
            return;
        }
        pen.drum(new Drum(gx, gz, gy, 21, NEEDLE, 5, 1.0, .7));
        double[][] rocks = {{.8, 9}, {2.6, 7}, {4.4, 8}, {5.5, 5}};
        for (int j = 0; j < 4; j++) {
            pen.drum(new Drum((int) Math.rint(gx + Math.cos(rocks[j][0]) * 27), (int) Math.rint(gz + Math.sin(rocks[j][0]) * 27), gy,
                    rocks[j][1], 20 + 7 * j, 60 + j, 1.12, .74));
        }
        double[] way = {1.5, 1.1, .74, .8, 1.02, .98};
        for (int i = 0; i < NEEDLE * 5; i++) {
            double t = i / 5. / NEEDLE, a = t * 4.6 * Math.PI + 1.2, q = 21 * line(t, PROFILE, way) + 1.2;
            double x = gx + Math.cos(a) * q, z = gz + Math.sin(a) * q;
            int y = gy + i / 5;
            for (int bx = Math.max(pen.x0, (int) Math.floor(x - 3)); bx <= Math.min(pen.x0 + 15, (int) Math.ceil(x + 3)); bx++) {
                for (int bz = Math.max(pen.z0, (int) Math.floor(z - 3)); bz <= Math.min(pen.z0 + 15, (int) Math.ceil(z + 3)); bz++) {
                    double r = Math.hypot(bx + .5 - x, bz + .5 - z);
                    int o = pen.at(bx, bz);
                    for (int by = y - 2; by <= y; by++) {
                        if (r < 1.9 + (by + .5 - y) * .4 && pen.out[o + by] == AIR) {
                            pen.out[o + by] = LAYER;
                        }
                    }
                    if (r < 1.9) {
                        for (int by = y + 1; by <= y + 4; by++) {
                            pen.out[o + by] = AIR;
                        }
                    }
                }
            }
        }
    }

    // The tree of a cell of 9 blocks: {x, z}, or null. Its crown and stem are only drawn when nothing stands there yet.
    private static int[] treeOf(int i, int k, Land land, Drum[] drums) {
        double a = h32(i, k, 51), b = h32(i, k, 52), c = h32(i, k, 53);
        if (c > .6) {
            return null;
        }
        int x = (int) Math.rint(i * TREES + a * 7), z = (int) Math.rint(k * TREES + b * 7);
        if (c > .10 + .5 * Math.max(0, wave(x, z, 60, 2, 54))) {
            return null;
        }
        Column col = land.at(x, z);
        if (col.near < -3 || land.top(x, z, col) != GRASS || land.edge(x, z, col.h)) {
            return null;
        }
        for (Drum d : drums) {
            if (d != null && d.holds(x, col.h + 9, z)) {
                return null;
            }
        }
        return new int[] {x, z, col.h};
    }

    private static double crown(int i, int k) {
        return 2.6 + 2.2 * h32(i, k, 52);
    }

    private static int stem(int i, int k) {
        return 9 + (int) (h32(i, k, 51) * 12);
    }

    private static boolean shades(int[] t, int i, int k, int x, int y, int z) {
        double q = crown(i, k), dx = x - t[0], dz = z - t[1], dy = (y + .5 - (t[2] + stem(i, k) + q * .6)) * 1.08;
        return dx * dx + dy * dy + dz * dz < q * q;
    }

    // Draws the chunk whose corner is x0, z0 into out (16 * 16 * TALL).
    static void chunk(int x0, int z0, byte[] out) {
        Arrays.fill(out, AIR);
        Land land = new Land(x0, z0);
        Pen pen = new Pen(x0, z0, out);
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                Column c = land.at(x, z);
                int i = pen.at(x, z);
                byte bed = bed(c.fold), top = land.top(x, z, c);
                for (int y = LOW; y < c.h; y++) {
                    out[i + y] = bed;
                }
                out[i + c.h] = top;
                for (int y = c.h + 1; y < 0; y++) {
                    out[i + y] = WATER;
                }
                if (top == GRASS && c.near > -8 && h32(x, z, 31) < .10) {
                    out[i + c.h + 1] = TUFT;
                }
            }
        }
        // drums: up to 15 of radius, so 28 blocks, and their middle up to 17 off the cell's
        int di = Math.floorDiv(x0 - 48, DRUMS), dk = Math.floorDiv(z0 - 48, DRUMS), n = Math.floorDiv(x0 + 64, DRUMS) + 1 - di + 1,
                m = Math.floorDiv(z0 + 64, DRUMS) + 1 - dk + 1;
        Drum[] drums = new Drum[n * m];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < m; k++) {
                Drum d = drumOf(di + i, dk + k, land);
                drums[i * m + k] = d;
                if (d == null) {
                    continue;
                }
                pen.drum(d);
                if (d.s > 6.5) {
                    pen.tree(d.x, d.z, 9 + (int) (h32(di + i, dk + k, 41) * 7), 3.4, d.y0 + d.tall - 1);
                }
            }
        }
        // trees: the crowns reach 5 blocks, and a tree does not grow through the crown of the one before it
        int ti = Math.floorDiv(x0 - 24, TREES), tk = Math.floorDiv(z0 - 24, TREES), tn = Math.floorDiv(x0 + 32, TREES) - ti + 1,
                tm = Math.floorDiv(z0 + 32, TREES) - tk + 1;
        int[][] trees = new int[tn * tm][];
        for (int i = 0; i < tn; i++) {
            for (int k = 0; k < tm; k++) {
                int[] t = treeOf(ti + i, tk + k, land, drums);
                for (int o = -1; t != null && o <= 1; o++) {
                    for (int p = -1; t != null && p <= 1 && (o < 0 || p < 0); p++) {
                        if (o > 0 || i + o < 0 || k + p < 0 || k + p >= tm) {
                            continue;
                        }
                        int[] before = trees[(i + o) * tm + k + p];
                        if (before != null && shades(before, ti + i + o, tk + k + p, t[0], t[2] + 9, t[1])) {
                            t = null;
                        }
                    }
                }
                trees[i * tm + k] = t;
                if (t != null) {
                    pen.tree(t[0], t[1], stem(ti + i, tk + k), crown(ti + i, tk + k), t[2]);
                }
            }
        }
        needle(pen);
    }
}
