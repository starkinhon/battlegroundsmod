// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.PAPEL;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.Mth;

// "Descobrindo página" (Stark 2026-12-27): the first time the Livro das Almas opens after a soul is won, its pages come
// covered in mist with only the figure's shape; the crystal comes down in a spiral, dives into the chest and the wave that
// leaves it uncovers everything. A Divine Soul takes longer and hits harder. Times in milliseconds.
public final class Descoberta {
    private static final int PW = Palco.PW, PH = Palco.PH, CX = 320, PY = 36, GX = 320, GY = 180;
    private static final float TAU = Mth.TWO_PI;

    private final Pincel p;
    private final Map<Integer, Tela> capas = new HashMap<>();
    private Tela furo, borda;
    private float[] longe;
    private Pincel.Alvo inteira;

    public Descoberta(Pincel p) {
        this.p = p;
    }

    // When the crystal hits the chest and when it is over.
    public static float bate(boolean dv) {
        return dv ? 1700 : 1150;
    }

    public static float fim(boolean dv) {
        return dv ? 3500 : 2500;
    }

    // How far the wave went: under 0 not yet, 1.1 = everything uncovered.
    public static float onda(float des, boolean dv) {
        float t = (des - bate(dv)) / (dv ? 1500 : 1050);
        return t <= 0 ? -1 : (t * .35f + .65f * t * t * (3 - 2 * t)) * 1.12f;
    }

    public void fecha() {
        capas.values().forEach(Tela::fecha);
        capas.clear();
        for (Tela t : new Tela[] {furo, borda}) {
            if (t != null) {
                t.fecha();
            }
        }
        furo = borda = null;
        soltaAlvo();
    }

    public void soltaAlvo() {
        if (inteira != null) {
            inteira.apaga();
            inteira = null;
        }
    }

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    private static float sai(float t) {
        t = 1 - lim(t);
        return 1 - t * t * t;
    }

    private static float entra(float t) {
        t = lim(t);
        return t * t * t;
    }

    private static float vai(float t) {
        t = lim(t);
        return t * t * (3 - 2 * t);
    }

    private static float hash(int x, int y) {
        return Palco.hash(x, y);
    }

    // ---------------------------------------------------------------- the cover

    // Mist in flat shades of the soul's color, one picture for both pages.
    private Tela nevoa(Alma s) {
        return capas.computeIfAbsent(s.i(), i -> {
            int[] r = s.r();
            int[] tom = s.divina() ? new int[] {r[0], mist(r[0], r[1], .6f), r[1], mist(r[1], r[2], .7f)}
                    : new int[] {r[1], mist(r[1], r[2], .6f), r[2], mist(r[2], r[3], .6f)};
            Tela t = new Tela("capa" + i, PW, PH / 2);
            for (int y = 0; y < PH / 2; y++) {
                for (int x = 0; x < PW; x++) {
                    float X = x * 2, Y = y * 2, v = Palco.manchas((X * .42f + Y * .1f) / 1.6f, Y * .55f / 1.6f) * .75f
                            + Palco.manchas(X * 1.05f / 1.6f, (Y * 1.3f + 90) / 1.6f) * .25f;
                    t.p(x, y, tom[v < .42f ? 0 : v < .5f ? 1 : v < .58f ? 2 : 3], 255);
                }
            }
            p.solta();
            t.tex.upload();
            return t;
        });
    }

    public void pagina(Alma s, float x, float y, boolean direita) {
        float u = direita ? .5f : 0;
        p.imagem(nevoa(s).id, x, y, PW, PH, u, 0, u + .5f, 1, BRANCO, 1);
        for (float[] q : new float[][] {{16, .05f}, {10, .07f}, {6, .1f}, {3, .16f}}) {
            p.caixa(Pincel.TINTA, direita ? x : x + PW - q[0], y, q[0], PH, q[1]);
        }
        if (direita) {
            int[] r = s.r();
            boolean dv = s.divina();
            float k = dv ? 14 : 12;
            p.titulo("???", x + (PW - p.larg("???", k, true)) / 2, y + PH / 2f - 3.5f * p.passo(k), k, r[dv ? 4 : 3], r[dv ? 5 : 4], r[0], -1, 1);
        }
    }

    // What r paints over the book, without the part the wave already uncovered; its front burns white.
    public void abre(Alma s, float f, Runnable r) {
        if (furo == null) {
            furo = new Tela("furo", GX, GY);
            borda = new Tela("borda", GX, GY);
            longe = new float[GX * GY];
            for (int i = 0; i < longe.length; i++) {
                int X = i % GX * 2, Y = i / GX * 2;
                boolean dentro = X >= CX - PW && X < CX + PW && Y >= PY - 14 && Y < PY + PH + 2;
                longe[i] = dentro ? (float) Math.hypot(X - CX + PW / 2f, (Y - PY - 150) * 1.15f) / 470 * .82f + Palco.manchas(X, Y) * .3f - .09f : Float.MAX_VALUE;
            }
        }
        if (inteira == null) {
            inteira = p.novo(640, 360);
        }
        for (int i = 0; i < longe.length; i++) {
            float d = f - longe[i];
            int x = i % GX, y = i / GX, c = d < 0 ? 0 : d < .018f ? BRANCO : d < .045f ? s.r()[6] : d < .075f ? s.r()[5] : 0;
            furo.p(x, y, BRANCO, d < 0 ? 255 : 1);
            borda.p(x, y, c, c != 0 && y * 2 >= PY && y * 2 < PY + PH ? 255 : 0);
        }
        p.solta();
        furo.tex.upload();
        borda.tex.upload();
        p.pinta(inteira, () -> {
            r.run();
            p.recorta(furo.id, 640, 360);
        });
        p.alvo(inteira, 0, 0, 640, 360, 0, 0, 640, 360, BRANCO, 1);
        p.imagem(borda.id, 0, 0, 640, 360, 1);
    }

    // ---------------------------------------------------------------- the crystal, the hit and the words

    private void ponto(int c, float x, float y, float z, float a) {
        p.caixa(c, x, y, z, z, a);
    }

    // Where the crystal is, u from 0 to 1: down from the top in a spiral, a breath over the chest and in.
    private static float[] desce(float u, float cx, float cy) {
        float e = vai(u / .82f), w = -Mth.HALF_PI + e * TAU * 1.5f, f = entra((u - .82f) / .18f);
        float R = (1 - e) * 150 + 34 * (1 - f) * (1 - Math.max(0, 1 - u * 5));
        return new float[] {Mth.lerp(vai(u * 1.5f), CX, cx) + Mth.cos(w) * R * (1 - f), Mth.lerp(f, Mth.lerp(sai(u * 1.4f), -40, cy - 52), cy) + Mth.sin(w) * R * .42f * (1 - f)};
    }

    public void brilho(Alma s, Cristal cristal, float des, float t, float y, String texto) {
        int[] r = s.r();
        boolean dv = s.divina();
        float bate = bate(dv), x = CX - PW, cx = x + PW / 2f, cy = y + 150;
        if (des < bate) {
            float u = des / bate;
            for (int k = 1; k < 46; k++) {
                float v = u - k * .0065f;
                if (v <= 0) {
                    break;
                }
                float[] q = desce(v, cx, cy);
                ponto(k % 3 != 0 ? r[5] : r[6], q[0] + hash(k, 71) * 14 - 7, q[1] + hash(k, 72) * 18 - 9, k < 10 ? 4 : k < 24 ? 3 : 2, (1 - k / 46f) * .95f);
            }
            for (int k = 0; k < (dv ? 90 : 50) * u; k++) {
                float v = (t / (700 - hash(k, 5) * 260) + hash(k, 6)) % 1, a = hash(k, 7) * TAU + v * 1.8f, R = (1 - v * v) * (80 + hash(k, 8) * 110);
                ponto(k % 3 != 0 ? r[5] : PAPEL, cx + Mth.cos(a) * R, cy + Mth.sin(a) * R * .85f, v > .5f ? 2 : 3, lim(v * 4) * u);
            }
            float[] q = desce(u, cx, cy);
            float w = des / (230 - u * 110), h = (dv ? 77 : 58.5f) * (1 + .12f * Mth.sin(des / 160)) * (1 - .55f * entra((u - .86f) / .14f));
            cristal.desenha(s, q[0], q[1], Math.max(.06f, Math.abs(Mth.cos(w))) * h, h, Mth.sin(w) * h * .09f, 7, r[1], true);
            return;
        }
        float b = des - bate, luz = (float) Math.exp(-b / (dv ? 170 : 110));
        if (luz > .02f) {
            p.solto(PAPEL, x, y, dv ? PW * 2 : PW, PH, luz * (dv ? .95f : .7f));
        }
        for (int n = 0; n < (dv ? 3 : 2); n++) {
            float u = sai((b / 900 - n * .12f) / .8f), R = u * (dv ? 420 : 300);
            for (int k = 0; u > 0 && u < 1 && k < 220; k++) {
                float a = k / 220f * TAU;
                ponto(n % 2 == 1 ? r[6] : PAPEL, cx + Mth.cos(a) * R, cy + Mth.sin(a) * R * .8f, Mth.ceil((1 - u) * (dv ? 6 : 4)), 1 - u);
            }
        }
        for (int k = 0; k < (dv ? 160 : 80); k++) {
            float u = b / (700 + hash(k, 73) * 900);
            if (u < 1) {
                float a = hash(k, 9) * TAU, R = sai(u) * (70 + hash(k, 10) * (dv ? 420 : 290));
                ponto(k % 3 != 0 ? r[5 + k % 2] : PAPEL, cx + Mth.cos(a) * R, cy + Mth.sin(a) * R * .75f + u * u * 46, Mth.ceil((1 - u) * (dv ? 5 : 4)), 1);
            }
        }
        float e = sai((b - 220) / 200), a = e * (1 - entra((des - fim(dv) + 300) / 300));
        if (b > 220 && a > 0) {
            p.ps.pushPose();
            p.ps.translate(cx, y + 228, 0);
            p.ps.scale(Mth.lerp(e, 1.8f, 1), Mth.lerp(e, 1.8f, 1), 1);
            p.titulo(texto, -p.larg(texto, 9, true) / 2, -3.5f * p.passo(9), 9, r[4], r[5], r[0], PAPEL, a);
            p.ps.popPose();
        }
    }
}
