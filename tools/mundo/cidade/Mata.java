package com.starkinhon.battlegroundsmod.world;

import java.io.*;
import java.util.*;
import java.util.function.IntBinaryOperator;

/** What the mod's own generators grow on a piece of the new land, for the preview (tools/mundo/mata.py compiles it with them).
 *  args: generator, full (0/1), file in, file out, and per kind NAME:reach:slope:lowest:highest. In: radius, offset x, offset z, seed, the top
 *  block of each column, a byte per column (1 = something may stand there). Out: x y z type kind, piece after piece. */
public final class Mata {
    static int R, cx, cz, seed; static int[] h; static byte[] ok; static Map<String, int[]> rule = new HashMap<>();
    static int top(int x, int z) { int i = Math.max(0, Math.min(2 * R, x - cx + R)), k = Math.max(0, Math.min(2 * R, z - cz + R)); return h[i * (2 * R + 1) + k]; }
    static boolean good(String kind, int x, int z) {
        int[] q = rule.get(kind); int i = x - cx, k = z - cz;
        if (q == null || Math.max(Math.abs(i), Math.abs(k)) > R - q[0] - 2 || ok[(i + R) * (2 * R + 1) + k + R] == 0) return false;
        int lo = 999, hi = -999, d = Math.min(q[0], 9);
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int y = top(x + a * d / 2, z + b * d / 2); lo = Math.min(lo, y); hi = Math.max(hi, y); }
        return hi - lo <= q[1] && lo >= q[2] && hi <= q[3];
    }
    static final StringBuilder ropes = new StringBuilder();
    public static void main(String[] a) throws Exception {
        boolean full = a[1].equals("1");
        try (DataInputStream f = new DataInputStream(new BufferedInputStream(new FileInputStream(a[2])))) { R = f.readInt(); cx = f.readInt(); cz = f.readInt(); seed = f.readInt(); int n = (2 * R + 1) * (2 * R + 1); h = new int[n]; ok = new byte[n]; for (int i = 0; i < n; i++) h[i] = f.readInt(); f.readFully(ok); }
        for (int i = 4; i < a.length; i++) { String[] q = a[i].split(":"); rule.put(q[0], new int[] {Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4])}); }
        int x0 = cx - R, z0 = cz - R, x1 = cx + R, z1 = cz + R; IntBinaryOperator g = Mata::top; List<int[]> out = new ArrayList<>(); List<Integer> kinds = new ArrayList<>();
        switch (a[0]) {
            case "Leaf" -> { for (var o : LeafTreeGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { out.add(LeafTreeGen.build(o, top(o.x(), o.z()) + 1, g, full).pack()); kinds.add(o.kind().ordinal()); } }
            case "Death" -> { for (var o : DeathTreeGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { out.add(DeathTreeGen.build(o, top(o.x(), o.z()) + 1, g, full).pack()); kinds.add(o.kind().ordinal()); } }
            case "Vale" -> {
                List<ValeGen.Obj> l = new ArrayList<>(ValeGen.objectsNear(x0, z0, x1, z1, seed, ValeGen.Kind.GREAT_CRATER, ValeGen.Kind.GREAT_CUT, ValeGen.Kind.CRATER, ValeGen.Kind.CUT, ValeGen.Kind.OUTCROP, ValeGen.Kind.BOULDER, ValeGen.Kind.TREE)); l.removeIf(o -> !good(o.kind().name(), o.x(), o.z())); List<ValeGen.Obj> k = new ArrayList<>(l);
                k.removeIf(o -> l.stream().anyMatch(p -> p != o && ValeGen.before(p, o) && Math.hypot(p.x() - o.x(), p.z() - o.z()) < (p.reach() + o.reach()) * .62));
                k.sort(Comparator.comparingInt(o -> o.kind().order)); for (var o : k) { out.add(ValeGen.build(o, top(o.x(), o.z()), g, full).pack()); kinds.add(o.kind().ordinal()); }
            }
            case "Rain" -> { for (var o : RainGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { out.add(RainGen.build(o, top(o.x(), o.z()) + 1, g, full).pack()); kinds.add(o.kind().ordinal()); } }
            case "Sea" -> { for (var o : SeaGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { if (o.kind() == SeaGen.Kind.BRIDGE) { var b = SeaGen.span(o.a(), o.b(), -1); for (int[] r : SeaGen.ropes(b)) ropes.append((r[0] - cx) + " " + r[1] + " " + (r[2] - cz) + " " + (r[3] - r[0]) + " " + (r[4] - r[1]) + " " + (r[5] - r[2]) + " " + b.sag() + " " + b.da() / b.L() + " " + b.db() / b.L() + "\n"); } out.add(SeaGen.build(o, top(o.x(), o.z()) + 1, -1, full).pack()); kinds.add(o.kind().ordinal()); } }
            case "Desert" -> { for (var o : DesertGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { out.add(DesertGen.build(o, top(o.x(), o.z()) + 1).pack()); kinds.add(o.kind().ordinal()); } }
            case "Bones" -> { for (var o : BonesGen.objectsNear(x0, z0, x1, z1, seed, o -> good(o.kind().name(), o.x(), o.z()))) { out.add(BonesGen.build(o, top(o.x(), o.z()) + 1, g).pack()); kinds.add(o.kind().ordinal()); } }
            case "Dunes" -> { int[] v = new int[(2 * R + 1) * (2 * R + 1) * 4]; int i = 0; for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { v[i++] = x; v[i++] = (int) Math.round(DesertGen.duneHeight(x, z, seed) * 8); v[i++] = z; v[i++] = DesertGen.groundTop(x, z, seed); } out.add(v); kinds.add(0); }
            default -> throw new IllegalArgumentException(a[0]);
        }
        if (System.getenv("MATA_LISTA") != null) for (int n = 0; n < out.size(); n++) { int[] v = out.get(n); long sx = 0, sz = 0; int hi = -99; for (int i = 0; i < v.length; i += 4) { sx += v[i] - cx; sz += v[i + 2] - cz; hi = Math.max(hi, v[i + 1]); } int c = Math.max(1, v.length / 4); System.out.println(a[0] + " " + kinds.get(n) + " " + sx / c + " " + sz / c + " topo " + hi + " n " + c); }
        if (a[0].equals("Sea")) try (FileWriter o = new FileWriter(a[3] + ".cordas")) { o.write(ropes.toString()); }
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[3]), 1 << 20))) { for (int n = 0; n < out.size(); n++) { int[] v = out.get(n); for (int i = 0; i < v.length; i += 4) { o.writeInt(v[i] - cx); o.writeInt(v[i + 1]); o.writeInt(v[i + 2] - cz); o.writeInt(v[i + 3]); o.writeInt(kinds.get(n)); } } }
    }
}
