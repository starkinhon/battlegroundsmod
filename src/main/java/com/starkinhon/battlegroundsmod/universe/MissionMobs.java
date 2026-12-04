// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

// The enemies a mission, a daily trial, a wish or the path brings for one player (Stark 2026-12-04, second audit): they
// stay in Peaceful (mixin/MobPeacefulMixin), so a world in Peaceful can still finish every path. The creatures of the
// world (UniverseSpawns) are not marked and still keep out of Peaceful.
public final class MissionMobs {
    public static final String TAG = "souls_missao";

    private MissionMobs() {
    }

    // Marks one: it stays in Peaceful.
    public static void mark(Entity e) {
        e.addTag(TAG);
    }

    public static boolean kept(Mob mob) {
        var tags = mob.getTags();
        return !tags.isEmpty() && (tags.contains(TAG) || tags.contains("souls_naruto_run"))
                || mob.getPersistentData().getBoolean(com.starkinhon.battlegroundsmod.boss.EndBossLoot.WORLD_TAG);
    }
}
