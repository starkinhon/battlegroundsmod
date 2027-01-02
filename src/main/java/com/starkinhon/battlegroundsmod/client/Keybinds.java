// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;

// The power's skills (Z, X, C, V: index in ABILITIES = ability slot, with Shift held the Shift variant; B for a fifth skill) and the base fighting keys: R cycles the base
// attack selector (Shift + R goes back), G uses the selected base attack, F holds the guard, Left Alt dashes U opens the skill constellation, K turns combat mode on or off and N (held) heals with the Reversão. All can be changed in Controls.
public final class Keybinds {
    private static final String CATEGORY = "key.categories.soulsbattlegrounds";

    public static final List<KeyMapping> ABILITIES = List.of(
            key("ability_1", GLFW.GLFW_KEY_Z),
            key("ability_2", GLFW.GLFW_KEY_X),
            key("ability_3", GLFW.GLFW_KEY_C),
            key("ultimate", GLFW.GLFW_KEY_V));
    public static final KeyMapping EXTRA_ABILITY = key("ability_4", GLFW.GLFW_KEY_B);
    public static final KeyMapping CYCLE_ATTACK = key("cycle_attack", GLFW.GLFW_KEY_R);
    public static final KeyMapping USE_ATTACK = key("use_attack", GLFW.GLFW_KEY_G);
    public static final KeyMapping GUARD = key("guard", GLFW.GLFW_KEY_F);
    public static final KeyMapping DASH = key("dash", GLFW.GLFW_KEY_LEFT_ALT);
    // Opens the power's constellation (its skills with names and descriptions).
    public static final KeyMapping SKILLS_MENU = key("skills_menu", GLFW.GLFW_KEY_U);
    // Turns combat mode on (it stays on until pressed again) or off. K is free in vanilla and in the mod.
    public static final KeyMapping TOGGLE_COMBAT = key("toggle_combat", GLFW.GLFW_KEY_K);
    // The soul's own key. Kokushibo: stretches his sword (the awakened forms on Z, X, C, B and V, the 16th on Shift + V) or
    // brings it back. Luffy: one Gear up, Shift + H one Gear down (Stark 2026-11-26). H is free in vanilla and in the mod.
    public static final KeyMapping STRETCH_SWORD = key("stretch_sword", GLFW.GLFW_KEY_H);
    // Opens the Diário de Missões (the map of the structures and their missions).
    public static final KeyMapping MISSIONS = key("missions", GLFW.GLFW_KEY_J);
    // Hold to heal with the Reversão (universe/ReverseCurse, taught by the Shoko). N is free in vanilla and in the mod.
    public static final KeyMapping REVERSE = key("reverse", GLFW.GLFW_KEY_N);
    // The Scouter's scan (client/ScouterHud.scan), only while it is worn. Y is free in vanilla and in the mod.
    public static final KeyMapping SCOUTER_SCAN = key("scouter_scan", GLFW.GLFW_KEY_Y);
    // Opens the Experiência do jogador (SoulsSettingsScreen). O is free in vanilla, in the mod and in Shoulder Surfing.
    public static final KeyMapping SETTINGS = key("player_settings", GLFW.GLFW_KEY_O);
    // Hold to meditate: the Modo Sábio technique (universe/SageMode, 3 s still), and on a stone of the Fonte dos Sábios
    // (Myoboku) the stone's bar, let go on the green. Shift was the
    // key before; Stark 2026-12-04 moved it to M, since Shift held still now charges the super jump. M is free in vanilla
    // and in the mod.
    public static final KeyMapping MEDITATE = key("meditate", GLFW.GLFW_KEY_M);

    public static final List<KeyMapping> ALL = List.of(ABILITIES.get(0), ABILITIES.get(1), ABILITIES.get(2), ABILITIES.get(3),
            EXTRA_ABILITY, CYCLE_ATTACK, USE_ATTACK, GUARD, DASH, SKILLS_MENU, TOGGLE_COMBAT, STRETCH_SWORD, MISSIONS, REVERSE, SCOUTER_SCAN, SETTINGS, MEDITATE);

    private Keybinds() {
    }

    // Whether the server was last told a skill key is down.
    private static boolean abilityHeld;
    // Whether the server was last told the Reversão key is down.
    private static boolean reverseHeld;
    // Whether the server was last told the meditation key is down.
    private static boolean meditateHeld;
    // Whether each skill key (the 4 slots, then the extra one) was down last tick. Holding a key makes the system repeat
    // its press (like holding Q drops item after item); only a press of a key that was up counts as a new use, so
    // holding a key is one use, never many.
    private static final boolean[] WAS_DOWN = new boolean[9];
    // WAS_DOWN slots of the toggle keys: held, the system repeated the press and K flipped combat on and off every few
    // ticks (same as the #127 skill keys), the sword stretched and shrank, the attack list spun.
    private static final int TOGGLE_INDEX = 5;
    private static final int STRETCH_INDEX = 6;
    private static final int CYCLE_INDEX = 7;
    // The base attack's key too: held, a Forte or Barragem that ended started again by itself.
    private static final int USE_INDEX = 8;
    // Ticks the missions key has been down (0 = up), and how long a hold is: past it the key hides or shows the
    // missions in the corner instead of opening the Diário.
    private static int missionsHeld;
    private static int skipHeld;
    private static final int MISSIONS_HOLD = 10;

    // The missions key closed the Diário (x1/Diario): ignored until it comes up.
    public static void missionsClosed() {
        missionsHeld = -1;
    }
    // Whether the mouse's use button was down last tick (the shortcut for the Z, see zShortcut).
    private static boolean useWasDown;

    // The mouse's use button (right button on a normal mouse) as a shortcut for the Z: the same use with the same
    // cooldown, held = the Z held, the other skills as always (Stark 2026-11-29). PunchInput cancels the vanilla use
    // meanwhile.
    // - Todo, in combat mode: the Boogie Woogie ("deixar a gameplay dele mais rapida"); out of it the button still places
    //   blocks and eats.
    // - Nanami, with his cleaver in the main hand: the 7:3 (the swords' passive as Stark first meant it; the cleaver's
    //   plain hit no longer marks).
    public static boolean zShortcut(Minecraft minecraft) {
        var player = minecraft.player;
        if (player == null || player.isSpectator() || minecraft.screen != null
                || !com.starkinhon.battlegroundsmod.combat.CombatMode.fighter(player)) {
            return false;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        if ("todo".equals(data.power)) {
            return data.combat;
        }
        return "nanami".equals(data.power)
                && player.getMainHandItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.NanamiBladeItem;
    }

    // A real press of the key this tick (not the system repeating it while held). The clicks are always drained.
    private static boolean pressed(KeyMapping key, int index) {
        boolean down = key.isDown();
        boolean wasDown = WAS_DOWN[index];
        WAS_DOWN[index] = down;
        boolean clicked = false;
        while (key.consumeClick()) {
            clicked = true;
        }
        return clicked && !wasDown;
    }

    // The skill key pressed last: the clash de poderes tells the player to mash it (ClashFx).
    private static KeyMapping lastAbility;

    public static KeyMapping lastAbility() {
        return lastAbility != null ? lastAbility : ABILITIES.get(0);
    }

    // The key of a skill slot (a Shift variant uses its normal skill's key).
    public static KeyMapping forSlot(Power power, int slot) {
        int key = power.slotKey(slot);
        return key == 4 ? EXTRA_ABILITY : ABILITIES.get(key);
    }

    // Shift + a key whose Shift variant holds another soul's skill (the Dungeon's Montar Kit, SkillSwap) sends that variant, also on a
    // soul with no Shift skills of its own (the Shift key is otherwise ignored there).
    private static int kitShift(Minecraft minecraft, int key, int slot) {
        int variant = com.starkinhon.battlegroundsmod.power.SkillSwap.shiftOf(key);
        if (variant >= 0 && minecraft.player != null && minecraft.options.keyShift.isDown()
                && com.starkinhon.battlegroundsmod.power.SkillSwap.ref(minecraft.player, variant) != null) {
            return variant;
        }
        return slot;
    }

    private static KeyMapping key(String name, int defaultKey) {
        return new KeyMapping("key.soulsbattlegrounds." + name, InputConstants.Type.KEYSYM, defaultKey, CATEGORY);
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean ready = minecraft.player != null && minecraft.screen == null;
        // a guest's skill and fighting keys are its own mod's (it reads these same keys, see convidado/Teclas)
        boolean guest = minecraft.player != null && com.starkinhon.battlegroundsmod.convidado.Convidados.e(minecraft.player);
        // Down before the use, so a charged skill knows the key is held from its first tick.
        boolean shortcut = ready && zShortcut(minecraft);
        boolean useDown = shortcut && minecraft.options.keyUse.isDown();
        boolean held = ready && !guest && (EXTRA_ABILITY.isDown() || ABILITIES.stream().anyMatch(KeyMapping::isDown) || useDown);
        if (held != abilityHeld) {
            abilityHeld = held;
            PacketDistributor.sendToServer(new ModPayloads.AbilityHold(held));
        }
        // Only sent with a connection: logged out, the server is told again (key up) as soon as the next world starts.
        // turned off in the Experiência do jogador menu (Técnicas tab): N does nothing
        boolean reverse = ready && com.starkinhon.battlegroundsmod.client.fx.FxConfig.reverse() && REVERSE.isDown();
        if (reverse != reverseHeld && minecraft.getConnection() != null) {
            reverseHeld = reverse;
            PacketDistributor.sendToServer(new ModPayloads.ReverseHold(reverse));
        }
        boolean meditate = ready && MEDITATE.isDown();
        if (meditate != meditateHeld && minecraft.getConnection() != null) {
            meditateHeld = meditate;
            PacketDistributor.sendToServer(new ModPayloads.MeditateHold(meditate));
        }
        while (MEDITATE.consumeClick()) {
            // held, never pressed: only isDown counts
        }
        while (REVERSE.consumeClick()) {
            // held, never pressed: only isDown counts
        }
        while (SCOUTER_SCAN.consumeClick()) {
            if (ready) {
                ScouterHud.scan();
            }
        }
        Power power = ready ? Powers.get(minecraft.player.getData(ModAttachments.POWER).power) : null;
        boolean shift = power != null && minecraft.options.keyShift.isDown()
                && com.starkinhon.battlegroundsmod.client.fx.LuffyFx.shift(power, minecraft.player.getId());
        for (int slot = 0; slot < ABILITIES.size() && !guest; slot++) {
            if (pressed(ABILITIES.get(slot), slot)) {
                if (ready) {
                    lastAbility = ABILITIES.get(slot);
                    PacketDistributor.sendToServer(new ModPayloads.UseAbility(kitShift(minecraft, slot,
                            power == null ? slot : power.keySlot(slot, shift))));
                }
            }
        }
        // The shortcut: a press of the use button is a press of the Z (always the Z's own skill, Shift or not)
        if (useDown && !useWasDown) {
            lastAbility = ABILITIES.get(0);
            PacketDistributor.sendToServer(new ModPayloads.ZShortcut());
        }
        useWasDown = useDown;
        if (!guest && pressed(EXTRA_ABILITY, 4)) {
            if (ready) {
                lastAbility = EXTRA_ABILITY;
                PacketDistributor.sendToServer(new ModPayloads.UseAbility(kitShift(minecraft, PowerData.SLOT_EXTRA,
                        power == null ? PowerData.SLOT_EXTRA : power.keySlot(4, shift))));
            }
        }
        boolean hasPower = ready && com.starkinhon.battlegroundsmod.combat.CombatMode.fighter(minecraft.player);
        while (SKILLS_MENU.consumeClick()) {
            if (ready) {
                PowerSelectScreen.open();
            }
        }
        while (SETTINGS.consumeClick()) {
            if (ready) {
                SoulsSettingsScreen.open();
            }
        }
        // The missions key (J unless remapped): a tap opens the Diário as before, held MISSIONS_HOLD ticks it hides or
        // shows the missions in the corner (QuestHud) and letting go then opens nothing (Stark 2026-12-01). The Diário
        // opens when the key comes up, since only then a tap is told from a hold.
        boolean missionsClicked = false;
        while (MISSIONS.consumeClick()) {
            missionsClicked = true;
        }
        if (missionsHeld < 0) {
            // the key closed the Diário: still down, it neither opens it again nor hides the missions
            if (!MISSIONS.isDown()) {
                missionsHeld = 0;
            }
        } else if (ready && MISSIONS.isDown()) {
            missionsHeld++;
            if (missionsHeld == MISSIONS_HOLD) {
                QuestHud.toggleHidden();
            }
        } else {
            // a tap shorter than a tick never shows as down: its click alone counts
            boolean tap = missionsHeld > 0 ? missionsHeld < MISSIONS_HOLD : missionsClicked;
            missionsHeld = 0;
            if (tap && minecraft.screen == null) {
                minecraft.setScreen(new com.starkinhon.battlegroundsmod.client.x1.Diario());
            }
        }
        if (guest) {
            BaseAttacks.holdKey(false);
            skipHeld = 0;
            return;
        }
        if (pressed(TOGGLE_COMBAT, TOGGLE_INDEX) && hasPower) {
            PacketDistributor.sendToServer(new ModPayloads.ToggleCombat());
        }
        // Jinwoo, H held for a second: he leaves the soul the end of the fight waits for (Extracao.skip; the server knows if there is one)
        skipHeld = hasPower && STRETCH_SWORD.isDown() && com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.is(minecraft.player) ? skipHeld + 1 : 0;
        if (skipHeld == 20) {
            PacketDistributor.sendToServer(new ModPayloads.JwAsk(com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet.ASK_SKIP, new float[0], ""));
        }
        if (pressed(STRETCH_SWORD, STRETCH_INDEX) && hasPower) {
            PacketDistributor.sendToServer(new ModPayloads.StretchSword(minecraft.options.keyShift.isDown()));
        }
        if (pressed(CYCLE_ATTACK, CYCLE_INDEX) && hasPower) {
            BaseAttacks.cycle(minecraft.options.keyShift.isDown());
        }
        // Down before the use, so the server already knows the key is held when the attack starts.
        BaseAttacks.holdKey(hasPower && (USE_ATTACK.isDown() || AirFightClient.barrageKeyHeld()));
        if (pressed(USE_ATTACK, USE_INDEX) && hasPower) {
            BaseAttacks.use();
        }
    }
}
