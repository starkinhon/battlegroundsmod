// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

// The sky of the Livro dos Desafios, in the challenger's color: flat bands with their edge broken in pixels, the light behind
// the island and clouds of blocks that move with the camera.
public final class Ceu {
    private static final int W = 240, H = 135;

    private record Nuvem(List<int[]> blocos, float x, float y, float z) {
    }

    private final Pincel p;
    private final Tela tela;
    private final Nuvem[] nuvens = new Nuvem[9];
    private long ultimo = Long.MIN_VALUE;

    public Ceu(Pincel p) {
        this.p = p;
        tela = new Tela("desafios_ceu", W, H);
        for (int s = 0; s < nuvens.length; s++) {
            List<int[]> l = new ArrayList<>();
            boolean[] m = new boolean[16 * 6];
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 16; x++) {
                    m[y * 16 + x] = Palco.hash(x, y, s + 40) * .55f + (1 - Math.hypot((x - 7.5) / 8, (y - 2.4) / 2.6)) * .9 > .52;
                }
            }
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 16; x++) {
                    if (m[y * 16 + x]) {
                        l.add(new int[] {x, y, m[(y + 1) * 16 + x] ? 0 : 1});
                    }
                }
            }
            nuvens[s] = new Nuvem(l, Palco.hash(s, 1, 7), Palco.hash(s, 2, 7), .35f + Palco.hash(s, 3, 7) * .65f);
        }
    }

    public void fecha() {
        tela.fecha();
    }

    // (cx, cy) = where the light is; escuro = how much a boss darkens it.
    public void pinta(int[] c, float w, float h, float cx, float cy, float escuro) {
        long chave = Math.round(escuro * 200) * 31L + Math.round(cx) * 7L + Math.round(cy);
        for (int v : c) {
            chave = chave * 1000003 + v;
        }
        if (chave != ultimo) {
            ultimo = chave;
            int[] f = new int[31];
            for (int k = 0; k < 31; k++) {
                float v = k / 30f * 4.99f + .6f;
                int a = Math.min(6, (int) v);
                f[k] = Pincel.mist(c[a], c[Math.min(6, a + 1)], v - a);
            }
            for (int y = 0; y < H; y++) {
                float base = (.2f + .34f * y / H) * (1 - .62f * escuro), dy = (y - cy * H / h) / 78;
                for (int x = 0; x < W; x++) {
                    float dx = (x - cx * W / w) / 118, l = Math.max(0, 1 - Mth.sqrt(dx * dx + dy * dy));
                    float v = base + l * l * (.62f - .12f * escuro) + ((x * 2 + y * 3 & 3) / 3f - .5f) * .035f;
                    tela.p(x, y, f[(int) (Mth.clamp(v / 1.05f, 0, 1) * 30)], 255);
                }
            }
            p.solta();
            tela.tex.upload();
        }
        p.imagem(tela.id, 0, 0, w, h, 1);
    }

    // perto = the ones in front of the islands. ox, oy = how far the camera walked.
    public void nuvens(int[] c, float w, float h, boolean perto, float t, float ox, float oy, float sx, float volta) {
        for (Nuvem n : nuvens) {
            if (n.z > .72f != perto) {
                continue;
            }
            float b = perto ? 8 : 5, l = 16 * b;
            float X = Mth.positiveModulo(n.x * w * 1.46f - ox * 60 * n.z + t * .006f * n.z - sx * 6 * n.z, w + l * 2) - l;
            float Y = Mth.positiveModulo(n.y * volta - oy * n.z * (perto ? 1.5f : .7f), h + 90) - 60;
            for (int[] q : n.blocos) {
                p.caixa(c[5], X + q[0] * b, Y + q[1] * b * .6f, b, b * .6f, perto ? .16f : .2f);
                if (q[2] == 1) {
                    p.caixa(c[2], X + q[0] * b, Y + (q[1] + 1) * b * .6f, b, 2, .16f);
                }
            }
        }
    }
}
