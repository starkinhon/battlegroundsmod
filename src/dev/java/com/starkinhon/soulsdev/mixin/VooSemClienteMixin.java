// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.soulsdev.DevVoo;

import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

// O jogador de mentira do DevVoo não tem ninguém do outro lado: nada sai pra ele.
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class VooSemClienteMixin {
    @Inject(method = {"send(Lnet/minecraft/network/protocol/Packet;)V", "send(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketSendListener;)V"},
            at = @At("HEAD"), cancellable = true)
    private void soulsdev$semCliente(CallbackInfo ci) {
        if (DevVoo.falso != null && (Object) this instanceof ServerGamePacketListenerImpl jogo && jogo.player.getUUID().equals(DevVoo.falso)) {
            ci.cancel();
        }
    }
}
