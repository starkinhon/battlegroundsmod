// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// Abre o jogo direto num mundo, sem ninguém clicar (pros testes por roteiro):
//   gradlew runClient -Pmundo=Teste [-PmundoTipo=plano|normal|<preset>] [-Proteiro=gojo]
// Se o mundo não existe, cria: Criativo, cheats ligados, semente 1, plano por padrão. Depois roda o roteiro, se tiver.
// Também desliga a pausa ao perder o foco (senão o jogo pausa sozinho com a janela atrás de outra).
public final class AutoMundo {
    private static boolean feito;

    private AutoMundo() {
    }

    private static String prop(String nome) {
        String v = System.getProperty(nome);
        return v == null || v.isBlank() ? null : v.trim();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (feito) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (prop("soulsdev.servidor") != null) {
            feito = true;
            mc.options.pauseOnLostFocus = false;
            if (prop("soulsdev.roteiro") != null) {
                Roteiro.agendarAuto();
            }
            return;
        }
        if (!(mc.screen instanceof TitleScreen) && !(mc.screen instanceof AccessibilityOnboardingScreen)) {
            return;
        }
        feito = true;
        String mundo = prop("soulsdev.mundo");
        String roteiro = prop("soulsdev.roteiro");
        if (mundo == null && roteiro == null) {
            return;
        }
        mc.options.pauseOnLostFocus = false;
        mc.options.onboardAccessibility = false;
        if (roteiro != null) {
            Roteiro.agendarAuto();
        }
        if ("menu".equals(mundo)) {
            // -Pmundo=menu: o roteiro começa no menu inicial, sem mundo (só espera, janela, alvo, clique e print)
            Roteiro.noMenu();
            return;
        }
        if (mundo == null) {
            mundo = "SoulsDev";
        }
        if (mc.getLevelSource().levelExists(mundo)) {
            SoulsDev.log("abrindo mundo " + mundo);
            mc.createWorldOpenFlows().openWorld(mundo, () -> mc.setScreen(new TitleScreen()));
            return;
        }
        String tipo = prop("soulsdev.mundoTipo");
        boolean fundo = "fundo".equals(tipo);      // plano com 56 blocos de pedra embaixo: cratera grande não abre no vazio
        ResourceLocation id = tipo == null || fundo || tipo.equals("plano") ? ResourceLocation.withDefaultNamespace("flat")
                : tipo.equals("normal") ? ResourceLocation.withDefaultNamespace("normal")
                : ResourceLocation.parse(tipo);
        ResourceKey<WorldPreset> preset = ResourceKey.create(Registries.WORLD_PRESET, id);
        SoulsDev.log("criando mundo " + mundo + " (" + id + ")");
        LevelSettings settings = new LevelSettings(mundo, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(),
                WorldDataConfiguration.DEFAULT);
        // estruturas ligadas fora do mundo plano (o teste do tipo de mundo Souls precisa achar fortaleza e minas)
        boolean estruturas = !id.getPath().equals("flat");
        mc.createWorldOpenFlows().createFreshLevel(mundo, settings, new WorldOptions(1L, estruturas, false),
                registries -> {
                    var dims = registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(preset).value().createWorldDimensions();
                    if (!fundo) {
                        return dims;
                    }
                    var base = net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings.getDefault(registries.lookupOrThrow(Registries.BIOME),
                            registries.lookupOrThrow(Registries.STRUCTURE_SET), registries.lookupOrThrow(Registries.PLACED_FEATURE));
                    var camadas = java.util.List.of(camada(1, net.minecraft.world.level.block.Blocks.BEDROCK), camada(56, net.minecraft.world.level.block.Blocks.STONE),
                            camada(3, net.minecraft.world.level.block.Blocks.DIRT), camada(1, net.minecraft.world.level.block.Blocks.GRASS_BLOCK));
                    return dims.replaceOverworldGenerator(registries, new net.minecraft.world.level.levelgen.FlatLevelSource(
                            base.withBiomeAndLayers(camadas, java.util.Optional.empty(), base.getBiome())));
                },
                new TitleScreen());
    }

    private static net.minecraft.world.level.levelgen.flat.FlatLayerInfo camada(int altura, net.minecraft.world.level.block.Block bloco) {
        return new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(altura, bloco);
    }
}
