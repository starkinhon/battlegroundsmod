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

    // A world point in the golem's own units (origin at its base, -z forward), with the body's height offset.
    private Vector3f local(Vec3 w, double yOff) {
        double dx = w.x - pos.x, dy = w.y - pos.y, dz = w.z - pos.z, c = Math.cos(-yaw), s = Math.sin(-yaw);
        return new Vector3f((float) ((dx * c + dz * s) / S), (float) (dy / S - yOff), (float) ((-dx * s + dz * c) / S));
    }

    // The shoulder turned so the straight arm points at the world point w.
    private Quaternionf aim(int side, Vec3 w, double yOff) {
        Vector3f sh = new Vector3f(side * 5.4f, 10.6f, 0), to = local(w, yOff).sub(sh);
        if (to.lengthSquared() < 1.0E-4f) {
            return new Quaternionf();
        }
        return new Quaternionf().rotationTo(new Vector3f(0, -1, 0), to.normalize());
    }

    private static Quaternionf hang(int side, double breathe) {
        return new Quaternionf().rotationXYZ((float) breathe, 0, side * 0.15f);
    }

    @Override
    boolean draw(double t, Vec3 cam) {
        if (leaveAt >= 0 && t > leaveAt + 1.6 || t > 30) {
            return false;
        }
        double rise = WoodGeo.easeOut3(t / 2.0), sink = leaveAt >= 0 ? WoodGeo.smooth((t - leaveAt) / 1.5) : 0;
        double yOff = -3 - 27 * (1 - rise) - 30 * sink;
        double breathe = Math.sin(t * 1.1) * 0.04;
        Quaternionf r = hang(1, breathe - 0.6 * (1 - rise)), l = hang(-1, -breathe - 0.6 * (1 - rise));
        // the punch: the right arm up and back (0.8 s, the shadow on the ground), down onto the spot, back after 1.2 s
        if (punchAt >= 0 && punchP != null) {
            double k = t - punchAt;
            Quaternionf wind = new Quaternionf().rotationTo(new Vector3f(0, -1, 0), new Vector3f(0.2f, 0.9f, 0.45f).normalize());
            Quaternionf hit = aim(1, punchP, yOff);
            if (k < 0.8) {
                r = r.slerp(wind, (float) WoodGeo.smooth(k / 0.8), new Quaternionf());
            } else if (k < 1.0) {
                double q = (k - 0.8) / 0.2;
                r = new Quaternionf(wind).slerp(hit, (float) (q * q));
            } else if (k < 2.2) {
                r = hit;
            } else if (k < 3.0) {
                r = new Quaternionf(hit).slerp(r, (float) WoodGeo.smooth((k - 2.2) / 0.8));
            }
        }
        // the grab: the left hand sweeps the ground (1 s); caught, it lifts and slams; blocked, it bounces back
        if (grabAt >= 0 && grabA != null) {
            double k = t - grabAt;
            Vec3 lift = pos.add(dir.x * 9 * S, 16 * S, dir.z * 9 * S);
            if (blockAt >= 0) {
                double q = WoodGeo.smooth((t - blockAt) / 0.4);
                Vec3 at = grabA.lerp(grabB, Math.min(1, (blockAt - grabAt) / 1.0));
                l = aim(-1, at, yOff).slerp(l, (float) q);
            } else if (slamAt >= 0) {
                double q = t - slamAt;
                Quaternionf hit = aim(-1, slamP, yOff);
                l = q < 0.8 ? hit : new Quaternionf(hit).slerp(l, (float) WoodGeo.smooth((q - 0.8) / 0.8));
            } else if (caughtAt >= 0) {
                double q = WoodGeo.smooth((t - caughtAt) / 1.0);
                Vec3 from = grabA.lerp(grabB, Math.min(1, (caughtAt - grabAt) / 1.0));
                l = aim(-1, from, yOff).slerp(aim(-1, lift, yOff), (float) q);
            } else if (k < 1.0) {
                double q = WoodGeo.smooth(k);
                l = aim(-1, grabA.lerp(grabB, q), yOff);
            } else if (k < 1.8) {
                l = aim(-1, grabB, yOff).slerp(l, (float) WoodGeo.smooth((k - 1.0) / 0.8));
            }
        }
        double shake = blockAt >= 0 && t - blockAt < 1.2 ? Math.sin((t - blockAt) * 7) * 0.15 : 0;

        EscModel m = EscModel.get("golem_madeira");
        if (m == null) {
            return true;
        }
        try {
            m.rest();
            // the sculpture faces +z, the technique -z: half a turn, so its right arm ("D") is the one at +x here
            m.bone("raiz").move.y = (float) yOff;
            m.bone("cab").turn.rotationYXZ((float) Math.sin(t * 0.6) * 0.07f, 0.04f, (float) -shake);
            m.bone("drag").turn.rotationYXZ((float) Math.sin(t * 0.8 + 1) * 0.09f, (float) Math.sin(t * 1.1) * 0.05f, 0);
            m.bone("braD").turn.set(-r.x, r.y, -r.z, r.w);
            m.bone("braE").turn.set(-l.x, l.y, -l.z, l.w);
            m.bone("antD").turn.rotationX(elbow(t, punchAt, 0.7, 2.6));
            m.bone("antE").turn.rotationX(elbow(t, grabAt, 0, slamAt >= 0 ? slamAt - grabAt + 1.2 : caughtAt >= 0 ? 30 : 1.4));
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

    // The elbow hangs bent and straightens (0.25 s each way) while the arm points at something.
    private static float elbow(double t, double at, double from, double to) {
        double k = at < 0 ? 0 : WoodGeo.smooth((t - at - from) / 0.25) * (1 - WoodGeo.smooth((t - at - to) / 0.25));
        return (float) (-0.42 + 0.40 * k);
    }
}
