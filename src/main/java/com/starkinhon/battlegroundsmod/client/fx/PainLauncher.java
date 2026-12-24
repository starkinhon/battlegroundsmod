// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The missile launcher of Pain's Asura Path: a plate on his back, two jointed arms and a launcher of four tubes on each. A
// block model with its own texture (tools/pain/lancador.py) hung on the body's bone, so it leans, crouches, turns and takes
// the light with him (it was loose tubes drawn in the world, floating behind him).
public final class PainLauncher<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/pain_lancador.png");
    private static final float FOLD = 2.7f, PITCH = -0.75f;
    // entity id -> the mouths of its launchers (world), left then right, as last drawn
    private static final Map<Integer, Vec3[]> MOUTHS = new HashMap<>();
    private static ModelPart model;

    public PainLauncher(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public static void clear() {
        MOUTHS.clear();
    }

    // Where a missile comes out of this one's launcher, or null when it is not being drawn.
    static Vec3 mouth(int entityId, int side) {
        Vec3[] m = MOUTHS.get(entityId);
        return m == null ? null : m[side];
    }

    static void gone(int entityId) {
        MOUTHS.remove(entityId);
    }

    private static ModelPart model() {
        if (model == null) {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 0.5f, 2.3f, 8, 10, 2).texOffs(20, 0).addBox(-1.5f, 1, 4.2f, 3, 9, 1)
                    .texOffs(28, 0).addBox(-3.7f, 4, 3.8f, 2, 6, 2).texOffs(28, 0).addBox(1.7f, 4, 3.8f, 2, 6, 2), PartPose.ZERO);
            for (int i = 0; i < 2; i++) {
                PartDefinition arm = root.addOrReplaceChild("arm" + i, CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3).texOffs(0, 12)
                        .addBox(-1, -10, -1, 2, 9, 2).texOffs(8, 12).addBox(-0.5f, -8.5f, 0.9f, 1, 6, 1), PartPose.offset(i == 0 ? 3.2f : -3.2f, 2.2f, 4.6f));
                PartDefinition fore = arm.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3).texOffs(12, 12)
                        .addBox(-1.5f, -7.5f, -1.5f, 3, 7, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f)), PartPose.offset(0, -10, 0));
                PartDefinition pod = fore.addOrReplaceChild("pod", CubeListBuilder.create().texOffs(0, 24).addBox(-3, -5, -5, 6, 6, 10).texOffs(32, 24)
                        .addBox(-3.5f, -5.5f, -6, 7, 7, 1).texOffs(40, 32).addBox(-2, -4, 5, 4, 4, 1), PartPose.offset(0, -8, 0));
                for (int k = 0; k < 4; k++) {
                    pod.addOrReplaceChild("shot" + k, CubeListBuilder.create().texOffs(32, 32).addBox(-1, -1, -1, 2, 2, 2,
                            new net.minecraft.client.model.geom.builders.CubeDeformation(-0.15f)), PartPose.offset(k % 2 == 0 ? -1.5f : 1.5f, k < 2 ? -3.5f : -0.5f, -6));
                }
            }
            model = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        }
        return model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick,
            float ageInTicks, float netHeadYaw, float headPitch) {
        float[] a = PnFx.launcher(entity.getId());
        if (a == null || entity.isInvisible() || !(getParentModel() instanceof HumanoidModel<?> parent)) {
            return;
        }
        float out = a[0], in = Math.min(1, out);
        ModelPart root = model();
        poseStack.pushPose();
        parent.body.translateAndRotate(poseStack);
        // it grows out of his back while the arms unfold
        float grow = Mth.clamp(out * 3, 0.01f, 1);
        poseStack.translate(0, 0.35 * (1 - grow), 0.13 * (1 - grow));
        poseStack.scale(grow, grow, grow);
        Vec3[] mouths = new Vec3[2];
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1, kick = a[1 + i];
            ModelPart arm = root.getChild("arm" + i), fore = arm.getChild("fore"), pod = fore.getChild("pod");
            arm.zRot = s * Mth.lerp(out, 0.15f, 0.95f);
            arm.xRot = Mth.lerp(out, 0, -0.25f) - 0.12f * kick;
            fore.zRot = -s * Mth.lerp(out, 0.1f, 0.95f);
            fore.xRot = Mth.lerp(in, -FOLD, 0.3f) - 0.1f * kick;
            pod.xRot = Mth.lerp(in, 1.2f, PITCH) - 0.18f * kick;
            pod.z = 1.8f * kick;
            for (int k = 0; k < 4; k++) {
                pod.getChild("shot" + k).visible = k >= a[3 + i];
            }
            poseStack.pushPose();
            arm.translateAndRotate(poseStack);
            fore.translateAndRotate(poseStack);
            pod.translateAndRotate(poseStack);
            Vector3f m = poseStack.last().pose().transformPosition(new Vector3f(0, -2 / 16f, -7 / 16f));
            poseStack.popPose();
            mouths[i] = camera.add(m.x, m.y, m.z);
        }
        // not from a menu's drawing of him or the shadow pass, where the numbers are not places in the world
        if (!IrisCompat.inShadowPass() && mouths[0].distanceToSqr(entity.getPosition(partialTick)) < 25 * entity.getScale() * entity.getScale()) {
            MOUTHS.put(entity.getId(), mouths);
        }
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(poseStack, vc, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
