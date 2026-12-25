// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

// C, Maos do Exercito (preview 97maos.js): his shadow runs to them, and the soldiers' hands come out, pull and keep them waist deep. They
// hold on their own: he is free to hit and use anything meanwhile, and hitting doesn't let go (Stark 2026-12-25).
final class Maos {
    private static final double RANGE = 26, AROUND = 6.5;
    private static final Map<LivingEntity, Cena> HELD = new HashMap<>();

    private Maos() {
    }

    static void resetStatics() {
        HELD.clear();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimedLoose(caster, RANGE, .93, Cena.ok(caster));
        if (target == null) {
            return Jinwoo.no(caster, "sem_alvo");
        }
        List<LivingEntity> all = new ArrayList<>(List.of(target));
        for (LivingEntity e : Combat.inRadius(level, target.position(), AROUND, caster)) {
            if (all.size() < 4 && e != target && Cena.ok(caster).test(e)) {
                all.add(e);
            }
        }
        for (int i = 0; i < all.size(); i++) {
            LivingEntity e = all.get(i);
            Cena c = new Cena(caster, level, "c_maos").to(e);
            c.foes = List.of(e);
            c.skip = .25;
            c.free = 2.55;
            c.sounds = false;
            if (i > 0) {
                c.flags = c.flags & ~JwNet.BODY | JwNet.QUIET;
                c.walk = false;
            }
            c.caught = x -> {
                HELD.put(x, c);
                Combat.hurt(caster, x, Jinwoo.frac(.05));
            };
            c.end = null;
            c.done = () -> HELD.remove(e, c);
            c.start();
            if (i == 0) {
                // when he sinks to the waist and stays there
                Tasks.later(47, () -> {
                    if (!c.over() && c.caught(0)) {
                        MoveSound.loose(level, e.position(), ModSounds.JINWOO_MAOS_PRENDE);
                    }
                });
            }
        }
        MoveSound.own(level, caster.position(), ModSounds.JINWOO_MAOS_CHAMA);
        Tasks.later(15, () -> MoveSound.loose(level, target.position(), ModSounds.JINWOO_MAOS_SAEM));
        return true;
    }

    // Another move of his takes them: the hands let go.
    static void let(LivingEntity e, Cena by) {
        Cena c = HELD.get(e);
        if (c != null && c != by) {
            HELD.remove(e);
            c.let(e);
        }
    }
}
