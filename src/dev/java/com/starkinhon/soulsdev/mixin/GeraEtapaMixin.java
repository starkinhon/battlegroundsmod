// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.starkinhon.soulsdev.GeraTempo;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

@Mixin(NoiseBasedChunkGenerator.class)
public class GeraEtapaMixin {
    @WrapMethod(method = "doCreateBiomes")
    private void soulsdev$biomas(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk, Operation<Void> original) {
        long t = System.nanoTime();
        original.call(blender, random, structures, chunk);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 1 biomas", t);
        }
    }

    @WrapMethod(method = "doFill")
    private ChunkAccess soulsdev$terreno(Blender blender, StructureManager structures, RandomState random, ChunkAccess chunk, int min, int count,
            Operation<ChunkAccess> original) {
        long t = System.nanoTime();
        ChunkAccess r = original.call(blender, structures, random, chunk, min, count);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 2 terreno", t);
        }
        return r;
    }

    @WrapMethod(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V")
    private void soulsdev$chao(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk, Operation<Void> original) {
        long t = System.nanoTime();
        original.call(level, structures, random, chunk);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 3 chao", t);
        }
    }

    @WrapMethod(method = "applyCarvers")
    private void soulsdev$cavernas(WorldGenRegion level, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
            ChunkAccess chunk, GenerationStep.Carving step, Operation<Void> original) {
        long t = System.nanoTime();
        original.call(level, seed, random, biomes, structures, chunk, step);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 4 cavernas", t);
        }
    }
}
