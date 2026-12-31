// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.x1.BolsaArte;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

// Which inventory the player sees (Stark 2026-11-21, redone 2026-12-31 from the preview "Interface nova"): "Escuro" and
// "Claro" are the torn panel with the soul's field (x1/BolsaArte); "Minecraft" is vanilla's, and so is everybody's without a
// soul. Slot positions are vanilla's, so every mod that adds buttons or reads the menu keeps working. Anything that fails
// turns the whole thing off and the vanilla inventory comes back. The shades of a soul and the plates with cut corners that
// other parts of the interface use are here too.
public final class CrystalInventory {
    static final float NO_SOUL_HUE = 265f;

    private static boolean broken;
    // True while the soul inventory is the one on screen (set every frame by renderBg).
    private static boolean drawing;

    static final Map<String, Float> SOUL_HUES = new HashMap<>();

    private CrystalInventory() {
    }

    public static boolean active() {
        return drawing && !broken;
    }

    // The soul inventory is the one this player will see.
    public static boolean wanted() {
        Player player = Minecraft.getInstance().player;
        return !broken && FxConfig.inventoryStyle() != 2 && player != null && !soulOf(player).isEmpty();
    }

    // The player's soul id, or "" without one (Humano). No soul = Minecraft's own inventory and hotbar (Stark 2026-11-19).
    static String soulOf(Player player) {
        com.starkinhon.battlegroundsmod.power.PowerData data = player.getData(ModAttachments.POWER);
        return data.hasPower() ? data.power : "";
    }

    // Called from InventoryScreen.renderBg (mixin). Returns false to let vanilla draw its own background.
    public static boolean renderBg(GuiGraphics g, int left, int top, int mouseX, int mouseY, AbstractContainerMenu menu) {
        drawing = false;
        if (!wanted()) {
            return false;
        }
        try {
            BolsaArte.desenha(g, left, top, mouseX, mouseY, menu, Minecraft.getInstance().player, FxConfig.inventoryStyle() == 1);
            drawing = true;
            return true;
        } catch (Exception e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("Soul inventory failed, going back to the vanilla one", e);
            return false;
        }
    }

    // A slot of inner size s at (x, y): soul colored halo, dark edge, glass with a light top/left and a shaded bottom/right.
    static void slotFrame(GuiGraphics g, int x, int y, int s, int[] R, float hue, boolean light) {
        GuiBatch.run(g, () -> slotFrameNow(g, x, y, s, R, hue, light));
    }

    private static void slotFrameNow(GuiGraphics g, int x, int y, int s, int[] R, float hue, boolean light) {
        int glass = light ? mix(R[4], 0xA8A8A8, 0.55f) : mix(R[1], R[0], 0.45f);
        g.fill(x - 2, y - 2, x + s + 2, y + s + 2, argb(R[4], light ? 0.45f : 0.55f));
        g.fill(x - 1, y - 1, x + s + 1, y + s + 1, argb(light ? R[2] : R[0], 0.95f));
        g.fill(x, y, x + s, y + s, argb(glass, 0.94f));
        int edge = light ? 0xFFFFFFFF : R[4];
        g.fill(x, y, x + s, y + 1, argb(edge, 0.5f));
        g.fill(x, y, x + 1, y + s, argb(edge, 0.35f));
        g.fill(x, y + s - 1, x + s, y + s, 0x40000000);
        g.fill(x + s - 1, y, x + s, y + s, 0x40000000);
    }

    // Three diagonal stripes of light running over the lit frame pixels (packed y << 16 | x, relative to (ox, oy)).
    static void sweep(GuiGraphics g, int[] pixels, int ox, int oy, float t, int w, int h, int color) {
        GuiBatch.run(g, () -> sweepNow(g, pixels, ox, oy, t, w, h, color));
    }

    private static void sweepNow(GuiGraphics g, int[] pixels, int ox, int oy, float t, int w, int h, int color) {
        float pos = ((t * 70) % (w + h + 200)) - 100;
        for (int k = 0; k < 3; k++) {
            int c = argb(color, k == 1 ? 0.55f : 0.25f);
            float lo = pos + k * 5;
            float hi = lo + 5;
            for (int p : pixels) {
                int x = (short) (p & 0xFFFF);
                int y = p >> 16;
                int d = x + y;
                if (d >= lo && d < hi) {
                    g.fill(ox + x, oy + y, ox + x + 1, oy + y + 1, c);
                }
            }
        }
    }

    // Little stars blinking on the frame and the corner pieces.
    static void stars(GuiGraphics g, int[] pixels, int ox, int oy, float t, Random rnd, int[] R, boolean light, int count) {
        GuiBatch.run(g, () -> starsNow(g, pixels, ox, oy, t, rnd, R, light, count));
    }

    private static void starsNow(GuiGraphics g, int[] pixels, int ox, int oy, float t, Random rnd, int[] R, boolean light, int count) {
        if (pixels.length == 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            int p = pixels[rnd.nextInt(pixels.length)];
            float ph = rnd.nextFloat() * 6.28f;
            float sp = 0.6f + rnd.nextFloat() * 1.4f;
            boolean big = rnd.nextFloat() < 0.3f;
            double s = Math.sin(t * sp * 2 + ph);
            if (s < 0.2) {
                continue;
            }
            float a = (float) ((s - 0.2) / 0.8);
            int x = ox + (short) (p & 0xFFFF);
            int y = oy + (p >> 16);
            px(g, x, y, argb(light ? R[6] : 0xFFFFFFFF, a));
            int arms = big && a > 0.6f ? 2 : 1;
            int armColor = light ? R[3] : R[6];
            for (int k = 1; k <= arms; k++) {
                int c = argb(armColor, a * (k == 1 ? 0.9f : 0.5f));
                px(g, x + k, y, c);
                px(g, x - k, y, c);
                px(g, x, y + k, c);
                px(g, x, y - k, c);
            }
        }
    }

    // Motes rising in the area (ox, oy, w, h).
    static void motes(GuiGraphics g, int ox, int oy, int w, int h, float t, Random rnd, int color, int count) {
        GuiBatch.run(g, () -> motesNow(g, ox, oy, w, h, t, rnd, color, count));
    }

    private static void motesNow(GuiGraphics g, int ox, int oy, int w, int h, float t, Random rnd, int color, int count) {
        for (int i = 0; i < count; i++) {
            float mx = rnd.nextFloat() * w;
            float my = rnd.nextFloat() * h;
            float v = 0.08f + rnd.nextFloat() * 0.18f;
            float sw = rnd.nextFloat() * 6.28f;
            int size = rnd.nextFloat() < 0.25f ? 2 : 1;
            float y = (((my - t * v * 60) % h) + h) % h;
            float x = mx + (float) Math.sin(t + sw) * 3;
            float a = Math.min(1, y / h * 1.6f) * (0.5f + 0.5f * (float) Math.sin(t * 2 + sw)) * 0.9f;
            int ix = ox + Math.round(x);
            int iy = oy + Math.round(y);
            g.fill(ix, iy, ix + size, iy + size, argb(color, a));
        }
    }

    private static void px(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y, x + 1, y + 1, color);
    }

    // ---------------------------------------------------------------- style buttons

    public static List<StyleButton> makeButtons() {
        List<StyleButton> list = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            list.add(new StyleButton(i));
        }
        return list;
    }

    // Puts the row in the screen's top left corner (Stark 2026-11-21: on the right it ran into JEI's buttons), called every frame. Hidden without a soul: the
    // inventory is Minecraft's own then and the buttons would change nothing.
    public static void placeButtons(List<StyleButton> buttons, int screenWidth) {
        Player player = Minecraft.getInstance().player;
        boolean show = player != null && !soulOf(player).isEmpty();
        int x = 8;
        for (StyleButton button : buttons) {
            button.setPosition(x, 8);
            button.visible = show;
            x += button.getWidth() + 4;
        }
    }

    // "Escuro", "Claro", "Minecraft": the look of the survival inventory and hotbar, saved in the client config.
    public static final class StyleButton extends net.minecraft.client.gui.components.AbstractButton {
        final int style;

        StyleButton(int style) {
            super(0, 0, 50, 15, net.minecraft.network.chat.Component.translatable("gui.soulsbattlegrounds.inventory_style." + style));
            this.style = style;
            setWidth(Minecraft.getInstance().font.width(getMessage()) + 14);
        }

        @Override
        public void onPress() {
            FxConfig.setInventoryStyle(style);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            BolsaArte.botao(g, getMessage().getString(), getX(), getY(), getWidth(), FxConfig.inventoryStyle() == style, isHoveredOrFocused());
        }

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager sounds) {
            BolsaArte.toca("clica", -6);
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    // ---------------------------------------------------------------- building the plate

    // The soul's hue (purple with no soul), read once per soul from its icon.
    static float hueFor(String soul) {
        if (NEUTRAL_SOULS.contains(soul)) {
            return 220;
        }
        if (SoulColors.has(soul)) {
            return SoulColors.hue(soul);
        }
        return soul.isEmpty() ? NO_SOUL_HUE : SOUL_HUES.computeIfAbsent(soul, CrystalInventory::readHue);
    }

    static int[] toRelative(List<Integer> pixels, int dx, int dy) {
        int[] out = new int[pixels.size()];
        for (int i = 0; i < out.length; i++) {
            int p = pixels.get(i);
            int x = (p & 0xFFFF) - dx;
            int y = (p >> 16) - dy;
            out[i] = y << 16 | (x & 0xFFFF);
        }
        return out;
    }

    static NativeImage image(int[] buf, int w, int h) {
        NativeImage image = new NativeImage(w, h, true);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = buf[y * w + x];
                image.setPixelRGBA(x, y, c == 0 ? 0 : abgr(c));
            }
        }
        return image;
    }

    // Soft glow in steps, strongest in the middle of the picture.
    static NativeImage glow(int w, int h, int color, float strength) {
        NativeImage image = new NativeImage(w, h, true);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double dx = (x - w / 2.0) / (w * 0.5);
                double dy = (y - h / 2.0) / (h * 0.5);
                double a = Math.max(0, 1 - Math.hypot(dx, dy));
                a = Math.floor(a * a * 12) / 12 * strength;
                image.setPixelRGBA(x, y, a > 0 ? abgr(argb(color, (float) a)) : 0);
            }
        }
        return image;
    }

    // A plate with cut corners at (x0, y0) in a picture buf of width bw: outline, a lit top/left and shaded bottom/right
    // ring with a light stroke in the middle of the top, a banded gradient with a faint diagonal grain, and with ornate an
    // inner frame line plus L shaped corner pieces. Lit frame pixels go to lit, star spots to spots (packed y << 16 | x).
    static void plate(int[] buf, int bw, int x0, int y0, int w, int h, int cut, int[] R, float hue, boolean light, boolean ornate,
            List<Integer> lit, List<Integer> spots) {
        plate(buf, bw, x0, y0, w, h, cut, R, hue, light, ornate, lit, spots, true);
    }

    // Same; grain false leaves out the faint diagonal grain (the Sincronia toast, Stark 2026-12-03).
    static void plate(int[] buf, int bw, int x0, int y0, int w, int h, int cut, int[] R, float hue, boolean light, boolean ornate,
            List<Integer> lit, List<Integer> spots, boolean grain) {
        // Taken from the ramp (its darks lean in hue), so a yellow soul's plate is warm brown, not olive green.
        int top = light ? mix(R[6], 0xFFFFFF, 0.25f) : mix(R[1], R[2], 0.12f);
        int bot = light ? mix(R[5], R[6], 0.45f) : mix(R[0], R[1], 0.55f);
        int outline = light ? R[2] : R[0];
        int hi = light ? 0xFFFFFFFF : R[4];
        int lo = light ? R[4] : R[1];
        int inset = light ? mix(bot, R[4], 0.55f) : mix(top, R[3], 0.5f);
        int orn = light ? R[3] : R[5];
        List<Integer> frame = new ArrayList<>();
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                int corner = Math.min(i, w - 1 - i) + Math.min(j, h - 1 - j);
                if (corner < cut) {
                    continue;
                }
                int depth = Math.min(Math.min(i, j), Math.min(w - 1 - i, h - 1 - j));
                float band = (float) Math.floor(j / (float) h * 6) / 5f;
                int c = mix(top, bot, band);
                if (grain && (i - j + 999) % 7 == 0) {
                    c = mix(c, hi, light ? 0.18f : 0.05f);
                }
                if (depth == 0 || corner == cut) {
                    c = outline;
                } else if (depth == 1 || corner == cut + 1) {
                    boolean isLit = j == 1 || (j != h - 2 && (i == 1 || (i != w - 2 && j < h / 2)));
                    c = isLit ? hi : lo;
                    if (isLit) {
                        frame.add((y0 + j) << 16 | (x0 + i));
                    }
                    if (j == 1 && Math.abs(i - w / 2) < 16) {
                        c = light ? 0xFFFFFFFF : R[6];
                    }
                } else if (ornate && depth == 3 && corner > cut + 4) {
                    c = inset;
                    frame.add((y0 + j) << 16 | (x0 + i));
                }
                put(buf, bw, x0 + i, y0 + j, c);
            }
        }
        if (ornate) {
            int[][] corners = { { 0, 0, 1, 1 }, { w - 1, 0, -1, 1 }, { 0, h - 1, 1, -1 }, { w - 1, h - 1, -1, -1 } };
            for (int[] k : corners) {
                int cx = x0 + k[0];
                int cy = y0 + k[1];
                int dx = k[2];
                int dy = k[3];
                for (int n = 0; n < 9; n++) {
                    put(buf, bw, cx + dx * (3 + n), cy + dy * 3, orn);
                    put(buf, bw, cx + dx * 3, cy + dy * (3 + n), orn);
                    frame.add((cy + dy * 3) << 16 | (cx + dx * (3 + n)));
                }
                put(buf, bw, cx + dx * 4, cy + dy * 4, orn);
                put(buf, bw, cx + dx * 5, cy + dy * 5, orn);
                spots.add((cy + dy * 5) << 16 | (cx + dx * 5));
                spots.add((cy + dy * 3) << 16 | (cx + dx * 11));
                spots.add((cy + dy * 11) << 16 | (cx + dx * 3));
            }
        }
        for (int n = 0; n < frame.size(); n += 9) {
            spots.add(frame.get(n));
        }
        lit.addAll(frame);
    }

    private static void put(int[] buf, int bw, int x, int y, int c) {
        int bh = buf.length / bw;
        if (x >= 0 && y >= 0 && x < bw && y < bh) {
            buf[y * bw + x] = 0xFF000000 | c;
        }
    }

    // Blend of two colors, k = 0 gives a, 1 gives b.
    static int mix(int a, int b, float k) {
        int r = Math.round((a >> 16 & 0xFF) * (1 - k) + (b >> 16 & 0xFF) * k);
        int g = Math.round((a >> 8 & 0xFF) * (1 - k) + (b >> 8 & 0xFF) * k);
        int bl = Math.round((a & 0xFF) * (1 - k) + (b & 0xFF) * k);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    // ---------------------------------------------------------------- colors

    // The soul's hue, from the average of the saturated mid tone pixels of its item icon.
    static float readHue(String soul) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/item/soul_" + soul + ".png");
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(location); NativeImage image = NativeImage.read(in)) {
            long rs = 0;
            long gs = 0;
            long bs = 0;
            int n = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int abgr = image.getPixelRGBA(x, y);
                    if ((abgr >>> 24) < 200) {
                        continue;
                    }
                    int r = abgr & 0xFF;
                    int g = abgr >> 8 & 0xFF;
                    int b = abgr >> 16 & 0xFF;
                    float v = Math.max(r, Math.max(g, b)) / 255f;
                    if (v > 0.25f && v < 0.9f) {
                        rs += r;
                        gs += g;
                        bs += b;
                        n++;
                    }
                }
            }
            if (n > 0) {
                return hueOf(rs / (float) n, gs / (float) n, bs / (float) n);
            }
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.warn("Crystal inventory: could not read {}", location);
        }
        return NO_SOUL_HUE;
    }

    private static float hueOf(float r, float g, float b) {
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        if (max == min) {
            return NO_SOUL_HUE;
        }
        float d = max - min;
        float h;
        if (max == r) {
            h = (g - b) / d + (g < b ? 6 : 0);
        } else if (max == g) {
            h = (b - r) / d + 2;
        } else {
            h = (r - g) / d + 4;
        }
        return h * 60;
    }

    // Seven shades, darkest to lightest; darks lean toward blue/purple and lights toward yellow (pixel art hue shift).
    // The soul's shades. "inata" (Técnicas Inatas, no soul of its own) is light gray/white like its techniques panel,
    // not the purple fallback (Stark 2026-11-19).
    static int[] rampFor(String soul) {
        if (NEUTRAL_SOULS.contains(soul)) {
            float h = 220;
            return new int[] { hsl(h, 0.08f, 0.07f), hsl(h, 0.08f, 0.17f), hsl(h, 0.08f, 0.31f), hsl(h, 0.07f, 0.47f), hsl(h, 0.06f, 0.65f),
                    hsl(h, 0.05f, 0.81f), hsl(h, 0.04f, 0.94f) };
        }
        if (SoulColors.has(soul)) {
            return SoulColors.ramp(soul);
        }
        return ramp(hueFor(soul));
    }

    private static final java.util.Set<String> NEUTRAL_SOULS = java.util.Set.of("inata");

    static int[] ramp(float h) {
        float toward = (h > 200 && h < 300) ? 1 : -1;
        return new int[] { hsl(h + 14 * toward, 0.45f, 0.07f), hsl(h + 10 * toward, 0.5f, 0.16f), hsl(h + 6 * toward, 0.5f, 0.27f),
                hsl(h, 0.5f, 0.40f), hsl(h - 6 * toward, 0.55f, 0.56f), hsl(h - 12 * toward, 0.65f, 0.73f), hsl(h - 18 * toward, 0.7f, 0.89f) };
    }

    // HSL to opaque ARGB.
    static int hsl(float h, float s, float l) {
        h = ((h % 360) + 360) % 360;
        float a = s * Math.min(l, 1 - l);
        int r = Math.round(hslF(0, h, l, a) * 255);
        int g = Math.round(hslF(8, h, l, a) * 255);
        int b = Math.round(hslF(4, h, l, a) * 255);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static float hslF(int n, float h, float l, float a) {
        float k = (n + h / 30) % 12;
        return l - a * Math.max(-1, Math.min(Math.min(k - 3, 9 - k), 1));
    }

    static int argb(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255)));
        return a << 24 | (rgb & 0xFFFFFF);
    }

    static int abgr(int argb) {
        return (argb & 0xFF00FF00) | (argb >> 16 & 0xFF) | (argb & 0xFF) << 16;
    }

    static float r(int argb) {
        return (argb >> 16 & 0xFF) / 255f;
    }

    static float gr(int argb) {
        return (argb >> 8 & 0xFF) / 255f;
    }

    static float b(int argb) {
        return (argb & 0xFF) / 255f;
    }
}
