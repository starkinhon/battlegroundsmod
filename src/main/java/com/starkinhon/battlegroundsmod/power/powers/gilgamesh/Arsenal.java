// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.pain.PnCarve;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The Treasury's weapons in the world: what comes out of a portal, flies, goes through walls, hits and sticks in the ground.
// The server runs it all (one message when they show, one when they are let go), the clients only draw (client/fx/gg/GgFx).
public final class Arsenal {
    // the 20 weapons' lengths, tip to pommel, as modelled (forja/gilgamesh-armas)
    static final double[] LENGTH = {3.3, 4.03, 4.23, 4.44, 3.67, 4.33, 3.24, 3.32, 4.06, 3.71, 3.43, 3.33, 3.89, 3.67, 2.29, 3.57, 3.77, 4.59, 2.94, 3.58};
    private static final double REACH = 170;
    // how many blocks of a building one weapon goes through before a wall stops it
    private static final int PIERCES = 60;
    private static int ids;

    interface Hit {
        // true: the usual damage and push; false: it was dealt with here
        boolean hit(Arm arm, LivingEntity target, Vec3 at);
    }

    static final class Arm {
        final int id = ++ids & 0xFFFFF;
        int gate, type;
        Vec3 p, d;
        double size = 1, delay, emerge = .5, frac = .55, glow, speed = 78, stay = 4.5, big = 1, blast = -1;
        float damage;
        boolean quiet;
        Hit hit;
        Runnable landed;
        // told of each body it really hurt
        java.util.function.Consumer<LivingEntity> hurt;
        // the bodies one volley already struck, with how much of a life each took from it
        java.util.Map<Integer, Float> volley;
        float most = 1e9f;

        Arm(int gate, int type, Vec3 p, Vec3 d) {
            this.gate = gate;
            this.type = Math.floorMod(type, 20);
            this.p = p;
            this.d = d.normalize();
        }

        double length() {
            return LENGTH[type] * size;
        }
    }

    private Arsenal() {
    }

    static int gateId() {
        return ++ids & 0xFFFFF;
    }

    static double[] gate(int id, Vec3 origin, Vec3 p, Vec3 d, double size, double delay, double open) {
        return new double[] {id, p.x - origin.x, p.y - origin.y, p.z - origin.z, d.x, d.y, d.z, size, delay, open};
    }

    static void show(ServerLevel level, int owner, Vec3 origin, List<Arm> arms) {
        List<double[]> rows = new ArrayList<>();
        for (Arm a : arms) {
            rows.add(new double[] {a.id, a.gate, a.p.x - origin.x, a.p.y - origin.y, a.p.z - origin.z, a.d.x, a.d.y, a.d.z, a.type, a.size, a.delay, a.emerge, a.frac, a.glow});
        }
        GgNet.send(level, GgNet.ARMS, owner, origin, rows);
    }

    static void fire(ServerLevel level, LivingEntity caster, Arm a, Vec3 aim) {
        fire(level, caster, caster.getId(), caster.position(), List.of(a), List.of(aim));
    }

    // Lets the weapons go, each at its own point. owner is whose portals they come from (the caster or the ship).
    static void fire(ServerLevel level, LivingEntity caster, int owner, Vec3 origin, List<Arm> arms, List<Vec3> aims) {
        List<double[]> rows = new ArrayList<>();
        for (int i = 0; i < arms.size(); i++) {
            Arm a = arms.get(i);
            Vec3 to = aims.get(i).subtract(a.p);
            if (to.lengthSqr() > 1e-4) {
                a.d = to.normalize();
            }
            double[] end = path(level, a);
            Vec3 e = a.p.add(a.d.scale(end[0])).subtract(origin);
            boolean ground = end[1] > 0;
            double blast = a.blast >= 0 ? a.blast : 1.7 * a.big + .8;
            rows.add(new double[] {a.id, e.x, e.y, e.z, a.speed, a.stay + SubCommon.RANDOM.nextDouble() * 1.5, a.big,
                    !ground ? GgNet.END_AIR : a.quiet ? GgNet.END_QUIET : GgNet.END_STUCK, blast});
            fly(level, caster, a, end[0], ground);
        }
        GgNet.send(level, GgNet.FIRE, owner, origin, rows);
    }

    // How far it goes: through what people built (when the world lets it break), up to the ground itself.
    private static double[] path(ServerLevel level, Arm a) {
        boolean breaks = BlockRules.canBreak(level);
        int walls = 0;
        BlockPos last = null;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (double s = a.length() * a.frac; s < REACH; s += .25) {
            at.set(Mth.floor(a.p.x + a.d.x * s), Mth.floor(a.p.y + a.d.y * s), Mth.floor(a.p.z + a.d.z * s));
            if (at.equals(last)) {
                continue;
            }
            last = at.immutable();
            if (!level.hasChunk(at.getX() >> 4, at.getZ() >> 4)) {
                return new double[] {s, 0};
            }
            BlockState st = level.getBlockState(at);
            if (st.getCollisionShape(level, at).isEmpty()) {
                continue;
            }
            if (!breaks || Gilgamesh.natural(st) || BlockRules.keeps(st) || st.getDestroySpeed(level, at) < 0 || ++walls > PIERCES) {
                return new double[] {s, 1};
            }
        }
        return new double[] {REACH, 0};
    }

    private static void fly(ServerLevel level, LivingEntity caster, Arm a, double far, boolean ground) {
        double[] out = {a.length() * a.frac};
        Set<Integer> struck = new HashSet<>();
        double wide = .9 + .35 * a.size;
        Tasks.add(age -> {
            double next = Math.min(far, out[0] + a.speed / 20);
            Vec3 from = a.p.add(a.d.scale(out[0])), to = a.p.add(a.d.scale(next));
            for (LivingEntity t : Combat.alongLine(level, from, to, 1 + .2 * a.size, caster)) {
                if (!struck.add(t.getId())) {
                    continue;
                }
                Vec3 c = Combat.center(t);
                if (a.hit != null && !a.hit.hit(a, t, c)) {
                    continue;
                }
                strike(level, caster, a, t, c);
            }
            if (BlockRules.canBreak(level)) {
                for (double s = out[0]; s < next; s += 1) {
                    pierce(level, a.p.add(a.d.scale(s)), a.d, wide);
                }
            }
            out[0] = next;
            if (next < far) {
                return false;
            }
            if (ground) {
                Vec3 tip = a.p.add(a.d.scale(far));
                if (a.landed != null) {
                    a.landed.run();
                }
                if (!a.quiet) {
                    crater(level, tip.x, tip.z, tip.y, 1.3 * a.big + .5, .9 * a.big, 2, 9 + 2 * a.big, .3, 9 + a.big * 2, 0);
                    if (Gilgamesh.paced(level, caster, "crava", 3)) {
                        Gilgamesh.loose(level, tip, ModSounds.GILGAMESH_CRAVA, .7f, Gilgamesh.about(1));
                    }
                    for (LivingEntity t : Combat.inRadius(level, tip, 1.2 + a.big, caster)) {
                        if (struck.add(t.getId()) && (a.hit == null || a.hit.hit(a, t, tip))) {
                            strike(level, caster, a, t, Combat.center(t));
                        }
                    }
                }
            }
            return true;
        });
    }

    static void strike(ServerLevel level, LivingEntity caster, Arm a, LivingEntity t, Vec3 at) {
        float damage = a.damage;
        if (a.volley != null) {
            float took = a.volley.getOrDefault(t.getId(), 0f);
            damage = Math.min(damage, a.most - took);
            a.volley.put(t.getId(), took + Math.max(0, damage));
        }
        Gilgamesh.hitFx(level, at, a.size > 1.2);
        Gilgamesh.hitstop(t, 1);
        if (damage > 0 && Combat.hurt(caster, t, damage)) {
            Combat.push(t, a.d, .5, .22);
            if (a.hurt != null) {
                a.hurt.accept(t);
            }
        }
        if (Gilgamesh.paced(level, t, "acerta", 2)) {
            Gilgamesh.loose(level, at, ModSounds.GILGAMESH_ACERTA, 1, Gilgamesh.about(1));
        }
    }

    // What the point of the weapon tears out of a building on its way.
    private static void pierce(ServerLevel level, Vec3 at, Vec3 d, double wide) {
        int r = Mth.ceil(wide) - 1;
        BlockPos c = BlockPos.containing(at);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
            if (Vec3.atCenterOf(p).distanceTo(at) > wide) {
                continue;
            }
            BlockState s = level.getBlockState(p);
            if (s.isAir() || Gilgamesh.natural(s) || !Gilgamesh.breaks(level, p, s)) {
                continue;
            }
            Gilgamesh.throwBlock(level, p, s, new Vec3(d.x * Gilgamesh.rr(8, 18) + Gilgamesh.rr(-4, 4), Gilgamesh.rr(2, 8), d.z * Gilgamesh.rr(8, 18) + Gilgamesh.rr(-4, 4)), .4);
        }
    }

    // The preview's crater: a bowl opening from the middle, a share of its blocks (dens) thrown out at pow blocks a second.
    static void crater(ServerLevel level, double x, double z, double y, double R, double depth, int dur, double pow, double dens, double up, double pillar) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        // only where the ground really is: not on the roof over a fight in a cave
        int top = com.starkinhon.battlegroundsmod.combat.Ruin.ground(level, Mth.floor(x), Mth.floor(z));
        if (Math.abs(top - y) > 6 + R) {
            return;
        }
        PnCarve.bowl(level, x, z, R, depth, dur, 0, pillar, (pos, s, u) -> {
            if (SubCommon.RANDOM.nextDouble() < dens) {
                double dx = pos.getX() + .5 - x, dz = pos.getZ() + .5 - z, L = Math.max(.5, Math.sqrt(dx * dx + dz * dz)), pw = pow * Gilgamesh.rr(.6, 1.2) * .05;
                BlocosVoando.launch(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, s, new Vec3(dx / L * pw, Gilgamesh.rr(up * .4, up) * .05, dz / L * pw));
            }
        });
    }

    static void clearBlock(ServerLevel level, BlockPos p) {
        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
    }
}
