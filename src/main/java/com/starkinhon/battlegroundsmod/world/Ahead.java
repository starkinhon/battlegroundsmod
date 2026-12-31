// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// The big shared structures' work done ahead. The game decorates one chunk at a time, in one thread, so the first chunk
// that touches a temple's cell, a Vale do Fim or a lair held every other chunk of the world while it looked for the spot
// (up to 2.7 s in one chunk, measured 2026-12-31). A chunk's structure starts are made about eight chunks before it is
// decorated: from there (mixin/StructureStartsMixin) the same search runs in a thread of its own and is left in the
// feature's own cache. Nothing changes in the world: the feature asks as always, and either finds the answer, waits for
// the one being worked out, or works it out itself.
@EventBusSubscriber(modid = BattlegroundsMod.MODID)
public final class Ahead {
    // What a feature's search needs, as its place() makes it (seed: before the feature's own salt).
    public record Place(ServerLevel level, ChunkGenerator generator, RandomState random, int worldKey, int x0, int z0, int x1, int z1) {
        int height(int x, int z) {
            return LeafForestFeature.height(generator, level, random, worldKey, x, z);
        }

        // (a search's far apart columns: TerrainHeight.spot)
        int spot(int x, int z) {
            return TerrainHeight.spot(generator, level, random, x, z);
        }

        int maxY() {
            return level.getMaxBuildHeight() - 1;
        }
    }

    private interface Search {
        void run(Place p);
    }

    private static final Map<ResourceKey<Biome>, Search> SEARCHES = Map.of(
            ModWorldgen.TEMPLOS_ANTIGOS, TemploFeature::ahead,
            ModWorldgen.VALE_DO_FIM, EndValleyFeature::ahead,
            ModWorldgen.VILA_DA_CHUVA, RainVillageFeature::ahead,
            ModWorldgen.FLORESTA_NEGRA, FlorestaNegraFeature::ahead,
            ModWorldgen.FLORESTA_DE_HANAMI, HanamiFeature::ahead);

    // Few threads and low priority: the chunks being made come first. The oldest searches are dropped when too many wait.
    private static final int THREADS = Mth.clamp(Runtime.getRuntime().availableProcessors() / 4, 1, 3);
    private static final ThreadPoolExecutor POOL = new ThreadPoolExecutor(THREADS, THREADS, 20, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(4096), r -> {
                Thread t = new Thread(r, "Souls worldgen ahead");
                t.setDaemon(true);
                t.setPriority(Thread.NORM_PRIORITY - 2);
                return t;
            }, new ThreadPoolExecutor.DiscardOldestPolicy());

    static {
        POOL.allowCoreThreadTimeOut(true);
    }

    private Ahead() {
    }

    public static void chunk(ServerLevel level, ChunkGenerator generator, ChunkPos chunk) {
        if (generator.getBiomeSource().possibleBiomes().stream().noneMatch(b -> b.unwrapKey().filter(SEARCHES::containsKey).isPresent())) {
            return;
        }
        POOL.execute(() -> {
            try {
                search(level, generator, chunk);
            } catch (RuntimeException e) {
                // the feature will ask again in its own time and report it there
                BattlegroundsMod.LOGGER.debug("Worldgen ahead of {} failed", chunk, e);
            }
        });
    }

    private static void search(ServerLevel level, ChunkGenerator generator, ChunkPos chunk) {
        if (!level.getServer().isRunning()) {
            return;
        }
        RandomState random = level.getChunkSource().randomState();
        Search s = generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(chunk.getMiddleBlockX()),
                QuartPos.fromBlock(generator.getSeaLevel() + 8), QuartPos.fromBlock(chunk.getMiddleBlockZ()), random.sampler())
                .unwrapKey().map(SEARCHES::get).orElse(null);
        if (s == null) {
            return;
        }
        long seed = level.getSeed();
        int worldKey = (int) (seed ^ (seed >>> 32));
        s.run(new Place(level, generator, random, worldKey, chunk.getMinBlockX(), chunk.getMinBlockZ(), chunk.getMaxBlockX(),
                chunk.getMaxBlockZ()));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        POOL.getQueue().clear();
    }
}
