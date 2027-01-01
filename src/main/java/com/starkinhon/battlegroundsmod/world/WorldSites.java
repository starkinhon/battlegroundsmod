// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.npc.UniverseNpc;
import com.starkinhon.battlegroundsmod.power.Progression;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The Dragon Ball buildings out in the normal world (Stark 2026-11-11: os universos viram biomas, com estruturas que dão
// itens do universo). The world is cut in big cells; each cell has one spot picked from the world seed, and what stands
// there depends on the biome under it: Capsule Corp, Goku's house, Korin's tower (with Kami's lookout floating near it)
// or Cell's ring in the Dragon Lands, the crashed ship, Raditz's crater, Babidi's ship or Cell's ring in the Red
// Desert, Buu's house in the peaks, the Kame House on a beach by them; nothing anywhere else. A spot is looked at
// when a player comes near and, if it is one, built through MapPlaces (a few thousand blocks per tick, once, saved).
// The same choice is made without building anything by locate() (the missions' arrow).
public final class WorldSites {
    private static final int CELL = SoulsLand.CELL;
    private static final int MARGIN = 80;
    // started from past what the player sees: its chunks are waited for now, and it should stand before they get there
    private static final double TRIGGER = 240;
    // one tower in 1200 blocks, the first the player comes by: which one is decided from as near as always
    private static final double KARIN_TRIGGER = 170;
    private static final int LOOKOUT_Y = 281;
    private static final int LOOKOUT_OFFSET = 110;
    public static final int KORIN_FLOOR = 162;
    private static final int NEW_KORIN_FLOOR = 123;
    // the new palace stands over the forest beside the tower, as in the preview
    private static final int NEW_LOOKOUT_OFFSET = 84;

    public static final String CAPSULE = "capsula", GOKU = "goku", KARIN = "karin", CELL_RING = "cell", WRECK = "nave",
            RADITZ = "raditz", BABIDI = "babidi", BUU = "buu", KAME = "kame", LOOKOUT = "lookout";

    private static final List<String> LANDS = List.of(CAPSULE, GOKU, CELL_RING, RADITZ, CAPSULE, GOKU);
    // Korin's tower stands in the dense forest (Stark 2026-11-11), Goku's house now and then at its edge.
    private static final List<String> FOREST = List.of(KARIN, KARIN, GOKU);
    private static final List<String> DESERT = List.of(WRECK, RADITZ, BABIDI, CELL_RING);

    // The buildings that stand in the places made from zero (Lugar), which are the whole of what there is of them in the new land: each is a
    // site like the others (missions, pads, who lives there, loot, mending), only the world itself made it. Where it is from the place's
    // middle (y: its first air over the floor), and how far its blocks go to each side, down and up.
    private record Inside(String kind, int dx, int y, int dz, int reach, int down, int up) {
    }

    private static final Map<String, List<Inside>> INSIDE = Map.of(
            "terras", List.of(new Inside(CAPSULE, 0, 1, 0, 37, 12, 48), new Inside(CELL_RING, -126, 1, 126, 32, 2, 16), new Inside(BUU, 112, 1, 134, 30, 3, 26),
                    new Inside(GOKU, 126, 1, -126, 32, 3, 24)),
            "picos", List.of(new Inside(BUU, -130, 9, -4, 30, 3, 26)),
            "deserto", List.of(new Inside(BABIDI, 0, 13, 0, 27, 48, 26), new Inside(RADITZ, 84, 13, -92, 5, 6, 6), new Inside(WRECK, -112, 16, 112, 14, 4, 16)),
            "karin", List.of(new Inside(KARIN, 0, 1, -66, 18, 2, 150)),
            "paozu", List.of(new Inside(GOKU, 0, 3, -72, 32, 3, 24)),
            "sul", List.of(new Inside(KAME, 0, 1, -78, 20, 10, 40)));
    // the look (Site) of these
    private static final int OF_PLACE = 6;
    private static final int PALACE_DX = -72, PALACE_Y = 190, PALACE_DZ = -52;

    private WorldSites() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(WorldSites::onServerTick);
    }

    // A built (or chosen) place: its kind and floor.
    // look: 0 the building of before 2026-12-31 (an old world keeps it, and StructureRegen mends it with its own plan), 1 the new
    // Kame House and Goku's house, 2 all the others too, 3 the same on the Red Desert's sand.
    public record Site(String kind, int x, int y, int z, int look) {
        public BlockPos pos() {
            return new BlockPos(x, y, z);
        }

        public boolean remade() {
            return look > 1;
        }

        // Korin's balcony: the first air over its floor, counted from the site's own floor.
        public int korinFloor() {
            return remade() ? NEW_KORIN_FLOOR : KORIN_FLOOR;
        }

        // The pad to Kami up there.
        public BlockPos korinPad() {
            return remade() ? new BlockPos(x, y + NEW_KORIN_FLOOR, z + 10) : new BlockPos(x + 14, y + KORIN_FLOOR, z);
        }

        public BlockPos besideKorinPad() {
            return korinPad().offset(0, 0, remade() ? -4 : 3);
        }

        // Where the one who lives there stands (DbActivities), from the middle.
        public int[] home(int dx, int dz) {
            return !remade() ? new int[] {dx, dz} : CAPSULE.equals(kind) ? new int[] {4, 28} : BUU.equals(kind) ? new int[] {5, 14} : new int[] {dx, dz};
        }

        // on grass
        boolean green() {
            return look == 2 || look == 5;
        }

        // How far the building's plan smooths the hills round it: the new making of the world has levelled the ground already.
        int slope(int blocks) {
            return look > 3 ? 3 : blocks;
        }

        int lookoutX() {
            return look == OF_PLACE ? x + PALACE_DX : x;
        }

        int lookoutY() {
            return look == OF_PLACE ? y + 1 + PALACE_Y : LOOKOUT_Y;
        }

        int lookoutZ() {
            return look == OF_PLACE ? z + PALACE_DZ : z - (remade() ? NEW_LOOKOUT_OFFSET : LOOKOUT_OFFSET);
        }

        // The pad before the Time Chamber's door.
        BlockPos chamberPad() {
            return remade() ? new BlockPos(lookoutX(), lookoutY() + 2, lookoutZ() - 27) : new BlockPos(x, LOOKOUT_Y, lookoutZ() - 49);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 40 != 17 || !Progression.on(event.getServer())) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        Data data = data(level);
        if (!data.restored) {
            data.restored = true;
            for (Site site : data.sites()) {
                links(level, site);
                if (MapPlaces.pending(level, id(site))) {
                    MapPlaces.startAt(level, place(site));
                }
                if (KARIN.equals(site.kind()) && MapPlaces.pending(level, lookoutId(site))) {
                    MapPlaces.startAt(level, lookoutPlace(site));
                }
            }
        }
        podChestsForOldCraters(level, data);
        for (ServerPlayer player : level.players()) {
            inside(level, data, player);
            int pcx = Math.floorDiv(player.getBlockX(), CELL);
            int pcz = Math.floorDiv(player.getBlockZ(), CELL);
            for (int cx = pcx - 1; cx <= pcx + 1; cx++) {
                for (int cz = pcz - 1; cz <= pcz + 1; cz++) {
                    String key = cx + "," + cz;
                    if (data.cells.containsKey(key)) {
                        continue;
                    }
                    int[] spot = spot(level, cx, cz);
                    double dx = player.getX() - spot[0];
                    double dz = player.getZ() - spot[1];
                    if (dx * dx + dz * dz > TRIGGER * TRIGGER) {
                        continue;
                    }
                    String kind = kindAt(level, spot[0], spot[1], spot[2]);
                    if (KARIN.equals(kind) && dx * dx + dz * dz > KARIN_TRIGGER * KARIN_TRIGGER) {
                        continue;
                    }
                    if (KARIN.equals(kind) && near(level, KARIN, new BlockPos(spot[0], 64, spot[1]), 1200) != null) {
                        kind = GOKU;
                    }
                    if (kind == null) {
                        data.cells.put(key, "-");
                        data.setDirty();
                        continue;
                    }
                    Site site = new Site(kind, spot[0], floor(level, kind, spot[0], spot[1]), spot[1],
                            biomeAt(level, spot[0], spot[1]).is(ModWorldgen.DESERTO_VERMELHO) ? SoulsWorld.land(level) != null ? 4 : 3 : SoulsWorld.land(level) != null ? 5 : 2);
                    data.cells.put(key, site.kind() + " " + site.x() + " " + site.y() + " " + site.z() + " " + site.look());
                    data.setDirty();
                    links(level, site);
                    MapPlaces.startAt(level, place(site));
                    if (KARIN.equals(kind)) {
                        MapPlaces.startAt(level, lookoutPlace(site));
                    }
                }
            }
        }
    }

    // The buildings of the place made from zero the player is at, or beside: known once its blocks are in the world.
    private static void inside(ServerLevel level, Data data, ServerPlayer player) {
        SoulsLand land = SoulsWorld.land(level);
        SoulsLand.Near near = land == null ? null : land.place(player.getBlockX() >> 4, player.getBlockZ() >> 4);
        if (near == null) {
            return;
        }
        for (Inside in : INSIDE.getOrDefault(near.place().name, List.of())) {
            int x = near.x() + in.dx(), z = near.z() + in.dz();
            String key = near.place().name + " " + in.kind() + "," + x + "," + z;
            // (a country explored before the places came has none of them there)
            if (data.cells.containsKey(key) || !Loaded.at(level, new BlockPos(x, 64, z)) || !Lugar.here(level, x, z)) {
                continue;
            }
            Site site = new Site(in.kind(), x, near.place().base + in.y() - 1, z, OF_PLACE);
            data.cells.put(key, site.kind() + " " + site.x() + " " + site.y() + " " + site.z() + " " + site.look());
            data.setDirty();
            links(level, site);
            MapPlaces.startAt(level, place(site));
            if (KARIN.equals(site.kind())) {
                MapPlaces.startAt(level, lookoutPlace(site));
            }
        }
    }

    // The nearest building of a kind in a place made from zero, known or not (null: none).
    private static Site insideNear(ServerLevel level, String kind, BlockPos from) {
        Site best = null;
        double least = Double.MAX_VALUE;
        for (Map.Entry<String, List<Inside>> e : INSIDE.entrySet()) {
            for (Inside in : e.getValue()) {
                Lugar place = Lugar.named(e.getKey());
                int[] m = in.kind().equals(kind) && place != null ? place.find(level, from.getX(), from.getZ()) : null;
                if (m == null || !Lugar.here(level, m[0] + in.dx(), m[2] + in.dz())) {
                    continue;
                }
                double d = Math.hypot(m[0] + in.dx() - from.getX(), m[2] + in.dz() - from.getZ());
                if (d < least) {
                    least = d;
                    best = new Site(kind, m[0] + in.dx(), m[1] + in.y() - 1, m[2] + in.dz(), OF_PLACE);
                }
            }
        }
        return best;
    }

    // Whether the new land has a building only in the places made from zero; the little ones that fell from the sky still lie about.
    static boolean onlyInside(String kind) {
        return !RADITZ.equals(kind) && !WRECK.equals(kind);
    }

    // The cell's spot: x, z and a random number for the kind, all from the world seed.
    private static int[] spot(ServerLevel level, int cx, int cz) {
        SoulsLand land = SoulsWorld.land(level);
        if (land != null) {
            // the new making of the world picked it when it shaped the ground
            SoulsLand.Spot spot = land.spot(cx, cz);
            return spot == null ? new int[] {cx * CELL + CELL / 2, cz * CELL + CELL / 2, 0} : new int[] {spot.x(), spot.z(), 0};
        }
        RandomSource random = RandomSource.create(level.getSeed() ^ (cx * 341873128712L) ^ (cz * 132897987541L) ^ 0x5D0B5L);
        int x = cx * CELL + MARGIN + random.nextInt(CELL - 2 * MARGIN);
        int z = cz * CELL + MARGIN + random.nextInt(CELL - 2 * MARGIN);
        return new int[] {x, z, random.nextInt(1 << 20)};
    }

    // Whether Goku's house stands (or will) within r blocks of here: the Montanhas Paozu keep their spires off it. Asked from the chunks
    // being decorated, so what each cell holds is kept.
    private static final Map<Long, int[]> HOMES = new java.util.concurrent.ConcurrentHashMap<>();
    private static final int[] NONE = {};

    static boolean homeNear(ServerLevel level, int x, int z, int r) {
        for (int cx = Math.floorDiv(x - r, CELL); cx <= Math.floorDiv(x + r, CELL); cx++) {
            for (int cz = Math.floorDiv(z - r, CELL); cz <= Math.floorDiv(z + r, CELL); cz++) {
                int fx = cx, fz = cz;
                int[] home = HOMES.computeIfAbsent(level.getSeed() * 31 + (cx * 341873128712L ^ cz * 132897987541L), key -> {
                    int[] s = spot(level, fx, fz);
                    return GOKU.equals(kindAt(level, s[0], s[1], s[2])) ? s : NONE;
                });
                if (home != NONE && Math.hypot(home[0] - x, home[1] - z) < r) {
                    return true;
                }
            }
        }
        return false;
    }

    // The biome at a spot from the world's noise alone (nothing is generated or loaded).
    private static Holder<Biome> biomeAt(ServerLevel level, int x, int z) {
        var source = level.getChunkSource();
        return source.getGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(80),
                QuartPos.fromBlock(z), source.randomState().sampler());
    }

    // What stands in a biome, by its roll (null: nothing), and how far from its middle the new making of the world levels the ground.
    static String kindOf(net.minecraft.resources.ResourceKey<Biome> biome, int roll) {
        if (biome == ModWorldgen.TERRAS_DO_DRAGAO) {
            return LANDS.get(roll % LANDS.size());
        }
        if (biome == ModWorldgen.DESERTO_VERMELHO) {
            return DESERT.get(roll % DESERT.size());
        }
        if (biome == ModWorldgen.TERRA_SAGRADA) {
            return FOREST.get(roll % FOREST.size());
        }
        if (biome == ModWorldgen.PICOS_DO_DRAGAO) {
            return BUU;
        }
        if (biome == ModWorldgen.MONTANHAS_PAOZU) {
            // Goku's house (and grandpa Gohan's) in the mountains where he grew up.
            return roll % 2 == 0 ? GOKU : null;
        }
        if (biome == ModWorldgen.MAR_DO_SUL) {
            // The Kame House on its own palm island, in about a third of the Mar do Sul's cells.
            return roll % 3 == 0 ? KAME : null;
        }
        return null;
    }

    static double groundOf(String kind) {
        return switch (kind) {
            case CAPSULE -> 50;
            case BUU -> 48;
            case GOKU, BABIDI, KAME -> 46;
            case CELL_RING -> 44;
            case KARIN -> 34;
            case WRECK -> 28;
            default -> 20;
        };
    }

    private static String kindAt(ServerLevel level, int x, int z, int roll) {
        SoulsLand land = SoulsWorld.land(level);
        if (land != null) {
            SoulsLand.Spot spot = land.spot(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL));
            return spot == null ? null : spot.kind();
        }
        Holder<Biome> biome = biomeAt(level, x, z);
        String kind = kindOf(biome.unwrapKey().orElse(null), roll);
        if (kind != null || biome.is(ModWorldgen.DRAGONBALL_BIOMES)) {
            return kind;
        }
        if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_OCEAN)) {
            // The Kame House: on the coast of a Dragon Ball land.
            for (int a = 0; a < 8; a++) {
                double angle = a * Math.PI / 4;
                Holder<Biome> near = biomeAt(level, x + (int) (Math.cos(angle) * 64), z + (int) (Math.sin(angle) * 64));
                if (near.is(ModWorldgen.DRAGONBALL_BIOMES)) {
                    return KAME;
                }
            }
        }
        return null;
    }

    // The floor of a place: the middle height of the ground around it (the sea's surface for the Kame House). From the
    // terrain noise, not the world: level.getHeight gives the bottom of the world for a chunk that is not loaded yet, and
    // the spot is picked 170 blocks away, so every place came out at the sea's level (2026-11-12 test: Goku's house sunk
    // in a crater or buried in a mountain, Cell's ring at the bottom of a cut canyon).
    private static int floor(ServerLevel level, String kind, int x, int z) {
        SoulsLand land = SoulsWorld.land(level);
        if (land != null && !KAME.equals(kind)) {
            return land.top(x, z);
        }
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        int[] heights = new int[9];
        int n = 0;
        for (int dx = -12; dx <= 12; dx += 12) {
            for (int dz = -12; dz <= 12; dz += 12) {
                heights[n++] = generator.getBaseHeight(x + dx, z + dz, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
            }
        }
        Arrays.sort(heights);
        int y = heights[4];
        if (KAME.equals(kind)) {
            y = Math.max(y, level.getSeaLevel());
        }
        return Math.max(y, level.getSeaLevel() - 1);
    }

    // Where someone gets the buildings and pads once a site is known (and again after a restart).
    private static void links(ServerLevel level, Site site) {
        MapPlaces.addWorldPlace(place(site));
        if (CAPSULE.equals(site.kind())) {
            // Bulma's ship went to Namek: the pad by Capsule Corp takes you there
            MapPlaces.addWorldPad(new MapPlaces.Pad(id(site) + "/ir_namek", id(site),
                    new BlockPos(site.x(), site.y(), site.z() + (site.remade() ? NEW_NAMEK_PAD : NAMEK_PAD)), NamekWorld.PAD_PLACE, NamekWorld.besidePad(),
                    "message.soulsbattlegrounds.pad_namek", NamekWorld.MAP));
        }
        if (KARIN.equals(site.kind())) {
            MapPlaces.addWorldPlace(lookoutPlace(site));
            BlockPos korinPad = site.korinPad();
            BlockPos besideKorin = site.besideKorinPad();
            int lx = site.lookoutX(), ly = site.lookoutY(), lz = site.lookoutZ() + (site.remade() ? 35 : 40);
            BlockPos lookoutPad = new BlockPos(lx, ly - 1, lz);
            BlockPos besideLookout = new BlockPos(lx, ly - 1, lz - 4);
            MapPlaces.addWorldPad(new MapPlaces.Pad(id(site) + "/ir_kami", id(site), korinPad, lookoutId(site), besideLookout,
                    "message.soulsbattlegrounds.pad_kami"));
            MapPlaces.addWorldPad(new MapPlaces.Pad(id(site) + "/voltar_karin", lookoutId(site), lookoutPad, id(site), besideKorin,
                    "message.soulsbattlegrounds.pad_karin"));
        }
    }

    private static String id(Site site) {
        return "mundo/" + site.kind() + "@" + site.x() + "," + site.z();
    }

    private static String lookoutId(Site site) {
        return "mundo/lookout@" + site.x() + "," + site.z();
    }

    private static MapPlaces.Place place(Site site) {
        return new MapPlaces.Place(id(site), site.x(), site.z(), map -> build(site),
                KARIN.equals(site.kind()) ? (level, b) -> {
                    korin(level, b, site);
                    if (site.remade()) {
                        looseLeaves(level, b, -30, -30, 30, 30);
                    }
                }
                        : RADITZ.equals(site.kind()) ? (level, b) -> podChest(level, site)
                        : GOKU.equals(site.kind()) && site.look() > 0 ? (level, b) -> looseLeaves(level, b, GOKU_YARD[0], GOKU_YARD[1], GOKU_YARD[2], GOKU_YARD[3])
                        : site.green() && CAPSULE.equals(site.kind()) ? (level, b) -> looseLeaves(level, b, -46, -46, 46, 46)
                        : site.green() && CELL_RING.equals(site.kind()) ? (level, b) -> looseLeaves(level, b, -34, -34, 34, 34)
                        : site.green() && BUU.equals(site.kind()) ? (level, b) -> looseLeaves(level, b, BUU_YARD[0], BUU_YARD[1], BUU_YARD[2], BUU_YARD[3])
                        : null, 0, 48, true);
    }

    // The slope around a yard (x and z of two corners) takes trunks away and the canopies hang on past its edge (the mod's leaves never rot): every leaf
    // that no trunk or ground holds within a few blocks goes too.
    private static void looseLeaves(ServerLevel level, Build b, int ax, int az, int bx, int bz) {
        int x0 = b.x + ax - 40, x1 = b.x + bx + 40, z0 = b.z + az - 40, z1 = b.z + bz + 40;
        java.util.Set<BlockPos> leaves = new java.util.HashSet<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
                for (int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); y < top; y++) {
                    if (level.getBlockState(p.set(x, y, z)).is(net.minecraft.tags.BlockTags.LEAVES)) {
                        leaves.add(p.immutable());
                    }
                }
            }
        }
        List<BlockPos> held = new java.util.ArrayList<>();
        for (BlockPos leaf : leaves) {
            for (Direction side : Direction.values()) {
                BlockState state = level.getBlockState(p.setWithOffset(leaf, side));
                if (!state.is(net.minecraft.tags.BlockTags.LEAVES) && state.isSolidRender(level, p)) {
                    held.add(leaf);
                    break;
                }
            }
        }
        held.forEach(leaves::remove);
        for (int step = 0; step < 6 && !held.isEmpty(); step++) {
            List<BlockPos> next = new java.util.ArrayList<>();
            for (BlockPos from : held) {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        for (int k = -1; k <= 1; k++) {
                            BlockPos to = from.offset(i, j, k);
                            if (leaves.remove(to)) {
                                next.add(to);
                            }
                        }
                    }
                }
            }
            held = next;
        }
        for (BlockPos leaf : leaves) {
            // at the rim of the search the trunk may stand just outside it
            if (leaf.getX() > x0 + 7 && leaf.getX() < x1 - 7 && leaf.getZ() > z0 + 7 && leaf.getZ() < z1 - 7) {
                level.setBlock(leaf, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    private static MapPlaces.Place lookoutPlace(Site site) {
        int lx = site.lookoutX(), ly = site.lookoutY(), lz = site.lookoutZ();
        return new MapPlaces.Place(lookoutId(site), lx, lz,
                map -> new Build(lx, ly, lz, 280).template(site.remade() ? "dragonball/kami_palace" : "dragonball/kami_lookout", 0, 0, 0),
                site.remade() && site.look() != OF_PLACE ? WorldSites::underPalace : null, 0, 16, true);
    }

    // Unseen lights over the treetops: the forest under the great disc is no cave (tools/mundo/karin.py, terra).
    private static void underPalace(ServerLevel level, Build b) {
        for (int i = -40; i <= 40; i += 8) {
            for (int k = -40; k <= 40; k += 8) {
                BlockPos at = new BlockPos(b.x + i, 0, b.z + k);
                if (Math.hypot(i, k) > 42 || !Loaded.at(level, at)) {
                    continue;
                }
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
                // the palace itself is the highest thing over most of these columns: down from it to the land
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(at.getX(), Math.min(y, LOOKOUT_Y - 42), at.getZ());
                while (p.getY() > level.getSeaLevel() - 8 && level.getBlockState(p).isAir()) {
                    p.move(0, -1, 0);
                }
                p.move(0, 3, 0);
                if (level.getBlockState(p).isAir()) {
                    level.setBlock(p, Blocks.LIGHT.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private static BlockState s(Block block) {
        return block.defaultBlockState();
    }

    // The build of a known place, made again without placing anything (StructureLoot's /soul bau).
    static Build buildOf(Site site) {
        return build(site);
    }

    static String idOf(Site site) {
        return id(site);
    }

    // Every place on a foundation also gets a skirt of ground under it (Build.skirt), so on a slope or a coast it sits on
    // a mound instead of a cut platform hanging in the air (the crashed ship did, Stark's print 2026-11-12).
    private static Build build(Site site) {
        Build b = new Build(site.x(), site.y() + 1, site.z(), (long) site.x() * 31 + site.z());
        if (site.look() == OF_PLACE) {
            for (Map.Entry<String, List<Inside>> e : INSIDE.entrySet()) {
                Lugar place = Lugar.named(e.getKey());
                for (Inside in : e.getValue()) {
                    if (in.kind().equals(site.kind()) && place.base + in.y() == b.y) {
                        place.copy(b, in.dx(), in.y(), in.dz(), in.reach(), in.down(), in.up());
                    }
                }
            }
            return CAPSULE.equals(site.kind()) ? namekPad(b, NEW_NAMEK_PAD) : b;
        }
        BlockState grass = s(Blocks.GRASS_BLOCK), dirt = s(Blocks.DIRT);
        BlockState sand = s(Blocks.RED_SAND), sandstone = s(Blocks.RED_SANDSTONE);
        if (site.remade() && !GOKU.equals(site.kind()) && !KAME.equals(site.kind())) {
            return switch (site.look()) {
                case 3 -> remade(b, site, s(com.starkinhon.battlegroundsmod.ModBlocks.DESERT_SAND.get()), s(com.starkinhon.battlegroundsmod.ModBlocks.DESERT_ROCK.get()));
                case 4 -> remade(b, site, sand, sandstone);
                default -> remade(b, site, grass, dirt);
            };
        }
        return switch (site.kind()) {
            case CAPSULE -> namekPad(b.clearUp(38, 0, 32).foundation(37, 10, grass, dirt).skirt(37, 16, 0.8, grass, dirt).template("dragonball/capsule_corp", 0, 0, 0), NAMEK_PAD);
            case GOKU -> site.look() > 0 ? b.yard(GOKU_YARD[0], GOKU_YARD[1], GOKU_YARD[2], GOKU_YARD[3], site.slope(28), grass, dirt).template("dragonball/goku_home", 0, 0, 0)
                    : b.clearUp(24, 0, 24).foundation(23, 10, grass, dirt).skirt(23, 16, 0.8, grass, dirt).template("dragonball/goku_house", 0, 0, 0);
            case KARIN -> b.clearUp(20, 0, 14).foundation(19, 8, grass, dirt).skirt(19, 16, 0.8, grass, dirt).template("dragonball/korin_tower", 0, 0, 0);
            case CELL_RING -> b.clearUp(34, 0, 48).foundation(33, 10, s(Blocks.STONE), s(Blocks.STONE)).skirt(33, 16, 0.8, s(Blocks.STONE), s(Blocks.STONE))
                    .template("dragonball/cell_arena", 0, 0, 0);
            case BABIDI -> b.clearUp(20, 0, 12).template("dragonball/babidi_ship", 0, 0, 0);
            case BUU -> b.clearUp(17, 0, 18).foundation(16, 10, grass, dirt).skirt(16, 16, 0.8, grass, dirt).template("dragonball/buu_house", 0, 0, 0);
            case KAME -> site.look() > 0 ? island(b) : kame(b);
            case WRECK -> wreck(b, sand, sandstone);
            case RADITZ -> raditz(b);
            default -> b;
        };
    }

    // The buildings of the preview Stark approved on 2026-12-31 ("caramba, q coisa bonita"), on the ground they had in it: the files come
    // from tools/mundo/exporta.py (dragao, karin, deserto), the shapes of the ground from terras.py, karin.py and deserto.py.
    private static Build remade(Build b, Site site, BlockState top, BlockState fill) {
        return switch (site.kind()) {
            case CAPSULE -> namekPad(b.round(46, site.slope(28), top, fill).template("dragonball/capsule_grounds", 0, 0, 0), NEW_NAMEK_PAD);
            case KARIN -> b.round(30, site.slope(26), top, fill).template("dragonball/karin_tower", 0, 0, 0);
            case CELL_RING -> b.yard(-34, -34, 34, 34, site.slope(26), top, fill).template("dragonball/cell_ring", 0, 0, 0);
            case BUU -> b.yard(BUU_YARD[0], BUU_YARD[1], BUU_YARD[2], BUU_YARD[3], site.slope(26), top, fill).template("dragonball/buu_home", 0, 0, 0);
            case BABIDI -> pit(b.round(44, site.slope(28), top, fill), top).template("dragonball/babidi_spaceship", 0, 0, 0);
            case WRECK -> fallen(b, top, fill).template("dragonball/capsule_ship_fallen", 0, 0, 0);
            case RADITZ -> crater(b.round(16, site.slope(18), top, fill), top, fill).template("dragonball/saiyan_pod", 0, POD_Y, 0);
            default -> b;
        };
    }

    private static final int[] BUU_YARD = {-18, -14, 44, 18};
    private static final int NEW_NAMEK_PAD = 43;
    private static final int POD_Y = -4;

    // The land of a column a hole was dug in: open from its top block up, the top block, then solid ground down to deep.
    private static void dug(Build b, int i, int k, int h, BlockState top, java.util.function.IntFunction<BlockState> wall, int deep) {
        b.puts.add(new Build.Put(new BlockPos(b.x + i, b.y + h + 1, b.z + k), s(Blocks.AIR), true));
        b.set(i, h, k, top);
        for (int j = h - 1; j >= deep; j--) {
            b.set(i, j, k, wall.apply(j));
        }
    }

    // The bands of the desert's rock (deserto.py, FAIXAS).
    private static final Block[] BANDS = {Blocks.RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
            Blocks.ORANGE_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.WHITE_TERRACOTTA,
            Blocks.ORANGE_TERRACOTTA, Blocks.TERRACOTTA, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
            Blocks.YELLOW_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE};

    // The pit Babidi's ship stands in: two ledges and a ramp down on the south side.
    private static Build pit(Build b, BlockState sand) {
        int n = 41;
        int[][] h = new int[2 * n + 3][2 * n + 3];
        for (int i = -n - 1; i <= n + 1; i++) {
            for (int k = -n - 1; k <= n + 1; k++) {
                double r = Math.hypot(i, k) + LandNoise.wave(i, k, 42, 3, 702) * 4, n3 = LandNoise.wave(i, k, 9, 2, 703);
                double low = r < 27.5 ? -13 : r < 32 ? -7 : r < 37 ? -1 : 0;
                if (Math.abs(i - .5) < 3.2 + .3 * n3 && k > 17) {
                    low = Math.max(-13, -13 + (k - 24) * .85);
                }
                h[i + n + 1][k + n + 1] = (int) Math.floor(Math.min(-1, low));
            }
        }
        for (int i = -n; i <= n; i++) {
            for (int k = -n; k <= n; k++) {
                if (Math.hypot(i, k) > n) {
                    continue;
                }
                int x = i + n + 1, z = k + n + 1, y = h[x][z];
                int step = y - Math.min(Math.min(h[x - 1][z], h[x + 1][z]), Math.min(h[x][z - 1], h[x][z + 1]));
                double n2 = LandNoise.wave(i, k, 42, 3, 702), n3 = LandNoise.wave(i, k, 9, 2, 703);
                boolean low = Math.hypot(i, k) + n2 * 4 < 30;
                BlockState top = step > 1 ? s(Blocks.RED_SANDSTONE) : low && n3 <= .1 ? s(Blocks.PACKED_MUD) : low ? s(Blocks.RED_SAND) : sand;
                int shift = (int) Math.round(n2 * 2.2) + 7;
                dug(b, i, k, y, top, j -> s(BANDS[Math.floorMod(j + shift, BANDS.length)]), -17);
            }
        }
        return b;
    }

    // Raditz's landing: the crater with its raised rim, scorched in the middle.
    private static Build crater(Build b, BlockState top, BlockState fill) {
        for (int i = -16; i <= 16; i++) {
            for (int k = -16; k <= 16; k++) {
                double r = Math.hypot(i, k);
                if (r >= 16) {
                    continue;
                }
                int h = (int) Math.floor(-1 - 5 * LandNoise.smooth(9, 4, r) + 2.4 * Math.exp(-Math.pow((r - 10.5) / 2.2, 2)));
                BlockState ground = r < 6 && LandNoise.wave(i, k, 9, 2, 703) > 0 ? s(Blocks.BLACKSTONE) : r < 9 ? s(Blocks.COARSE_DIRT) : top;
                dug(b, i, k, h, ground, j -> fill, -10);
            }
        }
        return b;
    }

    // The ground of the Capsule ship that fell, and the furrow it cut coming down.
    private static Build fallen(Build b, BlockState top, BlockState fill) {
        b.plot((i, k) -> {
            double t = Math.max(0, Math.min(1, (i * 12 + k * 24) / 720.));
            return Math.max(0, Math.hypot(i - 12 * t, k - 24 * t) - 18);
        }, -42, -42, 54, 66, 24, top, fill);
        for (int k = 1; k < 34; k++) {
            for (int i = -4; i <= 22; i++) {
                if (Math.abs(i - k * .5) < 4) {
                    dug(b, i, k, (int) Math.floor(-1 - 2 * LandNoise.smooth(34, 6, k)), top, j -> fill, -7);
                }
            }
        }
        return b;
    }

    // Goku's house, Grandpa Gohan's and the yard between them: x and z of two corners (tools/mundo/exporta.py, QUINTAL).
    private static final int[] GOKU_YARD = {-41, -29, 31, 24};

    // The Kame House on its island (Stark 2026-12-31, "PERFEIÇÃO, talinda"): sand, grass, palms and house are the file's; here the
    // room for them and the ground they stand on, down to whatever the sea has there.
    private static Build island(Build b) {
        BlockState air = s(Blocks.AIR), stone = s(Blocks.SANDSTONE);
        for (int i = -56; i <= 56; i++) {
            for (int k = -56; k <= 56; k++) {
                // how far past the water's edge: the same line as kame.py's ilha()
                double d = Math.hypot(i * .92, k) - 33 - LandNoise.wave(i, k, 34, 3, 11) * 5 - LandNoise.wave(i, k, 11, 2, 12) * 1.5;
                if (d >= 16) {
                    continue;
                }
                // a hill of the coast is cut; past the beach only as high as a person walks
                b.puts.add(new Build.Put(new BlockPos(b.x + i, b.y + (d < 2 ? 0 : (int) (d / 2)), b.z + k), air, true));
                for (int j = d > 5 ? -4 - (int) Math.round(1 + 15 * Math.pow((d - 5) / 11, 1.4)) : -9; j >= -22; j--) {
                    b.puts.add(new Build.Put(new BlockPos(b.x + i, b.y + j, b.z + k), stone, false, true));
                }
            }
        }
        return b.template("dragonball/kame_island", 0, 0, 0);
    }

    // The Kame House on its little tropical island (Stark 2026-11-11): a round beach of white sand, the sand going down
    // in a slope under the water so the sea turns light around it, the house (with its own palms) in the middle.
    private static Build kame(Build b) {
        double radius = 19 + b.random.nextDouble() * 2;
        double shelf = 9;
        int r = (int) Math.ceil(radius + shelf);
        b.clearUp(radius + 2, 0, 24);
        BlockState sand = s(Blocks.SAND), sandstone = s(Blocks.SANDSTONE);
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                double angle = Math.atan2(k, i);
                double edge = radius * (1 + 0.08 * Math.sin(3 * angle + 1.3) + 0.05 * Math.sin(5 * angle + 0.4));
                double d = Math.sqrt(i * i + k * k);
                if (d > edge + shelf) {
                    continue;
                }
                // the beach at y -1 (just over the sea), then down under the water past the edge
                int top = d <= edge ? -1 : -2 - (int) Math.round(14 * Math.pow((d - edge) / shelf, 0.8));
                for (int j = top; j >= -18; j--) {
                    b.set(i, j, k, top - j < 3 ? sand : sandstone);
                }
            }
        }
        b.template("dragonball/kame_house", 0, 0, 0);
        return b;
    }

    // The pad to Namek on Capsule Corp's grounds, toward the edge of its lawn.
    private static final int NAMEK_PAD = 34;

    private static Build namekPad(Build b, int at) {
        b.disc(0, -1, at, 2.6, s(Blocks.SMOOTH_STONE));
        b.disc(0, -1, at, 1.6, s(Blocks.LIGHT_BLUE_CONCRETE));
        b.set(0, -1, at, Blocks.SEA_LANTERN);
        for (int[] c : new int[][] {{2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) {
            b.set(c[0], 0, at + c[1], Blocks.END_ROD);
        }
        for (int i = -3; i <= 3; i++) {
            for (int k = -3; k <= 3; k++) {
                for (int j = 0; j < 4; j++) {
                    if (!(Math.abs(i) == 2 && Math.abs(k) == 2 && j == 0)) {
                        b.set(i, j, at + k, Blocks.AIR);
                    }
                }
            }
        }
        return b;
    }

    // The crashed Capsule Corp ship, sunk in a scorched patch with wreckage and smoke around it.
    private static Build wreck(Build b, BlockState sand, BlockState sandstone) {
        // the scorched ground, and under it a mound down to the land or the sea floor (on a coast it hung as a flat
        // platform over the water, Stark's print 2026-11-12)
        b.clearUp(14, 0, 16).foundation(13, 6, sand, sandstone).skirt(13, 18, 0.8, sand, sandstone);
        for (int n = 0; n < 30; n++) {
            double a = b.random.nextDouble() * Math.PI * 2;
            // inside the scorched ground: out to 17 blocks they fell past its edge and hung in the air
            int r = 9 + b.random.nextInt(4);
            int i = (int) Math.round(Math.cos(a) * r), k = (int) Math.round(Math.sin(a) * r);
            BlockState piece = switch (b.random.nextInt(6)) {
                case 0 -> s(Blocks.IRON_BLOCK);
                case 1 -> s(Blocks.WHITE_CONCRETE);
                case 2 -> s(Blocks.LIGHT_GRAY_CONCRETE);
                // a chain lies on the ground like a torn cable (standing up alone it looked hung from nothing)
                case 3 -> s(Blocks.CHAIN).setValue(net.minecraft.world.level.block.ChainBlock.AXIS,
                        b.random.nextBoolean() ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z);
                case 4 -> s(Blocks.IRON_BARS);
                default -> s(Blocks.COARSE_DIRT);
            };
            b.set(i, 0, k, piece);
        }
        for (int[] c : new int[][] {{10, -6}, {-8, 9}, {12, 8}, {-11, -7}}) {
            b.set(c[0], 0, c[1], Blocks.CAMPFIRE);
        }
        return b.template("dragonball/capsule_ship_wreck", 0, 0, 0);
    }

    // Raditz's landing: a scorched crater with cracks running out, the round Saiyan pod in the middle, hatch open.
    private static Build raditz(Build b) {
        b.clearUp(12, 0, 8);
        for (int i = -11; i <= 11; i++) {
            for (int k = -11; k <= 11; k++) {
                double d = Math.sqrt(i * i + k * k);
                if (d > 11) {
                    continue;
                }
                int depth = (int) Math.round(4 * (1 - (d / 11) * (d / 11)));
                for (int j = -depth; j < 0; j++) {
                    b.set(i, j, k, Blocks.AIR);
                }
                b.set(i, -depth - 1, k, b.random.nextInt(3) == 0 ? Blocks.BLACKSTONE : Blocks.COARSE_DIRT);
                for (int j = -depth - 5; j < -depth - 1; j++) {
                    b.set(i, j, k, Blocks.DIRT);
                }
            }
        }
        for (int ray = 0; ray < 11; ray++) {
            double a = ray * Math.PI * 2 / 11 + b.random.nextDouble() * 0.4;
            int length = 12 + b.random.nextInt(10);
            for (int step = 9; step < length; step++) {
                int i = (int) Math.round(Math.cos(a) * step), k = (int) Math.round(Math.sin(a) * step);
                b.set(i, -1, k, b.random.nextInt(4) == 0 ? Blocks.BASALT : Blocks.BLACKSTONE);
            }
        }
        b.ball(0, -3, 0, 2.6, s(Blocks.WHITE_CONCRETE), s(Blocks.LIGHT_GRAY_CONCRETE), s(Blocks.RED_STAINED_GLASS));
        b.set(0, -3, 0, Blocks.AIR).set(0, -2, 0, Blocks.AIR).set(2, -3, 0, Blocks.AIR).set(2, -2, 0, Blocks.AIR);
        b.set(-3, -3, 2, Blocks.CAMPFIRE).set(2, -3, -3, Blocks.CAMPFIRE);
        return b;
    }

    // The Saiyan pod's loot (Stark 2026-11-12: "absurdo não ter um lootzinho aqui", and a scouter would fit): a chest
    // inside the pod, right behind the open hatch so it is seen and reached from outside, filled from
    // loot_table/chests/pod_saiyajin (the scouter always, senzu now and then, metal scraps of the pod). Placed once, when
    // the crater finishes building.
    public static final ResourceKey<LootTable> POD_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "chests/pod_saiyajin"));

    // Inside the pod of a crater site (its floor is one below the build's; the pod's middle is 3 under that floor).
    static BlockPos podChestPos(Site site) {
        if (site.remade()) {
            return new BlockPos(site.x() - 1, site.y() + 1 + POD_Y, site.z() - 1);
        }
        return new BlockPos(site.x() + 1, site.y() - 2, site.z());
    }

    private static void podChest(ServerLevel level, Site site) {
        Data data = data(level);
        if (data.pods.add(id(site))) {
            data.setDirty();
            podChest(level, podChestPos(site), site.remade() ? Direction.SOUTH : Direction.EAST);
        }
    }

    // Craters built before the pod had loot (Stark's worlds): once the chunk is loaded, the chest goes in, only once and
    // only if the spot inside the pod is still empty (a pod someone already broke stays as it is).
    private static void podChestsForOldCraters(ServerLevel level, Data data) {
        for (Site site : data.sites()) {
            if (!RADITZ.equals(site.kind()) || data.pods.contains(id(site)) || !MapPlaces.built(level, id(site))) {
                continue;
            }
            BlockPos pos = podChestPos(site);
            if (!Loaded.at(level, pos)) {
                continue;
            }
            data.pods.add(id(site));
            data.setDirty();
            if (level.getBlockState(pos).isAir()) {
                podChest(level, pos);
            }
        }
    }

    static void podChest(ServerLevel level, BlockPos pos) {
        podChest(level, pos, Direction.EAST);
    }

    private static void podChest(ServerLevel level, BlockPos pos, Direction facing) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, level.random, pos, POD_LOOT);
    }

    // Korin on top of his tower.
    private static void korin(ServerLevel level, Build b, Site site) {
        BlockPos top = site.remade() ? new BlockPos(b.x - 5, b.y + NEW_KORIN_FLOOR, b.z) : new BlockPos(b.x - 8, b.y + KORIN_FLOOR + 1, b.z);
        // once the tower's entities are in (NpcGuard), so the Korin already there is found
        com.starkinhon.battlegroundsmod.npc.NpcGuard.later(level, top, 32, l -> {
            if (!l.getEntities(ModEntities.NPC_KORIN.get(), new AABB(top).inflate(48, 64, 48), e -> e.isAlive()).isEmpty()) {
                return;
            }
            UniverseNpc korin = com.starkinhon.battlegroundsmod.npc.NpcGuard.spawn(l, ModEntities.NPC_KORIN.get(), top,
                    "korin@" + top.getX() + "," + top.getZ());
            if (korin != null) {
                korin.restrictTo(top, 3);
                korin.setCustomName(korin.getType().getDescription());
                korin.setCustomNameVisible(true);
            }
        });
    }

    // The nearest known place of a kind within a radius, or null (the activities: Bulma at Capsule Corp...).
    public static Site near(Level level, String kind, BlockPos from, double radius) {
        if (!(level instanceof ServerLevel server) || server.dimension() != Level.OVERWORLD) {
            return null;
        }
        Site best = null;
        double bestD = radius * radius;
        for (Site site : data(server).sites()) {
            if (!site.kind().equals(kind)) {
                continue;
            }
            double dx = site.x() - from.getX();
            double dz = site.z() - from.getZ();
            if (dx * dx + dz * dz < bestD) {
                bestD = dx * dx + dz * dz;
                best = site;
            }
        }
        return best;
    }

    // Every known place (built or about to be).
    public static List<Site> known(ServerLevel level) {
        return data(level).sites();
    }

    // The nearest spot of a kind, found or not, out to some cells away (from the noise; nothing is generated).
    public static BlockPos locate(ServerLevel level, String kind, BlockPos from, int cells) {
        Site site = near(level, kind, from, Double.MAX_VALUE / 4);
        BlockPos best = site == null ? null : site.pos();
        double bestD = best == null ? Double.MAX_VALUE : best.distSqr(from);
        Site inside = insideNear(level, kind, from);
        if (inside != null && Math.pow(inside.x() - from.getX(), 2) + Math.pow(inside.z() - from.getZ(), 2) < bestD) {
            best = new BlockPos(inside.x(), 0, inside.z());
            bestD = Math.pow(inside.x() - from.getX(), 2) + Math.pow(inside.z() - from.getZ(), 2);
        }
        if (SoulsWorld.land(level) != null && onlyInside(kind)) {
            return best;
        }
        int pcx = Math.floorDiv(from.getX(), CELL);
        int pcz = Math.floorDiv(from.getZ(), CELL);
        for (int cx = pcx - cells; cx <= pcx + cells; cx++) {
            for (int cz = pcz - cells; cz <= pcz + cells; cz++) {
                int[] spot = spot(level, cx, cz);
                double dx = spot[0] - from.getX(), dz = spot[1] - from.getZ();
                if (dx * dx + dz * dz >= bestD) {
                    continue;
                }
                if (kind.equals(kindAt(level, spot[0], spot[1], spot[2]))) {
                    bestD = dx * dx + dz * dz;
                    best = new BlockPos(spot[0], 0, spot[1]);
                }
            }
        }
        return best;
    }

    // The pad of the Sala do Tempo's door on the lookout over a Korin tower (the tower's position from locate, built or not).
    public static BlockPos timeChamberDoor(ServerLevel level, BlockPos karin) {
        Site site = near(level, KARIN, karin, 8);
        if (site == null) {
            site = insideNear(level, KARIN, karin);
        }
        return (site != null ? site : new Site(KARIN, karin.getX(), 0, karin.getZ(), 2)).chamberPad();
    }

    // The pad to Namek of the nearest Capsule Corp, for the path's arrow (null: none within cells).
    public static BlockPos namekPad(ServerLevel level, BlockPos from, int cells) {
        BlockPos at = locate(level, CAPSULE, from, cells);
        if (at == null) {
            return null;
        }
        Site site = near(level, CAPSULE, at, 8);
        return at.offset(0, 0, site != null && !site.remade() ? NAMEK_PAD : NEW_NAMEK_PAD);
    }

    // The pad in front of the Time Chamber's door of a lookout near this spot (world/TimeChamber), or null.
    public static BlockPos doorPadNear(ServerLevel level, BlockPos from) {
        Site karin = near(level, KARIN, from.offset(0, 0, LOOKOUT_OFFSET), 140);
        return karin == null ? null : karin.chamberPad();
    }

    private static Data data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null),
                "soulsbattlegrounds_sites");
    }

    public static final class Data extends SavedData {
        final Map<String, String> cells = new HashMap<>();
        // Craters whose pod already got its chest (so a looted, broken chest never comes back).
        final Set<String> pods = new HashSet<>();
        boolean restored;

        static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data data = new Data();
            CompoundTag cells = tag.getCompound("cells");
            for (String key : cells.getAllKeys()) {
                data.cells.put(key, cells.getString(key));
            }
            ListTag pods = tag.getList("pods", Tag.TAG_STRING);
            for (int i = 0; i < pods.size(); i++) {
                data.pods.add(pods.getString(i));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            CompoundTag cells = new CompoundTag();
            this.cells.forEach(cells::putString);
            tag.put("cells", cells);
            ListTag pods = new ListTag();
            for (String pod : this.pods) {
                pods.add(StringTag.valueOf(pod));
            }
            tag.put("pods", pods);
            return tag;
        }

        List<Site> sites() {
            List<Site> list = new ArrayList<>();
            for (String entry : cells.values()) {
                String[] parts = entry.split(" ");
                if (parts.length == 4 || parts.length == 5) {
                    try {
                        list.add(new Site(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]),
                                parts.length == 5 ? Integer.parseInt(parts[4]) : 0));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            return list;
        }
    }
}
