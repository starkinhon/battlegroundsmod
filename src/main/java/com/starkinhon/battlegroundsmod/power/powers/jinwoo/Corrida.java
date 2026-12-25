// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The held Z: he goes out of sight and runs where he looks, through walls and people. Those he meets come along (six), cut all the
// way, the others hang in the air where they were; he stops skidding, and then the whole way bursts from its start to its end.
final class Corrida {
    static final double STEP = .36, CATCH = 2.9;
    private static final int MOST = 640, CARRIES = 6, CHARGE = 10, LONGEST = 80, SHORTEST = 9;

    private record Point(Vec3 p, float yaw, double s) {
    }

    private static final class Met {
        LivingEntity e;
        int since, place;
        double s;
        boolean carried, gone;
        float left;
        Vec3 at;
        Runnable release;
    }

    private final LivingEntity caster;
    private final ServerLevel level;
    private final int bossTicks;
    private final List<Point> way = new ArrayList<>();
    private final List<Met> met = new ArrayList<>();
    private final SubCommon.Guard guard;
    private Vec3 at, stood;
    private float yaw;
    private double left;
    private int ran, stopped = -1, burst = -1, blown;
    private double front;
    private Runnable release = () -> {
    };
    private boolean over;

    private Corrida(LivingEntity caster, ServerLevel level, int bossTicks) {
        this.caster = caster;
        this.level = level;
        this.bossTicks = bossTicks;
        guard = SubCommon.guard(caster);
    }

    // already: ticks the key has been down.
    static void start(LivingEntity caster, ServerLevel level, int already, int bossTicks) {
        Corrida c = new Corrida(caster, level, bossTicks);
        Cena charge = new Cena(caster, level, "z_freia").to(null);
        charge.skip = Math.min(.25, already / 20.0);
        charge.free = .54;
        charge.start();
        MoveSound.own(level, caster.position(), ModSounds.JINWOO_RUSH_CARGA);
        int wait = CHARGE - (int) (charge.skip * 20);
        SubCommon.busy(caster, wait + 5);
        Tasks.add(age -> {
            if (c.guard.broken()) {
                return true;
            }
            if (age < wait) {
                return false;
            }
            charge.cut();
            c.go();
            return true;
        });
        Jinwoo.cooldown(caster, Danca.SLOT, 340);
    }

    private void go() {
        at = stood = caster.position();
        yaw = JwNet.yaw(Combat.flatLook(caster));
        way.add(new Point(at, yaw, 0));
        JwNet.send(level, JwNet.RUSH, caster.getId(), at, JwNet.RUSH_GO, yaw);
        JwNet.send(level, JwNet.RING, 0, at.add(0, .2, 0), 11, .5, 1.3, 0);
        JwNet.dust(level, at, 34, 1, 14, 1.7);
        JwNet.boom(level, at.add(0, 1, 0), 6, .5, false, .7, 12);
        MoveSound.loose(level, at, ModSounds.JINWOO_RUSH_VAI);
        release = Freeze.holdDriven(caster, LONGEST + 60, age -> stood, 9);
        Tasks.add(age -> {
            if (over) {
                return true;
            }
            if (guard.broken()) {
                finish(true);
                return true;
            }
            tick();
            return over;
        }, () -> finish(true));
    }

    private Point end() {
        return way.get(way.size() - 1);
    }

    private void tick() {
        if (stopped < 0) {
            run();
        } else if (burst < 0) {
            if (++stopped >= 21) {
                burst = 0;
                front = 0;
                JwNet.send(level, JwNet.RUSH, caster.getId(), end().p, JwNet.RUSH_BURST, yaw, speed());
                MoveSound.loose(level, way.get(way.size() / 2).p, ModSounds.JINWOO_RUSH_ESTOURA);
            }
        } else {
            blow();
        }
        for (Met m : met) {
            suffer(m);
        }
    }

    private double speed() {
        return Math.max(70, end().s / .85);
    }

    private void run() {
        SubCommon.busy(caster, 4);
        double u = Math.min(1, ran / 10.0), v = 26 + 18 * u * u * (3 - 2 * u);
        float want = JwNet.yaw(Combat.flatLook(caster)), turn = (float) Math.IEEEremainder(want - yaw, Math.PI * 2);
        yaw += Mth.clamp(turn, -.2f, .2f);
        left += v / 20;
        List<Double> news = new ArrayList<>(List.of((double) JwNet.RUSH_POINT, (double) yaw));
        Vec3 from = end().p;
        boolean stop = false;
        while (left >= STEP && !stop) {
            left -= STEP;
            Vec3 d = new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), p = at.add(d.scale(STEP));
            double f = Terreno.floor(level, p.x, at.y, p.z);
            double y = at.y;
            if (Double.isNaN(f) || f - at.y > 1.3) {
                // something in the way: through it, or up to it
                if (!BlockRules.canBreak(level) && !level.noCollision(caster, caster.getDimensions(caster.getPose()).makeBoundingBox(p.x, y + 1.1, p.z))) {
                    stop = true;
                    break;
                }
            } else {
                y += Mth.clamp(f - y, -.42, .3);
            }
            at = new Vec3(p.x, y, p.z);
            way.add(new Point(at, yaw, end().s + STEP));
            pass(end());
            Vec3 r = at.subtract(from);
            news.add(r.x);
            news.add(r.y);
            news.add(r.z);
            news.add((double) yaw);
            stop = way.size() >= MOST;
        }
        stood = at;
        float[] f = new float[news.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = news.get(i).floatValue();
        }
        JwNet.send(level, JwNet.RUSH, caster.getId(), from, f);
        if (ran % 8 == 2) {
            SubCommon.sound(level, at, ModSounds.JINWOO_RUSH_CORRE.get(), 1, MoveSound.vary());
        }
        ran++;
        if (stop || ran >= LONGEST || ran >= SHORTEST && !SubCommon.held(caster, ran, bossTicks)) {
            halt();
        }
    }

    // What happens the moment he goes by.
    private void pass(Point q) {
        if (BlockRules.canBreak(level)) {
            BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            int x0 = Mth.floor(q.p.x), y0 = Mth.floor(q.p.y + .3), z0 = Mth.floor(q.p.z);
            double dx = Math.sin(q.yaw), dz = Math.cos(q.yaw);
            for (int y = 0; y < 5; y++) {
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        if (x * x + z * z > 5) {
                            continue;
                        }
                        b.set(x0 + x, y0 + y, z0 + z);
                        BlockState s = level.getBlockState(b);
                        if (s.isAir() || s.getDestroySpeed(level, b) < 0 || BlockRules.keeps(s) || y == 0 && s.isCollisionShapeFullBlock(level, b) && natural(b, y0)) {
                            continue;
                        }
                        if (SubCommon.RANDOM.nextFloat() > .35f || !BlocosVoando.tear(level, b.immutable(), s,
                                new Vec3(dx * Jinwoo.rr(.4, .9) + Jinwoo.rr(-.3, .3), Jinwoo.rr(.15, .6), dz * Jinwoo.rr(.4, .9) + Jinwoo.rr(-.3, .3)))) {
                            level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
                        }
                    }
                }
            }
            if (SubCommon.RANDOM.nextFloat() < .12f) {
                scratch(q);
            }
        }
        for (LivingEntity e : Combat.inRadius(level, q.p.add(0, 1, 0), CATCH, caster)) {
            if (!Cena.ok(caster).test(e) || met.stream().anyMatch(m -> m.e == e)) {
                continue;
            }
            if (Defense.blockGrab(e, caster)) {
                // whoever guards from the front stops him: he is stunned, and that ends the run
                return;
            }
            Met m = new Met();
            m.e = e;
            m.since = ran;
            m.s = q.s;
            m.at = e.position();
            m.place = (int) met.stream().filter(o -> o.carried).count();
            m.carried = m.place < CARRIES;
            m.left = Jinwoo.frac(.12);
            met.add(m);
            Stun.apply(e, 40);
            Vec3 real = e.position();
            m.release = Freeze.hold(e, LONGEST + 80, a -> {
                Vec3 to = m.carried ? carried(m, a) : real.add(0, 1.7 * Math.min(1, a / 8.0) + Math.sin(a * .15) * .08, 0);
                double k = m.carried ? stopped < 0 ? a < 4 ? .55 : .85 : .3 : 1;
                m.at = m.at.lerp(to, k);
                return m.at;
            });
            Vec3 c = Combat.center(e);
            hurt(m, Jinwoo.frac(.03));
            JwNet.boom(level, c, 3.4, .35, false, .35, 12);
            JwNet.send(level, JwNet.SLASHES, 0, c, 2, .3, 2.5, .5);
            JwNet.send(level, JwNet.RUSH, caster.getId(), e.position().add(-Math.sin(q.yaw) * 1.1, 0, -Math.cos(q.yaw) * 1.1), JwNet.RUSH_GHOST, q.yaw);
        }
    }

    private boolean natural(BlockPos b, int y0) {
        // the lip of the ground itself, not a wall standing on it
        return level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty();
    }

    private void scratch(Point q) {
        double a = Jinwoo.rr(0, Math.PI), l = Jinwoo.rr(1, 2.2);
        for (double j = -l; j <= l; j += .9) {
            Cena.crater(level, q.p.add(Math.cos(a) * j, 0, Math.sin(a) * j), .72, 1.4 * (1 - Math.abs(j) / l * .6), 7);
        }
    }

    // At the head of the run, round it, bent back by the speed.
    private Vec3 carried(Met m, int a) {
        int n = (int) met.stream().filter(o -> o.carried).count();
        boolean end = stopped >= 0;
        double q = m.place * 2.4 + a / 20.0 * (end ? .5 : 5.5), r = n < 2 ? .15 : .75 + n * .13, sx = Math.sin(yaw), cz = Math.cos(yaw);
        double f = end ? -.2 + Math.sin(q * 1.3) * .5 : 1.7 + m.place % 2 * .7, side = Math.cos(q) * r;
        double y = end ? 1.9 + Math.sin(q) * r * .75 : .9 + (Math.sin(q) * .5 + .5) * r * 1.5;
        Vec3 b = end().p;
        return new Vec3(b.x + sx * f + cz * side, b.y + y, b.z + cz * f - sx * side);
    }

    private void hurt(Met m, float d) {
        Combat.hurt(caster, m.e, d);
    }

    // Cut all the way there.
    private void suffer(Met m) {
        if (m.gone || !m.e.isAlive()) {
            return;
        }
        if (caster.tickCount % 20 == m.place % 20) {
            Stun.apply(m.e, 40);
        }
        if (!m.carried || burst >= 0 || stopped > 9 || (ran + stopped + m.place) % 3 != 0) {
            return;
        }
        Vec3 c = Combat.center(m.e);
        if (m.left > 0) {
            float d = Math.min(m.left, Jinwoo.frac(.008));
            m.left -= d;
            hurt(m, d);
        }
        JwNet.send(level, JwNet.SLASHES, 0, c, 1, .3, 1.9, .5);
        JwNet.boom(level, c, 2.2, .2, SubCommon.RANDOM.nextBoolean(), .08, 5);
        if ((ran + m.place) % 2 == 0) {
            JwNet.send(level, JwNet.RUSH, caster.getId(), m.e.position().add(Jinwoo.rr(-1.5, 1.5), 0, Jinwoo.rr(-1.5, 1.5)), JwNet.RUSH_GHOST, Jinwoo.rr(0, 6.28));
            MoveSound.loose(level, c, ModSounds.JINWOO_CORTE, .55f, MoveSound.vary());
        }
    }

    // There he is again, skidding.
    private void halt() {
        stopped = 0;
        release.run();
        JwNet.send(level, JwNet.RUSH, caster.getId(), end().p, JwNet.RUSH_STOP, yaw);
        MoveSound.own(level, end().p, ModSounds.JINWOO_RUSH_DERRAPA);
        Cena c = new Cena(caster, level, "z_freia");
        c.on(end().p, yaw);
        c.skip = .54;
        c.free = 2.15;
        c.start();
    }

    // The way bursts, from where he left to where he stopped.
    private void blow() {
        front += speed() / 20;
        SubCommon.busy(caster, 4);
        while (blown < way.size() && way.get(blown).s <= front) {
            Point q = way.get(blown);
            blown += 8;
            Cena.crater(level, q.p, Jinwoo.rr(2.3, 3.2), Jinwoo.rr(2.2, 3.4), 16);
        }
        for (Met m : met) {
            if (!m.carried && !m.gone && front >= m.s) {
                m.gone = true;
                m.release.run();
                if (m.e.isAlive()) {
                    double a = Jinwoo.rr(0, 6.28);
                    hurt(m, Jinwoo.frac(.16));
                    Stun.apply(m.e, 40);
                    Glide.push(m.e, new Vec3(Math.cos(a) * .9, Jinwoo.rr(.75, 1.1), Math.sin(a) * .9));
                    JwNet.boom(level, Combat.center(m.e), 6, .5, false, .3, 16);
                }
            }
        }
        if (front > end().s) {
            last();
        }
    }

    private void last() {
        Vec3 d = new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), e = end().p, c = e.subtract(d.scale(3));
        Cena f = new Cena(caster, level, "z_final");
        // the recording's burst is 2.3 blocks behind where its run began
        f.on(e, yaw);
        f.flags = 0;
        f.walk = false;
        f.start();
        MoveSound.loose(level, c, ModSounds.JINWOO_RUSH_FIM);
        List<Met> there = met.stream().filter(m -> m.carried && !m.gone).toList();
        for (int i = 0; i < there.size(); i++) {
            Met m = there.get(i);
            m.gone = true;
            m.release.run();
            if (!m.e.isAlive()) {
                continue;
            }
            double a = Math.atan2(-d.x, -d.z) + (i - (there.size() - 1) / 2.0) * .5, v = Jinwoo.rr(1.1, 1.5);
            hurt(m, Jinwoo.frac(.17) + m.left * .5f);
            Stun.apply(m.e, 45);
            JwNet.send(level, JwNet.SLASHES, 0, Combat.center(m.e), 4, .3, 3.4, .5);
            Glide.push(m.e, new Vec3(Math.sin(a) * v, Jinwoo.rr(.8, 1.1), Math.cos(a) * v));
        }
        finish(false);
    }

    private void finish(boolean cut) {
        if (over) {
            return;
        }
        over = true;
        release.run();
        if (cut) {
            JwNet.stop(level, caster, .25);
        }
        if (stopped < 0) {
            Cena.unstick(caster);
        }
        JwNet.send(level, JwNet.RUSH, caster.getId(), end().p, JwNet.RUSH_CUT, yaw);
        for (Met m : met) {
            if (!m.gone && m.release != null) {
                m.release.run();
            }
        }
    }
}
