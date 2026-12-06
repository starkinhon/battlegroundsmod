// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.fight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The Fight Team Rod (Stark 2026-12-05): left click puts mobs on the red team, right click on the blue team (they glow
// in the team's color), middle click starts the fight. Each fighter goes after the closest living member of the other
// team, switching when it dies; allies never hurt each other, area skills included. When a team is gone the other one
// wins. Fighting is FightRod's machinery (enemyOf, the forced target, FightGoal for mobs that can't attack).
// The glow color comes from two scoreboard teams that only hold mobs while they are picked, removed at every start
// and stop of the server so nothing is left in the world's save.
public final class TeamFight {
    private static final String RED = "souls_rod_red";
    private static final String BLUE = "souls_rod_blue";
    private static final int GLOW_TICKS = 20 * 60 * 10;

    private static final class Pick {
        final Set<Mob> red = new LinkedHashSet<>();
        final Set<Mob> blue = new LinkedHashSet<>();
    }

    private static final class Fight {
        final UUID owner;
        final Set<Mob> red;
        final Set<Mob> blue;

        Fight(UUID owner, Set<Mob> red, Set<Mob> blue) {
            this.owner = owner;
            this.red = red;
            this.blue = blue;
        }

        Set<Mob> foes(Mob mob) {
            return red.contains(mob) ? blue : red;
        }
    }

    private static final Map<UUID, Pick> PICKS = new HashMap<>();
    private static final List<Fight> FIGHTS = new ArrayList<>();
    private static final Map<Mob, Fight> FIGHTER = new IdentityHashMap<>();
    private static final Map<Mob, Mob> ENEMY = new IdentityHashMap<>();

    private TeamFight() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingIncomingDamageEvent.class, TeamFight::onDamage);
        NeoForge.EVENT_BUS.addListener(TeamFight::onServerTick);
        NeoForge.EVENT_BUS.addListener(TeamFight::onServerStarted);
        NeoForge.EVENT_BUS.addListener(TeamFight::onServerStopping);
    }

    // The team enemy this mob is after right now, or null when it is not in a team fight.
    static Mob enemyOf(Mob mob) {
        Mob enemy = ENEMY.get(mob);
        return enemy != null && alive(enemy) && FIGHTER.containsKey(mob) ? enemy : null;
    }

    // Left click (red) or right click (blue) on a mob. Again on the same team takes it out; on the other team moves it.
    static void pick(ServerPlayer player, Mob mob, boolean red) {
        Pick pick = PICKS.computeIfAbsent(player.getUUID(), id -> new Pick());
        prune(pick);
        Set<Mob> mine = red ? pick.red : pick.blue;
        Set<Mob> other = red ? pick.blue : pick.red;
        ServerLevel level = (ServerLevel) mob.level();
        if (mine.remove(mob)) {
            unmark(mob);
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.team_out", mob.getDisplayName())
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        other.remove(mob);
        for (Pick another : PICKS.values()) {
            if (another != pick) {
                another.red.remove(mob);
                another.blue.remove(mob);
            }
        }
        mine.add(mob);
        mark(level, mob, red);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 1f, red ? 1.2f : 1.6f);
        player.displayClientMessage(Component.translatable(
                red ? "message.soulsbattlegrounds.creator_rod.team_red" : "message.soulsbattlegrounds.creator_rod.team_blue",
                mob.getDisplayName(), mine.size()).withStyle(red ? ChatFormatting.RED : ChatFormatting.BLUE), true);
    }

    // Middle click: starts the picked teams' fight. With nothing picked, stops this player's running fights.
    static void start(ServerPlayer player) {
        Pick pick = PICKS.get(player.getUUID());
        if (pick != null) {
            prune(pick);
        }
        if (pick == null || pick.red.isEmpty() || pick.blue.isEmpty()) {
            if ((pick == null || pick.red.isEmpty() && pick.blue.isEmpty()) && stopAll(player.getUUID())) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.team_stopped")
                        .withStyle(ChatFormatting.GRAY), true);
                return;
            }
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.team_need")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        PICKS.remove(player.getUUID());
        Fight fight = new Fight(player.getUUID(), new LinkedHashSet<>(pick.red), new LinkedHashSet<>(pick.blue));
        ServerLevel level = player.serverLevel();
        for (Set<Mob> side : List.of(fight.red, fight.blue)) {
            for (Mob mob : side) {
                unmark(mob);
                remove(mob);
                FightRod.release(mob);
                Pacific.release(mob);
                FIGHTER.put(mob, fight);
                if (!FightRod.canFightOnItsOwn(mob) && mob instanceof PathfinderMob pathfinder) {
                    FightGoal.addTo(pathfinder);
                }
                if (mob.level() instanceof ServerLevel mobLevel) {
                    mobLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER, mob.getX(), mob.getY(1.0) + 0.3, mob.getZ(), 6,
                            mob.getBbWidth() * 0.4, 0.2, mob.getBbWidth() * 0.4, 0);
                }
            }
        }
        FIGHTS.add(fight);
        for (Set<Mob> side : List.of(fight.red, fight.blue)) {
            for (Mob mob : side) {
                retarget(mob, fight);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.6f, 1.2f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.team_fight", fight.red.size(), fight.blue.size())
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    // Sneak + right click in the air: drops the picks.
    static void clear(ServerPlayer player) {
        Pick pick = PICKS.remove(player.getUUID());
        if (pick != null) {
            pick.red.forEach(TeamFight::unmark);
            pick.blue.forEach(TeamFight::unmark);
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod.team_cleared")
                .withStyle(ChatFormatting.GRAY), true);
    }

    // Out of any team fight and any pick (the Fight Rod or the Pacific Rod took it).
    static void remove(Mob mob) {
        Fight fight = FIGHTER.remove(mob);
        if (fight != null) {
            fight.red.remove(mob);
            fight.blue.remove(mob);
        }
        ENEMY.remove(mob);
        for (Pick pick : PICKS.values()) {
            if (pick.red.remove(mob) | pick.blue.remove(mob)) {
                unmark(mob);
            }
        }
    }

    private static boolean stopAll(UUID owner) {
        boolean any = false;
        for (Fight fight : List.copyOf(FIGHTS)) {
            if (fight.owner.equals(owner)) {
                end(fight);
                any = true;
            }
        }
        return any;
    }

    private static void end(Fight fight) {
        FIGHTS.remove(fight);
        for (Set<Mob> side : List.of(fight.red, fight.blue)) {
            for (Mob mob : side) {
                if (FIGHTER.get(mob) == fight) {
                    FIGHTER.remove(mob);
                    ENEMY.remove(mob);
                }
            }
        }
    }

    private static void retarget(Mob mob, Fight fight) {
        Mob best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Mob foe : fight.foes(mob)) {
            if (alive(foe) && foe.level() == mob.level()) {
                double distance = mob.distanceToSqr(foe);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = foe;
                }
            }
        }
        if (best == null) {
            ENEMY.remove(mob);
            return;
        }
        ENEMY.put(mob, best);
        FightRod.aim(mob, best);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        PICKS.values().forEach(TeamFight::prune);
        if (FIGHTS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        for (Fight fight : List.copyOf(FIGHTS)) {
            for (Set<Mob> side : List.of(fight.red, fight.blue)) {
                side.removeIf(mob -> {
                    if (alive(mob)) {
                        return false;
                    }
                    FIGHTER.remove(mob);
                    ENEMY.remove(mob);
                    return true;
                });
            }
            if (fight.red.isEmpty() || fight.blue.isEmpty()) {
                end(fight);
                announce(server, fight);
                continue;
            }
            for (Set<Mob> side : List.of(fight.red, fight.blue)) {
                for (Mob mob : side) {
                    Mob enemy = ENEMY.get(mob);
                    if (enemy == null || !alive(enemy) || !fight.foes(mob).contains(enemy)) {
                        retarget(mob, fight);
                    } else if (mob.tickCount % 10 == 0) {
                        FightRod.aim(mob, enemy);
                    }
                }
            }
        }
    }

    private static void announce(MinecraftServer server, Fight fight) {
        ServerPlayer owner = server.getPlayerList().getPlayer(fight.owner);
        if (owner == null) {
            return;
        }
        boolean redWon = !fight.red.isEmpty();
        boolean draw = fight.red.isEmpty() && fight.blue.isEmpty();
        String key = draw ? "team_draw" : redWon ? "team_red_won" : "team_blue_won";
        owner.displayClientMessage(Component.translatable("message.soulsbattlegrounds.creator_rod." + key)
                .withStyle(draw ? ChatFormatting.GRAY : redWon ? ChatFormatting.RED : ChatFormatting.BLUE, ChatFormatting.BOLD), true);
        owner.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1f);
    }

    // Allies never hurt each other, whatever hits (a punch, a skill, an explosion credited to the mob).
    private static void onDamage(LivingIncomingDamageEvent event) {
        if (FIGHTER.isEmpty() || !(event.getEntity() instanceof Mob victim) || !(event.getSource().getEntity() instanceof Mob attacker)
                || attacker == victim) {
            return;
        }
        Fight fight = FIGHTER.get(victim);
        if (fight != null && FIGHTER.get(attacker) == fight && fight.red.contains(victim) == fight.red.contains(attacker)) {
            event.setCanceled(true);
        }
    }

    private static void prune(Pick pick) {
        pick.red.removeIf(mob -> {
            if (alive(mob)) {
                return false;
            }
            unmark(mob);
            return true;
        });
        pick.blue.removeIf(mob -> {
            if (alive(mob)) {
                return false;
            }
            unmark(mob);
            return true;
        });
    }

    private static void mark(ServerLevel level, Mob mob, boolean red) {
        Scoreboard scoreboard = level.getServer().getScoreboard();
        PlayerTeam current = mob.getTeam() instanceof PlayerTeam team ? team : null;
        // A mob already on someone else's team keeps it (it glows white).
        if (current == null || isOurs(current)) {
            scoreboard.addPlayerToTeam(mob.getScoreboardName(), team(scoreboard, red));
        }
        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS, 0, false, false));
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, mob.getX(), mob.getY(0.5), mob.getZ(), 20,
                mob.getBbWidth() * 0.5, mob.getBbHeight() * 0.4, mob.getBbWidth() * 0.5, 0.1);
    }

    private static void unmark(Mob mob) {
        mob.removeEffect(MobEffects.GLOWING);
        MinecraftServer server = mob.getServer();
        if (server == null) {
            return;
        }
        Scoreboard scoreboard = server.getScoreboard();
        PlayerTeam current = scoreboard.getPlayersTeam(mob.getScoreboardName());
        if (current != null && isOurs(current)) {
            scoreboard.removePlayerFromTeam(mob.getScoreboardName(), current);
        }
    }

    private static boolean isOurs(PlayerTeam team) {
        return RED.equals(team.getName()) || BLUE.equals(team.getName());
    }

    private static PlayerTeam team(Scoreboard scoreboard, boolean red) {
        String name = red ? RED : BLUE;
        PlayerTeam team = scoreboard.getPlayerTeam(name);
        if (team == null) {
            team = scoreboard.addPlayerTeam(name);
            team.setColor(red ? ChatFormatting.RED : ChatFormatting.BLUE);
        }
        return team;
    }

    private static boolean alive(Entity entity) {
        return entity.isAlive() && !entity.isRemoved();
    }

    private static void dropTeams(MinecraftServer server) {
        Scoreboard scoreboard = server.getScoreboard();
        for (String name : new String[] { RED, BLUE }) {
            PlayerTeam team = scoreboard.getPlayerTeam(name);
            if (team != null) {
                scoreboard.removePlayerTeam(team);
            }
        }
    }

    private static void onServerStarted(ServerStartedEvent event) {
        dropTeams(event.getServer());
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        PICKS.clear();
        FIGHTS.clear();
        FIGHTER.clear();
        ENEMY.clear();
        dropTeams(event.getServer());
    }
}
