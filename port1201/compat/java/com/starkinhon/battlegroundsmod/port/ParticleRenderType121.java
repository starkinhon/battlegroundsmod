package com.starkinhon.battlegroundsmod.port;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;

import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

// Port 1.20.1: na 1.21 o begin() do ParticleRenderType abre e devolve o buffer; no 1.20.1 recebe o buffer pra abrir
// e o end() desenha. O conversor renomeia o begin da 1.21 pra begin121 (que abre o buffer recebido).
public abstract class ParticleRenderType121 implements ParticleRenderType {
    public abstract BufferBuilder begin121(BufferBuilder builder, TextureManager textureManager);

    @Override
    public void begin(BufferBuilder builder, TextureManager textureManager) {
        begin121(builder, textureManager);
    }

    @Override
    public void end(Tesselator tesselator) {
        tesselator.end();
    }
}
