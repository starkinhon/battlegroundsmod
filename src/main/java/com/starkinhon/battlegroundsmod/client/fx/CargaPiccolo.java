// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.CargaFx.*;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Piccolo's Makankosappo, the approved preview line by line (forja/cargas-db/pc, pc_prop_fx.js v3, Stark 2026-11-29
// "Piccolo aprovadissimo"): no white aura. Blue lightning runs over his body and his arm (a few at first, a swarm at full
// charge, each crackling 2-3 ticks), a star of yellow points vibrates at the fingertips, white speed lines leave them in
// jolts, and the place turns purple-magenta (the sky too). The beam itself is new: a thin yellow core, a fat yellow head
// and thick pink coils turning round it, big near the head and thin near the finger, with blue lightning running round
// its head for 16 ticks. Same timings as the game (4 blocks a tick, gone from the finger forward); the explosion at the
// end stays DbFx's.
final class CargaPiccolo extends CargaFx.Fx {
    private static final float[] BOLT_COL = {0.22f, 0.48f, 1f};
    private static final float[] TIP_COL = {1f, 0.86f, 0.3f};
    private static final float[] AMB = {0.86f, 0.36f, 0.95f};
    private static final float[] SKY = {0x9A / 255f, 0x3A / 255f, 0xAE / 255f};
    private static final float[] YELLOW = {1f, 0.8f, 0.1f};
    private static final float[] COIL = {1f, 0.4f, 0.6f};
    private static final float[] LINE = {1f, 1f, 1f};
    private static final double SPEED = 4;

    private static final class Bolt {
        Vec3 a;
        Vec3 b;
        int age;
        int life;
        int seed;
        float w;
    }

    private static final class Line {
        Vector3f d;
        float r0;
        float len;
        int age;
        int life;
    }

    private Vec3 tip;
    private Vec3 tipPrev;
    private float k;
    private int fireAge = -1;
    private boolean lost;
    private Vec3 from;
    private Vec3 dir;
    private double dist;
    private int reach;
    private float amb;
    private float ambPrev;
    private final List<Bolt> bolts = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();

    @Override
    void receive(Vec3 pos, Vec3 d, float a, float b, float c) {
        if (c >= 2) {
            lost = true;
            return;
        }
        if (c >= 1) {
            if (fireAge < 0) {
                fireAge = age;
                from = pos;
                dist = Math.max(0.05, d.length());
                dir = d.lengthSqr() < 1.0E-8 ? new Vec3(0, 0, 1) : d.normalize();
                reach = Math.max(1, (int) Math.ceil(dist / SPEED));
                lines.clear();
            }
            return;
        }
        tipPrev = tip == null ? pos : tip;
        tip = pos;
        k = Mth.clamp(a, 0, 1);
    }

    // A point on the body (trunk, shoulders, the arm going up to the forehead).
    private Vec3 bodyPoint(LivingEntity c) {
        Vec3 l = flatLook(c), s = sideOf(l), feet = c.position();
        if (RANDOM.nextFloat() < 0.35f) {
            return feet.add(0, 1.35, 0).add(s.scale(0.38)).lerp(tip, RANDOM.nextFloat());
        }
        return feet.add(s.scale((RANDOM.nextFloat() - 0.5) * 0.85)).add(l.scale((RANDOM.nextFloat() - 0.5) * 0.4)).add(0, 0.15 + RANDOM.nextFloat() * 1.7, 0);
    }

    @Override
    boolean tick() {
        if (tip == null) {
            return true;
        }
        boolean fired = fireAge >= 0;
        int since = fired ? age - fireAge : -1;
        float e = k * k;
        for (Bolt b : bolts) {
            b.age++;
            b.seed++;
        }
        bolts.removeIf(b -> b.age >= b.life);
        for (Line l : lines) {
            l.age++;
        }
        lines.removeIf(l -> l.age >= l.life);
        if (!fired && !lost) {
            // a few bolts at first, a swarm running over the body at full charge; each crackles 2-3 ticks
            LivingEntity c = body();
            if (c != null) {
                int want = 3 + Math.round(20 * e) + Math.round(5 * k);
                int tries = 10;
                while (bolts.size() < want && tries-- > 0) {
                    Vec3 a = bodyPoint(c);
                    float r = RANDOM.nextFloat();
                    Vec3 b = r < 0.55f ? bodyPoint(c) : r < 0.8f ? tip : a.add(randomVec().scale(0.5 + RANDOM.nextFloat() * (0.6 + 1.2 * k)));
                    Bolt bo = new Bolt();
                    bo.a = a;
                    bo.b = b;
                    bo.life = 2 + rndInt(2);
                    bo.seed = rndInt(1000000);
                    bo.w = (0.02f + 0.025f * k) * (0.6f + 0.6f * RANDOM.nextFloat());
                    bolts.add(bo);
                }
            }
            // white speed lines leaving the fingertips (in jolts)
            if (k > 0.35f && age % 9 == 0) {
                for (int i = 0; i < 8 + Math.round(8 * k); i++) {
                    Line l = new Line();
                    l.d = randomDir();
                    l.r0 = 0.6f + RANDOM.nextFloat() * 0.6f;
                    l.len = 1.2f + RANDOM.nextFloat() * 2.5f;
                    l.life = 3;
                    lines.add(l);
                }
            }
        } else if (fired && since < 16) {
            // fired: blue lightning round the beam's head, running with it
            double head = Math.min(dist, (since + 1) * SPEED);
            for (int i = 0; i < 3; i++) {
                double s = Math.max(0, head - RANDOM.nextFloat() * 6);
                Vec3 p = from.add(dir.scale(s));
                Vec3 off = randomVec().cross(dir).normalize();
                Vec3 a = p.add(off.scale(0.3 + RANDOM.nextFloat() * 0.4));
                Vec3 b = p.add(dir.scale(1 + RANDOM.nextFloat() * 2.5)).add(randomVec().cross(dir).normalize().scale(0.5 + RANDOM.nextFloat() * 0.9));
                Bolt bo = new Bolt();
                bo.a = a;
                bo.b = b;
                bo.life = 2 + rndInt(2);
                bo.seed = rndInt(1000000);
                bo.w = 0.03f;
                bolts.add(bo);
            }
        }
        // the place: purple-magenta growing with the charge (the sky too), held while the beam runs, back once it is gone
        float aT = fired ? (since < reach + 14 ? 1 : 0) : lost ? 0 : 0.1f + 0.9f * e;
        ambPrev = amb;
        amb += (aT - amb) * (aT == 0 ? 0.2f : 0.35f);
        if (fired) {
            float beamLeft = reach + 18 + (float) dist / 2.5f + 2 - since;
            return beamLeft < 0 && amb < 0.01f && bolts.isEmpty();
        }
        if (!lost && ScreenFx.now() - heard > 6) {
            lost = true;
        }
        return lost && amb < 0.01f && bolts.isEmpty();
    }

    @Override
    GokuFx.Light light(float partial) {
        if (tip == null) {
            return null;
        }
        float a = ambPrev + (amb - ambPrev) * partial;
        Vec3 at = fireAge >= 0 ? from : tipPrev.lerp(tip, partial);
        return new GokuFx.Light(at, AMB, a, 7 + 5 * k, 0.28f, 0, 0, SKY, a * 0.6f);
    }

    @Override
    void draw(Vec3 camera, float partial, boolean render) {
        if (!render || tip == null) {
            return;
        }
        boolean fired = fireAge >= 0;
        float e = k * k;
        for (Bolt b : bolts) {
            bolt(rel(b.a, camera), rel(b.b, camera), b.seed, b.w, BOLT_COL, 1 - smooth((b.age + partial - b.life + 1) / 1.2f), 0.9f);
        }
        if (fired) {
            drawBeam(camera, age - fireAge + partial);
            return;
        }
        if (lost) {
            return;
        }
        Vector3f t = lerp(tipPrev, tip, partial, camera);
        // the star of points at the fingertips: yellow spikes of different sizes, drawn again every tick (it vibrates)
        int tk = age, n = 14;
        Vector3f left = FxDraw.left(), up = FxDraw.up();
        for (int i = 0; i < n; i++) {
            float ang = (i + hash(tk, i, 7) * 0.6f) / n * TAU;
            float len = (0.12f + 0.55f * k) * (0.35f + 0.65f * hash(tk, i, 8)) * (i % 2 == 1 ? 0.6f : 1);
            Vector3f d = new Vector3f(left).mul(Mth.cos(ang)).add(new Vector3f(up).mul(Mth.sin(ang)));
            band(t, at(t, d, 0.04f + len), 0.03f + 0.05f * k, 0.002f, TIP_COL, 0.75f + 0.25f * k, BOLT);
        }
        blob(t, 0.4f + 1.0f * e, TIP_COL, 0.2f + 0.25f * e);
        for (Line l : lines) {
            float q = (l.age + partial) / l.life;
            Vector3f a = at(t, l.d, l.r0 + 0.6f * q), b = at(a, l.d, l.len);
            band(a, b, 0.012f, 0.004f, LINE, 0.8f * (1 - q), BOLT);
        }
    }

    // The beam: a thin yellow core, a fat yellow head, thick pink coils turning round it (big near the head, thin near the
    // finger).
    private void drawBeam(Vec3 camera, float bAge) {
        float full = (float) dist, len = Math.max(0.05f, full * Math.min(1, bAge / reach)), endT = bAge - reach;
        float tail = endT > 18 ? (endT - 18) * 2.5f : 0;
        if (tail >= len) {
            return;
        }
        Vector3f d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
        Vector3f[] uv = frame(d);
        Vector3f u = uv[0], v = uv[1], f0 = rel(from, camera);
        Vector3f head = at(f0, d, len);
        float spin = bAge * 1.5f, pitch = 1.05f;
        float step = 0.07f;
        int n = (int) Math.ceil((len - tail) / step);
        Vector3f prev = coilPt(f0, d, u, v, tail, len, pitch, spin);
        Vector3f[] as = new Vector3f[n], bs = new Vector3f[n];
        float[] ss = new float[n];
        for (int i = 1; i <= n; i++) {
            float s = Math.min(len, tail + i * step);
            Vector3f q = coilPt(f0, d, u, v, s, len, pitch, spin);
            as[i - 1] = prev;
            bs[i - 1] = q;
            ss[i - 1] = s;
            prev = q;
        }
        // the back coil first, then the core, then the front coil
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) {
                Vector3f axisP = at(f0, d, ss[i]);
                Vector3f mid = lerp(as[i], bs[i], 0.5f).sub(axisP);
                boolean front = mid.dot(new Vector3f(axisP).negate().normalize()) > 0;
                if (front == (pass == 1)) {
                    float w = 0.1f + 0.11f * smooth(1 - (len - ss[i]) / 16);
                    band(as[i], bs[i], w, w, COIL, 1, TUBE);
                }
            }
            if (pass == 0) {
                band(at(f0, d, tail), head, 0.1f, 0.15f, YELLOW, 1, TUBE);
            }
        }
        // the head: a fat yellow drop in front
        if (endT < 18) {
            puff(at(head, d, 0.2f), 0.9f, YELLOW, 1);
            blob(head, 1.8f, YELLOW, 0.3f);
        }
        if (bAge < 5) {
            float kk = bAge / 5;
            blob(f0, 0.6f + 1.4f * kk, TIP_COL, 0.8f * (1 - kk));
        }
    }

    private static Vector3f coilPt(Vector3f from, Vector3f d, Vector3f u, Vector3f v, float s, float len, float pitch, float spin) {
        float th = s / pitch * TAU - spin, r = 0.3f + 0.55f * smooth(1 - (len - s) / 16);
        return at(from, d, s).add(new Vector3f(u).mul(Mth.cos(th) * r)).add(new Vector3f(v).mul(Mth.sin(th) * r));
    }
}
