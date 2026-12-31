// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Nobara's moves for their new look (client/fx/ult/AtoNobara, forja/nobara-remake, approved by Stark 2026-12-31). They
// go by GokuNet.CENA and its mark. All of them belong to one act, up while she has a nail out: the nails go from one move to the next.
public final class NobaraNet {
    public static final int NOBARA = 6;

    // ---------- a nail (b = its id) ----------
    // It exists (pos, dir, c = who it is in, -1 = nobody); said again now and then for who has just come. 9 stays free (GokuNet.CORTOU).
    public static final int NASCE = 0;
    // Into a body (pos, dir, c = whose); into the ground or a wall; into the foot that stepped on it; the called back one arrives.
    public static final int CRAVA = 1, CHAO = 2, PE = 3, VOLTA = 4;
    // One thrown by hand; it falls out of a body.
    public static final int SOLO = 5, CAIU = 6;

    // ---------- the moves ----------
    // Z: tossed up; the hammer goes through them.
    public static final int JOGA = 10, BATE = 11;
    // Z again: this nail (b) bursts in c ticks; it bursts (pos, c = which one of them).
    public static final int GRAMPO = 20, ESTOURA = 21;
    // X: the doll; the hammer on it; the thorns at one nail (pos, dir = away from her, b = power, c = which one of that body's).
    public static final int BONECO = 30, BONECO_BATE = 31, ESPINHOS = 33;
    // C: the nail goes to the chest (c = whose); hammered in (pos, dir, b = the nail, c = whose).
    public static final int ARMA = 40, MARTELADA = 41;
    // B: the handful; the hammer; one of them is called back (pos, b = what it was, c = what it is now, dir.x = ticks it waits).
    public static final int TRILHA = 50, TRILHA_BATE = 51, RECOLHE = 52;
    // V: the nail to the palm; hammered in; a blow comes back (pos, dir = away from her); the end begins, the hammer, and the thorns at
    // one of them (pos, dir, b = which one).
    public static final int LACO = 60, PALMA = 61, REFLETE = 62, FINAL = 63, FINAL_BATE = 64, FINAL_ALVO = 65;
    // What she was about to do was cut short.
    public static final int DESISTE = 70;

    private NobaraNet() {
    }

    static void cena(ServerLevel level, LivingEntity dono, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, dono, NOBARA, momento, pos, dir, b, c);
    }

    static void cena(ServerLevel level, LivingEntity dono, int momento) {
        cena(level, dono, momento, dono.position(), dono.getLookAngle(), 0, 0);
    }

    static float quem(Entity e) {
        return e == null ? -1 : e.getId();
    }

    // The streams the new look draws itself.
    public static boolean daCena(int kind) {
        return kind == SubNet.NAIL || kind == SubNet.DOLL || kind == SubNet.PALM_NAIL || kind == SubNet.NB_LINK || kind == SubNet.THORNS;
    }
}
