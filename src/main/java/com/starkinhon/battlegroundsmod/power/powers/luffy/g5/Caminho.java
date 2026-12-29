// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// The way between two points for something a block and a half wide (the moldable arm's fist, Luffy himself in the Rocket):
// what stands in between, and a path round it. Lives as long as one move, the blocks it looked at are kept.
public final class Caminho {
    private static final int MAX = 2600;
    private final Level level;
    private final Map<Long, Boolean> duros = new HashMap<>(), presos = new HashMap<>();

    public Caminho(Level level) {
        this.level = level;
    }

    // the blocks changed (something was broken): look again
    public void esquece() {
        duros.clear();
        presos.clear();
    }

    public boolean duro(int x, int y, int z) {
        return duros.computeIfAbsent(BlockPos.asLong(x, y, z), k -> {
            BlockPos p = new BlockPos(x, y, z);
            if (!level.isLoaded(p)) {
                return true;
            }
            BlockState s = level.getBlockState(p);
            return !s.isAir() && !s.getCollisionShape(level, p).isEmpty();
        });
    }

    public boolean duro(double x, double y, double z) {
        return duro((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    public boolean duro(V3 p) {
        return duro(p.x, p.y, p.z);
    }

    // the thing doesn't fit here
    private boolean preso(int x, int y, int z) {
        long k = BlockPos.asLong(x, y, z);
        Boolean b = presos.get(k);
        if (b == null) {
            b = false;
            for (int i = 0; i < 18 && !b; i++) {
                b = duro(x + i % 3 - 1, y + i / 9, z + i / 3 % 3 - 1);
            }
            presos.put(k, b);
        }
        return b;
    }

    private boolean preso(V3 p) {
        return preso((int) Math.floor(p.x), (int) Math.floor(p.y), (int) Math.floor(p.z));
    }

    // A free line. The room it needs doesn't count right by the start or right by the target, but a block always does.
    public boolean ve(V3 a, V3 b) {
        double l = a.dist(b);
        V3 p = new V3();
        for (double s = .2; s < l; s += .25) {
            p.copy(a).lerp(b, s / l);
            if (duro(p) || s > 1.4 && l - s > 1.6 && preso(p)) {
                return false;
            }
        }
        return true;
    }

    private record No(double f, int x, int y, int z) {
    }

    // The path round the blocks, a point a block, or null when there is none short enough.
    public List<V3> rota(V3 de, V3 ate) {
        int ax = (int) Math.floor(de.x), ay = (int) Math.floor(de.y), az = (int) Math.floor(de.z);
        int bx = (int) Math.floor(ate.x), by = (int) Math.floor(ate.y), bz = (int) Math.floor(ate.z);
        long ini = BlockPos.asLong(ax, ay, az), fim = BlockPos.asLong(bx, by, bz);
        Map<Long, Double> g = new HashMap<>();
        Map<Long, Long> veio = new HashMap<>();
        java.util.Set<Long> feito = new java.util.HashSet<>();
        PriorityQueue<No> fila = new PriorityQueue<>((p, q) -> Double.compare(p.f, q.f));
        g.put(ini, 0.0);
        fila.add(new No(0, ax, ay, az));
        boolean ok = false;
        for (int n = 0; !fila.isEmpty() && n < MAX; ) {
            No c = fila.poll();
            long i = BlockPos.asLong(c.x, c.y, c.z);
            if (i == fim) {
                ok = true;
                break;
            }
            if (!feito.add(i)) {
                continue;
            }
            n++;
            double gi = g.get(i);
            for (int k = 0; k < 27; k++) {
                int dx = k % 3 - 1, dy = k / 9 - 1, dz = k / 3 % 3 - 1;
                if (dx == 0 && dy == 0 && dz == 0) {
                    continue;
                }
                int x = c.x + dx, y = c.y + dy, z = c.z + dz;
                double h = Math.sqrt((x - bx) * (double) (x - bx) + (y - by) * (double) (y - by) + (z - bz) * (double) (z - bz));
                if (preso(x, y, z) && !(h < 1.8 && !duro(x, y, z))) {
                    continue;
                }
                long j = BlockPos.asLong(x, y, z);
                // skimming the ground costs a little more than flying over it
                double custo = gi + Math.sqrt(dx * dx + dy * dy * 1.5 + dz * dz) + (duro(x, y - 1, z) ? .15 : 0);
                if (custo < g.getOrDefault(j, 1e9)) {
                    g.put(j, custo);
                    veio.put(j, i);
                    fila.add(new No(custo + h * 1.3, x, y, z));
                }
            }
        }
        if (!ok) {
            return null;
        }
        List<V3> l = new ArrayList<>();
        l.add(ate.clone());
        for (Long i = veio.get(fim); i != null && i != ini; i = veio.get(i)) {
            l.add(0, new V3(BlockPos.getX(i) + .5, BlockPos.getY(i) + .5, BlockPos.getZ(i) + .5));
        }
        return l;
    }

    // Of a path, where to go now from p: the furthest point it sees.
    public V3 mira(V3 p, List<V3> via) {
        for (int j = via.size() - 1; j >= 0; j--) {
            if (j == 0 || ve(p, via.get(j))) {
                return p.dist(via.get(j)) < 1.2 && j + 1 < via.size() ? via.get(j + 1) : via.get(j);
            }
        }
        return p;
    }
}
