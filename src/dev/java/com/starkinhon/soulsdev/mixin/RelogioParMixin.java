// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.soulsdev.client.Gravador;

import net.minecraft.client.DeltaTracker;

// O relógio do jogo espera a segunda foto do par (/devc par), pras duas serem do mesmo instante.
@Mixin(DeltaTracker.Timer.class)
public abstract class RelogioParMixin {
    @Inject(method = "advanceTime", at = @At("HEAD"), cancellable = true)
    private void soulsdev$par(long agora, boolean anda, CallbackInfoReturnable<Integer> cir) {
        if (Gravador.parado()) {
            cir.setReturnValue(0);
        }
    }
}
