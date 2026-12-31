// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// The light asks this for every step it takes, nearly always with nothing on either side (air to air). The answer is the same as
// the game's, without asking each shape whether it is empty (measured on Stark's PC, 2026-12-31).
@Mixin(Shapes.class)
public abstract class ShapesMixin {
    @Inject(method = "faceShapeOccludes", at = @At("HEAD"), cancellable = true, require = 0)
    private static void soulsbattlegrounds$nothing(VoxelShape one, VoxelShape other, CallbackInfoReturnable<Boolean> cir) {
        if (one == other && one == Shapes.empty()) {
            cir.setReturnValue(false);
        }
    }
}
