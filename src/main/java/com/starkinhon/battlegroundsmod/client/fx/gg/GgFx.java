// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.GgNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Gilgamesh's kit on the screen, the game's copy of the approved preview (forja/gilgamesh-kit, v16): the portals of liquid
// gold, the 20 neon weapons, Enkidu's chains, his own bursts, the dust. The server says what appears, where and when
// (GgNet); how it opens, flies, sticks and goes to dust is played here, frame by frame, with the preview's numbers. Ea and
// the ult are in GgUlt, the Vimana in GgShip, the light on the world at night in GgLamps, the drawing itself in GgGl.
public final class GgFx {
    static final float[] NEON = {1, .47f, .03f};
    static final float[] GOLD_NEON = {1, .549f, .0314f};
    // earth, light, dark, smoke, gold, gold white, red, black, blue, emerald, ember
    private static final int[] DUST = {0x8F7A62, 0xC9BBA5, 0x5E544C, 0x4A4444, 0xFFC64A, 0xFFF0B8, 0xD8102A, 0x12060A, 0x6FB7FF, 0x38E08A, 0xD0802E};
    static final float DUST_WIDTH = .466f; // the preview's points, in blocks
    private static final int DUST_MOST = 2600;
    private static final int DETAILED = 18;
    private static final int LUZ_SMALL = 8, LUZ_ALL = 12;

    static final Random RND = new Random();
    private static final List<Gate> GATES = new ArrayList<>();
    private static final List<Arm> ARMS = new ArrayList<>();
    private static final List<Chain> CHAINS = new ArrayList<>();
    private static final List<Dust> DUSTS = new ArrayList<>();
    private static final List<Burst> BURSTS = new ArrayList<>();
    private static final List<Drop> DROPS = new ArrayList<>();
    private static final List<Petal> PETALS = new ArrayList<>();
    private static final List<Flash> FLASHES = new ArrayList<>();
    private static final List<Wave> WAVES = new ArrayList<>();
    private static final List<Mirror> MIRRORS = new ArrayList<>();
    private static final List<Task> TASKS = new ArrayList<>();
    static final List<Boom> BOOMS = new ArrayList<>();
    private static ClientLevel world;
    private static double last = -1;
    private static float partial;
    private static int impacts, petalKind;
    private static double visionEnd = -1, visionStart;

    static final class Gate {
        int id, owner, mount = -1;
        Vec3 p;
        Vector3f d;
        float size, seed, openT, closeT = .7f, kick, op, ck, t;
        double born, closeAt = 1e18;
        boolean closing;
    }

    static final class Arm {
        int id, owner, type, st, end;
        Gate g;
        Vec3 p;
        Vector3f d;
        float L, size, roll, rollV, out, t, emerge, speed = 78, frac, dis, glow, seed, stay, big = 1, blast, fl, dist, shake, fall, px, gone;
        double born;
        boolean hi;

        // still coming out of its portal
        boolean still() {
            return st == EMERGE || st == DEAD;
        }

        boolean flying() {
            return st == FLY;
        }

        Vec3 at(double along) {
            return p.add(d.x * along, d.y * along, d.z * along);
        }
    }

    private static final int EMERGE = 0, FLY = 1, STUCK = 2, DISSOLVE = 3, DEAD = 4;

    static final class Chain {
        int target, i;
        Gate gate;
        Vec3 from, last;
        float k, sag, slack, seed, y, turns, dir, rise, r;
        double start, back = 1e18;
    }

    static final class Dust {
        Vec3 p;
        Vec3 att;
        float vx, vy, vz, size, life, t, a, grow, rise, attS, sw;
        int color;
    }

    // one of the volumes or shells of a burst
    private static final class Burst {
        int kind, pal; // 0 luz, 1 brilho, 2 crown, 3 selo
        Vec3 p;
        float R, H, t, dur, seed, beam, lay, spin;
        boolean air, down, big;
    }

    private static final int B_LUZ = 0, B_BRILHO = 1, B_CROWN = 2, B_SELO = 3;

    private static final class Drop {
        Vec3 p;
        float vx, vy, vz, s, life, t, seed, ground;
        int pal;
    }

    private static final class Petal {
        Vec3 p;
        Vector3f d;
        int w, pal;
        float L, t, dur, seed, roll;
    }

    private static final class Flash {
        Vec3 p;
        float size, r, g, b, t, dur, seed;
    }

    private static final class Wave {
        Vec3 p;
        float R, t, seed;
    }

    private static final class Mirror {
        int id;
        Vec3 p;
        Vector3f d;
        float t, open, hit, hitT = -1;
        Gate g;
    }

    record Task(double at, Runnable run) {
    }

    // something that lights the world for a moment
    record Boom(Vec3 p, float R, double t0, float dur, float[] color) {
    }

    private GgFx() {
    }

    public static void register(RegisterShadersEvent event) {
        GgGl.register(event);
    }

    // ---------- time and numbers ----------

    static double clock() {
        return (ScreenFx.now() + partial) / 20.0;
    }

    static float rr(double a, double b) {
        return (float) (a + RND.nextDouble() * (b - a));
    }

    static float clamp(double v, double a, double b) {
        return (float) Math.max(a, Math.min(b, v));
    }

    static float lerp(double a, double b, double k) {
        return (float) (a + (b - a) * k);
    }

    static float eOut(double k, double p) {
        return (float) (1 - Math.pow(1 - clamp(k, 0, 1), p));
    }

    static float eIn(double k, double p) {
        return (float) Math.pow(clamp(k, 0, 1), p);
    }

    static float smooth(double k) {
        float x = clamp(k, 0, 1);
        return x * x * (3 - 2 * x);
    }

    static Quaternionf turn(float fx, float fy, float fz, Vector3f to) {
        return new Quaternionf().rotationTo(new Vector3f(fx, fy, fz), to);
    }

    // The top of whatever is at a place: for drops and dust that stop on the ground.
    private static double floor(Vec3 p) {
        BlockPos at = BlockPos.containing(p);
        BlockState s = world.getBlockState(at);
        if (s.isAir()) {
            return -1e9;
        }
        VoxelShape shape = s.getCollisionShape(world, at);
        return shape.isEmpty() ? -1e9 : at.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
    }

    static double groundY(double x, double z) {
        return world == null ? 0 : BnFx.topY(world, Mth.floor(x), Mth.floor(z));
    }

    static ClientLevel level() {
        return world;
    }

    static float partial() {
        return partial;
    }

    static void later(double seconds, Runnable run) {
        TASKS.add(new Task(clock() + seconds, run));
    }

    // ---------- what the server sends ----------

    public static void receive(int kind, int id, Vec3 pos, float[] f) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (world != level) {
            clear();
            world = level;
        }
        double t = clock();
        switch (kind) {
            case GgNet.GATES -> {
                for (int o = 0; o + GgNet.GATE <= f.length; o += GgNet.GATE) {
                    Gate g = gate(id, (int) f[o], pos.add(f[o + 1], f[o + 2], f[o + 3]), new Vector3f(f[o + 4], f[o + 5], f[o + 6]), f[o + 7], f[o + 8], f[o + 9]);
                    GATES.add(g);
                }
            }
            case GgNet.ARMS -> {
                for (int o = 0; o + GgNet.ARM <= f.length; o += GgNet.ARM) {
                    Arm a = new Arm();
                    a.id = (int) f[o];
                    a.owner = id;
                    a.g = find(id, (int) f[o + 1]);
                    a.p = pos.add(f[o + 2], f[o + 3], f[o + 4]);
                    a.d = new Vector3f(f[o + 5], f[o + 6], f[o + 7]).normalize();
                    a.type = Math.floorMod((int) f[o + 8], 20);
                    a.size = f[o + 9];
                    a.L = GgGl.length("a" + a.type) * a.size;
                    a.born = t + f[o + 10];
                    a.emerge = Math.max(.05f, f[o + 11]);
                    a.frac = f[o + 12];
                    a.glow = f[o + 13];
                    a.roll = rr(0, 6.28);
                    a.rollV = RND.nextFloat() < .35f && a.size < 3 ? rr(6, 14) : 0;
                    a.seed = RND.nextFloat();
                    ARMS.add(a);
                }
            }
            case GgNet.FIRE -> {
                for (int o = 0; o + GgNet.SHOT <= f.length; o += GgNet.SHOT) {
                    fire(id, (int) f[o], pos.add(f[o + 1], f[o + 2], f[o + 3]), f[o + 4], f[o + 5], f[o + 6], (int) f[o + 7], f[o + 8]);
                }
            }
            case GgNet.CLOSE -> {
                for (int o = 0; o + GgNet.SHUT <= f.length; o += GgNet.SHUT) {
                    Gate g = find(id, (int) f[o]);
                    if (g != null) {
                        g.closeAt = Math.min(g.closeAt, t + f[o + 1]);
                        g.closeT = f[o + 2];
                    }
                }
            }
            case GgNet.BLAST -> {
                float[] v = f;
                Runnable r = () -> blast(pos, v[0], (int) v[1], (int) v[2], v[3] > .5f, v[4]);
                if (v[5] > 0) {
                    later(v[5], r);
                } else {
                    r.run();
                }
            }
            case GgNet.DUST -> dust(pos, (int) f[0], (int) f[1], (int) f[2], f[3], f[4], f[5], f[6], f[7], f[8]);
            case GgNet.FLASH -> {
                flash(pos, f[0], f[1], f[2], f[3], f[4]);
                BnFx.shake(f[5], pos);
            }
            case GgNet.ENKIDU -> enkidu(id, pos);
            case GgNet.ENKIDU_BACK -> {
                for (Chain c : CHAINS) {
                    if (c.target == id && c.back > 1e17) {
                        c.back = t + c.i * .03;
                        c.sag = .001f;
                        c.gate.kick = .7f;
                    }
                }
            }
            case GgNet.EA_CALL -> GgUlt.call(id, pos, f[0]);
            case GgNet.EA_CUT -> GgUlt.cut(id, pos, new Vector3f(f[0], f[1], f[2]), f[3]);
            case GgNet.TEAR -> GgUlt.tear(pos, f[0], f[1], f[2]);
            case GgNet.IMPACT -> {
                GgUlt.impact((int) f[0], pos);
                com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.enuma(id, (int) f[0], pos);
            }
            case GgNet.MIRROR -> {
                Mirror m = new Mirror();
                m.id = id;
                m.p = pos;
                m.d = new Vector3f(f[0], 0, f[1]).normalize();
                m.open = f[2];
                m.g = gate(id, 9000, pos, m.d, 2.1f, 0, .3f);
                m.g.closeAt = t + f[2] + .65;
                GATES.add(m.g);
                MIRRORS.removeIf(q -> q.id == id);
                MIRRORS.add(m);
            }
            case GgNet.MIRROR_HIT -> {
                for (Mirror m : MIRRORS) {
                    if (m.id == id) {
                        m.hit = 1;
                        m.hitT = 0;
                        m.g.kick = 1;
                        Vector3f right = new Vector3f(0, 1, 0).cross(m.d);
                        for (int i = 0; i < 26; i++) {
                            float a = rr(0, 6.28), s = Mth.cos(a) * rr(3, 9);
                            puff(pos, right.x * s, Mth.sin(a) * rr(3, 9), right.z * s, rr(.12, .3), rr(.3, .7), RND.nextBoolean() ? GgNet.BLUE : GgNet.GOLD_WHITE, 1, 0);
                        }
                    }
                }
            }
            case GgNet.WAVE -> wave(pos, f[0]);
            case GgNet.VISION -> {
                visionStart = t;
                visionEnd = t + f[0];
            }
            case GgNet.CANCEL -> cancel(id);
            case GgNet.RETRACT -> {
                for (Arm a : ARMS) {
                    if (a.owner == id && a.id == (int) f[0] && a.st == EMERGE) {
                        a.gone = -f[1];
                        a.t = 0;
                    }
                }
            }
            case GgNet.PORTA -> GgPorta.open(id, pos, f);
            case GgNet.PORTA_WATCH -> GgPorta.watch(id);
            case GgNet.PORTA_TIPS -> GgPorta.tips(id, f);
            case GgNet.FEATHER -> GgShip.feather(id, (int) f[0], new Vector3f(f[1], f[2], f[3]));
            case GgNet.WRECK -> GgShip.wreck(id, pos, f);
            default -> {
            }
        }
    }

    static Gate gate(int owner, int id, Vec3 p, Vector3f d, float size, float delay, float openT) {
        Gate g = new Gate();
        g.owner = owner;
        g.id = id;
        g.p = p;
        g.d = d.normalize();
        g.size = size;
        g.seed = RND.nextFloat();
        g.openT = Math.max(.01f, openT);
        g.born = clock() + delay;
        return g;
    }

    static void add(Gate g) {
        GATES.add(g);
    }

    private static Gate find(int owner, int id) {
        for (int i = GATES.size() - 1; i >= 0; i--) {
            Gate g = GATES.get(i);
            if (g.owner == owner && g.id == id) {
                return g;
            }
        }
        return null;
    }

    private static void fire(int owner, int id, Vec3 end, float speed, float stay, float big, int how, float blast) {
        for (Arm a : ARMS) {
            if (a.owner == owner && a.id == id && a.st == EMERGE) {
                // straight from where it is coming out (a wing's portal moves with the ship)
                Vec3 to = end.subtract(a.p);
                a.dist = (float) to.length();
                if (a.dist > .01f) {
                    a.d = to.scale(1 / a.dist).toVector3f();
                }
                a.st = FLY;
                a.t = 0;
                a.speed = speed;
                a.stay = stay;
                a.big = big;
                a.end = how;
                a.blast = blast;
                if (a.g != null) {
                    a.g.kick = 1;
                    if (a.g.mount < 0) {
                        a.g.d = new Vector3f(a.d);
                    }
                }
                return;
            }
        }
    }

    private static void cancel(int owner) {
        double t = clock();
        for (Gate g : GATES) {
            if (g.owner == owner && g.closeAt > t) {
                g.closeAt = t + rr(0, .15);
                g.closeT = .4f;
            }
        }
        for (Arm a : ARMS) {
            if (a.owner == owner && a.st == EMERGE) {
                a.st = a.out > .1f ? DISSOLVE : DEAD;
                a.t = 0;
            }
        }
        GgUlt.cancel(owner);
        GgPorta.cancel(owner);
        for (Mirror m : MIRRORS) {
            if (m.id == owner) {
                m.open = Math.min(m.open, m.t);
            }
        }
    }

    // ---------- the dust ----------

    static Dust puff(Vec3 p, double vx, double vy, double vz, double size, double life, int kind, double a, double rise) {
        int k = kind == GgNet.GOLDS ? RND.nextFloat() < .55f ? GgNet.GOLD : GgNet.GOLD_WHITE : kind == GgNet.RED_BLACK ? RND.nextBoolean() ? GgNet.RED : GgNet.BLACK
                : kind == GgNet.BLUE_GOLD ? RND.nextBoolean() ? GgNet.BLUE : GgNet.GOLD_WHITE : Mth.clamp(kind, 0, DUST.length - 1);
        Dust d = new Dust();
        d.p = p;
        d.vx = (float) vx;
        d.vy = (float) vy;
        d.vz = (float) vz;
        d.size = (float) size;
        d.life = (float) Math.max(.05, life);
        d.a = (float) a;
        d.rise = (float) rise;
        d.color = DUST[k];
        d.grow = k == GgNet.GOLD || k == GgNet.GOLD_WHITE || k == GgNet.GREEN || k == GgNet.EMBER ? -.6f : 1.8f;
        if (DUSTS.size() < (FxConfig.fewDebris() ? DUST_MOST / 3 : DUST_MOST)) {
            DUSTS.add(d);
        }
        return d;
    }

    // The preview's burst (a ball of puffs), ringDust (a ring running out over the ground) and the spray of motes thrown up.
    static void dust(Vec3 at, int pattern, int n, int color, float speed, float size, float life, float a, float radius, float rise) {
        for (int i = 0; i < n; i++) {
            if (pattern == GgNet.BALL) {
                Vector3f d = new Vector3f(rr(-1, 1), rr(-.2, 1), rr(-1, 1)).normalize().mul(rr(.4, 1) * speed);
                puff(at, d.x, d.y, d.z, size * rr(.7, 1.3), life * rr(.7, 1.2), color, a, rise);
            } else if (pattern == GgNet.RING) {
                float an = i / (float) n * Mth.TWO_PI + rr(-.05, .05), c = Mth.cos(an), s = Mth.sin(an);
                puff(at.add(c * radius, .4, s * radius), c * speed, rr(.5, 2), s * speed, size * rr(.8, 1.2), life * rr(.75, 1.3), color, a, rise);
            } else {
                puff(at.add(rr(-radius, radius), rr(0, radius), rr(-radius, radius)), rr(-speed, speed), rr(speed * .27, speed * 1.18), rr(-speed, speed),
                        size * rr(.65, 1.35), life * rr(.6, 1.35), color, a, rise);
            }
        }
    }

    static void flash(Vec3 p, float size, float r, float g, float b, float dur) {
        Flash f = new Flash();
        f.p = p;
        f.size = size;
        f.r = r;
        f.g = g;
        f.b = b;
        f.dur = Math.max(.05f, dur);
        f.seed = rr(0, 20);
        FLASHES.add(f);
        BOOMS.add(new Boom(p, size * .8f, clock(), .45f, new float[] {r, g, b}));
    }

    // ---------- his bursts (45blast.js) ----------

    static void blast(Vec3 at, float R, int style, int pal, boolean air, float dur0) {
        float dur = dur0 > 0 ? dur0 : .95f + R * .09f;
        Vec3 p = air ? at : at.add(0, .1, 0);
        BOOMS.add(new Boom(p, R, clock(), dur * .9f, pal == GgNet.OURO ? null : pal == GgNet.EA ? new float[] {1, .1f, .1f} : new float[] {.3f, .6f, 1}));
        switch (style) {
            case GgNet.LUZ -> {
                luz(p, R * 1.7f, pal, air, dur, 1);
                motes(p, R, Math.round(8 + R * 3), pal);
            }
            case GgNet.LAMINAS -> {
                petals(p, R * 1.35f, pal, air, dur * 1.05f);
                luz(p, R * .75f, pal, air, dur * .55f, .25f);
                motes(p, R, Math.round(6 + R * 2), pal);
            }
            case GgNet.SELO -> {
                for (int i = 0; i < (R < 2.6f ? 2 : 3); i++) {
                    Burst b = new Burst();
                    b.kind = B_SELO;
                    b.p = p;
                    b.R = R * new float[] {1.2f, .84f, .52f}[i];
                    b.t = -i * .06f;
                    b.dur = dur * new float[] {1.15f, 1.05f, .9f}[i];
                    b.lay = i;
                    b.pal = pal;
                    b.air = air;
                    b.seed = rr(0, 9);
                    b.spin = rr(0, 6);
                    BURSTS.add(b);
                }
                luz(p, R * .7f, pal, air, dur * .6f, .35f);
                motes(p, R, Math.round(6 + R * 2), pal);
            }
            default -> {
                // the ult's scene has this blast in its own volume, with the ring of earth round it
                if (pal != GgNet.EA || R < 40 || !com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.cobre("gilgamesh.enuma")) {
                    luz(p, R * 1.45f, pal, air, dur * .75f, .8f);
                }
                crown(p, R, R * 1.15f, pal, dur * 1.05f, 0, 0, false);
                crown(p, R * .62f, R * 1.6f, pal, dur * .95f, .05f, 1, false);
                if (air) {
                    crown(p, R * .8f, R, pal, dur, 0, 0, true);
                }
                int n = Math.round(clamp(12 + R * 5, 16, 90));
                for (int i = 0; i < n; i++) {
                    float a = rr(0, Math.PI * 2), s = rr(.4, 1.3), c = Mth.cos(a), q = Mth.sin(a);
                    drop(p.add(c * R * .4, R * .25, q * R * .4), c * R * s * 1.5, rr(1.2, 3.4) * Math.sqrt(R) * 2.2 * (air && i % 2 == 1 ? -.5 : 1), q * R * s * 1.5,
                            rr(.05, .13) * (1 + R * .16f), rr(1.1, 1.9) * (1 + R * .04f), pal);
                }
                motes(p, R, Math.round(4 + R * 2), pal);
            }
        }
    }

    private static void luz(Vec3 p, float R, int pal, boolean air, float dur, float beam) {
        int small = 0, all = 0;
        for (Burst b : BURSTS) {
            if (b.kind == B_LUZ) {
                all++;
                small += b.big ? 0 : 1;
            }
        }
        Burst b = new Burst();
        b.big = R >= 11;
        // too many volumes at once: the light version, a card with the same burst drawn on it
        b.kind = all >= LUZ_ALL || !b.big && small >= LUZ_SMALL ? B_BRILHO : B_LUZ;
        b.p = p;
        b.R = R;
        b.pal = pal;
        b.air = air;
        b.dur = dur;
        b.beam = beam;
        b.seed = rr(0, 40);
        BURSTS.add(b);
    }

    private static void crown(Vec3 p, float R, float H, int pal, float dur, float delay, int lay, boolean down) {
        Burst b = new Burst();
        b.kind = B_CROWN;
        b.p = p;
        b.R = R;
        b.H = H;
        b.pal = pal;
        b.dur = dur;
        b.t = -delay;
        b.lay = lay;
        b.down = down;
        b.seed = rr(0, 30);
        BURSTS.add(b);
    }

    static void drop(Vec3 p, double vx, double vy, double vz, float s, float life, int pal) {
        if (DROPS.size() > 700) {
            DROPS.remove(0);
        }
        Drop d = new Drop();
        d.p = p;
        d.vx = (float) vx;
        d.vy = (float) vy;
        d.vz = (float) vz;
        d.s = s;
        d.life = life;
        d.pal = pal;
        d.seed = rr(0, 20);
        d.ground = -1;
        DROPS.add(d);
    }

    private static void petals(Vec3 p, float R, int pal, boolean air, float dur) {
        int n = Math.round(clamp(6 + R * 1.5, 8, 30));
        float ph = rr(0, 7);
        for (int i = 0; i < n; i++) {
            float h = air ? 1 - 2 * (i + .5f) / n : (float) Math.pow((i + .5) / n, .8) * .97f + .05f, a = i * 2.39996f + ph + rr(-.12, .12);
            float s = (float) Math.sqrt(Math.max(0, 1 - h * h));
            Petal q = new Petal();
            q.p = p;
            q.d = new Vector3f(Mth.cos(a) * s, h, Mth.sin(a) * s).normalize();
            q.w = petalKind++ * 7 % 20;
            q.L = R * rr(.62, 1);
            q.pal = pal;
            q.t = -rr(0, .07);
            q.dur = dur * rr(.8, 1.1);
            q.seed = RND.nextFloat();
            q.roll = rr(0, 6);
            PETALS.add(q);
        }
    }

    private static void motes(Vec3 p, float R, int n, int pal) {
        int c = pal == GgNet.EA ? GgNet.RED_BLACK : pal == GgNet.AZUL ? GgNet.BLUE_GOLD : GgNet.GOLDS;
        for (int i = 0; i < n; i++) {
            Vector3f d = new Vector3f(rr(-1, 1), rr(.05, 1.2), rr(-1, 1)).normalize();
            float s = R * rr(.9, 2.6);
            puff(p.add(d.x * R * .2, d.y * R * .2, d.z * R * .2), d.x * s, d.y * s, d.z * s, rr(.1, .24) * (1 + R * .03f), rr(.7, 1.7), c, 1, -5);
        }
    }

    private static void wave(Vec3 p, float R) {
        for (int i = 0; i < 2; i++) {
            Wave w = new Wave();
            w.p = p;
            w.R = i == 1 ? -R : R;
            w.t = -i * .07f;
            w.seed = rr(0, 9);
            WAVES.add(w);
        }
        BOOMS.add(new Boom(p, 7, clock(), 1, null));
        dust(p, GgNet.RING, 34, GgNet.LIGHT, 17, 2, 1.4f, .5f, 2, .4f);
        for (int i = 0; i < 26; i++) {
            float an = i / 26f * Mth.TWO_PI + rr(-.05, .05), c = Mth.cos(an), s = Mth.sin(an);
            puff(p.add(c * 1.5, .9, s * 1.5), c * 21, rr(.5, 2), s * 21, .3 * rr(.8, 1.2), rr(1, 1.8), GgNet.GOLD_WHITE, .5, .4);
            float a = rr(0, 6.28);
            drop(p.add(Mth.cos(a), .5, Mth.sin(a)), Mth.cos(a) * rr(9, 17), rr(4, 9), Mth.sin(a) * rr(9, 17), rr(.08, .2), rr(1, 1.7), GgNet.OURO);
        }
        BnFx.shake(2.2f, p);
    }

    // ---------- Enkidu ----------

    // where each portal opens round the target: [angle, distance, height, height on the body, turns, way]
    private static final float[][] LINKS = {{.4f, 7.4f, 4.2f, 1.35f, 1.3f, 1}, {1.5f, 6.2f, 6.4f, .95f, 1.6f, -1}, {2.5f, 7.8f, 2.4f, .35f, 1.4f, 1},
            {3.6f, 6.4f, 7.2f, 1.15f, 1.2f, -1}, {4.5f, 7.6f, 3.4f, .7f, 1.5f, 1}, {5.5f, 5.6f, 5.4f, 1.5f, .9f, -1}};

    private static void enkidu(int target, Vec3 foot) {
        Entity e = world.getEntity(target);
        float wide = e == null ? 1 : clamp(e.getBbWidth() / .6, .8, 4), tall = e == null ? 1 : clamp(e.getBbHeight() / 1.8, .5, 4);
        for (int i = 0; i < 7; i++) {
            Chain c = new Chain();
            c.target = target;
            c.i = i;
            c.last = foot;
            c.seed = rr(0, 9);
            c.start = clock() + .42 + i * .055;
            if (i < 6) {
                float[] q = LINKS[i];
                double far = q[1] + (wide - 1) * .6;
                c.from = foot.add(Math.cos(q[0]) * far, q[2] + (tall - 1) * 1.8, Math.sin(q[0]) * far);
                c.y = q[3] * tall;
                c.turns = q[4] * .72f;
                c.dir = q[5];
                c.rise = .1f * q[5];
                c.r = (.4f + .03f * (i % 3)) * wide;
                c.slack = 1.5f;
                c.gate = gate(target, 9100 + i, c.from, foot.add(0, 1.4, 0).subtract(c.from).toVector3f(), .95f, .18f + i * .05f, .38f);
            } else {
                c.from = foot.add(.9 * wide, .05, -.7 * wide);
                c.y = .15f;
                c.turns = 1.6f;
                c.dir = 1;
                c.r = .36f * wide;
                c.slack = .2f;
                c.gate = gate(target, 9106, c.from, new Vector3f(0, 1, 0), 1, .4f, .38f);
            }
            GATES.add(c.gate);
            CHAINS.add(c);
        }
        double t = clock();
        for (Chain c : CHAINS) {
            if (c.target == target) {
                TASKS.add(new Task(c.start, () -> c.gate.kick = 1));
                TASKS.add(new Task(t + 1, () -> c.gate.kick = 1));
            }
        }
    }

    private static void chains(double T, float dt, Vec3 cam, GgGl.Batch links, GgGl.Batch heads) {
        Vector3f dir = new Vector3f();
        Quaternionf q = new Quaternionf();
        for (int n = CHAINS.size() - 1; n >= 0; n--) {
            Chain c = CHAINS.get(n);
            Entity e = world.getEntity(c.target);
            if (e != null && !e.isRemoved()) {
                c.last = e.getPosition(partial);
            } else if (c.back > 1e17 && T > c.start) {
                c.back = T;
            }
            double t0 = c.start - .42 - c.i * .055;
            if (T >= c.back) {
                float k = clamp((T - c.back) / .5, 0, 1);
                c.k = 1 - eIn(k, 1.8);
                c.sag = .8f * k;
                if (k >= 1) {
                    c.gate.closeAt = Math.min(c.gate.closeAt, T);
                    CHAINS.remove(n);
                    continue;
                }
            } else {
                c.k = eOut((T - c.start) / .42, 1.7);
                c.sag = c.slack * (1 - eOut((T - t0 - .98) / .18, 3));
                if (T - t0 > 60) {
                    c.back = T;
                }
            }
            if (c.k <= 0) {
                continue;
            }
            Vec3 C = c.last;
            double a0 = Math.atan2(c.from.z - C.z, c.from.x - C.x);
            Vec3 E = new Vec3(C.x + Math.cos(a0) * c.r, C.y + c.y, C.z + Math.sin(a0) * c.r);
            int m = Math.round(16 * c.turns), count = 19 + m;
            Vec3[] P = new Vec3[count];
            for (int i = 0; i <= 18; i++) {
                double k = i / 18.0, s = Math.sin(k * Math.PI) * c.sag;
                P[i] = c.from.lerp(E, k).add(Math.sin(k * 9 + T * 16 + c.seed) * .1 * s, -s, Math.cos(k * 8 + T * 14 + c.seed) * .1 * s);
            }
            for (int i = 1; i <= m; i++) {
                double a = a0 + c.dir * i / 16 * Math.PI * 2;
                P[18 + i] = new Vec3(C.x + Math.cos(a) * c.r, C.y + c.y + c.rise * i / m, C.z + Math.sin(a) * c.r);
            }
            float[] D = new float[count];
            for (int i = 1; i < count; i++) {
                D[i] = D[i - 1] + (float) P[i].distanceTo(P[i - 1]);
            }
            float len = D[count - 1] * c.k, step = .235f;
            int nl = (int) (len / step), j = 1;
            Vec3 prev = P[0];
            for (int i = 0; i <= nl; i++) {
                float s = len - (nl - i) * step;
                while (j < count - 1 && D[j] < s) {
                    j++;
                }
                Vec3 at = P[j - 1].lerp(P[j], clamp((s - D[j - 1]) / Math.max(1e-5, D[j] - D[j - 1]), 0, 1));
                Vec3 way = at.subtract(prev);
                if (way.lengthSqr() < 1e-6) {
                    way = P[1].subtract(P[0]);
                }
                dir.set((float) way.x, (float) way.y, (float) way.z).normalize();
                q.rotationTo(new Vector3f(0, 1, 0), dir).rotateY((i % 2 == 1 ? Mth.HALF_PI : 0) + .12f * Mth.sin(i * .7f + c.seed));
                Matrix4f M = at(at, cam).rotate(q);
                float lit = placeLight(at);
                links.add(M, lit, 0, 0, 0, .85f, .87f, .9f, 1, 0, 0, 0, 1);
                if (i == nl) {
                    heads.add(at(at, cam).rotate(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir)).scale(.9f), -99, 0, 0, c.seed, NEON[0], NEON[1], NEON[2], 1, 0, 0, 0, 1);
                }
                prev = at;
            }
        }
    }

    static float placeLight(Vec3 p) {
        BlockPos at = BlockPos.containing(p);
        float sky = world.getBrightness(net.minecraft.world.level.LightLayer.SKY, at) / 15f * world.getSkyDarken(1);
        return clamp(Math.max(sky, world.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at) / 15f), .12, 1);
    }

    // ---------- each frame ----------

    public static boolean active() {
        return !GATES.isEmpty() || !ARMS.isEmpty() || !CHAINS.isEmpty() || !DUSTS.isEmpty() || !BURSTS.isEmpty() || !DROPS.isEmpty() || !PETALS.isEmpty()
                || !FLASHES.isEmpty() || !WAVES.isEmpty() || !MIRRORS.isEmpty() || !TASKS.isEmpty() || visionEnd > 0 || GgUlt.active() || GgPorta.active() || GgShip.active();
    }

    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != world) {
            clear();
            world = level;
        }
        if (level != null) {
            GgShip.tick(level);
        }
    }

    public static void clear() {
        GATES.clear();
        ARMS.clear();
        CHAINS.clear();
        DUSTS.clear();
        BURSTS.clear();
        DROPS.clear();
        PETALS.clear();
        FLASHES.clear();
        WAVES.clear();
        MIRRORS.clear();
        TASKS.clear();
        BOOMS.clear();
        visionEnd = -1;
        last = -1;
        GgUlt.clear();
        GgPorta.clear();
        GgShip.clear();
    }

    static Matrix4f at(Vec3 p, Vec3 cam) {
        return new Matrix4f().translation((float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z));
    }

    // how far the storm of the Enuma Elish has closed the sky, 0 to 1
    public static float storm() {
        return GgUlt.dark();
    }

    // how far the night of the Porta dos Deuses has fallen, 0 to 1
    public static float night() {
        return GgPorta.dark();
    }

    // The far ground, the clouds and the dust fade into the storm, not into the day it covers.
    public static void onFogColor(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor event) {
        fog(event, storm(), .369f, .059f, .086f);
        fog(event, night(), .051f, .039f, .063f);
    }

    private static void fog(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor event, float k, float r, float g, float b) {
        if (k > 0) {
            event.setRed(Mth.lerp(k, event.getRed(), r));
            event.setGreen(Mth.lerp(k, event.getGreen(), g));
            event.setBlue(Mth.lerp(k, event.getBlue(), b));
        }
    }

    public static void lightPass(RenderLevelStageEvent event) {
        if (active() && world != null) {
            partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            GgLamps.pass(event, GATES, ARMS, clock());
        }
    }

    public static void render(RenderLevelStageEvent event, Vec3 cam, float partialTick) {
        if (!active() || world == null || FxShaders.flat() || !GgGl.ready()) {
            last = -1;
            return;
        }
        partial = partialTick;
        double T = clock();
        float dt = last < 0 ? 0 : (float) Mth.clamp(T - last, 0, .1);
        last = T;
        for (int i = 0; i < TASKS.size(); i++) {
            Task t = TASKS.get(i);
            if (T >= t.at) {
                TASKS.remove(i--);
                t.run.run();
            }
        }
        BOOMS.removeIf(b -> T - b.t0 > b.dur);
        GgGl.begin();
        GgShip.frame(T, dt, cam);
        gates(T, dt, cam);
        arms(T, dt, cam);
        chains(T, dt, cam, GgGl.batch("metal", "link", GgGl.SOLID, 0, 0), GgGl.batch("neon", "head", GgGl.SOLID, 0, 1));
        GgUlt.frame(T, dt, cam);
        GgPorta.frame(T, dt, cam);
        bursts(dt, cam);
        small(T, dt, cam);
        vision(T, cam);
        dusts(dt, cam);
        if (!GgGl.any()) {
            return;
        }
        Matrix4f inverse = new Matrix4f(event.getProjectionMatrix()).invert();
        float time = (float) (T % 3600);
        GgGl.flush(time, false, inverse);
        if (FxConfig.get(FxConfig.BLOOM) && FxPost.beginBleachGlow()) {
            GgGl.flush(time, true, inverse);
            FxPost.endBleachGlow();
        }
    }

    private static void gates(double T, float dt, Vec3 cam) {
        GATES.removeIf(g -> g.closing && g.op <= 0);
        GgGl.Batch gate = GgGl.batch("gate", "quad", GgGl.LIGHT, 12, 1), glow = GgGl.batch("glow", "quad", GgGl.LIGHT, 10, .8f);
        // many portals together: each one glows a little less, or the sum would burn
        float gl = .62f / (1 + Math.max(0, GATES.size() - 8) * .02f);
        for (Gate g : GATES) {
            if (T < g.born) {
                continue;
            }
            g.t += dt;
            if (T >= g.closeAt) {
                g.closing = true;
            }
            if (g.closing) {
                g.ck += dt / g.closeT;
                g.op = Math.max(0, 1 - eIn(g.ck, 1.6));
            } else {
                float k = clamp(g.t / g.openT, 0, 1);
                g.op = eOut(k, 2.6) * (1 + .12f * Mth.sin(k * Mth.PI));
            }
            g.kick = Math.max(0, g.kick - dt * 1.9f);
            Quaternionf q = turn(0, 0, 1, g.d);
            if (g.op > .5f && RND.nextFloat() < dt * Math.min(5, 110f / GATES.size())) {
                float a = rr(0, 6.28), s = rr(.7, .95) * g.size;
                Vector3f v = q.transform(new Vector3f(Mth.cos(a) * s, Mth.sin(a) * s, 0));
                puff(g.p.add(v.x, v.y, v.z), v.x / g.size * .9 + g.d.x * .7, v.y / g.size * .9 + rr(.2, .7), v.z / g.size * .9 + g.d.z * .7,
                        rr(.05, .12) * Math.min(1.6, .6 + g.size * .35), rr(.7, 1.4), GgNet.GOLDS, 1, .9);
            }
            Matrix4f m = at(g.p, cam).rotate(q).scale(g.size);
            gate.add(m, g.op, g.seed, g.t, g.kick);
            glow.add(m, g.op, g.seed, g.t, g.kick, 2.5f, 0, gl, 0);
            glow.add(m, g.op, g.seed, g.t, g.kick, 2.7f, 1, gl, 0);
        }
    }

    private static void landed(Arm a, Vec3 tip) {
        a.st = STUCK;
        a.t = 0;
        a.shake = .5f;
        if (a.end == GgNet.END_QUIET) {
            return;
        }
        float big = a.big;
        impacts++;
        dust(tip.add(0, .4, 0), GgNet.BALL, 7, GgNet.LIGHT, 6 + big * 2, 1.1f + big * .3f, 1.2f, .5f, 0, .4f);
        for (int i = 0; i < 9; i++) {
            puff(tip.add(0, .4, 0), rr(-5, 5) - a.d.x * 3, rr(3, 9), rr(-5, 5) - a.d.z * 3, rr(.12, .26), rr(.5, 1), GgNet.GOLDS, 1, -9);
        }
        if (a.blast > 0 && (big > 1.4f || impacts % 3 == 0)) {
            // which burst: the ship's shots open a crown of blades, the rest the Light of the Treasure
            blast(tip, a.blast, a.owner >= 0 && world.getEntity(a.owner) instanceof com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana ? GgNet.LAMINAS : GgNet.LUZ,
                    GgNet.OURO, false, 0);
        }
        BnFx.shake(.18f + .16f * big, tip);
    }

    private static void arms(double T, float dt, Vec3 cam) {
        // the ones that take the most of the screen in detail, the others light
        List<Arm> near = new ArrayList<>();
        for (Arm a : ARMS) {
            if (T >= a.born) {
                a.px = (float) (a.L / Math.max(.5, a.at(a.out - a.L * .4).distanceTo(cam)));
                if (a.px > (a.hi ? .13f : .17f)) {
                    near.add(a);
                } else {
                    a.hi = false;
                }
            }
        }
        near.sort((x, y) -> Float.compare(y.px, x.px));
        for (int i = 0; i < near.size(); i++) {
            near.get(i).hi = i < DETAILED;
        }
        for (Arm a : ARMS) {
            if (T < a.born) {
                continue;
            }
            a.t += dt;
            if (a.st == EMERGE) {
                if (a.g != null && a.g.mount >= 0) {
                    a.p = a.g.p;
                    a.d = new Vector3f(a.g.d);
                }
                if (a.gone < 0) {
                    // back into the portal
                    a.out = a.L * a.frac * (1 - eIn(a.t / -a.gone, 1.6));
                    if (a.t >= -a.gone) {
                        a.st = DEAD;
                    }
                } else {
                    a.out = a.L * a.frac * eOut(a.t / a.emerge, 2.4);
                    a.roll += a.rollV != 0 ? dt * .25f : 0;
                    if (a.t > 40) {
                        a.st = DISSOLVE;
                        a.t = 0;
                    }
                }
            } else if (a.st == FLY) {
                a.roll += a.rollV * dt;
                float step = a.speed * dt;
                a.fl += step;
                a.out += step;
                if (a.out >= a.dist) {
                    a.out = a.dist;
                    if (a.end == GgNet.END_AIR) {
                        a.st = DISSOLVE;
                        a.t = 0;
                    } else {
                        landed(a, a.at(a.out));
                    }
                }
            } else if (a.st == STUCK) {
                a.shake = Math.max(0, a.shake - dt);
                Vec3 tip = a.at(a.out + .15);
                // the ground under it dug away: it falls
                if (world.getBlockState(BlockPos.containing(tip)).isAir() && world.getBlockState(BlockPos.containing(tip.add(0, -.4, 0))).isAir()) {
                    a.fall = Math.min(24, a.fall + 26 * dt);
                    a.p = a.p.add(0, -a.fall * dt, 0);
                } else {
                    a.fall = 0;
                }
                if (a.t > a.stay) {
                    a.st = DISSOLVE;
                    a.t = 0;
                }
            }
            if (a.st == DISSOLVE) {
                a.dis = a.t / 1.3f;
                if (RND.nextFloat() < .55f) {
                    puff(a.at(a.out - rr(.1, .9) * a.L), rr(-.4, .4), rr(.6, 2), rr(-.4, .4), rr(.1, .2) * Math.max(1, a.size * .5), rr(.7, 1.5), GgNet.GOLDS, 1, 1.6);
                }
                if (a.dis >= 1.02f) {
                    a.st = DEAD;
                }
            }
            if (a.st == DEAD) {
                continue;
            }
            float emb = a.fl > 0 && a.st >= STUCK ? .3f * a.L : 0;
            Quaternionf q = turn(0, 1, 0, a.d).rotateY(a.roll);
            if (a.shake > 0) {
                q.rotateX(Mth.sin(a.shake * 70) * .05f * a.shake * 2);
            }
            Matrix4f m = at(a.at(a.out - a.L + emb), cam).rotate(q).scale(a.size);
            float clip = (a.L - a.out) / a.size, cut = clip > 0 && emb == 0 && a.fl < a.L ? clip : -99;
            blade(m, a.type, a.hi, cut, a.dis, a.st == FLY ? .12f : a.glow, a.seed);
            if (a.st == FLY) {
                float len = Math.min(a.fl * .8f, 6.5f) * a.size;
                Vec3 p = a.at(a.out - a.L * .35);
                trail(p, a.d, a.size, len, a.seed, T, cam);
                if (RND.nextFloat() < .5f) {
                    puff(p, rr(-1, 1), rr(-1, 1), rr(-1, 1), rr(.1, .2), rr(.3, .6), GgNet.GOLD, 1, 0);
                }
            }
        }
        ARMS.removeIf(a -> a.st == DEAD);
    }

    // One of the 20 weapons and the glow round it. cut: what is still inside its portal, dis: how much went to dust.
    static void blade(Matrix4f m, int type, boolean hi, float cut, float dis, float glow, float seed) {
        blade(m, type, hi, cut, dis, glow, seed, 1);
    }

    // wide: how far its glow spreads, 0 to 1
    static void blade(Matrix4f m, int type, boolean hi, float cut, float dis, float glow, float seed, float wide) {
        GgGl.batch("neon", (hi ? "h" : "a") + type, GgGl.SOLID, 0, 1).add(m, cut, dis, glow, seed, NEON[0], NEON[1], NEON[2], 1, 0, 0, 0, 1);
        GgGl.Batch halo = GgGl.batch("halo", "a" + type, GgGl.LIGHT, 11, 0);
        halo.add(m, cut, dis, 0, seed, NEON[0], NEON[1], NEON[2], 1, .075f * wide, 0, 0, 0);
        halo.add(m, cut, dis, 0, seed, NEON[0], NEON[1], NEON[2], 1, .24f * wide, 0, 0, 0);
    }

    static void trail(Vec3 p, Vector3f d, float size, float len, float seed, double T, Vec3 cam) {
        GgGl.batch("trail", "trail", GgGl.LIGHT, 13, .8f).add(at(p, cam).rotate(turn(0, 1, 0, d)).scale(.95f * size, len, .95f * size), 1, seed, (float) (T % 100), 0,
                GOLD_NEON[0], GOLD_NEON[1], GOLD_NEON[2], 1);
    }

    static int bursting() {
        return BURSTS.size();
    }

    private static void bursts(float dt, Vec3 cam) {
        for (int i = BURSTS.size() - 1; i >= 0; i--) {
            Burst b = BURSTS.get(i);
            b.t += dt;
            float k = b.t / b.dur;
            if (k >= 1) {
                BURSTS.remove(i);
                continue;
            }
            if (k <= 0 && b.t < 0) {
                continue;
            }
            float cx = (float) (b.p.x - cam.x), cy = (float) (b.p.y - cam.y), cz = (float) (b.p.z - cam.z);
            switch (b.kind) {
                case B_LUZ -> {
                    float e = b.R * 1.22f, lo = b.air ? -e : -b.R * .06f;
                    GgGl.batch("luz", "box", GgGl.OVER, 32, 0).add(new Matrix4f().translation(cx, cy + (lo + e) / 2, cz).scale(e * 2, e - lo, e * 2), cx, cy, cz, b.R, k, b.seed,
                            b.beam, b.air ? 1 : 0, b.pal, 0, 0, 0);
                }
                case B_BRILHO -> GgGl.batch("brilho", "quad", GgGl.LIGHT, 31, 0).add(new Matrix4f(), cx, cy, cz, b.R, k, b.seed, b.beam, b.air ? 1 : 0, b.pal, 0, 0, 0);
                case B_CROWN -> {
                    Matrix4f m = new Matrix4f().translation(cx, cy, cz);
                    if (b.down) {
                        m.rotateX(Mth.PI);
                    }
                    GgGl.batch("crown", "grid", GgGl.SOLID, 0, .5f).add(m, b.R, b.H, k, b.seed, b.lay, clamp(b.R / 11, 1, 2.8), b.pal, 0);
                }
                default -> GgGl.batch("selo", b.air ? "ball" : "hemi", GgGl.LIGHT, 15, .7f).add(new Matrix4f().translation(cx, cy, cz).rotateY(b.spin)
                        .scale(b.R * (.08f + .92f * eOut(clamp(k * 1.9, 0, 1), 3)) * (1 + .06f * k)), k, b.seed, b.lay, b.air ? 1 : 0, b.t, b.pal, 0, 0);
            }
        }
    }

    private static void small(double T, float dt, Vec3 cam) {
        GgGl.Batch drops = GgGl.batch("drop", "drop", GgGl.SOLID, 0, .5f);
        for (int i = DROPS.size() - 1; i >= 0; i--) {
            Drop d = DROPS.get(i);
            d.t += dt;
            if (d.t >= d.life) {
                DROPS.remove(i);
                continue;
            }
            if (d.ground < 0) {
                d.vy -= 22 * dt;
                d.p = d.p.add(d.vx * dt, d.vy * dt, d.vz * dt);
                if (d.vy < 0) {
                    double g = floor(d.p);
                    if (d.p.y < g + d.s * .3) {
                        d.p = new Vec3(d.p.x, g + .02, d.p.z);
                        d.ground = d.t;
                        d.life = Math.min(d.life, d.t + .7f);
                    }
                }
            }
            Matrix4f m = at(d.p, cam);
            if (d.ground >= 0) {
                float f = Math.max(0, 1 - (d.t - d.ground) / Math.max(.05f, d.life - d.ground)), w = d.s * 1.9f * Mth.sqrt(f) + .001f;
                m.scale(w, d.s * .28f * f + .001f, w);
            } else {
                float f = Math.min(1, (d.life - d.t) * 4), v = Mth.sqrt(d.vx * d.vx + d.vy * d.vy + d.vz * d.vz), sp = Math.min(1.1f, v * .045f);
                if (v > .01f) {
                    m.rotate(turn(0, 1, 0, new Vector3f(d.vx / v, d.vy / v, d.vz / v)));
                }
                m.scale(d.s * f + .001f, d.s * f * (1 + sp) + .001f, d.s * f + .001f);
            }
            drops.add(m, d.seed, d.pal, 0, 0);
        }
        for (int i = PETALS.size() - 1; i >= 0; i--) {
            Petal q = PETALS.get(i);
            q.t += dt;
            if (q.t >= q.dur) {
                PETALS.remove(i);
                continue;
            }
            if (q.t < 0) {
                continue;
            }
            float k = q.t / q.dur, e = eOut(clamp(k * 2.4, 0, 1), 3.2), L = GgGl.length("a" + q.w), sc = q.L / L, far = q.L * (.1f + .3f * k) * e, w = sc * (.7f + .3f * e);
            GgGl.batch("ghost", "a" + q.w, GgGl.LIGHT, 14, .6f).add(at(q.p.add(q.d.x * far, q.d.y * far, q.d.z * far), cam).rotate(turn(0, 1, 0, q.d).rotateY(q.roll))
                    .scale(w, sc * (.12f + .88f * e), w), k, q.pal, q.seed, 0, L, 0, 0, 0);
        }
        for (int i = FLASHES.size() - 1; i >= 0; i--) {
            Flash f = FLASHES.get(i);
            f.t += dt;
            float k = f.t / f.dur;
            if (k >= 1) {
                FLASHES.remove(i);
                continue;
            }
            GgGl.batch("flash", "ball", GgGl.LIGHT, 20, 1).add(at(f.p, cam).scale(f.size * (.4f + .6f * Mth.sqrt(k))), 1 - k, f.seed, 0, 0, f.r, f.g, f.b, 1);
        }
        for (int i = WAVES.size() - 1; i >= 0; i--) {
            Wave w = WAVES.get(i);
            boolean second = w.R < 0;
            w.t += dt;
            float k = w.t / (second ? .8f : .95f);
            if (k >= 1) {
                WAVES.remove(i);
                continue;
            }
            if (k > 0) {
                float r = Math.abs(w.R) * (second ? .72f : 1) * eOut(k, 3.2);
                GgGl.batch("onda", "onda", GgGl.LIGHT, 14, .8f).add(at(w.p, cam).scale(r, r * (.62f - .16f * k), r), k, (float) (T % 100), w.seed, 0);
            }
        }
        for (int i = MIRRORS.size() - 1; i >= 0; i--) {
            Mirror m = MIRRORS.get(i);
            m.t += dt;
            if (m.t > m.open + .4f) {
                MIRRORS.remove(i);
                continue;
            }
            // out of the portal, it shudders on the hit, and goes back in
            float in = clamp((m.t - .15) / .3, 0, 1), away = clamp((m.t - m.open) / .4, 0, 1), scale = (.15f + .85f * eOut(in, 2.4)) * Math.max(.01f, 1 - eIn(away, 2));
            float out = (.1f + .4f * eOut(in, 2)) * (1 - eIn(away, 2)), wob = 0;
            if (m.t < .15f) {
                continue;
            }
            if (m.hitT >= 0) {
                m.hitT += dt;
                m.hit = Math.max(0, m.hit - dt * 1.3f);
                wob = Mth.sin(m.hitT * 26) * .05f * (float) Math.exp(-m.hitT * 5);
                out -= .35f * (float) Math.exp(-m.hitT * 7) * (1 - away);
            }
            Vec3 p = m.p.add(m.d.x * out, m.d.y * out, m.d.z * out);
            Matrix4f M = at(p, cam).rotate(turn(0, 0, 1, m.d)).rotateZ(wob).scale(scale);
            GgGl.batch("metal", "mirror", GgGl.SOLID, 0, 0).add(M, Math.max(.55f, placeLight(p)), 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 1);
            GgGl.batch("glass", "disc", GgGl.SOLID, 0, .5f).add(M, (float) (T % 100), m.hit, 0, 0);
        }
    }

    // ---------- Sha Naqba Imuru: everyone's golden silhouette, 0.8 s ahead of them ----------

    private static final float AHEAD = .8f;

    private static void vision(double T, Vec3 cam) {
        if (visionEnd < 0) {
            return;
        }
        if (T > visionEnd) {
            visionEnd = -1;
            return;
        }
        Entity me = Minecraft.getInstance().player;
        if (me == null) {
            return;
        }
        float a = smooth((T - visionStart) / .4) * (1 - smooth((T - visionEnd + .4) / .4));
        for (Entity e : world.entitiesForRendering()) {
            if (e == me || !(e instanceof net.minecraft.world.entity.LivingEntity l) || !l.isAlive() || e.distanceToSqr(me) > 48 * 48 || e.isSpectator()
                    || l instanceof net.minecraft.world.entity.decoration.ArmorStand) {
                continue;
            }
            Vec3 v = new Vec3(e.getX() - e.xOld, e.getY() - e.yOld, e.getZ() - e.zOld);
            double run = v.horizontalDistance();
            if (run < .02) {
                continue;
            }
            Vec3 now = e.getPosition(partial), to = now.add(v.x * 20 * AHEAD, e.onGround() ? 0 : v.y * 10 * AHEAD, v.z * 20 * AHEAD);
            // it stops where the body would stop
            net.minecraft.world.phys.HitResult hit = world.clip(new net.minecraft.world.level.ClipContext(now.add(0, 1, 0), to.add(0, 1, 0),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, e));
            Vec3 p = hit.getLocation().subtract(0, 1, 0);
            float yaw = (float) Math.atan2(v.x, v.z), s = e.getBbHeight() / 1.8f, w = Mth.sin((float) (T * 13) + e.getId()) * .8f;
            body(at(p, cam).rotateY(yaw).scale(s), w, (float) (T % 100), a, e.getId() * .37f);
            if (RND.nextFloat() < .3f) {
                puff(p.add(rr(-.4, .4) * s, rr(.2, 1.8) * s, rr(-.4, .4) * s), 0, .3, 0, rr(.1, .18), rr(.4, .8), GgNet.GOLD, .9 * a, .4);
            }
        }
    }

    private static void body(Matrix4f m, float w, float t, float a, float seed) {
        GgGl.Batch b = GgGl.batch("silhueta", "box", GgGl.LIGHT, 14, .5f);
        part(b, m, 0, 1.35f, .06f, .1f, 0, -.35f, .47f, .7f, .24f, t, a, seed);
        part(b, m, 0, 1.4f, .1f, 0, 0, .23f, .47f, .47f, .47f, t, a, seed + 1);
        part(b, m, -.35f, 1.35f, .06f, -w, 0, -.3f, .22f, .7f, .22f, t, a, seed + 2);
        part(b, m, .35f, 1.35f, .06f, w, 0, -.3f, .22f, .7f, .22f, t, a, seed + 3);
        part(b, m, -.12f, .7f, 0, w, 0, -.35f, .23f, .7f, .23f, t, a, seed + 4);
        part(b, m, .12f, .7f, 0, -w, 0, -.35f, .23f, .7f, .23f, t, a, seed + 5);
    }

    private static void part(GgGl.Batch b, Matrix4f m, float x, float y, float z, float rx, float ox, float oy, float sx, float sy, float sz, float t, float a, float seed) {
        b.add(new Matrix4f(m).translate(x, y, z).rotateX(rx).translate(ox, oy, 0).scale(sx, sy, sz), t, a, 0, 0, seed, seed * 1.7f, seed * .6f, 0);
    }

    private static void dusts(float dt, Vec3 cam) {
        GgGl.Batch b = GgGl.batch("dust", "quad", GgGl.LIGHT, 0, .5f);
        Matrix4f one = new Matrix4f();
        float drag = 1 - 1.6f * dt;
        for (int i = DUSTS.size() - 1; i >= 0; i--) {
            Dust d = DUSTS.get(i);
            d.t += dt;
            if (d.t > d.life) {
                DUSTS.set(i, DUSTS.get(DUSTS.size() - 1));
                DUSTS.remove(DUSTS.size() - 1);
                continue;
            }
            if (d.att != null) {
                Vec3 to = d.att.subtract(d.p);
                double L = to.length() + .01, sp = d.attS * Math.min(1, L / 2);
                to = to.scale(1 / L);
                float k = Math.min(1, dt * 4);
                d.vx += (to.x * sp - to.z * d.sw - d.vx) * k;
                d.vy += (to.y * sp - d.vy) * k;
                d.vz += (to.z * sp + to.x * d.sw - d.vz) * k;
                if (L < .4) {
                    d.t = d.life;
                }
            } else {
                d.vx *= drag;
                d.vy = d.vy * drag + d.rise * dt;
                d.vz *= drag;
            }
            d.p = d.p.add(d.vx * dt, d.vy * dt, d.vz * dt);
            float k = clamp(d.t / d.life, 0, 1), size = d.size * (1 + d.grow * eOut(k, 2)) * DUST_WIDTH;
            b.add(one, (float) (d.p.x - cam.x), (float) (d.p.y - cam.y), (float) (d.p.z - cam.z), size, (d.color >> 16 & 255) / 255f, (d.color >> 8 & 255) / 255f,
                    (d.color & 255) / 255f, d.a * Math.min(1, k * 10) * (1 - k) * (1 - k), 1, 0, 0, 0);
        }
    }

}
