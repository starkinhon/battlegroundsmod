// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import com.mojang.serialization.Codec;
import com.starkinhon.battlegroundsmod.ModAttachments;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// The chunk's part of the biome's own place (Lugar), after everything else there.
public final class LugarFeature extends Feature<NoneFeatureConfiguration> {
    public LugarFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        SoulsLand land = SoulsWorld.land(context.level().getLevel());
        ChunkPos chunk = new ChunkPos(context.origin());
        if (land == null) {
            return false;
        }
        return put(context, chunk, land.place(chunk.x, chunk.z)) | put(context, chunk, land.loose(chunk.x, chunk.z));
    }

    private static boolean put(FeaturePlaceContext<NoneFeatureConfiguration> context, ChunkPos chunk, SoulsLand.Near near) {
        if (near == null || near.place().out(chunk.getMiddleBlockX() - near.x(), chunk.getMiddleBlockZ() - near.z()) > 12) {
            return false;
        }
        near.place().put(context.level(), chunk, near.x(), near.z());
        ModAttachments.mark(context.level().getChunk(chunk.x, chunk.z));
        return true;
    }
}
