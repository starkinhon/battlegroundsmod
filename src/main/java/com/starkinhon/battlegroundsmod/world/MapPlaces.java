// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;

import com.starkinhon.battlegroundsmod.combat.Fx;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The places of a drawn universe (Kame House, the Red Ribbon tower, Capsule Corp, Namekusei...) are built by code the
// first time a player comes near, a few thousand blocks per tick and only in chunks already there so nothing freezes, and only
// once per world (saved).
// Pads (Pad) take whoever stands on them for two seconds to the other end (the Earth to Namekusei and back).
public final class MapPlaces {
    // A place: its center, how near a player must be to start building it, and how it is built from the map.
    // before: how far around the center the world must be there before the build is made (0: it does not look at the world).
    // around: how far past the blocks placed "done" looks at the world.
    // aside: the build is made of the world's noise alone, so another thread makes it (a village's ground is hundreds of ms of noise).
    public record Place(String id, int x, int z, Function<WorldMap, Build> build, BiConsumer<ServerLevel, Build> done, int before, int around, boolean aside) {
        public Place(String id, int x, int z, Function<WorldMap, Build> build, BiConsumer<ServerLevel, Build> done) {
            this(id, x, z, build, done, 0, 0, false);
        }
    }

    // Stand on (x, y, z) (the block under the feet) to go to "to".
    // With toMap, the other end is in another drawn world (the Earth to Namek, Stark 2026-11-10: Namek is a planet of
    // its own, a sub-dimension of the Dragon Ball universe); the dimension is named like its map.
    public record Pad(String id, String place, BlockPos at, String toPlace, BlockPos to, String message, String toMap) {
        public Pad(String id, String place, BlockPos at, String toPlace, BlockPos to, String message) {
            this(id, place, at, toPlace, to, message, null);
        }
    }

    private static final double TRIGGER = 150;
    private static final int BUDGET = 4000;
    private static final long TIME_BUDGET_NS = 15_000_000L;
    private static final int COMING = 8, AHEAD = 6;
    private static final int PAD_TICKS = 40;

    private static final Map<String, List<Place>> PLACES = new HashMap<>();
    private static final Map<String, List<Pad>> PADS = new HashMap<>();

    // A place being built. Its chunks are asked for with a ticket and it only touches the ones already there: a block read or set in a
    // chunk still being generated held the whole server until it was done (Stark's PC, 2026-12-31: mobs and blocks frozen for up to 1.3 s
    // flying to the Capsule Corp).
    private static final class Job {
        final ResourceKey<Level> level;
        final Place place;
        final LongOpenHashSet asked = new LongOpenHashSet();
        CompletableFuture<Build> making;
        Build build;
        LongOpenHashSet around;
        int next;

        Job(ResourceKey<Level> level, Place place) {
            this.level = level;
            this.place = place;
        }

        // Asks for the chunks a few at a time, and only while the land around the players is keeping up: all at once they went ahead of the
        // land in front of a player, who flew into nothing and held the server for it. True when they are all there.
        boolean ask(ServerLevel in, LongOpenHashSet chunks) {
            boolean all = true;
            int coming = keepingUp(in) ? 0 : COMING;
            for (long chunk : chunks) {
                boolean there = there(in, chunk);
                all &= there;
                if (!there && asked.contains(chunk)) {
                    coming++;
                }
            }
            for (long chunk : chunks) {
                if (!asked.contains(chunk) && (there(in, chunk) || coming++ < COMING)) {
                    asked.add(chunk);
                    in.getChunkSource().addRegionTicket(TICKET, new ChunkPos(chunk), 0, place.id());
                }
            }
            return all;
        }

        void release(ServerLevel in) {
            for (long chunk : asked) {
                in.getChunkSource().removeRegionTicket(TICKET, new ChunkPos(chunk), 0, place.id());
            }
            asked.clear();
        }

        // The build made, once the world it looks at is there; false while it waits.
        boolean made(ServerLevel in) {
            if (build != null) {
                return true;
            }
            if (place.before() > 0) {
                LongOpenHashSet first = box(place.x() - place.before(), place.z() - place.before(), place.x() + place.before(), place.z() + place.before());
                if (!ask(in, first)) {
                    return false;
                }
            }
            if (place.aside()) {
                if (making == null) {
                    making = CompletableFuture.supplyAsync(() -> place.build().apply(null), Util.backgroundExecutor());
                }
                if (!making.isDone()) {
                    return false;
                }
            }
            make(in);
            return true;
        }

        void make(ServerLevel in) {
            build = making != null ? making.join() : place.build().apply(in.getChunkSource().getGenerator() instanceof MapChunkGenerator ? map(in) : null);
            build.known();
            int x0 = place.x(), z0 = place.z(), x1 = x0, z1 = z0;
            for (Build.Put put : build.puts) {
                x0 = Math.min(x0, put.pos().getX());
                z0 = Math.min(z0, put.pos().getZ());
                x1 = Math.max(x1, put.pos().getX());
                z1 = Math.max(z1, put.pos().getZ());
            }
            around = box(x0 - place.around(), z0 - place.around(), x1 + place.around(), z1 + place.around());
        }
    }

    private static final TicketType<String> TICKET = TicketType.create("soulsbattlegrounds_place", String::compareTo);

    private static LongOpenHashSet box(int x0, int z0, int x1, int z1) {
        LongOpenHashSet chunks = new LongOpenHashSet();
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                chunks.add(ChunkPos.asLong(cx, cz));
            }
        }
        return chunks;
    }

    private static boolean keepingUp(ServerLevel level) {
        int r = Math.min(AHEAD, level.getServer().getPlayerList().getViewDistance() - 1);
        for (ServerPlayer player : level.players()) {
            ChunkPos at = player.chunkPosition();
            for (int i = -r; i <= r; i++) {
                for (int k = -r; k <= r; k++) {
                    if (!there(level, ChunkPos.asLong(at.x + i, at.z + k))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean there(ServerLevel level, long chunk) {
        return level.getChunkSource().getChunkNow(ChunkPos.getX(chunk), ChunkPos.getZ(chunk)) != null;
    }

    private static final ArrayDeque<Job> QUEUE = new ArrayDeque<>();
    private static final Set<String> QUEUED = new HashSet<>();
    private static final Map<UUID, Integer> ON_PAD = new HashMap<>();

    private MapPlaces() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MapPlaces::onServerTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            QUEUE.clear();
            QUEUED.clear();
            ON_PAD.clear();
            PADS.remove(WORLD);
            PLACES.remove(WORLD);
        });
        StructureLoot.register();
        DragonBallPlaces.register();
        NamekWorld.register();
        WorldSites.register();
        NarutoSites.register();
        StructureRegen.register();
    }

    public static void add(String map, Place place) {
        PLACES.computeIfAbsent(map, k -> new ArrayList<>()).add(place);
    }

    public static void add(String map, Pad pad) {
        PADS.computeIfAbsent(map, k -> new ArrayList<>()).add(pad);
    }

    // Ground kept free of trees and plants (MapChunkGenerator skips decorating chunks there): a circle per building.
    private static final Map<String, List<int[]>> CLEAR = new HashMap<>();

    public static void keepClear(String map, int x, int z, int radius) {
        CLEAR.computeIfAbsent(map, k -> new ArrayList<>()).add(new int[] {x, z, radius});
    }

    // Whether the chunk whose middle is (x, z) touches a kept-clear circle (16 blocks of margin: a tree from a chunk
    // next to it reaches in).
    public static boolean keptClear(String map, int x, int z) {
        for (int[] c : CLEAR.getOrDefault(map, List.of())) {
            double dx = x - c[0];
            double dz = z - c[1];
            double r = c[2] + 16;
            if (dx * dx + dz * dz < r * r) {
                return true;
            }
        }
        return false;
    }

    private static String mapOf(ServerLevel level) {
        if (level.getChunkSource().getGenerator() instanceof MapChunkGenerator drawn) {
            return drawn.mapName();
        }
        // Namek's land is generated (NamekGenerator), but its places and pads are still its map's
        return level.dimension() == NamekWorld.LEVEL ? NamekWorld.MAP : null;
    }

    // A pad's toMap for the way back to the Earth (the normal overworld): it lands beside the Earth pad the player
    // left from, or at the world's spawn.
    public static final String EARTH = "terra";
    private static final Map<java.util.UUID, BlockPos> LAST_EARTH = new HashMap<>();

    private static WorldMap map(ServerLevel level) {
        return ((MapChunkGenerator) level.getChunkSource().getGenerator()).map();
    }

    // The places of the normal world (WorldSites): the same build queue, for a place found at run time.
    public static void startAt(ServerLevel level, Place place) {
        start(level, place, false);
    }

    // Pads of the normal world's places, added when a place is found (WorldSites).
    private static final String WORLD = "";

    public static void addWorldPad(Pad pad) {
        List<Pad> pads = PADS.computeIfAbsent(WORLD, k -> new ArrayList<>());
        for (Pad p : pads) {
            if (p.id().equals(pad.id())) {
                return;
            }
        }
        pads.add(pad);
    }

    // A place of this level's map (or of the normal world) whose center is within radius blocks (horizontal) of (x, z):
    // the mobs' blows leave the buildings alone (animal/MobGrief).
    public static boolean nearPlace(ServerLevel level, double x, double z, double radius) {
        String map = mapOf(level);
        List<Place> places = map != null ? PLACES.get(map) : level.dimension() == Level.OVERWORLD ? PLACES.get(WORLD) : null;
        if (places == null) {
            return false;
        }
        for (Place p : places) {
            double dx = p.x() - x, dz = p.z() - z;
            if (dx * dx + dz * dz < radius * radius) {
                return true;
            }
        }
        return false;
    }

    // The places of this level (its map's, or the normal world's in the overworld): StructureRegen.
    static List<Place> placesOf(ServerLevel level) {
        String map = mapOf(level);
        List<Place> places = map != null ? PLACES.get(map) : level.dimension() == Level.OVERWORLD ? PLACES.get(WORLD) : null;
        return places == null ? List.of() : places;
    }

    // A place's build made again without placing anything (it comes out the same every time): StructureRegen.
    static Build buildOf(ServerLevel level, Place place) {
        Build build = place.build().apply(level.getChunkSource().getGenerator() instanceof MapChunkGenerator ? map(level) : null);
        build.known();
        return build;
    }

    // Places whose build depends on the world as it is when built (the Valley of the End sits its statues on the
    // ground found there): made again later they would not match, so they are never regenerated. The valley made with the land is known whole.
    static boolean noRegen(ServerLevel level, String id) {
        return id.startsWith("naruto/" + NarutoSites.VALE + "@") && !NarutoSites.ofLand(level, id);
    }

    public static void addWorldPlace(Place place) {
        List<Place> places = PLACES.computeIfAbsent(WORLD, k -> new ArrayList<>());
        for (Place p : places) {
            if (p.id().equals(place.id())) {
                return;
            }
        }
        places.add(place);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        placeSome(server);
        if (server.getTickCount() % 10 != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel level = player.serverLevel();
            String map = mapOf(level);
            if (map == null && level.dimension() == Level.OVERWORLD && !player.isSpectator()) {
                pads(player, level, WORLD);
                if (server.getTickCount() % 100 == 0) {
                    lootOld(player, level, WORLD);
                }
                continue;
            }
            if (map == null || player.isSpectator()) {
                ON_PAD.remove(player.getUUID());
                continue;
            }
            if (server.getTickCount() % 100 == 0) {
                lootOld(player, level, map);
            }
            if (server.getTickCount() % 20 == 0) {
                for (Place place : PLACES.getOrDefault(map, List.of())) {
                    double dx = player.getX() - place.x();
                    double dz = player.getZ() - place.z();
                    if (dx * dx + dz * dz < TRIGGER * TRIGGER) {
                        start(level, place, false);
                    }
                }
            }
            pads(player, level, map);
        }
    }

    // Starts building a place (or builds it right now, all at once, when someone is about to arrive there).
    public static void start(ServerLevel level, Place place, boolean now) {
        String key = level.dimension().location() + "/" + place.id();
        Data data = data(level);
        if (data.built.contains(place.id()) || old(level, place.id())) {
            return;
        }
        if (QUEUED.contains(key) && !now) {
            return;
        }
        Job job = null;
        if (QUEUED.contains(key)) {
            for (Job queued : QUEUE) {
                if (queued.place.id().equals(place.id()) && queued.level.equals(level.dimension())) {
                    job = queued;
                }
            }
        }
        if (job == null) {
            job = new Job(level.dimension(), place);
            QUEUED.add(key);
            QUEUE.add(job);
            if (data.pending.add(place.id())) {
                data.setDirty();
            }
            if (!now) {
                job.made(level);
            }
        }
        if (now) {
            if (job.build == null) {
                job.make(level);
            }
            while (job.next < job.build.puts.size()) {
                put(level, job.build.puts.get(job.next++));
            }
            QUEUE.remove(job);
            finish(level, job);
        }
    }

    private static void placeSome(MinecraftServer server) {
        if (QUEUE.isEmpty()) {
            return;
        }
        long start = System.nanoTime();
        int done = 0, looked = 0;
        List<Job> waiting = new ArrayList<>();
        for (Job job : List.copyOf(QUEUE)) {
            if (done >= BUDGET || System.nanoTime() - start >= TIME_BUDGET_NS) {
                return;
            }
            ServerLevel level = server.getLevel(job.level);
            if (level == null) {
                QUEUE.remove(job);
                continue;
            }
            // one whose chunks are still on their way lets the next ones go on, but not one beside it: they keep their order
            if (besideAny(waiting, job)) {
                continue;
            }
            if (!job.made(level)) {
                waiting.add(job);
                continue;
            }
            boolean all = job.ask(level, job.around);
            List<Build.Put> puts = job.build.puts;
            long last = Long.MIN_VALUE;
            while (job.next < puts.size() && done < BUDGET) {
                Build.Put put = puts.get(job.next);
                long chunk = ChunkPos.asLong(put.pos());
                if (chunk != last) {
                    if (!Loaded.at(level, put.pos())) {
                        break;
                    }
                    last = chunk;
                }
                job.next++;
                if (put(level, put)) {
                    done++;
                }
                if ((++looked & 255) == 0 && System.nanoTime() - start > TIME_BUDGET_NS) {
                    break;
                }
            }
            if (all && job.next >= puts.size()) {
                QUEUE.remove(job);
                finish(level, job);
            } else {
                waiting.add(job);
            }
        }
    }

    private static boolean besideAny(List<Job> jobs, Job job) {
        for (Job other : jobs) {
            if (other.level.equals(job.level) && Math.hypot(other.place.x() - job.place.x(), other.place.z() - job.place.z()) < 250) {
                return true;
            }
        }
        return false;
    }

    private static boolean put(ServerLevel level, Build.Put put) {
        if (put.column()) {
            int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, put.pos().getX(), put.pos().getZ());
            boolean any = false;
            BlockPos.MutableBlockPos p = put.pos().mutable();
            for (int y = put.pos().getY(); y < top; y++) {
                p.setY(y);
                if (!level.getBlockState(p).isAir()) {
                    set(level, p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    any = true;
                }
            }
            return any;
        }
        if (put.down()) {
            boolean any = false;
            BlockPos.MutableBlockPos p = put.pos().mutable();
            for (int k = 0; k < Build.DOWN_DEPTH && p.getY() > level.getMinBuildHeight(); k++, p.move(0, -1, 0)) {
                net.minecraft.world.level.block.state.BlockState there = level.getBlockState(p);
                if (!there.isAir() && there.getFluidState().isEmpty() && !there.canBeReplaced()) {
                    break;
                }
                set(level, p, put.state());
                any = true;
            }
            return any;
        }
        if (put.turf()) {
            // grass over the dirt or the rock a cut left bare
            if (!level.getBlockState(put.pos()).isSolidRender(level, put.pos()) || !level.getBlockState(put.pos().above()).isAir()) {
                return false;
            }
            set(level, put.pos(), put.state());
            return true;
        }
        if (put.state().isAir() && level.getBlockState(put.pos()).isAir()) {
            return false;
        }
        if (put.fill()) {
            net.minecraft.world.level.block.state.BlockState there = level.getBlockState(put.pos());
            if (!there.isAir() && there.getFluidState().isEmpty() && !there.canBeReplaced()) {
                return false;
            }
        }
        set(level, put.pos(), put.state());
        return true;
    }

    // A place built over a chest or barrel of the world (the pirate ship's treasure in the Mar do Sul, 2026-12-03:
    // its loot lay on the sand by the Kame House) empties it first, like /setblock, so nothing drops.
    private static void set(ServerLevel level, BlockPos p, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.Clearable.tryClear(level.getBlockEntity(p));
        level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    // What the build itself knocked loose (kelp and seagrass left without water, a flower under a wall) lies on the
    // ground as items: gone once the place is done. Only fresh items nobody threw, so a player's drop stays.
    private static void sweep(ServerLevel level, Build build) {
        if (build.puts.isEmpty()) {
            return;
        }
        int x0 = Integer.MAX_VALUE, y0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE, y1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
        for (Build.Put put : build.puts) {
            BlockPos p = put.pos();
            x0 = Math.min(x0, p.getX()); y0 = Math.min(y0, p.getY()); z0 = Math.min(z0, p.getZ());
            x1 = Math.max(x1, p.getX()); y1 = Math.max(y1, p.getY()); z1 = Math.max(z1, p.getZ());
        }
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(x0 - 3, y0 - 3, z0 - 3, x1 + 4, y1 + 8, z1 + 4);
        for (net.minecraft.world.entity.item.ItemEntity item : level.getEntitiesOfClass(
                net.minecraft.world.entity.item.ItemEntity.class, box, e -> e.getOwner() == null && e.getAge() < 20 * 120)) {
            item.discard();
        }
        // a cow or a sheep the land was born with (SoulsWorld.withAnimals) that the building came down on: in a wall or shut in a room
        for (net.minecraft.world.entity.animal.Animal animal : level.getEntitiesOfClass(
                net.minecraft.world.entity.animal.Animal.class, box, e -> SoulsWorld.farm(e.getType()) && !e.hasCustomName() && !e.isLeashed())) {
            int over = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, animal.getBlockX(), animal.getBlockZ())
                    - net.minecraft.util.Mth.ceil(animal.getY());
            if (over > 0 && over < 40) {
                animal.discard();
            }
        }
    }

    private static void finish(ServerLevel level, Job job) {
        QUEUED.remove(level.dimension().location() + "/" + job.place.id());
        Data data = data(level);
        if (data.built.add(job.place.id()) | data.pending.remove(job.place.id())) {
            data.setDirty();
        }
        StructureRegen.built(level, job.place.id(), job.build);
        sweep(level, job.build);
        if (job.place.done() != null) {
            job.place.done().accept(level, job.build);
        }
        // the loot of its chests and barrels (after done: an activity's own items go in first)
        StructureLoot.fill(level, mapOf(level), job.place.id(), job.build, false);
        if (data.looted.add(job.place.id())) {
            data.setDirty();
        }
        job.release(level);
    }

    // Places built before they had loot (Stark's worlds, 2026-11-12): when a player comes near one, its build is made
    // again (nothing is placed) to know where its chests and barrels are, and the ones still there and empty get loot.
    private static void lootOld(ServerPlayer player, ServerLevel level, String map) {
        Data data = data(level);
        for (Place place : PLACES.getOrDefault(map, List.of())) {
            if (data.looted.contains(place.id()) || !data.built.contains(place.id())) {
                continue;
            }
            double dx = player.getX() - place.x();
            double dz = player.getZ() - place.z();
            if (dx * dx + dz * dz > 64 * 64) {
                continue;
            }
            if (!StructureLoot.has(StructureLoot.kind(map, place.id()))) {
                data.looted.add(place.id());
                data.setDirty();
                continue;
            }
            Build build = buildOf(level, place);
            if (!StructureLoot.loaded(level, build)) {
                continue;
            }
            StructureLoot.fill(level, map, place.id(), build, true);
            data.looted.add(place.id());
            data.setDirty();
        }
    }

    // A place of a Namek from before 2026-12-31 (NamekWorld.NOW): the building of then stays, and the new one is not put over it.
    private static boolean old(ServerLevel level, String id) {
        return id.endsWith(NamekWorld.NOW) && data(level).built.contains(id.substring(0, id.length() - NamekWorld.NOW.length()));
    }

    public static boolean built(ServerLevel level, String id) {
        return data(level).built.contains(id);
    }

    // Whether the world was closed with this place half built.
    static boolean pending(ServerLevel level, String id) {
        return data(level).pending.contains(id);
    }

    private static Place place(String map, String id) {
        for (Place place : PLACES.getOrDefault(map, List.of())) {
            if (place.id().equals(id)) {
                return place;
            }
        }
        return null;
    }

    private static void pads(ServerPlayer player, ServerLevel level, String map) {
        Pad on = null;
        for (Pad pad : PADS.getOrDefault(map, List.of())) {
            BlockPos at = pad.at();
            if (Math.abs(player.getX() - (at.getX() + 0.5)) < 0.9 && Math.abs(player.getZ() - (at.getZ() + 0.5)) < 0.9
                    && Math.abs(player.getY() - (at.getY() + 1)) < 1.2 && built(level, pad.place())) {
                on = pad;
            }
        }
        if (on == null) {
            ON_PAD.remove(player.getUUID());
            return;
        }
        int ticks = ON_PAD.merge(player.getUUID(), 10, Integer::sum);
        Vec3 center = Vec3.atBottomCenterOf(on.at().above());
        Fx.burst(level, ParticleTypes.END_ROD, center, 10, 0.4, 0.8);
        player.displayClientMessage(Component.translatable(on.message(), Math.max(0, (PAD_TICKS - ticks) / 20 + 1)), true);
        if (ticks < PAD_TICKS) {
            return;
        }
        ON_PAD.remove(player.getUUID());
        ServerLevel dest = level;
        String destMap = map;
        BlockPos to = on.to();
        if (level.dimension() == Level.OVERWORLD && on.toMap() != null) {
            LAST_EARTH.put(player.getUUID(), on.at().east(3));
        }
        if (EARTH.equals(on.toMap())) {
            dest = level.getServer().overworld();
            to = LAST_EARTH.getOrDefault(player.getUUID(), dest.getSharedSpawnPos());
            to = new BlockPos(to.getX(), dest.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    to.getX(), to.getZ()) - 1, to.getZ());
            destMap = null;
        } else if (on.toMap() != null) {
            dest = level.getServer().getLevel(com.starkinhon.battlegroundsmod.challenge.Universes.key(on.toMap()));
            destMap = on.toMap();
            if (dest == null) {
                return;
            }
        }
        Place target = destMap == null || on.toPlace() == null ? null : place(destMap, on.toPlace());
        if (NamekWorld.PAD_PLACE.equals(on.toPlace()) && built(dest, NamekWorld.OLD_PAD)) {
            to = NamekWorld.besideOldPad();
        }
        if (target != null) {
            start(dest, target, true);
        }
        Fx.burst(level, ParticleTypes.REVERSE_PORTAL, player.position().add(0, 1, 0), 60, 0.6, 0.6);
        player.teleportTo(dest, to.getX() + 0.5, to.getY() + 1, to.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0;
        Fx.burst(dest, ParticleTypes.REVERSE_PORTAL, player.position().add(0, 1, 0), 60, 0.6, 0.6);
        Fx.sound(dest, player.position(), SoundEvents.BEACON_ACTIVATE, 0.8f, 1.4f);
        // Standing on the pad at the other end does not send them straight back.
        ON_PAD.put(player.getUUID(), -60);
    }

    // Which places of this world are already built.
    // A place (its id, without the version) is standing in this world.
    public static boolean standing(ServerLevel level, String id) {
        return data(level).built.stream().anyMatch(b -> b.startsWith(id + "@"));
    }

    private static Data data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null),
                "soulsbattlegrounds_places");
    }

    public static final class Data extends SavedData {
        final Set<String> built = new HashSet<>();
        // places whose chests and barrels already got their loot (StructureLoot), so it happens once
        final Set<String> looted = new HashSet<>();
        // places started and not finished yet, so one cut by leaving the world is finished the next time
        final Set<String> pending = new HashSet<>();

        static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data data = new Data();
            ListTag list = tag.getList("built", 8);
            for (int i = 0; i < list.size(); i++) {
                data.built.add(list.getString(i));
            }
            ListTag looted = tag.getList("looted", 8);
            for (int i = 0; i < looted.size(); i++) {
                data.looted.add(looted.getString(i));
            }
            ListTag pending = tag.getList("pending", 8);
            for (int i = 0; i < pending.size(); i++) {
                data.pending.add(pending.getString(i));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (String id : built) {
                list.add(StringTag.valueOf(id));
            }
            tag.put("built", list);
            ListTag looted = new ListTag();
            for (String id : this.looted) {
                looted.add(StringTag.valueOf(id));
            }
            tag.put("looted", looted);
            ListTag pending = new ListTag();
            for (String id : this.pending) {
                pending.add(StringTag.valueOf(id));
            }
            tag.put("pending", pending);
            return tag;
        }
    }
}
