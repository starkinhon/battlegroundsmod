// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.network.ModPayloads.LutaTick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

// The fights of the remade mobs on the player's side: what the server says of each one goes to its Cena, a tick at a time.
public final class LutaCliente {
    static final Map<Integer, Cena> CENAS = new HashMap<>();
    private static ClientLevel antes;

    private LutaCliente() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tique());
    }

    public static void recebe(LutaTick p) {
        if (p.dados().length == 0) {
            Cena c = CENAS.get(p.id());
            if (c != null) {
                c.fim();
            }
            return;
        }
        Cena c = CENAS.get(p.id());
        if (c == null || c.acabou) {
            CENAS.put(p.id(), c = new Cena(p.id()));
        }
        c.fila.add(p.dados());
    }

    private static void tique() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != antes) {
            antes = mc.level;
            CENAS.values().forEach(Cena::fim);
            CENAS.clear();
        }
        if (mc.level == null || mc.isPaused() || CENAS.isEmpty()) {
            return;
        }
        for (Cena c : CENAS.values()) {
            try {
                c.tique(mc.level);
            } catch (RuntimeException e) {
                com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.error("A mob fight could not be read", e);
                c.fim();
            }
        }
        CENAS.values().removeIf(Cena::vazia);
    }

    // The effects have something to draw (FxWorld).
    public static boolean active() {
        return !CENAS.isEmpty();
    }
}
