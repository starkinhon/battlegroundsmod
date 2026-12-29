// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

// The clock and the ways of the Giant's Nawatobi (golpes/nawatobi.js), the same for the server and the scene. Everything in
// the scene's frame: his feet at the start, +z ahead.
public final class Corda {
    public static final int N = 4;
    public static final double INI = .7, JOGA = INI + .38, SALTA = JOGA + .16, PEGA = JOGA + .5, ESTICA = PEGA + .3, GIRA = PEGA + .52, VOLTA = .36, SOLTA = GIRA + VOLTA * N,
            DESCE = SOLTA + .22, CAI = DESCE + .2, LARGA = CAI + .4, FIM = CAI + 2.5;
    // how high they go, and how much room over them that takes; how long the target stays flat in the hole
    public static final double ALTO = 19, TETO = ALTO + 14, CHATO = 1.25;
    // on a miss: when he has his arm back
    public static final double ERROU = JOGA + .45;

    // how much of the height there is room for
    public final double k;
    // where the target stood when he slapped them up, and how deep they end up
    public final V3 alvo;
    public double fundo = 3;

    public Corda(double k, V3 alvo) {
        this.k = k;
        this.alvo = alvo;
    }

    // his jump over the rope number i
    public static double passo(int i) {
        return GIRA + VOLTA * (i + .5);
    }

    // his feet, without the small jumps
    public double pula(double t) {
        double y = ALTO * k * eo((t - SALTA) / (GIRA - SALTA), 2.3);
        if (t > GIRA) {
            y += .5 * Math.sin((t - GIRA) * 6) * su((t - GIRA) / .3) * (1 - su((t - SOLTA) / .1));
        }
        y += 4 * k * su((t - SOLTA) / (DESCE - SOLTA));
        return y * (1 - ei((t - DESCE) / (CAI - DESCE), 1.7));
    }

    // where he grabs them
    public V3 noAr() {
        return v(0, pula(PEGA) + 9.6, 5.5);
    }

    // the target's feet, for the game: up, in the middle of the turning rope, and down in the hole
    public V3 onde(double t) {
        if (t < JOGA) {
            return alvo.clone();
        }
        if (t < PEGA) {
            double u = cl((t - JOGA) / (PEGA - JOGA));
            V3 n = noAr();
            return v(mx(alvo.x, n.x, su(u)), mx(alvo.y, n.y - 1.4, eo(u, 2)), mx(alvo.z, n.z, su(u)));
        }
        V3 n = noAr().add(0, -1.4, 0).lerp(v(0, pula(t) + 4.6, 3), su((t - PEGA) / (GIRA - PEGA)));
        return n.lerp(alvo.clone().add(0, t > CAI + .1 ? -fundo : 0, 0), t < DESCE ? 0 : ei((t - DESCE) / (CAI - DESCE), 1.7));
    }
}
