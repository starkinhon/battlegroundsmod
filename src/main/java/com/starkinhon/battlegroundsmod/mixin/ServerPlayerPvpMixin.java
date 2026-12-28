// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.challenge.X1;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

// Two players in an X1 can always hit each other: both agreed to it, on a server with pvp=false or on the same team too.
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerPvpMixin {
    @Inject(method = "canHarmPlayer", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$x1(Player other, CallbackInfoReturnable<Boolean> cir) {
        if (X1.rivals((ServerPlayer) (Object) this, other)) {
            cir.setReturnValue(true);
        }
    }
}
