// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// Shift+X, the portal under the feet (preview SCENES.lanca). The ground under the target opens and 0.6 s later a huge spear
// comes up and throws it 9 blocks high; at the top four portals are waiting and fire together. Leaving the portal's circle
// before the spear is the way out. 7% + 4 x 3% + 5% of a life.
public final class Lanca {
    private static final int UP = 12, FOUR = 35, HIT = 37;
    private static final double RANGE = 34, HEIGHT = 9.4;

    private Lanca() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity t = caster instanceof Mob ? SubCommon.aimedLoose(caster, RANGE, .9, e -> true) : SubCommon.aimed(caster, RANGE);
        if (t == null) {
            return Gilgamesh.no(caster, "sem_alvo");
        }
        Vec3 c = SubCommon.ground(level, t.position());
        int me = caster.getId();
        SubCommon.busy(caster, 26);
        SubCommon.pose(caster, "gilgamesh.lanca");
        Vec3 p0 = c.add(0, .06, 0), up = new Vec3(0, 1, 0);
        int g = Arsenal.gateId();
        GgNet.send(level, GgNet.GATES, me, c, Arsenal.gate(g, c, p0, up, 2.5, .18, .4));
        GgNet.send(level, GgNet.CLOSE, me, c, g, 1.75, .7);
        Arsenal.Arm spear = new Arsenal.Arm(g, 12, p0, up);
        spear.size = 2.3;
        spear.delay = .5;
        spear.emerge = .13;
        spear.frac = .86;
        spear.glow = .12;
        Arsenal.show(level, me, c, List.of(spear));
        Gilgamesh.sound(level, c, ModSounds.GILGAMESH_SX_PORTAO, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Runnable[] free = {null};
        List<Arsenal.Arm> four = new ArrayList<>();
        Vec3 fw = Combat.flatLook(caster);
        Tasks.add(age -> {
            if (guard.broken() && age < UP) {
                GgNet.send(level, GgNet.CANCEL, me, c);
                return true;
            }
            if (!t.isAlive() || t.isRemoved() || t.level() != level) {
                GgNet.send(level, GgNet.CANCEL, me, c);
                return true;
            }
            if (age == UP) {
                GgNet.blast(level, p0, 3, GgNet.LAMINAS, GgNet.OURO, false, 1.1);
                GgNet.dust(level, p0, GgNet.BALL, 14, GgNet.LIGHT, 8, 1.5, 1.1, .5, 0, .4);
                RuinNet.ring(level, p0, 9, 1, false, 16, 0xFFE2A0);
                Gilgamesh.loose(level, p0.add(0, 1, 0), ModSounds.GILGAMESH_SX_LANCA, 1);
                boolean out = new Vec3(t.getX() - c.x, 0, t.getZ() - c.z).length() > 2.5 + t.getBbWidth() / 2 || t.getY() - c.y > 5;
                if (out || Defense.blockGrab(t, caster)) {
                    Tasks.later(9, () -> GgNet.send(level, GgNet.RETRACT, me, c, spear.id, .4));
                    return true;
                }
                Vec3 at = t.position();
                Gilgamesh.hitFx(level, Combat.center(t), true);
                Gilgamesh.hitstop(t, 2);
                Gilgamesh.hitstop(caster, 2);
                Combat.hurt(caster, t, Gilgamesh.frac(.07));
                Stun.apply(t, HIT - UP + 28);
                free[0] = Freeze.hold(t, HIT - UP, a -> new Vec3(at.x, c.y + HEIGHT * (1 - Math.pow(1 - Math.min(1, a / 22.0), 2.6)), at.z));
                Vec3 top = c.add(0, 10.2, 0);
                double[][] q = {{.5, 5.4, 2.4, 1}, {2, 6, -1, 8}, {3.7, 5.2, 3.4, 16}, {5.2, 6, .6, 17}};
                List<double[]> gates = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    Vec3 p = top.add(Math.cos(q[i][0]) * q[i][1], q[i][2], Math.sin(q[i][0]) * q[i][1]), d = top.subtract(p).normalize();
                    int id = Arsenal.gateId();
                    gates.add(Arsenal.gate(id, c, p, d, 1.5, .25 + i * .07, .38));
                    Arsenal.Arm a = new Arsenal.Arm(id, (int) q[i][3], p, d);
                    a.size = 1.15;
                    a.delay = .25 + i * .07;
                    a.emerge = .4;
                    a.speed = 70;
                    a.big = 1.2;
                    a.hit = (x, e, where) -> e != t;
                    a.damage = Gilgamesh.frac(.03);
                    four.add(a);
                }
                GgNet.send(level, GgNet.GATES, me, c, gates);
                Arsenal.show(level, me, c, four);
                Gilgamesh.portalSound(level, top.add(0, 2, 0), .8f);
            }
            if (age == UP + 9) {
                GgNet.send(level, GgNet.RETRACT, me, c, spear.id, .4);
            }
            if (age == FOUR) {
                Vec3 mid = Combat.center(t);
                List<Vec3> aims = new ArrayList<>();
                List<double[]> close = new ArrayList<>();
                for (Arsenal.Arm a : four) {
                    aims.add(mid);
                    close.add(new double[] {a.gate, Gilgamesh.rr(.25, .6), .7});
                }
                Arsenal.fire(level, caster, me, c, four, aims);
                GgNet.send(level, GgNet.CLOSE, me, c, close);
                Gilgamesh.shotSound(level, mid, .8f);
            }
            if (age == HIT) {
                if (free[0] != null) {
                    free[0].run();
                }
                Vec3 mid = Combat.center(t);
                Gilgamesh.hitstop(t, 3);
                Gilgamesh.hitstop(caster, 2);
                Gilgamesh.hitFx(level, mid, true);
                GgNet.flash(level, mid, 3.4, 0xFFF0C0, .3, .8);
                GgNet.blast(level, mid, 4, GgNet.LAMINAS, GgNet.OURO, true, 1.2);
                RuinNet.ring(level, mid, 14, 1.2, true, 16, 0xFFE2A0);
                Combat.hurt(caster, t, Gilgamesh.frac(.12));
                Combat.push(t, new Vec3(fw.x * .12, -1, fw.z * .12), 1.8, -1.6);
                Gilgamesh.loose(level, mid, ModSounds.GILGAMESH_SX_QUATRO, 1);
                slam(caster, level, t);
                return true;
            }
            return false;
        });
        return true;
    }

    // Thrown down from the top: where the body lands.
    private static void slam(LivingEntity caster, ServerLevel level, LivingEntity t) {
        Tasks.add(age -> {
            if (!t.isAlive() || t.isRemoved() || age > 30) {
                return true;
            }
            Vec3 v = t.getDeltaMovement();
            if (age > 1 && !t.onGround() && v.y > -1.1) {
                t.setDeltaMovement(v.x, -1.3, v.z);
                t.hurtMarked = true;
            }
            t.fallDistance = 0;
            if (age < 2 || !t.onGround()) {
                return false;
            }
            Vec3 q = t.position();
            Gilgamesh.hitFx(level, q.add(0, .5, 0), true);
            Gilgamesh.hitstop(t, 2);
            Combat.hurt(caster, t, Gilgamesh.frac(.05));
            Arsenal.crater(level, q.x, q.z, q.y, 4.4, 2.4, 3, 13, .4, 12, 0);
            RuinNet.dust(level, q, 5, 2.6, 48, 6, 0xA08A6C);
            GgNet.dust(level, q, GgNet.RING, 18, GgNet.LIGHT, 9, 2.2, 1.4, .5, 2, .4);
            Gilgamesh.loose(level, q, ModSounds.GILGAMESH_SX_QUEDA, 1);
            return true;
        });
    }
}
