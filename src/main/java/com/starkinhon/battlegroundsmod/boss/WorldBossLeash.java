// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// A boss the mod brought into the open world by itself (the Hashirama of the Valley, the divine soul of Shenlong's "Desafiar
// um deus"): it goes away after LEAVE_TICKS with no player within RANGE blocks, and when the server stops. One saved in a
// chunk that nobody was near (it chased someone far and was left behind, or the server closed) is dropped when the chunk
// loads again, so they never pile up in the world (Stark 2026-12-04, the second audit: one lost Hashirama stayed for good
// and a new one came the next day). Toji (TojiHunt) and Freeza (FzShip) have their own watch.
// Only distance and time: whatever keeps bosses in Peaceful is left as it is.
public final class WorldBossLeash {
    public static final String TAG = "souls_some_longe";
    private static final double RANGE = 160;
    private static final long LEAVE_TICKS = 20 * 60 * 3;

    private record Watch(ResourceKey<Level> dim, long[] lastNear) {
    }

    private static final Map<UUID, Watch> WATCHED = new HashMap<>();

    private WorldBossLeash() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(WorldBossLeash::onTick);
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent e) -> {
            if (e.loadedFromDisk() && !e.getLevel().isClientSide() && e.getEntity().getPersistentData().getBoolean(TAG)
                    && !WATCHED.containsKey(e.getEntity().getUUID())) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> {
            for (Map.Entry<UUID, Watch> w : WATCHED.entrySet()) {
                ServerLevel level = e.getServer().getLevel(w.getValue().dim());
                Entity boss = level == null ? null : level.getEntity(w.getKey());
                if (boss != null) {
                    boss.discard();
                }
            }
            WATCHED.clear();
        });
    }

    // Watch this boss from now on (call it right after it is spawned).
    public static void watch(Entity boss) {
        if (!(boss.level() instanceof ServerLevel level)) {
            return;
        }
        boss.getPersistentData().putBoolean(TAG, true);
        WATCHED.put(boss.getUUID(), new Watch(level.dimension(), new long[] {level.getServer().getTickCount()}));
    }

    private static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (WATCHED.isEmpty() || server.getTickCount() % 20 != 0) {
            return;
        }
        long now = server.getTickCount();
        for (Iterator<Map.Entry<UUID, Watch>> it = WATCHED.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Watch> w = it.next();
            ServerLevel level = server.getLevel(w.getValue().dim());
            Entity boss = level == null ? null : level.getEntity(w.getKey());
            long[] lastNear = w.getValue().lastNear();
            if (boss != null && !boss.isAlive()) {
                it.remove();
                continue;
            }
            if (boss != null && level.getNearestPlayer(boss.getX(), boss.getY(), boss.getZ(), RANGE, false) != null) {
                lastNear[0] = now;
                continue;
            }
            if (now - lastNear[0] > LEAVE_TICKS) {
                // loaded: he goes now; in an unloaded chunk: no longer watched, so he is dropped when it loads
                if (boss != null) {
                    boss.discard();
                }
                it.remove();
            }
        }
    }
}
