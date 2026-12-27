// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.zip.GZIPInputStream;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

// The big sculpted models (tools/escultura): a mesh made of pieces, each with a material and two bones, and its own
// shader generated from the preview page's GLSL. Loaded the first time it is asked for. A model that fails to load or
// draw goes off until restart and says why in the log; it never takes the game down.
public final class EscModel {
    // Filled by FxShaders: souls_esc_<name>.
    static final Map<String, ShaderInstance> SHADERS = new HashMap<>();
    private static final Map<String, EscModel> MODELS = new ConcurrentHashMap<>();
    static final String[] NAMES = {"kakashi_susanoo", "golem_madeira", "dragao_aizen", "kirin", "mao_areia", "dragao_madeira", "buda"};

    // Models already unpacked, waiting for the first draw.
    private static final Map<String, EscMesh> READ = new ConcurrentHashMap<>();

    private record Piece(int mat, String bone, int a, int b, Vector3f center, VertexBuffer vbo) {
    }

    // One bone of a pose: turned and scaled round its own pivot, then moved.
    public static final class Bone {
        public final Quaternionf turn = new Quaternionf();
        public final Vector3f move = new Vector3f();
        public float scale = 1;
        private final int parent;
        private final Vector3f pivot;
        private final Matrix4f m = new Matrix4f();

        private Bone(int parent, Vector3f pivot) {
            this.parent = parent;
            this.pivot = pivot;
        }

        public Matrix4f matrix() {
            return m;
        }

        // Where it rests in the sculpture.
        public Vector3f pivot() {
            return new Vector3f(pivot);
        }

        // A bone hung from the root, put at a point with its own axes: z looks along front, x stays as near side as it can.
        public void frame(Vector3f at, Vector3f side, Vector3f front) {
            Vector3f z = new Vector3f(front).normalize(), x = new Vector3f(side).fma(-side.dot(z), z).normalize(), y = new Vector3f(z).cross(x);
            turn.setFromNormalized(new Matrix3f(x, y, z));
            move.set(at).sub(pivot);
        }
    }

    private final String name;
    private final List<Piece> pieces = new ArrayList<>();
    private final List<Bone> bones = new ArrayList<>();
    private final Map<String, Bone> byName = new HashMap<>();
    private boolean broken;

    private EscModel(String name) {
        this.name = name;
    }

    // Null while its shader is missing or the model is broken.
    public static EscModel get(String name) {
        if (!SHADERS.containsKey(name)) {
            return null;
        }
        EscModel m = MODELS.computeIfAbsent(name, n -> {
            EscModel made = new EscModel(n);
            try {
                made.load();
            } catch (RuntimeException | IOException e) {
                made.fail(e);
            }
            return made;
        });
        return m.broken ? null : m;
    }

    // Unpacks the files of big models before they are first drawn; safe off the render thread (no GL).
    public static void preload(String... names) {
        for (String n : names) {
            try {
                if (!MODELS.containsKey(n)) {
                    READ.put(n, read(n));
                }
            } catch (IOException | RuntimeException e) {
                BattlegroundsMod.LOGGER.warn("Sculpted model {} could not be read early", n, e);
            }
        }
    }

    private static EscMesh read(String name) throws IOException {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "models/mesh/esc_" + name + ".bin");
        try (InputStream raw = Minecraft.getInstance().getResourceManager().open(id); GZIPInputStream gz = new GZIPInputStream(raw)) {
            return new EscMesh(gz.readAllBytes());
        }
    }

    public void fail(Exception e) {
        broken = true;
        BattlegroundsMod.LOGGER.error("Sculpted model {} is off until restart", name, e);
    }

    private void load() throws IOException {
        EscMesh mesh = READ.remove(name);
        if (mesh == null) {
            mesh = read(name);
        }
        List<String> names = new ArrayList<>();
        for (EscMesh.Joint j : mesh.joints) {
            Bone b = new Bone(j.parent(), new Vector3f(j.x(), j.y(), j.z()));
            bones.add(b);
            byName.put(j.name(), b);
            names.add(j.name());
        }
        for (EscMesh.Part q : mesh.parts) {
            float[] pos = q.pos();
            byte[] normal = q.normal(), mask = q.masks();
            VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
            // its own memory, given back at once: the shared one would stay as big as the biggest model
            try (ByteBufferBuilder mem = new ByteBufferBuilder(Math.max(256, q.tris().length * DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL.getVertexSize()))) {
                BufferBuilder out = new BufferBuilder(mem, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
                for (int v : q.tris()) {
                    int o = v * 5;
                    out.addVertex(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]).setUv((mask[o + 1] & 255) / 255f, 0)
                            .setColor(mask[o] & 255, mask[o + 2] & 255, mask[o + 3] & 255, mask[o + 4] & 255)
                            .setNormal(normal[v * 3] / 127f, normal[v * 3 + 1] / 127f, normal[v * 3 + 2] / 127f);
                }
                vbo.bind();
                vbo.upload(out.buildOrThrow());
                VertexBuffer.unbind();
            }
            pieces.add(new Piece(q.mat(), names.get(q.a()), q.a(), q.b(), new Vector3f(q.cx(), q.cy(), q.cz()), vbo));
        }
    }

    // ---------- the pose ----------

    // Back to rest; then turn the bones wanted and call solve().
    public EscModel rest() {
        for (Bone b : bones) {
            b.turn.identity();
            b.move.zero();
            b.scale = 1;
        }
        return this;
    }

    public Bone bone(String bone) {
        return byName.get(bone);
    }

    public void solve() {
        for (Bone b : bones) {
            b.m.translation(b.pivot.x + b.move.x, b.pivot.y + b.move.y, b.pivot.z + b.move.z).rotate(b.turn).scale(b.scale)
                    .translate(-b.pivot.x, -b.pivot.y, -b.pivot.z);
            if (b.parent >= 0) {
                b.m.mulLocal(bones.get(b.parent).m);
            }
        }
    }

    // A long body (tools/escultura/dragao.py) laid on a line: at(d) = the point d units behind the head's middle, in the
    // model's units; side = the head's left. The frame is carried down the spine without twisting.
    public void spine(int joints, Function<Float, Vector3f> at, Vector3f side) {
        Vector3f x = new Vector3f(side);
        for (int i = -1; i < joints; i++) {
            float d = i < 0 ? 0.2f : 0.35f + i * SPINE_STEP;
            Vector3f front = at.apply(d - 0.3f).sub(at.apply(d + 0.3f), new Vector3f());
            if (front.lengthSquared() < 1.0E-8f) {
                front.set(0, 0, 1);
            }
            front.normalize();
            x.fma(-x.dot(front), front).normalize();
            (i < 0 ? bone("cab") : bone("c" + i)).frame(at.apply(d), x, front);
        }
    }

    public static final float SPINE_STEP = 0.65f;

    // ---------- the frame's queue: models asked for while the other effects are being gathered ----------

    private static final List<Consumer<Boolean>> QUEUE = new ArrayList<>();

    // draw is told whether this is the glow layer; it may run once or twice in the frame.
    public static void queue(Consumer<Boolean> draw) {
        QUEUE.add(draw);
    }

    public static void flush(boolean glow, boolean last) {
        for (Consumer<Boolean> q : QUEUE) {
            q.accept(glow);
        }
        if (last) {
            QUEUE.clear();
        }
    }

    // ---------- drawing ----------

    ShaderInstance shader() {
        return SHADERS.get(name);
    }

    // The matrix that takes the model's units (front +z) to the camera's: set once before the passes.
    public void place(Matrix4f model) {
        ShaderInstance sh = shader();
        sh.safeGetUniform("Model").set(model);
        Vector3f eye = new Matrix4f(model).invert().transformPosition(new Vector3f());
        sh.safeGetUniform("Eye").set(eye.x, eye.y, eye.z);
    }

    public void set(String uniform, float v) {
        shader().safeGetUniform(uniform).set(v);
    }

    // The pieces whose material is taken, with the shader's pass (the order of the functions in previa/<name>.glsl),
    // pushed out by fat along their normals.
    public void draw(int pass, float fat, IntPredicate mats) {
        draw(pass, fat, (mat, bone) -> mats.test(mat));
    }

    // Picks pieces by material and by the name of their first bone.
    public interface Pick {
        boolean test(int mat, String bone);
    }

    public void draw(int pass, float fat, Pick mats) {
        ShaderInstance sh = shader();
        Matrix4f view = RenderSystem.getModelViewMatrix();
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        sh.safeGetUniform("Pass").set((float) pass);
        sh.safeGetUniform("Fat").set(fat);
        for (Piece p : pieces) {
            if (!mats.test(p.mat, p.bone)) {
                continue;
            }
            sh.safeGetUniform("Mat").set((float) p.mat);
            sh.safeGetUniform("BoneA").set(bones.get(p.a).m);
            sh.safeGetUniform("BoneB").set(bones.get(p.b).m);
            p.vbo.bind();
            p.vbo.drawWithShader(view, proj, sh);
        }
        VertexBuffer.unbind();
    }

    public static void premul() {
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }

    // An opaque model whole: its ink outline (the hull turned inside out), then its body, writing depth. The outline goes
    // first so that the body covers it everywhere but the rim. Leaves the state as it found it.
    public void solid(int body, int ink, float fat, IntPredicate inked) {
        solid(body, ink, fat, inked, (mat, bone) -> true);
    }

    public void solid(int body, int ink, float fat, IntPredicate inked, Pick shown) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        premul();
        try {
            GL11.glCullFace(GL11.GL_FRONT);
            draw(ink, fat, (mat, bone) -> inked.test(mat) && shown.test(mat, bone));
            GL11.glCullFace(GL11.GL_BACK);
            draw(body, 0, shown);
        } finally {
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    // The additive shell round a model: its pieces pushed out by fat, over what is already drawn, writing no depth.
    public void shell(int pass, float fat, Pick shown, boolean glow) {
        set("GlowPass", glow ? 1 : 0);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        premul();
        try {
            draw(pass, fat, shown);
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    // A see-through model of chakra: its depth first, so it never shows its own insides, the ink outline, the body, and
    // the flame round it (the pieces of material aura). In the glow layer only the body and the flame.
    public void ghost(int body, int ink, int flame, float fat, int aura, IntPredicate inked, Pick shown, boolean glow) {
        set("GlowPass", glow ? 1 : 0);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableBlend();
        premul();
        try {
            RenderSystem.disableCull();
            if (!glow) {
                RenderSystem.depthMask(true);
                RenderSystem.colorMask(false, false, false, false);
                draw(body, 0, (mat, bone) -> mat != aura && shown.test(mat, bone));
                RenderSystem.colorMask(true, true, true, true);
                RenderSystem.enableCull();
                GL11.glCullFace(GL11.GL_FRONT);
                draw(ink, fat, (mat, bone) -> mat != aura && inked.test(mat) && shown.test(mat, bone));
                GL11.glCullFace(GL11.GL_BACK);
                RenderSystem.disableCull();
            }
            RenderSystem.depthMask(false);
            draw(body, 0, (mat, bone) -> mat != aura && shown.test(mat, bone));
            RenderSystem.enableCull();
            draw(flame, 0, (mat, bone) -> mat == aura && shown.test(mat, bone));
        } finally {
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.enableCull();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
