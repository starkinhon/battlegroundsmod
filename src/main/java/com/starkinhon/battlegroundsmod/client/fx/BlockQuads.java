// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

// What BlockRenderDispatcher.renderSingleBlock puts in the buffers, with the model's faces looked up once per block state
// instead of once per flying block and frame: thousands of blocks in the air asked for the same few models over and over
// (Stark 2026-12-27). Same vertices, same order, same light and normals; only the tint
// is the biome's.
public final class BlockQuads {
    // x, y, z, u, v of each vertex
    private static final int F = 5;

    private record Layer(RenderType type, float[] at, int[] light, float[] normal, boolean[] own, boolean[] tinted) {
    }

    private record Cooked(BakedModel model, Layer[] layers, boolean tint) {
    }

    private static final Map<BlockState, Cooked> CACHE = new IdentityHashMap<>();
    // the grass and the leaves take the colour of the biome one is in, not the game's colour for an item
    private static final BlockPos.MutableBlockPos ONDE = new BlockPos.MutableBlockPos();
    private static final Vector3f P = new Vector3f(), N = new Vector3f();

    private BlockQuads() {
    }

    // A block's faces for a mesh of its own (fx/ult/FimBlocos): x, y, z, u, v and the baked light of each vertex, and of each
    // face its normal and whether the biome tints it.
    public record Forma(float[] at, int[] light, float[] normal, boolean[] tinted) {
    }

    // null for what single() draws in some other way than solid or cut out.
    public static Forma forma(BlockRenderDispatcher blocks, BlockState state) {
        if (state.getRenderShape() != RenderShape.MODEL) {
            return null;
        }
        Cooked c = cooked(blocks, state);
        int faces = 0;
        for (Layer l : c.layers) {
            if (l.type != Sheets.solidBlockSheet() && l.type != Sheets.cutoutBlockSheet()) {
                return null;
            }
            faces += l.tinted.length;
        }
        float[] at = new float[faces * 4 * F], normal = new float[faces * 3];
        int[] light = new int[faces * 4];
        boolean[] tinted = new boolean[faces];
        int o = 0;
        for (Layer l : c.layers) {
            int n = l.tinted.length;
            System.arraycopy(l.at, 0, at, o * 4 * F, n * 4 * F);
            System.arraycopy(l.normal, 0, normal, o * 3, n * 3);
            System.arraycopy(l.light, 0, light, o * 4, n * 4);
            System.arraycopy(l.tinted, 0, tinted, o, n);
            o += n;
        }
        return new Forma(at, light, normal, tinted);
    }

    // The biome's colour where the camera is.
    public static int tint(BlockState state) {
        int i = Minecraft.getInstance().getBlockColors().getColor(state, Minecraft.getInstance().level, ONDE.set(Minecraft.getInstance().gameRenderer.getMainCamera().getBlockPosition()), 0);
        return 0xFF000000 | channel(i >> 16) << 16 | channel(i >> 8) << 8 | channel(i);
    }

    private static Cooked cooked(BlockRenderDispatcher blocks, BlockState state) {
        BakedModel model = blocks.getBlockModel(state);
        Cooked c = CACHE.get(state);
        if (c == null || c.model != model) {
            // (new models after a resource reload)
            c = cook(state, model);
            CACHE.put(state, c);
        }
        return c;
    }

    static void single(BlockRenderDispatcher blocks, BlockState state, PoseStack pose, MultiBufferSource source, int light) {
        if (state.getRenderShape() != RenderShape.MODEL) {
            blocks.renderSingleBlock(state, pose, source, light, OverlayTexture.NO_OVERLAY);
            return;
        }
        Cooked c = cooked(blocks, state);
        int tint = c.tint ? tint(state) : -1;
        int block = light & 0xFFFF, sky = light >> 16 & 0xFFFF;
        Matrix4f m = pose.last().pose();
        Matrix3f turn = pose.last().normal();
        for (Layer l : c.layers) {
            VertexConsumer out = source.getBuffer(l.type);
            for (int q = 0, v = 0, quads = l.tinted.length; q < quads; q++) {
                int color = l.tinted[q] ? tint : -1;
                if (l.own[q]) {
                    N.set(l.normal[q * 3], l.normal[q * 3 + 1], l.normal[q * 3 + 2]).mul(turn);
                } else {
                    pose.last().transformNormal(l.normal[q * 3], l.normal[q * 3 + 1], l.normal[q * 3 + 2], N);
                }
                for (int k = 0; k < 4; k++, v++) {
                    int i = v * F, baked = l.light[v];
                    m.transformPosition(l.at[i], l.at[i + 1], l.at[i + 2], P);
                    int lit = Math.max(block, baked & 0xFFFF) | Math.max(sky, baked >>> 16) << 16;
                    out.addVertex(P.x, P.y, P.z, color, l.at[i + 3], l.at[i + 4], OverlayTexture.NO_OVERLAY, lit, N.x, N.y, N.z);
                }
            }
        }
    }

    // the way there and back through floats, as the game does it
    private static int channel(int c) {
        return (int) (Mth.clamp((c & 0xFF) / 255.0F, 0.0F, 1.0F) * 255.0F);
    }

    private static Cooked cook(BlockState state, BakedModel model) {
        List<Layer> layers = new ArrayList<>();
        boolean tint = false;
        RandomSource random = RandomSource.create();
        for (RenderType type : model.getRenderTypes(state, RandomSource.create(42), ModelData.EMPTY)) {
            List<BakedQuad> quads = new ArrayList<>();
            for (Direction d : Direction.values()) {
                random.setSeed(42);
                quads.addAll(model.getQuads(state, d, random, ModelData.EMPTY, type));
            }
            random.setSeed(42);
            quads.addAll(model.getQuads(state, null, random, ModelData.EMPTY, type));
            int n = quads.size();
            float[] at = new float[n * 4 * F], normal = new float[n * 3];
            int[] light = new int[n * 4];
            boolean[] own = new boolean[n], tinted = new boolean[n];
            for (int q = 0; q < n; q++) {
                BakedQuad quad = quads.get(q);
                int[] raw = quad.getVertices();
                tinted[q] = quad.isTinted();
                tint |= tinted[q];
                // position 0..2, colour 3, uv 4..5, light 6, normal 7
                for (int k = 0; k < 4; k++) {
                    int o = (q * 4 + k) * F, r = k * 8;
                    at[o] = Float.intBitsToFloat(raw[r]);
                    at[o + 1] = Float.intBitsToFloat(raw[r + 1]);
                    at[o + 2] = Float.intBitsToFloat(raw[r + 2]);
                    at[o + 3] = Float.intBitsToFloat(raw[r + 4]);
                    at[o + 4] = Float.intBitsToFloat(raw[r + 5]);
                    light[q * 4 + k] = raw[r + 6];
                }
                int packed = raw[7];
                byte nx = (byte) packed, ny = (byte) (packed >> 8), nz = (byte) (packed >> 16);
                own[q] = nx != 0 || ny != 0 || nz != 0;
                Vec3i face = quad.getDirection().getNormal();
                normal[q * 3] = own[q] ? nx / 127f : face.getX();
                normal[q * 3 + 1] = own[q] ? ny / 127f : face.getY();
                normal[q * 3 + 2] = own[q] ? nz / 127f : face.getZ();
            }
            layers.add(new Layer(RenderTypeHelper.getEntityRenderType(type, false), at, light, normal, own, tinted));
        }
        return new Cooked(model, layers.toArray(new Layer[0]), tint);
    }
}
