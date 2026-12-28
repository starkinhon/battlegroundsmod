// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.x1.X1Client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

// ToroHealth (optional): its box with the picture, the name and the life of whoever is looked at stands in the top left
// corner, over P1's life in the Modo X1 (Stark 2026-12-28). It is not drawn during an X1, and is back when the X1 ends.
// Without ToroHealth this is never applied.
@Pseudo
@Mixin(targets = "net.kairost.torohealth.client.gui.ToroHealthHud", remap = false)
public abstract class ToroHealthMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$x1(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        if (X1Client.barras()) {
            ci.cancel();
        }
    }
}
