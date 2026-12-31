// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.client.fx.DomainScene;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.x1.Beira;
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

// First-time tips (Stark 2026-12-02): the first time something happens in the progression (guard broken, ult ready, teleport
// unlocked, a Dragon Ball, stamina run out, inside an enemy domain), a short tip slides in under the quest corner for 6 s
// without pausing anything: a torn strip with a star in the tip's color, the title, one line and the keys (x1/Beira).
// Each one shows once per PC (FxConfig.markSeen); "Mostrar dicas de novo" in the settings brings them back.
public final class FirstTips {
    private static final float LIFE = 6000;

    // id, hue
    private record Tip(String id, float hue) {
    }

    private static final Tip GUARDA = new Tip("guarda", 8), ULT = new Tip("ult", 40), TELEPORTE = new Tip("teleporte", 205),
            ESFERA = new Tip("esfera", 30), ESTAMINA = new Tip("estamina", 120), DOMINIO = new Tip("dominio", 276);

    private static final List<Tip> QUEUE = new ArrayList<>();
    private static Tip shown;
    private static long shownAt, antes;
    // how far the tip is out of the way of a big moment (QuestHud.ocupada); its time waits meanwhile
    private static float fora;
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
        long now = System.currentTimeMillis();
        long d = Math.min(100, now - antes);
        antes = now;
        fora = QuestHud.ocupada() ? Math.min(1, fora + d / 260f) : Math.max(0, fora - d / 380f);
        if (fora > 0) {
            shownAt += d;
        }
        if (fora >= 1) {
            return;
        }
        float life = now - shownAt;
        if (life > LIFE + 400) {
            shown = null;
            return;
        }
        String k = "tip.soulsbattlegrounds." + shown.id;
        Beira.dica(graphics, shown.hue, I18n.get(k + ".t"), shown == ESFERA ? I18n.get(k + ".s", Math.max(1, balls)) : I18n.get(k + ".s"), keys(shown), QuestHud.bottom + 6, life, LIFE, -fora * fora * 260);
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
}
