// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import net.neoforged.neoforge.common.ModConfigSpec;

// Client options for the screen effects (Mods > Battlegrounds > Config). Players who get bothered by flashing
// can turn the impact frames down to a soft grey version, or off.
public final class FxConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue IMPACT_FRAMES = BUILDER
            .comment("Black and white / inverted frames on big hits (anime style).")
            .define("impactFrames", true);
    public static final ModConfigSpec.BooleanValue REDUCED_FLASH = BUILDER
            .comment("Softer impact frames and flashes, for players sensitive to flashing lights.")
            .define("reducedFlash", false);
    public static final ModConfigSpec.BooleanValue DISTORTION = BUILDER
            .comment("Space bending around big powers.")
            .define("distortion", true);
    public static final ModConfigSpec.BooleanValue RADIAL_BLUR = BUILDER
            .comment("Speed blur toward the center of an impact.")
            .define("radialBlur", true);
    public static final ModConfigSpec.BooleanValue BLOOM = BUILDER
            .comment("Light from fire, flares and beams spills around them.")
            .define("bloom", true);
    public static final ModConfigSpec.BooleanValue REALISMO = BUILDER
            .comment("Realistic volumes (tornado, fire, smoke, fireball, lava, wind) drawn over the world.")
            .define("realism", true);
    public static final ModConfigSpec.IntValue REALISMO_QUALITY = BUILDER
            .comment("Quality of the realistic volumes: 1 fast, 2 normal, 3 high (more steps and detail, heavier).")
            .defineInRange("realismQuality", 2, 1, 3);
    // Shader packs (Iris): the effects are drawn after the pack's finished picture, so they keep their full look. Off is
    // the old simple look (no glow, bloom or soft edges), kept in case some pack shows something wrong.
    public static final ModConfigSpec.BooleanValue SHADER_PACK_FULL = BUILDER
            .comment("With a shader pack on (Iris): effects keep their full look (glow, bloom, bending, blur). Off: the simple look.")
            .define("shaderPackFullEffects", true);
    public static final ModConfigSpec.DoubleValue SHAKE = BUILDER
            .comment("How much the camera shakes (0 turns it off).")
            .defineInRange("shake", 1.0, 0.0, 2.0);

    public static final ModConfigSpec.BooleanValue FORM_KANJI = BUILDER
            .comment("Kokushibo's form names in kanji beside him when he uses a Moon Breathing form (/souls kanji desativar).")
            .define("formKanji", true);

    public static final ModConfigSpec.IntValue INVENTORY_STYLE = BUILDER
            .comment("Survival inventory look: 0 soul colored dark, 1 soul colored light, 2 Minecraft's default.")
            .defineInRange("inventoryStyle", 0, 0, 2);

    // ---- the Experiência do jogador menu (client/SoulsSettingsScreen, key O). The defaults keep the game as it was.
    public static final ModConfigSpec.IntValue EFFECT_QUALITY = BUILDER
            .comment("Effects quality: 0 low, 1 medium, 2 high (the full look). Low and medium cut particles and the realistic volumes' detail.")
            .defineInRange("effectQuality", 2, 0, 2);
    public static final ModConfigSpec.BooleanValue FEW_DEBRIS = BUILDER
            .comment("Fewer blocks flying out of destruction, and they go away sooner.")
            .define("fewDebris", false);
    public static final ModConfigSpec.IntValue AURA_MODE = BUILDER
            .comment("Combat aura: 2 full, 1 light (fewer particles, no outline), 0 off.")
            .defineInRange("auraMode", 2, 0, 2);
    public static final ModConfigSpec.BooleanValue BLADE_TRAILS = BUILDER
            .comment("The blade's trail on sword moves.")
            .define("bladeTrails", true);
    public static final ModConfigSpec.BooleanValue AMBIENT = BUILDER
            .comment("The biomes' ambient particles (leaves, petals, mist sheets, ash, pollen...).")
            .define("ambientParticles", true);
    public static final ModConfigSpec.IntValue EFFECT_RANGE = BUILDER
            .comment("How far auras, blade trails and particles are drawn: 0 16 blocks, 1 32, 2 64, 3 no limit.")
            .defineInRange("effectRange", 3, 0, 3);
    public static final ModConfigSpec.BooleanValue OTHERS_LIGHT = BUILDER
            .comment("Other players' auras and blade trails in a light version (multiplayer).")
            .define("othersLight", false);
    // The light a charging attack throws on the place round it (Goku's Kamehameha and Genki Dama turning it blue). With a
    // shader pack on it is always off, like the expansions: the pack has its own light.
    public static final ModConfigSpec.BooleanValue ATTACK_LIGHT = BUILDER
            .comment("Charging attacks light up the place round them (the Kamehameha and the Genki Dama turn it blue). Always off with a shader pack.")
            .define("attackLight", true);
    // Attacks of two people in the same place sink into each other's smoke (client/fx/ult/UltCena.mistura). Each one's own choice.
    public static final ModConfigSpec.BooleanValue ATTACK_BLEND = BUILDER
            .comment("Attacks sink into the smoke and fire of another person's attack instead of showing whole on top of it. Off with a shader pack, on low effects quality or with attackLight off.")
            .define("attackBlend", true);
    // The light camera of the big ults (client/fx/ult/UltCena): it opens and tilts up while yours is on, and comes back at once
    // when you are hit. Only for whoever used the attack.
    public static final ModConfigSpec.BooleanValue ULT_CAMERA = BUILDER
            .comment("Your third person camera opens up during your biggest attacks (Meteor, Purple, Planetary Destruction...) and stays further back in the Gears 3, 4 and 5. Aim and controls stay the same.")
            .define("ultCamera", true);
    // Night vision by itself when the light at the player's eyes is zero or nearly (client/fx/NightSight, Stark 2026-12-03).
    public static final ModConfigSpec.BooleanValue AUTO_NIGHT_VISION = BUILDER
            .comment("Night vision by itself in pitch black places (deep caves dug in a fight). Only on your screen, no effect icon.")
            .define("autoNightVision", true);
    public static final ModConfigSpec.BooleanValue AUTO_TRACK = BUILDER
            .comment("Missions are tracked on the corner by themselves (the structure you are in, the next step of the Caminho).")
            .define("autoTrackMissions", true);
    // Holding the missions key (J) hides the missions in the corner, holding it again shows them (Stark 2026-12-01).
    public static final ModConfigSpec.BooleanValue QUEST_HUD_HIDDEN = BUILDER
            .comment("The missions in the corner are hidden (hold the missions key to hide or show them).")
            .define("questHudHidden", false);
    public static final ModConfigSpec.BooleanValue COOLDOWN_NUMBERS = BUILDER
            .comment("The seconds left on a skill's cooldown, over its icon.")
            .define("cooldownNumbers", true);
    public static final ModConfigSpec.BooleanValue HINTS = BUILDER
            .comment("Hint bubbles and cards (the soul swap card, the Souls world type bubble).")
            .define("hints", true);
    // The tutorials already seen on this PC (client/DiarioTutorial, client/FirstTips): each shows once, on any world.
    // "Mostrar dicas de novo" in the Experiência do jogador menu empties it.
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> TUTORIALS_SEEN = BUILDER
            .comment("Tutorials and first-time tips already shown on this PC.")
            .defineListAllowEmpty("tutorialsSeen", java.util.List.of(), () -> "", o -> o instanceof String);

    // The pixel blood (client/fx/BloodFx). On (medium) by default since Stark 2026-11-26 (it was off since 2026-11-23); the
    // player turns it down or off in the Experiência do jogador menu.
    public static final ModConfigSpec.IntValue BLOOD = BUILDER
            .comment("Pixel blood on hits: 0 off, 1 a little, 2 medium, 3 more.")
            .defineInRange("blood", 2, 0, 3);
    // Config files made while the blood was off by default hold blood = 0 without the player ever choosing it: the first
    // world joined with this version turns it on once (client/SoulsSettingsScreen.onLogin), then the player's choice stays.
    public static final ModConfigSpec.BooleanValue BLOOD_DEFAULT_ON = BUILDER
            .comment("Already turned the blood on once when it became on by default (set by the mod, no need to touch).")
            .define("bloodDefaultOnDone", false);

    // The Técnicas tab of the Experiência do jogador menu (Stark 2026-11-26, after the test with friends): a learned
    // technique can be turned off (the flight got in the way in PvP). The server keeps the choice (world/SoulsRules).
    public static final ModConfigSpec.BooleanValue FLIGHT_ON = BUILDER
            .comment("The learned flight (jump twice to take off). Off: no take-off, the double jump is the normal one.")
            .define("flight", true);
    public static final ModConfigSpec.BooleanValue TELEPORT_ON = BUILDER
            .comment("The teleport to the target (Ctrl twice).")
            .define("teleport", true);
    public static final ModConfigSpec.BooleanValue REVERSE_ON = BUILDER
            .comment("The learned Reverse Cursed Technique (hold N).")
            .define("reverseCurse", true);
    public static final ModConfigSpec.BooleanValue GORE = BUILDER
            .comment("Small flesh bits on the finishers (only with the blood on).")
            .define("gore", true);

    public static final ModConfigSpec.BooleanValue COMPACT_COLUMN = BUILDER
            .comment("The skills column on the right one GUI scale smaller (at GUI scale 4 it looks like scale 3).")
            .define("compactSkillColumn", false);

    public static final ModConfigSpec.BooleanValue HUD_RPG = BUILDER
            .comment("Life and food as slanted bars instead of Minecraft's hearts and food.")
            .define("hudRpg", false);

    // The mod's own combat camera (client/ShoulderCam, Stark 2026-12-03): over the shoulder in place of the F5 back view.
    // Off with Shoulder Surfing installed (that one runs).
    public static final ModConfigSpec.BooleanValue COMBAT_CAMERA = BUILDER
            .comment("Over-the-shoulder combat camera in place of Minecraft's back view (F5). Not used with Shoulder Surfing installed.")
            .define("combatCamera", true);
    public static final ModConfigSpec.IntValue COMBAT_CAMERA_DISTANCE = BUILDER
            .comment("Combat camera distance: 0 near, 1 normal, 2 far.")
            .defineInRange("combatCameraDistance", 1, 0, 2);
    public static final ModConfigSpec.BooleanValue COMBAT_CAMERA_LEFT = BUILDER
            .comment("Combat camera over the left shoulder (the swap shoulder key changes it).")
            .define("combatCameraLeft", false);
    // Set by client/ShoulderCam the first time a world is joined without Shoulder Surfing: the player starts in the combat
    // camera, once. After that the player's own F5 choice is kept.
    public static final ModConfigSpec.BooleanValue COMBAT_CAMERA_SETUP = BUILDER
            .comment("Already started in the combat camera once (set by the mod, no need to touch).")
            .define("combatCameraSetupDone", false);

    // Set by client/ShoulderSurfingSetup the first time a world is joined with Shoulder Surfing installed (Stark
    // 2026-11-23): its camera starts coupled, once. After that the player's own choice is kept.
    public static final ModConfigSpec.BooleanValue SHOULDER_SURFING_SETUP = BUILDER
            .comment("Already turned Shoulder Surfing's camera coupling on once (set by the mod, no need to touch).")
            .define("shoulderSurfingSetupDone", false);

    // Set by client/NarratorSetup the first time a world is joined (Stark 2026-11-26): the narrator's Ctrl + B shortcut
    // comes off, once. After that the player's own choice is kept.
    public static final ModConfigSpec.BooleanValue NARRATOR_SETUP = BUILDER
            .comment("Already turned Minecraft's narrator shortcut (Ctrl + B) off once (set by the mod, no need to touch).")
            .define("narratorSetupDone", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FxConfig() {
    }

    // Reading a value before the file loads throws, so effects fall back to the defaults.
    public static boolean on(ModConfigSpec.BooleanValue value) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return value.getDefault();
        }
    }

    public static boolean formKanji() {
        return on(FORM_KANJI);
    }

    // Turns the form kanji on or off and saves it in the client config file.
    public static void setFormKanji(boolean value) {
        try {
            FORM_KANJI.set(value);
            SPEC.save();
        } catch (IllegalStateException e) {
            // the file isn't loaded yet: it stays for this session only
        }
    }

    public static int inventoryStyle() {
        try {
            return INVENTORY_STYLE.get();
        } catch (IllegalStateException e) {
            return INVENTORY_STYLE.getDefault();
        }
    }

    // Picked with the buttons under the inventory (CrystalInventory); saved in the client config file.
    public static void setInventoryStyle(int value) {
        try {
            INVENTORY_STYLE.set(value);
            SPEC.save();
        } catch (IllegalStateException e) {
            // the file isn't loaded yet: it stays for this session only
        }
    }

    public static int realismQuality() {
        int q;
        try {
            q = REALISMO_QUALITY.get();
        } catch (IllegalStateException e) {
            q = REALISMO_QUALITY.getDefault();
        }
        // low effects: the fast volumes; medium: at most normal; high: as picked
        return Math.min(q, effectQuality() + 1);
    }

    // ---- the Experiência do jogador menu

    static int num(ModConfigSpec.IntValue value) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return value.getDefault();
        }
    }

    // Saves a value in the client config file (the menu's buttons). Before the file loads it does nothing.
    public static <T> void set(ModConfigSpec.ConfigValue<T> value, T to) {
        try {
            value.set(to);
            SPEC.save();
        } catch (IllegalStateException e) {
            // the file isn't loaded yet
        }
    }

    public static boolean get(ModConfigSpec.BooleanValue value) {
        return on(value);
    }

    public static int get(ModConfigSpec.IntValue value) {
        return num(value);
    }

    public static int effectQuality() {
        return num(EFFECT_QUALITY);
    }

    // How many of the particles are kept: all on high.
    public static float particleScale() {
        return switch (effectQuality()) {
            case 0 -> 0.3f;
            case 1 -> 0.6f;
            default -> 1f;
        };
    }

    // A count of particles cut down by the quality (never to 0 when there was any).
    public static int particles(int count) {
        if (count <= 0 || effectQuality() >= 2) {
            return count;
        }
        return Math.max(1, Math.round(count * particleScale()));
    }

    public static boolean fewDebris() {
        return on(FEW_DEBRIS);
    }

    public static int auraMode() {
        return num(AURA_MODE);
    }

    public static boolean bladeTrails() {
        return on(BLADE_TRAILS);
    }

    public static boolean ambient() {
        return on(AMBIENT);
    }

    public static boolean attackLight() {
        return on(ATTACK_LIGHT);
    }

    public static boolean attackBlend() {
        return on(ATTACK_BLEND);
    }

    public static boolean autoNightVision() {
        return on(AUTO_NIGHT_VISION);
    }

    // Blocks; Double.MAX_VALUE with no limit (the default).
    public static double effectRange() {
        return switch (num(EFFECT_RANGE)) {
            case 0 -> 16;
            case 1 -> 32;
            case 2 -> 64;
            default -> Double.MAX_VALUE;
        };
    }

    public static boolean othersLight() {
        return on(OTHERS_LIGHT);
    }

    public static boolean autoTrack() {
        return on(AUTO_TRACK);
    }

    public static boolean questHudHidden() {
        return on(QUEST_HUD_HIDDEN);
    }

    public static boolean cooldownNumbers() {
        return on(COOLDOWN_NUMBERS);
    }

    public static boolean hudRpg() {
        return on(HUD_RPG);
    }

    public static boolean compactColumn() {
        return on(COMPACT_COLUMN);
    }

    public static boolean hints() {
        return on(HINTS);
    }

    // Seen this tutorial or tip already (on this PC)? Before the file loads: no, but it isn't saved either.
    public static boolean seen(String id) {
        try {
            return TUTORIALS_SEEN.get().contains(id);
        } catch (IllegalStateException e) {
            return SEEN_SESSION.contains(id);
        }
    }

    public static void markSeen(String id) {
        SEEN_SESSION.add(id);
        try {
            java.util.List<String> list = new java.util.ArrayList<>(TUTORIALS_SEEN.get());
            if (!list.contains(id)) {
                list.add(id);
                TUTORIALS_SEEN.set(list);
                SPEC.save();
            }
        } catch (IllegalStateException e) {
            // the file isn't loaded yet: it stays for this session only
        }
    }

    // Some tutorial or tip was already shown on this PC.
    public static boolean anySeen() {
        try {
            return !TUTORIALS_SEEN.get().isEmpty() || !SEEN_SESSION.isEmpty();
        } catch (IllegalStateException e) {
            return !SEEN_SESSION.isEmpty();
        }
    }

    // "Mostrar dicas de novo": every tutorial and tip shows again.
    public static void resetSeen() {
        SEEN_SESSION.clear();
        try {
            TUTORIALS_SEEN.set(java.util.List.of());
            SPEC.save();
        } catch (IllegalStateException e) {
            // the file isn't loaded yet
        }
    }

    private static final java.util.Set<String> SEEN_SESSION = new java.util.HashSet<>();

    public static float shake() {
        try {
            return SHAKE.get().floatValue();
        } catch (IllegalStateException e) {
            return 1;
        }
    }

    public static boolean flight() {
        return on(FLIGHT_ON);
    }

    public static boolean teleport() {
        return on(TELEPORT_ON);
    }

    public static boolean reverse() {
        return on(REVERSE_ON);
    }

    // Once per config file: the blood off from the old default goes on (see BLOOD_DEFAULT_ON).
    public static void bloodDefaultOn() {
        if (get(BLOOD_DEFAULT_ON)) {
            return;
        }
        if (num(BLOOD) == 0) {
            set(BLOOD, 2);
        }
        set(BLOOD_DEFAULT_ON, true);
    }

    public static int blood() {
        return num(BLOOD);
    }

    public static boolean gore() {
        return on(GORE);
    }
}
