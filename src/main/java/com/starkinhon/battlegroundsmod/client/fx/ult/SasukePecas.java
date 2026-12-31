// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.EscModel;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// What Sasuke's moves are made of (forja/sasuke-remake/site/golpes/pecas.js, senbon.js and dragao.js, approved 2026-12-31): lightning
// picked branch by branch, the handful of light of the Chidori, fire that cools, the needles, the clouds and the dragon of the Kirin.
final class SasukePecas {
    static final float[] BRASA_A = {1.8f, 1.45f, .7f}, BRASA_B = {1.25f, .55f, .06f}, BRASA_D = {.42f, .05f, .01f};

    private SasukePecas() {
    }

    static float ha(double n) {
        return VegetaPecas.ha(n);
    }

    static Vector3f v3(double x, double y, double z) {
        return VegetaPecas.v3(x, y, z);
    }

    // ---------- lightning ----------

    interface Chao {
        float em(float x, float z);
    }

    // How one bolt is: s which of them (the same s gives the same bolt), w its thickness at the root.
    static final class Fio {
        float w, tor = .2f, fim = .35f, luz = 1, q = 1, alto = .05f, pula;
        final double s;
        int ord = 4, galhos = 2;
        Chao chao;
        Vector3f arco;

        Fio(double s, double w) {
            this.s = s;
            this.w = (float) w;
        }

        // how much it breaks, how many branches, how lit
        Fio jeito(double tor, int galhos, double luz) {
            this.tor = (float) tor;
            this.galhos = galhos;
            this.luz = (float) luz;
            return this;
        }

        // how much of it has grown, how many times it is broken in two
        Fio cresce(double q, int ord) {
            this.q = (float) Math.min(1, q);
            this.ord = ord;
            return this;
        }

        // it runs along the ground, this high over it, with jumps
        Fio chao(Chao c, double alto, double pula) {
            chao = c;
            this.alto = (float) alto;
            this.pula = (float) pula;
            return this;
        }

        Fio arco(double x, double y, double z) {
            arco = v3(x, y, z);
            return this;
        }

        // how thick its end still is
        Fio fim(double f) {
            fim = (float) f;
            return this;
        }
    }

    // All the bolts of one frame in one mesh, made again every frame (they hang from a hand, a body, the ground).
    static final class Relampago {
        private static final int LADO = 5;
        private static final float[] CO = new float[LADO], SI = new float[LADO];

        static {
            for (int j = 0; j < LADO; j++) {
                CO[j] = (float) Math.cos(j / (double) LADO * 2 * Math.PI);
                SI[j] = (float) Math.sin(j / (double) LADO * 2 * Math.PI);
            }
        }

        private final int max;
        private final float[] p, d, t;
        private final int[] ix;
        private int n, i;
        private Mesh m;
        private final Vals u = new Vals().set("uCor", .50f, .95f, 1.55f).set("uFundo", .10f, .42f, 1.25f);

        Relampago(int max) {
            this.max = max;
            p = new float[max * 3];
            d = new float[max * 3];
            t = new float[max * 4];
            ix = new int[max * 6];
        }

        void comeca() {
            n = i = 0;
        }

        void risca(Vector3f a, Vector3f b, Fio o) {
            float l = a.distance(b);
            if (l < .02f || o.luz < .02f) {
                return;
            }
            Sorte r = new Sorte((int) (long) (o.s * 7919));
            galha(r, caminho(r, a, b, o.ord, o.tor, o.arco), o.w, l, o.galhos, o.luz, o.q, o, 0);
        }

        private void galha(Sorte r, Vector3f[] pts, float w, float l, int galhos, float luz, float q, Fio o, int nivel) {
            if (o.chao != null) {
                for (Vector3f c : pts) {
                    c.y = o.chao.em(c.x, c.z) + o.alto + o.pula * r.f();
                }
            }
            tubo(pts, w, w * o.fim, luz, q);
            int fim = pts.length - 1;
            for (int g = 0; g < galhos; g++) {
                int k = 1 + (int) ((.08 + .72 * r.d()) * (pts.length - 2));
                float r0 = r.f(), r1 = r.f(), r2 = r.f(), r3 = r.f(), foi = k / (float) fim, len = l * (.16f + .30f * r0) * (1.1f - .6f * foi);
                Vector3f a = pts[k], b = pts[Math.min(k + 1, fim)];
                Vector3f v = new Vector3f(b).sub(a).normalize().mul(.5f).add(new Vector3f(pts[fim]).sub(pts[0]).normalize().mul(.55f));
                v.add(new Vector3f(r1 * 2 - 1, (r2 * 2 - 1) * (o.chao != null ? 0 : 1), r3 * 2 - 1).normalize().mul(.95f)).normalize();
                Vector3f[] outro = caminho(r, a, v.mul(len).add(a), 3, o.tor * 1.15f, null);
                float qq = Math.max(0, Math.min(1, (q - foi) / .35f));
                if (qq > 0) {
                    galha(r, outro, w * .52f, len, nivel < 1 && r.d() < .6 ? 1 : 0, luz * .8f, qq, o, nivel + 1);
                }
            }
        }

        // From a to b, broken in the middle ord times, each piece off its way by a part of its length.
        static Vector3f[] caminho(Sorte r, Vector3f a, Vector3f b, int ord, float tor, Vector3f arco) {
            int n = 1 << ord;
            Vector3f[] p = new Vector3f[n + 1];
            p[0] = new Vector3f(a);
            p[n] = new Vector3f(b);
            float k = tor * a.distance(b);
            for (int passo = n; passo > 1; passo /= 2) {
                for (int j = 0; j < n; j += passo) {
                    Vector3f m = new Vector3f(p[j]).lerp(p[j + passo], .5f + (r.f() - .5f) * .34f);
                    m.x += (r.f() * 2 - 1) * k;
                    m.y += (r.f() * 2 - 1) * k;
                    m.z += (r.f() * 2 - 1) * k;
                    p[j + passo / 2] = m;
                }
                k *= .56f;
            }
            if (arco != null) {
                for (int j = 0; j <= n; j++) {
                    float f = j / (float) n;
                    p[j].fma(4 * f * (1 - f), arco);
                }
            }
            return p;
        }

        private void tubo(Vector3f[] pts, float w0, float w1, float luz, float q) {
            int c = pts.length;
            if (n + (c + 1) * LADO > max || luz < .02f) {
                return;
            }
            float f = q * (c - 1);
            int ult = Math.min(c - 1, (int) Math.ceil(f)), base = n;
            Vector3f x = null, e = new Vector3f(), z = new Vector3f(), o = new Vector3f();
            for (int k = 0; k <= ult; k++) {
                o.set(pts[k]);
                if (k == ult && f < k) {
                    o.set(pts[k - 1]).lerp(pts[k], f - (k - 1));
                }
                e.set(pts[Math.min(k + 1, c - 1)]).sub(pts[Math.max(k - 1, 0)]);
                if (e.lengthSquared() < 1.0e-9f) {
                    e.set(0, 1, 0);
                }
                e.normalize();
                if (x == null) {
                    x = (Math.abs(e.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(e).normalize();
                } else {
                    x.fma(-x.dot(e), e).normalize();
                }
                e.cross(x, z);
                float foi = k / (float) (c - 1), w = (w0 + (w1 - w0) * foi) * (k == ult ? .15f : 1);
                for (int j = 0; j < LADO; j++, n++) {
                    p[n * 3] = o.x;
                    p[n * 3 + 1] = o.y;
                    p[n * 3 + 2] = o.z;
                    d[n * 3] = x.x * CO[j] + z.x * SI[j];
                    d[n * 3 + 1] = x.y * CO[j] + z.y * SI[j];
                    d[n * 3 + 2] = x.z * CO[j] + z.z * SI[j];
                    t[n * 4] = w;
                    t[n * 4 + 1] = luz;
                    t[n * 4 + 2] = foi;
                    if (k < ult) {
                        int a = base + k * LADO + j, b = base + k * LADO + (j + 1) % LADO;
                        ix[i++] = a;
                        ix[i++] = a + LADO;
                        ix[i++] = b;
                        ix[i++] = b;
                        ix[i++] = a + LADO;
                        ix[i++] = b + LADO;
                    }
                }
            }
        }

        void desenha(UltAto a) {
            if (i == 0) {
                return;
            }
            if (m == null) {
                m = new Mesh(ix).data(0, 3, p).data(1, 3, d).data(4, 4, t);
            }
            m.change(0, n * 3);
            m.change(1, n * 3);
            m.change(4, n * 4);
            m.muda(i);
            a.desenha("sk_relampago", m, 0, UltGl.VEU, u.set("uCapa", 0));
            a.desenha("sk_relampago", m, 0, UltGl.ALFA, u.set("uCapa", 1));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    interface Vivo {
        void um(int i, double s, float idade);
    }

    // n bolts that live two to four ticks each and are born again with another shape: s which one it is now, idade 0 to 1.
    static void vivos(float t, int n, double sem, int vida, Vivo f) {
        for (int i = 0; i < n; i++) {
            double d = (vida + i % 3) / 20.0, q = t / d + ha(i * 3.1 + sem), c = Math.floor(q);
            f.um(i, sem * 131 + i * 17.3 + c * 5.71, (float) (q - c));
        }
    }

    static void vivos(float t, int n, double sem, Vivo f) {
        vivos(t, n, sem, 2, f);
    }

    static float apaga(float a) {
        return a < .35f ? 1 : 1 - UltAto.su((a - .35f) / .65f);
    }

    static float pisca(float t) {
        return ha(Math.floor(t * 20) * 1.37);
    }

    // any way at all, from the three numbers after s
    static Vector3f sorteado(double s) {
        return v3(ha(s) * 2 - 1, ha(s + 1) * 2 - 1, ha(s + 2) * 2 - 1).normalize();
    }

    // ---------- light in the air ----------

    static final class Clarao {
        private final Malha m = new Malha(() -> UltGl.ball(6, false));
        private final Vals u = new Vals();

        Clarao(float... cor) {
            u.set("uCor", cor).set("uPiso", -9999);
        }

        void desenha(UltAto a, Vector3f p, float r, float k) {
            if (k > .004f && r > .01f) {
                a.desenha("sk_clarao", m.da(), 0, UltGl.ALFA, u.set("uC", p.x, p.y, p.z, r).set("uJ", k));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the handful of light ----------

    static final class Miolo {
        private final Malha m = new Malha(() -> UltGl.ball(14, false));
        private final Vals u = new Vals();
        private final Clarao luz = new Clarao(.22f, .60f, 1.35f);

        void desenha(UltAto a, float t, Vector3f p, float r, float forca) {
            if (r <= .01f) {
                return;
            }
            double b = Math.floor(t * 20);
            u.set("uC", p.x, p.y, p.z, r).set("uK", (float) (b * 1.371 % 50)).set("uForte", forca);
            a.desenha("sk_miolo", m.da(), 0, UltGl.VEU, u.set("uCapa", 0));
            a.desenha("sk_miolo", m.da(), 0, UltGl.ALFA, u.set("uCapa", 1));
            luz.desenha(a, p, r * (4.4f + .7f * (float) Math.sin(b * 2.1)), .42f * forca);
        }

        void livra() {
            m.livra();
            luz.livra();
        }
    }

    // ---------- slivers of light ----------

    static final class Fagulhas {
        final Lote l;
        private final float rabo;

        // cai: how fast they fall; freia: how fast they stop; rabo: how long they get with their speed
        Fagulhas(float cai, float freia, float rabo, float[] a, float[] b, float[] d) {
            this.rabo = rabo;
            l = new Lote("sk_fagulha", UltGl.SOLIDA, 0, SasukePecas::lasca, 9, 4, 10, 4, 6, 2);
            l.u.set("uCai", cai).set("uFreia", freia).set("uA", a).set("uB", b).set("uD", d);
        }

        Fagulhas(float cai, float freia, float rabo) {
            this(cai, freia, rabo, new float[] {1.9f, 2, 2.1f}, new float[] {.45f, .95f, 1.6f}, new float[] {.05f, .22f, .8f});
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float g) {
            l.mais(agora, t, dura, p.x, p.y, p.z, dura, v.x, v.y, v.z, t, g, rabo);
        }
    }

    private static Mesh lasca() {
        return new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }

    // ---------- fire ----------

    // Tongues, each with a shape of its own, fat below and pointed the way they go.
    static final class Labaredas {
        final Lote l;
        private final float sem;
        private int k;

        // det: how fine each one is
        Labaredas(float sem, int det, float freia) {
            this.sem = sem;
            l = new Lote("sk_labareda", UltGl.ALFA, 0, () -> UltGl.ball(det, false), 9, 4, 10, 4, 6, 4, 8, 3);
            l.u.set("uFreia", freia);
        }

        // est: how long; q: how hot; sobe: how it rises; jato: it is being blown out
        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float r, float est, float q, float sobe, boolean jato) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 1.71 + sem + 3), v.x, v.y, v.z, t, dura, r, est, q, sobe, 1, jato ? 1 : 0);
        }
    }

    static final class BolaFogo {
        private final Malha m = new Malha(() -> Fogo.tubo(48, 40));
        private final Vals u = new Vals();
        private final Clarao luz = new Clarao(1, .46f, .06f);

        // cauda: how long its tail is, in radii; corre: how far its flames have run; morre: 1 = gone
        void desenha(UltAto a, Vector3f p, Vector3f d, float r, float cauda, float corre, float morre) {
            if (r <= .02f || morre >= 1) {
                return;
            }
            u.set("uDe", p.x, p.y, p.z).set("uDi", d.x, d.y, d.z).set("uF", r, cauda, corre, morre);
            for (int c = 0; c < 3; c++) {
                a.desenha("sk_bola", m.da(), 0, UltGl.ALFA, u.set("uCapa", c));
            }
            luz.desenha(a, p, r * 3.3f, .42f * (1 - morre));
        }

        void livra() {
            m.livra();
            luz.livra();
        }
    }

    // ---------- the needles ----------

    static final class Agulhas {
        private final float[] a = new float[36], b = new float[36], c = new float[36];
        private Mesh m;
        private int n;
        private final Vals u = new Vals();

        void comeca() {
            n = 0;
        }

        // p its point, d its way, l how long, g how thick, s which one it is, morte how much of it broke off
        void uma(Vector3f p, Vector3f d, float l, float g, float s, float morte) {
            if (n >= 9 || morte >= 1 || g <= .0005f) {
                return;
            }
            int o = n++ * 4;
            System.arraycopy(new float[] {p.x, p.y, p.z, 1}, 0, a, o, 4);
            System.arraycopy(new float[] {d.x, d.y, d.z, 0}, 0, b, o, 4);
            System.arraycopy(new float[] {l, g, s, morte}, 0, c, o, 4);
        }

        void desenha(UltAto ato, float t) {
            if (n == 0) {
                return;
            }
            if (m == null) {
                float[] z = {0, .35f, .72f, 1}, r = {.15f, 1, .72f, 0}, p = new float[72];
                int[] ix = new int[108];
                int q = 0;
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 6; j++) {
                        double g = j / 6.0 * 2 * Math.PI;
                        int k = i * 6 + j, l = i * 6 + (j + 1) % 6;
                        p[k * 3] = (float) Math.cos(g) * r[i];
                        p[k * 3 + 1] = (float) Math.sin(g) * r[i];
                        p[k * 3 + 2] = z[i];
                        if (i < 3) {
                            for (int x : new int[] {k, k + 6, l, l, k + 6, l + 6}) {
                                ix[q++] = x;
                            }
                        }
                    }
                }
                m = new Mesh(ix).data(0, 3, p).each(9, 4, a).each(10, 4, b).each(6, 4, c);
            }
            m.change(9, n * 4);
            m.change(10, n * 4);
            m.change(6, n * 4);
            ato.desenha("sk_agulha", m, n, UltGl.SOLIDA, u.set("uK", t));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the clouds ----------

    static final class Nuvem {
        private final Malha m;
        private final int n;
        private final Vals u = new Vals();

        Nuvem(Sorte r, int n) {
            this.n = n;
            float[] a = new float[n * 4], b = new float[n * 4];
            for (int i = 0; i < n; i++) {
                float d = (float) (i < 9 ? 2.6 * Math.sqrt(r.d()) : 2.5 + 8.6 * Math.sqrt(r.d())), k = d / 11;
                a[i * 4] = i * 2.4f + r.f() * .7f;
                a[i * 4 + 1] = d;
                a[i * 4 + 2] = (r.f() - .4f) * 1.8f * (1.2f - k);
                b[i * 4] = (3.3f - 1.3f * k) * (.75f + .55f * r.f());
                b[i * 4 + 1] = .55f * (.75f * k + .25f * r.f());
                b[i * 4 + 2] = r.f();
                b[i * 4 + 3] = r.f();
            }
            m = new Malha(() -> UltGl.ball(9, false).each(9, 4, a).each(10, 4, b));
        }

        // l1, l2: the two lights inside (place and strength)
        void desenha(UltAto a, float t, Vector3f c, float nasce, float morre, float[] l1, float[] l2) {
            if (nasce > 0 && morre < 1) {
                a.desenha("sk_nuvem", m.da(), n, UltGl.SOLIDA, u.set("uK", t).set("uCe", c.x, c.y, c.z).set("uNasce", nasce).set("uMorre", morre).set("uL1", l1).set("uL2", l2));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the way something went ----------

    // A ribbon between two points of a body, put down frame by frame.
    static final class Rastro {
        private static final int MAX = 90;
        private final float[] p = new float[MAX * 6], q = new float[MAX * 4];
        private final int[] ix = new int[MAX * 6];
        private int n, i;
        private float fim = -1;
        private final float dura;
        private Mesh m;
        private final Vals u = new Vals();

        // fio: thin at both sides (the eyes), or an edge of wind
        Rastro(float dura, float forte, boolean fio, float[] a, float[] b) {
            this.dura = dura;
            u.set("uDur", dura).set("uForte", forte).set("uFio", fio ? 1 : 0).set("uA", a).set("uB", b);
        }

        void mais(Vector3f a, Vector3f b, float t, boolean novo) {
            if (n >= MAX) {
                return;
            }
            System.arraycopy(new float[] {a.x, a.y, a.z, b.x, b.y, b.z}, 0, p, n * 6, 6);
            System.arraycopy(new float[] {t, 0, t, 1}, 0, q, n * 4, 4);
            if (n > 0 && !novo) {
                int k = (n - 1) * 2;
                for (int x : new int[] {k, k + 2, k + 1, k + 1, k + 2, k + 3}) {
                    ix[i++] = x;
                }
            }
            n++;
            fim = t + dura;
        }

        void desenha(UltAto a, float t) {
            if (i == 0 || t > fim) {
                return;
            }
            if (m == null) {
                m = new Mesh(ix).data(0, 3, p).data(3, 2, q);
            }
            m.change(0, n * 6);
            m.change(3, n * 4);
            m.muda(i);
            a.desenha("sk_rastro", m, 0, UltGl.ALFA, u.set("uK", t));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the air lit round the big bolt ----------

    static final class Coluna {
        private final Malha m = new Malha(() -> UltGl.tube(32, 1).molda(p -> p[1] += .5f));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, Vector3f p, float alto, float r, float k) {
            if (k > .01f) {
                a.desenha("sk_coluna", m.da(), 0, UltGl.ALFA, u.set("uP", p.x, p.y, alto, r).set("uF", p.z, k, 0, 0).set("uK", (float) Math.floor(t * 20)));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the eyes ----------

    static final class Olhar {
        private final Malha m = new Malha(UltGl::quad);
        private final Vals u = new Vals();

        void desenha(UltAto a, float abre, float giro, float brilho) {
            Olhos.quer(a.dono);
            Matrix4f r = abre <= .02f ? null : Olhos.rosto(a, a.dono);
            if (r == null || a.entidade() == null) {
                return;
            }
            UltGl.texture("uSkin", Olhos.pele(a.entidade()));
            u.set("uAbre", abre).set("uGiro", giro).set("uBri", brilho);
            for (int s = -1; s <= 1; s += 2) {
                a.desenha("sk_olho", m.da(), 0, UltGl.PUXA, u.mat("modelMatrix", new Matrix4f(r).translate(1.5f * s, 2, 4.03f).scale(.5f, 1, 1)));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the dragon ----------

    // The sculpture the game already has (EscModel "kirin") on the very pose of NrFx.kirinBody, with the new paint.
    static final class Dragao {
        private static final int NB = 21;
        private static final float K = 1.7f, VOLTA = 5.5f;
        final Vector3f[] espinha = new Vector3f[NB];
        float op;
        private boolean ha;
        private float t;
        private final Vector3f onde = new Vector3f();
        private final Vals u = new Vals();

        // a: ticks since it shows (22 looking down, 6 falling); ceu: the middle of the clouds; alvo: where it falls
        void poe(float t, float a, Vector3f ceu, Vector3f alvo) {
            float fa = a - 22;
            ha = a > 0 && fa < 14;
            EscModel m = ha ? EscModel.get("kirin") : null;
            if (m == null) {
                ha = false;
                return;
            }
            this.t = t;
            float k20 = t * 20, ruge = UltAto.su((a - 8.4f) / 4) * (1 - UltAto.su((a - 17.2f) / 4)), puxa = UltAto.su((a - 16) / 6), k = UltAto.su(a / 15.4f);
            boolean voa = fa > 0;
            Vector3f de = new Vector3f(ceu).add(0, -4, 0), way = new Vector3f(alvo).sub(de);
            float longe = way.length(), queda = voa ? -1 + 2 * UltAto.su(fa / 2.5f) : -puxa;
            way.div(longe);
            float go = voa ? fa / 6 * longe - 2.6f * (1 - UltAto.su(fa / 3)) : -9 * (1 - k) + 1.2f * ruge - 2.6f * puxa;
            float boca = voa ? .3f + .6f * UltAto.su(fa / 3) : .18f + (.72f + .05f * AtoGoku.sin(k20 * 2.6f)) * ruge + .12f * puxa;
            onde.set(de);
            java.util.function.Function<Float, Vector3f> at = d -> {
                float g = go - d * K;
                Vector3f p;
                if (g >= 0) {
                    p = new Vector3f(way).mul(g);
                } else if (g > -4) {
                    float s = UltAto.su(-g / 4);
                    p = new Vector3f(VOLTA * .12f * s * s, -g * .85f, 0);
                } else {
                    float an = (-g - 4) / VOLTA;
                    p = v3(VOLTA * (.12 + 1 - Math.cos(an)), 3.4 + .6 * Math.sin(an * 1.3), VOLTA * Math.sin(an));
                }
                float w = AtoGoku.sin(d * .9f - k20 * .55f) * .55f * UltAto.su(d / 3) * (1 - .6f * Math.max(0, queda));
                return p.add(w, 0, w * .6f).div(K);
            };
            m.rest();
            m.spine(NB, at, new Vector3f(1, 0, 0));
            for (int i = 0; i < NB; i++) {
                espinha[i] = at.apply(.35f + i * EscModel.SPINE_STEP).mul(K).add(de);
            }
            m.bone("jaw").turn.rotationX(boca + AtoGoku.sin(k20 * 2.1f) * .04f);
            float q = Math.max(0, queda), r = Math.max(0, -queda);
            for (int s = -1; s <= 1; s += 2) {
                String n = s > 0 ? "E" : "D";
                m.bone("p" + n).turn.rotationXYZ(.55f + .25f * AtoGoku.sin(k20 * .5f + s) * (1 - Math.abs(queda)) + .35f * r - 1.25f * q, 0, s * (.1f + .25f * q));
                m.bone("m" + n).turn.rotationX(-.5f - .5f * r + .75f * q);
                m.bone("b" + n).turn.rotationXYZ(AtoGoku.sin(k20 * .37f + s) * .15f, AtoGoku.sin(k20 * .29f + s) * .2f, 0);
            }
            m.solve();
            op = k * (1 - UltAto.su((fa - 7) / 7));
        }

        boolean aparece() {
            return ha && op > .02f;
        }

        void desenha(UltAto a) {
            EscModel m = aparece() ? EscModel.get("kirin") : null;
            if (m == null) {
                return;
            }
            u.set("uDr", onde.x, onde.y, onde.z, K).set("Time", t).set("A", 1).set("Op", op).set("Sem", (float) Math.floor(t * 10) % 17);
            capa(a, m, UltGl.FUNDURA, -1, 0);
            capa(a, m, UltGl.ALFA, 0, 0);
            capa(a, m, UltGl.SOMA, 1, .26f);
            capa(a, m, UltGl.SOMA, 2, .10f);
        }

        private void capa(UltAto a, EscModel m, int modo, int passe, float gorda) {
            u.set("uPasse", passe).set("uGorda", gorda);
            m.pecas((mat, x, y, vbo) -> {
                // no light round its teeth, throat and eyes
                if (passe <= 0 || mat < 3 || mat > 5) {
                    UltGl.alheia("sk_dragao", modo, a.v, u.set("Mat", mat).mat("uOa", x).mat("uOb", y), () -> {
                        vbo.bind();
                        vbo.draw();
                    });
                }
            });
        }
    }
}
