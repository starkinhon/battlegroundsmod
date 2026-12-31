// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;

// The empty blocks high over the land cost as much as the ones inside a cave: for each one the game looks for the three
// nearest underground lakes among twelve, only to find they are all the plain sea level. Newer versions of the game skip
// that search above the land (1.21.2 and on); this is the same skip for 1.21.1. The blocks come out the same (see
// DevGera's "prova"). A lake cell is the plain sea level when its center is more than 20 blocks over the rough surface at
// its own column (computeFluid's first test: y - 12 > surface + 8), so above the lowest row of cells whose centers all
// are, nothing but the sea level can come out.
// require 0: a mod that rewrites this method (C2ME) has its own fast one.
@Mixin(targets = "net.minecraft.world.level.levelgen.Aquifer$NoiseBasedAquifer")
public abstract class AquiferSkyMixin {
    @Shadow
    @Final
    private NoiseChunk noiseChunk;
    @Shadow
    @Final
    private Aquifer.FluidPicker globalFluidPicker;
    @Shadow
    protected boolean shouldScheduleFluidUpdate;
    @Shadow
    @Final
    protected int minGridX;
    @Shadow
    @Final
    protected int minGridZ;
    @Shadow
    @Final
    protected int gridSizeX;
    @Shadow
    @Final
    protected int gridSizeZ;
    @Unique
    private int soulsbattlegrounds$skyFrom = Integer.MIN_VALUE;

    // The lowest height from which every block is sky or open sea.
    @Unique
    private int soulsbattlegrounds$skyFrom() {
        // under -54 the plain fluid is lava
        int top = -54;
        for (int gx = minGridX; gx < minGridX + gridSizeX; gx++) {
            for (int gz = minGridZ; gz < minGridZ + gridSizeZ; gz++) {
                // a center is 0 to 9 blocks into its cell, and the surface is read every 4
                for (int dx = 0; dx < 12; dx += 4) {
                    for (int dz = 0; dz < 12; dz += 4) {
                        int surface = noiseChunk.preliminarySurfaceLevel((gx << 4) + dx, (gz << 4) + dz);
                        // no land in the column: the game counts it as the plain sea level at any height
                        if (surface != Integer.MAX_VALUE) {
                            top = Math.max(top, surface + 20);
                        }
                    }
                }
            }
        }
        // a block looks at the cells from one row under its own, (y + 1) / 12 - 1: that row's bottom has to be over top
        return (Math.floorDiv(top, 12) + 2) * 12 - 1;
    }

    @Inject(method = "computeSubstance", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$sky(DensityFunction.FunctionContext context, double density, CallbackInfoReturnable<BlockState> cir) {
        if (density > 0.0) {
            return;
        }
        if (soulsbattlegrounds$skyFrom == Integer.MIN_VALUE) {
            soulsbattlegrounds$skyFrom = soulsbattlegrounds$skyFrom();
        }
        int y = context.blockY();
        if (y >= soulsbattlegrounds$skyFrom) {
            shouldScheduleFluidUpdate = false;
            cir.setReturnValue(globalFluidPicker.computeFluid(context.blockX(), y, context.blockZ()).at(y));
        }
    }
}
