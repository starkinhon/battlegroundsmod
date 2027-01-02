// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Holds entities completely still for a while (used during cutscenes): no walking, turning, attacking or skills.
// Mobs get their AI switched off; players are put back in place every tick. Attacks and item use are blocked in
// PowerEvents, skills in PowerLogic.
public final class Freeze {
    // One hold on an entity: whose move made it (Tasks.owner()), where it keeps them, and how long it has run.
    private static final class Grip {
        final Entity owner;
        final IntFunction<Vec3> anchor;
        final boolean lookFree;
        // A player moved by their own client along the same path (holdDriven): only put back when this far off.
        final double slack;
        final float startYaw;
        final float startPitch;
        // holdLoose: paralyzed, not nailed. Hits still throw them, but only within this (the expansion's barrier); null
        // for every other hold.
        UnaryOperator<Vec3> bound;
        // The throw of the last hit, carried out a tick at a time and dying off (mobs; players' own clients fly them).
        Vec3 push;
        // Set by place: where this hold keeps them, over its own anchor.
        Vec3 at;
        // Where the anchor was last tick, and whether it has moved: a player carried along it is flown by speed (carry).
        Vec3 last;
        int lastAge = -2;
        boolean carried;
        int age;
        boolean done;

        Grip(Entity owner, IntFunction<Vec3> anchor, boolean lookFree, double slack, float startYaw, float startPitch) {
            this.owner = owner;
            this.anchor = anchor;
            this.lookFree = lookFree;
            this.slack = slack;
            this.startYaw = startYaw;
            this.startPitch = startPitch;
        }
    }

    // Every hold an entity is under. Only the newest one moves them (two moves holding the same target used to pull it
    // to two places every tick: it shook between them, and the longer one pulled it back at the end, Stark 2026-11-08).
    private static final class Hold {
        final List<Grip> grips = new ArrayList<>();
        boolean hadNoAi;
        // Set by face: the way they are kept looking, over the one each hold started with.
        float faceYaw = Float.NaN;
        float facePitch;

        Grip top() {
            return grips.isEmpty() ? null : grips.get(grips.size() - 1);
        }

        // Kept in place but free to look around (holdLookFree) only while every hold on them is that kind.
        boolean lookFree() {
            for (Grip grip : grips) {
                if (!grip.lookFree) {
                    return false;
                }
            }
            return true;
        }
    }

    private static final Map<Entity, Hold> HELD = new HashMap<>();

    private Freeze() {
    }

    public static boolean isFrozen(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        return HELD.containsKey(entity) || com.starkinhon.battlegroundsmod.convidado.Convidados.preso(entity);
    }

    // Held by a move of this mod (not of the guest one).
    public static boolean holds(Entity entity) {
        return HELD.containsKey(entity);
    }

    // Held right now by a loose hold (holdLoose: paralyzed inside an expansion), not by some move carrying them about.
    public static boolean heldLoose(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        Hold hold = HELD.get(entity);
        Grip top = hold != null ? hold.top() : null;
        return top != null && top.bound != null;
    }

    // Each hold returns the action that ends it (only it: the entity's other holds go on).
    public static Runnable hold(LivingEntity entity, int ticks) {
        Vec3 pos = entity.position();
        return hold(entity, ticks, age -> pos);
    }

    // Same, but the entity is kept at anchor(age) each tick instead of where it stood (used to carry someone around).
    public static Runnable hold(LivingEntity entity, int ticks, IntFunction<Vec3> anchor) {
        return hold(entity, ticks, anchor, false);
    }

    // Paralyzed inside an expansion (Gojo's Vazio Infinito, Sukuna's Santuário): they can't walk, attack or use skills,
    // but a hit still throws them like anyone, never past the barrier (bound puts a spot back inside it). Stark,
    // 2026-11-09: "o mob pode ser movido por hits e dano, pra n ficar totalmente paralisado no msm lugar, só que sem
    // conseguir sair da barreira da expansão".
    public static Runnable holdLoose(LivingEntity entity, int ticks, UnaryOperator<Vec3> bound) {
        Vec3 pos = entity.position();
        Hold before = HELD.get(entity);
        // The expansions renew their hold every few ticks: a throw still going on carries over to the new one.
        Vec3 push = before != null && before.top() != null ? before.top().push : null;
        Runnable release = hold(entity, ticks, age -> pos, false, 0);
        Hold hold = HELD.get(entity);
        if (hold != null && hold.top() != null) {
            hold.top().bound = bound;
            hold.top().push = push;
        }
        return release;
    }

    // Same as hold, but the camera stays free: they can't walk, jump, attack or use skills, yet can turn and look around
    // (like Madara's Katon). Turning changes nothing for the move, which aims by positions, not by where they look.
    public static Runnable holdLookFree(LivingEntity entity, int ticks) {
        Vec3 pos = entity.position();
        return hold(entity, ticks, age -> pos, true, 0);
    }

    // Carried along anchor(age) with the camera free.
    public static Runnable holdLookFree(LivingEntity entity, int ticks, IntFunction<Vec3> anchor) {
        return hold(entity, ticks, anchor, true, 0);
    }

    // Same, for a move whose path the player's own client also follows tick by tick (so their view glides instead of
    // jumping with every teleport, Sukuna's B): a player is only put back when more than slack blocks off the anchor
    // (lag puts the two a tick or so apart). Others are carried exactly.
    public static Runnable holdDriven(LivingEntity entity, int ticks, IntFunction<Vec3> anchor, double slack) {
        return hold(entity, ticks, anchor, true, entity instanceof ServerPlayer ? slack : 0);
    }

    private static Runnable hold(LivingEntity entity, int ticks, IntFunction<Vec3> anchor, boolean lookFree) {
        return hold(entity, ticks, anchor, lookFree, 0);
    }

    private static Runnable hold(LivingEntity entity, int ticks, IntFunction<Vec3> anchor, boolean lookFree, double slack) {
        if (ticks <= 0) {
            return () -> {
            };
        }
        Hold hold = HELD.computeIfAbsent(entity, e -> new Hold());
        if (hold.grips.isEmpty() && entity instanceof Mob mob) {
            hold.hadNoAi = mob.isNoAi();
            mob.setNoAi(true);
            if (!hold.hadNoAi) {
                // Saved with the mob: if it is written to disk while held (the world closed, its chunk unloaded), NoAI
                // went with it and it came back a statue for good. onJoin turns its AI back on when it loads.
                mob.addTag(FROZEN_TAG);
            }
        }
        Grip grip = new Grip(Tasks.owner(), anchor, lookFree, slack, entity.getYRot(), entity.getXRot());
        hold.grips.add(grip);
        Tasks.addSystem(age -> {
            if (grip.done) {
                // Let go early (free, or its own release).
                return true;
            }
            grip.age = age;
            if (age >= ticks || !entity.isAlive() || entity.isRemoved()) {
                release(entity, grip);
                return true;
            }
            if (HELD.get(entity) != hold || hold.top() != grip) {
                // A newer hold has them: it is the one that moves them.
                return false;
            }
            Vec3 pos;
            try {
                pos = grip.at != null ? grip.at : anchor.apply(age);
            } catch (RuntimeException e) {
                // a move's anchor that fails must not keep them held for good (every skill is blocked while held)
                com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.error("Freeze anchor failed", e);
                release(entity, grip);
                return true;
            }
            if (grip.slack > 0) {
                // their client flies them; the server only steps in when they drift too far
                if (entity.position().distanceToSqr(pos) > grip.slack * grip.slack && entity instanceof ServerPlayer player) {
                    lookFreeTeleport(player, pos);
                }
                // The path goes through whatever stands in it (it was planned on flat ground): without this the server
                // checked each step his client sent against the blocks, found him "moved wrongly" and threw him back,
                // so he teleported about (Stark 2026-11-09, the B in a real fight). Player.tick sets it back to
                // isSpectator() at the start of every tick; the client's steps arrive between ticks, after this.
                entity.noPhysics = true;
                entity.resetFallDistance();
                return false;
            }
            if (grip.bound != null) {
                Vec3 thrown = loose(entity, grip, pos);
                if (thrown == null) {
                    // A player just hit: their own client flies them (the knockback it was sent); kept inside only.
                    return false;
                }
                pos = thrown;
            }
            if (entity instanceof ServerPlayer player && carry(player, grip, pos)) {
                return false;
            }
            entity.setDeltaMovement(Vec3.ZERO);
            if (hold.lookFree()) {
                // Only the position is put back; the rotation is sent as relative zero so the camera is never yanked.
                if (entity.position().distanceToSqr(pos) > 1.0E-4) {
                    if (entity instanceof ServerPlayer player) {
                        lookFreeTeleport(player, pos);
                    } else {
                        entity.moveTo(pos.x, pos.y, pos.z, entity.getYRot(), entity.getXRot());
                    }
                }
                entity.hurtMarked = true;
                return false;
            }
            boolean faced = !Float.isNaN(hold.faceYaw);
            float yRot = faced ? hold.faceYaw : grip.startYaw;
            float xRot = faced ? hold.facePitch : grip.startPitch;
            boolean moved = entity.position().distanceToSqr(pos) > 1.0E-4 || entity.getYRot() != yRot || entity.getXRot() != xRot;
            if (moved) {
                if (entity instanceof ServerPlayer player) {
                    player.connection.teleport(pos.x, pos.y, pos.z, yRot, xRot);
                } else {
                    entity.moveTo(pos.x, pos.y, pos.z, yRot, xRot);
                }
            }
            entity.hurtMarked = true;
            return false;
        });
        return () -> release(entity, grip);
    }

    // A player carried along a moving anchor (a grab lifting them, a slam, a dash that takes them along) is flown there by
    // speed instead of put there by a teleport every tick (Stark 2026-12-02: moves felt like "code placing me in
    // positions"). A teleport lands them with no frames in between and stops them; a speed is flown by their own client
    // and drawn smooth every frame. Each tick: the anchor's own step this tick, plus a share of how far off they are.
    // A hold that never moves keeps putting them back exactly (a hitstop must not drift). Way off (a wall in the path,
    // lag) they are put back as before. Their camera is left free while carried; face() still turns it.
    private static boolean carry(ServerPlayer player, Grip grip, Vec3 pos) {
        // Only a step from the tick just before counts (a newer hold may have had them in between).
        Vec3 prev = grip.lastAge == grip.age - 1 ? grip.last : null;
        grip.last = pos;
        grip.lastAge = grip.age;
        boolean moving = prev != null && prev.distanceToSqr(pos) > 1.0E-6 && prev.distanceToSqr(pos) < CARRY_SNAP * CARRY_SNAP;
        if (moving) {
            grip.carried = true;
        }
        if (!grip.carried) {
            return false;
        }
        Vec3 here = player.position();
        if (here.distanceToSqr(pos) > CARRY_SNAP * CARRY_SNAP) {
            return false;
        }
        Vec3 velocity = pos.subtract(here).scale(CARRY_PULL);
        if (moving) {
            velocity = velocity.add(pos.subtract(prev));
        } else if (velocity.lengthSqr() < 1.0E-5) {
            // settled on a spot that stopped moving
            velocity = Vec3.ZERO;
        }
        player.setDeltaMovement(velocity);
        player.hurtMarked = true;
        player.resetFallDistance();
        return true;
    }

    // carry: the share of how far off they are closed each tick, and how far off they may be before being put back.
    private static final double CARRY_PULL = 0.6;
    private static final double CARRY_SNAP = 3.0;

    // A loose hold's tick: where they are kept now that a hit may have thrown them. null for a player in the middle of a
    // hit (their client moves them; the server only keeps them inside the barrier).
    private static Vec3 loose(LivingEntity entity, Grip grip, Vec3 pos) {
        if (entity instanceof ServerPlayer player) {
            Vec3 here = player.position();
            if (player.hurtTime <= 0) {
                return pos;
            }
            Vec3 inside = grip.bound.apply(here);
            if (inside.distanceToSqr(here) > 1.0E-4) {
                lookFreeTeleport(player, new Vec3(inside.x, here.y, inside.z));
            }
            grip.at = new Vec3(inside.x, pos.y, inside.z);
            return null;
        }
        Vec3 v = entity.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 0.0025 && (grip.push == null || v.horizontalDistanceSqr() > grip.push.horizontalDistanceSqr())) {
            // A hit's knockback: thrown from where they are kept.
            grip.push = new Vec3(v.x, 0, v.z);
        }
        if (grip.push == null) {
            return pos;
        }
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setPos(pos.x, pos.y, pos.z);
        entity.move(MoverType.SELF, grip.push);
        Vec3 inside = grip.bound.apply(entity.position());
        Vec3 next = new Vec3(inside.x, pos.y, inside.z);
        grip.at = next;
        grip.push = grip.push.scale(0.7);
        if (grip.push.horizontalDistanceSqr() < 0.0025) {
            grip.push = null;
        }
        return next;
    }

    // Moves a player without touching the camera. Vanilla's relative teleport sends (yaw - current yaw) and also sets the
    // server rotation to the yaw given, so passing 0, 0 snapped the view (and the body others see) to yaw 0 / pitch 0.
    // Passing the current rotation makes the sent turn exactly zero and keeps the server rotation as it is.
    private static void lookFreeTeleport(ServerPlayer player, Vec3 pos) {
        player.connection.teleport(pos.x, pos.y, pos.z, player.getYRot(), player.getXRot(),
                EnumSet.of(RelativeMovement.Y_ROT, RelativeMovement.X_ROT));
    }

    // Turns someone held still to look this way, and keeps them so while the hold lasts.
    public static void face(LivingEntity entity, float yaw, float pitch) {
        Hold hold = HELD.get(entity);
        if (hold != null) {
            hold.faceYaw = yaw;
            hold.facePitch = pitch;
        }
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        entity.setYHeadRot(yaw);
        entity.setYBodyRot(yaw);
        if (entity instanceof ServerPlayer player) {
            // Only the view turns: the position goes as relative zero, so a player being carried keeps flying smooth
            // (an absolute one put them on the server's copy of them and stopped them).
            player.connection.teleport(entity.getX(), entity.getY(), entity.getZ(), yaw, pitch,
                    EnumSet.of(RelativeMovement.X, RelativeMovement.Y, RelativeMovement.Z));
        }
    }

    // Puts someone held still at pos looking this way, and keeps them there while the hold lasts: the holds of whoever is
    // moving them (Tasks.owner()), or the newest one if none is theirs.
    public static void place(LivingEntity entity, Vec3 pos, float yaw, float pitch) {
        Hold hold = HELD.get(entity);
        if (hold != null) {
            Entity owner = Tasks.owner();
            boolean mine = false;
            for (Grip grip : hold.grips) {
                if (owner != null && grip.owner == owner) {
                    grip.at = pos;
                    mine = true;
                }
            }
            if (!mine && hold.top() != null) {
                hold.top().at = pos;
            }
        }
        if (hold != null && hold.lookFree() && entity instanceof ServerPlayer player) {
            // Free look: move them, but leave the camera where they are pointing it.
            lookFreeTeleport(player, pos);
            return;
        }
        if (entity instanceof ServerPlayer player) {
            player.connection.teleport(pos.x, pos.y, pos.z, yaw, pitch);
        } else {
            entity.moveTo(pos.x, pos.y, pos.z, yaw, pitch);
        }
        face(entity, yaw, pitch);
    }

    // Lets go of the holds the move running now made on entity (Tasks.owner(); holds of no known owner go too), right
    // away. Holds someone else's move has on them go on: a skill ending used to drop the target out of another one's
    // grab in mid-air (Stark 2026-11-08). With no known owner running, every hold goes.
    public static void free(Entity entity) {
        Hold hold = HELD.get(entity);
        if (hold == null) {
            return;
        }
        Entity owner = Tasks.owner();
        for (Grip grip : new ArrayList<>(hold.grips)) {
            if (owner == null || grip.owner == null || grip.owner == owner) {
                release(entity, grip);
            }
        }
    }

    // Whose move holds entity now (the newest hold, the one that moves them), or null when no hold has them.
    public static Entity holder(Entity entity) {
        Hold hold = HELD.get(entity);
        Grip top = hold == null ? null : hold.top();
        return top == null ? null : top.owner;
    }

    // Lets go of the holds entity's own moves put on it (a cast that kept them still), when someone else's grab takes
    // them: those would otherwise outlast or overtake the grab.
    public static void freeOwn(Entity entity) {
        Hold hold = HELD.get(entity);
        if (hold == null) {
            return;
        }
        for (Grip grip : new ArrayList<>(hold.grips)) {
            if (grip.owner == entity) {
                release(entity, grip);
            }
        }
    }

    // Lets go of every hold on entity, whoever made it (a boss's new phase, a cutscene that takes over).
    public static void freeAll(Entity entity) {
        Hold hold = HELD.get(entity);
        if (hold == null) {
            return;
        }
        for (Grip grip : new ArrayList<>(hold.grips)) {
            release(entity, grip);
        }
    }

    private static void release(Entity entity, Grip grip) {
        grip.done = true;
        if (grip.slack > 0 && entity instanceof net.minecraft.world.entity.player.Player player) {
            player.noPhysics = player.isSpectator();
        }
        Hold hold = HELD.get(entity);
        if (hold == null || !hold.grips.remove(grip) || !hold.grips.isEmpty()) {
            return;
        }
        HELD.remove(entity);
        if (entity instanceof Mob mob) {
            mob.setNoAi(hold.hadNoAi);
            mob.removeTag(FROZEN_TAG);
        }
        if (entity instanceof LivingEntity living && living.isAlive() && !living.isRemoved()) {
            Vec3 at = living.position(), over = overBedrock(living, at, 1);
            if (over != at) {
                if (living instanceof ServerPlayer player) {
                    lookFreeTeleport(player, over);
                } else {
                    living.setPos(over.x, over.y, over.z);
                }
            }
        }
    }

    // at, or up to max higher when that would leave entity's feet inside a block that never breaks (bedrock, a barrier).
    // Whoever is let go with the feet even a little inside a block falls through it, and under the bedrock there is only
    // the void (Stark 2026-12-29, the Bajrang Gun). Gives back at itself when there is nothing to do.
    public static Vec3 overBedrock(LivingEntity entity, Vec3 at, double max) {
        Level level = entity.level();
        double w = entity.getBbWidth() / 2 - 1.0E-4, y = at.y;
        for (int i = 0; i < 24; i++) {
            AABB box = new AABB(at.x - w, y + 1.0E-4, at.z - w, at.x + w, y + entity.getBbHeight() - 1.0E-4, at.z + w);
            double top = y;
            for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
                BlockState state = level.getBlockState(p);
                if (state.isAir() || state.getDestroySpeed(level, p) >= 0) {
                    continue;
                }
                for (AABB part : state.getCollisionShape(level, p).toAabbs()) {
                    AABB solid = part.move(p);
                    if (solid.intersects(box)) {
                        top = Math.max(top, solid.maxY);
                    }
                }
            }
            if (top <= y) {
                return y == at.y ? at : new Vec3(at.x, y, at.z);
            }
            if (top > at.y + max + 1.0E-6) {
                // beside a wall of it, not standing in the floor
                return at;
            }
            y = top;
        }
        return at;
    }

    public static void clear() {
        HELD.clear();
    }

    private static final String FROZEN_TAG = "soulsbattlegrounds.frozen";

    // For other code that switches a mob's AI off for a while (Ino piloting it): the same saved mark, so a mob written to
    // disk meanwhile comes back with its AI. untagNoAi when it is given back.
    public static void tagNoAi(Mob mob) {
        mob.addTag(FROZEN_TAG);
    }

    public static void untagNoAi(Mob mob) {
        if (!HELD.containsKey(mob)) {
            mob.removeTag(FROZEN_TAG);
        }
    }

    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Freeze::onJoin);
    }

    // A mob saved while a hold had switched its AI off comes back with it on.
    private static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && mob.getTags().contains(FROZEN_TAG)
                && !HELD.containsKey(mob)) {
            mob.removeTag(FROZEN_TAG);
            mob.setNoAi(false);
        }
    }
}
