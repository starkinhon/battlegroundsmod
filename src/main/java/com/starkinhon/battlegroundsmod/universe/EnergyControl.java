// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Controle de Energia, Naruto's universe ability (Stark 2026-11-19: "faz com que em Naruto você aprenda a controlar a sua
// energia... e aí você pode andar na água, você pode subir nas árvores"; general, not called chakra, so it fits any soul).
// Taught by Kakashi at Training Ground 3 after the bell test (universe/MasterTraining). Once learned, in any universe:
// - water holds you up like ground (the top of a water block with air over it is solid for you); crouch to sink in;
// - walking into a tree, a wall or any block side RUNS up it, the body turned flat with the feet on it (Stark 2026-11-19:
//   "não é pra escalar, é pra correr na árvore"): forward runs up, back slides down, the sides run along it, crouch
//   holds still, jump kicks off it (client/WallRun moves and draws it; the server only knows it is on and keeps the
//   fall from hurting).
// The movement is the client's (the player moves itself), so the learned techniques are sent to the client (Sync).
public final class EnergyControl {
    public static final String TECHNIQUE = "controle_energia";
    // A little under a full block: the feet stand just over the water's surface (a source is 14.2 px high), so the
    // player is not "in water" (no swimming slowdown) while standing on it.
    private static final VoxelShape SURFACE = Block.box(0, 0, 0, 16, 15, 16);

    // The local player's techniques, as the server sent them.
    public static volatile List<String> clientKnown = List.of();

    private EnergyControl() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            RUN_SERVER.remove(e.getEntity().getUUID());
            sync(e.getEntity());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> RUN_SERVER.remove(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> sync(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> sync(e.getEntity()));
        NeoForge.EVENT_BUS.addListener(EnergyControl::popUp);
    }

    // Sends the player's learned techniques to its client (call after learning one).
    public static void sync(Player player) {
        if (player instanceof ServerPlayer sp) {
            PacketDistributor.sendToPlayer(sp, new ModPayloads.SyncTechniques(List.copyOf(sp.getData(ModAttachments.TECHNIQUES))));
        }
    }

    public static boolean knows(Player player) {
        if (player.level().isClientSide()) {
            // only the player this client moves; the others' positions come from the server
            return player.isLocalPlayer() && clientKnown.contains(TECHNIQUE);
        }
        return player.getData(ModAttachments.TECHNIQUES).contains(TECHNIQUE);
    }

    private static boolean free(Player player) {
        return !player.isShiftKeyDown() && !player.isSpectator() && !player.getAbilities().flying && !player.isPassenger();
    }

    // LiquidBlock's collision (mixin/LiquidBlockMixin): the water's top is ground for a player who knows it, standing over it.
    // Inside the arena dimensions (the book's challenges, the Dungeon runs, the introduction) everyone stands on the water,
    // the player without the technique and the mobs and bosses too (Stark 2026-12-03: the fight against Nobara "99% das
    // vezes vai pra água"); only the water, the wall run stays the technique's.
    public static VoxelShape waterShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!(context instanceof EntityCollisionContext ec) || !(ec.getEntity() instanceof LivingEntity living)) {
            return null;
        }
        if (!state.getFluidState().is(FluidTags.WATER) || !level.getFluidState(pos.above()).isEmpty()) {
            return null;
        }
        if (living.isUnderWater() || !context.isAbove(SURFACE, pos, true)) {
            return null;
        }
        if (living instanceof Player player) {
            return free(player) && (inArena(player) || knows(player)) ? SURFACE : null;
        }
        // the introduction's enemies (SoulBoss.introMoves set by the script) stand on the water like the player
        boolean intro = living instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss boss && boss.introMoves != null;
        return intro || arenaMob(living) ? SURFACE : null;
    }

    // In the arena dimensions (challenges, Dungeon, introduction): water is ground for everyone there.
    public static boolean inArena(Entity entity) {
        return entity != null && ChallengeArenas.isArena(entity.level().dimension());
    }

    private static boolean arenaMob(LivingEntity living) {
        return inArena(living) && !(living instanceof WaterAnimal) && !(living instanceof ArmorStand) && !living.isPassenger();
    }

    // Who fell into the water in an arena pops back up onto it (the AI cannot climb out of open water, and the fight should
    // not turn into a swim). Only at the surface of a water block with air over it: crouching sinks the player as before,
    // and a deep dive swims up first. The client moves its own player; the server moves the mobs.
    private static void popUp(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || !inArena(living) || !living.isInWater() || living.isUnderWater()) {
            return;
        }
        if (living instanceof Player player) {
            if (!player.level().isClientSide() || !player.isLocalPlayer() || !free(player)) {
                return;
            }
        } else if (living.level().isClientSide() || !arenaMob(living) || living.isNoGravity()) {
            return;
        }
        BlockPos feet = living.blockPosition();
        if (!living.level().getFluidState(feet).is(FluidTags.WATER) || !living.level().getFluidState(feet.above()).isEmpty()
                || !living.level().getBlockState(feet.above()).getCollisionShape(living.level(), feet.above()).isEmpty()) {
            return;
        }
        Vec3 v = living.getDeltaMovement();
        if (v.y <= 0.1) {
            living.setDeltaMovement(v.x, 0.42, v.z);
        }
    }

    // LivingEntity.onClimbable (mixin/ClimbMixin): pushing against a block's side climbs it.
    // On while running on a wall (client/WallRun): the ladder rules keep the fall from hurting and the player on it.
    public static boolean climbs(Player player) {
        return running(player) && !player.isSpectator() && !player.getAbilities().flying && !player.isPassenger()
                && !player.isInWater() && knows(player);
    }

    // Who is running on a wall now, per side (the integrated server shares this class with its client).
    // Server keeps the wall direction (0..3) so StartTracking can show the pose to players who walk up later.
    private static final java.util.Set<java.util.UUID> RUN_CLIENT = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final java.util.Map<java.util.UUID, Integer> RUN_SERVER = new java.util.concurrent.ConcurrentHashMap<>();

    public static void resetStatics() {
        RUN_SERVER.clear();
    }

    public static boolean running(Player player) {
        return player.level().isClientSide() ? RUN_CLIENT.contains(player.getUUID()) : RUN_SERVER.containsKey(player.getUUID());
    }

    public static int runDir(ServerPlayer player) {
        return RUN_SERVER.getOrDefault(player.getUUID(), -1);
    }

    public static void setRunning(Player player, boolean on) {
        setRunning(player, on ? 0 : -1);
    }

    public static void setRunning(Player player, int dir) {
        if (player.level().isClientSide()) {
            if (dir >= 0) {
                RUN_CLIENT.add(player.getUUID());
            } else {
                RUN_CLIENT.remove(player.getUUID());
            }
        } else if (dir >= 0) {
            RUN_SERVER.put(player.getUUID(), dir);
        } else {
            RUN_SERVER.remove(player.getUUID());
        }
    }
}
