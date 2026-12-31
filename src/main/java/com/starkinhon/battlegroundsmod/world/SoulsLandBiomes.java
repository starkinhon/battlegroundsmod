// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;

// The biomes of the Souls world made anew (SoulsLand says which one stands in a column; its number comes in the place of the
// temperature, worldgen/noise_settings/souls.json), with vanilla's cave biomes under them where vanilla's own climate puts them.
final class SoulsLandBiomes extends BiomeSource {
    static final MapCodec<SoulsLandBiomes> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryOps.retrieveGetter(Registries.BIOME)).apply(i, i.stable(SoulsLandBiomes::new)));

    private final List<Holder<Biome>> biomes;
    private final Holder<Biome> dripstone, lush, dark;

    private SoulsLandBiomes(HolderGetter<Biome> getter) {
        biomes = SoulsLand.BIOMES.stream().<Holder<Biome>>map(getter::getOrThrow).toList();
        dripstone = getter.getOrThrow(Biomes.DRIPSTONE_CAVES);
        lush = getter.getOrThrow(Biomes.LUSH_CAVES);
        dark = getter.getOrThrow(Biomes.DEEP_DARK);
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(biomes.stream(), Stream.of(dripstone, lush, dark));
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        DensityFunction.SinglePointContext at = new DensityFunction.SinglePointContext((x << 2) + 2, (y << 2) + 2, (z << 2) + 2);
        // the caves: vanilla's rooms for them (OverworldBiomeBuilder.addUndergroundBiomes), under y 40 and 26 blocks of ground
        double depth = y > 10 ? 0 : sampler.depth().compute(at);
        if (depth > .2) {
            if (depth > 1) {
                if (sampler.erosion().compute(at) < -.375) {
                    return dark;
                }
            } else if (depth < .9) {
                if (sampler.humidity().compute(at) > .7) {
                    return lush;
                }
                if (sampler.continentalness().compute(at) > .8) {
                    return dripstone;
                }
            }
        }
        int b = (int) sampler.temperature().compute(at);
        return biomes.get(Math.min(b, biomes.size() - 1));
    }
}
