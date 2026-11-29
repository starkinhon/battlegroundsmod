// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.CargaFx.*;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Freeza's Supernova, the approved preview line by line (forja/cargas-db/fz, fz_prop_fx.js, Stark 2026-11-29 "muito
// bonita ja"): no pink aura. The ball lights the world red (a wide light growing with it, going along when it flies),
// arcs of fire (prominences) rise from the sun's rim and fall back, the air shimmers under it, and embers rise from the
// ground under Freeza to the ball. The arrival stays the approved dome (DbFx/FzFx).
final class CargaFreeza extends CargaFx.Fx {
    private static final float[] EDGE = {1f, 0.42f, 0.1f};
    private static final float[] AMB = {1f, 0.4f, 0.16f};
    private static final float[] EMBER = {1f, 0.6f, 0.2f};

    private static final class Loop {
        Vector3f n;
        Vector3f side;
        float span;
        float h;
        int age;
        int life;
        float w;
    }

    private static final class Ember {
        Vec3 p;
        Vec3 prev;
        Vec3 v;
        int age;
        int life;
        boolean dead;
    }

    private Vec3 pos;
    private Vec3 prev;
    private float r;
    private float rPrev;
    private float g;
    private Vec3 base;
    private int thrown = -1;
    private int landed = -1;
    private float amb;
    private float ambPrev;
    private final List<Loop> loops = new ArrayList<>();
    private final List<Ember> embers = new ArrayList<>();

    @Override
    void receive(Vec3 p, Vec3 dir, float a, float b, float c) {
        base = dir;
        rPrev = pos == null ? a : r;
        prev = pos == null ? p : pos;
        pos = p;
        r = a;
        g = Mth.clamp(b, 0, 1);
        if (c >= 1 && thrown < 0) {
            thrown = age;
        }
        if (c >= 2 && landed < 0) {
            landed = age;
        }
    }

    // An arc: two feet on the surface and its belly out, rising and falling back; born on the rim the camera sees.
    private void addLoop() {
        Vec3 cam = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f view = rel(cam, pos);
        if (view.lengthSquared() < 1.0E-6f) {
            view.set(0, 0, 1);
        }
        view.normalize();
        Vector3f[] uw = frame(view);
        float a0 = RANDOM.nextFloat() * TAU;
        Vector3f n = new Vector3f(uw[0]).mul(Mth.cos(a0)).add(new Vector3f(uw[1]).mul(Mth.sin(a0))).add(new Vector3f(view).mul((RANDOM.nextFloat() - 0.5f) * 0.5f)).normalize();
        Vector3f[] tb = frame(n);
        float ang = RANDOM.nextFloat() * TAU;
        Loop l = new Loop();
        l.n = n;
        l.side = new Vector3f(tb[0]).mul(Mth.cos(ang)).add(new Vector3f(tb[1]).mul(Mth.sin(ang))).normalize();
        l.span = 0.25f + 0.35f * RANDOM.nextFloat();
        l.h = 0.35f + 0.6f * RANDOM.nextFloat();
        l.life = 14 + rndInt(12);
        l.w = 0.015f + 0.02f * RANDOM.nextFloat();
        loops.add(l);
    }

    @Override
    boolean tick() {
        if (pos == null) {
            return true;
        }
        if (landed < 0 && ScreenFx.now() - heard > 6) {
            landed = age;
        }
        boolean charging = thrown < 0;
        if (landed < 0) {
            int want = Math.round(1 + 5 * g);
            if (loops.size() < want && RANDOM.nextFloat() < 0.35f + 0.5f * g) {
                addLoop();
            }
            // embers rising from the ground under him to the ball (only while it charges)
            if (charging && base != null) {
                for (int i = 0; i < Math.round(1 + 4 * g); i++) {
                    if (RANDOM.nextFloat() > 0.3f + 0.7f * g) {
                        continue;
                    }
                    float a = RANDOM.nextFloat() * TAU, rr = 1 + RANDOM.nextFloat() * (3 + 5 * g);
                    Ember e = new Ember();
                    e.p = e.prev = new Vec3(base.x + Mth.cos(a) * rr, base.y + 0.1, base.z + Mth.sin(a) * rr);
                    e.v = new Vec3((RANDOM.nextFloat() - 0.5) * 0.04, 0.06 + 0.06 * RANDOM.nextFloat(), (RANDOM.nextFloat() - 0.5) * 0.04);
                    e.life = 22 + rndInt(20);
                    embers.add(e);
                }
            }
        }
        for (Loop l : loops) {
            l.age++;
        }
        loops.removeIf(l -> l.age >= l.life);
        for (Ember e : embers) {
            e.prev = e.p;
            e.age++;
            // pulled slowly to the ball, swaying
            Vec3 to = pos.subtract(e.p);
            double d = to.length();
            e.v = e.v.add(to.scale(0.004 / Math.max(1, d * 0.2))).add((RANDOM.nextFloat() - 0.5) * 0.02, 0, (RANDOM.nextFloat() - 0.5) * 0.02).scale(0.97);
            e.p = e.p.add(e.v);
            if (d < r * 0.95) {
                e.dead = true;
            }
        }
        embers.removeIf(e -> e.dead || e.age >= e.life);
        ambPrev = amb;
        int since = landed >= 0 ? age - landed : -1;
        float target = since >= 0 ? Math.max(0, 1 - since / 6f) : 0.12f + 0.88f * g;
        amb += (target - amb) * 0.3f;
        return since > 10;
    }

    @Override
    GokuFx.Light light(float partial) {
        if (pos == null) {
            return null;
        }
        // the sun's light: strong, wide, turning everything round it red
        return new GokuFx.Light(prev.lerp(pos, partial), AMB, ambPrev + (amb - ambPrev) * partial, 6 + 26 * g, 0.3f, 0);
    }

    @Override
    void draw(Vec3 camera, float partial, boolean render) {
        if (!render || pos == null || landed >= 0) {
            return;
        }
        Vector3f c = lerp(prev, pos, partial, camera);
        float rad = rPrev + (r - rPrev) * partial;
        // heat: the air shimmers under the ball
        if (thrown < 0 && g > 0.15f && base != null) {
            DbFx.warp(rel(new Vec3(c.x + camera.x, base.y + 1.2, c.z + camera.z), camera), 3 + 4 * g, 0.5f * g, 0, age + partial, null);
        }
        for (Loop l : loops) {
            float k = (l.age + partial) / l.life, rise = Mth.sin(Mth.PI * Math.min(1, k * 1.15f));
            int n = 12;
            float a0 = l.span * (0.4f + 0.6f * easeOut(Math.min(1, k * 2)));
            Vector3f prevQ = null;
            for (int i = 0; i <= n; i++) {
                float s = i / (float) n, ang = (s - 0.5f) * 2 * a0, bulge = 1 + l.h * rise * Mth.sin(Mth.PI * s);
                Vector3f d = new Vector3f(l.n).mul(Mth.cos(ang)).add(new Vector3f(l.side).mul(Mth.sin(ang))).normalize();
                Vector3f q = at(c, d, rad * bulge);
                if (prevQ != null) {
                    float w = rad * l.w * (0.5f + 0.5f * Mth.sin(Mth.PI * s)) * (0.4f + 0.6f * g);
                    band(prevQ, q, w, w, EDGE, (0.4f + 0.6f * g) * (1 - smooth((k - 0.7f) / 0.3f)), BOLT);
                }
                prevQ = q;
            }
        }
        for (Ember e : embers) {
            float k = (e.age + partial) / e.life;
            Vector3f q = rel(e.prev.lerp(e.p, partial), camera);
            Vector3f d = new Vector3f((float) e.v.x, (float) e.v.y, (float) e.v.z);
            if (d.lengthSquared() < 1.0E-8f) {
                continue;
            }
            band(q, at(q, d.normalize(), -0.25f), 0.025f, 0.008f, EMBER, Mth.sin(Mth.PI * Math.min(1, k * 1.3f)), BOLT);
        }
    }
}
