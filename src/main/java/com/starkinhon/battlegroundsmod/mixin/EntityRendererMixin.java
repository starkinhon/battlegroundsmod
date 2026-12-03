// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;

// Itadori's domain is up above the build height, where the light is 0: every entity there (thrown items, arrows, name
// tags) was drawn black (Stark 2026-11-28). Inside it they get full light, as the people redrawn over the station do.
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "getPackedLightCoords", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$itadoriDomainLight(Entity entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        if (ItadoriDomainScene.litAt(entity.getX(), entity.getY(), entity.getZ())) {
            cir.setReturnValue(LightTexture.FULL_BRIGHT);
        }
    }
}
