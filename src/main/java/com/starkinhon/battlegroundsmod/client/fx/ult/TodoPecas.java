// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.TodoPedras;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;

// What the SubAlma Todo's moves are drawn with (forja/todo-remake/site/golpes/pecas.js): the air that gets away from between his
// palms, the lit edge on whoever arrives, the hand over a head, the stone that breaks into its little blocks, the roll of earth, the
// wind of whoever flies and the black lightning. Nothing here comes from another soul. The shaders td_* are the page's.
final class TodoPecas {
    static final int CIANO = 0, NEGRO = 1;

    private TodoPecas() {
    }

    static float ha(double n) {
        double s = Math.sin(n * 91.7 + 47.3) * 24634.6345;
        return (float) (s - Math.floor(s));
    }

    // ---------- the ones that come many at a time ----------

    // place, birth; axis (palm to palm), size; pull, how far the mouth turns; life, side, seed, palette
    static Lote estalo(int pal) {
        return new Lote("td_estalo", UltGl.ALFA, pal, () -> Fogo.tubo(14, 72), 3, 4, 5, 4, 6, 4, 7, 4);
    }

    // place, birth; from, to, height; life, seed
    static Lote rolo(int chao) {
        Lote l = new Lote("td_rolo", UltGl.VEU, 0, () -> Fogo.tubo(96, 18), 3, 4, 5, 4, 6, 2);
        float r = (chao >> 16 & 255) / 255f, g = (chao >> 8 & 255) / 255f, b = (chao & 255) / 255f;
        l.u.set("uCl", UltAto.mx(r, 1, .30f), UltAto.mx(g, 1, .30f), UltAto.mx(b, 1, .30f)).set("uEs", r * .56f, g * .52f, b * .50f);
        return l;
    }

    // place, birth; way, length; width, life, bend; turn, seed
    static Lote pancada(int pal) {
        return new Lote("td_pancada", UltGl.SOLIDA, pal, () -> Fogo.tubo(16, 6), 3, 4, 5, 4, 6, 4, 7, 2);
    }

    // place, birth; speed, life; size
    static Lote respingo(int pal, float cai) {
        Lote l = new Lote("td_respingo", UltGl.SOLIDA, pal, () -> Fogo.tubo(5, 4), 3, 4, 5, 4, 6, 1);
        l.u.set("uG", cai);
        return l;
    }

    // ---------- the black lightning ----------

    // chao: lies on the ground, this high at x z (null = it flies)
    record Raio(Vector3f p, Vector3f d, float comp, float w, float t, float atraso, float fica, float some, float torto, SasukePecas.Chao chao) {
    }

    static final class Raios {
        private final Mesh m;
        private final float ini, fim;
        private final List<float[]> a = new ArrayList<>(), b = new ArrayList<>(), c = new ArrayList<>(), d = new ArrayList<>(), tn = new ArrayList<>();
        private final List<Integer> ix = new ArrayList<>();
        private final Sorte r;

        Raios(List<Raio> l, int semente) {
            r = new Sorte(semente);
            float i0 = 1.0e9f, f0 = -1.0e9f;
            for (Raio e : l) {
                float s = r.f(), tot = e.comp * 1.2f;
                List<Vector3f> p = fractal(e.p, new Vector3f(e.d).mul(e.comp).add(e.p), 4, e.torto);
                faixa(e, p, e.w, 0, tot, s);
                float[] q = new float[p.size()];
                for (int i = 1; i < q.length; i++) {
                    q[i] = q[i - 1] + p.get(i).distance(p.get(i - 1));
                }
                for (int k = 1 + (int) (r.d() * 3); k > 0; k--) {
                    int i = 3 + (int) (r.d() * (p.size() - 7));
                    Vector3f g = new Vector3f(p.get(i + 1)).sub(p.get(i));
                    g = g.lengthSquared() < 1.0e-8f ? new Vector3f(e.d) : g.normalize();
                    g.add(new Vector3f(r.f() * 2 - 1, e.chao != null ? 0 : r.f() * 2 - 1, r.f() * 2 - 1).mul(1.1f));
                    g = g.lengthSquared() < 1.0e-8f ? new Vector3f(e.d) : g.normalize();
                    faixa(e, fractal(p.get(i), g.mul(e.comp * (.28f + .28f * r.f())).add(p.get(i)), 3, .25f), e.w * .55f, q[i], tot, s);
                }
                i0 = Math.min(i0, e.t);
                f0 = Math.max(f0, e.t + (e.atraso + e.fica + e.some) * .05f);
            }
            ini = i0;
            fim = f0;
            int[] faces = ix.stream().mapToInt(Integer::intValue).toArray();
            m = new Mesh(faces).data(0, 3, new float[a.size() * 3]).data(3, 4, junta(a)).data(5, 4, junta(b)).data(6, 4, junta(c)).data(7, 4, junta(d)).data(4, 3, junta(tn));
        }

        private List<Vector3f> fractal(Vector3f de, Vector3f ate, int n, float k) {
            List<Vector3f> p = new ArrayList<>(List.of(new Vector3f(de), new Vector3f(ate)));
            Vector3f d = new Vector3f(ate).sub(de).normalize(), s1 = new Vector3f(d).cross(Math.abs(d.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(),
                    s2 = new Vector3f(d).cross(s1);
            float am = de.distance(ate) * k;
            for (int l = 0; l < n; l++) {
                List<Vector3f> q = new ArrayList<>();
                q.add(p.get(0));
                for (int i = 0; i < p.size() - 1; i++) {
                    float u = (r.f() * 2 - 1) * am, v = (r.f() * 2 - 1) * am;
                    q.add(new Vector3f(p.get(i)).lerp(p.get(i + 1), .5f).fma(u, s1).fma(v, s2));
                    q.add(p.get(i + 1));
                }
                p = q;
                am *= .5f;
            }
            return p;
        }

        private void faixa(Raio e, List<Vector3f> p, float w0, float raiz, float tot, float s) {
            float q = raiz;
            int o = a.size(), n = p.size();
            if (e.chao != null) {
                p.forEach(x -> x.y = e.chao.em(x.x, x.z) + .045f);
            }
            for (int i = 0; i < n; i++) {
                if (i > 0) {
                    q += p.get(i).distance(p.get(i - 1));
                }
                Vector3f g = new Vector3f(p.get(Math.min(n - 1, i + 1))).sub(p.get(Math.max(0, i - 1)));
                if (g.lengthSquared() < 1.0e-8f) {
                    g.set(e.d);
                }
                g.normalize();
                float w = i == n - 1 ? 0 : w0 * (float) Math.pow(1 - i / (n - 1f), .6) * (.65f + .7f * r.f());
                for (int x = 1; x >= -1; x -= 2) {
                    a.add(new float[] {p.get(i).x, p.get(i).y, p.get(i).z, x});
                    b.add(new float[] {q, Math.min(1, q / tot), e.comp, w});
                    c.add(new float[] {e.t, e.atraso, e.fica, e.some});
                    d.add(new float[] {s, e.chao != null ? 1 : 0, 0, 0});
                    tn.add(new float[] {g.x, g.y, g.z});
                }
                if (i > 0) {
                    for (int k : new int[] {-2, -1, 0, -1, 1, 0}) {
                        ix.add(o + i * 2 + k);
                    }
                }
            }
        }

        private static float[] junta(List<float[]> l) {
            int n = l.isEmpty() ? 0 : l.get(0).length;
            float[] v = new float[l.size() * n];
            for (int i = 0; i < l.size(); i++) {
                System.arraycopy(l.get(i), 0, v, i * n, n);
            }
            return v;
        }

        boolean acabou(float t) {
            return t > fim;
        }

        // halo: the red glow round it, drawn before the bolt itself
        void desenha(UltAto x, float t, boolean halo) {
            if (t <= ini || t >= fim) {
                return;
            }
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-2, -4);
            x.desenha("td_raio", m, 0, UltGl.ALFA, new Vals().set("uK", t).set("uHa", halo ? 1 : 0).set("uPal", NEGRO));
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
        }

        void livra() {
            m.free();
        }
    }

    // ---------- a body in light ----------

    // His body in four of his own poses, box by box: middle, half of each side (feet at 0, facing +z).
    static final float[][] SOCO = {{.21f, 1.483f, .196f, .233f, 0, -.023f, -.005f, .228f, -.054f, .023f, .054f, .227f},
            {.108f, .926f, .184f, .15f, -.013f, -.18f, .108f, .328f, .066f, .083f, -.042f, .072f}, {-.077f, 1.125f, .693f, .117f, 0, .005f, .016f, .056f, -.364f, -.001f, .116f, .018f},
            {.283f, .869f, -.189f, -.114f, 0, -.027f, -.046f, .289f, .195f, .022f, .067f, -.094f}, {-.171f, .314f, -.067f, .11f, .005f, -.039f, .063f, .272f, .213f, .034f, -.074f, .085f},
            {.168f, .344f, .267f, .11f, -.001f, -.039f, -.065f, .288f, -.191f, .033f, .067f, .09f}};
    static final float[][] GANCHO = {{-.177f, 1.543f, -.175f, .234f, 0, -.013f, -.009f, .169f, -.163f, .009f, .163f, .168f},
            {-.084f, 1.033f, .011f, .173f, .032f, -.154f, -.084f, .341f, -.024f, .074f, .024f, .088f}, {-.422f, 1.567f, .235f, .11f, 0, -.04f, -.018f, -.383f, -.051f, -.04f, .016f, -.109f},
            {.083f, 1.15f, -.387f, -.11f, 0, -.04f, -.092f, .226f, .253f, .026f, .09f, -.071f}, {-.154f, .367f, -.107f, .113f, .001f, -.032f, .045f, .308f, .163f, .029f, -.056f, .099f},
            {.158f, .597f, .153f, .112f, .01f, -.032f, -.079f, .291f, -.181f, .021f, .065f, .095f}};
    static final float[][] VOADOR = {{-.28f, 1.475f, .218f, .234f, 0, .012f, .007f, .194f, -.131f, -.01f, .131f, .194f},
            {-.143f, 1.011f, .175f, .181f, 0, .149f, -.143f, .269f, .175f, -.057f, -.075f, .069f}, {-.459f, 1.168f, -.174f, -.11f, 0, .041f, .123f, -.037f, .327f, .004f, .117f, .011f},
            {.065f, 1.231f, .702f, .117f, 0, -.009f, -.028f, -.061f, -.345f, -.002f, .115f, -.02f}, {-.142f, .513f, -.314f, .102f, -.051f, .029f, .034f, .22f, .272f, -.057f, -.076f, .068f},
            {.129f, .602f, -.07f, .113f, -.005f, .032f, -.071f, .193f, .285f, -.022f, -.098f, .061f}};
    static final float[][] RUSH = {{.022f, 1.519f, .218f, .227f, -.032f, -.051f, .022f, .229f, -.047f, .056f, .041f, .224f},
            {0, .995f, .074f, .234f, 0, 0, 0, .295f, .191f, 0, -.064f, .098f}, {-.528f, 1.096f, .115f, -.024f, 0, .115f, .327f, .181f, .068f, -.055f, .103f, -.011f},
            {.528f, 1.096f, .115f, -.024f, 0, -.115f, -.327f, .181f, .068f, .055f, .103f, -.011f}, {-.106f, .507f, -.331f, .117f, .003f, 0, -.006f, .214f, .279f, .003f, -.093f, .071f},
            {.106f, .444f, -.381f, .117f, -.003f, 0, .006f, .245f, .252f, -.002f, -.084f, .082f}};

    // Hollow, only its edge lit (OCO), or smeared behind him (BORRA).
    static final class Vulto {
        static final int OCO = 1, BORRA = 2;
        private final Mesh m;
        private final Vals u = new Vals();

        Vulto(float[][] pose, int modo, float rx, float rz, float escala, float semente) {
            List<float[]> p = new ArrayList<>(), n = new ArrayList<>();
            List<Integer> ix = new ArrayList<>();
            int cabeca = 0;
            for (float[] c : pose) {
                Vector3f[] e = {new Vector3f(c[3], c[4], c[5]), new Vector3f(c[6], c[7], c[8]), new Vector3f(c[9], c[10], c[11])};
                int[] cortes = {3, cabeca++ == 0 ? 6 : 9, 3};
                for (int f = 0; f < 6; f++) {
                    int q = f / 2, i1 = (q + 1) % 3, i2 = (q + 2) % 3, a = cortes[i1], b = cortes[i2], o = p.size();
                    float s = f % 2 == 0 ? 1 : -1;
                    for (int i = 0; i <= a; i++) {
                        for (int j = 0; j <= b; j++) {
                            float[] w = new float[3];
                            w[q] = s;
                            w[i1] = i * 2f / a - 1;
                            w[i2] = j * 2f / b - 1;
                            Vector3f x = new Vector3f(c[0], c[1], c[2]), g = new Vector3f();
                            for (int k = 0; k < 3; k++) {
                                x.fma(w[k], e[k]);
                                g.fma((w[k] * (k == 1 ? .5f : 1)) + (k == q ? s * .5f : 0), new Vector3f(e[k]).normalize());
                            }
                            x = GokuPecas.vira(x.x * escala, x.y * escala, x.z * escala, rx, rz);
                            g = GokuPecas.vira(g.x, g.y, g.z, rx, rz).normalize();
                            p.add(new float[] {x.x, x.y, x.z});
                            n.add(new float[] {g.x, g.y, g.z});
                            if (i < a && j < b) {
                                int k = o + i * (b + 1) + j;
                                for (int z : new int[] {k, k + b + 1, k + 1, k + 1, k + b + 1, k + b + 2}) {
                                    ix.add(z);
                                }
                            }
                        }
                    }
                }
            }
            float[] h = new float[p.size()];
            for (int i = 0; i < h.length; i++) {
                h[i] = p.get(i)[1] / 1.9f;
            }
            m = new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, Raios.junta(p)).data(6, 3, Raios.junta(n)).data(5, 1, h);
            u.set("uMo", modo).set("uSe", semente).set("uHa", 0).set("uPal", CIANO).set("uB", 0, 0, 0).set("uC", 0, 0, 0).set("uPuxa", 0, 0, 0);
        }

        void desenha(UltAto a, Vector3f onde, float f, float q, Vector3f puxa) {
            if (f > .004f) {
                a.desenha("td_vulto", m, 0, UltGl.ALFA, u.set("uA", onde.x, onde.y, onde.z).set("uFo", f).set("uQ", q).set("uPuxa", puxa == null ? new float[3] : new float[] {puxa.x, puxa.y, puxa.z}));
            }
        }

        void livra() {
            m.free();
        }
    }

    // The thin lit edge round a body as it stands this frame: each of its boxes a little bigger, only what sticks out behind it.
    static void borda(UltAto a, Corpo c, float f, float some, float grossa) {
        List<float[]> l = c.pontos();
        List<float[]> caixas = new ArrayList<>();
        for (int i = 0; i + 24 <= l.size(); i += 24) {
            Vector3f m = new Vector3f();
            for (int k = 0; k < 24; k++) {
                float[] v = l.get(i + k);
                m.add(v[0] / 24, v[1] / 24, v[2] / 24);
            }
            // a layer of clothes over the same limb: only the outer one counts
            float r = m.distance(l.get(i)[0], l.get(i)[1], l.get(i)[2]);
            float[] mesma = null;
            for (float[] x : caixas) {
                if (m.distance(x[1], x[2], x[3]) < .05f && Math.abs(x[4] - r) < .12f) {
                    mesma = x;
                }
            }
            if (mesma == null) {
                caixas.add(new float[] {i, m.x, m.y, m.z, r});
            } else if (r > mesma[4]) {
                mesma[0] = i;
                mesma[4] = r;
            }
        }
        if (caixas.isEmpty()) {
            return;
        }
        int n = caixas.size() * 24, o = 0;
        float[] p = new float[n * 3], nn = new float[n * 3], q = new float[n * 3];
        int[] ix = new int[n / 4 * 6];
        for (float[] cx : caixas) {
            int de = (int) cx[0];
            Vector3f[] e = new Vector3f[3];
            int ne = 0;
            for (int k = 0; k < 24 && ne < 3; k += 4) {
                float[] v = l.get(de + k);
                Vector3f g = new Vector3f(v[3], v[4], v[5]);
                boolean nova = true;
                for (int j = 0; j < ne; j++) {
                    nova &= Math.abs(e[j].dot(g)) < .7f;
                }
                if (nova) {
                    e[ne++] = g;
                }
            }
            for (int k = 0; k < 24; k++, o++) {
                float[] v = l.get(de + k);
                Vector3f x = new Vector3f(v[0] - cx[1], v[1] - cx[2], v[2] - cx[3]), w = new Vector3f();
                for (int j = 0; j < ne; j++) {
                    w.fma(Math.signum(x.dot(e[j])), e[j]);
                }
                p[o * 3] = v[0];
                p[o * 3 + 1] = v[1];
                p[o * 3 + 2] = v[2];
                q[o * 3] = w.x;
                q[o * 3 + 1] = w.y;
                q[o * 3 + 2] = w.z;
                nn[o * 3] = v[3];
                nn[o * 3 + 1] = v[4];
                nn[o * 3 + 2] = v[5];
            }
        }
        for (int i = 0, k = 0; i < n; i += 4) {
            for (int z : new int[] {0, 1, 2, 0, 2, 3}) {
                ix[k++] = i + z;
            }
        }
        Mesh m = new Mesh(ix).data(0, 3, p).data(1, 3, nn).data(3, 3, q);
        Vector3f onde = a.rel(c.onde());
        // (over the picture, not solid: its edge fades)
        RenderSystem.enableCull();
        org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_FRONT);
        a.desenha("td_borda", m, 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(onde)).set("uG", grossa * .0586f).set("uFo", f).set("uSo", some).set("uPe", onde.y).set("uPal", CIANO));
        org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_BACK);
        RenderSystem.disableCull();
        m.free();
    }

    // ---------- the single ones ----------

    static final class Sos {
        private final Malha quad = new Malha(UltGl::quad), casca = new Malha(() -> Fogo.tubo(26, 40)), bola = new Malha(() -> UltGl.ball(14, false));

        // The hand over a head. lado 1 the left one, -1 the right; f how much of it.
        void mao(UltAto a, Vector3f p, float raio, float gira, float lado, float f) {
            if (raio > .01f && f > .01f) {
                a.desenha("td_mao", quad.da(), 0, UltGl.FRENTE, new Vals().set("uP", p.x, p.y, p.z).set("uRa", raio).set("uGi", gira).set("uEsp", lado).set("uFo", f).set("uPal", CIANO));
            }
        }

        // The shell of wind: p its nose, d the way it goes.
        void vento(UltAto a, Vector3f p, Vector3f d, float w, float comp, float f) {
            if (f > .01f && d.lengthSquared() > 1.0e-6f) {
                a.desenha("td_vento", casca.da(), 0, UltGl.ALFA, new Vals().set("uP", p.x, p.y, p.z).set("uD", d.x, d.y, d.z).set("uW", w).set("uL", comp).set("uFo", f).set("uPal", CIANO));
            }
        }

        void clarao(UltAto a, Vector3f p, float raio, float f, float semente, int pal) {
            if (raio > .01f && f > .005f) {
                a.desenha("td_clarao", quad.da(), 0, UltGl.FRENTE, new Vals().set("uP", p.x, p.y, p.z).set("uRa", raio).set("uFo", f).set("uSe", semente).set("uPal", pal));
            }
        }

        // The black hole with its red edge: f 1 whole, 0 torn away.
        void miolo(UltAto a, Vector3f p, float raio, float f, float semente) {
            if (raio > .01f && f > .01f) {
                a.desenha("td_miolo", bola.da(), 0, UltGl.SOLIDA, new Vals().set("uP", p.x, p.y, p.z).set("uRa", raio).set("uFo", f).set("uSe", semente).set("uPal", NEGRO));
            }
        }

        void livra() {
            quad.livra();
            casca.livra();
            bola.livra();
        }
    }

    // ---------- the stone that breaks ----------

    static final class Cacos {
        private final Mesh m;
        private final Vals u = new Vals();

        // tam: the stone's size; emp: the push of what broke it; chao: how high the ground is there
        Cacos(BlockState bloco, float tam, int semente, Vector3f onde, Vector3f emp, float chao, float luz) {
            TodoPedras.Forma f = TodoPedras.forma(tam, semente);
            TextureAtlasSprite[] s = TodoPedras.lados(bloco);
            float lado = tam * .9f, c = lado / f.n();
            int n = f.todas().size(), o = 0;
            float[] p = new float[n * 12], uv = new float[n * 8], nn = new float[n * 12], ce = new float[n * 12];
            int[] ix = new int[n * 6];
            for (TodoPedras.Face q : f.todas()) {
                TextureAtlasSprite x = s[q.d().ordinal()];
                float[] v = q.cantos();
                float c2 = Math.min(c, .99f), u0 = q.u0(c) * (1 - c2), v0 = q.v0(c) * (1 - c2);
                for (int i = 0; i < 4; i++) {
                    int k = o * 4 + i;
                    float[] meio = {(q.x() + .5f) * c - lado / 2, (q.y() + .5f) * c - lado / 2, (q.z() + .5f) * c - lado / 2};
                    for (int j = 0; j < 3; j++) {
                        p[k * 3 + j] = meio[j] + v[i * 3 + j] * c * .499f;
                        ce[k * 3 + j] = meio[j];
                    }
                    nn[k * 3] = q.d().getStepX();
                    nn[k * 3 + 1] = q.d().getStepY();
                    nn[k * 3 + 2] = q.d().getStepZ();
                    uv[k * 2] = x.getU(u0 + TodoPedras.U[i] * c2);
                    uv[k * 2 + 1] = x.getV(v0 + TodoPedras.V[i] * c2);
                }
                System.arraycopy(new int[] {o * 4, o * 4 + 1, o * 4 + 2, o * 4, o * 4 + 2, o * 4 + 3}, 0, ix, o * 6, 6);
                o++;
            }
            m = new Mesh(ix).data(0, 3, p).data(2, 2, uv).data(6, 3, nn).data(5, 3, ce);
            u.mat("modelMatrix", new Matrix4f().translation(onde)).set("uSe", semente * 1.7f).set("uChaoY", chao).set("uEmp", emp.x, emp.y, emp.z).set("uTom", 1, 1, 1).set("uLm", luz, luz, luz);
        }

        void desenha(UltAto a, float q, float veia) {
            if (q >= 0 && q < 2.3f) {
                UltGl.texture("uAtlas", Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
                a.desenha("td_pedra", m, 0, UltGl.SOLIDA, u.set("uQb", q).set("uVe", veia));
            }
        }

        void livra() {
            m.free();
        }
    }
}
