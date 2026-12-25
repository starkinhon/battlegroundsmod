// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// The boss of the "jinwoo" soul (Stark 2026-12-25): the whole kit of power/powers/jinwoo. /summon soulsbattlegrounds:jinwoo.
// Its fighting: JinwooTactics and data/souls_bosses/jinwoo.json.
public class JinwooEntity extends SoulBoss {
    private JinwooTactics tactics;

    public JinwooEntity(EntityType<? extends JinwooEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new JinwooTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "jinwoo";
    }
}
