// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.shenlong;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.SoulSync;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.universe.EnergyControl;
import com.starkinhon.battlegroundsmod.universe.ReverseCurse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// The wishes of the remake (Stark 2026-12-04: "só presta a do tier e um pouco a dos senzu, tem q meter umas opção mais
// pica, agora que o mod ja ta insanamente mais completo"). Each one that can't do anything for this player gives what
// "Poder" gives instead (powerOrSenzu), so a wish is never wasted.
public final class Wishes {
    // "Vida eterna": the next death does not happen (one, kept until it is used, logging out too).
    public static final String ETERNAL = "souls_vida_eterna";
    private static final String ETERNAL_SAFE = "souls_vida_eterna_ate";
    private static final int ETERNAL_SAFE_TICKS = 60;
    // "Poder do Dragão Eterno": until this game time, cooldowns run twice as fast and stamina is not spent. Not kept
    // through a death (the persistent data stays with the dead body).
    public static final String DRAGON = "souls_poder_dragao_ate";
    public static final int DRAGON_TICKS = 20 * 60 * 5;
    // "Ensinar as técnicas": the Teleporte without the five challenges (movement/Movement.teleportUnlocked).
    public static final String TELEPORT = "teleporte";
    // "Desafiar um deus": the boss Shenlong brought always gives its soul (SoulBoss.wishFight).
    public static final int SENZUS = 7;

    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1f, 0.82f, 0.22f), 1.3f);
    private static final DustParticleOptions GOLD_PALE = new DustParticleOptions(new Vector3f(1f, 0.95f, 0.6f), 0.8f);

    private Wishes() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, false, LivingDeathEvent.class, Wishes::onDeath);
        NeoForge.EVENT_BUS.addListener(Wishes::onDamage);
        NeoForge.EVENT_BUS.addListener(Wishes::onTick);
    }

    // ---------------- the fallback: what "Poder" gives ----------------

    public static void powerOrSenzu(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        double rest = Progression.cost(data.tier) - data.poder;
        if (rest <= 0 || !Progression.on(player)) {
            give(player, new ItemStack(ModItems.SENZU.get(), SENZUS));
        } else {
            Progression.add(player, rest);
        }
    }

    static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // ---------------- "Despertar o potencial oculto" ----------------

    // The soul on the player wakes its whole kit at once, ult included. A kit already whole (or no soul): "Poder".
    public static void awaken(ServerPlayer player) {
        Power power = Powers.get(player.getData(ModAttachments.POWER).power);
        if (power == null || SoulSync.skills(power).isEmpty()
                || SoulSync.get(player, power.id()).awake().containsAll(SoulSync.skills(power))) {
            powerOrSenzu(player);
            return;
        }
        SoulSync.completeAll(player, power);
        SoulSync.kitMoment(player, power);
    }

    // ---------------- "Vida eterna" ----------------

    // A second one is no use (it is one death, kept): "Poder" then.
    public static void eternalLife(ServerPlayer player) {
        if (player.getPersistentData().getBoolean(ETERNAL)) {
            powerOrSenzu(player);
            return;
        }
        player.getPersistentData().putBoolean(ETERNAL, true);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.vida_eterna.tem")
                .withStyle(s -> s.withColor(0xFFD23A)), false);
    }

    public static boolean hasEternalLife(ServerPlayer player) {
        return player.getPersistentData().getBoolean(ETERNAL);
    }

    // The death that would happen: he stands up with half his life and 3 s nothing can touch him. Not in a Dungeon run
    // (its own lives) or the introduction, and not against /kill and the void's kill (bypasses invulnerability).
    // After the Izanami (HIGHEST): a death it already held never gets here.
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !hasEternalLife(player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || com.starkinhon.battlegroundsmod.challenge.Dungeon.inRun(player)
                || com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
            return;
        }
        event.setCanceled(true);
        player.getPersistentData().remove(ETERNAL);
        player.setHealth(player.getMaxHealth() * 0.5f);
        player.clearFire();
        player.fallDistance = 0;
        player.getPersistentData().putLong(ETERNAL_SAFE, player.serverLevel().getGameTime() + ETERNAL_SAFE_TICKS);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true));
        ServerLevel level = player.serverLevel();
        Vec3 at = player.position();
        level.sendParticles(GOLD, at.x, at.y + 1, at.z, 80, 0.6, 1.0, 0.6, 0.02);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, at.x, at.y + 1, at.z, 60, 0.4, 0.8, 0.4, 0.5);
        level.sendParticles(ParticleTypes.FLASH, at.x, at.y + 1, at.z, 1, 0, 0, 0, 0);
        Fx.sound(level, at, SoundEvents.TOTEM_USE, 1f, 1.25f);
        Fx.sound(level, at, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.6f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.vida_eterna.usada")
                .withStyle(s -> s.withColor(0xFFD23A).withBold(true)), true);
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.getPersistentData().getLong(ETERNAL_SAFE) > player.serverLevel().getGameTime()
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
        }
    }

    // ---------------- "Poder do Dragão Eterno" ----------------

    public static void dragonPower(ServerPlayer player) {
        player.getPersistentData().putLong(DRAGON, player.serverLevel().getGameTime() + DRAGON_TICKS);
        ServerLevel level = player.serverLevel();
        Vec3 at = player.position();
        level.sendParticles(GOLD, at.x, at.y + 1, at.z, 120, 0.8, 1.2, 0.8, 0.05);
        Fx.sound(level, at, SoundEvents.BEACON_POWER_SELECT, 1.2f, 0.8f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.dragao.comeca")
                .withStyle(s -> s.withColor(0xFFD23A).withBold(true)), true);
    }

    public static boolean dragon(net.minecraft.world.entity.LivingEntity entity) {
        return entity instanceof ServerPlayer player && player.getPersistentData().getLong(DRAGON) > player.serverLevel().getGameTime()
                // (the X1 is the same fight for both)
                && !com.starkinhon.battlegroundsmod.challenge.X1.lent(player);
    }

    // The golden aura while it lasts (everyone near sees it), and the line when it ends.
    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 2 != 0) {
            return;
        }
        long until = player.getPersistentData().getLong(DRAGON);
        if (until <= 0) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (until <= now) {
            player.getPersistentData().remove(DRAGON);
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.dragao.fim")
                    .withStyle(s -> s.withColor(0xBFA060)), true);
            Fx.sound(player.serverLevel(), player.position(), SoundEvents.BEACON_DEACTIVATE, 0.8f, 1.2f);
            return;
        }
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        double t = player.tickCount * 0.35;
        for (int i = 0; i < 3; i++) {
            double a = t + i * (Math.PI * 2 / 3), r = 0.55;
            double y = player.getY() + ((player.tickCount * 0.08 + i * 0.6) % 2.0);
            level.sendParticles(GOLD, player.getX() + Math.cos(a) * r, y, player.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        level.sendParticles(GOLD_PALE, player.getX(), player.getY() + 1, player.getZ(), 2, 0.35, 0.6, 0.35, 0);
        if (player.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.2, player.getZ(), 1, 0.3, 0.1, 0.3, 0.02);
        }
        if (player.tickCount % 400 == 0) {
            long left = (until - now) / 20;
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.dragao.resta", left / 60, String.format("%02d", left % 60))
                    .withStyle(s -> s.withColor(0xFFD23A)), true);
        }
    }

    // ---------------- "Ensinar as técnicas" ----------------

    // The Teleporte (without the five challenges) and the Reversão (without the Curandeira). Both known: "Poder".
    public static void teach(ServerPlayer player) {
        List<String> techniques = new ArrayList<>(player.getData(ModAttachments.TECHNIQUES));
        boolean teleport = !techniques.contains(TELEPORT) && !com.starkinhon.battlegroundsmod.movement.Movement.teleportUnlocked(player);
        boolean reverse = !techniques.contains(ReverseCurse.TECHNIQUE);
        if (!teleport && !reverse) {
            powerOrSenzu(player);
            return;
        }
        if (!techniques.contains(TELEPORT)) {
            techniques.add(TELEPORT);
        }
        if (reverse) {
            techniques.add(ReverseCurse.TECHNIQUE);
        }
        player.setData(ModAttachments.TECHNIQUES, List.copyOf(techniques));
        EnergyControl.sync(player);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.technique_learned")
                .withStyle(s -> s.withColor(0xF2C94C).withBold(true))));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.soulsbattlegrounds.wish.tecnicas.sub")));
        player.sendSystemMessage(Component.translatable("message.soulsbattlegrounds.wish.tecnicas.como",
                Component.keybind("key.soulsbattlegrounds.reverse")).withStyle(s -> s.withColor(0xE8E8E8)));
    }

    // ---------------- "Desafiar um deus" ----------------

    // A divine soul of the book this player has not beaten comes down to fight, out here (any of them once all are
    // beaten). The three at the end of the paths are not in the book, so they never come. Beaten: its soul, always.
    public static void god(ServerPlayer player) {
        List<String> gods = new ArrayList<>(), fresh = new ArrayList<>();
        List<String> wins = ChallengeArenas.wins(player);
        for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
            for (ChallengeSpec.Challenge c : universe.desafios()) {
                ResourceLocation key = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, c.id());
                if (!ChallengeArenas.isBoss(c.id()) || !BuiltInRegistries.ENTITY_TYPE.containsKey(key)) {
                    continue;
                }
                gods.add(c.id());
                if (!wins.contains(c.id())) {
                    fresh.add(c.id());
                }
            }
        }
        List<String> pool = fresh.isEmpty() ? gods : fresh;
        if (pool.isEmpty()) {
            powerOrSenzu(player);
            return;
        }
        String pick = pool.get(player.getRandom().nextInt(pool.size()));
        ServerLevel level = player.serverLevel();
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, pick));
        BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().relative(player.getDirection(), 12));
        var entity = type.spawn(level, at, MobSpawnType.EVENT);
        if (entity == null) {
            powerOrSenzu(player);
            return;
        }
        if (entity instanceof SoulBoss boss) {
            boss.wishFight();
        }
        if (entity instanceof Mob mob) {
            mob.setTarget(player);
            mob.setPersistenceRequired();
            com.starkinhon.battlegroundsmod.universe.MissionMobs.mark(mob);
        }
        // lost or run away from, it does not stay by the base for good (Stark 2026-12-04, the second audit)
        com.starkinhon.battlegroundsmod.boss.WorldBossLeash.watch(entity);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(at));
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish.deus.chegou", entity.getDisplayName())
                .withStyle(s -> s.withColor(0xFF5A4A).withBold(true)), false);
    }

    // ---------------- "Tesouro do Rei" ----------------

    private static final String[] WEAPONS = {"lanca_invertida", "miwa_sword", "espada_nichirin"};

    // One rare weapon of the mod (the ones of the rare chests), diamonds and netherite, landing around him.
    public static void kingTreasure(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<ItemStack> loot = new ArrayList<>();
        List<Item> weapons = new ArrayList<>();
        for (String id : WEAPONS) {
            ResourceLocation key = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, id);
            if (BuiltInRegistries.ITEM.containsKey(key)) {
                weapons.add(BuiltInRegistries.ITEM.get(key));
            }
        }
        if (!weapons.isEmpty()) {
            loot.add(new ItemStack(weapons.get(level.getRandom().nextInt(weapons.size()))));
        }
        loot.add(new ItemStack(Items.DIAMOND, 10));
        loot.add(new ItemStack(Items.NETHERITE_INGOT, 3));
        loot.add(new ItemStack(Items.GOLDEN_APPLE, 4));
        for (ItemStack stack : loot) {
            double a = level.getRandom().nextDouble() * Math.PI * 2, r = 0.6 + level.getRandom().nextDouble() * 1.4;
            var e = new net.minecraft.world.entity.item.ItemEntity(level, player.getX() + Math.cos(a) * r, player.getY() + 0.4,
                    player.getZ() + Math.sin(a) * r, stack);
            e.setDeltaMovement(Math.cos(a) * 0.08, 0.28 + level.getRandom().nextDouble() * 0.12, Math.sin(a) * 0.08);
            e.setDefaultPickUpDelay();
            level.addFreshEntity(e);
        }
        level.sendParticles(GOLD, player.getX(), player.getY() + 0.6, player.getZ(), 40, 1.0, 0.4, 1.0, 0.02);
        Fx.sound(level, player.position(), SoundEvents.AMETHYST_CLUSTER_BREAK, 1f, 1.2f);
        Fx.sound(level, player.position(), SoundEvents.PLAYER_LEVELUP, 0.7f, 1.4f);
    }
}
