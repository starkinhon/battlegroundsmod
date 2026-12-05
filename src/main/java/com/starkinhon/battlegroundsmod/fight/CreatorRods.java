// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.fight;

import com.starkinhon.battlegroundsmod.item.CreatorRodItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

// What a creator rod's click does (item/CreatorRodItem, read on the client by client/CreatorRodInput).
// button: 0 left, 1 right, 2 middle. target: the entity aimed at (up to 64 blocks), or none.
public final class CreatorRods {
    private static final double MAX_DISTANCE = 80;

    private CreatorRods() {
    }

    public static void click(ServerPlayer player, int button, int entityId) {
        if (!(player.getMainHandItem().getItem() instanceof CreatorRodItem rod)) {
            return;
        }
        if (!player.isCreative() && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.denied").withStyle(ChatFormatting.RED), true);
            return;
        }
        Entity aimed = entityId >= 0 ? player.serverLevel().getEntity(entityId) : null;
        LivingEntity target = aimed instanceof LivingEntity living && living != player && living.isAlive()
                && player.distanceToSqr(living) <= MAX_DISTANCE * MAX_DISTANCE ? living : null;
        switch (rod.kind()) {
            case KILL -> {
                if (target != null && button != 2) {
                    kill(player, target);
                }
            }
            case HEAL -> {
                LivingEntity who = target != null ? target : button == 1 ? player : null;
                if (who != null && button != 2) {
                    heal(player, who);
                }
            }
            case CLEAR -> {
                LivingEntity who = target != null ? target : button == 1 ? player : null;
                if (who != null && button != 2) {
                    clear(player, who);
                }
            }
            case PACIFIC -> {
                if (target instanceof Mob mob && button != 2) {
                    pacify(player, mob);
                }
            }
            case TEAM -> {
                if (button == 2) {
                    TeamFight.start(player);
                } else if (target instanceof Mob mob) {
                    TeamFight.pick(player, mob, button == 0);
                } else if (button == 1 && player.isShiftKeyDown()) {
                    TeamFight.clear(player);
                }
            }
        }
    }

    // Kills even a boss in a phase or an alma divina: the kill damage first (drops and death scenes as usual), then the
    // life to zero, then gone.
    private static void kill(ServerPlayer player, LivingEntity target) {
        Component name = target.getDisplayName();
        fx(target, ParticleTypes.SOUL, SoundEvents.WITHER_SHOOT, 0.6f);
        DamageSource source = target.damageSources().genericKill();
        target.kill();
        if (target.isAlive() && !target.isRemoved()) {
            target.setHealth(0);
            if (target.isDeadOrDying()) {
                target.die(source);
            } else {
                target.discard();
            }
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.killed", name).withStyle(ChatFormatting.DARK_RED), true);
    }

    private static void heal(ServerPlayer player, LivingEntity target) {
        target.setHealth(target.getMaxHealth());
        target.clearFire();
        if (target instanceof ServerPlayer healed) {
            healed.getFoodData().setFoodLevel(20);
            healed.getFoodData().setSaturation(20);
        }
        fx(target, ParticleTypes.HEART, SoundEvents.PLAYER_LEVELUP, 1.6f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.healed", target.getDisplayName())
                .withStyle(ChatFormatting.GREEN), true);
    }

    private static void clear(ServerPlayer player, LivingEntity target) {
        target.removeAllEffects();
        fx(target, ParticleTypes.END_ROD, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.cleared", target.getDisplayName())
                .withStyle(ChatFormatting.AQUA), true);
    }

    private static void pacify(ServerPlayer player, Mob mob) {
        boolean calm = Pacific.toggle(mob);
        fx(mob, calm ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER, calm ? SoundEvents.NOTE_BLOCK_CHIME.value()
                : SoundEvents.NOTE_BLOCK_BASS.value(), calm ? 1.4f : 0.8f);
        player.displayClientMessage(Component.translatable(calm ? "message.soulsbattlegrounds.creator_rod.calm"
                : "message.soulsbattlegrounds.creator_rod.wild", mob.getDisplayName())
                .withStyle(calm ? ChatFormatting.AQUA : ChatFormatting.GOLD), true);
    }

    private static void fx(LivingEntity target, ParticleOptions particle, SoundEvent sound, float pitch) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(particle, target.getX(), target.getY(0.5), target.getZ(), 16,
                target.getBbWidth() * 0.5, target.getBbHeight() * 0.4, target.getBbWidth() * 0.5, 0.05);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), sound, SoundSource.PLAYERS, 1f, pitch);
    }
}
