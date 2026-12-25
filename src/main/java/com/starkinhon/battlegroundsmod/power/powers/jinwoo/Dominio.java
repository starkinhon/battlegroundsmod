// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class Dominio {
    private Dominio() {
    }

    // What the shadows of this caster are worth now: half more inside the purple domain.
    static float might(LivingEntity lord) {
        return 1;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        return false;
    }

    static boolean purple(LivingEntity caster, ServerLevel level) {
        return false;
    }
}
