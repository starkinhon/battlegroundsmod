// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.LevelLightEngine;

// The game works out the light of every block that changed since the last frame before drawing the next one. Hashirama's forest puts
// thousands of blocks up in a few ticks, and a single frame took 107 ms on Stark's PC (2026-12-31). Here a frame spends at most
// BUDGET on it and the rest goes to the next ones: the light ends up the same, a few frames later. A few blocks fit in one frame.
public final class LightPace {
    private static final long BUDGET = 4_000_000;
    // With this many waiting the budget grows, so the light never falls far behind.
    private static final int MANY = 6000;
    private static final int FEW = 300;

    // What an engine paced like this can do (ClientLightMixin).
    public interface Paced {
        LightPace soulsbattlegrounds$pace();

        // straight to the engine, past the line
        void soulsbattlegrounds$check(BlockPos pos);
    }

    // by chunk: neighbours done together share most of the work, done apart they repeat it
    private final Long2ObjectLinkedOpenHashMap<LongOpenHashSet> waiting = new Long2ObjectLinkedOpenHashMap<>();
    private int count;
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    public void add(BlockPos pos) {
        if (waiting.computeIfAbsent(ChunkPos.asLong(pos), k -> new LongOpenHashSet()).add(pos.asLong())) {
            count++;
        }
    }

    // In place of the engine's runLightUpdates, once per frame.
    public static int run(LevelLightEngine engine) {
        Paced paced = (Paced) engine;
        LightPace pace = paced.soulsbattlegrounds$pace();
        long from = System.nanoTime(), budget = BUDGET * (1 + pace.count / MANY);
        int done = 0;
        do {
            // few of them: all at once, as the game does
            int taken = 0;
            while (!pace.waiting.isEmpty() && (taken == 0 || pace.count + taken <= FEW)) {
                LongOpenHashSet chunk = pace.waiting.removeFirst();
                pace.count -= chunk.size();
                taken += chunk.size();
                chunk.forEach(block -> paced.soulsbattlegrounds$check(pace.at.set(block)));
            }
            done += engine.runLightUpdates();
        } while (!pace.waiting.isEmpty() && System.nanoTime() - from < budget);
        return done;
    }
}
