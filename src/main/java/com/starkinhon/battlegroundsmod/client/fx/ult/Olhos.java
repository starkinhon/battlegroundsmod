// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The pieces of Madara's two eye techniques (forja/madara-remake/site/golpes/olhos.js): the Mangekyo drawn into the skin's own
// eye pixels, the carved tomoe, the ribbon of ink, and the red shape somebody leaves where they were (Izanami).
public final class Olhos {
    // a head, or a body, drawn longer ago than this is not where its owner is now
    private static final long VALE = 120_000_000L;

    private record Cabeca(long em, Matrix4f m, Vec3 cam, Matrix4f mao, Matrix4f peD, Matrix4f peE, Matrix4f maoE, boolean olhos, Matrix4f tronco, Matrix4f espada) {
        Matrix4f qual(int q) {
            return q == MAO ? mao : q == PE_D ? peD : q == PE_E ? peE : maoE;
        }
    }

    // which limb (membro)
    static final int MAO = 0, PE_D = 1, PE_E = 2, MAO_E = 3;

    private static final Map<Integer, Cabeca> CABECAS = new HashMap<>();
    private static final Map<Integer, Long> QUEREM = new HashMap<>();
    private static final Map<Integer, Long> OLHAM = new HashMap<>();
    private static final Map<Integer, List<Eco>> ECOS = new HashMap<>();
    private static Mesh quadro, tomoe;

    private Olhos() {
    }

    // ---------- where the head really is this frame ----------

    static void quer(int id) {
        QUEREM.put(id, System.nanoTime());
        OLHAM.put(id, System.nanoTime());
    }

    // Only where the hands and feet are: the eyes are left as they were.
    static void querCorpo(int id) {
        QUEREM.put(id, System.nanoTime());
    }

    private static Matrix4f naMao;

    // Miwa's sword is being drawn in somebody's hand, right before that body comes to corpo.
    public static void espada(Matrix4f m) {
        naMao = QUEREM.isEmpty() ? null : new Matrix4f(m);
    }

    // A body is being drawn (AuraEyesLayer), with its model as it is posed.
    public static void corpo(LivingEntity e, PoseStack pose, HumanoidModel<?> modelo) {
        // (what is in the hand is drawn before this)
        Matrix4f espada = naMao;
        naMao = null;
        Long pediu = QUEREM.get(e.getId());
        List<Eco> ecos = ECOS.isEmpty() ? null : ECOS.get(e.getId());
        if (pediu == null && ecos == null || e.isInvisible()) {
            return;
        }
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        pose.pushPose();
        modelo.head.translateAndRotate(pose);
        Matrix4f m = new Matrix4f(pose.last().pose());
        pose.popPose();
        Vector3f o = m.transformPosition(new Vector3f(0, -.25f, 0));
        // the same body is drawn in the inventory and in a shader's shadow pass too: only the one really in the world counts
        if (cam.add(o.x, o.y, o.z).distanceToSqr(e.getEyePosition(UltCena.parcial())) > 2.2) {
            return;
        }
        if (pediu != null) {
            if (System.nanoTime() - pediu > 1_000_000_000L) {
                QUEREM.remove(e.getId());
                CABECAS.remove(e.getId());
                OLHAM.remove(e.getId());
            } else {
                CABECAS.put(e.getId(), new Cabeca(System.nanoTime(), m, cam, parte(pose, modelo.rightArm), parte(pose, modelo.rightLeg), parte(pose, modelo.leftLeg), parte(pose, modelo.leftArm), OLHAM.getOrDefault(e.getId(), 0L) > System.nanoTime() - 1_000_000_000L, parte(pose, modelo.body), espada));
            }
        }
        if (ecos != null) {
            ECOS.remove(e.getId());
            Molde molde = new Molde();
            modelo.renderToBuffer(pose, molde, 0, OverlayTexture.NO_OVERLAY);
            ecos.forEach(x -> x.pronto(molde, cam));
        }
    }

    private static Matrix4f parte(PoseStack pose, net.minecraft.client.model.geom.ModelPart p) {
        pose.pushPose();
        p.translateAndRotate(pose);
        Matrix4f m = new Matrix4f(pose.last().pose());
        pose.popPose();
        return m;
    }

    // A point of the right hand or of a foot in this act's place, as the body was drawn this frame: pixels of that limb, y down
    // from the shoulder or the hip. null = it is not being drawn (ask for it with querCorpo).
    static Vector3f membro(UltAto a, int id, int qual, float x, float y, float z) {
        Cabeca c = CABECAS.get(id);
        if (c == null || System.nanoTime() - c.em() > VALE) {
            return null;
        }
        return c.qual(qual).transformPosition(new Vector3f(x / 16, y / 16, z / 16)).add(a.rel(c.cam()));
    }

    // The whole place of a limb, for what is held in it: blocks of the model, y down. null = it is not being drawn.
    static Matrix4f membro(UltAto a, int id, int qual) {
        Cabeca c = CABECAS.get(id);
        return c == null || System.nanoTime() - c.em() > VALE ? null : new Matrix4f().translation(a.rel(c.cam())).mul(c.qual(qual));
    }

    // The chest's own frame in this act's place (blocks, from the neck, y down, z to the back), or null when it is not being drawn.
    static Matrix4f tronco(UltAto a, int id) {
        Cabeca c = CABECAS.get(id);
        return c == null || System.nanoTime() - c.em() > VALE ? null : new Matrix4f().translation(a.rel(c.cam())).mul(c.tronco());
    }

    // The frame of Miwa's sword in this one's hand, or null when there is none to be seen.
    static Matrix4f espada(UltAto a, int id) {
        Cabeca c = CABECAS.get(id);
        return c == null || c.espada() == null || System.nanoTime() - c.em() > VALE ? null : new Matrix4f().translation(a.rel(c.cam())).mul(c.espada());
    }

    // Is this one's Mangekyo being drawn? (the glow the aura puts on the eyes would wash it out)
    public static boolean tem(int id) {
        Cabeca c = CABECAS.get(id);
        return c != null && c.olhos() && System.nanoTime() - c.em() < VALE;
    }

    // The middle of the eyes, in the world, or null when it is not being drawn (FaceCutscene).
    public static Vec3 meio(int id) {
        if (!tem(id)) {
            return null;
        }
        Cabeca c = CABECAS.get(id);
        Vector3f o = c.m().transformPosition(new Vector3f(0, -.11f, -.25f));
        return c.cam().add(o.x, o.y, o.z);
    }

    // The face's own frame in this act's place: pixels, x to the side the skin's columns grow, y up from the neck, z out.
    static Matrix4f rosto(UltAto a, int id) {
        Cabeca c = CABECAS.get(id);
        if (c == null || System.nanoTime() - c.em() > VALE) {
            return null;
        }
        Vector3f v = a.rel(c.cam());
        return new Matrix4f().translation(v).mul(c.m()).scale(1 / 16f, -1 / 16f, -1 / 16f);
    }

    // aceso: how lit; giro: how far it has turned; abre: the lids (1 = open).
    static void desenha(UltAto a, int id, float aceso, float giro, float abre) {
        quer(id);
        Matrix4f m = aceso <= .002f || a.entidade() == null ? null : rosto(a, id);
        if (m == null) {
            return;
        }
        if (quadro == null) {
            quadro = UltGl.quad();
        }
        UltGl.texture("uSkin", pele(a.entidade()));
        for (int s = 1; s >= -1; s -= 2) {
            a.desenha("madara_olho", quadro, 0, UltGl.PUXA, new Vals().mat("modelMatrix", m).set("uOl", aceso, giro * s, abre, s));
        }
    }

    @SuppressWarnings("unchecked")
    static int pele(net.minecraft.world.entity.Entity e) {
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation r = ((EntityRenderer<net.minecraft.world.entity.Entity>) mc.getEntityRenderDispatcher().getRenderer(e)).getTextureLocation(e);
        return mc.getTextureManager().getTexture(r).getId();
    }

    // ---------- tomoe: round head, body that thins and curls ----------

    private static float[] meio(double u) {
        double a = -.5 + 2.7 * Math.pow(u, 1.12), r = .56 + .34 * u;
        return new float[] {(float) (Math.cos(a) * r - .3), (float) (Math.sin(a) * r - .32)};
    }

    static Mesh tomoe() {
        if (tomoe != null) {
            return tomoe;
        }
        int nu = 48, nv = 18, n = (nu + 1) * (nv + 1), o = 0, q = 0;
        float[] p = new float[n * 3], nn = new float[n * 3], uu = new float[n * 3];
        int[] ix = new int[nu * nv * 6];
        for (int i = 0; i <= nu; i++) {
            double u = i / (double) nu, k = (u - .24) / .76;
            double r = u < .24 ? .47 * Math.sqrt(Math.max(0, 1 - Math.pow(1 - u / .24, 2))) : .47 * Math.pow(Math.max(0, 1 - k), .92) * (1 - .22 * Math.sin(k * 3.14));
            float[] a = meio(u), b = meio(Math.min(1, u + .01)), c = meio(Math.max(0, u - .01));
            double tx = b[0] - c[0], ty = b[1] - c[1], l = Math.hypot(tx, ty);
            tx /= l;
            ty /= l;
            for (int j = 0; j <= nv; j++, o += 3) {
                double f = j / (double) nv * 6.28318, co = Math.cos(f), si = Math.sin(f);
                p[o] = (float) (a[0] - ty * co * r);
                p[o + 1] = (float) (a[1] + tx * co * r);
                p[o + 2] = (float) (si * r * .62);
                Vector3f v = new Vector3f((float) (-ty * co), (float) (tx * co), (float) (si / .62)).normalize();
                nn[o] = v.x;
                nn[o + 1] = v.y;
                nn[o + 2] = v.z;
                uu[o] = (float) u;
                uu[o + 1] = (float) f;
                uu[o + 2] = (float) r;
                if (i < nu && j < nv) {
                    int d = i * (nv + 1) + j;
                    for (int x : new int[] {d, d + nv + 1, d + 1, d + 1, d + nv + 1, d + nv + 2}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return tomoe = new Mesh(ix).data(0, 3, p).data(1, 3, nn).data(3, 3, uu);
    }

    // ---------- a ribbon of ink along a path ----------

    static final class Fita {
        private static final int NT = 56, NC = 8;
        private final float sem;
        private final float[] p = new float[(NT + 1) * NC * 3], c = new float[(NT + 1) * NC * 4];
        private Mesh m;

        Fita(float sem) {
            this.sem = sem;
        }

        // The path from its tail (0) to its head (NT), and how thick it is at each point.
        void desenha(UltAto a, IntFunction<Vector3f> caminho, java.util.function.DoubleUnaryOperator grossura, float calor, float some) {
            if (some >= 1) {
                return;
            }
            if (m == null) {
                float[] uv = new float[(NT + 1) * NC * 2];
                int[] ix = new int[NT * (NC - 1) * 6];
                int q = 0;
                for (int i = 0; i <= NT; i++) {
                    for (int j = 0; j < NC; j++) {
                        uv[(i * NC + j) * 2] = i / (float) NT;
                        uv[(i * NC + j) * 2 + 1] = j / (float) (NC - 1);
                        if (i < NT && j < NC - 1) {
                            int d = i * NC + j;
                            for (int x : new int[] {d, d + NC, d + 1, d + 1, d + NC, d + NC + 1}) {
                                ix[q++] = x;
                            }
                        }
                    }
                }
                m = new Mesh(ix).data(0, 3, p).data(2, 2, uv).data(4, 4, c);
            }
            Vector3f[] l = new Vector3f[NT + 1];
            for (int i = 0; i <= NT; i++) {
                l[i] = caminho.apply(i);
            }
            for (int i = 0; i <= NT; i++) {
                Vector3f t = new Vector3f(l[Math.min(NT, i + 1)]).sub(l[Math.max(0, i - 1)]);
                float g = (float) grossura.applyAsDouble(i / (double) NT);
                for (int j = 0; j < NC; j++) {
                    int k = i * NC + j;
                    p[k * 3] = l[i].x;
                    p[k * 3 + 1] = l[i].y;
                    p[k * 3 + 2] = l[i].z;
                    c[k * 4] = t.x;
                    c[k * 4 + 1] = t.y;
                    c[k * 4 + 2] = t.z;
                    c[k * 4 + 3] = g;
                }
            }
            m.change(0, p.length);
            m.change(4, c.length);
            a.desenha("madara_fita", m, 0, UltGl.SOLIDA, new Vals().set("uFi", sem, calor, some, 0));
        }

        static float u(int i) {
            return i / (float) NT;
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the shape somebody leaves where they were ----------

    // Takes the corners of a body as the game sends them.
    private static final class Molde implements VertexConsumer {
        final List<float[]> l = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            l.add(new float[] {x, y, z, 0, 1, 0});
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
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
            float[] v = l.get(l.size() - 1);
            v[3] = x;
            v[4] = y;
            v[5] = z;
            return this;
        }
    }

    static final class Eco {
        // the tick of the recording it was taken at
        final int tick;
        private final Vec3 onde;
        private final float sem;
        private Molde molde;
        private Vec3 cam;
        private Mesh m;

        Eco(int tick, float sem, Vec3 onde) {
            this.onde = onde;
            this.tick = tick;
            this.sem = sem;
        }

        private void pronto(Molde molde, Vec3 cam) {
            this.molde = molde;
            this.cam = cam;
        }

        // vem: how much of it has shown up (0 to 1); vai: how much has been eaten
        void desenha(UltAto a, float vem, float vai) {
            if (molde == null || vem <= 0 || vai >= 1 || molde.l.size() < 4) {
                return;
            }
            if (m == null) {
                int n = molde.l.size() / 4 * 4;
                float[] p = new float[n * 3], q = new float[n * 3];
                int[] ix = new int[n / 4 * 6];
                for (int i = 0; i < n; i++) {
                    System.arraycopy(molde.l.get(i), 0, p, i * 3, 3);
                    System.arraycopy(molde.l.get(i), 3, q, i * 3, 3);
                }
                for (int i = 0; i < n / 4; i++) {
                    int[] f = {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3};
                    System.arraycopy(f, 0, ix, i * 6, 6);
                }
                m = new Mesh(ix).data(0, 3, p).data(1, 3, q);
            }
            a.desenha("madara_eco", m, 0, UltGl.SOLIDA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(cam))).set("uEc", sem, vai, vem));
        }

        boolean perto(Vec3 p, double d) {
            return onde.distanceToSqr(p) < d * d;
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // One of this body the next time it is drawn.
    static Eco eco(int id, int tick, Vec3 onde) {
        Eco e = new Eco(tick, 1 + tick % 17, onde);
        ECOS.computeIfAbsent(id, k -> new ArrayList<>()).add(e);
        return e;
    }

    static void limpa() {
        QUEREM.clear();
        OLHAM.clear();
        CABECAS.clear();
        naMao = null;
        ECOS.clear();
    }
}
