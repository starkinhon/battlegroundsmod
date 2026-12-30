// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// What Kuririn's moves are made of (forja/kuririn-remake/site/golpes/ki.js, approved 2026-12-30): the pale disc with its blades
// of light, the cut it leaves, the splinters of the block, the thick ki of the Kakusan Koha and the glare of the Taiyoken.
final class KuririnPecas {
    private static final float VOLTA = (float) (Math.PI * 2);

    private KuririnPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    private static void livra(Mesh... m) {
        for (Mesh x : m) {
            if (x != null) {
                x.free();
            }
        }
    }

    // ---------- the disc ----------

    static final class Disco {
        private static final int NR = 10, NA = 96, NS = 26, NX = 12;
        private final Vals u = new Vals();
        private final float[] pontos = new float[(NS + 1) * (NX + 1) * 3], lamA, lamB;
        private final int laminas;
        private Mesh chapa, lamina, halo, aro, folha;
        private boolean on, ar;

        Disco(float sem, int laminas) {
            this.laminas = laminas;
            u.set("uSe", sem);
            lamA = new float[laminas * 4];
            lamB = new float[laminas * 4];
            double s = sem * 57, a0 = ha(s) * .5, a = a0;
            for (int i = 0; i < laminas; i++) {
                float q = ha(s + i * 3.7), r = ha(s + i * 5.1 + 1), len = (.42f + .62f * q) * 9 / laminas * 1.05f;
                lamA[i * 4] = (float) (a + len / 2);
                lamA[i * 4 + 1] = len * 1.28f;
                lamA[i * 4 + 2] = .09f + .12f * r;
                lamA[i * 4 + 3] = .030f + .034f * ha(s + i * 7.7);
                lamB[i * 4] = (ha(s + i * 2.3) - .5f) * .06f;
                lamB[i * 4 + 3] = q;
                a += VOLTA / laminas * (.72 + .56 * ha(s + i * 9.1));
            }
            // the gaps are uneven, but they close the round
            for (int i = 0; i < laminas; i++) {
                lamA[i * 4] = (float) (lamA[i * 4] * VOLTA / (a - a0) % VOLTA);
            }
        }

        private static Mesh prato() {
            float[] p = new float[2 * (NR + 1) * (NA + 1) * 3];
            int[] ix = new int[2 * NR * NA * 6];
            int o = 0, w = 0;
            for (int l = 1; l >= -1; l -= 2) {
                int b = o / 3;
                for (int i = 0; i <= NR; i++) {
                    for (int j = 0; j <= NA; j++) {
                        p[o++] = (float) (1 - Math.pow(1 - i / (double) NR, 1.7));
                        p[o++] = j / (float) NA * VOLTA;
                        p[o++] = l;
                    }
                }
                for (int i = 0; i < NR; i++) {
                    for (int j = 0; j < NA; j++) {
                        int k = b + i * (NA + 1) + j, q = k + NA + 1;
                        for (int x : l > 0 ? new int[] {k, k + 1, q, k + 1, q + 1, q} : new int[] {k, q, k + 1, k + 1, q, q + 1}) {
                            ix[w++] = x;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p);
        }

        private Mesh lencol() {
            float[] q = new float[(NS + 1) * (NX + 1) * 2];
            int[] ix = new int[NS * NX * 6];
            int o = 0, w = 0;
            for (int i = 0; i <= NS; i++) {
                for (int j = 0; j <= NX; j++) {
                    q[o++] = i / (float) NS;
                    q[o++] = j / (float) NX * 2 - 1;
                    if (i < NS && j < NX) {
                        int k = i * (NX + 1) + j;
                        for (int x : new int[] {k, k + NX + 1, k + 1, k + 1, k + NX + 1, k + NX + 2}) {
                            ix[w++] = x;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, pontos).data(3, 2, q);
        }

        static int passos() {
            return NS;
        }

        // c the middle, n which way it faces, r its size, gira how far it has turned, forma 0 to 1 while it is being made, voo 0 to 1
        // in flight, vivo 1 to 0 as it goes; rastro: where it was, from now back (null = it leaves no sheet of cut air)
        void em(Vector3f c, Vector3f n, float r, float gira, float forma, float voo, float vivo, Vector3f[] rastro) {
            on = r > .003f && vivo > .001f;
            Vector3f d = new Vector3f(n).normalize(), x = new Vector3f(1, 0, 0).sub(new Vector3f(d).mul(d.x)).normalize(), y = new Vector3f(d).cross(x).negate();
            u.set("uC", c.x, c.y, c.z).set("uN", d.x, d.y, d.z).set("uX", x.x, x.y, x.z).set("uY", y.x, y.y, y.z).set("uTam", r).set("uGi", gira).set("uFo", forma)
                    .set("uVo", voo).set("uAl", vivo).set("uFor", voo * vivo);
            ar = on && rastro != null && voo > .01f;
            if (!ar) {
                return;
            }
            Vector3f lado = new Vector3f(1, 0, 0), vai = new Vector3f();
            int k = 0;
            for (int i = 0; i <= NS; i++) {
                vai.set(rastro[Math.max(0, i - 1)]).sub(rastro[Math.min(NS, i + 1)]);
                if (vai.lengthSquared() > 1.0e-6f) {
                    lado.set(d).cross(vai).normalize();
                }
                float w = r * .99f * (float) Math.pow(1 - i / (double) NS, .42);
                for (int j = 0; j <= NX; j++) {
                    float s = (j / (float) NX * 2 - 1) * w;
                    pontos[k++] = rastro[i].x + lado.x * s;
                    pontos[k++] = rastro[i].y + lado.y * s;
                    pontos[k++] = rastro[i].z + lado.z * s;
                }
            }
            if (folha != null) {
                folha.change(0, pontos.length);
            }
        }

        void solido(UltAto a) {
            if (!on) {
                return;
            }
            if (lamina == null) {
                lamina = Fogo.tubo(30, 6).each(3, 4, lamA).each(5, 4, lamB);
                aro = Fogo.tubo(140, 8);
            }
            a.desenha("kr_lamina", lamina, laminas, UltGl.SOLIDA, u);
            if (u.get("uVo") > .02f) {
                a.desenha("kr_aro", aro, 0, UltGl.SOLIDA, u);
            }
        }

        void luz(UltAto a) {
            if (!on) {
                return;
            }
            if (chapa == null) {
                chapa = prato();
                halo = Fogo.tubo(96, 8);
            }
            if (ar) {
                if (folha == null) {
                    folha = lencol();
                }
                a.desenha("kr_folha", folha, 0, UltGl.ALFA, u);
            }
            a.desenha("kr_halo", halo, 0, UltGl.ALFA, u);
            a.desenha("kr_chapa", chapa, 0, UltGl.ALFA, u);
        }

        void livra() {
            KuririnPecas.livra(chapa, lamina, halo, aro, folha);
            chapa = lamina = halo = aro = folha = null;
        }
    }

    // ---------- the cut that stays on somebody ----------

    // place, time, along the cut, how long it is, how long it lasts, the plane it lies in
    static Lote cortes() {
        return new Lote("kr_corte", UltGl.SOLIDA, 0, () -> Fogo.tubo(40, 6), 3, 4, 5, 4, 4, 4);
    }

    static void corte(Lote l, float agora, Vector3f p, Vector3f d, float comp, float t, float dura) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, d.x, d.y, d.z, comp, dura, 0, 1, 0);
    }

    // ---------- sparks ----------

    static Lote faiscas(float cai) {
        Lote l = new Lote("kr_faisca", UltGl.SOLIDA, 0, () -> Fogo.tubo(6, 4), 3, 4, 5, 4, 4, 3);
        l.u.set("uGrav", cai);
        return l;
    }

    static void faisca(Lote l, float agora, Vector3f p, Vector3f v, float t, float dura, float g, float comp, float freio) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, g, comp, freio);
    }

    // ---------- splinters of the block and its dust ----------

    static Lote farpas() {
        return new Lote("kr_farpa", UltGl.SOLIDA, 0, () -> Fogo.tubo(4, 5), 3, 4, 5, 4, 4, 4);
    }

    // cor: the block's own, 0xRRGGBB
    static void farpa(Lote l, float agora, Vector3f p, Vector3f d, float comp, float g, float t, float dura, int cor) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, d.x, d.y, d.z, comp, dura, g, ha(l.quantos() * 1.7 + t), cor);
    }

    static Lote poeira() {
        return new Lote("kr_poeira", UltGl.ALFA, 0, () -> UltGl.sphere(18, 12), 3, 4, 5, 4, 4, 3);
    }

    static void po(Lote l, float agora, Vector3f p, Vector3f v, float t, float dura, float r, int cor) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, r, ha(l.quantos() * 2.9 + t), cor);
    }

    // ---------- the thick ki of the Kakusan Koha ----------

    static final class Tentaculos {
        final Lote l;
        private final Vals casca = new Vals().set("uCas", 1);
        private final float sem;

        Tentaculos(int n, int m, float sem) {
            this.sem = sem;
            l = new Lote("kr_tenta", UltGl.ALFA, 0, () -> Fogo.tubo(n, m), 3, 4, 5, 4, 4, 4, 7, 4, 6, 2);
            l.u.set("uCas", 0);
        }

        // from a to b bent by c, in vai seconds; w thick, cab the head's size, rabo how much of the way it takes up, solta when the
        // tail lets go of where it came from
        void mais(float agora, Vector3f a, Vector3f b, Vector3f c, float t, float vai, float w, float cab, float rabo, float solta, float dura, float preso) {
            l.mais(agora, t, dura, a.x, a.y, a.z, t, b.x, b.y, b.z, vai, c.x, c.y, c.z, w, ha(l.quantos() * 4.1 + sem), rabo, solta, cab, dura, preso);
        }

        void desenha(UltAto a, float t) {
            if (l.vivo(t)) {
                l.desenha(a, t, casca, UltGl.ALFA);
                l.desenha(a, t, l.u, UltGl.ALFA);
            }
        }
    }

    static final class Bola {
        private final Vals u = new Vals().set("uSe", 3.1f).set("uCas", 0), casca = new Vals().set("uSe", 3.1f).set("uCas", 1);
        private Mesh m;

        // where each ray will leave
        void rumos(float[] ru) {
            u.set("uRu", ru);
            casca.set("uRu", ru);
        }

        void desenha(UltAto a, Vector3f c, float r, float bro) {
            if (r <= .004f) {
                return;
            }
            if (m == null) {
                m = UltGl.sphere(48, 32);
            }
            a.desenha("kr_bola", m, 0, UltGl.ALFA, casca.set("uC", c.x, c.y, c.z).set("uTam", r).set("uBro", bro));
            a.desenha("kr_bola", m, 0, UltGl.VEU, u.set("uC", c.x, c.y, c.z).set("uTam", r).set("uBro", bro));
        }

        void livra() {
            KuririnPecas.livra(m);
            m = null;
        }
    }

    // A drop squashed on the ground: place, time, size, how long.
    static Lote pocas() {
        return new Lote("kr_poca", UltGl.ALFA, 0, () -> Fogo.tubo(10, 40), 3, 4, 5, 4);
    }

    static void poca(Lote l, float agora, Vector3f p, float r, float t, float dura) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, r, dura, ha(l.quantos() * 3.3 + 1), 0);
    }

    // ---------- the Taiyoken ----------

    static Lote raios() {
        Lote l = new Lote("kr_raio", UltGl.ALFA, 0, () -> Fogo.tubo(10, 6), 3, 4, 5, 4);
        l.u.set("uFor", .9f);
        return l;
    }

    static void raio(Lote l, float agora, Vector3f d, float r0, float comp, float w, float t, float dura) {
        l.mais(agora, t, dura, d.x, d.y, d.z, comp, r0, w, t, dura);
    }

    static final class Brilho {
        private final Vals u = new Vals();
        private Mesh m;

        Brilho(float r, float g, float b) {
            u.set("uSe", 2.2f).set("uCo", r, g, b);
        }

        // over whatever stands there, like light in the eye: whoever calls says whether the eye sees the place
        void desenha(UltAto a, Vector3f c, float r, float forca) {
            if (r <= .01f || forca <= .004f) {
                return;
            }
            if (m == null) {
                m = UltGl.quad();
            }
            a.desenha("kr_brilho", m, 0, UltGl.FRENTE, u.set("uC", c.x, c.y, c.z).set("uTam", r).set("uForc", forca));
        }

        void livra() {
            KuririnPecas.livra(m);
            m = null;
        }
    }

    static final class Tonto {
        private final Vals u = new Vals();
        private Mesh m;

        void desenha(UltAto a, Vector3f c, float forca) {
            if (forca <= .01f) {
                return;
            }
            if (m == null) {
                m = Fogo.tubo(150, 6);
            }
            a.desenha("kr_tonto", m, 0, UltGl.SOLIDA, u.set("uC", c.x, c.y, c.z).set("uForc", forca));
        }

        void livra() {
            KuririnPecas.livra(m);
            m = null;
        }
    }
}
