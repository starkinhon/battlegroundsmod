// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.Util;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

// The stage where the incursions are played until the places made from zero are in the mod (Stark, 2026-12-31: "se as incursoes quiserem
// esperar os biomas novos"): a world apart with each new place standing by itself, from the 3D preview's own blocks
// (tools/incursoes/palco.py). Only the test command goes there. When a place enters the mod its file leaves and universe/incursao/Lugares
// points at the real one.
public final class PalcoDeTeste extends ChunkGenerator {
    public static final MapCodec<PalcoDeTeste> CODEC = BiomeSource.CODEC.fieldOf("biome_source").xmap(PalcoDeTeste::new, ChunkGenerator::getBiomeSource);
    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "palcos"));

    // the places in a line, LONGE blocks apart; where the ground is at y 0 in the preview is CHAO here
    private static final List<String> NOMES = List.of("deserto", "chuva", "nevoa", "jogo", "morte", "folha", "colonia");
    private static final List<ResourceKey<Biome>> BIOMAS = List.of(ModWorldgen.DESERTO_VERMELHO, ModWorldgen.VILA_DA_CHUVA, ModWorldgen.MAR_DA_NEVOA, ModWorldgen.TERRAS_DO_JOGO,
            ModWorldgen.FLORESTA_DA_MORTE, ModWorldgen.FLORESTA_DA_FOLHA, ModWorldgen.COLONIA_DO_JOGO_DO_ABATE);
    private static final int LONGE = 4096, CHAO = 64, MIN_Y = -64, HEIGHT = 384;

    private record Lugar(int r, int y0, int y1, BlockState[] de, short[] v) {
        // the block at a column of the place; past its edge, the ground of the edge goes on
        short[] coluna(int x, int z) {
            int a = Math.max(-r, Math.min(r, x)), b = Math.max(-r, Math.min(r, z)), n = 2 * r + 1, h = y1 - y0 + 1, i = ((a + r) * n + b + r) * h;
            short[] c = java.util.Arrays.copyOfRange(v, i, i + h);
            if (a != x || b != z) {
                boolean fim = false;
                for (int y = 0; y < h; y++) {
                    fim |= de[c[y]].isAir();
                    c[y] = fim ? 0 : c[y];
                }
            }
            return c;
        }
    }

    private static final Lugar[] LUGARES = new Lugar[NOMES.size()];

    public PalcoDeTeste(BiomeSource biomes) {
        super(biomes);
    }

    private static String arquivo(int i) {
        return "/data/" + BattlegroundsMod.MODID + "/palcos/" + NOMES.get(i) + ".gz";
    }

    // The middle of a place, where a body stands; null when it is not here.
    public static BlockPos centro(String nome) {
        int i = NOMES.indexOf(nome);
        return i < 0 || PalcoDeTeste.class.getResource(arquivo(i)) == null ? null : new BlockPos(i * LONGE, CHAO + 1, 0);
    }

    private static int de(int x) {
        return Math.max(0, Math.min(NOMES.size() - 1, Math.floorDiv(x + LONGE / 2, LONGE)));
    }

    private static Lugar lugar(int i) {
        synchronized (LUGARES) {
            return LUGARES[i] != null ? LUGARES[i] : (LUGARES[i] = le(i));
        }
    }

    // A generator may ask for a side that the block doesn't have: the block as it is then, not a hole.
    private static BlockState estado(String s) throws CommandSyntaxException {
        int c = s.indexOf('[');
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
        } catch (CommandSyntaxException e) {
            if (c < 0) {
                throw e;
            }
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s.substring(0, c), false).blockState();
        }
    }

    private static Lugar le(int i) {
        try (InputStream f = PalcoDeTeste.class.getResourceAsStream(arquivo(i))) {
            if (f == null) {
                return new Lugar(0, 0, 0, new BlockState[] {Blocks.AIR.defaultBlockState()}, new short[1]);
            }
            DataInputStream d = new DataInputStream(new java.io.BufferedInputStream(new GZIPInputStream(f), 1 << 16));
            int r = d.readInt(), y0 = d.readInt(), y1 = d.readInt();
            BlockState[] de = new BlockState[d.readInt()];
            for (int k = 0; k < de.length; k++) {
                String s = d.readUTF();
                try {
                    de[k] = estado(s);
                } catch (CommandSyntaxException e) {
                    BattlegroundsMod.LOGGER.warn("Palco {}: {} não existe", NOMES.get(i), s);
                    de[k] = Blocks.AIR.defaultBlockState();
                }
            }
            int[] tam = new int[d.readInt()];
            for (int k = 0; k < tam.length; k++) {
                tam[k] = d.readInt();
            }
            short[] v = new short[(2 * r + 1) * (2 * r + 1) * (y1 - y0 + 1)];
            int at = 0;
            for (int t : tam) {
                java.util.Arrays.fill(v, at, at += t, d.readShort());
            }
            return new Lugar(r, y0, y1, de, v);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("palco", () -> enche(chunk)), Util.backgroundExecutor());
    }

    private static ChunkAccess enche(ChunkAccess chunk) {
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ(), i = de(x0);
        Lugar l = lugar(i);
        Heightmap floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG), surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (LevelChunkSection s : chunk.getSections()) {
            s.acquire();
        }
        try {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    short[] c = l.coluna(x0 + x - i * LONGE, z0 + z);
                    for (int k = -1; k < c.length; k++) {
                        BlockState b = k < 0 ? Blocks.BEDROCK.defaultBlockState() : l.de[c[k]];
                        if (b.isAir()) {
                            continue;
                        }
                        int y = CHAO + l.y0 + k;
                        chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x, y & 15, z, b, false);
                        surface.update(x, y, z, b);
                        floor.update(x, y, z, b);
                    }
                }
            }
        } finally {
            for (LevelChunkSection s : chunk.getSections()) {
                s.release();
            }
        }
        return chunk;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return CHAO + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(level.getMinBuildHeight(), new BlockState[0]);
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomes, StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
    }

    @Override
    public void createStructures(RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return CHAO - 10;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Palco de teste: " + NOMES.get(de(pos.getX())));
    }

    // Each place under its own biome's sky.
    public static final class Biomas extends BiomeSource {
        static final MapCodec<Biomas> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(RegistryOps.retrieveGetter(Registries.BIOME)).apply(i, i.stable(Biomas::new)));
        private final List<Holder<Biome>> biomas;

        private Biomas(HolderGetter<Biome> getter) {
            biomas = BIOMAS.stream().<Holder<Biome>>map(getter::getOrThrow).toList();
        }

        @Override
        protected MapCodec<? extends BiomeSource> codec() {
            return CODEC;
        }

        @Override
        protected Stream<Holder<Biome>> collectPossibleBiomes() {
            return biomas.stream();
        }

        @Override
        public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
            return biomas.get(de(x << 2));
        }
    }
}
