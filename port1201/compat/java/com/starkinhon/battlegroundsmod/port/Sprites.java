package com.starkinhon.battlegroundsmod.port;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

// Port 1.20.1: não há atlas de sprites de GUI (veio na 1.20.2). Os sprites vanilla que o mod usa saem das texturas
// antigas (icons.png, widgets.png, advancements); os do mod saem de textures/gui/sprites/<caminho>.png inteiros.
public final class Sprites {
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    private static final ResourceLocation ADV_WIDGETS = new ResourceLocation("textures/gui/advancements/widgets.png");
    private static final ResourceLocation ADV_TABS = new ResourceLocation("textures/gui/advancements/tabs.png");

    private Sprites() {
    }

    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h) {
        if (!id.getNamespace().equals("minecraft")) {
            g.blit(new ResourceLocation(id.getNamespace(), "textures/gui/sprites/" + id.getPath() + ".png"), x, y, w, h, 0, 0, w, h, w, h);
            return;
        }
        String p = id.getPath();
        switch (p) {
            case "hud/heart/container" -> g.blit(ICONS, x, y, 16, 0, w, h);
            case "hud/heart/full" -> g.blit(ICONS, x, y, 52, 0, w, h);
            case "hud/heart/half" -> g.blit(ICONS, x, y, 61, 0, w, h);
            case "hud/crosshair" -> g.blit(ICONS, x, y, 0, 0, w, h);
            case "container/slot" -> g.blit(INVENTORY, x, y, 7, 83, w, h);
            case "widget/button" -> g.blitNineSliced(WIDGETS, x, y, w, h, 3, 3, 200, 20, 0, 66);
            case "widget/button_highlighted" -> g.blitNineSliced(WIDGETS, x, y, w, h, 3, 3, 200, 20, 0, 86);
            case "advancements/box_obtained" -> g.blitNineSliced(ADV_WIDGETS, x, y, w, h, 10, 3, 200, 26, 0, 0);
            case "advancements/box_unobtained" -> g.blitNineSliced(ADV_WIDGETS, x, y, w, h, 10, 3, 200, 26, 0, 26);
            default -> {
                if (p.startsWith("advancements/") && p.contains("_frame_")) {
                    int u = p.contains("challenge") ? 26 : p.contains("goal") ? 52 : 0;
                    int v = 128 + (p.endsWith("_obtained") && !p.endsWith("unobtained") ? 0 : 26);
                    g.blit(ADV_WIDGETS, x, y, w, h, u, v, 26, 26, 256, 256);
                } else if (p.startsWith("advancements/tab_above_")) {
                    int u = p.contains("_middle") ? 28 : p.contains("_right") ? 56 : 0;
                    int v = p.endsWith("_selected") ? 32 : 0;
                    g.blit(ADV_TABS, x, y, w, h, u, v, 28, 32, 256, 256);
                }
            }
        }
    }
}
