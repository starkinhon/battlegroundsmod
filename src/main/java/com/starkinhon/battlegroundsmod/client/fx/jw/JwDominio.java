// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Monarch's Domain (V) and his Decree (Shift+V), second by second as in the preview: his shadow whirls, spreads over the
// ground and the walls in a circle 80 blocks wide, the legion's heads come up, every eye lights in one wave, they stand. In
// violet: a wave out of his feet lights the ground, the rim closes the circle and every shadow it reaches changes colour.
public final class JwDominio {
    private static final float R = 40, SPREAD = 1.35f, TAKES = 2.7f, EYES = 5, STAND = 5.75f, WAVE = 1.36f, WAVES = 1.75f, CLOSE = 2.2f;
    private static final int FLOOR = 72, SPARKS = 73, RIM = 75;
    private static final double[][] ROOM = {{-1.5, 3.1, 2.6}, {-1.5, -3.1, 2.8}, {-3.2, 6.6, 3.6}, {-3.2, -6.5, 3}, {-4.8, 10.6, 4.4}, {-4.8, -10.6, 4}, {-6.6, 0, 3}, {-12.2, 0, 3.5}};

    private static final class Man {
        final JwSombras.Seen s = new JwSombras.Seen(null);
        float r, rnd, strike = -1, home;
        Vec3 p;
    }

    private static final class Dom {
        int lord;
        Vec3 at;
        boolean army;
        // seconds: how old, when it is gone, how long ago the Decree came (-1: never) and how long it lasts
        float t, until, p = -1, lasts, seen;
        float R, dark, lit, wave, rim, ab, k;
        JwTopo topo;
        List<Man> men;
        int beat;
        final float yaw;

        Dom(float yaw) {
            this.yaw = yaw;
        }
    }

    private static final Map<Integer, Dom> DOMS = new HashMap<>();
    private static final JwGl.Scene TINTED = new JwGl.Scene();
    private static JwClip.Track floor, sparks, rim;
    private static float dark;

    private JwDominio() {
    }

    static void receive(int id, Vec3 pos, float[] f) {
        ClientLevel level = Minecraft.getInstance().level;
        JwClip.get("roxo");
        Dom d = DOMS.get(id);
        if (d == null || d.at.distanceToSqr(pos) > .01) {
            if (d != null) {
                d.topo.free();
            }
            Entity e = level.getEntity(id);
            d = new Dom(e instanceof LivingEntity l ? -l.yBodyRot * Mth.DEG_TO_RAD : 0);
            d.lord = id;
            d.at = pos;
            d.t = f[1];
            d.topo = new JwTopo(level, pos, 58);
            DOMS.put(id, d);
            d.beat = beats(d.t);
        }
        d.army = f[0] > 0;
        if (Math.abs(d.t - f[1]) > .6f) {
            d.t = f[1];
        }
        d.until = f[2];
        if (f[3] >= 0 && (d.p < 0 || Math.abs(d.p - f[3]) > .6f)) {
            d.p = f[3];
        }
        d.lasts = f[4];
        d.seen = 0;
        if (d.army && d.men == null) {
            d.men = legion(d);
        }
    }

    // Everyone else in the circle: as many as fit, in ranks, leaving room for the ones he calls by name.
    private static List<Man> legion(Dom d) {
        List<Man> out = new ArrayList<>();
        JwGl.Scene s = new JwGl.Scene().at(d.at.x, d.at.y, d.at.z, d.yaw);
        int row = 0;
        for (double f = -36; f <= 36; f += 3) {
            row++;
            for (double q = -36; q <= 36; q += 3.3) {
                double a = f + JwParts.rr(-.45, .45), b = q + (row & 1) * 1.65 + JwParts.rr(-.45, .45), r = Math.hypot(a, b);
                if (r > R - 3.2 || r < 5 || a > -1 && a < 15.5 && Math.abs(b) < 3.5) {
                    continue;
                }
                boolean free = true;
                for (double[] o : ROOM) {
                    free &= Math.hypot(a - o[0], b - o[1]) > o[2] * .62 + .6;
                }
                Vec3 p = s.world(b, 0, a);
                float y = d.topo.top(p.x, p.z);
                if (!free || Float.isNaN(y)) {
                    continue;
                }
                Man m = new Man();
                m.p = m.s.at = new Vec3(p.x, d.at.y + y, p.z);
                m.home = m.s.yaw = d.yaw + JwParts.rr(-.11, .11);
                m.r = (float) r;
                m.rnd = JwParts.RND.nextFloat();
                m.s.y = -4;
                m.s.eye = 0;
                out.add(m);
            }
        }
        return out;
    }

    private static float smooth(float k) {
        return JwCapa.smooth(k);
    }

    private static float reach(float t) {
        return 2.1f + (R - 2.1f) * (1 - (float) Math.pow(1 - Mth.clamp((t - SPREAD) / TAKES, 0, 1), 1.75));
    }

    // when the edge gets that far
    private static float arrives(float r) {
        return SPREAD + TAKES * (1 - (float) Math.pow(1 - Mth.clamp((r - 2.1f) / (R - 2.1f), 0, 1), 1 / 1.75));
    }

    // the moments that shake the ground, in order
    private static final float[] BEATS = {.1f, SPREAD, SPREAD + TAKES, EYES, STAND, 8.4f};

    private static int beats(float t) {
        int n = 0;
        while (n < BEATS.length && t > BEATS[n] + .3f) {
            n++;
        }
        return n;
    }

    private static void beat(Dom d, int i) {
        Vec3 up = d.at.add(0, 2, 0);
        switch (i) {
            case 0 -> shake(d, .3f);
            case 1 -> {
                shake(d, 2.6f);
                JwLamps.boom(d.at.add(0, 1, 0), 9, 1, JwLamps.BLUE);
                JwFx.dust(JwFx.level(), d.at, 34, 2, 20, 2);
            }
            case 2 -> shake(d, 1);
            case 3 -> {
                shake(d, d.army ? 1.6f : .3f);
                JwLamps.boom(up, 12, .8f, JwLamps.BLUE);
            }
            case 4 -> shake(d, d.army ? 1 : 0);
            default -> {
                if (d.army) {
                    shake(d, 3);
                    JwLamps.boom(up, 14, .9f, JwLamps.BLUE);
                    impact(up, 3);
                    d.men.forEach(m -> m.s.hot = 1);
                }
            }
        }
    }

    private static void impact(Vec3 p, int n) {
        if (BnFx.near(p) > .3f) {
            ScreenFx.impactFrame(n == 3 ? new int[] {1, 2, 1} : new int[] {1, 2, 1, 2}, 1, 0xDCE8FF, p, 0);
        }
    }

    private static void shake(Dom d, float k) {
        if (k > 0) {
            BnFx.shakeSure(k, d.at);
        }
    }

    public static float dark() {
        return dark;
    }

    static void acting(JwPlay p) {
    }

    static void tick(ClientLevel level) {
        for (Dom d : DOMS.values()) {
            d.topo.refresh(level);
            if (d.men == null || d.t < 8) {
                continue;
            }
            // the nearest of the legion go for whoever is among them
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(d.at, d.at).inflate(R, 12, R))) {
                if (!e.isAlive() || Jinwoo.is(e) || e instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity || JwVeste.hidden(e.getId())
                        || e instanceof net.minecraft.world.entity.decoration.ArmorStand || e.isSpectator()) {
                    continue;
                }
                for (Man m : d.men) {
                    if (m.strike < 0 && m.p.distanceToSqr(e.position()) < 12 && JwParts.RND.nextInt(9) == 0) {
                        m.strike = 0;
                        m.s.yaw = (float) Math.atan2(e.getX() - m.p.x, e.getZ() - m.p.z);
                    }
                }
            }
        }
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        dark = 0;
        if (DOMS.isEmpty()) {
            return;
        }
        for (Dom d : List.copyOf(DOMS.values())) {
            d.t += dt;
            d.seen += dt;
            d.p += d.p >= 0 ? dt : 0;
            if (d.t > d.until || d.seen > 8) {
                d.topo.free();
                DOMS.remove(d.lord);
                continue;
            }
            while (d.beat < BEATS.length && d.t > BEATS[d.beat]) {
                beat(d, d.beat++);
            }
            area(level, d, dt, cam);
            if (d.men != null) {
                men(d, dt, T, cam);
            }
        }
    }

    private static void area(ClientLevel level, Dom d, float dt, Vec3 cam) {
        float t = d.t, shut = Mth.clamp((t - d.until + CLOSE) / (CLOSE - .5f), 0, 1);
        d.k = Math.min(Mth.clamp(t / .15f, 0, 1), 1 - smooth((t - d.until + .5f) / .45f));
        if (t < SPREAD) {
            d.R = 2.1f * smooth((t - .15f) / 1.15f);
            d.ab = .5f * smooth((t - .15f) / 1.15f);
        } else {
            d.R = reach(t);
            d.ab = 1 - (float) Math.pow(Mth.clamp((t - SPREAD) / TAKES, 0, 1), 1.6);
        }
        if (shut > 0) {
            // it all runs back under his feet
            d.R = Mth.lerp(shut * shut * (3 - 2 * shut), R, 1.2f);
            d.ab = smooth(shut * 3);
        }
        float p = d.p - WAVE, end = d.p < 0 ? 0 : 1 - smooth((d.p - d.lasts + 1.5f) / 1.4f);
        float was = d.wave;
        d.lit = p < 0 ? 0 : end;
        d.wave = p < 0 ? 0 : p < WAVES ? (R + 1.5f) * (float) Math.pow(p / WAVES, .72) : R + 40;
        d.rim = p < 0 ? 0 : (p < WAVES + .5f ? 1.9f * smooth((p - WAVES + .15f) / .65f) : Mth.lerp(smooth((p - WAVES - .5f) / 1.1f), 1.9f, 1)) * end * (1 - smooth(shut * 4));
        if (p >= 0 && p < .2f && was == 0 && d.wave > 0) {
            Vec3 c = d.at.add(0, 1.1, 0);
            impact(c, 4);
            shake(d, 3.2f);
            JwLamps.boom(c, 14, 1.2f, JwLamps.PURPLE);
            JwFx.dust(level, d.at, 40, 2, 26, 2);
        } else if (was < R + 2 && was > 0 && d.wave > R + 10) {
            shake(d, 2);
        }
        // smoke on the edge that runs
        float edge = p > 0 && p < WAVES ? d.wave : t > SPREAD && t < SPREAD + TAKES || shut > 0 ? d.R : -1;
        for (int i = 0; edge > 0 && i < 5; i++) {
            if (JwParts.RND.nextFloat() > dt * 60) {
                continue;
            }
            float a = JwParts.rr(0, 6.283), c = Mth.cos(a), s = Mth.sin(a), out = shut > 0 ? -5 : 7;
            double x = d.at.x + c * edge * .97, z = d.at.z + s * edge * .97;
            float y = d.topo.top(x, z);
            JwParts.wisp(new Vec3(x, d.at.y + (Float.isNaN(y) ? 0 : y) + .3, z), new Vec3(c * out - s * 5, JwParts.rr(1.5, 5), s * out + c * 5), JwParts.rr(1, 2.2), JwParts.rr(.5, .9), .6f);
        }
        if (t < SPREAD && JwParts.RND.nextFloat() < dt * 48 || d.p > .5f && p < 0) {
            float a = JwParts.rr(0, 6.283), c = Mth.cos(a), s = Mth.sin(a);
            JwParts.wisp(d.at.add(c * 2.4, .12, s * 2.4), new Vec3(-c * 3 - s * 2.4, JwParts.rr(.3, 1), -s * 3 + c * 2.4), JwParts.rr(.25, .5), .6f, .6f);
        }
        if (find()) {
            JwGl.Scene s = d.topo.scene;
            float ex = (float) (d.at.x - s.x), ez = (float) (d.at.z - s.z), H = (d.R + 17) * 2;
            JwGl.Draw q = JwGl.add(JwGl.mat(FLOOR), JwGl.geo(floor.geo), s, 3);
            q.model.translation(ex, 6, ez).scale(H, 60, H);
            q.set("uE", ex, 0, ez);
            q.set("uR", d.R);
            q.set("uK", d.k);
            q.set("uWv", d.wave);
            q.set("uLz", d.lit);
            q.set("uBo", d.rim);
            q.set("uAb", d.ab);
            q.set("uTopo", d.topo.texture());
            if (t > SPREAD) {
                JwGl.Scene in = new JwGl.Scene().at(s.x, s.y, s.z, 0);
                tint(in);
                q = JwGl.add(JwGl.mat(SPARKS), JwGl.geo(sparks.geo), in, sparks.order);
                q.set("uE", ex, 0, ez);
                q.set("uK", (.5f + .5f * d.lit) * d.k * Mth.clamp((t - SPREAD) / .5f, 0, 1));
                q.set("uRx", d.R);
            }
            if (d.rim > .002f) {
                q = JwGl.add(JwGl.mat(RIM), JwGl.geo(rim.geo), s, rim.order);
                q.set("uE", ex, 0, ez);
                q.set("uBo", d.rim);
            }
        }
        double far = cam.subtract(d.at).horizontalDistance();
        dark = Math.max(dark, .75f * smooth(t / 2.5f) * (1 - smooth(shut)) * Mth.clamp(1 - (float) (far - R) / 50, 0, 1));
        if (d.lit > .1f) {
            float[][] in = {{0, 0, 26, 1}, {-13, 0, 16, .7f}, {9, 9, 17, .6f}, {9, -9, 17, .6f}};
            JwGl.Scene s = new JwGl.Scene().at(d.at.x, d.at.y, d.at.z, d.yaw);
            for (float[] l : in) {
                if (Math.hypot(l[0], l[1]) < d.wave) {
                    JwLamps.add(s.world(l[1], 3.2, l[0]), l[2], l[3] * d.lit, JwLamps.PURPLE);
                }
            }
            for (int i = 0; i < 8 && d.rim > .1f; i++) {
                float a = i * .785f;
                JwLamps.add(d.at.add(Mth.cos(a) * (R - 1), 3, Mth.sin(a) * (R - 1)), 13, 1.1f * d.rim, JwLamps.PURPLE);
            }
        } else if (d.ab > .02f) {
            for (int i = 0; i < 8; i++) {
                float a = i * .785f + t * .6f;
                JwLamps.add(d.at.add(Mth.cos(a) * d.R, 1.6, Mth.sin(a) * d.R), 9, 1.3f * d.ab, JwLamps.BLUE);
            }
        }
    }

    private static void men(Dom d, float dt, double T, Vec3 cam) {
        List<JwSombras.Seen> on = new ArrayList<>();
        float t = d.t, gone = t - d.until + CLOSE;
        for (Man m : d.men) {
            JwSombras.Seen s = m.s;
            float a = arrives(m.r) + .3f + m.rnd * .75f, eyes = EYES + m.r * .016f, up = STAND + m.r * .022f + m.rnd * .3f;
            if (t < a) {
                continue;
            }
            float y = d.topo.top(m.p.x, m.p.z);
            if (!Float.isNaN(y)) {
                // the ground goes from under them as it breaks
                s.at = new Vec3(m.p.x, s.at.y + (d.at.y + y - s.at.y) * Math.min(1, dt * 8), m.p.z);
            }
            s.y = Mth.lerp(smooth((t - a) / 1.5f), -2.3f, -1.26f) + 1.26f * smooth((t - up) / 1.9f);
            float o = t - eyes;
            s.eye = o < 0 ? 0 : o < .12f ? 1.9f * o / .12f : Mth.lerp(Mth.clamp((o - .12f) / .8f, 0, 1), 1.9f, 1);
            s.hot = Math.max(s.hot * (float) Math.exp(-dt * 2.2), o < 0 ? 0 : Mth.clamp(1 - o, 0, 1));
            float w = d.p < 0 ? -1 : d.p - WAVE - WAVES * (float) Math.pow(m.r / (R + 1.5f), 1 / .72);
            if (w >= 0 && d.lit > 0) {
                s.hot = Math.max(s.hot, w < .1f ? 1.25f : Mth.lerp(smooth((w - .1f) / 1.4f), 1.25f, .28f) * d.lit);
                s.eye *= Mth.lerp(smooth((w - .1f) / 1.4f), 2.1f, 1.35f);
            }
            float back = d.until - CLOSE + (1 - m.r / R) * 1.3f;
            if (t > back) {
                // from the edge in, as the shadow leaves them
                float q = smooth((t - back) / .7f);
                s.y -= 2.4f * q;
                s.eye *= 1 - q;
                if (q >= 1) {
                    continue;
                }
            }
            if (m.strike >= 0) {
                m.strike += dt;
                JwSombras.legion(s, m.strike < .22f ? 3 : m.strike < .55f ? 4 : 2, 1 - (float) Math.exp(-dt * (m.strike < .22f ? 16 : m.strike < .55f ? 38 : 8)));
                s.hot = Math.max(s.hot, m.strike < .5f ? .5f : 0);
                if (m.strike > 1.1f) {
                    m.strike = -1;
                }
            } else {
                boolean guard = t > 8.35f && t < 12 || w > .2f && w < 3;
                JwSombras.legion(s, t < up + .3f ? 0 : guard ? 2 : 1, 1 - (float) Math.exp(-dt * (guard ? 16 : 4)));
                s.yaw += Mth.wrapDegrees((m.home - s.yaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * Math.min(1, dt * 2);
            }
            if (JwParts.RND.nextFloat() < dt * .10f && gone < 0) {
                JwParts.wisp(s.at.add(JwParts.rr(-.3, .3), JwParts.rr(.8, 1.8), JwParts.rr(-.3, .3)), new Vec3(JwParts.rr(-.2, .2), JwParts.rr(.4, 1), JwParts.rr(-.2, .2)), JwParts.rr(.16, .34),
                        JwParts.rr(.5, 1), .14f);
            }
            on.add(s);
        }
        // nearest first, so that each group of six is near together
        on.sort(java.util.Comparator.comparingDouble(s -> s.at.distanceToSqr(cam)));
        JwSombras.figures(on, false, T, cam);
    }

    // the pieces of the ground, out of the recording that has all three
    private static boolean find() {
        if (rim != null) {
            return true;
        }
        JwClip c = JwClip.get("roxo");
        if (c == null) {
            return false;
        }
        for (JwClip.Track t : c.tracks) {
            floor = t.mat == FLOOR ? t : floor;
            sparks = t.mat == SPARKS ? t : sparks;
            rim = t.mat == RIM ? t : rim;
        }
        return rim != null && floor != null && sparks != null;
    }

    static boolean active() {
        return !DOMS.isEmpty();
    }

    static void clear() {
        DOMS.values().forEach(d -> d.topo.free());
        DOMS.clear();
        dark = 0;
    }

    // Whatever stands inside the purple domain turns purple (Shift+V).
    static void tint(JwGl.Scene s) {
        s.ro[3] = 0;
        for (Dom d : DOMS.values()) {
            if (d.lit > 0 && Math.hypot(s.x - d.at.x, s.z - d.at.z) < R + 60) {
                double x = d.at.x - s.x, z = d.at.z - s.z, a = Math.sin(s.yaw), c = Math.cos(s.yaw);
                s.ro[0] = (float) (c * x - a * z);
                s.ro[1] = (float) (a * x + c * z);
                s.ro[2] = Math.min(d.wave, R + 1);
                s.ro[3] = d.lit;
                return;
            }
        }
    }

    // The world itself, purple where the domain is.
    static JwGl.Scene scene() {
        if (DOMS.isEmpty()) {
            return JwGl.WORLD;
        }
        TINTED.at(JwGl.WORLD.x, JwGl.WORLD.y, JwGl.WORLD.z, 0);
        tint(TINTED);
        return TINTED.ro[3] > 0 ? TINTED : JwGl.WORLD;
    }
}
