// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.toji;

import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.boss.EndBossLoot;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.command.SoulCommand;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.universe.JujutsuWorld;
import com.starkinhon.battlegroundsmod.universe.UniverseBiomes;
import com.starkinhon.battlegroundsmod.world.Loaded;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// Toji hunting in Shibuya (Stark 2026-11-22), the way Freeza's ship lands on the Dragon Ball land (FzShip): a player of
// tier Universal or above who finished the Jujutsu path (GuidedPath.bossOpen) and walks any Jujutsu land (Shibuya at first) is found now and then, at most once a day, and after he came once
// only every 10 Minecraft days for the whole world (boss/WorldBossCooldown; /soul toji skips it). The title warns, and he comes
// down 40-60 blocks away out of nowhere (no cursed energy: nothing saw him coming), a crater where he lands. Beaten
// there he drops the rare loot (EndBossLoot) and the Alvos advancement. With no player near for 3 minutes he leaves.
// One Toji at a time in the world.
public final class TojiHunt {
    private static final int TIER = 2;
    private static final int CHECK = 1200, CHANCE = 6;
    private static final int STAY_EMPTY = 20 * 60 * 3;
    private static final String DAY_TAG = "souls_toji_dia";

    private static final String HINT_TAG = "souls_toji_aviso";

    private static UUID current;
    private static ServerLevel currentLevel;
    // where he was last seen: while that chunk is unloaded he is still out there, saved with it (Stark 2026-12-04, the
    // audit: the player died, came back far away, the watch ended with the chunk and a second Toji could come)
    private static BlockPos lastPos;
    // since when (game time) his chunk is out of memory, -1 while he is loaded
    private static long unloadedSince = -1;
    // Stark 2026-12-04, second review: he killed the player, they came back far away and his chunk stayed unloaded, so
    // no Toji came again for anyone until the world restarted. After 2 minutes out of memory he is forgotten; when his
    // chunk loads again he is dropped by the join check (his UUID is no longer the current one).
    private static final long FORGET_UNLOADED = 20 * 60 * 2;

    private TojiHunt() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(TojiHunt::onPlayerTick);
        // a hunting Toji that comes back from the disk and is not the one being watched (a crash, an older save): he goes
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.loadedFromDisk() && !e.getLevel().isClientSide() && e.getEntity().getType() == ModEntities.TOJI.get()
                    && e.getEntity().getPersistentData().getBoolean(EndBossLoot.WORLD_TAG) && !e.getEntity().getUUID().equals(current)) {
                e.setCanceled(true);
            }
        });
        // He is watched from memory only: after a restart he was left in Shibuya for good and a second one could come
        // (Stark 2026-12-04, the audit). He leaves as the server stops (free to hunt again another day).
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> {
            // (in an unloaded chunk he is saved there and dropped when it loads again: the join check below)
            if (alive() && currentLevel.getEntity(current) instanceof Entity toji) {
                toji.discard();
            }
        });
        // /soul toji: Toji now, near the player (testing; ops only)
        SoulCommand.addSubcommand(() -> Commands.literal("toji").requires(s -> s.hasPermission(2)).executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            if (alive()) {
                c.getSource().sendFailure(Component.translatable("message.soulsbattlegrounds.toji.ja"));
                return 0;
            }
            return arrive(player) ? 1 : 0;
        }));
    }

    public static void resetStatics() {
        current = null;
        currentLevel = null;
        lastPos = null;
        unloadedSince = -1;
    }

    private static boolean alive() {
        if (current == null || currentLevel == null) {
            return false;
        }
        Entity e = currentLevel.getEntity(current);
        if (e != null) {
            unloadedSince = -1;
            return e.isAlive();
        }
        if (lastPos != null && !currentLevel.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(lastPos.getX() >> 4, lastPos.getZ() >> 4))) {
            // his chunk is not in memory: he waits there, saved (for a while)
            long now = currentLevel.getGameTime();
            if (unloadedSince < 0) {
                unloadedSince = now;
            }
            if (now - unloadedSince < FORGET_UNLOADED) {
                return true;
            }
        }
        current = null;
        currentLevel = null;
        lastPos = null;
        unloadedSince = -1;
        return false;
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK != CHECK / 3 || alive()
                || !Progression.on(player) || player.isSpectator() || player.isCreative()
                || !com.starkinhon.battlegroundsmod.universe.GuidedPath.bossOpen(player, "jujutsu")) {
            return;
        }
        if (Tiers.of(player) > TIER) {
            // the path is done but the player is not strong enough yet: the Jujutsu land says so, once a day (Stark 2026-12-04, the
            // audit: "o Toji pode te caçar" and nothing ever came)
            if (onJujutsuLand(player.level(), player.blockPosition())
                    && player.getPersistentData().getLong(HINT_TAG) != day(player.level()) + 1) {
                player.getPersistentData().putLong(HINT_TAG, day(player.level()) + 1);
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.toji.fraco", Tiers.of(player))
                        .withStyle(s -> s.withColor(0xB8B4AE)), true);
            }
            return;
        }
        if (!onJujutsuLand(player.level(), player.blockPosition())
                || player.getPersistentData().getLong(DAY_TAG) == day(player.level()) + 1
                || player.getRandom().nextInt(CHANCE) != 0
                || !com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.free(player.serverLevel(), com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.TOJI)) {
            return;
        }
        if (arrive(player)) {
            player.getPersistentData().putLong(DAY_TAG, day(player.level()) + 1);
            // the 10 days for the whole world start when he is beaten (GuidedPath.onDeath), not here (Stark 2026-12-04)
        }
    }

    // Any Jujutsu land, like Freeza's ship on any Dragon Ball land (Stark 2026-12-04: "estender o toji pra poder te caçar
    // em qlqr bioma d jujutsu? tal como o freeza em db"). Before, only Shibuya.
    private static boolean onJujutsuLand(Level level, BlockPos pos) {
        return JujutsuWorld.UNIVERSE.equals(UniverseBiomes.universeAt(level, pos));
    }

    private static long day(Level level) {
        return level.getDayTime() / 24000L;
    }

    // A dry spot on Jujutsu land 40-60 blocks from the player (lowest of a few tries: the street, not a roof).
    private static BlockPos spot(ServerLevel level, ServerPlayer player) {
        BlockPos best = null;
        // the hunt keeps him on the Jujutsu land; /soul toji away from it just lands him near the player
        boolean keep = onJujutsuLand(level, player.blockPosition());
        for (int i = 0; i < 16; i++) {
            double a = level.random.nextDouble() * Mth.TWO_PI, d = 40 + level.random.nextDouble() * 20;
            int x = Mth.floor(player.getX() + Math.cos(a) * d), z = Mth.floor(player.getZ() + Math.sin(a) * d);
            if (!Loaded.at(level, x, z)) {
                continue;
            }
            int g = Ruin.ground(level, x, z);
            BlockPos top = new BlockPos(x, g + 1, z);
            if (!level.getFluidState(top).isEmpty() || !level.getFluidState(top.below()).isEmpty() || Math.abs(g - player.getY()) > 20
                    || keep && !onJujutsuLand(level, top)) {
                continue;
            }
            if (best == null || top.getY() < best.getY()) {
                best = top;
            }
        }
        return best;
    }

    private static boolean arrive(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos at = spot(level, player);
        if (at == null) {
            return false;
        }
        Entity e = ModEntities.TOJI.get().spawn(level, at, MobSpawnType.EVENT);
        if (e == null) {
            return false;
        }
        Vec3 foot = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        e.setYRot((float) (Mth.atan2(player.getZ() - foot.z, player.getX() - foot.x) * Mth.RAD_TO_DEG) - 90);
        e.getPersistentData().putBoolean(EndBossLoot.WORLD_TAG, true);
        if (e instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.setTarget(player);
        }
        current = e.getUUID();
        currentLevel = level;
        lastPos = at;
        unloadedSince = -1;
        // he lands out of nowhere: the crater, the dust, the hit
        Ruin.bowl(level, foot.x, foot.z, 6, 3, 5, 0, Ruin.opts().rim(0.2));
        RuinNet.ring(level, foot, 36, 3, false, 24, Toji.DUST_LIGHT);
        RuinNet.dust(level, foot, 10, 6, 60, 10, Toji.DUST);
        RuinNet.quake(level, foot, 1.2, true, 0xFFFFFF);
        level.playSound(null, at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3f, 0.6f);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(foot) < 200 * 200) {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.toji.titulo")
                        .withStyle(s -> s.withColor(0xE8E6E2))));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.soulsbattlegrounds.toji.sub")));
                p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1f, 0.6f);
            }
        }
        UUID id = e.getUUID();
        int[] empty = {0};
        Tasks.addSystem(age -> {
            if (age % 20 != 0) {
                return false;
            }
            if (!id.equals(current)) {
                return true;
            }
            Entity toji = level.getEntity(id);
            if (toji == null) {
                // not in memory: dead (alive() lets him go) or waiting in an unloaded chunk (the watch goes on)
                return !alive();
            }
            if (!toji.isAlive()) {
                return true;
            }
            lastPos = toji.blockPosition();
            // 3 minutes in a row with nobody within 160 blocks (counted only while he is loaded): he leaves
            empty[0] = level.getNearestPlayer(toji.getX(), toji.getY(), toji.getZ(), 160, false) == null ? empty[0] + 20 : 0;
            if (empty[0] > STAY_EMPTY) {
                toji.discard();
                current = null;
                lastPos = null;
                return true;
            }
            return false;
        });
        return true;
    }
}
