// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import net.minecraft.util.Mth;

// The clock of Sukuna's open Domain (ShrineOpen), shared by the server and the drawing: the times of the preview Stark
// approved (forja/sukuna-aberta-v2, golpes/aberta.js, 2026-12-29), in seconds of the scene. Up to the red city the scene
// runs slower than the screen (PACE: how many seconds on screen one second of the scene takes), then one to one.
public final class ShrineOpenTimes {
    public static final double INI = 0.5, PRETO = 1.55, MAOS = 2.45, PILAR = 3.45, POCA = 4.1, AFUNDA = 4.98, DD = 2.15, INCHA = 5.75,
            BUM = POCA + DD + 0.3, QUEDA = BUM + 0.74, CAVE = 6.55 + DD, DENTRO = 8.4 + DD, ESPERA = 9.7 + DD, CORTE = ESPERA + 0.75,
            DESL = CORTE + 0.6, DP = 2.9, CHUVA = CORTE + 2.3, PULO = 12.1 + DD + DP, COME = 11.6 + DD + DP, BRANCO = 17.4 + DD + DP,
            VAZIO = PULO + 30.7, FIM = VAZIO + 3.6;
    // His jump out of the mouth to the ground, and where he lands ahead of where he opened it.
    public static final double SALTO = 0.72, POUSO = 17.5;
    public static final double RADIUS = 200;

    private static final double[][] PACE = {{0, 1.2}, {.5, 1.4}, {1.1, 1.85}, {1.9, 1.8}, {3.2, 1.65}, {3.5, 2.1}, {3.66, 3.9}, {3.98, 3.9},
            {4.12, 1.9}, {4.25, 1.35}, {4.8, 1.4}, {5, 1.95}, {5.7, 1.75}, {6.1, 1.8}, {BUM - .12, 2.0}, {BUM, 1.0}, {BUM + .24, 1.05},
            {BUM + .42, 2.0}, {QUEDA, 1.25}, {QUEDA + .5, 1.65}, {8.9, 1.55}, {10, 1.4}, {DENTRO, 1}};
    private static final int STEPS = 400;
    private static final double[] SCREEN = new double[STEPS + 1];

    static {
        for (int i = 0, k = 0; i < STEPS; i++) {
            double x = (i + .5) / STEPS * DENTRO;
            while (k < PACE.length - 2 && x > PACE[k + 1][0]) {
                k++;
            }
            double u = Mth.clamp((x - PACE[k][0]) / (PACE[k + 1][0] - PACE[k][0]), 0, 1);
            u = u * u * (3 - 2 * u);
            SCREEN[i + 1] = SCREEN[i] + (PACE[k][1] + (PACE[k + 1][1] - PACE[k][1]) * u) * DENTRO / STEPS;
        }
    }

    private ShrineOpenTimes() {
    }

    // Seconds on screen of a moment of the scene, and back.
    public static double screen(double scene) {
        if (scene >= DENTRO) {
            return SCREEN[STEPS] + scene - DENTRO;
        }
        double x = Math.max(0, scene) / DENTRO * STEPS;
        int i = (int) x;
        return SCREEN[i] + (SCREEN[i + 1] - SCREEN[i]) * (x - i);
    }

    public static double scene(double screen) {
        if (screen >= SCREEN[STEPS]) {
            return DENTRO + screen - SCREEN[STEPS];
        }
        if (screen <= 0) {
            return 0;
        }
        int a = 0, b = STEPS;
        while (b - a > 1) {
            int m = (a + b) >> 1;
            if (SCREEN[m] <= screen) {
                a = m;
            } else {
                b = m;
            }
        }
        return (a + (screen - SCREEN[a]) / (SCREEN[b] - SCREEN[a])) / STEPS * DENTRO;
    }

    // Ticks from the press to a moment of the scene (the key is pressed at INI), and the moment at age ticks.
    public static int tick(double scene) {
        return (int) Math.round((screen(scene) - screen(INI)) * 20);
    }

    public static double at(double age) {
        return scene(screen(INI) + age / 20);
    }

    // How far from the middle the cuts have eaten everything at that moment of the scene.
    public static double front(double scene) {
        return scene < COME ? 0 : scene < BRANCO ? 4 + (RADIUS + 38) * Math.pow((scene - COME) / (BRANCO - COME), 1.25) : 999;
    }
}
