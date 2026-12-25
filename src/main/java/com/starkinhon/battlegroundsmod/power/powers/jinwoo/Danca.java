// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.List;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Z, Danca das Adagas. Tapped: he goes through the target, takes it (and whoever else is there) up into a storm of cuts and throws
// them all with the last one. Held: he runs, carrying whoever he goes through (Corrida).
final class Danca {
    private static final double RANGE = 26;
    static final int SLOT = 0;

    private Danca() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimedLoose(caster, RANGE, .9, e -> true);
        storm(caster, level, target);
        return true;
    }

    static void storm(LivingEntity caster, ServerLevel level, LivingEntity target) {
        Vec3 me = caster.position(), ahead = target != null ? target.position() : me.add(Combat.flatLook(caster).scale(13));
        List<LivingEntity> who = Cena.along(caster, level, me.add(0, 1, 0), ahead.add(0, 1, 0), 6, 5, target);
        if (target == null && !who.isEmpty()) {
            target = who.get(0);
        }
        int parts = who.size() > 3 ? 5 : Math.max(1, who.size());
        Cena c = new Cena(caster, level, "z_toque" + parts).to(target);
        c.foes = c.cast(who, who.isEmpty() ? 0 : parts);
        c.damage = Jinwoo.frac(.30);
        c.start();
        Jinwoo.cooldown(caster, SLOT, 240);
    }
}
