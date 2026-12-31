// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// What Nobara's moves are made of (forja/nobara-remake/site/golpes/nb.js): cursed energy of an electric cyan with a light heart inside
// a black shell all chipped, needles, barbed thorns, crooked veins, shards, iron nails and the straw doll. Most pieces come in three
// layers of one shape (uCapa): 0 the body, 1 the torn black shell, 2 the soft light behind it.
final class NobaraPecas {
    private static final double PI = Math.PI;

    private NobaraPecas() {
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // d + k * e, a new one
    static Vector3f mais(Vector3f p, Vector3f d, double k) {
        return new Vector3f(d).mul((float) k).add(p);
    }

    // A way to go inside a cone round d.
    static Vector3f cone(Sorte r, Vector3f d, double abre) {
        double a = r.d() * 2 * PI, c = 1 - r.d() * (1 - Math.cos(abre)), s = Math.sqrt(1 - c * c);
        Vector3f o = new Vector3f(d).normalize(), x = v3(.13, 1, .21).cross(o).normalize(), z = new Vector3f(o).cross(x);
        return o.mul((float) c).add(x.mul((float) (s * Math.cos(a)))).add(z.mul((float) (s * Math.sin(a))));
    }

    // ---------- the shapes ----------

    // (0 to 1 along, angle round, 0): the shader makes the tube
    private static Mesh grade(int nu, int nv, double exp) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3];
        int[] ix = new int[nu * nv * 6];
        int o = 0, q = 0;
        for (int i = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++) {
                p[o++] = (float) Math.pow(i / (double) nu, exp);
                p[o++] = (float) (j / (double) nv * PI * 2);
                p[o++] = 0;
                if (i < nu && j < nv) {
                    int a = i * (nv + 1) + j;
                    for (int x : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh caco() {
        float[] p = new float[66];
        int[] ix = new int[63];
        for (int i = 0; i < 21; i++) {
            double a = i / 21.0 * 2 * PI;
            p[i * 3 + 3] = (float) Math.cos(a);
            p[i * 3 + 4] = (float) Math.sin(a);
            ix[i * 3 + 1] = 1 + i;
            ix[i * 3 + 2] = 1 + (i + 1) % 21;
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // The nail: a square shank that thins and a beaten head. Its point is at the origin, the head to -y.
    private static Mesh ferro() {
        double[][] anel = {{0, .001, 4}, {-.07, .013, 4}, {-.30, .017, 4}, {-.36, .018, 4}, {-.365, .046, 9}, {-.385, .050, 9}, {-.40, .040, 9}, {-.402, .001, 9}};
        int k = 9;
        Vector3f[][] a = new Vector3f[anel.length][k + 1];
        for (int i = 0; i < anel.length; i++) {
            for (int j = 0; j <= k; j++) {
                double an = j / (double) k * 2 * PI + .3, co = Math.cos(an), si = Math.sin(an);
                double q = anel[i][1] * (anel[i][2] == 4 ? .92 / Math.max(Math.abs(co), Math.abs(si)) : 1 + .07 * Math.sin(an * 3 + i));
                a[i][j] = v3(co * q, anel[i][0], si * q);
            }
        }
        Lados l = new Lados(false);
        for (int i = 0; i < anel.length - 1; i++) {
            for (int j = 0; j < k; j++) {
                l.chato(a[i][j], a[i][j + 1], a[i + 1][j]);
                l.chato(a[i][j + 1], a[i + 1][j + 1], a[i + 1][j]);
            }
        }
        return l.mesh();
    }

    // Loose triangles, each corner with its own way out and colour.
    private static final class Lados {
        private final List<float[]> l = new ArrayList<>();
        private final boolean cor;

        Lados(boolean cor) {
            this.cor = cor;
        }

        void ponta(Vector3f p, Vector3f n, float... c) {
            l.add(new float[] {p.x, p.y, p.z, n.x, n.y, n.z, c.length > 0 ? c[0] : 0, c.length > 0 ? c[1] : 0, c.length > 0 ? c[2] : 0});
        }

        void chato(Vector3f a, Vector3f b, Vector3f c) {
            Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
            if (n.lengthSquared() < 1.0e-14f) {
                return;
            }
            n.normalize();
            ponta(a, n);
            ponta(b, n);
            ponta(c, n);
        }

        Mesh mesh() {
            int q = l.size();
            float[] p = new float[q * 3], n = new float[q * 3], c = new float[q * 3];
            int[] ix = new int[q];
            for (int i = 0; i < q; i++) {
                System.arraycopy(l.get(i), 0, p, i * 3, 3);
                System.arraycopy(l.get(i), 3, n, i * 3, 3);
                System.arraycopy(l.get(i), 6, c, i * 3, 3);
                ix[i] = i;
            }
            Mesh m = new Mesh(ix).data(0, 3, p).data(1, 3, n);
            return cor ? m.data(4, 3, c) : m;
        }
    }

    // ---------- the straw doll: bundles of straw tied with rope, straw by straw ----------

    private static final class Trama {
        private final Lados l = new Lados(true);
        private final Sorte r = new Sorte(131);

        private void fio(Vector3f a, Vector3f b, double w, float[] cor, double bar) {
            Vector3f d = new Vector3f(b).sub(a);
            float c = d.length();
            d.normalize();
            Vector3f x = v3(.3, .2, 1).cross(d).normalize(), z = new Vector3f(d).cross(x);
            Vector3f[][][] e = new Vector3f[4][4][2];
            for (int s = 0; s <= 3; s++) {
                double u = s / 3.0;
                Vector3f q = mais(mais(a, d, c * u), x, Math.sin(PI * u) * bar);
                for (int j = 0; j < 4; j++) {
                    double an = j * PI / 2 + .4;
                    Vector3f n = mais(new Vector3f(x).mul((float) Math.cos(an)), z, Math.sin(an));
                    e[s][j] = new Vector3f[] {mais(q, n, w * (s == 3 ? .5 : 1)), n};
                }
            }
            for (int s = 0; s < 3; s++) {
                for (int j = 0; j < 4; j++) {
                    Vector3f[] p = e[s][j], q = e[s][(j + 1) % 4], t = e[s + 1][j], v = e[s + 1][(j + 1) % 4];
                    for (Vector3f[] k : new Vector3f[][] {p, t, q, q, t, v}) {
                        l.ponta(k[0], k[1], cor);
                    }
                }
            }
        }

        private void feixe(Vector3f a, Vector3f b, int n, double ra, double abreA, double abreB) {
            Vector3f d = new Vector3f(b).sub(a).normalize(), x = v3(.2, .1, 1).cross(d).normalize(), z = new Vector3f(d).cross(x);
            for (int i = 0; i < n; i++) {
                double an = r.d() * 2 * PI, q = ra * Math.sqrt((i + .5) / n);
                Vector3f o = mais(new Vector3f(x).mul((float) (Math.cos(an) * q)), z, Math.sin(an) * q);
                Vector3f p = mais(mais(a, o, .8 + abreA * r.d()), d, -.02 * r.d()), f = mais(mais(b, o, .8 + abreB * r.d()), d, .035 * r.d());
                double w = .0075 + .004 * r.d(), k = .72 + .38 * r.d();
                fio(p, f, w, new float[] {(float) (.86 * k), (float) (.66 * k), (float) (.32 * k)}, (r.d() - .5) * .02);
            }
        }

        private void corda(Vector3f c, double ra, boolean deitada, int voltas) {
            for (int k = 0; k < voltas; k++) {
                for (int i = 0; i < 11; i++) {
                    fio(volta(c, ra, deitada, k, i), volta(c, ra, deitada, k, i + 1.1), .0085, new float[] {.40f, .24f, .12f}, 0);
                }
            }
        }

        private static Vector3f volta(Vector3f c, double ra, boolean deitada, int k, double j) {
            double a = j / 11 * 2 * PI, h = (k + j / 11) * .011 - .01, co = Math.cos(a) * ra, si = Math.sin(a) * ra;
            return (deitada ? v3(co, h, si) : v3(h, co, si)).add(c);
        }

        Mesh boneco() {
            feixe(v3(0, .30, 0), v3(0, -.10, 0), 46, .058, .5, .3);
            feixe(v3(-.17, .085, 0), v3(.17, .085, 0), 30, .032, .6, .6);
            feixe(v3(-.028, -.06, 0), v3(-.075, -.26, .01), 22, .032, 0, .9);
            feixe(v3(.028, -.06, 0), v3(.07, -.27, -.01), 22, .032, 0, .9);
            corda(v3(0, .15, 0), .062, true, 3);
            corda(v3(0, .015, 0), .068, true, 3);
            corda(v3(-.13, .085, 0), .037, false, 2);
            corda(v3(.13, .085, 0), .037, false, 2);
            corda(v3(-.064, -.20, .005), .038, true, 2);
            corda(v3(.062, -.21, -.005), .038, true, 2);
            return l.mesh();
        }
    }

    static final class Palha {
        private final Malha m = new Malha(() -> new Trama().boneco());
        private final Vals u = new Vals();

        // onde: its place, in blocks of its own; energia: how much of it is lit
        void desenha(UltAto a, Matrix4f onde, float energia, float luz) {
            a.desenha("nb_palha", m.da(), 0, UltGl.SOLIDA, u.mat("modelMatrix", onde).set("uQ", energia).set("uLm", luz));
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- iron nails, as many as there are ----------

    static final class Pregos {
        private final Lote l = new Lote("nb_prego", UltGl.SOLIDA, 0, NobaraPecas::ferro, 8, 16, 6, 4);
        private final float[] m = new float[16];

        void comeca() {
            l.zera();
        }

        // p: the point; d: the way it points; quente: how lit by her energy; pal: 0 cyan, 1 blood
        void um(Vector3f p, Vector3f d, float giro, float escala, float quente, float pal, float sem, float luz) {
            Vector3f e = new Vector3f(d).normalize();
            new Matrix4f().translation(p).rotate(new Quaternionf().rotationTo(0, 1, 0, e.x, e.y, e.z)).rotateY(giro).scale(escala).get(m);
            float[] v = java.util.Arrays.copyOf(m, 20);
            v[16] = quente;
            v[17] = pal;
            v[18] = sem;
            v[19] = luz;
            l.mais(0, -1, 1.0e8f, v);
        }

        void desenha(UltAto a, float t) {
            if (!l.vazio()) {
                l.desenha(a, t, l.u, UltGl.SOLIDA);
            }
        }

        void livra() {
            l.livra();
        }
    }

    // ---------- the energy a flying nail wears ----------

    static final class Cometas {
        private static final int MAX = 14;
        private final Malha m = new Malha(() -> grade(40, 14, 1.4));
        private final Vals u = new Vals();
        private final float[] p = new float[MAX * 4], d = new float[MAX * 4], s = new float[MAX * 4];
        private int n;

        void comeca() {
            n = 0;
        }

        void um(Vector3f onde, Vector3f vai, float comprido, float forca, float sem) {
            if (n >= MAX || forca < .01f || comprido < .02f) {
                return;
            }
            Vector3f e = new Vector3f(vai).normalize();
            int i = n++ * 4;
            p[i] = onde.x;
            p[i + 1] = onde.y;
            p[i + 2] = onde.z;
            p[i + 3] = forca;
            d[i] = e.x;
            d[i + 1] = e.y;
            d[i + 2] = e.z;
            d[i + 3] = comprido;
            s[i] = sem;
        }

        void desenha(UltAto a, float t) {
            if (n > 0) {
                u.set("uP", p).set("uD", d).set("uSe", s).set("uK", t % 600).set("uPal", 0);
                for (int c : new int[] {2, 0, 1}) {
                    a.desenha("nb_cometa", m.da(), n, UltGl.ALFA, u.set("uCapa", c));
                }
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- crooked veins ----------

    // From a to b, broken over and over.
    private static List<Vector3f> risco(Vector3f a, Vector3f b, int n, double torto, Sorte r) {
        List<Vector3f> l = new ArrayList<>(List.of(new Vector3f(a), new Vector3f(b)));
        double am = a.distance(b) * torto;
        for (int k = (int) Math.ceil(Math.log(n) / Math.log(2) - 1.0e-6); k > 0; k--) {
            List<Vector3f> m = new ArrayList<>();
            m.add(l.get(0));
            for (int i = 1; i < l.size(); i++) {
                Vector3f d = v3(r.d() - .5, r.d() - .5, r.d() - .5).mul((float) (am * (.6 + .8 * r.d())));
                m.add(new Vector3f(l.get(i - 1)).lerp(l.get(i), .38f + .24f * r.f()).add(d));
                m.add(l.get(i));
            }
            l = m;
            am *= .54;
        }
        return l;
    }

    // corre: seconds till it gets there
    record Veia(int n, double torto, double w, float t, float corre, float dura, int pal, int galhos) {
    }

    static final class Veias {
        private static final int K = 5;

        private record Pedaco(float[] p, float[] n, float[] e, float[] s, float[] t, int aneis, float ini, float fim) {
        }

        private final List<Pedaco> l = new ArrayList<>();
        final Vals u = new Vals().set("uO", 0, 0, 0);
        private float ini = 1.0e9f, fim = -1.0e9f;
        private boolean suja;
        private Mesh m;
        private int cabe;
        private float[] p, n, e, s, tt;
        private int[] ix;

        void uma(Sorte r, Vector3f a, Vector3f b, Veia o) {
            List<Vector3f> c = risco(a, b, o.n, o.torto, r);
            for (int g = 0; g < o.galhos; g++) {
                int i = 1 + (int) (r.d() * (c.size() - 3));
                Vector3f d = new Vector3f(c.get(i + 1)).sub(c.get(i)).normalize().add(v3(r.d() - .5, r.d() - .5, r.d() - .5).mul(1.7f)).normalize();
                double longe = Math.min(.9, a.distance(b)) * (.25 + .5 * r.d());
                float s0 = i / (float) c.size();
                junta(risco(c.get(i), mais(c.get(i), d, longe), 8, .3, r), o, o.w * .6, s0, s0 + .45f, r);
            }
            junta(c, o, o.w, 0, 1, r);
        }

        private void junta(List<Vector3f> c, Veia o, double w, float s0, float s1, Sorte r) {
            int q = c.size(), i3 = 0, i4 = 0;
            Pedaco d = new Pedaco(new float[q * K * 3], new float[q * K * 3], new float[q * K * 3], new float[q * K * 4], new float[q * K * 4], q, o.t, o.t + o.dura);
            float sem = r.f();
            for (int i = 0; i < q; i++) {
                Vector3f o0 = c.get(i), vai = new Vector3f(c.get(Math.min(q - 1, i + 1))).sub(c.get(Math.max(0, i - 1))).normalize(), x = v3(0, 1, 0).cross(vai);
                if (x.lengthSquared() < .02f) {
                    x = v3(1, 0, 0).cross(vai);
                }
                x.normalize();
                Vector3f z = new Vector3f(vai).cross(x);
                float k = i / (q - 1f), g = (float) (w * (1 - .75 * k * k) * (i == 0 || i == q - 1 ? .2 : 1));
                for (int j = 0; j < K; j++, i3 += 3, i4 += 4) {
                    double an = j / (double) K * 2 * PI;
                    float co = (float) Math.cos(an), si = (float) Math.sin(an);
                    for (int h = 0; h < 3; h++) {
                        d.p[i3 + h] = o0.get(h);
                        d.n[i3 + h] = x.get(h) * co + z.get(h) * si;
                        d.e[i3 + h] = vai.get(h);
                    }
                    d.s[i4] = s0 + (s1 - s0) * k;
                    d.s[i4 + 1] = g;
                    d.s[i4 + 3] = sem;
                    d.t[i4] = o.t;
                    d.t[i4 + 1] = o.corre;
                    d.t[i4 + 2] = o.dura;
                    d.t[i4 + 3] = o.pal;
                }
            }
            l.add(d);
            ini = Math.min(ini, o.t);
            fim = Math.max(fim, o.t + o.dura);
            suja = true;
        }

        void zera() {
            l.clear();
            suja = true;
        }

        boolean vivo(float t) {
            return !l.isEmpty() && t > ini && t < fim;
        }

        private void refaz(float t) {
            l.removeIf(x -> x.fim < t);
            int q = 0;
            for (Pedaco x : l) {
                q += x.aneis;
            }
            if (m == null || q > cabe) {
                livra();
                cabe = Math.max(256, q * 3 / 2);
                p = new float[cabe * K * 3];
                n = new float[cabe * K * 3];
                e = new float[cabe * K * 3];
                s = new float[cabe * K * 4];
                tt = new float[cabe * K * 4];
                ix = new int[cabe * K * 6];
                m = new Mesh(ix).data(0, 3, p).data(6, 3, n).data(5, 3, e).data(3, 4, s).data(4, 4, tt);
            }
            int o = 0, f = 0;
            for (Pedaco x : l) {
                System.arraycopy(x.p, 0, p, o * 3, x.p.length);
                System.arraycopy(x.n, 0, n, o * 3, x.n.length);
                System.arraycopy(x.e, 0, e, o * 3, x.e.length);
                System.arraycopy(x.s, 0, s, o * 4, x.s.length);
                System.arraycopy(x.t, 0, tt, o * 4, x.t.length);
                for (int i = 0; i < x.aneis - 1; i++) {
                    for (int j = 0; j < K; j++) {
                        int a = o + i * K + j, b = o + i * K + (j + 1) % K;
                        for (int k : new int[] {a, a + K, b, b, a + K, b + K}) {
                            ix[f++] = k;
                        }
                    }
                }
                o += x.aneis * K;
            }
            for (int i : new int[] {0, 6, 5}) {
                m.change(i, o * 3);
            }
            m.change(3, o * 4);
            m.change(4, o * 4);
            m.muda(f);
            suja = false;
        }

        void desenha(UltAto a, float t) {
            if (!vivo(t)) {
                return;
            }
            if (suja) {
                refaz(t);
            }
            u.set("uK", t);
            a.desenha("nb_veia", m, 0, UltGl.ALFA, u.set("uCapa", 2));
            a.desenha("nb_veia", m, 0, UltGl.ALFA, u.set("uCapa", 0));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
            suja = true;
        }
    }

    // ---------- needles, splashes and veins that go together ----------

    // One of these stays where it is, another goes on with whoever was hit (uO).
    static final class Energia {
        private final Lote esp = new Lote("nb_espinho", UltGl.VEU, 0, () -> grade(34, 18, 1.15), 9, 4, 10, 4, 6, 4, 7, 4);
        private final Lote man = new Lote("nb_mancha", UltGl.ALFA, 0, () -> UltGl.ball(11, false), 9, 4, 10, 4, 6, 4);
        final Veias vei = new Veias();
        // is any needle of light among them? (only those have the shell)
        private float luzAte = -1.0e9f;

        // jeito: 0 a needle of light, 1 a black thorn; pal: 0 cyan, 1 blood
        void espinho(Sorte r, float agora, Vector3f p, Vector3f d, double c, double raio, float t, double dura, double curva, int jeito, int pal, double cresce) {
            Vector3f e = new Vector3f(d).normalize();
            esp.mais(agora, t, (float) dura, p.x, p.y, p.z, t, e.x, e.y, e.z, (float) c, (float) raio, r.f(), (float) dura, (float) curva, jeito, pal, (float) cresce, 0);
            if (jeito == 0) {
                luzAte = Math.max(luzAte, t + (float) dura);
            }
        }

        // d, puxa: which way it is pulled, and how much
        void mancha(Sorte r, float agora, Vector3f p, double raio, float t, double dura, int pal, Vector3f d, double puxa) {
            Vector3f e = new Vector3f(d).normalize();
            man.mais(agora, t, (float) dura, p.x, p.y, p.z, t, (float) raio, (float) dura, r.f(), pal, e.x, e.y, e.z, (float) puxa);
        }

        void segue(Vector3f o) {
            esp.u.set("uO", o.x, o.y, o.z);
            man.u.set("uO", o.x, o.y, o.z);
            vei.u.set("uO", o.x, o.y, o.z);
        }

        void zera() {
            esp.zera();
            man.zera();
            vei.zera();
            segue(new Vector3f());
        }

        void desenha(UltAto a, float t) {
            vei.desenha(a, t);
            if (esp.vivo(t)) {
                esp.desenha(a, t, esp.u.set("uCapa", 2), UltGl.ALFA);
                esp.desenha(a, t, esp.u.set("uCapa", 0), UltGl.VEU);
                if (t < luzAte) {
                    esp.desenha(a, t, esp.u.set("uCapa", 1), UltGl.ALFA);
                }
            }
            if (man.vivo(t)) {
                for (int c : new int[] {2, 0, 1}) {
                    man.desenha(a, t, man.u.set("uCapa", c), UltGl.ALFA);
                }
            }
        }

        void livra() {
            esp.livra();
            man.livra();
            vei.livra();
        }
    }

    // ---------- shards, sparks and drops ----------

    // How a hit sprays: how wide, how fast the sparks and the shards go, how big the shards are, and what pulls them down.
    record Jeito(double abre, double vf, double vl, double gl, int pal, double cai) {
        Jeito(double abre, double vf, double vl, double gl, int pal) {
            this(abre, vf, vl, gl, pal, 3);
        }
    }

    static final class Cacos {
        final Lote las = new Lote("nb_lasca", UltGl.SOLIDA, 0, NobaraPecas::caco, 9, 4, 10, 4, 6, 4);
        final Lote ris = new Lote("nb_risco", UltGl.SOLIDA, 0, () -> grade(8, 6, 1), 9, 4, 10, 4, 6, 4);

        // tipo: 0 iron, 1 energy, 2 red energy, 3 blood
        void risco(Sorte r, float agora, Vector3f p, Vector3f v, float t, double dura, double g, int tipo, double cai) {
            ris.mais(agora, t, (float) dura, p.x, p.y, p.z, t, v.x, v.y, v.z, (float) dura, (float) g, tipo, r.f(), (float) cai);
        }

        void lasca(Sorte r, float agora, Vector3f p, Vector3f v, float t, double dura, double g, int pal, double cai) {
            las.mais(agora, t, (float) dura, p.x, p.y, p.z, t, v.x, v.y, v.z, (float) dura, (float) g, r.f(), pal, (float) cai);
        }

        // Iron sparks back the way it came, drops of energy and black shards.
        void espirro(Sorte r, float agora, Vector3f p, Vector3f d, float t, int ferro, int pingo, int caco, Jeito o) {
            for (int i = AtoGoku.n(ferro); i > 0; i--) {
                double c = r.d(), g = r.d();
                risco(r, agora, p, cone(r, d, o.abre).mul((float) (o.vf * (.35 + .9 * r.d()))), t + .015f * r.f(), .16 + .30 * c * r.d(), .006 + .012 * g * r.d(), 0, 9);
            }
            for (int i = AtoGoku.n(pingo); i > 0; i--) {
                double g = r.d();
                risco(r, agora, p, cone(r, d, o.abre * 1.4).mul((float) (o.vf * (.25 + .8 * r.d()))), t + .03f * r.f(), .22 + .35 * r.d(), .008 + .02 * g * r.d(), 1 + o.pal, 4);
            }
            for (int i = AtoGoku.n(caco); i > 0; i--) {
                double g = r.d();
                lasca(r, agora, mais(p, cone(r, d, 3), .08), cone(r, d, o.abre * 1.6).mul((float) (o.vl * (.2 + r.d()))), t + .02f * r.f(), .35 + .6 * r.d(), o.gl * (.35 + 1.1 * g * r.d()), o.pal, o.cai);
            }
        }

        void desenha(UltAto a, float t, float luz) {
            las.desenha(a, t);
            ris.u.set("uLm", luz);
            ris.desenha(a, t);
        }

        void zera() {
            las.zera();
            ris.zera();
        }

        void livra() {
            las.livra();
            ris.livra();
        }
    }

    // ---------- the ult's thread ----------

    static final class Fio {
        private final Malha m = new Malha(() -> grade(120, 6, 1).each(8, 1, 0, 1));
        private final Vals u = new Vals();

        // chega: how far it has got; tenso: how tight it is pulled; pulsos: 3 pairs, where a blow is and how strong
        void desenha(UltAto a, float t, Vector3f de, Vector3f ate, float chega, float tenso, float vivo, float[] pulsos) {
            if (chega <= .001f || vivo <= .01f) {
                return;
            }
            u.set("uK", t % 600).set("uA", de.x, de.y, de.z).set("uB", ate.x, ate.y, ate.z).set("uFi", 0, chega * 1.06f, tenso, vivo).set("uPu", pulsos);
            a.desenha("nb_fio", m.da(), 1, UltGl.ALFA, u.set("uCapa", 2));
            a.desenha("nb_fio", m.da(), 2, UltGl.ALFA, u.set("uCapa", 0));
        }

        void livra() {
            m.livra();
        }
    }
}
