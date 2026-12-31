// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

// The page's small sums (g5.js), used by the server's paths and by the scene.
public final class G5Conta {

    private G5Conta() {
    }

    public static double cl(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    public static double cl(double x) {
        return cl(x, 0, 1);
    }

    public static double mx(double a, double b, double u) {
        return a + (b - a) * u;
    }

    public static double su(double x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    public static double eo(double k, double p) {
        return 1 - Math.pow(1 - cl(k), p);
    }

    public static double eo(double k) {
        return eo(k, 3);
    }

    public static double ei(double k, double p) {
        return Math.pow(cl(k), p);
    }

    public static double ei(double k) {
        return ei(k, 2);
    }

    // comes back past the point, like elastic
    public static double elas(double k, double f) {
        return k <= 0 ? 0 : k >= 1 ? 1 : 1 - Math.exp(-5.5 * k) * Math.cos(k * f * 6.283);
    }
}
