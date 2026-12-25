// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.nio.FloatBuffer;
import java.util.Arrays;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Terreno;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// How high the ground is round a place, as a picture for the shaders that paint on it (the cape, the domain): each block's
// roof, its ground, and whether there is a wall between them. The scene's origin is the middle of the block it was made at.
final class JwTopo {
    private static final int HALF = 100, SIDE = HALF * 2 + 1;
    final JwGl.Scene scene = new JwGl.Scene();
    private final float[] a = new float[SIDE * SIDE * 4];
    private final int radius;
    private int id, next;
    private boolean stale;

    JwTopo(ClientLevel level, Vec3 at, int radius) {
        scene.at(Mth.floor(at.x) + .5, at.y, Mth.floor(at.z) + .5, 0);
        Arrays.fill(a, -9999);
        this.radius = Math.min(HALF, radius);
        for (int x = -this.radius; x <= this.radius; x++) {
            row(level, x);
        }
    }

    // The ground is torn up while they fight on it: read again a few rows at a time.
    void refresh(ClientLevel level) {
        for (int i = 0; i < 3; i++) {
            row(level, next++);
            if (next > radius) {
                next = -radius;
                stale = true;
            }
        }
    }

    // The top of the block there, from the scene's own ground; not a number: outside, or a wall.
    float top(double wx, double wz) {
        int x = Mth.floor(wx - scene.x + .5), z = Mth.floor(wz - scene.z + .5);
        if (x * x + z * z > radius * radius) {
            return Float.NaN;
        }
        int o = ((x + HALF) * SIDE + z + HALF) * 4;
        return a[o] < -9000 || a[o + 2] > .5f ? Float.NaN : a[o];
    }

    private void row(ClientLevel level, int x) {
        double y = scene.y;
        int r = radius;
        {
            for (int z = -r; z <= r; z++) {
                if (x * x + z * z > r * r) {
                    continue;
                }
                double wx = scene.x + x, wz = scene.z + z, f = Terreno.floor(level, wx, y, wz);
                int o = ((x + HALF) * SIDE + z + HALF) * 4;
                boolean wall = Double.isNaN(f) && level.isLoaded(net.minecraft.core.BlockPos.containing(wx, y, wz));
                if (wall) {
                    double top = y;
                    for (int i = 1; i < 4 && Double.isNaN(f); i++) {
                        f = Terreno.floor(level, wx, y + i * 6, wz);
                        top = y + i * 6;
                    }
                    a[o] = (float) ((Double.isNaN(f) ? top : f) - y);
                    a[o + 1] = 0;
                    a[o + 2] = 1;
                } else if (!Double.isNaN(f)) {
                    a[o] = a[o + 1] = (float) (f - y);
                    a[o + 2] = 0;
                }
            }
        }
    }

    // As a shader's picture (JwGl takes a negative number for one that is already on the card).
    float texture() {
        if (id == 0 || stale) {
            stale = false;
            if (id == 0) {
                id = GL11.glGenTextures();
            }
            RenderSystem.bindTexture(id);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 0x812F);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 0x812F);
            FloatBuffer b = MemoryUtil.memAllocFloat(a.length);
            b.put(a).flip();
            GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
            GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
            GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
            GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, SIDE, SIDE, 0, GL11.GL_RGBA, GL11.GL_FLOAT, b);
            MemoryUtil.memFree(b);
        }
        return -id;
    }

    void free() {
        if (id != 0) {
            int gone = id;
            id = 0;
            RenderSystem.recordRenderCall(() -> RenderSystem.deleteTexture(gone));
        }
    }
}
