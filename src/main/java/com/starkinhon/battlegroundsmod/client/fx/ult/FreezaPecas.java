// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;
import java.util.function.Supplier;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// What Freeza Poder Total's moves are made of (forja/freeza-boss-remake/site/golpes/energia.js and imperador.js, approved
// 2026-12-30): pink ki with a white heart. Every kind of piece is written once and the graphics card moves it by the clock.
final class FreezaPecas {
    static final int PRATA = 4, KI = 5, MORTE = 6, FOGO = 7;

    private FreezaPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static Vector3f solto(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v3(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    // Copies of one shape, each with its own time; new ones may come at any moment and the dead make room for them.
    static final class Lote {
        private final String shader;
        private final Supplier<Mesh> forma;
        // place and size of each number that goes to the card
        private final int[] onde, tam;
        private final float[][] dados;
        private float[] nasce = new float[0], morre = nasce;
        private int modo, n, cabe;
        private float ini = 1.0e9f, fim = -1.0e9f;
        private Mesh malha;
        private boolean suja;
        final Vals u = new Vals();

        Lote(String shader, int modo, int pal, Supplier<Mesh> forma, int... lugares) {
            this.shader = shader;
            this.modo = modo;
            this.forma = forma;
            int q = lugares.length / 2;
            onde = new int[q];
            tam = new int[q];
            dados = new float[q][0];
            for (int i = 0; i < q; i++) {
                onde[i] = lugares[i * 2];
                tam[i] = lugares[i * 2 + 1];
            }
            u.set("uPal", pal).set("uLim", 1.0e6f).set("uLug", 0, 0, 0);
        }

        boolean vazio() {
            return n == 0;
        }

        int quantos() {
            return n;
        }

        // agora: this act's time, to know who is over
        int mais(float agora, float t, float dura, float... v) {
            if (n == cabe) {
                limpa(agora);
                if (n > cabe * 3 / 4 || cabe == 0) {
                    cabe = Math.max(8, cabe * 2);
                    for (int i = 0; i < dados.length; i++) {
                        dados[i] = Arrays.copyOf(dados[i], cabe * tam[i]);
                    }
                    nasce = Arrays.copyOf(nasce, cabe);
                    morre = Arrays.copyOf(morre, cabe);
                    livra();
                }
            }
            nasce[n] = t;
            morre[n] = t + dura;
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + dura);
            muda(n, v);
            return n++;
        }

        private void limpa(float agora) {
            int k = 0;
            for (int i = 0; i < n; i++) {
                if (morre[i] < agora) {
                    continue;
                }
                if (k != i) {
                    for (int j = 0; j < dados.length; j++) {
                        System.arraycopy(dados[j], i * tam[j], dados[j], k * tam[j], tam[j]);
                    }
                    nasce[k] = nasce[i];
                    morre[k] = morre[i];
                }
                k++;
            }
            n = k;
        }

        void muda(int i, float... v) {
            int o = 0;
            for (int j = 0; j < dados.length; j++) {
                System.arraycopy(v, o, dados[j], i * tam[j], tam[j]);
                o += tam[j];
            }
            suja = true;
        }

        // Is any of them on now?
        boolean vivo(float t) {
            return n > 0 && t > ini && t < fim;
        }

        void zera() {
            n = 0;
            suja = true;
        }

        void desenha(UltAto a, float t) {
            if (vivo(t)) {
                desenha(a, t, u, modo);
            }
        }

        void desenha(UltAto a, float t, Vals com, int modo) {
            if (n == 0) {
                return;
            }
            if (malha == null) {
                malha = forma.get();
                for (int j = 0; j < onde.length; j++) {
                    malha.each(onde[j], tam[j], dados[j]);
                }
                suja = true;
            }
            if (suja) {
                for (int j = 0; j < onde.length; j++) {
                    malha.change(onde[j], n * tam[j]);
                }
                suja = false;
            }
            a.desenha(shader, malha, n, modo, com.set("uK", t));
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    // ---------- the shapes ----------

    private static Mesh gota() {
        return new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }

    // a wheel on the ground: how far out (0 to 1) and the angle
    private static Mesh roda() {
        return Fogo.tubo(8, 64);
    }

    private static Mesh faixa() {
        float[] p = new float[23 * 2 * 3];
        int[] ix = new int[22 * 6];
        for (int j = 0, o = 0, q = 0; j <= 22; j++) {
            for (int s = -1; s <= 1; s += 2) {
                p[o++] = j / 22f;
                p[o++] = s;
                p[o++] = 0;
            }
            if (j < 22) {
                int k = j * 2;
                for (int x : new int[] {k, k + 2, k + 1, k + 1, k + 2, k + 3}) {
                    ix[q++] = x;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // The saw: teeth on its rim, a wedge that thins to nothing at the edge.
    private static Mesh serra() {
        int de = 26 * 6, k = 6;
        float[] l = {0, .22f, .5f, .78f, .9f, 1}, p = new float[2 * (de + 1) * k * 3], a = new float[2 * (de + 1) * k * 2];
        int[] ix = new int[2 * de * (k - 1) * 6];
        int o = 0, w = 0, q = 0;
        for (int lado = 1; lado >= -1; lado -= 2) {
            int b0 = o / 3;
            for (int i = 0; i <= de; i++) {
                double u = i / 6.0 % 1, an = i / (double) de * Math.PI * 2, dente = 1.10 - .17 * Math.pow(u, 1.25);
                for (int j = 0; j < k; j++) {
                    double r = l[j] > .91f ? dente : l[j];
                    p[o++] = (float) (Math.cos(an) * r);
                    p[o++] = l[j] > .95f ? 0 : (float) (lado * .085 * (1 - Math.pow(l[j], 1.4)));
                    p[o++] = (float) (Math.sin(an) * r);
                    a[w] = l[j];
                    w += 2;
                    if (i < de && j < k - 1) {
                        int z = b0 + i * k + j;
                        for (int x : new int[] {z, z + k, z + 1, z + 1, z + k, z + k + 1}) {
                            ix[q++] = x;
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(4, 2, a);
    }

    private static Mesh anel() {
        int na = 48, nr = 3, o = 0, w = 0, q = 0;
        float[] p = new float[(na + 1) * (nr + 1) * 3], a = new float[(na + 1) * (nr + 1) * 2];
        int[] ix = new int[na * nr * 6];
        for (int i = 0; i <= na; i++) {
            for (int j = 0; j <= nr; j++) {
                double an = i / (double) na * Math.PI * 2, r = .4 + 1.05 * j / nr;
                p[o] = (float) (Math.cos(an) * r);
                p[o + 2] = (float) (Math.sin(an) * r);
                o += 3;
                a[w] = (float) (r / 1.45);
                w += 2;
                if (i < na && j < nr) {
                    int z = i * (nr + 1) + j;
                    for (int x : new int[] {z, z + nr + 1, z + 1, z + 1, z + nr + 1, z + nr + 2}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(4, 2, a);
    }

    // ---------- threads of ki, each with its own path, turn, thickness and moment ----------

    static final class Fios {
        final Lote l;
        private final float sem;
        private int k;

        // presa: b is measured from a place that moves (alvo)
        Fios(int pal, boolean presa, int ns, float sem) {
            this.sem = sem;
            l = new Lote("fz_fio", UltGl.SOLIDA, pal, () -> Fogo.tubo(ns, 6), 3, 4, 5, 4, 4, 4);
            l.u.set("uPresa", presa ? 1 : 0).set("uFrio", 0).set("uAlvo", 0, 0, 0);
        }

        void mais(float agora, Vector3f a, Vector3f b, float giro, float t, float dura, float comp, float g) {
            l.mais(agora, t, dura, a.x, a.y, a.z, ha(k++ * 1.37 + sem + 2), b.x, b.y, b.z, giro, t, dura, comp, g);
        }

        void alvo(Vector3f p) {
            l.u.set("uAlvo", p.x, p.y, p.z);
        }

        void lugar(Vector3f p) {
            l.u.set("uLug", p.x, p.y, p.z);
        }
    }

    // ---------- sparks ----------

    static final class Brasas {
        final Lote l;
        private int k;

        Brasas(int pal, float sobe) {
            l = new Lote("fz_brasa", UltGl.SOLIDA, pal, FreezaPecas::gota, 3, 4, 5, 4, 4, 3);
            l.u.set("uSobe", sobe).set("uFica", 0);
        }

        void mais(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float vai) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 2.11 + 5), v.x, v.y, v.z, t, dura, g, vai);
        }
    }

    // ---------- balls, worked out per pixel with their true depth, and their tails ----------

    static final class Orbes {
        private final Lote bola, cauda;
        private int k;

        // est: 3 the Death Ball, 4 the bubble of the Onda Imperial, 5 ki; fora: how far its light goes, in radiuses
        Orbes(int est, int pal, float fora, boolean comCauda, float inicio, float largo, int lados) {
            // round the ball and never cutting into it between two points
            float folga = 1 / (float) (Math.cos(Math.PI / lados) * Math.cos(Math.PI / lados));
            bola = new Lote("fz_orbe", UltGl.ALFA, pal, () -> UltGl.sphere(lados, lados * 2 / 3).molda(q -> {
                q[0] *= folga;
                q[1] *= folga;
                q[2] *= folga;
            }), 6, 4, 7, 4, 8, 4);
            bola.u.set("uEst", est).set("uFora", fora).set("uDentro", 0);
            cauda = comCauda ? new Lote("fz_cauda", UltGl.SOLIDA, pal, () -> Fogo.tubo(20, 9), 6, 4, 7, 4, 8, 4) : null;
            if (cauda != null) {
                cauda.u.set("uCau", inicio, largo);
            }
        }

        // every frame: who is there now
        void comeca() {
            bola.zera();
            if (cauda != null) {
                cauda.zera();
            }
            k = 0;
        }

        void mais(Vector3f p, float r, Vector3f dir, float rabo, float sem, float gira, float calor, float aura) {
            if (r <= .001f) {
                return;
            }
            float dx = dir == null ? 0 : dir.x, dy = dir == null ? 0 : dir.y, dz = dir == null ? 1 : dir.z;
            bola.mais(0, 0, 1, p.x, p.y, p.z, r, dx, dy, dz, rabo, sem, gira, calor, aura);
            if (cauda != null && rabo > .01f) {
                cauda.mais(0, 0, 1, p.x, p.y, p.z, r, dx, dy, dz, rabo, sem, gira, calor, aura);
            }
        }

        void desenha(UltAto a) {
            if (cauda != null) {
                cauda.desenha(a, 0, cauda.u, UltGl.SOLIDA);
            }
            bola.desenha(a, 0, bola.u, UltGl.ALFA);
        }

        void livra() {
            bola.livra();
            if (cauda != null) {
                cauda.livra();
            }
        }
    }

    // ---------- thin arcs with a body: a cut, the way of the tail, the ki round the island ----------

    static final class Foices {
        private final Lote l;
        private final int total;
        private int k;

        Foices(int pal, int total) {
            this.total = total;
            l = new Lote("fz_foice", UltGl.SOLIDA, pal, () -> Fogo.tubo(48, 8), 3, 4, 5, 4, 4, 2);
            l.u.set("uFosco", 0);
        }

        Foices mais(Vector3f eixo, float r, float larg, float alt, float arco, float gira, float fase) {
            l.mais(0, 0, 1, eixo.x, eixo.y, eixo.z, r, larg, alt, arco, gira, k++ / (float) total * .8f, fase);
            return this;
        }

        void desenha(UltAto a, Vector3f c, float abre, float giro, float k, float tam) {
            if (abre > 0 && k < 1) {
                l.desenha(a, k, l.u.set("uCe", c.x, c.y, c.z).set("uAbre", abre).set("uGiro", giro).set("uTam", tam), UltGl.SOLIDA);
            }
        }

        void livra() {
            l.livra();
        }
    }

    // ---------- the burst of a blow ----------

    static final class Estouros {
        final Lote l;

        Estouros(int pal, int lados) {
            l = new Lote("fz_estouro", UltGl.SOLIDA, pal, () -> UltGl.sphere(lados, lados / 2), 6, 4, 7, 4, 8, 1);
        }

        void mais(float agora, Vector3f p, float t, float r, float dura, float sem, float chato) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, r, dura, sem, 0, chato);
        }
    }

    // ---------- the Kienzan ----------

    static final class Discos {
        private Mesh serra, halo;
        private final Vals u = new Vals().set("uPal", KI);
        private final Matrix4f m = new Matrix4f();

        void desenha(UltAto a, Vector3f c, float r, float giro, float incl, float rumo, float sem, boolean solida) {
            if (r <= .01f) {
                return;
            }
            if (serra == null) {
                serra = serra();
                halo = anel();
            }
            u.set("uCe", c.x, c.y, c.z).set("uRa", r).set("uGi", giro).set("uSe", sem).mat("uIn", m.identity().rotateY(rumo).rotateZ(incl));
            a.desenha(solida ? "fz_disco" : "fz_halo", solida ? serra : halo, 0, solida ? UltGl.SOLIDA : UltGl.SOMA, u);
        }

        void livra() {
            if (serra != null) {
                serra.free();
                halo.free();
                serra = halo = null;
            }
        }
    }

    // ---------- the Death Beam ----------

    static final class Feixes {
        final Lote l;
        private final Vals luz = new Vals();

        Feixes() {
            l = new Lote("fz_feixe", UltGl.SOLIDA, KI, () -> Fogo.tubo(60, 12), 3, 4, 5, 4, 4, 2);
            l.u.set("uGr", 1);
            luz.set("uPal", KI).set("uGr", 2.6f);
        }

        int mais(float agora, Vector3f a, Vector3f b, float t, float dura, float r, float vai) {
            return l.mais(agora, t, dura, a.x, a.y, a.z, t, b.x, b.y, b.z, r, dura, vai);
        }

        void muda(int i, Vector3f a, Vector3f b, float t, float dura, float r, float vai) {
            l.muda(i, a.x, a.y, a.z, t, b.x, b.y, b.z, r, dura, vai);
        }

        // its body, then its light (both over what is solid)
        void desenha(UltAto a, float t, boolean corpo) {
            if (t > l.ini && t < l.fim) {
                l.desenha(a, t, corpo ? l.u : luz, corpo ? UltGl.SOLIDA : UltGl.SOMA);
            }
        }
    }

    // ---------- the warnings on the ground ----------

    static Lote marcas() {
        return new Lote("fz_marca", UltGl.ALFA, KI, FreezaPecas::roda, 3, 4, 4, 2);
    }

    static void marca(Lote l, float agora, Vector3f c, float r, float t, float dura) {
        l.mais(agora, t, dura, c.x, c.y, c.z, r, t, dura);
    }

    static Lote miras() {
        return new Lote("fz_mira", UltGl.ALFA, KI, FreezaPecas::faixa, 3, 4, 5, 4);
    }

    // ---------- spouts of lava ----------

    static Lote colunas() {
        return new Lote("fz_coluna", UltGl.SOLIDA, FOGO, () -> Fogo.tubo(40, 20), 3, 4, 5, 4);
    }

    static void coluna(Lote l, float agora, Vector3f p, float t, float dura, float h, float r) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, dura, h, r, 0);
    }

    // ---------- the flare of ki round his body ----------

    static final class Aura {
        private Mesh m;
        private final Vals u = new Vals();
        private final float den;

        Aura(int pal, float den) {
            this.den = den;
            u.set("uPal", pal);
        }

        void desenha(UltAto a, Vector3f c, float r, float h, float forca, float fase) {
            if (forca <= .01f) {
                return;
            }
            if (m == null) {
                m = Fogo.tubo(36, 40);
            }
            a.desenha("fz_aura", m, 0, UltGl.ALFA, u.set("uCe", c.x, c.y, c.z).set("uAu", r, h, forca, den).set("uFa", fase));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }
}
