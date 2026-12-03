// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ui.Canvas;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.client.ui.SkinDraw;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SkillSwap;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

// The Dungeon's screens (challenge/Dungeon), in the "constelação" look approved in the web preview (Stark 2026-12-02: the
// old one, dark veil + gold hairline + diamonds + 12x12 icons, was the last thing with "cara de IA"). No panels: each
// option is a banner hanging loose in the night sky, with a frame only at the bottom (an arch with points and a round seal
// with its key), a beam of light falling before it shows up, small constellations around and shooting stars crossing it.
// Normal is gold, Caos purple. The choice icons are Stark's own 50x50 drawings (textures/gui/dungeon).
//   MODE   on arriving in the first arena: Normal or Caos (the countdown waits).
//   SOUL   after a win: the beaten one's skills as a constellation of medallions, Absorver or Recusar.
//   CARDS  the cards of the player's mode (Dungeon.NORMAL / Dungeon.CHAOS).
//   STEAL  Roubar Técnica: which of the boss's Z, X, C (it goes on the same key, over the player's own).
//   PICK   Alma Escolhida: which soul of the ones beaten (faces in medallions, in zigzag).
//   KIT    Montar Kit: one skill of the boss (Z, X, C, B or a Shift variant), then the key of the player's kit it goes on.
// It can't be closed with Esc (the run waits for the answer); Esc only goes back from STEAL/PICK/KIT. Keys 1-9 pick too.
// Everything static (sky, banners, medallions, beams, trails) is painted once into textures (Canvas) and blitted: per pixel
// fills each frame cost FPS.
public final class DungeonChoiceScreen extends Screen {
    private enum Step { MODE, SOUL, CARDS, STEAL, PICK, KIT, WAIT }

    private static final int HEART = 0xE0362C, WHITE = 0xFFFFFF, DIM = 0xAAAABE, SOFT = 0xBCBCCE;
    // the two themes: seven shades, darkest first (the preview's rampS(44, .75) and rampS(276, .62))
    private static final int[] GOLD = SoulPlate.ramp(44, 0.75f), VIO = SoulPlate.ramp(276, 0.62f);

    private static final String K = "screen.soulsbattlegrounds.dungeon.";

    // A line of this screen in the game's language (Stark 2026-11-28: it was all in Portuguese with the game in English).
    private static String tr(String key, Object... args) {
        return net.minecraft.client.resources.language.I18n.get(K + key, args);
    }

    // name and text: keys under screen.soulsbattlegrounds.dungeon (the game's language).
    private record Card(String name, String text, int color) {
    }

    // card id -> name, text (%s = the beaten one's name), color
    private static final Map<String, Card> CARDS = Map.ofEntries(
            Map.entry("senzu", new Card("carta.senzu", "carta.senzu.desc", 0x7AD24A)),
            Map.entry("acaso", new Card("carta.acaso", "carta.acaso.desc", 0x5EC8FF)),
            Map.entry("escolhida", new Card("carta.escolhida", "carta.escolhida.desc", 0x7FB2FF)),
            Map.entry("vida", new Card("carta.vida", "carta.vida.desc", 0xE0362C)),
            Map.entry("manter", new Card("carta.manter", "carta.manter.desc", 0x9C93B4)),
            Map.entry("roubar", new Card("carta.roubar", "carta.roubar.desc", 0xD8352A)),
            Map.entry("roleta", new Card("carta.roleta", "carta.roleta.desc", 0xFF8A2A)),
            Map.entry("ginyu", new Card("carta.ginyu", "carta.ginyu.desc", 0xB04CFF)),
            Map.entry("edo", new Card("carta.edo", "carta.edo.desc", 0x8FE3FF)),
            Map.entry("aposta", new Card("carta.aposta", "carta.aposta.desc", 0xFFD23A)),
            Map.entry("tita", new Card("carta.tita", "carta.tita.desc", 0xFF6A3A)),
            Map.entry("kit", new Card("carta.kit", "carta.kit.desc", 0x4CE0B0)));

    // the 3 x 5 pixel letters of the seals (centered on a whole pixel: the banners have an odd width)
    private static final Map<Character, String[]> F3 = Map.of(
            '1', new String[] {".#.", "##.", ".#.", ".#.", "###"},
            '2', new String[] {"##.", "..#", ".#.", "#..", "###"},
            '3', new String[] {"##.", "..#", ".#.", "..#", "##."},
            '4', new String[] {"#.#", "#.#", "###", "..#", "..#"},
            'Z', new String[] {"###", "..#", ".#.", "#..", "###"},
            'X', new String[] {"#.#", "#.#", ".#.", "#.#", "#.#"},
            'C', new String[] {".##", "#..", "#..", "#..", ".##"});

    // pending mode screen while the terrain loads after the teleport (opened when the loading screen goes)
    private static ModPayloads.DungeonModeAsk pendingMode;

    private Step step;
    private ModPayloads.DungeonModeAsk ask;
    private ModPayloads.DungeonChoices choices;
    private int chosen = -1;
    // Montar Kit: the boss's skill picked (its slot), -1 while none
    private int kitFrom = -1;
    private float t;
    private float stepAt;
    private long last = Util.getNanos();
    // top of the 480 x 270 layout of the preview, centered on the screen
    private float oy;
    // the small tip over a medallion, drawn last
    private String tip;
    private int[] tipRamp;
    private float tipX, tipY;

    private DungeonChoiceScreen() {
        super(Component.translatable(K + "titulo"));
    }

    // ---------------------------------------------------------------- from the server

    public static void mode(ModPayloads.DungeonModeAsk ask) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ReceivingLevelScreen) {
            pendingMode = ask;
            return;
        }
        DungeonChoiceScreen screen = new DungeonChoiceScreen();
        screen.ask = ask;
        screen.step = Step.MODE;
        mc.setScreen(screen);
    }

    public static void choices(ModPayloads.DungeonChoices choices) {
        Minecraft mc = Minecraft.getInstance();
        DungeonChoiceScreen screen = mc.screen instanceof DungeonChoiceScreen open ? open : new DungeonChoiceScreen();
        if (mc.screen == screen && screen.step == Step.CARDS && choices.offer().isEmpty()) {
            // the same cards back after "Desativar Roleta": no new entrance
            screen.choices = choices;
            return;
        }
        screen.choices = choices;
        screen.go(choices.offer().isEmpty() ? Step.CARDS : Step.SOUL);
        if (mc.screen != screen) {
            mc.setScreen(screen);
        }
    }

    // Client tick: the mode screen waits for the terrain screen after the teleport.
    public static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (pendingMode != null && mc.player != null && !(mc.screen instanceof ReceivingLevelScreen)) {
            ModPayloads.DungeonModeAsk ask = pendingMode;
            pendingMode = null;
            mode(ask);
        }
    }

    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> clientTick());
    }

    private void go(Step next) {
        step = next;
        stepAt = t;
        chosen = -1;
    }

    // ---------------------------------------------------------------- answers

    private void pickMode(boolean chaos) {
        click();
        PacketDistributor.sendToServer(new ModPayloads.DungeonMode(chaos));
        onClose();
    }

    private void answerSoul(boolean take) {
        click();
        PacketDistributor.sendToServer(new ModPayloads.DungeonSoul(take));
        go(Step.WAIT);
    }

    private void pickCard(int index) {
        String id = choices.ids().get(index);
        if ("roubar".equals(id)) {
            click();
            chosen = index;
            step = Step.STEAL;
            stepAt = t;
            return;
        }
        if ("escolhida".equals(id)) {
            click();
            chosen = index;
            step = Step.PICK;
            stepAt = t;
            return;
        }
        if ("kit".equals(id)) {
            click();
            chosen = index;
            kitFrom = -1;
            step = Step.KIT;
            stepAt = t;
            return;
        }
        send(index, -1);
    }

    private void send(int index, int arg) {
        click();
        PacketDistributor.sendToServer(new ModPayloads.DungeonPick(index, arg));
        if (choices.bonus()) {
            go(Step.WAIT);
        } else {
            onClose();
        }
    }

    private void back() {
        click();
        go(Step.CARDS);
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.6f));
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // drawn on the grid in render
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = Util.getNanos();
        t += Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        Px.begin(graphics, mouseX, mouseY);
        Px.hits.clear();
        try {
            draw();
            Px.drawTip();
        } finally {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            Px.end();
        }
    }

    private void draw() {
        oy = Math.round(Math.max(-6, (Px.GH - 270) / 2f));
        tip = null;
        sky();
        header();
        switch (step) {
            case MODE -> drawMode();
            case SOUL -> drawSoul();
            case CARDS -> drawCards();
            case STEAL -> drawSteal();
            case PICK -> drawPick();
            case KIT -> drawKit();
            case WAIT -> Px.T("...", Px.GW / 2f, Px.GH / 2f, thm()[6], 12, true, 0, true, 0.5f + 0.5f * (float) Math.sin(t * 6));
        }
        if (tip != null) {
            int w = Px.tw(tip, 8) + 10;
            float x = Px.clamp(tipX - w / 2f, 4, Px.GW - w - 4);
            Px.R(x, tipY, w, 14, tipRamp[0], 0.95f);
            Px.R(x, tipY + 13, w, 1, tipRamp[4], 0.6f);
            Px.T(tip, x + 5, tipY + 3, tipRamp[6], 8, false, -1, false, 1);
        }
    }

    private boolean chaos() {
        return choices != null && choices.chaos();
    }

    private int[] thm() {
        return step != Step.MODE && chaos() ? VIO : GOLD;
    }

    // The night over the arena: the game darkened, a nebula band in the theme's color (gold on the left and purple on the
    // right on the mode screen), fixed stars, a vignette, and some stars twinkling live.
    private void sky() {
        float fade = Px.easeOut(t / 0.3f);
        Px.R(0, 0, Px.GW, Px.GH, Px.rgb(5, 6, 16), 0.84f * fade);
        boolean two = step == Step.MODE;
        int gw = Px.GW, gh = Px.GH;
        int[] rm = thm();
        tex("sky|" + gw + "|" + gh + "|" + (two ? "two" : rm[3]), 0, 0, fade, () -> {
            Canvas c = new Canvas(gw, gh);
            for (int y = 0; y < gh; y += 2) {
                for (int x = 0; x < gw; x += 2) {
                    float yc = gh * 0.56f + (float) Math.sin(x * 0.018f) * 12 + (float) Math.sin(x * 0.047f + 1) * 5;
                    float band = (float) Math.exp(-Math.pow((y - yc) / 40f, 2));
                    float n = Canvas.vnoise(x / 34f, y / 22f, 5) * 0.6f + Canvas.vnoise(x / 12f, y / 9f, 6) * 0.4f;
                    float a = band * n * n * 1.1f;
                    if (a < 0.03f) {
                        continue;
                    }
                    float side = Px.clamp((x - gw * 0.35f) / (gw * 0.3f), 0, 1);
                    int lo = two ? Px.mix(GOLD[2], VIO[2], side) : rm[2];
                    int hi = two ? Px.mix(GOLD[4], VIO[4], side) : rm[4];
                    c.R(x, y, 2, 2, Px.mix(lo, hi, Px.clamp(n * 1.3f - 0.3f, 0, 1)), Math.min(0.55f, a * 0.6f));
                }
            }
            for (int i = 0; i < 220; i++) {
                c.P(Canvas.hash(i, 1, 77) * gw, Canvas.hash(i, 2, 77) * gh, WHITE, 0.12f + Canvas.hash(i, 3, 77) * 0.45f);
            }
            for (int y = 0; y < gh; y += 2) {
                float v = Math.abs(y - gh / 2f) / (gh / 2f);
                if (v > 0.6f) {
                    c.R(0, y, gw, 2, 0, (v - 0.6f) * 0.9f);
                }
            }
            return c;
        });
        for (int i = 0; i < 30; i++) {
            float x = Canvas.hash(i, 1, 91) * gw, y = Canvas.hash(i, 2, 91) * gh;
            float s = (float) Math.sin(t * (0.6f + Canvas.hash(i, 3, 91)) * 2 + i * 1.7f);
            if (s > 0.35f) {
                star(x, y, two ? (x < gw / 2f ? GOLD : VIO) : rm, (s - 0.35f) / 0.65f * 0.8f * fade, false);
            }
        }
    }

    // The tag, the title (no caps lock) and the fights with the lives.
    private void header() {
        float fade = Px.easeOut((t - stepAt) / 0.3f);
        int[] rm = thm();
        String tag = tr(step == Step.MODE ? "tag" : chaos() ? "tag_caos" : "tag_normal");
        Px.T(tag, Px.GW / 2f, oy + 8, rm[5], 8, true, 0, false, fade);
        String title = switch (step) {
            case MODE -> tr("escolha_modo");
            case SOUL -> tr("vitoria");
            case CARDS -> tr(choices.bonus() ? "escolha_carta_bonus" : "escolha_carta");
            case STEAL -> tr("roubar_de", name(choices.boss()));
            case PICK -> tr("qual_alma");
            case KIT -> tr("montar_kit");
            case WAIT -> "";
        };
        Px.T(title, Px.GW / 2f, oy + 19, Px.rgb(250, 246, 238), 16, true, 0, true, fade);
        int lives = step == Step.MODE ? ask.lives() : choices.lives();
        String fights = step == Step.MODE ? tr("lutas", ask.total()) : tr("vitorias", choices.won(), choices.total());
        int w = Px.tw(fights, 8) + 8 + lives * 9;
        float x = Px.GW / 2f - w / 2f;
        Px.T(fights, x, oy + 38, Px.rgb(206, 204, 222), 8, false, -1, false, fade);
        x += Px.tw(fights, 8) + 8;
        for (int i = 0; i < lives; i++) {
            tex("heart", x + i * 9, oy + 39, fade, () -> {
                String[] h = {".rr.rr.", "rwrrrrr", "rrrrrrr", ".rrrrr.", "..rrr..", "...r..."};
                Canvas c = new Canvas(7, 6);
                for (int j = 0; j < h.length; j++) {
                    for (int k = 0; k < 7; k++) {
                        char ch = h[j].charAt(k);
                        if (ch != '.') {
                            c.P(k, j, ch == 'w' ? 0xFFB0A8 : HEART);
                        }
                    }
                }
                return c;
            });
        }
    }

    // ---------------------------------------------------------------- MODE

    private void drawMode() {
        int w = 105, h = 146;
        float y = oy + 46;
        for (int i = 0; i < 2; i++) {
            boolean chaos = i == 1;
            int[] rm = chaos ? VIO : GOLD;
            float x = Px.GW / 2f + (chaos ? 52 : -52 - w);
            Banner b = banner(i, x, y, w, h, rm, 3 + i * 5, chaos ? '2' : '1', 60, chaos ? 0.8f : 0.2f, !chaos);
            if (b.a > 0) {
                // Stark's icons at 1.5x (75 pixels), resting on the frame
                int sz = 75;
                png(chaos ? "caos" : "normal", Math.round(b.x + w / 2f - sz / 2f), b.y + b.winH - 58 + 23 - sz / 2f - 7, sz, b.a);
            }
            under(b, w, tr(chaos ? "caos" : "normal"), tr(chaos ? "caos_desc" : "normal_desc"), rm, 190);
            Px.hit(b.x, y, w, h + 60, () -> pickMode(chaos));
        }
        if (ask.group() > 1) {
            Px.T(tr("cada_jogador"), Px.GW / 2f, Px.GH - 12, DIM, 8, false, 0, false, 1);
        }
    }

    // ---------------------------------------------------------------- CARDS

    private void drawCards() {
        List<String> ids = choices.ids();
        int n = ids.size();
        int[] rm = thm();
        int w = 89, h = 128;
        // four cards (Montar Kit) still fit: the gap shrinks
        float gap = Math.min(52, (Px.GW - 24 - n * w) / (float) Math.max(1, n - 1));
        float x0 = Px.GW / 2f - (n * w + (n - 1) * gap) / 2f, y = oy + 48;
        float dw = Math.min(133, w + gap - 6);
        for (int i = 0; i < n; i++) {
            String id = ids.get(i);
            Card c = CARDS.getOrDefault(id, new Card("carta.desconhecida", "", Px.MUTED));
            float x = x0 + i * (w + gap);
            Banner b = banner(i, x, y, w, h, rm, 20 + i * 7, (char) ('1' + i), 56, i % 2 == 1 ? 0.8f : 0.2f, true);
            if (b.a > 0) {
                if (b.hot) {
                    aura(b.x + w / 2f, b.y + b.winH - 36, 22, SoulPlate.rampOf(c.color(), 0.62f), 14);
                }
                png(id, b.x + w / 2f - 25, b.y + b.winH - 62, 50, b.a);
            }
            String text = c.text().isEmpty() ? "" : tr(c.text(), name(choices.boss()));
            under(b, w, tr(c.name()), text, rm, dw);
            int index = i;
            Px.hit(b.x, y, w, h + 56, () -> pickCard(index));
        }
        String soulLine = choices.soul().isEmpty() ? tr("sem_alma") : tr("alma", name(choices.soul()));
        Px.T(soulLine, 14, Px.GH - 16, DIM, 8, false, -1, false, 1);
        if (choices.chaos() && choices.roulette()) {
            stopRoulette(rm);
        }
    }

    // Caos with the Roleta on (Stark 2026-11-30): a small text link at the bottom right that turns it off. The pick stays.
    private void stopRoulette(int[] rm) {
        String label = tr("desativar_roleta");
        float bw = Px.tw(label, 8, true), bx = Px.GW - 14 - bw, by = Px.GH - 16;
        boolean hot = Px.over(bx - 4, by - 3, bw + 8, 13);
        Px.T(label, bx, by, hot ? WHITE : Px.rgb(255, 170, 110), 8, true, -1, true, 1);
        star(bx - 6, by + 3, rm, hot ? 1 : 0.6f, false);
        Px.hit(bx - 4, by - 3, bw + 8, 13, () -> {
            click();
            PacketDistributor.sendToServer(new ModPayloads.DungeonPick(com.starkinhon.battlegroundsmod.challenge.Dungeon.STOP_ROULETTE, -1));
        });
    }

    // ---------------------------------------------------------------- SOUL (Vitória)

    // The beaten one's skills as a constellation of round medallions, centered; Absorver or Recusar under it.
    private void drawSoul() {
        int[] rm = thm();
        Power soul = Powers.get(choices.offer());
        int[] rs = SoulPlate.ramp(choices.offer());
        float y = oy + 50, cx0 = Px.GW / 2f;
        float a = Px.clamp((t - stepAt) / 0.35f, 0, 1);
        Px.T(tr("alma_de"), cx0, y + 2, rm[5], 8, true, 0, false, a);
        Px.T(name(choices.offer()), cx0, y + 12, WHITE, 11, true, 0, true, a);
        if (soul != null) {
            List<Integer> slots = soul.slots();
            int n = slots.size(), r = 20;
            float sp = Math.min(62, (Px.GW - 60) / (float) Math.max(1, n - 1));
            float[][] pts = new float[n][];
            for (int i = 0; i < n; i++) {
                pts[i] = new float[] {cx0 + (i - (n - 1) / 2f) * sp, y + 74 + (i % 2 == 1 ? -12 : 8)};
            }
            for (int i = 1; i < n; i++) {
                float k = Px.clamp((t - stepAt - 0.2f - i * 0.08f) / 0.3f, 0, 1);
                lineGap(pts[i - 1][0], pts[i - 1][1], pts[i][0], pts[i][1], r + 5, rm[4], 0.5f * k);
            }
            for (int i = 0; i < n; i++) {
                int slot = slots.get(i);
                float cx = pts[i][0], cy = pts[i][1];
                float k = Px.clamp((t - stepAt - 0.2f - i * 0.08f) / 0.3f, 0, 1);
                boolean hot = k >= 1 && Px.over(cx - r, cy - r, 2 * r, 2 * r);
                medal(cx, cy, r, rm, hot, k);
                if (hot) {
                    aura(cx, cy, r + 8, rs, 14);
                }
                circleSkill(soul, slot, cx, cy, r - 1, k, 1);
                Px.T(keyName(soul, slot), cx, cy + r + 5, rm[6], 8, true, 0, true, k);
                if (hot) {
                    showTip(soul.abilityName(slot).getString(), rs, cx, cy - r - 20);
                }
            }
        }
        String now = choices.soul().isEmpty() ? tr("sem_alma_punho") : tr("sua_alma", name(choices.soul()));
        Px.T(now, cx0, y + 116, SOFT, 8, false, 0, false, a);
        Px.T(tr("absorver_desc"), cx0, y + 127, SOFT, 8, false, 0, false, a);
        if (a >= 1) {
            String l1 = tr("absorver"), l2 = tr("recusar");
            float w1 = Px.tw(l1, 9, true) + 28, w2 = Px.tw(l2, 9, true) + 28, gp = 40;
            float ox = cx0 - (w1 + w2 + gp) / 2f, by = y + 146;
            sealOpt(ox, by, '1', l1, rm, () -> answerSoul(true), true);
            sealOpt(ox + w1 + gp, by, '2', l2, rm, () -> answerSoul(false), false);
        }
    }

    // A soft option with a seal and no box: "(1) Absorver". Lights up under the mouse, nothing else.
    private void sealOpt(float x, float y, char key, String label, int[] rm, Runnable onClick, boolean strong) {
        x = Math.round(x);
        y = Math.round(y);
        float w = Px.tw(label, 9, true) + 28;
        boolean hot = Px.over(x - 4, y - 4, w + 8, 22);
        if (hot || strong) {
            Px.glow(x + w / 2, y + 7, (w + 50) / 2f, rm[4], hot ? 0.45f : 0.22f);
        }
        tex("seal|" + rm[3], x, y - 2, 1, () -> {
            Canvas c = new Canvas(19, 19);
            for (int j = -9; j <= 9; j++) {
                for (int i = -9; i <= 9; i++) {
                    double d = Math.hypot(i, j);
                    if (d <= 9) {
                        c.P(9 + i, 9 + j, d > 7.8 ? rm[6] : d > 6.8 ? rm[3] : Px.mix(rm[0], rm[1], 0.4f));
                    }
                }
            }
            return c;
        });
        glyph(key, x + 9, y + 7, rm[6], 1);
        Px.T(label, x + 24, y + 3, hot ? WHITE : strong ? rm[6] : Px.rgb(200, 200, 216), 9, true, -1, true, 1);
        Px.hit(x - 4, y - 4, w + 8, 22, onClick);
    }

    // ---------------------------------------------------------------- STEAL

    // The beaten one's Z, X, C in three banners; under each, the player's skill that goes out, struck through.
    private void drawSteal() {
        Power boss = Powers.get(choices.boss());
        Power own = Powers.get(choices.soul());
        if (boss == null) {
            back();
            return;
        }
        int[] rm = thm();
        var player = Minecraft.getInstance().player;
        int w = 89, h = 124, gap = 52;
        float x0 = Px.GW / 2f - (3 * w + 2 * gap) / 2f, y = oy + 48;
        for (int k = 0; k < SkillSwap.KEYS; k++) {
            boolean has = PowerLogic.ability(boss, k) != null;
            float x = x0 + k * (w + gap);
            Banner b = banner(k, x, y, w, h, rm, 60 + k * 3, "ZXC".charAt(k), 58, k % 2 == 1 ? 0.8f : 0.2f, has);
            float fa = has ? 1 : 0.35f;
            if (b.a > 0) {
                skillIcon(boss, k, b.x + w / 2f - 20, b.y + b.winH - 50, 40, b.a * fa, has ? 1 : 0.4f);
            }
            under(b, w, boss.abilityName(k).getString(), "", rm, w + gap - 6);
            if (b.a > 0 && own != null && player != null) {
                float sy = b.y + b.winH + 30 + 30, sx = b.x + w / 2f - 50;
                SkillSwap.Ref ref = SkillSwap.ref(player, k);
                Power shown = ref != null ? ref.power() : own;
                int from = ref != null ? ref.slot() : k;
                skillIcon(shown, from, sx, sy, 14, 0.35f * b.a, 1);
                line(sx, sy, sx + 13, sy + 13, Px.rgb(220, 60, 60), 0.9f * b.a);
                String out = tr("sai", SkillSwap.name(player, own, k).getString());
                int cut = out.indexOf(':');
                String head = cut >= 0 ? out.substring(0, cut + 1) : "";
                String rest = cut >= 0 ? out.substring(cut + 1).trim() : out;
                float tx = sx + 18;
                if (!head.isEmpty()) {
                    tx += Px.T(head, tx, sy + 3, Px.rgb(220, 90, 90), 8, true, -1, false, b.a) + 4;
                }
                Px.T(Px.fit(rest, sx + 100 + gap / 2f - tx, 8), tx, sy + 3, Px.rgb(150, 150, 170), 8, false, -1, false, b.a);
            }
            int slot = k;
            if (has) {
                Px.hit(b.x, y, w, h + 40, () -> send(chosen, slot));
            }
        }
        Px.T(tr("mesma_tecla"), Px.GW / 2f, Px.GH - 30, DIM, 8, false, 0, false, 1);
        backLink(Px.GW / 2f, Px.GH - 16);
    }

    // ---------------------------------------------------------------- PICK (Alma Escolhida)

    // The souls already beaten: faces in medallions on a zigzag, joined like a constellation.
    private void drawPick() {
        List<String> souls = choices.beaten();
        if (souls.isEmpty()) {
            back();
            return;
        }
        int[] rm = thm();
        int n = souls.size(), r = 17;
        int perRow = n <= 12 ? n : (n + 1) / 2;
        int rows = (n + perRow - 1) / perRow;
        float sp = Math.min(60, (Px.GW - 60) / (float) Math.max(1, perRow - 1));
        float[][] pts = new float[n][];
        for (int i = 0; i < n; i++) {
            int row = i / perRow, col = i % perRow;
            int inRow = Math.min(perRow, n - row * perRow);
            float top = oy + (rows == 1 ? 92 : 80) + row * 100;
            pts[i] = new float[] {Px.GW / 2f + (col - (inRow - 1) / 2f) * sp, top + (col % 2 == 1 ? (rows == 1 ? 58 : 40) : 0)};
        }
        for (int i = 1; i < n; i++) {
            if (i % perRow == 0) {
                continue;
            }
            float k = Px.clamp((t - stepAt - i * 0.08f) / 0.3f, 0, 1);
            lineGap(pts[i - 1][0], pts[i - 1][1], pts[i][0], pts[i][1], 22, rm[4], 0.45f * k);
        }
        for (int i = 0; i < n; i++) {
            String id = souls.get(i);
            float cx = pts[i][0], cy = pts[i][1];
            float k = Px.clamp((t - stepAt - i * 0.08f) / 0.3f, 0, 1);
            boolean hot = k >= 1 && Px.over(cx - 18, cy - 18, 36, 50);
            medal(cx, cy, r, rm, hot, k);
            if (hot) {
                aura(cx, cy, 24, SoulPlate.ramp(id), 14);
            }
            circleFace(id, cx, cy, r - 1, k);
            Px.T(String.valueOf(i + 1), cx, cy - 29, rm[5], 8, true, 0, false, k);
            List<String> lines = Px.wrap(name(id), Math.max(40, sp * 2 - 8), 8, true);
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                Px.T(lines.get(l), cx, cy + 22 + l * 10, hot ? WHITE : rm[6], 8, true, 0, true, k);
            }
            int index = i;
            Px.hit(cx - 18, cy - 18, 36, 50, () -> send(chosen, index));
        }
        Px.T(tr("almas_vencidas"), Px.GW / 2f, Px.GH - 30, DIM, 8, false, 0, false, 1);
        backLink(Px.GW / 2f, Px.GH - 16);
    }

    // ---------------------------------------------------------------- KIT (Montar Kit)

    // The boss's skills on the left (normal row, Shift row), the player's kit on the right (Z X C B V, Shift+Z X C B V). A skill
    // first, then the key: what is on that key now goes away. An ult only goes on V/Shift+V, and only an ult goes there.
    private static final int[] KIT_ROW = {0, 1, 2, PowerData.SLOT_EXTRA, PowerData.SLOT_ULT};

    private void drawKit() {
        Power boss = Powers.get(choices.boss());
        Power own = Powers.get(choices.soul());
        net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        if (boss == null || player == null) {
            back();
            return;
        }
        int[] rm = thm();
        int[] rs = SoulPlate.ramp(boss.id());
        int r = 12, sp = 32;
        float y0 = oy + 96;
        float in = Px.clamp((t - stepAt) / 0.35f, 0, 1);
        Px.T(kitFrom < 0 ? tr("kit_passo1", name(choices.boss())) : tr("kit_passo2"), Px.GW / 2f, oy + 54, WHITE, 8, true, 0, true, in);
        boolean picked = kitFrom >= 0;
        for (int side = 0; side < 2; side++) {
            boolean mine = side == 1;
            float gx = mine ? Px.GW / 2f + 40 : Px.GW / 2f - 40 - 4 * sp;
            Px.T(mine ? tr("seu_kit") : name(choices.boss()), gx + 2 * sp, oy + 72, rm[5], 8, true, 0, false, in);
            for (int row = 0; row < 2; row++) {
                for (int c = 1; c < 5; c++) {
                    lineGap(gx + (c - 1) * sp, y0 + row * 58, gx + c * sp, y0 + row * 58, r + 4, rm[4], 0.35f * in);
                }
            }
            for (int row = 0; row < 2; row++) {
                for (int c = 0; c < KIT_ROW.length; c++) {
                    int slot = row == 0 ? KIT_ROW[c] : SkillSwap.shiftOf(KIT_ROW[c]);
                    float cx = gx + c * sp, cy = y0 + row * 58;
                    String key = keyLabel(slot).replace("Shift+", "S+");
                    if (!mine) {
                        boolean has = com.starkinhon.battlegroundsmod.challenge.Dungeon.kitSource(boss, slot);
                        boolean sel = kitFrom == slot;
                        boolean hot = has && Px.over(cx - r, cy - r, 2 * r, 2 * r);
                        medal(cx, cy, r, rm, hot || sel, (has ? 1 : 0.5f) * in);
                        if (has) {
                            circleSkill(boss, slot, cx, cy, r - 1, in, 1);
                        }
                        if (sel) {
                            aura(cx, cy, r + 8, rs, 12);
                        }
                        Px.T(key, cx, cy + r + 5, has ? rm[6] : Px.rgb(140, 140, 160), 7, true, 0, true, in);
                        if (has) {
                            if (hot) {
                                showTip(keyLabel(slot) + "  " + boss.abilityName(slot).getString(), rs, cx, cy - r - 20);
                            }
                            int s = slot;
                            Px.hit(cx - r, cy - r, 2 * r, 2 * r, () -> {
                                click();
                                kitFrom = s;
                            });
                        }
                    } else {
                        SkillSwap.Ref ref = SkillSwap.ref(player, slot);
                        Power shown = ref != null ? ref.power() : own;
                        int from = ref != null ? ref.slot() : slot;
                        boolean filled = shown != null && PowerLogic.ability(shown, from) != null;
                        // the ult keys take only an ult, the others never one
                        boolean ready = picked && PowerData.isUlt(slot) == PowerData.isUlt(kitFrom);
                        boolean dim = picked && !ready;
                        boolean hot = ready && Px.over(cx - r, cy - r, 2 * r, 2 * r);
                        boolean blink = ready && Math.sin(t * 5) > 0;
                        medal(cx, cy, r, rm, hot || blink, (dim || !filled && !ready ? 0.5f : 1) * in);
                        if (filled) {
                            circleSkill(shown, from, cx, cy, r - 1, (dim ? 0.35f : 1) * in, 1);
                        }
                        Px.T(key, cx, cy + r + 5, filled || ready ? rm[6] : Px.rgb(140, 140, 160), 7, true, 0, true, in);
                        if (Px.over(cx - r, cy - r, 2 * r, 2 * r)) {
                            String now = filled ? shown.abilityName(from).getString() : tr("vazio");
                            showTip(keyLabel(slot) + "  " + now, filled ? SoulPlate.ramp(shown.id()) : rm, cx, cy - r - 20);
                        }
                        if (ready) {
                            int target = slot;
                            Px.hit(cx - r, cy - r, 2 * r, 2 * r, () -> send(chosen, (kitFrom << 4) | target));
                        }
                    }
                }
            }
        }
        // a shooting star going from the boss's side to the player's kit
        float p = (t * 0.8f) % 1, ax = Px.GW / 2f - 22 + p * 44, ly = y0 + 28;
        line(Px.GW / 2f - 22, ly, Px.GW / 2f + 22, ly, rm[4], 0.4f * in);
        star(ax, ly, rm, in, true);
        for (int k = 1; k < 6; k++) {
            Px.P(Math.round(ax) - k * 2, ly, rm[5], (0.6f - k * 0.1f) * in);
        }
        Px.T(tr("kit_sai"), Px.GW / 2f, Px.GH - 30, DIM, 8, false, 0, false, 1);
        backLink(Px.GW / 2f, Px.GH - 16);
    }

    private static String keyLabel(int slot) {
        return com.starkinhon.battlegroundsmod.challenge.Dungeon.keyLabel(slot);
    }

    // "Esc  voltar" as a text link (Esc does the same).
    private void backLink(float cx, float y) {
        String label = "Esc  " + tr("voltar");
        float w = Px.tw(label, 8, true);
        boolean hot = Px.over(cx - w / 2 - 4, y - 2, w + 8, 12);
        Px.T(label, cx, y, hot ? WHITE : Px.rgb(180, 180, 200), 8, true, 0, true, 1);
        if (hot) {
            star(cx - w / 2 - 6, y + 3, thm(), 1, false);
        }
        Px.hit(cx - w / 2 - 4, y - 2, w + 8, 12, () -> {
            if (step == Step.KIT && kitFrom >= 0) {
                click();
                kitFrom = -1;
            } else {
                back();
            }
        });
    }

    private void showTip(String text, int[] ramp, float x, float y) {
        tip = text;
        tipRamp = ramp;
        tipX = x;
        tipY = y;
    }

    // ---------------------------------------------------------------- the banner

    private record Banner(float x, float y, float a, boolean hot, float winH) {
    }

    // One banner with its deal-in (the beam first, then the banner fading in). seed picks its noise and constellation;
    // num is the seal's key; textH is the height of the text under it (hover area); cside where the constellation sits;
    // shoot = shooting stars crossing it (not on the Caos mode card).
    private Banner banner(int i, float x, float y, int w, int h, int[] rm, int seed, char num, float textH, float cside, boolean shoot) {
        x = Math.round(x);
        y = Math.round(y);
        float tt = t - stepAt - i * 0.14f;
        float beam = tt < 0 ? 0 : tt < 0.22f ? tt / 0.22f : Px.clamp(1 - (tt - 0.22f) / 0.5f, 0, 1);
        float a = Px.clamp((tt - 0.16f) / 0.35f, 0, 1);
        boolean hot = a >= 1 && Px.over(x, y, w, h + textH);
        if (hot) {
            y -= 2;
        }
        if (beam > 0) {
            int bw = Math.round(w * 0.62f), bh = Math.round(y + h - 20);
            if (bh > 0) {
                tex("beam|" + bw + "|" + bh + "|" + rm[3], x + w / 2f - bw / 2f, 0, beam, () -> {
                    Canvas c = new Canvas(bw, bh);
                    for (int yy = 0; yy < bh; yy += 2) {
                        float f = yy / (float) bh;
                        c.R(0, yy, bw, 2, rm[4], 0.08f + 0.32f * f);
                        c.R(bw / 2f - bw / 6f, yy, bw / 3f, 2, Px.mix(rm[6], WHITE, 0.4f), 0.1f + 0.45f * f);
                    }
                    return c;
                });
            }
        }
        if (hot) {
            Px.glow(x + w / 2f, y + h * 0.62f, (h + 40) / 2f, rm[4], 0.32f + 0.08f * (float) Math.sin(t * 2.4f));
        }
        float fh = 30;
        tex("banner|" + w + "|" + h + "|" + rm[3] + "|" + seed, x, y, a, () -> bannerArt(w, h, rm, seed));
        if (hot) {
            int rh = Math.round(h - fh);
            tex("rail|" + rh, x + 6, y, 1, () -> rail(rh));
            tex("rail|" + rh, x + w - 7, y, 1, () -> rail(rh));
        }
        if (a > 0) {
            constellation(x + w * cside, y + 10, w * 0.5f, 24, seed, rm, a * (hot ? 1 : 0.6f));
        }
        float sx = x + (w - 1) / 2f, sy = y + h - fh + 10;
        if (a > 0.5f) {
            glyph(num, sx, sy, rm[6], a);
        }
        if (a > 0 && shoot) {
            float ww = w - 12, wh = h - fh, wx = x + 6;
            for (int k = 0; k < 2; k++) {
                float per = 1.4f + k * 0.9f;
                float p = ((t + Canvas.hash(seed, k, 31) * per) % per) / 0.3f;
                if (p >= 1) {
                    continue;
                }
                float hx = wx + ww * 1.05f - p * ww * 1.3f, hy = y + wh * (0.12f + k * 0.3f) + p * ww * 0.65f;
                Px.scissor(wx, y, wx + ww - 1, y + wh - 1);
                tex("trail|" + rm[3], Math.round(hx) - 1, Math.round(hy) - 14, a, () -> trail(rm));
                Px.endScissor();
            }
        }
        return new Banner(x, y, a, hot, h - fh);
    }

    // The banner's picture: a window that fades up into the sky (noise, faint streaks, a few sparks), side rails that fade
    // the same way, and the frame only at the bottom: a bar with points and curls on the sides curving down to a tip, and
    // the round seal with its four dots.
    private static Canvas bannerArt(int w, int h, int[] rm, int seed) {
        Canvas c = new Canvas(w, h);
        int fh = 30, wx = 6, ww = w - 12, wh = h - fh + 8, yb = h - fh;
        for (int j = 0; j < wh; j++) {
            for (int i = 0; i < ww; i++) {
                float tt = j / (float) wh, n = Canvas.vnoise(i / 10f, j / 10f, seed);
                int col = Px.mix(rm[1], rm[3], Px.clamp(tt * 0.7f + n * 0.45f - 0.1f, 0, 1));
                if ((i * 2 + j + seed * 5) % 29 == 0 && n > 0.45f) {
                    col = Px.mix(col, rm[5], 0.5f);
                }
                if (Canvas.hash(i, j, seed + 3) < 0.006f) {
                    col = rm[6];
                }
                c.P(wx + i, j, col, Px.clamp((float) Math.pow(tt, 1.25) * 0.9f + (n - 0.5f) * 0.15f, 0, 0.92f));
            }
        }
        for (int j = 0; j < wh; j++) {
            float a = (float) Math.pow(j / (float) wh, 1.4);
            c.P(wx, j, rm[5], a);
            c.P(wx + ww - 1, j, rm[5], a);
            c.P(wx + 1, j, rm[3], a * 0.5f);
            c.P(wx + ww - 2, j, rm[3], a * 0.5f);
        }
        float cx = (w - 1) / 2f;
        int bot = h - 1;
        for (int j = yb; j <= bot; j++) {
            float tt = (j - yb) / (float) (bot - yb);
            float half = (w / 2f - 2) * (1 - (float) Math.pow(tt, 1.7));
            for (int i = 0; i < w; i++) {
                float d = Math.abs(i - cx);
                if (d > half) {
                    continue;
                }
                boolean edge = half - d < 1.2f || j == yb;
                c.P(i, j, edge ? rm[5] : Px.mix(rm[0], rm[1], tt), edge ? 1 : 0.92f);
                if (!edge && half - d < 3.2f && half - d >= 2.2f) {
                    c.P(i, j, rm[3]);
                }
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            int ex = Math.round(cx + s * (w / 2f - 2));
            for (int k = 0; k < 4; k++) {
                c.P(ex + s * k, yb, rm[5]);
            }
            c.P(ex + s * 4, yb - 1, rm[6]);
            c.P(ex + s * 4, yb + 1, rm[4]);
            for (int k = 0; k < 5; k++) {
                c.P(Math.round(cx + s * (w / 2f - 6)) - s * k, yb - 1 - Math.round(Math.sqrt(k) * 1.6), rm[5]);
            }
        }
        int sy = yb + 10;
        for (int j = -10; j <= 10; j++) {
            for (int i = -10; i <= 10; i++) {
                double d = Math.hypot(i, j);
                if (d > 9.6) {
                    continue;
                }
                c.P(cx + i, sy + j, d > 8.4 ? rm[6] : d > 7.4 ? rm[3] : d > 5.6 && d < 6.5 ? rm[4] : Px.mix(rm[0], rm[1], 0.4f));
            }
        }
        c.P(cx, sy - 12, rm[6]);
        c.P(cx, sy + 12, rm[6]);
        c.P(cx - 12, sy, rm[6]);
        c.P(cx + 12, sy, rm[6]);
        return c;
    }

    // the white light on the rails under the mouse, stronger at the bottom
    private static Canvas rail(int h) {
        Canvas c = new Canvas(1, h);
        for (int j = 0; j < h; j++) {
            c.P(0, j, WHITE, (float) Math.pow(j / (float) h, 1.4) * 0.5f);
        }
        return c;
    }

    // a shooting star's trail, head at (1, 14), going up to the right
    private static Canvas trail(int[] rm) {
        Canvas c = new Canvas(30, 17);
        for (int q = 0; q < 26; q++) {
            int px = 1 + q, py = 14 - Math.round(q * 0.5f);
            float f = 1 - q / 26f;
            c.P(px, py, q < 3 ? WHITE : rm[6], f);
            c.P(px, py + 1, rm[5], f * 0.55f);
            if (q < 2) {
                c.P(px - 1, py, rm[6], f * 0.7f);
                c.P(px, py - 1, rm[6], f * 0.6f);
            }
        }
        return c;
    }

    // The banner's title and text under it.
    private static void under(Banner b, int w, String title, String desc, int[] rm, float dw) {
        if (b.a <= 0) {
            return;
        }
        float ty = b.y + b.winH + 30 + 4, cx = b.x + w / 2f;
        for (String l : Px.wrap(title, dw, 9, true)) {
            Px.T(l, cx, ty, b.hot ? WHITE : rm[6], 9, true, 0, true, b.a);
            ty += 11;
        }
        if (!desc.isEmpty()) {
            ty += 1;
            for (String l : Px.wrap(desc, dw, 8)) {
                Px.T(l, cx, ty, SOFT, 8, false, 0, false, b.a);
                ty += 10;
            }
        }
    }

    // ---------------------------------------------------------------- stars, lines, medallions

    // A star: a white core and a cross in the theme's color, never a dark outline.
    private static void star(float x, float y, int[] rm, float a, boolean big) {
        int xi = Math.round(x), yi = Math.round(y);
        Px.P(xi, yi, WHITE, a);
        Px.R(xi - 1, yi, 1, 1, rm[6], a * 0.8f);
        Px.R(xi + 1, yi, 1, 1, rm[6], a * 0.8f);
        Px.R(xi, yi - 1, 1, 1, rm[6], a * 0.8f);
        Px.R(xi, yi + 1, 1, 1, rm[6], a * 0.8f);
        if (big) {
            Px.P(xi + 2, yi, rm[5], a * 0.45f);
            Px.P(xi - 2, yi, rm[5], a * 0.45f);
            Px.P(xi, yi + 2, rm[5], a * 0.45f);
            Px.P(xi, yi - 2, rm[5], a * 0.45f);
        }
    }

    // A small constellation near a point: 3 to 5 stars joined by thin lines (painted once), the stars twinkling live.
    private void constellation(float cx, float cy, float rw, float rh, int seed, int[] rm, float a) {
        int n = 3 + (int) (Canvas.hash(seed, 1, 5) * 3);
        float[][] pts = new float[n][];
        for (int i = 0; i < n; i++) {
            pts[i] = new float[] {(Canvas.hash(seed, i, 11) - 0.5f) * rw, (Canvas.hash(seed, i, 12) - 0.5f) * rh};
        }
        java.util.Arrays.sort(pts, (p, q) -> Float.compare(p[0], q[0]));
        int cw = Math.round(rw) + 6, ch = Math.round(rh) + 6;
        float ox = Math.round(cx) - cw / 2, oy2 = Math.round(cy) - ch / 2;
        tex("cst|" + seed + "|" + cw + "|" + ch + "|" + rm[3], ox, oy2, a, () -> {
            Canvas c = new Canvas(cw, ch);
            for (int i = 1; i < n; i++) {
                line(c, pts[i - 1][0] + cw / 2f, pts[i - 1][1] + ch / 2f, pts[i][0] + cw / 2f, pts[i][1] + ch / 2f, rm[4], 0.35f);
            }
            return c;
        });
        for (int i = 0; i < n; i++) {
            float s = 0.55f + 0.45f * (float) Math.sin(t * (1 + Canvas.hash(seed, i, 13)) * 2 + i);
            star(ox + cw / 2f + pts[i][0], oy2 + ch / 2f + pts[i][1], rm, a * s, i == 0);
        }
    }

    // A round medallion: dark glass inside, a light ring, a dotted outer ring and four points (painted once).
    private void medal(float cx, float cy, int r, int[] rm, boolean hot, float a) {
        if (hot) {
            Px.glow(cx, cy, r * 2.5f, rm[4], 0.4f);
            aura(cx, cy, r + 6, rm, 12);
        }
        int o = r + 4, size = r * 2 + 9;
        tex("medal|" + r + "|" + rm[3], cx - r - 4, cy - r - 4, a, () -> {
            Canvas c = new Canvas(size, size);
            for (int j = -o; j <= o; j++) {
                for (int i = -o; i <= o; i++) {
                    double d = Math.hypot(i, j);
                    if (d <= r - 1) {
                        c.P(o + i, o + j, Px.mix(rm[0], rm[1], 0.5f), 0.88f);
                    } else if (d <= r + 0.4) {
                        c.P(o + i, o + j, rm[5]);
                    } else if (Math.abs(d - (r + 3)) < 0.5 && Math.floorMod(Math.round(Math.atan2(j, i) * 8), 2) == 0) {
                        c.P(o + i, o + j, rm[3], 0.8f);
                    }
                }
            }
            c.P(o, 0, rm[6]);
            c.P(o, 2 * o, rm[6]);
            c.P(0, o, rm[6]);
            c.P(2 * o, o, rm[6]);
            return c;
        });
    }

    // Dots turning around a point.
    private void aura(float cx, float cy, float rr, int[] rm, int n) {
        for (int k = 0; k < n; k++) {
            double ang = t * 1.2 + k * (6.28 / n);
            Px.P(cx + Math.round(Math.cos(ang) * rr), cy + Math.round(Math.sin(ang) * rr), rm[6], 0.5f + 0.5f * (float) Math.sin(t * 3 + k));
        }
    }

    // A seal's key in the 3 x 5 pixel letters, centered on (cx, cy).
    private static void glyph(char ch, float cx, float cy, int rgb, float a) {
        String[] g = F3.get(ch);
        if (g == null) {
            return;
        }
        int x = Math.round(cx), y = Math.round(cy);
        for (int j = 0; j < g.length; j++) {
            for (int i = 0; i < 3; i++) {
                if (g[j].charAt(i) == '#') {
                    Px.P(x - 1 + i, y - 2 + j, rgb, a);
                }
            }
        }
    }

    private static void lineGap(float x0, float y0, float x1, float y1, float gap, int rgb, float a) {
        float d = (float) Math.hypot(x1 - x0, y1 - y0);
        if (d <= 2 * gap || a <= 0) {
            return;
        }
        float ux = (x1 - x0) / d, uy = (y1 - y0) / d;
        line(x0 + ux * gap, y0 + uy * gap, x1 - ux * gap, y1 - uy * gap, rgb, a);
    }

    // A pixel line, drawn live in runs (one box per straight run, not one per pixel).
    private static void line(float fx0, float fy0, float fx1, float fy1, int rgb, float a) {
        int x0 = Math.round(fx0), y0 = Math.round(fy0), x1 = Math.round(fx1), y1 = Math.round(fy1);
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, e = dx + dy;
        boolean flat = dx >= -dy;
        int rx = x0, ry = y0, len = 0;
        for (int k = 0; k < 600; k++) {
            boolean done = x0 == x1 && y0 == y1;
            int e2 = 2 * e;
            int nx = x0, ny = y0;
            if (!done) {
                if (e2 >= dy) {
                    e += dy;
                    nx += sx;
                }
                if (e2 <= dx) {
                    e += dx;
                    ny += sy;
                }
            }
            len++;
            // the run ends when the line steps sideways (or at the end)
            boolean breaks = done || (flat ? ny != y0 : nx != x0);
            if (breaks) {
                if (flat) {
                    Px.R(Math.min(rx, x0), ry, len, 1, rgb, a);
                } else {
                    Px.R(rx, Math.min(ry, y0), 1, len, rgb, a);
                }
                rx = nx;
                ry = ny;
                len = 0;
            }
            if (done) {
                break;
            }
            x0 = nx;
            y0 = ny;
        }
    }

    private static void line(Canvas c, float fx0, float fy0, float fx1, float fy1, int rgb, float a) {
        int x0 = Math.round(fx0), y0 = Math.round(fy0), x1 = Math.round(fx1), y1 = Math.round(fy1);
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, e = dx + dy;
        for (int k = 0; k < 600; k++) {
            c.P(x0, y0, rgb, a);
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * e;
            if (e2 >= dy) {
                e += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                e += dx;
                y0 += sy;
            }
        }
    }

    // ---------------------------------------------------------------- textures

    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private static final Map<String, int[]> TEX_SIZE = new HashMap<>();
    private static final Set<String> MISSING = new HashSet<>();
    private static int texNext;

    // Draws the picture painted by make at (x, y) with alpha a, painting it the first time; false when there is none.
    private static boolean tex(String key, float x, float y, float a, Supplier<Canvas> make) {
        if (MISSING.contains(key)) {
            return false;
        }
        ResourceLocation rl = TEX.get(key);
        if (rl == null) {
            Canvas c = make.get();
            if (c == null) {
                MISSING.add(key);
                return false;
            }
            rl = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/dungeon_" + texNext++);
            Minecraft.getInstance().getTextureManager().register(rl, new DynamicTexture(c.image()));
            TEX.put(key, rl);
            TEX_SIZE.put(key, new int[] {c.w, c.h});
        }
        if (a <= 0.01f) {
            return true;
        }
        int[] s = TEX_SIZE.get(key);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, Math.min(1, a));
        Px.g.blit(rl, Math.round(x), Math.round(y), 0, 0, s[0], s[1], s[0], s[1]);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        return true;
    }

    // One of Stark's 50 x 50 choice icons (textures/gui/dungeon/<id>.png) at size x size.
    private static void png(String id, float x, float y, int size, float a) {
        if (a <= 0.01f) {
            return;
        }
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/dungeon/" + id + ".png");
        if (!Minecraft.getInstance().getResourceManager().getResource(rl).isPresent()) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, Math.min(1, a));
        Px.g.blit(rl, Math.round(x), Math.round(y), size, size, 0, 0, 50, 50, 50, 50);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    // A skill's icon in a square box, with alpha (the placeholder sigil when it has no icon).
    private static void skillIcon(Power power, int slot, float x, float y, int size, float a, float bright) {
        if (a <= 0.01f) {
            return;
        }
        ResourceLocation rl = SkillIcons.icon(power, slot);
        if (rl == null) {
            if (a > 0.5f) {
                SkillIcons.draw(Px.g, Px.font, power, slot, Math.round(x), Math.round(y), size, bright);
            }
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(bright, bright, bright, Math.min(1, a));
        Px.g.blit(rl, Math.round(x), Math.round(y), size, size, 0, 0, 1, 1, 1, 1);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    // A skill's icon cut round (it fills the medallion's circle); its initial when it has no icon.
    private static void circleSkill(Power power, int slot, float cx, float cy, int r, float a, float bright) {
        ResourceLocation rl = SkillIcons.icon(power, slot);
        int d = r * 2;
        boolean ok = rl != null && tex("ci|" + rl + "|" + d, cx - r, cy - r, a, () -> round(rl, d, false));
        if (!ok) {
            String nm = power.abilityName(slot).getString();
            Px.T(nm.isEmpty() ? "?" : nm.substring(0, 1).toUpperCase(), cx, cy - 5, SoulPlate.ramp(power.id())[6], 12, true, 0, true, a);
        }
    }

    // A soul's face (its skin's front, with the hat layer) cut round; its initial when there is no skin.
    private static void circleFace(String powerId, float cx, float cy, int r, float a) {
        ResourceLocation rl = SkinDraw.skin(powerId);
        int d = r * 2;
        boolean ok = rl != null && tex("cf|" + rl + "|" + d, cx - r, cy - r, a, () -> round(rl, d, true));
        if (!ok) {
            String nm = name(powerId);
            Px.T(nm.isEmpty() ? "?" : nm.substring(0, 1).toUpperCase(), cx, cy - 6, SoulPlate.ramp(powerId)[6], 14, true, 0, true, a);
        }
    }

    // Reads a texture and paints it into a d x d circle: the whole picture, or (face) the 8 x 8 face of a skin + its hat.
    private static Canvas round(ResourceLocation src, int d, boolean face) {
        var res = Minecraft.getInstance().getResourceManager().getResource(src);
        if (res.isEmpty()) {
            return null;
        }
        try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
            int iw = img.getWidth(), ih = img.getHeight();
            float k = iw / 64f;
            Canvas c = new Canvas(d, d);
            float r = d / 2f;
            for (int j = 0; j < d; j++) {
                for (int i = 0; i < d; i++) {
                    float dx = i + 0.5f - r, dy = j + 0.5f - r;
                    if (dx * dx + dy * dy > r * r) {
                        continue;
                    }
                    if (face) {
                        int sx = (int) ((8 + i * 8f / d) * k), sy = (int) ((8 + j * 8f / d) * k);
                        put(c, i, j, img.getPixelRGBA(Math.min(iw - 1, sx), Math.min(ih - 1, sy)));
                        put(c, i, j, img.getPixelRGBA(Math.min(iw - 1, sx + Math.round(32 * k)), Math.min(ih - 1, sy)));
                    } else {
                        put(c, i, j, img.getPixelRGBA(Math.min(iw - 1, i * iw / d), Math.min(ih - 1, j * ih / d)));
                    }
                }
            }
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    // NativeImage pixels are ABGR
    private static void put(Canvas c, int i, int j, int abgr) {
        float a = (abgr >>> 24) / 255f;
        if (a <= 0) {
            return;
        }
        c.P(i, j, (abgr & 0xFF) << 16 | (abgr >> 8 & 0xFF) << 8 | (abgr >> 16 & 0xFF), a);
    }

    private static String name(String powerId) {
        Power p = Powers.get(powerId);
        return p == null ? powerId : p.name().getString();
    }

    private static String keyName(Power power, int slot) {
        if (PowerData.isUlt(slot)) {
            return "V";
        }
        return switch (slot) {
            case 0 -> "Z";
            case 1 -> "X";
            case 2 -> "C";
            case PowerData.SLOT_EXTRA -> "B";
            default -> "?";
        };
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && Px.click(Px.toGrid(mouseX), Px.toGrid(mouseY))) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && step == Step.KIT && kitFrom >= 0) {
            // first back to the skill choice
            click();
            kitFrom = -1;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && (step == Step.STEAL || step == Step.PICK || step == Step.KIT)) {
            back();
            return true;
        }
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9 && t - stepAt > 0.25f) {
            int i = keyCode - GLFW.GLFW_KEY_1;
            switch (step) {
                case MODE -> {
                    if (i < 2) {
                        pickMode(i == 1);
                    }
                }
                case SOUL -> {
                    if (i < 2) {
                        answerSoul(i == 0);
                    }
                }
                case CARDS -> {
                    if (i < choices.ids().size()) {
                        pickCard(i);
                    }
                }
                case STEAL -> {
                    Power boss = Powers.get(choices.boss());
                    if (i < SkillSwap.KEYS && boss != null && PowerLogic.ability(boss, i) != null) {
                        send(chosen, i);
                    }
                }
                case PICK -> {
                    if (i < choices.beaten().size()) {
                        send(chosen, i);
                    }
                }
                default -> {
                }
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
