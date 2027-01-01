// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// What the scenes of the story's incursions share (IncursaoScene in Namek, and every Cena of the others): the numbers, the shots, the
// bodies posed by hand, the painted boxes, the torn sky, the light, the dust and the rain. All of it is in the world, with depth.
public final class NkArte {
    static final float[] SEM_TOM = {1, 1, 1}, PO_ESCURO = {.40f, .39f, .42f}, PO_CLARO = {.76f, .75f, .75f};

    private NkArte() {
    }

    static double cl(double x) {
        return x < 0 ? 0 : Math.min(x, 1);
    }

    static double su(double x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    static double lento(double x) {
        x = cl(x);
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    static double eo(double x, double p) {
        return 1 - Math.pow(1 - cl(x), p);
    }

    static double mx(double a, double b, double k) {
        return a + (b - a) * k;
    }

    static Vec3 li(Vec3 a, Vec3 b, double k) {
        return a.lerp(b, k);
    }

    static double dg(double a, double b) {
        return Math.atan2(Math.sin(a - b), Math.cos(a - b));
    }

    static double ang(double a, double b, double k) {
        return a + dg(b, a) * k;
    }

    static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    static double r(Random q) {
        return q.nextDouble();
    }

    static double treme(double t, double k, double f) {
        return Math.sin(t * f + k) * .6 + Math.sin(t * f * 1.73 + k * 2.1) * .4;
    }

    // ---------------------------------------------------------------- the camera

    record Plano(Vec3 p, Vec3 q, double fov) {
    }

    static Plano entre(Vec3 a, Vec3 b, Vec3 d, Vec3 e, double u, double f0, double f1) {
        return new Plano(li(a, b, u), li(d, e, u), mx(f0, f1, u));
    }

    // ---------------------------------------------------------------- the bodies

    // the pose of the body being drawn right now, for posa()
    static final class Corpo {
        NkPose pose;
        double x, y, z, yaw, pit;
        float hy, hp;
        boolean some, arma;
    }

    static Corpo agora;

    static LivingEntity quem;

    // Called at the end of a player's pose (client/SkillAnimations): true when this body is one of the scene's.
    public static boolean posa(LivingEntity entity, HumanoidModel<?> model) {
        if (agora == null || entity != quem) {
            return false;
        }
        agora.pose.put(model, agora.hy, agora.hp);
        return true;
    }

    public static void onNameTag(net.neoforged.neoforge.client.event.RenderNameTagEvent event) {
        if (agora != null) {
            event.setCanRender(net.neoforged.neoforge.common.util.TriState.FALSE);
        }
    }

    // Nothing in the hands of who is in the scene (mixin/ItemInHandLayerMixin).
    public static boolean maosVazias(LivingEntity entity) {
        return agora != null && entity == quem && !agora.arma;
    }

    static Corpo corpo(NkPose p, double x, double y, double z, double yaw, double pit, double hy, double hp) {
        Corpo c = new Corpo();
        c.pose = p;
        c.x = x;
        c.y = y;
        c.z = z;
        c.yaw = yaw;
        c.pit = pit;
        c.hy = (float) hy;
        c.hp = (float) hp;
        return c;
    }

    static void desenha(LivingEntity e, Corpo c, Vec3 cam, float partial, MultiBufferSource buffers) {
        if (c.some) {
            return;
        }
        EntityRenderDispatcher d = Minecraft.getInstance().getEntityRenderDispatcher();
        float b0 = e.yBodyRot, b1 = e.yBodyRotO, h0 = e.yHeadRot, h1 = e.yHeadRotO, x0 = e.getXRot(), x1 = e.xRotO;
        boolean meu = e instanceof Player;
        if (!meu) {
            e.setPos(c.x, c.y, c.z);
            e.xo = e.xOld = c.x;
            e.yo = e.yOld = c.y;
            e.zo = e.zOld = c.z;
        }
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = (float) -Math.toDegrees(c.yaw);
        e.setXRot(0);
        e.xRotO = 0;
        agora = c;
        quem = e;
        try {
            PoseStack pose = new PoseStack();
            pose.translate(c.x - cam.x, c.y - cam.y, c.z - cam.z);
            int light = LevelRenderer.getLightColor(e.level(), BlockPos.containing(c.x, Math.min(c.y + 1, 310), c.z));
            // (the player's shadow comes from his real body, which stands in the same place)
            d.setRenderShadow(!meu && Math.abs(c.pit) < .01);
            if (Math.abs(c.pit) >= .01) {
                pose.mulPose(com.mojang.math.Axis.YP.rotation((float) c.yaw));
                pose.mulPose(com.mojang.math.Axis.XP.rotation((float) c.pit));
                pose.mulPose(com.mojang.math.Axis.YP.rotation((float) -c.yaw));
            }
            d.render(e, 0, 0, 0, 0, partial, pose, buffers, light);
        } finally {
            d.setRenderShadow(true);
            agora = null;
            quem = null;
            e.yBodyRot = b0;
            e.yBodyRotO = b1;
            e.yHeadRot = h0;
            e.yHeadRotO = h1;
            e.setXRot(x0);
            e.xRotO = x1;
        }
    }

    // ---------------------------------------------------------------- meshes of painted boxes

    static VertexBuffer faz(java.util.function.Consumer<BufferBuilder> o) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        o.accept(b);
        VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vb.bind();
        vb.upload(b.buildOrThrow());
        VertexBuffer.unbind();
        return vb;
    }

    static final int[][][] CUBO = {{{-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}}, {{1, -1, -1}, {-1, -1, -1}, {-1, 1, -1}, {1, 1, -1}}, {{1, -1, 1}, {1, -1, -1}, {1, 1, -1}, {1, 1, 1}},
            {{-1, -1, -1}, {-1, -1, 1}, {-1, 1, 1}, {-1, 1, -1}}, {{-1, 1, 1}, {1, 1, 1}, {1, 1, -1}, {-1, 1, -1}}, {{-1, -1, -1}, {1, -1, -1}, {1, -1, 1}, {-1, -1, 1}}};

    static final int[][] NORMAL = {{0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}};

    // A box turned by ry; the UVs are in blocks, so the painted pixels are the size of a block's.
    static void caixa(BufferBuilder b, double x, double y, double z, double w, double h, double d, float[] c, double ry) {
        float cs = (float) Math.cos(ry), sn = (float) Math.sin(ry), brilha = c.length > 3 ? 1 : .5f;
        for (int f = 0; f < 6; f++) {
            float nx = NORMAL[f][0] * cs + NORMAL[f][2] * sn, nz = -NORMAL[f][0] * sn + NORMAL[f][2] * cs;
            for (int i = 0; i < 4; i++) {
                int[] k = CUBO[f][i];
                double lx = k[0] * w / 2, ly = k[1] * h / 2, lz = k[2] * d / 2;
                double u = f < 2 ? lx + w / 2 : f < 4 ? lz + d / 2 : lx + w / 2, vv = f < 4 ? ly + h / 2 : lz + d / 2;
                b.addVertex((float) (x + lx * cs + lz * sn), (float) (y + ly), (float) (z - lx * sn + lz * cs)).setUv((float) u, (float) vv).setColor(c[0], c[1], c[2], brilha)
                        .setNormal(nx, NORMAL[f][1], nz);
            }
        }
    }

    // ---------------------------------------------------------------- drawing

    static Matrix4f em(double x, double y, double z, Vec3 cam) {
        return new Matrix4f().translation((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z));
    }

    // Multiplies the whole picture (the light of the storm), before anything of ours is drawn over it.
    static void tinge(double r, double g, double b) {
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        RenderSystem.applyModelViewMatrix();
        Matrix4f proj = new Matrix4f(RenderSystem.getProjectionMatrix());
        RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
            buf.addVertex(c[0], c[1], 0).setColor((float) Math.min(1, r), (float) Math.min(1, g), (float) Math.min(1, b), 1f);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.setProjectionMatrix(proj, VertexSorting.DISTANCE_TO_ORIGIN);
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.enableDepthTest();
    }

    static void ceu(Vec3 cam, Vec3 furo, double escala, float[] tom, double t, double k, double k2, double raio, double escuro, double luz) {
        ShaderInstance sh = FxShaders.nkCeu;
        sh.safeGetUniform("uCam").set((float) cam.x, (float) cam.y, (float) cam.z);
        sh.safeGetUniform("uA").set((float) furo.x, (float) furo.y, (float) furo.z);
        sh.safeGetUniform("uB").set((float) raio, (float) escuro, (float) luz);
        sh.safeGetUniform("uR").set((float) escala);
        sh.safeGetUniform("uTom").set(tom[0], tom[1], tom[2]);
        sh.safeGetUniform("uK").set((float) k);
        sh.safeGetUniform("uK2").set((float) k2);
        sh.safeGetUniform("uT").set((float) (t % 4000));
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(() -> sh);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        float r = 100;
        for (int[][] f : CUBO) {
            for (int[] c : f) {
                b.addVertex(c[0] * r, c[1] * r, c[2] * r);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    static ShaderInstance pinta(Vec3 cam, Vec3 furo, double corte, float luz, float[] amb) {
        ShaderInstance sh = FxShaders.nkBloco;
        sh.safeGetUniform("uCam").set((float) cam.x, (float) cam.y, (float) cam.z);
        sh.safeGetUniform("uPA").set((float) furo.x, (float) furo.y, (float) furo.z);
        sh.safeGetUniform("uPK").set((float) corte);
        sh.safeGetUniform("uLuz").set(.9f * luz, .95f * luz, .85f * luz);
        sh.safeGetUniform("uAmb").set(amb[0], amb[1], amb[2]);
        sh.safeGetUniform("uFog").set(.27f, .36f, .40f);
        sh.safeGetUniform("uFogK").set(.0022f);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        return sh;
    }

    static void blocos(VertexBuffer vb, Matrix4f m, Vec3 cam, Vec3 furo, double corte, float luz, float[] amb) {
        ShaderInstance sh = pinta(cam, furo, corte, luz, amb);
        sh.safeGetUniform("ModelMat").set(m);
        vb.bind();
        vb.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), sh);
        VertexBuffer.unbind();
    }

    // One loose tumbling cube.
    static void cubo(BufferBuilder b, double x, double y, double z, double s, double giro, float[] c) {
        Matrix4f m = new Matrix4f().rotateXYZ((float) giro, (float) (giro * .7), 0);
        for (int f = 0; f < 6; f++) {
            Vector3f n = m.transformDirection(new Vector3f(NORMAL[f][0], NORMAL[f][1], NORMAL[f][2]));
            for (int i = 0; i < 4; i++) {
                Vector3f p = m.transformPosition(new Vector3f(CUBO[f][i][0], CUBO[f][i][1], CUBO[f][i][2]).mul((float) s / 2));
                b.addVertex((float) x + p.x, (float) y + p.y, (float) z + p.z).setUv(i == 1 || i == 2 ? .99f : 0, i > 1 ? .99f : 0).setColor(c[0], c[1], c[2], .5f).setNormal(n.x, n.y, n.z);
            }
        }
    }

    static void solta(BufferBuilder b, ShaderInstance sh) {
        MeshData mesh = b.build();
        if (mesh != null) {
            sh.safeGetUniform("ModelMat").set(new Matrix4f());
            RenderSystem.setShader(() -> sh);
            BufferUploader.drawWithShader(mesh);
        }
    }

    static void soma() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }

    // A ball of light, bright in the middle and gone at the edge.
    static void brilho(Vec3 p, double raio, Vec3 cam, double r, double g, double b, double pot) {
        esferaDeLuz(p, raio, cam, r, g, b, f -> Math.pow(f, pot));
    }

    // The Shinra's front: only its rim shows.
    static void onda(Vec3 p, double raio, Vec3 cam, double k) {
        esferaDeLuz(p, raio, cam, .92 * k, .94 * k, k, f -> Math.pow(1 - f, 3.5));
    }

    // Unit spheres by how round they are, x y z of each corner: most of a light's cost was working these out again each frame.
    private static final double[][] BOLAS = new double[3][];

    private static double[] bola(int q, int la, int lo) {
        double[] b = BOLAS[q];
        if (b == null) {
            b = new double[(la + 1) * (lo + 1) * 3];
            for (int a = 0, i = 0; a <= la; a++) {
                double th = Math.PI * a / la;
                for (int c = 0; c <= lo; c++) {
                    double ph = 2 * Math.PI * c / lo;
                    b[i++] = Math.sin(th) * Math.sin(ph);
                    b[i++] = Math.cos(th);
                    b[i++] = Math.sin(th) * Math.cos(ph);
                }
            }
            BOLAS[q] = b;
        }
        return b;
    }

    static void esferaDeLuz(Vec3 p, double raio, Vec3 cam, double r, double g, double b, java.util.function.DoubleUnaryOperator forma) {
        soma();
        double ox = p.x - cam.x, oy = p.y - cam.y, oz = p.z - cam.z, visto = raio / Math.max(.01, Math.sqrt(ox * ox + oy * oy + oz * oz));
        // a splash far away needs few sides, one that fills the view needs them all
        int q = visto < .06 ? 0 : visto < .2 ? 1 : 2, la = q == 0 ? 6 : q == 1 ? 14 : 24, lo = q == 0 ? 8 : q == 1 ? 20 : 36;
        double[] n = bola(q, la, lo);
        int lado = lo + 1, total = (la + 1) * lado;
        float[] v = new float[total * 6];
        for (int i = 0; i < total; i++) {
            double nx = n[i * 3], ny = n[i * 3 + 1], nz = n[i * 3 + 2], x = ox + nx * raio, y = oy + ny * raio, z = oz + nz * raio;
            double f = forma.applyAsDouble(cl(Math.abs(nx * x + ny * y + nz * z) / Math.max(1e-6, Math.sqrt(x * x + y * y + z * z))));
            int o = i * 6;
            v[o] = (float) x;
            v[o + 1] = (float) y;
            v[o + 2] = (float) z;
            v[o + 3] = (float) cl(r * f);
            v[o + 4] = (float) cl(g * f);
            v[o + 5] = (float) cl(b * f);
        }
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int a = 0; a < la; a++) {
            for (int c = 0; c < lo; c++) {
                for (int k = 0; k < 4; k++) {
                    int o = ((a + (k == 1 || k == 2 ? 1 : 0)) * lado + c + (k > 1 ? 1 : 0)) * 6;
                    buf.addVertex(v[o], v[o + 1], v[o + 2]).setColor(v[o + 3], v[o + 4], v[o + 5], 1f);
                }
            }
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    // The burning tail of the capsule: a cone of light.
    static void cauda(Vec3 p, Vec3 d, double longe, double raio, Vec3 cam, double k) {
        soma();
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Vec3 a = d.cross(v(0, 1, 0)).normalize(), b = d.cross(a);
        int n = 14, m = 20;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                for (int[] c : new int[][] {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}}) {
                    double u = c[0] / (double) n, ph = 2 * Math.PI * c[1] / m;
                    Vec3 no = a.scale(Math.cos(ph)).add(b.scale(Math.sin(ph))), q = p.add(d.scale(1.2 - longe * u)).add(no.scale(raio * (1 - .75 * u))).subtract(cam), vi = q.normalize();
                    vi = vi.subtract(d.scale(vi.dot(d))).normalize();
                    double f = Math.pow(cl(Math.abs(no.dot(vi))), 1.6) * Math.pow(1 - u, 1.4) * k;
                    buf.addVertex((float) q.x, (float) q.y, (float) q.z).setColor((float) cl(f), (float) cl(.5 * f), (float) cl(.14 * f), 1f);
                }
            }
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    static void poeira(List<double[]> po, Vec3 cam, double t, double luz, float[] escura, float[] clara) {
        List<double[]> vivas = new ArrayList<>();
        for (double[] p : po) {
            double q = t - p[7];
            if (q >= 0 && q <= p[8]) {
                double e = (1 - Math.exp(-q * p[10])) / p[10];
                Vec3 c = v(p[0] + p[4] * e, p[1] + p[5] * e + q * .35, p[2] + p[6] * e).subtract(cam);
                double u = q / p[8];
                vivas.add(new double[] {c.lengthSqr(), c.x, c.y, c.z, p[3] * (.35 + .65 * Math.sqrt(cl(u * 1.6)) + .35 * u), u, p[9], p[11]});
            }
        }
        if (vivas.isEmpty()) {
            return;
        }
        Collections.sort(vivas, (a, b) -> Double.compare(b[0], a[0]));
        ShaderInstance sh = FxShaders.nkPo;
        sh.safeGetUniform("uEsc").set(escura[0], escura[1], escura[2]);
        sh.safeGetUniform("uCla").set(clara[0], clara[1], clara[2]);
        sh.safeGetUniform("uLuz").set((float) luz, (float) (luz * .85), (float) (luz * .8));
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(() -> sh);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        for (double[] p : vivas) {
            double raio = p[4], dist = Math.sqrt(p[0]), perto = su((dist - raio * .25) / (raio * .85));
            if (perto <= 0) {
                continue;
            }
            Vec3 f = v(-p[1], -p[2], -p[3]).normalize(), x = v(0, 1, 0).cross(f).normalize(), y = f.cross(x);
            // a little towards the eye, so the ground does not cut it in a straight line
            double pra = Math.min(raio * .6, dist * .4);
            for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
                Vec3 q = v(p[1], p[2], p[3]).add(f.scale(pra)).add(x.scale(c[0] * raio)).add(y.scale(c[1] * raio));
                b.addVertex((float) q.x, (float) q.y, (float) q.z).setUv(c[0], c[1]).setColor((float) p[5], (float) p[6], (float) (p[7] / 2), 1f).setNormal((float) perto, 0, 0);
            }
        }
        MeshData mesh = b.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    // Thin streaks that belong to the world: only under the hole, never on the screen.
    static void chuva(Vec3 cam, double t, double k, double cx, double cz, double raio, double alto, double baixo, int n, double frente) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random q = new Random(5);
        float e = .035f, h = 1.6f, op = (float) (.42 * k);
        for (int i = 0; i < n; i++) {
            double a = r(q) * 6.2832, raioI = raio * Math.sqrt(r(q)), x = cx + Math.cos(a) * raioI, z = cz + Math.sin(a) * raioI, y0 = r(q) * 130, vel = 48 + r(q) * 14;
            double y = alto - (y0 + t * vel) % (alto - baixo), dx = x - cam.x, dz = z - cam.z;
            if (y < frente || dx * dx + dz * dz < (raio > 20 ? 100 : 4)) {
                continue;
            }
            float fx = (float) dx, fy = (float) (y - cam.y), fz = (float) dz;
            float[][] c = {{-e, 0}, {e, 0}, {0, -e}, {0, e}};
            for (int j = 0; j < 4; j += 2) {
                b.addVertex(fx + c[j][0], fy - h, fz + c[j][1]).setColor(.66f, .75f, .82f, op);
                b.addVertex(fx + c[j + 1][0], fy - h, fz + c[j + 1][1]).setColor(.66f, .75f, .82f, op);
                b.addVertex(fx + c[j + 1][0], fy + h, fz + c[j + 1][1]).setColor(.66f, .75f, .82f, op * .3f);
                b.addVertex(fx + c[j][0], fy + h, fz + c[j][1]).setColor(.66f, .75f, .82f, op * .3f);
            }
        }
        MeshData mesh = b.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }
}
