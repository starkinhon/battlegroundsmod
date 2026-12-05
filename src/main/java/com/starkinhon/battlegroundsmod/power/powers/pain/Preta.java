// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// Shift+Z, Preta Path (preview SCENES.preta). A barrier on the whole body for 3 s: every energy technique that hits it
// (Combat.technique: beams, balls, Katon, Rasengan; never a punch or a weapon) is drunk and turns into life, up to 25%
// of his max life. Overload (how Naruto beat the Preta): past 30% of his max life of energy the barrier bursts, he takes
// the rest, turns to stone and is stunned 3 s. Whoever is touching him (2.2 blocks) when it starts has 40% of the stamina
// drained in 1.5 s and is slowed.
public final class Preta {
    static final int TICKS = 60, STONE = 60, DRAIN = 30;
    static final double HEAL_MAX = 0.25, OVERLOAD = 0.30, TOUCH = 2.2;

    private static final class Barrier {
        long until;
        float drunk;
        float healed;
    }

    private static final Map<Integer, Barrier> ON = new HashMap<>();

    private Preta() {
    }

    public static void resetStatics() {
        ON.clear();
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        Barrier b = new Barrier();
        b.until = level.getGameTime() + TICKS;
        ON.put(caster.getId(), b);
        SubCommon.pose(caster, "pain.preta");
        Pain.eyes(level, caster, 1f, TICKS);
        SubNet.send(level, PnNet.HULL, caster.getId(), caster.position(), Vec3.ZERO, TICKS, 1, 1);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 1.4f, 1.2f);
        for (LivingEntity t : Combat.inRadius(level, Combat.center(caster), TOUCH, caster)) {
            drain(caster, level, t);
        }
        Tasks.add(age -> {
            if (ON.get(caster.getId()) != b) {
                return true;
            }
            if (!caster.isAlive() || age >= TICKS) {
                ON.remove(caster.getId());
                SubNet.send(level, PnNet.HULL, caster.getId(), caster.position(), Vec3.ZERO, 0, 1, 0);
                return true;
            }
            return false;
        });
        return true;
    }

    private static void drain(LivingEntity caster, ServerLevel level, LivingEntity t) {
        SubNet.send(level, PnNet.DRAIN, caster.getId(), Combat.center(t), Vec3.ZERO, DRAIN, t.getId(), 0);
        SubCommon.sound(level, t.position(), SoundEvents.SOUL_ESCAPE.value(), 1.5f, 0.6f);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
        Tasks.add(age -> {
            if (!t.isAlive()) {
                return true;
            }
            Stamina.drain(t, 40.0 / DRAIN);
            return age >= DRAIN - 1;
        });
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity me = event.getEntity();
        Barrier b = ON.get(me.getId());
        if (b == null || me.level().isClientSide() || !Combat.technique() || event.getSource().getEntity() == me) {
            return;
        }
        if (me.level().getGameTime() > b.until) {
            ON.remove(me.getId());
            return;
        }
        ServerLevel level = (ServerLevel) me.level();
        float amount = event.getAmount();
        float max = me.getMaxHealth();
        Vec3 at = event.getSource().getSourcePosition() != null ? event.getSource().getSourcePosition() : Combat.center(me);
        if (b.drunk + amount > max * OVERLOAD) {
            // too much: it bursts, the rest gets through and he turns to stone
            float through = b.drunk + amount - (float) (max * OVERLOAD);
            ON.remove(me.getId());
            event.setAmount(through);
            SubNet.send(level, PnNet.HULL, me.getId(), me.position(), Vec3.ZERO, STONE, 2, 1);
            Pain.hit(level, Combat.center(me), true);
            SubCommon.sound(level, me.position(), SoundEvents.GLASS_BREAK, 2f, 0.5f);
            SubCommon.sound(level, me.position(), SoundEvents.STONE_PLACE, 2f, 0.4f);
            Stun.apply(me, STONE, true);
            Freeze.hold(me, STONE);
            return;
        }
        b.drunk += amount;
        float heal = (float) Math.min(amount, max * HEAL_MAX - b.healed);
        if (heal > 0) {
            b.healed += heal;
            me.heal(heal);
        }
        event.setCanceled(true);
        SubNet.send(level, PnNet.HULL, me.getId(), at, Vec3.ZERO, (float) Math.max(1, b.until - level.getGameTime()), 1,
                1 + b.drunk / (float) (max * OVERLOAD));
        SubCommon.sound(level, me.position(), SoundEvents.BEACON_POWER_SELECT, 1.2f, 1.6f);
    }
}
