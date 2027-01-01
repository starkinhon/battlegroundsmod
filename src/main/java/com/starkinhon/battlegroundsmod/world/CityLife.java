// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.starkinhon.battlegroundsmod.npc.PedestreLook;

// The life of the new Shibuya (ShibuyaCity), the same on the server and on every screen without a word between them: where each of its
// ~1800 people is, is a sum on the world's clock (tools/mundo/shibuya/gente.py drew the ways from the city's own blocks). So the client
// draws the whole crowd at once from the clock alone, and the server makes a real one (npc/CityCrowd) exactly where that person already was.
// - The walkers go round closed ways, everybody on a way at one pace: nobody walks through anybody.
// - The scramble: everybody waits at the corners in rows; when the lights open for those on foot, places are traded between corners.
// The other places made from zero (world/Lugar) have theirs in the same way, each with its own people (24 skins painted for the place by
// tools/mundo/lugar/roupas.py); their ways go up and down stairs and bridges.
// All in the city's own blocks: x east, y 1 the street's top, z south, from the scramble's middle.
public final class CityLife {
    public static final String SHIBUYA = "shibuya";
    // the lights: north and south, then east and west, then everybody on foot (seconds)
    public static final double CYCLE = 46, FEET = 31, FEET_END = 44;
    public static final int LOOKS = 48;
    private static final int CROSSERS = 380, TURNS = 16;
    private static final java.util.Map<String, CityLife> ALL = new java.util.concurrent.ConcurrentHashMap<>();

    // One closed way: people first..first+n-1 of the crowd are on it.
    public static final class Loop {
        public final int first, n;
        public final double y, y1, speed, length, x0, z0, x1, z1;
        final double[] px, py, pz, at, start;

        Loop(JsonObject o, int first) {
            this.first = first;
            y = o.get("y").getAsDouble();
            speed = o.get("v").getAsDouble();
            double[] p = doubles(o.getAsJsonArray("p"));
            int k = p.length / 2;
            y1 = y;
            px = new double[k + 1];
            py = new double[k + 1];
            java.util.Arrays.fill(py, y);
            pz = new double[k + 1];
            at = new double[k + 1];
            double a = 1e9, b = 1e9, c = -1e9, d = -1e9;
            for (int i = 0; i <= k; i++) {
                px[i] = p[i % k * 2];
                pz[i] = p[i % k * 2 + 1];
                if (i > 0) {
                    at[i] = at[i - 1] + Math.hypot(px[i] - px[i - 1], pz[i] - pz[i - 1]);
                }
                a = Math.min(a, px[i]);
                b = Math.min(b, pz[i]);
                c = Math.max(c, px[i]);
                d = Math.max(d, pz[i]);
            }
            x0 = a;
            z0 = b;
            x1 = c;
            z1 = d;
            length = at[k];
            start = doubles(o.getAsJsonArray("s"));
            n = start.length;
        }

        // A place's way: how far apart the people are, then x, y, z of each corner.
        Loop(double[] q, int first, Random r) {
            this.first = first;
            int k = q.length / 3;
            px = new double[k + 1];
            py = new double[k + 1];
            pz = new double[k + 1];
            at = new double[k + 1];
            double a = 1e9, b = 1e9, c = -1e9, d = -1e9, e = 1e9, f = -1e9;
            for (int i = 0; i <= k; i++) {
                px[i] = q[i % k * 3 + 1];
                py[i] = q[i % k * 3 + 2];
                pz[i] = q[i % k * 3 + 3];
                if (i > 0) {
                    at[i] = at[i - 1] + Math.max(1e-3, Math.hypot(px[i] - px[i - 1], pz[i] - pz[i - 1]));
                }
                a = Math.min(a, px[i]);
                b = Math.min(b, pz[i]);
                c = Math.max(c, px[i]);
                d = Math.max(d, pz[i]);
                e = Math.min(e, py[i]);
                f = Math.max(f, py[i]);
            }
            x0 = a;
            z0 = b;
            x1 = c;
            z1 = d;
            y = e;
            y1 = f;
            length = at[k];
            speed = 1.2 + r.nextDouble() * 0.5;
            n = Math.max(1, (int) (length / q[0]));
            start = new double[n];
            for (int i = 0; i < n; i++) {
                start[i] = length / n * (i + r.nextDouble() * 0.6);
            }
        }
    }

    // Where somebody is now. yaw: the way they face, atan2(dx, dz). speed 0: standing. stride: the walk's own phase, radians.
    public static final class Spot {
        public double x, y, z, yaw, speed, stride;
    }

    public final JsonObject json;
    public final List<Loop> loops = new ArrayList<>();
    public final double[][] still;
    public final int walkers, count;
    private final double[] slotX, slotZ;
    // who stands where at the start of each of the 16 turns of the lights (the trades of the first 8 undone by the last 8)
    private final int[][] turn = new int[TURNS + 1][];

    public final String name;
    // null: the new Shibuya
    public final Lugar place;
    public final int looks;

    private CityLife(String name) throws IOException {
        this.name = name;
        place = name.equals(SHIBUYA) ? null : Lugar.named(name);
        looks = place == null ? LOOKS : PedestreLook.PLACE_LOOKS;
        try (Reader r = new InputStreamReader(CityLife.class.getResourceAsStream("/assets/soulsbattlegrounds/" + (place == null ? "cidade/" : "lugares/") + name + ".json"),
                StandardCharsets.UTF_8)) {
            json = new Gson().fromJson(r, JsonObject.class);
        }
        if (place != null) {
            Random r = new Random(name.hashCode());
            int n = 0;
            for (JsonElement e : json.getAsJsonArray("voltas")) {
                Loop l = new Loop(doubles(e.getAsJsonArray()), n, r);
                loops.add(l);
                n += l.n;
            }
            walkers = n;
            JsonArray s = json.getAsJsonArray("parados");
            still = new double[s.size()][];
            for (int i = 0; i < still.length; i++) {
                still[i] = doubles(s.get(i).getAsJsonArray());
            }
            slotX = slotZ = new double[0];
            count = walkers + still.length;
            return;
        }
        JsonObject g = json.getAsJsonObject("gente");
        int n = 0;
        for (JsonElement e : g.getAsJsonArray("voltas")) {
            Loop l = new Loop(e.getAsJsonObject(), n);
            loops.add(l);
            n += l.n;
        }
        walkers = n;
        JsonArray s = g.getAsJsonArray("parados");
        still = new double[s.size()][];
        for (int i = 0; i < still.length; i++) {
            still[i] = doubles(s.get(i).getAsJsonArray());
        }
        List<double[]> slots = new ArrayList<>();
        JsonArray corners = g.getAsJsonArray("cantos");
        for (int c = 0; c < corners.size(); c++) {
            for (JsonElement e : corners.get(c).getAsJsonArray()) {
                double[] p = doubles(e.getAsJsonArray());
                slots.add(new double[] {p[0], p[1], c});
            }
        }
        int m = slots.size(), people = Math.min(CROSSERS, m * 2 / 3);
        slotX = new double[m];
        slotZ = new double[m];
        for (int i = 0; i < m; i++) {
            slotX[i] = slots.get(i)[0];
            slotZ[i] = slots.get(i)[1];
        }
        count = walkers + still.length + people;
        Random r = new Random(77);
        int[][] trade = new int[TURNS / 2][];
        for (int k = 0; k < trade.length; k++) {
            int[] t = trade[k] = new int[m];
            for (int i = 0; i < m; i++) {
                t[i] = i;
            }
            for (int i = 0; i < m; i++) {
                for (int tries = 0; t[i] == i && tries < 14; tries++) {
                    int j = r.nextInt(m);
                    if (t[j] == j && slots.get(i)[2] != slots.get(j)[2] && Math.hypot(slotX[i] - slotX[j], slotZ[i] - slotZ[j]) < 42) {
                        t[i] = j;
                        t[j] = i;
                    }
                }
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            order.add(i);
        }
        java.util.Collections.shuffle(order, r);
        // the places by the curb fill first
        order.sort(java.util.Comparator.comparingInt(i -> (int) (Math.hypot(slotX[i], slotZ[i]) / 2.6)));
        turn[0] = new int[people];
        for (int i = 0; i < people; i++) {
            turn[0][i] = order.get(i);
        }
        for (int k = 0; k < TURNS; k++) {
            turn[k + 1] = new int[people];
            int[] t = trade[k < TURNS / 2 ? k : TURNS - 1 - k];
            for (int i = 0; i < people; i++) {
                turn[k + 1][i] = t[turn[k][i]];
            }
        }
    }

    private static double[] doubles(JsonArray a) {
        double[] d = new double[a.size()];
        for (int i = 0; i < d.length; i++) {
            d[i] = a.get(i).getAsDouble();
        }
        return d;
    }

    public static CityLife of(String name) {
        return ALL.computeIfAbsent(name, k -> {
            try {
                return new CityLife(k);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    // The crowd is made of these many looks (each drawn all at once), every kind of person among them.
    public int look(int person) {
        return lookOf(lookIndex(person));
    }

    public int lookOf(int k) {
        if (place != null) {
            return PedestreLook.ofPlace(place.biome, k);
        }
        Random r = new Random(k * 7919L + 5);
        return PedestreLook.make(k < PedestreLook.TYPES ? k : PedestreLook.pickType(r, k % 2 == 0), r.nextInt() & 0xFFFFFF);
    }

    public int lookIndex(int person) {
        return Math.floorMod(person * 0x9E3779B1 >>> 7, looks);
    }

    // Everybody at a time in seconds of the world's clock.
    public void at(int person, double t, Spot o) {
        if (person < walkers) {
            int a = 0, b = loops.size() - 1;
            while (a < b) {
                int m = (a + b + 1) >>> 1;
                if (loops.get(m).first <= person) {
                    a = m;
                } else {
                    b = m - 1;
                }
            }
            walk(loops.get(a), person, t, o);
        } else if (person < walkers + still.length) {
            double[] s = still[person - walkers];
            o.x = s[0];
            o.y = s[1];
            o.z = s[2];
            o.yaw = s[3];
            o.speed = o.stride = 0;
        } else {
            cross(person - walkers - still.length, t, o);
        }
    }

    public void walk(Loop l, int person, double t, Spot o) {
        double s = (l.start[person - l.first] + l.speed * t) % l.length;
        int i = 1;
        while (i < l.at.length - 1 && l.at[i] < s) {
            i++;
        }
        double len = l.at[i] - l.at[i - 1], k = (s - l.at[i - 1]) / len, dx = (l.px[i] - l.px[i - 1]) / len, dz = (l.pz[i] - l.pz[i - 1]) / len;
        o.x = l.px[i - 1] + (l.px[i] - l.px[i - 1]) * k;
        double up = l.py[i] - l.py[i - 1];
        // a step is taken in the middle of the block
        o.y = l.py[i - 1] + up * (Math.abs(up) > 0.3 ? Math.max(0, Math.min(1, (k - 0.3) / 0.4)) : k);
        o.z = l.pz[i - 1] + (l.pz[i] - l.pz[i - 1]) * k;
        // the body turns over the last bit before a corner, not at once
        double left = l.at[i] - s;
        if (left < 0.4) {
            int j = i == l.at.length - 1 ? 1 : i + 1;
            double ln = l.at[j] - l.at[j - 1], ex = (l.px[j] - l.px[j - 1]) / ln, ez = (l.pz[j] - l.pz[j - 1]) / ln, q = 1 - left / 0.4;
            dx += (ex - dx) * q;
            dz += (ez - dz) * q;
        }
        o.yaw = Math.atan2(dx, dz);
        o.speed = l.speed;
        o.stride = s * 4.6 % (Math.PI * 2);
    }

    private void cross(int i, double t, Spot o) {
        double n = Math.floor(t / CYCLE), in = t - n * CYCLE;
        int k = (int) Math.floorMod((long) n, (long) TURNS), a = turn[k][i], b = turn[k + 1][i];
        double x0 = slotX[a], z0 = slotZ[a], x1 = slotX[b], z1 = slotZ[b], d = Math.hypot(x1 - x0, z1 - z0);
        double h = (i * 0.6180339887) % 1, begin = FEET + 0.3 + h * 1.9, f = 0, v = 0;
        if (a != b && in > begin) {
            v = Math.max(2.1 + 0.8 * ((i * 0.7548776662) % 1), d / 11.6);
            f = Math.min(1, (in - begin) * v / d);
        }
        o.y = 1;
        boolean going = f > 0 && f < 1;
        // two who trade places keep to their own left
        double bow = going ? 0.5 * Math.sin(Math.PI * f) : 0;
        o.x = x0 + (x1 - x0) * f + (d > 0 ? (z1 - z0) / d * bow : 0);
        o.z = z0 + (z1 - z0) * f - (d > 0 ? (x1 - x0) / d * bow : 0);
        o.speed = going ? v : 0;
        o.stride = going ? f * d * 4.6 % (Math.PI * 2) : 0;
        o.yaw = going ? Math.atan2(x1 - x0, z1 - z0) : Math.atan2(-o.x, -o.z) + (h - 0.5) * 0.9;
    }

    // Who has the way: 0 north and south, 1 east and west, 2 everybody on foot, -1 nobody (all red). ending: the light is about to change.
    public static int phase(double t) {
        t = ((t % CYCLE) + CYCLE) % CYCLE;
        return t < 14 ? 0 : t < 16 ? -1 : t < 29 ? 1 : t < FEET ? -1 : t < FEET_END ? 2 : -1;
    }

    public static boolean ending(double t) {
        t = ((t % CYCLE) + CYCLE) % CYCLE;
        return t > 11.5 && t < 14 || t > 26.5 && t < 29 || t > 40 && t < FEET_END;
    }
}
