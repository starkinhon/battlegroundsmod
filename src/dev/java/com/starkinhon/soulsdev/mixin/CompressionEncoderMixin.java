// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.soulsdev.DevRede;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.CompressionEncoder;

// Conta os bytes que saem de verdade, já comprimidos (DevRede).
@Mixin(CompressionEncoder.class)
public abstract class CompressionEncoderMixin {
    @Inject(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Lio/netty/buffer/ByteBuf;)V", at = @At("TAIL"))
    private void soulsdev$conta(ChannelHandlerContext context, ByteBuf in, ByteBuf out, CallbackInfo ci) {
        if (DevRede.LIGADO) {
            DevRede.naRede(out.readableBytes());
        }
    }
}
