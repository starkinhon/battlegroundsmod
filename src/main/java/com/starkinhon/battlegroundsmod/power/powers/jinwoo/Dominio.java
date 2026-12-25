// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// V, the Monarch's Domain: his shadow opens into a circle 80 blocks wide and the whole army comes out of it, for free while it
// lasts; the rest of the circle fills with a legion that cuts whoever steps among it. Shift+V, his Decree: the same ground lit
// in violet, every shadow of his half stronger. He only stands there (Stark 2026-12-25).
final class Dominio {
    static final double R = 40;
    private static final int LASTS = 1100, DECREE = 700, CLOSING = 44;
    // seconds of the preview: the shadow starts to spread, how long it takes, the eyes light up, they stand
    static final double SPREAD = 1.35, TAKES = 2.7, EYES = 5, STAND = 5.75;

    private static final class Area {
        LivingEntity lord;
        ServerLevel level;
        Vec3 at;
        int age, until, purple = -1, purpleUntil;
        boolean army, over;
    }

    private static final Map<LivingEntity, Area> AREAS = new HashMap<>();

    private Dominio() {
    }

    static void register(IEventBus bus) {
        bus.addListener((ServerTickEvent.Post e) -> tick());
    }

    static void resetStatics() {
        AREAS.clear();
    }

    // What the shadows of this caster are worth now: half more inside the purple domain.
    static float might(LivingEntity lord) {
        Area a = AREAS.isEmpty() ? null : AREAS.get(lord);
        return a != null && !a.over && a.purple >= 27 && a.age < a.purpleUntil ? 1.5f : 1;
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
        Area a = open(caster, level, at, LASTS);
        a.army = true;
        hold(caster, 114);
        SubCommon.sound(level, at, SoundEvents.WARDEN_HEARTBEAT, 4, .5f);
        Tasks.later(27, () -> {
            SubCommon.sound(level, at, SoundEvents.WARDEN_EMERGE, 6, .5f);
            SubCommon.sound(level, at, SoundEvents.WITHER_SPAWN, 2.4f, .5f);
        });
        Tasks.later((int) (EYES * 20), () -> SubCommon.sound(level, at, SoundEvents.WARDEN_SONIC_CHARGE, 5, .6f));
        Tasks.later((int) (STAND * 20), () -> SubCommon.sound(level, at, SoundEvents.WARDEN_ROAR, 5, .6f));
        Sombras.army(caster, level, at);
        return true;
    }

    static boolean purple(LivingEntity caster, ServerLevel level) {
        Area a = AREAS.get(caster);
        if (Sombras.of(caster).isEmpty()) {
            return Jinwoo.no(caster, "sem_nada");
        }
        if (a == null || a.over || a.at.distanceTo(caster.position()) > R || a.purple >= 0 && a.age < a.purpleUntil) {
            if (a != null && !a.over && a.purple >= 0) {
                return false;
            }
            Vec3 at = floor(caster, level);
            if (at == null) {
                return Jinwoo.no(caster, "no_chao");
            }
            if (a != null) {
                end(a);
            }
            a = open(caster, level, at, DECREE);
        }
        a.purple = a.age;
        a.purpleUntil = a.age + DECREE;
        a.until = Math.max(a.until, a.purpleUntil);
        hold(caster, 42);
        send(a);
        Vec3 at = a.at;
        SubCommon.sound(level, at, SoundEvents.WARDEN_HEARTBEAT, 4, .6f);
        Tasks.later(27, () -> {
            SubCommon.sound(level, at, SoundEvents.WARDEN_SONIC_BOOM, 6, .5f);
            SubCommon.sound(level, at, SoundEvents.BEACON_ACTIVATE, 5, .5f);
        });
        return true;
    }

    private static Vec3 floor(LivingEntity caster, ServerLevel level) {
        double y = Terreno.floor(level, caster.getX(), caster.getY(), caster.getZ());
        return Double.isNaN(y) || Math.abs(y - caster.getY()) > 3 ? null : new Vec3(caster.getX(), y, caster.getZ());
    }

    private static void hold(LivingEntity caster, int ticks) {
        Freeze.holdLookFree(caster, ticks);
        SubCommon.busy(caster, ticks);
    }

    private static Area open(LivingEntity lord, ServerLevel level, Vec3 at, int lasts) {
        Area a = new Area();
        a.lord = lord;
        a.level = level;
        a.at = at;
        a.until = lasts;
        AREAS.put(lord, a);
        send(a);
        return a;
    }

    // Everything about it, so that whoever arrives in the middle sees it as it is.
    private static void send(Area a) {
        JwNet.send(a.level, JwNet.DOMAIN, a.lord.getId(), a.at, a.army ? 1 : 0, a.age / 20.0, a.until / 20.0, a.purple < 0 ? -1 : (a.age - a.purple) / 20.0,
                a.purple < 0 ? 0 : (a.purpleUntil - a.purple) / 20.0);
    }

    private static void end(Area a) {
        if (a.over) {
            return;
        }
        a.over = true;
        a.until = a.age + CLOSING;
        send(a);
        if (a.army) {
            Sombras.dismissed(a.lord);
        }
        SubCommon.sound(a.level, a.at, SoundEvents.SOUL_ESCAPE.value(), 5, .5f);
    }

    private static void tick() {
        if (AREAS.isEmpty()) {
            return;
        }
        for (Area a : List.copyOf(AREAS.values())) {
            a.age++;
            if (a.over || !a.lord.isAlive() || a.lord.isRemoved() || !Jinwoo.is(a.lord) || a.lord.level() != a.level || a.age >= a.until - CLOSING) {
                end(a);
                AREAS.remove(a.lord, a);
                continue;
            }
            if (a.age % 40 == 0) {
                send(a);
            }
            if (a.army && a.age > 170 && a.age % 20 == 0) {
                legion(a);
            }
        }
    }

    // Who walks among the legion takes its swords.
    private static void legion(Area a) {
        List<LivingEntity> in = new ArrayList<>();
        for (LivingEntity e : Combat.inRadius(a.level, a.at, R - 2, a.lord)) {
            double r = e.position().subtract(a.at).horizontalDistance();
            if (r > 9 && e.onGround() && Cena.ok(a.lord).test(e) && Sombras.ownerOf(e) != a.lord && !SubCommon.hasState(e, "agarrado")
                    && !com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(a.lord, e)) {
                in.add(e);
            }
        }
        for (LivingEntity e : in) {
            Combat.hurtBarrage(a.lord, e, Jinwoo.frac(.006 * might(a.lord)));
            Vec3 d = new Vec3(Jinwoo.rr(-1, 1), 0, Jinwoo.rr(-1, 1));
            Adagas.neon(a.level, e, d.lengthSqr() < .01 ? new Vec3(1, 0, 0) : d.normalize(), Jinwoo.rr(-.8, .8), 1, 3, .8, false, 0);
            SubCommon.sound(a.level, e.position(), SoundEvents.PLAYER_ATTACK_SWEEP, .8f, .7f);
        }
    }
}
