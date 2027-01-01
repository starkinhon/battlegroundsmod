// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import java.util.function.Function;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

// How the remade mobs are drawn: the game's own entity shaders (so its lights and a shader pack's work on them), with a tint
// of ours in place of the game's red one: it also has the glow that warns of a blow.
final class MobTipos extends RenderType {
    private static DynamicTexture tinta;

    private static final OverlayStateShard TINTA = new OverlayStateShard(false) {
        @Override
        public void setupRenderState() {
            RenderSystem.setupOverlayColor(tinta().getId(), 16);
        }

        @Override
        public void clearRenderState() {
            RenderSystem.teardownOverlayColor();
        }
    };

    static final Function<ResourceLocation, RenderType> INTEIRO = Util.memoize(t -> create("soulsbattlegrounds_mob", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 65536, true, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
                    .setTextureState(new TextureStateShard(t, false, false))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(TINTA)
                    .createCompositeState(true)));
    // fading out
    static final Function<ResourceLocation, RenderType> SOME = Util.memoize(t -> create("soulsbattlegrounds_mob_some", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 65536, true, true, CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                    .setTextureState(new TextureStateShard(t, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(TINTA)
                    .createCompositeState(true)));

    private MobTipos(String nome, VertexFormat formato, VertexFormat.Mode modo, int tamanho, boolean quebra, boolean ordena, Runnable liga, Runnable desliga) {
        super(nome, formato, modo, tamanho, quebra, ordena, liga, desliga);
    }

    private static DynamicTexture tinta() {
        if (tinta == null) {
            NativeImage i = new NativeImage(16, 16, false);
            for (int v = 0; v < 16; v++) {
                for (int u = 0; u < 16; u++) {
                    // the alpha says how much of the body's own colour stays; (the picture is ABGR)
                    float k = v < 8 ? 0.35f : 0.46f * u / 15;
                    i.setPixelRGBA(u, v, Math.round((1 - k) * 255) << 24 | (v < 8 ? 0x0000FF : 0x1A40FF));
                }
            }
            tinta = new DynamicTexture(i);
        }
        return tinta;
    }

    static int overlay(boolean dor, float aviso) {
        return dor ? OverlayTexture.pack(0, 3) : OverlayTexture.pack(Math.round(Math.clamp(aviso, 0, 1) * 15), 12);
    }
}
