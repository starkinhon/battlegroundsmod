// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat.clash;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.CustomDeath;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SkillSwap;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Clash de poderes, the second one (forja/clash-v2, approved by Stark 2026-12-31: "aceito como novo clash de poder pra ser
// portado no mod"): two LAUNCHABLE powers (beams and balls, a closed list: only the moves that report here take part, the
// rest of the mod never knows this exists) meeting head on lock into one point of light in the middle. How strong each one
// is comes from ONE sum (Forca); the tug of war is Disputa. Each side presses their skill keys as fast as they can (players:
// any ability key, caught in ModPayloads before PowerLogic; holding it counts as a calm press); 15 presses fill the Shift,
// the all or nothing.
//
// It goes: MEETING (the world stops, then the shock) > PUSHING (up to 7.5 s, three levels) > HOLDING (the breath before it
// breaks) > RUNNING (the point runs over the loser) > [ERASING, with less than 25% of the life] > DRAGGING (the loser is
// carried 32 blocks, digging a trench and going through whatever stands there) > BLAST > ENDING (the fallen, the winner).
// Losing costs (Stark: "ao perder uma disputa dessa, parecia q nada rolava, ela n tem consequencia"): both powers' damage,
// the drag, the broken ki (no powers, flight nor guard), half the ult bar and the move's cooldown twice over; the winner
// gets a quarter of the ult bar.
//
// A beam reports every tick it lives (beam()) and draws/hurts up to the point it gets back; while locked() it must not end
// by itself, and once done() it stops at once without its own blast (the clash made it). A ball is a Destructible.Attack
// marked with Attack.clash(...): while locked the clash holds it in the air (its task is paused), and at the end it is
// erased (its task sees gone() and stops quietly).
public final class Clash {
    // SubNet kinds 540-559 (the next free block after the end-game bosses' 520-539).
    public static final int FIRST = 540;
    // The clash (stream): id = the clash, pos = the point, dir = axis from side A to side B (unit), a = Disputa.x, b = the
    // phase, c = how far the drag went (0 to 1).
    public static final int POINT = 540;
    // Who clashes (sent at the start and every second): id, pos = A's origin, dir = B's origin, a = A's color (0xRRGGBB),
    // b = B's color, c = radius of a ball the clients fly on their own (0 none: see holdBall). The entity ids go in IDS.
    public static final int INFO = 541;
    // id, pos = (A's beam, B's beam, 0), dir = (A's ball radius, B's ball radius, 0), a = A's entity, b = B's entity
    public static final int IDS = 542;
    // What happened in the tug of war: id, a = side (0 A, 1 B; the level for SUBIU), b = 0 a press or one of Disputa's.
    public static final int PRESS = 543;
    // The blast: id, pos = where, dir = (the ground's height, the drag's way x, z), a = its reach, b = the winner's color,
    // c = winner side (1 A, -1 B, 0 draw).
    public static final int BOOM = 544;
    // Every tick of the tug of war: id, pos = (x, seconds, A's all or nothing 0..1), dir = (B's, A's under way in s or -1,
    // B's), a = A's strength, b = B's, c = who swallows whom (0 nobody, 1 A, 2 B).
    public static final int HUD = 545;
    // A phase begins: id, pos = the point, dir = (who won, 1 when the loser is erased, 0), a = the phase, b = Disputa.x.
    public static final int FASE = 546;
    // The moves' names: id, pos = (A's power, its key, what the move is), dir = the same of B (see soul).
    public static final int NOMES = 547;
    // Someone's ki broke: id = the entity, a = ticks of it.
    public static final int KI = 548;
    // The body dragged went through something: id, pos = where.
    public static final int PEDRA = 549;
    public static final int LAST = 559;

    public static final int ENCONTRO = 0, DISPUTA = 1, SEGURA = 2, CORRE = 3, DESINT = 4, ARRASTA = 5, EXPLODE = 6, FIM = 7, NADA = 8;

    // /gamerule soulsclash false: no clash at all, the launchables pass through each other as before (Stark 2026-11-21).
    // true (default): the clash as approved.
    public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> RULE =
            net.minecraft.world.level.GameRules.register("soulsclash", net.minecraft.world.level.GameRules.Category.PLAYER,
                    net.minecraft.world.level.GameRules.BooleanValue.create(true));

    private static final double DT = 0.05;
    private static final double MIN_GAP = 1.6;
    // how long each phase lasts (ticks; the page's seconds)
    static final int T_ENCONTRO = 21, T_SEGURA = 12, T_CORRE = 12, T_DESINT = 74, T_ARRASTA = 24, T_EXPLODE = 42, T_CAIDO = 30, T_VENCEDOR = 30;
    // how far the loser is carried (blocks)
    public static final double ARRASTO = 32;
    // under this much life the loser is erased
    private static final double POUCA_VIDA = 0.25;
    // the broken ki, after getting up
    private static final int KI_QUEBRADO = 120;
    private static final float ULT_DO_VENCEDOR = 0.25f;

    // What a move is, for its strength (Forca).
    public static final float RAPIDO = Forca.RAPIDO;
    public static final float CARREGADO = Forca.CARREGADO;
    public static final float ULT = Forca.ULT;

    // One launchable as it was this tick.
    private static final class Shot {
        final int id;
        LivingEntity owner;
        ServerLevel level;
        Vec3 from;
        Vec3 to;
        double width;
        float weight;
        int rgb;
        float power;
        long seen;
        Duel duel;
        boolean done;

        Shot(int id) {
            this.id = id;
        }
    }

    private static final class Side {
        final LivingEntity owner;
        final Shot beam;
        final Destructible.Attack ball;
        // RAPIDO, CARREGADO or ULT
        final float golpe;
        final int rgb;
        final float power;
        // the key of the move (its cooldown doubles for the loser)
        final int slot;
        Vec3 origin;
        // where the owner stood, and where the hold keeps them now
        final Vec3 stood;
        Vec3 at;
        int presses;
        int heldFor;
        boolean shiftWas;
        Disputa.Rival rival;
        Runnable release;
        Runnable shield;
        // free of the clash already (the scene goes on without them)
        boolean out;

        Side(LivingEntity owner, Shot beam, Destructible.Attack ball, float golpe, int rgb, float power, Vec3 origin) {
            this.owner = owner;
            this.beam = beam;
            this.ball = ball;
            this.golpe = golpe;
            this.rgb = rgb;
            this.power = power;
            this.origin = origin;
            this.stood = owner.position();
            this.at = stood;
            this.slot = owner.getData(ModAttachments.POWER).lastCastSlot;
        }

        boolean alive(long now) {
            if (!there()) {
                return false;
            }
            if (beam != null) {
                return now - beam.seen <= 3;
            }
            return ball != null && !ball.gone();
        }

        boolean there() {
            return owner.isAlive() && !owner.isRemoved();
        }

        // A ball falling from the sky: its owner is somewhere else, and nothing of the clash happens to them.
        boolean falls() {
            return ball != null && ball.falls();
        }

        void free() {
            out = true;
            if (release != null) {
                release.run();
                release = null;
            }
            unshield();
        }

        void unshield() {
            if (shield != null) {
                shield.run();
                shield = null;
            }
        }
    }

    private static final class Duel {
        final int id = SubNet.newId();
        final ServerLevel level;
        final Side a;
        final Side b;
        final Disputa d;
        // where they met; the point goes from there to the middle while the world is stopped
        final Vec3 met;
        final double len;
        final Vec3 axis;
        Vec3 point;
        int fase = ENCONTRO;
        int q;
        int age;
        // the trench under the point: how far it opened to each side
        double aberta;
        // how the point goes over the loser
        Vec3 from;
        boolean fraco;
        // the drag: which way, how far (blocks), the wall it went through
        Vec3 way;
        double foi;
        int bateu;
        int parado;
        boolean travou;
        Vec3 boom;
        double ground;

        Duel(ServerLevel level, Side a, Side b, Vec3 met) {
            this.level = level;
            this.a = a;
            this.b = b;
            this.met = met;
            this.point = met;
            this.len = a.origin.distanceTo(b.origin);
            this.axis = b.origin.subtract(a.origin).normalize();
            this.d = new Disputa(Forca.soma(a.owner, a.golpe), Forca.soma(b.owner, b.golpe));
        }

        Side winner() {
            return d.quem > 0 ? a : d.quem < 0 ? b : null;
        }

        Side loser() {
            return d.quem > 0 ? b : d.quem < 0 ? a : null;
        }

        // The middle between the two and how far from it the point is at x (the page: 11.6 of the 15 blocks).
        Vec3 at(double x) {
            return a.origin.add(axis.scale(len / 2 * (1 + 0.773 * x)));
        }
    }

    private static final Map<Integer, Shot> SHOTS = new HashMap<>();
    private static final List<Duel> DUELS = new ArrayList<>();
    // Each clashable ball's place last tick (ball x ball is checked along the way both made, not only where they are).
    private static final Map<Destructible.Attack, Vec3> PREV = new java.util.WeakHashMap<>();

    private Clash() {
    }

    // ---------- what the powers call ----------

    // A beam, every tick it lives: from its hands to where it reaches now. Returns where it must end this tick (the
    // clash point while it is in a clash, else `to`). weight: what the move is (RAPIDO,
    // CARREGADO, ULT); rgb: its color; power: what it adds to
    // the final blast's damage.
    public static Vec3 beam(LivingEntity owner, ServerLevel level, int id, Vec3 from, Vec3 to, double width, float weight, int rgb, float power) {
        Shot s = SHOTS.computeIfAbsent(id, k -> new Shot(id));
        s.owner = owner;
        s.level = level;
        s.from = from;
        s.to = to;
        s.width = width;
        s.weight = weight;
        s.rgb = rgb;
        s.power = power;
        s.seen = level.getGameTime();
        if (s.duel == null && !s.done) {
            tryBeam(s);
        }
        if (s.duel != null) {
            return s.duel.point;
        }
        return to;
    }

    // Held in a clash: the move must not end on its own (its timer, the key let go).
    public static boolean locked(int id) {
        Shot s = SHOTS.get(id);
        return s != null && s.duel != null;
    }

    // The clash is over and made the blast: the move stops now, quietly. Forgets the beam.
    public static boolean done(int id) {
        Shot s = SHOTS.get(id);
        if (s != null && s.done) {
            SHOTS.remove(id);
            return true;
        }
        return false;
    }

    // The beam ended by itself (not in a clash): forget it.
    public static void forget(int id) {
        Shot s = SHOTS.get(id);
        if (s != null && s.duel == null) {
            SHOTS.remove(id);
        }
    }

    // A player pressed an ability key: inside a clash it is a press (and nothing else happens). True when it was taken.
    // At the end of the scene it lets that player go.
    public static boolean mash(ServerPlayer player) {
        Duel duel = duelOf(player);
        if (duel == null) {
            return false;
        }
        Side s = duel.a.owner == player ? duel.a : duel.b;
        if (duel.fase == DISPUTA) {
            s.presses++;
            s.heldFor = 0;
        } else if (duel.fase == FIM && s == duel.winner() && duel.q > 10) {
            s.free();
            SubNet.sendTo(player, FASE, duel.id, duel.point, Vec3.ZERO, NADA, 0, 0);
        }
        return true;
    }

    // In a clash right now (held in the pose).
    public static boolean inClash(LivingEntity entity) {
        return duelOf(entity) != null;
    }

    private static Duel duelOf(LivingEntity entity) {
        for (Duel duel : DUELS) {
            if (duel.a.owner == entity && !duel.a.out || duel.b.owner == entity && !duel.b.out) {
                return duel;
            }
        }
        return null;
    }

    // ---------- the broken ki ----------

    // Until when each one's ki is broken: no powers (PowerLogic.seal), no flight (BossFlightLock) and no guard (Defense).
    private static final Map<LivingEntity, Long> KI_ATE = new java.util.WeakHashMap<>();

    public static boolean kiQuebrado(net.minecraft.world.entity.Entity entity) {
        Long until = entity instanceof LivingEntity ? KI_ATE.get(entity) : null;
        return until != null && until > entity.level().getGameTime();
    }

    // A new round, a respawn: nothing of the last fight stays (combat/FreshStart).
    public static void curaKi(LivingEntity entity) {
        if (KI_ATE.remove(entity) != null && entity.level() instanceof ServerLevel level) {
            SubNet.send(level, KI, entity.getId(), entity.position(), Vec3.ZERO, 0, 0, 0);
        }
    }

    // ---------- finding a clash ----------

    private static boolean free(LivingEntity a, LivingEntity b) {
        return a != b && a.isAlive() && b.isAlive() && duelOf(a) == null && duelOf(b) == null && !a.isAlliedTo(b)
                && Combat.isTarget(b, a) && Combat.isTarget(a, b);
    }

    private static void tryBeam(Shot s) {
        long now = s.level.getGameTime();
        Vec3 dirA = s.to.subtract(s.from);
        double lenA = dirA.length();
        if (lenA < 1.0E-3) {
            return;
        }
        dirA = dirA.scale(1 / lenA);
        // beam x beam: coming at each other, the other's tip already past ours, close enough side to side
        for (Shot o : SHOTS.values()) {
            if (o == s || o.duel != null || o.done || o.level != s.level || now - o.seen > 1 || !free(s.owner, o.owner)) {
                continue;
            }
            Vec3 dirB = o.to.subtract(o.from);
            double lenB = dirB.length();
            if (lenB < 1.0E-3 || dirB.scale(1 / lenB).dot(dirA) > -0.55) {
                continue;
            }
            double tipB = o.to.subtract(s.from).dot(dirA);
            double fromB = o.from.subtract(s.from).dot(dirA);
            if (tipB > lenA + 0.3 || fromB < lenA - 0.3 || fromB < 2 * MIN_GAP) {
                continue;
            }
            // the stretch where the two bodies overlap, in A's terms; the point is its middle
            double at = Mth.clamp((Math.max(0, tipB) + Math.min(lenA, fromB)) / 2, MIN_GAP, fromB - MIN_GAP);
            Vec3 pa = s.from.add(dirA.scale(at));
            Vec3 pb = closest(pa, o.from, o.to);
            if (pa.distanceTo(pb) > (s.width + o.width) / 2 + 0.8) {
                continue;
            }
            start(s.level, new Side(s.owner, s, null, s.weight, s.rgb, s.power, s.from),
                    new Side(o.owner, o, null, o.weight, o.rgb, o.power, o.from), pa.add(pb).scale(0.5));
            return;
        }
        // beam x ball: the ball touches the beam's body
        for (Destructible.Attack ball : Destructible.clashables(s.level)) {
            if (!(ball.owner() instanceof LivingEntity bo) || !free(s.owner, bo)) {
                continue;
            }
            Vec3 c = ball.pos();
            if (c.distanceTo(closest(c, s.from, s.to)) > ball.radius() + s.width / 2 + 0.3) {
                continue;
            }
            double along = c.subtract(s.from).dot(dirA);
            if (along < MIN_GAP) {
                continue;
            }
            start(s.level, new Side(s.owner, s, null, s.weight, s.rgb, s.power, s.from),
                    new Side(bo, null, ball, ball.clashWeight(), ball.clashColor(), ball.clashPower(), origin(ball, s.from)), c);
            return;
        }
    }

    // ball x ball: two clashable balls touching
    private static void tryBalls(ServerLevel level) {
        List<Destructible.Attack> balls = Destructible.clashables(level);
        try {
            tryBalls(level, balls);
        } finally {
            for (Destructible.Attack ball : balls) {
                PREV.put(ball, ball.pos());
            }
        }
    }

    private static void tryBalls(ServerLevel level, List<Destructible.Attack> balls) {
        for (int i = 0; i < balls.size(); i++) {
            for (int j = i + 1; j < balls.size(); j++) {
                Destructible.Attack p = balls.get(i);
                Destructible.Attack q = balls.get(j);
                if (!(p.owner() instanceof LivingEntity po) || !(q.owner() instanceof LivingEntity qo) || !free(po, qo)) {
                    continue;
                }
                // where they came from last tick: two fast balls can cross each other between two ticks
                Vec3 p0 = PREV.getOrDefault(p, p.pos());
                Vec3 q0 = PREV.getOrDefault(q, q.pos());
                Vec3 rel0 = p0.subtract(q0);
                Vec3 relMove = p.pos().subtract(p0).subtract(q.pos().subtract(q0));
                double mm = relMove.lengthSqr();
                double t = mm < 1.0E-8 ? 1 : Mth.clamp(-rel0.dot(relMove) / mm, 0, 1);
                Vec3 pt = p0.lerp(p.pos(), t);
                Vec3 qt = q0.lerp(q.pos(), t);
                if (pt.distanceTo(qt) > p.radius() + q.radius()) {
                    continue;
                }
                double k = p.radius() / Math.max(0.01, p.radius() + q.radius());
                Vec3 at = pt.lerp(qt, k);
                Vec3 po0 = Combat.center(po);
                Vec3 qo0 = Combat.center(qo);
                start(level, new Side(po, null, p, p.clashWeight(), p.clashColor(), p.clashPower(), p.falls() ? origin(p, qo0) : po0),
                        new Side(qo, null, q, q.clashWeight(), q.clashColor(), q.clashPower(), q.falls() ? origin(q, po0) : qo0), at);
                return;
            }
        }
    }

    // Where a ball's side of the clash starts: its owner, or for a ball falling from the sky (the meteor) a point further
    // up its way, so beating it sends it back up and it blows up high.
    private static Vec3 origin(Destructible.Attack ball, Vec3 otherFrom) {
        if (!ball.falls()) {
            return Combat.center(ball.owner());
        }
        Vec3 away = ball.pos().subtract(otherFrom);
        away = away.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : away.normalize();
        return ball.pos().add(away.scale(14));
    }

    private static Vec3 closest(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double l = ab.lengthSqr();
        double t = l < 1.0E-8 ? 0 : Mth.clamp(p.subtract(a).dot(ab) / l, 0, 1);
        return a.add(ab.scale(t));
    }

    // Loads the class so the rule is registered at startup.
    public static void init() {
    }

    private static void start(ServerLevel level, Side a, Side b, Vec3 point) {
        if (!level.getGameRules().getBoolean(RULE)) {
            return;
        }
        if (a.origin.distanceTo(b.origin) < 2 * MIN_GAP + 0.5) {
            return;
        }
        Duel duel = new Duel(level, a, b, point);
        if (a.beam != null) {
            a.beam.duel = duel;
        }
        if (b.beam != null) {
            b.beam.duel = duel;
        }
        DUELS.add(duel);
        for (Side s : new Side[] {a, b}) {
            int l = s == a ? 0 : 1;
            s.release = Freeze.holdLookFree(s.owner, 20 * 60, age -> s.at);
            if (!s.falls()) {
                Vec3 to = (l == 0 ? b : a).origin.subtract(s.origin);
                Freeze.face(s.owner, (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90,
                        (float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG));
            }
            holdBall(duel, s);
            s.shiftWas = true;
            if (!(s.owner instanceof ServerPlayer)) {
                int nivel = !(s.owner instanceof SoulBoss boss) ? 0 : boss.isBoss() ? 2 : 1;
                s.rival = new Disputa.Rival(duel.d, l, nivel, SubCommon.RANDOM);
            }
        }
        info(duel);
        fase(duel, ENCONTRO);
    }

    // A ball in the clash: held in the air (its own task paused). A streamed one sits on its side of the point, its
    // front touching it, and is sent from here; one the clients fly stays where it locked.
    private static void holdBall(Duel duel, Side s) {
        if (s.ball == null || s.ball.gone()) {
            return;
        }
        s.ball.hold(3);
        if (s.ball.clashStreamed()) {
            double r = s.ball.radius();
            Vec3 at = duel.point.add(duel.axis.scale((s == duel.a ? -1 : 1) * r * 0.97));
            // a big one never sinks into the floor: it rides up over the point, still touching it. With no floor below
            // (high up), groundY gives back at itself.
            double ground = DbCommon.groundY(duel.level, at), floor = ground + r * 0.95;
            if (r > 1 && ground != at.y && at.y < floor && floor - at.y < r) {
                double up = floor - duel.point.y, side = Math.sqrt(Math.max(0, r * r * 0.94 - up * up));
                Vec3 flat = new Vec3(at.x - duel.point.x, 0, at.z - duel.point.z).normalize().scale(side);
                at = new Vec3(duel.point.x + flat.x, floor, duel.point.z + flat.z);
            }
            s.ball.move(at);
            s.ball.clashDrawAt(at);
        }
    }

    // The radius of the biggest ball in the clash the clients fly on their own (0 for none): they freeze what is near
    // the point by this and move it with the point.
    private static float flown(Duel duel) {
        float r = 0;
        for (Side s : new Side[] {duel.a, duel.b}) {
            if (s.ball != null && !s.ball.clashStreamed()) {
                r = Math.max(r, (float) s.ball.radius());
            }
        }
        return r;
    }

    // Which soul's move a side threw, as a number the clients turn back into its name (Powers.all, then Powers.innate).
    private static Vec3 soul(Side s) {
        SkillSwap.Ref ref = SkillSwap.ref(s.owner, s.slot);
        String id = ref != null ? ref.power().id() : s.owner.getData(ModAttachments.POWER).power;
        int i = 0;
        for (Power p : Powers.all()) {
            if (p.id().equals(id)) {
                return new Vec3(i, ref != null ? ref.slot() : s.slot, s.golpe);
            }
            i++;
        }
        for (Power p : Powers.innate()) {
            if (p.id().equals(id)) {
                return new Vec3(i, s.slot, s.golpe);
            }
            i++;
        }
        return new Vec3(-1, s.slot, s.golpe);
    }

    private static void info(Duel duel) {
        Side a = duel.a, b = duel.b;
        conta(duel, IDS, new Vec3(a.beam != null ? a.beam.id : 0, b.beam != null ? b.beam.id : 0, 0),
                new Vec3(a.ball != null ? a.ball.radius() : 0, b.ball != null ? b.ball.radius() : 0, 0), a.owner.getId(), b.owner.getId(), 0);
        SubNet.send(duel.level, INFO, duel.id, a.origin, b.origin, a.rgb, b.rgb, flown(duel));
        conta(duel, NOMES, soul(a), soul(b), 0, 0, 0);
    }

    // To whoever sees the clash. SubNet.send picks them by the first vector, which in these is not a place.
    private static void conta(Duel duel, int kind, Vec3 um, Vec3 dois, float a, float b, float c) {
        for (ServerPlayer p : duel.level.players()) {
            if (p.distanceToSqr(duel.point) < SubNet.VIEW_DISTANCE * SubNet.VIEW_DISTANCE) {
                SubNet.sendTo(p, kind, duel.id, um, dois, a, b, c);
            }
        }
    }

    private static void fase(Duel duel, int fase) {
        duel.fase = fase;
        duel.q = 0;
        SubNet.send(duel.level, FASE, duel.id, duel.point, new Vec3(duel.d.quem, duel.fraco ? 1 : 0, 0), fase, (float) duel.d.x, 0);
    }

    // ---------- every server tick ----------

    public static void tick() {
        // forget beams that stopped reporting
        Iterator<Shot> it = SHOTS.values().iterator();
        while (it.hasNext()) {
            Shot s = it.next();
            if (s.duel == null && (s.level == null || s.level.getGameTime() - s.seen > 40)) {
                it.remove();
            }
        }
        List<ServerLevel> levels = new ArrayList<>();
        for (Destructible.Attack ball : Destructible.clashablesAll()) {
            if (ball.level() instanceof ServerLevel l && !levels.contains(l)) {
                levels.add(l);
            }
        }
        for (ServerLevel l : levels) {
            tryBalls(l);
        }
        Iterator<Duel> dit = DUELS.iterator();
        while (dit.hasNext()) {
            Duel duel = dit.next();
            if (step(duel)) {
                duel.a.free();
                duel.b.free();
                for (Side s : new Side[] {duel.a, duel.b}) {
                    drop(s);
                }
                fase(duel, NADA);
                dit.remove();
            }
        }
    }

    // One tick of a clash; true when it is over.
    private static boolean step(Duel duel) {
        duel.age++;
        duel.q++;
        long now = duel.level.getGameTime();
        if (duel.fase <= DISPUTA && !duel.d.fim) {
            boolean aOk = duel.a.alive(now);
            boolean bOk = duel.b.alive(now);
            if (!aOk && !bOk) {
                return true;
            }
            if (!aOk || !bOk) {
                // one side fell out (died, was knocked out of the move): the other wins
                duel.d.acaba(aOk ? 1 : -1);
                rompe(duel);
            }
        }
        switch (duel.fase) {
            case ENCONTRO -> {
                // the world is stopped, then slow: the point settles in the middle
                duel.point = duel.met.lerp(duel.at(0), SubCommon.smooth((duel.q - 3) / 9f));
                if (duel.q == 12) {
                    vala(duel, 3);
                }
                if (duel.q >= T_ENCONTRO) {
                    fase(duel, DISPUTA);
                }
            }
            case DISPUTA -> disputa(duel);
            case SEGURA -> {
                if (duel.q >= T_SEGURA) {
                    duel.from = duel.point;
                    fase(duel, CORRE);
                }
            }
            case CORRE -> {
                Side lost = duel.loser();
                if (lost != null) {
                    double k = Math.pow(Math.min(1, duel.q / (double) T_CORRE), 1.7);
                    Vec3 to = lost.origin.add(duel.axis.scale(duel.d.quem > 0 ? -0.6 : 0.6));
                    duel.point = duel.from.lerp(to, k);
                }
                if (duel.q >= T_CORRE) {
                    if (lost == null || lost.falls() || !lost.there()) {
                        explode(duel);
                    } else if (duel.fraco) {
                        drop(lost);
                        fase(duel, DESINT);
                    } else {
                        pega(duel);
                    }
                }
            }
            case DESINT -> {
                Side lost = duel.loser();
                duel.point = lost.origin.add(duel.axis.scale((duel.d.quem > 0 ? -1 : 1) * Math.min(chega(duel), duel.len - 2)));
                if (duel.q >= T_DESINT || !lost.there()) {
                    pega(duel);
                }
            }
            case ARRASTA -> {
                if (arrasta(duel)) {
                    explode(duel);
                }
            }
            case EXPLODE -> {
                if (duel.q >= T_EXPLODE) {
                    if (duel.d.quem == 0) {
                        return true;
                    }
                    fase(duel, FIM);
                }
            }
            case FIM -> {
                boolean caido = !duel.fraco && !duel.loser().falls();
                if (duel.q == (caido ? T_CAIDO : 1)) {
                    duel.loser().free();
                }
                if (duel.q >= (caido ? T_CAIDO : 0) + T_VENCEDOR) {
                    return true;
                }
            }
            default -> {
            }
        }
        for (Side s : new Side[] {duel.a, duel.b}) {
            if (duel.fase < EXPLODE) {
                holdBall(duel, s);
                if (s.there()) {
                    SubCommon.busy(s.owner, 3);
                }
            }
        }
        if (duel.age % 20 == 0 && duel.fase < EXPLODE) {
            info(duel);
        }
        SubNet.send(duel.level, POINT, duel.id, duel.point, duel.axis, (float) duel.d.x, duel.fase, (float) (duel.foi / ARRASTO));
        return false;
    }

    // How far the light is from who it is about to erase: it comes slowly, then stands over them (a ball steps back, or it would
    // swallow the whole scene).
    private static double chega(Duel duel) {
        double q = duel.q * DT, cena = 1.15;
        boolean bola = duel.winner().ball != null;
        if (q < cena) {
            return Mth.lerp(q / cena, bola ? 12 : 14, 5);
        }
        double k = 1 - Math.min(1, (q - cena) / 0.9);
        return bola ? 3.4 + 12 * SubCommon.smooth((float) ((q - cena - 0.3) / 1.1)) : Mth.lerp(1 - k * k, 4, 1.1);
    }

    private static void disputa(Duel duel) {
        Disputa d = duel.d;
        press(duel, duel.a, 0);
        press(duel, duel.b, 1);
        d.passo(DT);
        for (Disputa.Aviso v : d.avisos) {
            SubNet.send(duel.level, PRESS, duel.id, duel.point, Vec3.ZERO, v.side(), v.what(), 0);
        }
        d.avisos.clear();
        duel.point = duel.at(d.x);
        // the feet slide back under the other's push
        recua(duel, duel.a, -1, Math.max(0, -d.x));
        recua(duel, duel.b, 1, Math.max(0, d.x));
        vala(duel, 4.5 + 14 * SubCommon.smooth((float) ((d.t - 0.4) / 4.2)));
        conta(duel, HUD, new Vec3(d.x, d.t, d.energia[0]), new Vec3(d.energia[1], d.soltando(0), d.soltando(1)),
                d.forcas[0], d.forcas[1], d.forte + 1);
        if (d.fim) {
            rompe(duel);
        }
    }

    private static void press(Duel duel, Side s, int l) {
        Disputa d = duel.d;
        int antes = d.apertos[l];
        if (s.owner instanceof ServerPlayer player) {
            for (; s.presses > 0; s.presses--) {
                d.aperta(l);
            }
            // the key held down counts as a calm press (0.29 s each)
            s.heldFor = player.getData(ModAttachments.POWER).abilityHeld ? s.heldFor + 1 : 0;
            if (s.heldFor >= 6) {
                s.heldFor = 0;
                d.aperta(l);
            }
            boolean shift = player.isShiftKeyDown();
            if (shift && !s.shiftWas) {
                d.solta(l);
            }
            s.shiftWas = shift;
        } else if (s.rival != null) {
            s.rival.passo(DT);
        }
        if (d.apertos[l] > antes) {
            SubNet.send(duel.level, PRESS, duel.id, duel.point, Vec3.ZERO, l, 0, 0);
        }
    }

    // The owner's feet slide back, up to 1.7 blocks, if there is room behind them.
    private static void recua(Duel duel, Side s, int sign, double k) {
        if (s.falls() || Math.abs(duel.axis.y) > 0.6) {
            return;
        }
        Vec3 back = SubCommon.flat(duel.axis).scale(sign * (0.18 + 1.5 * SubCommon.smooth((float) k)));
        Vec3 to = s.stood.add(back);
        if (duel.level.noCollision(s.owner, s.owner.getBoundingBox().move(to.subtract(s.owner.position())).deflate(0.05))) {
            s.at = to;
        }
    }

    // The trench the clash opens under the two powers, from the middle to the two sides, up to ate blocks.
    private static void vala(Duel duel, double ate) {
        if (!BlockRules.canBreak(duel.level) || Math.abs(duel.axis.y) > 0.6) {
            return;
        }
        ate = Math.min(ate, duel.len / 2 - 2.5);
        for (; duel.aberta < ate; duel.aberta += 1) {
            double c = Math.exp(-Math.pow(duel.aberta / 4.6, 2));
            for (int s = duel.aberta < 0.5 ? 1 : -1; s <= 1; s += 2) {
                Vec3 at = duel.at(0).add(duel.axis.scale(s * duel.aberta));
                double ground = DbCommon.groundY(duel.level, at);
                if (at.y - ground < 5) {
                    JjCommon.crater(duel.level, new Vec3(at.x, ground, at.z), (0.9 + 3.4 * c) * (0.72 + 0.56 * SubCommon.RANDOM.nextDouble()),
                            2 + 2 * c, duel.aberta < 6 ? 2 : 1);
                }
            }
        }
    }

    // The tug of war is decided: the breath before it breaks. From here on nobody from outside touches the two.
    private static void rompe(Duel duel) {
        Side lost = duel.loser();
        duel.fraco = lost != null && lost.there() && !lost.falls() && lost.owner.getHealth() < lost.owner.getMaxHealth() * POUCA_VIDA;
        for (Side s : new Side[] {duel.a, duel.b}) {
            if (s.there() && !s.falls()) {
                s.shield = Intangible.shield(s.owner, 20 * 20);
            }
        }
        fase(duel, SEGURA);
    }

    // The power of a side is over: its beam stops at once, its ball goes.
    private static void drop(Side s) {
        if (s.beam != null && s.beam.duel != null) {
            s.beam.done = true;
            s.beam.duel = null;
        }
        if (s.ball != null) {
            s.ball.erase();
        }
    }

    // ---------- the drag ----------

    private static void pega(Duel duel) {
        Side lost = duel.loser();
        drop(lost);
        Vec3 way = duel.axis.scale(duel.d.quem);
        boolean chao = SubCommon.aboveGround(duel.level, lost.owner.position(), 4) < 3;
        Vec3 flat = SubCommon.flat(way);
        // on the ground it goes along it; in the air, the way the power goes
        duel.way = chao || way.y > 0.75 ? flat.lengthSqr() < 0.01 ? way : flat.normalize() : way;
        if (Math.abs(way.y) > 0.8) {
            // from right above or below there is nowhere to be dragged to
            duel.travou = true;
        }
        fase(duel, ARRASTA);
    }

    private static boolean solid(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return !s.getCollisionShape(level, pos).isEmpty();
    }

    // The body goes, a tick of it; true when it got to the end (or to something that doesn't break).
    private static boolean arrasta(Duel duel) {
        Side lost = duel.loser();
        ServerLevel level = duel.level;
        if (duel.travou || !lost.there()) {
            return true;
        }
        if (duel.parado > 0) {
            // the hitstop of the wall
            duel.parado--;
            return false;
        }
        boolean quebra = BlockRules.canBreak(level);
        Vec3 at = lost.at;
        double left = ARRASTO / T_ARRASTA;
        while (left > 0) {
            double s = Math.min(0.5, left);
            left -= s;
            Vec3 next = at.add(duel.way.scale(s));
            // along the ground: read ahead of what the body itself is digging
            double y = DbCommon.groundY(level, next.add(duel.way.scale(quebra ? 4 : 0.3)).add(0, 1.2, 0));
            if (Math.abs(duel.way.y) < 1.0E-3 && y - next.y < 2.2) {
                next = new Vec3(next.x, next.y + Mth.clamp(y + 0.3 - next.y, -0.5, 0.6), next.z);
            } else if (duel.way.y < 0 && y > next.y - 0.3) {
                // it came down on the ground: from here on along it
                duel.way = SubCommon.flat(duel.way).normalize();
                next = new Vec3(next.x, y + 0.3, next.z);
            }
            BlockPos body = BlockPos.containing(next.x, next.y + 1.1, next.z);
            if (!level.isLoaded(body) || !level.getWorldBorder().isWithinBounds(body)) {
                return true;
            }
            if (solid(level, body) || solid(level, body.above())) {
                BlockState wall = level.getBlockState(solid(level, body) ? body : body.above());
                if (!quebra || wall.getDestroySpeed(level, body) < 0 || BlockRules.keeps(wall)) {
                    duel.travou = true;
                    return true;
                }
                if (duel.bateu == 0) {
                    duel.bateu = duel.q;
                    duel.parado = 2;
                    left = 0;
                    Vec3 hit = next.add(0, 1, 0);
                    SubNet.send(level, PEDRA, duel.id, hit, duel.way, 0, 0, 0);
                    BlocosVoando.crater(level, hit, 3.4, 0.7, 26);
                    JjCommon.carve(level, hit.add(0, 1, 0), 3.6, hit.subtract(duel.way.scale(3)));
                } else {
                    JjCommon.carve(level, next.add(0, 1, 0), 2.4, next.subtract(duel.way.scale(3)));
                }
            }
            at = next;
            duel.foi += s;
        }
        double k = duel.foi / ARRASTO;
        double ground = DbCommon.groundY(level, at.add(0, 1, 0));
        if (at.y - ground < 2.5) {
            JjCommon.crater(level, new Vec3(at.x, ground, at.z), (1.7 + 1.5 * k) * (0.75 + 0.5 * SubCommon.RANDOM.nextDouble()), k > 0.5 ? 3 : 2, 3);
        }
        lost.at = at;
        lost.origin = at.add(0, 1, 0);
        duel.point = lost.origin.subtract(duel.way.scale(1.5));
        return duel.foi >= ARRASTO;
    }

    // ---------- the blast ----------

    private static void explode(Duel duel) {
        ServerLevel level = duel.level;
        Side win = duel.winner(), lost = duel.loser();
        Vec3 at = lost != null ? lost.origin : duel.point;
        double ground = DbCommon.groundY(level, at);
        float maior = Math.max(duel.a.golpe, duel.b.golpe), menor = Math.min(duel.a.golpe, duel.b.golpe);
        // two charged moves 8.5, an ult in it 10 or 11, two quick ones less
        float size = maior >= ULT ? menor >= ULT ? 11 : 10 : maior >= CARREGADO ? 8.5f : 7;
        float sum = duel.a.power + duel.b.power;
        duel.boom = at;
        duel.point = at;
        Vec3 way = duel.way != null ? duel.way : duel.axis.scale(duel.d.quem);
        for (Side s : new Side[] {duel.a, duel.b}) {
            drop(s);
            s.unshield();
        }
        SubNet.send(level, BOOM, duel.id, at, new Vec3(ground, way.x, way.z), size, win != null ? win.rgb : 0xE6DAFF, duel.d.quem);
        fase(duel, EXPLODE);
        if (at.y - ground < 5) {
            double rb = size * 1.05 * (win == null ? 1.15 : 1);
            DbCommon.bigCrater(level, new Vec3(at.x, ground, at.z), rb, rb * 0.46, 6);
        }
        if (win == null) {
            // a draw: each side's half hits the other (and anyone near), both thrown away from the middle
            DbCommon.hurtRadius(duel.a.owner, level, at, size + 2, sum * 0.3f, 1.8, 0.6);
            DbCommon.hurtRadius(duel.b.owner, level, at, size + 2, sum * 0.3f, 1.8, 0.6);
            for (Side s : new Side[] {duel.a, duel.b}) {
                if (s.there() && !s.falls()) {
                    if (s.release != null) {
                        s.release.run();
                        s.release = null;
                    }
                    Combat.pushFrom(s.owner, at, 1.8, 0.7);
                }
            }
            return;
        }
        // everyone else near it
        for (LivingEntity t : Combat.inRadius(level, at, size, win.owner)) {
            if (t != lost.owner) {
                double k = 1 - 0.5 * Math.min(1, Combat.center(t).distanceTo(at) / size);
                Combat.hurtMagic(win.owner, t, (float) (sum * k));
                Combat.pushFrom(t, at, 1.6 * k, 0.6);
            }
        }
        if (win.there() && !win.falls()) {
            // out of their own blast's reach, held until the scene is over
            win.shield = Intangible.shield(win.owner, T_EXPLODE + T_CAIDO + T_VENCEDOR + 5);
            PowerData data = win.owner.getData(ModAttachments.POWER);
            if (data.hasPower()) {
                data.ult = Math.min(PowerData.MAX_ULT, data.ult + PowerData.MAX_ULT * ULT_DO_VENCEDOR);
            }
        }
        if (lost.there()) {
            perde(duel, win, lost, sum, way, at);
        }
    }

    // What losing costs.
    private static void perde(Duel duel, Side win, Side lost, float sum, Vec3 way, Vec3 at) {
        LivingEntity e = lost.owner;
        PowerData data = e.getData(ModAttachments.POWER);
        data.ult *= 0.5f;
        if (lost.slot >= 0 && lost.slot < data.cooldowns.length && data.cooldowns[lost.slot] > 0 && data.cooldowns[lost.slot] < PowerData.SPENT / 2) {
            data.cooldowns[lost.slot] *= 2;
        }
        int deitado = lost.falls() ? 0 : T_EXPLODE + T_CAIDO;
        KI_ATE.put(e, e.level().getGameTime() + deitado + KI_QUEBRADO);
        Defense.stop(e);
        PowerLogic.seal(e, deitado + KI_QUEBRADO);
        SubNet.send(duel.level, KI, e.getId(), at, Vec3.ZERO, deitado + KI_QUEBRADO, KI_QUEBRADO, 0);
        if (lost.falls()) {
            return;
        }
        if (lost.release != null) {
            // it falls into the crater on its own
            lost.release.run();
            lost.release = null;
        }
        if (duel.fraco) {
            CustomDeath.mark(e);
            Combat.hurtMagic(win.owner, e, e.getMaxHealth() * 50);
            if (!e.isAlive()) {
                return;
            }
            // it did not die (a totem, a boss held at its line): the clients give it its body back
            duel.fraco = false;
        } else {
            // the weaker one that held on takes less
            boolean fraca = duel.d.forte >= 0 && duel.d.forte != (lost == duel.a ? 0 : 1);
            Combat.hurtMagic(win.owner, e, (float) (sum * (fraca ? duel.d.dano() : 1)));
        }
        if (e.isAlive()) {
            Stun.apply(e, deitado, true);
            // after the stun, which cuts whatever pose there was
            SubCommon.pose(e, "clash.caido");
            Combat.push(e, way, 0.35, 0.5);
        }
    }

    public static void clear() {
        for (Duel duel : DUELS) {
            duel.a.free();
            duel.b.free();
        }
        DUELS.clear();
        SHOTS.clear();
        PREV.clear();
        KI_ATE.clear();
    }
}
