// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.ShaderInstance;

// The Dragon Ball kits' 3D effects, drawn the way the approved pages draw them (three.js): one unit mesh per effect
// (sphere, open tube, flat square) bent in souls_ki exactly as there, see-through and premultiplied, behind blocks.
// DbFx queues what to draw while it walks its effects; FxWorld draws the queue twice: into the frame after the
// see-through layer, and into the glow layer (the bloom). Each piece is drawn back faces first, then front faces, far
// pieces before near ones, like the pages' renderOrder.
public final class KiMesh {
    public enum Mesh {
        BLAST(112, 84), AURA(128, 96), BALL(96, 72), HALO(64, 48), FLASH(32, 24), TUBE(72, 200), SPIRAL(48, 600), WIND(64, 60), QUAD(1, 1), BOX(1, 1), DOME(96, 64), THIN(8, 40);

        final int a;
        final int b;
        VertexBuffer vbo;

        Mesh(int a, int b) {
            this.a = a;
            this.b = b;
        }
    }

    public static final int BLAST = 0, GENKI = 1, HALO = 2, BEAM = 3, RING = 4, SHELL = 5, FLASH = 6, SUN = 7, SUN_HALO = 8, SAW = 9, KIEN = 10,
            SPIRAL = 11, WIND = 12, KATON = 13, KATON_RING = 14, SHADOW_PATH = 15, SHADOW_SEA = 16, FLIGHT_SHELL = 17, FLIGHT_RING = 18,
            // 17-18 the Dragon Ball flight; 19-24 the combat flight page; 25-29 and 36-38 the Mini Genki Dama (client/fx/KaiohFx); 30-32 the Naruto kit (forja/naruto-kit); 33-34 Kakashi, 35 Gaara
            RASEN = 30, RASEN_WIND = 31, RASENSHURIKEN = 32, KAMUI_VORTEX = 33, NINKEN_SEAL = 34, SAND_QUICK = 35,
            // 40-59 the Jujutsu kits (Inumaki, Nobara, Miwa)
            VOICE = 40, BIND = 41, NAIL_TRAIL = 42, THORN = 43, NB_BURST = 44, NB_LINK = 45,
            MW_SLASH = 46, MW_CUT = 47, MW_DOMAIN = 48, MW_WALL = 49, MW_STREAK = 50;
    // 60-69 Ino (forja/ino-kit): her spirit's boxes, a mind thread, the diamond seal, the spiral, the Shinranshin's cone, the
    // spirit's trail, the Teatro Mental's dome and sky, a lit solid (flowers).
    public static final int INO_GHOST = 60, INO_THREAD = 61, INO_SEAL = 62, INO_SPIRAL = 63, INO_WAVE = 64, INO_TAIL = 65, INO_DOME = 66, INO_SKY = 67,
            INO_SOLID = 68;
    // 70-71 the aura remake (forja/auras-db-v2, Stark 2026-11-14): its light leaking over the ground, its birth shockwave.
    public static final int AURA_GROUND = 70, AURA_SHOCK = 71;
    // 72-74 the Clash de poderes (forja/clash-poderes, client/fx/ClashFx): the point's bicolor sphere, its halo, its crown.
    public static final int CLASH_CORE = 72, CLASH_HALO = 73, CLASH_CROWN = 74;
    // 85-94 the Jujutsu port, second batch (Todo, Nanami, Itadori): 85 Itadori's cursed energy on the fists (the shell of
    // kind 5 with forja/itadori-kit CURSED_F: dense, blue inside, a black edge).
    public static final int IT_CURSED = 85;
    public static final int FRONT = 1, BACK = 2, BOTH = 3;

    // Everything souls_ki reads; queue() keeps a copy, so one P can be reused for the next piece.
    public static final class P {
        public int kind;
        public float life, seed, time, flat, len = 1, w = 0.5f, flow, alpha = 1, tail = -1, pulse, smoke, skirt = 1;
        public float[] color = {0.55f, 0.83f, 1f}, color2 = {1f, 0.37f, 0.68f}, dust = {0.8f, 0.74f, 0.62f};
        public float phase, growth, flashAmt, tongue = 0.36f, spike = 0.1f, spikeFreq = 4.5f, spikeSharp = 2.2f, crown = 0.55f, up = 0.5f, thresh = 0.62f;
        public float[] size = {0.62f, 1.12f, 0.5f};
        public float ringR, ringMax = 1, rot, teeth = 26, pitch = 1.05f, twist;
        public float r0 = 0.3f, r1 = 1, flare = 1, bend;
        // the aura remake (kind 5 with style 1; see souls_ki.vsh)
        public float style, comet, pullAmt, burst, flicker, outline = 2.5f;
        public float[] tailDir = {0, 1, 0}, pullPos = {0, 0, 0}, blow = {0, 0, 0};
        // false: never drawn into the glow layer (smoke, dust)
        public boolean glow = true;
        // true: an opaque ball (the Genki Dama's core, the Supernova's sun), drawn first and writing depth like the
        // pages' plain ShaderMaterial, so the halo and the corona behind it stay hidden instead of washing over its face
        public boolean solid;

        P copy() {
            P p = new P();
            p.kind = kind; p.life = life; p.seed = seed; p.time = time; p.flat = flat; p.len = len; p.w = w; p.flow = flow; p.alpha = alpha; p.tail = tail;
            p.pulse = pulse; p.smoke = smoke; p.skirt = skirt; p.color = color.clone(); p.color2 = color2.clone(); p.dust = dust.clone();
            p.phase = phase; p.growth = growth; p.flashAmt = flashAmt; p.tongue = tongue; p.spike = spike; p.spikeFreq = spikeFreq; p.spikeSharp = spikeSharp;
            p.crown = crown; p.up = up; p.thresh = thresh; p.size = size.clone(); p.ringR = ringR; p.ringMax = ringMax; p.rot = rot; p.teeth = teeth;
            p.pitch = pitch; p.twist = twist; p.r0 = r0; p.r1 = r1; p.flare = flare; p.bend = bend; p.glow = glow; p.solid = solid;
            p.style = style; p.comet = comet; p.pullAmt = pullAmt; p.burst = burst; p.flicker = flicker; p.outline = outline;
            p.tailDir = tailDir.clone(); p.pullPos = pullPos.clone(); p.blow = blow.clone();
            return p;
        }
    }

    private record Cmd(Mesh mesh, Matrix4f model, P p, int sides, float dist, int order, float dono) {
    }

    private static final List<Cmd> QUEUE = new ArrayList<>();
    private static boolean broken;

    private KiMesh() {
    }

    // A fresh set of parameters for one kind of piece.
    public static P p(int kind) {
        P p = new P();
        p.kind = kind;
        return p;
    }

    public static boolean ready() {
        return FxShaders.ki != null && !broken;
    }

    // Queues a piece. order: ties broken by it (bigger = drawn later, on top), like the pages' renderOrder.
    public static void queue(Mesh mesh, Matrix4f model, P p, int sides, int order) {
        if (!ready()) {
            return;
        }
        Vector3f c = model.getTranslation(new Vector3f());
        float dist = c.length();
        P q = p.copy();
        float reach = reach(mesh, model);
        if (reach > 0 && dist < reach * (mesh == Mesh.BALL && sides == FRONT ? 1 : 1.25f)) {
            // The camera inside a ball, a halo, a flash, an aura or a dome: on the pages the camera never goes in, but
            // here a fingertip flash or the Genki's halo can wrap it, and the inside then paints the whole screen (the
            // pink screen of the Makankosappo shot). Small pieces fade out as the camera gets in; a big blast dome only
            // thins out (being inside your own Explosao Final still shows it, and you can still see yourself turn to stone).
            // A ball drawn from the outside only (the Genki Dama, the Supernova's sun) shows nothing from inside anyway, so
            // it stays whole and solid right up to its surface (a Supernova held over a third-person camera used to go
            // see-through and dark long before the camera got to it).
            boolean shell = mesh == Mesh.BALL && sides == FRONT;
            float k = shell ? Math.max(0, Math.min(1, (dist / reach - 0.92f) / 0.08f)) : Math.max(0, Math.min(1, (dist / reach - 0.85f) / 0.4f));
            k = k * k * (3 - 2 * k);
            boolean big = mesh == Mesh.BLAST && reach > 3.25f;
            q.alpha *= big ? 0.3f + 0.7f * k : k;
            if (q.alpha <= 0.002f) {
                return;
            }
        }
        if (q.alpha < 0.999f) {
            q.solid = false;
        }
        QUEUE.add(new Cmd(mesh, new Matrix4f(model), q, sides, dist, order, Mescla.dono()));
    }

    // How far a round piece reaches from its center (0: not round; tubes and squares are left alone).
    private static float reach(Mesh mesh, Matrix4f model) {
        float bound = switch (mesh) {
            case BLAST -> 1.3f;
            case AURA -> 1.75f;
            case BALL, HALO, FLASH -> 1.06f;
            default -> 0;
        };
        if (bound == 0) {
            return 0;
        }
        Vector3f s = model.getScale(new Vector3f());
        return Math.max(s.x, Math.max(s.y, s.z)) * bound;
    }

    // ---------- where things go (camera-relative) ----------

    public static Matrix4f sphere(Vector3f center, float r) {
        return new Matrix4f().translation(center).scale(r);
    }

    // A tube from `from` pointing along `dir` (its length is P.len, its width P.w, both in the shader).
    public static Matrix4f along(Vector3f from, Vector3f dir) {
        Vector3f d = new Vector3f(dir);
        if (d.lengthSquared() < 1.0E-8f) {
            d.set(0, 0, 1);
        }
        d.normalize();
        Quaternionf q = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), d);
        return new Matrix4f().translation(from).rotate(q);
    }

    // A flat square lying on the ground (half size `half`), or turned by q.
    public static Matrix4f flat(Vector3f center, float half) {
        return new Matrix4f().translation(center).scale(half, 1, half);
    }

    public static Matrix4f disc(Vector3f center, float half, Quaternionf q) {
        return new Matrix4f().translation(center).rotate(q).scale(half, 1, half);
    }

    // ---------- drawing (FxWorld) ----------

    public static boolean pending() {
        return !QUEUE.isEmpty() || InoFlowers.pending();
    }

    // glow false: into the frame; true: into the glow layer (between FxPost.beginGlow and endGlow).
    public static void flush(boolean glow) {
        if (QUEUE.isEmpty() && !InoFlowers.pending() || !ready()) {
            return;
        }
        ShaderInstance shader = FxShaders.ki;
        try {
            build();
            // Like three.js on the pages: renderOrder first (smoke under the dome, halo over the ball), then far before near.
            QUEUE.sort((x, y) -> x.order() != y.order() ? Integer.compare(x.order(), y.order()) : Float.compare(y.dist(), x.dist()));
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(false);
            RenderSystem.enableCull();
            Matrix4f view = RenderSystem.getModelViewMatrix(), proj = RenderSystem.getProjectionMatrix();
            // The opaque balls first, writing depth (into the frame only; the glow layer copies that depth).
            if (!glow) {
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                for (Cmd c : QUEUE) {
                    if (c.p().solid) {
                        draw(shader, c, false, view, proj);
                    }
                }
                // Ino's flower beds: the same lit solids, all of them in one instanced draw per mesh.
                InoFlowers.flush(view, proj);
                RenderSystem.depthMask(false);
                RenderSystem.enableBlend();
            }
            for (Cmd c : QUEUE) {
                if (glow && !c.p().glow || !glow && c.p().solid) {
                    continue;
                }
                draw(shader, c, glow, view, proj);
            }
        } catch (RuntimeException e) {
            broken = true;
            com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.error("Dragon Ball 3D effects failed; they are off until restart", e);
        } finally {
            Mescla.de(null);
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    // One piece: back faces first, then front faces.
    private static void draw(ShaderInstance shader, Cmd c, boolean glow, Matrix4f view, Matrix4f proj) {
        Mescla.poe(c.dono());
        set(shader, c, glow);
        VertexBuffer vbo = c.mesh().vbo;
        vbo.bind();
        if ((c.sides() & BACK) != 0) {
            GL11.glCullFace(GL11.GL_FRONT);
            vbo.drawWithShader(view, proj, shader);
        }
        if ((c.sides() & FRONT) != 0) {
            GL11.glCullFace(GL11.GL_BACK);
            vbo.drawWithShader(view, proj, shader);
        }
        VertexBuffer.unbind();
    }

    // End of the frame: the next one queues again.
    public static void endFrame() {
        QUEUE.clear();
        InoFlowers.endFrame();
    }

    private static void set(ShaderInstance s, Cmd c, boolean glow) {
        P p = c.p();
        s.safeGetUniform("Model").set(c.model());
        s.safeGetUniform("Kind").set((float) p.kind);
        s.safeGetUniform("Life").set(p.life);
        s.safeGetUniform("Seed").set(p.seed);
        s.safeGetUniform("Time").set(p.time);
        s.safeGetUniform("Flat").set(p.flat);
        s.safeGetUniform("Len").set(p.len);
        s.safeGetUniform("W").set(p.w);
        s.safeGetUniform("Flow").set(p.flow);
        s.safeGetUniform("Alpha").set(p.alpha);
        s.safeGetUniform("Tail").set(p.tail);
        s.safeGetUniform("Pulse").set(p.pulse);
        s.safeGetUniform("Smoke").set(p.smoke);
        s.safeGetUniform("Skirt").set(p.skirt);
        s.safeGetUniform("Color").set(p.color[0], p.color[1], p.color[2]);
        s.safeGetUniform("Color2").set(p.color2[0], p.color2[1], p.color2[2]);
        s.safeGetUniform("Dust").set(p.dust[0], p.dust[1], p.dust[2]);
        s.safeGetUniform("LightDir").set(-0.4f, 0.8f, 0.45f);
        s.safeGetUniform("Phase").set(p.phase);
        s.safeGetUniform("Growth").set(p.growth);
        s.safeGetUniform("FlashAmt").set(p.flashAmt);
        s.safeGetUniform("Tongue").set(p.tongue);
        s.safeGetUniform("Spike").set(p.spike);
        s.safeGetUniform("SpikeFreq").set(p.spikeFreq);
        s.safeGetUniform("SpikeSharp").set(p.spikeSharp);
        s.safeGetUniform("Crown").set(p.crown);
        s.safeGetUniform("Up").set(p.up);
        s.safeGetUniform("Thresh").set(p.thresh);
        s.safeGetUniform("Size").set(p.size[0], p.size[1], p.size[2]);
        s.safeGetUniform("RingR").set(p.ringR);
        s.safeGetUniform("RingMax").set(p.ringMax);
        s.safeGetUniform("Rot").set(p.rot);
        s.safeGetUniform("Teeth").set(p.teeth);
        s.safeGetUniform("Pitch").set(p.pitch);
        s.safeGetUniform("Twist").set(p.twist);
        s.safeGetUniform("R0").set(p.r0);
        s.safeGetUniform("R1").set(p.r1);
        s.safeGetUniform("Flare").set(p.flare);
        s.safeGetUniform("Bend").set(p.bend);
        s.safeGetUniform("Style").set(p.style);
        s.safeGetUniform("Comet").set(p.comet);
        s.safeGetUniform("PullAmt").set(p.pullAmt);
        s.safeGetUniform("Burst").set(p.burst);
        s.safeGetUniform("Flicker").set(p.flicker);
        s.safeGetUniform("Outline").set(p.outline);
        s.safeGetUniform("TailDir").set(p.tailDir[0], p.tailDir[1], p.tailDir[2]);
        s.safeGetUniform("PullPos").set(p.pullPos[0], p.pullPos[1], p.pullPos[2]);
        s.safeGetUniform("Blow").set(p.blow[0], p.blow[1], p.blow[2]);
        s.safeGetUniform("GlowPass").set(glow ? 1f : 0f);
        boolean highPass = p.kind == BLAST || p.kind == GENKI || p.kind == HALO || p.kind == SUN || p.kind == SUN_HALO
                || p.kind == KATON || p.kind == KATON_RING || p.kind == 19 || p.kind == 21 || p.kind == 22 || p.kind == 29 || p.kind == 36 || p.kind == 37
                || p.kind == CLASH_CORE || p.kind == CLASH_HALO || p.kind == CLASH_CROWN;
        s.safeGetUniform("HighPass").set(highPass ? 1f : 0f);
    }

    // ---------- the unit meshes, built once ----------

    private static void build() {
        for (Mesh m : Mesh.values()) {
            if (m.vbo != null) {
                continue;
            }
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
            shape(m, b::addVertex);
            VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vbo.bind();
            vbo.upload(b.buildOrThrow());
            VertexBuffer.unbind();
            m.vbo = vbo;
        }
    }

    // Where each vertex of a unit mesh goes (the VertexBuffer above, or InoFlowers' instanced copy of the same mesh).
    interface Sink {
        void v(float x, float y, float z);
    }

    static void shape(Mesh m, Sink b) {
        switch (m) {
            case TUBE, SPIRAL, WIND, THIN -> tube(b, m.a, m.b);
            case QUAD -> quad(b);
            case BOX -> box(b);
            default -> sphere(b, m.a, m.b);
        }
    }

    // The unit mesh as a flat list of triangle corners (x, y, z each), the same ones its VertexBuffer holds.
    static float[] positions(Mesh m) {
        List<float[]> out = new ArrayList<>();
        shape(m, (x, y, z) -> out.add(new float[] {x, y, z}));
        float[] f = new float[out.size() * 3];
        for (int i = 0; i < out.size(); i++) {
            System.arraycopy(out.get(i), 0, f, i * 3, 3);
        }
        return f;
    }

    // Unit sphere, like THREE.SphereGeometry(1, w, h).
    private static void sphere(Sink b, int w, int h) {
        for (int j = 0; j < h; j++) {
            float t0 = (float) Math.PI * j / h, t1 = (float) Math.PI * (j + 1) / h;
            for (int i = 0; i < w; i++) {
                float p0 = (float) (Math.PI * 2) * i / w, p1 = (float) (Math.PI * 2) * (i + 1) / w;
                float[] a = sp(t0, p0), c = sp(t1, p0), d = sp(t1, p1), e = sp(t0, p1);
                tri(b, a, e, c);
                tri(b, e, d, c);
            }
        }
    }

    private static float[] sp(float theta, float phi) {
        return new float[] {(float) (-Math.cos(phi) * Math.sin(theta)), (float) Math.cos(theta), (float) (Math.sin(phi) * Math.sin(theta))};
    }

    // Open unit tube: radius 1, y from 0 to 1 (like CylinderGeometry(1, 1, 1, w, h, true) moved up by half).
    private static void tube(Sink b, int w, int h) {
        for (int j = 0; j < h; j++) {
            float y0 = j / (float) h, y1 = (j + 1) / (float) h;
            for (int i = 0; i < w; i++) {
                float a0 = (float) (Math.PI * 2) * i / w, a1 = (float) (Math.PI * 2) * (i + 1) / w;
                float[] p = {(float) Math.sin(a0), y0, (float) Math.cos(a0)}, q = {(float) Math.sin(a1), y0, (float) Math.cos(a1)};
                float[] r = {(float) Math.sin(a1), y1, (float) Math.cos(a1)}, s = {(float) Math.sin(a0), y1, (float) Math.cos(a0)};
                tri(b, p, q, r);
                tri(b, p, r, s);
            }
        }
    }

    // Flat square from -1 to 1 in x and z.
    private static void quad(Sink b) {
        float[] a = {-1, 0, -1}, c = {1, 0, -1}, d = {1, 0, 1}, e = {-1, 0, 1};
        tri(b, a, d, c);
        tri(b, a, e, d);
    }

    // Unit box from -0.5 to 0.5 (THREE.BoxGeometry(1, 1, 1)), outward faces.
    private static void box(Sink b) {
        float h = 0.5f;
        float[][] v = {{-h, -h, -h}, {h, -h, -h}, {h, h, -h}, {-h, h, -h}, {-h, -h, h}, {h, -h, h}, {h, h, h}, {-h, h, h}};
        int[][] f = {{0, 3, 2, 1}, {4, 5, 6, 7}, {0, 4, 7, 3}, {1, 2, 6, 5}, {3, 7, 6, 2}, {0, 1, 5, 4}};
        for (int[] q : f) {
            tri(b, v[q[0]], v[q[1]], v[q[2]]);
            tri(b, v[q[0]], v[q[2]], v[q[3]]);
        }
    }

    private static void tri(Sink b, float[] p, float[] q, float[] r) {
        b.v(p[0], p[1], p[2]);
        b.v(q[0], q[1], q[2]);
        b.v(r[0], r[1], r[2]);
    }
}
