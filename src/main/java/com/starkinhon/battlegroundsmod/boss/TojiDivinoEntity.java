// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Toji, entity of a divine soul, for the villains' tournament video (Stark 2026-12-06: the boss reaches too far and
// destroys too much for the tournament). The boss's body, skin, spear and tactics (TojiEntity, TojiTactics), fighting
// with the divine kit (power/powers/toji/TjDivino): the same moves at a divine soul's reach, no warning on the ground, no
// screen effect, no half damage during his moves (TjDivino never calls Toji.armor). Not the end-game boss: no hunt in
// Jujutsu, no loot, no flight lock, no path progress. Spawn egg or /summon soulsbattlegrounds:toji_divino.
public class TojiDivinoEntity extends TojiEntity {
    public TojiDivinoEntity(EntityType<? extends TojiDivinoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean endBossLoot() {
        return false;
    }

    @Override
    public String flightLock() {
        return null;
    }

    @Override
    public String bossId() {
        return "toji_divino";
    }
}
