// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.AirCombat;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.AirPath.Move;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;
import com.starkinhon.battlegroundsmod.skill.StaminaSpec;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The hand to hand of the air fight, remade (forja/combate-aereo-v2, the page Stark played on 2026-12-31: "justo, justo,
// colocando os sons e efeitos do mod, acho q vai ficar legal"). Every blow travels along one continuous path until the
// fist or the foot touches (AirPath), played by the clients at their own frame rate; nobody blinks from place to place.
// - The combo (click): jab, cross, belly, spinning kick, then the end asked for by the keys: the long kick that sends them
//   through whatever is in the way, the uppercase (Space) or the slam into the ground (Shift). A click on someone thrown
//   goes after them, twice at most, and nobody takes more than LONGEST hits in a row.
// - Forte: round the other's back, breaking the guard, the long kick.
// - The grab (guard + click): spun round by the ankles, thrown where the camera points on the next click.
// - Two blows meeting: the punch exchange across the sky; clicking on each clash decides who wins it.
// - Ctrl while being beaten: the burst, for stamina. A dodge right before the hit opens a counter.
// Players and the flying souls (boss/AirCombat) throw the same blows. The guard and the parry are the mod's (Defense).
public final class AirDuel {
    private static final Move[] COMBO = {Move.JAB, Move.DIRETO, Move.CORPO, Move.GIRATORIO};
    // farther than this a punch only swings
    private static final double REACH = 12;
    // most hits in a row before the victim is thrown clear
    private static final int LONGEST = 13;
    private static final int CHASES = 2;
    // stamina (%): going after someone thrown, bursting out of a combo
    private static final double CHASE_COST = 6, BURST_COST = 14;
    // ticks a click waits for the blow before it to end
    private static final int QUEUE = 7;
    private static final int EXCHANGE_EVERY = 120;
    // a soul's strength behind the same blows (its tier scales it again, like its blows on the ground)
    private static final float SOUL = 1.6f;

    // What a fighter is doing
    private static final class Fighter {
        Blow blow;
        // the combo: next hit, and until when it goes on
        int step;
        long stepUntil;
        // a click kept for the end of the blow, and until when
        long queued = -1;
        // the end the keys ask for
        int dir;
        long clicked = -100;
        long exchangeAt = -1000;
        long grabAt = -1000;
        // a counter open until then (a dodge just in time)
        long counterUntil = -1;
        // holding someone by the ankles
        Hold hold;
        // taking it: hits in a row, times chased, until when it is in someone's hands, thrown until, untouchable until
        int hits, chased;
        long hurtUntil = -1, thrownUntil = -1, safeUntil = -1;
        boolean grabbed, slammed;
        Vec3 thrown = Vec3.ZERO;
        long thrownAt;
        float drag;
        // where it has to be each tick (the exchange)
        List<Vec3> trail;
        int trailAt;
    }

    private static final class Blow {
        LivingEntity target;
        Move move;
        AirPath path;
        int pre, age;
        // where the target has been, tick by tick (see gap)
        final java.util.ArrayDeque<Vec3> seen = new java.util.ArrayDeque<>();
        boolean near, landed, breaks, rush, warned, done;
        float force = 1;
    }

    private static final class Hold {
        LivingEntity held;
        double start;
        Vec3 from;
        int age;
        boolean let, done;
        Vec3 aim;
    }

    // How a blow is thrown. reach: from any distance; around: round the back; breaks: the guard doesn't stop it; rush: the
    // speeding run; pre: ticks of the run before the blow itself; warn: ticks with the arm pulled back, for the other to
    // see it coming; force: share of the damage.
    public record How(boolean reach, boolean around, boolean breaks, boolean rush, int pre, int warn, float force) {
        public static final How PLAIN = new How(false, false, false, false, 0, 0, 1);
    }

    private static final Map<LivingEntity, Fighter> FIGHTERS = new WeakHashMap<>();

    private AirDuel() {
    }

    private static Fighter of(LivingEntity e) {
        return FIGHTERS.computeIfAbsent(e, k -> new Fighter());
    }

    public static void clear() {
        FIGHTERS.clear();
    }

    public static void forget(LivingEntity e) {
        FIGHTERS.remove(e);
    }

    private static long now(LivingEntity e) {
        return e.level().getGameTime();
    }

    private static Vec3 center(LivingEntity e) {
        return Combat.center(e);
    }

    private static void toAll(LivingEntity e, net.minecraft.network.protocol.common.custom.CustomPacketPayload packet) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, packet);
    }

    private static void say(LivingEntity e, String key) {
        if (e instanceof ServerPlayer p) {
            p.displayClientMessage(Component.translatable("message.soulsbattlegrounds." + key), true);
        }
    }

    // ------------------------------------------------------------------ asked by the others

    // In the middle of a blow, a grab or the exchange: it moves by the path, nothing else steers it.
    public static boolean busy(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && (f.blow != null || f.hold != null || f.trail != null);
    }

    // The combo's victim right now: hurt or thrown.
    public static boolean open(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && f.hurtUntil >= now(e);
    }

    public static boolean thrown(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && f.thrownUntil >= now(e);
    }

    public static boolean holding(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && f.hold != null;
    }

    public static boolean grabbed(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && f.grabbed;
    }

    public static int hitsTaken(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f == null || f.hurtUntil < now(e) ? 0 : f.hits;
    }

    public static int timesChased(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f == null ? 0 : f.chased;
    }

    // Where a soul moved by a blow, a grab or the exchange goes this tick (its feet), or null: it moves by itself.
    public static Vec3 guide(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        if (f == null) {
            return null;
        }
        if (f.trail != null) {
            return f.trail.get(Math.min(f.trailAt, f.trail.size() - 1));
        }
        if (f.hold != null) {
            return e.position();
        }
        if (f.grabbed) {
            for (Map.Entry<LivingEntity, Fighter> o : FIGHTERS.entrySet()) {
                Hold h = o.getValue().hold;
                if (h != null && h.held == e && o.getKey() != null) {
                    return AirPath.held(o.getKey().position(), h.start, h.age + 1, h.from);
                }
            }
        }
        Blow b = f.blow;
        if (b != null && b.near && !b.landed) {
            return e.position().add(b.path.step(b.age + 1, e.position(), b.target.position()));
        }
        return null;
    }

    // ------------------------------------------------------------------ the player's keys

    public static void input(ServerPlayer player, int dir, Vec3 push) {
        of(player).dir = Mth.clamp(dir, -1, 1);
        if (!Flight.flying(player) || !Double.isFinite(push.x + push.y + push.z)) {
            return;
        }
        double speed = push.length();
        boolean fast = AirFight.dashing(player) || Flight.boosting(player);
        if (speed < 6 || !AirFight.active(player) && !fast) {
            return;
        }
        if (speed > 70) {
            push = push.scale(70 / speed);
        }
        int lead = 3 + Math.min(5, Math.round(player.connection.latency() / 50f));
        Hurl.tunnel(Combat.level(player), player, push.scale(0.05), lead, fast && push.y < -0.35 * speed);
    }

    // A click in the air fight.
    public static boolean click(LivingEntity e, LivingEntity target) {
        Fighter f = of(e);
        long now = now(e);
        f.clicked = now;
        if (f.trail != null) {
            return true;
        }
        if (f.hold != null) {
            if (f.hold.age >= 5) {
                f.hold.let = true;
            }
            return true;
        }
        if (!e.isAlive() || Freeze.isFrozen(e) || !Stun.canAttack(e)) {
            return false;
        }
        if (f.blow != null) {
            f.queued = now + QUEUE;
            return true;
        }
        if (e.getData(ModAttachments.POWER).busyTicks > 0) {
            return false;
        }
        if (Defense.isGuarding(e)) {
            return grab(e, target, 0, 1);
        }
        return next(e, target, 0, 1);
    }

    // The next blow of the combo. warn, force: the souls' (How).
    public static boolean next(LivingEntity e, LivingEntity target, int warn, float force) {
        Fighter f = of(e), o = of(target);
        long now = now(e);
        double far = e.distanceTo(target);
        f.queued = -1;
        if (f.counterUntil >= now) {
            f.counterUntil = -1;
            f.step = 0;
            return attack(e, target, Move.EMPURRA, new How(true, false, false, false, 0, 0, force));
        }
        if (o.thrownUntil >= now && !o.slammed && far > 2.4) {
            if (o.chased >= CHASES) {
                say(e, "air_escaped");
                return false;
            }
            if (!Stamina.pay(e, CHASE_COST)) {
                say(e, "air_no_stamina");
                return false;
            }
            o.chased++;
            f.step = 1;
            f.stepUntil = now + 40;
            int pre = Mth.clamp((int) Math.round(far / 60 * 20), 3, 9);
            // the throw brakes so it is caught up with
            double left = Math.exp(-o.drag * (now - o.thrownAt) * 0.05);
            carry(target, o, o.thrown.scale(left), pre + Move.GIRATORIO.hit + 3, 4.5f);
            Fx.sound(Combat.level(e), e.position(), ModSounds.VOO_BOOM.get(), 0.7f, 1.2f);
            return attack(e, target, Move.GIRATORIO, new How(true, false, false, true, pre, 0, force));
        }
        if (now > f.stepUntil) {
            f.step = 0;
        }
        f.stepUntil = now + 26;
        int n = f.step++;
        if (n >= COMBO.length) {
            f.step = 0;
            return attack(e, target, f.dir > 0 ? Move.GANCHO : f.dir < 0 ? Move.MARTELO : Move.CHUTAO, new How(false, false, false, false, 0, 0, force));
        }
        return attack(e, target, COMBO[n], new How(false, false, false, false, 0, n == 0 && o.hurtUntil < now ? warn : 0, force));
    }

    // The run's own blow (the ki dash, the soul's Investida): the cross, and the combo goes on from there.
    public static boolean opener(LivingEntity e, LivingEntity target, int warn, float force) {
        Fighter f = of(e);
        f.step = 1;
        f.stepUntil = now(e) + 40;
        return attack(e, target, Move.DIRETO, new How(true, false, false, true, warn > 0 ? 0 : 1, warn, force));
    }

    // Free to throw the next one: nothing going on, or the blow landed and its fist is coming back.
    public static boolean ready(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f == null || f.trail == null && f.hold == null && !f.grabbed && (f.blow == null || f.blow.landed && f.blow.age >= f.blow.pre + f.blow.move.free);
    }

    // The end a soul picks for its combo.
    public static void end(LivingEntity e, int dir) {
        of(e).dir = dir;
    }

    public static boolean grab(LivingEntity e, LivingEntity target, int warn, float force) {
        Fighter f = of(e);
        long now = now(e);
        double far = e.distanceTo(target);
        if (now - f.grabAt < 28 || far > 12) {
            return false;
        }
        f.grabAt = now;
        Defense.stop(e);
        if (target instanceof SoulBoss boss && boss.isBoss()) {
            // the big ones are not carried about
            say(e, "air_no_grab");
            return false;
        }
        int pre = far > 3 ? Mth.clamp((int) Math.round(far / 45 * 20), 2, 6) : 0;
        return attack(e, target, Move.AGARRA, new How(true, false, true, false, Math.max(pre, warn), warn, force));
    }

    // Forte: round the back, through the guard.
    public static boolean around(LivingEntity e, LivingEntity target, int warn, float force) {
        of(e).step = 0;
        return attack(e, target, Move.CHUTAO, new How(true, true, true, false, Math.max(4, warn), warn, force));
    }

    // ------------------------------------------------------------------ a blow

    public static boolean attack(LivingEntity e, LivingEntity target, Move move, How how) {
        if (!e.isAlive() || !target.isAlive() || e.level() != target.level() || !Stun.canAttack(e)) {
            return false;
        }
        Fighter f = of(e);
        if (f.trail != null || f.hold != null || f.grabbed || f.blow != null && !f.blow.landed) {
            return false;
        }
        ServerLevel level = Combat.level(e);
        PowerData data = e.getData(ModAttachments.POWER);
        double far = e.distanceTo(target);
        Blow b = new Blow();
        b.target = target;
        b.move = move;
        b.near = how.reach() || far < REACH;
        int run = b.near ? Math.max(move.hit, (int) Math.ceil(far / 46 * 20)) : move.hit;
        b.pre = Math.max(how.pre(), how.warn()) + run - move.hit;
        b.breaks = how.breaks();
        b.rush = how.rush();
        b.force = how.force();
        b.warned = how.warn() > 0;
        int ticks = b.pre + move.hit;
        int flags = (how.around() ? AirPath.AROUND : 0) | (how.rush() ? AirPath.RUSH : 0) | (level.random.nextBoolean() ? AirPath.RIGHT : 0);
        Vec3 speed = e instanceof SoulBoss boss && boss.air() != null ? boss.air().velocity() : Vec3.ZERO;
        b.path = new AirPath(move, ticks, flags, e.position(), speed, target.position(), e.getLookAngle());
        f.blow = b;
        Defense.stop(e);
        CombatMode.attack(e);
        Stamina.gain(e, StaminaSpec.get().ganhoGolpePct());
        data.busyTicks = Math.max(data.busyTicks, ticks + 1);
        int interrupts = data.interrupts;
        if (b.near) {
            toAll(e, new ModPayloads.AirBlow(e.getId(), target.getId(), move.ordinal(), ticks, flags));
            // the way there, broken open before they get to it (a player's body runs a ping ahead of the server's)
            Vec3 from = e.position();
            for (int i = 2; i <= ticks; i += 2) {
                Vec3 to = b.path.at(i, target.position());
                Hurl.tunnel(level, e, from, to);
                from = to;
            }
        }
        if (b.warned) {
            // the arm pulled back, a glint on the fist: the moment to guard, parry or dodge
            SubCommon.pose(e, move.pose() + "_aviso");
            Vec3 hand = center(e).add(target.position().subtract(e.position()).normalize().scale(0.5)).add(0, 0.5, 0);
            DbCommon.hit(level, hand, 0.55f, Db.WHITE);
            SubCommon.sound(level, hand, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f, 1.7f);
        } else if (b.pre > 0) {
            SubCommon.pose(e, "ar.arrancada");
            Fx.sound(level, e.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 0.7f);
        }
        if (target instanceof SoulBoss boss && boss.air() != null) {
            boss.air().attacked(e, ticks);
        }
        Tasks.add(age -> {
            if (f.blow != b) {
                return true;
            }
            b.age = age;
            b.seen.addFirst(target.position());
            if (!e.isAlive() || !target.isAlive() || e.level() != target.level() || data.interrupts != interrupts || Freeze.isFrozen(e)
                    || !b.landed && Stun.is(e)) {
                cut(e, f, b);
                return true;
            }
            if (age == b.pre) {
                SubCommon.pose(e, move.pose());
                Fx.sound(level, e.position(), move.strong ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 0.5f, move.strong ? 0.6f : 1.5f);
            }
            // a player's body gets there a ping later on the server: a few ticks more before it counts as a miss
            if (!b.landed && age >= ticks && (!b.near || age >= ticks + (e instanceof ServerPlayer ? 5 : 0) || gap(e, target, b) <= move.dist + room(e, target))) {
                b.landed = true;
                land(level, e, f, b);
                if (f.blow != b) {
                    return true;
                }
            }
            if (b.landed && age >= b.pre + move.free && f.queued >= now(e) && Stun.canAttack(e)) {
                f.blow = null;
                next(e, target, 0, b.force);
                return true;
            }
            if (age >= b.pre + move.end) {
                f.blow = null;
                return true;
            }
            return false;
        }, () -> {
            if (f.blow == b) {
                cut(e, f, b);
            }
        });
        return true;
    }

    private static void cut(LivingEntity e, Fighter f, Blow b) {
        f.blow = null;
        f.queued = -1;
        f.step = 0;
        e.getData(ModAttachments.POWER).busyTicks = 0;
        toAll(e, new ModPayloads.AirBlow(e.getId(), -1, 0, 0, 0));
    }

    // Everything a victim's fighter had going on ends.
    private static void drop(LivingEntity e, Fighter f) {
        if (f.blow != null) {
            cut(e, f, f.blow);
        }
        if (f.hold != null) {
            letGo(e, f);
        }
    }

    private static void missed(ServerLevel level, LivingEntity e, Fighter f) {
        f.step = 0;
        SkillSounds.play(level, ComboSpec.get().sons(), "erro", 0, 0, where -> Combat.handPos(e), List.of());
    }

    // How far the two are. A player hits what is on their own screen, where everyone else is drawn a few ticks and a ping
    // late: so against the places the target passed in that time.
    private static double gap(LivingEntity e, LivingEntity t, Blow b) {
        double d = e.distanceTo(t);
        if (e instanceof ServerPlayer p) {
            int back = 6 + Math.min(8, p.connection.latency() / 25);
            for (Vec3 was : b.seen) {
                if (back-- <= 0) {
                    break;
                }
                d = Math.min(d, was.distanceTo(e.position()));
            }
        }
        return d;
    }

    // A player's place on the server is a ping old, so there is some room.
    private static double room(LivingEntity e, LivingEntity t) {
        return 1.2 + (e instanceof ServerPlayer p ? Math.min(3, p.connection.latency() / 40.0) + 0.6 : 0)
                + (t instanceof ServerPlayer p ? Math.min(3, p.connection.latency() / 40.0) + 0.6 : 0);
    }

    private static void land(ServerLevel level, LivingEntity e, Fighter f, Blow b) {
        LivingEntity t = b.target;
        Fighter o = of(t);
        Move move = b.move;
        long now = now(e);
        if (!b.near || gap(e, t, b) > move.dist + room(e, t)) {
            missed(level, e, f);
            return;
        }
        if (AirFight.dodging(t) || Intangible.untouchableBy(t, e) || o.safeUntil >= now || o.trail != null) {
            if (AirFight.dodging(t) && t instanceof ServerPlayer) {
                // dodged just in time: the counter
                of(t).counterUntil = now + 18;
                say(t, "air_counter");
                SubCommon.sound(level, t.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4f, 1.6f);
            }
            missed(level, e, f);
            return;
        }
        Vec3 dir = center(t).subtract(center(e));
        dir = dir.lengthSqr() < 1.0E-4 ? Combat.flatLook(e) : dir.normalize();
        // fist against fist
        Blow other = o.blow;
        if (other != null && !other.landed && other.target == e && other.age >= other.pre && !b.breaks && !other.breaks
                && now - f.exchangeAt > EXCHANGE_EVERY && now - o.exchangeAt > EXCHANGE_EVERY && (t instanceof ServerPlayer || t instanceof SoulBoss)) {
            exchange(level, e, t);
            return;
        }
        Defense.Result guard = Defense.check(t, e);
        if (guard == Defense.Result.BLOCK && b.breaks) {
            Defense.breakGuard(t, e);
        } else if (guard != Defense.Result.NONE && move == Move.AGARRA) {
            // caught reaching in: the parry beats the grab
            Defense.effects(t, e, "parry");
            Stun.apply(e, 25, true);
            AirFight.throwAway(e, dir.scale(-7), 8);
            return;
        } else if (guard == Defense.Result.BLOCK && (b.rush || move == Move.MARTELO)) {
            // the big ones on a guard leave whoever threw them open
            AirFight.guardPunish(level, t, e, move == Move.MARTELO ? "martelo" : "investida");
            Combat.hurtBasic(e, t, damage(e, move) * b.force * 0.15f);
            return;
        }
        if (move == Move.AGARRA) {
            seize(level, e, f, t, o, b);
            return;
        }
        if (o.hurtUntil < now) {
            o.hits = 0;
            o.chased = 0;
        }
        float scale = Math.max(0.35f, 1 - o.hits * 0.06f);
        boolean hit = Combat.hurtBasic(e, t, damage(e, move) * b.force * scale);
        if (Defense.blockedThisTick(t)) {
            // the guard already answered (chip damage, or the parry that leaves the attacker open)
            f.step = 0;
            if (guard == Defense.Result.PARRY) {
                AirFight.throwAway(e, dir.scale(-6), 8);
                SubCommon.pose(e, "ar.dor_b");
                f.blow = null;
            } else {
                AirFight.throwAway(t, dir.scale(move.strong ? 9 : 4), 3);
            }
            return;
        }
        if (!hit) {
            missed(level, e, f);
            return;
        }
        drop(t, o);
        o.hits++;
        if (o.hits == 6 && t instanceof SoulBoss boss && boss.air() != null && boss.air().hard() && level.random.nextFloat() < 0.35f) {
            breakOut(t, e);
            return;
        }
        Stamina.gain(e, StaminaSpec.get().ganhoAcertoPct());
        Melee.markHit(e, t);
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.onPunchLanded(e, t);
        show(level, e, t, move, dir);
        int stop = move == Move.MARTELO ? 3 : move.strong ? 2 : 1;
        Vec3 d = dir;
        switch (move) {
            case CHUTAO -> throwOff(e, t, new Vec3(d.x, d.y * 0.5 + 0.06, d.z).normalize().scale(46), 34, 0.9f, stop, "ar.voa");
            case EMPURRA -> throwOff(e, t, new Vec3(d.x, d.y * 0.5 + 0.12, d.z).normalize().scale(20), 18, 2.2f, stop, "ar.voa");
            case GANCHO -> throwOff(e, t, new Vec3(d.x * 4, 25, d.z * 4), 18, 1.7f, stop, "ar.sobe");
            case MARTELO -> {
                o.slammed = true;
                o.thrownUntil = now + 60;
                o.hurtUntil = now + 60;
                SubCommon.pose(t, "ar.desce");
                Tasks.later(stop, () -> {
                    if (t.isAlive()) {
                        AirFight.slam(level, e, t);
                    }
                });
            }
            default -> {
                if (o.hits >= LONGEST) {
                    // nobody is beaten forever
                    o.chased = 9;
                    throwOff(e, t, d.scale(30), 12, 1.7f, stop, "ar.voa");
                    o.safeUntil = now + 26;
                    return;
                }
                boolean big = b.rush;
                int hurt = big ? 13 : 10;
                if (t instanceof SoulBoss boss && boss.isBoss()) {
                    hurt = Math.round(hurt * 0.7f);
                }
                o.hurtUntil = now + hurt;
                o.thrownUntil = -1;
                o.slammed = false;
                Stun.apply(t, hurt);
                SubCommon.pose(t, move == Move.JAB ? "ar.dor_e" : move == Move.DIRETO ? "ar.dor_d" : "ar.dor_b");
                AirFight.throwAway(t, d.scale(move == Move.GIRATORIO ? 6 : 3.2), hurt, false, 5);
            }
        }
    }

    private static float damage(LivingEntity e, Move move) {
        // a soul's own strength is in its tier already, like its blows on the ground
        return move.damage * (e instanceof ServerPlayer ? Melee.multiplier(e) : SOUL);
    }

    // The mod's own look and sound of a hit, the combo's for the punches and the Forte's for the big ones.
    private static void show(ServerLevel level, LivingEntity e, LivingEntity t, Move move, Vec3 dir) {
        Vec3 c = center(t).subtract(dir.scale(0.4));
        ComboSpec spec = ComboSpec.get();
        String moment = move.strong ? "final" : "golpe";
        SkillSounds.play(level, spec.sons(), moment, 0, 0, where -> "alvo".equals(where) ? c : Combat.handPos(e), List.of());
        Melee.hitFx(e, t, moment, move.strong ? PunchFx.FORTE : move == Move.GIRATORIO ? PunchFx.FINAL : PunchFx.JAB, move.strong ? 0.6f : 0);
        if (move.strong) {
            DbCommon.screen(level, c, 1);
            Fx.sound(level, c, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5f, 0.6f);
            Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 0.7f, 1.5f);
        }
        Melee.shake(e, move.strong ? 0.5f : 0.15f, move.strong ? 8 : 4);
        Melee.shake(t, move.strong ? 0.7f : 0.2f, move.strong ? 9 : 5);
    }

    // Thrown: held for the hitstop, then off at `v` (blocks per second); at the end of it a flip and the body is theirs again.
    private static void throwOff(LivingEntity e, LivingEntity t, Vec3 v, int ticks, float drag, int stop, String pose) {
        Fighter o = of(t);
        long now = now(t);
        o.slammed = false;
        o.thrown = v;
        o.thrownAt = now + stop;
        o.drag = drag;
        o.thrownUntil = now + stop + ticks;
        o.hurtUntil = o.thrownUntil;
        Stun.apply(t, Math.min(24, stop + ticks));
        SubCommon.pose(t, pose);
        AirFight.throwAway(t, Vec3.ZERO, stop + 1);
        Tasks.later(stop, () -> {
            if (t.isAlive() && o.thrownAt == now + stop) {
                AirFight.throwAway(t, v, ticks, false, drag);
            }
        });
        recover(t, o, now + stop, ticks);
    }

    // Goes on being thrown, at another speed.
    private static void carry(LivingEntity t, Fighter o, Vec3 v, int ticks, float drag) {
        long now = now(t);
        o.thrown = v;
        o.thrownAt = now;
        o.drag = drag;
        o.thrownUntil = now + ticks;
        o.hurtUntil = o.thrownUntil;
        AirFight.throwAway(t, v, ticks, false, drag);
        recover(t, o, now, ticks);
    }

    private static void recover(LivingEntity t, Fighter o, long id, int ticks) {
        Tasks.later(ticks + (int) (id - now(t)), () -> {
            if (t.isAlive() && o.thrownAt == id && o.thrownUntil >= id && !o.grabbed && o.trail == null) {
                o.thrownUntil = -1;
                if (o.hits >= 5) {
                    o.safeUntil = now(t) + 12;
                }
                SubCommon.pose(t, "ar.recupera");
            }
        });
    }

    // ------------------------------------------------------------------ Ctrl while being beaten: the burst

    // True when the dodge key was used up here.
    public static boolean burst(ServerPlayer player) {
        Fighter f = of(player);
        long now = now(player);
        if (f.hurtUntil < now || f.slammed) {
            return false;
        }
        if (f.thrownUntil >= now && !f.grabbed) {
            // thrown: catches itself in the air
            if (now - f.thrownAt > 6) {
                f.thrownUntil = -1;
                f.hurtUntil = -1;
                player.removeEffect(com.starkinhon.battlegroundsmod.ModEffects.ATORDOADO);
                AirFight.throwAway(player, f.thrown.scale(0.15), 0);
                Intangible.shield(player, 6);
                SubCommon.pose(player, "ar.recupera");
                Fx.sound(Combat.level(player), player.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.3f);
            }
            return true;
        }
        if (f.hits < 2 && !f.grabbed) {
            return true;
        }
        if (!Stamina.pay(player, BURST_COST)) {
            say(player, "air_no_stamina");
            return true;
        }
        LivingEntity by = holderOf(player);
        if (by == null) {
            for (Map.Entry<LivingEntity, Fighter> o : FIGHTERS.entrySet()) {
                if (o.getValue().blow != null && o.getValue().blow.target == player) {
                    by = o.getKey();
                }
            }
        }
        if (by == null) {
            by = AirFight.target(player);
        }
        breakOut(player, by);
        return true;
    }

    // Out of the combo of `by`: a burst of ki that throws them off.
    private static void breakOut(LivingEntity player, LivingEntity by) {
        ServerLevel level = Combat.level(player);
        Fighter f = of(player);
        if (by != null) {
            drop(by, of(by));
        }
        f.hurtUntil = -1;
        f.hits = 0;
        f.grabbed = false;
        player.removeEffect(com.starkinhon.battlegroundsmod.ModEffects.ATORDOADO);
        AirFight.throwAway(player, Vec3.ZERO, 0);
        Intangible.shield(player, 10);
        SubCommon.pose(player, "");
        DbCommon.hit(level, center(player), 1.6f, Melee.fistColor(player));
        DbCommon.screen(level, center(player), 4);
        Fx.sound(level, player.position(), SoundEvents.GENERIC_EXPLODE.value(), 0.8f, 1.6f);
        if (by != null && by.distanceTo(player) < 8) {
            Vec3 away = by.position().subtract(player.position());
            away = away.lengthSqr() < 1.0E-4 ? Combat.flatLook(player) : away.normalize();
            throwOff(player, by, away.scale(20), 11, 2.2f, 1, "ar.voa");
        }
    }

    // ------------------------------------------------------------------ the grab

    private static LivingEntity holderOf(LivingEntity held) {
        for (Map.Entry<LivingEntity, Fighter> o : FIGHTERS.entrySet()) {
            if (o.getValue().hold != null && o.getValue().hold.held == held) {
                return o.getKey();
            }
        }
        return null;
    }

    private static void seize(ServerLevel level, LivingEntity e, Fighter f, LivingEntity t, Fighter o, Blow b) {
        if (!Combat.hurtBasic(e, t, damage(e, Move.AGARRA) * b.force)) {
            missed(level, e, f);
            return;
        }
        drop(t, o);
        f.blow = null;
        f.step = 0;
        f.queued = -1;
        if (o.hurtUntil < now(e)) {
            o.hits = 0;
            o.chased = 0;
        }
        o.hits++;
        o.grabbed = true;
        o.thrownUntil = -1;
        Hold h = new Hold();
        h.held = t;
        h.from = t.position();
        h.start = AirPath.angle((float) Math.toDegrees(Math.atan2(-(t.getX() - e.getX()), t.getZ() - e.getZ())));
        f.hold = h;
        toAll(e, new ModPayloads.AirHold(e.getId(), t.getId(), (float) h.start, true));
        SubCommon.pose(e, "ar.gira");
        SubCommon.pose(t, "ar.preso");
        Defense.effects(t, e, "agarrar");
        Fx.sound(level, t.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1f, 0.8f);
        PowerData data = e.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        // a soul lets go by itself after a while
        int own = e instanceof ServerPlayer ? 30 : 8 + level.random.nextInt(12);
        Tasks.add(age -> {
            if (f.hold != h) {
                return true;
            }
            h.age = age;
            if (!e.isAlive() || !t.isAlive() || e.level() != t.level() || data.interrupts != interrupts || Stun.real(e) || Freeze.isFrozen(e)) {
                letGo(e, f);
                return true;
            }
            data.busyTicks = 2;
            o.hurtUntil = now(t) + 3;
            Stun.apply(t, 4);
            if (t instanceof SoulBoss boss && boss.air() != null) {
                boss.air().hold(3);
            }
            double was = AirPath.spin((age - 1) / 20.0), is = AirPath.spin(age / 20.0);
            if (age > 0 && (int) (was / Math.PI) != (int) (is / Math.PI)) {
                Fx.sound(level, e.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 0.7f);
            }
            Vec3 out = AirPath.heading(h.start + is);
            Hurl.tunnel(level, e, e.position().add(out.scale(0.6)), e.position().add(out.scale(2.6)).add(0, 0.5, 0));
            if (age >= own) {
                h.let = true;
            }
            if (!h.let || age < 5) {
                return false;
            }
            Vec3 aim = e instanceof ServerPlayer ? e.getLookAngle() : out.add(0, (level.random.nextDouble() - 0.6) * 0.8, 0).normalize();
            Vec3 flat = new Vec3(aim.x, 0, aim.z);
            // off as the spin comes round to the aim
            double turn = AirPath.spin((age + 1) / 20.0) - is;
            if (flat.length() > 0.25 && flat.normalize().dot(out) < Math.cos(Math.max(0.3, turn * 0.6))) {
                return false;
            }
            letGo(e, f);
            SubCommon.pose(e, "ar.lanca");
            data.busyTicks = 6;
            if (Combat.hurtBasic(e, t, 12 * (e instanceof ServerPlayer ? Melee.multiplier(e) : SOUL) * b.force)) {
                Melee.hitFx(e, t, "final");
            }
            Defense.effects(t, e, "arremesso");
            Fx.sound(level, e.position(), SoundEvents.PLAYER_ATTACK_STRONG, 1.3f, 0.6f);
            Melee.shake(e, 0.4f, 7);
            if (aim.y < -0.55) {
                o.slammed = true;
                o.thrownUntil = now(t) + 60;
                o.hurtUntil = o.thrownUntil;
                SubCommon.pose(t, "ar.desce");
                AirFight.slam(level, e, t);
            } else {
                throwOff(e, t, aim.scale(52), 36, 0.9f, 1, "ar.lancado");
            }
            return true;
        }, () -> {
            if (f.hold == h) {
                letGo(e, f);
            }
        });
    }

    private static void letGo(LivingEntity e, Fighter f) {
        Hold h = f.hold;
        f.hold = null;
        if (h == null) {
            return;
        }
        of(h.held).grabbed = false;
        e.getData(ModAttachments.POWER).busyTicks = 0;
        toAll(e, new ModPayloads.AirHold(e.getId(), h.held.getId(), 0, false));
        SubCommon.pose(e, "");
        SubCommon.pose(h.held, "");
    }

    // ------------------------------------------------------------------ the punch exchange

    private static final int CLASHES = 6, EVERY = 8;

    public static boolean exchanging(LivingEntity e) {
        Fighter f = FIGHTERS.get(e);
        return f != null && f.trail != null;
    }

    // The fists meet, and again at 6 points across the sky, the two flying between them the whole way; whoever clicked in
    // time on more of the clashes lands the long kick, a tie throws both back.
    public static void exchange(ServerLevel level, LivingEntity a, LivingEntity b) {
        if (exchanging(a) || exchanging(b)) {
            return;
        }
        Fighter fa = of(a), fb = of(b);
        drop(a, fa);
        drop(b, fb);
        long now = level.getGameTime();
        fa.exchangeAt = fb.exchangeAt = now;
        fa.step = fb.step = 0;
        fa.queued = fb.queued = -1;
        Vec3 axis = a.position().subtract(b.position());
        axis = new Vec3(axis.x, 0, axis.z);
        axis = axis.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : axis.normalize();
        Vec3 mid = a.position().add(b.position()).scale(0.5);
        Vec3 c = new Vec3(mid.x, Math.max(mid.y, DbCommon.groundY(level, mid) + 6), mid.z);
        List<Vec3> spots = new ArrayList<>(), sides = new ArrayList<>();
        spots.add(mid);
        sides.add(axis);
        double an = Math.atan2(axis.x, axis.z);
        for (int i = 1; i <= CLASHES; i++) {
            an += 1.1 + level.random.nextDouble() * 0.9;
            spots.add(i == CLASHES ? c : c.add(Math.sin(an * 1.7) * (4 + level.random.nextDouble() * 3),
                    (i % 2 == 1 ? 1 : -1) * (1.5 + level.random.nextDouble() * 2.5), Math.cos(an * 1.7) * (4 + level.random.nextDouble() * 3)));
            sides.add(new Vec3(Math.sin(an), (level.random.nextDouble() - 0.5) * 0.5, Math.cos(an)).normalize());
        }
        List<Vec3> wa = way(spots, sides, 1), wb = way(spots, sides, -1);
        fa.trail = wa;
        fb.trail = wb;
        fa.trailAt = fb.trailAt = 0;
        toAll(a, new ModPayloads.AirTrail(a.getId(), b.getId(), wa));
        toAll(b, new ModPayloads.AirTrail(b.getId(), a.getId(), wb));
        int total = wa.size();
        AirFight.exchangeStarted(a, b, total);
        clash(level, a, b, mid, 0, false);
        int[] score = {0, 0};
        int ia = a.getData(ModAttachments.POWER).interrupts, ib = b.getData(ModAttachments.POWER).interrupts;
        Tasks.add(age -> {
            boolean over = !a.isAlive() || !b.isAlive() || a.level() != level || b.level() != level
                    || a.getData(ModAttachments.POWER).interrupts != ia || b.getData(ModAttachments.POWER).interrupts != ib;
            if (over || fa.trail != wa || fb.trail != wb) {
                finish(a, fa, b, fb);
                return true;
            }
            fa.trailAt = fb.trailAt = Math.min(age, total - 1);
            a.getData(ModAttachments.POWER).busyTicks = b.getData(ModAttachments.POWER).busyTicks = 2;
            hold(a);
            hold(b);
            int ahead = Math.min(age + 4, total - 1);
            Hurl.tunnel(level, a, wa.get(Math.max(0, ahead - 1)), wa.get(ahead));
            Hurl.tunnel(level, b, wb.get(Math.max(0, ahead - 1)), wb.get(ahead));
            int in = age % EVERY, k = age / EVERY;
            if (k < CLASHES) {
                if (in == 1) {
                    SubCommon.pose(a, "ar.arrancada");
                    SubCommon.pose(b, "ar.arrancada");
                } else if (in == EVERY - 2) {
                    SubCommon.pose(a, k % 2 == 0 ? "ar.direto" : "ar.jab");
                    SubCommon.pose(b, k % 2 == 0 ? "ar.jab" : "ar.direto");
                }
            }
            if (in == 0 && k > 0) {
                score[0] += onTime(a, fa) ? 1 : 0;
                score[1] += onTime(b, fb) ? 1 : 0;
                boolean last = k >= CLASHES;
                clash(level, a, b, spots.get(Math.min(k, CLASHES)), k, last);
                if (last) {
                    finish(a, fa, b, fb);
                    Vec3 d = a.position().subtract(b.position());
                    d = d.lengthSqr() < 1.0E-4 ? sides.get(CLASHES) : d.normalize();
                    if (score[0] == score[1]) {
                        throwOff(b, a, d.scale(18), 11, 2.2f, 1, "ar.voa");
                        throwOff(a, b, d.scale(-18), 11, 2.2f, 1, "ar.voa");
                    } else {
                        LivingEntity win = score[0] > score[1] ? a : b, lose = win == a ? b : a;
                        Fighter l = of(lose);
                        l.hurtUntil = level.getGameTime() + 14;
                        l.hits = 1;
                        Defense.stop(lose);
                        Stun.apply(lose, 14);
                        AirFight.throwAway(lose, Vec3.ZERO, 14);
                        SubCommon.pose(lose, "ar.dor_b");
                        say(win, "air_exchange_won");
                        say(lose, "air_exchange_lost");
                        attack(win, lose, Move.CHUTAO, new How(true, false, true, false, 0, 0, win instanceof ServerPlayer ? 1 : 0.6f));
                    }
                    return true;
                }
            }
            return false;
        }, () -> finish(a, fa, b, fb));
    }

    private static void hold(LivingEntity e) {
        if (e instanceof SoulBoss boss && boss.air() != null) {
            boss.air().hold(3);
        }
    }

    private static void finish(LivingEntity a, Fighter fa, LivingEntity b, Fighter fb) {
        fa.trail = null;
        fb.trail = null;
        a.getData(ModAttachments.POWER).busyTicks = b.getData(ModAttachments.POWER).busyTicks = 0;
        AirFight.exchangeEnded(a, b);
        toAll(a, new ModPayloads.AirTrail(a.getId(), b.getId(), List.of()));
        toAll(b, new ModPayloads.AirTrail(b.getId(), a.getId(), List.of()));
    }

    private static boolean onTime(LivingEntity e, Fighter f) {
        if (!(e instanceof ServerPlayer player)) {
            return e.getRandom().nextFloat() < 0.5f;
        }
        return now(e) - f.clicked <= 4 + Math.min(4, player.connection.latency() / 50);
    }

    // One body's way through the clashes, a point a tick: out to its own side between two of them, in again for the blow.
    private static List<Vec3> way(List<Vec3> spots, List<Vec3> sides, int s) {
        List<Vec3> out = new ArrayList<>();
        double half = Move.JAB.dist * 0.62;
        for (int k = 0; k < CLASHES; k++) {
            Vec3 a = spots.get(k), b = spots.get(k + 1), gap = b.subtract(a);
            Vec3 side = gap.cross(new Vec3(0, 1, 0));
            side = side.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : side.normalize();
            for (int i = 1; i <= EVERY; i++) {
                double u = i / (double) EVERY;
                double e = u < 0.5 ? 1.8 * u * u + 0.1 * u : 1 - 1.8 * (1 - u) * (1 - u) - 0.1 * (1 - u);
                double w = Math.sin(Math.PI * u);
                Vec3 ax = sides.get(k).lerp(sides.get(k + 1), e);
                ax = ax.lengthSqr() < 1.0E-3 ? side : ax.normalize();
                out.add(a.lerp(b, e).add(ax.scale(s * half)).add(side.scale(s * w * 3.4)).add(0, s * w * 1.1, 0));
            }
        }
        out.add(out.get(out.size() - 1));
        return out;
    }

    private static void clash(ServerLevel level, LivingEntity a, LivingEntity b, Vec3 at, int k, boolean last) {
        Vec3 p = at.add(0, 1.1, 0);
        DbCommon.hit(level, p, last ? 2.2f : 1.3f, Db.WHITE);
        DbCommon.hit(level, p, last ? 1.3f : 0.7f, k % 2 == 0 ? AirFight.colorOf(a) : AirFight.colorOf(b));
        DbCommon.screen(level, p, last ? 1 : 4);
        SubCommon.sound(level, p, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4f, 0.6f + level.random.nextFloat() * 0.3f);
        SubCommon.sound(level, p, SoundEvents.GENERIC_EXPLODE.value(), last ? 1.3f : 0.6f, last ? 1.1f : 1.7f);
    }
}
