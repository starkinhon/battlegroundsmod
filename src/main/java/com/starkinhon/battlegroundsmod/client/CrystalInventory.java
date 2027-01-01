// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
}
