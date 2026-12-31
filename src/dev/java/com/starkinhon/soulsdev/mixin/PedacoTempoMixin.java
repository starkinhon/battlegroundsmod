// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.soulsdev.client.LuzTempo;

import net.minecraft.client.multiplayer.ClientChunkCache;

@Mixin(ClientChunkCache.class)
public abstract class PedacoTempoMixin {
    @Inject(method = "replaceWithPacketData", at = @At("HEAD"))
    private void soulsdev$antes(CallbackInfoReturnable<?> cir) {
        LuzTempo.comeca();
    }

    @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
    private void soulsdev$depois(CallbackInfoReturnable<?> cir) {
        LuzTempo.pedaco();
    }
}
