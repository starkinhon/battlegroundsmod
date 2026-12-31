// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.x1.ExpArte;
import com.starkinhon.battlegroundsmod.client.x1.ExpArte.Opt;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Experiência do jogador (Stark 2026-11-22, after the Jujutsu Verse's "Player settings"): the player's own options on
// one screen, opened with O (Controls can change it) or the button on the pause menu.
// - Desempenho: what the effects cost (quality, screen shake, impact frames, shaders, debris, auras, trails, the
//   biomes' particles, how far effects are drawn, other players' effects in a light version). The defaults are the
//   game as it looks today: the lower options only take away.
// - Interface: the missions' auto tracking, the cooldown seconds, the hint bubbles, Kokushibo's kanji and Saitama's
//   camera cuts.
// - Técnicas (Stark 2026-11-26): the learned flight, the teleport (Ctrl 2x) and the Reverse Cursed Technique can be
//   turned off (they got in the way in PvP); the server keeps the choice (world/SoulsRules).
// - Mundo: the Souls game rules of the world; only its owner or an operator changes them (the server checks it,
//   world/SoulsRules).
// The player's options are saved in the client config file (client/fx/FxConfig) at every click; the rules go to the
// server. The page itself is client/x1/ExpArte (Stark 2026-12-31, the new interface): this screen keeps the options.
public class SoulsSettingsScreen extends Screen {
    private static final int TAB_PERF = 0, TAB_UI = 1, TAB_SKILLS = 2, TAB_WORLD = 3;

    // the world's rules as the server last said (bit i = SoulsRules.rules().get(i)), and whether this player may change them
    private static int ruleBits;
    private static boolean canEdit, rulesKnown;
    // the tab last opened (kept while the game runs)
    private static int tab = TAB_PERF;

    private final Screen parent;
    private ExpArte arte;
    // what can be clicked (the dev tools look for it by name)
    private List<ExpArte.Hit> hits = List.of();

    public SoulsSettingsScreen(Screen parent) {
        super(Component.translatable("screen.soulsbattlegrounds.exp.title"));
        this.parent = parent;
    }

    // ---------------------------------------------------------------- opening

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.screen == null) {
            minecraft.setScreen(new SoulsSettingsScreen(null));
        }
    }

    // The pause menu's button, in the menu's own column right under its last button ("Salvar e voltar"), the same width
    // and the same 4 px gap as the others. The corners are taken by other mods (Stark 2026-11-23: Customizable Player
    // Models sits in the top left one). Only the buttons in the middle column count, so a mod's corner button never moves
    // it; with no room below (a tiny window), it goes to the bottom right corner.
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PauseScreen pause) || !pause.showsPauseMenu()) {
            return;
        }
        // Stark 2026-11-26: the button takes the place of "Save and Quit to Title" / "Disconnect", which moves one row down.
        // Only the middle column counts (Customizable Player Models and other mods sit in the corners).
        int w = 204, h = 20, mid = pause.width / 2, bottom = -1;
        net.minecraft.client.gui.components.AbstractWidget quit = null;
        for (net.minecraft.client.gui.components.events.GuiEventListener l : event.getListenersList()) {
            if (l instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible
                    && Math.abs(widget.getX() + widget.getWidth() / 2 - mid) <= 4 && widget.getWidth() >= 98) {
                bottom = Math.max(bottom, widget.getY() + widget.getHeight());
                if (isQuit(widget)) {
                    quit = widget;
                }
            }
        }
        int x = mid - w / 2, y;
        if (quit != null && quit.getY() + quit.getHeight() + 4 + h <= pause.height - 4) {
            y = quit.getY();
            w = quit.getWidth();
            x = quit.getX();
            int down = h + 4;
            for (net.minecraft.client.gui.components.events.GuiEventListener l : event.getListenersList()) {
                if (l instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible
                        && widget.getY() >= quit.getY() && Math.abs(widget.getX() + widget.getWidth() / 2 - mid) <= 4
                        && widget.getWidth() >= 98) {
                    widget.setY(widget.getY() + down);
                }
            }
        } else {
            y = bottom < 0 ? pause.height / 4 + 152 : bottom + 4;
            if (y + h > pause.height - 4) {
                w = 130;
                x = pause.width - w - 6;
                y = pause.height - h - 6;
            }
        }
        event.addListener(Button.builder(Component.translatable("screen.soulsbattlegrounds.exp.button"),
                b -> Minecraft.getInstance().setScreen(new SoulsSettingsScreen(pause))).bounds(x, y, w, h).build());
    }

    private static boolean isQuit(net.minecraft.client.gui.components.AbstractWidget widget) {
        return widget.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
                && (t.getKey().equals("menu.returnToMenu") || t.getKey().equals("menu.disconnect") || t.getKey().equals("gui.disconnect"));
    }

    // A world joined: the server learns this player's choice of the missions' auto tracking and of the techniques.
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        rulesKnown = false;
        FxConfig.bloodDefaultOn();
        sendPrefs();
    }

    private static void sendPrefs() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.SoulsPrefs(FxConfig.autoTrack(), FxConfig.flight(), FxConfig.teleport(),
                    FxConfig.reverse()));
        }
    }

    // From the server (ModPayloads.SoulsRulesSync).
    public static void rules(int bits, boolean edit) {
        ruleBits = bits;
        canEdit = edit;
        rulesKnown = true;
    }

    @Override
    protected void init() {
        if (minecraft != null && minecraft.getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.SoulsRule(-1, false));
        }
        if (arte == null) {
            arte = new ExpArte(List.of(options(TAB_PERF), options(TAB_UI), options(TAB_SKILLS), options(TAB_WORLD)), tab, () -> canEdit, () -> rulesKnown);
            hits = arte.hits;
        }
    }

    @Override
    public void removed() {
        if (arte != null) {
            tab = arte.aba();
            arte.fecha();
            arte = null;
        }
    }

    // ---------------------------------------------------------------- the options

    private static String[] labels(String... keys) {
        return keys;
    }

    private static int b(boolean on) {
        return on ? 1 : 0;
    }

    private static List<Opt> options(int which) {
        List<Opt> list = new ArrayList<>();
        String[] offOn = labels("off", "on");
        if (which == TAB_PERF) {
            list.add(new Opt("quality", labels("low", "mid", "high"), FxConfig::effectQuality, v -> FxConfig.set(FxConfig.EFFECT_QUALITY, v)));
            list.add(new Opt("shake", labels("off", "normal", "strong"), () -> Math.round(Math.max(0, Math.min(2, FxConfig.shake()))),
                    v -> FxConfig.set(FxConfig.SHAKE, (double) v)));
            list.add(new Opt("impact", labels("off", "soft", "on"),
                    () -> !FxConfig.get(FxConfig.IMPACT_FRAMES) ? 0 : FxConfig.get(FxConfig.REDUCED_FLASH) ? 1 : 2, v -> {
                        FxConfig.set(FxConfig.IMPACT_FRAMES, v > 0);
                        FxConfig.set(FxConfig.REDUCED_FLASH, v == 1);
                    }));
            list.add(new Opt("shaders", offOn,
                    () -> b(FxConfig.get(FxConfig.DISTORTION) && FxConfig.get(FxConfig.BLOOM) && FxConfig.get(FxConfig.RADIAL_BLUR)), v -> {
                        FxConfig.set(FxConfig.DISTORTION, v == 1);
                        FxConfig.set(FxConfig.BLOOM, v == 1);
                        FxConfig.set(FxConfig.RADIAL_BLUR, v == 1);
                    }));
            list.add(new Opt("realism", offOn, () -> b(FxConfig.get(FxConfig.REALISMO)), v -> FxConfig.set(FxConfig.REALISMO, v == 1)));
            list.add(new Opt("debris", labels("few", "normal"), () -> b(!FxConfig.fewDebris()), v -> FxConfig.set(FxConfig.FEW_DEBRIS, v == 0)));
            list.add(new Opt("aura", labels("off", "light", "full"), FxConfig::auraMode, v -> FxConfig.set(FxConfig.AURA_MODE, v)));
            list.add(new Opt("trails", offOn, () -> b(FxConfig.bladeTrails()), v -> FxConfig.set(FxConfig.BLADE_TRAILS, v == 1)));
            list.add(new Opt("blood", labels("off", "little", "medium", "more"), FxConfig::blood, v -> FxConfig.set(FxConfig.BLOOD, v)));
            list.add(new Opt("gore", offOn, () -> b(FxConfig.gore()), v -> FxConfig.set(FxConfig.GORE, v == 1)));
            list.add(new Opt("attacklight", offOn, () -> b(FxConfig.attackLight()), v -> FxConfig.set(FxConfig.ATTACK_LIGHT, v == 1)));
            list.add(new Opt("attackblend", offOn, () -> b(FxConfig.attackBlend()), v -> FxConfig.set(FxConfig.ATTACK_BLEND, v == 1)));
            list.add(new Opt("ultcamera", offOn, () -> b(FxConfig.get(FxConfig.ULT_CAMERA)), v -> FxConfig.set(FxConfig.ULT_CAMERA, v == 1)));
            list.add(new Opt("nightsight", offOn, () -> b(FxConfig.autoNightVision()), v -> FxConfig.set(FxConfig.AUTO_NIGHT_VISION, v == 1)));
            list.add(new Opt("ambient", offOn, () -> b(FxConfig.ambient()), v -> FxConfig.set(FxConfig.AMBIENT, v == 1)));
            list.add(new Opt("range", labels("16", "32", "64", "all"), () -> FxConfig.get(FxConfig.EFFECT_RANGE),
                    v -> FxConfig.set(FxConfig.EFFECT_RANGE, v)));
            list.add(new Opt("others", offOn, () -> b(FxConfig.othersLight()), v -> FxConfig.set(FxConfig.OTHERS_LIGHT, v == 1)));
        } else if (which == TAB_UI) {
            // the combat camera (client/ShoulderCam); with Shoulder Surfing installed that one runs instead
            list.add(new Opt("camera", offOn, () -> b(FxConfig.get(FxConfig.COMBAT_CAMERA)), v -> FxConfig.set(FxConfig.COMBAT_CAMERA, v == 1)));
            list.add(new Opt("camera_dist", labels("near", "normal", "far"), () -> FxConfig.get(FxConfig.COMBAT_CAMERA_DISTANCE),
                    v -> FxConfig.set(FxConfig.COMBAT_CAMERA_DISTANCE, v)));
            list.add(new Opt("column", labels("normal", "compact"), () -> b(FxConfig.compactColumn()),
                    v -> FxConfig.set(FxConfig.COMPACT_COLUMN, v == 1)));
            list.add(new Opt("cooldown", offOn, () -> b(FxConfig.cooldownNumbers()), v -> FxConfig.set(FxConfig.COOLDOWN_NUMBERS, v == 1)));
            list.add(new Opt("autotrack", offOn, () -> b(FxConfig.autoTrack()), v -> {
                FxConfig.set(FxConfig.AUTO_TRACK, v == 1);
                sendPrefs();
            }));
            list.add(new Opt("rpg", offOn, () -> b(FxConfig.hudRpg()), v -> FxConfig.set(FxConfig.HUD_RPG, v == 1)));
            list.add(new Opt("hints", offOn, () -> b(FxConfig.hints()), v -> FxConfig.set(FxConfig.HINTS, v == 1)));
            // the Diário's light and the first-time tips (DiarioTutorial, FirstTips) show once per PC; this brings them back
            list.add(new Opt("hints_again", labels("seen", "again"), () -> FxConfig.anySeen() ? 0 : 1, v -> {
                if (v == 1) {
                    FxConfig.resetSeen();
                }
            }));
            list.add(new Opt("kanji", offOn, () -> b(FxConfig.formKanji()), v -> FxConfig.setFormKanji(v == 1)));
        } else if (which == TAB_SKILLS) {
            list.add(new Opt("flight", offOn, () -> b(FxConfig.flight()), v -> {
                FxConfig.set(FxConfig.FLIGHT_ON, v == 1);
                sendPrefs();
            }));
            list.add(new Opt("teleport", offOn, () -> b(FxConfig.teleport()), v -> {
                FxConfig.set(FxConfig.TELEPORT_ON, v == 1);
                sendPrefs();
            }));
            list.add(new Opt("reverse", offOn, () -> b(FxConfig.reverse()), v -> {
                FxConfig.set(FxConfig.REVERSE_ON, v == 1);
                sendPrefs();
            }));
        } else {
            // the order of world/SoulsRules.rules(), then the free world (power/WorldOrigin)
            String[] rules = {"rule_destruction", "rule_hurl", "rule_clash", "rule_bots", "rule_kokushibo", "rule_tier0", "rule_blocks", "rule_souls", "rule_aircombat", "rule_free"};
            for (int i = 0; i < rules.length; i++) {
                int bit = 1 << i, index = i;
                list.add(new Opt(rules[i], offOn, () -> b((ruleBits & bit) != 0), v -> {
                    ruleBits = v == 1 ? ruleBits | bit : ruleBits & ~bit;
                    PacketDistributor.sendToServer(new ModPayloads.SoulsRule(index, v == 1));
                }));
            }
        }
        return list;
    }

    // ---------------------------------------------------------------- drawing and input

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (arte != null) {
            arte.desenha(graphics);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return arte != null && arte.clica(button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return arte != null && arte.roda(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Keybinds.SETTINGS.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return arte != null && arte.tecla(keyCode) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
