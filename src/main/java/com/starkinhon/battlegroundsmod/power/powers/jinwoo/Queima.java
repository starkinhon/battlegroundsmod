// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+C, A Queima-Roupa (preview 98queima.js): he drops into his shadow, comes out of theirs cutting, three times, and at last face to face:
// the dagger goes in and the shadow comes out of their back, over whoever stands behind.
final class Queima {
    private static final double RANGE = 30;

    private Queima() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimedLoose(caster, RANGE, .93, Cena.ok(caster));
        if (target == null) {
            return Jinwoo.no(caster, "sem_alvo");
        }
        List<LivingEntity> all = new ArrayList<>(List.of(target));
        for (LivingEntity e : Combat.inRadius(level, target.position(), 8, caster)) {
            if (all.size() < 4 && e != target && Cena.ok(caster).test(e)) {
                all.add(e);
            }
        }
        boolean group = all.size() > 1;
        Cena c = new Cena(caster, level, group ? "queima_grupo" : "queima").to(target);
        c.foes = group ? c.cast(all, 4) : all;
        c.damage = Jinwoo.frac(.28);
        c.last = .55f;
        c.others = .4f;
        c.free = 3.85;
        c.stun = 45;
        c.sounds = false;
        c.start();
        for (double t : new double[] {.52, 1.28, 1.72}) {
            c.hear(t, ModSounds.JINWOO_QUEIMA_SOME);
        }
        for (double t : new double[] {.98, 1.5, 1.9}) {
            c.hear(t, ModSounds.JINWOO_QUEIMA_SAI);
        }
        c.hear(2.4, ModSounds.JINWOO_QUEIMA_CARA);
        c.hear(3.02, ModSounds.JINWOO_QUEIMA_CONE);
        // the cone behind them
        Tasks.later(61, () -> {
            if (c.over() || !c.caught(0)) {
                return;
            }
            Vec3 a = c.ground(0, 11).add(0, 1, 0), d = c.turn(0, 0, 1);
            for (LivingEntity e : Combat.alongLine(level, a.add(d), a.add(d.scale(22)), 3.4, caster)) {
                if (!c.foes.contains(e) && Cena.ok(caster).test(e)) {
                    Combat.hurt(caster, e, Jinwoo.frac(.12));
                    Stun.apply(e, 30);
                    Glide.push(e, d.scale(1.5).add(0, .45, 0));
                }
            }
        });
        return true;
    }
}
