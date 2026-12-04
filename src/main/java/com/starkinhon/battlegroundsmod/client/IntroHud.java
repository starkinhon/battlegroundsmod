// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import static com.starkinhon.battlegroundsmod.client.ui.Px.BLACK;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GH;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GOLD;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GW;
import static com.starkinhon.battlegroundsmod.client.ui.Px.MUTED;
import static com.starkinhon.battlegroundsmod.client.ui.Px.P;
import static com.starkinhon.battlegroundsmod.client.ui.Px.R;
import static com.starkinhon.battlegroundsmod.client.ui.Px.T;
import static com.starkinhon.battlegroundsmod.client.ui.Px.TEXT;
import static com.starkinhon.battlegroundsmod.client.ui.Px.VEIL;
import static com.starkinhon.battlegroundsmod.client.ui.Px.WHITE;
import static com.starkinhon.battlegroundsmod.client.ui.Px.clamp;
import static com.starkinhon.battlegroundsmod.client.ui.Px.mix;
import static com.starkinhon.battlegroundsmod.client.ui.Px.rgb;
import static com.starkinhon.battlegroundsmod.client.ui.Px.tw;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.client.ui.SkinDraw;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

// The playable introduction's screen (intro/Intro), the approved preview "Introdução" on the menus' pixel grid
// (client/ui/Px, the Diário de Missões family; Stark 2026-11-19: no vanilla tooltip look):
// - the teaching card: a page of the Livro das Almas with a ribbon in the scene's color, the title with a brush stroke
//   under it, one line of what is going on, the keys as real keycaps (a repeated press is the key once and "2x", never
//   the key twice), the air moves' cards, and the button as a spacebar. The game pauses on it (single player).
// - the mission in the corner (a strip of the book: face, place, what to do, a brush stroke of progress), the place's
//   name coming down big with a brush stroke under it,
//   a line of speech at the bottom, the white flash of a soul swap with its text, the black between scenes.
// Texts are in the lang files: intro.soulsbattlegrounds.card.<id>(.text/.keys/.cards/.button), .goal.<id>,
// .title.<id>(.sub), .say.<id>(.who), .flash.<id>.
public final class IntroHud {
    private static final int CREAM = rgb(255, 240, 200), SOFT = rgb(214, 206, 232), DIM = rgb(150, 142, 170);

    // the scene: face and color of the corner panel (from the last title)
    private static String face = "madara", place = "";
    private static int color = rgb(214, 72, 60);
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

    private static String opt(String key) {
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
    private static List<String> caps(String row) {
        List<String> out = new ArrayList<>();
        for (String w : row.split(" ")) {
            out.add(cap(w));
        }
        return out;
    }

    // A text with "@name" in it, the names swapped for the real keys.
    private static String keys(String text) {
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
            case "card" -> Minecraft.getInstance().setScreen(new CardScreen(id));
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
                place = title;
                String f = opt("title." + id + ".face");
                face = f.isEmpty() ? face : f;
                String c = opt("title." + id + ".color");
                if (!c.isEmpty()) {
                    color = Integer.parseInt(c, 16);
                }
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
        if (Minecraft.getInstance().screen instanceof CardScreen || Minecraft.getInstance().screen instanceof AskScreen) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    // Every frame (BattlegroundsModClient): the client's clock held at night while the scene asks for it (the server's
    // time packets would move it back between frames).
    public static void holdNight() {
        Minecraft mc = Minecraft.getInstance();
        if (askPending && mc.screen == null && mc.player != null && mc.level != null) {
            askPending = false;
            mc.setScreen(new AskScreen());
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
                mc.setScreen(new CardScreen("alma"));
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
        Px.begin(graphics, -1, -1);
        try {
            if (!minecraft.options.hideGui) {
                drawGoal(now);
                drawTitle(now);
                drawSay(now);
            }
        } finally {
            Px.end();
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

    private static float ease(float t) {
        t = clamp(t, 0, 1);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    // ---- the corner mission (the QuestHud's panel)
    private static void drawGoal(long now) {
        if (goal.isEmpty()) {
            return;
        }
        // a strip of the Livro das Almas: paper, the ribbon in the scene's color, ink text, a brush stroke for the progress
        float a = ease((now - goalAt) / 300f), x = 4 - (1 - a) * 180, y = 6, w = 170, h = 34;
        page(x, y, Math.round(w), Math.round(h), 1);
        SkinDraw.head(face, x + 16, y + 17, 1.2f, 0xFFFFFFFF);
        T(Px.fit(place, w - 64, 6), x + 30, y + 5, mix(color, BLACK, 0.25f), 6, true, -1, false, 1);
        T(Px.fit(keys(tr("goal." + goal)), w - 64, 8), x + 30, y + 13, INK_TITLE, 8, false, -1, false, 1);
        if (need > 1) {
            int bw = 90;
            float f = clamp(count / (float) need, 0, 1);
            for (int k = 0; k < bw; k += 3) {
                P(x + 30 + k, y + 26, INK_SOFT, 0.6f);
            }
            if (f > 0) {
                brush(x + 30, y + 25, Math.max(2, Math.round(bw * f)), mix(color, BLACK, 0.2f), 1);
            }
            T(count + "/" + need, x + 30 + bw + 5, y + 23, INK, 6, false, -1, false, 1);
        }
        if (goalDoneAt >= 0) {
            // done: a check in ink
            float k = ease((now - goalDoneAt) / 300f);
            float cx = x + w - 46, cy = y + 13;
            for (int i = 0; i < 4; i++) {
                P(cx + i, cy + i, mix(color, BLACK, 0.2f), k);
                P(cx + i, cy + i + 1, mix(color, BLACK, 0.2f), k);
            }
            for (int i = 0; i < 8; i++) {
                P(cx + 3 + i, cy + 3 - i, mix(color, BLACK, 0.2f), k);
                P(cx + 3 + i, cy + 4 - i, mix(color, BLACK, 0.2f), k);
            }
        }
    }

    // a brush stroke in the scene's color (with a dark one under it so it reads over any sky)
    private static void inkRule(float x0, float x1, float y, float a) {
        int w = Math.round(x1 - x0);
        brush(x0 + 1, y + 1, w, BLACK, 0.45f * a);
        brush(x0, y, w, mix(color, WHITE, 0.15f), a);
    }

    // ---- the place's name coming down big
    private static void drawTitle(long now) {
        if (titleAt < 0) {
            return;
        }
        float age = (now - titleAt) / 1000f, a = Math.min(1, Math.min(age / 0.4f, (titleUntil - now) / 500f));
        if (a <= 0) {
            if (now > titleUntil) {
                titleAt = -1;
            }
            return;
        }
        float y = 40 - (1 - ease(age / 0.5f)) * 8, cx = GW / 2f;
        T(title, cx, y, CREAM, 22, true, 0, true, a);
        inkRule(cx - 100, cx + 100, y + 27, a);
        T(sub, cx, y + 32, SOFT, 9, false, 0, true, a);
    }

    // ---- a line of speech at the bottom (the talk scene's)
    private static void drawSay(long now) {
        if (sayAt < 0) {
            return;
        }
        float age = (now - sayAt) / 1000f, a = Math.min(1, Math.min(age / 0.2f, (sayUntil - now) / 300f));
        if (a <= 0) {
            if (now > sayUntil) {
                sayAt = -1;
            }
            return;
        }
        String shown = line.substring(0, Math.min(line.length(), (int) (age * 45)));
        List<String> lines = Px.wrap(shown, 330, 9);
        // over the whole bottom stack: the base attack's name (BaseAttacks), and the action bar message StatusBars lifts
        // above it, with room for two lines of it (Stark 2026-11-19: the line sat on top of "Ataque de Barragem")
        int full = Math.max(1, Px.wrap(line, 330, 9).size());
        float bottom = GH - 64;
        if (BaseAttacks.stackTop != Integer.MIN_VALUE) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            float perGui = (float) (mc.getWindow().getGuiScale() / Px.S);
            bottom = Math.min(bottom, BaseAttacks.stackTop * perGui - 2 * (mc.font.lineHeight + 3) * perGui - 6);
        }
        float cx = GW / 2f, y = bottom - 8 - full * 12;
        for (int i = 0; i < 34 + full * 12; i += 2) {
            R(0, y - 14 + i, GW, 2, VEIL, 0.5f * a * Math.min(1, i / 16f));
        }
        T(who, cx, y - 10, rgb(255, 214, 110), 10, true, 0, true, a);
        inkRule(cx - 120, cx + 120, y + 3, a);
        for (int i = 0; i < lines.size(); i++) {
            T(lines.get(i), cx, y + 8 + i * 12, CREAM, 9, false, 0, true, a);
        }
    }

    // ---- the teaching card

    // The teaching card is a page of the Livro das Almas (Stark 2026-11-22, approved in the web preview "Diário Sem Cara
    // de IA", aba Introdução): warm paper with a darker gutter and a ragged right edge, a ribbon bookmark in the scene's
    // color, the title underlined with a brush stroke, the keys as real keycaps and the button as a spacebar.
    private static final int PAPER = rgb(240, 232, 214), PAPER_DARK = rgb(222, 210, 186), PAPER_EDGE = rgb(190, 176, 150),
            INK = rgb(52, 40, 30), INK_TITLE = rgb(44, 32, 24), INK_SOFT = rgb(150, 120, 90), CAP_DARK = rgb(40, 36, 44);

    private static int hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 2147483;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0xFFFF;
    }

    // the page; the ribbon hangs from its top edge near the right
    private static void page(float x, float y, int w, int h, float a) {
        R(x + 4, y + 5, w, h, BLACK, 0.4f * a);
        for (int j = 0; j < h; j++) {
            int ragged = hash(1, j, 3) % 3 == 0 ? 1 : 0;
            int row = j < 2 || j > h - 3 ? mix(PAPER, PAPER_EDGE, 0.4f) : PAPER;
            R(x, y + j, w - ragged, 1, row, a);
        }
        // the gutter on the left goes darker towards the spine
        for (int i = 0; i < 12; i++) {
            R(x + i, y + 2, 1, h - 4, PAPER_DARK, (12 - i) / 12f * 0.9f * a);
        }
        R(x + 1, y, 1, h, rgb(170, 156, 130), a);
        // paper fibers
        for (int k = 0; k < w * h / 90; k++) {
            int px = hash(k, 7, 11) % w, py = hash(k, 9, 13) % h;
            P(x + px, y + py, PAPER_DARK, 0.7f * a);
        }
        int ribbon = color;
        float rx = x + w - 28;
        R(rx, y - 3, 9, 26, ribbon, a);
        R(rx, y - 3, 9, 1, mix(ribbon, WHITE, 0.35f), a);
        R(rx + 8, y - 2, 1, 25, mix(ribbon, BLACK, 0.25f), a);
        // the V cut at its end
        R(rx, y + 23, 9, 3, ribbon, a);
        R(rx + 4, y + 24, 1, 1, PAPER, a);
        R(rx + 3, y + 25, 3, 1, PAPER, a);
    }

    // a brush stroke: thick in the middle, thin and broken at the ends
    private static void brush(float x, float y, int w, int rgb, float a) {
        for (int i = 0; i < w; i++) {
            float f = i / (float) Math.max(1, w - 1);
            float thick = 1 + (float) Math.sin(f * Math.PI) * 1.2f;
            int top = hash(i, 2, 5) % 4 == 0 ? 1 : 0;
            float alpha = (f < 0.08f || f > 0.9f) && hash(i, 3, 5) % 3 == 0 ? 0.4f : 0.9f;
            R(x + i, y + top, 1, Math.round(thick), rgb, alpha * a);
        }
    }

    // a keycap; returns its width
    private static int keycap(String k, float x, float y, float a) {
        int w = Math.max(13, tw(k, 8, true) + 8), h = 13;
        R(x - 1, y, 1, h + 2, CAP_DARK, a);
        R(x + w, y, 1, h + 2, CAP_DARK, a);
        R(x, y - 1, w, 1, CAP_DARK, a);
        R(x, y + h + 2, w, 1, CAP_DARK, a);
        R(x, y + 2, w, h, rgb(70, 66, 74), a);
        R(x, y, w, h, rgb(214, 210, 204), a);
        R(x + 1, y + 1, w - 2, h - 3, rgb(238, 236, 230), a);
        R(x, y + h - 1, w, 1, rgb(150, 146, 140), a);
        T(k, x + w / 2f + 0.5f, y + 2.5f, CAP_DARK, 8, true, 0, false, a);
        return w;
    }

    // a spacebar used as a button: lighter under the mouse, pushed down while pressed
    private static void spacebar(String label, float x, float y, float w, boolean hot, boolean pressed) {
        float push = pressed ? 2 : 0;
        R(x - 1, y - 1, w + 2, 1, CAP_DARK, 1);
        R(x - 1, y, 1, 16, CAP_DARK, 1);
        R(x + w, y, 1, 16, CAP_DARK, 1);
        R(x - 1, y + 15, w + 2, 1, CAP_DARK, 1);
        R(x, y + 2, w, 13, rgb(70, 66, 74), 1);
        R(x, y + push, w, 13 - push, hot ? rgb(255, 244, 226) : rgb(238, 236, 230), 1);
        R(x, y + 11, w, 1, rgb(160, 154, 146), 1);
        T(label, x + w / 2f + 0.5f, y + push + 2.5f, CAP_DARK, 8, true, 0, false, 1);
    }

    private static boolean mouseDown() {
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }

    private static boolean repeat(String k) {
        return k.matches("\\d+x");
    }

    private static int keysWidth(String keys) {
        int w = 0;
        for (String k : caps(keys)) {
            w += (repeat(k) ? tw(k, 8, true) + 2 : Math.max(13, tw(k, 8, true) + 8)) + 4;
        }
        return w;
    }

    private static List<String[]> pairs(String raw) {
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

    // "Deseja fazer o Tutorial de Souls?" Sim | Não (pular) (Stark 2026-11-20), the first time in a world to live in.
    // The card's frame and buttons. Esc and the keys do not answer: only a click on one of the two.
    static final class AskScreen extends Screen {
        private final long at = System.currentTimeMillis();
        private boolean sent;
        private float yx, nx, by, yw, nw, bh = 16;

        AskScreen() {
            super(Component.translatable("intro.soulsbattlegrounds.ask.title"));
        }

        @Override
        public boolean isPauseScreen() {
            return true;
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            Px.begin(graphics, mouseX, mouseY);
            try {
                float t = ease((System.currentTimeMillis() - at) / 250f);
                String yes = tr("ask.sim"), no = tr("ask.nao");
                int w = 210;
                List<String> lines = Px.wrap(tr("ask.text"), w - 28, 8);
                int h = 42 + lines.size() * 9 + 30;
                float x = Math.round(GW / 2f - w / 2f), y = Math.round(GH / 2f - h / 2f + (1 - t) * 8);
                R(0, 0, GW, GH, VEIL, 0.55f * t);
                page(x, y, w, h, t);
                float yy = y + 12;
                T(tr("card.livro"), x + 14, yy, INK_SOFT, 6, true, -1, false, t);
                T(getTitle().getString(), x + 14, yy + 8, INK_TITLE, 12, true, -1, false, t);
                brush(x + 14, yy + 22, Math.min(w - 50, tw(getTitle().getString(), 12, true) + 4), mix(color, BLACK, 0.2f), t);
                yy = y + 40;
                for (String l : lines) {
                    T(l, x + 14, yy, INK, 8, false, -1, false, t);
                    yy += 9;
                }
                yw = Math.max(60, tw(yes, 8, true) + 30);
                nw = Math.max(60, tw(no, 8, true) + 30);
                float gap = 10;
                yx = Math.round(x + w / 2f - (yw + gap + nw) / 2f);
                nx = yx + yw + gap;
                by = yy + 8;
                bh = 15;
                boolean down = mouseDown();
                boolean overYes = Px.over(yx, by, yw, bh), overNo = Px.over(nx, by, nw, bh);
                spacebar(yes, yx, by, yw, overYes, overYes && down);
                spacebar(no, nx, by, nw, overNo, overNo && down);
            } finally {
                Px.end();
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            float gx = Px.toGrid(mouseX), gy = Px.toGrid(mouseY);
            if (System.currentTimeMillis() - at > 300 && gy >= by && gy <= by + bh) {
                if (gx >= yx && gx <= yx + yw) {
                    pick("sim");
                    return true;
                }
                if (gx >= nx && gx <= nx + nw) {
                    pick("nao");
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            // Esc opens the game menu (the screen could not be left at all: quitting meant closing the game) and answers
            // nothing: back in the game the question comes again, and a Save and Quit asks it at the next login. It used
            // to answer "Não (pular)", and a reflex Esc lost the tutorial for good (Stark 2026-12-04, second audit).
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && System.currentTimeMillis() - at > 300 && !sent) {
                sent = true;
                askPending = true;
                Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
            }
            return true;
        }

        private void pick(String answer) {
            if (sent) {
                return;
            }
            sent = true;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            PacketDistributor.sendToServer(new ModPayloads.IntroAck(answer));
            onClose();
        }
    }

    static final class CardScreen extends Screen {
        private final String id;
        private final long at = System.currentTimeMillis();
        private boolean sent;
        private float bx, by, bw, bh;

        CardScreen(String id) {
            super(Component.translatable("intro.soulsbattlegrounds.card." + id));
            this.id = id;
        }

        @Override
        public boolean isPauseScreen() {
            return true;
        }

        @Override
        public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            Px.begin(graphics, mouseX, mouseY);
            try {
                draw();
            } finally {
                Px.end();
            }
        }

        private void draw() {
            float t = ease((System.currentTimeMillis() - at) / 250f);
            String text = keys(opt("card." + id + ".text"));
            List<String[]> keys = pairs(opt("card." + id + ".keys"));
            // a key that does nothing as it is gets one line saying so (the button still does the card's job)
            // naming the other key and its mod (Stark 2026-12-03: "conflicts with another key" left him guessing which)
            KeyMapping[] bad = clash(keys);
            String warn = bad == null ? "" : bad[1] == null ? tr("card.conflito", keyName(bad[0]))
                    : tr("card.conflito_com", keyName(bad[0]), Component.translatable(bad[1].getName()).getString(),
                            Component.translatable(bad[1].getCategory()).getString());
            List<String[]> cards = pairs(opt("card." + id + ".cards"));
            boolean left = !opt("card." + id + ".left").isEmpty();
            String title = getTitle().getString();
            int mw = 0;
            for (String[] r : keys) {
                mw = Math.max(mw, keysWidth(r[0]) + 6 + tw(r[1], 8));
            }
            int w = Math.max(cards.isEmpty() ? 210 : 300, mw + 28);
            List<String> lines = text.isEmpty() ? List.of() : Px.wrap(text, w - 28, 8);
            List<String> warns = warn.isEmpty() ? List.of() : Px.wrap(warn, w - 28, 8);
            int keysH = keys.size() * 19, cardsH = cards.isEmpty() ? 0 : 46;
            int h = 40 + lines.size() * 9 + (keysH > 0 ? keysH + 8 : 4) + cardsH + warns.size() * 9 + (warns.isEmpty() ? 0 : 4) + 30;
            float x = left ? 18 : Math.round(GW / 2f - w / 2f), y = Math.round(GH / 2f - h / 2f + (1 - t) * 8);
            R(0, 0, GW, GH, VEIL, 0.4f * t);
            page(x, y, w, h, t);
            float yy = y + 12;
            T(tr("card.livro"), x + 14, yy, INK_SOFT, 6, true, -1, false, t);
            T(title, x + 14, yy + 8, INK_TITLE, 12, true, -1, false, t);
            brush(x + 14, yy + 22, Math.min(w - 50, tw(title, 12, true) + 4), mix(color, BLACK, 0.2f), t);
            yy = y + 40;
            for (String l : lines) {
                T(l, x + 14, yy, INK, 8, false, -1, false, t);
                yy += 9;
            }
            if (keysH > 0) {
                yy += 6;
                for (String[] r : keys) {
                    float kxx = x + 15;
                    for (String k : caps(r[0])) {
                        if (repeat(k)) {
                            T(k, kxx, yy + 3, mix(color, BLACK, 0.3f), 8, true, -1, false, t);
                            kxx += tw(k, 8, true) + 6;
                        } else {
                            kxx += keycap(k, kxx, yy, t) + 4;
                        }
                    }
                    T(r[1], kxx + 3, yy + 3, INK, 8, false, -1, false, t);
                    yy += 19;
                }
            } else {
                yy += 4;
            }
            if (!warns.isEmpty()) {
                for (String l : warns) {
                    T(l, x + 14, yy, rgb(178, 52, 40), 8, false, -1, false, t);
                    yy += 9;
                }
                yy += 4;
            }
            if (!cards.isEmpty()) {
                // the air moves: slips of the page's paper, the key on top and what it turns into below
                int cw = 86, gap = 8;
                float x0 = Math.round(x + w / 2f - (cw * 3 + gap * 2) / 2f);
                for (int i = 0; i < cards.size(); i++) {
                    float cx = x0 + i * (cw + gap);
                    R(cx + 1, yy + 1, cw, 40, PAPER_EDGE, 0.6f * t);
                    R(cx, yy, cw, 40, PAPER_DARK, t);
                    R(cx, yy, cw, 1, mix(color, BLACK, 0.2f), t);
                    T(cards.get(i)[0], cx + cw / 2f, yy + 5, INK_SOFT, 7, false, 0, false, t);
                    T(tr("card.vira"), cx + cw / 2f, yy + 14, INK_SOFT, 6, false, 0, false, t);
                    T(cards.get(i)[1], cx + cw / 2f, yy + 24, mix(color, BLACK, 0.3f), 9, true, 0, false, t);
                }
                yy += 46;
            }
            String label = opt("card." + id + ".button");
            if (label.isEmpty()) {
                label = tr("card.entendi");
            }
            bw = Math.max(90, tw(label, 8, true) + 30);
            bh = 15;
            bx = Math.round(x + w / 2f - bw / 2f);
            by = yy + 2;
            boolean over = Px.over(bx, by, bw, bh);
            spacebar(label, bx, by, bw, over, over && mouseDown());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            float gx = Px.toGrid(mouseX), gy = Px.toGrid(mouseY);
            if (System.currentTimeMillis() - at > 300 && gx >= bx && gx <= bx + bw && gy >= by && gy <= by + bh) {
                done();
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (System.currentTimeMillis() - at > 300 && (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE
                    || "alma".equals(id) && Keybinds.SKILLS_MENU.matches(key, scan))) {
                done();
                return true;
            }
            return true;
        }

        private void done() {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            onClose();
            if ("alma".equals(id)) {
                // the card's button opens the Livro das Almas right there (the U)
                PowerSelectScreen.open();
            }
        }

        @Override
        public void removed() {
            if (!sent) {
                sent = true;
                // closed by a disconnect (clear() on LoggingOut): nobody to tell
                if (Minecraft.getInstance().getConnection() != null) {
                    PacketDistributor.sendToServer(new ModPayloads.IntroAck("card"));
                }
            }
            super.removed();
        }
    }
}
