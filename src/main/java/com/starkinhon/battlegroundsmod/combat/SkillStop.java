// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.Map;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The sounds and effects of a move belong to whoever made it (Tasks.owner()). When that move is cut off (stunned out of
// it, sealed, the caster died, the Domain shattered) stop() silences what is still playing on every client, drops the
// sounds still scheduled, and fades its effects out, so nothing keeps going after the move itself is gone.
public final class SkillStop {
    // Same reach as the effects (Fx), so every client that got them also gets the stop.
    private static final double REACH_SQR = 448 * 448;
    // Goes up on each stop: a sound scheduled before the stop (SkillSounds) sees it changed and does not play.
    private static final Map<Entity, Integer> EPOCH = new WeakHashMap<>();

    private SkillStop() {
    }

    public static int epoch(Entity owner) {
        return owner == null ? 0 : EPOCH.getOrDefault(owner, 0);
    }

    // A Domain's own sounds, kept apart from its caster's moves: a stun on Gojo inside his open domain cuts the move he
    // was making, not the domain's tunnel or void (they stop only with the domain itself, stopDomain). On the clients they
    // are held under domainKey(owner) in place of the owner's id.
    private static final Map<Entity, Integer> DOMAIN_EPOCH = new WeakHashMap<>();

    public static int domainKey(Entity owner) {
        return -2 - owner.getId();
    }

    public static int domainEpoch(Entity owner) {
        return owner == null ? 0 : DOMAIN_EPOCH.getOrDefault(owner, 0);
    }

    // The domain of owner is over (closed, shattered, taken over) or held still: what it still has playing fades out on
    // every client and what it still had scheduled never plays.
    public static void stopDomain(LivingEntity owner) {
        if (!(owner.level() instanceof ServerLevel level)) {
            return;
        }
        DOMAIN_EPOCH.merge(owner, 1, Integer::sum);
        ModPayloads.StopOwnerFx payload = new ModPayloads.StopOwnerFx(domainKey(owner));
        for (ServerPlayer player : level.players()) {
            if (player == owner || player.distanceToSqr(owner) < REACH_SQR) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    // Sounds that end on their own terms (a charge let go early, a meteor shot down), apart from everything else their owner
    // is doing: play them under a newKey() with sound(level, key, ...), then stopKey to fade just those out.
    private static int lastKey = Integer.MIN_VALUE;

    public static int newKey() {
        // Far below any domainKey; wraps long before reaching them.
        lastKey = lastKey > Integer.MIN_VALUE + 1_000_000 ? Integer.MIN_VALUE : lastKey + 1;
        return lastKey;
    }

    // Same, for what goes away by itself (a disc flying off): it takes longer to fade out (SkillAudio).
    private static final int FIRST_SLOW = Integer.MIN_VALUE + 2_000_000;
    private static final int LAST_SLOW = Integer.MIN_VALUE + 3_000_000;
    private static int lastSlow = FIRST_SLOW;

    public static int newSlowKey() {
        lastSlow = lastSlow < LAST_SLOW ? lastSlow + 1 : FIRST_SLOW;
        return lastSlow;
    }

    public static boolean slow(int key) {
        return key >= FIRST_SLOW && key <= LAST_SLOW;
    }

    public static void stopKey(ServerLevel level, int key) {
        ModPayloads.StopOwnerFx payload = new ModPayloads.StopOwnerFx(key);
        for (ServerPlayer player : level.players()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    public static void stop(LivingEntity owner) {
        if (!(owner.level() instanceof ServerLevel level)) {
            return;
        }
        EPOCH.merge(owner, 1, Integer::sum);
        ModPayloads.StopOwnerFx payload = new ModPayloads.StopOwnerFx(owner.getId());
        for (ServerPlayer player : level.players()) {
            if (player == owner || player.distanceToSqr(owner) < REACH_SQR) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    // A dead fighter's moves are over: their sounds and effects too. A player's move is cut off like a stun would
    // (interrupts++, so the move's own task stops and cleans up, its pose cleared on every client) and the guard drops;
    // otherwise the pose of the move they died in stayed on the body after the respawn (same entity id), until another
    // move replaced it.
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!event.isCanceled() && !entity.level().isClientSide()) {
            com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.onDeath(entity, event.getSource());
            if (entity instanceof ServerPlayer) {
                Defense.stop(entity);
                // what they were eating too: vanilla keeps the bite going after the death, and a Senzu finished then
                // was spent on the corpse (Stark 2026-12-25)
                entity.stopUsingItem();
                com.starkinhon.battlegroundsmod.power.PowerLogic.interrupt(entity);
            } else {
                stop(entity);
            }
        }
    }

    // Plays sound for owner's move at pos, to everyone who would hear it (vanilla's reach: 16 blocks, more when louder).
    public static void sound(ServerLevel level, Entity owner, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        sound(level, owner.getId(), pos, sound, volume, pitch);
    }

    // Same, held on the clients under key (an owner's id, or a domainKey).
    public static void sound(ServerLevel level, int key, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        ResourceLocation id = id(sound);
        double range = sound.getRange(volume);
        ModPayloads.OwnedSound payload = new ModPayloads.OwnedSound(key, id, pos, volume, pitch, false, level.getRandom().nextLong());
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos) < range * range) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    // Like sound, but skipping the players in skip (owner may be null: then it cannot be cut off).
    public static void sound(ServerLevel level, Entity owner, Vec3 pos, SoundEvent sound, float volume, float pitch,
            java.util.Collection<ServerPlayer> skip) {
        sound(level, owner, owner == null ? 0 : owner.getId(), pos, sound, volume, pitch, skip);
    }

    // Same, held on the clients under key (an owner's id, or a domainKey).
    public static void sound(ServerLevel level, Entity owner, int key, Vec3 pos, SoundEvent sound, float volume, float pitch,
            java.util.Collection<ServerPlayer> skip) {
        ResourceLocation id = id(sound);
        double range = sound.getRange(volume);
        for (ServerPlayer player : level.players()) {
            if (skip.contains(player) || player.distanceToSqr(pos) >= range * range) {
                continue;
            }
            if (owner instanceof LivingEntity) {
                PacketDistributor.sendToPlayer(player, new ModPayloads.OwnedSound(key, id, pos, volume, pitch, false,
                        level.getRandom().nextLong()));
            } else {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
                        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), net.minecraft.sounds.SoundSource.PLAYERS, pos.x, pos.y,
                        pos.z, volume, pitch, level.getRandom().nextLong()));
            }
        }
    }

    // For player's ears only, with no distance ("tela" in the skill files).
    public static void screenSound(ServerPlayer player, Entity owner, SoundEvent sound, float volume, float pitch) {
        screenSound(player, owner.getId(), sound, volume, pitch);
    }

    public static void screenSound(ServerPlayer player, int key, SoundEvent sound, float volume, float pitch) {
        PacketDistributor.sendToPlayer(player, new ModPayloads.OwnedSound(key, id(sound), player.getEyePosition(), volume, pitch, true,
                player.getRandom().nextLong()));
    }

    private static ResourceLocation id(SoundEvent sound) {
        ResourceLocation id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        return id != null ? id : sound.getLocation();
    }
}
