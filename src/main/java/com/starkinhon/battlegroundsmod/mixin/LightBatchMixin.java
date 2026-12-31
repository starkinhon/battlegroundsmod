// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.combat.TickBatch;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;

// The light checks of the blocks the moves break go in one task per chunk (combat/TickBatch).
@Mixin(ThreadedLevelLightEngine.class)
public abstract class LightBatchMixin extends LevelLightEngine {
    @Unique
    private TickBatch.Lights soulsbattlegrounds$lights;

    private LightBatchMixin(LightChunkGetter chunks, boolean block, boolean sky) {
        super(chunks, block, sky);
    }

    @Shadow
    private void addTask(int chunkX, int chunkZ, ThreadedLevelLightEngine.TaskType type, Runnable task) {
    }

    @Inject(method = "checkBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$batch(BlockPos pos, CallbackInfo ci) {
        if (this.soulsbattlegrounds$lights == null) {
            this.soulsbattlegrounds$lights = new TickBatch.Lights(this::soulsbattlegrounds$send);
        }
        if (this.soulsbattlegrounds$lights.add(pos)) {
            ci.cancel();
        }
    }

    @Unique
    private void soulsbattlegrounds$send(ChunkPos chunk, long[] blocks) {
        this.addTask(chunk.x, chunk.z, ThreadedLevelLightEngine.TaskType.PRE_UPDATE, () -> {
            for (long block : blocks) {
                super.checkBlock(BlockPos.of(block));
            }
        });
    }
}
