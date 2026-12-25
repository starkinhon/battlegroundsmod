// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

// Shift+X, Adagas Soltas.
public final class Soltas {
    private Soltas() {
    }

    // The daggers are out of his hands right now (the next Shift+X calls them back).
    public static boolean loose(LivingEntity caster) {
        return false;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        return false;
    }

    static void resetStatics() {
    }
}
