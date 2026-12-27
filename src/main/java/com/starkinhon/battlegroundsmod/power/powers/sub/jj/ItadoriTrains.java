// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The two trains of Itadori's domain (the station), the same on the server (they run people over, Stark 2026-11-28) and
// on every client (ItadoriDomainScene draws them): stepped one tick at a time from the same seed, so they are where they
// are drawn. Positions are in the station's own frame: x across (the platform at 0, the tracks at +-LANE), y up from the
// platform's top, z along it.
public final class ItadoriTrains {
    public static final int NC = 6;
    public static final float CW = 3.4f, CH = 4.4f, CL = 22f, CY = -0.35f, SP = CL + 0.6f;
    public static final float LANE = 7f;
    // How far the trains show (the shader cuts them off past it), and where they wait, just past it.
    public static final double REVEAL_R = ItadoriDomain.RADIUS + 12, PARK = REVEAL_R + 2;
    // Ticks after the domain opens before they start (when the station has shown out to its raio: ItadoriDomainScene's
    // reveal, easeOut3 of the open's REVEAL ticks, reaching RADIUS).
    public static final int START = (int) Math.ceil(ItadoriDomain.REVEAL
            * (1 - Math.cbrt(1 - ItadoriDomain.RADIUS / (ItadoriDomain.RADIUS + 1))));

    // each train: z, speed (blocks/s), wait (s). They wait out of sight, past where the station shows (PARK), never
    // parked at the edge (Stark 2026-11-28).
    private final double[][] trains = {{PARK, -24, 2}, {-PARK - NC * SP, 30, 6}};
    private final double[] prev = {PARK, -PARK - NC * SP};
    private long seed;
    private int ticks;
    // the tick each one last set off
    private final int[] left = {-1, -1};

    public ItadoriTrains(long seed) {
        this.seed = seed;
    }

    // Steps them up to this many ticks since they started (nothing before 0).
    public void advanceTo(int tick) {
        while (ticks < tick) {
            step();
        }
    }

    // Train i sets off on this very tick (its sound: ItadoriDomain).
    public boolean leaving(int i) {
        return left[i] == ticks && ticks > 0;
    }

    public int ticks() {
        return ticks;
    }

    private void step() {
        ticks++;
        for (int i = 0; i < 2; i++) {
            double[] tr = trains[i];
            prev[i] = tr[0];
            if (tr[2] > 0) {
                tr[2] -= 1 / 20.0;
                if (tr[2] <= 0) {
                    left[i] = ticks;
                }
                continue;
            }
            tr[0] += tr[1] / 20.0;
            if ((tr[1] < 0 && tr[0] < -PARK - NC * SP) || (tr[1] > 0 && tr[0] > PARK)) {
                tr[0] = tr[1] < 0 ? PARK : -PARK - NC * SP;
                prev[i] = tr[0];
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                tr[2] = 3 + ((seed >>> 33) % 1000) / 1000.0 * 4;
            }
        }
    }

    // Train i's z (its first car's middle), between the last tick and this one.
    public double z(int i, double partial) {
        return Mth.lerp(partial, prev[i], trains[i][0]);
    }

    // The lane of train i (-LANE or +LANE).
    public static float lane(int i) {
        return i == 0 ? -LANE : LANE;
    }

    // Which train is running over this box (station frame: its feet at local, its half width and height), -1 if none.
    // Only a train moving counts, a waiting one is out of sight.
    public int hit(Vec3 local, double halfWidth, double height) {
        for (int i = 0; i < 2; i++) {
            double[] tr = trains[i];
            if (tr[2] > 0) {
                continue;
            }
            if (Math.abs(local.x - lane(i)) > CW / 2 + halfWidth) {
                continue;
            }
            if (local.y > CY + CH || local.y + height < CY) {
                continue;
            }
            double z0 = Math.min(prev[i], tr[0]) - CL / 2, z1 = Math.max(prev[i], tr[0]) + (NC - 1) * SP + CL / 2;
            if (local.z + halfWidth > z0 && local.z - halfWidth < z1) {
                return i;
            }
        }
        return -1;
    }

    // Train i's direction along the station (+1 or -1).
    public double heading(int i) {
        return Math.signum(trains[i][1]);
    }

    // A world point in the station's frame (the arena its origin, turned by his yaw).
    public static Vec3 toLocal(Vec3 arena, float yaw, Vec3 world) {
        Vec3 p = world.subtract(arena);
        double a = yaw * Mth.DEG_TO_RAD;
        double cs = Math.cos(a), sn = Math.sin(a);
        return new Vec3(p.x * cs + p.z * sn, p.y, -p.x * sn + p.z * cs);
    }

    // A direction in the station's frame back to the world.
    public static Vec3 toWorldDir(float yaw, Vec3 local) {
        double a = yaw * Mth.DEG_TO_RAD;
        double cs = Math.cos(a), sn = Math.sin(a);
        return new Vec3(local.x * cs - local.z * sn, local.y, local.x * sn + local.z * cs);
    }
}
