// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.uchiha;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// The pieces a meteor breaks into when it lands. The throw comes from the spot itself, so the server (which hurts who they
// hit, Meteoro.pieces) and every client (which draws them, client/fx/ult/AtoMeteoro) get the same ones with nothing sent.
public final class MeteoroPedacos {
    public static final int QUANTOS = 13;
    // half of gravity, in blocks per second squared
    private static final double CAI = 9.5;
    // Seconds one may fly before it is given up.
    public static final double VOO = 6;

    // de: where it leaves the ground; vai: blocks per second; eixo and gira: how it tumbles; vira: how it starts, in radians.
    public record Pedaco(Vec3 de, Vec3 vai, double raio, Vec3 eixo, double vira, double gira) {
        // Where its middle is q seconds after the hit.
        public Vec3 em(double q) {
            return de.add(vai.x * q, vai.y * q - CAI * q * q, vai.z * q);
        }

        public boolean desce(double q) {
            return vai.y - 2 * CAI * q < 0;
        }
    }

    private MeteoroPedacos() {
    }

    // chao: where the meteor of radius raio hit the ground.
    public static List<Pedaco> de(Vec3 chao, double raio) {
        Random r = new Random(Math.round(chao.x * 16) * 341873128712L + Math.round(chao.z * 16) * 132897987541L + Math.round(raio * 10));
        List<Pedaco> l = new ArrayList<>();
        for (int i = 0; i < QUANTOS; i++) {
            double a = i * 2.39996 + r.nextDouble() * .7, k = r.nextDouble();
            double pr = raio * (.13 + .22 * k * k + (i < 3 ? .12 : 0));
            Vec3 vai = new Vec3(Math.cos(a) * (11 + 17 * r.nextDouble()), 17 + 20 * r.nextDouble() - pr * 1.2, Math.sin(a) * (11 + 17 * r.nextDouble()));
            Vec3 eixo = new Vec3(r.nextDouble() - .5, r.nextDouble() - .5, r.nextDouble() - .5).normalize();
            l.add(new Pedaco(chao.add(Math.cos(a) * raio * .5, 1, Math.sin(a) * raio * .5), vai, pr, eixo, r.nextDouble() * 6, (2 + 4 * r.nextDouble()) * (r.nextBoolean() ? 1 : -1)));
        }
        return l;
    }

    // Is there ground under a piece whose middle is here? (It sinks in a third of itself.)
    public static boolean chao(Level level, Vec3 p, double raio) {
        BlockPos b = BlockPos.containing(p.x, p.y - raio * .35, p.z);
        return level.isLoaded(b) && !level.getBlockState(b).getCollisionShape(level, b).isEmpty();
    }
}
