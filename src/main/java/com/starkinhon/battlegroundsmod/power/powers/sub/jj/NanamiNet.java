// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Nanami's moves for their new look (client/fx/ult/AtoNanami, forja/nanami-remake, approved by Stark 2026-12-31). They
// go by GokuNet.CENA, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class NanamiNet {
    // The ruler on somebody (who = the TARGET). 0: b = ticks, c = whoever measured. AVANCA: he steps in (pos = from where, dir = the
    // whole way). ACERTOU: the blow on the point (pos = their middle, dir = its way). SAIU: it is gone.
    public static final int PONTO = 34;
    // The three cuts. 0: c = the target. 1, 2 and 3 each one landing (pos = their middle, dir).
    public static final int LAMINAS = 35;
    // The counter. APAROU: a blow died on the blade (dir = to whoever threw it, c = who). RESPONDEU: the answer (pos, dir). BAIXOU: he
    // lowers his guard.
    public static final int CONTRA = 36;
    // Collapse ahead (0: pos = where the crack begins, dir) and round him (0: pos = the ground at his feet, dir). SOCOU: the punch (b = 1
    // nothing will break).
    public static final int CHAO = 37;
    public static final int RODA = 38;
    // Overtime. 0: b = ticks at most. MARCOU: a target gets its ruler (c = who). AVANCA: he goes for one (c = who, dir). ACERTOU: c = who,
    // pos, dir. SALTOU: the leap back (pos = where he will land). CAIU: the punch on the ground (pos, b = 1 nothing will break). SAIU: over.
    public static final int HORA = 39;

    // (a moment 0 for a ruler that is up comes to it as this one)
    public static final int DE_NOVO = 2;
    public static final int AVANCA = 1, ACERTOU = 3, SAIU = 4, MARCOU = 5, SALTOU = 6, CAIU = 7;
    public static final int APAROU = 1, RESPONDEU = 3, BAIXOU = 4;
    public static final int SOCOU = 1;

    private NanamiNet() {
    }

    static void cena(ServerLevel level, LivingEntity dono, int golpe, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, dono, golpe, momento, pos, dir, b, c);
    }

    static void corta(ServerLevel level, LivingEntity dono, int golpe) {
        cena(level, dono, golpe, GokuNet.CORTOU, dono.position(), Vec3.ZERO, 0, 0);
    }

    // The old effects that others have too (a cut, a flash, a shake), sent with the mark: the new look doesn't show them.
    static void velho(Runnable manda) {
        GokuNet.velho(manda);
    }

    // His own old effects, that nobody else has: the new look takes the place of all of them.
    public static boolean daCena(int kind) {
        return kind >= Jj2Net.NANAMI_RULER && kind <= Jj2Net.NANAMI_TIE;
    }
}
