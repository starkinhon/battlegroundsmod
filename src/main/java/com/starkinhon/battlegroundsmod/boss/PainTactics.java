// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.powers.pain.Bansho;
import com.starkinhon.battlegroundsmod.power.powers.pain.Chibaku;

import net.minecraft.world.entity.LivingEntity;

// How the Pain entity fights (Stark 2026-12-05, the villains' tournament): the Deva Path's push and pull up close
// (Bansho Ten'in, then the Shinra Tensei in the face, the combo), the rods from mid range, Preta when the foe charges
// energy at him, Humano on whoever is close, Asura and the Tempestade on crowds. The moon (B held) goes up early in the
// fight and drops on the foe when it is big (or he is losing); the tap's dome is the punish. The village's Shinra is the
// ult at half life.
final class PainTactics extends TacticsBase {
    private long moonAt = -1;

    PainTactics(PainEntity boss) {
        super(boss);
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        LivingEntity target = ai.target();
        if (target == null || ai.usingMove()) {
            return false;
        }
        // Someone in the hand: the combo, right away (the Shinra out of the hand throws them through the house).
        if (Bansho.holding(boss) && ai.has("shinra") && ai.use("shinra")) {
            ai.say("bansho + shinra");
            return true;
        }
        // The moon up: drop it when it has grown (about 12 s) or when he is in trouble, with the foe in sight.
        if (Chibaku.moonUp(boss)) {
            if (moonAt < 0) {
                moonAt = ai.now();
            }
            long up = ai.now() - moonAt;
            if ((up >= 240 || myLife <= 0.35 && up >= 80) && boss.hasLineOfSight(target) && ai.use("cair")) {
                moonAt = -1;
                ai.say("chibaku: a lua cai");
                return true;
            }
        } else {
            moonAt = -1;
        }
        return false;
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        double m = 1;
        switch (name) {
            case "cair" -> {
                return 0;
            }
            case "lua" -> {
                if (Chibaku.moonUp(boss)) {
                    return 0;
                }
                m *= distance >= 8 ? 1.4 : 0.6;
            }
            case "redoma" -> {
                if (Chibaku.moonUp(boss)) {
                    return 0;
                }
                m *= distance <= 22 ? 1.3 : 0.5;
            }
            case "shinra" -> m *= distance <= 6 ? 1.6 : distance <= 14 ? 1 : 0.3;
            case "bansho" -> m *= distance >= 6 && distance <= 24 ? 1.5 : 0.5;
            case "hastes" -> m *= distance >= 5 && distance <= 26 ? 1.3 : 0.5;
            case "preta" -> m *= distance <= 3 ? 1.5 : strongFoe ? 1.2 : 0.6;
            case "humano" -> m *= distance <= 8 ? 1.4 : 0;
            case "asura" -> m *= (enemies >= 2 || crowd >= 1 ? 1.5 : 1) * (distance >= 6 ? 1.2 : 0.7);
            case "tempestade" -> m *= (enemies >= 2 || crowd >= 1 ? 1.6 : 1) * (distance <= 10 ? 1.3 : 0.4);
            case "vila" -> m *= myLife <= 0.5 ? 1.6 : 0.6;
            default -> {
            }
        }
        if ("forte".equals(name) && counterReady(ai.target())) {
            m *= 0.15;
        }
        return score * m * jitter();
    }

    @Override
    public BossOrder.Order order(SoulBossAI ai, String name) {
        if ("lua".equals(name)) {
            Chibaku.plan(boss, Chibaku.MOON);
        } else if ("redoma".equals(name)) {
            Chibaku.plan(boss, Chibaku.TAP);
        }
        return null;
    }

    @Override
    public String mood() {
        return (Chibaku.moonUp(boss) ? "lua no ceu " : "") + (myLife <= 0.5 ? "deus" : "dor") + " " + kind.name().toLowerCase();
    }
}
