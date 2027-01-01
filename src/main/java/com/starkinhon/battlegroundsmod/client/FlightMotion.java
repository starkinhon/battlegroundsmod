// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import static com.starkinhon.battlegroundsmod.client.FlightMotionData.*;

import org.joml.Quaternionf;
import org.joml.Vector3f;

// The free flight's movement, ported line by line from the approved preview (tools/poses/voo/voo.js, Stark 2027-01-01).
// Loops for what lasts (floating, cruising, boosting), moments for what happens (taking off, setting off, the boost,
// braking, turning back, landing), and every part chases the pose with a spring of its own: the trunk first, the arms
// after, the legs last. Nothing of Minecraft in here, so it can be checked against the page number by number.
//
// A pose is 21 numbers: 0-2 trunk (lean, turn, tilt), 3-5 right arm (out, up, shoulder pulled in), 6-8 left arm, 9 head,
// 10-12 where the right foot is from the hip, 13-15 the left one, 16-17 the whole body (lying, rolling), 18 height,
// 19 right arm's length, 20 legs' length. Skin pixels, y up, front = +z, its right = -x.
final class FlightMotion {
    static final int N = 21;
    private static final float D = (float) (Math.PI / 180), STEP = 1f / 120;
    private static final Clip[] IDLE = {ESPREGUICA, COCA, SOQUINHOS};

    // what the flight is doing this frame
    static final class In {
        boolean flying, boost, tired, crossed, upright, ground, high;
        // (high: first seen already up in the air, so there is no taking off to play)
        // blocks per second; cruise = the cruising speed
        double vx, vy, vz;
        float cruise;
        // where it looks, degrees: 0 = +z, growing to +x; look is up (+) or down (-)
        float yaw, look;
    }

    // one part of the model in Minecraft's own frame (ModelPart: pivot in pixels, y down)
    static final class Part {
        final Vector3f pos = new Vector3f();
        final Quaternionf rot = new Quaternionf();
        float stretch = 1;
    }

    private final float[] x = {0, 0, 0, 6, -84, 0, -6, -84, 0, 0, -2, -12, 0, 2, -12, 0, 0, 0, 0, 1, 1}, v = new float[N];
    private final float[] lying = new float[2], pitch = new float[2], roll = new float[2], yaw = new float[2];
    private float t, climb, boost, curve, turned, up, down, standingDown, falling, level, crossed, tired, idle, tight, crossW, still = 1;
    private double heading = Double.NaN;
    private Clip clip;
    private float clipT;
    private int idles;
    private boolean wasBoost, wasFlying;
    float weight;

    Clip clip() {
        return clip;
    }

    private void play(Clip c) {
        clip = c;
        clipT = 0;
    }

    // Walks on by dt seconds, in small even steps (smooth at any frame rate).
    void walk(float dt, In e) {
        dt = Math.min(dt, 0.1f);
        int n = (int) Math.ceil(dt / STEP - 1e-4);
        for (int i = 0; i < n; i++) {
            step(dt / n, e);
        }
    }

    private static float near(float v, float to, float k, float dt) {
        return v + (to - v) * (1 - (float) Math.exp(-k * dt));
    }

    private static void spring(float[] s, float to, float w, float z, float dt) {
        s[1] += ((to - s[0]) * w * w - 2 * z * w * s[1]) * dt;
        s[0] += s[1] * dt;
    }

    static float clamp(float x, float a, float b) {
        return Math.max(a, Math.min(b, x));
    }

    private static float smooth(float a, float b, float x) {
        x = clamp((x - a) / (b - a), 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float wrap(double a) {
        a = (a + 180) % 360;
        return (float) ((a < 0 ? a + 360 : a) - 180);
    }

    private void step(float dt, In e) {
        t += dt;
        float vh = (float) Math.hypot(e.vx, e.vz), speed = (float) Math.hypot(vh, e.vy);
        float moving1 = e.flying && !e.upright ? smooth(0.1f, 0.62f, speed / e.cruise) : 0;
        // on the boost it never stands up nor brakes; pulling up at the end of a dive is not coming down to land
        float moving0 = e.boost && e.flying && !e.upright ? 1 : moving1;
        float low = moving0 * smooth(0.5f, 0.8f, (float) -e.vy / Math.max(speed, 0.1f)) * (1 - smooth(30, 50, -e.look)) * (e.boost ? 0 : 1);
        falling = low > 0.1f ? falling + dt : 0;
        // going straight down without looking down is coming down to land: on its feet, not head first
        standingDown = near(standingDown, falling > 0.25f || lying[0] < 0.3f ? low : 0, 8, dt);
        float moving = moving0 * (1 - smooth(0, 0.3f, standingDown));
        if (e.flying && !wasFlying) {
            yaw[0] = e.yaw;
            yaw[1] = lying[0] = lying[1] = pitch[0] = pitch[1] = roll[0] = roll[1] = idle = 0;
            clip = null;
            if (!e.high) {
                play(DECOLA);
            }
        }
        if (!e.flying && wasFlying && e.ground) {
            play(POUSA);
        }
        wasFlying = e.flying;
        boolean bo = e.boost && e.flying;
        if (bo && !wasBoost) {
            play(IMPULSO);
        }
        wasBoost = bo;
        boolean free = clip == null || clipT > clip.end() * 0.55f;
        // the heading: where it flies to; almost straight up or down there is none, so where it looks
        float flat = smooth(0.12f, 0.35f, vh / Math.max(speed, 0.1f)) * smooth(1, 3, speed);
        double to = Math.atan2(e.vx, e.vz) / D;
        float err = wrap((moving > 0.01f ? e.yaw + wrap(to - e.yaw) * flat : e.yaw) - yaw[0]);
        if ((free || clip == FREIA) && lying[0] > 0.35f && Math.abs(err) > 105 && moving > 0.25f) {
            play(VIRA);
        } else if (free && lying[0] < 0.3f && moving > 0.35f && flat > 0.5f && !bo) {
            play(ARRANCA);
        } else if (free && lying[0] > 0.6f && moving1 < 0.12f && !e.boost && level > 0.5f && e.flying) {
            play(FREIA);
        }
        if (moving > 0.2f) {
            level = near(level, flat, 8, dt);
        }
        spring(yaw, yaw[0] + err, clip == VIRA ? 13 : 11, 0.95f, dt);
        yaw[0] = wrap(yaw[0]);
        boolean winding = clip == ARRANCA && clipT < 0.17f;
        spring(lying, winding ? 0 : moving, clip == FREIA ? 12 : 10, 0.8f, dt);
        boost = near(boost, bo && !(clip == IMPULSO && clipT < 0.16f) ? 1 : 0, bo ? 14 : 5, dt);
        float lie = clamp(lying[0], 0, 1.1f), lie1 = Math.min(1, lie);
        float rise = speed > 0.5f ? (float) Math.asin(clamp((float) e.vy / speed, -1, 1)) / D * lie1 : 0;
        // how fast the heading turns, to bank and throw the legs out (the speed changes once a tick, so what it turned
        // is summed up instead of divided by the frame's time)
        float dr = 0;
        if (vh > 3) {
            if (!Double.isNaN(heading)) {
                dr = wrap(to - heading);
            }
            heading = to;
        } else {
            heading = Double.NaN;
        }
        if (Math.abs(dr) > 60) {
            dr = 0;
        }
        turned = near(turned, 0, 7, dt) + dr * 7;
        curve = near(curve, clamp(turned / 240, -1, 1) * lie1, 12, dt);
        up = near(up, smooth(25, 65, rise) * lie, 6, dt);
        down = near(down, smooth(25, 65, -rise) * lie, 6, dt);
        crossed = near(crossed, e.crossed ? 1 : 0, 5, dt);
        tired = near(tired, e.tired ? 1 : 0, 4, dt);
        climb = near(climb, rise, 9, dt);
        float angle = 66 + 14 * boost + 6 * down, pitchTo = 90 - climb - (90 - angle) * (float) Math.cos(climb * D), c1 = curve;
        spring(pitch, pitchTo * lie - (1 - lie) * clamp((float) e.vy * 0.5f, -6, 6), 13, 0.85f, dt);
        spring(roll, -c1 * (46 + 20 * boost), 9, 0.75f, dt);
        // the pose of the moment
        float[] p = loop(LOOP_PAIRA, t);
        if (tired > 0.001f) {
            mix(p, loop(LOOP_CANSADO, t), tired * (1 - lie1));
        }
        if (lie > 0.001f) {
            float[] c = loop(LOOP_CRUZEIRO, t);
            mix(c, DIR_SOBE, up);
            mix(c, DIR_MERGULHA, down);
            if (boost > 0.001f) {
                mix(c, loop(LOOP_IMPULSO, t), boost);
            }
            // on the boost the fist stays ahead: the turn only moves the rest
            float[] side = c1 > 0 ? DIR_ESQUERDA : DIR_DIREITA;
            float ac = smooth(0.08f, 0.7f, Math.abs(c1));
            for (int i = 0; i < N; i++) {
                c[i] += (side[i] - c[i]) * ac * (i >= 3 && i <= 8 ? 1 - boost : 1 - 0.5f * boost);
            }
            mix(p, c, lie1);
        }
        if (standingDown > 0.001f) {
            mix(p, DIR_BAIXA, standingDown);
        }
        // really still: one little move every 40 s (Stark 2026-11-21)
        boolean calm = e.flying && lie < 0.05f && clip == null && !e.tired && !e.crossed && !e.upright;
        idle = calm ? idle + dt : 0;
        if (idle > 40) {
            play(IDLE[idles++ % 3]);
            idle = 0;
        }
        float force = 1, loose = 1;
        if (clip != null) {
            clipT += dt;
            if (clipT >= clip.end()) {
                clip = null;
            } else {
                float a = smooth(0, clip.in(), clipT) * (1 - smooth(clip.end() - clip.out(), clip.end(), clipT));
                mix(p, at(clip, clipT), a);
                loose = 1 - a;
                force = 1 + 2.2f * a * (clip.end() < 1.2f ? 1 : 0.2f);
                if (lie > 0.1f && (clip == ESPREGUICA || clip == COCA || clip == SOQUINHOS)) {
                    clip = null;
                }
            }
        }
        // in the moments the springs tighten: the burst cannot come late
        tight = near(tight, force, 30, dt);
        crossW = crossed * (1 - boost) * loose;
        still = 1 - lie1;
        for (int i = 0; i < N; i++) {
            float w = i > 18 ? SPRING[i][0] : Math.min(70, SPRING[i][0] * tight), z = Math.min(1, SPRING[i][1] + 0.12f * (tight - 1));
            v[i] += ((p[i] - x[i]) * w * w - 2 * z * w * v[i]) * dt;
            x[i] += v[i] * dt;
        }
        // landing holds the body while it stays on the spot; walking off lets go at once
        weight = e.flying ? near(weight, 1, 22, dt) : clip == POUSA && vh < 2 ? weight : near(weight, 0, 9, dt);
    }

    private static void mix(float[] a, float[] b, float u) {
        for (int i = 0; i < N; i++) {
            a[i] += (b[i] - a[i]) * u;
        }
    }

    private static float[] at(Clip c, float t) {
        float[] ts = c.t();
        int i = 0;
        while (i < ts.length - 2 && ts[i + 1] <= t) {
            i++;
        }
        float u = clamp((t - ts[i]) / (ts[i + 1] - ts[i]), 0, 1);
        u = switch (c.ease()[i + 1]) {
            case 1 -> u * u;
            case 2 -> 1 - (1 - u) * (1 - u) * (1 - u);
            case 3 -> u * u * (3 - 2 * u);
            default -> u;
        };
        float[] out = c.k()[i].clone();
        mix(out, c.k()[i + 1], u);
        return out;
    }

    // a closed cubic through the keys: it never stops on one and has no seam
    private static float[] loop(Loop c, float t) {
        float[] ts = c.t();
        int n = ts.length, i = n - 1;
        t = t % c.end();
        while (i > 0 && ts[i] > t) {
            i--;
        }
        float t0 = time(c, i - 1), t1 = time(c, i), t2 = time(c, i + 1), t3 = time(c, i + 2), d = t2 - t1, u = (t - t1) / d, q = u * u, w = q * u;
        float[] a = c.k()[Math.floorMod(i - 1, n)], b = c.k()[i], g = c.k()[(i + 1) % n], f = c.k()[(i + 2) % n], out = new float[N];
        for (int j = 0; j < N; j++) {
            float m0 = (g[j] - a[j]) / (t2 - t0) * d, m1 = (f[j] - b[j]) / (t3 - t1) * d;
            out[j] = (2 * w - 3 * q + 1) * b[j] + (w - 2 * q + u) * m0 + (3 * q - 2 * w) * g[j] + (w - q) * m1;
        }
        return out;
    }

    private static float time(Loop c, int j) {
        int n = c.t().length;
        return c.t()[Math.floorMod(j, n)] + Math.floorDiv(j, n) * c.end();
    }

    // ---------- the body ----------

    // three's YXZ
    private static Quaternionf turn(float x, float y, float z) {
        return new Quaternionf().rotationYXZ(y * D, x * D, z * D);
    }

    // Rolls around the line of flight, like a plane (the old flight rolled around its own belly: lying down, the body
    // slid out sideways).
    private static Quaternionf body(float yaw, float lie, float roll, float climb) {
        return turn(0, yaw, 0).mul(turn(-climb, 0, 0)).mul(turn(0, 0, roll)).mul(turn(lie + climb, 0, 0));
    }

    // The whole body's turn in the world, for a model that faces +z.
    Quaternionf world() {
        return body(yaw[0], pitch[0] + x[16], roll[0] + x[17], climb);
    }

    // The old crossed arms, number by number (Stark prefers them): [pivot, turns] in the ModelPart's own frame.
    private static final float[][] CROSS = {
            {0, 0.007f, 0.419f, -2, 0, 0}, {0, 0.007f, 0.419f, -7, 0, 0},
            {-4.799f, 3.234f, -2.64f, -6, 0, -94}, {4.799f, 4.534f, -5.422f, 6, 0, 94},
            {-1.9f, 12, 0, 3, 0, 2}, {1.9f, 12, 0, -9, 0, -2}};

    // Body, head, right arm, left arm, right leg, left leg. Worked out with y up and the front at +z, handed over in
    // Minecraft's frame.
    Part[] parts() {
        Part[] o = new Part[6];
        for (int i = 0; i < 6; i++) {
            o[i] = new Part();
        }
        float gi = pitch[0] + x[16], ro = roll[0] + x[17];
        Vector3f hip = new Vector3f(0, 12 + x[18], 0);
        Quaternionf legs = turn(0, x[1] * 0.4f, 0), trunk = turn(x[0], x[1], x[2]), chest = turn(0, x[1], 0);
        o[0].pos.set(0, 12, 0).rotate(trunk).add(hip);
        o[0].rot.set(trunk);
        // the head keeps looking along the flight, as far as the neck goes
        Quaternionf head = body(0, gi, ro, climb).conjugate().mul(turn(-climb, 0, 0)).mul(turn(0, 0, ro * 0.6f)).mul(turn(x[9], 0, 0));
        if (head.w < 0) {
            head.set(-head.x, -head.y, -head.z, -head.w);
        }
        float far = 2 * (float) Math.acos(Math.min(1, head.w)) / D;
        o[1].pos.set(o[0].pos);
        o[1].rot.set(far > 72 ? new Quaternionf().slerp(head, 72 / far) : head);
        for (int l = 0; l < 2; l++) {
            int k = 10 + 3 * l;
            Vector3f joint = new Vector3f(l == 0 ? -1.9f : 1.9f, 0, 0).rotate(legs).add(hip), foot = new Vector3f(x[k], x[k + 1], x[k + 2]).rotate(legs).add(hip);
            Vector3f ahead = new Vector3f(0, 0, 1).rotate(legs);
            float bend = clamp((12 - joint.distance(foot)) / 4, 0, 1);
            Vector3f shin = new Vector3f(ahead).mul(2.4f * bend).add(joint).sub(foot).normalize();
            Vector3f top = new Vector3f(shin).mul(12 * x[20]).add(foot), gap = new Vector3f(top).sub(joint);
            float g = gap.length();
            if (g > 3.4f) {
                top.sub(gap.mul((g - 3.4f) / g));
            }
            Part part = o[4 + l];
            part.pos.set(top);
            part.rot.rotationTo(new Vector3f(0, 1, 0).rotate(legs), shin).mul(legs);
            part.stretch = x[20];
        }
        for (int a = 0; a < 2; a++) {
            int k = 3 + 3 * a;
            Part part = o[2 + a];
            part.pos.set(0, -1.6f, -1.8f).rotate(chest).mul(x[k + 2]).add(new Vector3f(a == 0 ? -5 : 5, 10, 0).rotate(trunk).add(hip));
            part.rot.set(chest).mul(turn(0, -x[k], 0)).mul(turn(-(90 + x[k + 1]), 0, 0));
            part.stretch = a == 0 ? x[19] : 1;
        }
        // into Minecraft's frame: y down, front at -z
        for (Part part : o) {
            part.pos.set(part.pos.x, 24 - part.pos.y, -part.pos.z);
            part.rot.set(part.rot.x, -part.rot.y, -part.rot.z, part.rot.w);
        }
        if (crossW > 0.001f) {
            cross(o, crossW, still, 0.9f * (float) Math.sin(t * 1.7));
        }
        return o;
    }

    // Floating, the whole body takes the old pose; flying, only the arms, held to the trunk.
    private static void cross(Part[] o, float w, float h, float breath) {
        Part[] a = new Part[6];
        for (int i = 0; i < 6; i++) {
            float[] c = CROSS[i];
            a[i] = new Part();
            a[i].pos.set(c[0], c[1], c[2]);
            a[i].rot.rotationZYX((c[5] + (i == 2 ? breath : i == 3 ? -breath : 0)) * D, c[4] * D, c[3] * D);
            if (i != 2 && i != 3) {
                o[i].pos.lerp(a[i].pos, w * h);
                o[i].rot.slerp(a[i].rot, w * h);
            }
        }
        Quaternionf go = new Quaternionf(o[0].rot).mul(new Quaternionf(a[0].rot).conjugate());
        for (int i = 2; i < 4; i++) {
            o[i].pos.lerp(a[i].pos.sub(a[0].pos).rotate(go).add(o[0].pos), w);
            o[i].rot.slerp(new Quaternionf(go).mul(a[i].rot), w);
            o[i].stretch += (1 - o[i].stretch) * w;
        }
    }
}
