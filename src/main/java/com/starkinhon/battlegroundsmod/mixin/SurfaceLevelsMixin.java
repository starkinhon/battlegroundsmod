// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.world.SurfaceLevels;

import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

// See world/SurfaceLevels. Not next to old chunks: there the land is bent towards them, chunk by chunk.
// require 0: a mod may rewrite these; the game's own way is then used.
@Mixin(NoiseChunk.class)
public class SurfaceLevelsMixin {
    @Unique
    private SurfaceLevels soulsbattlegrounds$levels;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void soulsbattlegrounds$levels(int cellCountXZ, RandomState random, int firstNoiseX, int firstNoiseZ, NoiseSettings noiseSettings,
            DensityFunctions.BeardifierOrMarker beardifier, NoiseGeneratorSettings settings, Aquifer.FluidPicker fluidPicker, Blender blender,
            CallbackInfo ci) {
        if (blender == Blender.empty()) {
            soulsbattlegrounds$levels = SurfaceLevels.of(random);
        }
    }

    @Inject(method = "computePreliminarySurfaceLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$known(long column, CallbackInfoReturnable<Integer> cir) {
        if (soulsbattlegrounds$levels != null) {
            int level = soulsbattlegrounds$levels.get(ColumnPos.getX(column), ColumnPos.getZ(column));
            if (level != SurfaceLevels.UNKNOWN) {
                cir.setReturnValue(level);
            }
        }
    }

    @Inject(method = "computePreliminarySurfaceLevel", at = @At("RETURN"), require = 0)
    private void soulsbattlegrounds$keep(long column, CallbackInfoReturnable<Integer> cir) {
        if (soulsbattlegrounds$levels != null) {
            soulsbattlegrounds$levels.put(ColumnPos.getX(column), ColumnPos.getZ(column), cir.getReturnValueI());
        }
    }
}
