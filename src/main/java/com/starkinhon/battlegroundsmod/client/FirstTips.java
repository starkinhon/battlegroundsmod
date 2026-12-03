// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.client.fx.DomainScene;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.ui.Canvas;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.power.PowerData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// First-time tips (Stark 2026-12-02, preview forja/tutoriais-dmz/v2 approved): the first time something happens in the
// progression (guard broken, ult ready, teleport unlocked, a Dragon Ball, stamina run out, inside an enemy domain), a
// short tip slides in under the quest corner for 6 s without pausing anything: a soft shadow from the screen edge, a
// medallion with a star in the tip's color, the title, one line and the key in a pill, and a dotted line running out.
// Each one shows once per PC (FxConfig.markSeen); "Mostrar dicas de novo" in the settings brings them back.
public final class FirstTips {
    private static final float LIFE = 6;

    // id, hue
    private record Tip(String id, float hue) {
    }

    private static final Tip GUARDA = new Tip("guarda", 8), ULT = new Tip("ult", 40), TELEPORTE = new Tip("teleporte", 205),
            ESFERA = new Tip("esfera", 30), ESTAMINA = new Tip("estamina", 120), DOMINIO = new Tip("dominio", 276);

    private static final List<Tip> QUEUE = new ArrayList<>();
    private static Tip shown;
    private static long shownAt;
    private static int balls;
    private static int tick;
    private static boolean ultWasLow;

    private FirstTips() {
    }

    private static String key(Tip t) {
        return "tip_" + t.id;
    }

    // In the progression only (the Caminho is on only in the Souls world), with the hints on, nothing covering the HUD.
    private static boolean open(Minecraft minecraft) {
        return minecraft.player != null && PathClient.on() && FxConfig.hints() && !IntroHud.active() && !IntroHud.running()
                && !CutsceneHud.hidden();
    }

    private static void want(Tip t) {
        if (t == shown || QUEUE.contains(t) || FxConfig.seen(key(t))) {
            return;
        }
        QUEUE.add(t);
    }

    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            QUEUE.clear();
            shown = null;
            ultWasLow = false;
            return;
        }
        if (!open(minecraft)) {
            return;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        if (data.hasPower()) {
            if (GuardBar.broken()) {
                want(GUARDA);
            }
            // only a bar seen filling up (not one already full on joining) and only with the ult awake (SoulSync)
            boolean full = data.ult >= PowerData.MAX_ULT;
            if (full && ultWasLow && com.starkinhon.battlegroundsmod.power.SoulSync.awake(player, com.starkinhon.battlegroundsmod.power.Powers.get(data.power), PowerData.SLOT_ULT)) {
                want(ULT);
            }
            ultWasLow = !full;
            if (data.combat && data.stamina >= 0 && data.stamina <= data.staminaMax * 0.05f) {
                want(ESTAMINA);
            }
        }
        if (DomainScene.insideOther()) {
            want(DOMINIO);
        }
        if (++tick % 20 == 0 && !FxConfig.seen(key(ESFERA))) {
            balls = 0;
            for (var ball : ModItems.DRAGON_BALLS) {
                for (ItemStack s : player.getInventory().items) {
                    if (s.is(ball.get())) {
                        balls++;
                        break;
                    }
                }
            }
            if (balls > 0) {
                want(ESFERA);
            }
        }
        if (shown == null && !QUEUE.isEmpty() && minecraft.screen == null) {
            shown = QUEUE.remove(0);
            shownAt = System.currentTimeMillis();
            FxConfig.markSeen(key(shown));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6f, 0.4f));
        }
    }

    // The server's "Teleporte liberado!" (movement/Movement.teleportProgress) is the only sign of it on the client.
    public static void chat(ClientChatReceivedEvent event) {
        if (event.getMessage().getContents() instanceof TranslatableContents tc
                && tc.getKey().equals("message.soulsbattlegrounds.teleport_unlocked") && open(Minecraft.getInstance())) {
            want(TELEPORTE);
        }
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (shown == null || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        float life = (System.currentTimeMillis() - shownAt) / 1000f;
        if (life > LIFE + 0.4f) {
            shown = null;
            return;
        }
        Px.begin(graphics, -1, -1);
        try {
            draw(shown, life);
        } finally {
            Px.end();
        }
    }

    private static void draw(Tip tip, float life) {
        int[] rm = SoulPlate.ramp(tip.hue, 0.7f);
        float in = Px.easeOut(life / 0.35f), out = life > LIFE ? Px.easeOut((life - LIFE) / 0.4f) : 0, a = in * (1 - out);
        if (a <= 0.01f) {
            return;
        }
        String title = I18n.get("tip.soulsbattlegrounds." + tip.id + ".t");
        String body = tip == ESFERA ? I18n.get("tip.soulsbattlegrounds.esfera.s", Math.max(1, balls)) : I18n.get("tip.soulsbattlegrounds." + tip.id + ".s");
        List<String> keys = keys(tip);
        int w = 190;
        List<String> lines = Px.wrap(body, keys.isEmpty() ? 150 : 120, 7);
        int h = 26 + (lines.size() - 1) * 9;
        float x = Math.round(8 - 24 * (1 - in)), y = Math.round(QuestHud.bottom + 4);

        // a soft shadow born at the screen edge (no box, no line), painted once per size and color
        int sw = w + 48, sh = h + 16;
        PathTab.tex("tipshade|" + h + "|" + rm[0], x - 8, y - 8, a, () -> {
            Canvas c = new Canvas(sw, sh);
            int col = Px.mix(Px.rgb(5, 5, 12), rm[0], 0.35f);
            for (int yy = 0; yy < sh; yy++) {
                float fy = Math.abs((yy - 8 - h / 2f) / (h / 2f + 8)), vy = 1 - smooth((fy - 0.55f) / 0.45f);
                for (int xx = 0; xx < sw; xx++) {
                    float fx = Px.clamp(xx / (float) sw, 0, 1), vx = 1 - smooth((fx - 0.35f) / 0.65f);
                    float k = vx * vy;
                    if (k > 0.02f) {
                        c.P(xx, yy, col, 0.72f * k);
                    }
                }
            }
            return c;
        });

        // the medallion with a star in the tip's color
        float mx = x + 12, my = Math.round(y + h / 2f);
        medal(mx, my, rm, a);
        Px.glow(mx, my, 11, rm[4], 0.35f * a * (0.6f + 0.4f * (float) Math.sin(Px.time * 4)));
        PathTab.star(mx, my, rm, a, true);

        Px.T(title, x + 30, y + 4, rm[5], 8, true, -1, true, a);
        for (int k = 0; k < lines.size(); k++) {
            String l = lines.get(k);
            Px.T(l, x + 30, y + 15 + k * 9, 0xE2DEEC, 7, false, -1, true, a);
            if (k == lines.size() - 1) {
                float kx = x + 30 + Px.tw(l, 7) + 4;
                for (String kk : keys) {
                    kx += pill(kk, kx, y + 13 + k * 9, rm, a) + 3;
                }
            }
        }
        // the time left: a dotted line running out
        float rest = Px.clamp(1 - life / LIFE, 0, 1);
        DiarioTutorial.line(x + 30, y + h + 1, x + 30 + Math.round(120 * rest), y + h + 1, rm[4], 0.7f * a, 2);
    }

    // The keys a tip names, read from the player's own bindings.
    private static List<String> keys(Tip tip) {
        if (tip == ULT) {
            return List.of(Keybinds.ABILITIES.get(3).getTranslatedKeyMessage().getString());
        }
        if (tip == TELEPORTE) {
            return List.of(Minecraft.getInstance().options.keySprint.getTranslatedKeyMessage().getString(), I18n.get("tip.soulsbattlegrounds.duas_vezes"));
        }
        return List.of();
    }

    // A key in a small pill; returns its width.
    private static int pill(String lb, float x, float y, int[] rm, float a) {
        int w = Px.tw(lb, 7, true) + 8;
        Px.R(x + 1, y, w - 2, 1, rm[4], 0.9f * a);
        Px.R(x + 1, y + 10, w - 2, 1, rm[4], 0.9f * a);
        Px.R(x, y + 1, 1, 9, rm[4], 0.9f * a);
        Px.R(x + w - 1, y + 1, 1, 9, rm[4], 0.9f * a);
        Px.R(x + 1, y + 1, w - 2, 9, Px.mix(rm[0], rm[1], 0.5f), 0.92f * a);
        Px.T(lb, x + 4, y + 2, 0xFFFFFF, 7, true, -1, false, a);
        return w;
    }

    // A round medallion (r 8): dark glass, a light ring, a dotted outer ring, four points (painted once per color).
    private static void medal(float cx, float cy, int[] rm, float a) {
        int r = 8, o = r + 4, size = r * 2 + 9;
        PathTab.tex("tipmedal|" + rm[3], cx - r - 4, cy - r - 4, a, () -> {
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

    private static float smooth(float x) {
        x = Px.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }
}
