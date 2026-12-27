// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import net.minecraft.client.gui.GuiGraphics;

// Every fill and drawString of GuiGraphics goes to the graphics card on its own. The skill column and the hotbar are made of
// hundreds of little fills, and that was a quarter of each frame (Stark 2026-12-27). Inside run() they go together, in the same
// order. Only fills and texts in there: a blit is drawn at once and would come out under the fills before it.
public final class GuiBatch {
    private static boolean open;

    private GuiBatch() {
    }

    @SuppressWarnings("deprecation")
    public static void run(GuiGraphics g, Runnable draw) {
        if (open) {
            draw.run();
            return;
        }
        RuntimeException[] failed = {null};
        open = true;
        try {
            // (an exception must not leave GuiGraphics holding everything back)
            g.drawManaged(() -> {
                try {
                    draw.run();
                } catch (RuntimeException e) {
                    failed[0] = e;
                }
            });
        } finally {
            open = false;
        }
        if (failed[0] != null) {
            throw failed[0];
        }
    }
}
