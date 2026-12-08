package com.starkinhon.battlegroundsmod.port.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.port.EventBridge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

// Port 1.20.1: EntityTickEvent.Pre/Post da NeoForge, em volta do tick de cada entidade (servidor e cliente).
@Mixin(Level.class)
public abstract class PortLevelMixin {
    @Inject(method = "guardEntityTick", at = @At("HEAD"), cancellable = true)
    private <T extends Entity> void soulsbattlegrounds$tickPre(Consumer<T> tick, T entity, CallbackInfo ci) {
        if (EventBridge.entityTickPre(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "guardEntityTick", at = @At("TAIL"))
    private <T extends Entity> void soulsbattlegrounds$tickPost(Consumer<T> tick, T entity, CallbackInfo ci) {
        if (!entity.isRemoved()) {
            EventBridge.entityTickPost(entity);
        }
    }
}
