// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.challenge.Universes;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Progression;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// What fills the Dragon Ball universe besides its characters (Stark 2026-11-10: "items with a real advantage, fill the
// world, be creative"):
// - its common enemies drop its items now and then: Soldado do Freeza -> Scouter, Saibaman -> Senzu, Soldado da Red
//   Ribbon -> Cápsula Hoi-Poi;
// - the free Esferas wait out in the world, mostly in its biomes (hideFree), and the Radar shows where; now and then an
//   enemy beaten there drops one the player is still missing (SubAlmas more often) (Stark 2026-11-20: "escondidas no
//   mundo + drop raro");
// - with the seven, Shenlong comes and grants one wish (universe/shenlong/ShenlongServer).
public final class DragonBallWorld {
    public static final String UNIVERSE = "dragonball";
    private static final double BALL_CHANCE = 0.01;
    private static final double BALL_CHANCE_SUB = 0.1;

    private DragonBallWorld() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(DragonBallWorld::onDeath);
        NeoForge.EVENT_BUS.addListener(DragonBallWorld::onServerTick);
        // A ball carried by a player who left the game is not lost (Stark 2026-12-04, the audit: on a dedicated server the
        // 3 days ran out overnight and the balls turned to stone): its star waits for them while they are away.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                BallRegistry reg = BallRegistry.get(player.server);
                for (ItemStack stack : carried(player)) {
                    int star = currentStar(reg, stack);
                    if (star > 0) {
                        reg.holder[star - 1] = player.getStringUUID();
                        reg.heldSince[star - 1] = now(player.server);
                        reg.setDirty();
                    }
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                BallRegistry reg = BallRegistry.get(player.server);
                long now = now(player.server);
                for (int i = 0; i < 7; i++) {
                    if (player.getStringUUID().equals(reg.holder[i])) {
                        reg.holder[i] = "";
                        reg.seen[i] = now;
                        reg.setDirty();
                    }
                }
            }
        });
    }

    // Every ball the player keeps somewhere of their own: the inventory, the ender chest and the real character saved while a
    // Dungeon run or the introduction lends another one (those were never "seen", so a long run turned them to stone).
    private static List<ItemStack> carried(ServerPlayer player) {
        List<ItemStack> out = new ArrayList<>();
        java.util.function.Consumer<ItemStack> add = stack -> {
            if (stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem) {
                out.add(stack);
            }
        };
        player.getInventory().items.forEach(add);
        player.getInventory().offhand.forEach(add);
        for (int i = 0; i < player.getEnderChestInventory().getContainerSize(); i++) {
            add.accept(player.getEnderChestInventory().getItem(i));
        }
        player.getData(com.starkinhon.battlegroundsmod.ModAttachments.DUNGEON_BACKUP).items().forEach(add);
        player.getData(com.starkinhon.battlegroundsmod.ModAttachments.INTRO_BACKUP).items().forEach(add);
        return out;
    }

    // The star of a ball that is its star's newest copy, else 0.
    private static int currentStar(BallRegistry reg, ItemStack stack) {
        if (!(stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem ball) || ball.stars() < 1 || ball.stars() > 7) {
            return 0;
        }
        var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        long gen = data != null && data.contains(GEN_TAG) ? data.copyTag().getLong(GEN_TAG) : 0;
        return gen == reg.gen[ball.stars() - 1] ? ball.stars() : 0;
    }

    private static boolean here(Entity entity) {
        return UNIVERSE.equals(UniverseBiomes.universeAt(entity.level(), entity.blockPosition()));
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || !here(victim) || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(victim instanceof Enemy) && !(victim instanceof SoulBoss)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        // the creatures' own drops (Scouter, Senzu, Radar) are in their kit now (animal/dbmob/DbMobMoves.drop)
        boolean sub = victim instanceof SoulBoss boss && Powers.isSub(boss.powerData().power);
        double ball = sub ? BALL_CHANCE_SUB : BALL_CHANCE;
        if (level.getRandom().nextDouble() < ball) {
            List<Item> missing = missing(player);
            List<Integer> available = new ArrayList<>();
            for (Item item : missing) {
                int star = ModItems.DRAGON_BALLS.indexOf(ModItems.DRAGON_BALLS.stream().filter(b -> b.get() == item).findFirst().orElse(null)) + 1;
                if (star >= 1 && !isClaimed(level, star)) {
                    available.add(star);
                }
            }
            if (!available.isEmpty()) {
                int star = available.get(level.getRandom().nextInt(available.size()));
                ItemStack stack = claimBall(level, star);
                if (!stack.isEmpty()) {
                    // its spot out in the world is gone (the Radar stops showing it there)
                    com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.forget(level.getServer(), star);
                    drop(level, victim, stack);
                    Fx.burst(level, ParticleTypes.END_ROD, victim.position().add(0, 1, 0), 30, 0.4, 0.1);
                    Fx.sound(level, victim.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, 1.4f);
                }
            }
        }
    }

    private static void drop(ServerLevel level, LivingEntity victim, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(), stack);
        entity.setDefaultPickUpDelay();
        entity.setGlowingTag(true);
        level.addFreshEntity(entity);
    }

    // By item only: a ball carries its copy number (GEN_TAG), so a bare ItemStack never matches it component for component.
    private static boolean has(ServerPlayer player, Item item) {
        return slotOf(player, item) >= 0;
    }

    // The main inventory slot holding this item (any components), -1 if none.
    public static int slotOf(ServerPlayer player, Item item) {
        var items = player.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).is(item)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean isClaimed(ServerLevel level, int star) {
        if (star < 1 || star > 7) {
            return true;
        }
        return BallRegistry.get(level.getServer()).claimed[star - 1];
    }

    public static boolean tryClaim(ServerLevel level, int star) {
        if (star < 1 || star > 7) {
            return false;
        }
        BallRegistry reg = BallRegistry.get(level.getServer());
        if (reg.claimed[star - 1]) {
            return false;
        }
        reg.claim(star, now(level.getServer()));
        return true;
    }

    // ---------- a lost ball comes back (Stark 2026-11-20, "as duas coisas") ----------
    // Every new ball of a star gets the next copy number (BallRegistry.gen) written on it. A star nobody has seen for
    // LOST_TICKS (3 days of game: in an online player's inventory or on the ground in a loaded chunk) is freed and can
    // drop again; /soul esferas liberar frees them all at once. The old copy is not lost at that point: taken out of a
    // chest before a new one drops it simply holds its star again. Only once a newer copy exists does the old one turn
    // to stone where it is found, so there are never two of the same star.
    public static final String GEN_TAG = "souls_esfera_copia";
    private static final long LOST_TICKS = 3 * 24000L;
    // How long a ball a player left the game with waits for them: 30 Minecraft days of the server running (about 10 h).
    private static final long HOLD_TICKS = 30 * 24000L;
    private static final int CHECK_EVERY = 20;

    // Claims the star and makes its ball (empty when the star is taken).
    public static ItemStack claimBall(ServerLevel level, int star) {
        if (!tryClaim(level, star)) {
            return ItemStack.EMPTY;
        }
        return stamped(level.getServer(), star);
    }

    // The ball of a star just claimed, with the star's current copy number.
    public static ItemStack stamped(MinecraftServer server, int star) {
        ItemStack stack = new ItemStack(ModItems.DRAGON_BALLS.get(star - 1).get());
        long gen = BallRegistry.get(server).gen[star - 1];
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putLong(GEN_TAG, gen));
        return stack;
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    // A ball in an inventory or on the ground, once a second (DragonBallItem): false when a newer copy of its star exists
    // (the caller turns it to stone). A ball with no copy number (from before this, /give, creative) counts as the first
    // copy; in a creative player's hands it is always left alone.
    public static boolean checkBall(ServerLevel level, ItemStack stack, Entity holder) {
        if (!(stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem ball)
                || level.getGameTime() % CHECK_EVERY != 0) {
            return true;
        }
        int star = ball.stars();
        if (star < 1 || star > 7) {
            return true;
        }
        var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        boolean marked = data != null && data.contains(GEN_TAG);
        if (!marked && holder instanceof net.minecraft.world.entity.player.Player p && p.isCreative()) {
            return true;
        }
        BallRegistry reg = BallRegistry.get(level.getServer());
        long gen = marked ? data.copyTag().getLong(GEN_TAG) : 0;
        if (gen != reg.gen[star - 1]) {
            return false;
        }
        reg.seen(star, now(level.getServer()));
        return true;
    }

    // What a stale ball becomes.
    public static ItemStack stone() {
        return new ItemStack(net.minecraft.world.item.Items.STONE);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % RADAR_EVERY == 0) {
            radarTick(server);
        }
        if (server.getTickCount() % 200 != 0) {
            return;
        }
        hideFree(server);
        BallRegistry reg = BallRegistry.get(server);
        long now = now(server);
        // the balls in the online players' ender chests and saved characters count as seen too
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            for (ItemStack stack : carried(player)) {
                int star = currentStar(reg, stack);
                if (star > 0) {
                    reg.seen(star, now);
                }
            }
        }
        for (int i = 0; i < 7; i++) {
            if (!reg.holder[i].isEmpty() && (reg.heldSince[i] <= 0 || reg.heldSince[i] > now)) {
                reg.heldSince[i] = now;     // a reservation saved before the deadline existed: it starts now
                reg.setDirty();
            }
            if (reg.claimed[i] && !reg.holder[i].isEmpty() && now - reg.heldSince[i] > HOLD_TICKS) {
                // a friend who left with it and never came back: the reservation ends, and the usual 3 days start (Stark
                // 2026-12-04, the second audit: one ball kept for good stopped Shenlong for the whole server)
                reg.holder[i] = "";
                reg.seen[i] = now;
                reg.setDirty();
            }
            if (!reg.claimed[i] || !reg.holder[i].isEmpty()) {
                // (a star a player took with them out of the game waits for them)
                continue;
            }
            if (reg.seen[i] <= 0 || reg.seen[i] > now) {
                // a save from before this (or a world whose clock went back): the 3 days start now
                reg.seen[i] = now;
                reg.setDirty();
            } else if (now - reg.seen[i] > LOST_TICKS) {
                reg.claimed[i] = false;
                reg.setDirty();
                com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.info("Esfera de {} estrela(s) sumida há 3 dias: liberada", i + 1);
            }
        }
    }

    // /soul esferas liberar: every star can drop again right away (the old copies, if they come back first, keep theirs).
    public static LiteralArgumentBuilder<CommandSourceStack> ballsCommand() {
        return Commands.literal("esferas").requires(s -> s.hasPermission(2))
                .then(Commands.literal("liberar").executes(context -> {
                    releaseAll(context.getSource().getServer());
                    context.getSource().sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.esferas_liberadas"), true);
                    return 1;
                }));
    }

    public static int claimRandom(ServerLevel level) {
        BallRegistry reg = BallRegistry.get(level.getServer());
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            if (!reg.claimed[i]) {
                free.add(i + 1);
            }
        }
        if (free.isEmpty()) {
            return -1;
        }
        int star = free.get(level.getRandom().nextInt(free.size()));
        reg.claim(star, now(level.getServer()));
        return star;
    }

    public static void releaseAll(MinecraftServer server) {
        BallRegistry reg = BallRegistry.get(server);
        java.util.Arrays.fill(reg.claimed, false);
        java.util.Arrays.fill(reg.holder, "");
        reg.setDirty();
    }

    // Global per-world registry so only one Dragon Ball of each star (1..7) exists at any time.
    private static final class BallRegistry extends SavedData {
        final boolean[] claimed = new boolean[7];
        // the copy number of each star's newest ball, and the game time it was last seen
        final long[] gen = new long[7];
        final long[] seen = new long[7];
        // the player (UUID) who left the game carrying the star's newest ball, "" for none
        final String[] holder = {"", "", "", "", "", "", ""};
        // the game time that player left with it
        final long[] heldSince = new long[7];

        void claim(int star, long now) {
            claimed[star - 1] = true;
            gen[star - 1]++;
            seen[star - 1] = now;
            setDirty();
        }

        // Held again (a freed star whose newest copy came back) and seen now; saved only now and then.
        void seen(int star, long now) {
            int i = star - 1;
            if (!claimed[i]) {
                claimed[i] = true;
                seen[i] = now;
                setDirty();
            } else if (now - seen[i] > 1200 || now < seen[i]) {
                seen[i] = now;
                setDirty();
            }
        }

        static BallRegistry get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(
                    new Factory<>(BallRegistry::new, BallRegistry::load, null), "soulsbattlegrounds_esferas_unicas");
        }

        static BallRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
            BallRegistry reg = new BallRegistry();
            int mask = tag.getInt("mask");
            for (int i = 0; i < 7; i++) {
                reg.claimed[i] = (mask & (1 << i)) != 0;
                reg.gen[i] = tag.getLong("gen" + i);
                reg.seen[i] = tag.getLong("seen" + i);
                reg.holder[i] = tag.getString("holder" + i);
                reg.heldSince[i] = tag.getLong("heldSince" + i);
            }
            return reg;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            int mask = 0;
            for (int i = 0; i < 7; i++) {
                if (claimed[i]) {
                    mask |= (1 << i);
                }
            }
            tag.putInt("mask", mask);
            for (int i = 0; i < 7; i++) {
                tag.putLong("gen" + i, gen[i]);
                tag.putLong("seen" + i, seen[i]);
                tag.putString("holder" + i, holder[i]);
                tag.putLong("heldSince" + i, heldSince[i]);
            }
            return tag;
        }
    }

    // The Esferas the player doesn't carry yet.
    public static List<Item> missing(ServerPlayer player) {
        List<Item> missing = new ArrayList<>();
        for (var ball : ModItems.DRAGON_BALLS) {
            if (!has(player, ball.get())) {
                missing.add(ball.get());
            }
        }
        return missing;
    }

    // ---------- the Radar (Stark 2026-11-20: remake, "principalmente o radar") ----------
    // A free star (nobody holds it, it is not on the ground) waits out in the world: hideFree gives it a spot 300 to 2400
    // blocks from the world spawn, in a Dragon Ball biome when one turns up, never in the sea. It comes down there when
    // someone gets near (ShenlongServer.land), like the balls Shenlong scatters. A star freed by the 3 days or by
    // /soul esferas liberar gets a new spot on the next pass. The Radar in hand shows them: every second the server sends
    // the holder the stars waiting in that dimension, the balls lying on the ground and the ones other players carry
    // (client/DragonRadarHud draws them).
    private static final int RADAR_EVERY = 20;
    private static final int HIDE_MIN = 300, HIDE_MAX = 2400;
    // the first Radar (Bulma) brings one star this close, so the first hunt is a walk
    private static final int FIRST_MIN = 120, FIRST_MAX = 260, FIRST_KEEP = 500;

    private static void hideFree(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BallRegistry reg = BallRegistry.get(server);
        for (int star = 1; star <= 7; star++) {
            if (reg.claimed[star - 1] || com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.waiting(server, star)) {
                continue;
            }
            net.minecraft.core.BlockPos spawn = level.getSharedSpawnPos();
            int[] at = spot(level, spawn.getX(), spawn.getZ(), HIDE_MIN, HIDE_MAX);
            com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.hide(server, level.dimension().location().toString(), at[0], at[1], star);
        }
    }

    // A spot min..max blocks from (cx, cz): in a Dragon Ball biome if one of the tries hits one, else on dry land, else
    // anywhere. Biomes are read from the world generator, so no chunk is loaded.
    private static int[] spot(ServerLevel level, int cx, int cz, int min, int max) {
        var random = level.getRandom();
        int[] land = null, any = null;
        for (int i = 0; i < 48; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = min + random.nextDouble() * (max - min);
            int x = cx + (int) Math.round(Math.cos(a) * d), z = cz + (int) Math.round(Math.sin(a) * d);
            var biome = level.getBiome(new net.minecraft.core.BlockPos(x, level.getSeaLevel() + 4, z));
            if (any == null) {
                any = new int[] {x, z};
            }
            boolean wet = biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN) || biome.is(net.minecraft.tags.BiomeTags.IS_RIVER)
                    || biome.is(net.minecraft.tags.BiomeTags.IS_BEACH) || biome.is(MAR_DO_SUL);
            if (wet) {
                continue;
            }
            if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.DRAGONBALL_BIOMES)) {
                return new int[] {x, z};
            }
            if (land == null) {
                land = new int[] {x, z};
            }
        }
        return land != null ? land : any;
    }

    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> MAR_DO_SUL = net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.BIOME,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.starkinhon.battlegroundsmod.BattlegroundsMod.MODID, "mar_do_sul"));

    // Bulma's Radar (GuidedPath): if no star waits within FIRST_KEEP blocks, one comes to FIRST_MIN..FIRST_MAX blocks away.
    public static void firstRadar(ServerPlayer player) {
        MinecraftServer server = player.server;
        if (player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        hideFree(server);
        String dim = player.level().dimension().location().toString();
        int[] pick = null;
        for (int[] w : com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.waitingIn(server, dim)) {
            if (isClaimed(player.serverLevel(), w[2])) {
                continue;
            }
            double dx = w[0] - player.getX(), dz = w[1] - player.getZ();
            if (dx * dx + dz * dz < FIRST_KEEP * FIRST_KEEP) {
                return;
            }
            if (pick == null) {
                pick = w;
            }
        }
        if (pick != null) {
            int[] at = spot(player.serverLevel(), player.getBlockX(), player.getBlockZ(), FIRST_MIN, FIRST_MAX);
            com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.hide(server, dim, at[0], at[1], pick[2]);
        }
    }

    // Whether the player holds a Radar in either hand.
    public static boolean holdsRadar(net.minecraft.world.entity.player.Player player) {
        return player.getMainHandItem().is(ModItems.DRAGON_RADAR.get()) || player.getOffhandItem().is(ModItems.DRAGON_RADAR.get());
    }

    private static void radarTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (holdsRadar(player)) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.starkinhon.battlegroundsmod.network.ModPayloads.RadarSignals(signals(player)));
            }
        }
    }

    // What the Radar picks up, flat: x, z, stars + 8 * kind (0 waiting or on the ground, 1 carried by another player).
    private static List<Integer> signals(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<Integer> out = new ArrayList<>();
        for (int[] w : com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.waitingIn(player.server, level.dimension().location().toString())) {
            if (!isClaimed(level, w[2])) {
                out.add(w[0]);
                out.add(w[1]);
                out.add(w[2]);
            }
        }
        for (ItemEntity item : level.getEntities(net.minecraft.world.entity.EntityType.ITEM,
                e -> e.isAlive() && e.getItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem)) {
            out.add(item.getBlockX());
            out.add(item.getBlockZ());
            out.add(((com.starkinhon.battlegroundsmod.item.DragonBallItem) item.getItem().getItem()).stars());
        }
        for (ServerPlayer other : level.players()) {
            if (other == player || other.isSpectator()) {
                continue;
            }
            for (var b : ModItems.DRAGON_BALLS) {
                if (slotOf(other, b.get()) >= 0) {
                    out.add(other.getBlockX());
                    out.add(other.getBlockZ());
                    out.add(((com.starkinhon.battlegroundsmod.item.DragonBallItem) b.get()).stars() + 8);
                }
            }
        }
        return out;
    }

    // Whether no ball is there for this player to find (Stark 2026-12-04, 2ª revisão): every star has an owner (a player
    // holding it, even offline since #828, or a chest) and none lies on the ground. Then the Caminho's ball step closes
    // with Bulma's radar alone, else a new player on a server where friends keep all seven waited for good.
    public static boolean noneFree(ServerPlayer player) {
        BallRegistry reg = BallRegistry.get(player.server);
        for (boolean claimed : reg.claimed) {
            if (!claimed) {
                return false;
            }
        }
        return player.serverLevel().getEntities(net.minecraft.world.entity.EntityType.ITEM,
                e -> e.isAlive() && e.getItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem).isEmpty();
    }

    // Whether the player carries at least one Dragon Ball (DbQuests' first ball).
    public static boolean hasAnyBall(ServerPlayer player) {
        // one held in the off hand counts too (Stark 2026-12-04, auditoria)
        if (player.getOffhandItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.DragonBallItem) {
            return true;
        }
        for (var ball : ModItems.DRAGON_BALLS) {
            if (slotOf(player, ball.get()) >= 0) {
                return true;
            }
        }
        return false;
    }

    // With all seven: Shenlong comes (universe/shenlong/ShenlongServer, the cutscene and the wishes).
    public static void summon(ServerPlayer player) {
        com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.summon(player);
    }

    // The old "Vida eterna" (before the remake of 2026-12-04, universe/shenlong/Wishes): dying took no Poder until this
    // game time. Still read, so a wish made before the update keeps its last minutes.
    public static final String IMMORTAL_TAG = "souls_imortal_ate";

    public static boolean immortal(ServerPlayer player) {
        return player.getPersistentData().getLong(IMMORTAL_TAG) > player.serverLevel().getGameTime();
    }

    // /soul desejo <id>: the wish without the menu, only while Shenlong's menu is up.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("desejo")
                .then(Commands.argument("desejo", StringArgumentType.word())
                        .executes(context -> {
                            com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.pick(context.getSource().getPlayerOrException(),
                                    StringArgumentType.getString(context, "desejo"));
                            return 1;
                        }));
    }
}
