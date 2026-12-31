// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// The moments of Kakashi's moves for their new look (client/fx/ult/AtoKakashi, forja/kakashi-remake, approved by Stark 2026-12-31).
// They go by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class KakashiNet {
    // 0 he forms it (b = the id of the lightning in his hand). 1 the run (dir = its way), 2 it goes through someone (pos = their middle, dir, b = who), 3 the run is over, 4 it became
    // the hound.
    public static final int RAIKIRI = 80;
    // 0: b = the hound's id, c = that of the lightning in his hand. 1 it comes out of the ground (pos), 2 it bites (pos, b = whom or -1).
    public static final int RAIJU = 81;
    // 0: pos = the middle, b = the spiral's id (the one that opens back is the next). 1 they vanish (b = how many), 2 it opens again, 3 it
    // spits one out (pos, b = whom).
    public static final int KAMUI = 82;
    // 0: b = whose move it is.
    public static final int COPIA = 83;
    // 0: pos = where he aims, b = the seal's id. 1 his hand hits the ground, 2 somebody stepped on it (b = whom), 3 the dogs vanish (pos).
    public static final int CAES = 84;
    // 0: pos = its feet, b and c = the shurikens' ids. 1 thrown, 2 they land (pos = the middle, dir = the axis), 3 it spits one out
    // (pos, b = whom), 4 nobody left: it fades, 5 the last Raikiri starts (b = whom, c = the spiral's id), 6 he is behind them (pos),
    // 7 it goes through (pos = their middle, dir).
    public static final int SUSANOO = 85;
    // 0: b = the target. 1 he vanishes (pos), 2 he is behind it (pos), 3 the poke (pos), 4 it is a star (pos).
    public static final int SENNEN = 86;

    private KakashiNet() {
    }

    // The effects that carry an id of their own and that the new look leaves out where they arrive (a: Sennen Goroshi's title stays).
    public static boolean daCena(int kind, float a) {
        return kind == SubNet.KK_CUT || kind == SubNet.KK_SHARDS || kind == SubNet.KK_EYE || kind == SubNet.KK_SENNEN && a > .5f || kind == SubNet.SELF_SCREEN && a == 23;
    }
}
