// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import com.starkinhon.battlegroundsmod.client.fx.ult.HsMata;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The same as RenderChunkRegionMixin for whoever plays with Sodium, which builds the chunks from its own copy of the world.
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice", remap = false)
public abstract class SodiumLevelSliceMixin {
    @Inject(method = "getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void soulsbattlegrounds$livingWood(int x, int y, int z, CallbackInfoReturnable<BlockState> cir) {
        if (HsMata.sumido(x, y, z)) {
            cir.setReturnValue(Blocks.AIR.defaultBlockState());
        }
    }
}
