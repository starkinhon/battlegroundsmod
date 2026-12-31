// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.GgNet;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.PortaPlan;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// Shift+C with the bar full, Porta dos Deuses, as in the preview (77porta.js): the night, the seal, the wall of 2000 portals,
// the rain, everything swallowed back by the seal, the King's sword and the crown. One message starts it and PortaPlan gives
// the same portals and weapons the server digs and hurts with. The wall, the rain and its streaks are one instanced draw each;
// only the biggest weapons are meshes, the rest are pictures of them on two planes. Times are seconds since the key.
final class GgPorta {
    // half the width of each weapon's picture, for its own length (tools/gilgamesh/port/atlas.js)
    private static final float[] HALF = {1.2245f, 1.2028f, .5131f, 1.0914f, 1.2546f, 1.0892f, 1.5631f, 1.1445f, .6025f, .7641f, 1.4637f, 1.157f, .9014f, .6973f, .7618f,
            .9679f, 2.1596f, .4861f, 1.3382f, 1.0632f};
    private static final int GOLD = 0xFFB040;
    private static final double DAY = 20.4, OVER = 23.4;
    private static final Map<Integer, Show> ALL = new HashMap<>();
    private static float storm, spin;

    private static final int OUT = 0, FLY = 1, STUCK = 2, BACK = 3, GONE = 4;

    private static final class Arm {
        PortaPlan.Weapon w;
        int st, look;
        double x, y, z, tx, ty, tz;
        float dx, dy, dz, out, far, fall;
        // where it left the ground for the seal
        double up, wide, turned;
    }

    private static final class Giant {
        int type;
        float L, out, roll, seed, frac, dis;
        Vec3 from;
        Vector3f d;
        double born, emerge, fire, speed, tip;
        boolean hit;
    }

    private static final class Show {
        int owner;
        PortaPlan plan;
        double t0, before = -1, stopAt = -1, stopT;
        float turn;
        final List<Arm> arms = new ArrayList<>();
        final List<Giant> giants = new ArrayList<>();
        float[] kick;
        double[] close;
        boolean[] buried;
        double[] tips;
        float rich;
        List<float[]> bolt = new ArrayList<>();
        Vec3 boltAt;
        float boltLit;

        boolean at(double t, double when) {
            return before < when && t >= when;
        }
    }

    private GgPorta() {
    }

    static boolean active() {
        return !ALL.isEmpty() || storm > 0;
    }

    static void clear() {
        ALL.clear();
        storm = 0;
        GgCinema.stop();
    }

    static float dark() {
        return GgFx.smooth(storm);
    }

    static void open(int owner, Vec3 foot, float[] f) {
        Show s = new Show();
        s.owner = owner;
        s.t0 = GgFx.clock();
        s.plan = new PortaPlan(foot, new Vec3(f[0], 0, f[1]).normalize(), foot.add(f[2], f[3], f[4]), f[5], (int) f[6]);
        PortaPlan p = s.plan;
        s.kick = new float[p.gates.size()];
        s.close = new double[s.kick.length];
        s.buried = new boolean[s.kick.length];
        for (PortaPlan.Gate g : p.gates) {
            s.close[g.i] = g.close;
        }
        boolean few = FxConfig.fewDebris();
        for (int i = 0; i < p.weapons.size(); i++) {
            PortaPlan.Weapon w = p.weapons.get(i);
            if (few && !w.big && i % 3 == 1) {
                continue;
            }
            Arm a = new Arm();
            a.w = w;
            a.look = i;
            a.dx = (float) w.g.d.x;
            a.dy = (float) w.g.d.y;
            a.dz = (float) w.g.d.z;
            s.arms.add(a);
        }
        Giant sword = new Giant();
        sword.L = (float) PortaPlan.SWORD_LONG;
        sword.from = p.eye;
        sword.d = new Vector3f(0, -1, 0);
        sword.roll = (float) Math.atan2(p.fw.x, p.fw.z);
        sword.born = PortaPlan.SWORD;
        sword.emerge = 1;
        sword.frac = (float) PortaPlan.SWORD_OUT;
        sword.fire = PortaPlan.SWORD_FALL;
        sword.speed = PortaPlan.SWORD_SPEED;
        s.giants.add(sword);
        for (PortaPlan.Pillar c : p.crown) {
            Giant g = new Giant();
            g.type = c.type();
            g.L = c.length();
            g.d = c.way().toVector3f();
            g.from = c.spot(p.c).add(c.way().scale(-PortaPlan.CROWN_FROM));
            g.roll = (float) (Math.PI / 2 - c.angle());
            g.born = c.fire() - .05;
            g.emerge = .05;
            g.frac = (float) PortaPlan.CROWN_OUT;
            g.fire = c.fire();
            g.speed = PortaPlan.CROWN_SPEED;
            s.giants.add(g);
        }
        for (Giant g : s.giants) {
            g.seed = GgFx.RND.nextFloat();
            g.tip = p.c.y - 23;
        }
        ALL.put(owner, s);
        // Thrown and still lying there when he used it: the scene opened on a body half buried (Stark 2026-12-30).
        com.starkinhon.battlegroundsmod.client.LimpBody.stand(owner);
        var me = Minecraft.getInstance().player;
        if (me != null && me.getId() == owner) {
            GgCinema.start(owner, p, s.t0, false);
        }
    }

    // Held in its reach: sees the start of the cutscene too.
    static void watch(int owner) {
        Show s = ALL.get(owner);
        if (s != null) {
            GgCinema.start(owner, s.plan, s.t0, true);
        }
    }

    // What one sees as a block: not the arenas' barrier walls and roof.
    static boolean seen(BlockState s) {
        return !s.isAir() && !s.is(Blocks.BARRIER) && !s.is(Blocks.LIGHT) && s.getFluidState().isEmpty();
    }

    // The ground at (x, z), looked for from y down: what hangs over it (the arenas' roof, Uruk's treasure in the sky) is not it.
    static double ground(double x, double y, double z) {
        ClientLevel level = GgFx.level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        if (level == null || !level.hasChunk(p.getX() >> 4, p.getZ() >> 4)) {
            return y - 200;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()), least = level.getMinBuildHeight();
        if (p.getY() >= top) {
            p.setY(top);
        } else {
            // it starts inside a hill or a building: up to its top first
            for (int i = 0; i < 60 && seen(level.getBlockState(p)); i++) {
                p.setY(p.getY() + 1);
            }
        }
        while (p.getY() > least) {
            p.setY(p.getY() - 1);
            BlockState s = level.getBlockState(p);
            if (seen(s) && !s.is(BlockTags.LEAVES) && !s.canBeReplaced()) {
                return p.getY() + 1;
            }
        }
        return least;
    }

    static void tips(int owner, float[] f) {
        Show s = ALL.get(owner);
        for (int i = 0; s != null && i < f.length && i < s.giants.size(); i++) {
            s.giants.get(i).tip = s.plan.c.y + f[i];
        }
    }

    static void cancel(int owner) {
        Show s = ALL.get(owner);
        if (s != null && s.stopAt < 0) {
            s.stopAt = GgFx.clock();
            s.stopT = s.stopAt - s.t0;
            GgCinema.stop(owner);
        }
    }

    // ---------- each frame ----------

    static void frame(double T, float dt, Vec3 cam) {
        float to = 0, speed = .45f, turn = .12f;
        for (var it = ALL.values().iterator(); it.hasNext();) {
            Show s = it.next();
            double t = T - s.t0;
            if (t > OVER || t < -1 || s.stopAt >= 0 && T - s.stopAt > 1.4) {
                it.remove();
                continue;
            }
            float left = s.stopAt < 0 ? 1 : GgFx.clamp(1 - (T - s.stopAt) / .6, 0, 1);
            if (s.stopAt < 0) {
                moments(s, t, cam);
            } else {
                // broken: nothing more comes out, what is there goes to dust
                t = Math.min(t, s.stopT);
                speed = 1.6f;
            }
            if (s.stopAt < 0 && t > 1.1 && t < DAY) {
                to = 1;
                speed = t < PortaPlan.SEAL ? 1.1f : 4;
                turn = .12f + 1.1f * GgFx.smooth((t - PortaPlan.V0) / 1.2) * (1 - GgFx.smooth((t - 15) / 3));
            }
            seal(s, t, dt, left, T, cam);
            wall(s, t, dt, left, cam);
            s.rich = Math.min(12, s.rich + dt * 420);
            weapons(s, t, dt, left, T, cam);
            giants(s, t, dt, left, T, cam);
            bolt(s, dt, T, cam);
            s.before = t;
        }
        storm = to > storm ? Math.min(to, storm + dt * speed) : Math.max(to, storm - dt * speed);
        if (storm > 0) {
            spin += dt * storm * turn;
            GgGl.batch("storm", "ball", GgGl.LIGHT, -10, 0).add(new Matrix4f(), GgFx.smooth(storm), spin, (float) (T % 1000), 0, 0, 0, 1, 0);
        }
    }

    // Shakes as much near as far, till it is out of sight.
    private static void shake(float a, Vec3 at, Vec3 cam) {
        BnFx.shake(a * GgFx.clamp(1.5 - at.distanceTo(cam) / 200, 0, 1), cam);
    }

    private static void impact(Vec3 at, Vec3 cam, int... modes) {
        if (at.distanceTo(cam) < 230) {
            ScreenFx.impactFrame(modes, 1, GOLD, at, 0);
        }
    }

    private static Vec3 king(Show s) {
        var e = GgFx.level().getEntity(s.owner);
        return e == null ? s.plan.foot.add(0, s.plan.height, 0) : e.getPosition(GgFx.partial());
    }

    private static void moments(Show s, double t, Vec3 cam) {
        PortaPlan p = s.plan;
        if (s.at(t, PortaPlan.LIFT)) {
            shake(.6f, p.foot, cam);
        }
        if (s.at(t, PortaPlan.SEAL)) {
            Vec3 k = king(s).add(0, 1, 0);
            impact(k, cam, 2, 1);
            shake(1.2f, p.foot, cam);
            GgFx.flash(k, 7, 1, .886f, .627f, .5f);
        }
        if (s.at(t, PortaPlan.PORTALS)) {
            shake(.5f, p.foot, cam);
            for (PortaPlan.Gate g : p.gates) {
                s.buried[g.i] = g.p.y < ground(g.p.x, p.foot.y + 30, g.p.z) + g.size;
            }
        }
        if (s.at(t, PortaPlan.R0)) {
            impact(king(s).add(0, 1, 0), cam, 1, 2, 1);
            shake(1.6f, p.c, cam);
        }
        if (t > PortaPlan.R0 && t < PortaPlan.R1 + .5) {
            shake(.32f + .2f * (float) ((t - PortaPlan.R0) / 4.6), p.c, cam);
        }
        if (s.at(t, PortaPlan.V0 - .15)) {
            shake(.9f, p.c, cam);
        }
        for (int i = 0; i < PortaPlan.LIGHTNING.length; i++) {
            if (s.at(t, PortaPlan.LIGHTNING[i])) {
                double a = i * 2.3 + GgFx.rr(0, 1), r = GgFx.rr(60, 120);
                strike(s, new Vec3(p.c.x + Math.cos(a) * r, p.eye.y + 8, p.c.z + Math.sin(a) * r), i % 2 == 1 ? p.eye.add(0, -4, 0)
                        : new Vec3(p.c.x + Math.cos(a) * r * 1.6, p.c.y + GgFx.rr(40, 80), p.c.z + Math.sin(a) * r * 1.6));
            }
        }
        if (s.at(t, PortaPlan.GATE)) {
            GgFx.Gate g = GgFx.gate(s.owner, 9300, p.eye, new Vector3f(0, -1, 0), 23, 0, .5f);
            g.closeAt = s.t0 + 15.4;
            GgFx.add(g);
            GgFx.flash(p.eye, 34, 1, .94f, .75f, .5f);
            shake(1, p.c, cam);
        }
        for (int i = 0; i < p.crown.size(); i++) {
            PortaPlan.Pillar c = p.crown.get(i);
            if (s.at(t, c.fire() - .3)) {
                GgFx.Gate g = GgFx.gate(s.owner, 9301 + i, s.giants.get(i + 1).from, c.way().toVector3f(), 11, 0, .28f);
                g.closeAt = s.t0 + c.fire() + .5;
                GgFx.add(g);
            }
        }
    }

    private static void seal(Show s, double t, float dt, float left, double T, Vec3 cam) {
        if (t < PortaPlan.SEAL || t >= PortaPlan.GATE || left <= 0) {
            return;
        }
        float k = GgFx.eOut((t - PortaPlan.SEAL) / 2.12, 2.2) * left, c = GgFx.eIn((t - PortaPlan.SEAL_SHRINK) / 1.55, 2.2);
        s.turn += dt * (.02f + (t > PortaPlan.V0 ? .05f + 1.1f * c : 0));
        float size = GgFx.lerp(210, 15, c);
        GgGl.batch("ceu", "quad", GgGl.LIGHT, 5, .6f).add(GgFx.at(s.plan.eye, cam).rotateX(-Mth.HALF_PI).scale(size), k, s.turn, 1 + 1.3f * c, (float) (T % 1000));
    }

    private static void wall(Show s, double t, float dt, float left, Vec3 cam) {
        if (t < PortaPlan.PORTALS || t > PortaPlan.V0 + 2) {
            return;
        }
        GgGl.Batch b = GgGl.batch("parede", "quad", GgGl.LIGHT, 12, .4f);
        Matrix4f one = new Matrix4f();
        boolean few = FxConfig.fewDebris();
        for (PortaPlan.Gate g : s.plan.gates) {
            float k = (float) (t - g.born) / .42f;
            if (k <= 0 || s.buried[g.i] || few && g.i % 3 == 1) {
                continue;
            }
            k = Math.min(1, k);
            float op = GgFx.eOut(k, 2.6) * (1 + .22f * Mth.sin(k * Mth.PI)) * left;
            if (t > s.close[g.i]) {
                op *= 1 - GgFx.eIn((t - s.close[g.i]) / .4, 1.6);
            }
            s.kick[g.i] = Math.max(0, s.kick[g.i] - dt * 3);
            if (op > .01f) {
                b.add(one, op, s.kick[g.i], g.seed, g.size, (float) (g.p.x - cam.x), (float) (g.p.y - cam.y), (float) (g.p.z - cam.z), 0, (float) g.d.x, (float) g.d.y,
                        (float) g.d.z, 0);
            }
        }
    }

    // Where a weapon on its way back to the seal is, k from 0 to 1.
    private static void swirl(Show s, Arm a, double k, double[] out) {
        double K = Mth.clamp(k, 0, 1), r = GgFx.lerp(a.wide, 46 * (.55 + .45 * a.w.q), GgFx.smooth(K * 2.6)) * Math.pow(1 - K, .62);
        double an = a.turned + a.w.turn * Math.pow(K, 1.5) + K * 1.6;
        out[0] = s.plan.eye.x + Math.cos(an) * r;
        out[1] = a.up + (s.plan.eye.y - a.up) * Math.pow(K, 1.35);
        out[2] = s.plan.eye.z + Math.sin(an) * r;
    }

    private static void weapons(Show s, double t, float dt, float left, double T, Vec3 cam) {
        if (t < PortaPlan.PORTALS || t > PortaPlan.GATE + .5) {
            return;
        }
        GgGl.Batch far = GgGl.batch("arma", "cruz", GgGl.LIGHT, 13, .6f), streak = GgGl.batch("risco", "tira", GgGl.LIGHT, 13, .5f);
        Matrix4f one = new Matrix4f();
        double[] p = new double[3], q = new double[3];
        int turn = (int) (T * 60);
        for (Arm a : s.arms) {
            PortaPlan.Weapon w = a.w;
            if (t < w.e0 || a.st == GONE || s.buried[w.g.i]) {
                continue;
            }
            float clip = -1, lit = 1, fly = 0;
            if (t >= w.v0) {
                if (a.st != BACK) {
                    if (a.st == STUCK && s.rich > 1 && GgFx.RND.nextFloat() < .3f) {
                        s.rich--;
                        GgFx.puff(new Vec3(a.x, a.ty + .5, a.z), GgFx.rr(-3, 3), GgFx.rr(5, 12), GgFx.rr(-3, 3), GgFx.rr(1.2, 2.6), GgFx.rr(.8, 1.5), GgNet.EARTH, .5, 0);
                    } else if (a.st < STUCK) {
                        s.close[w.g.i] = Math.min(s.close[w.g.i], t + .1);
                    }
                    a.up = a.y;
                    a.wide = Math.hypot(a.x - s.plan.eye.x, a.z - s.plan.eye.z);
                    a.turned = Math.atan2(a.z - s.plan.eye.z, a.x - s.plan.eye.x);
                    a.st = BACK;
                }
                double k = (t - w.v0) / w.vd;
                if (k >= 1) {
                    a.st = GONE;
                    continue;
                }
                swirl(s, a, k, p);
                swirl(s, a, k + .012, q);
                float vx = (float) (q[0] - p[0]), vy = (float) (q[1] - p[1]), vz = (float) (q[2] - p[2]), v = Mth.sqrt(vx * vx + vy * vy + vz * vz);
                if (v > 1e-4f) {
                    aim(a, vx / v, vy / v, vz / v, Math.min(1, dt * 14));
                }
                a.x = p[0];
                a.y = p[1];
                a.z = p[2];
                lit = 1 - GgFx.smooth((k - .93) / .07);
                fly = Math.min(9, v * 9) * GgFx.smooth(k * 4);
            } else if (t < w.f) {
                a.out = w.L * w.frac * GgFx.eOut((t - w.e0) / .55, 2.4) * (t > w.f - .1 ? .82f : 1);
                a.x = w.g.p.x + a.dx * a.out;
                a.y = w.g.p.y + a.dy * a.out;
                a.z = w.g.p.z + a.dz * a.out;
                clip = 1 - a.out / w.L;
            } else if (a.st < STUCK) {
                if (a.st == OUT) {
                    a.st = FLY;
                    if (w.big) {
                        a.out = w.L * w.frac;
                    }
                    a.tx = s.plan.c.x + w.x;
                    a.tz = s.plan.c.z + w.z;
                    a.ty = ground(a.tx, s.plan.foot.y + 30, a.tz);
                    double x = a.tx - w.g.p.x, y = a.ty - w.g.p.y, z = a.tz - w.g.p.z;
                    a.far = (float) Math.sqrt(x * x + y * y + z * z);
                    a.dx = (float) x / a.far;
                    a.dy = (float) y / a.far;
                    a.dz = (float) z / a.far;
                    s.kick[w.g.i] = 1;
                    if (w.last) {
                        s.close[w.g.i] = Math.min(s.close[w.g.i], t + 1.2 + GgFx.RND.nextFloat());
                    }
                }
                float o = a.out + (float) (t - w.f) * w.speed;
                clip = 1 - o / w.L;
                fly = Math.min(o, w.trail);
                if (o >= a.far) {
                    a.st = STUCK;
                    o = a.far;
                    fly = 0;
                    clip = -1;
                    hit(s, a, w);
                }
                a.x = w.g.p.x + a.dx * o;
                a.y = w.g.p.y + a.dy * o;
                a.z = w.g.p.z + a.dz * o;
            }
            if (a.st == STUCK) {
                // it goes down with the ground dug under it
                if ((a.look + turn) % 9 == 0) {
                    a.ty = ground(a.tx, a.ty + 1, a.tz);
                }
                double y = a.ty - w.L * (w.big ? .3 : .2);
                a.y = a.y > y ? Math.max(y, a.y - 22 * dt) : a.y;
            }
            if (w.big) {
                float size = w.L / GgGl.length("a" + w.type);
                Vec3 tip = new Vec3(a.x, a.y, a.z);
                Vector3f d = new Vector3f(a.dx, a.dy, a.dz);
                Matrix4f m = GgFx.at(tip.add(-a.dx * w.L, -a.dy * w.L, -a.dz * w.L), cam).rotate(GgFx.turn(0, 1, 0, d).rotateY(w.roll)).scale(size);
                GgFx.blade(m, w.type, w.L / Math.max(.5, tip.distanceTo(cam)) > .3, clip > 0 ? clip * w.L / size : -99, 1 - left * lit, a.st == FLY ? .12f : 0, w.q);
                if (a.st == FLY) {
                    GgFx.trail(tip.add(-a.dx * w.L * .35, -a.dy * w.L * .35, -a.dz * w.L * .35), d, size, Math.min(fly * .8f, 6.5f) * size, w.q, T, cam);
                }
                continue;
            }
            float cx = (float) (a.x - cam.x), cy = (float) (a.y - cam.y), cz = (float) (a.z - cam.z);
            far.add(one, cx, cy, cz, w.L, a.dx, a.dy, a.dz, w.roll, w.type, HALF[w.type] * w.L / GgGl.length("a" + w.type), clip, lit * left);
            if (fly > .5f) {
                float b = w.L * .3f;
                streak.add(one, cx - a.dx * b, cy - a.dy * b, cz - a.dz * b, fly, a.dx, a.dy, a.dz, 1 + Math.min(.95f, w.q * .9f));
            }
        }
    }

    private static void aim(Arm a, float x, float y, float z, float k) {
        a.dx += (x - a.dx) * k;
        a.dy += (y - a.dy) * k;
        a.dz += (z - a.dz) * k;
        float l = Mth.sqrt(a.dx * a.dx + a.dy * a.dy + a.dz * a.dz) + 1e-6f;
        a.dx /= l;
        a.dy /= l;
        a.dz /= l;
    }

    // A weapon breaks the ground: the earth and the gold it throws, for as many of them as one can see.
    private static void hit(Show s, Arm a, PortaPlan.Weapon w) {
        Vec3 c = new Vec3(a.tx, a.ty + .4, a.tz);
        if (w.big) {
            float big = 1 + w.L / 3.7f * .55f;
            GgFx.dust(c, GgNet.BALL, 7, GgNet.LIGHT, 6 + big * 2, 1.1f + big * .3f, 1.2f, .5f, 0, .4f);
            GgFx.blast(c, 1.7f * big + .8f, GgNet.LUZ, GgNet.OURO, false, 0);
            return;
        }
        if (s.rich < 1) {
            return;
        }
        s.rich--;
        if (GgFx.RND.nextFloat() < .6f) {
            GgFx.puff(c, GgFx.rr(-3, 3), GgFx.rr(3, 7), GgFx.rr(-3, 3), GgFx.rr(1.6, 3.4), GgFx.rr(1, 1.9), GgFx.RND.nextFloat() < .6f ? GgNet.EARTH : GgNet.LIGHT, .5, 0);
        }
        for (int i = 0; i < 3; i++) {
            GgFx.puff(c, GgFx.rr(-7, 7), GgFx.rr(4, 13), GgFx.rr(-7, 7), GgFx.rr(.14, .3), GgFx.rr(.4, .9), GgNet.GOLDS, 1, -9);
        }
        if (GgFx.RND.nextFloat() < .28f && GgFx.BOOMS.size() < 24) {
            GgFx.BOOMS.add(new GgFx.Boom(c, GgFx.rr(2, 4.5), GgFx.clock(), .5f, null));
        }
        if (GgFx.RND.nextFloat() < .16f && GgFx.bursting() < 26) {
            GgFx.blast(c, GgFx.rr(2.5, 5.5), GgNet.LUZ, GgNet.OURO, false, 0);
        }
    }

    private static void giants(Show s, double t, float dt, float left, double T, Vec3 cam) {
        for (int i = 0; i < s.giants.size(); i++) {
            Giant g = s.giants.get(i);
            if (t < g.born || g.dis >= 1) {
                continue;
            }
            float end = (float) ((g.from.y - g.tip) / -g.d.y), out = g.L * g.frac * GgFx.eOut((t - g.born) / g.emerge, 2.4);
            if (t >= g.fire) {
                out = Math.min(end, g.L * g.frac + (float) ((t - g.fire) * g.speed));
                if (out >= end && !g.hit) {
                    g.hit = true;
                    struck(s, i, cam);
                }
            }
            g.dis = Math.max(1 - left, (float) ((t - PortaPlan.DUST - i * .05) / PortaPlan.DUST_TIME));
            Vec3 tip = g.from.add(g.d.x * out, g.d.y * out, g.d.z * out);
            float size = g.L / GgGl.length("a" + g.type), cut = out < g.L ? (g.L - out) / size : -99;
            Matrix4f m = GgFx.at(tip.add(-g.d.x * g.L, -g.d.y * g.L, -g.d.z * g.L), cam).rotate(GgFx.turn(0, 1, 0, g.d).rotateY(g.roll)).scale(size);
            // whoever stands on it is not to see everything through its glow, which is blocks thick at that size
            Vec3 back = cam.subtract(tip);
            double along = Mth.clamp(-(back.x * g.d.x + back.y * g.d.y + back.z * g.d.z), 0, g.L);
            float wide = GgFx.smooth((back.add(g.d.x * along, g.d.y * along, g.d.z * along).length() - 9) / 22);
            GgFx.blade(m, g.type, true, cut, Math.max(0, g.dis), t > g.fire && !g.hit ? .12f : 0, g.seed, wide);
            if (t > g.fire && !g.hit) {
                GgFx.trail(tip.add(-g.d.x * g.L * .35, -g.d.y * g.L * .35, -g.d.z * g.L * .35), g.d, size, 6.5f * size, g.seed, T, cam);
            }
            for (int n = 0; g.dis > 0 && n < 4; n++) {
                // the gold it goes to, from all along it
                if (GgFx.RND.nextFloat() < dt * 60) {
                    double b = GgFx.rr(.02, .9) * g.L, r = g.L * .03;
                    GgFx.puff(tip.add(-g.d.x * b + GgFx.rr(-r, r), -g.d.y * b, -g.d.z * b + GgFx.rr(-r, r)), GgFx.rr(-1.5, 1.5), GgFx.rr(1, 5), GgFx.rr(-1.5, 1.5), GgFx.rr(.4, 1.1),
                            GgFx.rr(1.2, 2.6), GgNet.GOLDS, 1, 1.2);
                }
            }
        }
        if (t > PortaPlan.SWORD_FALL + .3 && t < PortaPlan.DUST && GgFx.RND.nextFloat() < dt * 30) {
            double b = GgFx.rr(0, 6.28), r = GgFx.rr(3, 46);
            GgFx.puff(s.plan.c.add(Math.cos(b) * r, GgFx.rr(2, 60), Math.sin(b) * r), GgFx.rr(-.5, .5), GgFx.rr(.3, 1.4), GgFx.rr(-.5, .5), GgFx.rr(.12, .3), GgFx.rr(1.5, 3),
                    GgNet.GOLDS, 1, .4);
        }
    }

    private static void struck(Show s, int i, Vec3 cam) {
        Vec3 c = s.plan.c, at = i == 0 ? c : s.plan.crown.get(i - 1).spot(c);
        GgFx.BOOMS.add(new GgFx.Boom(at, i == 0 ? 30 : 14, GgFx.clock(), i == 0 ? 2 : 1.1f, null));
        if (i == 0) {
            impact(c.add(0, 6, 0), cam, 1, 2, 1);
            shake(2.6f, c, cam);
            return;
        }
        shake(1.3f, c, cam);
        if (i == s.plan.crown.size()) {
            impact(c.add(0, 10, 0), cam, 2, 1, 1);
            shake(2.4f, c, cam);
            for (int n = 0; n < 160; n++) {
                double b = GgFx.rr(0, 6.28), r = GgFx.rr(4, 44);
                GgFx.puff(c.add(Math.cos(b) * r, GgFx.rr(4, 50), Math.sin(b) * r), GgFx.rr(-4, 4), GgFx.rr(-2, 8), GgFx.rr(-4, 4), GgFx.rr(.2, .5), GgFx.rr(2, 5), GgNet.GOLDS, 1, -.6);
            }
        }
    }

    // ---------- the lightning: a broken trunk with branches, another drawing each time ----------

    private static void strike(Show s, Vec3 a, Vec3 b) {
        s.bolt.clear();
        s.boltAt = a;
        s.boltLit = 1;
        grow(s, Vec3.ZERO, b.subtract(a), .9f, 0);
        GgFx.flash(a.lerp(b, .5), 3, 1, .85f, .55f, .2f);
    }

    private static void grow(Show s, Vec3 p, Vec3 q, float w, int deep) {
        double L = p.distanceTo(q);
        int n = Math.max(4, (int) Math.round(L / 6));
        Vec3 o = p;
        for (int i = 1; i <= n && s.bolt.size() < 500; i++) {
            double k = i / (double) n, far = L / n * .75;
            Vec3 c = p.lerp(q, k);
            if (i < n) {
                c = c.add(GgFx.rr(-1, 1) * far, GgFx.rr(-.6, .6) * far, GgFx.rr(-1, 1) * far);
            }
            s.bolt.add(new float[] {(float) o.x, (float) o.y, (float) o.z, w * (float) (1 - k * .6), (float) c.x, (float) c.y, (float) c.z});
            if (deep < 2 && GgFx.RND.nextFloat() < .22f) {
                grow(s, c, c.add(q.subtract(p).scale(GgFx.rr(.15, .35))).add(GgFx.rr(-1, 1) * L * .22, GgFx.rr(-.4, .4) * L * .22, GgFx.rr(-1, 1) * L * .22), w * .5f, deep + 1);
            }
            o = c;
        }
    }

    private static void bolt(Show s, float dt, double T, Vec3 cam) {
        if (s.boltLit <= 0) {
            return;
        }
        GgGl.Batch b = GgGl.batch("raio", "tira", GgGl.LIGHT, 6, 1);
        Matrix4f one = new Matrix4f();
        float x = (float) (s.boltAt.x - cam.x), y = (float) (s.boltAt.y - cam.y), z = (float) (s.boltAt.z - cam.z), lit = s.boltLit * (.6f + .4f * (float) Math.sin(T * 90));
        for (float[] q : s.bolt) {
            b.add(one, q[0] + x, q[1] + y, q[2] + z, q[3], q[4] + x, q[5] + y, q[6] + z, lit);
        }
        s.boltLit -= dt * 3.4f;
    }

    // ---------- the light on the world ----------

    private static final float[][] WALL = {{-6, 0, 26}, {2, -46, 22}, {2, 46, 22}, {26, -84, 20}, {26, 84, 20}, {10, 0, 60}};
    private static final float[][] RING = {{0, 0, 12, 1.5f}, {26, 0, 14, .9f}, {-26, 0, 14, .9f}, {0, 26, 14, .9f}, {0, -26, 14, .9f}, {0, 0, 46, 1}};

    static void lamps(GgLamps.Sink out) {
        for (Show s : ALL.values()) {
            double t = GgFx.clock() - s.t0;
            if (s.stopAt >= 0) {
                continue;
            }
            float o = GgFx.smooth((t - 3.2) / 1.6) * (1 - GgFx.smooth((t - PortaPlan.V0) / .5)), g = GgFx.smooth((t - 14.3) / .4) * (1 - GgFx.smooth((t - PortaPlan.DUST) / 1.4));
            if (o > .01f) {
                for (float[] l : WALL) {
                    out.lamp(s.plan.w(l[0], l[1], l[2]), 1.5f * o * (t > PortaPlan.R0 ? 1.25f : 1), 88, 1, .56f, .14f);
                }
                out.lamp(s.plan.w(5, 2, s.plan.height + 4), 1.5f * o, 13, 1, .56f, .14f);
            }
            if (g > .01f) {
                for (float[] l : RING) {
                    out.lamp(s.plan.c.add(l[0], l[2], l[1]), l[3] * g, 62, 1, .56f, .14f);
                }
                Vec3 f = s.plan.w(5, 2, 0).subtract(s.plan.foot);
                out.lamp(king(s).add(f.x, 3.5, f.z), 1.7f * g, 13, 1, .56f, .14f);
            }
        }
    }
}
