// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.power.Powers;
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

// The Naruto biomes' creatures out in the world (Stark 2026-11-12: "só caprichar no spawn agora"), each biome with its
// own and in the way the preview describes them: the renegades in pairs and the ninken in packs of mixed breeds in the
// Floresta da Folha; the Sound ninja in threes, the tiger alone and the centipedes in the Floresta da Morte; the fan
// ninja, the scorpions and, in the sandstorm, the marionetista with its puppet in the Deserto do Vento; the swordsman
// over the water, the sharks in the deep water, the crabs in groups on the shore and the hunter-nin (who comes for whoever
// carries a stolen soul) in the Mar da Névoa; the Rain ninja and the flocks of paper cranes between the towers of the
// Vila da Chuva; the White Zetsu in bands at night (by day they stay underground), the crows and the old wood clones in
// the Vale do Fim; the ninja toads and the beetles under the giant flowers of Monte Myoboku. The Giant Snake, the Poison
// Salamander and the Giant Toad live only in their structures (NarutoSites), never here.
// For each player in a Naruto biome of the overworld: a whole band comes in 24-48 blocks away, in the biome it belongs to,
// when Bandos lets one more in. Never in front of the player's nose.
final class NarutoMobSpawns {
    private static final int MIN_DIST = 24;
    private static final int MAX_DIST = 48;

    private NarutoMobSpawns() {
    }

    // A kind that can come (how many at once, Bandos): its weight and where it stands.
    private record Entry(String id, int weight, Place place) {
    }

    private enum Place {
        GROUND,
        WATER,
        AIR,
        SHORE
    }

    private static Entry e(String id, int weight) {
        return new Entry(id, weight, Place.GROUND);
    }

    private static Entry e(String id, int weight, Place place) {
        return new Entry(id, weight, place);
    }

    // What comes in this biome now.
    private static List<Entry> table(ServerLevel level, Holder<Biome> biome, ServerPlayer player) {
        boolean day = level.isDay();
        boolean storm = level.isRaining() || level.isThundering();
        List<Entry> list = new ArrayList<>();
        if (biome.is(ModWorldgen.FLORESTA_DA_FOLHA)) {
            list.add(e("ninja_renegado", day ? 4 : 6));
            list.add(e("ninken", 4));
        } else if (biome.is(ModWorldgen.FLORESTA_DA_MORTE)) {
            list.add(e("ninja_som", 3));
            list.add(e("sanguessuga", 4));
            list.add(e("centopeia", day ? 3 : 5));
        } else if (biome.is(ModWorldgen.DESERTO_DO_VENTO)) {
            list.add(e("ninja_leque", 4));
            list.add(e("escorpiao_areia", day ? 3 : 5));
            // the marionetista comes with the sandstorm
            list.add(e("marionetista", storm ? 4 : 1));
        } else if (biome.is(ModWorldgen.MAR_DA_NEVOA)) {
            list.add(e("espadachim_nevoa", 3));
            list.add(e("tubarao_agua", 3, Place.WATER));
            list.add(e("caranguejo_gigante", day ? 5 : 3, Place.SHORE));
            // the hunter-nin comes after whoever carries a stolen soul
            if (stolenSoul(player)) {
                list.add(e("cacador_nevoa", 2));
            }
        } else if (biome.is(ModWorldgen.VILA_DA_CHUVA)) {
            list.add(e("ninja_chuva", 5));
            list.add(e("garca_papel", 2, Place.AIR));
        } else if (biome.is(ModWorldgen.VALE_DO_FIM)) {
            // by day the Zetsu stay underground
            list.add(e("zetsu_branco", day ? 0 : 6));
            list.add(e("corvo_uchiha", 3));
            list.add(e("clone_madeira", 2));
        } else if (biome.is(ModWorldgen.MONTE_MYOBOKU)) {
            list.add(e("sapo_ninja", 5));
            list.add(e("inseto_gigante", 4));
        }
        return list;
    }

    private static boolean stolenSoul(ServerPlayer player) {
        String power = player.getData(ModAttachments.POWER).power;
        return power != null && Powers.isSub(power);
    }

    static void tick(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.getRandom();
        if (!Bandos.sorte(level) || !Bandos.cabe(level, player)) {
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
            Entry pick = pick(table(level, biome, player), random);
            if (pick == null) {
                continue;
            }
            ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
            if (Bandos.poe(level, pick.id(), x, z, Bandos.quantos(pick.id(), random), (px, pz) -> {
                BlockPos pos = place(level, pick.place(), px, pz);
                return pos == null || key != null && !level.getBiome(pos).is(key) ? null : pos;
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
        if (UniverseSpawns.inStructure(level, x, z)) {
            // the water and the sky of a village are its own too
            return null;
        }
        switch (place) {
            case WATER -> {
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                // deep water only: at least 3 blocks of it
                if (surface - floor < 3 || level.getFluidState(new BlockPos(x, surface - 1, z)).isEmpty()) {
                    return null;
                }
                return new BlockPos(x, floor + 1, z);
            }
            case AIR -> {
                BlockPos ground = UniverseSpawns.ground(level, x, z);
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                BlockPos up = new BlockPos(x, Math.max(top, ground == null ? top : ground.getY()) + 3, z);
                return level.getBlockState(up).isAir() && level.getBlockState(up.above()).isAir() ? up : null;
            }
            case SHORE -> {
                BlockPos ground = UniverseSpawns.ground(level, x, z);
                if (ground == null) {
                    return null;
                }
                // on the beach or the rocks: water within 4 blocks
                for (BlockPos p : BlockPos.betweenClosed(ground.offset(-4, -2, -4), ground.offset(4, 0, 4))) {
                    if (!level.getFluidState(p).isEmpty()) {
                        return ground;
                    }
                }
                return null;
            }
            default -> {
                return UniverseSpawns.ground(level, x, z);
            }
        }
    }
}
