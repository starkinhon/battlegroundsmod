// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// What Choso's blood is made of (forja/choso-remake/site/golpes/sangue.js, approved 2026-12-31): one wet skin for everything, dark where
// it is thick, bright red where it is thin; it only gives back the light of the sky, nothing here glows.
final class ChosoPecas {
    private ChosoPecas() {
    }

    // The ground under a point.
    interface Chao {
        float em(float x, float z, float y);
    }

    static Casca jato(int nu, int nv) {
        return new Casca("ch_jato", nu, nv, 1, UltGl.SOLIDA);
    }

    static Casca bola() {
        return new Casca("ch_bola", 26, 34, 1, UltGl.SOLIDA);
    }

    // y: how low, how tall, how near and how far from the body they come out.
    static Casca fios(int quantos, float... y) {
        Casca c = new Casca("ch_fios", 30, 7, quantos, UltGl.SOLIDA);
        c.u.set("uY", y.length == 4 ? y : new float[] {.75f, 1, .34f, .3f});
        return c;
    }

    // ---------- drops ----------

    // They stretch the way they fly, hit the ground, flatten and dry.
    static final class Gotas {
        static final float CAI = 17;
        final Lote l = new Lote("ch_gota", UltGl.SOLIDA, 0, () -> UltGl.ball(2, false), 3, 4, 5, 4, 4, 4);
        private final Chao chao;
        private int k;

        Gotas(Chao chao) {
            this.chao = chao;
            l.u.set("uG", CAI);
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g) {
            uma(agora, p, v, t, dura, g, 1);
        }

        // e: how much it stretches
        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float e) {
            // where it comes down
            float q = (v.y + (float) Math.sqrt(Math.max(0, v.y * v.y + 2 * CAI * 1.2f))) / CAI, a = (1 - UltAto.exp(-q * .6f)) / .6f;
            l.mais(agora, t, dura, p.x, p.y, p.z, KamePecas.ha(k++ * 1.73 + 2), v.x, v.y, v.z, t, g, Math.min(p.y, chao.em(p.x + v.x * a, p.z + v.z * a, p.y)), dura, e);
        }

        // The page's punhado: n of them out of a point, round a way. f how fast, ab how wide, g how big, raio how loose, esp over how long.
        void punhado(Sorte r, float agora, int n, Vector3f p, Vector3f d, float t, float f, float ab, float g, float raio, float esp, float dura) {
            for (int i = AtoGoku.n(n); i > 0; i--) {
                float pe = (float) Math.pow(r.d(), 2.6), vel = f * (.3f + .9f * r.f()) * (1.15f - .5f * pe);
                Vector3f v = KamePecas.esfera(r).mul(ab).add(d).normalize().mul(vel);
                uma(agora, new Vector3f(p).add((r.f() - .5f) * raio, (r.f() - .5f) * raio, (r.f() - .5f) * raio), v, t + esp * r.f(), dura * (.7f + .6f * r.f()), g * (.35f + 1.5f * pe));
            }
        }
    }

    // ---------- dust ----------

    static final class Poeira {
        final Lote l = new Lote("ch_poeira", UltGl.ALFA, 0, () -> UltGl.ball(3, false), 3, 4, 5, 4, 4, 2);
        private int k;

        Poeira() {
            l.u.set("uCr", .40f, .39f, .40f);
        }

        // n balls round p, out to R, thrown at f; up how much they rise
        void nuvem(Sorte r, float agora, Vector3f p, int n, float R, float f, float t, float g, float dura, float up) {
            for (int i = AtoGoku.n(n); i > 0; i--) {
                double a = r.d() * 6.283, q = R * (.4 + .6 * r.d());
                float x = (float) Math.cos(a), z = (float) Math.sin(a), quando = t + .05f * r.f(), vive = dura * (.6f + .7f * r.f());
                l.mais(agora, quando, vive, p.x + x * (float) q, p.y + .1f * r.f(), p.z + z * (float) q, KamePecas.ha(k++ * 1.91 + 3), x * f * (.4f + r.f()), up * r.f(), z * f * (.4f + r.f()), quando,
                        vive, g * (.55f + .8f * r.f()));
            }
        }
    }

    // ---------- claws ----------

    // Blood that hardens as it comes out of the ground: twisted, each bent its own way, never a crown of points.
    static final class Espinhos {
        final Lote l = new Lote("ch_espinho", UltGl.SOLIDA, 0, () -> Fogo.tubo(16, 9), 3, 4, 5, 4, 4, 4);
        private int k;

        void moita(Sorte r, float agora, Vector3f p, float raio, int n, float h, float t, float dura, Chao chao) {
            for (int i = AtoGoku.n(n); i > 0; i--) {
                double a = r.d() * 6.283, q = raio * Math.sqrt(r.d());
                float c = (float) Math.pow(r.d(), 1.4), x = p.x + (float) (Math.cos(a) * q), z = p.z + (float) (Math.sin(a) * q), quando = t + .16f * r.f() * r.f(), vive = dura * (.85f + .3f * r.f());
                l.mais(agora, quando, vive, x, chao.em(x, z, p.y) - .08f, z, KamePecas.ha(k++ * 2.3 + 1), (float) a, h * (.38f + .85f * c), .055f + .10f * c + .03f * r.f(), quando, .25f + 1.05f * r.f(), vive, 0, 0);
            }
        }
    }

    // ---------- sheets ----------

    // Blood that bursts: a thin sheet that opens in crooked tongues, tears and comes apart.
    static final class Lencois {
        private record Um(float t, float dura, Vals u) {
        }

        private final List<Um> l = new ArrayList<>();
        private final Casca c = new Casca("ch_lencol", 34, 110, 1, UltGl.SOLIDA);

        // R how wide, fundo how far it goes, cai how much it falls, piso the ground
        void um(Vector3f p, Vector3f d, float R, float fundo, float sem, float t, float dura, float cai, float piso) {
            Vector3f n = new Vector3f(d);
            if (n.lengthSquared() < 1.0e-6f) {
                n.set(0, 1, 0);
            }
            n.normalize();
            l.add(new Um(t, dura, new Vals().set("uP", p.x, p.y, p.z).set("uD", n.x, n.y, n.z).set("uF", R, fundo, 0, sem).set("uC", cai).set("uCh", piso)));
        }

        void desenha(UltAto a, float t) {
            l.removeIf(x -> t > x.t + x.dura);
            for (Um x : l) {
                if (t > x.t) {
                    c.desenha(a, null, x.u.set("uK", (t - x.t) / x.dura));
                }
            }
        }

        void livra() {
            c.livra();
        }
    }

    // ---------- the Red Scale ----------

    // A box of the model a little bigger than it is, in its pixels: from its corner a to b.
    static Mesh caixa(float ax, float ay, float az, float bx, float by, float bz) {
        float[] a = {ax, ay, az}, b = {bx, by, bz}, p = new float[72], n = new float[72];
        int[] ix = new int[36], q = {0, 1, 2, 2, 1, 3};
        for (int f = 0; f < 6; f++) {
            int e = f >> 1, g = (e + 1) % 3, h = (e + 2) % 3;
            for (int k = 0; k < 4; k++) {
                int o = (f * 4 + k) * 3;
                p[o + e] = (f & 1) == 0 ? a[e] : b[e];
                p[o + g] = (k & 1) == 0 ? a[g] : b[g];
                p[o + h] = k < 2 ? a[h] : b[h];
                n[o + e] = (f & 1) * 2 - 1;
            }
            for (int k = 0; k < 6; k++) {
                ix[f * 6 + k] = f * 4 + q[k];
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }
}
