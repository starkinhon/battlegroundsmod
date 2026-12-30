// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Shift+Z's flesh (forja/shigaraki-remake/site/golpes/regen.js): thirty wet fibres that braid the arm back, his own skin
// coming down over them with a living edge, and three wounds with a bottom to them, sewn from inside. It is all drawn on the
// body as the game posed it this frame (RegenFx reads the pose and says how far it is).
public final class ShigCarne {
    private static final double PX = 16 / .9375;
    // x, y (blocks, y down from the neck), behind, its own shape, when it begins to close
    private static final double[][] FERIDAS = {{.08, .3, 0, 11, .4}, {-.12, .58, 0, 23, .9}, {.1, .45, 1, 37, 1.4}};

    private record Pose(long em, double t, float hb, Matrix4f braco, Matrix4f corpo, Vec3 cam, Vec3 pes, Mesh pele, Mesh tronco, int textura) {
    }

    private static final Map<Integer, Pose> POSES = new HashMap<>();
    private static final Map<ModelPart, Mesh> PARTES = new HashMap<>();
    private static Mesh fibras;
    private static Mesh[] costuras;

    private ShigCarne() {
    }

    static boolean active() {
        return !POSES.isEmpty();
    }

    static void clear() {
        POSES.clear();
    }

    static void tick() {
        long n = System.nanoTime();
        POSES.values().removeIf(p -> n - p.em > 1_000_000_000L);
    }

    // The body is being drawn: its arm and its trunk as they are now, t seconds into it, hb: how hard the heart beats.
    public static void pose(LivingEntity e, double t, float hb, Matrix4f braco, Matrix4f corpo, HumanoidModel<?> m, ResourceLocation pele) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Vector3f o = braco.transformPosition(new Vector3f());
        // the same body is drawn in the inventory too: only the one in the world counts
        if (cam.add(o.x, o.y, o.z).distanceToSqr(e.getEyePosition(UltCena.parcial())) > 6) {
            return;
        }
        PlayerModel<?> p = m instanceof PlayerModel<?> q ? q : null;
        POSES.put(e.getId(), new Pose(System.nanoTime(), t, hb, braco, corpo, cam, e.getPosition(UltCena.parcial()), parte(m.rightArm, p == null ? null : p.rightSleeve),
                parte(m.body, p == null ? null : p.jacket), mc.getTextureManager().getTexture(pele).getId()));
    }

    // ---------- the parts of the model, as meshes ----------

    private static final class Molde implements VertexConsumer {
        final List<float[]> l = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            // the page's parts have y up and look down +z, in pixels
            l.add(new float[] {x * 16, -y * 16, -z * 16, 0, 1, 0, 0, 0});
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
            q[4] = -y;
            q[5] = -z;
            return this;
        }
    }

    private static void molda(ModelPart p, Molde m) {
        if (p == null) {
            return;
        }
        PartPose era = p.storePose();
        float x = p.xScale, y = p.yScale, z = p.zScale;
        boolean ve = p.visible, pula = p.skipDraw;
        p.loadPose(PartPose.ZERO);
        p.xScale = p.yScale = p.zScale = 1;
        p.visible = true;
        p.skipDraw = false;
        p.render(new PoseStack(), m, 0, OverlayTexture.NO_OVERLAY);
        p.loadPose(era);
        p.xScale = x;
        p.yScale = y;
        p.zScale = z;
        p.visible = ve;
        p.skipDraw = pula;
    }

    private static Mesh parte(ModelPart de, ModelPart capa) {
        return PARTES.computeIfAbsent(de, k -> {
            Molde m = new Molde();
            molda(de, m);
            molda(capa, m);
            int[] ix = new int[m.l.size() / 4 * 6];
            for (int i = 0, o = 0; o < ix.length; i += 4) {
                for (int j : new int[] {0, 1, 2, 0, 2, 3}) {
                    ix[o++] = i + j;
                }
            }
            return new Mesh(ix).data(0, 3, Tinta.coluna(m.l, 0, 3)).data(1, 3, Tinta.coluna(m.l, 3, 3)).data(2, 2, Tinta.coluna(m.l, 6, 2));
        });
    }

    // ---------- the fibres ----------

    private record Fibra(Vec3[] pts, double g, double at, double sem, int n) {
    }

    private static Vec3 ponto(Vec3[] p, double u) {
        int n = p.length - 1;
        double x = Math.min(n - 1e-6, Math.max(0, u) * n), t = x - Math.floor(x);
        int i = (int) x;
        Vec3 b = p[i], c = p[i + 1], a = i > 0 ? p[i - 1] : b.scale(2).subtract(c), d = i + 2 <= n ? p[i + 2] : c.scale(2).subtract(b);
        Vec3 v0 = c.subtract(a).scale(.5), v1 = d.subtract(b).scale(.5);
        return b.add(v0.scale(t)).add(c.subtract(b).scale(3).subtract(v0.scale(2)).subtract(v1).scale(t * t)).add(b.subtract(c).scale(2).add(v0).add(v1).scale(t * t * t));
    }

    private static Mesh fibras(List<Fibra> l) {
        int NC = 7;
        List<float[]> p = new ArrayList<>();
        List<Integer> ix = new ArrayList<>();
        for (Fibra f : l) {
            int b = p.size();
            for (int i = 0; i <= f.n; i++) {
                double u = i / (double) f.n;
                Vec3 q = ponto(f.pts, u), t = ponto(f.pts, Math.min(1, u + 1e-3)).subtract(ponto(f.pts, Math.max(0, u - 1e-3))).normalize();
                for (int j = 0; j <= NC; j++) {
                    p.add(new float[] {(float) q.x, (float) q.y, (float) q.z, (float) u, (float) (j / (double) NC * ShigPecas.PI2), (float) f.g, (float) f.at, (float) f.sem, 0, 0, (float) t.x,
                            (float) t.y, (float) t.z});
                }
            }
            for (int i = 0; i < f.n; i++) {
                for (int j = 0; j < NC; j++) {
                    int a = b + i * (NC + 1) + j;
                    for (int x : new int[] {a, a + NC + 1, a + 1, a + 1, a + NC + 1, a + NC + 2}) {
                        ix.add(x);
                    }
                }
            }
        }
        return new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, Tinta.coluna(p, 0, 3)).data(3, 4, Tinta.coluna(p, 3, 4)).data(4, 3, Tinta.coluna(p, 7, 3))
                .data(5, 3, Tinta.coluna(p, 10, 3));
    }

    private static void prepara() {
        Sorte r = new Sorte(31337);
        List<Fibra> l = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            double a0 = r.d() * ShigPecas.PI2, rr = .045 + .08 * r.d(), tw = (r.d() - .5) * 3.2, fim = -.60 - .05 * r.d();
            Vec3[] pts = new Vec3[10];
            for (int k = 0; k <= 9; k++) {
                double u = k / 9.0, a = a0 + tw * u + Math.sin(u * 7 + i) * .25, bu = 1 + .35 * Math.sin(u * Math.PI * (1 + r.d())) * (.4 + .6 * r.d());
                double R = rr * bu * (u < .12 ? .6 + u * 3.3 : 1) * (u > .85 ? 1 - (u - .85) * 2.5 : 1);
                pts[k] = new Vec3(Math.cos(a) * R * PX * .82 - .5, (.06 + (fim - .06) * u) * PX, Math.sin(a) * R * .95 * PX);
            }
            l.add(new Fibra(pts, (.014 + .022 * r.d()) * PX, r.d() * .45, i * 7.3 + 1, 40));
        }
        fibras = fibras(l);
        costuras = new Mesh[FERIDAS.length];
        for (int w = 0; w < FERIDAS.length; w++) {
            double[] f = FERIDAS[w];
            Sorte q = new Sorte((int) (f[3] * 977 + 5));
            l = new ArrayList<>();
            for (int j = 0; j < 6; j++) {
                double a = j / 6.0 * Math.PI + (q.d() - .5) * .4, ex = Math.cos(a) * 1.9, ey = Math.sin(a) * 2, of = (q.d() - .5) * .3;
                Vec3[] pts = new Vec3[7];
                for (int k = 0; k <= 6; k++) {
                    double u = k / 6.0;
                    pts[k] = new Vec3(f[0] * PX - ex + 2 * ex * u + of * ey, -f[1] * PX - ey + 2 * ey * u - of * ex,
                            (2.2 + .15 + .6 * Math.sin(u * Math.PI) * (.6 + .6 * q.d())) * (f[2] > 0 ? -1 : 1));
                }
                l.add(new Fibra(pts, .11 + .09 * q.d(), q.d() * .4, f[3] + j * 1.7, 18));
            }
            costuras[w] = fibras(l);
        }
    }

    // ---------- drawing ----------

    static void desenha(double agora, Vec3 cam) {
        long n = System.nanoTime();
        for (Pose p : POSES.values()) {
            if (n - p.em > 120_000_000L) {
                continue;
            }
            if (fibras == null) {
                prepara();
            }
            double q = p.t, pele = Tinta.su((q - 1.5) / 1.3), y = Tinta.mx(.8, -11.6, pele);
            Vals v = new Vals();
            ShigPele.olho(v, p.cam, null, cam);
            ShigPele.lugar(v, p.pes.add(0, .6, 0));
            ShigPele.claridade(v, p.cam, p.pes.add(0, 1, 0));
            v.set("uHB", p.hb).set("uPal", 10).set("uTinta", 1, 1, 1).set("uCheio", 1);
            Matrix4f braco = new Matrix4f(p.braco).scale(1 / 16f, -1 / 16f, -1 / 16f), corpo = new Matrix4f(p.corpo).scale(1 / 16f, -1 / 16f, -1 / 16f);
            UltGl.texture("uSkin", p.textura);
            if (pele > .001 && pele < .995) {
                UltGl.mesh("shig_carne", p.pele, 0, UltGl.SOLIDA, v, new Vals().mat("modelMatrix", braco).set("uParte", 1).set("uPele", (float) y));
            }
            if (q > .3 && q < 3) {
                UltGl.mesh("shig_fibra", fibras, 0, UltGl.SOLIDA, v, new Vals().mat("modelMatrix", braco).set("uG", (float) Tinta.su((q - .3) / 1.4)).set("uCorte", (float) y + 1.4f));
            }
            float[] fe = new float[12];
            boolean aberta = false;
            for (int i = 0; i < 3; i++) {
                double[] f = FERIDAS[i];
                double k = Tinta.su((q - f[4]) / 1.1), s = Tinta.su((q - f[4] - .25) / 1.3);
                fe[i * 4] = (float) (f[0] * PX);
                fe[i * 4 + 1] = (float) (-f[1] * PX);
                fe[i * 4 + 2] = (float) (1 - s);
                fe[i * 4 + 3] = (float) f[3];
                aberta |= s < .99;
                if (k > .01 && s < .98) {
                    UltGl.mesh("shig_fibra", costuras[i], 0, UltGl.SOLIDA, v,
                            new Vals().mat("modelMatrix", new Matrix4f(corpo).translate(0, 0, (float) ((f[2] > 0 ? 1 : -1) * 1.3 * Tinta.su((s - .45) / .5)))).set("uG", (float) k).set("uCorte", 99));
                }
            }
            if (aberta) {
                UltGl.mesh("shig_carne", p.tronco, 0, UltGl.PUXA, v, new Vals().mat("modelMatrix", corpo).set("uParte", 2).set("uPele", 99).set("uFe", fe));
            }
        }
    }
}
