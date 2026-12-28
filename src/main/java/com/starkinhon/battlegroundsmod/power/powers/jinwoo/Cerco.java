// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// How the eight with a name fight beside their lord (Stark 2026-12-25). Whoever he is fighting is his: they walk round the two of
// them, and one at a time goes in, strikes once or twice and walks back out. Anyone else who comes into the fight is theirs. And Tank
// or Iron steps in front of a blow meant for him now and then. Soldiers and mages know nothing of this, they just go.
final class Cerco {
    // between one's turn and the next: he is on top of the foe, or away from it
    private static final int PAUSE = 60, APART = 34;
    // how long one has to get there and strike
    private static final int TURN = 80;
    private static final int GUARD = 200, GUARDED = 10;
    private static final double RING = 10.5;

    private static final class Fight {
        LivingEntity main;
        SombraEntity turn;
        int left;
        long until, next, hurt = -999, struck = -999, guarded = -999;
        // who it was last, so that all of them get theirs
        final Deque<SombraEntity> last = new ArrayDeque<>();
        final Map<SombraEntity, LivingEntity> others = new LinkedHashMap<>();
        // who raised a hand against him or his, and when
        final Map<LivingEntity, Long> meddlers = new HashMap<>();
        List<SombraEntity> all = List.of();
        SombraEntity guard;
        LivingEntity against;
    }

    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();

    private Cerco() {
    }

    static void clear() {
        FIGHTS.clear();
    }

    private static Fight of(LivingEntity lord) {
        return FIGHTS.computeIfAbsent(lord.getUUID(), k -> new Fight());
    }

    // ---------- what happened ----------

    static void hit(LivingEntity lord, LivingEntity by, boolean him) {
        Fight f = of(lord);
        long now = lord.level().getGameTime();
        f.meddlers.put(by, now);
        if (him && by == f.main) {
            f.hurt = now;
        }
    }

    static void landed(LivingEntity lord) {
        of(lord).struck = lord.level().getGameTime();
    }

    // One of them began an attack that lasts so many ticks.
    static void struck(LivingEntity lord, SombraEntity s, boolean big, int ticks) {
        Fight f = of(lord);
        if (f.turn == s && (f.left -= big ? 2 : 1) <= 0) {
            end(f, lord, ticks);
        }
    }

    private static void end(Fight f, LivingEntity lord, int ticks) {
        long now = lord.level().getGameTime();
        boolean near = f.main != null && lord.distanceTo(f.main) < 7 && now - f.struck < 60;
        f.last.remove(f.turn);
        f.last.addLast(f.turn);
        f.turn = null;
        f.next = now + ticks + (near ? PAUSE : APART) + SubCommon.RANDOM.nextInt(24);
    }

    // ---------- each tick ----------

    static void tick(LivingEntity lord) {
        long now = lord.level().getGameTime();
        if (now % 5 != 0) {
            return;
        }
        Fight f = of(lord);
        List<SombraEntity> all = new ArrayList<>();
        for (LivingEntity e : Sombras.of(lord)) {
            if (e instanceof SombraEntity s && s.kind().named()) {
                all.add(s);
            }
        }
        all.sort(Comparator.comparingInt(s -> s.kind().ordinal()));
        f.all = all;
        f.main = Sombras.main(lord);
        f.meddlers.entrySet().removeIf(m -> now - m.getValue() > 200 || !m.getKey().isAlive() || m.getKey().isRemoved());
        f.last.retainAll(all);
        List<SombraEntity> free = new ArrayList<>(all);
        free.removeIf(s -> s.rising() || s.isVehicle() || s.isNoAi());
        // the ones who came into it, nearest first
        List<LivingEntity> foes = new ArrayList<>();
        for (LivingEntity e : f.meddlers.keySet()) {
            if (e != f.main && Sombras.foe(lord, e, 40)) {
                foes.add(e);
            }
        }
        for (LivingEntity e : Sombras.threats(lord)) {
            if (e != f.main && e.isAlive() && !foes.contains(e)) {
                foes.add(e);
            }
        }
        foes.sort(Comparator.comparingDouble(lord::distanceToSqr));
        if (f.turn != null && (f.main == null || !free.contains(f.turn))) {
            f.last.remove(f.turn);
            f.last.addLast(f.turn);
            f.turn = null;
        } else if (f.turn != null && now > f.until) {
            end(f, lord, 0);
        }
        Map<LivingEntity, Integer> taken = new HashMap<>();
        for (Iterator<Map.Entry<SombraEntity, LivingEntity>> it = f.others.entrySet().iterator(); it.hasNext();) {
            var e = it.next();
            if (!free.contains(e.getKey()) || e.getKey() == f.turn || !foes.contains(e.getValue())) {
                it.remove();
            } else {
                taken.merge(e.getValue(), 1, Integer::sum);
            }
        }
        // a player or a soul is fought one against one, a common mob by two at most; somebody always stays for his own fight
        int keep = f.main != null && free.size() > 1 ? 1 : 0;
        for (LivingEntity e : foes) {
            int most = e instanceof Player || e instanceof SoulBoss ? 1 : 2;
            while (taken.getOrDefault(e, 0) < most) {
                SombraEntity s = free.stream().filter(q -> q != f.turn && !f.others.containsKey(q)).min(Comparator.comparingDouble(q -> q.distanceToSqr(e))).orElse(null);
                if (s == null || free.size() - f.others.size() <= keep) {
                    break;
                }
                f.others.put(s, e);
                taken.merge(e, 1, Integer::sum);
            }
        }
        if (f.main == null) {
            f.next = now + 20;
            return;
        }
        // he was just hit: whoever is next comes at once
        boolean help = now - f.hurt < 12 && now > f.next - PAUSE + 24;
        if (f.turn == null && (now >= f.next || help)) {
            List<SombraEntity> can = new ArrayList<>(free);
            can.removeIf(s -> f.others.containsKey(s) || s.busy() || Stun.real(s) || Freeze.isFrozen(s));
            // after a blow taken for him somebody else answers, Beru if he is there
            boolean answer = now - f.guarded < 60;
            if (answer && can.size() > 1) {
                can.remove(f.guard);
            }
            int skip = Math.min(can.size() - 1, 3), n = 0;
            for (Iterator<SombraEntity> it = f.last.descendingIterator(); it.hasNext() && n < skip;) {
                n += can.remove(it.next()) ? 1 : 0;
            }
            if (!can.isEmpty()) {
                boolean up = f.main.getY() - lord.getY() > 4 && !f.main.onGround();
                can.sort(Comparator.comparingDouble(s -> s.distanceTo(f.main) + SubCommon.RANDOM.nextInt(14) - (up && s.kind().flies() ? 40 : 0)
                        - (answer && s.kind() == SombraEntity.Kind.BERU ? 20 : 0)));
                f.turn = can.get(0);
                f.left = 2;
                f.until = now + TURN;
            }
        }
    }

    // ---------- what each one does ----------

    // Whom it looks at now (null: nobody, there is no fight).
    static LivingEntity pick(LivingEntity lord, SombraEntity s) {
        Fight f = of(lord);
        LivingEntity o = f.others.get(s);
        return o != null && o.isAlive() ? o : f.main != null && f.main.isAlive() ? f.main : f.others.isEmpty() ? null : f.others.values().iterator().next();
    }

    // Not its turn: it walks round them.
    static boolean waits(LivingEntity lord, SombraEntity s) {
        Fight f = of(lord);
        return f.turn != s && !f.others.containsKey(s);
    }

    // Its place on the way round. Both fighters are inside; one that runs off is not chased by the whole ring.
    static Vec3 round(LivingEntity lord, SombraEntity s, LivingEntity t) {
        Fight f = of(lord);
        int n = Math.max(1, f.all.size()), i = Math.max(0, f.all.indexOf(s));
        Vec3 a = lord.position(), d = t.position().subtract(a).multiply(1, 0, 1);
        double far = Math.min(d.length(), 24), r = Math.max(RING, far / 2 + 5) + (i % 2) * 2 + s.getBbWidth();
        Vec3 c = d.length() < .01 ? a : a.add(d.normalize().scale(far / 2));
        double an = i * Math.PI * 2 / n + lord.level().getGameTime() * .006;
        Vec3 p = c.add(Math.cos(an) * r, 0, Math.sin(an) * r);
        double g = Terreno.floor(lord.level(), p.x, a.y, p.z);
        return Double.isNaN(g) || Math.abs(g - a.y) > 7 ? null : new Vec3(p.x, g, p.z);
    }

    // ---------- in front of him ----------

    // Tank or Iron takes this blow for him: out of the shadow, between the two. True: it is not his any more.
    static boolean guard(LivingEntity lord, DamageSource source, float amount) {
        if (!(source.getEntity() instanceof LivingEntity by) || by == lord || !(lord.level() instanceof ServerLevel level) || amount < 1 || Sombras.ours(by, lord)) {
            return false;
        }
        Fight f = FIGHTS.get(lord.getUUID());
        if (f == null) {
            return false;
        }
        long now = level.getGameTime();
        if (now - f.guarded < GUARDED && f.guard != null && f.guard.isAlive() && by == f.against) {
            // the rest of the same blow
            f.guard.hurt(source, amount);
            return true;
        }
        if (now - f.guarded < GUARD) {
            return false;
        }
        List<SombraEntity> can = new ArrayList<>(f.all);
        can.removeIf(q -> q.kind() != SombraEntity.Kind.TANK && q.kind() != SombraEntity.Kind.IRON || !q.isAlive() || q.rising() || q.isVehicle() || q.busy() || q.isNoAi()
                || Stun.real(q) || Freeze.isFrozen(q) || q.distanceTo(lord) > 30);
        can.sort(Comparator.comparingDouble(lord::distanceToSqr));
        Vec3 d = by.position().subtract(lord.position()).multiply(1, 0, 1);
        d = (d.lengthSqr() < .01 ? Vec3.directionFromRotation(0, lord.getYRot()) : d).normalize();
        SombraEntity s = null;
        Vec3 p = null;
        for (SombraEntity q : can) {
            p = before(level, lord, q, d);
            if (p != null) {
                s = q;
                break;
            }
        }
        if (s == null) {
            return false;
        }
        f.guard = s;
        f.against = by;
        f.guarded = now;
        // and right after it another one goes for whoever it was
        f.next = Math.min(f.next, now + 16);
        s.shield(by, p);
        MoveSound.loose(level, p, SombraEntity.voice(s.kind(), "bate"), 1, .8f);
        MoveSound.loose(level, p, ModSounds.JINWOO_GUARDA, .7f, 1);
        s.hurt(source, amount);
        return true;
    }

    // Room for it between the two: on the ground there, or on the edge of the hole he is in. Null: none.
    private static Vec3 before(ServerLevel level, LivingEntity lord, SombraEntity s, Vec3 d) {
        Vec3 p = lord.position().add(d.scale(1.1 + s.getBbWidth() / 2));
        double g = Terreno.floor(level, p.x, p.y, p.z), y = Double.isNaN(g) || Math.abs(g - lord.getY()) > 3 ? lord.getY() : g;
        for (int up = 0; up < 4; up++) {
            Vec3 at = new Vec3(p.x, y + up, p.z);
            if (level.noCollision(s, s.getBoundingBox().move(at.subtract(s.position())))) {
                return at;
            }
        }
        return null;
    }

    // For the logs of the tests.
    static String report(LivingEntity lord) {
        Fight f = of(lord);
        StringBuilder b = new StringBuilder("alvo " + (f.main == null ? "-" : f.main.getType().toShortString()) + " vez " + (f.turn == null ? "-" : f.turn.kind()) + " |");
        for (SombraEntity s : f.all) {
            LivingEntity o = f.others.get(s);
            b.append(' ').append(s.kind()).append(f.main == null ? "" : String.format(java.util.Locale.ROOT, " %.0f", s.distanceTo(f.main))).append(o == null ? "" : ">" + o.getType().toShortString());
        }
        return b + " | ultimas " + f.last.stream().map(s -> s.kind().name()).toList() + " guarda " + (f.guarded < 0 ? "-" : f.guard == null ? "foi" : f.guard.kind()) + " ha " + (lord.level().getGameTime() - f.guarded);
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        FIGHTS.remove(caster.getUUID());
    }
}
