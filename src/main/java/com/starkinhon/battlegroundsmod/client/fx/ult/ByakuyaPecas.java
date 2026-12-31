// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.v3;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// What Byakuya's moves are made of (forja/byakuya-remake/site/golpes/pecas.js, approved 2026-12-31): every petal is a tiny blade of
// steel with an edge and a glint of its own, and light runs in threads inside the shoal.
final class ByakuyaPecas {
    // where the shaders take each copy's numbers
    private static final int A = 9, B = 10, C = 6, D = 7;
    private static final int NP = 40, CARDUME = 6200;

    private ByakuyaPecas() {
    }

    // ---------- shapes ----------

    interface Ponto {
        float[] em(double i, double j);
    }

    static Mesh grade(int nu, int nv, Ponto f) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3];
        int[] ix = new int[nu * nv * 6];
        int o = 0, q = 0;
        for (int i = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++) {
                System.arraycopy(f.em(i / (double) nu, j / (double) nv), 0, p, o, 3);
                o += 3;
                if (i < nu && j < nv) {
                    int a = i * (nv + 1) + j;
                    for (int k : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                        ix[q++] = k;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static float[] p(double x, double y, double z) {
        return new float[] {(float) x, (float) y, (float) z};
    }

    private static Mesh petala() {
        return grade(2, 2, (i, j) -> p(i * 2 - 1, j * 2 - 1, 0));
    }

    private static Mesh placa() {
        return grade(1, 1, (i, j) -> p(i * 2 - 1, j * 2 - 1, 0));
    }

    private static Mesh fio(int n) {
        return grade(n, 2, (i, j) -> p(i, j * 2 - 1, 0));
    }

    private static Mesh cano(int n, int lados) {
        return grade(n, lados, (i, j) -> p(i, j * 2 * Math.PI, 0));
    }

    private static Mesh cardume, rioLuz, bola;

    // The shoal every river and sphere takes its petals from: eight dice each. It stays on the card, one for everybody.
    private static Mesh cardume() {
        if (cardume == null) {
            Sorte r = new Sorte(11);
            float[] a = new float[CARDUME * 4], b = new float[CARDUME * 4];
            for (int i = 0; i < a.length; i++) {
                a[i] = r.f();
                b[i] = r.f();
            }
            cardume = petala().each(A, 4, a).each(B, 4, b);
        }
        return cardume;
    }

    static int quantas(int cheio) {
        return Math.min(CARDUME, FxConfig.effectQuality() < 2 ? cheio * 5 / 9 : cheio);
    }

    // ---------- the river ----------

    static final class Rio {
        private final Vals u = new Vals();
        private final float[] pontos = new float[NP * 4], lados = new float[NP * 3];
        private final int n;
        private final float volta, torce, z;
        private float cabe;
        private boolean liga, luz;
        float comprimento;

        // n petals over so many blocks of river; z their size; vr how thick the light inside
        Rio(int n, float volta, float torce, float z, float vr, float branca) {
            this.n = quantas(n);
            this.volta = volta;
            this.torce = torce;
            this.z = n > this.n ? z * 1.22f : z;
            u.set("uVr", vr).set("uBra", branca).set("uP", pontos).set("uF", lados);
        }

        void para() {
            liga = false;
        }

        // l: points {x, y, z, radius}; de and vai: where it starts and ends (0 to 1); andou: how far the shoal has swum
        void em(float[][] l, float de, float vai, float andou, float gira, float bri) {
            float[] s = new float[l.length];
            for (int i = 1; i < l.length; i++) {
                float x = l[i][0] - l[i - 1][0], y = l[i][1] - l[i - 1][1], w = l[i][2] - l[i - 1][2];
                s[i] = s[i - 1] + (float) Math.sqrt(x * x + y * y + w * w);
            }
            float todo = comprimento = s[l.length - 1];
            liga = todo > .2f && vai > de;
            if (!liga) {
                return;
            }
            Vector3f f = null, t = new Vector3f();
            for (int i = 0, j = 0; i < NP; i++) {
                float q = todo * i / (NP - 1);
                while (j < l.length - 2 && s[j + 1] < q) {
                    j++;
                }
                float k = UltAto.cl((q - s[j]) / Math.max(s[j + 1] - s[j], 1.0e-5f), 0, 1);
                float[] a = l[j], b = l[j + 1];
                for (int c = 0; c < 4; c++) {
                    pontos[i * 4 + c] = a[c] + (b[c] - a[c]) * k;
                }
                t.set(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
                if (t.lengthSquared() < 1.0e-10f) {
                    t.set(0, 0, 1);
                }
                t.normalize();
                if (f == null) {
                    f = new Vector3f(0, 1, 0).cross(t);
                    if (f.lengthSquared() < .01f) {
                        f.set(1, 0, 0);
                    }
                }
                f.sub(new Vector3f(t).mul(f.dot(t))).normalize();
                lados[i * 3] = f.x;
                lados[i * 3 + 1] = f.y;
                lados[i * 3 + 2] = f.z;
            }
            // a longer river spreads the same shoal; it only ever grows, so that nobody in it jumps
            cabe = Math.max(cabe, Math.max(volta, todo + .5f));
            u.set("uC", todo, de * todo, vai * todo, cabe).set("uG", andou, gira, torce, z * Math.min(1.35f, (float) Math.sqrt(cabe / volta))).set("uBri", bri);
            luz = bri > .01f && (vai - de) * todo > .1f;
        }

        void petalas(UltAto a) {
            if (liga) {
                a.desenha("by_rio", cardume(), n, UltGl.SOLIDA, u);
            }
        }

        void luz(UltAto a) {
            if (liga && luz) {
                if (rioLuz == null) {
                    rioLuz = cano(100, 12);
                }
                a.desenha("by_veia", rioLuz, 0, UltGl.ALFA, u);
            }
        }
    }

    // ---------- the Gokei's sphere ----------

    static final class Esfera {
        private final Vals u = new Vals();
        private final int n = quantas(5200);

        void desenha(UltAto a, float t, Vector3f c, float raio, float fecha, float esmaga, float chega, Vector3f mao, boolean petalas) {
            u.set("uCe", c.x, c.y, c.z, n < 5200 ? .134f : .11f).set("uE", raio, fecha, esmaga, chega).set("uMao", mao.x, mao.y, mao.z).set("uK", t).set("uBri", .3f + .5f * fecha + 1.5f * esmaga).set("uBra", 0);
            if (petalas) {
                a.desenha("by_esfera", cardume(), n, UltGl.SOLIDA, u);
            } else if (chega > .5f) {
                if (bola == null) {
                    bola = UltGl.sphere(36, 24);
                }
                a.desenha("by_ema", bola, 0, UltGl.ALFA, u);
            }
        }
    }

    // ---------- loose petals ----------

    static final class Soltas {
        final Lote l = new Lote("by_solta", UltGl.SOLIDA, 0, ByakuyaPecas::petala, A, 4, B, 4, C, 4, D, 4);
        private final Sorte r;

        Soltas(int sem, float bri, float branca) {
            r = new Sorte(sem);
            l.u.set("uBri", bri).set("uBra", branca).set("uRo", 0, 0, 0, 0);
        }

        // They wheel round a point as they go: x, z, how fast, how far out.
        Soltas roda(float x, float z, float quanto, float raio) {
            l.u.set("uRo", x, z, quanto, raio);
            return this;
        }

        // freio: how hard the air holds it; cai: blocks a second it comes down; chao: the ground there
        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float z, float freio, float cai, float chao) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, r.f(), r.f(), r.f(), r.f(), freio, cai, z, chao);
        }
    }

    // ---------- the giant blades and the whole swords ----------

    // A real katana one block long: edge, ridge, back, curve and point; x the width, z the thickness, y the length.
    private static Mesh katana(boolean cabo) {
        List<float[]> l = new ArrayList<>();
        int n = 14;
        for (int i = 0; i < n; i++) {
            float[][] a = corte(altura(i / (double) n)), b = corte(altura((i + 1) / (double) n));
            int[][] faces = {{0, 1}, {1, 3}, {3, 4}, {4, 2}, {2, 0}};
            for (int[] f : faces) {
                tri(l, a[f[0]], b[f[0]], a[f[1]], 0);
                tri(l, a[f[1]], b[f[0]], b[f[1]], 0);
            }
        }
        if (cabo) {
            caixa(l, -.062f, .052f, -.012f, 0, .040f, 1);
            caixa(l, -.020f, .014f, -.25f, -.012f, .011f, 2);
            caixa(l, -.023f, .017f, -.262f, -.25f, .014f, 1);
        }
        float[] p = new float[l.size() * 3], q = new float[l.size() * 3], u = new float[l.size() * 2];
        int[] ix = new int[l.size()];
        for (int i = 0; i < ix.length; i++) {
            ix[i] = i;
            System.arraycopy(l.get(i), 0, p, i * 3, 3);
            System.arraycopy(l.get(i), 3, q, i * 3, 3);
            System.arraycopy(l.get(i), 6, u, i * 2, 2);
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(3, 2, u);
    }

    private static double altura(double e) {
        return e < .7 ? e / .7 * .90 : .90 + (e - .7) / .3 * .10;
    }

    // One slice of it: edge, the two ridges, the two corners of the back. The fourth number is how far from the edge.
    private static float[][] corte(double u) {
        double k = u > .90 ? (1 - u) / .10 : 1, x = .085 * u * u, w = .034 * (1 - .22 * u), g = .0065;
        double fio = -w * .98 + (w * 1.98) * Math.pow(Math.max(k, 0), .62), dorso = -w * .98 + (w * .73) * k;
        return new float[][] {{(float) (x + fio), (float) u, 0, 0}, {(float) (x + dorso), (float) u, (float) (g * k), .62f}, {(float) (x + dorso), (float) u, (float) (-g * k), .62f},
                {(float) (x - w), (float) u, (float) (g * .55 * k), 1}, {(float) (x - w), (float) u, (float) (-g * .55 * k), 1}};
    }

    private static void tri(List<float[]> l, float[] a, float[] b, float[] c, float parte) {
        Vector3f m = new Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]).cross(c[0] - a[0], c[1] - a[1], c[2] - a[2]);
        if (m.lengthSquared() < 1.0e-14f) {
            m.set(0, 1, 0);
        }
        m.normalize();
        for (float[] e : new float[][] {a, b, c}) {
            l.add(new float[] {e[0], e[1], e[2], m.x, m.y, m.z, e[3], parte});
        }
    }

    private static void caixa(List<float[]> l, float x0, float x1, float y0, float y1, float z, float parte) {
        float[][] c = {{x0, y0, -z, 0}, {x1, y0, -z, 0}, {x1, y0, z, 0}, {x0, y0, z, 0}, {x0, y1, -z, 1}, {x1, y1, -z, 1}, {x1, y1, z, 1}, {x0, y1, z, 1}};
        for (int[] f : new int[][] {{0, 1, 5, 4}, {1, 2, 6, 5}, {2, 3, 7, 6}, {3, 0, 4, 7}, {0, 3, 2, 1}, {4, 5, 6, 7}}) {
            tri(l, c[f[0]], c[f[1]], c[f[2]], parte);
            tri(l, c[f[0]], c[f[2]], c[f[3]], parte);
        }
    }

    // x, z, height, turn | leaning in x and z, when it comes, its dice | the ground there
    static Lote laminas() {
        return new Lote("by_lamina", UltGl.SOLIDA, 0, () -> katana(false), A, 4, B, 4, C, 2);
    }

    // angle, height, how far, length | when it shows, when it flies, its dice, how deep it goes in
    static Lote espadas() {
        return new Lote("by_espada", UltGl.SOLIDA, 0, () -> katana(true), A, 4, B, 4);
    }

    // ---------- threads behind what flies ----------

    static final class Rastros {
        final Lote l = new Lote("by_rastro", UltGl.ALFA, 0, () -> fio(8), A, 4, B, 4);

        Rastros(boolean kido) {
            l.u.set("uTo", kido ? 1 : 0);
        }

        void um(float agora, Vector3f a, Vector3f b, float t, float w) {
            l.mais(agora, t, .34f, a.x, a.y, a.z, t, b.x, b.y, b.z, w);
        }
    }

    // ---------- the ground as a lake ----------

    static final class Ondas {
        final Lote l = new Lote("by_onda", UltGl.ALFA, 0, () -> grade(1, 1, (i, j) -> p(i * 2 - 1, 0, j * 2 - 1)), A, 4, B, 3);
        private int k;

        void um(float agora, float x, float z, float chao, float raio, float t, float dura) {
            l.mais(agora, t, dura, x, z, raio, t, dura, k++ * .618f % 1, chao);
        }
    }

    // ---------- marks on a body ----------

    static final class Riscos {
        final Lote l = new Lote("by_risco", UltGl.ALFA, 0, () -> fio(8), A, 4, B, 4, C, 2);

        void um(float agora, Vector3f p, Vector3f d, float comp, float w, float t, float dura) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, d.x, d.y, d.z, comp, dura, w);
        }
    }

    // ---------- the flower of light ---------- tom: 0 pink, 1 the kido's blue, 2 white

    static final class Flor {
        private static Mesh m;
        private final Vals u = new Vals();
        private final float t, dura, gira;
        private final int tom;

        Flor(Vector3f p, float raio, float t, float dura, int tom, float gira) {
            this.t = t;
            this.dura = dura;
            this.tom = tom;
            this.gira = gira;
            u.set("uPo", p.x, p.y, p.z, raio);
        }

        void desenha(UltAto a, float agora) {
            float q = (agora - t) / dura;
            if (q > 0 && q < 1) {
                if (m == null) {
                    m = placa();
                }
                a.desenha("by_flor", m, 0, UltGl.ALFA, u.set("uX", q, 0, gira, tom));
            }
        }
    }

    // ---------- the cut ---------- n: the normal of its plane, f: ahead

    static final class Talho {
        private static Mesh m;
        private final Vals u = new Vals();
        private final float t, gira, dura, sem;
        private final boolean branco;

        Talho(Vector3f c, Vector3f n, Vector3f f, float raio, float arco, float larg, float gira, float dura, float t, float sem, int lado, boolean branco) {
            this.t = t;
            this.gira = gira;
            this.dura = dura;
            this.sem = sem;
            this.branco = branco;
            n = new Vector3f(n).normalize();
            Vector3f x = new Vector3f(f).sub(new Vector3f(n).mul(f.dot(n))).normalize(), z = new Vector3f(x).cross(n);
            u.mat("modelMatrix", new Matrix4f(x.x, x.y, x.z, 0, n.x, n.y, n.z, 0, z.x, z.y, z.z, 0, c.x, c.y, c.z, 1)).set("uTa", raio, arco, larg, lado);
        }

        void desenha(UltAto a, float agora) {
            float q = agora - t;
            if (q <= 0 || q >= gira + dura) {
                return;
            }
            if (m == null) {
                m = grade(110, 8, (i, j) -> p(i, Math.pow(j, 1.6), 0));
            }
            float k = UltAto.cl(q / gira, 0, 1);
            a.desenha("by_talho", m, 0, UltGl.ALFA, u.set("uTb", 1 - (1 - k) * (1 - k), UltAto.cl((q - gira * .6f) / dura, 0, 1), sem, branco ? 1 : 0));
        }
    }

    // ---------- the Byakurai ----------

    static final class Raio {
        private final Vals u = new Vals();
        private final Lote l = new Lote("by_raio", UltGl.ALFA, 0, () -> cano(64, 6), A, 4, B, 4);
        private final Lote halo = new Lote("by_raio", UltGl.ALFA, 0, () -> cano(64, 6), A, 4, B, 4);

        Raio(Sorte r, int galhos) {
            um(l, .050f, 0, 0, .1f, 0, 1, 0, 0);
            for (int i = 0; i < 3; i++) {
                um(l, .017f + .008f * r.f(), .13f + .07f * i, 1.3f + r.f() * 1.5f, r.f(), 0, 1, 0, 0);
            }
            for (int i = 0; i < galhos; i++) {
                float a = .1f + .8f * r.f();
                um(l, .014f + .008f * r.f(), .12f, .6f, r.f(), a, Math.min(1, a + .05f + .09f * r.f()), (r.f() < .5f ? -1 : 1) * (.5f + .8f * r.f()), 1);
            }
            um(halo, .26f, 0, 0, .1f, 0, 1, 0, 0);
        }

        private static void um(Lote l, float... v) {
            l.mais(0, 0, 1.0e6f, v);
        }

        // frente and tras: where along the way it starts and ends now; vida: how much of it is left
        void desenha(UltAto a, float t, Vector3f de, Vector3f para, float frente, float tras, float vida, float grossa) {
            if (de.distanceSquared(para) < .01f || vida <= 0) {
                return;
            }
            u.set("uA", de.x, de.y, de.z).set("uB", para.x, para.y, para.z).set("uR4", frente, tras, vida, grossa);
            halo.desenha(a, t, u.set("uHa", 1), UltGl.ALFA);
            l.desenha(a, t, u.set("uHa", 0), UltGl.ALFA);
        }

        void livra() {
            l.livra();
            halo.livra();
        }
    }

    // ---------- the Danku ----------

    static final class Parede {
        private static Mesh m;
        private final Vals u = new Vals();
        private final float[] bate = new float[12];

        Parede(Vector3f c, float rx, float rz, float w, float h, float e) {
            u.set("uPa", w, h, e, 0).mat("modelMatrix", new Matrix4f().translation(c).rotateY((float) Math.atan2(rx, rz))).set("uHi", bate);
        }

        // hits: where on it (x to the left of him, y up) and when
        void desenha(UltAto a, float t, float sobe, float some, List<float[]> hits) {
            if (some >= 1) {
                return;
            }
            if (m == null) {
                m = caixote();
            }
            for (int i = 0; i < 3; i++) {
                int j = hits.size() - 1 - i;
                bate[i * 4 + 2] = -1;
                bate[i * 4 + 3] = 0;
                if (j >= 0 && t - hits.get(j)[2] < 1.6f) {
                    float[] h = hits.get(j);
                    bate[i * 4] = h[0];
                    bate[i * 4 + 1] = h[1];
                    bate[i * 4 + 2] = t - h[2];
                    bate[i * 4 + 3] = 1;
                }
            }
            a.desenha("by_parede", m, 0, UltGl.ALFA, u.set("uK", t).set("uPb", sobe, 0, 0, 0).set("uSo", some));
        }

        // a box of side one with a normal for each face
        private static Mesh caixote() {
            float[] p = new float[72], n = new float[72];
            int[] ix = new int[36];
            for (int f = 0; f < 6; f++) {
                int e = f / 2, s = f % 2 * 2 - 1;
                for (int k = 0; k < 4; k++) {
                    int o = (f * 4 + k) * 3;
                    p[o + e] = s * .5f;
                    p[o + (e + 1) % 3] = (k == 1 || k == 2 ? 1 : -1) * .5f;
                    p[o + (e + 2) % 3] = (k > 1 ? 1 : -1) * .5f;
                    n[o + e] = s;
                }
                int b = f * 4;
                System.arraycopy(new int[] {b, b + 1, b + 2, b, b + 2, b + 3}, 0, ix, f * 6, 6);
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, n);
        }
    }

    // ---------- the Hakuteiken's wings ----------

    static final class Asas {
        private static Mesh penas, aro;
        private static int quantas;
        private static final double[][] BRACO = {{.10, .06}, {.62, .52}, {1.42, .98}, {1.86, 1.06}};
        private final Vals u = new Vals();

        private static double[] osso(double q) {
            double x = q * 3;
            int i = Math.min(2, (int) x);
            return new double[] {BRACO[i][0] + (BRACO[i + 1][0] - BRACO[i][0]) * (x - i), BRACO[i][1] + (BRACO[i + 1][1] - BRACO[i][1]) * (x - i)};
        }

        private static double mx(double a, double b, double k) {
            return a + (b - a) * k;
        }

        // 86 feathers in three rows on each side, as a bird's: root, angle, length | curve, width, side, its dice
        private static Mesh penas() {
            Sorte r = new Sorte(41);
            List<double[]> l = new ArrayList<>();
            for (int s = 1; s >= -1; s -= 2) {
                for (int i = 0; i < 11; i++) {
                    double q = i / 10.0, b[] = osso(.70 + .30 * q);
                    l.add(new double[] {b[0], b[1], mx(-1.02, 1.02, Math.pow(q, 1.15)) + .05 * (r.d() - .5), mx(1.75, 2.35, Math.sin(Math.PI * (.25 + q * .5))) * (.95 + .1 * r.d()), mx(.34, .16, q), .155 + .03 * r.d(), s, q * .6 + .4 * r.d()});
                }
                for (int i = 0; i < 12; i++) {
                    double q = i / 11.0, b[] = osso(.10 + .60 * q);
                    l.add(new double[] {b[0], b[1], mx(-1.62, -1.08, q) + .07 * (r.d() - .5), mx(.95, 1.70, q) * (.93 + .14 * r.d()), .22, .15 + .03 * r.d(), s, r.d()});
                }
                for (int i = 0; i < 20; i++) {
                    double q = i / 19.0, b[] = osso(.05 + .93 * q);
                    l.add(new double[] {b[0], b[1] + .05, mx(-1.45, .55, q * q) + .16 * (r.d() - .5), mx(.40, .72, q) * (.85 + .3 * r.d()), .30, .10 + .03 * r.d(), s, r.d()});
                }
            }
            quantas = l.size();
            float[] a = new float[quantas * 4], b = new float[quantas * 4];
            for (int i = 0; i < quantas; i++) {
                for (int k = 0; k < 4; k++) {
                    a[i * 4 + k] = (float) l.get(i)[k];
                    b[i * 4 + k] = (float) l.get(i)[k + 4];
                }
            }
            return grade(9, 4, (i, j) -> p(i, j * 2 - 1, 0)).each(A, 4, a).each(B, 4, b);
        }

        // m: the body's own place; abre how open, bate how far up they beat, some how much of them is gone
        void desenha(UltAto a, float t, Matrix4f m, float abre, float bate, float some, float coroa) {
            if (penas == null) {
                penas = penas();
                aro = placa();
            }
            u.set("uK", t).mat("uM", new Matrix4f(m).translate(0, .50f, -.42f)).set("uX", coroa, t * .3f, 1 - some, 0);
            a.desenha("by_coroa", aro, 0, UltGl.ALFA, u);
            u.mat("uM", m).set("uA4", abre, bate, some, 1);
            a.desenha("by_asa", penas, quantas, UltGl.ALFA, u);
        }
    }

    // ---------- the cherry flower the petals open into ----------

    interface Chao {
        float em(float x, float z);
    }

    // n petals leaving c in the plane of e, in five lobes; f how fast, abre how much it comes ahead
    static void flor(Soltas l, Sorte r, float agora, Vector3f c, Vector3f e, int n, float t, float f, float junto, float abre, float dura, float z, float freio, Chao chao) {
        Vector3f x = new Vector3f(.13f, 1, .21f).cross(e).normalize(), y = new Vector3f(e).cross(x);
        for (int i = 0; i < n; i++) {
            double a = r.d() * 2 * Math.PI, lobo = .42 + .58 * Math.pow(Math.abs(Math.cos(a * 2.5)), .8), m = Math.pow(r.d(), .42), v = f * lobo * m;
            Vector3f p = v3(r.d() - .5, r.d() - .5, r.d() - .5).mul(junto).add(c);
            Vector3f q = new Vector3f(x).mul((float) (Math.cos(a) * v)).add(new Vector3f(y).mul((float) (Math.sin(a) * v))).add(new Vector3f(e).mul((float) (abre * (1 - m) * v * (r.d() - .2) + (r.d() - .5) * .9)));
            float k = r.f();
            l.um(agora, p, q, t + .03f * r.f(), dura * (.55f + .6f * r.f()), z * (.6f + .9f * k * k), freio, .5f + .9f * r.f(), chao.em(p.x + q.x / freio, p.z + q.z / freio));
        }
    }
}
