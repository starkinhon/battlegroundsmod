// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.animal.jjmob.JjMob;
import com.starkinhon.battlegroundsmod.world.Loaded;
import com.starkinhon.battlegroundsmod.world.ModWorldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

// The Jujutsu biomes' curses out in the world (Stark 2026-11-14, preview tools/mobs/jjmobs approved: "porta"), each
// biome with its own, replacing the old Maldição Menor, Maldição de Grau 2 and Feiticeiro Renegado there: the flies in
// swarms, the big heads and the transfigured in Shibuya's cursed buildings, and the cursed train in its tunnel; the worms, the
// trees of eyes and the womb in the Floresta Negra, and at night the Rastejante; the straw corpses, the kitsune and the
// bells in the Templos; the scarecrows, the Okiku and, at night, the Kuchisake in the Aldeia; the fish in schools in the
// air, the crabs on the shore, the embryos and the drowned in the Mar de Dagon; the sprouts, the boars and the
// guardian in Hanami; the burning insects, the little volcanoes and the golem in the Terras do Jogo; the paper
// lanterns (more at night), the Mechamaru and the oni in Kyoto; the larvae, the players of the Jogo do Abate (with
// their points) and the loose curse in the Colônia, where every player also gets a Kogane.
// Every 5 s for each player in a Jujutsu biome of the overworld: a group comes in 24-48 blocks away, in the biome it
// belongs to, while there are few of them around (fewer by day). The big ones (the train, the Rastejante, the womb)
// at most one near.
final class JjMobSpawns {
    private static final int MIN_DIST = 24;
    private static final int MAX_DIST = 48;

    private JjMobSpawns() {
    }

    private record Entry(String id, int weight, Place place) {
    }

    private enum Place {
        GROUND,
        AIR,
        SHORE,
        // Shibuya (Stark 2026-11-19: "os prédios roxos... é para as maldições estarem neles, não pelas ruas"): on the
        // floors of the cursed buildings (the abandoned floor every 4 storeys, under the purple smoke)
        CURSED,
        // the city made anew (world/ShibuyaCity): its roofs and the woods around by day, the streets too by night
        CITY,
        // the cursed train in the metro's cursed tunnel (the stained west one), only when the player is down there
        TUNNEL
    }

    private static Entry e(String id, int weight) {
        return new Entry("jj_" + id, weight, Place.GROUND);
    }

    private static Entry e(String id, int weight, Place place) {
        return new Entry("jj_" + id, weight, place);
    }

    private static List<Entry> table(ServerLevel level, Holder<Biome> biome, boolean under, boolean old) {
        boolean day = level.isDay();
        List<Entry> list = new ArrayList<>();
        if (biome.is(ModWorldgen.SHIBUYA)) {
            Place where = old ? Place.CURSED : Place.CITY;
            if (under) {
                if (old) {
                    list.add(e("metro", 1, Place.TUNNEL));
                }
            } else {
                list.add(e("mosca", 5, where));
                list.add(e("gafanhoto", 3, where));
                list.add(e("transfigurado", day ? 3 : 5, where));
            }
        } else if (biome.is(ModWorldgen.FLORESTA_NEGRA)) {
            list.add(e("verme", 4));
            list.add(e("olhos", 3));
            list.add(e("utero", 1));
        } else if (biome.is(ModWorldgen.TEMPLOS_ANTIGOS)) {
            list.add(e("boneco", 3));
            list.add(e("kitsune", 4));
            list.add(e("variola", 2));
        } else if (biome.is(ModWorldgen.ALDEIA_AMALDICOADA)) {
            list.add(e("espantalho", 4));
            list.add(e("kuchisake", day ? 1 : 3));
        } else if (biome.is(ModWorldgen.MAR_DE_DAGON)) {
            list.add(e("peixe", 4, Place.AIR));
            list.add(e("caranguejo", 4, Place.SHORE));
            list.add(e("embriao", 2, Place.SHORE));
        } else if (biome.is(ModWorldgen.FLORESTA_DE_HANAMI)) {
            list.add(e("broto", 4));
            list.add(e("guardiao", 1));
        } else if (biome.is(ModWorldgen.TERRAS_DO_JOGO)) {
            list.add(e("inseto", 4, Place.AIR));
            list.add(e("vulcaozinho", 3));
            list.add(e("golem", 1));
        } else if (biome.is(ModWorldgen.OUTONO_DE_KYOTO)) {
            list.add(e("lanterna", day ? 1 : 4, Place.AIR));
            list.add(e("mechamaru", 3));
            list.add(e("oni", 2));
        } else if (biome.is(ModWorldgen.COLONIA_DO_JOGO_DO_ABATE)) {
            list.add(e("barata", 4));
            list.add(e("abate", 5));
            list.add(e("portador", 1));
        }
        return list;
    }

    static void tick(ServerLevel level, ServerPlayer player) {
        if (level.getBiome(player.blockPosition()).is(ModWorldgen.COLONIA_DO_JOGO_DO_ABATE)) {
            JjMob.kogane(level, player);
        }
        RandomSource random = level.getRandom();
        if (random.nextInt(level.isDay() ? 3 : 2) != 0 || !Bandos.cabe(level, player)) {
            return;
        }
        for (int attempt = 0; attempt < 4; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int dist = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            BlockPos column = new BlockPos(x, level.getSeaLevel(), z);
            if (!Loaded.at(level, column)) {
                continue;
            }
            Holder<Biome> biome = level.getBiome(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column));
            boolean under = player.getY() < level.getSeaLevel() - 3;
            boolean old = biome.is(ModWorldgen.SHIBUYA) && com.starkinhon.battlegroundsmod.world.ShibuyaCity.old(level, x, z);
            Entry pick = pick(table(level, biome, under, old), random);
            if (pick == null) {
                continue;
            }
            if (pick.place() == Place.CURSED || pick.place() == Place.TUNNEL) {
                // a column that has the spot (a random one rarely does): looked for around the player
                int[] col = findColumn(level, player, pick.place(), random);
                if (col == null) {
                    continue;
                }
                x = col[0];
                z = col[1];
            }
            // (deep under the city the biome may be a cave's: the tunnel's train keeps to its tunnel instead)
            ResourceKey<Biome> key = pick.place() == Place.TUNNEL ? null : biome.unwrapKey().orElse(null);
            int[] andar = {Integer.MIN_VALUE};
            if (Bandos.poe(level, pick.id(), x, z, Bandos.quantos(pick.id(), random), (px, pz) -> {
                BlockPos pos = place(level, pick.place(), px, pz);
                if (pos == null || key != null && !level.getBiome(pos).is(key)) {
                    return null;
                }
                // the whole band on the same floor
                if (andar[0] != Integer.MIN_VALUE && Math.abs(pos.getY() - andar[0]) > 4) {
                    return null;
                }
                andar[0] = pos.getY();
                return pos;
            })) {
                return;
            }
        }
    }

    private static Entry pick(List<Entry> table, RandomSource random) {
        int total = 0;
        for (Entry e : table) {
            total += e.weight();
        }
        if (total <= 0) {
            return null;
        }
        int r = random.nextInt(total);
        for (Entry e : table) {
            r -= e.weight();
            if (r < 0) {
                return e;
            }
        }
        return null;
    }

    private static BlockPos place(ServerLevel level, Place place, int x, int z) {
        if (place == Place.CURSED) {
            return UniverseSpawns.inStructure(level, x, z) ? null : cursedSpot(level, x, z, level.getRandom());
        }
        if (place == Place.TUNNEL) {
            return tunnelSpot(level, x, z);
        }
        BlockPos ground = UniverseSpawns.ground(level, x, z);
        if (ground == null) {
            return null;
        }
        if (place == Place.CITY && level.isDay()) {
            int[] o = com.starkinhon.battlegroundsmod.world.ShibuyaCity.origin(level, x, z);
            if (o != null && Math.abs(x - o[0]) < 335 && Math.abs(z - o[2]) < 335 && ground.getY() < o[1] + 7) {
                return null;
            }
        }
        switch (place) {
            case AIR -> {
                // a little over the ground (the flies, the fish of Dagon, the lanterns float low)
                BlockPos up = ground.above(2);
                return level.getBlockState(up).isAir() && level.getBlockState(up.above()).isAir() ? up : null;
            }
            case SHORE -> {
                for (BlockPos p : BlockPos.betweenClosed(ground.offset(-4, -2, -4), ground.offset(4, 0, 4))) {
                    if (!level.getFluidState(p).isEmpty()) {
                        return ground;
                    }
                }
                return null;
            }
            default -> {
                return ground;
            }
        }
    }

    private static int[] findColumn(ServerLevel level, ServerPlayer player, Place place, RandomSource random) {
        for (int k = 0; k < 24; k++) {
            int x, z;
            if (place == Place.TUNNEL) {
                // along the tunnel the player is in (the tracks run along x, 16 wide)
                int d = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
                x = player.getBlockX() + (random.nextBoolean() ? d : -d);
                z = player.getBlockZ() + random.nextInt(19) - 9;
            } else {
                double angle = random.nextDouble() * Math.PI * 2;
                int d = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
                x = player.getBlockX() + (int) Math.round(Math.cos(angle) * d);
                z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * d);
            }
            if (!Loaded.at(level, x, z) || UniverseSpawns.inStructure(level, x, z)) {
                continue;
            }
            if ((place == Place.TUNNEL ? tunnelSpot(level, x, z) : cursedSpot(level, x, z, random)) != null) {
                return new int[] {x, z};
            }
        }
        return null;
    }

    // a spot on an abandoned floor of a cursed building in this column (a random one of its floors), 3 free above
    private static BlockPos cursedSpot(ServerLevel level, int x, int z, RandomSource random) {
        List<BlockPos> floors = new ArrayList<>();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int y0 = level.getSeaLevel() + 2, y1 = Math.min(level.getMaxBuildHeight() - 4, level.getSeaLevel() + 120);
        for (int y = y0; y <= y1; y++) {
            if (!level.getBlockState(m.set(x, y, z)).is(com.starkinhon.battlegroundsmod.JujutsuBlocks.ABANDONED_FLOOR.get())) {
                continue;
            }
            if (level.getBlockState(m.set(x, y + 1, z)).isAir() && level.getBlockState(m.set(x, y + 2, z)).isAir()
                    && level.getBlockState(m.set(x, y + 3, z)).isAir()) {
                floors.add(new BlockPos(x, y + 1, z));
            }
        }
        return floors.isEmpty() ? null : floors.get(random.nextInt(floors.size()));
    }

    // a spot on the rails of the cursed tunnel in this column: a rail with room above and the curse's stains or veins
    // on the tunnel's walls beside it
    private static BlockPos tunnelSpot(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int sea = level.getSeaLevel();
        for (int y = sea - 20; y <= sea - 8; y++) {
            if (!level.getBlockState(m.set(x, y, z)).is(com.starkinhon.battlegroundsmod.JujutsuBlocks.RAIL.get())) {
                continue;
            }
            if (!level.getBlockState(m.set(x, y + 1, z)).isAir() || !level.getBlockState(m.set(x, y + 2, z)).isAir()) {
                continue;
            }
            for (int dz = -9; dz <= 9; dz++) {
                for (int dy = 0; dy <= 6; dy++) {
                    net.minecraft.world.level.block.state.BlockState b = level.getBlockState(m.set(x, y + dy, z + dz));
                    if (b.is(com.starkinhon.battlegroundsmod.JujutsuBlocks.CURSED_VEIN.get())
                            || b.is(com.starkinhon.battlegroundsmod.JujutsuBlocks.CURSE_STAIN.get())) {
                        return new BlockPos(x, y + 1, z);
                    }
                }
            }
            return null;
        }
        return null;
    }
}
