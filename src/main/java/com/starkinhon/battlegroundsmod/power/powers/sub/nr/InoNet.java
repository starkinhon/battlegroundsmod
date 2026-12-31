// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of the Ino's moves for their new look (client/fx/ult/AtoIno, forja/ino-remake, approved by Stark 2026-12-31: "um dos
// melhores"). They go by GokuNet.CENA; moment 0 starts one and GokuNet.CORTOU cuts it. What stays on bodies and on the ground hears the
// old messages instead (SubNet.INO_*, client/fx/ult/AtoMentes).
public final class InoNet {
    // 0: b = the spirit's stream, c = 1 it follows the pollen. 1 it got someone (b = whom), 3 it lets go of him (b = 1 she broke his
    // mind), 5 going back (pos = from, b = ticks), 6 she wakes up.
    public static final int SHINTEN = 90;
    // 1 the wave (pos = her forehead, dir).
    public static final int SHINRAN = 91;
    // 0: c = how many. 1 one of them (b = whom, c = which), 2 the thread of one to the next snaps (b = which), 3 over, 4 a blow runs
    // (b = from whom, c = to whom; from her = the one tied to her).
    public static final int ELO = 92;
    // The seeds' throw, made on the client (pos = the hand, dir = to the aim).
    public static final int FLORES = 93;
    // 2 one is caught (b = whom), 3 one broke free, 4 the minds burst.
    public static final int TEATRO = 94;
    // What stays on others and on the ground; only the client makes it, and it is nobody's.
    public static final int MENTES = 96;
    public static final int NINGUEM = -77;

    private InoNet() {
    }

    static void cena(ServerLevel level, LivingEntity dono, int golpe, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, dono, golpe, momento, pos, dir, b, c);
    }

    static void corta(ServerLevel level, LivingEntity dono, int golpe) {
        cena(level, dono, golpe, GokuNet.CORTOU, dono.position(), Vec3.ZERO, 0, 0);
    }
}
