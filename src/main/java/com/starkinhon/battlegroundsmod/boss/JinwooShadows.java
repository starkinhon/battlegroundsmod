// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;

// What the Jinwoo boss reads of the shadows it has out. The only place that knows how the kit keeps them.
final class JinwooShadows {
    private static final double RANGE = 64;

    private JinwooShadows() {
    }

    static List<Mob> of(LivingEntity caster) {
        return caster.level().getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(RANGE),
                e -> e != caster && e.isAlive() && e instanceof OwnableEntity owned && caster.getUUID().equals(owned.getOwnerUUID()));
    }
}
