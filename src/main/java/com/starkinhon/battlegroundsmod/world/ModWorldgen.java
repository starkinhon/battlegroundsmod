// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

// The world generator for drawn universes ("type": "soulsbattlegrounds:map" in a dimension's json).
public final class ModWorldgen {
    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, BattlegroundsMod.MODID);
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, BattlegroundsMod.MODID);

    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, BattlegroundsMod.MODID);
    // The rock pillars and mesas of the Dragon World (worldgen/placed_feature/dragon_pillar_*).
    public static final Supplier<DragonPillarFeature> DRAGON_PILLAR = FEATURES.register("dragon_pillar",
            () -> new DragonPillarFeature(NoneFeatureConfiguration.CODEC));
    // The sandstone hoodoos, table rocks and boulders of the Deserto do Diabo (worldgen/placed_feature/desert_rock).
    public static final Supplier<DesertRockFeature> DESERT_ROCK = FEATURES.register("desert_rock",
            () -> new DesertRockFeature(NoneFeatureConfiguration.CODEC));
    // The round puffy trees of the Terra Sagrada de Karin (worldgen/placed_feature/puffy_tree_karin).
    public static final Supplier<PuffyTreeFeature> PUFFY_TREE = FEATURES.register("puffy_tree",
            () -> new PuffyTreeFeature(NoneFeatureConfiguration.CODEC));
    // The Mar do Sul: palms, little tropical islands, pirate ships (worldgen/placed_feature/palm_tree_*, tropical_island,
    // pirate_ship).
    public static final Supplier<PalmTreeFeature> PALM_TREE = FEATURES.register("palm_tree",
            () -> new PalmTreeFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<TropicalIslandFeature> TROPICAL_ISLAND = FEATURES.register("tropical_island",
            () -> new TropicalIslandFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<PirateShipFeature> PIRATE_SHIP = FEATURES.register("pirate_ship",
            () -> new PirateShipFeature(NoneFeatureConfiguration.CODEC));
    // The Norte Gelado: ice crystal clusters and snow-laden pines (worldgen/placed_feature/ice_crystal, snow_pine).
    public static final Supplier<IceCrystalFeature> ICE_CRYSTAL = FEATURES.register("ice_crystal",
            () -> new IceCrystalFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<SnowPineFeature> SNOW_PINE = FEATURES.register("snow_pine",
            () -> new SnowPineFeature(NoneFeatureConfiguration.CODEC));
    // The Montanhas Paozu: the karst spires (worldgen/placed_feature/karst_spire).
    public static final Supplier<KarstSpireFeature> KARST_SPIRE = FEATURES.register("karst_spire",
            () -> new KarstSpireFeature(NoneFeatureConfiguration.CODEC));
    // The woods of the Floresta da Folha: its giant and medium trees, logs, bushes and ground, chunk by chunk
    // (worldgen/placed_feature/leaf_forest; LeafTreeGen).
    public static final Supplier<LeafForestFeature> LEAF_FOREST = FEATURES.register("leaf_forest",
            () -> new LeafForestFeature(NoneFeatureConfiguration.CODEC));
    // The Floresta da Morte's woods, mushrooms, flowers, pools and ground (DeathForestFeature).
    public static final Supplier<DeathForestFeature> DEATH_FOREST = FEATURES.register("death_forest",
            () -> new DeathForestFeature(NoneFeatureConfiguration.CODEC));
    // The Deserto do Vento's dunes, wind-carved rock, bones and dead trees (WindDesertFeature).
    public static final Supplier<WindDesertFeature> WIND_DESERT = FEATURES.register("wind_desert",
            () -> new WindDesertFeature(NoneFeatureConfiguration.CODEC));
    // The Mar da Névoa's stone pillars, islets, needles, old piers and rope bridges (MistSeaFeature).
    public static final Supplier<MistSeaFeature> MIST_SEA = FEATURES.register("mist_sea",
            () -> new MistSeaFeature(NoneFeatureConfiguration.CODEC));
    // The Vila da Chuva's ground, metal towers, stumps and pipes (RainVillageFeature).
    public static final Supplier<RainVillageFeature> RAIN_VILLAGE = FEATURES.register("rain_village",
            () -> new RainVillageFeature(NoneFeatureConfiguration.CODEC));
    // The Vale do Fim's valley with the waterfall and the two statues, and the marks of the fight (EndValleyFeature).
    public static final Supplier<EndValleyFeature> END_VALLEY = FEATURES.register("end_valley",
            () -> new EndValleyFeature(NoneFeatureConfiguration.CODEC));
    // The Monte Myoboku's stone spires, giant plants, oil ponds and stone toads (MyobokuFeature).
    public static final Supplier<MyobokuFeature> MYOBOKU = FEATURES.register("myoboku",
            () -> new MyobokuFeature(NoneFeatureConfiguration.CODEC));
    // The Templos Antigos' temples, stairways with torii, cedars, sakuras and hokoras (TemploFeature).
    public static final Supplier<TemploFeature> TEMPLOS_ANTIGOS_FEATURE = FEATURES.register("templos_antigos",
            () -> new TemploFeature(NoneFeatureConfiguration.CODEC));
    // The Floresta Negra's black trees, rotten shrines, broken torii and the lair of the Árvore Matriz.
    public static final Supplier<FlorestaNegraFeature> FLORESTA_NEGRA_FEATURE = FEATURES.register("floresta_negra",
            () -> new FlorestaNegraFeature(NoneFeatureConfiguration.CODEC));
    // The Aldeia Amaldiçoada's swamp cypresses and the village on stilts with its paddies, shrine and cage shed.
    public static final Supplier<AldeiaFeature> ALDEIA_FEATURE = FEATURES.register("aldeia_amaldicoada",
            () -> new AldeiaFeature(NoneFeatureConfiguration.CODEC));
    // The Mar de Dagon's coast (sand, reefs, palms, stranded fish) and the Nest with its giant tentacles.
    public static final Supplier<DagonFeature> DAGON_FEATURE = FEATURES.register("mar_de_dagon",
            () -> new DagonFeature(NoneFeatureConfiguration.CODEC));
    // The Floresta de Hanami's ancient trees, giant flowers and mushrooms, stakes and buds, and the Coração da Hanami.
    public static final Supplier<HanamiFeature> HANAMI_FEATURE = FEATURES.register("floresta_de_hanami",
            () -> new HanamiFeature(NoneFeatureConfiguration.CODEC));
    // The Terras do Jogo's basalt fields, lava rivers, columns, fumaroles and hot springs, and the volcano with its meteor.
    public static final Supplier<JogoFeature> JOGO_FEATURE = FEATURES.register("terras_do_jogo",
            () -> new JogoFeature(NoneFeatureConfiguration.CODEC));
    // The Outono de Kyoto's maples, ginkgos, pines, bamboo groves and streams, and the pond garden with the Golden
    // Pavilion.
    public static final Supplier<KyotoFeature> KYOTO_FEATURE = FEATURES.register("outono_de_kyoto",
            () -> new KyotoFeature(NoneFeatureConfiguration.CODEC));
    // The Colônia do Jogo do Abate's pieces of destroyed city: the colonies under the dome and the ruins.
    public static final Supplier<ColoniaFeature> COLONIA_FEATURE = FEATURES.register("colonia_do_jogo_do_abate",
            () -> new ColoniaFeature(NoneFeatureConfiguration.CODEC));
    // Shibuya's city: streets, buildings, skyscrapers, shrines, the metro and the street furniture.
    public static final Supplier<ShibuyaFeature> SHIBUYA_FEATURE = FEATURES.register("shibuya",
            () -> new ShibuyaFeature(NoneFeatureConfiguration.CODEC));

    // The Naruto biomes of the normal overworld (put there by NarutoRegion).
    public static final ResourceKey<Biome> FLORESTA_DA_FOLHA = biome("floresta_da_folha");
    public static final ResourceKey<Biome> FLORESTA_DA_MORTE = biome("floresta_da_morte");
    public static final ResourceKey<Biome> DESERTO_DO_VENTO = biome("deserto_do_vento");
    public static final ResourceKey<Biome> MAR_DA_NEVOA = biome("mar_da_nevoa");
    public static final ResourceKey<Biome> VILA_DA_CHUVA = biome("vila_da_chuva");
    public static final ResourceKey<Biome> VALE_DO_FIM = biome("vale_do_fim");
    public static final ResourceKey<Biome> MONTE_MYOBOKU = biome("monte_myoboku");
    public static final TagKey<Biome> NARUTO_BIOMES = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "universe_naruto"));

    // The Jujutsu biomes of the normal overworld (put there by JujutsuRegion).
    public static final ResourceKey<Biome> TEMPLOS_ANTIGOS = biome("templos_antigos");
    public static final ResourceKey<Biome> FLORESTA_NEGRA = biome("floresta_negra");
    public static final ResourceKey<Biome> ALDEIA_AMALDICOADA = biome("aldeia_amaldicoada");
    public static final ResourceKey<Biome> MAR_DE_DAGON = biome("mar_de_dagon");
    public static final ResourceKey<Biome> FLORESTA_DE_HANAMI = biome("floresta_de_hanami");
    public static final ResourceKey<Biome> TERRAS_DO_JOGO = biome("terras_do_jogo");
    public static final ResourceKey<Biome> OUTONO_DE_KYOTO = biome("outono_de_kyoto");
    public static final ResourceKey<Biome> COLONIA_DO_JOGO_DO_ABATE = biome("colonia_do_jogo_do_abate");
    public static final ResourceKey<Biome> SHIBUYA = biome("shibuya");
    public static final TagKey<Biome> JUJUTSU_BIOMES = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "universe_jujutsu"));

    // The Dragon Ball biomes of the normal overworld (tools/biomes/dragonball_biomes.py, put there by DragonRegion).
    public static final ResourceKey<Biome> TERRAS_DO_DRAGAO = biome("terras_do_dragao");
    public static final ResourceKey<Biome> PICOS_DO_DRAGAO = biome("picos_do_dragao");
    public static final ResourceKey<Biome> DESERTO_VERMELHO = biome("deserto_vermelho");
    public static final ResourceKey<Biome> TERRA_SAGRADA = biome("terra_sagrada_de_karin");
    public static final ResourceKey<Biome> MAR_DO_SUL = biome("mar_do_sul");
    public static final ResourceKey<Biome> NORTE_GELADO = biome("norte_gelado");
    public static final ResourceKey<Biome> MONTANHAS_PAOZU = biome("montanhas_paozu");
    public static final ResourceKey<Biome> NAMEK = biome("namek");
    public static final TagKey<Biome> DRAGONBALL_BIOMES = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "universe_dragonball"));

    private static ResourceKey<Biome> biome(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name));
    }

    public static final Supplier<MapCodec<MapChunkGenerator>> MAP = CHUNK_GENERATORS.register("map", () -> MapChunkGenerator.CODEC);
    public static final Supplier<MapCodec<NamekGenerator>> NAMEK_LAND = CHUNK_GENERATORS.register("namek", () -> NamekGenerator.CODEC);
    // the incursions' test stage
    public static final Supplier<MapCodec<PalcoDeTeste>> PALCO = CHUNK_GENERATORS.register("palco", () -> PalcoDeTeste.CODEC);
    public static final Supplier<MapCodec<PalcoDeTeste.Biomas>> PALCO_BIOMAS = BIOME_SOURCES.register("palco", () -> PalcoDeTeste.Biomas.CODEC);
    public static final Supplier<MapCodec<MapBiomeSource>> MAP_BIOMES = BIOME_SOURCES.register("map", () -> MapBiomeSource.CODEC);
    // The "Souls" world type's overworld: only the universe biomes (worldgen/world_preset/souls.json, SoulsWorld).
    public static final Supplier<MapCodec<SoulsBiomeSource>> SOULS_BIOMES = BIOME_SOURCES.register("souls", () -> SoulsBiomeSource.CODEC);

    // The Souls world made anew (2026-12-31, SoulsLand): its biomes, its land (worldgen/noise_settings/souls.json) and the filter that
    // tells its features from the ones of the Souls worlds of before.
    public static final Supplier<MapCodec<SoulsLandBiomes>> SOULS_LAND_BIOMES = BIOME_SOURCES.register("souls_land", () -> SoulsLandBiomes.CODEC);
    public static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.levelgen.DensityFunction>> DENSITY =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, BattlegroundsMod.MODID);
    public static final Supplier<MapCodec<SoulsLandFunction>> SOULS_LAND = DENSITY.register("souls_land", () -> SoulsLandFunction.CODEC);
    public static final DeferredRegister<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>> PLACEMENTS =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, BattlegroundsMod.MODID);
    public static final Supplier<net.minecraft.world.level.levelgen.placement.PlacementModifierType<SoulsLandFilter>> SOULS_LAND_FILTER =
            PLACEMENTS.register("souls_land", () -> () -> SoulsLandFilter.CODEC);
    public static final Supplier<SoulsWoodsFeature> SOULS_WOODS = FEATURES.register("souls_woods",
            () -> new SoulsWoodsFeature(NoneFeatureConfiguration.CODEC));
    // what stands, lies and grows in the biomes made anew
    public static final Supplier<LugarFeature> LUGAR = FEATURES.register("lugar", () -> new LugarFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<SoulsLooksFeature> SOULS_LOOKS = FEATURES.register("souls_looks",
            () -> new SoulsLooksFeature(NoneFeatureConfiguration.CODEC));

    private ModWorldgen() {
    }

    public static void register(IEventBus bus) {
        CHUNK_GENERATORS.register(bus);
        BIOME_SOURCES.register(bus);
        FEATURES.register(bus);
        DENSITY.register(bus);
        PLACEMENTS.register(bus);
        SoulsWorld.register();
    }
}
