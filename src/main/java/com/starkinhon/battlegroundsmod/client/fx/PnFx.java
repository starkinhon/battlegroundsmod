// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.epic.BakedBlocks;
import com.starkinhon.battlegroundsmod.client.fx.shig.ShigDraw;
import com.starkinhon.battlegroundsmod.power.powers.pain.PnNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Pain's look on the client (power/powers/pain/PnNet, SubNet kinds 760-779), the approved preview's
// (forja/pain-kit, https://claude.ai/artifact/C2A8tcKC2xjrWUMifbtZcz) pieces with its numbers:
//   the Shinra shells (makeShell: rim and Rinnegan rings round an axis), the ring on the ground or in the air (makeRing),
//   the Chibaku's black core, the blocks gathering into the moon, the dome or the storm's orbit (copies of the blocks
//   the client sees in the ring before the server takes them) and bursting out, the chakra rods, Asura's arms and
//   missiles with their marks, the soul pulled out, the body outlines (Humano's warning, Preta, the stone), the grey
//   world and the hits (shake, manga frame, flash, ripple). One shader (souls_pain), its Mode per piece.
public final class PnFx {
    static ShaderInstance shader;
    private static final Random RND = new Random();
    private static float partial;

    // The preview's colours pushed towards lilac: in the game there is no bloom and the additive light on a bright sky
    // washed them out to white (Stark's test 5/12).
    private static final float[] LILAC = {0.80f, 0.70f, 1f}, LILAC_B = {0.68f, 0.56f, 1f}, RING_C = {0.74f, 0.62f, 1f}, RING_H = {0.80f, 0.70f, 1f},
            RING_S = {0.66f, 0.52f, 1f}, MARK_C = {1f, 0.48f, 0.29f};

    private record Shell(Vec3 o, float R, int dur, int style, double born, Vec3 axis) {
    }

    private record Disk(Vec3 pos, Vec3 normal, float from, int dur, boolean in, double born, float[] col) {
    }

    private static final class Core {
        Vec3 pos, prev;
        float size;
        int phase;
        double updated;
    }

    private static final class Piece {
        BlockState state;
        Vec3 from;
        Vector3f slot;
        double t0;
        float fly;
        float swirl;
    }

    private static final class Gather {
        int mode;
        Vec3 center, prev;
        float spin;
        double updated;
        final List<Vector3f> slots = new ArrayList<>();
        int next;
        final List<Piece> flying = new ArrayList<>();
        final List<Piece> settled = new ArrayList<>();
        final List<Piece> toBake = new ArrayList<>();
        final List<BakedBlocks> baked = new ArrayList<>();
        double lastR;
        Vec3 ringAt;
        double born;
        int max;

        void close() {
            baked.forEach(BakedBlocks::close);
            baked.clear();
        }
    }

    private static final class Deb {
        BlockState state;
        Vec3 pos, vel;
        Vector3f axis;
        float spin, life;
        double born;
    }

    private static final class Rod {
        Vec3 pos, dir, offset;
        int state, entity;
        double born, until;
    }

    private static final class Missile {
        Vec3 from, bend, to;
        double born;
        int flight;

        // Where it is k of the way (the preview's curve, slow off the arm and fast at the end).
        Vec3 at(double k) {
            double kk = Math.pow(Mth.clamp(k, 0, 1), 1.4);
            return from.lerp(bend, kk).lerp(bend.lerp(to, kk), kk);
        }
    }

    // The mechanical arms of Asura, out from born to until.
    private record Arms(double born, double until, int[] shots, double[] shotAt) {
    }

    private record Mark(Vec3 pos, double born, int life) {
    }

    private static final class Soul {
        int caster, phase;
        double born, until;
        Vec3 at;
    }

    private static final class Outline {
        Entity body;
        double until;
        int style;
        float amt;
    }

    private record Drain(int caster, int target, double born, int life) {
    }

    // The Rinnegan lit up while a technique is cast (the preview's eyes()): two small rings on the face.
    private record Eyes(int entity, double born, int life, float strength) {
    }

    private static final List<Shell> SHELLS = new ArrayList<>();
    private static final List<Disk> DISKS = new ArrayList<>();
    private static final Map<Integer, Core> CORES = new HashMap<>();
    private static final Map<Integer, Gather> GATHERS = new HashMap<>();
    private static final List<Deb> DEBS = new ArrayList<>();
    private static final Map<Integer, Rod> RODS = new HashMap<>();
    private static final Map<Integer, Missile> MISSILES = new HashMap<>();
    private static final List<Mark> MARKS = new ArrayList<>();
    private static final Map<Integer, Arms> ARMS = new HashMap<>();
    private static final Map<Integer, Soul> SOULS = new HashMap<>();
    private static final Map<Integer, Outline> OUTLINES = new HashMap<>();
    private static final List<Drain> DRAINS = new ArrayList<>();
    private static final List<Eyes> EYES = new ArrayList<>();
    private static double greyUntil = -1, greyBorn;
    private static float greyAmt;
    private static Vec3 greyPos = Vec3.ZERO;

    private static final int DEB_MAX = 1600, PIECES_MOON = 3200, PIECES_DOME = 520, PIECES_STORM = 900;

    private PnFx() {
    }

    public static void register(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "souls_pain"),
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY), s -> shader = s);
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Could not load Pain's shader", e);
        }
    }

    static boolean handles(int kind) {
        return PnNet.has(kind);
    }

    private static double now() {
        return ScreenFx.now();
    }

    private static double clock() {
        return (ScreenFx.now() + partial) / 20.0;
    }

    private static float near(Vec3 pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.cameraEntity == null) {
            return 0;
        }
        double d = mc.cameraEntity.position().distanceTo(pos);
        return (float) Mth.clamp(1 - (d - 24) / 60, 0, 1);
    }

    private static void shake(float a, Vec3 pos) {
        float n = near(pos);
        if (a * n > 0.01f) {
            ScreenShake.start(a * n, Math.max(3, Math.round(a / 1.4f * 20)));
        }
    }

    // the preview's ripple(at, maxR, dur, pow): a ring of bent space running out
    private static void ripple(Vec3 at, float maxR, float dur, float pow) {
        if (near(at) > 0) {
            ScreenFx.warp(at, maxR, 0.5f * pow, 2.5f / Math.max(0.2f, dur), 0, new Vec3(0, 1, 0), 0xC7B8E6, 0.05f, Math.max(4, Math.round(dur * 20)), -1,
                    null, 0);
        }
    }

    // the preview's hitFx: manga frame, shake, flash, ripple
    // ---------- the dust (the preview's spawnDust: soft clouds, the mod's procedural smoke) ----------
    // Colours of the preview's DUSTC.
    private static final int EARTH = 0x8F7A62, LIGHT = 0xC9BBA5, DARK = 0x5E544C, LILAC_D = 0xD9CCFF, FIRE = 0xFF8A3A, FIRE_2 = 0xFFD27A, SMOKE = 0x3B3836;

    // v in blocks per second and life in seconds, as the preview writes them; size its sprite's size. Pain's own dust,
    // drawn like the preview's dustPts (a soft round disc, lit from above, Mode 5), not the mod's jump/dash smoke sprite.
    private static final int DUST_MAX = 4000;
    private static final List<Dust> DUSTS = new ArrayList<>();

    private static final class Dust {
        double x, y, z, px, py, pz, vx, vy, vz;
        final double s0, life, a;
        final float r, g, b;
        // fire and soul light: drawn over the clouds and as bright at night
        final boolean glow;
        double t;

        Dust(Vec3 p, Vec3 v, double s0, double life, int color, double a, boolean glow) {
            this.glow = glow;
            x = px = p.x;
            y = py = p.y;
            z = pz = p.z;
            vx = v.x;
            vy = v.y;
            vz = v.z;
            this.s0 = s0;
            this.life = life;
            this.a = a;
            r = (color >> 16 & 255) / 255f;
            g = (color >> 8 & 255) / 255f;
            b = (color & 255) / 255f;
        }
    }

    private static void dust(Vec3 p, Vec3 v, double size, double life, int color, double alpha) {
        dust(p, v, size, life, color, alpha, false);
    }

    private static void glow(Vec3 p, Vec3 v, double size, double life, int color, double alpha) {
        dust(p, v, size, life, color, alpha, true);
    }

    private static void dust(Vec3 p, Vec3 v, double size, double life, int color, double alpha, boolean glow) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.cameraEntity == null || mc.cameraEntity.distanceToSqr(p) > 160 * 160) {
            return;
        }
        if (DUSTS.size() >= DUST_MAX) {
            DUSTS.remove(0);
        }
        DUSTS.add(new Dust(p, v, size, Math.max(0.1, life), color, alpha, glow));
    }

    // The preview's updateDust, one tick at a time.
    private static void tickDust() {
        double dt = 0.05;
        DUSTS.removeIf(d -> {
            d.t += dt;
            if (d.t > d.life) {
                return true;
            }
            d.px = d.x;
            d.py = d.y;
            d.pz = d.z;
            d.x += d.vx * dt;
            d.y += d.vy * dt;
            d.z += d.vz * dt;
            double f = 1 - 1.6 * dt;
            d.vx *= f;
            d.vy *= f;
            d.vz *= f;
            d.vy += 0.4 * dt;
            return false;
        });
    }

    private static void renderDust(Vec3 camera, float partialTick, float t) {
        if (DUSTS.isEmpty()) {
            return;
        }
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        // the preview has no night: at night the dust darkens with the sky (getSkyDarken 0.2 .. 1)
        float day = level == null ? 1 : Mth.clamp(0.35f + 0.65f * (level.getSkyDarken(partialTick) - 0.2f) / 0.8f, 0.35f, 1f);
        renderDust(camera, partialTick, t, false, day);
        // the fire keeps its light (the preview's bloom made it brighter than white)
        renderDust(camera, partialTick, t, true, 1.25f);
    }

    // A soft disc facing the camera, h its half size (Mode 5).
    private static void disc(BufferBuilder b, float x, float y, float z, float h, int color, float alpha) {
        net.minecraft.client.Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f left = cam.getLeftVector(), up = cam.getUpVector(), look = cam.getLookVector();
        float lx = left.x() * h, ly = left.y() * h, lz = left.z() * h, ux = up.x() * h, uy = up.y() * h, uz = up.z() * h;
        float[][] c = {{x + lx + ux, y + ly + uy, z + lz + uz, 0, 0}, {x - lx + ux, y - ly + uy, z - lz + uz, 1, 0},
                {x - lx - ux, y - ly - uy, z - lz - uz, 1, 1}, {x + lx - ux, y + ly - uy, z + lz - uz, 0, 1}};
        for (int j : new int[] {0, 1, 2, 0, 2, 3}) {
            ShigDraw.v(b, c[j][0], c[j][1], c[j][2], (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, alpha, c[j][3], c[j][4],
                    0, 0, 0, 0, -look.x(), -look.y(), -look.z());
        }
    }

    // A flame standing at p, r wide, for this frame: soft discs one over the other, narrower and swaying more as they rise,
    // blue outside and white at the heart.
    private static void flame(BufferBuilder b, Vec3 p, float r, float t) {
        net.minecraft.client.Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f left = cam.getLeftVector();
        for (int layer = 0; layer < 2; layer++) {
            int color = layer == 0 ? 0x4F8CF5 : 0xDCEBFF;
            float w = layer == 0 ? 1 : 0.55f, tall = layer == 0 ? 3.4f : 1.9f;
            for (int i = 0; i < 9; i++) {
                float k = i / 8f, h = r * w * (1 - 0.8f * k) * (1 + 0.1f * Mth.sin(t * 11 + i));
                float sway = r * 0.55f * k * Mth.sin(t * 8 - i * 0.7f);
                float x = (float) p.x + left.x() * sway, y = (float) p.y + r * tall * k, z = (float) p.z + left.z() * sway;
                disc(b, x, y, z, h, color, 0.75f - 0.35f * k);
            }
        }
    }

    private static void renderDust(Vec3 camera, float partialTick, float t, boolean glow, float lit) {
        net.minecraft.client.Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f left = cam.getLeftVector(), up = cam.getUpVector();
        Vector3f look = cam.getLookVector();
        BufferBuilder b = ShigDraw.begin();
        int n = 0;
        for (Dust d : DUSTS) {
            if (d.glow != glow) {
                continue;
            }
            double k = Mth.clamp((d.t + partialTick * 0.05) / d.life, 0, 1);
            float a = (float) (d.a * Math.min(1, k * 10) * (1 - k) * (1 - k));
            if (a <= 0.004f) {
                continue;
            }
            // gl_PointSize = aSize * 450 / depth on the preview's canvas: about a quarter of the size as world radius
            float h = (float) (0.25 * d.s0 * (1 + 1.8 * easeOut(k, 2)));
            float x = (float) (Mth.lerp(partialTick, d.px, d.x) - camera.x);
            float y = (float) (Mth.lerp(partialTick, d.py, d.y) - camera.y);
            float z = (float) (Mth.lerp(partialTick, d.pz, d.z) - camera.z);
            float lx = left.x() * h, ly = left.y() * h, lz = left.z() * h;
            float ux = up.x() * h, uy = up.y() * h, uz = up.z() * h;
            // corners: (u, v) = (0,0) top-left .. (1,1) bottom-right, as gl_PointCoord
            float[][] c = {{x + lx + ux, y + ly + uy, z + lz + uz, 0, 0}, {x - lx + ux, y - ly + uy, z - lz + uz, 1, 0},
                    {x - lx - ux, y - ly - uy, z - lz - uz, 1, 1}, {x + lx - ux, y + ly - uy, z + lz - uz, 0, 1}};
            int[] idx = {0, 1, 2, 0, 2, 3};
            for (int i : idx) {
                ShigDraw.v(b, c[i][0], c[i][1], c[i][2], d.r, d.g, d.b, a, c[i][3], c[i][4], 0, 0, 0, 0, -look.x(), -look.y(), -look.z());
            }
            n++;
        }
        if (n == 0) {
            b.build();
            return;
        }
        set(5, 1, 0, new float[] {lit, lit, lit}, t);
        ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
    }

    private static int mixC(int a, int b, float k) {
        int r = Math.round(Mth.lerp(k, a >> 16 & 255, b >> 16 & 255));
        int g = Math.round(Mth.lerp(k, a >> 8 & 255, b >> 8 & 255));
        int bl = Math.round(Mth.lerp(k, a & 255, b & 255));
        return r << 16 | g << 8 | bl;
    }

    private static double rr(double a, double b) {
        return a + RND.nextDouble() * (b - a);
    }

    private static int groundY(Level level, double x, double z) {
        return topY(level, Mth.floor(x), Mth.floor(z));
    }

    // Top of the ground (the air above it). The client has no MOTION_BLOCKING_NO_LEAVES heightmap (it answers the world's
    // bottom: the moon was built from bedrock), so MOTION_BLOCKING, stepping down through leaves.
    private static int topY(Level level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y - 1, z);
        while (p.getY() > level.getMinBuildHeight() && level.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) {
            p.move(0, -1, 0);
        }
        return p.getY() + 1;
    }

    // The preview's burst(): a puff out of one point.
    private static void puffs(Vec3 at, int n, int color, double spd, double size, double life) {
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(rr(-1, 1), rr(-0.2, 1), rr(-1, 1)).normalize().scale(rr(0.4, 1) * spd);
            dust(at, d, size * rr(0.7, 1.2), life * rr(0.7, 1.2), color, 0.5);
        }
    }

    // In front of each shell where it meets the ground, every tick (the preview's shinra(): dust rolling out with the wave).
    private static void shellDust(Level level, double t) {
        for (Shell sh : SHELLS) {
            double k = Mth.clamp((t - sh.born) / sh.dur, 0, 1);
            // (the big one has a whole wall of dust instead: fx/ult/AtoVila)
            if (k >= 0.9 || near(sh.o) <= 0 || sh.style == 1 && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.cobre("pain.vila")) {
                continue;
            }
            float R = (float) (0.4 + sh.R * easeOut(k, sh.style == 1 ? 2.2 : 3));
            double h = sh.o.y - groundY(level, sh.o.x, sh.o.z);
            if (R <= h) {
                continue;
            }
            double rg = Math.sqrt(R * R - h * h);
            int n = (int) Math.min(sh.style == 1 ? 40 : 26, rg * 1.2);
            for (int i = 0; i < n; i++) {
                double a = RND.nextDouble() * Math.PI * 2, x = sh.o.x + Math.cos(a) * rg, z = sh.o.z + Math.sin(a) * rg;
                dust(new Vec3(x, groundY(level, x, z) + rr(0.2, 1.5), z), new Vec3(Math.cos(a) * rr(6, 14), rr(0.5, 3), Math.sin(a) * rr(6, 14)),
                        rr(1.6, 3.2), rr(1.4, 2.6), RND.nextFloat() > 0.6f ? LIGHT : EARTH, 0.5);
            }
        }
    }

    // Rods and missiles in flight: a thin trail (the preview's dark and light puffs). The Chibaku ball has none (Stark 5/12).
    private static void trails(double t) {
        for (Rod r : RODS.values()) {
            if (r.state == 0 && r.pos != null && RND.nextFloat() < 0.9f) {
                dust(r.pos, new Vec3(rr(-0.3, 0.3), rr(0, 0.3), rr(-0.3, 0.3)), 0.35, 0.35, DARK, 0.5);
            }
        }
        for (Missile m : MISSILES.values()) {
            // smoke laid along the way flown this tick, not one puff a tick (they fly two blocks in it), and a flame behind
            for (int i = 0; i < 12; i++) {
                double k = (t - m.born - i / 12.0) / m.flight;
                if (k <= 0 || k >= 1) {
                    continue;
                }
                if (i % 2 == 0) {
                    dust(m.at(k), new Vec3(rr(-0.3, 0.3), rr(0, 0.4), rr(-0.3, 0.3)), rr(0.4, 0.65), rr(0.7, 1.1), LIGHT, 0.4);
                }
                glow(m.at(k), Vec3.ZERO, 0.5, 0.14, RND.nextBoolean() ? FIRE : FIRE_2, 0.8);
            }
        }
    }

    private static void hitFx(Vec3 p, boolean big) {
        float n = near(p);
        if (n <= 0) {
            return;
        }
        if (big) {
            ScreenFx.impactFrame(new int[] {4, 3}, 1, 0xD9CCFF, p, 0);
        } else {
            ScreenFx.impactFrame(new int[] {3}, 1, 0xD9CCFF, p, 0);
        }
        shake(big ? 0.7f : 0.35f, p);
        for (int i = 0; i < (big ? 40 : 22); i++) {
            Vec3 d = new Vec3(rr(-1, 1), rr(0, 1.2), rr(-1, 1)).normalize();
            dust(p, d.scale(rr(4, 10) * (big ? 1.4 : 1)), rr(1, 2) * (big ? 1.4 : 1), rr(0.6, 1.3), mixC(LIGHT, LILAC_D, RND.nextFloat() * 0.4f), 0.45);
        }
        ScreenFx.flash(0xFFFFFF, (big ? 0.35f : 0.15f) * n, 5);
        ripple(p, big ? 7 : 4, 0.45f, 0.9f);
    }

    // The preview's boom(): a missile of Asura bursting. Fire and dark smoke; only the last one has the manga frame, eight
    // of them in less than a second made the screen blink.
    private static void boom(Vec3 p, boolean last) {
        float n = near(p);
        if (n <= 0) {
            return;
        }
        if (last) {
            ScreenFx.impactFrame(new int[] {3}, 1, 0xFFD27A, p, 0);
            ScreenFx.flash(0xFFE2B8, 0.25f * n, 5);
        }
        shake(last ? 0.9f : 0.45f, p);
        for (int i = 0; i < (last ? 44 : 26); i++) {
            Vec3 d = new Vec3(rr(-1, 1), rr(0, 1.2), rr(-1, 1)).normalize();
            glow(p, d.scale(rr(4, 11)), rr(1.6, 3), rr(0.35, 0.75), RND.nextFloat() > 0.4f ? FIRE : FIRE_2, 0.95);
            dust(p.add(d), d.scale(rr(2, 5)), rr(1.8, 3.6), rr(1.5, 2.6), SMOKE, 0.55);
        }
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5 + rr(-0.2, 0.2);
            dust(p, new Vec3(Math.cos(a) * rr(7, 11), rr(0.4, 1.4), Math.sin(a) * rr(7, 11)), rr(1.4, 2.4), rr(0.8, 1.4), EARTH, 0.5);
        }
    }

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        double t = now();
        switch (kind) {
            case PnNet.SHELL -> {
                int style = Math.round(c);
                if (style == 1) {
                    com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.vila(id, true, pos, a, b);
                }
                if (style >= 0) {
                    Vec3 axis = dir.lengthSqr() > 1.0E-4 ? dir.normalize() : new Vec3(0, 1, 0);
                    SHELLS.add(new Shell(pos, a, Math.max(1, Math.round(b)), style, t, axis));
                    ripple(pos, a * (style == 1 ? 1.03f : 0.92f), b / 20f * 1.4f, style == 1 ? 1.3f : 1.1f);
                    shake(style == 1 ? 1.8f : style == 2 ? 2.0f : a > 12 ? 1.1f : 0.6f, pos);
                    if (near(pos) > 0) {
                        ScreenFx.flash(0xFFFFFF, Math.min(0.95f, 0.2f + a / 100f) * near(pos), 6);
                    }
                }
            }
            case PnNet.RING -> {
                if (a == 30) {
                    com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.vila(id, false, pos, a, b);
                }
                Vec3 n = dir.lengthSqr() > 1.0E-4 ? dir.subtract(pos).normalize() : new Vec3(0, 1, 0);
                Vec3 at = dir.lengthSqr() > 1.0E-4 ? pos : pos.add(0, 0.05, 0);
                float[] col = a <= 2 ? RING_S : dir.lengthSqr() > 1.0E-4 ? RING_H : RING_C;
                DISKS.add(new Disk(at, n, a, Math.max(1, Math.round(b)), c > 0.5f, t, col));
            }
            case PnNet.CORE -> {
                if (c > 0.5f) {
                    CORES.remove(id);
                    return;
                }
                Core core = CORES.computeIfAbsent(id, k -> new Core());
                core.prev = core.pos == null ? pos : core.pos;
                core.pos = pos;
                core.size = a;
                core.phase = Math.round(b);
                core.updated = t;
                Gather g = GATHERS.get(id);
                if (g != null && g.mode == 0 && core.phase == 2) {
                    g.prev = g.center;
                    g.center = pos;
                    g.updated = t;
                }
            }
            case PnNet.PULL -> pull(id, pos, dir, a, b, Math.round(c), t);
            case PnNet.MOON_AT -> {
                Gather g = GATHERS.get(id);
                if (g == null) {
                    g = gather(id, Math.round(b) == 1 ? 1 : 0, pos, t);
                }
                g.prev = g.center;
                g.center = pos;
                g.updated = t;
                if (g.mode == 0) {
                    g.spin += 0.02f + a * 0.05f;
                    if (RND.nextFloat() < 0.4f) {
                        shake(0.3f, pos);
                    }
                }
            }
            case PnNet.BURST -> burst(id, pos, a);
            case PnNet.ROD -> rod(id, pos, dir, Math.round(a), Math.round(b), c, t);
            case PnNet.PULL_ONE -> {
                if (a < 0.5f) {
                    ripple(pos, 5, 0.5f, 0.8f);
                    shake(0.3f, pos);
                }
            }
            case PnNet.HULL -> {
                if (a <= 0) {
                    OUTLINES.remove(id);
                } else {
                    Outline o = OUTLINES.computeIfAbsent(id, k -> new Outline());
                    o.body = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
                    o.until = t + a;
                    o.style = Math.round(b);
                    o.amt = Math.max(0.6f, Math.min(2f, c));
                }
            }
            case PnNet.SOUL -> {
                int target = Math.round(b);
                if (c > 1.5f) {
                    Soul s = SOULS.get(target);
                    if (s != null) {
                        s.at = null;
                        s.phase = 2;
                        s.born = t;
                        s.until = t + 8;
                    }
                } else {
                    Soul s = SOULS.computeIfAbsent(target, k -> new Soul());
                    s.caster = id;
                    s.phase = Math.round(c);
                    s.born = t;
                    s.until = t + a;
                    s.at = null;
                    if (s.phase == 1) {
                        soulOut(s, target);
                    }
                }
            }
            case PnNet.ARMS -> {
                if (a <= 0) {
                    ARMS.remove(id);
                    PainLauncher.gone(id);
                } else {
                    ARMS.put(id, new Arms(t, t + a, new int[PainLauncher.ARMS], new double[] {-100, -100, -100, -100}));
                }
            }
            case PnNet.MISSILE -> {
                if (a > 0.5f) {
                    MISSILES.remove(id);
                    return;
                }
                Missile m = new Missile();
                // id = the caster's * 16 + the shot (Asura.missile): out of the arm as it is drawn here
                int caster = (id - 2_000_000) / 16, arm = (id - 2_000_000) % 16 % PainLauncher.ARMS;
                Arms arms = ARMS.get(caster);
                Vec3 mouth = arms == null || FxAnchor.firstPersonSelf(caster) ? null : PainLauncher.mouth(caster, arm);
                if (arms != null) {
                    arms.shots()[arm]++;
                    arms.shotAt()[arm] = t;
                }
                // (a mouth far from there is an old one: he is not on this screen now)
                m.from = mouth == null || mouth.distanceToSqr(pos) > 12 ? pos : mouth;
                m.to = dir;
                m.bend = pos.lerp(dir, 0.4).add(0, c, 0);
                m.born = t;
                m.flight = Math.max(1, Math.round(b));
                MISSILES.put(id, m);
                puffs(m.from, 6, LIGHT, 3, 0.8, 0.6);
                glow(m.from, Vec3.ZERO, 1.6, 0.15, FIRE_2, 0.95);
                shake(0.12f, pos);
            }
            case PnNet.MARK -> MARKS.add(new Mark(pos, t, Math.max(2, Math.round(a))));
            case PnNet.STORM -> {
                if (a < 0.5f) {
                    Gather g = gather(id, 2, pos, t);
                    g.center = pos;
                } else {
                    burst(id, pos, a > 1.5f ? 0.5f : 1.3f);
                }
            }
            case PnNet.HIT -> {
                if (a > 1.5f) {
                    boom(pos, a > 2.5f);
                } else {
                    hitFx(pos, a > 0.5f);
                }
            }
            case PnNet.GREY -> {
                greyAmt = a;
                greyBorn = t;
                greyUntil = t + b;
                greyPos = pos;
            }
            case PnNet.DRAIN -> DRAINS.add(new Drain(id, Math.round(b), t, Math.max(2, Math.round(a))));
            case PnNet.EYES -> {
                EYES.removeIf(e -> e.entity() == id);
                EYES.add(new Eyes(id, t, Math.max(2, Math.round(b)), Mth.clamp(a, 0, 1)));
            }
            default -> {
            }
        }
    }

    // ---------- the blocks gathering ----------

    private static Gather gather(int id, int mode, Vec3 center, double t) {
        Gather old = GATHERS.get(id);
        if (old != null && old.mode == mode) {
            return old;
        }
        if (old != null) {
            burst(id, old.center, 0.6f);
        }
        Gather g = new Gather();
        g.mode = mode;
        g.center = center;
        g.prev = center;
        g.born = t;
        g.updated = t;
        g.max = mode == 0 ? PIECES_MOON : mode == 1 ? PIECES_DOME : PIECES_STORM;
        List<float[]> s = new ArrayList<>();
        if (mode == 0) {
            // the moon: from the inside out up to radius 12, a little jitter on the shells
            for (int x = -13; x <= 13; x++) {
                for (int y = -13; y <= 13; y++) {
                    for (int z = -13; z <= 13; z++) {
                        float r = (float) Math.sqrt(x * x + y * y + z * z) + (hash(x * 7 + y, z * 5 - y) - 0.5f) * 1.4f;
                        if (r <= 12) {
                            s.add(new float[] {r, x, y, z});
                        }
                    }
                }
            }
        } else if (mode == 1) {
            // the dome: a shell round the target, 2.6 to 4.3, filled in no order
            for (int x = -5; x <= 5; x++) {
                for (int y = -5; y <= 5; y++) {
                    for (int z = -5; z <= 5; z++) {
                        float r = (float) Math.sqrt(x * x + y * y + z * z) + (hash(x * 5 + y, z * 3 - y) - 0.5f) * 0.8f;
                        if (r >= 2.6f && r <= 4.3f) {
                            s.add(new float[] {hash(x * 13 + z, y * 7 + x), x, y, z});
                        }
                    }
                }
            }
        } else {
            // the storm: a thick ring round him, 4 to 11 out, a few blocks up and down
            for (int i = 0; i < 2400; i++) {
                double ang = RND.nextDouble() * Math.PI * 2, r = 4 + RND.nextDouble() * 7;
                s.add(new float[] {RND.nextFloat(), (float) (Math.cos(ang) * r), (float) (RND.nextGaussian() * 1.4 + 1), (float) (Math.sin(ang) * r)});
            }
        }
        s.sort((p, q) -> Float.compare(p[0], q[0]));
        for (float[] p : s) {
            g.slots.add(new Vector3f(p[1], p[2], p[3]));
        }
        GATHERS.put(id, g);
        return g;
    }

    private static float hash(int x, int z) {
        int h = x * 374761393 ^ z * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) >>> 0 & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }

    // The ring between the last radius and a (around pos, on the ground at pos.y, b deep) goes into the gathering at dir:
    // the client copies what it sees there now (the server takes it 2 ticks later).
    private static void pull(int id, Vec3 pos, Vec3 at, float a, float b, int mode, double t) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Gather g = GATHERS.get(id);
        if (g == null || g.mode != mode) {
            g = gather(id, mode, at, t);
        }
        if (mode == 1) {
            // the dome's pull goes on along the way: each message is its own little disk
            g.lastR = 0;
            g.center = at;
        }
        int ground = (int) Math.floor(pos.y);
        double r0 = g.lastR, r1 = a;
        if (r1 <= r0) {
            return;
        }
        g.lastR = r1;
        for (int i = 0; i < (mode == 1 ? 3 : 6); i++) {
            double ang = RND.nextDouble() * Math.PI * 2, rr0 = r1 * rr(0.85, 1.05), x = pos.x + Math.cos(ang) * rr0, z = pos.z + Math.sin(ang) * rr0;
            dust(new Vec3(x, groundY(level, x, z) + 0.5, z), new Vec3(-Math.cos(ang) * 2, rr(1, 4), -Math.sin(ang) * 2), rr(1.4, 2.6), rr(1.2, 2.2),
                    RND.nextFloat() > 0.5f ? EARTH : LIGHT, 0.45);
        }
        int R = Mth.ceil(r1);
        int cx = Mth.floor(pos.x), cz = Mth.floor(pos.z);
        float share = mode == 0 ? 1f : 0.7f;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= r0 || d > r1 || d < (mode == 0 || mode == 2 ? 2.2 : 0)) {
                    continue;
                }
                int x = cx + dx, z = cz + dz;
                if (!level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                double u = d / Math.max(1, mode == 1 ? r1 : 30);
                int top = topY(level, x, z) - 1;
                int floor = (int) Math.round(Math.min(top, ground) - b * Math.sqrt(Math.max(0, 1 - Math.min(1, u * u))));
                for (int y = top; y > floor; y--) {
                    if (g.next >= g.slots.size() || g.flying.size() + g.settled.size() >= g.max) {
                        return;
                    }
                    p.set(x, y, z);
                    BlockState s = level.getBlockState(p);
                    // bedrock and the like never leave the ground on the server: never copy them up
                    if (s.isAir() || !s.getFluidState().isEmpty() || s.getDestroySpeed(level, p) < 0) {
                        continue;
                    }
                    float keep = (y > ground ? 0.6f : y >= ground - 1 ? 0.55f : 0.3f) * share;
                    if (RND.nextFloat() > keep) {
                        continue;
                    }
                    Piece pc = new Piece();
                    pc.state = s;
                    pc.from = new Vec3(x + 0.5, y + 0.5, z + 0.5);
                    pc.slot = g.slots.get(g.next++);
                    pc.t0 = t / 20.0 + (mode == 0 ? RND.nextFloat() * 1.2 : RND.nextFloat() * 0.15);
                    pc.fly = mode == 0 ? 2.2f + RND.nextFloat() * 0.8f : mode == 1 ? 0.35f + RND.nextFloat() * 0.15f : 0.7f + RND.nextFloat() * 0.3f;
                    pc.swirl = (RND.nextFloat() - 0.5f) * (mode == 0 ? 10 : 3);
                    g.flying.add(pc);
                }
            }
        }
    }

    private static void burst(int id, Vec3 o, float pow) {
        puffs(o, (int) (60 * Math.min(1.5f, pow)), LIGHT, 16 * pow, 2.4, 1.6);
        puffs(o, (int) (30 * Math.min(1.5f, pow)), EARTH, 9 * pow, 3, 2.2);
        Gather g = GATHERS.remove(id);
        if (g == null) {
            return;
        }
        double t = clock();
        List<Piece> all = new ArrayList<>(g.settled);
        all.addAll(g.flying);
        java.util.Collections.shuffle(all, RND);
        for (Piece pc : all) {
            if (DEBS.size() >= DEB_MAX) {
                break;
            }
            Vec3 p = piecePos(g, pc, t);
            Vec3 d = p.subtract(o);
            double L = d.length();
            d = L < 1.0E-3 ? new Vec3(RND.nextGaussian(), 1, RND.nextGaussian()).normalize() : d.scale(1 / L);
            double pw = (18 + RND.nextDouble() * 16) * pow;
            Deb db = new Deb();
            db.state = pc.state;
            db.pos = p;
            db.vel = new Vec3(d.x * pw, Math.abs(d.y) * pw * 0.7 + 4 + RND.nextDouble() * 6, d.z * pw);
            db.axis = new Vector3f(RND.nextFloat() - 0.5f, RND.nextFloat() - 0.5f, RND.nextFloat() - 0.5f).normalize();
            db.spin = (RND.nextFloat() - 0.5f) * 18;
            db.life = 3 + RND.nextFloat() * 2;
            db.born = t;
            DEBS.add(db);
        }
        g.close();
    }

    private static Vec3 slotWorld(Gather g, Vector3f s, double t) {
        Vec3 c = centerAt(g);
        float cs = Mth.cos(g.spin), sn = Mth.sin(g.spin);
        return c.add(s.x * cs + s.z * sn, s.y, -s.x * sn + s.z * cs);
    }

    private static Vec3 centerAt(Gather g) {
        double k = Mth.clamp((now() + partial - g.updated), 0, 1);
        return g.prev == null ? g.center : g.prev.lerp(g.center, k);
    }

    private static Vec3 piecePos(Gather g, Piece pc, double t) {
        Vec3 to = slotWorld(g, pc.slot, t);
        double k = Mth.clamp((t - pc.t0) / pc.fly, 0, 1);
        if (k <= 0) {
            return pc.from;
        }
        double kk = Math.pow(k, 2);
        Vec3 p = pc.from.lerp(to, kk);
        double side = Math.sin(k * Math.PI) * pc.swirl * 0.25;
        return p.add(Math.cos(pc.swirl) * side, Math.sin(k * Math.PI) * 1.5, Math.sin(pc.swirl) * side);
    }

    private static void rod(int id, Vec3 pos, Vec3 dir, int state, int entity, float ticks, double t) {
        Rod r = RODS.computeIfAbsent(id, k -> {
            Rod n = new Rod();
            n.born = t;
            return n;
        });
        r.pos = pos;
        r.dir = dir.lengthSqr() > 1.0E-6 ? dir.normalize() : r.dir == null ? new Vec3(0, 0, 1) : r.dir;
        r.state = state;
        r.entity = entity;
        r.until = state == 0 ? t + 4 : state == 3 ? t + 16 : t + ticks;
        if (state == 1) {
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(entity);
            r.offset = e == null ? Vec3.ZERO : pos.subtract(e.position());
        }
        if (state == 3) {
            r.born = t;
        }
    }

    // ---------- tick and render ----------

    public static boolean active() {
        return !SHELLS.isEmpty() || !DISKS.isEmpty() || !CORES.isEmpty() || !GATHERS.isEmpty() || !DEBS.isEmpty() || !RODS.isEmpty()
                || !MISSILES.isEmpty() || !MARKS.isEmpty() || !ARMS.isEmpty() || !SOULS.isEmpty() || !OUTLINES.isEmpty() || !DRAINS.isEmpty() || !EYES.isEmpty() || !DUSTS.isEmpty()
                || greyUntil > now();
    }

    public static void clear() {
        DUSTS.clear();
        SHELLS.clear();
        DISKS.clear();
        CORES.clear();
        GATHERS.values().forEach(Gather::close);
        GATHERS.clear();
        DEBS.clear();
        RODS.clear();
        MISSILES.clear();
        MARKS.clear();
        ARMS.clear();
        SOULS.clear();
        OUTLINES.clear();
        DRAINS.clear();
        EYES.clear();
        greyUntil = -1;
    }

    public static void tick() {
        if (Minecraft.getInstance().level == null) {
            clear();
            return;
        }
        double t = now();
        SHELLS.removeIf(s -> t - s.born > s.dur * FADE + 2);
        DISKS.removeIf(d -> t - d.born > d.dur + 2);
        CORES.values().removeIf(c -> t - c.updated > 8);
        MISSILES.values().removeIf(m -> t - m.born > m.flight + 6);
        MARKS.removeIf(m -> t - m.born > m.life);
        ARMS.values().removeIf(u -> t > u.until() + 1);
        soulDust(t);
        // a held soul waits a moment more for the word that it goes back: they used to cross, and it just vanished
        SOULS.values().removeIf(s -> t > s.until + (s.phase == 1 ? 12 : 1));
        // dead: it goes too. A respawned player keeps the id in a new body (at once with doImmediateRespawn, no dead body
        // seen here), and came back still turned to stone: another body under the same id ends it as well.
        OUTLINES.entrySet().removeIf(e -> {
            Outline o = e.getValue();
            Entity body = Minecraft.getInstance().level.getEntity(e.getKey());
            if (o.body == null) {
                o.body = body;
            }
            return t > o.until || body != null && body != o.body || body instanceof LivingEntity living && living.isDeadOrDying();
        });
        DRAINS.removeIf(d -> t - d.born > d.life);
        RODS.values().removeIf(r -> t > r.until);
        // a gathering nobody tells anything for 60 s (the moon's caster gone): it falls apart
        GATHERS.entrySet().removeIf(e -> {
            if (t - e.getValue().updated > 1200) {
                e.getValue().close();
                return true;
            }
            return false;
        });
        tickDust();
        shellDust(Minecraft.getInstance().level, t);
        trails(t);
        double c = t / 20.0;
        DEBS.removeIf(d -> c - d.born > d.life);
        if (greyUntil > t) {
            float k = (float) Math.min(1, (t - greyBorn) / 6.0) * (float) Math.min(1, (greyUntil - t) / 6.0);
            ScreenFx.sustainGrade(14, greyAmt * k, 1f, 0.25f, 0f, greyPos);
        }
    }

    // With the world effects (FxWorld: camera-relative, the view's rotation in ModelViewMat).
    public static void render(Vec3 camera, float partialTick) {
        partial = partialTick;
        if (!active()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return;
        }
        double t = clock();
        double tt = now() + partialTick;
        renderBlocks(camera, t, level);
        if (shader == null) {
            return;
        }
        // opaque, two passes: the dark cores (mode 2), then the lit solids (rods, missiles, arms: mode 3)
        BufferBuilder b = ShigDraw.begin();
        int n = 0;
        for (Core core : CORES.values()) {
            Vec3 p = core.prev.lerp(core.pos, Mth.clamp(tt - core.updated, 0, 1)).subtract(camera);
            float r = Math.max(0.05f, core.size);
            ShigDraw.sphere(b, (float) p.x, (float) p.y, (float) p.z, r, r, r, 28, 14, (bb, x, y, z, nx, ny, nz, u, v) -> ShigDraw.v(bb, x, y, z, 1, 1, 1, 1, u, v,
                    0, 0, 0, 0, nx, ny, nz));
            n++;
        }
        if (n > 0) {
            set(2, 1, 0, LILAC, (float) t);
            ShigDraw.draw(b, shader, ShigDraw.OPAQUE, true, false);
        } else {
            b.build();
        }
        BufferBuilder s = ShigDraw.begin();
        int m = rods(s, camera, tt, level);
        if (m > 0) {
            set(3, 1, 0, LILAC, (float) t);
            ShigDraw.draw(s, shader, ShigDraw.OPAQUE, true, false);
        } else {
            s.build();
        }
        missiles(camera, tt, level);
        // the shells
        for (Shell sh : SHELLS) {
            shell(sh, camera, tt, (float) t);
        }
        // rings: on the ground, in front of the targets, on the cores, the missiles' marks
        for (Disk d : DISKS) {
            double k = Mth.clamp((tt - d.born) / d.dur, 0, 1);
            float scale = d.in ? Mth.lerp((float) easeOut(k, 2), d.from, 1.2f) : 0.3f + d.from * (float) easeOut(k, 2);
            float alpha = d.in ? smooth((float) k * 3) * 0.9f : (float) (1 - k);
            disk(d.pos.subtract(camera), d.normal, scale, alpha, d.col, d.in ? 1 : -1, (float) t);
        }
        for (Core core : CORES.values()) {
            Vec3 p = core.prev.lerp(core.pos, Mth.clamp(tt - core.updated, 0, 1));
            Vec3 toCam = camera.subtract(p).normalize();
            float sc = core.phase == 2 ? 2.6f + core.size * 4 + 0.4f * Mth.sin((float) t * 6) : core.phase == 3 ? 2f + 0.3f * Mth.sin((float) t * 8)
                    : Math.max(0.4f, 0.6f + core.size * 2);
            disk(p.subtract(camera), toCam, sc, core.phase == 2 ? 0.75f : 0.6f, RING_H, 1, (float) t);
        }
        for (Mark mk : MARKS) {
            double k = (tt - mk.born) / mk.life;
            disk(mk.pos.add(0, 0.06, 0).subtract(camera), new Vec3(0, 1, 0), 1.4f + 0.3f * Mth.sin((float) t * 12), (float) Math.min(1, k * 3) * 0.9f, MARK_C,
                    1, (float) t);
        }
        // the souls and the drain motes
        souls(camera, tt, (float) t, level);
        eyes(camera, tt, (float) t, level);
        renderDust(camera, partialTick, (float) t);
    }

    private static final float[] EYE_C = {0.66f, 0.46f, 1.00f};

    private static void eyes(Vec3 camera, double tt, float t, Level level) {
        EYES.removeIf(e -> tt - e.born() > e.life() + 4 || level.getEntity(e.entity()) == null);
        for (Eyes e : EYES) {
            // from inside the head the rings filled the whole screen
            if (inHisEyes(e.entity()) || !(level.getEntity(e.entity()) instanceof net.minecraft.world.entity.LivingEntity who)) {
                continue;
            }
            double age = tt - e.born();
            float k = (float) (Math.min(1, age / 3.0) * Math.min(1, (e.life() + 4 - age) / 4.0)) * e.strength();
            if (k <= 0.01f) {
                continue;
            }
            float yaw = Mth.rotLerp(partial, who.yHeadRotO, who.yHeadRot) * Mth.DEG_TO_RAD;
            float pitch = Mth.lerp(partial, who.xRotO, who.getXRot()) * Mth.DEG_TO_RAD;
            Vec3 fwd = new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch));
            Vec3 side = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw));
            Vec3 eye = who.getEyePosition(partial).add(fwd.scale(0.27)).add(0, 0.03, 0);
            for (int s = -1; s <= 1; s += 2) {
                Vec3 p = eye.add(side.scale(0.095 * s));
                disk(p.subtract(camera), fwd, 0.11f, 0.95f * k, EYE_C, 1, t);
                disk(p.subtract(camera), fwd, 0.26f, 0.35f * k, EYE_C, -1, t);
            }
        }
    }

    private static void set(int mode, float a, float rings, float[] col, float t) {
        shader.safeGetUniform("Mode").set((float) mode);
        shader.safeGetUniform("A").set(a);
        shader.safeGetUniform("Rings").set(rings);
        shader.safeGetUniform("Col").set(col[0], col[1], col[2]);
        shader.safeGetUniform("T").set(t);
    }

    private static final double FADE = 2.5;

    private static void shell(Shell sh, Vec3 camera, double tt, float t) {
        double age = tt - sh.born;
        double k = Mth.clamp(age / sh.dur, 0, 1);
        double ease = sh.style == 1 ? 2.2 : 3;
        float R = (float) (0.4 + sh.R * easeOut(k, ease));
        // a third brighter than the preview's (no bloom here to carry the rim). Stark: at the preview's pace it was gone
        // before you saw it, so it grows at the same pace (in step with the blocks it throws) but fades over 2.5x as long,
        // resting at its full size
        double kf = Mth.clamp(age / (sh.dur * FADE), 0, 1);
        float alpha = (float) (1 - Math.pow(kf, 1.6)) * (sh.style == 2 ? 0.9f : 1f) * 1.35f;
        if (kf >= 1 || alpha <= 0.01f) {
            return;
        }
        Vec3 o = sh.o.subtract(camera);
        Vector3f ax = new Vector3f((float) sh.axis.x, (float) sh.axis.y, (float) sh.axis.z);
        BufferBuilder b = ShigDraw.begin();
        ShigDraw.sphere(b, (float) o.x, (float) o.y, (float) o.z, R, R, R, 48, 24, (bb, x, y, z, nx, ny, nz, u, v) -> {
            float lat = (float) Math.acos(Mth.clamp(nx * ax.x + ny * ax.y + nz * ax.z, -1, 1));
            ShigDraw.v(bb, x, y, z, 1, 1, 1, 1, lat, v, 0, 0, 0, 0, nx, ny, nz);
        });
        set(0, alpha, sh.style == 1 ? 22 : 22, LILAC, sh.style == 1 ? t * 0.5f : t);
        ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
        // the inner burst (shellB) of the first half second
        double kb = Mth.clamp(age / 9.0, 0, 1);
        if (kb < 1 && sh.style != 2) {
            float rb = (float) (1 + Math.min(14, sh.R * 0.25) * easeOut(kb, 3));
            BufferBuilder b2 = ShigDraw.begin();
            ShigDraw.sphere(b2, (float) o.x, (float) o.y, (float) o.z, rb, rb, rb, 32, 16, (bb, x, y, z, nx, ny, nz, u, v) -> {
                float lat = (float) Math.acos(Mth.clamp(nx * ax.x + ny * ax.y + nz * ax.z, -1, 1));
                ShigDraw.v(bb, x, y, z, 1, 1, 1, 1, lat, v, 0, 0, 0, 0, nx, ny, nz);
            });
            set(0, (float) (1 - kb) * 1.4f, 10, LILAC_B, t);
            ShigDraw.draw(b2, shader, ShigDraw.ADD, false, false);
        }
    }

    // A ring disk at p (camera-relative) facing normal, half size scale.
    private static void disk(Vec3 p, Vec3 normal, float scale, float alpha, float[] col, float dir, float t) {
        if (alpha <= 0.01f) {
            return;
        }
        Vector3f n = new Vector3f((float) normal.x, (float) normal.y, (float) normal.z).normalize();
        Vector3f u = Math.abs(n.y) < 0.95f ? new Vector3f(0, 1, 0).cross(n).normalize() : new Vector3f(1, 0, 0).cross(n).normalize();
        Vector3f v = new Vector3f(n).cross(u).normalize();
        u.mul(scale);
        v.mul(scale);
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        BufferBuilder b = ShigDraw.begin();
        float[][] c = {{-1, -1, 0, 0}, {1, -1, 1, 0}, {1, 1, 1, 1}, {-1, 1, 0, 1}};
        int[] idx = {0, 1, 2, 0, 2, 3};
        for (int i : idx) {
            float a = c[i][0], bq = c[i][1];
            ShigDraw.v(b, x + u.x * a + v.x * bq, y + u.y * a + v.y * bq, z + u.z * a + v.z * bq, 1, 1, 1, 1, c[i][2], c[i][3], 0, 0, 0, 0, n.x, n.y, n.z);
        }
        set(1, alpha, dir, col, t);
        ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
    }

    private static final float[] ROD_C = {0.11f, 0.10f, 0.13f};

    private static void tube(BufferBuilder b, Vec3 a, Vec3 c, float r0, float r1, float[] col) {
        float[][] pts = {{(float) a.x, (float) a.y, (float) a.z}, {(float) c.x, (float) c.y, (float) c.z}};
        ShigDraw.tube(b, pts, 2, 8, u -> Mth.lerp((float) u, r0, r1), (bb, x, y, z, nx, ny, nz, u, v) -> ShigDraw.v(bb, x, y, z, col[0], col[1], col[2], 1, u,
                v, 0, 0, 0, 0, nx, ny, nz));
    }

    private static int rods(BufferBuilder b, Vec3 camera, double tt, Level level) {
        int n = 0;
        for (Rod r : RODS.values()) {
            Vec3 p = r.pos;
            Vec3 d = r.dir;
            if (r.state == 1) {
                Entity e = level.getEntity(r.entity);
                if (e != null) {
                    p = e.getPosition(partial).add(r.offset);
                }
            } else if (r.state == 3) {
                double k = (tt - r.born) / 16.0;
                p = r.pos.add(d.scale(k * 3)).add(0, -k * k * 3, 0);
            }
            Vec3 tip = p.add(d.scale(0.15)), back = p.subtract(d.scale(r.state == 0 ? 1.85 : 1.6));
            tube(b, back.subtract(camera), tip.subtract(camera), 0.06f, 0.06f, ROD_C);
            tube(b, tip.subtract(camera), tip.add(d.scale(0.35)).subtract(camera), 0.075f, 0.005f, ROD_C);
            for (int i = 0; i < 4; i++) {
                Vec3 rp = back.add(d.scale(0.15 + i * 0.13));
                tube(b, rp.subtract(camera), rp.add(d.scale(0.05)).subtract(camera), 0.09f, 0.09f, ROD_C);
            }
            n++;
        }
        return n;
    }

    private static void missiles(Vec3 camera, double tt, Level level) {
        if (MISSILES.isEmpty()) {
            return;
        }
        MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        for (Missile m : MISSILES.values()) {
            double k = (tt - m.born) / m.flight;
            if (k >= 1) {
                continue;
            }
            // on the curve itself every frame (it used to jump from one server tick to the next)
            Vec3 p = m.at(k), dir = m.at(Math.min(1, k + 0.02)).subtract(m.at(Math.max(0, k - 0.02))).normalize();
            // it leaves the arm the size it had in there and is bigger in the air, to be seen from afar
            PainLauncher.missile(pose, source, LevelRenderer.getLightColor(level, BlockPos.containing(p)), p.subtract(camera), dir,
                    Mth.lerp(smooth((float) (k * 2.2)), 1, 2), smooth((float) (k * 6)), (float) (tt - m.born) * 0.35f);
        }
        source.endBatch();
        // the jet from the nozzle back to where the trail of the last tick ends
        BufferBuilder b = ShigDraw.begin();
        int n = 0;
        for (Missile m : MISSILES.values()) {
            double age = tt - m.born;
            for (int i = 11; i >= 0 && age < m.flight; i--) {
                double at = age - 0.12 - i * 0.1;
                if (at <= 0) {
                    continue;
                }
                Vec3 p = m.at(at / m.flight).subtract(camera);
                disc(b, (float) p.x, (float) p.y, (float) p.z, 0.2f - 0.006f * i, i < 3 ? FIRE_2 : FIRE, 0.75f - 0.04f * i);
                n++;
            }
        }
        if (n > 0) {
            set(5, 1, 0, new float[] {1.25f, 1.25f, 1.25f}, (float) (tt / 20));
            ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
        } else {
            b.build();
        }
    }

    // The arms on this one's back (PainLauncher draws them on the body), or null: how far out they are (0..1, a touch over as
    // they snap open), how open the forearms are, each arm's kick (0..1), the shots each has fired.
    static float[] launcher(int id) {
        Arms arms = ARMS.get(id);
        if (arms == null) {
            return null;
        }
        double tt = now() + partial, age = tt - arms.born(), left = arms.until() - tt;
        float out = (float) (easeOut((age - 1) / 8.0, 3) * (1 + 0.1 * Math.sin(Mth.clamp((age - 5) / 6.0, 0, 1) * Math.PI)) * smooth((float) left / 8));
        if (out <= 0.01f) {
            return null;
        }
        int n = PainLauncher.ARMS;
        float[] a = new float[2 + 2 * n];
        a[0] = out;
        a[1] = smooth((float) (age - 8) / 4) * smooth((float) (left - 7) / 5);
        for (int i = 0; i < n; i++) {
            double since = tt - arms.shotAt()[i];
            a[2 + i] = since < 0 ? 0 : (float) Math.pow(1 - Mth.clamp(since / 5, 0, 1), 2);
            a[2 + n + i] = arms.shots()[i];
        }
        return a;
    }

    private static final int SOUL_D = 0xCFE4FF;

    // How far the soul is out, 0..1 (the preview: it holds on to the body at first, then tears loose).
    private static double torn(Soul s, double tt) {
        double k = Mth.clamp((tt - s.born) / Math.max(1, s.until - s.born), 0, 1);
        return k < 0.55 ? Math.pow(k / 0.55, 2) * 0.35 : 0.35 + easeOut((k - 0.55) / 0.45, 3) * 0.65;
    }

    // Where the soul hangs from its body when it is out by k: up, to Pain's right and a little towards him.
    private static Vec3 ghostOff(Entity target, Entity caster, double k) {
        Vec3 to = caster.getPosition(partial).subtract(target.getPosition(partial));
        Vec3 flat = new Vec3(to.x, 0, to.z);
        flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flat.normalize();
        return new Vec3(flat.z, 0, -flat.x).scale(1.6 * k).add(flat.scale(0.5 * k)).add(0, 0.7 * k, 0);
    }

    // The camera is in this body's own head (first person, and not a camera looking on from elsewhere).
    private static boolean inHisEyes(int id) {
        Minecraft mc = Minecraft.getInstance();
        return FxAnchor.firstPersonSelf(id) && mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(mc.getCameraEntity().getEyePosition(partial)) < 1;
    }

    // Over Pain's left hand: held up in front while the grab's pose lasts (up ticks), then lower at his side. In his own
    // eyes it sits in the lower left corner, out of the way.
    private static Vec3 leftHand(Entity caster, double up) {
        if (inHisEyes(caster.getId())) {
            net.minecraft.client.Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vector3f f = cam.getLookVector(), l = cam.getLeftVector(), u = cam.getUpVector();
            return cam.getPosition().add(f.x * 0.9 + l.x * 0.72 - u.x * 0.36, f.y * 0.9 + l.y * 0.72 - u.y * 0.36, f.z * 0.9 + l.z * 0.72 - u.z * 0.36);
        }
        float yaw = (caster instanceof LivingEntity le ? Mth.rotLerp(partial, le.yBodyRotO, le.yBodyRot) : caster.getViewYRot(partial)) * Mth.DEG_TO_RAD;
        double k = smooth((float) (up / 10)), fwd = Mth.lerp(k, 0.68, 0.3), side = Mth.lerp(k, 0.36, 0.5), h = Mth.lerp(k, 1.5, 1.05);
        double sn = Mth.sin(yaw), cs = Mth.cos(yaw);
        return caster.getPosition(partial).add(-sn * fwd + cs * side, h, cs * fwd + sn * side);
    }

    // The soul comes loose: it bursts where it hung and what is left flies into Pain's hand as a flame.
    private static void soulOut(Soul s, int targetId) {
        PainSoul.off(targetId);
        Level level = Minecraft.getInstance().level;
        Entity target = level == null ? null : level.getEntity(targetId), caster = level == null ? null : level.getEntity(s.caster);
        if (target == null || caster == null) {
            return;
        }
        Vec3 c = target.position().add(ghostOff(target, caster, 1)).add(0, target.getBbHeight() * 0.6, 0);
        s.at = c;
        float n = near(c);
        if (n <= 0) {
            return;
        }
        ScreenFx.impactFrame(new int[] {4}, 1, 0xCFE4FF, c, 0);
        ScreenFx.flash(0xE6F0FF, 0.3f * n, 5);
        shake(0.9f, c);
        for (int i = 0; i < 46; i++) {
            glow(c.add(rr(-0.5, 0.5), rr(-0.8, 0.8), rr(-0.5, 0.5)), new Vec3(rr(-2.5, 2.5), rr(0.5, 3), rr(-2.5, 2.5)), rr(0.4, 0.8), rr(0.6, 1.2), SOUL_D, 0.75);
        }
    }

    private static Vec3 flamePos(Soul s, Entity target, Entity caster, double tt) {
        double age = tt - s.born;
        if (s.phase == 1) {
            Vec3 hand = leftHand(caster, age - 14);
            double k = s.at == null ? 1 : Mth.clamp(age / 7, 0, 1);
            return (k >= 1 ? hand : s.at.lerp(hand, smooth((float) k)).add(0, 0.5 * Math.sin(k * Math.PI), 0)).add(0, 0.04 * Math.sin(tt * 0.2), 0);
        }
        Vec3 body = target.getPosition(partial).add(0, target.getBbHeight() * 0.7, 0);
        return leftHand(caster, 10).lerp(body, Math.pow(Mth.clamp(age / 8, 0, 1), 2));
    }

    // The motes of the soul, by the tick (by the frame a fast computer drowned it in them).
    private static void soulDust(double t) {
        Level level = Minecraft.getInstance().level;
        for (Map.Entry<Integer, Soul> e : SOULS.entrySet()) {
            Soul s = e.getValue();
            Entity target = level.getEntity(e.getKey()), caster = level.getEntity(s.caster);
            if (target == null || caster == null) {
                continue;
            }
            if (s.phase == 0) {
                Vec3 at = target.position().add(ghostOff(target, caster, torn(s, t)));
                for (int i = 0; i < 3; i++) {
                    glow(at.add(rr(-0.4, 0.4), rr(0.2, 1.8), rr(-0.4, 0.4)), new Vec3(0, rr(0.2, 1), 0), 0.4, 0.5, SOUL_D, 0.6);
                }
                // threads still tying it to the body
                Vec3 chest = target.position().add(0, target.getBbHeight() * 0.65, 0);
                glow(chest.lerp(at.add(0, 1.2, 0), RND.nextDouble()), Vec3.ZERO, 0.35, 0.3, SOUL_D, 0.7);
            } else if (!inHisEyes(caster.getId())) {
                Vec3 p = flamePos(s, target, caster, t);
                for (int i = 0; i < 2; i++) {
                    glow(p.add(rr(-0.06, 0.06), rr(0, 0.1), rr(-0.06, 0.06)), new Vec3(rr(-0.2, 0.2), rr(0.7, 1.2), rr(-0.2, 0.2)), 0.45, 0.45, 0x8FBCFF, 0.8);
                }
            }
            if (s.phase == 2 && t >= s.until - 0.5) {
                puffs(target.position().add(0, target.getBbHeight() * 0.7, 0), 16, SOUL_D, 3, 0.5, 0.8);
                s.until = t - 2;
            }
        }
    }

    private static void souls(Vec3 camera, double tt, float t, Level level) {
        if (SOULS.isEmpty() && DRAINS.isEmpty()) {
            return;
        }
        BufferBuilder fire = ShigDraw.begin();
        int flames = 0;
        for (Map.Entry<Integer, Soul> e : SOULS.entrySet()) {
            Soul s = e.getValue();
            Entity target = level.getEntity(e.getKey()), caster = level.getEntity(s.caster);
            if (target == null || caster == null) {
                continue;
            }
            if (s.phase == 0) {
                // pulled out: the target's own body once more, see-through, arms up (the preview's ghostOf), drawn by PainSoul
                double k = torn(s, tt);
                Vec3 off = ghostOff(target, caster, k);
                PainSoul.touch(target.getId(), off, (float) k, target.level().getGameTime() + partial);
                continue;
            }
            // held: a small blue flame in Pain's left hand for the 10 s, then back into the target
            flame(fire, flamePos(s, target, caster, tt).subtract(camera), inHisEyes(caster.getId()) ? 0.06f : 0.15f, t);
            flames++;
        }
        if (flames > 0) {
            set(5, 1, 0, new float[] {1.15f, 1.15f, 1.15f}, t);
            ShigDraw.draw(fire, shader, ShigDraw.ALPHA, false, false);
        } else {
            fire.build();
        }
        BufferBuilder b = ShigDraw.begin();
        int n = 0;
        for (Drain d : DRAINS) {
            Entity target = level.getEntity(d.target()), caster = level.getEntity(d.caster());
            if (target == null || caster == null) {
                continue;
            }
            Vec3 a = target.getPosition(partial).add(0, target.getBbHeight() * 0.55, 0), c = caster.getPosition(partial).add(0, 1.1, 0);
            for (int i = 0; i < 5; i++) {
                double k = ((tt - d.born) / 8.0 + i / 5.0) % 1.0;
                Vec3 p = a.lerp(c, k).add(0, Math.sin(k * Math.PI) * 0.4, 0).subtract(camera);
                ShigDraw.sphere(b, (float) p.x, (float) p.y, (float) p.z, 0.12f, 0.12f, 0.12f, 8, 6, (bb, x, y, z, nx, ny, nz, u, v) -> ShigDraw.v(bb, x, y, z, 1,
                        1, 1, 1, u, v, 0, 0, 0, 0, nx, ny, nz));
                n++;
            }
        }
        if (n > 0) {
            set(4, 1, 0, new float[] {0.72f, 0.82f, 1f}, t);
            ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
        } else {
            b.build();
        }
    }

    // ---------- the blocks ----------

    private static void renderBlocks(Vec3 camera, double t, Level level) {
        if (GATHERS.isEmpty() && DEBS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        BlockRenderDispatcher blocks = mc.getBlockRenderer();
        PoseStack pose = new PoseStack();
        boolean bakedOne = false;
        for (Gather g : GATHERS.values()) {
            g.spin += g.mode == 0 ? 0.003f : g.mode == 1 ? 0.004f : 0.035f;
            Vec3 c = centerAt(g);
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(c));
            // the ones that arrived: baked in batches, drawn as one piece turning with the moon
            for (Iterator<Piece> it = g.flying.iterator(); it.hasNext();) {
                Piece pc = it.next();
                if (t - pc.t0 >= pc.fly) {
                    it.remove();
                    g.settled.add(pc);
                    g.toBake.add(pc);
                }
            }
            if (!bakedOne && (g.toBake.size() >= 160 || !g.toBake.isEmpty() && g.flying.isEmpty())) {
                List<Piece> batch = new ArrayList<>(g.toBake);
                g.toBake.clear();
                int l = light;
                g.baked.add(BakedBlocks.bake(sink -> {
                    for (Piece pc : batch) {
                        sink.add(pc.state, pc.slot.x - 0.5f, pc.slot.y - 0.5f, pc.slot.z - 0.5f, l);
                    }
                }));
                bakedOne = true;
            }
            Matrix4f m = new Matrix4f().translate((float) (c.x - camera.x), (float) (c.y - camera.y), (float) (c.z - camera.z)).rotateY(g.spin);
            for (BakedBlocks bb : g.baked) {
                bb.draw(m);
            }
            // still waiting to be baked: one by one where they are
            for (Piece pc : g.toBake) {
                one(pose, blocks, source, pc.state, slotWorld(g, pc.slot, t), camera, g.spin, 1, light);
            }
            for (Piece pc : g.flying) {
                Vec3 p = piecePos(g, pc, t);
                float spin = (float) ((t - pc.t0) * pc.swirl);
                one(pose, blocks, source, pc.state, p, camera, spin, 1, light);
            }
        }
        for (Deb d : DEBS) {
            double age = t - d.born;
            Vec3 p = d.pos.add(d.vel.scale(age)).add(0, -15 * age * age, 0);
            float s = (float) (1 - smooth((float) ((age - d.life + 0.8) / 0.8)));
            if (s <= 0.02f) {
                continue;
            }
            pose.pushPose();
            pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
            pose.mulPose(new Quaternionf().rotationAxis((float) (d.spin * age), d.axis));
            pose.scale(s, s, s);
            pose.translate(-0.5, -0.5, -0.5);
            WorldBlocks.single(blocks, d.state, pose, source, LevelRenderer.getLightColor(level, BlockPos.containing(p)));
            pose.popPose();
        }
        source.endBatch();
    }

    private static void one(PoseStack pose, BlockRenderDispatcher blocks, MultiBufferSource source, BlockState s, Vec3 p, Vec3 camera, float spin, float scale,
            int light) {
        pose.pushPose();
        pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
        pose.mulPose(new Quaternionf().rotationY(spin));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5, -0.5, -0.5);
        WorldBlocks.single(blocks, s, pose, source, light);
        pose.popPose();
    }

    // ---------- the outlines (after the effects, like the Kaioken's) ----------

    static void outlinePass(RenderLevelStageEvent event, Vec3 camera, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (OUTLINES.isEmpty() || FxShaders.kaioOutline == null || FxShaders.aura == null || mc.level == null) {
            return;
        }
        double tt = now() + partialTick;
        for (Map.Entry<Integer, Outline> e : OUTLINES.entrySet()) {
            Outline o = e.getValue();
            Entity en = mc.level.getEntity(e.getKey());
            if (!(en instanceof LivingEntity living) || !living.isAlive() || living.isInvisible() || FxAnchor.firstPersonSelf(living.getId())) {
                continue;
            }
            Vec3 rel = living.getPosition(partialTick).subtract(camera);
            double d = rel.add(0, living.getBbHeight() / 2, 0).length();
            if (d > 96) {
                continue;
            }
            FxPost.beginKaioMask();
            try {
                Aura.silhouette(living, rel, partialTick);
            } finally {
                FxPost.endKaioMask();
            }
            float left = (float) Math.min(1, (o.until - tt) / 4.0);
            float height = mc.getMainRenderTarget().height;
            float pxPerBlock = (float) (event.getProjectionMatrix().m11() * height / 2 / Math.max(1, d));
            ShaderInstance sh = FxShaders.kaioOutline;
            float pulse = 0.85f + 0.15f * Mth.sin((float) tt * 1.2f);
            sh.safeGetUniform("Thick").set(Mth.clamp((o.style == 0 ? 0.07f : 0.05f) * pxPerBlock, 1.5f, 26f));
            sh.safeGetUniform("Time").set((float) (tt / 20.0));
            if (o.style == 2) {
                // the stone of the overload: grey all over, a dark edge
                sh.safeGetUniform("Amt").set(0.6f * left);
                sh.safeGetUniform("ColEdge").set(0.25f, 0.25f, 0.27f);
                sh.safeGetUniform("ColMid").set(0.45f, 0.45f, 0.47f);
                sh.safeGetUniform("ColCore").set(0.6f, 0.6f, 0.62f);
                sh.safeGetUniform("FillCol").set(0.55f, 0.55f, 0.57f);
                sh.safeGetUniform("FillAmt").set(0.85f * left);
            } else {
                float amt = Mth.clamp(o.amt * pulse * left, 0, 1);
                sh.safeGetUniform("Amt").set(amt);
                sh.safeGetUniform("ColEdge").set(0.48f, 0.30f, 1f);
                sh.safeGetUniform("ColMid").set(0.66f, 0.48f, 1f);
                sh.safeGetUniform("ColCore").set(0.86f, 0.78f, 1f);
                sh.safeGetUniform("FillCol").set(0.70f, 0.56f, 1f);
                sh.safeGetUniform("FillAmt").set(o.style == 1 ? 0.12f * left : 0.06f * amt);
            }
            FxPost.kaioOutline(sh);
        }
    }

    private static double easeOut(double k, double p) {
        return 1 - Math.pow(1 - Mth.clamp(k, 0, 1), p);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }
}
