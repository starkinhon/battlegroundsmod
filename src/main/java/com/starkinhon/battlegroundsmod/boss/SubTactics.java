// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.minecraft.world.entity.LivingEntity;

// The SubAlma bots' reading of their remade kits (Stark 2026-11-29: "o bot do Todo parece não estar sabendo que ele teve
// a técnica atualizada... faz isso com todos que tiveram a técnica atualizada"). SoulBossAI reads only distance,
// cooldowns and pressure, but a remade kit has moves that only work in a situation (Todo's V and B need one of his
// stones by him, Nobara's Resonance a nail in someone, the Bankai's V again is the Senkei...): the bot stood through the
// warning of a move that then failed, over and over, and never used the moves the kit is about.
// - can(): the move's own condition. False = it would fail now: it is never picked, a combo it opens is never picked,
//   and as a combo step it is skipped. It holds under /gamerule soulbotscaoticos too (chaos throws the plan away, not
//   the rules of the moves).
// - prefer() and think(): the plan (when a move is worth more; answers of its own, never on the same tick: they wait the
//   phase's reaction time like the rest of the AI). Off under chaos.
abstract class SubTactics extends TacticsBase {
    private long seenCast = Long.MIN_VALUE;
    // The target's last move seen: its slot and when it was seen.
    protected int castSlot = -1;
    protected long castAt = Long.MIN_VALUE;

    protected SubTactics(SoulBoss boss) {
        super(boss);
    }

    // The SubAlma whose kit was remade gets its reading; every other mob keeps the plain AI.
    static BossTactics of(SoulBoss boss) {
        return switch (boss.bossId()) {
            case "todo" -> new TodoTactics(boss);
            case "nanami" -> new SubKits.Nanami(boss);
            case "itadori" -> new SubKits.Itadori(boss);
            case "nobara" -> new SubKits.Nobara(boss);
            case "inumaki" -> new SubKits.Inumaki(boss);
            case "kakashi" -> new SubKits.Kakashi(boss);
            case "byakuya" -> new SubKits.Byakuya(boss);
            case "shikamaru" -> new SubKits.Shikamaru(boss);
            case "ino" -> new SubKits.Ino(boss);
            case "vegeta" -> new SubKits.Vegeta(boss);
            default -> null;
        };
    }

    // ---------------------------------------------------------------- what each kit says

    protected boolean can(SoulBossAI ai, String name) {
        return true;
    }

    protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
        return score;
    }

    protected boolean think(SoulBossAI ai, LivingEntity target) {
        return false;
    }

    protected Boolean ownStep(SoulBossAI ai, String step, int stepAge) {
        return null;
    }

    // ---------------------------------------------------------------- BossTactics

    @Override
    public final boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        watchCasts(ai);
        LivingEntity target = ai.target();
        if (target == null) {
            return false;
        }
        idle(ai);
        if (ai.chaos() || ai.usingMove() || Freeze.isFrozen(boss)) {
            return false;
        }
        return think(ai, target);
    }

    // Every tick before think (also under chaos and while a move plays).
    protected void idle(SoulBossAI ai) {
    }

    @Override
    public final double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        String first = combo ? opener(name) : name;
        if (first != null && !allowed(ai, first)) {
            return 0;
        }
        return ai.chaos() ? score : prefer(ai, name, combo, score);
    }

    @Override
    public final Boolean step(SoulBossAI ai, String step, int stepAge) {
        read(ai);
        if (!allowed(ai, step)) {
            // done, without casting it: the combo goes on to the next step
            return Boolean.TRUE;
        }
        return ownStep(ai, step, stepAge);
    }

    private boolean allowed(SoulBossAI ai, String name) {
        return !boss.spec().skills().containsKey(name) || ai.target() == null || can(ai, name);
    }

    private String opener(String combo) {
        BossSpec.Combo c = boss.spec().combos().get(combo);
        return c == null || c.passos().isEmpty() ? null : c.passos().get(0);
    }

    // ---------------------------------------------------------------- helpers

    // Starts a move now if the kit allows it.
    protected boolean go(SoulBossAI ai, String name, String why) {
        if (!ai.has(name) || !ai.isOff(name) || !can(ai, name) || !ai.use(name)) {
            return false;
        }
        ai.say(why);
        return true;
    }

    // The target is within the move's distances.
    protected boolean inRange(String name) {
        BossSpec.Skill skill = boss.spec().skills().get(name);
        return skill != null && distance >= skill.distanciaMin() && distance <= skill.distanciaMax();
    }

    private void watchCasts(SoulBossAI ai) {
        LivingEntity t = ai.target();
        if (t == null || !t.hasData(ModAttachments.POWER)) {
            return;
        }
        PowerData their = t.getData(ModAttachments.POWER);
        if (seenCast == Long.MIN_VALUE) {
            // what they did before the fight is not news
            seenCast = their.lastCastTime;
            return;
        }
        if (their.lastCastTime > seenCast) {
            seenCast = their.lastCastTime;
            castSlot = their.lastCastSlot;
            castAt = ai.now();
        }
    }

    // The target started a move a human's reaction ago (the phase's reacaoTicks, then a short window): time to answer it.
    protected boolean answering(SoulBossAI ai) {
        long ago = ai.now() - castAt;
        int r = Math.max(4, boss.fase().reacaoTicks());
        return ago >= r && ago <= r + 6;
    }

    // That move was a heavy one up close (a strong blow, a barrage) or an ult.
    protected boolean heavyCast() {
        return castSlot == PowerData.SLOT_STRONG || castSlot == PowerData.SLOT_BARRAGE || PowerData.isUlt(castSlot);
    }
}
