// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

// Kakashi's Perfect Susanoo, the numbers both sides need. The model is sculpted (tools/escultura/kakashi_susanoo.py, drawn
// by client/fx/KakashiSusanoo) in its own units, facing +z, about 15.5 tall; one model unit is SUS_SCALE * BLOCK blocks.
// The arms are posed here and on the preview page (tools/escultura/previa/kakashi_susanoo.js, POSES) with the same
// numbers: hanging, crossed on the chest with the shurikens over the palms (the manga and anime's pose), and thrown forward.
public final class KakashiRig {
    public static final float SUS_SCALE = 1.45f;
    public static final float BLOCK = 0.9f;
    // Where Kakashi stands inside it, in SUS_SCALE units.
    public static final float SEAT = 13.5f;
    // The left arm's joints (x flips for the right one): shoulder, elbow, wrist, and the middle of the palm.
    private static final float[][] JOINT = {{1.62f, 10.35f, 0}, {1.78f, 8.45f, 0}, {1.78f, 7.05f, 0}, {1.78f, 6.35f, 0}};
    // Per pose: where each length points (upper arm, forearm, hand) and where its outer side looks.
    private static final float[][] LOOSE = {{.14f, -1, .06f}, {1, .14f, 0}, {.10f, -1, .26f}, {1, .10f, .1f}, {.04f, -1, .16f}, {1, 0, .1f}};
    private static final float[][] CROSSED = {{-.46f, -.62f, .66f}, {.9f, -.35f, .1f}, {-.95f, .20f, .16f}, {.2f, -.45f, .85f}, {-.62f, .74f, .20f}, {-.55f, -.70f, .35f}};
    private static final float[][] THROWN = {{.12f, .10f, 1}, {1, 0, -.1f}, {-.05f, .05f, 1}, {1, .2f, 0}, {0, .25f, 1}, {.5f, .9f, 0}};

    // Drawn back to throw, and the follow-through after the shurikens leave.
    private static final float[][] BACK = {{.42f, -.62f, -.66f}, {1, .30f, .1f}, {-.10f, .42f, .90f}, {.95f, .1f, .1f}, {0, .85f, .52f}, {.6f, .5f, -.4f}};
    private static final float[][] AFTER = {{-.05f, -.42f, .92f}, {1, 0, 0}, {-.42f, -.42f, .80f}, {.9f, .1f, .4f}, {-.38f, -.85f, .35f}, {.8f, .1f, .5f}};

    private KakashiRig() {
    }

    // The turn that takes a hanging length (down, outer side +x) to point along d with its outer side towards l.
    private static Quaternionf axis(float[] d, float[] l, float s) {
        Vector3f y = new Vector3f(d[0] * s, d[1], d[2]).normalize().negate();
        Vector3f x = new Vector3f(l[0], l[1] * s, l[2] * s);
        x.sub(new Vector3f(y).mul(x.dot(y))).normalize();
        return new Quaternionf().setFromNormalized(new Matrix3f(x, y, new Vector3f(x).cross(y)));
    }

    // The own turns of arm i's shoulder, elbow and wrist (0 the left one, 1 the right one).
    public static Quaternionf[] arm(int i, float k, float throwK) {
        float s = i == 0 ? 1 : -1;
        Quaternionf[] out = new Quaternionf[3];
        Quaternionf up = new Quaternionf();
        for (int j = 0; j < 3; j++) {
            Quaternionf w = axis(LOOSE[j * 2], LOOSE[j * 2 + 1], s).slerp(axis(CROSSED[j * 2], CROSSED[j * 2 + 1], s), k)
                    .slerp(axis(THROWN[j * 2], THROWN[j * 2 + 1], s), throwK);
            out[j] = new Quaternionf(up).conjugate().mul(w);
            up = w;
        }
        return out;
    }

    private static float part(float x, float a, float b) {
        x = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return x * x * (3 - 2 * x);
    }

    // The arm as it is drawn (previa/kakashi_susanoo.js, pose): crossed by k, winding up and throwing along wind (0 to 1,
    // steady), then after seconds since the throw (-1 = not yet). Each length arrives a little later than the one before.
    // With wind at 1 it is arm(i, k, 1), where the server lets the shurikens go.
    public static Quaternionf[] swing(int i, float k, float wind, float after, float sway) {
        float s = i == 0 ? 1 : -1;
        Quaternionf[] out = new Quaternionf[3];
        Quaternionf up = new Quaternionf();
        for (int j = 0; j < 3; j++) {
            Quaternionf w;
            Quaternionf thrown = axis(THROWN[j * 2], THROWN[j * 2 + 1], s);
            if (after >= 0) {
                w = thrown.slerp(axis(AFTER[j * 2], AFTER[j * 2 + 1], s), part(after, 0, 0.10f + 0.05f * j))
                        .slerp(axis(LOOSE[j * 2], LOOSE[j * 2 + 1], s), part(after, 0.28f + 0.07f * j, 0.95f + 0.1f * j));
            } else {
                float c = Math.max(0, Math.min(1, k * (1 + j * 0.25f) - j * 0.25f));
                w = axis(LOOSE[j * 2], LOOSE[j * 2 + 1], s).slerp(axis(CROSSED[j * 2], CROSSED[j * 2 + 1], s), c);
                if (wind > 0) {
                    w.slerp(axis(BACK[j * 2], BACK[j * 2 + 1], s), part(wind, 0, 0.42f))
                            .slerp(thrown, (float) Math.pow(part(wind, 0.46f, 0.96f), 1 + j * 0.5f));
                }
            }
            out[j] = new Quaternionf(up).conjugate().mul(w).rotateX(sway);
            up = w;
        }
        return out;
    }

    // Crossed, the left arm goes a little ahead so it lies over the right one.
    public static float ahead(int i, float k, float throwK) {
        return i == 0 ? 0.30f * k * (1 - throwK) : 0;
    }

    // Where the palm of hand i is, in model units.
    public static Vector3f hand(int i, float k, float throwK) {
        float s = i == 0 ? 1 : -1;
        Quaternionf[] q = arm(i, k, throwK);
        Matrix4f m = new Matrix4f().translation(0, 0, ahead(i, k, throwK));
        for (int j = 0; j < 3; j++) {
            float[] p = JOINT[j];
            m.translate(p[0] * s, p[1], p[2]).rotate(q[j]).translate(-p[0] * s, -p[1], -p[2]);
        }
        return m.transformPosition(new Vector3f(JOINT[3][0] * s, JOINT[3][1], JOINT[3][2]));
    }

    // Model units to the world: feet = where it stands, yaw in radians (the entity's), +z of the model to the front.
    public static Vec3 world(Vec3 feet, float yaw, Vector3f model) {
        double f = SUS_SCALE * BLOCK;
        double c = Math.cos(yaw), s = Math.sin(yaw);
        return feet.add((model.x * c - model.z * s) * f, model.y * f, (model.x * s + model.z * c) * f);
    }

    // Where the shuriken floats over hand i.
    public static Vec3 shurikenInHand(Vec3 feet, float yaw, int i, float k, float throwK) {
        return world(feet, yaw, hand(i, k, throwK).add(0, 0.55f, 0.25f));
    }
}
