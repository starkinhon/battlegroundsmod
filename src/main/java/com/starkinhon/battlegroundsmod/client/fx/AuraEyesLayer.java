// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

// Draws nothing: tells the aura (and NrFx's glowing eyes) where the eyes are this frame, from the head as it is really posed (players and bosses).
public class AuraEyesLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public AuraEyesLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        Aura.recordEyes(entity, poseStack, getParentModel().head, partialTick);
        // the Naruto kit's glowing eyes (Sage, Sharingan, Ino) follow the posed head too
        NrFx.recordEyes(entity, poseStack, getParentModel().head);
        // Madara's Mangekyo in the skin's own eyes, and the shapes the Izanami leaves behind
        com.starkinhon.battlegroundsmod.client.fx.ult.Olhos.corpo(entity, poseStack, getParentModel());
        // the Sage Mode's, painted on the face
        com.starkinhon.battlegroundsmod.client.fx.ult.NarutoCorpo.olhos(entity, poseStack, getParentModel(), buffer, packedLight);
    }
}
