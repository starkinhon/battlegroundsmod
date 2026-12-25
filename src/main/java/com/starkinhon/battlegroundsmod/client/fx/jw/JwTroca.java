// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Shift+Z (preview 99troca.js): both bodies come apart into threads of shadow, cross on the way, and each one comes out where the other was.
final class JwTroca {
    private static final float D = .13f, FADE = .34f;
    private static final List<Thread> THREADS = new ArrayList<>();
    private static final List<Swap> SWAPS = new ArrayList<>();
    // the thread's mesh and shader, out of the recording
    private static JwClip.Track mesh;

    private static final class Thread {
        Vec3 a, b, s;
        float w, t, seed;
    }

    private static final class Swap {
        int him, it;
        Vec3 a, b;
        float t;
        boolean out;
    }

    private JwTroca() {
    }

    private static boolean ready() {
        JwClip c = mesh == null ? JwClip.get("troca") : null;
        if (c != null) {
            for (JwClip.Track t : c.tracks) {
                if (JwGl.mat(t.mat).slot("uS") >= 0 && JwGl.mat(t.mat).slot("uR") >= 0) {
                    mesh = t;
                    break;
                }
            }
        }
        return mesh != null;
    }

    static void receive(ClientLevel level, int id, Vec3 pos, float[] f) {
        Swap w = new Swap();
        w.him = id;
        w.it = (int) f[4];
        w.a = pos;
        w.b = pos.add(f[0], f[1], f[2]);
        SWAPS.add(w);
        Vec3 d = w.b.subtract(w.a).multiply(1, 0, 1);
        d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
        Entity me = level.getEntity(id);
        if (me != null) {
            JwBody.ghost(me, null, 0, .42f, d.scale(2.4));
        }
        Vec3 side = new Vec3(-d.z, 0, d.x);
        for (int k = 0; k < 2; k++) {
            float h0 = k == 0 ? 1.9f : f[3], h1 = k == 0 ? f[3] : 1.9f, s = k == 0 ? 1 : -1;
            for (int i = 0; i < 9; i++) {
                Thread q = new Thread();
                q.a = (k == 0 ? w.a : w.b).add(JwParts.rr(-.25, .25), h0 * (i + .6) / 9, JwParts.rr(-.25, .25));
                q.b = (k == 0 ? w.b : w.a).add(JwParts.rr(-.25, .25), h1 * (i + .6) / 9, JwParts.rr(-.25, .25));
                q.s = side.scale(s * (1.25 + JwParts.rr(-.55, .55))).add(0, JwParts.rr(-.2, .75), 0);
                q.w = i % 4 == 1 ? .30f : JwParts.rr(.07, .15);
                q.t = -(i % 3) * .012f;
                q.seed = JwParts.rr(0, 90);
                THREADS.add(q);
            }
        }
        for (Vec3 p : new Vec3[] {w.a, w.b}) {
            JwFx.pool(p, 1.7f, .9f, .1f);
            JwLamps.boom(p.add(0, 1.2, 0), 4.5f, .4f, JwLamps.BLUE);
            burst(p, 16);
        }
        BnFx.shakeSure(.5f, w.a);
        BnFx.shakeSure(.5f, w.b);
        double L = w.a.distanceTo(w.b);
        for (double u = .8; u < L; u += 1.2) {
            Vec3 p = w.a.lerp(w.b, u / L);
            double g = com.starkinhon.battlegroundsmod.power.powers.jinwoo.Terreno.floor(level, p.x, p.y, p.z);
            if (!Double.isNaN(g) && Math.abs(g - p.y) < 2) {
                JwFx.dust(level, new Vec3(p.x, g, p.z), 1, .3f, 2, .8f);
            }
        }
    }

    private static void burst(Vec3 p, int n) {
        for (int i = 0; i < n; i++) {
            float a = JwParts.rr(0, 6.28), q = JwParts.rr(1, 5);
            JwParts.wisp(p.add(Mth.cos(a) * .4, JwParts.rr(.1, 2.1), Mth.sin(a) * .4), new Vec3(Mth.cos(a) * q, JwParts.rr(-.4, 2.4), Mth.sin(a) * q), JwParts.rr(.3, .7), JwParts.rr(.3, .65),
                    JwParts.RND.nextFloat() < .3f ? .9f : .35f);
        }
    }

    // Neither is there while they cross.
    static boolean hidden(int id) {
        for (Swap s : SWAPS) {
            if (s.t < D && (s.him == id || s.it == id)) {
                return true;
            }
        }
        return false;
    }

    static void frame(double T, float dt) {
        for (Swap s : SWAPS) {
            s.t += dt;
            if (!s.out && s.t >= D - .03f) {
                s.out = true;
                for (Vec3 p : new Vec3[] {s.a, s.b}) {
                    burst(p, 10);
                    JwFx.ring(p.add(0, .3, 0), 3.6f, .32f, .6f, 0);
                }
            }
        }
        SWAPS.removeIf(s -> s.t > .5f);
        THREADS.removeIf(q -> (q.t += dt) > D + FADE);
        if (THREADS.isEmpty() || !ready()) {
            return;
        }
        for (Thread q : THREADS) {
            if (q.t < 0) {
                continue;
            }
            float k = Mth.clamp(q.t / D, 0, 1), x = Mth.clamp((q.t - D) / FADE, 0, 1);
            JwGl.Draw d = JwGl.add(JwGl.mat(mesh.mat), JwGl.geo(mesh.geo), JwGl.WORLD, 34);
            d.set("uA", (float) (q.a.x - JwGl.WORLD.x), (float) (q.a.y - JwGl.WORLD.y), (float) (q.a.z - JwGl.WORLD.z));
            d.set("uB", (float) (q.b.x - JwGl.WORLD.x), (float) (q.b.y - JwGl.WORLD.y), (float) (q.b.z - JwGl.WORLD.z));
            d.set("uS", (float) q.s.x, (float) q.s.y, (float) q.s.z);
            d.set("uH", .02f + .98f * k * k * (3 - 2 * k));
            d.set("uR", x > 0 ? Mth.lerp(x, .22f, .80f) : .22f * k * k);
            d.set("uW", q.w);
            d.set("uX", (float) Math.pow(x, 1.2));
            d.set("uTm", (float) (T % 3600));
            d.set("uSd", q.seed);
        }
    }

    static boolean active() {
        return !THREADS.isEmpty() || !SWAPS.isEmpty();
    }

    static void clear() {
        THREADS.clear();
        SWAPS.clear();
    }
}
