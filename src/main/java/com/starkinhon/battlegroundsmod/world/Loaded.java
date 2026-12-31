// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

// Whether the chunk of a block is there to be read right now. The game's own isLoaded, hasChunk and hasChunkAt already say yes for a
// chunk that is only on its way, and the server then stands still until that chunk is generated (Stark's PC, 2026-12-31: mobs and blocks
// frozen for up to 1.3 s flying over new land). Whatever runs by itself around a player asks here.
public final class Loaded {
    private Loaded() {
    }

    public static boolean at(Level level, int x, int z) {
        if (level instanceof ServerLevel server && server.getServer().isSameThread()) {
            return server.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
        }
        return level.hasChunk(x >> 4, z >> 4);
    }

    public static boolean at(Level level, BlockPos pos) {
        return at(level, pos.getX(), pos.getZ());
    }
}
