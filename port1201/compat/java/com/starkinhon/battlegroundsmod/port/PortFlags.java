// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.port;

// Fase 1 do port 1.20.1: só os mobs com poderes (chefes, almas divinas, vilões, varinhas). Mundo Souls (biomas do
// TerraBlender e tipo de mundo), progressão, intro e spawns naturais ficam desligados: todo mundo vira "mundo livre"
// (power/WorldOrigin), igual mapa baixado. Virar false quando o resto for portado.
public final class PortFlags {
    public static final boolean MOBS_ONLY = true;

    private PortFlags() {
    }
}
