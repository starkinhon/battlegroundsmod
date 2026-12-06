// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Barba Negra (One Piece), for the villains' tournament video (Stark 2026-12-05): an entity of a divine soul that uses
// the whole kit (power/powers/barbanegra), not a soul a player wears, no arena, challenge or soul drop yet. Spawn egg or
// /summon soulsbattlegrounds:barbanegra. Its fighting: BarbaNegraTactics and data/souls_bosses/barbanegra.json.
public class BarbaNegraEntity extends SoulBoss {
    private BarbaNegraTactics tactics;

    public BarbaNegraEntity(EntityType<? extends BarbaNegraEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new BarbaNegraTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "barbanegra";
    }
}
