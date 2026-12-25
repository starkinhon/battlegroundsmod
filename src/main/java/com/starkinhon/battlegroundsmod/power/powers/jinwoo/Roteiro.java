// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The server's half of a recording (fx/jw/roteiros.bin, made by tools/jinwoo/port with the clips): who is where at each moment, when
// each blow lands, who is thrown and how, and what opens in the ground.
public final class Roteiro {
    static final int HIT = 0, THROW = 1, CRATER = 2, CRACK = 3, DIG = 4;

    // f[0] is always the second it happens
    record Event(int kind, float[] f) {
        float t() {
            return f[0];
        }

        int foe() {
            return (int) f[1];
        }
    }

    static final class Path {
        int from, frames;
        int[][] t;
        float[][] v;

        float get(int k, double seconds) {
            double f = Math.max(0, Math.min(frames - 1, seconds * 60 - from));
            int[] a = t[k];
            float[] q = v[k];
            if (a == null) {
                return q[0];
            }
            int n = a.length - 1;
            if (f <= a[0]) {
                return q[0];
            }
            if (f >= a[n]) {
                return q[n];
            }
            int lo = 0, hi = n;
            while (hi - lo > 1) {
                int m = lo + hi >> 1;
                if (a[m] <= f) {
                    lo = m;
                } else {
                    hi = m;
                }
            }
            return q[lo] + (q[hi] - q[lo]) * (float) ((f - a[lo]) / (a[hi] - a[lo]));
        }
    }

    final String name;
    final float body, seconds;
    final Map<String, Path> paths = new HashMap<>();
    final List<Event> events = new ArrayList<>();

    private Roteiro(String name, float body, float seconds) {
        this.name = name;
        this.body = body;
        this.seconds = seconds;
    }

    Path foe(int i) {
        return paths.get("F" + i);
    }

    // how far the first opponent was
    double far() {
        Path p = foe(0);
        return p == null ? 0 : Math.hypot(p.get(0, 0), p.get(2, 0));
    }

    private static Map<String, Roteiro> all;

    static synchronized Roteiro get(String name) {
        if (all == null) {
            all = new HashMap<>();
            try (InputStream in = Roteiro.class.getResourceAsStream("/assets/" + BattlegroundsMod.MODID + "/fx/jw/roteiros.bin")) {
                read(ByteBuffer.wrap(in.readAllBytes()));
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("Jinwoo's moves could not be read", e);
            }
        }
        return all.get(name);
    }

    private static int v(ByteBuffer d) {
        int r = 0, s = 0, x;
        do {
            x = d.get();
            r |= (x & 127) << s;
            s += 7;
        } while ((x & 128) != 0);
        return r;
    }

    private static String s(ByteBuffer d) {
        byte[] b = new byte[v(d)];
        d.get(b);
        return new String(b, StandardCharsets.UTF_8);
    }

    private static void read(ByteBuffer d) {
        while (d.get() != 0) {
            String name = s(d);
            Roteiro r = new Roteiro(name, d.getFloat(), d.getFloat());
            for (int i = d.get(); i > 0; i--) {
                Path p = new Path();
                String who = s(d);
                p.from = v(d);
                p.frames = v(d);
                int m = d.get();
                p.t = new int[m][];
                p.v = new float[m][];
                for (int k = 0; k < m; k++) {
                    if (d.get() == 0) {
                        p.v[k] = new float[] {d.getFloat()};
                        continue;
                    }
                    int n = v(d);
                    float lo = d.getFloat(), range = d.getFloat();
                    p.t[k] = new int[n];
                    p.v[k] = new float[n];
                    for (int j = 0, a = 0; j < n; j++) {
                        p.t[k][j] = a += v(d);
                    }
                    for (int j = 0, a = 0; j < n; j++) {
                        int z = v(d);
                        a += z >>> 1 ^ -(z & 1);
                        p.v[k][j] = lo + a / 65535f * range;
                    }
                }
                r.paths.put(who, p);
            }
            for (int n = v(d); n > 0; n--) {
                int kind = d.get();
                float[] f = new float[d.get()];
                for (int i = 0; i < f.length; i++) {
                    f[i] = d.getFloat();
                }
                r.events.add(new Event(kind, f));
            }
            r.events.sort((a, b) -> Float.compare(a.t(), b.t()));
            all.put(name, r);
        }
    }
}
