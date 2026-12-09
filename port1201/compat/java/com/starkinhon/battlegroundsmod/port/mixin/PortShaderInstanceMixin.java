package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.shaders.BlendMode;

import net.minecraft.client.renderer.ShaderInstance;

// Port 1.20.1: o ShaderInstance da 1.20.1 aplica o "blend" do JSON do shader a cada apply(); sem "blend" no JSON ele
// vira opaco e DESLIGA o blend que o código acabou de ligar (fumaça, halos, cascas de ar saíam chapadas e opacas).
// Na 1.21 o shader não mexe no blend: o estado é o que o código põe no RenderSystem. Nossos shaders seguem assim.
@Mixin(ShaderInstance.class)
public abstract class PortShaderInstanceMixin {
    @Shadow
    public abstract String getName();

    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/shaders/BlendMode;apply()V"))
    private void soulsbattlegrounds$keepBlend(BlendMode blend, Operation<Void> original) {
        if (getName().startsWith("soulsbattlegrounds:")) {
            return;
        }
        original.call(blend);
    }
}
