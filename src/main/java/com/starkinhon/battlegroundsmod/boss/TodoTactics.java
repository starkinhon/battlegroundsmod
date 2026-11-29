// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Todo;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// How the Todo bot uses his remade kit (Stark 2026-11-29: "tá bem patão, não tá usando as functions da nova técnica").
// It used to fire the V and the B with no stone by him (the warning, then nothing, again and again), never used the
// Shift+Z or the Shift+X, and never swapped to get out of trouble. Now:
// - The stones are the kit: with few of them around he breaks the ground (X, Shift+X) first; with one by him the V and
//   the B are worth more, and the combos walk him to a stone (step "ir_pedra") before them.
// - Shift+Z (Soco Trocado) only with a stone between him and the target's side, where it goes.
// - Being beaten up, or a heavy blow / an ult coming from close: the clap and he swaps with one of his stones away from
//   the target (out of it, the stone left in his place). With no stone, against a heavy blow up close he swaps with the
//   attacker (they lose him for a moment: the next hit is a critical).
// - Fake clap (C) against a counter stance or someone busy; the Z to catch up with whoever runs.
final class TodoTactics extends SubTactics {
    // Where the next swap aims instead of the target (a stone), while that swap plays.
    private Vec3 swapAim;
    private long lastEscape = Long.MIN_VALUE;

    TodoTactics(SoulBoss boss) {
        super(boss);
    }

    @Override
    protected boolean can(SoulBossAI ai, String name) {
        return switch (name) {
            case "black_flash_pedra", "bloco_bala" -> Todo.botStoneNear(boss);
            case "soco_trocado" -> Todo.botStoneTowards(boss, ai.target().position());
            default -> true;
        };
    }

    @Override
    protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
        int around = Todo.botStoneCount(boss, 12);
        double m = 1;
        if (combo) {
            BossSpec.Combo c = boss.spec().combos().get(name);
            boolean makesStones = c != null && !c.passos().isEmpty() && ("quebra_chao".equals(c.passos().get(0)) || "salto".equals(c.passos().get(0)));
            if (makesStones) {
                m *= around == 0 ? 1.5 : around >= 8 ? 0.6 : 1;
            }
            return score * m * jitter();
        }
        switch (name) {
            case "black_flash_pedra", "bloco_bala", "soco_trocado" -> m *= 1.6;
            case "quebra_chao" -> m *= around == 0 ? 1.6 : around >= 8 ? 0.6 : 1;
            case "salto" -> {
                m *= around == 0 ? 1.4 : around >= 8 ? 0.7 : 1;
                m *= fleeing ? 1.5 : 1;
            }
            case "boogie" -> {
                m *= fleeing ? 1.5 : 1;
                m *= distance >= 8 ? 1.2 : 1;
            }
            case "palma_falsa" -> {
                m *= guarded ? 2 : 1;
                m *= ai.busyTarget() ? 1.3 : 1;
            }
            default -> {
            }
        }
        return score * m * jitter();
    }

    @Override
    protected void idle(SoulBossAI ai) {
        if (!ai.usingMove()) {
            swapAim = null;
        }
    }

    @Override
    protected boolean think(SoulBossAI ai, LivingEntity target) {
        if (!ai.has("boogie") || !ai.isOff("boogie") || ai.now() - lastEscape < 60) {
            return false;
        }
        boolean hit = answering(ai) && heavyCast() && distance <= 8;
        boolean beaten = ai.pressure() >= 2;
        if (!(hit || beaten) || random.nextDouble() > 0.6) {
            return false;
        }
        Entity stone = Todo.botEscapeStone(boss, target, 7, 24);
        if (stone != null) {
            swapAim = stone.position().add(0, stone.getBbHeight() * 0.5, 0);
            if (go(ai, "boogie", "troca com a pedra (fuga)")) {
                lastEscape = ai.now();
                return true;
            }
            swapAim = null;
            return false;
        }
        if (hit && distance <= 6 && go(ai, "boogie", "troca com quem ataca")) {
            lastEscape = ai.now();
            return true;
        }
        return false;
    }

    @Override
    public Vec3 aim(SoulBossAI ai, String name) {
        return "boogie".equals(name) ? swapAim : null;
    }

    // "ir_pedra": he walks to his closest stone until one is glued to him (the V and the B need it). None near, or too
    // long: the step is done and the combo's next move decides (skipped with no stone).
    @Override
    protected Boolean ownStep(SoulBossAI ai, String step, int stepAge) {
        if (!"ir_pedra".equals(step)) {
            return null;
        }
        if (Todo.botStoneNear(boss) || stepAge > 50) {
            return Boolean.TRUE;
        }
        Entity stone = Todo.botNearestStone(boss, 16);
        if (stone == null) {
            return Boolean.TRUE;
        }
        boss.getNavigation().moveTo(stone.getX(), stone.getY(), stone.getZ(), 1.3);
        return Boolean.FALSE;
    }

    @Override
    public String mood() {
        return "pedras " + Todo.botStoneCount(boss, 12) + (Todo.botStoneNear(boss) ? " (colada)" : "");
    }
}
