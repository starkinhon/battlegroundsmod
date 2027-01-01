// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.starkinhon.battlegroundsmod.world.CityLife;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

// The new Shibuya's cars: the avenues' ways, each car keeping its distance, stopping at the lights, for somebody on the road and before
// a hole. Only a picture on each screen (nobody is run over); stepped at the game's own pace and drawn between two steps.
final class CityTraffic {
    static final class Car {
        final Way way;
        double s, before, v, max;
        int kind;
        boolean shown = true;
        float block, sky;

        Car(Way way) {
            this.way = way;
        }
    }

    static final class Way {
        double[][] p;
        final List<double[]> stops = new ArrayList<>();
        final List<Car> cars = new ArrayList<>();
        double playerAt = 1e9;
        // the first broken bit of road ahead, looked for a little at a time
        final java.util.BitSet broken = new java.util.BitSet();
        int look;
    }

    static final List<Way> WAYS = new ArrayList<>();
    private static final Random R = new Random(7);

    private CityTraffic() {
    }

    static void build(CityLife life) {
        WAYS.clear();
        if (life.place != null) {
            return;
        }
        JsonArray a = life.json.getAsJsonArray("ruas");
        double[][] s = new double[a.size()][];
        for (int i = 0; i < s.length; i++) {
            JsonArray r = a.get(i).getAsJsonArray();
            s[i] = new double[r.size()];
            for (int k = 0; k < s[i].length; k++) {
                s[i][k] = r.get(k).getAsDouble();
            }
        }
        double end = life.json.get("raio").getAsDouble() - 6;
        WAYS.add(through(s[0], s[4], 0, end));
        WAYS.add(through(s[4], s[0], 0, end));
        WAYS.add(through(s[3], s[2], 1, end));
        WAYS.add(through(s[2], s[3], 1, end));
        WAYS.add(through(s[1], s[3], 1, end));
        for (Way w : WAYS.subList(2, 5)) {
            for (int i = 0; i < w.p.length; i++) {
                if (Math.abs(w.p[i][0] - 96.5) < 1) {
                    w.stops.add(new double[] {i - 11, 1});
                    break;
                }
            }
        }
        for (int d = -1; d <= 1; d += 2) {
            Way w = new Way();
            int n = (int) end * 2 + 1;
            w.p = new double[n][];
            for (int i = 0; i < n; i++) {
                w.p[i] = new double[] {96.5 + d * 3.2, (d < 0 ? i - end : end - i) + 0.5};
            }
            w.stops.add(new double[] {d < 0 ? end - 9 : end - 30, 0});
            WAYS.add(w);
        }
        for (Way w : WAYS) {
            double at = 2;
            while (at < w.p.length - 8) {
                Car c = new Car(w);
                c.kind = CityVehicles.FLEET[R.nextInt(CityVehicles.FLEET.length)];
                c.s = c.before = at;
                c.max = 7 + R.nextDouble() * 2.5;
                w.cars.add(c);
                at += CityVehicles.LENGTH[c.kind] + 5 + R.nextDouble() * 30;
            }
        }
    }

    // In by one avenue, across the scramble, out by another; all drive on the left.
    private static Way through(double[] a, double[] b, int light, double end) {
        List<double[]> p = new ArrayList<>();
        double la = Math.hypot(a[2] - a[0], a[3] - a[1]), lb = Math.hypot(b[2] - b[0], b[3] - b[1]);
        la = Math.min(la, end / Math.max(Math.abs(a[2] - a[0]), Math.abs(a[3] - a[1])) * la);
        lb = Math.min(lb, end / Math.max(Math.abs(b[2] - b[0]), Math.abs(b[3] - b[1])) * lb);
        for (double t = la; t > 8; t--) {
            p.add(side(a, t, a[4] * 0.5));
        }
        for (double t = 8; t < lb; t++) {
            p.add(side(b, t, -b[4] * 0.5));
        }
        Way w = new Way();
        w.p = new double[p.size()][];
        for (int i = 0; i < w.p.length; i++) {
            double x = 0, z = 0;
            for (int k = -9; k <= 9; k++) {
                double[] q = p.get(Math.max(0, Math.min(p.size() - 1, i + k)));
                x += q[0];
                z += q[1];
            }
            w.p[i] = new double[] {x / 19 + 0.5, z / 19 + 0.5};
        }
        w.stops.add(new double[] {la - 31.5, light});
        return w;
    }

    private static double[] side(double[] s, double t, double o) {
        double l = Math.hypot(s[2] - s[0], s[3] - s[1]), x = (s[2] - s[0]) / l, z = (s[3] - s[1]) / l;
        return new double[] {s[0] + x * t - z * o, s[1] + z * t + x * o};
    }

    static void tick(ClientLevel level, BlockPos o, Player player, double t) {
        int phase = CityLife.phase(t);
        boolean ending = CityLife.ending(t);
        double px = player.getX() - o.getX(), pz = player.getZ() - o.getZ();
        boolean street = Math.abs(player.getY() - o.getY() - 1) < 2.5;
        double dt = 0.05;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (Way w : WAYS) {
            w.playerAt = 1e9;
            for (int i = 0; street && i < w.p.length; i++) {
                if (Math.abs(w.p[i][0] - px) < 1.7 && Math.abs(w.p[i][1] - pz) < 1.7) {
                    w.playerAt = i;
                    break;
                }
            }
            for (int k = 0; k < 24; k++) {
                w.look = (w.look + 1) % w.p.length;
                double[] q = w.p[w.look];
                m.set(o.getX() + q[0], o.getY(), o.getZ() + q[1]);
                w.broken.set(w.look, level.hasChunk(m.getX() >> 4, m.getZ() >> 4)
                        && (level.getBlockState(m).isAir() || !level.getBlockState(m.above()).getCollisionShape(level, m.above()).isEmpty()));
            }
            List<Car> cars = w.cars;
            cars.sort((a, b) -> Double.compare(b.s, a.s));
            for (int i = 0; i < cars.size(); i++) {
                Car c = cars.get(i);
                c.before = c.s;
                double half = CityVehicles.LENGTH[c.kind] / 2, front = c.s + half, room = 1e9;
                if (i > 0) {
                    Car a = cars.get(i - 1);
                    room = a.s - CityVehicles.LENGTH[a.kind] / 2 - 1.8 - front;
                }
                for (double[] stop : w.stops) {
                    if ((phase != (int) stop[1] || ending) && front <= stop[0] + 0.6) {
                        room = Math.min(room, stop[0] - front);
                    }
                }
                if (w.playerAt > c.s && w.playerAt < 1e8) {
                    room = Math.min(room, w.playerAt - 1.5 - front);
                }
                int hole = w.broken.nextSetBit((int) Math.max(0, c.s));
                if (hole >= 0) {
                    room = Math.min(room, hole - 1 - front);
                }
                c.shown = hole < 0 || hole > c.s + half - 0.5;
                double want = Math.min(c.max, Math.max(0, room) * 1.1);
                c.v += Math.max(-9 * dt, Math.min(3.4 * dt, want - c.v));
                c.s += Math.max(0, c.v) * dt;
            }
            // out at the city's edge, in again at the other end
            if (!cars.isEmpty()) {
                Car first = cars.get(0), last = cars.get(cars.size() - 1);
                if (first.s > w.p.length - 3) {
                    if (last.s > 14) {
                        first.s = first.before = 1;
                        first.kind = CityVehicles.FLEET[R.nextInt(CityVehicles.FLEET.length)];
                        first.v = 5;
                    } else {
                        first.s = Math.min(first.s, w.p.length - 2);
                    }
                }
            }
        }
    }

    static List<double[]> parked(CityLife life) {
        List<double[]> l = new ArrayList<>();
        if (life.place != null) {
            return l;
        }
        for (JsonElement e : life.json.getAsJsonArray("carros")) {
            JsonArray a = e.getAsJsonArray();
            l.add(new double[] {a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble(), a.get(3).getAsDouble(),
                    CityVehicles.FLEET[6 + a.get(4).getAsInt()]});
        }
        return l;
    }
}
