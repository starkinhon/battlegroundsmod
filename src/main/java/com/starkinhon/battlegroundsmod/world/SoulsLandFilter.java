// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

// A feature of only the Souls world made anew ("is": true), or of every world but it: the Dragon Ball biomes have their own rocks and
// trees in the new land (SoulsWoodsFeature), and an old world keeps growing the ones it had.
final class SoulsLandFilter extends PlacementModifier {
    static final MapCodec<SoulsLandFilter> CODEC = Codec.BOOL.fieldOf("is").xmap(SoulsLandFilter::new, f -> f.is);
    private final boolean is;

    private SoulsLandFilter(boolean is) {
        this.is = is;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        return context.getLevel().getLevel().getChunkSource().getGenerator().getBiomeSource() instanceof SoulsLandBiomes == is ? Stream.of(pos) : Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModWorldgen.SOULS_LAND_FILTER.get();
    }
}
