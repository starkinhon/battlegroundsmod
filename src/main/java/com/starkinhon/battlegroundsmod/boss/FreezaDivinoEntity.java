// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Freeza, entity of a divine soul, for the villains' tournament video (Stark 2026-12-05): the final form with his tail
// (the boss's body and renderer, so the tail whip and the half damage while he winds up come with it), fighting with the
// divine kit (power/powers/freezaboss/FzDivino). Not the end-game boss (no phase 2, no Namek falling apart, no loot, no
// flight lock), not a soul a player wears, no arena or challenge yet. Spawn egg or /summon soulsbattlegrounds:freeza_divino.
public class FreezaDivinoEntity extends FreezaTotalEntity {
    private FreezaDivinoTactics tactics;

    public FreezaDivinoEntity(EntityType<? extends FreezaDivinoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new FreezaDivinoTactics(this);
        }
        return tactics;
    }

    @Override
    public String flightLock() {
        return null;
    }

    @Override
    public String bossId() {
        return "freeza_divino";
    }
}
