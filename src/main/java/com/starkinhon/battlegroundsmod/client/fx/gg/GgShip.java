// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.GgNet;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Vimana drawn (preview src/5ea.js): the hull and the gold of its feathers in neon, twelve feathers of emerald in the
// wings that open like a fan and three in the tail, the jets, the eight portals carried under the wings; and its end: feathers
// that come off, the hull in four pieces that bounce and lie there, and all of it melting back into gold.
final class GgShip {
    // each side's feathers: sweep and lift in degrees, z and y of the root
    private static final float[][] WING = {{0, 13, .28f, .20f}, {17, 17, .02f, .24f}, {34, 21, -.26f, .27f}, {51, 25, -.54f, .29f}, {68, 29, -.80f, .30f}, {30, -16, -.2f, .02f}};
    private static final float[][] TAIL = {{0, 40}, {30, 28}, {-30, 28}};
    private static final Vec3[] CHUNK = {new Vec3(0, .5, -2.8), new Vec3(0, .5, -.5), new Vec3(0, .5, 2.1), new Vec3(0, 1.4, 4.6)};

    private static final class Bit {
        Vec3 p, v;
        Vector3f w;
        // how it was turned when it came off (the left wing's are mirrored), and how it has turned since
        Matrix4f base;
        final Quaternionf q = new Quaternionf();
        String mesh;
        boolean leaf, rest;
        float r, life, t, s = 1;
        Vec3 c = Vec3.ZERO;
    }

    private static final class Ship {
        final int id;
        Vimana e;
        Vec3 pos = Vec3.ZERO, start;
        Vector3f turn = new Vector3f(), first;
        double born, fired = -9, meltAt = -1;
        float open, dmg;
        int lost;
        boolean broken;
        final GgFx.Gate[] gates = new GgFx.Gate[8];
        final List<Bit> bits = new ArrayList<>();
        double brokenAt;

        Ship(int id) {
            this.id = id;
        }

        Matrix4f at(Vec3 cam) {
            return GgFx.at(pos, cam).rotate(Vimana.rotation(turn));
        }

        Vec3 world(double x, double y, double z) {
            Vector3f v = Vimana.rotation(turn).transform(new Vector3f((float) x, (float) y, (float) z));
            return pos.add(v.x, v.y, v.z);
        }
    }

    private static final Map<Integer, Ship> SHIPS = new HashMap<>();

    private GgShip() {
    }

    static boolean active() {
        return !SHIPS.isEmpty();
    }

    static void clear() {
        SHIPS.clear();
    }

    static void tick(ClientLevel level) {
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof Vimana v && !SHIPS.containsKey(v.getId())) {
                Ship s = new Ship(v.getId());
                s.e = v;
                s.born = GgFx.clock();
                s.start = v.position();
                SHIPS.put(v.getId(), s);
                net.minecraft.client.Minecraft.getInstance().getSoundManager().play(new Engine(v));
            }
        }
    }

    // The engine, for as long as the ship flies: it goes up with the speed, screams when thrown and dies as it melts. The
    // file is a loop (tools/sounds/gilgamesh_sounds.py, motor).
    private static final class Engine extends AbstractTickableSoundInstance {
        private final Vimana ship;
        private float level, high = 1;

        Engine(Vimana ship) {
            super(ModSounds.GILGAMESH_B_MOTOR.get(), SoundSource.PLAYERS, RandomSource.create());
            this.ship = ship;
            this.looping = true;
            this.delay = 0;
            this.volume = .01f;
            place();
        }

        private void place() {
            x = ship.getX();
            y = ship.getY();
            z = ship.getZ();
        }

        @Override
        public void tick() {
            if (ship.isRemoved()) {
                // dies away instead of stopping dead
                level *= .7f;
                volume = level;
                if (level < .01f) {
                    stop();
                }
                return;
            }
            // blocks a second: 9 slow, 20 cruising, 36 fast, 46 thrown
            float speed = (float) Math.sqrt(Mth.square(ship.getX() - x) + Mth.square(ship.getY() - y) + Mth.square(ship.getZ() - z)) * 20;
            boolean thrown = ship.state() == Vimana.THROWN, gone = ship.state() == Vimana.MELTING;
            level += ((gone ? 0 : thrown ? 1 : .55f + Math.min(.35f, speed * .01f)) - level) * .15f;
            high += (Mth.clamp((gone ? .5f : .72f + speed * .014f) + (thrown ? .25f : 0), .5f, 1.7f) - high) * .12f;
            volume = Math.max(.001f, level);
            pitch = high;
            place();
        }
    }

    // A feather comes off with the ship's speed.
    static void feather(int id, int index, Vector3f v) {
        Ship s = SHIPS.get(id);
        if (s != null && !s.broken) {
            drop(s, index, new Vec3(v), 3.2f);
        }
    }

    private static void drop(Ship s, int i, Vec3 v, float life) {
        if (i < 0 || i > 14 || (s.lost >> i & 1) != 0) {
            return;
        }
        s.lost |= 1 << i;
        Bit b = new Bit();
        b.base = new Matrix4f().rotate(Vimana.rotation(s.turn)).mul(i < 12 ? wing(i, s.open, GgFx.clock()) : tail(i - 12));
        Vector3f o = b.base.getTranslation(new Vector3f());
        b.base.setTranslation(0, 0, 0);
        b.p = s.pos.add(o.x, o.y, o.z);
        b.mesh = String.valueOf(i < 12 ? i % 6 : i == 12 ? 6 : 7);
        b.leaf = true;
        Vector3f out = Vimana.rotation(s.turn).transform(new Vector3f(i < 6 ? -1 : i < 12 ? 1 : 0, .3f, 0)).normalize().mul(GgFx.rr(4, 10));
        b.v = v.scale(GgFx.rr(.45, .8)).add(out.x + GgFx.rr(-2, 2), out.y + GgFx.rr(2, 8), out.z + GgFx.rr(-2, 2));
        b.w = new Vector3f(GgFx.rr(-4, 4), GgFx.rr(-6, 6), GgFx.rr(-4, 4));
        b.r = .12f;
        b.life = life;
        s.bits.add(b);
    }

    static void wreck(int id, Vec3 pos, float[] v) {
        Ship s = SHIPS.get(id);
        if (s == null || s.broken) {
            return;
        }
        s.pos = pos;
        Vec3 way = new Vec3(v[0], v[1], v[2]);
        for (int i = 0; i < 15; i++) {
            drop(s, i, way, 1e9f);
        }
        for (int k = 0; k < 4; k++) {
            Bit b = new Bit();
            b.base = new Matrix4f().rotate(Vimana.rotation(s.turn));
            b.p = s.world(CHUNK[k].x, CHUNK[k].y, CHUNK[k].z);
            b.c = CHUNK[k];
            b.mesh = "chunk" + k;
            b.v = way.scale(GgFx.rr(.25, .5)).add(GgFx.rr(-6, 6), GgFx.rr(9, 16), GgFx.rr(-6, 6));
            b.w = new Vector3f(GgFx.rr(-3, 3), GgFx.rr(-2, 2), GgFx.rr(-3, 3));
            b.r = .75f;
            b.life = 1e9f;
            s.bits.add(b);
        }
        s.broken = true;
        s.dmg = 1;
        s.brokenAt = GgFx.clock();
        shut(s);
    }

    private static void shut(Ship s) {
        for (int i = 0; i < 8; i++) {
            if (s.gates[i] != null) {
                s.gates[i].closeAt = Math.min(s.gates[i].closeAt, GgFx.clock());
                s.gates[i] = null;
            }
        }
    }

    // index 0-5 the left side, 6-11 the right one: the front feather comes out first
    private static Matrix4f wing(int index, float open, double T) {
        int j = index % 6;
        float side = index < 6 ? -1 : 1, o = GgFx.smooth(open * 1.5 - j * .1);
        float[] w = WING[j];
        float ry = GgFx.lerp(1.42, w[0] * Mth.DEG_TO_RAD, o);
        float rz = GgFx.lerp(.42, w[1] * Mth.DEG_TO_RAD, o) + (float) (Math.sin(T * 2.2 - j * .5) * .035 + Math.sin(T * 1.1) * .02) * o;
        return new Matrix4f().translation(side * 1.22f, w[3], w[2]).scale(side, 1, 1).rotateY(ry).rotateZ(rz).rotateX((j == 5 ? -.25f : -.52f) * o);
    }

    private static Matrix4f tail(int i) {
        float a = TAIL[i][0] * Mth.DEG_TO_RAD;
        return new Matrix4f().translation(Mth.sin(a) * .5f, .75f, -3.55f).rotateY(Mth.HALF_PI - a).rotateX(i == 0 ? Mth.HALF_PI : 0).rotateZ(TAIL[i][1] * Mth.DEG_TO_RAD);
    }

    static void frame(double T, float dt, Vec3 cam) {
        for (Iterator<Ship> it = SHIPS.values().iterator(); it.hasNext();) {
            Ship s = it.next();
            if (s.broken) {
                double t = T - s.brokenAt;
                float dis = GgFx.clamp((t - 3.1) / 1.5, 0, 1);
                bits(s, T, dt, cam, dis);
                if (t > 4.7) {
                    it.remove();
                }
                continue;
            }
            if (s.e == null || s.e.isRemoved()) {
                shut(s);
                it.remove();
                continue;
            }
            flying(s, T, dt, cam);
        }
    }

    private static void flying(Ship s, double T, float dt, Vec3 cam) {
        float partial = GgFx.partial();
        s.pos = s.e.getPosition(partial).add(0, Math.sin(T * 1.7) * .15, 0);
        s.turn = s.e.turn(partial);
        if (s.first == null) {
            s.first = new Vector3f(s.turn);
        }
        double A = T - s.born;
        s.open = GgFx.eOut((A - .35) / .8, 2.4);
        s.dmg = 1 - s.e.hp() / 100;
        // the feathers it had already lost when it came into sight
        s.lost |= s.e.lostFeathers();
        float dis = 0;
        if (s.e.state() == Vimana.MELTING) {
            s.meltAt = s.meltAt < 0 ? T : s.meltAt;
            dis = GgFx.clamp((T - s.meltAt) / 1.2, 0, 1);
            if (GgFx.RND.nextFloat() < dt * 90) {
                GgFx.puff(s.world(GgFx.rr(-4, 4), GgFx.rr(-.5, 2), GgFx.rr(-4, 5)), GgFx.rr(-.5, .5), GgFx.rr(.6, 2.4), GgFx.rr(-.5, .5), GgFx.rr(.12, .26),
                        GgFx.rr(.7, 1.4), GgNet.GOLDS, 1, 1.4);
            }
            shut(s);
        }
        Matrix4f m = s.at(cam);
        // coming out of the portal: what is still behind it isn't there yet
        float cx = 0, cy = 0, cz = 0, cw = 1;
        if (A < 1.2 && s.start != null) {
            Vector3f d = Vimana.rotation(s.first).transform(new Vector3f(0, 0, 1));
            Vec3 plane = s.start.add(d.x * 7, d.y * 7, d.z * 7);
            cx = d.x;
            cy = d.y;
            cz = d.z;
            cw = (float) -((plane.x - cam.x) * d.x + (plane.y - cam.y) * d.y + (plane.z - cam.z) * d.z);
        }
        boolean through = cw != 1 || cx != 0;
        ship("hull", m, s.dmg, dis, cx, cy, cz, cw, !through && dis == 0);
        for (int i = 0; i < 15; i++) {
            if ((s.lost >> i & 1) != 0) {
                continue;
            }
            Matrix4f q = new Matrix4f(m).mul(i < 12 ? wing(i, s.open, T) : tail(i - 12));
            if (through) {
                Vector3f o = q.getTranslation(new Vector3f());
                if (o.x * cx + o.y * cy + o.z * cz + cw < 0) {
                    continue;
                }
            }
            feather(i < 12 ? i % 6 : i == 12 ? 6 : 7, q, T, s.dmg, dis, cx, cy, cz, cw, !through && dis == 0);
        }
        boolean out = A > .6 && dis == 0;
        for (int i = 0; out && i < 4; i++) {
            float side = i < 2 ? -1 : 1;
            GgGl.batch("jet", i % 2 == 0 ? "jet0" : "jet1", GgGl.LIGHT, 13, .7f).add(new Matrix4f(m).translate(side * .72f, .12f, -3.86f)
                    .scale(1, 1, .9f + .14f * (float) Math.sin(T * 31 + i * 2) + .1f * (float) Math.sin(T * 17 + i)), (float) (T % 1000), 0, 0, 0);
        }
        Vec3 fd = s.world(0, 0, 1).subtract(s.pos);
        for (int i = 0; out && i < 2; i++) {
            if (GgFx.RND.nextFloat() < dt * 60) {
                GgFx.puff(s.world(i == 1 ? .7 : -.7, 0, -4), fd.x * -6 + GgFx.rr(-.5, .5), fd.y * -6 + GgFx.rr(-.5, .5), fd.z * -6 + GgFx.rr(-.5, .5), GgFx.rr(.25, .5),
                        GgFx.rr(.6, 1.1), GgFx.RND.nextFloat() < .6f ? GgNet.GREEN : GgNet.GOLD_WHITE, .9, 0);
            }
        }
        if (s.dmg > .3f && GgFx.RND.nextFloat() < dt * 46 * s.dmg) {
            GgFx.puff(s.world(GgFx.rr(-1, 1), .4, GgFx.rr(-3, 1)), fd.x * 2, fd.y * 2 + 1.5, fd.z * 2, GgFx.rr(.7, 1.3) * (.6 + s.dmg), GgFx.rr(.8, 1.6),
                    GgFx.RND.nextFloat() < .25f ? GgNet.EMBER : GgNet.SMOKE, .55 * s.dmg + .15, .4);
        }
        portals(s, T, dt);
        // the feathers it lost on the way
        bits(s, T, dt, cam, 0);
    }

    private static void portals(Ship s, double T, float dt) {
        boolean fire = s.e.firing();
        if (fire) {
            s.fired = T;
        }
        Vec3 aim = null;
        for (int i = 0; i < 8; i++) {
            GgFx.Gate g = s.gates[i];
            if (g == null && !fire) {
                continue;
            }
            if (g == null) {
                g = GgFx.gate(s.id, i, s.pos, new Vector3f(0, 0, 1), .84f - (i % 4) * .03f, (i % 4) * .05f, .35f);
                g.mount = i;
                g.closeT = .45f;
                g.d = Vimana.rotation(s.turn).transform(new Vector3f(0, -.3f, 1)).normalize();
                s.gates[i] = g;
                GgFx.add(g);
            }
            if (aim == null) {
                aim = aim(s);
            }
            Vec3 at = Vimana.mount(i);
            g.p = s.world(at.x, at.y, at.z);
            Vector3f to = aim.subtract(g.p).normalize().toVector3f();
            g.d = new Vector3f(g.d).lerp(to, Math.min(1, dt * 10)).normalize();
        }
        if (!fire && T - s.fired > 1.4) {
            shut(s);
        }
    }

    // Where whoever flies it aims, the same way the server finds it.
    private static Vec3 aim(Ship s) {
        Entity rider = s.e.getFirstPassenger();
        if (rider == null) {
            return s.world(0, -6, 40);
        }
        Vec3 look = rider.getViewVector(GgFx.partial());
        if (!(rider instanceof net.minecraft.world.entity.player.Player)) {
            return s.world(0, -12, 24);
        }
        Vec3 from = Vimana.camera(s.pos, look, Vimana.BACK).add(look.scale(Vimana.BACK + 3));
        return GgFx.level().clip(new net.minecraft.world.level.ClipContext(from, from.add(look.scale(110)), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.ANY, s.e)).getLocation();
    }

    private static void ship(String mesh, Matrix4f m, float dmg, float dis, float cx, float cy, float cz, float cw, boolean halo) {
        GgGl.batch("ship", mesh, GgGl.SOLID, 0, 1).add(m, dmg, dis, 0, 0, 1, .47f, .03f, 1, cx, cy, cz, cw);
        if (halo) {
            GgGl.Batch h = GgGl.batch("halo", mesh, GgGl.LIGHT, 10, 0);
            h.add(m, -99, 0, 0, .3f, 1, .47f, .03f, 1, .10f, 0, 0, 0);
            h.add(m, -99, 0, 0, .3f, 1, .47f, .03f, 1, .30f, 0, 0, 0);
        }
    }

    private static void feather(int n, Matrix4f m, double T, float dmg, float dis, float cx, float cy, float cz, float cw, boolean halo) {
        float t = (float) (T % 1000);
        GgGl.batch("leaf", "leaf" + n, GgGl.LIGHT, 12, .5f).add(m, t, dmg, dis, 0);
        if (halo) {
            GgGl.batch("leafglow", "leafg" + n, GgGl.LIGHT, 11, .4f).add(m, t, dmg, dis, 0);
        }
        ship("fea" + n, m, dmg, dis, cx, cy, cz, cw, halo);
    }

    private static void bits(Ship s, double T, float dt, Vec3 cam, float dis) {
        for (Bit b : s.bits) {
            b.t += dt;
            if (!b.rest) {
                b.v = b.v.add(0, -26 * dt, 0);
                b.p = b.p.add(b.v.scale(dt));
                float w = b.w.length();
                if (w > .01f) {
                    b.q.premul(new Quaternionf().fromAxisAngleRad(b.w.x / w, b.w.y / w, b.w.z / w, w * dt));
                }
                double y = GgFx.groundY(b.p.x, b.p.z) + b.r;
                if (b.p.y < y && b.p.y > y - 4 && b.v.y < 0) {
                    double hit = -b.v.y;
                    b.p = new Vec3(b.p.x, y, b.p.z);
                    b.v = new Vec3(b.v.x * .6, b.v.y * -.34, b.v.z * .6);
                    b.w.mul(.45f);
                    if (hit > 5) {
                        GgFx.dust(b.p, GgNet.BALL, 4, GgNet.EARTH, 3, 1.1f, 1.3f, .45f, 0, .4f);
                        if (b.r > .5f) {
                            BnFx.shake(.5f, b.p);
                        }
                    }
                    b.rest = b.v.length() < 1.6;
                }
            }
            if (GgFx.RND.nextFloat() < dt * 9) {
                GgFx.puff(b.p.add(GgFx.rr(-.8, .8), GgFx.rr(0, .6), GgFx.rr(-.8, .8)), GgFx.rr(-.4, .4), GgFx.rr(.6, 2), GgFx.rr(-.4, .4), GgFx.rr(.1, .22),
                        GgFx.rr(.7, 1.3), GgNet.GOLDS, .9, 1);
            }
            if (b.t > b.life) {
                b.s = Math.max(0, b.s - dt * 1.6f);
            }
            if (b.s <= 0 || dis >= 1) {
                continue;
            }
            Matrix4f m = GgFx.at(b.p, cam).rotate(b.q).mul(b.base).scale(b.s).translate((float) -b.c.x, (float) -b.c.y, (float) -b.c.z);
            if (b.leaf) {
                feather(Integer.parseInt(b.mesh), m, T, s.dmg, dis, 0, 0, 0, 1, false);
            } else {
                ship(b.mesh, m, s.dmg, dis, 0, 0, 0, 1, false);
            }
        }
        s.bits.removeIf(b -> b.s <= 0);
    }

    static void lamps(GgLamps.Sink out) {
        for (Ship s : SHIPS.values()) {
            if (s.broken) {
                continue;
            }
            out.lamp(s.pos.add(0, -2, 0), 1.1f, 34, 1, .56f, .14f);
            out.lamp(s.world(0, 3, 1), 2.6f, 9, 1, .56f, .14f);
            for (int k = -1; k <= 1; k += 2) {
                out.lamp(s.world(k * 3.2, -.6, -1), .45f * s.open, 24, .25f, 1, .5f);
            }
        }
    }
}
