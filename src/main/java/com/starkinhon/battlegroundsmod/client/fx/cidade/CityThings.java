// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.lwjgl.opengl.GL11;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.starkinhon.battlegroundsmod.world.CityLife;


// What moves in the places made from zero (world/Lugar), as in the 3D previews Stark approved on 2027-01-01 (tools/mundo/lugar/*.js and
// terras_do_dragao): the birds, the boats, the flying cars, the steam, the sparks. All of it made of boxes, and all the boxes of a frame
// drawn in one call. Where each thing is, is a sum on the world's clock.
final class CityThings {
    // a box: width, height, depth, its middle from the thing's own, colour, and 1 for one that shines
    private static final double FAR = 220, SMOKE_FAR = 110;
    static CityMesh boxes;
    private static String name = "";
    private static JsonObject json;
    private static double[][] some = {}, points = {}, more = {}, still = {};
    private static final List<Way> WAYS = new ArrayList<>();
    private static double[][][] fleet;

    private static final double[] GLASS = rgb(0x9fd8ee), DARK_GLASS = rgb(0x1b2c40), DARK = rgb(0x2a2e38), LAMP = lit(0xfff2d0), TAIL = lit(0xff3a2a),
            FLOAT = lit(0x7fe8ff), WHITE = rgb(0xf4f4f0);

    private CityThings() {
    }

    // ---------------------------------------------------------------- the boxes
    private static double[] rgb(int c) {
        return new double[] {(c >> 16 & 255) / 255.0, (c >> 8 & 255) / 255.0, (c & 255) / 255.0, 0};
    }

    private static double[] lit(int c) {
        double[] k = rgb(c);
        k[3] = 1;
        return k;
    }

    private static double[] b(double w, double h, double d, double x, double y, double z, double[] c) {
        return new double[] {w, h, d, x, y, z, c[0], c[1], c[2], c[3]};
    }

    private static double[][] all(Object... parts) {
        List<double[]> l = new ArrayList<>();
        for (Object o : parts) {
            if (o instanceof double[][] many) {
                l.addAll(Arrays.asList(many));
            } else {
                l.add((double[]) o);
            }
        }
        return l.toArray(new double[0][]);
    }

    private static double cx, cy, cz;

    // A thing at x, y, z (the place's own blocks) turned to yaw.
    private static void put(double x, double y, double z, double yaw, double[]... l) {
        put(FAR, 3, x, y, z, yaw, l);
    }

    private static void put(double far, double size, double x, double y, double z, double yaw, double[]... l) {
        double dx = x - cx, dy = y - cy, dz = z - cz;
        if (dx * dx + dy * dy + dz * dz > far * far || !CityClient.seen(x, y, z, size)) {
            return;
        }
        CityClient.lightAt(x, y + 0.5, z);
        double c = Math.cos(yaw), s = Math.sin(yaw);
        for (double[] q : l) {
            int i = boxes.next();
            float[] d = boxes.data;
            d[i] = (float) (x + q[3] * c + q[5] * s);
            d[i + 1] = (float) (y + q[4]);
            d[i + 2] = (float) (z - q[3] * s + q[5] * c);
            d[i + 3] = (float) yaw;
            d[i + 4] = (float) q[0];
            d[i + 5] = (float) q[1];
            d[i + 6] = (float) q[2];
            d[i + 7] = (float) q[6];
            d[i + 8] = (float) q[7];
            d[i + 9] = (float) q[8];
            d[i + 10] = (float) q[9];
            d[i + 11] = CityClient.lit[0];
            d[i + 12] = CityClient.lit[1];
        }
    }

    private static CityMesh cube() {
        float[] v = new float[36 * 6];
        int at = 0;
        for (int f = 0; f < 6; f++) {
            int a = f / 2, s = f % 2 == 0 ? 1 : -1;
            for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, -1}, {1, 1}, {-1, 1}}) {
                v[at + a] = s * 0.5f;
                v[at + (a + 1) % 3] = c[0] * 0.5f;
                v[at + (a + 2) % 3] = c[1] * 0.5f;
                v[at + 3 + a] = s;
                at += 6;
            }
        }
        return new CityMesh(GL11.GL_TRIANGLES, v, new String[] {"Position", "iN"}, new int[] {3, 3}, new String[] {"iO", "iS", "iC", "iL"}, new int[] {4, 3, 4, 2}, true);
    }

    // ---------------------------------------------------------------- the things
    private static double[][] bird(double b) {
        return new double[][] {b(.3, .25, 1, 0, 0, 0, WHITE), b(1.1, .08, .4, -.65, b * .35, 0, WHITE), b(1.1, .08, .4, .65, b * .35, 0, WHITE),
                b(.18, .16, .3, 0, .05, .6, rgb(0xf0a020))};
    }

    private static double[][] vulture(double b) {
        double[] k = rgb(0x2c2420), w = rgb(0x4a3c32);
        return new double[][] {b(.5, .4, 1.7, 0, 0, 0, k), b(1.7, .1, .8, -1, b * .55 + .1, 0, k), b(1.7, .1, .8, 1, b * .55 + .1, 0, k),
                b(1.2, .09, .5, -2.3, b * 1.1 + .1, -.1, w), b(1.2, .09, .5, 2.3, b * 1.1 + .1, -.1, w), b(.28, .28, .4, 0, .1, 1, rgb(0xc8665a)), b(.6, .08, .6, 0, 0, -1, k)};
    }

    private static double[][] boat(int cloth) {
        double[] m = rgb(0x6b4a2e), e = rgb(0x5a3d26), c = rgb(0x82603c);
        double[][] hull = {b(1.5, .35, 4.6, 0, 0, 0, m), b(1.1, .35, 5.8, 0, .08, 0, m), b(.6, .5, 6.6, 0, .16, 0, e), b(1.7, .16, 4.4, 0, .26, 0, c),
                b(1.3, .1, 4.2, 0, .3, 0, rgb(0x3a2a1c)), b(1.3, .1, .4, 0, .42, .9, c), b(1.3, .1, .4, 0, .42, -.9, c)};
        if (cloth == 0) {
            return hull;
        }
        double[] k = rgb(cloth);
        return all(hull, b(1.7, .12, 2.2, 0, 1.9, -.3, k), b(1.3, .12, 2.3, 0, 2.05, -.3, k), b(.08, 1.5, .08, -.7, 1.1, .7, e), b(.08, 1.5, .08, .7, 1.1, .7, e),
                b(.08, 1.5, .08, -.7, 1.1, -1.3, e), b(.08, 1.5, .08, .7, 1.1, -1.3, e), b(.26, .34, .26, 0, 1.6, .9, lit(0xffc870)));
    }

    private static double[][] base(double w, double l) {
        return new double[][] {b(w * .7, .12, l * .7, 0, .28, 0, FLOAT), b(w * .86, .2, l * .84, 0, .44, 0, DARK)};
    }

    private static double[][] lamps(double w, double l, double y) {
        return new double[][] {b(.4, .3, .1, -w * .32, y, l / 2, LAMP), b(.4, .3, .1, w * .32, y, l / 2, LAMP), b(.5, .22, .1, -w * .3, y, -l / 2, TAIL), b(.5, .22, .1, w * .3, y, -l / 2, TAIL)};
    }

    private static double[][] bubble(int c) {
        double[] k = rgb(c);
        return all(base(2.1, 4.2), b(2.1, .5, 3.6, 0, .82, 0, k), b(1.8, .5, 4.2, 0, .82, 0, k), b(1.8, .3, 2.9, 0, 1.2, -.1, k), b(1.5, .55, 2, 0, 1.55, -.2, GLASS),
                b(1.25, .25, 1.5, 0, 1.93, -.2, GLASS), b(1.56, .1, .14, 0, 1.8, -.2, WHITE), lamps(1.9, 4.24, .85));
    }

    private static double[][] open(int c) {
        double[] k = rgb(c), s = rgb(0x7a4a2a);
        return all(base(2.1, 4.6), b(2.1, .5, 4.2, 0, .82, 0, k), b(1.7, .42, 4.7, 0, .78, 0, k), b(1.5, .5, .14, 0, 1.3, .75, GLASS), b(1.5, .16, 1.7, 0, 1.1, -.4, s),
                b(1.5, .6, .3, 0, 1.3, -1.25, s), b(.16, .7, .9, -.95, 1.3, -1.9, k), b(.16, .7, .9, .95, 1.3, -1.9, k), lamps(1.7, 4.72, .85));
    }

    private static double[][] van(int c, int f) {
        double[] k = rgb(c);
        return all(base(2.3, 5.6), b(2.3, 1.7, 5.2, 0, 1.35, 0, k), b(2.1, 1.5, 5.6, 0, 1.3, 0, k), b(2, .5, 4.6, 0, 2.35, -.1, k), b(1.9, .8, .1, 0, 1.75, 2.82, DARK_GLASS),
                b(2.34, .55, 1, 0, 1.8, 1.8, DARK_GLASS), b(2.34, .45, 4.2, 0, 1, -.4, rgb(f)), lamps(2.1, 5.66, .95));
    }

    private static double[][] bus(int c) {
        double[] k = rgb(c);
        double[][] posts = new double[4][];
        for (int i = 0; i < 4; i++) {
            posts[i] = b(2.62, 1.1, .22, 0, 2.1, new double[] {-3.4, -1.2, 1, 3.2}[i], WHITE);
        }
        return all(base(2.6, 9.6), b(2.6, 1.1, 9.2, 0, 1.05, 0, k), b(2.5, 1.1, 9.4, 0, 2.1, 0, GLASS), b(2.6, .45, 9.2, 0, 2.8, 0, WHITE), b(2.2, .3, 8.4, 0, 3.1, 0, WHITE), posts,
                lamps(2.4, 9.5, .95));
    }

    private static double[][] bike(int c) {
        double[] k = rgb(c);
        return new double[][] {b(.7, .1, 1.8, 0, .3, 0, FLOAT), b(.6, .35, 2.3, 0, .6, 0, k), b(.5, .3, .9, 0, .9, -.4, rgb(0x3a2a22)), b(1, .1, .1, 0, 1.25, .75, DARK),
                b(.2, .6, .2, 0, .95, .8, k), b(.35, .3, .1, 0, .9, 1.16, LAMP)};
    }

    private static double[][] plane(int c) {
        double[] k = rgb(c);
        return new double[][] {b(2.6, 2, 5, 0, 1.9, 0, k), b(2.1, 2.5, 4.4, 0, 1.9, 0, k), b(2.1, 1.5, 7, 0, 1.8, -.3, k), b(1.3, 1, 8.4, 0, 1.8, -.4, k), b(1.7, .8, 2, 0, 3.1, 1, GLASS),
                b(9.6, .22, 1.8, 0, 1.7, -.4, k), b(1.7, .3, 2, -4.9, 1.7, -.4, WHITE), b(1.7, .3, 2, 4.9, 1.7, -.4, WHITE), b(.25, 1.9, 1.5, 0, 3.3, -3.4, k),
                b(3.8, .2, 1.1, 0, 2.6, -3.8, WHITE), b(2.64, .35, 3.6, 0, 1.8, 0, WHITE), b(.9, .9, .3, -1.9, 1.3, -1.4, LAMP), b(.9, .9, .3, 1.9, 1.3, -1.4, LAMP),
                b(.3, .9, .3, -1, .45, 1, DARK), b(.3, .9, .3, 1, .45, 1, DARK), b(.3, .9, .3, 0, .45, -2, DARK)};
    }

    private static double[][] airship() {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            double z = (i - 7) * 2.4, r = 5.4 * Math.sqrt(Math.max(.05, 1 - z / 19 * (z / 19)));
            double[] c = i % 5 == 2 ? rgb(0xe8452c) : WHITE;
            l.add(b(r * 2, r * 1.25, 2.42, 0, 0, z, c));
            l.add(b(r * 1.25, r * 2, 2.42, 0, 0, z, c));
            l.add(b(r * 1.7, r * 1.7, 2.41, 0, 0, z, c));
        }
        double[] k = rgb(0xe8452c);
        return all(l.toArray(new double[0][]), b(3, 2.2, 8, 0, -6.2, 1, k), b(3.1, .9, 7, 0, -6, 1.2, GLASS), b(.4, 7, 4.6, 0, 4, -15, k), b(.4, 5, 4.6, 0, -4, -15, k),
                b(11, .4, 4.6, 0, 0, -15, k), b(.5, .5, .5, 0, -7.6, 3, TAIL));
    }

    // 17 cars that float, the two planes, the airship
    private static double[][][] fleet() {
        if (fleet == null) {
            fleet = new double[][][] {bubble(0xe23b34), bubble(0xf5b81f), bubble(0x2f86d6), bubble(0x54b948), bubble(0xf2f2ee), bubble(0xf07fa8), open(0xd8342c), open(0x2a62c8), open(0xf0d040),
                    open(0x38a6a0), van(0xf2f2ee, 0xe8452c), van(0xf5c93a, 0x2a62c8), van(0x6cc2e8, 0xf2f2ee), bus(0xf08c2a), bus(0x3f9fd8), bike(0xe23b34), bike(0x54b948),
                    plane(0xf2c12e), plane(0xe9e9ec), plane(0xe23b34), airship()};
        }
        return fleet;
    }

    private static final double[][][] WRECKS = new double[16][][];

    private static double[][] wheels(double w, double l) {
        double[] p = rgb(0x17171c);
        return new double[][] {b(.35, .75, .75, -w / 2, .38, -l * .32, p), b(.35, .75, .75, -w / 2, .38, l * .32, p), b(.35, .75, .75, w / 2, .38, -l * .32, p), b(.35, .75, .75, w / 2, .38, l * .32, p)};
    }

    private static double[][] dead(double w, double l, double y) {
        double[] f = rgb(0x8f8c80), t = rgb(0x5a1a1c);
        return new double[][] {b(.42, .26, .08, -w * .34, y, l / 2, f), b(.4, .26, .08, -w * .36, y, -l / 2, t), b(.42, .26, .08, w * .34, y, l / 2, f), b(.4, .26, .08, w * .36, y, -l / 2, t)};
    }

    // the colony's wrecked cars
    private static double[][] wreck(int i) {
        if (WRECKS[i] == null) {
            int[] c = {0x1c1f26, 0xc4c6c6, 0x7f8890, 0x8a2a30, 0x2c4262, 0x2a5a46, 0xc8b4b8, 0xa4bcb4, 0xc6c0a8, 0xd2d2cc, 0xbebec0, 0x4a4e54, 0x94805a, 0x6a8aa8, 0x202428, 0xb8bcc0};
            double[] k = rgb(c[i]), v = rgb(0x1a212c);
            boolean small = i == 6 || i == 7 || i == 8 || i == 10 || i == 13;
            WRECKS[i] = small ? all(b(1.8, 1, 3.4, 0, .95, 0, k), b(1.66, .75, 2.9, 0, 1.8, -.1, v), b(1.72, .12, 2.9, 0, 2.2, -.1, k), b(.1, .75, .3, .84, 1.8, -.2, k),
                    b(.1, .75, .3, -.84, 1.8, -.2, k), wheels(1.8, 3.4), dead(1.8, 3.4, 1))
                    : all(b(2, .75, 4.6, 0, .8, 0, k), b(1.8, .7, 2.5, 0, 1.5, -.2, v), b(1.84, .1, 2.3, 0, 1.88, -.2, k), b(.12, .7, 2.4, .86, 1.5, -.2, k), b(.12, .7, 2.4, -.86, 1.5, -.2, k),
                            wheels(2, 4.6), dead(2, 4.6, .85), i == 0 || i == 5 ? new double[][] {b(.8, .26, .36, 0, 2.06, -.1, rgb(0xb09a50))} : new double[0][]);
        }
        return WRECKS[i];
    }

    // ---------------------------------------------------------------- closed ways
    private static final class Way {
        final double[][] p;
        final double[] at;
        final double length;
        double v, y;
        // where each one starts, and which
        final List<double[]> cars = new ArrayList<>();

        Way(List<double[]> q) {
            p = q.toArray(new double[0][]);
            at = new double[p.length + 1];
            for (int i = 0; i < p.length; i++) {
                double[] b = p[(i + 1) % p.length];
                at[i + 1] = at[i] + Math.hypot(b[0] - p[i][0], b[1] - p[i][1]);
            }
            length = at[p.length];
        }

        // x, z, the way ahead, the height
        void where(double s, double[] o) {
            s = (s % length + length) % length;
            int a = Arrays.binarySearch(at, s);
            a = Math.min(p.length - 1, a < 0 ? -a - 2 : a);
            double[] q = p[a], r = p[(a + 1) % p.length];
            double f = (s - at[a]) / Math.max(.001, at[a + 1] - at[a]);
            o[0] = q[0] + (r[0] - q[0]) * f;
            o[1] = q[1] + (r[1] - q[1]) * f;
            o[2] = Math.atan2(r[0] - q[0], r[1] - q[1]);
            o[3] = q.length > 2 ? q[2] + (r[2] - q[2]) * f : 0;
        }
    }

    private static List<double[]> beside(List<double[]> p, double o) {
        List<double[]> r = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            double[] a = p.get(i), b = p.get(Math.min(p.size() - 1, i + 1)), c = p.get(Math.max(0, i - 1));
            double x = b[0] - c[0], z = b[1] - c[1], l = Math.max(1e-3, Math.hypot(x, z));
            r.add(new double[] {a[0] - z / l * o, a[1] + x / l * o, a.length > 2 ? a[2] : 0});
        }
        return r;
    }

    private static List<double[]> arc(double r, double a, double b) {
        List<double[]> q = new ArrayList<>();
        int n = (int) Math.ceil(Math.abs(b - a) * r / 2);
        for (int i = 0; i <= n; i++) {
            double t = a + (b - a) * i / n;
            q.add(new double[] {Math.cos(t) * r + .5, Math.sin(t) * r + .5, 0});
        }
        return q;
    }

    private static List<double[]> rounded(List<double[]> p, int times) {
        for (int k = 0; k < times; k++) {
            List<double[]> q = new ArrayList<>();
            for (int i = 0; i < p.size(); i++) {
                double[] a = p.get(i), b = p.get((i + 1) % p.size());
                q.add(new double[] {a[0] * .75 + b[0] * .25, a[1] * .75 + b[1] * .25, 0});
                q.add(new double[] {a[0] * .25 + b[0] * .75, a[1] * .25 + b[1] * .75, 0});
            }
            p = q;
        }
        return p;
    }

    private static List<double[]> reversed(List<double[]> p) {
        List<double[]> q = new ArrayList<>(p);
        java.util.Collections.reverse(q);
        return q;
    }

    private static double[][] list(String key) {
        JsonArray a = json.has(key) ? json.getAsJsonArray(key) : new JsonArray();
        List<double[]> l = new ArrayList<>();
        for (JsonElement e : a) {
            JsonArray r = e.getAsJsonArray();
            double[] d = new double[r.size()];
            for (int i = 0; i < d.length; i++) {
                d[i] = r.get(i).getAsDouble();
            }
            l.add(d);
        }
        return l.toArray(new double[0][]);
    }

    // ---------------------------------------------------------------- a place's own, once
    static void build(CityLife life) {
        if (boxes == null) {
            boxes = cube();
        }
        name = life.place == null ? "" : life.name;
        json = life.json;
        some = points = more = still = new double[0][];
        WAYS.clear();
        Random r = new Random(41);
        switch (name) {
            case "folha" -> some = draw(r, 18, 240, 24, 30);
            case "morte" -> some = draw(r, 16, 300, 18, 40);
            case "chuva" -> {
                WAYS.add(new Way(arc(73, 0, 6.27)));
                some = draw(r, 70, 1, 0, 1);
            }
            case "aldeia" -> points = list("fogo");
            case "colonia" -> {
                still = list("batidos");
                points = list("fumo");
                more = list("farol");
            }
            case "hanami" -> points = list("cai");
            case "jogo" -> {
                points = list("fumarolas");
                more = list("termas");
                some = draw(r, 9, 1, 0, 1);
            }
            case "vale" -> some = draw(r, 70, 1, 0, 1);
            case "nevoa" -> some = draw(r, 14, 1, 0, 1);
            case "deserto" -> {
                List<double[]> e = new ArrayList<>();
                for (double[] a : list("estrada")) {
                    e.add(new double[] {a[0], a[2], a[1]});
                }
                List<double[]> go = beside(e, 1.7);
                go.addAll(reversed(beside(e, -1.7)));
                Way w = new Way(go);
                w.v = 7.5;
                int[] kinds = {10, 11, 12, 0, 6, 15, 16};
                for (int i = 0; i < 7; i++) {
                    w.cars.add(new double[] {i * w.length / 7 + r.nextDouble() * 20, kinds[i]});
                }
                WAYS.add(w);
                some = draw(r, 9, 200, 60, 18);
            }
            case "terras" -> capital(r);
            default -> {
            }
        }
    }

    // {x, z, y, an angle, two numbers from 0 to 1}
    private static double[][] draw(Random r, int n, double wide, double y, double high) {
        double[][] d = new double[n][];
        for (int i = 0; i < n; i++) {
            d[i] = new double[] {(r.nextDouble() - .5) * wide, (r.nextDouble() - .5) * wide, y + r.nextDouble() * high, r.nextDouble() * 6.28, r.nextDouble(), r.nextDouble()};
        }
        return d;
    }

    private static final double[] LENGTH = {4.4, 4.4, 4.4, 4.4, 4.4, 4.4, 4.9, 4.9, 4.9, 4.9, 5.8, 5.8, 5.8, 9.8, 9.8, 2.6, 2.6};

    private static void fill(Random r, List<double[]> p, double v, int kinds, double apart) {
        Way w = new Way(p);
        w.v = v;
        w.y = 1;
        for (double s = 0; s < w.length - 12; ) {
            int k = r.nextInt(kinds);
            w.cars.add(new double[] {s + LENGTH[k] / 2, k});
            s += LENGTH[k] + apart * (.5 + r.nextDouble());
        }
        WAYS.add(w);
    }

    private static double angle(double[] p) {
        return Math.atan2(p[1], p[0]);
    }

    // The Capital of the West: each block of the city has its own circuit, so no car ever crosses another; more in the glass tube and in the air.
    private static void capital(Random r) {
        List<List<double[]>> road = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            List<double[]> l = new ArrayList<>(Arrays.asList(list("ave" + i)));
            road.add(l.subList(1, l.size() - 1));
        }
        for (int i = 0; i < 5; i++) {
            List<double[]> a = beside(road.get(i), 2.1), b = reversed(beside(road.get((i + 1) % 5), -2.1)), p = new ArrayList<>(a.subList(1, a.size() - 2));
            double e0 = angle(a.get(a.size() - 1)), e1 = angle(b.get(0)), f0 = angle(b.get(b.size() - 1)), q = angle(a.get(0));
            while (e1 < e0) {
                e1 += Math.PI * 2;
            }
            while (q > f0) {
                q -= Math.PI * 2;
            }
            p.addAll(arc(113.9, e0 + .05, e1 - .05));
            p.addAll(b.subList(2, b.size() - 1));
            p.addAll(arc(52.1, f0 - .09, q + .09));
            fill(r, rounded(p, 2), 6.2 + i * .3, 17, 15);
        }
        fill(r, arc(47.9, 6.283, .02), 6, 13, 20);
        fill(r, arc(118.1, 6.283, .01), 7.5, 17, 22);
        double[][] tube = list("tubo");
        for (int s = 1; s >= -1; s -= 2) {
            List<double[]> p = new ArrayList<>();
            for (int i = 0; i < tube.length; i++) {
                double[] a = tube[i], b = tube[(i + 1) % tube.length];
                double x = b[0] - a[0], z = b[1] - a[1], l = Math.max(1e-3, Math.hypot(x, z));
                p.add(new double[] {a[0] - z / l * 1.35 * s, a[1] + x / l * 1.35 * s, 0});
            }
            Way w = new Way(s < 0 ? reversed(p) : p);
            w.v = 17;
            w.y = 18;
            for (int i = 0; i < 22; i++) {
                w.cars.add(new double[] {i * w.length / 22 + r.nextDouble() * 8, r.nextInt(10)});
            }
            WAYS.add(w);
        }
        for (int i = 0; i < 9; i++) {
            double far = 70 + r.nextDouble() * 100, e = .7 + r.nextDouble() * .3, w = r.nextDouble() * 6.28, x = (r.nextDouble() - .5) * 50, z = (r.nextDouble() - .5) * 50;
            List<double[]> p = new ArrayList<>();
            for (int k = 0; k < 90; k++) {
                double t = k / 90.0 * Math.PI * 2 * (i % 2 == 1 ? 1 : -1), a = Math.cos(t) * far, b = Math.sin(t) * far * e;
                p.add(new double[] {x + a * Math.cos(w) - b * Math.sin(w), z + a * Math.sin(w) + b * Math.cos(w), 0});
            }
            Way way = new Way(p);
            way.v = 12 + r.nextDouble() * 8;
            way.y = 52 + i * 6.5;
            for (int j = 0; j < (i < 2 ? 1 : 3); j++) {
                way.cars.add(new double[] {j * way.length / 3 + r.nextDouble() * 20, i < 2 ? 17 + i : r.nextInt(13)});
            }
            WAYS.add(way);
        }
        still = list("carros");
    }

    // ---------------------------------------------------------------- now
    static void now(double T, double x, double y, double z) {
        boxes.begin();
        cx = x;
        cy = y;
        cz = z;
        double[] o = new double[4];
        switch (name) {
            case "folha" -> circling(T, .26, 14, 6);
            case "morte" -> {
                circling(T, .3, 9, 4);
                // butterflies in the clearing
                for (int i = 0; i < 12; i++) {
                    double a = i * 2.1, f = .5 + .5 * Math.sin(T * 9 + i);
                    double[] c = rgb(i % 3 != 0 ? 0x58a8d8 : 0xe8c050);
                    put(Math.cos(a) * (14 + i) + Math.sin(T * .5 + i) * 2, 1.8 + Math.sin(T + i) * .7, Math.sin(a) * (14 + i) + Math.cos(T * .4 + i) * 2, T * .4 + i,
                            b(.22 * f + .04, .03, .2, -.1, .03, 0, c), b(.22 * f + .04, .03, .2, .1, .03, 0, c));
                }
            }
            case "chuva" -> {
                for (int i = 0; i < 5; i++) {
                    WAYS.get(0).where(i * 92 + T * 1.6, o);
                    put(o[0], -1.9 + .05 * Math.sin(T + i), o[1], o[2], boat(0x3a3f4a));
                }
                // the paper that turns round the tower's top
                for (double[] q : some) {
                    double b = q[2] * 6.28, c = q[5], w = q[3] + T * .25 * (.6 + c), r = 9 + c * 9 + 2 * Math.sin(T * .7 + b), f = Math.sin(T * 9 + b * 9);
                    put(Math.cos(w) * r, 86 + 14 * Math.sin(b + T * .12 * (1 + c)) + Math.sin(T + b) * .6, -80 + Math.sin(w) * r, -w, b(.36, .03, .3, -.17, f * .12, 0, rgb(0xf2f4fa)),
                            b(.36, .03, .3, .17, f * .12, 0, rgb(0xe2e6f0)));
                }
                flock(T, 4, .11, 1.7, 40, 16, 58, 9, -50, true);
            }
            case "aldeia" -> {
                // cursed sparks over the swamp
                for (double[] q : points) {
                    double w = T * .5 + q[3], k = .5 + .5 * Math.sin(T * 1.3 + q[3] * 3), s = .10 + .12 * k;
                    put(70, 1, q[0] + Math.cos(w) * 1.6, q[1] + Math.sin(T * .8 + q[3]) * .5, q[2] + Math.sin(w) * 1.6, w, b(s, s, s, 0, 0, 0, new double[] {.55 + .3 * k, 1, .62, 1}));
                }
            }
            case "colonia" -> {
                for (double[] q : still) {
                    put(140, 3, q[0], q[1], q[2], q[3], wreck((int) q[4]));
                }
                for (double[] q : more) {
                    double[] k = rgb(0x22262c);
                    put(140, 2, q[0], q[1] - .55, q[2], q[3], b(1.9, .62, .34, 0, 0, 0, k), b(.44, .44, .1, -.6, 0, .2, rgb(0x3a1414)),
                            b(.44, .44, .1, 0, 0, .2, Math.sin(T * 3) > 0 ? lit(0xffb030) : rgb(0x4a3410)), b(.44, .44, .1, .6, 0, .2, rgb(0x123420)));
                }
                for (int n = 0; n < Math.min(9, points.length); n++) {
                    double[] q = points[n];
                    for (int i = 0; i < 26; i++) {
                        double k = (T * .03 + i / 26.0 + n * .31) % 1, s = q[3] * (.6 + k * 4.2) * Math.min(1, k * 8) * Math.min(1, (1 - k) * 5), c = .20 + k * .22;
                        put(160, 6, q[0] + k * k * 6 + Math.sin(i * 4 + T * .2) * k * 1.2, q[1] + k * 24, q[2] + k * k * 3 + Math.cos(i * 5) * k * 1.2, i + T * .05,
                                b(s, s * .8, s, 0, 0, 0, new double[] {c, c, c * 1.07, 0}), b(s * .7, s * .7, s * .8, s * .4, s * .3, .2, new double[] {c * 1.15, c * 1.15, c * 1.22, 0}));
                    }
                }
                flock(T, 5, .09, 1.3, 40, 17, 62, 8, 0, true);
            }
            case "deserto" -> {
                Way w = WAYS.get(0);
                for (double[] c : w.cars) {
                    w.where(c[0] + T * w.v, o);
                    put(o[0], o[3] + .05 * Math.sin(T * 2 + c[0]), o[1], o[2], fleet()[(int) c[1]]);
                    for (int i = 1; i < 5; i++) {
                        double far = 2.6 + i * 1.1;
                        put(SMOKE_FAR, 2, o[0] - Math.sin(o[2]) * far, o[3] + .2 + i * .25, o[1] - Math.cos(o[2]) * far, i + T, b(.5 + i * .3, .4 + i * .2, .5 + i * .3, 0, 0, 0, rgb(0xd89a62)));
                    }
                }
                for (int i = 0; i < some.length; i++) {
                    double[] q = some[i];
                    double r = 40 + i * 13, a = T * .22 + r;
                    put(q[0] + Math.cos(a) * r * .4, q[2] + Math.sin(T * .4 + r) * 2, q[1] + Math.sin(a) * r * .4, -a, vulture(Math.sin(T * 2.2 + r) * (Math.sin(T * .3 + r) > 0 ? 1 : .15)));
                }
                // dust devils
                for (int d = 0; d < 3; d++) {
                    double a = T * .05 + d * 2.1, px = new double[] {-76, 20, -40}[d] + Math.cos(a) * 22, pz = new double[] {74, 112, 150}[d] + Math.sin(a * 1.3) * 14, py = d == 2 ? 15 : 16;
                    for (int i = 0; i < 70; i++) {
                        double h = i * .17, r = .4 + h * .2, b = T * 5.5 + i * 1.9 + d;
                        put(px + Math.cos(b) * r + Math.sin(T + h * .3) * h * .1, py + h, pz + Math.sin(b) * r, b, b(.34, .12, .12, 0, 0, 0, rgb(0xe0b080)));
                    }
                }
            }
            case "hanami" -> {
                // the waterfall's spray
                for (int i = 0; i < points.length * 3; i++) {
                    double[] q = points[i / 3];
                    double a = i * 2.399 % 6, b = i * .618 % 1, k = (T * .25 * (.6 + b) + a) % 1, s = (.4 + k * 1.7) * Math.min(1, k * 6) * Math.min(1, (1 - k) * 3);
                    put(SMOKE_FAR, 3, q[0] + k * 5 * Math.cos(a), q[1] + k * 4, q[2] + k * 5 * Math.abs(Math.sin(a)), a * 3, b(s, s * .5, s, 0, 0, 0, new double[] {.95, .98, 1, 0}));
                }
                flock(T, 6, .13, 1.1, 40, 10, 46, 4, -20, false);
            }
            case "jogo" -> {
                for (int n = 0; n < points.length; n++) {
                    double[] f = points[n];
                    for (int i = 0; i < 5; i++) {
                        puff(T, f[0], f[1], f[2], f[3] * .5, rgb(i % 2 == 1 ? 0x6a6062 : 0x8c8280), i * .53 + n, 13);
                    }
                }
                for (int n = 0; n < more.length; n++) {
                    double[] f = more[n];
                    for (int i = 0; i < 16; i++) {
                        puff(T, f[0] + Math.sin(i * 2.4 + n) * f[3] * .8, .8, f[2] + Math.cos(i * 2.4) * f[3] * .8, .26, rgb(0xe8ecef), i * .53 + n, 5);
                    }
                }
                // lava thrown up out of the lake
                for (double[] q : some) {
                    double a = q[3], b = q[4], c = q[5], P = 4.5 + b * 3, t = (T + a * 9) % P, h = -12 + (11 + c * 5) * 1.6 * t - 4.2 * t * t;
                    if (h > -13) {
                        double r = 33 + b * 12, w = a * 5 + Math.floor((T + a * 9) / P) * 2.1;
                        put(Math.cos(w) * (r + t * 2), h, Math.sin(w) * (r + t * 2), T * 3 + a, b(.9 + c, .9 + c, .9 + c, 0, 0, 0, new double[] {1, .5, .12, 1}),
                                b(1.1 + c, .3, .5, 0, 0, 0, rgb(0x2a1a18)));
                    }
                }
            }
            case "vale" -> {
                for (double[] q : some) {
                    double a = q[4], b = q[2], c = q[5], k = (T * .22 * (.6 + b) + a * 7) % 1, s = (.5 + k * 2.6) * Math.min(1, k * 6) * Math.min(1, (1 - k) * 3), v = .90 + .1 * c;
                    put(SMOKE_FAR, 3, (a * 2 - 1) * 13 + Math.sin(T * .3 + b * 9) * k * 3, -.6 + k * 7 * (1 - k * .4), -75 + c * 4 + k * 14, a * 6,
                            b(s, s * .5, s, 0, 0, 0, new double[] {v, v * 1.01, Math.min(1, v * 1.02), 0}));
                }
                flock(T, 7, .10, .9, 26, 9, 64, 5, -20, true);
            }
            case "nevoa" -> {
                for (double[] q : BOATS) {
                    put(q[0], -9.05 + swell(T, q[0], q[1]), q[1], q[2] + .05 * Math.sin(T * .5 + q[0]), boat((int) q[3]));
                }
                for (int i = 0; i < 2; i++) {
                    put(-20 + 30 * Math.sin(T * .05 + i * 3), -9.05 + swell(T, i * 20, 0), i == 1 ? -62 : 60, 1.57 + (Math.cos(T * .05 + i * 3) > 0 ? 0 : Math.PI), boat(i == 1 ? 0xb8452e : 0xe8e0cc));
                }
                for (double[] q : some) {
                    double a = q[3], r = 30 + q[4] * 90, h = 14 + q[2] * 22, c = q[5] * 2 - 1, w = T * .16 * (c > 0 ? 1 : -1) * (1.2 - Math.abs(c) * .4) + a;
                    put(Math.cos(w) * r, h + Math.sin(T * .5 + a) * 2, Math.sin(w) * r * .8, -w + (c > 0 ? 0 : Math.PI), bird(Math.sin(T * (5 + c) + a) * (Math.sin(T * .4 + a) > -.2 ? 1 : .15)));
                }
            }
            case "dagon" -> flock(T, 9, .14, .7, 30, 9, 26, 4, -50, false);
            case "sul" -> flock(T, 10, .14, .7, 30, 10, 26, 4, -30, false);
            case "karin" -> flock(T, 7, .1, .9, 34, 12, 46, 9, -30, false);
            case "kyoto" -> flock(T, 5, .12, 1.2, 40, 12, 44, 4, -20, false);
            case "paozu" -> flock(T, 7, .11, .9, 34, 13, 50, 5, -20, false);
            case "picos" -> flock(T, 6, .1, 1.05, 36, 14, 52, 5, 0, false);
            case "templos" -> flock(T, 7, .12, .9, 40, 12, 66, 3, -10, false);
            case "vento" -> flock(T, 6, .1, 1.1, 34, 13, 58, 6, 0, true);
            case "terras" -> {
                for (Way w : WAYS) {
                    for (double[] c : w.cars) {
                        w.where(c[0] + T * w.v, o);
                        double up = w.y > 30 ? Math.sin(T * .5 + c[0]) * .8 : w.y < 2 ? .06 * Math.sin(T * 2 + c[0]) : 0;
                        put(FAR, 6, o[0], w.y + up, o[1], o[2], fleet()[(int) c[1]]);
                    }
                }
                for (double[] q : still) {
                    put(FAR, 6, q[0], q[1], q[2], q[3], fleet()[q[4] == 9 ? 17 : 19]);
                }
                for (int i = 0; i < 2; i++) {
                    double v = i == 0 ? .012 : -.008, r = i == 0 ? 112 : 150, a = T * v + (i == 0 ? 3.9 : 6);
                    put(400, 22, Math.cos(a) * r, (i == 0 ? 98 : 112) + Math.sin(T * .2 + i) * 1.5, Math.sin(a) * r, Math.atan2(-Math.sin(a) * v, Math.cos(a) * v), fleet()[20]);
                }
                for (int b = 0; b < 5; b++) {
                    double px = Math.cos(b * 1.4 + T * .02) * (60 + b * 22), pz = Math.sin(b * 1.4 + T * .02) * (60 + b * 22), a = T * .35 + b;
                    for (int i = 0; i < 7; i++) {
                        double j = Math.abs(i - 3), k = (i - 3) * 1.7;
                        put(px + Math.cos(a) * 16 + k * Math.cos(a + 1.57) + j * 1.5 * Math.sin(a), 46 + b * 7 + Math.sin(T + i) * .4, pz + Math.sin(a) * 16 + k * Math.sin(a + 1.57) - j * 1.5 * Math.cos(a), -a,
                                bird(Math.sin(T * 7 + i * 1.3 + b)));
                    }
                }
            }
            default -> {
            }
        }
    }

    // {x, z, how it lies, its cloth}
    private static final double[][] BOATS = {{-58, 57.5, .1, 0}, {-54.5, 50, 1.4, 0xb8452e}, {-69, 40, 0, 0}, {-78.5, 58, 1.6, 0}, {-69.5, 76, .1, 0x3c6a8c}, {-70, 86.5, 1.5, 0},
            {-104.5, 94.5, 1.5, 0}, {-92, 102, .2, 0xd8c9a0}, {-113, 106, 1.5, 0}, {-144.5, 84, 0, 0}, {-136, 101, 1.5, 0}, {56, 84, .7, 0}, {88, 24, .6, 0x54708a}, {86, -22, -.5, 0}};

    private static double swell(double t, double x, double z) {
        return .10 * Math.sin(t * 1.1 + x * .2) + .07 * Math.sin(t * .8 + z * .3);
    }

    private static void circling(double t, double v, double wide, double more) {
        for (double[] q : some) {
            double w = t * v + q[3], r = wide + more * Math.sin(q[3] * 5);
            put(q[0] + Math.cos(w) * r, q[2] + Math.sin(t * .7 + q[3]) * 2, q[1] + Math.sin(w) * r, -w, bird(Math.sin(t * 7 + q[3])));
        }
    }

    private static void flock(double t, int n, double v, double apart, double r0, double r1, double y0, double y1, double z, boolean big) {
        for (int b = 0; b < n; b++) {
            double a = t * v + b * apart, r = r0 + b * r1, beat = Math.sin(t * (big ? 4 : 5) + b);
            put(Math.cos(a) * r, y0 + b * y1 + Math.sin(t * .5 + b) * 3, z + Math.sin(a) * r, -a, big ? vulture(beat) : bird(beat));
        }
    }

    private static void puff(double t, double x, double y, double z, double q, double[] c, double i, double high) {
        double k = (t * .16 + i * .37) % 1, s = q * (.35 + k * 1.5) * (k < .08 ? k * 12 : 1);
        if (k < .97) {
            put(SMOKE_FAR, 4, x + Math.sin(t * .4 + i * 3) * k * 2 + k * 3, y + k * high, z + Math.cos(t * .3 + i * 5) * k * 1.6, i + t * .1, b(s, s * .8, s, 0, 0, 0, c));
        }
    }
}
