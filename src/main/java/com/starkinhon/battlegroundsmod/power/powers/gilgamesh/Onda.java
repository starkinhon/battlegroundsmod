// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+C, Onda do Rei (preview SCENES.anel, v16; Stark 2026-12-23: "uma onda de choque que afasta, como se fosse uma tecnica
// evasiva, pra fugir de combo"). Works while being beaten. A portal under his feet, and 4 ticks later the Treasury's gold
// bursts out in a wave of 12 blocks that throws everyone away and leaves them 1.25 s without acting. 4% of a life: it is for
// breathing, not for killing.
public final class Onda {
    private static final int BURST = 4;
    private static final double RADIUS = 12;

    private Onda() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (Porta.planned(caster)) {
            // the boss's second ult, on this key as the player's
            boolean before = Tasks.ult(true);
            try {
                return Porta.ABILITY.action().use(caster, level);
            } finally {
                Tasks.ult(before);
            }
        }
        SubCommon.busy(caster, 14);
        SubCommon.pose(caster, "gilgamesh.onda");
        Vec3 c = caster.position();
        int g = Arsenal.gateId();
        GgNet.send(level, GgNet.GATES, caster.getId(), c, Arsenal.gate(g, c, c.add(0, .12, 0), new Vec3(0, 1, 0), 2.6, 0, .14));
        GgNet.send(level, GgNet.CLOSE, caster.getId(), c, g, .5, .7);
        // the burst at BURST is in it; loose, because it is used while being beaten
        Gilgamesh.loose(level, c.add(0, 1, 0), ModSounds.GILGAMESH_SC_ONDA, 1);
        // whoever is hanging on him (a grab, a combo's hold) lets go
        Freeze.free(caster);
        Set<Integer> done = new HashSet<>();
        Tasks.add(age -> {
            if (!caster.isAlive()) {
                return true;
            }
            if (age < BURST) {
                return false;
            }
            Vec3 o = caster.position();
            if (age == BURST) {
                GgNet.send(level, GgNet.WAVE, caster.getId(), c, RADIUS);
                GgNet.flash(level, c.add(0, 1, 0), 3, 0xFFB648, .25, 2.2);
                RuinNet.ring(level, c, 17, 1.8, false, 22, 0xFFE2A0);
                RuinNet.quake(level, c, .5, false, 0);
                Arsenal.crater(level, c.x, c.z, c.y, 4.2, 1.1, 2, 15, .4, 9, 1.9);
                Gilgamesh.hitstop(caster, 1);
            }
            double k = (age - BURST + 1) / 11.0, R = RADIUS * (1 - Math.pow(1 - Math.min(1, k), 3.2)) * .95;
            for (LivingEntity t : Combat.inRadius(level, c.add(0, .9, 0), R + .6, caster)) {
                if (!done.add(t.getId())) {
                    continue;
                }
                double d = Math.max(.1, t.position().distanceTo(o));
                Vec3 away = t.position().subtract(o);
                away = away.horizontalDistance() < .1 ? Combat.flatLook(caster) : new Vec3(away.x, 0, away.z).normalize();
                Combat.hurt(caster, t, Gilgamesh.frac(.04));
                Combat.push(t, away, (27 - d * .8) / 14, .55);
                Stun.apply(t, 25);
                GgNet.dust(level, Combat.center(t), GgNet.BALL, 6, GgNet.GOLD_WHITE, 6, .3, .5, .9, 0, .4);
            }
            return k >= 1;
        });
        return true;
    }
}
