// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers;

import java.util.Arrays;
import java.util.List;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonFormSkill;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.YoruNoMiya;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import com.starkinhon.battlegroundsmod.combat.SwordArts;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// O Demonio da Lua (Kokushibo), Moon Breathing. Kit (Stark, 2026-11-07): Z, X, C and B the 1st, 2nd, 3rd and 5th Forms,
// V the 6th (the last form of the standard kit, the biggest and most destructive). All five look exactly as the pages Stark
// approved (forja/kokushibo-formas/).
// The stretched sword (Stark, 2026-11-08): a key of its own (H) stretches the sword and puts the awakened forms on the same
// keys, Z 7th, X 8th, C 9th, B 10th, V 14th, and Shift + V the 16th (the last and strongest, homing); pressed again, the
// sword comes back and so does the normal kit. Shift + V does nothing new with the normal sword: it is just V, the same 6th
// with the same cooldown (key), as Shift on any key without a variant (bug 2026-12-03: it ran the 6th on its own cooldown,
// so the 6th went twice in a row).
public final class MoonDemon {
    public static final String ID = "moon_demon";
    // Between two stretches of the sword, so the key can't be spammed.
    private static final int STRETCH_COOLDOWN = 20;

    // The awakened kit is the strong side, so it waits long (Stark, 2026-11-08): 7th 15 s, 8th 10 s, 9th 15 s, 10th as it
    // was, 14th 30 s, 16th 40 s; and any of them locks all the others for AWAKENED_LOCK, so they can't be chained.
    // The 14th (plain V) also gets him out of a beating, a big defence as much as an attack, as the 2nd and 5th do.
    public static final int AWAKENED_LOCK = 30;
    private static final Ability SEVENTH = new Ability(600, 0, MoonFormSkill::seventh);
    private static final Ability EIGHTH = new Ability(500, 0, MoonFormSkill::eighth);
    private static final Ability NINTH = new Ability(600, 0, MoonFormSkill::ninth);
    private static final Ability FOURTEENTH = new Ability(1200, 0, MoonFormSkill::fourteenth).asBeatenCounter();
    private static final Ability TENTH = new Ability(600, 0, MoonFormSkill::tenth);
    private static final Ability SIXTEENTH = new Ability(1800, 0, MoonFormSkill::sixteenth);

    private MoonDemon() {
    }

    public static void init() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(MoonDemon::onPlayerTick);
    }

    // The awakening lives only with his sword in the main hand (Stark, 2026-11-26): stretched and the sword leaves the
    // main hand (another slot, dropped, thrown, put away), the sword comes back at once and so does the normal kit.
    // Only players: the boss holds no item and stretches by his own phase (KokushiboEntity).
    private static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        if (!data.moonSword || !ID.equals(data.power) || !player.isAlive()) {
            return;
        }
        net.minecraft.world.item.Item weapon = com.starkinhon.battlegroundsmod.power.WeaponSkills.missingForStretch(player);
        if (weapon != null) {
            shrink(player, data);
            player.displayClientMessage(com.starkinhon.battlegroundsmod.power.WeaponSkills.message(weapon), true);
        }
    }

    public static Power create() {
        return new Power(ID, 0x9B4DCA, 1.1f, List.of(
                new Ability(200, 0, YoruNoMiya::use),
                new Ability(300, 0, MoonFormSkill::second).asBeatenCounter(),
                new Ability(400, 0, MoonFormSkill::third),
                new Ability(900, 0, MoonFormSkill::sixth),
                new Ability(500, 0, MoonFormSkill::fifth).asBeatenCounter()),
                // Shift + V: the 16th with the sword stretched (see swap)
                Arrays.asList(null, null, null, SIXTEENTH));
    }

    public static boolean stretched(LivingEntity who) {
        return who != null && who.getData(ModAttachments.POWER).moonSword;
    }

    // The move one of his keys runs now: the awakened form with the sword stretched, else the normal one.
    public static Ability swap(LivingEntity caster, Power power, int slot, Ability normal) {
        if (power == null || !ID.equals(power.id())) {
            return normal;
        }
        boolean stretched = stretched(caster);
        if (!stretched) {
            // the 16th waits for the stretched sword: nothing on that slot (a player's Shift + V already went to V, key)
            return slot == PowerData.SLOT_SHIFT_ULT ? null : normal;
        }
        return switch (slot) {
            case 0 -> SEVENTH;
            case 1 -> EIGHTH;
            case 2 -> NINTH;
            case PowerData.SLOT_ULT -> FOURTEENTH;
            case PowerData.SLOT_EXTRA -> TENTH;
            case PowerData.SLOT_SHIFT_ULT -> SIXTEENTH;
            default -> normal;
        };
    }

    // The slot a key press of his really uses: Shift + V with the normal sword is plain V (its slot, its cooldown).
    public static int key(LivingEntity who, Power power, int slot) {
        return slot == PowerData.SLOT_SHIFT_ULT && power != null && ID.equals(power.id()) && !stretched(who)
                ? PowerData.SLOT_ULT : slot;
    }

    // After a move of his: with the sword stretched, every other skill key waits AWAKENED_LOCK (the base fighting doesn't).
    public static void lockOthers(LivingEntity caster, Power power, int used) {
        if (power == null || !ID.equals(power.id()) || !stretched(caster)) {
            return;
        }
        PowerData data = caster.getData(ModAttachments.POWER);
        for (int i = 0; i < data.cooldowns.length; i++) {
            if (i != used && !PowerLogic.isBaseAttack(i)) {
                data.cooldowns[i] = Math.max(data.cooldowns[i], AWAKENED_LOCK);
            }
        }
    }

    // The name a slot shows (the awakened form's with the sword stretched).
    public static Component abilityName(Power power, Player who, int slot) {
        if (power == null || !ID.equals(power.id())) {
            return power == null ? Component.empty() : power.abilityName(slot);
        }
        boolean stretched = stretched(who);
        if (!stretched) {
            return power.abilityName(key(who, power, slot));
        }
        int index = switch (slot) {
            case 0 -> 0;
            case 1 -> 1;
            case 2 -> 2;
            case PowerData.SLOT_ULT -> 3;
            case PowerData.SLOT_EXTRA -> 4;
            case PowerData.SLOT_SHIFT_ULT -> 8;
            default -> -1;
        };
        return index < 0 ? power.abilityName(slot) : Component.translatable("ability." + BattlegroundsMod.MODID + "." + ID + ".awakened." + index);
    }

    // The H key: the sword stretches (the flesh swells and grows its three blades) or comes back.
    public static void stretch(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        if (!ID.equals(data.power) || !player.isAlive()) {
            return;
        }
        long now = player.level().getGameTime();
        if (now - data.moonSwordAt < STRETCH_COOLDOWN) {
            return;
        }
        if (!data.moonSword) {
            // Stretching it needs the sword in the main hand (WeaponSkills); putting it back never does.
            net.minecraft.world.item.Item weapon = com.starkinhon.battlegroundsmod.power.WeaponSkills.missingForStretch(player);
            if (weapon != null) {
                player.displayClientMessage(com.starkinhon.battlegroundsmod.power.WeaponSkills.message(weapon), true);
                return;
            }
        }
        data.moonSwordAt = now;
        data.moonSword = !data.moonSword;
        if (data.moonSword) {
            SubCommon.sound(player.serverLevel(), player.position(), ModSounds.KOKUSHIBO_ALONGAR.get(), 1.8f, 1.0f);
        } else {
            SubCommon.sound(player.serverLevel(), player.position(), SoundEvents.SLIME_BLOCK_PLACE, 1.4f, 0.7f);
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.moon_sword." + (data.moonSword ? "on" : "off"))
                .withStyle(s -> s.withColor(data.moonSword ? 0xC9A2FF : 0xE8C26A)), true);
        PowerLogic.sync(player);
        // the sword out of the sheath, so everyone sees it stretch (or shrink back) in his hand
        PowerLogic.enterCombat(player);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.SwordFx(SwordArts.FX_MOON_STRETCH, player.getId(),
                player.position(), Vec3.ZERO, data.moonSword ? 1 : 0, 0));
    }

    // The sword comes back by itself (it left the main hand): the same shrink as pressing H again, without going into
    // combat (no sheath drawn) and counting as a press, so H can't stretch it again on the same tick.
    private static void shrink(ServerPlayer player, PowerData data) {
        data.moonSword = false;
        data.moonSwordAt = player.level().getGameTime();
        SubCommon.sound(player.serverLevel(), player.position(), SoundEvents.SLIME_BLOCK_PLACE, 1.4f, 0.7f);
        PowerLogic.sync(player);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.SwordFx(SwordArts.FX_MOON_STRETCH, player.getId(),
                player.position(), Vec3.ZERO, 0, 0));
    }
}
