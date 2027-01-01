// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.namek;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.world.NamekGenerator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The incursion in Namek: the fixed spot in front of Freeza's ship (the land of every new Namek is the same there) and the clock of
// the cutscene, shared by the server (Incursao) and the client (client/fx/nk/IncursaoScene). Coordinates are Namek's own.
public final class Ponto {
    // seconds: the order, the sky, he comes down, the face, the hand, the allies, the last shot, the end
    public static final double ORDEM = 4.2, CEU = 6.6, RACHA = 9.3, DOR = 15.0, CARA = 19.0, MAO = 22.6, SHINRA = 23.7, JUNTO = 26.6, FINAL = 31.0,
            TORRE_CAI = 32.7, FIM = 36;
    public static final int FIM_TICKS = (int) (FIM * 20), SHINRA_TICKS = (int) (SHINRA * 20);
    // where the player crouches, where Pain lands, Freeza before and after the Shinra
    public static final double HX = -58.5, HZ = 9, PX = -75.4, PZ = -3.6, FX = -71.4, FZ = -.6, JX = HX + 1.15, JZ = HZ - 2.4;
    // where Freeza stands when he turns, and how long the way out of Pain takes (seconds)
    public static final double VX = -66.4, VZ = 2.9, SAIDA = 11;
    public static final int SAIDA_TICKS = (int) (SAIDA * 20);
    // the tear in the sky
    public static final double FUX = -124, FUY = 176 + NamekGenerator.ZERO, FUZ = -64;
    // the tower of the Rain that stays: clear of the ship, which is put back after the fight
    public static final int TX = -98, TZ = -1;
    // each one of the group, from (HX, HZ)
    private static final double[][] LUGAR = {{-.2, -.75}, {2.1, -.5}, {-.1, 1.0}, {3.6, -2.5}};   // all of them in sight beside Freeza
    // around here the ground is put back
    public static final int X0 = -150, X1 = -8, Z0 = -118, Z1 = 72;
    private static final int[][] PEDRAS = {{-3, -1, 1}, {-2, -2, 1}, {-2, -1, 1}, {-3, 0, 1}, {-4, 1, 2}, {-3, 1, 1}, {-1, -3, 1}, {-1, -2, 1}, {0, -3, 2},
            {-4, 0, 1}, {-2, -3, 1}, {-3, -2, 1}, {-4, 2, 1}, {1, -3, 1}, {1, -4, 1}, {-5, 1, 1}};

    private Ponto() {
    }

    // The y a body stands at on the untouched land.
    public static double chao(double x, double z) {
        return NamekGenerator.standing((int) Math.floor(x), (int) Math.floor(z));
    }

    public static Vec3 lugar(int i) {
        double[] l = LUGAR[Math.floorMod(i, LUGAR.length)];
        double x = HX + l[0], z = HZ + l[1];
        return new Vec3(x, chao(x, z), z);
    }

    public static Vec3 pain() {
        return new Vec3(PX, chao(PX, PZ), PZ);
    }

    public static Vec3 freeza() {
        return new Vec3(JX, chao(JX, JZ), JZ);
    }

    public static Vec3 rasgo() {
        return new Vec3(FUX, FUY, FUZ);
    }

    // The low rocks the player hides behind; the Shinra takes them.
    public static List<BlockPos> pedras() {
        List<BlockPos> out = new ArrayList<>();
        int h = (int) chao(HX, HZ), x = (int) Math.floor(HX), z = (int) Math.floor(HZ);
        for (int[] p : PEDRAS) {
            for (int y = 0; y < p[2]; y++) {
                out.add(new BlockPos(x + p[0], h + y, z + p[1]));
            }
        }
        return out;
    }

    // A block of Freeza's ship: whatever is not Namek's own land, trees or water.
    public static boolean daNave(BlockState s, int y) {
        if (s.isAir() || s.is(Blocks.STRIPPED_BIRCH_LOG) || s.is(Blocks.WHITE_TERRACOTTA) || s.is(Blocks.BEDROCK)) {
            return false;
        }
        if (s.is(Blocks.WATER)) {
            return y > NamekGenerator.ZERO + 50;
        }
        return !BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().startsWith("namek");
    }

    // Every block of the ship standing now.
    public static List<BlockPos> nave(BlockGetter level) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -126; x <= -34; x++) {
            for (int z = -106; z <= -8; z++) {
                if (Math.hypot(x + 80, z + 60) > 53) {
                    continue;
                }
                for (int y = NamekGenerator.ZERO + 44; y < NamekGenerator.ZERO + 92; y++) {
                    if (daNave(level.getBlockState(p.set(x, y, z)), y)) {
                        out.add(p.immutable());
                    }
                }
            }
        }
        return out;
    }
}
