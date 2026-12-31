// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// What Itadori's moves are made of (forja/itadori-remake/site/golpes/ki.js, approved 2026-12-31): cursed energy in light, the black
// bolt, scissors of steel, the ground cut like cloth, liquid blood. What splashes is the mod's own blood (BloodFx).
final class ItadoriPecas {
    static final int ENERGIA = 0, VERMELHO = 1, ALMA = 2, AR = 3, FIO = 4, CALOR = 5;

    private ItadoriPecas() {
    }

    static float ha(double n) {
        return GokuPecas.ha(n);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // any way at all
    static Vector3f un(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v3(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    // ---------- streaks of light ----------

    // How a handful of streaks leaves a point: g how thick, l how far, abre how far apart, esp how long until the last one starts.
    static final class Jato {
        private float abre, l, g, dura, torto, sobe, cai, esp = .03f, r0, f = 1;
        private final int modo;
        private final boolean lingua;

        private Jato(int modo, boolean lingua, float abre, float l, float g, float dura, float torto, float sobe, float r0) {
            this.modo = modo;
            this.lingua = lingua;
            this.abre = abre;
            this.l = l;
            this.g = g;
            this.dura = dura;
            this.torto = torto;
            this.sobe = sobe;
            this.r0 = r0;
        }

        // sparks: they leave and go out on the way
        static Jato faisca(float abre, float l, float g, float dura) {
            return new Jato(2, false, abre, l, g, dura, .10f, 0, .1f);
        }

        // tongues of energy: thick, bent, the tail goes after the head
        static Jato lingua(float abre, float l, float g, float dura) {
            return new Jato(0, true, abre, l, g, dura, .22f, .12f, 0);
        }

        // air going by
        static Jato ar(float abre, float l, float g, float dura) {
            return new Jato(2, false, abre, l, g, dura, .03f, 0, .1f);
        }

        Jato torto(float v) {
            torto = v;
            return this;
        }

        Jato cai(float v) {
            cai = v;
            return this;
        }

        Jato esp(float v) {
            esp = v;
            return this;
        }

        Jato r0(float v) {
            r0 = v;
            return this;
        }
    }

    static final class Luzes {
        final Lote l;
        private final int modo;
        private final float sem;
        private int k;

        Luzes(int pal, float fogo, float sem) {
            this(pal, fogo, sem, 14, false);
        }

        // viva: put in its place again every frame (comeca, poe, desenha) instead of living its own life
        Luzes(int pal, float fogo, float sem, int seg, boolean viva) {
            this.sem = sem;
            modo = UltGl.ALFA;
            l = new Lote("it_luz", modo, pal, () -> PiccoloPecas.grade(seg, 1, false, false), 9, 4, 10, 4, 6, 4, 8, 4, 7, 2);
            l.u.set("uViva", viva ? 1 : 0).set("uFogo", fogo);
        }

        void um(float agora, Vector3f a, Vector3f b, float g, float t, float dura, int modo, float f, Vector3f c, float cai) {
            l.mais(agora, t, dura, a.x, a.y, a.z, g, b.x, b.y, b.z, ha(k++ * 1.71 + sem), c == null ? 0 : c.x, c == null ? 0 : c.y, c == null ? 0 : c.z, 0, t, dura, modo, f, cai, 0);
        }

        void joga(Sorte r, float agora, int n, Vector3f p, Vector3f d, float t, Jato o) {
            for (int i = 0; i < n; i++) {
                Vector3f e = un(r).mul(o.abre).add(d).normalize(), a = new Vector3f(e).mul(o.r0).add(p);
                float c = o.l * (o.lingua ? .55f + .7f * r.f() : .3f + r.f() * r.f() * 1.1f), g = o.g * (o.lingua ? .55f + .8f * r.f() : .5f + .9f * r.f());
                Vector3f curva = un(r).mul(c * o.torto).add(0, o.sobe * c, 0);
                um(agora, a, new Vector3f(e).mul(c).add(a), g, t + o.esp * r.f(), o.dura * (o.lingua ? .75f + .6f * r.f() : .6f + .8f * r.f()), o.modo, o.f, curva, o.cai);
            }
        }

        // ---- the live ones

        void comeca() {
            l.zera();
        }

        void poe(Vector3f a, Vector3f b, float g, int modo, float f, Vector3f c, float sem) {
            if (g > .001f) {
                l.mais(0, -1, 1.0e8f, a.x, a.y, a.z, g, b.x, b.y, b.z, sem, c == null ? 0 : c.x, c == null ? 0 : c.y, c == null ? 0 : c.z, 0, .3f, 1, modo, f, 0, 0);
            }
        }

        void desenha(UltAto a, float t) {
            l.desenha(a, t);
        }
    }

    // ---------- a glare, the ring ----------

    // Everything drawn on one square facing the eye.
    static final class Quadros {
        private final Malha m = new Malha(() -> PiccoloPecas.grade(1, 1, false, false));
        private final Vals u = new Vals();

        void brilho(UltAto a, float t, int pal, Vector3f p, float r, float f, float pontas) {
            if (r > .003f && f > .01f) {
                a.desenha("it_brilho", m.da(), 0, UltGl.ALFA, u.set("uPal", pal).set("uO", p.x, p.y, p.z, r).set("uK", t).set("uFo", f).set("uPu", pontas));
            }
        }

        // R: how far from the middle it is now; hora: 0 blue on its way, 1 red, it is time
        void anel(UltAto a, float t, Vector3f p, float escala, float raio, float hora, float f) {
            if (f > .01f) {
                a.desenha("it_anel", m.da(), 0, UltGl.ALFA, u.set("uPal", 0).set("uO", p.x, p.y, p.z, 3 / 3.2f * escala).set("uK", t).set("uR0", raio).set("uHora", hora).set("uFo", f).set("uTam", 3));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the Black Flash ----------

    static final class RaioNegro {
        private final List<float[]> pos = new ArrayList<>();
        private final List<int[]> faces = new ArrayList<>();
        private final Vals u = new Vals();
        private Mesh m;
        private int k;
        private float ini = 1.0e9f, fim = -1.0e9f;

        private static List<Vector3f> galho(Sorte r, Vector3f a, Vector3f d, float l, int n) {
            List<Vector3f> p = List.of(new Vector3f(a), new Vector3f(d).mul(l).add(a));
            float am = l * .17f;
            for (int i = 0; i < n; i++, am *= .52f) {
                List<Vector3f> q = new ArrayList<>();
                q.add(p.get(0));
                for (int j = 0; j < p.size() - 1; j++) {
                    q.add(new Vector3f(p.get(j)).lerp(p.get(j + 1), .35f + .3f * r.f()).add(un(r).mul(am * (.5f + .8f * r.f()))));
                    q.add(p.get(j + 1));
                }
                p = q;
            }
            return p;
        }

        private List<Vector3f> traco(Sorte r, Vector3f a, Vector3f d, float l, float g, float s0, int n, float[] h) {
            List<Vector3f> p = galho(r, a, d, l, n);
            int o = pos.size(), q = p.size();
            for (int j = 0; j < q; j++) {
                Vector3f c = p.get(j), t = new Vector3f(p.get(Math.min(q - 1, j + 1))).sub(p.get(Math.max(0, j - 1))).normalize();
                float v = j / (q - 1f), w = g * (s0 > 0 ? 1 : .75f + .25f * (float) Math.sin(v * 3)) * (float) Math.pow(1 - v, .7) * (.75f + .5f * r.f()) + .003f;
                for (int y = -1; y <= 1; y += 2) {
                    pos.add(new float[] {c.x, c.y, c.z, t.x, t.y, t.z, s0 + (1 - s0) * v, y, 0, w, h[0], h[1], h[2], h[3]});
                }
                if (j > 0) {
                    int i = o + j * 2;
                    faces.add(new int[] {i - 2, i, i - 1, i - 1, i, i + 1});
                }
            }
            return p;
        }

        // One bolt out of a: it grows from the root in two ticks, holds, and dies eaten from the tip.
        void um(Sorte r, Vector3f a, Vector3f d, float l, float g, float t, float segura, float some) {
            float[] h = {t, segura, some, ha(k++ * 2.3 + 3)};
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + .1f + segura + some);
            List<Vector3f> p = traco(r, a, d, l, g, 0, 4, h);
            for (int i = 1 + (int) (r.f() * 3); i > 0; i--) {
                int j = 3 + (int) (r.f() * (p.size() - 6));
                Vector3f e = new Vector3f(p.get(j + 1)).sub(p.get(j - 1)).normalize().add(un(r).mul(.75f)).normalize();
                traco(r, p.get(j), e, l * (.22f + .28f * r.f()), g * .55f, j / (float) p.size(), 3, h);
            }
            livra();
        }

        private Mesh malha() {
            if (m == null) {
                int n = pos.size();
                int[] onde = {0, 3, 6, 10}, tam = {3, 3, 4, 4}, lugar = {0, 4, 3, 5}, ix = new int[faces.size() * 6];
                for (int i = 0; i < faces.size(); i++) {
                    System.arraycopy(faces.get(i), 0, ix, i * 6, 6);
                }
                m = new Mesh(ix);
                for (int j = 0; j < 4; j++) {
                    float[] v = new float[n * tam[j]];
                    for (int i = 0; i < n; i++) {
                        System.arraycopy(pos.get(i), onde[j], v, i * tam[j], tam[j]);
                    }
                    m.data(lugar[j], tam[j], v);
                }
            }
            return m;
        }

        // corpo: the black bolt itself, else the red light round it
        void desenha(UltAto a, float t, boolean corpo) {
            if (t > ini && t < fim) {
                a.desenha("it_raio", malha(), 0, corpo ? UltGl.SOLIDA : UltGl.ALFA, u.set("uPal", VERMELHO).set("uK", t).set("uEx", corpo ? 1.7f : 7));
            }
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // A ball of points moved by its shader: the Black Flash's heart, or the blood between his palms.
    static final class Caroco {
        private final Malha m;
        private final String shader;
        private final Vals u = new Vals();

        Caroco(String shader, int det) {
            this.shader = shader;
            m = new Malha(() -> UltGl.ball(det, false));
        }

        // forca: its thorns, or how hard it trembles
        void desenha(UltAto a, float t, Vector3f p, float r, float forca) {
            if (r > .003f) {
                a.desenha(shader, m.da(), 0, UltGl.SOLIDA, u.set("uPal", 0).set("uO", p.x, p.y, p.z, r).set("uK", t).set("uEs", forca).set("uTr", forca));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- scissors ----------

    static final class Tesouras {
        final Lote l = new Lote("it_tesoura", UltGl.SOLIDA, ENERGIA, Tesouras::forma, 6, 4, 7, 4, 8, 4);
        private int k;

        private static void curva(List<float[]> p, float cx, float cy, float x, float y) {
            float[] o = p.get(p.size() - 1);
            for (int i = 1; i <= 6; i++) {
                float t = i / 6f, s = 1 - t;
                p.add(new float[] {s * s * o[0] + 2 * s * t * cx + t * t * x, s * s * o[1] + 2 * s * t * cy + t * t * y});
            }
        }

        private static float lado(float[] a, float[] b, float[] c) {
            return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        }

        // A triangle of the page's space: there x is along the blade and z across it; here z is along.
        private static void tri(List<float[]> l, float[] a, float[] b, float[] c) {
            Vector3f n = new Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]).cross(c[0] - a[0], c[1] - a[1], c[2] - a[2]).normalize();
            for (float[] p : new float[][] {a, b, c}) {
                l.add(new float[] {p[2] + .006f, p[1], p[0], n.z, n.y, n.x});
            }
        }

        // One half of a pair of scissors: the blade with its edges rounded off, the ring for the fingers and the pin.
        private static Mesh forma() {
            List<float[]> p = new ArrayList<>(), l = new ArrayList<>();
            p.add(new float[] {-.10f, -.02f});
            p.add(new float[] {1, 0});
            curva(p, .72f, .125f, .26f, .15f);
            curva(p, .06f, .15f, -.06f, .085f);
            curva(p, -.2f, 0, -.38f, -.13f);
            p.add(new float[] {-.42f, -.205f});
            curva(p, -.22f, -.12f, -.10f, -.02f);
            p.remove(p.size() - 1);
            int n = p.size();
            float[][] fora = new float[n][];
            for (int i = 0; i < n; i++) {
                float[] a = p.get((i + n - 1) % n), b = p.get((i + 1) % n), c = p.get(i);
                float x = b[1] - a[1], y = a[0] - b[0], q = .014f / Math.max(1.0e-5f, (float) Math.hypot(x, y));
                fora[i] = new float[] {c[0] + x * q, c[1] + y * q};
            }
            float[] z = {-.016f, 0, .022f, .038f};
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                for (int k = 0; k < 3; k++) {
                    float[] a = k == 0 ? p.get(i) : fora[i], b = k == 0 ? p.get(j) : fora[j], c = k == 2 ? p.get(i) : fora[i], d = k == 2 ? p.get(j) : fora[j];
                    float[] a3 = {a[0], a[1], z[k]}, b3 = {b[0], b[1], z[k]}, c3 = {c[0], c[1], z[k + 1]}, d3 = {d[0], d[1], z[k + 1]};
                    tri(l, a3, b3, d3);
                    tri(l, a3, d3, c3);
                }
            }
            // the two faces, one ear at a time
            List<float[]> resto = new ArrayList<>(p);
            for (int voltas = 0; resto.size() > 2 && voltas < 4000; voltas++) {
                int q = resto.size(), i = voltas % q;
                float[] a = resto.get((i + q - 1) % q), b = resto.get(i), c = resto.get((i + 1) % q);
                boolean orelha = lado(a, b, c) > 0;
                for (float[] o : resto) {
                    orelha &= o == a || o == b || o == c || !(lado(a, b, o) >= 0 && lado(b, c, o) >= 0 && lado(c, a, o) >= 0);
                }
                if (orelha || lado(a, b, c) == 0) {
                    if (orelha) {
                        tri(l, new float[] {a[0], a[1], z[3]}, new float[] {b[0], b[1], z[3]}, new float[] {c[0], c[1], z[3]});
                        tri(l, new float[] {a[0], a[1], z[0]}, new float[] {c[0], c[1], z[0]}, new float[] {b[0], b[1], z[0]});
                    }
                    resto.remove(i);
                }
            }
            for (int i = 0; i < 20; i++) {
                for (int j = 0; j < 7; j++) {
                    float[] a = aro(i, j), b = aro(i + 1, j), c = aro(i, j + 1), d = aro(i + 1, j + 1);
                    tri(l, a, b, d);
                    tri(l, a, d, c);
                }
            }
            for (int i = 0; i < 10; i++) {
                double a = i * .6283, b = a + .6283;
                float[] a0 = {.045f * (float) Math.cos(a), .045f + .045f * (float) Math.sin(a), -.01f}, b0 = {.045f * (float) Math.cos(b), .045f + .045f * (float) Math.sin(b), -.01f};
                float[] a1 = {a0[0], a0[1], .05f}, b1 = {b0[0], b0[1], .05f};
                tri(l, a0, b0, b1);
                tri(l, a0, b1, a1);
                tri(l, new float[] {0, .045f, .05f}, a1, b1);
                tri(l, new float[] {0, .045f, -.01f}, b0, a0);
            }
            int q = l.size();
            float[] pos = new float[q * 3], nor = new float[q * 3];
            int[] ix = new int[q];
            for (int i = 0; i < q; i++) {
                System.arraycopy(l.get(i), 0, pos, i * 3, 3);
                System.arraycopy(l.get(i), 3, nor, i * 3, 3);
                ix[i] = i;
            }
            return new Mesh(ix).data(0, 3, pos).data(1, 3, nor);
        }

        private static float[] aro(int i, int j) {
            double a = i / 20. * 6.28318, b = j / 7. * 6.28318, r = .15 + .034 * Math.cos(b), x = r * Math.cos(a) * 1.28, y = r * Math.sin(a) * .92;
            return new float[] {(float) (x * Math.cos(.42) - y * Math.sin(.42)) - .56f, (float) (x * Math.sin(.42) + y * Math.cos(.42)) - .235f, .034f * (float) Math.sin(b) + .012f};
        }

        void comeca() {
            l.zera();
            k = 0;
        }

        // rumo: where they point; abre: the way they open; ab: how open; some: 0 whole, 1 gone
        void poe(Vector3f p, Vector3f rumo, Vector3f abre, float tam, float ab, float some) {
            k++;
            if (tam < .01f || some >= 1) {
                return;
            }
            Vector3f z = new Vector3f(rumo).normalize(), y = new Vector3f(z).mul(-abre.dot(z)).add(abre).normalize(), x = new Vector3f(y).cross(z);
            Quaternionf q = new Matrix3f(x, y, z).getNormalizedRotation(new Quaternionf());
            for (int s = 1; s >= -1; s -= 2) {
                l.mais(0, -1, 1.0e8f, p.x, p.y, p.z, tam, q.x, q.y, q.z, q.w, ab, s, some * 1.15f, ha(k + 2));
            }
        }

        void desenha(UltAto a, float t) {
            l.desenha(a, t);
        }
    }

    // ---------- the ground cut like cloth ----------

    static final class Costura {
        final Lote l = new Lote("it_costura", UltGl.ALFA, FIO, () -> PiccoloPecas.grade(12, 12, false, false), 9, 4, 10, 4, 6, 2);
        private int k;

        Costura() {
            l.u.set("uTr", .62f);
        }

        // t: the dashed line shows; tc: the scissors get there; dc: how long they take along it; g: how wide it opens
        void linha(Vector3f a, Vector3f b, float t, float tc, float dc, float g) {
            l.mais(0, -1, 1.0e8f, a.x, a.z, b.x, b.z, t, tc, dc, g, ha(k++ * 1.3 + 2), 0);
        }

        void desenha(UltAto a, float t, float y, float fim) {
            if (fim < 1) {
                l.desenha(a, t, l.u.set("uY", y).set("uFim", fim), UltGl.ALFA);
            }
        }
    }

    // ---------- liquid blood ----------

    static final class Sangue {
        final Lote l;
        private int k;

        Sangue(int seg, int lados) {
            l = new Lote("it_sangue", UltGl.SOLIDA, CALOR, () -> PiccoloPecas.grade(seg, lados, true, false), 9, 4, 10, 4, 6, 4, 7, 4, 8, 4, 3, 2);
            l.u.set("uOn", 1);
        }

        void comeca() {
            l.zera();
            k = 0;
        }

        // A thread from a to b bent by c1 and c2 (null = straight). de, ate: what part of it there is; giro, passo, fase, vel: how it
        // winds round its own way; boca: its end is open.
        void fio(Vector3f a, Vector3f b, float ra, float rb, Vector3f c1, Vector3f c2, float de, float ate, float giro, float passo, float fase, float vel, boolean boca) {
            Vector3f c = c1 != null ? c1 : new Vector3f(a).lerp(b, 1 / 3f), d = c2 != null ? c2 : new Vector3f(a).lerp(b, 2 / 3f);
            l.mais(0, -1, 1.0e8f, a.x, a.y, a.z, ra, b.x, b.y, b.z, rb, c.x, c.y, c.z, fase, d.x, d.y, d.z, ha(k++ + .7), de, ate, giro, passo, vel, boca ? 1 : 0);
        }

        void desenha(UltAto a, float t) {
            l.desenha(a, t);
        }
    }
}
