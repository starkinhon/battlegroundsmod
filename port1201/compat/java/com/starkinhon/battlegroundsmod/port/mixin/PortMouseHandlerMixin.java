package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.starkinhon.battlegroundsmod.port.EventBridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;

// Port 1.20.1: CalculatePlayerTurnEvent da NeoForge (a sensibilidade do mouse no giro do jogador).
@Mixin(MouseHandler.class)
public abstract class PortMouseHandlerMixin {
    @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;",
            ordinal = 0))
    private Object soulsbattlegrounds$turn(Object sensitivity) {
        CalculatePlayerTurnEvent event = new CalculatePlayerTurnEvent((Double) sensitivity, Minecraft.getInstance().options.smoothCamera);
        EventBridge.post(event);
        return event.getMouseSensitivity();
    }
}
