// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.fx.Preparo;

import net.minecraft.client.Minecraft;

// Each frame of the first loading screen: the event bus the frame events go to only starts when it is over.
@Mixin(Minecraft.class)
public abstract class MinecraftPreparoMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void soulsbattlegrounds$preparo(boolean renderLevel, CallbackInfo ci) {
        Preparo.quadro();
    }
}
