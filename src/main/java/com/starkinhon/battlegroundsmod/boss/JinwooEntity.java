// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// The boss of the "jinwoo" soul (Stark 2026-12-25): the whole kit of power/powers/jinwoo. /summon soulsbattlegrounds:jinwoo.
// Its fighting: JinwooTactics and data/souls_bosses/jinwoo.json.
public class JinwooEntity extends SoulBoss {
    // His share of a divine boss's life and damage (Stark 2026-12-29): with all of it he won 94% of the fights against the other
    // divine souls; like this 74%, still the strongest. Less damage alone changes nothing, it is the life that does.
    private static final double VIDA = .6;
    private static final float DANO = .75f;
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
    protected double partVida() {
        return VIDA;
    }

    @Override
    public float partDano() {
        return DANO;
    }

    // His shadows go with him.
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide()) {
            Sombras.recall(this);
        }
    }

    @Override
    public String bossId() {
        return "jinwoo";
    }
}
