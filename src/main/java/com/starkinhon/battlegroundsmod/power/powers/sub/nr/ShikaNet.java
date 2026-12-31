// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The moments of Shikamaru's moves for their new look (client/fx/ult/AtoShika, forja/shikamaru-remake, approved by Stark 2026-12-31).
// They go by GokuNet.CENA and its mark, with moves of their own; moment 0 starts one and GokuNet.CORTOU cuts it.
public final class ShikaNet {
    // 0: dir = to the target, b = whom, c = ticks the shadow takes (negative: under his flare). 1 it caught, 2 it climbs to the neck,
    // 3 the hand squeezes, 4 it lets go (b = 1: it had caught).
    public static final int KAGEMANE = 26;
    // 0: c = ticks the shadows take. 1 one of the targets (pos = its feet, b = whom), 2 it is pinned (b = whom), 3 he lets them all go.
    public static final int NUI = 27;
    // His papers, all in one act. 0: a paper (pos = where it lands, dir = from there to the hand, b = its id, c = ticks it flies; no dir:
    // it is there already, said again now and then for who has just come). 3 its fuse is lit (b, c = ticks), 4 it is gone (b).
    public static final int PAPEIS = 28;
    // 0: a paper goes off (pos, dir = the way it leans, b = its radius, c = 0 to 99, one of a kind). 3 the pit opens (pos).
    public static final int ESTOURO = 29;
    // 0: pos = the middle of the sea. 1 one is caught (pos, b = whom, c = the tick it goes off), 2 it went off (b), 3 the sea goes.
    public static final int XEQUE = 58;
    // 0: dir = the way he faces.
    public static final int SINAL = 59;

    private ShikaNet() {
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

    // A paper goes off, old look and new. tela: the old one's screen, 0 = none this time.
    static void estouro(ServerLevel level, LivingEntity dono, Vec3 em, Vec3 vai, double raio, int seed, int tela) {
        velho(() -> {
            SubNet.send(level, SubNet.KATON_BOOM, 0, em, new Vec3(em.y, 0, 0), (float) raio, 0, seed % 40);
            if (tela > 0) {
                DbCommon.screen(level, em, tela);
            }
        });
        cena(level, dono, ESTOURO, 0, em, vai, (float) raio, seed);
    }

    // The streams the new look draws itself. (The papers go by their ids, UltCena.guarda: a ninja of the world plants one too.)
    public static boolean daCena(int kind) {
        return kind == SubNet.SHADOW || kind == SubNet.BODY_SHADOW || kind == SubNet.NECK_HAND || kind == SubNet.SPIKES || kind == SubNet.SHADOW_SEA || kind == SubNet.FLARE;
    }
}
