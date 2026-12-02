// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ScreenEvent;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The title screen's community row (Stark, 2026-12-02, after playing DragonMineZ): Realms makes no sense for a mod, so
// its button gives way to two half buttons in the same row, "Discord" and "Apoiar" (support). The mod is free; the
// support link is only for whoever wants to help. Both open through vanilla's "open this link?" screen.
// A link left blank keeps that half out (with both blank, Realms stays where it was).
public final class SoulsTitleScreen {
    // Stark's links. Blank = no button.
    public static final String DISCORD_URL = "";
    public static final String SUPPORT_URL = "";

    private static final ResourceLocation DISCORD_ICON = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/title/discord.png");
    private static final ResourceLocation SUPPORT_ICON = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/title/apoio.png");

    private SoulsTitleScreen() {
    }

    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen title)) {
            return;
        }
        boolean discord = !DISCORD_URL.isBlank();
        boolean support = !SUPPORT_URL.isBlank();
        if (!discord && !support) {
            return;
        }
        AbstractWidget realms = null;
        for (GuiEventListener l : event.getListenersList()) {
            if (l instanceof AbstractWidget w && w.getMessage().getContents() instanceof TranslatableContents t
                    && "menu.online".equals(t.getKey())) {
                realms = w;
                break;
            }
        }
        if (realms == null) {
            // another mod already took the row (or the demo menu): nothing moves
            return;
        }
        int x = realms.getX(), y = realms.getY(), w = realms.getWidth(), h = realms.getHeight();
        event.removeListener(realms);
        if (discord && support) {
            int half = (w - 4) / 2;
            event.addListener(button("discord", DISCORD_ICON, DISCORD_URL, title, x, y, half, h));
            event.addListener(button("apoio", SUPPORT_ICON, SUPPORT_URL, title, x + w - half, y, half, h));
        } else if (discord) {
            event.addListener(button("discord", DISCORD_ICON, DISCORD_URL, title, x, y, w, h));
        } else {
            event.addListener(button("apoio", SUPPORT_ICON, SUPPORT_URL, title, x, y, w, h));
        }
    }

    private static Button button(String key, ResourceLocation icon, String url, TitleScreen title, int x, int y, int w, int h) {
        IconButton b = new IconButton(x, y, w, h, Component.translatable("menu.battlegroundsmod.title." + key), icon,
                press -> ConfirmLinkScreen.confirmLinkNow(title, url));
        b.setTooltip(Tooltip.create(Component.translatable("menu.battlegroundsmod.title." + key + ".dica")));
        return b;
    }

    // A vanilla button with a 12x12 pixel icon just left of its text, the pair centered.
    private static final class IconButton extends Button {
        private static final int ICON = 12;
        private static final int GAP = 4;
        private final ResourceLocation icon;

        IconButton(int x, int y, int w, int h, Component message, ResourceLocation icon, OnPress press) {
            super(x, y, w, h, message, press, DEFAULT_NARRATION);
            this.icon = icon;
        }

        @Override
        public void renderString(GuiGraphics g, Font font, int color) {
            int textW = font.width(getMessage());
            int total = ICON + GAP + textW;
            int left = getX() + (getWidth() - total) / 2;
            int iconY = getY() + (getHeight() - ICON) / 2;
            g.setColor(1.0F, 1.0F, 1.0F, this.alpha);
            g.blit(icon, left, iconY, 0, 0, ICON, ICON, ICON, ICON);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            int textX = left + ICON + GAP;
            g.drawString(font, getMessage(), textX, getY() + (getHeight() - 8) / 2, color);
        }
    }
}
