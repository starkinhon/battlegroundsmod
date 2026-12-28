// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.BossSpec;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.CombatMode;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.FreshStart;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SkillSwap;
import com.starkinhon.battlegroundsmod.power.SoulSync;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Izanami;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.universe.EnergyControl;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Modo X1 (Stark 2026-12-27: "tanto para um player poder ter um X1 como se fosse um arcade videogame contra um bot, quanto
// contra um amigo"): two fighters, each with a soul picked for the fight (any of them, both always at the top tier), in the
// arena they choose, best of three rounds of 300 s.
// The soul is lent: the real character (soul, tier, items, place...) is kept in X1_BACKUP and put back when they leave, or at the
// next login if the game closed in the middle. Nobody dies here: the blow that would kill ends the round.
// Against a friend the server holds the whole menu (what each one picked, who confirmed), so it is the same on a LAN and on a
// dedicated server; against a bot the client picks alone and sends it all at once (BOT). ChallengeArenas builds the arena.
public final class X1 {
    // What the player's screens send (ModPayloads.X1Act).
    public static final int INVITE = 0, ACCEPT = 1, DECLINE = 2, PICK = 3, CONFIRM = 4, UNDO = 5, ARENA_AT = 6, ARENA_GO = 7, BOT = 8, REMATCH = 9,
            NEW_SOULS = 10, NEW_ARENA = 11, QUIT = 12, READY = 13, CANCEL_INVITE = 14, BREAKS = 15;
    // The steps (ModPayloads.X1Sync "fase").
    public static final int SOULS = 1, ARENA = 2, LOAD = 3, ROUND = 4, FIGHT = 5, KO = 6, CHANGE = 7, END = 8, LEAVING = 9;

    public static final int SECONDS = 300, WINS = 2;
    private static final int INVITE_TICKS = 20 * 30;
    // ABRE: the VS screen still opening over the first round.
    // The VS screen, the roulette of a random arena before it, and the longest the fight waits for a slow client to load.
    private static final int VS = 55, ROULETTE = 38, SLOW = 20 * 30;
    private static final int INTRO = 30, ABRE = 17, KO_TICKS = 54, WIPE = 7;
    // Between rounds: the moves see the interrupt and close themselves, whatever they left going is cut DROP ticks later, and only
    // SWEEP ticks later (their last tick over) the arena is emptied and put back. The longest it goes on being put back.
    // SEEN: the arena whole again, the screens still need a moment to draw it before they open.
    private static final int DROP = 4, SWEEP = 6, SWEEP_MAX = 80, SEEN = 8;
    private static final int COMBO = 40;
    // The longest the trip home waits for its chunks.
    private static final int HOME_WAIT = 100;

    // The client's: who it is fighting (ArenaParty.clientMate: a friend of the group is no mate then), "" = nobody.
    public static volatile String clientFoe = "";

    private record Invite(UUID from, long until) {
    }

    private static final Map<UUID, Match> MATCHES = new HashMap<>();
    // Invited player -> the invite (one at a time, the newest wins).
    private static final Map<UUID, Invite> INVITES = new HashMap<>();
    private static final java.util.Random DICE = new java.util.Random();

    private X1() {
    }

    // One X1, from the picking to the last rematch. Side 0 is P1 (whoever started it), side 1 is P2 (the friend or the bot).
    static final class Match {
        final MinecraftServer server;
        final UUID[] ids = new UUID[2];
        final String[] names = {"", ""};
        final boolean bot;
        final String[] pick = {"gojo", "sukuna"};
        final boolean[] ok = new boolean[2];
        String arena = "madara";
        boolean random;
        // the moves break the arena (P1 chooses, on the arena screen)
        boolean breaks = true;
        int phase = SOULS;
        // ticks in this phase
        int t;
        // between rounds: ticks since the arena is whole again
        int whole;
        int round;
        final int[] wins = new int[2];
        // fights won since they sat down to play
        final int[] score = new int[2];
        final boolean[] ready = new boolean[2];
        final boolean[] vote = new boolean[2];
        boolean built;
        int builtAt;
        // the winner of the round or of the fight (-1 = a draw), and how: "ko", "perfeito", "tempo", "saiu"
        int winner = -1;
        String how = "";
        int clock;
        int fought;
        LivingEntity botBody;
        float botLife = 1;
        int respawns;
        final int[] combo = new int[2];
        final int[] comboAt = new int[2];
        final Runnable[] holds = new Runnable[2];
        float sent1 = -1, sent2 = -1;
        int sentCombo;

        Match(MinecraftServer server, boolean bot) {
            this.server = server;
            this.bot = bot;
        }

        boolean fighting() {
            return phase == FIGHT;
        }

        int sideOf(Entity e) {
            return e.getUUID().equals(ids[0]) ? 0 : e.getUUID().equals(ids[1]) || e == botBody ? 1 : -1;
        }

        ServerPlayer player(int side) {
            return ids[side] == null ? null : server.getPlayerList().getPlayer(ids[side]);
        }

        LivingEntity fighter(int side) {
            return bot && side == 1 ? botBody : player(side);
        }

        List<ServerPlayer> players() {
            List<ServerPlayer> list = new ArrayList<>();
            for (int side = 0; side < 2; side++) {
                ServerPlayer p = player(side);
                if (p != null) {
                    list.add(p);
                }
            }
            return list;
        }

        // ChallengeArenas: the arena is up.
        void arenaReady() {
            built = true;
            builtAt = t;
            ready[0] = ready[1] = false;        // (they answer from inside this one)
            ChallengeArenas.x1Clean(this);
            for (int side = 0; side < 2; side++) {
                ServerPlayer p = player(side);
                if (p != null) {
                    borrow(p);
                    lend(p, pick[side]);
                    release(this, side);
                    ChallengeArenas.x1Place(this, side, p);
                    hold(this, side);
                }
            }
            send(this);
        }

        void phase(int next) {
            phase = next;
            t = 0;
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(X1::onServerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, X1::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(X1::onDamaged);
        // after the Izanami (HIGHEST), whose rewind takes a death back
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, X1::onDeath);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, X1::onLogin);
        NeoForge.EVENT_BUS.addListener(X1::onLogout);
    }

    public static void resetStatics() {
        MATCHES.clear();
        INVITES.clear();
    }

    // ---- asked from outside

    // In an X1, or in its menu against a friend.
    public static boolean busy(ServerPlayer player) {
        return MATCHES.containsKey(player.getUUID());
    }

    // The character they are playing is the X1's, not their own.
    public static boolean lent(ServerPlayer player) {
        return player.getData(ModAttachments.X1_BACKUP).active();
    }

    public static boolean rivals(Entity a, Entity b) {
        Match m = MATCHES.isEmpty() || a == null || b == null ? null : MATCHES.get(a.getUUID());
        return m != null && m.phase >= LOAD && m == MATCHES.get(b.getUUID()) && a != b;
    }

    // One of the two of an X1, player or bot (server only).
    public static boolean fights(Entity e) {
        return of(e) != null;
    }

    public static boolean clientRival(net.minecraft.world.entity.player.Player p) {
        return p.getGameProfile().getName().equals(clientFoe);
    }

    // Every soul that can fight (their character's id, "gojo", also the arena's), in the order of the challenge book.
    public static List<String> souls() {
        List<String> list = new ArrayList<>();
        for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
            for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                if (powerOf(challenge.id()) != null && ChallengeArenas.x1Arena(challenge.id())) {
                    list.add(challenge.id());
                }
            }
        }
        return list;
    }

    // The soul of a character, if a player can wear it.
    public static Power powerOf(String id) {
        try {
            String power = BossSpec.get(id).poder();
            Power p = Powers.get(power);
            return p != null && (Powers.isSub(power) || Powers.divine().contains(p)) ? p : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    // ---- the menu

    public static void act(ServerPlayer player, int act, String a, String b, String c) {
        Match m = MATCHES.get(player.getUUID());
        int side = m == null ? -1 : m.sideOf(player);
        switch (act) {
            case INVITE -> invite(player, player.server.getPlayerList().getPlayerByName(a));
            case ACCEPT -> accept(player, player.server.getPlayerList().getPlayerByName(a));
            case DECLINE -> decline(player, player.server.getPlayerList().getPlayerByName(a));
            case CANCEL_INVITE -> cancelInvites(player);
            // (c: the arena, and ";inteira" when it is not to be broken)
            case BOT -> againstBot(player, a, b, c.endsWith(WHOLE) ? c.substring(0, c.length() - WHOLE.length()) : c, !c.endsWith(WHOLE));
            case QUIT -> quit(player);
            case PICK -> {
                if (m != null && m.phase == SOULS && !m.bot && !m.ok[side] && souls().contains(a)) {
                    m.pick[side] = a;
                    send(m);
                }
            }
            case CONFIRM -> {
                if (m != null && m.phase == SOULS && !m.bot && !m.ok[side]) {
                    if (souls().contains(a)) {
                        m.pick[side] = a;
                    }
                    m.ok[side] = true;
                    if (m.ok[0] && m.ok[1]) {
                        m.phase(ARENA);
                    }
                    send(m);
                }
            }
            case UNDO -> {
                if (m != null && !m.bot && m.phase == SOULS && m.ok[side]) {
                    m.ok[side] = false;
                    send(m);
                } else if (m != null && !m.bot && m.phase == ARENA) {
                    m.phase(SOULS);
                    m.ok[side] = false;
                    send(m);
                }
            }
            case ARENA_AT -> {
                if (m != null && !m.bot && m.phase == ARENA && side == 0 && (a.isEmpty() || souls().contains(a))) {
                    m.random = a.isEmpty();
                    m.arena = a.isEmpty() ? m.arena : a;
                    send(m);
                }
            }
            case BREAKS -> {
                if (m != null && !m.bot && m.phase == ARENA && side == 0) {
                    m.breaks = !a.equals("nao");
                    send(m);
                }
            }
            case ARENA_GO -> {
                if (m != null && !m.bot && m.phase == ARENA && side == 0) {
                    start(m, a);
                }
            }
            case READY -> {
                if (m != null && m.phase == LOAD && m.built) {
                    m.ready[side] = true;
                }
            }
            case REMATCH -> {
                if (m != null && m.phase == END) {
                    m.vote[side] = true;
                    if (m.bot || m.vote[0] && m.vote[1]) {
                        newFight(m);
                        m.phase(CHANGE);
                    } else {
                        tell(m, 1 - side, "revanche", player.getDisplayName());
                    }
                    send(m);
                }
            }
            case NEW_SOULS, NEW_ARENA -> {
                // (against the bot the client goes back to its own menu, and sends BOT again)
                if (m != null && m.phase == END && !m.bot) {
                    m.phase(act == NEW_SOULS ? SOULS : ARENA);
                    if (act == NEW_SOULS) {
                        m.ok[0] = m.ok[1] = false;
                    }
                    newFight(m);
                    send(m);
                }
            }
            default -> {
            }
        }
    }

    // Why this player cannot start one now, or null.
    private static String refuses(ServerPlayer player) {
        if (busy(player)) {
            return "ocupado";
        }
        if (!player.isAlive() || player.isSpectator() || ChallengeArenas.isArena(player.level().dimension()) || ChallengeArenas.inFight(player)
                || Dungeon.inRun(player) || com.starkinhon.battlegroundsmod.intro.Intro.active(player)
                || com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.calling(player)
                || com.starkinhon.battlegroundsmod.world.TimeChamber.in(player)) {
            return "ocupado";
        }
        return null;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("message.soulsbattlegrounds.x1." + key, args);
    }

    private static void tell(Match m, int side, String key, Object... args) {
        ServerPlayer p = m.player(side);
        if (p != null) {
            p.displayClientMessage(text(key, args), false);
        }
    }

    public static void invite(ServerPlayer from, ServerPlayer to) {
        if (to == null || to == from) {
            return;
        }
        if (refuses(from) != null) {
            from.displayClientMessage(text("voce_ocupado"), true);
            return;
        }
        if (refuses(to) != null) {
            from.displayClientMessage(text("ocupado", to.getDisplayName()), false);
            sendInvite(from, "", "ocupado", to.getGameProfile().getName());
            return;
        }
        // they called you first: that is a yes
        Invite back = INVITES.get(from.getUUID());
        if (back != null && back.from().equals(to.getUUID())) {
            accept(from, to);
            return;
        }
        cancelInvites(from);
        INVITES.put(to.getUUID(), new Invite(from.getUUID(), from.server.getTickCount() + INVITE_TICKS));
        String name = from.getGameProfile().getName();
        Component yes = text("aceitar").copy().withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/soul x1 aceitar " + name)));
        Component no = text("recusar").copy().withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/soul x1 recusar " + name)));
        to.sendSystemMessage(text("chamou", from.getDisplayName()).copy().withStyle(ChatFormatting.GOLD).append(" ").append(yes).append(" ").append(no));
        to.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1f, 1.2f);
        sendInvite(to, name, "", "");
        sendInvite(from, "", "enviado", to.getGameProfile().getName());
    }

    // The invites this player has out go away (another one sent, or they gave up waiting).
    private static void cancelInvites(ServerPlayer from) {
        INVITES.entrySet().removeIf(e -> {
            if (!e.getValue().from().equals(from.getUUID())) {
                return false;
            }
            ServerPlayer to = from.server.getPlayerList().getPlayer(e.getKey());
            if (to != null) {
                sendInvite(to, "", "", "");
            }
            return true;
        });
    }

    public static void accept(ServerPlayer to, ServerPlayer from) {
        Invite invite = INVITES.get(to.getUUID());
        if (from == null || invite == null || !invite.from().equals(from.getUUID())) {
            to.displayClientMessage(text("sem_convite"), true);
            return;
        }
        INVITES.remove(to.getUUID());
        sendInvite(to, "", "", "");
        if (refuses(to) != null) {
            to.displayClientMessage(text("voce_ocupado"), true);
            return;
        }
        if (refuses(from) != null) {
            to.displayClientMessage(text("ocupado", from.getDisplayName()), false);
            return;
        }
        cancelInvites(from);
        cancelInvites(to);
        Match m = new Match(from.server, false);
        m.ids[0] = from.getUUID();
        m.ids[1] = to.getUUID();
        m.names[0] = from.getGameProfile().getName();
        m.names[1] = to.getGameProfile().getName();
        MATCHES.put(from.getUUID(), m);
        MATCHES.put(to.getUUID(), m);
        send(m);
    }

    public static void decline(ServerPlayer to, ServerPlayer from) {
        Invite invite = INVITES.get(to.getUUID());
        if (invite == null || from != null && !invite.from().equals(from.getUUID())) {
            return;
        }
        INVITES.remove(to.getUUID());
        sendInvite(to, "", "", "");
        if (from != null) {
            from.displayClientMessage(text("recusou", to.getDisplayName()), false);
            sendInvite(from, "", "recusou", to.getGameProfile().getName());
        }
    }

    // from = who is inviting this player now ("" = nobody); news = what became of the one they sent, and to whom.
    private static void sendInvite(ServerPlayer player, String from, String news, String who) {
        CompoundTag tag = new CompoundTag();
        tag.putString("convite", from);
        tag.putInt("conviteTicks", INVITE_TICKS);
        tag.putString("aviso", news);
        tag.putString("quem", who);
        PacketDistributor.sendToPlayer(player, new ModPayloads.X1Sync(tag));
    }

    // The end of a BOT's arena when nothing is to break it.
    public static final String WHOLE = ";inteira";

    private static void againstBot(ServerPlayer player, String p1, String p2, String arena, boolean breaks) {
        List<String> souls = souls();
        if (!souls.contains(p1) || !souls.contains(p2)) {
            return;
        }
        Match m = MATCHES.get(player.getUUID());
        if (m == null) {
            if (refuses(player) != null) {
                player.displayClientMessage(text("voce_ocupado"), true);
                send(player);
                return;
            }
            cancelInvites(player);
            m = new Match(player.server, true);
            m.ids[0] = player.getUUID();
            m.names[0] = player.getGameProfile().getName();
        } else if (!m.bot || m.phase != END) {
            return;
        }
        m.pick[0] = p1;
        m.pick[1] = p2;
        m.breaks = breaks;
        m.ok[0] = m.ok[1] = true;
        MATCHES.put(player.getUUID(), m);
        newFight(m);
        if (!start(m, arena) && !lent(player)) {
            MATCHES.remove(player.getUUID());
            send(player);
        }
    }

    // ---- the fight

    private static void newFight(Match m) {
        m.wins[0] = m.wins[1] = 0;
        m.vote[0] = m.vote[1] = false;
        m.round = 0;
        m.fought = 0;
        m.winner = -1;
        m.how = "";
    }

    // arena "" = any that is free.
    private static boolean start(Match m, String arena) {
        List<String> all = souls();
        if (!arena.isEmpty() && !all.contains(arena)) {
            return false;
        }
        m.random = arena.isEmpty();
        List<ServerPlayer> players = m.players();
        for (ServerPlayer p : players) {
            if (!lent(p) && (!p.isAlive() || p.isSpectator() || ChallengeArenas.inFight(p) || ChallengeArenas.isArena(p.level().dimension()))) {
                p.displayClientMessage(text("voce_ocupado"), true);
                return false;
            }
        }
        clearBot(m);
        if (m.random) {
            List<String> free = new ArrayList<>(all);
            free.removeIf(ChallengeArenas::arenaTaken);
            if (free.size() > 1) {
                free.remove(m.arena);           // not the one they just fought in
            }
            arena = free.isEmpty() ? "" : free.get(DICE.nextInt(free.size()));
        }
        m.built = false;
        if (arena.isEmpty() || !ChallengeArenas.beginX1(m, arena, players)) {
            for (ServerPlayer p : players) {
                p.displayClientMessage(text("arena_ocupada"), true);
                sendInvite(p, "", "arena_ocupada", "");
            }
            if (m.bot && players.stream().anyMatch(X1::lent)) {
                m.phase(END);
                send(m);
            }
            return false;
        }
        m.arena = arena;
        m.ready[0] = m.ready[1] = false;
        m.vote[0] = m.vote[1] = false;
        newFight(m);
        m.phase(LOAD);
        for (ServerPlayer p : players) {
            p.stopUsingItem();
        }
        send(m);
        BattlegroundsMod.LOGGER.info("[x1] {} ({}) x {} ({}) em {}", m.names[0], m.pick[0], m.bot ? "bot" : m.names[1], m.pick[1], arena);
        return true;
    }

    // With no chest open nothing is sent: that packet closes whatever screen the client is on, and here it is the X1's own.
    private static void closeMenu(ServerPlayer player) {
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        } else {
            player.doCloseContainer();
        }
    }

    // The real character put away, once, before the first soul is lent.
    private static void borrow(ServerPlayer player) {
        if (lent(player)) {
            return;
        }
        closeMenu(player);                  // what is on the cursor and in the grid goes back to the inventory first
        player.stopRiding();
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        CombatMode.leave(player);
        CompoundTag extra = new CompoundTag();
        extra.putInt("modo", player.gameMode.getGameModeForPlayer().getId());
        extra.putBoolean("voando", player.getAbilities().flying);
        extra.putInt("fome", player.getFoodData().getFoodLevel());
        extra.putFloat("saciado", player.getFoodData().getSaturationLevel());
        extra.putFloat("absorcao", player.getAbsorptionAmount());
        extra.putFloat("pitch", player.getXRot());
        extra.putInt("mao", player.getInventory().selected);
        extra.put("arsenal", player.getData(ModAttachments.ARSENAL).copy());
        ListTag effects = new ListTag();
        for (MobEffectInstance effect : player.getActiveEffects()) {
            effects.add(effect.save());
        }
        extra.put("efeitos", effects);
        player.setData(ModAttachments.X1_EXTRA, extra);
        player.setData(ModAttachments.X1_BACKUP, Dungeon.capture(player));
        player.setGameMode(GameType.SURVIVAL);
    }

    // The chosen soul on, as new: top tier, the whole kit awake, full life, no cooldowns.
    private static void lend(ServerPlayer player, String soul) {
        Power power = powerOf(soul);
        PowerData old = player.getData(ModAttachments.POWER);
        PowerData fresh = new PowerData();
        fresh.receivedBook = true;
        fresh.outfit = old.outfit;
        fresh.soulSkin = old.soulSkin;
        fresh.tier = Tiers.DEUS;
        fresh.interrupts = old.interrupts + 1;
        player.setData(ModAttachments.POWER, fresh);
        fresh.resendState();
        player.setData(ModAttachments.STOLEN_SOULS, List.of());
        player.setData(ModAttachments.TECHNIQUES, List.of());
        player.setData(ModAttachments.SOUL_SYNC, Map.of());
        player.setData(ModAttachments.SOUL_FED, false);
        // the troop the Jinwoo of the challenges brings, so both sides of a mirror match have the same
        CompoundTag arsenal = new CompoundTag();
        arsenal.putInt("s", Sombras.MOB_SOLDIERS);
        arsenal.putInt("m", Sombras.MOB_MAGES);
        arsenal.putBoolean("seguir", true);
        player.setData(ModAttachments.ARSENAL, arsenal);
        Flight.revoke(player);
        SkillSwap.clear(player);
        player.getInventory().clearContent();
        player.removeAllEffects();
        player.clearFire();
        player.setAbsorptionAmount(0);
        player.setExperienceLevels(0);
        player.experienceProgress = 0f;
        if (power != null) {
            SoulSync.completeAll(player, power);
            player.getInventory().selected = 0;
            PowerLogic.lend(player, power);
            player.connection.send(new ClientboundSetCarriedItemPacket(0));
        }
        Tiers.apply(player);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(20);
        PowerLogic.sync(player);
        SoulSync.sync(player);
    }

    private static void giveBack(ServerPlayer player) {
        Dungeon.Backup backup = player.getData(ModAttachments.X1_BACKUP);
        CompoundTag extra = player.getData(ModAttachments.X1_EXTRA);
        player.setData(ModAttachments.X1_BACKUP, Dungeon.Backup.EMPTY);
        player.setData(ModAttachments.X1_EXTRA, new CompoundTag());
        if (!backup.active()) {
            return;
        }
        closeMenu(player);
        player.setData(ModAttachments.ARSENAL, extra.getCompound("arsenal"));
        Dungeon.putBack(player, backup);
        EnergyControl.sync(player);
        player.setXRot(extra.getFloat("pitch"));
        player.setGameMode(GameType.byId(extra.getInt("modo")));
        if (extra.getBoolean("voando") && player.getAbilities().mayfly) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        }
        player.getFoodData().setFoodLevel(extra.getInt("fome"));
        player.getFoodData().setSaturation(extra.getFloat("saciado"));
        for (Tag effect : extra.getList("efeitos", Tag.TAG_COMPOUND)) {
            MobEffectInstance instance = MobEffectInstance.load((CompoundTag) effect);
            if (instance != null) {
                player.addEffect(instance);
            }
        }
        player.setAbsorptionAmount(extra.getFloat("absorcao"));
        player.setHealth(Math.max(1f, Math.min(backup.health(), player.getMaxHealth())));
        int hand = extra.getInt("mao");
        player.getInventory().selected = hand;
        player.connection.send(new ClientboundSetCarriedItemPacket(hand));
        player.inventoryMenu.broadcastFullState();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.Limp(player.getId(), ModPayloads.Limp.OFF, 0, 0));
    }

    // Whatever a fighter was doing, or was caught in, is over.
    // Whoever is up in an expansion comes back down, and it closes.
    private static void closeDomains(Match m) {
        for (int side = 0; side < 2; side++) {
            LivingEntity f = m.fighter(side);
            if (f != null && !f.isRemoved()) {
                DomainSpace.release(f, true);
            }
        }
    }

    private static void settle(LivingEntity fighter) {
        if (fighter == null || fighter.isRemoved()) {
            return;
        }
        Izanami.release(fighter);
        DomainSpace.release(fighter, true);
        DomainSpace.end(fighter);
        Sombras.recall(fighter);
        PowerLogic.interrupt(fighter);
        // an interrupted move sees it on its next tick and takes its own scene off the screens (the dark of the Fuga stayed
        // into the next round when its task was dropped right here); whatever is left after that goes
        Tasks.as(null, () -> Tasks.later(2, () -> Tasks.cancelOwned(fighter)));
        Freeze.freeAll(fighter);
        Intangible.freeAll(fighter);
        fighter.stopUsingItem();
        fighter.removeAllEffects();
        fighter.clearFire();
        fighter.setDeltaMovement(Vec3.ZERO);
        fighter.fallDistance = 0;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(fighter, new ModPayloads.Limp(fighter.getId(), ModPayloads.Limp.OFF, 0, 0));
    }

    // What the fighters still have going (a meteor on its way down, a crater still opening, their shadows' and clones' moves) is cut.
    private static void drop(Match m) {
        Tasks.cancelRound(owner -> ChallengeArenas.x1Owns(m, owner));
    }

    // Those last ones over: nothing holds anybody, and the screens let go of whatever they were still drawing.
    private static void swept(Match m) {
        for (int side = 0; side < 2; side++) {
            LivingEntity f = m.fighter(side);
            if (f != null && !f.isRemoved()) {
                Freeze.freeAll(f);
                Intangible.freeAll(f);
                FreshStart.of(f);
                f.removeAllEffects();
                f.clearFire();
                f.setDeltaMovement(Vec3.ZERO);
                hold(m, side);
            }
        }
        for (ServerPlayer p : m.players()) {
            PacketDistributor.sendToPlayer(p, new ModPayloads.Rewind());
        }
    }

    private static void hold(Match m, int side) {
        release(m, side);
        LivingEntity fighter = m.fighter(side);
        if (fighter != null) {
            m.holds[side] = Freeze.holdLookFree(fighter, 1_000_000);
        }
    }

    private static void release(Match m, int side) {
        if (m.holds[side] != null) {
            m.holds[side].run();
            m.holds[side] = null;
        }
    }

    private static void clearBot(Match m) {
        release(m, 1);
        if (m.botBody != null) {
            settle(m.botBody);
            m.botBody.discard();
            m.botBody = null;
        }
    }

    private static final int BOT_ULT = 25 * 20;

    private static boolean spawnBot(Match m) {
        m.botBody = ChallengeArenas.x1Bot(m, m.pick[1]);
        if (m.botBody instanceof SoulBoss boss) {
            boss.x1Fight();
            // the player comes in with the ult bar empty: the bot doesn't open the round with an expansion either
            int[] waits = boss.powerData().cooldowns;
            for (int slot = 0; slot < waits.length; slot++) {
                if (PowerData.isUlt(slot)) {
                    waits[slot] = Math.max(waits[slot], BOT_ULT);
                }
            }
        }
        return m.botBody != null;
    }

    private static float life(Match m, int side) {
        LivingEntity f = m.fighter(side);
        if (f == null || !f.isAlive()) {
            return 0;
        }
        return Math.clamp(f.getHealth() / f.getMaxHealth(), 0, 1);
    }

    // Both as new on their spots for the next round.
    private static void nextRound(Match m) {
        m.round++;
        m.clock = SECONDS * 20;
        m.combo[0] = m.combo[1] = 0;
        m.respawns = 0;
        m.winner = -1;
        m.how = "";
        for (int side = 0; side < 2; side++) {
            ServerPlayer p = m.player(side);
            if (p != null) {
                lend(p, m.pick[side]);
                ChallengeArenas.x1Place(m, side, p);
                hold(m, side);
            }
        }
        if (m.bot) {
            clearBot(m);
            if (!spawnBot(m)) {
                stop(m, "sumiu");
                return;
            }
            hold(m, 1);
        }
        m.phase(ROUND);
        send(m);
        bars(m, true);
    }

    private static void go(Match m) {
        for (int side = 0; side < 2; side++) {
            release(m, side);
            LivingEntity f = m.fighter(side);
            if (f instanceof ServerPlayer p) {
                CombatMode.enter(p);
            } else if (f instanceof Mob mob) {
                mob.setTarget(m.fighter(0));
            }
        }
        m.phase(FIGHT);
        send(m);
    }

    // The round is over: loser is down (-1 = the clock ran out with both the same).
    private static void over(Match m, int loser, String how) {
        if (m.phase != FIGHT) {
            return;
        }
        m.winner = loser < 0 ? -1 : 1 - loser;
        m.how = how.equals("ko") && life(m, m.winner) > 0.999f ? "perfeito" : how;
        m.fought += SECONDS * 20 - m.clock;
        if (loser >= 0) {
            m.wins[m.winner]++;
        }
        m.phase(KO);
        for (int side = 0; side < 2; side++) {
            LivingEntity f = m.fighter(side);
            if (f == null) {
                continue;
            }
            if (f instanceof Mob mob) {
                mob.setTarget(null);
            }
            if (side == loser && !how.equals("tempo") && !DomainSpace.inside(f)) {
                LivingEntity by = m.fighter(1 - side);
                Vec3 away = by == null ? f.getLookAngle().reverse() : f.position().subtract(by.position());
                Izanami.release(f);
                PowerLogic.interrupt(f);
                Freeze.freeAll(f);
                Stun.apply(f, KO_TICKS + 10, true);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(f, new ModPayloads.Limp(f.getId(), ModPayloads.Limp.THROW, KO_TICKS + 20, 1));
                com.starkinhon.battlegroundsmod.combat.Combat.push(f, away, 0.9, 0.55);
            }
        }
        send(m);
        bars(m, true);
    }

    private static void finish(Match m) {
        m.score[m.winner]++;
        closeDomains(m);
        for (int side = 0; side < 2; side++) {
            LivingEntity f = m.fighter(side);
            settle(f);
            if (f != null) {
                hold(m, side);
            }
        }
        for (ServerPlayer p : m.players()) {
            home(p);
        }
        m.phase(END);
        send(m);
        BattlegroundsMod.LOGGER.info("[x1] fim: {} venceu {} a {}", m.winner == 0 ? m.names[0] : m.bot ? "bot" : m.names[1], m.wins[m.winner], m.wins[1 - m.winner]);
    }

    // ---- leaving

    // The player gives up (the pause menu, the end screen, the menu's Voltar): the X1 is over for both.
    public static void quit(ServerPlayer player) {
        Match m = MATCHES.get(player.getUUID());
        if (m == null) {
            cancelInvites(player);
            return;
        }
        if (m.phase != LEAVING) {
            tell(m, 1 - m.sideOf(player), "saiu", player.getDisplayName());
            stop(m, "");
        }
    }

    private static void stop(Match m, String why) {
        if (!why.isEmpty()) {
            for (int side = 0; side < 2; side++) {
                tell(m, side, why);
            }
        }
        clearBot(m);
        for (int side = 0; side < 2; side++) {
            ServerPlayer p = m.player(side);
            if (p == null || !lent(p)) {
                continue;
            }
            settle(p);
            hold(m, side);
            home(p);
        }
        m.phase(LEAVING);
        send(m);
    }

    // The place they go back to starts loading.
    private static void home(ServerPlayer player) {
        ChallengeArenas.preload(homeLevel(player), homePos(player));
    }

    private static ServerLevel homeLevel(ServerPlayer player) {
        ServerLevel level = player.server.getLevel(ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(player.getData(ModAttachments.X1_BACKUP).level())));
        return level == null ? player.server.overworld() : level;
    }

    private static Vec3 homePos(ServerPlayer player) {
        Dungeon.Backup b = player.getData(ModAttachments.X1_BACKUP);
        return new Vec3(b.x(), b.y(), b.z());
    }

    private static void leaving(Match m) {
        boolean anyone = false;
        for (int side = 0; side < 2; side++) {
            ServerPlayer p = m.player(side);
            if (p == null || MATCHES.get(p.getUUID()) != m) {
                continue;
            }
            // (the client's ink closes over the arena first)
            if (lent(p) && (m.t < WIPE || m.t < HOME_WAIT && !ChallengeArenas.preloaded(homeLevel(p), homePos(p)))) {
                anyone = true;
                continue;
            }
            release(m, side);
            ChallengeArenas.dungeonStop(p);
            MATCHES.remove(p.getUUID());
            giveBack(p);
            send(p);
        }
        if (!anyone) {
            MATCHES.values().removeIf(x -> x == m);
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (lent(player) && !busy(player)) {
                giveBack(player);
                player.displayClientMessage(text("voltou"), false);
            }
            send(player);
        }
    }

    // Leaving the game gives the fight up; X1_BACKUP goes in their save, and onLogin puts the character back.
    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        cancelInvites(player);
        INVITES.remove(player.getUUID());
        Match m = MATCHES.get(player.getUUID());
        if (m == null) {
            return;
        }
        int side = m.sideOf(player);
        release(m, side);
        MATCHES.remove(player.getUUID());
        settle(player);
        if (m.bot) {
            clearBot(m);
        } else if (m.phase != LEAVING) {
            tell(m, 1 - side, "saiu", player.getDisplayName());
            m.ids[side] = null;
            stop(m, "");
        }
    }

    // ---- each tick, and the blows

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!INVITES.isEmpty() && server.getTickCount() % 10 == 0) {
            long now = server.getTickCount();
            INVITES.entrySet().removeIf(e -> {
                if (e.getValue().until() > now) {
                    return false;
                }
                ServerPlayer to = server.getPlayerList().getPlayer(e.getKey());
                ServerPlayer from = server.getPlayerList().getPlayer(e.getValue().from());
                if (to != null) {
                    sendInvite(to, "", "", "");
                }
                if (from != null) {
                    sendInvite(from, "", "passou", to == null ? "" : to.getGameProfile().getName());
                }
                return true;
            });
        }
        if (MATCHES.isEmpty()) {
            return;
        }
        for (Match m : new java.util.LinkedHashSet<>(MATCHES.values())) {
            tick(m);
        }
    }

    private static void tick(Match m) {
        m.t++;
        if (m.phase == LEAVING) {
            if (m.t == DROP) {
                drop(m);
            } else if (m.t == SWEEP) {
                swept(m);
            }
            leaving(m);
            return;
        }
        ServerLevel arena = ChallengeArenas.x1Level(m);
        for (int side = 0; side < (m.bot ? 1 : 2); side++) {
            ServerPlayer p = m.player(side);
            boolean gone = p == null || (m.phase == SOULS || m.phase == ARENA) && !lent(p) && (!p.isAlive() || ChallengeArenas.inFight(p));
            // taken out of the arena by something else (a command), or the arena itself is gone
            boolean out = p != null && m.phase >= LOAD && (arena == null || m.built && p.level() != arena);
            if (gone || out) {
                stop(m, out ? "sumiu" : "");
                return;
            }
        }
        if (m.built && m.t % 40 == 1) {
            ChallengeArenas.x1Keep(m);
        }
        for (ServerPlayer p : m.players()) {
            if (lent(p)) {
                Flight.revoke(p);
                p.getFoodData().setFoodLevel(20);
                if (m.t % 600 == 599 && m.phase != FIGHT) {
                    home(p);
                }
            }
        }
        switch (m.phase) {
            case LOAD -> {
                boolean seen = m.ready[0] && (m.bot || m.ready[1]);
                if (m.built && m.t >= VS + (m.random ? ROULETTE : 0) && m.t >= m.builtAt + 10 && (seen || m.t > SLOW) && !ChallengeArenas.x1Mending(m)
                        && (ChallengeArenas.x1Alive(m) || m.t > SLOW)) {
                    nextRound(m);
                }
            }
            case ROUND -> {
                if (m.t >= INTRO + (m.round == 1 ? ABRE : 0)) {
                    go(m);
                }
            }
            case FIGHT -> fight(m);
            case KO -> {
                if (m.t == 12 && m.bot && m.winner == 1) {
                    hold(m, 1);             // the bot stands over the loser
                }
                if (m.t == 20) {
                    closeDomains(m);        // (its own closing scene, over before the ink)
                }
                if (m.t >= KO_TICKS) {
                    if (m.winner >= 0 && m.wins[m.winner] >= WINS) {
                        finish(m);
                    } else {
                        m.phase(CHANGE);
                        send(m);
                    }
                }
            }
            case CHANGE -> {
                if (m.t == WIPE) {
                    // the ink covers the screens: the arena goes back to how it was, everyone to their spot
                    closeDomains(m);
                    for (int side = 0; side < 2; side++) {
                        settle(m.fighter(side));
                    }
                    m.whole = 0;
                    clearBot(m);
                    ChallengeArenas.x1Place(m);
                    hold(m, 0);
                    hold(m, 1);
                } else if (m.t == WIPE + DROP) {
                    drop(m);
                } else if (m.t == WIPE + SWEEP) {
                    swept(m);
                    ChallengeArenas.x1Clean(m);
                    ChallengeArenas.x1Place(m);
                } else if (m.t > WIPE + SWEEP && !ChallengeArenas.x1Mending(m)) {
                    if (ChallengeArenas.x1Dirty(m) && m.t < WIPE + SWEEP_MAX) {
                        ChallengeArenas.x1Clean(m);         // something still broke it after it began going back
                        m.whole = 0;
                    } else if (++m.whole > SEEN && m.t > (m.round == 0 ? VS : 0)) {      // round 0: a rematch, under the VS
                        nextRound(m);
                    }
                }
            }
            case END -> {
                // the fight is over: what was still in the air does not come down over the result, nor over the next fight
                if (m.t == DROP) {
                    drop(m);
                } else if (m.t == SWEEP) {
                    swept(m);
                }
            }
            default -> {
            }
        }
    }

    private static void fight(Match m) {
        LivingEntity a = m.fighter(0), b = m.fighter(1);
        if (m.bot && (b == null || b.isRemoved()) && m.respawns < 5) {
            // gone without being beaten: back with the life it had
            m.respawns++;
            BattlegroundsMod.LOGGER.warn("[x1] o bot {} sumiu ({}), volta com {}", m.pick[1], b == null ? "null" : b.getRemovalReason(), m.botLife);
            if (spawnBot(m)) {
                m.botBody.setHealth(Math.max(1, m.botBody.getMaxHealth() * m.botLife));
            }
            return;
        }
        if (a == null || b == null) {
            stop(m, "sumiu");
            return;
        }
        if (!a.isAlive() || !b.isAlive()) {
            // a life that ran out with no death to stop (onDeath)
            LivingEntity down = a.isAlive() ? b : a;
            down.setHealth(1);
            over(m, down == a ? 0 : 1, "ko");
            return;
        }
        if (m.bot) {
            m.botLife = life(m, 1);
            if (m.t % 10 == 0 && b instanceof Mob mob && mob.getTarget() == null) {
                mob.setTarget(a);
            }
        }
        for (int side = 0; side < 2; side++) {
            if (m.combo[side] > 0 && m.t - m.comboAt[side] > COMBO) {
                m.combo[side] = 0;
            }
        }
        // nobody loses by the clock what an Izanami is about to take back
        if (--m.clock <= 0) {
            m.clock = 0;
            float d = life(m, 0) - life(m, 1);
            over(m, Math.abs(d) < 0.001f ? -1 : d > 0 ? 1 : 0, "tempo");
            return;
        }
        if (m.t % 2 == 0) {
            bars(m, m.t % 20 == 0);
        }
    }

    // The match of a fighter, player or bot.
    private static Match of(Entity e) {
        if (MATCHES.isEmpty() || e == null) {
            return null;
        }
        Match m = MATCHES.get(e.getUUID());
        if (m == null && e instanceof SoulBoss) {
            for (Match x : MATCHES.values()) {
                if (x.botBody == e) {
                    return x;
                }
            }
        }
        return m;
    }

    // No blow lands out of the rounds (the VS screen, the count, after the K.O.).
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        Match m = of(event.getEntity());
        if (m != null && m.phase >= LOAD && m.phase != FIGHT) {
            event.setCanceled(true);
        } else if (m != null && m.phase < LOAD && event.getEntity() instanceof ServerPlayer p && lent(p)) {
            event.setCanceled(true);        // picking again, still in the arena of the last fight
        }
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        Match m = of(event.getEntity());
        if (m == null || m.phase != FIGHT || event.getNewDamage() <= 0) {
            return;
        }
        int side = m.sideOf(event.getEntity());
        Entity by = event.getSource().getEntity();
        Entity from = m.bot && by != null && by != m.botBody && Sombras.ownerOf(by) == m.botBody ? m.botBody : ArenaParty.controller(by);
        if (from != null && side >= 0 && m.sideOf(from) == 1 - side) {
            m.combo[1 - side]++;
            m.comboAt[1 - side] = m.t;
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        Match m = of(event.getEntity());
        if (m == null || m.phase < LOAD && !(event.getEntity() instanceof ServerPlayer p && lent(p))) {
            return;
        }
        event.setCanceled(true);
        event.getEntity().setHealth(1);
        event.getEntity().clearFire();
        over(m, m.sideOf(event.getEntity()), "ko");
    }

    // ---- to the clients

    private static void bars(Match m, boolean force) {
        float a = life(m, 0), b = life(m, 1);
        if (m.phase == KO && m.winner >= 0 && !m.how.equals("tempo")) {
            // the one who fell was left with 1 point (nobody dies here)
            a = m.winner == 1 ? 0 : a;
            b = m.winner == 0 ? 0 : b;
        }
        int combo = m.combo[0] * 1000 + m.combo[1];
        if (!force && a == m.sent1 && b == m.sent2 && combo == m.sentCombo) {
            return;
        }
        m.sent1 = a;
        m.sent2 = b;
        m.sentCombo = combo;
        ModPayloads.X1Bars payload = new ModPayloads.X1Bars(a, b, m.clock, m.combo[0], m.combo[1]);
        for (ServerPlayer p : m.players()) {
            PacketDistributor.sendToPlayer(p, payload);
        }
    }

    private static void send(Match m) {
        for (ServerPlayer p : m.players()) {
            if (MATCHES.get(p.getUUID()) == m) {
                send(p);
            }
        }
    }

    private static void send(ServerPlayer player) {
        Match m = MATCHES.get(player.getUUID());
        CompoundTag tag = new CompoundTag();
        if (m != null) {
            tag.putInt("fase", m.phase);
            tag.putInt("eu", m.sideOf(player));
            tag.putBoolean("bot", m.bot);
            for (int side = 0; side < 2; side++) {
                tag.putString("nome" + side, m.names[side]);
                tag.putString("alma" + side, m.pick[side]);
                tag.putBoolean("ok" + side, m.ok[side]);
                tag.putInt("vence" + side, m.wins[side]);
                tag.putInt("placar" + side, m.score[side]);
                tag.putBoolean("voto" + side, m.vote[side]);
            }
            tag.putString("arena", m.arena);
            tag.putBoolean("sorteio", m.random);
            tag.putBoolean("quebra", m.breaks);
            tag.putInt("round", m.round);
            tag.putInt("vencedor", m.winner);
            tag.putString("como", m.how);
            tag.putInt("lutou", m.fought / 20);
            tag.putBoolean("emprestado", lent(player));
            tag.putBoolean("pronta", m.built);
        } else {
            tag.putInt("fase", 0);
        }
        PacketDistributor.sendToPlayer(player, new ModPayloads.X1Sync(tag));
    }

    // ---- /soul x1

    // convidar <jogador>, aceitar <nome>, recusar <nome>, bot <alma> <alma> [arena], sair: the same the screens do.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("x1")
                .then(Commands.literal("convidar").then(Commands.argument("jogador", EntityArgument.player()).executes(c -> {
                    invite(c.getSource().getPlayerOrException(), EntityArgument.getPlayer(c, "jogador"));
                    return 1;
                })))
                .then(Commands.literal("aceitar").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    accept(p, p.server.getPlayerList().getPlayerByName(StringArgumentType.getString(c, "nome")));
                    return 1;
                })))
                .then(Commands.literal("recusar").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    decline(p, p.server.getPlayerList().getPlayerByName(StringArgumentType.getString(c, "nome")));
                    return 1;
                })))
                .then(Commands.literal("bot").then(soul("p1").then(soul("p2").executes(c -> bot(c, "")).then(soul("arena").executes(c ->
                        bot(c, StringArgumentType.getString(c, "arena")))))))
                .then(Commands.literal("sair").executes(c -> {
                    quit(c.getSource().getPlayerOrException());
                    return 1;
                }));
    }

    private static int bot(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c, String arena)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        againstBot(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "p1"), StringArgumentType.getString(c, "p2"), arena, true);
        return 1;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> soul(String name) {
        return Commands.argument(name, StringArgumentType.word()).suggests((c, b) -> {
            souls().stream().filter(s -> s.startsWith(b.getRemaining())).forEach(b::suggest);
            return b.buildFuture();
        });
    }
}
