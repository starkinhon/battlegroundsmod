// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;

// How a page of 640 x 360 units sits in the game's window, whatever its size and the size of the interface (Stark 2026-12-31).
// S = whole pixels per unit, which keeps the pixel art even. When a whole number leaves the page much smaller than the window
// (1280 x 700 gave half of it), the page is painted for a window a bit bigger, of w x h pixels, and Pincel shrinks it smoothly
// into the real one. k = units of the page in the game's own grid.
public record Janela(int S, int w, int h, float k) {
    // how much of the room a whole number may leave unused before the page is shrunk from the next one
    private static final float SOBRA = 1.12f;

    public static Janela pagina() {
        Window j = Minecraft.getInstance().getWindow();
        float f = Math.min(j.getWidth() / 620f, j.getHeight() / 336f);
        int s = (int) f;
        if (s > 0 && f / s < SOBRA) {
            return inteira(s);
        }
        f = Math.max(.1f, Math.min(j.getWidth() / 640f, j.getHeight() / 360f));
        s = Math.max(1, (int) Math.ceil(f - .001f));
        return new Janela(s, Math.round(j.getWidth() * s / f), Math.round(j.getHeight() * s / f), (float) (f / j.getGuiScale()));
    }

    // Painted straight on the window.
    public static Janela inteira(int s) {
        Window j = Minecraft.getInstance().getWindow();
        return new Janela(s, j.getWidth(), j.getHeight(), (float) (s / j.getGuiScale()));
    }

    // The mouse, in units from the corner of the window.
    public float mouseX() {
        Minecraft mc = Minecraft.getInstance();
        return (float) (mc.mouseHandler.xpos() * w / mc.getWindow().getScreenWidth() / S);
    }

    public float mouseY() {
        Minecraft mc = Minecraft.getInstance();
        return (float) (mc.mouseHandler.ypos() * h / mc.getWindow().getScreenHeight() / S);
    }
}
