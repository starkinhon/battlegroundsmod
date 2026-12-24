// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Portao;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;

import net.minecraft.world.entity.LivingEntity;

// How the Gilgamesh entity fights (Stark 2026-12-24, the challenger of Uruk): from a distance, like a king. The Gate tapped
// all the time and the wall of 38 when the foe is far; Enkidu and the spear from mid range open the volleys; the rain falls
// on whoever stands still or on a crowd; close up the wave throws them away. The mirror goes up against a foe with
// techniques. The ship at mid fight, and it flies itself (Vimana). Enuma Elish is the ult at half life, from afar: whoever
// hits him during those 6 s stops it.
final class GilgameshTactics extends TacticsBase {
    GilgameshTactics(GilgameshEntity boss) {
        super(boss);
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        LivingEntity target = ai.target();
        if (boss.getVehicle() instanceof Vimana) {
            // on the throne: the ship steers, shoots and throws itself; a dash or a blink would only drop him off it
            boss.getNavigation().stop();
            if (target != null) {
                boss.getLookControl().setLookAt(target, 30, 30);
            }
            return true;
        }
        return false;
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        boolean crowded = enemies >= 2 || crowd >= 1;
        double m = 1;
        switch (name) {
            case "portao" -> m *= distance >= 5 ? 1.4 : 0.7;
            case "muro" -> m *= distance >= 12 ? 1.6 : 0.4;
            case "enkidu" -> m *= distance >= 4 && distance <= 28 ? 1.4 : 0.4;
            case "chuva" -> m *= (crowded ? 1.6 : 1) * (distance >= 10 ? 1.4 : 0.5);
            case "lanca" -> m *= air ? 0 : distance <= 30 ? 1.3 : 0;
            // (its first step is a punch, which the AI scores even without seeing the foe: he would chase forever)
            case "sai_de_perto" -> m *= sees && distance <= 5 ? 1.2 : 0;
            case "onda" -> m *= distance <= 6 ? 1.8 : 0.2;
            case "espelho" -> m *= strongFoe && distance >= 6 ? 1.2 : 0.3;
            case "visao" -> m *= strongFoe && myLife <= 0.7 ? 1 : 0.3;
            case "vimana" -> m *= myLife <= 0.8 ? distance >= 10 ? 1.6 : 1.2 : 0.2;
            case "enuma" -> m *= myLife > 0.5 ? 0 : distance >= 14 ? 1.7 : 0.4;   // it opens the arena in two: never the first move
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
        if ("portao".equals(name) || "muro".equals(name)) {
            Portao.plan(boss, "muro".equals(name));
        }
        return null;
    }

    @Override
    public String mood() {
        return (boss.getVehicle() instanceof Vimana ? "vimana " : myLife <= 0.5 ? "ea " : "rei ") + kind.name().toLowerCase();
    }
}
