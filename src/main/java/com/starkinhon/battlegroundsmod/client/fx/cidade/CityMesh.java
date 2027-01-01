// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import java.nio.FloatBuffer;

import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

// One mesh of the new Shibuya kept on the graphics card and drawn many times at once: the vertices go up once, and each frame only where
// each copy is. all: a mesh drawn once, with a second set of numbers per vertex that can change (which signs are on).
public final class CityMesh {
    private final String[] names, extra;
    private final int[] sizes, extraSizes;
    private final int stride, extraStride, mode;
    private float[] vertices;
    final int verts;
    private final boolean copies;
    public float[] data = new float[0];
    public int count;
    private boolean dirty = true;
    private int vao, vbo, ibo, prog;

    public CityMesh(int mode, float[] vertices, String[] names, int[] sizes, String[] extra, int[] extraSizes, boolean copies) {
        this.mode = mode;
        this.vertices = vertices;
        this.names = names;
        this.sizes = sizes;
        this.extra = extra;
        this.extraSizes = extraSizes;
        this.copies = copies;
        int a = 0, b = 0;
        for (int s : sizes) {
            a += s;
        }
        for (int s : extraSizes) {
            b += s;
        }
        stride = a;
        extraStride = b;
        verts = vertices.length / a;
    }

    public static boolean can() {
        var caps = GL.getCapabilities();
        return caps.OpenGL33 || caps.GL_ARB_instanced_arrays;
    }

    public void begin() {
        count = 0;
    }

    // Where the next copy's numbers go in data.
    public int next() {
        int at = count++ * extraStride;
        if (at + extraStride > data.length) {
            data = java.util.Arrays.copyOf(data, Math.max(extraStride * 16, data.length * 2));
        }
        return at;
    }

    public void changed() {
        dirty = true;
    }

    // The shader is on. first, n: the vertices drawn, for a mesh drawn once.
    public void draw(int program, int first, int n) {
        if (copies && count == 0 || verts == 0) {
            return;
        }
        if (vao == 0 || prog != program) {
            setup(program);
        }
        GL30.glBindVertexArray(vao);
        if (copies || dirty) {
            int floats = copies ? count * extraStride : data.length;
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, ibo);
            FloatBuffer b = MemoryUtil.memAllocFloat(floats);
            try {
                b.put(data, 0, floats).flip();
                GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b, copies ? GL15.GL_STREAM_DRAW : GL15.GL_DYNAMIC_DRAW);
            } finally {
                MemoryUtil.memFree(b);
            }
            dirty = false;
        }
        if (copies) {
            GL31.glDrawArraysInstanced(mode, 0, verts, count);
        } else {
            GL11.glDrawArrays(mode, first, n);
        }
    }

    private void setup(int program) {
        close();
        prog = program;
        vao = GL30.glGenVertexArrays();
        vbo = GL15.glGenBuffers();
        ibo = GL15.glGenBuffers();
        dirty = true;
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        FloatBuffer b = MemoryUtil.memAllocFloat(vertices.length);
        try {
            b.put(vertices).flip();
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b, GL15.GL_STATIC_DRAW);
        } finally {
            MemoryUtil.memFree(b);
        }
        attributes(names, sizes, stride, false);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, ibo);
        attributes(extra, extraSizes, extraStride, copies);
        GL30.glBindVertexArray(0);
    }

    private void attributes(String[] names, int[] sizes, int stride, boolean each) {
        long at = 0;
        for (int i = 0; i < names.length; i++) {
            int a = GL20.glGetAttribLocation(prog, names[i]);
            // (one the compiler found unused has no place)
            if (a >= 0) {
                GL20.glEnableVertexAttribArray(a);
                GL20.glVertexAttribPointer(a, sizes[i], GL11.GL_FLOAT, false, stride * Float.BYTES, at * Float.BYTES);
                if (each) {
                    if (GL.getCapabilities().OpenGL33) {
                        GL33.glVertexAttribDivisor(a, 1);
                    } else {
                        ARBInstancedArrays.glVertexAttribDivisorARB(a, 1);
                    }
                }
            }
            at += sizes[i];
        }
    }

    public void close() {
        if (vao != 0) {
            GL30.glDeleteVertexArrays(vao);
            GL15.glDeleteBuffers(vbo);
            GL15.glDeleteBuffers(ibo);
            vao = 0;
            dirty = true;
        }
    }
}
