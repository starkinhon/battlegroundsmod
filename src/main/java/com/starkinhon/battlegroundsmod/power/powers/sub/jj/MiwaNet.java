// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// The moments of Miwa's moves for their new look (client/fx/ult/AtoMiwa, forja/miwa-remake, approved by Stark 2026-12-31). They go by
// GokuNet.cena with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class MiwaNet {
    // 0: b = ticks until the ring touches. 1 the draw (pos = where from, dir = the whole way, b = 1 perfect, c = ticks it takes), 2 it cuts
    // somebody (b = who).
    public static final int BATTO = 100;
    // 0 it opens. 1 a cut on whoever stepped in (pos = them, dir = the way to them, b = who, c = which one), 2 a shot cut in the air (pos,
    // dir, b = 1 when it was a beam that splits round her), 3 it closes.
    public static final int DOMINIO = 101;
    // 0: pos = where from, dir = the whole way. 1 a line on somebody it went through (b = who), 2 that one opens (b = who), 3 the click.
    public static final int LINHA = 102;
    // 0: b = ticks of the window. 1 a blow landed (pos, b = whose), 2 she is behind them (pos, dir = the way she looks), 3 nobody hit, 4 the
    // cut opens (b = who).
    public static final int CONTRA = 103;
    // 0: b = radius, c = ticks at most. 1 somebody marked (b = who), 2 the draw (pos, dir), 3 one of them is cut (b = who, c = which).
    public static final int LUA = 104;

    private MiwaNet() {
    }

    // Her effects from before: with the new look on none of them is drawn (they carry ids of their own, so no mark goes in them).
    public static boolean antigo(int kind) {
        return kind == SubNet.SIMPLE_DOMAIN || kind == SubNet.MW_RING || kind >= SubNet.MW_SLASH && kind <= SubNet.MW_GLINT;
    }
}
