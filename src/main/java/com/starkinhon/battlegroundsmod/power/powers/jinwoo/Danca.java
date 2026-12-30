// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Z, Danca das Adagas. Tapped: he goes through the target, takes it (and whoever else is there) up into a storm of cuts and throws
// them all with the last one. Held: he runs, carrying whoever he goes through (Corrida).
final class Danca {
    private static final double RANGE = 26;
    static final int SLOT = 0;
    private static final int TAP = 4;
    // from him to the target in the recording: the slide back at the end needs it whole
    private static final double ROOM = 13;

    private Danca() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        // a tap or a hold: known once the key is up, or has been down long enough
        LivingEntity[] target = {SubCommon.aimedLoose(caster, RANGE, .9, e -> true)};
        int boss = target[0] != null && caster.distanceTo(target[0]) > 12 && SubCommon.RANDOM.nextFloat() < .45f ? 22 + SubCommon.RANDOM.nextInt(20) : 0;
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.busy(caster, TAP + 2);
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            if (!SubCommon.held(caster, age, boss)) {
                LivingEntity now = SubCommon.aimedLoose(caster, RANGE, .9, e -> true);
                storm(caster, level, now != null ? now : target[0]);
                return true;
            }
            if (age >= TAP) {
                Corrida.start(caster, level, age, boss);
                return true;
            }
            return false;
        });
        return true;
    }

    static void storm(LivingEntity caster, ServerLevel level, LivingEntity target) {
        Vec3 me = caster.position(), ahead = target != null ? target.position() : me.add(Combat.flatLook(caster).scale(13));
        List<LivingEntity> who = Cena.along(caster, level, me.add(0, 1, 0), ahead.add(0, 1, 0), 6, 5, target);
        if (target == null && !who.isEmpty()) {
            target = who.get(0);
        }
        if (who.isEmpty()) {
            miss(caster, level);
            return;
        }
        int parts = who.size() > 3 ? 5 : who.size();
        Cena c = new Cena(caster, level, "z_toque" + parts).to(target).room(ROOM);
        c.foes = c.cast(who, parts);
        c.damage = Jinwoo.frac(.30);
        c.needs = true;
        c.plough = true;
        // his body is his own again as soon as the last cut is out; the crescents go on by themselves
        c.free = c.thrown() + .4;
        c.start();
        // when the cuts left open burst: later the more there are of them (see the recordings)
        double burst = parts == 1 ? 3.65 : parts == 2 ? 3.9 : 4.12, x = parts == 1 ? 4.07 : parts == 2 ? 4.43 : 4.75;
        c.hear(0, ModSounds.JINWOO_DANCA_SACA);
        c.hear(1.32, ModSounds.JINWOO_DANCA_SOBE);
        c.swings(ModSounds.JINWOO_SOME, .9f, 1.5, burst - .1);
        c.hear(burst - .62, ModSounds.JINWOO_DANCA_DESCE);
        c.hear(burst, ModSounds.JINWOO_DANCA_ESTOURA);
        c.hear(x, ModSounds.JINWOO_DANCA_X);
        Jinwoo.recharge(caster, SLOT, 400, 240);
    }

    // Nobody there: only the dash, as far as there is room for it, and soon ready again.
    private static void miss(LivingEntity caster, ServerLevel level) {
        Vec3 me = caster.position(), d = Combat.flatLook(caster);
        double run = 0, y = me.y;
        while (run < 15.4) {
            Vec3 p = me.add(d.scale(run + .5));
            double f = Terreno.floor(level, p.x, y, p.z);
            y = Double.isNaN(f) || f < y ? y : f - y <= 1.3 ? f : y;
            if (!level.noCollision(caster, caster.getBoundingBox().move(p.x - me.x, y + .1 - me.y, p.z - me.z))) {
                break;
            }
            run += .5;
        }
        if (run >= 3) {
            Cena c = new Cena(caster, level, "z_toque1").to(null);
            c.far = run - 2.6;
            c.flags |= JwNet.HOVER;
            c.free = .66;
            c.until = .75;
            c.start();
            MoveSound.own(level, me, ModSounds.JINWOO_ADAGA_DASH);
        } else {
            Adagas.swing(caster, 0);
        }
        Jinwoo.cooldown(caster, SLOT, 60);
    }
}
