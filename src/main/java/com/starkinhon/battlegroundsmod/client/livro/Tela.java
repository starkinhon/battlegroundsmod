// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

// A small picture of the Livro das Almas painted pixel by pixel.
final class Tela {
    final NativeImage px;
    final DynamicTexture tex;
    final ResourceLocation id;

    Tela(String nome, int w, int h) {
        px = new NativeImage(w, h, true);
        tex = new DynamicTexture(px);
        id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "livro_" + nome);
        Minecraft.getInstance().getTextureManager().register(id, tex);
    }

    void p(int x, int y, int rgb, int a) {
        px.setPixelRGBA(x, y, a << 24 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
    }

    void fecha() {
        Minecraft.getInstance().getTextureManager().release(id);
    }
}
