// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The run of the held Z (preview 81rush.js): the two lights braided round the way he went, the cuts all along it, and the way
// bursting from its start.
final class JwRush {
    private static final float STEP = .36f;

    private static final class Point {
        final Vec3 p;
        final float yaw, s;
        final Vec3[] o = new Vec3[2];

        Point(Vec3 p, float yaw, float s) {
            this.p = p;
            this.yaw = yaw;
            this.s = s;
            float dx = Mth.sin(yaw), dz = Mth.cos(yaw);
            for (int c = 0; c < 2; c++) {
                float f = c, ph = s * (c == 1 ? .335f : .39f) + f * 2.7f, a = 1 + .55f * Mth.sin(s * .12f + f * 2);
                o[c] = p.add(dz * Mth.cos(ph) * a, 1.35 + .85 * Mth.sin(ph) + .35 * Mth.sin(s * .21f + f), -dx * Mth.cos(ph) * a);
            }
        }
    }

    private static final class Run {
        final List<Point> way = new ArrayList<>();
        float front = -1, speed, stopT = -1, next, blown, lasca;
        boolean running = true, over;
        double born;
    }

    private static final Map<Integer, Run> RUNS = new HashMap<>();

    private JwRush() {
    }

    static void receive(int id, Vec3 pos, float[] f) {
        Run r = RUNS.get(id);
        switch ((int) f[0]) {
            case JwNet.RUSH_GO -> {
                RUNS.put(id, r = new Run());
                r.born = JwFx.clock();
                r.way.add(new Point(pos, f[1], 0));
                Entity e = JwFx.level().getEntity(id);
                if (e != null) {
                    JwBody.ghost(e, null, 0, .5f, Vec3.ZERO);
                }
            }
            case JwNet.RUSH_POINT -> {
                if (r == null) {
                    return;
                }
                for (int i = 2; i + 3 < f.length; i += 4) {
                    Point q = new Point(pos.add(f[i], f[i + 1], f[i + 2]), f[i + 3], r.way.get(r.way.size() - 1).s + STEP);
                    r.way.add(q);
                    pass(r, q);
                }
            }
            case JwNet.RUSH_STOP -> {
                if (r != null) {
                    r.running = false;
                    r.stopT = 0;
                }
            }
            case JwNet.RUSH_BURST -> {
                if (r != null) {
                    r.front = 0;
                    r.speed = f[2];
                }
            }
            case JwNet.RUSH_CUT -> {
                if (r != null) {
                    if (r.front < 0) {
                        RUNS.remove(id);
                    } else {
                        r.running = false;
                    }
                }
            }
            case JwNet.RUSH_GHOST -> {
                Entity e = JwFx.level().getEntity(id);
                if (e != null) {
                    JwBody.ghost(e, pos, f[1] + e.getYRot() * Mth.DEG_TO_RAD, .32f, new Vec3(Math.sin(f[1]), 0, Math.cos(f[1])).scale(2.4));
                }
            }
            default -> {
            }
        }
    }

    // A loose cut on the way: in the air, and what it lifts off the ground.
    private static void cut(Point q, float k) {
        Vec3 c = q.p.add(JwParts.rr(-1.9, 1.9), JwParts.rr(.3, 3.2), JwParts.rr(-1.9, 1.9));
        boolean red = JwParts.RND.nextBoolean();
        JwFx.slash(c, JwParts.rr(2.1, 4.7) * k, 0, red);
        if (JwParts.RND.nextFloat() < .4f) {
            JwLamps.boom(c, 1.8f, .22f, red ? JwLamps.RED : JwLamps.BLUE);
        }
        if (JwParts.RND.nextFloat() < .4f) {
            JwParts.dust(new Vec3(c.x, q.p.y + .4, c.z), new Vec3(JwParts.rr(-2, 2), JwParts.rr(1, 4), JwParts.rr(-2, 2)), JwParts.rr(.9, 1.8), JwParts.rr(.6, 1.1), 0x8F7A62, .4f);
        }
    }

    private static void pass(Run r, Point q) {
        r.next -= STEP;
        if (r.next <= 0) {
            r.next = 1.25f;
            cut(q, 1.15f);
        }
        float dx = Mth.sin(q.yaw), dz = Mth.cos(q.yaw);
        if (JwParts.RND.nextBoolean()) {
            JwParts.dust(q.p.add(JwParts.rr(-1, 1), .3, JwParts.rr(-1, 1)), new Vec3(dx * 7 + JwParts.rr(-2, 2), JwParts.rr(1, 4), dz * 7 + JwParts.rr(-2, 2)), JwParts.rr(.8, 1.7),
                    JwParts.rr(.5, .9), 0x8F7A62, .4f);
        }
        if (JwParts.RND.nextFloat() < .3f) {
            JwParts.wisp(q.p.add(0, JwParts.rr(.3, 1.6), 0), new Vec3(dx * 5, .5, dz * 5), JwParts.rr(.3, .6), JwParts.rr(.25, .45), 1);
        }
    }

    // One of the points going off.
    private static void burst(ClientLevel level, Point q) {
        Vec3 c = q.p.add(0, 1.2, 0);
        for (int i = 0; i < 3; i++) {
            JwFx.slash(c.add(JwParts.rr(-1.6, 1.6), JwParts.rr(0, 2), JwParts.rr(-1.6, 1.6)), JwParts.rr(2.4, 4.6), 0, JwParts.RND.nextBoolean());
            JwParts.dust(c, new Vec3(JwParts.rr(-7, 7), JwParts.rr(2, 8), JwParts.rr(-7, 7)), JwParts.rr(1.8, 3.2), JwParts.rr(.8, 1.5), 0x8F7A62, .45f);
        }
        JwFx.sparks(c, 14, 16);
        JwFx.dust(level, q.p, 8, 1, 11, 1.5f, false);
        JwLamps.boom(c, 6, .5f, JwParts.RND.nextBoolean() ? JwLamps.RED : JwLamps.BLUE);
        com.starkinhon.battlegroundsmod.client.fx.BnFx.shakeSure(.45f, c);
    }

    static boolean hidden(int id) {
        Run r = RUNS.get(id);
        return r != null && r.running;
    }

    static void tick(ClientLevel level) {
        RUNS.values().removeIf(r -> r.over || JwFx.clock() - r.born > 14);
        LocalPlayer me = Minecraft.getInstance().player;
        Run r = me == null ? null : RUNS.get(me.getId());
        if (r == null || !r.running) {
            return;
        }
        // his own way, on his own screen: he glides to the last point that came
        Vec3 to = r.way.get(r.way.size() - 1).p, p = me.position();
        if (to.distanceTo(p) < 30) {
            Vec3 n = p.lerp(to, .72);
            me.setPos(n.x, n.y, n.z);
            me.setDeltaMovement(Vec3.ZERO);
            me.fallDistance = 0;
        }
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        for (Run r : RUNS.values()) {
            int n = r.way.size();
            float len = r.way.get(n - 1).s;
            if (r.stopT >= 0) {
                r.stopT += dt;
            }
            if (r.front < 0 && n > 6) {
                float rate = r.running ? 95 : 95 * Math.max(0, 1 - r.stopT / .75f);
                for (r.lasca += rate * dt; r.lasca > 1; r.lasca--) {
                    cut(r.way.get(Math.min(n - 1, (int) (n * (1 - Math.pow(JwParts.RND.nextFloat(), 1.4))))), 1);
                }
            }
            if (r.front >= 0) {
                r.front += r.speed * dt;
                while (r.blown < n && r.way.get((int) r.blown).s <= r.front) {
                    burst(level, r.way.get((int) r.blown));
                    r.blown += 8;
                }
                if (r.front > len + 14) {
                    r.over = true;
                    continue;
                }
            }
            if (n < 4) {
                continue;
            }
            for (int c = 0; c < 2; c++) {
                ribbon(r, c, len, cam);
            }
            for (int i = 0; i < 12 && n > 10; i++) {
                Point q = r.way.get((int) ((i + .5) / 12 * n));
                if (q.s >= r.front) {
                    JwLamps.add(q.p.add(0, 1.5, 0), 7.5f, .85f, i % 2 == 1 ? JwLamps.RED : JwLamps.BLUE);
                }
            }
        }
    }

    private static void ribbon(Run r, int c, float len, Vec3 cam) {
        JwGl.Piece piece = JwGl.piece("rastro");
        int most = piece.geo.attrs[0].count / 2, n = Math.min(r.way.size(), most);
        Point first = r.way.get(0);
        double ox = Math.floor(first.p.x), oy = Math.floor(first.p.y), oz = Math.floor(first.p.z);
        float[] P = new float[most * 6], D = new float[most * 6], A = new float[most * 4];
        for (int i = 0; i < most; i++) {
            int j = Math.min(i, n - 1);
            Vec3 o = r.way.get(j).o[c], d = j == 0 ? r.way.get(1).o[c].subtract(o) : o.subtract(r.way.get(j - 1).o[c]);
            d = d.normalize();
            for (int k = 0; k < 2; k++) {
                int q = (i * 2 + k) * 3;
                P[q] = (float) (o.x - ox);
                P[q + 1] = (float) (o.y - oy);
                P[q + 2] = (float) (o.z - oz);
                D[q] = (float) d.x;
                D[q + 1] = (float) d.y;
                D[q + 2] = (float) d.z;
                A[(i * 2 + k) * 2] = r.way.get(j).s;
                A[(i * 2 + k) * 2 + 1] = k * 2 - 1;
            }
        }
        JwGl.Draw d = JwGl.add("rastro", new JwGl.Scene().at(ox, oy, oz, 0));
        d.live = new float[piece.geo.attrs.length][];
        for (int i = 0; i < piece.geo.attrs.length; i++) {
            String name = piece.geo.attrs[i].name;
            d.live[i] = name.equals("aD") ? D : name.equals("aA") ? A : P;
        }
        d.set("uCr", c);
        d.set("uSd", c * 9.1f);
        d.set("uHd", r.stopT < 0 ? len : len + 9 * Mth.clamp(r.stopT / .4f, 0, 1));
        d.set("uW", r.front);
    }

    static boolean active() {
        return !RUNS.isEmpty();
    }

    static void clear() {
        RUNS.clear();
    }
}
