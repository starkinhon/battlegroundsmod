// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.Locale;
import java.util.Random;

import net.minecraft.server.level.ServerLevel;

// SoulsLand's numbers written out for tools/mundo/confere_geracao.py (asked by the development build only, soulsdev.DevGera).
public final class SoulsLandCheck {
    private SoulsLandCheck() {
    }

    public static void write(ServerLevel level, Random random, int columns, StringBuilder out) {
        SoulsLand land = SoulsWorld.land(level);
        if (land == null) {
            out.append("not the new Souls world\n");
            return;
        }
        out.append(land.world).append('\n');
        SoulsLand.Column c = new SoulsLand.Column();
        for (int i = 0; i < columns; i++) {
            int x = random.nextInt(24000) - 12000, z = random.nextInt(24000) - 12000;
            land.natural(x, z, c);
            out.append(String.format(Locale.ROOT, "%d %d %d %.6f%n", x, z, c.biome, c.height));
        }
        for (int i = -10; i <= 10; i++) {
            for (int k = -10; k <= 10; k++) {
                SoulsLand.Spot s = land.spot(i, k);
                if (s != null) {
                    out.append("# ").append(s.kind()).append(' ').append(s.x()).append(' ').append(s.z()).append(' ').append(s.level()).append('\n');
                }
            }
        }
    }

    // The great places each biome made anew finds on its land (temples, gardens, villages, nests, hearts, lairs, statues), within "side"
    // blocks of the middle of the world: how many cells of the biome, how many places, and where.
    public static void places(ServerLevel level, int side, StringBuilder out) {
        SoulsLand land = SoulsWorld.land(level);
        if (land == null) {
            return;
        }
        int step = 128, key = (int) (level.getSeed() ^ (level.getSeed() >>> 32));
        java.util.Map<Integer, java.util.Set<String>> found = new java.util.TreeMap<>();
        java.util.Map<Integer, Integer> cells = new java.util.TreeMap<>();
        SoulsLand.Column c = new SoulsLand.Column();
        for (int x = -side; x < side; x += step) {
            for (int z = -side; z < side; z += step) {
                land.natural(x + 8, z + 8, c);
                java.util.List<int[]> l = new java.util.ArrayList<>();
                Ahead.Place p = new Ahead.Place(level, level.getChunkSource().getGenerator(), level.getChunkSource().randomState(), key, x, z, x + 15, z + 15);
                try {
                    switch (c.biome) {
                        case SoulsLand.VALLEY -> EndValleyFeature.sites(p, step, l);
                        case SoulsLand.TEMPLES -> TemploFeature.sites(p, step, l);
                        case SoulsLand.KYOTO -> KyotoFeature.sites(p, step, l);
                        case SoulsLand.VILLAGE -> AldeiaFeature.sites(p, step, l);
                        case SoulsLand.DAGON -> DagonFeature.sites(p, step, l);
                        case SoulsLand.JOGO -> JogoFeature.sites(p, step, l);
                        case SoulsLand.HANAMI -> HanamiFeature.sites(p, step, l);
                        case SoulsLand.BLACK -> FlorestaNegraFeature.sites(p, step, l);
                        default -> {
                            continue;
                        }
                    }
                } catch (java.util.concurrent.ExecutionException e) {
                    throw new IllegalStateException(e);
                }
                cells.merge((int) c.biome, 1, Integer::sum);
                l.forEach(q -> found.computeIfAbsent((int) c.biome, k -> new java.util.TreeSet<>()).add(q[0] + " " + q[1] + " " + q[2]));
            }
        }
        cells.forEach((b, n) -> out.append("biome ").append(b).append(": ").append(n).append(" cells of ").append(step).append(", places ")
                .append(found.getOrDefault(b, java.util.Set.of()).size()).append(' ').append(found.getOrDefault(b, java.util.Set.of())).append('\n'));
    }

    // The columns of a made chunk whose ground is lower than SoulsLand gave: how many, and one of them.
    public static int holes(ServerLevel level, net.minecraft.world.level.chunk.LevelChunk chunk, StringBuilder out) {
        SoulsLand land = SoulsWorld.land(level);
        if (land == null) {
            return 0;
        }
        SoulsLand.Tile t = land.tile(chunk.getPos().x, chunk.getPos().z);
        int n = 0;
        for (int i = 0; i < 256; i++) {
            int x = i >> 4, z = i & 15, y = t.top[i];
            net.minecraft.core.BlockPos pos = chunk.getPos().getBlockAt(x, y, z);
            if (chunk.getBlockState(pos).isAir()) {
                if (n++ == 0) {
                    out.append(' ').append(pos.toShortString()).append(" [");
                    for (int j = -2; j < 7; j++) {
                        out.append(chunk.getBlockState(pos.below(j)).getBlock().getDescriptionId().replace("block.minecraft.", "")).append(' ');
                    }
                    out.append(']');
                }
            }
        }
        return n;
    }
}
