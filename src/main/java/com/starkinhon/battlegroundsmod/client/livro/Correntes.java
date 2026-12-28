// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

// The chains of a locked boss in the Livro dos Desafios, and the scene of one that just opened (Stark 2026-12-27): they pull
// tight, light leaks from the padlock, everything stops for an instant and it all blows up, showing who was under the
// shadow. Times in ms.
public final class Correntes {
    // When the padlock breaks and when the scene ends.
    public static final float QUEBRA = 1550, FIM = 3500;
    private static final float TAU = Mth.TWO_PI;
    private static final int BRANCO = Pincel.BRANCO, TINTA = 0x0C0A12, PAPEL = Pincel.PAPEL, OURO = 0xD6AA4E, OURO2 = 0x805C22;
    // An empty gray for whatever is locked.
    public static final int[] CINZA = Alma.rampa(228, .12f);

    private final Pincel p;
    private final Chefe chefe;
    // des = time of the scene (-1 = none), nega = how much the chains still shake after a click on a locked boss
    public float t, des = -1, nega;
    // the seven colors of who is being let go
    public int[] c = CINZA;

    public Correntes(Pincel p, Chefe chefe) {
        this.p = p;
        this.chefe = chefe;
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

    private static float h(int x, int y, int s) {
        return Palco.hash(x, y, s);
    }

    // It vanishes an instant before the end: everything stops, and then it breaks.
    public float tensao() {
        return des < 0 ? nega * .55f : des > QUEBRA - 130 ? 0 : lim((des - 550) / 850);
    }

    public float brasa() {
        return des < 0 || des > QUEBRA ? 0 : lim((des - 550) / 900);
    }

    // The locked gray warming up to the soul's color.
    public int quente(int cor, float v) {
        return Pincel.mist(cor, c[5], v);
    }

    // The shadow over the island falls in blocks, from the middle out. s = the island's scale.
    public void casca(Ilhas.Ilha I, float x, float y, float s) {
        float e = (des - QUEBRA) / 620;
        if (e < 0 || e >= 1) {
            return;
        }
        float R = sai(e) * 620 - 40, k = s / 3;
        int B = 15;
        List<Pincel.Ponta> l = new ArrayList<>();
        for (int v = 0; v < Ilhas.H; v += B) {
            for (int u = 0; u < Ilhas.W; u += B) {
                float d = (float) Math.hypot(u + 7.5 - Ilhas.FX, (v + 7.5 - Ilhas.FY + 90) * 1.15) + h(u, v, 31) * 90 - R;
                if (d <= 0) {
                    continue;
                }
                int cor = d < 40 ? Pincel.mist(c[6], BRANCO, .7f) : d < 95 ? Pincel.mist(CINZA[1], c[5], .8f) : CINZA[1];
                bloco(l, x, y, k, u, v, B, Pincel.clara(cor, 1));
            }
        }
        p.feitas(I.forma(), l);
    }

    private static void bloco(List<Pincel.Ponta> l, float x, float y, float k, int u, int v, int B, int cor) {
        float x0 = x + (u - Ilhas.FX) * k, y0 = y + (v - Ilhas.FY) * k, x1 = x0 + B * k, y1 = y0 + B * k;
        float u0 = u / (float) Ilhas.W, v0 = v / (float) Ilhas.H, u1 = (u + B) / (float) Ilhas.W, v1 = (v + B) / (float) Ilhas.H;
        l.add(new Pincel.Ponta(x0, y0, u0, v0, cor));
        l.add(new Pincel.Ponta(x0, y1, u0, v1, cor));
        l.add(new Pincel.Ponta(x1, y1, u1, v1, cor));
        l.add(new Pincel.Ponta(x1, y0, u1, v0, cor));
    }

    // Light leaking from the padlock, in cracks of pixels.
    public void fendas(float x, float y, float k) {
        float b = brasa();
        if (b <= 0) {
            return;
        }
        for (int q = 0; q < 11; q++) {
            float at = lim((b - h(q, 1, 41) * .35f) / .65f);
            if (at <= 0) {
                continue;
            }
            float X = x, Y = y, an0 = q / 11f * TAU + h(q, 2, 41) * .5f;
            int n = Mth.ceil(at * (5 + h(q, 3, 41) * 5));
            for (int j = 0; j < n; j++) {
                float an = an0 + (h(q, j, 42) - .5f) * 2, L = (4 + h(q, j, 43) * 5) * k, nx = X + cos(an) * L, ny = Y + sin(an) * L * 1.1f;
                int m = Mth.ceil(L), w = j < 2 ? 2 : 1;
                for (int u = 0; u < m; u++) {
                    float px = Mth.lerp(u / (float) m, X, nx), py = Mth.lerp(u / (float) m, Y, ny);
                    p.caixa(c[4], px - 1, py - 1, w + 2, w + 2, .55f);
                    p.caixa(j < n - 1 ? Pincel.mist(c[6], BRANCO, .8f) : c[5], px, py, w, w);
                }
                X = nx;
                Y = ny;
            }
        }
    }

    // Sparks pulled into the padlock while it holds.
    public void sugada(float x, float y, float k) {
        float b = des < 0 ? 0 : tensao();
        for (int j = 0; j < 46 * b; j++) {
            float q = (t / (700 - h(j, 1, 51) * 300) + h(j, 2, 51)) % 1, a = h(j, 3, 51) * TAU, R = (1 - q * q) * (60 + h(j, 4, 51) * 60) * k;
            int w = j % 4 != 0 ? 1 : 2;
            p.caixa(j % 3 != 0 ? c[5] : BRANCO, x + cos(a) * R, y + sin(a) * R * .8f, w, w, lim(q * 3));
        }
    }

    private void elo(float x, float y, boolean grande, float v, float a) {
        if (grande) {
            p.caixa(TINTA, x - 4, y - 3, 8, 6, a);
            p.caixa(quente(CINZA[5], v), x - 3, y - 2, 6, 4, a);
            p.caixa(quente(CINZA[2], v * .6f), x - 1, y - 1, 2, 2, a);
        } else {
            p.caixa(TINTA, x - 2, y - 2, 4, 5, a);
            p.caixa(quente(CINZA[4], v), x - 1, y - 1, 2, 3, a);
        }
    }

    // parte: 0 whole, -1 its left half, 1 its right half. abre = how much the shackle went up.
    private void cadeado(float X, float Y, int abre, int parte, float a) {
        int[][] q = {{TINTA, 2, -9 - abre, 14, 12}, {OURO, 3, -8 - abre, 12, 10}, {TINTA, 6, -5 - abre, 6, 8}, {TINTA, 12, -1, abre > 0 ? 4 : 0, 2},
                {TINTA, -1, -1, 20, 17}, {OURO, 0, 0, 18, 15}, {OURO2, 1, 2, 16, 12}, {OURO, 2, 3, 14, 10}, {TINTA, 8, 5, 2, 5}, {PAPEL, 1, 1, 3, 1}};
        for (int[] b : q) {
            int l = parte > 0 ? Math.max(b[1], 9) : b[1], r = parte < 0 ? Math.min(b[1] + b[3], 9) : b[1] + b[3];
            p.caixa(b[0], X + l, Y + b[2], Math.max(0, r - l), b[4], a);
        }
    }

    // The two chains across the figure and the padlock on them; in the scene, the pull, the break and the pieces falling.
    public void pinta(float x, float y, float k, boolean cena) {
        float T = tensao(), v = cena ? brasa() : 0, q = cena ? des - QUEBRA : -1;
        if (q < 0) {
            for (int s = 1; s > -2; s -= 2) {
                for (int j = 0; j <= 24; j++) {
                    float e = j / 24f, tr = sin(t * .09 + j * 1.9 + s) * T * 2.4f;
                    float X = x + Mth.lerp(e, -58, 58) * s * k;
                    float Y = y + Mth.lerp(e, -42, 38) * k + sin(e * Math.PI) * 7 * (1 - (cena ? lim(des / 600) : 0)) + sin(t / 700 + j * .5) * .7f * (1 - T) + tr;
                    elo(X, Y, j % 2 == 0, v * lim(1.5f - Math.abs(e - .5f) * 2.4f), 1);
                }
            }
            float b = T * 1.6f;
            cadeado(Math.round(x - 9 + sin(t * .13) * b), Math.round(y - 4 + cos(t * .17) * b), cena && des > QUEBRA - 240 ? 5 : 0, 0, 1);
            return;
        }
        if (q > 1300) {
            return;
        }
        float g = q / 1000, al = lim((1300 - q) / 350);
        for (int s = 1; s > -2; s -= 2) {
            for (int j = 0; j <= 24; j++) {
                float e = j / 24f, ox = Mth.lerp(e, -58, 58) * s * k, oy = Mth.lerp(e, -42, 38) * k, z = h(j, s + 2, 61), d = (float) Math.hypot(ox, oy) + 6;
                float vx = ox / d * (150 + z * 190) + (z - .5f) * 90, vy = oy / d * (120 + z * 120) - 95 - h(j, s + 2, 62) * 120;
                elo(x + ox + vx * g, y + oy + vy * g + 290 * g * g, ((int) (q / 70) + j) % 2 == 0, lim(1 - q / 500), al);
            }
        }
        for (int l = -1; l < 2; l += 2) {
            cadeado(Math.round(x - 9 + l * (8 + 75 * g)), Math.round(y - 4 - 70 * g + 300 * g * g), 5, l, al);
        }
    }
}
