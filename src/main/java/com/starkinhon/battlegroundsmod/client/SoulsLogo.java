// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;

import java.io.InputStream;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import org.slf4j.Logger;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The mod's own title logo (Stark, 2026-12-02), in place of "MINECRAFT" + "JAVA EDITION" on the title screen and the
// credits. Drop assets/battlegroundsmod/textures/gui/title/souls_logo.png (any size; 1024x256 = 4:1 is the intended
// one, transparent background) and the menu draws it 256 GUI pixels wide, its height kept from the picture's
// proportion and capped at 64 so the buttons below never get covered. No file: vanilla's logo stays.
// The size is read once per resource reload (F3+T picks up a new file).
public final class SoulsLogo {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/title/souls_logo.png");
    private static final int WIDTH = 256;
    private static final int MAX_HEIGHT = 64;

    private static boolean read;
    private static int texW;
    private static int texH;

    private SoulsLogo() {
    }

    // true when our logo was drawn (vanilla's is skipped)
    public static boolean render(GuiGraphics g, int screenWidth, float alpha, int y) {
        if (!loaded()) {
            return false;
        }
        int w = WIDTH;
        int h = Math.round(WIDTH * (float) texH / texW);
        if (h > MAX_HEIGHT) {
            h = MAX_HEIGHT;
            w = Math.round(MAX_HEIGHT * (float) texW / texH);
        }
        // vanilla's logo + edition span y .. y+51; ours is centered on that same band
        int top = y + 25 - h / 2;
        g.setColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.enableBlend();
        g.blit(LOGO, screenWidth / 2 - w / 2, Math.max(2, top), w, h, 0.0F, 0.0F, texW, texH, texW, texH);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        return true;
    }

    // after a resource reload the size is read again
    public static void reset() {
        read = false;
    }

    private static boolean loaded() {
        Minecraft mc = Minecraft.getInstance();
        if (!read) {
            read = true;
            texW = 0;
            texH = 0;
            Optional<Resource> res = mc.getResourceManager().getResource(LOGO);
            if (res.isPresent()) {
                try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
                    texW = img.getWidth();
                    texH = img.getHeight();
                } catch (Exception e) {
                    LOGGER.warn("Logo do Souls: não consegui ler {}", LOGO, e);
                }
            }
        }
        return texW > 0 && texH > 0;
    }
}
