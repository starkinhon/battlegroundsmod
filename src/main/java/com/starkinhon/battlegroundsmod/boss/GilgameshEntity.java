// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Gilgamesh (Fate), the challenger of Uruk (Stark 2026-12-24): uses the whole kit (power/powers/gilgamesh). Fights in the
// Book of Challenges and the Dungeon; also /summon soulsbattlegrounds:gilgamesh. Its fighting: GilgameshTactics and
// data/souls_bosses/gilgamesh.json.
public class GilgameshEntity extends SoulBoss {
    private GilgameshTactics tactics;

    public GilgameshEntity(EntityType<? extends GilgameshEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new GilgameshTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "gilgamesh";
    }
}
