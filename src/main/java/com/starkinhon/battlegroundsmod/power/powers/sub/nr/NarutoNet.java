// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Naruto's moves for their new look (client/fx/ult/AtoNaruto, forja/naruto-remake, approved by Stark 2026-12-31). They
// go by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class NarutoNet {
    // 0: b = the ball's id, c = 1 the Oodama. 1 he runs, 2 it touches (pos, dir, b = whom), 3 it lets go (pos, dir), 4 he missed (pos).
    public static final int RASENGAN = 60;
    // 1 a clone came out (pos = its feet).
    public static final int CLONES = 61;
    // A puff of the clones' smoke (pos = its middle, b = how big, c = how long it hangs, 1 = as a clone that comes out).
    public static final int FUMO = 62;
    // 1 the punch (pos, dir, b = whom).
    public static final int TROCA = 63;
    // 0: pos = the target's feet, dir = the way he faces it, b = the target. 1 a kick lands (b = which, 0 to 3), 2 the heel, 3 the ground.
    public static final int RENDAN = 64;
    // 1 the eyes open, 2 the mode opens.
    public static final int SABIO = 65;
    // The clone out of the trap or the shuriken (who = the clone). 0: b = the ball's id, c = ticks to form it. 2 and 3 as the Rasengan's.
    public static final int EMBOSCA = 66;
    // 0: b = the disc's id. 1 thrown, 2 the sphere (pos, b = the ground, c = ticks it stays), 3 it was erased.
    public static final int RASENSHURIKEN = 67;
    // 0: b = the shuriken's id. 1 thrown (pos, dir = blocks a tick), 2 it is over.
    public static final int FUUMA = 68;

    private NarutoNet() {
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

    // A puff of smoke round pos, old look and new. s: the old one's size, e the new one's, dura how long the new one hangs.
    static void fumaca(ServerLevel level, LivingEntity dono, Vec3 pos, float s, float e, float dura) {
        velho(() -> SubNet.send(level, SubNet.POOF, 0, pos, Vec3.ZERO, s, 0, 0));
        cena(level, dono, FUMO, 0, pos, Vec3.ZERO, e, dura);
    }

    // The streams with an id of their own that the new look draws itself.
    public static boolean daCena(int kind) {
        return kind == SubNet.RASENGAN || kind == SubNet.DRILL || kind == SubNet.RASENSHURIKEN || kind == SubNet.SAGE_GATHER || kind == SubNet.HENGE;
    }
}
