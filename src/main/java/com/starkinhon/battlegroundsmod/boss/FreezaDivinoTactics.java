// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.world.entity.LivingEntity;

// How the divine Freeza fights (the villains' tournament): the Death Beam and the Kienzan at mid range, the Telecinese
// and the Psycho Bomb on whoever is in reach, the Blitz da Cauda to punish whoever stands still close by, the island on
// runners. The big moves (Bola da Morte, Corte do Planeta, Dois Dedos) are his signature: if none came out for 12 s the
// next free turn goes to one of them, so the video always has them. The Supernova is the ult: at half his life it is the
// first big move he looks for until it goes out once.
final class FreezaDivinoTactics extends TacticsBase {
    private static final String[] BIG = {"bola", "corte", "dedos", "ilha"};
    private static final int BIG_GAP = 240;
    private long lastBig = Long.MIN_VALUE;
    private boolean novaDone;

    FreezaDivinoTactics(FreezaDivinoEntity boss) {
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
        if (lastBig == Long.MIN_VALUE) {
            // the first big move comes a few seconds into the fight
            lastBig = ai.now() - BIG_GAP + 100;
        }
        if (!novaDone && myLife <= 0.5 && ai.has("supernova") && ai.isOff("supernova") && boss.hasLineOfSight(target)) {
            if (ai.use("supernova")) {
                novaDone = true;
                lastBig = ai.now();
                ai.say("supernova");
                return true;
            }
        }
        if (ai.now() - lastBig >= BIG_GAP && boss.hasLineOfSight(target)) {
            int start = random.nextInt(BIG.length);
            for (int i = 0; i < BIG.length; i++) {
                String m = BIG[(start + i) % BIG.length];
                if (ai.has(m) && ai.isOff(m) && ai.use(m)) {
                    lastBig = ai.now();
                    ai.say("grande: " + m);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        double m = 1;
        switch (name) {
            case "beam" -> m *= distance >= 5 && distance <= 30 ? 1.4 : 0.5;
            case "tele" -> m *= distance <= 22 ? 1.3 : 0;
            case "kienzan" -> m *= distance >= 6 && distance <= 36 ? 1.3 : 0.5;
            case "psycho" -> m *= distance <= 20 ? (myLife <= 0.6 ? 1.4 : 1.0) : 0;
            case "blitz" -> m *= distance <= 16 ? 1.5 : 0.3;
            case "ilha" -> m *= distance >= 10 ? 1.3 : 0.6;
            case "bola", "corte", "dedos" -> m *= distance >= 8 ? 1.2 : 0.6;
            case "supernova" -> m *= myLife <= 0.5 ? 1.4 : 0.2;
            default -> {
            }
        }
        if ("forte".equals(name) && counterReady(ai.target())) {
            m *= 0.15;
        }
        return score * m * jitter();
    }

    @Override
    public String mood() {
        return (myLife <= 0.5 ? "furia " : "") + kind.name().toLowerCase();
    }
}
