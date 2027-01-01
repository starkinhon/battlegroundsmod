// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.world.Lugar;
import com.starkinhon.battlegroundsmod.world.ShibuyaCity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

// Where the real places of the chapters are, in one file: when a place is made anew, only its line here changes.
final class Lugares {
    private Lugares() {
    }

    // The "luta" mark of a place of the Souls world (world/Lugar; assets/.../lugares/<name>.json), where a body stands: x, z from its middle.
    private static BlockPos meio(ServerLevel level, int x, int z, int[] m) {
        return m == null || !Lugar.here(level, m[0], m[2]) ? null : new BlockPos(m[0] + x, m[1] + 1, m[2] + z);
    }

    // The one of the country around, or null: cheap. Null too where the land was explored before the places came.
    private static BlockPos aqui(ServerLevel level, BlockPos perto, String nome, int x, int z) {
        return meio(level, x, z, Lugar.named(nome).middle(level, perto.getX(), perto.getZ()));
    }

    // The nearest one that is (or will be) there, or null.
    private static BlockPos longe(ServerLevel level, BlockPos de, String nome, int x, int z) {
        BlockPos best = null;
        for (int k = 0; k < 9; k++) {
            BlockPos at = meio(level, x, z, Lugar.named(nome).find(level, de.getX() + new int[] {0, 1, -1}[k % 3] * 6000, de.getZ() + new int[] {0, 1, -1}[k / 3] * 6000));
            if (at != null && (best == null || at.distSqr(de) < best.distSqr(de))) {
                best = at;
            }
        }
        return best;
    }

    // Each chapter's own: its place and the spot of the fight from the middle of it.
    enum Onde {
        DESERTO("deserto", 0, 53), CHUVA("chuva", 0, 0), NEVOA("nevoa", 0, 0), JOGO("jogo", 0, 0), FOLHA("folha", 0, 0), COLONIA("colonia", 0, 0), MORTE("morte", 0, 0);

        private final String nome;
        private final int x, z;

        Onde(String nome, int x, int z) {
            this.nome = nome;
            this.x = x;
            this.z = z;
        }

        BlockPos aqui(ServerLevel level, BlockPos perto) {
            return Lugares.aqui(level, perto, nome, x, z);
        }

        BlockPos longe(ServerLevel level, BlockPos de) {
            return Lugares.longe(level, de, nome, x, z);
        }
    }

    // The middle of the platform under Shibuya's scramble, where a body stands: 16 blocks under the street (world/ShibuyaCity).
    static BlockPos estacao(ServerLevel level, BlockPos perto) {
        int[] m = ShibuyaCity.origin(level, perto.getX(), perto.getZ());
        return m == null ? null : new BlockPos(m[0], m[1] - 16, m[2]);
    }
}
