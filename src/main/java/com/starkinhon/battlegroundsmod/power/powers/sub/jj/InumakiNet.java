// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// The moments of Inumaki's words for their new look (client/fx/ult/AtoInumaki, forja/inumaki-remake, approved by Stark 2026-12-31). They
// go by GokuNet.cena, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
// Every word but LONGE starts the same: 0: pos = the mouth, dir = all the way the voice goes, b = 1 through the megaphone.
public final class InumakiNet {
    // 1 somebody is held (pos = their feet, b = who, c = ticks). 2 held on for longer (b = who, c = ticks). 3 said again, lower (as 0).
    public static final int PARE = 120;
    // 1 the weight starts down (pos = their feet, b = who, c = ticks to the body). 2 it lands on them (pos = the floor it ends on, dir.x =
    // ticks more it takes to get there, dir.y = from how high, b = who, c = ticks they stay flat, 0 = it finished them).
    public static final int ESMAGUE = 121;
    // 1 somebody gets drowsy (as PARE's).
    public static final int DURMA = 122;
    // 0: pos = his feet, dir = the aim, b = ticks he breathes in. 1 the shout (pos = the mouth, dir = the way it goes, b = how far).
    public static final int LONGE = 123;
    // 1 somebody swells (pos = their feet, b = who, c = ticks). 2 they burst (pos = their middle, b = who).
    public static final int EXPLODA = 124;
    // 0 the megaphone comes up. 1 a word went through it. 2 it is put away.
    public static final int MEGA = 125;

    private InumakiNet() {
    }

    // The effects that are his alone and that the new look has its own of.
    public static boolean daCena(int kind) {
        return switch (kind) {
            case SubNet.VOICE, SubNet.SEAL_MARKS, SubNet.HOLD_RINGS, SubNet.CRUSH, SubNet.COUGH, SubNet.SLEEP, SubNet.MEGAPHONE, SubNet.INU_RIPPLE -> true;
            default -> false;
        };
    }
}
