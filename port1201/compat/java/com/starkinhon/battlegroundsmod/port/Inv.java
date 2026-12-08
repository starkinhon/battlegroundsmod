package com.starkinhon.battlegroundsmod.port;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

// Port 1.20.1: renderEntityInInventoryFollowsMouse da 1.21 recebe a caixa; o do 1.20.1 recebe o pé (centro embaixo)
// e o mouse relativo ao olho (como a tela de inventário de cada versão chama).
public final class Inv {
    private Inv() {
    }

    public static void followsMouse(GuiGraphics g, int x1, int y1, int x2, int y2, int scale, float yOffset, float mouseX, float mouseY,
            LivingEntity entity) {
        int cx = (x1 + x2) / 2;
        int cy = y2 - 3;
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx, cy, scale, cx - mouseX, cy - 50 - mouseY, entity);
    }
}
