package com.starkinhon.battlegroundsmod.port;

import net.minecraft.client.gui.GuiGraphics;

// Port 1.20.1: LayeredDraw da 1.21 (só a interface da camada).
public final class LayeredDraw {
    private LayeredDraw() {
    }

    @FunctionalInterface
    public interface Layer {
        void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker);
    }
}
