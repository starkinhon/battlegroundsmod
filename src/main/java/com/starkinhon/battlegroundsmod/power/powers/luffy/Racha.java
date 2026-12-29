// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.ArrayDeque;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// What the Dawn Rocket opens on its way: a house splits in two from top to bottom, a hill only gets a round hole. What is
// left hanging in the air falls (golpes/dawn_rocket.js racha).
final class Racha {
    // half as wide as the split is at his feet, and the round hole
    private static final double LARGO = 2.5, FURO = 2.9;
    // something taller than this over his feet is bored, not split
    private static final int ALTO = 13;
    // the most that is looked at for hanging pieces
    private static final int MAX = 90000;

    private final ServerLevel level;
    private int x0 = Integer.MAX_VALUE, y0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, y1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;

    Racha(ServerLevel level) {
        this.level = level;
    }

    private static double sorte(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
    }

    // He goes from a to b; falta = how far the target still is (it narrows, or their own ground would go with it).
    void passa(V3 a, V3 b, V3 d, double falta) {
        Vec3 dir = SubCommon.flat(d.mc());
        double n = Math.hypot(b.x - a.x, b.z - a.z) + 1.4, r = LARGO + ALTO * .24 + 1.5;
        int base = Mth.floor(b.y - .95);
        boolean perto = falta < 4.5, casa = !perto && aberto(b, base);
        int topo = perto ? base + 2 : casa ? base + ALTO : Mth.floor(b.y + FURO);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(Math.min(a.x, b.x) - r); x <= Math.max(a.x, b.x) + r; x++) {
            for (int z = Mth.floor(Math.min(a.z, b.z) - r); z <= Math.max(a.z, b.z) + r; z++) {
                double px = x + .5 - a.x, pz = z + .5 - a.z, s = px * dir.x + pz * dir.z, l = Math.abs(px * dir.z - pz * dir.x);
                if (s < -.6 || s > n || l > r || !level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                for (int y = base; y <= topo; y++) {
                    double f = sorte(x, y, z) - .4, h = y + .5 - b.y;
                    double w = perto ? 1.3 : casa ? LARGO + (y - base) * .24 + 1.5 * f : Math.sqrt(Math.max(0, FURO * FURO - h * h)) + .7 * f;
                    if (l < w) {
                        tira(p.set(x, y, z), dir, b);
                    }
                }
            }
        }
    }

    // open sky (or a high hall) over it: something built, that splits whole
    private boolean aberto(V3 b, int base) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = base + ALTO - 3; y <= base + ALTO; y++) {
            p.set(Mth.floor(b.x), y, Mth.floor(b.z));
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void tira(BlockPos.MutableBlockPos p, Vec3 dir, V3 de) {
        BlockState s = level.getBlockState(p);
        if (s.isAir() || BlockRules.dissolve(level, p, s) || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
            return;
        }
        x0 = Math.min(x0, p.getX());
        y0 = Math.min(y0, p.getY());
        z0 = Math.min(z0, p.getZ());
        x1 = Math.max(x1, p.getX());
        y1 = Math.max(y1, p.getY());
        z1 = Math.max(z1, p.getZ());
        if (SubCommon.RANDOM.nextFloat() < .25f) {
            // ahead with him, out from the middle, and up
            double l = (p.getX() + .5 - de.x) * dir.z - (p.getZ() + .5 - de.z) * dir.x;
            Vec3 v = dir.scale(.25 + .95 * Math.pow(SubCommon.RANDOM.nextDouble(), 1.6))
                    .add(new Vec3(dir.z, 0, -dir.x).scale(Math.signum(l) * (.12 + .3 * SubCommon.RANDOM.nextDouble()))).add(0, .15 + .35 * SubCommon.RANDOM.nextDouble(), 0);
            if (BlocosVoando.tear(level, p.immutable(), s, v)) {
                return;
            }
        }
        BlockRules.air(level, p);
    }

    // Whatever no longer holds on to anything comes down.
    void cai() {
        if (x0 > x1) {
            return;
        }
        int ax = x0 - 5, ay = y0 - 1, az = z0 - 5, w = x1 + 6 - ax, h = y1 + 4 - ay, d = z1 + 6 - az;
        if ((long) w * h * d > MAX) {
            return;
        }
        // 0 nothing, 1 a block, 2 one that holds on
        byte[] tem = new byte[w * h * d];
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < tem.length; i++) {
            int x = i % w, z = i / w % d, y = i / w / d;
            p.set(ax + x, ay + y, az + z);
            if (!level.hasChunk(p.getX() >> 4, p.getZ() >> 4)) {
                return;
            }
            BlockState s = level.getBlockState(p);
            if (s.isAir() || s.getCollisionShape(level, p).isEmpty()) {
                continue;
            }
            tem[i] = 1;
            if (y == 0 || y == h - 1 || x == 0 || z == 0 || x == w - 1 || z == d - 1) {
                tem[i] = 2;
                fila.add(i);
            }
        }
        while (!fila.isEmpty()) {
            int i = fila.poll(), x = i % w, z = i / w % d, y = i / w / d;
            for (Direction k : Direction.values()) {
                int a = x + k.getStepX(), b = y + k.getStepY(), c = z + k.getStepZ();
                if (a < 0 || b < 0 || c < 0 || a >= w || b >= h || c >= d) {
                    continue;
                }
                int j = (b * d + c) * w + a;
                if (tem[j] == 1) {
                    tem[j] = 2;
                    fila.add(j);
                }
            }
        }
        for (int i = 0; i < tem.length; i++) {
            if (tem[i] != 1) {
                continue;
            }
            p.set(ax + i % w, ay + i / w / d, az + i / w % d);
            BlockState s = level.getBlockState(p);
            if (BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                continue;
            }
            Vec3 v = new Vec3((SubCommon.RANDOM.nextDouble() - .5) * .1, 0, (SubCommon.RANDOM.nextDouble() - .5) * .1);
            if (SubCommon.RANDOM.nextFloat() > .4f || !BlocosVoando.tear(level, p.immutable(), s, v)) {
                BlockRules.air(level, p);
            }
        }
    }
}
