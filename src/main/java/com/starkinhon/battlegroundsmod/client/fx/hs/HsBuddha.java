// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.hs;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.EscModel;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;

import net.minecraft.world.phys.Vec3;

// Mokuton Hijutsu: Shinsūsenju, sculpted (EscModel "buda", tools/escultura/buda.py) and moved as on the preview page
// (previa/buda.js, same numbers). The frame sits where Hashirama clapped the ground, -z towards his target; the Buddha
// stands BZ behind him.
// a = 0: rises out of the ground while the fan opens row by row and its hands close in prayer; then SLAM events (pos = the
// ground point, a = 1 the Top Strike's giant palm) send one of the fan's own arms: it leaves its row, swells and rears up
// with the palm open, its shadow closes on the ground, it slams, holds, and goes back into its place. a = 2: it dissolves.
final class HsBuddha extends HsFx.Fx {
    static final double BZ = 6.5, RISE = 3.2;
    // the fan: rows of arms, each hung from bones k<row>_<knot> spread over an arc of 148 degrees each side
    private static final int ROWS = 7, KNOTS = 9;
    // the attack arm's spine (c0 = wrist), the slots it can leave from, and the length its hand was sculpted with
    private static final int JOINTS = 16, SLOTS = 10;
    private static final float HAND = 2.65f;
    // materials: the attack arm, its right and left hands, and the first of the fan's slots
    private static final int ARM = 6, HAND_D = 7, HAND_E = 8, SLOT = 10;

    private static final class Slam {
        int slot;
        Vector3f to;
        double at;
        boolean big, landed;
        float seed;
    }

    private final List<Slam> slams = new ArrayList<>();
    double finalAt = -1, disAt = -1;
    // the end-game size (HsBuddha.SB on the server, sent with the rise): the whole frame scales
    double size = 1;
    final float seed = HsFx.RNG.nextFloat() * 30;

    private static float smooth(double x) {
        return (float) WoodGeo.smooth(x);
    }

    private static float part(double a, double b, double x) {
        return smooth((x - a) / (b - a));
    }

    // From the frame's units to the sculpture's (it faces +z, the technique -z).
    private static Vector3f local(double x, double y, double z) {
        return new Vector3f((float) -x, (float) y, (float) (BZ - z));
    }

    @Override
    void event(int kind, Vec3 p, Vec3 d, float a, float b, float c, double now) {
        double t = now - born;
        if (kind == HsNet.BUDDHA) {
            if (a == 0 && c > 0) {
                size = c;
            }
            if (a == 2 && disAt < 0) {
                disAt = t;
            }
            return;
        }
        if (kind == HsNet.SLAM) {
            double u = HsWood.PU * size;
            double x = (p.x - pos.x) / u, y = (p.y - pos.y) / u, z = (p.z - pos.z) / u;
            double cs = Math.cos(-yaw), sn = Math.sin(-yaw);
            Slam s = new Slam();
            s.to = local(x * cs + z * sn, Math.max(0, y), -x * sn + z * cs);
            s.big = a > 0.5f;
            s.slot = pick((int) b, s.big, s.to.x);
            if (s.slot < 0) {
                return;
            }
            s.at = t;
            s.seed = HsFx.RNG.nextFloat() * 30;
            slams.add(s);
            if (s.big) {
                finalAt = t;
            }
        }
    }

    // A free arm on the side it has to strike, so that it does not cross the statue; the giant palm keeps its own two.
    private int pick(int n, boolean big, float x) {
        EscModel m = EscModel.get("buda");
        if (m == null) {
            return -1;
        }
        int best = -1;
        float score = Float.MAX_VALUE;
        for (int i = 0; i < SLOTS; i++) {
            int slot = i;
            boolean giant = i == 3 || i == 6;
            if (slams.stream().anyMatch(s -> s.slot == slot) || big && !giant) {
                continue;
            }
            float tip = m.bone("v" + i + "_7").pivot().x;
            float q = (tip * x < 0 ? 100 : 0) + (giant && !big ? 20 : 0) + (i * 7 + n * 3) % SLOTS;
            if (q < score) {
                score = q;
                best = i;
            }
        }
        return best;
    }

    @Override
    boolean draw(double t, Vec3 cam) {
        if (disAt >= 0 && t > disAt + 1.6 || t > 90) {
            return false;
        }
        EscModel m = EscModel.get("buda");
        if (m == null) {
            return true;
        }
        try {
            Matrix4f frame = frame(cam).scale((float) size);
            pose(m, t);
            m.place(new Matrix4f(frame).translate(0, 0, (float) BZ).rotateY((float) Math.PI));
            m.set("Time", (float) t);
            m.set("A", 1);
            m.set("GlowPass", 0);
            m.set("Claro", Math.max(bright, HsWood.bright(pos.add(0, 17 * HsWood.PU * size, 0))));
            m.set("Some", disAt >= 0 ? smooth((t - disAt) / 1.5) : 0);
            m.solid(0, 1, 0.05f, mat -> true, (mat, bone) -> mat < ARM || mat >= SLOT && slams.stream().noneMatch(s -> s.slot == mat - SLOT));
            for (Iterator<Slam> it = slams.iterator(); it.hasNext();) {
                Slam s = it.next();
                pose(m, t);
                float grown = strike(m, s, t - s.at, t);
                if (grown < 0) {
                    it.remove();
                    continue;
                }
                int hand = m.bone("v" + s.slot + "_r").pivot().z > 0 ? HAND_E : HAND_D;
                m.solid(0, 1, 0.05f * (1 + 0.25f * (grown - 1)) / grown, mat -> true, (mat, bone) -> mat == ARM || mat == hand);
                double warn = s.big ? 1.6 : 0.75, k = (t - s.at) / warn;
                if (k < 1) {
                    // the shadow: 9 and 30 blocks wide in the world, in this frame's units
                    double r = (s.big ? 30 : 9) / (HsWood.PU * size);
                    HsFx.shadow(frame, -s.to.x, (float) BZ - s.to.z, (float) r, (float) k, s.seed);
                } else if (!s.landed && t - s.at >= warn + (s.big ? 0.26 : 0.15)) {
                    s.landed = true;
                    if (HsFx.early) {
                        continue;
                    }
                    Vec3 at = toWorld(-s.to.x * size, (s.to.y + 0.2) * size, (BZ - s.to.z) * size);
                    HsFx.Debris.splinters(at, new Vec3(0, (s.big ? 20 : 9) * HsWood.PU, 0), s.big ? 40 : 12);
                }
            }
        } catch (RuntimeException e) {
            m.fail(e);
        }
        return true;
    }

    // The statue and the fan: rising, opening, breathing, rearing back and leaning into the giant palm.
    private void pose(EscModel m, double t) {
        m.rest();
        double g = finalAt < 0 ? -1 : t - finalAt, clap = t - RISE;
        float up = (float) WoodGeo.easeOut3(t / RISE);
        float back = g < 0 ? 0 : part(0.2, 1.4, g) * (1 - part(1.6, 1.86, g)), lean = g < 0 ? 0 : part(1.6, 1.86, g) * (1 - part(2.4, 4.4, g));
        float echo = g < 1.86 ? 0 : (float) (Math.exp(-2.2 * (g - 1.86)) * Math.sin((g - 1.86) * 13));
        float palm = clap < 0 ? 0 : (float) (Math.exp(-3 * clap) * Math.sin(clap * 15));
        m.bone("raiz").move.y = -27 * (1 - up);
        m.bone("raiz").turn.rotationX((float) Math.sin(t * 31) * 0.004f * (1 - up));
        // the hands close in prayer as the fan finishes opening
        float apart = 1 - part(2.75, 3.2, t);
        m.bone("anE").turn.rotationZYX(0, 0.42f * apart - 0.03f * palm, 0.10f * apart);
        m.bone("anD").turn.rotationZYX(0, -0.42f * apart + 0.03f * palm, 0.10f * apart);
        m.bone("cab").turn.rotationX(0.16f * (1 - part(1.6, 3, t)));
        double open = (t - 1.0) / 2.2;
        for (int k = 0; k < ROWS; k++) {
            for (int j = 0; j < KNOTS; j++) {
                float f = (float) Math.toRadians(-148 + 37 * j), a = Math.abs(f) / 2.583f;
                double x = (open - k * 0.09 - a * 0.22) / 0.48;
                float v = smooth(x), spring = x > 1 ? (float) (Math.exp(-4 * (x - 1)) * Math.sin((x - 1) * 9)) : 0, late = k * 0.05f + a * 0.12f;
                EscModel.Bone b = m.bone("k" + k + "_" + j);
                b.scale = (0.10f + 0.90f * v) * (1 + 0.035f * spring + 0.02f * palm);
                float rz = f * (1 - v) * 0.85f - f * 0.035f * spring + (float) Math.sin(t * 0.7 - a * 3 + k * 0.9) * 0.010f * v - f * 0.05f * back + f * 0.045f * echo;
                float rx = -(1 - v) * 0.45f + (float) Math.sin(t * 0.9 + f * 2 + k * 0.6) * 0.012f * v - 0.10f * back + 0.13f * lean * (1 - late) + 0.05f * echo * (1 + k * 0.15f) + 0.03f * palm;
                b.turn.rotationZYX(rz, 0, rx);
            }
        }
        m.solve();
    }

    private static Quaternionf hand(Vector3f fingers, Vector3f palm) {
        Vector3f z = new Vector3f(fingers).normalize(), y = new Vector3f(palm).negate();
        y.fma(-y.dot(z), z).normalize();
        return new Quaternionf().setFromNormalized(new Matrix3f(new Vector3f(y).cross(z), y, z));
    }

    private static Vector3f curve(Vector3f[] p, float u) {
        float x = Math.max(0, Math.min(1, u)) * (p.length - 1);
        int i = Math.min((int) x, p.length - 2);
        float f = x - i, f2 = f * f, f3 = f2 * f;
        Vector3f b = p[i], c = p[i + 1];
        Vector3f a = i > 0 ? p[i - 1] : new Vector3f(b).mul(2).sub(c), d = i + 2 < p.length ? p[i + 2] : new Vector3f(c).mul(2).sub(b);
        return new Vector3f().fma(0.5f * (-f3 + 2 * f2 - f), a).fma(0.5f * (3 * f3 - 5 * f2 + 2), b).fma(0.5f * (-3 * f3 + 4 * f2 + f), c).fma(0.5f * (f3 - f2), d);
    }

    // One arm, s seconds after its warning began: from its place in the fan (the points v<slot>_0..7, carried by the fan's
    // own bones), swelling and rearing up over the target, down in the drop, held, and back. Returns how much the hand has
    // grown, or -1 once it is back in its place.
    private static float strike(EscModel m, Slam hit, double s, double t) {
        boolean big = hit.big;
        double warn = big ? 1.6 : 0.75, drop = big ? 0.26 : 0.15, hold = big ? 3 : 0.6, back = 0.9;
        if (s >= warn + drop + hold + back) {
            return -1;
        }
        String v = "v" + hit.slot + "_";
        Vector3f where = m.bone(v + "m").pivot(), look = m.bone(v + "r").pivot();
        int row = Math.round(where.x), knot = Math.round(where.z);
        Matrix4f ma = m.bone("k" + row + "_" + knot).matrix(), mb = m.bone("k" + row + "_" + (knot + 1)).matrix();
        Vector3f[] p = new Vector3f[8];
        for (int i = 0; i < 8; i++) {
            Vector3f r = m.bone(v + i).pivot();
            p[i] = ma.transformPosition(new Vector3f(r)).lerp(mb.transformPosition(new Vector3f(r)), where.y);
        }
        Vector3f root = p[0], home = p[7];
        Quaternionf q0 = hand(new Vector3f(p[7]).sub(p[6]), new Vector3f(0, 0, 1));
        float grown = (big ? 19 : 4.6f) / HAND, len = HAND * grown, out = Math.signum(root.x != 0 ? root.x : home.x);
        Vector3f to = hit.to, way = new Vector3f(to).sub(root);
        way.y = 0;
        way.normalize();
        // where the wrist ends with the palm over the target, the height it falls from, and that height reared further back
        Vector3f down = new Vector3f(to).fma(-len * 0.42f, way);
        down.y = to.y + len * 0.075f;
        Vector3f high = new Vector3f(down).fma(-len * 0.55f, way);
        high.y = to.y + (big ? 21 : 10);
        Vector3f reared = new Vector3f(high).fma(big ? -5 : -2.2f, way).add(0, big ? 5 : 2.2f, 0);
        Quaternionf qUp = hand(new Vector3f(way).mul(0.45f).add(0, 0.9f, 0), new Vector3f(way).add(0, -0.35f, 0)), qDown = hand(way, new Vector3f(0, -1, 0));
        Quaternionf q;
        Vector3f w;
        float swell, bend, splay, wave = 0, loose = 0, far;
        if (s < warn) {
            double k = s / warn;
            float e = part(0, 0.62, k), f = part(0.55, 1, k), arc = (float) Math.sin(e * Math.PI), tremble = f * 0.01f * len;
            w = new Vector3f(home).lerp(high, e).add(out * arc * (big ? 5 : 2.5f), arc * 2.5f, 0).lerp(reared, f);
            w.add((float) Math.sin(t * 43) * tremble, (float) Math.sin(t * 37 + 2) * tremble, 0);
            q = new Quaternionf(q0).slerp(qUp, part(0.12, 0.8, k));
            swell = part(0.05, 0.75, k);
            far = e;
            bend = 0.28f * (float) Math.sin(Math.PI * part(0.1, 0.7, k)) - 0.30f * f;
            splay = f;
        } else if (s < warn + drop) {
            float e = (float) ((s - warn) / drop), k = e * e;
            w = new Vector3f(reared).lerp(down, k).fma((float) Math.sin(k * Math.PI) * len * 0.14f, way);
            q = new Quaternionf(qUp).slerp(qDown, (float) Math.pow(e, 1.3));
            swell = far = splay = 1;
            bend = -0.30f - 0.25f * (float) Math.sin(e * Math.PI) + 0.30f * k;
        } else if (s < warn + drop + hold) {
            double e = s - warn - drop;
            float k = (float) Math.exp(-7 * e);
            w = new Vector3f(down).add(0, -len * 0.018f * k * (float) Math.cos(e * 26), 0);
            q = new Quaternionf(qDown);
            swell = far = 1;
            bend = -0.20f * k * (float) Math.cos(e * 24) + 0.10f * smooth((e - 0.15) / 0.3);
            splay = 1 - 0.6f * smooth(e / 0.3);
            wave = k * (float) Math.cos(e * 22) * 0.22f;
        } else {
            double e = (s - warn - drop - hold) / back;
            float k = smooth(e);
            loose = (float) Math.sin(k * Math.PI);
            w = new Vector3f(down).lerp(home, k).add(0, loose * (big ? 9 : 4), 0);
            q = new Quaternionf(qDown).slerp(q0, smooth((e - 0.12) / 0.88));
            swell = 1 - k;
            far = 1 - smooth((e - 0.3) / 0.7);
            bend = 0.55f * (float) Math.sin(Math.PI * Math.min(1, e * 1.15));
            splay = 0.4f * (1 - k);
        }
        float size = look.x / HAND * (1 - swell) + grown * swell, reach = root.distance(w);
        Vector3f front = q.transform(new Vector3f(0, 0, 1)), side = q.transform(new Vector3f(1, 0, 0));
        // near the fan it keeps the shape it has there; away from it, an arc out round the statue's shoulder that comes into
        // the wrist along the hand
        Vector3f c1 = new Vector3f(p[2]).sub(p[0]).normalize().mul(Math.max(11, reach * 0.42f)).add(root).add(out * reach * 0.10f, reach * 0.12f, reach * 0.10f);
        Vector3f c2 = new Vector3f(w).fma(-reach * 0.22f, front).add(0, reach * (0.16f - 0.08f * loose), 0);
        Vector3f off = new Vector3f(w).sub(home);
        Vector3f[] line = new Vector3f[JOINTS];
        for (int i = 0; i < JOINTS; i++) {
            float u = 1 - i / (float) (JOINTS - 1), n = 1 - u;
            Vector3f arc = new Vector3f().fma(n * n * n, root).fma(3 * u * n * n, c1).fma(3 * u * u * n, c2).fma(u * u * u, w);
            line[i] = curve(p, u).fma((float) Math.pow(u, 1.5), off).lerp(arc, far).add(0, wave * (float) Math.sin(u * 9) * n * u * 4 * size, 0);
        }
        Vector3f x = new Vector3f(side);
        float thick = look.y * (1 + 0.03f * (row - 3)) * (1 + (big ? 2.0f : 0.60f) * swell);
        for (int i = 0; i < JOINTS; i++) {
            float u = 1 - i / (float) (JOINTS - 1);
            Vector3f f = i == 0 ? new Vector3f(front) : new Vector3f(line[i - 1]).sub(line[Math.min(JOINTS - 1, i + 1)]).normalize();
            if (i == 1) {
                f.lerp(front, 0.5f).normalize();
            }
            x.fma(-x.dot(f), f).normalize();
            EscModel.Bone b = m.bone("c" + i);
            b.scale = thick * (1 - u) + size * u;
            b.frame(line[i], x, f);
        }
        EscModel.Bone palm = m.bone("mao");
        palm.scale = size;
        palm.frame(w, side, front);
        for (int n = 0; n < 2; n++) {
            String which = n == 0 ? "E" : "D";
            float g = n == 0 ? 1 : -1;
            for (int i = 0; i < 4; i++) {
                float a = bend * (1 + 0.12f * i);
                m.bone("d" + which + i + "a").turn.rotationZYX(0, g * (1.5f - i) * 0.11f * splay, a * 0.8f + 0.03f * (float) Math.sin(t * 2 + i));
                m.bone("d" + which + i + "b").turn.rotationX(a * 0.9f);
            }
            m.bone("p" + which).turn.rotationY(g * 0.35f * splay);
        }
        m.solve();
        return size;
    }
}
