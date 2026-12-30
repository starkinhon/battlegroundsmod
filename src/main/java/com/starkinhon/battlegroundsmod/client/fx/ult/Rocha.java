// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;

import net.minecraft.Util;

// The meteors' rocks, carved by code as in the approved preview (forja/madara-remake/site/golpes/rocha.js): plates, craters
// with rims, cracks and layers of stone. Every seed is another rock. It takes a while, so it is done once, away from the game's thread.
final class Rocha {
    private static final Map<Integer, CompletableFuture<Mesh>> FEITAS = new HashMap<>();

    private Rocha() {
    }

    // The round one of the manga; null until it is ready.
    static Mesh bola(int semente) {
        return pega(semente, 80, true, 24, 16);
    }

    // A broken piece.
    static Mesh lasca(int semente) {
        return pega(semente, 22, false, 11, 3);
    }

    static void prepara() {
        for (int s : new int[] {2, 5, 6}) {
            bola(s);
        }
        for (int s = 21; s < 27; s++) {
            lasca(s);
        }
    }

    private static Mesh pega(int semente, int n, boolean bola, int cortes, int furos) {
        CompletableFuture<Mesh> f = FEITAS.computeIfAbsent(semente, k -> CompletableFuture.supplyAsync(() -> esculpe(semente, n, bola, cortes, furos), Util.backgroundExecutor()));
        return f.isCompletedExceptionally() ? null : f.getNow(null);
    }

    private static double hs(double x, double y, double z) {
        double s = Math.sin(x * 127.1 + y * 311.7 + z * 74.7) * 43758.5453;
        return s - Math.floor(s);
    }

    private static double su(double a, double b, double x) {
        x = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return x * x * (3 - 2 * x);
    }

    private static double me(double a, double b, double u) {
        return a + (b - a) * u;
    }

    private static double rui(double x, double y, double z) {
        double i = Math.floor(x), j = Math.floor(y), k = Math.floor(z), a = x - i, b = y - j, c = z - k;
        double u = a * a * (3 - 2 * a), v = b * b * (3 - 2 * b), w = c * c * (3 - 2 * c);
        return me(me(me(hs(i, j, k), hs(i + 1, j, k), u), me(hs(i, j + 1, k), hs(i + 1, j + 1, k), u), v),
                me(me(hs(i, j, k + 1), hs(i + 1, j, k + 1), u), me(hs(i, j + 1, k + 1), hs(i + 1, j + 1, k + 1), u), v), w);
    }

    private static double fb(double x, double y, double z) {
        return rui(x, y, z) * .55 + rui(x * 2.1 + 7, y * 2.1, z * 2.1) * .3 + rui(x * 4.3, y * 4.3 + 5, z * 4.3) * .15;
    }

    // The two stones closest to a point: how far it is from the line between them, and a number of its stone's own.
    private static void cel(double x, double y, double z, double s, double[] sai) {
        double i = Math.floor(x), j = Math.floor(y), k = Math.floor(z), a = 9, b = 9, id = 0;
        for (int p = -1; p < 2; p++) {
            for (int q = -1; q < 2; q++) {
                for (int r = -1; r < 2; r++) {
                    double gx = i + p, gy = j + q, gz = k + r, dx = gx + hs(gx, gy, gz + s) - x, dy = gy + hs(gx + 31, gy, gz + s) - y, dz = gz + hs(gx, gy + 57, gz + s) - z;
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d < a) {
                        b = a;
                        a = d;
                        id = hs(gx + 5, gy + 3, gz + 9 + s);
                    } else if (d < b) {
                        b = d;
                    }
                }
            }
        }
        sai[0] = b - a;
        sai[1] = id;
    }

    private static Mesh esculpe(int semente, int n, boolean bola, int nCortes, int nFuros) {
        UltGl.Sorte dado = new UltGl.Sorte(semente * 7919 + 3);
        double S = semente * 3.7;
        double[][] cortes = new double[nCortes][];
        for (int i = 0; i < nCortes; i++) {
            double y = 1 - 2 * (i + .5) / nCortes, a = i * 2.39996 + dado.d() * .8, q = Math.sqrt(1 - y * y);
            double vx = Math.cos(a) * q + (dado.d() - .5) * .3, vy = y + (dado.d() - .5) * .3, vz = Math.sin(a) * q + (dado.d() - .5) * .3, l = Math.sqrt(vx * vx + vy * vy + vz * vz);
            cortes[i] = new double[] {vx / l, vy / l, vz / l, .72 + .28 * dado.d()};
        }
        double[][] furos = new double[nFuros][];
        for (int i = 0; i < nFuros; i++) {
            double y = dado.d() * 2 - 1, a = dado.d() * 6.283, q = Math.sqrt(1 - y * y);
            double g = bola ? i < 4 ? .24 + .12 * dado.d() : .07 + .11 * dado.d() : i < 3 ? .40 + .18 * dado.d() : .12 + .16 * dado.d() * dado.d() * 1.6;
            furos[i] = new double[] {Math.cos(a) * q, y, Math.sin(a) * q, g};
        }
        double ax = 1, ay = 1, az = 1;
        if (!bola) {
            ax = 1.10 + .10 * dado.d();
            ay = .90 + .08 * dado.d();
            az = .98 - .08 * dado.d();
        }
        int max = 6 * (n + 1) * (n + 1), feitos = 0, o = 0;
        float[] pos = new float[max * 3], cor = new float[max * 4];
        int[] ix = new int[6 * n * n * 6], canto = new int[(n + 1) * (n + 1)];
        Map<Long, Integer> mapa = new HashMap<>();
        double[] g = new double[2], m = new double[2], p = new double[2];
        for (int f = 0; f < 6; f++) {
            for (int i = 0; i <= n; i++) {
                for (int j = 0; j <= n; j++) {
                    double u = Math.tan((i / (double) n * 2 - 1) * Math.PI / 4), v = Math.tan((j / (double) n * 2 - 1) * Math.PI / 4);
                    double x = f == 0 ? 1 : f == 1 ? -1 : f == 5 ? -u : u, y = f < 2 ? v : f == 2 ? 1 : f == 3 ? -1 : v, z = f == 0 ? -u : f == 1 ? u : f == 2 ? -v : f == 3 ? v : f == 4 ? 1 : -1;
                    long chave = ((Math.round(x * 1e4) + 20000) * 40001 + Math.round(y * 1e4) + 20000) * 40001 + Math.round(z * 1e4) + 20000;
                    Integer ja = mapa.get(chave);
                    if (ja != null) {
                        canto[i * (n + 1) + j] = ja;
                        continue;
                    }
                    double l = Math.sqrt(x * x + y * y + z * z);
                    x /= l;
                    y /= l;
                    z /= l;
                    double wx = (rui(x * 2 + S, y * 2, z * 2) - .5) * .5, wy = (rui(x * 2, y * 2 + S, z * 2 + 9) - .5) * .5, wz = (rui(x * 2 + 4, y * 2, z * 2 + S) - .5) * .5, r;
                    if (bola) {
                        r = .985 + .045 * (fb(x * 2.2 + S, y * 2.2, z * 2.2) - .5);
                    } else {
                        // live edges, not knives
                        double s = 0;
                        for (double[] c : cortes) {
                            double k = x * c[0] + y * c[1] + z * c[2];
                            if (k > .15) {
                                s += Math.pow(k / c[3], 26);
                            }
                        }
                        r = Math.min(1.14, Math.pow(s, -1 / 26.0)) * (1 + .26 * (fb(x * 1.6 + S, y * 1.6, z * 1.6) - .5));
                    }
                    double base = r;
                    cel((x + wx) * 1.55 + S, (y + wy) * 1.55, (z + wz) * 1.55, 1, g);
                    cel((x + wx * .5) * 4.1 + S, (y + wy * .5) * 4.1, (z + wz * .5) * 4.1, 2, m);
                    cel(x * 9.5 + S, y * 9.5, z * 9.5 + wx, 3, p);
                    // not every line between two stones opens
                    double fenda = bola ? su(.062, .008, g[0]) * su(.46, .66, rui(x * 2.3 + 3, y * 2.3 + S, z * 2.3) + .08) : su(.115, .02, g[0]) * su(.30, .55, rui(x * 1.7 + 3, y * 1.7 + S, z * 1.7) + .12);
                    r += (g[1] - .5) * (bola ? .045 : .085) * su(0, .10, g[0]) + (m[1] - .5) * (bola ? .042 : .065) * su(0, .10, m[0]) + (p[1] - .5) * .022 * su(0, .14, p[0]);
                    r -= .085 * fenda + .016 * su(.10, 0, m[0]);
                    double cava = 0;
                    for (double[] c : furos) {
                        double d = Math.acos(Math.max(-1, Math.min(1, x * c[0] + y * c[1] + z * c[2]))) / c[3] * (1 + .22 * (rui(x * 6 + S, y * 6, z * 6) - .5)), beira = (bola ? .13 : .085) * c[3];
                        if (d < 1) {
                            r += -(1 - Math.pow(d, 2.6)) * (bola ? .36 : .42) * c[3] + beira;
                            cava = Math.max(cava, 1 - d * d);
                        } else if (d < 1.5) {
                            r += beira * Math.pow(1 - (d - 1) / .5, 2);
                        }
                    }
                    double cam = Math.sin((y * .9 + x * .35 + wy * .6) * 17) * .5 + .5;
                    r += .010 * su(.55, .75, cam) + .018 * (fb(x * 8 + S, y * 8, z * 8) - .5);
                    pos[feitos * 3] = (float) (x * r * ax);
                    pos[feitos * 3 + 1] = (float) (y * r * ay);
                    pos[feitos * 3 + 2] = (float) (z * r * az);
                    cor[feitos * 4] = (float) (fenda * (bola ? .72 : 1));
                    cor[feitos * 4 + 1] = (float) Math.max(0, Math.min(1, .5 + (r - base) * (bola ? 7.5 : 5.5)));
                    cor[feitos * 4 + 2] = (float) (.5 * g[1] + .5 * m[1]);
                    cor[feitos * 4 + 3] = (float) cava;
                    mapa.put(chave, feitos);
                    canto[i * (n + 1) + j] = feitos++;
                }
            }
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    int a = canto[i * (n + 1) + j], b = canto[(i + 1) * (n + 1) + j], c = canto[(i + 1) * (n + 1) + j + 1], d = canto[i * (n + 1) + j + 1];
                    for (int k : new int[] {a, b, c, a, c, d}) {
                        ix[o++] = k;
                    }
                }
            }
        }
        float[] nor = new float[feitos * 3];
        Vector3f a = new Vector3f(), b = new Vector3f(), c = new Vector3f();
        for (int i = 0; i < ix.length; i += 3) {
            a.set(pos[ix[i] * 3], pos[ix[i] * 3 + 1], pos[ix[i] * 3 + 2]);
            b.set(pos[ix[i + 1] * 3], pos[ix[i + 1] * 3 + 1], pos[ix[i + 1] * 3 + 2]);
            c.set(pos[ix[i + 2] * 3], pos[ix[i + 2] * 3 + 1], pos[ix[i + 2] * 3 + 2]).sub(b);
            a.sub(b);
            c.cross(a);
            for (int k = 0; k < 3; k++) {
                nor[ix[i + k] * 3] += c.x;
                nor[ix[i + k] * 3 + 1] += c.y;
                nor[ix[i + k] * 3 + 2] += c.z;
            }
        }
        return new Mesh(ix).data(0, 3, Arrays.copyOf(pos, feitos * 3)).data(1, 3, nor).data(5, 4, Arrays.copyOf(cor, feitos * 4));
    }
}
