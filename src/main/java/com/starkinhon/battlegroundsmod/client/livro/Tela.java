// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

// A small picture of the Livro das Almas painted pixel by pixel.
public final class Tela {
    private static int vez;

    final NativeImage px;
    final DynamicTexture tex;
    public final ResourceLocation id;

    public Tela(String nome, int w, int h) {
        px = new NativeImage(w, h, true);
        tex = new DynamicTexture(px);
        id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, unico("livro_" + nome));
        Minecraft.getInstance().getTextureManager().register(id, tex);
    }

    // Two screens can be alive at once (one under the ink of the other): a name for each picture, or closing one takes the other's.
    public static String unico(String nome) {
        return nome + "_" + ++vez;
    }

    public void p(int x, int y, int rgb, int a) {
        px.setPixelRGBA(x, y, a << 24 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
    }

    public int cor(int x, int y) {
        int q = px.getPixelRGBA(x, y);
        return (q & 0xFF) << 16 | q & 0xFF00 | q >> 16 & 0xFF;
    }

    // Call outside of a Pincel's page, or after its solta().
    public void sobe() {
        tex.upload();
    }

    public void fecha() {
        Minecraft.getInstance().getTextureManager().release(id);
    }
}
