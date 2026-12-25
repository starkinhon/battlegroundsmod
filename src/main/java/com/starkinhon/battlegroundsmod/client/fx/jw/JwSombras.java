// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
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

    static final class Seen {
        // null: one of the legion of his domain (client/fx/jw/JwDominio)
        final SombraEntity e;
        final JwPlay.Blend blend = new JwPlay.Blend();
        JwPlay act;
        String loop = "";
        float f, lead;
        Vec3 off = Vec3.ZERO, at = Vec3.ZERO, last;
        float speed, yaw;
        // soldiers and mages
        final float[] pose = EMERGE.clone();
        float ph, y, hover, orb, hot, eye, seed = JwParts.RND.nextFloat(), mt = 9;
        int move;
        boolean lit;

        Seen(SombraEntity e) {
            this.e = e;
            move = e == null ? 0 : e.move();
        }
    }

    // one going back into the ground
    private static final class Melt {
        SombraEntity.Kind kind;
        Vec3 at;
        float yaw, t, seed;
        float[] pose;
        int lord;
        final JwPlay.Blend blend = new JwPlay.Blend();
    }

    private static final class Orb {
        Vec3 a, b, c, p, v = Vec3.ZERO;
        float t = -.001f, dur, r, R, x, hot = 1, seed = JwParts.rr(0, 40);
        boolean burst;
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
            case JwNet.GOING -> going(level, id, pos, (int) f[0], f[1]);
            case JwNet.BALL -> {
                Seen s = SEEN.get(id);
                Orb o = new Orb();
                o.a = s != null && s.at != Vec3.ZERO ? hand(s) : pos;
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
                JwLamps.boom(o.a, 1.6f, .25f, JwLamps.BLUE);
            }
            case JwNet.SHADE -> JwVeste.receive(id, pos, f);
            case JwNet.SOUL -> JwAlma.receive(level, id, pos, f);
            default -> {
            }
        }
    }

    private static void going(ClientLevel level, int id, Vec3 pos, int lord, float height) {
        Seen s = SEEN.get(id);
        if (s != null && lord != id) {
            Melt m = new Melt();
            m.kind = s.e.kind();
            m.at = s.at == Vec3.ZERO ? pos : s.at;
            m.yaw = s.yaw;
            m.pose = s.pose.clone();
            m.lord = lord;
            m.seed = s.seed;
            if (s.act != null) {
                s.act.stop = Math.min(s.act.stop < 0 ? 1e18 : s.act.stop, JwFx.clock());
            }
            MELTS.add(m);
        }
        float r = Mth.clamp(height * .5f, .7f, 1.9f);
        JwFx.pool(pos, r, 2.2f, .4f);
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
            t.t = -.85f;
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
                            JwFx.pool(e.position(), .85f, 5, .3f);
                        }
                        JwCapa.exit(e.position(), .72f, up + .7f, 2.1f, up < 3 ? .75f : up - 1.9f, .1f);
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
            s.at = s.e.getPosition(partial);
            s.yaw = -Mth.rotLerp(partial, s.e.yBodyRotO, s.e.yBodyRot) * RAD;
            if (k.named()) {
                named(level, s, k, T, dt, cam);
            } else {
                troop(s, k, dt);
                (k == SombraEntity.Kind.MAGO ? mages : men).add(s);
            }
        }
        List<Seen> none = List.of();
        for (Melt m : List.copyOf(MELTS)) {
            m.t += dt;
            float q = Mth.clamp(m.t / .95f, 0, 1);
            if (q >= 1) {
                MELTS.remove(m);
                continue;
            }
            if (m.kind.named()) {
                JwClip c = JwClip.get(m.kind.id() + "_parado");
                if (c != null) {
                    JwGl.Scene sc = new JwGl.Scene().at(m.at.x, m.at.y - 1.4 * q * q, m.at.z, m.yaw);
                    for (int i = 0; i < c.tracks.length; i++) {
                        if (!c.tracks[i].owner.isEmpty()) {
                            JwPlay.track(null, level, c.tracks[i], i, sc, 0, cam, null);
                            JwGl.last.set("uX", JwCapa.smooth(q));
                            JwGl.last.set("uEy", 1 - q * q * q);
                        }
                    }
                }
            }
        }
        figures(men, melting(SombraEntity.Kind.SOLDADO), false, T, cam);
        figures(mages, melting(SombraEntity.Kind.MAGO), true, T, cam);
        orbs(level, mages, T, dt, cam);
        trails(level, dt);
        JwCapa.frame(level, dt, T);
        JwVeste.frame(level, T, dt, cam);
        JwAlma.frame(level, T, dt, cam);
    }

    private static List<Melt> melting(SombraEntity.Kind k) {
        return MELTS.stream().filter(m -> m.kind == k).toList();
    }

    // ---------- the eight ----------

    private static void named(ClientLevel level, Seen s, SombraEntity.Kind k, double T, float dt, Vec3 cam) {
        if (s.act != null) {
            JwPlay p = s.act;
            if (p.stop < 0 && (p.c == null ? T - p.t0 < 1 : T - p.t0 < p.body())) {
                if (p.c != null && p.c.actors.get(k.name()) != null) {
                    s.off = p.place(level, p.c.actors.get(k.name()), p.at(T)).subtract(s.at).multiply(1, 0, 1);
                }
                return;
            }
            s.act = null;
            s.blend.change(p.name.endsWith("_surge") ? .5f : .22f);
            if (s.off.length() > 3) {
                s.off = Vec3.ZERO;
            }
        }
        if (s.e.rising()) {
            return;
        }
        s.off = s.off.scale(Math.exp(-dt * 9));
        boolean air = !s.e.onGround() && s.e.isNoGravity(), run = s.speed > (s.loop.endsWith("_corre") ? .05f : .09f) || air;
        String loop = k.id() + (run ? "_corre" : "_parado");
        JwClip c = JwClip.get(loop);
        if (c == null) {
            return;
        }
        if (!loop.equals(s.loop)) {
            if (!s.loop.isEmpty()) {
                s.blend.change(.2f);
            }
            s.loop = loop;
            s.f = run ? 0 : JwParts.RND.nextInt(Math.max(1, c.frames - 2));
        }
        float was = s.f, rate = run && k != SombraEntity.Kind.KAISEL ? Mth.clamp(s.speed * 20 / SPEED[k.ordinal()], .45f, 1.3f) : 1;
        s.f += dt * JwClip.FPS * rate;
        if (s.f >= c.frames) {
            s.f %= c.frames;
            was = -1;
            if (!run) {
                s.blend.change(.35f);
            }
        }
        JwClip.Actor a = c.actors.get(k.name());
        float up = a == null ? 0 : a.get(1, s.f);
        Vec3 p = s.at.add(s.off);
        JwGl.Scene sc = new JwGl.Scene().at(p.x, p.y + up, p.z, s.yaw);
        JwDominio.tint(sc);
        float hurt = s.e.hurtTime > 0 ? s.e.hurtTime / 10f : 0;
        for (int i = 0; i < c.tracks.length; i++) {
            JwClip.Track t = c.tracks[i];
            if (!t.owner.isEmpty() && s.f >= t.from && s.f < t.from + t.frames) {
                JwPlay.track(null, level, t, i, sc, s.f - t.from, cam, s.blend);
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
        JwLamps.add(p.add(0, 1.6, 0), 4, .5f, JwLamps.BLUE);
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
        if (mage) {
            toward(s.pose, MPE, 1 - (float) Math.exp(-dt * 8));
            return;
        }
        if (s.speed > .06f) {
            s.ph += s.speed * 20 * dt * 1.55f;
            float n = Mth.sin(s.ph), g = Mth.clamp(s.speed * 20 / 9, .4f, 1);
            float[] run = {26 * g, 0, 0, 10 * g, -9 * n, 0, -26 * g, 9 * n, 0, 52 * g + 12 * n, 0, -34 * g, -62 * n * g, 0, 12, 66 * n * g, 0, -3, -66 * n * g, 0, 3};
            toward(s.pose, run, 1 - (float) Math.exp(-dt * 18));
            s.y = Math.abs(Mth.cos(s.ph)) * .10f * g;
        } else {
            toward(s.pose, s.e.isAggressive() || s.e.getTarget() != null ? GUARDA : PE, 1 - (float) Math.exp(-dt * 8));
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

    static void figures(List<Seen> live, boolean mage, double T, Vec3 cam) {
        figures(live, List.of(), mage, T, cam);
    }

    // One of the legion: its pose of the moment. how: 0 hidden to the head, 1 at ease, 2 on guard, 3 pulls its sword back, 4 strikes.
    static void legion(Seen s, int how, float k) {
        toward(s.pose, how == 0 ? EMERGE : how == 1 ? PE : how == 2 ? GUARDA : how == 3 ? BACK[0] : STRUCK[0], k);
    }

    private static void figures(List<Seen> live, List<Melt> gone, boolean mage, double T, Vec3 cam) {
        int all = live.size() + gone.size();
        for (int at = 0; at < all; at += DOLLS) {
            int n = Math.min(DOLLS, all - at);
            float[] pm = new float[DOLLS * 6 * 16], I = new float[n * 4], K = new float[n * 4], S = new float[n * 2];
            double far = 0;
            for (int i = 0; i < n; i++) {
                Seen s = at + i < live.size() ? live.get(at + i) : null;
                Melt m = s == null ? gone.get(at + i - live.size()) : null;
                float q = m == null ? 0 : Mth.clamp(m.t / .85f, 0, 1);
                Vec3 p = s != null ? s.at.add(0, s.y + (mage ? hover(s) : 0), 0) : m.at.add(0, -2.4 * Math.pow(q, 1.8), 0);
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
            batch(JwDominio.scene(), mage ? "mago" : "soldado", pm, I, K, S, n, (float) far, null);
        }
    }

    static void put(float[] pm, int doll, Matrix4f[] b) {
        for (int j = 0; j < 6; j++) {
            b[j].get(pm, (doll * 6 + j) * 16);
        }
    }

    // One draw of up to six figures: body, smoke, eyes and sword. skin: {texture, dark, light} of somebody else's, or null.
    static void batch(JwGl.Scene in, String who, float[] pm, float[] I, float[] K, float[] S, int n, float far, float[] skin) {
        for (String part : skin != null ? new String[] {"_corpo", "_fumo", "_olho"} : who.equals("mago") ? new String[] {"_corpo", "_fumo", "_olho"} : new String[] {"_corpo", "_fumo", "_olho", "_espada"}) {
            boolean smoke = part.equals("_fumo");
            if (smoke && far > 70) {
                continue;
            }
            JwGl.Draw d = JwGl.add(who + part, in);
            d.set("uPM", pm);
            d.far = far;
            d.lod = far < 26 ? 0 : far < 60 ? 1 : 2;
            if (skin != null) {
                d.set("tT", skin[0]);
                d.set("uLo", skin[1]);
                d.set("uHi", skin[2]);
                d.set("uLimpa", 0);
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

    private static void orb(Vec3 p, float r, float x, float hot, Vec3 v, float seed, double T, Vec3 cam) {
        float q = -Math.min(.09f, 1.7f / ((float) v.length() + 1));
        for (JwClip.Track t : new JwClip.Track[] {core, flame}) {
            JwGl.Scene s = JwDominio.scene();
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
            orb(p, r, x, hot, Vec3.ZERO, seed, T, cam);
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
                orb(h, s.orb, 0, 1, Vec3.ZERO, s.seed * 40, T, cam);
                if (lit++ < 6) {
                    JwLamps.add(h, 2.6f + s.orb * 6, .55f + s.orb * .9f, JwLamps.BLUE);
                }
            }
        }
        for (Orb o : List.copyOf(ORBS)) {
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
                    JwLamps.boom(o.b.add(0, .6, 0), o.R * 2.2f, .7f, JwLamps.BLUE);
                    JwFx.sparks(o.b, Math.round(5 + o.R * 3), 5);
                    JwFx.pool(o.b.add(0, -.9, 0), o.R * .8f, 4, .16f);
                    BnFx.shake(.25f, o.b);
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
            orb(o.p, o.r, o.x, o.hot, o.v, o.seed, T, cam);
            JwLamps.add(o.p.add(0, o.r * .4, 0), 2.6f + o.r * 6, (1 - o.x) * Math.min(1.5f, .55f + o.r * .9f), JwLamps.BLUE);
        }
    }

    private static void trails(ClientLevel level, float dt) {
        for (Trail t : List.copyOf(TRAILS)) {
            t.t += dt;
            Vec3 d = t.b.subtract(t.a).normalize();
            while (t.i < t.n && t.t >= t.dur * Math.pow((t.i + .5) / t.n, .8)) {
                double q = (t.i + .5) / t.n;
                Vec3 p = t.a.lerp(t.b, q).add(d.z * Math.sin(q * 5) * .35 * Math.sin(q * Math.PI), 0, -d.x * Math.sin(q * 5) * .35 * Math.sin(q * Math.PI));
                if (t.i % 2 == 0) {
                    JwFx.pool(p, (float) Mth.lerp(q, .62, .95), 1.1f, .10f);
                }
                for (int j = 0; j < 3; j++) {
                    JwParts.wisp(p.add(0, .1, 0), new Vec3(d.x * 5 + JwParts.rr(-.6, .6), JwParts.rr(.3, 1.4), d.z * 5 + JwParts.rr(-.6, .6)), JwParts.rr(.4, .8), JwParts.rr(.35, .7), .6f);
                }
                t.i++;
            }
            if (t.t > t.dur) {
                TRAILS.remove(t);
                JwFx.pool(t.b, 1.8f, 2, .2f);
                JwLamps.boom(t.b.add(0, 1, 0), 4, .5f, JwLamps.BLUE);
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
