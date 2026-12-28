// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The soul's crystal turning around the figure (Stark 2026-12-27: "colocar o icon da alma orbitando o corpo"): the item's
// own picture at full size, with thickness and no outline, half of the turn behind the body and half in front.
public final class Cristal {
    private final Pincel p;
    // the crystal's shape in one color: its thickness, and the whole of it when the soul is not yours
    private Pincel.Alvo forma;
    private int daAlma = -1;
    private float ang = .5f, raio = 1;

    public Cristal(Pincel p) {
        this.p = p;
    }

    public void fecha() {
        if (forma != null) {
            forma.apaga();
            forma = null;
        }
        daAlma = -1;
    }

    // puxa: how much the hold is pulling it, 0 to 1. entrou: the absorb started and it goes into the chest.
    public void anda(float d, float puxa, boolean entrou) {
        d = Math.min(60, d);
        ang += d / 1000 * (1.15f + puxa * 7);
        raio += ((entrou ? 0 : 1 - .55f * puxa) - raio) * (1 - (float) Math.exp(-d / (entrou ? 110 : 220)));
    }

    private void prepara(Alma s) {
        if (forma == null) {
            forma = p.novo(64, 64);
        }
        if (daAlma != s.i()) {
            daAlma = s.i();
            p.pinta(forma, () -> {
                p.imagem(s.cristal(), 0, 0, 64, 64, 1);
                p.chapa(Pincel.BRANCO, 64, 64);
            });
        }
    }

    // One turned crystal: n layers of its side, then the face. l and h = width as seen and height, e = thickness as seen.
    public void desenha(Alma s, float x, float y, float l, float h, float e, int n, int lado, boolean face) {
        prepara(s);
        x = Math.round(x * p.S) / (float) p.S - l / 2;
        y = Math.round(y * p.S) / (float) p.S - h / 2;
        for (int k = 0; k < n; k++) {
            p.alvo(forma, 0, 0, 64, 64, x + e * (k / (float) n - .5f), y, l, h, lado, 1);
        }
        if (face) {
            ResourceLocation t = s.cristal();
            Minecraft.getInstance().getTextureManager().getTexture(t).setFilter(true, false);
            p.imagem(t, x + e * .5f, y, l, h, 1);
        } else {
            p.alvo(forma, 0, 0, 64, 64, x + e * .5f, y, l, h, lado, 1);
        }
    }

    private float[] onde(float atras, float cx, float cy, float R) {
        float a = ang - atras, z = Mth.sin(a);
        return new float[] {cx + Mth.cos(a) * 102 * R, cy + (z * 17 - Mth.cos(a) * 20) * R, z};
    }

    // In orbit around (cx, cy). ent = how much of it already came in. Only draws when it is on the side asked for.
    public void orbita(Alma s, float cx, float cy, float ent, boolean frente, boolean minha, float t) {
        float R = raio * ent;
        float[] q = onde(0, cx, cy, R);
        if (R < .05f || q[2] >= 0 != frente) {
            return;
        }
        int[] r = s.r();
        if (s.divina() && minha) {
            for (int k = 1; k < 16; k++) {
                float[] v = onde(k * .05f + .12f, cx, cy, R);
                int z = k < 6 ? 3 : k < 11 ? 2 : 1;
                p.caixa(k % 3 != 0 ? r[5] : r[6], v[0] + Palco.hash(k, 61) * 8 - 4, v[1] + Palco.hash(k, 62) * 14 - 7, z, z, (1 - k / 16f) * (frente ? 1 : .7f));
            }
        }
        float h = 16 / 3f * (s.divina() ? 8.6f : 7.4f) * (1 + q[2] * .17f) * Math.min(1, R * 1.6f), w = Mth.sin(t / 760) * .85f, l = Mth.cos(w) * h, e = Mth.sin(w) * h / 16;
        desenha(s, q[0], q[1], l, h, e, 6, minha ? r[1] : r[3], minha);
        if (!frente && minha) {
            p.alvo(forma, 0, 0, 64, 64, Math.round(q[0] * p.S) / (float) p.S - l / 2 + e * .5f, Math.round(q[1] * p.S) / (float) p.S - h / 2, l, h, r[1], .28f);
        }
    }
}
