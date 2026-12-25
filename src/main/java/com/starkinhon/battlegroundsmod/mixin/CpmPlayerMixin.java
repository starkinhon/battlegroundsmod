// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.client.SoulSkins;

// Customizable Player Models (optional): a player with a CPM model who turns the Aparência da Alma on is drawn as their
// soul, in every client. CPM draws its model over whatever skin the player has, so the button did nothing there
// (Stark 2026-12-25, on LAN). While the soul's skin is on, CPM is told this player has no model, the same answer it
// gives when its own "models off" key is pressed; turned off, the CPM model is back. Without CPM this is never applied.
@Pseudo
@Mixin(targets = "com.tom.cpm.shared.config.Player", remap = false)
public abstract class CpmPlayerMixin {
    // which picture of the player this is: "player" is their body in the world (a player head has its own)
    @Shadow
    public String unique;

    @Shadow
    public abstract UUID getUUID();

    @Inject(method = "getModelDefinition()Lcom/tom/cpm/shared/definition/ModelDefinition;", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$soulSkin(CallbackInfoReturnable<Object> cir) {
        if ("player".equals(this.unique) && SoulSkins.wearing(getUUID())) {
            cir.setReturnValue(null);
        }
    }
}
