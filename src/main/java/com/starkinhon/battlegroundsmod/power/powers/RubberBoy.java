// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers;

import java.util.Arrays;
import java.util.List;

import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyMoves;

// Garoto Borracha (Luffy), the approved page (forja/luffy-gears), Stark 2026-11-11. Players: since 2026-11-26 the Gear is
// on the H key (H up, Shift+H down) and every key goes off in the Gear that is on (Luffy.gearKey). The Joy Boy boss: holding a key climbs the Gears (toque,
// G2, G3, G4) and letting go fires that key in the Gear reached: Z Pistol / Jet Pistol / Gigant Pistol / Kong Gun,
// X Gatling / Jet Gatling / Elephant Gatling / Kong Organ, C Bazooka / Jet Bazooka / Grizzly Magnum / Leo Bazooka,
// V Rifle / Jet Mergulho / Fusen / King Kong Gun. B with the Tambores da Libertacao full: total Gear 5 for 2 minutes
// (LuffyG5: moves of its own, three of them with Shift, and the Kaminari on V), then hunger and no stamina. See Luffy and LuffyMoves.
public final class RubberBoy {
    private RubberBoy() {
    }

    public static Power create() {
        return new Power(Luffy.ID, 0xC0392B, 1.15f, List.of(
                new Ability(80, 0, LuffyMoves::z), // the tap; a held Pistol recharges by its Gear (LuffyMoves.PISTOL_CD)
                new Ability(160, 0, LuffyMoves::x),
                new Ability(160, 0, LuffyMoves::c),
                new Ability(600, 0, LuffyMoves::v),
                new Ability(20, 0, LuffyMoves::b)),
                // only inside the Gear 5 (Luffy.shift)
                Arrays.asList(new Ability(520, 0, LuffyG5::sz), new Ability(560, 0, LuffyG5::sx), new Ability(440, 0, LuffyG5::sc),
                        // the Giant's last blow (out of him Shift+V is plain V: Luffy.key)
                        new Ability(600, 0, LuffyG5::sv)));
    }
}
