// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.starkinhon.battlegroundsmod.movement.MovementData;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BattlegroundsMod.MODID);

    // The player's chosen power, energy and ult charge. Kept on death.
    public static final Supplier<AttachmentType<PowerData>> POWER = ATTACHMENT_TYPES.register("power",
            () -> AttachmentType.builder(() -> new PowerData()).serialize(PowerData.CODEC).copyOnDeath().build());

    // Sung Jinwoo's army (power/powers/jinwoo/Arsenal). Saved and kept on death.
    public static final Supplier<AttachmentType<net.minecraft.nbt.CompoundTag>> ARSENAL = ATTACHMENT_TYPES.register("jinwoo_arsenal",
            () -> AttachmentType.builder(() -> new net.minecraft.nbt.CompoundTag()).serialize(net.minecraft.nbt.CompoundTag.CODEC).copyOnDeath().build());

    // Standard moves (dodge, air jump) for any fighter, players and bosses. Not saved.
    public static final Supplier<AttachmentType<MovementData>> MOVEMENT = ATTACHMENT_TYPES.register("movement",
            () -> AttachmentType.builder(() -> new MovementData()).build());

    // The player already went through the playable introduction (intro/Intro), or skipped it. Saved and kept on death.
    public static final Supplier<AttachmentType<Boolean>> INTRO_DONE = ATTACHMENT_TYPES.register("souls_intro_feita",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    // The real character while the introduction runs (intro/Intro): the soul, Sincronia, inventory and place are lent to
    // the scenes and put back at the end, or at the next login after a crash. Same snapshot as the Dungeon's.
    public static final Supplier<AttachmentType<com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup>> INTRO_BACKUP = ATTACHMENT_TYPES.register("intro_backup",
            () -> AttachmentType.builder(() -> com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.EMPTY)
                    .serialize(com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.CODEC).copyOnDeath().build());
    // ... and its game mode (-1 = none saved).
    public static final Supplier<AttachmentType<Integer>> INTRO_GAMEMODE = ATTACHMENT_TYPES.register("intro_gamemode",
            () -> AttachmentType.builder(() -> -1).serialize(Codec.INT).copyOnDeath().build());

    // Ate an Inseto de Alma: hunger bar always full (item/SoulInsectItem). Saved and kept on death.
    // Dedos do Sukuna the player has eaten; the 20th wakes his soul (item/SukunaFingerItem, Stark 2026-11-19).
    public static final Supplier<AttachmentType<Integer>> SUKUNA_FINGERS = ATTACHMENT_TYPES.register("sukuna_fingers",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    // On a chunk: a place made from zero (world/Lugar) was put there when it was made. A world explored before the places came keeps what it had,
    // and its people and signs must not show over it.
    public static final Supplier<AttachmentType<Boolean>> LUGAR = ATTACHMENT_TYPES.register("lugar",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    public static void mark(net.minecraft.world.level.chunk.ChunkAccess chunk) {
        chunk.setData(LUGAR, true);
    }

    public static final Supplier<AttachmentType<Boolean>> SOUL_FED = ATTACHMENT_TYPES.register("soul_fed",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    // The book already told this player they can swap back to any soul they own (power/SoulSwapHint): shown once, the
    // first time the Livro das Almas opens with two souls in hand. Saved and kept on death.
    public static final Supplier<AttachmentType<Boolean>> SOUL_SWAP_HINT = ATTACHMENT_TYPES.register("souls_dica_troca_alma",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    // The souls this player already stole from a boss (power ids): the first time plays the whole soul ceremony, later
    // ones the short version (boss/SoulCeremony). Saved and kept on death.
    public static final Supplier<AttachmentType<java.util.List<String>>> STOLEN_SOULS = ATTACHMENT_TYPES.register("stolen_souls",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // The characters this player beat in their challenge arenas (challenge/ChallengeArenas): their cards are stamped and
    // they spawn in the world. Saved and kept on death.
    // The player's record in each arena, "id:wins:best on Normal:best on Difícil", in seconds, 0 = never (the Livro dos
    // Desafios' best times and medals, Stark 2026-11-13; one time for each mode since 2026-12-27). Old saves have three
    // parts, with the best time counted as Normal. Saved and kept on death.
    public static final Supplier<AttachmentType<java.util.List<String>>> ARENA_RECORDS = ATTACHMENT_TYPES.register("arena_records",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    public static final Supplier<AttachmentType<java.util.List<String>>> ARENA_WINS = ATTACHMENT_TYPES.register("arena_wins",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // The universe the player lives in (challenge/Universes), "" before choosing one, and where they last stood in each.
    public static final Supplier<AttachmentType<String>> UNIVERSE = ATTACHMENT_TYPES.register("universe",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).copyOnDeath().build());
    public static final Supplier<AttachmentType<java.util.Map<String, net.minecraft.core.BlockPos>>> UNIVERSE_POS = ATTACHMENT_TYPES.register("universe_pos",
            () -> AttachmentType.<java.util.Map<String, net.minecraft.core.BlockPos>>builder(() -> java.util.Map.of())
                    .serialize(Codec.unboundedMap(Codec.STRING, net.minecraft.core.BlockPos.CODEC)).copyOnDeath().build());

    // Universe techniques the player learned (universe/Flight "voo"...). They are the player's, so they work everywhere.
    public static final Supplier<AttachmentType<java.util.List<String>>> TECHNIQUES = ATTACHMENT_TYPES.register("techniques",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // Sincronia per soul (power/SoulSync): level, points to spend and the skills awake. Saved and kept on death.
    public static final Supplier<AttachmentType<java.util.Map<String, com.starkinhon.battlegroundsmod.power.SoulSync.Entry>>> SOUL_SYNC = ATTACHMENT_TYPES.register("soul_sync",
            () -> AttachmentType.<java.util.Map<String, com.starkinhon.battlegroundsmod.power.SoulSync.Entry>>builder(() -> java.util.Map.of())
                    .serialize(com.starkinhon.battlegroundsmod.power.SoulSync.MAP_CODEC).copyOnDeath().build());

    // Bosses of the Livro dos Desafios opened by the last SubAlma beaten and not yet shown: the book plays the scene of each
    // one the next time it opens (client/ChallengeScreen, Stark 2026-12-27). Saved and kept on death.
    public static final Supplier<AttachmentType<java.util.List<String>>> OPENED_BOSSES = ATTACHMENT_TYPES.register("opened_bosses",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // Souls won and not yet seen in the Livro das Almas: the next time it opens, each one's page is discovered
    // (client/livro/Descoberta). Saved and kept on death.
    public static final Supplier<AttachmentType<java.util.List<String>>> UNSEEN_SOULS = ATTACHMENT_TYPES.register("unseen_souls",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // The Dungeon (challenge/Dungeon): the real character while a run is on (inventory, soul, tier, where it was), put back at the end
    // of the run or, after a crash, at the next login. Saved and kept on death.
    public static final Supplier<AttachmentType<com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup>> DUNGEON_BACKUP = ATTACHMENT_TYPES.register("dungeon_backup",
            () -> AttachmentType.builder(() -> com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.EMPTY)
                    .serialize(com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.CODEC).copyOnDeath().build());

    // The Dungeon's Modo Caos (power/SkillSwap): the keys of this player that run a skill of ANOTHER soul ("slot:power:slot").
    // Only while a run is on: cleared when it starts and when the real character comes back (Dungeon.putBack). Saved, so a
    // crash in the middle of a run still clears them at the next login with the rest of the run.
    public static final Supplier<AttachmentType<java.util.List<String>>> SKILL_SWAPS = ATTACHMENT_TYPES.register("dungeon_skill_swaps",
            () -> AttachmentType.<java.util.List<String>>builder(() -> java.util.List.of()).serialize(Codec.STRING.listOf()).copyOnDeath().build());

    // Modo X1 (challenge/X1): the real character while the chosen soul is lent, put back when they leave or, if the game closed in
    // the middle, at the next login. X1_EXTRA: what the Backup does not carry (game mode, potion effects, hunger, the Arsenal).
    public static final Supplier<AttachmentType<com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup>> X1_BACKUP = ATTACHMENT_TYPES.register("x1_backup",
            () -> AttachmentType.builder(() -> com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.EMPTY)
                    .serialize(com.starkinhon.battlegroundsmod.challenge.Dungeon.Backup.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<net.minecraft.nbt.CompoundTag>> X1_EXTRA = ATTACHMENT_TYPES.register("x1_extra",
            () -> AttachmentType.builder(() -> new net.minecraft.nbt.CompoundTag()).serialize(net.minecraft.nbt.CompoundTag.CODEC).copyOnDeath().build());

    private ModAttachments() {
    }
}
