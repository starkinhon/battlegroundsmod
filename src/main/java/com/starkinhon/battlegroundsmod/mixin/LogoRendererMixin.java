// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.SoulsLogo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;

// The title logo: when the mod carries its own (SoulsLogo), it is drawn instead of "MINECRAFT" + "JAVA EDITION".
// Without the file, vanilla's logo stays untouched.
@Mixin(LogoRenderer.class)
public abstract class LogoRendererMixin {
    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void battlegroundsmod$soulsLogo(GuiGraphics g, int screenWidth, float alpha, int y, CallbackInfo ci) {
        if (SoulsLogo.render(g, screenWidth, alpha, y)) {
            ci.cancel();
        }
    }
}
