// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.x1.LutaArte;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

// The base attack selector, every power has it: Dash Attack (see combat/DashAttack), Ataque Forte (charges while G is
// held) and Ataque de barragem (lasts longer while G is held). R picks the next one (Shift + R the one before), G uses;
// using one starts combat mode. Drawn above the
// hearts and food (and the held item's name), over the hotbar: a tag for each one, the picked one open with its name (x1/LutaArte).
public final class BaseAttacks {
    // The ability slot each one uses.
    private static final int[] SLOTS = {PowerData.SLOT_DASH_ATTACK, PowerData.SLOT_STRONG, PowerData.SLOT_BARRAGE};

    private static int selected = 0;
    private static boolean heldSent = false;
    // The top of the selector, the highest thing of the bottom stack, from the last frame (MIN_VALUE when it
    // was not drawn). StatusBars lifts vanilla's action bar message above it.
    static int stackTop = Integer.MIN_VALUE;

    private BaseAttacks() {
    }

    public static void cycle(boolean back) {
        selected = Math.floorMod(selected + (back ? -1 : 1), SLOTS.length);
    }

    public static void use() {
        PacketDistributor.sendToServer(new ModPayloads.UseAbility(SLOTS[selected]));
    }

    // Tells the server when the use key goes down or up, so a held Forte charges and a held Barragem lasts longer.
    public static void holdKey(boolean down) {
        if (down != heldSent && Minecraft.getInstance().getConnection() != null) {
            heldSent = down;
            PacketDistributor.sendToServer(new ModPayloads.AttackHold(down));
        }
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        stackTop = Integer.MIN_VALUE;
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (minecraft.options.hideGui || player == null || player.isSpectator()) {
            return;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        if (!com.starkinhon.battlegroundsmod.combat.CombatMode.fighter(player)) {
            return;
        }
        Font font = minecraft.font;
        int center = graphics.guiWidth() / 2;
        // Right above whichever side of the status bars stands taller (hearts and armor on the left, food and air on the
        // right). The held item's name, which vanilla shows there, goes above this stack instead (Stark 2026-11-22).
        // leftHeight/rightHeight point at the next free row, 10 px above the last drawn one.
        int foot = graphics.guiHeight() - Math.max(minecraft.gui.leftHeight, minecraft.gui.rightHeight) + 7;
        // Sukuna's Modelo bar gets its own row between the hearts and the selector, so nothing hides behind it.
        if (ModelBarHud.showing(data)) {
            foot = ModelBarHud.placeAbove(foot) + 4;
        }
        boolean[] cooling = new boolean[SLOTS.length];
        for (int i = 0; i < SLOTS.length; i++) {
            cooling[i] = data.cooldowns[SLOTS[i]] > 0;
        }
        stackTop = LutaArte.ataques(graphics, foot, selected, cooling, data.cooldowns[SLOTS[selected]] / 20f);
        itemName(graphics, font, minecraft, center, stackTop);
    }

    // True while this stack sits over the status bars: vanilla's held item name is cancelled (StatusBars) and drawn
    // above the stack by itemName, as vanilla draws it (rarity color, italic when renamed, fading out).
    static boolean movesItemName() {
        return stackTop != Integer.MIN_VALUE;
    }

    private static void itemName(GuiGraphics graphics, Font font, Minecraft minecraft, int center, int above) {
        net.minecraft.client.gui.Gui gui = minecraft.gui;
        net.minecraft.world.item.ItemStack stack = gui.lastToolHighlight;
        if (gui.toolHighlightTimer <= 0 || stack.isEmpty()) {
            return;
        }
        net.minecraft.network.chat.MutableComponent text = Component.empty().append(stack.getHoverName()).withStyle(stack.getRarity().color());
        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            text.withStyle(net.minecraft.ChatFormatting.ITALIC);
        }
        int alpha = Math.min(255, (int) (gui.toolHighlightTimer * 256f / 10f));
        if (alpha <= 0) {
            return;
        }
        int w = font.width(text);
        int x = center - w / 2;
        int y = above - font.lineHeight - 4;
        graphics.fill(x - 2, y - 2, x + w + 2, y + font.lineHeight + 2, minecraft.options.getBackgroundColor(0));
        graphics.drawString(font, text, x, y, 0xFFFFFF | alpha << 24, true);
    }
}
