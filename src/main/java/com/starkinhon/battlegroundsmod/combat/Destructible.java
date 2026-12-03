// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Attacks in flight that something can destroy (Bills' hakaizinho erases them): each move tracks where its body is and
// how big it is, checks gone() every tick to stop itself, and calls end() when it is over on its own. onErase cleans up
// what the clients draw (the meteor, the fireball).
public final class Destructible {
    // A forgotten entry (a task cancelled by the Izanami never calls end) is dropped after this long.
    private static final int MAX_AGE = 20 * 120;

    public static final class Attack {
        private final ServerLevel level;
        private final Entity owner;
        private final long born;
        private final Runnable onErase;
        private Vec3 pos;
        private double radius;
        private boolean gone;
        private boolean ended;
        // Stopped in the air (Gojo's shockwave) until this game time: the task moving it does not run meanwhile.
        private long holdUntil;
        // Clash de poderes (combat/clash/Clash): only the launchables marked with clash() take part.
        private boolean clashable;
        private float clashWeight = 1;
        private int clashColor = 0xFFFFFF;
        private float clashPower;
        // Falls from the sky (Madara's meteor): winning against it blows it up high instead of sending it back to its owner.
        private boolean clashFalls;
        // Tracked for the clash or the hakaizinho only (trackClash, trackLoose): holding and the bots' threat scan leave it
        // alone, as before.
        private boolean clashOnly;
        // The hakaizinho can pulverize it (Stark 2026-12-03: "tudo que é lançado, menos boss"). True for track, false for
        // trackClash unless hakai() says so.
        private boolean erasable = true;
        // Over when this says so, even if its task never calls end() (a move with many ways out, like the Blue).
        private java.util.function.BooleanSupplier alive;
        // A ball the server streams to the clients every tick: while its task is paused by the clash, the clash sends it
        // through this (where it is held this tick). Null for a ball the clients fly on their own (the meteor, the giant
        // katon): those stop where they locked and the clients move them with the clash point (client/fx/ClashFx).
        private java.util.function.Consumer<Vec3> clashDraw;

        private Attack(ServerLevel level, Entity owner, Vec3 pos, double radius, Runnable onErase) {
            this.level = level;
            this.owner = owner;
            this.pos = pos;
            this.radius = radius;
            this.onErase = onErase;
            this.born = level.getGameTime();
        }

        public void move(Vec3 pos) {
            this.pos = pos;
        }

        public void resize(double radius) {
            this.radius = radius;
        }

        public Vec3 pos() {
            return pos;
        }

        public double radius() {
            return radius;
        }

        public Entity owner() {
            return owner;
        }

        // Erased: the move must stop now, without its impact.
        public boolean gone() {
            return gone;
        }

        public void end() {
            ended = true;
        }

        // Gone, ended or no longer alive: nothing more to do with it.
        boolean over() {
            return gone || ended || alive != null && !alive.getAsBoolean();
        }

        // The hakaizinho can pulverize it too, unless a boss threw it (Stark 2026-12-03: the end-game bosses' moves stay).
        public Attack hakai() {
            this.erasable = !(owner instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss);
            return this;
        }

        public boolean erasable() {
            return erasable;
        }

        public Attack whileAlive(java.util.function.BooleanSupplier alive) {
            this.alive = alive;
            return this;
        }

        // Stopped in the air right now: Tasks skips the moves linked to it, so it neither moves nor ages.
        public boolean held() {
            return !over() && level.getGameTime() < holdUntil;
        }

        // Takes part in the clash: how hard it pushes, its color (0xRRGGBB) and what it adds to the final blast.
        public Attack clash(float weight, int rgb, float power) {
            this.clashable = true;
            this.clashWeight = weight;
            this.clashColor = rgb;
            this.clashPower = power;
            return this;
        }

        public Attack clashDraw(java.util.function.Consumer<Vec3> draw) {
            this.clashDraw = draw;
            return this;
        }

        // Drawn by the clash this tick at at (no-op for a ball the clients fly on their own).
        public void clashDrawAt(Vec3 at) {
            if (clashDraw != null && !over()) {
                clashDraw.accept(at);
            }
        }

        public boolean clashStreamed() {
            return clashDraw != null;
        }

        public Attack clashFalls() {
            this.clashFalls = true;
            return this;
        }

        public boolean clashable() {
            return clashable;
        }

        public float clashWeight() {
            return clashWeight;
        }

        public int clashColor() {
            return clashColor;
        }

        public float clashPower() {
            return clashPower;
        }

        public boolean falls() {
            return clashFalls;
        }

        public ServerLevel level() {
            return level;
        }

        // Erased by the clash: the move stops without its impact (the clash made the blast) and the clients drop it.
        public void erase() {
            if (over()) {
                return;
            }
            gone = true;
            onErase.run();
        }

        public void hold(int ticks) {
            holdUntil = Math.max(holdUntil, level.getGameTime() + ticks);
        }
    }

    private static final List<Attack> LIVE = new ArrayList<>();

    private Destructible() {
    }

    public static Attack track(ServerLevel level, Entity owner, Vec3 pos, double radius, Runnable onErase) {
        prune();
        Attack attack = new Attack(level, owner, pos, radius, onErase);
        LIVE.add(attack);
        // The task that moves it is started right after this (or is the one running now): Tasks ties it to the attack.
        Tasks.link(attack);
        return attack;
    }

    // Same as track, for a launchable that only the clash should know about (the Genki Dama, the Supernova...): erasing,
    // holding and the bots' threat scan skip it, so nothing changes for it outside a clash.
    public static Attack trackClash(ServerLevel level, Entity owner, Vec3 pos, double radius, Runnable onErase) {
        Attack attack = track(level, owner, pos, radius, onErase);
        attack.clashOnly = true;
        attack.erasable = false;
        return attack;
    }

    // A thrown move only the hakaizinho should know about (the Kienzan, the Death Saucer, the Rasenshuriken, the Blue):
    // like trackClash, holding and the bots' threat scan skip it, so nothing else changes for it; erasing it does.
    public static Attack trackLoose(ServerLevel level, Entity owner, Vec3 pos, double radius, Runnable onErase) {
        Attack attack = track(level, owner, pos, radius, onErase);
        attack.clashOnly = true;
        return attack.hakai();
    }

    // The live clashable balls of a level (combat/clash/Clash).
    public static List<Attack> clashables(ServerLevel level) {
        prune();
        List<Attack> out = new ArrayList<>();
        for (Attack attack : LIVE) {
            if (attack.clashable && attack.level == level && !attack.over()) {
                out.add(attack);
            }
        }
        return out;
    }

    public static List<Attack> clashablesAll() {
        prune();
        List<Attack> out = new ArrayList<>();
        for (Attack attack : LIVE) {
            if (attack.clashable && !attack.over()) {
                out.add(attack);
            }
        }
        return out;
    }

    // Erases every attack whose body touches the segment from a to b widened by radius, except the ones of spare (null
    // for none). Returns them, so the caller can show where each one was pulverized.
    public static List<Attack> eraseAlong(ServerLevel level, Vec3 a, Vec3 b, double radius, Entity spare) {
        prune();
        List<Attack> erased = new ArrayList<>();
        for (Attack attack : List.copyOf(LIVE)) {
            if (attack.level != level || attack.over() || !attack.erasable || attack.owner == spare && spare != null) {
                continue;
            }
            if (distanceToSegment(attack.pos, a, b) <= attack.radius + radius) {
                attack.gone = true;
                erased.add(attack);
                attack.onErase.run();
            }
        }
        LIVE.removeAll(erased);
        return erased;
    }

    // Stops in the air, for ticks more, every attack whose body is within radius of center (Gojo's shockwave), except
    // the ones of spare. Their moves resume where they were when the hold runs out, unless they are erased first.
    public static void holdAround(ServerLevel level, Vec3 center, double radius, int ticks, Entity spare) {
        prune();
        for (Attack attack : LIVE) {
            if (attack.level == level && !attack.over() && !attack.clashOnly && (spare == null || attack.owner != spare)
                    && attack.pos.distanceTo(center) <= attack.radius + radius) {
                attack.hold(ticks);
            }
        }
    }

    // The closest attack in flight that is not me's own and whose body comes within range of me, or null.
    public static Attack nearestThreat(ServerLevel level, Entity me, double range) {
        prune();
        Attack best = null;
        double bestGap = range;
        for (Attack attack : LIVE) {
            if (attack.level != level || attack.over() || attack.clashOnly || attack.owner == me) {
                continue;
            }
            double gap = attack.pos.distanceTo(me.position()) - attack.radius;
            if (gap <= bestGap) {
                bestGap = gap;
                best = attack;
            }
        }
        return best;
    }

    // The closest attack in flight that the hakaizinho can erase, not me's own, whose body comes within range of me, or
    // null (the Bills boss shooting down what is thrown at him).
    public static Attack nearestErasable(ServerLevel level, Entity me, double range) {
        prune();
        Attack best = null;
        double bestGap = range;
        for (Attack attack : LIVE) {
            if (attack.level != level || attack.over() || !attack.erasable || attack.owner == me) {
                continue;
            }
            double gap = attack.pos.distanceTo(me.position()) - attack.radius;
            if (gap <= bestGap) {
                bestGap = gap;
                best = attack;
            }
        }
        return best;
    }

    // Tells the clients near pos to stop drawing what skill had there (a meteor, a slash, a falling sphere).
    public static void sendErase(ServerLevel level, String skill, Vec3 pos, double radius) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos) < 256 * 256) {
                PacketDistributor.sendToPlayer(player, new ModPayloads.EraseAttack(skill, pos, (float) radius));
            }
        }
    }

    public static void clear() {
        LIVE.clear();
    }

    private static void prune() {
        LIVE.removeIf(attack -> attack.over() || attack.level.getGameTime() - attack.born > MAX_AGE);
    }

    private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double length = ab.lengthSqr();
        double t = length < 1.0E-8 ? 0 : Math.max(0, Math.min(1, p.subtract(a).dot(ab) / length));
        return p.distanceTo(a.add(ab.scale(t)));
    }
}
