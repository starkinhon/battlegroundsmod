// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.power.powers.sub.Rukia;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// The SubAlmas' effects (power/powers/sub), drawn with shader shapes only, as in the Visualizador's Bleach and Sukuna
// tabs: Senbonzakura's petals (shape 25), the Getsuga's crescent (26), Sukuna's slits (27), Rukia's ice shell (28) and
// Urahara's shield (29), plus the shared glow, fire and smoke shapes.
// Glow goes in render (into the bloom); the dark parts (slits, the Kuroi Getsuga, the shrine) in overlay, after the glow.
public final class SubFx {
    static final int SLIT = 27;
    static final int ICE = 28;
    static final int BARRIER = 29;
    static final int SHARD = 14;

    private static final float[] PINK = FxDraw.rgb(0xF4A6C6);
    private static final float[] ICE_BLUE = FxDraw.rgb(0xBFE8FF);
    private static final float[] GT_BLUE = FxDraw.rgb(0x4FA8FF);
    private static final float[] RED = FxDraw.rgb(0xFF1A12);
    private static final float[] CRIMSON = FxDraw.rgb(0xD0213A);
    private static final float[] GOLD = FxDraw.rgb(0xFFC94A);
    private static final float[] WHITE = {1f, 1f, 1f};
    private static final float[] DARK = {0.01f, 0.005f, 0.008f};
    private static final float[] MIST = {0.9f, 0.96f, 1f};
    private static final float[] PALE = {0.84f, 0.95f, 1f};

    // One effect: one-shot kinds play out from born; tracked kinds (sent every tick, or with a duration) are updated.
    private static final class Fx {
        final int kind;
        final int id;
        Vec3 pos;
        Vec3 dir;
        float a;
        float b;
        float c;
        final double born;
        double endAt = -1;
        double hitAt = -100;

        Fx(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double now) {
            this.kind = kind;
            this.id = id;
            this.pos = pos;
            this.dir = dir;
            this.a = a;
            this.b = b;
            this.c = c;
            this.born = now;
        }
    }

    private static final List<Fx> SHOTS = new ArrayList<>();
    private static final Map<Long, Fx> TRACKED = new HashMap<>();

    private SubFx() {
    }

    private static long key(int kind, int id) {
        return ((long) kind << 32) | (id & 0xFFFFFFFFL);
    }

    public static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (BleachFx.handles(kind)) {
            BleachFx.receive(kind, id, pos, dir, a, b, c);
            return;
        }
        if (com.starkinhon.battlegroundsmod.client.fx.shig.ShigFx.handles(kind)) {
            com.starkinhon.battlegroundsmod.client.fx.shig.ShigFx.receive(kind, id, pos, dir, a, b, c);
            return;
        }
        if (kind >= SubNet.KI_BEAM) {
            DbFx.receive(kind, id, pos, dir, a, b, c);
            return;
        }
        double now = ScreenFx.now();
        switch (kind) {
            case SubNet.FREEZE -> {
                if (c >= 1) {
                    IceShell.end(id, c >= 1.5f ? IceShell.THAW : IceShell.SHATTER);
                } else {
                    IceShell.freeze(id, pos, (int) b, (float) dir.x, (float) dir.y);
                }
            }
            case SubNet.SHIELD -> {
                Fx f = TRACKED.get(key(kind, id));
                if (a <= 0) {
                    if (f != null && f.endAt < 0) {
                        f.endAt = now;
                    }
                    return;
                }
                f = new Fx(kind, id, pos, dir, a, b, c, now);
                TRACKED.put(key(kind, id), f);
            }
            case SubNet.SHIELD_HIT -> {
                for (Fx f : TRACKED.values()) {
                    Mescla.de(f.id);
                    if (f.kind == SubNet.SHIELD && f.endAt < 0 && f.pos.distanceToSqr(pos) < 16) {
                        f.hitAt = now;
                    }
                }
                SHOTS.add(new Fx(SubNet.IMPACT, 0, pos, dir, 1.6f, SubNet.COLOR_RED, 0, now));
            }
            default -> {
                SHOTS.add(new Fx(kind, id, pos, dir, a, b, c, now));
            }
        }
    }

    public static boolean active() {
        return !SHOTS.isEmpty() || !TRACKED.isEmpty() || IceShell.active() || DbFx.active() || OpmFx.active() || BleachFx.active();
    }

    public static void clear() {
        SHOTS.clear();
        TRACKED.clear();
        IceShell.clear();
        DbFx.clear();
        AuraFx.clear();
        OpmFx.clear();
        BleachFx.clear();
    }

    // ---------- the two passes ----------

    static void render(Vec3 camera, double now, float partial) {
        if (Minecraft.getInstance().level == null) {
            clear();
            return;
        }
        prune(now);
        draw(camera, now, partial, true);
    }

    static void overlay(Vec3 camera, double now, float partial) {
        draw(camera, now, partial, false);
    }

    private static double life(Fx f) {
        return switch (f.kind) {
            case SubNet.SLASH -> f.c == SubNet.STYLE_SUKUNA ? 16 : 10;
            case SubNet.IMPACT -> 14;
            case SubNet.ICE_SPIKE -> f.b;
            case SubNet.FROST -> f.b;
            case SubNet.BEAM -> 10;
            default -> 40;
        };
    }

    private static void prune(double now) {
        SHOTS.removeIf(f -> now - f.born > life(f));
        IceShell.prune(now);
        Iterator<Fx> it = TRACKED.values().iterator();
        while (it.hasNext()) {
            Fx f = it.next();
            if (f.endAt < 0 && now - f.born > f.a) {
                f.endAt = now;
            }
            if (f.endAt >= 0 && now - f.endAt > 8) {
                it.remove();
            }
        }
    }

    private static void draw(Vec3 camera, double now, float partial, boolean glow) {
        for (Fx f : SHOTS) {
            Mescla.de(f.id);
            float age = (float) (now - f.born) + partial;
            if (age < 0) {
                continue;
            }
            switch (f.kind) {
                case SubNet.SLASH -> slash(f, camera, age, glow);
                case SubNet.IMPACT -> impact(f, camera, age, glow);
                case SubNet.FROST -> frost(f, camera, age, glow);
                case SubNet.ICE_SPIKE -> spike(f, camera, age, glow);
                case SubNet.BEAM -> beam(f, camera, age, glow);
                default -> {
                }
            }
        }
        for (Fx f : TRACKED.values()) {
            Mescla.de(f.id);
            float age = (float) (now - f.born) + partial;
            float out = f.endAt < 0 ? 1 : 1 - smooth((float) (now - f.endAt + partial) / 8);
            if (out <= 0) {
                continue;
            }
            switch (f.kind) {
                case SubNet.SHIELD -> shield(f, camera, age, now, out, glow);
                default -> {
                }
            }
        }
        IceShell.draw(camera, now, partial, glow);
        DbFx.draw(camera, now, partial, glow);
        BleachFx.draw(camera, partial, glow);
    }

    // ---------- shared ----------

    private static void slash(Fx f, Vec3 camera, float age, boolean glow) {
        float lifeT = (float) life(f);
        float k = age / lifeT;
        float open = k < 0.18f ? smooth(k / 0.18f) : 1 - smooth((k - 0.18f) / 0.82f);
        Vec3 d = f.dir.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : f.dir.normalize();
        Vector3f center = rel(f.pos, camera);
        Vector3f half = new Vector3f((float) d.x, (float) d.y, (float) d.z).mul(f.a);
        Vector3f a = new Vector3f(center).sub(half);
        Vector3f b = new Vector3f(center).add(half);
        int style = (int) f.c;
        if (style == SubNet.STYLE_SUKUNA) {
            // The Visualizador's slash(): opens in 2 ticks, holds, closes; a thin line running past the tips at first,
            // white flecks along it and red embers jumping off it.
            float open2 = (1 - (1 - Math.min(1, age / 2)) * (1 - Math.min(1, age / 2))) * (1 - smooth((age - lifeT * 0.4f) / (lifeT * 0.6f)));
            float w = f.b * open2;
            int seed = (int) (f.pos.x * 13 + f.pos.z * 7 + f.pos.y * 3);
            if (glow) {
                if (w > 0.01f) {
                    FxDraw.ribbon(a, b, w * 2.4f, SLIT, 0.2f, WHITE, 1, true);
                }
                if (age < 4) {
                    float kk = 1 - age / 4;
                    float ext = f.a * (1 + age * 0.4f);
                    Vector3f dv = new Vector3f(half).normalize();
                    FxDraw.ribbon(new Vector3f(center).sub(new Vector3f(dv).mul(ext)), new Vector3f(center).add(new Vector3f(dv).mul(ext)), 0.05f * kk + 0.01f,
                            FxDraw.STREAK, 0.9f, WHITE, kk, true);
                }
                Vector3f dv = new Vector3f(half).normalize();
                Vector3f side = new Vector3f(dv).cross(new Vector3f(center).negate().normalize());
                if (side.lengthSquared() > 1.0E-6f) {
                    side.normalize();
                    for (int i = 0; i < 5; i++) {
                        float u = (hash(seed + i, 201) * 2 - 1) * 0.6f;
                        Vector3f p = new Vector3f(center).add(new Vector3f(dv).mul(u * f.a)).add(new Vector3f(side).mul((hash(seed + i, 202) - 0.5f) * f.b * 3
                                + age * 0.04f * Math.signum(hash(seed + i, 203) - 0.5f)));
                        float fl = 0.12f + hash(seed + i, 204) * 0.2f;
                        FxDraw.ribbon(new Vector3f(p).sub(new Vector3f(dv).mul(fl)), new Vector3f(p).add(new Vector3f(dv).mul(fl)), 0.06f, FxDraw.SOFT, 0.9f, WHITE,
                                (1 - age / lifeT) * open2, true);
                    }
                }
                if (age < 6 && hash(seed, 209) > 0.5f) {
                    FxDraw.billboard(new Vector3f(b).lerp(center, 0.15f), 0.9f * (1 - age / 6), 0.785f, FxDraw.FLARE, 4 / 32f, WHITE, 1 - age / 6, true);
                }
                // Embers: short red streaks jumping off the cut.
                if (age < 16) {
                    for (int i = 0; i < 8; i++) {
                        Vector3f d2 = new Vector3f(hash(seed + i, 205) - 0.5f, hash(seed + i, 206) - 0.35f, hash(seed + i, 207) - 0.5f).normalize();
                        float v = 0.1f * (0.4f + hash(seed + i, 208));
                        Vector3f p = new Vector3f(center).add(new Vector3f(d2).mul(v * age)).add(0, -0.004f * age * age, 0);
                        Vector3f q = new Vector3f(p).sub(new Vector3f(d2).mul(v * 2.2f));
                        FxDraw.ribbon(q, p, 0.05f, FxDraw.STREAK, 0.7f, i % 3 != 0 ? RED : WHITE, 1 - age / 16, true);
                    }
                }
            } else if (w > 0.01f) {
                FxDraw.ribbon(a, b, w * 2.4f, SLIT, 0.8f, DARK, 1, false);
            }
            return;
        }
        if (!glow) {
            float[] col = style == SubNet.STYLE_PINK ? PINK : style == SubNet.STYLE_CRIMSON ? CRIMSON : GT_BLUE;
            float fade = 1 - smooth(k);
            FxDraw.band(a, b, Math.max(0.3f, f.b * 2.6f), a.distance(b) * 0.35f, FxDraw.ENERGIA, FxDraw.styled(FxDraw.ENERGIA_FENDA, (int) (f.born * 7)), col,
                    0.95f * fade, false, false);
            return;
        }
        float[] col = style == SubNet.STYLE_PINK ? PINK : style == SubNet.STYLE_CRIMSON ? CRIMSON : GT_BLUE;
        float fade = 1 - smooth(k);
        // The cut itself is a torn rift drawn in the alpha pass above (Stark 2026-11-20: it was a glowing straight wire).
        FxDraw.billboard(new Vector3f(a).lerp(b, 0.5f), Math.max(1, f.b * 6), 0, FxDraw.SOFT, 0.1f, col, 0.35f * fade, true);
    }

    private static void impact(Fx f, Vec3 camera, float age, boolean glow) {
        if (!glow) {
            return;
        }
        float k = age / 14;
        float[] col = color((int) f.b);
        Vector3f c = rel(f.pos, camera);
        float fade = 1 - smooth(k);
        FxDraw.billboard(c, f.a * (0.6f + 1.2f * smooth(k * 2)), age * 0.05f, FxDraw.FLARE, 8 / 32f, col, 0.95f * fade, true);
        FxDraw.billboard(c, f.a * 1.6f, 0, FxDraw.SOFT, 0.6f, WHITE, 0.7f * (1 - smooth(k * 3)), true);
        FxDraw.billboard(c, f.a * (0.5f + 2.5f * smooth(k)), 0, FxDraw.RING, 0.12f, col, 0.7f * fade, true);
    }

    private static void beam(Fx f, Vec3 camera, float age, boolean glow) {
        float fade = 1 - smooth(age / 10);
        float[] col = color((int) f.b);
        Vector3f a = rel(f.pos, camera);
        Vector3f b = rel(f.pos.add(f.dir), camera);
        if (!glow) {
            // A living body of ki that swells and twists (Stark 2026-11-20: it was a white neon wire).
            FxDraw.band(a, b, Math.max(0.22f, f.a * 4), 0.3f, FxDraw.ENERGIA, FxDraw.styled(FxDraw.ENERGIA_KI, (int) (f.born * 3)), col, fade, false, false);
            return;
        }
        FxDraw.billboard(a, Math.max(0.5f, f.a * 9), 0, FxDraw.SOFT, 0.3f, col, 0.7f * fade, true);
        FxDraw.billboard(b, Math.max(0.6f, f.a * 12), 0, FxDraw.SOFT, 0.2f, col, 0.6f * fade, true);
    }

    private static float[] color(int c) {
        return switch (c) {
            case SubNet.COLOR_RED -> RED;
            case SubNet.COLOR_GOLD -> GOLD;
            default -> GT_BLUE;
        };
    }

    // ---------- Ichigo ----------
    // Ported from the Visualizador's Ichigo tab: the crescent with its curtain of light (getsugaBand), the echoes behind,
    // bits shed from the tips, the rip along the cut on a hit (not a round blast), the aura on the blade and the body.

    // ---------- Rukia ----------
    // Ported from the Visualizador's Rukia tab (v26+): 3D crystals of pixel ice (iceSpike), snow, cold mist, and the
    // ice over bodies in IceShell. Light never cuts off hard: everything fades in and out.

    // A crystal of ice: a six-sided spike from base toward dir, h tall, r wide at the base, each side lit on its own.
    static void iceSpike(Vector3f base, Vector3f dir, float h, float r, float spin, float op) {
        if (h <= 0.01f || op <= 0.002f) {
            return;
        }
        Vector3f d = new Vector3f(dir).normalize();
        Vector3f u = new Vector3f(d).cross(Math.abs(d.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize();
        Vector3f w = new Vector3f(d).cross(u);
        Vector3f tip = new Vector3f(base).add(new Vector3f(d).mul(h));
        Vector3f[] ring = new Vector3f[7];
        for (int k = 0; k < 7; k++) {
            float a = spin + k * Mth.TWO_PI / 6;
            ring[k] = new Vector3f(base).add(new Vector3f(u).mul(Mth.cos(a) * r)).add(new Vector3f(w).mul(Mth.sin(a) * r));
        }
        for (int k = 0; k < 6; k++) {
            Vector3f mid = new Vector3f(ring[k]).add(ring[k + 1]).mul(0.5f).sub(base).normalize();
            Vector3f n = new Vector3f(mid).mul(h).add(new Vector3f(d).mul(r)).normalize();
            float lit = 0.55f + 0.45f * Math.max(0, n.dot(0.37f, 0.86f, 0.28f));
            float[] col = {0.78f, 0.9f * lit, 1f};
            FxDraw.quad(ring[k], ring[k + 1], tip, tip, ICE, 1, col, 0.85f * op, false);
        }
    }

    // Fine snow falling round a spot.
    private static void snowfall(Vec3 c, float rad, float age, int n, float a, Vec3 camera) {
        if (a <= 0) {
            return;
        }
        for (int i = 0; i < n; i++) {
            float y = 7 - fract(age * (0.02f + hash(i, 121) * 0.02f) + hash(i, 122)) * 7;
            float x = (hash(i, 123) * 2 - 1) * rad + Mth.sin(age * 0.03f + i) * 0.4f;
            float z = (hash(i, 124) * 2 - 1) * rad;
            float edge = 1 - smooth((y - 5.5f) / 1.5f);
            FxDraw.billboard(rel(c.add(x, y, z), camera), 0.07f + hash(i, 125) * 0.06f, 0, FxDraw.SOFT, 0.8f, WHITE, 0.85f * a * edge, true);
        }
    }

    // A crystal of ice standing out of the ground for a while (where she stabs the ground before the Hakuren).
    private static void spike(Fx f, Vec3 camera, float age, boolean glow) {
        float k = smooth(age / 4) * (1 - smooth((age - f.b + 6) / 6));
        if (glow) {
            FxDraw.disk(rel(f.pos.add(0, 0.03, 0), camera), new Vector3f(0, 1, 0), 1.2f, FxDraw.SOFT, 0.2f, ICE_BLUE, 0.4f * k, true);
            for (int i = 0; i < 6; i++) {
                float ph = fract(age * 0.05f + hash(i, 141));
                FxDraw.billboard(rel(f.pos.add((hash(i, 142) - 0.5) * 0.5, ph * 1.4, (hash(i, 143) - 0.5) * 0.5), camera), 0.12f, 0, FxDraw.SOFT,
                        0.9f, WHITE, 0.9f * k * (1 - ph * 0.5f), true);
            }
            return;
        }
        Vec3 dir = f.dir.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : f.dir.normalize();
        iceSpike(rel(f.pos, camera), new Vector3f((float) dir.x, (float) dir.y, (float) dir.z), f.a * k, 0.14f, f.id, 1);
    }

    // The ground freezing round her (the Bankai): cracks running out, the ground turning to ice, crystals coming up,
    // then the wave of absolute zero (at Rukia.BANKAI_W) and white mist, all of it melting away at the end.
    private static void frost(Fx f, Vec3 camera, float age, boolean glow) {
        float wave = Rukia.BANKAI_W - Rukia.BANKAI_X - Rukia.BANKAI_FROST;
        float spread = smooth(age / 30);
        float fade = 1 - smooth((age - (f.b - 50)) / 50);
        float radius = f.a * spread;
        Vector3f c = rel(f.pos.add(0, 0.04, 0), camera);
        if (!glow) {
            // The ground turning to ice, block by block.
            int n = (int) Math.ceil(radius);
            Vec3 base = new Vec3(Math.floor(f.pos.x), f.pos.y + 0.03, Math.floor(f.pos.z));
            for (int ix = -n; ix <= n; ix++) {
                for (int iz = -n; iz <= n; iz++) {
                    double dx = ix + 0.5;
                    double dz = iz + 0.5;
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist > radius) {
                        continue;
                    }
                    float local = (float) Mth.clamp((radius - dist) / 2.5, 0, 1) * fade;
                    Vector3f q0 = rel(base.add(ix, 0, iz), camera);
                    Vector3f q1 = rel(base.add(ix + 1, 0, iz), camera);
                    Vector3f q2 = rel(base.add(ix + 1, 0, iz + 1), camera);
                    Vector3f q3 = rel(base.add(ix, 0, iz + 1), camera);
                    FxDraw.quad(q0, q1, q2, q3, ICE, 0.5f + 0.4999f * local, ICE_BLUE, 0.6f, false);
                }
            }
            // Cracks running out from her feet: real ice cracks with frost growing out of them (Stark 2026-11-20: they
            // were glowing straight wires).
            for (int i = 0; i < 14; i++) {
                float a = i / 14f * Mth.TWO_PI + hash(i, 104) * 0.3f;
                Vector3f[] pts = new Vector3f[7];
                pts[0] = new Vector3f(c).add(0, 0.01f, 0);
                for (int k = 1; k <= 6; k++) {
                    float r = k * f.a / 6.5f * smooth((age - k * 2) / 14) + k * 0.01f;
                    float ang = a + Mth.sin(k * 3 + i) * 0.25f;
                    pts[k] = new Vector3f(c).add(Mth.sin(ang) * r, 0.01f, Mth.cos(ang) * r);
                }
                FxDraw.band(pts, 0.9f, 0.6f, 0, FxDraw.RACHA, FxDraw.styled(FxDraw.RACHA_GELO, i * 5 + 1), ICE_BLUE, 0.9f * fade, false, true);
            }
            for (int i = 0; i < 40; i++) {
                float a = hash(i, 101) * Mth.TWO_PI;
                float r = 1.5f + hash(i, 102) * (f.a - 2);
                float k = smooth((age - 5 - r * 2) / 10) * fade;
                iceSpike(new Vector3f(c).add(Mth.sin(a) * r, -0.05f, Mth.cos(a) * r), new Vector3f(Mth.sin(a) * 0.3f, 1, Mth.cos(a) * 0.3f),
                        (0.2f + hash(i, 103) * 0.7f) * k, 0.14f, i, 1);
            }
            if (age >= wave && age < wave + 50) {
                float a = age - wave;
                for (int j = 0; j < 16; j++) {
                    float ang = j / 16f * Mth.TWO_PI;
                    float r = f.a * (1 - (1 - Math.min(1, a / 18)) * (1 - Math.min(1, a / 18)));
                    FxDraw.billboard(new Vector3f(c).add(Mth.sin(ang) * r, 0.6f, Mth.cos(ang) * r), 2.4f, j, FxDraw.SMOKE, 0.2f, MIST,
                            0.5f * (1 - a / 50), false);
                }
            }
            return;
        }
        FxDraw.disk(c, new Vector3f(0, 1, 0), radius * 2.1f, FxDraw.SOFT, 0.05f, PALE, 0.3f * fade, true);
        if (age >= wave && age < wave + 50) {
            float a = age - wave;
            float r = f.a * (1 - (1 - Math.min(1, a / 18)) * (1 - Math.min(1, a / 18)));
            FxDraw.disk(new Vector3f(c).add(0, 0.5f, 0), new Vector3f(0, 1, 0), 2 + r * 2, FxDraw.RING, 0.2f, WHITE, 1 - a / 50, true);
            if (f.hitAt < -50) {
                f.hitAt = 0;
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.player.position().distanceTo(f.pos) < f.a * 2) {
                    ScreenFx.flash(0xEAF6FF, 0.45f, 10);
                    ScreenShake.start(0.5f, 16);
                }
            }
        }
        snowfall(f.pos, f.a * 0.85f, age, 220, smooth(age / 20) * fade, camera);
    }

    // The flat look of the ice over a body (IceShell, when the shader can't be used).
    // The six faces of a box cut into quads of about half a block, each filled from the bottom up to `fill` (0..1 of
    // the box's height), or, with fill < 0, dissolving cell by cell (`left` of it remaining).
    static void iceBox(AABB box, Vec3 camera, float fill, float left, int seed) {
        float[] col = {0.75f + 0.02f * (seed % 7), 0.9f, 1f};
        double h = box.getYsize();
        double fillY = box.minY + h * Math.max(0, fill);
        Vec3[][] faces = {
            {new Vec3(box.minX, box.minY, box.minZ), new Vec3(box.maxX, box.minY, box.minZ), new Vec3(0, 1, 0)},
            {new Vec3(box.maxX, box.minY, box.maxZ), new Vec3(box.minX, box.minY, box.maxZ), new Vec3(0, 1, 0)},
            {new Vec3(box.minX, box.minY, box.maxZ), new Vec3(box.minX, box.minY, box.minZ), new Vec3(0, 1, 0)},
            {new Vec3(box.maxX, box.minY, box.minZ), new Vec3(box.maxX, box.minY, box.maxZ), new Vec3(0, 1, 0)},
        };
        for (Vec3[] face : faces) {
            Vec3 a = face[0];
            Vec3 across = face[1].subtract(a);
            int nx = Math.max(1, (int) Math.round(across.length() / 0.5));
            int ny = Math.max(1, (int) Math.round(h / 0.5));
            for (int ix = 0; ix < nx; ix++) {
                for (int iy = 0; iy < ny; iy++) {
                    double y0 = box.minY + h * iy / ny;
                    double y1 = box.minY + h * (iy + 1) / ny;
                    float param;
                    if (fill < 0) {
                        param = 0.5f + 0.4999f * left;
                    } else {
                        if (fillY <= y0) {
                            continue;
                        }
                        float local = (float) Mth.clamp((fillY - y0) / (y1 - y0), 0, 1);
                        param = Math.min(0.4999f, local * 0.5f);
                    }
                    Vec3 p0 = a.add(across.scale(ix / (double) nx));
                    Vec3 p1 = a.add(across.scale((ix + 1) / (double) nx));
                    // uv (0,0) top-left, v = 1 at the bottom.
                    Vector3f q0 = rel(new Vec3(p0.x, y1, p0.z), camera);
                    Vector3f q1 = rel(new Vec3(p1.x, y1, p1.z), camera);
                    Vector3f q2 = rel(new Vec3(p1.x, y0, p1.z), camera);
                    Vector3f q3 = rel(new Vec3(p0.x, y0, p0.z), camera);
                    FxDraw.quad(q0, q1, q2, q3, ICE, param, col, 0.9f, false);
                }
            }
        }
        if (fill >= 0.98f || fill < 0) {
            Vector3f q0 = rel(new Vec3(box.minX, box.maxY, box.minZ), camera);
            Vector3f q1 = rel(new Vec3(box.maxX, box.maxY, box.minZ), camera);
            Vector3f q2 = rel(new Vec3(box.maxX, box.maxY, box.maxZ), camera);
            Vector3f q3 = rel(new Vec3(box.minX, box.maxY, box.maxZ), camera);
            FxDraw.quad(q0, q1, q2, q3, ICE, fill < 0 ? 0.5f + 0.4999f * left : 0.9999f, col, 0.9f, false);
        }
    }

    // ---------- Urahara ----------

    private static void shield(Fx f, Vec3 camera, float age, double now, float out, boolean glow) {
        if (!glow) {
            return;
        }
        float pop = smooth(age / 4);
        float size = Math.max(1, f.c) * (0.7f + 0.3f * pop);
        float hit = (float) Mth.clamp(1 - (now - f.hitAt) / 14, 0, 1);
        float[] col = CRIMSON;
        Vec3 d = new Vec3(f.dir.x, 0, f.dir.z);
        d = d.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : d.normalize();
        Vec3 sideW = d.cross(new Vec3(0, 1, 0)).normalize();
        Vector3f c = rel(f.pos, camera);
        Vector3f s = new Vector3f((float) sideW.x, 0, (float) sideW.z).mul(size * 0.5f);
        Vector3f up = new Vector3f(0, size * 0.5f, 0);
        float param = 0.5f + 0.49f * hit;
        float op = out * pop * (0.85f + 0.15f * hit);
        FxDraw.quad(new Vector3f(c).sub(s).add(up), new Vector3f(c).add(s).add(up), new Vector3f(c).add(s).sub(up), new Vector3f(c).sub(s).sub(up),
                BARRIER, param, col, op, true);
        FxDraw.billboard(c, size * 1.5f, 0, FxDraw.SOFT, 0.05f, col, 0.15f * op + 0.4f * hit, true);
    }

    // ---------- helpers ----------

    private static Vector3f rel(Vec3 world, Vec3 camera) {
        return new Vector3f((float) (world.x - camera.x), (float) (world.y - camera.y), (float) (world.z - camera.z));
    }

    private static float hash(int i, int salt) {
        int h = i * 374761393 + salt * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    private static float fract(float x) {
        return x - (float) Math.floor(x);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }
}
