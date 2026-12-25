// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

// Shift+Z, Troca de Sombras.
public final class Troca {
    private Troca() {
    }

    // The shadow the swap would take him to right now: the one closest to his aim (a mob: closest to its target).
    // Null when the swap is not allowed (being hit, recharging, no shadow within 40 blocks).
    public static LivingEntity destination(LivingEntity caster) {
        return null;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        return false;
    }

    static void resetStatics() {
    }
}
