// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.movement;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The charged super jump (Stark 2026-12-04): crouched on the ground, hold the jump key (Space) to charge and let go to
// jump; the longer it is held, the higher, and the higher the tier, the higher it goes (Tier 0 fully charged: ~180
// blocks). It is the way out of the holes the end-game bosses dig (Freeza's hammer sinks the player 50 blocks and his
// aura forbids flying; Toji and Hashirama open caves the same way), and it works under that lock and under
// /gamerule soulsDesativarVoo, since it is a jump, not a flight. A short tap (less than MIN_CHARGE) is the normal jump.
//
// The client charges and launches itself so it feels instant (client/SuperJumpClient) and tells the server, which keeps
// the charge (dust and sound for everyone), lets the landing do no fall damage and makes the impact. Only players with a
// soul: the same ones the server already lets move fast (mixin/ServerMoveCheckMixin), so the launch is never pulled
// back. Never in the challenge arenas (like the flight): the arena is a closed fight.
//
// A ceiling in the way breaks (Stark 2026-12-04: "é pra ele quebrar tudo até eu chegar"): from the launch the server
// tears a shaft above the head up to the height the jump will reach, a few layers ahead of the body each tick (a budget a
// player and a budget for the whole server, like the beams' BeamBore), with soulsBlockDestruction on. Tough blocks
// (obsidian, bedrock, the arenas' walls) hold and stop the jump there. The client holds the body under a ceiling for a
// moment until the blocks are gone and then goes on to the same height (SuperJumpClient), so ping never cuts the jump.
public final class SuperJump {
    // Held less than this (ticks): the normal jump on release.
    public static final int MIN_CHARGE = 6;
    // Full charge time: Tier 10 one second, each tier above 4 ticks more (Tier 0 three seconds).
    private static final int FULL_BASE = 20;
    private static final int FULL_PER_TIER = 4;
    // Height at the minimum charge, and fully charged at Tier 10 and Tier 0 (blocks); the tiers between grow evenly.
    private static final double MIN_HEIGHT = 3.5;
    private static final double MAX_HEIGHT_T10 = 10;
    private static final double MAX_HEIGHT_T0 = 180;
    // After a launch, no new charge for this long (ticks).
    public static final int COOLDOWN = 30;
    // Server: the client's clock and packets run a few ticks off; the charge it claims may be this much longer.
    private static final int SLACK = 6;
    // Server: a charge nobody lets go of is dropped after this (ticks).
    private static final int CHARGE_TIMEOUT = 400;
    // A launch tick still reads as "on the ground", so the landing only counts after this.
    private static final int LANDING_DELAY = 4;
    private static final int FALL_GRACE = 20;
    // The shaft: how many layers above the head are carved ahead of the body each tick, its radius (Tier 10 1.4 blocks,
    // +0.12 a tier: Tier 0 2.6, a hole 5 wide), the blocks one player and all of them together may break a tick, and one
    // block in FLY_EVERY flies as a real block (soulsBlocosVoando).
    private static final int BORE_AHEAD = 16;
    // The client launches itself before the server hears of it and sends its position a tick or more late: the shaft
    // follows the flight it expects (launch Y and speed) this many ticks ahead, so a fast jump never meets the rock
    // before it breaks (Stark 2026-12-04: the head hit the ceiling in the first blocks and fell back).
    private static final int BORE_LEAD_TICKS = 3;
    private static final double BORE_RADIUS_T10 = 1.4;
    private static final double BORE_RADIUS_PER_TIER = 0.12;
    private static final int BORE_PER_TICK = 700;
    private static final int BORE_WORLD_PER_TICK = 1400;
    private static final int FLY_EVERY = 7;
    private static final int BORE_FLAGS = net.minecraft.world.level.block.Block.UPDATE_CLIENTS
            | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;
    private static long boreTick = -1;
    private static int boreWorldLeft = BORE_WORLD_PER_TICK;
    // Vanilla player physics: gravity per tick and the air drag on the vertical speed.
    private static final double GRAVITY = 0.08;
    private static final double DRAG = 0.98;

    private record Charging(long since, int lastSound) {
    }

    // Server: who is charging right now, since when (game time).
    private static final Map<UUID, Charging> CHARGING = new HashMap<>();

    private SuperJump() {
    }

    // ---------------------------------------------------------------- shared rules (both sides)

    public static int tier(Player player) {
        return Mth.clamp(player.getData(ModAttachments.POWER).tier, 0, Tiers.HUMANO);
    }

    // Ticks to a full charge at this tier.
    public static int fullCharge(int tier) {
        return FULL_BASE + (Tiers.HUMANO - Mth.clamp(tier, 0, Tiers.HUMANO)) * FULL_PER_TIER;
    }

    // How full a charge of this many ticks is, 0 (just past the tap) to 1.
    public static float progress(int tier, int ticks) {
        int full = fullCharge(tier);
        return Mth.clamp((ticks - MIN_CHARGE) / (float) Math.max(1, full - MIN_CHARGE), 0, 1);
    }

    // The jump's height (blocks) for a charge of this many ticks at this tier.
    public static double height(int tier, int ticks) {
        int t = Mth.clamp(tier, 0, Tiers.HUMANO);
        double max = MAX_HEIGHT_T10 + (MAX_HEIGHT_T0 - MAX_HEIGHT_T10) * (Tiers.HUMANO - t) / Tiers.HUMANO;
        return MIN_HEIGHT + (max - MIN_HEIGHT) * progress(t, ticks);
    }

    // The upward speed that climbs exactly this high with the player's gravity and air drag.
    public static double velocityFor(double height) {
        double lo = 0;
        double hi = 12;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) / 2;
            if (apex(mid) < height) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return hi;
    }

    // How high a jump launched at speed v has climbed after this many ticks (it stays at its top once there).
    private static double rise(double v, long ticks) {
        double y = 0;
        for (long i = 0; i < ticks && i < 400 && v > 0; i++) {
            y += v;
            v = (v - GRAVITY) * DRAG;
        }
        return y;
    }

    private static double apex(double v) {
        double y = 0;
        for (int i = 0; i < 2000 && v > 0; i++) {
            y += v;
            v = (v - GRAVITY) * DRAG;
        }
        return y;
    }

    // The player has a soul: only they get the super jump (see the class comment).
    public static boolean hasSoul(Player player) {
        String power = player.getData(ModAttachments.POWER).power;
        return power != null && !power.isEmpty();
    }

    // May this player charge (or keep charging) right now? Crouched, on the ground, free to move, with a soul, in combat
    // mode, out of the arenas. Both sides (the server is told the crouch a moment late, so it doesn't check that one).
    public static boolean canCharge(Player player) {
        return hasSoul(player) && player.onGround() && Movement.free(player)
                // only in combat mode (Stark 2026-12-04): out of it, Shift + Space is just Minecraft's jump
                && com.starkinhon.battlegroundsmod.combat.CombatMode.in(player)
                && !com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(player.level().dimension());
    }

    // ---------------------------------------------------------------- server

    // The client started charging (true) or stopped without jumping (false).
    public static void onCharge(ServerPlayer player, boolean on) {
        if (!on) {
            CHARGING.remove(player.getUUID());
            return;
        }
        long now = player.level().getGameTime();
        if (!canCharge(player) || Freeze.isFrozen(player) || now + SLACK < Movement.data(player).superJumpReadyAt) {
            return;
        }
        CHARGING.put(player.getUUID(), new Charging(now, -100));
        int tier = tier(player);
        // the wind drawn in under the feet, deeper the higher the tier
        level(player).playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_CHARGE, SoundSource.PLAYERS,
                0.7f, 1.25f - (Tiers.HUMANO - tier) * 0.04f);
    }

    // The client let go after `ticks` of charge and already jumped.
    public static void onLaunch(ServerPlayer player, int ticks) {
        Charging charging = CHARGING.remove(player.getUUID());
        if (ticks < MIN_CHARGE || Freeze.isFrozen(player) || !hasSoul(player)
                || com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(player.level().dimension())) {
            return;
        }
        long now = player.level().getGameTime();
        // never more charge than the server saw go by. A charge the server lost track of (its start came in late, or its
        // dust stopped on a hiccup of the ground under the feet) still jumps, at most a full charge: the client already
        // launched itself, and without this the jump would break no ceiling and land with fall damage.
        int full = fullCharge(tier(player));
        int held = charging != null ? (int) Math.min(ticks, now - charging.since() + SLACK) : Math.min(ticks, full);
        int tier = tier(player);
        float progress = progress(tier, held);
        double height = height(tier, held);
        MovementData data = Movement.data(player);
        data.superJumpReadyAt = now + COOLDOWN;
        data.superJumpAt = now;
        data.superJumpAirborne = true;
        data.superJumpPeak = player.getY();
        data.superJumpTop = player.getY() + height;
        data.superJumpCarved = (int) Math.floor(player.getEyeY());
        data.superJumpBase = player.getY();
        data.superJumpV0 = velocityFor(height);
        player.resetFallDistance();
        ServerLevel level = level(player);
        Vec3 feet = player.position();
        int ground = Smoke.groundColor(level, feet);
        Smoke.superJumpLaunch(level, feet, ground, soulColor(player), height);
        level.playSound(null, feet.x, feet.y, feet.z, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS,
                0.8f + progress * 0.6f, 1.2f - progress * 0.45f);
        if (height >= 30) {
            // a big one breaks the air (the flight's boom)
            level.playSound(null, feet.x, feet.y, feet.z, ModSounds.VOO_BOOM.get(), SoundSource.PLAYERS,
                    0.6f + progress * 0.6f, 1.1f - progress * 0.2f);
        }
    }

    // Every server tick for each player: the charge's dust and sound, and the landing.
    public static void tick(ServerPlayer player) {
        Charging charging = CHARGING.get(player.getUUID());
        long now = player.level().getGameTime();
        if (charging != null) {
            if (!player.isAlive() || now - charging.since() > CHARGE_TIMEOUT || now < charging.since()
                    || !canCharge(player) && now - charging.since() > SLACK) {
                CHARGING.remove(player.getUUID());
            } else {
                chargeFx(player, charging, now);
            }
        }
        MovementData data = Movement.data(player);
        if (!data.superJumpAirborne) {
            return;
        }
        data.superJumpPeak = Math.max(data.superJumpPeak, player.getY());
        bore(player, data, now);
        long since = now - data.superJumpAt;
        if (since < 0 || player.isInWater() || player.isInLava() || player.onClimbable() || player.isSpectator() || !player.isAlive()
                || player.getAbilities().flying) {
            // the flight or the water took over: the landing is theirs (no impact), the protection ends
            data.superJumpAirborne = false;
            return;
        }
        if (since >= LANDING_DELAY && player.onGround()) {
            data.superJumpAirborne = false;
            data.superJumpFallUntil = now + FALL_GRACE;
            land(player, data.superJumpPeak - player.getY());
        }
    }

    // Tears the shaft above the head a few layers ahead of the body (see the class comment).
    private static void bore(ServerPlayer player, MovementData data, long now) {
        ServerLevel level = level(player);
        int top = (int) Math.floor(data.superJumpTop + player.getBbHeight());
        if (data.superJumpCarved > top || !com.starkinhon.battlegroundsmod.combat.BlockRules.canBreak(level)) {
            return;
        }
        if (now != boreTick) {
            boreTick = now;
            boreWorldLeft = BORE_WORLD_PER_TICK;
        }
        int left = Math.min(BORE_PER_TICK, boreWorldLeft);
        if (left <= 0) {
            return;
        }
        int head = (int) Math.floor(player.getY() + player.getBbHeight());
        // where the body is expected a few ticks from now (it may already be there on the client)
        int expected = (int) Math.floor(data.superJumpBase + rise(data.superJumpV0, now - data.superJumpAt + BORE_LEAD_TICKS) + player.getBbHeight());
        int from = Math.max(data.superJumpCarved, head);
        int to = Math.min(top, Math.max(head, expected) + BORE_AHEAD);
        double r = BORE_RADIUS_T10 + (Tiers.HUMANO - tier(player)) * BORE_RADIUS_PER_TIER;
        int r1 = (int) Math.ceil(r);
        double cx = player.getX();
        double cz = player.getZ();
        boolean fly = com.starkinhon.battlegroundsmod.combat.BlocosVoando.on(level);
        int broken = 0;
        int y = from;
        for (; y <= to && broken < left; y++) {
            // a tough block right above the body: the shaft (and the jump) ends under it
            net.minecraft.core.BlockPos axis = net.minecraft.core.BlockPos.containing(cx, y, cz);
            net.minecraft.world.level.block.state.BlockState onAxis = level.getBlockState(axis);
            if (!onAxis.isAir() && com.starkinhon.battlegroundsmod.combat.BeamBore.tough(level, axis, onAxis)) {
                data.superJumpCarved = Integer.MAX_VALUE;
                break;
            }
            for (int x = -r1; x <= r1 && broken < left; x++) {
                for (int z = -r1; z <= r1 && broken < left; z++) {
                    net.minecraft.core.BlockPos bp = net.minecraft.core.BlockPos.containing(cx + x, y, cz + z);
                    double dx = bp.getX() + 0.5 - cx;
                    double dz = bp.getZ() + 0.5 - cz;
                    // a rough edge, each block a little in or out of the circle
                    double rr = r * (0.85 + 0.25 * com.starkinhon.battlegroundsmod.combat.Ruin.noise(bp.getX() * 0.7, y * 0.7, bp.getZ() * 0.7, 23));
                    if (dx * dx + dz * dz > rr * rr || !level.isLoaded(bp)) {
                        continue;
                    }
                    net.minecraft.world.level.block.state.BlockState state = level.getBlockState(bp);
                    if (state.isAir()) {
                        continue;
                    }
                    if (com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, bp, state)) {
                        broken++;
                        continue;
                    }
                    if (!state.getFluidState().isEmpty() || com.starkinhon.battlegroundsmod.combat.BeamBore.tough(level, bp, state)) {
                        continue;
                    }
                    boolean flown = false;
                    if (fly && Math.floorMod(bp.hashCode() + now, FLY_EVERY) == 0) {
                        // thrown up and out of the shaft
                        Vec3 out = new Vec3(dx, 0, dz);
                        out = out.lengthSqr() < 1.0E-4 ? Vec3.ZERO : out.normalize();
                        Vec3 v = out.scale(0.3 + 0.3 * com.starkinhon.battlegroundsmod.combat.BlocosVoando.random())
                                .add(0, 0.6 + 0.5 * com.starkinhon.battlegroundsmod.combat.BlocosVoando.random(), 0);
                        flown = com.starkinhon.battlegroundsmod.combat.BlocosVoando.tear(level, bp, state, v);
                    }
                    if (!flown) {
                        com.starkinhon.battlegroundsmod.combat.BlockBreakFx.erase(level, bp, state, BORE_FLAGS);
                    }
                    if (level.getBlockState(bp).isAir()) {
                        broken++;
                    }
                }
            }
        }
        if (data.superJumpCarved != Integer.MAX_VALUE) {
            // a layer the budget cut short is done again next tick
            data.superJumpCarved = broken >= left ? Math.max(from, y - 1) : y;
        }
        boreWorldLeft -= broken;
    }

    private static void chargeFx(ServerPlayer player, Charging charging, long now) {
        int held = (int) (now - charging.since());
        int tier = tier(player);
        float progress = progress(tier, held);
        ServerLevel level = level(player);
        Vec3 feet = player.position();
        Smoke.superJumpCharge(level, feet, Smoke.groundColor(level, feet), soulColor(player), progress, held);
        if (progress >= 1 && charging.lastSound() < fullCharge(tier)) {
            // fully charged: the air pulled in, once
            level.playSound(null, feet.x, feet.y, feet.z, SoundEvents.BREEZE_INHALE, SoundSource.PLAYERS, 0.8f, 0.7f);
            CHARGING.put(player.getUUID(), new Charging(charging.since(), held));
        }
    }

    // Touched down after a super jump: the impact, as strong as the drop was long. No fall damage (ignoresFall).
    private static void land(ServerPlayer player, double drop) {
        if (drop < 4) {
            return;
        }
        ServerLevel level = level(player);
        Vec3 feet = player.position();
        double k = Mth.clamp(drop / 120.0, 0, 1);
        Smoke.groundWave(level, feet, Smoke.groundColor(level, feet), 0.25 + k * 0.45);
        SoundEvent sound = drop >= 25 ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
        level.playSound(null, feet.x, feet.y, feet.z, sound, SoundSource.PLAYERS, 0.7f + (float) k * 0.6f, 1.0f - (float) k * 0.25f);
        PacketDistributor.sendToPlayer(player, new ModPayloads.ScreenShake(0.3f + (float) k * 1.0f, 6 + (int) Math.round(k * 10)));
    }

    // LivingFallEvent: a super jump in the air lands with no damage.
    public static boolean ignoresFall(Player player) {
        MovementData data = Movement.data(player);
        if (data.superJumpAirborne) {
            return true;
        }
        // The server guesses the player's next step by itself and can see the ground a tick before the client's landing
        // (the one that carries the fall) arrives: that one fall is still the super jump's.
        if (player.level().getGameTime() <= data.superJumpFallUntil) {
            data.superJumpFallUntil = -1;
            return true;
        }
        return false;
    }

    private static int soulColor(Player player) {
        PowerData data = player.getData(ModAttachments.POWER);
        Power power = Powers.get(data.power);
        return power != null ? power.color() : 0xFFFFFF;
    }

    private static ServerLevel level(ServerPlayer player) {
        return player.serverLevel();
    }

    public static void forget(UUID id) {
        CHARGING.remove(id);
    }

    public static void resetStatics() {
        CHARGING.clear();
    }
}
