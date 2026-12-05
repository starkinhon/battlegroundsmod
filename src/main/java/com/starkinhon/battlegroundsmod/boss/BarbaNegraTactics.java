// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra;
import com.starkinhon.battlegroundsmod.power.powers.barbanegra.Kaishin;
import com.starkinhon.battlegroundsmod.power.powers.barbanegra.Kurouzu;

// How the Barba Negra entity fights (Stark 2026-12-05, the villains' tournament): the Kurouzu from mid range pulls the
// foe into his hand (the seismic punch follows by itself), the Kaishin's fan from anywhere in front (charged longer the
// farther the foe), the Black Hole when the foe is close or there are many, then the Liberacao spits what it swallowed
// (only with a full bag). Shift+X and the Kaikyo on crowds and close; the Terremoto das Trevas is the ult at half life.
final class BarbaNegraTactics extends TacticsBase {
    BarbaNegraTactics(BarbaNegraEntity boss) {
        super(boss);
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        return false;
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        if (Kurouzu.holding(boss)) {
            return 0;
        }
        double m = 1;
        switch (name) {
            case "kurouzu" -> m *= distance >= 4 && distance <= 16 ? 1.6 : 0.4;
            case "kaishin" -> m *= distance <= 40 ? (distance >= 6 ? 1.4 : 1) : 0.3;
            case "black_hole" -> m *= (enemies >= 2 || crowd >= 1 ? 1.6 : 1) * (distance <= 18 ? 1.3 : 0.4);
            case "liberacao" -> {
                int kept = BarbaNegra.kept(boss);
                if (kept < 60) {
                    return 0;
                }
                m *= (kept >= 300 ? 1.7 : 1.1) * (distance >= 5 ? 1.2 : 0.6);
            }
            case "kaishin_chao" -> m *= (enemies >= 2 || crowd >= 1 ? 1.5 : 1) * (distance <= 12 ? 1.3 : 0.4);
            case "kaikyo" -> m *= (enemies >= 2 || crowd >= 1 ? 1.6 : 0.9) * (distance <= 30 ? 1.1 : 0.4);
            case "terremoto" -> m *= myLife <= 0.5 ? 1.6 : 0.6;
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
        if ("kaishin".equals(name)) {
            // far: held to the top (the fan of 70); mid: 0.6 s; near: a tap
            Kaishin.plan(boss, distance >= 30 ? 3 : distance >= 14 ? 2 : 1 + boss.getRandom().nextInt(2));
        }
        return null;
    }

    @Override
    public String mood() {
        return (myLife <= 0.5 ? "trevas " : "yami ") + kind.name().toLowerCase() + " (" + BarbaNegra.kept(boss) + " blocos)";
    }
}
