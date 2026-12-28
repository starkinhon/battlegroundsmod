// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.shig.ShigDraw;
import com.starkinhon.battlegroundsmod.power.powers.barbanegra.BnNet;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

// Barba Negra's look on the client (power/powers/barbanegra/BnNet, SubNet kinds 800-839), the approved preview's pieces
// with its numbers (forja/barba-negra-kit, https://claude.ai/artifact/JST2CNPcFcW45GD38pJDHk, v4.1: fx3.js, base.js,
// skills.js). Stark's look (2026-12-05):
//   the darkness is the Reticula (PS.dots: black smoke inside, big halftone dots outside, shrinking away smoothly, never
//   popping in or out), the ground it takes is a smoky near-black pool (POOLS_F) with a soft edge;
//   the tremor is a white-blue light bubble (GLOW_F at half), a halo, glass shards flying, a cracked-glass plate (white
//   lines, a thin light-blue glow) and a light disk running on the ground (AIRR_F).
// Only an impact frame (cream and ink), a flash and a shake on the screen: no distortion (Stark's rule for this villain).
// Spawn counts the preview makes every frame (60 a second) are made 3 times each tick here.
public final class BnFx {
    static ShaderInstance shader;
    private static final Random RND = new Random();
    private static float partial;
    private static double lastClock = -1;

    // ---------- the pieces ----------

    // A Reticula particle (style 0) or a dust puff (style 1): the preview's PSys and its spawnDust.
    private static final class Part {
        Vec3 p, v;
        float s0, life, t, seed, grow, drag, rise, attS, sw, a;
        Supplier<Vec3> att;
        boolean dying;
        float k0, td;
        int style;
        float r, g, b;
    }

    private static final class Core {
        Vec3 pos, prev;
        float size, last;
        int style;
        double updated, born, endAt = -1;
        boolean burst;
    }

    private static final class Bubble {
        Vec3 pos, prev;
        float r, a, sq;
        double updated;
    }

    private record Halo(Vec3 p, float from, float to, float dur, float a, double born) {
    }

    private static final class Crack {
        Vec3 p;
        Quaternionf rot;
        float size, dur, seed;
        double born;
    }

    private static final class Shard {
        Vec3 p, v;
        Vector3f r, w;
        float s, t, life;
    }

    private record Disk(Vec3 p, float R, float dur, float seed, double born) {
    }

    private static final class Pool {
        Vec3 c;
        float r, maxR;
        double updated;
    }

    // A block taken by the darkness or thrown by the tremor (copies the client draws).
    private static final class Piece {
        BlockState state;
        Vec3 p, v;
        Vector3f rot, w;
        int mode;
        Supplier<Vec3> to;
        float swirl, life, t, sinkY, scale = 1, dark, ph;
    }

    private static final class Spit {
        BlockState state;
        Vec3 p, v;
        Vector3f rot, w;
        double updated;
    }

    private static final class Beam {
        Vec3 hand, end;
        double updated;
    }

    private static final class Fan {
        Vec3 o, dir;
        float len, dur, w0, spread, prev = 1.5f;
        double born;
    }

    private record Stain(Vec3 p, float r, float life, float seed, double born) {
    }

    private static final class Wave {
        Vec3 c;
        float rf, amp;
        double updated;
    }

    private static final class Emitter {
        int left;
        Runnable each, end;
    }

    private static final List<Part> PARTS = new ArrayList<>();
    private static final Map<Integer, Core> CORES = new HashMap<>();
    private static final Map<Integer, Bubble> BUBBLES = new HashMap<>();
    private static final List<Halo> HALOS = new ArrayList<>();
    private static final List<Crack> CRACKS = new ArrayList<>();
    private static final List<Shard> SHARDS = new ArrayList<>();
    private static final List<Disk> DISKS = new ArrayList<>();
    private static final Map<Integer, Pool> POOLS = new HashMap<>();
    private static final List<Piece> PIECES = new ArrayList<>();
    private static final Map<Integer, Spit> SPITS = new HashMap<>();
    private static final Map<Integer, Beam> BEAMS = new HashMap<>();
    private static final List<Fan> FANS = new ArrayList<>();
    private static final List<Stain> STAINS = new ArrayList<>();
    private static final Map<Integer, Wave> WAVES = new HashMap<>();
    private static final List<Emitter> EMITTERS = new ArrayList<>();

    private static final int DOTS_MAX = 3000, DUST_MAX = 4000, SHARD_MAX = 400, PIECE_MAX = 1500, STAIN_MAX = 700, WAVE_COLS = 6000;

    // the world's grade (the preview's FX.grey / FX.night eased toward their targets)
    private static float grey, greyTo, night, nightTo;
    private static Vec3 gradePos = Vec3.ZERO;

    private static final float[] EARTH = {0x8f / 255f, 0x7a / 255f, 0x62 / 255f}, LIGHT = {0xc9 / 255f, 0xbb / 255f, 0xa5 / 255f},
            WHITE = {0xf3 / 255f, 0xef / 255f, 0xe6 / 255f};

    private BnFx() {
    }

    // The ult's own scene is on (ult/AtoTerremoto): the hole, the dome, the stains, the grey and the wave are its.
    private static boolean cena() {
        return UltCena.cobre("barbanegra.terremoto");
    }

    // Where the black hole over him is now, and its size (null = none).
    public record Furo(Vec3 pos, float r) {
    }

    public static Furo furo(int id) {
        Core c = CORES.get(id);
        if (c == null || c.pos == null || c.endAt >= 0) {
            return null;
        }
        float k = (float) Mth.clamp(now() + partial - c.updated, 0, 1);
        return new Furo(c.prev.lerp(c.pos, k), c.size);
    }

    public static void register(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "souls_bn"),
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY), s -> shader = s);
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Could not load Barba Negra's shader", e);
        }
    }

    static boolean handles(int kind) {
        return BnNet.has(kind);
    }

    private static double now() {
        return ScreenFx.now();
    }

    // seconds, smooth between ticks
    private static double clock() {
        return (ScreenFx.now() + partial) / 20.0;
    }

    private static float rr(double a, double b) {
        return (float) (a + RND.nextDouble() * (b - a));
    }

    private static float eOut(double k, double p) {
        return (float) (1 - Math.pow(1 - Mth.clamp(k, 0, 1), p));
    }

    private static float eIn(double k, double p) {
        return (float) Math.pow(Mth.clamp(k, 0, 1), p);
    }

    private static float smooth(double x) {
        float k = (float) Mth.clamp(x, 0, 1);
        return k * k * (3 - 2 * k);
    }

    public static float near(Vec3 pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.cameraEntity == null) {
            return 0;
        }
        double d = mc.cameraEntity.position().distanceTo(pos);
        return (float) Mth.clamp(1 - (d - 24) / 70, 0, 1);
    }

    // ---------- the screen (impact frame, flash, shake only) ----------

    public static void shake(float a, Vec3 pos) {
        float n = near(pos);
        if (a * n > 0.01f) {
            ScreenShake.start(a * n, Math.max(3, Math.round(a / 1.4f * 20)));
        }
    }

    // The same, for what is never a shadow's (ScreenShake.calm).
    public static void shakeSure(float a, Vec3 pos) {
        float n = near(pos);
        if (a * n > 0.01f) {
            ScreenShake.sure(a * n, Math.max(3, Math.round(a / 1.4f * 20)));
        }
    }

    // the preview's impact frame: what is lit goes to ink, the shadows to cream
    private static void impact(Vec3 pos) {
        if (near(pos) > 0.2f) {
            ScreenFx.impactFrame(new int[] {2}, 1, 0xFFF5E0, pos, 0);
        }
    }

    private static void flash(float a, Vec3 pos) {
        float n = near(pos);
        if (a * n > 0.01f) {
            ScreenFx.flash(0xFFF7E6, Math.min(0.95f, a * n), 5);
        }
    }

    // ---------- receive ----------

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        double t = now();
        switch (kind) {
            case BnNet.INK -> {
                int n = Math.max(0, Math.round(a));
                if (dir.lengthSqr() < 1.0E-6) {
                    // a burst (the preview's burst(at, n, 'ink', spd, size, life))
                    inkBurst(pos, n, 4 + b * 5, c, 0.9f);
                } else {
                    ink(pos, n * 3, b, c, (float) dir.y);
                }
            }
            case BnNet.INK_STREAM -> {
                Supplier<Vec3> to = id != 0 ? handOf(id, dir) : fixed(dir);
                inkStream(pos, to, Math.round(a) * 3, b, c, 7);
            }
            case BnNet.EAT -> eat(id, pos, dir, Math.round(a), b, c);
            case BnNet.CORE -> {
                UltCena.terremoto(id, a > 0 ? 0 : 1, pos);
                if (a > 0) {
                    Core core = CORES.computeIfAbsent(id, k -> new Core());
                    if (core.pos == null || core.endAt >= 0) {
                        core.born = t;
                        core.prev = pos;
                        core.endAt = -1;
                        core.burst = false;
                    } else {
                        core.prev = core.pos;
                    }
                    core.pos = pos;
                    core.size = a;
                    core.last = a;
                    core.style = Math.round(b);
                    core.updated = t;
                } else {
                    Core core = CORES.get(id);
                    if (core != null && core.endAt < 0) {
                        core.endAt = t;
                        core.burst = a < -0.5f;
                        core.prev = core.pos;
                        core.pos = pos;
                        core.updated = t;
                    }
                }
            }
            case BnNet.BUBBLE -> {
                UltCena.terremoto(-id, 2, pos);
                if (a <= 0) {
                    BUBBLES.remove(id);
                } else {
                    Bubble bu = BUBBLES.computeIfAbsent(id, k -> new Bubble());
                    bu.prev = bu.pos == null ? pos : bu.pos;
                    bu.pos = pos;
                    bu.r = a;
                    bu.a = b;
                    bu.sq = c <= 0 ? 1 : c;
                    bu.updated = t;
                }
            }
            case BnNet.CRACK -> {
                if (!cena()) {
                    crack(pos, dir, a, Math.max(1, b));
                }
            }
            case BnNet.QUAKE -> quake(pos, dir, a > 0.5f, Math.round(b), c);
            case BnNet.DARK_HIT -> darkHit(pos, a > 0.5f);
            case BnNet.POOL -> {
                if (a <= 0) {
                    POOLS.remove(id);
                } else {
                    Pool p = POOLS.computeIfAbsent(id, k -> new Pool());
                    p.c = pos;
                    p.r = a;
                    p.maxR = Math.max(p.maxR, a);
                    p.updated = t;
                }
            }
            case BnNet.DISK -> DISKS.add(new Disk(pos, a, Math.max(1, b) / 20f, rr(0, 50), clock()));
            case BnNet.SCREEN -> {
                if (a >= 1) {
                    impact(pos);
                }
                shake(b, pos);
                flash(c, pos);
            }
            case BnNet.GRADE -> {
                greyTo = a;
                nightTo = b;
                gradePos = pos;
            }
            case BnNet.WAVE -> {
                if (a >= 0) {
                    UltCena.terremoto(id, 3, pos);
                }
                if (a < 0) {
                    WAVES.remove(id);
                } else {
                    Wave w = WAVES.computeIfAbsent(id, k -> new Wave());
                    w.c = pos;
                    w.rf = a;
                    w.amp = b;
                    w.updated = t;
                    if (cena()) {
                        return;
                    }
                    // the dust rolling out on the wave's front (preview: min(90, rf * 0.9) a frame)
                    int nd = Math.min(90, (int) (a * 0.9)) * 3 / 2;
                    for (int i = 0; i < nd; i++) {
                        double an = RND.nextDouble() * Math.PI * 2;
                        double x = pos.x + Math.cos(an) * a, z = pos.z + Math.sin(an) * a;
                        dust(new Vec3(x, groundY(x, z) + rr(0, 2), z), new Vec3(Math.cos(an) * rr(6, 12), rr(2, 6), Math.sin(an) * rr(6, 12)), rr(2.6, 4.6),
                                rr(1.6, 2.8), RND.nextBoolean() ? EARTH : LIGHT, 0.5f, 0.4f);
                    }
                }
            }
            case BnNet.SPIT -> spit(id, pos, dir, Math.round(a), b > 0.5f);
            case BnNet.SWALLOW -> swallow(id, pos);
            case BnNet.BEAM -> {
                if (a > 0.5f) {
                    Beam bm = BEAMS.computeIfAbsent(id, k -> new Beam());
                    bm.hand = pos;
                    bm.end = dir;
                    bm.updated = t;
                    beamDots(id, bm);
                } else {
                    BEAMS.remove(id);
                }
            }
            case BnNet.SHARDS -> {
                if (!cena()) {
                    shardBurst(pos, dir, Math.round(a), b);
                }
            }
            case BnNet.HALO -> HALOS.add(new Halo(pos, a, b, Math.max(1, c) / 20f, 0.45f, clock()));
            case BnNet.TREMOR -> {
                if (c > 0.5f) {
                    aftershock(pos, a, b);
                } else {
                    tremor(pos, a, b);
                }
            }
            case BnNet.FAN -> {
                Fan f = new Fan();
                f.o = pos;
                f.dir = new Vec3(dir.x, 0, dir.z).normalize();
                f.len = a;
                f.dur = Math.max(1, b) / 20f;
                f.w0 = (float) Math.floor(c) / 10f;
                f.spread = c - (float) Math.floor(c);
                f.born = clock();
                FANS.add(f);
            }
            case BnNet.STAIN -> {
                if (STAINS.size() < STAIN_MAX && !cena()) {
                    STAINS.add(new Stain(pos, a, Math.max(20, b) / 20f, rr(0, 50), clock()));
                }
            }
            case BnNet.TILT -> {
                Vec3 low = new Vec3(dir.x, 0, dir.z);
                float R = b;
                for (int i = 0; i < 9; i++) {
                    double an = RND.nextDouble() * Math.PI * 2, r = 6 + RND.nextDouble() * (R * 0.8 - 6);
                    double x = pos.x + Math.cos(an) * r, z = pos.z + Math.sin(an) * r;
                    dust(new Vec3(x, groundY(x, z) + 0.5, z), new Vec3(low.x * rr(4, 9), rr(0.5, 2), low.z * rr(4, 9)), rr(1.6, 3), rr(1.2, 2),
                            RND.nextBoolean() ? EARTH : LIGHT, 0.45f, 0.4f);
                }
            }
            default -> {
            }
        }
    }

    // ---------- targets ----------

    private static Supplier<Vec3> fixed(Vec3 p) {
        return () -> p;
    }

    // The hand of id (where its dark core is, if it has one), or the fallback.
    private static Supplier<Vec3> handOf(int id, Vec3 fallback) {
        return () -> {
            Core core = CORES.get(id);
            if (core != null && core.pos != null && core.endAt < 0) {
                return core.pos;
            }
            Level level = Minecraft.getInstance().level;
            Entity e = level == null ? null : level.getEntity(id);
            if (e instanceof LivingEntity l) {
                return l.getEyePosition(partial).add(l.getViewVector(partial).scale(0.6)).add(0, -0.35, 0);
            }
            return fallback;
        };
    }

    private static Supplier<Vec3> chestOf(int id, Vec3 fallback) {
        return () -> {
            Level level = Minecraft.getInstance().level;
            Entity e = level == null ? null : level.getEntity(id);
            if (e != null) {
                return e.getPosition(partial).add(0, e.getBbHeight() * 0.62, 0);
            }
            return fallback;
        };
    }

    // The first free y above the ground at x z. The client keeps only the WORLD_SURFACE and MOTION_BLOCKING heightmaps
    // (MOTION_BLOCKING_NO_LEAVES reads the world's bottom there), so MOTION_BLOCKING and down through leaves.
    public static int topY(Level level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y - 1, z);
        int min = level.getMinBuildHeight();
        while (p.getY() > min && level.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) {
            p.move(0, -1, 0);
        }
        return p.getY() + 1;
    }

    private static double groundY(double x, double z) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return 0;
        }
        return topY(level, Mth.floor(x), Mth.floor(z));
    }

    // ---------- the Reticula and the dust ----------

    private static int count(int style) {
        int n = 0;
        for (Part p : PARTS) {
            if (p.style == style) {
                n++;
            }
        }
        return n;
    }

    private static int dots, dusts;

    // PS.dots.add(p, v, size, life, {grow, drag, rise, att, attS, sw})
    private static void dot(Vec3 p, Vec3 v, float size, float life, float grow, float rise, Supplier<Vec3> att, float attS, float sw) {
        if (dots >= DOTS_MAX) {
            return;
        }
        Part d = new Part();
        d.p = p;
        d.v = v;
        d.s0 = size;
        d.life = life;
        d.seed = RND.nextFloat();
        d.grow = grow;
        d.drag = 1.4f;
        d.rise = rise;
        d.att = att;
        d.attS = attS <= 0 ? 20 : attS;
        d.sw = sw;
        d.a = 1;
        d.style = 0;
        PARTS.add(d);
        dots++;
    }

    private static void dust(Vec3 p, Vec3 v, float size, float life, float[] col, float a, float rise) {
        if (dusts >= DUST_MAX) {
            return;
        }
        Part d = new Part();
        d.p = p;
        d.v = v;
        d.s0 = size;
        d.life = life;
        d.grow = 1.8f;
        d.rise = rise;
        d.a = a;
        d.style = 1;
        float m = rr(0.9, 1.05);
        d.r = col[0] * m;
        d.g = col[1] * m;
        d.b = col[2] * m;
        PARTS.add(d);
        dusts++;
    }

    // the preview's ink(p, n, spread, size, up): dark smoke rising slowly (each piece a Reticula particle)
    private static void ink(Vec3 p, int n, float spread, float size, float up) {
        if (cena()) {
            // the scene's own darkness and dust
            return;
        }
        for (int i = 0; i < n; i++) {
            Vec3 at = new Vec3(p.x + rr(-spread, spread), p.y + rr(-spread, spread) * 0.6, p.z + rr(-spread, spread));
            Vec3 v = new Vec3(rr(-0.6, 0.6), rr(0.2, 1) * up, rr(-0.6, 0.6)).scale(0.7);
            dot(at, v, rr(0.6, 1.2) * size * 2, rr(0.7, 1.3), 1, up, null, 0, 0);
        }
    }

    // inkStream(from, to, n, spread, speed, swirl): darkness pouring into a point, turning
    private static void inkStream(Vec3 from, Supplier<Vec3> to, int n, float spread, float speed, float swirl) {
        if (cena()) {
            // the scene's own darkness and dust
            return;
        }
        for (int i = 0; i < n; i++) {
            Vec3 at = new Vec3(from.x + rr(-spread, spread), from.y + rr(-spread, spread), from.z + rr(-spread, spread));
            dot(at, Vec3.ZERO, rr(0.5, 1.0) * 2, 2.5f, 1, 1.2f, to, speed * rr(0.8, 1.2), swirl * (RND.nextBoolean() ? 1 : -1));
        }
    }

    // burst(at, n, 'ink', spd, size, life)
    private static void inkBurst(Vec3 at, int n, float spd, float size, float life) {
        if (cena()) {
            // the scene's own darkness and dust
            return;
        }
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(rr(-1, 1), rr(-0.2, 1), rr(-1, 1)).normalize().scale(rr(0.4, 1) * spd * 0.7);
            dot(at, d, size * rr(0.7, 1.3) * 2, life * rr(0.7, 1.2), 1, 1.2f, null, 0, 0);
        }
    }

    private static void dustBurst(Vec3 at, int n, float spd, float size, float life, float[] col, float a) {
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(rr(-1, 1), rr(-0.2, 1), rr(-1, 1)).normalize().scale(rr(0.4, 1) * spd);
            dust(at, d, size * rr(0.7, 1.3), life * rr(0.7, 1.2), col, a, 0.4f);
        }
    }

    private static void beamDots(int id, Beam bm) {
        Vec3 o = bm.hand;
        Vec3 d = bm.end.subtract(o);
        double len = Math.max(2, d.length());
        Vec3 bd = d.scale(1 / Math.max(1.0E-3, d.length()));
        Supplier<Vec3> to = handOf(id, o);
        for (int i = 0; i < 27; i++) {
            float L = rr(2, len), lat = rr(-0.6, 0.6) * (0.4f + L / 17f);
            Vec3 p = new Vec3(o.x + bd.x * L - bd.z * lat, o.y + bd.y * L + rr(-0.5, 0.5) - L * 0.04, o.z + bd.z * L + bd.x * lat);
            dot(p, Vec3.ZERO, rr(1.1, 2), 2, 0.6f, 0, to, 18 * rr(0.8, 1.2), rr(-6, 6));
        }
    }

    // ---------- the tremor ----------

    private static void crack(Vec3 at, Vec3 face, float size, float ticks) {
        Crack c = new Crack();
        c.p = at;
        c.size = size;
        c.dur = ticks / 20f;
        c.seed = rr(0, 97);
        c.born = clock();
        Vec3 n;
        if (face.lengthSqr() > 1.0E-6) {
            n = face.normalize();
        } else {
            Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            n = cam.getPosition().subtract(at).normalize();
        }
        // the plate's +z along n, turned a random amount round it
        c.rot = new Quaternionf().rotationTo(0, 0, 1, (float) n.x, (float) n.y, (float) n.z).rotateZ(rr(0, 6.28));
        CRACKS.add(c);
    }

    private static void shardBurst(Vec3 h, Vec3 dir, int n, float spd) {
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 d0 = dir.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : dir.normalize();
        Vec3 rt = d0.cross(up);
        rt = rt.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : rt.normalize();
        for (int i = 0; i < n && SHARDS.size() < SHARD_MAX; i++) {
            Vec3 d = d0.scale(rr(-0.2, 1.4)).add(rt.scale(rr(-1, 1))).add(up.scale(rr(-0.6, 1))).normalize();
            Shard s = new Shard();
            s.p = h.add(d.scale(rr(0.2, 0.7)));
            s.v = d.scale(rr(6, 20) * spd);
            s.r = new Vector3f(rr(0, 6), rr(0, 6), rr(0, 6));
            s.w = new Vector3f(rr(-14, 14), rr(-14, 14), rr(-14, 14));
            s.s = rr(0.4, 1.1);
            s.life = rr(0.7, 1.4);
            SHARDS.add(s);
        }
    }

    // the preview's quakeHit: the screen's moment, the halo, the shards, (big, near the ground) the light disk
    private static void quake(Vec3 p, Vec3 face, boolean big, int shards, float halo) {
        impact(p);
        shake(big ? 1.3f : 0.5f, p);
        flash(big ? 0.4f : 0.15f, p);
        HALOS.add(new Halo(p, big ? 3 : 1.5f, halo > 0 ? halo : big ? 19 : 8, big ? 0.4f : 0.3f, big ? 0.5f : 0.35f, clock()));
        Vec3 dir = new Vec3(face.x, 0, face.z);
        boolean flat = dir.lengthSqr() < 0.01;
        if (flat) {
            for (int i = 0; i < 4; i++) {
                double an = i * Math.PI / 2 + 0.4;
                shardBurst(p, new Vec3(Math.cos(an), 0.3, Math.sin(an)).normalize(), big ? 28 : 6, big ? 0.9f : 0.6f);
            }
        } else {
            shardBurst(p, dir.normalize(), shards, big ? 1 : 0.6f);
        }
        if (big && p.y - groundY(p.x, p.z) < 4) {
            DISKS.add(new Disk(new Vec3(p.x, groundY(p.x, p.z), p.z), 12, 0.7f, rr(0, 50), clock()));
        }
    }

    private static void darkHit(Vec3 p, boolean big) {
        impact(p);
        shake(big ? 0.9f : 0.5f, p);
        inkBurst(p, big ? 18 : 10, big ? 6 : 4, 1, 0.8f);
    }

    // An aftershock of Kaishin's punch to the ground: chunks of the ground jump all over the radius and dust runs out of it.
    private static void aftershock(Vec3 o, float radius, float pow) {
        Level level = Minecraft.getInstance().level;
        if (level == null || near(o) <= 0) {
            return;
        }
        for (int i = 0; i < Math.round(60 * pow); i++) {
            double an = RND.nextDouble() * Math.PI * 2, r = 3 + (radius - 3) * Math.sqrt(RND.nextDouble());
            int x = Mth.floor(o.x + Math.cos(an) * r), z = Mth.floor(o.z + Math.sin(an) * r), y = topY(level, x, z) - 1;
            BlockState s = level.getBlockState(new BlockPos(x, y, z));
            if (s.isAir() || PIECES.size() >= PIECE_MAX) {
                continue;
            }
            Piece pc = piece(s, new Vec3(x + 0.5, y + 1.2, z + 0.5), new Vec3(Math.cos(an) * rr(0, 2), rr(4, 5 + 3 * pow), Math.sin(an) * rr(0, 2)), 2);
            pc.scale = rr(0.25, 0.6);
            pc.life = 1.6f;
        }
        for (int i = 0; i < 110; i++) {
            double an = RND.nextDouble() * Math.PI * 2, r = radius * rr(0.3, 0.9), x = o.x + Math.cos(an) * r, z = o.z + Math.sin(an) * r;
            dust(new Vec3(x, groundY(x, z) + 0.4, z), new Vec3(Math.cos(an) * rr(4, 9), rr(0.8, 3), Math.sin(an) * rr(4, 9)), rr(2.6, 5), rr(1.1, 2),
                    RND.nextBoolean() ? EARTH : LIGHT, 0.6f, 0.4f);
        }
    }

    private static void tremor(Vec3 o, float radius, float strength) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        float L = Math.max(1, (strength - 0.35f) / 0.25f);
        int n = Math.round((0.35f + 0.25f * L) * 9);
        for (int i = 0; i < n; i++) {
            double an = RND.nextDouble() * Math.PI * 2, r = rr(1.5, Math.max(2, radius));
            int x = Mth.floor(o.x + Math.cos(an) * r), z = Mth.floor(o.z + Math.sin(an) * r);
            int y = topY(level, x, z) - 1;
            BlockState s = level.getBlockState(new BlockPos(x, y, z));
            if (s.isAir() || PIECES.size() >= PIECE_MAX) {
                continue;
            }
            Piece pc = piece(s, new Vec3(x + 0.5, y + 1.2, z + 0.5), new Vec3(0, rr(2, 3 + L), 0), 2);
            pc.scale = rr(0.2, 0.35);
            pc.life = 1;
        }
    }

    // ---------- blocks ----------

    private static Piece piece(BlockState s, Vec3 p, Vec3 v, int mode) {
        Piece pc = new Piece();
        pc.state = s;
        pc.p = p;
        pc.v = v;
        pc.mode = mode;
        pc.rot = new Vector3f(rr(0, 6), rr(0, 6), rr(0, 6));
        pc.w = new Vector3f(rr(-8, 8), rr(-8, 8), rr(-8, 8));
        pc.ph = rr(0, 6);
        PIECES.add(pc);
        return pc;
    }

    // EAT: the block at pos, copied now (the server takes it 2 ticks later). mode 0 sucked to the hand of id or to dir
    // (the preview's spawnDeb mode 3), 1 sinking into the pool down to dir.y (mode 2), 2 thrown with dir (blocks a second).
    private static void eat(int id, Vec3 pos, Vec3 dir, int mode, float swirl, float life) {
        Level level = Minecraft.getInstance().level;
        if (level == null || PIECES.size() >= PIECE_MAX) {
            return;
        }
        BlockState s = level.getBlockState(BlockPos.containing(pos));
        if (s.isAir()) {
            return;
        }
        if (mode == 0) {
            Piece pc = piece(s, pos, new Vec3(rr(-2, 2), rr(3, 6), rr(-2, 2)), 0);
            pc.to = id != 0 ? handOf(id, dir) : fixed(dir);
            pc.swirl = swirl;
            pc.life = Math.max(1, life);
            if (s.getBlock() != net.minecraft.world.level.block.Blocks.AIR && RND.nextFloat() < 0.5f) {
                pc.scale = rr(0.45, 0.8);
            }
        } else if (mode == 1) {
            Piece pc = piece(s, pos, new Vec3(0, -rr(0.6, 1.4), 0), 1);
            pc.rot.set(0, 0, 0);
            pc.sinkY = (float) dir.y;
            pc.life = Math.max(1, life);
        } else {
            Piece pc = piece(s, pos, dir, 2);
            pc.life = Math.max(0.5f, life);
        }
    }

    private static void spit(int id, Vec3 pos, Vec3 vel, int stateId, boolean stop) {
        if (stop) {
            Spit sp = SPITS.remove(id);
            dustBurst(pos, 6, 4, 1.2f, 0.6f, LIGHT, 0.5f);
            inkBurst(pos, 4, 3, 0.8f, 0.6f);
            if (sp != null && PIECES.size() < PIECE_MAX) {
                Piece pc = piece(sp.state, pos, new Vec3(rr(-3, 3), rr(3, 7), rr(-3, 3)), 2);
                pc.life = rr(0.8, 1.4);
                pc.scale = 0.7f;
            }
            return;
        }
        Spit sp = new Spit();
        sp.state = Block.stateById(stateId);
        sp.p = pos;
        sp.v = vel;
        sp.rot = new Vector3f(rr(0, 6), rr(0, 6), rr(0, 6));
        sp.w = new Vector3f(rr(-8, 8), rr(-8, 8), rr(-8, 8));
        sp.updated = now();
        SPITS.put(id, sp);
    }

    // The passive: the darkness opens on the chest and swallows half of the blast (preview SCENES.passiva 'engole').
    private static void swallow(int id, Vec3 c) {
        impact(c);
        shake(0.4f, c);
        Supplier<Vec3> chest = chestOf(id, c);
        Emitter e = new Emitter();
        e.left = 14;
        e.each = () -> {
            Vec3 cc = chest.get();
            for (int i = 0; i < 21; i++) {
                double an = RND.nextDouble() * Math.PI * 2, r = rr(1, 2.2);
                dot(cc.add(Math.cos(an) * r, rr(-1, 1.2), Math.sin(an) * r), Vec3.ZERO, rr(0.7, 1.3), 1, 0.4f, 0, chest, 6, 9);
            }
        };
        e.end = () -> {
            Vec3 cc = chest.get();
            flash(0.15f, cc);
            shake(0.6f, cc);
            dustBurst(cc, 18, 7, 1.4f, 0.7f, WHITE, 0.55f);
            inkBurst(cc, 14, 4, 1, 0.8f);
        };
        EMITTERS.add(e);
    }

    // ---------- tick ----------

    public static boolean active() {
        return !PARTS.isEmpty() || !CORES.isEmpty() || !BUBBLES.isEmpty() || !HALOS.isEmpty() || !CRACKS.isEmpty() || !SHARDS.isEmpty() || !DISKS.isEmpty()
                || !POOLS.isEmpty() || !PIECES.isEmpty() || !SPITS.isEmpty() || !BEAMS.isEmpty() || !FANS.isEmpty() || !STAINS.isEmpty() || !WAVES.isEmpty()
                || grey > 0.004f || night > 0.004f || greyTo > 0 || nightTo > 0;
    }

    public static void clear() {
        PARTS.clear();
        CORES.clear();
        BUBBLES.clear();
        HALOS.clear();
        CRACKS.clear();
        SHARDS.clear();
        DISKS.clear();
        POOLS.clear();
        PIECES.clear();
        SPITS.clear();
        BEAMS.clear();
        FANS.clear();
        STAINS.clear();
        WAVES.clear();
        EMITTERS.clear();
        grey = greyTo = night = nightTo = 0;
        dots = dusts = 0;
        lastClock = -1;
    }

    public static void tick() {
        if (Minecraft.getInstance().level == null) {
            clear();
            return;
        }
        double t = now();
        CORES.values().removeIf(c -> t - c.updated > 40 || c.endAt >= 0 && t - c.endAt > 9);
        BUBBLES.values().removeIf(b -> t - b.updated > 6);
        POOLS.values().removeIf(p -> t - p.updated > 60);
        BEAMS.values().removeIf(b -> t - b.updated > 3);
        SPITS.values().removeIf(s -> t - s.updated > 100);
        WAVES.values().removeIf(w -> t - w.updated > 6);
        for (Iterator<Emitter> it = EMITTERS.iterator(); it.hasNext();) {
            Emitter e = it.next();
            if (e.left-- > 0) {
                e.each.run();
            } else {
                if (e.end != null) {
                    e.end.run();
                }
                it.remove();
            }
        }
        // the grade eases as the preview's (grey fast, the night slow)
        float dt = 0.05f;
        grey += (greyTo - grey) * Math.min(1, dt * 5);
        night += (nightTo - night) * Math.min(1, dt * 2.2f);
        if ((grey > 0.004f || night > 0.004f) && !cena() && near(gradePos) > 0) {
            ScreenFx.sustainGrade(30, 1, grey, night, 0, gradePos);
        }
    }

    // ---------- simulation (every frame, with the real time) ----------

    private static void simulate(float dt) {
        dots = 0;
        dusts = 0;
        for (Iterator<Part> it = PARTS.iterator(); it.hasNext();) {
            Part d = it.next();
            d.t += dt;
            if (d.t > d.life) {
                it.remove();
                continue;
            }
            if (d.att != null) {
                Vec3 to = d.att.get();
                Vec3 q = to.subtract(d.p);
                double L = q.length() + 0.01;
                q = q.scale(1 / L);
                double sp = d.attS * Math.min(1, L / 2);
                Vec3 s = new Vec3(q.x * sp - q.z * d.sw, q.y * sp, q.z * sp + q.x * d.sw);
                d.v = d.v.lerp(s, Math.min(1, dt * 4));
                if (d.style == 0 && L < 0.4 && !d.dying) {
                    d.dying = true;
                    d.k0 = d.t / d.life;
                    d.td = d.t;
                    d.life = Math.min(d.life, d.t + 0.3f);
                } else if (d.style == 1 && L < 0.4) {
                    d.t = d.life;
                }
            } else {
                d.v = d.v.scale(1 - (d.style == 0 ? d.drag : 1.6f) * dt).add(0, d.rise * dt, 0);
            }
            d.p = d.p.add(d.v.scale(dt));
            if (d.style == 0) {
                dots++;
            } else {
                dusts++;
            }
        }
        for (Iterator<Shard> it = SHARDS.iterator(); it.hasNext();) {
            Shard s = it.next();
            s.t += dt;
            if (s.t >= s.life) {
                it.remove();
                continue;
            }
            s.v = s.v.add(0, -9 * dt, 0);
            s.p = s.p.add(s.v.scale(dt));
            s.r.add(s.w.x * dt, s.w.y * dt, s.w.z * dt);
        }
        for (Iterator<Piece> it = PIECES.iterator(); it.hasNext();) {
            Piece d = it.next();
            d.t += dt;
            if (d.t >= d.life) {
                it.remove();
                continue;
            }
            if (d.mode == 0) {
                Vec3 q = d.to.get().subtract(d.p);
                double L = q.length();
                if (L < 1.1 || d.t > 3) {
                    it.remove();
                    if (dots < DOTS_MAX - 8) {
                        inkBurst(d.p, 3, 3, 0.8f, 0.5f);
                    }
                    continue;
                }
                q = q.scale(1 / L);
                double sp = Math.min(70, 4 + d.t * 30), sw = d.swirl * Math.min(1, L / 6);
                Vec3 s = new Vec3(q.x * sp - q.z * sw, q.y * sp, q.z * sp + q.x * sw);
                d.v = d.v.lerp(s, Math.min(1, dt * 2.5));
                d.p = d.p.add(d.v.scale(dt));
                d.rot.add(d.w.x * dt, d.w.y * dt, d.w.z * dt);
                d.dark = Math.min(1, d.dark + dt * 0.8f);
            } else if (d.mode == 1) {
                d.p = d.p.add(0, d.v.y * dt, 0);
                d.rot.x += Mth.sin(d.t * 3 + d.ph) * 0.15f * dt;
                d.rot.z += Mth.cos(d.t * 2.6f + d.ph) * 0.15f * dt;
                d.dark = Math.min(1, d.dark + dt * 1.6f);
                if (d.p.y < d.sinkY - 1.2) {
                    it.remove();
                }
            } else {
                d.v = d.v.add(0, -30 * dt, 0).scale(1 - 0.15 * dt);
                d.p = d.p.add(d.v.scale(dt));
                d.rot.add(d.w.x * dt, d.w.y * dt, d.w.z * dt);
            }
        }
        for (Spit sp : SPITS.values()) {
            sp.v = sp.v.add(0, -30 * dt, 0).scale(1 - 0.15 * dt);
            sp.p = sp.p.add(sp.v.scale(dt));
            sp.rot.add(sp.w.x * dt, sp.w.y * dt, sp.w.z * dt);
        }
        // the fans' furrow dust (two puffs every half block the wall runs)
        double c = clock();
        for (Iterator<Fan> it = FANS.iterator(); it.hasNext();) {
            Fan f = it.next();
            double k = Mth.clamp((c - f.born) / f.dur, 0, 1);
            float reach = 2 + f.len * eOut(k, 1.6);
            for (float a = f.prev; a <= reach; a += 0.5f) {
                float hw = f.w0 * 0.6f + a * f.spread * 0.55f;
                for (int i = 0; i < 2; i++) {
                    float l = rr(-hw, hw);
                    double x = f.o.x + f.dir.x * a - f.dir.z * l, z = f.o.z + f.dir.z * a + f.dir.x * l;
                    dust(new Vec3(x, groundY(x, z) + rr(0.3, 2), z), new Vec3(f.dir.x * rr(6, 14), rr(1, 4), f.dir.z * rr(6, 14)), rr(1.8, 3.4), rr(1.4, 2.4),
                            RND.nextBoolean() ? LIGHT : EARTH, 0.5f, 0.4f);
                }
            }
            f.prev = Math.max(f.prev, reach);
            if (k >= 1) {
                it.remove();
            }
        }
        HALOS.removeIf(h -> c - h.born() > h.dur());
        CRACKS.removeIf(k -> c - k.born > k.dur);
        DISKS.removeIf(d -> c - d.born() > d.dur());
        STAINS.removeIf(s -> c - s.born() > s.life());
    }

    // ---------- render ----------

    // With the world effects (FxWorld: camera-relative, the view's rotation in ModelViewMat).
    public static void render(Vec3 camera, float partialTick) {
        partial = partialTick;
        double c = clock();
        float dt = lastClock < 0 ? 0 : (float) Mth.clamp(c - lastClock, 0, 0.1);
        lastClock = c;
        if (!active()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return;
        }
        simulate(dt);
        if (!cedo) {
            renderBlocks(camera, level);
        }
        cedo = false;
        if (shader == null) {
            return;
        }
        float time = (float) c;
        Camera cam = mc.gameRenderer.getMainCamera();
        Vector3f left = new Vector3f(cam.getLeftVector()), up = new Vector3f(cam.getUpVector());
        // the ground first: the pools and the black stains (alpha, over the ground)
        for (Pool p : POOLS.values()) {
            float PS = Math.max(1, p.maxR) / 0.82f;
            decal(p.c, PS, p.r / PS, 1, time, level, camera);
        }
        // all of them in one draw: how much of A each one loses and its own time go in the vertices
        BufferBuilder stains = STAINS.isEmpty() ? null : ShigDraw.begin();
        for (Stain s : STAINS) {
            double age = c - s.born();
            float a = (float) (Math.min(1, age / 0.3) * (1 - smooth((age - s.life() + 2) / 2)));
            if (a > 0.01f) {
                flat(stains, s.p().subtract(camera), s.r() / 0.82f, a * 0.95f, s.seed());
            }
        }
        if (stains != null) {
            set(1, 1, time, 0.82f, 0);
            ShigDraw.draw(stains, shader, ShigDraw.ALPHA, false, false);
        }
        // the dark cores (alpha, back faces culled)
        double tt = now() + partialTick;
        for (Core core : CORES.values()) {
            if (core.style == 2 && cena()) {
                continue;
            }
            drawCore(core, camera, tt, time);
        }
        // the shards (alpha, lit)
        if (!SHARDS.isEmpty()) {
            BufferBuilder b = ShigDraw.begin();
            for (Shard s : SHARDS) {
                shard(b, s, camera);
            }
            set(6, 1, time, 0, 0);
            ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
        }
        // the Reticula (alpha), then the dust (alpha)
        particles(0, camera, left, up, time);
        particles(1, camera, left, up, time);
        // the light: bubbles, the fans' walls, the disks, the halos (additive), the cracked plates (alpha) on top
        for (Bubble bu : BUBBLES.values()) {
            if (bu.sq != 1 && cena()) {
                continue;
            }
            Vec3 p = bu.prev.lerp(bu.pos, Mth.clamp(tt - bu.updated, 0, 1));
            glow(p.subtract(camera), bu.r, bu.r * bu.sq, bu.r, 0, bu.a, time);
            if (bu.r < 3) {
                haloQuad(p.subtract(camera), bu.r * 3.4f, Math.min(0.5f, bu.a * 0.35f) * 0.8f, left, up);
            }
        }
        for (Fan f : FANS) {
            double k = Mth.clamp((c - f.born) / f.dur, 0, 1);
            float fr = 2 + f.len * eOut(k, 1.6);
            float wd = f.w0 + fr * f.spread;
            float a = 1.1f * (1 - eIn(k, 1.4)) * (float) Math.min(1, k * 10);
            Vec3 p = f.o.add(f.dir.scale(fr)).add(0, 1.8, 0).subtract(camera);
            glow(p, wd, 2.2f + fr * 0.05f, 1.1f, (float) Math.atan2(f.dir.x, f.dir.z), a, time);
        }
        for (Disk d : DISKS) {
            double k = Mth.clamp((c - d.born()) / d.dur(), 0, 1);
            float sc = 1 + d.R() * eOut(k, 2);
            float a = 0.9f * (float) (1 - k);
            Vec3 p = new Vec3(d.p().x, groundY(d.p().x, d.p().z) + 0.12, d.p().z).subtract(camera);
            disk(p, sc, a, d.seed(), time);
        }
        if (!HALOS.isEmpty()) {
            BufferBuilder b = ShigDraw.begin();
            for (Halo h : HALOS) {
                double k = Mth.clamp((c - h.born()) / h.dur(), 0, 1);
                float s = h.from() + (h.to() - h.from()) * eOut(k, 2);
                quad(b, h.p().subtract(camera), s * 0.5f, left, up, 1, 1, 1, h.a() * (float) (1 - k));
            }
            set(7, 1, time, 0, 0);
            ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
        }
        for (Crack k : CRACKS) {
            double age = c - k.born;
            double kk = age / k.dur;
            float sc = k.size * (0.3f + 0.7f * eOut(age / 0.07, 2));
            float a = 1 - smooth((kk - 0.5) / 0.5);
            plate(k.p.subtract(camera), k.rot, sc, a, k.seed, time);
        }
    }

    private static void set(int mode, float a, float t, float rings, float seed) {
        shader.safeGetUniform("Mode").set((float) mode);
        shader.safeGetUniform("A").set(a);
        shader.safeGetUniform("T").set(t);
        shader.safeGetUniform("Rings").set(rings);
        shader.safeGetUniform("Seed").set(seed);
    }

    private static void vtx(BufferBuilder b, float x, float y, float z, float r, float g, float bl, float a, float u, float v, float nx, float ny, float nz) {
        ShigDraw.v(b, x, y, z, r, g, bl, a, u, v, 0, 0, 0, 0, nx, ny, nz);
    }

    // a camera-facing quad of half size h at p (two triangles), colour per vertex
    private static void quad(BufferBuilder b, Vec3 p, float h, Vector3f left, Vector3f up, float r, float g, float bl, float a) {
        float rx = -left.x * h, ry = -left.y * h, rz = -left.z * h, ux = up.x * h, uy = up.y * h, uz = up.z * h;
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        vtx(b, x - rx - ux, y - ry - uy, z - rz - uz, r, g, bl, a, 0, 0, 0, 0, 1);
        vtx(b, x + rx - ux, y + ry - uy, z + rz - uz, r, g, bl, a, 1, 0, 0, 0, 1);
        vtx(b, x + rx + ux, y + ry + uy, z + rz + uz, r, g, bl, a, 1, 1, 0, 0, 1);
        vtx(b, x - rx - ux, y - ry - uy, z - rz - uz, r, g, bl, a, 0, 0, 0, 0, 1);
        vtx(b, x + rx + ux, y + ry + uy, z + rz + uz, r, g, bl, a, 1, 1, 0, 0, 1);
        vtx(b, x - rx + ux, y - ry + uy, z - rz + uz, r, g, bl, a, 0, 1, 0, 0, 1);
    }

    private static void haloQuad(Vec3 p, float size, float a, Vector3f left, Vector3f up) {
        if (a <= 0.01f) {
            return;
        }
        BufferBuilder b = ShigDraw.begin();
        quad(b, p, size * 0.5f, left, up, 1, 1, 1, a);
        set(7, 1, 0, 0, 0);
        ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
    }

    // The particles of one style, back to front. A point of size s in the preview is 0.466 s wide in the world
    // (its uPx = half the screen's height, a 50 degree view).
    private static void particles(int style, Vec3 camera, Vector3f left, Vector3f up, float time) {
        List<Part> list = new ArrayList<>();
        for (Part d : PARTS) {
            if (d.style == style) {
                list.add(d);
            }
        }
        if (list.isEmpty()) {
            return;
        }
        list.sort((p, q) -> Double.compare(q.p.distanceToSqr(camera), p.p.distanceToSqr(camera)));
        BufferBuilder b = ShigDraw.begin();
        for (Part d : list) {
            float k = d.dying ? d.k0 + (1 - d.k0) * Mth.clamp((d.t - d.td) / Math.max(1.0E-3f, d.life - d.td), 0, 1) : d.t / d.life;
            Vec3 p = d.p.subtract(camera);
            if (style == 0) {
                float size = d.s0 * (1 + d.grow * eOut(k, 2)) * (0.15f + 0.85f * eOut(Math.min(1, k * 6), 2));
                quad(b, p, size * 0.466f * 0.5f, left, up, k, d.seed, 0, 1);
            } else {
                float size = d.s0 * (1 + d.grow * eOut(k, 2));
                float a = d.a * Math.min(1, k * 10) * (1 - k) * (1 - k);
                quad(b, p, size * 0.466f * 0.5f, left, up, d.r, d.g, d.b, a);
            }
        }
        set(style == 0 ? 0 : 8, 1, time, 0, 0);
        ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
    }

    // a sphere of the light bubble (mode 2), scaled (sx, sy, sz) and turned yaw
    private static void glow(Vec3 p, float sx, float sy, float sz, float yaw, float a, float time) {
        if (a <= 0.01f || sx <= 0) {
            return;
        }
        BufferBuilder b = ShigDraw.begin();
        float cs = Mth.cos(yaw), sn = Mth.sin(yaw);
        ShigDraw.sphere(b, 0, 0, 0, 1, 1, 1, 48, 24, (bb, x, y, z, nx, ny, nz, u, v) -> {
            float lx = x * sx, ly = y * sy, lz = z * sz;
            float wx = lx * cs + lz * sn, wz = -lx * sn + lz * cs;
            // the normal of an ellipsoid: divide by the scale
            float ex = nx / sx, ey = ny / sy, ez = nz / sz;
            float gx = ex * cs + ez * sn, gz = -ex * sn + ez * cs;
            float L = Mth.sqrt(gx * gx + ey * ey + gz * gz);
            vtx(bb, (float) p.x + wx, (float) p.y + ly, (float) p.z + wz, 1, 1, 1, 1, u, v, gx / L, ey / L, gz / L);
        });
        set(2, a, time, 0, 0);
        ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
    }

    private static void drawCore(Core core, Vec3 camera, double tt, float time) {
        double age = (tt - core.born) / 20.0;
        Vec3 p = core.prev.lerp(core.pos, Mth.clamp(tt - core.updated, 0, 1));
        float r;
        float a;
        if (core.endAt >= 0) {
            double k = (tt - core.endAt) / 20.0;
            if (core.burst) {
                // Liberacao: the core on the belly bursts out (1.2 + 6 over 0.35 s)
                double kb = Mth.clamp(k / 0.35, 0, 1);
                r = 1.2f + 6 * eOut(kb, 3);
                a = 0.95f * (float) (1 - kb);
            } else {
                double ks = Mth.clamp(k / 0.4, 0, 1);
                r = core.last * (1 - eOut(ks, 3));
                a = 1;
            }
        } else {
            float pulse = core.style == 0 ? 0.06f * Mth.sin(time * 14) : core.style == 1 ? 0.07f * Mth.sin(time * 18) : 0.04f * Mth.sin(time * 16);
            float in = core.style == 2 ? 1 : eOut(age / 0.25, 3);
            r = core.size * in * (1 + pulse);
            a = core.style == 1 ? smooth(age * 4) * 0.95f : 1;
        }
        if (r <= 0.02f || a <= 0.01f) {
            return;
        }
        Vec3 q = p.subtract(camera);
        BufferBuilder b = ShigDraw.begin();
        float rf = r;
        ShigDraw.sphere(b, (float) q.x, (float) q.y, (float) q.z, rf, rf, rf, 48, 24, (bb, x, y, z, nx, ny, nz, u, v) -> vtx(bb, x, y, z, 1, 1, 1, 1, u, v, nx, ny,
                nz));
        set(3, a, time, 0, 0);
        ShigDraw.draw(b, shader, ShigDraw.ALPHA, true, false);
    }

    // the light disk on the ground (AIRR_F), radius sc
    private static void disk(Vec3 p, float sc, float a, float seed, float time) {
        if (a <= 0.01f) {
            return;
        }
        BufferBuilder b = ShigDraw.begin();
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        vtx(b, x - sc, y, z - sc, 1, 1, 1, 1, 0, 0, 0, 1, 0);
        vtx(b, x + sc, y, z - sc, 1, 1, 1, 1, 1, 0, 0, 1, 0);
        vtx(b, x + sc, y, z + sc, 1, 1, 1, 1, 1, 1, 0, 1, 0);
        vtx(b, x - sc, y, z - sc, 1, 1, 1, 1, 0, 0, 0, 1, 0);
        vtx(b, x + sc, y, z + sc, 1, 1, 1, 1, 1, 1, 0, 1, 0);
        vtx(b, x - sc, y, z + sc, 1, 1, 1, 1, 0, 1, 0, 1, 0);
        set(4, a, time, 0, seed);
        ShigDraw.draw(b, shader, ShigDraw.ADD, false, false);
    }

    // a flat smoky stain (POOLS_F) of half size h at p
    private static void flat(BufferBuilder b, Vec3 p, float h, float a, float seed) {
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        int later = Math.round(seed * 600), less = Math.round((1 - a) * 32000);
        stain(b, x - h, y, z - h, 0, 0, later, less);
        stain(b, x + h, y, z - h, 1, 0, later, less);
        stain(b, x + h, y, z + h, 1, 1, later, less);
        stain(b, x - h, y, z - h, 0, 0, later, less);
        stain(b, x + h, y, z + h, 1, 1, later, less);
        stain(b, x - h, y, z + h, 0, 1, later, less);
    }

    private static void stain(BufferBuilder b, float x, float y, float z, float u, float v, int later, int less) {
        ShigDraw.v(b, x, y, z, 1, 1, 1, 1, u, v, later, less, 0, 0, 0, 1, 0);
    }

    // The pool laid on the ground as it is (it sinks while the blocks go): a cell on each column's top, uv of the
    // preview's plane (2 * PS wide), Rings = how far it grew.
    private static void decal(Vec3 c, float PS, float grow, float a, float time, Level level, Vec3 camera) {
        int R = Mth.ceil(PS * Math.max(0.2f, grow) * 1.3f);
        int cx = Mth.floor(c.x), cz = Mth.floor(c.z);
        BufferBuilder b = ShigDraw.begin();
        int n = 0;
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                if (dx * dx + dz * dz > (R + 1) * (R + 1)) {
                    continue;
                }
                int x = cx + dx, z = cz + dz;
                double y = topY(level, x, z) + 0.03;
                if (Math.abs(y - c.y) > 14) {
                    y = c.y + 0.03;
                }
                float x0 = (float) (x - camera.x), x1 = x0 + 1, z0 = (float) (z - camera.z), z1 = z0 + 1, yy = (float) (y - camera.y);
                float u0 = (float) (0.5 + (x - c.x) / (2 * PS)), u1 = (float) (0.5 + (x + 1 - c.x) / (2 * PS));
                float v0 = (float) (0.5 + (z - c.z) / (2 * PS)), v1 = (float) (0.5 + (z + 1 - c.z) / (2 * PS));
                vtx(b, x0, yy, z0, 1, 1, 1, 1, u0, v0, 0, 1, 0);
                vtx(b, x1, yy, z0, 1, 1, 1, 1, u1, v0, 0, 1, 0);
                vtx(b, x1, yy, z1, 1, 1, 1, 1, u1, v1, 0, 1, 0);
                vtx(b, x0, yy, z0, 1, 1, 1, 1, u0, v0, 0, 1, 0);
                vtx(b, x1, yy, z1, 1, 1, 1, 1, u1, v1, 0, 1, 0);
                vtx(b, x0, yy, z1, 1, 1, 1, 1, u0, v1, 0, 1, 0);
                n++;
            }
        }
        if (n == 0) {
            b.build();
            return;
        }
        set(1, a, time, grow, 0);
        ShigDraw.draw(b, shader, ShigDraw.ALPHA, false, false);
    }

    // the cracked-glass plate (1 x 1 scaled sc, its +z along rot)
    private static void plate(Vec3 p, Quaternionf rot, float sc, float a, float seed, float time) {
        if (a <= 0.01f) {
            return;
        }
        float h = sc * 0.5f;
        Vector3f ux = rot.transform(new Vector3f(h, 0, 0)), uy = rot.transform(new Vector3f(0, h, 0));
        float x = (float) p.x, y = (float) p.y, z = (float) p.z;
        // the preview's crack texture (BnCrackTex), alpha blended, both faces, no depth write
        com.mojang.blaze3d.vertex.BufferBuilder b = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(
                com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
        b.addVertex(x - ux.x - uy.x, y - ux.y - uy.y, z - ux.z - uy.z).setUv(0, 0).setColor(1f, 1f, 1f, a);
        b.addVertex(x + ux.x - uy.x, y + ux.y - uy.y, z + ux.z - uy.z).setUv(1, 0).setColor(1f, 1f, 1f, a);
        b.addVertex(x + ux.x + uy.x, y + ux.y + uy.y, z + ux.z + uy.z).setUv(1, 1).setColor(1f, 1f, 1f, a);
        b.addVertex(x - ux.x + uy.x, y - ux.y + uy.y, z - ux.z + uy.z).setUv(0, 1).setColor(1f, 1f, 1f, a);
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.disableCull();
        com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, BnCrackTex.get((int) seed));
        com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.buildOrThrow());
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
        com.mojang.blaze3d.systems.RenderSystem.depthMask(true);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }

    // a glass shard: the preview's 3-sided cone (radius 0.22, height 0.5) scaled (sc, 1.6 sc, 0.25 sc)
    private static void shard(BufferBuilder b, Shard s, Vec3 camera) {
        float sc = s.s * (1 - smooth((s.t / s.life - 0.6) / 0.4));
        if (sc <= 0.01f) {
            return;
        }
        Quaternionf q = new Quaternionf().rotationXYZ(s.r.x, s.r.y, s.r.z);
        Vector3f tip = new Vector3f(0, 0.25f * sc * 1.6f, 0);
        Vector3f[] base = new Vector3f[3];
        for (int i = 0; i < 3; i++) {
            double an = i * Math.PI * 2 / 3;
            base[i] = new Vector3f((float) Math.sin(an) * 0.22f * sc, -0.25f * sc * 1.6f, (float) Math.cos(an) * 0.22f * sc * 0.25f);
        }
        q.transform(tip);
        for (Vector3f v : base) {
            q.transform(v);
        }
        Vec3 o = s.p.subtract(camera);
        float fade = 1;
        for (int i = 0; i < 3; i++) {
            Vector3f a = base[i], c = base[(i + 1) % 3];
            Vector3f n = new Vector3f(c).sub(a).cross(new Vector3f(tip).sub(a)).normalize();
            tri(b, o, a, c, tip, n, fade);
        }
        Vector3f n = new Vector3f(base[2]).sub(base[0]).cross(new Vector3f(base[1]).sub(base[0])).normalize();
        tri(b, o, base[0], base[2], base[1], n, fade);
    }

    private static void tri(BufferBuilder b, Vec3 o, Vector3f a, Vector3f c, Vector3f d, Vector3f n, float alpha) {
        float x = (float) o.x, y = (float) o.y, z = (float) o.z;
        vtx(b, x + a.x, y + a.y, z + a.z, 1, 1, 1, alpha, 0, 0, n.x, n.y, n.z);
        vtx(b, x + c.x, y + c.y, z + c.z, 1, 1, 1, alpha, 1, 0, n.x, n.y, n.z);
        vtx(b, x + d.x, y + d.y, z + d.z, 1, 1, 1, alpha, 0.5f, 1, n.x, n.y, n.z);
    }

    // ---------- the block copies ----------

    // drawn already this frame, under the big ults' scene
    private static boolean cedo;

    // The same blocks, before the big ults repaint the world (UltCena), so its light falls on them too. True = drew.
    public static boolean blocosCedo(Vec3 camera) {
        Level level = Minecraft.getInstance().level;
        if (level == null || PIECES.isEmpty() && SPITS.isEmpty()) {
            return false;
        }
        cedo = true;
        renderBlocks(camera, level);
        return true;
    }

    private static void renderBlocks(Vec3 camera, Level level) {
        if (PIECES.isEmpty() && SPITS.isEmpty() && WAVES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        BlockRenderDispatcher blocks = mc.getBlockRenderer();
        PoseStack pose = new PoseStack();
        for (Piece d : PIECES) {
            float s = d.scale;
            if (d.mode == 2) {
                s *= 1 - smooth((d.t - d.life + 0.5f) / 0.5f);
            } else if (d.mode == 0) {
                s *= 1 - smooth((d.t - 2.6f) / 0.4f);
            }
            if (s <= 0.02f) {
                continue;
            }
            int light = darken(LevelRenderer.getLightColor(level, BlockPos.containing(d.p)), d.dark * 0.92f);
            block(pose, blocks, source, d.state, d.p, camera, d.rot, s, light);
        }
        for (Spit sp : SPITS.values()) {
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(sp.p));
            block(pose, blocks, source, sp.state, sp.p, camera, sp.rot, 1, light);
        }
        for (Wave w : cena() ? List.<Wave>of() : WAVES.values()) {
            wave(w, pose, blocks, source, camera, level);
        }
        source.endBatch();
    }

    private static int darken(int packed, float k) {
        int bl = LightTexture.block(packed), sk = LightTexture.sky(packed);
        return LightTexture.pack(Math.round(bl * (1 - k)), Math.round(sk * (1 - k)));
    }

    private static void block(PoseStack pose, BlockRenderDispatcher blocks, MultiBufferSource source, BlockState s, Vec3 p, Vec3 camera, Vector3f rot, float scale,
            int light) {
        pose.pushPose();
        pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
        pose.mulPose(new Quaternionf().rotationXYZ(rot.x, rot.y, rot.z));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5, -0.5, -0.5);
        WorldBlocks.single(blocks, s, pose, source, light);
        pose.popPose();
    }

    // The ult's earth wave (the preview's bumpFn): the ground's columns on the ring rise by the wave's height
    // (amp * a sharp front, a long back), drawn as their top block stretched up from the ground.
    private static void wave(Wave w, PoseStack pose, BlockRenderDispatcher blocks, MultiBufferSource source, Vec3 camera, Level level) {
        it.unimi.dsi.fastutil.longs.LongOpenHashSet seen = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        Vector3f look = Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();
        int drawn = 0;
        double rf = w.rf;
        double step = 1.0 / Math.max(4, rf + 3.5);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (double an = 0; an < Math.PI * 2 && drawn < WAVE_COLS; an += step) {
            double ca = Math.cos(an), sa = Math.sin(an);
            for (double dd = -9; dd <= 3.5; dd += 0.9) {
                double r = rf + dd;
                if (r < 1) {
                    continue;
                }
                int x = Mth.floor(w.c.x + ca * r), z = Mth.floor(w.c.z + sa * r);
                if (!seen.add(((long) x << 32) ^ (z & 0xFFFFFFFFL))) {
                    continue;
                }
                double d = Math.sqrt((x + 0.5 - w.c.x) * (x + 0.5 - w.c.x) + (z + 0.5 - w.c.z) * (z + 0.5 - w.c.z)) - rf;
                if (d > 3.5 || d < -9) {
                    continue;
                }
                int h = (int) Math.round(w.amp * (d > 0 ? Math.exp(-d * d / 2.2) : Math.exp(-d * d / 14)));
                if (h < 1) {
                    continue;
                }
                if ((x - camera.x) * (x - camera.x) + (z - camera.z) * (z - camera.z) > 96 * 96 || !level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                int top = topY(level, x, z) - 1;
                // the whole column behind the camera's plane
                if ((x + 0.5 - camera.x) * look.x + (z + 0.5 - camera.z) * look.z
                        + Math.max((top - camera.y) * look.y, (top + h + 1 - camera.y) * look.y) < -1.5) {
                    continue;
                }
                BlockState s = level.getBlockState(m.set(x, top, z));
                if (s.isAir() || !s.getFluidState().isEmpty()) {
                    continue;
                }
                int light = LevelRenderer.getLightColor(level, m.set(x, top + 1, z));
                // the raised column: what is under the top (dirt under grass) stretched h - 1, the top block over it
                // (stretching the grass itself made tall green stripes)
                if (h > 1) {
                    BlockState under = level.getBlockState(m.set(x, top - 1, z));
                    if (under.isAir() || !under.getFluidState().isEmpty() || under.hasBlockEntity()) {
                        under = s;
                    }
                    pose.pushPose();
                    pose.translate(x - camera.x, top + 1 - camera.y, z - camera.z);
                    pose.scale(1, h - 1, 1);
                    WorldBlocks.single(blocks, under, pose, source, light);
                    pose.popPose();
                }
                pose.pushPose();
                pose.translate(x - camera.x, top + h - camera.y, z - camera.z);
                WorldBlocks.single(blocks, s, pose, source, light);
                pose.popPose();
                drawn++;
            }
        }
    }
}
