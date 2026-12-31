// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The mod's moves run in ServerTickEvent.Post (Tasks and the others), after the game already closed its tick (Stark 2026-12-30,
// LAN: "o mais liso possivel"). Two things the game does in bulk inside its own tick were done one by one there:
//
//  - network: every packet of a move went out alone, with its own flush (hundreds a tick while a crater opens). The game
//    holds the flush during its tick (suspendFlushing); here the same for the Post part. Same packets, same order, same tick.
//  - light: every block a move breaks put one task in the light thread's queue (about a third of the time of a big crater).
//    Here the blocks of a tick go in one task per chunk. Same light: the engine only notes the blocks when it gets them.
public final class TickBatch {
    // blocks of a chunk that go in one light task
    private static final int PER_TASK = 512;
    // engines that replace the game's light thread do their own batching
    private static final boolean LIGHT = !ModList.get().isLoaded("scalablelux") && !ModList.get().isLoaded("starlight") && !ModList.get().isLoaded("moonrise");

    private static volatile Thread server;

    // The blocks of one light engine (one a level), by chunk.
    public static final class Lights {
        private final BiConsumer<ChunkPos, long[]> send;
        private final Long2ObjectLinkedOpenHashMap<LongArrayList> chunks = new Long2ObjectLinkedOpenHashMap<>();
        private long lastKey = Long.MIN_VALUE;
        private LongArrayList last;

        // send: puts one task in the engine's queue, that checks all the blocks given.
        public Lights(BiConsumer<ChunkPos, long[]> send) {
            this.send = send;
        }

        // Keeps the block for the end of the tick. False: not in the mod's part of the tick, check it now.
        public boolean add(BlockPos pos) {
            if (!LIGHT || server != Thread.currentThread()) {
                return false;
            }
            if (this.chunks.isEmpty()) {
                WAITING.add(this);
            }
            long key = ChunkPos.asLong(pos);
            if (key != this.lastKey || this.last == null) {
                this.lastKey = key;
                this.last = this.chunks.computeIfAbsent(key, k -> new LongArrayList());
            }
            this.last.add(pos.asLong());
            if (this.last.size() >= PER_TASK) {
                this.send.accept(new ChunkPos(key), this.last.toLongArray());
                this.last.clear();
            }
            return true;
        }

        private void flush() {
            this.chunks.long2ObjectEntrySet().fastForEach(e -> {
                if (!e.getValue().isEmpty()) {
                    this.send.accept(new ChunkPos(e.getLongKey()), e.getValue().toLongArray());
                }
            });
            this.chunks.clear();
            this.last = null;
        }
    }

    private static final List<Lights> WAITING = new ArrayList<>();

    private TickBatch() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ServerTickEvent.Post event) -> open(event.getServer()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerTickEvent.Post event) -> close(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            server = null;
            WAITING.clear();
        });
    }

    private static void open(MinecraftServer mc) {
        server = Thread.currentThread();
        for (ServerPlayer player : mc.getPlayerList().getPlayers()) {
            player.connection.suspendFlushing();
        }
    }

    private static void close(MinecraftServer mc) {
        server = null;
        for (Lights lights : WAITING) {
            lights.flush();
        }
        WAITING.clear();
        for (ServerPlayer player : mc.getPlayerList().getPlayers()) {
            player.connection.resumeFlushing();
        }
    }
}
