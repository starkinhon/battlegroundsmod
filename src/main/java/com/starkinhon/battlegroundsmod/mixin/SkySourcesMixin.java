// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

// Every chunk that arrives has the sky's light looked for down each of its 256 columns, from its highest block. In the arenas that
// is the invisible ceiling, some 100 blocks up, and entering one took about 100 ms in a single frame (Stark's PC, 2026-12-31). The
// sections at the top with nothing that stops the light are passed over at once, by their list of blocks; the result is the same.
@Mixin(ChunkSkyLightSources.class)
public abstract class SkySourcesMixin {
    @WrapOperation(method = "fillFrom", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkAccess;getHighestFilledSectionIndex()I"))
    private int soulsbattlegrounds$firstThatStops(ChunkAccess chunk, Operation<Integer> highest) {
        int i = highest.call(chunk);
        while (i >= 0) {
            LevelChunkSection section = chunk.getSection(i);
            if (!section.hasOnlyAir() && section.maybeHas(SkySourcesMixin::soulsbattlegrounds$stops)) {
                break;
            }
            i--;
        }
        return i;
    }

    @Unique
    private static boolean soulsbattlegrounds$stops(BlockState state) {
        return state.getBlock().hasDynamicShape() || state.canOcclude() && state.useShapeForLightOcclusion()
                || state.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) != 0;
    }
}
