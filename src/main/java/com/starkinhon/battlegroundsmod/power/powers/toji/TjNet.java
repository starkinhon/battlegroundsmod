// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.toji;

import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Toji's own effects (client/fx/TjFx), sent through SubNet in their range 560-579 (faixas memory). The dust, rings,
// tremors and flying blocks are the end-game bosses' (RuinNet / EpicFx).
public final class TjNet {
    public static final int FIRST = 560;
    // The Corrente de Mil Milhas turning like a fan (stream, id = Toji): pos = the middle of the spin (his feet),
    // dir = (angle of the spear in radians, radius in blocks, height of the spear over his feet), a = 1 on / 0 reeled in,
    // b = turning speed (radians a second). The client runs the chain's physics (MkChain links, no red light) from his
    // hand to the mod's spear at the end.
    public static final int FAN = 560;
    // A building toppling whole: pos = its lowest corner (x0, street + 1, z0), dir = its size (w, height, d), a = the way
    // it falls (0 +x, 1 -x, 2 +z, 3 -z), b = ticks before it starts, c = seed. The client copies its blocks before the
    // server takes them away and draws it falling over its base edge, then breaking up on the ground.
    public static final int TOPPLE = 561;
    // An expansion shattering into shards: pos = its middle, a = radius, b = seed.
    public static final int SHARDS = 562;
    // An afterimage where he stood for an instant (the Sumiço's hops): pos = feet, a = yaw (degrees), b = 0 crouched,
    // 1 running, 2 kicking.
    public static final int GHOST = 563;
    // The new look of the final boss's moves (client/fx/ult/AtoToji and its children, forja/toji-remake): id = who, a = move +
    // 100 * phase, pos, dir, b and c as each move says.
    public static final int CENA = 564;
    public static final int SUMICO = 0, NUVEM = 1, CORRENTE = 2, LANCA = 3, CACADOR = 4;
    // Phases every move has: a building that is about to be cut (pos = its lowest corner, dir = its size), somebody hit (pos =
    // their feet), and the move cut short.
    public static final int PREDIO = 5, ACERTO = 6, CORTOU = 9;
    // In c of FAN, GHOST and SHARDS: the final boss's own. The Toji Divino sends them without it and
    // keeps the look he has. A TOPPLE of his has -1 there.
    public static final int CHEFE = 1;
    public static final int LAST = 579;

    private TjNet() {
    }

    // The old effects of the final boss go out inside this: with the new look on the client leaves them out, all but the shake
    // (ClientHooks.subFx), with it off (low effects, shader packs) it draws them as before.
    static void velho(Runnable manda) {
        SubNet.selo = FzNet.SELO;
        try {
            manda.run();
        } finally {
            SubNet.selo = 0;
        }
    }

    static void cena(ServerLevel level, LivingEntity dono, int golpe, int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Toji.send(level, CENA, dono.getId(), pos, dir, golpe + 100 * fase, b, c);
    }

    static void acerto(ServerLevel level, LivingEntity dono, int golpe, LivingEntity quem) {
        cena(level, dono, golpe, ACERTO, quem.position(), Vec3.ZERO, quem.getBbHeight(), 0);
        velho(() -> Toji.pega(dono, level, quem));
    }

    static void cortou(ServerLevel level, LivingEntity dono, int golpe) {
        cena(level, dono, golpe, CORTOU, dono.position(), Vec3.ZERO, 0, 0);
    }
}
