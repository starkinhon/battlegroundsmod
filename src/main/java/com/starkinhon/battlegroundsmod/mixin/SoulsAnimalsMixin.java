// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.starkinhon.battlegroundsmod.world.SoulsWorld;

import net.minecraft.core.Holder;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

// The farm animals of the Souls world are born with the land (SoulsWorld.withAnimals), as vanilla's are in its own biomes.
// require 0: if a mod rewrites this, the animals still come little by little (SoulsWorld.onPotentialSpawns).
@Mixin(NaturalSpawner.class)
public class SoulsAnimalsMixin {
    @ModifyExpressionValue(method = "spawnMobsForChunkGeneration", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/MobSpawnSettings;getMobs(Lnet/minecraft/world/entity/MobCategory;)Lnet/minecraft/util/random/WeightedRandomList;"))
    private static WeightedRandomList<MobSpawnSettings.SpawnerData> soulsbattlegrounds$animals(
            WeightedRandomList<MobSpawnSettings.SpawnerData> own, @Local(argsOnly = true) ServerLevelAccessor level,
            @Local(argsOnly = true) Holder<Biome> biome) {
        return SoulsWorld.withAnimals(own, level, biome);
    }
}
