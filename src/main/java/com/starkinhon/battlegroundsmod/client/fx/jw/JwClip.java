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
    // the lanes of the file (T in tools/jinwoo/port/leve.js)
    private static final int NAME = 0, NUM = 2, WHEN = 3, REF = 4, STILL = 5, STEP = 6, MANY = 7, LIGHT = 100, RIBBON = 120, WISP = 140, DUST = 160, CHUNK = 190, EVENT = 215;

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

        // kind: what the numbers are of (GR in tools/jinwoo/port/leve.js). Null for the third column of a bone, see cross.
        static Chan read(JwCod d, int kind) {
            int alive = d.u(NUM + 6, kind);
            if (alive == 2) {
                return null;
            }
            Chan c = new Chan();
            if (alive == 0) {
                c.c = d.u(STILL) != 0 ? d.f() : d.z(10 + kind, 0) / 65536f;
                return c;
            }
            float step = 1f / (1 << d.u(STEP, kind));
            int n = d.u(MANY, kind), p = 0, k = 0;
            c.t = new int[n];
            c.v = new float[n];
            for (int i = 0; i < n; i++) {
                c.t[i] = p += d.u(30 + kind, k);
                k = Math.min(9, d.bits) + 1;
            }
            p = 0;
            k = 0;
            for (int i = 0; i < n; i++) {
                c.v[i] = (p += d.z(50 + kind, k)) * step;
                k = Math.min(14, d.bits) + 1;
            }
            return c;
        }

        // The third column of the bone at b, which is the other two crossed, as long as the first.
        static void cross(Chan[] all, int b) {
            int[] t = java.util.stream.IntStream.range(b, b + 6).filter(i -> all[i].t != null).flatMap(i -> java.util.Arrays.stream(all[i].t)).sorted().distinct().toArray();
            int n = Math.max(1, t.length);
            for (int j = 0; j < 3; j++) {
                Chan c = all[b + 6 + j] = new Chan();
                if (t.length > 0) {
                    c.t = t;
                    c.v = new float[n];
                }
            }
            for (int i = 0; i < n; i++) {
                float f = t.length > 0 ? t[i] : 0;
                float x = all[b].at(f), y = all[b + 1].at(f), z = all[b + 2].at(f), u = all[b + 3].at(f), v = all[b + 4].at(f), w = all[b + 5].at(f);
                float s = (float) Math.sqrt(x * x + y * y + z * z);
                s = s == 0 ? 1 : s;
                float[] o = {(y * w - z * v) / s, (z * u - x * w) / s, (x * v - y * u) / s};
                for (int j = 0; j < 3; j++) {
                    if (t.length > 0) {
                        all[b + 6 + j].v[i] = o[j];
                    } else {
                        all[b + 6 + j].c = o[j];
                    }
                }
            }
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
                return read(n, in.readAllBytes());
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

    // The next line of a table of whole numbers. keep: how many bits say, from the first, which numbers are told as the difference
    // to the line before.
    private static int[] line(JwCod d, int lane, int keep, int[] before) {
        int[] v = new int[d.u(lane)];
        for (int i = 0; i < v.length; i++) {
            v[i] = d.z(lane + 1 + i, 0) + ((keep >> i & 1) != 0 && i < before.length ? before[i] : 0);
        }
        return v;
    }

    private static JwClip read(String name, byte[] all) {
        JwClip c = new JwClip();
        c.name = name;
        if (java.nio.ByteBuffer.wrap(all).getInt() != 0x4a574333) {
            throw new IllegalStateException("not a clip");
        }
        JwCod d = new JwCod(all, 4);
        c.shadow = d.s(NAME);
        c.loose = d.u(NUM) != 0;
        c.body = d.f();
        c.frames = d.u(NUM);
        for (int i = d.u(NUM); i > 0; i--) {
            Actor a = new Actor();
            a.name = d.s(NAME);
            a.from = d.u(NUM);
            a.frames = d.u(NUM);
            a.c = new Chan[d.u(NUM)];
            for (int k = 0; k < a.c.length; k++) {
                a.c[k] = Chan.read(d, 5);
            }
            c.actors.put(a.name, a);
        }
        List<Chan[]> kept = new ArrayList<>();
        c.tracks = new Track[d.u(NUM)];
        for (int i = 0; i < c.tracks.length; i++) {
            Track t = c.tracks[i] = new Track();
            t.mat = d.u(NUM);
            t.geo = d.u(NUM);
            t.owner = d.s(NAME);
            t.order = d.f();
            t.from = d.u(WHEN);
            t.frames = d.u(WHEN);
            JwGl.Mat m = JwGl.mat(t.mat);
            JwGl.Geo g = JwGl.geo(t.geo);
            List<Group> gs = new ArrayList<>();
            t.still = true;
            for (int k = d.u(NUM); k > 0; k--) {
                String u = d.s(NAME);
                int ref = d.u(REF);
                Chan[] ch;
                if (ref > 0) {
                    ch = kept.get(ref - 1);
                } else {
                    ch = new Chan[d.u(NUM)];
                    int kind = kind(u);
                    for (int j = 0; j < ch.length; j++) {
                        ch[j] = Chan.read(d, kind);
                    }
                    for (int j = 0; j + 12 <= ch.length; j += 12) {
                        if (ch[j + 6] == null) {
                            Chan.cross(ch, j);
                        }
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
        c.ribbons = new Ribbon[d.u(NUM)];
        for (int i = 0; i < c.ribbons.length; i++) {
            Ribbon r = c.ribbons[i] = new Ribbon();
            r.red = d.u(NUM) != 0;
            r.dagger = d.u(NUM) != 0;
            r.seed = d.f();
            r.life = d.f();
            int n = d.u(NUM);
            r.frame = new int[n];
            r.s = new float[n][10];
            r.cut = new boolean[n];
            int[] l = {};
            for (int k = 0; k < n; k++) {
                l = line(d, RIBBON, 0x7ff, l);
                r.frame[k] = l[0];
                for (int j = 0; j < 10; j++) {
                    r.s[k][j] = l[j + 1] / 1024f;
                }
                r.cut[k] = l[11] != 0;
            }
        }
        c.lamps = new Lamp[d.u(NUM)][];
        int[][] old = {};
        for (int i = 0; i < c.lamps.length; i++) {
            Lamp[] l = c.lamps[i] = new Lamp[d.u(LIGHT)];
            int[][] now = new int[l.length][7];
            for (int k = 0; k < l.length; k++) {
                int[] v = now[k];
                for (int j = 0; j < 7; j++) {
                    v[j] = d.z(LIGHT + 1 + j, 0) + (k < old.length ? old[k][j] : 0);
                }
                Lamp q = l[k] = new Lamp();
                q.x = v[0] / 200f - 128;
                q.y = v[1] / 200f - 128;
                q.z = v[2] / 200f - 128;
                q.R = v[3] / 8f;
                q.r = v[4] / 40f;
                q.g = v[5] / 40f;
                q.b = v[6] / 40f;
            }
            old = now;
        }
        c.wisps = new Wisp[d.u(NUM)];
        int[] v = {};
        for (int i = 0; i < c.wisps.length; i++) {
            Wisp w = c.wisps[i] = new Wisp();
            v = line(d, WISP, 0x3c0f, v);
            w.t = v[0] / 1000f;
            w.x = v[1] / 100f;
            w.y = v[2] / 100f;
            w.z = v[3] / 100f;
            w.vx = v[4] / 75f;
            w.vy = v[5] / 75f;
            w.vz = v[6] / 75f;
            w.s = v[7] / 500f;
            w.life = v[8] / 250f;
            w.hot = v[9] / 100f;
            w.to = v.length > 10;
            if (w.to) {
                w.tx = v[10] / 100f;
                w.ty = v[11] / 100f;
                w.tz = v[12] / 100f;
                w.sp = v[13] / 100f;
            }
        }
        c.dusts = new Dust[d.u(NUM)];
        v = new int[0];
        for (int i = 0; i < c.dusts.length; i++) {
            Dust w = c.dusts[i] = new Dust();
            v = line(d, DUST, 0xf8e0f, v);
            w.t = v[0] / 1000f;
            w.x = v[1] / 100f;
            w.y = v[2] / 100f;
            w.z = v[3] / 100f;
            w.vx = v[4] / 75f;
            w.vy = v[5] / 75f;
            w.vz = v[6] / 75f;
            w.s = v[7] / 500f;
            w.life = v[8] / 250f;
            w.r = v[9] / 200f;
            w.g = v[10] / 200f;
            w.b = v[11] / 200f;
            w.a = v[12] / 200f;
            w.grow = v[13] / 250f;
            w.rise = v[14] / 250f;
            w.att = v.length > 15;
            if (w.att) {
                w.ax = v[15] / 100f;
                w.ay = v[16] / 100f;
                w.az = v[17] / 100f;
                w.attS = v[18] / 100f;
                w.sw = v[19] / 100f;
            }
        }
        c.chunks = new Chunk[d.u(NUM)];
        v = new int[0];
        for (int i = 0; i < c.chunks.length; i++) {
            Chunk w = c.chunks[i] = new Chunk();
            v = line(d, CHUNK, 0xf, v);
            w.t = v[0] / 1000f;
            w.x = v[1] / 100f;
            w.y = v[2] / 100f;
            w.z = v[3] / 100f;
            w.vx = v[4] / 75f;
            w.vy = v[5] / 75f;
            w.vz = v[6] / 75f;
            w.s = v[7] / 1000f;
            w.life = v[8] / 250f;
            w.blood = v[9] != 0;
        }
        c.kinds = new int[d.u(NUM)];
        c.events = new float[c.kinds.length][];
        for (int i = 0; i < c.kinds.length; i++) {
            c.kinds[i] = d.u(EVENT);
            c.events[i] = new float[d.u(EVENT + 1)];
            for (int k = 0; k < c.events[i].length; k++) {
                c.events[i][k] = d.f();
            }
        }
        return c;
    }

    private static int kind(String u) {
        return switch (u) {
            case "uB" -> 0;
            case "=m" -> 1;
            case "~aP" -> 2;
            case "~aK" -> 3;
            default -> u.charAt(0) == '~' ? 4 : 6;
        };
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
