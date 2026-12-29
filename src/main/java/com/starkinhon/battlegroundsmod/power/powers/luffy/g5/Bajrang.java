// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

// The clock and the ways of the Giant's Bajrang Gun (golpes/bajrang_gun.js), the same for the server and the scene.
// Everything in the scene's frame: his feet at the start, +z where the fist comes down.
public final class Bajrang {
    public static final double INI = .7, SOBE = INI + .4, ENCHE = SOBE + .5, DESCE = ENCHE + 1.55, BATE = DESCE + .85, MURCHA = BATE + 1.05, VOLTA = MURCHA + .8, PEQ = VOLTA + .15, CAI = PEQ + .75,
            FIM = CAI + 1.5;
    // the fist, how deep it goes, how high he hangs, and how near and far of him it can come down
    public static final double FS = 66, FUNDO = 13, ALTO = 62, PADRAO = 52, PERTO = 34, LONGE = 78;
    // half of the print, to the sides and ahead
    public static final double LARGO = 31, COMPRIDO = 27.5;

    private Bajrang() {
    }

    // Where he is: up, hangs there running in the air, dives behind the fist, and at the end falls empty. k = how much of the
    // height there is room for.
    public static V3 voo(double t, double k) {
        if (t < SOBE) {
            return v(0, 0, 0);
        }
        V3 p = v(0, ALTO * k, -8).vezes(eo((t - SOBE) / (ENCHE - SOBE + .1), 2.4));
        p.y += 1.3 * Math.sin((t - ENCHE) * 5) * su((t - ENCHE) / .4) * (1 - su((t - DESCE) / .2));
        if (t > DESCE) {
            double r = su((t - DESCE) / .3), q = Math.pow(cl((t - DESCE - .15) / (BATE - DESCE - .15)), 1.7);
            p.y += (9 * r - 16 * q) * k;
            p.z += -4 * r + 20 * q;
        }
        if (t > MURCHA) {
            double q = cl((t - VOLTA) / (CAI - VOLTA));
            p.lerp(v(0, 58 * k, 2), su((t - MURCHA) / (VOLTA - MURCHA)));
            p.y *= 1 - q * q;
            p.z = mx(p.z, 0, su(q));
        }
        return p;
    }

    // How deep the print of the fist is at x to the side and q ahead of its middle: NaN outside, below 0 the broken rim that
    // stands up. n = the unevenness of that spot (0..1), h = its own chance.
    public static double marca(double x, double q, double n, double h, double fundo) {
        double r = 6 * (n - .5), ax = Math.abs(x) - LARGO + r, az = Math.abs(q) - COMPRIDO + r, d = ax > -5 && az > -5 ? Math.hypot(ax + 5, az + 5) - 5 : Math.max(ax, az);
        if (d > 2.5) {
            return Double.NaN;
        }
        if (Math.hypot(x, q - 1) < 5.5) {
            return fundo - 2;
        }
        if (d > 0) {
            return -(2.4 - d + h);
        }
        // the gaps between the fingers and the fold across them
        double vao = Math.min(Math.abs(x), Math.abs(Math.abs(x) - 15.8)), fr = Math.exp(-vao * vao / 3.2), dob = Math.exp(-Math.pow(q + 6, 2) / 5);
        return Math.max(1, Math.min(fundo, 2 - d * 2.6) - (4.5 * fr + 2 * dob) * cl(-d / 6) + h * .8);
    }
}
