// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.AirPath;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// The air fight's blows on the client (combat/AirDuel): the server says who throws what at whom, and every client walks
// the same path itself, tick by tick between its own frames: the local player through FlightClient (step), everyone else
// it sees here (tick), after Minecraft moved them. So a blow is one smooth curve on every screen, whatever the ping.
public final class AirDuelClient {
    private static final class Blow {
        int target;
        AirPath path;
        int age;
    }

    private static final class Trail {
        int face;
        List<Vec3> points;
        int age;
    }

    private static final class Hold {
        int held;
        double start;
        Vec3 from;
        int age;
    }

    private static final Map<Integer, Blow> BLOWS = new HashMap<>();
    private static final Map<Integer, Trail> TRAILS = new HashMap<>();
    private static final Map<Integer, Hold> HOLDS = new HashMap<>();

    private AirDuelClient() {
    }

    public static void clear() {
        BLOWS.clear();
        TRAILS.clear();
        HOLDS.clear();
    }

    private static LivingEntity entity(int id) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.level.getEntity(id) instanceof LivingEntity living ? living : null;
    }

    // ------------------------------------------------------------------ from the server

    static void blow(int id, int target, int move, int ticks, int flags) {
        LivingEntity e = entity(id), t = entity(target);
        if (ticks <= 0 || e == null || t == null || move < 0 || move >= AirPath.Move.values().length) {
            BLOWS.remove(id);
            return;
        }
        Vec3 speed = e == Minecraft.getInstance().player ? FlightClient.velocity() : e.position().subtract(e.xo, e.yo, e.zo).scale(20);
        Blow b = new Blow();
        b.target = target;
        b.path = new AirPath(AirPath.Move.values()[move], ticks, flags, e.position(), speed == null ? Vec3.ZERO : speed, t.position(), e.getLookAngle());
        BLOWS.put(id, b);
    }

    static void trail(int id, int face, List<Vec3> points) {
        BLOWS.remove(id);
        if (points.isEmpty()) {
            TRAILS.remove(id);
            return;
        }
        Trail t = new Trail();
        t.face = face;
        t.points = points;
        TRAILS.put(id, t);
    }

    static void hold(int holder, int held, float start, boolean on) {
        LivingEntity e = entity(held);
        BLOWS.remove(holder);
        if (!on || e == null) {
            HOLDS.remove(holder);
            return;
        }
        BLOWS.remove(held);
        Hold h = new Hold();
        h.held = held;
        h.start = start;
        h.from = e.position();
        HOLDS.put(holder, h);
    }

    // ------------------------------------------------------------------ moving

    // The next spot of whoever a path has, or null. Walks it on: once a tick for each.
    private static Vec3 next(LivingEntity e) {
        int id = e.getId();
        Trail t = TRAILS.get(id);
        if (t != null) {
            Vec3 at = t.points.get(Math.min(t.age, t.points.size() - 1));
            if (++t.age > t.points.size() + 20) {
                TRAILS.remove(id);
            }
            return at;
        }
        Hold own = HOLDS.get(id);
        if (own != null) {
            if (++own.age > 60 || entity(own.held) == null) {
                HOLDS.remove(id);
            }
            return e.position();
        }
        for (Map.Entry<Integer, Hold> h : HOLDS.entrySet()) {
            if (h.getValue().held == id) {
                LivingEntity holder = entity(h.getKey());
                return holder == null ? null : AirPath.held(holder.position(), h.getValue().start, h.getValue().age, h.getValue().from);
            }
        }
        Blow b = BLOWS.get(id);
        if (b == null || b.age >= b.path.ticks) {
            return null;
        }
        LivingEntity target = entity(b.target);
        if (target == null) {
            BLOWS.remove(id);
            return null;
        }
        return e.position().add(b.path.step(++b.age, e.position(), target.position()));
    }

    // The local player's movement this tick, or null: nothing has it. Called by FlightClient before the player moves.
    static Vec3 step(LocalPlayer player) {
        Vec3 at = next(player);
        if (at == null) {
            return null;
        }
        Vec3 d = at.subtract(player.position());
        return d.length() > 6 ? d.normalize().scale(6) : d;
    }

    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || BLOWS.isEmpty() && TRAILS.isEmpty() && HOLDS.isEmpty() || minecraft.isPaused()) {
            return;
        }
        java.util.Set<Integer> moving = new java.util.HashSet<>(TRAILS.keySet());
        moving.addAll(HOLDS.keySet());
        moving.addAll(BLOWS.keySet());
        for (int id : moving) {
            place(minecraft, id);
        }
        for (Hold h : List.copyOf(HOLDS.values())) {
            place(minecraft, h.held);
        }
        BLOWS.entrySet().removeIf(b -> b.getValue().age >= b.getValue().path.ticks && ++b.getValue().age > b.getValue().path.ticks + b.getValue().path.move.end);
    }

    private static void place(Minecraft minecraft, int id) {
        LivingEntity e = entity(id);
        if (e == null || e == minecraft.player) {
            return;
        }
        Vec3 at = next(e);
        if (at != null) {
            e.setPos(at.x, at.y, at.z);
        }
    }

    // ------------------------------------------------------------------ the bodies and the view

    // The local player has someone by the ankles: the view is free, to aim the throw.
    public static boolean aiming() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && HOLDS.containsKey(player.getId());
    }

    // In a pose of the air fight (the clips ar.*).
    static boolean posed(LivingEntity e) {
        String clip = SkillAnimations.activeKeyframeName(e);
        return clip != null && clip.startsWith("ar.") || TRAILS.containsKey(e.getId()) || !Float.isNaN(spinStart(e));
    }

    // The heading the grab's spin started at, or NaN.
    static float spinStart(LivingEntity e) {
        Hold own = HOLDS.get(e.getId());
        if (own != null) {
            return (float) own.start;
        }
        for (Hold h : HOLDS.values()) {
            if (h.held == e.getId()) {
                return (float) h.start;
            }
        }
        return Float.NaN;
    }

    // Whoever it is hitting or meeting right now, or null.
    static LivingEntity foe(LivingEntity e) {
        Trail t = TRAILS.get(e.getId());
        if (t != null) {
            return entity(t.face);
        }
        Blow b = BLOWS.get(e.getId());
        return b == null ? null : entity(b.target);
    }

    // The body leans up or down at its target (the hook, the hammer and the grab already do in their clips).
    static boolean leaning(LivingEntity e) {
        Blow b = BLOWS.get(e.getId());
        return b == null || !b.path.move.leans();
    }
}
