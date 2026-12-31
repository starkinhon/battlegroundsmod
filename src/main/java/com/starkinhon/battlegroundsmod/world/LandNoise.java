// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

// The noise of the previews (tools/mundo/ruido.py), the same numbers bit for bit: everything comes from hashes of the block's own
// position, so a chunk is made alone, on any thread, and the land in the game is the one Stark approved in the page.
final class LandNoise {
    private LandNoise() {
    }

    // 0 to 1 from two whole numbers and a seed.
    static double h32(long x, long z, long s) {
        long a = (x * 374761393L + z * 668265263L + s * 1274126177L) & 0xffffffffL;
        a = ((a ^ (a >> 13)) * 1274126177L) & 0xffffffffL;
        return ((a ^ (a >> 16)) & 0xffffff) / 16777216.0;
    }

    // Smooth value noise, -1 to 1, one cell per unit.
    static double val(double x, double z, int s) {
        double fi = Math.floor(x), fk = Math.floor(z), u = x - fi, w = z - fk;
        u = u * u * u * (u * (u * 6 - 15) + 10);
        w = w * w * w * (w * (w * 6 - 15) + 10);
        long i = (long) fi, k = (long) fk;
        double a = h32(i, k, s), b = h32(i + 1, k, s), c = h32(i, k + 1, s), d = h32(i + 1, k + 1, s);
        return ((a + (b - a) * u) * (1 - w) + (c + (d - c) * u) * w) * 2 - 1;
    }

    // Octaves of val: size = blocks of the widest wave.
    static double wave(double x, double z, double size, int octaves, int s) {
        double t = 0, a = 1, n = 0, f = 1. / size;
        for (int o = 0; o < octaves; o++) {
            t += a * val(x * f + o * 17.3, z * f - o * 9.7, s + o * 101);
            n += a;
            a *= .5;
            f *= 2.03;
        }
        return t / n;
    }

    static double smooth(double a, double b, double x) {
        double t = Math.min(1, Math.max(0, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    // Straight lines between points (xs growing), flat past the ends.
    static double line(double x, double[] xs, double[] ys) {
        if (x <= xs[0]) {
            return ys[0];
        }
        for (int i = 1; i < xs.length; i++) {
            if (x <= xs[i]) {
                return ys[i - 1] + (ys[i] - ys[i - 1]) * (x - xs[i - 1]) / (xs[i] - xs[i - 1]);
            }
        }
        return ys[ys.length - 1];
    }
}
