// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.boss.GilgameshEntity;
import com.starkinhon.battlegroundsmod.client.outfit.ArmaduraLayer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

// Gilgamesh in his gold armour, that breaks with the damage (client/outfit/ArmaduraLayer).
public class GilgameshRenderer extends SoulBossRenderer<GilgameshEntity> {
    public GilgameshRenderer(EntityRendererProvider.Context context) {
        super(context, "gilgamesh", true);
        addLayer(new ArmaduraLayer<>(this, true));
    }

    @Override
    public void render(GilgameshEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        ArmaduraLayer.skin(getModel(), entity);
        super.render(entity, yaw, partial, pose, buffers, light);
    }
}
