// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// Z, Portao da Babilonia (preview SCENES.gate). Let go before HOLD ticks: three portals, three weapons, 4.5% of a life each.
// Still held: 38 portals grow from the middle out behind him, and from 2.9 s every one of them fires at the aim, then 2 s of
// a second and a third weapon out of the same portals. A body takes at most 30% of a life from the whole wall.
public final class Portao {
    static final int HOLD = 5;
    static final int TAP_COOLDOWN = 130, WALL_COOLDOWN = 380;
    private static final int PORTALS = 38, FIRE = 58, SECOND = 88, SECOND_END = 130, CLOSE = 138;
    // what a mob chose to do (a player holds the key)
    private static final Map<Integer, Boolean> PLAN = new HashMap<>();

    // The boss's three weapons that pin: the second one to hit the same body leaves it stunned long enough for Enkidu to get
    // there (4 ticks of warning and 20 of chains). Who asked for it, and who it caught.
    private static final int PIN_STUN = 38;
    private static final Set<Integer> PINS = new HashSet<>();
    private static final Map<Integer, Integer> PINNED = new HashMap<>();

    private Portao() {
    }

    static void resetStatics() {
        PLAN.clear();
        PINS.clear();
        PINNED.clear();
    }

    public static void plan(LivingEntity caster, boolean wall) {
        PLAN.put(caster.getId(), wall);
        PINS.remove(caster.getId());
    }

    public static void planPin(LivingEntity caster) {
        plan(caster, false);
        PINS.add(caster.getId());
    }

    // Whether the last pinning weapons caught this one. Asked once.
    public static boolean pinned(LivingEntity caster, LivingEntity target) {
        Integer id = PINNED.remove(caster.getId());
        return id != null && id == target.getId();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (caster instanceof Mob) {
            Boolean wall = PLAN.remove(caster.getId());
            return wall != null ? wall ? wall(caster, level) : tap(caster, level) : SubCommon.RANDOM.nextBoolean() ? wall(caster, level) : tap(caster, level);
        }
        if (SubCommon.hasState(caster, "gg_portao")) {
            return false;
        }
        SubCommon.setState(caster, "gg_portao", HOLD + 2);
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                return true;
            }
            if (data.abilityHeld && age < HOLD) {
                return false;
            }
            if (age < HOLD) {
                tap(caster, level);
            } else {
                wall(caster, level);
            }
            return true;
        });
        return true;
    }

    private static boolean tap(LivingEntity caster, ServerLevel level) {
        Gilgamesh.cooldown(caster, 0, TAP_COOLDOWN);
        SubCommon.busy(caster, 18);
        SubCommon.pose(caster, "gilgamesh.portao_toque");
        Vec3 o = caster.position(), fw = Combat.flatLook(caster);
        double[][] at = {{-2.1, 3.3, 0}, {.3, 4.3, 6}, {2.3, 2.9, 2}};
        Vec3 aim = SubCommon.aimPoint(caster, 70).add(0, .9, 0);
        List<double[]> gates = new ArrayList<>();
        List<Arsenal.Arm> arms = new ArrayList<>();
        int start = SubCommon.RANDOM.nextInt(20);
        boolean pins = PINS.remove(caster.getId());
        Set<Integer> once = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            Vec3 p = Gilgamesh.w(o, fw, -1.2, at[i][0], at[i][1]), d = aim.subtract(p).normalize();
            int g = Arsenal.gateId();
            gates.add(Arsenal.gate(g, o, p, d, 1.15, .05 + i * .07, .38));
            Arsenal.Arm a = new Arsenal.Arm(g, start + i * 7, p, d);
            a.delay = .05 + i * .07;
            a.emerge = .28;
            a.damage = Gilgamesh.frac(.045);
            if (pins) {
                a.hurt = t -> {
                    if (!once.add(t.getId()) && !Stun.real(t)) {
                        Stun.apply(t, PIN_STUN);
                        PINNED.put(caster.getId(), t.getId());
                    }
                };
            }
            arms.add(a);
        }
        GgNet.send(level, GgNet.GATES, caster.getId(), o, gates);
        Arsenal.show(level, caster.getId(), o, arms);
        Gilgamesh.sound(level, o.add(0, 3, 0), ModSounds.GILGAMESH_Z_TOQUE, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Tasks.add(age -> {
            if (guard.broken()) {
                GgNet.send(level, GgNet.CANCEL, caster.getId(), caster.position());
                return true;
            }
            for (int i = 0; i < 3; i++) {
                if (age == Math.round((.55 + i * .13) * 20)) {
                    LivingEntity t = SubCommon.aimed(caster, 70);
                    Arsenal.fire(level, caster, arms.get(i), t != null ? lead(arms.get(i), t) : Combat.raycastPoint(caster, 70));
                    GgNet.send(level, GgNet.CLOSE, caster.getId(), o, arms.get(i).gate, .3 + i * .1, .7);
                    Gilgamesh.shotSound(level, arms.get(i).p, 1);
                }
            }
            return age > 20;
        });
        return true;
    }

    // Where the target will be when the weapon gets there (half of it: walking away is still a way out).
    static Vec3 lead(Arsenal.Arm a, LivingEntity t) {
        Vec3 c = Combat.center(t), v = new Vec3(t.getX() - t.xOld, 0, t.getZ() - t.zOld);
        return c.add(v.scale(Math.min(12, c.distanceTo(a.p) / a.speed * 20) * .5));
    }

    private record Spot(double s, double y, double b, double size) {
    }

    // Spread behind him with no grid, bigger away from the middle.
    private static List<Spot> spots(int n) {
        List<Spot> out = new ArrayList<>();
        for (int tries = 0; out.size() < n && tries < 4000; tries++) {
            double a = Gilgamesh.rr(-1, 1), s = a * Gilgamesh.rr(6, 15), y = 1.6 + Math.pow(SubCommon.RANDOM.nextDouble(), .8) * (11.5 - Math.abs(s) * .32);
            double size = Gilgamesh.rr(.95, 1.65), b = -2.6 - Math.abs(s) * .12 - Gilgamesh.rr(0, 2.4);
            if (Math.abs(s) < 1.7 && y < 3.4) {
                continue;
            }
            boolean room = true;
            for (Spot o : out) {
                room &= Math.hypot(o.s - s, o.y - y) > (o.size + size) * .93;
            }
            if (room) {
                out.add(new Spot(s, y, b, size));
            }
        }
        out.sort((p, q) -> Double.compare(Math.hypot(p.s, p.y - 2), Math.hypot(q.s, q.y - 2)));
        return out;
    }

    private static boolean wall(LivingEntity caster, ServerLevel level) {
        Gilgamesh.cooldown(caster, 0, WALL_COOLDOWN);
        SubCommon.busy(caster, SECOND_END + 6);
        SubCommon.pose(caster, "gilgamesh.portao");
        Vec3 o = caster.position(), fw = Combat.flatLook(caster);
        List<Spot> spots = spots(PORTALS);
        int n = spots.size();
        List<double[]> gates = new ArrayList<>();
        List<Arsenal.Arm> arms = new ArrayList<>();
        int[] fireAt = new int[n], busy = new int[n];
        Map<Integer, Float> volley = new HashMap<>();
        int start = SubCommon.RANDOM.nextInt(20);
        for (int i = 0; i < n; i++) {
            Spot q = spots.get(i);
            Vec3 p = Gilgamesh.w(o, fw, q.b, q.s, q.y), d = Gilgamesh.w(o, fw, 22, q.s * .35, 1).subtract(p).normalize();
            int g = Arsenal.gateId();
            gates.add(Arsenal.gate(g, o, p, d, q.size, .25 + i * .036, .5));
            Arsenal.Arm a = arm(g, start + i, p, d, volley);
            a.delay = .5 + i * .036;
            a.emerge = .7;
            arms.add(a);
            fireAt[i] = FIRE + (int) Math.round((i * .055 + Gilgamesh.rr(0, .04)) * 20);
        }
        GgNet.send(level, GgNet.GATES, caster.getId(), o, gates);
        Arsenal.show(level, caster.getId(), o, arms);
        // the whole opening, up to the first shot at FIRE
        Gilgamesh.sound(level, o.add(0, 4, 0), ModSounds.GILGAMESH_Z_MURALHA, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        double[] owed = {0};
        int[] kind = {start + n};
        record Next(Arsenal.Arm arm, int at) {
        }
        List<Next> next = new ArrayList<>();
        Tasks.add(age -> {
            if (guard.broken()) {
                GgNet.send(level, GgNet.CANCEL, caster.getId(), caster.position());
                return true;
            }
            if (age == FIRE) {
                Gilgamesh.sound(level, o.add(0, 4, 0), ModSounds.GILGAMESH_Z_RAJADA, 1);
            }
            List<Arsenal.Arm> now = new ArrayList<>();
            List<Vec3> aims = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (fireAt[i] == age) {
                    now.add(arms.get(i));
                }
            }
            if (age >= SECOND && age < SECOND_END) {
                // the same portals spit another weapon, never the same one
                owed[0] += 17 / 20.0;
                List<Arsenal.Arm> fresh = new ArrayList<>();
                for (; owed[0] > 1; owed[0]--) {
                    int g = SubCommon.RANDOM.nextInt(n);
                    if (busy[g] > age) {
                        continue;
                    }
                    busy[g] = age + 10;
                    Arsenal.Arm was = arms.get(g), a = arm(was.gate, kind[0]++, was.p, was.d, volley);
                    a.emerge = .22;
                    fresh.add(a);
                    next.add(new Next(a, age + 5));
                }
                if (!fresh.isEmpty()) {
                    Arsenal.show(level, caster.getId(), o, fresh);
                }
            }
            next.removeIf(q -> {
                if (q.at <= age) {
                    now.add(q.arm);
                    return true;
                }
                return false;
            });
            if (!now.isEmpty()) {
                LivingEntity t = SubCommon.aimed(caster, 80);
                Vec3 look = Combat.raycastPoint(caster, 80), look2 = Combat.flatLook(caster), side = Gilgamesh.right(look2);
                for (Arsenal.Arm a : now) {
                    if (t != null && SubCommon.RANDOM.nextFloat() < .5f) {
                        aims.add(lead(a, t));
                    } else {
                        double s = Gilgamesh.rr(-6, 6), f = Gilgamesh.rr(-7, 7);
                        aims.add((t != null ? t.position() : look).add(side.x * s + look2.x * f, 0, side.z * s + look2.z * f));
                    }
                }
                Arsenal.fire(level, caster, caster.getId(), o, now, aims);
                // over the volley's own sound, only the ones that stand out
                if (Gilgamesh.paced(level, caster, "tiro", 3)) {
                    Gilgamesh.shotSound(level, now.get(0).p, .4f);
                }
            }
            if (age == CLOSE) {
                List<double[]> rows = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    rows.add(new double[] {arms.get(i).gate, (n - 1 - i) * .022, .7});
                }
                GgNet.send(level, GgNet.CLOSE, caster.getId(), o, rows);
                return true;
            }
            return false;
        });
        return true;
    }

    private static Arsenal.Arm arm(int gate, int type, Vec3 p, Vec3 d, Map<Integer, Float> volley) {
        Arsenal.Arm a = new Arsenal.Arm(gate, type, p, d);
        a.damage = Gilgamesh.frac(.028);
        a.volley = volley;
        a.most = Gilgamesh.frac(.30);
        a.frac = Gilgamesh.rr(.42, .66);
        return a;
    }
}
