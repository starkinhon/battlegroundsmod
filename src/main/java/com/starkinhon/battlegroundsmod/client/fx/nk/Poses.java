// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

// The poses the incursions' scenes start from (NkPose): hip, right foot, left foot, right arm, left arm (yaw, pitch), lean, body, head.
final class Poses {
    static final NkPose PE = NkPose.de(0, 11.8, 0, -2.2, 0, .4, 2.2, 0, -.4, 10, -82, -10, -82, 0, 0, 4),
            VOO = NkPose.de(0, 12, 0, -1.3, .6, -1.2, 1.3, 0, .6, 16, -74, -16, -74, 1, 0, 14),
            MAO_ = NkPose.de(0, 11.5, 0, -2.8, 0, 1.6, 2.8, 0, -1.8, -20, 4, -14, -78, 3, -10, 0).com(0, 0, 1.08),
            ESC = NkPose.de(0, 7.4, -1, -3.2, .2, -7.6, 3.2, 0, 4.4, 22, -48, -26, -40, 17, 0, -6),
            ESPIA = NkPose.de(0, 9.6, -1, -3.2, .2, -7.6, 3.2, 0, 4.4, 22, -48, -26, -40, 6, 0, -6),
            COBRE = NkPose.de(0, 8.2, -1.6, -3.6, 0, -6.4, 3.4, 0, 3.8, -26, 18, 26, 14, 20, 0, 18),
            LUTA = NkPose.de(0, 10.6, 0, -3.8, 0, -3.6, 3.4, 0, 3.4, -6, -8, 10, -28, 9, 14, -6).com(.8, .6, 1),
            JOGA = NkPose.de(0, 12, 0, -3, 4, 5, 3, 2, 6.5, 30, 40, -30, 46, 22, 0, 10),
            DESLIZA = NkPose.de(0, 7.6, -.6, -4.4, 0, -5.6, 4.2, 0, 4.4, 34, -70, -60, -10, 30, 0, -20),
            IMPERA = NkPose.de(0, 11.6, 0, -2.6, 0, .8, 2.6, 0, -.8, 32, -62, -32, -62, 2, 0, -2);
    // arms folded; a hand in the pocket; pointing a finger; the sword before the face, and down by his side
    static final NkPose CRUZA = NkPose.de(0, 11.8, 0, -2.3, 0, .5, 2.3, 0, -.3, -62, -24, 58, -30, 0, 0, 4).com(.9, .9, .9),
            CALMO = NkPose.de(0, 11.7, 0, -2.1, 0, 1, 2.1, 0, -.6, 14, -80, -12, -80, -1, 6, 2),
            APONTA = NkPose.de(0, 11.5, 0, -2.6, 0, 1.4, 2.6, 0, -1.4, -4, 2, -18, -76, 2, -8, 2).com(.5, 0, 1.05),
            ESPADA = NkPose.de(0, 11.6, 0, -2.5, 0, 1, 2.5, 0, -1, -34, 2, -14, -78, 0, -6, 0).com(.5, 0, 1),
            COSTAS = NkPose.de(0, 10.9, 0, -3.4, 0, -2, 3.4, 0, 2, -16, -16, 16, -22, 5, 0, 2).com(.6, .6, 1);

    // one hand out, open, holding something back; touching with the whole hand
    static final NkPose SEGURA = NkPose.de(0, 11.4, 0, -2.9, 0, 2.2, 2.9, 0, -2.4, -2, 4, -14, -78, 3, -12, 0).com(.15, 0, 1.06),
            TOCA = NkPose.de(0, 11.3, 0, -2.6, 0, 2.6, 2.6, 0, -2, 4, -12, -12, -76, 8, -14, 10).com(.1, 0, 1.06);

    // hung by the wrists: arms open and up
    static final NkPose CRUCIFICA = NkPose.de(0, 11.6, -.6, -1.6, .6, -.6, 1.6, .2, -.9, 86, 22, -86, 22, 9, 0, 16);

    // both hands joined before the chest, a seal
    static final NkPose SELO = NkPose.de(0, 11.3, 0, -2.7, 0, 1.2, 2.7, 0, -1.2, -38, -14, 38, -14, 4, 0, 6).com(.75, .75, 1);

    // Walking: f goes round once every two steps.
    static NkPose anda(double f, double passo) {
        double s = Math.sin(f * 6.2832), c = Math.cos(f * 6.2832);
        return NkPose.de(0, 11.5 + .25 * Math.abs(c), 0, -2, Math.max(0, c) * 1.5, passo * s, 2, Math.max(0, -c) * 1.5, -passo * s, 8, -80 - 9 * s, -8, -80 + 9 * s, 4, -5 * s, 2);
    }

    private Poses() {
    }
}
