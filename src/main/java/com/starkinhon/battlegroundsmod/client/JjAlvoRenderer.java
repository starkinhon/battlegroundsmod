// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.animal.jjmob.JjAlvo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The heads and eyes of the Jujutsu missions (animal/jjmob/JjAlvo). The head comes out of its hole with its jaw shaking and goes back
// in; the eye sits in the flesh that holds it to the wall, blinks and follows whoever looks at it. Textures: tools/items/jujutsu_itens.py.
public class JjAlvoRenderer extends EntityRenderer<JjAlvo> {
    private static final ResourceLocation HEAD = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/jj/alvo_cabeca.png");
    private static final ResourceLocation EYE = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/jj/alvo_olho.png");
    private static final ResourceLocation HEAD_LIGHT = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/jj/alvo_cabeca_luz.png");
    private static final ResourceLocation EYE_LIGHT = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/jj/alvo_olho_luz.png");
    private final ModelPart head, jaw, neck, ball, flesh, lidUp, lidDown;

    public JjAlvoRenderer(EntityRendererProvider.Context context) {
        super(context);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // y up, the face to +z; 16 to the block
        PartDefinition h = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, 2, -8, 16, 12, 15)
                .texOffs(0, 27).addBox(-7, 14, -7, 14, 2, 13)
                .texOffs(62, 0).addBox(-7, -1, 6.5f, 14, 3, 0.5f)
                .texOffs(0, 62).addBox(-9, 5, -5, 1, 6, 8).texOffs(18, 62).addBox(8, 5, -5, 1, 6, 8), PartPose.offset(0, 4, 0));
        h.addOrReplaceChild("horn1", CubeListBuilder.create().texOffs(100, 40).addBox(-1.5f, 0, -1.5f, 3, 5, 3).texOffs(112, 40).addBox(-1, 5, -1, 2, 3, 2), PartPose.offsetAndRotation(-5, 14, 1, 0.2f, 0, 0.35f));
        h.addOrReplaceChild("horn2", CubeListBuilder.create().texOffs(100, 40).addBox(-1.5f, 0, -1.5f, 3, 4, 3).texOffs(112, 40).addBox(-1, 4, -1, 2, 2, 2), PartPose.offsetAndRotation(5, 14, 0, 0.1f, 0, -0.4f));
        h.addOrReplaceChild("horn3", CubeListBuilder.create().texOffs(100, 40).addBox(-1.5f, 0, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(1, 15, -4, -0.3f, 0, 0.1f));
        root.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 42).addBox(-7.5f, -5, 0, 15, 5, 14)
                .texOffs(62, 4).addBox(-6.5f, 0, 13, 13, 2.5f, 0.5f), PartPose.offset(0, 5, -7));
        root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, 62).addBox(-6, -6, -8, 12, 12, 12), PartPose.offset(0, 7, -5));
        ModelPart baked = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        head = baked.getChild("head");
        jaw = baked.getChild("jaw");
        neck = baked.getChild("neck");

        MeshDefinition em = new MeshDefinition();
        PartDefinition er = em.getRoot();
        CubeDeformation none = CubeDeformation.NONE;
        er.addOrReplaceChild("ball", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -5, -6, 10, 10, 12, none).texOffs(0, 22).addBox(-6, -5, -5, 12, 10, 10, none)
                .texOffs(0, 42).addBox(-5, -6, -5, 10, 12, 10, none), PartPose.ZERO);
        er.addOrReplaceChild("flesh", CubeListBuilder.create().texOffs(44, 0).addBox(-8, -8, -6, 16, 16, 4, none).texOffs(44, 20).addBox(-9.5f, -3, -6, 19, 6, 3, none)
                .texOffs(44, 29).addBox(-3, -10, -6, 6, 20, 3, none).texOffs(62, 29).addBox(5, 5, -6, 5, 6, 2, none).texOffs(76, 29).addBox(-10, -9, -6, 5, 6, 2, none)
                .texOffs(90, 29).addBox(-12, 2, -6, 4, 3, 1.5f, none).texOffs(90, 34).addBox(8, -6, -6, 5, 3, 1.5f, none), PartPose.ZERO);
        er.addOrReplaceChild("lidUp", CubeListBuilder.create().texOffs(0, 64).addBox(-7, 0, -3, 14, 7, 9.8f, none), PartPose.ZERO);
        er.addOrReplaceChild("lidDown", CubeListBuilder.create().texOffs(0, 82).addBox(-7, -7, -3, 14, 7, 9.6f, none), PartPose.ZERO);
        ModelPart e = LayerDefinition.create(em, 128, 128).bakeRoot();
        ball = e.getChild("ball");
        flesh = e.getChild("flesh");
        lidUp = e.getChild("lidUp");
        lidDown = e.getChild("lidDown");
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0, 1);
        return 1 + 2.7f * (x - 1) * (x - 1) * (x - 1) + 1.7f * (x - 1) * (x - 1);
    }

    @Override
    public void render(JjAlvo e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = e.tickCount + partial, since = Mth.lerp(partial, e.sinceO, e.since);
        float burst = e.state() == JjAlvo.HIT ? Mth.clamp(since / JjAlvo.BURST, 0, 1) : 0;
        int overlay = e.state() == JjAlvo.HIT ? OverlayTexture.pack(0.25f, true) : OverlayTexture.NO_OVERLAY;
        light = Math.max(light, LightTexture.pack(6, 6));
        pose.pushPose();
        pose.translate(0, 0.02f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        float squash = 1 + burst * 0.45f, flat = 1 - burst * 0.75f;
        if (e.kind() == JjAlvo.HEAD) {
            float out = e.state() == JjAlvo.LEAVING ? 1 - Mth.clamp(since / JjAlvo.LEAVE, 0, 1) : ease(age / JjAlvo.RISE);
            boolean wall = e.level().getBlockState(e.blockPosition().below()).isAir();
            // out of the ground, or out of the wall behind it
            pose.translate(0, wall ? 0 : -(1 - out) * 1.25f, wall ? -(1 - out) * 1.5f : 0);
            pose.scale(squash / 16f, flat / 16f, squash / 16f);
            head.xRot = -0.16f + Mth.sin(age * 0.45f) * 0.05f;
            head.zRot = Mth.sin(age * 0.31f + e.getId()) * 0.09f;
            jaw.xRot = 0.22f + 0.2f * Math.abs(Mth.sin(age * 0.6f + e.getId()));
            neck.xRot = wall ? 0 : 1.2f;
            VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(HEAD));
            head.render(pose, v, light, overlay);
            jaw.render(pose, v, light, overlay);
            neck.render(pose, v, light, overlay);
            VertexConsumer glow = buffers.getBuffer(RenderType.eyes(HEAD_LIGHT));
            head.render(pose, glow, LightTexture.FULL_BRIGHT, overlay);
        } else {
            pose.translate(0, e.getBbHeight() * 0.5f, 0);
            float beat = 1 + Mth.sin(age * 0.22f) * 0.025f;
            pose.scale(squash * beat / 16f, squash * beat / 16f, flat / 16f);
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ()).yRot(e.getYRot() * Mth.DEG_TO_RAD);
            ball.yRot = (float) Mth.clamp(Math.atan2(cam.x, Math.max(0.2, cam.z)), -0.7, 0.7);
            ball.xRot = (float) Mth.clamp(-Math.atan2(cam.y, Math.max(0.3, Math.hypot(cam.x, cam.z))), -0.5, 0.5);
            float t = (age + e.getId() * 13) % 90;
            float blink = burst > 0 ? 0.6f : t < 8 ? Mth.sin(t / 8 * Mth.PI) : 0;
            lidUp.xRot = Mth.lerp(blink, -0.75f, 0.06f);
            lidDown.xRot = Mth.lerp(blink, 0.8f, -0.06f);
            VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(EYE));
            ball.render(pose, v, light, overlay);
            flesh.render(pose, v, light, overlay);
            lidUp.render(pose, v, light, overlay);
            lidDown.render(pose, v, light, overlay);
            ball.render(pose, buffers.getBuffer(RenderType.eyes(EYE_LIGHT)), LightTexture.FULL_BRIGHT, overlay);
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(JjAlvo e) {
        return e.kind() == JjAlvo.EYE ? EYE : HEAD;
    }
}
