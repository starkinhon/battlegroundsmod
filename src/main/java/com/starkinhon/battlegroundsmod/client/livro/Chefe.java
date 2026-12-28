// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;

// A boss of the Livro dos Desafios in front of the player (Stark 2026-12-27: "Caralho..."): the fire of pixels on the figure,
// the flames around its island, pieces of the island in the air, lightning and the hit of its arrival. Times in ms, sizes in
// the book's units.
public final class Chefe {
    private static final float TAU = Mth.TWO_PI;
    private static final int AW = 170, AH = 236, AP = 208, BRANCO = Pincel.BRANCO;
    // The aura's cells for each pixel of the skin.
    private static final float CEL = 3.84f;
    // How the aura looks: a fire (hot, light inside) unless it is here. sombra = dark, only its edge lit; energia = smooth,
    // straight up.
    private static final Map<String, String> JEITO = Map.of("jinwoo", "sombra", "barbanegra", "sombra", "kokushibo", "sombra", "shigaraki", "sombra",
            "makima", "energia", "gojo", "energia", "aizen", "energia", "pain", "energia");
    private static final float[] TAB = new float[4096];

    static {
        for (int i = 0; i < 4096; i++) {
            TAB[i] = Palco.hash(i & 63, i >> 6, 77);
        }
    }

    private final Pincel p;
    private final Tela aura, contorno;
    private String ultA = "", ultC = "";
    // the clock, how present the boss is (0 to 1), the time since it arrived (-1 = not yet) and the colors of the screen
    public float t, cf, bt = -1;
    public int[] c;

    public Chefe(Pincel p) {
        this.p = p;
        aura = new Tela("chefe_aura", AW, AH);
        contorno = new Tela("chefe_contorno", Ilhas.LG, Ilhas.LH);
    }

    public void fecha() {
        aura.fecha();
        contorno.fecha();
    }

    // Noise from 0 to 1, smooth, repeating every 64.
    public static float ruido(float x, float y) {
        int a = Mth.floor(x), b = Mth.floor(y);
        float u = x - a, v = y - b;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        int i = a & 63, j = a + 1 & 63, k = (b & 63) << 6, l = (b + 1 & 63) << 6;
        return Mth.lerp(v, Mth.lerp(u, TAB[i | k], TAB[j | k]), Mth.lerp(u, TAB[i | l], TAB[j | l]));
    }

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    private static float sai(float v) {
        v = 1 - lim(v);
        return 1 - v * v * v;
    }

    private static float sin(double v) {
        return (float) Math.sin(v);
    }

    private static float cos(double v) {
        return (float) Math.cos(v);
    }

    // 1 at the moment it arrives, gone in a blink.
    public float estouro() {
        return bt < 0 ? 0 : (float) Math.exp(-bt / 260);
    }

    // Fire moves at 20 frames a second, like an animated texture.
    public float batida() {
        return Mth.floor(t / 50) * 50;
    }

    // Who paints the figure standing at (X, Y), esc units for each pixel of the skin.
    public interface Corpo {
        void pinta(float X, float Y, float esc);
    }

    // The fire on the figure standing at (X, Y), esc units for each pixel of the skin. f = how strong; preso = locked.
    public void aura(String id, Corpo corpo, float X, float Y, float esc, float f, boolean preso) {
        float q = batida();
        String chave = id + "|" + q + "|" + Math.round(f * 40) + "|" + c[4];
        if (!chave.equals(ultA)) {
            ultA = chave;
            pintaAura(JEITO.get(id), corpo, q, (4.4f + 3.4f * estouro()) * f, preso);
        }
        float z = esc / CEL;
        p.imagem(aura.id, X - AW / 2f * z, Y - AP * z, AW * z, AH * z, lim(f * 1.4f) * (preso ? .7f : 1));
    }

    private void pintaAura(String jeito, Corpo corpo, float q, float alt, boolean preso) {
        boolean[] m = p.molde(AW, AH, () -> corpo.pinta(AW / 2f, AP, CEL));
        byte[] n = new byte[AW * AH];
        for (int j = 0; j < 17; j++) {
            float s = 1.3f - .55f * j / 17, meio = AW / 2f + sin(q / 190 + j * .55) * j * .28f, pe = AP - j * alt + 3;
            int[] de = new int[AW];
            for (int x = 0; x < AW; x++) {
                int v = Math.round((x - meio) / s + AW / 2f);
                de[x] = v >= 0 && v < AW ? v : -1;
            }
            for (int y = 0; y < AH; y++) {
                int l = Math.round((y - pe) / 1.05f + AP);
                if (l < 0 || l >= AH) {
                    continue;
                }
                for (int x = 0; x < AW; x++) {
                    if (de[x] >= 0 && m[l * AW + de[x]]) {
                        n[y * AW + x]++;
                    }
                }
            }
        }
        float[] a = new float[18];
        for (int i = 0; i < 18; i++) {
            a[i] = 1 - (float) Math.pow(.85, i);
        }
        boolean en = "energia".equals(jeito), so = "sombra".equals(jeito);
        int[] C = preso ? new int[] {c[2], c[3], c[3], c[4]} : so ? new int[] {c[5], c[3], c[1], Pincel.mist(c[0], 0, .4f)}
                : new int[] {c[3], c[4], c[5], Pincel.mist(c[6], BRANCO, .45f)};
        float fx = en ? 3.2f : 8, fy = en ? 46 : 15, l3 = so ? .34f : .74f, l2 = so ? .2f : .42f, l1 = so ? .11f : .2f, vn = so ? .07f : en ? .2f : .11f;
        for (int y = 0; y < AH; y++) {
            for (int x = 0; x < AW; x++) {
                int o = n[y * AW + x], k = -1;
                if (o > 0) {
                    float r = ruido(x / fx, (y + q * vn) / fy) * .62f + ruido(x / 3.6f + 9, (y + q * vn * 1.5f) / (en ? 22 : 7)) * .38f, v = a[o] * 1.32f - r * .98f;
                    k = v > l3 ? 3 : v > l2 ? 2 : v > l1 ? 1 : v > .05f ? 0 : -1;
                }
                aura.p(x, y, k < 0 ? 0 : C[k], k < 0 ? 0 : k == 0 ? 190 : 255);
            }
        }
        p.solta();
        aura.tex.upload();
    }

    // The flames around the island drawn at (x, y): they follow its shape, longer upwards.
    public void contorno(String id, Ilhas.Ilha I, float x, float y, float k, float f) {
        if (f <= .02f || I.borda() == null) {
            return;
        }
        float q = Mth.floor(batida() / 100) * 100, g = Math.round(f * 12) / 12f, ex = Math.round(estouro() * 8) / 8f;
        String chave = id + "|" + q + "|" + g + "|" + ex + "|" + c[4];
        if (!chave.equals(ultC)) {
            ultC = chave;
            contorno.px.fillRect(0, 0, Ilhas.LG, Ilhas.LH, 0);
            float L = 30 * g * (1 + .45f * ex);
            int b = Pincel.mist(c[6], BRANCO, .7f);
            Ilhas.Borda B = I.borda();
            for (int j = 0; j < B.p().length; j++) {
                float r = B.r()[j], a = B.a()[j];
                int cor = b, al = 255;
                if (r >= 2.3f) {
                    float s = (1 - (r - 2) / L) * 1.05f;
                    if (s <= .06f) {
                        continue;
                    }
                    float v = s - (ruido(a * 2, q / 900) * .6f + ruido(a * 6, r / 16 - q / 700) * .4f) * .75f;
                    if (v <= .06f) {
                        continue;
                    }
                    cor = v > .45f ? c[5] : v > .24f ? c[4] : c[3];
                    al = v > .24f ? 255 : 170;
                }
                contorno.p(B.p()[j] % Ilhas.LG, B.p()[j] / Ilhas.LG, cor, al);
            }
            p.solta();
            contorno.tex.upload();
        }
        float z = k / 1.22f;
        p.imagem(contorno.id, x - Ilhas.FX * .88f * k / 3 - Ilhas.CM * z, y - Ilhas.FY * .88f * k / 3 - Ilhas.CM * z, Ilhas.LG * z, Ilhas.LH * z, lim(f * 1.5f));
    }

    // ---------------------------------------------------------------- pieces of the island, in its own colors

    // A little block seen from above its corner, s from 1 to 3: runs of {x, y, width, 0 edge 1 top 2 left 3 right}.
    private static final int[][][] CUBO = new int[4][][];

    private static int[][] cubo(int s) {
        if (CUBO[s] != null) {
            return CUBO[s];
        }
        int W = s * 4 + 2, H = s * 4 + 3, w = s * 2, cx = w + 1;
        int[] g = new int[W * H];
        java.util.Arrays.fill(g, -1);
        int[][] lado = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {0, 0}};
        for (int[] o : lado) {
            for (int u = -w; u < w; u++) {
                int m = (u < 0 ? -u - 1 : u) / 2, X = cx + u + o[0];
                for (int y = m; y < s * 4 - m; y++) {
                    int Y = 1 + y + o[1];
                    if (X >= 0 && X < W && Y >= 0 && Y < H) {
                        g[Y * W + X] = o[0] != 0 || o[1] != 0 ? 0 : y < w - m ? 1 : u < 0 ? 2 : 3;
                    }
                }
            }
        }
        List<int[]> l = new java.util.ArrayList<>();
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W;) {
                int v = g[y * W + x], x0 = x;
                while (x < W && g[y * W + x] == v) {
                    x++;
                }
                if (v >= 0) {
                    l.add(new int[] {x0, y, x - x0, v});
                }
            }
        }
        return CUBO[s] = l.toArray(int[][]::new);
    }

    // frente = the ones in front of the figure, which leave its middle free. luta = the VS is on.
    public void pedacos(Ilhas.Ilha I, float x, float y, float k, float f, boolean frente, boolean luta) {
        for (int j = 0; j < 20; j++) {
            float an = j / 20f * TAU + Palco.hash(j, 3) * .5f + t / (5200 + Palco.hash(j, 4) * 2600), z = sin(an);
            if (z > 0 != frente) {
                continue;
            }
            float R = (96 + Palco.hash(j, 5) * 40) * k, X = x + cos(an) * R;
            float Y = y + z * R * .3f - (12 + Palco.hash(j, 7) * 80) * k * sai(f) + sin(t / 800 + j) * 3 + (1 - f) * 30;
            if (frente && Math.abs(X - x) < (luta ? 70 : 34) * k) {
                continue;
            }
            int s = 1 + (int) (Palco.hash(j, 6) * 3), b = I.cores()[j % I.cores().length];
            int[] C = {Pincel.mist(b, 0, .72f), Pincel.mist(b, BRANCO, .32f), b, Pincel.mist(b, 0, .38f)};
            int x0 = Math.round(X - s * 2 - 1), y0 = Math.round(Y - s * 2 - 1.5f);
            for (int[] r : cubo(s)) {
                p.solto(C[r[3]], x0 + r[0], y0 + r[1], r[2], 1, lim(f * 2));
            }
        }
    }

    public void raios(float x, float y, float k, float f) {
        for (int q = 0; q < 2; q++) {
            float per = 720 + q * 410, e = t % per;
            int n = Mth.floor(t / per);
            if (e > 130 && estouro() < .3f) {
                continue;
            }
            int lado = Palco.hash(n, q, 21) > .5f ? 1 : -1, m = Mth.floor(e / 45);
            float X = x + lado * (16 + Palco.hash(n, q, 22) * 14) * k, Y = y - (20 + Palco.hash(n, q, 23) * 80) * k;
            for (int j = 0; j < 7; j++) {
                float nx = X + lado * (2 + Palco.hash(n * 7 + j, m, 24) * 8) * k, ny = Y + (Palco.hash(n * 7 + j, m, 25) - .6f) * 17 * k;
                risco(X, Y, nx, ny, c[5], 3, .5f * f);
                risco(X, Y, nx, ny, BRANCO, 1, f);
                X = nx;
                Y = ny;
            }
        }
    }

    // A line of pixels, w thick.
    void risco(float x0, float y0, float x1, float y1, int cor, int w, float a) {
        int n = Math.max(1, Mth.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
        for (int u = 0; u < n; u++) {
            p.caixa(cor, Mth.lerp(u / (float) n, x0, x1) - w / 2, Mth.lerp(u / (float) n, y0, y1) - w / 2, w, w, a);
        }
    }

    // The wave on the ground when it arrives.
    public void chegada(float x, float y, float k) {
        if (bt < 0 || bt > 620) {
            return;
        }
        for (int w = 0; w < 2; w++) {
            float q = lim(bt / 620 * 1.25f - w * .22f);
            if (q <= 0 || q >= 1) {
                continue;
            }
            float R = (14 + sai(q) * 140) * k;
            int n = Math.round(R * 2.2f);
            for (int j = 0; j < n; j++) {
                float an = j / (float) n * TAU;
                p.caixa(w == 1 ? c[5] : BRANCO, x + cos(an) * R, y + sin(an) * R * .42f, 3 * (1 - q) + 1, 2 * (1 - q) + 1, 1 - q);
            }
        }
    }

    private static final int[][] COROA = {{0, 0, 1, 5}, {3, 0, 1, 5}, {6, 0, 1, 5}, {1, 2, 2, 3}, {4, 2, 2, 3}};

    public static void coroa(Pincel p, float x, float y, int cor, float a) {
        for (int[] q : COROA) {
            p.caixa(cor, x + q[0], y + q[1], q[2], q[3], a);
        }
    }
}
