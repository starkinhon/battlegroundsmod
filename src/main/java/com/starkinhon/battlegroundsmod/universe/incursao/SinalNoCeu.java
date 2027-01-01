// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import com.starkinhon.battlegroundsmod.world.WorldSites;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

// "O irmao": nobody comes yet. In the crater of the saiyan pod the sky blinks for a second, and behind it, it is raining somewhere else: the
// first sign of the cracks. Only the scene, no fight.
public final class SinalNoCeu extends Capitulo {
    public SinalNoCeu() {
        super("irmao", 11, Level.OVERWORLD);
    }

    private static BlockPos meio(WorldSites.Site s) {
        return new BlockPos(s.x(), s.y() + 1, s.z());
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        WorldSites.Site s = WorldSites.near(level, WorldSites.RADITZ, perto, r);
        return s != null && level.isLoaded(meio(s)) ? palco(meio(s), 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return WorldSites.locate(level, WorldSites.RADITZ, de, 12);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "dragonball", 1);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 9.5}, {2.3, 10.4}, {-1.5, 10.2}, {.9, 11.8}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -12};
    }

    @Override
    protected double perto() {
        return 14;
    }

    @Override
    protected void luta(Sessao s) {
        s.venceu();
    }

    @Override
    protected void tick(Sessao s, long t) {
    }
}
