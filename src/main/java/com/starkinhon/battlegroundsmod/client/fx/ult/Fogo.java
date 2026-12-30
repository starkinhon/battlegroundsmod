// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// The fire of Sukuna's arrow, one painted skin for all of it (forja/sukuna-remake/site/golpes/fogo.js): the arrow itself
// (ball, column, shaft and spear head in one shape), loose locks of fire, embers, and the rings of heat.
final class Fogo {
    static final Matrix4f MUNDO = new Matrix4f();
    private static final float SEMPRE = 1.0e6f;
    private static Mesh caixa, crista;

    private Fogo() {
    }

    // ---------- the arrow ----------

    static final class Flecha {
        float rc, rb, g, ab = 1, sol, es = 1, apaga;
        final Vector3f up = new Vector3f(0, 1, 0);
        private final float sem;

        Flecha(float sem) {
            this.sem = sem;
        }

        void zera() {
            rc = rb = g = sol = apaga = 0;
            ab = es = 1;
        }

        // From the back hand to the front one (points in the place's own frame).
        void desenha(UltAto a, Matrix4f lugar, Vector3f tras, Vector3f frente) {
            if (rc <= .003f && rb <= .003f && g <= .01f) {
                return;
            }
            Vector3f d = new Vector3f(frente).sub(tras);
            float l = d.length();
            d.div(l < 1.0e-5f ? 1 : l);
            Vector3f x = new Vector3f(up).cross(d);
            if (x.lengthSquared() < .01f) {
                x.set(Math.abs(d.y) > .93f ? new Vector3f(0, 0, -Math.signum(d.y)) : new Vector3f(0, 1, 0)).cross(d);
            }
            x.normalize();
            Vector3f y = new Vector3f(d).cross(x);
            Matrix4f m = new Matrix4f(lugar).mul(new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, d.x, d.y, d.z, 0, frente.x, frente.y, frente.z, 1));
            Matrix4f vp = new Matrix4f().set(a.v.all("projectionMatrix")).mul(new Matrix4f().set(a.v.all("viewMatrix")));
            float r = Math.max(Math.max(rb * 1.6f, rc * 2.4f), .05f), k = Math.max(1, ab), h = Math.max(r, g * 1.95f * k), w = Math.max(r, g * 1.0f * k);
            Vals v = new Vals().mat("uMat", m).mat("uInv", new Matrix4f(m).invert()).mat("uVP", vp).set("uE", l).set("uRc", rc).set("uRb", rb).set("uG", g).set("uAb", ab)
                    .set("uSol", sol).set("uEs", es).set("uSem", sem).set("uApaga", apaga).set("uB0", -w, -h, Math.min(-l - r, -1.7f * g)).set("uB1", w, h, Math.max(r, 1.4f * g));
            if (caixa == null) {
                caixa = UltGl.cube();
            }
            a.desenha("sukuna_flecha", caixa, 0, UltGl.FUNDO, v);
        }
    }

    // ---------- locks of fire: each with its own path, spin, thickness and moment ----------

    static final class Fios {
        private final List<float[]> l = new ArrayList<>();
        private final float sem, frio;
        private final boolean presa;
        private float ini = SEMPRE, fim = -SEMPRE;
        private Mesh m;
        // one of Bills' colours (Energia) instead of fire
        private int pal = -1;

        Fios(float sem, float frio, boolean presa) {
            this.sem = sem;
            this.frio = frio;
            this.presa = presa;
        }

        Fios pal(int p) {
            pal = p;
            return this;
        }

        void poe(Vector3f a, Vector3f b, float giro, float t, float dura, float comp, float g) {
            livra();
            l.add(new float[] {a.x, a.y, a.z, b.x, b.y, b.z, giro, t, dura, comp, g});
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + dura);
        }

        boolean acabou(float t) {
            return t > fim;
        }

        // ate: nothing born after it shows (the shot cut the forming short).
        void desenha(UltAto a, float t, Matrix4f lugar, Vector3f alvo, float ate) {
            if (l.isEmpty() || t <= ini || t >= fim) {
                return;
            }
            if (m == null) {
                int n = l.size();
                float[] p = new float[n * 4], q = new float[n * 4], c = new float[n * 4];
                for (int i = 0; i < n; i++) {
                    float[] f = l.get(i);
                    System.arraycopy(f, 0, p, i * 4, 3);
                    p[i * 4 + 3] = (float) Tinta.ha(i * 1.37 + sem + 2);
                    System.arraycopy(f, 3, q, i * 4, 4);
                    System.arraycopy(f, 7, c, i * 4, 4);
                }
                m = tubo(24, 6).each(3, 4, p).each(5, 4, q).each(4, 4, c);
            }
            Vals v = new Vals().mat("uLug", lugar).set("uLim", ate < 0 ? SEMPRE : ate).set("uK", t).set("uFrio", frio).set("uPresa", presa ? 1 : 0);
            if (alvo != null) {
                v.set("uAlvo", alvo.x, alvo.y, alvo.z);
            }
            a.desenha(pal < 0 ? "sukuna_fio" : "bills_fio", m, l.size(), UltGl.SOLIDA, v.set("uPal", pal));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // What is left of a big fire: low flames standing on the ground round c, from ini on; the later they light the smaller and
    // the further apart they are, so the fire dies down instead of going out at once.
    static void restos(Fios f, UltGl.Sorte dado, net.minecraft.world.phys.Vec3 ancora, Vector3f c, float raio, int n, float ini, float dura, float alto) {
        for (int i = 0; i < n; i++) {
            float u = (float) Math.pow(i / (double) n, 1.45), a = dado.f() * 6.283f, r = raio * (float) Math.sqrt(.015f + .985f * dado.f()) * (1 - .3f * u), k = (1 - .72f * u) * (.55f + .6f * dado.f());
            float x = c.x + (float) Math.cos(a) * r, z = c.z + (float) Math.sin(a) * r, y = UltCena.chao(ancora, x, z, -1000);
            if (Math.abs(y - c.y) > 14) {
                continue;
            }
            Vector3f p = new Vector3f(x, y - .15f, z);
            f.poe(p, new Vector3f(p).add((dado.f() - .5f) * alto * .35f, alto * k, (dado.f() - .5f) * alto * .35f), (dado.f() - .5f) * 2.6f, ini + dura * u, .75f + .55f * dado.f(),
                    .7f + .25f * dado.f(), alto * k * (.10f + .07f * dado.f()));
        }
    }

    // Along (0 to 1) and round (radians).
    static Mesh tubo(int ns, int nc) {
        float[] p = new float[(ns + 1) * (nc + 1) * 3];
        int[] ix = new int[ns * nc * 6];
        int o = 0, q = 0;
        for (int i = 0; i <= ns; i++) {
            for (int j = 0; j <= nc; j++) {
                p[o++] = i / (float) ns;
                p[o++] = (float) (j / (double) nc * Math.PI * 2);
                p[o++] = 0;
                if (i < ns && j < nc) {
                    int a = i * (nc + 1) + j;
                    for (int k : new int[] {a, a + nc + 1, a + 1, a + 1, a + nc + 1, a + nc + 2}) {
                        ix[q++] = k;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- embers: small solid chips ----------

    static final class Brasas {
        private final List<float[]> l = new ArrayList<>();
        private final float sem, sobe;
        private float ini = SEMPRE, fim = -SEMPRE;
        private Mesh m;
        private int pal = -1;
        private float fica;

        Brasas(float sem, float sobe) {
            this.sem = sem;
            this.sobe = sobe;
        }

        // fica: 1 = dust that keeps its colour as it goes, 0 = embers that cool
        Brasas pal(int p, float fica) {
            pal = p;
            this.fica = fica;
            return this;
        }

        int quantas() {
            return l.size();
        }

        void poe(Vector3f p, Vector3f v, float t, float dura, float g, float vai) {
            livra();
            l.add(new float[] {p.x, p.y, p.z, v.x, v.y, v.z, t, dura, g, vai});
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + dura);
        }

        boolean acabou(float t) {
            return t > fim;
        }

        void desenha(UltAto a, float t, Matrix4f lugar, float ate) {
            if (l.isEmpty() || t <= ini || t >= fim) {
                return;
            }
            if (m == null) {
                int n = l.size();
                float[] p = new float[n * 4], q = new float[n * 4], c = new float[n * 3];
                for (int i = 0; i < n; i++) {
                    float[] f = l.get(i);
                    System.arraycopy(f, 0, p, i * 4, 3);
                    p[i * 4 + 3] = (float) Tinta.ha(i * 2.11 + sem + 5);
                    System.arraycopy(f, 3, q, i * 4, 4);
                    System.arraycopy(f, 7, c, i * 3, 3);
                }
                m = new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5})
                        .data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1).each(3, 4, p).each(5, 4, q).each(4, 3, c);
            }
            a.desenha(pal < 0 ? "sukuna_braseiro" : "bills_brasa", m, l.size(), UltGl.SOLIDA, new Vals().set("uPal", pal).set("uFica", fica).mat("uLug", lugar).set("uLim", ate < 0 ? SEMPRE : ate).set("uK", t).set("uSobe", sobe));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- a ring of heat ----------

    // k: its life, 0 to 1.
    static void onda(UltAto a, Vector3f pe, float raio, float k, float alto, float sem) {
        if (k <= 0 || k >= 1) {
            return;
        }
        if (crista == null) {
            int na = 180, nv = 9;
            float[] p = new float[(na + 1) * (nv + 1) * 3];
            int[] ix = new int[na * nv * 6];
            int o = 0, q = 0;
            for (int i = 0; i <= na; i++) {
                for (int j = 0; j <= nv; j++) {
                    p[o++] = (float) (i / (double) na * Math.PI * 2);
                    p[o++] = j / (float) nv;
                    p[o++] = 0;
                    if (i < na && j < nv) {
                        int b = i * (nv + 1) + j;
                        for (int c : new int[] {b, b + nv + 1, b + 1, b + 1, b + nv + 1, b + nv + 2}) {
                            ix[q++] = c;
                        }
                    }
                }
            }
            crista = new Mesh(ix).data(0, 3, p);
        }
        a.desenha("sukuna_onda", crista, 0, UltGl.SOLIDA, new Vals().set("uPe", pe.x, pe.y, pe.z).set("uOn", raio, k, alto, sem));
    }
}
