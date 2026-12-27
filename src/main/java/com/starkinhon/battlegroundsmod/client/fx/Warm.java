// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.challenge.ArenaTemplate;
import com.starkinhon.battlegroundsmod.client.KeyframeAnimation;
import com.starkinhon.battlegroundsmod.client.outfit.ArmaduraLayer;
import com.starkinhon.battlegroundsmod.client.fx.gg.GgGl;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwWarm;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;
import com.starkinhon.battlegroundsmod.skill.VfxSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

// Big techniques get ready before they are used: as soon as somebody with that soul is around, its files are read on another
// thread and its meshes and shaders go to the graphics card a little in each frame. Without this the first use of each one did it
// all at once and the game froze for an instant (Stark 2026-12-27). Whoever needs a piece earlier still gets it at once.
public final class Warm {
    // what one frame may spend on it
    private static final long BUDGET = 1_500_000;

    private static final Set<String> SEEN = new HashSet<>();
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
        if (level == null) {
            return;
        }
        if (!common) {
            common = true;
            read(ArenaTemplate::meta);
            animations(List.of("soco", "voo", "pose"));
        }
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity l && l.hasData(ModAttachments.POWER)) {
                String power = l.getData(ModAttachments.POWER).power;
                if (power != null && !SEEN.contains(power)) {
                    SEEN.add(power);
                    start(power);
                }
            }
        }
    }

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
        if (FxShaders.flat()) {
            return;
        }
        switch (power) {
            case "barbanegra" -> BnCrackTex.warm();
            case "gilgamesh" -> GgGl.warm();
            case "jinwoo" -> JwWarm.start();
            case "kakashi" -> EscModel.warm("kakashi_susanoo");
            case "manipulator" -> EscModel.warm("dragao_aizen");
            case "sasuke" -> EscModel.warm("kirin");
            case "gaara" -> EscModel.warm("mao_areia");
            default -> {
            }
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

    // Once per frame, on the render thread.
    public static void frame() {
        if (STEPS.isEmpty()) {
            return;
        }
        long until = System.nanoTime() + BUDGET;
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
