// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Pain, the Deva Path (Naruto), for the villains' tournament video (Stark 2026-12-05): an entity of a divine soul that
// uses the whole kit (power/powers/pain), not a soul a player wears, no arena, challenge or soul drop yet. Spawn egg or
// /summon soulsbattlegrounds:pain. Its fighting: PainTactics and data/souls_bosses/pain.json.
public class PainEntity extends SoulBoss {
    private PainTactics tactics;

    public PainEntity(EntityType<? extends PainEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new PainTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "pain";
    }
}
