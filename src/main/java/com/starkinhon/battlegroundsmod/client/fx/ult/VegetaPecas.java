// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// What Vegeta's moves are made of (forja/vegeta-remake/site/golpes/ki.js and raios.js, approved 2026-12-30): ki that glows, white
// in its heart, with a torn half-clear skin and soft light round it, threads turning round it and bolts coming off it.
final class VegetaPecas {
    static final int OURO = 0, AZUL = 1, ROXO = 2;

    private VegetaPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // any way at all, evenly
    static Vector3f un(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v3(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    // One mesh made the first time it is asked for.
    static final class Malha {
        private final Supplier<Mesh> forma;
        private Mesh m;

        Malha(Supplier<Mesh> forma) {
            this.forma = forma;
        }

        Mesh da() {
            if (m == null) {
                m = forma.get();
            }
            return m;
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- blasts: each move has the shape of its own ----------

    enum Forma {
        ANEIS("vg_aneis", 56, 72), COROA("vg_coroa", 34, 112), SOPRO("vg_sopro", 64, 88), GEISER("vg_geiser", 44, 80), PETALA("vg_petala", 14, 18);

        final String shader;
        final int nu, nv;

        Forma(String shader, int nu, int nv) {
            this.shader = shader;
            this.nu = nu;
            this.nv = nv;
        }
    }

    static final class Estouro {
        final Lote l;
        private int k;

        Estouro(Forma f, int pal) {
            l = new Lote(f.shader, UltGl.SOLIDA, pal, () -> Fogo.tubo(f.nu, f.nv), 6, 4, 7, 4, 8, 4);
        }

        // segura: until when it stays whole (0 to 1); sem: which of its many forms
        void um(float agora, Vector3f p, float t, float r, float dura, float segura, float sem, Vector3f eixo) {
            Vector3f e = new Vector3f(eixo).normalize();
            l.mais(agora, t, dura, p.x, p.y, p.z, t, r, dura, sem, segura, e.x, e.y, e.z, 0);
        }

        void um(float agora, Vector3f p, float t, float r, float dura, float segura) {
            um(agora, p, t, r, dura, segura, ha(k++ + 3.3), AtoGoku.CIMA);
        }
    }

    // ---------- drops ----------

    static final class Gotas {
        final Lote l;
        private final boolean suga;

        // cai: how fast they fall. suga: drawn in to one point instead of thrown
        Gotas(int pal, float cai, boolean suga) {
            this.suga = suga;
            l = new Lote("vg_gota", UltGl.SOLIDA, pal, () -> Fogo.tubo(9, 7), 9, 4, 10, 4, 6, 4);
            l.u.set("uCai", cai).set("uSuga", suga ? 1 : 0).set("uFrio", 1).set("uAlvo", 0, 0, 0);
        }

        void joga(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float rabo) {
            l.mais(agora, t, dura, p.x, p.y, p.z, 0, v.x, v.y, v.z, 0, t, dura, g, rabo);
        }

        // d: from where round the point; giro: how far it turns on the way
        void puxa(float agora, Vector3f d, float giro, float t, float dura, float g, float rabo) {
            l.mais(agora, t, dura, d.x, d.y, d.z, 0, giro, 0, 0, 0, t, dura, g, rabo);
        }

        void alvo(Vector3f p) {
            l.u.set("uAlvo", p.x, p.y, p.z);
        }
    }

    // ---------- the ball: heart, tongues, light ----------

    static final class Bola {
        private final Malha m = new Malha(() -> UltGl.sphere(44, 28)), halo = new Malha(() -> UltGl.sphere(24, 16));
        private final Vals u = new Vals();
        private final int jeito;

        // jeito: 0 golden whirl, 1 blue waves, 2 purple that boils
        Bola(int jeito, int pal) {
            this.jeito = jeito;
            u.set("uPal", pal);
        }

        void desenha(UltAto a, Vector3f p, float r, float giro, float quente, float linguas) {
            if (r <= .004f) {
                return;
            }
            u.set("uBo", p.x, p.y, p.z, r).set("uBg", giro, quente, jeito, linguas);
            a.desenha("vg_bola", m.da(), 0, UltGl.VEU, u.set("uCapa", 0));
            if (linguas > .02f) {
                a.desenha("vg_bola", m.da(), 0, UltGl.ALFA, u.set("uCapa", 1));
            }
            a.desenha("vg_bola", halo.da(), 0, UltGl.ALFA, u.set("uCapa", 2));
        }

        void livra() {
            m.livra();
            halo.livra();
        }
    }

    // ---------- the beam: heart, torn skin, light ----------

    static final class Raio {
        private final Malha m, halo = new Malha(() -> Fogo.tubo(30, 24));
        private final Vals u = new Vals();

        // voltas: turns per block; trama: how strong the braid is; vel: how fast it runs; ondas: waves of its thickness
        Raio(int pal, float voltas, float trama, float vel, float ondas, int nz, int na) {
            m = new Malha(() -> Fogo.tubo(nz, na));
            u.set("uPal", pal).set("uFb", voltas, trama, vel, ondas);
        }

        // from z0 to z1 blocks along d; morre: 0 whole, 1 gone. perto: through his own eyes (only the light and the heart)
        void desenha(UltAto a, float t, Vector3f de, Vector3f d, float z0, float z1, float r, float morre) {
            if (z1 - z0 <= .05f || r <= .004f || morre >= 1) {
                return;
            }
            u.set("uK", t).set("uDe", de.x, de.y, de.z).set("uDi", d.x, d.y, d.z).set("uFa", z0, z1, r, morre);
            a.desenha("vg_raio", m.da(), 0, UltGl.VEU, u.set("uCapa", 0));
            a.desenha("vg_raio", m.da(), 0, UltGl.ALFA, u.set("uCapa", 1));
            a.desenha("vg_raio", halo.da(), 0, UltGl.ALFA, u.set("uCapa", 2));
        }

        void livra() {
            m.livra();
            halo.livra();
        }
    }

    // ---------- dust ----------

    static final class Fumaca {
        final Lote l;
        private final float sem;
        private int k;

        Fumaca(float sem, float[] claro, float[] escuro, float[] brasa) {
            this.sem = sem;
            l = new Lote("vg_fumo", UltGl.SOLIDA, OURO, () -> UltGl.sphere(20, 13), 9, 4, 10, 4, 6, 2);
            l.u.set("uFreia", 1.4f).set("uCla", claro).set("uEscu", escuro).set("uBra", brasa);
        }

        static Fumaca terra(float sem, float... brasa) {
            return new Fumaca(sem, new float[] {.84f, .76f, .64f}, new float[] {.46f, .37f, .29f}, brasa.length == 3 ? brasa : new float[] {1, .62f, .12f});
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float r) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 1.31 + sem + 7), v.x, v.y, v.z, t, dura, r);
        }
    }

    // ---------- bolts ----------

    // One bolt: where from (mao 1, 2 = from one of two points that move; 0 = where it is), which way, how long and thick, when.
    // Along a beam (eixo) o.x and o.y are off its middle and o.z how far along it.
    record Risco(Vector3f o, int mao, Vector3f d, float len, float w, float t, float dura) {
    }

    // Every bolt is a broken way of its own, picked point by point, with one to three branches also picked: none repeats another.
    static final class Raios {
        private static final int LADOS = 5;
        private final Vals u = new Vals();
        private Mesh m;
        private float ini = 1e9f, fim = -1e9f;
        private int cheio;

        private final List<float[]> p = new ArrayList<>();
        private int[] ix = new int[4096];
        private int ni;

        Raios(Sorte r, List<Risco> l, float passo, float abre, float[] cor, float[] fundo, boolean eixo) {
            u.set("uCor", cor).set("uFundo", fundo).set("uMaoD", 0, 0, 0).set("uMaoE", 0, 0, 0).set("uFe", 0);
            for (Risco b : l) {
                List<Vector3f> tronco = sorteia(r, b.d, b.len, passo, abre);
                tubo(r, tronco, b, b.w, 0, 1, eixo);
                int galhos = 1 + (int) (r.f() * 3), n = tronco.size();
                for (int i = 0; i < galhos && n > 3; i++) {
                    int k = 1 + (int) (r.f() * (n - 2));
                    List<Vector3f> g = sorteia(r, new Vector3f(un(r)).mul(1.3f).add(b.d).normalize(), b.len * (.2f + .3f * r.f()), passo * .7f, 1);
                    g.forEach(q -> q.add(tronco.get(k)));
                    float a = k / (float) (n - 1);
                    tubo(r, g, b, b.w * .55f, a, Math.min(1, a + .4f), eixo);
                }
                ini = Math.min(ini, b.t);
                fim = Math.max(fim, b.t + b.dura);
            }
            int n = p.size();
            float[] a = new float[n * 3], d = new float[n * 3], h = new float[n * 3], q = new float[n * 4];
            for (int i = 0; i < n; i++) {
                float[] o = p.get(i);
                System.arraycopy(o, 0, a, i * 3, 3);
                System.arraycopy(o, 3, d, i * 3, 3);
                System.arraycopy(o, 6, h, i * 3, 3);
                System.arraycopy(o, 9, q, i * 4, 4);
            }
            cheio = ni;
            m = new Mesh(java.util.Arrays.copyOf(ix, ni)).data(0, 3, a).data(1, 3, d).data(3, 3, h).data(4, 4, q);
            p.clear();
            ix = null;
        }

        private static List<Vector3f> sorteia(Sorte r, Vector3f dir, float len, float passo, float abre) {
            List<Vector3f> l = new ArrayList<>();
            Vector3f p = new Vector3f();
            l.add(new Vector3f());
            for (float foi = 0; foi < len && l.size() < 40;) {
                float s = passo * (.5f + r.f() * 1.2f);
                p.add(un(r).mul(abre * (.75f + .6f * r.f())).add(dir).normalize().mul(s));
                l.add(new Vector3f(p));
                foi += s;
            }
            return l;
        }

        private void tubo(Sorte r, List<Vector3f> pts, Risco b, float w, float u0, float u1, boolean eixo) {
            int n = pts.size(), base = p.size();
            for (int i = 0; i < n; i++) {
                Vector3f e = new Vector3f(pts.get(Math.min(i + 1, n - 1))).sub(pts.get(Math.max(i - 1, 0))).normalize();
                Vector3f x = (Math.abs(e.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(e).normalize(), z = new Vector3f(e).cross(x);
                float f = i / (float) (n - 1), g = w * (1 - .82f * f) * (.7f + .6f * r.f());
                Vector3f c = pts.get(i);
                for (int j = 0; j < LADOS; j++) {
                    float a = j / (float) LADOS * 6.2832f, ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    p.add(new float[] {b.o.x + c.x, b.o.y + c.y, eixo ? c.z : b.o.z + c.z, x.x * ca + z.x * sa, x.y * ca + z.y * sa, x.z * ca + z.z * sa, b.mao, eixo ? b.o.z : 0, 0,
                            b.t, b.dura, u0 + (u1 - u0) * f, g});
                    if (i < n - 1) {
                        int q = base + i * LADOS + j, s = base + i * LADOS + (j + 1) % LADOS;
                        if (ni + 6 > ix.length) {
                            ix = java.util.Arrays.copyOf(ix, ix.length * 2);
                        }
                        ix[ni++] = q;
                        ix[ni++] = q + LADOS;
                        ix[ni++] = s;
                        ix[ni++] = s;
                        ix[ni++] = q + LADOS;
                        ix[ni++] = s + LADOS;
                    }
                }
            }
        }

        // From two points that move (the hands), or from one.
        void desenha(UltAto a, float t, Vector3f d, Vector3f e) {
            if (t > ini && t < fim) {
                u.set("uK", t).set("uMaoD", d.x, d.y, d.z).set("uMaoE", e.x, e.y, e.z);
                capas(a);
            }
        }

        // Along a beam this long: the same ones come back every volta seconds at another place and turned, until the time ate. q:
        // seconds since it was fired; grosso: the beam's thickness over the page's
        void feixe(UltAto a, float q, Vector3f de, Vector3f di, float ate, float grosso, float volta, float acaba) {
            if (q <= 0 || ate < 2 || q > acaba + fim - ini) {
                return;
            }
            u.set("uK", q).set("uFe", volta).set("uDe", de.x, de.y, de.z).set("uDi", di.x, di.y, di.z).set("uF", ate, grosso, 0, acaba);
            // a short beam has fewer of them
            m.usa = Math.min(cheio, (int) (cheio * Math.min(1, .15f + ate / 40)) / 3 * 3);
            capas(a);
        }

        private void capas(UltAto a) {
            a.desenha("vg_faisca", m, 0, UltGl.VEU, u.set("uCapa", 0));
            a.desenha("vg_faisca", m, 0, UltGl.ALFA, u.set("uCapa", 1));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- light in the air ----------

    static final class Clarao {
        private final Malha m = new Malha(() -> UltGl.sphere(24, 16));
        private final Vals u = new Vals();
        private final float miolo;

        Clarao() {
            this(0, false, 1.1f, .78f, .10f);
        }

        // miolo: how much of its middle belongs to somebody else (the dome); tras: seen from its far side
        Clarao(float miolo, boolean tras, float... cor) {
            this.miolo = miolo;
            u.set("uCor", cor).set("uTras", tras ? 1 : 0);
        }

        void desenha(UltAto a, Vector3f p, float r, float k, float piso) {
            if (k > .004f && r > .01f) {
                a.desenha("vg_clarao", m.da(), 0, UltGl.ALFA, u.set("uC", p.x, p.y, p.z, r).set("uJ", k, miolo).set("uPiso", piso));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the ball of light of the Final Explosion ----------

    static final class Domo {
        private final Malha m = new Malha(() -> UltGl.sphere(72, 48));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, Vector3f p, float r, float mo) {
            if (r > .02f && mo < 1) {
                a.desenha("vg_domo", m.da(), 0, mo <= 0 ? UltGl.VEU : UltGl.ALFA, u.set("uC", p.x, p.y, p.z, r).set("uK", t).set("uMo", mo));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the earth it tears out ----------

    static final class Cortina {
        private final Malha m = new Malha(() -> Fogo.tubo(30, 300));
        private final Vals u = new Vals();
        private final float sem, vira;

        Cortina(float sem, float vira, float[] claro, float[] escuro) {
            this.sem = sem;
            this.vira = vira;
            u.set("uCla", claro).set("uEscu", escuro);
        }

        void desenha(UltAto a, float t, Vector3f p, float r, float alto, float mo) {
            if (alto > .05f && mo < 1) {
                a.desenha("vg_cortina", m.da(), 0, UltGl.SOLIDA, u.set("uC", p.x, p.y, p.z, r).set("uJ", alto, mo, sem, vira).set("uK", t));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- threads of energy turning round ----------

    static final class Fios {
        private final Malha m;
        private final int n;
        private final Vals u = new Vals();

        // Round a ball.
        Fios(Sorte r, int n, float... cor) {
            this(n, new float[n * 4], new float[n * 4], 18, 0, cor, (a, b) -> {
                for (int i = 0; i < n; i++) {
                    Vector3f d = un(r);
                    poe(a, i, d.x, d.y, d.z, r.f() * 6.283f);
                    poe(b, i, 1.25f + .35f * r.f(), (i % 2 == 1 ? -1 : 1) * (7.6f + 2.8f * r.f()), 1.6f + 1.1f * r.f(), i / (float) n);
                }
            });
        }

        // Along a beam: vel how fast they run, comp how long, volta how much they turn.
        Fios(Sorte r, int n, float vel, float comp, float volta, float[] cor) {
            this(n, new float[n * 4], new float[n * 4], 26, 1, cor, (a, b) -> {
                for (int i = 0; i < n; i++) {
                    poe(a, i, vel * (.7f + .7f * r.f()), .65f + .8f * r.f(), comp * (.6f + .9f * r.f()), 0);
                    poe(b, i, 1.7f + .75f * r.f(), (i % 2 == 1 ? -1 : 1) * (3 + 4 * r.f()), volta * (.7f + .7f * r.f()), (i + r.f()) / n);
                }
            });
        }

        private Fios(int n, float[] a, float[] b, int nos, int feixe, float[] cor, java.util.function.BiConsumer<float[], float[]> enche) {
            this.n = n;
            enche.accept(a, b);
            m = new Malha(() -> Fogo.tubo(nos, 6).each(9, 4, a).each(10, 4, b));
            u.set("uFe", feixe).set("uCor", cor).set("uB", 0, 0, 0, 0).set("uDe", 0, 0, 0).set("uDi", 0, 0, 1);
        }

        private static void poe(float[] o, int i, float... v) {
            System.arraycopy(v, 0, o, i * 4, 4);
        }

        void bola(UltAto a, float t, Vector3f p, float r, float ini, float some) {
            if (r > .01f && some < 1) {
                a.desenha("vg_fio", m.da(), n, UltGl.ALFA, u.set("uK", t).set("uB", p.x, p.y, p.z, r).set("uF", ini, 0, 0, some));
            }
        }

        void feixe(UltAto a, float t, Vector3f de, Vector3f d, float ate, float r, float some) {
            if (r > .01f && some < 1 && ate > .5f) {
                a.desenha("vg_fio", m.da(), n, UltGl.ALFA, u.set("uK", t).set("uDe", de.x, de.y, de.z).set("uDi", d.x, d.y, d.z).set("uF", 0, ate, r, some));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- straight beams out of the ball as the charge ends ----------

    static final class Hastes {
        final Lote l;
        private float ini = 1e9f;

        Hastes(float... cor) {
            l = new Lote("vg_haste", UltGl.ALFA, AZUL, () -> Fogo.tubo(6, 8), 9, 4, 10, 4, 6, 4);
            l.u.set("uCor", cor);
        }

        // d: which way (z along the aim); abre: how much wider its end is
        void um(Vector3f d, float t, float dura, float w, float len, float abre) {
            l.mais(-1e8f, t, 1e8f, d.x, d.y, d.z, t, dura, w, len, 0, abre, 0, 0, 0);
            ini = Math.min(ini, t);
        }

        void desenha(UltAto a, float t, float solta, Vector3f p, float r, float giro, Vector3f mira) {
            if (t > ini && t < solta + .26f) {
                l.u.set("uGi", giro).set("uTo", solta).set("uB", p.x, p.y, p.z, r).set("uDi", mira.x, mira.y, mira.z);
                l.desenha(a, t);
            }
        }
    }
}
