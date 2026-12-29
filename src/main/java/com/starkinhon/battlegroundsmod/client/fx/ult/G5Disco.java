// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

// Somebody flattened by the Dawn Cymbal (dawn_cymbal.js pintura and fazDisco): their own skin pressed onto the two faces of
// a disc, a huge head in the middle with the arms open.
final class G5Disco extends G5Pecas.Peca {
    private static final int K = 6, LADO = 24 * K, NEGRO = 0xFF10070B, BRANCO = 0xFFFFFFFF, LINGUA = 0xFF6A50E2;
    private DynamicTexture frente, costas;

    G5Disco(G5Pecas p) {
        p.super("g5_disco", G5Pecas.forma("disco", G5Disco::malha), UltGl.SOLIDA, 0, false);
    }

    @Override
    boolean mostra() {
        return frente != null && super.mostra();
    }

    @Override
    void textura() {
        UltGl.texture("uA", frente.getId());
        UltGl.texture("uB", costas.getId());
    }

    @Override
    void livra() {
        if (frente != null) {
            frente.close();
            costas.close();
            frente = costas = null;
        }
    }

    void pinta(LivingEntity e) {
        livra();
        ResourceLocation t = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
        try (NativeImage pele = le(t)) {
            frente = new DynamicTexture(pintura(pele, true));
            costas = new DynamicTexture(pintura(pele, false));
        }
    }

    // the skin back from the card, or a plain one when it can't be read
    private static NativeImage le(ResourceLocation loc) {
        AbstractTexture t = Minecraft.getInstance().getTextureManager().getTexture(loc);
        RenderSystem.bindTexture(t.getId());
        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH), h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        NativeImage i = new NativeImage(Math.max(1, w), Math.max(1, h), false);
        if (w > 1 && h > 1) {
            i.downloadTexture(0, false);
        } else {
            i.fillRect(0, 0, 1, 1, 0xFF9AC0F0);
        }
        return i;
    }

    // ---------- the painting (the page's canvas, 24 x 24 squares of 6 pixels, turned over for the card) ----------

    // one block of the skin (in its 64 x 64 pixels) stretched over a rectangle; virado: 0 upright, 1 and -1 lying to a side
    private static void bloco(NativeImage de, NativeImage p, double sx, double sy, double sw, double sh, double x, double y, double w, double h, int virado) {
        int x0 = (int) Math.round(x * K), y0 = (int) Math.round(y * K), x1 = (int) Math.round((x + w) * K), y1 = (int) Math.round((y + h) * K);
        double e = de.getWidth() / 64.0;
        for (int j = Math.max(0, y0); j < Math.min(LADO, y1); j++) {
            for (int i = Math.max(0, x0); i < Math.min(LADO, x1); i++) {
                double u = (i + .5 - x0) / (x1 - x0), v = (j + .5 - y0) / (y1 - y0);
                double a = virado == 0 ? u : virado > 0 ? v : 1 - v, b = virado == 0 ? v : virado > 0 ? 1 - u : u;
                int px = (int) ((sx + a * sw) * e), py = (int) ((sy + b * sh) * e);
                if (py >= de.getHeight()) {
                    // an old skin with no left limbs of its own: the right ones
                    py -= (int) (32 * e);
                    px = (int) (((sx > 39 ? 44 : 4) + a * sw) * e);
                }
                int c = px < 0 || py < 0 || px >= de.getWidth() || py >= de.getHeight() ? 0 : de.getPixelRGBA(px, py);
                if ((c >>> 24) > 127) {
                    p.setPixelRGBA(i, LADO - 1 - j, c | 0xFF000000);
                }
            }
        }
    }

    private static void tinta(NativeImage p, double x, double y, double w, double h, int cor) {
        int x0 = (int) Math.round(x * K), y0 = (int) Math.round(y * K), x1 = (int) Math.round((x + w) * K), y1 = (int) Math.round((y + h) * K);
        for (int j = Math.max(0, y0); j < Math.min(LADO, y1); j++) {
            for (int i = Math.max(0, x0); i < Math.min(LADO, x1); i++) {
                p.setPixelRGBA(i, LADO - 1 - j, cor);
            }
        }
    }

    private static NativeImage pintura(NativeImage s, boolean f) {
        NativeImage p = new NativeImage(LADO, LADO, false);
        p.fillRect(0, 0, LADO, LADO, 0xFF404040);
        bloco(s, p, f ? 20 : 32, 20, 8, 12, 0, 0, 24, 24, 0);
        bloco(s, p, f ? 20 : 32, 20, 8, 12, 5, 12, 14, 7, 0);
        bloco(s, p, f ? 44 : 52, 20, 4, 12, -.5, 12.4, 6, 5, 1);
        bloco(s, p, f ? 36 : 44, 52, 4, 12, 18.5, 12.4, 6, 5, -1);
        bloco(s, p, f ? 4 : 12, 20, 4, 12, 4, 18, 8, 6, 0);
        bloco(s, p, f ? 20 : 28, 52, 4, 12, 12, 18, 8, 6, 0);
        bloco(s, p, f ? 0 : 16, 8, 8, 8, 1, 0, 5, 12, 0);
        bloco(s, p, f ? 16 : 0, 8, 8, 8, 18, 0, 5, 12, 0);
        bloco(s, p, f ? 8 : 24, 8, 8, 8, 4, 0, 16, 12.5, 0);
        bloco(s, p, f ? 40 : 56, 8, 8, 8, 4, 0, 16, 12.5, 0);
        if (f) {
            // out cold: crosses for eyes, a wobbly mouth, the tongue out
            for (double x : new double[] {7.6, 16.4}) {
                tinta(p, x - 2, 4.6, 4, 4, BRANCO);
                for (int i = -3; i <= 3; i++) {
                    tinta(p, x + i * .5 - .4, 6.6 + i * .5 - .4, .8, .8, NEGRO);
                    tinta(p, x + i * .5 - .4, 6.6 - i * .5 - .4, .8, .8, NEGRO);
                }
            }
            for (int i = 0; i < 12; i++) {
                tinta(p, 9 + i * .5, 10.3 + (i % 4 == 1 || i % 4 == 2 ? .5 : 0), .5, .7, NEGRO);
            }
            tinta(p, 13, 11, 1.8, 1.8, LINGUA);
        }
        return p;
    }

    // ---------- the disc ----------

    // the square of the painting pulled onto the circle without losing its corners
    private static float uv(double a, double b) {
        double q = 2 * Math.sqrt(2);
        return (float) (.5 + .492 * (.5 * Math.sqrt(Math.max(0, 2 + a * a - b * b + q * a)) - .5 * Math.sqrt(Math.max(0, 2 + a * a - b * b - q * a))));
    }

    private static Mesh malha() {
        int n = 72, a = 10, nv = 2 * (a + 1) * (n + 1), k = 0, q = 0;
        float[] p = new float[nv * 3], uv = new float[nv * 2], lado = new float[nv];
        int[] ix = new int[2 * a * n * 6];
        for (int s = 1; s >= -1; s -= 2) {
            int o = k;
            for (int j = 0; j <= a; j++) {
                for (int i = 0; i <= n; i++) {
                    double r = j / (double) a, g = i / (double) n * 6.2832, e = Math.max(0, r - .86) / .14, x = Math.cos(g) * r, y = Math.sin(g) * r;
                    p[k * 3] = (float) x;
                    p[k * 3 + 1] = (float) y;
                    p[k * 3 + 2] = (float) (s * .075 * Math.sqrt(1 - e * e * .96));
                    uv[k * 2] = uv(x, y);
                    uv[k * 2 + 1] = uv(y, x);
                    lado[k++] = s;
                }
            }
            for (int j = 0; j < a; j++) {
                for (int i = 0; i < n; i++) {
                    int z = o + j * (n + 1) + i;
                    for (int m : s > 0 ? new int[] {z, z + n + 1, z + 1, z + 1, z + n + 1, z + n + 2} : new int[] {z, z + 1, z + n + 1, z + 1, z + n + 2, z + n + 1}) {
                        ix[q++] = m;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(2, 2, uv).data(3, 1, lado);
    }
}
