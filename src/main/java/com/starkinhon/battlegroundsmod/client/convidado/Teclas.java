// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.convidado;

import com.starkinhon.battlegroundsmod.client.Keybinds;

import net.minecraft.client.KeyMapping;

// This mod's keys, for the guest mod to read instead of registering the same ones again: one Z in Controls, not two
// fighting for the same key. Each side only reads them while the player is its own.
public final class Teclas {
    private Teclas() {
    }

    // By the end of its name ("ability_1", "guard", "dash"...), or null.
    public static KeyMapping de(String nome) {
        for (KeyMapping k : Keybinds.ALL) {
            if (k.getName().equals("key.soulsbattlegrounds." + nome)) {
                return k;
            }
        }
        return null;
    }
}
