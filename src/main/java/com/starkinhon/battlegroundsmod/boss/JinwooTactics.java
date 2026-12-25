// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Soltas;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Troca;

import net.minecraft.world.entity.LivingEntity;

// How the Jinwoo boss fights (Stark 2026-12-25): he likes it hand to hand, very fast, combo after combo, and keeps the shadows
// for when they are worth it: someone far, flying, running away or not alone. Now and then he wants it one on one.
// Four moods (mood):
//   CACA     the usual one: on top of the target, daggers, grabs, stepping out of its shadow. No shadows summoned.
//   DUELO    one on one: the shadows out go back to him, none is called, and he presses harder. Ends when it goes
//            badly (DUEL_LOSS of his life), takes too long, the target runs or someone else joins in.
//   EXERCITO the shadows go first (from RISEN to LEAD: he watches from LEAD_KEEP blocks), then he joins them, trading places with one.
//   MONARCA  low on life: everything, the two domains included. Never goes back in the same fight.
// What holds someone (the hands, the grab) never comes twice within HOLD_GAP, so nobody is locked in a loop.
final class JinwooTactics extends TacticsBase {
    private enum Mood { CACA, DUELO, EXERCITO, MONARCA }

    private static final String FALA = "fala.soulsbattlegrounds.jinwoo.";

    private static final double MONARCH_AT = .4;
    // The duel: how likely he opens the fight with one, the least time between two, how long it lasts, what ends it.
    private static final double DUEL_OPENING = .45, DUEL_AGAIN = .03, DUEL_LOSS = .22;
    private static final int DUEL_GAP = 900, DUEL_TICKS = 700;
    // Too far for him to be on it, and for how long before the shadows are called.
    private static final double FAR = 11;
    private static final int FAR_TICKS = 45, CLOSE_AGAIN = 100;
    // The named ones take some 100 ticks to come out of the ground (he fights on meanwhile); then they go first until LEAD.
    private static final int RISEN = 95, LEAD = 150;
    private static final double LEAD_KEEP = 9;
    private static final int HOLD_GAP = 360, ULT_GAP = 500, ULT_RETRY = 40;
    // After calling the shadows, answered or not: until then he fights with what is there instead of calling again.
    private static final int CALL_GAP = 200;
    // This long without anyone to fight and it is a new fight.
    private static final int CALM_DOWN = 600;

    // How much each combo is wanted in each mood: CACA, DUELO, EXERCITO, MONARCA.
    private static final Map<String, double[]> COMBOS = Map.ofEntries(
            Map.entry("lamina_curta", new double[] {1.3, 1.4, .5, .9}),
            Map.entry("finta", new double[] {.8, 1.4, .3, .7}),
            Map.entry("sombra_e_surra", new double[] {1.1, 1.2, .6, 1}),
            Map.entry("mao_e_surra", new double[] {1.1, 1.2, .6, 1}),
            Map.entry("maos_e_surra", new double[] {1, .7, 1.2, 1.3}),
            Map.entry("queima_e_surra", new double[] {1.2, 1, 1, 1.2}),
            Map.entry("soltas_e_surra", new double[] {1, 1, .6, 1.2}),
            Map.entry("mao_e_queima", new double[] {.8, .8, .7, 1.3}),
            Map.entry("exercito_e_queima", new double[] {0, 0, 1.6, 1.2}),
            Map.entry("exercito_e_maos", new double[] {0, 0, 1.6, 1.3}));

    private Mood mood = Mood.CACA;
    private long lastAct = -1;
    private long moodSince;
    private long duelEnded;
    private double duelLife = 1;
    private int farTicks;
    private int closeTicks;
    private long lastHold = -HOLD_GAP;
    private long lastUlt = -ULT_GAP;
    // The domain he started and hasn't been seen to open yet.
    private String ult;
    private long ledFrom = -CALL_GAP;
    private boolean domainUsed;
    private LivingEntity lastTarget;
    private long killedAt = -1;
    private List<LivingEntity> shadows = List.of();

    JinwooTactics(JinwooEntity boss) {
        super(boss);
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        LivingEntity target = ai.target();
        if (target == null) {
            return false;
        }
        long now = ai.now();
        if (lastAct < 0 || now - lastAct > CALM_DOWN) {
            open(now);
        }
        lastAct = now;
        if (now % 5 == 0) {
            shadows = Sombras.of(boss);
        }
        if (target != lastTarget) {
            killedAt = lastTarget != null && lastTarget.isDeadOrDying() ? now : -1;
            lastTarget = target;
        }
        farTicks = distance > FAR || air ? farTicks + 1 : 0;
        closeTicks = distance <= FAR && !air ? closeTicks + 1 : 0;
        change(now);
        if (ai.usingMove() || ai.combo() != null || ai.chaos()) {
            return false;
        }
        // Someone just fell: they get up on his side, before anything else (never in the middle of a duel).
        if (killedAt >= 0 && mood != Mood.DUELO) {
            boolean fresh = now - killedAt < 60;
            if (fresh && distance > 5 && ai.use("extracao")) {
                killedAt = -1;
                ai.say("levanta o morto");
                return true;
            }
            killedAt = fresh ? killedAt : -1;
        }
        if (ult != null) {
            // Hit out of the warning, or thrown in the air at the last moment: it never opened, so it is still owed.
            boolean opened = boss.powerData().cooldowns[boss.spec().skills().get(ult).slot()] > 0;
            if (opened) {
                domainUsed = true;
                BossFalas.sayNow(boss, FALA + "dominio");
            } else {
                lastUlt = now - ULT_GAP + ULT_RETRY;
            }
            ult = null;
        }
        // Only standing on the ground: that is where the domain opens.
        if (mood == Mood.MONARCA && now - lastUlt >= ULT_GAP && distance <= 24 && boss.onGround()) {
            // The first domain brings them all, the second makes the ones already up stronger.
            String domain = domainUsed && shadows.size() >= 3 ? "legiao" : "dominio";
            if (ai.use(domain)) {
                ult = domain;
                lastUlt = now;
                ai.say(domain);
                return true;
            }
        }
        if (mood == Mood.EXERCITO || mood == Mood.MONARCA) {
            if (calls(now) && ai.use("arsenal")) {
                BossFalas.say(boss, FALA + "sombras", 900);
                ai.say("chama as sombras");
                return true;
            }
            // One of them is already on the target and he isn't: he comes out where it stands.
            if (now - ledFrom > RISEN && distance > 6 && swapHelps(target) && random.nextInt(8) == 0 && ai.startCombo("troca_e_surra")) {
                ai.say("troca com a sombra");
                return false;
            }
        }
        // Busy with a technique out of punching reach: the grab cuts it short.
        if (distance >= 5 && sees && ai.busyTarget() && holds(now) && random.nextInt(6) == 0
                && (ai.startCombo("mao_e_surra") || ai.use("mao"))) {
            ai.say("puxa quem carrega");
            return ai.usingMove();
        }
        // Getting away from him: out of their own shadow.
        if (mood != Mood.EXERCITO && distance >= 7 && (fleeing || ai.punishing()) && random.nextInt(5) == 0 && ai.startCombo("queima_e_surra")) {
            ai.say("sai da sombra dele");
            return false;
        }
        return false;
    }

    // ---------------------------------------------------------------- the moods

    private void open(long now) {
        domainUsed = false;
        killedAt = -1;
        farTicks = 0;
        lastTarget = null;
        duelEnded = now - DUEL_GAP;
        mood = Mood.CACA;
        moodSince = now;
        if (enemies <= 1 && random.nextDouble() < DUEL_OPENING) {
            duel(now);
        }
    }

    private void change(long now) {
        if (mood == Mood.MONARCA) {
            return;
        }
        boolean outnumbered = enemies >= 2;
        if (mood == Mood.DUELO) {
            boolean losing = duelLife - myLife >= DUEL_LOSS;
            if (!losing && !outnumbered && farTicks < FAR_TICKS * 2 && now - moodSince < DUEL_TICKS) {
                return;
            }
            duelEnded = now;
            turn(myLife <= MONARCH_AT ? Mood.MONARCA : losing || outnumbered || farTicks > 0 ? Mood.EXERCITO : Mood.CACA, now);
            return;
        }
        if (myLife <= MONARCH_AT) {
            turn(Mood.MONARCA, now);
            return;
        }
        boolean needed = outnumbered || farTicks >= FAR_TICKS;
        if (mood == Mood.CACA && needed) {
            turn(Mood.EXERCITO, now);
        } else if (mood == Mood.EXERCITO && !needed && closeTicks >= CLOSE_AGAIN && (shadows.isEmpty() || now - moodSince > 400)) {
            turn(Mood.CACA, now);
        }
        // Someone alone, right in front of him, who has shown they can fight: he wants them for himself.
        if (now % 20 == 0 && !outnumbered && distance <= 8 && !air && strongFoe && theirLife > .15 && now - duelEnded >= DUEL_GAP
                && random.nextDouble() < DUEL_AGAIN) {
            duel(now);
        }
    }

    private void turn(Mood next, long now) {
        mood = next;
        moodSince = now;
    }

    private void duel(long now) {
        turn(Mood.DUELO, now);
        duelLife = myLife;
        Sombras.recall(boss);
        shadows = List.of();
        BossFalas.say(boss, FALA + "duelo", 1200);
    }

    // Free to hold someone again: not right after the last time.
    private boolean holds(long now) {
        return now - lastHold >= HOLD_GAP;
    }

    // Time to call the shadows: the mood for it, none of them out (the kit calls them only then), and not right after the last call.
    private boolean calls(long now) {
        return (mood == Mood.EXERCITO || mood == Mood.MONARCA) && shadows.isEmpty() && now - ledFrom >= CALL_GAP;
    }

    // The swap is allowed right now and leaves him on top of the target.
    private boolean swapHelps(LivingEntity target) {
        LivingEntity shadow = Troca.destination(boss);
        return shadow != null && shadow.distanceTo(target) <= 5;
    }

    // ---------------------------------------------------------------- what SoulBossAI asks

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        boolean holds = holds(ai.now());
        if (combo) {
            double[] wanted = COMBOS.get(name);
            if (wanted == null || name.startsWith("mao") && !holds || name.endsWith("maos") && !holds
                    || name.startsWith("exercito") && !calls(ai.now())) {
                return 0;
            }
            return score * wanted[mood.ordinal()] * jitter();
        }
        double m = switch (name) {
            // only when act says so
            case "dominio", "legiao", "extracao", "troca" -> 0;
            case "arsenal" -> calls(ai.now()) ? 3 : 0;
            case "danca" -> crowd >= 1 ? 1.4 : 1.1;
            case "mao" -> !holds ? 0 : air || fleeing ? 1.8 : 1;
            case "maos" -> !holds || air ? 0 : crowd >= 1 ? 1.6 : 1;
            case "queima" -> guarded ? 0 : distance >= 6 ? 1.6 : .6;
            case "soltas" -> Soltas.loose(boss) ? 0 : distance > 4 ? 1.2 : .7;
            case "forte" -> counterReady(ai.target()) ? .15 : 1.2;
            case "barragem" -> counterReady(ai.target()) ? .3 : 1.2;
            default -> 1;
        };
        return score * m * jitter();
    }

    @Override
    public Boolean step(SoulBossAI ai, String step, int stepAge) {
        if (!"espera_preso".equals(step)) {
            return null;
        }
        // The hands take a moment to close: he walks in meanwhile instead of punching the air.
        ai.lookAt(Combat.center(ai.target()), 40);
        return ai.stunned() || stepAge >= 16;
    }

    // Which shadows come out: the ones for the job.
    @Override
    public BossOrder.Order order(SoulBossAI ai, String name) {
        switch (name) {
            case "mao", "maos" -> lastHold = ai.now();
            case "arsenal" -> {
                ledFrom = ai.now();
                if (mood == Mood.MONARCA) {
                    Sombras.plan(boss, List.of("bellion", "beru", "igris"), 0, 0);
                } else if (air) {
                    Sombras.plan(boss, List.of("beru", "kaisel"), 0, 0);
                } else if (enemies >= 2 || crowd >= 1) {
                    Sombras.plan(boss, List.of("tank", "iron"), 6, 2);
                } else if (fleeing || distance > 20) {
                    Sombras.plan(boss, List.of("beru", "igris"), 0, 0);
                } else {
                    Sombras.plan(boss, List.of("igris", "tusk"), 0, 0);
                }
            }
            default -> {
            }
        }
        return null;
    }

    // While the shadows open the way he watches; any other time he is on top of the target.
    @Override
    public double keep(SoulBossAI ai) {
        return mood == Mood.EXERCITO && !shadows.isEmpty() && ai.now() - ledFrom >= RISEN && ai.now() - ledFrom < LEAD ? LEAD_KEEP : 0;
    }

    @Override
    public double alert(SoulBossAI ai) {
        return mood == Mood.DUELO ? 1.25 : 1;
    }

    @Override
    public double gap(SoulBossAI ai) {
        return switch (mood) {
            case DUELO -> 1.1;
            case MONARCA -> 1;
            default -> 1.5;
        };
    }

    @Override
    public String mood() {
        return mood.name().toLowerCase() + " sombras " + shadows.size() + " " + kind.name().toLowerCase();
    }
}
