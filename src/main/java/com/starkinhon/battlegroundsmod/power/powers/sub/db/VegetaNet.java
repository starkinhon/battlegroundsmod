// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// The moments of Vegeta's moves for their new look (client/fx/ult/AtoVegeta, forja/vegeta-remake, approved by Stark 2026-12-30). They go
// by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class VegetaNet {
    // Moment 1 a ball leaves (pos, dir = its whole way, b = ticks of flight, c = its id), 2 it bursts (pos, b = whom it hit or -1, c =
    // its id), 3 he stops.
    public static final int LUCORA = 50;
    // 0: b = the ball's id. 1 thrown (pos), 2 the blast (pos, b = the ground's height).
    public static final int BIG_BANG = 51;
    // 0: b = the ball's id, c = the beam's. 1 fired (b = 1 charged), 2 the blast (pos, b = radius, c = the ground), 3 a clash took it.
    public static final int GALICK = 52;
    // 0: b = the target, c = the ball's id. 1 a blow (pos, b = which, 0 to 6), 2 he vanishes, 3 the landing (pos), 4 the blast (pos).
    public static final int IMPACTO = 53;
    // 0: b = the right ball's id (the left one and the beam come after it). 1 fired, 2 the blast (pos, b = the ground), 3 a clash took it.
    public static final int FINAL_FLASH = 54;
    // 1 a beat, 2 the explosion (pos, b = the ground).
    public static final int EXPLOSAO = 55;

    private VegetaNet() {
    }

    // The effects that carry an id of their own and that the new look leaves out where they arrive.
    public static boolean daCena(int kind) {
        return kind == SubNet.SHOT || kind == SubNet.AFTERIMAGE || kind >= CargaNet.FIRST && kind <= CargaNet.LAST;
    }
}
