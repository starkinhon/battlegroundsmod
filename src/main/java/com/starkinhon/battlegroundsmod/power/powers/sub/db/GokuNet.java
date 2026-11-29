// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

// Goku's own look, approved by Stark on the preview (2026-11-29, goku-previa: "agora sim garotao, perfeito"): the
// Kamehameha's charge as light rays and threads in place of the aura, and the Kaioken's thin liquid outline on the body.
// SubNet kinds in their own range 680-699 (faixas memory), drawn by client/fx/GokuFx. The Genki Dama's extras (motes,
// blue light, wide soft rays) come from the GENKI stream it already sends, so they have no kind of their own.
public final class GokuNet {
    public static final int FIRST = 680;
    // The Kamehameha's charge (stream, id = the ball's id): pos = the hands, dir = where it aims, a = the charge (0..1),
    // b = the color (Db.KAME or Db.RED with the Kaioken), c = 0 charging, 1 fired (the rays flare and go), 2 lost (a hit
    // broke it: no new rays, the ones out die off).
    public static final int CHARGE = 680;
    // The Kaioken's outline on id's body: a = how many ticks it stays at most (0 takes it off now).
    public static final int OUTLINE = 681;
    public static final int LAST = 699;

    private GokuNet() {
    }
}
