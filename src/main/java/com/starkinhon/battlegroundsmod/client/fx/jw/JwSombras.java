// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Jinwoo's shadows as they are seen: the eight play the preview's own recordings (standing, running, each blow), the soldiers and
// mages are its little figures, six poses to a draw, and all of them melt back into his shadow when they go.
final class JwSombras {
    private static final float PX = .9375f / 16, RAD = Mth.DEG_TO_RAD;
    private static final int DOLLS = 6, LAYERS = 6;
    // how fast each of the eight ran in the preview, blocks a second
    private static final float[] SPEED = {24, 34, 23, 11.9f, 13, 20, 15, 24};
    private static final float[] PE = {5, 0, 0, 9, 0, 0, 2, 0, 0, -10, 0, -13, -8, 0, 13, -12, 0, -7, 12, 0, 7};
    private static final float[] EMERGE = {0, 0, 0, 4, 0, 0, -14, 0, 0, 4, 0, -4, 4, 0, 4, 6, 0, -2, 2, 0, 2};
    private static final float[] MPE = {3, 0, 0, 4, 0, 0, 6, 0, 0, -66, 0, -10, -6, 0, 10, 10, 0, -2, 16, 0, 2};
    private static final float[] CONJURA = {-4, 0, 0, -4, 0, 0, 8, 0, 0, -74, 0, 16, -74, 0, -16, 12, 0, -3, 20, 0, 3};
    private static final float[] LANCA = {14, 0, 0, 12, 0, 0, -12, 0, 0, -104, 0, 6, -104, 0, -6, 26, 0, -4, 8, 0, 4};
    private static final float[] GUARDA = {8, -22, 0, 8, 4, 0, -8, 18, 0, -56, 0, -14, -34, 0, 20, -26, 0, -9, 20, 0, 9};
    // each of a soldier's blows: drawn back, and struck (down, across, stab, leap)
    private static final float[][] BACK = {{-4, 26, 0, -8, 22, 0, 2, -34, 0, -168, 0, -26, -40, 0, 24, 26, 0, -6, -34, 0, 6}, {6, 44, 0, 4, 34, 0, -2, -62, 0, -88, 0, -62, -30, 0, 30, 22, 0, -8, -28, 0, 8}, {4, 38, 0, 6, 22, 0, -4, -50, 0, 28, 0, -22, -64, 0, 6, 26, 0, -6, -40, 0, 6}, {-16, 0, 0, -16, 0, 0, 10, 0, 0, -178, 0, -10, -172, 0, 12, -52, 0, -6, 22, 0, 6}},
            STRUCK = {{18, -26, 0, 22, -24, 0, -16, 34, 0, -34, 0, 34, 34, 0, 30, -44, 0, -6, 30, 0, 6},
            {10, -46, 0, 8, -36, 0, -4, 64, 0, -88, 0, 34, 30, 0, 44, -34, 0, -8, 26, 0, 8},
            {20, -30, 0, 12, -22, 0, -18, 44, 0, -104, 0, 8, 40, 0, 34, -52, 0, -4, 40, 0, 4},
            {34, 0, 0, 26, 0, 0, -36, 0, 0, -46, 0, 10, -48, 0, -10, -62, 0, -8, 30, 0, 8}};

    // the soldiers' and mages' own: struck from the front, in the stomach and from behind, and the rest of what can happen to them
    private static final float[][] HIT = {{-12, 12, 0, -22, 26, 0, -26, -14, 8, 24, 0, -40, 36, 0, 34, -24, 0, -5, 22, 0, 7}, {14, -14, 0, 34, -20, 0, 26, 10, 0, -34, 0, -8, -22, 0, 14, -34, 0, -6, 22, 0, 7},
            {10, 0, 0, -30, -6, 0, -26, 0, 0, 44, 0, -30, 46, 0, 30, -38, 0, -4, 30, 0, 5}};
    private static final float[] UP = {4, 0, 0, -12, 0, 0, -6, 0, 0, -60, 0, -12, -30, 0, 16, -40, 0, -6, 24, 0, 6}, FALL = {4, 0, 0, 6, 0, 0, 14, 0, 0, -20, 0, -58, -12, 0, 58, -34, 0, -8, 14, 0, 8},
            LAND = {20, 0, 0, 24, 0, 0, -16, 0, 0, -10, 0, -36, 20, 0, 30, -62, 0, -8, 26, 0, 8}, BEATEN = {14, 0, 0, 34, 8, 0, 34, 0, 8, -24, 0, -6, -20, 0, 6, -56, 0, -5, 46, 0, 6};

    // the eight's reactions (tools/jinwoo/reacoes)
    private static final String[] REACTIONS = {"_guarda", "_olha", "_anda", "_ronda", "_dano1", "_dano2", "_dano3", "_tonto", "_voa", "_pulo", "_queda", "_pouso", "_derrota"};
    // the ground each one covers in a second of its calm walk and of the one with its guard up (0: it glides, there are no steps to match)
    private static final float[] WALK = {2.09f, 2.48f, 1.6f, 1.91f, 0, 2.15f, 2.46f, 0}, STALK = {2.25f, 2.67f, 1.72f, 2.06f, 0, 0, 2.65f, 0};

    static final class Seen {
        final SombraEntity e;
        final JwPlay.Blend blend = new JwPlay.Blend();
        JwPlay act;
        String loop = "";
        float f, lead;
        Vec3 off = Vec3.ZERO, at = Vec3.ZERO, last;
        float speed, yaw;
        // how much of the run is in its step, and what is left of the pool it came out of
        float gait, pool;
        // ridden: how it leans, and the seat on its back from where it stands
        float roll, pitch;
        Vec3 seat;
        // soldiers and mages
        final float[] pose = EMERGE.clone();
        float ph, y, hover, orb, hot, eye, seed = JwParts.RND.nextFloat(), mt = 9;
        int move;
        boolean lit, guard;
        // what it is going through (sense): blows taken and how long since the last, thrown by one, seconds off the ground
        int hits;
        float since = 9, air, landed = 9, calm, look = JwParts.rr(4, 12);
        boolean side, thrown, struck, fell, wings;
        // how high the last recording had it, on its way to the height of this one
        float up, slip;

        Seen(SombraEntity e) {
            this.e = e;
            move = e.move();
            hits = e.hits();
            if (e.kind().named()) {
                boolean dragon = e.kind() == SombraEntity.Kind.KAISEL;
                for (String c : REACTIONS) {
                    if (!dragon || !c.equals("_ronda")) {
                        JwClip.warm(e.kind().id() + c);
                    }
                }
                if (dragon) {
                    JwClip.warm("kaisel_voodano");
                }
            }
        }
    }

    // one going back into the ground
    private static final class Melt {
        SombraEntity.Kind kind;
        Vec3 at;
        float yaw, t, seed;
        float[] pose;
        int lord;
        // beaten: how long it stays on its knees before it sinks, falling to the ground first if it was in the air
        float kneel, vy;
        double floor;
        JwPlay.Blend blend;
    }

    private static final class Orb {
        Vec3 a, b, c, p, v = Vec3.ZERO;
        float t = -.001f, dur, r, R, x, hot = 1, seed = JwParts.rr(0, 40);
        boolean burst;
        int lord;
    }

    // a trail of puddles running along the ground from one place to another
    private static final class Trail {
        Vec3 a, b;
        float t, dur;
        int i, n, lord;
    }

    private static final Map<Integer, Seen> SEEN = new HashMap<>();
    private static final List<Melt> MELTS = new ArrayList<>();
    private static final List<Orb> ORBS = new ArrayList<>();
    private static final List<Trail> TRAILS = new ArrayList<>();
    private static JwClip.Track core, flame;

    private JwSombras() {
    }

    static void receive(int kind, int id, Vec3 pos, float[] f) {
        ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        switch (kind) {
            case JwNet.CLOAK -> JwCapa.open(level, pos, f[0], f[1], f[2]);
            case JwNet.GOING -> {
                JwParts.lord = (int) f[0];
                going(level, id, pos, (int) f[0], f[1], f.length > 2 ? (int) f[2] : 0);
                JwParts.lord = -1;
            }
            case JwNet.BALL -> {
                Seen s = SEEN.get(id);
                Orb o = new Orb();
                o.lord = s != null ? s.e.lordId() : level.getEntity(id) instanceof SombraEntity e ? e.lordId() : -1;
                o.a = s != null && s.at != Vec3.ZERO && !s.e.kind().named() ? hand(s) : pos;
                o.b = pos.add(f[0], f[1], f[2]);
                Vec3 d = o.b.subtract(o.a);
                o.c = o.a.lerp(o.b, .42).add(-d.z * JwParts.rr(-.16, .16), JwParts.rr(1, 2.2), d.x * JwParts.rr(-.16, .16));
                o.p = o.a;
                o.dur = f[3];
                o.R = f[4] > 0 ? 3 : 2.1f;
                o.r = .30f;
                ORBS.add(o);
                if (s != null) {
                    s.orb = 0;
                }
                JwLamps.boom(o.a, 1.6f, .25f, JwDominio.light(o.lord));
            }
            case JwNet.SHADE -> JwVeste.receive(id, pos, f);
            case JwNet.SOUL -> JwAlma.receive(level, id, pos, f);
            default -> {
            }
        }
    }

    // how: 1 for one of the legion, that only sinks back into the shadow it stands on; 2 for one that was beaten; 3 for both
    private static void going(ClientLevel level, int id, Vec3 pos, int lord, float height, int how) {
        Seen s = SEEN.get(id);
        boolean light = (how & 1) != 0, beaten = (how & 2) != 0 && s != null;
        if (s != null && lord != id) {
            Melt m = new Melt();
            m.kind = s.e.kind();
            m.at = s.at == Vec3.ZERO ? pos : s.at;
            m.yaw = s.yaw;
            m.pose = s.pose.clone();
            m.lord = lord;
            m.seed = s.seed;
            if (beaten) {
                m.kneel = m.kind.named() ? .85f : .5f;
                m.blend = s.blend;
                m.blend.change(.06f);
                m.at = m.at.add(s.off);
                m.floor = level.clip(new net.minecraft.world.level.ClipContext(m.at.add(0, .3, 0), m.at.add(0, -40, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation().y;
            }
            if (s.act != null) {
                s.act.stop = Math.min(s.act.stop < 0 ? 1e18 : s.act.stop, JwFx.clock());
            }
            MELTS.add(m);
        }
        if (light) {
            for (int i = 0; i < 3; i++) {
                JwParts.wisp(pos.add(JwParts.rr(-.4, .4), JwParts.rr(.1, 1.6), JwParts.rr(-.4, .4)), new Vec3(JwParts.rr(-.4, .4), JwParts.rr(-1, .6), JwParts.rr(-.4, .4)), JwParts.rr(.25, .5),
                        JwParts.rr(.4, .7), .25f);
            }
            return;
        }
        float r = Mth.clamp(height * .5f, .7f, 1.9f);
        JwFx.pool(pos, r, beaten ? 3 : 2.2f, .4f, lord);
        for (int i = 0; i < 6 + height * 4; i++) {
            JwParts.wisp(pos.add(JwParts.rr(-.7, .7) * r, JwParts.rr(.1, height), JwParts.rr(-.7, .7) * r), new Vec3(JwParts.rr(-.8, .8), JwParts.rr(-1.6, .9), JwParts.rr(-.8, .8)), JwParts.rr(.35, .8),
                    JwParts.rr(.4, .8), JwParts.RND.nextFloat() < .25f ? .7f : .2f);
        }
        Entity him = level.getEntity(lord);
        if (him != null && lord != id && TRAILS.size() < 24) {
            Trail t = new Trail();
            t.a = pos;
            t.b = him.position();
            t.lord = lord;
            t.t = beaten ? -1.6f : -.85f;
            t.dur = .62f;
            t.n = (int) Mth.clamp(pos.distanceTo(t.b) / .62, 2, 60);
            TRAILS.add(t);
        }
    }

    static boolean hidden(int id) {
        return JwVeste.hidden(id);
    }

    // A shadow starts one of its recorded moves.
    static void acting(JwPlay p) {
        Seen s = SEEN.get(p.owner);
        if (s == null) {
            ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null || !(level.getEntity(p.owner) instanceof SombraEntity e)) {
                return;
            }
            SEEN.put(p.owner, s = new Seen(e));
        } else if (!s.loop.isEmpty() || s.act != null) {
            s.blend.change(.09f);
        }
        if (s.act != null && s.act.stop < 0) {
            s.act.stop = p.t0;
        }
        s.act = p;
        p.blend = s.blend;
        s.loop = "";
    }

    static void tick(ClientLevel level) {
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof SombraEntity s) {
                Seen k = SEEN.computeIfAbsent(e.getId(), i -> new Seen(s));
                k.speed += ((float) Math.hypot(e.getX() - e.xo, e.getZ() - e.zo) - k.speed) * .5f;
                if (!k.lit && s.rise() > 0) {
                    k.lit = true;
                    if (s.rising() && !s.kind().named()) {
                        float up = s.rise() / 20f;
                        if (up < 3) {
                            JwFx.pool(e.position(), .85f, 5, .3f, s.lordId());
                        }
                        JwCapa.exit(e.position(), .72f, up + .7f, 2.1f, up < 3 ? .75f : up - 1.9f, .1f, s.lordId());
                    }
                }
            }
        }
        SEEN.values().removeIf(s -> s.e.isRemoved() || level.getEntity(s.e.getId()) != s.e);
    }

    private static double struck = -99;

    // Whether a shadow's blow may flash the impact frame now: one every eight seconds at most.
    static boolean impact() {
        double T = JwFx.clock();
        if (Math.abs(T - struck) < 8) {
            return false;
        }
        struck = T;
        return true;
    }

    // Before the recordings are drawn: their crossfades move on.
    static void before(float dt) {
        SEEN.values().forEach(s -> s.blend.frame(dt));
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        float partial = JwFx.partial();
        List<Seen> men = new ArrayList<>(), mages = new ArrayList<>();
        for (Seen s : SEEN.values()) {
            SombraEntity.Kind k = s.e.kind();
            JwParts.lord = s.e.lordId();
            s.at = s.e.getPosition(partial);
            s.yaw = -Mth.rotLerp(partial, s.e.yBodyRotO, s.e.yBodyRot) * RAD;
            if (k.named()) {
                named(level, s, k, T, dt, cam);
            } else {
                troop(s, k, dt);
                JwDominio.touch(s);
                (k == SombraEntity.Kind.MAGO ? mages : men).add(s);
            }
        }
        List<Seen> none = List.of();
        for (Melt m : List.copyOf(MELTS)) {
            m.t += dt;
            if (m.kneel > 0) {
                if (m.at.y > m.floor) {
                    m.vy += 30 * dt;
                    m.at = new Vec3(m.at.x, Math.max(m.floor, m.at.y - m.vy * dt), m.at.z);
                }
                if (!m.kind.named()) {
                    toward(m.pose, m.t < .13f ? HIT[0] : BEATEN, 1 - (float) Math.exp(-dt * (m.t < .13f ? 34 : 11)));
                }
            }
            float q = Mth.clamp((m.t - m.kneel) / .95f, 0, 1);
            if (q >= 1) {
                MELTS.remove(m);
                continue;
            }
            if (m.kind.named()) {
                JwClip c = m.kneel > 0 ? JwClip.get(m.kind.id() + "_derrota") : null;
                float f = c == null ? 0 : Math.min(m.t * JwClip.FPS, c.frames - 1.01f), up = 0;
                if (c == null) {
                    c = JwClip.get(m.kind.id() + "_parado");
                } else if (c.actors.get(m.kind.name()) != null) {
                    up = c.actors.get(m.kind.name()).get(1, f);
                }
                if (c != null) {
                    if (m.blend != null) {
                        m.blend.frame(dt);
                    }
                    JwGl.Scene sc = new JwGl.Scene().at(m.at.x, m.at.y + up - 1.4 * q * q, m.at.z, m.yaw);
                    JwDominio.tint(sc, m.lord);
                    for (int i = 0; i < c.tracks.length; i++) {
                        if (!c.tracks[i].owner.isEmpty() && c.tracks[i].mat != 0 && f >= c.tracks[i].from && f < c.tracks[i].from + c.tracks[i].frames) {
                            JwPlay.track(null, level, c.tracks[i], i, sc, f - c.tracks[i].from, cam, m.blend);
                            JwGl.last.set("uX", JwCapa.smooth(q));
                            JwGl.last.set("uEy", 1 - q * q * q);
                        }
                    }
                }
            }
        }
        if (men.size() > DOLLS) {
            // nearest first, so that each group of six is near together
            men.sort(java.util.Comparator.comparingDouble(s -> s.at.distanceToSqr(cam)));
        }
        // each lord's together: they may be violet
        java.util.Set<Integer> lords = new java.util.LinkedHashSet<>();
        men.forEach(s -> lords.add(s.e.lordId()));
        mages.forEach(s -> lords.add(s.e.lordId()));
        MELTS.forEach(m -> lords.add(m.lord));
        for (int lord : lords) {
            figures(lord, lords.size() < 2 ? men : men.stream().filter(s -> s.e.lordId() == lord).toList(), melting(SombraEntity.Kind.SOLDADO, lord), false, T, cam);
            figures(lord, lords.size() < 2 ? mages : mages.stream().filter(s -> s.e.lordId() == lord).toList(), melting(SombraEntity.Kind.MAGO, lord), true, T, cam);
        }
        orbs(level, mages, T, dt, cam);
        trails(level, dt);
        JwParts.lord = -1;
        JwCapa.frame(level, dt, T);
        JwVeste.frame(level, T, dt, cam);
        JwAlma.frame(level, T, dt, cam);
    }

    private static List<Melt> melting(SombraEntity.Kind k, int lord) {
        return MELTS.stream().filter(m -> m.kind == k && m.lord == lord).toList();
    }

    // ---------- the eight ----------

    private static void named(ClientLevel level, Seen s, SombraEntity.Kind k, double T, float dt, Vec3 cam) {
        if (s.act != null) {
            JwPlay p = s.act;
            s.hits = s.e.hits();
            if (p.stop < 0 && (p.c == null ? T - p.t0 < 1 : T - p.t0 < p.body())) {
                if (p.c != null && p.c.actors.get(k.name()) != null) {
                    s.off = p.place(level, p.c.actors.get(k.name()), p.at(T)).subtract(s.at).multiply(1, 0, 1);
                }
                return;
            }
            s.act = null;
            s.pool = p.name.endsWith("_surge") ? 1 : 0;
            s.blend.change(p.name.endsWith("_surge") ? .5f : .22f);
            if (s.off.length() > 3) {
                s.off = Vec3.ZERO;
            }
        }
        if (s.e.rising()) {
            return;
        }
        s.off = s.off.scale(Math.exp(-dt * 9));
        boolean ridden = s.e.isVehicle(), air = !s.e.onGround() && (s.e.isNoGravity() || k == SombraEntity.Kind.KAISEL), run = ridden && k == SombraEntity.Kind.TANK || s.speed > (s.loop.endsWith("_corre") || walks(s.loop) ? .02f : .045f) || air;
        String loop = k.id() + (run ? "_corre" : "_parado");
        if (ridden) {
            s.hits = s.e.hits();
            s.wings = air;
        } else {
            loop = k.id() + reaction(s, run, dt);
            if (JwClip.get(loop) == null) {
                loop = k.id() + (run ? "_corre" : "_parado");
            }
            run = loop.endsWith("_corre");
        }
        boolean walk = walks(loop), once = once(loop), reacts = !run && !loop.endsWith("_parado");
        JwClip c = JwClip.get(loop);
        if (c == null) {
            return;
        }
        boolean fresh = !loop.equals(s.loop) || s.struck;
        if (fresh) {
            if (!s.loop.isEmpty()) {
                s.blend.change(loop.contains("dano") ? .05f : loop.endsWith("_voa") || loop.endsWith("_pulo") || loop.endsWith("_pouso") ? .08f : .2f);
            }
            // from one walk to the other it keeps its step
            s.f = walk && walks(s.loop) ? s.f / Math.max(1, JwClip.get(s.loop) == null ? 1 : JwClip.get(s.loop).frames - 1) * (c.frames - 1) : loop.endsWith("_pulo") ? 3 : run || walk || once ? 0 : JwParts.RND.nextInt(Math.max(1, c.frames - 2));
            s.loop = loop;
            s.struck = false;
        }
        // at a walk the steps are short and calm, not the run in slow motion
        boolean steps = run && !air && !ridden && k != SombraEntity.Kind.KAISEL;
        float pace = s.speed * 20 / SPEED[k.ordinal()], want = steps ? Mth.clamp(.30f + pace * 1.1f, .3f, 1) : 1;
        s.gait = s.gait == 0 || !steps ? want : s.gait + (want - s.gait) * Math.min(1, dt * 6);
        float was = s.f, rate = steps ? Mth.clamp(pace / s.gait, .4f, 1.3f) : ridden && k == SombraEntity.Kind.TANK ? Mth.clamp(pace * 1.25f, .45f, 1.2f) : 1;
        if (walk) {
            float ground = (loop.endsWith("_ronda") ? STALK : WALK)[k.ordinal()];
            rate = ground == 0 ? 1 : Mth.clamp(s.speed * 20 / ground, .5f, 1.8f);
        }
        s.pool = Math.max(0, s.pool - dt / 1.3f);
        if (ridden && k == SombraEntity.Kind.TANK && s.speed < .03f && Math.abs(s.f - ALL_FOURS) < 2.5f) {
            // with him on its back it waits on its four paws, breathing
            s.f += (ALL_FOURS + (float) Math.sin(T * 1.7) * 1.1f - s.f) * Math.min(1, dt * 4);
        } else {
            s.f += dt * JwClip.FPS * rate;
        }
        if (once) {
            s.f = Math.min(s.f, c.frames - 1.01f);
        } else if (reacts && s.f >= c.frames - 1) {
            // these close on their first frame
            s.f %= c.frames - 1;
            was = -1;
        } else if (s.f >= c.frames) {
            s.f %= c.frames;
            was = -1;
            if (!run) {
                s.blend.change(.35f);
            }
        }
        JwClip.Actor a = c.actors.get(k.name());
        JwClip calm = steps && s.gait < .97f ? JwClip.get(k.id() + "_parado") : null;
        float still = calm == null ? 0 : (float) (T * JwClip.FPS % calm.frames), up = a == null ? 0 : a.get(1, s.f);
        if (calm != null && calm.actors.get(k.name()) != null) {
            up = Mth.lerp(s.gait, calm.actors.get(k.name()).get(1, still), up);
        }
        if (fresh) {
            s.slip = s.up != 0 ? s.up - up : 0;
        }
        s.slip *= (float) Math.exp(-dt * 12);
        s.up = up += s.slip;
        Vec3 p = s.at.add(s.off);
        JwGl.Scene sc = new JwGl.Scene().at(p.x, p.y + up, p.z, s.yaw);
        JwDominio.tint(sc, s.e.lordId());
        Matrix4f lean = lean(s, k, ridden && air, dt);
        s.seat = null;
        float hurt = s.e.hurtTime > 0 ? s.e.hurtTime / 10f : 0;
        for (int i = 0; i < c.tracks.length; i++) {
            JwClip.Track t = c.tracks[i];
            // the pool under its feet is only of the moment it comes out (Stark 2026-12-25)
            boolean pool = t.mat == 0;
            if (pool && (s.pool <= 0 || run) || calm != null && !run(t)) {
                continue;
            }
            if (!t.owner.isEmpty() && s.f >= t.from && s.f < t.from + t.frames) {
                JwPlay.between(calm == null ? null : same(calm, c, i), still, s.gait);
                JwPlay.track(null, level, t, i, sc, s.f - t.from, cam, s.blend);
                JwPlay.between(null, 0, 1);
                if (lean != null || ridden) {
                    leant(s, JwGl.last, k, lean, sc);
                }
                if (pool) {
                    JwGl.last.set("uK", JwCapa.smooth(s.pool));
                }
                if (hurt > 0) {
                    JwGl.last.set("uHot", 1.2f * hurt);
                }
            }
        }
        for (JwClip.Wisp w : c.wisps) {
            float at = w.t * JwClip.FPS;
            if (at > was && at <= s.f && a != null) {
                boolean moving = Math.abs(a.get(2, c.frames) - a.get(2, 0)) > 1;
                Vec3 q = sc.world(w.x - (moving ? a.get(0, at) : 0), w.y - up, w.z - (moving ? a.get(2, at) : 0));
                JwParts.wisp(q, sc.turn(w.vx, w.vy, w.vz), w.s, w.life, w.hot, null, 0);
            }
        }
        JwLamps.add(p.add(0, 1.6, 0), 4, .5f, JwDominio.light(s.e.lordId()));
    }

    private static boolean walks(String loop) {
        return loop.endsWith("_anda") || loop.endsWith("_ronda");
    }

    private static boolean once(String loop) {
        return loop.contains("dano") || loop.endsWith("_olha") || loop.endsWith("_pulo") || loop.endsWith("_pouso");
    }

    // What is happening to it, from what its client knows. True when it has just been struck; blows closer than a blink are one.
    private static boolean sense(Seen s, float dt) {
        SombraEntity e = s.e;
        boolean ground = e.onGround() || e.isNoGravity() || e.isInWater() || e.isPassenger();
        double vy = e.getY() - e.yo;
        s.since += dt;
        s.landed += dt;
        boolean hit = e.hits() != s.hits && s.since > .16f;
        s.hits = e.hits();
        if (hit) {
            s.since = 0;
            s.side = !s.side;
        }
        s.air = ground ? 0 : s.air + dt;
        if (!ground && s.since < .6f && s.air > .1f && !s.wings && (vy > .1 || s.speed > .25f)) {
            s.thrown = true;
        }
        if (!ground && (vy > .12 || s.air > .2f && vy < -.25)) {
            s.fell = true;
        }
        if (ground && (s.thrown || s.fell)) {
            s.landed = 0;
            s.thrown = s.fell = false;
        }
        return hit;
    }

    // Which of its recordings one of the eight should be in when it is not attacking.
    private static String reaction(Seen s, boolean run, float dt) {
        boolean wasThrown = s.thrown;
        SombraEntity e = s.e;
        String now = s.loop.isEmpty() ? "" : s.loop.substring(s.loop.indexOf('_'));
        JwClip c = s.loop.isEmpty() ? null : JwClip.get(s.loop);
        boolean over = c == null || s.f >= c.frames - 1.1f, dragon = e.kind() == SombraEntity.Kind.KAISEL, hit = sense(s, dt);
        boolean wings = !e.onGround() && (e.isNoGravity() || dragon && !s.thrown), rose = wings && !s.wings && e.getY() - e.yo > .05;
        if (s.wings && e.onGround()) {
            s.landed = 0;
        }
        s.wings = wings;
        if (hit && !s.thrown) {
            s.struck = true;
            if (dragon && wings) {
                return "_voodano";
            }
            return e.behind() ? "_dano3" : s.side ? "_dano1" : "_dano2";
        }
        if (s.thrown) {
            return "_voa";
        }
        // one that runs on shakes the blow off sooner
        if (now.startsWith("_dano") && !over && (s.since < .26f || s.speed < .1f || e.dazed())) {
            return now;
        }
        if (s.landed < .5f && (wasThrown || s.speed < .12f) && (s.landed == 0 || now.equals("_pouso") && !over)) {
            return "_pouso";
        }
        if (e.dazed() && !(dragon && wings)) {
            return "_tonto";
        }
        if (wings) {
            // off the ground with a beat of the wings; Kaisel holds them open on the way down
            boolean down = dragon && !e.isNoGravity() && e.getY() - e.yo < (now.equals("_queda") ? -.05 : -.2);
            return !over && (now.equals("_voodano") || now.equals("_pulo")) ? now : rose ? "_pulo" : down ? "_queda" : "_corre";
        }
        if (s.fell) {
            return e.getY() - e.yo > 0 && !now.equals("_queda") || now.equals("_pulo") && !over ? "_pulo" : "_queda";
        }
        if (run) {
            s.calm = 0;
            return s.speed < (walks(now) ? .28f : .24f) ? e.isAggressive() && !dragon ? "_ronda" : "_anda" : "_corre";
        }
        if (e.isAggressive()) {
            s.calm = 0;
            return "_guarda";
        }
        s.calm += dt;
        if (now.equals("_olha") && !over) {
            return now;
        }
        if (s.calm > s.look) {
            s.look = s.calm + JwParts.rr(9, 20);
            return "_olha";
        }
        return "_parado";
    }

    private static final float ALL_FOURS = 37;

    // Flying with him on its back: into the turn, nose up or down with the way it goes.
    private static Matrix4f lean(Seen s, SombraEntity.Kind k, boolean fly, float dt) {
        if (k != SombraEntity.Kind.KAISEL) {
            return null;
        }
        float q = Math.min(1, dt * 4), yaw = Mth.wrapDegrees(s.e.getYRot() - s.e.yRotO);
        double up = s.e.getY() - s.e.yo, flat = Math.hypot(s.e.getX() - s.e.xo, s.e.getZ() - s.e.zo);
        s.roll += ((fly ? Mth.clamp(yaw * .11f, -.75f, .75f) : 0) - s.roll) * q;
        s.pitch += ((fly ? Mth.clamp((float) Math.atan2(up, Math.max(.5, flat)) * -.75f + (float) flat * .10f, -.75f, .8f) : 0) - s.pitch) * q;
        return Math.abs(s.roll) + Math.abs(s.pitch) < .002f ? null : new Matrix4f().translation(0, 3.4f, 0).rotateX(s.pitch).rotateZ(s.roll).translate(0, -3.4f, 0);
    }

    private static void leant(Seen s, JwGl.Draw d, SombraEntity.Kind k, Matrix4f lean, JwGl.Scene sc) {
        int at = d.mat.slot("uB");
        if (at < 0 || d.values[at] == null) {
            if (lean != null) {
                lean.mul(d.model, d.model);
            }
            return;
        }
        float[] v = d.values[at];
        Matrix4f m = new Matrix4f();
        for (int i = 0; lean != null && i + 15 < v.length; i += 16) {
            lean.mul(m.set(v, i), m).get(v, i);
        }
        if (s.seat == null) {
            // the bone of its chest carries the saddle's place (the third of Kaisel's, the second of Tank's)
            Vector3f p = m.set(v, k == SombraEntity.Kind.KAISEL ? 32 : 16).transformPosition(k == SombraEntity.Kind.KAISEL ? new Vector3f(0, 7.02f, -.15f) : new Vector3f(0, 5.6f, -1.1f));
            s.seat = sc.world(p.x, p.y, p.z).subtract(s.at);
        }
    }

    static void seat(net.minecraft.world.entity.LivingEntity rider, com.mojang.blaze3d.vertex.PoseStack pose, float partial) {
        Seen s = rider.getVehicle() == null ? null : SEEN.get(rider.getVehicle().getId());
        if (s == null || s.seat == null) {
            return;
        }
        Vec3 d = s.e.getPosition(partial).add(s.seat).add(0, -.62, 0).subtract(rider.getPosition(partial));
        if (d.lengthSqr() > 36) {
            return;
        }
        pose.translate(d.x, d.y, d.z);
        if (s.roll != 0 || s.pitch != 0) {
            pose.translate(0, .62, 0);
            pose.mulPose(new org.joml.Quaternionf().rotationY(s.yaw).rotateX(s.pitch).rotateZ(s.roll).rotateY(-s.yaw));
            pose.translate(0, -.62, 0);
        }
    }

    // A part of the body: what flies off the feet of one that really runs is not.
    private static boolean run(JwClip.Track t) {
        return t.mat == 6 || t.mat == 17 || java.util.Arrays.stream(t.groups).anyMatch(g -> g.what == JwClip.MATS);
    }

    // The same mesh in another recording of the same shadow.
    private static JwClip.Track same(JwClip in, JwClip of, int i) {
        int nth = 0;
        for (int k = 0; k < i; k++) {
            nth += of.tracks[k].mat == of.tracks[i].mat && of.tracks[k].geo == of.tracks[i].geo && of.tracks[k].frames > 3 ? 1 : 0;
        }
        for (JwClip.Track t : in.tracks) {
            if (t.mat == of.tracks[i].mat && t.geo == of.tracks[i].geo && nth-- == 0) {
                return t;
            }
        }
        return null;
    }

    // ---------- soldiers and mages ----------

    private static void toward(float[] pose, float[] to, float k) {
        for (int i = 0; i < 21; i++) {
            pose[i] += (to[i] - pose[i]) * k;
        }
    }

    private static float hit(float x) {
        x = Mth.clamp(x, 0, 1);
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    private static void troop(Seen s, SombraEntity.Kind k, float dt) {
        boolean mage = k == SombraEntity.Kind.MAGO;
        SombraEntity e = s.e;
        float t = (e.tickCount + JwFx.partial()) / 20;
        float rise = e.rise() / 20f;
        s.y = 0;
        s.eye = 1;
        s.hot = Math.max(0, s.hot - dt * 1.4f);
        if (e.hurtTime > 0) {
            s.hot = Math.max(s.hot, .9f * e.hurtTime / 10);
        }
        if (t < rise && rise > 3) {
            // out of his domain: only the head, then every eye at once, then all of them on their feet
            float o = t - rise + 2.65f, u = t - rise + 1.9f;
            s.y = Mth.lerp(JwCapa.smooth(t / 1.5f), -2.3f, -1.26f) + 1.26f * JwCapa.smooth(u / 1.9f);
            s.eye = o < 0 ? 0 : o < .12f ? 1.9f * o / .12f : Mth.lerp(Mth.clamp((o - .12f) / .8f, 0, 1), 1.9f, 1);
            s.hot = Math.max(s.hot, o < 0 ? 0 : Mth.clamp(1 - o, 0, 1));
            toward(s.pose, u < .2f ? EMERGE : mage ? MPE : PE, 1 - (float) Math.exp(-dt * 4));
            return;
        }
        if (t < rise) {
            float q = t / rise;
            s.y = -2.1f + .82f * JwCapa.smooth(q / .42f) + 1.28f * JwCapa.smooth((q - .36f) / .64f);
            s.eye = t < .95f ? 0 : t < 1.1f ? 1.7f * hit((t - .95f) / .15f) : Mth.lerp(Mth.clamp((t - 1.1f) / .6f, 0, 1), 1.7f, 1);
            toward(s.pose, t < 1.2f ? EMERGE : mage ? MPE : PE, 1 - (float) Math.exp(-dt * 4));
            if (JwParts.RND.nextFloat() < .2f * dt * 60) {
                JwParts.wisp(s.at.add(JwParts.rr(-.4, .4), .05, JwParts.rr(-.4, .4)), new Vec3(JwParts.rr(-.3, .3), JwParts.rr(.3, .9), JwParts.rr(-.3, .3)), JwParts.rr(.18, .36), JwParts.rr(.5, .9), .3f);
            }
            return;
        }
        if (mage) {
            s.hover = Math.min(1, s.hover + dt * 1.4f);
        }
        if (e.move() != s.move) {
            s.move = e.move();
            s.mt = 0;
        }
        s.mt += dt;
        int m = s.move & 7;
        sense(s, dt);
        if (s.thrown) {
            float a = Mth.sin(s.air * 13 + s.seed * 6) * 16, b = Mth.sin(s.air * 13 + s.seed * 6 + 2) * 16;
            toward(s.pose, new float[] {-36, 10, 0, -14, 10, 0, 12, 0, 0, -50 + a, 0, -46, -36 + b, 0, 52, -50 + b, 0, -8, -14 + a, 0, 8}, 1 - (float) Math.exp(-dt * 22));
            return;
        }
        if (s.since < .24f) {
            toward(s.pose, HIT[e.behind() ? 2 : s.side ? 0 : 1], 1 - (float) Math.exp(-dt * 38));
            return;
        }
        if (e.dazed()) {
            float w = t * 1.9f + s.seed * 20, a = Mth.sin(w), b = Mth.sin(w - .7f);
            toward(s.pose, new float[] {10, 5 * a, 5 * a, 24 + 4 * b, 6 * a, 6 * b, 26 + 5 * b, 8 * b, 9 * b, -14 + 8 * b, 0, -6, -10 - 8 * b, 0, 6, -14, 0, -6 - 5 * a, 8, 0, 6 - 5 * a}, 1 - (float) Math.exp(-dt * 9));
            return;
        }
        if (m == SombraEntity.CAST && s.mt < 1.2f) {
            s.orb = s.mt < .56f ? Mth.lerp(JwCapa.smooth(s.mt / .56f), .10f, .30f) : s.mt < .9f ? 0 : .1f * (s.mt - .9f) / .3f;
            s.hot = Math.max(s.hot, s.mt < .56f ? .4f * s.mt / .56f : 0);
            toward(s.pose, s.mt < .47f ? CONJURA : s.mt < .95f ? LANCA : MPE, 1 - (float) Math.exp(-dt * (s.mt < .47f ? 11 : s.mt < .95f ? 34 : 7)));
            if (s.mt < .56f && JwParts.RND.nextFloat() < .5f * dt * 60) {
                Vec3 v = new Vec3(JwParts.rr(-1, 1), JwParts.rr(-1, 1), JwParts.rr(-1, 1)).normalize();
                JwParts.wisp(hand(s).add(v.scale(.9)), v.scale(-2.2), JwParts.rr(.08, .16), .38f, .9f);
            }
            return;
        }
        s.orb = mage ? .1f : 0;
        if (m >= SombraEntity.DOWN && m <= SombraEntity.LEAP) {
            float back = m == SombraEntity.LEAP ? .28f : .12f, end = m == SombraEntity.LEAP ? .75f : .42f;
            if (s.mt < end) {
                toward(s.pose, s.mt < back ? BACK[m - 1] : STRUCK[m - 1], 1 - (float) Math.exp(-dt * (s.mt < back ? 26 : 40)));
                if (s.mt >= back) {
                    s.hot = Math.max(s.hot, .5f);
                }
                return;
            }
        }
        if (!mage && s.fell) {
            boolean up = e.getY() - e.yo > 0;
            toward(s.pose, up ? UP : FALL, 1 - (float) Math.exp(-dt * (up ? 26 : 12)));
            return;
        }
        if (!mage && s.landed < .22f && s.speed < .12f) {
            toward(s.pose, LAND, 1 - (float) Math.exp(-dt * 36));
            s.y = -.2f * JwCapa.smooth(s.landed / .06f) * JwCapa.smooth((.22f - s.landed) / .1f);
            return;
        }
        if (mage) {
            toward(s.pose, MPE, 1 - (float) Math.exp(-dt * 8));
            return;
        }
        if (s.speed > .03f && s.speed < .2f && !e.isAggressive()) {
            // following him at a walk: upright, long calm steps
            s.ph += s.speed * 20 * dt * 2.1f;
            float n = Mth.sin(s.ph), g = Mth.clamp(s.speed * 20 / 3, .5f, 1);
            toward(s.pose, new float[] {4, -5 * n, 0, 4, 9 * n, 0, -3, -4 * n, 0, 4 + 24 * n * g, 0, -9, 4 - 24 * n * g, 0, 9, 32 * n * g, 0, -3, -32 * n * g, 0, 3}, 1 - (float) Math.exp(-dt * 14));
            s.y = -.04f * Math.abs(n) * g;
        } else if (s.speed > .06f) {
            s.ph += s.speed * 20 * dt * 1.55f;
            float n = Mth.sin(s.ph), g = Mth.clamp(s.speed * 20 / 9, .4f, 1);
            float[] run = {26 * g, 0, 0, 10 * g, -9 * n, 0, -26 * g, 9 * n, 0, 52 * g + 12 * n, 0, -34 * g, -62 * n * g, 0, 12, 66 * n * g, 0, -3, -66 * n * g, 0, 3};
            toward(s.pose, run, 1 - (float) Math.exp(-dt * 18));
            s.y = Math.abs(Mth.cos(s.ph)) * .10f * g;
        } else {
            boolean guard = s.guard || s.e.isAggressive();
            float[] still = (guard ? GUARDA : PE).clone();
            if (guard) {
                // its weight goes from one foot to the other
                float w = Mth.sin(t * 3.1f + s.seed * 20);
                still[3] += 3 * w;
                still[4] += 5 * w;
                still[9] += 6 * w;
                still[12] -= 6 * w;
            } else {
                // now and then one looks aside
                int beat = (int) (t / 2.6f + s.seed * 40) * 7919 + (int) (s.seed * 1000), way = Math.floorMod(beat, 5);
                still[7] = way == 1 ? 34 : way == 3 ? -34 : 0;
                still[4] = still[7] * .25f;
            }
            toward(s.pose, still, 1 - (float) Math.exp(-dt * (guard ? 8 : 5)));
        }
    }

    static Matrix4f joint(Matrix4f up, float x, float y, float a, float b, float c) {
        return new Matrix4f(up).translate(x * PX, y * PX, 0).rotateXYZ(a * RAD, b * RAD, c * RAD);
    }

    // The six bones of a figure standing at the origin, breathing.
    static Matrix4f[] bones(float[] p, double T, float seed) {
        double f = T * 1.7 + seed * 20;
        float br = (float) Math.sin(f), lo = (float) Math.sin(f * .37) * 5;
        Matrix4f hip = joint(new Matrix4f(), 0, 12, p[0], p[1], p[2]), torso = joint(hip, 0, 0, p[3] + br * 1.5f, p[4], p[5]);
        return new Matrix4f[] {torso, joint(torso, 0, 12, p[6] - br, p[7] + lo, p[8]), joint(torso, -6, 10, p[9], p[10], p[11] - br * 1.2f), joint(torso, 6, 10, p[12], p[13], p[14] + br * 1.2f),
                joint(hip, -2, 0, p[15], p[16], p[17]), joint(hip, 2, 0, p[18], p[19], p[20])};
    }

    private static float hover(Seen s) {
        return s.hover * (.42f + .07f * Mth.sin((float) (JwFx.clock() % 3600) * 1.5f + s.seed * 9));
    }

    // Where a mage's ball burns: over the right hand, or between both while it casts.
    private static Vec3 hand(Seen s) {
        Matrix4f[] b = bones(s.pose, JwFx.clock() % 3600, s.seed);
        Vector3f r = b[2].transformPosition(new Vector3f(0, -10.6f * PX, 0)), l = b[3].transformPosition(new Vector3f(0, -10.6f * PX, 0));
        float j = JwCapa.smooth((1 - r.distance(l)) / .5f);
        Vector3f o = r.add(0, .17f + s.orb * .8f, 0, new Vector3f()).lerp(new Vector3f(r).add(l).mul(.5f).add(0, 0, .16f), j);
        return new JwGl.Scene().at(s.at.x, s.at.y + s.y + hover(s), s.at.z, s.yaw).world(o.x, o.y, o.z);
    }

    private static void figures(int lord, List<Seen> live, List<Melt> gone, boolean mage, double T, Vec3 cam) {
        int all = live.size() + gone.size();
        for (int at = 0; at < all; at += DOLLS) {
            int n = Math.min(DOLLS, all - at);
            float[] pm = new float[DOLLS * 6 * 16], I = new float[n * 4], K = new float[n * 4], S = new float[n * 2];
            double far = 0;
            for (int i = 0; i < n; i++) {
                Seen s = at + i < live.size() ? live.get(at + i) : null;
                Melt m = s == null ? gone.get(at + i - live.size()) : null;
                float q = m == null ? 0 : Mth.clamp((m.t - m.kneel) / .85f, 0, 1);
                Vec3 p = s != null ? s.at.add(0, s.y + (mage ? hover(s) : 0), 0) : m.at.add(0, -2.4 * Math.pow(q, 1.8) - (m.kneel > 0 ? .34 * JwCapa.smooth((m.t - .1f) / .3f) : 0), 0);
                put(pm, i, bones(s != null ? s.pose : m.pose, T % 3600, s != null ? s.seed : m.seed));
                I[i * 4] = (float) (p.x - JwGl.WORLD.x);
                I[i * 4 + 1] = (float) (p.y - JwGl.WORLD.y);
                I[i * 4 + 2] = (float) (p.z - JwGl.WORLD.z);
                I[i * 4 + 3] = s != null ? s.yaw : m.yaw;
                K[i * 4] = i;
                K[i * 4 + 1] = s != null ? s.seed : m.seed;
                K[i * 4 + 2] = s != null ? s.eye : 1 - q * q * q * q;
                K[i * 4 + 3] = s != null ? s.hot : 0;
                S[i * 2] = .97f + .08f * (s != null ? s.seed : m.seed);
                S[i * 2 + 1] = 0;
                far += p.distanceTo(cam) / n;
            }
            batch(JwDominio.scene(lord), mage ? "mago" : "soldado", pm, I, K, S, n, (float) far, null);
        }
    }

    static void put(float[] pm, int doll, Matrix4f[] b) {
        for (int j = 0; j < 6; j++) {
            b[j].get(pm, (doll * 6 + j) * 16);
        }
    }

    // One draw of up to six figures: body, smoke, eyes and sword. skin: {texture, dark, light, where it splits, thin arms} of somebody else's, or null.
    static void batch(JwGl.Scene in, String who, float[] pm, float[] I, float[] K, float[] S, int n, float far, float[] skin) {
        for (String part : skin != null ? new String[] {"_corpo", "_fumo", "_olho"} : who.equals("mago") ? new String[] {"_corpo", "_fumo", "_olho"} : new String[] {"_corpo", "_fumo", "_olho", "_espada"}) {
            boolean smoke = part.equals("_fumo");
            if (smoke && far > 70) {
                continue;
            }
            JwGl.Draw d = JwGl.add(skin == null || !part.equals("_corpo") ? who + part : skin[4] > 0 ? "alma_fina_corpo" : "alma_corpo", in);
            d.set("uPM", pm);
            d.far = far;
            d.lod = far < 26 ? 0 : far < 60 ? 1 : 2;
            if (skin != null) {
                d.set("tT", skin[0]);
                d.set("uLo", skin[1]);
                d.set("uHi", skin[2]);
                d.set("uLimpa", skin[3]);
            }
            d.live = new float[d.geo.attrs.length][];
            int L = smoke ? LAYERS : 1;
            for (int a = 0; a < d.geo.attrs.length; a++) {
                switch (d.geo.attrs[a].name) {
                    case "aI" -> d.live[a] = many(I, 4, n, L);
                    case "aK" -> d.live[a] = many(K, 4, n, L);
                    case "aH" -> d.live[a] = many(S, 2, n, L);
                    case "aL" -> {
                        float[] l = d.live[a] = new float[n * L];
                        for (int i = 0; i < l.length; i++) {
                            l[i] = (i % L + 1) / (float) L;
                        }
                    }
                    default -> {
                    }
                }
            }
            d.count = n * L;
        }
    }

    private static float[] many(float[] a, int w, int n, int times) {
        if (times == 1) {
            return a;
        }
        float[] o = new float[n * times * w];
        for (int i = 0; i < n * times; i++) {
            System.arraycopy(a, i / times * w, o, i * w, w);
        }
        return o;
    }

    // ---------- the mages' magic ----------

    private static boolean orbReady() {
        JwClip c = core == null || flame == null ? JwClip.get("extr_comuns") : null;
        if (c != null) {
            for (JwClip.Track t : c.tracks) {
                if (t.mat == 70) {
                    core = t;
                } else if (t.mat == 71) {
                    flame = t;
                }
            }
        }
        return core != null && flame != null;
    }

    private static void orb(int lord, Vec3 p, float r, float x, float hot, Vec3 v, float seed, double T, Vec3 cam) {
        float q = -Math.min(.09f, 1.7f / ((float) v.length() + 1));
        for (JwClip.Track t : new JwClip.Track[] {core, flame}) {
            JwGl.Scene s = JwDominio.scene(lord);
            JwGl.Draw d = JwGl.add(JwGl.mat(t.mat), JwGl.geo(t.geo), s, t.order);
            d.model.translation((float) (p.x - s.x), (float) (p.y - s.y), (float) (p.z - s.z));
            d.set("uTm", (float) (T % 3600));
            d.set("uSd", seed);
            d.set("uX", x);
            d.set("uH", hot);
            d.set("uR", r);
            d.set("uDr", (float) v.x * q, (float) v.y * q, (float) v.z * q);
            if (t == flame) {
                d.count = 7;
                for (JwGl.Attr a : d.geo.attrs) {
                    if (a.name.equals("aL") && a.live) {
                        d.live = new float[d.geo.attrs.length][];
                        d.live[java.util.Arrays.asList(d.geo.attrs).indexOf(a)] = new float[] {1 / 7f, 2 / 7f, 3 / 7f, 4 / 7f, 5 / 7f, 6 / 7f, 1};
                    }
                }
            }
            d.far = (float) p.distanceTo(cam);
            d.lod = d.far < 20 ? 0 : d.far < 45 ? 1 : 2;
        }
    }

    // A soul over a body: the same black fire (client/fx/jw/JwAlma).
    static void soul(Vec3 p, float r, float x, float hot, float seed, double T, Vec3 cam) {
        if (orbReady() && r > .01f) {
            orb(-1, p, r, x, hot, Vec3.ZERO, seed, T, cam);
        }
    }

    private static void orbs(ClientLevel level, List<Seen> mages, double T, float dt, Vec3 cam) {
        if (mages.isEmpty() && ORBS.isEmpty() || !orbReady()) {
            return;
        }
        int lit = 0;
        for (Seen s : mages) {
            if (s.orb > .01f && s.at.distanceTo(cam) < 60) {
                Vec3 h = hand(s);
                orb(s.e.lordId(), h, s.orb, 0, 1, Vec3.ZERO, s.seed * 40, T, cam);
                if (lit++ < 6) {
                    JwLamps.add(h, 2.6f + s.orb * 6, .55f + s.orb * .9f, JwDominio.light(s.e.lordId()));
                }
            }
        }
        for (Orb o : List.copyOf(ORBS)) {
            JwParts.lord = o.lord;
            o.t += dt;
            if (!o.burst) {
                float q = (float) Math.pow(Mth.clamp(o.t / o.dur, 0, 1), 1.35);
                Vec3 p = o.a.scale((1 - q) * (1 - q)).add(o.c.scale(2 * q * (1 - q))).add(o.b.scale(q * q));
                if (dt > 0) {
                    o.v = o.v.lerp(p.subtract(o.p).scale(1 / Math.max(dt, .004)), Math.min(1, dt * 16));
                }
                o.p = p;
                if (JwParts.RND.nextFloat() < .8f * dt * 60) {
                    JwParts.wisp(p, o.v.scale(.06).add(JwParts.rr(-.5, .5), JwParts.rr(-.2, .6), JwParts.rr(-.5, .5)), o.r * JwParts.rr(.7, 1.4), JwParts.rr(.3, .6), .8f);
                }
                if (o.t >= o.dur) {
                    o.burst = true;
                    o.t = 0;
                    o.v = Vec3.ZERO;
                    JwLamps.boom(o.b.add(0, .6, 0), o.R * 2.2f, .7f, JwDominio.light(o.lord));
                    JwFx.sparks(o.b, Math.round(5 + o.R * 3), 5);
                    JwFx.pool(o.b.add(0, -.9, 0), o.R * .8f, 4, .16f, o.lord);
                }
            } else {
                float q = Mth.clamp(o.t / (.62f + o.R * .05f), 0, 1);
                if (q >= 1) {
                    ORBS.remove(o);
                    continue;
                }
                o.r = Mth.lerp(1 - (float) Math.pow(1 - q, 3.2), .30f, o.R);
                o.x = JwCapa.smooth((q - .12f) / .88f);
                o.p = o.b.add(0, q * o.R * .3, 0);
                o.hot = 1 + 1.2f * (1 - q);
            }
            orb(o.lord, o.p, o.r, o.x, o.hot, o.v, o.seed, T, cam);
            JwLamps.add(o.p.add(0, o.r * .4, 0), 2.6f + o.r * 6, (1 - o.x) * Math.min(1.5f, .55f + o.r * .9f), JwDominio.light(o.lord));
        }
    }

    private static void trails(ClientLevel level, float dt) {
        for (Trail t : List.copyOf(TRAILS)) {
            JwParts.lord = t.lord;
            t.t += dt;
            Vec3 d = t.b.subtract(t.a).normalize();
            while (t.i < t.n && t.t >= t.dur * Math.pow((t.i + .5) / t.n, .8)) {
                double q = (t.i + .5) / t.n;
                Vec3 p = t.a.lerp(t.b, q).add(d.z * Math.sin(q * 5) * .35 * Math.sin(q * Math.PI), 0, -d.x * Math.sin(q * 5) * .35 * Math.sin(q * Math.PI));
                if (t.i % 2 == 0) {
                    JwFx.pool(p, (float) Mth.lerp(q, .62, .95), 1.1f, .10f, t.lord);
                }
                for (int j = 0; j < 3; j++) {
                    JwParts.wisp(p.add(0, .1, 0), new Vec3(d.x * 5 + JwParts.rr(-.6, .6), JwParts.rr(.3, 1.4), d.z * 5 + JwParts.rr(-.6, .6)), JwParts.rr(.4, .8), JwParts.rr(.35, .7), .6f);
                }
                t.i++;
            }
            if (t.t > t.dur) {
                TRAILS.remove(t);
                JwFx.pool(t.b, 1.8f, 2, .2f, t.lord);
                JwLamps.boom(t.b.add(0, 1, 0), 4, .5f, JwDominio.light(t.lord));
                JwFx.sparks(t.b.add(0, .3, 0), 8, 5);
            }
        }
    }

    static boolean active() {
        return !SEEN.isEmpty() || !MELTS.isEmpty() || !ORBS.isEmpty() || !TRAILS.isEmpty() || JwCapa.active() || JwVeste.active() || JwAlma.active();
    }

    static void clear() {
        SEEN.clear();
        MELTS.clear();
        ORBS.clear();
        TRAILS.clear();
        JwCapa.clear();
        JwVeste.clear();
        JwAlma.clear();
    }
}
