// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Pain's Human Path (preview SCENES.humano, ghostOf): the soul torn out of a body, which is that body's own model with its
// own skin, blue and see-through, arms thrown up, sliding out of it. PnFx touches it every frame while the soul is pulled.
public final class PainSoul<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private record Pull(Vec3 off, float k, double time) {
    }

    private static final Map<Integer, Pull> ON = new HashMap<>();
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public PainSoul(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    // off: where it is from the body (world, blocks); k: how far out, 0..1.
    static void touch(int entityId, Vec3 off, float k, double time) {
        ON.put(entityId, new Pull(off, k, time));
    }

    static void off(int entityId) {
        ON.remove(entityId);
    }

    public static void clear() {
        ON.clear();
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        Pull h = ON.get(entity.getId());
        if (h == null || IrisCompat.inShadowPass()) {
            return;
        }
        double now = entity.level().getGameTime() + partialTick;
        if (now - h.time() > 2 || now < h.time() - 40) {
            ON.remove(entity.getId());
            return;
        }
        // the world offset into the model's space (the renderer turned it by 180 - body yaw, then flipped x and y)
        float yaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float th = -(180 - yaw) * Mth.DEG_TO_RAD;
        double cs = Math.cos(th), sn = Math.sin(th);
        double mx = h.off().x * cs + h.off().z * sn, mz = -h.off().x * sn + h.off().z * cs;
        float k = 1 / Math.max(0.1f, entity.getScale());
        M model = getParentModel();
        ModelPart[] parts = model instanceof PlayerModel<?> p ? new ModelPart[] {p.head, p.hat, p.rightArm, p.leftArm, p.rightSleeve, p.leftSleeve}
                : model instanceof HumanoidModel<?> p ? new ModelPart[] {p.head, p.hat, p.rightArm, p.leftArm} : new ModelPart[0];
        PartPose[] was = new PartPose[parts.length];
        for (int i = 0; i < parts.length; i++) {
            was[i] = parts[i].storePose();
            boolean head = i < 2, right = i % 2 == 0;
            parts[i].xRot = Mth.lerp(h.k(), parts[i].xRot, head ? -0.5f : -2.7f);
            parts[i].zRot = Mth.lerp(h.k(), parts[i].zRot, head ? 0 : right ? 0.45f : -0.45f);
        }
        poseStack.pushPose();
        poseStack.translate(-mx * k, -h.off().y * k, mz * k);
        // round the waist (the model's y grows downward, the waist at 12 px): it leans the way it goes and swells a little
        poseStack.translate(0, 0.75, 0);
        poseStack.mulPose(Axis.ZP.rotation((float) Mth.clamp(-mx, -1, 1) * 0.35f * h.k()));
        float sc = 1.03f + 0.17f * h.k();
        poseStack.scale(sc, sc, sc);
        poseStack.translate(0, -0.75, 0);
        float a = Math.min(1, h.k() * 8 + 0.2f) * (0.92f + 0.08f * Mth.sin((float) now * 1.5f));
        // its own skin, faint
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(entity))), 0xF000F0,
                OverlayTexture.NO_OVERLAY, Math.round(a * 95) << 24 | 0xBFDCFF);
        // and over it a body of pale blue light (added on, like the preview's: 0x9CC6FF at 0.4)
        // (without the skin's second layer: twice the light there washed the head out)
        ModelPart[] outer = model instanceof PlayerModel<?> p ? new ModelPart[] {p.hat, p.jacket, p.rightSleeve, p.leftSleeve, p.rightPants, p.leftPants}
                : model instanceof HumanoidModel<?> p ? new ModelPart[] {p.hat} : new ModelPart[0];
        boolean[] shown = new boolean[outer.length];
        for (int i = 0; i < outer.length; i++) {
            shown[i] = outer[i].visible;
            outer[i].visible = false;
        }
        int r = Math.round(a * 62), g = Math.round(a * 79), b = Math.round(a * 102);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(WHITE)), 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFF000000 | r << 16 | g << 8 | b);
        poseStack.popPose();
        for (int i = 0; i < outer.length; i++) {
            outer[i].visible = shown[i];
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i].loadPose(was[i]);
        }
    }
}
