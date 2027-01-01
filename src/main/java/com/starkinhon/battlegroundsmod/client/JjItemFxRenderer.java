// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.item.JjItemFx;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The dome of the Selo da Barreira, the cube of the Reino da Prisão and the Corda Negra (item/JjItemFx), as things that stand in the
// world. Textures: tools/items/jujutsu_itens.py.
public class JjItemFxRenderer extends EntityRenderer<JjItemFx> {
    private static final ResourceLocation DOME = texture("barreira"), CUBE = texture("reino_prisao"), ROPE = texture("corda_negra");

    public JjItemFxRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/jj/" + name + ".png");
    }

    @Override
    public void render(JjItemFx fx, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = fx.tickCount + partial;
        switch (fx.kind()) {
            case JjItemFx.DOME -> dome(fx, age, pose, buffers);
            case JjItemFx.CUBE -> cube(fx, age, partial, pose, buffers, light);
            default -> rope(fx, age, partial, pose, buffers, light);
        }
        super.render(fx, yaw, partial, pose, buffers, light);
    }

    private static void vertex(VertexConsumer v, PoseStack.Pose p, float x, float y, float z, float u, float w, float nx, float ny, float nz, int argb, int light) {
        v.addVertex(p, x, y, z).setColor(argb).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }

    // Half a ball that closes from the ground up, and opens from the top down when its time is over.
    private void dome(JjItemFx fx, float age, PoseStack pose, MultiBufferSource buffers) {
        float close = Mth.clamp(age / 9f, 0, 1), end = Mth.clamp((fx.life() - age) / 8f, 0, 1);
        float top = (1 - (1 - close) * (1 - close)) * Mth.HALF_PI, r = (float) JjItemFx.RADIUS * (1 + 0.04f * (1 - end));
        VertexConsumer v = buffers.getBuffer(RenderType.entityTranslucentEmissive(DOME));
        PoseStack.Pose p = pose.last();
        int rows = 10, cols = 32;
        for (int i = 0; i < rows; i++) {
            float a0 = top * i / rows, a1 = top * (i + 1) / rows;
            for (int j = 0; j < cols; j++) {
                float b0 = Mth.TWO_PI * j / cols, b1 = Mth.TWO_PI * (j + 1) / cols;
                float[][] q = {{a0, b0}, {a0, b1}, {a1, b1}, {a1, b0}};
                for (float[] c : q) {
                    float cy = Mth.sin(c[0]), cr = Mth.cos(c[0]), x = Mth.cos(c[1]) * cr, z = Mth.sin(c[1]) * cr;
                    // brighter by the ground and where it was just closed
                    float edge = close < 1 && c[0] > top * 0.85f ? 1 : 0.5f + 0.35f * (1 - cy) + 0.1f * Mth.sin(age * 0.25f - c[0] * 5);
                    int alpha = (int) (255 * Mth.clamp(edge, 0, 1) * end);
                    vertex(v, p, x * r, cy * r, z * r, c[1] / Mth.TWO_PI * 6 + age * 0.002f, 1.5f - c[0] / Mth.HALF_PI * 1.5f, x, cy, z, alpha << 24 | 0xFFFFFF, LightTexture.FULL_BRIGHT);
                }
            }
        }
    }

    // Four walls, a lid and a floor of flesh that fold shut round him, its eyes open.
    private void cube(JjItemFx fx, float age, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity target = fx.target();
        float side = target == null ? 2 : Math.max(target.getBbWidth() + 0.5f, 1.5f), high = target == null ? 2.2f : target.getBbHeight() + 0.5f;
        if (target != null) {
            Vec3 off = target.getPosition(partial).subtract(fx.getPosition(partial));
            pose.translate(off.x, off.y, off.z);
        }
        float shut = Mth.clamp(age / 7f, 0, 1);
        shut = shut * shut * (3 - 2 * shut);
        float open = 1 - shut + Mth.clamp((age - fx.life() + 5) / 5f, 0, 1);
        float shake = Mth.sin(age * 1.9f) * 0.02f * (age % 30 < 8 ? 1 : 0);
        VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(CUBE));
        int lit = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
        float h = side / 2;
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 90 + shake * 60));
            pose.translate(0, -0.1f, h);
            pose.mulPose(Axis.XP.rotationDegrees(open * 100));
            slab(pose, v, h, high, i % 2 * 0.25f, lit);
            pose.popPose();
        }
        pose.pushPose();
        pose.translate(0, high - 0.1f + open * 1.4f, -h);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        slab(pose, v, h, side, 0.5f, lit);
        pose.popPose();
        pose.pushPose();
        pose.translate(0, 0.02f, -h);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        slab(pose, v, h * (1 - open * 0.3f), side, 0.75f, lit);
        pose.popPose();
    }

    private static void slab(PoseStack pose, VertexConsumer v, float h, float high, float u, int light) {
        PoseStack.Pose p = pose.last();
        float t = 0.1f;
        vertex(v, p, -h, 0, t, u, 1, 0, 0, 1, -1, light);
        vertex(v, p, h, 0, t, u + 0.25f, 1, 0, 0, 1, -1, light);
        vertex(v, p, h, high, t, u + 0.25f, 0, 0, 0, 1, -1, light);
        vertex(v, p, -h, high, t, u, 0, 0, 0, 1, -1, light);
        vertex(v, p, h, 0, 0, 0.75f, 1, 0, 0, -1, -1, light);
        vertex(v, p, -h, 0, 0, 1, 1, 0, 0, -1, -1, light);
        vertex(v, p, -h, high, 0, 1, 0, 0, 0, -1, -1, light);
        vertex(v, p, h, high, 0, 0.75f, 0, 0, 0, -1, -1, light);
    }

    // Three strands twisted round each other, from his hand to who it hit, and two turns round him.
    private void rope(JjItemFx fx, float age, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity owner = fx.owner(), target = fx.target();
        if (owner == null || target == null) {
            return;
        }
        Vec3 o = fx.getPosition(partial), from = owner.getPosition(partial).add(0, owner.getBbHeight() * 0.68, 0)
                .add(owner.getViewVector(partial).cross(new Vec3(0, 1, 0)).normalize().scale(0.35)).subtract(o);
        Vec3 to = target.getPosition(partial).add(0, target.getBbHeight() * 0.55, 0).subtract(o);
        float go = Mth.clamp(age / 4f, 0, 1), slack = Mth.clamp((age - 9) / (fx.life() - 9f), 0, 1);
        int n = 40, turns = 18;
        Vector3f[] line = new Vector3f[n + turns];
        float r = target.getBbWidth() * 0.5f + 0.16f;
        double a0 = Math.atan2(from.z - to.z, from.x - to.x);
        for (int i = 0; i < n; i++) {
            float f = i / (float) (n - 1) * go;
            Vec3 tip = to.add(Math.cos(a0) * r, 0, Math.sin(a0) * r);
            Vec3 m = from.lerp(tip, f);
            double wave = Math.sin(f * 9 - age * 1.1) * 0.35 * (1 - go * 0.8) * f + Math.sin(f * Math.PI) * (-0.9 * slack);
            line[i] = m.add(0, wave, 0).toVector3f();
        }
        for (int i = 0; i < turns; i++) {
            double a = a0 + i * 0.75;
            line[n + i] = go < 1 ? new Vector3f(line[n - 1]) : new Vector3f((float) (to.x + Math.cos(a) * r), (float) (to.y + i * 0.03 - slack * 0.9), (float) (to.z + Math.sin(a) * r));
        }
        VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(ROPE));
        PoseStack.Pose p = pose.last();
        int end = go < 1 ? n : line.length;
        for (int s = 0; s < 3; s++) {
            Vector3f[] ring = null;
            for (int i = 0; i < end; i++) {
                Vector3f dir = new Vector3f(line[Math.min(end - 1, i + 1)]).sub(line[Math.max(0, i - 1)]);
                if (dir.lengthSquared() < 1e-6f) {
                    dir.set(0, 0, 1);
                }
                dir.normalize();
                Vector3f side = new Vector3f(dir).cross(0, 1, 0);
                if (side.lengthSquared() < 1e-4f) {
                    side.set(1, 0, 0);
                }
                side.normalize();
                Vector3f up = new Vector3f(side).cross(dir);
                double tw = i * 0.9 + s * Mth.TWO_PI / 3;
                Vector3f c = new Vector3f(line[i]).add(new Vector3f(side).mul((float) Math.cos(tw) * 0.045f)).add(new Vector3f(up).mul((float) Math.sin(tw) * 0.045f));
                Vector3f[] now = new Vector3f[4];
                for (int k = 0; k < 4; k++) {
                    double a = k * Math.PI / 2;
                    now[k] = new Vector3f(c).add(new Vector3f(side).mul((float) Math.cos(a) * 0.045f)).add(new Vector3f(up).mul((float) Math.sin(a) * 0.045f));
                }
                if (ring != null) {
                    for (int k = 0; k < 4; k++) {
                        Vector3f nrm = new Vector3f(now[k]).sub(c).normalize();
                        int q = (k + 1) % 4;
                        float u0 = (i - 1) * 0.25f, u1 = i * 0.25f, w = k * 0.25f;
                        vertex(v, p, ring[k].x, ring[k].y, ring[k].z, u0, w, nrm.x, nrm.y, nrm.z, -1, light);
                        vertex(v, p, now[k].x, now[k].y, now[k].z, u1, w, nrm.x, nrm.y, nrm.z, -1, light);
                        vertex(v, p, now[q].x, now[q].y, now[q].z, u1, w + 0.25f, nrm.x, nrm.y, nrm.z, -1, light);
                        vertex(v, p, ring[q].x, ring[q].y, ring[q].z, u0, w + 0.25f, nrm.x, nrm.y, nrm.z, -1, light);
                    }
                }
                ring = now;
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(JjItemFx fx) {
        return DOME;
    }
}
