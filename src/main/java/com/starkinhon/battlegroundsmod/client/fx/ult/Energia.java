// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// Bills' destruction as in the approved preview (forja/bills-remake/site/golpes/energia.js): one skin for all of his attacks, energy
// in flat paint from almost black to white. The threads and the embers are Fogo's with his colours (pal); the rest is here.
final class Energia {
    static final int ROXO = 0, HAKAI = 1, OURO = 2, ROSA = 3;
    // orbe: what it is made of
    static final int NUCLEO = 1, SOL = 2;

    private Energia() {
    }

    // ---------- a ball, worked out per pixel with its true depth, and its tail ----------

    static final class Orbe {
        private final int est, pal;
        private final float fora, inicio, largo;
        private final float[] o = new float[4], d = new float[4], s = new float[4];
        private Mesh m, c;

        // fora: how far its light reaches, in radiuses. inicio, largo: where the tail starts and how wide it is.
        Orbe(int est, int pal, float fora, float inicio, float largo) {
            this.est = est;
            this.pal = pal;
            this.fora = fora;
            this.inicio = inicio;
            this.largo = largo;
        }

        // calor: hotter than it is; dentro: 1 = its near side is not in front of who is inside it
        void desenha(UltAto a, Vector3f p, float r, Vector3f dir, float cauda, float sem, float gira, float calor, float aura, float dentro, boolean corpo) {
            if (r <= .001f) {
                return;
            }
            o[0] = p.x;
            o[1] = p.y;
            o[2] = p.z;
            o[3] = r;
            d[0] = dir == null ? 0 : dir.x;
            d[1] = dir == null ? 0 : dir.y;
            d[2] = dir == null ? 1 : dir.z;
            d[3] = cauda;
            s[0] = sem;
            s[1] = gira;
            s[2] = calor;
            s[3] = aura;
            if (cauda > .01f) {
                c = manda(c == null ? Fogo.tubo(26, 12) : c);
                a.desenha("bills_cauda", c, 1, UltGl.SOLIDA, new Vals().set("uPal", pal).set("uCau", inicio, largo));
            }
            if (corpo) {
                m = manda(m == null ? UltGl.sphere(28, 18).molda(q -> {
                    // round the ball, never cutting into it between two points
                    q[0] *= 1.04f;
                    q[1] *= 1.04f;
                    q[2] *= 1.04f;
                }) : m);
                a.desenha("bills_orbe", m, 1, UltGl.ALFA, new Vals().set("uEst", est).set("uPal", pal).set("uFora", fora).set("uDentro", dentro));
            }
        }

        private Mesh manda(Mesh q) {
            q.each(6, 4, o).each(7, 4, d).each(8, 4, s);
            q.change(6, 4);
            q.change(7, 4);
            q.change(8, 4);
            return q;
        }

        void livra() {
            solta(m);
            solta(c);
            m = c = null;
        }
    }

    // ---------- dark blades going round the Hakai ball ----------

    static final class Foices {
        private final Mesh m;
        private final int n, pal;
        private final float escuro;

        Foices(UltGl.Sorte r, int n, int pal, float escuro) {
            this.n = n;
            this.pal = pal;
            this.escuro = escuro;
            float[] a = new float[n * 4], b = new float[n * 4], c = new float[n * 2];
            for (int i = 0; i < n; i++) {
                a[i * 4 + 3] = 1.06f + .055f * i + .05f * r.f();
                Vector3f e = AtoMadara.solto(r);
                a[i * 4] = e.x;
                a[i * 4 + 1] = e.y;
                a[i * 4 + 2] = e.z;
                b[i * 4] = .030f + .045f * r.f();
                b[i * 4 + 1] = .016f + .018f * r.f();
                b[i * 4 + 2] = 1.3f + 2.4f * r.f();
                b[i * 4 + 3] = (i % 2 == 1 ? -1 : 1) * (.5f + .7f * r.f());
                c[i * 2] = i / (float) n * .8f;
                c[i * 2 + 1] = r.f() * 6.3f;
            }
            m = Fogo.tubo(48, 8).each(3, 4, a).each(5, 4, b).each(4, 2, c);
        }

        void desenha(UltAto a, Vector3f c, float abre, float giro, float k, float tam) {
            if (abre > 0 && k < 1) {
                a.desenha("bills_foice", m, n, UltGl.SOLIDA, new Vals().set("uPal", pal).set("uFosco", escuro).set("uCe", c.x, c.y, c.z).set("uAbre", abre).set("uGiro", giro).set("uK", k).set("uTam", tam));
            }
        }

        void livra() {
            m.free();
        }
    }

    // ---------- the burst: one skin that opens with spikes, swells and tears away ----------

    static final class Estouro {
        private final Vector3f p;
        private final float t, r, dura, sem, chato;
        private final int pal;
        private Mesh m;

        Estouro(Vector3f p, float t, float r, float dura, float sem, float chato, int pal) {
            this.p = p;
            this.t = t;
            this.r = r;
            this.dura = dura;
            this.sem = sem;
            this.chato = chato;
            this.pal = pal;
        }

        void desenha(UltAto a, float agora) {
            if (agora <= t || agora >= t + dura) {
                return;
            }
            if (m == null) {
                m = UltGl.sphere(108, 64).each(6, 4, p.x, p.y, p.z, t).each(7, 4, r, dura, sem, 0).each(8, 1, chato);
            }
            a.desenha("bills_estouro", m, 1, UltGl.SOLIDA, new Vals().set("uPal", pal).set("uK", agora));
        }

        void livra() {
            solta(m);
            m = null;
        }
    }

    // ---------- needles of light out of one touch: they open, leave the middle and thin away ----------

    static final class Raiada {
        private final float t, dura;
        private final int n, pal;
        private final Mesh m;

        Raiada(UltGl.Sorte r, Vector3f p, float t, float raio, float dura, int n, Vector3f eixo, float puxa, int pal) {
            this.t = t;
            this.dura = dura;
            this.n = n;
            this.pal = pal;
            float[] a = new float[n * 4], b = new float[n * 4], c = new float[n * 4];
            for (int i = 0; i < n; i++) {
                Vector3f d = AtoMadara.solto(r);
                float l = raio * (.28f + .72f * (float) Math.pow(r.d(), 1.7)) * (i < 6 ? 1.15f : 1);
                d.add(new Vector3f(eixo).mul(puxa)).normalize();
                a[i * 4] = p.x;
                a[i * 4 + 1] = p.y;
                a[i * 4 + 2] = p.z;
                a[i * 4 + 3] = t;
                b[i * 4] = d.x;
                b[i * 4 + 1] = d.y;
                b[i * 4 + 2] = d.z;
                b[i * 4 + 3] = l;
                c[i * 4] = dura * (.6f + .4f * r.f());
                c[i * 4 + 1] = .055f + .07f * r.f();
                c[i * 4 + 2] = r.f();
            }
            int ns = 6, nc = 7, o = 0, q = 0;
            float[] v = new float[(ns + 1) * (nc + 1) * 3];
            int[] ix = new int[ns * nc * 6];
            for (int i = 0; i <= ns; i++) {
                for (int j = 0; j <= nc; j++) {
                    double g = j / (double) nc * Math.PI * 2;
                    v[o++] = (float) Math.sin(g);
                    v[o++] = i / (float) ns;
                    v[o++] = (float) Math.cos(g);
                    if (i < ns && j < nc) {
                        int k = i * (nc + 1) + j;
                        for (int x : new int[] {k, k + nc + 1, k + 1, k + 1, k + nc + 1, k + nc + 2}) {
                            ix[q++] = x;
                        }
                    }
                }
            }
            m = new Mesh(ix).data(0, 3, v).each(6, 4, a).each(7, 4, b).each(8, 4, c);
        }

        void desenha(UltAto a, float agora) {
            if (agora > t && agora < t + dura) {
                a.desenha("bills_raiada", m, n, UltGl.SOLIDA, new Vals().set("uPal", pal).set("uK", agora));
            }
        }

        void livra() {
            m.free();
        }
    }

    // ---------- the Hakaizinho's star of four points ----------

    private static Mesh estrela;

    static void estrela(UltAto a, Vector3f c, float tam, float gira, float vira, int pal) {
        if (estrela == null) {
            estrela = UltGl.sphere(72, 40);
        }
        a.desenha("bills_estrela", estrela, 0, UltGl.SOLIDA, new Vals().set("uPal", pal).set("uCe", c.x, c.y, c.z).set("uGi", tam, gira, vira, 0));
    }

    // ---------- the dust of what he destroyed ----------

    // It is born on the floor of the crater round c and goes up slowly, each grain in its own time.
    static void po(Fogo.Brasas b, UltGl.Sorte r, int n, Vector3f c, float raio, float t, float fundo, float vy, float espalha, float dura, float g) {
        for (int i = 0; i < n; i++) {
            float a = r.f() * 6.283f, q = raio * (float) Math.sqrt(r.d()), d = q / raio, ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            b.poe(new Vector3f(c.x + ca * q, c.y - fundo * (1 - d * d) + .2f * r.f(), c.z + sa * q), new Vector3f(ca * .6f * r.f(), vy * (.5f + r.f()), sa * .6f * r.f()),
                    t + espalha * r.f() * (.3f + .7f * d), dura * (.6f + .8f * r.f()), g * (.35f + .9f * r.f() * r.f()), .9f);
        }
    }

    // The middle, the half size and the weight of each part of a body.
    private static final float[][] CORPO = {{0, 1.64f, 0, .25f, .25f, .25f, 1.6f}, {0, 1.05f, 0, .24f, .36f, .13f, 2}, {-.35f, 1.05f, 0, .11f, .36f, .12f, 1}, {.35f, 1.05f, 0, .11f, .36f, .12f, 1},
            {-.12f, .35f, 0, .12f, .35f, .12f, 1.1f}, {.12f, .35f, 0, .12f, .35f, .12f, 1.1f}};

    // A point of someone's skin, from their feet.
    static Vector3f pele(UltGl.Sorte r) {
        float k = r.f() * 7.8f;
        int i = 0;
        while (i < 5 && (k -= CORPO[i][6]) > 0) {
            i++;
        }
        float[] c = CORPO[i], q = {r.f() * 2 - 1, r.f() * 2 - 1, r.f() * 2 - 1};
        int f = (int) (r.d() * 6);
        q[f % 3] = f > 2 ? 1 : -1;
        return new Vector3f(c[0] + q[0] * c[3], c[1] + q[1] * c[4], c[2] + q[2] * c[5]);
    }

    static void solta(Mesh m) {
        if (m != null) {
            m.free();
        }
    }
}
