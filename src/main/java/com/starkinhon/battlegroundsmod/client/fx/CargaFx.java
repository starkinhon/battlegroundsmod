// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import com.starkinhon.battlegroundsmod.client.Vanish;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// The other Dragon Ball charges, each with a look of its own in place of the repeated aura, ported from the previews
// Stark approved on 2026-11-29 (forja/cargas-db: Piccolo, Master Roshi, the Saibaman, Freeza's Supernova and Vegeta's
// four; "todos 1 milhao por cento aprovados"). Goku's (GokuFx) is the base: the same light on the place, the same hard
// edged pieces drawn twice (the alpha layer and a copy in the glow layer, as the previews' "px" queue), everything
// growing with the charge. Each move's look lives in its own class (CargaPiccolo, CargaKame, CargaSaibaman,
// CargaFreeza, CargaVegeta); this one keeps them, draws their pieces, and hands their light, outline, tint and swell to
// the passes. The light is off with a shader pack and with the Experiência menu's switch, like Goku's; the pieces stay.
public final class CargaFx {
    // souls_vfx shapes 69-75 (the previews' px modes)
    static final int BAND = 69;
    static final int BLOB = 70;
    static final int BOLT = 71;
    static final int RING = 72;
    static final int STAR = 73;
    static final int TUBE = 74;
    static final int DOME = 75;
    static final int PUFF = 76;
    static final float TAU = (float) (Math.PI * 2);
    static final Random RANDOM = new Random();

    // One move on one body.
    abstract static class Fx {
        int id;
        int age;
        long heard;
        // false until the first message (receive) has set it up
        boolean ready;

        abstract void receive(Vec3 pos, Vec3 dir, float a, float b, float c);

        // True when it is over.
        abstract boolean tick();

        // render: the world pass (the pieces and their glow copy); else the pass after the glow.
        abstract void draw(Vec3 camera, float partial, boolean render);

        GokuFx.Light light(float partial) {
            return null;
        }

        // the liquid outline's strength (Vegeta's yellow) and its three colors
        float outline(float partial) {
            return 0;
        }

        float[][] outlineColors() {
            return null;
        }

        // the body tinted from inside
        float fill(float partial) {
            return 0;
        }

        float[] fillColor() {
            return WHITE;
        }

        // the body drawn bigger (the Saibaman swelling, Master Roshi's throb); 1 = as it is
        float scale(float partial) {
            return 1;
        }

        // real blocks it throws around (the Final Flash's rising rocks)
        void blocks(Vec3 camera, float partial, PoseStack pose, MultiBufferSource source, BlockRenderDispatcher blocks) {
        }

        LivingEntity body() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return null;
            }
            Entity e = mc.level.getEntity(id);
            return e instanceof LivingEntity l && l.isAlive() ? l : null;
        }
    }

    static final float[] WHITE = {1, 1, 1};
    private static final Map<Long, Fx> ALL = new HashMap<>();

    private CargaFx() {
    }

    static boolean handles(int kind) {
        return kind >= CargaNet.FIRST && kind <= CargaNet.LAST;
    }

    static boolean active() {
        return !ALL.isEmpty();
    }

    static void clear() {
        ALL.clear();
    }

    private static Fx create(int kind) {
        return switch (kind) {
            case CargaNet.PICCOLO -> new CargaPiccolo();
            case CargaNet.KAME_MAX -> new CargaKame();
            case CargaNet.SAIBAMAN -> new CargaSaibaman();
            case CargaNet.SUPERNOVA -> new CargaFreeza();
            case CargaNet.GALICK -> new CargaVegeta.Galick();
            case CargaNet.BIG_BANG -> new CargaVegeta.BigBang();
            case CargaNet.FINAL_FLASH -> new CargaVegeta.FinalFlash();
            case CargaNet.FINAL_EXPLOSION -> new CargaVegeta.Explosion();
            default -> null;
        };
    }

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        long key = (long) kind << 32 | (id & 0xFFFFFFFFL);
        Fx f = ALL.get(key);
        if (f == null) {
            // an end or a shot heard for something never seen (it started out of range): nothing to draw
            if (c >= 1) {
                return;
            }
            f = create(kind);
            if (f == null) {
                return;
            }
            f.id = id;
            ALL.put(key, f);
        }
        f.heard = ScreenFx.now();
        f.receive(pos, dir, a, b, c);
        f.ready = true;
    }

    public static void tick() {
        if (ALL.isEmpty()) {
            return;
        }
        if (Minecraft.getInstance().level == null) {
            ALL.clear();
            return;
        }
        Iterator<Fx> it = ALL.values().iterator();
        while (it.hasNext()) {
            Fx f = it.next();
            f.age++;
            if (!f.ready || f.tick()) {
                it.remove();
            }
        }
    }

    // The new look of the move draws it (client/fx/ult): this one stays out, Piccolo's magenta sky with it.
    private static boolean fora(Fx f) {
        int golpe = f instanceof CargaFreeza ? CargaNet.SUPERNOVA : f instanceof CargaPiccolo ? CargaNet.PICCOLO : -1;
        return golpe >= 0 && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(golpe, f.id);
    }

    static void draw(Vec3 camera, float partial, boolean render) {
        for (Fx f : ALL.values()) {
            Mescla.de(f.id);
            if (fora(f)) {
                continue;
            }
            f.draw(camera, partial, render);
        }
    }

    // The rocks and other real blocks (after the effects, with Freeza's island).
    static void renderBlocks(Vec3 camera) {
        if (ALL.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        BlockRenderDispatcher blocks = mc.getBlockRenderer();
        PoseStack pose = new PoseStack();
        for (Fx f : ALL.values()) {
            Mescla.de(f.id);
            if (fora(f)) {
                continue;
            }
            f.blocks(camera, partial, pose, source, blocks);
        }
        source.endBatch();
    }

    static void luzes(float partial) {
        for (Fx f : ALL.values()) {
            GokuFx.Light l = fora(f) ? null : f.light(partial);
            if (l != null) {
                com.starkinhon.battlegroundsmod.client.fx.ult.Luzes.poe(l.pos(), l.col(), l.amt(), l.radius() * .45f, Mescla.quem(f.id));
            }
        }
    }

    static GokuFx.Light light(float partial) {
        GokuFx.Light best = null;
        for (Fx f : ALL.values()) {
            Mescla.de(f.id);
            if (fora(f)) {
                continue;
            }
            GokuFx.Light l = f.light(partial);
            if (l != null && l.pos() != null && (l.amt() > 0.002f || l.dark() > 0.002f || l.skyAmt() > 0.002f) && (best == null || l.amt() > best.amt())) {
                best = l;
            }
        }
        return best;
    }

    // ---------- the body's outline and tint (after the effects, like the Kaioken's) ----------

    private static final double OUTLINE_RANGE = 96;

    static void outlinePass(RenderLevelStageEvent event, Vec3 camera, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (ALL.isEmpty() || FxShaders.kaioOutline == null || FxShaders.aura == null || mc.level == null) {
            return;
        }
        for (Fx f : ALL.values()) {
            Mescla.de(f.id);
            if (fora(f)) {
                continue;
            }
            float line = f.outline(partial), fill = f.fill(partial);
            if (line < 0.01f && fill < 0.01f) {
                continue;
            }
            LivingEntity living = f.body();
            if (living == null || living.isInvisible() || FxAnchor.firstPersonSelf(living.getId()) || Vanish.isHidden(living.getId())) {
                continue;
            }
            Vec3 rel = living.getPosition(partial).subtract(camera);
            double d = rel.add(0, living.getBbHeight() / 2, 0).length();
            if (d > OUTLINE_RANGE) {
                continue;
            }
            FxPost.beginKaioMask();
            try {
                Aura.silhouette(living, rel, partial);
            } finally {
                FxPost.endKaioMask();
            }
            float height = mc.getMainRenderTarget().height;
            float pxPerBlock = (float) (event.getProjectionMatrix().m11() * height / 2 / Math.max(1, d));
            ShaderInstance sh = FxShaders.kaioOutline;
            float[][] cols = f.outlineColors();
            if (cols == null) {
                cols = new float[][] {{1, 0.07f, 0.04f}, {1, 0.3f, 0.2f}, {1, 0.86f, 0.78f}};
            }
            float[] fc = f.fillColor();
            sh.safeGetUniform("Thick").set(Mth.clamp(0.05f * pxPerBlock, 1.5f, 26f));
            sh.safeGetUniform("Time").set((float) ((ScreenFx.now() + partial) / 20.0));
            sh.safeGetUniform("Amt").set(Mth.clamp(line, 0, 1));
            sh.safeGetUniform("ColEdge").set(cols[0][0], cols[0][1], cols[0][2]);
            sh.safeGetUniform("ColMid").set(cols[1][0], cols[1][1], cols[1][2]);
            sh.safeGetUniform("ColCore").set(cols[2][0], cols[2][1], cols[2][2]);
            sh.safeGetUniform("FillCol").set(fc[0], fc[1], fc[2]);
            sh.safeGetUniform("FillAmt").set(Mth.clamp(fill, 0, 1));
            FxPost.kaioOutline(sh, f.id, d);
        }
    }

    // ---------- the body drawn bigger (pushed last, always popped) ----------

    private static final java.util.Set<Integer> SCALED = new java.util.HashSet<>();

    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.moldaPre(event);
        if (event.isCanceled()) {
            return;
        }
        LivingEntity e = event.getEntity();
        float s = com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.incha(e.getId());
        for (Fx f : ALL.values()) {
            Mescla.de(f.id);
            if (fora(f)) {
                continue;
            }
            if (f.id == e.getId()) {
                s *= f.scale(event.getPartialTick());
            }
        }
        if (Math.abs(s - 1) < 0.002f) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(s, s, s);
        SCALED.add(e.getId());
    }

    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        if (SCALED.remove(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.moldaPost(event);
    }

    // ---------- the pieces (positions relative to the camera), as the previews' px queue ----------

    static Vector3f rel(Vec3 p, Vec3 camera) {
        return new Vector3f((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z));
    }

    static Vector3f at(Vector3f p, Vector3f d, float k) {
        return new Vector3f(d).mul(k).add(p);
    }

    static Vector3f lerp(Vector3f a, Vector3f b, float t) {
        return new Vector3f(a).lerp(b, t);
    }

    static Vector3f lerp(Vec3 a, Vec3 b, float t, Vec3 camera) {
        return rel(a.lerp(b, t), camera);
    }

    // The previews' pxQuad: a and b at the start (across -1 to 1), c and d at the end (c across 1, d across -1); along
    // from y0 to y1. Into the alpha layer, and the copy into the glow layer (a blob only glows; Db.hash seeds the bolts).
    static void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] col, float al0, float al1, int shape, float y0, float y1) {
        quad(a, b, c, d, col, al0, al1, shape, y0, y1, 0);
    }

    // extra: a ring's thickness (0..1, in the param byte's low 7 bits; the glow copy adds 128).
    static void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] col, float al0, float al1, int shape, float y0, float y1, float extra) {
        if (Math.max(al0, al1) <= 0.003f) {
            return;
        }
        float low = Math.round(Mth.clamp(extra, 0, 1) * 127);
        if (shape != BLOB) {
            FxDraw.quadAt(a, d, c, b, y0, y1, shape, low / 255f, col, al0, al1, false);
        }
        if (shape != PUFF) {
            FxDraw.quadAt(a, d, c, b, y0, y1, shape, (128 + low) / 255f, col, al0, al1, true);
        }
    }

    static void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] col, float al0, float al1, int shape) {
        quad(a, b, c, d, col, al0, al1, shape, 0, 1);
    }

    // A band from p0 to p1 turned to the camera (half widths w0, w1).
    static void band(Vector3f p0, Vector3f p1, float w0, float w1, float[] col, float al, int shape, float al1) {
        Vector3f dir = new Vector3f(p1).sub(p0);
        Vector3f view = new Vector3f(p0).add(p1).mul(-0.5f);
        if (view.lengthSquared() < 1.0E-8f) {
            return;
        }
        Vector3f side = dir.cross(view.normalize());
        if (side.lengthSquared() < 1.0E-10f) {
            return;
        }
        side.normalize();
        quad(at(p0, side, -w0), at(p0, side, w0), at(p1, side, w1), at(p1, side, -w1), col, al, al1, shape);
    }

    static void band(Vector3f p0, Vector3f p1, float w0, float w1, float[] col, float al, int shape) {
        band(p0, p1, w0, w1, col, al, shape, al);
    }

    // A square facing the camera.
    static void facing(Vector3f c, float size, float[] col, float al, int shape) {
        float h = size / 2;
        Vector3f x = new Vector3f(FxDraw.left()).mul(h), y = new Vector3f(FxDraw.up()).mul(h);
        quad(new Vector3f(c).sub(x).sub(y), new Vector3f(c).add(x).sub(y), new Vector3f(c).add(x).add(y), new Vector3f(c).sub(x).add(y), col, al, al, shape);
    }

    static void puff(Vector3f c, float size, float[] col, float al) {
        facing(c, size, col, al, PUFF);
    }

    static void blob(Vector3f c, float size, float[] col, float al) {
        facing(c, size, col, al, BLOB);
    }

    // A blob lying flat (a pool of light on the ground): normal up.
    static void flatBlob(Vector3f c, float radius, float[] col, float al) {
        disk(c, new Vector3f(0, 1, 0), radius, col, al, BLOB);
    }

    static void disk(Vector3f c, Vector3f normal, float radius, float[] col, float al, int shape) {
        disk(c, normal, radius, col, al, shape, 0);
    }

    // A hard ring facing the camera (thick: 0..1 of the radius).
    static void ring(Vector3f c, float radius, float[] col, float al, float thick) {
        disk(c, new Vector3f(c).negate(), radius, col, al, RING, thick);
    }

    static void disk(Vector3f c, Vector3f normal, float radius, float[] col, float al, int shape, float extra) {
        Vector3f n = new Vector3f(normal).normalize();
        Vector3f x0 = new Vector3f(n).cross(Math.abs(n.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize();
        Vector3f y0 = new Vector3f(n).cross(x0);
        Vector3f x = x0.mul(radius), y = y0.mul(radius);
        quad(new Vector3f(c).sub(x).sub(y), new Vector3f(c).add(x).sub(y), new Vector3f(c).add(x).add(y), new Vector3f(c).sub(x).add(y), col, al, al, shape, 0, 1, extra);
    }

    // A star: two bands thinning to points, crossing in the middle, flat on the screen (spin turns it).
    static void star(Vector3f c, float len, float w, float spin, float[] col, float al) {
        Vector3f left = FxDraw.left(), up = FxDraw.up();
        for (float ang : new float[] {spin, spin + Mth.HALF_PI}) {
            Vector3f d = new Vector3f(left).mul(Mth.cos(ang)).add(new Vector3f(up).mul(Mth.sin(ang)));
            Vector3f s = new Vector3f(left).mul(-Mth.sin(ang)).add(new Vector3f(up).mul(Mth.cos(ang)));
            Vector3f a = at(c, d, -len), b = at(c, d, len);
            quad(at(a, s, -w), at(a, s, w), at(b, s, w), at(b, s, -w), col, al, al, STAR);
        }
    }

    static float hash(int seed, int k, int salt) {
        return Db.hash(seed, k, salt);
    }

    // ---------- the lightning: the Conqueror's Haki's tube (HakiFx v2) with a white-hot core ----------
    // Stark 2026-11-29: the new charges' bolts still looked like a preview next to the Gear 5 haki's. So they are drawn as
    // its round tube (souls_luffy kind 10, LuffyMesh): a fine zigzag boiling 30 times a second over the bolt's shape, a
    // light that varies in steps and never goes out, the edge and the white-hot thread over 1.0 into the glow layer (the
    // bloom makes the glow, no flat halo). P3.y = 1 turns the haki's black core white. Without the Luffy shader: the
    // old flat bands.

    // One bolt as a tube from a to b: its zigzag (zig, k legs) is drawn in the shader; seed picks the shape.
    private static void tube(Vector3f a, Vector3f b, float r, float[] col, float al, float zig, float k, float seed) {
        Vector3f d = new Vector3f(b).sub(a);
        float len = d.length();
        if (len < 0.05f || al <= 0.003f) {
            return;
        }
        Vector3f z = d.div(len);
        Vector3f x = new Vector3f(0, 1, 0).cross(z);
        if (x.lengthSquared() < 1.0E-6f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(z).cross(x);
        org.joml.Matrix4f m = new org.joml.Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, a.x, a.y, a.z, 1);
        double now = ScreenFx.now() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        // its light: steps of 1/24 s, 0.75 to 1.35, never off
        double st = Math.floor(now * 1.2 + seed * 7), v = Math.sin(st * 12.9898 + seed) * 43758.5453;
        float light = (float) (0.75 + 0.6 * (v - Math.floor(v)));
        LuffyMesh.P p = LuffyMesh.p(LuffyMesh.HAO);
        p.glow = true;
        p.seed = seed;
        p.alpha = Math.min(1, al);
        p.p0 = new float[] {len, r, zig, (float) (now * 0.35 + seed)};
        p.p1 = new float[] {0, 0, k, 1};
        p.p2 = new float[] {1, 0, 0, light};
        p.p3 = new float[] {(float) Math.floor(now * 1.5), 1, 0, 0};
        p.col = col;
        p.col2 = col;
        LuffyMesh.queue(LuffyMesh.Mesh.HALO, m, p, LuffyMesh.BOTH, 19);
    }

    private static boolean tubes() {
        return LuffyMesh.ready() && DbFx.pass;
    }

    // the shader's path (HakiFx.point), so a branch leaves from on top of the bolt
    private static Vector3f tubePoint(Vector3f a, Vector3f b, float zig, float k, float seed, float u) {
        Vector3f d = new Vector3f(b).sub(a);
        float len = d.length();
        Vector3f z = new Vector3f(d).div(Math.max(1.0E-4f, len));
        Vector3f x = new Vector3f(0, 1, 0).cross(z);
        if (x.lengthSquared() < 1.0E-6f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(z).cross(x);
        float f = u * k, q = f - (float) Math.floor(f), env = Mth.sin(u * Mth.PI);
        int i = (int) Math.floor(f);
        float zx = tz(seed, i) + (tz(seed, i + 1) - tz(seed, i)) * q, zy = tz(seed, i + 31) + (tz(seed, i + 32) - tz(seed, i + 31)) * q;
        float k2 = zig * (0.3f + 0.7f * env);
        return new Vector3f(a).add(x.mul(zx * k2)).add(y.mul(zy * k2)).add(z.mul(u * len));
    }

    private static float tz(float seed, float i) {
        double v = Math.sin(i * 91.7 + seed * 13.1) * 43758.5453;
        return (float) ((v - Math.floor(v)) * 2 - 1);
    }

    // A lightning bolt: a broken line from a to b (the seed changes every tick: it crackles), with one branch.
    static void bolt(Vector3f a, Vector3f b, int seed, float w, float[] col, float al, float jag) {
        Vector3f d = new Vector3f(b).sub(a);
        float len = d.length();
        if (len < 0.05f || al <= 0.003f) {
            return;
        }
        int segs = Math.max(3, Math.min(10, Math.round(len * 4)));
        if (tubes()) {
            float sd = hash(seed, 3, 5) * 10, zig = jag * len * 0.3f;
            tube(a, b, w * 0.55f, col, al, zig, segs, sd);
            float u = 0.25f + 0.5f * hash(seed, 7, 3);
            Vector3f o = tubePoint(a, b, zig, segs, sd, u);
            Vector3f dn = new Vector3f(d).div(len);
            Vector3f side = new Vector3f(dn).cross(Math.abs(dn.y) < 0.9f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
            Vector3f up = new Vector3f(dn).cross(side);
            Vector3f bd = new Vector3f(dn).add(side.mul((hash(seed, 8, 3) - 0.5f) * 2.4f)).add(up.mul((hash(seed, 9, 3) - 0.5f) * 2.4f)).normalize();
            float bl = len * (0.25f + 0.2f * hash(seed, 10, 3));
            tube(o, at(o, bd, bl), w * 0.4f, col, al * 0.85f, jag * bl * 0.3f, Math.max(2, segs / 2), sd + 3.7f);
            return;
        }
        Vector3f dn = d.div(len);
        Vector3f u = new Vector3f(dn).cross(Math.abs(dn.y) < 0.9f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
        Vector3f v = new Vector3f(dn).cross(u);
        Vector3f[] pts = new Vector3f[segs + 1];
        pts[0] = a;
        for (int i = 1; i < segs; i++) {
            float s = i / (float) segs, amp = jag * len * Mth.sin(Mth.PI * s) * 0.35f;
            pts[i] = at(a, dn, s * len).add(new Vector3f(u).mul((hash(seed, i, 1) - 0.5f) * 2 * amp)).add(new Vector3f(v).mul((hash(seed, i, 2) - 0.5f) * 2 * amp));
        }
        pts[segs] = b;
        for (int i = 0; i < segs; i++) {
            band(pts[i], pts[i + 1], w, w, col, al, BOLT);
        }
        int bi = 1 + (int) Math.floor(hash(seed, 7, 3) * (segs - 2));
        if (bi < segs) {
            Vector3f bd = new Vector3f(dn).add(new Vector3f(u).mul((hash(seed, 8, 3) - 0.5f) * 2.4f)).add(new Vector3f(v).mul((hash(seed, 9, 3) - 0.5f) * 2.4f)).normalize();
            Vector3f e = at(pts[bi], bd, len * (0.25f + 0.2f * hash(seed, 10, 3)));
            Vector3f m = lerp(pts[bi], e, 0.5f).add(new Vector3f(u).mul((hash(seed, 11, 3) - 0.5f) * len * 0.12f));
            band(pts[bi], m, w * 0.7f, w * 0.7f, col, al * 0.9f, BOLT);
            band(m, e, w * 0.7f, w * 0.4f, col, al * 0.8f, BOLT);
        }
    }

    // A jagged path drawn as bolt pieces (the Final Flash's long random lightning), width tapering along it. As tubes:
    // one per leg, slightly longer than the leg so the pointed ends overlap at the joints.
    static void path(Vector3f[] pts, int n, float w, float[] col, float al) {
        for (int i = 0; i < n - 1; i++) {
            float s0 = i / (float) Math.max(1, n - 1), s1 = (i + 1) / (float) Math.max(1, n - 1);
            if (tubes()) {
                Vector3f a = pts[i], b = pts[i + 1], d = new Vector3f(b).sub(a);
                float len = d.length(), ww = w * (1 - 0.65f * (s0 + s1) / 2);
                if (len < 0.02f) {
                    continue;
                }
                d.div(len);
                float ext = Math.min(len * 0.3f, ww * 2);
                tube(at(a, d, i == 0 ? 0 : -ext), at(b, d, i == n - 2 ? 0 : ext), ww * 0.55f, col, al, len * 0.06f, 2, (float) ((i * 1.37 + n * 0.71) % 10));
                continue;
            }
            band(pts[i], pts[i + 1], w * (1 - 0.65f * s0), w * (1 - 0.65f * s1), col, al, BOLT);
        }
    }

    static Vector3f randomDir() {
        float y = RANDOM.nextFloat() * 2 - 1, a = RANDOM.nextFloat() * TAU, r = (float) Math.sqrt(1 - y * y);
        return new Vector3f(Mth.cos(a) * r, y, Mth.sin(a) * r);
    }

    static Vec3 randomVec() {
        Vector3f d = randomDir();
        return new Vec3(d.x, d.y, d.z);
    }

    static int rndInt(int n) {
        return RANDOM.nextInt(Math.max(1, n));
    }

    static float clamp(float x, float lo, float hi) {
        return Mth.clamp(x, lo, hi);
    }

    static float smooth(float x) {
        return DbFx.smooth(x);
    }

    static float easeOut(float x) {
        return DbFx.easeOut(x);
    }

    // The flat direction a body looks, and its side (the previews' flatV(look) and look x up).
    static Vec3 flatLook(LivingEntity e) {
        Vec3 l = e.getLookAngle();
        Vec3 f = new Vec3(l.x, 0, l.z);
        return f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    static Vec3 sideOf(Vec3 flatLook) {
        return flatLook.cross(new Vec3(0, 1, 0));
    }

    // The ground's height under p (a short look down, up to 12 blocks; p's own height when nothing is found).
    static double groundBelow(Vec3 p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return p.y;
        }
        Vec3 from = p.add(0, 0.5, 0);
        var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(from, from.add(0, -12, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? p.y : hit.getLocation().y;
    }

    // An orthonormal frame round n (the previews' u and v).
    static Vector3f[] frame(Vector3f n0) {
        Vector3f n = new Vector3f(n0).normalize();
        Vector3f u = new Vector3f(n).cross(Math.abs(n.y) < 0.9f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
        Vector3f v = new Vector3f(n).cross(u);
        return new Vector3f[] {u, v};
    }
}
