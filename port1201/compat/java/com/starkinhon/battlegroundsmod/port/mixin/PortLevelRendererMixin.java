package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.port.PortView;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;

// Port 1.20.1: marca o desenho de entidades no mundo (PortView: a pose ali vem com a rotação da câmera).
@Mixin(LevelRenderer.class)
public abstract class PortLevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void soulsbattlegrounds$frame(CallbackInfo ci) {
        PortView.reset();
    }

    @Inject(method = "renderEntity", at = @At("HEAD"))
    private void soulsbattlegrounds$enter(Entity entity, double x, double y, double z, float partial, PoseStack pose, MultiBufferSource buffers,
            CallbackInfo ci) {
        PortView.enter(pose);
    }

    @Inject(method = "renderEntity", at = @At("RETURN"))
    private void soulsbattlegrounds$exit(Entity entity, double x, double y, double z, float partial, PoseStack pose, MultiBufferSource buffers,
            CallbackInfo ci) {
        PortView.exit();
    }
}
