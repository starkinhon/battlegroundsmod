// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.world.ShibuyaCity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

// Where the real places of the chapters are, in one file: when a place is made anew, only its line here changes.
final class Lugares {
    private Lugares() {
    }

    private static BlockPos teste(String nome, int x, int z) {
        BlockPos c = com.starkinhon.battlegroundsmod.world.PalcoDeTeste.centro(nome);
        return c == null ? null : c.offset(x, 0, z);
    }

    // Each one's "luta" mark, where a body stands (tools/mundo/lugar/*.java).
    static BlockPos deserto() {
        return teste("deserto", 0, 53);
    }

    static BlockPos chuva() {
        return teste("chuva", 0, 0);
    }

    static BlockPos nevoa() {
        return teste("nevoa", 0, 0);
    }

    static BlockPos jogo() {
        return teste("jogo", 0, 0);
    }

    static BlockPos folha() {
        return teste("folha", 0, 0);
    }

    static BlockPos colonia() {
        return teste("colonia", 0, 0);
    }

    static BlockPos morte() {
        return teste("morte", 0, 0);
    }

    // The middle of the platform under Shibuya's scramble, where a body stands: 16 blocks under the street (world/ShibuyaCity).
    static BlockPos estacao(ServerLevel level, BlockPos perto) {
        int[] m = ShibuyaCity.origin(level, perto.getX(), perto.getZ());
        return m == null ? null : new BlockPos(m[0], m[1] - 16, m[2]);
    }
}
