// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.x1.CenaTela;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;

// A cutscene of the Gauntlet has the whole window and a world of its own: the game's isn't drawn behind it for nothing.
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"), cancellable = true)
    private void souls$cena(DeltaTracker delta, CallbackInfo info) {
        if (CenaTela.cobre()) {
            info.cancel();
        }
    }
}
