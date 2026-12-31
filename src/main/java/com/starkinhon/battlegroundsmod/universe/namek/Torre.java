// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.namek;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// The iron tower of the Vila da Chuva that falls on Namek and stays: the same leaning blocks for the one that falls in the cutscene
// (client) and for the real one (server). y 0 is the ground's first free block.
public final class Torre {
    public record Bloco(BlockPos pos, BlockState state) {
    }

    private static List<Bloco> blocos;

    private Torre() {
    }

    public static BlockPos base() {
        return new BlockPos(Ponto.TX, (int) Ponto.chao(Ponto.TX, Ponto.TZ), Ponto.TZ);
    }

    public static synchronized List<Bloco> blocos() {
        if (blocos != null) {
            return blocos;
        }
        List<Bloco> out = new ArrayList<>();
        double ax = .20, az = .16;                  // the lean, as a shear of whole blocks
        for (int y = -4; y <= 40; y++) {
            int ox = (int) Math.round(y * ax), oz = (int) Math.round(y * az);
            boolean anel = y == 13 || y == 25;
            int r = y < 13 ? 3 : y == 13 ? 4 : y < 25 ? 2 : y == 25 ? 3 : y < 33 ? 1 : 0;
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    boolean canto = Math.abs(x) == r && Math.abs(z) == r, borda = Math.abs(x) == r || Math.abs(z) == r;
                    if (canto && r > 2) {
                        continue;
                    }
                    BlockState s;
                    if (anel) {
                        s = Blocks.BROWN_TERRACOTTA.defaultBlockState();
                    } else if (y >= 33) {
                        s = Blocks.LIGHTNING_ROD.defaultBlockState();
                    } else if (borda && !canto && y > 1 && y % 4 == 2 && (x + z + y / 4) % 2 == 0) {
                        s = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
                    } else {
                        s = y < 13 || y > 25 ? ((x * 7 + y * 3 + z * 5) % 5 == 0 ? Blocks.CYAN_TERRACOTTA : Blocks.DEEPSLATE_TILES).defaultBlockState()
                                : ((x + y + z) % 4 == 0 ? Blocks.GRAY_CONCRETE : Blocks.POLISHED_DEEPSLATE).defaultBlockState();
                    }
                    out.add(new Bloco(new BlockPos(x + ox, y, z + oz), s));
                }
            }
            // the pipe up its side
            if (y >= -2 && y <= 20) {
                out.add(new Bloco(new BlockPos(4 + ox, y, 1 + oz), Blocks.BROWN_TERRACOTTA.defaultBlockState()));
            }
        }
        return blocos = List.copyOf(out);
    }
}
