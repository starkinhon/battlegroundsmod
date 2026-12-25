// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Hurl;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.pain.PnCarve;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// One recorded move happening for real: the clients play the recording, and here whoever is in it walks the same path, the blows
// land when they are seen, the thrown ones fly and the ground opens where it opened in the preview.
final class Cena {
    // horizontal reach of the first blow round the place the recording has them: the main one, the others
    private static final double CATCH = 5.5, CATCH_MORE = 12;
    private static final int BLEND = 6;

    final LivingEntity caster;
    final ServerLevel level;
    final Roteiro r;
    // who does it: "J" walks the caster; a shadow's own name walks that shadow
    LivingEntity body;
    String actor = "J";
    Vec3 origin;
    float yaw;
    double far, rise;
    // seconds of the recording left out at the start, and when his body is his again (0: as recorded)
    double skip, free;
    // one of the base attacks: a guard stops the blows instead of the whole move
    boolean basic;
    int flags = JwNet.BODY;
    float damage;
    // false: its blows land but whoever takes them is not carried along (a shadow's quick ones)
    boolean grip = true;
    double lift = 1;
    // the last blow's share of the damage
    float last = .45f;
    int stun = 40;
    double push = 1.25;
    boolean walk = true, sounds = true;
    // what a blow sounds like, and the last of them
    Supplier<SoundEvent> blow = ModSounds.JINWOO_CORTE, lastBlow = ModSounds.JINWOO_CORTE_FUNDO;
    float loud = 1;
    List<LivingEntity> foes = List.of();
    Runnable end, done;
    // the others' share of the damage, and where the recording is cut short (0: whole)
    float others = 1;
    double until;
    // told of each one it takes, of each blow that lands
    java.util.function.Consumer<LivingEntity> caught, hit;
    private Foe[] cast;
    private double was;
    private boolean over;
    private Runnable release = () -> {
    };

    private static final class Foe {
        LivingEntity e;
        Roteiro.Path path;
        double from = Double.MAX_VALUE;
        int hits, caughtAt = -1, landed;
        boolean missed, thrown, loose;
        Vec3 real, last;
        float[] lifts;
        Runnable release;
    }

    Cena(LivingEntity caster, ServerLevel level, String clip) {
        this.caster = caster;
        this.level = level;
        body = caster;
        r = Roteiro.get(clip);
        origin = caster.position();
        yaw = JwNet.yaw(Combat.flatLook(caster));
    }

    // Stands the scene between him and a target (null: as recorded, where he looks). Up in the air it leaves the ground alone.
    Cena to(LivingEntity target) {
        Vec3 me = body.position();
        double y = me.y;
        if (target != null) {
            Vec3 d = target.position().subtract(me);
            double flat = Math.sqrt(d.x * d.x + d.z * d.z);
            if (flat > .3) {
                yaw = JwNet.yaw(d);
            }
            far = Math.max(1.4, flat);
            y = Math.abs(d.y) > 3 ? target.getY() : me.y;
        }
        double f = Terreno.floor(level, target == null ? me.x : target.getX(), y, target == null ? me.z : target.getZ());
        if (Double.isNaN(f) || Math.abs(f - y) > 2.6) {
            flags |= JwNet.AIR;
        } else if (target == null || Math.abs(target.getY() - me.y) > 3) {
            y = f;
        } else {
            double mine = Terreno.floor(level, me.x, me.y, me.z);
            y = Double.isNaN(mine) || Math.abs(mine - me.y) > 2.6 ? f : mine;
        }
        origin = new Vec3(me.x, y, me.z);
        rise = me.y - y;
        return this;
    }

    // How far from the opponent the recording has the shadow when its first blow lands, and who that opponent is.
    static double reach(Roteiro r, String actor) {
        int k = first(r);
        Roteiro.Path a = r.paths.get(actor), f = r.foe(k);
        return a == null || f == null ? 3 : Math.max(1.5, Math.hypot(f.get(0, 0) - a.get(0, 0), f.get(2, 0) - a.get(2, 0)));
    }

    static int first(Roteiro r) {
        if (r.name.contains("_a") && r.foe(0) != null) {
            return 0;
        }
        for (Roteiro.Event e : r.events) {
            if (e.kind() == Roteiro.HIT) {
                return Math.max(0, e.foe());
            }
        }
        return 0;
    }

    // A shadow's move: the scene is laid so that it starts where the shadow stands, with the opponent where the target is.
    Cena shadow(LivingEntity shadow, String name, LivingEntity target, boolean stretch) {
        body = shadow;
        actor = name;
        flags = JwNet.SHADOW;
        if (r == null) {
            return this;
        }
        to(target);
        far = 0;
        Roteiro.Path a = r.paths.get(actor), f = r.foe(first(r));
        if (a == null || f == null) {
            return this;
        }
        double x = f.get(0, 0) - a.get(0, 0), z = f.get(2, 0) - a.get(2, 0);
        Vec3 d = target.position().subtract(shadow.position());
        yaw = (float) (Math.atan2(d.x, d.z) - Math.atan2(x, z));
        Vec3 s = turn(a.get(0, 0), 0, a.get(2, 0));
        origin = new Vec3(shadow.getX() - s.x, origin.y, shadow.getZ() - s.z);
        if (stretch) {
            far = Math.max(2, r.far() + Math.hypot(d.x, d.z) - Math.hypot(x, z));
        }
        return this;
    }

    // The scene stands on a place instead (its target's, a body's): nothing stretches.
    Cena on(Vec3 at, float yaw) {
        origin = at;
        this.yaw = yaw;
        far = 0;
        return this;
    }

    Vec3 world(double x, double y, double z) {
        double s = Math.sin(yaw), c = Math.cos(yaw);
        z = Terreno.warp(z, was, far);
        return new Vec3(origin.x + c * x + s * z, origin.y + y, origin.z - s * x + c * z);
    }

    Vec3 turn(double x, double y, double z) {
        double s = Math.sin(yaw), c = Math.cos(yaw);
        return new Vec3(c * x + s * z, y, -s * x + c * z);
    }

    private float[] lifts(Roteiro.Path p) {
        int n = (int) (r.seconds * 60);
        return (flags & JwNet.AIR) != 0 ? new float[n / Terreno.STEP + 2]
                : Terreno.lifts(level, origin.y, n, i -> world(p.get(0, i / 60.0), 0, p.get(2, i / 60.0)));
    }

    // The ground of the scene at one of its places.
    Vec3 ground(double x, double z) {
        Vec3 p = world(x, 0, z);
        return (flags & JwNet.AIR) != 0 ? p : p.add(0, Terreno.lift(level, p.x, p.y, p.z), 0);
    }

    Cena start() {
        if (r == null) {
            over = true;
            return this;
        }
        was = far > 0 ? r.far() : 0;
        Roteiro.Path j = r.paths.get(actor);
        cast = new Foe[foes.size()];
        for (int i = 0; i < cast.length; i++) {
            Foe f = cast[i] = new Foe();
            f.e = foes.get(i);
            f.path = r.foe(i);
            if (f.e == null || f.path == null) {
                f.missed = true;
                continue;
            }
            f.lifts = lifts(f.path);
            for (Roteiro.Event e : r.events) {
                if ((e.kind() == Roteiro.HIT || e.kind() == Roteiro.THROW) && e.foe() == i) {
                    f.from = Math.min(f.from, e.t());
                    f.hits += e.kind() == Roteiro.HIT ? 1 : 0;
                }
            }
            for (double t = 0; t < f.from; t += .05) {
                if (Math.hypot(f.path.get(0, t) - f.path.get(0, 0), f.path.get(2, t) - f.path.get(2, 0)) + Math.abs(f.path.get(1, t) - f.path.get(1, 0)) > .3) {
                    f.from = t;
                }
            }
            f.from = Math.max(0, f.from - .05);
        }
        JwNet.play(level, body, r.name, origin, yaw, far, skip, flags, rise, free, foes);
        int ticks = Mth.ceil(((free > 0 ? free : r.body) - skip) * 20);
        if (j != null && walk) {
            float[] up = lifts(j);
            double rise = this.rise;
            Vec3 away = body.position();
            release = Freeze.holdDriven(body, ticks, age -> {
                double t = skip + age / 20.0;
                Vec3 p = world(j.get(0, t), j.get(1, t) + Terreno.at(up, t * 60) + Terreno.rise(rise, t - skip), j.get(2, t));
                float a = (float) Math.toDegrees(-yaw - j.get(3, t));
                if (!(body instanceof net.minecraft.server.level.ServerPlayer)) {
                    body.setYRot(a);
                    body.setYBodyRot(a);
                    body.setYHeadRot(a);
                }
                return p.distanceToSqr(away) > 200 * 200 ? away : p;
            }, 7);
            body.resetFallDistance();
        }
        if (body == caster && walk) {
            SubCommon.busy(caster, ticks);
        }
        SubCommon.Guard guard = SubCommon.guard(body);
        int[] next = {0};
        int total = Mth.ceil(((until > 0 ? until : r.seconds) - skip) * 20);
        while (next[0] < r.events.size() && r.events.get(next[0]).t() < skip - .03) {
            next[0]++;
        }
        Tasks.add(age -> {
            if (over) {
                return true;
            }
            if (guard.broken() && age < ticks || !body.isAlive()) {
                JwNet.stop(level, body, .25, r.name);
                finish();
                return true;
            }
            double t = skip + age / 20.0;
            for (Foe f : cast) {
                if (f.caughtAt >= 0 && !f.thrown && !f.loose && age % 10 == 0 && total - age > 10) {
                    Stun.apply(f.e, 30);
                }
                if (!f.missed && f.caughtAt < 0 && t >= f.from) {
                    grab(f, age, f == cast[0], total);
                }
            }
            while (next[0] < r.events.size() && r.events.get(next[0]).t() <= t + .025) {
                event(r.events.get(next[0]++));
            }
            if (age == ticks) {
                release.run();
                unstick(body);
                if (end != null) {
                    end.run();
                    end = null;
                }
            }
            if (age >= total || age >= ticks && next[0] >= r.events.size() && java.util.Arrays.stream(cast).allMatch(f -> f.missed || f.thrown || f.loose)) {
                if (until > 0) {
                    JwNet.stop(level, body, .2, r.name);
                }
                finish();
                return true;
            }
            return false;
        }, this::finish);
        return this;
    }

    boolean over() {
        return over;
    }

    // Something of the scene is heard at a moment of the recording, if it is still going: where, as it is by then.
    void hear(double t, Supplier<SoundEvent> sound, Supplier<Vec3> at) {
        int wait = (int) Math.round((t - skip) * 20);
        if (wait <= 0) {
            MoveSound.own(level, at.get(), sound);
            return;
        }
        Tasks.later(wait, () -> {
            if (!over) {
                MoveSound.own(level, at.get(), sound);
            }
        });
    }

    void hear(double t, Supplier<SoundEvent> sound) {
        hear(t, sound, body::position);
    }

    // One for each blow between two moments of the recording, whether it meets anyone or not.
    void swings(Supplier<SoundEvent> sound, float volume, double from, double to) {
        for (Roteiro.Event e : r == null ? List.<Roteiro.Event>of() : r.events) {
            if (e.kind() == Roteiro.HIT && e.t() >= from && e.t() < to) {
                Tasks.later(Math.max(0, (int) Math.round((e.t() - skip) * 20) - 1), () -> {
                    if (!over) {
                        SubCommon.sound(level, body.position(), sound.get(), volume, MoveSound.vary());
                    }
                });
            }
        }
    }

    void cut() {
        if (!over) {
            JwNet.stop(level, body, .25, r.name);
            finish();
        }
    }

    // One of those it holds goes free, the recording goes on.
    void let(LivingEntity e) {
        for (Foe f : cast) {
            if (f.e == e && f.release != null) {
                f.thrown = true;
                f.release.run();
            }
        }
    }

    private void finish() {
        if (over) {
            return;
        }
        over = true;
        release.run();
        for (Foe f : cast) {
            if (f.release != null) {
                f.release.run();
            }
        }
        if (end != null) {
            end.run();
            end = null;
        }
        if (done != null) {
            done.run();
        }
    }

    boolean caught(int i) {
        return i < cast.length && cast[i].caughtAt >= 0;
    }

    private void grab(Foe f, int age, boolean main, int total) {
        double t = skip + age / 20.0;
        Vec3 at = place(f, t);
        Vec3 d = f.e.position().subtract(at);
        if (!f.e.isAlive() || f.e.level() != level || Math.hypot(d.x, d.z) > (main ? CATCH : CATCH_MORE) || Math.abs(d.y) > 9 || !Combat.isTarget(f.e, caster)
                || !basic && grip && Defense.blockGrab(f.e, caster)) {
            f.missed = true;
            return;
        }
        f.caughtAt = age;
        f.real = f.last = f.e.position();
        if (basic && body == caster && Defense.check(f.e, caster) != Defense.Result.NONE) {
            f.loose = true;
            f.release = () -> {
            };
            return;
        }
        if (!grip || body != caster && Freeze.isFrozen(f.e)) {
            f.loose = true;
            f.release = () -> {
            };
            return;
        }
        Stun.apply(f.e, 30);
        f.release = Freeze.hold(f.e, total - age + 2, a -> {
            Vec3 p = place(f, t + a / 20.0);
            double k = Math.min(1, a / (double) BLEND);
            if (k < 1) {
                k = k * k * (3 - 2 * k);
                p = f.real.lerp(p, k);
            }
            // through the air, not through walls
            AABB box = f.e.getBoundingBox().move(p.subtract(f.e.position())).deflate(.12);
            box = box.setMinY(Math.min(box.maxY - .2, box.minY + .9));
            if (!level.noCollision(f.e, box)) {
                p = f.last;
            }
            f.last = p;
            return p;
        });
        Maos.let(f.e, this);
        if (caught != null) {
            caught.accept(f.e);
        }
    }

    private Vec3 place(Foe f, double t) {
        return world(f.path.get(0, t), f.path.get(1, t) + Terreno.at(f.lifts, t * 60), f.path.get(2, t));
    }

    private void event(Roteiro.Event e) {
        float[] f = e.f();
        switch (e.kind()) {
            case Roteiro.HIT, Roteiro.THROW -> {
                int i = e.foe();
                if (i < 0 || i >= cast.length || cast[i].missed || cast[i].caughtAt < 0 || !cast[i].e.isAlive()) {
                    return;
                }
                Foe foe = cast[i];
                if (e.kind() == Roteiro.HIT) {
                    hit(foe);
                    return;
                }
                if (foe.hits == 0) {
                    foe.hits = 1;
                    hit(foe);
                }
                foe.thrown = true;
                foe.release.run();
                if (foe.loose) {
                    return;
                }
                Vec3 v = turn(f[2], 0, f[4]).scale(push / 20);
                if (foe.e.isAlive()) {
                    Stun.apply(foe.e, stun);
                    Glide.push(foe.e, new Vec3(v.x, f[3] / 20 * lift + .12, v.z));
                }
            }
            case Roteiro.CRATER -> crater(level, ground(f[1], f[2]), f[3], f[4], 13);
            case Roteiro.CRACK -> crack(level, ground(f[1], f[2]), f[4], f[6]);
            default -> crater(level, ground(f[1], f[2]), f[3], f[4], 9);
        }
    }

    private void hit(Foe f) {
        f.landed++;
        float d = f.hits <= 1 ? damage : f.landed >= f.hits ? damage * last : damage * (1 - last) / (f.hits - 1);
        if (f != cast[0]) {
            d *= others;
        }
        if (hit != null) {
            hit.accept(f.e);
        }
        if (!f.thrown && !f.loose) {
            Stun.apply(f.e, 30);
        }
        if (basic || !grip) {
            Combat.hurtBarrage(caster, f.e, d);
            if (body != caster) {
                Sombras.distract(body, f.e);
            }
        } else {
            Combat.hurt(caster, f.e, d);
        }
        if (sounds && MoveSound.paced(level, body, "jwblow", f.landed >= f.hits ? 1 : 2)) {
            boolean big = f.landed >= f.hits;
            MoveSound.loose(level, Combat.center(f.e), big ? lastBlow : blow, loud * (big ? 1 : .8f), MoveSound.vary());
        }
    }

    // ---------- for every move ----------

    // Out of whatever he ended inside of: straight up, or back where he was.
    static void unstick(LivingEntity e) {
        if (e.level().noCollision(e)) {
            return;
        }
        for (double y = .25; y < 9; y += .25) {
            if (e.level().noCollision(e, e.getBoundingBox().move(0, y, 0))) {
                Vec3 p = e.position().add(0, y + .02, 0);
                e.teleportTo(p.x, p.y, p.z);
                return;
            }
        }
    }

    static void crater(ServerLevel level, Vec3 at, double R, double depth, double pow) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int x = Mth.floor(at.x), z = Mth.floor(at.z);
        int top = Ruin.ground(level, x, z);
        if (Math.abs(top - at.y) > 5 + R * .5) {
            return;
        }
        if (R < 2.2) {
            // a bite: the ground a blade scrapes
            int n = Mth.ceil(R);
            for (int dx = -n; dx <= n; dx++) {
                for (int dz = -n; dz <= n; dz++) {
                    double u = Math.hypot(dx, dz) / Math.max(.8, R);
                    if (u > 1) {
                        continue;
                    }
                    int g = Ruin.ground(level, x + dx, z + dz), floor = Mth.floor(top - Math.max(.6, depth) * (1 - u * u) + .3);
                    if (g <= floor || g > top + 3) {
                        continue;
                    }
                    if (SubCommon.RANDOM.nextFloat() < .3f) {
                        fling(level, x + dx, g, z + dz, at, pow);
                    }
                    Ruin.dig(level, x + dx, z + dz, floor);
                }
            }
            return;
        }
        PnCarve.bowl(level, at.x, at.z, R, depth, Math.max(2, (int) (R * .6)), 0, 0, (pos, s, u) -> {
            if (SubCommon.RANDOM.nextDouble() < Math.min(.5, 14 / (R * R))) {
                double dx = pos.getX() + .5 - at.x, dz = pos.getZ() + .5 - at.z, L = Math.max(.5, Math.hypot(dx, dz)), q = pow * Jinwoo.rr(.6, 1.2) * .05;
                BlocosVoando.launch(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, s, new Vec3(dx / L * q, Jinwoo.rr(pow * .4, pow) * .05, dz / L * q));
            }
        });
    }

    private static void fling(ServerLevel level, int x, int y, int z, Vec3 from, double pow) {
        net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
        double dx = x + .5 - from.x, dz = z + .5 - from.z, L = Math.max(.5, Math.hypot(dx, dz)), q = pow * Jinwoo.rr(.3, .8) * .05;
        BlocosVoando.launch(level, x + .5, y + 1, z + .5, level.getBlockState(p), new Vec3(dx / L * q, Jinwoo.rr(.25, .55), dz / L * q));
    }

    static void crack(ServerLevel level, Vec3 at, double length, double depth) {
        if (BlockRules.canBreak(level) && Math.abs(Ruin.ground(level, Mth.floor(at.x), Mth.floor(at.z)) - at.y) < 6) {
            Ruin.fissures(level, at.x, at.z, 1, length, 1.6, 0, Math.max(1, depth), Ruin.opts().seed(SubCommon.RANDOM.nextInt(1000)));
        }
    }

    // Those near a line from him to the target (or ahead of him), the nearest first; the target itself first of all.
    static List<LivingEntity> along(LivingEntity caster, ServerLevel level, Vec3 a, Vec3 b, double width, int max, LivingEntity first) {
        List<LivingEntity> out = new ArrayList<>();
        if (first != null) {
            out.add(first);
        }
        for (LivingEntity e : Combat.alongLine(level, a, b, width, caster)) {
            if (out.size() < max && e != caster && !out.contains(e) && ok(caster).test(e)) {
                out.add(e);
            }
        }
        return out;
    }

    static Predicate<LivingEntity> ok(LivingEntity caster) {
        return e -> e.isAlive() && Combat.isTarget(e, caster) && Combat.lockable(e);
    }

    // Who the recording's other parts go to: each to whoever stands closest to where it has them.
    List<LivingEntity> cast(List<LivingEntity> who, int parts) {
        List<LivingEntity> left = new ArrayList<>(who), out = new ArrayList<>();
        was = far > 0 ? r.far() : 0;
        for (int i = 0; i < parts; i++) {
            if (i == 0 && !left.isEmpty()) {
                out.add(left.remove(0));
                continue;
            }
            Roteiro.Path p = r.foe(i);
            LivingEntity best = null;
            double d = Double.MAX_VALUE;
            for (LivingEntity e : left) {
                double q = p == null ? 0 : e.position().distanceToSqr(world(p.get(0, 0), 0, p.get(2, 0)));
                if (q < d) {
                    d = q;
                    best = e;
                }
            }
            left.remove(best);
            out.add(best);
        }
        return out;
    }

    static void own(LivingEntity e) {
        if (e instanceof net.minecraft.server.level.ServerPlayer) {
            Hurl.own(e);
        }
    }
}
