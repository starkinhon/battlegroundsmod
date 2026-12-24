// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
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

// Pain's Asura Path on his back: a plate, four jointed mechanical arms whose forearms split open on the missiles inside, and
// the saw tail that arches over his head (as the Asura Path's body has them). A block model with its own texture
// (tools/pain/lancador.py) hung on the body's bone, so it leans, crouches, turns and takes the light with him.
public final class PainLauncher<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/pain_lancador.png");
    static final int ARMS = 4;
    private static final int TAIL = 12;
    // entity id -> where the missiles leave each arm (world; 0 and 1 the upper left and right, 2 and 3 the lower), as last drawn
    private static final Map<Integer, Vec3[]> MOUTHS = new HashMap<>();
    private static ModelPart model, missile;

    public PainLauncher(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public static void clear() {
        MOUTHS.clear();
    }

    // Where a missile comes out of this one's arm, or null when it is not being drawn.
    static Vec3 mouth(int entityId, int arm) {
        Vec3[] m = MOUTHS.get(entityId);
        return m == null ? null : m[arm];
    }

    static void gone(int entityId) {
        MOUTHS.remove(entityId);
    }

    // A missile standing on its nozzle, nose up (-y): the same one in the forearm and in the air.
    private static CubeListBuilder shot() {
        return CubeListBuilder.create().texOffs(14, 12).addBox(-1, -5, -1, 2, 5, 2).texOffs(24, 26).addBox(-1, -6, -1, 2, 1, 2).texOffs(34, 26)
                .addBox(-0.5f, -8, -0.5f, 1, 2, 1).texOffs(24, 30).addBox(-1, -0.4f, -1, 2, 1, 2, new CubeDeformation(-0.2f));
    }

    // One in flight at pos (from the camera), nose along dir, size times the one in the arm, its fins open by fins (0..1),
    // turned by spin round itself.
    static void missile(PoseStack poseStack, MultiBufferSource buffer, int light, Vec3 pos, Vec3 dir, float size, float fins, float spin) {
        if (missile == null) {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("body", shot(), PartPose.ZERO);
            for (int k = 0; k < 2; k++) {
                root.addOrReplaceChild("fin" + k, CubeListBuilder.create().texOffs(34, 30).addBox(-3, -3, 0, 6, 3, 0), PartPose.rotation(0, k * Mth.HALF_PI, 0));
            }
            missile = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        }
        for (int k = 0; k < 2; k++) {
            missile.getChild("fin" + k).xScale = 0.3f + 0.7f * fins;
        }
        poseStack.pushPose();
        poseStack.translate(pos.x, pos.y, pos.z);
        poseStack.mulPose(new Quaternionf().rotationTo(new Vector3f(0, -1, 0), dir.toVector3f()));
        poseStack.mulPose(Axis.YP.rotation(spin));
        // the arm's own scale, and a player's
        float s = size * 0.8f * 0.9375f;
        poseStack.scale(s, s, s);
        poseStack.translate(0, 0.25, 0);
        missile.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static ModelPart model() {
        if (model == null) {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 0.5f, 2.3f, 8, 10, 2).texOffs(20, 0).addBox(-1.5f, 1, 4.2f, 3, 9, 1),
                    PartPose.ZERO);
            for (int i = 0; i < ARMS; i++) {
                PartDefinition arm = root.addOrReplaceChild("arm" + i, CubeListBuilder.create().texOffs(28, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3).texOffs(40, 0)
                        .addBox(-1.5f, -8, -1.5f, 3, 7, 3, new CubeDeformation(-0.25f)), PartPose.offset(i % 2 == 0 ? 3.2f : -3.2f, i < 2 ? 1.8f : 6.8f, 4.6f));
                PartDefinition fore = arm.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(28, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3).texOffs(38, 12)
                        .addBox(-2.5f, -3, -2, 5, 2, 4)
                        // the bar the hand hangs from while the forearm is open
                        .texOffs(20, 0).addBox(-1.5f, -11.3f, 1.3f, 3, 9, 1, new CubeDeformation(-0.3f)), PartPose.offset(0, -8.5f, 0));
                for (int k = 0; k < 2; k++) {
                    float s = k == 0 ? 1 : -1;
                    fore.addOrReplaceChild("half" + k, CubeListBuilder.create().texOffs(0, 12).mirror(k == 1).addBox(k == 0 ? -3 : 0, -8, -2, 3, 8, 4), PartPose.offset(3 * s, -3, 0));
                    fore.addOrReplaceChild("shot" + k, shot(), PartPose.offset(1.15f * s, -3, 0));
                }
                CubeListBuilder hand = CubeListBuilder.create().texOffs(22, 12).addBox(-1.5f, -3, -3.5f, 3, 3, 3);
                for (int k = 0; k < 3; k++) {
                    hand.texOffs(34, 12).addBox(-1.5f + k, -4.8f, -3.3f + (k == 1 ? 0.3f : 0), 1, 2, 1, new CubeDeformation(-0.08f));
                }
                hand.texOffs(34, 12).addBox(-0.5f, -4.4f, -1.4f, 1, 2, 1);
                fore.addOrReplaceChild("hand", hand, PartPose.offset(0, -11, 2));
            }
            // the tail, joint after joint, a saw tooth on the outside of each
            PartDefinition joint = root;
            for (int k = 0; k < TAIL; k++) {
                CubeListBuilder link = CubeListBuilder.create().texOffs(0, 26).addBox(-1, -4, -1, 2, 4, 2, new CubeDeformation(0.1f - 0.03f * k));
                if (k == TAIL - 1) {
                    link.texOffs(14, 26).addBox(-0.5f, -10, -1.5f, 1, 7, 3);
                }
                joint = joint.addOrReplaceChild("tail", link, k == 0 ? PartPose.offset(0, 9.3f, 4) : PartPose.offset(0, -4, 0));
                joint.addOrReplaceChild("tooth", CubeListBuilder.create().texOffs(8, 26).addBox(-0.5f, -1, -1, 1, 2, 2), PartPose.offsetAndRotation(0, -2, 1.3f, Mth.PI / 4, 0, 0));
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
        float out = a[0], open = a[1];
        ModelPart root = model();
        poseStack.pushPose();
        parent.body.translateAndRotate(poseStack);
        // it grows out of his back while the arms unfold
        float grow = Mth.clamp(out * 3, 0.01f, 1);
        poseStack.translate(0, 0.35 * (1 - grow), 0.13 * (1 - grow));
        poseStack.scale(grow, grow, grow);
        Vec3[] mouths = new Vec3[ARMS];
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (int i = 0; i < ARMS; i++) {
            float s = i % 2 == 0 ? 1 : -1, kick = a[2 + i], idle = 0.04f * Mth.sin(ageInTicks * 0.13f + i * 1.7f);
            boolean up = i < 2;
            ModelPart arm = root.getChild("arm" + i), fore = arm.getChild("fore"), hand = fore.getChild("hand");
            arm.zRot = s * (Mth.lerp(out, 0.2f, up ? 0.95f : 1.7f) + idle);
            arm.xRot = Mth.lerp(out, 0, up ? -0.3f : -0.15f) - 0.15f * kick;
            fore.zRot = -s * Mth.lerp(out, 0.1f, up ? 0.8f : 1.2f);
            fore.xRot = Mth.lerp(out, -2.6f, up ? 0.5f : 0.7f) - 0.3f * kick + idle;
            fore.xScale = fore.yScale = fore.zScale = 0.8f;
            for (int k = 0; k < 2; k++) {
                fore.getChild("half" + k).zRot = (k == 0 ? 1 : -1) * 0.6f * open;
                fore.getChild("shot" + k).visible = k >= a[2 + ARMS + i];
            }
            hand.xRot = -2.5f * open;
            poseStack.pushPose();
            arm.translateAndRotate(poseStack);
            fore.translateAndRotate(poseStack);
            Vector3f m = poseStack.last().pose().transformPosition(new Vector3f(0, -7 / 16f, 0));
            poseStack.popPose();
            mouths[i] = camera.add(m.x, m.y, m.z);
        }
        // the tail unrolls from a small coil behind him (at full size it swept across his face)
        ModelPart coil = root.getChild("tail");
        coil.xScale = coil.yScale = coil.zScale = Mth.clamp(out, 0.01f, 1);
        ModelPart joint = root;
        for (int k = 0; k < TAIL; k++) {
            joint = joint.getChild("tail");
            joint.xRot = (k == 0 ? -1.2f : Mth.lerp(out, 1.1f, 0.3f)) + 0.03f * Mth.sin(ageInTicks * 0.16f - k * 0.6f);
            joint.zRot = 0.03f * Mth.sin(ageInTicks * 0.11f - k * 0.5f);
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
