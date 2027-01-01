// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

// The preview's body with planted feet (rig.js, only what the incursion's scene uses): the hip and the FEET have a place, the legs join
// the two, and the arms point somewhere. Units are the model's pixels, y up, front +z. put() writes it on a player's model.
final class NkPose {
    final float[] hip, fr, fl, ra, la;
    float re, le, xr = 1, xl = 1, lean, cy, hp;

    private NkPose(float[] hip, float[] fr, float[] fl, float[] ra, float[] la) {
        this.hip = hip;
        this.fr = fr;
        this.fl = fl;
        this.ra = ra;
        this.la = la;
    }

    static NkPose de(double hx, double hy, double hz, double rx, double ry, double rz, double lx, double ly, double lz, double ray, double rap, double lay, double lap,
            double lean, double cy, double hp) {
        NkPose p = new NkPose(f(hx, hy, hz), f(rx, ry, rz), f(lx, ly, lz), f(ray, rap), f(lay, lap));
        p.lean = (float) lean;
        p.cy = (float) cy;
        p.hp = (float) hp;
        return p;
    }

    private static float[] f(double... v) {
        float[] o = new float[v.length];
        for (int i = 0; i < o.length; i++) {
            o[i] = (float) v[i];
        }
        return o;
    }

    NkPose copia() {
        return mescla(this, this, 0);
    }

    NkPose braco(double ray, double rap, double lay, double lap) {
        NkPose p = copia();
        p.ra[0] = (float) ray;
        p.ra[1] = (float) rap;
        p.la[0] = (float) lay;
        p.la[1] = (float) lap;
        return p;
    }

    NkPose com(double re, double le, double xr) {
        this.re = (float) re;
        this.le = (float) le;
        this.xr = (float) xr;
        return this;
    }

    static NkPose mescla(NkPose a, NkPose b, double k) {
        float u = (float) k;
        NkPose o = new NkPose(m(a.hip, b.hip, u), m(a.fr, b.fr, u), m(a.fl, b.fl, u), m(a.ra, b.ra, u), m(a.la, b.la, u));
        o.re = m(a.re, b.re, u);
        o.le = m(a.le, b.le, u);
        o.xr = m(a.xr, b.xr, u);
        o.xl = m(a.xl, b.xl, u);
        o.lean = m(a.lean, b.lean, u);
        o.cy = m(a.cy, b.cy, u);
        o.hp = m(a.hp, b.hp, u);
        return o;
    }

    private static float m(float a, float b, float u) {
        return a + (b - a) * u;
    }

    private static float[] m(float[] a, float[] b, float u) {
        float[] o = new float[a.length];
        for (int i = 0; i < o.length; i++) {
            o[i] = m(a[i], b[i], u);
        }
        return o;
    }

    private static final float D = (float) (Math.PI / 180);

    // three.js' Euler 'YXZ'
    private static Quaternionf q(double x, double y, double z) {
        return new Quaternionf().rotateY((float) y * D).rotateX((float) x * D).rotateZ((float) z * D);
    }

    private static Vector3f dir(double y, double p) {
        return new Vector3f((float) (-Math.sin(y * D) * Math.cos(p * D)), (float) Math.sin(p * D), (float) (Math.cos(y * D) * Math.cos(p * D)));
    }

    // yaw, pitch: where the head looks, over the pose's own when look is set (radians, + = to its left, + = down).
    void put(HumanoidModel<?> model, Float yaw, Float pitch) {
        Quaternionf r = q(lean, cy, 0), y = q(0, cy, 0), hy = q(0, cy * .4, 0);
        Vector3f h = new Vector3f(hip[0], hip[1], hip[2]);
        Vector3f[] pes = {new Vector3f(fr[0], fr[1], fr[2]), new Vector3f(fl[0], fl[1], fl[2])};
        // a leg that does not reach its foot brings the whole body down
        for (int n = 0; n < 6; n++) {
            for (int i = 0; i < 2; i++) {
                Vector3f j = quadril(hy, h, i);
                double hh = Math.hypot(j.x - pes[i].x, j.z - pes[i].z), mm = Math.sqrt(Math.max(0, 144 - hh * hh));
                if (j.y - pes[i].y > mm + .4) {
                    h.y -= (float) (j.y - pes[i].y - mm - .4);
                }
            }
        }
        Vector3f topo = r.transform(new Vector3f(0, 12, 0)).add(h);
        parte(model.body, topo, r);
        parte(model.head, topo, yaw != null ? new Quaternionf().rotateY(yaw).rotateX(pitch) : q(hp, cy + 57.3 * Math.sin(-cy * D), 0));
        ModelPart[] pernas = {model.rightLeg, model.leftLeg};
        for (int i = 0; i < 2; i++) {
            Vector3f f = pes[i], j = quadril(hy, h, i), fw = hy.transform(new Vector3f(0, 0, 1));
            float bend = Math.max(0, Math.min(1, (12 - j.distance(f)) / 4));
            Vector3f joelho = new Vector3f(j).fma(2.4f * bend, fw), up = new Vector3f(joelho).sub(f).normalize();
            Vector3f top = new Vector3f(f).fma(12, up), d = new Vector3f(up).negate();
            Vector3f g = new Vector3f(top).sub(j);
            float gl = g.length(), max = f.y < .05f ? 5.5f : 3.4f;
            if (gl > max) {
                top.fma(-(gl - max) / gl, g);
                if (top.y + d.y * 12 < 0 && top.y < 12) {
                    Vector3f hor = new Vector3f(d.x, 0, d.z);
                    if (hor.length() < .15f) {
                        hor.set(fw).negate();
                    }
                    hor.normalize();
                    float yy = -top.y / 12;
                    d = hor.mul((float) Math.sqrt(1 - yy * yy));
                    d.y = yy;
                }
            }
            parte(pernas[i], top, membro(d, fw));
        }
        braco(model.rightArm, r, y, h, ra, re, -1, xr);
        braco(model.leftArm, r, y, h, la, le, 1, xl);
        model.hat.copyFrom(model.head);
    }

    private static Vector3f quadril(Quaternionf hy, Vector3f h, int i) {
        return hy.transform(new Vector3f(i == 0 ? -1.9f : 1.9f, 0, 0)).add(h);
    }

    private static Quaternionf membro(Vector3f d, Vector3f fwd) {
        Vector3f y = new Vector3f(d).negate().normalize(), x = new Vector3f(y).cross(fwd).normalize(), z = new Vector3f(x).cross(y);
        return new Quaternionf().setFromNormalized(new Matrix3f(x, y, z));
    }

    private static void braco(ModelPart part, Quaternionf r, Quaternionf y, Vector3f h, float[] a, float e, int s, float x) {
        Vector3f top = r.transform(new Vector3f(s * 5, 10, 0)).add(h).add(y.transform(new Vector3f(0, -1.6f, -1.8f)).mul(e));
        parte(part, top, new Quaternionf(y).mul(q(-(90 + a[1]), -a[0], 0)));
        part.yScale = x;
    }

    // rig (y up, front +z) to the model (y down from 24, front -z)
    private static void parte(ModelPart part, Vector3f pos, Quaternionf q) {
        part.x = pos.x;
        part.y = 24 - pos.y;
        part.z = -pos.z;
        // (JOML's own getEulerAnglesZYX gives a wrong x past a quarter turn: an arm behind the back came out raised)
        Matrix3f m = new Matrix3f().set(new Quaternionf(q.x, -q.y, -q.z, q.w).normalize());
        part.setRotation((float) Math.atan2(m.m12, m.m22), (float) -Math.asin(Math.max(-1, Math.min(1, m.m02))), (float) Math.atan2(m.m01, m.m00));
    }
}
