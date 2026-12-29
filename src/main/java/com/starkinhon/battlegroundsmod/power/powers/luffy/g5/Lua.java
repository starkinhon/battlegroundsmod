// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;

import java.util.function.IntBinaryOperator;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The moon scene of the Joy Boy boss (golpes/lua.js): its clock and its places, the same for the server and the clients.
// Seconds are the page's, and it starts at INI, the blow that beats him. The moon is behind him for whoever it is for.
public final class Lua {
    public static final double INI = .95, LUA0 = 8.4, LUA1 = 11.2, PULA = 18.15, MERGE = 21.75, LENTO = .72,
            // the Giant's own clock of the way down, and when it lands in this one
            SPISA = Subida.PISA, PISA = MERGE + (SPISA - Subida.SAI) / LENTO;
    // ticks from the start: the view goes up; he is gone from where he lay; he went by; he dives; the foot lands; he walks
    public static final int SOBE = tick(8.9), SUMIU = tick(LUA1) + 1, PASSOU = tick(18), MERG = tick(MERGE), PISOU = tick(PISA), ANDA = PISOU + Subida.ANDA - Subida.PISOU;
    public static final int[] TUM = {tick(7.4), tick(9.4), tick(11.4), tick(13.4), tick(15.4), tick(17.4)};
    // from the scene's start to who it is for, their eyes, and how high the moon is
    public static final double LONGE = 13, OLHO = 1.62, ELEV = Math.toRadians(40);
    // the lowest thing of the scene that has to clear the hills
    private static final double BEIRA = Math.tan(Math.toRadians(27));

    private Lua() {
    }

    private static int tick(double t) {
        return (int) Math.round((t - INI) * 20);
    }

    // where the moon is, for the way he is facing
    public static Vec3 lua(Vec3 rumo) {
        return new Vec3(-rumo.x * Math.cos(ELEV), Math.sin(ELEV), -rumo.z * Math.cos(ELEV));
    }

    // How far down (0 to 1) the foot is, a number of ticks after the start.
    public static double anda(double ticks) {
        return cl((ticks / 20 + INI - MERGE) / (PISA - MERGE));
    }

    // From where the moon shows with nothing in the way: the eyes themselves, or straight over them as high as it takes.
    // chao = the top of the ground at a place (the least int when nobody knows).
    public static Vec3 mirante(Vec3 olho, Vec3 rumo, IntBinaryOperator chao) {
        double y = olho.y;
        for (int d = 0; d <= 150; d += d < 24 ? 2 : 5) {
            for (int l = -1; l <= 1; l++) {
                double lado = l * d * .30;
                int h = chao.applyAsInt(Mth.floor(olho.x - rumo.x * d + rumo.z * lado), Mth.floor(olho.z - rumo.z * d - rumo.x * lado));
                if (h != Integer.MIN_VALUE) {
                    y = Math.max(y, h + .7 - d * BEIRA);
                }
            }
        }
        return new Vec3(olho.x, Math.min(y, olho.y + 200), olho.z);
    }

    // The way of the foot, from the moon to under whoever it is for: fixed in the world once he dives.
    public static final class Mergulho {
        public final Vec3 de, meio, ate;

        public Mergulho(Vec3 olho, Vec3 rumo, Vec3 alvo, double solo) {
            // (up in the moon's own frame, a little to the left and under its middle)
            double raio = 150 * Math.tan(Math.toRadians(11.5));
            Vec3 lua = lua(rumo), cima = new Vec3(rumo.x * Math.sin(ELEV), Math.cos(ELEV), rumo.z * Math.sin(ELEV)), lado = new Vec3(rumo.z, 0, -rumo.x);
            de = olho.add(lua.scale(118)).add(cima.scale(-.36 * raio)).add(lado.scale(-.40 * raio));
            ate = new Vec3(alvo.x, solo, alvo.z);
            // it passes over the ground there is above them, and comes down steep
            meio = alvo.add(rumo.scale(-47)).add(lado.scale(-7)).add(0, 60 + Math.max(0, olho.y - OLHO - alvo.y) * 1.6, 0);
        }

        public Vec3 pe(double anda) {
            double q = Math.pow(cl(anda), 1.45);
            return de.scale((1 - q) * (1 - q)).add(meio.scale(2 * q * (1 - q))).add(ate.scale(q * q));
        }
    }
}
