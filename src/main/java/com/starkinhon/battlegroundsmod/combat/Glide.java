// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.EnumSet;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.Vec3;

// Moving fighters by velocity only, never by teleport (Stark 2026-12-02: the dashes and grabs felt "like code placing me
// in positions"). A teleport puts a player on the new spot with no frames in between (their client draws it in 20 steps a
// second and drops their speed to zero); a velocity is flown by their own client and drawn smooth every frame, and it
// carries on for a moment after the server stops sending it. The idea comes from the Grand Line mod (MIT): dashes only
// set the speed, end keeping a part of it (a slide, not a dead stop), and a grab pulls who is caught like a spring.
public final class Glide {
    // What a dash keeps of its speed when it ends: they slide out of it instead of freezing on the spot.
    public static final double END_KEEP = 0.3;
    // The share of the gap a closing move covers each tick: it starts fast and settles on the spot, never past it.
    public static final double CLOSE = 0.6;
    // Close enough to count as there.
    public static final double ARRIVED = 0.4;

    private Glide() {
    }

    // Sets the speed and makes sure it reaches their client this tick.
    public static void push(LivingEntity entity, Vec3 velocity) {
        entity.setDeltaMovement(velocity);
        entity.hurtMarked = true;
    }

    // The end of a dash: keeps END_KEEP of the flat speed.
    public static void ease(LivingEntity entity) {
        ease(entity, END_KEEP);
    }

    public static void ease(LivingEntity entity, double keep) {
        Vec3 now = entity.getDeltaMovement();
        push(entity, new Vec3(now.x * keep, now.y, now.z * keep));
    }

    // One tick of moving on the ground towards spot: at most speed, and over the last stretch a share (CLOSE) of what is
    // left, so they settle on it. Height is left to gravity (never rising more than 0.1). Returns the flat distance left
    // before this tick's move.
    public static double towards(LivingEntity entity, Vec3 spot, double speed) {
        return towards(entity, spot, speed, CLOSE);
    }

    // Same, closing this share of the gap each tick (higher settles sooner).
    public static double towards(LivingEntity entity, Vec3 spot, double speed, double share) {
        Vec3 gap = spot.subtract(entity.position());
        double left = Math.sqrt(gap.x * gap.x + gap.z * gap.z);
        if (left < 1.0E-3) {
            push(entity, new Vec3(0, Math.min(entity.getDeltaMovement().y, 0.1), 0));
            return left;
        }
        double step = Math.min(speed, left * share);
        push(entity, new Vec3(gap.x / left * step, Math.min(entity.getDeltaMovement().y, 0.1), gap.z / left * step));
        return left;
    }

    // The last bit of a dash that a player's client flies (it runs a tick behind the server's plan and ends a step short
    // or long): instead of a teleport onto the end spot, one last push of a share of the gap, so they glide onto it and
    // friction settles them. Others (their moves are drawn smooth on every screen) are put on it exactly.
    public static void settle(LivingEntity entity, Vec3 spot) {
        if (entity instanceof ServerPlayer) {
            Vec3 gap = spot.subtract(entity.position());
            push(entity, new Vec3(gap.x * CLOSE, Math.min(entity.getDeltaMovement().y, 0.1), gap.z * CLOSE));
        } else {
            entity.moveTo(spot.x, spot.y, spot.z, entity.getYRot(), entity.getXRot());
        }
    }

    // Turns someone to look this way without moving them. For a player the position goes as relative zero, so their
    // client keeps its own place and speed (an absolute teleport put them on the server's last known spot and stopped them).
    // Vanilla takes the position absolute and sends (given - current) for the relative axes: current goes in, zero goes out.
    public static void turn(LivingEntity entity, float yaw, float pitch) {
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        entity.setYHeadRot(yaw);
        entity.setYBodyRot(yaw);
        if (entity instanceof ServerPlayer player) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, pitch, EnumSet.of(RelativeMovement.X, RelativeMovement.Y, RelativeMovement.Z));
        }
    }
}
