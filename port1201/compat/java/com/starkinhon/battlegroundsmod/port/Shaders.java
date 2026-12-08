package com.starkinhon.battlegroundsmod.port;

import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.ShaderInstance;

// Port 1.20.1: ShaderInstance.setDefaultUniforms da 1.21 (o mesmo que o BufferUploader do 1.20.1 faz antes de desenhar).
public final class Shaders {
    private Shaders() {
    }

    public static void setDefaultUniforms(ShaderInstance sh, VertexFormat.Mode mode, Matrix4f view, Matrix4f proj, Window window) {
        for (int i = 0; i < 12; i++) {
            sh.setSampler("Sampler" + i, RenderSystem.getShaderTexture(i));
        }
        if (sh.MODEL_VIEW_MATRIX != null) {
            sh.MODEL_VIEW_MATRIX.set(view);
        }
        if (sh.PROJECTION_MATRIX != null) {
            sh.PROJECTION_MATRIX.set(proj);
        }
        if (sh.INVERSE_VIEW_ROTATION_MATRIX != null) {
            sh.INVERSE_VIEW_ROTATION_MATRIX.set(RenderSystem.getInverseViewRotationMatrix());
        }
        if (sh.COLOR_MODULATOR != null) {
            sh.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
        }
        if (sh.GLINT_ALPHA != null) {
            sh.GLINT_ALPHA.set(RenderSystem.getShaderGlintAlpha());
        }
        if (sh.FOG_START != null) {
            sh.FOG_START.set(RenderSystem.getShaderFogStart());
        }
        if (sh.FOG_END != null) {
            sh.FOG_END.set(RenderSystem.getShaderFogEnd());
        }
        if (sh.FOG_COLOR != null) {
            sh.FOG_COLOR.set(RenderSystem.getShaderFogColor());
        }
        if (sh.FOG_SHAPE != null) {
            sh.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
        }
        if (sh.TEXTURE_MATRIX != null) {
            sh.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
        }
        if (sh.GAME_TIME != null) {
            sh.GAME_TIME.set(RenderSystem.getShaderGameTime());
        }
        if (sh.SCREEN_SIZE != null) {
            sh.SCREEN_SIZE.set((float) window.getWidth(), (float) window.getHeight());
        }
        if (sh.LINE_WIDTH != null && (mode == VertexFormat.Mode.LINES || mode == VertexFormat.Mode.LINE_STRIP)) {
            sh.LINE_WIDTH.set(RenderSystem.getShaderLineWidth());
        }
        RenderSystem.setupShaderLights(sh);
    }
}
