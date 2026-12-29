// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Soltas;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The two daggers out of his hands (preview 99soltas.js): the server says what they fly round and how far along the swing they are.
final class JwSoltas {
    private static final float PX = .9375f / 16, BIG = 2.1f;
    private static final Map<Integer, Pair> PAIRS = new HashMap<>();

    private static final class Blade {
        Vec3 p, p0 = Vec3.ZERO, v = Vec3.ZERO;
        Quaternionf q = new Quaternionf(), q0 = new Quaternionf();
        float sc = 1, s0 = 1;
        final JwFita.Live trail;

        Blade(boolean red) {
            trail = new JwFita.Live(red, .30f);
        }
    }

    private static final class Pair {
        final Blade[] b = {new Blade(false), new Blade(true)};
        Vec3 c0, c;
        float am0, am, ph0, ph, back = .3f, u, linger;
        int stage = -1;
        double at;
        boolean over;
    }

    private JwSoltas() {
    }

    static void receive(int id, Vec3 pos, float[] f) {
        Pair p = PAIRS.get(id);
        int stage = (int) f[0];
        if (p == null || p.over && stage != 3) {
            if (stage == 3) {
                return;
            }
            PAIRS.put(id, p = new Pair());
            p.c = pos;
        }
        p.c0 = p.c;
        p.c = pos;
        p.am0 = p.am;
        p.am = f[2];
        p.ph0 = p.ph;
        p.ph = f[3];
        p.back = f[4];
        p.at = JwFx.clock();
        if (stage != p.stage && stage != 3) {
            // (still the first one if no frame was drawn since: a slow frame may take two stages at once, with the blades nowhere yet)
            boolean first = p.stage < 0 || p.b[0].p == null;
            p.stage = stage;
            p.u = 0;
            if (first) {
                p.u = -1; // the hands are read on the next frame
            } else {
                for (Blade b : p.b) {
                    b.p0 = b.p;
                    b.q0 = new Quaternionf(b.q);
                    b.s0 = b.sc;
                }
            }
        }
        if (stage == 3) {
            p.over = true;
        }
    }

    // Across the way it goes, edge first: that is what leaves the wide trail.
    private static Quaternionf turn(int i, Vec3 v) {
        Vector3f F = new Vector3f((float) v.x, (float) v.y, (float) v.z).normalize(), up = Math.abs(F.y) > .92f ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
        Vector3f P = up.fma(-up.dot(F), F).normalize().rotateAxis(i == 1 ? -2.2f : .75f, F.x, F.y, F.z), Y = P.mul(.88f).fma(.48f, F).normalize();
        Vector3f X = F.fma(-F.dot(Y), Y).normalize().mul(i == 0 ? 1 : -1), Z = new Vector3f(X).cross(Y);
        return new Quaternionf().setFromNormalized(new Matrix3f(X, Y, Z));
    }

    private static Vec3 hand(LivingEntity e, int i, float partial, Vec3 feet, Vec3 cam, Quaternionf q) {
        Matrix4f m = JwBody.held(e, i == 0, partial, feet, cam);
        if (m == null) {
            return feet.add(0, 1, 0);
        }
        m.getNormalizedRotation(q);
        Vector3f p = m.getTranslation(new Vector3f());
        return feet.add(p.x, p.y, p.z);
    }

    private static float smooth(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        float partial = JwFx.partial();
        PAIRS.entrySet().removeIf(q -> {
            Pair p = q.getValue();
            boolean gone = !(level.getEntity(q.getKey()) instanceof LivingEntity) || T - p.at > 2 || p.over && p.linger > .4f;
            if (gone && !p.over) {
                JwBody.taken(q.getKey(), true);
            }
            return gone;
        });
        PAIRS.forEach((id, p) -> {
            LivingEntity e = (LivingEntity) level.getEntity(id);
            for (Blade b : p.b) {
                b.trail.step(dt);
            }
            if (p.over) {
                if (p.linger == 0) {
                    JwBody.taken(id, false);
                    Vec3 at = e.getPosition(partial).add(0, 1, 0);
                    for (int i = 0; i < 2; i++) {
                        Vec3 q = p.b[i].p == null ? at : p.b[i].p;
                        JwLamps.boom(q, 3, .35f, i == 0 ? JwLamps.BLUE : JwLamps.RED);
                        JwFx.sparks(q, 10, 8);
                    }
                    JwFx.ring(at, 3, .3f, .5f, 0);
                    BnFx.shakeSure(.35f, at);
                }
                p.linger += Math.max(dt, .0001f);
                p.b[0].trail.draw(0);
                p.b[1].trail.draw(7.7f);
                return;
            }
            Vec3 feet = e.getPosition(partial);
            if (p.u < 0) {
                p.u = 0;
                for (int i = 0; i < 2; i++) {
                    Blade b = p.b[i];
                    b.p = b.p0 = hand(e, i, partial, feet, cam, b.q0);
                    b.q.set(b.q0);
                    JwLamps.boom(b.p, 2.4f, .35f, i == 0 ? JwLamps.BLUE : JwLamps.RED);
                    JwFx.sparks(b.p, 14, 5);
                }
                JwBody.taken(id, true);
            }
            p.u += dt;
            float k = (float) Mth.clamp((T - p.at) * 20, 0, 1), am = Mth.lerp(k, p.am0, p.am), ph = Mth.lerp(k, p.ph0, p.ph), grip = 1;
            Vec3 c = p.c0.lerp(p.c, k);
            float yaw = -Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD, s = Mth.sin(yaw), co = Mth.cos(yaw);
            for (int i = 0; i < 2; i++) {
                Blade b = p.b[i];
                Vec3 was = b.p;
                float side = i == 1 ? 1 : -1;
                if (p.stage == 0) {
                    float q = Mth.clamp(p.u / .42f, 0, 1), w = smooth(q);
                    Vec3 h = feet.add(s * .55 + co * side * 1.05, 1.75 + .06 * Math.sin(T * 5 + i * 2), co * .55 - s * side * 1.05);
                    b.p = b.p0.lerp(h, w).add(0, .35 * Math.sin(q * Math.PI), 0);
                    b.q = new Quaternionf(b.q0).slerp(turn(i, new Vec3(s, .12, co)), w);
                    b.sc = Mth.lerp(1 - (1 - q) * (1 - q), b.s0, BIG);
                    grip = w;
                    if (JwParts.RND.nextFloat() < .7f) {
                        JwParts.wisp(b.p, new Vec3(JwParts.rr(-.4, .4), JwParts.rr(-.8, .2), JwParts.rr(-.4, .4)), JwParts.rr(.12, .28), JwParts.rr(.25, .5), .7f);
                    }
                } else if (p.stage == 1) {
                    double f = ph + i * Math.PI / 2;
                    Vec3 q = c.add(Soltas.way(i, f).scale(am * Math.cos(f)));
                    b.p = b.p0.lerp(q, smooth(p.u / .2f));
                    b.sc = BIG;
                } else {
                    float q = Mth.clamp(p.u / p.back, 0, 1), w = (float) Math.pow(q, 1.5);
                    Quaternionf hq = new Quaternionf();
                    Vec3 h = hand(e, i, partial, feet, cam, hq), d = b.p0.subtract(feet).multiply(1, 0, 1);
                    double L = Math.max(.01, d.length());
                    Vec3 out = new Vec3(-d.z / L, 0, d.x / L).scale(side * Math.min(2.6, L * .22));
                    b.p = b.p0.lerp(h, w).add(out.scale(Math.sin(w * Math.PI)));
                    if (q > .72f) {
                        b.q.slerp(hq, Math.min(1, dt * 34));
                    }
                    b.sc = Mth.lerp(smooth((q - .55f) / .45f), BIG, 1);
                    grip = 1 - smooth((q - .5f) * 2);
                }
                if (dt > .0004f) {
                    b.v = b.p.subtract(was).scale(1 / dt);
                    if (p.stage > 0 && b.v.lengthSqr() > 4 && !(p.stage == 2 && p.u / p.back > .72f)) {
                        b.q.slerp(turn(i, b.v), Math.min(1, dt * 26));
                    }
                }
                Vector3f mid = b.q.transform(new Vector3f(0, 9 * PX * b.sc, 0));
                Vec3 at = b.p.subtract(mid.x * grip, mid.y * grip, mid.z * grip);
                JwBody.piece(new Matrix4f().rotate(b.q).scale(b.sc), at, i == 0, 0, p.stage == 0 ? Math.min(1, p.u / .42f) : .6f, 1);
                Vector3f tip = b.q.transform(new Vector3f(0, 19.5f * PX * b.sc, 0)), low = b.q.transform(new Vector3f(0, 3 * PX * b.sc, 0));
                Vec3 end = at.add(tip.x, tip.y, tip.z);
                if (p.stage > 0) {
                    b.trail.add(at.add(low.x, low.y, low.z), end, c, 1);
                }
                b.trail.draw(i * 7.7f);
                JwLamps.add(b.p, 4.5f, .5f, i == 0 ? JwLamps.BLUE : JwLamps.RED);
            }
        });
    }

    static boolean active() {
        return !PAIRS.isEmpty();
    }

    static void clear() {
        PAIRS.clear();
    }
}
