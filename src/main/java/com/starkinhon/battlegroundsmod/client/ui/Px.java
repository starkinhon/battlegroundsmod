// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.ui;

import com.mojang.blaze3d.platform.Window;
import com.starkinhon.battlegroundsmod.client.GuiDraw;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

// The pixel grid of the approved menu previews (Stark 2026-11-13, "Pode portar": the Livro dos Desafios, the mission
// journal on the map, the talk scene and the corner tracker). The preview draws on a grid of big square pixels: the screen
// is cut in S x S real pixels so that it is at least 460 x 262 of them, and every box, line, diamond and letter lands on
// that grid. Here the same: begin() scales the GUI so one unit is one of those pixels, and the helpers below are the
// preview's R, P, T, diamond, frame, smallFrame, hudVeil and button, so the screens are written with the same numbers as
// the preview (JOGO = PRÉVIA). Colors are 0xRRGGBB plus a separate alpha, like the preview's css(color, alpha).
public final class Px {
    public static final int WHITE = 0xFFFFFF, BLACK = 0x000000;

    public static GuiGraphics g;
    public static Font font;
    // real pixels per grid pixel, and the screen size in grid pixels
    public static int S = 2;
    public static int GW = 460, GH = 262;
    // mouse in grid pixels
    public static float mx = -1, my = -1;
    // seconds, for the small animations (bobbing pins, pulses)
    public static float time;
    private static float k = 1;
    private static int depth;

    private Px() {
    }

    // Starts drawing on the grid (call end() after). Mouse in GUI coordinates (or -1 for the HUD).
    public static void begin(GuiGraphics graphics, double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        int ww = window.getWidth(), wh = window.getHeight();
        double scale = window.getGuiScale();
        // One grid pixel = the player's GUI scale (Stark 2026-11-22: with "Tamanho da interface 3" the screens looked
        // like scale 3 in a window and like scale 4 in fullscreen, because S came only from the window size: 1920x1009
        // gave 3, 1920x1080 gave 4). Now S follows the GUI scale the player picked (auto included), and only drops when
        // that scale would leave less than the 460 x 262 grid the layouts need.
        int fit = Math.max(1, (int) Math.floor(Math.min(ww / 460f, wh / 262f)));
        S = Mth.clamp((int) Math.round(scale), 1, fit);
        // rounded up: the last grid pixel may run past the window, so nothing of the world shows on the right or bottom edge
        GW = (ww + S - 1) / S;
        GH = (wh + S - 1) / S;
        k = (float) (S / scale);
        g = graphics;
        font = minecraft.font;
        time = (Util.getMillis() % 10_000_000L) / 1000f;
        mx = mouseX < 0 ? -1 : (float) (mouseX * scale / S);
        my = mouseY < 0 ? -1 : (float) (mouseY * scale / S);
        graphics.pose().pushPose();
        graphics.pose().scale(k, k, 1);
        depth++;
    }

    public static void end() {
        if (depth > 0) {
            g.pose().popPose();
            depth--;
        }
    }

    // ---------------------------------------------------------------- colors

    public static int rgb(int r, int g, int b) {
        return (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(g, 0, 255) << 8) | Mth.clamp(b, 0, 255);
    }

    public static int mix(int a, int b, float t) {
        return GuiDraw.mix(a, b, t);
    }

    // ARGB from a color and an alpha 0..1.
    public static int c(int rgb, float a) {
        return (Math.round(Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    public static float clamp(float v, float a, float b) {
        return Math.max(a, Math.min(b, v));
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float smoother(float x) {
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    // ---------------------------------------------------------------- boxes

    // A filled box on the grid (rounded like the preview: both edges to the nearest pixel).
    public static void R(float x, float y, float w, float h, int argb) {
        int x0 = Math.round(x), y0 = Math.round(y), x1 = Math.round(x + w), y1 = Math.round(y + h);
        if (x1 <= x0 || y1 <= y0 || (argb >>> 24) == 0) {
            return;
        }
        g.fill(x0, y0, x1, y1, argb);
    }

    public static void R(float x, float y, float w, float h, int rgb, float a) {
        R(x, y, w, h, c(rgb, a));
    }

    // ---------------------------------------------------------------- text

    // The Minecraft font at the size of the preview's pixel font (px): its letters are kept on whole real pixels.
    public static float fontScale(float px) {
        int real = Math.max(1, Math.round(px / 10f * S));
        return real / (float) S;
    }

    private static Component comp(String text, boolean bold) {
        return bold ? Component.literal(text).withStyle(Style.EMPTY.withBold(true)) : Component.literal(text);
    }

    // Text: align -1 left, 0 center, 1 right; y is the top of the capitals. Returns the width.
    public static int T(String text, float x, float y, int rgb, float px, boolean bold, int align, boolean shadow, float a) {
        if (text == null || text.isEmpty() || a < 0.02f) {
            return 0;
        }
        float s = fontScale(px);
        Component c = comp(text, bold);
        int w = (int) Math.ceil(font.width(c) * s);
        float xx = Math.round(align == 0 ? x - w / 2f : align > 0 ? x - w : x);
        float yy = Math.round(y + px * 0.12f);
        if (shadow) {
            draw(c, xx + 1, yy + 1, mix(rgb, BLACK, 0.75f), a, s);
        }
        draw(c, xx, yy, rgb, a, s);
        return w;
    }

    private static void draw(Component c, float x, float y, int rgb, float a, float s) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1);
        g.drawString(font, c, 0, 0, c(rgb, Math.max(a, 0.02f)), false);
        g.pose().popPose();
    }

}
