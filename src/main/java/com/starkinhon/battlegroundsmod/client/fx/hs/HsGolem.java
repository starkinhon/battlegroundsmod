// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.hs;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.EscModel;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNew;

import net.minecraft.world.phys.Vec3;

// Mokuton: Mokujin no Jutsu, the sculpted golem (EscModel "golem_madeira", made by tools/escultura/golem_madeira.py): an
// oni of carved wood with a dragon wound round it. It stands waist-deep in the ground at the server's base, facing the
// server's way, HsNew.GS times the sculpture's size. The arms point at the points the server hits (the punch's landing
// spot, the grab's sweep, the lift and the slam), so what you see is where it lands.
final class HsGolem extends HsFx.Fx {
    static final float S = (float) HsNew.GS;
    // materials of tools/escultura/golem_madeira.py without an ink outline: the lit eyes and the hollows
    private static final int LIT = 3, HOLLOW = 4;

    // events (seconds since born, -1 = not yet)
    double riseAt = 0, leaveAt = -1, punchAt = -1, grabAt = -1, caughtAt = -1, blockAt = -1, slamAt = -1;
    Vec3 punchP, grabA, grabB, slamP;

    @Override
    void event(int kind, Vec3 p, Vec3 d, float a, float b, float c, double now) {
        double t = now - born;
        switch ((int) a) {
            case 1 -> {
                punchAt = t;
                punchP = p;
            }
            case 2 -> {
                grabAt = t;
                grabA = p;
                grabB = d;
                caughtAt = blockAt = slamAt = -1;
            }
            case 3 -> caughtAt = t;
            case 4 -> blockAt = t;
            case 5 -> {
                slamAt = t;
                slamP = p;
            }
            case 6 -> {
                if (leaveAt < 0) {
                    leaveAt = t;
                }
            }
            default -> {
            }
        }
    }

    // ---------- the pose of previa/golem_madeira.js, same numbers: in the sculpture's units (+z ahead, its left at +x) ----------

    private static final float UPPER = 6.5f, FORE = 7.3f;

    // An arm: the shoulder's turn and the elbow's bend.
    private record Arm(Quaternionf shoulder, float elbow) {
        Arm to(Arm o, float k) {
            return new Arm(new Quaternionf(shoulder).slerp(o.shoulder, k), elbow + (o.elbow - elbow) * k);
        }
    }

    private static Arm arm(int side, double swing, float out, float elbow) {
        return new Arm(new Quaternionf().rotationXYZ((float) swing, 0, side * out), elbow);
    }

    private static float part(double a, double b, double x) {
        return (float) WoodGeo.smooth((x - a) / (b - a));
    }

    // A world point in the golem's units, its base on the ground.
    private Vector3f local(Vec3 w) {
        double dx = w.x - pos.x, dy = w.y - pos.y, dz = w.z - pos.z, c = Math.cos(-yaw), s = Math.sin(-yaw);
        return new Vector3f((float) (-(dx * c + dz * s) / S), (float) (dy / S), (float) (-(-dx * s + dz * c) / S));
    }

    // The shoulder and elbow that put the fist on p (in the turned body's units): it bends only what arm there is to spare.
    private static Arm reach(int side, Vector3f p) {
        Vector3f to = new Vector3f(p).sub(side * 5.4f, 10.6f, 0);
        float d = Math.max(4, Math.min(UPPER + FORE - 0.05f, to.length()));
        float a = (float) Math.acos((UPPER * UPPER + d * d - FORE * FORE) / (2 * UPPER * d));
        float in = (float) Math.acos((UPPER * UPPER + FORE * FORE - d * d) / (2 * UPPER * FORE));
        return new Arm(new Quaternionf().rotationTo(new Vector3f(0, -1, 0), to.normalize()).rotateX(a), in - (float) Math.PI);
    }

    @Override
    boolean draw(double t, Vec3 cam) {
        if (leaveAt >= 0 && t > leaveAt + 1.6 || t > 30) {
            return false;
        }
        float rise = (float) WoodGeo.easeOut3(t / 2.0), sink = leaveAt >= 0 ? (float) WoodGeo.smooth((t - leaveAt) / 1.5) : 0;
        float r = (float) Math.sin(t * 1.1);
        float lean = 0.02f * r, twist = (float) Math.sin(t * 0.45) * 0.03f, tilt = 0;
        float nod = 0.04f - 0.015f * r, look = (float) Math.sin(t * 0.6) * 0.07f;
        Arm restL = arm(1, -0.12 + r * 0.04, 0.15f, -0.42f - 0.05f * r), restR = arm(-1, -0.12 - r * 0.04, 0.15f, -0.42f + 0.05f * r);
        Arm left = restL, right = restR;
        Vector3f goLeft = null, goRight = null;
        float kLeft = 0, kRight = 0;
        // coming out: the fists break the ground first and push, the body unfolds behind them, and it roars at the sky
        float roar = part(1.7, 2.1, t) * (1 - part(3.0, 3.6, t));
        if (t < 3.6) {
            float curl = 1 - part(1.0, 1.9, t);
            lean += 0.62f * curl - 0.20f * roar;
            nod += 0.35f * curl - 0.42f * roar;
            left = restL.to(arm(1, 0.25, 0.55f, -0.9f), roar);
            right = restR.to(arm(-1, 0.25, 0.55f, -0.9f), roar);
            goLeft = new Vector3f(9, 0, 5);
            goRight = new Vector3f(-9, 0, 5);
            kLeft = kRight = 1 - part(1.25, 2.0, t);
        }
        // going back down it bows into the ground
        lean += 0.5f * sink;
        nod += 0.3f * sink;
        // the punch: the right arm cocked far back with the whole torso (0.8 s, the shadow on the ground), thrown down
        // onto the spot with the body's weight, held 1.2 s, back
        double p = punchAt >= 0 && punchP != null ? t - punchAt : -1;
        if (p >= 0 && p < 3) {
            float w = part(0, 0.72, p), h = p < 0.8 ? 0 : (float) Math.min(1, Math.pow((p - 0.8) / 0.2, 2)), f = 1 - part(2.2, 3, p);
            float jolt = p > 1 ? (float) (Math.exp(-6 * (p - 1)) * Math.cos((p - 1) * 30)) : 0;
            twist += (-0.52f * w * (1 - h) + 0.50f * h) * f;
            lean += (-0.16f * w * (1 - h) + (0.40f + 0.05f * jolt) * h) * f;
            tilt = (0.10f * w * (1 - h) - 0.12f * h) * f;
            look += (0.42f * w * (1 - h) - 0.30f * h) * f;
            nod += 0.12f * h * f;
            Arm cocked = new Arm(new Quaternionf().rotationTo(new Vector3f(0, -1, 0), new Vector3f(-0.45f, 0.72f, -0.55f).normalize()), -1.45f);
            right = p > 2.2 ? restR : restR.to(cocked, w);
            if (p >= 0.8) {
                goRight = local(punchP);
                kRight = h * f;
            }
            left = left.to(arm(1, -0.75, 0.15f, -1.1f), w * (1 - h) * f).to(arm(1, 0.55, 0.15f, -0.8f), h * f);
        }
        // the grab: the left hand sweeps the ground (1 s) and the body turns after it; caught, it lifts and slams; blocked,
        // the blow throws it back
        if (grabAt >= 0 && grabA != null) {
            double k = t - grabAt;
            Vec3 lift = pos.add(dir.x * 9 * S, 16 * S, dir.z * 9 * S);
            double end = blockAt >= 0 ? blockAt : caughtAt >= 0 ? caughtAt : t;
            Vector3f swept = local(grabA.lerp(grabB, WoodGeo.smooth(Math.min(1, (end - grabAt) / 1.0))));
            float up = 0, down = 0, on, away = 0;
            if (blockAt >= 0) {
                on = 1 - (float) WoodGeo.smooth((t - blockAt) / 0.4);
                away = (float) (WoodGeo.smooth((t - blockAt) / 0.12) * (1 - WoodGeo.smooth((t - blockAt - 0.4) / 1.0)));
            } else if (slamAt >= 0) {
                up = 1;
                down = 1;
                on = 1 - (float) WoodGeo.smooth((t - slamAt - 0.8) / 0.8);
            } else if (caughtAt >= 0) {
                up = (float) WoodGeo.smooth((t - caughtAt) / 1.0);
                on = 1;
            } else {
                on = part(0, 0.15, k) * (1 - part(1.0, 1.8, k));
            }
            Vector3f at = new Vector3f(swept).lerp(local(lift), up);
            if (down > 0 && slamP != null) {
                at = local(slamP);
            }
            goLeft = at;
            kLeft = on;
            float side = (float) Math.atan2(swept.x, swept.z), jolt = down > 0 ? (float) (Math.exp(-6 * (t - slamAt)) * Math.cos((t - slamAt) * 30)) : 0;
            twist += (0.42f * side * (1 - up) - 0.15f * up) * on + 0.35f * away;
            lean += (0.34f * (1 - up) - 0.22f * up * (1 - down) + (0.42f + 0.05f * jolt) * down) * on - 0.22f * away;
            look += 0.5f * side * (1 - up) * on;
            nod += (-0.35f * up * (1 - down) + 0.10f * down) * on + 0.15f * away;
            right = right.to(arm(-1, 0.45, 0.15f, -0.9f), Math.max(1 - up, down) * on);
        }
        double shake = blockAt >= 0 && t - blockAt < 1.2 ? Math.sin((t - blockAt) * 7) * 0.15 * (1 - (t - blockAt) / 1.2) : 0;

        EscModel m = EscModel.get("golem_madeira");
        if (m == null) {
            return true;
        }
        try {
            m.rest();
            // the torso turns at the waist, three units up
            Quaternionf torso = new Quaternionf().rotationYXZ(twist, lean, tilt);
            Vector3f waist = new Vector3f(0, 3, 0), moved = new Vector3f(waist).sub(torso.transform(new Vector3f(waist))).add(0, -3 - 27 * (1 - rise) - 30 * sink, 0);
            Quaternionf back = new Quaternionf(torso).invert();
            if (goLeft != null) {
                left = left.to(reach(1, back.transform(goLeft.sub(moved))), kLeft);
            }
            if (goRight != null) {
                right = right.to(reach(-1, back.transform(goRight.sub(moved))), kRight);
            }
            m.bone("raiz").turn.set(torso);
            m.bone("raiz").move.set(moved);
            m.bone("cab").turn.rotationZYX((float) shake, look, nod + roar * (float) Math.sin(t * 41) * 0.02f);
            m.bone("drag").turn.rotationZYX(0, (float) Math.sin(t * 0.8 + 1) * 0.09f + look * 0.8f, (float) Math.sin(t * 1.1 - 0.8) * 0.06f - lean * 0.35f + roar * 0.2f);
            m.bone("braE").turn.set(left.shoulder());
            m.bone("antE").turn.rotationX(left.elbow());
            m.bone("braD").turn.set(right.shoulder());
            m.bone("antD").turn.rotationX(right.elbow());
            m.solve();
            m.place(new Matrix4f().translation((float) (pos.x - cam.x), (float) (pos.y - cam.y), (float) (pos.z - cam.z)).rotateY((float) (yaw + Math.PI)).scale(S));
            m.set("Time", (float) t);
            m.set("A", 1);
            m.set("GlowPass", 0);
            m.set("Corte", -50);
            m.set("Claro", bright);
            m.solid(0, 1, 0.055f, mat -> mat != LIT && mat != HOLLOW);
        } catch (RuntimeException e) {
            m.fail(e);
        }
        return true;
    }
}
