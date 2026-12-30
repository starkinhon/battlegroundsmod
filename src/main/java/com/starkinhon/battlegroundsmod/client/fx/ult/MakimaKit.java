// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.MakimaFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

// The pieces of Makima's remake (forja/makima-remake/site/golpes/controle.js), one skin for her whole kit: forged iron chains and
// collars, the ring eye, the ink wells, pixel blood, torn air, red mist, the ring of gut over her head. MakimaPele says where and when.
//
// Everything that moves goes in one batch per piece, sent again each frame near the camera (anc); what stays put (a splash of blood, a
// pool) is made once, kept near where it was born.
final class MakimaKit {
    static Vec3 anc = Vec3.ZERO, cam = Vec3.ZERO;
    static double t;
    static boolean media;
    static float parcial;
    private static Vals c, v;
    // the light she makes (a crushed body, the hot iron, the Azul)
    static Vec3 bola = Vec3.ZERO;
    static float[] corL = {1, .10f, .07f};
    static float luz, alc = 6;

    private MakimaKit() {
    }

    static double su(double x) {
        return Tinta.su(x);
    }

    static double eo(double x, double p) {
        return Tinta.eo(x, p);
    }

    static double eo(double x) {
        return Tinta.eo(x, 3);
    }

    static double mx(double a, double b, double k) {
        return Tinta.mx(a, b, k);
    }

    static double cl(double x) {
        return Tinta.cl(x);
    }

    static double ha(double n) {
        return Tinta.ha(n);
    }

    static Vector3f rel(Vec3 p) {
        return new Vector3f((float) (p.x - anc.x), (float) (p.y - anc.y), (float) (p.z - anc.z));
    }

    static Vec3 abs(Vector3f p) {
        return new Vec3(p.x + anc.x, p.y + anc.y, p.z + anc.z);
    }

    // ---------- the light of the place ----------


    // The page's day and night (uNoite, uAmb), from the light the game has there.
    // her sight through the rats darkens what is drawn after it too
    static float breu;

    private static float noite;

    static void clareia(Vals v, Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        int l = LevelRenderer.getLightColor(level, BlockPos.containing(p.x, p.y + .8, p.z));
        float ceu = (l >> 20 & 15) / 15f, bloco = (l >> 4 & 15) / 15f, dia = UltCena.dia(level);
        ceu = ceu * ceu * .6f + ceu * .4f;
        bloco = bloco * bloco * .7f + bloco * .3f;
        float r = Math.max(ceu * Mth.lerp(dia, .25f, 1), bloco), g = Math.max(ceu * Mth.lerp(dia, .31f, 1), bloco * .86f), b = Math.max(ceu * Mth.lerp(dia, .50f, 1), bloco * .68f);
        float some = 1 - .60f * breu * Math.max(ceu * dia, bloco);
        r *= some;
        g *= some;
        b *= some;
        v.set("uAmb", Math.max(r, .10f), Math.max(g, .10f), Math.max(b, .13f)).set("uNoite", noite = 1 - Math.max(ceu * dia, bloco));
    }

    private static Vals acende(Vals v, Vec3 onde) {
        return v.set("uBola", (float) (bola.x - onde.x), (float) (bola.y - onde.y), (float) (bola.z - onde.z)).set("uCorL", corL).set("uLuz", luz).set("uAlc", alc);
    }

    // ---------- one batch ----------

    private static final class Lote {
        final Mesh m;
        final int[] onde, tam;
        final float[][] a;
        final int max;
        int n;

        Lote(Mesh m, int max, int... ondeTam) {
            this.m = m;
            this.max = max;
            onde = new int[ondeTam.length / 2];
            tam = new int[onde.length];
            a = new float[onde.length][];
            for (int i = 0; i < onde.length; i++) {
                onde[i] = ondeTam[i * 2];
                tam[i] = ondeTam[i * 2 + 1];
                a[i] = new float[max * tam[i]];
                m.each(onde[i], tam[i], a[i]);
            }
        }

        boolean cheio() {
            return n >= max;
        }

        void poe(int qual, double... x) {
            float[] d = a[qual];
            int o = n * tam[qual];
            for (int i = 0; i < x.length; i++) {
                d[o + i] = (float) x[i];
            }
        }

        void desenha(String shader, int modo) {
            if (n > 0) {
                for (int i = 0; i < onde.length; i++) {
                    m.change(onde[i], n * tam[i]);
                }
                UltGl.mesh(shader, m, n, modo, c, v);
                n = 0;
            }
        }
    }

    private static Mesh folha(int nu, int nv) {
        return Tinta.grade(nu, nv, (a, b) -> new float[] {(float) a, (float) b, 0});
    }

    private static Mesh caixas(float[][] l, java.util.function.BiConsumer<Integer, float[]> parte) {
        float[] p = new float[l.length * 72], n = new float[l.length * 72];
        int[] ix = new int[l.length * 36];
        for (int k = 0; k < l.length; k++) {
            float[] b = l[k];
            for (int f = 0; f < 6; f++) {
                Direction d = Direction.values()[f];
                int e = d.getAxis().ordinal(), u = (e + 1) % 3, w = (e + 2) % 3, s = d.getAxisDirection().getStep(), o = k * 24 + f * 4;
                for (int q = 0; q < 4; q++) {
                    float[] x = new float[3];
                    x[e] = s * .5f;
                    x[u] = q == 1 || q == 2 ? .5f : -.5f;
                    x[w] = q > 1 ? .5f : -.5f;
                    for (int i = 0; i < 3; i++) {
                        p[(o + q) * 3 + i] = b[i] + x[i] * b[3 + i];
                    }
                    n[(o + q) * 3 + e] = s;
                    if (parte != null) {
                        parte.accept(o + q, b);
                    }
                }
                int i = (k * 6 + f) * 6;
                ix[i] = o;
                ix[i + 1] = o + 1;
                ix[i + 2] = ix[i + 3] = o + 2;
                ix[i + 4] = o + 3;
                ix[i + 5] = o;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    private static final float[][] CUBO = {{0, 0, 0, 1, 1, 1}};

    // ---------- the bodies: where each bone is this frame ----------

    static final int CABECA = 0, TRONCO = 1, BRACO_E = 2, BRACO_D = 3, PERNA_E = 4, PERNA_D = 5;

    // The page's bones: pixels of the figure, x to its left, y up, z the way it faces.
    static final class Corpo {
        final int id;
        private final Matrix4f[] m = new Matrix4f[6], f = new Matrix4f[6];
        private Vec3 daCam = Vec3.ZERO, pes = Vec3.ZERO;
        private long visto, quer;
        private double feito = -1;
        private boolean tem;
        float alto = 1.8f, larg = .6f;

        private Corpo(int id) {
            this.id = id;
            for (int i = 0; i < 6; i++) {
                m[i] = new Matrix4f();
                f[i] = new Matrix4f();
            }
        }

        Matrix4f osso(int b) {
            return f[b];
        }

        Vector3f em(int b, double x, double y, double z) {
            return f[b].transformPosition(new Vector3f((float) x, (float) y, (float) z));
        }

        Vector3f nuca() {
            return em(CABECA, 0, .1, -5.2);
        }

        Vector3f garganta() {
            return em(CABECA, 0, .1, 5.2);
        }

        Vector3f costas() {
            return em(TRONCO, 0, -5.5, -2.2);
        }

        // lado 1 the left, -1 the right
        Vector3f pulso(int lado) {
            return em(lado > 0 ? BRACO_E : BRACO_D, lado, -7.6, 0);
        }

        // Its feet, as drawn.
        Vec3 pes() {
            return pes;
        }
    }

    private static final Map<Integer, Corpo> CORPOS = new HashMap<>();

    static Entity ente(int id) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null || id < 0 ? null : level.getEntity(id);
    }

    static boolean euDeDentro(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        return e != null && e == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
    }

    // The body of this one, or null when nobody ever saw it.
    static Corpo corpo(int id) {
        Corpo k = CORPOS.get(id);
        Entity e = ente(id);
        if (k == null) {
            if (e == null) {
                return null;
            }
            CORPOS.put(id, k = new Corpo(id));
        }
        k.quer = System.nanoTime();
        if (k.feito == t) {
            return k;
        }
        k.feito = t;
        if (e != null) {
            k.pes = e.getPosition(parcial);
            k.alto = e.getBbHeight();
            k.larg = e.getBbWidth();
        }
        boolean fresco = k.quer - k.visto < 120_000_000L && !euDeDentro(e);
        if (fresco || e == null && k.tem) {
            Vector3f o = rel(k.daCam);
            for (int i = 0; i < 6; i++) {
                k.f[i].translation(o).mul(k.m[i]).scale(1 / 16f, -1 / 16f, -1 / 16f);
            }
            return k;
        }
        esqueleto(k, e);
        return k;
    }

    // Nobody drew it (first person, off the screen, not a person): where the bones would be, standing.
    private static void esqueleto(Corpo k, Entity e) {
        if (e == null) {
            return;
        }
        float corpo = e instanceof LivingEntity l ? Mth.rotLerp(parcial, l.yBodyRotO, l.yBodyRot) : e.getViewYRot(parcial), px = e.getBbHeight() / 1.8f * .9375f / 16;
        Matrix4f b = new Matrix4f().translation(rel(k.pes.add(0, MakimaFx.sinkOffset(e, parcial), 0))).rotateY(-corpo * Mth.DEG_TO_RAD).scale(px);
        k.f[CABECA].set(b).translate(0, 24, 0).rotateY(-Mth.wrapDegrees(e.getViewYRot(parcial) - corpo) * Mth.DEG_TO_RAD).rotateX(e.getViewXRot(parcial) * Mth.DEG_TO_RAD);
        k.f[TRONCO].set(b).translate(0, 24, 0);
        for (int l = 0; l < 2; l++) {
            k.f[BRACO_E + l].set(b).translate(l == 0 ? 5 : -5, 22, 0);
            k.f[PERNA_E + l].set(b).translate(l == 0 ? 1.9f : -1.9f, 12, 0);
        }
    }

    private static void captura(LivingEntity e, PoseStack pose, HumanoidModel<?> modelo) {
        Corpo k = CORPOS.get(e.getId());
        if (k == null || System.nanoTime() - k.quer > 1_000_000_000L) {
            return;
        }
        Vec3 olho = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        ModelPart[] partes = {modelo.head, modelo.body, modelo.leftArm, modelo.rightArm, modelo.leftLeg, modelo.rightLeg};
        Matrix4f[] novo = new Matrix4f[6];
        for (int i = 0; i < 6; i++) {
            pose.pushPose();
            if (modelo.young) {
                // the young are drawn small with a big head (AgeableListModel.renderToBuffer)
                float menor = i == 0 ? .75f : .5f;
                pose.scale(menor, menor, menor);
                pose.translate(0, i == 0 ? 1 : 1.5, 0);
            }
            partes[i].translateAndRotate(pose);
            novo[i] = new Matrix4f(pose.last().pose());
            pose.popPose();
        }
        // the same body is drawn in the inventory too: only the one really in the world counts
        Vector3f o = novo[0].getTranslation(new Vector3f());
        if (olho.add(o.x, o.y, o.z).distanceTo(e.getEyePosition(UltCena.parcial())) > e.getBbHeight() + 1.4) {
            return;
        }
        for (int i = 0; i < 6; i++) {
            k.m[i].set(novo[i]);
        }
        k.daCam = olho;
        k.visto = System.nanoTime();
        k.tem = true;
    }

    // On every renderer: the pose a wanted body is really drawn with.
    static final class Ossos<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
        Ossos(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float a, float b, float c, float d, float f, float g) {
            if (!CORPOS.isEmpty() && getParentModel() instanceof HumanoidModel<?> h) {
                captura(e, pose, h);
            }
        }
    }

    static <T extends LivingEntity, M extends EntityModel<T>> void ossos(LivingEntityRenderer<T, M> r) {
        r.addLayer(new Ossos<>(r));
    }

    // ---------- the ground ----------

    private static final Map<Long, Float> CHAO = new HashMap<>();
    private static double chaoDe = -99;

    // The top of whatever stands there, going down from a little above y. -999 when there is none near.
    static float chao(double x, double z, double y) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return -999;
        }
        if (Math.abs(t - chaoDe) > .5) {
            CHAO.clear();
            chaoDe = t;
        }
        int bx = Mth.floor(x), bz = Mth.floor(z), by = Mth.floor(y + 1.2);
        return CHAO.computeIfAbsent(BlockPos.asLong(bx, by, bz), k -> {
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int i = 0; i < 12; i++) {
                m.set(bx, by - i, bz);
                BlockState s = level.getBlockState(m);
                if (s.isAir()) {
                    continue;
                }
                VoxelShape f = s.getCollisionShape(level, m);
                if (!f.isEmpty()) {
                    return (float) (by - i + f.max(Direction.Axis.Y));
                }
            }
            return -999f;
        });
    }

    // ---------- iron ----------

    private static final int ELO = 6;
    private static final Map<Long, float[]> FORJADAS = new HashMap<>();

    // Each chain is its own list of links, forged one by one (Correntes.elos): half length, bend, thickness, where, seed, roll.
    static float[] elos(int sem, int comp, double esc) {
        return FORJADAS.computeIfAbsent((long) sem << 24 | (long) comp << 12 | Math.round(esc * 100), k -> {
            List<float[]> l = new ArrayList<>();
            double s = 0;
            float[] ant = null;
            for (int i = 0; s < comp + .3; i++) {
                double h = sem * 17.3 + i * 5.7;
                float[] e = {(float) ((.062 + .034 * ha(h + 1.31)) * esc), (float) ((.060 + .015 * ha(h + 2.62)) * esc), (float) ((.0235 + .0075 * ha(h + 3.93)) * esc), 0, (float) ha(h + 5.24),
                        (float) (i % 2 * Math.PI / 2 + (ha(h + 6.55) - .5) * .4)};
                if (ant != null) {
                    s += ant[0] + ant[1] + e[0] + e[1] - ant[2] - e[2] - .004;
                }
                e[3] = (float) s;
                l.add(e);
                ant = e;
            }
            float[] o = new float[l.size() * ELO];
            for (int i = 0; i < l.size(); i++) {
                System.arraycopy(l.get(i), 0, o, i * ELO, ELO);
            }
            return o;
        });
    }

    // How a chain is laid on its path.
    static final class Jeito {
        double de, calor, onda = Double.NaN, larg = .55;
        // the links stay put at the start instead of walking with the tip
        boolean presa;

        Jeito calor(double q) {
            calor = q;
            return this;
        }

        Jeito onda(double s, double larg) {
            onda = s;
            this.larg = larg;
            return this;
        }

        Jeito presa() {
            presa = true;
            return this;
        }
    }

    private static final int ELOS = 1100;
    private static final Lote[] FERRO = new Lote[3];

    static double comp(List<Vector3f> p) {
        double l = 0;
        for (int i = 1; i < p.size(); i++) {
            l += p.get(i).distance(p.get(i - 1));
        }
        return l;
    }

    // pts: the path; vis: how much of it already has chain (Correntes.poe).
    static void corrente(float[] el, List<Vector3f> pts, double vis, Jeito o) {
        int n = pts.size();
        if (n < 2 || vis <= .02) {
            return;
        }
        if (FERRO[0] == null) {
            int[][] g = {{20, 8}, {13, 5}, {9, 4}};
            for (int i = 0; i < 3; i++) {
                FERRO[i] = new Lote(folha(g[i][0], g[i][1]), ELOS, 6, 4, 9, 4, 8, 4, 7, 4);
            }
        }
        double[] cum = new double[n];
        Vector3f[] tg = new Vector3f[n], nm = new Vector3f[n];
        for (int k = 0; k < n; k++) {
            if (k > 0) {
                cum[k] = cum[k - 1] + pts.get(k).distance(pts.get(k - 1));
            }
            Vector3f d = new Vector3f(pts.get(Math.min(k + 1, n - 1))).sub(pts.get(Math.max(k - 1, 0)));
            tg[k] = d.lengthSquared() < 1e-9f ? new Vector3f(k == 0 ? new Vector3f(0, 1, 0) : tg[k - 1]) : d.normalize();
        }
        vis = Math.min(vis, cum[n - 1]);
        Vector3f nn = Math.abs(tg[0].y) < .95 ? new Vector3f(tg[0]).cross(0, 1, 0).normalize() : new Vector3f(1, 0, 0);
        for (int k = 0; k < n; k++) {
            nn.fma(-nn.dot(tg[k]), tg[k]);
            if (nn.lengthSquared() < 1e-8f) {
                nn.set(tg[k].y, tg[k].z, tg[k].x).cross(tg[k]);
            }
            nn.normalize();
            nm[k] = new Vector3f(nn);
        }
        Vector3f p = new Vector3f(), d = new Vector3f(), q = new Vector3f(), olho = rel(cam);
        int sg = 0, N = el.length / ELO;
        for (int j = 0; j < N; j++) {
            int e = (o.presa ? j : N - 1 - j) * ELO;
            double s = o.presa ? el[e + 3] : vis - el[e + 3];
            if (s < o.de) {
                continue;
            }
            if (s > vis) {
                if (o.presa) {
                    break;
                }
                continue;
            }
            while (sg < n - 2 && cum[sg + 1] < s) {
                sg++;
            }
            float f = (float) cl((s - cum[sg]) / Math.max(1e-6, cum[sg + 1] - cum[sg]));
            pts.get(sg).lerp(pts.get(sg + 1), f, p);
            float longe = p.distance(olho);
            Lote l = FERRO[longe < 6.5f ? 0 : longe < 18 ? 1 : 2];
            if (l.cheio()) {
                continue;
            }
            tg[sg].lerp(tg[sg + 1], f, d).normalize();
            nm[sg].lerp(nm[sg + 1], f, q);
            q.fma(-q.dot(d), d).normalize();
            double w = Double.isNaN(o.onda) ? 0 : Math.exp(-Math.pow((s - o.onda) / o.larg, 2)),
                    z = Math.min(1, Math.min((s - o.de) / .12 + .02, o.presa ? (vis - s) / .10 + .02 : 9)) * (1 + .38 * w);
            l.poe(0, p.x, p.y, p.z, z);
            l.poe(1, d.x, d.y, d.z, el[e + 5]);
            l.poe(2, q.x, q.y, q.z, o.calor + 1.25 * w);
            l.poe(3, el[e], el[e + 1], el[e + 2], el[e + 4]);
            l.n++;
        }
    }

    // A path between two points (cabo): the belly of the weight and the whip's swing.
    static final class Cabo {
        int n = 26;
        double cai, bate, voltas = 9, fase;
        Vector3f arco;

        Cabo n(int n) {
            this.n = n;
            return this;
        }

        Cabo cai(double c) {
            cai = c;
            return this;
        }

        Cabo bate(double b, double voltas, double fase) {
            bate = b;
            this.voltas = voltas;
            this.fase = fase;
            return this;
        }

        Cabo arco(double x, double y, double z) {
            arco = new Vector3f((float) x, (float) y, (float) z);
            return this;
        }

        List<Vector3f> de(Vector3f a, Vector3f b) {
            Vector3f d = new Vector3f(b).sub(a);
            if (d.lengthSquared() < 1e-8f) {
                d.set(0, -1, 0);
            }
            d.normalize();
            Vector3f x = new Vector3f(d).cross(0, 1, 0);
            if (x.lengthSquared() < .01f) {
                x.set(1, 0, 0);
            }
            x.normalize();
            Vector3f y = new Vector3f(x).cross(d);
            List<Vector3f> r = new ArrayList<>(n + 1);
            for (int i = 0; i <= n; i++) {
                double u = i / (double) n, w = Math.sin(Math.PI * u);
                Vector3f p = new Vector3f(a).lerp(b, (float) u);
                p.y -= (float) (cai * 4 * u * (1 - u));
                if (arco != null) {
                    p.fma((float) w, arco);
                }
                if (bate > 1e-4) {
                    double q = bate * w;
                    p.fma((float) (q * Math.sin(u * voltas - fase)), x).fma((float) (q * .8 * Math.sin(u * voltas * .8 - fase * 1.3 + 1.7)), y);
                }
                r.add(p);
            }
            return r;
        }
    }

    // Turns round a body, square like the figure (enrola), in the bone's pixels.
    static void enrola(List<Vector3f> out, Matrix4f m, double rx, double rz, double a0, double voltas, double y0, double y1) {
        int n = (int) Math.ceil(Math.abs(voltas) * 22);
        for (int i = 0; i <= n; i++) {
            double u = i / (double) n, a = a0 + voltas * 2 * Math.PI * u, co = Math.cos(a), si = Math.sin(a), k = 1 / Math.pow(Math.pow(Math.abs(co), 4) + Math.pow(Math.abs(si), 4), .25);
            out.add(m.transformPosition(new Vector3f((float) (co * k * rx), (float) mx(y0, y1, u), (float) (si * k * rz))));
        }
    }

    // ---------- collars and cuffs ----------

    private static Lote argolas;

    private static void argola(Corpo b, int osso, double x, double y, double rx, double rz, double h, double abre, double calor) {
        if (argolas == null) {
            int nu = 14;
            float[] p = new float[2 * (nu + 1) * 4 * 3];
            int[] ix = new int[2 * nu * 4 * 6];
            int o = 0, q = 0;
            for (int l = 0; l < 2; l++) {
                for (int i = 0; i <= nu; i++) {
                    for (int k = 0; k < 4; k++) {
                        p[o++] = i / (float) nu;
                        p[o++] = k;
                        p[o++] = l == 0 ? 1 : -1;
                    }
                }
                int base = l * (nu + 1) * 4;
                for (int i = 0; i < nu; i++) {
                    for (int k = 0; k < 4; k++) {
                        int a = base + i * 4 + k, d = base + i * 4 + (k + 1) % 4;
                        for (int z : new int[] {a, a + 4, d, d, a + 4, d + 4}) {
                            ix[q++] = z;
                        }
                    }
                }
            }
            argolas = new Lote(new Mesh(ix).data(0, 3, p), 96, 8, 16, 6, 4, 7, 2);
        }
        if (b == null || argolas.cheio()) {
            return;
        }
        new Matrix4f(b.osso(osso)).translate((float) x, (float) y, 0).get(argolas.a[0], argolas.n * 16);
        argolas.poe(1, rx, rz, h, abre);
        argolas.poe(2, calor, ha(argolas.n + 2.2));
        argolas.n++;
    }

    static void pescoco(Corpo b, double abre, double calor) {
        argola(b, CABECA, 0, .1, 4.7, 4.7, 1.7, abre, calor);
    }

    static void punho(Corpo b, int lado, double abre, double calor) {
        argola(b, lado > 0 ? BRACO_E : BRACO_D, lado, -7.6, 2.55, 2.6, 1.8, abre, calor);
    }

    // ---------- the ring eye ----------

    private static Lote olhos, olhosPelaParede, caras;

    static void olho(Vec3 p, double tam, double abre, double aperta, double sem, double op, boolean atraves) {
        if (olhos == null) {
            olhos = new Lote(folha(1, 1), 48, 6, 4, 9, 4);
            olhosPelaParede = new Lote(folha(1, 1), 24, 6, 4, 9, 4);
        }
        Lote l = atraves ? olhosPelaParede : olhos;
        if (abre < .01 || op < .01 || l.cheio()) {
            return;
        }
        Vector3f o = rel(p);
        l.poe(0, o.x, o.y, o.z, tam);
        l.poe(1, abre, aperta, sem, op);
        l.n++;
    }

    // Her rings in the eyes of whoever she holds: small squares over the skin's own eyes.
    static void cara(Corpo b, double abre) {
        if (caras == null) {
            caras = new Lote(folha(1, 1), 96, 8, 16, 6, 2);
        }
        if (b == null || abre < .01 || caras.n + 1 >= caras.max) {
            return;
        }
        for (int l = 0; l < 2; l++) {
            new Matrix4f(b.osso(CABECA)).translate(0, 3.2f, 4.66f).get(caras.a[0], caras.n * 16);
            caras.poe(1, abre, l == 0 ? -2 : 2);
            caras.n++;
        }
    }

    // ---------- pixel blood ----------

    private static final float[][] TINTAS = {{.62f, .025f, .035f}, {.44f, .012f, .024f}, {.78f, .055f, .055f}, {.52f, .018f, .028f}, {.33f, .008f, .018f}};
    static final float[] PRETO = {.03f, .015f, .022f};
    static final double G = 19;

    static final class Gota {
        Vec3 p, v;
        double t, g;
        float[] cor;
    }

    // n drops out of p towards dir (abre 0 straight, 1 everywhere): Makima.jorra.
    static final class Jorro {
        Vec3 p, dir = Vec3.ZERO;
        double abre = .4, v0, v1, t, dt = .04, tam = .11, solta = .3, sobe;

        Jorro(Vec3 p, Vec3 dir, double abre, double v0, double v1) {
            this.p = p;
            this.dir = dir;
            this.abre = abre;
            this.v0 = v0;
            this.v1 = v1;
        }

        Jorro quando(double t, double dt) {
            this.t = t;
            this.dt = dt;
            return this;
        }

        Jorro tam(double tam, double solta) {
            this.tam = tam;
            this.solta = solta;
            return this;
        }

        Jorro sobe(double s) {
            sobe = s;
            return this;
        }

        List<Gota> gotas(Sorte r, int n) {
            n = media ? (n + 1) / 2 : n;
            List<Gota> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
                Vec3 d = new Vec3(Math.cos(a) * q, y, Math.sin(a) * q).scale(abre).add(dir).normalize();
                double ve = mx(v1, v0, Math.pow(r.d(), 1.5));
                Gota g = new Gota();
                g.p = p.add((r.d() - .5) * solta, (r.d() - .5) * solta, (r.d() - .5) * solta);
                g.v = d.scale(ve).add(0, sobe * r.d(), 0);
                g.t = t + dt * r.d();
                g.g = tam * (.4 + .9 * r.d() * r.d());
                l.add(g);
            }
            return l;
        }
    }

    // Where and when a drop lands: {time, x, y, z}.
    private static double[] cai(Gota g) {
        double piso = chao(g.p.x, g.p.z, g.p.y), q = 99, x = g.p.x, z = g.p.z;
        for (int i = 0; i < 2; i++) {
            if (piso < -900) {
                return new double[] {99, x, g.p.y, z};
            }
            q = (g.v.y + Math.sqrt(g.v.y * g.v.y + 2 * G * Math.max(0, g.p.y - piso))) / G;
            x = g.p.x + g.v.x * q;
            z = g.p.z + g.v.z * q;
            float novo = chao(x, z, g.p.y);
            if (Math.abs(novo - piso) < .01) {
                break;
            }
            piso = novo;
        }
        return piso < -900 ? new double[] {99, x, g.p.y, z} : new double[] {q, x, piso, z};
    }

    private static void tinge(float[] d, int o, Gota g, int i, double sem) {
        float[] k = g.cor != null ? g.cor : TINTAS[(int) (ha(i * 1.7 + sem) * 5)];
        d[o] = k[0];
        d[o + 1] = k[1];
        d[o + 2] = k[2];
        d[o + 3] = (float) ha(i * 3.1 + 7);
    }

    // One splash: made once, the shader flies it.
    private static final class Sangue {
        final Vec3 onde;
        final double t0, seca;
        final Mesh m;
        final int n;
        final Vals v = new Vals();

        Sangue(List<Gota> l, Vec3 centro, double seca, double sem) {
            onde = Vec3.atLowerCornerOf(BlockPos.containing(centro));
            t0 = t;
            this.seca = seca;
            n = l.size();
            float[] a = new float[n * 4], b = new float[n * 4], k = new float[n * 4], d = new float[n * 4];
            for (int i = 0; i < n; i++) {
                Gota g = l.get(i);
                double[] f = cai(g);
                quatro(a, i, g.p.x - onde.x, g.p.y - onde.y, g.p.z - onde.z, g.t);
                quatro(b, i, g.v.x, g.v.y, g.v.z, f[0]);
                quatro(k, i, f[1] - onde.x, f[2] - onde.y, f[3] - onde.z, g.g);
                tinge(d, i * 4, g, i, sem);
            }
            m = caixas(CUBO, null).each(9, 4, a).each(10, 4, b).each(6, 4, k).each(7, 4, d);
        }
    }

    private static void quatro(float[] d, int i, double a, double b, double e, double f) {
        d[i * 4] = (float) a;
        d[i * 4 + 1] = (float) b;
        d[i * 4 + 2] = (float) e;
        d[i * 4 + 3] = (float) f;
    }

    private static final List<Sangue> SANGUE = new ArrayList<>();

    // The drops' times count from now.
    static void sangue(List<Gota> l, Vec3 centro, double seca, double sem) {
        if (!l.isEmpty()) {
            SANGUE.add(new Sangue(l, centro, seca, sem));
            while (SANGUE.size() > 24) {
                SANGUE.remove(0).m.free();
            }
        }
    }

    // Drops that fall one by one while something bleeds (the ring over her head, a chain's pull, her own hand).
    private static final int PINGOS = 320;
    private static final double PINGO_SECA = 5;
    private static Mesh pingos;
    private static final float[][] pI = new float[4][PINGOS * 4];
    private static int pingo, pingoAte;
    private static double pingoT = -99, pingoIni;
    private static Vec3 pingoOnde = Vec3.ZERO;
    private static final Vals PINGO = new Vals();

    static void pinga(List<Gota> l) {
        if (pingos == null) {
            pingos = caixas(CUBO, null).each(9, 4, pI[0]).each(10, 4, pI[1]).each(6, 4, pI[2]).each(7, 4, pI[3]);
        }
        for (Gota g : l) {
            if (t - pingoT > PINGO_SECA + 2 || pingoOnde.distanceToSqr(g.p) > 300 * 300) {
                pingo = pingoAte = 0;
                pingoIni = t;
                pingoOnde = Vec3.atLowerCornerOf(BlockPos.containing(g.p));
            }
            pingoT = Math.max(pingoT, t + g.t);
            double[] f = cai(g);
            quatro(pI[0], pingo, g.p.x - pingoOnde.x, g.p.y - pingoOnde.y, g.p.z - pingoOnde.z, t + g.t - pingoIni);
            quatro(pI[1], pingo, g.v.x, g.v.y, g.v.z, f[0]);
            quatro(pI[2], pingo, f[1] - pingoOnde.x, f[2] - pingoOnde.y, f[3] - pingoOnde.z, g.g);
            tinge(pI[3], pingo * 4, g, pingo, 0);
            pingo = (pingo + 1) % PINGOS;
            pingoAte = Math.min(PINGOS, pingoAte + 1);
        }
        for (int i = 0; i < 4; i++) {
            pingos.change(new int[] {9, 10, 6, 7}[i], pingoAte * 4);
        }
    }

    // ---------- pools ----------

    interface Curva {
        double em(double q);
    }

    // poco: her ink well with the rings of her eye walking inside; else blood. k: how open, by its own seconds.
    static final class Poca {
        final Vec3 c, onde;
        final double t0, dura, R;
        final boolean poco;
        final float sem;
        Curva k, aceso = q -> .3;
        double anda = -.7;
        private Mesh m;
        private final Vals v = new Vals();

        Poca(Vec3 c, double R, boolean poco, double sem, double dura, Curva k) {
            this.c = c;
            this.R = R;
            this.poco = poco;
            this.sem = (float) sem;
            this.dura = dura;
            this.k = k;
            t0 = t;
            onde = Vec3.atLowerCornerOf(BlockPos.containing(c));
        }

        // It lies on the top of each block under it, however uneven.
        private void deita() {
            double r = R * 1.75;
            List<float[]> l = new ArrayList<>();
            for (int x = Mth.floor(c.x - r); x <= Mth.floor(c.x + r); x++) {
                for (int z = Mth.floor(c.z - r); z <= Mth.floor(c.z + r); z++) {
                    double dx = Math.max(0, Math.abs(x + .5 - c.x) - .5), dz = Math.max(0, Math.abs(z + .5 - c.z) - .5);
                    float y = chao(x + .5, z + .5, c.y + .4);
                    if (dx * dx + dz * dz < r * r && Math.abs(y - c.y) < 1.6) {
                        l.add(new float[] {(float) (x - onde.x), (float) (y - onde.y + (poco ? .012 : .018)), (float) (z - onde.z)});
                    }
                }
            }
            m = tacos(l);
        }
    }

    // A quad per block top.
    private static Mesh tacos(List<float[]> l) {
        float[] p = new float[l.size() * 12];
        int[] ix = new int[l.size() * 6];
        for (int i = 0; i < l.size(); i++) {
            float[] b = l.get(i);
            for (int k = 0; k < 4; k++) {
                p[i * 12 + k * 3] = b[0] + (k == 1 || k == 2 ? 1 : 0);
                p[i * 12 + k * 3 + 1] = b[1];
                p[i * 12 + k * 3 + 2] = b[2] + (k > 1 ? 1 : 0);
            }
            int o = i * 4;
            int[] q = {o, o + 1, o + 2, o + 2, o + 3, o};
            System.arraycopy(q, 0, ix, i * 6, 6);
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static final List<Poca> POCAS = new ArrayList<>();

    static Poca poca(Poca p) {
        POCAS.add(p);
        while (POCAS.size() > 30) {
            Poca x = POCAS.remove(0);
            if (x.m != null) {
                x.m.free();
            }
        }
        return p;
    }

    // ---------- the shadow of her hand ----------

    static final class Mao {
        final Vec3 c, onde;
        final float fx, fz;
        double k, fecha, pulso;
        private final Mesh m;
        private final Vals v = new Vals();

        // c: under the target; f: the way she looks at it (the fingers point back at her)
        Mao(Vec3 c, Vec3 f) {
            this.c = c;
            fx = (float) f.x;
            fz = (float) f.z;
            onde = Vec3.atLowerCornerOf(BlockPos.containing(c));
            List<float[]> l = new ArrayList<>();
            for (int x = Mth.floor(c.x - 7); x <= c.x + 7; x++) {
                for (int z = Mth.floor(c.z - 7); z <= c.z + 7; z++) {
                    double dx = x + .5 - c.x, dz = z + .5 - c.z, a = dx * f.x + dz * f.z, b = Math.abs(dx * f.z - dz * f.x);
                    float y = chao(x + .5, z + .5, c.y + .4);
                    if (a > -5 && a < 5.6 && b < 4.2 && Math.abs(y - c.y) < 1.6) {
                        l.add(new float[] {(float) (x - onde.x), (float) (y - onde.y + .010), (float) (z - onde.z)});
                    }
                }
            }
            m = tacos(l);
        }

        void solta() {
            m.free();
        }
    }

    static final List<Mao> MAOS = new ArrayList<>();

    // ---------- torn air ----------

    static final class Casca {
        Vec3 p, dir;
        double R, de, ate = 100, t, dura, anda, comp = 1, op = 1, sem;
        float cor;

        Casca(Vec3 p, Vec3 dir, double R, double de, double ate, double em, double dura) {
            this.p = p;
            this.dir = dir;
            this.R = R;
            this.de = de;
            this.ate = ate;
            t = MakimaKit.t + em;
            this.dura = dura;
        }

        Casca anda(double anda, double comp) {
            this.anda = anda;
            this.comp = comp;
            return this;
        }

        Casca op(double op) {
            this.op = op;
            return this;
        }

        Casca vermelha() {
            cor = 1;
            return this;
        }
    }

    private static final List<Casca> CASCAS = new ArrayList<>();
    private static Lote ar, arLonge;
    private static int cascas;
    static final Vec3 CIMA = new Vec3(0, 1, 0);

    static void ar(Casca k) {
        k.sem = ha(cascas++ % 97 + 3.7);
        CASCAS.add(k);
    }

    // The ring of torn air that runs low over the ground.
    static void rente(Vec3 p, double R, double em, double dura, double op) {
        ar(new Casca(p.add(0, .15, 0), CIMA, R, 66, 98, em, dura).op(op));
    }

    // ---------- red mist ----------

    private record Jato(Vec3 p, Vec3 dir, double tam, double t) {
    }

    private static final double JATO = 1.3;
    private static final List<Jato> JATOS = new ArrayList<>();

    static void jato(Vec3 p, Vec3 dir, double tam, double em) {
        if (!media) {
            JATOS.add(new Jato(p, dir.normalize(), tam, t + em));
        }
    }

    private static void nevoas() {
        JATOS.removeIf(j -> t > j.t + JATO || t < j.t - 60);
        List<Jato> vivos = new ArrayList<>();
        for (Jato j : JATOS) {
            if (t > j.t) {
                vivos.add(j);
            }
        }
        if (vivos.isEmpty()) {
            return;
        }
        FxPost.refreshDepth();
        int prof = FxPost.sceneDepth();
        if (prof == 0) {
            return;
        }
        RenderTarget tela = Minecraft.getInstance().getMainRenderTarget();
        int w = Math.max(2, tela.width / 3), h = Math.max(2, tela.height / 3), feitos = 0;
        // the ones near each other share a march, the newest first
        while (!vivos.isEmpty() && feitos++ < 3) {
            Jato um = vivos.removeLast();
            List<Jato> g = new ArrayList<>(List.of(um));
            for (Iterator<Jato> it = vivos.iterator(); it.hasNext() && g.size() < 4;) {
                Jato j = it.next();
                if (j.p.distanceToSqr(um.p) < 81) {
                    g.add(j);
                    it.remove();
                }
            }
            Vec3 onde = um.p;
            float[] jp = new float[16], jd = new float[16];
            Vector3f lo = new Vector3f(1e9f), hi = new Vector3f(-1e9f);
            for (int i = 0; i < 4; i++) {
                if (i >= g.size()) {
                    jp[i * 4 + 3] = -1;
                    continue;
                }
                Jato j = g.get(i);
                double q = t - j.t, L = 1 - Math.exp(-q * 8);
                Vector3f p = new Vector3f((float) (j.p.x - onde.x), (float) (j.p.y - onde.y), (float) (j.p.z - onde.z));
                quatro(jp, i, p.x, p.y, p.z, q);
                quatro(jd, i, j.dir.x, j.dir.y, j.dir.z, j.tam);
                float r = (float) (j.tam * .7), r2 = (float) (j.tam * (.35 + 1.12 * L));
                Vector3f e = new Vector3f(p).add((float) (j.dir.x * 2.4 * L * j.tam), (float) (j.dir.y * 2.4 * L * j.tam), (float) (j.dir.z * 2.4 * L * j.tam));
                lo.min(new Vector3f(p).sub(r, r, r)).min(new Vector3f(e).sub(r2, r2, r2));
                hi.max(new Vector3f(p).add(r, r, r)).max(new Vector3f(e).add(r2, r2, r2));
            }
            Vals x = new Vals();
            Tinta.olho(x, onde, cam);
            Vector3f m = new Vector3f(lo).add(hi).mul(.5f);
            x.set("uJp", jp).set("uJd", jd).set("uJdur", (float) JATO).set("uCxA", lo.x, lo.y, lo.z).set("uCxB", hi.x, hi.y, hi.z).set("uVS", m.x, m.y, m.z, hi.distance(lo) / 2)
                    .set("uPiso", -40).set("uPassos", 26);
            Tinta.volume("vol_makima", x, prof, w, h, c, Tinta.luz(onde));
        }
    }

    // ---------- the pixel letters ----------

    private static final Map<Character, String> PIX = Map.of('A', ".###.,#...#,#####,#...#,#...#,#...#,#...#", 'B', "####.,#...#,####.,#...#,#...#,#...#,####.", 'N', "#...#,##..#,#.#.#,#..##,#...#,#...#,#...#", 'G',
            ".####,#....,#..##,#...#,#...#,#...#,.###.", 'U', "#...#,#...#,#...#,#...#,#...#,#...#,.###.", '!', "#,#,#,#,#,.,#");
    private static final Map<String, DynamicTexture> PALAVRAS = new HashMap<>();

    // The word in the game's own font, bold with its shadow, as a small picture (Letra).
    private static DynamicTexture palavra(String s) {
        return PALAVRAS.computeIfAbsent(s, k -> {
            int w = 1;
            for (char x : k.toCharArray()) {
                w += PIX.get(x).indexOf(',') + 2;
            }
            NativeImage im = new NativeImage(w, 10, true);
            for (int d = 1; d >= 0; d--) {
                int u = 1;
                for (char x : k.toCharArray()) {
                    String[] l = PIX.get(x).split(",");
                    for (int j = 0; j < l.length; j++) {
                        for (int i = 0; i < l[j].length(); i++) {
                            if (l[j].charAt(i) == '#') {
                                for (int q = 0; q < 2; q++) {
                                    im.setPixelRGBA(u + i + d + q, 9 - (1 + j + d), d == 1 ? 0xFF24202A : 0xFFFFFFFF);
                                }
                            }
                        }
                    }
                    u += l[0].length() + 2;
                }
            }
            return new DynamicTexture(im);
        });
    }

    private record Letra(String s, Vec3 p, double alt, double t, double dura, double tomba) {
    }

    private static final List<Letra> LETRAS = new ArrayList<>();
    private static Mesh placa;

    static void letra(String s, Vec3 p, double alt, double em, double dura, double tomba) {
        LETRAS.add(new Letra(s, p, alt, t + em, dura, tomba));
    }

    private static void letras() {
        LETRAS.removeIf(l -> t > l.t + l.dura || t < l.t - 60);
        for (Letra l : LETRAS) {
            double q = t - l.t;
            if (q <= 0) {
                continue;
            }
            if (placa == null) {
                placa = UltGl.quad();
            }
            DynamicTexture tex = palavra(l.s);
            double e = 1 + 1.1 * Math.exp(-q * 22) - .10 * Math.exp(-q * 9) * Math.sin(q * 38), tr = Math.exp(-q * 6) * .10;
            Matrix4f m = new Matrix4f().translation(rel(l.p.add(tr * Math.sin(q * 91), tr * Math.cos(q * 77), 0))).rotate(new Quaternionf(Minecraft.getInstance().gameRenderer.getMainCamera().rotation()))
                    .rotateZ((float) l.tomba).scale((float) (l.alt * tex.getPixels().getWidth() / 10.0 * e / 2), (float) (l.alt * e / 2), 1);
            UltGl.texture("uTex", tex.getId());
            UltGl.mesh("makima_letra", placa, 0, UltGl.SOLIDA, c, v.mat("modelMatrix", m).set("uSome", (float) su((q / l.dura - .55) / .45)));
        }
    }

    // ---------- the ring of gut over her head ----------

    private static Mesh roda, rodaLonge;

    private record Tripa(Matrix4f h, double sai) {
    }

    private static final List<Tripa> TRIPAS = new ArrayList<>();

    // sai 0 inside her head, 1 the closed ring. It follows the head, leaning only half as much. Gives its middle.
    static Vec3 aureola(Corpo b, double sai) {
        Vector3f o = b.em(CABECA, 0, 8.3, 0);
        if (sai > .02) {
            Vector3f e = b.osso(CABECA).getNormalizedRotation(new Quaternionf()).getEulerAnglesYXZ(new Vector3f());
            Quaternionf q = new Quaternionf().rotationYXZ(e.y, (float) (e.x * .5 + .05 * Math.sin(t * 1.7)), (float) (e.z * .5 + .045 * Math.cos(t * 1.3) + .05));
            TRIPAS.add(new Tripa(new Matrix4f().translation(o.x, o.y + (float) (.012 * Math.sin(t * 2.1)), o.z).rotate(q), sai));
        }
        return abs(o);
    }

    // ---------- the rats ----------

    private static final int RATOS = 420;
    private static Lote ratos, ratosLonge;

    private static Lote rato(int rabo, int max) {
        float[] pl = {.30f, .245f, .215f}, cla = {.40f, .33f, .29f}, ro = {.66f, .44f, .43f}, ol = {.02f, .015f, .015f}, ra = {.60f, .42f, .41f};
        List<float[]> l = new ArrayList<>();
        caixa(l, 0, .095, -.02, .15, .13, .22, 0, 0, pl);
        caixa(l, 0, .115, -.10, .175, .145, .16, 0, 0, pl);
        caixa(l, 0, .04, -.03, .12, .03, .26, 0, 0, cla);
        caixa(l, 0, .105, .135, .115, .105, .12, 1, 0, pl);
        caixa(l, 0, .088, .215, .065, .06, .07, 1, 0, cla);
        if (rabo > 4) {
            caixa(l, 0, .10, .255, .026, .022, .014, 1, 0, ro);
        }
        for (int s = -1; s < 2; s += 2) {
            caixa(l, .055 * s, .175, .11, .055, .06, .016, 1, 0, ro);
            if (rabo > 4) {
                caixa(l, .045 * s, .125, .196, .018, .022, .012, 1, 0, ol);
            }
        }
        double[][] pes = {{-.06, .07, 0}, {.06, .07, Math.PI}, {-.07, -.12, Math.PI}, {.07, -.12, 0}};
        for (double[] p : pes) {
            caixa(l, p[0], .025, p[1], .035, .05, .06, 3, p[2], ro);
        }
        double passo = 8.0 / rabo;
        for (int i = 0; i < rabo; i++) {
            double k = i * passo;
            caixa(l, 0, .075 - .004 * k, -.205 - .052 * (k + (passo - 1) / 2), .032 * (1 - k * .085), .032 * (1 - k * .085), .056 * passo, 2, k / 7, ra);
        }
        float[] parte = new float[l.size() * 48], cor = new float[l.size() * 72];
        Mesh m = caixas(l.toArray(new float[0][]), (i, b) -> {
            parte[i * 2] = b[6];
            parte[i * 2 + 1] = b[7];
            System.arraycopy(b, 8, cor, i * 3, 3);
        }).data(3, 2, parte).data(4, 3, cor);
        return new Lote(m, max, 6, 4, 7, 4, 9, 4);
    }

    private static void caixa(List<float[]> l, double x, double y, double z, double w, double h, double d, int parte, double k, float[] cor) {
        l.add(new float[] {(float) x, (float) y, (float) z, (float) w, (float) h, (float) d, parte, (float) k, cor[0], cor[1], cor[2]});
    }

    private static final Matrix4f MM = new Matrix4f();
    private static final Quaternionf QQ = new Quaternionf();

    // i: which one it is (its own coat and shape). frente: where it looks; cima: what is up for it.
    static void rato(int i, Vec3 p, Vec3 frente, Vec3 cima, double esc, double fase, double corre) {
        if (esc < .02) {
            return;
        }
        if (ratos == null) {
            ratos = rato(8, RATOS);
            ratosLonge = rato(3, RATOS);
        }
        Lote l = cam.distanceToSqr(p) < 100 ? ratos : ratosLonge;
        if (l.cheio()) {
            return;
        }
        Vec3 z = frente.normalize(), x = cima.cross(z);
        x = x.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : x.normalize();
        Vec3 y = z.cross(x);
        MM.set((float) x.x, (float) x.y, (float) x.z, 0, (float) y.x, (float) y.y, (float) y.z, 0, (float) z.x, (float) z.y, (float) z.z, 0, 0, 0, 0, 1);
        QQ.setFromNormalized(MM);
        Vector3f o = rel(p);
        l.poe(0, o.x, o.y, o.z, esc);
        l.poe(1, QQ.x, QQ.y, QQ.z, QQ.w);
        l.poe(2, fase % 6283.18, corre, ha(i * 1.9 + 3), 0);
        l.n++;
    }

    // ---------- thin cuts, and the Azul ----------

    record Lamina(Vec3 p, Vec3 d, Vec3 n, double comp, double larg, double arco, double t, double dura) {
    }

    private static final List<Lamina> LAMINAS = new ArrayList<>();
    private static Lote laminas;

    static void lamina(Lamina l) {
        LAMINAS.add(l);
    }

    private static void laminas() {
        LAMINAS.removeIf(l -> t > l.t + l.dura || t < l.t - 60);
        if (LAMINAS.isEmpty()) {
            return;
        }
        if (laminas == null) {
            int N = 28;
            float[] p = new float[2 * (N + 1) * 9];
            int[] ix = new int[2 * N * 12];
            int o = 0, q = 0;
            for (int z = 0; z < 2; z++) {
                for (int i = 0; i <= N; i++) {
                    for (int w = -1; w < 2; w++) {
                        p[o++] = i / (float) N;
                        p[o++] = w;
                        p[o++] = z == 0 ? 1 : -1;
                    }
                }
                for (int i = 0; i < N; i++) {
                    for (int j = 0; j < 2; j++) {
                        int a = z * (N + 1) * 3 + i * 3 + j;
                        for (int k : new int[] {a, a + 3, a + 1, a + 1, a + 3, a + 4}) {
                            ix[q++] = k;
                        }
                    }
                }
            }
            laminas = new Lote(new Mesh(ix).data(0, 3, p), 48, 6, 4, 9, 4, 8, 4, 7, 2);
        }
        for (Lamina l : LAMINAS) {
            if (laminas.cheio()) {
                break;
            }
            Vector3f p = rel(l.p);
            Vec3 d = l.d.normalize();
            laminas.poe(0, p.x, p.y, p.z, l.t - t);
            laminas.poe(1, d.x, d.y, d.z, l.comp);
            laminas.poe(2, l.n.x, l.n.y, l.n.z, l.larg);
            laminas.poe(3, l.arco, l.dura);
            laminas.n++;
        }
        laminas.desenha("makima_lamina", UltGl.SOLIDA);
    }

    private record Azul(Vec3 p, double r, double op) {
    }

    private static final List<Azul> AZUIS = new ArrayList<>();
    private static Mesh esfera;

    static void azul(Vec3 p, double r, double op) {
        AZUIS.add(new Azul(p, r, op));
    }

    // Small pieces of the ground itself, with the game's own faces.
    private record Pedaco(Vec3 p, float a, float b, float s, BlockState de) {
    }

    private static final List<Pedaco> PEDACOS = new ArrayList<>();

    static void pedaco(Vec3 p, double a, double b, double s, BlockState de) {
        if (s > .01 && de != null && de.getRenderShape() == RenderShape.MODEL) {
            PEDACOS.add(new Pedaco(p, (float) a, (float) b, (float) s, de));
        }
    }

    static BlockState terra(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        float y = chao(p.x, p.z, p.y);
        return level == null || y < -900 ? null : level.getBlockState(BlockPos.containing(p.x, y - .05, p.z));
    }

    private static void pedacos() {
        if (PEDACOS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        for (Pedaco p : PEDACOS) {
            pose.pushPose();
            pose.translate(p.p.x - cam.x, p.p.y - cam.y, p.p.z - cam.z);
            pose.mulPose(new Quaternionf().rotationYXZ(p.b, p.a, 0));
            pose.scale(p.s, p.s, p.s);
            pose.translate(-.5, -.5, -.5);
            mc.getBlockRenderer().renderSingleBlock(p.de, pose, b, LevelRenderer.getLightColor(mc.level, BlockPos.containing(p.p.x, p.p.y + .5, p.p.z)), OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        b.endBatch();
        PEDACOS.clear();
    }

    // ---------- the frame ----------

    static void comeca(double agora, Vec3 olho) {
        t = agora;
        cam = olho;
        parcial = UltCena.parcial();
        media = com.starkinhon.battlegroundsmod.client.fx.FxConfig.effectQuality() < 2;
        anc = Vec3.atLowerCornerOf(BlockPos.containing(olho));
        luz = 0;
        alc = 6;
        long n = System.nanoTime();
        CORPOS.values().removeIf(k -> n - k.quer > 10_000_000_000L);
    }

    static boolean vivo() {
        return !SANGUE.isEmpty() || t - pingoT < PINGO_SECA + 2 || !POCAS.isEmpty() || !CASCAS.isEmpty() || !JATOS.isEmpty() || !LETRAS.isEmpty() || !LAMINAS.isEmpty() || !MAOS.isEmpty();
    }

    static void limpa() {
        SANGUE.forEach(s -> s.m.free());
        SANGUE.clear();
        POCAS.forEach(p -> {
            if (p.m != null) {
                p.m.free();
            }
        });
        POCAS.clear();
        MAOS.forEach(Mao::solta);
        MAOS.clear();
        CASCAS.clear();
        JATOS.clear();
        LETRAS.clear();
        LAMINAS.clear();
        TRIPAS.clear();
        AZUIS.clear();
        PEDACOS.clear();
        CORPOS.clear();
        CHAO.clear();
        pingo = pingoAte = 0;
        pingoT = -99;
        for (Lote l : new Lote[] {FERRO[0], FERRO[1], FERRO[2], argolas, olhos, olhosPelaParede, caras, ratos, ratosLonge}) {
            if (l != null) {
                l.n = 0;
            }
        }
    }

    private static TextureTarget copia;

    // Everything this frame asked for. cinza, escuro: how much colour and light the world loses first. onde: where her light is read.
    static void desenha(double cinza, double escuro, double visao, Vec3 onde) {
        Tinta.cinza = (float) cl(Math.max(cinza, .92 * visao));
        c = Tinta.prepara(t);
        pedacos();
        UltGl.begin();
        try {
            v = new Vals();
            Tinta.olho(v, anc, cam);
            float b = breu;
            breu = 0;
            clareia(v, onde);
            acende(v, anc);
            v.set("uK", 0);
            // the rats are part of the world: they lose their colour with it
            if (ratos != null) {
                ratos.desenha("makima_rato", UltGl.SOLIDA);
                ratosLonge.desenha("makima_rato", UltGl.SOLIDA);
            }
            breu = b;
            clareia(v, onde);
            if (cinza > .004 || escuro > .004 || visao > .004) {
                RenderTarget tela = Minecraft.getInstance().getMainRenderTarget();
                copia = UltGl.fit(copia, tela.width, tela.height, false);
                UltGl.copia(tela, copia);
                tela.bindWrite(true);
                UltGl.texture("uCena", copia.getColorTextureId());
                UltGl.screen("makima_cinza", c, new Vals().set("uCz", (float) cl(cinza), (float) escuro, (float) visao).set("uClaro", .48f + .40f * noite), false);
            }
            for (Mao m : MAOS) {
                Tinta.olho(m.v, m.onde, cam);
                clareia(m.v, m.c);
                UltGl.mesh("makima_mao", m.m, 0, UltGl.PUXA, c, m.v.set("uM", (float) (m.c.x - m.onde.x + m.fx * .2), (float) (m.c.z - m.onde.z + m.fz * .2), 2.5f, (float) m.k).set("uH", (float) m.fecha, (float) m.pulso)
                        .set("uR", m.fx, m.fz));
            }
            for (Iterator<Poca> it = POCAS.iterator(); it.hasNext();) {
                Poca p = it.next();
                double q = t - p.t0;
                if (q > p.dura || q < -60) {
                    if (p.m != null) {
                        p.m.free();
                    }
                    it.remove();
                    continue;
                }
                double k = p.k.em(q);
                if (k <= .01) {
                    continue;
                }
                if (p.m == null) {
                    p.deita();
                }
                Tinta.olho(p.v, p.onde, cam);
                clareia(p.v, p.c);
                acende(p.v, p.onde);
                UltGl.mesh("makima_poca", p.m, 0, UltGl.PUXA, c, p.v.set("uPc", (float) (p.c.x - p.onde.x), (float) (p.c.z - p.onde.z), (float) p.R, (float) k)
                        .set("uPx", p.sem, p.poco ? 1 : 0, (float) (q * p.anda), (float) p.aceso.em(q)));
            }
            for (Lote l : FERRO) {
                if (l != null) {
                    l.desenha("makima_elo", UltGl.SOLIDA);
                }
            }
            if (argolas != null) {
                argolas.desenha("makima_argola", UltGl.SOLIDA);
            }
            if (caras != null) {
                caras.desenha("makima_cara", UltGl.SOLIDA);
            }
            for (Tripa x : TRIPAS) {
                if (roda == null) {
                    roda = folha(110, 10);
                    rodaLonge = folha(72, 6);
                }
                Vector3f o = x.h.getTranslation(new Vector3f());
                UltGl.mesh("makima_aureola", o.distance(rel(cam)) < 7 ? roda : rodaLonge, 0, UltGl.SOLIDA, c,
                        v.mat("uH", x.h).set("uSai", (float) x.sai).set("uGira", (float) (t * 2.4 % 6.2831853)).set("uRo", .345f).set("uAl", .19f));
            }
            TRIPAS.clear();
            for (Iterator<Sangue> it = SANGUE.iterator(); it.hasNext();) {
                Sangue s = it.next();
                double q = t - s.t0;
                if (q > s.seca + 1.5 || q < -60) {
                    s.m.free();
                    it.remove();
                    continue;
                }
                Tinta.olho(s.v, s.onde, cam);
                clareia(s.v, s.onde);
                acende(s.v, s.onde);
                UltGl.mesh("makima_sangue", s.m, s.n, UltGl.SOLIDA, c, s.v.set("uK", (float) q).set("uG", (float) G).set("uSeca", (float) s.seca).set("uPor", 0f));
            }
            if (pingos != null && pingoAte > 0 && t - pingoT < PINGO_SECA + 2) {
                Tinta.olho(PINGO, pingoOnde, cam);
                clareia(PINGO, onde);
                acende(PINGO, pingoOnde);
                UltGl.mesh("makima_sangue", pingos, pingoAte, UltGl.SOLIDA, c,
                        PINGO.set("uK", (float) (t - pingoIni)).set("uG", (float) G).set("uSeca", (float) PINGO_SECA).set("uPor", 1f));
            }
            laminas();
            letras();
            CASCAS.removeIf(k -> t > k.t + k.dura || t < k.t - 60);
            if (!CASCAS.isEmpty()) {
                if (ar == null) {
                    ar = new Lote(folha(48, 10), 80, 6, 4, 9, 4, 7, 4, 10, 4);
                }
                for (Casca k : CASCAS) {
                    if (t <= k.t || ar.cheio()) {
                        continue;
                    }
                    Vector3f p = rel(k.p);
                    Vec3 d = k.dir.normalize();
                    ar.poe(0, p.x, p.y, p.z, k.t - t);
                    ar.poe(1, d.x, d.y, d.z, k.R);
                    ar.poe(2, k.de * Math.PI / 180, k.ate * Math.PI / 180, k.dura, k.sem);
                    ar.poe(3, k.comp, k.anda, k.cor, k.op);
                    ar.n++;
                }
                ar.desenha("makima_ar", UltGl.ALFA);
            }
            for (Azul a : AZUIS) {
                if (esfera == null) {
                    esfera = UltGl.sphere(32, 20);
                }
                Vector3f p = rel(a.p);
                UltGl.mesh("makima_azul", esfera, 0, UltGl.ALFA, c, v.set("uO", p.x, p.y, p.z, (float) a.r).set("uAn", (float) (t * 5 % 6283.1853)).set("uOp", (float) a.op));
            }
            AZUIS.clear();
            if (olhos != null) {
                olhos.desenha("makima_olho", UltGl.ALFA);
            }
            nevoas();
            if (olhosPelaParede != null) {
                olhosPelaParede.desenha("makima_olho", UltGl.FRENTE);
            }
        } finally {
            UltGl.end();
        }
    }
}
