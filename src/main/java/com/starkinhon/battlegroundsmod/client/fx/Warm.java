// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.challenge.ArenaTemplate;
import com.starkinhon.battlegroundsmod.client.KeyframeAnimation;
import com.starkinhon.battlegroundsmod.client.outfit.ArmaduraLayer;
import com.starkinhon.battlegroundsmod.client.fx.gg.GgGl;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwWarm;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;
import com.starkinhon.battlegroundsmod.skill.VfxSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;

// Big techniques get ready before they are used: as soon as somebody with that soul is around, its files are read on another
// thread and its meshes and shaders go to the graphics card a little in each frame. Without this the first use of each one did it
// all at once and the game froze for an instant (Stark 2026-12-27). Whoever needs a piece earlier still gets it at once.
public final class Warm {
    // what one frame may spend on it
    private static final long BUDGET = 1_500_000;
    // the same outside of a world, where nobody is fighting
    private static final long TITLE = 20_000_000;
    private static final long LOADING = 6_000_000;

    private static final Set<String> SEEN = new HashSet<>();
    private static final Set<EntityType<?>> BOSSES = new HashSet<>();
    private static final ArrayDeque<BooleanSupplier> STEPS = new ArrayDeque<>();

    private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Souls warm up");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY + 1);
        return t;
    });
    private static boolean common;

    private Warm() {
    }

    // Files to read before they are needed, one after the other, away from the render thread.
    public static void read(Runnable work) {
        READER.execute(() -> {
            try {
                work.run();
            } catch (RuntimeException | LinkageError e) {
                BattlegroundsMod.LOGGER.warn("A file could not be read early", e);
            }
        });
    }

    // A small piece of work for the render thread. It answers whether it is done; if not, it is asked again in another frame.
    public static void add(BooleanSupplier step) {
        STEPS.add(step);
    }

    // The same, asked from another thread.
    public static void later(BooleanSupplier step) {
        Minecraft.getInstance().execute(() -> add(step));
    }

    public static void tick(ClientLevel level) {
        if (!common && Minecraft.getInstance().getOverlay() == null) {
            // at the title screen already
            common = true;
            read(ArenaTemplate::meta);
            read(SkillSpecs::warm);
            read(com.starkinhon.battlegroundsmod.client.livro.Poses::aquece);
            animations(List.of("soco", "voo", "pose"));
            read(Warm::classes);
            add(com.starkinhon.battlegroundsmod.client.luta.LutaFx::aquece);
            read(Warm::everyAnimation);
        }
        if (level == null) {
            if (common) {
                frame(TITLE);
            }
            return;
        }
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity l && l.hasData(ModAttachments.POWER)) {
                soul(l.getData(ModAttachments.POWER).power);
            }
            // (a boss' soul stays on the server, but its file says which one it is)
            if (e instanceof SoulBoss b && BOSSES.add(e.getType())) {
                soul(b.spec().poder());
            }
        }
    }

    // Somebody with this soul is about to fight here. The game only tells each player about their own: another player's comes with
    // their combat mode (AuraState) or with the X1 (X1Client).
    public static void soul(String power) {
        if (power != null && !power.isEmpty() && SEEN.add(power)) {
            start(power);
        }
    }

    // The same for a character of the X1, told by its own name: Gojo's soul is "strongest" and Madara's is "uchiha_ghost".
    public static void character(String id) {
        if (id != null && !id.isEmpty()) {
            soul(com.starkinhon.battlegroundsmod.boss.BossSpec.get(id).poder());
        }
    }

    // Whose ults have the scene of their own (client/fx/ult).
    private static final Set<String> ULTS = Set.of("uchiha_ghost", "strongest", "destruction_god", "pain", "shigaraki", "goku", "gilgamesh", "barbanegra",
            "manipulator", "one_punch", "rubber_boy", "jinwoo", "moon_demon", "sukuna", "makima",
            "vegeta", "freeza", "piccolo", "kame", "kuririn", "toji", "hashirama", "freeza_total");

    private static void start(String power) {
        switch (power) {
            case "uchiha_ghost" -> animations(List.of("madara"));
            case "manipulator" -> animations(List.of("aizen"));
            case "rubber_boy" -> animations(List.of("luffy"));
            case "destruction_god" -> animations(List.of("bills"));
            case "one_punch" -> animations(List.of("opm"));
            case "strongest" -> animations(List.of("gojo"));
            case "moon_demon" -> animations(List.of("espada"));
            case "shigaraki" -> animations(List.of("shig"));
            case "sukuna", "makima", "pain", "barbanegra", "gilgamesh", "jinwoo", "" -> animations(List.of(power));
            // (the ones of one anime share some)
            default -> animations(List.of(power, "db", "nr", "jj", "sub"));
        }
        if (power.equals("gilgamesh")) {
            read(ArmaduraLayer::warm);
        }
        if (power.equals("todo")) {
            TodoPedras.aquece();
        }
        if (FxShaders.flat()) {
            return;
        }
        switch (power) {
            case "barbanegra" -> BnCrackTex.warm();
            case "gilgamesh" -> GgGl.warm();
            case "jinwoo" -> JwWarm.start();
            case "kakashi" -> EscModel.warm("kakashi_susanoo");
            case "manipulator" -> {
                EscModel.warm("dragao_aizen");
                AizenDragao.aquece();
            }
            case "sasuke" -> EscModel.warm("kirin");
            case "gaara" -> EscModel.warm("mao_areia");
            case "sukuna" -> {
                ShrineModel.warm();
                ShrineOpenScene.shrine();
            }
            default -> {
            }
        }
        UltCena.aquecer(power);
        // (the SubAlmas' attacks are put together on the same pictures: Inumaki's V and Sasuke's Kirin stopped on their first use)
        if (ULTS.contains(power) || ModItems.SOULS.containsKey(power)) {
            UltCena.warm();
            if (FxConfig.attackLight() && FxConfig.effectQuality() > 0 && !com.starkinhon.battlegroundsmod.client.compat.IrisCompat.packOn()) {
                UltCena.aquecerTelas();
            }
        }
    }

    // The code itself is a file per class too, and the first use of a technique read dozens of them from the disk in one frame.
    // They are only read here, nothing in them runs.
    private static void classes() {
        String home = BattlegroundsMod.class.getPackageName();
        Path root = ModList.get().getModFileById(BattlegroundsMod.MODID).getFile().findResource(home.split("\\."));
        List<String> names = new ArrayList<>();
        try (Stream<Path> all = Files.walk(root)) {
            all.forEach(p -> {
                String name = root.relativize(p).toString().replace('\\', '/');
                if (name.endsWith(".class") && !name.startsWith("mixin/")) {
                    names.add(home + "." + name.substring(0, name.length() - ".class".length()).replace('/', '.'));
                }
            });
        } catch (IOException e) {
            BattlegroundsMod.LOGGER.warn("Could not list the mod's code", e);
            return;
        }
        long from = System.nanoTime();
        int n = 0;
        for (String name : names) {
            try {
                Class.forName(name, false, Warm.class.getClassLoader());
                n++;
            } catch (ClassNotFoundException | LinkageError | RuntimeException e) {
                // for a mod that is not here: nobody will ask for it
                BattlegroundsMod.LOGGER.debug("Left for later: {}", name);
            }
        }
        BattlegroundsMod.LOGGER.info("{} of {} classes read ahead in {} ms", n, names.size(), (System.nanoTime() - from) / 1_000_000);
    }

    // Every pose there is, a few at a time: the ones of a soul that shows up meanwhile go in between. A pose read by the move that
    // plays it stopped the game each time (36 to 59 ms, five times in the first fight of Nobara's arena).
    private static void everyAnimation() {
        everyAnimation(KeyframeAnimation.names(), 0, System.nanoTime());
    }

    private static void everyAnimation(List<String> names, int from, long since) {
        int to = Math.min(names.size(), from + 16);
        for (String name : names.subList(from, to)) {
            KeyframeAnimation.of(name);
        }
        if (to < names.size()) {
            read(() -> everyAnimation(names, to, since));
        } else {
            BattlegroundsMod.LOGGER.info("{} poses read ahead in {} ms", names.size(), (System.nanoTime() - since) / 1_000_000);
        }
    }

    // The poses whose names begin with these, and the effects that go with them.
    private static void animations(List<String> prefixes) {
        read(() -> {
            for (String name : KeyframeAnimation.names()) {
                if (prefixes.contains(name.substring(0, Math.max(0, name.indexOf('.')))) && !name.isEmpty()) {
                    KeyframeAnimation.of(name);
                    if (SkillSpecs.exists(name)) {
                        SkillSpecs.get(name, VfxSpec.class, false);
                    }
                }
            }
        });
    }

    // The loading screen waits for what is in line (Preparo).
    static int faltam() {
        return STEPS.size();
    }

    static void adianta(long budget) {
        frame(budget);
    }

    // Once per frame, on the render thread.
    public static void frame() {
        // (behind the X1's VS screen there is time to spare: less is left for the first seconds of the fight)
        frame(com.starkinhon.battlegroundsmod.client.x1.X1Client.carregando() ? LOADING : BUDGET);
    }

    private static void frame(long budget) {
        if (STEPS.isEmpty()) {
            return;
        }
        long until = System.nanoTime() + budget;
        for (int left = STEPS.size(); left > 0 && System.nanoTime() < until; left--) {
            BooleanSupplier s = STEPS.poll();
            try {
                if (!s.getAsBoolean()) {
                    STEPS.add(s);
                }
            } catch (RuntimeException e) {
                BattlegroundsMod.LOGGER.warn("A piece of an effect could not be made ready early", e);
            }
        }
    }
}
