// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.client.fx.NightSight;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

// How strong Night Vision is for the local player, with dark sight on (client/fx/NightSight). Without a real Night
// Vision the game would read a missing effect here, so the answer comes first; with one, the brighter value counts.
@Mixin(GameRenderer.class)
public abstract class NightSightScaleMixin {
    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void soulsbattlegrounds$ownScale(LivingEntity entity, float partialTick, CallbackInfoReturnable<Float> cir) {
        float ours = NightSight.scaleFor(entity, partialTick);
        if (ours >= 0f && !entity.hasEffect(MobEffects.NIGHT_VISION)) {
            cir.setReturnValue(ours);
        }
    }

    @Inject(method = "getNightVisionScale", at = @At("RETURN"), cancellable = true)
    private static void soulsbattlegrounds$brighter(LivingEntity entity, float partialTick, CallbackInfoReturnable<Float> cir) {
        float ours = NightSight.scaleFor(entity, partialTick);
        if (ours > cir.getReturnValueF()) {
            cir.setReturnValue(ours);
        }
    }
}
