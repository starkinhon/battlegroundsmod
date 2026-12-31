// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.soulsdev.GeraTempo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;

@Mixin(WorldGenRegion.class)
public class GeraLongeMixin {
    @Inject(method = "ensureCanWrite", at = @At("RETURN"))
    private void soulsdev$longe(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (GeraTempo.LIGADO && !cir.getReturnValueZ()) {
            GeraTempo.longe();
        }
    }
}
