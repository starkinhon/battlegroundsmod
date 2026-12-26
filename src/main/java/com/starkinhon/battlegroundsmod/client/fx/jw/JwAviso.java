// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ui.Canvas;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The System's red window, when an Extraction fails (Stark 2026-12-26: "quando falha, aparece um aviso na tela de falha, tal como no
// anime, vermelho"). It opens out of a line, writes itself, and goes in splinters.
public final class JwAviso {
    // in the screen's own pixels; the picture has PEN of its own in each, and room round it for the glow
    private static final int W = 214, H = 58, ROOM = 9, PEN = 4, NX = 15, NY = 8;
    private static final float OPEN = .26f, STAYS = 2.9f, BREAK = .7f;
    private static final String KEY = "gui.soulsbattlegrounds.jinwoo.aviso.";

    private static ResourceLocation picture;
    private static double since = -99;
    private static int left;

    private JwAviso() {
    }

    // left: how many tries there still are for that soul
    static void failed(int left) {
        JwAviso.left = left;
        since = JwFx.clock();
    }

    static void clear() {
        since = -99;
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        double T = JwFx.clock();
        float t = (float) (T - since);
        if (t < 0 || t > STAYS + BREAK || Minecraft.getInstance().options.hideGui) {
            return;
        }
        float open = Mth.clamp(t / OPEN, 0, 1), broke = Math.max(0, (t - STAYS) / BREAK);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(g.guiWidth() / 2f, Math.max(H / 2f + 14, g.guiHeight() * .235f), 0);
        float fit = Math.min(1, (g.guiWidth() - 8f) / W);
        pose.scale(fit * JwCapa.smooth(open / .4f), fit * Math.max(.012f, JwCapa.smooth((open - .25f) / .75f)), 1);
        g.flush();
        panel(pose.last().pose(), open, broke, T);
        if (broke < .12f && open >= 1) {
            Font f = Minecraft.getInstance().font;
            int a = Math.round(255 * (1 - broke / .12f)), n = (int) ((t - OPEN) * 70);
            String title = I18n.get(KEY + "titulo"), one = I18n.get(KEY + "falhou"), two = left > 0 ? I18n.get(KEY + "restam", left) : I18n.get(KEY + "perdeu");
            int w = f.width(title), x = 7 - w / 2;
            if (a > 8) {
                g.drawString(f, title, x, -19, a << 24 | 0xFFF2F2, true);
                box(g, x - 5, -23, w + 9, 15, a << 24 | 0xFF9C9C);
                box(g, x - 22, -23, 14, 15, a << 24 | 0xFF9C9C);
                g.drawString(f, "!", x - 16, -19, a << 24 | 0xFFB3A8, true);
                line(g, f, one, n, -1, a << 24 | 0xFFE4E4);
                line(g, f, two, n - one.length(), 11, a << 24 | 0xFFB3A8);
            }
        }
        pose.popPose();
    }

    private static void line(GuiGraphics g, Font f, String s, int n, int y, int color) {
        if (n > 0) {
            g.drawString(f, s.substring(0, Math.min(n, s.length())), -f.width(s) / 2, y, color, true);
        }
    }

    private static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    // One corner of the splinters' grid: the ones inside are a little out of line, so no two are alike.
    private static float[] corner(int i, int k) {
        return new float[] {(i + (i > 0 && i < NX ? (Canvas.hash(i * 3 + 1, k * 7, 5) - .5f) * .7f : 0)) / NX, (k + (k > 0 && k < NY ? (Canvas.hash(i * 5, k * 3 + 2, 5) - .5f) * .7f : 0)) / NY};
    }

    private static void panel(Matrix4f m, float open, float broke, double T) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, picture());
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < NX; i++) {
            for (int k = 0; k < NY; k++) {
                float[] p = corner(i, k), q = corner(i + 1, k), r = corner(i + 1, k + 1), s = corner(i, k + 1);
                boolean flip = Canvas.hash(i, k, 6) > .5f;
                splinter(b, m, p, q, flip ? r : s, Canvas.hash(i * 9, k * 11 + 4, 7), broke);
                splinter(b, m, flip ? p : q, r, s, Canvas.hash(i * 9 + 1, k * 11 + 4, 7), broke);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        // the flash as it opens and as it breaks
        float flash = open < 1 ? 1 - open : broke > 0 ? Math.max(0, 1 - broke / .35f) * .5f : 0;
        if (flash > 0) {
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
            int c = Math.round(255 * flash) << 24 | 0xFF5058;
            float w = W / 2f + ROOM, h = H / 2f + ROOM;
            float[][] v = {{-w, -h}, {w, -h}, {w, h}, {-w, -h}, {w, h}, {-w, h}};
            for (float[] o : v) {
                b.addVertex(m, o[0], o[1], 0).setUv(o[0] / w / 2 + .5f, o[1] / h / 2 + .5f).setColor(c);
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
            RenderSystem.defaultBlendFunc();
        }
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    private static void splinter(BufferBuilder b, Matrix4f m, float[] p, float[] q, float[] r, float seed, float broke) {
        float cx = (p[0] + q[0] + r[0]) / 3 - .5f, cy = (p[1] + q[1] + r[1]) / 3 - .5f, w = W + ROOM * 2, h = H + ROOM * 2;
        float k = broke <= 0 ? 0 : Mth.clamp(broke * (1.15f + seed * .5f) - .1f * Mth.sqrt(cx * cx + cy * cy), 0, 1.5f), turn = k * (3 + seed * 9);
        float a = 1 - JwCapa.smooth((k - .35f) / .7f), grow = 1 - .55f * k, thin = Math.abs(Mth.cos(turn));
        float c = Mth.cos(turn * (seed - .5f)), s = Mth.sin(turn * (seed - .5f)), far = k * (1.5f - .5f * k) * h * 1.1f;
        float dx = (cx * 1.7f + (seed - .5f) * .9f) * far, dy = (cy * 1.5f + (seed * 7 % 1 - .5f) * .9f) * far + k * k * h * 1.2f;
        for (float[] v : new float[][] {p, q, r}) {
            float x = (v[0] - .5f - cx) * w * grow * (k > 0 ? thin : 1), y = (v[1] - .5f - cy) * h * grow;
            b.addVertex(m, cx * w + x * c - y * s + dx, cy * h + x * s + y * c + dy, 0).setUv(v[0], v[1]).setColor(255, 255, 255, Math.round(255 * a));
        }
    }

    // How far inside the glass a point is: a box with two of its corners cut.
    private static float inside(float x, float y) {
        float cut = 9;
        float d = Math.min(Math.min(x, W - x), Math.min(y, H - y));
        return Math.min(d, Math.min((x + y - cut) * .7071f, (W - x + H - y - cut) * .7071f));
    }

    private static ResourceLocation picture() {
        if (picture == null) {
            Canvas c = new Canvas((W + ROOM * 2) * PEN, (H + ROOM * 2) * PEN);
            for (int j = 0; j < c.h; j++) {
                for (int i = 0; i < c.w; i++) {
                    float x = (i + .5f) / PEN - ROOM, y = (j + .5f) / PEN - ROOM, d = inside(x, y), v = Mth.clamp(y / H, 0, 1);
                    if (d < 0) {
                        c.P(i, j, 0xFF283C, .62f * (float) Math.pow(Math.max(0, 1 + d / ROOM), 2.4));
                        continue;
                    }
                    int glass = Math.round(Mth.lerp(v, 84, 26)) << 16 | Math.round(Mth.lerp(v, 8, 2)) << 8 | Math.round(Mth.lerp(v, 18, 8));
                    c.P(i, j, glass, .93f);
                    // light along the edge, faint slanted streaks, and lines as on a screen
                    c.P(i, j, 0xFF3A48, .5f * (float) Math.exp(-d / 3.2));
                    float streak = (x + y * .9f) % 46;
                    c.P(i, j, 0xFFB0B0, streak < 9 ? .045f : 0);
                    c.P(i, j, 0x000000, (j / 4 & 1) == 0 ? .10f : 0);
                    c.P(i, j, 0xFF9C9C, Mth.clamp(1.1f - Math.abs(d - .6f) * 1.6f, 0, 1));
                    c.P(i, j, 0xFF9C9C, .42f * Mth.clamp(1 - Math.abs(d - 3.2f) * 3, 0, 1));
                    // the two whole corners shine more
                    boolean corner = x > W - 17 && y < 1.6f || y < 17 && x > W - 1.6f || x < 17 && y > H - 1.6f || y > H - 17 && x < 1.6f;
                    c.P(i, j, 0xFFF4F4, corner ? 1 : 0);
                }
            }
            picture = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/jw_aviso");
            DynamicTexture tex = new DynamicTexture(c.image());
            tex.setFilter(true, false);
            Minecraft.getInstance().getTextureManager().register(picture, tex);
        }
        return picture;
    }
}
