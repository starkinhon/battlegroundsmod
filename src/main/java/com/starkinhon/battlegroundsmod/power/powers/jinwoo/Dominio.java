// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// V, the Monarch's Domain, and Shift+V, his Decree: not attacks, a call (Stark 2026-12-25). His shadow opens into a circle 80 blocks
// wide and the army comes out of it: with the V everyone he has and a legion of real soldiers that fills the rest (Sombras.legion);
// with the Shift+V everyone he has, in violet. The circle stays for as long as he is in it and doesn't fight; when he leaves or
// fights it runs back into the ground, and what it did goes on: the army stays STAYS more, and every shadow of his, wherever
// it is, is violet and half stronger for DECREE, as long as the V takes to come back. He only stands there.
final class Dominio {
    static final double R = 40;
    static final int DECREE = 4000;
    private static final int STAYS = 1100, CLOSING = 60, OPENING = 160;
    // seconds of the preview: the shadow starts to spread, how long it takes, the eyes light up, they stand
    static final double SPREAD = 1.35, TAKES = 2.7, EYES = 5, STAND = 5.75;

    private static final class Area {
        LivingEntity lord;
        ServerLevel level;
        Vec3 at;
        // the Decree's: when it came
        int age, purple = -1;
        boolean army, over, fought;
    }

    // What was called: free for him until it goes. left: ticks, counted once the circle is gone (-1: it is there).
    private static final class Army {
        Vec3 at;
        int left = -1;
    }

    private static final class Decree {
        ServerLevel level;
        Vec3 at;
        int age;
    }

    private static final Map<LivingEntity, Area> AREAS = new HashMap<>();
    private static final Map<LivingEntity, Army> ARMIES = new HashMap<>();
    private static final Map<LivingEntity, Decree> DECREES = new HashMap<>();

    private Dominio() {
    }

    static void register(IEventBus bus) {
        bus.addListener((ServerTickEvent.Post e) -> tick());
    }

    static void resetStatics() {
        AREAS.clear();
        ARMIES.clear();
        DECREES.clear();
    }

    // What the shadows of this caster are worth now: half more under the Decree.
    static float might(LivingEntity lord) {
        Decree d = DECREES.isEmpty() ? null : DECREES.get(lord);
        return d != null && d.age >= 27 ? 1.5f : 1;
    }

    // He fights: the circle begins to go.
    static void fought(LivingEntity lord) {
        Area a = AREAS.isEmpty() ? null : AREAS.get(lord);
        if (a != null && a.age > (a.army || a.purple < 0 ? OPENING : 60)) {
            a.fought = true;
        }
    }

    // When the edge of the shadow gets this far, in seconds.
    static double reaches(double r) {
        for (double t = 0; t < TAKES; t += .05) {
            if (2.1 + (R - 2.1) * (1 - Math.pow(1 - t / TAKES, 1.75)) >= r) {
                return SPREAD + t;
            }
        }
        return SPREAD + TAKES;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        Area old = AREAS.get(caster);
        if (old != null && !old.over && old.army) {
            return false;
        }
        Vec3 at = floor(caster, level);
        if (at == null) {
            return Jinwoo.no(caster, "no_chao");
        }
        if (old != null) {
            end(old);
        }
        Sombras.legionBack(caster, at);
        Area a = open(caster, level, at);
        a.army = true;
        send(a);
        hold(caster, 114);
        MoveSound.own(level, at, ModSounds.JINWOO_DOMINIO_ACORDA);
        Tasks.later(27, () -> MoveSound.loose(level, at, ModSounds.JINWOO_DOMINIO_ABRE));
        Tasks.later((int) (EYES * 20), () -> MoveSound.loose(level, at, ModSounds.JINWOO_DOMINIO_OLHOS));
        Tasks.later((int) (STAND * 20), () -> MoveSound.loose(level, at, ModSounds.JINWOO_DOMINIO_LEVANTA));
        call(caster, at);
        Sombras.army(caster, level, at, true);
        missing(caster);
        return true;
    }

    // Who was beaten does not answer the call until it has rested.
    private static void missing(LivingEntity caster) {
        int n = Sombras.tired(caster);
        if (n > 0) {
            Jinwoo.no(caster, n == 1 ? "falta_uma" : "faltam", n);
        }
    }

    static boolean purple(LivingEntity caster, ServerLevel level) {
        Area a = AREAS.get(caster);
        if (a == null || a.over || a.at.distanceTo(caster.position()) > R || a.purple >= 0) {
            Vec3 at = floor(caster, level);
            if (at == null) {
                return Jinwoo.no(caster, "no_chao");
            }
            if (a != null) {
                end(a);
            }
            a = open(caster, level, at);
            call(caster, at);
            Sombras.army(caster, level, at, false);
            missing(caster);
        }
        a.purple = a.age;
        hold(caster, 42);
        send(a);
        Decree d = new Decree();
        d.level = level;
        d.at = a.at;
        DECREES.put(caster, d);
        send(caster, d);
        Vec3 at = a.at;
        MoveSound.own(level, at, ModSounds.JINWOO_ROXO_ORDEM);
        Tasks.later(27, () -> MoveSound.loose(level, at, ModSounds.JINWOO_ROXO_ONDA));
        return true;
    }

    private static void call(LivingEntity lord, Vec3 at) {
        Army m = new Army();
        m.at = at;
        ARMIES.put(lord, m);
    }

    // Held up in the air by somebody, or thrown: it opens on the ground under him.
    private static Vec3 floor(LivingEntity caster, ServerLevel level) {
        double y = Terreno.floor(level, caster.getX(), caster.getY(), caster.getZ());
        return Double.isNaN(y) || Math.abs(y - caster.getY()) > (Jinwoo.caught(caster) ? 24 : 3) ? null : new Vec3(caster.getX(), y, caster.getZ());
    }

    private static void hold(LivingEntity caster, int ticks) {
        if (Jinwoo.caught(caster)) {
            // somebody has him: the call goes out anyway, and he is free when they let go
            return;
        }
        Freeze.holdLookFree(caster, ticks);
        SubCommon.busy(caster, ticks);
    }

    private static Area open(LivingEntity lord, ServerLevel level, Vec3 at) {
        Area a = new Area();
        a.lord = lord;
        a.level = level;
        a.at = at;
        AREAS.put(lord, a);
        return a;
    }

    // Everything about it, so that whoever arrives in the middle sees it as it is. Nobody knows when it ends until it does.
    private static void send(Area a) {
        JwNet.send(a.level, JwNet.DOMAIN, a.lord.getId(), a.at, a.army ? 1 : 0, a.age / 20.0, a.over ? (a.age + CLOSING) / 20.0 : 1e6, a.purple < 0 ? -1 : (a.age - a.purple) / 20.0,
                DECREE / 20.0);
    }

    // Seen by whoever is near him, not near where he said it.
    private static void send(LivingEntity lord, Decree d) {
        Vec3 p = lord.position();
        JwNet.send(d.level, JwNet.DECREE, lord.getId(), p, d.at.x - p.x, d.at.z - p.z, d.age / 20.0, DECREE / 20.0);
    }

    private static void end(Area a) {
        if (a.over) {
            return;
        }
        a.over = true;
        send(a);
        AREAS.remove(a.lord, a);
        Army m = ARMIES.get(a.lord);
        if (m != null) {
            m.left = STAYS;
        }
        MoveSound.loose(a.level, a.at, ModSounds.JINWOO_DOMINIO_FIM);
    }

    private static boolean gone(LivingEntity lord, ServerLevel level) {
        return !lord.isAlive() || lord.isRemoved() || !Jinwoo.is(lord) || lord.level() != level;
    }

    private static void tick() {
        for (Area a : List.copyOf(AREAS.values())) {
            a.age++;
            Vec3 p = a.lord.position();
            boolean out = a.age > OPENING && (Math.hypot(p.x - a.at.x, p.z - a.at.z) > R || Math.abs(p.y - a.at.y) > R);
            // nothing left of the Decree, and it never was more than that
            boolean spent = a.purple >= 0 && !a.army && a.age - a.purple >= DECREE - CLOSING;
            if (a.fought || out || spent || gone(a.lord, a.level)) {
                end(a);
            } else if (a.age % 40 == 0) {
                send(a);
            }
        }
        for (Map.Entry<LivingEntity, Decree> q : List.copyOf(DECREES.entrySet())) {
            Decree d = q.getValue();
            if (++d.age >= DECREE || gone(q.getKey(), d.level)) {
                DECREES.remove(q.getKey());
                d.age = DECREE;
                send(q.getKey(), d);
            } else if (d.age % 40 == 0) {
                send(q.getKey(), d);
            }
        }
        for (Map.Entry<LivingEntity, Army> q : List.copyOf(ARMIES.entrySet())) {
            LivingEntity lord = q.getKey();
            Army m = q.getValue();
            if (!lord.isAlive() || lord.isRemoved() || !Jinwoo.is(lord)) {
                ARMIES.remove(lord);
            } else if (m.left >= 0 && --m.left < 0) {
                ARMIES.remove(lord);
                Sombras.dismissed(lord);
            } else if (lord.tickCount % 10 == 0) {
                legion(lord, (ServerLevel) lord.level());
            }
        }
    }

    // Whoever is among them has the nearest of the legion on him, so many at a time: one falls, the next one steps up. The rest
    // keep their places. With the circle gone they go for whoever he fights, and for the monsters round him.
    private static void legion(LivingEntity lord, ServerLevel level) {
        List<SombraEntity> men = Sombras.legion(lord);
        if (men.isEmpty()) {
            return;
        }
        Area a = stands(lord) ? AREAS.get(lord) : null;
        Vec3 at = a != null ? a.at : lord.position();
        double reach = a != null ? 30 : 70;
        List<LivingEntity> in = new ArrayList<>();
        for (LivingEntity e : Combat.inRadius(level, at, R + 1, lord)) {
            if (in.size() < 10 && !(e instanceof SombraEntity) && Sombras.foe(lord, e, 200) && (a != null ? Sombras.enemy(lord, e) : Sombras.worth(lord, e)) && !SubCommon.hasState(e, "agarrado")) {
                in.add(e);
            }
        }
        List<SombraEntity> free = new ArrayList<>();
        Map<LivingEntity, Integer> on = new HashMap<>();
        for (SombraEntity s : men) {
            if (s.getTarget() != null && (!in.contains(s.getTarget()) || s.distanceTo(s.getTarget()) > reach)) {
                s.after(null);
            }
            if (s.getTarget() == null) {
                free.add(s);
            } else {
                on.merge(s.getTarget(), 1, Integer::sum);
            }
        }
        for (LivingEntity e : in) {
            int want = EACH - on.getOrDefault(e, 0);
            if (want > 0) {
                free.sort(java.util.Comparator.comparingDouble(s -> s.distanceToSqr(e)));
                for (int i = 0; i < want && !free.isEmpty() && free.getFirst().distanceTo(e) < reach - 6; i++) {
                    free.removeFirst().after(e);
                }
            }
        }
    }

    private static final int EACH = 12;

    // The army he called there is still his.
    static boolean calls(LivingEntity lord, Vec3 at) {
        Army m = ARMIES.get(lord);
        return m != null && m.at == at;
    }

    // The circle of his V is open.
    static boolean stands(LivingEntity lord) {
        Area a = AREAS.get(lord);
        return a != null && a.army;
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        Area a = AREAS.get(caster);
        if (a != null) {
            end(a);
        }
        DECREES.remove(caster);
        ARMIES.remove(caster);
    }
}
