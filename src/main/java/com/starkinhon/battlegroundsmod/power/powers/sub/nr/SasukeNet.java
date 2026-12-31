// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// The moments of Sasuke's moves for their new look (client/fx/ult/AtoSasuke, forja/sasuke-remake, approved by Stark 2026-12-31). They
// go by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class SasukeNet {
    // 0: b = the ball's id. 1 it leaves his mouth (pos, dir), 2 the blast (pos, b = the ground's height, c = 1 near the ground), 3 it was
    // erased. Where the ball is goes on coming by SubNet.KATON.
    public static final int KATON = 70;
    // 0: b = the ball's id. 1 he runs (pos, dir = the whole way, b = ticks), 2 through somebody (pos = their middle, dir, b = 1 critical,
    // c = who), 3 he stops.
    public static final int CHIDORI = 71;
    // 0: b = the ball's id. 1 thrown (pos = the hand, dir = the aim), 2 a needle (pos, dir = its way to where it stops, b = which), 3 it
    // hurts somebody (pos, b = who, c = ticks of paralysis).
    public static final int SENBON = 72;
    // 0: b = ticks he reads. 1 a blow read (pos = where he was, dir = how far he slides, b = whose), 2 the counter (the same, behind them),
    // 3 the kick (pos, dir = the way it throws).
    public static final int SHARINGAN = 73;
    // 0: pos = the ground under the target, dir = the way to it, b = who. 1 the storm (pos), 2 the dragon falls (pos = the clouds, dir = to
    // the target), 3 it strikes (pos, b = the ground's height, c = 1 near the ground).
    public static final int KIRIN = 74;

    private SasukeNet() {
    }

    // The effects that carry an id of their own and that the new look takes for itself where they arrive.
    public static boolean daCena(int kind) {
        return kind == SubNet.KATON || kind == SubNet.CHIDORI || kind == SubNet.EYES || kind == SubNet.AFTERIMAGE || kind == SubNet.PARALYZE;
    }
}
