// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Terreno;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// A recording being played in the world.
final class JwPlay {
    // A shadow changing from one recording to another: its bones go from where they were to where the new one starts.
    static final class Blend {
        final Map<Long, float[]> bones = new HashMap<>();
        private final Map<Long, float[]> from = new HashMap<>();
        private float k = 1, seconds = .2f;
        private int seen;
        // how far the change has the head from where the recording has it: the eyes are drawn apart from the bones
        private Matrix4f head;

        void change(float seconds) {
            from.clear();
            bones.forEach((i, m) -> from.put(i, m.clone()));
            this.seconds = seconds;
            k = 0;
        }

        void frame(float dt) {
            k = Math.min(1, k + dt / seconds);
            seen = 0;
            head = null;
        }

        void mix(int mat, int geo, float[] m) {
            long id = (long) mat << 32 | geo << 8 | seen++ & 255;
            float[] a = from.get(id);
            if (k < 1 && a != null && a.length == m.length) {
                float q = k * k * (3 - 2 * k);
                int skull = head(mat);
                Matrix4f own = skull < 0 ? null : new Matrix4f().set(m, skull).invertAffine();
                for (int i = 0; i < m.length; i++) {
                    m[i] = a[i] + (m[i] - a[i]) * q;
                }
                if (own != null) {
                    head = new Matrix4f().set(m, skull).mulAffine(own);
                }
            }
            bones.put(id, m);
        }

        void eyes(JwGl.Draw d) {
            int at = d.mat.slot("uP");
            if (head == null || d.mat.slot("uB") >= 0) {
                return;
            }
            if (at < 0) {
                head.mul(d.model, d.model);
            } else if (d.values[at] != null) {
                org.joml.Vector3f p = head.transformPosition(new org.joml.Vector3f(d.values[at]));
                d.values[at] = new float[]{p.x, p.y, p.z};
            }
        }
    }

    // where the bone of the head begins in what the body's material is given; -1 for what is not the body of one of the eight
    private static int head(int mat) {
        return switch (mat) {
            case 1, 14, 20, 24, 27, 36, 39 -> 3 * 16;
            case 33 -> 9 * 16;
            default -> -1;
        };
    }

    private static final double HOLD = 3;
    private static final float SMALL = .28f;

    final String name;
    final int owner, flags;
    final int[] foes;
    final float far;
    final JwGl.Scene s = new JwGl.Scene();
    private int lord;
    private final Map<String, JwGl.Scene> roots = new HashMap<>();
    double t0;
    double stop = -1;
    JwClip c;
    float skip;
    // from the server (JwNet.PLAY): how far behind him the scene begins, the second his body stops at
    float back, halt;
    Blend blend;
    // how his body was when it began (JwBody.follows), and his hands as he saw them
    Matrix4f[] from, from1;
    float[] wrist;
    float was;
    private int iw, id, ic, ie;
    private float[] lift;
    private final Map<String, float[]> ways = new HashMap<>();
    private final float rise, free;

    JwPlay(String name, int owner, Vec3 at, float yaw, float far, int flags, float rise, float free, int[] foes, double t0) {
        this.name = name;
        this.owner = lord = owner;
        this.far = far;
        this.flags = flags;
        this.rise = rise;
        this.free = free;
        this.foes = foes;
        this.t0 = t0;
        s.at(at.x, at.y, at.z, yaw);
        JwClip.get(name);
    }

    // one of a shadow's moves, but not its coming out of the ground: that goes with the pool, in the strong blue
    boolean blow() {
        return (flags & JwNet.SHADOW) != 0 && !name.endsWith("_surge");
    }

    boolean load() {
        if (c == null && (c = JwClip.get(name)) != null) {
            lift = new float[c.tracks.length];
            java.util.Arrays.fill(lift, Float.NaN);
            JwClip.Actor f = c.actors.get("F0");
            if (f != null && far > 0) {
                was = (float) Math.hypot(f.get(0, 0), f.get(2, 0));
            }
        }
        return c != null;
    }

    boolean over(double T) {
        return load() ? T - t0 >= c.seconds() : T - t0 > 12 || !JwClip.loading(name) && JwGl.ready();
    }

    float at(double T) {
        return (float) ((T - t0) * JwClip.FPS);
    }

    // while the body itself is still doing it
    boolean acting(double T) {
        return stop < 0 && c != null && T - t0 < body();
    }

    // when his body is his own again
    float body() {
        return free > 0 ? free : c.body;
    }

    // A scene that goes along with him while he walks.
    void follow(ClientLevel level, float partial, double T) {
        if ((flags & JwNet.FOLLOW) == 0 || !(level.getEntity(owner) instanceof net.minecraft.world.entity.LivingEntity e) || !load()) {
            return;
        }
        JwClip.Actor a = c.actors.get("J");
        float f = at(T);
        s.yaw = -e.getViewYRot(partial) * Mth.DEG_TO_RAD;
        Vec3 d = s.turn(a.get(0, f), 0, a.get(2, f)), p = e.getPosition(partial).subtract(d);
        s.at(p.x, p.y, p.z, s.yaw);
    }

    double warp(double z) {
        return warp(z, (JwFx.clock() - t0) * JwClip.FPS);
    }

    private double warp(double z, double f) {
        if (name.equals("c_maos") && was > HOLD && far > 0) {
            // the hands and the soldiers keep their places round whoever they hold: only his shadow's way there stretches
            double near = was - HOLD;
            return z > near ? z + far - was : z <= 0 ? z : z * Math.max(0, far - HOLD) / near;
        }
        return Terreno.warp(z, was, far, back, f / JwClip.FPS);
    }

    // The heights of his way, found by the server.
    void way(float[] heights) {
        ways.put("J", heights);
    }

    // How much the ground lifts somebody of the scene at a frame.
    private float up(ClientLevel level, JwClip.Actor a, float f) {
        if ((flags & (JwNet.AIR | JwNet.FOLLOW)) != 0) {
            return 0;
        }
        float[] l = ways.get(a.name);
        if (l == null) {
            l = Terreno.lifts(level, s.y, (int) (c.seconds() * JwClip.FPS), (flags & JwNet.HOVER) != 0, i -> s.world(a.get(0, i), 0, warp(a.get(2, i), i)));
            ways.put(a.name, l);
        }
        return Terreno.at(l, f);
    }

    // Where somebody of the scene is.
    Vec3 place(ClientLevel level, JwClip.Actor a, float f) {
        if (halt > 0 && a.name.equals("J")) {
            f = Math.min(f, halt * JwClip.FPS);
        }
        double y = a.get(1, f) + up(level, a, f) + (a.name.equals("J") ? Terreno.rise(rise, (f - skip) / JwClip.FPS) : 0);
        return s.world(a.get(0, f), y, warp(a.get(2, f), f));
    }

    JwGl.Scene root(String who) {
        return roots.get(who);
    }

    // The scene of the shadow that acts: its bones are written from where it stands.
    private void roots(ClientLevel level, float f) {
        if (level.getEntity(owner) instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity e) {
            // what its blows leave has its colour
            lord = e.lordId();
            JwDominio.tint(s, lord);
        }
        for (JwClip.Actor a : c.actors.values()) {
            char q = a.name.charAt(0);
            if (a.name.equals("J") || q == 'F' && a.name.length() < 4) {
                continue;
            }
            JwGl.Scene r = roots.computeIfAbsent(a.name, k -> new JwGl.Scene());
            Vec3 p = place(level, a, f);
            r.at(p.x, p.y, p.z, s.yaw + a.get(3, f));
            JwDominio.tint(r, lord);
        }
    }

    private float ground(ClientLevel level, double x, double z) {
        if ((flags & (JwNet.AIR | JwNet.FOLLOW)) != 0) {
            return 0;
        }
        Vec3 p = s.world(x, 0, warp(z));
        float l = (float) Terreno.lift(level, p.x, p.y, p.z);
        return (flags & JwNet.HOVER) != 0 ? Math.max(0, l) : l;
    }

    Vec3 point(ClientLevel level, double x, double y, double z) {
        return s.world(x, y + ground(level, x, z), warp(z));
    }

    // What is thrown out this frame: smoke, dust, chips, light, shakes. Of the preview's bits of ground
    // only the small ones: what flies big is the real blocks (Stark 2026-12-25).
    void emit(ClientLevel level, double T) {
        float sec = (float) (T - t0);
        boolean on = stop < 0;
        JwParts.lord = (flags & JwNet.SHADOW) != 0 ? lord : -1;
        if ((flags & JwNet.POSE) != 0) {
            iw = c.wisps.length;
            id = c.dusts.length;
            ic = c.chunks.length;
        }
        for (; iw < c.wisps.length && c.wisps[iw].t <= sec; iw++) {
            JwClip.Wisp w = c.wisps[iw];
            if (on && sec - w.t < .25f) {
                JwParts.wisp(point(level, w.x, w.y, w.z), s.turn(w.vx, w.vy, w.vz), w.s, w.life, w.hot, w.to ? point(level, w.tx, w.ty, w.tz) : null, w.sp);
            }
        }
        for (; id < c.dusts.length && c.dusts[id].t <= sec; id++) {
            JwClip.Dust w = c.dusts[id];
            if (on && sec - w.t < .25f) {
                JwParts.dust(point(level, w.x, w.y, w.z), s.turn(w.vx, w.vy, w.vz), w.s, w.life, w.r, w.g, w.b, w.a, w.grow, w.rise,
                        w.att ? point(level, w.ax, w.ay, w.az) : null, w.attS, w.sw);
            }
        }
        for (; ic < c.chunks.length && c.chunks[ic].t <= sec; ic++) {
            JwClip.Chunk w = c.chunks[ic];
            // the held Z has none at all
            if (on && sec - w.t < .25f && !w.blood && w.s < SMALL && !name.equals("z_freia") && !name.equals("z_final")) {
                JwParts.chunk(level, point(level, w.x, w.y, w.z), s.turn(w.vx, w.vy, w.vz), w.s, w.life, false);
            }
        }
        for (; ie < c.events.length && c.events[ie][0] <= sec; ie++) {
            float[] e = c.events[ie];
            if (on && sec - e[0] < .25f && (flags & JwNet.QUIET) == 0) {
                event(level, c.kinds[ie], e);
            }
        }
        JwParts.lord = -1;
    }

    private void event(ClientLevel level, int kind, float[] e) {
        switch (kind) {
            case JwClip.SHAKE -> {
                // a shadow never shakes the screen: there can be a hundred of them (Stark 2026-12-25)
                if ((flags & JwNet.SHADOW) != 0) {
                    return;
                }
                JwClip.Actor a = c.actors.get(c.shadow.isEmpty() ? "J" : c.shadow);
                Vec3 p = a == null ? s.world(0, 0, 0) : place(level, a, e[0] * JwClip.FPS);
                BnFx.shakeSure(e[1] * .62f, p);
            }
            case JwClip.IMPACT -> {
                int n = Mth.clamp((int) e[4], 1, 3), m = e.length > 5 && e[5] == 1 ? 1 : 2;
                int[] modes = new int[n];
                for (int i = 0; i < n; i++) {
                    modes[i] = i % 2 == 0 ? m : 3 - m;
                }
                Vec3 p = point(level, e[1], e[2], e[3]);
                // eight shadows striking at once would leave the screen black and white: theirs are few
                boolean shadow = (flags & JwNet.SHADOW) != 0;
                if (BnFx.near(p) > .3f && (!shadow || JwSombras.impact())) {
                    ScreenFx.impactFrame(modes, 1, 0xDCE8FF, p, 0);
                }
            }
            case JwClip.GHOST -> {
                if ((flags & JwNet.BODY) != 0) {
                    JwBody.ghost(this, e[0] * JwClip.FPS, e[1], s.turn(e[2], e[3], e[4]));
                }
            }
            case JwClip.HIT -> {
                int k = (int) e[1];
                Vec3 p = point(level, e[2], e[3] - 0, e[4]);
                Entity f = k >= 0 && k < foes.length ? level.getEntity(foes[k]) : null;
                if (k >= foes.length || k >= 0 && foes[k] < 0) {
                    return;
                }
                if (f != null && f.position().distanceTo(p) < 14) {
                    p = f.position().add(0, f.getBbHeight() * .55, 0);
                }
                JwParts.blood(level, p, s.turn(e[5], e[6], e[7]), Math.min(14, (int) (e[8] * .6f)));
            }
            default -> {
            }
        }
    }

    void draw(ClientLevel level, double T, Vec3 cam) {
        follow(level, JwFx.partial(), T);
        float f = at(T);
        if ((flags & JwNet.POSE) != 0) {
            if (stop < 0) {
                ribbons(level, f);
            }
            return;
        }
        if (blend != null && level.getEntity(owner) == null && stop < 0) {
            // it was sent back in the middle of the move
            stop = T;
        }
        roots(level, f);
        float cut = stop < 0 ? Float.MAX_VALUE : (float) ((stop - t0) * JwClip.FPS);
        for (int i = 0; i < c.tracks.length; i++) {
            JwClip.Track t = c.tracks[i];
            if (f < t.from || f >= t.from + t.frames || t.from > cut || !t.owner.isEmpty() && (stop >= 0 && T > stop + (blend != null ? 0 : .15) || blend != null && T - t0 >= body())) {
                continue;
            }
            if (f > cut + 6 && t.from + t.frames > cut + 60) {
                // cut short: what was only beginning doesn't go on by itself
                continue;
            }
            JwGl.Scene sc = t.owner.isEmpty() ? s : roots.get(t.owner);
            if (sc != null) {
                track(this, level, t, i, sc, f - t.from, cam, t.owner.isEmpty() ? null : blend);
            }
        }
        ribbons(level, f);
        int l = (int) f;
        if (l < c.lamps.length && l >= 0) {
            boolean violet = (flags & JwNet.SHADOW) != 0 && JwDominio.violet(lord);
            for (JwClip.Lamp q : c.lamps[l]) {
                if (violet) {
                    JwLamps.add(s.world(q.x, q.y + ground(level, q.x, q.z), warp(q.z)), q.R, Math.max(q.r, Math.max(q.g, q.b)), JwLamps.PURPLE);
                    continue;
                }
                JwLamps.add(s.world(q.x, q.y + ground(level, q.x, q.z), warp(q.z)), q.R, q.r, q.g, q.b);
            }
        }
    }

    // The frame after which his hands leave no more trail: he was cut short, or is free to go.
    float quiet() {
        double s = stop >= 0 ? stop - t0 : (flags & JwNet.BODY) != 0 && free > 0 ? free : 1e6;
        return (float) (s * JwClip.FPS);
    }

    private void ribbons(ClientLevel level, float f) {
        for (JwClip.Ribbon r : c.ribbons) {
            JwFita.recorded(this, level, r, f);
        }
    }

    // Walking is standing with a share of the run in it: the same mesh in the standing recording, its frame, how much of the run.
    private static JwClip.Track calm;
    private static float calmAt, stride = 1;

    static void between(JwClip.Track standing, float frame, float share) {
        calm = standing;
        calmAt = frame;
        stride = share;
    }

    private static float mid(JwClip.Chan[] c, int what, int i, float v) {
        if (calm != null) {
            for (JwClip.Group g : calm.groups) {
                if (g.what == what && g.c.length == c.length) {
                    float a = g.c[i].at(calmAt);
                    return a + (v - a) * stride;
                }
            }
        }
        return v;
    }

    // One mesh of a recording at one moment. play: null for a shadow's own standing or running (nothing to stretch or lift).
    static void track(JwPlay play, ClientLevel level, JwClip.Track t, int index, JwGl.Scene sc, float f, Vec3 cam, Blend blend) {
        JwGl.Mat mat = JwGl.mat(t.mat);
        JwGl.Geo geo = JwGl.geo(t.geo);
        JwGl.Draw d = JwGl.add(mat, geo, sc, t.order);
        boolean free = play != null && t.owner.isEmpty();
        float up = 0;
        if (free) {
            up = play.lift[index];
            if (Float.isNaN(up)) {
                up = 0;
                for (JwClip.Group g : t.groups) {
                    boolean m = g.what == JwClip.MODEL && !t.still;
                    if (m || g.point && g.what != JwClip.MODEL && g.c.length >= 3) {
                        int o = m ? 9 : 0;
                        up = play.ground(level, g.c[o].at(0), g.c[o + 2].at(0));
                        break;
                    }
                }
                play.lift[index] = up;
            }
        }
        double px = 0, py = 0, pz = 0;
        for (JwClip.Group g : t.groups) {
            JwClip.Chan[] ch = g.c;
            switch (g.what) {
                case JwClip.MODEL -> {
                    float y = ch[10].at(f), z = ch[11].at(f);
                    if (free && !t.still) {
                        y += up;
                        z = (float) play.warp(z);
                    }
                    px = ch[9].at(f);
                    float[] b = new float[9];
                    for (int i = 0; i < 9; i++) {
                        b[i] = ch[i].at(f);
                    }
                    if (calm != null) {
                        for (int i = 0; i < 9; i++) {
                            b[i] = mid(ch, JwClip.MODEL, i, b[i]);
                        }
                        px = mid(ch, JwClip.MODEL, 9, (float) px);
                        y = mid(ch, JwClip.MODEL, 10, y);
                        z = mid(ch, JwClip.MODEL, 11, z);
                    }
                    py = y;
                    pz = z;
                    d.model.set(b[0], b[1], b[2], 0, b[3], b[4], b[5], 0, b[6], b[7], b[8], 0, (float) px, y, z, 1);
                }
                case JwClip.COUNT -> d.count = Math.max(0, Math.round(ch[0].at(f)));
                case JwClip.ATTR -> {
                    float[] v = new float[ch.length];
                    for (int i = 0; i < v.length; i++) {
                        v[i] = ch[i].at(f);
                    }
                    if (free && g.point && g.size >= 3) {
                        for (int i = 0; i + 2 < v.length; i += g.size) {
                            v[i + 1] += up;
                            v[i + 2] = (float) play.warp(v[i + 2]);
                        }
                    }
                    live(d, geo, g.at, v);
                }
                case JwClip.MATS -> {
                    int n = mat.uniforms.get(g.at).many;
                    float[] v = new float[n * 16];
                    for (int i = 0; i < n && i * 12 + 11 < ch.length; i++) {
                        for (int k = 0; k < 4; k++) {
                            for (int j = 0; j < 3; j++) {
                                int o = i * 12 + k * 3 + j;
                                v[i * 16 + k * 4 + j] = mid(ch, JwClip.MATS, o, ch[o].at(f));
                            }
                        }
                        v[i * 16 + 15] = 1;
                    }
                    if (blend != null) {
                        blend.mix(t.mat, t.geo, v);
                    }
                    d.values[g.at] = v;
                }
                default -> {
                    float[] v = new float[ch.length];
                    for (int i = 0; i < v.length; i++) {
                        v[i] = ch[i].at(f);
                    }
                    if (calm != null) {
                        // the wind in the plume and the cloth too
                        for (JwClip.Group q : calm.groups) {
                            if (q.what == g.what && q.at == g.at && q.c.length == ch.length) {
                                for (int i = 0; i < v.length; i++) {
                                    v[i] = Mth.lerp(stride, q.c[i].at(calmAt), v[i]);
                                }
                            }
                        }
                    }
                    int kind = mat.uniforms.get(g.at).kind;
                    if (free && g.point && kind >= 3) {
                        for (int i = 0; i + 2 < v.length; i += kind) {
                            v[i + 1] += up;
                            v[i + 2] = (float) play.warp(v[i + 2]);
                        }
                        px = v[0];
                        py = v[1];
                        pz = v[2];
                    }
                    d.values[g.at] = v;
                }
            }
        }
        if (blend != null && (t.mat == 5 || t.mat == 6 || t.mat == 17)) {
            // the eyes (Beru has his own) and what they flare with
            blend.eyes(d);
        }
        if (mat.slot("uFogN") >= 0) {
            // the preview's haze ended close by
            d.set("uFogN", 4000);
            d.set("uFogF", 5000);
        }
        if (free && play.blow()) {
            JwGl.light(d);
        }
        d.far = (float) sc.world(px, py, pz).distanceTo(cam);
        d.lod = d.far < 26 ? 0 : d.far < 60 ? 1 : 2;
    }

    // the recording may hold only some of the attributes that change
    static void live(JwGl.Draw d, JwGl.Geo geo, int at, float[] v) {
        if (d.live == null || d.live.length != geo.attrs.length) {
            d.live = new float[geo.attrs.length][];
        }
        d.live[at] = v;
    }

    static Matrix4f model(Vec3 p) {
        JwGl.Scene o = JwGl.WORLD;
        return new Matrix4f().translation((float) (p.x - o.x), (float) (p.y - o.y), (float) (p.z - o.z));
    }
}
