// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.universe.MajinMark;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Babidi's mark's moments (universe/MajinMark), as the approved preview draws them (forja/majin-marca, scenes "ganhar"
// and "morte"; 1 unit of the preview's man = 0.9 of a block):
// - burning in: the M burns onto the forehead stroke by stroke while the body hunches holding its head (animation
//   majin.ganhar) and the screen's edge beats like a heart; a breath with the M white-hot; then it bursts: hitstop, an
//   ink and lilac impact frame, a wave of ink running over the ground, a flash on the face, the ink aura (souls_ki kind
//   86) and its pool (87) for the first and only time. Then it all goes back in and the M lies dormant on the forehead.
// - death: the M's edge lights, it leaves the forehead, grows over the body, drinks the power in wisps of ink and flies
//   off to Babidi's ship (dx, dz from the server).
// - every hit with it on: the M's edge pulses violet (flick, from the purple nail pop: JjFx).
// The screen effects (impact frame, vignette, shake) only for the one wearing it.
public final class MajinFx {
    private static final class Scene {
        final int id;
        final int kind;
        final double start;
        final float dx, dz;
        Vec3 body;
        double prev = -1;

        Scene(int id, int kind, double start, float dx, float dz) {
            this.id = id;
            this.kind = kind;
            this.start = start;
            this.dx = dx;
            this.dz = dz;
        }
    }

    private static final float GRANT_LEN = 8.2f, DEATH_LEN = 4.2f;
    private static final float U = 0.9f;
    private static final Map<Integer, Scene> SCENES = new HashMap<>();
    private static final Map<Integer, Double> FLICK = new HashMap<>();
    // the M that flies off (edge violet, core dark) and its glow, painted once
    private static ResourceLocation flyCore, flyGlow;
    private static final float[] VIOLET = FxDraw.rgb(0xB061F0);
    private static final float[] DARK = FxDraw.rgb(0x1C0826);
    private static final float[] FLASH = FxDraw.rgb(0xC58CFF);
    private static final int VIG = 0x33094D;

    private MajinFx() {
    }

    public static void scene(int entityId, int kind, float dx, float dz) {
        Scene s = new Scene(entityId, kind, ScreenFx.now(), dx, dz);
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(entityId);
        if (e != null) {
            s.body = e.position();
        }
        SCENES.put(entityId, s);
        if (kind == MajinMark.SCENE_GRANT) {
            SkillAnimations.play(entityId, "majin.ganhar", false);
        }
    }

    public static void flick(int entityId, double now) {
        FLICK.put(entityId, now);
    }

    public static boolean active() {
        return !SCENES.isEmpty() || MajinMarkLayer.hasLive();
    }

    public static void clear() {
        SCENES.clear();
        FLICK.clear();
    }

    private static double now(float partial) {
        return ScreenFx.now() + partial;
    }

    private static float ramp(float t, float a, float b) {
        return Mth.clamp((t - a) / (b - a), 0, 1);
    }

    private static float smooth(float x) {
        return x * x * (3 - 2 * x);
    }

    private static float easeOut(float x) {
        x = Mth.clamp(x, 0, 1);
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    private static boolean mine(int id) {
        var p = Minecraft.getInstance().player;
        return p != null && p.getId() == id;
    }

    // What the M on this body looks like now: reveal, lit, pulse, burn, hotAll, show (1/0), glow opacity. Null: just
    // the dormant M where the body is marked.
    public static float[] markState(int entityId, float partial) {
        double now = now(partial);
        Scene s = SCENES.get(entityId);
        if (s != null) {
            float t = (float) ((now - s.start) / 20);
            if (s.kind == MajinMark.SCENE_GRANT && t < GRANT_LEN) {
                float reveal = ramp(t, 1.0f, 2.4f), hotAll = ramp(t, 2.4f, 2.5f) * (1 - ramp(t, 2.6f, 3.1f));
                float lit = smooth(ramp(t, 2.6f, 2.7f)) * (1 - smooth(ramp(t, 5.6f, 6.6f))), pulse = 0.5f + 0.5f * Mth.sin(t * 7);
                float burn = t < 2.6f ? 1 : 1 - ramp(t, 2.6f, 3.2f);
                float glowOp = Math.max(lit * 0.8f, t > 1 && t < 3.1f ? 0.9f : 0);
                return new float[] {reveal, lit, pulse, burn, hotAll, 1, glowOp};
            }
            if (s.kind == MajinMark.SCENE_DEATH && t < DEATH_LEN) {
                float lit = t > 0.6f && t < 0.95f ? ramp(t, 0.6f, 0.95f) : 0;
                return new float[] {1, lit, 1, 0, 0, t < 0.95f ? 1 : 0, 0.9f * lit};
            }
        }
        Double hit = FLICK.get(entityId);
        if (hit != null && MajinMarkLayer.marked(entityId)) {
            float dt = (float) ((now - hit) / 20);
            float flick = Mth.clamp(1 - Math.abs(dt - 0.05f) / 0.18f, 0, 1);
            if (dt < 0.4f && dt >= 0) {
                return new float[] {1, flick, 1, 0, 0, 1, flick * 0.9f};
            }
        }
        return null;
    }

    // ---------- drawing (FxWorld.draw) ----------

    static void render(MultiBufferSource source, Vec3 camera, double now, float partial) {
        if (((long) now) % 20 == 0) {
            MajinMarkLayer.tick();
        }
        FLICK.values().removeIf(at -> now - at > 20);
        var level = Minecraft.getInstance().level;
        for (Iterator<Scene> it = SCENES.values().iterator(); it.hasNext();) {
            Scene s = it.next();
            float t = (float) ((now - s.start) / 20);
            float len = s.kind == MajinMark.SCENE_GRANT ? GRANT_LEN : DEATH_LEN;
            if (t > len || level == null) {
                it.remove();
                continue;
            }
            Entity e = level.getEntity(s.id);
            if (e != null && e.isAlive()) {
                s.body = e.getPosition(partial);
            }
            if (s.body == null) {
                continue;
            }
            float prev = s.prev < 0 ? -1 : (float) s.prev;
            if (s.kind == MajinMark.SCENE_GRANT) {
                grant(s, e, t, prev, camera);
            } else {
                death(s, t, prev, source, camera);
            }
            s.prev = t;
        }
    }

    private static boolean crossed(float prev, float t, float at) {
        return prev < at && t >= at;
    }

    private static void grant(Scene s, Entity e, float t, float prev, Vec3 camera) {
        Vector3f feet = s.body.subtract(camera).toVector3f();
        // the burst
        if (crossed(prev, t, 2.6f) && mine(s.id)) {
            Vec3 head = e != null ? e.getEyePosition() : s.body.add(0, 1.6, 0);
            ScreenFx.impactFrame(new int[] {1, 2, 1, 2, 1}, 1, 0xE6D1FF, head, 0);
            ScreenShake.start(1.0f, 10);
            ScreenFx.vignette(VIG, 1, 24);
        }
        if (crossed(prev, t, 2.6f)) {
            SkillAnimations.hold(s.id, 2);
        }
        // the heart beating at the screen's edge while the M burns, then a faint ring while it is lit
        if (mine(s.id)) {
            float beat = (float) Math.pow(Math.abs(Mth.sin(t * Mth.PI * 1.15f)), 10);
            float lit = smooth(ramp(t, 2.6f, 2.7f)) * (1 - smooth(ramp(t, 5.6f, 6.6f)));
            float v = Math.max(ramp(t, 1.0f, 2.6f) * (0.35f + 0.4f * beat) * (t < 2.6f ? 1 : 0), lit * 0.22f);
            if (v > 0.01f) {
                ScreenFx.vignette(VIG, v, 4);
            }
        }
        // the aura and its pool
        float g = t < 2.6f ? 0 : easeOut(ramp(t, 2.6f, 2.78f)) * 1.25f - 0.25f * smooth(ramp(t, 2.78f, 3.3f));
        float thresh = 0.5f + 1.1f * smooth(ramp(t, 5.6f, 6.6f)), tear = 0.6f * ramp(t, 5.6f, 6.6f);
        if (g > 0.01f && thresh < 1.5f) {
            KiMesh.P p = KiMesh.p(86);
            p.time = t;
            p.growth = g;
            p.seed = 4.2f;
            p.bend = tear;
            p.thresh = thresh;
            p.glow = false;
            KiMesh.queue(KiMesh.Mesh.AURA, new Matrix4f().translation(new Vector3f(feet).add(0, 1.0f * U, 0)).scale(U), p, KiMesh.BOTH, 6);
        }
        if (g > 0.01f) {
            KiMesh.P p = KiMesh.p(87);
            p.time = t;
            p.growth = g;
            p.seed = 1.7f;
            p.thresh = 0.9f * ramp(t, 5.6f, 6.5f);
            p.glow = false;
            KiMesh.queue(KiMesh.Mesh.QUAD, KiMesh.flat(new Vector3f(feet).add(0, 0.012f, 0), 2.2f * U), p, KiMesh.BOTH, 1);
        }
        // the wave of ink over the ground
        float wa = t - 2.6f;
        if (wa >= 0 && wa < 1.7f) {
            KiMesh.P p = KiMesh.p(88);
            p.life = wa;
            p.seed = 3.3f;
            p.w = 1;
            p.glow = false;
            KiMesh.queue(KiMesh.Mesh.QUAD, KiMesh.flat(new Vector3f(feet).add(0, 0.016f, 0), 10 * U), p, KiMesh.BOTH, 1);
        }
        // the flash on the face (0.12 s)
        float fk = (t - 2.6f) / 0.12f;
        if (fk >= 0 && fk < 1 && e != null) {
            Vec3 look = e.getViewVector(1);
            Vector3f at = e.getEyePosition().add(look.x * 0.27, 0.05, look.z * 0.27).subtract(camera).toVector3f();
            float size = 0.6f * U * (0.5f + 0.8f * easeOut(fk)) * 2;
            FxDraw.billboard(at, size, 0, FxDraw.SOFT, 0, FLASH, 1 - fk, true);
            FxDraw.billboard(at, size * 0.45f, 0, FxDraw.SOFT, 0, new float[] {1, 0.95f, 1}, 1 - fk, true);
        }
    }

    private static void death(Scene s, float t, float prev, MultiBufferSource source, Vec3 camera) {
        Vec3 from = s.body.add(0, 0.35, 0);
        float lift = ramp(t, 0.95f, 1.7f);
        Vec3 hover = from.add(0, 1.1 * U * easeOut(lift), 0);
        float fly = ramp(t, 3.15f, 3.85f), f2 = fly * fly * fly;
        Vec3 away = hover.add(s.dx * 20, 7, s.dz * 20);
        Vec3 mPos = hover.add(away.subtract(hover).scale(f2));
        if (mine(s.id)) {
            float v = 0.5f * ramp(t, 1.4f, 2.0f) * (1 - ramp(t, 3.3f, 4.2f));
            if (v > 0.01f) {
                ScreenFx.vignette(VIG, v, 4);
            }
            if (crossed(prev, t, 3.15f)) {
                ScreenShake.start(0.35f, 6);
            }
        }
        // the M flying
        if (t >= 0.95f && t < 3.9f && flyTextures()) {
            float sc = Mth.lerp(easeOut(lift), 0.18f, 0.85f) * (1 - 0.75f * f2) * (1 + 0.08f * Mth.sin(t * 9) * ramp(t, 1.6f, 3.1f)) * U;
            Vec3 c = mPos.subtract(camera);
            // faces the camera, swaying, spinning as it goes
            float yaw = (float) Math.atan2(-c.x, -c.z) + Mth.sin(t * 1.3f) * 0.5f + f2 * 3;
            float glow = 0.6f + 0.4f * Mth.sin(t * 12) * ramp(t, 1.6f, 3.1f) + (t > 3.0f && t < 3.25f ? 1 : 0);
            Vector3f cv = c.toVector3f();
            plane(source.getBuffer(RenderType.eyes(flyGlow)), cv, yaw, sc, Math.min(1, glow));
            plane(source.getBuffer(RenderType.entityCutoutNoCull(flyCore)), cv, yaw, sc * 0.5f, 1);
        }
        float fk = (t - 3.15f) / 0.14f;
        if (fk >= 0 && fk < 1) {
            Vector3f at = mPos.subtract(camera).toVector3f();
            FxDraw.billboard(at, 0.7f * U * (0.5f + 0.8f * easeOut(fk)) * 2, 0, FxDraw.SOFT, 0, FLASH, 1 - fk, true);
        }
        // the power drained in wisps of ink (each with its own size, delay and curve)
        if (t > 1.6f && t < 3.6f) {
            Vector3f to = mPos.subtract(camera).toVector3f();
            Vector3f base = s.body.subtract(camera).toVector3f();
            for (int i = 0; i < 70; i++) {
                float h0 = hash(i, 0), h1 = hash(i, 1), h2 = hash(i, 2), h3 = hash(i, 3), h4 = hash(i, 4);
                float per = 0.5f + h1 * 0.4f, st = 1.6f + h0 * (3.1f - 1.6f - 0.3f), k = (t - st) / per;
                if (k <= 0 || k >= 1) {
                    continue;
                }
                Vector3f a = new Vector3f(base).add((h2 - 0.5f) * 0.5f, 0.15f + h3 * 0.55f, (h0 - 0.5f) * 0.5f);
                float e2 = k * k;
                Vector3f p = new Vector3f(a).lerp(to, e2);
                p.x += Mth.sin(k * Mth.PI) * (h2 - 0.5f) * 0.8f * U;
                p.z += Mth.sin(k * Mth.PI) * (h3 - 0.5f) * 0.8f * U;
                float size = (0.05f + 0.07f * h3) * (1 - 0.5f * k) * U * 1.6f;
                float[] col = h4 < 0.3f ? VIOLET : DARK;
                JjFx.inkShard(p, size, h0 * 6 + k * 5, h1 * 6, col, VIOLET);
            }
        }
    }

    private static float hash(int i, int k) {
        int h = i * 374761393 + k * 668265263 + 77 * 982451653;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) >>> 0 & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }

    // A square standing up, turned by yaw, half size h, at c (camera-relative).
    private static void plane(VertexConsumer out, Vector3f c, float yaw, float h, float alpha) {
        float cx = Mth.cos(yaw) * h, cz = -Mth.sin(yaw) * h;
        int a = Math.round(Mth.clamp(alpha, 0, 1) * 255);
        vertex(out, c.x - cx, c.y - h, c.z - cz, 0, 1, a);
        vertex(out, c.x + cx, c.y - h, c.z + cz, 1, 1, a);
        vertex(out, c.x + cx, c.y + h, c.z + cz, 1, 0, a);
        vertex(out, c.x - cx, c.y + h, c.z - cz, 0, 0, a);
    }

    private static void vertex(VertexConsumer out, float x, float y, float z, float u, float v, int a) {
        out.addVertex(x, y, z).setColor(a, a, a, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0, 1, 0);
    }

    // The flying M (the preview's flyM): edge violet, core near black; its glow the silhouette blurred, in violet.
    private static boolean flyTextures() {
        if (flyCore != null) {
            return true;
        }
        if (!MajinMarkLayer.bitmap()) {
            return false;
        }
        int W = MajinMarkLayer.MW;
        NativeImage core = new NativeImage(W, W, true);
        NativeImage glow = new NativeImage(W, W, true);
        float[] sil = new float[W * W];
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                int i = y * W + x;
                if (!MajinMarkLayer.on[i]) {
                    core.setPixelRGBA(x, y, 0);
                    continue;
                }
                sil[i] = 1;
                core.setPixelRGBA(x, y, MajinMarkLayer.edge[i] ? MajinMarkLayer.abgr(255, 200, 110, 255) : MajinMarkLayer.abgr(255, 20, 8, 30));
            }
        }
        // glow over a square twice the size: each pixel two of the drawing's, blurred ~6 px
        for (int gy = 0; gy < W; gy++) {
            for (int gx = 0; gx < W; gx++) {
                float sum = 0;
                int n = 0;
                for (int dy = -6; dy <= 6; dy += 2) {
                    for (int dx = -6; dx <= 6; dx += 2) {
                        int mx = gx * 2 - 25 + dx, my = gy * 2 - 25 + dy;
                        n++;
                        if (mx >= 0 && my >= 0 && mx < W && my < W) {
                            sum += sil[my * W + mx];
                        }
                    }
                }
                float a = Mth.clamp(sum / n * 2.2f, 0, 1);
                glow.setPixelRGBA(gx, gy, MajinMarkLayer.abgr(255, Math.round(178 * a), Math.round(90 * a), Math.round(255 * a)));
            }
        }
        var tm = Minecraft.getInstance().getTextureManager();
        ResourceLocation c = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "majin_fly_core");
        ResourceLocation g = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "majin_fly_glow");
        tm.register(c, new DynamicTexture(core));
        DynamicTexture gt = new DynamicTexture(glow);
        tm.register(g, gt);
        gt.setFilter(true, false);
        flyCore = c;
        flyGlow = g;
        return true;
    }
}
