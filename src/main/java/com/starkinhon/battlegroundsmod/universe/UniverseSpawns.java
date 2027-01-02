// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.List;

import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.challenge.Universes;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.world.Loaded;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The universe's own enemies around each player in a universe world, day and night (Stark, 2026-11-10: they only showed
// up at night). The vanilla spawner puts them in the monster pool with zombies, skeletons and creepers (about 500 of
// weight against their 30), so by day almost nothing came. Here every few seconds a group of one of the universe's
// mobs comes in 24-48 blocks from the player while there are few of them nearby; and half of the vanilla night
// monsters are dropped inside the universes, so the world feels like that universe.
public final class UniverseSpawns {
    private static final int INTERVAL = 100;
    private static final int NEARBY_CAP = 6;
    private static final double NEARBY_RADIUS = 64;
    private static final int MIN_DIST = 24;
    private static final int MAX_DIST = 48;
    private static final float VANILLA_KEPT = 0.5f;
    private static final int EARTH_MIN_DIST = 24;
    private static final int EARTH_MAX_DIST = 52;

    private UniverseSpawns() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(UniverseSpawns::onServerTick);
        NeoForge.EVENT_BUS.addListener(UniverseSpawns::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(UniverseSpawns::onFinalizeAny);
        NeoForge.EVENT_BUS.addListener(UniverseSpawns::onSleepFinished);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % INTERVAL != 0 || !Progression.on(event.getServer())) {
            return;
        }
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            vez(player);
        }
    }

    // One try around this player.
    static void vez(ServerPlayer player) {
        // the introduction's scenes (Shibuya's real streets in its last act) bring no creatures of their own
        if (player.isSpectator() || !player.isAlive() || com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        String id = UniverseBiomes.universeAt(level, player.blockPosition());
        ChallengeSpec.Universe universe = id == null ? null : ChallengeSpec.get().universe(id);
        if (universe == null || universe.mobs() == null || universe.mobs().isEmpty()) {
            return;
        }
        if (NarutoWorld.UNIVERSE.equals(id) && level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            // The Naruto biomes have their own creatures, each in its biome (NarutoMobSpawns).
            NarutoMobSpawns.tick(level, player);
            return;
        }
        if (JujutsuWorld.UNIVERSE.equals(id) && level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            // The Jujutsu biomes have their own curses, each in its biome (JjMobSpawns), in place of the old common
            // enemies.
            JjMobSpawns.tick(level, player);
            return;
        }
        List<String> mobs = universe.mobs();
        if (DragonBallWorld.UNIVERSE.equals(id)) {
            if (com.starkinhon.battlegroundsmod.world.DragonBallPlaces.onNamek(player)) {
                spawnNamek(level, player);
                spawnNamekians(level, player);
            } else {
                spawnEarth(level, player);
                DbCreatureSpawns.tick(level, player);
                if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
                    skyLife(level, player);
                }
            }
            return;
        }
        AABB around = player.getBoundingBox().inflate(NEARBY_RADIUS);
        List<String> pool = mobs;
        int nearby = level.getEntitiesOfClass(SoulBoss.class, around, mob -> pool.contains(mob.bossId())).size();
        if (nearby < NEARBY_CAP && Bandos.cabe(level, player)) {
            spawnGroup(level, player, mobs);
        }
    }

    private static void spawnGroup(ServerLevel level, ServerPlayer player, List<String> mobs) {
        RandomSource random = level.getRandom();
        String id = mobs.get(random.nextInt(mobs.size()));
        EntityType<?> type = Bandos.tipo(id);
        if (type == null) {
            return;
        }
        double angle = random.nextDouble() * Math.PI * 2;
        int dist = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
        int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
        int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
        if (com.starkinhon.battlegroundsmod.animal.luta.Fichas.tem(id)) {
            Bandos.poe(level, id, x, z, Bandos.quantos(id, random), (px, pz) -> ground(level, px, pz));
            return;
        }
        int count = 1 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            BlockPos pos = ground(level, x + random.nextInt(5) - 2, z + random.nextInt(5) - 2);
            if (pos != null) {
                type.spawn(level, pos, MobSpawnType.EVENT);
            }
        }
    }

    // The Earth's enemies by region (Stark 2026-11-10): each kind of ground has its own. Since the remake (Stark 2027-01-01)
    // each lives in one place: before, the same dinosaur came in five. A band is picked for the spot it lands on.

    // In the normal overworld (Stark 2026-11-11: o universo virou biomas): by the Dragon Ball biome of the spot. The
    // pirates by the sea, the Saibamen and bandits in the red desert, the Red Ribbon and the yeti in the peaks, the
    // dinosaurs and Saibamen in the green lands. Null outside the Dragon Ball biomes.
    static List<String> earthMobs(ServerLevel level, int x, int z) {
        if (level.getChunkSource().getGenerator() instanceof com.starkinhon.battlegroundsmod.world.MapChunkGenerator) {
            return earthMobs(x, z);
        }
        if (!Loaded.at(level, x, z)) {
            return null;
        }
        var biome = level.getBiome(new BlockPos(x, level.getSeaLevel(), z));
        if (!DragonBallWorld.UNIVERSE.equals(UniverseBiomes.universeOf(biome))) {
            return null;
        }
        // around the wrecked Saiyan ship (Stark 2026-11-12, mobs-db: "em volta das naves"): Freeza's soldiers
        if (com.starkinhon.battlegroundsmod.world.WorldSites.near(level, com.starkinhon.battlegroundsmod.world.WorldSites.WRECK,
                new BlockPos(x, 0, z), 60) != null) {
            return List.of("soldado_freeza");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.DESERTO_VERMELHO)) {
            // (the Saibamen too: a mission of Gohan's sends the player here for them)
            return List.of("bandido_deserto", "bandido_deserto", "dino_chifrudo", "saibaman");
        }
        // Korin's tower (Stark 2026-11-11): Bora guards it (DbCreatureSpawns), no dinosaurs around; the Red Ribbon still
        // comes after the dragon ball there
        if (com.starkinhon.battlegroundsmod.world.WorldSites.near(level, com.starkinhon.battlegroundsmod.world.WorldSites.KARIN,
                new BlockPos(x, 0, z), 90) != null) {
            return List.of("soldado_red_ribbon");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.MONTANHAS_PAOZU)) {
            // Goku's mountains: the sabertooth by the rivers, and the Bear Thieves, who hunt at night (Stark 2026-11-11)
            return level.isDay() ? List.of("tigre_sabre", "tigre_sabre", "ladrao_urso") : List.of("ladrao_urso", "ladrao_urso", "tigre_sabre");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.NORTE_GELADO)) {
            // the frozen north: the yeti and the Red Ribbon (its Muscle Tower stood in the snow)
            // only the yeti (Stark 2026-11-11)
            return List.of("yeti");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.MAR_DO_SUL)) {
            // the islands and the ships' decks: the pirates' sea
            return List.of("pirata");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.TERRA_SAGRADA)) {
            return List.of("soldado_red_ribbon");
        }
        if (biome.is(com.starkinhon.battlegroundsmod.world.ModWorldgen.PICOS_DO_DRAGAO)) {
            // Gero's androids wander the peaks, and the pterodactyls dive from them
            return List.of("pterodactilo", "pterodactilo", "androide_gero");
        }
        return List.of("raptor", "raptor", "tiranossauro", "saibaman", "soldado_red_ribbon", "soldado_red_ribbon");
    }

    static List<String> earthMobs(int x, int z) {
        double rx = x - com.starkinhon.battlegroundsmod.world.DragonBallPlaces.RED_RIBBON_X;
        double rz = z - com.starkinhon.battlegroundsmod.world.DragonBallPlaces.RED_RIBBON_Z;
        if (rx * rx + rz * rz < 90 * 90) {
            return List.of("soldado_red_ribbon");
        }
        com.starkinhon.battlegroundsmod.world.WorldMap map = com.starkinhon.battlegroundsmod.world.WorldMap.get(
                com.starkinhon.battlegroundsmod.world.DragonBallPlaces.MAP);
        int kind = map.kind(x, z);
        if (kind == com.starkinhon.battlegroundsmod.world.WorldMap.SAND || map.landSize(x, z) < ISLAND) {
            return List.of("pirata");
        }
        // Each enemy only in its own region (Stark's test 2026-11-10: Saibamen are the desert's, not Capsule Corp's)
        return switch (kind) {
            case com.starkinhon.battlegroundsmod.world.WorldMap.SNOW -> List.of("soldado_red_ribbon", "soldado_red_ribbon", "yeti");
            case com.starkinhon.battlegroundsmod.world.WorldMap.DESERT, com.starkinhon.battlegroundsmod.world.WorldMap.CANYON,
                    com.starkinhon.battlegroundsmod.world.WorldMap.REDROCK, com.starkinhon.battlegroundsmod.world.WorldMap.CRATER,
                    com.starkinhon.battlegroundsmod.world.WorldMap.LAVA -> List.of("saibaman", "bandido_deserto", "dino_chifrudo");
            default -> List.of("raptor", "raptor", "tiranossauro", "soldado_red_ribbon");
        };
    }

    // Land smaller than this (in columns) is an island: everything but the big continent.
    private static final int ISLAND = 100_000;

    private static void spawnEarth(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.getRandom();
        if (!Bandos.sorte(level) || !Bandos.cabe(level, player)) {
            return;
        }
        // A few spots per try: outside the desert most single spots failed (water by the islands, trees, the houses) and
        // almost nothing came (Stark's test 2026-11-10, the desert was right).
        for (int attempt = 0; attempt < 5; attempt++) {
            if (spawnEarthAt(level, player, random)) {
                return;
            }
        }
    }

    private static boolean spawnEarthAt(ServerLevel level, ServerPlayer player, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2;
        int dist = EARTH_MIN_DIST + random.nextInt(EARTH_MAX_DIST - EARTH_MIN_DIST + 1);
        int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
        int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
        boolean drawn = level.getChunkSource().getGenerator() instanceof com.starkinhon.battlegroundsmod.world.MapChunkGenerator;
        if (drawn && com.starkinhon.battlegroundsmod.world.DragonBallPlaces.safe(x, z)) {
            return false;
        }
        if (!Loaded.at(level, x, z)) {
            return false;
        }
        List<String> mobs = earthMobs(level, x, z);
        if (mobs == null) {
            return false;
        }
        // (not in the frozen north, whose ground is ice over the sea, nor by the rivers of Goku's mountains)
        boolean rio = mobs.contains("yeti") && !drawn || mobs.contains("tigre_sabre");
        if (!drawn && !rio && nearWater(level, new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z))) {
            // the shore of a Dragon Ball biome: pirates
            mobs = List.of("pirata");
        }
        String id = mobs.get(random.nextInt(mobs.size()));
        // the pirates live by the sea; the rest keep off it
        boolean shore = rio || "pirata".equals(id), voa = "pterodactilo".equals(id);
        return Bandos.poe(level, id, x, z, Bandos.quantos(id, random), (px, pz) -> {
            BlockPos pos = ground(level, px, pz);
            return pos == null || !shore && nearWater(level, pos) ? null : voa ? pos.above(5) : pos;
        });
    }

    // Pterodactyls circling high over the Dragon Ball biomes (Stark 2026-11-11), two to four in sight, in pairs or
    // threes (mobs-db 2026-11-12).
    private static void skyLife(ServerLevel level, ServerPlayer player) {
        int near = level.getEntitiesOfClass(com.starkinhon.battlegroundsmod.animal.dbmob.DbMob.class,
                player.getBoundingBox().inflate(96, 128, 96), m -> "pterodactilo".equals(m.id())).size();
        RandomSource random = level.getRandom();
        if (near >= 2 + random.nextInt(3)) {
            return;
        }
        double angle = random.nextDouble() * Math.PI * 2;
        int dist = 30 + random.nextInt(35);
        int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
        int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
        if (!Loaded.at(level, x, z) || !DragonBallWorld.UNIVERSE.equals(UniverseBiomes.universeAt(level, new BlockPos(x, 64, z)))) {
            return;
        }
        // none over the Norte Gelado (Stark 2026-11-11: only the yeti lives there)
        if (level.getBiome(new BlockPos(x, 64, z)).is(com.starkinhon.battlegroundsmod.world.ModWorldgen.NORTE_GELADO)
                || level.getBiome(player.blockPosition()).is(com.starkinhon.battlegroundsmod.world.ModWorldgen.NORTE_GELADO)) {
            return;
        }
        int y = Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), player.getBlockY()) + 24 + random.nextInt(18);
        y = Math.min(y, level.getMaxBuildHeight() - 8);
        int n = Math.min(2 + random.nextInt(2), 4 - near);
        for (int i = 0; i < n; i++) {
            com.starkinhon.battlegroundsmod.ModEntities.PTERODACTILO.get().spawn(level, new BlockPos(x + random.nextInt(7) - 3, y + random.nextInt(4),
                    z + random.nextInt(7) - 3), MobSpawnType.EVENT);
        }
    }

    // Freeza's soldiers on Namek (its own dimension now): a squad on dry ground around the player.
    private static void spawnNamek(ServerLevel level, ServerPlayer player) {
        // twice as many at night (Stark 2026-11-11)
        boolean day = level.getServer().overworld().isDay();
        if ((Bandos.teste || level.getRandom().nextInt(day ? 3 : 2) == 0) && Bandos.cabe(level, player, day)) {
            groupOn(level, player, "soldado_freeza", Bandos.quantos("soldado_freeza", level.getRandom()));
        }
    }

    // The Namekians (Stark 2026-11-11): by day groups of 2 to 4 walk Namek's islands; at night they stay home.
    private static void spawnNamekians(ServerLevel level, ServerPlayer player) {
        if (!level.getServer().overworld().isDay() || level.getRandom().nextInt(3) != 0) {
            return;
        }
        int nearby = level.getEntitiesOfClass(com.starkinhon.battlegroundsmod.animal.db.Namekiano.class,
                player.getBoundingBox().inflate(NEARBY_RADIUS)).size();
        if (nearby >= 6) {
            return;
        }
        groupOn(level, player, "namekiano", 2 + level.getRandom().nextInt(2));
    }

    // A band of these on dry ground 24-48 blocks from the player, trying a few spots (Namek is islands: most are water).
    private static void groupOn(ServerLevel level, ServerPlayer player, String id, int count) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int dist = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            BlockPos first = ground(level, x, z);
            if (first != null && !nearWater(level, first, 2) && Bandos.poe(level, id, x, z, count, (px, pz) -> {
                BlockPos pos = ground(level, px, pz);
                return pos == null || nearWater(level, pos, 2) ? null : pos;
            })) {
                return;
            }
        }
    }

    private static boolean nearWater(ServerLevel level, BlockPos pos) {
        return nearWater(level, pos, 4);
    }

    static boolean nearWater(ServerLevel level, BlockPos pos, int r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx += 2) {
            for (int dz = -r; dz <= r; dz += 2) {
                if (!Loaded.at(level, pos.getX() + dx, pos.getZ() + dz)) {
                    return true; // not known yet: nobody comes there now
                }
                for (int dy = -2; dy <= 0; dy++) {
                    if (!level.getFluidState(p.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz)).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // A dry spot on top of solid ground in a loaded chunk, or null. The spot and the one above only need to be free to
    // walk through (Stark 2026-11-12: no new mob anywhere): grass, ferns, flowers and a thin snow layer are fine. Asking
    // for pure air there failed almost every green or snowy column, so only the desert ever got its mobs.
    static BlockPos ground(ServerLevel level, int x, int z) {
        if (!Loaded.at(level, x, z) || inStructure(level, x, z)) {
            return null;
        }
        if (com.starkinhon.battlegroundsmod.world.Lugar.at(level, x, z) != null) {
            // among the ruins: in the street or inside a house, never on its roof
            return landGround(level, x, z);
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        BlockPos below = pos.below();
        net.minecraft.world.level.block.state.BlockState under = level.getBlockState(below);
        // a snow layer of any depth is ground too: the mob stands on top of it
        boolean snow = under.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock;
        if (y <= level.getMinBuildHeight() || !under.getFluidState().isEmpty()
                || !(snow || under.isFaceSturdy(level, below, net.minecraft.core.Direction.UP))
                || !walkable(level, pos) || !walkable(level, pos.above())) {
            return null;
        }
        return pos;
    }

    // Like ground, but on the land itself under anything built over it (Stark 2026-12-04: the Tower Guardians around
    // Korin's tower spawned up on Kami's lookout, the heightmap's top there): the first standing spot near the terrain's
    // own height (from the noise), so a platform, roof or bridge above never counts.
    static BlockPos landGround(ServerLevel level, int x, int z) {
        return !Loaded.at(level, x, z) || inStructure(level, x, z) ? null : landSpot(level, x, z, 8);
    }

    // reach: how far over or under the terrain's own height
    private static BlockPos landSpot(ServerLevel level, int x, int z, int reach) {
        var source = level.getChunkSource();
        long seed = level.getSeed();
        int land = com.starkinhon.battlegroundsmod.world.TerrainHeight.at(source.getGenerator(), level, source.randomState(),
                (int) (seed ^ (seed >>> 32)), x, z);
        for (int d = 0; d <= reach; d++) {
            for (int y : d == 0 ? new int[] {land} : new int[] {land + d, land - d}) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockPos below = pos.below();
                net.minecraft.world.level.block.state.BlockState under = level.getBlockState(below);
                boolean snow = under.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock;
                if (y > level.getMinBuildHeight() && under.getFluidState().isEmpty()
                        && (snow || under.isFaceSturdy(level, below, net.minecraft.core.Direction.UP))
                        && walkable(level, pos) && walkable(level, pos.above()) && level.getFluidState(pos).isEmpty()) {
                    return pos;
                }
            }
        }
        return null;
    }

    // A spot for a SubAlma out in the world: also in the streets of a biome's great place, which the enemies leave alone (Stark
    // 2027-01-02), but not where a mission is, nor in a house or on a roof. Null when there is none here.
    static BlockPos soulGround(ServerLevel level, int x, int z) {
        if (!Loaded.at(level, x, z)) {
            return null;
        }
        // in Shibuya the top of a column is often a roof
        int[] o = com.starkinhon.battlegroundsmod.world.ShibuyaCity.origin(level, x, z);
        if (o != null && Math.abs(x - o[0]) < 335 && Math.abs(z - o[2]) < 335) {
            BlockPos street = ground(level, x, z);
            return street != null && street.getY() < o[1] + 7 ? street : null;
        }
        com.starkinhon.battlegroundsmod.world.Lugar place = com.starkinhon.battlegroundsmod.world.Lugar.at(level, x, z);
        if (place == null || place.side() || place.loose() || !quiet(level, x, z)) {
            return ground(level, x, z);
        }
        // (near the ground itself: farther up is a low roof)
        BlockPos pos = onSite(level, x, z) ? null : landSpot(level, x, z, 3);
        return pos != null && level.canSeeSky(pos) ? pos : null;
    }

    // For a master by his place (MasterTraining): the nearest column around x, z whose ground at the terrain's own height
    // is natural (grass, dirt, sand, stone, snow), never a stairway, roof or wall of the place (Stark 2026-12-04, second
    // audit: the heightmap's top put the Pico's Jiraiya up on its stair). Null when none within the radius.
    static BlockPos naturalNear(ServerLevel level, int x, int z, int radius) {
        var source = level.getChunkSource();
        long seed = level.getSeed();
        for (int r = 0; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || !Loaded.at(level, x + dx, z + dz)) {
                        continue;
                    }
                    int cx = x + dx, cz = z + dz;
                    int land = com.starkinhon.battlegroundsmod.world.TerrainHeight.at(source.getGenerator(), level, source.randomState(),
                            (int) (seed ^ (seed >>> 32)), cx, cz);
                    for (int d = 0; d <= 4; d++) {
                        for (int y : d == 0 ? new int[] {land} : new int[] {land + d, land - d}) {
                            BlockPos pos = new BlockPos(cx, y, cz);
                            net.minecraft.world.level.block.state.BlockState under = level.getBlockState(pos.below());
                            if (y > level.getMinBuildHeight() + 1 && level.getFluidState(pos).isEmpty()
                                    && (under.is(net.minecraft.tags.BlockTags.DIRT) || under.is(net.minecraft.tags.BlockTags.SAND)
                                            || under.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                                            || under.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK))
                                    && walkable(level, pos) && walkable(level, pos.above())) {
                                return pos;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    // Inside a mission's or a special place (Stark 2026-11-13: pirates in the Kame House, dinosaurs in Goku's house, a
    // crowd in the bell test): no creature of the world comes in there. The missions bring their own enemies.
    public static boolean inStructure(ServerLevel level, int x, int z) {
        return quiet(level, x, z) || onSite(level, x, z);
    }

    private static boolean onSite(ServerLevel level, int x, int z) {
        if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            for (com.starkinhon.battlegroundsmod.world.WorldSites.Site s : com.starkinhon.battlegroundsmod.world.WorldSites.known(level)) {
                int r = structureRadius(s.kind());
                double dx = s.x() - x, dz = s.z() - z;
                if (dx * dx + dz * dz < r * r) {
                    return true;
                }
            }
        }
        return com.starkinhon.battlegroundsmod.world.NarutoSites.near(level, null, new BlockPos(x, 0, z), 80) != null
                || JujutsuActivities.site(level, new BlockPos(x, 0, z)) != null;
    }

    // The places made from zero in the middle of each biome (Lugar): the ones people live in have no enemies at all; these are wild
    // or in ruins, and only their ground for a fight is kept free.
    private static final java.util.Set<String> WILD = java.util.Set.of("deserto", "picos", "morte", "vale", "colonia", "aldeia", "negra", "jogo", "dagon", "hanami");

    private static boolean quiet(ServerLevel level, int x, int z) {
        com.starkinhon.battlegroundsmod.world.Lugar place = com.starkinhon.battlegroundsmod.world.Lugar.at(level, x, z);
        if (place == null) {
            return false;
        }
        // (Hanami's by day keeps the bands to its edge)
        return !WILD.contains(place.name) || com.starkinhon.battlegroundsmod.world.Lugar.arena(level, x, z, "hanami".equals(place.name) && level.isDay() ? 110 : 36);
    }

    // How far around a Dragon Ball place nothing spawns: its footprint and a margin. Korin's tower is thin (Bora guards
    // it from 16 blocks out) and Kami's lookout floats in the sky.
    private static int structureRadius(String kind) {
        return switch (kind) {
            case com.starkinhon.battlegroundsmod.world.WorldSites.KARIN -> 12;
            case com.starkinhon.battlegroundsmod.world.WorldSites.LOOKOUT -> 0;
            // Freeza's soldiers camp around the crashed ship (earthMobs), just not on it
            case com.starkinhon.battlegroundsmod.world.WorldSites.WRECK -> 30;
            case com.starkinhon.battlegroundsmod.world.WorldSites.CAPSULE, com.starkinhon.battlegroundsmod.world.WorldSites.BABIDI -> 90;
            // past the spawner's reach from a player standing in the middle (24-52 blocks), so nothing comes walking in
            default -> 80;
        };
    }

    private static boolean walkable(ServerLevel level, BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
    }

    // A bed in a universe world: vanilla sets the morning on the sleeping level, but the universes read the
    // overworld's clock and ignore that (Stark's test 2026-11-10: slept and it stayed night). Move the overworld's.
    private static void onSleepFinished(net.neoforged.neoforge.event.level.SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || Universes.universeOf(level.dimension()) == null) {
            return;
        }
        ServerLevel overworld = level.getServer().overworld();
        if (overworld != level) {
            overworld.setDayTime(event.getNewTime());
        }
    }

    private static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getEntity() instanceof Monster)
                || event.getEntity() instanceof SoulBoss
                || event.getEntity().getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        String universe = UniverseBiomes.universeAt(level, event.getEntity().blockPosition());
        if (universe != null && Progression.on(level.getServer())
                && (DragonBallWorld.UNIVERSE.equals(universe) || level.getRandom().nextFloat() >= VANILLA_KEPT)) {
            event.setSpawnCancelled(true);
        }
    }

    // In the Dragon Ball worlds nothing comes from the vanilla spawner (Stark's test 2026-11-10: zombies, spiders and
    // skeletons by the dozen at night, inside Capsule Corp, plus the overworld Fighters and its own enemies spawned
    // the vanilla way on top of these): only this class's spawns, and the challenge characters (rare, by their rules).
    private static void onFinalizeAny(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL && event.getSpawnType() != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        if (event.getEntity().getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        if (inStructure(level, event.getEntity().getBlockX(), event.getEntity().getBlockZ())) {
            event.setSpawnCancelled(true);
            return;
        }
        if (!DragonBallWorld.UNIVERSE.equals(UniverseBiomes.universeAt(level, event.getEntity().blockPosition())) || !Progression.on(level.getServer())) {
            return;
        }
        if (event.getEntity() instanceof SoulBoss boss && ChallengeSpec.get().universeOf(boss.bossId()) != null) {
            return;
        }
        event.setSpawnCancelled(true);
    }
}
