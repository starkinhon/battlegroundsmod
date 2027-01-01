// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.DbFx.smooth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.client.Vanish;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;
import com.starkinhon.battlegroundsmod.client.fx.ult.LuaPele;
import com.starkinhon.battlegroundsmod.client.fx.ult.LuffyPele;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaPele;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPele;
import com.starkinhon.battlegroundsmod.client.fx.ult.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Goku's own look, ported line by line from the preview Stark approved on 2026-11-29 (goku-previa, j_rays.js,
// k_genki.js and l_outline.js; "agora sim garotao, perfeito"). Goku is the base: the other Dragon Ball charges get a look
// of their own later, never this one again.
// - The Kamehameha's charge (GokuNet.CHARGE): straight light rays with a hard edge (white core, cyan edge, red with the
//   Kaioken) leaking out of the ball in a crown round the aim, some thin and some wedges, born at once, turning slowly and
//   dying thinner; three thin threads of light circling the ball; the place turning blue. Everything grows with the
//   square of the charge (a shy start, the same full charge Stark approved: 14 rays, wedges 58%, the blue at 1).
// - The Genki Dama (from the GENKI stream DbFx already gets): hundreds of cream motes flying in from 28-70 blocks away
//   (more as it grows), the blue light growing with the ball, and once it is big nine wide, faint, soft rays.
// - The Kaioken (GokuNet.OUTLINE): a thin liquid outline only on the body's edges, red, the same at every level.
// The light on the place (and the screen's lean to its color) is off with a shader pack, like the expansions', and has
// its own switch in the Experiência menu (FxConfig.ATTACK_LIGHT). The rays, motes and outline stay with a pack.
public final class GokuFx {
    static final int RAY = 65;
    static final int SHAFT = 66;
    static final int TAIL = 67;
    static final int HEAD = 68;
    private static final float TAU = (float) (Math.PI * 2);
    private static final float[] EDGE_BLUE = {0.25f, 0.9f, 0.88f};
    private static final float[] EDGE_RED = {1f, 0.28f, 0.2f};
    private static final float[] LIGHT_BLUE = {0.3f, 0.78f, 1f};
    private static final float[] LIGHT_RED = {1f, 0.32f, 0.22f};
    private static final float[] GENKI_LIGHT = {0.3f, 0.8f, 1f};
    private static final float[] SHAFT_COL = {0.42f, 0.92f, 1f};
    private static final float[] MOTE_COL = {1f, 0.93f, 0.7f};
    // the Genki Dama's full minute (Goku.GENKI_FULL): how its size grows, for the motes' rate
    private static final int MAX_MOTES = 1100;
    private static final Random RANDOM = new Random();

    private static final class Ray {
        Vector3f dir;
        int life;
        int age;
        boolean wedge;
        float w0;
        float len;
    }

    private static final class Arc {
        Vector3f axis;
        float r;
        float speed;
        float ph;
        float arc;
    }

    private static final class Charge {
        Vec3 pos;
        Vec3 axis;
        float k;
        boolean red;
        // Master Roshi's Kamehameha Max (CargaKame, Stark 2026-11-29): this same charge, thinner and shorter (rays x0.3
        // wide and long, threads 0.012 on a smaller circle) so it reads weaker than Goku's
        boolean thin;
        int age;
        int fireAge = -1;
        boolean lost;
        long heard;
        float spin;
        float amb;
        float ambPrev;
        final List<Ray> rays = new ArrayList<>();
        final Arc[] threads = new Arc[3];
    }

    private static final class Mote {
        Vec3 from;
        Vec3 side;
        float curve;
        int life;
        int t;
        float size;
        float tw;
    }

    private static final class Shaft {
        float a;
        float y;
        float len;
        float w;
        float ph;
    }

    private static final class Genki {
        Vec3 home;
        Vec3 pos;
        float r = 0.2f;
        int age;
        int thrownAge = -1;
        int endAge = -1;
        long heard;
        float spin;
        float amb;
        float ambPrev;
        float rays;
        float raysPrev;
        final List<Mote> motes = new ArrayList<>();
        final Shaft[] shafts = new Shaft[9];
    }

    private static final class Outline {
        long until;
        float amt;
        float amtPrev;
    }

    private static final Map<Integer, Charge> CHARGES = new HashMap<>();
    private static final Map<Integer, Genki> GENKIS = new HashMap<>();
    private static final Map<Integer, Outline> OUTLINES = new HashMap<>();

    private GokuFx() {
    }

    static boolean handles(int kind) {
        return kind >= GokuNet.FIRST && kind <= GokuNet.LAST;
    }

    static boolean active() {
        return !CHARGES.isEmpty() || !GENKIS.isEmpty() || !OUTLINES.isEmpty();
    }

    static void clear() {
        CHARGES.clear();
        GENKIS.clear();
        OUTLINES.clear();
    }

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        long now = ScreenFx.now();
        if (kind == GokuNet.CENA) {
            UltCena.goku(id, (int) a % 100, (int) a / 100, pos, dir, b, c);
        } else if (kind == GokuNet.CENA2) {
            UltCena.goku(id, 100 + (int) a % 100, (int) a / 100, pos, dir, b, c);
        } else if (kind == GokuNet.CHARGE) {
            Charge ch = CHARGES.get(id);
            if (ch == null) {
                if (c >= 1) {
                    return;
                }
                ch = startCharge((int) b % 100 == Db.RED, b >= 100);
                CHARGES.put(id, ch);
            }
            ch.pos = pos;
            if (dir.lengthSqr() > 1.0E-6) {
                ch.axis = dir.normalize();
            }
            ch.k = Mth.clamp(a, 0, 1);
            ch.heard = now;
            if (c >= 2) {
                ch.lost = true;
            } else if (c >= 1 && ch.fireAge < 0) {
                ch.fireAge = ch.age;
            }
        } else if (kind == GokuNet.OUTLINE) {
            Outline o = OUTLINES.computeIfAbsent(id, k -> new Outline());
            o.until = a <= 0 ? now : now + (long) a + 2;
        }
    }

    // The GENKI stream DbFx gets (pos = the ball, dir = Goku's feet, a = radius, b = 1 charging / 0 thrown, c = 1 over).
    static void genki(int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        UltCena.genki(id, pos, dir, a, b >= 0.5f, c >= 1);
        Genki g = GENKIS.get(id);
        if (g == null) {
            if (c >= 1) {
                return;
            }
            g = startGenki(dir);
            GENKIS.put(id, g);
        }
        g.pos = pos;
        g.r = a;
        g.heard = ScreenFx.now();
        if (b < 0.5f && g.thrownAge < 0) {
            g.thrownAge = g.age;
        }
        if (c >= 1 && g.endAge < 0) {
            g.endAge = g.age;
        }
    }

    private static Charge startCharge(boolean red, boolean thin) {
        Charge ch = new Charge();
        ch.red = red;
        ch.thin = thin;
        ch.spin = RANDOM.nextFloat() * TAU;
        ch.axis = new Vec3(0, 0, 1);
        for (int i = 0; i < 3; i++) {
            Arc t = new Arc();
            t.axis = randomDir();
            t.r = thin ? 0.42f + i * 0.2f : 0.55f + i * 0.32f;
            t.speed = (0.32f + 0.12f * i) * (i % 2 == 1 ? -1 : 1);
            t.ph = RANDOM.nextFloat() * TAU;
            t.arc = 3.4f + RANDOM.nextFloat() * 1.2f;
            ch.threads[i] = t;
        }
        return ch;
    }

    private static Genki startGenki(Vec3 feet) {
        Genki g = new Genki();
        g.home = feet;
        g.spin = RANDOM.nextFloat() * TAU;
        for (int i = 0; i < 9; i++) {
            Shaft s = new Shaft();
            s.a = (i / 9f) * TAU + (RANDOM.nextFloat() - 0.5f) * 0.5f;
            s.y = i % 3 == 0 ? 0.05f + RANDOM.nextFloat() * 0.3f : -0.08f - RANDOM.nextFloat() * 0.4f;
            s.len = 0.8f + RANDOM.nextFloat() * 0.5f;
            s.w = 0.7f + RANDOM.nextFloat() * 0.6f;
            s.ph = RANDOM.nextFloat() * TAU;
            g.shafts[i] = s;
        }
        return g;
    }

    private static Vector3f randomDir() {
        float y = RANDOM.nextFloat() * 2 - 1, a = RANDOM.nextFloat() * TAU, r = (float) Math.sqrt(1 - y * y);
        return new Vector3f(Mth.cos(a) * r, y, Mth.sin(a) * r);
    }

    // The rays leave in a crown round the aim (as in the anime, the camera looks down the line of the beam), more up than
    // down.
    private static Vector3f crownDir(Vec3 axis) {
        Vector3f ax = axis.toVector3f().normalize();
        Vector3f u = new Vector3f(ax).cross(Math.abs(ax.y) < 0.95f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
        Vector3f w = new Vector3f(ax).cross(u);
        float a = RANDOM.nextFloat() * TAU;
        if (Mth.sin(a) < -0.35f && RANDOM.nextFloat() < 0.6f) {
            a = -a;
        }
        return new Vector3f(u).mul(Mth.cos(a)).add(new Vector3f(w).mul(Mth.sin(a))).add(new Vector3f(ax).mul((RANDOM.nextFloat() - 0.5f) * 1.1f)).normalize();
    }

    // ---------- the game's tick ----------

    public static void tick() {
        long now = ScreenFx.now();
        Iterator<Charge> ci = CHARGES.values().iterator();
        while (ci.hasNext()) {
            Charge ch = ci.next();
            if (ch.fireAge < 0 && !ch.lost && now - ch.heard > 6) {
                // nothing heard for a while (the caster went away): it dies off like a lost one
                ch.lost = true;
            }
            if (tickCharge(ch)) {
                ci.remove();
            }
        }
        Iterator<Genki> gi = GENKIS.values().iterator();
        while (gi.hasNext()) {
            Genki g = gi.next();
            if (g.endAge < 0 && now - g.heard > 10) {
                g.endAge = g.age;
            }
            if (tickGenki(g)) {
                gi.remove();
            }
        }
        Iterator<Outline> oi = OUTLINES.values().iterator();
        while (oi.hasNext()) {
            Outline o = oi.next();
            o.amtPrev = o.amt;
            boolean on = now < o.until;
            o.amt += ((on ? 1 : 0) - o.amt) * (on ? 0.35f : 0.25f);
            if (!on && o.amt < 0.005f) {
                oi.remove();
            }
        }
    }

    // j_rays.js kameRays.tick. True when it is over.
    private static boolean tickCharge(Charge ch) {
        ch.age++;
        boolean fired = ch.fireAge >= 0;
        int sinceFire = fired ? ch.age - ch.fireAge : 0;
        ch.spin += 0.045f + 0.05f * ch.k;
        if (!fired && !ch.lost) {
            // a shy start, the end as approved (e = k^2: at k = 1 the numbers are the approved ones)
            float e = ch.k * ch.k;
            int want = 1 + Math.round(13 * e);
            float chance = ch.rays.size() < want ? 0.3f + 0.5f * e : 0.05f + 0.1f * e;
            if (RANDOM.nextFloat() < chance) {
                Ray r = new Ray();
                r.wedge = RANDOM.nextFloat() < 0.58f * (float) Math.pow(e, 1.5);
                r.dir = crownDir(ch.axis);
                r.life = 9 + RANDOM.nextInt(14);
                r.w0 = (r.wedge ? 0.12f + 0.24f * ch.k + RANDOM.nextFloat() * 0.08f : 0.035f + 0.05f * ch.k + RANDOM.nextFloat() * 0.025f)
                        * (0.35f + 0.65f * e);
                r.len = (6 + RANDOM.nextFloat() * 14 + 10 * ch.k) * (0.25f + 0.75f * e);
                if (ch.thin) {
                    r.w0 *= 0.3f;
                    r.len *= 0.3f;
                }
                ch.rays.add(r);
            }
        }
        for (Ray r : ch.rays) {
            r.age++;
        }
        ch.rays.removeIf(r -> fired ? sinceFire >= 7 : r.age >= r.life);
        ch.ambPrev = ch.amb;
        float target;
        if (fired) {
            target = Math.max(0, 1 - sinceFire / 10f) * (0.35f + 0.65f * ch.k);
        } else if (ch.lost) {
            target = 0;
        } else {
            target = Mth.clamp(ch.age / 10f, 0, 1) * (0.05f + 0.95f * ch.k * ch.k);
        }
        ch.amb += (target - ch.amb) * 0.35f;
        if (fired) {
            return sinceFire > 14;
        }
        return ch.lost && ch.rays.isEmpty() && ch.amb < 0.005f;
    }

    // k_genki.js genkiExtra.tick. True when it is over.
    private static boolean tickGenki(Genki g) {
        g.age++;
        g.spin += 0.006f;
        boolean charging = g.thrownAge < 0 && g.endAge < 0;
        if (charging && g.pos != null) {
            // the motes: from everywhere, far away, more and more as the ball grows
            float grow = smooth((g.age - 10) / 130f);
            float rate = 3 + 9 * grow + 2 * Math.min(1, g.r / 7);
            int n = (int) Math.floor(rate) + (RANDOM.nextFloat() < rate % 1 ? 1 : 0);
            while (n-- > 0 && g.motes.size() < MAX_MOTES) {
                float a = RANDOM.nextFloat() * TAU, d = 28 + RANDOM.nextFloat() * 42;
                Mote m = new Mote();
                m.from = new Vec3(g.home.x + Mth.cos(a) * d, g.home.y + 2 + RANDOM.nextFloat() * 40, g.home.z + Mth.sin(a) * d);
                Vec3 to = g.pos.subtract(m.from);
                Vec3 side = to.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : to.normalize().cross(new Vec3(0, 1, 0));
                side = side.add(0, RANDOM.nextFloat() - 0.5f, 0);
                m.side = side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
                m.curve = (RANDOM.nextFloat() - 0.5f) * 10;
                m.life = 40 + RANDOM.nextInt(45);
                m.size = 0.07f + RANDOM.nextFloat() * 0.12f;
                m.tw = RANDOM.nextFloat() * TAU;
                g.motes.add(m);
            }
        }
        for (Mote m : g.motes) {
            m.t++;
        }
        boolean thrownLong = g.thrownAge >= 0 && g.age - g.thrownAge >= 30 || g.endAge >= 0 && g.thrownAge < 0;
        g.motes.removeIf(m -> m.t >= m.life || thrownLong);
        // the blue light grows with the ball
        g.ambPrev = g.amb;
        float size = Mth.clamp((g.r - 0.2f) / 5.5f, 0, 1);
        float target = g.endAge >= 0 ? 0 : 0.12f + 0.88f * (float) Math.pow(size, 1.15);
        g.amb += (target - g.amb) * (g.endAge >= 0 ? 0.25f : 0.08f);
        // the wide faint rays: only once it is big; they go after the throw
        g.raysPrev = g.rays;
        boolean held = g.thrownAge < 0 && g.endAge < 0;
        float rt = held ? smooth((g.r - 2.2f) / 2.6f) : Math.max(0, g.rays - 0.08f);
        g.rays += (rt - g.rays) * (held ? 0.06f : 1);
        return g.endAge >= 0 && g.age - g.endAge > 16;
    }

    // ---------- drawing ----------

    // render: the world pass (the rays' body into the alpha layer under the glow, their copy into the glow layer, the
    // motes' bloom); else the pass after the glow (the motes and the wide rays added onto the picture without bloom, as
    // the preview draws them into the scene).
    static void draw(Vec3 camera, float partial, boolean render) {
        for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
            Charge ch = e.getValue();
            if (ch.pos != null && render && !UltCena.guarda(GokuNet.CHARGE, e.getKey())) {
                drawCharge(ch, camera, partial);
            }
        }
        for (Genki g : GENKIS.values()) {
            if (g.pos != null && !UltCena.cobre("goku.genki")) {
                drawGenki(g, camera, partial, render);
            }
        }
    }

    private static Vector3f rel(Vec3 p, Vec3 camera) {
        return new Vector3f((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z));
    }

    // A strip from p0 to p1 (u 0 to 1 along it, v across), its sides s0 at p0 and s1 at p1, half widths w0 and w1.
    private static void strip(Vector3f p0, Vector3f p1, Vector3f s0, Vector3f s1, float w0, float w1, float u0, float u1, int shape, float param,
            float[] col, float op, boolean glow) {
        FxDraw.quadAt(new Vector3f(p0).sub(new Vector3f(s0).mul(w0)), new Vector3f(p1).sub(new Vector3f(s1).mul(w1)),
                new Vector3f(p1).add(new Vector3f(s1).mul(w1)), new Vector3f(p0).add(new Vector3f(s0).mul(w0)), u0, u1, shape, param, col, op, op, glow);
    }

    // The side of a strip running along dir at p, turned to the camera (positions are relative to it). Null edge-on.
    private static Vector3f side(Vector3f dir, Vector3f p) {
        Vector3f view = new Vector3f(p).negate();
        if (view.lengthSquared() < 1.0E-8f) {
            return null;
        }
        Vector3f s = new Vector3f(dir).cross(view.normalize());
        return s.lengthSquared() < 1.0E-6f ? null : s.normalize();
    }

    // j_rays.js fillRays.
    private static void drawCharge(Charge ch, Vec3 camera, float partial) {
        Vector3f center = rel(ch.pos, camera);
        Vector3f axis = ch.axis.toVector3f().normalize();
        float spin = ch.spin + (0.045f + 0.05f * ch.k) * partial;
        boolean fired = ch.fireAge >= 0;
        float sinceFire = fired ? ch.age - ch.fireAge + partial : 0;
        float[] edge = ch.red ? EDGE_RED : EDGE_BLUE;
        float ballR = 0.06f + 0.16f * ch.k;
        org.joml.Quaternionf turn = new org.joml.Quaternionf().fromAxisAngleRad(axis, spin);
        for (Ray r : ch.rays) {
            float t = r.age + partial;
            Vector3f dir = turn.transform(new Vector3f(r.dir));
            // born at once (3 ticks), lives and goes thinner
            float grow = smooth(t / 3), die = fired ? 1 : smooth((r.life - t) / 4);
            float w0 = r.w0 * die, len = r.len * (0.35f + 0.65f * grow);
            float flick = 0.85f + 0.15f * Mth.sin(t * 2.7f + r.len);
            if (fired) {
                float bt = sinceFire;
                float k = bt < 2 ? 1 + 0.8f * smooth(bt / 2) : 1.8f * Math.max(0, 1 - (bt - 2) / 5);
                w0 *= k;
                len *= 1 + 0.3f * smooth(bt / 3);
                flick = 1;
            }
            if (w0 <= 0.002f) {
                continue;
            }
            float w1 = w0 * (r.wedge ? 3.2f : 1.5f);
            Vector3f p0 = new Vector3f(dir).mul(ballR * 0.6f).add(center);
            Vector3f p1 = new Vector3f(dir).mul(len).add(center);
            Vector3f s = side(dir, new Vector3f(p0).add(p1).mul(0.5f));
            if (s == null) {
                continue;
            }
            float fade = Math.min(1, grow * 1.5f);
            strip(p0, p1, s, s, w0 * flick, w1 * flick, 0, 1, RAY, 0, edge, fade, false);
            strip(p0, p1, s, s, w0 * flick, w1 * flick, 0, 1, RAY, 1, edge, fade * 0.55f, true);
        }
        // the threads of light circling the ball (thin arcs with a tail)
        if (!fired || sinceFire < 4) {
            float fa = fired ? 1 - sinceFire / 4 : smooth(ch.age / 8f) * (0.25f + 0.75f * ch.k * ch.k);
            for (Arc th : ch.threads) {
                float rad = (th.r + (ch.thin ? 0.35f : 0.6f) * ch.k) * (fired ? 1 + sinceFire * 0.5f : 1);
                float fw = ch.thin ? 0.012f : 0.035f, fm = ch.thin ? 0.002f : 0.004f;
                Vector3f ax = new Vector3f(th.axis).normalize();
                Vector3f u = new Vector3f(ax).cross(Math.abs(ax.y) < 0.9f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
                Vector3f w = new Vector3f(ax).cross(u);
                float head = th.ph + (ch.age + partial) * th.speed;
                int seg = 28;
                Vector3f prevP = null, prevS = null;
                float prevB = 0;
                for (int i = 0; i <= seg; i++) {
                    float sv = i / (float) seg, ang = head - Math.signum(th.speed) * sv * th.arc;
                    Vector3f p = new Vector3f(u).mul(Mth.cos(ang) * rad).add(new Vector3f(w).mul(Mth.sin(ang) * rad)).add(center);
                    Vector3f tan = new Vector3f(u).mul(-Mth.sin(ang)).add(new Vector3f(w).mul(Mth.cos(ang)));
                    Vector3f sd = side(tan, p);
                    if (sd == null) {
                        sd = prevS != null ? prevS : new Vector3f(0, 1, 0);
                    }
                    float b = sv * 0.98f;
                    if (prevP != null) {
                        float wa = fw * (1 - prevB) + fm, wb = fw * (1 - b) + fm;
                        strip(prevP, p, prevS, sd, wa, wb, prevB * 0.6f, b * 0.6f, RAY, 0, edge, fa, false);
                        strip(prevP, p, prevS, sd, wa, wb, prevB * 0.6f, b * 0.6f, RAY, 1, edge, fa * 0.55f, true);
                    }
                    prevP = p;
                    prevS = sd;
                    prevB = b;
                }
            }
        }
    }

    private static Vec3 moteAt(Mote m, float t, Vec3 center) {
        float e = (float) Math.pow(Mth.clamp(t / m.life, 0, 1), 1.7);
        return m.from.lerp(center, e).add(m.side.scale(Mth.sin((float) Math.PI * e) * m.curve));
    }

    // k_genki.js fillGenki.
    private static void drawGenki(Genki g, Vec3 camera, float partial, boolean render) {
        Vector3f center = rel(g.pos, camera);
        float r = g.r;
        // the wide faint rays (only added onto the picture: with the bloom they would burn out)
        float rays = g.raysPrev + (g.rays - g.raysPrev) * partial;
        if (!render && rays > 0.01f) {
            float t = g.age + partial, spin = g.spin + 0.006f * partial;
            for (Shaft s : g.shafts) {
                float a = s.a + spin;
                Vector3f dir = new Vector3f(Mth.cos(a), s.y, Mth.sin(a)).normalize();
                Vector3f p0 = new Vector3f(dir).mul(r * 0.75f).add(center);
                Vector3f p1 = new Vector3f(dir).mul((18 + r * 5) * s.len).add(center);
                Vector3f sd = side(dir, new Vector3f(p0).add(p1).mul(0.5f));
                if (sd == null) {
                    continue;
                }
                float breathe = 0.65f + 0.35f * Mth.sin(t * 0.05f + s.ph);
                strip(p0, p1, sd, sd, r * 0.55f * s.w, r * 2.3f * s.w, 0, 1, SHAFT, 0, SHAFT_COL, rays * breathe * 0.42f, true);
            }
        }
        // the motes: onto the picture at full strength, and a weaker copy into the glow layer for their halo
        float tailGain = render ? 0.22f : 1f, headGain = render ? 0.35f : 1f;
        for (Mote m : g.motes) {
            float t = m.t + partial;
            Vec3 pw = moteAt(m, t, g.pos), qw = moteAt(m, Math.max(0, t - 2.5f), g.pos);
            if (pw.distanceTo(g.pos) < r * 0.9) {
                continue;
            }
            Vector3f p = rel(pw, camera), q = rel(qw, camera);
            float f = smooth(t / 6) * (0.75f + 0.25f * Mth.sin(t * 0.7f + m.tw));
            if (p.lengthSquared() < 1.0E-6f) {
                continue;
            }
            Vector3f view = new Vector3f(p).negate().normalize();
            float tl = t / m.life, sz = m.size * (1 + 0.6f * tl * tl);
            Vector3f mv = new Vector3f(p).sub(q);
            if (mv.lengthSquared() > 1.0E-5f) {
                Vector3f s = new Vector3f(mv).normalize().cross(view);
                if (s.lengthSquared() > 1.0E-6f) {
                    s.normalize();
                    strip(q, p, s, s, sz * 0.35f, sz * 0.6f, 0, 1, TAIL, 0, MOTE_COL, f * tailGain, true);
                }
            }
            // the head: a little square turned to the camera
            Vector3f up = new Vector3f(view).cross(Math.abs(view.y) < 0.95f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
            Vector3f right = new Vector3f(up).cross(view);
            float h = sz * 1.6f;
            strip(new Vector3f(up).mul(-h).add(p), new Vector3f(up).mul(h).add(p), right, right, h, h, 0, 1, HEAD, 0, MOTE_COL, f * headGain, true);
        }
    }

    // ---------- the light on the place and the screen's lean (no shader pack, and the menu's switch) ----------

    // dark: the world going dark (Vegeta's Explosão Final); sky/skyAmt: the sky pulled to a color (Piccolo's magenta, the
    // orange after the Explosão Final). The other Dragon Ball charges (CargaFx) hand theirs in too: the strongest wins.
    record Light(Vec3 pos, float[] col, float amt, float radius, float grade, float reach, float dark, float[] sky, float skyAmt) {
        Light(Vec3 pos, float[] col, float amt, float radius, float grade, float reach) {
            this(pos, col, amt, radius, grade, reach, 0, null, 0);
        }
    }

    // The same lights, all of them, for other people's effects (Luzes).
    private static void luzes(float partial) {
        if (!Luzes.quer()) {
            return;
        }
        Luzes.pele();
        for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
            Charge ch = e.getValue();
            if (ch.pos != null && !UltCena.guarda(SubNet.KI_BALL, e.getKey())) {
                Luzes.poe(ch.pos, ch.red ? LIGHT_RED : LIGHT_BLUE, ch.ambPrev + (ch.amb - ch.ambPrev) * partial, 5, Mescla.quem(e.getKey()));
            }
        }
        if (!UltCena.cobre("goku.genki")) {
            for (Map.Entry<Integer, Genki> e : GENKIS.entrySet()) {
                Genki g = e.getValue();
                Luzes.poe(g.pos, GENKI_LIGHT, g.ambPrev + (g.amb - g.ambPrev) * partial, 5 + g.r * 2, Mescla.quem(e.getKey()));
            }
        }
        CargaFx.luzes(partial);
    }

    private static Light light(float partial) {
        Light best = null;
        for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
            Charge ch = e.getValue();
            if (UltCena.guarda(SubNet.KI_BALL, e.getKey())) {
                // the new Kamehameha lights the place itself
                continue;
            }
            float amt = ch.ambPrev + (ch.amb - ch.ambPrev) * partial;
            if (ch.pos != null && amt > 0.002f && (best == null || amt > best.amt)) {
                best = new Light(ch.pos, ch.red ? LIGHT_RED : LIGHT_BLUE, amt, 11, 0.42f, 0);
            }
        }
        for (Genki g : UltCena.cobre("goku.genki") ? java.util.List.<Genki>of() : GENKIS.values()) {
            float amt = g.ambPrev + (g.amb - g.ambPrev) * partial;
            if (g.pos != null && amt > 0.002f && (best == null || amt > best.amt)) {
                best = new Light(g.pos, GENKI_LIGHT, amt, 12 + g.r * 5, 0.55f, g.r);
            }
        }
        Light other = CargaFx.light(partial);
        if (other != null && (best == null || other.amt() > best.amt())) {
            best = other;
        }
        // Kokushibo's cuts light the place up, without leaning the whole screen
        LuaPele.Luz lua = LuaPele.luz();
        // and Shigaraki's kit too
        LuaPele.Luz shig = ShigPele.luz();
        if (shig != null && (lua == null || shig.forca() > lua.forca())) {
            lua = shig;
        }
        if (lua != null && (best == null || lua.forca() > best.amt())) {
            best = new Light(lua.pos(), lua.cor(), lua.forca(), lua.alcance(), 0, 0);
        }
        // and Makima's hot iron and crushed bodies
        LuaPele.Luz ferro = MakimaPele.luz();
        if (ferro != null && (best == null || ferro.forca() > best.amt())) {
            best = new Light(ferro.pos(), ferro.cor(), ferro.forca(), ferro.alcance(), 0, 0);
        }
        // and Luffy's blows, for an instant
        LuaPele.Luz soco = LuffyPele.luz();
        if (soco != null && (best == null || soco.forca() > best.amt())) {
            best = new Light(soco.pos(), soco.cor(), soco.forca(), soco.alcance(), 0, 0);
        }
        // the auras, when nothing else lights the place
        LuaPele.Luz aura = best == null ? com.starkinhon.battlegroundsmod.client.fx.ult.AuraNova.luz() : null;
        if (aura != null) {
            best = new Light(aura.pos(), aura.cor(), aura.forca(), aura.alcance(), 0, 0);
        }
        return best;
    }

    private static boolean lightOn() {
        return FxShaders.kiLight != null && FxConfig.attackLight() && !IrisCompat.packOn();
    }

    // stage 0: the ground and the bodies near the ball take its color (before the effects are drawn); stage 1: the whole
    // screen leans to it (after them). Needs the scene's depth (FxPost.captureScene).
    static void lightPass(RenderLevelStageEvent event, Vec3 camera, float partial, int stage) {
        if (stage == 0) {
            luzes(partial);
        }
        if (!lightOn() || (CHARGES.isEmpty() && GENKIS.isEmpty() && !CargaFx.active() && !LuaPele.active() && !LuffyPele.active() && !ShigPele.active() && MakimaPele.luz() == null
                && com.starkinhon.battlegroundsmod.client.fx.ult.AuraNova.luz() == null) || stage == 0 && FxPost.sceneDepth() <= 0) {
            return;
        }
        Light l = light(partial);
        if (l == null || stage == 1 && l.grade() <= 0 && l.dark() <= 0 && l.sky() == null) {
            return;
        }
        ShaderInstance sh = FxShaders.kiLight;
        Vec3 at = l.pos().subtract(camera);
        double d = l.pos().distanceTo(camera);
        float near = (float) Mth.clamp(1 - (d - 4 - l.reach() * 3) / 50, 0.35, 1);
        sh.safeGetUniform("InverseProj").set(new Matrix4f(event.getProjectionMatrix()).invert());
        sh.safeGetUniform("ViewToWorld").set(new Matrix4f(event.getModelViewMatrix()).invert());
        sh.safeGetUniform("LightPos").set((float) at.x, (float) at.y, (float) at.z);
        sh.safeGetUniform("LightCol").set(l.col()[0], l.col()[1], l.col()[2]);
        sh.safeGetUniform("LightAmt").set(l.amt());
        sh.safeGetUniform("LightRadius").set(l.radius());
        sh.safeGetUniform("Stage").set((float) stage);
        sh.safeGetUniform("GradeAmt").set(l.amt() * l.grade() * near);
        sh.safeGetUniform("Dark").set(Mth.clamp(l.dark(), 0, 1));
        float[] sky = l.sky() != null ? l.sky() : LIGHT_BLUE;
        sh.safeGetUniform("SkyCol").set(sky[0], sky[1], sky[2]);
        sh.safeGetUniform("SkyAmt").set(l.sky() != null ? Mth.clamp(l.skyAmt(), 0, 1) : 0);
        // the light ends at its radius: outside of it nothing changes, so only that piece of the screen is worked on
        float[] onde = stage == 0 && l.dark() <= 0 && l.sky() == null
                ? com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.quadro(event.getModelViewMatrix(), event.getProjectionMatrix(), at, l.radius()) : null;
        if (onde != null && (onde[2] <= onde[0] || onde[3] <= onde[1])) {
            return;
        }
        FxPost.beginPasses();
        FxPost.pass(sh, onde);
        FxPost.endPasses();
    }

    // ---------- the Kaioken's outline ----------

    private static final double OUTLINE_RANGE = 96;

    // After the effects (the preview lays it over the finished picture): every body in Kaioken into the mask, then the
    // outline pass over the frame. Its width follows the nearest one's size on screen (0.05 block, Stark 2026-11-29: the
    // same thin one at x3, x10 and x20).
    static void outlinePass(RenderLevelStageEvent event, Vec3 camera, float partial) {
        if (OUTLINES.size() > 1 && UltCena.nevoas(new float[8], new float[16]) > 0) {
            // each one goes into the smoke by its own distance
            for (Integer id : OUTLINES.keySet()) {
                kaiokenPass(event, camera, partial, id);
            }
        } else {
            kaiokenPass(event, camera, partial, null);
        }
        // the other Dragon Ball charges' outline and body tint (Vegeta's yellow, the Galick's purple, the Saibaman's fuse)
        CargaFx.outlinePass(event, camera, partial);
        // Pain's Human Path warning and the Preta barrier's glow
        PnFx.outlinePass(event, camera, partial);
    }

    private static void kaiokenPass(RenderLevelStageEvent event, Vec3 camera, float partial, Integer so) {
        Minecraft mc = Minecraft.getInstance();
        if (OUTLINES.isEmpty() || FxShaders.kaioOutline == null || FxShaders.aura == null || mc.level == null) {
            return;
        }
        float amt = 0;
        double nearest = Double.MAX_VALUE;
        boolean any = false;
        int de = -1;
        try {
            for (Map.Entry<Integer, Outline> e : OUTLINES.entrySet()) {
                Outline o = e.getValue();
                float a = o.amtPrev + (o.amt - o.amtPrev) * partial;
                Entity entity = mc.level.getEntity(e.getKey());
                if (so != null && !so.equals(e.getKey())) {
                    continue;
                }
                if (a < 0.01f || !(entity instanceof LivingEntity living) || !living.isAlive() || living.isInvisible()
                        || FxAnchor.firstPersonSelf(living.getId()) || Vanish.isHidden(living.getId())) {
                    continue;
                }
                Vec3 rel = living.getPosition(partial).subtract(camera);
                double d = rel.add(0, living.getBbHeight() / 2, 0).length();
                if (d > OUTLINE_RANGE) {
                    continue;
                }
                if (!any) {
                    FxPost.beginKaioMask();
                    any = true;
                }
                Aura.silhouette(living, rel, partial);
                amt = Math.max(amt, a);
                if (d < nearest) {
                    de = e.getKey();
                }
                nearest = Math.min(nearest, Math.max(1, d));
            }
        } finally {
            if (any) {
                FxPost.endKaioMask();
            }
        }
        if (!any) {
            return;
        }
        float height = mc.getMainRenderTarget().height;
        float pxPerBlock = (float) (event.getProjectionMatrix().m11() * height / 2 / nearest);
        ShaderInstance sh = FxShaders.kaioOutline;
        sh.safeGetUniform("Thick").set(Mth.clamp(0.05f * pxPerBlock, 1.5f, 26f));
        sh.safeGetUniform("Time").set((float) ((ScreenFx.now() + partial) / 20.0));
        sh.safeGetUniform("Amt").set(amt);
        sh.safeGetUniform("ColEdge").set(1f, 0.07f, 0.04f);
        sh.safeGetUniform("ColMid").set(1f, 0.3f, 0.2f);
        sh.safeGetUniform("ColCore").set(1f, 0.86f, 0.78f);
        sh.safeGetUniform("FillAmt").set(0f);
        FxPost.kaioOutline(sh, de, nearest);
    }
}
