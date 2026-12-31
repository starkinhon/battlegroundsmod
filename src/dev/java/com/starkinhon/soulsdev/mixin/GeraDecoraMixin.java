// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.starkinhon.soulsdev.GeraTempo;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

@Mixin(ChunkGenerator.class)
public class GeraDecoraMixin {
    @WrapMethod(method = "applyBiomeDecoration")
    private void soulsdev$decora(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, Operation<Void> original) {
        long t = System.nanoTime();
        original.call(level, chunk, structures);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 5 decoracao", t);
        }
    }

    @WrapMethod(method = "createStructures")
    private void soulsdev$estruturas(RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager structures, ChunkAccess chunk,
            StructureTemplateManager templates, Operation<Void> original) {
        long t = System.nanoTime();
        original.call(registries, state, structures, chunk, templates);
        if (GeraTempo.LIGADO) {
            GeraTempo.soma("etapa 0 estruturas", t);
        }
    }
}
