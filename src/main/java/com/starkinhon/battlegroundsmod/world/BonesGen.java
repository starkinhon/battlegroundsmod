package com.starkinhon.battlegroundsmod.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;

import com.starkinhon.battlegroundsmod.world.LeafTreeGen.Rng;

// More bones for the Deserto do Vento of the worlds with the new land (Stark 2026-12-31: "o deserto do vento tinha mts
// estruturas de ossos"). Beside the fallen beast of DesertGen: a serpent that swims in and out of the sand, a horned skull
// as large as a house half sunk, and a claw reaching out of a dune. Only bone, only into the air: the sand buries the rest.
public final class BonesGen {
    public enum Kind {
        SERPENT(150, 0.75, 34, 46, 1901), SKULL(90, 0.5, 16, 16, 1907), CLAW(74, 0.45, 12, 14, 1913);

        final int size, pad, reach, salt;
        final double chance;

        Kind(int size, double chance, int pad, int reach, int salt) {
            this.size = size;
            this.chance = chance;
            this.pad = pad;
            this.reach = reach;
            this.salt = salt;
        }

        public int reach() {
            return reach;
        }
    }

    public record Obj(Kind kind, int x, int z, int seed) {
    }

    private BonesGen() {
    }

    private static int floor(double a) {
        return (int) Math.floor(a);
    }

    public static List<Obj> objectsNear(int x0, int z0, int x1, int z1, int seed, Predicate<Obj> accept) {
        List<Obj> out = new ArrayList<>();
        for (Kind c : Kind.values()) {
            for (int i = Math.floorDiv(x0 - c.reach, c.size); i <= Math.floorDiv(x1 + c.reach, c.size); i++) {
                for (int j = Math.floorDiv(z0 - c.reach, c.size); j <= Math.floorDiv(z1 + c.reach, c.size); j++) {
                    if (LeafTreeGen.hash3(i, c.salt, j, seed) >= c.chance) {
                        continue;
                    }
                    int span = c.size - 2 * c.pad;
                    Obj o = new Obj(c, i * c.size + c.pad + floor(LeafTreeGen.hash3(i, c.salt + 1, j, seed) * span),
                            j * c.size + c.pad + floor(LeafTreeGen.hash3(i, c.salt + 2, j, seed) * span),
                            floor(LeafTreeGen.hash3(i, c.salt + 3, j, seed) * 1e9) + 1);
                    if (o.x + c.reach >= x0 && o.x - c.reach <= x1 && o.z + c.reach >= z0 && o.z - c.reach <= z1 && accept.test(o)) {
                        out.add(o);
                    }
                }
            }
        }
        return out;
    }

    public static DesertGen.Vox build(Obj o, int y, IntBinaryOperator ground) {
        DesertGen.Vox w = new DesertGen.Vox();
        Rng rng = new Rng(o.seed);
        switch (o.kind) {
            case SERPENT -> serpent(w, rng, o.x, o.z, ground);
            case SKULL -> skull(w, o.x + 0.5, y, o.z + 0.5, rng.range(0, 6.28), rng.range(1.25, 1.8), rng.range(-0.1, 0.25), true);
            default -> claw(w, rng, o.x, y, o.z);
        }
        return w;
    }

    private static void ball(DesertGen.Vox w, double x, double y, double z, double r) {
        int n = (int) Math.ceil(r);
        int cx = floor(x), cy = floor(y), cz = floor(z);
        for (int a = -n; a <= n; a++) {
            for (int b = -n; b <= n; b++) {
                for (int c = -n; c <= n; c++) {
                    double dx = cx + a + 0.5 - x, dy = cy + b + 0.5 - y, dz = cz + c + 0.5 - z;
                    if (dx * dx + dy * dy + dz * dz <= r * r + 0.2) {
                        w.set(cx + a, cy + b, cz + c, DesertGen.BONE);
                    }
                }
            }
        }
    }

    // A bone through three points (a bent stroke), from r0 to r1.
    private static void bone(DesertGen.Vox w, double[] a, double[] b, double[] c, double r0, double r1) {
        double len = Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]) + Math.hypot(Math.hypot(c[0] - b[0], c[1] - b[1]), c[2] - b[2]);
        int n = (int) Math.ceil(len * 2) + 1;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n, u = 1 - t, p = u * u, q = 2 * u * t, s = t * t;
            ball(w, a[0] * p + b[0] * q + c[0] * s, a[1] * p + b[1] * q + c[1] * s, a[2] * p + b[2] * q + c[2] * s, r0 + (r1 - r0) * t);
        }
    }

    private static double[] at(double x, double y, double z) {
        return new double[] {x, y, z};
    }

    // The serpent: 80 to 90 blocks of spine in an S, rising out of the sand in two or three hoops you can walk under and
    // diving back, short ribs down both sides, a row of spines, the open-jawed skull at the front.
    private static void serpent(DesertGen.Vox w, Rng rng, int ox, int oz, IntBinaryOperator ground) {
        double a = rng.range(0, 6.28), swing = rng.range(7, 11), hoop = rng.range(7, 11), waves = rng.nextInt(2, 3), ph = rng.range(-0.3, 0.3);
        int len = 80;
        double ca = Math.cos(a), sa = Math.sin(a), lx = 0, ly = 0, lz = 0, fx = ca, fz = sa;
        for (int i = 0; i <= len * 2; i++) {
            double t = i / (len * 2.0), u = (t - 0.5) * len, v = Math.sin(t * Math.PI * 2.2 + ph) * swing;
            double x = ox + ca * u - sa * v, z = oz + sa * u + ca * v;
            double g = ground.applyAsInt(floor(x), floor(z)) + 1;
            double wave = Math.sin(t * Math.PI * 2 * waves - Math.PI / 2);
            double r = 0.75 + 1.15 * Math.sin(Math.min(1, t * 1.25) * Math.PI * 0.55);
            double y = g - 2.6 + (wave * 0.5 + 0.5) * hoop * (0.45 + 0.55 * t) + (t > 0.93 ? (t - 0.93) * 30 : 0);
            if (i > 0) {
                double dx = x - lx, dz = z - lz, l = Math.max(1e-6, Math.hypot(dx, dz));
                fx = dx / l;
                fz = dz / l;
                y = ly + Math.max(-1.2, Math.min(1.2, y - ly));
            }
            ball(w, x, y, z, r);
            if (i % 5 == 0 && t > 0.06) {
                ball(w, x, y + r + 0.8, z, 0.5);
                ball(w, x, y + r + 1.7, z, 0.3);
            }
            if (i % 5 == 0 && t > 0.1 && t < 0.95) {
                double rw = r + 1.8 + 2.4 * Math.sin(t * Math.PI);
                for (int s = -1; s <= 1; s += 2) {
                    double nx = -fz * s, nz = fx * s;
                    bone(w, at(x, y, z), at(x + nx * rw * 1.3, y + 0.2, z + nz * rw * 1.3), at(x + nx * rw * 0.8, y - rw * 1.25, z + nz * rw * 0.8), 0.62, 0.35);
                }
            }
            lx = x;
            ly = y;
            lz = z;
        }
        skull(w, lx + fx * 3, ly - 2, lz + fz * 3, Math.atan2(fz, fx), 1.0, 0.1, false);
    }

    // A skull seen from the front as a wedge: the brain case, brows over deep sockets, a long muzzle with teeth, the lower
    // jaw fallen open, and (horns) two horns sweeping back and up. s: blocks per unit; tilt: the nose up.
    private static void skull(DesertGen.Vox w, double ox, double oy, double oz, double yaw, double s, double tilt, boolean horns) {
        double ca = Math.cos(yaw), sa = Math.sin(yaw);
        int R = (int) Math.ceil(9 * s);
        for (int x = floor(ox) - R; x <= floor(ox) + R; x++) {
            for (int z = floor(oz) - R; z <= floor(oz) + R; z++) {
                for (int y = floor(oy) - 3; y <= floor(oy) + R; y++) {
                    double dx = (x + 0.5 - ox) / s, dz = (z + 0.5 - oz) / s;
                    double u = dx * ca + dz * sa, v = Math.abs(-dx * sa + dz * ca), h = (y + 0.5 - oy) / s - u * tilt;
                    double dome = Math.sqrt(u * u / 12.5 + v * v / 10.5 + (h - 3.1) * (h - 3.1) / 8.5);
                    boolean top = dome < 1;
                    double half = 2.5 - (u - 1) * 0.22, roof = 4.6 - (u - 1) * 0.32;
                    boolean muzzle = u > 0 && u < 7.6 && v < half && h > 1.9 && h < roof;
                    boolean jaw = u > -1.5 && u < 6.6 && v < half - 0.2 && v > half - 1.35 && h > -1.4 - u * 0.12 && h < -0.2 - u * 0.12;
                    boolean chin = u > 5.6 && u < 6.9 && v < half - 0.2 && h > -2.2 && h < -0.8;
                    boolean socket = Math.hypot(u - 1.3, h - 3.9) < 1.15 && v > 1.25;
                    boolean nose = u > 6 && v < 0.75 && v > 0.2 && h > 2.7;
                    boolean hollow = dome < 0.62 || (u > -1 && u < 6.4 && v < half - 1.0 && h > 1.2 && h < roof - 0.9);
                    if ((top || muzzle || jaw || chin) && !socket && !nose && !hollow) {
                        w.set(x, y, z, DesertGen.BONE);
                    }
                }
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 4; k++) {
                double u = 3.0 + k * 1.35, v = (2.1 - (u - 1) * 0.2) * side, l = k == 3 ? 1.9 : 1.1;
                double x = ox + (ca * u - sa * v) * s, z = oz + (sa * u + ca * v) * s, y = oy + (1.9 + u * tilt) * s;
                bone(w, at(x, y, z), at(x, y - l * 0.5 * s, z), at(x, y - l * s, z), 0.45 * s, 0.2);
            }
            if (horns) {
                double[] a = local(ox, oy, oz, ca, sa, s, -0.8, 2.6 * side, 4.8), b = local(ox, oy, oz, ca, sa, s, -4.5, 6.4 * side, 5.2),
                        c = local(ox, oy, oz, ca, sa, s, -3.2, 7.2 * side, 10.5);
                bone(w, a, b, c, 1.0 * s, 0.35);
            }
        }
    }

    private static double[] local(double ox, double oy, double oz, double ca, double sa, double s, double u, double v, double h) {
        return at(ox + (ca * u - sa * v) * s, oy + h * s, oz + (sa * u + ca * v) * s);
    }

    // A claw: four fingers and a thumb rising from the sand, each of three bones with thick joints, bent inward to a point.
    private static void claw(DesertGen.Vox w, Rng rng, int ox, int oy, int oz) {
        double a = rng.range(0, 6.28), s = rng.range(0.9, 1.35), ca = Math.cos(a), sa = Math.sin(a);
        for (int k = 0; k < 5; k++) {
            boolean thumb = k == 4;
            double v = thumb ? -5.2 : (k - 1.5) * 2.9, u = thumb ? 3.2 : -Math.abs(k - 1.5) * 0.5, h = thumb ? 8.5 : 13.5 - Math.abs(k - 1.4) * 1.8;
            double[] p = {u, v, -2}, q = {u - 1.6, v * 1.12, h * 0.45}, r = {u - 0.4, v * 1.16, h * 0.82}, e = {u + 4.4, v * 0.98, h * 0.94};
            double[][] l = {p, q, r, e};
            double[][] g = new double[4][];
            for (int i = 0; i < 4; i++) {
                g[i] = at(ox + 0.5 + (ca * l[i][0] - sa * l[i][1]) * s, oy + l[i][2] * s, oz + 0.5 + (sa * l[i][0] + ca * l[i][1]) * s);
            }
            for (int i = 0; i < 3; i++) {
                double[] m = at((g[i][0] + g[i + 1][0]) / 2, (g[i][1] + g[i + 1][1]) / 2 + (i == 2 ? 1.2 * s : 0), (g[i][2] + g[i + 1][2]) / 2);
                bone(w, g[i], m, g[i + 1], (0.95 - i * 0.12) * s, (i == 2 ? 0.25 : 0.8 - i * 0.1) * s);
                if (i > 0) {
                    ball(w, g[i][0], g[i][1], g[i][2], 1.25 * s);
                }
            }
        }
    }
}
