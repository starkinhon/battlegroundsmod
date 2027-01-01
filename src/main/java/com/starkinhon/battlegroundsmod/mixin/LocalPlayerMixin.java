// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The game shakes the view and turns the player red whenever their own life goes down. Under the cuts of Sukuna's open
// Domain it goes down all the time: only a real blow (its own packet) does that there.
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Unique
    private int souls$hurtTime;

    @Inject(method = "hurtTo", at = @At("HEAD"))
    private void souls$before(float health, CallbackInfo ci) {
        souls$hurtTime = ((LocalPlayer) (Object) this).hurtTime;
    }

    @Inject(method = "hurtTo", at = @At("TAIL"))
    private void souls$after(float health, CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (ShrineOpenScene.cutting(self)) {
            self.hurtTime = souls$hurtTime;
        }
    }

    @Inject(method = "sendPosition", at = @At("HEAD"))
    private void souls$faceRival(CallbackInfo ci) {
        com.starkinhon.battlegroundsmod.client.AirFightClient.beforeSend((LocalPlayer) (Object) this);
    }
}
