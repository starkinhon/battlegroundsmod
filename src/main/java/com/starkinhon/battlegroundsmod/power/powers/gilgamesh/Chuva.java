// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// C, Chuva do Rei (preview SCENES.chuva). He raises a hand and the sky over the aim fills with 90 portals; the weapons come
// half out and stop, pointing down. He lowers it: they fall in waves from the edge to the middle, and last a sword the size
// of a tower. Radius 19, middle crater 15. A weapon 3% of a life (24% at most from the rain), the sword 24% in the middle.
// The portals show 3.3 s before the first one falls: that is the time to leave.
public final class Chuva {
    private static final double RANGE = 60, RADIUS = 19;
    private static final int LOWER = 66, SWORD = 111, LET_GO = 60;

    private Chuva() {
    }

    private record Drop(Arsenal.Arm arm, int at) {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        Vec3 c = SubCommon.ground(level, SubCommon.aimPoint(caster, RANGE));
        int me = caster.getId();
        SubCommon.busy(caster, LOWER + 8);
        SubCommon.pose(caster, "gilgamesh.chuva");
        List<double[]> gates = new ArrayList<>(), spots = new ArrayList<>();
        List<Arsenal.Arm> arms = new ArrayList<>();
        List<Drop> drops = new ArrayList<>();
        Map<Integer, Float> volley = new HashMap<>();
        int start = SubCommon.RANDOM.nextInt(20);
        for (int tries = 0; spots.size() < 90 && tries < 6000; tries++) {
            double a = Gilgamesh.rr(0, Math.PI * 2), r = RADIUS * Math.sqrt(SubCommon.RANDOM.nextDouble()), x = Math.cos(a) * r, z = Math.sin(a) * r, size = Gilgamesh.rr(1.1, 1.9);
            boolean room = true;
            for (double[] o : spots) {
                room &= Math.hypot(o[0] - x, o[1] - z) > (o[2] + size) * .62;
            }
            if (room) {
                spots.add(new double[] {x, z, size, r});
            }
        }
        for (int i = 0; i < spots.size(); i++) {
            double[] o = spots.get(i);
            double r = o[3], size = o[2];
            Vec3 p = c.add(o[0], 23 + Gilgamesh.rr(0, 8) + (RADIUS - r) * .25, o[1]);
            Vec3 d = new Vec3(-o[0] * .006 + Gilgamesh.rr(-.05, .05), -1, -o[1] * .006 + Gilgamesh.rr(-.05, .05)).normalize();
            double t0 = .5 + r / RADIUS * .9 + Gilgamesh.rr(0, .25), fire = 3.35 + (1 - r / RADIUS) * 1.7 + Gilgamesh.rr(0, .35);
            int g = Arsenal.gateId();
            gates.add(Arsenal.gate(g, c, p, d, size * 1.15, t0, .6));
            Arsenal.Arm a = new Arsenal.Arm(g, start + i, p, d);
            a.size = .95 + size * .32;
            a.delay = t0 + .35;
            a.emerge = 1.2;
            a.frac = Gilgamesh.rr(.5, .8);
            a.speed = 88;
            a.big = 1.15 + size * .25;
            a.stay = 6.6;
            a.damage = Gilgamesh.frac(.03);
            a.volley = volley;
            a.most = Gilgamesh.frac(.24);
            arms.add(a);
            drops.add(new Drop(a, (int) Math.round(fire * 20)));
        }
        Vec3 high = c.add(0, 37, 0);
        int g0 = Arsenal.gateId();
        gates.add(Arsenal.gate(g0, c, high, new Vec3(0, -1, 0), 9.5, 2.3, 1.1));
        Arsenal.Arm king = new Arsenal.Arm(g0, 0, high, new Vec3(.02, -1, .03));
        king.size = 5.2;
        king.delay = 2.7;
        king.emerge = 1.9;
        king.frac = .72;
        king.speed = 95;
        king.stay = 7.5;
        king.quiet = true;
        king.hit = (a, t, at) -> false;
        king.landed = () -> sword(caster, level, c);
        arms.add(king);
        GgNet.send(level, GgNet.GATES, me, c, gates);
        Arsenal.show(level, me, c, arms);
        SubCommon.sound(level, c.add(0, 20, 0), SoundEvents.BEACON_ACTIVATE, 4f, .5f);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Tasks.add(age -> {
            // hit out of it before he lowers the hand, nothing falls
            if (guard.broken() && age < LET_GO) {
                GgNet.send(level, GgNet.CANCEL, me, c);
                return true;
            }
            if (age < 40 && age % 3 == 0) {
                Gilgamesh.portalSound(level, c.add(Gilgamesh.rr(-15, 15), 22, Gilgamesh.rr(-15, 15)), 2.5f);
            }
            if (age == LOWER) {
                SubCommon.sound(level, c.add(0, 20, 0), SoundEvents.WARDEN_SONIC_BOOM, 3f, 1.4f);
            }
            List<Arsenal.Arm> now = new ArrayList<>();
            List<Vec3> aims = new ArrayList<>();
            List<double[]> close = new ArrayList<>();
            for (Drop d : drops) {
                if (d.at == age) {
                    now.add(d.arm);
                    aims.add(d.arm.p.add(d.arm.d.scale(60)));
                    close.add(new double[] {d.arm.gate, Gilgamesh.rr(.25, .6), .7});
                }
            }
            if (age == SWORD) {
                now.add(king);
                aims.add(c);
                close.add(new double[] {g0, .5, .9});
                SubCommon.sound(level, high, SoundEvents.TRIDENT_THUNDER.value(), 4f, .6f);
            }
            if (!now.isEmpty()) {
                Arsenal.fire(level, caster, me, c, now, aims);
                GgNet.send(level, GgNet.CLOSE, me, c, close);
                Gilgamesh.shotSound(level, now.get(0).p);
            }
            return age > SWORD;
        });
        return true;
    }

    // The King's sword.
    private static void sword(LivingEntity caster, ServerLevel level, Vec3 c) {
        Vec3 q = new Vec3(c.x, c.y, c.z);
        Gilgamesh.hitstop(caster, 3);
        Gilgamesh.hitFx(level, q, true);
        GgNet.flash(level, q.add(0, 2, 0), 5, 0xFFE2A0, .35, 2);
        GgNet.dust(level, q, GgNet.RING, 70, GgNet.EARTH, 16, 3.2, 1.4, .5, 9, .4);
        GgNet.dust(level, q, GgNet.RING, 40, GgNet.LIGHT, 9, 2.4, 1.4, .5, 5, .4);
        GgNet.blast(level, q, 14, GgNet.MIX, GgNet.OURO, false, 2.1);
        RuinNet.ring(level, q, 52, 4, false, 40, 0xC9BBA5);
        RuinNet.ring(level, q.add(0, 12, 0), 40, 2.2, true, 26, 0xFFE2A0);
        GgNet.dust(level, q.add(0, 2, 0), GgNet.SPRAY, 70, GgNet.GOLDS, 22, .25, 1.6, 1, 1, -9);
        Arsenal.crater(level, q.x, q.z, q.y, 15, 6, 11, 26, .22, 22, 0);
        Ruin.fissures(level, q.x, q.z, 13, 30, 1.1, 3, 2, Ruin.opts().seed(SubCommon.RANDOM.nextInt(40)));
        RuinNet.tremor(level, q, .8, 26, 34);
        Tasks.later(7, () -> RuinNet.quake(level, q, 1, false, 0));
        SubCommon.sound(level, q, SoundEvents.GENERIC_EXPLODE.value(), 6f, .5f);
        SubCommon.sound(level, q, SoundEvents.ANVIL_LAND, 4f, .4f);
        for (LivingEntity t : Combat.inRadius(level, q.add(0, 1, 0), 19, caster)) {
            double k = Math.min(1, t.position().distanceTo(q) / 19);
            Combat.hurt(caster, t, Gilgamesh.frac(.24 - .16 * k));
            Combat.pushFrom(t, q, 2.2 - 1.2 * k, .8);
            Stun.apply(t, 25);
        }
    }
}
