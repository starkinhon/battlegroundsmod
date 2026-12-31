// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.BossFlightLock;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Voo (Bukujutsu), the Dragon Ball technique (Stark 2026-11-10: universe techniques are the player's, they work in every
// universe). Learned from Gohan (npc/Npcs). Once learned: jump twice to take off, like the creative flight.
// The flight itself is the approved page's (forja voo/voo.html, Stark 2026-11-10 "bem melhor"): the client moves the
// player (client/FlightClient: cruise, arcs in the turns, the boost on Ctrl) and the server only allows it, pays it
// and tells everyone around how that player flies (FlightState), so they see the pose, the shell and the trail.
// Flying burns attack stamina (Stark 2026-11-10): more while cruising, a lot with the boost; floating still costs
// nothing and lets it fill back up (after his test the same day: it ran out too fast and he did not know how to get it
// back). Running low the player is "tired": the boost goes out and they glide down to the ground instead of dropping
// (never exhausted by flying, that is for fights). Without a power (no stamina) it burns hunger like before.
// No flying in the challenge arenas (Stark 2026-11-10; Kuririn was born dead when he came in flying).
public final class Flight {
    public static final String TECHNIQUE = "voo";
    private static final int MIN_FOOD = 6;
    // stamina, % of the max per second
    private static final double CRUISE_COST = 0.7;
    private static final double BOOST_COST = 3.5;
    // % paid at once when the boost goes off (the burst)
    private static final double BURST_COST = 2.5;
    // below this % they are tired (glide down, no boost); taking off again needs TAKEOFF_PCT
    private static final double TIRED_PCT = 3.0;
    private static final double TAKEOFF_PCT = 10.0;
    private static final double BOOST_MIN_PCT = 12.0;

    // Minecraft's own flying push (Abilities default)
    private static final float VANILLA_SPEED = 0.05f;

    public static final int FLYING = 1, BOOST = 2, TIRED = 4;
    // only for the flying Dragon Ball souls (boss/AirCombat, universe/SkyPassers): arms crossed, standing up while it
    // moves (Freeza floating by), the right hand waving
    public static final int CROSSED = 8, UPRIGHT = 16, WAVE = 32;
    // the combat flight (combat/AirFight): standing up in the fighting stance, facing the target
    public static final int COMBAT = 64;
    // a soul flown by the combat flight's page on a client (client/PreviewFight), taken by one of the player's skills
    // (a real stun or a hold): the server moves it, the page follows it until the skill lets go
    public static final int HELD = 128;
    // with TIRED: the air combat is off in this world and this player is in combat mode (BossFlightLock.AIR_COMBAT_OFF):
    // down fast, the fight is waiting on the ground
    public static final int DIVE = 256;

    private static final Map<UUID, Integer> SENT = new HashMap<>();
    private static final Map<UUID, Boolean> BOOSTING = new HashMap<>();
    private static final Map<UUID, Boolean> TIRED_NOW = new HashMap<>();
    // flying and paying for it this tick (cruising or boosting): no stamina coming back meanwhile
    private static final java.util.Set<UUID> PAYING = new java.util.HashSet<>();

    private Flight() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Flight::onTick);
        NeoForge.EVENT_BUS.addListener(Flight::onStartTracking);
        NeoForge.EVENT_BUS.addListener(Flight::onLogout);
    }

    public static boolean knows(ServerPlayer player) {
        return player.getData(ModAttachments.TECHNIQUES).contains(TECHNIQUE);
    }

    // The combat flight (K while flying: locked on the target, the approved page's fight) is Dragon Ball's only (Stark
    // 2026-11-13): a player with Goku, Vegeta, Freeza, Piccolo, Kame, Kuririn or Bills. Any other power flies the normal
    // way, as before.
    public static boolean dbPower(net.minecraft.world.entity.LivingEntity entity) {
        String power = entity.getData(ModAttachments.POWER).power;
        if (power == null) {
            return false;
        }
        for (com.starkinhon.battlegroundsmod.power.Power p : java.util.List.of(com.starkinhon.battlegroundsmod.power.Powers.GOKU,
                com.starkinhon.battlegroundsmod.power.Powers.VEGETA, com.starkinhon.battlegroundsmod.power.Powers.FREEZA,
                com.starkinhon.battlegroundsmod.power.Powers.PICCOLO, com.starkinhon.battlegroundsmod.power.Powers.KAME,
                com.starkinhon.battlegroundsmod.power.Powers.KURIRIN, com.starkinhon.battlegroundsmod.power.Powers.DESTRUCTION_GOD)) {
            if (p.id().equals(power)) {
                return true;
            }
        }
        return false;
    }

    // Whether player is flying with the technique right now (not the creative flight).
    public static boolean flying(Player player) {
        return player instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator() && sp.getAbilities().flying && knows(sp);
    }

    // On the boost right now (the souls flying at them read it: AirCombat's clash of fists).
    public static boolean boosting(Player player) {
        return BOOSTING.getOrDefault(player.getUUID(), false) && flying(player);
    }

    // Whether the flight is paying stamina right now (Stamina keeps it from filling back up then).
    public static boolean paying(Player player) {
        return PAYING.contains(player.getUUID()) && flying(player);
    }

    private static boolean inArena(ServerPlayer player) {
        // the introduction's desert is an arena build, and its Goku x Vegeta is a fight in the air (intro/IntroScript)
        return ChallengeArenas.isArena(player.level().dimension()) && !com.starkinhon.battlegroundsmod.intro.Intro.active(player);
    }

    // The client asks for the boost (Ctrl while flying) or lets it go.
    public static void boost(ServerPlayer player, boolean on) {
        if (!on) {
            BOOSTING.remove(player.getUUID());
            return;
        }
        // on Gaara's sand platform Ctrl is the platform's own burst (Minecraft's sprint flight): no boost, no stamina for it
        if (!flying(player) || com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.flying(player) || TIRED_NOW.getOrDefault(player.getUUID(), false) || BOOSTING.getOrDefault(player.getUUID(), false)) {
            return;
        }
        if (Stamina.drains(player)) {
            if (pct(player) < BOOST_MIN_PCT) {
                return;
            }
            Stamina.tire(player, BURST_COST, TIRED_PCT);
        }
        BOOSTING.put(player.getUUID(), true);
    }

    private static double pct(ServerPlayer player) {
        return Stamina.get(player) / Math.max(1, Stamina.max(player)) * 100;
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // The end-game boss fights hold everyone in them on the ground (boss/BossFlightLock, Stark 2026-11-20).
        String lock = BossFlightLock.key(player);
        boolean lockBegan = BossFlightLock.began(player, lock != null);
        if (lock != null && com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.flying(player)) {
            // the sand platform lands the way it always does (slow fall)
            com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.dropPlatform(player);
            BossFlightLock.tell(player, lock);
        }
        if (player.isCreative() || player.isSpectator() || !knows(player)) {
            if (lock != null && player.getAbilities().flying && !player.isCreative() && !player.isSpectator()) {
                // any other flight (a lent one, a mod's): no flying here either
                player.getAbilities().flying = false;
                player.fallDistance = 0;
                player.onUpdateAbilities();
                BossFlightLock.refused(player, lock);
            }
            release(player);
            send(player, 0);
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.gloved(player)) {
            // held down in Itadori's ring; mayfly stays, there are no blocks under them there
            if (player.getAbilities().flying) {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            send(player, 0);
            return;
        }
        // Gaara's sand platform runs its own flight (speed and stamina) while it lasts.
        if (com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.flying(player)) {
            return;
        }
        Abilities abilities = player.getAbilities();
        boolean changed = false;
        boolean stamina = Stamina.drains(player);
        boolean arena = inArena(player);
        boolean descending = false;
        if (lock != null && abilities.flying) {
            descending = BossFlightLock.descending(player, lockBegan);
            if (!descending) {
                // a take-off under the lock: back down at once, with the boss's message
                abilities.flying = false;
                player.fallDistance = 0;
                changed = true;
                BossFlightLock.refused(player, lock);
            }
        } else if (!abilities.flying) {
            BossFlightLock.landed(player);
        }
        boolean barred = lock != null && BossFlightLock.barred(player);
        // Turned off in the Experiência do jogador menu (Técnicas tab, Stark 2026-11-26: it got in the way in PvP): no
        // take-off; caught in the air, they glide down like when tired and the double jump is the normal one again.
        boolean off = !com.starkinhon.battlegroundsmod.world.SoulsRules.flight(player);
        // Taking off needs some stamina left (or food without a power); never in an arena, nor right after a take-off
        // the boss refused (the jump can still be tapped otherwise, so the next try shows the message again).
        boolean may = !arena && !barred
                && (abilities.flying || !off && (stamina ? pct(player) >= TAKEOFF_PCT : player.getFoodData().getFoodLevel() > MIN_FOOD));
        if (abilities.mayfly != may) {
            abilities.mayfly = may;
            if (!may && abilities.flying) {
                abilities.flying = false;
            }
            changed = true;
        }
        // The client moves the player itself (FlightClient): Minecraft's own flying push stays at zero.
        if (Math.abs(abilities.getFlyingSpeed()) > 1e-4) {
            abilities.setFlyingSpeed(0);
            changed = true;
        }
        int state = 0;
        if (abilities.flying) {
            player.fallDistance = 0;
            // caught in the air by a boss fight: out of breath, gliding down to land (no boost, no climbing)
            boolean tired = TIRED_NOW.getOrDefault(player.getUUID(), false) || descending || off;
            boolean boosting = BOOSTING.getOrDefault(player.getUUID(), false) && !tired;
            if (stamina) {
                double speed = player.getDeltaMovement().length() * 20;
                double cost = boosting ? BOOST_COST : speed > 3 ? CRUISE_COST : 0;
                if (cost > 0) {
                    PAYING.add(player.getUUID());
                    Stamina.tire(player, cost / 20.0, TIRED_PCT);
                } else {
                    PAYING.remove(player.getUUID());
                }
                if (!tired && pct(player) <= TIRED_PCT + 0.01) {
                    tired = true;
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.flight_tired_stamina"), true);
                }
            } else {
                player.causeFoodExhaustion(boosting ? 0.06f : 0.025f);
                if (!tired && player.getFoodData().getFoodLevel() <= MIN_FOOD) {
                    tired = true;
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.flight_tired"), true);
                }
            }
            if (tired) {
                BOOSTING.remove(player.getUUID());
                boosting = false;
            }
            TIRED_NOW.put(player.getUUID(), tired);
            // the combat flight's ki dash (rush) counts as a boost for whoever watches: the aura only lights on it
            boolean rush = com.starkinhon.battlegroundsmod.combat.AirFight.dashing(player);
            state = FLYING | (boosting || rush ? BOOST : 0) | (tired ? TIRED : 0) | (descending && BossFlightLock.toFight(lock) ? DIVE : 0)
                    | (com.starkinhon.battlegroundsmod.combat.AirFight.active(player) ? COMBAT : 0);
        } else {
            BOOSTING.remove(player.getUUID());
            TIRED_NOW.remove(player.getUUID());
            PAYING.remove(player.getUUID());
        }
        if (changed) {
            player.onUpdateAbilities();
        }
        send(player, state);
    }

    // Hands the flight back to Minecraft (Stark 2026-11-13: after flying with the technique and switching to creative or
    // spectator in the air the player could not move at all). The technique keeps Minecraft's flying push at zero
    // (onTick) and changing the game mode never resets it, so the creative and the spectator flight had no push left.
    // Only a zero push is put back, so a spectator's own speed (mouse wheel) is left alone.
    // Takes away the flight the technique gave (Minecraft keeps mayfly saved with the player, so losing the technique
    // alone left them flying: Stark 2026-11-19, after the intro lent it for the desert). Only for a survival or
    // adventure player who does not know it; creative and spectator keep their own.
    public static void revoke(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || knows(player)) {
            return;
        }
        release(player);
        Abilities abilities = player.getAbilities();
        if (abilities.mayfly || abilities.flying) {
            abilities.mayfly = false;
            abilities.flying = false;
            abilities.setFlyingSpeed(VANILLA_SPEED);
            player.onUpdateAbilities();
        }
        send(player, 0);
    }

    private static void release(ServerPlayer player) {
        UUID id = player.getUUID();
        BOOSTING.remove(id);
        TIRED_NOW.remove(id);
        PAYING.remove(id);
        Abilities abilities = player.getAbilities();
        if (Math.abs(abilities.getFlyingSpeed()) < 1e-4) {
            abilities.setFlyingSpeed(VANILLA_SPEED);
            player.onUpdateAbilities();
        }
    }

    private static void send(ServerPlayer player, int state) {
        Integer last = SENT.get(player.getUUID());
        if (last != null && last == state || last == null && state == 0) {
            return;
        }
        SENT.put(player.getUUID(), state);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.FlightState(player.getId(), state));
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            // Always, also when it does not fly: a player who landed while out of this viewer's sight (far away, other
            // dimension) only had the 0 sent to whoever tracked them then, so the viewer kept the old FLYING and drew
            // them flying while they walked (Stark 2026-11-20, LAN: "aparece pra mim q ele ta voando toda hora").
            Integer state = SENT.get(target.getUUID());
            PacketDistributor.sendToPlayer(viewer, new ModPayloads.FlightState(target.getId(), state == null ? 0 : state));
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        BossFlightLock.forget(id);
        com.starkinhon.battlegroundsmod.movement.SuperJump.forget(id);
        SENT.remove(id);
        BOOSTING.remove(id);
        TIRED_NOW.remove(id);
        PAYING.remove(id);
    }

    public static void resetStatics() {
        SENT.clear();
        BOOSTING.clear();
        TIRED_NOW.clear();
        PAYING.clear();
    }
}
