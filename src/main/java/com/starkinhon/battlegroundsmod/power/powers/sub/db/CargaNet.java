// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

// The other Dragon Ball charges, each with a look of its own in place of the repeated aura (KI_AURA), as Stark approved
// them on the previews (2026-11-29, forja/cargas-db: "todos 1 milhao por cento aprovados"). SubNet kinds in their own
// range 700-719 (faixas memory), drawn by client/fx/CargaFx. Every one is a stream whose id is the caster's entity id:
// the client finds the body there (the bolts run over it, the outline and the tint go on it).
public final class CargaNet {
    public static final int FIRST = 700;
    // Piccolo's Makankosappo: pos = the fingertips at the forehead, a = the charge (0..1), c = 0 charging, 1 fired (pos =
    // the fingertip it leaves from, dir = to where it stops), 2 lost (a hit broke it).
    public static final int PICCOLO = 700;
    // Master Roshi's Max Power: c = 0 swollen, 1 the Kamehameha Max fired (the steam swept back), 2 over.
    public static final int KAME_MAX = 701;
    // The Saibaman's grab: a = how swollen (0..1), b = the beat's strength (1 at each beat), c = 2 over.
    public static final int SAIBAMAN = 702;
    // Freeza's Supernova: pos = the sun, a = its radius, c = 0 held up, 1 thrown (it flies on), 2 over.
    public static final int SUPERNOVA = 703;
    // Vegeta's Galick Gun: pos = the hands, dir = the aim, a = the charge, c = 0 charging, 1 fired, 2 lost.
    public static final int GALICK = 704;
    // Vegeta's Big Bang Attack: pos = the ball, a = the charge, c = 0 charging, 1 fired (pos = where it leaves), 2 lost.
    public static final int BIG_BANG = 705;
    // Vegeta's Final Flash: pos = the hands, dir = the aim, a = the charge, b = the last stretch (0..1), c = 0 charging,
    // 1 fired (dir = to the beam's end), 2 lost.
    public static final int FINAL_FLASH = 706;
    // Vegeta's Explosão Final: pos = his middle, a = the charge, c = 0 charging, 1 exploded, 2 lost.
    public static final int FINAL_EXPLOSION = 707;
    public static final int LAST = 719;

    private CargaNet() {
    }
}
