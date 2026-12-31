// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.world.TerrainHeight;

import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

// The heights of a chunk's bare terrain, kept as the game makes it (TerrainHeight.keep). Not where the land is bent for
// a structure (a village's ground) or blended with an old chunk: there the map has more than the bare terrain.
// require 0: a mod may rewrite doFill; the heights are then worked out when asked, as before.
@Mixin(NoiseBasedChunkGenerator.class)
public class TerrainKeepMixin {
    @Inject(method = "doFill", at = @At("RETURN"), require = 0)
    private void soulsbattlegrounds$keep(Blender blender, StructureManager structures, RandomState random, ChunkAccess chunk, int minCellY,
            int cellCountY, CallbackInfoReturnable<ChunkAccess> cir) {
        if (blender == Blender.empty()
                && structures.startsForStructure(chunk.getPos(), s -> s.terrainAdaptation() != TerrainAdjustment.NONE).isEmpty()) {
            TerrainHeight.keep(random, chunk);
        }
    }
}
