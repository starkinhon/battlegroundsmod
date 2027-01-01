// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.Map;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Enkidu;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Portao;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;

import net.minecraft.world.entity.LivingEntity;

// How the Gilgamesh entity fights (Stark 2026-12-24): arrogant. He doesn't come at you: he stands far away, arms crossed, and
// tests you, and the longer it lasts and the more it hurts the worse he gets. Three stages (stage), never going back in the
// same fight:
//   0 TESTA    a weapon at a time, long pauses, stops to mock whoever he just threw. Doesn't dodge, doesn't step back.
//   1 IRRITADO walls of portals, the rain, the mirror against techniques, short combos.
//   2 CRUEL    everything, hardly a pause: long combos, the Vimana, and Ea at half life.
// Far is where he is strong. Close he has nothing but his fists (no technique starts under 4 blocks), so staying on him is how
// he is beaten. His way out is the King's wave (Shift+C), after taking a few blows, and until it recharges he has no other.
// Whoever hits him during the 6 s of the Enuma Elish stops it.
// How he holds you (Stark 2026-12-24, after a friend said he can't stun): two of the Gate's three weapons on the same body pin it
// (Portao.planPin) and Enkidu closes on it, or the spear when the chains are recharging; the chains also go for whoever is busy
// with a technique, and open again round whoever slipped out of the first ones. Not more often than PIN_GAP, so it is never one
// hold after another.
// The King's rain opens his anger and comes back whenever it is ready. The Porta dos Deuses opens in every fight that gets to
// PORTA_AT of his life or PORTA_TICKS of anger, with sky over him, and again only TREASURY_GAP later: nothing touches him in it.
final class GilgameshTactics extends TacticsBase {
    private static final int TESTA = 0, IRRITADO = 1, CRUEL = 2;
    private static final String FALA = "fala.soulsbattlegrounds.gilgamesh.";

    // Anger: this many ticks of fight fill it (1), and losing his whole life is worth WOUNDS.
    private static final double ANGER_TICKS = 2000, WOUNDS = .8;
    private static final double PORTA_AT = .6;
    private static final int PORTA_TICKS = 1100, TREASURY_GAP = 2400;
    // By stage: how often the Gate's weapons pin, and the least time between two holds.
    private static final double[] PIN = {.4, .85, 1};
    private static final int[] PIN_GAP = {360, 240, 180};
    // Between Ea and the Porta dos Deuses, so one never comes on top of the other.
    private static final int ULT_GAP = 500;
    private static final double IRRITADO_AT = .28, CRUEL_AT = .7;
    // This long without anyone to fight and he is calm again.
    private static final int CALM_DOWN = 600;
    // By stage: the distance he keeps, the pause between techniques, the cooldowns, how alert he is, the blows he puts up with
    // before the wave, and the chance of raising the mirror to a technique.
    private static final double[] KEEP = {14, 17, 20}, GAP = {2, 1.5, 1.1}, RECHARGE = {2.2, 2, 1.8}, ALERT = {.15, .6, 1};
    private static final double[] HOLD_RECHARGE = {1.4, 1.2, 1};
    private static final int[] PATIENCE = {5, 4, 3};
    private static final double[] MIRROR = {0, .35, .6};
    // Reach of someone "on him", and how long without a blow until he forgets the ones he took.
    private static final double ON_HIM = 6;
    private static final int FORGET = 60;
    private static final int MOCK_TICKS = 34, WAKE_EA_TICKS = 24;

    // How much each combo is wanted at each stage (the wave's and Ea's are started by act).
    private static final Map<String, double[]> COMBOS = Map.ofEntries(
            Map.entry("aula", new double[] {1.2, .2, 0}),
            Map.entry("cobaia", new double[] {1, .2, 0}),
            Map.entry("correntes_e_portao", new double[] {.3, 1.2, .7}),
            Map.entry("lanca_e_portao", new double[] {.2, 1.2, .8}),
            Map.entry("espelho_e_portao", new double[] {0, .8, .6}),
            Map.entry("rajada", new double[] {0, .7, 1.3}),
            Map.entry("chuva_e_portao", new double[] {0, .8, 1.2}),
            Map.entry("correntes_e_lanca", new double[] {0, 0, 1.4}),
            Map.entry("correntes_e_muro", new double[] {0, 0, 1.3}),
            Map.entry("lanca_e_chuva", new double[] {0, 0, 1.4}),
            Map.entry("chuva_e_correntes", new double[] {0, 1.2, 1.8}));

    private final GilgameshEntity king;
    private int stage = TESTA;
    private double elapsed;
    private double lowest = 1;
    private long lastAct = -1;
    private int blows;
    private int lastHurt;
    private long lastBlow;
    private long seenCast = -1;
    private long mirrorAt = -1;
    private long lastTreasury = -TREASURY_GAP;
    private long lastPin = -PIN_GAP[0];
    private int pinWait;
    private long lastUlt = -ULT_GAP;

    GilgameshTactics(GilgameshEntity boss) {
        super(boss);
        king = boss;
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        LivingEntity target = ai.target();
        boolean angrier = grow(ai);
        if (boss.getVehicle() instanceof Vimana) {
            // on the throne: the ship steers, shoots and throws itself; a dash or a blink would only drop him off it
            boss.getNavigation().stop();
            if (target != null) {
                boss.getLookControl().setLookAt(target, 30, 30);
            }
            return true;
        }
        if (Porta.running(boss)) {
            boss.getNavigation().stop();
            return true;
        }
        if (target == null) {
            return false;
        }
        countBlows(ai);
        watchCasts(ai, target);
        if (Portao.pinned(boss, target)) {
            pinWait = 14;
            lastPin = ai.now();
        }
        if (ai.usingMove()) {
            return false;
        }
        if (pinWait > 0) {
            pinWait--;
            if (hold(ai)) {
                pinWait = 0;
                ai.say("prendeu");
                return true;
            }
        }
        if (angrier) {
            BossFalas.sayNow(boss, FALA + (stage == CRUEL ? "cruel" : "irritado"));
        }
        // Too long on him, or the patience just ran out with someone there: everyone away.
        if (distance <= ON_HIM && (blows >= PATIENCE[stage] || angrier) && ai.isOff("onda") && wave(ai)) {
            return true;
        }
        if (mirrorAt >= 0 && ai.now() >= mirrorAt) {
            boolean late = ai.now() - mirrorAt > 8;
            mirrorAt = -1;
            if (!late && distance >= ON_HIM && ai.use("espelho")) {
                ai.say("espelho na tecnica");
                return true;
            }
        }
        boolean rested = ai.now() - lastUlt >= ULT_GAP;
        if (stage != TESTA && rested && ai.now() - lastTreasury >= TREASURY_GAP && (myLife <= PORTA_AT || elapsed >= PORTA_TICKS) && distance >= ON_HIM
                && sees && ai.combo() == null && random.nextInt(20) == 0 && Porta.fits(boss) && treasury(ai)) {
            lastTreasury = ai.now();
            // (counted from when it ends)
            lastUlt = ai.now() + Porta.TICKS;
            ai.say("porta dos deuses");
            return false;
        }
        if (stage == CRUEL && rested && myLife <= .5 && distance >= 12 && sees && ai.combo() == null && ai.isOff("enuma")
                && random.nextInt(30) == 0 && ai.startCombo("julgamento")) {
            lastUlt = ai.now();
            ai.say("acorda a ea");
            return false;
        }
        if (stage != TESTA && sees && ai.combo() == null && distance >= 8 && ai.now() - lastPin >= PIN_GAP[stage] && ai.busyTarget()
                && random.nextInt(6) == 0 && ai.use("enkidu")) {
            lastPin = ai.now();
            ai.say("correntes em quem carrega");
            return true;
        }
        if (stage != TESTA && sees && ai.combo() == null && distance >= 9 && ai.isOff("chuva") && random.nextInt(20) == 0
                && (ai.startCombo("chuva_e_correntes") || ai.use("chuva"))) {
            ai.say("chuva do rei");
            return ai.usingMove();
        }
        return false;
    }

    // The anger: time and wounds. True on the tick he gets to a worse stage.
    private boolean grow(SoulBossAI ai) {
        long now = ai.now();
        if (lastAct < 0 || now - lastAct > CALM_DOWN) {
            stage = TESTA;
            king.cruel(false);
            elapsed = 0;
            lowest = myLife;
            blows = 0;
            lastTreasury = now - TREASURY_GAP;
        } else {
            elapsed += now - lastAct;
        }
        lastAct = now;
        lowest = Math.min(lowest, myLife);
        double anger = elapsed / ANGER_TICKS + (1 - lowest) * WOUNDS;
        int next = anger >= CRUEL_AT ? CRUEL : anger >= IRRITADO_AT ? IRRITADO : TESTA;
        if (next <= stage) {
            return false;
        }
        stage = next;
        king.cruel(stage == CRUEL);
        return true;
    }

    private void countBlows(SoulBossAI ai) {
        if (boss.hurtTime > lastHurt && distance <= ON_HIM) {
            blows++;
            lastBlow = ai.now();
        } else if (blows > 0 && ai.now() - lastBlow > FORGET) {
            blows = 0;
        }
        lastHurt = boss.hurtTime;
    }

    // The wave and the Porta share the key: the wave's recharge doesn't hold the Treasury back.
    private boolean treasury(SoulBossAI ai) {
        // (the king of an incursion may come without it)
        if (!ai.has("porta")) {
            return false;
        }
        int[] cooldowns = boss.powerData().cooldowns;
        int slot = boss.spec().skills().get("porta").slot(), was = cooldowns[slot];
        cooldowns[slot] = 0;
        if (ai.startCombo("tesouro_inteiro")) {
            return true;
        }
        cooldowns[slot] = was;
        return false;
    }

    // Someone is pinned: the chains, or the spear from under them.
    private boolean hold(SoulBossAI ai) {
        return distance >= 5 && (distance <= 30 && ai.use("enkidu") || distance <= 32 && ai.use("lanca"));
    }

    private boolean wave(SoulBossAI ai) {
        String follow = stage == CRUEL && random.nextBoolean() ? "onda_e_correntes" : "onda_e_portao";
        boolean gone = stage != TESTA && (ai.startCombo(follow) || ai.startCombo("onda_e_portao")) || ai.use("onda");
        if (gone) {
            blows = 0;
            BossFalas.say(boss, FALA + "onda", 1200);
            ai.say("onda do rei");
        }
        // a combo's first step is run by the AI this same tick
        return gone && ai.usingMove();
    }

    // The target threw a technique from afar: the mirror, a human moment later, some of the times.
    private void watchCasts(SoulBossAI ai, LivingEntity target) {
        if (!target.hasData(ModAttachments.POWER)) {
            return;
        }
        PowerData their = target.getData(ModAttachments.POWER);
        if (seenCast < 0 || their.lastCastTime < seenCast) {
            seenCast = their.lastCastTime;
        }
        if (their.lastCastTime <= seenCast) {
            return;
        }
        seenCast = their.lastCastTime;
        boolean technique = their.lastCastSlot != PowerData.SLOT_STRONG && their.lastCastSlot != PowerData.SLOT_BARRAGE;
        if (technique && distance >= ON_HIM && random.nextDouble() < MIRROR[stage]) {
            mirrorAt = ai.now() + 5;
        }
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        if (combo) {
            double[] wanted = COMBOS.get(name);
            // (all of them are fought from afar)
            return wanted == null || distance < 5 ? 0 : score * wanted[stage] * jitter();
        }
        boolean crowded = enemies >= 2 || crowd >= 1;
        double m = 1;
        switch (name) {
            case "portao" -> m *= stage == TESTA ? 1.8 : 1;
            case "muro" -> m *= distance < 10 ? .2 : byStage(.15, 1.3, 1.2);
            case "enkidu" -> m *= byStage(.5, 1.4, 1.3);
            case "chuva" -> m *= (crowded ? 1.6 : 1) * byStage(0, 1, 1.2);
            case "lanca" -> m *= air ? 0 : byStage(1, 1, .9);
            // only when act says so
            case "onda", "enuma", "porta" -> m = 0;
            case "espelho" -> m *= strongFoe ? byStage(0, .5, .6) : 0;
            case "visao" -> m *= strongFoe && myLife <= .6 ? byStage(0, 1, 1.2) : 0;
            // (never to get away from someone who got to him)
            case "vimana" -> m *= distance < 8 ? 0 : byStage(0, .4, 1.7);
            case "forte" -> m *= counterReady(ai.target()) ? .15 : 1;
            default -> {
            }
        }
        return score * m * jitter();
    }

    private double byStage(double testa, double irritado, double cruel) {
        return stage == TESTA ? testa : stage == IRRITADO ? irritado : cruel;
    }

    @Override
    public Boolean step(SoulBossAI ai, String step, int stepAge) {
        LivingEntity target = ai.target();
        switch (step) {
            case "zomba" -> {
                // Stands there looking at who he just threw instead of finishing it: the opening to get to him.
                if (stepAge == 1) {
                    BossFalas.say(boss, FALA + "zomba", 700);
                }
                ai.halt();
                ai.lookAt(Combat.center(target), 20);
                ai.say("zomba");
                return stepAge >= MOCK_TICKS || distance <= ON_HIM;
            }
            case "recarrega" -> {
                // The Gate again, right away, inside a combo. Its last shot leaves the cooldown.
                boss.powerData().cooldowns[0] = 0;
                return true;
            }
            case "acorda_ea", "abre_porta" -> {
                if (stepAge == 1) {
                    BossFalas.sayNow(boss, FALA + ("acorda_ea".equals(step) ? "ea" : "porta"));
                }
                ai.halt();
                ai.lookAt(Combat.center(target), 20);
                return stepAge >= WAKE_EA_TICKS;
            }
            default -> {
                return null;
            }
        }
    }

    @Override
    public BossOrder.Order order(SoulBossAI ai, String name) {
        if ("portao".equals(name) && ai.now() - lastPin >= PIN_GAP[stage] && (ai.isOff("enkidu") || ai.isOff("lanca"))
                && random.nextDouble() < PIN[stage]) {
            Portao.planPin(boss);
        } else if ("portao".equals(name) || "muro".equals(name)) {
            Portao.plan(boss, "muro".equals(name));
        } else if ("enkidu".equals(name) && stage != TESTA) {
            Enkidu.planChase(boss);
        } else if ("porta".equals(name)) {
            Porta.plan(boss);
        }
        return null;
    }

    @Override
    public double keep(SoulBossAI ai) {
        return KEEP[stage];
    }

    // Testing you he doesn't move; annoyed he stands now and then; cruel he never stops.
    @Override
    public boolean still(SoulBossAI ai) {
        return stage == TESTA || stage == IRRITADO && distance > 8 && ai.now() / 80 % 2 == 0;
    }

    @Override
    public double alert(SoulBossAI ai) {
        return ALERT[stage];
    }

    @Override
    public double gap(SoulBossAI ai) {
        return GAP[stage];
    }

    @Override
    public double recharge(SoulBossAI ai, String name) {
        // (what holds and what falls from the sky come back sooner than the weapons)
        return switch (name) {
            case "enkidu", "chuva" -> HOLD_RECHARGE[stage];
            default -> RECHARGE[stage];
        };
    }

    @Override
    public String mood() {
        String[] names = {"testa", "irritado", "cruel"};
        return (boss.getVehicle() instanceof Vimana ? "vimana " : "") + names[stage] + " golpes " + blows + " " + kind.name().toLowerCase();
    }
}
