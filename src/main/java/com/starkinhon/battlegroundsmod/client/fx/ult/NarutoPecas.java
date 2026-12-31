// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// What Naruto's moves are made of (forja/naruto-remake/site/golpes/nr.js, approved 2026-12-31). His mark is the spiral: everything
// turns and winds, nothing bursts in straight rays or in a crown.
final class NarutoPecas {
    static final int CHAKRA = 0, VENTO = 1, NATUREZA = 2, TERRA = 3;

    private NarutoPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 91.7 + 47.3) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // ---------- the Rasengan ----------

    static final class Bola {
        private final Malha m = new Malha(() -> UltGl.sphere(28, 18));
        private final Vals u = new Vals();

        // luz: how far the wound air round it goes, in its own radius
        Bola(float luz) {
            u.set("uPal", CHAKRA).set("uH", luz);
        }

        // forma: how much of it there is; some: 1 = gone; ar: how strong the air round it
        void desenha(UltAto a, float t, Vector3f p, float r, float forma, float some, float ar) {
            if (r > .004f && some < 1 && forma > .01f) {
                a.desenha("nr_rasengan", m.da(), 0, UltGl.ALFA, u.set("uO", p.x, p.y, p.z, r).set("uK", t).set("uFor", forma).set("uSo", some).set("uBa", ar));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- ribbons ----------

    // A handful of ribbons thrown at once (levaF of the page): from the radius R0 to R1 and from the height z0 to z1 of the axis.
    record Leva(float t, float espalha, float dura, float r0, float r1, float voltas, float z0, float z1, float solto, float solto1, float g, float comp, int gira) {
        Leva(float t, float espalha, float dura, float r0, float r1, float voltas, float z0, float z1, float solto, float g, float comp) {
            this(t, espalha, dura, r0, r1, voltas, z0, z1, solto, solto, g, comp, 1);
        }
    }

    static final class Fitas {
        final Lote l;
        private final float sem;
        private final boolean laco;
        private int k;

        // laco: they keep being born (the time of each is only its place in the round)
        Fitas(int pal, float sem, boolean laco) {
            this.sem = sem;
            this.laco = laco;
            l = new Lote("nr_fita", UltGl.ALFA, pal, () -> GokuPecas.fita(34), 9, 4, 10, 4, 6, 4);
            l.u.set("uLa", laco ? 1 : 0);
        }

        Fitas joga(Sorte r, float agora, int n, Leva o) {
            for (int i = 0; i < n; i++) {
                float q = .55f + .9f * r.f(), a = (i + .8f * r.f()) / n * 6.283f, r0 = o.r0 * (.7f + .6f * r.f()), r1 = o.r1 * (.6f + .75f * r.f()), voltas = o.gira * o.voltas * (.65f + .7f * r.f()),
                        z0 = o.z0 + (r.f() - .5f) * o.solto, z1 = o.z1 * (.6f + .8f * r.f()) + (r.f() - .5f) * o.solto1, t = o.t + o.espalha * r.f(), dura = o.dura * (.7f + .6f * r.f());
                l.mais(agora, t, laco ? 1.0e8f : dura, a, r0, r1, voltas, t, dura, o.g * q * q, o.comp, z0, z1, 0, ha(k++ * 1.7 + sem));
            }
            return this;
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f e, float al, float esc) {
            if (al > .01f && (laco || l.vivo(t))) {
                l.desenha(a, t, l.u.set("uC", c.x, c.y, c.z).set("uE", e.x, e.y, e.z).set("uAl", al).set("uFeS", esc), UltGl.ALFA);
            }
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f e) {
            desenha(a, t, c, e, 1, 1);
        }
    }

    // ---------- the whirlpool ----------

    static final class Uzumaki {
        private final Malha m;
        private final Vals u = new Vals();
        private final float bracos, oco;

        Uzumaki(int pal, float bracos, int nu, float oco) {
            this.bracos = bracos;
            this.oco = oco;
            m = new Malha(() -> Fogo.tubo(nu, 88));
            u.set("uPal", pal);
        }

        Uzumaki(int pal, float bracos) {
            this(pal, bracos, 22, 0);
        }

        // e: the way it faces; concha: how cupped; rasga: 0 whole, 1 torn away; giro: how far it has turned; oco: the hole in it
        void desenha(UltAto a, float t, Vector3f c, Vector3f e, float raio, float concha, float rasga, float giro, float al, float oco) {
            if (raio > .02f && rasga < 1 && al > .01f) {
                a.desenha("nr_uzumaki", m.da(), 0, UltGl.ALFA, u.set("uK", t).set("uC", c.x, c.y, c.z).set("uE", e.x, e.y, e.z).set("uP", raio, concha, rasga, bracos).set("uGi", giro).set("uAl", al).set("uOc", oco));
            }
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f e, float raio, float concha, float rasga, float giro, float al) {
            desenha(a, t, c, e, raio, concha, rasga, giro, al, oco);
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the shadow clones' smoke ----------

    static final class Fumo {
        final Lote l;
        private int k;

        Fumo() {
            l = new Lote("nr_fumo", UltGl.SOLIDA, VENTO, () -> UltGl.ball(6, false), 9, 4, 10, 4, 6, 4, 7, 3);
        }

        // A cloud the size of a body round c (its middle): e how big, dura how long it hangs (1 = as a clone that comes out), piso
        // the ground under it.
        void nuvem(Sorte r, float agora, Vector3f c, float t, float e, int n, float dura, float piso) {
            for (int i = 0; i < n; i++) {
                double a = i * 2.39996 + r.d(), y = 1 - 2 * (i + .5) / n, q = Math.sqrt(1 - y * y), x = Math.cos(a) * q, z = Math.sin(a) * q, f = .26 + .20 * r.d(), v = e * (.5 + .9 * r.d());
                float ini = t + .03f * r.f(), vida = (.55f + .42f * r.f()) * (.85f + .15f * e) * dura;
                l.mais(agora, ini, vida, c.x + (float) (x * f) * e, c.y + (float) y * .62f * e, c.z + (float) (z * f) * e, ini, (float) (x * 3.2 * v), (float) ((y * 1.6 + .5) * v), (float) (z * 3.2 * v), vida,
                        e * (.25f + .27f * r.f()), ha(k++ * 1.93 + .7), 1.1f + .8f * r.f(), piso, c.x, c.y, c.z);
            }
        }
    }

    // ---------- the Rasenshuriken ----------

    static final class Laminas {
        private final Malha m = new Malha(() -> Fogo.tubo(14, 72));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, Vector3f c, Vector3f e, float raio, float giro, float al) {
            if (raio <= .02f || al <= .01f) {
                return;
            }
            u.set("uPal", VENTO).set("uK", t).set("uC", c.x, c.y, c.z).set("uE", e.x, e.y, e.z).set("uP", raio, giro, al, 0);
            // the far face of it first
            boolean cima = a.v.all("uCam")[1] > c.y;
            a.desenha("nr_lamina", m.da(), 0, UltGl.ALFA, u.set("uFa", cima ? -1 : 1));
            a.desenha("nr_lamina", m.da(), 0, UltGl.ALFA, u.set("uFa", cima ? 1 : -1));
        }

        void livra() {
            m.livra();
        }
    }

    static final class Esfera {
        private final Malha m = new Malha(() -> UltGl.sphere(40, 26));
        private final Vals u = new Vals();

        void desenha(UltAto a, Vector3f c, float raio, float giro, float rasga, float forca, float chao) {
            if (raio > .02f && rasga < 1 && forca > .01f) {
                a.desenha("nr_esfera", m.da(), 0, UltGl.ALFA, u.set("uPal", VENTO).set("uO", c.x, c.y, c.z, raio).set("uP", giro, rasga, forca, chao));
            }
        }

        void livra() {
            m.livra();
        }
    }

    static final class Agulhas {
        final Lote l;

        Agulhas(Sorte r, int n) {
            l = new Lote("nr_agulha", UltGl.ALFA, VENTO, () -> GokuPecas.fita(6), 9, 4, 10, 4, 6, 2);
            for (int i = 0; i < n; i++) {
                float raio = 2 + 6.4f * (float) Math.sqrt(r.d()), h = (r.f() - .5f) * 2 * (float) Math.sqrt(Math.max(0, 74 - raio * raio)) * .8f;
                Vector3f e = v3((r.d() - .5) * 1.3, 1, (r.d() - .5) * 1.3).normalize();
                float a = r.f() * 6.283f, vel = (r.f() < .5f ? -1 : 1) * (22 + 14 * r.f()) / (raio + 1.5f), comp = 1 + 1.6f * r.f(), g = .018f + .03f * r.f();
                l.mais(0, -1, 1.0e8f, e.x, e.y, e.z, raio, h, a, vel, comp, g, ha(i + 3));
            }
        }

        void desenha(UltAto a, float t, Vector3f c, float esc, float al, float piso) {
            if (al > .01f && esc > .05f) {
                l.desenha(a, t, l.u.set("uC", c.x, c.y, c.z).set("uEs", esc).set("uAl", al).set("uPiso", piso), UltGl.ALFA);
            }
        }
    }

    // ---------- leaves ----------

    // Little leaves folded down the middle, each one put in its place every frame.
    static final class Folhas {
        private static final float[][] CORES = {{.38f, .56f, .16f}, {.52f, .66f, .20f}, {.30f, .47f, .15f}, {.74f, .62f, .20f}, {.80f, .43f, .14f}};
        private final Lote l = new Lote("nr_folha", UltGl.SOLIDA, NATUREZA, Folhas::forma, 8, 16, 6, 4);
        private final float[] m = new float[16];

        private static Mesh forma() {
            return new Mesh(new int[] {0, 3, 1, 1, 3, 2, 0, 5, 3, 5, 4, 3}).data(0, 3, 0, 0, -1, .42f, .10f, -.25f, .34f, .10f, .45f, 0, 0, 1, -.34f, .10f, .45f, -.42f, .10f, -.25f);
        }

        void comeca() {
            l.zera();
        }

        void uma(Vector3f p, float x, float y, float z, float tam, int cor) {
            if (tam > .002f) {
                new Matrix4f().translation(p).rotateXYZ(x, y, z).scale(tam).get(m);
                float[] v = java.util.Arrays.copyOf(m, 20);
                System.arraycopy(CORES[cor], 0, v, 16, 3);
                l.mais(0, -1, 1.0e8f, v);
            }
        }

        void desenha(UltAto a, float t, float luz) {
            if (!l.vazio()) {
                l.desenha(a, t, l.u.set("uLm", luz, luz, luz), UltGl.SOLIDA);
            }
        }

        void livra() {
            l.livra();
        }
    }

    // ---------- the Fuuma Shuriken ----------

    static final class Fuuma {
        private static final float[] ACO = {.27f, .30f, .36f}, FIO = {.80f, .85f, .92f}, ANEL = {.16f, .17f, .21f};
        private final Malha m = new Malha(Fuuma::forma);
        private final Vals u = new Vals();

        private static Vector3f pt(double r, double a, double h) {
            return v3(Math.cos(a) * r, h, Math.sin(a) * r);
        }

        private static void tri(List<float[]> l, Vector3f a, Vector3f b, Vector3f c, float[] cor) {
            Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
            for (Vector3f p : new Vector3f[] {a, b, c}) {
                l.add(new float[] {p.x, p.y, p.z, n.x, n.y, n.z, cor[0], cor[1], cor[2]});
            }
        }

        private static void quad(List<float[]> l, boolean cima, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] cor) {
            tri(l, a, cima ? c : b, cima ? b : c, cor);
            tri(l, b, cima ? c : d, cima ? d : c, cor);
        }

        private static Mesh forma() {
            List<float[]> l = new ArrayList<>();
            int n = 7;
            for (int k = 0; k < 4; k++) {
                double a0 = k * Math.PI / 2;
                double[][] fr = new double[n + 1][], mi = new double[n + 1][], tr = new double[n + 1][];
                for (int i = 0; i <= n; i++) {
                    double u = i / (double) n, r = .17 + .83 * u, curva = a0 + .75 * u * u + .02;
                    fr[i] = new double[] {r, curva};
                    mi[i] = new double[] {r * .985, curva + .20 * Math.pow(1 - u, .7)};
                    tr[i] = new double[] {r * .95, curva + .62 * Math.pow(1 - u, .8)};
                }
                for (int i = 0; i < n; i++) {
                    for (int s = -1; s <= 1; s += 2) {
                        double h0 = s * .035 * (1 - i / (double) n * .7), h1 = s * .035 * (1 - (i + 1) / (double) n * .7);
                        Vector3f f0 = pt(fr[i][0], fr[i][1], 0), f1 = pt(fr[i + 1][0], fr[i + 1][1], 0), m0 = pt(mi[i][0], mi[i][1], h0), m1 = pt(mi[i + 1][0], mi[i + 1][1], h1), t0 = pt(tr[i][0], tr[i][1], 0),
                                t1 = pt(tr[i + 1][0], tr[i + 1][1], 0);
                        quad(l, s > 0, f0, f1, m0, m1, FIO);
                        quad(l, s > 0, m0, m1, t0, t1, ACO);
                    }
                }
            }
            for (int i = 0; i < 16; i++) {
                double a = i / 16. * 6.2832, b = (i + 1) / 16. * 6.2832;
                for (int s = -1; s <= 1; s += 2) {
                    quad(l, s < 0, pt(.10, a, s * .05), pt(.10, b, s * .05), pt(.21, a, s * .05), pt(.21, b, s * .05), ANEL);
                }
                quad(l, false, pt(.21, a, .05), pt(.21, b, .05), pt(.21, a, -.05), pt(.21, b, -.05), ANEL);
            }
            int q = l.size();
            float[] p = new float[q * 3], no = new float[q * 3], co = new float[q * 3];
            int[] ix = new int[q];
            for (int i = 0; i < q; i++) {
                System.arraycopy(l.get(i), 0, p, i * 3, 3);
                System.arraycopy(l.get(i), 3, no, i * 3, 3);
                System.arraycopy(l.get(i), 6, co, i * 3, 3);
                ix[i] = i;
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, no).data(3, 3, co);
        }

        void desenha(UltAto a, Matrix4f onde, float luz) {
            a.desenha("nr_fuuma", m.da(), 0, UltGl.SOLIDA, u.set("uPal", VENTO).mat("modelMatrix", onde).set("uLm", luz, luz, luz));
        }

        void livra() {
            m.livra();
        }
    }
}
