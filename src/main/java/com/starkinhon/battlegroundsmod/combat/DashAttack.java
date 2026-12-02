// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.Comparator;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.movement.Movement;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.skill.AnimationSpec;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;
import com.starkinhon.battlegroundsmod.skill.DashAtaqueSpec;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The Dash Attack, the first base attack: a fast slide towards the aim that follows the mouse, sticks to whoever the
// fighter is fighting when it gets close and lands a combo hit on them, so the combo goes on from there. Moved by speed
// only (combat/Glide): on latching it keeps running and settles in front of them, no snap.
// Values in souls_skills/padrao.dash_ataque.json (DashAtaqueSpec).
public final class DashAttack {
    public static final String SKILL = "padrao.dash_ataque";
    // The bare-fist slide pose (tools/poses); on contact the combo's Direto plays.
    private static final String FIST_RUN = "soco.dash";
    // At most this many ticks closing in on a latched target before the hit lands anyway.
    private static final int CLOSE_TICKS = 4;
    // How much further than the settle spot the target may be and still be hit when the closing runs out.
    private static final double REACH_SLACK = 1.6;

    private DashAttack() {
    }

    // Built on each use so the cooldown follows the file.
    public static Ability ability() {
        return new Ability(DashAtaqueSpec.get().recargaTicks(), 0, DashAttack::use);
    }

    private static boolean use(LivingEntity attacker, ServerLevel level) {
        if (AirFight.active(attacker)) {
            // the combat flight: the long homing ki dash
            return AirFight.dash(attacker, level);
        }
        if (!Movement.free(attacker)) {
            return false;
        }
        DashAtaqueSpec spec = DashAtaqueSpec.get();
        PowerData data = attacker.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        int ticks = Math.max(1, spec.duracaoMaxTicks());
        data.busyTicks = ticks + 1;
        Vec3[] dir = {Combat.flatLook(attacker)};
        boolean sword = SwordArts.held(attacker);
        boolean sukuna = com.starkinhon.battlegroundsmod.power.powers.sukuna.SukunaMelee.active(attacker);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(attacker, new ModPayloads.PlaySkillAnimation(attacker.getId(),
                sword ? SwordArts.DASH_RUN : sukuna ? com.starkinhon.battlegroundsmod.power.powers.sukuna.SukunaMelee.DASH_POSE : FIST_RUN, false));
        if (sukuna) {
            // Sukuna: the left hand slashes flat on the way out; the Dismantle gets there before he does.
            ComboSpec combo = ComboSpec.get();
            com.starkinhon.battlegroundsmod.power.powers.sukuna.SukunaMelee.dashCut(attacker, latchTarget(attacker, data, spec),
                    (float) (combo.golpe(spec.golpeDoCombo()).dano() * spec.golpe().multiplicadorDano()) * Melee.multiplier(attacker));
        }
        if (sword) {
            SwordArts.color(attacker);
        }
        SkillSounds.play(level, spec.sons(), "uso", 0, ticks, onde -> attacker.position(), List.of());
        Fx.effects(level, SKILL, false, "uso", attacker.position().add(0, 1, 0), dir[0]);
        // Who the slide latched onto, and for how many ticks it has been closing in on them.
        LivingEntity[] latched = {null};
        int[] closing = {0};
        Tasks.add(age -> {
            if (!attacker.isAlive() || data.interrupts != interrupts || Freeze.isFrozen(attacker) || !Stun.canAttack(attacker)) {
                stop(attacker, data, false);
                return true;
            }
            if (latched[0] == null) {
                latched[0] = latchTarget(attacker, data, spec);
                if (latched[0] != null && SwordArts.held(attacker)) {
                    // The sword goes through them on its own run (SwordArts.dashCut).
                    SwordArts.dashCut(attacker, latched[0], spec);
                    return true;
                }
            }
            if (latched[0] != null) {
                LivingEntity target = latched[0];
                if (!target.isAlive() || !Combat.isTarget(target, attacker)) {
                    stop(attacker, data, true);
                    return true;
                }
                // Closing in by speed alone (no teleport, Stark 2026-12-02): it keeps running and settles in front of them.
                Vec3 spot = frontOf(attacker, target, spec);
                data.busyTicks = Math.max(data.busyTicks, 2);
                double left = Glide.towards(attacker, spot, spec.velocidade());
                attacker.resetFallDistance();
                trail(level, attacker, dir[0], spec, age);
                if (left <= Glide.ARRIVED || closing[0]++ >= CLOSE_TICKS || stuck(attacker, spot)) {
                    if (attacker.distanceTo(target) <= target.getBbWidth() * 0.5 + spec.distanciaGrudar() + REACH_SLACK) {
                        stick(attacker, target, spec);
                    } else {
                        stop(attacker, data, true);
                    }
                    return true;
                }
                return false;
            }
            if (age >= ticks) {
                stop(attacker, data, true);
                return true;
            }
            // Steers towards the aim a bit each tick, so the slide bends smoothly.
            Vec3 want = Combat.flatLook(attacker);
            Vec3 turned = dir[0].lerp(want, Mth.clamp(spec.curva(), 0, 1));
            if (turned.lengthSqr() > 1.0E-4) {
                dir[0] = turned.normalize();
            }
            Vec3 velocity = dir[0].scale(spec.velocidade());
            attacker.setDeltaMovement(velocity.x, Math.min(attacker.getDeltaMovement().y, 0.1), velocity.z);
            attacker.hurtMarked = true;
            com.starkinhon.battlegroundsmod.power.powers.opm.Opm.own(attacker);
            attacker.resetFallDistance();
            trail(level, attacker, dir[0], spec, age);
            return false;
        });
        return true;
    }

    // Whoever the fighter fights, from a bit further away; else the closest one right in front.
    private static LivingEntity latchTarget(LivingEntity attacker, PowerData data, DashAtaqueSpec spec) {
        if (data.foughtId >= 0 && attacker.level().getEntity(data.foughtId) instanceof LivingEntity fought && Combat.isTarget(fought, attacker)
                && fought.distanceTo(attacker) <= spec.raioGrudarAlvo() && attacker.hasLineOfSight(fought)) {
            return fought;
        }
        Vec3 look = Combat.flatLook(attacker);
        return Combat.inRadius(Combat.level(attacker), Combat.center(attacker), spec.raioGrudar() + 1, attacker).stream()
                .filter(e -> e.distanceTo(attacker) <= spec.raioGrudar())
                .filter(e -> {
                    Vec3 to = e.position().subtract(attacker.position());
                    Vec3 flat = new Vec3(to.x, 0, to.z);
                    return flat.lengthSqr() < 0.25 || flat.normalize().dot(look) > 0.2;
                })
                .filter(attacker::hasLineOfSight)
                .min(Comparator.comparingDouble(e -> e.distanceTo(attacker)))
                .orElse(null);
    }

    // Where the slide settles: in front of the target, on the side it came from.
    private static Vec3 frontOf(LivingEntity attacker, LivingEntity target, DashAtaqueSpec spec) {
        Vec3 away = attacker.position().subtract(target.position());
        Vec3 flat = new Vec3(away.x, 0, away.z);
        flat = flat.lengthSqr() < 1.0E-4 ? Combat.flatLook(target) : flat.normalize();
        return target.position().add(flat.scale(target.getBbWidth() * 0.5 + spec.distanciaGrudar()));
    }

    // A wall (or anything solid) between them and the spot: the slide can't get any closer.
    private static boolean stuck(LivingEntity attacker, Vec3 spot) {
        Vec3 gap = spot.subtract(attacker.position());
        Vec3 step = new Vec3(gap.x, 0, gap.z);
        if (step.lengthSqr() < 1.0E-4) {
            return false;
        }
        step = step.normalize().scale(Math.min(0.5, step.length()));
        return !attacker.level().noCollision(attacker, attacker.getBoundingBox().move(step));
    }

    // Lands the hit where the slide settled. It keeps a part of its speed (Glide.ease), so it slides into the blow
    // instead of stopping dead. Mobs turn to face the target; a player's camera is left alone.
    private static void stick(LivingEntity attacker, LivingEntity target, DashAtaqueSpec spec) {
        PowerData data = attacker.getData(ModAttachments.POWER);
        data.busyTicks = 0;
        if (!(attacker instanceof ServerPlayer)) {
            Vec3 look = Combat.center(target).subtract(attacker.getEyePosition());
            float yRot = (float) (Mth.atan2(-look.x, look.z) * Mth.RAD_TO_DEG);
            float xRot = (float) (-Mth.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z)) * Mth.RAD_TO_DEG);
            attacker.setYRot(yRot);
            attacker.setXRot(xRot);
            attacker.setYHeadRot(yRot);
            attacker.setYBodyRot(yRot);
        }
        Glide.ease(attacker);
        com.starkinhon.battlegroundsmod.power.powers.opm.Opm.own(attacker);

        ComboSpec combo = ComboSpec.get();
        int step = Math.floorMod(spec.golpeDoCombo(), combo.golpes().size());
        ComboSpec.Golpe base = combo.golpe(step);
        DashAtaqueSpec.Golpe hit = spec.golpe();
        ComboSpec.Golpe golpe = new ComboSpec.Golpe(base.nome(), base.dano() * hit.multiplicadorDano(), hit.empurrao(), hit.subida(), 0,
                hit.stunTicks(), hit.hitstopTicks(), hit.tremor(), base.recuperacaoTicks(), "dash", onContact(base.tempo()), base.animacao());
        Melee.strike(attacker, target, step, golpe, () -> {
            ServerLevel level = Combat.level(attacker);
            Vec3 at = Combat.center(target);
            SkillSounds.play(level, spec.sons(), "golpe", 0, 0, onde -> "alvo".equals(onde) ? at : attacker.position(), List.of());
            Fx.effects(level, SKILL, false, "golpe", at, Combat.flatLook(attacker));
        });
    }

    // The slide itself was the wind-up: the hit lands the moment it reaches them, before they can swing back.
    private static AnimationSpec.Tempo onContact(AnimationSpec.Tempo tempo) {
        return new AnimationSpec.Tempo(0, tempo.duracaoTicks(), tempo.preparoTicks(), tempo.quedaTicks(), tempo.fracoTicks());
    }

    private static void stop(LivingEntity attacker, PowerData data, boolean slowDown) {
        data.busyTicks = 0;
        if (slowDown && attacker.isAlive()) {
            Glide.ease(attacker);
            com.starkinhon.battlegroundsmod.power.powers.opm.Opm.own(attacker);
        }
    }

    // The slide's look (combat/PunchFx TRAIL, every tick): a vapor cone tinted with the soul in front of the body, soul
    // flames behind it and dust at the feet; plus the file's "rastro" vfx every few ticks.
    private static void trail(ServerLevel level, LivingEntity attacker, Vec3 dir, DashAtaqueSpec spec, int age) {
        PunchFx.follow(level, PunchFx.TRAIL, attacker, dir, Melee.fistColor(attacker), 0);
        DashAtaqueSpec.Rastro rastro = spec.rastro();
        if (rastro.rastroACadaTicks() > 0 && age % rastro.rastroACadaTicks() == 0) {
            Fx.effects(level, SKILL, false, "rastro", Combat.center(attacker), dir);
        }
    }
}
