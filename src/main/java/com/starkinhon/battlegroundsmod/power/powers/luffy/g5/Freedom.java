// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

// The clock and the ways of the Giant's Fist of Freedom (golpes/fist_of_freedom.js), the same for the server and the scene.
// Everything in the scene's frame: his feet at the start, +z ahead.
public final class Freedom {
    public static final double INI = .7, SOBE = INI + .3, DESCE = SOBE + .3, BATE = DESCE + .42, TIRA = BATE + .42, PERTO = TIRA + .5, PETE = PERTO + .75, LONGE = PETE + .9, FIM = LONGE + 1.1;
    public static final double FS = 7.6, NASCE = DESCE - .1, TRAVA = BATE - .12, SEGUE = 7.5;
    // on a miss: when the arm comes back
    public static final double ERROU = PERTO + .5;

    private Freedom() {
    }

    // the middle of the fist from the blow on: on the ground, then up to his face
    public static V3 punho(double t, V3 alvo) {
        double k = su((t - TIRA) / (PERTO - TIRA));
        return v(alvo.x, alvo.y + FS * .36, alvo.z).lerp(v(-.6, 7.9, 6.6), k).add(-3 * Math.sin(k * Math.PI), 6 * Math.sin(k * Math.PI), 0);
    }

    // the way the knuckles point
    public static V3 dir(double t) {
        double k = su((t - TIRA) / (PERTO - TIRA)), a = Math.PI * .5 * (1 - k);
        return v(.85 * k, -Math.sin(a) + .08 * k, -.5 * k - .001).norm();
    }

    // the feet of who is stuck on the knuckles
    public static V3 grudado(double t, V3 alvo) {
        double k = su((t - TIRA) / (PERTO - TIRA));
        V3 p = punho(t, alvo).mais(dir(t), mx(FS, 3.6, k) * .5);
        p.y = Math.max(alvo.y, p.y - .9);
        return p;
    }
}
