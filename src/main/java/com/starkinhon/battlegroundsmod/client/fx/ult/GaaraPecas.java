// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// Gaara's sand (forja/gaara-remake/site/golpes/areia.js, approved 2026-12-31): one material for every move, matter and never
// energy. Each piece is a flat grid the graphics card folds into its shape; what falls off it are grains with a size, a colour and a
// fall of their own.
final class GaaraPecas {
    static final float PI = (float) Math.PI;
    // the grids are the same for every act that asks for them, and stay on the card
    private static final Map<Integer, Mesh> GRADES = new HashMap<>();

    private GaaraPecas() {
    }

    // u goes 0 to 1 in nu steps, a goes 0 to 1 (or all the way round) in na
    static Mesh grade(int nu, int na, boolean volta) {
        return GRADES.computeIfAbsent(nu * 4096 + na * 2 + (volta ? 1 : 0), k -> nova(nu, na, volta));
    }

    private static Mesh nova(int nu, int na, boolean volta) {
        float[] p = new float[(nu + 1) * (na + 1) * 3];
        int[] ix = new int[nu * na * 6];
        for (int i = 0, o = 0, q = 0; i <= nu; i++) {
            for (int j = 0; j <= na; j++) {
                p[o++] = i / (float) nu;
                p[o++] = (float) (j / (double) na * (volta ? Math.PI * 2 : 1));
                p[o++] = 0;
                if (i < nu && j < na) {
                    int k = i * (na + 1) + j;
                    for (int x : new int[] {k, k + na + 1, k + 1, k + 1, k + na + 1, k + na + 2}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static int menos(int n) {
        return FxConfig.effectQuality() < 2 ? n * 2 / 3 : n;
    }

    // The biggest grids go to the card before the first fight asks for them.
    static void aquece() {
        for (Pele p : new Pele[] {onda(2.6f, 84, ONDA, false), onda(1.5f, 70, 130, true), redemoinho(.42f, .8f, 3, 68, 150), new Pele("ga_caixao", 70, 90, true, .34f), corrida(0, 0)}) {
            com.starkinhon.battlegroundsmod.client.fx.Warm.add(() -> {
                p.malha().sobe();
                return true;
            });
        }
    }

    // ---------- a skin of sand ----------

    static final class Pele {
        private final String shader;
        private final int nu, na, modo;
        private final boolean volta;
        final Vals u = new Vals();
        boolean ve;

        Pele(String shader, int nu, int na, boolean volta, float grao) {
            this(shader, nu, na, volta, UltGl.SOLIDA);
            u.set("uGr", grao);
        }

        Pele(String shader, int nu, int na, boolean volta, int modo) {
            this.shader = shader;
            this.nu = menos(nu);
            this.na = menos(na);
            this.volta = volta;
            this.modo = modo;
        }

        Mesh malha() {
            return grade(nu, na, volta);
        }

        void desenha(UltAto a) {
            if (ve) {
                a.desenha(shader, malha(), 0, modo, u);
            }
        }
    }

    static final int ONDA = 260;

    // Sand running under the ground. alto, larg: of the ridge; balanco: how much it winds.
    static Pele corrida(float balanco, float sem) {
        Pele p = new Pele("ga_corrida", 110, 22, false, .34f);
        p.u.set("uG", balanco, sem, 0, 0).set("uHs", new float[16]);
        return p;
    }

    static Pele redemoinho(float alto, float beira, float bracos, int nu, int na) {
        Pele p = new Pele("ga_redemoinho", nu, na, true, .34f);
        p.u.set("uG", alto, beira, bracos, 0);
        return p;
    }

    static void redemoinho(Pele p, float t, Vector3f c, float raio, float forca, float engole, float giro) {
        p.ve = forca > .01f;
        p.u.set("uK", t).set("uC", c.x, c.y, c.z).set("uF", raio, forca, engole, giro);
    }

    // r0, r1: round the feet and at the top; h: how high it climbs
    static void saia(Pele p, float t, Vector3f c, float r0, float r1, float h, float some) {
        p.ve = h > .02f && some < 1;
        p.u.set("uK", t).set("uC", c.x, c.y, c.z).set("uF", r0, r1, h, some);
    }

    static Pele onda(float grosso, int nu, int na, boolean solta) {
        Pele p = new Pele("ga_onda", nu, na, false, solta ? 1 : .34f);
        p.u.set("uG", 0, PI, grosso, 0).set("uRa", solta ? .3f : .8f).set("uD", 0, 0, 0, 0);
        return p;
    }

    // The wall and the sand pouring off its tip. dobra: how far it curls; achata: 1 standing to 0 flat
    static void onda(Pele p, Pele queda, float t, Vector3f c, float raio, float alt, float dobra, float achata, float some) {
        p.ve = alt > .03f && some < 1;
        float[] g = p.u.all("uG");
        g[3] = some;
        p.u.set("uK", t).set("uC", c.x, c.y, c.z).set("uF", raio, alt, dobra, achata);
        if (queda != null) {
            queda.ve = p.ve && achata > .3f;
            queda.u.junta(p.u);
        }
    }

    static Pele queda(int na, float quanto) {
        Pele p = new Pele("ga_queda", 16, na, false, UltGl.ALFA);
        p.u.set("uAl", .8f).set("uFo", quanto);
        return p;
    }

    // ---------- loose sand along a path ----------

    static final class Fita {
        final Pele p = new Pele("ga_fita", 40, 20, true, UltGl.ALFA);
        private final float larg, fluxo, chato;
        private final float[] pts = new float[14 * 3];

        Fita(float larg, float fluxo, float chato, float al) {
            this.larg = larg;
            this.fluxo = fluxo;
            this.chato = chato;
            p.u.set("uAl", al).set("uP", pts);
        }

        interface Caminho {
            Vector3f em(float u);
        }

        void em(float t, float forca, Caminho c) {
            p.ve = forca > .02f;
            if (p.ve) {
                p.u.set("uK", t).set("uF", larg, forca, fluxo, chato);
                for (int i = 0; i < 14; i++) {
                    Vector3f q = c.em(i / 13f);
                    pts[i * 3] = q.x;
                    pts[i * 3 + 1] = q.y;
                    pts[i * 3 + 2] = q.z;
                }
            }
        }
    }

    // ---------- thrown sand ----------

    static final class Lencol {
        final Lote folha, veu;

        Lencol(int na) {
            int k = menos(na);
            folha = new Lote("ga_lencol", UltGl.SOLIDA, 0, () -> nova(30, k, false), 9, 4, 10, 4, 6, 4, 7, 4);
            veu = new Lote("ga_lencolv", UltGl.ALFA, 0, () -> nova(22, k, false), 9, 4, 10, 4, 6, 4, 7, 4);
            folha.u.set("uGr", 1).set("uVeu", 0);
            veu.u.set("uAl", .85f).set("uVeu", 1);
        }

        // rumo: the way it goes in the world (0 = +z), arco: half of its spread, eleva: how steep, jorra: how long the ground keeps
        // throwing, r0: how far from p it starts
        void um(float agora, Vector3f p, float t, float rumo, float arco, float forca, float eleva, float dura, float jorra, float r0, float sem, float g) {
            float[] d = {p.x, p.y, p.z, t, rumo, arco, forca, eleva, g, jorra, dura, 0, r0, sem, 0, 0};
            folha.mais(agora, t, dura, d);
            veu.mais(agora, t, dura, d);
        }
    }

    // ---------- grains ----------

    static final class Graos {
        final Lote l = new Lote("ga_grao", UltGl.SOLIDA, 0, GaaraPecas::pedrinha, 3, 4, 5, 4, 4, 4);
        private int k;

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float s, float peso, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, s, peso, piso, FreezaPecas.ha(k++ * 1.37 + 5));
        }

        // n of them thrown out of c in a cone along d; abre: how wide, raio, alto: of the place they leave from
        void punhado(Sorte r, float agora, int n, Vector3f c, Vector3f d, float f, float t, float abre, float espalha, float raio, float alto, float dura, float s, float piso) {
            Vector3f e = new Vector3f(d).normalize(), x = new Vector3f(Math.abs(e.y) > .9f ? 1 : 0, Math.abs(e.y) > .9f ? 0 : 1, 0).cross(e).normalize(), y = new Vector3f(e).cross(x);
            for (int i = 0; i < n; i++) {
                double a = r.d() * 6.283, b = r.d() * 6.283;
                float q = abre * (float) Math.sqrt(r.d()), g = f * (.3f + r.f()), w = raio * (float) Math.sqrt(r.d());
                Vector3f v = new Vector3f(e).add(new Vector3f(x).mul((float) Math.cos(a) * q)).add(new Vector3f(y).mul((float) Math.sin(a) * q)).normalize().mul(g);
                um(agora, new Vector3f(c).add((float) Math.cos(b) * w, alto * r.f(), (float) Math.sin(b) * w), v, t + espalha * r.f(), dura * (.6f + .7f * r.f()), tam(r) * s, 14, piso);
            }
        }
    }

    // almost all of it tiny, one or another bigger
    static float tam(Sorte r) {
        return .016f + .032f * (float) Math.pow(r.d(), 4);
    }

    private static Mesh pedrinha() {
        float[][] q = {{1, 0, 0}, {-.8f, .2f, 0}, {.1f, 1, 0}, {0, -.85f, .1f}, {0, 0, 1}, {.1f, 0, -1}};
        int[][] f = {{0, 2, 4}, {2, 1, 4}, {1, 3, 4}, {3, 0, 4}, {2, 0, 5}, {1, 2, 5}, {3, 1, 5}, {0, 3, 5}};
        float[] p = new float[f.length * 9], n = new float[p.length];
        int[] ix = new int[f.length * 3];
        int o = 0;
        for (int[] g : f) {
            Vector3f a = new Vector3f(q[g[0]]), k = new Vector3f(q[g[1]]).sub(a).cross(new Vector3f(q[g[2]]).sub(a)).normalize();
            for (int i : g) {
                ix[o / 3] = o / 3;
                for (int j = 0; j < 3; j++) {
                    p[o] = q[i][j];
                    n[o++] = k.get(j);
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }
}
