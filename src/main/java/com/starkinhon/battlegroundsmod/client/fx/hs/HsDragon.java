// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.hs;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.EscModel;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Mokuton: Mokuryū no Jutsu, the approved page's dragao scene (forja/hashirama-boss/hashirama.js SCENES.dragao).
// The page's frame sits on the hole (yaw 0, so page axes = world axes, 0.9 blocks a unit). The warning, the burst and the
// spiral rise play here on their own clock exactly like the page; the chase comes from the server tick by tick (a = 2:
// head position, dir = heading); then a = 3 it missed and stuck its head in the ground, a = 4 it caught the target (pos =
// target's feet: it coils and drinks chakra), a = 5 it lifts and slams, a = 7 it goes away early.
// The body is sculpted (drawBody).
final class HsDragon extends HsFx.Fx {
    static final int NB = 64, NM = 70;
    static final double SP = 0.4, BK = 1.45, BL = (NB - 1) * SP;
    static final float PU = HsWood.PU;

    final Vector3d[] trail = new Vector3d[NB];
    final Quaternionf q = new Quaternionf();
    final float[][] mseed = new float[NM][4];
    Vector3d head = new Vector3d(0, -3.2, 0), hp = new Vector3d(0, -3.2, 0), vel = new Vector3d(0, 1, 0), sA = new Vector3d(), dirT = new Vector3d(0, 0, -1), c;
    Vector3d s0, s1;
    double s1At = -1;
    int phase;
    double phaseAt, lastT, pebT, clumpAcc, lastUp, jaw, disAt = -1, disLen = 1;
    boolean roared;
    // the end-game version (HsEpic.dragons): three times the size, every move from the server
    double scale = 1;
    boolean epic;
    final float seed = HsFx.RNG.nextFloat() * 30;

    HsDragon() {
        for (int i = 0; i < NB; i++) {
            trail[i] = new Vector3d(0, -3.2 - i * SP, 0);
        }
        for (float[] m : mseed) {
            for (int k = 0; k < 4; k++) {
                m[k] = HsFx.RNG.nextFloat();
            }
        }
    }

    static double radiusAt(double u) {
        return BK * (u < 0.06 ? 0.78 + 0.18 * u / 0.06 : 0.96 - 0.08 * Math.sin(u * 9.0) * 0.5) * (u > 0.6 ? Math.max(0.06, 1 - Math.pow((u - 0.6) / 0.4, 1.6) * 0.94) : 1);
    }

    Vector3d page(Vec3 w) {
        double u = PU * scale;
        return new Vector3d((w.x - pos.x) / u, (w.y - pos.y) / u, (w.z - pos.z) / u);
    }

    @Override
    Matrix4f frame(Vec3 cam) {
        return super.frame(cam).scale((float) scale);
    }

    @Override
    void event(int kind, Vec3 p, Vec3 d, float a, float b, float cc, double now) {
        double t = now - born;
        int k = (int) a;
        if (k == 0 && b > 0.5f) {
            // the end-game dragons: bursting out of the ground at pos, the server sends the head every tick
            epic = true;
            scale = Math.max(1, cc);
            for (int i = 0; i < NB; i++) {
                trail[i].set(0, -i * SP, 0);
            }
            hp.set(0, 0, 0);
            head.set(hp);
            vel.set(0, 17, 0);
            set(2, t);
            return;
        }
        if (k == 0) {
            Vector3d f = new Vector3d(d.x, 0, d.z);
            if (f.lengthSquared() > 1.0E-6) {
                dirT.set(f.normalize());
            }
            return;
        }
        if (k == 2) {
            Vector3d at = page(p);
            if (s1 == null) {
                s0 = new Vector3d(hp);
            } else {
                s0 = s1;
            }
            s1 = at;
            s1At = t;
            if (d.lengthSqr() > 1.0E-6) {
                vel.set(d.x, d.y, d.z).normalize().mul(17);
            }
            if (phase < 2) {
                set(2, t);
            }
        } else if (k == 3 && phase < 3) {
            hp.set(page(p));
            set(3, t);
            if (!epic) {
                disAt = t + 2.0;
            }
        } else if (k == 4 && phase < 4) {
            c = page(p);
            set(4, t);
        } else if (k == 5 && phase == 4) {
            set(5, t);
            lastUp = 0;
        } else if (k == 7 && disAt < 0) {
            disAt = t;
            disLen = 0.8;
        }
    }

    void set(int ph, double t) {
        phase = ph;
        phaseAt = t;
    }

    void pushTrail(Vector3d p) {
        if (p.distance(trail[1]) < SP) {
            trail[0].set(p);
            return;
        }
        Vector3d last = trail[NB - 1];
        System.arraycopy(trail, 0, trail, 1, NB - 1);
        trail[0] = last.set(p);
    }

    void orientHead(Vector3d dir, float k) {
        if (dir.lengthSquared() < 1.0E-8) {
            return;
        }
        Vector3f d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).normalize();
        Quaternionf to = new Quaternionf().rotationTo(0, 0, -1, d.x, d.y, d.z);
        q.slerp(to, k);
    }

    static float[] dirt(Vec3 at) {
        net.minecraft.client.multiplayer.ClientLevel lv = Minecraft.getInstance().level;
        float r = 0.45f, g = 0.34f, b = 0.22f;
        if (lv != null) {
            BlockPos bp = BlockPos.containing(at.x, HsFx.ground(at) - 0.5, at.z);
            int col = lv.getBlockState(bp).getMapColor(lv, bp).col;
            if (col != 0) {
                r = (col >> 16 & 255) / 255f;
                g = (col >> 8 & 255) / 255f;
                b = (col & 255) / 255f;
            }
        }
        float k = 0.75f + 0.3f * HsFx.RNG.nextFloat(), m = 0.35f + 0.5f * HsFx.RNG.nextFloat();
        return new float[] {Mth.lerp(m, r, 0.36f) * k, Mth.lerp(m, g, 0.26f) * k, Mth.lerp(m, b, 0.16f) * k};
    }

    @Override
    boolean draw(double t, Vec3 cam) {
        double dt = Math.max(0, Math.min(0.1, t - lastT));
        lastT = t;
        if (t > 25 || disAt >= 0 && t > disAt + disLen) {
            return false;
        }
        double tt = t - phaseAt;
        Matrix4f m = frame(cam);
        net.minecraft.util.RandomSource R = HsFx.RNG;
        // ---- warning: the ground cracks in a circle and shakes, dirt hopping in place
        if (phase == 0) {
            double k = WoodGeo.clamp((t - 0.3) / 0.75, 0, 1);
            float half = (float) (0.6 + 2.8 * WoodGeo.easeOut3(k));
            if (t > 0.3) {
                HsFx.crack(m, 0, 0, 4.5f, 0, 0, 0, -1, 1, 0.3f, 2, half, 1, seed);
                pebT -= dt;
                if (pebT <= 0) {
                    pebT = 0.06;
                    for (int i = 0; i < 3 + 4 * k; i++) {
                        double a = R.nextDouble() * 6.283, dd = R.nextDouble() * half;
                        Vec3 at = toWorld(Math.cos(a) * dd, 0.1, Math.sin(a) * dd);
                        HsFx.Debris.add(at, new Vec3((R.nextDouble() - 0.5) * 1.2, 1.5 + 3.5 * k * R.nextDouble(), (R.nextDouble() - 0.5) * 1.2).scale(PU),
                                (float) (0.1 + 0.18 * R.nextDouble()) * PU, dirt(at));
                    }
                }
            }
            if (t > 1.05) {
                set(1, t);
                tt = 0;
                hp.set(0, -3.2, 0);
            } else {
                return true;
            }
        }
        // ---- the burst: spiral up, then arc over the top turning to the target and roar
        if (phase == 1) {
            double D1 = 0.62, D2 = 1.05;
            HsFx.crack(m, 0, 0, 4.5f, 0, 0, 0, -1, 1, 0.3f, 2, 3.4f, (float) Math.max(0, 1 - tt / 0.5), seed);
            Vector3d want;
            if (tt < D1) {
                double k = WoodGeo.easeOut3(tt / D1), a = 0.8 + 5.2 * k, rr = 0.3 + 1.6 * k;
                want = new Vector3d(Math.cos(a) * rr, -3.2 + 15 * k, Math.sin(a) * rr);
                sA.set(want);
                jaw = -0.08;
            } else {
                double qq = WoodGeo.clamp((tt - D1) / D2, 0, 1), e = qq * qq * (3 - 2 * qq);
                want = new Vector3d(sA).fma(4 * e, dirT).add(0, 2.2 * Math.sin(Math.min(1, qq * 1.4) * Math.PI * 0.5) - 1.6 * qq * qq * qq, 0);
                double roar = WoodGeo.smooth((qq - 0.12) / 0.15) * (1 - WoodGeo.smooth((qq - 0.62) / 0.2));
                jaw = -(0.08 + 0.95 * roar);
                roared |= qq > 0.27;
            }
            if (dt > 0) {
                vel.set(want).sub(hp).div(Math.max(dt, 1.0E-3));
            }
            hp.set(want);
            pushTrail(hp);
            orientHead(vel, 0.35f);
            if (tt < 1.1) {
                clumpAcc += dt * 80;
                while (clumpAcc >= 1) {
                    clumpAcc--;
                    int i = (int) Math.floor(R.nextDouble() * NB * 0.7);
                    Vector3d p = trail[i];
                    if (p.y < 0.3 || p.y > 11) {
                        continue;
                    }
                    double a = R.nextDouble() * 6.283, rad = radiusAt(i / (double) (NB - 1));
                    Vec3 o = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 at = toWorld(p.x + o.x * rad * 0.95, p.y, p.z + o.z * rad * 0.95);
                    HsFx.Debris.add(at, o.scale(1 + 2.5 * R.nextDouble()).add(0, R.nextDouble() * 2.5, 0).scale(PU), (float) (0.14 + 0.32 * R.nextDouble() * R.nextDouble()) * PU, dirt(at));
                }
            }
            if (tt > D1 + D2) {
                set(2, t);
                vel.normalize().mul(17);
            }
        } else if (phase == 2) {
            // ---- the chase: the server's head, one tick behind and smooth
            if (s1 != null) {
                double k = WoodGeo.clamp((t - s1At) / 0.05, 0, 1);
                hp.set(s0).lerp(s1, k);
            } else {
                hp.fma(dt, vel);
            }
            pushTrail(hp);
            orientHead(vel, 0.35f);
            jaw = -(0.32 + 0.14 * Math.sin(HsFx.now() * 12));
        } else if (phase == 3) {
            // ---- missed: the head bores straight down, dragging the body over the arch and into the hole after it, slower
            // and slower, until only the tail is left out
            double left = Math.max(0, 1 - tt / 1.9), sp = 19 * Math.pow(left, 1.5);
            if (sp > 0) {
                vel.normalize().lerp(new Vector3d(0, -1, 0), Math.min(1, dt * 3)).normalize().mul(17);
                hp.fma(dt * sp / 17, vel);
                pushTrail(hp);
            }
            orientHead(vel, 0.35f);
        } else if (phase == 4 || phase == 5 || phase == 6) {
            if (phase == 4) {
                // ---- caught: coils round the target and drinks its chakra
                double w = Math.min(1, tt / 0.5);
                for (int i = 0; i < NB; i++) {
                    double u = i / (double) (NB - 1);
                    double a = 1 + u * BL / 3.3;
                    Vector3d coil = new Vector3d(c.x + Math.cos(a) * 3.1, c.y + 0.9 + (1 - u) * 4.6, c.z + Math.sin(a) * 3.1);
                    trail[i].lerp(coil, w * w);
                }
                Vector3d hd = new Vector3d(c).add(3.0, 7.0, 2.2);
                head.lerp(hd, Math.min(1, dt * 6));
                orientHead(new Vector3d(c.x, c.y + 1.4, c.z).sub(head), 0.2f);
                trail[0].set(head);
            } else if (phase == 5) {
                // ---- lifts and slams
                double k = tt / 0.5, up = Math.sin(Math.min(1, k) * Math.PI) * 3.5, dUp = up - lastUp;
                lastUp = up;
                for (int i = 0; i < NB; i++) {
                    trail[i].y += dUp * (1 - WoodGeo.smooth((i / (double) (NB - 1) - 0.65) / 0.35));
                }
                head.y += dUp;
                if (k >= 1) {
                    set(6, t);
                    if (disAt < 0) {
                        disAt = t + 1.6;
                    }
                }
            }
        }
        if (phase < 4) {
            head.set(trail[0]);
        }
        float dis = disAt >= 0 ? (float) WoodGeo.smooth((t - disAt) / disLen) : 0;
        drawBody(m, t, dt, tt, dis);
        if (dis < 1) {
            Vector3f[] ax = HsFx.camAxes();
            HsWood.Tris tr = new HsWood.Tris();
            // the stolen chakra: each grain with its own curve and rhythm, from the target to the mouth
            if (phase == 4 && tt > 0.5) {
                double now = HsFx.now();
                for (float[] s : mseed) {
                    double life = (now * (0.6 + 0.8 * s[0]) + s[3]) % 1, e = life * life;
                    Vector3d st = new Vector3d(c).add(Math.cos(s[1] * 6.28) * 0.4, 0.4 + s[2] * 1.4, Math.sin(s[1] * 6.28) * 0.4);
                    Vector3d ctrl = new Vector3d(st).lerp(head, 0.5).add(Math.cos(s[1] * 9) * 1.3, 0.6, Math.sin(s[1] * 9) * 1.3);
                    Vector3d a = new Vector3d(st).lerp(ctrl, e), b = new Vector3d(ctrl).lerp(head, e);
                    Vector3d p = a.lerp(b, e);
                    Vector3f w = m.transformPosition(new Vector3f((float) p.x, (float) p.y, (float) p.z));
                    float size = (0.06f + 0.22f * s[2] * s[2]) * PU * 0.5f;
                    tr.sprite(w.x, w.y, w.z, size, ax[0].x, ax[0].y, ax[0].z, ax[1].x, ax[1].y, ax[1].z, 0.3f, 0.65f, 1f, 0.8f);
                }
            }
            HsWood.imm(6, new Matrix4f(), tr, false, sh -> {
                sh.safeGetUniform("Tint").set(0.95f, 0.97f, 1f);
                sh.safeGetUniform("Alpha").set(0.6f);
            });
        }
        return true;
    }

    // ---------- the sculpted dragon (EscModel "dragao_madeira", tools/escultura/dragao_madeira.py), posed as on the
    // preview page (previa/dragao_madeira.js): the spine laid on the trail with a wave running down it, the trunk and the
    // arms trailing the head ----------

    // page units in one unit of the sculpture, and its spine's joints
    private static final double U = 1.49;
    private static final int JOINTS = 26;
    // materials without an ink outline
    private static final int EYE = 4, THROAT = 3;
    private final Vector3f side = new Vector3f();
    private double chase, hold;

    // The point d sculpture units behind the head along the trail, in the sculpture's units.
    private Vector3f along(double d, double t) {
        double left = d * U;
        int i = 0;
        double len = trail[0].distance(trail[1]);
        while (left > len && i < NB - 2) {
            left -= len;
            i++;
            len = trail[i].distance(trail[i + 1]);
        }
        Vector3d p = new Vector3d(trail[i]).lerp(trail[i + 1], len < 1.0E-6 ? 0 : left / len).div(U);
        double wave = (0.10 + 0.32 * chase) * (1 - hold) * WoodGeo.smooth(d / 3), w = d * 0.62 - t * (1.5 + 4.7 * chase);
        double squeeze = 0.10 * hold * Math.sin(t * 5.5 - d * 0.9);
        if (c != null) {
            p.x -= (p.x - c.x / U) * squeeze;
            p.z -= (p.z - c.z / U) * squeeze;
        }
        return new Vector3f((float) (p.x + Math.cos(w * 0.9 + 1) * wave * 0.8), (float) (p.y + Math.sin(w) * wave), (float) p.z);
    }

    private void drawBody(Matrix4f frame, double t, double dt, double tt, float dis) {
        EscModel e = EscModel.get("dragao_madeira");
        if (e == null) {
            return;
        }
        try {
            chase += ((phase == 2 ? 1 : 0) - chase) * Math.min(1, dt * 6);
            hold += ((phase >= 4 ? 1 : 0) - hold) * Math.min(1, dt * 5);
            float open = (float) Math.max(0, -jaw), roar = (float) WoodGeo.smooth((open - 0.45) / 0.4), shake = roar * (float) Math.sin(t * 47) * 0.03f;
            Vector3f front = q.transform(new Vector3f(0, 0, -1));
            front.y += shake;
            front.normalize();
            // the head stays upright; pointing straight up or down it keeps the side it had
            Vector3f level = new Vector3f(0, 1, 0).cross(front);
            if (side.lengthSquared() < 0.5f) {
                side.set(level.lengthSquared() > 0.05f ? level : new Vector3f(1, 0, 0));
            } else if (level.lengthSquared() > 0.12f) {
                side.lerp(level.normalize(), (float) Math.min(1, dt * 7));
            }
            side.fma(-side.dot(front), front);
            if (side.lengthSquared() < 1.0E-4f) {
                side.set(1, 0, 0).fma(-front.x, front);
            }
            side.normalize();
            e.rest();
            Vector3f at = new Vector3f((float) (head.x / U), (float) (head.y / U), (float) (head.z / U)).fma(0.7f * roar, front);
            e.bone("cab").frame(at, side, front);
            Vector3f x = new Vector3f(side);
            for (int i = 0; i < JOINTS; i++) {
                double d = 0.55 + i * EscModel.SPINE_STEP;
                Vector3f p = along(d, t), f = along(d - 0.35, t).sub(along(d + 0.35, t));
                if (f.lengthSquared() < 1.0E-6f) {
                    f.set(front);
                }
                f.normalize();
                if (i < 5) {
                    float w = 1 - i / 5f;
                    p.lerp(new Vector3f(at).fma((float) -(d - 0.15), front), w * w);
                }
                if (i < 3) {
                    f.lerp(front, (3 - i) / 4f).normalize();
                }
                x.fma(-x.dot(f), f);
                if (x.lengthSquared() < 1.0E-4f) {
                    x.set(side);
                }
                x.normalize();
                e.bone("c" + i).frame(p, x, f);
            }
            e.bone("jaw").turn.rotationX(0.06f + 0.70f * open + shake + 0.10f * (float) (hold * Math.sin(t * 5.5)));
            for (int i = 1; i <= 3; i++) {
                float k = i == 1 ? 0.6f : i == 2 ? 1 : 1.5f, lag = (i - 1) * 0.8f;
                float swing = (float) (Math.sin(t * (1.3 + 3.9 * chase) - lag) * (0.06 + 0.04 * chase)) - k * roar * (0.20f + 0.05f * (float) Math.sin(t * 21 - lag * 2));
                e.bone("tr" + i).turn.rotationZYX(0, (float) Math.sin(t * 0.9 - lag * 0.9) * (0.03f + 0.02f * i), swing);
            }
            for (int s = 0; s < 2; s++) {
                String n = s == 0 ? "E" : "D";
                float g = s == 0 ? 1 : -1, w = (float) (Math.sin(t * (1.2 + 5 * chase) + s * 2) * (0.08 + 0.20 * chase)), grip = (float) Math.max(0.45 * hold, 0.5 * roar);
                e.bone("p" + n).turn.rotationZYX(g * (0.10f + 0.2f * w), g * (w * 0.5f + 0.55f * (float) chase - grip * 0.6f), w * 0.8f);
                e.bone("m" + n).turn.rotationZYX(0, -0.25f * g * grip, -0.5f * w - 0.5f * grip);
                e.bone("g" + n).turn.rotationX(0.25f * w + 0.5f * (float) hold - 0.45f * roar);
            }
            e.solve();
            e.place(new Matrix4f(frame).scale((float) U));
            e.set("Time", (float) t);
            e.set("A", 1);
            e.set("GlowPass", 0);
            // the frame's origin can be deep in the ground (the giant one is born 25 blocks down): the light comes from
            // whichever part of the body is out in the open
            float lit = bright;
            for (int i = 0; i < NB; i += 21) {
                lit = Math.max(lit, HsWood.bright(pos.add(new Vec3(trail[i].x, trail[i].y, trail[i].z).scale(PU * scale))));
            }
            e.set("Claro", lit);
            e.set("Some", dis);
            e.set("Sem", seed);
            e.set("Suga", phase == 4 ? (float) WoodGeo.smooth((tt - 0.5) / 0.4) : 0);
            e.solid(0, 1, 0.024f, mat -> mat != EYE && mat != THROAT);
        } catch (RuntimeException ex) {
            e.fail(ex);
        }
    }
}
