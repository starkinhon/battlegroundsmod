// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.starkinhon.soulsdev.GeraTempo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

@Mixin(ConfiguredFeature.class)
public class GeraFeatureMixin {
    @WrapMethod(method = "place")
    private boolean soulsdev$tempo(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos, Operation<Boolean> original) {
        if (!GeraTempo.LIGADO) {
            return original.call(level, generator, random, pos);
        }
        String nome = "feature " + BuiltInRegistries.FEATURE.getKey(((ConfiguredFeature<?, ?>) (Object) this).feature());
        String antes = GeraTempo.entrar(nome);
        long t = System.nanoTime();
        try {
            return original.call(level, generator, random, pos);
        } finally {
            GeraTempo.sair(antes);
            if (antes == null) {
                GeraTempo.soma(nome, t);
            }
        }
    }
}
