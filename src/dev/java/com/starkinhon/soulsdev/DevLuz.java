// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

// Confere a luz em volta depois de um golpe: /dev luz <raio> conta o ar cuja luz não fecha com a dos vizinhos (o céu aberto tem de
// ter 15; o resto, a maior dos vizinhos menos 1). Zero = a luz está como o jogo deixaria.
final class DevLuz {
    private DevLuz() {
    }

    static String confere(ServerLevel level, BlockPos meio, int raio) {
        int erros = 0, vistos = 0;
        StringBuilder onde = new StringBuilder();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        for (int x = meio.getX() - raio; x <= meio.getX() + raio; x++) {
            for (int z = meio.getZ() - raio; z <= meio.getZ() + raio; z++) {
                int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                for (int y = Math.max(level.getMinBuildHeight() + 1, meio.getY() - raio); y <= meio.getY() + raio; y++) {
                    if (!level.getBlockState(p.set(x, y, z)).isAir()) {
                        continue;
                    }
                    vistos++;
                    for (LightLayer qual : LightLayer.values()) {
                        int tem = level.getBrightness(qual, p), quer = qual == LightLayer.SKY && y >= topo ? 15 : 0;
                        for (Direction d : Direction.values()) {
                            q.setWithOffset(p, d);
                            BlockState s = level.getBlockState(q);
                            // (só vizinho sem forma: laje e escada barram a luz por lado)
                            if (s.isAir() || !s.canOcclude()) {
                                int dele = level.getBrightness(qual, q);
                                // (o céu cheio desce inteiro pelo que é transparente, como a barreira do teto das arenas)
                                quer = Math.max(quer, qual == LightLayer.SKY && d == Direction.UP && dele == 15 ? 15 : dele - 1);
                            }
                        }
                        if (tem != quer) {
                            erros++;
                            if (erros <= 5) {
                                onde.append(' ').append(qual).append('@').append(p.toShortString()).append(" tem ").append(tem).append(" quer ").append(quer);
                            }
                        }
                    }
                }
            }
        }
        return "[luz] " + vistos + " de ar, " + erros + " erros" + onde;
    }
}
