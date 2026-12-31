// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import static com.starkinhon.battlegroundsmod.client.ui.Px.BLACK;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GH;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GW;
import static com.starkinhon.battlegroundsmod.client.ui.Px.R;
import static com.starkinhon.battlegroundsmod.client.ui.Px.T;
import static com.starkinhon.battlegroundsmod.client.ui.Px.WHITE;
import static com.starkinhon.battlegroundsmod.client.ui.Px.rgb;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.client.x1.Beira;
import com.starkinhon.battlegroundsmod.client.x1.Licao;
import com.starkinhon.battlegroundsmod.client.x1.Pergunta;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

// The playable introduction's screen (intro/Intro), painted by x1/Beira, x1/Licao and x1/Pergunta (preview intro.js, approved
// by Stark 2026-12-31): the lessons, with the move and its real key; the goal in the corner; the place's name with who the
// player is there; a line of speech over the hotbar; the white flash of a soul swap with its text and the black between scenes.
// Texts are in the lang files: intro.soulsbattlegrounds.card.<id>(.text/.keys/.button), .goal.<id>, .title.<id>(.sub/.face),
// .say.<id>(.who), .flash.<id>.
public final class IntroHud {
    // the act: who speaks in it, and who the player is
    private static String face = "madara", quem = "madara";
    // the mission
    private static String goal = "";
    private static int count, need;
    private static long goalAt, goalDoneAt = -1;
    // the place's name
    private static String title = "", sub = "";
    private static long titleAt = -1, titleUntil;
    // speech
    private static String who = "", line = "";
    private static long sayAt = -1, sayUntil;
    // white flash, black
    private static float flash, flashTo, black, blackTo;
    private static String flashText = "";
    // the end of act 3: the tunnel's white held over the real world for a moment (its chunks coming in), then faded out
    private static final long UNVEIL_MS = 1200;
    private static long unveilAt = -1;
    private static int loading = -1;
    // Act 3 in the real Shibuya: night on this player's screen only (the world's own time goes on for everyone else)
    private static boolean night;
    // the scene's domains spare this player's screen (the duel at the end: no Brain Damage on it, Stark 2026-11-19)
    private static boolean spared;
    // the station empty and still while the scene is down there (no train, no passengers: Stark 2026-11-19)
    private static boolean quiet;
    // the introduction is on for this player (from its first black to its end): the other HUDs (the quest panel) stay
    // out of it, even in the moments with no goal on screen
    private static boolean running;
    private static long last = System.currentTimeMillis();
    // the server asked "Deseja fazer o Tutorial de Souls?" and the screen is not open yet
    private static boolean askPending;

    private IntroHud() {
    }

    private static String tr(String key, Object... args) {
        return Component.translatable("intro.soulsbattlegrounds." + key, args).getString();
    }

    public static String opt(String key) {
        String k = "intro.soulsbattlegrounds." + key;
        return I18n.exists(k) ? I18n.get(k) : "";
    }

    // "@nome" in the texts is the key the player really uses (Controls), never a fixed letter (Stark 2026-11-25: a friend
    // had U on something else and got stuck on "Desperte suas skills no U").
    private static KeyMapping mapping(String token) {
        var o = Minecraft.getInstance().options;
        return switch (token) {
            case "ability_1" -> Keybinds.ABILITIES.get(0);
            case "ability_2" -> Keybinds.ABILITIES.get(1);
            case "ability_3" -> Keybinds.ABILITIES.get(2);
            case "ultimate" -> Keybinds.ABILITIES.get(3);
            case "ability_4" -> Keybinds.EXTRA_ABILITY;
            case "cycle_attack" -> Keybinds.CYCLE_ATTACK;
            case "use_attack" -> Keybinds.USE_ATTACK;
            case "guard" -> Keybinds.GUARD;
            case "dash" -> Keybinds.DASH;
            case "skills_menu" -> Keybinds.SKILLS_MENU;
            case "toggle_combat" -> Keybinds.TOGGLE_COMBAT;
            case "jump" -> o.keyJump;
            case "sprint" -> o.keySprint;
            case "back" -> o.keyDown;
            case "shift" -> o.keyShift;
            case "hotbar1" -> o.keyHotbarSlots[0];
            case "hotbar2" -> o.keyHotbarSlots[1];
            case "hotbar3" -> o.keyHotbarSlots[2];
            default -> null;
        };
    }

    // The key's name on a keycap: short for the long ones (Ctrl, Alt, Shift), as Controls says it otherwise.
    private static String keyName(KeyMapping m) {
        InputConstants.Key k = m.getKey();
        if (!m.isUnbound() && k.getType() == InputConstants.Type.KEYSYM) {
            switch (k.getValue()) {
                case GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL -> {
                    return "Ctrl";
                }
                case GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT -> {
                    return "Alt";
                }
                case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> {
                    return "Shift";
                }
                default -> {
                }
            }
        }
        String name = m.getTranslatedKeyMessage().getString();
        return name.length() <= 2 ? name.toUpperCase() : name;
    }

    // One word of a keys row: "@guard" is the guard's key, anything else stays as written ("2x").
    private static String cap(String word) {
        KeyMapping m = word.startsWith("@") ? mapping(word.substring(1)) : null;
        return m == null ? word : keyName(m);
    }

    // The words of a keys row, each one already the real key's name (a name may have spaces in it: "Botão 4").
    public static List<String> caps(String row) {
        List<String> out = new ArrayList<>();
        for (String w : row.split(" ")) {
            out.add(cap(w));
        }
        return out;
    }

    // A text with "@name" in it, the names swapped for the real keys.
    public static String keys(String text) {
        if (text.indexOf('@') < 0) {
            return text;
        }
        java.util.regex.Matcher mt = java.util.regex.Pattern.compile("@([a-z_0-9]+)").matcher(text);
        StringBuilder sb = new StringBuilder();
        while (mt.find()) {
            mt.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(cap(mt.group())));
        }
        mt.appendTail(sb);
        return sb.toString();
    }

    // A key of the card that does nothing as it is: no key at all, or the same key as another action (another mod's
    // too). The vanilla hotbar save/load keys (C and X) are left out: they never get in the skills' way.
    // {the card's key, the other key on the same button (null when the card's key is unbound)}, or null when all is fine.
    private static KeyMapping[] clash(List<String[]> rows) {
        var o = Minecraft.getInstance().options;
        for (String[] r : rows) {
            for (String w : r[0].split(" ")) {
                KeyMapping m = w.startsWith("@") ? mapping(w.substring(1)) : null;
                if (m == null) {
                    continue;
                }
                if (m.isUnbound()) {
                    return new KeyMapping[] {m, null};
                }
                for (KeyMapping other : o.keyMappings) {
                    if (other != m && other != o.keySaveHotbarActivator && other != o.keyLoadHotbarActivator && other.same(m)) {
                        return new KeyMapping[] {m, other};
                    }
                }
            }
        }
        return null;
    }

    // From the server (ModPayloads.IntroUi).
    public static void receive(String kind, String id, int a, int b) {
        long now = System.currentTimeMillis();
        switch (kind) {
            case "card" -> Minecraft.getInstance().setScreen(new Licao(id));
            case "goal" -> {
                if (b <= 0) {
                    goal = "";
                    return;
                }
                if (!id.equals(goal)) {
                    goalAt = now;
                    goalDoneAt = -1;
                }
                if (a >= b && count < b) {
                    goalDoneAt = now;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4f, 0.8f));
                }
                goal = id;
                count = a;
                need = b;
            }
            case "title" -> {
                title = tr("title." + id);
                sub = opt("title." + id + ".sub");
                quem = switch (id) {
                    case "deserto" -> "goku";
                    case "shibuya", "metro" -> "itadori";
                    default -> "madara";
                };
                String f = opt("title." + id + ".face");
                face = f.isEmpty() ? face : f;
                titleAt = now;
                titleUntil = now + Math.max(1, a) * 50L;
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_IN, 1f, 1f));
            }
            case "say" -> {
                who = tr("say." + id + ".who");
                line = keys(tr("say." + id));
                sayAt = now;
                sayUntil = now + Math.max(1, a) * 50L;
            }
            case "flash" -> {
                flashTo = a > 0 ? 1 : 0;
                if (a > 0) {
                    flashText = id.isEmpty() ? "" : tr("flash." + id);
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.TOTEM_USE, 1.2f, 0.5f));
                }
            }
            case "black" -> {
                blackTo = a > 0 ? 1 : 0;
                if (a > 0) {
                    // b > 0: black at once, no fade in (entering the world: nothing of it shows before the intro)
                    black = b > 0 ? 1f : Math.max(black, 0.01f);
                } else {
                    loading = -1;
                }
            }
            case "loading" -> loading = a;
            case "night" -> night = a > 0;
            case "spared" -> spared = a > 0;
            case "quiet" -> quiet = a > 0;
            case "run" -> running = a > 0;
            // the question before the scenes: opened once the world is on screen (holdNight), never over the loading one
            case "ask" -> askPending = a > 0;
            // a > 0: the intro played to the end, back in the real world under the tunnel's white (no logo card,
            // Stark 2026-12-02): everything off but that white, which fades out after UNVEIL_MS
            case "clear" -> {
                float white = flash;
                clear();
                if (a > 0 && white > 0) {
                    flash = white;
                    flashTo = 1;
                    flashText = "";
                    unveilAt = now + UNVEIL_MS;
                }
            }
            default -> {
            }
        }
    }

    public static void clear() {
        goal = "";
        titleAt = -1;
        sayAt = -1;
        flash = flashTo = 0;
        black = blackTo = 0;
        unveilAt = -1;
        loading = -1;
        night = false;
        spared = false;
        quiet = false;
        running = false;
        askPending = false;
        if (Minecraft.getInstance().screen instanceof Licao || Minecraft.getInstance().screen instanceof Pergunta) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    // Every frame (BattlegroundsModClient): the client's clock held at night while the scene asks for it (the server's
    // time packets would move it back between frames).
    public static void holdNight() {
        Minecraft mc = Minecraft.getInstance();
        if (askPending && mc.screen == null && mc.player != null && mc.level != null) {
            askPending = false;
            mc.setScreen(new Pergunta());
        }
        if (night && mc.level != null) {
            mc.level.setDayTime(18000L);
        }
        // Waiting on "Desperte suas skills" with the Livro das Almas closed and nothing happening: the soul card comes back
        // (its button opens the book), so a key that does nothing never leaves the player stuck (Stark 2026-11-25).
        long now = System.currentTimeMillis();
        if ("desperte".equals(goal) && count < need && mc.player != null) {
            if (mc.screen != null || idleSince < 0) {
                idleSince = now;
            } else if (now - idleSince > SOUL_CARD_AGAIN_MS) {
                idleSince = now;
                mc.setScreen(new Licao("alma"));
            }
        } else {
            idleSince = -1;
        }
    }

    // How long the soul card waits, the book closed and the skills still asleep, before it comes back.
    private static final long SOUL_CARD_AGAIN_MS = 12_000;
    private static long idleSince = -1;

    public static boolean running() {
        return running;
    }

    public static boolean quiet() {
        return quiet;
    }

    public static boolean spared() {
        return spared;
    }

    public static boolean active() {
        return !goal.isEmpty() || titleAt >= 0 || black > 0 || flash > 0 || sayAt >= 0;
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        if (unveilAt >= 0 && now >= unveilAt) {
            unveilAt = -1;
            flashTo = 0;
        }
        flash = approach(flash, flashTo, dt / 0.25f);
        black = approach(black, blackTo, dt / 0.5f);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !active()) {
            return;
        }
        if (!minecraft.options.hideGui) {
            drawGoal(graphics, now);
            drawTitle(graphics, now);
            drawSay(graphics, now);
        }
    }

    // The flash and the black: a layer of their own over every other one (BattlegroundsModClient registers it
    // last), so nothing of the HUD (the base attack's name, the bars) shows through a fade (Stark 2026-11-19 video).
    // No "loading" bar on the black either: only the fade (Stark: "tira esses carregando o terreno").
    public static void renderCover(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || flash <= 0 && black <= 0) {
            return;
        }
        Px.begin(graphics, -1, -1);
        try {
            if (flash > 0) {
                R(0, 0, GW, GH, WHITE, flash);
                T(flashText, GW / 2f, GH / 2f - 10, rgb(60, 44, 10), 18, true, 0, false, flash);
            }
            if (black > 0) {
                R(0, 0, GW, GH, BLACK, black);
            }
        } finally {
            Px.end();
        }
    }

    // Covering the screen right now (black or white): the world's "loading terrain" screen is not shown over it.
    public static boolean covering() {
        return blackTo > 0 || black > 0.5f || flashTo > 0;
    }

    private static float approach(float v, float to, float step) {
        return v < to ? Math.min(to, v + step) : Math.max(to, v - step);
    }

    // ---- the goal in the corner, the place's name and the lines of speech (x1/Beira)
    private static void drawGoal(GuiGraphics g, long now) {
        if (goal.isEmpty()) {
            return;
        }
        if (titleAt >= 0 && now <= titleUntil) {
            // the place's name has the screen: the goal comes in after it
            goalAt = now;
            return;
        }
        float in = 1 - Math.min(1, (now - goalAt) / 300f);
        Beira.tiras(g, List.of(new Beira.Tira(quem, tr("introducao"), keys(tr("goal." + goal)), Beira.rampaDe(quem), count, need, null, "", -in * in * in * 230, 176,
                goalDoneAt < 0 ? 0 : Math.min(1, (now - goalDoneAt) / 350f))), 10, "", 1);
    }

    private static void drawTitle(GuiGraphics g, long now) {
        if (titleAt < 0) {
            return;
        }
        if (now > titleUntil) {
            titleAt = -1;
            return;
        }
        Beira.lugar(g, quem, title, sub, now - titleAt, titleUntil - now);
    }

    private static void drawSay(GuiGraphics g, long now) {
        if (sayAt < 0) {
            return;
        }
        if (now > sayUntil) {
            sayAt = -1;
            return;
        }
        // over the whole bottom stack: the base attack's name (BaseAttacks), and the action bar message StatusBars lifts
        // above it, with room for two lines of it (Stark 2026-11-19: the line sat on top of "Ataque de Barragem")
        var mc = Minecraft.getInstance();
        float teto = BaseAttacks.stackTop == Integer.MIN_VALUE ? g.guiHeight() - 60 : BaseAttacks.stackTop - 2 * (mc.font.lineHeight + 3);
        Beira.fala(g, face, who, line, now - sayAt, sayUntil - now, teto);
    }

    // ---- what the lessons need (x1/Licao)

    // A key that does nothing as it is gets one line saying so, naming the other key and its mod (Stark 2026-12-03: "conflicts
    // with another key" left him guessing which); "" = all fine.
    public static String conflito(List<String[]> rows) {
        KeyMapping[] bad = clash(rows);
        return bad == null ? "" : bad[1] == null ? tr("card.conflito", keyName(bad[0]))
                : tr("card.conflito_com", keyName(bad[0]), Component.translatable(bad[1].getName()).getString(), Component.translatable(bad[1].getCategory()).getString());
    }

    // The question was left for the game's menu: it comes again.
    public static void perguntaDeNovo() {
        askPending = true;
    }

    public static boolean repeat(String k) {
        return k.matches("\\d+x");
    }

    public static List<String[]> pairs(String raw) {
        List<String[]> out = new ArrayList<>();
        if (raw.isEmpty()) {
            return out;
        }
        for (String row : raw.split("\\|")) {
            int i = row.indexOf('=');
            out.add(i < 0 ? new String[] {row, ""} : new String[] {row.substring(0, i), row.substring(i + 1)});
        }
        return out;
    }
}
