// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.ui;

import com.mojang.blaze3d.platform.NativeImage;

// A small picture painted pixel by pixel in memory (the web preview's R and P, with alpha blending), turned into a
// texture once and then drawn with one blit. Used for the paper, wood, plastic and folders of the
// universe themed screens, which would cost thousands of fills a frame if painted live.
public final class Canvas {
    public final int w, h;
    final int[] px;

    public Canvas(int w, int h) {
        this.w = w;
        this.h = h;
        this.px = new int[w * h];
    }

    public void P(float x, float y, int rgb, float a) {
        int i = Math.round(x), j = Math.round(y);
        if (i >= 0 && j >= 0 && i < w && j < h) {
            blend(i, j, rgb, a);
        }
    }

    private void blend(int i, int j, int rgb, float a) {
        if (a <= 0) {
            return;
        }
        a = Math.min(1, a);
        int k = j * w + i;
        int d = px[k];
        float da = (d >>> 24) / 255f;
        float oa = a + da * (1 - a);
        if (oa <= 0) {
            return;
        }
        int r = Math.round((((rgb >> 16) & 0xFF) * a + ((d >> 16) & 0xFF) * da * (1 - a)) / oa);
        int g = Math.round((((rgb >> 8) & 0xFF) * a + ((d >> 8) & 0xFF) * da * (1 - a)) / oa);
        int b = Math.round(((rgb & 0xFF) * a + (d & 0xFF) * da * (1 - a)) / oa);
        px[k] = Math.round(oa * 255) << 24 | r << 16 | g << 8 | b;
    }

    public NativeImage image() {
        NativeImage image = new NativeImage(w, h, true);
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                int c = px[j * w + i];
                // NativeImage wants ABGR
                image.setPixelRGBA(i, j, (c & 0xFF00FF00) | (c >> 16 & 0xFF) | (c & 0xFF) << 16);
            }
        }
        return image;
    }

    // ---------------------------------------------------------------- noise (same family as the preview)

    public static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 982451653;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }
}
