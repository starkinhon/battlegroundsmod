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
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.BossSpec;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The challenge arenas (plan "Souls: Multiverso e Progressão", Stark 2026-11-10): every character of a universe's
// Livro dos Desafios has its own arena. The player goes to any of them whenever they want (from the book), a 3-2-1
// countdown brings the character in, invisible walls keep both inside, and beating it:
// - stamps the card DERROTADO in the book;
// - lets that character spawn in its universe's world (before that, only rarely: chanceRara);
// - brings the player back home after a few seconds (time to pick up the soul).
// All arenas live in a void dimension (soulsbattlegrounds:arenas, arenas_noite for the ones that happen at night,
// arenas_caverna for the closed ones), one slot each. Each arena is the canon place of that fight (Stark 2026-11-12), made by tools/arenas and read from
// souls_arenas/<id>.bin (ArenaTemplate): the same blocks the web preview shows. Before every fight it is put back the
// way the generator made it over a few ticks (the fight circle cleaned of what the last fight left), with its own
// biome for the sky, fog and grass colours, and invisible walls round the fight circle. Dying or leaving ends the fight.
// A universe's bosses open once the player beats some of its SubAlmas (subAlmasParaChefes).
// With /gamerule soulsProgressao false (arena mode) or in a flat world everything stays free, spawns included.
public final class ChallengeArenas {
    public static final ResourceKey<Level> ARENAS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arenas"));
    // Same void, the clock stopped at midnight: Shibuya on Halloween night, the metro, the Infinity Castle.
    public static final ResourceKey<Level> ARENAS_NIGHT = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arenas_noite"));
    // The ones under a roof of rock (Meta.fechada): a dimension with no sky light at all. Under a sky every block of the
    // cave's thick rock made the light engine darken the air around it, and the server stood still for some 20 seconds
    // when the players came in.
    public static final ResourceKey<Level> ARENAS_CAVE = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arenas_caverna"));
    // The scenery of an arena reaches ~180 blocks from its centre; the old round arenas (every 400 blocks on z = 0)
    // stay behind, out of sight, on their own row.
    public static final int SPACING = 1024;
    public static final int ROW_Z = 8192;
    // Senhor Kaioh's planet (universe/KaiohPlanet): the Goku arena's build, on a row of its own (no fight ever there).
    public static final int KAIOH_Z = ROW_Z + SPACING;
    // The playable introduction (intro/Intro): each player in it gets a row of their own from here (one row every SPACING
    // on z), with its acts side by side on x (INTRO_ACTS, one arena build each). Nothing else is ever built there.
    public static final int INTRO_Z = ROW_Z + 2 * SPACING;
    public static final int INTRO_ROWS = 64;
    public static final List<String> INTRO_ACTS = List.of("vale_do_fim", "vegeta", "intro_shibuya", "intro_metro");
    private static final int FLOOR_Y = 64;
    // Server time per tick spent putting an arena back (the tick has 50 ms). Stark's PC test 2026-11-13: a fixed 40k
    // blocks per tick ate 200-460 ms per tick, mostly generating the void chunks on the main thread; now the chunks are
    // loaded first by a ticket (worker threads) and the placing stops after this much time.
    private static final long BUILD_NANOS = 12_000_000L;
    // The same when everybody in the game is waiting for this arena: nobody is fighting, the tick still fits in its 50 ms, and they
    // wait for less than half the time (Stark 2026-12-30, LAN: "demorava bastante pra ele entrar numa arena").
    private static final long ALONE_NANOS = 35_000_000L;
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> ARENA_TICKET =
            net.minecraft.server.level.TicketType.create("soulsbattlegrounds_arena", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong));
    // The chunks of an arena still being chosen (X1), let go soon after nobody looks at it any more.
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> AHEAD_TICKET =
            net.minecraft.server.level.TicketType.create("soulsbattlegrounds_ahead", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 100);
    // The place each player goes home to, loaded before they go: taking a player to a spot whose chunks are not loaded
    // makes the whole server wait for them (2.5 to 8 s on Stark's LAN 2026-12-24, 4.6 s in the cloud test), and a guest
    // sees the game frozen. Asked for at the win, 12 s before the trip; it lapses by itself.
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> HOME_TICKET =
            net.minecraft.server.level.TicketType.create("soulsbattlegrounds_home", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 1200);
    private static final int HOME_RADIUS = 3;
    // The longest the trip home waits for those chunks past its time.
    private static final int HOME_WAIT = 400;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final int COUNTDOWN = 80;
    private static final int RETURN_DELAY = 240;
    // At least this long between the end of an Extraction and the trip home.
    private static final int EXTRACTED = 40;
    // Arena regen (Stark 2026-11-20): at most once every 15 s, at most this many blocks kept per fight, this much server time per tick.
    private static final int REGEN_COOLDOWN = 300;
    private static final int REGEN_MAX_BLOCKS = 400_000;
    // How much of the arena has to be destroyed for it to be put back (Stark 2026-12-28: by how much is destroyed, and
    // also when someone falls out of it, catchFall and keepInside): this share of the fight circle, a spot counting as destroyed once DUG blocks of its column are
    // gone; or this many blocks in all, so the ones to put back never pass what is kept.
    private static final double REGEN_DESTROYED = 0.5;
    private static final int DUG = 4;
    private static final int REGEN_BLOCKS = 200_000;
    private static final long REGEN_NANOS = 25_000_000L;

    private enum State { BUILDING, COUNTDOWN, FIGHT, DONE, X1 }

    private static final class Session {
        String id;
        BlockPos center;
        ResourceKey<Level> arena;
        ArenaTemplate.Meta meta;
        Build build;
        // Everyone who came in (also those who fell since: the win counts for them), where each goes back to, and
        // who already took the soul home.
        final List<UUID> members = new ArrayList<>();
        final Map<UUID, Back> back = new HashMap<>();
        final java.util.Set<UUID> paid = new java.util.HashSet<>();
        long fightAt;
        long buildStart;
        long buildNanos;
        long doneAt;
        UUID boss;
        boolean bossDied;
        int respawns;
        // Modo Difícil: the strongest player's tier when the fight was asked for (-1 = Normal)
        int hardTier = -1;
        // The Dungeon (Dungeon.java): the arena is id, the character that fights in it is bossId at bossTier (exactly), and the
        // wait before the fight is countdown ticks.
        boolean dungeon;
        String bossId;
        int bossTier = -1;
        int countdown = COUNTDOWN;
        // /soul desafios livre: the arena whole and nobody to fight, for as long as they stay (Stark 2026-12-24: to record the
        // techniques in it).
        boolean livre;
        // Modo X1 (challenge/X1): two fighters, one on each spot. X1 runs the fight; the session only keeps the arena whole and
        // everyone inside it.
        X1.Match x1;
        State state = State.COUNTDOWN;
        // Every block the fight changed, with what it was (first change only), to put the arena back once too much of it is
        // destroyed; the regen running now (null = none) and when the next one may start.
        it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Saved> changed = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        // the server tick the players' homes were last asked for (keepHome)
        int homeKept;
        // the blocks to put back, chunk by chunk and from the bottom up (byPlace), and what each one was
        long[] regen;
        Saved[] regenTo;
        int regenAt;
        long regenReady;
        // Blocks gone from each column of the fight circle, how many columns count as destroyed and how many there are.
        byte[] dug;
        int dugColumns;
        // blocks of changed inside the fight circle (an X1 keeps the scenery's too)
        int inside;
        int floorColumns;
        // Enough of the arena is destroyed: when the blocks stop changing it is put back and everyone, the challenger too,
        // goes back to their spots. -1 = not yet; lastChange = the last block the fight changed.
        long breachAt = -1;
        long lastChange;
        // The soul crystals this fight's win gave (each one seen lying in the arena, by entity), so every player of the group
        // gets a copy even after someone picked the crystal up (Stark 2026-12-04, the audit: the first to grab it left the
        // friends with none), and when the win came.
        final Map<UUID, ItemStack> prize = new java.util.LinkedHashMap<>();
        long wonAt;
    }

    private record Saved(BlockState state, net.minecraft.nbt.CompoundTag tag) {
    }

    private record Back(ResourceKey<Level> level, Vec3 pos, float yaw) {
    }

    // Each player in a fight maps to it; a group's players share one.
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private ChallengeArenas() {
    }

    // While the arena itself is being placed or cleared (server thread only): its barriers and bedrock may change.
    private static int placing;

    // Stark 2026-11-13: Madara's meteor and Shigaraki's decay wiped out the invisible wall and the floor of the arenas
    // (the skills set blocks directly, so a barrier's blast resistance never comes into it). In the arena dimensions
    // nothing but the arena builder may change a barrier or bedrock block (LevelMixin asks here before every setBlock).
    public static boolean protectedBlock(Level level, BlockPos pos) {
        if (placing > 0 || level.isClientSide()) {
            return false;
        }
        if (!isArena(level.dimension())) {
            return false;
        }
        BlockState old = level.getBlockState(pos);
        return old.is(Blocks.BARRIER) || old.is(Blocks.BEDROCK);
    }

    // Stark 2026-11-20: further on in the progression the techniques blow the arena apart (and it should: it looks good),
    // but then the player, the friend and the challenger fell, came back on their spot over the hole and fell again, in
    // a loop. Now the arena keeps breaking, and the first change of every block during the fight is kept here (LevelMixin,
    // before every setBlock); when half of the arena is destroyed it is put back as it was and everyone goes back to their
    // spots (checkBreach, startRegen).
    public static void beforeSetBlock(Level level, BlockPos pos, BlockState state) {
        if (placing > 0 || SESSIONS.isEmpty() || level.isClientSide() || !isArena(level.dimension())) {
            return;
        }
        for (Session s : SESSIONS.values()) {
            if (s.center == null || s.meta == null || s.state == State.BUILDING || !level.dimension().equals(s.arena)) {
                continue;
            }
            int y = pos.getY() - s.center.getY();
            double dx = pos.getX() - s.center.getX(), dz = pos.getZ() - s.center.getZ();
            // (an X1 starts every round with the scenery behind the wall whole too)
            double r = s.meta.raio() + (s.x1 != null ? X1_AROUND : 2.5);
            if (y < s.meta.minY() || y > s.meta.altura() + 20 || dx * dx + dz * dz > r * r) {
                continue;
            }
            boolean fighting = s.state == State.FIGHT || s.state == State.X1 && s.x1.fighting();
            if (fighting) {
                s.lastChange = level.getGameTime();
            }
            long key = pos.asLong();
            if (s.changed.size() < (s.x1 != null ? 2 * REGEN_MAX_BLOCKS : REGEN_MAX_BLOCKS) && !s.changed.containsKey(key)) {
                BlockState old = level.getBlockState(pos);
                net.minecraft.world.level.block.entity.BlockEntity be = old.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                s.changed.put(key, new Saved(old, be == null ? null : be.saveWithFullMetadata(level.registryAccess())));
                if (old.blocksMotion() && !state.blocksMotion()) {
                    dig(s, pos.getX() - s.center.getX(), pos.getZ() - s.center.getZ());
                }
                double in = s.meta.raio() + 2.5;
                if (dx * dx + dz * dz <= in * in) {
                    s.inside++;
                }
                if (fighting && s.breachAt < 0 && (destroyed(s) >= REGEN_DESTROYED || s.inside >= REGEN_BLOCKS)) {
                    s.breachAt = s.lastChange;
                }
            }
            return;
        }
    }

    // One more block gone from a column of the fight circle.
    private static void dig(Session s, int dx, int dz) {
        int r = s.meta.raio();
        if (dx * dx + dz * dz > r * r) {
            return;
        }
        int size = 2 * r + 1;
        if (s.dug == null) {
            s.dug = new byte[size * size];
            s.floorColumns = floorColumns(s.id, r);
        }
        int i = (dx + r) * size + dz + r;
        if (s.dug[i] < DUG && ++s.dug[i] == DUG) {
            s.dugColumns++;
        }
    }

    // How much of the fight circle is destroyed, 0 to 1.
    private static double destroyed(Session s) {
        return s.floorColumns <= 0 ? 0 : (double) s.dugColumns / s.floorColumns;
    }

    // The columns of the fight circle that have ground (the void round the Infinity Castle's hall is not floor to destroy).
    private static int floorColumns(String id, int r) {
        ArenaTemplate t = ArenaTemplate.get(id);
        int n = 0;
        for (int c = 0; t != null && c < t.columns; c++) {
            if (t.colX[c] * t.colX[c] + t.colZ[c] * t.colZ[c] > r * r) {
                continue;
            }
            for (int k = t.runStart[c]; k < t.runStart[c + 1]; k++) {
                if (t.runY[k] <= 2 && t.runY[k] + t.runLen[k] > -30) {
                    n++;
                    break;
                }
            }
        }
        return n > 0 ? n : (int) (Math.PI * r * r);
    }

    // The arena starts going back to how it was (a few ticks at most, see stepRegen), unless it did less than 15 s ago.
    private static void startRegen(ServerLevel arena, Session session, String why) {
        long now = arena.getGameTime();
        if (session.regen != null || now < session.regenReady || session.state == State.BUILDING) {
            return;
        }
        // One section at a time (Stark 2026-12-30, LAN): in the map's own order every section was sent to the guest, lit and
        // drawn again 3 to 7 times until the arena was whole.
        long[] order = session.changed.keySet().toLongArray();
        it.unimi.dsi.fastutil.longs.LongArrays.quickSort(order, ChallengeArenas::byPlace);
        session.regen = order;
        session.regenTo = new Saved[order.length];
        for (int i = 0; i < order.length; i++) {
            session.regenTo[i] = session.changed.get(order[i]);
        }
        session.regenAt = 0;
        session.changed = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        session.breachAt = -1;
        session.dug = null;
        session.dugColumns = 0;
        session.inside = 0;
        BattlegroundsMod.LOGGER.info("[arena] {}: {}, refazendo {} blocos", session.id, why, session.regen.length);
    }

    private static int byPlace(long a, long b) {
        int c = Integer.compare(BlockPos.getX(a) >> 4, BlockPos.getX(b) >> 4);
        if (c == 0) {
            c = Integer.compare(BlockPos.getZ(a) >> 4, BlockPos.getZ(b) >> 4);
        }
        if (c == 0) {
            c = Integer.compare(BlockPos.getY(a), BlockPos.getY(b));
        }
        return c != 0 ? c : Long.compare(a, b);
    }

    // Someone fell out of the arena: it is put back too, only while they are fighting (never the free arena, `livre`).
    private static void fellRegen(ServerLevel arena, Session session, String why) {
        if (session.state == State.FIGHT || session.state == State.X1 && session.x1.fighting()) {
            startRegen(arena, session, why);
        }
    }

    // Too much of the arena destroyed (beforeSetBlock): once the blast is over (1.5 s with no block changing, 6 s at most) the
    // arena is put back; within 15 s of the last regen it waits for that to pass.
    private static void checkBreach(ServerLevel arena, Session session) {
        if (session.breachAt < 0 || session.regen != null) {
            return;
        }
        long now = arena.getGameTime();
        if (now < session.regenReady || (now - session.lastChange < 30 && now - session.breachAt < 120)) {
            return;
        }
        startRegen(arena, session, Math.round(destroyed(session) * 100) + "% da arena destruída");
    }

    // Puts back the blocks with a time budget per tick; when it is done everyone of the fight (and the challenger) goes
    // back to their starting spots on top of the arena. Returns true while it still runs.
    private static boolean stepRegen(ServerLevel arena, Session session, List<ServerPlayer> players) {
        if (session.regen == null) {
            return false;
        }
        long t0 = System.nanoTime();
        placing++;
        try {
            while (session.regenAt < session.regen.length) {
                long key = session.regen[session.regenAt];
                Saved saved = session.regenTo[session.regenAt++];
                BlockPos pos = BlockPos.of(key);
                arena.setBlock(pos, saved.state(), FLAGS);
                // (water that ran in, or sand that fell, before its turn came is not how the arena was)
                session.changed.remove(key);
                if (saved.tag() != null) {
                    net.minecraft.world.level.block.entity.BlockEntity be = arena.getBlockEntity(pos);
                    if (be != null) {
                        be.loadWithComponents(saved.tag(), arena.registryAccess());
                        be.setChanged();
                        arena.sendBlockUpdated(pos, saved.state(), saved.state(), Block.UPDATE_CLIENTS);
                    }
                }
                if ((session.regenAt & 255) == 0 && System.nanoTime() - t0 > REGEN_NANOS) {
                    break;
                }
            }
            // As in Build.step: the rivers stay where they were built, and the sand does not fall before the floor under it is back.
            int r = session.meta.raio() + X1_AROUND;
            BlockPos c = session.center;
            net.minecraft.world.level.levelgen.structure.BoundingBox box = new net.minecraft.world.level.levelgen.structure.BoundingBox(
                    c.getX() - r, arena.getMinBuildHeight(), c.getZ() - r, c.getX() + r, arena.getMaxBuildHeight(), c.getZ() + r);
            arena.getFluidTicks().clearArea(box);
            arena.getBlockTicks().clearArea(box);
        } finally {
            placing--;
        }
        if (session.regenAt < session.regen.length) {
            if (arena.getGameTime() % 10 == 0) {
                for (ServerPlayer player : players) {
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena.refazendo"), true);
                }
            }
            return true;
        }
        session.regen = null;
        session.regenTo = null;
        session.regenReady = arena.getGameTime() + REGEN_COOLDOWN;
        regroup(arena, session, players);
        return false;
    }

    // Everyone back on top: the players on their starting spots side by side (as when they came in), the challenger on its own.
    // Someone up in an expansion's space stays there (the expansion brings them back when it ends).
    private static void regroup(ServerLevel arena, Session session, List<ServerPlayer> players) {
        if (session.x1 != null) {
            x1Place(session.x1);
            return;
        }
        ArenaTemplate.Meta meta = session.meta;
        BlockPos c = session.center;
        double dx = meta.desafiante()[0] - meta.jogador()[0], dz = meta.desafiante()[2] - meta.jogador()[2];
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        double len = Math.max(1e-3, Math.sqrt(dx * dx + dz * dz));
        double sideX = -dz / len, sideZ = dx / len;
        BlockPos spot = safeSpot(arena, session, c.offset(meta.jogador()[0], meta.jogador()[1], meta.jogador()[2]));
        for (int i = 0; i < players.size(); i++) {
            ServerPlayer player = players.get(i);
            // (nor up in the sky for the Esfera da Destruição Planetária's cutscene: it brings them back when it ends)
            if (player.isSpectator() || com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(player) || com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(player)) {
                continue;
            }
            int step = (i + 1) / 2 * 2 * (i % 2 == 1 ? 1 : -1);
            BlockPos at = BlockPos.containing(spot.getX() + 0.5 + sideX * step, spot.getY(), spot.getZ() + 0.5 + sideZ * step);
            if (step != 0 && !standable(arena, at)) {
                at = spot;
            }
            player.teleportTo(arena, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            player.fallDistance = 0;
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena.refez").withStyle(s -> s.withColor(0xF2C94C)), true);
        }
        Entity boss = session.boss == null ? null : arena.getEntity(session.boss);
        if (boss != null && boss.isAlive() && !com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(boss) && !(boss instanceof net.minecraft.world.entity.LivingEntity living
                && com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(living))) {
            BlockPos at = safeSpot(arena, session, spawnPos(session));
            boss.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.fallDistance = 0;
        }
        Fx.sound(arena, Vec3.atCenterOf(c), SoundEvents.END_PORTAL_SPAWN, 0.5f, 1.6f);
    }

    // A building that crosses the invisible wall is part of the wall (the barrier only fills the air around it). When a
    // technique blows a hole in it, the hole becomes barrier, so the fight never leaks out through the rubble.
    public static BlockState ringFill(Level level, BlockPos pos, BlockState state) {
        if (placing > 0 || level.isClientSide() || !state.isAir() || !isArena(level.dimension())) {
            return state;
        }
        for (Session s : SESSIONS.values()) {
            if (s.center == null || s.meta == null || s.state == State.BUILDING || !level.dimension().equals(s.arena)) {
                continue;
            }
            int y = pos.getY() - s.center.getY();
            if (y < s.meta.minY() || y > s.meta.altura() + 1) {
                continue;
            }
            double dx = pos.getX() - s.center.getX(), dz = pos.getZ() - s.center.getZ();
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > s.meta.raio() + 0.5 && d <= s.meta.raio() + 1.5) {
                return Blocks.BARRIER.defaultBlockState();
            }
        }
        return state;
    }

    public static boolean isArena(ResourceKey<Level> dimension) {
        return dimension.equals(ARENAS) || dimension.equals(ARENAS_NIGHT) || dimension.equals(ARENAS_CAVE);
    }

    // The fight space of the challenge running around a point (center on the floor, ring radius, the y of the barrier
    // ceiling), or null outside every challenge. For the techniques that throw someone up or away (Bills's Shift+C):
    // inside an arena they must stay under the ceiling and inside the ring.
    public record Bounds(BlockPos center, int radius, int ceilingY) {
    }

    public static Bounds bounds(Level level, Vec3 at) {
        if (level.isClientSide() || SESSIONS.isEmpty() || !isArena(level.dimension())) {
            return null;
        }
        for (Session s : SESSIONS.values()) {
            if (s.center == null || s.meta == null || s.state == State.BUILDING || !level.dimension().equals(s.arena)) {
                continue;
            }
            double dx = at.x - (s.center.getX() + 0.5), dz = at.z - (s.center.getZ() + 0.5);
            double y = at.y - s.center.getY();
            double r = s.meta.raio() + 3;
            if (dx * dx + dz * dz <= r * r && y >= -40 && y <= s.meta.altura() + 200) {
                return new Bounds(s.center, s.meta.raio(), s.center.getY() + s.meta.altura() + 1);
            }
        }
        return null;
    }

    // Which arena a position in the arena dimensions belongs to (the client's fog, Fx), or null.
    public static String arenaAt(double x, double z) {
        if (Math.abs(z - KAIOH_Z) <= SPACING / 2.0 && Math.abs(x) <= SPACING / 2.0) {
            return "goku";   // Senhor Kaioh's planet (the Goku arena's build on its own spot)
        }
        int introRow = (int) Math.round((z - INTRO_Z) / SPACING);
        if (introRow >= 0 && introRow < INTRO_ROWS && Math.abs(z - INTRO_Z - introRow * (double) SPACING) <= SPACING / 2.0) {
            int act = (int) Math.round(x / SPACING);
            return act >= 0 && act < INTRO_ACTS.size() && Math.abs(x - act * (double) SPACING) <= SPACING / 2.0 ? INTRO_ACTS.get(act) : null;
        }
        if (Math.abs(z - ROW_Z) > SPACING / 2.0) {
            return null;
        }
        return ChallengeSpec.get().atSlot((int) Math.round(x / SPACING));
    }

    // The fight floor's height: low enough for the tallest scenery, high enough for the deepest (the world is 0-255).
    private static int floorY(ArenaTemplate.Meta meta) {
        int y = Math.max(FLOOR_Y, 2 - meta.minY());
        return Math.min(y, 254 - meta.maxY());
    }

    // The dimension an arena is built in.
    private static ResourceKey<Level> levelOf(MinecraftServer server, ArenaTemplate.Meta meta) {
        ResourceKey<Level> key = meta.fechada() ? ARENAS_CAVE : meta.noite() ? ARENAS_NIGHT : ARENAS;
        return server.getLevel(key) != null ? key : ARENAS;
    }

    // What an arena without a generated file falls back to: the old round arena of its universe's blocks.
    private static ArenaTemplate.Meta discMeta(String id, ChallengeSpec spec) {
        int r = spec.raio();
        return new ArenaTemplate.Meta(id, r, spec.altura(), new int[] {0, 1, -r / 2}, new int[] {0, 1, r / 2}, null, false, -3, 0, id, true, false, null, false, -4, 0);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ChallengeArenas::onServerTick);
        // One small arena read ahead on another thread: the first one costs Java three times as much (it is still learning the
        // reader, pacote/ArenaCod), and some fights read theirs on the server's own thread.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent event) ->
                net.minecraft.Util.backgroundExecutor().execute(() -> ArenaTemplate.get("aizen")));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent event) -> {
            UNFINISHED.forEach(Build::empty);
            UNFINISHED.clear();
        });
        NeoForge.EVENT_BUS.addListener(ChallengeArenas::onDeath);
        NeoForge.EVENT_BUS.addListener(ChallengeArenas::onLogin);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                syncWins(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                syncWins(player);
            }
        });
        NeoForge.EVENT_BUS.addListener(ChallengeArenas::onLogout);
        NeoForge.EVENT_BUS.addListener(ChallengeArenas::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockDropsEvent e) -> {
            if (treasure(e.getLevel(), e.getPos(), e.getState())) {
                e.getDrops().clear();
                e.setDroppedExperience(0);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e) ->
                e.getAffectedBlocks().removeIf(p -> treasure(e.getLevel(), p, e.getLevel().getBlockState(p))));
        Dungeon.register();
        com.starkinhon.battlegroundsmod.intro.Intro.register();
        X1.register();
        Torneio.register();
        Gauntlet.register();
    }

    // Uruk (the Gilgamesh's arena) is built with some 60 thousand blocks of gold, diamond and netherite and comes back whole
    // in every fight: the King's treasure is scenery, mined it gives nothing (a TNT leaves it standing).
    private static final java.util.Set<net.minecraft.world.level.block.Block> TREASURE = java.util.Set.of(Blocks.GOLD_BLOCK, Blocks.RAW_GOLD_BLOCK,
            Blocks.DIAMOND_BLOCK, Blocks.EMERALD_BLOCK, Blocks.NETHERITE_BLOCK, Blocks.LAPIS_BLOCK, Blocks.IRON_BLOCK);

    private static boolean treasure(Level level, BlockPos pos, BlockState state) {
        return TREASURE.contains(state.getBlock()) && isArena(level.dimension()) && "gilgamesh".equals(arenaAt(pos.getX(), pos.getZ()));
    }

    // The client's copy of its own wins (ModPayloads.SyncArenaWins), for the book.
    public static volatile List<String> clientWins = List.of();
    // The client's copy of its records (ModPayloads.SyncArenaRecords): id -> {wins, best on Normal, best on Difícil}.
    public static volatile java.util.Map<String, int[]> clientRecords = java.util.Map.of();
    // The client's copy of the bosses just opened, whose scene the book still owes (ModPayloads.SyncOpenedBosses).
    public static volatile List<String> clientOpened = List.of();

    // Modo Difícil (Stark 2026-11-14: "vai deixar os mobs sempre no mesmo tier que você"): every challenger comes at the
    // tier of the strongest player of the group, if it was weaker than that; Normal is the book as it was. Saved per player
    // (and kept on death); the one who starts the fight decides it for the group.
    private static final String HARD = "souls_desafio_dificil";
    public static volatile boolean clientHard;

    public static boolean hard(ServerPlayer player) {
        return player.getPersistentData().getBoolean(HARD);
    }

    public static void setHard(ServerPlayer player, boolean hard) {
        player.getPersistentData().putBoolean(HARD, hard);
        PacketDistributor.sendToPlayer(player, new ModPayloads.ArenaHard(hard));
    }

    // The challenger's tier in this fight: its own, or in Modo Difícil the strongest player's when that is above it.
    private static int fightTier(Session session, int own) {
        return session.hardTier >= 0 ? Math.min(own, session.hardTier) : own;
    }

    public static List<String> wins(Player player) {
        return player.getData(ModAttachments.ARENA_WINS);
    }

    public static void syncWins(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncArenaWins(List.copyOf(wins(player))));
        PacketDistributor.sendToPlayer(player, new ModPayloads.ArenaHard(hard(player)));
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncArenaRecords(List.copyOf(player.getData(ModAttachments.ARENA_RECORDS))));
        syncOpened(player);
    }

    private static void syncOpened(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncOpenedBosses(List.copyOf(player.getData(ModAttachments.OPENED_BOSSES))));
    }

    // The bosses these new wins opened wait for their scene in the book. Bosses already beaten have nothing to show.
    private static void opened(ServerPlayer player, List<String> before, List<String> wins) {
        if (!Progression.on(player)) {
            return;
        }
        List<String> out = new ArrayList<>(player.getData(ModAttachments.OPENED_BOSSES));
        for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
            for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                String id = challenge.id();
                if (locked(before, id, false) && !locked(wins, id, false) && !wins.contains(id) && !out.contains(id)) {
                    out.add(id);
                }
            }
        }
        player.setData(ModAttachments.OPENED_BOSSES, List.copyOf(out));
    }

    // The book played this boss's scene.
    public static void openedSeen(ServerPlayer player, String id) {
        List<String> list = player.getData(ModAttachments.OPENED_BOSSES);
        if (list.contains(id)) {
            player.setData(ModAttachments.OPENED_BOSSES, list.stream().filter(s -> !s.equals(id)).toList());
        }
    }

    private static Component name(String id) {
        try {
            Power power = Powers.get(BossSpec.get(id).poder());
            if (power != null) {
                return power.name();
            }
        } catch (RuntimeException ignored) {
        }
        return Component.literal(id);
    }

    // A boss of the book (not a SubAlma): its arena opens after some of the universe's SubAlmas are beaten.
    public static boolean isBoss(String id) {
        try {
            return !Powers.isSub(BossSpec.get(id).poder());
        } catch (RuntimeException e) {
            return false;
        }
    }

    // The universes with no SubAlma of their own (Kokushibo, Shigaraki, Joy Boy, Makima, Saitama) were open from the first
    // day: their bosses wait for SUBS_ANY SubAlmas beaten in any universe instead (Stark 2026-12-04: "Derrote 10 Subalmas
    // (Geral) ai desbloquear todos eles").
    public static final int SUBS_ANY = 10;

    private static int ownSubs(ChallengeSpec.Universe universe) {
        int subs = 0;
        for (ChallengeSpec.Challenge challenge : universe.desafios()) {
            if (!isBoss(challenge.id())) {
                subs++;
            }
        }
        return subs;
    }

    // Whether this universe's bosses open by the SubAlmas of every universe (it has none of its own).
    public static boolean opensByAll(ChallengeSpec.Universe universe) {
        return ownSubs(universe) == 0;
    }

    // How many SubAlmas open this universe's bosses.
    public static int subsNeeded(ChallengeSpec.Universe universe) {
        int subs = ownSubs(universe);
        return subs == 0 ? SUBS_ANY : Math.min(ChallengeSpec.get().subAlmasParaChefes(), subs);
    }

    // The SubAlmas beaten that count for this universe's bosses: its own, or every universe's for one with none.
    public static int subsBeaten(List<String> wins, ChallengeSpec.Universe universe) {
        if (opensByAll(universe)) {
            int beaten = 0;
            for (ChallengeSpec.Universe u : ChallengeSpec.get().universos()) {
                if (u != universe) {
                    beaten += subsBeatenOwn(wins, u);
                }
            }
            return beaten;
        }
        return subsBeatenOwn(wins, universe);
    }

    private static int subsBeatenOwn(List<String> wins, ChallengeSpec.Universe universe) {
        int beaten = 0;
        for (ChallengeSpec.Challenge challenge : universe.desafios()) {
            if (!isBoss(challenge.id()) && wins.contains(challenge.id())) {
                beaten++;
            }
        }
        return beaten;
    }

    // Whether this character's arena is still closed for this player (free = progression off or a flat world).
    public static boolean locked(List<String> wins, String id, boolean free) {
        ChallengeSpec.Universe universe = ChallengeSpec.get().universeOf(id);
        return !free && universe != null && isBoss(id) && subsBeaten(wins, universe) < subsNeeded(universe);
    }

    // From the book: go to that character's arena. The player's group (ArenaParty, Stark 2026-11-13: "eu e um amigo
    // fazer uma arena junto") comes along: everyone in it who is online, alive and not in another fight.
    public static void start(ServerPlayer player, String id) {
        start(player, id, false);
    }

    private static void start(ServerPlayer player, String id, boolean livre) {
        if (ArenaTemplate.meta(id) != null && !ArenaTemplate.ready(id)) {
            // read and unzipped on another thread (0.1 to 0.25 s, that stopped the server for everyone); then as if asked now
            MinecraftServer server = player.server;
            java.util.UUID who = player.getUUID();
            java.util.concurrent.CompletableFuture.supplyAsync(() -> ArenaTemplate.get(id), net.minecraft.Util.backgroundExecutor())
                    .whenCompleteAsync((read, error) -> {
                        ServerPlayer now = server.getPlayerList().getPlayer(who);
                        if (now != null) {
                            startNow(now, id, livre);
                        }
                    }, server);
            return;
        }
        startNow(player, id, livre);
    }

    private static void startNow(ServerPlayer player, String id, boolean livre) {
        if (!begin(player, id, livre)) {
            // the book's VS screen waits for the arena: it closes so the reason (action bar) shows
            PacketDistributor.sendToPlayer(player, new ModPayloads.ChallengeStatus(false));
        }
    }

    private static boolean begin(ServerPlayer player, String id, boolean livre) {
        ChallengeSpec spec = ChallengeSpec.get();
        int slot = spec.slot(id);
        ChallengeSpec.Universe universe = spec.universeOf(id);
        ArenaTemplate.Meta meta = ArenaTemplate.meta(id);
        ArenaTemplate template = meta == null ? null : ArenaTemplate.get(id);
        if (template == null) {
            meta = discMeta(id, spec);
        }
        ResourceKey<Level> key = levelOf(player.server, meta);
        ServerLevel arena = player.server.getLevel(key);
        if (slot < 0 || universe == null) {
            return false;
        }
        if (arena == null) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_missing"), false);
            return false;
        }
        if (SESSIONS.containsKey(player.getUUID()) || com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_busy"), true);
            return false;
        }
        if (locked(wins(player), id, !Progression.on(player))) {
            player.displayClientMessage(opensByAll(universe)
                    ? Component.translatable("message.soulsbattlegrounds.arena_locked_all", subsNeeded(universe), subsBeaten(wins(player), universe))
                    : Component.translatable("message.soulsbattlegrounds.arena_locked", subsNeeded(universe), universe.nome()), true);
            return false;
        }
        if (entityType(id) == null) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_no_entity", id), false);
            return false;
        }
        for (Session other : sessions()) {
            if (other.id.equals(id)) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_taken"), true);
                return false;
            }
        }
        List<ServerPlayer> team = new ArrayList<>();
        team.add(player);
        for (ServerPlayer mate : ArenaParty.others(player)) {
            // nor someone busy with something a teleport would break (Stark 2026-12-04, the audit): a Dungeon run (between its
            // fights they are in no fight here), Shenlong's scene (the wish would be lost), the Sala do Tempo's year, or
            // anything else in the arena dimensions with no fight of theirs (the Senhor Kaioh's planet)
            if (SESSIONS.containsKey(mate.getUUID()) || !mate.isAlive() || mate.isSpectator()
                    || com.starkinhon.battlegroundsmod.intro.Intro.active(mate)
                    || Dungeon.inRun(mate) || X1.busy(mate) || com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.calling(mate)
                    || com.starkinhon.battlegroundsmod.world.TimeChamber.in(mate) || isArena(mate.level().dimension())) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_mate_busy", mate.getDisplayName()), false);
                continue;
            }
            team.add(mate);
        }
        Session session = new Session();
        session.id = id;
        session.livre = livre;
        session.meta = meta;
        session.arena = key;
        session.center = new BlockPos(slot * SPACING, template == null ? FLOOR_Y : floorY(meta), ROW_Z);
        if (hard(player)) {
            int best = com.starkinhon.battlegroundsmod.power.Tiers.HUMANO;
            for (ServerPlayer p : team) {
                best = Math.min(best, com.starkinhon.battlegroundsmod.power.Tiers.of(p));
            }
            session.hardTier = best;
        }
        for (ServerPlayer p : team) {
            boolean fromArena = isArena(p.level().dimension());
            session.back.put(p.getUUID(), new Back(fromArena ? Universes.homeLevel(p).dimension() : p.level().dimension(),
                    fromArena ? Universes.homePos(p) : p.position(), p.getYRot()));
            session.members.add(p.getUUID());
            SESSIONS.put(p.getUUID(), session);
            if (p != player) {
                p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_mate_took", player.getDisplayName(), name(id)), false);
            }
        }
        if (template == null) {
            placing++;
            try {
                buildDisc(arena, session.center, spec, universe);
            } finally {
                placing--;
            }
            enter(arena, session, team);
            return true;
        }
        // Put the arena back over the next ticks; the players go in when it is ready (about a second).
        session.state = State.BUILDING;
        session.build = new Build(template, meta, session.center, arena);
        session.buildStart = arena.getGameTime();
        for (ServerPlayer p : team) {
            p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_building", name(id)), true);
        }
        return true;
    }

    // ---- The Dungeon (Dungeon.java drives the run; this only builds the arena, spawns the character and reports the end).

    // Whether some fight already holds this arena.
    static boolean arenaTaken(String arenaId) {
        for (Session other : sessions()) {
            if (other.id.equals(arenaId)) {
                return true;
            }
        }
        return false;
    }

    // Whether the player is in a fight (or its build) right now.
    static boolean inFight(ServerPlayer player) {
        return SESSIONS.containsKey(player.getUUID());
    }

    // One fight of a run for the whole team (the run's players: one, or the party of the challenge book): arena arenaId, the character
    // bossId at EXACTLY bossTier, the countdown in ticks and where each player came from. Nothing of the book's rules applies (no
    // universe lock, no Modo Dificil). The boss's health grows with the team like in any group fight (spawnBoss: x2 with two players).
    static boolean beginDungeon(List<ServerPlayer> team, String arenaId, String bossId, int bossTier, int countdownTicks,
            Map<UUID, Dungeon.Origin> origins) {
        if (team.isEmpty()) {
            return false;
        }
        ServerPlayer lead = team.get(0);
        ChallengeSpec spec = ChallengeSpec.get();
        int slot = spec.slot(arenaId);
        ChallengeSpec.Universe universe = spec.universeOf(arenaId);
        ArenaTemplate.Meta meta = ArenaTemplate.meta(arenaId);
        ArenaTemplate template = meta == null ? null : ArenaTemplate.get(arenaId);
        if (template == null) {
            meta = discMeta(arenaId, spec);
        }
        ResourceKey<Level> key = levelOf(lead.server, meta);
        ServerLevel arena = lead.server.getLevel(key);
        if (slot < 0 || universe == null || arena == null || entityType(bossId) == null || arenaTaken(arenaId)) {
            return false;
        }
        for (ServerPlayer player : team) {
            dungeonStop(player);
        }
        Session session = new Session();
        session.id = arenaId;
        session.dungeon = true;
        session.bossId = bossId;
        session.bossTier = bossTier;
        session.countdown = countdownTicks;
        session.meta = meta;
        session.arena = key;
        session.center = new BlockPos(slot * SPACING, template == null ? FLOOR_Y : floorY(meta), ROW_Z);
        for (ServerPlayer player : team) {
            Dungeon.Origin origin = origins.get(player.getUUID());
            session.back.put(player.getUUID(), new Back(origin.level(), origin.pos(), origin.yaw()));
            session.members.add(player.getUUID());
            SESSIONS.put(player.getUUID(), session);
        }
        if (template == null) {
            placing++;
            try {
                buildDisc(arena, session.center, spec, universe);
            } finally {
                placing--;
            }
            enter(arena, session, team);
            return true;
        }
        session.state = State.BUILDING;
        session.build = new Build(template, meta, session.center, arena);
        session.buildStart = arena.getGameTime();
        for (ServerPlayer player : team) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena.preparando"), true);
        }
        return true;
    }

    // A player of a run who fell while the group fights on: back at the arena's start (the same spot the fight began at).
    static void revive(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        ServerLevel arena = session == null ? null : player.server.getLevel(session.arena);
        if (arena == null) {
            return;
        }
        ArenaTemplate.Meta meta = session.meta;
        BlockPos spot = session.center.offset(meta.jogador()[0], meta.jogador()[1], meta.jogador()[2]);
        double dx = meta.desafiante()[0] - meta.jogador()[0], dz = meta.desafiante()[2] - meta.jogador()[2];
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        player.teleportTo(arena, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, yaw, 0);
        player.fallDistance = 0;
    }

    // Takes the player out of their fight without sending them anywhere: the boss and the arena's leftovers are cleared.
    static void dungeonStop(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session != null) {
            closeIfEmpty(player.server, session);
        }
    }

    // The character died: no stamp, no items, no soul item (SoulBoss drops none in a dungeon). The run takes over.
    private static void dungeonWin(MinecraftServer server, Session session) {
        List<ServerPlayer> players = new ArrayList<>();
        for (UUID id : session.members) {
            ServerPlayer player = SESSIONS.get(id) == session ? server.getPlayerList().getPlayer(id) : null;
            if (player != null) {
                players.add(player);
            }
        }
        for (ServerPlayer player : players) {
            // Killed inside an expansion (Sukuna in his own Santuário, Stark 2026-11-20): everyone is down on the arena's
            // floor before the run moves on, and that expansion can no longer take them anywhere when it ends.
            com.starkinhon.battlegroundsmod.power.powers.DomainSpace.release(player, true);
            // a Jinwoo with that soul to extract stays in this arena until it is his, lost or left (Dungeon.stageWon)
            if (!com.starkinhon.battlegroundsmod.power.powers.jinwoo.Extracao.hold(player)) {
                SESSIONS.remove(player.getUUID());
            }
        }
        session.state = State.DONE;
        closeIfEmpty(server, session);
        if (!players.isEmpty()) {
            Dungeon.stageWon(players);
        }
    }

    // ---- Modo X1 (challenge/X1 runs the fight; this builds the arena and keeps it and everyone in it whole).

    // Builds arena arenaId for the match and tells it when it is ready (X1.Match.arenaReady). False: that arena is in use, or gone.
    static boolean beginX1(X1.Match match, String arenaId, List<ServerPlayer> players) {
        MinecraftServer server = players.get(0).server;
        ChallengeSpec spec = ChallengeSpec.get();
        int slot = spec.slot(arenaId);
        ArenaTemplate.Meta meta = ArenaTemplate.meta(arenaId);
        ArenaTemplate template = meta == null ? null : ArenaTemplate.get(arenaId);
        if (slot < 0 || template == null) {
            return false;
        }
        for (ServerPlayer player : players) {
            dungeonStop(player);        // the arena of their last X1
        }
        ResourceKey<Level> key = levelOf(server, meta);
        ServerLevel arena = server.getLevel(key);
        if (arena == null || arenaTaken(arenaId)) {
            return false;
        }
        Session session = new Session();
        session.id = arenaId;
        session.x1 = match;
        session.meta = meta;
        session.arena = key;
        session.center = new BlockPos(slot * SPACING, floorY(meta), ROW_Z);
        for (ServerPlayer player : players) {
            session.members.add(player.getUUID());
            SESSIONS.put(player.getUUID(), session);
        }
        session.state = State.BUILDING;
        session.build = new Build(template, meta, session.center, arena);
        session.buildStart = arena.getGameTime();
        return true;
    }

    // The players are looking at this arena in the X1's choice: its file is read and its chunks load on other threads, so less
    // is left for after they choose it.
    static void x1Ahead(MinecraftServer server, String arenaId) {
        ArenaTemplate.Meta meta = ArenaTemplate.meta(arenaId);
        int slot = ChallengeSpec.get().slot(arenaId);
        ServerLevel arena = meta == null || slot < 0 || arenaTaken(arenaId) ? null : server.getLevel(levelOf(server, meta));
        if (arena == null) {
            return;
        }
        net.minecraft.Util.backgroundExecutor().execute(() -> ArenaTemplate.get(arenaId));
        var at = new net.minecraft.world.level.ChunkPos(new BlockPos(slot * SPACING, floorY(meta), ROW_Z));
        arena.getChunkSource().addRegionTicket(AHEAD_TICKET, at, Math.min(32, (meta.raio() + 3 >> 4) + 2), at);
    }

    // Whether that arena exists (its generated file is there).
    static boolean x1Arena(String arenaId) {
        return ChallengeSpec.get().slot(arenaId) >= 0 && ArenaTemplate.meta(arenaId) != null;
    }

    private static Session x1Session(X1.Match match) {
        for (Session s : SESSIONS.values()) {
            if (s.x1 == match) {
                return s;
            }
        }
        return null;
    }

    static ServerLevel x1Level(X1.Match match) {
        Session session = x1Session(match);
        return session == null ? null : match.server.getLevel(session.arena);
    }

    // Everyone (the bot too) back on their own spot, facing the other one.
    static void x1Place(X1.Match match) {
        for (int k = 0; k < match.spots; k++) {
            if (match.fighter(k) != null) {
                x1Place(match, k, match.fighter(k));
            }
        }
    }

    // The two teams stand in line, facing each other: whoever is first on the arena's own spot, the mates 5 blocks to its sides.
    private static final int APART = 5;

    static void x1Place(X1.Match match, int spot, net.minecraft.world.entity.LivingEntity fighter) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        if (arena == null || com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(fighter)
                || com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(fighter)) {
            return;         // (what holds them up there brings them back when it ends)
        }
        int side = match.side(spot), place = match.luta != null && side == 1 ? 0 : spot % match.size;
        int[] a = side == 0 ? session.meta.jogador() : session.meta.desafiante();
        int[] b = side == 0 ? session.meta.desafiante() : session.meta.jogador();
        float yaw = (float) (Mth.atan2(b[2] - a[2], b[0] - a[0]) * Mth.RAD_TO_DEG) - 90f;
        double far = Math.max(1, Math.hypot(b[0] - a[0], b[2] - a[2])), off = place == 0 ? 0 : (place % 2 == 1 ? APART : -APART) * ((place + 1) / 2);
        BlockPos at = safeSpot(arena, session, session.center.offset(a[0] + (int) Math.round((b[2] - a[2]) / far * off), a[1],
                a[2] - (int) Math.round((b[0] - a[0]) / far * off)));
        if (fighter instanceof ServerPlayer player) {
            player.teleportTo(arena, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
            player.hurtMarked = true;
        } else {
            fighter.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
            fighter.setYHeadRot(yaw);
            fighter.setYBodyRot(yaw);
        }
        fighter.setDeltaMovement(Vec3.ZERO);
        fighter.fallDistance = 0;
    }

    // The bot of this match: the soul's own character, on the second spot.
    static net.minecraft.world.entity.LivingEntity x1Bot(X1.Match match, int spot, String soul) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        EntityType<?> type = entityType(soul);
        if (arena == null || type == null) {
            return null;
        }
        Entity boss = type.spawn(arena, safeSpot(arena, session, spawnPos(session)), MobSpawnType.EVENT);
        if (!(boss instanceof net.minecraft.world.entity.LivingEntity living)) {
            return null;
        }
        if (boss instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        x1Place(match, spot, living);
        return living;
    }

    // Everything the last round left lying about (shots, items, shadows, the bot) goes, and the arena starts going back to how it was.
    static void x1Clean(X1.Match match) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        if (arena == null) {
            return;
        }
        int r = session.meta.raio() + 8;
        for (Entity entity : arena.getEntities((Entity) null, x1Box(session), e -> !(e instanceof Player))) {
            entity.discard();
        }
        session.boss = null;
        com.starkinhon.battlegroundsmod.power.powers.shigaraki.Decay.forget(arena, session.center, r + X1_AROUND);
        session.regenReady = 0;
        startRegen(arena, session, "fim do round do X1");
    }

    // Something solid changed since the arena started going back (a late blast, sand that fell before its floor was there): it
    // needs another x1Clean. Water running again is only the arena alive.
    static boolean x1Dirty(X1.Match match) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        if (arena == null) {
            return false;
        }
        for (var e : session.changed.long2ObjectEntrySet()) {
            BlockState was = e.getValue().state(), now = arena.getBlockState(BlockPos.of(e.getLongKey()));
            if (was.blocksMotion() != now.blocksMotion()) {
                return true;
            }
        }
        return !arena.getEntitiesOfClass(net.minecraft.world.entity.item.FallingBlockEntity.class, x1Box(session)).isEmpty();
    }

    private static AABB x1Box(Session session) {
        int r = session.meta.raio() + X1_AROUND;
        return new AABB(session.center).inflate(r, 0, r).expandTowards(0, session.meta.altura() + 64, 0).expandTowards(0, -256, 0);
    }

    // What fights for this match: its two fighters, and whatever of theirs is in the arena (shadows, clones, summons, the old bot).
    static boolean x1Owns(X1.Match match, Entity owner) {
        for (int k = 0; k < match.spots; k++) {
            if (owner == match.fighter(k)) {
                return true;
            }
        }
        Session session = x1Session(match);
        return session != null && !(owner instanceof Player) && near(session, owner);
    }

    private static final int X1_AROUND = 96;

    private static boolean near(Session session, Entity e) {
        double r = session.meta.raio() + X1_AROUND, dx = e.getX() - session.center.getX(), dz = e.getZ() - session.center.getZ();
        return e.level().dimension().equals(session.arena) && dx * dx + dz * dz < r * r;
    }

    // The code running now is of an X1 with the arena's destruction off (BlockRules). With no known owner, any such X1 in this
    // dimension counts: better a hole less in the arena beside it than one in this.
    public static boolean x1Whole(Level level) {
        if (SESSIONS.isEmpty() || level.isClientSide() || !isArena(level.dimension())) {
            return false;
        }
        Entity owner = com.starkinhon.battlegroundsmod.combat.Tasks.owner();
        for (Session s : SESSIONS.values()) {
            if (s.x1 != null && !s.x1.breaks && level.dimension().equals(s.arena) && (owner == null || near(s, owner))) {
                return true;
            }
        }
        return false;
    }

    // The ground under both spots and under the bot stays loaded and running, wherever the players are: with the build's own
    // ticket gone and the player's chunks still coming, the bot was unloaded as soon as it came in.
    static void x1Keep(X1.Match match) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        if (arena == null) {
            return;
        }
        for (int side = 0; side < 2; side++) {
            preload(arena, x1Spot(session, side));
        }
        for (net.minecraft.world.entity.LivingEntity body : match.bodies) {
            if (body != null && body.level() == arena) {
                preload(arena, body.position());
            }
        }
    }

    // Whether whoever is put on the two spots would be running there.
    static boolean x1Alive(X1.Match match) {
        Session session = x1Session(match);
        ServerLevel arena = session == null ? null : match.server.getLevel(session.arena);
        return arena != null && arena.isPositionEntityTicking(BlockPos.containing(x1Spot(session, 0)))
                && arena.isPositionEntityTicking(BlockPos.containing(x1Spot(session, 1)));
    }

    // The middle of the arena, at its floor.
    static Vec3 x1Center(X1.Match match) {
        Session session = x1Session(match);
        return session == null ? null : Vec3.atBottomCenterOf(session.center);
    }

    static int x1Radius(X1.Match match) {
        Session session = x1Session(match);
        return session == null ? 0 : session.meta.raio();
    }

    static Vec3 x1Spot(X1.Match match, int side) {
        Session session = x1Session(match);
        return session == null ? null : x1Spot(session, side);
    }

    private static Vec3 x1Spot(Session session, int side) {
        int[] a = side == 0 ? session.meta.jogador() : session.meta.desafiante();
        return Vec3.atCenterOf(session.center.offset(a[0], a[1], a[2]));
    }

    static boolean x1Mending(X1.Match match) {
        Session session = x1Session(match);
        return session != null && session.regen != null;
    }

    private static void x1Tick(ServerLevel arena, Session session, List<ServerPlayer> players) {
        if (session.x1.fighting()) {
            checkBreach(arena, session);
        }
        stepRegen(arena, session, players);
        for (ServerPlayer player : players) {
            catchFall(player, arena, session);
            keepUnderCeiling(player, arena, session);
        }
        for (net.minecraft.world.entity.LivingEntity body : session.x1.bodies) {
            if (body != null && body.level() == arena && body.isAlive()) {
                keepInside(body, session);
            }
        }
    }

    // The starting spot of a player in this fight (in an X1 the second one has the challenger's).
    private static int[] spotOf(Session session, ServerPlayer player) {
        return session.x1 != null && session.x1.sideOf(player) == 1 ? session.meta.desafiante() : session.meta.jogador();
    }

    // The chunks round a place somebody is about to be taken to, asked for ahead (loadHome's ticket), and whether they are in.
    static void preload(ServerLevel level, Vec3 pos) {
        var at = new net.minecraft.world.level.ChunkPos(BlockPos.containing(pos));
        level.getChunkSource().addRegionTicket(HOME_TICKET, at, HOME_RADIUS, at);
    }

    static boolean preloaded(ServerLevel level, Vec3 pos) {
        var at = new net.minecraft.world.level.ChunkPos(BlockPos.containing(pos));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getChunkSource().getChunkNow(at.x + dx, at.z + dz) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    // Every fight once, though each of its players maps to it.
    private static List<Session> sessions() {
        List<Session> list = new ArrayList<>();
        for (Session s : SESSIONS.values()) {
            if (!list.contains(s)) {
                list.add(s);
            }
        }
        return list;
    }

    // Taken to an arena and not fighting yet: its map goes to them as fast as it can (ArenaChunksMixin).
    public static boolean arriving(ServerPlayer player) {
        Session s = SESSIONS.get(player.getUUID());
        return s != null && (s.state == State.COUNTDOWN || s.state == State.X1 && s.x1.phase == X1.LOAD);
    }

    private static boolean anyoneIn(Session session) {
        return SESSIONS.containsValue(session);
    }

    // The arena is ready: the players come in at their side, facing the challenger's, and the countdown starts. The
    // first stands on the arena's spot, the others two blocks to each side of it.
    private static void enter(ServerLevel arena, Session session, List<ServerPlayer> players) {
        ArenaTemplate.Meta meta = session.meta;
        int r = meta.raio();
        AABB box = new AABB(session.center).inflate(r + 3, 0, r + 3).expandTowards(0, meta.altura() + 4, 0).expandTowards(0, -16, 0);
        for (Entity entity : arena.getEntities((Entity) null, box, e -> !(e instanceof Player))) {
            entity.discard();
        }
        BlockPos c = session.center;
        double dx = meta.desafiante()[0] - meta.jogador()[0], dz = meta.desafiante()[2] - meta.jogador()[2];
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        double len = Math.max(1e-3, Math.sqrt(dx * dx + dz * dz));
        double sideX = -dz / len, sideZ = dx / len;
        session.fightAt = arena.getGameTime() + session.countdown;
        session.state = State.COUNTDOWN;
        ChallengeSpec.Universe universe = ChallengeSpec.get().universeOf(session.dungeon ? session.bossId : session.id);
        int color = universe == null ? 0xFFFFFF : universe.color();
        BlockPos spot = c.offset(meta.jogador()[0], meta.jogador()[1], meta.jogador()[2]);
        for (int i = 0; i < players.size(); i++) {
            ServerPlayer player = players.get(i);
            // still caught in an expansion of the last fight: out of it, or its end would throw them back to that arena
            com.starkinhon.battlegroundsmod.power.powers.DomainSpace.release(player, false);
            int step = (i + 1) / 2 * 2 * (i % 2 == 1 ? 1 : -1);          // 0, +2, -2, +4
            BlockPos at = BlockPos.containing(spot.getX() + 0.5 + sideX * step, spot.getY(), spot.getZ() + 0.5 + sideZ * step);
            if (step != 0 && !standable(arena, at)) {
                at = spot;
            }
            // an Izanami still running in the last arena must not pull the player back out of this one
            com.starkinhon.battlegroundsmod.power.powers.uchiha.Izanami.release(player);
            player.teleportTo(arena, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
            player.fallDistance = 0;
            // the book's VS screen held on while the arena loaded: now it flashes and opens on the arena
            PacketDistributor.sendToPlayer(player, new ModPayloads.ChallengeStatus(true));
            if (session.livre) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_livre"), false);
                continue;
            }
            title(player, Component.translatable("message.soulsbattlegrounds.arena_title", name(session.dungeon ? session.bossId : session.id))
                    .withStyle(s -> s.withColor(color).withBold(true)), Component.translatable("message.soulsbattlegrounds.arena_ready"));
        }
        Fx.sound(arena, Vec3.atCenterOf(session.center), SoundEvents.END_PORTAL_SPAWN, 0.6f, 1.4f);
        if (session.dungeon) {
            // on the first arena of a run: Normal or Caos (the countdown waits for the answer, see COUNTDOWN)
            Dungeon.arrived(players);
        }
    }

    private static boolean standable(ServerLevel level, BlockPos at) {
        return level.getBlockState(at).getCollisionShape(level, at).isEmpty()
                && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()
                && !level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty();
    }

    // From the book's "back" button or the end of a fight: home again. The others of the group stay.
    public static void leave(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null && com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
            return;     // the introduction's arenas have no session: its end (or /soul intro pular) takes the player home
        }
        if (session == null) {
            if (isArena(player.level().dimension())) {
                Vec3 home = Universes.homePos(player);
                player.teleportTo(Universes.homeLevel(player), home.x, home.y, home.z, player.getYRot(), 0);
            }
            return;
        }
        if (session.x1 != null) {
            X1.quit(player);
            return;
        }
        if (session.state == State.FIGHT) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_no_escape"), true);
            return;
        }
        // the soul is still coming out of the body (SoulCeremony, about 6 s): leaving now lost it
        if (session.state == State.DONE && player.serverLevel().getGameTime() < session.wonAt + SOUL_WAIT) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_wait_soul"), true);
            return;
        }
        if (session.dungeon) {
            return;     // a run's arena is left only through the run (Dungeon.quit, the last life, the end)
        }
        SESSIONS.remove(player.getUUID());
        sendBack(player, session);
        closeIfEmpty(player.server, session);
    }

    private static ServerLevel backLevel(MinecraftServer server, Back back) {
        ServerLevel level = back == null ? null : server.getLevel(back.level());
        return level == null ? server.overworld() : level;
    }

    private static Vec3 backPos(MinecraftServer server, Back back) {
        return back == null ? Vec3.atBottomCenterOf(server.overworld().getSharedSpawnPos()) : back.pos();
    }

    // Starts loading the place this player goes home to (off the server thread).
    private static void loadHome(ServerPlayer player, Session session) {
        Back back = session.back.get(player.getUUID());
        var at = new net.minecraft.world.level.ChunkPos(BlockPos.containing(backPos(player.server, back)));
        backLevel(player.server, back).getChunkSource().addRegionTicket(HOME_TICKET, at, HOME_RADIUS, at);
    }

    // While a fight runs, each one's home stays loaded (the chunk they stand on and the ones round it, with nothing running
    // there): whoever leaves, drops out or ends a Dungeon run goes back in that same tick, and a home still on the disk held the
    // whole server, and everyone else's fight, for seconds (Stark 2026-12-30, LAN).
    static final int KEEP_HOME_TICKS = 600;

    static void keepHome(ServerLevel level, Vec3 pos) {
        var at = new net.minecraft.world.level.ChunkPos(BlockPos.containing(pos));
        level.getChunkSource().addRegionTicket(HOME_TICKET, at, 1, at);
    }

    private static boolean homeLoaded(ServerPlayer player, Session session) {
        Back back = session.back.get(player.getUUID());
        ServerLevel level = backLevel(player.server, back);
        var at = new net.minecraft.world.level.ChunkPos(BlockPos.containing(backPos(player.server, back)));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getChunkSource().getChunkNow(at.x + dx, at.z + dz) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    // Home, with a copy of every soul lying in the arena: each player of the group takes the prize home.
    private static void sendBack(ServerPlayer player, Session session) {
        // an expansion still open in the arena must not pull the player back into it from home
        com.starkinhon.battlegroundsmod.power.powers.DomainSpace.release(player, false);
        Back back = session.back.get(player.getUUID());
        ServerLevel level = backLevel(player.server, back);
        Vec3 pos = backPos(player.server, back);
        float yaw = back == null ? player.getYRot() : back.yaw();
        List<ItemStack> souls = souls(player.server, session, false);
        com.starkinhon.battlegroundsmod.power.powers.uchiha.Izanami.release(player);
        player.teleportTo(level, pos.x, pos.y, pos.z, yaw, 0);
        paySouls(player, session, souls);
    }

    // How long after the win the soul's ceremony may still be running (SoulCeremony.Timing.FULL ends at 120).
    private static final int SOUL_WAIT = 125;

    // The soul this challenge's boss gives, or empty.
    private static ItemStack winSoul(String id) {
        try {
            var soul = ModItems.SOULS.get(BossSpec.get(id).poder());
            return soul == null ? ItemStack.EMPTY : new ItemStack(soul.get());
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    // A player picked up a soul crystal in the arena of their fight: that is their copy.
    public static void pickedSoul(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session != null && session.state == State.DONE) {
            session.paid.add(player.getUUID());
        }
    }

    private static void paySouls(ServerPlayer player, Session session, List<ItemStack> souls) {
        if (souls.isEmpty() || !session.paid.add(player.getUUID())) {
            return;
        }
        for (ItemStack soul : souls) {
            ItemStack copy = soul.copy();
            if (!player.getInventory().add(copy)) {
                player.drop(copy, false);
            }
        }
    }

    // The soul crystals of this win (copies): every one seen lying in the arena since the win, also the ones picked up
    // since; take = also remove the ones still lying there.
    private static List<ItemStack> souls(MinecraftServer server, Session session, boolean take) {
        collectPrize(server, session, take);
        List<ItemStack> souls = new ArrayList<>();
        for (ItemStack soul : session.prize.values()) {
            souls.add(soul.copy());
        }
        return souls;
    }

    // Notes the soul crystals lying in the fight's space (the whole ring: the Gojo's is 88 blocks, the old 80-block box
    // missed a soul by the wall).
    private static void collectPrize(MinecraftServer server, Session session, boolean take) {
        ServerLevel arena = session.arena == null ? null : server.getLevel(session.arena);
        if (arena == null || session.center == null || session.meta == null) {
            return;
        }
        int r = session.meta.raio() + 8;
        AABB box = new AABB(session.center).inflate(r, 0, r).expandTowards(0, session.meta.altura() + 64, 0).expandTowards(0, -64, 0);
        for (net.minecraft.world.entity.item.ItemEntity item : arena.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box,
                e -> e.getItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.SoulItem)) {
            // only the boss's soul: a crystal a player threw down is not a prize to copy for the group
            if (session.state == State.DONE && item.getOwner() == null) {
                session.prize.putIfAbsent(item.getUUID(), item.getItem().copy());
            }
            if (take) {
                item.discard();
            }
        }
    }

    // The last player of the fight is gone: a partner who fell before the win gets the soul at home, then the arena
    // is cleared for the next fight.
    private static void closeIfEmpty(MinecraftServer server, Session session) {
        if (anyoneIn(session)) {
            return;
        }
        List<ItemStack> souls = souls(server, session, true);
        if (session.state == State.DONE) {
            for (UUID id : session.members) {
                ServerPlayer member = server.getPlayerList().getPlayer(id);
                if (member != null) {
                    paySouls(member, session, souls);
                }
            }
        }
        removeBoss(server, session);
    }

    private static void removeBoss(MinecraftServer server, Session session) {
        if (session.build != null) {
            session.build.release();             // left while the arena was still being put back
            session.build = null;
        }
        ServerLevel arena = session.arena == null ? null : server.getLevel(session.arena);
        if (arena != null && session.boss != null) {
            Entity boss = arena.getEntity(session.boss);
            if (boss != null && boss.isAlive()) {
                boss.discard();
            }
        }
    }

    private static EntityType<?> entityType(String id) {
        ResourceLocation key = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, id);
        return BuiltInRegistries.ENTITY_TYPE.containsKey(key) ? BuiltInRegistries.ENTITY_TYPE.get(key) : null;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        ArenaParty.tick(event.getServer());
        finishLeft();
        finishHeld(event.getServer());
        if (SESSIONS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        for (Session session : sessions()) {
            ServerLevel arena = server.getLevel(session.arena);
            List<ServerPlayer> players = new ArrayList<>();
            for (UUID id : session.members) {
                if (SESSIONS.get(id) != session) {
                    continue;
                }
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null || arena == null || (session.state != State.BUILDING && player.level() != arena)) {
                    SESSIONS.remove(id);
                    continue;
                }
                players.add(player);
            }
            if (players.isEmpty()) {
                closeIfEmpty(server, session);
                continue;
            }
            long now = arena.getGameTime();
            if (session.x1 == null && (server.getTickCount() - session.homeKept >= KEEP_HOME_TICKS || session.homeKept == 0)) {
                session.homeKept = server.getTickCount();
                for (ServerPlayer player : players) {
                    Back back = session.back.get(player.getUUID());
                    keepHome(backLevel(server, back), backPos(server, back));
                }
            }
            if (session.state == State.X1) {
                x1Tick(arena, session, players);
                continue;
            }
            switch (session.state) {
                case BUILDING -> {
                    long t0 = System.nanoTime();
                    boolean ready = session.build.step(players.size() == server.getPlayerList().getPlayerCount() ? ALONE_NANOS : BUILD_NANOS);
                    if (!ready && session.x1 == null && (now - session.buildStart) % 20 == 19) {
                        for (ServerPlayer player : players) {
                            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_building_pct", name(session.id),
                                    session.build.percent()), true);
                        }
                    }
                    session.buildNanos += System.nanoTime() - t0;
                    if (ready) {
                        // For the tests on Stark's PC: how long the arena took and how much server time it ate.
                        BattlegroundsMod.LOGGER.info("[arena] {} pronta em {} ticks ({} esperando {} chunks), {} ms de servidor ({} blocos)",
                                session.id, now - session.buildStart + 1, session.build.chunkWaitTicks, session.build.chunkCount,
                                session.buildNanos / 1_000_000, session.build.t.blocks);
                        session.build.releaseLater(server.getTickCount());
                        session.build = null;
                        if (session.x1 != null) {
                            session.state = State.X1;
                            session.x1.arenaReady();
                        } else {
                            enter(arena, session, players);
                        }
                    }
                }
                case COUNTDOWN -> {
                    if (session.dungeon && Dungeon.waitingMode(players)) {
                        // a player of the run is still picking Normal or Caos: the countdown stands still
                        session.fightAt++;
                        for (ServerPlayer player : players) {
                            catchFall(player, arena, session);
                            if (now % 20 == 0) {
                                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena.esperando_modo"), true);
                            }
                        }
                        break;
                    }
                    if (session.livre) {
                        stepRegen(arena, session, players);
                        for (ServerPlayer player : players) {
                            catchFall(player, arena, session);
                            keepUnderCeiling(player, arena, session);
                        }
                        break;
                    }
                    long left = session.fightAt - now;
                    stepRegen(arena, session, players);
                    for (ServerPlayer player : players) {
                        catchFall(player, arena, session);
                        if (left > 0 && left % 20 == 0 && (left <= 60 || session.dungeon)) {
                            title(player, Component.literal(String.valueOf(left / 20)).withStyle(s -> s.withColor(0xF2C94C).withBold(true)), Component.empty());
                            Fx.sound(arena, player.position(), SoundEvents.NOTE_BLOCK_HAT.value(), 1f, 0.8f);
                        }
                    }
                    if (left <= 0) {
                        spawnBoss(arena, session, players);
                    }
                }
                case FIGHT -> {
                    checkBreach(arena, session);
                    stepRegen(arena, session, players);
                    for (ServerPlayer player : players) {
                        catchFall(player, arena, session);
                        keepUnderCeiling(player, arena, session);
                    }
                    Entity boss = session.boss == null ? null : arena.getEntity(session.boss);
                    if (boss == null && !session.bossDied) {
                        // Gone without dying (never award a free win if the boss wasn't actually killed).
                        if (session.respawns < 10) {
                            session.respawns++;
                            spawnBoss(arena, session, players);
                        } else {
                            // It keeps vanishing: the fight ends with no win instead of standing still forever.
                            for (ServerPlayer player : players) {
                                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena.sumiu"), false);
                            }
                            abandon(server, session, players);
                        }
                    } else if (session.bossDied || !boss.isAlive()) {
                        win(server, session, now);
                    } else {
                        keepInside(boss, session);
                        if (now % 20 == 0 && boss instanceof Mob mob && !players.contains(mob.getTarget())) {
                            mob.setTarget(nearest(boss, players));
                        }
                    }
                }
                case X1 -> {
                    // x1Tick, above
                }
                case DONE -> {
                    // a Jinwoo still has the soul of who fell to extract: nobody is taken away before that
                    boolean waits = false;
                    for (ServerPlayer player : players) {
                        waits |= com.starkinhon.battlegroundsmod.power.powers.jinwoo.Extracao.waiting(player);
                    }
                    if (waits) {
                        stepRegen(arena, session, players);
                        for (ServerPlayer player : players) {
                            catchFall(player, arena, session);
                            keepUnderCeiling(player, arena, session);
                            if (!session.dungeon && now % 600 == 0) {
                                loadHome(player, session);
                            }
                        }
                        session.doneAt = Math.max(session.doneAt, now + EXTRACTED);
                    }
                    if (session.dungeon) {
                        break;      // the run takes them on (Dungeon.onServerTick)
                    }
                    if (now % 5 == 0) {
                        collectPrize(server, session, false);
                    }
                    if (now >= session.doneAt && (now >= session.doneAt + HOME_WAIT
                            || players.stream().allMatch(player -> homeLoaded(player, session)))) {
                        for (ServerPlayer player : players) {
                            SESSIONS.remove(player.getUUID());
                            sendBack(player, session);
                        }
                        closeIfEmpty(server, session);
                    }
                }
            }
        }
    }

    // (someone up in the sky for the Esfera's cutscene only if nobody else is left)
    private static ServerPlayer nearest(Entity from, List<ServerPlayer> players) {
        ServerPlayer best = players.get(0);
        for (ServerPlayer player : players) {
            boolean away = com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(player);
            boolean bestAway = com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(best);
            if (away != bestAway ? bestAway : player.distanceToSqr(from) < best.distanceToSqr(from)) {
                best = player;
            }
        }
        return best;
    }

    // Thrown out of the ring (Stark 2026-11-10: the Shikamaru's shadow walked the Kakashi out of it, and the fight and
    // the soul were lost): back in, at the far side from the player's start.
    private static void keepInside(Entity boss, Session session) {
        // Up in the space of an expansion (Gojo's Vazio Infinito, Sukuna's Santuário): that space is above the build height,
        // so this check threw the challenger back down into the arena while the player stayed up there alone (or, when it
        // was the challenger's own expansion, brought it back out of it). It is the expansion that brings it back when it ends.
        if (boss instanceof net.minecraft.world.entity.LivingEntity living
                && com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(living)) {
            return;
        }
        // Up in the sky for Bills' Esfera da Destruição Planetária (taken there on purpose, held, brought back down at
        // its end): pulling it back into the ring would fight that hold every tick.
        if (com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(boss)) {
            return;
        }
        ArenaTemplate.Meta meta = session.meta;
        int radius = meta.raio();
        double dx = boss.getX() - (session.center.getX() + 0.5);
        double dz = boss.getZ() - (session.center.getZ() + 0.5);
        double y = boss.getY() - session.center.getY();
        boolean fell = boss.level() instanceof ServerLevel arena && fell(arena, session, boss);
        boolean out = dx * dx + dz * dz > (radius - 1.0) * (radius - 1.0) || y > meta.altura() + 20 || fell;
        if (out) {
            if (fell) {
                fellRegen((ServerLevel) boss.level(), session, "desafiante caiu");
            }
            BlockPos at = boss.level() instanceof ServerLevel level ? safeSpot(level, session, spawnPos(session)) : spawnPos(session);
            boss.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            boss.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            boss.fallDistance = 0;
            return;
        }
        // Over the barrier ceiling (Stark 2026-12-02, Dungeon Caos in the metro platform, whose ceiling is only 8 blocks up:
        // Vegeta's Galick Impact put him above the target after the uppercut, through the ceiling, and he was left standing
        // on the invisible barrier up there for good). The same as keepUnderCeiling does for the players: back down on the
        // ground under where it was. Not while a technique holds it (a move carries it on purpose; it is checked again the
        // tick it is let go).
        if (y > meta.altura() + 1.5 && !com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(boss)
                && boss.level() instanceof ServerLevel level) {
            int ceiling = session.center.getY() + meta.altura() + 1;
            double cx = session.center.getX() + 0.5, cz = session.center.getZ() + 0.5;
            double d = Math.sqrt(dx * dx + dz * dz);
            double keep = radius - 3.0;
            double k = d > keep && d > 1e-3 ? keep / d : 1;
            double x = cx + dx * k, z = cz + dz * k;
            Vec3 from = new Vec3(x, ceiling - 1.0, z);
            var hit = level.clip(new net.minecraft.world.level.ClipContext(from, from.subtract(0, meta.altura() + 40, 0),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, boss));
            Vec3 to;
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS && hit.getLocation().y < ceiling - 2) {
                to = hit.getLocation();
            } else {
                BlockPos at = safeSpot(level, session, spawnPos(session));
                to = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            }
            BattlegroundsMod.LOGGER.warn("[arena] {}: desafiante acima do teto em {} {} {} (teto {}), volta em {} {} {}", session.id,
                    (int) boss.getX(), (int) boss.getY(), (int) boss.getZ(), ceiling, (int) to.x, (int) to.y, (int) to.z);
            boss.teleportTo(to.x, to.y, to.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.fallDistance = 0;
        }
    }

    // Stark 2026-11-13: with a friend in the arena the challenger has twice the life (three times with three...).
    private static final ResourceLocation GROUP_HEALTH = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arena_group_health");

    // A fight that cannot go on (the character could not be spawned, or kept vanishing): no win, everyone goes back. A Dungeon run
    // gives the real character back (Dungeon.fightBroken), or its players would be left in the world as the run's character.
    private static void abandon(MinecraftServer server, Session session, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            SESSIONS.remove(player.getUUID());
            if (!session.dungeon) {
                sendBack(player, session);
            }
        }
        closeIfEmpty(server, session);
        if (session.dungeon && !players.isEmpty()) {
            Dungeon.fightBroken(players);
        }
    }

    private static void spawnBoss(ServerLevel arena, Session session, List<ServerPlayer> players) {
        EntityType<?> type = entityType(session.dungeon ? session.bossId : session.id);
        Entity boss = type == null ? null : type.spawn(arena, spawnPos(session), MobSpawnType.EVENT);
        if (boss == null) {
            abandon(arena.getServer(), session, players);
            return;
        }
        ServerPlayer first = players.get(0);
        if (boss instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.lookAt(first, 360, 360);
            mob.setTarget(nearest(boss, players));
        }
        int n = players.size();
        if (n > 1 && boss instanceof net.minecraft.world.entity.LivingEntity living) {
            var health = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (health != null) {
                health.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(GROUP_HEALTH, n - 1,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                living.setHealth(living.getMaxHealth());
            }
        }
        if (!session.dungeon && boss instanceof SoulBoss soul) {
            soul.challengeFight();
        }
        if (session.hardTier >= 0 && boss instanceof SoulBoss soul) {
            soul.arenaTier(session.hardTier);
        }
        if (session.dungeon && boss instanceof SoulBoss soul) {
            soul.dungeonTier(session.bossTier);
        }
        session.boss = boss.getUUID();
        session.state = State.FIGHT;
        Component sub = n > 1 ? Component.translatable("message.soulsbattlegrounds.arena_group_health", n, n) : Component.empty();
        for (ServerPlayer player : players) {
            title(player, Component.translatable("message.soulsbattlegrounds.arena_fight").withStyle(s -> s.withColor(0xFF4A3A).withBold(true)), sub);
            Fx.sound(arena, player.position(), SoundEvents.RAID_HORN.value(), 0.7f, 1.2f);
        }
    }

    // Fell through the scenery into the void under it (Stark's PC test 2026-11-13: the Todo forest and the Infinity
    // Castle, right after arriving): back to the player's spawn, no fall damage. Logged to find the hole.
    private static void catchFall(ServerPlayer player, ServerLevel arena, Session session) {
        if (player.isSpectator() || !fell(arena, session, player)) {
            return;
        }
        fellRegen(arena, session, "jogador caiu");
        int[] j = spotOf(session, player);
        BlockPos want = session.center.offset(j[0], j[1], j[2]);
        BlockPos spawn = safeSpot(arena, session, want);
        BattlegroundsMod.LOGGER.warn("[arena] {}: jogador caiu em {} {} {} (spawn {}, chão do spawn: {}, volta em {})", session.id,
                (int) player.getX(), (int) player.getY(), (int) player.getZ(), want.toShortString(),
                arena.getBlockState(want.below()), spawn.toShortString());
        player.teleportTo(arena, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.fallDistance = 0;
    }

    // Out of the arena by its bottom: nothing under them any more, or down where the arena's ground is not (Meta.queda).
    private static boolean fell(ServerLevel arena, Session session, Entity who) {
        double y = who.getY() - session.center.getY();
        return y < -16 && (y < session.meta.queda() || !groundUnder(arena, session, who));
    }

    // Whether there is still ground under someone this deep: the bottom of a crater, not the void. The floor is 32 deep and
    // the Pain's and the Barba Negra's holes go past 16, which put the whole arena back in the middle of their fights.
    private static boolean groundUnder(ServerLevel arena, Session session, Entity who) {
        int bottom = session.center.getY() + session.meta.minY();
        BlockPos.MutableBlockPos pos = who.blockPosition().mutable();
        for (int y = pos.getY(); y >= bottom; y--) {
            pos.setY(y);
            if (!arena.getBlockState(pos).getCollisionShape(arena, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // Where someone who fell (a player, the friend, the challenger) is put back: the spot asked for while it still has
    // ground; else the nearest spot inside the ring that has; else the spot itself on a 3 x 3 barrier tile put under it.
    // Never back over the same hole (Stark 2026-11-20: fell, came back, fell again, in a loop).
    private static BlockPos safeSpot(ServerLevel level, Session session, BlockPos want) {
        if (standable(level, want)) {
            return want;
        }
        int ring = session.meta.raio() - 2;
        for (int r = 1; r <= 10; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    double cx = want.getX() + dx - session.center.getX(), cz = want.getZ() + dz - session.center.getZ();
                    if (cx * cx + cz * cz > (double) ring * ring) {
                        continue;
                    }
                    for (int dy = 3; dy >= -3; dy--) {
                        BlockPos p = want.offset(dx, dy, dz);
                        if (standable(level, p)) {
                            return p;
                        }
                    }
                }
            }
        }
        placing++;
        try {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos under = want.offset(dx, -1, dz);
                    if (level.getBlockState(under).getCollisionShape(level, under).isEmpty()) {
                        level.setBlock(under, Blocks.BARRIER.defaultBlockState(), FLAGS);
                    }
                }
            }
        } finally {
            placing--;
        }
        return want;
    }

    private static BlockPos spawnPos(Session session) {
        int[] d = session.meta.desafiante();
        return session.center.offset(d[0], d[1], d[2]);
    }

    // Stark 2026-11-20: Bills's Shift+C dropped the player on top of the barrier ceiling, stuck up there outside the fight.
    // Whatever puts a player on (or over) the ceiling or out past the invisible wall, they come back down inside: on the
    // ground under where they were (pulled into the ring), else on their spot. Not while a technique holds them
    // (a cutscene moves them on purpose) nor up in an expansion's space (it brings them back when it ends).
    private static void keepUnderCeiling(ServerPlayer player, ServerLevel arena, Session session) {
        if (player.isSpectator() || com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(player)
                || com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(player) || com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.away(player)) {
            return;
        }
        int radius = session.meta.raio();
        int ceiling = session.center.getY() + session.meta.altura() + 1;
        double cx = session.center.getX() + 0.5, cz = session.center.getZ() + 0.5;
        double dx = player.getX() - cx, dz = player.getZ() - cz;
        double d = Math.sqrt(dx * dx + dz * dz);
        boolean over = player.getY() > ceiling + 0.5;
        boolean outside = d > radius + 1.5;
        if (!over && !outside) {
            return;
        }
        double keep = radius - 3.0;
        double k = d > keep && d > 1e-3 ? keep / d : 1;
        double x = cx + dx * k, z = cz + dz * k;
        Vec3 from = new Vec3(x, ceiling - 1.0, z);
        var hit = arena.clip(new net.minecraft.world.level.ClipContext(from, from.subtract(0, session.meta.altura() + 40, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        Vec3 to;
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS && hit.getLocation().y < ceiling - 2) {
            to = hit.getLocation();
        } else {
            int[] j = spotOf(session, player);
            BlockPos spawn = session.center.offset(j[0], j[1], j[2]);
            to = new Vec3(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
        }
        BattlegroundsMod.LOGGER.warn("[arena] {}: jogador fora da arena em {} {} {} (teto {}, raio {}), volta em {} {} {}", session.id,
                (int) player.getX(), (int) player.getY(), (int) player.getZ(), ceiling, radius, (int) to.x, (int) to.y, (int) to.z);
        player.teleportTo(arena, to.x, to.y, to.z, player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.fallDistance = 0;
    }

    // The win counts for everyone who came in, also a partner who fell before the end (if still online): the stamp in
    // the book, the items the first time, the Poder of their own tier.
    private static void win(MinecraftServer server, Session session, long now) {
        if (session.dungeon) {
            dungeonWin(server, session);
            return;
        }
        session.state = State.DONE;
        session.doneAt = now + RETURN_DELAY;
        session.wonAt = now;
        for (UUID id : session.members) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) {
                continue;
            }
            loadHome(player, session);
            if (SESSIONS.get(id) == session) {
                com.starkinhon.battlegroundsmod.power.powers.jinwoo.Extracao.hold(player);
            }
            List<String> wins = new ArrayList<>(wins(player));
            boolean first = !wins.contains(session.id);
            record(player, session.id, (int) Math.max(1, (now - session.fightAt) / 20), session.hardTier >= 0);
            if (first) {
                List<String> before = List.copyOf(wins);
                wins.add(session.id);
                opened(player, before, wins);
                player.setData(ModAttachments.ARENA_WINS, List.copyOf(wins));
                syncWins(player);
                giveItems(player, ChallengeSpec.get().challenge(session.id));
                com.starkinhon.battlegroundsmod.movement.Movement.teleportProgress(player, wins.size() - 1, wins.size());
            }
            arenaPoder(player, session, first);
            title(player, Component.translatable("message.soulsbattlegrounds.arena_won").withStyle(s -> s.withColor(0xD8352A).withBold(true)), name(session.id).copy());
            player.displayClientMessage(Component.translatable(first ? "message.soulsbattlegrounds.arena_unlocked" : "message.soulsbattlegrounds.arena_again",
                    name(session.id), RETURN_DELAY / 20), false);
            Fx.sound(player.serverLevel(), player.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        }
    }

    // ---------- Senhor Kaioh's planet (universe/KaiohPlanet) ----------

    private static Build planetBuild;
    private static boolean planetReady;

    public static void resetStatics() {
        if (planetBuild != null) {
            planetBuild.release();
            planetBuild = null;
        }
        LEFT.clear();
        HELD.clear();
        planetReady = false;
    }

    // Where the planet's fight floor centre is (the arena's own spots are offsets from it).
    public static BlockPos kaiohPlanet() {
        ArenaTemplate.Meta meta = ArenaTemplate.meta("goku");
        return new BlockPos(0, meta == null ? FLOOR_Y : floorY(meta), KAIOH_Z);
    }

    // Puts the planet up (once per server run, which also mends what was broken there) a bit each call; true when ready.
    public static boolean buildKaiohPlanet(net.minecraft.server.MinecraftServer server) {
        if (planetReady) {
            return true;
        }
        ServerLevel arena = server.getLevel(ARENAS);
        ArenaTemplate.Meta meta = ArenaTemplate.meta("goku");
        ArenaTemplate template = meta == null ? null : ArenaTemplate.get("goku");
        if (arena == null || template == null) {
            return false;
        }
        if (planetBuild == null) {
            planetBuild = new Build(template, meta, kaiohPlanet(), arena);
        }
        if (planetBuild.step(BUILD_NANOS)) {
            planetBuild.release();
            planetBuild = null;
            planetReady = true;
        }
        return planetReady;
    }

    public static int kaiohPlanetPercent() {
        return planetReady ? 100 : planetBuild == null ? 0 : planetBuild.percent();
    }

    // The planet's spots: the player's arrival and the challenger's spot (Senhor Kaioh stands there).
    public static BlockPos kaiohSpot(boolean kaioh) {
        ArenaTemplate.Meta meta = ArenaTemplate.meta("goku");
        int[] d = meta == null ? new int[] {0, 1, 0} : kaioh ? meta.desafiante() : meta.jogador();
        return kaiohPlanet().offset(d[0], d[1], d[2]);
    }

    // One more win against this challenger and, when it was faster, the new best time of the mode it was fought in (the
    // book's medals are for the Difícil: on Normal a strong player ends the weak ones in a second).
    private static void record(ServerPlayer player, String id, int seconds, boolean hard) {
        List<String> out = new ArrayList<>();
        boolean found = false;
        for (String entry : player.getData(ModAttachments.ARENA_RECORDS)) {
            String[] p = entry.split(":");
            if (p.length >= 3 && p[0].equals(id)) {
                int[] best = {Integer.parseInt(p[2]), p.length > 3 ? Integer.parseInt(p[3]) : 0};
                int m = hard ? 1 : 0;
                best[m] = best[m] <= 0 ? seconds : Math.min(best[m], seconds);
                out.add(id + ":" + (Integer.parseInt(p[1]) + 1) + ":" + best[0] + ":" + best[1]);
                found = true;
            } else {
                out.add(entry);
            }
        }
        if (!found) {
            out.add(id + ":1:" + (hard ? 0 : seconds) + ":" + (hard ? seconds : 0));
        }
        player.setData(ModAttachments.ARENA_RECORDS, List.copyOf(out));
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncArenaRecords(List.copyOf(out)));
    }

    // Poder for beating a challenge (Stark 2026-11-10: "os bosses dos desafios darem poder quando você vencer"). The kill
    // in the arena pays nothing by itself (Progression skips the arenas), this does: the first win a good part of the
    // player's tier (a whole tier for a book boss like Freeza), a rematch a little, nothing once 3+ tiers above it.
    private static void arenaPoder(ServerPlayer player, Session session, boolean first) {
        if (!Progression.on(player)) {
            return;
        }
        String id = session.id;
        int tier = com.starkinhon.battlegroundsmod.power.Tiers.of(player);
        int bossTier = tier;
        try {
            Integer t = BossSpec.get(id).tier();
            bossTier = t == null ? tier : t;
        } catch (RuntimeException ignored) {
        }
        // Modo Difícil: the challenger was at the group's tier, and pays like one of that tier
        bossTier = fightTier(session, bossTier);
        var spec = com.starkinhon.battlegroundsmod.skill.ProgressionSpec.get();
        double worth = Progression.value(bossTier) * spec.multSubAlma();
        double gain;
        if (first) {
            gain = isBoss(id) ? Progression.cost(tier) : Math.max(Progression.cost(tier) * 0.5, worth);
        } else {
            gain = bossTier - tier >= spec.abaixoZera() ? 0 : worth * 0.3;
        }
        // Stark, 2026-11-20: too much Poder (start of Cidade, beat Piccolo, already Continental). Every challenge pays
        // ARENA_POWER_MULT of the above, and never more than one tier's cost of the player's tier: the costs double each
        // tier, so one win climbs one tier at most. The soul's Sincronia still gets the full amount (Stark: "a sincronia
        // vc pode deixar como tava").
        Progression.add(player, Math.min(gain * ARENA_POWER_MULT, Progression.cost(tier)), gain);
    }

    // The share of the Poder above that a challenge really pays (Stark asked 30 to 40% less).
    private static final double ARENA_POWER_MULT = 0.65;

    // The challenge's items, the first time it is beaten.
    private static void giveItems(ServerPlayer player, ChallengeSpec.Challenge challenge) {
        if (challenge == null || challenge.itens() == null) {
            return;
        }
        for (String entry : challenge.itens()) {
            String[] parts = entry.trim().split("\\s+");
            ResourceLocation key = ResourceLocation.tryParse(parts[0]);
            if (key == null || !BuiltInRegistries.ITEM.containsKey(key)) {
                BattlegroundsMod.LOGGER.warn("Desafio {}: item desconhecido {}", challenge.id(), entry);
                continue;
            }
            int count = 1;
            if (parts.length > 1) {
                try {
                    count = Math.max(1, Integer.parseInt(parts[1]));
                } catch (NumberFormatException ignored) {
                }
            }
            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(key), count);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }


    // Dying in the arena: alone, the fight ends and the player respawns at home as usual. In a group the others fight
    // on; the fallen one still gets the win if they finish it.
    private static void onDeath(LivingDeathEvent event) {
        for (Session session : sessions()) {
            if (event.getEntity().getUUID().equals(session.boss)) {
                session.bossDied = true;
            }
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            Session session = SESSIONS.remove(player.getUUID());
            if (session == null) {
                return;
            }
            if (anyoneIn(session) && session.state != State.DONE) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_down_self"), false);
                for (UUID id : session.members) {
                    ServerPlayer mate = SESSIONS.get(id) == session ? player.server.getPlayerList().getPlayer(id) : null;
                    if (mate != null) {
                        mate.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_mate_down", player.getDisplayName()), true);
                    }
                }
                return;
            }
            if (session.state != State.DONE) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.arena_lost", name(session.id)), false);
            }
            closeIfEmpty(player.server, session);
        }
    }

    // A player who logs in inside the arenas without a fight (the server stopped mid-fight) goes back home.
    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncWins(player);
            ArenaParty.sync(player);
            // a player who left in the middle of the introduction goes back by its own backup (intro/Intro.onLogin)
            if (isArena(player.level().dimension()) && !SESSIONS.containsKey(player.getUUID())
                    && !player.getData(com.starkinhon.battlegroundsmod.ModAttachments.INTRO_BACKUP).active()
                    // (nor one who left in the middle of an X1: X1.onLogin)
                    && !player.getData(com.starkinhon.battlegroundsmod.ModAttachments.X1_BACKUP).active()) {
                leave(player);
            }
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ArenaParty.leaveGroup(player, false);
            Session session = SESSIONS.remove(player.getUUID());
            if (session != null && session.x1 != null) {
                closeIfEmpty(player.server, session);       // X1.onLogout ends the fight, X1.onLogin takes them home
                return;
            }
            if (session != null) {
                // left the game in the seconds between the win and the soul coming out of the body (Stark 2026-12-04, the
                // second audit: the Voltar button waits for it, leaving the game lost it): the soul straight to the inventory
                boolean soulOwed = !session.dungeon && session.state == State.DONE
                        && player.serverLevel().getGameTime() < session.wonAt + SOUL_WAIT
                        && !session.paid.contains(player.getUUID()) && souls(player.server, session, false).isEmpty();
                sendBack(player, session);
                if (soulOwed) {
                    ItemStack soul = winSoul(session.id);
                    if (!soul.isEmpty() && session.paid.add(player.getUUID()) && !player.getInventory().add(soul)) {
                        player.drop(soul, false);
                    }
                }
                closeIfEmpty(player.server, session);
            }
        }
    }

    // Challenge characters only spawn in their own universe's world: rarely (chanceRara) until the nearest player has
    // beaten them in their arena, normally after. Outside the universes (the overworld) they don't spawn at all.
    private static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        if (!(event.getEntity() instanceof SoulBoss boss)) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        ChallengeSpec spec = ChallengeSpec.get();
        // A universe's common enemies (Saibaman...) only in that universe.
        ChallengeSpec.Universe mobUniverse = spec.universeOfMob(boss.bossId());
        BlockPos at = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        String here = com.starkinhon.battlegroundsmod.universe.UniverseBiomes.universeAt(level, at);
        if (mobUniverse != null) {
            if (Progression.on(level.getServer()) && !mobUniverse.id().equals(here)) {
                event.setSpawnCancelled(true);
            }
            return;
        }
        ChallengeSpec.Universe universe = spec.universeOf(boss.bossId());
        if (universe == null || !Progression.on(level.getServer())) {
            return;
        }
        Player nearest = level.getNearestPlayer(event.getX(), event.getY(), event.getZ(), 128, false);
        // /gamerule soulsSpawnTodasAlmas: in the normal world nobody is held back by the tier or by not being beaten yet
        if (level.dimension() == Level.OVERWORLD && nearest != null
                && com.starkinhon.battlegroundsmod.universe.RoamingSouls.allSouls(level)) {
            return;
        }
        if (level.dimension() == Level.OVERWORLD) {
            // The universes are biomes of the normal world now (Stark 2026-11-11): the characters roam the whole world,
            // rare, and nobody more than two tiers above the nearest player (a Tier 10 meets up to Tier 8), so the
            // world grows with them.
            Integer bossTier = null;
            try {
                bossTier = BossSpec.get(boss.bossId()).tier();
            } catch (RuntimeException ignored) {
            }
            int playerTier = nearest instanceof ServerPlayer sp ? com.starkinhon.battlegroundsmod.power.Tiers.of(sp)
                    : com.starkinhon.battlegroundsmod.power.Tiers.HUMANO;
            if (nearest == null || (bossTier != null && bossTier < playerTier - 2)) {
                event.setSpawnCancelled(true);
                return;
            }
        } else if (!universe.id().equals(here)) {
            event.setSpawnCancelled(true);
            return;
        }
        boolean beaten = nearest != null && wins(nearest).contains(boss.bossId());
        if (!beaten && level.getRandom().nextDouble() >= spec.chanceRara()) {
            event.setSpawnCancelled(true);
        }
    }

    // Puts one generated arena back, a slice per tick (step): 1. every block the generator made (only where the world
    // differs, so after the first time it is mostly checking); 2. the fight circle and a little past it cleaned of what
    // the last fight left (holes filled above, blocks that were not there removed); 3. invisible walls round the circle
    // and a ceiling at its height, only where the scenery leaves air; then the water and lava spill over their steps
    // (FluidEdges); 4. the arena's own biome (sky, fog, grass).
    // ---- The playable introduction (intro/Intro): an arena's build put somewhere else, over the ticks, like a fight's.

    // Where an introduction row's act stands (its fight floor in the middle), and in which of the two arena dimensions.
    public static BlockPos introCenter(int row, int act) {
        ArenaTemplate.Meta meta = ArenaTemplate.meta(INTRO_ACTS.get(act));
        return new BlockPos(act * SPACING, meta == null ? FLOOR_Y : floorY(meta), INTRO_Z + row * SPACING);
    }

    public static ResourceKey<Level> introLevel(net.minecraft.server.MinecraftServer server, int act) {
        ArenaTemplate.Meta meta = ArenaTemplate.meta(INTRO_ACTS.get(act));
        return meta == null ? ARENAS : levelOf(server, meta);
    }

    public static final class Placer {
        private final Build build;

        private Placer(Build build) {
            this.build = build;
        }

        // true when the arena is ready (then the chunk ticket is let go: the player keeps its chunks loaded)
        public boolean step() {
            boolean ready = build.step(BUILD_NANOS);
            if (ready) {
                build.release();
            }
            return ready;
        }

        public int percent() {
            return build.percent();
        }

        public void cancel() {
            build.release();
        }
    }

    // null when the arena has no saved build
    public static Placer place(String id, ServerLevel level, BlockPos center) {
        ArenaTemplate.Meta meta = ArenaTemplate.meta(id);
        ArenaTemplate template = meta == null ? null : ArenaTemplate.get(id);
        return template == null ? null : new Placer(new Build(template, meta, center, level));
    }

    // The builds people left halfway, finished one at a time (see Build.release).
    private static final List<Build> LEFT = new ArrayList<>();
    // The builds with chunks being filled for the first time: the game closing now saves them empty (see Build.empty).
    private static final java.util.Set<Build> UNFINISHED = new java.util.HashSet<>();

    // The ready builds whose chunks are still held (Build.releaseLater).
    private static final List<Build> HELD = new ArrayList<>();
    private static final int HOLD_TICKS = 200;

    private static void finishHeld(MinecraftServer server) {
        if (!HELD.isEmpty()) {
            HELD.removeIf(b -> {
                boolean over = server.getTickCount() >= b.releaseAt;
                if (over) {
                    b.release();
                }
                return over;
            });
        }
    }

    private static void finishLeft() {
        if (!LEFT.isEmpty() && LEFT.get(0).step(BUILD_NANOS)) {
            LEFT.remove(0).release();
        }
    }

    private static final class Build {
        private final ArenaTemplate t;
        private final ArenaTemplate.Meta m;
        private final BlockPos c;
        private final ServerLevel level;
        private final int half;
        private final int[] index;
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        private int phase;
        private int cursor;
        private int minCx, maxCx, minCz, maxCz;
        private final List<net.minecraft.world.level.chunk.ChunkAccess> changed = new ArrayList<>();
        private final net.minecraft.world.level.ChunkPos ticketAt;
        private final net.minecraft.world.level.levelgen.structure.BoundingBox fluidBox;
        private final int ticketRadius;
        private boolean ticketed;
        private int releaseAt;
        // the water and lava sources placed, for their spill over the steps (phase 3, FluidEdges)
        private final it.unimi.dsi.fastutil.longs.LongArrayList fluids = new it.unimi.dsi.fastutil.longs.LongArrayList();
        private final BlockPos.MutableBlockPos edgePos = new BlockPos.MutableBlockPos();
        int chunkWaitTicks;
        int chunkCount;
        // The chunks that were still empty (the first time in this arena): their blocks go straight into the chunk, with no
        // light or neighbour work for each one, and heightmaps, block entities and light are worked out once at the end.
        // One by one, the 3 to 5 million blocks of an arena left the light thread with 10 s of work, and the server stood
        // still for all of it as soon as the player went in (Stark's PC, 2026-12-30).
        private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<net.minecraft.world.level.chunk.LevelChunk> fresh =
                new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        private final it.unimi.dsi.fastutil.longs.LongArrayList blockEntities = new it.unimi.dsi.fastutil.longs.LongArrayList();
        private net.minecraft.world.level.chunk.LevelChunk freshAt;
        private long freshKey = Long.MIN_VALUE;
        private java.util.concurrent.CompletableFuture<?> light;
        private int lightStage;
        private int lightWait;
        // The light is waited for this long at most (ticks); past it the players go in anyway.
        private static final int LIGHT_WAIT = 600;

        Build(ArenaTemplate t, ArenaTemplate.Meta m, BlockPos c, ServerLevel level) {
            this.t = t;
            this.m = m;
            this.c = c;
            this.level = level;
            this.half = m.raio() + 3;
            this.index = t.index(half);
            int x0 = 0, x1 = 0, z0 = 0, z1 = 0;
            for (int i = 0; i < t.columns; i++) {
                x0 = Math.min(x0, t.colX[i]);
                x1 = Math.max(x1, t.colX[i]);
                z0 = Math.min(z0, t.colZ[i]);
                z1 = Math.max(z1, t.colZ[i]);
            }
            minCx = (c.getX() + x0) >> 4;
            maxCx = (c.getX() + x1) >> 4;
            minCz = (c.getZ() + z0) >> 4;
            maxCz = (c.getZ() + z1) >> 4;
            // one block wider than the scenery: a fluid's spill (FluidEdges) can land just past the last column
            fluidBox = new net.minecraft.world.level.levelgen.structure.BoundingBox(c.getX() + x0 - 1, c.getY() + m.minY() - 1,
                    c.getZ() + z0 - 1, c.getX() + x1 + 1, c.getY() + m.maxY() + 1, c.getZ() + z1 + 1);
            ticketAt = new net.minecraft.world.level.ChunkPos(c);
            ticketRadius = Math.min(32, Math.max(Math.max(ticketAt.x - minCx, maxCx - ticketAt.x), Math.max(ticketAt.z - minCz, maxCz - ticketAt.z)) + 1);
            phase = -1;
        }

        int percent() {
            int w = maxCx - minCx + 1;
            int chunks = w * (maxCz - minCz + 1);
            return switch (phase) {
                case -1 -> cursor * 40 / Math.max(1, chunks);
                case 0 -> 40 + cursor * 50 / Math.max(1, t.columns);
                default -> 95;
            };
        }

        // Stark's PC test 2026-11-13: after 28 arenas in a row the Makima's chunks never loaded and the game then spun
        // forever in "Saving worlds" (a chunk holder kept a generation claim). What the first missing chunk is doing.
        private void logStuck(int cx, int cz, int missing) {
            String info;
            try {
                java.lang.reflect.Method m = net.minecraft.server.level.ChunkMap.class.getDeclaredMethod("getUpdatingChunkIfPresent", long.class);
                m.setAccessible(true);
                Object h = m.invoke(level.getChunkSource().chunkMap, net.minecraft.world.level.ChunkPos.asLong(cx, cz));
                if (h instanceof net.minecraft.server.level.ChunkHolder holder) {
                    info = "status " + holder.getLatestStatus() + ", nível " + holder.getTicketLevel() + ", geração " + holder.getGenerationRefCount()
                            + ", pendentes " + level.getChunkSource().getPendingTasksCount();
                } else {
                    info = "sem holder";
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                info = "? (" + e + ")";
            }
            BattlegroundsMod.LOGGER.warn("[arena] {} esperando chunks há {} ticks: faltam {}, primeiro {} {}: {}", t.id, chunkWaitTicks, missing, cx, cz, info);
        }

        // The game is closing in the middle of the first build: its chunks are saved empty, so the next time starts clean.
        private void empty() {
            var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
            for (net.minecraft.world.level.chunk.LevelChunk chunk : fresh.values()) {
                chunk.clearAllBlockEntities();
                java.util.Arrays.setAll(chunk.getSections(), i -> new net.minecraft.world.level.chunk.LevelChunkSection(biomes));
                chunk.setLightCorrect(false);
                chunk.setUnsaved(true);
            }
        }

        // The arena is ready: its chunks stay a few seconds more. Let go in the tick the players come in, all but the ones right
        // round them were unloaded, saved and read back from the disk while the fight began.
        void releaseLater(int tick) {
            releaseAt = tick + HOLD_TICKS;
            HELD.add(this);
        }

        void release() {
            if (phase >= 0 && phase < 6 && !fresh.isEmpty()) {
                // left before it was ready: it is finished with nobody there, or it would stay half built and badly lit
                LEFT.add(this);
                return;
            }
            if (ticketed) {
                level.getChunkSource().removeRegionTicket(ARENA_TICKET, ticketAt, ticketRadius, ticketAt);
                ticketed = false;
            }
        }

        private int put(int x, int y, int z, BlockState state) {
            if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
                return 0;
            }
            pos.set(x, y, z);
            long key = net.minecraft.world.level.ChunkPos.asLong(x >> 4, z >> 4);
            if (key != freshKey) {
                freshKey = key;
                freshAt = fresh.get(key);
            }
            if (freshAt != null) {
                net.minecraft.world.level.chunk.LevelChunkSection section = freshAt.getSection(freshAt.getSectionIndex(y));
                if (!(state.isAir() && section.hasOnlyAir()) && section.getBlockState(x & 15, y & 15, z & 15) != state) {
                    section.setBlockState(x & 15, y & 15, z & 15, state, false);
                    if (state.hasBlockEntity()) {
                        blockEntities.add(pos.asLong());
                    }
                }
            } else if (level.getBlockState(pos) != state) {
                level.setBlock(pos, state, FLAGS);
            }
            if (phase == 0 && state.getFluidState().isSource()) {
                fluids.add(pos.asLong());
            }
            return 1;
        }

        // The top of column col when its highest block is lava, else Integer.MIN_VALUE.
        private int lavaTop(int col) {
            int last = t.runStart[col + 1] - 1;
            if (last < t.runStart[col]) {
                return Integer.MIN_VALUE;
            }
            int best = last;
            for (int r = t.runStart[col]; r <= last; r++) {
                if (t.runY[r] + t.runLen[r] > t.runY[best] + t.runLen[best]) {
                    best = r;
                }
            }
            BlockState state = t.palette[t.runBlock[best]];
            return state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA) ? t.runY[best] + t.runLen[best] - 1 : Integer.MIN_VALUE;
        }

        // The ground beside a lava pit: the highest top of the nearest columns that are not lava (rings of 1 to 6 blocks).
        private int groundAround(int dx, int dz) {
            for (int k = 1; k <= 6; k++) {
                int best = Integer.MIN_VALUE;
                for (int ox = -k; ox <= k; ox++) {
                    for (int oz = -k; oz <= k; oz++) {
                        if (Math.max(Math.abs(ox), Math.abs(oz)) != k) {
                            continue;
                        }
                        int col = column(dx + ox, dz + oz);
                        if (col < 0 || lavaTop(col) != Integer.MIN_VALUE || t.runStart[col] >= t.runStart[col + 1]) {
                            continue;
                        }
                        int top = Integer.MIN_VALUE;
                        for (int r = t.runStart[col]; r < t.runStart[col + 1]; r++) {
                            top = Math.max(top, t.runY[r] + t.runLen[r] - 1);
                        }
                        best = Math.max(best, top);
                    }
                }
                if (best != Integer.MIN_VALUE) {
                    return best;
                }
            }
            return Integer.MIN_VALUE;
        }

        private int column(int dx, int dz) {
            if (dx < -half || dz < -half || dx > half || dz > half) {
                return -1;
            }
            return index[(dx + half) * (half * 2 + 1) + dz + half];
        }

        // Returns true when the arena is ready. Works until maxNanos of this tick are spent.
        // Placing water or lava always schedules a fluid tick (LiquidBlock.onPlace ignores the update flags), so the
        // rivers flowed off their edges and the waterfalls drained away as soon as the arena was built (Stark's PC,
        // 2026-11-13). The ticks the placing scheduled are dropped at the end of every step: the water stays exactly as
        // the generator made it until a fight disturbs it.
        boolean step(long maxNanos) {
            if (phase < 0 && LEFT.stream().anyMatch(b -> b.level == level && b.minCx <= maxCx && b.maxCx >= minCx && b.minCz <= maxCz && b.maxCz >= minCz)) {
                return false;       // the same place is still being finished after someone left it
            }
            placing++;
            try {
                boolean ready = stepInner(maxNanos);
                if (phase >= 0) {
                    level.getFluidTicks().clearArea(fluidBox);
                }
                return ready;
            } finally {
                placing--;
            }
        }

        private boolean stepInner(long maxNanos) {
            long deadline = System.nanoTime() + maxNanos;
            int ops = 0;
            int side = half * 2 + 1;
            while (true) {
                if (ops >= 2048) {
                    ops = 0;
                    if (System.nanoTime() > deadline) {
                        return false;
                    }
                }
                switch (phase) {
                    case -1 -> {
                        // 0. every chunk of the arena loaded (generated off the main thread) before touching a block
                        if (!ticketed) {
                            // the same arena again while its last ticket is still held: that one goes first (they are the same to the game)
                            HELD.removeIf(b -> {
                                boolean same = b.level == level && b.ticketAt.equals(ticketAt);
                                if (same) {
                                    b.release();
                                }
                                return same;
                            });
                            level.getChunkSource().addRegionTicket(ARENA_TICKET, ticketAt, ticketRadius, ticketAt);
                            ticketed = true;
                        }
                        int w = maxCx - minCx + 1;
                        int total = w * (maxCz - minCz + 1);
                        while (cursor < total && level.getChunkSource().getChunkNow(minCx + cursor % w, minCz + cursor / w) != null) {
                            cursor++;
                        }
                        if (cursor < total) {
                            chunkWaitTicks++;
                            if (chunkWaitTicks % 200 == 0) {
                                logStuck(minCx + cursor % w, minCz + cursor / w, total - cursor);
                            }
                            return false;            // still loading: try again next tick
                        }
                        chunkCount = total;
                        findFresh();
                        UNFINISHED.add(this);
                        phase = 0;
                        cursor = 0;
                    }
                    case 0 -> {
                        if (cursor >= t.columns) {
                            phase = 1;
                            cursor = 0;
                            continue;
                        }
                        int x = c.getX() + t.colX[cursor];
                        int z = c.getZ() + t.colZ[cursor];
                        for (int r = t.runStart[cursor]; r < t.runStart[cursor + 1]; r++) {
                            BlockState state = t.palette[t.runBlock[r]];
                            for (int y = t.runY[r], end = t.runY[r] + t.runLen[r]; y < end; y++) {
                                ops += put(x, c.getY() + y, z, state);
                            }
                        }
                        cursor++;
                    }
                    case 1, 2 -> {
                        if (cursor >= side * side) {
                            phase++;
                            cursor = 0;
                            continue;
                        }
                        int dx = cursor / side - half;
                        int dz = cursor % side - half;
                        cursor++;
                        double d = Math.sqrt(dx * dx + dz * dz);
                        int col = column(dx, dz);
                        int low = col >= 0 ? t.lowest(col) : -8;
                        if (!m.parede()) {
                            // the Torneio do Poder: its solid inside comes with the chunks (TorneioGenerator), not from
                            // the arena file, so only what is over its rock is cleared
                            low = Math.max(low, -8);
                        }
                        int top = m.altura() + 1;
                        if (phase == 1) {
                            if (d > half) {
                                continue;
                            }
                            BlockState air = Blocks.AIR.defaultBlockState();
                            for (int y = low; y <= top; y++) {
                                if (col < 0 || !t.solid(col, y)) {
                                    ops += put(c.getX() + dx, c.getY() + y, c.getZ() + dz, air);
                                }
                            }
                        } else if (m.parede()) {
                            BlockState barrier = Blocks.BARRIER.defaultBlockState();
                            boolean ring = d > m.raio() + 0.5 && d <= m.raio() + 1.5;
                            if (ring) {
                                for (int y = low; y <= top; y++) {
                                    if (col < 0 || !t.solid(col, y)) {
                                        ops += put(c.getX() + dx, c.getY() + y, c.getZ() + dz, barrier);
                                    }
                                }
                            } else if (d <= m.raio() + 0.5 && (col < 0 || !t.solid(col, top))) {
                                ops += put(c.getX() + dx, c.getY() + top, c.getZ() + dz, barrier);
                            }
                            if (d <= m.raio() + 0.5 && col >= 0) {
                                // a lava pit inside the fight (Namek explodindo): an invisible floor over it at the height of
                                // the ground around, so nobody falls in and the lava still shows (Stark 2026-11-20)
                                int lava = lavaTop(col);
                                if (lava != Integer.MIN_VALUE) {
                                    int ground = groundAround(dx, dz);
                                    for (int y = lava + 1; y <= ground; y++) {
                                        if (!t.solid(col, y)) {
                                            ops += put(c.getX() + dx, c.getY() + y, c.getZ() + dz, barrier);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    case 3 -> {
                        // the rivers and lava paths spill over their steps (one stream, not a row of puddles). After the
                        // clearing, so its air is the real air; still no tick, so nothing floods.
                        if (cursor >= fluids.size()) {
                            phase = 4;
                            cursor = 0;
                            continue;
                        }
                        long p = fluids.getLong(cursor++);
                        ops += 1 + com.starkinhon.battlegroundsmod.world.FluidEdges.edge(level, edgePos, BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), FLAGS);
                    }
                    case 4 -> {
                        int w = maxCx - minCx + 1;
                        int total = w * (maxCz - minCz + 1);
                        if (cursor >= total) {
                            for (int i = 0; i < blockEntities.size(); i++) {
                                BlockPos at = BlockPos.of(blockEntities.getLong(i));
                                level.getChunkAt(at).getBlockEntity(at, net.minecraft.world.level.chunk.LevelChunk.EntityCreationType.IMMEDIATE);
                            }
                            if (!changed.isEmpty()) {
                                level.getChunkSource().chunkMap.resendBiomesForChunks(changed);
                            }
                            phase = 5;
                            cursor = 0;
                            continue;
                        }
                        finish(fresh.get(net.minecraft.world.level.ChunkPos.asLong(minCx + cursor % w, minCz + cursor / w)));
                        biome(minCx + cursor % w, minCz + cursor / w);
                        cursor++;
                        ops += 1500;
                    }
                    case 5 -> {
                        // nobody goes in before the light is done: the server would stand still waiting for it
                        if (!lit() && ++lightWait < LIGHT_WAIT) {
                            return false;
                        }
                        // saved with the finished light: a copy saved halfway would come back without the light of its neighbours
                        fresh.values().forEach(chunk -> chunk.setUnsaved(true));
                        fresh.clear();
                        UNFINISHED.remove(this);
                        phase = 6;
                        return true;
                    }
                    default -> {
                        return true;
                    }
                }
            }
        }

        private void findFresh() {
            for (int cx = minCx; cx <= maxCx; cx++) {
                for (int cz = minCz; cz <= maxCz; cz++) {
                    net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunk(cx, cz);
                    boolean empty = chunk.getBlockEntities().isEmpty() && level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false).isEmpty();
                    for (net.minecraft.world.level.chunk.LevelChunkSection section : chunk.getSections()) {
                        empty &= section.hasOnlyAir();
                    }
                    if (empty) {
                        // The game may save it at any moment while it is being built. With the light marked as not done
                        // (lightChunk marks it done), a chunk saved halfway is lit again when it loads instead of staying dark.
                        chunk.setLightCorrect(false);
                        fresh.put(chunk.getPos().toLong(), chunk);
                    }
                }
            }
        }

        // What placing block by block would have kept up to date.
        private void finish(net.minecraft.world.level.chunk.LevelChunk chunk) {
            if (chunk == null) {
                return;
            }
            net.minecraft.world.level.levelgen.Heightmap.primeHeightmaps(chunk, net.minecraft.world.level.chunk.status.ChunkStatus.FULL.heightmapsAfter());
            chunk.initializeLightSources();
            chunk.setUnsaved(true);
        }

        // The light of the fresh chunks, worked out once for each, in the order the game lights a new chunk: every one with
        // its light off, every one told which sections have blocks, then the light let in. True when there is no light work
        // left in the arena.
        private boolean lit() {
            if (light != null && !light.isDone()) {
                return false;
            }
            net.minecraft.server.level.ThreadedLevelLightEngine engine = level.getChunkSource().getLightEngine();
            List<java.util.concurrent.CompletableFuture<?>> work = new ArrayList<>();
            switch (lightStage++) {
                case 0 -> {
                    for (net.minecraft.world.level.chunk.LevelChunk chunk : fresh.values()) {
                        net.minecraft.world.level.ChunkPos at = chunk.getPos();
                        for (int y = level.getMinSection(); y < level.getMaxSection(); y++) {
                            engine.updateSectionStatus(net.minecraft.core.SectionPos.of(at, y), true);
                        }
                        engine.setLightEnabled(at, false);
                        work.add(engine.waitForPendingTasks(at.x, at.z));
                    }
                }
                case 1 -> fresh.values().forEach(chunk -> work.add(engine.initializeLight(chunk, false)));
                case 2 -> fresh.values().forEach(chunk -> work.add(engine.lightChunk(chunk, false)));
                case 3 -> {
                    for (int cx = minCx; cx <= maxCx; cx++) {
                        for (int cz = minCz; cz <= maxCz; cz++) {
                            work.add(engine.waitForPendingTasks(cx, cz));
                        }
                    }
                }
                default -> {
                    // someone who came close meanwhile got the chunk before it was ready
                    for (net.minecraft.world.level.chunk.LevelChunk chunk : fresh.values()) {
                        for (ServerPlayer near : level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false)) {
                            near.connection.chunkSender.markChunkPendingToSend(chunk);
                        }
                    }
                    return true;
                }
            }
            light = java.util.concurrent.CompletableFuture.allOf(work.toArray(new java.util.concurrent.CompletableFuture[0]));
            return false;
        }

        private void biome(int cx, int cz) {
            ResourceKey<net.minecraft.world.level.biome.Biome> key = ResourceKey.create(Registries.BIOME,
                    ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arena_" + m.id()));
            var holder = level.registryAccess().registryOrThrow(Registries.BIOME).getHolder(key);
            if (holder.isEmpty()) {
                return;
            }
            net.minecraft.world.level.chunk.ChunkAccess chunk = level.getChunk(cx, cz);
            int qy = net.minecraft.core.QuartPos.fromBlock(c.getY());
            if (chunk.getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(cx << 4), qy, net.minecraft.core.QuartPos.fromBlock(cz << 4)).is(key)) {
                return;
            }
            var biome = holder.get();
            chunk.fillBiomesFromNoise((x, y, z, sampler) -> biome, level.getChunkSource().randomState().sampler());
            chunk.setUnsaved(true);
            changed.add(chunk);
        }
    }

    // The fallback for a character with no generated arena: a round floor of the universe's blocks over two solid layers
    // and a barrier, broken pillars around the edge, invisible walls and ceiling, nothing left from the last fight.
    private static void buildDisc(ServerLevel level, BlockPos center, ChallengeSpec spec, ChallengeSpec.Universe universe) {
        int radius = spec.raio();
        int height = spec.altura();
        List<BlockState> floor = new ArrayList<>();
        for (String id : universe.piso()) {
            floor.add(block(id, Blocks.STONE));
        }
        if (floor.isEmpty()) {
            floor.add(Blocks.STONE.defaultBlockState());
        }
        BlockState pillar = block(universe.pilar(), Blocks.STONE_BRICKS);
        BlockState base = Blocks.STONE.defaultBlockState();
        BlockState barrier = Blocks.BARRIER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        RandomSource random = RandomSource.create(center.asLong());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = center.getX();
        int cz = center.getZ();
        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + 1.5) {
                    continue;
                }
                boolean inside = d <= radius;
                for (int y = FLOOR_Y - 3; y <= FLOOR_Y + height; y++) {
                    BlockState state;
                    if (!inside) {
                        state = y > FLOOR_Y ? barrier : air;
                    } else if (y == FLOOR_Y - 3 || y == FLOOR_Y + height) {
                        state = barrier;
                    } else if (y < FLOOR_Y) {
                        state = base;
                    } else if (y == FLOOR_Y) {
                        state = floor.get(random.nextInt(floor.size()));
                    } else {
                        state = air;
                    }
                    pos.set(cx + dx, y, cz + dz);
                    if (level.getBlockState(pos) != state) {
                        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        // Broken pillars around the edge, the same every time for this arena.
        for (int i = 0; i < 8; i++) {
            float angle = i / 8f * Mth.TWO_PI + 0.3f;
            int px = cx + Math.round(Mth.cos(angle) * (radius - 4));
            int pz = cz + Math.round(Mth.sin(angle) * (radius - 4));
            int tall = 2 + random.nextInt(6);
            for (int y = 1; y <= tall; y++) {
                level.setBlock(pos.set(px, FLOOR_Y + y, pz), pillar, Block.UPDATE_CLIENTS);
            }
        }
        // Items, souls and leftovers from the last fight.
        AABB box = new AABB(cx - radius - 2, FLOOR_Y - 4, cz - radius - 2, cx + radius + 2, FLOOR_Y + height + 2, cz + radius + 2);
        for (Entity entity : level.getEntities((Entity) null, box, e -> !(e instanceof Player))) {
            entity.discard();
        }
    }

    private static BlockState block(String id, Block fallback) {
        if (id != null) {
            ResourceLocation key = ResourceLocation.tryParse(id);
            if (key != null && BuiltInRegistries.BLOCK.containsKey(key)) {
                return BuiltInRegistries.BLOCK.get(key).defaultBlockState();
            }
        }
        return fallback.defaultBlockState();
    }

    private static void title(ServerPlayer player, Component big, Component small) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(4, 30, 10));
        player.connection.send(new ClientboundSetTitleTextPacket(big));
        player.connection.send(new ClientboundSetSubtitleTextPacket(small));
    }

    // /soul desafios: the Livro dos Desafios (every universe in one book). /soul desafios sair: leave the arena.
    // /soul desafios liberar <id|todos> [jogador], /soul desafios zerar [jogador] and /soul desafios ir <id> (ops): for
    // testing (ir = the book's button, straight into that arena).
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("desafios")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.getInventory().add(new ItemStack(ModItems.CHALLENGE_BOOK.get()));
                    return 1;
                })
                .then(Commands.literal("ir").requires(source -> source.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
                                        for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                                            builder.suggest(challenge.id());
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    Session old = SESSIONS.remove(player.getUUID());
                                    if (old != null) {
                                        closeIfEmpty(player.server, old);     // tests jump from arena to arena
                                    }
                                    start(player, StringArgumentType.getString(context, "id"));
                                    return 1;
                                })))
                .then(Commands.literal("livre").requires(source -> source.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
                                        for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                                            builder.suggest(challenge.id());
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    Session old = SESSIONS.remove(player.getUUID());
                                    if (old != null) {
                                        closeIfEmpty(player.server, old);     // tests jump from arena to arena
                                    }
                                    start(player, StringArgumentType.getString(context, "id"), true);
                                    return 1;
                                })))
                .then(Commands.literal("convidar").then(Commands.argument("jogador", EntityArgument.player())
                        .executes(context -> {
                            ArenaParty.invite(context.getSource().getPlayerOrException(), EntityArgument.getPlayer(context, "jogador"));
                            return 1;
                        })))
                .then(Commands.literal("aceitar").then(Commands.argument("jogador", StringArgumentType.word())
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            ArenaParty.accept(player, player.server.getPlayerList().getPlayerByName(StringArgumentType.getString(context, "jogador")));
                            return 1;
                        })))
                .then(Commands.literal("recusar").then(Commands.argument("jogador", StringArgumentType.word())
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            ArenaParty.decline(player, player.server.getPlayerList().getPlayerByName(StringArgumentType.getString(context, "jogador")));
                            return 1;
                        })))
                .then(Commands.literal("grupo").then(Commands.literal("sair").executes(context -> {
                    ArenaParty.leaveGroup(context.getSource().getPlayerOrException(), true);
                    return 1;
                })))
                .then(Commands.literal("sair").executes(context -> {
                    leave(context.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("liberar").requires(source -> source.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(context -> unlock(context.getSource(), context.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(context, "id")))
                                .then(Commands.argument("jogador", EntityArgument.player())
                                        .executes(context -> unlock(context.getSource(), EntityArgument.getPlayer(context, "jogador"),
                                                StringArgumentType.getString(context, "id"))))))
                .then(Commands.literal("zerar").requires(source -> source.hasPermission(2))
                        .executes(context -> reset(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(context -> reset(context.getSource(), EntityArgument.getPlayer(context, "jogador")))));
    }

    private static int unlock(CommandSourceStack source, ServerPlayer player, String id) {
        List<String> wins = new ArrayList<>(wins(player)), old = List.copyOf(wins);
        int before = wins.size();
        for (ChallengeSpec.Universe universe : ChallengeSpec.get().universos()) {
            for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                if ((id.equals("todos") || id.equals(challenge.id())) && !wins.contains(challenge.id())) {
                    wins.add(challenge.id());
                }
            }
        }
        player.setData(ModAttachments.ARENA_WINS, List.copyOf(wins));
        opened(player, old, wins);
        syncWins(player);
        com.starkinhon.battlegroundsmod.movement.Movement.teleportProgress(player, before, wins.size());
        source.sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.arena_wins", player.getDisplayName(), wins.size()), true);
        return 1;
    }

    private static int reset(CommandSourceStack source, ServerPlayer player) {
        player.setData(ModAttachments.ARENA_WINS, List.of());
        player.setData(ModAttachments.OPENED_BOSSES, List.of());
        syncWins(player);
        source.sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.arena_wins", player.getDisplayName(), 0), true);
        return 1;
    }
}
