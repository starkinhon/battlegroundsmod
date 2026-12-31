// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.starkinhon.battlegroundsmod.world.Loaded;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.state.BlockState;

// The vaults and spawners of the game's trial chambers tell the blocks beside them every time they change, and one at the edge of a
// chunk held the server until the chunk next to it was generated (Stark's PC, 2026-12-31: over 300 ms flying to Korin's tower). Neither
// has a signal to read, so a chunk still on its way has nothing to be told.
@Mixin(Level.class)
public abstract class TrialEdgeMixin {
    @WrapOperation(method = "updateNeighbourForOutputSignal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;hasChunkAt(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean soulsbattlegrounds$there(Level level, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) Block block) {
        return original.call(level, pos) && !soulsbattlegrounds$onItsWay(level, pos, block);
    }

    @WrapOperation(method = "updateNeighbourForOutputSignal", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState soulsbattlegrounds$behind(Level level, BlockPos pos, Operation<BlockState> original, @Local(argsOnly = true) Block block) {
        return soulsbattlegrounds$onItsWay(level, pos, block) ? Blocks.AIR.defaultBlockState() : original.call(level, pos);
    }

    private static boolean soulsbattlegrounds$onItsWay(Level level, BlockPos pos, Block block) {
        return (block instanceof VaultBlock || block instanceof TrialSpawnerBlock) && level instanceof ServerLevel server
                && server.getServer().isSameThread() && !Loaded.at(server, pos);
    }
}
