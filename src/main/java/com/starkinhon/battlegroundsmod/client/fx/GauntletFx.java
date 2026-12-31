// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.challenge.GauntletLuta;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient.Heroi;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient.Luta;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// What each Gauntlet's fight puts in the world, on top of the villain's own blows: Bills' sun growing in the sky (it is the
// clock), the meteor that can be held back, whoever is dreaming under the moon, the shrine that opens on a crowd, and where a
// fallen hero comes back. The server says where it all stands (challenge/GauntletLuta.send).
public final class GauntletFx {
    record Shrine(Vec3 at, float yaw) {
    }

    // The sun, in blocks: as it starts, and how much more when the time is up.
    private static final float SUN = 5, SUN_MORE = 21, SUN_UP = 21;
    private static final int RISE = 40;
    private static final float[] RED = {1f, .16f, .10f}, BLOOD = {.62f, .03f, .03f}, WHITE = {1, 1, 1}, SOUL = {.55f, .86f, 1f}, GOLD = {1f, .82f, .36f}, MOON = {1f, .30f, .28f},
            BARK = {.90f, .88f, .80f};

    // where the shrine is, and until when it goes on sinking after it closed
    private static Vec3 shrineAt;
    private static float shrineYaw;
    private static double shrineBorn, shrineEnd = -1;
    // the burst of a meteor that was held
    private static Vec3 burst;
    private static double burstAt;

    private GauntletFx() {
    }

    private static double now() {
        return ScreenFx.now();
    }

    public static void sync(Luta before, Luta now) {
        if (now.meteoro() != null) {
            Vec3 end = now.meteoro();
            if (now.meteoroFim() == 0 && (before == null || before.meteoro() == null || before.meteoroN() != now.meteoroN())) {
                Vec3 side = end.subtract(now.meio()).multiply(1, 0, 1).normalize();
                MeteorRenderer.start("madara.meteoro", false, end.add(side.x * 46, 118, side.z * 46), end, -now.meteoroT(), now.meteoroD());
            } else if (now.meteoroFim() == 1 && before != null && before.meteoroFim() == 0) {
                burst = MeteorRenderer.where(end);
                burstAt = now();
                MeteorRenderer.stop(end);
            }
        }
        boolean open = now.golpe() == GauntletLuta.SANTUARIO, was = before != null && before.golpe() == GauntletLuta.SANTUARIO;
        if (open && !was) {
            Entity v = GauntletClient.vilao();
            shrineYaw = v == null ? 0 : v.getYRot();
            // at his back
            shrineAt = now.golpeOnde().subtract(Vec3.directionFromRotation(0, shrineYaw).scale(15));
            shrineBorn = now() - now.golpeT();
            shrineEnd = -1;
        } else if (was && !open) {
            shrineEnd = now();
        }
    }

    static boolean active() {
        return GauntletClient.luta() != null;
    }

    // Santuário Malevolente comes out of the ground behind him, and goes back into it.
    static Shrine shrine() {
        if (shrineAt == null) {
            return null;
        }
        double t = now();
        if (GauntletClient.luta() == null || shrineEnd >= 0 && t - shrineEnd > RISE || t < shrineBorn - 5) {
            shrineAt = null;
            return null;
        }
        float up = Mth.clamp((float) (t - shrineBorn) / RISE, 0, 1);
        up = 1 - (1 - up) * (1 - up) * (1 - up);
        if (shrineEnd >= 0) {
            float down = (float) (t - shrineEnd) / RISE;
            up *= 1 - down * down;
        }
        return new Shrine(shrineAt.add(0, -30 * (1 - up), 0), shrineYaw);
    }

    static void render(Vec3 camera, double now, float partial) {
        Luta l = GauntletClient.luta();
        if (l == null) {
            burst = null;
            return;
        }
        float more = GauntletClient.mais(), t = (float) (now % 100_000);
        if (l.vilao().equals("bills")) {
            sun(l, camera, t, partial, more);
        }
        if (l.golpe() == GauntletLuta.SANTUARIO) {
            santuario(l, camera, t, more);
        }
        if (l.golpe() == GauntletLuta.SHINRA && !l.abriu()) {
            reach(l, camera, (float) GauntletLuta.PUSH, t, more);
        }
        if (l.meteoro() != null && l.meteoroFim() == 0) {
            under(l, camera, t);
        }
        if (burst != null) {
            broken(camera, (float) (now - burstAt));
        }
        for (int k = 0; k < l.herois().size(); k++) {
            Heroi h = l.herois().get(k);
            if (h.onde() != null && !h.fora()) {
                soul(h.onde(), camera, Math.max(0, h.volta()), t + k * 37);
            }
            Entity e = h.sonho() >= 0 ? GauntletClient.corpo(k) : null;
            if (e != null) {
                dream(e.getPosition(partial), camera, h.sonho(), e.getBbHeight(), e.getId(), t);
            }
        }
    }

    private static Vector3f v(Vec3 a) {
        return a.toVector3f();
    }

    // ---- Bills

    private static void sun(Luta l, Vec3 camera, float t, float partial, float more) {
        float gone = 1 - Mth.clamp((l.resta() - more) / Math.max(1, l.total()), 0, 1), r = SUN + SUN_MORE * gone * (.55f + .45f * gone);
        Vec3 at = l.meio().add(0, SUN_UP + r, 0);
        EsferaRenderer.drawSun(v(at.subtract(camera)), null, r, t, 77);
        Entity b = l.golpe() == GauntletLuta.DEDO ? GauntletClient.vilao() : null;
        if (b == null) {
            return;
        }
        // the finger feeding it: stronger the longer nobody stops him
        float k = Mth.clamp((l.golpeT() + more) / Math.max(1, l.golpeD()), 0, 1);
        Vec3 hand = b.getPosition(partial).add(0, b.getBbHeight() * 1.18, 0), to = at.subtract(at.subtract(hand).normalize().scale(r * .9));
        Vector3f a = v(hand.subtract(camera)), z = v(to.subtract(camera));
        FxDraw.ribbon(a, z, .35f + 1.1f * k, FxDraw.BEAM, .4f, GOLD, .35f + .4f * k, true);
        FxDraw.ribbon(a, z, .10f + .28f * k, FxDraw.BEAM, .9f, WHITE, .8f, true);
        for (int i = 0; i < 9; i++) {
            float u = (t * .035f + i / 9f) % 1;
            FxDraw.billboard(new Vector3f(a).lerp(z, u), .5f + 1.3f * k * u, t * .1f + i, FxDraw.FLARE, .3f, GOLD, .7f * Mth.sin(u * Mth.PI), true);
        }
        FxDraw.billboard(a, .8f + 1.8f * k, 0, FxDraw.SOFT, .4f, GOLD, .9f, true);
        FxDraw.billboard(a, .35f + .5f * k, 0, FxDraw.ORB, .5f, WHITE, 1, true);
    }

    // ---- Sukuna

    // The ground at a place, as it is now: these fights leave it full of holes. (Of the heightmaps, the client only keeps MOTION_BLOCKING and WORLD_SURFACE.)
    private static float ground(double x, double z, double y) {
        var level = Minecraft.getInstance().level;
        int h = level == null ? 0 : level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
        return level == null || Math.abs(h - y) > 14 ? (float) y : h;
    }

    // A circle lying on whatever ground there is.
    private static void ring(Vec3 o, Vec3 camera, float r, float up, float[] c, float power) {
        if (r < .1f) {
            return;
        }
        int n = Mth.clamp((int) (r * 7), 20, 110);
        float w = Mth.clamp(r * .05f, .07f, .32f);
        for (int i = 0; i < n; i++) {
            float a = i * Mth.TWO_PI / n, b = (i + 1) * Mth.TWO_PI / n, m = (a + b) / 2;
            float y = (float) (ground(o.x + Mth.cos(m) * r, o.z + Mth.sin(m) * r, o.y) - camera.y) + up;
            for (int g = 0; g < 2; g++) {
                // the line, and its light round it
                float in = r - w * (g == 0 ? 1 : 3.4f), out = r + w * (g == 0 ? 1 : 3.4f);
                FxDraw.quad(at(o, camera, a, in, y), at(o, camera, b, in, y), at(o, camera, b, out, y), at(o, camera, a, out, y), g == 0 ? FxDraw.SOLID : FxDraw.STREAK, 0, c,
                        power * (g == 0 ? .9f : .35f), g > 0); // added light alone washes out on pale ground
            }
        }
    }

    private static Vector3f at(Vec3 o, Vec3 camera, float turn, float r, float y) {
        return new Vector3f((float) (o.x - camera.x) + Mth.cos(turn) * r, y, (float) (o.z - camera.z) + Mth.sin(turn) * r);
    }

    // All the ground inside it, block by block.
    private static void floor(Vec3 o, Vec3 camera, float r, float up, float[] c, float power, boolean glow) {
        for (int x = Mth.floor(o.x - r); x <= o.x + r; x++) {
            for (int z = Mth.floor(o.z - r); z <= o.z + r; z++) {
                double d = Math.hypot(x + .5 - o.x, z + .5 - o.z);
                if (d > r) {
                    continue;
                }
                float y = (float) (ground(x + .5, z + .5, o.y) - camera.y) + up, X = (float) (x - camera.x), Z = (float) (z - camera.z);
                FxDraw.quad(new Vector3f(X, y, Z), new Vector3f(X + 1, y, Z), new Vector3f(X + 1, y, Z + 1), new Vector3f(X, y, Z + 1), FxDraw.SOLID, 0, c,
                        power * (float) (.55 + .45 * d / r), glow);
            }
        }
    }

    // How far the blow being prepared will reach, filling up from the villain.
    private static void reach(Luta l, Vec3 camera, float r, float t, float more) {
        Vec3 o = l.golpeOnde();
        float k = Mth.clamp((l.golpeT() + more) / Math.max(1, l.golpeD()), 0, 1);
        floor(o, camera, r * k, .04f, BLOOD, .5f, false);
        ring(o, camera, r, .07f, RED, .6f + .35f * Mth.sin(t * (.4f + k)));
        ring(o, camera, r * k, .08f, RED, .8f);
    }

    private static void santuario(Luta l, Vec3 camera, float t, float more) {
        Vec3 o = l.golpeOnde();
        Vector3f at = v(o.subtract(camera).add(0, .08, 0));
        float r = (float) GauntletLuta.SHRINE;
        if (!l.abriu()) {
            reach(l, camera, r, t, more);
            return;
        }
        floor(o, camera, r, .04f, BLOOD, .55f, false);
        // thin cuts everywhere inside, new ones each tick and a half
        int tick = (int) (t / 1.5f);
        for (int i = 0; i < 26; i++) {
            float a = FxWorld.hash(tick, i, 1) * Mth.TWO_PI, d = r * Mth.sqrt(FxWorld.hash(tick, i, 2)), h = .4f + 6.5f * FxWorld.hash(tick, i, 3), turn = FxWorld.hash(tick, i, 4) * Mth.TWO_PI,
                    lean = (FxWorld.hash(tick, i, 5) - .5f) * 1.8f, len = 2.2f + 4 * FxWorld.hash(tick, i, 6);
            Vector3f mid = new Vector3f(Mth.cos(a) * d, h, Mth.sin(a) * d).add(at), way = new Vector3f(Mth.cos(turn) * Mth.cos(lean), Mth.sin(lean), Mth.sin(turn) * Mth.cos(lean)).mul(len);
            FxDraw.ribbon(new Vector3f(mid).sub(way), new Vector3f(mid).add(way), .16f, FxDraw.STREAK, .9f, i % 3 == 0 ? RED : WHITE, .95f, true);
        }
        ring(o, camera, r, .07f, RED, .9f);
    }

    // ---- Madara

    // The place to stand to hold it back: the ring closes with how much of it was done.
    private static void under(Luta l, Vec3 camera, float t) {
        float r = (float) GauntletLuta.METEOR;
        boolean on = l.embaixo() > 1;
        float[] c = on ? GOLD : RED;
        ring(l.meteoro(), camera, r, .07f, c, .65f + .3f * Mth.sin(t * .35f));
        if (l.segurou() > 0) {
            floor(l.meteoro(), camera, r * l.segurou(), .05f, GOLD, .3f, true);
        }
        Vec3 rock = on ? MeteorRenderer.where(l.meteoro()) : null;
        for (int k = 0; rock != null && k < l.herois().size(); k++) {
            Entity e = GauntletClient.corpo(k);
            if (e == null || l.herois().get(k).onde() != null || Math.hypot(e.getX() - l.meteoro().x, e.getZ() - l.meteoro().z) > r) {
                continue;
            }
            Vector3f a = v(e.position().add(0, e.getBbHeight(), 0).subtract(camera)), z = v(rock.subtract(camera));
            FxDraw.ribbon(a, z, .9f, FxDraw.BEAM, .3f, GOLD, .30f, true);
            FxDraw.ribbon(a, z, .22f, FxDraw.BEAM, .9f, WHITE, .5f, true);
        }
    }

    private static void broken(Vec3 camera, float age) {
        if (age > 34 || age < 0) {
            burst = null;
            return;
        }
        Vector3f at = v(burst.subtract(camera));
        float k = age / 34, go = 1 - (1 - k) * (1 - k);
        FxDraw.billboard(at, 26 + 60 * go, 0, FxDraw.SOFT, .2f, GOLD, .8f * (1 - k), true);
        FxDraw.billboard(at, 90 * go, 0, FxDraw.RING, .05f, WHITE, .8f * (1 - k), true);
        for (int i = 0; i < 40; i++) {
            Vector3f d = FxWorld.sphere(91, i), p = new Vector3f(d).mul(8 + go * (20 + 34 * FxWorld.hash(91, i, 2))).add(at).add(0, -age * age * .03f, 0);
            float s = 2 + 6 * FxWorld.hash(91, i, 3);
            FxDraw.billboard(p, s * (1.4f - k), i + age * .05f, FxDraw.SMOKE, .4f, i % 3 == 0 ? BLOOD : new float[] {.16f, .13f, .13f}, .9f * (1 - k), false);
            FxDraw.billboard(p, s * .8f, i, FxDraw.FIRE, .3f + .6f * k, RED, .8f * (1 - k), true);
        }
    }

    // One of them is dreaming: the moon's light comes down on them and the roots go round.
    private static void dream(Vec3 on, Vec3 camera, float woke, float tall, int seed, float t) {
        Vec3 at = on.subtract(camera);
        Vector3f feet = v(at.add(0, .05, 0)), high = v(at.add(0, 70, 0));
        FxDraw.ribbon(feet, high, 3.4f, FxDraw.BEAM, .2f, MOON, .34f, true);
        FxDraw.ribbon(feet, high, 1.1f, FxDraw.BEAM, .6f, WHITE, .16f, true);
        float left = 1 - woke;
        for (int s = 0; s < 5; s++) {
            Vector3f[] p = new Vector3f[17];
            float[] w = new float[17], u = new float[17];
            for (int i = 0; i < 17; i++) {
                float k = i / 16f, a = s * Mth.TWO_PI / 5 + k * 5.4f * (s % 2 == 0 ? 1 : -1) + .06f * Mth.sin(t * .05f + s), r = .72f * Mth.sin((.18f + .82f * (1 - k * .82f)) * Mth.HALF_PI);
                p[i] = new Vector3f(Mth.cos(a) * r, k * (tall + .45f) * left, Mth.sin(a) * r).add(feet);
                w[i] = .26f * (1 - .5f * k);
                u[i] = k;
            }
            FxDraw.strip(p, w, u, FxDraw.SOLID, 0, BARK, .96f, false);
        }
        ring(on, camera, 1.5f, .06f, MOON, .7f);
        if (woke > 0) {
            ring(on, camera, 1.5f * woke, .08f, WHITE, .9f);
        }
    }

    // ---- whoever fell

    private static void soul(Vec3 on, Vec3 camera, float back, float t) {
        Vec3 at = on.subtract(camera);
        Vector3f feet = v(at.add(0, .06, 0)), mid = v(at.add(0, 1 + .12 * Math.sin(t * .08), 0));
        FxDraw.ribbon(feet, v(at.add(0, 9, 0)), 1.1f, FxDraw.BEAM, .3f, SOUL, .22f, true);
        FxDraw.billboard(mid, 1.9f, 0, FxDraw.SOFT, .2f, SOUL, .5f, true);
        FxDraw.billboard(new Vector3f(mid).add(0, .22f, 0), 1.25f, t * .02f, FxDraw.FIRE, .35f, SOUL, .9f, true);
        FxDraw.billboard(mid, .42f, 0, FxDraw.ORB, .5f, WHITE, 1, true);
        ring(on, camera, 1.4f, .06f, SOUL, .5f);
        ring(on, camera, 1.4f * Mth.clamp(back, 0, 1), .08f, WHITE, .9f);
    }
}
