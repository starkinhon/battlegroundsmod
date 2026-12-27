// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.skill;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// Loads skill specs bundled in the mod jar. Both sides read the same file, so the client knows the animation timing.
// A skill can have a "despertado" block with only the values that change in awakened mode; it is laid over the rest.
public final class SkillSpecs {
    private static final Gson GSON = new Gson();
    private static final Map<String, Object> CACHE = new ConcurrentHashMap<>();
    // the files as they are, read ahead of time (warm)
    private static final Map<String, JsonObject> RAW = new ConcurrentHashMap<>();

    private SkillSpecs() {
    }

    // The key includes the type: in singleplayer the server and the client share this cache and read
    // the same file as different records (e.g. MangekyoSpec on the server, CutsceneSpec.Holder on the client).
    // (no lock: one thread reading a file must not hold the others, the HUD asks here every frame)
    public static <T> T get(String id, Class<T> type, boolean awakened) {
        String key = type.getName() + ":" + id + (awakened ? "#despertado" : "");
        Object have = CACHE.get(key);
        if (have == null) {
            T made = GSON.fromJson(json(id, awakened), type);
            Object first = CACHE.putIfAbsent(key, made);
            have = first == null ? made : first;
        }
        return type.cast(have);
    }

    // Reads every skill file, from a thread where the wait doesn't show.
    public static void warm() {
        Path dir = net.neoforged.fml.ModList.get().getModFileById(BattlegroundsMod.MODID).getFile().findResource("data", BattlegroundsMod.MODID, "souls_skills");
        List<Path> files;
        try (Stream<Path> all = Files.list(dir)) {
            files = all.toList();
        } catch (java.io.IOException e) {
            BattlegroundsMod.LOGGER.warn("Could not list the skill files", e);
            return;
        }
        for (Path f : files) {
            String name = f.getFileName().toString();
            if (name.endsWith(".json")) {
                String id = name.substring(0, name.length() - ".json".length());
                RAW.putIfAbsent(id, load(id));
            }
        }
    }

    private static JsonObject json(String id, boolean awakened) {
        JsonObject json = read(id);
        JsonElement awakenedBlock = json.remove("despertado");
        if (awakened && awakenedBlock instanceof JsonObject overrides) {
            merge(json, overrides);
        }
        return json;
    }

    // Objects merge key by key; anything else (numbers, lists, text) replaces the base value.
    private static void merge(JsonObject base, JsonObject overrides) {
        for (Map.Entry<String, JsonElement> entry : overrides.entrySet()) {
            JsonElement current = base.get(entry.getKey());
            if (current instanceof JsonObject currentObject && entry.getValue() instanceof JsonObject overrideObject) {
                merge(currentObject, overrideObject);
            } else {
                base.add(entry.getKey(), entry.getValue().deepCopy());
            }
        }
    }

    // Whether the skill has a spec file (some poses are only keyframe animations, like gojo.dominio_relampago).
    public static boolean exists(String id) {
        return SkillSpecs.class.getResource("/data/" + BattlegroundsMod.MODID + "/souls_skills/" + id + ".json") != null;
    }

    private static JsonObject read(String id) {
        JsonObject raw = RAW.get(id);
        return raw != null ? raw.deepCopy() : load(id);
    }

    private static JsonObject load(String id) {
        String path = "/data/" + BattlegroundsMod.MODID + "/souls_skills/" + id + ".json";
        try (InputStream in = SkillSpecs.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing skill file " + path);
            }
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Could not load skill {}", id, e);
            throw new IllegalStateException("Could not load skill " + id, e);
        }
    }
}
