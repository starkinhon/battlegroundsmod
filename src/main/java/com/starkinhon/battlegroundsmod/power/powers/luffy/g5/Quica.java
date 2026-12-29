// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

// The way he goes after the Okaeshi gives the blow back (golpes/okaeshi.js): off one wall, off another, sitting on whoever
// did it, and down in front of them. The same sum for the server and the scene. Times in ticks since the blow came back.
public final class Quica {
    public static final double Q1 = 5.4, Q2 = 10.8, SENTA = 15.8, LARGA = 19, CHAO = 29;

    public final V3 de, a, b, alvo, fica;

    // de = where he is, a and b = where he bounces, alvo = the feet of who he sits on, fica = where he lands
    public Quica(V3 de, V3 a, V3 b, V3 alvo, V3 fica) {
        this.de = de.clone();
        this.a = a.clone();
        this.b = b.clone();
        this.alvo = alvo.clone();
        this.fica = fica.clone();
    }

    private static V3 arco(V3 a, V3 b, double k, double h) {
        return a.clone().lerp(b, k).add(0, 4 * h * k * (1 - k), 0);
    }

    // his feet
    public V3 em(double q) {
        V3 em = alvo.clone().add(0, .95, 0);
        if (q <= 0) {
            return de.clone();
        }
        if (q < Q1) {
            return arco(de, a, q / Q1, .9);
        }
        if (q < Q2) {
            return arco(a, b, cl((q - Q1 - .8) / (Q2 - Q1 - .8)), .8);
        }
        if (q < SENTA) {
            return arco(b, em, ei(cl((q - Q2 - .8) / (SENTA - Q2 - .8)), 1.3), 1.6);
        }
        if (q < LARGA) {
            return em.y(alvo.y + mx(.95, .02, su(q - SENTA)) + .1 * Math.sin((q - SENTA) * 3));
        }
        return q < CHAO ? arco(alvo.clone().add(0, .5, 0), fica, (q - LARGA) / (CHAO - LARGA), 2.1) : fica.clone();
    }

    // nothing solid in the way of any of it
    public boolean livre(Caminho c) {
        for (double q = .6; q < CHAO; q += .4) {
            V3 p = em(q);
            // (where he touches a wall he is right against it)
            if (Math.abs(q - Q1) > .7 && Math.abs(q - Q2) > .7 && (q < SENTA - .5 || q > LARGA + .6) && c.duro(p.x, p.y + .7, p.z)) {
                return false;
            }
        }
        return true;
    }
}
