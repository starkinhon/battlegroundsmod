// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import java.util.function.BiConsumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import com.starkinhon.battlegroundsmod.client.x1.Titulo;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;

// While client/x1/Titulo draws the title menu, the game's logo, splash and version lines stay out (the page has its own), and
// the news icons of the Realms go to where its button is now. Everything else of the screen, and what other mods add to it,
// goes on as it was.
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @WrapWithCondition(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"))
    private boolean soulsbattlegrounds$logo(LogoRenderer logo, GuiGraphics g, int w, float a) {
        return !Titulo.ligado((TitleScreen) (Object) this);
    }

    @WrapWithCondition(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/SplashRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/client/gui/Font;I)V"))
    private boolean soulsbattlegrounds$splash(SplashRenderer splash, GuiGraphics g, int w, Font font, int cor) {
        return !Titulo.ligado((TitleScreen) (Object) this);
    }

    @WrapWithCondition(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/internal/BrandingControl;forEachLine(ZZLjava/util/function/BiConsumer;)V"))
    private boolean soulsbattlegrounds$versoes(boolean mc, boolean volta, BiConsumer<Integer, String> linha) {
        return !Titulo.ligado((TitleScreen) (Object) this);
    }

    @WrapOperation(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/realmsclient/gui/screens/RealmsNotificationsScreen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void soulsbattlegrounds$realms(RealmsNotificationsScreen s, GuiGraphics g, int x, int y, float partial, Operation<Void> faz) {
        boolean on = Titulo.ligado((TitleScreen) (Object) this);
        if (on) {
            g.pose().pushPose();
            g.pose().translate(Titulo.realmsX(), Titulo.realmsY(), 0);
        }
        faz.call(s, g, x, y, partial);
        if (on) {
            g.pose().popPose();
        }
    }
}
