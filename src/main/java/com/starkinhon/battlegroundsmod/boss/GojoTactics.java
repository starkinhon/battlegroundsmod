// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Capture;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.gojo.Azul;
import com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid;
import com.starkinhon.battlegroundsmod.power.powers.gojo.Roxo;
import com.starkinhon.battlegroundsmod.power.powers.gojo.VazioRelampago;
import com.starkinhon.battlegroundsmod.skill.RoxoSpec;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// How the Gojo boss plays. SoulBossAI does the fighting; this reads the situation and tells it what Gojo would do.
//
// What he reads (once a tick): how far the target is, whether he sees them, whether they are in the air, running away,
// casting something, holding the Susanoo counter, how many are fighting him and how many stand next to the target,
// whether the world can be broken (gamerule soulsBlockDestruction), and WHO the target is (Madara, Bills, Aizen, another
// Gojo, a brawler like the Rubber Boy or the One Punch, someone with another power, or a plain mob or player).
//
// What he does with it:
// - Blue (Z): pulls whoever is in the air back down, pulls in whoever runs, sucks in groups (charged, chasing them or
//   parked and circling him), explodes on someone stunned (shot), keeps Aizen in place. Taps to bring a target into
//   his punches.
// - Red (X): a charged blast through a group standing in a line, from far away, through a wall (gamerule on), at a
//   Susanoo; a tap to blow off whoever is pressing him or a brawler up close; point blank at the end of his punches.
// - Red behind (Shift + X): to interrupt someone casting, to catch someone running, to finish someone low.
// - Purple (C): it takes five seconds to form, so only with room (far away, nobody hitting him) or when the target
//   can't move (stunned, caught in the domain); full size against groups and strong foes; erases cover.
// - Strong, barrage and the punch combos: when he is playing around, never into a Susanoo.
// - The beating (B, "surra"): on purpose in three moments (Stark 2026-12-29): the target just missed him, the target is
//   running off, or they have been trading blows up close for a while. Never into a guard; outside of these, rarely.
// - Infinity: an attack flying at him (a Katon, a meteor, a sphere, a Hakai ball) stops in the air before it touches
//   him, and he steps behind whoever threw it.
// - The ultimates, only at the end (Stark: "situações FINAIS, ultimate mesmo"): the Domain Expansion and the Unlimited
//   Purple (Blue at full charge parked on the target, then the Red at full charge into it) are only used when he is low
//   (30%), or half down against a strong foe, a crowd, or someone clearly winning; never one right after the other.
//   Rarely (Stark 2026-11-23: "só raramente, pra ele não virar um Deus") the domain comes after a Blue that holds the
//   target in place first (combo azul_e_dominio): one roll a minute in the final moment, about one in four.
//
// So it doesn't play the same twice: a style he switches every 20 to 40 seconds and at each phase (playing around,
// serious, hunting, artillery, picked by the situation but never certain), every charge and plan rolled within what
// the situation allows, a little jitter on every weight, and the AI's own randomness on top.
final class GojoTactics extends TacticsBase {
    private enum Style {
        BRINCANDO("brincando"), SERIO("serio"), CACADOR("cacador"), ARTILHEIRO("artilheiro");

        final String label;

        Style(String label) {
            this.label = label;
        }
    }

    // Least time between the two ultimates, and the Unlimited Purple's own wait.
    private static final int ULT_GAP = 600;
    private static final int IRRESTRITO_COOLDOWN = 3600;
    private static final int INFINITY_COOLDOWN = 50;
    private static final int INFINITY_HOLD = 40;
    private static final double INFINITY_RANGE = 4.5;

    private Style style;
    private int styleLeft;
    private int stylePhase = -1;
    private long lastUlt = -100_000;
    private long irrestritoAt;
    private int infinityCooldown;

    // When the Expansão de 0,2 s can be read again.
    private long flashReadyAt;

    // The Blue before the domain (azul_e_dominio): rolled once a minute while it is the final moment, so it stays rare.
    private static final int BLUE_DOMAIN_ROLL = 1200;
    private static final double BLUE_DOMAIN_CHANCE = 0.25;
    private long blueDomainRollAt = -100_000;
    private boolean blueDomain;

    // The beating: how far he starts it from, so the Blue still catches whoever moves during the warning.
    private static final double SURRA_REACH = 9.5;
    // the target's last move and last swing that still have to be judged (0 = none), and when he answers a miss
    private long seenCast = -1;
    private long castAt;
    private long swingAt;
    private boolean wasSwinging;
    private long answerAt = -1;
    // where the target was, to tell someone leaving from someone he himself moved away from
    private Vec3 targetWas;
    private LivingEntity seenTarget;
    private long targetWasAt;
    // free ticks (between his own moves) of trading blows up close, and how many of them he waits for this time
    private int trade;
    private int tradeLimit = 14;

    GojoTactics(GojoEntity boss) {
        super(boss);
    }

    // Time to end it: low on life, or half down against a strong foe, a crowd, or someone clearly winning. Against
    // Bills a little earlier (under 20% his Hakai erases). Never right after the other ultimate.
    private boolean finalMoment(SoulBossAI ai) {
        if (ai.now() - lastUlt < ULT_GAP) {
            return false;
        }
        if (myLife <= 0.3) {
            return true;
        }
        double gate = kind == Kind.BILLS ? 0.6 : 0.55;
        return myLife <= gate && (enemies >= 3 || strongFoe || theirLife - myLife >= 0.25);
    }

    // Whether, in this final moment, the domain comes after a Blue. One roll per BLUE_DOMAIN_ROLL ticks, kept in
    // between, so asking every decision doesn't make it likely.
    private boolean blueDomainRolled(SoulBossAI ai) {
        if (ai.now() >= blueDomainRollAt) {
            blueDomainRollAt = ai.now() + BLUE_DOMAIN_ROLL;
            blueDomain = random.nextDouble() < BLUE_DOMAIN_CHANCE;
        }
        return blueDomain;
    }

    // ---------------------------------------------------------------- style

    private void pickStyle() {
        double play = !strongFoe && myLife > 0.6 ? 1.2 : 0.3;
        double serious = 0.5 + (strongFoe ? 1 : 0) + (myLife < 0.5 ? 0.8 : 0);
        double hunt = 0.8 + (fleeing ? 0.6 : 0) + (kind == Kind.AIZEN ? 0.3 : 0);
        double artillery = 0.7 + (kind == Kind.LUTADOR ? 0.8 : 0) + (enemies >= 2 ? 0.5 : 0);
        double[] weights = {play, serious, hunt, artillery};
        if (style != null) {
            // Rarely the same one twice in a row.
            weights[style.ordinal()] *= 0.4;
        }
        double roll = random.nextDouble() * (weights[0] + weights[1] + weights[2] + weights[3]);
        Style picked = Style.ARTILHEIRO;
        for (Style s : Style.values()) {
            roll -= weights[s.ordinal()];
            if (roll <= 0) {
                picked = s;
                break;
            }
        }
        style = picked;
        styleLeft = 400 + random.nextInt(401);
    }

    private double styleWeight(String name) {
        boolean melee = melee(name);
        return switch (style) {
            case BRINCANDO -> melee ? 1.4 : technique(name) ? 0.6 : 1;
            case SERIO -> name.equals("roxo") ? 1.5 : name.equals("vermelho") ? 1.2 : melee ? 0.8 : 1;
            case CACADOR -> name.equals("azul") ? 1.3 : name.equals("vermelho_atras") || name.equals("azul_e_porrada")
                    || name.equals("azul_black_flash")
                    || name.equals("puxa_e_explode") ? 1.5 : 1;
            case ARTILHEIRO -> name.equals("vermelho") ? 1.4 : name.equals("roxo") ? 1.3 : name.equals("azul") ? 1.2 : melee ? 0.6 : 1;
        };
    }

    private static boolean melee(String name) {
        return switch (name) {
            case "forte", "barragem", "infinito", "teletransporte", "o_mais_forte", "porrada_e_vermelho" -> true;
            default -> false;
        };
    }

    private static boolean technique(String name) {
        return switch (name) {
            case "azul", "vermelho", "vermelho_atras", "azul_black_flash", "roxo" -> true;
            default -> false;
        };
    }

    // ---------------------------------------------------------------- BossTactics

    @Override
    public boolean act(SoulBossAI ai) {
        read(ai);
        if (infinityCooldown > 0) {
            infinityCooldown--;
        }
        coolDown();
        if (--styleLeft <= 0 || style == null || stylePhase != boss.phase()) {
            stylePhase = boss.phase();
            pickStyle();
        }
        ServerLevel level = Combat.level(boss);
        // The Infinity: whatever flies at him stops before it touches him, and he is somewhere else when it moves again.
        if (infinityCooldown == 0 && ai.now() % 2 == 0) {
            Destructible.Attack threat = Destructible.nearestThreat(level, boss, INFINITY_RANGE);
            if (threat != null) {
                Vec3 center = Combat.center(boss);
                Destructible.holdAround(level, center, INFINITY_RANGE, INFINITY_HOLD, boss);
                infinityCooldown = INFINITY_COOLDOWN;
                Fx.sound(level, center, SoundEvents.BEACON_DEACTIVATE, 1.2f, 1.8f);
                Fx.ring(level, Fx.dust(0x9FE6FF, 1.4f), center, 1.6, 36, 0);
                Fx.sphere(level, Fx.dust(0xFFFFFF, 0.8f), center, 1.4, 40);
                if (!ai.stepBehind()) {
                    blinkAway(ai, 8);
                }
                ai.say("Infinito");
                return true;
            }
        }
        // The Expansão de 0,2 s: a counter. He reads someone near him charging or in the middle of a move and snaps the
        // void open on them (not every time, so it stays a read and not a wall).
        if (ai.now() >= flashReadyAt && !ai.usingMove() && ai.now() % 4 == 0) {
            List<LivingEntity> around = Combat.inRadius(level, Combat.center(boss), VazioRelampago.radius(boss) - 1, boss);
            // Surrounded (3+ coming at him, players or any mob): the snap stuns the whole crowd at once.
            long hunters = around.stream().filter(e -> e instanceof Mob mob && mob.getTarget() == boss
                    || e == ai.target()).count();
            boolean crowd = hunters >= 3 && random.nextDouble() < 0.15;
            for (LivingEntity target : around) {
                if (crowd || VazioRelampago.busy(target) && random.nextDouble() < 0.5) {
                    flashReadyAt = ai.now() + 20;
                    if (PowerLogic.cast(boss, PowerData.SLOT_SHIFT_ULT)) {
                        flashReadyAt = ai.now() + VazioRelampago.COOLDOWN + 100;
                        ai.say("Expansao de 0,2 s");
                        return true;
                    }
                    break;
                }
            }
        }
        if (surra(ai)) {
            return true;
        }
        // Artillery: he doesn't let them stay on him; a blink back to his range.
        // (Not in chaos, gamerule soulbotscaoticos: no keeping distance.)
        if (style == Style.ARTILHEIRO && !ai.chaos() && !ai.usingMove() && ai.combo() == null && distance < 4 && blinkCooldown == 0
                && random.nextDouble() < 0.08 && blinkAway(ai, 9 + random.nextInt(5))) {
            ai.say("distancia");
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- the beating (B)

    // Reads its three moments every tick and starts it on one of them. True = started.
    private boolean surra(SoulBossAI ai) {
        LivingEntity target = ai.target();
        if (target != seenTarget) {
            seenTarget = target;
            seenCast = target.hasData(ModAttachments.POWER) ? target.getData(ModAttachments.POWER).lastCastTime : -1;
            castAt = swingAt = 0;
            answerAt = -1;
            targetWas = null;
            trade = 0;
        }
        boolean missed = missed(ai, target);
        boolean leaving = leaving(ai, target);
        boolean trading = trading(ai, target);
        // (someone his own punch just sent flying is out of reach before the warning ends)
        if (ai.chaos() || target.hurtTime > 4 || ai.usingMove() || !ai.has("surra") || !ai.isOff("surra") || distance > SURRA_REACH || !sees || guarded
                || Defense.isGuarding(target) || !Capture.canGrab(boss, target) || InfiniteVoid.insideAny(boss)) {
            return false;
        }
        String why = missed ? "Surra: errou" : leaving ? "Surra: fugindo" : trading ? "Surra: corpo a corpo" : null;
        if (why == null || !ai.use("surra")) {
            return false;
        }
        trade = 0;
        tradeLimit = 8 + random.nextInt(17);
        answerAt = -1;
        ai.say(why);
        return true;
    }

    // Whether the target's hit landed on him at or after that tick.
    private boolean hitSince(LivingEntity target, long tick, SoulBossAI ai) {
        return boss.getLastHurtByMob() == target && boss.tickCount - boss.getLastHurtByMobTimestamp() <= ai.now() - tick;
    }

    // A move of theirs (or a punch) that ended without touching him: he answers a moment later, not every time.
    private boolean missed(SoulBossAI ai, LivingEntity target) {
        if (target.hasData(ModAttachments.POWER)) {
            PowerData data = target.getData(ModAttachments.POWER);
            if (data.lastCastTime > seenCast) {
                seenCast = data.lastCastTime;
                castAt = data.lastCastTime;
            }
        }
        // Judged once they are done with it, and after what they threw had the time to get here.
        if (castAt > 0 && !ai.busyTarget() && ai.now() - castAt >= 12 + (long) distance) {
            if (ai.now() - castAt <= 80 && !hitSince(target, castAt, ai) && random.nextDouble() < 0.75) {
                answerAt = ai.now() + 2 + random.nextInt(5);
            }
            castAt = 0;
        }
        boolean swinging = target.swinging;
        if (swinging && !wasSwinging && distance <= 6 && facing(target)) {
            swingAt = ai.now();
        }
        wasSwinging = swinging;
        if (swingAt > 0 && ai.now() - swingAt >= 6) {
            if (castAt == 0 && ai.now() - swingAt <= 20 && !hitSince(target, swingAt, ai) && random.nextDouble() < 0.3) {
                answerAt = ai.now() + 1 + random.nextInt(4);
            }
            swingAt = 0;
        }
        return answerAt > 0 && ai.now() >= answerAt && ai.now() - answerAt <= 12;
    }

    private boolean facing(LivingEntity target) {
        Vec3 to = boss.position().subtract(target.position());
        Vec3 flat = new Vec3(to.x, 0, to.z);
        return flat.lengthSqr() < 1.0E-4 || flat.normalize().dot(Combat.flatLook(target)) > 0.5;
    }

    // Walking off by themselves: a quarter of a second of steps away from him, not a throw, a stun or a teleport.
    private boolean leaving(SoulBossAI ai, LivingEntity target) {
        Vec3 at = target.position();
        if (targetWas == null || ai.now() - targetWasAt > 8 || target.hurtTime > 0 || ai.stunned()) {
            targetWas = at;
            targetWasAt = ai.now();
            return false;
        }
        if (ai.now() - targetWasAt < 5) {
            return false;
        }
        Vec3 gone = at.subtract(targetWas);
        Vec3 away = at.subtract(boss.position());
        away = new Vec3(away.x, 0, away.z);
        double steps = away.lengthSqr() < 1.0E-4 ? 0 : gone.dot(away.normalize());
        targetWas = at;
        targetWasAt = ai.now();
        return distance > 3 && steps >= 0.8 && steps <= 4.5 && random.nextDouble() < (style == Style.CACADOR ? 0.75 : 0.5);
    }

    // Both of them hitting up close for a while: he grabs them in the middle of it.
    private boolean trading(SoulBossAI ai, LivingEntity target) {
        boolean near = distance <= 4.5;
        if (near && (ai.pressure() > 0 || target.hurtTime > 0 && target.getLastHurtByMob() == boss)) {
            trade++;
        } else if (!near && trade > 0 && ai.now() % 4 == 0) {
            trade--;
        }
        return near && trade >= tradeLimit && target.onGround();
    }

    @Override
    public double weigh(SoulBossAI ai, String name, boolean combo, double score) {
        read(ai);
        if (style == null) {
            pickStyle();
        }
        double m = 1;
        boolean stunned = ai.stunned();
        // Up in his own domain: everyone caught stands paralyzed on the floor and he walks it freely, so he goes to them
        // and hits; a Blue to pull them in is pointless there (Stark, 2026-11-09: "sempre jogar esse azul aleatório").
        boolean inVoid = InfiniteVoid.insideAny(boss);
        // Past this the Blue's tap would lock in the empty air between them.
        double tapReach = Azul.tapReach(boss.powerData().awakened);
        boolean blueOut = Azul.out(boss);
        switch (name) {
            case "dominio" -> {
                if (!finalMoment(ai)) {
                    return 0;
                }
                m = 4;
                m *= enemies >= 2 ? 1.5 : 1;
                m *= fleeing || distance > 12 ? 1.3 : 1;
                m *= theirLife < 0.15 && !strongFoe ? 0.3 : 1;
                // This time it comes after the Blue (the combo below): not straight.
                m *= blueDomainRolled(ai) ? 0.2 : 1;
                return score * m;
            }
            case "azul_e_dominio" -> {
                // The Blue holds them first, then the domain. Rare: only when the roll said so.
                if (!finalMoment(ai) || blueOut || !blueDomainRolled(ai) || !sees || distance > 30) {
                    return 0;
                }
                m = 5;
                m *= fleeing || air || distance > 8 ? 1.4 : 1;
                m *= theirLife < 0.15 && !strongFoe ? 0.3 : 1;
                return score * m;
            }
            case "roxo_irrestrito" -> {
                // Also the Unlimited Purple's own cooldown, the same one players wait (Roxo.irrestritoAllowed).
                if (!finalMoment(ai) || ai.now() < irrestritoAt || !Roxo.irrestritoAllowed(boss) || distance > 50) {
                    return 0;
                }
                m = 4;
                m *= enemies >= 2 || crowd >= 1 ? 1.6 : 1;
                m *= strongFoe ? 1.4 : 1;
                m *= theirLife < 0.15 && !strongFoe ? 0.3 : 1;
                return score * m;
            }
            case "azul" -> {
                if (blueOut) {
                    // One of his is still out: never a second one on top of it.
                    return 0;
                }
                m *= air ? 1.8 : 1;
                m *= fleeing || distance > 14 ? 1.6 : 1;
                m *= crowd >= 1 ? 1.5 : 1;
                m *= distance < 4 ? 0.6 : 1;
                m *= guarded ? 1.3 : 1;
                m *= kind == Kind.AIZEN ? 1.3 : 1;
                m *= kind == Kind.LUTADOR && distance < 6 ? 0.7 : 1;
                // Behind a wall it only reaches the wall.
                m *= !sees ? 0.4 : 1;
                // Paralyzed on the ground and next to him: a punch, not a Blue.
                m *= stunned && !air && distance < 6 ? 0.3 : 1;
                if (inVoid && !air) {
                    m *= crowd >= 1 ? 0.5 : stunned ? 0.05 : 0.3;
                }
            }
            case "surra" -> {
                // Its moments are read in act (surra): by chance it only comes now and then, so it is there when they do.
                m *= ai.chaos() ? 1 : Defense.isGuarding(ai.target()) ? 0 : 0.12;
            }
            case "vermelho" -> {
                m *= crowd >= 1 ? 1.8 : 1;
                m *= distance >= 5 && distance <= 22 ? 1.3 : distance > 40 ? 0.6 : 1;
                m *= kind == Kind.LUTADOR && distance < 5 ? 1.6 : 1;
                m *= guarded ? 1.6 : 1;
                m *= kind == Kind.MADARA ? 1.2 : 1;
                m *= !sees ? 1.4 : 1;
                m *= ai.pressure() >= 2 ? 1.5 : 1;
            }
            case "vermelho_atras" -> {
                m *= ai.busyTarget() ? 2.2 : 1;
                m *= fleeing ? 1.6 : 1;
                m *= theirLife < 0.3 ? 1.5 : 1;
                m *= guarded ? 1.5 : 1;
                m *= kind == Kind.AIZEN ? 1.3 : 1;
                m *= crowd >= 2 ? 0.6 : 1;
            }
            case "azul_black_flash" -> {
                // Pulls them in for the Black Flash: best on someone running, guarding or worn down, at mid range.
                m *= distance >= 4 && distance <= 16 ? 1.4 : distance < 3 ? 0.6 : 1;
                m *= fleeing ? 1.7 : 1;
                m *= guarded ? 1.5 : 1;
                m *= theirLife < 0.4 ? 1.4 : 1;
                m *= !sees ? 0.3 : 1;
                m *= crowd >= 2 ? 0.7 : 1;
                // In his domain he can just walk up to them.
                m *= inVoid && !air ? 0.5 : 1;
            }
            case "roxo" -> {
                // Five seconds to form: only with room, or when they can't get away.
                m *= distance < 8 && !stunned ? 0.3 : 1;
                m *= ai.pressure() > 0 ? 0.3 : 1;
                m *= stunned ? 2 : 1;
                m *= crowd >= 2 ? 1.6 : 1;
                m *= strongFoe ? 1.3 : 1;
                m *= !sees ? 1.5 : 1;
                m *= distance >= 15 ? 1.3 : 1;
                m *= kind == Kind.AIZEN && distance < 12 ? 0.5 : 1;
                m *= theirLife < 0.15 && !strongFoe ? 0.5 : 1;
            }
            case "azul_e_porrada" -> {
                if (blueOut) {
                    return 0;
                }
                m *= fleeing || distance > 10 ? 1.5 : 1;
                m *= guarded ? 0.2 : 1;
                m *= distance > tapReach ? 0.15 : 1;
                m *= inVoid && !air ? 0.15 : 1;
            }
            case "puxa_e_explode" -> {
                if (blueOut) {
                    return 0;
                }
                m *= crowd >= 1 ? 1.6 : 1;
                m *= air ? 1.4 : 1;
                m *= distance >= 6 && distance <= 20 ? 1.3 : 1;
                m *= distance > tapReach ? 0.2 : 1;
                m *= inVoid && !air && crowd == 0 ? 0.2 : 1;
            }
            case "porrada_e_vermelho", "infinito", "teletransporte", "o_mais_forte" -> {
                m *= guarded ? 0.2 : 1;
                m *= kind == Kind.LUTADOR ? 0.8 : 1;
            }
            default -> {
            }
        }
        m *= styleWeight(name);
        if (inVoid && melee(name)) {
            // His domain is where he finishes it with his own hands.
            m *= 1.5;
        }
        // A little noise, so even the same situation doesn't always end the same way.
        m *= 0.85 + 0.3 * random.nextDouble();
        return score * m;
    }

    @Override
    public BossOrder.Order order(SoulBossAI ai, String name) {
        read(ai);
        String combo = ai.combo();
        boolean stunned = ai.stunned();
        double bump = style == Style.SERIO ? 0.2 : style == Style.BRINCANDO ? -0.15 : 0;
        return switch (name) {
            case "dominio" -> {
                lastUlt = ai.now();
                yield null;
            }
            case "azul_irrestrito" -> {
                lastUlt = ai.now();
                irrestritoAt = ai.now() + IRRESTRITO_COOLDOWN;
                yield BossOrder.Order.charged(1, "IRRESTRITO");
            }
            case "vermelho_irrestrito" -> {
                yield new BossOrder.Order(true, 1, null, true);
            }
            case "azul" -> {
                // A tap only where it reaches them; farther it would lock in the empty air between them.
                double tapReach = Azul.tapReach(boss.powerData().awakened);
                boolean tapReaches = distance <= tapReach;
                if ("azul_e_dominio".equals(combo)) {
                    // Holds them where they stand for the domain: a tap locks on them, farther it chases them down.
                    yield tapReaches ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.5, 0.8, bump), "CHASE");
                }
                if ("puxa_e_explode".equals(combo) || "azul_e_porrada".equals(combo)) {
                    // Pulls them in for what comes next.
                    yield tapReaches ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.3, 0.6, bump), "CHASE");
                }
                if (air) {
                    yield BossOrder.Order.charged(range(0.6, 1, bump), "CHASE");
                }
                if (crowd >= 1) {
                    yield BossOrder.Order.charged(range(0.8, 1, bump), random.nextBoolean() ? "CHASE" : "PARK_THEN_ORBIT");
                }
                if (stunned) {
                    yield BossOrder.Order.charged(range(0.5, 1, bump), "SHOOT");
                }
                if (fleeing || distance > 14) {
                    yield tapReaches && random.nextDouble() < 0.45 ? BossOrder.Order.tap()
                            : BossOrder.Order.charged(range(0.4, 0.9, bump), "SHOOT");
                }
                if (distance < 5) {
                    yield random.nextDouble() < 0.6 ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.3, 0.7, bump), "PARK_THEN_ORBIT");
                }
                yield tapReaches && random.nextDouble() < (style == Style.BRINCANDO ? 0.5 : 0.3) ? BossOrder.Order.tap()
                        : BossOrder.Order.charged(range(0.3, 1, bump));
            }
            case "vermelho" -> {
                if ("porrada_e_vermelho".equals(combo)) {
                    yield BossOrder.Order.tap();
                }
                if ("puxa_e_explode".equals(combo)) {
                    yield BossOrder.Order.charged(range(0.35, 0.6, bump));
                }
                if (crowd >= 1) {
                    yield BossOrder.Order.charged(range(0.7, 1, bump));
                }
                if (stunned || guarded) {
                    yield BossOrder.Order.charged(range(0.6, 1, bump));
                }
                if (distance > 22) {
                    yield BossOrder.Order.charged(range(0.5, 1, bump));
                }
                if (distance < 8) {
                    yield BossOrder.Order.tap();
                }
                yield random.nextBoolean() ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.2, 0.7, bump));
            }
            case "azul_black_flash" -> {
                // Holds it in front of him for a heavier punch when they can't answer.
                if (stunned || theirLife < 0.35) {
                    yield BossOrder.Order.charged(range(0.6, 1, bump));
                }
                yield random.nextDouble() < 0.4 ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.2, 0.8, bump));
            }
            case "roxo" -> {
                if (stunned || crowd >= 2 || strongFoe && random.nextBoolean()) {
                    // The 200%.
                    yield BossOrder.Order.charged(range(0.7, 1, bump));
                }
                if (distance < 15 || fleeing || ai.pressure() > 0) {
                    yield BossOrder.Order.tap();
                }
                yield random.nextBoolean() ? BossOrder.Order.tap() : BossOrder.Order.charged(range(0.2, 1, bump));
            }
            default -> null;
        };
    }

    @Override
    public Vec3 aim(SoulBossAI ai, String name) {
        if ("vermelho_irrestrito".equals(name)) {
            Azul.Live blue = parkedBlue();
            return blue != null ? blue.pos() : null;
        }
        return null;
    }

    @Override
    public boolean throughWalls(SoulBossAI ai, String name) {
        read(ai);
        // With the world breakable the Red tunnels and the Purple erases its way to them.
        return breaks && distance <= 40 && ("vermelho".equals(name) || "roxo".equals(name));
    }

    @Override
    public Boolean step(SoulBossAI ai, String step, int stepAge) {
        if (!"esperar_azul".equals(step)) {
            return null;
        }
        read(ai);
        // The Unlimited Purple, between the Blue and the Red: he waits for his Blue to park on them, out of its pull.
        if (parkedBlue() != null) {
            return true;
        }
        if (stepAge > 90) {
            // It never parked (cut short, swallowed): no Purple this time.
            ai.dropCombo();
            return false;
        }
        ai.halt();
        ai.lookAt(Combat.center(ai.target()), 20);
        if (distance < 6 && blinkCooldown == 0) {
            blinkAway(ai, 10);
        }
        ai.say("esperando o Azul travar");
        return false;
    }

    @Override
    public String mood() {
        if (style == null) {
            return "";
        }
        return style.label + " " + kind.name().toLowerCase() + (readAt >= 0 && myLife <= 0.6 ? String.format(" vida %.0f%%", myLife * 100) : "");
    }

    // ---------------------------------------------------------------- moving

    private Azul.Live parkedBlue() {
        PowerData data = boss.powerData();
        RoxoSpec roxo = RoxoSpec.get(data.awakened);
        double min = roxo.irrestrito() != null ? roxo.irrestrito().cargaMin() : 2;
        return Azul.parkedBlue(boss, min);
    }
}
