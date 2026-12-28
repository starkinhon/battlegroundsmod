// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.PAPEL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// "Suas almas" (Stark 2026-12-27), the last page of the Livro das Almas: every soul the player has, from any universe,
// standing like in a class photo. Divine Souls on the left page, SubAlmas on the right one. The figures are painted once
// and stamped.
public final class Turma {
    public record Lugar(int i, float x, float y, float larg) {
    }

    // One page: size of the figures, rows, height of a row and where each one stands (the middle of its feet).
    public record Pagina(float esc, int filas, float alto, List<Lugar> lugares) {
        public Lugar de(int i) {
            return lugares.stream().filter(l -> l.i == i).findFirst().orElse(null);
        }
    }

    private static final int PW = Palco.PW, PH = Palco.PH;

    private final Pincel p;
    private final Map<Integer, Pincel.Alvo> minis = new HashMap<>();
    private final Map<Integer, Float> pulo = new HashMap<>();
    private String chave = "";
    private Pagina divinas, subs;

    public Turma(Pincel p) {
        this.p = p;
    }

    public void fecha() {
        minis.values().forEach(Pincel.Alvo::apaga);
        minis.clear();
        chave = "";
    }

    // The souls of each page. k changes when a figure has to be painted again.
    public void quem(List<Integer> d, List<Integer> s, String k) {
        k += d + "" + s;
        if (!k.equals(chave)) {
            p.apaga(minis.values().toArray(new Pincel.Alvo[0]));
            minis.clear();
            chave = k;
            divinas = arruma(d, 4.2f);
            subs = arruma(s, 3.6f);
        }
    }

    public String chave() {
        return chave;
    }

    public Pagina pagina(boolean esquerda) {
        return esquerda ? divinas : subs;
    }

    // As big as fits: tries every number of columns.
    private static Pagina arruma(List<Integer> ids, float max) {
        int n = ids.size(), cols = 1, filas = 0;
        float W = PW - 22, H = PH - 60, esc = 0;
        for (int c = 1; c <= n; c++) {
            int l = Mth.positiveCeilDiv(n, c);
            float e = Math.min(max, Math.min(W / c / 19, H / l / 36.5f));
            if (e > esc + .01f) {
                esc = e;
                cols = c;
                filas = l;
            }
        }
        List<Lugar> out = new ArrayList<>();
        float alto = Math.min(H / Math.max(1, filas), esc * 42), sobra = (H - alto * filas) / 2;
        for (int k = 0; k < n; k++) {
            int f = k / cols, na = Math.min(cols, n - f * cols);
            float lc = Math.min(W / na, esc * 24);
            out.add(new Lugar(ids.get(k), PW / 2f + (k % cols - (na - 1) / 2f) * lc, PH - 16 - sobra - (filas - 1 - f) * alto, lc));
        }
        return new Pagina(esc, filas, alto, out);
    }

    // The steps of ground under each row.
    public void chao(float x, float y, boolean esquerda, int cor) {
        Pagina g = pagina(esquerda);
        for (int f = 0; f < g.filas; f++) {
            float Y = Math.round(y + PH - 16 - (PH - 60 - g.alto * g.filas) / 2 - (g.filas - 1 - f) * g.alto) - 4;
            float h = f == g.filas - 1 ? y + PH - Y : Math.min(9, g.alto * .14f);
            for (int k = 0; k < PW; k += 4) {
                float topo = Y - Palco.hash(k >> 2, 8 + f) * 2, pe = Math.min(y + PH, topo + h + Palco.hash(k >> 2, 18 + f) * 2);
                p.caixa(cor, x + k, topo, 4, pe - topo, esquerda ? .75f : .6f);
            }
        }
    }

    // A figure with its outline, painted once.
    private Pincel.Alvo mini(Alma s, ResourceLocation pele, boolean slim, float esc) {
        return minis.computeIfAbsent(s.i(), i -> {
            int w = Mth.ceil(esc * 30), h = Mth.ceil(esc * 40);
            Pincel.Alvo a = p.novo(w, h), b = p.novo(w, h), o = p.novo(w, h);
            List<Boneco.Face> faces = Boneco.faces(slim, w / 2f, h - esc * 3, esc, 24, Boneco.pose(s.pose()), .5f);
            p.pinta(a, () -> Boneco.desenha(p, pele, faces));
            p.pinta(b, () -> {
                Boneco.desenha(p, pele, faces);
                p.chapa(BRANCO, w, h);
            });
            float e = s.divina() ? 1 : .8f;
            p.pinta(o, () -> {
                for (int q = 0; q < 12; q++) {
                    p.alvo(b, 0, 0, w, h, Mth.cos(q / 12f * Mth.TWO_PI) * e, Mth.sin(q / 12f * Mth.TWO_PI) * e, w, h, s.divina() ? BRANCO : PAPEL, 1);
                }
                p.alvo(a, 0, 0, w, h, 0, 0, w, h, BRANCO, 1);
            });
            p.apaga(a, b);
            return o;
        });
    }

    // One soul in its place; sobre = the mouse is on it.
    public void desenha(Alma s, Lugar l, float x, float y, ResourceLocation pele, boolean slim, boolean esquerda, boolean vivo, boolean sobre, float d) {
        float esc = pagina(esquerda).esc, v = vivo ? Mth.lerp(1 - (float) Math.exp(-d / 45), pulo.getOrDefault(s.i(), 0f), sobre ? 1 : 0) : 0, k = 1 + v * .1f;
        pulo.put(s.i(), v);
        float X = x + l.x, Y = y + l.y, rx = esc * (esquerda ? 9 : 7.5f), ry = esc * (esquerda ? 1.9f : 1.3f);
        for (int j = -(int) ry; j <= ry; j++) {
            float m = rx * Mth.sqrt(Math.max(0, 1 - j * j / (ry * ry)));
            p.caixa(esquerda ? s.r()[4] : Pincel.TINTA, X - m, Y + j, m * 2, 1, esquerda ? .55f : .2f);
        }
        Pincel.Alvo o = mini(s, pele, slim, esc);
        float px = Math.round((X - o.w * k / 2) * p.S) / (float) p.S, py = Math.round((Y - (o.h - esc * 3) * k - v * 1.7f) * p.S) / (float) p.S;
        p.alvo(o, 0, 0, o.w, o.h, px, py, o.w * k, o.h * k, BRANCO, 1);
    }
}
