// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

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
    // The new look of his moves (client/fx/ult/AtoGoku, forja/goku-remake): id = who, a = move + 100 * moment, pos, dir, b and c as
    // each move says. Moment 0 starts it.
    public static final int CENA = 682;
    // Moves 100 to 199 (there was no room left under 100): the same, a = move - 100 + 100 * moment. 100 to 104 Miwa, jj/MiwaNet.
    public static final int CENA2 = 683;
    public static final int KAME = 0, KAME_KAIO = 1, TELE = 2, RUSH = 3, KAIO = 4, MINI = 5;
    // Kuririn's moves go the same way (client/fx/ult/AtoKuririn, forja/kuririn-remake).
    public static final int KIENZAN = 30, GUIADO = 31, TAIYOKEN = 32, KAKUSAN = 33;
    // The SubAlma Freeza's, by the same road (client/fx/ult/AtoFreezaSub, forja/freeza-sub-remake).
    public static final int FZ_BEAM = 10, FZ_TELE = 11, FZ_DISCO = 12, FZ_NOVA = 13, FZ_PSYCHO = 14;
    // Mestre Kame's (forja/kame-remake, client/fx/ult/AtoMestre).
    public static final int SUIKEN = 20, PALMA = 21, FORCA = 22, KAME_MAX = 23, CHOQUE = 24, MAFUBA = 25;
    // Piccolo's go the same way (client/fx/ult/AtoPiccolo, forja/piccolo-remake).
    public static final int MASENKO = 40, BRACO = 41, HELLZONE = 42, MAKANKO = 43;
    // (50 to 55 Vegeta, VegetaNet; 60 to 68 Naruto, nr/NarutoNet; 70 to 74 Sasuke, nr/SasukeNet; 44 to 49 and 56 Itadori, jj/ItadoriNet; 15 to 19 Choso, jj/ChosoNet; 34 to 39 Nanami, jj/NanamiNet; 120 to 125 Inumaki, jj/InumakiNet.)
    // Kakashi's, 80 to 89, are in sub/nr/KakashiNet (client/fx/ult/AtoKakashi, forja/kakashi-remake).
    // The moment that says the move was cut short.
    public static final int CORTOU = 9;
    // What goes in the id of the effects the new look takes the place of (as FzNet.SELO): with it off they are drawn as before.
    public static final int SELO = -7682;
    public static final int LAST = 699;

    private GokuNet() {
    }

    // Everything sent inside carries the mark.
    public static void velho(Runnable manda) {
        SubNet.selo = SELO;
        try {
            manda.run();
        } finally {
            SubNet.selo = 0;
        }
    }

    public static void cena(ServerLevel level, LivingEntity dono, int golpe, int momento, Vec3 pos, Vec3 dir, float b, float c) {
        SubNet.send(level, golpe < 100 ? CENA : CENA2, dono.getId(), pos, dir, golpe % 100 + 100 * momento, b, c);
    }
}
