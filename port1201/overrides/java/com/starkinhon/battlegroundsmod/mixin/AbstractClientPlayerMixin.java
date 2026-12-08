// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.client.SoulSkins;

import net.minecraft.client.player.AbstractClientPlayer;
import com.starkinhon.battlegroundsmod.port.PlayerSkin;

// Aparência da Alma: a player who turned it on wears their soul's skin (client/SoulSkins).
// Port 1.20.1: não há getSkin(); a skin é a textura (getSkinTextureLocation) e o modelo (getModelName). Os dois
// perguntam ao SoulSkins; a trava evita voltar aqui quando a skin própria é lida.
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final ThreadLocal<Boolean> soulsbattlegrounds$busy = ThreadLocal.withInitial(() -> false);

    @Inject(method = "getSkinTextureLocation", at = @At("RETURN"), cancellable = true)
    private void soulsbattlegrounds$soulSkin(CallbackInfoReturnable<net.minecraft.resources.ResourceLocation> cir) {
        PlayerSkin swapped = soulsbattlegrounds$swap();
        if (swapped != null) {
            cir.setReturnValue(swapped.texture());
        }
    }

    @Inject(method = "getModelName", at = @At("RETURN"), cancellable = true)
    private void soulsbattlegrounds$soulModel(CallbackInfoReturnable<String> cir) {
        PlayerSkin swapped = soulsbattlegrounds$swap();
        if (swapped != null) {
            cir.setReturnValue(swapped.model().id());
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private PlayerSkin soulsbattlegrounds$swap() {
        if (soulsbattlegrounds$busy.get()) {
            return null;
        }
        soulsbattlegrounds$busy.set(true);
        try {
            AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
            PlayerSkin own = PlayerSkin.of(self);
            PlayerSkin swapped = SoulSkins.swap(self, own);
            return swapped != own ? swapped : null;
        } finally {
            soulsbattlegrounds$busy.set(false);
        }
    }
}
