// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.starkinhon.battlegroundsmod.client.fx.NightSight;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

// Dark sight (client/fx/NightSight): the lightmap lights the world up as if the player had Night Vision. Only the
// Night Vision check is answered; every other effect check in the lightmap stays the game's own.
@Mixin(LightTexture.class)
public abstract class NightSightMixin {
    // Port 1.20.1: hasEffect recebe o MobEffect (não um Holder).
    // Two calls in 1.21.1 (Night Vision, then Conduit Power), both on LocalPlayer.
    @WrapOperation(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private boolean soulsbattlegrounds$nightSight(LocalPlayer player, MobEffect effect, Operation<Boolean> original) {
        return original.call(player, effect) || effect == MobEffects.NIGHT_VISION && NightSight.active();
    }
}
