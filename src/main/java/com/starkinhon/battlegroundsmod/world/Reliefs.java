// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.smooth;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

// The relief of the biomes made anew (Stark 2026-12-31, the preview "biomas"): the same sums as tools/mundo/naruto.py, jujutsu.py and
// dragao.py (r_*) and the lakes, craters and cracks of tools/mundo/geracao.py, checked by tools/mundo/confere_geracao.py. x and z are the
// land's own coordinates (SoulsLand.landX); every number returned is blocks over the sea's surface. d: distance from the biome's middle;
// f: 0 at its border, 1 inside. The fields a biome's ground needs too (SoulsGround) are functions of their own.
final class Reliefs {
    private Reliefs() {
    }

    private static double clip(double v, double a, double b) {
        return Math.min(b, Math.max(a, v));
    }

    private static double ridge(double x, double z, double size, int octaves, int s) {
        return clip(1 - Math.abs(wave(x, z, size, octaves, s)) * 2, 0, 1);
    }

    // ---- shared

    // Needles of rock, one to a cell: the height of the tallest over the column.
    static double needles(double x, double z, double cell, double s0, double s1, double h0, double h1, int s, double none, double n, double pow,
            double skirt, double tip) {
        double i0 = Math.floor(x / cell), k0 = Math.floor(z / cell), out = 0;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                long i = (long) i0 + a, k = (long) k0 + b;
                double c = h32(i, k, s);
                if (c <= none) {
                    continue;
                }
                double u = x - (i + .5 + (h32(i, k, s + 1) - .5) * .56) * cell, w = z - (k + .5 + (h32(i, k, s + 2) - .5) * .56) * cell;
                double r = s0 + (s1 - s0) * h32(i, k, s + 3);
                // farther than this the needle is nothing at all, whatever its outline
                double most = Math.max(0, (r + skirt) / .83 - n) / .8;
                if (u * u + w * w > most * most) {
                    continue;
                }
                double tall = h0 + (h1 - h0) * Math.pow((c - none) / (1 - none), 1.5), an = h32(i, k, s + 4) * 3.14, ca = Math.cos(an), sa = Math.sin(an);
                double p = (u * ca + w * sa) * .8, q = -u * sa + w * ca, d = Math.sqrt(p * p + q * q) + n, t = Math.atan2(w, u);
                d *= 1 + .10 * Math.sin(t * 3 + an * 5) + .07 * Math.sin(t * 7 + an * 9);
                double h;
                if (d < r) {
                    double e = clip(d / r, 0, 1);
                    h = tall * (Math.pow(1 - Math.pow(e, pow), .55) * (1 - tip) + Math.pow(1 - e, .85) * tip) + 3;
                } else {
                    double e = clip(1 - (d - r) / skirt, 0, 1);
                    h = e * e * 7;
                }
                out = Math.max(out, h);
            }
        }
        return out;
    }

    // A lake to a cell, when it has one: under 1 is water; how far (in lake radii) the nearest is.
    static double lakes(double x, double z, double cell, double chance, int s, double rx, double rz) {
        long i0 = (long) Math.floor(x / cell), k0 = (long) Math.floor(z / cell);
        double least = 9;
        for (long i = i0 - 1; i <= i0 + 1; i++) {
            for (long k = k0 - 1; k <= k0 + 1; k++) {
                if (h32(i, k, s) < chance) {
                    double g = .8 + .4 * h32(i, k, s + 3), a = (x - (i + .5 + (h32(i, k, s + 1) - .5) * .5) * cell) / (rx * g);
                    double b = (z - (k + .5 + (h32(i, k, s + 2) - .5) * .5) * cell) / (rz * g);
                    least = Math.min(least, Math.sqrt(a * a + b * b));
                }
            }
        }
        return least > 2.2 ? 9 : least + .28 * wave(x, z, 38, 3, s + 9);
    }

    // ---- Naruto

    // The Folha's river bed: 0 in its middle.
    static double leafBed(double x, double z) {
        double n = wave(x, z, 46, 2, 1101);
        return Math.abs(wave(x + n * 16, z + n * 12, 360, 3, 1102));
    }

    static double leaf(double x, double z, double f) {
        double n = wave(x, z, 46, 2, 1101), w = Math.abs(wave(x + n * 16, z + n * 12, 360, 3, 1102)), m = wave(x, z, 210, 3, 1103) + .03 * n;
        double h = 9 + 9 * wave(x, z, 230, 3, 33) + 3 * wave(x, z, 60, 2, 34);
        h += f * (13 * smooth(.235, .255, m) + 11 * smooth(.34, .36, m)) * smooth(.05, .14, w);
        return Math.min(h, 1.4 + (Math.max(h, 2) - 1.4) * smooth(.045, .13, w) - 5.5 * (1 - smooth(.022, .048, w)));
    }

    static double death(double x, double z, double f) {
        return 5 + 4 * wave(x, z, 120, 3, 36) + 9 * f * smooth(.05, .5, wave(x, z, 300, 2, 37)) - f * 7.5 * smooth(.20, .36, wave(x, z, 64, 3, 1201));
    }

    // How far (in blocks) the middle of the Vale do Fim's river is.
    static double valleyRiver(double x, double z) {
        return SoulsLand.river(x + 900, z, 1000);
    }

    // Each slab of the gorge's wall stands at its own depth and height.
    static double valley(double x, double z, double f) {
        double g = valleyRiver(x, z), high = 38 + 15 * f * smooth(-.3, .5, wave(x, z, 420, 3, 42)) + 3 * wave(x, z, 60, 2, 43);
        double low = 1.6 + 2.5 * smooth(20, 28, g) - 8 * (1 - smooth(13, 21, g)), in;
        if (g > 56) {
            in = high;
        } else {
            double p = 8, a = x + 3 * wave(x, z, 18, 2, 1301), b = z + 3 * wave(x, z, 18, 2, 1302), least = 9e9, q = 0, t = 0;
            long i = (long) Math.floor(a / p), k = (long) Math.floor(b / p);
            for (long u = i - 1; u <= i + 1; u++) {
                for (long w = k - 1; w <= k + 1; w++) {
                    double dx = (u + .15 + .7 * h32(u, w, 1303)) * p - a, dz = (w + .15 + .7 * h32(u, w, 1304)) * p - b, d = dx * dx + dz * dz;
                    if (d < least) {
                        least = d;
                        q = h32(u, w, 1305);
                        t = h32(u, w, 1306);
                    }
                }
            }
            double e = g + (q - .5) * 13, wall = smooth(29, 31.5, e) * (.60 + .05 * Math.floor(t * 3)) + smooth(38, 40.5, e + t * 5) * .24;
            wall = e > 48 ? 1 : Math.min(wall, .97);
            in = e < 29 ? low : low + (high - low) * wall;
        }
        return (24 * (1 - f) + high * f) * (1 - f) + f * in;
    }

    static double rain(double x, double z, double f) {
        double m = wave(x, z, 120, 3, 1401);
        return (1 - f) * (2.5 + 10 * wave(x, z, 210, 3, 44)) + f * (-5 + 8.2 * smooth(-.02, .12, m) + 5 * smooth(.30, .33, m) + 1.2 * wave(x, z, 30, 2, 1402));
    }

    static double toads(double x, double z, double f) {
        double n = wave(x, z, 40, 2, 1501), p = wave(x, z, 110, 3, 1502), h = 9 + 7 * wave(x, z, 230, 2, 47) + 2.5 * n - f * 12 * smooth(.18, .34, p);
        double q = smooth(.30, .16, p);
        h = h * f + 14 * (1 - f);
        if (q > 0 && f > 0) {
            h += f * q * needles(x, z, 92, 13, 24, 34, 96, 1510, .22, 3.5 * n + 2.5 * wave(x, z, 11, 2, 1503), 5, 12, .62);
        }
        return Math.min(h, 128);
    }

    static double mist(double x, double z, double f) {
        double m = wave(x, z, 230, 4, 69), low = -(9 + 13 * f) + 3 * wave(x, z, 90, 2, 70) + 34 * smooth(.10, .30, m) * f, q = smooth(-.42, -.18, m);
        low = low > 2 ? 2 + (low - 2) * .62 : low;
        if (q > 0 && f > 0) {
            low += f * q * needles(x, z, 78, 7, 17, 30, 78, 1610, .30, 3 * wave(x, z, 30, 2, 1601) + 2.6 * wave(x, z, 9, 2, 1602), 4, 9, .42);
        }
        return clip(low, -26, 100);
    }

    // Where the tableland of the wind's desert is, and its cracks.
    static double mesas(double x, double z) {
        return wave(x, z, 260, 3, 39) + .035 * wave(x, z, 34, 3, 1701);
    }

    // The oasis: how far (in blocks) from the middle of the nearest; far from it, a big number.
    static double oasis(double x, double z) {
        long i = (long) Math.floor(x / 420), k = (long) Math.floor(z / 420);
        if (h32(i, k, 1750) > .62) {
            return 999;
        }
        double cx = (i + .3 + .4 * h32(i, k, 1751)) * 420, cz = (k + .3 + .4 * h32(i, k, 1752)) * 420, a = x - cx, b = (z - cz) * 1.2, r = Math.sqrt(a * a + b * b);
        return r > 60 || mesas(cx, cz) > .11 ? 999 : r + 4 * wave(x, z, 22, 2, 1710);
    }

    static double wind(double x, double z, double f) {
        double m = mesas(x, z), fd = m < .15 ? 0 : smooth(.018, .050, Math.abs(wave(x + 10 * wave(x, z, 90, 2, 38), z, 96, 3, 1703)));
        double h = 8 + f * (30 * smooth(.150, .170, m) + 12 * smooth(.225, .235, m) + 10 * smooth(.31, .32, m)) * (.10 + .90 * fd);
        double r = f > .9 ? oasis(x, z) : 999;
        return r < 12 ? -3 + clip(r - 8, 0, 4) * .8 : r < 34 ? Math.min(h, 1.5 + (h - 1.5) * smooth(17, 34, r)) : h;
    }

    // ---- Jujutsu

    static double temples(double x, double z, double f) {
        double n = wave(x, z, 34, 3, 2101), c = ridge(x + 14 * n, z, 210, 3, 51), m = wave(x, z, 300, 2, 52), h = 12 + 5 * wave(x, z, 90, 2, 53) + 3 * n;
        h += f * (46 * smooth(.42, .60, c) + 26 * smooth(.62, .72, c) + 18 * smooth(.76, .84, c)) * (.45 + .55 * smooth(-.35, .25, m));
        double q = smooth(.62, .40, c);
        if (q > 0 && f > 0) {
            h += f * q * needles(x, z, 104, 9, 16, 40, 74, 2110, .42, 3 * n, 4, 9, .5);
        }
        h = clip(h, 2, 126);
        double g = f > .5 ? lakes(x, z, 300, .6, 2120, 30, 22) : 9;
        return g < 1 ? h + (-1 - 4 * (1 - g) - h) * f : g < 1.25 ? h + (Math.min(h, 3 + (g - 1) * 60) - h) * f : h;
    }

    static double kyoto(double x, double z, double f) {
        double n = wave(x, z, 60, 3, 50), h = 7 + f * (30 * smooth(-.02, .42, wave(x, z, 250, 3, 49)) + 5 * smooth(.0, .5, n)) + 4 * n;
        double g = f > .5 ? lakes(x, z, 260, .7, 2220, 48, 36) : 9;
        return g < 1 ? h + (-1 - 4.5 * (1 - g) - h) * f : g < 1.6 ? h + (Math.min(h, 1.6 + Math.max(g - 1.02, 0) * 26) - h) * f : h;
    }

    static double village(double x, double z, double f) {
        double m = wave(x, z, 82, 3, 57);
        return (1 - f) * (1.2 + 2.6 * m) + f * (-3.6 + 6.4 * smooth(-.10, .16, m) + 3.5 * smooth(.30, .52, m) + .9 * wave(x, z, 14, 2, 2301));
    }

    static double dagon(double x, double z, double f) {
        double m = wave(x, z, 170, 4, 71);
        return -(9 + 20 * f) + f * (26 * smooth(-.32, -.02, m) + 4.4 * smooth(.02, .16, m) + 9 * smooth(.24, .44, m)) + 1.4 * wave(x, z, 40, 2, 2401);
    }

    // The volcano's own distance, its foot bent; the veins of fire; and its three tongues (under 1.6 is fire, under 3.4 their bed).
    static double fireFar(double x, double z, double d) {
        return d + 34 * wave(x, z, 110, 4, 62) + 5 * wave(x, z, 22, 2, 2501);
    }

    static double fireVein(double x, double z) {
        return Math.abs(wave(x + 9 * wave(x, z, 24, 2, 2502), z, 150, 3, 63));
    }

    private static final double[] TONGUES = {.30, 1.35, 2.75};

    static double fireTongue(double d, double angle) {
        double least = 99;
        for (int q = 0; q < 3; q++) {
            double t = angle - TONGUES[q] - Math.sin(d * .06 + q * 2.1) * .15 - .16 * wave(d, q * 50, 24, 2, 2503) + 3 * Math.PI, turn = 2 * Math.PI;
            least = Math.min(least, Math.abs(t - Math.floor(t / turn) * turn - Math.PI) * d - d / 46);
        }
        return least;
    }

    static double fire(double x, double z, double d, double angle, double f) {
        double a = fireFar(x, z, d), top;
        if (a < 66) {
            top = 142 * (1 - 66 / 300.) * (1 - 66 / 300.) + 5 - 52 * smooth(0, .55, clip(1 - a / 66, 0, 1));
        } else {
            double c = clip(1 - a / 300, 0, 1), e = (a - 70) / 9;
            top = 142 * c * c + 5 * Math.exp(-e * e);
        }
        double h = 8 + 6 * wave(x, z, 120, 3, 64) * f * smooth(60, 120, a) + top;
        h = a > 80 ? h - f * 4.4 * (1 - smooth(.014, .040, fireVein(x, z))) * smooth(80, 110, a) : h;
        if (a > 60 && a < 215) {
            double t = fireTongue(d, angle);
            h -= t < 1.6 ? 2 : t < 3.4 ? 1 : 0;
        }
        return h < 1 ? h + (1 - h) * f : h;
    }

    static double hanami(double x, double z, double f) {
        return 7 + f * 22 * smooth(.1, .5, wave(x, z, 260, 3, 65)) + 5 * wave(x, z, 90, 3, 66) - f * 13 * smooth(.26, .42, wave(x, z, 90, 3, 2601));
    }

    static double black(double x, double z, double f) {
        return 7 + 8 * wave(x, z, 120, 3, 54) + f * (18 * smooth(.2, .5, wave(x, z, 300, 3, 55)) - 11 * smooth(.24, .38, wave(x, z, 70, 3, 2701)))
                + 1.5 * wave(x, z, 26, 2, 56);
    }

    // ---- Dragon Ball

    // How far the middle of the Norte Gelado's glacier is.
    static double glacier(double x, double z) {
        double n = wave(x, z, 60, 2, 3101);
        return Math.abs(wave(x + 22 * n, z + 14 * n, 330, 2, 3102));
    }

    static double north(double x, double z, double f) {
        double n = wave(x, z, 60, 2, 3101), w = Math.abs(wave(x + 22 * n, z + 14 * n, 330, 2, 3102)), q = wave(x, z, 15, 2, 3103), lake = wave(x, z, 130, 2, 3104);
        double out = smooth(.05, .16, w) * smooth(.30, .16, lake), h = 10 + 5 * wave(x, z, 90, 2, 29) + f * (9 * smooth(.12, .02, w) - 17 * smooth(.26, .42, lake));
        if (out > 0 && f > 0) {
            h += f * out * (44 * Math.pow(smooth(.40, .95, ridge(x + 20 * n, z, 250, 3, 27)), 1.4)
                    + needles(x, z, 118, 36, 60, 44, 88, 3110, .20, 6 * n + 3 * q, 2.2, 14, 1));
        }
        if (h > 20) {
            // ledges that hold the snow, walls of bare rock between
            double d = 15, r = .9 * n + .10 * q + .5 * wave(x, z, 24, 2, 3111), e = h / d + r, k = Math.floor(e);
            h += ((k + .25 * (e - k) + .75 * smooth(.50, .95, e - k) - r) * d - h) * smooth(20, 34, h) * .85;
        }
        h = clip(h, -9, 160);
        if (w < .062 && h > 3 && f > .5) {
            double n2 = wave(x, z, 22, 3, 902);
            if (Math.abs(wave(x + 6 * n2, z * .55, 30, 2, 3105)) < .035) {
                h = Math.max(h - 9, 1);
            }
            if (Math.abs(wave(x, z + 5 * n2, 44, 2, 3106)) < .02) {
                h = Math.max(h - 5, 1);
            }
        }
        return h;
    }

    // The Picos do Dragão with nothing dug in them.
    private static double whole(double x, double z, double f) {
        double n = wave(x, z, 30, 2, 3201), m = wave(x, z, 230, 3, 31) + .03 * n, r = Math.abs(wave(x + 16 * n, z, 300, 2, 3202));
        double h = 11 + 5 * wave(x, z, 120, 2, 32) + 2 * n + f * (22 * smooth(.10, .13, m) + 18 * smooth(.23, .26, m) + 20 * smooth(.36, .39, m)) * smooth(.03, .10, r);
        return Math.min(h, 1.5 + (Math.max(h, 2) - 1.5) * Math.pow(smooth(.026, .085, r), .8) - f * 4 * smooth(.026, .012, r));
    }

    // The fight's marks: craters, and now and then the furrow a blast ploughed. mark: under 1 is inside one of them (or null).
    static double peaks(double x, double z, double f, double[] mark) {
        double h = whole(x, z, f), m = 9;
        if (f > .5) {
            long i0 = (long) Math.floor(x / 66), k0 = (long) Math.floor(z / 66);
            for (long i = i0 - 1; i <= i0 + 1; i++) {
                for (long k = k0 - 1; k <= k0 + 1; k++) {
                    if (h32(i, k, 3222) >= .42) {
                        continue;
                    }
                    double cx = i * 66 + h32(i, k, 3220) * 40, cz = k * 66 + h32(i, k, 3221) * 40, r = 9 + 11 * h32(i, k, 3223), dx = x - cx, dz = z - cz;
                    double q = Math.sqrt(dx * dx + dz * dz) / r;
                    if (q > 1.75) {
                        continue;
                    }
                    q *= 1 + .10 * Math.sin(Math.atan2(dz, dx) * 7 + cx);
                    double y = whole(cx, cz, 1);
                    if (y <= 7 || y >= 60 || Math.abs(h - y) >= 9) {
                        continue;
                    }
                    if (q < 1) {
                        h = y + 2.6 - (r * .42 + 2.6) * (1 - q * q);
                    } else if (q < 1.55) {
                        h += (2.6 + y - h) * (1 - smooth(1, 1.55, q));
                    }
                    m = Math.min(m, q);
                }
            }
            long i = (long) Math.floor(x / 460), k = (long) Math.floor(z / 460);
            if (h32(i, k, 3230) < .7) {
                double t = h32(i, k, 3231) * 6.28, u = Math.cos(t), v = Math.sin(t), a = x - (i + .5) * 460, b = z - (k + .5) * 460;
                double al = a * u + b * v, la = -a * v + b * u;
                if (al > -96 && al < 78 && Math.abs(la) < 20) {
                    double q = Math.abs(la + 2.5 * wave(x, z, 8, 2, 903)) / (5.5 + 3.5 * smooth(-90, 70, al));
                    if (q < 1.6 && h > 5) {
                        h = q < 1 ? h - 6.5 * (1 - q * q) : h + 1.8 * (1 - smooth(1, 1.6, q));
                    }
                    m = Math.min(m, q);
                }
            }
        }
        if (mark != null) {
            mark[0] = m;
        }
        return clip(h, -5, 110);
    }

    // One island to a cell of 108: palm islands with a green heart, atolls with a lagoon.
    private static double isles(double x, double z) {
        double n = wave(x, z, 34, 3, 3301), out = -99;
        long i0 = (long) Math.floor(x / 108), k0 = (long) Math.floor(z / 108);
        for (long i = i0 - 1; i <= i0 + 1; i++) {
            for (long k = k0 - 1; k <= k0 + 1; k++) {
                double c = h32(i, k, 3310);
                if (c >= .88) {
                    continue;
                }
                double w = h32(i, k, 3313), v = h32(i, k, 3314), r = c < .34 ? 30 + 12 * v : 17 + 21 * v;
                double u = x - (i + .5 + (h32(i, k, 3311) - .5) * .5) * 108, y = z - (k + .5 + (h32(i, k, 3312) - .5) * .5) * 108, g = y * (1 + .3 * (w - .5));
                double q = Math.sqrt(u * u + g * g) / r;
                if (q > 4) {
                    continue; // deeper than any sea of it
                }
                double an = Math.atan2(y, u), e = Math.max(0, q * (1 + .10 * Math.sin(an * 3 + w * 6) + .05 * Math.sin(an * 5 + v * 9)) + .16 * n), h;
                if (c < .34) {
                    double off = Math.abs(e - .80);
                    h = 3.6 - 15 * Math.pow(off, 1.35) * (e < .8 ? 1.3 : 1) - (Math.cos(an - w * 6.28) > .93 ? 6 * smooth(.35, .1, off) : 0);
                    h = e < .8 ? Math.max(h, -3.4 - 1.5 * n) : h;
                } else {
                    h = 3.4 - 5.2 * Math.pow(e, 1.7) + (v > .4 ? (7 + 9 * w) * smooth(.58, .12, e) : 1.6 * smooth(.7, .3, e));
                }
                out = Math.max(out, e > 1 ? h - 7 * Math.pow(e - 1, 1.2) : h);
            }
        }
        return out;
    }

    // The islet of one or two palms, one to a cell of 46.
    private static double islets(double x, double z) {
        long i = (long) Math.floor(x / 46), k = (long) Math.floor(z / 46);
        double c = h32(i, k, 3350);
        if (c >= .62) {
            return -99;
        }
        double w = h32(i, k, 3353), r = 6 + 5.5 * w, u = x - (i + .5 + (h32(i, k, 3351) - .5) * .4) * 46, y = z - (k + .5 + (h32(i, k, 3352) - .5) * .4) * 46;
        double an = Math.atan2(y, u), e = Math.sqrt(u * u + y * y) / (r * (1 + .15 * Math.sin(an * 3 + w * 9) + .08 * Math.sin(an * 5 + c * 9)));
        return 2.9 - 3.4 * Math.pow(e, 1.6) + (w > .5 ? 1.8 * smooth(.5, .1, e) : 0);
    }

    static double south(double x, double z, double f) {
        double low = -(9 + 15 * f) + 5 * wave(x, z, 90, 3, 67) + 1.5 * wave(x, z, 20, 2, 3302) + f * 13 * smooth(.12, .42, wave(x, z, 120, 2, 3303));
        return Math.max(low, Math.max(isles(x, z), islets(x, z)) * f - (1 - f) * 20);
    }
}
