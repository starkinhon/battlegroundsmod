// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Choso's moves for their new look (client/fx/ult/AtoChoso, forja/choso-remake, approved by Stark 2026-12-31). They go
// by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it. His blood that carries an id
// (the ball, the jet, the rope, the orbs, the meteorite, the pools) comes from the streams it always had.
public final class ChosoNet {
    // 0: b = the ball's id. 1 it fires (b = ticks it pours, c = how full the charge was).
    public static final int PERFURANTE = 15;
    // 1 an orb takes a hit (pos, b = which), 2 they burst (pos = his middle, b = the ones left, c = how far they had turned).
    public static final int SUPERNOVA = 16;
    // 0: b = the rope's id, c = who it is for (-1 nobody). 1 it holds them, 2 he pulls (pos = where they land, b = the new rope's id,
    // c = whom), 3 they hit the ground (pos).
    public static final int AMARRA = 17;
    // 0: b = the ball's id. 1 it fires (pos = the hands, b and c = the yaw and pitch he aims at).
    public static final int MAXIMO = 18;
    // 0: b = the ball's id. 1 thrown (pos, dir = the way to where it falls, b = ticks, c = how high it goes), 2 it falls (pos, b = 1 the
    // ground opens).
    public static final int METEORITO = 19;
    // How a BLOOD_SPLASH bursts (its b, that the old look doesn't read).
    public static final int VARA = 1, ESTOURO = 2, RASGA = 3, POCA = 4, PRESSAO = 5;

    private ChosoNet() {
    }

    static void cena(ServerLevel level, LivingEntity dono, int golpe, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, dono, golpe, momento, pos, dir, b, c);
    }

    static void corta(ServerLevel level, LivingEntity dono, int golpe) {
        cena(level, dono, golpe, GokuNet.CORTOU, dono.position(), Vec3.ZERO, 0, 0);
    }

    static void velho(Runnable manda) {
        GokuNet.velho(manda);
    }

    // The effects that carry an id of their own and that the new look takes for itself where they arrive.
    public static boolean daCena(int kind, float c) {
        return switch (kind) {
            case SubNet.BLOOD_BALL, SubNet.BLOOD_SWEEP, SubNet.BLOOD_ORBS, SubNet.ROPE, SubNet.SCALE, SubNet.MAX_CHARGE, SubNet.METEOR, SubNet.GROUND_SPIKES, SubNet.BLOOD_SPLASH -> true;
            // c 1: Itadori's, in the mod's pixel blood
            case SubNet.BLOOD_POOL -> c != 1;
            default -> false;
        };
    }
}
