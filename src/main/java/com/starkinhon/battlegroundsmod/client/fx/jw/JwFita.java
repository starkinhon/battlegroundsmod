// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

// The trail a blade leaves: a ribbon between its base and its tip, round even when the turn is fast (preview 80z.js).
final class JwFita {
    private static final int SAMPLES = 26, STEPS = 5, ACROSS = 6, ROWS = SAMPLES * STEPS + 1;

    // base, tip and middle of who swings, in the scene; t: how old; l: how much of the ribbon came before
    record Sample(float[] b, float[] p, float[] c, float t, float w, float l, int n, boolean cut) {
    }

    private JwFita() {
    }

    // A ribbon that is being made here, in the world.
    static final class Live {
        final boolean red;
        final float life;
        private final List<Sample> s = new ArrayList<>();
        private float len;
        private boolean cut = true;

        Live(boolean red, float life) {
            this.red = red;
            this.life = life;
        }

        void cut() {
            cut = true;
        }

        void step(float dt) {
            for (int i = 0; i < s.size(); i++) {
                Sample q = s.get(i);
                s.set(i, new Sample(q.b, q.p, q.c, q.t + dt, q.w, q.l, q.n, q.cut));
            }
            while (!s.isEmpty() && s.get(s.size() - 1).t > life) {
                s.remove(s.size() - 1);
            }
        }

        private double ox, oy, oz;
        private boolean placed;

        void add(Vec3 base, Vec3 tip, Vec3 mid, float w) {
            if (!placed || s.isEmpty()) {
                ox = Math.floor(base.x);
                oy = Math.floor(base.y);
                oz = Math.floor(base.z);
                placed = true;
            }
            float[] b = f(base), p = f(tip), c = f(mid);
            Sample o = s.isEmpty() ? null : s.get(0);
            if (o != null && !cut) {
                len += dist(o.p, p);
            }
            s.add(0, new Sample(b, p, c, 0, w, len, cut || o == null ? 0 : o.n + 1, cut));
            cut = false;
            while (s.size() > SAMPLES + 1) {
                s.remove(s.size() - 1);
            }
        }

        private float[] f(Vec3 v) {
            return new float[] {(float) (v.x - ox), (float) (v.y - oy), (float) (v.z - oz)};
        }

        void draw(float seed) {
            if (s.size() > 1) {
                JwFita.draw(new JwGl.Scene().at(ox, oy, oz, 0), s, life, red, seed);
            }
        }
    }

    static void recorded(JwPlay play, ClientLevel level, JwClip.Ribbon r, float f) {
        int n = r.frame.length;
        if (n < 2 || f < r.frame[0] || f - r.frame[n - 1] > r.life * JwClip.FPS) {
            return;
        }
        int last = n - 1;
        float end = Math.min(f, play.quiet());
        while (last > 0 && r.frame[last] > end) {
            last--;
        }
        List<Sample> s = new ArrayList<>();
        float up = Float.NaN;
        for (int i = last; i >= 0 && s.size() <= SAMPLES; i--) {
            float age = (f - r.frame[i]) / JwClip.FPS;
            if (age > r.life) {
                break;
            }
            float[] q = r.s[i];
            if (Float.isNaN(up)) {
                Vec3 p = play.point(level, q[6], 0, q[8]);
                up = (float) (p.y - play.s.y);
            }
            s.add(new Sample(at(play, q, 0, up), at(play, q, 3, up), at(play, q, 6, up), age, q[9], r.len(i), r.run(i), r.cut[i]));
        }
        if (s.size() > 1) {
            draw(play.s, s, r.life, r.red, r.seed);
            if (play.blow()) {
                JwGl.light(JwGl.last);
            }
        }
    }

    private static float[] at(JwPlay p, float[] q, int i, float up) {
        return new float[] {q[i], q[i + 1] + up, (float) p.warp(q[i + 2])};
    }

    static float dist(float[] a, float[] b) {
        float x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    private static void spline(float[] a, float[] b, float[] c, float[] d, float t, float[] o) {
        float t2 = t * t, t3 = t2 * t;
        for (int k = 0; k < 3; k++) {
            o[k] = .5f * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t2 + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t3);
        }
    }

    // a fast turn goes round the body instead of cutting across it
    private static void arc(float[] a, float[] b, float[] c, float[] d, float[] ca, float[] cb, float t, float[] o) {
        float xa = b[0] - ca[0], za = b[2] - ca[2], xb = c[0] - cb[0], zb = c[2] - cb[2];
        float ra = (float) Math.hypot(xa, za), rb = (float) Math.hypot(xb, zb);
        double A = Math.atan2(xa, za), D = Math.atan2(xb, zb) - A;
        D -= 2 * Math.PI * Math.round(D / (2 * Math.PI));
        if (ra < .5f || rb < .5f || Math.abs(D) < .45) {
            spline(a, b, c, d, t, o);
            return;
        }
        float R = ra + (rb - ra) * t;
        double q = A + D * t;
        o[0] = ca[0] + (cb[0] - ca[0]) * t + (float) Math.sin(q) * R;
        o[1] = b[1] + (c[1] - b[1]) * t;
        o[2] = ca[2] + (cb[2] - ca[2]) * t + (float) Math.cos(q) * R;
    }

    private static void draw(JwGl.Scene sc, List<Sample> s, float life, boolean red, float seed) {
        float[] P = new float[ROWS * ACROSS * 3], A = new float[ROWS * ACROSS * 4], a = new float[3], b = new float[3];
        int n = s.size(), row = 0;
        for (int i = 0; i < n - 1; i++) {
            Sample s1 = s.get(i), s2 = s.get(i + 1), s0 = i > 0 && !s.get(i - 1).cut ? s.get(i - 1) : s1, s3 = i + 2 < n && !s2.cut ? s.get(i + 2) : s2;
            float v = s1.cut ? 0 : Math.min(1, dist(s1.p, s2.p) / Math.max(s2.t - s1.t, .008f) / 9);
            for (int k = 0; k < STEPS; k++) {
                float t = k / (float) STEPS;
                arc(s0.b, s1.b, s2.b, s3.b, s1.c, s2.c, t, a);
                arc(s0.p, s1.p, s2.p, s3.p, s1.c, s2.c, t, b);
                put(P, A, row++, a, b, (s1.t + (s2.t - s1.t) * t) / life, s1.l + (s2.l - s1.l) * t,
                        v * (s1.w + (s2.w - s1.w) * t) * Math.min(1, (s1.n + (s2.n - s1.n) * t) / 2.2f));
            }
        }
        Sample e = s.get(n - 1);
        while (row < ROWS) {
            put(P, A, row++, e.b, e.p, e.t / life, e.l, 0);
        }
        JwGl.Draw d = JwGl.add("fita", sc);
        d.live = new float[][] {P, A};
        d.set("uCr", red ? 1 : 0);
        d.set("uSd", seed);
    }

    private static void put(float[] P, float[] A, int row, float[] b, float[] p, float t, float l, float w) {
        for (int j = 0; j < ACROSS; j++) {
            float y = j / (ACROSS - 1f);
            int i = row * ACROSS + j;
            for (int k = 0; k < 3; k++) {
                P[i * 3 + k] = b[k] + (p[k] - b[k]) * y;
            }
            A[i * 4] = t;
            A[i * 4 + 1] = y;
            A[i * 4 + 2] = l;
            A[i * 4 + 3] = w;
        }
    }
}
