// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.x1.LutaArte;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// Vanilla status bars changed by the mod:
// - In combat mode the XP bar becomes the ult bar: in the soul's color, on fire when full (x1/LutaArte).
// - Vanilla's action bar message ("Combat mode on!", warnings) is lifted above the base attack selector, so it never
//   lands on it.
// - Above Tier 10 health goes past 20, so the hearts row stays one row of 10 hearts, each one a tenth of the max,
//   with the real numbers next to it (vanilla would stack dozens of rows).
public final class StatusBars {
    private static final ResourceLocation HEART_CONTAINER = ResourceLocation.withDefaultNamespace("hud/heart/container");
    private static final ResourceLocation HEART_FULL = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final ResourceLocation HEART_HALF = ResourceLocation.withDefaultNamespace("hud/heart/half");
    // Vanilla draws the action bar message's text from guiHeight - 72 down 9 pixels.
    private static final int OVERLAY_MESSAGE_TOP = 72;
    private static boolean overlayLifted;
    private static boolean effectsMoved;
    private static boolean bossMoved;
    private static boolean titleShrunk;
    // Vanilla's boss bars are this wide; at the right the soul's name takes the first lines and the attacks the edge.
    private static final int BOSS_W = 182, NAME_H = 30, ATTACKS_W = 60;

    private StatusBars() {
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        boolean combat = data.hasPower() && data.combat;
        ResourceLocation name = event.getName();
        if (name.equals(VanillaGuiLayers.OVERLAY_MESSAGE) && BaseAttacks.stackTop != Integer.MIN_VALUE) {
            GuiGraphics graphics = event.getGuiGraphics();
            int textTop = graphics.guiHeight() - OVERLAY_MESSAGE_TOP;
            int lift = textTop + minecraft.font.lineHeight + 3 - BaseAttacks.stackTop;
            if (lift > 0) {
                graphics.pose().pushPose();
                graphics.pose().translate(0, -lift, 0);
                overlayLifted = true;
            }
            return;
        }
        if (name.equals(VanillaGuiLayers.TITLE)) {
            // an incursion's title is four times the text's size: a long one would run under the attacks
            GuiGraphics graphics = event.getGuiGraphics();
            float w = graphics.guiWidth(), h = graphics.guiHeight();
            float k = minecraft.gui.title == null ? 1 : (w - 2 * ATTACKS_W) / Math.max(1, minecraft.font.width(minecraft.gui.title) * 4f);
            if (k < 1 && com.starkinhon.battlegroundsmod.client.fx.nk.IncursoesCena.perto()) {
                graphics.pose().pushPose();
                graphics.pose().translate(w / 2, h / 2, 0);
                graphics.pose().scale(k, k, 1);
                graphics.pose().translate(-w / 2, -h / 2, 0);
                titleShrunk = true;
            }
            return;
        }
        if (name.equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            // a small window: the mission in the corner would cover them, so they go between it and the attacks
            GuiGraphics graphics = event.getGuiGraphics();
            float left = QuestHud.direita + 5, w = graphics.guiWidth();
            if (QuestHud.direita > 0 && left > (w - BOSS_W) / 2f) {
                float right = w - ATTACKS_W, k = Mth.clamp((right - left) / BOSS_W, .5f, 1);
                graphics.pose().pushPose();
                graphics.pose().translate(Math.max(left + BOSS_W * k / 2, (left + right) / 2), NAME_H, 0);
                graphics.pose().scale(k, k, 1);
                graphics.pose().translate(-w / 2, 0, 0);
                bossMoved = true;
            }
            return;
        }
        if (name.equals(VanillaGuiLayers.EFFECTS) && LutaArte.topo() > 0) {
            // a small window: the soul's name takes the corner, the effects stand beside it
            event.getGuiGraphics().pose().pushPose();
            event.getGuiGraphics().pose().translate(-Math.round(LutaArte.topo()), 0, 0);
            effectsMoved = true;
            return;
        }
        if (name.equals(VanillaGuiLayers.CROSSHAIR) && AirFightClient.active()) {
            // The combat flight locked on someone: its own camera looks between the two, the crosshair only got in the
            // way of the view (Stark 2026-12-02).
            event.setCanceled(true);
            return;
        }
        if (name.equals(VanillaGuiLayers.SELECTED_ITEM_NAME) && BaseAttacks.movesItemName()) {
            // Drawn above the attack selector by BaseAttacks, which sits right over the hearts.
            event.setCanceled(true);
            return;
        }
        if (name.equals(VanillaGuiLayers.EXPERIENCE_BAR)) {
            // the ult bar stands higher than vanilla's: what is over it makes room
            long now = net.minecraft.Util.getMillis();
            lift = Mth.clamp(lift + (combat ? 1 : -1) * Math.min(200, now - liftAt) / 160f, 0, 1);
            liftAt = now;
            minecraft.gui.leftHeight += Math.round(lift * 5);
            minecraft.gui.rightHeight += Math.round(lift * 5);
        }
        boolean rpg = FxConfig.hudRpg() && minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
        if (combat && name.equals(VanillaGuiLayers.EXPERIENCE_BAR)) {
            event.setCanceled(true);
            LutaArte.ult(event.getGuiGraphics(), Mth.clamp(data.ult / PowerData.MAX_ULT, 0, 1), soulRamp(data.power), ultKey(data));
        } else if (combat && name.equals(VanillaGuiLayers.EXPERIENCE_LEVEL)) {
            event.setCanceled(true);
        } else if (rpg && name.equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            // "HUD RPG" (Experiência do jogador): life, armor, food and air in two bars
            event.setCanceled(true);
            int y = event.getGuiGraphics().guiHeight() - minecraft.gui.leftHeight - Math.round(lift * 2);
            LutaArte.corpo(event.getGuiGraphics(), player, y);
            minecraft.gui.leftHeight = event.getGuiGraphics().guiHeight() - y + 17;
            if (!(player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity)) {
                minecraft.gui.rightHeight = minecraft.gui.leftHeight;
            }
        } else if (rpg && (name.equals(VanillaGuiLayers.ARMOR_LEVEL) || name.equals(VanillaGuiLayers.FOOD_LEVEL) || name.equals(VanillaGuiLayers.AIR_LEVEL))) {
            event.setCanceled(true);
        } else if (name.equals(VanillaGuiLayers.PLAYER_HEALTH) && player.getMaxHealth() > 20.5f && minecraft.gameMode != null
                && minecraft.gameMode.canHurtPlayer()) {
            event.setCanceled(true);
            hearts(event.getGuiGraphics(), minecraft, player);
        }
    }

    public static void onRenderLayerPost(RenderGuiLayerEvent.Post event) {
        if (overlayLifted && event.getName().equals(VanillaGuiLayers.OVERLAY_MESSAGE)) {
            overlayLifted = false;
            event.getGuiGraphics().pose().popPose();
        }
        if (titleShrunk && event.getName().equals(VanillaGuiLayers.TITLE)) {
            titleShrunk = false;
            event.getGuiGraphics().pose().popPose();
        }
        if (bossMoved && event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            bossMoved = false;
            event.getGuiGraphics().pose().popPose();
        }
        if (effectsMoved && event.getName().equals(VanillaGuiLayers.EFFECTS)) {
            effectsMoved = false;
            event.getGuiGraphics().pose().popPose();
        }
    }

    private static float lift;
    private static long liftAt;

    private static String ultKey(PowerData data) {
        var power = com.starkinhon.battlegroundsmod.power.Powers.get(data.power);
        return power == null ? "" : PowerHud.shortKey(Keybinds.forSlot(power, PowerData.SLOT_ULT).getTranslatedKeyMessage().getString());
    }

    private static String ultSoul;
    private static int[] ultRamp;

    // The soul's seven shades (dark to light), cached for the current soul. Used by the ult bar.
    static int[] soulRamp(String power) {
        power = SoulColors.hud(power);
        if (!power.equals(ultSoul)) {
            ultSoul = power;
            ultRamp = CrystalInventory.rampFor(power);
        }
        return ultRamp;
    }

    private static void hearts(GuiGraphics graphics, Minecraft minecraft, Player player) {
        int x = graphics.guiWidth() / 2 - 91;
        int y = graphics.guiHeight() - minecraft.gui.leftHeight;
        float max = player.getMaxHealth();
        // Half hearts of 20, rounded up so a scratch never shows an empty row.
        int halves = Mth.ceil(Mth.clamp(player.getHealth() / max, 0, 1) * 20);
        RenderSystem.enableBlend();
        for (int i = 0; i < 10; i++) {
            int hx = x + i * 8;
            graphics.blitSprite(HEART_CONTAINER, hx, y, 9, 9);
            if (halves >= i * 2 + 2) {
                graphics.blitSprite(HEART_FULL, hx, y, 9, 9);
            } else if (halves == i * 2 + 1) {
                graphics.blitSprite(HEART_HALF, hx, y, 9, 9);
            }
        }
        Font font = minecraft.font;
        String text = Mth.ceil(player.getHealth()) + "/" + Mth.ceil(max);
        graphics.drawString(font, text, x - font.width(text) - 3, y + 1, 0xFFFF5555, true);
        minecraft.gui.leftHeight += 10;
    }
}
