// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;

// What Mestre Kame's moves are made of (forja/kame-remake/site/golpes, approved 2026-12-30): nearly every effect is one shell
// bent and torn by its shader, drawn in the preview's own space.
final class KamePecas {
    private KamePecas() {
    }

    static float ha(double n) {
        return FreezaPecas.ha(n);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    // The preview's own space standing somewhere in the world: x to his left, y up, z ahead.
    static final class Espaco {
        private final Matrix4f m = new Matrix4f(), volta = new Matrix4f();

        Espaco poe(Vector3f o, float rx, float rz) {
            return poe(o, rx, rz, 1);
        }

        // s: how much bigger than the page's.
        Espaco poe(Vector3f o, float rx, float rz, float s) {
            // columns: the page's x, y and z
            m.set(rz * s, 0, -rx * s, 0, 0, s, 0, 0, rx * s, 0, rz * s, 0, o.x, o.y, o.z, 1);
            m.invert(volta);
            return this;
        }

        // Standing any other way (up a wall, bigger than the page).
        Espaco poe(Matrix4f q) {
            m.set(q).invert(volta);
            return this;
        }

        // The page's points a and b fall on these two; it leans with the way between them. What b's z has to be for that.
        float estica(Vector3f a, float by, Vector3f para, Vector3f alvo) {
            Vector3f d = new Vector3f(alvo).sub(para);
            float l = Math.max(.2f, d.length()), sobe = by - a.y, z = (float) Math.sqrt(Math.max(.04f, l * l - sobe * sobe)), chao = (float) Math.hypot(d.x, d.z);
            float yaw = (float) Math.atan2(d.x, d.z), arfa = (float) (Math.atan2(sobe, z) - Math.atan2(d.y, chao));
            m.translation(para).rotateY(yaw).rotateX(arfa).translate(-a.x, -a.y, -a.z);
            m.invert(volta);
            return a.z + z;
        }

        Vector3f fora(float x, float y, float z) {
            return m.transformPosition(new Vector3f(x, y, z));
        }

        Vector3f dentro(Vector3f p) {
            return volta.transformPosition(new Vector3f(p));
        }

        Vector3f gira(float x, float y, float z) {
            return m.transformDirection(new Vector3f(x, y, z));
        }

        Matrix4f matriz() {
            return m;
        }

        // These numbers are looked at from in there.
        Vals olha(UltAto a, Vals u) {
            float[] vista = a.v.all("viewMatrix"), cam = a.v.all("uCam");
            Matrix4f v = new Matrix4f().set(vista).mul(m);
            Vector3f c = volta.transformPosition(new Vector3f(cam[0], cam[1], cam[2]));
            return u.mat("viewMatrix", v).mat("uIV", new Matrix4f(v).invert()).set("uCam", c.x, c.y, c.z);
        }
    }

    // How fine its shells are: thinner ones on the low qualities.
    private static int fino(int n) {
        return FxConfig.effectQuality() < 2 ? n * 2 / 3 : n;
    }

    // u 0 to 1, the angle, and which layer (one mesh may hold several shells).
    static Mesh casca(int nu, int nv, int nc) {
        float[] p = new float[(nu + 1) * (nv + 1) * nc * 3];
        int[] ix = new int[nu * nv * nc * 6];
        int o = 0, q = 0;
        for (int c = 0; c < nc; c++) {
            int b = o / 3;
            for (int i = 0; i <= nu; i++) {
                for (int j = 0; j <= nv; j++) {
                    p[o++] = i / (float) nu;
                    p[o++] = (float) (j / (double) nv * Math.PI * 2);
                    p[o++] = c;
                    if (i < nu && j < nv) {
                        int a = b + i * (nv + 1) + j;
                        for (int k : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                            ix[q++] = k;
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    static final class Casca {
        private final String shader;
        private final int nu, nv, nc, modo;
        private Mesh m;
        final Vals u = new Vals();

        Casca(String shader, int nu, int nv, int nc) {
            this(shader, nu, nv, nc, UltGl.DUAS);
        }

        Casca(String shader, int nu, int nv, int nc, int modo) {
            this.shader = shader;
            this.modo = modo;
            this.nu = nu;
            this.nv = nv;
            this.nc = nc;
        }

        void desenha(UltAto a, Espaco e) {
            desenha(a, e, u);
        }

        // The same shape with other numbers.
        void desenha(UltAto a, Espaco e, Vals com) {
            if (m == null) {
                m = casca(fino(nu), fino(nv), nc);
            }
            if (e != null) {
                e.olha(a, com);
            }
            a.desenha(shader, m, 0, modo, com);
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the air a blow bursts ----------

    static final class Coroas {
        private record Uma(float t, float dura, Vals u) {
        }

        private final List<Uma> l = new ArrayList<>();
        private final Casca c = new Casca("km_coroa", 26, 72, 1);

        // d: the way it opens; r how far, fundo how deep, gira how it turns; terra: of the ground's dust
        void uma(Vector3f p, Vector3f d, float r, float fundo, float gira, float sem, boolean terra, float t, float dura) {
            Vector3f n = new Vector3f(d).normalize();
            l.add(new Uma(t, dura, new Vals().set("uP", p.x, p.y, p.z).set("uD", n.x, n.y, n.z).set("uF", r, fundo, gira, sem).set("uTe", terra ? 1 : 0)));
        }

        void desenha(UltAto a, float t) {
            l.removeIf(x -> t > x.t + x.dura);
            for (Uma x : l) {
                if (t > x.t) {
                    c.desenha(a, null, x.u.set("uK", (t - x.t) / x.dura));
                }
            }
        }

        void livra() {
            c.livra();
        }
    }

    // ---------- small loose pieces ----------

    // Thin lines: from a towards b, thickness g.
    static final class Riscos {
        final Lote l = new Lote("km_risco", UltGl.ALFA, 0, () -> Fogo.tubo(10, 4), 3, 4, 5, 4, 4, 4, 6, 1);

        Riscos(float forca, boolean luz) {
            l.u.set("uFo", forca).set("uLz", luz ? 1 : 0);
        }

        void um(float agora, Vector3f a, Vector3f b, float t, float dura, float g, float... c) {
            boolean cor = c.length > 2;
            l.mais(agora, t, dura, a.x, a.y, a.z, 0, b.x, b.y, b.z, t, cor ? c[0] : 1, cor ? c[1] : 1, cor ? c[2] : 1, dura, g);
        }
    }

    // Chips of light, or rags (pano) that tumble.
    static final class Farpas {
        final Lote l;
        private int k;

        Farpas(boolean pano, float cai) {
            l = new Lote("km_farpa", UltGl.SOLIDA, 0, pano ? KamePecas::trapo : KamePecas::lasca, 3, 4, 5, 4, 4, 4);
            l.u.set("uCai", cai).set("uPano", pano ? 1 : 0);
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float... c) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 1.91 + 4), v.x, v.y, v.z, t, c[0], c[1], c[2], dura);
        }
    }

    private static Mesh lasca() {
        return new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }

    private static Mesh trapo() {
        float[] p = new float[7 * 4 * 3];
        int[] ix = new int[6 * 3 * 6];
        for (int i = 0, o = 0, q = 0; i <= 6; i++) {
            for (int j = 0; j <= 3; j++) {
                p[o++] = i / 3f - 1;
                p[o++] = j / 1.5f - 1;
                p[o++] = 0;
                if (i < 6 && j < 3) {
                    int a = i * 4 + j;
                    for (int k : new int[] {a, a + 4, a + 1, a + 1, a + 4, a + 5}) {
                        ix[q++] = k;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // Little stones of the very ground they jump from.
    static final class Pedrinhas {
        final Lote l;
        private final UltAto ato;
        private int k;

        Pedrinhas(UltAto ato, float peso) {
            this.ato = ato;
            l = new Lote("sa_lasca", UltGl.SOLIDA, 0, KamePecas::cubo, 6, 4, 8, 4, 9, 4, 10, 2);
            l.u.set("uGr", peso);
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float piso) {
            uma(agora, p, v, t, dura, g, piso, cor(p));
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float piso, float[] c) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 2.11 + 8), v.x, v.y, v.z, t, c[0], c[1], c[2], dura, g, piso);
        }

        private static final float[][] TERRA = {{.47f, .33f, .22f}, {.40f, .28f, .19f}, {.55f, .40f, .27f}};

        private float[] cor(Vector3f p) {
            float[] terra = TERRA[(int) (ha(k * 3.3 + 1) * 2.99)];
            ClientLevel level = Minecraft.getInstance().level;
            BlockPos q = BlockPos.containing(ato.ancora.x + p.x, ato.ancora.y + p.y - .5, ato.ancora.z + p.z);
            if (level == null || !level.isLoaded(q)) {
                return terra;
            }
            // under the grass it is earth
            if (level.getBlockState(q).is(Blocks.GRASS_BLOCK) && ha(k * 5.7 + 2) < .7f) {
                return terra;
            }
            int c = level.getBlockState(q).getMapColor(level, q).col;
            float s = .85f + .25f * ha(k * 1.7);
            return c == 0 ? terra : new float[] {(c >> 16 & 255) / 255f * s, (c >> 8 & 255) / 255f * s, (c & 255) / 255f * s};
        }
    }

    private static Mesh cubo() {
        float[] p = new float[72], n = new float[72];
        int[] ix = new int[36], q = {0, 1, 2, 2, 1, 3};
        for (int f = 0; f < 6; f++) {
            int e = f >> 1;
            float s = (f & 1) * 2 - 1;
            for (int k = 0; k < 4; k++) {
                int o = (f * 4 + k) * 3;
                p[o + e] = s * .5f;
                p[o + (e + 1) % 3] = (k & 1) - .5f;
                p[o + (e + 2) % 3] = (k >> 1) - .5f;
                n[o + e] = s;
            }
            for (int k = 0; k < 6; k++) {
                ix[f * 6 + k] = f * 4 + q[k];
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    // The bubbles of a drunk: d the way it goes, w how much it sways, gira how fast.
    static final class Bolhas {
        final Lote l = new Lote("km_bolha", UltGl.ALFA, 0, () -> UltGl.ball(3, false), 3, 4, 5, 4, 4, 4);
        private int k;

        void uma(float agora, Vector3f p, Vector3f d, float t, float dura, float r, float w, float gira) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 2.7 + 5), d.x, d.y, d.z, t, r, w, gira, dura);
        }
    }

    // ---------- the blue sparks on a body ----------

    static final class Raios {
        private final Lote l = new Lote("km_raio", UltGl.ALFA, 0, KamePecas::fio, 3, 4, 5, 4);
        private final Vals miolo = new Vals().set("uCor", 1.1f, 1.2f, 1.3f, 1), halo = new Vals().set("uCor", .30f, .66f, 1.05f, .55f);
        private final float g;

        Raios(float g) {
            this.g = g;
        }

        void limpa() {
            l.zera();
        }

        void um(Vector3f a, Vector3f b, float forca, float s) {
            if (forca > 0) {
                l.mais(0, 0, 1.0e6f, a.x, a.y, a.z, s, b.x, b.y, b.z, forca);
            }
        }

        void desenha(UltAto a, float t) {
            l.desenha(a, t, halo.set("uG", g), UltGl.ALFA);
            l.desenha(a, t, miolo.set("uG", g * .42f), UltGl.ALFA);
        }

        void livra() {
            l.livra();
        }
    }

    private static Mesh fio() {
        float[] p = new float[8 * 4 * 3];
        int[] ix = new int[7 * 4 * 6];
        for (int i = 0, o = 0, q = 0; i <= 7; i++) {
            for (int j = 0; j < 4; j++) {
                p[o++] = i / 7f;
                p[o++] = (float) (j * Math.PI / 2);
                p[o++] = 0;
                if (i < 7) {
                    int a = i * 4 + j, b = i * 4 + (j + 1) % 4;
                    for (int k : new int[] {a, a + 4, b, b, a + 4, b + 4}) {
                        ix[q++] = k;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- the air a hand drags ----------

    // The strip between two points that move, over the last instants of each swing: {when it starts, ends, how much of it shows}.
    static final class Rastro {
        interface Onde {
            // the two points at that time, or null when nobody saw them
            Vector3f[] em(float t);
        }

        private record Amostra(float t, Vector3f a, Vector3f b) {
        }

        private static final int N = 22, M = 6;
        private final float[][] golpes;
        private final List<Amostra> l = new ArrayList<>();
        private Mesh m;
        private final Vals u = new Vals();

        Rastro(float[]... golpes) {
            this.golpes = golpes;
        }

        void ve(float t, Vector3f a, Vector3f b) {
            l.removeIf(x -> x.t < t - .6f);
            if (l.isEmpty() || t > l.get(l.size() - 1).t + 1.0e-4f) {
                l.add(new Amostra(t, a, b));
            }
        }

        private Vector3f[] visto(float t) {
            int i = 0;
            while (i < l.size() - 2 && l.get(i + 1).t < t) {
                i++;
            }
            Amostra p = l.get(i), q = l.get(Math.min(i + 1, l.size() - 1)), o = l.get(Math.max(0, i - 1)), s = l.get(Math.min(i + 2, l.size() - 1));
            float k = q.t <= p.t ? 0 : UltAto.cl((t - p.t) / (q.t - p.t), 0, 1);
            return new Vector3f[] {curva(o.a, p.a, q.a, s.a, k), curva(o.b, p.b, q.b, s.b, k)};
        }

        private static Vector3f curva(Vector3f o, Vector3f p, Vector3f q, Vector3f s, float k) {
            float k2 = k * k, k3 = k2 * k, a = -.5f * k3 + k2 - .5f * k, b = 1.5f * k3 - 2.5f * k2 + 1, c = -1.5f * k3 + 2 * k2 + .5f * k, d = .5f * k3 - .5f * k2;
            return new Vector3f(o).mul(a).add(p.x * b + q.x * c + s.x * d, p.y * b + q.y * c + s.y * d, p.z * b + q.z * c + s.z * d);
        }

        // onde: a motion known beforehand (null = what was seen)
        void desenha(UltAto ato, float t, Onde onde) {
            for (float[] r : golpes) {
                if (t <= r[0] || t >= r[1] + .22f) {
                    continue;
                }
                float fim = Math.min(t, r[1]), ini = Math.max(r[0], fim - r[2]);
                if (onde == null && (l.size() < 2 || l.get(l.size() - 1).t < ini || l.get(0).t > ini + .05f)) {
                    return;
                }
                if (m == null) {
                    m = grade();
                }
                float[] p = m.pontos();
                for (int i = 0, o = 0; i <= N; i++) {
                    float q = ini + (fim - ini) * i / N;
                    Vector3f[] x = onde == null ? visto(q) : onde.em(q);
                    for (int j = 0; j <= M; j++) {
                        float k = j / (float) M;
                        p[o++] = x[1].x + (x[0].x - x[1].x) * k;
                        p[o++] = x[1].y + (x[0].y - x[1].y) * k;
                        p[o++] = x[1].z + (x[0].z - x[1].z) * k;
                    }
                }
                m.change(0, p.length);
                ato.desenha("km_rastro", m, 0, UltGl.ALFA, u.set("uV", Math.max(0, (t - r[1]) / .22f)).set("uSem", r[0] * 3.7f + 1));
                return;
            }
        }

        private static Mesh grade() {
            float[] uv = new float[(N + 1) * (M + 1) * 2];
            int[] ix = new int[N * M * 6];
            for (int i = 0, o = 0, q = 0; i <= N; i++) {
                for (int j = 0; j <= M; j++) {
                    uv[o++] = i / (float) N;
                    uv[o++] = j / (float) M;
                    if (i < N && j < M) {
                        int a = i * (M + 1) + j;
                        for (int k : new int[] {a, a + M + 1, a + 1, a + 1, a + M + 1, a + M + 2}) {
                            ix[q++] = k;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, new float[(N + 1) * (M + 1) * 3]).data(2, 2, uv);
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the jar ----------

    static final class Pote {
        // the mod's own jar
        static final float ES = .75f;
        private static final float[][] CORPO = {{0, 0}, {.42f, 0}, {.55f, .06f}, {.6f, .3f}, {.6f, .62f}, {.54f, .8f}, {.4f, .9f}, {.36f, .98f}, {.39f, 1.02f}, {.33f, 1.02f}, {.30f, .92f}},
                TAMPA = {{0, -.05f}, {.33f, -.04f}, {.42f, 0}, {.43f, .05f}, {.34f, .10f}, {.12f, .14f}, {.08f, .17f}, {.10f, .22f}, {.06f, .26f}, {0, .27f}};
        private static final ResourceLocation PINTURA = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/mafuba_pote.png"),
                SELO = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/mafuba_selo.png");
        private Mesh corpo, tampa, papel;
        private final Vals uc = new Vals().set("uTem", 1), ut = new Vals().set("uTem", 0).set("uQual", .86f, .81f, .69f), up = new Vals().set("uTem", 1);
        private final float luz;

        Pote(UltAto a, Vector3f onde) {
            ClientLevel level = Minecraft.getInstance().level;
            BlockPos b = BlockPos.containing(a.ancora.x + onde.x, a.ancora.y + onde.y + .6, a.ancora.z + onde.z);
            float ceu = level == null ? 15 : Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), bloco = level == null ? 0 : level.getBrightness(LightLayer.BLOCK, b);
            luz = .3f + .7f * Math.max(ceu, bloco) / 15;
        }

        private static float imagem(ResourceLocation qual) {
            AbstractTexture t = Minecraft.getInstance().getTextureManager().getTexture(qual);
            t.setFilter(true, false);
            return t.getId();
        }

        // jar: where the jar stands and how it leans; tampaM, papelM: the lid's and the paper's places in it (null = not there)
        void desenha(UltAto a, Matrix4f jar, Matrix4f tampaM, Matrix4f papelM, float some) {
            if (some >= 1) {
                return;
            }
            if (corpo == null) {
                corpo = torno(CORPO);
                tampa = torno(TAMPA);
                papel = folha();
            }
            a.desenha("km_pote", corpo, 0, UltGl.SOLIDA, uc.mat("modelMatrix", jar).set("uIm", imagem(PINTURA)).set("uSo", some).set("uLm", luz));
            if (tampaM != null) {
                a.desenha("km_pote", tampa, 0, UltGl.SOLIDA, ut.mat("modelMatrix", new Matrix4f(jar).mul(tampaM)).set("uSo", some).set("uLm", luz));
            }
            if (papelM != null) {
                a.desenha("km_pote", papel, 0, UltGl.SOLIDA, up.mat("modelMatrix", new Matrix4f(jar).mul(papelM)).set("uIm", imagem(SELO)).set("uSo", some).set("uLm", luz));
            }
        }

        // Turned like clay: the profile goes round, the painting wraps it once.
        private static Mesh torno(float[][] perfil) {
            int n = perfil.length, s = 28;
            float[] p = new float[(s + 1) * n * 3], q = new float[(s + 1) * n * 3], uv = new float[(s + 1) * n * 2], nr = new float[n], ny = new float[n];
            for (int j = 0; j < n; j++) {
                float[] a = perfil[Math.max(0, j - 1)], b = perfil[j], c = perfil[Math.min(n - 1, j + 1)];
                float x1 = b[1] - a[1], y1 = a[0] - b[0], x2 = c[1] - b[1], y2 = b[0] - c[0], l1 = Math.max(1.0e-5f, (float) Math.hypot(x1, y1)), l2 = Math.max(1.0e-5f, (float) Math.hypot(x2, y2));
                nr[j] = x1 / l1 + x2 / l2;
                ny[j] = y1 / l1 + y2 / l2;
            }
            int[] ix = new int[s * (n - 1) * 6];
            for (int i = 0, o = 0, w = 0, k = 0; i <= s; i++) {
                float sn = (float) Math.sin(i / (double) s * Math.PI * 2), cs = (float) Math.cos(i / (double) s * Math.PI * 2);
                for (int j = 0; j < n; j++, o += 3) {
                    p[o] = perfil[j][0] * ES * sn;
                    p[o + 1] = perfil[j][1] * ES;
                    p[o + 2] = perfil[j][0] * ES * cs;
                    q[o] = nr[j] * sn;
                    q[o + 1] = ny[j];
                    q[o + 2] = nr[j] * cs;
                    uv[w++] = i / (float) s;
                    uv[w++] = 1 - UltAto.cl(perfil[j][1], 0, 1);
                    if (i < s && j < n - 1) {
                        int a = j + i * n, b = a + n;
                        for (int f : new int[] {a, b, a + 1, b + 1, a + 1, b}) {
                            ix[k++] = f;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, uv);
        }

        // The paper, bent round the jar: its middle faces the page's +z.
        private static Mesh folha() {
            float r = .63f * ES, h = .56f * ES;
            float[] p = new float[7 * 2 * 3], q = new float[7 * 2 * 3], uv = new float[7 * 2 * 2];
            int[] ix = new int[6 * 6];
            for (int i = 0, o = 0, w = 0, k = 0; i <= 6; i++) {
                float a = -.20f + .40f * i / 6, s = (float) Math.sin(a), c = (float) Math.cos(a);
                for (int j = 0; j < 2; j++, o += 3) {
                    p[o] = q[o] = s;
                    p[o + 2] = q[o + 2] = c;
                    p[o] *= r;
                    p[o + 2] *= r;
                    p[o + 1] = (j - .5f) * h;
                    uv[w++] = i / 6f;
                    uv[w++] = 1 - j;
                    if (i < 6 && j == 0) {
                        int b = i * 2;
                        for (int f : new int[] {b, b + 2, b + 1, b + 3, b + 1, b + 2}) {
                            ix[k++] = f;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, uv);
        }

        void livra() {
            if (corpo != null) {
                corpo.free();
                tampa.free();
                papel.free();
                corpo = null;
            }
        }
    }

    static Vector3f esfera(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v3(Math.cos(a) * q, y, Math.sin(a) * q);
    }
}
