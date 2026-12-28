// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

// The trees of the challenge arenas are built by hand, with leaves too far from any log: the first blow near one set off a chain of
// thousands of leaves counting their distance again, and they rotted away in the middle of the fight. In an arena they stay as built.
@Mixin(LeavesBlock.class)
public class ArenaLeavesMixin {
    @Inject(method = {"tick", "randomTick"}, at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$arena(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (ChallengeArenas.isArena(level.dimension())) {
            ci.cancel();
        }
    }
}
