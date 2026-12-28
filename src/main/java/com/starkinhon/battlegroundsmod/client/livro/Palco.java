// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.Arrays;

import net.minecraft.util.Mth;

// What lives between a Divine Soul and its page in the Livro das Almas: the light behind it and the fire in pixels born on
// its outline. The effects over the background were turned off (Stark 2026-12-27: "tira os efeitos e deixa só o fundo, e
// as auras"). Times in milliseconds, sizes in the book's units.
public final class Palco {
    public static final int PW = 272, PH = 296;
    // the fire and the light are drawn in cells of 2 x 2
    private static final int FW = PW / 2, FH = PH / 2;

    private final Pincel p;
    private final Tela halo, fogoT;
    private float[] fogo = new float[FW * FH];
    private int daAlma = -1;

    public Palco(Pincel p) {
        this.p = p;
        halo = new Tela("halo", FW, FH);
        fogoT = new Tela("fogo", FW, FH);
    }

    public void fecha() {
        halo.fecha();
        fogoT.fecha();
    }

    // The preview's noise: 0..1 from three whole numbers.
    public static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 982451653;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFFFFFFL) / 4294967296f;
    }

    public static float hash(int x, int y) {
        return hash(x, y, 0);
    }

    private static float ruido(float x, float y, int s) {
        int i = Mth.floor(x), j = Mth.floor(y);
        float u = x - i, v = y - j;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return Mth.lerp(v, Mth.lerp(u, hash(i, j, s), hash(i + 1, j, s)), Mth.lerp(u, hash(i, j + 1, s), hash(i + 1, j + 1, s)));
    }

    // Patches of three sizes, the biggest 20 units wide.
    public static float manchas(float x, float y) {
        return ruido(x / 20, y / 20, 9) * .55f + ruido(x / 9.4f, y / 9.4f, 10) * .3f + ruido(x / 4.7f, y / 4.7f, 11) * .15f;
    }

    // One step of the fire: it climbs, drifts and cools; the cells under the body feed it.
    public void queima(boolean[] corpo, float forca) {
        java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
        float[] n = new float[FW * FH];
        for (int y = 0; y < FH; y++) {
            for (int x = 0; x < FW; x++) {
                int i = y * FW + x;
                float f = 0;
                if (y < FH - 1) {
                    float s = r.nextFloat();
                    int xx = x + (s < .3f ? -1 : s > .72f ? 1 : 0);
                    if (xx >= 0 && xx < FW) {
                        f = fogo[(y + 1) * FW + xx] - r.nextFloat() * .1f;
                    }
                }
                if (corpo != null && corpo[i]) {
                    f = Math.max(f, forca * (.8f + r.nextFloat() * .2f));
                }
                n[i] = Math.max(0, f);
            }
        }
        fogo = n;
    }

    public void apaga() {
        Arrays.fill(fogo, 0);
    }

    public void pintaFogo(int[] r, float x, float y, float a) {
        for (int i = 0; i < fogo.length; i++) {
            float f = fogo[i];
            int c = f > .7f ? r[6] : f > .48f ? r[5] : f > .27f ? r[4] : f > .1f ? r[3] : 0;
            fogoT.p(i % FW, i / FW, c, f > .1f ? 255 : 0);
        }
        p.solta();
        fogoT.tex.upload();
        p.imagem(fogoT.id, x, y, PW, PH, a);
    }

    // Behind the figure, on the page at (x, y). a = how much of it already showed.
    public void veu(Alma s, float x, float y, float t, float a) {
        if (daAlma != s.i()) {
            daAlma = s.i();
            int[] r = s.r();
            for (int j = 0; j < FH; j++) {
                for (int i = 0; i < FW; i++) {
                    float u = (float) Math.hypot((i - FW / 2f) / 62, (j - FH * .5f) / 80);
                    int n = u < .42f ? 3 : u < .66f ? 2 : u < .92f ? 1 : 0;
                    halo.p(i, j, n == 3 ? r[5] : r[4], new int[] {0, 22, 34, 46}[n]);
                }
            }
            p.solta();
            halo.tex.upload();
        }
        p.imagem(halo.id, x, y, PW, PH, a * (.85f + .15f * Mth.sin(t / 620)) * (s.power().id().equals("destruction_god") ? 1 : .6f));
    }
}
