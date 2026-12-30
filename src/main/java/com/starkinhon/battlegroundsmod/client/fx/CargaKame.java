// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.CargaFx.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Master Roshi's Max Power, the approved preview line by line (forja/cargas-db/km, km_prop_fx.js v2, Stark 2026-11-29
// "perfeitinho... como o mestre Kame deve ser"): no blue aura. Steam rises from his shoulders, nape and head (the mod's
// own smoke), each pump of the swell (ticks 1, 8 and 15, then a weaker one every 26 while he waits) throws a ring of dust
// over the ground and a puff of steam, and his body throbs (6% bigger for a moment). The Kamehameha Max's charge is
// Goku's own, thinner and shorter (GokuFx, the "thin" charge), as Stark asked; when it fires the steam is swept back.
final class CargaKame extends CargaFx.Fx {
    private static final float[] STEAM = {0.93f, 0.94f, 0.97f};
    private static final float[] DUST_PUFF = {0.62f, 0.55f, 0.46f};
    private static final float[] DUST_RING = {0.6f, 0.52f, 0.42f};

    private static final class Puff {
        boolean ring;
        float rot;
        Vec3 p;
        Vec3 prev;
        Vec3 v;
        Vec3 o;
        float ang;
        float r0;
        float r1;
        float s0;
        float s1;
        int age;
        int life;
        float[] col;
    }

    private static final class Ring {
        Vec3 o;
        float s;
        float scale;
        int age;
        float seed;
    }

    // 0 swollen, 1 cupping the Kamehameha Max, 2 fired
    private int phase;
    private boolean ending;
    private double ground;
    private float throb;
    private float throbPrev;
    private final List<Puff> puffs = new ArrayList<>();
    private final List<Ring> rings = new ArrayList<>();
    private float pumpWanted;

    @Override
    void receive(Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (c >= 2) {
            ending = true;
            return;
        }
        ground = dir.x;
        int was = phase;
        phase = (int) a;
        if (phase == 2 && was != 2) {
            fire();
        }
        if (b > 0) {
            pumpWanted = b;
        }
    }

    // The steam is swept back by the shot.
    private void fire() {
        LivingEntity c = body();
        Vec3 hm = c != null ? c.position().add(0, c.getBbHeight() * 0.55, 0) : null;
        for (Puff p : puffs) {
            if (!p.ring && hm != null) {
                Vec3 o = p.p.subtract(hm);
                o = new Vec3(o.x, 0, o.z);
                o = o.lengthSqr() < 1.0E-6 ? Vec3.ZERO : o.normalize();
                p.v = o.scale(0.12 + 0.12 * RANDOM.nextFloat()).add(0, 0.06 + 0.05 * RANDOM.nextFloat(), 0);
                p.life = Math.min(p.life, p.age + 10);
            }
        }
    }

    // Shoulders, nape and the top of the head.
    private Vec3 bodyPoint(LivingEntity c) {
        Vec3 l = flatLook(c), s = sideOf(l);
        float sc = c.getScale(), h = c.getBbHeight(), r = RANDOM.nextFloat();
        float side, up;
        if (r < 0.6f) {
            side = (RANDOM.nextFloat() < 0.5f ? -1 : 1) * (0.28f + 0.14f * RANDOM.nextFloat());
            up = 0.74f;
        } else if (r < 0.85f) {
            side = (RANDOM.nextFloat() - 0.5f) * 0.3f;
            up = 0.98f;
        } else {
            side = (RANDOM.nextFloat() - 0.5f) * 0.5f;
            up = 0.55f + 0.2f * RANDOM.nextFloat();
        }
        return c.position().add(s.scale(side * sc)).add(l.scale((RANDOM.nextFloat() - 0.6) * 0.3 * sc)).add(0, up * h, 0);
    }

    private void steam(LivingEntity c, int n, boolean strong) {
        float sc = c.getScale();
        for (int i = 0; i < n; i++) {
            Puff p = new Puff();
            p.p = bodyPoint(c);
            Vec3 out = p.p.subtract(c.position().x, p.p.y, c.position().z);
            out = out.lengthSqr() < 1.0E-6 ? Vec3.ZERO : out.normalize();
            p.prev = p.p;
            p.rot = RANDOM.nextFloat() * TAU;
            p.v = out.scale(0.02 + 0.03 * RANDOM.nextFloat()).add(0, 0.035 + 0.04 * RANDOM.nextFloat() + (strong ? 0.03 : 0), 0);
            p.s0 = (0.08f + 0.06f * RANDOM.nextFloat()) * sc;
            p.s1 = (0.22f + 0.2f * RANDOM.nextFloat() + (strong ? 0.12f : 0)) * sc;
            p.life = 16 + rndInt(10);
            p.col = STEAM;
            puffs.add(p);
        }
    }

    private void pump(LivingEntity c, float s) {
        float sc = c.getScale();
        int n = 18;
        throb = 1;
        Ring r = new Ring();
        r.o = c.position();
        r.s = s;
        r.scale = sc;
        r.seed = RANDOM.nextFloat() * 10;
        rings.add(r);
        for (int i = 0; i < n; i++) {
            Puff p = new Puff();
            p.ring = true;
            p.rot = RANDOM.nextFloat() * TAU;
            p.o = c.position();
            p.ang = (i + RANDOM.nextFloat() * 0.6f) / n * TAU;
            p.r0 = 0.35f * sc;
            p.r1 = (1.6f + 1.6f * s) * (0.8f + 0.4f * RANDOM.nextFloat());
            p.p = p.o;
            p.prev = p.o;
            p.s0 = 0.2f * (0.6f + 0.6f * s);
            p.s1 = 0.5f * (0.6f + 0.6f * s) * (0.8f + 0.4f * RANDOM.nextFloat());
            p.life = 12 + rndInt(5);
            p.col = DUST_PUFF;
            puffs.add(p);
        }
        steam(c, Math.round(3 + 5 * s), true);
    }

    @Override
    boolean tick() {
        throbPrev = throb;
        throb *= 0.6f;
        LivingEntity c = body();
        if (!ending && ScreenFx.now() - heard > 8) {
            ending = true;
        }
        if (!ending && c != null) {
            // the swell's pumps (the server keeps their clock), then steam: a lot while swelling, a thread after, pulled to
            // the hands while cupping
            if (pumpWanted > 0) {
                pump(c, pumpWanted);
                pumpWanted = 0;
            }
            boolean cupping = phase == 1;
            float rate = cupping ? 0.5f : age < 22 ? 1.2f : 0.4f;
            int n = (int) Math.floor(rate) + (RANDOM.nextFloat() < rate % 1 ? 1 : 0);
            if (phase < 2) {
                steam(c, n, false);
            }
        }
        for (Puff p : puffs) {
            p.prev = p.p;
            p.age++;
            if (p.ring) {
                float k = easeOut(p.age / (float) p.life), r = p.r0 + (p.r1 - p.r0) * k;
                double y = Math.max(ground, p.o.y - 1) + 0.15 + 0.25 * k;
                p.p = new Vec3(p.o.x + Math.cos(p.ang) * r, y, p.o.z + Math.sin(p.ang) * r);
            } else {
                p.p = p.p.add(p.v);
                p.v = p.v.scale(0.94).add(0, 0.003, 0);
            }
        }
        puffs.removeIf(p -> p.age >= p.life);
        for (Ring r : rings) {
            r.age++;
        }
        rings.removeIf(r -> r.age >= 26);
        return ending && puffs.isEmpty() && rings.isEmpty();
    }

    // The new look (fx/ult/AtoForca and AtoKameMax) has its own steam, dust and throb.
    private boolean novo() {
        return com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet.KAME_MAX, id);
    }

    @Override
    float scale(float partial) {
        if (novo()) {
            return 1;
        }
        return 1 + 0.06f * (throbPrev + (throb - throbPrev) * partial);
    }

    // The mod's smoke (the souls_vfx smoke of the explosions and KiMesh's dust ring on the ground) in place of drawn puffs.
    @Override
    void draw(Vec3 camera, float partial, boolean render) {
        if (novo()) {
            return;
        }
        for (Ring r : rings) {
            float a = r.age + partial, max = (2.2f + 2.0f * r.s) * r.scale;
            DbFx.dustRing(rel(new Vec3(r.o.x, ground, r.o.z), camera), max * 0.86f * easeOut(a / 14), max, clamp(a / 26, 0, 1), DUST_RING, r.seed);
        }
        if (render) {
            return;
        }
        List<Object[]> list = new ArrayList<>();
        for (Puff p : puffs) {
            Vec3 q = p.prev.lerp(p.p, partial);
            list.add(new Object[] {p, q, q.distanceToSqr(camera)});
        }
        list.sort(Comparator.comparingDouble(o -> -(double) o[2]));
        for (Object[] o : list) {
            Puff p = (Puff) o[0];
            Vec3 q = (Vec3) o[1];
            float k = (p.age + partial) / p.life, e = easeOut(k);
            float size = (p.s0 + (p.s1 - p.s0) * e) * (p.ring ? 2.6f : 2.4f);
            float al = smooth((p.age + partial) / 3) * (1 - smooth((k - 0.5f) / 0.5f)) * (p.ring ? 0.75f : 0.6f);
            DbFx.bb(rel(q, camera), size, p.rot + (p.age + partial) * 0.04f, FxDraw.SMOKE, 0.1f + 0.7f * k, p.col, al, false);
        }
    }
}
