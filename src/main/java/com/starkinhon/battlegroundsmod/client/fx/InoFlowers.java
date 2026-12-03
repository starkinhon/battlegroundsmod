// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.nio.FloatBuffer;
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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;

// Ino's Campo de Flores (InoFx.field), drawn in one go. A 4.5-block bed holds ~110 flowers of 7 to 11 lit pieces each
// (stem, leaf, 4 to 7 petals, the middle): ~950 pieces a bed, ~1900 with two beds. Through KiMesh each piece was its own
// draw, twice (back faces, then front faces), with ~50 uniforms set every time: ~3800 draws a frame just for the
// flowers (Stark 2026-12-03: 197 fps without them, 62 with). Here every piece of one mesh goes in a single instanced draw
// (each instance = its model matrix and its color), with the same unit mesh and the same shading as souls_ki kind 68
// (shaders/core/souls_ino_flower), so the bed looks exactly the same. Opaque and writing depth, culling off (what the back
// faces then front faces did). Without the shader or instancing it says no and InoFx queues the pieces on KiMesh as before.
public final class InoFlowers {
    // per instance: the model matrix (16, column by column) and the color (3)
    private static final int STRIDE = 19;
    private static final Part THIN = new Part(KiMesh.Mesh.THIN), FLASH = new Part(KiMesh.Mesh.FLASH);
    private static boolean broken;
    private static Boolean instancing;

    private static final class Part {
        final KiMesh.Mesh mesh;
        float[] data = new float[STRIDE * 256];
        int count;
        int vao, vbo, ibo, verts, prog;
        FloatBuffer upload;

        Part(KiMesh.Mesh mesh) {
            this.mesh = mesh;
        }

        void add(Matrix4f m, float[] col) {
            if ((count + 1) * STRIDE > data.length) {
                data = java.util.Arrays.copyOf(data, data.length * 2);
            }
            int o = count * STRIDE;
            m.get(data, o);
            data[o + 16] = col[0];
            data[o + 17] = col[1];
            data[o + 18] = col[2];
            count++;
        }
    }

    private InoFlowers() {
    }

    private static boolean ready() {
        if (broken || FxShaders.inoFlower == null || !KiMesh.ready()) {
            return false;
        }
        if (instancing == null) {
            GLCapabilities caps = GL.getCapabilities();
            instancing = caps.OpenGL33 || caps.GL_ARB_instanced_arrays;
        }
        return instancing;
    }

    // Takes one lit piece of a flower (a THIN stem or a FLASH leaf, petal or middle), or false: then KiMesh draws it.
    static boolean add(KiMesh.Mesh mesh, Matrix4f model, float[] col) {
        if (!ready()) {
            return false;
        }
        Part p = mesh == KiMesh.Mesh.THIN ? THIN : mesh == KiMesh.Mesh.FLASH ? FLASH : null;
        if (p == null) {
            return false;
        }
        p.add(model, col);
        return true;
    }

    static boolean pending() {
        return THIN.count > 0 || FLASH.count > 0;
    }

    static void endFrame() {
        THIN.count = 0;
        FLASH.count = 0;
    }

    // From KiMesh.flush(false), with its solid pieces (depth on, blend off).
    static void flush(Matrix4f view, Matrix4f proj) {
        if (!pending() || !ready()) {
            return;
        }
        ShaderInstance sh = FxShaders.inoFlower;
        try {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            sh.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, view, proj, Minecraft.getInstance().getWindow());
            sh.apply();
            int prog = sh.getId();
            draw(THIN, prog);
            draw(FLASH, prog);
        } catch (RuntimeException e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("Ino's batched flowers failed; they go back to one draw per piece", e);
        } finally {
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
            sh.clear();
            BufferUploader.invalidate();
            RenderSystem.enableCull();
        }
    }

    private static void draw(Part p, int prog) {
        if (p.count == 0) {
            return;
        }
        if (p.vao == 0 || p.prog != prog) {
            // first time, or the shader was reloaded (F3+T): its attributes may sit elsewhere now
            if (p.vao != 0) {
                GL30.glDeleteVertexArrays(p.vao);
                GL15.glDeleteBuffers(p.vbo);
                GL15.glDeleteBuffers(p.ibo);
                p.vao = 0;
            }
            setup(p, prog);
            p.prog = prog;
        }
        int floats = p.count * STRIDE;
        if (p.upload == null || p.upload.capacity() < floats) {
            if (p.upload != null) {
                MemoryUtil.memFree(p.upload);
            }
            p.upload = MemoryUtil.memAllocFloat(Math.max(floats, p.data.length));
        }
        p.upload.clear();
        p.upload.put(p.data, 0, floats).flip();
        GL30.glBindVertexArray(p.vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, p.ibo);
        // A fresh buffer every frame (orphaned), so the driver never waits on last frame's draw.
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, (long) p.upload.capacity() * Float.BYTES, GL15.GL_STREAM_DRAW);
        GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER, 0, p.upload);
        GL31.glDrawArraysInstanced(GL11.GL_TRIANGLES, 0, p.verts, p.count);
    }

    // The unit mesh (the very triangles of KiMesh's VertexBuffer) and the per-instance attributes, once.
    private static void setup(Part p, int prog) {
        float[] pos = KiMesh.positions(p.mesh);
        p.verts = pos.length / 3;
        p.vao = GL30.glGenVertexArrays();
        p.vbo = GL15.glGenBuffers();
        p.ibo = GL15.glGenBuffers();
        GL30.glBindVertexArray(p.vao);
        FloatBuffer fb = MemoryUtil.memAllocFloat(pos.length);
        try {
            fb.put(pos).flip();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, p.vbo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, fb, GL15.GL_STATIC_DRAW);
        } finally {
            MemoryUtil.memFree(fb);
        }
        int loc = GL20.glGetAttribLocation(prog, "Position");
        if (loc < 0) {
            throw new IllegalStateException("souls_ino_flower has no Position");
        }
        GL20.glEnableVertexAttribArray(loc);
        GL20.glVertexAttribPointer(loc, 3, GL11.GL_FLOAT, false, 12, 0L);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, p.ibo);
        String[] names = {"iM0", "iM1", "iM2", "iM3", "iCol"};
        for (int i = 0; i < names.length; i++) {
            int a = GL20.glGetAttribLocation(prog, names[i]);
            if (a < 0) {
                throw new IllegalStateException("souls_ino_flower has no " + names[i]);
            }
            GL20.glEnableVertexAttribArray(a);
            GL20.glVertexAttribPointer(a, i < 4 ? 4 : 3, GL11.GL_FLOAT, false, STRIDE * Float.BYTES, (long) i * 4 * Float.BYTES);
            divisor(a);
        }
        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    private static void divisor(int attrib) {
        if (GL.getCapabilities().OpenGL33) {
            GL33.glVertexAttribDivisor(attrib, 1);
        } else {
            ARBInstancedArrays.glVertexAttribDivisorARB(attrib, 1);
        }
    }
}
