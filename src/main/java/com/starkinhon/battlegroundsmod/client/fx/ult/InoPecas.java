// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.cl;
import static com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.mx;
import static com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.su;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// The pieces of the SubAlma Ino's moves (forja/ino-remake/site/golpes/mente.js, approved whole 2026-12-31): her spirit in light, the
// threads of thought, the spiral, the tangled thought, the flowers and their pollen, the theatre's curtain and hands, the mind of glass.
final class InoPecas {
    // a pixel of a player's model
    static final float PX = .9375f / 16;
    // how many points the spirit's veil and hair go by
    static final int NP = 16;
    static final float[][] LUZ = {{1, .55f, 1.7f}, {1.6f, 1.25f, 2}, {1.5f, .65f, 1.35f}}, LIL = {{.98f, .74f, .98f}, {.86f, .60f, 1}, {1, .90f, 1}, {.98f, .58f, .82f}},
            OURO = {{1.75f, .98f, .20f}, {1.95f, 1.35f, .48f}, {1.6f, .72f, .10f}}, PETALA = {{.98f, .52f, .78f}, {.99f, .80f, .92f}, {1, .97f, 1}, {.84f, .58f, .98f}};

    private InoPecas() {
    }

    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    // The page's grid: x how far along, y across.
    private static Mesh grade(int a, int b, double larga, double ini) {
        return Fogo.tubo(a, b).molda(p -> p[1] = (float) (ini + p[1] / (Math.PI * 2) * larga));
    }

    // ---------- a soft round light ----------

    static final class Clarao {
        private final Malha m = new Malha(UltGl::quad);
        private final Vals u = new Vals();

        void desenha(UltAto a, Vector3f c, float raio, float forca, float... cor) {
            if (raio > .01f && forca > .004f) {
                a.desenha("in_clarao", m.da(), 0, UltGl.ALFA, u.set("uC", c.x, c.y, c.z).set("uTam", raio).set("uFo", forca).set("uCo", cor.length == 3 ? cor : new float[] {.80f, .42f, 1.40f}));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the diamond ----------

    static final class Losango {
        private final Malha m = new Malha(UltGl::quad);
        private final Vals u = new Vals();

        // n: the way it faces; abre: how much of it is drawn already
        void desenha(UltAto a, float t, Vector3f c, Vector3f n, float raio, float abre, float al) {
            if (raio > .004f && al > .004f) {
                a.desenha("in_losango", m.da(), 0, UltGl.ALFA, u.set("uK", t).set("uC", c.x, c.y, c.z).set("uN", n.x, n.y, n.z).set("uTam", raio).set("uAb", abre).set("uAl", al));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the spirit ----------

    // head, body, right arm, left arm, right leg, left leg: place and turn of each, from standing (0) to flying flat (4), in pixels
    // (forja/ino-remake/mod/voa.js)
    private static final float[][] VOA = {
            {0, 24, 0, 0, 0, 0, 1,
             0, 24, 0, 0, 0, 0, 1,
             -5, 22, 0, -0.4134f, -0.1884f, -0.0879f, 0.8865f,
             5, 22, 0, -0.4134f, 0.1884f, 0.0879f, 0.8865f,
             -1.9f, 11.9983f, 0, 0, 0, 0.0083f, 1,
             1.9f, 12, 0, 0, 0, 0, 1},
            {0, 24, 0, -0.1349f, 0, 0, 0.9909f,
             0, 24, 0, 0, 0, 0, 1,
             -5, 22, 0, -0.6295f, -0.1352f, -0.1124f, 0.7569f,
             5, 22, 0, -0.6087f, 0.1431f, 0.1128f, 0.7722f,
             -1.9036f, 12.2144f, 0.1508f, 0.0376f, 0.0003f, 0.0085f, 0.9993f,
             1.9f, 12.6217f, 0.5001f, 0.0731f, 0, 0, 0.9973f},
            {0, 24, 0, -0.2672f, 0, 0, 0.9636f,
             0, 24, 0, 0, 0, 0, 1,
             -5, 22, 0, -0.8057f, -0.0833f, -0.1168f, 0.5747f,
             5, 22, 0, -0.773f, 0.0974f, 0.1224f, 0.6149f,
             -1.9063f, 12.3631f, 0.2955f, 0.075f, 0.0007f, 0.0087f, 0.9971f,
             1.9f, 12.9715f, 1.0222f, 0.1484f, 0, 0, 0.9889f},
            {0, 24, 0, -0.3947f, 0, 0, 0.9188f,
             0, 24, 0, 0, 0, 0, 1,
             -5, 22, 0, -0.9294f, -0.0393f, -0.1038f, 0.3521f,
             5, 22, 0, -0.8967f, 0.0557f, 0.1181f, 0.4229f,
             -1.908f, 12.4479f, 0.4174f, 0.1118f, 0.001f, 0.0088f, 0.9937f,
             1.9f, 13.0673f, 1.4448f, 0.222f, 0, 0, 0.975f},
            {0, 24, 0, -0.515f, 0, 0, 0.8572f,
             0, 24, 0, 0, 0, 0, 1,
             -5, 22, 0, -0.9915f, -0.0082f, -0.078f, 0.1042f,
             5, 22, 0, -0.9728f, 0.0217f, 0.1022f, 0.2068f,
             -1.9086f, 12.4754f, 0.503f, 0.1476f, 0.0013f, 0.009f, 0.989f,
             1.9f, 12.973f, 1.6737f, 0.2906f, 0, 0, 0.9568f}};
    // x, y, z, w, h, d and where it is on the skin, twice: the body and what is worn over it
    private static final int[][] CAIXAS = {{-4, -8, -4, 8, 8, 8, 0, 0, 32, 0}, {-4, 0, -2, 8, 12, 4, 16, 16, 16, 32}, {0, -2, -2, 0, 12, 4, 40, 16, 40, 32}, {-1, -2, -2, 0, 12, 4, 32, 48, 48, 48},
            {-2, 0, -2, 4, 12, 4, 0, 16, 0, 32}, {-2, 0, -2, 4, 12, 4, 16, 48, 0, 48}};

    static final class Espirito {
        private final Malha[] m = new Malha[6];
        private final Vals u = new Vals();
        private final int pele;
        final Vector3f nuca = new Vector3f(), topo = new Vector3f();

        // w: how many pixels wide an arm is
        Espirito(int pele, int w) {
            this.pele = pele;
            for (int i = 0; i < 6; i++) {
                int[] c = CAIXAS[i].clone();
                if (i == 2 || i == 3) {
                    c[3] = w;
                    c[0] = i == 2 ? 1 - w : -1;
                }
                float g = i == 0 ? .5f : .25f;
                m[i] = new Malha(() -> caixas(c, g));
            }
        }

        // p: the chest, d: the way it goes, deita: 0 standing, 1 like a fish; desfaz: how much of it is gone already
        void desenha(UltAto a, float s, Vector3f p, Vector3f d, float deita, float rola, float al, float desfaz, float esc) {
            float h = (float) Math.hypot(d.x, d.z);
            Quaternionf q = new Quaternionf().rotationYXZ((float) Math.atan2(d.x, d.z), deita * 1.28f - (float) Math.atan2(d.y, h) * deita, rola);
            Vector3f pe = q.transform(new Vector3f(0, -1.12f * esc, 0)).add(p);
            Matrix4f mundo = new Matrix4f().translation(pe).rotate(q).scale(PX * esc).rotateY((float) Math.toRadians(5 * Math.sin(s * 6) * deita));
            Matrix4f[] peca = new Matrix4f[6];
            float k = cl(deita, 0, 1) * 4;
            int i0 = Math.min(3, (int) k);
            float f = k - i0;
            for (int i = 0; i < 6; i++) {
                float[] x = VOA[i0], y = VOA[i0 + 1];
                int o = i * 7;
                Quaternionf v = new Quaternionf(x[o + 3], x[o + 4], x[o + 5], x[o + 6]).slerp(new Quaternionf(y[o + 3], y[o + 4], y[o + 5], y[o + 6]), f);
                peca[i] = new Matrix4f(mundo).translate(mx(x[o], y[o], f), mx(x[o + 1], y[o + 1], f), mx(x[o + 2], y[o + 2], f)).rotate(v);
                if (i == 2 || i == 3) {
                    peca[i].rotateX((float) -Math.toRadians((i == 2 ? 4 * Math.sin(s * 9) : 5 * Math.sin(s * 8 + 1)) * deita));
                }
            }
            Vector3f alto = peca[1].transformPosition(new Vector3f()), baixo = peca[1].transformPosition(new Vector3f(0, -12, 0)), eixo = new Vector3f(alto).sub(baixo).normalize();
            peca[0].transformPosition(nuca.set(0, 7, -4.4f));
            peca[0].transformPosition(topo.set(0, 8, 0));
            Vector3f ce = baixo.lerp(alto, .55f);
            u.set("uCe", ce.x, ce.y, ce.z).set("uEixoC", eixo.x, eixo.y, eixo.z).set("uTom", 1, 1, 1).set("uAl", al).set("uDi", desfaz).set("uPe", 1);
            UltGl.texture("uSkin", pele);
            for (int modo : new int[] {UltGl.FUNDURA, UltGl.ALFA}) {
                for (int i = 0; i < 6; i++) {
                    a.desenha("in_espirito", m[i].da(), 0, modo, u.mat("modelMatrix", peca[i]));
                }
            }
        }

        void livra() {
            for (Malha x : m) {
                x.livra();
            }
        }
    }

    private static final int[][][] LADOS = {{{0, 0, 0}, {1, 0, 0}, {1, 1, 0}, {0, 1, 0}, {0, 0, -1}}, {{1, 0, 1}, {0, 0, 1}, {0, 1, 1}, {1, 1, 1}, {0, 0, 1}}, {{0, 0, 1}, {0, 0, 0}, {0, 1, 0}, {0, 1, 1}, {-1, 0, 0}},
            {{1, 0, 0}, {1, 0, 1}, {1, 1, 1}, {1, 1, 0}, {1, 0, 0}}, {{0, 0, 1}, {1, 0, 1}, {1, 0, 0}, {0, 0, 0}, {0, -1, 0}}, {{0, 1, 0}, {1, 1, 0}, {1, 1, 1}, {0, 1, 1}, {0, 1, 0}}};

    // The game's own box (y up here, +z ahead), and the one worn over it, g bigger.
    private static Mesh caixas(int[] c, float g) {
        float[] p = new float[144], n = new float[144], t = new float[96];
        int[] ix = new int[72];
        int w = c[3], h = c[4], d = c[5], o = 0, x = 0;
        for (int j = 0; j < 2; j++) {
            int u = c[6 + j * 2], v = c[7 + j * 2];
            float e = j * g;
            int[][] uv = {{u + d, v + d, u + d + w, v + d + h}, {u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h}, {u, v + d, u + d, v + d + h}, {u + d + w, v + d, u + 2 * d + w, v + d + h},
                    {u + d, v, u + d + w, v + d}, {u + d + w, v + d, u + d + 2 * w, v}};
            for (int l = 0; l < 6; l++) {
                int[] q = uv[l], r = LADOS[l][4];
                for (int k = 0; k < 4; k++, o++) {
                    int[] b = LADOS[l][k];
                    p[o * 3] = c[0] - e + b[0] * (w + 2 * e);
                    p[o * 3 + 1] = -(c[1] - e + b[1] * (h + 2 * e));
                    p[o * 3 + 2] = -(c[2] - e + b[2] * (d + 2 * e));
                    n[o * 3] = r[0];
                    n[o * 3 + 1] = -r[1];
                    n[o * 3 + 2] = -r[2];
                    t[o * 2] = (k == 1 || k == 2 ? q[2] : q[0]) / 64f;
                    t[o * 2 + 1] = (k > 1 ? q[3] : q[1]) / 64f;
                }
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                    ix[x++] = o - 4 + k;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n).data(2, 2, t);
    }

    // The veil round it, that is torn behind.
    static final class Rastro {
        private final Malha m = new Malha(() -> Fogo.tubo(64, 18));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, float[] pontos, float raio, float al) {
            if (raio > .01f && al > .01f) {
                u.set("uP", pontos).set("uK", t).set("uGro", raio).set("uAl", al);
                a.desenha("in_rastro", m.da(), 0, UltGl.ALFA, u.set("uCas", 1));
                a.desenha("in_rastro", m.da(), 0, UltGl.ALFA, u.set("uCas", 0));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // The ponytail in light, that flies behind her.
    static final class Cabelo {
        private final Malha m = new Malha(() -> Fogo.tubo(28, 12));
        private final Vals u = new Vals();
        private final float[] p = new float[NP * 3];

        void desenha(UltAto a, float t, Vector3f de, Vector3f tras, Vector3f lado, float grosso, float comp, float al) {
            if (al < .01f) {
                return;
            }
            for (int i = 0; i < NP; i++) {
                double k = i / (NP - 1.0), o = Math.sin(t * 7.5 - k * 4.2) * .13 * k + Math.sin(t * 4.1 - k * 6) * .06 * k;
                p[i * 3] = (float) (de.x + tras.x * comp * k + lado.x * o);
                p[i * 3 + 1] = (float) (de.y + tras.y * comp * k + lado.y * o + .10 * Math.sin(k * 3.1) + Math.cos(t * 6.3 - k * 5) * .07 * k);
                p[i * 3 + 2] = (float) (de.z + tras.z * comp * k + lado.z * o);
            }
            u.set("uP", p).set("uK", t).set("uGro", grosso).set("uAl", al).set("uLa", lado.x, lado.y, lado.z);
            a.desenha("in_cabelo", m.da(), 0, UltGl.FUNDURA, u);
            a.desenha("in_cabelo", m.da(), 0, UltGl.ALFA, u);
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- threads of thought ---------- a nerve of light and three fibres round it, each at its own pace

    static final class Fios {
        private static final int FIBRAS = 4;
        private final Lote l = new Lote("in_fio", UltGl.ALFA, 0, () -> Fogo.tubo(72, 6), 9, 4, 10, 4, 6, 4, 7, 4);

        void limpa() {
            l.zera();
        }

        // cresce: how much of it is out; cai: how much it sags; pulso: where the light runs on it (-9 nowhere); solta: 0 whole, 1 it has
        // snapped and whipped away
        void poe(int i, Vector3f a, Vector3f b, float cresce, float al, float cai, float grosso, float pulso, float solta) {
            if (cresce < .004f || al < .004f) {
                return;
            }
            for (int j = 0; j < FIBRAS; j++) {
                l.mais(0, 0, 1, a.x, a.y, a.z, cresce, b.x, b.y, b.z, al, cai, ha(i * 3.1), pulso, grosso, j, solta, 0, 0);
            }
        }

        void desenha(UltAto a, float t) {
            l.desenha(a, t, l.u.set("uCas", 1), UltGl.ALFA);
            l.desenha(a, t, l.u.set("uCas", 0), UltGl.ALFA);
        }

        void livra() {
            l.livra();
        }
    }

    // ---------- Shinranshin's ribbon ----------

    static final class Espiral {
        private final Lote l = new Lote("in_espiral", UltGl.ALFA, 0, () -> grade(240, 8, 1, 0), 9, 4);

        Espiral() {
            l.mais(0, 0, 1, 0, .46f, 1, 3.3f);
            l.mais(0, 0, 1, 3.3f, .16f, .90f, 3.3f);
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f d, float frente, float al, float comp) {
            if (frente > .01f && al > .01f) {
                l.desenha(a, t, l.u.set("uC", c.x, c.y, c.z).set("uD", d.x, d.y, d.z).set("uFr", frente).set("uAl", al).set("uCo", comp), UltGl.ALFA);
            }
        }

        void livra() {
            l.livra();
        }
    }

    // ---------- a thought all tangled up ----------

    static final class Novelo {
        private final Malha m = new Malha(() -> Fogo.tubo(620, 5));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, Vector3f c, float raio, float al, float aparece, float sem) {
            if (raio > .01f && al > .01f) {
                u.set("uK", t).set("uC", c.x, c.y, c.z).set("uTam", raio).set("uAl", al).set("uAp", Math.max(.02f, aparece)).set("uSe", sem);
                a.desenha("in_novelo", m.da(), 0, UltGl.ALFA, u.set("uCas", 1));
                a.desenha("in_novelo", m.da(), 0, UltGl.VEU, u.set("uCas", 0));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- petals and specks ---------- each with a place, a way, a turn, a colour and a life of its own

    record Solto(Vector3f p, Vector3f v, float t, float dura, float tam, float freio, float g, float bal, float[] cor) {
    }

    static final class Soltos {
        final Lote l;
        private int k;

        Soltos(boolean petala) {
            l = new Lote(petala ? "in_petala" : "in_ponto", petala ? UltGl.SOLIDA : UltGl.ALFA, 0, petala ? () -> grade(5, 4, 2, -1) : UltGl::quad, 9, 4, 10, 4, 6, 4, 7, 4, 8, 4);
        }

        void um(float agora, Solto s) {
            l.mais(agora, s.t, s.dura, s.p.x, s.p.y, s.p.z, s.t, s.v.x, s.v.y, s.v.z, s.dura, s.tam, s.freio, s.g, s.bal, s.cor[0], s.cor[1], s.cor[2], ha(k++ * 1.93 + s.t * 7), 0, 0, 0, 0);
        }
    }

    // Clouds of pollen, lit from inside.
    static final class Nuvem {
        final Lote l = new Lote("in_nuvem", UltGl.ALFA, 0, () -> UltGl.ball(4, false), 9, 4, 10, 4, 6, 2);
        private int k;

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float raio) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, raio, ha(k++ * 2.9 + t));
        }
    }

    // ---------- the flowers ---------- cosmos, wide petals with a notched edge; no two alike

    private static final float[][] FLORES = {{.96f, .46f, .74f}, {.99f, .78f, .90f}, {1, .96f, .99f}, {.82f, .56f, .98f}, {.90f, .26f, .58f}, {.97f, .66f, .84f}};

    interface Piso {
        float y(float x, float z);
    }

    static final class Flores {
        private final Lote l = new Lote("in_flor", UltGl.SOLIDA, 0, InoPecas::flor, 9, 4, 10, 4, 6, 4);
        // the top of each
        final List<Vector3f> copas = new java.util.ArrayList<>();

        Flores(Vector3f c, float raio, int n, Sorte r, Piso chao) {
            for (int i = 0; i < n * 4 && copas.size() < n; i++) {
                float a = r.f() * 6.283f, d = raio * (float) Math.sqrt(r.d()), x = c.x + (float) Math.cos(a) * d, z = c.z + (float) Math.sin(a) * d;
                if (copas.stream().anyMatch(q -> Math.hypot(q.x - x, q.z - z) < raio * .085)) {
                    continue;
                }
                float[] cor = FLORES[(int) (Math.pow(r.d(), 1.2) * FLORES.length)];
                float m = .90f + .16f * r.f(), y = chao.y(x, z), s = r.f(), h = .36f + .52f * r.f() * (1 - .35f * d / raio), t = .16f + .10f * r.f(), ab = r.f() < .14f ? .12f : .62f + .38f * r.f();
                l.mais(0, 0, 1, x, y, z, s, h, t, ab, d / raio * .55f + .16f * r.f(), cor[0] * m, cor[1] * m, cor[2] * m, 5 + (int) (r.d() * 4));
                copas.add(new Vector3f(x, y + h + .1f, z));
            }
        }

        // q: since they started to come out; murcha: 0 alive, 1 gone
        void desenha(UltAto a, float t, float q, float murcha, float luz) {
            if (q > 0 && murcha < .999f) {
                l.desenha(a, t, l.u.set("uG", q).set("uMu", murcha).set("uLm", luz, luz, luz), UltGl.SOLIDA);
            }
        }

        void livra() {
            l.livra();
        }
    }

    // One flower: which part (stem, leaf, petal, heart), along, across and which of them.
    private static Mesh flor() {
        int[][] partes = {{0, 4, 3, 1}, {1, 3, 1, 3}, {2, 3, 4, 8}, {3, 2, 6, 1}};
        int nv = 0, ni = 0;
        for (int[] q : partes) {
            nv += (q[1] + 1) * (q[2] + 1) * q[3];
            ni += q[1] * q[2] * q[3] * 6;
        }
        float[] p = new float[nv * 3], qual = new float[nv];
        int[] ix = new int[ni];
        int o = 0, x = 0;
        for (int[] q : partes) {
            for (int c = 0; c < q[3]; c++) {
                int de = o;
                for (int i = 0; i <= q[1]; i++) {
                    for (int j = 0; j <= q[2]; j++) {
                        float w = j / (float) q[2];
                        p[o * 3] = q[0];
                        p[o * 3 + 1] = i / (float) q[1];
                        p[o * 3 + 2] = q[0] == 0 || q[0] == 3 ? w * 6.2832f : w * 2 - 1;
                        qual[o++] = c;
                        if (i < q[1] && j < q[2]) {
                            int k = de + i * (q[2] + 1) + j;
                            for (int e : new int[] {k, k + q[2] + 1, k + 1, k + 1, k + q[2] + 1, k + q[2] + 2}) {
                                ix[x++] = e;
                            }
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(3, 1, qual);
    }

    // ---------- the theatre's curtain ----------

    static final class Cortina {
        private final Malha m = new Malha(() -> Fogo.tubo(9, 420));
        private final Vals u = new Vals();

        void desenha(UltAto a, float t, Vector3f c, float raio, float al, float alta) {
            if (raio > .3f && al > .01f) {
                a.desenha("in_cortina", m.da(), 0, UltGl.ALFA, u.set("uK", t).set("uC", c.x, c.y, c.z).set("uRc", raio).set("uAl", al).set("uAlt2", alta));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the puppeteer's hands ---------- sculpted once (palm, five fingers and wrist melted together); the fingers fold in the shader

    private static final double[][] DED = {{-.33, .60, .088}, {-.112, .74, .094}, {.112, .70, .092}, {.325, .52, .080}};
    private static final double KZ = .43, PL = .60, PR = .100;
    private static final double[] PA = {-.36, -.03, -.16}, PD = norma(-.62, -.16, .62);
    private static CompletableFuture<Object[]> mao;

    private static double[] norma(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    // It takes a while to sculpt: asked for as the theatre starts, wanted two seconds later.
    static void esculpe() {
        if (mao == null) {
            mao = CompletableFuture.supplyAsync(InoPecas::molde);
        }
    }

    private static double capa(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb) {
        double u = bx - ax, v = by - ay, w = bz - az, k = Math.max(0, Math.min(1, ((x - ax) * u + (y - ay) * v + (z - az) * w) / (u * u + v * v + w * w)));
        return Math.sqrt(q(x - ax - u * k) + q(y - ay - v * k) + q(z - az - w * k)) - ra - (rb - ra) * k;
    }

    private static double q(double x) {
        return x * x;
    }

    private static double junta(double a, double b, double k) {
        double h = Math.max(k - Math.abs(a - b), 0) / k;
        return Math.min(a, b) - h * h * k * .25;
    }

    private static double longe(double x, double y, double z) {
        double w = .36 + .07 * Math.max(0, Math.min(1, (z + .5) / .9)), qx = Math.abs(x) - w + .12, qy = Math.abs(y + .03 * Math.cos(x * 3)) - .125 + .10, qz = Math.abs(z + .03) - .46 + .12;
        double d = Math.sqrt(q(Math.max(qx, 0)) + q(Math.max(qy, 0)) + q(Math.max(qz, 0))) + Math.min(Math.max(qx, Math.max(qy, qz)), 0) - .11;
        d = junta(d, capa(x, y, z, 0, 0, -.35, 0, .02, -1.5, .20, .17), .22);
        d = junta(d, capa(x, y, z, -.24, -.07, -.18, -.16, -.05, .1, .13, .10), .12);
        for (double[] e : DED) {
            double x0 = e[0], l = e[1], r = e[2], c = capa(x, y, z, x0, .02, KZ - .1, x0 * 1.16, .02, KZ + l, r * 1.06, r * .80);
            double no = Math.sqrt(q(x - x0 * 1.08) + q(y - .035) + q(z - KZ - l * .5)) - r * 1.08, j = Math.sqrt(q(x - x0) + q(y - .06) + q(z - KZ + .02)) - r * 1.12;
            d = junta(d, Math.min(c, no), .05);
            d = junta(d, j, .07);
        }
        return junta(d, capa(x, y, z, PA[0], PA[1], PA[2], PA[0] + PD[0] * PL, PA[1] + PD[1] * PL, PA[2] + PD[2] * PL, PR * 1.15, PR * .82), .10);
    }

    private static Object[] molde() {
        double h = .042;
        double[] mn = {-1.02, -.34, -1.6};
        int nx = 38, ny = 17, nz = 74, passo = nx * ny;
        double[] f = new double[passo * nz];
        for (int k = 0; k < nz; k++) {
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    f[i + nx * j + passo * k] = longe(mn[0] + i * h, mn[1] + j * h, mn[2] + k * h);
                }
            }
        }
        int[] vi = new int[f.length];
        java.util.Arrays.fill(vi, -1);
        float[] p = new float[f.length], n = new float[f.length], de = new float[f.length];
        int nv = 0;
        int[] canto = {0, 1, nx, nx + 1, passo, passo + 1, passo + nx, passo + nx + 1};
        int[][] lados = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int k = 0; k < nz - 1; k++) {
            for (int j = 0; j < ny - 1; j++) {
                for (int i = 0; i < nx - 1; i++) {
                    int id = i + nx * j + passo * k, quantos = 0;
                    double[] s = new double[3];
                    for (int[] l : lados) {
                        double a = f[id + canto[l[0]]], b = f[id + canto[l[1]]];
                        if (a < 0 != b < 0) {
                            double t = a / (a - b);
                            for (int e = 0; e < 3; e++) {
                                int ca = l[0] >> e & 1, cb = l[1] >> e & 1;
                                s[e] += ca + (cb - ca) * t;
                            }
                            quantos++;
                        }
                    }
                    if (quantos == 0) {
                        continue;
                    }
                    vi[id] = nv;
                    double x = mn[0] + (i + s[0] / quantos) * h, y = mn[1] + (j + s[1] / quantos) * h, z = mn[2] + (k + s[2] / quantos) * h, e = .01;
                    double[] no = norma(longe(x + e, y, z) - longe(x - e, y, z), longe(x, y + e, z) - longe(x, y - e, z), longe(x, y, z + e) - longe(x, y, z - e));
                    p[nv * 3] = (float) x;
                    p[nv * 3 + 1] = (float) y;
                    p[nv * 3 + 2] = (float) z;
                    for (int c = 0; c < 3; c++) {
                        n[nv * 3 + c] = (float) no[c];
                    }
                    int qual = 5;
                    double m = 1e9;
                    for (int c = 0; c < 4 && z > KZ - .12; c++) {
                        double dd = Math.abs(x - DED[c][0] * 1.08);
                        if (dd < m) {
                            m = dd;
                            qual = c;
                        }
                    }
                    double tx = x - PA[0], ty = y - PA[1], tz = z - PA[2], l = tx * PD[0] + ty * PD[1] + tz * PD[2];
                    if (l > .12 && Math.sqrt(q(tx - PD[0] * l) + q(ty - PD[1] * l) + q(tz - PD[2] * l)) < .16 && x < -.42) {
                        qual = 4;
                    }
                    de[nv++] = qual;
                }
            }
        }
        java.util.stream.IntStream.Builder ix = java.util.stream.IntStream.builder();
        int[] eixo = {1, nx, passo};
        for (int k = 1; k < nz - 1; k++) {
            for (int j = 1; j < ny - 1; j++) {
                for (int i = 1; i < nx - 1; i++) {
                    int id = i + nx * j + passo * k;
                    for (int e = 0; e < 3; e++) {
                        boolean f0 = f[id] < 0;
                        if (f0 == f[id + eixo[e]] < 0) {
                            continue;
                        }
                        int b = eixo[(e + 1) % 3], c = eixo[(e + 2) % 3], v0 = vi[id], v1 = vi[id - b], v2 = vi[id - b - c], v3 = vi[id - c];
                        for (int w : f0 ? new int[] {v0, v1, v2, v0, v2, v3} : new int[] {v0, v2, v1, v0, v3, v2}) {
                            ix.add(w);
                        }
                    }
                }
            }
        }
        return new Object[] {ix.build().toArray(), java.util.Arrays.copyOf(p, nv * 3), java.util.Arrays.copyOf(n, nv * 3), java.util.Arrays.copyOf(de, nv)};
    }

    static final class Maos {
        private final Malha m = new Malha(() -> {
            esculpe();
            Object[] q = mao.join();
            return new Mesh((int[]) q[0]).data(0, 3, ((float[]) q[1]).clone()).data(1, 3, (float[]) q[2]).data(3, 1, (float[]) q[3]);
        });
        private final Vals u = new Vals();
        private final Matrix4f[] onde = {new Matrix4f(), new Matrix4f()};
        private final float[][] dedos = {new float[5], new float[5]};

        // which: 0 the left one, 1 the right one; dobra: how folded each finger is, the thumb last
        void poe(int qual, Vector3f p, Quaternionf q, float esc, float[] dobra) {
            onde[qual].translation(p).rotate(q).scale(qual == 0 ? -esc : esc, esc, esc);
            dedos[qual] = dobra;
        }

        void desenha(UltAto a, float al) {
            if (al < .01f) {
                return;
            }
            for (int i = 0; i < 2; i++) {
                u.set("uDo", dedos[i]).set("uAl", al).mat("modelMatrix", onde[i]);
                a.desenha("in_mao", m.da(), 0, UltGl.ALFA, u.set("uCas", 1));
                a.desenha("in_mao", m.da(), 0, UltGl.FUNDURA, u.set("uCas", -1));
                a.desenha("in_mao", m.da(), 0, UltGl.ALFA, u.set("uCas", 0));
            }
        }

        // The tip of a finger, where a string is tied.
        Vector3f ponta(int qual, int dedo) {
            float th = dedos[qual][dedo];
            Vector3f p;
            if (dedo == 4) {
                p = new Vector3f((float) PD[0], (float) PD[1], (float) PD[2]).mul((float) (PL + PR * .8)).rotateAxis(th, .70710678f, 0, .70710678f).add((float) PA[0], (float) PA[1], (float) PA[2]);
            } else {
                float l = (float) DED[dedo][1], r = (float) DED[dedo][2];
                p = new Vector3f(0, 0, l * .5f + r * .8f).rotateX(th * .95f).add(0, 0, l * .5f).rotateX(th).add((float) DED[dedo][0] * 1.16f, .02f, (float) KZ);
            }
            return onde[qual].transformPosition(p);
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the mind of glass ---------- uneven pieces that close round a head, crack and burst, each to its own side

    private static float[] vidro(float x, float y, float z) {
        double a = x + (ha(x * 91 + 1) - .5) * .34, b = y + (ha(y * 77 + x * 13 + 2) - .5) * .34, c = z + (ha(z * 63 + y * 7 + 3) - .5) * .34;
        double[] q = norma(a, b, c);
        return new float[] {(float) q[0], (float) q[1], (float) q[2]};
    }

    private static Mesh vidro() {
        Mesh b = UltGl.ball(2, false);
        float[] p0 = b.pontos();
        int[] f = b.faces();
        Map<String, float[]> feitos = new HashMap<>();
        int n = f.length;
        float[] p = new float[n * 3], m = new float[n * 3], h = new float[n * 3], ba = new float[n * 3];
        int[] ix = new int[n];
        for (int i = 0; i < n; i += 3) {
            float[][] v = new float[3][];
            for (int j = 0; j < 3; j++) {
                float x = p0[f[i + j] * 3], y = p0[f[i + j] * 3 + 1], z = p0[f[i + j] * 3 + 2];
                v[j] = feitos.computeIfAbsent(Math.round(x * 1e3) + "," + Math.round(y * 1e3) + "," + Math.round(z * 1e3), k -> vidro(x, y, z));
            }
            float[] cor = {ha(i * 1.3), ha(i * 2.7 + 5), ha(i * .77 + 9)};
            for (int j = 0; j < 3; j++) {
                int o = (i + j) * 3;
                ix[i + j] = i + j;
                for (int c = 0; c < 3; c++) {
                    p[o + c] = v[j][c];
                    m[o + c] = (v[0][c] + v[1][c] + v[2][c]) / 3;
                    h[o + c] = cor[c];
                    ba[o + c] = c == j ? 1 : 0;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(4, 3, m).data(5, 3, h).data(3, 3, ba);
    }

    static final class Vidro {
        private final Malha m = new Malha(InoPecas::vidro);
        private final Vals u = new Vals();

        // fecha: how closed it is; q: since it burst (below 0 it has not)
        void desenha(UltAto a, Vector3f c, float raio, float fecha, float q, float forca, float sem) {
            if (raio > .01f && fecha > .01f && q < 1.4f) {
                a.desenha("in_vidro", m.da(), 0, UltGl.ALFA, u.set("uC", c.x, c.y, c.z).set("uTam", raio).set("uFe", fecha).set("uQ", q).set("uVe", forca).set("uSe", sem));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- eyes that light up ----------

    static final class Olho {
        private final Malha m = new Malha(UltGl::quad);
        private final Vals u = new Vals();

        // cabeca: the head's own place in the world, y up and z ahead; y in pixels over the neck
        void desenha(UltAto a, Matrix4f cabeca, float y, float k) {
            for (int s = -1; s <= 1; s += 2) {
                a.desenha("in_olho", m.da(), 0, UltGl.ALFA, u.set("uAl", k).mat("modelMatrix", new Matrix4f(cabeca).translate(s * 2.5f * PX, y * PX, 4.62f * PX).scale(2 * PX, 1.5f * PX, PX)));
            }
        }

        void livra() {
            m.livra();
        }
    }
}
