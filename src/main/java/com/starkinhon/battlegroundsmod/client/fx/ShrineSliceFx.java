// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpenTimes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

// The pieces of the buildings the open Domain's first cut slides off (server: ShrineSlices). The server names the blocks
// a second before it takes them out: each piece is read and baked into a mesh of the real blocks meanwhile, a little every
// frame, then moves as in the preview (desce).
final class ShrineSliceFx {
    private static final RenderType[] LAYERS = {RenderType.solid(), RenderType.cutoutMipped(), RenderType.cutout()};
    // Nanoseconds of baking a frame, before the cut and once the pieces are due.
    private static final long CALM = 4_000_000, LATE = 14_000_000;
    // The cut faces were inside, in the dark: lit at least as much as this by the sky.
    private static final int SKY = 12;

    private static final class Piece implements BlockAndTintGetter {
        final ClientLevel level;
        final BlockPos min;
        final int sx, sy, sz, parent;
        final BlockState[] cells;
        final float[] move;
        final Vec3 middle;
        final VertexBuffer[] vbo = new VertexBuffer[3];
        ByteBufferBuilder[] bytes = new ByteBufferBuilder[3];
        BufferBuilder[] builders = new BufferBuilder[3];
        int next;
        boolean ready;

        Piece(ClientLevel level, ModPayloads.SukunaSlice p, Vec3 middle) {
            this.level = level;
            this.middle = middle;
            min = p.min();
            sx = p.sx();
            sy = p.sy();
            sz = p.sz();
            parent = p.parent();
            move = p.move();
            cells = new BlockState[sx * sy * sz];
            BitSet bits = BitSet.valueOf(p.bits());
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            for (int i = bits.nextSetBit(0); i >= 0 && i < cells.length; i = bits.nextSetBit(i + 1)) {
                BlockState s = level.getBlockState(cell(i, at));
                cells[i] = s.getRenderShape() == RenderShape.MODEL ? s : null;
            }
            for (int l = 0; l < 3; l++) {
                bytes[l] = new ByteBufferBuilder(1 << 18);
                builders[l] = new BufferBuilder(bytes[l], VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            }
        }

        private BlockPos cell(int i, BlockPos.MutableBlockPos at) {
            int column = i / sy;
            return at.set(min.getX() + column % sx, min.getY() + i % sy, min.getZ() + column / sx);
        }

        // Nothing of it can be seen.
        private boolean buried(int x, int y, int z) {
            return solid(x + 1, y, z) && solid(x - 1, y, z) && solid(x, y + 1, z) && solid(x, y - 1, z) && solid(x, y, z + 1) && solid(x, y, z - 1);
        }

        private boolean solid(int x, int y, int z) {
            BlockState s = at(x, y, z);
            return s != null && s.isSolidRender(this, BlockPos.ZERO);
        }

        private BlockState at(int x, int y, int z) {
            return x < 0 || y < 0 || z < 0 || x >= sx || y >= sy || z >= sz ? null : cells[(z * sx + x) * sy + y];
        }

        // Goes on baking until the time is up. True = done.
        boolean bake(long until) {
            BlockRenderDispatcher blocks = Minecraft.getInstance().getBlockRenderer();
            PoseStack pose = new PoseStack();
            RandomSource random = RandomSource.create();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (; next < cells.length; next++) {
                if ((next & 63) == 0 && System.nanoTime() > until) {
                    return false;
                }
                BlockState s = cells[next];
                if (s == null || buried(next / sy % sx, next % sy, next / sy / sx)) {
                    continue;
                }
                cell(next, p);
                RenderType type = ItemBlockRenderTypes.getChunkRenderType(s);
                int l = type == RenderType.solid() ? 0 : type == RenderType.cutoutMipped() ? 1 : 2;
                pose.pushPose();
                pose.translate(p.getX() - middle.x, p.getY() - middle.y, p.getZ() - middle.z);
                try {
                    blocks.renderBatched(s, p, this, pose, builders[l], true, random, ModelData.EMPTY, LAYERS[l]);
                } catch (RuntimeException e) {
                    // one odd block must not take the piece down
                }
                pose.popPose();
            }
            for (int l = 0; l < 3; l++) {
                MeshData data = builders[l].build();
                if (data != null) {
                    vbo[l] = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    vbo[l].bind();
                    vbo[l].upload(data);
                    VertexBuffer.unbind();
                }
            }
            done();
            ready = true;
            return true;
        }

        private void done() {
            for (int l = 0; l < 3; l++) {
                if (bytes[l] != null) {
                    bytes[l].close();
                    bytes[l] = null;
                    builders[l] = null;
                }
            }
        }

        void close() {
            done();
            for (int l = 0; l < 3; l++) {
                if (vbo[l] != null) {
                    vbo[l].close();
                    vbo[l] = null;
                }
            }
            ready = false;
        }

        // ---- the world it is baked in: only its own blocks, so the cut faces are drawn too ----

        @Override
        public float getShade(Direction direction, boolean shade) {
            return level.getShade(direction, shade);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos) {
            int light = level.getBrightness(layer, pos);
            return layer == LightLayer.SKY ? Math.max(light, SKY) : light;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return level.getBlockTint(pos, resolver);
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            BlockState s = at(pos.getX() - min.getX(), pos.getY() - min.getY(), pos.getZ() - min.getZ());
            return s == null ? Blocks.AIR.defaultBlockState() : s;
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return Fluids.EMPTY.defaultFluidState();
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
    }

    private final ShrineOpenScene.Open open;
    private final List<Piece> pieces = new ArrayList<>();

    ShrineSliceFx(ShrineOpenScene.Open open) {
        this.open = open;
    }

    void add(ModPayloads.SukunaSlice p) {
        ClientLevel level = Minecraft.getInstance().level;
        // (they come in order, and a piece's parent is known by its place in the list)
        if (level != null && p.index() == pieces.size() && p.move().length >= 15 && (long) p.sx() * p.sy() * p.sz() < 4_000_000) {
            pieces.add(new Piece(level, p, open.world(p.move()[4], p.move()[5], p.move()[6])));
        }
    }

    List<float[]> ownCuts() {
        List<float[]> out = new ArrayList<>();
        for (Piece p : pieces) {
            if (p.move[14] > 0) {
                out.add(p.move);
            }
        }
        return out;
    }

    // How far a piece has slid, added to d (his frame).
    private static void slide(float[] m, double t, double[] d) {
        double u = Math.max(0, t - ShrineOpenTimes.DESL - m[10]), k = u * u * (3.4 + 1.6 * u) * m[11], go = Math.min(k, 9);
        d[0] += m[7] * go;
        d[1] += m[8] * go - (k > 9 ? Math.min(k - 9, 60) * .9 : 0);
        d[2] += m[9] * go;
    }

    boolean draw(Vec3 cam, double t) {
        if (pieces.isEmpty()) {
            return false;
        }
        if (t > ShrineOpenTimes.BRANCO || open.closing()) {
            close();
            return false;
        }
        long until = System.nanoTime() + (t < ShrineOpenTimes.CORTE ? CALM : LATE);
        for (Piece p : pieces) {
            if (!p.ready && !p.bake(until)) {
                break;
            }
        }
        if (t < ShrineOpenTimes.CORTE) {
            return false;
        }
        Matrix4f base = new Matrix4f((float) open.left.x, 0, (float) open.left.z, 0, 0, 1, 0, 0, (float) open.front.x, 0, (float) open.front.z, 0, 0, 0, 0, 1);
        Matrix4f back = new Matrix4f(base).transpose();
        boolean drew = false;
        for (Piece p : pieces) {
            if (!p.ready) {
                continue;
            }
            double[] d = new double[3];
            slide(p.move, t, d);
            if (p.parent >= 0 && p.parent < pieces.size()) {
                slide(pieces.get(p.parent).move, t, d);
            }
            double turn = Math.max(0, Math.min(Math.max(0, t - ShrineOpenTimes.DESL - p.move[10]), 3) - .9);
            turn *= turn * .32;
            Vec3 at = p.middle.add(open.left.x * d[0] + open.front.x * d[2], d[1], open.left.z * d[0] + open.front.z * d[2]).subtract(cam);
            Matrix4f model = new Matrix4f().translation((float) at.x, (float) at.y, (float) at.z).mul(base)
                    .rotateXYZ((float) (p.move[12] * turn), 0, (float) (p.move[13] * turn)).mul(back);
            Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(model);
            for (int l = 0; l < 3; l++) {
                if (p.vbo[l] == null) {
                    continue;
                }
                LAYERS[l].setupRenderState();
                ShaderInstance shader = RenderSystem.getShader();
                if (shader != null) {
                    p.vbo[l].bind();
                    p.vbo[l].drawWithShader(view, RenderSystem.getProjectionMatrix(), shader);
                    VertexBuffer.unbind();
                    drew = true;
                }
                LAYERS[l].clearRenderState();
            }
        }
        return drew;
    }

    void close() {
        pieces.forEach(Piece::close);
        pieces.clear();
    }
}
