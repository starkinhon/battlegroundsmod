// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// One recorded move of the preview (fx/jw/clipes/<name>.jwc): who walked where, every mesh with its numbers frame by frame,
// the blades' ribbons, the lights, the particles and the hits. 60 frames a second.
final class JwClip {
    static final float FPS = 60;

    // A number over time, kept as the fewest points that draw the same line.
    static final class Chan {
        float c;
        int[] t;
        float[] v;
        private int last;

        float at(float f) {
            if (t == null) {
                return c;
            }
            int i = last;
            if (t[i] > f) {
                i = 0;
            }
            int n = t.length - 1;
            if (f >= t[n]) {
                return v[n];
            }
            if (i + 1 < n && t[i + 1] <= f) {
                int a = i, b = n;
                while (b - a > 1) {
                    int m = a + b >> 1;
                    if (t[m] <= f) {
                        a = m;
                    } else {
                        b = m;
                    }
                }
                i = a;
            }
            last = i;
            if (f <= t[i]) {
                return v[i];
            }
            return v[i] + (v[i + 1] - v[i]) * (f - t[i]) / (t[i + 1] - t[i]);
        }

        static Chan read(JwIn d) {
            Chan c = new Chan();
            if (d.u8() == 0) {
                c.c = d.f();
                return c;
            }
            int n = d.v();
            float lo = d.f(), r = d.f();
            c.t = new int[n];
            c.v = new float[n];
            int p = 0;
            for (int i = 0; i < n; i++) {
                c.t[i] = p += d.v();
            }
            p = 0;
            for (int i = 0; i < n; i++) {
                c.v[i] = lo + (p += d.z()) / 65535f * r;
            }
            return c;
        }
    }

    // Somebody of the scene: J (Jinwoo), the shadow, F0.. (the opponents).
    static final class Actor {
        String name;
        int from, frames;
        Chan[] c;

        float get(int k, float frame) {
            return k < c.length ? c[k].at(Math.max(0, Math.min(frames - 1, frame - from))) : 0;
        }
    }

    static final int MODEL = 0, COUNT = 1, ATTR = 2, UNIFORM = 3, MATS = 4;

    static final class Group {
        int what, at; // at: the attribute's place in the mesh, or the uniform's in the shader
        int size;
        boolean point; // it says where something is (moves with the target's distance)
        Chan[] c;
    }

    static final class Track {
        int mat, geo, from, frames;
        String owner;
        float order;
        Group[] groups;
        boolean still; // its model matrix never says where it is
        float bx = Float.NaN, bz; // where it is born, in the scene
    }

    static final class Ribbon {
        boolean red, dagger;
        float seed, life;
        int[] frame;
        float[][] s; // base, tip, centre, w
        boolean[] cut;
        private float[] len;
        private int[] run;

        // how long the ribbon was at a point, and how many points it had since it was last cut
        float len(int i) {
            measure();
            return len[i];
        }

        int run(int i) {
            measure();
            return run[i];
        }

        private void measure() {
            if (len != null) {
                return;
            }
            float[] l = new float[s.length];
            run = new int[s.length];
            for (int i = 1; i < l.length; i++) {
                float x = s[i][3] - s[i - 1][3], y = s[i][4] - s[i - 1][4], z = s[i][5] - s[i - 1][5];
                l[i] = l[i - 1] + (cut[i] ? 0 : (float) Math.sqrt(x * x + y * y + z * z));
                run[i] = cut[i] ? 0 : run[i - 1] + 1;
            }
            len = l;
        }
    }

    static final class Lamp {
        float x, y, z, R, r, g, b;
    }

    static final class Wisp {
        float t, x, y, z, vx, vy, vz, s, life, hot, tx, ty, tz, sp;
        boolean to;
    }

    static final class Dust {
        float t, x, y, z, vx, vy, vz, s, life, r, g, b, a, grow, rise, ax, ay, az, attS, sw;
        boolean att;
    }

    static final class Chunk {
        float t, x, y, z, vx, vy, vz, s, life;
        boolean blood;
    }

    static final int SHAKE = 0, STOP = 1, IMPACT = 2, GHOST = 3, HIT = 4;

    String name, shadow;
    boolean loose; // recorded round the shadow itself: standing or running, a loop
    float body; // seconds until the move itself is over (what is left is its effects fading)
    int frames;
    final Map<String, Actor> actors = new HashMap<>();
    Track[] tracks;
    Ribbon[] ribbons;
    Lamp[][] lamps;
    Wisp[] wisps;
    Dust[] dusts;
    Chunk[] chunks;
    int[] kinds;
    float[][] events;

    float seconds() {
        return frames / FPS;
    }

    private static final Map<String, CompletableFuture<JwClip>> ALL = new HashMap<>();

    private JwClip() {
    }

    // The clip, or null while it is still being read (it is asked for on another thread the first time).
    static JwClip get(String name) {
        if (!JwGl.ready()) {
            return null;
        }
        CompletableFuture<JwClip> f = ALL.computeIfAbsent(name, n -> CompletableFuture.supplyAsync(() -> {
            try (InputStream in = JwGl.open("clipes/" + n + ".jwc")) {
                return read(n, new JwIn(in.readAllBytes()));
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("Jinwoo's clip {}", n, e);
                return null;
            }
        }, net.minecraft.Util.backgroundExecutor()));
        return f.isDone() ? f.join() : null;
    }

    static void warm(String... names) {
        for (String n : names) {
            get(n);
        }
    }

    static boolean loading(String name) {
        CompletableFuture<JwClip> f = ALL.get(name);
        return f == null || !f.isDone();
    }

    private static boolean has(JwGl.Geo g, String attr) {
        for (var a : g.attrs) {
            if (a.name.equals(attr)) {
                return true;
            }
        }
        return false;
    }

    private static float q(JwIn d, float k) {
        return d.s16() / k;
    }

    private static JwClip read(String name, JwIn d) {
        JwClip c = new JwClip();
        c.name = name;
        if (d.i32() != 0x4a574332) {
            throw new IllegalStateException("not a clip");
        }
        c.shadow = d.s();
        c.loose = d.u8() != 0;
        c.body = d.f();
        c.frames = d.i32();
        for (int i = d.u8(); i > 0; i--) {
            Actor a = new Actor();
            a.name = d.s();
            a.from = d.v();
            a.frames = d.v();
            a.c = new Chan[d.u8()];
            for (int k = 0; k < a.c.length; k++) {
                a.c[k] = Chan.read(d);
            }
            c.actors.put(a.name, a);
        }
        List<Chan[]> kept = new ArrayList<>();
        c.tracks = new Track[d.v()];
        for (int i = 0; i < c.tracks.length; i++) {
            Track t = c.tracks[i] = new Track();
            t.mat = d.v();
            t.geo = d.v();
            t.owner = d.s();
            t.order = d.f();
            t.from = d.v();
            t.frames = d.v();
            JwGl.Mat m = JwGl.mat(t.mat);
            JwGl.Geo g = JwGl.geo(t.geo);
            List<Group> gs = new ArrayList<>();
            t.still = true;
            for (int k = d.v(); k > 0; k--) {
                String u = d.s();
                Chan[] ch;
                if (d.u8() == 1) {
                    ch = kept.get(d.v());
                } else {
                    ch = new Chan[d.v()];
                    for (int j = 0; j < ch.length; j++) {
                        ch[j] = Chan.read(d);
                    }
                    kept.add(ch);
                }
                Group q = new Group();
                q.c = ch;
                if (u.equals("=m")) {
                    q.what = MODEL;
                    t.still = ch[9].t == null && ch[11].t == null && Math.abs(ch[9].c) < 1e-3 && Math.abs(ch[11].c) < 1e-3;
                } else if (u.equals("=ic")) {
                    q.what = COUNT;
                } else if (u.charAt(0) == '~') {
                    q.what = ATTR;
                    q.at = -1;
                    for (int a = 0; a < g.attrs.length; a++) {
                        if (g.attrs[a].name.equals(u.substring(1))) {
                            q.at = a;
                            q.size = g.attrs[a].size;
                        }
                    }
                    // aP: smoke, eyes; aI: the soldiers of a troop; aA, aB1, aC: an arm out of the ground (its foot, elbow and wrist)
                    q.point = q.at >= 0 && q.size == 4 && switch (u) {
                        case "~aP", "~aI", "~aA", "~aB1" -> true;
                        case "~aC" -> has(g, "aB1");
                        default -> false;
                    };
                } else {
                    q.at = m.slot(u);
                    if (q.at < 0) {
                        continue;
                    }
                    int kind = m.uniforms.get(q.at).kind;
                    q.what = kind == 16 && m.uniforms.get(q.at).many > 1 ? MATS : UNIFORM;
                    q.point = point(m, u);
                }
                if (q.what != ATTR || q.at >= 0) {
                    gs.add(q);
                }
            }
            t.groups = gs.toArray(new Group[0]);
        }
        c.ribbons = new Ribbon[d.v()];
        for (int i = 0; i < c.ribbons.length; i++) {
            Ribbon r = c.ribbons[i] = new Ribbon();
            r.red = d.u8() != 0;
            r.dagger = d.u8() != 0;
            r.seed = d.f();
            r.life = d.f();
            int n = d.v();
            r.frame = new int[n];
            r.s = new float[n][10];
            r.cut = new boolean[n];
            for (int k = 0; k < n; k++) {
                r.frame[k] = d.v();
                for (int j = 0; j < 10; j++) {
                    r.s[k][j] = d.f();
                }
                r.cut[k] = d.u8() != 0;
            }
        }
        c.lamps = new Lamp[d.v()][];
        for (int i = 0; i < c.lamps.length; i++) {
            Lamp[] l = c.lamps[i] = new Lamp[d.u8()];
            for (int k = 0; k < l.length; k++) {
                Lamp q = l[k] = new Lamp();
                q.x = d.u16() / 200f - 128;
                q.y = d.u16() / 200f - 128;
                q.z = d.u16() / 200f - 128;
                q.R = d.u8() / 8f;
                q.r = d.u8() / 40f;
                q.g = d.u8() / 40f;
                q.b = d.u8() / 40f;
            }
        }
        c.wisps = new Wisp[d.v()];
        for (int i = 0; i < c.wisps.length; i++) {
            Wisp w = c.wisps[i] = new Wisp();
            w.t = d.u16() / 1000f;
            w.x = q(d, 200);
            w.y = q(d, 200);
            w.z = q(d, 200);
            w.vx = q(d, 300);
            w.vy = q(d, 300);
            w.vz = q(d, 300);
            w.s = q(d, 2000);
            w.life = q(d, 2000);
            w.hot = d.u8() / 100f;
            w.to = d.u8() != 0;
            if (w.to) {
                w.tx = q(d, 200);
                w.ty = q(d, 200);
                w.tz = q(d, 200);
                w.sp = q(d, 200);
            }
        }
        c.dusts = new Dust[d.v()];
        for (int i = 0; i < c.dusts.length; i++) {
            Dust w = c.dusts[i] = new Dust();
            w.t = d.u16() / 1000f;
            w.x = q(d, 200);
            w.y = q(d, 200);
            w.z = q(d, 200);
            w.vx = q(d, 300);
            w.vy = q(d, 300);
            w.vz = q(d, 300);
            w.s = q(d, 2000);
            w.life = q(d, 2000);
            w.r = d.u8() / 200f;
            w.g = d.u8() / 200f;
            w.b = d.u8() / 200f;
            w.a = d.u8() / 200f;
            w.grow = q(d, 1000);
            w.rise = q(d, 1000);
            w.att = d.u8() != 0;
            if (w.att) {
                w.ax = q(d, 200);
                w.ay = q(d, 200);
                w.az = q(d, 200);
                w.attS = q(d, 200);
                w.sw = q(d, 200);
            }
        }
        c.chunks = new Chunk[d.v()];
        for (int i = 0; i < c.chunks.length; i++) {
            Chunk w = c.chunks[i] = new Chunk();
            w.t = d.u16() / 1000f;
            w.x = q(d, 200);
            w.y = q(d, 200);
            w.z = q(d, 200);
            w.vx = q(d, 300);
            w.vy = q(d, 300);
            w.vz = q(d, 300);
            w.s = q(d, 4000);
            w.life = q(d, 2000);
            w.blood = d.u8() != 0;
        }
        c.kinds = new int[d.v()];
        c.events = new float[c.kinds.length][];
        for (int i = 0; i < c.kinds.length; i++) {
            c.kinds[i] = d.u8();
            c.events[i] = new float[d.u8()];
            for (int k = 0; k < c.events[i].length; k++) {
                c.events[i][k] = d.f();
            }
        }
        return c;
    }

    // Which numbers of a shader are a place in the scene (the others are directions, colours, sizes).
    private static boolean point(JwGl.Mat m, String u) {
        return switch (u) {
            case "uC", "uP" -> true;
            case "uA" -> m.slot("uE") >= 0 && m.slot("uD") >= 0 || m.slot("uB") >= 0 && m.slot("uS") >= 0;
            case "uB" -> m.slot("uA") >= 0 && m.slot("uS") >= 0;
            case "uE" -> m.depth;
            default -> false;
        };
    }
}
