// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.combat.Blood;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Itadori's moves for their new look (client/fx/ult/AtoItadori, forja/itadori-remake, approved by Stark 2026-12-31).
// They go by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it. Where a blow
// draws blood, c is its color (Blood.color).
public final class ItadoriNet {
    // 0 his fists light up. 1 a punch lands (pos, dir, c), 2 its echo (pos, dir), 3 the ring closes (dir.x = whom, b = ticks it
    // takes, c = the window), 4 the ring is over, 5 the Black Flash (pos, dir, b = whom), 6 it lets go (pos, dir, c), 7 the mode ends.
    public static final int PUNHO = 44;
    // 0 the palm on the ground (pos, b = the seed, c = 1 the big one), 1 it bursts, 2 somebody on a thread (pos, c).
    public static final int TEIA = 45;
    // 0: b = whom. 1 and 2 each hand's cut, 3 both (pos, dir, c).
    public static final int CORTE = 46;
    // 0: b = ticks of the charge. 1 he runs (dir), 2 the palm (b = whom, c = how wide they are), 3 it cuts (pos, dir, c).
    public static final int CLIVAR = 47;
    // 0 palms together, 1 the ball grows (the Convergence), 2 it fires (pos, dir, b = 1 the thick one), 3 the jet now (pos = the
    // hands, dir = to its end, b = 1 the last), 4 somebody in it (pos, dir, b = thick, c), 5 it rakes the ground (pos).
    public static final int SANGUE = 48;
    // Of the one who is marked. 0 the soul shows, 1 it is torn out (dir, b = ticks until it is back).
    public static final int ALMA = 49;
    // 0: b = 0 the beat of the heart, 1 a punch under it (pos, dir, c).
    public static final int ESCAMA = 56;
    // Not a move: what the client asks to know if a Black Flash of his is drawn by the new look.
    public static final int FLASH = -44;

    private ItadoriNet() {
    }

    static void cena(ServerLevel level, LivingEntity dono, int golpe, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, dono, golpe, momento, pos, dir, b, c);
    }

    // A blow on t: where, which way, and what color they bleed.
    static void golpe(ServerLevel level, LivingEntity dono, int golpe, int momento, LivingEntity t, Vec3 dir, float b) {
        cena(level, dono, golpe, momento, Combat.center(t), dir, b, Blood.color(t));
    }

    static void corta(ServerLevel level, LivingEntity dono, int golpe) {
        cena(level, dono, golpe, GokuNet.CORTOU, dono.position(), Vec3.ZERO, 0, 0);
    }

    // The old look: only for who does not see the new one.
    static void velho(Runnable manda) {
        SubNet.antigo = true;
        try {
            GokuNet.velho(manda);
        } finally {
            SubNet.antigo = false;
        }
    }
}
