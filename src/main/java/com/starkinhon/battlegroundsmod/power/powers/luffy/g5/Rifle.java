// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

// The clock and the measures of the Giant's Dawn Thor Rifle (golpes/thor_rifle.js), the same for the server and the scene.
// Everything in the scene's frame: his feet, +z the way of the shot.
public final class Rifle {
    public static final double INI = .7, CAIU = 1.36, CAI2 = 1.76, CAI3 = 2.1, TORCE = 2.18, CALA = 2.52, SOLTA = 2.76, BATE = SOLTA + .13, FURA = BATE + .38, CHEGA = FURA + .24,
            LARGA = CHEGA + 1, FUMA = LARGA + .55, TOMBA = FUMA + .8, FIM = TOMBA + 1.4;
    // he turns with his look until the third bolt; from there on it goes straight whoever moves
    public static final double TRAVA = CAI3;
    // where the fist goes with nobody ahead, how near and far it reaches, and how far past it the bullet flies
    public static final double PADRAO = 26, PERTO = 9, LONGE = 48, LINHA = 86;
    // the hole at the end of the furrow
    public static final double BURACO = 21, FUNDO = 13;

    private Rifle() {
    }

    // how wide the furrow is on each side, z ahead of him (a = where the fist hit)
    public static double vala(double z, double a) {
        double q = z - a;
        return q < 0 ? mx(2.2, 4.6, cl((q + 13) / 13)) : mx(4.6, 10, su(q / 36));
    }

    // how far the bullet is, t seconds on the page
    public static double bala(double t, double a) {
        return mx(a + 1, a + LINHA, cl((t - FURA) / (CHEGA - FURA)));
    }
}
