// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

// What the moves of Toji, the final boss, are made of (forja/toji-remake/site/golpes/toji.js, approved 2026-12-30): he has no
// energy, so nothing glows. Steel, torn air, wind in place of smoke, and whole buildings coming down (TojiBlocos).
final class TojiPecas {
    private TojiPecas() {
    }

    static boolean leve() {
        return FxConfig.effectQuality() < 2;
    }

    // ---------- the wind ----------

    // Sheets of air that open out of a blow, curl at the crest and tear into wisps. All of them in one call, and only the ones
    // alive now go to the card.
    static final class Vento {
        private static final int VIVOS = 220;
        private final UltAto ato;
        private final Sorte r;
        private final List<float[]> l = new ArrayList<>();
        final Sopros sopros;
        private final Vals u = new Vals();
        private final float[] a = new float[VIVOS * 4], b = new float[VIVOS * 4], c = new float[VIVOS * 4], d = new float[VIVOS * 4];
        private Mesh m;
        // how far the typhoon has turned
        float gira;

        Vento(UltAto ato, int sem) {
            this.ato = ato;
            r = new Sorte(sem);
            sopros = new Sopros(ato, null, 21, .8f, leve() ? 14 : 22);
        }

        private float sd() {
            return r.f() * 40;
        }

        private void folha(Vector3f p, float t, float... q) {
            float[] v = new float[16];
            SaitamaPecas.poe(v, 0, p.x, p.y, p.z, t);
            System.arraycopy(q, 0, v, 4, 12);
            l.add(v);
        }

        private static Vector3f em(Vector3f c, float a, float raio, float y) {
            return new Vector3f(c.x + (float) Math.cos(a) * raio, c.y + y, c.z + (float) Math.sin(a) * raio);
        }

        // A blow against the ground: it opens all round.
        void baque(Vector3f p, float R, float H, float t) {
            boolean grande = R > 25;
            int n = grande ? 20 : R > 11 ? 7 : R > 6 ? 5 : 3;
            if (leve()) {
                n = Math.max(2, n * 2 / 3);
            }
            float a0 = r.f() * 7, du = grande ? 1.65f : Math.min(1.3f, .5f + .03f * R);
            for (int k = 0; k < n; k++) {
                float q = grande && k % 2 == 1 ? .38f + .3f * r.f() : .62f + .5f * r.f();
                folha(p, t, 0, R * q * 1.05f, H * (grande ? .62f : .46f) * (.55f + .7f * r.f()), du * (.8f + .35f * r.f()),
                        (a0 + k + .5f * r.f()) / n * 6.2832f, 6.2832f / Math.min(n, 9) * (1 + .7f * r.f()), sd(), r.f() < .5f ? 1 : -1, 0, 1, 1, 1);
            }
            int f = Math.round(Math.min(26, 3 + R * .55f));
            for (int k = leve() ? f / 2 : f; k > 0; k--) {
                float an = 6.2832f * r.f(), g = (r.f() - .5f) * .9f, r0 = R * (.15f + .25f * r.f()), r1 = R * (.75f + .6f * r.f()), y = .3f + H * .3f * r.f() * r.f();
                sopros.mais(em(p, an, r0, y), em(p, an + g * .4f, (r0 + r1) / 2, y + H * .10f), em(p, an + g, r1, y + H * .28f * r.f()), t + .02f + .12f * du * r.f(),
                        du * (.4f + .4f * r.f()), .65f, .07f + .012f * R * (.4f + r.f()), 0, r.f());
            }
        }

        // It goes up in a spiral.
        void espiral(Vector3f p, float R, float H, float dur, float t) {
            for (int k = 0, n = leve() ? 7 : 12; k < n; k++) {
                folha(p, t, 1, R * (.6f + .6f * r.f()), H * (.6f + .5f * r.f()), dur * .52f * (.8f + .4f * r.f()), k / (float) n * 6.2832f + r.f(), 1.5f + 1.1f * r.f(), sd(), 1, 0, 1, 1, 1);
            }
        }

        // Along a cut, both sides of it.
        void corte(Vector3f p, float dx, float dz, float comp, float vel, float larg, float H, float t) {
            float[] z = {1, .85f, .55f, .5f, .32f, .3f};
            for (int k = 0, n = leve() ? 4 : 6; k < n; k++) {
                folha(p, t + .015f * k, 2, larg * (.75f + .3f * r.f()), H * .55f * z[k], .95f + .25f * r.f(), 0, 0, sd(), k % 2 == 1 ? 1 : -1, dx, dz, comp, vel);
            }
        }

        // Belts that go round and round.
        void tufao(Vector3f p, float R, float H, float dur, float t) {
            for (int k = 0, n = H > 12 ? leve() ? 7 : 11 : 4; k < n; k++) {
                folha(p, t, 3, R, H, dur, (k + .5f) / n, 1.9f + 1.6f * r.f(), sd(), 1, 0, 1, 1, 1);
            }
        }

        // What had not been born yet never comes.
        void cala(float t) {
            l.removeIf(v -> v[3] > t);
        }

        void desenha(float t) {
            int n = 0;
            for (int i = l.size() - 1; i >= 0; i--) {
                float[] v = l.get(i);
                float q = t - v[3], dura = v[7] + (v[4] == 2 ? v[14] / v[15] : 0);
                if (q >= dura) {
                    l.remove(i);
                } else if (q > 0 && n < VIVOS) {
                    System.arraycopy(v, 0, a, n * 4, 4);
                    System.arraycopy(v, 4, b, n * 4, 4);
                    System.arraycopy(v, 8, c, n * 4, 4);
                    System.arraycopy(v, 12, d, n * 4, 4);
                    n++;
                }
            }
            if (n > 0) {
                if (m == null) {
                    m = malha(leve() ? 88 : 144, leve() ? 9 : 14).each(9, 4, a).each(10, 4, b).each(6, 4, c).each(7, 4, d);
                }
                for (int k : new int[] {9, 10, 6, 7}) {
                    m.change(k, n * 4);
                }
                ato.desenha("tj_vento", m, n, UltGl.ALFA, u.set("uK", t).set("uGi", gira));
            }
            sopros.desenha(t);
        }

        void livra() {
            sopros.livra();
            if (m != null) {
                m.free();
                m = null;
            }
        }

        private static Mesh malha(int nu, int nv) {
            float[] p = new float[(nu + 1) * (nv + 1) * 3];
            for (int i = 0, o = 0; i <= nu; i++) {
                for (int j = 0; j <= nv; j++, o += 3) {
                    p[o] = i / (float) nu;
                    p[o + 1] = j / (float) nv;
                }
            }
            return SaitamaPecas.grade(p, nu, nv, 0);
        }
    }

    // ---------- the tear ----------

    interface Caminho {
        // where the steel was at that moment (p), which way the tear opens from its edge (d), and how wide it is
        float em(float t, Vector3f p, Vector3f d);
    }

    // By where the steel went: the blurred tip, the clear edge, the air behind it coming apart. Thin, down to nothing.
    static final class Rasgo {
        private static final int NR = 40;
        private static Mesh forma;
        // how much of the way it covers (s), how long the air stays torn
        float de, ate, comp, vida;
        private final Caminho f;
        private final float[] p = new float[NR * 4], d = new float[NR * 4];
        private final Vals u = new Vals();
        private float aco, ponta = .3f, forca = 1;

        Rasgo(float de, float ate, float comp, float vida, float sem, Caminho f) {
            this.de = de;
            this.ate = ate;
            this.comp = comp;
            this.vida = vida;
            this.f = f;
            u.set("uP", p).set("uD", d).set("uGr", .05f).set("uSem", sem).set("uFio", 1);
        }

        Rasgo aco(float quanto, float ponta) {
            aco = quanto;
            this.ponta = ponta;
            return this;
        }

        Rasgo pele(float forca, float gr, float fio) {
            this.forca = forca;
            u.set("uGr", gr).set("uFio", fio);
            return this;
        }

        boolean morreu(float t) {
            return t > ate + vida;
        }

        void desenha(UltAto ato, float t) {
            if (t <= de + .004f || morreu(t)) {
                return;
            }
            float h = Math.min(t, ate), c = Math.max(de, h - comp), L = 0;
            Vector3f q = new Vector3f(), e = new Vector3f(), an = new Vector3f();
            for (int i = 0; i < NR; i++) {
                float tt = h + (c - h) * i / (NR - 1), w = f.em(tt, q, e);
                SaitamaPecas.poe(p, i * 4, q.x, q.y, q.z, w * (.35f + .65f * UltAto.su((h - tt) / .02f + .25f)));
                SaitamaPecas.poe(d, i * 4, e.x, e.y, e.z, UltAto.cl((t - tt) / vida, 0, 1));
                if (i > 0) {
                    L += an.distance(q);
                }
                an.set(q);
            }
            // where he stood still there is nothing to tear
            if (L < .3f) {
                return;
            }
            if (forma == null) {
                forma = malha();
            }
            ato.desenha("tj_rasgo", forma, 0, UltGl.ALFA, u.set("uK", aco, Math.max(L, .5f), ponta, forca));
        }

        // The same for every one of them, kept.
        private static Mesh malha() {
            int nu = 110, nv = 12, o = 0;
            float[] p = new float[(nu + 1) * (nv + 1) * 6];
            for (int l = 1; l >= -1; l -= 2) {
                for (int i = 0; i <= nu; i++) {
                    for (int j = 0; j <= nv; j++) {
                        p[o++] = (float) Math.pow(i / (double) nu, 1.15);
                        p[o++] = (float) Math.pow(j / (double) nv, 1.35);
                        p[o++] = l;
                    }
                }
            }
            return SaitamaPecas.grade(p, nu, nv, 1);
        }
    }

    // Where something has been, frame by frame: what the tears follow.
    static final class Rastro {
        private static final int N = 256;
        private final float[] t = new float[N], p = new float[N * 3];
        private int n;

        void grava(float agora, Vector3f onde) {
            if (n > 0 && agora <= t[(n - 1) % N]) {
                return;
            }
            int i = n++ % N;
            t[i] = agora;
            p[i * 3] = onde.x;
            p[i * 3 + 1] = onde.y;
            p[i * 3 + 2] = onde.z;
        }

        boolean vazio() {
            return n == 0;
        }

        void em(float quando, Vector3f out) {
            int k = n - 1, fim = Math.max(0, n - N);
            while (k > fim && t[k % N] > quando) {
                k--;
            }
            int i = k % N, j = Math.min(k + 1, n - 1) % N;
            float u = t[j] <= t[i] ? 0 : UltAto.cl((quando - t[i]) / (t[j] - t[i]), 0, 1);
            out.set(UltAto.mx(p[i * 3], p[j * 3], u), UltAto.mx(p[i * 3 + 1], p[j * 3 + 1], u), UltAto.mx(p[i * 3 + 2], p[j * 3 + 2], u));
        }
    }

    // ---------- where he was ----------

    // His own body, in the pose he left in, that the wind of his leaving takes apart.
    static final class Vulto {
        private final Vector3f onde, vai;
        private final float yaw, sem;
        private final int tick;
        final float t, dura;
        private final String pose;
        private Mesh m;
        private int pele;
        private boolean tentou;

        // vai: which way he went and how far it blows; yaw in degrees
        Vulto(Vector3f onde, float yaw, Vector3f vai, float t, float dura, String pose, int tick, float sem) {
            this.onde = onde;
            this.yaw = yaw;
            this.vai = vai;
            this.t = t;
            this.dura = dura;
            this.pose = pose;
            this.tick = tick;
            this.sem = sem;
        }

        // Before anything of this frame is drawn: taking it goes through the game's own renderer.
        void tira(UltAto ato) {
            if (!tentou && ato.entidade() instanceof LivingEntity e) {
                tentou = true;
                try {
                    tira(e);
                } catch (RuntimeException x) {
                    BattlegroundsMod.LOGGER.warn("No afterimage of {}", e, x);
                }
            }
        }

        private <T extends LivingEntity> void tira(T e) {
            @SuppressWarnings("unchecked")
            EntityRenderer<T> r = (EntityRenderer<T>) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
            ResourceLocation tex = r.getTextureLocation(e);
            Molde molde = new Molde(true), nada = new Molde(false);
            List<RenderType> corpo = List.of(RenderType.entityTranslucent(tex), RenderType.entityCutoutNoCull(tex), RenderType.entityCutout(tex), RenderType.entitySolid(tex));
            MultiBufferSource fonte = k -> corpo.contains(k) ? molde : nada;
            float b = e.yBodyRot, bo = e.yBodyRotO, h = e.yHeadRot, ho = e.yHeadRotO, x = e.getXRot(), xo = e.xRotO;
            boolean some = e.isInvisible();
            try {
                e.setInvisible(false);
                e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = yaw;
                e.setXRot(0);
                e.xRotO = 0;
                SkillAnimations.posando(e, pose, tick, () -> r.render(e, yaw, 1, new PoseStack(), fonte, 0xF000F0));
            } finally {
                e.setInvisible(some);
                e.yBodyRot = b;
                e.yBodyRotO = bo;
                e.yHeadRot = h;
                e.yHeadRotO = ho;
                e.setXRot(x);
                e.xRotO = xo;
            }
            int n = molde.l.size() / 4 * 4;
            if (n == 0) {
                return;
            }
            pele = Minecraft.getInstance().getTextureManager().getTexture(tex).getId();
            float[] p = new float[n * 3], q = new float[n * 3], uv = new float[n * 2];
            int[] ix = new int[n / 4 * 6];
            for (int i = 0; i < n; i++) {
                float[] v = molde.l.get(i);
                p[i * 3] = v[0] + onde.x;
                p[i * 3 + 1] = v[1] + onde.y;
                p[i * 3 + 2] = v[2] + onde.z;
                System.arraycopy(v, 3, q, i * 3, 3);
                System.arraycopy(v, 6, uv, i * 2, 2);
            }
            for (int i = 0; i < n / 4; i++) {
                int[] f = {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3};
                System.arraycopy(f, 0, ix, i * 6, 6);
            }
            m = new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, uv);
        }

        void desenha(UltAto ato, float agora) {
            float k = (agora - t) / dura;
            if (m == null || k <= 0 || k >= 1) {
                return;
            }
            UltGl.texture("uSkin", pele);
            ato.desenha("tj_vulto", m, 0, UltGl.VEU, new Vals().set("uV", vai.x, vai.y, vai.z, k).set("uVs", sem));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    private static final class Molde implements VertexConsumer {
        final List<float[]> l = new ArrayList<>();
        private final boolean guarda;

        // guarda: false = it takes everything and keeps nothing
        Molde(boolean guarda) {
            this.guarda = guarda;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (!guarda) {
                l.clear();
            }
            l.add(new float[] {x, y, z, 0, 1, 0, 0, 0});
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            float[] q = l.get(l.size() - 1);
            q[6] = u;
            q[7] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            float[] q = l.get(l.size() - 1);
            q[3] = x;
            q[4] = y;
            q[5] = z;
            return this;
        }
    }

    // ---------- the chain ----------

    // Oval links of cold steel with weight: it leaves the hand, lags behind the spear and curls. Runs at 180 steps a second.
    static final class Corrente {
        private static final int N = 110, ELOS = 230, MAX_PASSOS = 18;
        private static final float ESC = 2.1f, A = .085f * ESC, R = .062f * ESC, RT = .021f * ESC, PASSO = 2 * (A + R) - 2.4f * RT, DT = 1 / 180f, FOLGA = 1.34f, AR = .990f, G = 10;
        private final float[] p = new float[N * 3], v = new float[N * 3], lugar = new float[ELOS * 16];
        private final Vals u = new Vals();
        private float em = -1;
        private Mesh m;
        private int n;

        interface Ponta {
            void em(float t, Vector3f out);
        }

        void anda(float t, Ponta mao, Ponta ponta, float piso) {
            Vector3f a = new Vector3f(), b = new Vector3f();
            if (em < 0 || t - em > .5f) {
                mao.em(t, a);
                ponta.em(t, b);
                for (int k = 0; k < N; k++) {
                    float w = k / (float) (N - 1);
                    p[k * 3] = v[k * 3] = UltAto.mx(a.x, b.x, w);
                    p[k * 3 + 1] = v[k * 3 + 1] = UltAto.mx(a.y, b.y, w);
                    p[k * 3 + 2] = v[k * 3 + 2] = UltAto.mx(a.z, b.z, w);
                }
                em = t;
            }
            for (int q = 0; q < MAX_PASSOS && em + DT <= t; q++) {
                em += DT;
                passo(em, mao, ponta, piso, a, b);
            }
            em = Math.max(em, t - DT);
            // the two ends are where they are drawn now
            mao.em(t, a);
            ponta.em(t, b);
            prende(a, b);
        }

        private void prende(Vector3f a, Vector3f b) {
            p[0] = a.x;
            p[1] = a.y;
            p[2] = a.z;
            p[N * 3 - 3] = b.x;
            p[N * 3 - 2] = b.y;
            p[N * 3 - 1] = b.z;
        }

        private void passo(float t, Ponta mao, Ponta ponta, float piso, Vector3f a, Vector3f b) {
            mao.em(t, a);
            ponta.em(t, b);
            float S = Math.max(a.distance(b) * FOLGA, .4f) / (N - 1), cai = G * DT * DT;
            for (int j = 3; j < N * 3 - 3; j++) {
                float d = (p[j] - v[j]) * AR;
                v[j] = p[j];
                p[j] += d - (j % 3 == 1 ? cai : 0);
            }
            for (int it = 0; it < 26; it++) {
                prende(a, b);
                for (int r = 0; r < N - 1; r++) {
                    int k = it % 2 == 1 ? N - 2 - r : r, i = k * 3, j = i + 3;
                    float x = p[j] - p[i], y = p[j + 1] - p[i + 1], z = p[j + 2] - p[i + 2], d2 = x * x + y * y + z * z;
                    if (d2 < S * S) {
                        continue;
                    }
                    float d = (float) Math.sqrt(d2), wa = k > 0 ? 1 : 0, wb = k < N - 2 ? 1 : 0, f = (d - S) / d / Math.max(wa + wb, 1);
                    p[i] += x * f * wa;
                    p[i + 1] += y * f * wa;
                    p[i + 2] += z * f * wa;
                    p[j] -= x * f * wb;
                    p[j + 1] -= y * f * wb;
                    p[j + 2] -= z * f * wb;
                }
            }
            for (int k = 1; k < N - 1; k++) {
                p[k * 3 + 1] = Math.max(p[k * 3 + 1], piso + .2f);
            }
        }

        private void elos() {
            float tot = 0;
            for (int k = 1; k < N; k++) {
                tot += (float) Math.sqrt(quad(k));
            }
            float passo = Math.max(PASSO, tot / (ELOS - 1)), s = 0, prox = PASSO * .5f;
            Vector3f a = new Vector3f(), b = new Vector3f(), q = new Vector3f(0, 1, 0), o = new Vector3f();
            n = 0;
            for (int k = 0; k < N - 1 && n < ELOS; k++) {
                float L = (float) Math.sqrt(quad(k + 1));
                if (L < 1.0e-5f) {
                    continue;
                }
                a.set(p[k * 3 + 3] - p[k * 3], p[k * 3 + 4] - p[k * 3 + 1], p[k * 3 + 5] - p[k * 3 + 2]).div(L);
                while (prox <= s + L && n < ELOS) {
                    o.set(p[k * 3], p[k * 3 + 1], p[k * 3 + 2]).fma(prox - s, a);
                    q.fma(-q.dot(a), a);
                    if (q.lengthSquared() < 1.0e-4f) {
                        q.set(1, 0, 0).fma(-a.x, a);
                    }
                    q.normalize();
                    a.cross(q, b);
                    boolean par = n % 2 == 0;
                    Vector3f y = par ? q : b, z = par ? b : q;
                    float g = par ? 1 : -1;
                    int i = n++ * 16;
                    SaitamaPecas.poe(lugar, i, a.x, a.y, a.z, 0);
                    SaitamaPecas.poe(lugar, i + 4, y.x, y.y, y.z, 0);
                    SaitamaPecas.poe(lugar, i + 8, z.x * g, z.y * g, z.z * g, 0);
                    SaitamaPecas.poe(lugar, i + 12, o.x, o.y, o.z, 1);
                    prox += passo;
                }
                s += L;
            }
        }

        private float quad(int k) {
            float x = p[k * 3] - p[k * 3 - 3], y = p[k * 3 + 1] - p[k * 3 - 2], z = p[k * 3 + 2] - p[k * 3 - 1];
            return x * x + y * y + z * z;
        }

        void desenha(UltAto ato) {
            elos();
            if (n == 0) {
                return;
            }
            if (m == null) {
                m = elo().each(8, 16, lugar);
            }
            m.change(8, n * 16);
            ato.solidas = true;
            ato.desenha("tj_elo", m, n, UltGl.SOLIDA, u);
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }

        private static Mesh elo() {
            int nu = 22, nv = 7, o = 0;
            float[] p = new float[nu * nv * 3], q = new float[nu * nv * 3];
            int[] ix = new int[nu * nv * 6];
            float pi = (float) Math.PI, per = 4 * A + 2 * pi * R;
            for (int i = 0; i < nu; i++) {
                float s = i / (float) nu * per, x, y, ox, oy;
                if (s < 2 * A) {
                    x = s - A;
                    y = R;
                    ox = 0;
                    oy = 1;
                } else if (s < 2 * A + pi * R) {
                    double h = pi / 2 - (s - 2 * A) / R;
                    ox = (float) Math.cos(h);
                    oy = (float) Math.sin(h);
                    x = A + ox * R;
                    y = oy * R;
                } else if (s < 4 * A + pi * R) {
                    x = A - (s - 2 * A - pi * R);
                    y = -R;
                    ox = 0;
                    oy = -1;
                } else {
                    double h = -pi / 2 - (s - 4 * A - pi * R) / R;
                    ox = (float) Math.cos(h);
                    oy = (float) Math.sin(h);
                    x = -A + ox * R;
                    y = oy * R;
                }
                for (int j = 0; j < nv; j++, o += 3) {
                    float c = (float) Math.cos(j / (double) nv * 2 * Math.PI), z = (float) Math.sin(j / (double) nv * 2 * Math.PI);
                    p[o] = x + ox * c * RT;
                    p[o + 1] = y + oy * c * RT;
                    p[o + 2] = z * RT;
                    q[o] = ox * c;
                    q[o + 1] = oy * c;
                    q[o + 2] = z;
                }
            }
            for (int i = 0, k = 0; i < nu; i++) {
                for (int j = 0; j < nv; j++) {
                    int a = (i + 1) % nu, b = (j + 1) % nv;
                    for (int e : new int[] {i * nv + j, a * nv + j, i * nv + b, i * nv + b, a * nv + j, a * nv + b}) {
                        ix[k++] = e;
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, q);
        }
    }

    // ---------- the shell of an expansion ----------

    private static final float RAIO = 22;
    // it breaks from where the spear points: ahead (+z) and a little up
    static final Reiatsu.Pronta VIDRO = new Reiatsu.Pronta(61, (r, leve) -> vidro(r));

    private static double ha(double x, double y, double z) {
        double s = Math.sin(x * 12.9898 + y * 78.233 + z * 37.719) * 43758.5453;
        return s - Math.floor(s);
    }

    private static double cinquenta(double x) {
        return Math.round(x * 50) / 50.0;
    }

    private static Vector3f mexe(Vector3f q) {
        double x = cinquenta(q.x), y = cinquenta(q.y), z = cinquenta(q.z), k = 2.5;
        return new Vector3f((float) (x + (ha(x, y, z) - .5) * k), (float) (y + (ha(y, z, x) - .5) * k), (float) (z + (ha(z, x, y) - .5) * k)).normalize(RAIO);
    }

    private static Mesh vidro(Sorte r) {
        float t = (float) ((1 + Math.sqrt(5)) / 2);
        float[] v = {-1, t, 0, 1, t, 0, -1, -t, 0, 1, -t, 0, 0, -1, t, 0, 1, t, 0, -1, -t, 0, 1, -t, t, 0, -1, t, 0, 1, -t, 0, -1, -t, 0, 1};
        int[] f = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        List<float[]> l = new ArrayList<>();
        Vector3f dir = new Vector3f(0, .35f, 1).normalize();
        int n = 7;
        for (int i = 0; i < f.length; i += 3) {
            Vector3f a = canto(v, f[i]), b = canto(v, f[i + 1]), c = canto(v, f[i + 2]);
            for (int x = 0; x < n; x++) {
                for (int y = 0; y < n - x; y++) {
                    caco(l, r, dir, ponto(a, b, c, x, y, n), ponto(a, b, c, x + 1, y, n), ponto(a, b, c, x, y + 1, n));
                    if (x + y < n - 1) {
                        caco(l, r, dir, ponto(a, b, c, x + 1, y, n), ponto(a, b, c, x + 1, y + 1, n), ponto(a, b, c, x, y + 1, n));
                    }
                }
            }
        }
        float[] p = new float[l.size() * 3], c = new float[l.size() * 3], s = new float[l.size() * 2];
        int[] ix = new int[l.size()];
        for (int i = 0; i < ix.length; i++) {
            float[] q = l.get(i);
            System.arraycopy(q, 0, p, i * 3, 3);
            System.arraycopy(q, 3, c, i * 3, 3);
            System.arraycopy(q, 6, s, i * 2, 2);
            ix[i] = i;
        }
        return new Mesh(ix).data(0, 3, p).data(4, 3, c).data(3, 2, s);
    }

    private static Vector3f canto(float[] v, int i) {
        return new Vector3f(v[i * 3], v[i * 3 + 1], v[i * 3 + 2]);
    }

    private static Vector3f ponto(Vector3f a, Vector3f b, Vector3f c, int x, int y, int n) {
        float u = x / (float) n, w = y / (float) n, k = 1 - u - w;
        return mexe(new Vector3f(a.x * k + b.x * u + c.x * w, a.y * k + b.y * u + c.y * w, a.z * k + b.z * u + c.z * w).normalize(RAIO));
    }

    private static void caco(List<float[]> l, Sorte r, Vector3f dir, Vector3f a, Vector3f b, Vector3f c) {
        Vector3f m = new Vector3f(a).add(b).add(c).div(3);
        if (m.y < -1.5f) {
            return;
        }
        float de = (float) (m.angle(dir) / Math.PI * .20) + .02f * r.f(), sd = r.f();
        if (r.f() < .45f) {
            // some of them are two
            Vector3f q = new Vector3f(a).lerp(b, .3f + .4f * r.f());
            peda(l, a, q, c, de, sd);
            peda(l, q, b, c, de + .02f, r.f());
        } else {
            peda(l, a, b, c, de, sd);
        }
    }

    private static void peda(List<float[]> l, Vector3f a, Vector3f b, Vector3f c, float de, float sd) {
        Vector3f m = new Vector3f(a).add(b).add(c).div(3);
        for (Vector3f q : new Vector3f[] {a, b, c}) {
            l.add(new float[] {q.x, q.y, q.z, m.x, m.y, m.z, de, sd});
        }
    }

    static Matrix4f vira(Vector3f pivo, Vector3f eixo, float ang, Vector3f vai) {
        return new Matrix4f().translation(pivo.x + vai.x, pivo.y + vai.y, pivo.z + vai.z).rotate(ang, eixo).translate(-pivo.x, -pivo.y, -pivo.z);
    }
}
