// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.io.DataInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix4f;
import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.Warm;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

// How Gilgamesh's things are drawn: every mesh of the approved preview (the 20 weapons in two levels of detail, Ea, the
// Vimana, Enkidu's links, the portals' quads: assets/.../fx/gg/malhas.bin, exported from forja/gilgamesh-kit) sits on the
// graphics card once, and everything that uses one mesh with one shader goes in a single instanced draw, however many there
// are: 90 weapons falling, 1800 links, 260 portals. One instance = its matrix (camera-relative) and three groups of four
// numbers the shader reads (iA, iB, iC). The way the draw is made is InoFlowers'.
public final class GgGl {
    static final String[] SHADERS = {"gate", "glow", "trail", "halo", "luz", "brilho", "crown", "drop", "ghost", "selo", "onda", "flash", "vortex", "tear",
            "glass", "ea", "leaf", "leafglow", "jet", "neon", "ship", "metal", "dust", "silhueta", "storm",
            "ceu", "parede", "arma", "risco", "raio"};
    static final int SOLID = 0, LIGHT = 1, OVER = 2; // writes depth; premultiplied over; the same without the depth test (volumes)
    private static final int STRIDE = 28;
    private static final int VERTEX = 32;
    private static final Map<String, ShaderInstance> SHADER = new HashMap<>();
    static ShaderInstance lamps;

    // the lamps shader is anybody's: Jinwoo's blue uses it too (jw/JwLamps)
    public static ShaderInstance lamps() {
        return lamps;
    }

    private static final Map<String, Mesh> MESHES = new java.util.concurrent.ConcurrentHashMap<>();
    // in the order they are drawn
    private static final Map<String, Batch> BATCHES = new LinkedHashMap<>();
    private static boolean loaded, broken;
    private static CompletableFuture<Boolean> loading;

    static final class Mesh {
        String name;
        float length, y0;
        int verts, indices, vbo, ibo;
        byte[] data;
        int[] index;
        Mesh of; // a piece of another mesh: the same vertices, its own triangles
        float[] lo = new float[3];
        float size;
        boolean uv;
    }

    static final class Batch {
        final String shader;
        final Mesh mesh;
        final int mode, order;
        final float bloom;
        float[] data = new float[STRIDE * 16];
        int count, vao, instances, program;
        FloatBuffer upload;

        Batch(String shader, Mesh mesh, int mode, int order, float bloom) {
            this.shader = shader;
            this.mesh = mesh;
            this.mode = mode;
            this.order = order;
            this.bloom = bloom;
        }

        void add(Matrix4f m, float a0, float a1, float a2, float a3, float b0, float b1, float b2, float b3, float c0, float c1, float c2, float c3) {
            if ((count + 1) * STRIDE > data.length) {
                data = java.util.Arrays.copyOf(data, data.length * 2);
            }
            int o = count++ * STRIDE;
            m.get(data, o);
            data[o + 16] = a0;
            data[o + 17] = a1;
            data[o + 18] = a2;
            data[o + 19] = a3;
            data[o + 20] = b0;
            data[o + 21] = b1;
            data[o + 22] = b2;
            data[o + 23] = b3;
            data[o + 24] = c0;
            data[o + 25] = c1;
            data[o + 26] = c2;
            data[o + 27] = c3;
        }

        void add(Matrix4f m, float a0, float a1, float a2, float a3, float b0, float b1, float b2, float b3) {
            add(m, a0, a1, a2, a3, b0, b1, b2, b3, 0, 0, 0, 0);
        }

        void add(Matrix4f m, float a0, float a1, float a2, float a3) {
            add(m, a0, a1, a2, a3, 0, 0, 0, 0, 0, 0, 0, 0);
        }
    }

    private GgGl() {
    }

    static void register(RegisterShadersEvent event) {
        for (String name : SHADERS) {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "souls_gg_" + name),
                        DefaultVertexFormat.POSITION), s -> SHADER.put(name, s));
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("Could not load Gilgamesh's shader {}", name, e);
            }
        }
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "souls_gg_lamps"),
                    DefaultVertexFormat.POSITION), s -> lamps = s);
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Could not load Gilgamesh's lamps shader", e);
        }
    }

    // ---------- the meshes ----------

    static boolean ready() {
        if (broken) {
            return false;
        }
        if (!loaded) {
            loaded = true;
            GLCapabilities caps = GL.getCapabilities();
            if (!caps.OpenGL33 && !caps.GL_ARB_instanced_arrays) {
                broken = true;
                return false;
            }
            if (loading == null) {
                loading = CompletableFuture.supplyAsync(GgGl::load, net.minecraft.Util.backgroundExecutor());
            }
            broken = !loading.join();
        }
        return !broken;
    }

    // Read on another thread, then a mesh at a time to the graphics card (Warm).
    public static void warm() {
        if (loaded || broken || loading != null) {
            return;
        }
        loading = CompletableFuture.supplyAsync(GgGl::load, net.minecraft.Util.backgroundExecutor());
        Warm.add(() -> {
            if (!loading.isDone()) {
                return false;
            }
            if (ready()) {
                for (Mesh m : MESHES.values()) {
                    Warm.add(() -> {
                        upload(m);
                        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
                        return true;
                    });
                }
                Warm.add(() -> {
                    atlas();
                    return true;
                });
            }
            return true;
        });
    }

    private static boolean load() {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "fx/gg/malhas.bin"));
                DataInputStream d = new DataInputStream(Pacote.stream(in))) {
            int n = d.readInt();
            for (int i = 0; i < n; i++) {
                Mesh m = read(d);
                MESHES.put(m.name, m);
            }
            breakHull();
            // the weapons seen from afar (two crossed planes) and a strip, for the streaks and the lightning
            MESHES.put("cruz", planes("cruz", 2));
            MESHES.put("tira", planes("tira", 1));
            return true;
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Could not load Gilgamesh's meshes", e);
            return false;
        }
    }

    private static Mesh read(DataInputStream d) throws java.io.IOException {
        Mesh m = new Mesh();
        byte[] name = new byte[d.readUnsignedByte()];
        d.readFully(name);
        m.name = new String(name, java.nio.charset.StandardCharsets.US_ASCII);
        m.length = d.readFloat();
        m.y0 = d.readFloat();
        for (int i = 0; i < 3; i++) {
            m.lo[i] = d.readFloat();
        }
        m.size = d.readFloat();
        d.readFloat();
        m.verts = d.readInt();
        m.indices = d.readInt();
        int bytes = d.readInt();
        m.uv = d.readByte() != 0;
        // one column of bytes after the other (it packs better): place 6, normal 3, color 4, smooth normal 3, uv 4
        m.data = new byte[m.verts * (m.uv ? 20 : 16)];
        d.readFully(m.data);
        byte[] ix = new byte[bytes];
        d.readFully(ix);
        m.index = new int[m.indices];
        int at = 0, last = 0;
        for (int i = 0; i < m.indices; i++) {
            int v = 0, shift = 0, b;
            do {
                b = ix[at++];
                v |= (b & 127) << shift;
                shift += 7;
            } while ((b & 128) != 0);
            last += (v & 1) == 0 ? v >>> 1 : -(v >>> 1) - 1;
            m.index[i] = last;
        }
        return m;
    }

    // The Vimana's hull in four pieces, for when it breaks: cut across in a torn line, triangle by triangle.
    private static void breakHull() {
        Mesh h = MESHES.get("hull");
        if (h == null) {
            return;
        }
        int[][] ix = new int[4][h.indices];
        int[] n = new int[4];
        float[] cut = {-1.9f, .9f, 3.4f};
        for (int i = 0; i + 2 < h.indices; i += 3) {
            double x = 0, z = 0;
            for (int k = 0; k < 3; k++) {
                x += place(h, h.index[i + k], 0) / 3;
                z += place(h, h.index[i + k], 2) / 3;
            }
            double j = z + Math.sin(x * 9) * .16 + Math.sin(x * 23 + 1) * .09;
            int c = 0;
            while (c < 3 && j > cut[c]) {
                c++;
            }
            for (int k = 0; k < 3; k++) {
                ix[c][n[c]++] = h.index[i + k];
            }
        }
        for (int c = 0; c < 4; c++) {
            Mesh m = new Mesh();
            m.name = "chunk" + c;
            m.of = h;
            m.verts = h.verts;
            m.indices = n[c];
            m.index = java.util.Arrays.copyOf(ix[c], n[c]);
            MESHES.put(m.name, m);
        }
    }

    // n planes over each other: x from -1 to 1, y from 0 to 1, z which one it is.
    private static Mesh planes(String name, int n) {
        Mesh m = new Mesh();
        m.name = name;
        m.verts = 4 * n;
        m.indices = 6 * n;
        m.lo = new float[] {-1, 0, 0};
        m.size = 2;
        m.data = new byte[m.verts * 16];
        m.index = new int[m.indices];
        for (int i = 0; i < m.verts; i++) {
            int[] at = {i % 4 == 1 || i % 4 == 2 ? 65535 : 0, i % 4 > 1 ? 32768 : 0, i / 4 * 32768};
            for (int k = 0; k < 3; k++) {
                m.data[k * 2 * m.verts + i] = (byte) at[k];
                m.data[(k * 2 + 1) * m.verts + i] = (byte) (at[k] >> 8);
            }
        }
        for (int i = 0; i < n; i++) {
            int[] q = {0, 1, 2, 0, 2, 3};
            for (int k = 0; k < q.length; k++) {
                m.index[i * 6 + k] = i * 4 + q[k];
            }
        }
        return m;
    }

    private static int atlas;

    // The pictures of the 20 weapons, with their smaller copies: afar they would sparkle, and the glow round them is one.
    private static int atlas() {
        if (atlas == 0) {
            atlas = -1;
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "fx/gg/armas.png"));
                    com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read(in)) {
                int id = com.mojang.blaze3d.platform.TextureUtil.generateTextureId();
                com.mojang.blaze3d.platform.TextureUtil.prepareImage(id, 5, image.getWidth(), image.getHeight());
                image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), true, true, true, false);
                GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
                atlas = id;
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("Could not load Gilgamesh's weapons' pictures", e);
            }
        }
        return atlas;
    }

    private static float place(Mesh m, int i, int axis) {
        int n = m.verts;
        return m.lo[axis] + ((m.data[axis * 2 * n + i] & 255) | (m.data[(axis * 2 + 1) * n + i] & 255) << 8) / 65535f * m.size;
    }

    static Mesh mesh(String name) {
        return MESHES.get(name);
    }

    static float length(String name) {
        Mesh m = MESHES.get(name);
        return m == null ? 1 : m.length;
    }

    // A mesh goes to the graphics card the first time something uses it.
    private static void upload(Mesh m) {
        if (m.vbo != 0) {
            return;
        }
        if (m.of != null) {
            upload(m.of);
            m.vbo = m.of.vbo;
            IntBuffer own = MemoryUtil.memAllocInt(m.indices);
            own.put(m.index).flip();
            m.ibo = GL15.glGenBuffers();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, m.ibo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, own, GL15.GL_STATIC_DRAW);
            MemoryUtil.memFree(own);
            m.index = null;
            return;
        }
        int n = m.verts;
        ByteBuffer b = MemoryUtil.memAlloc(n * VERTEX);
        IntBuffer ix = MemoryUtil.memAllocInt(m.indices);
        try {
            byte[] d = m.data;
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < 3; k++) {
                    b.putFloat(m.lo[k] + ((d[(k * 2) * n + i] & 255) | (d[(k * 2 + 1) * n + i] & 255) << 8) / 65535f * m.size);
                }
                b.put(d[6 * n + i]).put(d[7 * n + i]).put(d[8 * n + i]).put((byte) 0);
                b.put(d[9 * n + i]).put(d[10 * n + i]).put(d[11 * n + i]).put(d[12 * n + i]);
                b.put(d[13 * n + i]).put(d[14 * n + i]).put(d[15 * n + i]).put((byte) 0);
                for (int k = 0; k < 2; k++) {
                    b.putFloat(m.uv ? ((d[(16 + k * 2) * n + i] & 255) | (d[(17 + k * 2) * n + i] & 255) << 8) / 65535f * 8 - 4 : 0);
                }
            }
            b.flip();
            ix.put(m.index).flip();
            m.vbo = GL15.glGenBuffers();
            m.ibo = GL15.glGenBuffers();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, m.vbo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b, GL15.GL_STATIC_DRAW);
            // not as ELEMENT_ARRAY: that would change the indices of whatever vertex array the game left bound
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, m.ibo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, ix, GL15.GL_STATIC_DRAW);
        } finally {
            MemoryUtil.memFree(b);
            MemoryUtil.memFree(ix);
        }
        m.data = null;
        m.index = null;
    }

    // ---------- the batches ----------

    // The batch of one shader with one mesh. order: the lower one is drawn first (among the ones that are light). bloom: how
    // much of it glows.
    static Batch batch(String shader, String mesh, int mode, int order, float bloom) {
        String key = shader + '|' + mesh;
        Batch b = BATCHES.get(key);
        if (b == null) {
            b = new Batch(shader, MESHES.get(mesh), mode, order, bloom);
            BATCHES.put(key, b);
            sorted = null;
        }
        return b;
    }

    private static List<Batch> sorted;

    static void begin() {
        for (Batch b : BATCHES.values()) {
            b.count = 0;
        }
    }

    static boolean any() {
        for (Batch b : BATCHES.values()) {
            if (b.count > 0) {
                return true;
            }
        }
        return false;
    }

    // Draws everything put in the batches. glow false: into the frame; true: into the bloom layer, only what glows.
    static void flush(float time, boolean glow, Matrix4f inverseProj) {
        if (!ready()) {
            return;
        }
        if (sorted == null) {
            sorted = new ArrayList<>(BATCHES.values());
            sorted.sort((x, y) -> x.mode != y.mode && (x.mode == SOLID || y.mode == SOLID) ? Integer.compare(x.mode, y.mode) : Integer.compare(x.order, y.order));
        }
        ShaderInstance used = null;
        try {
            RenderSystem.disableCull();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            for (Batch b : sorted) {
                ShaderInstance sh = SHADER.get(b.shader);
                if (b.count == 0 || b.mesh == null || sh == null || glow && b.bloom <= 0) {
                    continue;
                }
                state(b.mode);
                if (used != null && used != sh) {
                    used.clear();
                }
                used = sh;
                sh.safeGetUniform("GameT").set(time);
                sh.safeGetUniform("Bloom").set(glow ? b.bloom : 0f);
                if (b.shader.equals("luz") || b.shader.equals("vortex")) {
                    int depth = FxPost.sceneDepth();
                    sh.setSampler("DepthSampler", depth > 0 ? depth : Minecraft.getInstance().getMainRenderTarget().getColorTextureId());
                    sh.safeGetUniform("DepthOn").set(depth > 0 ? 1f : 0f);
                    sh.safeGetUniform("InverseProj").set(inverseProj);
                }
                if (b.shader.equals("arma")) {
                    if (atlas() < 0) {
                        continue;
                    }
                    sh.setSampler("Atlas", atlas());
                }
                sh.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(),
                        Minecraft.getInstance().getWindow());
                sh.apply();
                draw(b, sh.getId());
            }
        } catch (RuntimeException e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("Gilgamesh's effects failed to draw; they are off", e);
        } finally {
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
            if (used != null) {
                used.clear();
            }
            BufferUploader.invalidate();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    private static void state(int mode) {
        if (mode == SOLID) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            return;
        }
        if (mode == OVER) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }

    private static void draw(Batch b, int program) {
        upload(b.mesh);
        if (b.vao == 0 || b.program != program) {
            // the first time, or the shader was loaded again (F3+T)
            if (b.vao != 0) {
                GL30.glDeleteVertexArrays(b.vao);
            } else {
                b.instances = GL15.glGenBuffers();
            }
            setup(b, program);
            b.program = program;
        }
        int floats = b.count * STRIDE;
        if (b.upload == null || b.upload.capacity() < floats) {
            if (b.upload != null) {
                MemoryUtil.memFree(b.upload);
            }
            b.upload = MemoryUtil.memAllocFloat(Math.max(floats, b.data.length));
        }
        b.upload.clear();
        b.upload.put(b.data, 0, floats).flip();
        GL30.glBindVertexArray(b.vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, b.instances);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, (long) b.upload.capacity() * Float.BYTES, GL15.GL_STREAM_DRAW);
        GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER, 0, b.upload);
        GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, b.mesh.indices, GL11.GL_UNSIGNED_INT, 0L, b.count);
    }

    private static void setup(Batch b, int program) {
        b.vao = GL30.glGenVertexArrays();
        GL30.glBindVertexArray(b.vao);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, b.mesh.ibo);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, b.mesh.vbo);
        attribute(program, "Position", 3, GL11.GL_FLOAT, false, VERTEX, 0, false);
        attribute(program, "Normal", 3, GL11.GL_BYTE, true, VERTEX, 12, false);
        attribute(program, "Color", 4, GL11.GL_UNSIGNED_BYTE, true, VERTEX, 16, false);
        attribute(program, "Smooth", 3, GL11.GL_BYTE, true, VERTEX, 20, false);
        attribute(program, "UV0", 2, GL11.GL_FLOAT, false, VERTEX, 24, false);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, b.instances);
        String[] names = {"iM0", "iM1", "iM2", "iM3", "iA", "iB", "iC"};
        for (int i = 0; i < names.length; i++) {
            attribute(program, names[i], 4, GL11.GL_FLOAT, false, STRIDE * Float.BYTES, i * 4 * Float.BYTES, true);
        }
    }

    // A shader that doesn't use one of them simply has no place for it.
    private static void attribute(int program, String name, int size, int type, boolean normalized, int stride, long offset, boolean instance) {
        int at = GL20.glGetAttribLocation(program, name);
        if (at < 0) {
            return;
        }
        GL20.glEnableVertexAttribArray(at);
        GL20.glVertexAttribPointer(at, size, type, normalized, stride, offset);
        if (instance) {
            if (GL.getCapabilities().OpenGL33) {
                GL33.glVertexAttribDivisor(at, 1);
            } else {
                ARBInstancedArrays.glVertexAttribDivisorARB(at, 1);
            }
        }
    }
}
