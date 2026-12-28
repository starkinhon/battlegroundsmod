// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.GgNet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// V, Enuma Elish, as in the preview (7skills.js, SCENES.enuma): Ea slides out of its portal, the hand takes it, the three
// cylinders spin up, the whirl grows out of the blade to the clouds and is sucked back into it, the beam cuts, the space
// tears and closes. Times are seconds since Ea was called; the server's cut (GgNet.EA_CUT) sets the beam's own clock.
public final class GgUlt {
    static final float PX = .0586f;
    private static final float BLADE = 28 * PX;
    // the last moments: Ea goes back into the Treasury
    private static final double PUT_AWAY = 13.3, OVER = 14.6;
    private static final Map<Integer, Ea> ALL = new HashMap<>();
    private static final List<Tear> TEARS = new ArrayList<>();
    private static float storm, spin;
    private static Vec3 eye = Vec3.ZERO;

    static final class Ea {
        int owner;
        Vec3 foot;
        float yaw, hot, sp, turn, spinA, flowA, spinB, flowB;
        double t0, cutAt = -1, stopAt = -1;
        Vec3 cutFrom;
        Vector3f cutDir;
        float cutLength;
        GgFx.Gate gate, back;
        // where the sword is this frame
        Vec3 pos;
        Quaternionf rot = new Quaternionf();
        Vec3 clipAt;
        Vector3f clip;
        boolean seen;

        Vec3 along(float y) {
            Vector3f v = rot.transform(new Vector3f(0, y, 0));
            return pos.add(v.x, v.y, v.z);
        }

        // forward f, to the right s, up y, from the middle of the feet
        Vec3 w(double f, double s, double y) {
            double fx = -Math.sin(yaw), fz = Math.cos(yaw);
            return foot.add(fx * f - fz * s, y, fz * f + fx * s);
        }
    }

    private static final class Tear {
        Vec3 p;
        float dx, dz, half, t, seed;
        boolean closed;
    }

    private GgUlt() {
    }

    // What the ult's scene (ult/AtoEnuma) follows: seconds since the call, where the sword is, and the cut.
    public record Espada(double t, Vec3 pe, float yaw, Vec3 guarda, Vec3 ponta, Vector3f dir, double corte, Vec3 de, Vector3f rumo, float longe, boolean parou, Vec3 portal) {
    }

    public static Espada espada(int owner) {
        Ea e = ALL.get(owner);
        if (e == null) {
            return null;
        }
        double T = GgFx.clock();
        boolean tem = e.pos != null;
        Vec3 meio = e.w(.4, .4, 1.5);
        return new Espada(T - e.t0, e.foot, e.yaw, tem ? e.along(6 * PX) : meio, tem ? e.along(34 * PX) : meio, tem ? e.rot.transform(new Vector3f(0, 1, 0)) : new Vector3f(0, 1, 0),
                e.cutAt < 0 ? -1 : T - e.cutAt, e.cutFrom, e.cutDir, e.cutLength, e.stopAt >= 0, e.gate.p);
    }

    // the whole scene is the ult's own (UltCena): the old sky, whirl and lamps stay out
    private static boolean cena() {
        return UltCena.cobre("gilgamesh.enuma");
    }

    static boolean active() {
        return !ALL.isEmpty() || !TEARS.isEmpty() || storm > 0;
    }

    static void clear() {
        ALL.clear();
        TEARS.clear();
        storm = 0;
    }

    static void call(int owner, Vec3 foot, float yaw) {
        Ea e = new Ea();
        e.owner = owner;
        e.foot = foot;
        e.yaw = yaw * Mth.DEG_TO_RAD;
        e.t0 = GgFx.clock();
        Vec3 g = e.w(.35, 1.32, 1.45);
        // the portal looks to his left, Ea comes out hilt first
        Vector3f d = e.w(0, -1, .05).subtract(foot).toVector3f().normalize();
        e.gate = GgFx.gate(owner, 9200, g, d, 1.15f, .25f, .45f);
        GgFx.add(e.gate);
        ALL.put(owner, e);
    }

    static void cut(int owner, Vec3 from, Vector3f dir, float length) {
        Ea e = ALL.get(owner);
        if (e == null) {
            return;
        }
        e.cutAt = GgFx.clock();
        e.cutFrom = from;
        e.cutDir = dir.normalize();
        e.cutLength = length;
        if (e.pos != null) {
            GgFx.flash(e.along(34 * PX), 3.4f, 1, .54f, .47f, .25f);
        }
    }

    static void cancel(int owner) {
        Ea e = ALL.get(owner);
        if (e != null && e.cutAt < 0 && e.stopAt < 0) {
            e.stopAt = GgFx.clock();
        }
    }

    static void tear(Vec3 p, float dx, float dz, float half) {
        Tear t = new Tear();
        t.p = p;
        float l = Mth.sqrt(dx * dx + dz * dz);
        t.dx = dx / l;
        t.dz = dz / l;
        t.half = half;
        t.seed = 4.2f;
        TEARS.add(t);
        for (int i = 0; i < 90; i++) {
            double f = GgFx.rr(-.8, .75) * half, s = GgFx.rr(-26, 26);
            GgFx.puff(p.add(t.dx * f, -10, t.dz * f), -t.dz * s, GgFx.rr(-2, 20), t.dx * s, GgFx.rr(.3, 1.1), GgFx.rr(.5, 1.2), GgNet.RED_BLACK, .9, 0);
        }
    }

    // The turning points, each with its own frame made of the scene itself, in black, light and Ea's red.
    static void impact(int which, Vec3 pos) {
        float near = Mth.clamp(1.4f - (float) net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(pos) / 160, 0, 1);
        if (near < .15f) {
            return;
        }
        int red = 0xFF3A28;
        switch (which) {
            case 1 -> {
                ScreenFx.impactFrame(new int[] {1, 2}, 1, red, pos, 0);
                BnFx.shake(1.5f, pos);
            }
            case 2 -> {
                ScreenFx.impactFrame(new int[] {1, 2, 1}, 1, red, pos, 0);
                BnFx.shake(1.9f, pos);
            }
            case 3 -> {
                ScreenFx.impactFrame(new int[] {2, 1, 1}, 1, red, pos, 0);
                BnFx.shake(2.6f, pos);
            }
            case 4 -> {
                ScreenFx.impactFrame(new int[] {2, 1, 1}, 1, red, pos, 0);
                BnFx.shake(2.1f, pos);
            }
            case 5 -> {
                ScreenFx.impactFrame(new int[] {1, 2, 1}, 1, red, pos, 0);
                BnFx.shake(2.8f, pos);
                GgFx.flash(pos, 4.5f, 1, .48f, .41f, .3f);
            }
            default -> {
                BnFx.shake(.5f, pos);
            }
        }
    }

    // ---------- each frame ----------

    static void frame(double T, float dt, Vec3 cam) {
        boolean closed = false;
        for (var it = ALL.values().iterator(); it.hasNext();) {
            Ea e = it.next();
            double t = T - e.t0;
            Entity body = GgFx.level().getEntity(e.owner);
            if (t > OVER || body == null || e.stopAt >= 0 && T - e.stopAt > 1.2) {
                it.remove();
                continue;
            }
            sword(e, body, T, t, dt, cam);
            if (e.stopAt < 0) {
                whirl(e, T, t, dt, cam);
                beam(e, T, dt, cam);
                if (t > 2.75 && t < 12.95 && (e.cutAt >= 0 || t < 8)) {
                    closed = true;
                    eye = e.foot;
                }
            }
        }
        for (var it = TEARS.iterator(); it.hasNext();) {
            Tear q = it.next();
            if (!tears(q, T, dt, cam)) {
                it.remove();
            }
        }
        storm = closed ? Math.min(1, storm + dt * .42f) : Math.max(0, storm - dt * .32f);
        if (storm > 0 && !cena()) {
            spin += dt * storm * .9f;
            Vec3 up = eye.add(0, 110, 0).subtract(cam);
            float h = Math.max(.12f, (float) (up.normalize().y) + .12f);
            Vec3 n = up.normalize();
            GgGl.batch("storm", "ball", GgGl.LIGHT, -10, 0).add(new Matrix4f(), GgFx.smooth(storm), spin, (float) (T % 1000), 0, (float) n.x / h, (float) n.z / h, 0, 0);
        }
    }

    // How Ea sits in the hand: out of the end of the arm, tilted forward by tilt. Without the arm on the screen (first
    // person, out of sight) it goes by the body.
    private static void hand(Ea e, Entity body, float tilt) {
        float pt = GgFx.partial();
        Matrix3f arm = body instanceof LivingEntity l ? HandTrack.arm(l, true, pt) : null;
        Vec3 fist = body instanceof LivingEntity l ? HandTrack.fist(l, true, pt) : null;
        Vector3f y, z;
        if (arm != null && fist != null) {
            y = arm.transform(new Vector3f(0, Mth.cos(tilt), -Mth.sin(tilt))).normalize();
            z = arm.transform(new Vector3f(0, Mth.sin(tilt), Mth.cos(tilt))).normalize();
            e.pos = fist;
        } else {
            Vec3 at = body.getPosition(pt);
            float yaw = body instanceof LivingEntity l ? Mth.rotLerp(pt, l.yBodyRotO, l.yBodyRot) * Mth.DEG_TO_RAD : e.yaw;
            Vector3f f = new Vector3f(-Mth.sin(yaw), 0, Mth.cos(yaw));
            e.pos = at.add(-f.z * .38 + f.x * .35, 1.35, f.x * .38 + f.z * .35);
            y = new Vector3f(0, 1, 0);
            if (e.cutAt >= 0) {
                y = new Vector3f(f.x, .08f, f.z).normalize();
            }
            z = new Vector3f(f).cross(y).cross(y).normalize();
        }
        Vector3f x = new Vector3f(y).cross(z).normalize();
        z = new Vector3f(x).cross(y);
        e.rot.setFromNormalized(new Matrix3f(x, y, z));
    }

    private static void sword(Ea e, Entity body, double T, double t, float dt, Vec3 cam) {
        float hotTo = t < 1.7 ? 0 : t < 9 ? 1 : t < 12.95 ? .35f : 0, spTo = t < 1.7 ? 0 : t < 2.75 ? 9 : t < 6 ? 30 : t < 9 ? 46 : t < 12.95 ? 5 : 0;
        if (e.stopAt >= 0) {
            hotTo = spTo = 0;
        }
        e.hot += (hotTo - e.hot) * Math.min(1, dt * 3);
        e.sp += (spTo - e.sp) * Math.min(1, dt * 1.4f);
        e.turn += e.sp * dt;
        e.seen = t >= .6;
        if (!e.seen) {
            return;
        }
        e.clip = null;
        Vector3f d = e.gate.d;
        float tilt = Mth.HALF_PI * .62f;
        if (t < 1.25) {
            // out of the portal, hilt first
            float k = GgFx.clamp((t - .6) / .65, 0, 1);
            if (e.pos == null) {
                e.gate.kick = 1;
            }
            out(e, d, k);
            if (GgFx.RND.nextFloat() < dt * 42) {
                GgFx.puff(e.gate.p, d.x * 2 + GgFx.rr(-1, 1), d.y * 2 + GgFx.rr(-1, 1), d.z * 2 + GgFx.rr(-1, 1), .12, .6, GgNet.GOLD, 1, .4);
            }
        } else if (t < 1.62) {
            float k = GgFx.clamp((t - 1.25) / .37, 0, 1), s = GgFx.smooth(k);
            out(e, d, 1);
            Vec3 p0 = e.pos;
            Quaternionf q0 = new Quaternionf(e.rot);
            if (k > .35f) {
                e.clip = null;
            }
            hand(e, body, tilt);
            e.pos = p0.lerp(e.pos, s);
            q0.slerp(e.rot, s);
            e.rot.set(q0);
            e.gate.closeAt = Math.min(e.gate.closeAt, e.t0 + 1.6);
        } else {
            hand(e, body, t < 2.9 ? tilt : tilt * (1 - GgFx.clamp((t - 2.9) / .1, 0, 1)));
            double end = e.stopAt >= 0 ? T - e.stopAt : t - PUT_AWAY;
            if (end > 0) {
                // back into the Treasury the way it came
                Vector3f dir = e.rot.transform(new Vector3f(0, 1, 0));
                if (e.back == null) {
                    Vec3 g = e.along(34 * PX + .25f);
                    e.back = GgFx.gate(e.owner, 9201, g, new Vector3f(dir).negate(), 1.15f, 0, .3f);
                    e.back.closeAt = T + .95;
                    GgFx.add(e.back);
                }
                float k = GgFx.eIn((end - .3) / .6, 1.8);
                e.clip = new Vector3f(e.back.d);
                e.clipAt = e.back.p;
                e.rot.set(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(e.back.d).negate()));
                float len = 34 * PX + .75f + .6f;
                Vec3 from = e.back.p.add(e.back.d.x * (34 * PX + .25), e.back.d.y * (34 * PX + .25), e.back.d.z * (34 * PX + .25));
                e.pos = from.add(-e.back.d.x * len * k, -e.back.d.y * len * k, -e.back.d.z * len * k);
                if (end > .95) {
                    e.seen = false;
                    return;
                }
            }
        }
        Matrix4f m = GgFx.at(e.pos, cam).rotate(e.rot);
        float cx = 0, cy = 0, cz = 0, cd = 1;
        if (e.clip != null) {
            cx = e.clip.x;
            cy = e.clip.y;
            cz = e.clip.z;
            Vec3 q = e.clipAt.subtract(cam);
            cd = (float) -(q.x * cx + q.y * cy + q.z * cz);
        }
        float[] c = GgFx.NEON;
        GgGl.batch("neon", "hilt", GgGl.SOLID, 0, 1).add(new Matrix4f(m), -99, 0, e.hot * .1f, .3f, c[0], c[1], c[2], 1, cx, cy, cz, cd);
        float ut = (float) (T - e.t0);
        float[] turn = {e.turn, -e.turn * 1.25f, e.turn * 1.6f, e.turn * 1.6f};
        for (int i = 0; i < 4; i++) {
            GgGl.batch("ea", i == 3 ? "tip" : "cyl" + i, GgGl.SOLID, 0, 1).add(new Matrix4f(m).rotateY(turn[i]), e.hot, ut, i == 0 ? 3 : i == 1 ? 4 : 5, 0, cx, cy, cz, cd);
        }
    }

    private static void out(Ea e, Vector3f d, float k) {
        float s = -.45f + .95f * GgFx.eOut(k, 2);
        e.rot.set(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(d).negate()));
        e.pos = e.gate.p.add(d.x * s, d.y * s, d.z * s);
        e.clip = d;
        e.clipAt = e.gate.p;
    }

    private static void vortex(Vec3 o, Vector3f dir, float L, float R, Vec3 cam, float head, float tail, float spin, float flow, float fade, int mode, float heat) {
        if (cena()) {
            return;
        }
        Vector3f z = new Vector3f(dir).normalize(), x = new Vector3f(0, 1, 0).cross(z);
        if (x.lengthSquared() < 1e-3f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(z).cross(x);
        float M = R * 1.4f * 2;
        Vec3 c = o.subtract(cam).add(z.x * L / 2, z.y * L / 2, z.z * L / 2);
        Matrix4f m = new Matrix4f(x.x * M, x.y * M, x.z * M, 0, y.x * M, y.y * M, y.z * M, 0, z.x * L, z.y * L, z.z * L, 0, (float) c.x, (float) c.y, (float) c.z, 1);
        GgGl.batch("vortex", "box", GgGl.OVER, 28, 0).add(m, head, tail, spin, flow, 3.3f, fade, mode, heat, BLADE, 0, 0, 0);
    }

    // The whirl: wound round the blade first, then up to the clouds, then sucked back into the sword.
    private static void whirl(Ea e, double T, double t, float dt, Vec3 cam) {
        if (t < 2 || t > 6.42 || e.cutAt >= 0 || !e.seen) {
            return;
        }
        float hug = GgFx.smooth((t - 2) / .7), aq = t < 3 ? .5f * GgFx.smooth((t - 2.72) / .22) : .5f * Math.max(0, 1 - ((float) t - 3) * 5);
        float grow = t < 3 ? 0 : .86f * GgFx.eOut((t - 3) / .62, 2.6) + .14f * GgFx.smooth((t - 3.3) / 2), out = 1 - GgFx.eIn((t - 5.5) / .6, 2.4), g = grow * out;
        e.spinA += dt * (3 + 6 * grow + 9 * (1 - out));
        e.flowA += dt * (2 + 2.6f * grow + 5 * aq);
        float sm = (float) Math.max(t - 6.1, 0) * 2 + aq;
        Vector3f dir = e.rot.transform(new Vector3f(0, 1, 0)).lerp(new Vector3f(0, 1, 0), .75f * g);
        Vec3 guard = e.along(6 * PX);
        vortex(guard, dir, BLADE * 1.25f + 72 * g, .16f + 31 * (float) Math.pow(g, 1.25), cam, 1e5f, -99, e.spinA, e.flowA,
                hug * (.42f + .58f * GgFx.smooth((t - 2.7) / .3)) * (1 + sm), 0, .75f + .4f * grow + .5f * (1 - out));
        if (t < 3.05) {
            return;
        }
        BnFx.shake(.1f + .34f * grow, e.foot);
        for (int i = 0; i < 3; i++) {
            // dust and motes climbing the whirl
            if (GgFx.RND.nextFloat() < dt * 50 * g) {
                float a = GgFx.rr(0, 6.28), r = GgFx.rr(3, 16);
                GgFx.Dust d = GgFx.puff(e.foot.add(Mth.cos(a) * r, .6, Mth.sin(a) * r), 0, 0, 0, GgFx.rr(.6, 2.2), GgFx.rr(1.4, 2.4),
                        i == 0 ? GgNet.RED_BLACK : i == 1 ? GgNet.DARK : GgNet.EARTH, .55, 0);
                d.att = e.foot.add(0, 24, 0);
                d.attS = GgFx.rr(12, 20);
                d.sw = GgFx.rr(.8, 1.6);
            }
        }
    }

    // The beam: its front runs the whole length in a second, it holds, and is squeezed until the space tears.
    private static void beam(Ea e, double T, float dt, Vec3 cam) {
        if (e.cutAt < 0) {
            return;
        }
        double s = T - e.cutAt;
        if (s > 2.62 || e.pos == null) {
            return;
        }
        float head = e.cutLength * 1.12f * GgFx.eOut(s / 1.15, 2), sq = GgFx.eIn((s - 2.34) / .28, 2.2);
        e.spinB += dt * 6.5f;
        e.flowB += dt * 5.5f;
        float R = 18.5f * (.45f + .55f * GgFx.eOut(s / .9, 2)) * (1 + .05f * (float) Math.sin(T * 23)) * (1 - .86f * sq);
        Vec3 o = e.along(6 * PX), end = e.cutFrom.add(e.cutDir.x * e.cutLength * 1.12, e.cutDir.y * e.cutLength * 1.12, e.cutDir.z * e.cutLength * 1.12);
        vortex(o, end.subtract(o).toVector3f(), e.cutLength * 1.12f, R * 1.12f, cam, Math.max(2, head), -30, e.spinB, e.flowB, 1 + sq, 1, 1.05f + 1.2f * sq);
        BnFx.shake(.95f, e.foot);
        float reach = Math.min(e.cutLength, head);
        for (int i = 0; i < 3; i++) {
            if (GgFx.RND.nextFloat() < dt * 60) {
                double f = GgFx.rr(6, Math.max(7, reach)), sd = (GgFx.RND.nextBoolean() ? -1 : 1) * GgFx.rr(16, 23), v = GgFx.rr(14, 34);
                Vec3 q = e.cutFrom.add(e.cutDir.x * f - e.cutDir.z * sd, 0, e.cutDir.z * f + e.cutDir.x * sd);
                GgFx.puff(q.add(0, GgFx.rr(-2, 7), 0), e.cutDir.x * v, GgFx.rr(0, 5), e.cutDir.z * v, GgFx.rr(.8, 2.4), GgFx.rr(.5, 1.1),
                        i == 0 ? GgNet.RED : i == 1 ? GgNet.BLACK : GgNet.DARK, .55, .4);
            }
        }
    }

    private static boolean tears(Tear q, double T, float dt, Vec3 cam) {
        q.t += dt;
        float t = q.t;
        if (t > 3.98f) {
            return false;
        }
        float o = GgFx.eOut(t / .3, 3) * (1 + .22f * (float) (Math.exp(-t * 5) * Math.sin(t * 16))), c = GgFx.eIn((t - 3.35) / .6, 2.4);
        float open = Math.max(.001f, o * (1 - c)) * (1 + .025f * (float) Math.sin(T * 7));
        float long0 = q.half * (.35f + .65f * o) * (1 - .75f * c);
        Vec3 p = q.p.add(0, -10 * (1 - Math.min(1, o)), 0);
        GgGl.batch("tear", "tear", GgGl.SOLID, 5, .7f).add(GgFx.at(p, cam).rotateY((float) Math.atan2(q.dx, q.dz)).scale(5, 20, long0), open, q.seed, (float) (T % 100), 0);
        if (t < 3.9f) {
            BnFx.shake(.22f + .5f * c, q.p);
        }
        if (t > .5f && t < 3.3f) {
            for (int i = 0; i < 4; i++) {
                if (GgFx.RND.nextFloat() < dt * 60) {
                    double f = GgFx.rr(-.8, .75) * q.half, s = (GgFx.RND.nextBoolean() ? -1 : 1) * GgFx.rr(6, 27);
                    double x = q.p.x + q.dx * f - q.dz * s, z = q.p.z + q.dz * f + q.dx * s;
                    double f2 = Mth.clamp(f + GgFx.rr(-6, 6), -q.half * .7, q.half * .63);
                    GgFx.Dust d = GgFx.puff(new Vec3(x, q.p.y - 13 + GgFx.rr(-6, 3), z), 0, 0, 0, GgFx.rr(.8, 1.8), 1.5, i == 0 ? GgNet.EARTH : i == 1 ? GgNet.RED : GgNet.DARK, .5, 0);
                    d.att = new Vec3(q.p.x + q.dx * f2, q.p.y + GgFx.rr(-7, 7), q.p.z + q.dz * f2);
                    d.attS = 20;
                    d.sw = 4 / 20f;
                }
            }
        }
        return true;
    }

    // how far the storm has closed the sky
    static float dark() {
        return cena() ? 0 : GgFx.smooth(storm);
    }

    static void lamps(GgLamps.Sink out) {
        if (cena()) {
            return;
        }
        for (Ea e : ALL.values()) {
            if (e.seen && e.pos != null && e.hot > .04f) {
                Vec3 q = e.along(34 * PX);
                out.lamp(q, 1.5f * Math.min(1, e.hot), 24, 1, .1f, .08f);
                double s = e.cutAt < 0 ? -1 : GgFx.clock() - e.cutAt;
                if (s >= 0 && s < 2.62) {
                    for (int i = 1; i <= 4; i++) {
                        float f = Math.min(e.cutLength, e.cutLength * 1.12f * GgFx.eOut(s / 1.15, 2)) * i / 4;
                        out.lamp(e.cutFrom.add(e.cutDir.x * f, 4, e.cutDir.z * f), 1.6f, 40, 1, .16f, .12f);
                    }
                }
            }
        }
        for (Tear q : TEARS) {
            out.lamp(q.p, 1.4f * Math.min(1, (4 - q.t) * 2), 60, 1, .2f, .2f);
        }
    }
}
