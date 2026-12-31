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
import com.starkinhon.battlegroundsmod.power.powers.makima.Almas;
import com.starkinhon.battlegroundsmod.power.powers.makima.Makima;
import com.starkinhon.battlegroundsmod.power.powers.makima.Puppets;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Izanami;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.universe.EnergyControl;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.levelgen.Heightmap;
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
            NEW_SOULS = 10, NEW_ARENA = 11, QUIT = 12, READY = 13, CANCEL_INVITE = 14, BREAKS = 15,
            // teams: a = 2 or 3 opens the picking; CALL a friend (a) to a spot (b); KICK gives a spot (b) back to the bot; WATCH the next mate
            TEAM = 16, CALL = 17, KICK = 18, WATCH = 19;
    // The steps (ModPayloads.X1Sync "fase").
    public static final int SOULS = 1, ARENA = 2, LOAD = 3, ROUND = 4, FIGHT = 5, KO = 6, CHANGE = 7, END = 8, LEAVING = 9,
            // only in the Gauntlet: its opening (before the round) and its ending (the villain won)
            SCENE = 10;
    private static final int SCENE_WAIT = 200;

    public static final int SECONDS = 300, WINS = 2;
    private static final int INVITE_TICKS = 20 * 30;
    // ABRE: the VS screen still opening over the first round.
    // An arena looked at for this long starts to load, and is asked for again every so often (ChallengeArenas.AHEAD_TICKET).
    private static final int AHEAD_AFTER = 8;
    private static final int AHEAD_EVERY = 40;
    // The VS screen, the roulette of a random arena before it, and the longest the fight waits for a slow client to load.
    private static final int VS = 55, VS_GAUNTLET = 62, ROULETTE = 38, SLOW = 20 * 30;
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
    // The same for teams: the entities of the two sides of this client's fight.
    public static volatile java.util.Set<Integer> clientMates = java.util.Set.of(), clientFoes = java.util.Set.of();

    // spot: the one of the team they are called to (-1: a plain one against one).
    private record Invite(UUID from, long until, int spot) {
    }

    private static final Map<UUID, Match> MATCHES = new HashMap<>();
    // Invited player -> the invite (one at a time, the newest wins).
    private static final Map<UUID, Invite> INVITES = new HashMap<>();
    private static final java.util.Random DICE = new java.util.Random();

    private X1() {
    }

    // One X1, from the picking to the last rematch. Two teams of size fighters (Stark 2026-12-29: 2v2 and 3v3, with friends or bots
    // on either side): the spots 0..size-1 are the blue team's (side 0), the rest the red one's (side 1). Spot 0 is whoever started
    // it. One against one is just teams of one, where the spot and the side are the same number.
    static final class Match {
        final MinecraftServer server;
        final int size, spots;
        final UUID[] ids;
        final String[] names;
        // one against one with a bot: the client picks everything alone (BOT)
        final boolean bot;
        final boolean[] bots;
        final String[] pick;
        final boolean[] ok;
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
        final boolean[] ready;
        final boolean[] vote;
        boolean built;
        int builtAt;
        // the side that won the round or the fight (-1 = a draw), and how: "ko", "perfeito", "tempo", "saiu"
        int winner = -1;
        String how = "";
        int clock;
        int fought;
        final LivingEntity[] bodies;
        final float[] botLife;
        final int[] respawns;
        final int[] combo;
        final int[] comboAt;
        final Runnable[] holds;
        // out of this round, since which tick of it; who they watch
        final boolean[] down;
        final int[] downAt;
        final int[] watch;
        // of the whole fight: blows that took someone down, and the life taken
        final int[] kos;
        final float[] damage;
        // the life each one had on the last tick: a blow counts no more damage than there was life to take
        final float[] had;
        float[] sent;
        int[] sentCombo;
        // the fight belongs to something bigger (a tournament): told which side won, and it decides what comes next
        java.util.function.IntConsumer onEnd;
        // rounds to win the fight
        int need = WINS;
        // the souls a Makima of this fight comes with (in a tournament: whoever she beat on the way)
        List<String> pets = List.of();
        // the Gauntlet's (one villain, on the last spot, against size heroes): its own clock, falls and moves; null in any other fight
        final GauntletLuta luta;
        // ticks a scene has waited for the slowest computer (-1: it is on)
        int held;
        // the ending of the Gauntlet is what plays in SCENE, not its opening
        boolean ending;

        Match(MinecraftServer server, boolean bot, int size) {
            this(server, bot, size, null);
        }

        Match(MinecraftServer server, boolean bot, int size, GauntletLuta luta) {
            this.server = server;
            this.bot = bot;
            this.size = size;
            this.luta = luta;
            spots = luta == null ? size * 2 : size + 1;
            ids = new UUID[spots];
            names = new String[spots];
            java.util.Arrays.fill(names, "");
            bots = new boolean[spots];
            for (int k = 1; k < spots; k++) {
                bots[k] = bot || size > 1;
            }
            pick = new String[spots];
            for (int k = 0; k < spots; k++) {
                pick[k] = START[side(k)][k % size % 3];
            }
            ok = new boolean[spots];
            ready = new boolean[spots];
            vote = new boolean[spots];
            bodies = new LivingEntity[spots];
            botLife = new float[spots];
            respawns = new int[spots];
            combo = new int[spots];
            comboAt = new int[spots];
            holds = new Runnable[spots];
            down = new boolean[spots];
            downAt = new int[spots];
            watch = new int[spots];
            kos = new int[spots];
            damage = new float[spots];
            had = new float[spots];
        }

        private static final String[][] START = {{"gojo", "joy_boy", "goku"}, {"sukuna", "madara", "bills"}};

        boolean fighting() {
            return phase == FIGHT;
        }

        int side(int spot) {
            return spot / size;
        }

        // the spot after the last one of that side
        int end(int side) {
            return Math.min(spots, (side + 1) * size);
        }

        // -1: not one of them
        int spotOf(Entity e) {
            for (int k = 0; k < spots; k++) {
                if (bots[k] ? bodies[k] == e : e.getUUID().equals(ids[k])) {
                    return k;
                }
            }
            return -1;
        }

        int sideOf(Entity e) {
            int k = spotOf(e);
            return k < 0 ? -1 : side(k);
        }

        ServerPlayer player(int spot) {
            return bots[spot] || ids[spot] == null ? null : server.getPlayerList().getPlayer(ids[spot]);
        }

        LivingEntity fighter(int spot) {
            return bots[spot] ? bodies[spot] : player(spot);
        }

        List<ServerPlayer> players() {
            List<ServerPlayer> list = new ArrayList<>();
            for (int k = 0; k < spots; k++) {
                ServerPlayer p = player(k);
                if (p != null) {
                    list.add(p);
                }
            }
            return list;
        }

        boolean all(boolean[] marks) {
            for (int k = 0; k < spots; k++) {
                if (!bots[k] && !marks[k]) {
                    return false;
                }
            }
            return true;
        }

        // Still up in this round.
        int up(int side) {
            int n = 0;
            for (int k = side * size; k < end(side); k++) {
                n += down[k] ? 0 : 1;
            }
            return n;
        }

        // ChallengeArenas: the arena is up.
        void arenaReady() {
            built = true;
            builtAt = t;
            java.util.Arrays.fill(ready, false);        // (they answer from inside this one)
            ChallengeArenas.x1Clean(this);
            for (int k = 0; k < spots; k++) {
                ServerPlayer p = player(k);
                if (p != null) {
                    borrow(p);
                    lend(p, pick[k], pets);
                    dress(this, k);
                    release(this, k);
                    ChallengeArenas.x1Place(this, k, p);
                    hold(this, k);
                }
            }
            send(this);
        }

        // the arena being looked at in the ARENA phase, and for how many ticks
        String eyed = "";
        int eyedFor;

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
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                firmGround(p);
            }
        });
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
        return m != null && m.phase >= LOAD && m == MATCHES.get(b.getUUID()) && m.sideOf(a) != m.sideOf(b);
    }

    // Two of the same team in an X1, players or bots (server only): no blow of one lands on the other (ArenaParty.friendly).
    public static boolean mates(Entity a, Entity b) {
        if (MATCHES.isEmpty() || a == null || b == null || a == b || a.level().isClientSide()) {
            return false;
        }
        Match m = of(a);
        if (m == null || m.size == 1 || m.phase < LOAD || of(b) != m) {
            return false;
        }
        return m.sideOf(a) == m.sideOf(b);
    }

    // Whether a team's bot goes after this one: of the other side and still in the round.
    public static boolean hunts(SoulBoss bot, Entity target) {
        Match m = bot.x1() ? of(bot) : null;
        if (m == null || m.size == 1) {
            return true;
        }
        int k = m.spotOf(target);
        return k < 0 ? !mates(bot, ArenaParty.controller(target)) : m.side(k) != m.sideOf(bot) && !m.down[k];
    }

    // One of the two of an X1, player or bot (server only).
    public static boolean fights(Entity e) {
        return of(e) != null;
    }

    // In a fight of the tournament (server only): only fight() sets who hears its end.
    public static boolean tournament(Entity e) {
        Match m = of(e);
        return m != null && m.onEnd != null;
    }

    public static boolean clientRival(net.minecraft.world.entity.player.Player p) {
        return p.getGameProfile().getName().equals(clientFoe) || clientFoes.contains(p.getId());
    }

    public static boolean clientMate(Entity e) {
        return clientMates.contains(e.getId());
    }

    // Some fight of teams is on (a quick look before mates()).
    static boolean teams() {
        for (Match m : MATCHES.values()) {
            if (m.size > 1) {
                return true;
            }
        }
        return false;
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

    // The final bosses that may break into a tournament: only code brings them (fight), as a bot, with more life than a soul's.
    public static final List<String> INTRUDERS = List.of("hashirama", "freeza_total", "toji");

    // The arenas with room for two teams (the fight circle this wide or more, Stark 2026-12-29: "so tem as arenas grandes pra escolher").
    private static final int BIG = 66;

    public static List<String> arenas(int size) {
        List<String> list = souls();
        if (size > 1) {
            list.removeIf(id -> ArenaTemplate.meta(id).raio() < BIG);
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
        int side = m == null ? -1 : m.spotOf(player);
        // in a team, whoever started it also picks for the bots (b = the spot)
        int spot = side;
        if (m != null && m.size > 1 && (act == PICK || act == CONFIRM || act == UNDO || act == CALL || act == KICK)) {
            spot = number(b, side);
            if (spot < 0 || spot >= m.spots || spot != side && side != 0) {
                return;
            }
        }
        switch (act) {
            case TEAM -> team(player, number(a, 2));
            case CALL -> {
                if (m != null && m.size > 1 && m.phase == SOULS && side == 0 && m.bots[spot]) {
                    invite(player, player.server.getPlayerList().getPlayerByName(a), spot);
                }
            }
            case KICK -> {
                if (m != null && m.size > 1 && m.phase == SOULS && side == 0 && spot > 0) {
                    ServerPlayer friend = m.player(spot);
                    if (friend != null) {
                        friend.displayClientMessage(text("tirado"), false);
                        leave(m, spot, friend);
                    } else {
                        cancelInvites(player, spot);
                    }
                    send(m);
                }
            }
            case WATCH -> {
                if (m != null && m.phase == FIGHT && m.down[side]) {
                    m.watch[side]++;
                    look(m, side);
                }
            }
            case INVITE -> invite(player, player.server.getPlayerList().getPlayerByName(a));
            case ACCEPT -> accept(player, player.server.getPlayerList().getPlayerByName(a));
            case DECLINE -> decline(player, player.server.getPlayerList().getPlayerByName(a));
            case CANCEL_INVITE -> cancelInvites(player);
            // (c: the arena, and ";inteira" when it is not to be broken)
            case BOT -> againstBot(player, a, b, c.endsWith(WHOLE) ? c.substring(0, c.length() - WHOLE.length()) : c, !c.endsWith(WHOLE));
            case QUIT -> quit(player);
            case PICK -> {
                if (m != null && m.phase == SOULS && !m.bot && (spot == side || m.bots[spot]) && (!m.ok[spot] || m.size > 1) && souls().contains(a)) {
                    m.pick[spot] = a;
                    m.ok[spot] = false;
                    send(m);
                }
            }
            case CONFIRM -> {
                if (m != null && m.phase == SOULS && !m.bot && !m.ok[spot] && (spot == side || m.bots[spot] && !called(m, spot))) {
                    if (souls().contains(a)) {
                        m.pick[spot] = a;
                    }
                    m.ok[spot] = true;
                    seated(m);
                    send(m);
                }
            }
            case UNDO -> {
                if (m != null && !m.bot && m.phase == SOULS && m.ok[spot] && (spot == side || m.bots[spot])) {
                    m.ok[spot] = false;
                    send(m);
                } else if (m != null && !m.bot && m.phase == ARENA && (m.size == 1 || side == 0)) {
                    m.phase(SOULS);
                    m.ok[side] = false;
                    send(m);
                }
            }
            case ARENA_AT -> {
                if (m != null && !m.bot && m.phase == ARENA && side == 0 && (a.isEmpty() || arenas(m.size).contains(a))) {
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
                if (m != null && (m.phase == LOAD && m.built || m.phase == SCENE)) {
                    m.ready[side] = true;
                }
            }
            case REMATCH -> {
                if (m != null && m.phase == END && m.luta == null) {
                    m.vote[side] = true;
                    if (m.all(m.vote)) {
                        newFight(m);
                        m.phase(CHANGE);
                    } else {
                        for (int k = 0; k < m.spots; k++) {
                            if (!m.vote[k]) {
                                tell(m, k, "revanche", player.getDisplayName());
                            }
                        }
                    }
                    send(m);
                }
            }
            case NEW_SOULS, NEW_ARENA -> {
                // (against the bot the client goes back to its own menu, and sends BOT again)
                if (m != null && m.phase == END && !m.bot && m.luta == null && (m.size == 1 || side == 0)) {
                    m.phase(act == NEW_SOULS ? SOULS : ARENA);
                    if (act == NEW_SOULS) {
                        java.util.Arrays.fill(m.ok, false);
                    }
                    newFight(m);
                    send(m);
                }
            }
            default -> {
            }
        }
    }

    private static int number(String s, int other) {
        try {
            return s.isEmpty() ? other : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return other;
        }
    }

    // Everyone ready: on to the arenas.
    private static void seated(Match m) {
        for (boolean ok : m.ok) {
            if (!ok) {
                return;
            }
        }
        m.phase(ARENA);
        if (!arenas(m.size).contains(m.arena)) {
            m.arena = arenas(m.size).get(0);
        }
    }

    // A new fight of teams: whoever asks for it on the first spot, bots on all the others until friends are called.
    public static void team(ServerPlayer player, int size) {
        if (size < 2 || size > 3) {
            return;
        }
        if (refuses(player) != null) {
            player.displayClientMessage(text("voce_ocupado"), true);
            send(player);
            return;
        }
        cancelInvites(player);
        Match m = new Match(player.server, false, size);
        m.ids[0] = player.getUUID();
        m.names[0] = player.getGameProfile().getName();
        MATCHES.put(player.getUUID(), m);
        send(m);
    }

    // The one called to that spot has not answered yet, or null.
    private static ServerPlayer calledTo(Match m, int spot) {
        for (Map.Entry<UUID, Invite> e : INVITES.entrySet()) {
            if (e.getValue().spot() == spot && e.getValue().from().equals(m.ids[0])) {
                return m.server.getPlayerList().getPlayer(e.getKey());
            }
        }
        return null;
    }

    private static boolean called(Match m, int spot) {
        return m.size > 1 && calledTo(m, spot) != null;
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
        invite(from, to, -1);
    }

    private static void invite(ServerPlayer from, ServerPlayer to, int spot) {
        if (to == null || to == from) {
            return;
        }
        if (spot < 0 && refuses(from) != null) {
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
        if (spot < 0 && back != null && back.from().equals(to.getUUID())) {
            accept(from, to);
            return;
        }
        cancelInvites(from, spot);
        INVITES.put(to.getUUID(), new Invite(from.getUUID(), from.server.getTickCount() + INVITE_TICKS, spot));
        String name = from.getGameProfile().getName();
        Component yes = text("aceitar").copy().withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/soul x1 aceitar " + name)));
        Component no = text("recusar").copy().withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/soul x1 recusar " + name)));
        to.sendSystemMessage(text(spot < 0 ? "chamou" : "chamou_time", from.getDisplayName()).copy().withStyle(ChatFormatting.GOLD).append(" ").append(yes).append(" ").append(no));
        to.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1f, 1.2f);
        sendInvite(to, name, "", "");
        sendInvite(from, "", "enviado", to.getGameProfile().getName());
        if (spot >= 0) {
            Match m = MATCHES.get(from.getUUID());
            m.ok[spot] = false;
            send(m);
        }
    }

    // The invites this player has out go away (another one sent, or they gave up waiting).
    private static void cancelInvites(ServerPlayer from) {
        cancelInvites(from, -1);
    }

    // spot -1: all of them.
    private static void cancelInvites(ServerPlayer from, int spot) {
        INVITES.entrySet().removeIf(e -> {
            if (!e.getValue().from().equals(from.getUUID()) || spot >= 0 && e.getValue().spot() != spot) {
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
        if (invite.spot() >= 0) {
            Match team = MATCHES.get(from.getUUID());
            if (team == null || team.phase != SOULS || team.size == 1 || !team.bots[invite.spot()]) {
                to.displayClientMessage(text("sem_convite"), true);
                return;
            }
            cancelInvites(to);
            int k = invite.spot();
            team.bots[k] = false;
            team.ids[k] = to.getUUID();
            team.names[k] = to.getGameProfile().getName();
            team.ok[k] = false;
            MATCHES.put(to.getUUID(), team);
            send(team);
            return;
        }
        if (refuses(from) != null) {
            to.displayClientMessage(text("ocupado", from.getDisplayName()), false);
            return;
        }
        cancelInvites(from);
        cancelInvites(to);
        Match m = new Match(from.server, false, 1);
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
            spotFree(from, invite);
        }
    }

    // The one called to a team did not come: that spot is a bot's again.
    private static void spotFree(ServerPlayer from, Invite invite) {
        Match m = invite.spot() < 0 ? null : MATCHES.get(from.getUUID());
        if (m != null) {
            send(m);
        }
    }

    // from = who is inviting this player now ("" = nobody); news = what became of the one they sent, and to whom.
    private static void sendInvite(ServerPlayer player, String from, String news, String who) {
        CompoundTag tag = new CompoundTag();
        tag.putString("convite", from);
        tag.putInt("conviteTicks", INVITE_TICKS);
        tag.putString("aviso", news);
        tag.putString("quem", who);
        Invite invite = from.isEmpty() ? null : INVITES.get(player.getUUID());
        Match m = invite == null || invite.spot() < 0 ? null : MATCHES.get(invite.from());
        tag.putInt("conviteTam", m == null ? 1 : m.size);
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
            m = new Match(player.server, true, 1);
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

    // A fight asked for by code (the tournament), against a bot (friend null) or another player, won with need rounds. onEnd hears
    // which side won (0 = player) when it is over, with everyone still in the arena; it is not called when somebody gives up.
    // Called again from there, with the same people, it goes straight to the next fight; quit(player) takes them home. arena "" =
    // any that is free. pets: the souls Makima brings, if she is one of the two. False: it could not start.
    public static boolean fight(ServerPlayer player, String soul, ServerPlayer friend, String foe, String arena, boolean breaks, int need,
                                List<String> pets, java.util.function.IntConsumer onEnd) {
        List<String> souls = souls();
        if (friend == player || !souls.contains(soul) || !souls.contains(foe) && (friend != null || !INTRUDERS.contains(foe))) {
            return false;
        }
        Match m = MATCHES.get(player.getUUID());
        Match other = friend == null ? m : MATCHES.get(friend.getUUID());
        if (m == null && other == null) {
            if (refuses(player) != null || friend != null && refuses(friend) != null) {
                return false;
            }
            cancelInvites(player);
            m = new Match(player.server, friend == null, 1);
            m.ids[0] = player.getUUID();
            m.names[0] = player.getGameProfile().getName();
            if (friend != null) {
                cancelInvites(friend);
                m.bots[1] = false;
                m.ids[1] = friend.getUUID();
                m.names[1] = friend.getGameProfile().getName();
            }
        } else if (m == null || m != other || m.phase != END || m.size != 1 || m.bot != (friend == null) || m.spotOf(player) != 0) {
            return false;
        }
        m.pick[0] = soul;
        m.pick[1] = foe;
        m.breaks = breaks;
        m.ok[0] = m.ok[1] = true;
        m.need = Math.max(1, need);
        m.pets = pets;
        m.onEnd = onEnd;
        for (ServerPlayer p : m.players()) {
            MATCHES.put(p.getUUID(), m);
        }
        newFight(m);
        if (!start(m, arena)) {
            boolean away = m.players().stream().noneMatch(X1::lent);
            for (ServerPlayer p : m.players()) {
                if (away) {
                    MATCHES.remove(p.getUUID());
                    send(p);
                }
            }
            return false;
        }
        return true;
    }

    // One fight of the Gauntlet: ids and souls by spot, the villain on the last one, null = a bot. The people of the last one are
    // still in its arena, with their souls lent, and go straight to this one. False: it could not start, and nobody is in it.
    static boolean gauntlet(MinecraftServer server, UUID[] ids, String[] names, String[] souls, boolean breaks, GauntletLuta luta,
                            java.util.function.IntConsumer onEnd) {
        Match m = new Match(server, false, ids.length - 1, luta);
        for (int k = 0; k < m.spots; k++) {
            m.ids[k] = ids[k];
            m.names[k] = names[k];
            m.bots[k] = ids[k] == null;
            m.pick[k] = souls[k];
            m.ok[k] = true;
        }
        List<ServerPlayer> players = m.players();
        for (ServerPlayer p : players) {
            Match old = MATCHES.get(p.getUUID());
            if (old != null ? old.luta == null || old.phase != END : refuses(p) != null) {
                return false;
            }
        }
        for (ServerPlayer p : players) {
            cancelInvites(p);
            Match old = MATCHES.get(p.getUUID());
            if (old != null) {
                clearBots(old);
                for (int k = 0; k < old.spots; k++) {
                    release(old, k);
                }
            }
        }
        for (ServerPlayer p : players) {
            MATCHES.put(p.getUUID(), m);
        }
        m.breaks = breaks;
        m.need = 1;
        m.onEnd = onEnd;
        luta.m = m;
        if (start(m, luta.arena())) {
            return true;
        }
        if (players.stream().anyMatch(X1::lent)) {
            stop(m, "");
        } else {
            for (ServerPlayer p : players) {
                MATCHES.remove(p.getUUID());
                send(p);
            }
        }
        return false;
    }

    // The fight of the Gauntlet this one is in, or null.
    static GauntletLuta gauntlet(Entity e) {
        Match m = of(e);
        return m == null ? null : m.luta;
    }

    // Everyone in the scene of the Gauntlet asked to skip it.
    static void skip(ServerPlayer p) {
        Match m = MATCHES.get(p.getUUID());
        if (m != null && m.phase == SCENE) {
            m.vote[m.spotOf(p)] = true;
            if (m.all(m.vote)) {
                m.t = Integer.MAX_VALUE / 2;
            } else {
                send(m);
            }
        }
    }

    // The villain of a Gauntlet is bigger, with a life for the whole team (and anybody else has none of that left on).
    private static void dress(Match m, int k) {
        LivingEntity f = m.fighter(k);
        if (f != null) {
            GauntletLuta.dress(f, m.luta != null && k == m.luta.villain() ? m.luta : null);
        }
    }

    // ---- the fight

    private static void newFight(Match m) {
        m.wins[0] = m.wins[1] = 0;
        java.util.Arrays.fill(m.vote, false);
        java.util.Arrays.fill(m.kos, 0);
        java.util.Arrays.fill(m.damage, 0);
        m.round = 0;
        m.fought = 0;
        m.winner = -1;
        m.how = "";
    }

    // arena "" = any that is free.
    private static boolean start(Match m, String arena) {
        List<String> all = arenas(m.size);
        if (!arena.isEmpty() && !all.contains(arena) && m.luta == null) {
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
        clearBots(m);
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
        java.util.Arrays.fill(m.ready, false);
        newFight(m);
        m.phase(LOAD);
        for (ServerPlayer p : players) {
            p.stopUsingItem();
        }
        send(m);
        BattlegroundsMod.LOGGER.info("[x1] {} x {} em {}", who(m, 0), who(m, 1), arena);
        return true;
    }

    private static String who(Match m, int side) {
        List<String> list = new ArrayList<>();
        for (int k = side * m.size; k < m.end(side); k++) {
            list.add((m.bots[k] ? "bot" : m.names[k]) + " (" + m.pick[k] + ")");
        }
        return String.join(" + ", list);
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
        extra.put("makima", Makima.kept(player));
        player.setData(ModAttachments.X1_EXTRA, extra);
        player.setData(ModAttachments.X1_BACKUP, Dungeon.capture(player));
        player.setGameMode(GameType.SURVIVAL);
    }

    // The chosen soul on, as new: top tier, the whole kit awake, full life, no cooldowns.
    private static void lend(ServerPlayer player, String soul, List<String> pets) {
        // the puppets and souls of their own Makima stay home (borrow kept them)
        Makima.reset(player);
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
            if (Makima.is(player)) {
                Almas.give(player, pets);
            }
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
        Makima.reset(player);
        player.getPersistentData().merge(extra.getCompound("makima"));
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
        for (int k = 0; k < m.spots; k++) {
            LivingEntity f = m.fighter(k);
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
        for (int k = 0; k < m.spots; k++) {
            LivingEntity f = m.fighter(k);
            if (f != null && !f.isRemoved()) {
                Freeze.freeAll(f);
                Intangible.freeAll(f);
                FreshStart.of(f);
                f.removeAllEffects();
                f.clearFire();
                f.setDeltaMovement(Vec3.ZERO);
                hold(m, k);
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

    private static void clearBots(Match m) {
        for (int k = 0; k < m.spots; k++) {
            clearBot(m, k);
        }
    }

    private static void clearBot(Match m, int k) {
        if (m.bots[k]) {
            release(m, k);
        }
        if (m.bodies[k] != null) {
            settle(m.bodies[k]);
            m.bodies[k].discard();
            m.bodies[k] = null;
        }
    }

    private static final int BOT_ULT = 25 * 20;

    private static boolean spawnBot(Match m, int k) {
        m.bodies[k] = ChallengeArenas.x1Bot(m, k, m.pick[k]);
        if (m.bodies[k] instanceof SoulBoss boss) {
            boss.x1Fight();
            if (m.pick[k].equals(Chave.MAKIMA)) {          // (its power only comes with its first tick)
                Almas.give(boss, m.pets);
            }
            // the player comes in with the ult bar empty: the bot doesn't open the round with an expansion either
            int[] waits = boss.powerData().cooldowns;
            for (int slot = 0; slot < waits.length; slot++) {
                if (PowerData.isUlt(slot)) {
                    waits[slot] = Math.max(waits[slot], BOT_ULT);
                }
            }
            dress(m, k);
        }
        return m.bodies[k] != null;
    }

    // Who a team's bot goes for: the nearest of the others, though not all of them on the same one.
    static LivingEntity prey(Match m, int k) {
        LivingEntity me = m.fighter(k), best = null;
        double least = Double.MAX_VALUE;
        for (int o = 0; o < m.spots; o++) {
            LivingEntity f = m.fighter(o);
            if (m.side(o) == m.side(k) || m.down[o] || f == null || !f.isAlive()) {
                continue;
            }
            double d = me.distanceTo(f);
            for (int q = 0; q < m.spots; q++) {
                if (q != k && m.side(q) == m.side(k) && !m.down[q] && m.bodies[q] instanceof Mob mob && mob.getTarget() == f) {
                    d += 30;
                }
            }
            if (d < least) {
                least = d;
                best = f;
            }
        }
        return best;
    }

    // ---- out of the round, with mates still fighting: down on the floor for a moment, then watching them

    private static final int LYING = 45;

    private static void fall(Match m, int k) {
        LivingEntity f = m.fighter(k);
        m.down[k] = true;
        m.downAt[k] = m.t;
        m.combo[k] = 0;
        limp(m, k, null);
        if (m.luta != null) {
            m.luta.fell(k);
        }
        if (f instanceof Mob mob) {
            mob.setTarget(null);
        }
        if (f != null) {
            Intangible.hold(f, LYING + 10);
        }
        for (int o = 0; o < m.spots; o++) {
            if (m.bodies[o] instanceof Mob mob && !m.down[o] && mob.getTarget() == f) {
                mob.setTarget(prey(m, o));
            }
        }
        send(m);
        bars(m, true);
    }

    private static void fallen(Match m) {
        for (int k = 0; k < m.spots; k++) {
            if (!m.down[k]) {
                continue;
            }
            int lying = m.t - m.downAt[k];
            ServerPlayer p = m.player(k);
            if (lying == LYING && m.luta != null && m.fighter(k) != null) {
                m.luta.lies(k, m.fighter(k).position());
            }
            if (lying == LYING) {
                if (p != null) {
                    settle(p);
                    release(m, k);
                    p.setGameMode(GameType.SPECTATOR);
                    m.watch[k] = 0;
                } else if (m.bodies[k] != null) {
                    LivingEntity body = m.bodies[k];
                    if (body.level() instanceof ServerLevel level) {
                        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, body.getX(), body.getY() + 0.4, body.getZ(), 24, 0.5, 0.3, 0.5, 0.03);
                    }
                    clearBot(m, k);
                }
            }
            if (p != null && lying >= LYING && lying % 5 == 0) {
                look(m, k);
            }
        }
    }

    // The camera of someone out of the round, on a mate who is still up.
    private static void look(Match m, int k) {
        ServerPlayer p = m.player(k);
        if (p == null || !p.isSpectator()) {
            return;
        }
        List<LivingEntity> up = new ArrayList<>();
        for (int o = m.side(k) * m.size; o < m.end(m.side(k)); o++) {
            if (!m.down[o] && m.fighter(o) != null && !m.fighter(o).isRemoved()) {
                up.add(m.fighter(o));
            }
        }
        LivingEntity at = up.isEmpty() ? null : up.get(m.watch[k] % up.size());
        if (at != null && p.getCamera() != at) {
            p.setCamera(at);
        }
    }

    // Back in the fight where they fell, with part of a life (the Gauntlet's heroes).
    static void comeBack(Match m, int k, Vec3 at, float life) {
        ServerPlayer p = m.player(k);
        if (p != null) {
            rise(p);
            lend(p, m.pick[k], m.pets);
            dress(m, k);
            p.teleportTo((ServerLevel) p.level(), at.x, at.y, at.z, p.getYRot(), 0);
            CombatMode.enter(p);
        } else if (m.bots[k] && spawnBot(m, k)) {
            m.bodies[k].moveTo(at.x, at.y, at.z, m.bodies[k].getYRot(), 0);
        } else {
            return;
        }
        m.down[k] = false;
        LivingEntity f = m.fighter(k);
        f.setHealth(Math.max(1, f.getMaxHealth() * life));
        m.had[k] = f.getHealth();
        m.botLife[k] = life;
        Intangible.hold(f, 30);
        if (f instanceof Mob mob) {
            mob.setTarget(prey(m, k));
        }
        send(m);
        bars(m, true);
    }

    // Everyone who watched is a fighter again.
    private static void rise(Match m) {
        for (int k = 0; k < m.spots; k++) {
            ServerPlayer p = m.player(k);
            if (m.down[k] && p != null) {
                rise(p);
            }
            m.down[k] = false;
        }
    }

    private static void rise(ServerPlayer p) {
        p.setCamera(p);
        if (p.isSpectator()) {
            p.setGameMode(GameType.SURVIVAL);
        }
    }

    // Thrown down by the blow that took them out.
    private static void limp(Match m, int k, LivingEntity by) {
        LivingEntity f = m.fighter(k);
        if (f == null || DomainSpace.inside(f)) {
            return;
        }
        Vec3 away = by == null ? f.getLookAngle().reverse() : f.position().subtract(by.position());
        Izanami.release(f);
        PowerLogic.interrupt(f);
        Freeze.freeAll(f);
        Stun.apply(f, KO_TICKS + 10, true);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(f, new ModPayloads.Limp(f.getId(), ModPayloads.Limp.THROW, KO_TICKS + 20, 1));
        com.starkinhon.battlegroundsmod.combat.Combat.push(f, away, 0.9, 0.55);
    }

    static float life(Match m, int k) {
        LivingEntity f = m.fighter(k);
        if (f == null || !f.isAlive() || m.down[k]) {
            return 0;
        }
        return Math.clamp(f.getHealth() / f.getMaxHealth(), 0, 1);
    }

    private static float lives(Match m, int side) {
        float sum = 0;
        for (int k = side * m.size; k < m.end(side); k++) {
            sum += life(m, k);
        }
        return sum;
    }

    // Everyone as new on their spots for the next round.
    private static void nextRound(Match m) {
        m.round++;
        m.clock = SECONDS * 20;
        java.util.Arrays.fill(m.combo, 0);
        java.util.Arrays.fill(m.respawns, 0);
        java.util.Arrays.fill(m.botLife, 1);
        rise(m);
        m.winner = -1;
        m.how = "";
        for (int k = 0; k < m.spots; k++) {
            ServerPlayer p = m.player(k);
            if (p != null) {
                lend(p, m.pick[k], m.pets);
                dress(m, k);
                ChallengeArenas.x1Place(m, k, p);
                hold(m, k);
            } else if (m.bots[k]) {
                clearBot(m, k);
                if (!spawnBot(m, k)) {
                    stop(m, "sumiu");
                    return;
                }
                hold(m, k);
            }
        }
        if (m.luta != null) {
            m.luta.begin();
        }
        m.phase(ROUND);
        send(m);
        bars(m, true);
    }

    private static void go(Match m) {
        for (int k = 0; k < m.spots; k++) {
            release(m, k);
            LivingEntity f = m.fighter(k);
            if (f instanceof ServerPlayer p) {
                CombatMode.enter(p);
                if (Makima.is(p)) {
                    Almas.tell(p);
                }
            } else if (f instanceof Mob mob) {
                mob.setTarget(prey(m, k));
            }
            if (f != null) {
                m.had[k] = f.getHealth();
            }
        }
        m.phase(FIGHT);
        send(m);
    }

    // One of them is out: the round goes on while there is a mate up.
    static void beaten(Match m, int k, Entity by) {
        if (m.phase != FIGHT || m.down[k]) {
            return;
        }
        int o = by == null ? -1 : m.spotOf(by);
        if (o < 0 && m.luta != null && k != m.luta.villain()) {
            o = m.luta.villain();
        }
        if (o >= 0 && m.side(o) != m.side(k)) {
            m.kos[o]++;
        }
        if (m.up(m.side(k)) > 1) {
            fall(m, k);
            return;
        }
        over(m, m.side(k), "ko", k);
    }

    // The round is over: loser is the side that is down (-1 = the clock ran out with both the same), last the one who fell now.
    static void over(Match m, int loser, String how, int last) {
        if (m.phase != FIGHT) {
            return;
        }
        m.winner = loser < 0 ? -1 : 1 - loser;
        m.how = how.equals("ko") && (m.size > 1 ? m.up(m.winner) == m.size : life(m, m.winner) > 0.999f) ? "perfeito" : how;
        m.fought += m.luta == null ? SECONDS * 20 - m.clock : m.luta.age;
        if (m.luta != null) {
            m.luta.end();
        }
        if (loser >= 0) {
            m.wins[m.winner]++;
        }
        for (int k = 0; k < m.spots; k++) {
            if (m.fighter(k) instanceof Mob mob) {
                mob.setTarget(null);
            }
        }
        if (last >= 0) {
            LivingEntity by = null;
            for (int k = 0; k < m.spots; k++) {
                LivingEntity f = m.fighter(k);
                if (m.side(k) != loser && f != null && !m.down[k] && (by == null || f.distanceTo(m.fighter(last)) < by.distanceTo(m.fighter(last)))) {
                    by = f;
                }
            }
            limp(m, last, by);
            m.down[last] = m.size > 1;
        }
        m.phase(KO);
        send(m);
        bars(m, true);
    }

    private static void scene(Match m, boolean ending) {
        m.ending = ending;
        m.held = 0;
        if (ending) {
            java.util.Arrays.fill(m.ready, false);
        }
        java.util.Arrays.fill(m.vote, false);
        m.phase(SCENE);
        send(m);
    }

    private static void finish(Match m) {
        m.score[m.winner]++;
        closeDomains(m);
        List<ServerPlayer> watching = m.players();
        watching.removeIf(p -> !p.isSpectator());
        rise(m);
        for (ServerPlayer p : watching) {
            ChallengeArenas.x1Place(m, m.spotOf(p), p);     // from the mate they were watching back to their own spot
        }
        for (int k = 0; k < m.spots; k++) {
            LivingEntity f = m.fighter(k);
            settle(f);
            if (f != null) {
                Puppets.recall(f);
                hold(m, k);
            }
        }
        for (ServerPlayer p : m.players()) {
            home(p);
        }
        m.phase(END);
        send(m);
        BattlegroundsMod.LOGGER.info("[x1] fim: {} venceu {} a {}", who(m, m.winner), m.wins[m.winner], m.wins[1 - m.winner]);
        if (m.onEnd != null) {
            m.onEnd.accept(m.winner);
        }
    }

    // ---- leaving

    // The player gives up (the pause menu, the end screen, the menu's Voltar): the X1 is over for everyone. In a team that is only
    // when it was whoever started it; a friend who leaves has a bot in their place.
    public static void quit(ServerPlayer player) {
        Match m = MATCHES.get(player.getUUID());
        if (m == null) {
            cancelInvites(player);
            return;
        }
        if (m.phase == LEAVING) {
            return;
        }
        int k = m.spotOf(player);
        for (int o = 0; o < m.spots; o++) {
            if (o != k) {
                tell(m, o, "saiu", player.getDisplayName());
            }
        }
        if (goesOn(m, k)) {
            leave(m, k, player);
            send(m);
        } else {
            stop(m, "");
        }
    }

    // Everyone home after a fight asked for by code, with nobody giving up.
    public static void over(ServerPlayer player) {
        Match m = MATCHES.get(player.getUUID());
        if (m != null && m.phase != LEAVING) {
            stop(m, "");
        }
    }

    // The fight goes on without the one on that spot: a team's friend, or anyone of a Gauntlet with somebody else still in it.
    private static boolean goesOn(Match m, int k) {
        if (m.luta == null) {
            return m.size > 1 && k > 0;
        }
        for (int o = 0; o < m.spots; o++) {
            if (o != k && !m.bots[o] && m.ids[o] != null) {
                return true;
            }
        }
        return false;
    }

    // A friend goes home alone, and a bot with the same soul takes the spot.
    private static void leave(Match m, int k, ServerPlayer p) {
        float life = Math.clamp(p.getHealth() / p.getMaxHealth(), 0.02f, 1);
        boolean borrowed = lent(p);
        if (borrowed) {
            rise(p);
            settle(p);
        }
        release(m, k);
        MATCHES.remove(p.getUUID());
        m.ids[k] = null;
        m.names[k] = "";
        m.bots[k] = true;
        m.ok[k] = m.phase != SOULS;
        if (borrowed) {
            ChallengeArenas.dungeonStop(p);
            GauntletLuta.dress(p, null);
            giveBack(p);
        }
        send(p);
        if (m.built && (m.phase == FIGHT && !m.down[k] || m.phase == ROUND) && spawnBot(m, k)) {
            m.botLife[k] = life;
            m.bodies[k].setHealth(Math.max(1, m.bodies[k].getMaxHealth() * life));
            if (m.phase == ROUND) {
                hold(m, k);
            }
        }
    }

    private static void stop(Match m, String why) {
        if (!why.isEmpty()) {
            for (int k = 0; k < m.spots; k++) {
                tell(m, k, why);
            }
        }
        rise(m);
        clearBots(m);
        for (int k = 0; k < m.spots; k++) {
            ServerPlayer p = m.player(k);
            if (p == null) {
                continue;
            }
            if (k == 0) {
                cancelInvites(p);
            }
            if (!lent(p)) {
                continue;
            }
            settle(p);
            hold(m, k);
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
        for (int k = 0; k < m.spots; k++) {
            ServerPlayer p = m.player(k);
            if (p == null || MATCHES.get(p.getUUID()) != m) {
                continue;
            }
            // (the client's ink closes over the arena first)
            if (lent(p) && (m.t < WIPE || m.t < HOME_WAIT && !ChallengeArenas.preloaded(homeLevel(p), homePos(p)))) {
                anyone = true;
                continue;
            }
            release(m, k);
            ChallengeArenas.dungeonStop(p);
            MATCHES.remove(p.getUUID());
            GauntletLuta.dress(p, null);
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
            firmGround(player);
            send(player);
        }
    }

    // The world the title menu's X1 keeps for itself (its folder).
    public static final String WORLD = "souls-x1";

    // That world has to open ready for a fight: whoever was saved falling into the void, or dead, starts on firm ground, alive
    // (else they die behind the bracket's screen, which waits for a player who is free). Any other world is left alone.
    private static void firmGround(ServerPlayer player) {
        java.nio.file.Path folder = player.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().getFileName();
        if (player.server.isDedicatedServer() || folder == null || !WORLD.equals(folder.toString())
                || ChallengeArenas.isArena(player.level().dimension())) {
            return;
        }
        boolean dead = player.isDeadOrDying();
        if (dead) {
            player.setHealth(player.getMaxHealth());
            player.deathTime = 0;
        }
        if (!dead && groundBelow(player.serverLevel(), player.blockPosition())) {
            return;
        }
        ServerLevel level = player.server.overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        // the nearest ground around the spawn: what is left there may be a hole down to the void
        for (int far = 0; far <= 1024; far += 16) {
            for (int side = 0; side < (far == 0 ? 1 : 8); side++) {
                double turn = side * Math.PI / 4;
                int x = spawn.getX() + (int) Math.round(Math.cos(turn) * far), z = spawn.getZ() + (int) Math.round(Math.sin(turn) * far);
                level.getChunk(x >> 4, z >> 4);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > level.getMinBuildHeight() && level.getFluidState(new BlockPos(x, y - 1, z)).isEmpty()) {
                    player.teleportTo(level, x + 0.5, y, z + 0.5, player.getYRot(), player.getXRot());
                    player.setDeltaMovement(Vec3.ZERO);
                    player.resetFallDistance();
                    return;
                }
            }
        }
    }

    static boolean groundBelow(ServerLevel level, BlockPos at) {
        for (int y = Math.min(at.getY(), level.getMaxBuildHeight() - 1); y >= level.getMinBuildHeight(); y--) {
            if (level.getBlockState(at.atY(y)).blocksMotion()) {
                return true;
            }
        }
        return false;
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
        int k = m.spotOf(player);
        if (player.isSpectator() && lent(player)) {
            rise(player);
        }
        release(m, k);
        MATCHES.remove(player.getUUID());
        settle(player);
        if (m.bot) {
            clearBots(m);
        } else if (m.phase != LEAVING) {
            for (int o = 0; o < m.spots; o++) {
                if (o != k) {
                    tell(m, o, "saiu", player.getDisplayName());
                }
            }
            m.ids[k] = null;
            if (!goesOn(m, k)) {
                stop(m, "");
                return;
            }
            m.names[k] = "";
            m.bots[k] = true;
            m.ok[k] = m.phase != SOULS;
            if (m.built && m.phase == FIGHT && !m.down[k]) {
                spawnBot(m, k);
            }
            send(m);
        }
    }

    // ---- each tick, and the blows

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!INVITES.isEmpty() && server.getTickCount() % 10 == 0) {
            long now = server.getTickCount();
            List<ServerPlayer> late = new ArrayList<>();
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
                    late.add(from);
                }
                return true;
            });
            for (ServerPlayer from : late) {
                if (busy(from)) {
                    send(MATCHES.get(from.getUUID()));
                }
            }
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
        for (int k = 0; k < m.spots; k++) {
            if (m.bots[k]) {
                continue;
            }
            ServerPlayer p = m.player(k);
            boolean gone = p == null || (m.phase == SOULS || m.phase == ARENA) && !lent(p) && (!p.isAlive() || ChallengeArenas.inFight(p));
            // taken out of the arena by something else (a command), or the arena itself is gone
            boolean out = p != null && m.phase >= LOAD && (arena == null || m.built && p.level() != arena);
            if (gone || out) {
                if (p != null && goesOn(m, k)) {
                    leave(m, k, p);
                    send(m);
                    continue;
                }
                stop(m, out ? "sumiu" : "");
                return;
            }
        }
        if (m.built && m.t % 40 == 1) {
            ChallengeArenas.x1Keep(m);
        }
        for (ServerPlayer p : m.players()) {
            if (lent(p) && !p.isSpectator()) {
                Flight.revoke(p);
                p.getFoodData().setFoodLevel(20);
                if (m.t % 600 == 599 && m.phase != FIGHT) {
                    home(p);
                }
            }
        }
        switch (m.phase) {
            case ARENA -> {
                // the one they are looking at starts to load while they still choose: they wait less after it
                if (!m.random && m.arena.equals(m.eyed)) {
                    if (++m.eyedFor % AHEAD_EVERY == AHEAD_AFTER) {
                        ChallengeArenas.x1Ahead(m.server, m.arena);
                    }
                } else {
                    m.eyed = m.random ? "" : m.arena;
                    m.eyedFor = 0;
                }
            }
            case LOAD -> {
                boolean seen = m.all(m.ready);
                if (m.built && m.t >= (m.luta != null ? VS_GAUNTLET : VS + (m.size > 1 ? 4 : 0) + (m.random ? ROULETTE : 0)) && m.t >= m.builtAt + 10 && (seen || m.t > SLOW) && !ChallengeArenas.x1Mending(m)
                        && (ChallengeArenas.x1Alive(m) || m.t > SLOW)) {
                    if (m.luta != null && m.luta.scene(false) > 0) {
                        scene(m, false);
                    } else {
                        nextRound(m);
                    }
                }
            }
            case SCENE -> {
                if (m.held >= 0 && m.t < 100_000) {
                    // it begins for everybody at once, when the slowest has it
                    if (m.all(m.ready) || ++m.held > SCENE_WAIT) {
                        m.held = -1;
                        m.t = 0;
                        send(m);
                    } else {
                        m.t = 0;
                    }
                }
                if (m.t >= m.luta.scene(m.ending)) {
                    if (m.ending) {
                        finish(m);
                    } else {
                        nextRound(m);
                    }
                }
            }
            case ROUND -> {
                if (m.t >= (m.luta != null ? GauntletLuta.BAND : INTRO + (m.round == 1 ? ABRE : 0))) {
                    go(m);
                }
            }
            case FIGHT -> fight(m);
            case KO -> {
                if (m.t == 12 && m.winner >= 0) {
                    for (int k = m.winner * m.size; k < m.end(m.winner); k++) {
                        if (m.bots[k] && m.bodies[k] != null) {
                            hold(m, k);     // the bot stands over the loser
                        }
                    }
                }
                if (m.t == 20) {
                    closeDomains(m);        // (its own closing scene, over before the ink)
                }
                if (m.t >= KO_TICKS) {
                    if (m.luta != null && m.winner == 1 && m.luta.scene(true) > 0) {
                        scene(m, true);
                    } else if (m.winner >= 0 && m.wins[m.winner] >= m.need) {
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
                    rise(m);
                    for (int k = 0; k < m.spots; k++) {
                        settle(m.fighter(k));
                    }
                    m.whole = 0;
                    clearBots(m);
                    ChallengeArenas.x1Place(m);
                    for (int k = 0; k < m.spots; k++) {
                        hold(m, k);
                    }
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
        for (int k = 0; k < m.spots; k++) {
            if (m.down[k]) {
                continue;
            }
            LivingEntity f = m.fighter(k);
            if (m.bots[k] && (f == null || f.isRemoved())) {
                if (m.respawns[k] < 5) {
                    // gone without being beaten: back with the life it had
                    m.respawns[k]++;
                    BattlegroundsMod.LOGGER.warn("[x1] o bot {} sumiu ({}), volta com {}", m.pick[k], f == null ? "null" : f.getRemovalReason(), m.botLife[k]);
                    if (spawnBot(m, k)) {
                        m.bodies[k].setHealth(Math.max(1, m.bodies[k].getMaxHealth() * m.botLife[k]));
                        ((Mob) m.bodies[k]).setTarget(prey(m, k));
                    }
                    send(m);
                    return;
                }
                f = null;
            }
            if (f == null) {
                stop(m, "sumiu");
                return;
            }
            if (!f.isAlive()) {
                // a life that ran out with no death to stop (onDeath)
                f.setHealth(1);
                beaten(m, k, f.getLastHurtByMob());
                if (m.phase != FIGHT) {
                    return;
                }
                continue;
            }
            m.had[k] = f.getHealth();
            if (m.bots[k]) {
                m.botLife[k] = life(m, k);
                if (m.t % 10 == 0 && f instanceof Mob mob && (m.luta == null || !m.luta.sent(k)) && (mob.getTarget() == null || m.size > 1 && mob instanceof SoulBoss boss && !hunts(boss, mob.getTarget()))) {
                    mob.setTarget(prey(m, k));
                }
            }
            if (m.combo[k] > 0 && m.t - m.comboAt[k] > COMBO) {
                m.combo[k] = 0;
            }
        }
        fallen(m);
        if (m.luta != null) {
            m.luta.tick();
            if (m.phase == FIGHT && m.t % 2 == 0) {
                bars(m, m.t % 20 == 0);
            }
            return;
        }
        // nobody loses by the clock what an Izanami is about to take back
        if (--m.clock <= 0) {
            m.clock = 0;
            float d = lives(m, 0) - lives(m, 1);
            over(m, Math.abs(d) < 0.001f ? -1 : d > 0 ? 1 : 0, "tempo", -1);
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
                for (LivingEntity body : x.bodies) {
                    if (body == e) {
                        return x;
                    }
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
        } else if (m != null && m.phase == FIGHT && m.down[Math.max(0, m.spotOf(event.getEntity()))]) {
            event.setCanceled(true);        // already out of this round
        } else if (m != null && m.luta != null && m.phase == FIGHT) {
            m.luta.hurt(event, m.spotOf(event.getEntity()));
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
        Entity from = ArenaParty.controller(event.getSource().getEntity());
        int k = from == null ? -1 : m.spotOf(from);
        if (k >= 0 && side >= 0 && m.side(k) != side) {
            m.combo[k]++;
            m.comboAt[k] = m.t;
            int hit = m.spotOf(event.getEntity());
            float taken = Math.min(event.getNewDamage(), m.had[hit]);
            m.had[hit] -= taken;
            m.damage[k] += taken;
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
        beaten(m, m.spotOf(event.getEntity()), ArenaParty.controller(event.getSource().getEntity()));
    }

    // ---- to the clients

    private static void bars(Match m, boolean force) {
        float[] now = new float[m.spots];
        for (int k = 0; k < m.spots; k++) {
            // (the one who fell was left with 1 point: nobody dies here)
            boolean fell = m.down[k] || m.phase == KO && m.winner >= 0 && !m.how.equals("tempo") && m.side(k) != m.winner;
            now[k] = fell ? 0 : life(m, k);
        }
        if (!force && java.util.Arrays.equals(now, m.sent) && java.util.Arrays.equals(m.combo, m.sentCombo)) {
            return;
        }
        m.sent = now;
        m.sentCombo = m.combo.clone();
        List<Float> lives = new ArrayList<>();
        List<Integer> combos = new ArrayList<>();
        for (int k = 0; k < m.spots; k++) {
            lives.add(now[k]);
            combos.add(m.combo[k]);
        }
        ModPayloads.X1Bars payload = new ModPayloads.X1Bars(lives, m.clock, combos);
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
            tag.putInt("eu", m.spotOf(player));
            tag.putBoolean("bot", m.bot);
            tag.putInt("tam", m.size);
            tag.putBoolean("outro", m.onEnd != null);
            if (m.luta != null) {
                tag.putBoolean("gauntlet", true);
                tag.putInt("vagas", m.spots);
                tag.putBoolean("final", m.ending);
                tag.putBoolean("rodando", m.held < 0);
                tag.putInt("cena", m.phase == SCENE ? Math.max(0, m.luta.scene(m.ending) - m.t) : 0);
            }
            tag.putInt("meta", m.need);
            for (int k = 0; k < m.spots; k++) {
                tag.putString("nome" + k, m.names[k]);
                tag.putString("alma" + k, m.pick[k]);
                tag.putBoolean("ok" + k, m.ok[k]);
                tag.putBoolean("voto" + k, m.vote[k]);
                if (m.size > 1) {
                    ServerPlayer called = m.phase == SOULS && m.bots[k] ? calledTo(m, k) : null;
                    tag.putBoolean("robo" + k, m.bots[k]);
                    tag.putString("chamado" + k, called == null ? "" : called.getGameProfile().getName());
                    tag.putBoolean("caiu" + k, m.down[k]);
                    tag.putInt("id" + k, m.fighter(k) == null ? 0 : m.fighter(k).getId());
                    tag.putInt("ko" + k, m.kos[k]);
                    tag.putInt("dano" + k, Math.round(m.damage[k]));
                }
            }
            for (int side = 0; side < 2; side++) {
                tag.putInt("vence" + side, m.wins[side]);
                tag.putInt("placar" + side, m.score[side]);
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
