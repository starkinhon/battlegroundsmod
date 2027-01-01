// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

// A sword of the King of Heroes' treasury as big as a house, stuck aslant in the ground: its blade is a ramp one can run up. Block by block
// from where its point goes in (y 0: where a body stands), climbing to +x, turned by quarters.
public final class Arma {
    public static final int LONGE = 19;
    private static final Map<Integer, Map<BlockPos, BlockState>> PRONTAS = new java.util.concurrent.ConcurrentHashMap<>();

    private Arma() {
    }

    public static Map<BlockPos, BlockState> blocos(int giro) {
        return PRONTAS.computeIfAbsent(giro & 3, Arma::faz);
    }

    private static Map<BlockPos, BlockState> faz(int giro) {
        Map<BlockPos, BlockState> m = new LinkedHashMap<>();
        BlockState fio = Blocks.GOLD_BLOCK.defaultBlockState(), meio = Blocks.RAW_GOLD_BLOCK.defaultBlockState(), joia = Blocks.LAPIS_BLOCK.defaultBlockState(), guarda = Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                cabo = Blocks.STRIPPED_CRIMSON_HYPHAE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, (giro & 1) == 0 ? Direction.Axis.X : Direction.Axis.Z);
        for (int x = -3; x <= LONGE; x++) {
            int y = Math.floorDiv(x + 1, 4), w = x < 0 ? 1 : x < 13 ? 1 : x < 15 ? 4 : x < 18 ? 0 : 1;
            for (int z = -w; z <= w; z++) {
                BlockState b = x < 13 ? z == 0 && x > 0 ? meio : fio : x < 15 ? Math.abs(z) == 4 ? joia : z == 0 ? joia : x == 13 ? fio : guarda : x < 18 ? cabo : z == 0 ? joia : fio;
                poe(m, giro, x, y, z, b);
                // no gap under each step
                if (Math.floorMod(x + 1, 4) == 0 && x > -2) {
                    poe(m, giro, x, y - 1, z, b);
                }
            }
            if (x == 13 || x == 14) {
                for (int l = -1; l <= 1; l += 2) {
                    poe(m, giro, x, y + 1, 4 * l, guarda);
                }
            }
        }
        return m;
    }

    private static void poe(Map<BlockPos, BlockState> m, int giro, int x, int y, int z, BlockState b) {
        m.put(switch (giro & 3) {
            case 1 -> new BlockPos(-z, y, x);
            case 2 -> new BlockPos(-x, y, -z);
            case 3 -> new BlockPos(z, y, -x);
            default -> new BlockPos(x, y, z);
        }, b);
    }
}
