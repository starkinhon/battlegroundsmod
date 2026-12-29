// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3d;
import org.joml.Quaterniond;

import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

// The page's puppet (forja rig.js) running inside the game: a pose is where the hip and the feet are and where the arms
// point, and the legs are solved so a planted foot doesn't slide. The Gear 5 moves last as long as the target makes them
// last, so their poses can't be baked into the animation files like the others.
// Units: model pixels, y up, front = +z, his right = -x. In the scene he is one more thing with a place, a turn and a size.
final class G5Boneco {
    // one block of the model in blocks of the world
    static final double S = .9375 / 16;
    static final int IN = 1, OUT = 2, INOUT = 0, LINEAR = 3;
    private static final double D = Math.PI / 180;

    // the channels of a pose
    private static final int HIP = 0, YAW = 1, CY = 2, LEAN = 3, TILT = 4, RA = 5, RE = 6, LA = 7, LE = 8, HP = 9, FR = 10, FL = 11, SR = 12, SL = 13, XR = 14, XL = 15, N = 16;
    // who pulls and who follows, in ticks
    private static final double[] LAG = {-.5, -.3, -.5, -.3, -.3, 0, 0, 0, 0, -.6, 0, 0, 0, 0, 0, 0};
    private static final double[][] BASE = {{0, 12, 0}, {0}, {0}, {0}, {0}, {0, -86}, {0}, {0, -86}, {0}, {0}, {-2.2, 0, 0}, {2.2, 0, 0}, {0, 0, 0}, {0, 0, 0}, {1}, {1}};

    // One key of a pose: only what is said changes from the key before (and the turns go back to 0).
    static class Chave {
        final double t;
        int ease = INOUT;
        final double[][] c = new double[N][];
        private V3 r, l;

        Chave(double t) {
            this.t = t;
        }

        Chave hip(double x, double y, double z) {
            c[HIP] = new double[] {x, y, z};
            return this;
        }

        Chave fr(double x, double y, double z) {
            c[FR] = new double[] {x, y, z};
            return this;
        }

        Chave fl(double x, double y, double z) {
            c[FL] = new double[] {x, y, z};
            return this;
        }

        Chave ra(double yaw, double pitch) {
            c[RA] = new double[] {yaw, pitch};
            return this;
        }

        Chave la(double yaw, double pitch) {
            c[LA] = new double[] {yaw, pitch};
            return this;
        }

        Chave sr(double x, double y, double z) {
            c[SR] = new double[] {x, y, z};
            return this;
        }

        Chave sl(double x, double y, double z) {
            c[SL] = new double[] {x, y, z};
            return this;
        }

        Chave yaw(double a) {
            return um(YAW, a);
        }

        Chave cy(double a) {
            return um(CY, a);
        }

        Chave lean(double a) {
            return um(LEAN, a);
        }

        Chave tilt(double a) {
            return um(TILT, a);
        }

        Chave hp(double a) {
            return um(HP, a);
        }

        Chave re(double a) {
            return um(RE, a);
        }

        Chave le(double a) {
            return um(LE, a);
        }

        Chave xr(double a) {
            return um(XR, a);
        }

        Chave xl(double a) {
            return um(XL, a);
        }

        // where each arm points, in the scene's frame (x+ = his left, y+ = up, z+ = the target)
        Chave R(double x, double y, double z) {
            r = v(x, y, z);
            return this;
        }

        Chave L(double x, double y, double z) {
            l = v(x, y, z);
            return this;
        }

        Chave ease(int e) {
            ease = e;
            return this;
        }

        private Chave um(int k, double a) {
            c[k] = new double[] {a};
            return this;
        }

        // the same pose at another time
        Chave em(double t) {
            Chave k = new Chave(t);
            System.arraycopy(c, 0, k.c, 0, N);
            k.r = r;
            k.l = l;
            return k;
        }
    }

    static Chave K(double t) {
        Chave k = new Chave(t);
        for (int i : new int[] {YAW, CY, LEAN, TILT, HP, RE, LE, SR, SL, XR, XL}) {
            k.c[i] = BASE[i];
        }
        return k;
    }

    // standing, as the game's own idle
    static Chave parado(double t) {
        return K(t).hip(0, 11.9, 0).fr(-2.2, 0, .6).fl(2.2, 0, -.6).ra(30, -84).la(-30, -84);
    }

    private static double[] dirB(Chave k, V3 d) {
        double c = (k.c[YAW][0] + k.c[CY][0]) * D;
        V3 n = d.clone().norm();
        double x = n.x * Math.cos(c) - n.z * Math.sin(c), z = n.x * Math.sin(c) + n.z * Math.cos(c);
        return new double[] {Math.atan2(-x, z) / D, Math.asin(cl(n.y, -1, 1)) / D};
    }

    // The keys in order, each one filled in from the one before.
    static List<Chave> fill(Chave... keys) {
        return fill(List.of(keys));
    }

    static List<Chave> fill(List<Chave> keys) {
        List<Chave> out = new ArrayList<>();
        double[][] antes = BASE;
        for (Chave k : keys) {
            Chave q = new Chave(k.t);
            q.ease = k.ease;
            for (int i = 0; i < N; i++) {
                q.c[i] = k.c[i] != null ? k.c[i] : antes[i];
            }
            if (k.r != null) {
                q.c[RA] = dirB(q, k.r);
            }
            if (k.l != null) {
                q.c[LA] = dirB(q, k.l);
            }
            antes = q.c;
            out.add(q);
        }
        return out;
    }

    private static double ease(int e, double u) {
        return switch (e) {
            case IN -> Math.pow(u, 1.8);
            case OUT -> 1 - Math.pow(1 - u, 3);
            case LINEAR -> u;
            default -> u * u * (3 - 2 * u);
        };
    }

    private static double[] chan(List<Chave> ks, int c, double t) {
        t = Math.max(ks.get(0).t, Math.min(ks.get(ks.size() - 1).t, t - LAG[c]));
        int i = 0;
        while (i < ks.size() - 2 && ks.get(i + 1).t <= t) {
            i++;
        }
        Chave a = ks.get(i), b = ks.get(Math.min(ks.size() - 1, i + 1));
        double u = ease(b.ease, cl((t - a.t) / Math.max(1e-6, b.t - a.t)));
        double[] x = a.c[c], y = b.c[c], r = new double[x.length];
        for (int j = 0; j < r.length; j++) {
            r[j] = x[j] + (y[j] - x[j]) * u;
        }
        if (c == FR || c == FL) {
            // a foot that changes place on the ground takes a step
            double d = Math.hypot(y[0] - x[0], y[2] - x[2]);
            if (x[1] < .1 && y[1] < .1 && d > .5) {
                r[1] += Math.min(3, d * .35) * Math.sin(Math.PI * u);
            }
        }
        return r;
    }

    // One solved part: where it hangs from, how it is turned and how long it is.
    static final class Parte {
        final V3 pos = new V3(), scale = v(1, 1, 1);
        final Quaterniond q = new Quaterniond();
        boolean visible = true;

        private void set(V3 p, Quaterniond r) {
            pos.copy(p);
            q.set(r);
            scale.set(1, 1, 1);
        }
    }

    final Parte head = new Parte(), body = new Parte(), armR = new Parte(), armL = new Parte(), legR = new Parte(), legL = new Parte();
    // his place in the scene: feet, turn, size
    final V3 pos = new V3(), scale = v(1, 1, 1);
    final Quaterniond q = new Quaterniond();

    private static Quaterniond qE(double x, double y, double z) {
        return new Quaterniond().rotateY(y * D).rotateX(x * D).rotateZ(z * D);
    }

    private static V3 dir(double y, double p) {
        return v(-Math.sin(y * D) * Math.cos(p * D), Math.sin(p * D), Math.cos(y * D) * Math.cos(p * D));
    }

    static Quaterniond base(V3 x, V3 y, V3 z) {
        return new Quaterniond().setFromNormalized(new Matrix3d(x.x, x.y, x.z, y.x, y.y, y.z, z.x, z.y, z.z));
    }

    // The pose of a single key, held.
    void pose(Chave k) {
        Chave a = k.em(0), b = k.em(9);
        pose(fill(a, b), 5);
    }

    void pose(List<Chave> ks, double t) {
        double[][] p = new double[N][];
        for (int i = 0; i < N; i++) {
            p[i] = chan(ks, i, t);
        }
        double chest = p[YAW][0] + p[CY][0];
        Quaterniond R = qE(p[LEAN][0], chest, p[TILT][0]), Y = qE(0, chest, 0), HY = qE(0, p[YAW][0] + p[CY][0] * .4, 0);
        V3 H = v(p[HIP][0], p[HIP][1], p[HIP][2]);
        V3 fr = v(p[FR][0], p[FR][1], p[FR][2]), fl = v(p[FL][0], p[FL][1], p[FL][2]);
        // a leg that doesn't reach its foot brings the whole body down until it does
        for (int n = 0; n < 6; n++) {
            for (int s = -1; s <= 1; s += 2) {
                V3 f = s < 0 ? fr : fl, j = v(s * 1.9, 0, 0).gira(HY).add(H);
                double h = Math.hypot(j.x - f.x, j.z - f.z), m = Math.sqrt(Math.max(0, 144 - h * h));
                if (j.y - f.y > m + .4) {
                    H.y -= j.y - f.y - m - .4;
                }
            }
        }
        body.set(v(0, 12, 0).gira(R).add(H), R);
        head.set(body.pos, qE(p[HP][0], chest + 57.3 * Math.sin(-chest * D), 0));
        V3 fw = v(0, 0, 1).gira(HY);
        for (int s = -1; s <= 1; s += 2) {
            V3 f = s < 0 ? fr : fl, j = v(s * 1.9, 0, 0).gira(HY).add(H);
            double bend = cl((12 - j.dist(f)) / 4);
            V3 knee = j.clone().mais(fw, 2.4 * bend), up = knee.sub(f).norm(), top = f.clone().mais(up, 12), d = up.clone().vezes(-1);
            // a foot in the air too close to the hip: the leg's block can't shrink, so it hangs from the hip and opens
            V3 g = top.clone().sub(j);
            double gl = g.len(), max = f.y < .05 ? 5.5 : 3.4;
            if (gl > max) {
                top.mais(g, -(gl - max) / gl);
                if (top.y + d.y * 12 < 0 && top.y < 12) {
                    V3 h = v(d.x, 0, d.z);
                    if (h.len() < .15) {
                        h.copy(fw).vezes(-1);
                    }
                    double y = -top.y / 12;
                    d = h.norm().vezes(Math.sqrt(Math.max(0, 1 - y * y))).y(y);
                }
            }
            V3 y = d.clone().vezes(-1).norm(), x = y.clone().cross(fw).norm(), z = x.clone().cross(y);
            (s < 0 ? legR : legL).set(top, base(x, y, z));
        }
        for (int s = -1; s <= 1; s += 2) {
            double[] a = p[s < 0 ? RA : LA], o = p[s < 0 ? SR : SL];
            double e = p[s < 0 ? RE : LE][0];
            V3 top = v(s * 5 + o[0], 10 + o[1], o[2]).gira(R).add(H).add(v(0, -1.6, -1.8).gira(Y).vezes(e));
            Parte arm = s < 0 ? armR : armL;
            arm.set(top, new Quaterniond(Y).mul(qE(-(90 + a[1]), -a[0], 0)));
            arm.scale.y = p[s < 0 ? XR : XL][0];
        }
    }

    void poe(double x, double y, double z, double yaw) {
        pos.set(x, y, z);
        q.rotationY(yaw);
    }

    // turns the whole body about a point of it (from the feet, in the scene)
    void tomba(Quaterniond r, double altura) {
        V3 c = v(0, altura, 0);
        pos.add(c.clone().sub(c.clone().gira(r)));
        q.premul(r);
    }

    // stretches and squashes the whole body, keeping its volume
    void amassa(double s) {
        double l = 1 / Math.sqrt(s);
        scale.set(l, s, l);
    }

    // a point of one of his parts (model pixels), in the scene
    V3 naMao(Parte p, double x, double y, double z) {
        return doCorpo(v(x, y, z).vezes(p.scale).gira(p.q).add(p.pos));
    }

    V3 doCorpo(V3 px) {
        return px.vezes(S).vezes(scale).gira(q).add(pos);
    }

    // where a part points, in the scene
    V3 praOnde(Parte p, double x, double y, double z) {
        return v(x, y, z).gira(p.q).gira(q).norm();
    }

    void olha(V3 alvo, double k) {
        V3 d = alvo.clone().sub(doCorpo(head.pos.clone())).gira(new Quaterniond(q).invert()).norm();
        double y = cl(Math.atan2(d.x, d.z), -1.1, 1.1), x = cl(Math.asin(cl(d.y, -1, 1)), -.5, 1.05);
        head.q.slerp(new Quaterniond().rotateY(y).rotateX(-x), k);
    }

    // From up there, at somebody down below: the chin on his chest, wherever the body is turned.
    void encara(V3 alvo, double w) {
        if (w <= 0) {
            return;
        }
        V3 d = alvo.clone().sub(naMao(head, 0, 4, 0)).gira(new Quaterniond(q).invert()).norm();
        double y = cl(Math.atan2(d.x, Math.max(.05, d.z)), -.9, .9), x = cl(Math.asin(cl(d.y, -1, 1)), -1.2, .8);
        head.q.slerp(new Quaterniond().rotateY(y).rotateX(-x).rotateZ(.13), w);
    }

    // ---------- into the game's model ----------

    // w: how much of the pose (1 = all of it), over the one the model has now
    void aplica(HumanoidModel<?> m, double w) {
        poe(m.head, head, w);
        poe(m.body, body, w);
        poe(m.rightArm, armR, w);
        poe(m.leftArm, armL, w);
        poe(m.rightLeg, legR, w);
        poe(m.leftLeg, legL, w);
        m.hat.copyFrom(m.head);
    }

    private static void poe(ModelPart m, Parte p, double w) {
        V3 o = p.pos;
        Quaterniond r = p.q;
        if (w < 1) {
            o = v(m.x, 24 - m.y, -m.z).lerp(o, w);
            Quaterniond de = new Quaterniond().rotationZYX(m.zRot, m.yRot, m.xRot);
            r = new Quaterniond(de.x, -de.y, -de.z, de.w).slerp(p.q, w);
        }
        m.setPos((float) o.x, (float) (24 - o.y), (float) -o.z);
        // (not JOML's own getEulerAnglesZYX: it goes wrong once the turn to the side is wide)
        Matrix3d k = new Matrix3d().set(new Quaterniond(r.x, -r.y, -r.z, r.w));
        m.setRotation((float) Math.atan2(k.m12, k.m22), (float) Math.asin(cl(-k.m02, -1, 1)), (float) Math.atan2(k.m01, k.m00));
        m.xScale = (float) (1 + (p.scale.x - 1) * w);
        m.yScale = (float) (1 + (p.scale.y - 1) * w);
        m.zScale = (float) (1 + (p.scale.z - 1) * w);
    }
}
