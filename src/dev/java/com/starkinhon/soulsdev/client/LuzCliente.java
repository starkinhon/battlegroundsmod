// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.phys.shapes.Shapes;

// /devc luz <raio>: a luz na tela confere com a do servidor? E o céu de cada pedaço do mapa (fontes de luz) confere com a conta feita
// bloco por bloco, e quanto custa fazer?
final class LuzCliente {
    private LuzCliente() {
    }

    static String confere(int raio) {
        Minecraft mc = Minecraft.getInstance();
        int cx = mc.player.chunkPosition().x, cz = mc.player.chunkPosition().z, r = mc.options.getEffectiveRenderDistance();
        int pedacos = 0, fontesErradas = 0;
        long gasto = 0;
        for (int volta = 0; volta < 3; volta++) {
            pedacos = 0;
            gasto = 0;
            for (int x = cx - r; x <= cx + r; x++) {
                for (int z = cz - r; z <= cz + r; z++) {
                    LevelChunk c = mc.level.getChunkSource().getChunk(x, z, false);
                    if (c == null) {
                        continue;
                    }
                    pedacos++;
                    ChunkSkyLightSources nova = new ChunkSkyLightSources(mc.level);
                    long t = System.nanoTime();
                    nova.fillFrom(c);
                    gasto += System.nanoTime() - t;
                    if (volta == 2) {
                        for (int i = 0; i < 256; i++) {
                            if (nova.getLowestSourceY(i & 15, i >> 4) != naMao(c, i & 15, i >> 4)) {
                                fontesErradas++;
                            }
                        }
                    }
                }
            }
        }
        String luz = "sem servidor aqui";
        if (mc.getSingleplayerServer() != null) {
            ServerLevel s = mc.getSingleplayerServer().getLevel(mc.level.dimension());
            BlockPos m = mc.player.blockPosition();
            int vistos = 0, erros = 0, escuros = 0;
            StringBuilder onde = new StringBuilder();
            for (BlockPos p : BlockPos.betweenClosed(m.offset(-raio, -raio, -raio), m.offset(raio, raio, raio))) {
                if (mc.level.isOutsideBuildHeight(p)) {
                    continue;
                }
                vistos++;
                if (s.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ()) <= p.getY()
                        && s.getBrightness(LightLayer.SKY, p) < 15 && escuros++ < 5) {
                    onde.append(" escuro@").append(p.toShortString()).append(" = ").append(s.getBrightness(LightLayer.SKY, p));
                }
                for (LightLayer q : LightLayer.values()) {
                    int a = mc.level.getBrightness(q, p), b = s.getBrightness(q, p);
                    if (a != b && erros++ < 5) {
                        onde.append(' ').append(q).append('@').append(p.toShortString()).append(" tela ").append(a).append(" servidor ").append(b);
                    }
                }
            }
            luz = vistos + " blocos, " + erros + " diferentes do servidor, " + escuros + " a ceu aberto sem luz do ceu" + onde;
        }
        return "[luz da tela] fontes: " + pedacos + " pedacos em " + gasto / 10_000 / 100.0 + " ms, " + fontesErradas + " colunas erradas | " + luz;
    }

    private static int naMao(LevelChunk c, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState cima = Blocks.AIR.defaultBlockState();
        for (int y = c.getMaxBuildHeight() - 1; y >= c.getMinBuildHeight(); y--) {
            BlockState b = c.getBlockState(p.set(x, y, z));
            if (b.getLightBlock(c, p) != 0 || Shapes.faceShapeOccludes(LightEngine.getOcclusionShape(c, p, cima, Direction.DOWN),
                    LightEngine.getOcclusionShape(c, p, b, Direction.UP))) {
                return y + 1;
            }
            cima = b;
        }
        return Integer.MIN_VALUE;
    }
}
