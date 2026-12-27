// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

// The recorded videos of the skills ("Ver prévia" in the Livro das Almas, Stark 2026-12-27). The mod only ships the list
// (assets/.../previas.json: file, size, SHA-256); each video is downloaded the first time it is watched and stays in
// <game folder>/souls_previas. A file whose size or hash is not the listed one is never played.
public final class Previas {
    // n: the skill's number (SkillIcons.index). labels and hows: Portuguese, English; {Z} {X} {C} {V} {B} in how are the keys.
    public record Clip(String file, int n, long bytes, String sha, String[] labels, String[] hows) {
        public String label() {
            return text(labels);
        }

        public String how() {
            return text(hows);
        }
    }

    public enum State { LOADING, READY, FAILED }

    public static final class Status {
        public volatile State state = State.LOADING;
        public volatile long done;
        public volatile Path path;
    }

    private static final int MAX_BYTES = 32 << 20;
    private static final Map<String, Status> STATUS = new ConcurrentHashMap<>();
    private static ExecutorService pool;
    private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10)).build();
    private static Map<String, List<Clip>> souls;
    private static String base = "";
    // files already in the folder (by size; the hash is checked when the video is opened)
    private static final Set<String> SAVED = ConcurrentHashMap.newKeySet();
    private static volatile Batch batch;

    // "Baixar todas as prévias" / "Baixar essa prévia inteira" (Stark 2026-12-27): a list that downloads by itself on its own
    // thread, so the video being watched never waits for it. It goes on with the book closed.
    public static final class Batch {
        public final String power; // null: every soul
        public final int total;
        public volatile int done;
        public volatile boolean running = true, failed;

        private Batch(String power, int total) {
            this.power = power;
            this.total = total;
        }
    }

    private Previas() {
    }

    private static String text(String[] pair) {
        return pair[Minecraft.getInstance().getLanguageManager().getSelected().startsWith("pt") ? 0 : 1];
    }

    public static List<Clip> of(String power) {
        if (souls == null) {
            souls = load();
        }
        return souls.getOrDefault(power, List.of());
    }

    // power null: every soul
    private static List<Clip> missing(String power) {
        List<Clip> all = new ArrayList<>();
        if (power != null) {
            all.addAll(of(power));
        } else {
            of("");
            souls.values().forEach(all::addAll);
        }
        all.removeIf(c -> SAVED.contains(c.file()));
        return all;
    }

    public static long missingBytes(String power) {
        return missing(power).stream().mapToLong(Clip::bytes).sum();
    }

    // The last list asked for, running or not (null: none yet).
    public static Batch batch() {
        return batch;
    }

    public static void stopBatch() {
        Batch b = batch;
        if (b != null) {
            b.running = false;
        }
    }

    public static void downloadAll(String power) {
        stopBatch();
        List<Clip> list = missing(power);
        Batch b = new Batch(power, list.size());
        batch = b;
        Thread t = new Thread(() -> {
            int bad = 0;
            for (Clip c : list) {
                // three in a row: no connection, stop instead of failing one by one
                if (!b.running || bad >= 3) {
                    break;
                }
                Status mine = new Status();
                Status s = STATUS.compute(c.file(), (f, old) -> old == null || old.state == State.FAILED ? mine : old);
                if (s == mine) {
                    fetch(c, s);
                }
                if (s.state == State.FAILED) {
                    b.failed = true;
                    bad++;
                } else {
                    bad = 0;
                    b.done++;
                }
            }
            b.running = false;
        }, "Souls previas download all");
        t.setDaemon(true);
        t.start();
    }

    private static Map<String, List<Clip>> load() {
        Map<String, List<Clip>> out = new HashMap<>();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "previas.json");
        try (Reader in = Minecraft.getInstance().getResourceManager().openAsReader(id)) {
            JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
            // -Dsouls.previas.base: another address, to test the download without publishing
            base = System.getProperty("souls.previas.base", root.get("base").getAsString());
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("souls").entrySet()) {
                List<Clip> clips = new ArrayList<>();
                for (JsonElement c : e.getValue().getAsJsonArray()) {
                    JsonObject o = c.getAsJsonObject();
                    clips.add(new Clip(o.get("f").getAsString(), o.get("n").getAsInt(), o.get("b").getAsLong(), o.get("h").getAsString(),
                            pair(o.getAsJsonArray("v")), pair(o.getAsJsonArray("c"))));
                }
                out.put(e.getKey(), clips);
            }
        } catch (IOException | RuntimeException e) {
            BattlegroundsMod.LOGGER.warn("previas.json could not be read", e);
        }
        for (List<Clip> clips : out.values()) {
            for (Clip c : clips) {
                java.io.File f = dir().resolve(c.file()).toFile();
                if (f.isFile() && f.length() == c.bytes()) {
                    SAVED.add(c.file());
                }
            }
        }
        return out;
    }

    private static String[] pair(JsonArray a) {
        return new String[] {a.get(0).getAsString(), a.get(1).getAsString()};
    }

    // The video's file: from the disk, or on its way. Asking again after a failure only retries through retry().
    public static Status get(Clip clip) {
        return STATUS.computeIfAbsent(clip.file(), f -> {
            Status s = new Status();
            if (pool == null) {
                pool = Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r, "Souls previas download");
                    t.setDaemon(true);
                    return t;
                });
            }
            pool.execute(() -> fetch(clip, s));
            return s;
        });
    }

    public static void retry(Clip clip) {
        STATUS.remove(clip.file());
    }

    private static Path dir() {
        return FMLPaths.GAMEDIR.get().resolve("souls_previas");
    }

    private static void fetch(Clip clip, Status s) {
        Path dir = dir();
        Path file = dir.resolve(clip.file()), part = dir.resolve(clip.file() + ".part");
        try {
            if (Files.isRegularFile(file) && Files.size(file) == clip.bytes() && clip.sha().equals(sha(Files.readAllBytes(file)))) {
                s.path = file;
                s.state = State.READY;
                return;
            }
            SAVED.remove(clip.file());
            if (clip.bytes() > MAX_BYTES) {
                throw new IOException("too big");
            }
            Files.createDirectories(dir);
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + clip.file())).timeout(Duration.ofSeconds(30)).build();
            HttpResponse<InputStream> res = HTTP.send(req, HttpResponse.BodyHandlers.ofInputStream());
            byte[] data = new byte[(int) clip.bytes()];
            try (InputStream in = res.body()) {
                if (res.statusCode() != 200) {
                    throw new IOException("HTTP " + res.statusCode());
                }
                int at = 0, r;
                while (at < data.length && (r = in.read(data, at, data.length - at)) > 0) {
                    at += r;
                    s.done = at;
                }
                if (at < data.length || in.read() >= 0 || !clip.sha().equals(sha(data))) {
                    throw new IOException("not the listed file");
                }
            }
            Files.write(part, data);
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
            SAVED.add(clip.file());
            s.path = file;
            s.state = State.READY;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            s.state = State.FAILED;
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.warn("Preview {} was not downloaded: {}", clip.file(), e.toString());
            s.state = State.FAILED;
        }
    }

    private static String sha(byte[] data) throws IOException {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
