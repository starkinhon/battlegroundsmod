// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.shenlong;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.item.DragonBallItem;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.universe.DragonBallWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Shenlong in the game (Stark 2026-11-11, the approved preview forja/shenlong): with the seven balls, right click puts
// them down in front of the player and the cutscene plays for everyone near (client/fx/ShenlongScene, the same
// timeline as the preview). The summoner is held still and can't be hurt while it plays. At 22 s his own menu opens
// (client/x1/ShenlongWishScreen); the wish comes back here, Shenlong answers, turns to light and the seven balls fly off,
// each its own way, and land far out in the world (Stark: "espalham pelo mundo"), to be hunted again with the radar.
public final class ShenlongServer {
    // The wishes of the menu, in its order (remake, Stark 2026-12-04: universe/shenlong/Wishes). "dominar" is the joke:
    // the client answers it and nothing is spent.
    public static final List<String> WISHES = List.of("poder", "despertar", "alma", "deus", "dragao", "imortal", "tecnicas", "reviver",
            "tesouro", "senzu", "amigo", "dominar");
    // How far back "Reviver" reaches for the friends' deaths (the wisher's own last death, any time).
    private static final long REVIVE_FRIENDS_TICKS = 20 * 60 * 10;
    private static final double VIEW = 160;
    private static final int MENU_TICKS = (int) Math.round(Shen.T_MENU * 20);
    private static final int SCATTER_TICKS = (int) Math.round((29.2 - Shen.T_PICKED) * 20);
    private static final int END_TICKS = (int) Math.round((Shen.T_END - Shen.T_PICKED) * 20);
    // Where a scattered ball lands: this far from where Shenlong was called, in its own direction.
    private static final int SCATTER_MIN = 600, SCATTER_MAX = 1800;

    private static final class Call {
        final UUID summoner;
        final int summonerId;
        final ResourceKey<Level> dim;
        final Vec3 origin;
        final float yaw;
        final long start;
        String wish = "";
        long picked;
        boolean scattered;

        Call(ServerPlayer player, Vec3 origin, float yaw, long start) {
            this.summoner = player.getUUID();
            this.summonerId = player.getId();
            this.dim = player.level().dimension();
            this.origin = origin;
            this.yaw = yaw;
            this.start = start;
        }
    }

    private static final Map<UUID, Call> CALLS = new HashMap<>();

    private ShenlongServer() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ShenlongServer::onTick);
        NeoForge.EVENT_BUS.addListener(ShenlongServer::onDamage);
        NeoForge.EVENT_BUS.addListener(ShenlongServer::onDrops);
        NeoForge.EVENT_BUS.addListener(ShenlongServer::onPickup);
        NeoForge.EVENT_BUS.addListener(ShenlongServer::onClone);
        // HIGH: the seven go back into the inventory before DragonBallWorld notes the balls the player leaves with (the
        // reservation), or they turned to stone after 3 days away (Stark 2026-12-04, the second audit)
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, ShenlongServer::onLogout);
        Wishes.register();
    }

    public static boolean calling(ServerPlayer player) {
        return CALLS.containsKey(player.getUUID());
    }

    // With all seven: they go down in front of the player and Shenlong comes.
    public static void summon(ServerPlayer player) {
        List<net.minecraft.world.item.Item> missing = DragonBallWorld.missing(player);
        if (!missing.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.esferas_faltam", 7 - missing.size()), true);
            return;
        }
        if (calling(player)) {
            return;
        }
        // Only out in the normal world (Stark 2026-12-04, the audit): called in an arena, the Sala do Tempo or the Senhor
        // Kaioh's planet the balls scattered in that dimension, where nobody ever walked near enough for them to land.
        if (player.level().dimension() != Level.OVERWORLD || com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shenlong.lugar"), true);
            return;
        }
        for (var ball : ModItems.DRAGON_BALLS) {
            int slot = DragonBallWorld.slotOf(player, ball.get());
            if (slot >= 0) {
                player.getInventory().removeItem(slot, 1);
            }
        }
        ServerLevel level = player.serverLevel();
        DragonBallWorld.releaseAll(level.getServer());
        Call call = new Call(player, player.position(), player.getYRot(), level.getGameTime());
        CALLS.put(player.getUUID(), call);
        broadcast(level, call);
    }

    // The wish from the menu (or /soul desejo), only while the menu is up.
    public static void pick(ServerPlayer player, String wish) {
        Call call = CALLS.get(player.getUUID());
        ServerLevel level = player.serverLevel();
        if (call == null || !call.wish.isEmpty() || level.getGameTime() - call.start < MENU_TICKS - 10
                || !WISHES.contains(wish) || "dominar".equals(wish)) {
            if (call == null) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.wish_none"), true);
            }
            return;
        }
        if ("amigo".equals(wish) && friend(player) == null) {
            // nobody else free in this world: the answer would be a lie; the client shows why and the menu stays
            boolean hasOthers = false;
            for (ServerPlayer p : player.server.getPlayerList().getPlayers()) {
                if (p != player && !p.isSpectator() && p.isAlive()) {
                    hasOthers = true;
                    break;
                }
            }
            String key = hasOthers ? "message.soulsbattlegrounds.shenlong.amigo_ocupado" : "message.soulsbattlegrounds.shenlong.sem_amigo";
            player.displayClientMessage(Component.translatable(key), true);
            return;
        }
        call.wish = wish;
        call.picked = level.getGameTime();
        broadcast(level, call);
        grant(player, wish);
    }

    private static void broadcast(ServerLevel level, Call call) {
        ModPayloads.ShenlongState state = new ModPayloads.ShenlongState(call.summonerId, call.origin.x, call.origin.y, call.origin.z, call.yaw,
                call.start, call.wish, call.picked);
        for (ServerPlayer p : level.players()) {
            if (p.getUUID().equals(call.summoner) || p.position().distanceTo(call.origin) < VIEW) {
                PacketDistributor.sendToPlayer(p, state);
            }
        }
    }

    private static void end(MinecraftServer server, Call call) {
        ServerLevel level = server.getLevel(call.dim);
        if (level != null) {
            ModPayloads.ShenlongState stop = new ModPayloads.ShenlongState(-1, call.origin.x, call.origin.y, call.origin.z, call.yaw, call.start, "", 0);
            for (ServerPlayer p : level.players()) {
                if (p.getUUID().equals(call.summoner) || p.position().distanceTo(call.origin) < VIEW + 32) {
                    PacketDistributor.sendToPlayer(p, stop);
                }
            }
        }
    }

    private static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!CALLS.isEmpty()) {
            for (var it = CALLS.values().iterator(); it.hasNext();) {
                Call call = it.next();
                ServerLevel level = server.getLevel(call.dim);
                ServerPlayer player = server.getPlayerList().getPlayer(call.summoner);
                if (level == null) {
                    it.remove();
                    continue;
                }
                long now = level.getGameTime();
                boolean gone = player == null || player.isRemoved() || player.level() != level;
                if (gone && call.wish.isEmpty() && player != null) {
                    // taken somewhere else before the wish: the seven balls back in hand, nothing spent
                    giveBack(player);
                    end(server, call);
                    it.remove();
                    continue;
                }
                if (gone) {
                    // he left: the dragon goes, the balls still scatter (no wish)
                    scatter(level, call);
                    end(server, call);
                    it.remove();
                    continue;
                }
                // held still where he called him
                player.setDeltaMovement(Vec3.ZERO);
                if (player.position().distanceToSqr(call.origin) > 0.01) {
                    player.teleportTo(call.origin.x, call.origin.y, call.origin.z);
                }
                if (!call.wish.isEmpty()) {
                    long since = now - call.picked;
                    if (!call.scattered && since >= SCATTER_TICKS) {
                        scatter(level, call);
                    }
                    if (since >= END_TICKS) {
                        end(server, call);
                        // after the scene, so its toast does not cover the cutscene
                        com.starkinhon.battlegroundsmod.power.Achievements.grant(player, "exploracao/shenlong");
                        it.remove();
                    }
                }
            }
        }
        if (server.getTickCount() % 40 == 0) {
            land(server);
        }
    }

    // The call ended before the wish (the summoner left the game or was taken away): the seven balls come back to them.
    private static void giveBack(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (int star = 1; star <= 7; star++) {
            ItemStack ball = DragonBallWorld.claimBall(level, star);
            if (!ball.isEmpty()) {
                forget(player.server, star);
                give(player, ball);
            }
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shenlong.devolvidas"), false);
    }

    // Leaving the game during the scene, before the wish (Stark 2026-12-04, the audit: the seven balls were spent for
    // nothing): they go back into the inventory before it is saved.
    private static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Call call = CALLS.get(player.getUUID());
            if (call != null && call.wish.isEmpty()) {
                CALLS.remove(player.getUUID());
                giveBack(player);
                end(player.server, call);
            }
        }
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && calling(player)) {
            event.setCanceled(true);
        }
    }

    // ---------------- the wishes ----------------

    private static void grant(ServerPlayer player, String wish) {
        switch (wish) {
            case "poder" -> Wishes.powerOrSenzu(player);
            case "despertar" -> Wishes.awaken(player);
            // any soul, the divine ones too: the book of one use (item/SoulBookOnceItem)
            case "alma" -> give(player, new ItemStack(ModItems.SOUL_BOOK_ONCE.get()));
            case "deus" -> Wishes.god(player);
            case "dragao" -> Wishes.dragonPower(player);
            case "imortal" -> Wishes.eternalLife(player);
            case "tecnicas" -> Wishes.teach(player);
            case "reviver" -> reviveAll(player);
            case "tesouro" -> Wishes.kingTreasure(player);
            case "senzu" -> give(player, new ItemStack(ModItems.SENZU.get(), Wishes.SENZUS));
            case "amigo" -> {
                ServerPlayer friend = friend(player);
                if (friend != null) {
                    friend.teleportTo(player.serverLevel(), player.getX() + 1.5, player.getY(), player.getZ(), friend.getYRot(), friend.getXRot());
                    friend.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shenlong.chamado", player.getDisplayName()), false);
                }
            }
            default -> {
            }
        }
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // "Chamar um amigo": the nearest other player in the same world (any dimension of it).
    private static ServerPlayer friend(ServerPlayer player) {
        ServerPlayer best = null;
        double bestD = Double.MAX_VALUE;
        for (ServerPlayer p : player.server.getPlayerList().getPlayers()) {
            if (p == player || p.isSpectator() || !p.isAlive()
                    || com.starkinhon.battlegroundsmod.intro.Intro.active(p)
                    || com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(p.level().dimension())
                    || com.starkinhon.battlegroundsmod.challenge.Dungeon.inRun(p)
                    || com.starkinhon.battlegroundsmod.world.TimeChamber.in(p)) {
                continue;
            }
            double d = p.level() == player.level() ? p.distanceToSqr(player) : 1e18;
            if (best == null || d < bestD) {
                best = p;
                bestD = d;
            }
        }
        return best;
    }

    // ---------------- "Reviver": what the last death took ----------------
    private static final String LOST = "souls_reviver";

    // Progression calls it with the Poder the death took.
    public static void lostPoder(ServerPlayer player, double poder) {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("poder", poder);
        tag.put("itens", new ListTag());
        tag.putLong("morte", player.serverLevel().getGameTime());
        player.getPersistentData().put(LOST, tag);
    }

    // The items the death dropped: kept (each tagged on the ground, so one picked up again is not given twice).
    private static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag lost = player.getPersistentData().getCompound(LOST);
        if (lost.getLong("morte") != player.serverLevel().getGameTime()) {
            // this death took no Poder (Vida eterna, or progression off): only its items
            lost = new CompoundTag();
            lost.putDouble("poder", 0);
        }
        player.getPersistentData().put(LOST, lost);
        ListTag items = new ListTag();
        int k = 0;
        String death = player.getUUID() + ":" + player.serverLevel().getGameTime();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.put("item", stack.save(player.registryAccess()));
            entry.putInt("k", k);
            items.add(entry);
            drop.getPersistentData().putString(LOST, death + ":" + k);
            k++;
        }
        lost.put("itens", items);
        lost.putString("id", death);
        lost.putLong("quando", player.serverLevel().getGameTime());
        lost.putDouble("x", player.getX());
        lost.putDouble("y", player.getY());
        lost.putDouble("z", player.getZ());
        lost.putString("dim", player.level().dimension().location().toString());
    }

    private static void onPickup(ItemEntityPickupEvent.Post event) {
        String mark = event.getItemEntity().getPersistentData().getString(LOST);
        if (mark.isEmpty() || event.getItemEntity().getItem().getCount() > 0) {
            return;
        }
        int cut = mark.lastIndexOf(':');
        String death = mark.substring(0, cut);
        int k = Integer.parseInt(mark.substring(cut + 1));
        ServerPlayer owner = event.getPlayer().getServer() == null ? null
                : event.getPlayer().getServer().getPlayerList().getPlayer(UUID.fromString(death.substring(0, death.indexOf(':'))));
        if (owner == null) {
            return;
        }
        CompoundTag lost = owner.getPersistentData().getCompound(LOST);
        if (!death.equals(lost.getString("id"))) {
            return;
        }
        ListTag items = lost.getList("itens", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            if (items.getCompound(i).getInt("k") == k) {
                items.remove(i);
                break;
            }
        }
    }

    // The tag survives the respawn (the new player is built from the old one).
    private static void onClone(PlayerEvent.Clone event) {
        CompoundTag lost = event.getOriginal().getPersistentData().getCompound(LOST);
        if (!lost.isEmpty()) {
            event.getEntity().getPersistentData().put(LOST, lost.copy());
        }
    }

    // "Reviver" (remake): the wisher's last death, and every friend's that came in the last 10 minutes, like the wish on
    // Namek that brought back everyone at once. Nobody to bring back: the Senzus.
    private static void reviveAll(ServerPlayer player) {
        boolean any = revive(player);
        long now = player.serverLevel().getGameTime();
        for (ServerPlayer p : player.server.getPlayerList().getPlayers()) {
            if (p == player || !p.isAlive() || p.isSpectator()) {
                continue;
            }
            CompoundTag lost = p.getPersistentData().getCompound(LOST);
            if (lost.isEmpty() || !lost.contains("quando") || now - lost.getLong("quando") > REVIVE_FRIENDS_TICKS) {
                continue;
            }
            if (revive(p)) {
                any = true;
                p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shenlong.revivido", player.getDisplayName())
                        .withStyle(s -> s.withColor(0xFFD23A)), false);
            }
        }
        if (!any) {
            give(player, new ItemStack(ModItems.SENZU.get(), Wishes.SENZUS));
        }
    }

    // Gives back what the last death took; false when there was nothing to give.
    private static boolean revive(ServerPlayer player) {
        CompoundTag lost = player.getPersistentData().getCompound(LOST);
        if (lost.isEmpty()) {
            return false;
        }
        if (lost.getDouble("poder") > 0 && Progression.on(player)) {
            Progression.add(player, lost.getDouble("poder"));
        }
        // what is still lying where he died goes away first, so nothing comes back twice
        ServerLevel at = player.server.getLevel(ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                ResourceLocation.parse(lost.getString("dim").isEmpty() ? "minecraft:overworld" : lost.getString("dim"))));
        String death = lost.getString("id");
        if (at != null && !death.isEmpty()) {
            Vec3 p = new Vec3(lost.getDouble("x"), lost.getDouble("y"), lost.getDouble("z"));
            for (ItemEntity e : at.getEntitiesOfClass(ItemEntity.class, new AABB(p, p).inflate(128),
                    e -> e.getPersistentData().getString(LOST).startsWith(death + ":"))) {
                e.discard();
            }
        }
        ListTag items = lost.getList("itens", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            ItemStack.parse(player.registryAccess(), items.getCompound(i).getCompound("item")).ifPresent(s -> give(player, s));
        }
        player.getPersistentData().remove(LOST);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, true));
        return true;
    }

    // ---------------- the balls scattered over the world ----------------

    // Each ball off its own way (the same directions the client draws them flying), far out; it lands when someone
    // comes near (land), so it never sits in an unloaded chunk.
    private static void scatter(ServerLevel level, Call call) {
        if (call.scattered) {
            return;
        }
        call.scattered = true;
        Data data = data(level.getServer());
        double yaw = Math.toRadians(call.yaw);
        double[] fwd = {-Math.sin(yaw), 0, Math.cos(yaw)}, left = {Math.cos(yaw), 0, Math.sin(yaw)};
        var random = level.getRandom();
        for (int i = 0; i < 7; i++) {
            double[] d = Shen.scatterDir(i);
            double wx = d[0] * left[0] + d[2] * fwd[0], wz = d[0] * left[2] + d[2] * fwd[2];
            double dist = SCATTER_MIN + random.nextDouble() * (SCATTER_MAX - SCATTER_MIN);
            int x = (int) Math.floor(call.origin.x + wx * dist), z = (int) Math.floor(call.origin.z + wz * dist);
            CompoundTag ball = new CompoundTag();
            ball.putString("dim", call.dim.location().toString());
            ball.putInt("x", x);
            ball.putInt("z", z);
            ball.putInt("stars", i + 1);
            // one spot per star: a hidden spot left over for it (DragonBallWorld.hideFree) gives way to this one
            int star = i + 1;
            data.balls.removeIf(b -> b.getInt("stars") == star);
            data.balls.add(ball);
        }
        data.setDirty();
    }

    // A scattered ball comes down where it fell once a player is near enough for its chunk to be there.
    private static void land(MinecraftServer server) {
        Data data = data(server);
        if (data.balls.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (var it = data.balls.iterator(); it.hasNext();) {
            CompoundTag ball = it.next();
            ServerLevel level = server.getLevel(ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                    ResourceLocation.parse(ball.getString("dim"))));
            if (level == null) {
                continue;
            }
            int x = ball.getInt("x"), z = ball.getInt("z");
            boolean near = false;
            for (ServerPlayer p : level.players()) {
                double dx = p.getX() - x, dz = p.getZ() - z;
                if (dx * dx + dz * dz < 64 * 64) {
                    near = true;
                    break;
                }
            }
            if (!near || !com.starkinhon.battlegroundsmod.world.Loaded.at(level, x, z)) {
                continue;
            }
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            int stars = Math.max(1, Math.min(7, ball.getInt("stars")));
            // claimed as it lands: if that star already dropped from an enemy meanwhile, this one never comes down (one of each)
            ItemStack stack = DragonBallWorld.claimBall(level, stars);
            if (stack.isEmpty()) {
                it.remove();
                changed = true;
                continue;
            }
            ItemEntity e = new ItemEntity(level, x + 0.5, top.getY() + 0.3, z + 0.5, stack);
            e.setDeltaMovement(Vec3.ZERO);
            e.setGlowingTag(true);
            e.setUnlimitedLifetime();
            level.addFreshEntity(e);
            Fx.sound(level, e.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, 1.4f);
            it.remove();
            changed = true;
        }
        if (changed) {
            data.setDirty();
        }
    }

    // The nearest scattered ball still out there in this player's dimension (for the radar), or null.
    public static int[] nearestScattered(ServerPlayer player) {
        Data data = data(player.server);
        String dim = player.level().dimension().location().toString();
        int[] best = null;
        double bestD = Double.MAX_VALUE;
        for (CompoundTag ball : data.balls) {
            if (!dim.equals(ball.getString("dim"))) {
                continue;
            }
            double dx = ball.getInt("x") - player.getX(), dz = ball.getInt("z") - player.getZ();
            double d = dx * dx + dz * dz;
            if (d < bestD) {
                bestD = d;
                best = new int[] {ball.getInt("x"), ball.getInt("z"), ball.getInt("stars")};
            }
        }
        // a ball already on the ground near the player (landed, not picked up yet)
        for (ItemEntity e : player.serverLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(64),
                e -> e.getItem().getItem() instanceof DragonBallItem)) {
            double d = e.distanceToSqr(player);
            if (d < bestD) {
                bestD = d;
                best = new int[] {e.getBlockX(), e.getBlockZ(), ((DragonBallItem) e.getItem().getItem()).stars()};
            }
        }
        return best;
    }

    // ---------- the stars waiting out in the world (Radar remake, Stark 2026-11-20) ----------
    // The same list holds the balls Shenlong scattered and the free stars DragonBallWorld hides; land() brings both down.

    // Whether this star already has a spot out in the world.
    public static boolean waiting(MinecraftServer server, int star) {
        for (CompoundTag ball : data(server).balls) {
            if (ball.getInt("stars") == star) {
                return true;
            }
        }
        return false;
    }

    // Puts a star's ball out in the world at this spot (it comes down when someone gets near, like a scattered one).
    public static void hide(MinecraftServer server, String dim, int x, int z, int star) {
        Data data = data(server);
        data.balls.removeIf(b -> b.getInt("stars") == star);
        CompoundTag ball = new CompoundTag();
        ball.putString("dim", dim);
        ball.putInt("x", x);
        ball.putInt("z", z);
        ball.putInt("stars", star);
        data.balls.add(ball);
        data.setDirty();
    }

    // The star dropped some other way (an enemy): its spot out there is gone.
    public static void forget(MinecraftServer server, int star) {
        Data data = data(server);
        if (data.balls.removeIf(b -> b.getInt("stars") == star)) {
            data.setDirty();
        }
    }

    // Every star waiting in this dimension: {x, z, stars}.
    public static List<int[]> waitingIn(MinecraftServer server, String dim) {
        List<int[]> out = new ArrayList<>();
        for (CompoundTag ball : data(server).balls) {
            if (dim.equals(ball.getString("dim"))) {
                out.add(new int[] {ball.getInt("x"), ball.getInt("z"), Math.max(1, Math.min(7, ball.getInt("stars")))});
            }
        }
        return out;
    }

    private static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null),
                "soulsbattlegrounds_esferas");
    }

    public static final class Data extends SavedData {
        final List<CompoundTag> balls = new ArrayList<>();

        static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data data = new Data();
            ListTag list = tag.getList("balls", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                data.balls.add(list.getCompound(i));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            list.addAll(balls);
            tag.put("balls", list);
            return tag;
        }
    }

    public static void resetStatics() {
        CALLS.clear();
    }
}
