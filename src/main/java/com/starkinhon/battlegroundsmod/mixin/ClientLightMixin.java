// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.LightPace;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;

// The light of the blocks that change on the player's screen waits in line and is worked out a little per frame (client/LightPace).
@Mixin(LevelLightEngine.class)
public abstract class ClientLightMixin implements LightPace.Paced {
    // only the engine the renderer asks to be paced has it: the server's never does
    @Unique
    private LightPace soulsbattlegrounds$pace;
    @Unique
    private boolean soulsbattlegrounds$now;

    @Override
    public LightPace soulsbattlegrounds$pace() {
        if (this.soulsbattlegrounds$pace == null) {
            this.soulsbattlegrounds$pace = new LightPace();
        }
        return this.soulsbattlegrounds$pace;
    }

    @Override
    public void soulsbattlegrounds$check(BlockPos pos) {
        // (asked for from outside, so a mod with a light engine of its own still gets it)
        this.soulsbattlegrounds$now = true;
        ((LevelLightEngine) (Object) this).checkBlock(pos);
        this.soulsbattlegrounds$now = false;
    }

    @Inject(method = "checkBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$wait(BlockPos pos, CallbackInfo ci) {
        if (this.soulsbattlegrounds$pace != null && !this.soulsbattlegrounds$now) {
            this.soulsbattlegrounds$pace.add(pos);
            ci.cancel();
        }
    }
}
