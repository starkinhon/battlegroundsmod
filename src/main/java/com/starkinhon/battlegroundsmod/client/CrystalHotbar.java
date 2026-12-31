// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.x1.LutaArte;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// The hotbar on a slanted plate with the soul's color, the picked slot standing up (x1/LutaArte; preview "Interface nova",
// approved by Stark 2026-12-31). Follows the inventory's style buttons: "Escuro" and "Claro" are the dark and light plates,
// "Minecraft" keeps vanilla's hotbar. Also left to vanilla without a soul, in spectator mode and when the attack indicator is
// set to show on the hotbar. Anything that fails turns it off and vanilla's hotbar comes back.
public final class CrystalHotbar {
    private static boolean broken;
    // how high each slot stands
    private static final float[] UP = new float[9];

    private CrystalHotbar() {
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        int style = FxConfig.inventoryStyle();
        if (broken || !event.getName().equals(VanillaGuiLayers.HOTBAR) || style == 2) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.gameMode == null || mc.gameMode.getPlayerMode() == GameType.SPECTATOR
                || mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
            return;
        }
        try {
            String soul = CrystalInventory.soulOf(player);
            if (soul.isEmpty()) {
                // No soul (Humano): Minecraft's own hotbar.
                return;
            }
            draw(event.getGuiGraphics(), player, CrystalInventory.rampFor(SoulColors.hud(soul)), style == 1,
                    event.getPartialTick().getGameTimeDeltaPartialTick(true));
            event.setCanceled(true);
        } catch (Exception e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("Soul hotbar failed, going back to the vanilla one", e);
        }
    }

    private static void draw(GuiGraphics g, Player player, int[] R, boolean light, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack offhand = player.getOffhandItem();
        int side = offhand.isEmpty() ? 0 : player.getMainArm().getOpposite() == HumanoidArm.LEFT ? -1 : 1;
        LutaArte.barraDeItens(g, R, player.getInventory().selected, side, light, UP);
        int hx = g.guiWidth() / 2 - 91;
        int y = g.guiHeight() - 21;
        // The items (with vanilla's pop when one is picked up).
        for (int i = 0; i < 10; i++) {
            ItemStack stack = i < 9 ? player.getInventory().items.get(i) : offhand;
            if (!stack.isEmpty()) {
                item(g, mc, player, stack, i < 9 ? hx + 3 + i * 20 : side < 0 ? hx - 25 : hx + 197, i < 9 ? y - Math.round(UP[i]) : y, i + 1, partialTick);
            }
        }
    }

    private static void item(GuiGraphics g, Minecraft mc, Player player, ItemStack stack, int x, int y, int seed, float partialTick) {
        float pop = stack.getPopTime() - partialTick;
        PoseStack pose = g.pose();
        if (pop > 0) {
            float f = 1 + pop / 5;
            pose.pushPose();
            pose.translate(x + 8, y + 12, 0);
            pose.scale(1 / f, (f + 1) / 2, 1);
            pose.translate(-(x + 8), -(y + 12), 0);
        }
        g.renderItem(player, stack, x, y, seed);
        if (pop > 0) {
            pose.popPose();
        }
        g.renderItemDecorations(mc.font, stack, x, y);
    }
}
