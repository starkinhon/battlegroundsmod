// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.ui;

// The rewards and items of the menus: the vanilla inventory slot with the real item, and the pixel icons of what is not an
// item (the preview's drawPowerOrb, drawKiOrb, drawWing, drawMajin, drawRare): Poder, a technique, the flight, Babidi's
// mark and "a rare item".
public final class UiIcons {
    public static final String PODER = "__poder", VOO = "__voo", MARCA = "__marca", RARO = "__rare";

    private UiIcons() {
    }

    public static boolean special(String id) {
        return id != null && id.startsWith("__");
    }
}
