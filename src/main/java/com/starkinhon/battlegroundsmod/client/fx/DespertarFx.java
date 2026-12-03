// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.client.DespertarHud;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.SoulColors;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SoulSync;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Sincronia's moments in the world (power/SoulSync.MOMENT_*), as the approved preview draws them (forja/despertares
// v9, rest.js; 1 unit of the preview's man = 0.9 of a block):
// - a new soul: its crystal shows up over the head pulling motes in, dives into the chest, a crown of crystals sprouts
//   from the ground around the body and breaks into shards, a flash and a short hitstop (the name on the screen and the
//   Z lighting up in the column are client/DespertarHud).
// - a level: the fallen enemy's energy flows into the chest in motes of the soul's color, a small crown, motes rising
//   (the toast: DespertarHud).
// - a skill awakened: a medium crown and motes rising (the key lighting up: DespertarHud).
// - the kit complete: the crystal shows up bigger, shakes and breaks into seven shards (each with its own shape) that spiral
//   round the body and go into the chest one by one; then a flash, two crowns (a big one close, a low one further out)
//   and a column of motes. No text (Stark 2026-12-03).
// Everyone near sees the crystals; the shake, the flash and the interface only the one it happens to.
public final class DespertarFx {
    private static final float U = 0.9f;
    // the chest of the preview's man (torso pivot 0.75 + 0.45)
    private static final float CHEST = 1.2f * U;
    private static final float[] WHITE = {1, 1, 1};
    // the preview's mote hashes (mulberry(99), 140 x 5)
    private static final float[][] MH = new float[140][5];
    static {
        Mulberry r = new Mulberry(99);
        for (int i = 0; i < 140; i++) {
            for (int k = 0; k < 5; k++) {
                MH[i][k] = r.next();
            }
        }
    }
    private static final Crystal BIG = new Crystal(11, 1.2f, 0.32f);
    private static final Crystal[] SHARDS = new Crystal[7];
    static {
        for (int j = 0; j < 7; j++) {
            SHARDS[j] = new Crystal(100 + j * 7, 0.34f + (j % 3) * 0.09f + j * 0.012f, 0.09f + (j % 2) * 0.03f);
        }
    }

    private static final Map<Integer, Scene> SCENES = new HashMap<>();

    private DespertarFx() {
    }

    // ---------------------------------------------------------------- the preview's helpers

    static final class Mulberry {
        private int a;

        Mulberry(int seed) {
            a = seed;
        }

        float next() {
            a = a + 0x6D2B79F5;
            int t = (a ^ (a >>> 15)) * (1 | a);
            t = (t + ((t ^ (t >>> 7)) * (61 | t))) ^ t;
            return (float) (((t ^ (t >>> 14)) & 0xFFFFFFFFL) / 4294967296.0);
        }
    }

    private static float sat(float x) {
        return Mth.clamp(x, 0, 1);
    }

    private static float smooth(float x) {
        x = sat(x);
        return x * x * (3 - 2 * x);
    }

    private static float easeOut(float x) {
        x = 1 - sat(x);
        return 1 - x * x * x;
    }

    private static float ramp(float t, float a, float b) {
        return sat((t - a) / (b - a));
    }

    // A crystal with its own shape (sides, radii and tips drawn from the seed), as the preview's crystalGeo: triangles
    // (top, b, a) and (bottom, a, b) round a ring, 9 floats each.
    static final class Crystal {
        final float[] tri;
        final float len;

        Crystal(int seed, float len, float rad) {
            this.len = len;
            Mulberry r = new Mulberry(seed);
            int n = 5 + (int) (r.next() * 3);
            float[][] ring = new float[n][];
            for (int i = 0; i < n; i++) {
                float a = i / (float) n * Mth.TWO_PI + (r.next() - 0.5f) * 0.5f, rr = rad * (0.75f + r.next() * 0.5f);
                ring[i] = new float[] {Mth.cos(a) * rr, (r.next() - 0.5f) * len * 0.12f, Mth.sin(a) * rr};
            }
            float[] top = {(r.next() - 0.5f) * rad * 0.4f, len * (0.55f + r.next() * 0.15f), (r.next() - 0.5f) * rad * 0.4f};
            float[] bot = {(r.next() - 0.5f) * rad * 0.3f, -len * (0.28f + r.next() * 0.12f), (r.next() - 0.5f) * rad * 0.3f};
            tri = new float[n * 18];
            int o = 0;
            for (int i = 0; i < n; i++) {
                float[] a = ring[i], b = ring[(i + 1) % n];
                for (float[] v : new float[][] {top, b, a, bot, a, b}) {
                    tri[o++] = v[0];
                    tri[o++] = v[1];
                    tri[o++] = v[2];
                }
            }
        }
    }

    // A crystal piece of a crown (or one of its falling shards).
    private static final class Spike {
        Crystal c;
        Matrix4f rot;
        float a, d, r2;
        Vector3f base;
        List<Shard> shards;
    }

    private static final class Shard {
        Crystal c;
        Vector3f p, v, w, ang = new Vector3f();
        float t;
    }

    // Something alive in the scene (a crown, a flash), advanced with the scene's own time; false when it is over.
    private interface Live {
        boolean step(float dt, Scene s, Vec3 camera);
    }

    private static final class Scene {
        final int id, kind, slot;
        final float[] rgb;
        final Vec3 from;
        final boolean mine;
        float t, prev, stop;
        boolean begun;
        double last = -1;
        Vec3 feet;
        final List<Live> live = new ArrayList<>();

        Scene(ModPayloads.SoulMoment m, float[] rgb, boolean mine, float t0) {
            this.id = m.entityId();
            this.kind = m.kind();
            this.slot = m.slot();
            this.rgb = rgb;
            this.from = m.hasFrom() ? new Vec3(m.x(), m.y(), m.z()) : null;
            this.mine = mine;
            this.t = t0;
            this.prev = t0;
        }

        boolean crossed(float at) {
            return prev < at && t >= at;
        }

        float len() {
            return kind == SoulSync.MOMENT_SOUL ? 5.6f : kind == SoulSync.MOMENT_LEVEL ? 6.2f : kind == SoulSync.MOMENT_SKILL ? 4.2f : 9.8f;
        }

        Vector3f at(Vec3 camera, float x, float y, float z) {
            return new Vector3f((float) (feet.x - camera.x) + x * U, (float) (feet.y - camera.y) + y * U, (float) (feet.z - camera.z) + z * U);
        }

        Vector3f chest(Vec3 camera) {
            return new Vector3f((float) (feet.x - camera.x), (float) (feet.y - camera.y) + CHEST, (float) (feet.z - camera.z));
        }
    }

    // ---------------------------------------------------------------- start

    // Skills awakened with the book (U) open wait for it to close and then show as ONE moment (Stark 2026-12-03: the book
    // closing after every awakening let only one skill be awakened per open). The book counts each awakening of the worn
    // soul it sends (expect), the server's moments for them are held here, and the book closing (bookClosed) plays them as
    // one: the whole kit if any of them completed it, else one skill moment lighting every awakened key.
    private static int expected;
    private static long closedAt = -1;
    private static final List<ModPayloads.SoulMoment> HELD = new ArrayList<>();

    // The book sent an awakening of the worn soul (PowerSelectScreen).
    public static void expect() {
        expected++;
        closedAt = -1;
    }

    // The book closed (PowerSelectScreen.removed).
    public static void bookClosed() {
        if (expected > 0 || !HELD.isEmpty()) {
            closedAt = net.minecraft.Util.getMillis();
            flushHeld();
        }
    }

    // Every frame (DespertarHud.render): plays what is held once the book is closed and the server answered every
    // awakening, or 1.5 s after it closed when one was refused (no answer comes for it).
    public static void flushHeld() {
        if (closedAt < 0 || (expected > 0 && net.minecraft.Util.getMillis() - closedAt < 1500)) {
            return;
        }
        closedAt = -1;
        expected = 0;
        if (HELD.isEmpty()) {
            return;
        }
        ModPayloads.SoulMoment last = HELD.get(HELD.size() - 1);
        int kind = SoulSync.MOMENT_SKILL;
        List<Integer> slots = new ArrayList<>();
        for (ModPayloads.SoulMoment h : HELD) {
            if (h.kind() == SoulSync.MOMENT_KIT) {
                kind = SoulSync.MOMENT_KIT;
                last = h;
            }
            if (h.power().equals(last.power()) && !slots.contains(h.slot())) {
                slots.add(h.slot());
            }
        }
        HELD.clear();
        begin(new ModPayloads.SoulMoment(last.entityId(), kind, last.power(), last.level(), last.slot(), last.points(), false, 0, 0, 0),
                slots);
    }

    public static void start(ModPayloads.SoulMoment m) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        boolean mine = mc.player != null && mc.player.getId() == m.entityId();
        boolean awaken = m.kind() == SoulSync.MOMENT_SKILL || m.kind() == SoulSync.MOMENT_KIT;
        if (mine && awaken && expected > 0) {
            // an awakening from the book: held until it closes
            HELD.add(m);
            expected--;
            return;
        }
        if (!mine && awaken) {
            // someone else awakening several skills in a row: one crown, the kit still replaces it
            Scene running = SCENES.get(m.entityId());
            if (running != null && m.kind() == SoulSync.MOMENT_SKILL
                    && (running.kind == SoulSync.MOMENT_SKILL || running.kind == SoulSync.MOMENT_KIT) && running.t < running.len()) {
                return;
            }
        }
        begin(m, List.of(m.slot()));
    }

    private static void begin(ModPayloads.SoulMoment m, List<Integer> slots) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        var power = Powers.get(m.power());
        float[] rgb = FxDraw.rgb(SoulColors.of(power));
        boolean mine = mc.player != null && mc.player.getId() == m.entityId();
        // the level's scene picks up where the preview's enemy falls (its motes leave at 1.55 s); with no enemy (a mission,
        // a skill used in a fight) it starts at the level itself
        float t0 = m.kind() == SoulSync.MOMENT_LEVEL ? (m.hasFrom() ? 1.55f : 2.45f) : 0;
        Scene s = new Scene(m, rgb, mine, t0);
        Entity e = mc.level.getEntity(m.entityId());
        if (e != null) {
            s.feet = e.position();
        }
        SCENES.put(m.entityId(), s);
        if (mine) {
            DespertarHud.start(m, t0, slots);
        }
    }

    public static boolean active() {
        return !SCENES.isEmpty();
    }

    public static void clear() {
        SCENES.clear();
        HELD.clear();
        expected = 0;
        closedAt = -1;
    }

    // ---------------------------------------------------------------- drawing (FxWorld.draw)

    static void render(MultiBufferSource source, Vec3 camera, double now, float partial) {
        var level = Minecraft.getInstance().level;
        VertexConsumer solid = source.getBuffer(FxRenderTypes.SOLID);
        for (Iterator<Scene> it = SCENES.values().iterator(); it.hasNext();) {
            Scene s = it.next();
            Entity e = level == null ? null : level.getEntity(s.id);
            if (e != null && e.isAlive()) {
                s.feet = e.getPosition(partial);
            }
            if (s.feet == null || level == null) {
                it.remove();
                continue;
            }
            // the preview's step: a hitstop eats the scene's time, not the clock's
            float dt = s.last < 0 ? 0 : Mth.clamp((float) ((now - s.last) / 20), 0, 0.1f);
            s.last = now;
            float sdt = dt;
            if (s.stop > 0) {
                float used = Math.min(s.stop, dt);
                s.stop -= used;
                sdt = dt - used;
            }
            s.prev = s.t;
            s.t += sdt;
            if (s.t > s.len() && s.live.isEmpty()) {
                it.remove();
                continue;
            }
            switch (s.kind) {
                case SoulSync.MOMENT_SOUL -> soul(s, solid, camera);
                case SoulSync.MOMENT_LEVEL -> level(s, camera);
                case SoulSync.MOMENT_SKILL -> skill(s, camera);
                default -> kit(s, solid, camera);
            }
            final float step = sdt;
            s.live.removeIf(l -> !l.step(step, s, camera));
            for (Live l : s.live) {
                if (l instanceof Crown c) {
                    c.draw(s, solid, camera);
                }
            }
        }
    }

    private static void shake(Scene s, float a) {
        if (s.mine) {
            // the preview's shake falls 1.6 a second
            ScreenShake.start(a, Math.max(2, Math.round(a / 1.6f * 20)));
        }
    }

    private static void fade(Scene s, float alpha, int ticks) {
        if (s.mine) {
            // the preview's fade: white in the middle going to the soul's color
            float[] m = FxDraw.mix(WHITE, s.rgb, 0.45f);
            int c = 0xFF000000 | Math.round(m[0] * 255) << 16 | Math.round(m[1] * 255) << 8 | Math.round(m[2] * 255);
            ScreenFx.flash(c, alpha, ticks);
        }
    }

    // 1 · alma nova
    private static void soul(Scene s, VertexConsumer solid, Vec3 camera) {
        float t = s.t;
        float app = easeOut(ramp(t, 0.3f, 0.75f)), dive = ramp(t, 1.3f, 1.75f), d2 = dive * dive;
        float cy = Mth.lerp(d2, 3.0f + 0.06f * Mth.sin(t * 3), 1.2f);
        if (t > 0.3f && t < 1.75f) {
            Matrix4f m = new Matrix4f().translation(s.at(camera, 0, cy, 0)).rotateY(t * 2.2f + d2 * 6)
                    .scale(app * (1 - 0.5f * d2) * U, app * (1 + 0.5f * d2) * (1 - 0.4f * d2) * U, app * (1 - 0.5f * d2) * U);
            crystal(solid, BIG, m, s.rgb, camera);
            halo(s.at(camera, 0, cy, 0), 0.7f * app * U, 0.8f * app, s.rgb);
        }
        if (s.crossed(1.75f)) {
            s.live.add(new Crown(10, 0.85f, 0.8f, 7, 1.0f));
            s.live.add(new Flash(1.2f, 1.1f, 0.16f));
            shake(s, 0.5f);
            s.stop = 0.08f;
            fade(s, 0.4f, 2);
        }
        for (int i = 0; i < 140; i++) {
            float[] r = gather(s, i, 0, 3.0f, 0, 0.35f, 1.45f);
            if (r == null) {
                r = rise(s, i, 1.75f, 1.0f);
            }
            mote(s, r, camera);
        }
    }

    // 2 · Sincronia sobe
    private static void level(Scene s, Vec3 camera) {
        if (s.crossed(2.45f)) {
            s.live.add(new Crown(6, 0.7f, 0.45f, 3, 0.7f));
            s.live.add(new Flash(1.2f, 0.35f, 0.1f));
            shake(s, 0.15f);
        }
        for (int i = 0; i < 140; i++) {
            float[] r = s.from != null ? flow(s, i, 1.55f, camera) : null;
            if (r == null) {
                r = rise(s, i, 2.45f, 0.8f);
            }
            mote(s, r, camera);
        }
    }

    // 3 · Despertar skill
    private static void skill(Scene s, Vec3 camera) {
        if (!s.begun) {
            s.begun = true;
            // the book closing: the screen comes back from the soul's light
            fade(s, 0.7f, 7);
        }
        if (s.crossed(0.45f)) {
            s.live.add(new Crown(8, 0.8f, 0.6f, 9, 0.85f));
            s.live.add(new Flash(1.2f, 0.6f, 0.12f));
            shake(s, 0.25f);
        }
        for (int i = 0; i < 140; i++) {
            mote(s, rise(s, i, 0.45f, 0.9f), camera);
        }
    }

    // 4 · Kit completo
    private static void kit(Scene s, VertexConsumer solid, Vec3 camera) {
        float t = s.t;
        float app = easeOut(ramp(t, 0.2f, 0.7f));
        float trem = t > 1.1f && t < 1.5f ? (float) (Math.random() - 0.5) * 0.08f * ramp(t, 1.1f, 1.5f) : 0;
        float by = 3.3f + 0.06f * Mth.sin(t * 3);
        if (t > 0.2f && t < 1.5f) {
            Matrix4f m = new Matrix4f().translation(s.at(camera, trem, by, trem * 0.5f)).rotateY(t * 1.6f).scale(1.6f * app * U);
            crystal(solid, BIG, m, s.rgb, camera);
        }
        if (t > 0.2f && t < 1.6f) {
            float hs = 1.1f * app + (t > 1.4f ? 0.8f * ramp(t, 1.4f, 1.6f) : 0);
            float ha = 0.8f * app * (1 - ramp(t, 1.5f, 1.6f)) + (t > 1.4f && t < 1.6f ? 1.2f : 0);
            halo(s.at(camera, trem, by, trem * 0.5f), hs * U, ha, s.rgb);
        }
        if (s.crossed(1.5f)) {
            s.live.add(new Flash(3.3f, 1.1f, 0.15f));
            shake(s, 0.3f);
        }
        Vector3f chest = s.chest(camera);
        for (int j = 0; j < 7; j++) {
            float[] R = MH[j * 13 + 3];
            float dv = 3.2f + j * 0.075f, k = ramp(t, dv, dv + 0.17f);
            if (t > 1.5f && k < 1) {
                float out = easeOut(ramp(t, 1.5f, 2.0f));
                float rad = Mth.lerp(out, 0.3f, 1.3f + 0.5f * R[0]) * Mth.lerp(smooth(ramp(t, 2.0f, 3.2f)), 1, 0.65f);
                float a = R[1] * Mth.TWO_PI + (t - 1.5f) * (2.2f + R[2] * 1.4f), y = Mth.lerp(out, 3.3f, 1.0f + R[3] * 1.5f);
                Vector3f orbit = s.at(camera, Mth.cos(a) * rad, y, Mth.sin(a) * rad);
                Vector3f p = orbit.lerp(chest, k * k, new Vector3f());
                Matrix4f m = new Matrix4f().translation(p).rotateXYZ(t * (1 + R[4]), t * (1.5f + R[0]), 0.4f * R[2]).scale((1 - 0.5f * k) * U);
                crystal(solid, SHARDS[j], m, s.rgb, camera);
            }
            if (s.crossed(dv + 0.17f)) {
                s.live.add(new Flash(1.2f, 0.35f, 0.08f));
                shake(s, 0.12f);
            }
        }
        if (s.crossed(3.85f)) {
            s.live.add(new Crown(16, 1.1f, 1.3f, 12, 1.4f));
            s.live.add(new Crown(9, 1.9f, 0.7f, 4, 1.2f));
            s.live.add(new Flash(1.2f, 1.0f, 0.2f));
            shake(s, 0.8f);
            s.stop = 0.1f;
            fade(s, 0.75f, 3);
        }
        for (int i = 0; i < 140; i++) {
            float[] r = gather(s, i, 0, 3.3f, 0, 0.25f, 1.5f);
            if (r == null) {
                r = rise(s, i, 3.85f, 1.7f);
            }
            mote(s, r, camera);
        }
    }

    // ---------------------------------------------------------------- the motes (no state: each one a function of time)

    // {x, y, z (preview units round the feet, or blocks from the camera when abs), size, spin, abs}
    private static float[] gather(Scene s, int i, float cx, float cyy, float cz, float t0, float t1) {
        float t = s.t;
        float[] h = MH[i];
        if (t < t0 || t > t1) {
            return null;
        }
        float per = 0.9f + h[1] * 0.7f, k = ((t - t0) / per + h[0]) % 1;
        float a = h[2] * 6.283f + k * (2 + h[3] * 2), r = (1.4f + h[4] * 1.4f) * (float) Math.pow(1 - k, 1.6), y = (h[3] - 0.5f) * 2.2f * (1 - k);
        return new float[] {cx + Mth.cos(a) * r, cyy + y, cz + Mth.sin(a) * r, 0.03f + 0.05f * h[4] * (1 - k), k * 6, 0};
    }

    private static float[] rise(Scene s, int i, float t0, float power) {
        float[] h = MH[i];
        float life = 0.8f + h[1] * 1.2f, k = (s.t - t0 - h[0] * 0.35f) / life;
        if (k <= 0 || k >= 1) {
            return null;
        }
        float a = h[2] * 6.283f + k * (2.5f + h[3] * 3), r = (0.35f + h[4] * 0.9f) * power * (0.4f + easeOut(k * 3) * 0.6f);
        float y = 0.05f + k * (1.4f + h[3] * 2.2f) * power;
        return new float[] {Mth.cos(a) * r, y, Mth.sin(a) * r, (0.03f + 0.06f * h[4]) * (1 - k), k * 5, 0};
    }

    // From the fallen enemy to the chest (positions in blocks, from the camera).
    private static float[] flow(Scene s, int i, float t0, Vec3 camera) {
        float[] h = MH[i];
        float st = t0 + h[0] * 0.55f, dur = 0.35f + h[1] * 0.35f, k = (s.t - st) / dur;
        if (k <= 0 || k >= 1 || i > 70) {
            return null;
        }
        float e = k * k * (3 - 2 * k);
        Vector3f a = new Vector3f((float) (s.from.x - camera.x), (float) (s.from.y - camera.y), (float) (s.from.z - camera.z));
        Vector3f p = a.lerp(s.chest(camera), e, new Vector3f());
        // the preview's side and up bulge, sideways to the path
        Vector3f dir = s.chest(camera).sub(a, new Vector3f());
        Vector3f side = new Vector3f(-dir.z, 0, dir.x);
        if (side.lengthSquared() > 1.0E-6f) {
            side.normalize();
        }
        float bulge = Mth.sin(k * Mth.PI);
        p.y += bulge * (0.4f + h[2] * 0.9f) * U;
        p.add(side.mul(bulge * (h[3] - 0.5f) * 1.2f * U));
        return new float[] {p.x, p.y, p.z, 0.035f + 0.05f * h[4] * (1 - k * 0.5f), k * 4, 1};
    }

    private static void mote(Scene s, float[] r, Vec3 camera) {
        if (r == null) {
            return;
        }
        Vector3f c = r[5] > 0 ? new Vector3f(r[0], r[1], r[2]) : s.at(camera, r[0], r[1], r[2]);
        cube(c, r[3] * U, r[4], s.rgb);
    }

    // A little additive cube of the soul's color (the preview's instanced boxes), turned by its own angles.
    private static void cube(Vector3f c, float size, float spin, float[] rgb) {
        if (size <= 0.002f) {
            return;
        }
        Matrix4f m = new Matrix4f().translation(c).rotateXYZ(spin, spin * 0.7f, 0).scale(size / 2);
        Vector3f[] v = new Vector3f[8];
        for (int i = 0; i < 8; i++) {
            v[i] = m.transformPosition(new Vector3f((i & 1) == 0 ? -1 : 1, (i & 2) == 0 ? -1 : 1, (i & 4) == 0 ? -1 : 1));
        }
        int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        for (int[] f : faces) {
            FxDraw.quad(v[f[0]], v[f[1]], v[f[2]], v[f[3]], FxDraw.SOLID, 0, rgb, 0.85f, true);
        }
    }

    // ---------------------------------------------------------------- crystals, halos, flashes, crowns

    // The crystal: flat faces in the soul's color lit like the preview's Phong (its own glow, a light from above, a white
    // glint toward the camera), and a soft glow round it for the bloom.
    private static void crystal(VertexConsumer out, Crystal c, Matrix4f m, float[] rgb, Vec3 camera) {
        Vector3f light = new Vector3f(0.45f, 1, 0.3f).normalize();
        float[] t = c.tri;
        Vector3f a = new Vector3f(), b = new Vector3f(), d = new Vector3f(), n = new Vector3f(), view = new Vector3f(), half = new Vector3f();
        for (int i = 0; i < t.length; i += 9) {
            m.transformPosition(t[i], t[i + 1], t[i + 2], a);
            m.transformPosition(t[i + 3], t[i + 4], t[i + 5], b);
            m.transformPosition(t[i + 6], t[i + 7], t[i + 8], d);
            b.sub(a, n).cross(d.sub(a, half)).normalize();
            view.set(a).add(b).add(d).mul(-1 / 3f).normalize();
            if (n.dot(view) < 0) {
                n.negate();
            }
            float diff = Math.max(0, n.dot(light));
            half.set(light).add(view).normalize();
            float spec = (float) Math.pow(Math.max(0, n.dot(half)), 40) * 0.8f;
            float k = 0.45f + 0.2f + 0.55f * diff;
            float r = Math.min(1, rgb[0] * k + spec), g = Math.min(1, rgb[1] * k + spec), bl = Math.min(1, rgb[2] * k + spec);
            out.addVertex(a.x, a.y, a.z).setColor(r, g, bl, 1f);
            out.addVertex(b.x, b.y, b.z).setColor(r, g, bl, 1f);
            out.addVertex(d.x, d.y, d.z).setColor(r, g, bl, 1f);
            out.addVertex(d.x, d.y, d.z).setColor(r, g, bl, 1f);
        }
        Vector3f center = m.transformPosition(0, c.len * 0.15f, 0, new Vector3f());
        float scale = m.getScale(new Vector3f()).y;
        FxDraw.billboard(center, c.len * scale * 1.5f, 0, FxDraw.SOFT, 0, rgb, 0.22f, true);
    }

    // The fresnel shell round a crystal: bright in the middle going white, the soul's color out to its edge.
    private static void halo(Vector3f c, float radius, float alpha, float[] rgb) {
        if (alpha <= 0.004f || radius <= 0) {
            return;
        }
        FxDraw.billboard(c, radius * 2.2f, 0, FxDraw.SOFT, 0, rgb, Math.min(1, alpha), true);
        FxDraw.billboard(c, radius * 1.1f, 0, FxDraw.SOFT, 0, FxDraw.mix(rgb, WHITE, 0.7f), Math.min(1, alpha * 0.8f), true);
    }

    // A flash on the body's axis at height y (preview units over the feet).
    private static final class Flash implements Live {
        final float y, size, life;
        float age;

        Flash(float y, float size, float life) {
            this.y = y;
            this.size = size;
            this.life = life;
        }

        @Override
        public boolean step(float dt, Scene s, Vec3 camera) {
            age += dt;
            float k = age / life;
            if (k >= 1) {
                return false;
            }
            halo(s.at(camera, 0, y, 0), size * (0.4f + 0.9f * easeOut(k)) * U, 1.6f * (1 - k), s.rgb);
            return true;
        }
    }

    // The crown of crystal: spikes sprouting from the ground round the body (each with its own shape, lean and height),
    // holding, then breaking into glass shards that fall and fade (the preview's spawnSpikes).
    private static final class Crown implements Live {
        final List<Spike> list = new ArrayList<>();
        final float life, hold;
        float age;

        Crown(int n, float radius, float height, int seed, float life) {
            this.life = life;
            this.hold = life * 0.45f;
            Mulberry r = new Mulberry(seed);
            for (int i = 0; i < n; i++) {
                float a = (i + r.next() * 0.6f) / n * Mth.TWO_PI, rr = radius * (0.8f + r.next() * 0.4f), h = height * (0.55f + r.next() * 0.6f);
                Spike s = new Spike();
                s.c = new Crystal(seed * 31 + i * 7, h, 0.06f + r.next() * 0.07f * height);
                s.base = new Vector3f(Mth.cos(a) * rr, 0, Mth.sin(a) * rr);
                float tilt = 0.25f + r.next() * 0.35f;
                // lookAt outward (+z out, y up), then lean out and turn on itself
                Vector3f z = new Vector3f(Mth.cos(a), 0, Mth.sin(a));
                Vector3f x = new Vector3f(0, 1, 0).cross(z).normalize();
                Vector3f y = new Vector3f(z).cross(x);
                s.rot = new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, 0, 0, 0, 1).rotateX(tilt).rotateY(r.next() * 6);
                s.a = a;
                s.d = r.next() * 0.08f;
                s.r2 = r.next();
                list.add(s);
            }
        }

        @Override
        public boolean step(float dt, Scene sc, Vec3 camera) {
            age += dt;
            boolean alive = false;
            for (Spike s : list) {
                float k = age - s.d;
                if (k < hold) {
                    alive = true;
                } else if (s.shards == null) {
                    s.shards = new ArrayList<>();
                    Mulberry rr = new Mulberry((int) Math.floor(s.r2 * 1e6));
                    for (int j = 0; j < 4; j++) {
                        Shard q = new Shard();
                        q.c = new Crystal((int) Math.floor(rr.next() * 1e6), 0.1f + rr.next() * 0.12f, 0.03f + rr.next() * 0.03f);
                        q.p = new Vector3f(s.base).add(0, 0.15f + rr.next() * 0.5f, 0);
                        q.v = new Vector3f(Mth.cos(s.a) * (1 + rr.next() * 2), 1.5f + rr.next() * 2, Mth.sin(s.a) * (1 + rr.next() * 2));
                        q.w = new Vector3f(rr.next() * 12, rr.next() * 12, rr.next() * 12);
                        s.shards.add(q);
                    }
                }
                if (s.shards != null) {
                    for (Shard q : s.shards) {
                        q.t += dt;
                        float f = q.t / (life * 0.6f);
                        if (f >= 1) {
                            continue;
                        }
                        alive = true;
                        q.v.y -= 9 * dt;
                        q.p.fma(dt, q.v);
                        if (q.p.y < 0.03f) {
                            q.p.y = 0.03f;
                            q.v.mul(0.4f);
                            q.v.y = Math.abs(q.v.y) * 0.3f;
                        }
                        q.ang.x += q.w.x * dt;
                        q.ang.y += q.w.y * dt;
                    }
                }
            }
            return alive;
        }

        void draw(Scene sc, VertexConsumer solid, Vec3 camera) {
            for (Spike s : list) {
                float k = age - s.d;
                if (k >= 0 && k < hold) {
                    float g = easeOut(sat(k / 0.12f));
                    if (g > 0.01f) {
                        Matrix4f m = new Matrix4f().translation(sc.at(camera, s.base.x, -0.1f * (1 - g), s.base.z)).mul(s.rot).scale(g * U);
                        crystal(solid, s.c, m, sc.rgb, camera);
                    }
                }
                if (s.shards != null) {
                    for (Shard q : s.shards) {
                        float f = q.t / (life * 0.6f);
                        if (f >= 1) {
                            continue;
                        }
                        Matrix4f m = new Matrix4f().translation(sc.at(camera, q.p.x, q.p.y, q.p.z)).rotateXYZ(q.ang.x, q.ang.y, 0).scale((1 - f * f) * U);
                        crystal(solid, q.c, m, sc.rgb, camera);
                    }
                }
            }
        }
    }
}
