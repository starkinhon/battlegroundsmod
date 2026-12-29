// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

// Who the Star Gun hits (golpes/star_gun.js): up until they are a dot, a twinkle, and head first into the ground. The same
// sum for the server, that carries them, and the scene. Times in ticks since the key.
public final class Estrela {
    public static final double BATE = 14.4, LARGA = 17, BRILHA = 34, VOLTA = 38.4, FINCA = 46.8, SAI = 61.8;

    public final V3 de, ceu, queda;
    private final V3 frente;

    // de = where they were hit, queda = the ground they come down on, alto = how high
    public Estrela(V3 de, V3 queda, V3 frente, double alto) {
        this.de = de.clone();
        this.queda = queda.clone();
        this.frente = frente.clone();
        ceu = de.clone().mais(frente, 28.6 * alto / 27).mais(new V3(frente.z, 0, -frente.x), 2.5).add(0, alto, 0);
    }

    // their feet (in the ground they stand on it: how deep the head goes is the scene's)
    public V3 onde(double tk) {
        if (tk < LARGA) {
            return de.clone().add(0, .25 * su((tk - BATE) / 1), 0);
        }
        if (tk < BRILHA) {
            return de.clone().lerp(ceu, eo((tk - LARGA) / (BRILHA - LARGA), 1.5));
        }
        // out of sight they come over to where they fall
        double k = cl((tk - VOLTA) / (FINCA - VOLTA));
        V3 alto = queda.clone().mais(frente, 5).add(0, Math.max(6, ceu.y - queda.y), 0);
        if (tk < VOLTA) {
            return ceu.clone().lerp(alto, su((tk - BRILHA) / (VOLTA - BRILHA)));
        }
        return queda.clone().mais(frente, 5 * (1 - k)).y(mx(alto.y, queda.y, Math.pow(k, 1.2)));
    }
}
