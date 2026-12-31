// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The ground that moves (Stark 2026-12-28, on the preview of Barba Negra: "o chão mexendo"): a copy of the skin of the real
// ground, block by block, that the wave lifts in one smooth hump, the way the preview bends its world. It is drawn into the
// finished world before the scene repaints it, so light, fissures and dust fall on it like on any other block. Only the ring
// the wave is passing under is kept, and it is read a few columns at a time.
final class Terra {
    // how thick a ring is, how far before the front it has to be ready and how far behind it still moves
    // what one frame may spend reading ahead of the wave
    private static final long FOLGA = 3_000_000;
    private static final int GROSSO = 4, ANTES = 13, DEPOIS = 21, POR_QUADRO = 1800, FUNDO = 26;

    private static final class Anel {
        int de;
        Mesh malha;
    }

    private final Vec3 ancora;
    private final Vector3f centro;
    private final int comeco, fim;
    private final List<Anel> aneis = new ArrayList<>();
    private int proximo;
    // only inside a fan (its way x z, the cosine of half of it), or null
    private float[] leque;
    // the ring being read: its columns and how many are done
    private int[] colunas;
    private int lidas;
    private float[] pos = new float[1 << 15], uv = new float[1 << 14], cor = new float[1 << 15], luz = new float[1 << 15];
    private int vert;
    private final RandomSource sorte = RandomSource.createThreadSafe();

    // centro: from the anchor. It moves what is between the two radii.
    Terra(Vec3 ancora, Vector3f centro, int comeco, int fim) {
        this.ancora = ancora;
        this.centro = new Vector3f(centro);
        this.comeco = comeco;
        this.fim = fim;
        proximo = comeco;
    }

    Terra leque(double x, double z, double meio) {
        leque = new float[] {(float) x, (float) z, (float) Math.cos(meio)};
        return this;
    }

    // Reads what is coming and drops what passed. frente: how far the wave is.
    void anda(float frente) {
        for (Iterator<Anel> it = aneis.iterator(); it.hasNext();) {
            Anel a = it.next();
            if (a.de + GROSSO < frente - DEPOIS) {
                if (a.malha != null) {
                    a.malha.free();
                }
                it.remove();
            }
        }
        ClientLevel level = Minecraft.getInstance().level;
        int resta = POR_QUADRO;
        long ate = System.nanoTime() + FOLGA;
        while (level != null && resta > 0 && proximo < fim && proximo < frente + ANTES) {
            if (proximo + GROSSO < frente - DEPOIS) {
                proximo += GROSSO;
                colunas = null;
                continue;
            }
            if (colunas == null) {
                colunas = anel(proximo);
                lidas = vert = 0;
            }
            while (lidas < colunas.length && resta > 0) {
                coluna(level, colunas[lidas], colunas[lidas + 1]);
                lidas += 2;
                // the wave is still far from this ring: the rest of it can wait for the next frame
                if ((--resta & 31) == 0 && proximo > frente + ANTES - GROSSO && System.nanoTime() > ate) {
                    return;
                }
            }
            if (lidas >= colunas.length) {
                Anel a = new Anel();
                a.de = proximo;
                a.malha = vert == 0 ? null : fecha();
                aneis.add(a);
                colunas = null;
                proximo += GROSSO;
            }
        }
    }

    private int[] anel(int de) {
        int ate = de + GROSSO, n = 0;
        double cx = ancora.x + centro.x, cz = ancora.z + centro.z;
        int[] out = new int[(int) (Math.PI * (ate + 2) * (ate + 2) * 2) + 64];
        for (int z = Mth.floor(cz - ate) - 1; z <= cz + ate; z++) {
            for (int x = Mth.floor(cx - ate) - 1; x <= cx + ate; x++) {
                double d = Math.hypot(x + .5 - cx, z + .5 - cz);
                if (d >= de && d < ate && (leque == null || (x + .5 - cx) * leque[0] + (z + .5 - cz) * leque[1] > leque[2] * d - 1)) {
                    if (n + 2 > out.length) {
                        out = Arrays.copyOf(out, out.length * 2);
                    }
                    out[n++] = x;
                    out[n++] = z;
                }
            }
        }
        return Arrays.copyOf(out, n);
    }

    // Every face of a column that can be seen, from the top of what stands on it down to its lowest neighbour.
    private void coluna(ClientLevel level, int x, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return;
        }
        int chao = ClientHeights.noLeaves(level, x, z), topo = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
        int baixo = chao - 1;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            baixo = Math.min(baixo, ClientHeights.noLeaves(level, x + d.getStepX(), z + d.getStepZ()));
        }
        baixo = Math.max(baixo, chao - 1 - FUNDO);
        topo = Math.min(topo, chao + FUNDO);
        // what was built stands on the ground: it goes when the front throws it
        int natural = natural(level, x, z, chao);
        baixo = Math.min(baixo, natural - 1);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        for (int y = topo; y >= baixo; y--) {
            BlockState s = level.getBlockState(p.set(x, y, z));
            if (s.isAir() || s.getRenderShape() != RenderShape.MODEL) {
                continue;
            }
            BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(s);
            Vec3 desvio = s.getOffset(level, p);
            long seed = s.getSeed(p);
            boolean solto = y >= natural;
            for (Direction d : Direction.values()) {
                q.setWithOffset(p, d);
                if (!Block.shouldRenderFace(s, level, p, d, q)) {
                    continue;
                }
                sorte.setSeed(seed);
                faces(level, s, p, LevelRenderer.getLightColor(level, level.getBlockState(q), q), desvio, model.getQuads(s, d, sorte), solto);
            }
            sorte.setSeed(seed);
            faces(level, s, p, LevelRenderer.getLightColor(level, s, p), desvio, model.getQuads(s, null, sorte), solto);
        }
    }

    private static int natural(ClientLevel level, int x, int z, int chao) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = chao - 1; y > chao - 1 - FUNDO; y--) {
            BlockState s = level.getBlockState(p.set(x, y, z));
            if (s.is(net.minecraft.tags.BlockTags.DIRT) || s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || s.is(net.minecraft.tags.BlockTags.SAND)
                    || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)
                    || s.is(net.minecraft.tags.BlockTags.TERRACOTTA) || s.is(net.minecraft.tags.BlockTags.SNOW) || s.is(net.minecraft.tags.BlockTags.ICE)) {
                return y + 1;
            }
        }
        return chao;
    }

    private void faces(ClientLevel level, BlockState s, BlockPos p, int packed, Vec3 desvio, List<BakedQuad> quads, boolean solto) {
        for (BakedQuad quad : quads) {
            int[] d = quad.getVertices();
            float r = 1, g = 1, b = 1;
            if (quad.isTinted()) {
                int c = Minecraft.getInstance().getBlockColors().getColor(s, level, p, quad.getTintIndex());
                r = (c >> 16 & 255) / 255f;
                g = (c >> 8 & 255) / 255f;
                b = (c & 255) / 255f;
            }
            float sombra = level.getShade(quad.getDirection(), quad.isShade());
            if ((vert + 4) * 4 > cor.length) {
                pos = Arrays.copyOf(pos, pos.length * 2);
                uv = Arrays.copyOf(uv, uv.length * 2);
                cor = Arrays.copyOf(cor, cor.length * 2);
                luz = Arrays.copyOf(luz, luz.length * 2);
            }
            int passo = d.length / 4;
            for (int i = 0; i < 4; i++, vert++) {
                int o = i * passo;
                pos[vert * 3] = (float) (p.getX() - ancora.x + desvio.x) + Float.intBitsToFloat(d[o]);
                pos[vert * 3 + 1] = (float) (p.getY() - ancora.y + desvio.y) + Float.intBitsToFloat(d[o + 1]);
                pos[vert * 3 + 2] = (float) (p.getZ() - ancora.z + desvio.z) + Float.intBitsToFloat(d[o + 2]);
                uv[vert * 2] = Float.intBitsToFloat(d[o + 4]);
                uv[vert * 2 + 1] = Float.intBitsToFloat(d[o + 5]);
                cor[vert * 4] = r * sombra;
                cor[vert * 4 + 1] = g * sombra;
                cor[vert * 4 + 2] = b * sombra;
                cor[vert * 4 + 3] = 1;
                luz[vert * 3] = ((packed & 0xFFFF) + 8) / 256f;
                luz[vert * 3 + 1] = ((packed >> 16 & 0xFFFF) + 8) / 256f;
                luz[vert * 3 + 2] = solto ? 1 : 0;
            }
        }
    }

    private Mesh fecha() {
        int[] ix = new int[vert / 4 * 6];
        for (int i = 0, o = 0; i < vert; i += 4) {
            ix[o++] = i;
            ix[o++] = i + 1;
            ix[o++] = i + 2;
            ix[o++] = i;
            ix[o++] = i + 2;
            ix[o++] = i + 3;
        }
        return new Mesh(ix).data(0, 3, Arrays.copyOf(pos, vert * 3)).data(2, 2, Arrays.copyOf(uv, vert * 2)).data(3, 4, Arrays.copyOf(cor, vert * 4))
                .data(4, 3, Arrays.copyOf(luz, vert * 3));
    }

    // Into the target that is bound now. altura: how high the wave is; largo: how wide; quebra: the front throws what stands there.
    void desenha(Vals v, float frente, float altura, float largo, boolean quebra) {
        if (Math.abs(altura) < .03f) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        UltGl.texture("uLuzes", RenderSystem.getShaderTexture(2));
        UltGl.texture("uAtlas", mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
        Vals own = new Vals().set("uOla", frente, altura, largo).set("uCentro", centro.x, quebra ? 1.5f : -1.0e6f, centro.z);
        if (leque != null) {
            own.set("uLeque", leque);
        }
        for (Anel a : aneis) {
            if (a.malha != null && a.de + GROSSO > frente - DEPOIS && a.de < frente + ANTES) {
                UltGl.mesh("terra", a.malha, 0, UltGl.SOLIDA, v, own);
            }
        }
    }

    void livra() {
        for (Anel a : aneis) {
            if (a.malha != null) {
                a.malha.free();
            }
        }
        aneis.clear();
    }
}
