// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

// Barba Negra's cracked-air plate: the preview's crackTex (forja/barba-negra-kit base.js) drawn the same way, once, into
// 4 textures (seeds 11 23 37 51): 14 rays that walk out of the middle in jagged steps (some with a branch), 4 broken
// rings joining neighbours, each line a white core, a light-blue glow and a faint outer one; a bright middle.
public final class BnCrackTex {
    private static final int N = 512;
    private static final int[] SEEDS = {11, 23, 37, 51};
    private static final ResourceLocation[] IDS = new ResourceLocation[SEEDS.length];
    // painted ahead of time on another thread (Warm), waiting to go to the graphics card
    private static final java.util.concurrent.atomic.AtomicReferenceArray<NativeImage> READY = new java.util.concurrent.atomic.AtomicReferenceArray<>(SEEDS.length);

    private BnCrackTex() {
    }

    public static ResourceLocation get(int i) {
        int k = Math.floorMod(i, SEEDS.length);
        if (IDS[k] == null) {
            NativeImage done = READY.getAndSet(k, null);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/bn_crack_" + k);
            DynamicTexture t = new DynamicTexture(done != null ? done : paint(SEEDS[k]));
            t.setFilter(true, false);
            Minecraft.getInstance().getTextureManager().register(id, t);
            IDS[k] = id;
        }
        return IDS[k];
    }

    // Paints them away from the render thread; each goes up in a frame of its own.
    static void warm() {
        for (int i = 0; i < SEEDS.length; i++) {
            int k = i;
            Warm.read(() -> {
                READY.set(k, paint(SEEDS[k]));
                Warm.later(() -> {
                    get(k);
                    NativeImage late = READY.getAndSet(k, null);
                    if (late != null) {
                        // it was needed before and painted again
                        late.close();
                    }
                    return true;
                });
            });
        }
    }

    private static NativeImage paint(int seed) {
        Random rnd = new Random(seed * 7919L);
        BufferedImage img = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double C = N / 2.0;
        int n = 14;
        List<List<double[]>> rays = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double a0 = (i + rr(rnd, -0.3, 0.3)) / n * Math.PI * 2, len = C * rr(rnd, 0.55, 0.97);
            List<double[]> pts = new ArrayList<>();
            pts.add(new double[] {C, C});
            double a = a0, r = 0;
            while (r < len) {
                r += rr(rnd, 14, 30);
                a += rr(rnd, -0.12, 0.12);
                pts.add(new double[] {C + Math.cos(a) * r, C + Math.sin(a) * r});
            }
            rays.add(pts);
            stroke(g, pts, 5.5 - 2.5 * (len / C));
            if (rnd.nextDouble() < 0.6) {
                int k = (int) Math.floor(rr(rnd, 2, pts.size() - 1));
                double[] p = pts.get(Math.min(k, pts.size() - 1));
                double b = a0 + rr(rnd, -0.7, 0.7);
                List<double[]> br = new ArrayList<>();
                br.add(p);
                double q = 0, bl = rr(rnd, 30, 80);
                while (q < bl) {
                    q += rr(rnd, 10, 20);
                    br.add(new double[] {p[0] + Math.cos(b) * q, p[1] + Math.sin(b) * q});
                }
                stroke(g, br, 2);
            }
        }
        for (int k = 0; k < 4; k++) {
            double rk = C * (0.13 + 0.2 * k);
            for (int i = 0; i < n; i++) {
                if (rnd.nextDouble() < 0.3) {
                    continue;
                }
                List<double[]> A = rays.get(i), B = rays.get((i + 1) % n);
                int ia = (int) Math.round(rk / 22), ib = ia;
                if (ia >= A.size() || ib >= B.size()) {
                    continue;
                }
                double[] pa = A.get(ia), pb = B.get(ib);
                double[] m = {(pa[0] + pb[0]) / 2 + rr(rnd, -8, 8), (pa[1] + pb[1]) / 2 + rr(rnd, -8, 8)};
                stroke(g, List.of(pa, m, pb), 2.6 - k * 0.4);
            }
        }
        g.setPaint(new RadialGradientPaint((float) C, (float) C, (float) (C * 0.16), new float[] {0f, 1f},
                new Color[] {new Color(240, 250, 255, 230), new Color(170, 225, 255, 0)}));
        g.fillRect(0, 0, N, N);
        g.dispose();
        NativeImage out = new NativeImage(N, N, false);
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                int argb = img.getRGB(x, y);
                int a = argb >>> 24, r = argb >> 16 & 255, gg = argb >> 8 & 255, b = argb & 255;
                out.setPixelRGBA(x, y, a << 24 | b << 16 | gg << 8 | r);
            }
        }
        return out;
    }

    // a white line with a light-blue glow round it (the preview's 3 passes)
    private static void stroke(Graphics2D g, List<double[]> pts, double w) {
        Path2D.Double path = new Path2D.Double();
        for (int i = 0; i < pts.size(); i++) {
            if (i == 0) {
                path.moveTo(pts.get(i)[0], pts.get(i)[1]);
            } else {
                path.lineTo(pts.get(i)[0], pts.get(i)[1]);
            }
        }
        Object[][] passes = {{w * 2.3, new Color(140, 210, 255, 64)}, {w * 1.6, new Color(165, 222, 255, 166)}, {w * 1.1, new Color(255, 255, 255, 255)}};
        for (Object[] p : passes) {
            g.setStroke(new BasicStroke((float) (double) (Double) p[0], BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor((Color) p[1]);
            g.draw(path);
        }
    }

    private static double rr(Random r, double a, double b) {
        return a + r.nextDouble() * (b - a);
    }
}
