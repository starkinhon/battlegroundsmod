package com.starkinhon.battlegroundsmod.world;

import java.io.*;
import java.util.*;
import java.util.function.IntBinaryOperator;

/** The seven wild Jujutsu biomes as their features build them, over a piece of the new land (tools/mundo/mata.py compiles it with them).
 *  args: biome, full (0/1), file in, file out, seed of the great place, its x, its z ("-" for none). In: radius, seed, the top block of each column
 *  (the water's top is at 0), a byte per column (1 = things may stand there). Out: x y z type, only what is not plain ground. */
public final class Jjk {
    static int R; static int[] h; static byte[] ok;
    static int i(int x, int z) { return (Math.max(-R, Math.min(R, x)) + R) * (2 * R + 1) + Math.max(-R, Math.min(R, z)) + R; }
    static int g(int x, int z) { return h[i(x, z)]; }
    static boolean in(int x, int z, int m) { return Math.max(Math.abs(x), Math.abs(z)) <= R - m && ok[i(x, z)] != 0; }
    interface Cell { void at(int gx, int gz); }
    static void grid(int s, Cell c) { for (int x = Math.floorDiv(-R, s) * s; x <= R; x += s) for (int z = Math.floorDiv(-R, s) * s; z <= R; z += s) c.at(x, z); }
    static int slope(int x, int z) { int a = 0; for (int[] d : new int[][] {{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) a = Math.max(a, Math.abs(g(x + d[0], z + d[1]) - g(x, z))); return a; }
    static void merge(TemploGen.Vox w, TemploGen.Vox v) { v.each((x, y, z, t) -> w.force(x, y, z, t == TemploGen.CARVE ? 0 : t)); }
    static double d(int x, int z, int cx, int cz) { return Math.hypot(x - cx, z - cz); }

    public static void main(String[] a) throws Exception {
        int seed; boolean full = a[1].equals("1");
        try (DataInputStream f = new DataInputStream(new BufferedInputStream(new FileInputStream(a[2])))) { R = f.readInt(); seed = f.readInt(); int n = (2 * R + 1) * (2 * R + 1); h = new int[n]; ok = new byte[n]; for (int i = 0; i < n; i++) h[i] = f.readInt(); f.readFully(ok); }
        final int s = seed, hs = a.length > 4 && !a[4].equals("-") ? Integer.parseInt(a[4]) : 0; final boolean big = hs != 0; final int cx = big ? Integer.parseInt(a[5]) : 9999, cz = big ? Integer.parseInt(a[6]) : 9999;
        TemploGen.Vox w = new TemploGen.Vox(-R, -R, R, R), v = new TemploGen.Vox(-R, -R, R, R); w.full = v.full = full; IntBinaryOperator g = Jjk::g;
        switch (a[0]) {
            case "Templo" -> {
                List<int[]> keep = new ArrayList<>(); Set<Long> solid = new HashSet<>();
                if (big) {
                    TemploGen.Site t = null; for (int k = 0; k < 40 && t == null; k++) { TemploGen.Site q = TemploGen.siteIn(0, 0, hs + k, (x, z) -> g(x + cx - 75, z + cz - 75), 0); if (q != null) t = new TemploGen.Site(q.cx() + cx - 75, q.cz() + cz - 75, q.y(), q.front(), q.seed()); }
                    TemploGen.temple(v, t, g, s, 0); keep.add(new int[] {t.cx(), t.cz()}); v.each((x, y, z, b) -> { if (b != TemploGen.CARVE) solid.add(LeafTreeGen.Keys.key(x, y, z)); }); merge(w, v); System.out.println("templo " + t);
                }
                grid(5, (gx, gz) -> { TemploGen.Spot p = TemploGen.spot(gx, gz, s); if (p == null || !in(p.x(), p.z(), 9)) return; int y = g(p.x(), p.z()); if (y < 1 || slope(p.x(), p.z()) > 4) return;
                    for (int[] k : keep) if (Math.max(Math.abs(p.x() - k[0]), Math.abs(p.z() - k[1])) < 26) return; if (solid.contains(LeafTreeGen.Keys.key(p.x(), y + 1, p.z())) || solid.contains(LeafTreeGen.Keys.key(p.x(), y, p.z()))) return;
                    if (p.kind() == TemploGen.Spot.PLANT) w.set(p.x(), y + 1, p.z(), TemploGen.plantAt(p.x(), p.z(), s)); else TemploGen.tree(w, p, y, s); });
                grid(48, (gx, gz) -> { int[] p = TemploGen.hokoraSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 8) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > 3 || d(p[0], p[1], cx, cz) < 34) return; int y = g(p[0], p[1]);
                    for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int e = Math.min(y, g(p[0] + x, p[1] + z)) + 1; e < y + 9; e++) w.force(p[0] + x, e, p[1] + z, (byte) 0); TemploGen.hokora(w, p[0], y, p[1], TemploGen.hashInt(p[0], 0, p[1], s + 27), g); });
            }
            case "Kyoto" -> {
                for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) if (g(x, z) > 0 && ok[i(x, z)] != 0) w.force(x, g(x, z), z, KyotoGen.GRASS);
                grid(8, (gx, gz) -> { int[] p = KyotoGen.treeSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 9) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > 4 || big && KyotoGen.gardenKeep(p[0], p[1], cx, cz)) return; KyotoGen.treeAt(w, p, g(p[0], p[1]), s, g); });
                for (int x = -R + 3; x <= R - 3; x++) for (int z = -R + 3; z <= R - 3; z++) if (in(x, z, 3) && g(x, z) > 0 && slope(x, z) <= 4 && KyotoGen.grove(x, z, s) && !(big && KyotoGen.gardenKeep(x, z, cx, cz))) KyotoGen.groveAt(w, x, z, g(x, z), s);
                w.m.values().removeIf(t -> t == KyotoGen.GRASS); // the land's own, only lent to the maples for their fallen leaves
                if (big) { KyotoGen.garden(v, cx, cz, g, hs); merge(w, v); }
            }
            case "Aldeia" -> {
                for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = g(x, z) + 1; y <= 0; y++) w.force(x, y, z, AldeiaGen.WATER);
                if (big) { TemploGen.Vox u = new TemploGen.Vox(); u.full = full; AldeiaGen.village(u, hs, (x, z) -> g(x + cx, z + cz), 0); u.each((x, y, z, t) -> w.force(x + cx, y, z + cz, t == TemploGen.CARVE ? 0 : t)); }
                grid(9, (gx, gz) -> { int[] p = AldeiaGen.treeSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 12) || g(p[0], p[1]) < -5 || big && d(p[0], p[1], cx, cz) < 72) return; AldeiaGen.tree(w, p[0], g(p[0], p[1]), p[1], s, 0); });
            }
            case "Dagon" -> {
                for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = Math.max(-12, g(x, z) + 1); y <= 0; y++) w.force(x, y, z, DagonGen.WATER);
                for (int x = -R + 4; x <= R - 4; x++) for (int z = -R + 4; z <= R - 4; z++) if (in(x, z, 4) && !(big && d(x, z, cx, cz) < 48)) { int y = g(x, z); if (full && y < -7 && y > -13 && JjkGen.hash3(x, 7, z, s + 10) < .012) DagonGen.coral(w, x, y, z, JjkGen.hashInt(x, y, z, s + 12), 0); else DagonGen.life(w, x, z, y, s, 0); }
                grid(7, (gx, gz) -> { int[] p = DagonGen.palmSpot(gx, gz, s); if (!in(p[0], p[1], 9) || !DagonGen.palmHere(p[0], p[1], g(p[0], p[1]), s, 0) || slope(p[0], p[1]) > 3 || big && d(p[0], p[1], cx, cz) < 48) return; DagonGen.palmAt(w, p[0], p[1], g(p[0], p[1]), s); });
                grid(50, (gx, gz) -> { int[] p = DagonGen.fishSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 27) || g(p[0], p[1]) < 1 || g(p[0], p[1]) > 4 || big && d(p[0], p[1], cx, cz) < 60) return; DagonGen.fishAt(w, p[0], p[1], g(p[0], p[1]), s); });
                if (full) grid(90, (gx, gz) -> { int[] p = DagonGen.armSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 34) || g(p[0], p[1]) > -5 || g(p[0], p[1]) < -26 || big && d(p[0], p[1], cx, cz) < 70) return; DagonGen.armAt(w, p[0], p[1], g(p[0], p[1]), s, 0); System.out.println("braco " + p[0] + " " + p[1]); });
                if (big) { for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = Math.max(-12, g(x, z) + 1); y <= 0; y++) if (d(x, z, cx, cz) < 60) v.force(x, y, z, DagonGen.WATER); DagonGen.nest(v, cx, cz, hs, g, 0); merge(w, v); }
            }
            case "Jogo" -> {
                grid(18, (gx, gz) -> { int[] p = JogoGen.objectSpot(gx, gz, s); if (p[2] < 0 || !in(p[0], p[1], 15) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > (p[2] == 3 ? 1 : 5) || big && d(p[0], p[1], cx, cz) < 30) return; JogoGen.objectAt(w, p, g(p[0], p[1]), s); });
                if (big) JogoGen.meteorCrater(w, cx, cz, g, hs);
            }
            case "Hanami" -> {
                grid(10, (gx, gz) -> { int[] p = HanamiGen.treeSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 14) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > 5 || d(p[0], p[1], cx, cz) < 36) return; HanamiGen.treeAt(w, p[0], p[1], g(p[0], p[1]), s); });
                grid(24, (gx, gz) -> { int[] o = HanamiGen.objectSpot(gx, gz, s); if (o[2] < 0 || !in(o[0], o[1], 17) || g(o[0], o[1]) < 1 || slope(o[0], o[1]) > 3 || w.get(o[0], g(o[0], o[1]) + 1, o[1]) != 0 || d(o[0], o[1], cx, cz) < 36) return; HanamiGen.objectAt(w, o, g(o[0], o[1]), s); });
                if (big) { HanamiGen.heartTrim(w, cx, cz, g, hs, -R, -R, R, R); HanamiGen.heartClearing(v, cx, cz, g, hs); HanamiGen.heartTree(v, cx, cz, g, hs); for (int x = cx - 36; x <= cx + 36; x++) for (int z = cz - 36; z <= cz + 36; z++) if (d(x, z, cx, cz) < HanamiGen.MEADOW) HanamiGen.plantAt(v, x, HanamiGen.topOf(v, x, z, g), z, s, true); merge(w, v); }
            }
            case "Flores" -> { for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) if (ok[i(x, z)] != 0) HanamiGen.giantFlower(w, x, g(x, z) + 1, z, JjkGen.hashInt(x, 1, z, s + 34)); }
            case "Negra" -> {
                grid(6, (gx, gz) -> { int[] p = FlorestaNegraGen.treeSpot(gx, gz, s); if (p == null || !in(p[0], p[1], 14) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > 5 || d(p[0], p[1], cx, cz) < 44 || full && JjkGen.hash3(p[0], 8, p[1], s) > .74) return; FlorestaNegraGen.tree(w, p[0], g(p[0], p[1]), p[1], s); });
                for (int x = -R + 3; x <= R - 3; x++) for (int z = -R + 3; z <= R - 3; z++) { int c = FlorestaNegraGen.scatterAt(x, z, s), y = g(x, z); if (full && c == 0 && JjkGen.valueNoise(x, z, s + 44, 9) > .62 && JjkGen.hash3(x, 10, z, s + 30) < .16) c = 1; if (c == 0 || y < 1 || !in(x, z, 3) || w.get(x, y + 1, z) != 0 || d(x, z, cx, cz) < 44) continue; if (c == 1) w.force(x, y + 1, z, FlorestaNegraGen.FUNGUS); else FlorestaNegraGen.bones(w, x, y + 1, z, JjkGen.hashInt(x, 1, z, s + 31)); }
                grid(40, (gx, gz) -> { int[] p = FlorestaNegraGen.landmark(gx, gz, s); if (!in(p[0], p[1], 9) || g(p[0], p[1]) < 1 || slope(p[0], p[1]) > 3 || d(p[0], p[1], cx, cz) < 44) return; FlorestaNegraGen.placeLandmark(w, p, g, s); });
                if (big) FlorestaNegraGen.lair(w, cx, cz, g, hs, true);
            }
            default -> throw new IllegalArgumentException(a[0]);
        }
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[3]), 1 << 20))) { int[] p = w.pack(); for (int k = 0; k < p.length; k++) o.writeInt(p[k]); }
    }
}
