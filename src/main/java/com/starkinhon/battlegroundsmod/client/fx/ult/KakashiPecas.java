// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The pieces of Kakashi's moves (forja/kakashi-remake/site/golpes/kk.js, approved 2026-12-31), with the page's own numbers.
final class KakashiPecas {
    private KakashiPecas() {
    }

    // The page's own dice: the same three numbers always give the same one.
    static float h(double a, double b, double c) {
        double s = Math.sin(a * 127.1 + b * 311.7 + c * 74.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    static float h(double a, double b) {
        return h(a, b, 0);
    }

    static float h(double a) {
        return h(a, 0, 0);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // How one bolt is: s its seed, w how thick, abre how broken, galhos branches, per ticks per drawing (0 = its own), chao the
    // ground it never goes under, ponta how thick at the tip, br how bright, passo and niv how fine it breaks, fixo it holds its
    // drawing, inteiro it is all there at once, agarra it ends on something.
    static final class Jeito {
        float s, w, abre, per, chao, ponta, br, passo;
        int galhos, niv;
        boolean fixo, inteiro, agarra;

        private Jeito nasce(double s, double w) {
            this.s = (float) s;
            this.w = (float) w;
            abre = .22f;
            per = 0;
            chao = Float.NaN;
            ponta = .25f;
            br = 1;
            passo = .22f;
            galhos = 2;
            niv = 5;
            fixo = inteiro = agarra = false;
            return this;
        }

        Jeito abre(double v) {
            abre = (float) v;
            return this;
        }

        Jeito galhos(int v) {
            galhos = v;
            return this;
        }

        Jeito per(double v) {
            per = (float) v;
            return this;
        }

        Jeito chao(double v) {
            chao = (float) v;
            return this;
        }

        Jeito ponta(double v) {
            ponta = (float) v;
            return this;
        }

        Jeito passo(double v) {
            passo = (float) v;
            return this;
        }

        Jeito niv(int v) {
            niv = v;
            return this;
        }

        Jeito fixo() {
            fixo = true;
            return this;
        }

        Jeito inteiro() {
            inteiro = true;
            return this;
        }

        Jeito agarra() {
            agarra = true;
            return this;
        }
    }

    interface Curva {
        float em(float q, int i);
    }

    // Broken bolts that redraw themselves, each by its own clock: they run from root to tip, thicken and thin from point to point
    // and throw branches. No drawing comes back the same. All of them are one mesh made again every frame.
    static final class Veias {
        private final int cabe;
        private final float[] p, d, s;
        private final Mesh malha;
        private final Jeito j = new Jeito();
        private final Vals nucleo = new Vals().set("uCapa", 1).set("uTom", 1, 1, 1), luz = new Vals().set("uCapa", 5.5f).set("uTom", 1, 1, 1);
        private int k;
        // through his own eyes: where they are. A bolt that passes near them is thinner, and none goes through them.
        Vector3f olho;

        Veias(int trechos) {
            cabe = trechos;
            p = new float[trechos * 12];
            d = new float[trechos * 12];
            s = new float[trechos * 16];
            int[] ix = new int[trechos * 6];
            for (int i = 0; i < trechos; i++) {
                int a = i * 4, o = i * 6;
                ix[o] = a;
                ix[o + 1] = a + 1;
                ix[o + 2] = ix[o + 3] = a + 2;
                ix[o + 4] = a + 1;
                ix[o + 5] = a + 3;
            }
            malha = new Mesh(ix).data(0, 3, p).data(4, 3, d).data(3, 4, s);
        }

        void zera() {
            k = 0;
        }

        Jeito jeito(double s, double w) {
            return j.nasce(s, w);
        }

        // A line that is ready: its points, how thick and how bright along it.
        void linha(List<Vector3f> l, int n, Curva w, Curva b) {
            if (n < 2 || k + n - 1 > cabe) {
                return;
            }
            float x0 = 0, y0 = 0, z0 = 0, w0 = 0, b0 = 0;
            for (int i = 0; i < n; i++) {
                Vector3f a = l.get(Math.max(0, i - 1)), c = l.get(Math.min(n - 1, i + 1)), q = l.get(i);
                float x = c.x - a.x, y = c.y - a.y, z = c.z - a.z, L = (float) Math.sqrt(x * x + y * y + z * z), u = i / (float) (n - 1), ww = w.em(u, i), bb = b.em(u, i);
                L = L < 1.0e-6f ? 1 : 1 / L;
                x *= L;
                y *= L;
                z *= L;
                if (i > 0) {
                    Vector3f o = l.get(i - 1);
                    ponto(0, o, x0, y0, z0, w0, b0, (i - 1f) / (n - 1));
                    ponto(2, q, x, y, z, ww, bb, u);
                    k++;
                }
                x0 = x;
                y0 = y;
                z0 = z;
                w0 = ww;
                b0 = bb;
            }
        }

        private void ponto(int qual, Vector3f q, float x, float y, float z, float w, float b, float u) {
            if (olho != null) {
                w = Math.min(w, .014f * Math.max(0, q.distance(olho) - .5f));
            }
            for (int e = 0; e < 2; e++) {
                int o = (k * 4 + qual + e) * 3, f = (k * 4 + qual + e) * 4;
                p[o] = q.x;
                p[o + 1] = q.y;
                p[o + 2] = q.z;
                d[o] = x;
                d[o + 1] = y;
                d[o + 2] = z;
                s[f] = e * 2 - 1;
                // the shader throws out what has no width at all: a tip still needs its triangle
                s[f + 1] = Math.max(w, 2.0e-4f);
                s[f + 2] = b;
                s[f + 3] = u;
            }
        }

        // A broken way from a to b: bent in the middle, and again in each half.
        private static List<Vector3f> caminho(Vector3f a, Vector3f b, float s, float abre, int teto, float passo, float chao) {
            float am = a.distance(b);
            int niv = Math.max(2, Math.min(teto, Math.round((float) (Math.log(Math.max(am, 1.0e-3f) / passo) / Math.log(2)))));
            Vector3f e = new Vector3f(b).sub(a);
            if (e.lengthSquared() < 1.0e-8f) {
                e.set(0, 1, 0);
            }
            e.normalize();
            Vector3f x = (Math.abs(e.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(e).normalize(), y = new Vector3f(e).cross(x);
            List<Vector3f> l = new ArrayList<>(3);
            l.add(new Vector3f(a));
            l.add(new Vector3f(b));
            for (int q = 0; q < niv; q++) {
                List<Vector3f> n = new ArrayList<>(l.size() * 2);
                n.add(l.get(0));
                for (int i = 1; i < l.size(); i++) {
                    Vector3f m = new Vector3f(l.get(i - 1)).lerp(l.get(i), .38f + .24f * h(s, i, q));
                    float g = am * abre * (.35f + .65f * h(s + 3, i, q)), f = h(s + 7, i, q) * 6.283f, c = Mth.cos(f) * g, z = Mth.sin(f) * g;
                    m.add(x.x * c + y.x * z, x.y * c + y.y * z, x.z * c + y.z * z);
                    if (!Float.isNaN(chao)) {
                        m.y = Math.max(m.y, chao + .04f);
                    }
                    n.add(m);
                    n.add(l.get(i));
                }
                l = n;
                am *= .52f;
            }
            return l;
        }

        void raio(float t, Vector3f a, Vector3f b, Jeito o) {
            float tk = t * 20 + h(o.s, 5) * 9, per = o.per > 0 ? o.per : 2 + 3 * h(o.s, 6);
            double ep = o.fixo ? 0 : Math.floor(tk / per);
            float u = o.fixo ? .3f : (float) (tk / per - ep), s = (float) (o.s * 13.7 + ep * 3.1), vai = o.fixo || o.inteiro ? 1 : Math.min(1, u * 3.2f + .25f);
            float grosso = o.w * (o.fixo ? 1 : 1 - .72f * UltAto.su((u - .35f) / .65f)) * (.72f + .28f * h(s, 9)), br = o.br * (o.fixo ? 1 : 1 - .55f * UltAto.su((u - .5f) / .5f));
            if (grosso < .001f) {
                return;
            }
            List<Vector3f> l = caminho(a, b, s, o.abre, o.niv, o.passo, o.chao);
            int n = l.size(), fim = Math.max(2, (int) Math.ceil(n * vai));
            float po = o.ponta;
            boolean agarra = o.agarra;
            linha(l, Math.min(n, fim), (q, i) -> grosso * (1 - (1 - po) * i / (n - 1)) * (.62f + .76f * h(s, i, 4)) * (i == 0 ? .7f : i == fim - 1 && fim < n ? .3f : i == n - 1 ? agarra ? .8f : .05f : 1), (q, i) -> br);
            float longe = a.distance(b);
            Vector3f e = new Vector3f(b).sub(a).div(Math.max(longe, 1.0e-4f));
            for (int g = 0; g < o.galhos; g++) {
                int i = 1 + (int) Math.floor(h(s, g, 21) * (n - 3));
                if (i >= fim - 1) {
                    continue;
                }
                Vector3f c = new Vector3f(e).add((h(s, g, 22) - .5f) * 1.9f, (h(s, g, 23) - .5f) * 1.9f, (h(s, g, 24) - .5f) * 1.9f), de = l.get(i);
                boolean chao = !Float.isNaN(o.chao);
                if (chao && de.y < o.chao + .3f) {
                    c.y *= .15f;
                }
                if (c.lengthSquared() < 1.0e-6f) {
                    continue;
                }
                Vector3f q = c.normalize().mul(longe * (.18f + .30f * h(s, g, 25))).add(de);
                if (chao) {
                    q.y = Math.max(q.y, o.chao + .04f);
                }
                List<Vector3f> r = caminho(de, q, s + g * 5 + 40, o.abre * 1.1f, 4, o.passo, o.chao);
                int nc = r.size();
                float w0 = grosso * (1 - (1 - po) * i / n) * .55f, sg = s + g;
                linha(r, nc, (z, x) -> w0 * (1 - .95f * x / (nc - 1)) * (.6f + .8f * h(sg, x, 5)), (z, x) -> br * .9f);
            }
        }

        void desenha(UltAto a) {
            if (k == 0) {
                return;
            }
            malha.usa = k * 6;
            malha.change(0, k * 12);
            malha.change(4, k * 12);
            malha.change(3, k * 16);
            a.desenha("kk_veia", malha, 0, UltGl.ALFA, luz);
            a.desenha("kk_veia", malha, 0, UltGl.ALFA, nucleo);
        }

        void livra() {
            malha.free();
        }
    }

    // The heart that blinds: white in the middle, cyan round it and needles of light that change at every drawing. que: another
    // colour than the lightning's (the Mangekyo).
    static final class Nucleo {
        private static final float[] AZUL = {0, 0, 0};
        private Mesh malha;
        private final Vals u = new Vals();
        private final float miolo, frente, ritmo;
        private float raio, forca;

        Nucleo() {
            this(.13f, .5f, 20, AZUL);
        }

        Nucleo(float miolo, float frente, float ritmo, float... que) {
            this.miolo = miolo;
            this.frente = frente;
            this.ritmo = ritmo;
            u.set("uQue", que.length == 3 ? que : AZUL);
        }

        void em(Vector3f p, float raio, float forca) {
            this.raio = raio;
            this.forca = forca;
            if (p != null) {
                u.set("uC", p.x, p.y, p.z, raio);
            }
            u.set("uJ", forca, miolo, frente, ritmo);
        }

        void apaga() {
            forca = 0;
        }

        void desenha(UltAto a) {
            if (raio <= .01f || forca <= .01f) {
                return;
            }
            if (malha == null) {
                malha = UltGl.ball(2, false);
            }
            a.desenha("kk_nucleo", malha, 0, UltGl.ALFA, u);
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    // Soft smoke: each puff one volume that swells, turns inside and opens in wisps.
    static final class Fumo {
        final Lote l;
        private final float denso;
        private int qual;

        private Fumo(float denso, float freia, float[] claro, float[] escuro) {
            this.denso = denso;
            l = new Lote("kk_fumo", UltGl.ALFA, 0, () -> UltGl.ball(3, false), 9, 4, 10, 4, 6, 4);
            l.u.set("uFreia", freia).set("uSug", 0, 0, 0, 0).set("uCla", claro).set("uTer", escuro);
        }

        static Fumo terra(float denso) {
            return new Fumo(denso, 2.4f, new float[] {.80f, .72f, .60f}, new float[] {.42f, .34f, .27f});
        }

        // what a summoning leaves
        static Fumo branca() {
            return new Fumo(.95f, 2.4f, new float[] {.98f, .98f, 1}, new float[] {.58f, .62f, .72f});
        }

        static Fumo clara() {
            return new Fumo(.6f, 2.4f, new float[] {.95f, .93f, .88f}, new float[] {.62f, .58f, .52f});
        }

        // all of it goes in to p, turning
        void suga(Vector3f p) {
            l.u.set("uSug", p.x, p.y, p.z, 1);
        }

        // chao: the height it lies on
        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float raio, float chao) {
            l.mais(agora, t, dura, p.x, p.y, p.z, h(qual++ * 1.7), v.x, v.y, v.z, t, dura, raio, denso, chao);
        }
    }

    interface Voo {
        // where chip i is (x, y, z) and how big, in o; false = not there
        boolean em(int i, float[] o);
    }

    // Loose chips, each its own cut, turn and size, moved by the page's formulas.
    static final class Cacos {
        private final int n;
        private final float giro;
        private final float[] p, q, cor, um = new float[4];
        private final boolean folha;
        private final Vals u = new Vals();
        private Mesh malha;
        private int vivos;

        Cacos(int n, float giro, float brilho, boolean folha, float[]... cores) {
            this.n = n;
            this.giro = giro;
            this.folha = folha;
            p = new float[n * 4];
            q = new float[n * 4];
            cor = new float[n * 3];
            pinta(cores);
            u.set("uBri", brilho);
        }

        void pinta(float[]... cores) {
            for (int i = 0; i < n; i++) {
                float[] c = cores[(int) (h(i, 4) * cores.length)];
                float k = .8f + .4f * h(i, 5);
                for (int j = 0; j < 3; j++) {
                    cor[i * 3 + j] = c[j] * k;
                }
            }
            if (malha != null) {
                malha.change(8, n * 3);
            }
        }

        void em(float t, Voo f) {
            vivos = 0;
            for (int i = 0; i < n; i++) {
                boolean ha = f.em(i, um) && um[3] > .002f;
                for (int j = 0; j < 4; j++) {
                    p[i * 4 + j] = ha ? um[j] : 0;
                }
                if (ha) {
                    vivos++;
                    q[i * 4] = h(i, 1);
                    q[i * 4 + 1] = h(i, 2);
                    q[i * 4 + 2] = h(i, 3);
                    q[i * 4 + 3] = t * giro * (.5f + h(i, 6)) * (h(i, 7) > .5f ? 1 : -1) + i;
                }
            }
        }

        void some() {
            vivos = 0;
        }

        void desenha(UltAto a) {
            if (vivos == 0) {
                return;
            }
            if (malha == null) {
                malha = tetra(folha ? .12f : 1).each(6, 4, p).each(7, 4, q).each(8, 3, cor);
            }
            malha.change(6, n * 4);
            malha.change(7, n * 4);
            a.desenha("kk_caco", malha, n, UltGl.SOLIDA, u);
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    private static Mesh tetra(float chata) {
        float k = .57735f;
        float[][] v = {{k, k, k * chata}, {-k, -k, k * chata}, {-k, k, -k * chata}, {k, -k, -k * chata}};
        int[][] f = {{2, 1, 0}, {0, 3, 2}, {1, 3, 0}, {2, 3, 1}};
        float[] p = new float[36], n = new float[36];
        int[] ix = new int[12];
        for (int i = 0; i < 4; i++) {
            Vector3f a = new Vector3f(v[f[i][0]]), b = new Vector3f(v[f[i][1]]), c = new Vector3f(v[f[i][2]]), nn = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
            Vector3f[] t = {a, b, c};
            for (int j = 0; j < 3; j++) {
                int o = (i * 3 + j) * 3;
                p[o] = t[j].x;
                p[o + 1] = t[j].y;
                p[o + 2] = t[j].z;
                n[o] = nn.x;
                n[o + 1] = nn.y;
                n[o + 2] = nn.z;
                ix[i * 3 + j] = i * 3 + j;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    // A glint of eight points, always facing the eye.
    static final class Brilho {
        private Mesh malha;
        private final Vals u = new Vals();
        private boolean ha;

        void em(Vector3f p, float raio, float gira, float forca) {
            ha = raio > .01f && forca > .01f && p != null;
            if (ha) {
                u.set("uC", p.x, p.y, p.z, raio).set("uB", gira, forca);
            }
        }

        void desenha(UltAto a) {
            if (!ha) {
                return;
            }
            if (malha == null) {
                malha = UltGl.quad();
            }
            a.desenha("kk_brilho", malha, 0, UltGl.ALFA, u);
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    // The eye of the great Kamui: a flat disc of light running in a spiral to the black in its middle.
    static final class Vortice {
        private Mesh malha;
        private final Vals u = new Vals();
        private boolean ha;

        // eixo: the way it faces
        void em(Vector3f c, Vector3f eixo, float raio, float forca, float giro) {
            ha = raio > .05f && forca > .01f;
            if (ha) {
                u.mat("modelMatrix", new Matrix4f().translation(c).rotate(new Quaternionf().rotationTo(new Vector3f(0, 0, 1), eixo)).scale(raio)).set("uO", forca, giro, 0, 0);
            }
        }

        void desenha(UltAto a) {
            if (!ha) {
                return;
            }
            if (malha == null) {
                malha = UltGl.quad();
            }
            a.desenha("kk_vortice", malha, 0, UltGl.ALFA, u);
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    // The seal of the ninken, written on the very tops of the blocks from his hand to the place he aims, so it follows the ground.
    static final class Selo {
        private final Mesh malha;
        private final Vals u = new Vals();
        private final float[] cova = new float[8];

        // de, ate: on the ground, from the act's anchor
        Selo(UltAto a, Vector3f de, Vector3f ate) {
            List<float[]> l = new ArrayList<>();
            float ex = ate.x - de.x, ez = ate.z - de.z, q = Math.max(1.0e-4f, ex * ex + ez * ez);
            for (int x = Mth.floor(Math.min(de.x, ate.x) - 3); x <= Math.max(de.x, ate.x) + 3; x++) {
                for (int z = Mth.floor(Math.min(de.z, ate.z) - 3); z <= Math.max(de.z, ate.z) + 3; z++) {
                    float px = x + .5f - de.x, pz = z + .5f - de.z, k = Math.max(0, Math.min(1, (px * ex + pz * ez) / q)), fx = px - ex * k, fz = pz - ez * k;
                    if (fx * fx + fz * fz < (k >= .99f ? 11 : 1.8f)) {
                        float y = de.y + (ate.y - de.y) * k, c = UltCena.chao(a.ancora, x + .5, z + .5, y);
                        l.add(new float[] {x, Math.abs(c - y) > 1.6f ? y : c, z});
                    }
                }
            }
            float[] p = new float[l.size() * 12];
            int[] ix = new int[l.size() * 6];
            for (int i = 0; i < l.size(); i++) {
                float[] b = l.get(i);
                for (int j = 0; j < 4; j++) {
                    p[i * 12 + j * 3] = b[0] + (j == 1 || j == 2 ? 1 : 0);
                    p[i * 12 + j * 3 + 1] = b[1] + .025f;
                    p[i * 12 + j * 3 + 2] = b[2] + (j > 1 ? 1 : 0);
                }
                System.arraycopy(new int[] {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3}, 0, ix, i * 6, 6);
            }
            malha = new Mesh(ix).data(0, 3, p);
            u.set("uS", de.x, de.z, ate.x, ate.z).set("uCo", cova);
        }

        void cava(int i, boolean foi) {
            cova[i] = foi ? 1 : 0;
        }

        // escrito: how much of it is written; aceso: lit; op: how much of it is left
        void desenha(UltAto a, float escrito, float aceso, float op) {
            if (escrito > 0 && op > .01f) {
                a.desenha("kk_selo", malha, 0, UltGl.ALFA, u.set("uK", escrito, aceso, op, 0));
            }
        }

        void livra() {
            malha.free();
        }
    }

    // The very blocks of a place torn out one by one and turning down into a point.
    static final class Sugados {
        private record Pedra(BlockState bloco, Vector3f p, float t0, float dura, float a, float w, float s, float y, int luz) {
        }

        private final List<Pedra> l = new ArrayList<>();
        private final Vector3f c;

        // quando: ticks until what is this far goes
        Sugados(UltAto a, Vector3f c, float raio, int quantas, float agora, java.util.function.DoubleUnaryOperator quando) {
            this.c = new Vector3f(c);
            ClientLevel level = Minecraft.getInstance().level;
            UltGl.Sorte r = new UltGl.Sorte(9);
            for (int i = 0; level != null && i < quantas * 3 && l.size() < quantas; i++) {
                Vector3f d = VegetaPecas.un(r).mul(raio * (float) Math.cbrt(r.d()));
                d.y = -Math.abs(d.y);
                BlockPos b = BlockPos.containing(a.ancora.x + c.x + d.x, a.ancora.y + c.y + d.y, a.ancora.z + c.z + d.z);
                BlockState s = level.isLoaded(b) ? level.getBlockState(b) : null;
                if (s == null || s.isAir() || !s.getFluidState().isEmpty()) {
                    continue;
                }
                Vector3f p = a.rel(Vec3.atCenterOf(b));
                l.add(new Pedra(s, p, agora + (float) quando.applyAsDouble(p.distance(c)) / 20, .55f + 1.15f * r.f(), r.f() * 6, 5 + 5 * r.f(), .3f + .7f * r.f(), r.f() * 3.4f - .6f, LevelRenderer.getLightColor(level, BlockPos.containing(a.ancora.x + c.x, a.ancora.y + c.y + 1, a.ancora.z + c.z))));
            }
        }

        void desenha(UltAto a, Vec3 cam, float t) {
            Minecraft mc = Minecraft.getInstance();
            MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
            PoseStack pose = new PoseStack();
            for (Pedra b : l) {
                float u = (t - b.t0) / b.dura;
                if (u <= 0 || u >= 1) {
                    continue;
                }
                Vector3f d = new Vector3f(b.p).sub(c);
                float g = -b.w * u * u * .9f, co = Mth.cos(g), si = Mth.sin(g), en = 1 - (float) Math.pow(u, 1.9), meio = Mth.sin(u * Mth.PI), abre = en * (1 + 1.1f * meio), s = b.s * (1 - .85f * u * u);
                pose.pushPose();
                pose.translate(a.ancora.x + c.x + (d.x * co - d.z * si) * abre - cam.x, a.ancora.y + c.y + d.y * en * (1 - .8f * UltAto.su(u * 3)) + meio * b.y * en - cam.y, a.ancora.z + c.z + (d.x * si + d.z * co) * abre - cam.z);
                pose.mulPose(new Quaternionf().rotationXYZ(b.a * u * 2, b.a * u * 3, b.w * u));
                pose.scale(s, s, s);
                pose.translate(-.5, -.5, -.5);
                WorldBlocks.single(mc.getBlockRenderer(), b.bloco, pose, source, b.luz);
                pose.popPose();
            }
            source.endBatch();
        }
    }
}
