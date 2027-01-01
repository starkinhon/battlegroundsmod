// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import java.util.List;
import java.util.function.Function;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

// Real blocks cut out of the world (or built) that move as one piece: only the faces that show, once, in a buffer of its own.
final class NkMalha implements AutoCloseable {
    private static final Direction[] LADOS = Direction.values();
    private final VertexBuffer vb;
    // its middle, in the same coordinates as the blocks it was made of
    final double cx, cy, cz;

    private NkMalha(VertexBuffer vb, double cx, double cy, double cz) {
        this.vb = vb;
        this.cx = cx;
        this.cy = cy;
        this.cz = cz;
    }

    // state: the block at a place (null or air for none); light: its packed light.
    static NkMalha faz(List<BlockPos> blocos, Function<BlockPos, BlockState> state, Function<BlockPos, Integer> light, boolean noMeio) {
        double x0 = 1e9, y0 = 1e9, z0 = 1e9, x1 = -1e9, y1 = -1e9, z1 = -1e9;
        for (BlockPos p : blocos) {
            x0 = Math.min(x0, p.getX());
            y0 = Math.min(y0, p.getY());
            z0 = Math.min(z0, p.getZ());
            x1 = Math.max(x1, p.getX() + 1);
            y1 = Math.max(y1, p.getY() + 1);
            z1 = Math.max(z1, p.getZ() + 1);
        }
        double cx = noMeio ? (x0 + x1) / 2 : 0, cy = noMeio ? (y0 + y1) / 2 : 0, cz = noMeio ? (z0 + z1) / 2 : 0;
        BlockRenderDispatcher br = Minecraft.getInstance().getBlockRenderer();
        RandomSource rnd = RandomSource.create();
        PoseStack pose = new PoseStack();
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(1 << 20)) {
            BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
            for (BlockPos p : blocos) {
                BlockState s = state.apply(p);
                if (s == null || s.getRenderShape() != RenderShape.MODEL) {
                    continue;
                }
                BakedModel model = br.getBlockModel(s);
                pose.pushPose();
                pose.translate(p.getX() - cx, p.getY() - cy, p.getZ() - cz);
                for (int i = 0; i <= 6; i++) {
                    Direction d = i < 6 ? LADOS[i] : null;
                    BlockPos lado = d == null ? p : p.relative(d);
                    if (d != null) {
                        BlockState o = state.apply(lado);
                        if (o != null && (o.canOcclude() || o.is(s.getBlock()))) {
                            continue;
                        }
                    }
                    rnd.setSeed(42);
                    int l = -1;
                    for (BakedQuad quad : model.getQuads(s, d, rnd, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null)) {
                        if (l < 0) {
                            l = light.apply(lado);
                        }
                        b.putBulkData(pose.last(), quad, 1, 1, 1, 1, l, OverlayTexture.NO_OVERLAY);
                    }
                }
                pose.popPose();
            }
            MeshData mesh = b.build();
            if (mesh == null) {
                return null;
            }
            VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vb.bind();
            vb.upload(mesh);
            VertexBuffer.unbind();
            return new NkMalha(vb, cx, cy, cz);
        }
    }

    // A flat lake of lava, r blocks around its middle.
    static NkMalha lava(int r) {
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/lava_still"));
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(1 << 20)) {
            BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
            for (int x = -r; x < r; x++) {
                for (int z = -r; z < r; z++) {
                    if (Math.hypot(x + .5, z + .5) > r) {
                        continue;
                    }
                    for (int i = 0; i < 4; i++) {
                        int a = i == 1 || i == 2 ? 1 : 0, c = i > 1 ? 1 : 0;
                        b.addVertex(x + c, 0, z + a).setColor(255, 255, 255, 255).setUv(c == 0 ? sprite.getU0() : sprite.getU1(), a == 0 ? sprite.getV0() : sprite.getV1()).setOverlay(OverlayTexture.NO_OVERLAY)
                                .setLight(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                    }
                }
            }
            VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vb.bind();
            vb.upload(b.buildOrThrow());
            VertexBuffer.unbind();
            return new NkMalha(vb, 0, 0, 0);
        }
    }

    // mat: relative to the camera, on top of the level's own view.
    void desenha(Matrix4f mat) {
        RenderType tipo = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        tipo.setupRenderState();
        ShaderInstance shader = RenderSystem.getShader();
        if (shader != null) {
            vb.bind();
            vb.drawWithShader(new Matrix4f(RenderSystem.getModelViewMatrix()).mul(mat), RenderSystem.getProjectionMatrix(), shader);
            VertexBuffer.unbind();
        }
        tipo.clearRenderState();
    }

    @Override
    public void close() {
        vb.close();
    }
}
