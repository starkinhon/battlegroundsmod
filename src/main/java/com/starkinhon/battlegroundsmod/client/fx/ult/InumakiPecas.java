// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;

// What Inumaki's words are made of (forja/inumaki-remake/site/golpes/voz.js, approved 2026-12-31): air that folds with the sound, words
// carved in layers, the written snake, the seal of his mouth, the megaphone and the mod's own pixel blood.
final class InumakiPecas {
    // the colour of an order, of sleep and of the burst
    static final int ORDEM = 0, SONO = 1, ESTOURO = 2;
    static final float[][] LUZ = {{.42f, .20f, 1}, {.62f, .52f, 1}, {1, .10f, .12f}};
    // every sign of the picture, in its order there
    private static final String SINAIS = "止まれ潰ろ眠吹っ飛べ爆ぜ";
    private static final ResourceLocation LETRAS = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/inumaki_letras.png");
    private static final float PI2 = 6.2831855f;

    private InumakiPecas() {
    }

    private static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    // The picture of the signs, read on another thread before his first word.
    static void aquece() {
        Minecraft.getInstance().getTextureManager().preload(LETRAS, net.minecraft.Util.backgroundExecutor());
    }

    private static float letras() {
        AbstractTexture t = Minecraft.getInstance().getTextureManager().getTexture(LETRAS);
        t.setFilter(true, false);
        return t.getId();
    }

    private static int qual(String texto, int i) {
        return SINAIS.indexOf(texto.charAt(i));
    }

    // ---------- the way a word goes ----------

    // The page's own axes in this place: z the way he speaks, y up, x to the left of who speaks; o = under his mouth, at his feet.
    record Rumo(Vector3f o, Vector3f x, Vector3f y, Vector3f z) {
        // boca: where the mouth is (1.45 up and .3 ahead on the page)
        static Rumo de(Vector3f boca, Vector3f dir) {
            Vector3f z = new Vector3f(dir);
            if (z.lengthSquared() < 1.0e-6f) {
                z.set(0, 0, 1);
            }
            z.normalize();
            Vector3f x = new Vector3f(z.z, 0, -z.x);
            if (x.lengthSquared() < 1.0e-4f) {
                x.set(1, 0, 0);
            }
            x.normalize();
            Vector3f y = new Vector3f(z).cross(x);
            return new Rumo(new Vector3f(boca).sub(new Vector3f(y).mul(1.45f)).sub(new Vector3f(z).mul(.3f)), x, y, z);
        }

        Vector3f vai(double a, double b, double c) {
            return new Vector3f(x).mul((float) a).add(new Vector3f(y).mul((float) b)).add(new Vector3f(z).mul((float) c));
        }

        Vector3f em(double a, double b, double c) {
            return vai(a, b, c).add(o);
        }
    }

    // ---------- the voice ----------

    // One membrane of air. o where from, d the way, l how far, r0 to r1 how wide; m lobes, k rings, am how wrinkled, fu how deep
    static final class Onda {
        Vector3f o, d;
        float l, r0, r1, t, vel = 40, dura = .5f, m = 5, k = 9, am = .1f, fu = .45f, f = 1, sem = Float.NaN;
        int pal;
        boolean volta;

        Onda(Vector3f o, Vector3f d, float l, float r0, float r1, float t, float vel, float dura) {
            this.o = o;
            this.d = d;
            this.l = l;
            this.r0 = r0;
            this.r1 = r1;
            this.t = t;
            this.vel = vel;
            this.dura = dura;
        }

        Onda jeito(float m, float k, float am, float fu, float f, int pal) {
            this.m = m;
            this.k = k;
            this.am = am;
            this.fu = fu;
            this.f = f;
            this.pal = pal;
            return this;
        }
    }

    // How a word is said (the page's c of In.fala).
    record Jeito(int n, float vel, float dura, float passo, float para, float am, float fu, float f, float abre, int pal) {
    }

    static final class Ondas {
        final Lote l = new Lote("inu_onda", UltGl.ALFA, 0, () -> disco(22, 60, .10f), 9, 4, 10, 4, 6, 4, 7, 4, 8, 4);
        private int k;

        Ondas() {
            segue(new Vector3f());
        }

        // All of them moved by this much (somebody they go with).
        void segue(Vector3f p) {
            l.u.set("uO", p.x, p.y, p.z);
        }

        void uma(float agora, Onda w) {
            Vector3f d = new Vector3f(w.d).normalize();
            l.mais(agora, w.t, w.dura, w.o.x, w.o.y, w.o.z, w.t, d.x, d.y, d.z, w.l, w.r0, w.r1, w.m, w.k, w.dura, w.vel, w.am, Float.isNaN(w.sem) ? ha(k * 1.73 + 2) : w.sem, w.pal, w.f, w.fu, w.volta ? 1 : 0);
            k++;
        }

        // A burst of voice: every wave has lobes, wrinkles and a size of its own.
        void fala(Sorte r, float agora, Vector3f o, Vector3f d, float longe, float r0, float r1, float t, Jeito c) {
            for (int i = 0; i < c.n; i++) {
                Vector3f z = new Vector3f(d).normalize(), x = new Vector3f(.2f, 1, .1f).cross(z).normalize(), y = new Vector3f(z).cross(x);
                double a = r.d() * 6.28, q = c.abre * r.d();
                z.add(x.mul((float) (Math.cos(a) * q))).add(y.mul((float) (Math.sin(a) * q)));
                float g = new float[] {1, .72f, 1.12f, .60f, .9f, .5f, .8f, 1.05f, .66f}[i % 9], u = i / (float) Math.max(1, c.n - 1);
                boolean para = c.para > 0;
                Onda w = new Onda(o, z, longe * (para ? UltAto.mx(1, c.para, u) * (1 - .06f * r.f()) : 1 - .05f * r.f()), r0 * (.7f + .5f * r.f()), r1 * g * (para ? UltAto.mx(1, .55f, u) : 1),
                        t + c.passo * (i + .5f * r.f()), c.vel, c.dura * (.8f + .4f * r.f()));
                w.jeito(new int[] {5, 7, 4, 9, 6, 3, 8}[(int) (r.d() * 7)], 7 + 8 * r.f(), c.am * (.6f + .8f * r.f()), c.fu * (.6f + .8f * r.f()), c.f * (i == 0 ? 1 : .55f + .35f * r.f()), c.pal);
                w.sem = r.f();
                uma(agora, w);
            }
        }
    }

    private static Mesh disco(int nu, int nv, float u0) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3];
        int[] ix = new int[nu * nv * 6];
        for (int i = 0, o = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++, o += 3) {
                p[o] = u0 + (1 - u0) * i / nu;
                p[o + 1] = j / (float) nv * PI2;
            }
        }
        grade(ix, 0, 0, nu, nv);
        return new Mesh(ix).data(0, 3, p);
    }

    private static int grade(int[] ix, int q, int base, int nu, int nv) {
        for (int i = 0; i < nu; i++) {
            for (int j = 0; j < nv; j++) {
                int a = base + i * (nv + 1) + j;
                for (int x : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                    ix[q++] = x;
                }
            }
        }
        return q;
    }

    // ---------- the word ----------

    // One letter as it is this frame: where, how it is turned, its height, how far gone (1 = all), how solid, how hot.
    record Letra(Vector3f p, Quaternionf q, float e, float mo, float a, float h) {
    }

    static final class Palavra {
        private static final int NL = 8, CAM = 20;
        private final Malha m;
        private final String texto;
        private final Vals u = new Vals();

        // cai: how much it runs down like wax as it goes
        Palavra(String texto, int pal, float cai) {
            this.texto = texto;
            int n = texto.length() * CAM;
            m = new Malha(() -> {
                float[] l = new float[n];
                for (int i = 0; i < n; i++) {
                    l[i] = i;
                }
                return new Mesh(new int[] {0, 2, 1, 2, 3, 1}).data(0, 3, -.5f, .5f, 0, .5f, .5f, 0, -.5f, -.5f, 0, .5f, -.5f, 0).each(9, 1, l);
            });
            u.set("uPal", pal).set("uCai", cai);
        }

        int n() {
            return texto.length();
        }

        void desenha(UltAto a, float t, IntFunction<Letra> f) {
            float[] g = new float[NL * 4], q = new float[NL * 4], s = new float[NL * 4];
            boolean on = false;
            for (int i = 0; i < n(); i++) {
                Letra r = f.apply(i);
                if (r == null || r.e < .005f || r.a <= 0 || r.mo >= 1) {
                    continue;
                }
                on = true;
                System.arraycopy(new float[] {r.p.x, r.p.y, r.p.z, r.e}, 0, g, i * 4, 4);
                System.arraycopy(new float[] {r.q.x, r.q.y, r.q.z, r.q.w}, 0, q, i * 4, 4);
                System.arraycopy(new float[] {qual(texto, i), r.mo, r.a, r.h}, 0, s, i * 4, 4);
            }
            if (on) {
                a.desenha("inu_letra", m.da(), n() * CAM, UltGl.VEU, u.set("uG", g).set("uQ", q).set("uS", s).set("uK", t).set("uIm", letras()));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // Turned so its face looks this way.
    static Quaternionf quat(Vector3f frente, Vector3f cima) {
        Vector3f z = new Vector3f(frente).normalize(), x = new Vector3f(cima).cross(z).normalize(), y = new Vector3f(z).cross(x);
        return new Quaternionf().setFromNormalized(new Matrix3f(x, y, z));
    }

    // ---------- the snake ----------

    static final class Cobra {
        private final Malha m = new Malha(() -> {
            int nu = 150;
            float[] p = new float[(nu + 1) * 6];
            int[] ix = new int[nu * 6];
            for (int i = 0, q = 0; i <= nu; i++) {
                p[i * 6] = p[i * 6 + 3] = i / (float) nu;
                p[i * 6 + 1] = -.5f;
                p[i * 6 + 4] = .5f;
                if (i < nu) {
                    for (int k : new int[] {i * 2, i * 2 + 1, i * 2 + 2, i * 2 + 1, i * 2 + 3, i * 2 + 2}) {
                        ix[q++] = k;
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p);
        });
        private final Vals u = new Vals();
        private final float voltas, w, alt;

        Cobra(String texto, int pal, float voltas, float w, float alt) {
            this.voltas = voltas;
            this.w = w;
            this.alt = alt;
            u.set("uPal", pal).set("uT3", qual(texto, 0), qual(texto, 1), qual(texto, 2), 3);
        }

        // c their feet, r how wide it goes round, abre how much of it is wound, mo how far gone, solta how loose
        void desenha(UltAto a, float t, Vector3f c, float r, float altura, float abre, float giro, float mo, float pulso, float solta) {
            if (abre > .01f && mo < 1) {
                a.desenha("inu_cobra", m.da(), 0, UltGl.VEU, u.set("uC", c.x, c.y, c.z, r).set("uVo", alt * altura, voltas, giro, w * altura).set("uZ", abre * 1.03f, mo, pulso, solta).set("uK", t).set("uIm", letras()));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the seal of his mouth ----------

    static final class Selo {
        private final Malha m = new Malha(() -> new Mesh(new int[] {0, 1, 2, 0, 2, 3}).data(0, 3, -4.3f, -1.8f, 0, 4.3f, -1.8f, 0, 4.3f, 1.8f, 0, -4.3f, 1.8f, 0));
        private final Vals u = new Vals();

        // rosto: his face's own place (Olhos.rosto)
        void desenha(UltAto a, Matrix4f rosto, float abre, float luz, float quanto, int pal) {
            if (rosto != null && quanto > .01f) {
                a.desenha("inu_selo", m.da(), 0, UltGl.ALFA, u.mat("modelMatrix", new Matrix4f(rosto).translate(0, 1.15f, 4.62f)).set("uB", abre, luz, pal, quanto));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- blood ----------

    static final class Gotas {
        final Lote l = new Lote("inu_gota", UltGl.SOLIDA, 0, UltGl::cube, 9, 4, 10, 4, 6, 4);
        private int k;

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, 0, dura, g, piso, ha(k++ * 1.9 + 3));
        }
    }

    // ---------- dust ----------

    // One point of the edge it rolls from: where, which way is out, when.
    record Beira(Vector3f p, float fx, float fz, float t) {
    }

    static final class Poeira {
        private static final int NV = 9;
        private final Mesh m;
        private final Vals u = new Vals();
        private final float alto, longe, dura;
        private float ini = 1.0e9f, fim = -1.0e9f;

        Poeira(List<List<Beira>> faixas, float alto, float longe, float dura) {
            this.alto = alto;
            this.longe = longe;
            this.dura = dura;
            int n = 0, f = 0;
            for (List<Beira> l : faixas) {
                n += l.size() * (NV + 1);
                f += (l.size() - 1) * NV * 6;
            }
            float[] pos = new float[n * 3], p = new float[n * 4], c = new float[n * 3];
            int[] ix = new int[f];
            int b = 0, q = 0;
            for (List<Beira> l : faixas) {
                float s = b * .37f;
                q = grade(ix, q, b, l.size() - 1, NV);
                for (int i = 0; i < l.size(); i++) {
                    Beira e = l.get(i);
                    s += i == 0 ? 0 : (float) Math.hypot(e.p.x - l.get(i - 1).p.x, e.p.z - l.get(i - 1).p.z);
                    ini = Math.min(ini, e.t);
                    fim = Math.max(fim, e.t + dura);
                    for (int j = 0; j <= NV; j++, b++) {
                        pos[b * 3 + 1] = j / (float) NV;
                        System.arraycopy(new float[] {e.p.x, e.p.y, e.p.z, e.t}, 0, p, b * 4, 4);
                        System.arraycopy(new float[] {e.fx, e.fz, s}, 0, c, b * 3, 3);
                    }
                }
            }
            m = new Mesh(ix).data(0, 3, pos).data(3, 4, p).data(4, 3, c);
            u.set("uCp", .9f, .55f, .15f);
        }

        void desenha(UltAto a, float t) {
            if (t > ini && t < fim) {
                a.desenha("inu_poeira", m, 0, UltGl.ALFA, u.set("uPo", t, dura, alto, longe));
            }
        }

        void livra() {
            m.free();
        }
    }

    // ---------- the megaphone ----------

    static final class Megafone {
        private static final float[] BRANCO = {.92f, .90f, .86f}, PRETO = {.13f, .12f, .16f}, CINZA = {.42f, .40f, .44f};
        private final Malha m = new Malha(Megafone::forma);
        private final Vals u = new Vals();

        // lugar: in pixels of his head, or of his own hands
        void desenha(UltAto a, Matrix4f lugar, float aceso, float luz) {
            a.desenha("inu_mega", m.da(), 0, UltGl.SOLIDA, u.mat("modelMatrix", lugar).set("uV", aceso).set("uLm", luz));
        }

        void livra() {
            m.livra();
        }

        private static Mesh forma() {
            List<float[]> l = new ArrayList<>();
            torno(l, 24, BRANCO, new float[][] {{0, .01f}, {0, .95f}, {.5f, 1.05f}, {.7f, .8f}, {1.6f, .95f}, {3.4f, 1.35f}, {5.4f, 1.95f}, {7.2f, 2.75f}, {8.6f, 3.7f}, {9.2f, 4.15f}, {9.7f, 4.3f}, {9.75f, 4.05f}, {8.9f, 3.5f},
                    {6.8f, 2.3f}, {4.6f, 1.3f}, {4.6f, .01f}}, PRETO, PRETO, PRETO, null, null, null, null, null, null, PRETO, PRETO, PRETO, CINZA, CINZA, CINZA);
            torno(l, 16, new float[] {.30f, .28f, .34f}, new float[][] {{4.6f, .01f}, {5.4f, .75f}, {7.6f, 1.15f}, {8.1f, 1}, {8.1f, .01f}});
            caixa(l, 0, -1.5f, 2.6f, .42f, .7f, .9f, PRETO);
            caixa(l, 0, -3.2f, 2.2f, .5f, 1.6f, .55f, PRETO);
            caixa(l, 0, -2.3f, 3.2f, .16f, .45f, .16f, new float[] {.75f, .12f, .14f});
            int n = l.size();
            float[] p = new float[n * 3], q = new float[n * 3], c = new float[n * 3];
            int[] ix = new int[n];
            for (int i = 0; i < n; i++) {
                ix[i] = i;
                System.arraycopy(l.get(i), 0, p, i * 3, 3);
                System.arraycopy(l.get(i), 3, q, i * 3, 3);
                System.arraycopy(l.get(i), 6, c, i * 3, 3);
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(4, 3, c);
        }

        private static void tri(List<float[]> l, Vector3f a, Vector3f b, Vector3f c, float[] cor) {
            Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
            if (n.lengthSquared() > 0) {
                n.normalize();
            }
            for (Vector3f q : new Vector3f[] {a, b, c}) {
                l.add(new float[] {q.x, q.y, q.z, n.x, n.y, n.z, cor[0], cor[1], cor[2]});
            }
        }

        // perfil: {how far along, how wide}; cores: of each ring, null = cor
        private static void torno(List<float[]> l, int s, float[] cor, float[][] perfil, float[]... cores) {
            for (int i = 0; i < perfil.length - 1; i++) {
                float[] a = perfil[i], b = perfil[i + 1], c = i < cores.length && cores[i] != null ? cores[i] : cor;
                for (int j = 0; j < s; j++) {
                    Vector3f p = volta(a, j, s), q = volta(a, j + 1, s), d = volta(b, j, s), e = volta(b, j + 1, s);
                    tri(l, p, q, d, c);
                    tri(l, q, e, d, c);
                }
            }
        }

        private static Vector3f volta(float[] a, int k, int s) {
            double g = k / (double) s * Math.PI * 2;
            return new Vector3f((float) Math.cos(g) * a[1], (float) Math.sin(g) * a[1], a[0]);
        }

        private static void caixa(List<float[]> l, float x, float y, float z, float a, float b, float c, float[] cor) {
            for (int f = 0; f < 6; f++) {
                Vector3f[] q = new Vector3f[4];
                for (int i = 0; i < 4; i++) {
                    float s = (f & 1) * 2 - 1, u = (i == 1 || i == 2 ? 1 : -1) * s, v = i > 1 ? 1 : -1;
                    float[] p = new float[3];
                    p[f >> 1] = s;
                    p[((f >> 1) + 1) % 3] = u;
                    p[((f >> 1) + 2) % 3] = v;
                    q[i] = new Vector3f(x + a * p[0], y + b * p[1], z + c * p[2]);
                }
                tri(l, q[0], q[1], q[2], cor);
                tri(l, q[0], q[2], q[3], cor);
            }
        }
    }
}
