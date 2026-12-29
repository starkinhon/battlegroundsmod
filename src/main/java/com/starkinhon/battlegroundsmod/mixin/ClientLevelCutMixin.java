// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.fx.ult.Tinta;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

// Blocks the server takes away while one of Sukuna's cuts goes by: the faces left behind start white hot (Tinta.sumiu).
@Mixin(ClientLevel.class)
public abstract class ClientLevelCutMixin {
    @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"))
    private void souls$corte(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        Tinta.sumiu((ClientLevel) (Object) this, pos, state);
    }
}
