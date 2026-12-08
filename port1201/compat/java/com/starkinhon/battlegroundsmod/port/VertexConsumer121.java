package com.starkinhon.battlegroundsmod.port;

import com.mojang.blaze3d.vertex.VertexConsumer;

// Port 1.20.1: base pras classes do mod que ERAM um VertexConsumer da 1.21 (recebem cada vértice inteiro num
// addVertex). Junta as chamadas do 1.20.1 (vertex/color/uv/.../endVertex, ou o vertex(...) de uma vez dos modelos)
// num addVertex(x, y, z, cor, u, v, overlay, luz, nx, ny, nz) só, e chama os setters da 1.21 que a classe sobrescreve.
public abstract class VertexConsumer121 implements VertexConsumer {
    private float x, y, z, u, v, nx, ny, nz;
    private int color = -1, overlay, light;
    private boolean started;

    // O vértice inteiro (padrão: repassa pros métodos da 1.21 que a subclasse sobrescreve).
    public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        addVertex(x, y, z);
        setColor(color);
        setUv(u, v);
        setOverlay(overlay);
        setLight(light);
        setNormal(nx, ny, nz);
    }

    public VertexConsumer addVertex(float x, float y, float z) {
        return this;
    }

    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this;
    }

    public VertexConsumer setColor(int argb) {
        return setColor(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    public VertexConsumer setOverlay(int overlay) {
        return setUv1(overlay & 0xFFFF, overlay >> 16 & 0xFFFF);
    }

    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    public VertexConsumer setLight(int light) {
        return setUv2(light & 0xFFFF, light >> 16 & 0xFFFF);
    }

    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }

    // --- 1.20.1

    @Override
    public void vertex(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx,
            float ny, float nz) {
        addVertex(x, y, z, ((int) (a * 255) & 255) << 24 | ((int) (r * 255) & 255) << 16 | ((int) (g * 255) & 255) << 8 | (int) (b * 255) & 255,
                u, v, overlay, light, nx, ny, nz);
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        this.x = (float) x;
        this.y = (float) y;
        this.z = (float) z;
        color = -1;
        started = true;
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        color = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255;
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        this.u = u;
        this.v = v;
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        overlay = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        light = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        nx = x;
        ny = y;
        nz = z;
        return this;
    }

    @Override
    public void endVertex() {
        if (started) {
            started = false;
            addVertex(x, y, z, color, u, v, overlay, light, nx, ny, nz);
        }
    }

    @Override
    public void defaultColor(int r, int g, int b, int a) {
    }

    @Override
    public void unsetDefaultColor() {
    }
}
