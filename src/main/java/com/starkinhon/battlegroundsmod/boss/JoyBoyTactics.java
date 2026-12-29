// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.Arrays;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Gigante;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;

import net.minecraft.world.entity.LivingEntity;

// How the Joy Boy boss fights (Stark, 2026-11-12; the two fights 2026-12-29: JoyBoyEntity):
// - Gear 2 (above 60%): fast and cheeky, Jet Pistol / Jet Gatling / Jet Bazooka, a tap now and then to mix it up.
// - Gear 4 Boundman (under 60%): mostly the G4 versions (Kong Gun, Kong Organ, Leo Bazooka, King Kong Gun), the G3 once
//   in a while (it shrinks him after: an opening on purpose).
// - The second fight: the Gear 5 until the end, with moves of its own (LuffyG5), each at its moment: see golpe. He comes
//   into it as the Giant (Gigante), and is the Giant once more when he is about to lose.
// Where there is no second fight (Modo X1, raised by Makima) the drums come at 25%, for a minute, and leave him starving.
// The Gear is a BossOrder for Luffy.press (the charge picks it). While he holds a key nothing else starts: the climb of
// the Gear is one move, not a stance he attacks from (Stark: no skill on top of another one).
final class JoyBoyTactics extends TacticsBase {
    private static final double G4_LIFE = 0.6, G5_LIFE = 0.25;
    // how long after the drums the Giant comes (ticks), once a Gear 5; from GIANT_LOW on when he is down to GIANT_LIFE
    private static final int GIANT_AFTER = 600, GIANT_LOW = 200, GIANT_AGAIN = 100;
    private static final double GIANT_LIFE = 0.35;
    // The Giant has time for one move and the Bajrang Gun: with less than this left it is the Bajrang Gun.
    private static final int GIANT_LAST = 170;
    // How long until he uses the same one again, by LuffyG5's numbers (the V is the Kaminari, or the Thor Rifle).
    private static final int[] AGAIN = {140, 200, 220, 200, 240, 200, 0, 0, 0, 0, 0, 0, 600, 600};
    // the Okaeshi: how far a skill of theirs is worth waiting for, how long after they used it, and how often he does it
    private static final double ANSWER_REACH = 14, ANSWER = 0.7;
    private static final int ANSWER_LATE = 14, BEATEN = 3, BEATEN_TICKS = 40;
    private boolean g5Used;
    private boolean inG5;
    private boolean giantAgain;
    private boolean giantUsed;
    private long g5Since;
    private boolean g4Said;
    private boolean fomeSaid;
    private long lastFight = -100_000;
    // the Gear 5's move he picked (LuffyG5), the last one, when each is ready again, which ones he already showed
    private int wants = -1;
    private int lastMove = -1;
    private final long[] readyAt = new long[AGAIN.length];
    private final boolean[] shown = new boolean[AGAIN.length];
    private int breath;
    private long giantTry;
    // what he is being hit with: their last skill he read, and the blows up close
    private long seenCast;
    private int seenHurt;
    private int beaten;
    private long beatenSince;

    private final JoyBoyEntity joy;

    JoyBoyTactics(JoyBoyEntity boss) {
        super(boss);
        joy = boss;
    }

    private int stage() {
        return Luffy.g5(boss) ? 2 : myLife > G4_LIFE ? 0 : 1;
    }

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        coolDown();
        LivingEntity target = ai.target();
        if (target == null) {
            return false;
        }
        if (!Luffy.g5(boss) && ai.now() - lastFight > 300 && boss.getHealth() >= boss.getMaxHealth() * 0.99f) {
            // A new fight, healed up: the drums can beat again.
            g5Used = false;
            g4Said = false;
        }
        lastFight = ai.now();
        if (Luffy.starving(boss)) {
            if (!fomeSaid) {
                fomeSaid = BossFalas.sayNow(boss, "fala.soulsbattlegrounds.luffy.fome");
            }
        } else {
            fomeSaid = false;
        }
        if (Luffy.holding(boss)) {
            // Climbing a Gear: he stays on it (and looks at them) until he lets go.
            ai.lookAt(Combat.center(target), 20);
            ai.say("segurando o Gear");
            return true;
        }
        if (Luffy.g5(boss)) {
            listen(ai, target);
        }
        if (ai.usingMove() || Freeze.isFrozen(boss)) {
            return false;
        }
        if (inG5 != Luffy.g5(boss)) {
            inG5 = !inG5;
            if (inG5) {
                entra(ai);
            }
        }
        // The Tambores, where there is no second fight: at a quarter of his life, once a fight, the moment he is free.
        if (!joy.temSegunda() && !g5Used && myLife <= G5_LIFE && !Luffy.g5(boss) && !Luffy.starving(boss) && ai.has("gear5")
                && ai.use("gear5")) {
            ai.say("tambores da libertacao");
            return true;
        }
        if (!Luffy.g5(boss)) {
            return false;
        }
        giantUsed |= Gigante.is(boss);
        // Into the Gear 5 for a while: the Giant, with the key that would do nothing else there. (Under a roof it doesn't go
        // off: he tries again later.)
        long since = ai.now() - g5Since;
        boolean low = since > GIANT_LOW && myLife < GIANT_LIFE;
        if ((joy.segunda() ? (joy.deveGigante() || low && !giantAgain) && !Gigante.is(boss) : !giantUsed && (since > GIANT_AFTER || low)) && ai.now() >= giantTry
                && LuffyG5.pode(boss, Combat.level(boss)) && ai.has("gear5") && ai.use("gear5")) {
            giantTry = ai.now() + GIANT_AGAIN;
            giantAgain = joy.segunda() && !joy.deveGigante();
            joy.pagouGigante();
            ai.say("gigante");
            return true;
        }
        // (Chaos has no plan: the keys are rolled like any other move.)
        return !ai.chaos() && golpe(ai, target);
    }

    // ---------------------------------------------------------------- the Gear 5's own moves

    // The Gear 5 has just started.
    private void entra(SoulBossAI ai) {
        g5Since = ai.now();
        giantUsed = giantAgain = false;
        giantTry = 0;
        wants = lastMove = -1;
        seenCast = ai.now();
        beaten = 0;
        Arrays.fill(readyAt, 0);
        Arrays.fill(shown, false);
    }

    // Reads what is coming at him, every tick of the Gear 5.
    private void listen(SoulBossAI ai, LivingEntity target) {
        int hurt = boss.getLastHurtByMobTimestamp();
        if (hurt != seenHurt) {
            seenHurt = hurt;
            if (boss.getLastHurtByMob() == target && distance <= 5) {
                if (ai.now() - beatenSince > BEATEN_TICKS) {
                    beatenSince = ai.now();
                    beaten = 0;
                }
                beaten++;
            }
        }
    }

    // There is a blow to give back: a skill they just used (after a human moment), something shot at him, or a beating.
    private boolean blowComing(SoulBossAI ai, LivingEntity target) {
        if (!sees || distance > ANSWER_REACH) {
            return false;
        }
        long cast = target.hasData(ModAttachments.POWER) ? target.getData(ModAttachments.POWER).lastCastTime : -1;
        if (cast > seenCast && ai.now() - cast >= boss.fase().reacaoTicks()) {
            seenCast = cast;
            if (ai.now() - cast <= ANSWER_LATE && random.nextDouble() < ANSWER) {
                return true;
            }
        }
        if (beaten >= BEATEN) {
            beaten = 0;
            return ai.now() - beatenSince <= BEATEN_TICKS && random.nextDouble() < ANSWER;
        }
        return ai.now() % 4 == 0 && ai.shotComing() && random.nextDouble() < ANSWER;
    }

    // The next move, if it is time for one. He says it with the key it is on (order), so its warning is that key's.
    private boolean golpe(SoulBossAI ai, LivingEntity target) {
        boolean giant = Gigante.is(boss);
        if (!LuffyG5.pode(boss, Combat.level(boss))) {
            breath = 6 + random.nextInt(30);
            return false;
        }
        if (!giant && ready(ai, LuffyG5.SC) && blowComing(ai, target)) {
            return go(ai, LuffyG5.SC, "okaeshi");
        }
        if (giant) {
            long left = Gigante.falta(boss);
            if (left > 0 && left < GIANT_LAST) {
                return go(ai, LuffyG5.SV, "bajrang gun");
            }
        }
        if (breath > 0) {
            breath--;
            return false;
        }
        int move = giant ? asGiant(ai) : asGear5(ai, target);
        return move >= 0 && go(ai, move, "gear 5: " + move);
    }

    private int asGear5(SoulBossAI ai, LivingEntity target) {
        double[] w = new double[AGAIN.length];
        boolean stunned = ai.stunned(), open = stunned || ai.busyTarget() || ai.punishing();
        double d = distance;
        // Straight through whatever is between them, or after someone running: nothing else gets there.
        w[LuffyG5.SZ] = d < 8 || d > 42 || !sees && !breaks ? 0 : (d > 14 ? 2 : 0.5) * (fleeing ? 1.8 : 1) * (sees ? 1 : 3);
        if (sees) {
            // the arm that bends after them: whoever is far, up in the air or getting away
            w[LuffyG5.Z] = d > 28 ? 0 : (d < 4 ? 0.4 : 1.2) * (fleeing ? 1.5 : 1) * (air ? 1.6 : 1);
            // the tentacles sweep all round him: up close, better with more of them there
            w[LuffyG5.X] = d > 8.5 ? 0 : 1.4 * (stunned ? 1.5 : 1) * (enemies > 1 ? 1.4 : 1);
            // the palms close where they stand: on someone held still, or a group, never in the air
            w[LuffyG5.C] = d < 4 || d > 15 ? 0 : 1.1 * (open ? 1.6 : 1) * (crowd > 0 ? 1.5 : 1) * (air ? 0.3 : 1);
            // the uppercut takes a moment to come: an opening right in front of him
            w[LuffyG5.SX] = d > 6.5 ? 0 : 1.1 * (open ? 2 : 0.7) * (air ? 0.4 : 1) * (counterReady(target) ? 0.3 : 1);
            // the lightning is long to throw: from afar, or on someone who can't leave
            w[LuffyG5.V] = d > 40 || d < 6 && !stunned ? 0 : 0.8 * (stunned ? 1.8 : 1) * (d > 12 ? 1.4 : 1);
        }
        return choose(ai, w);
    }

    private int asGiant(SoulBossAI ai) {
        double[] w = new double[AGAIN.length];
        boolean held = ai.stunned() || air;
        double d = distance;
        if (sees && Gigante.falta(boss) > 0) {
            // the fist follows them on the ground; the rope takes whoever is in reach; the rifle is a line, for afar
            w[LuffyG5.Z] = d > 26 ? 0 : 1.2 * (air ? 0.5 : 1);
            w[LuffyG5.C] = d > 16 ? 0 : 1.2 * (held ? 1.6 : 1);
            w[LuffyG5.V] = d < 8 || d > 46 ? 0 : (d > 16 ? 1.8 : 0.8) * (fleeing ? 1.5 : 1) * (crowd > 0 ? 1.4 : 1);
        }
        return choose(ai, w);
    }

    private int choose(SoulBossAI ai, double[] w) {
        double total = 0;
        for (int i = 0; i < w.length; i++) {
            if (w[i] > 0) {
                // the ones he hasn't shown yet come first
                w[i] = !ready(ai, i) ? 0 : w[i] * (shown[i] ? 1 : 1.7) * (i == lastMove ? 0.3 : 1);
            }
            total += w[i];
        }
        return total <= 0 ? -1 : pick(w, -1);
    }

    private boolean ready(SoulBossAI ai, int move) {
        return ai.now() >= readyAt[move] && ai.isOff(key(move));
    }

    private static String key(int move) {
        return switch (move) {
            case LuffyG5.Z, LuffyG5.SZ -> "pistol";
            case LuffyG5.X, LuffyG5.SX -> "gatling";
            case LuffyG5.C, LuffyG5.SC -> "bazooka";
            default -> "especial";
        };
    }

    private boolean go(SoulBossAI ai, int move, String say) {
        wants = move;
        if (!ai.use(key(move))) {
            return false;
        }
        ai.say(say);
        return true;
    }

    // The Gear 5's moves share keys, so each keeps its own recharge here and the key is free at once.
    @Override
    public double recharge(SoulBossAI ai, String name) {
        if (wants < 0 || !Luffy.g5(boss) || !key(wants).equals(name)) {
            return 1;
        }
        // (the Giant's Z and C are not the Gear 5's)
        readyAt[wants] = ai.now() + (Gigante.is(boss) ? AGAIN[LuffyG5.V] : AGAIN[wants]);
        shown[wants] = !Gigante.is(boss);
        lastMove = wants;
        breath = 20 + random.nextInt(30);
        wants = -1;
        return 0;
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        if (Luffy.holding(boss) || "gear5".equals(name)) {
            // (The drums only come from act, at their moment.)
            return 0;
        }
        if (Luffy.g5(boss) && !ai.chaos() && !"forte".equals(name) && !"barragem".equals(name)) {
            // (So do the Gear 5's moves: here only the plain blows are left.)
            return 0;
        }
        double m = 1;
        boolean stunned = ai.stunned();
        switch (name) {
            case "pistol" -> {
                m *= distance >= 6 ? 1.4 : 1;
                m *= fleeing ? 1.6 : 1;
            }
            case "gatling" -> {
                m *= distance <= 7 ? 1.4 : 0.7;
                m *= stunned ? 1.5 : 1;
                m *= crowd >= 1 ? 1.3 : 1;
            }
            case "bazooka" -> {
                m *= distance <= 6 ? 1.5 : 1;
                m *= ai.pressure() > 1 ? 1.4 : 1;
            }
            case "especial" -> {
                m *= stunned ? 1.8 : 1;
                m *= air ? 1.3 : 1;
                m *= stage() == 2 ? 1.3 : 1;
            }
            default -> {
            }
        }
        if (Luffy.starving(boss)) {
            // Spent after the Gear 5: he barely manages the plain punches.
            m *= combo || "forte".equals(name) || "barragem".equals(name) ? 0.8 : 0.5;
        } else if (stage() == 0) {
            // Gear 2: the quick stuff, more combos.
            m *= combo ? 1.2 : 1;
        } else {
            m *= "forte".equals(name) || "barragem".equals(name) ? 0.8 : 1.15;
        }
        if ("forte".equals(name) && counterReady(ai.target())) {
            m *= 0.15;
        }
        m *= jitter();
        return score * m;
    }

    @Override
    public BossOrder.Order order(SoulBossAI ai, String name) {
        read(ai);
        return switch (name) {
            case "pistol", "gatling", "bazooka", "especial" -> {
                if (Luffy.g5(boss)) {
                    yield wants < 0 ? null : LuffyG5.ordem(wants);
                }
                int gear = gear();
                if (gear == 3 && !g4Said) {
                    g4Said = BossFalas.say(boss, "fala.soulsbattlegrounds.luffy.gear4", 0);
                }
                yield gear == 0 ? BossOrder.Order.tap() : BossOrder.Order.charged(gear / 3.0);
            }
            case "gear5" -> {
                if (!g5Used) {
                    BossFalas.sayNow(boss, "fala.soulsbattlegrounds.luffy.gear5");
                }
                g5Used = true;
                yield null;
            }
            default -> null;
        };
    }

    // The Gear this blow is thrown in (0 tap, 1 G2, 2 G3, 3 G4).
    private int gear() {
        double r = random.nextDouble();
        if (stage() == 0) {
            return r < 0.7 ? 1 : 0;
        }
        return r < 0.6 ? 3 : r < 0.75 ? 2 : 1;
    }

    @Override
    public String mood() {
        String s = Luffy.g5(boss) ? "gear 5" : Luffy.starving(boss) ? "com fome" : stage() == 0 ? "gear 2" : "gear 4";
        return s + " " + kind.name().toLowerCase();
    }
}
