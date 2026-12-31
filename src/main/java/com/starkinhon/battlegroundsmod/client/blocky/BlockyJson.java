// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.blocky;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Reader;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.pacote.Junto;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

// The box models and baked animations (blocky/**.json). The build keeps the 871 of them in one file, blocky/tudo.bin (they are
// near copies of each other, and all of them are read when the renderers are made). A loose file comes first: a resource
// pack's, or all of them when the game runs straight from src/main/resources.
final class BlockyJson {
    private static Map<String, byte[]> all;

    private BlockyJson() {
    }

    private static byte[] packed(ResourceManager resources, String path) {
        if (all == null) {
            all = Map.of();
            var file = resources.getResource(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "blocky/tudo.bin"));
            if (file.isPresent()) {
                try {
                    all = Junto.read(file.get().open());
                } catch (IOException e) {
                    BattlegroundsMod.LOGGER.error("blocky/tudo.bin", e);
                }
            }
            // the renderers are all made in one go: after that nobody asks again until the next reload
            Minecraft.getInstance().tell(() -> all = null);
        }
        return all.get(path);
    }

    static boolean exists(ResourceManager resources, String path) {
        return resources.getResource(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, path)).isPresent() || packed(resources, path) != null;
    }

    static JsonObject read(ResourceManager resources, String path) {
        var loose = resources.getResource(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, path));
        byte[] b = loose.isPresent() ? null : packed(resources, path);
        if (loose.isEmpty() && b == null) {
            throw new IllegalStateException("Souls: não achei " + path);
        }
        try (Reader reader = Pacote.reader(b == null ? loose.get().open() : new ByteArrayInputStream(b))) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException("Souls: " + path + " não abriu", e);
        }
    }
}
