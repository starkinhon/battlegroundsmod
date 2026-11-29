// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.CargaFx.*;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Saibaman's Agarrão Explosivo, the approved preview line by line (forja/cargas-db/sb, sb_prop_fx.js, approved as it
// is on 2026-11-29): no green aura. Clinging on, it swells like a bomb (up to 28% bigger, a pulse at each beat), acid
// bubbles grow and pop on its body (a ring and drops, a puff of steam) more and more, and the fuse flashes: green inside,
// a white-green burst at the top of each beat, a little green light on the place.
final class CargaSaibaman extends CargaFx.Fx {
    private static final float[] ACID = {0.42f, 0.95f, 0.3f};
    private static final float[] ACID_HOT = {0.85f, 1f, 0.7f};
    private static final float[] STEAM = {0.8f, 0.95f, 0.75f};
    private static final float[] AMB = {0.45f, 1f, 0.35f};
    private static final float[] GLOW = {0.75f, 1f, 0.6f};

    private static final class Bubble {
        Vec3 p;
        float size;
        int age;
        int life;
    }

    private static final class Pop {
        Vec3 p;
        float r;
        int age;
    }

    private static final class Drop {
        Vec3 p;
        Vec3 prev;
        Vec3 v;
        int age;
        int life;
        float s;
        boolean drop;
    }

    private float k;
    private float beat;
    private boolean done;
    private float glow;
    private float glowPrev;
    private float amb;
    private float ambPrev;
    private float sw;
    private float swPrev;
    private Vec3 center;
    private final List<Bubble> bubbles = new ArrayList<>();
    private final List<Pop> pops = new ArrayList<>();
    private final List<Drop> puffs = new ArrayList<>();

    @Override
    void receive(Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (c >= 2) {
            done = true;
            return;
        }
        k = Math.max(0, a);
        beat = b;
    }

    private Vec3 surf(LivingEntity c) {
        float sc = c.getBbHeight() / 1.8f * (1 + sw), a = RANDOM.nextFloat() * TAU, y = 0.25f + RANDOM.nextFloat() * 1.1f;
        float rr = (y > 1.0f ? 0.34f : 0.3f) * sc;
        return c.position().add(Math.cos(a) * rr, y * sc, Math.sin(a) * rr);
    }

    @Override
    boolean tick() {
        glowPrev = glow;
        ambPrev = amb;
        swPrev = sw;
        if (!done && ScreenFx.now() - heard > 6) {
            done = true;
        }
        LivingEntity c = body();
        if (done || c == null) {
            return true;
        }
        center = c.position().add(0, c.getBbHeight() / 2, 0);
        float pk = (float) Math.pow(beat, 6);
        // it swells like a bomb, with a pulse at each beat
        sw += (0.28f * k + 0.07f * beat * (0.4f + 0.6f * k) - sw) * 0.5f;
        // the fuse: green inside, a white-green flash at the top of each beat
        glow = 0.1f + 0.25f * k + 0.6f * pk;
        amb = 0.15f + 0.35f * k + 0.5f * pk;
        // acid bubbles born on the body, more and more
        if (RANDOM.nextFloat() < 0.4f + 0.6f * k) {
            for (int i = 0; i < 1 + Math.round(2 * k); i++) {
                Bubble b = new Bubble();
                b.p = surf(c);
                b.size = 0.08f + 0.12f * RANDOM.nextFloat() * (0.6f + 0.6f * k);
                b.life = 6 + rndInt(7);
                bubbles.add(b);
            }
        }
        for (Bubble b : bubbles) {
            b.age++;
            if (b.age >= b.life) {
                // it pops: a ring and drops
                Pop p = new Pop();
                p.p = b.p;
                p.r = b.size;
                pops.add(p);
                for (int j = 0; j < 3; j++) {
                    Drop d = new Drop();
                    d.p = d.prev = b.p;
                    d.v = randomVec().scale(0.05).add(0, 0.03, 0);
                    d.life = 6 + rndInt(4);
                    d.s = 0.03f;
                    d.drop = true;
                    puffs.add(d);
                }
                Drop st = new Drop();
                st.p = st.prev = b.p;
                st.v = new Vec3((RANDOM.nextFloat() - 0.5) * 0.02, 0.05 + 0.03 * RANDOM.nextFloat(), (RANDOM.nextFloat() - 0.5) * 0.02);
                st.life = 10 + rndInt(6);
                st.s = 0.12f + 0.1f * RANDOM.nextFloat();
                puffs.add(st);
            }
        }
        bubbles.removeIf(b -> b.age >= b.life);
        for (Pop p : pops) {
            p.age++;
        }
        pops.removeIf(p -> p.age >= 4);
        for (Drop d : puffs) {
            d.prev = d.p;
            d.age++;
            d.p = d.p.add(d.v);
            d.v = d.drop ? d.v.add(0, -0.02, 0) : d.v.scale(0.93);
        }
        puffs.removeIf(d -> d.age >= d.life);
        return false;
    }

    @Override
    float scale(float partial) {
        return 1 + swPrev + (sw - swPrev) * partial;
    }

    @Override
    float fill(float partial) {
        return glowPrev + (glow - glowPrev) * partial;
    }

    @Override
    float[] fillColor() {
        return GLOW;
    }

    @Override
    GokuFx.Light light(float partial) {
        return center == null ? null : new GokuFx.Light(center, AMB, ambPrev + (amb - ambPrev) * partial, 4 + 2 * k, 0.1f, 0);
    }

    @Override
    void draw(Vec3 camera, float partial, boolean render) {
        if (!render) {
            return;
        }
        for (Bubble b : bubbles) {
            float kk = (b.age + partial) / b.life, s = b.size * (0.3f + 0.7f * easeOut(kk));
            Vector3f p = rel(b.p, camera);
            puff(p, s * 2, ACID, 0.95f);
            blob(p, s * 3, ACID, 0.3f);
        }
        for (Pop p : pops) {
            float kk = (p.age + partial) / 4;
            ring(rel(p.p, camera), p.r * (1 + 1.6f * kk), ACID_HOT, 1 - kk, 0.3f);
        }
        for (Drop d : puffs) {
            float kk = (d.age + partial) / d.life;
            Vector3f q = rel(d.prev.lerp(d.p, partial), camera);
            if (d.drop) {
                Vector3f v = new Vector3f((float) d.v.x, (float) d.v.y, (float) d.v.z);
                if (v.lengthSquared() > 1.0E-8f) {
                    band(q, at(q, v.normalize(), -0.08f), 0.02f, 0.008f, ACID, 1 - kk, BOLT);
                }
            } else {
                puff(q, d.s * (1 + 1.5f * kk), STEAM, 0.6f * (1 - kk));
            }
        }
    }
}
