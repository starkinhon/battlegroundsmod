// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.starkinhon.battlegroundsmod.world.SoulsSkin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

// The ground of the Souls world made anew, right after the game lays its own, and its roof over the caves (world/SoulsSkin).
@Mixin(NoiseBasedChunkGenerator.class)
public class SoulsSkinMixin {
    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("TAIL"))
    private void soulsbattlegrounds$skin(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        SoulsSkin.lay((NoiseBasedChunkGenerator) (Object) this, random, chunk);
    }

    @Inject(method = "applyCarvers", at = @At("HEAD"))
    private void soulsbattlegrounds$roof(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
            ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci, @Share("roof") LocalRef<BlockState[]> roof) {
        roof.set(SoulsSkin.roof((NoiseBasedChunkGenerator) (Object) this, random, chunk));
    }

    @Inject(method = "applyCarvers", at = @At("TAIL"))
    private void soulsbattlegrounds$roofBack(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
            ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci, @Share("roof") LocalRef<BlockState[]> roof) {
        if (roof.get() != null) {
            SoulsSkin.roof((NoiseBasedChunkGenerator) (Object) this, random, chunk, roof.get());
        }
    }
}
