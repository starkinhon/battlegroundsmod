// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Real blocks of the place turned to rubber: the faces that can be seen of some blocks, as they are in the world, in one
// mesh whose every corner the move puts where it wants (the houses his arms pull, the ground lifted like a sheet). They carry
// the light of the place and are drawn before the scene repaints the world, so the moon falls on them as on the ground.
final class G5Blocos {
    final Peca peca;
    // each corner as it is in the world, in the scene's frame; and where it is now
    private final float[] era, pos, nor;
    private final int cantos;

    // tudo: every face, also the ones against another block (something torn out of its place)
    G5Blocos(G5Golpe g, Collection<BlockPos> quais, boolean tudo) {
        this(g, monta(g, quais, tudo));
    }

    private static Montagem monta(G5Golpe g, Collection<BlockPos> quais, boolean tudo) {
        ClientLevel level = Minecraft.getInstance().level;
        Montagem m = new Montagem(g);
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        RandomSource sorte = RandomSource.create();
        for (BlockPos p : quais) {
            BlockState s = level.getBlockState(p);
            if (s.isAir() || s.getRenderShape() != RenderShape.MODEL) {
                continue;
            }
            var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(s);
            long seed = s.getSeed(p);
            Vec3 desvio = s.getOffset(level, p);
            for (Direction d : Direction.values()) {
                q.setWithOffset(p, d);
                if (tudo || Block.shouldRenderFace(s, level, p, d, q)) {
                    sorte.setSeed(seed);
                    m.faces(level, s, p, luz(level, q), desvio, model.getQuads(s, d, sorte));
                }
            }
            sorte.setSeed(seed);
            m.faces(level, s, p, luz(level, p), desvio, model.getQuads(s, null, sorte));
        }
        return m;
    }

    // The light at a place; inside something solid, what falls on top of it (it is about to be out in the open).
    private static int luz(ClientLevel level, BlockPos p) {
        BlockPos.MutableBlockPos q = p.mutable();
        for (int i = 0; i < 4 && level.getBlockState(q).isSolidRender(level, q); i++) {
            q.move(Direction.UP);
        }
        return LevelRenderer.getLightColor(level, q);
    }

    // What is under some blocks, shown on top of them: the hole they leave when they are lifted.
    static G5Blocos buraco(G5Golpe g, Collection<BlockPos> quais) {
        ClientLevel level = Minecraft.getInstance().level;
        Montagem m = new Montagem(g);
        RandomSource sorte = RandomSource.create();
        for (BlockPos p : quais) {
            BlockState s = level.getBlockState(p.below());
            if (s.isAir() || s.getRenderShape() != RenderShape.MODEL || !s.isCollisionShapeFullBlock(level, p.below())) {
                s = Blocks.DIRT.defaultBlockState();
            }
            sorte.setSeed(s.getSeed(p));
            m.faces(level, s, p, luz(level, p), Vec3.ZERO, Minecraft.getInstance().getBlockRenderer().getBlockModel(s).getQuads(s, Direction.UP, sorte));
        }
        return new G5Blocos(g, m);
    }

    private G5Blocos(G5Golpe g, Montagem m) {
        cantos = m.n;
        era = Arrays.copyOf(m.pos, cantos * 3);
        pos = era.clone();
        nor = new float[cantos * 3];
        int[] ix = new int[cantos / 4 * 6];
        for (int i = 0, k = 0; i < cantos; i += 4) {
            for (int o : new int[] {0, 1, 2, 0, 2, 3}) {
                ix[k++] = i + o;
            }
        }
        Mesh mesh = new Mesh(ix).data(0, 3, pos).data(1, 3, nor).data(2, 2, Arrays.copyOf(m.uv, cantos * 2)).data(3, 2, Arrays.copyOf(m.luz, cantos * 2))
                .data(4, 4, Arrays.copyOf(m.cor, cantos * 4));
        peca = g.P.new Peca("g5_bloco", mesh, UltGl.SOLIDA, 1, true);
        peca.textura = TextureAtlas.LOCATION_BLOCKS;
        peca.mundo = true;
    }

    boolean vazio() {
        return cantos == 0;
    }

    // Puts every corner in its place and turns the faces with them.
    void molda(Consumer<V3> onde) {
        V3 p = new V3();
        for (int i = 0; i < cantos * 3; i += 3) {
            onde.accept(p.set(era[i], era[i + 1], era[i + 2]));
            pos[i] = (float) p.x;
            pos[i + 1] = (float) p.y;
            pos[i + 2] = (float) p.z;
        }
        V3 a = new V3(), b = new V3();
        for (int i = 0; i < cantos * 3; i += 12) {
            a.set(pos[i + 6] - pos[i], pos[i + 7] - pos[i + 1], pos[i + 8] - pos[i + 2]);
            b.set(pos[i + 9] - pos[i + 3], pos[i + 10] - pos[i + 4], pos[i + 11] - pos[i + 5]);
            a.cross(b).norm();
            for (int k = i; k < i + 12; k += 3) {
                nor[k] = (float) a.x;
                nor[k + 1] = (float) a.y;
                nor[k + 2] = (float) a.z;
            }
        }
        peca.mesh.change(0, cantos * 3);
        peca.mesh.change(1, cantos * 3);
        peca.visible = cantos > 0;
    }

    private static final class Montagem {
        private final G5Golpe g;
        private float[] pos = new float[1536], uv = new float[1024], luz = new float[1024], cor = new float[2048];
        private int n;

        Montagem(G5Golpe g) {
            this.g = g;
        }

        void faces(ClientLevel level, BlockState s, BlockPos p, int claro, Vec3 desvio, List<BakedQuad> quads) {
            for (BakedQuad quad : quads) {
                if ((n + 4) * 4 > cor.length) {
                    pos = Arrays.copyOf(pos, pos.length * 2);
                    uv = Arrays.copyOf(uv, uv.length * 2);
                    luz = Arrays.copyOf(luz, luz.length * 2);
                    cor = Arrays.copyOf(cor, cor.length * 2);
                }
                int c = quad.isTinted() ? Minecraft.getInstance().getBlockColors().getColor(s, level, p, quad.getTintIndex()) : -1;
                int[] d = quad.getVertices();
                int passo = d.length / 4;
                Direction f = quad.getDirection();
                for (int i = 0; i < 4; i++, n++) {
                    int o = i * passo;
                    // a hair off the real one, still there under it
                    V3 q = g.dentro(new Vec3(p.getX() + desvio.x + Float.intBitsToFloat(d[o]) + f.getStepX() * .012, p.getY() + desvio.y + Float.intBitsToFloat(d[o + 1]) + f.getStepY() * .012,
                            p.getZ() + desvio.z + Float.intBitsToFloat(d[o + 2]) + f.getStepZ() * .012));
                    pos[n * 3] = (float) q.x;
                    pos[n * 3 + 1] = (float) q.y;
                    pos[n * 3 + 2] = (float) q.z;
                    uv[n * 2] = Float.intBitsToFloat(d[o + 4]);
                    uv[n * 2 + 1] = Float.intBitsToFloat(d[o + 5]);
                    luz[n * 2] = ((claro & 0xFFFF) + 8) / 256f;
                    luz[n * 2 + 1] = ((claro >> 16 & 0xFFFF) + 8) / 256f;
                    cor[n * 4] = (c >> 16 & 255) / 255f;
                    cor[n * 4 + 1] = (c >> 8 & 255) / 255f;
                    cor[n * 4 + 2] = (c & 255) / 255f;
                    cor[n * 4 + 3] = 1;
                }
            }
        }
    }
}
