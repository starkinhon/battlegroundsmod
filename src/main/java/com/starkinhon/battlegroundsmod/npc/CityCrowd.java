// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.npc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes;
import com.starkinhon.battlegroundsmod.world.CityLife;
import com.starkinhon.battlegroundsmod.world.Loaded;
import com.starkinhon.battlegroundsmod.world.Lugar;
import com.starkinhon.battlegroundsmod.world.ShibuyaCity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The people of the new Shibuya who are really there (Stark 2026-12-31: "tem mt gente, isso n vai lagar? Vc conseguiria deixar isso sem
// lagar?"). The crowd of ~1800 is drawn by each screen from the clock (CityLife, client/fx/cidade); only those a few steps from a player
// are bodies on the server, taken over exactly where they were walking and given back to the crowd when the player goes away. A body
// can be hit, falls, and runs from a fight; the one that ran or died is missing from the streets for a minute.
public final class CityCrowd {
    private static final double NEAR = 20, BACK = 27, FIGHT = 34;
    private static final int CAP = 40, MISSING = 1200;
    private static final Map<ServerLevel, City> CITIES = new HashMap<>();
    private static final Map<UUID, BlockPos> TOLD = new HashMap<>();

    private static final class Body {
        final Pedestre e;
        final int person;
        int flee;
        double fx, fz, ox, oz;

        Body(Pedestre e, int person) {
            this.e = e;
            this.person = person;
        }
    }

    private static final class City {
        // the scramble each player is near to, looked for once a second
        final Map<UUID, int[]> near = new HashMap<>();
        final Map<Long, Body> bodies = new HashMap<>();
        final Map<Long, Long> missing = new HashMap<>();
        final List<double[]> noises = new ArrayList<>();
        final List<double[]> told = new ArrayList<>();
    }

    private CityCrowd() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            CITIES.clear();
            TOLD.clear();
            ShibuyaCity.forget();
            Lugar.forget();
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> TOLD.remove(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> TOLD.remove(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(CityCrowd::onLevelTick);
    }

    static void noise(ServerLevel level, double x, double y, double z) {
        City c = CITIES.get(level);
        if (c == null || c.near.isEmpty()) {
            return;
        }
        for (double[] n : c.noises) {
            if (Math.abs(n[0] - x) < 4 && Math.abs(n[2] - z) < 4) {
                return;
            }
        }
        c.noises.add(new double[] {x, y, z});
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.players().isEmpty() && !CITIES.containsKey(level)) {
            return;
        }
        City c = CITIES.get(level);
        long now = level.getGameTime();
        if (now % 20 == 0) {
            boolean land = ShibuyaCity.in(level);
            if (land && c == null) {
                CITIES.put(level, c = new City());
            }
            if (c != null) {
                c.near.clear();
            }
            for (ServerPlayer p : level.players()) {
                // the city, or the place of a biome, the player is nearest to
                int[] o = land ? ShibuyaCity.origin(level, p.getBlockX(), p.getBlockZ()) : null;
                double far = 1e9;
                if (o != null) {
                    o = new int[] {o[0], o[1], o[2], -1};
                    far = Math.max(Math.abs(p.getX() - o[0]), Math.abs(p.getZ() - o[2])) - ShibuyaCity.get().radius;
                }
                for (Lugar l : land ? Lugar.ALL : List.<Lugar>of()) {
                    int[] m = l.middle(level, p.getBlockX(), p.getBlockZ());
                    double d = m == null ? 1e9 : Math.max(Math.abs(p.getX() - m[0]), Math.abs(p.getZ() - m[2])) - l.radius;
                    if (d < far && d < 360 && Lugar.here(level, m[0], m[2])) {
                        far = d;
                        o = new int[] {m[0], m[1], m[2], l.biome};
                    }
                }
                if (o != null && far < 30) {
                    c.near.put(p.getUUID(), o);
                }
                BlockPos say = far < (o != null && o[3] >= 0 ? 360 : 520) ? new BlockPos(o[0], o[1], o[2]) : BlockPos.ZERO;
                if (!say.equals(TOLD.getOrDefault(p.getUUID(), BlockPos.ZERO))) {
                    TOLD.put(p.getUUID(), say);
                    PacketDistributor.sendToPlayer(p, new ModPayloads.CityAt(say != BlockPos.ZERO, say, say == BlockPos.ZERO ? "" : life(o).name));
                }
            }
        }
        if (c == null || c.near.isEmpty() && c.bodies.isEmpty()) {
            return;
        }
        hear(level, c, now);
        CityLife.Spot s = new CityLife.Spot();
        // the body on the screens runs three ticks behind the server's
        double t = (now + 3) / 20.0;
        City city = c;
        c.bodies.values().removeIf(b -> !step(level, city, b, t, s, now));
        if (now % 5 == 0) {
            c.missing.values().removeIf(until -> until < now);
            for (ServerPlayer p : level.players()) {
                int[] o = c.near.get(p.getUUID());
                if (o != null && !p.isSpectator()) {
                    takeOver(level, c, life(o), p, o, t, s);
                }
            }
        }
    }

    private static CityLife life(int[] o) {
        return CityLife.of(o[3] < 0 ? CityLife.SHIBUYA : Lugar.of(o[3]).name);
    }

    private static long key(int[] o, int person) {
        return (long) (o[0] * 31 + o[2]) << 32 | person;
    }

    private static void takeOver(ServerLevel level, City c, CityLife life, ServerPlayer p, int[] o, double t, CityLife.Spot s) {
        double px = p.getX() - o[0], py = p.getY() - o[1], pz = p.getZ() - o[2];
        List<double[]> found = new ArrayList<>();
        for (CityLife.Loop l : life.loops) {
            if (l.y - py > 12 || py - l.y1 > 12 || px < l.x0 - NEAR || px > l.x1 + NEAR || pz < l.z0 - NEAR || pz > l.z1 + NEAR) {
                continue;
            }
            for (int i = l.first; i < l.first + l.n; i++) {
                life.walk(l, i, t, s);
                look(found, i, s, px, py, pz);
            }
        }
        boolean scramble = px * px + pz * pz < 60 * 60;
        for (int i = life.walkers; i < (scramble ? life.count : life.walkers + life.still.length); i++) {
            life.at(i, t, s);
            look(found, i, s, px, py, pz);
        }
        found.sort(java.util.Comparator.comparingDouble(f -> f[1]));
        int here = 0;
        for (Body b : c.bodies.values()) {
            here += b.e.distanceToSqr(p) < BACK * BACK ? 1 : 0;
        }
        for (double[] f : found) {
            int person = (int) f[0];
            long k = key(o, person);
            if (c.bodies.containsKey(k) || c.missing.containsKey(k)) {
                continue;
            }
            if (here++ >= CAP) {
                return;
            }
            life.at(person, t, s);
            if (!stands(level, o, s) || Incursoes.vazio(level, o[0] + s.x, o[2] + s.z)) {
                continue;
            }
            Pedestre e = ModEntities.PEDESTRE.get().create(level);
            if (e == null) {
                return;
            }
            e.setCitizen(person);
            e.setLook(life.look(person));
            Body b = new Body(e, person);
            place(b, o, s);
            e.setNoGravity(true);
            level.addFreshEntity(e);
            c.bodies.put(k, b);
        }
    }

    private static void look(List<double[]> found, int person, CityLife.Spot s, double px, double py, double pz) {
        double dx = s.x - px, dy = s.y - py, dz = s.z - pz, d = dx * dx + dy * dy + dz * dz;
        if (d < NEAR * NEAR) {
            found.add(new double[] {person, d});
        }
    }

    // the ground of theirs still there, and room to stand
    private static boolean stands(ServerLevel level, int[] o, CityLife.Spot s) {
        BlockPos feet = BlockPos.containing(o[0] + s.x, o[1] + s.y, o[2] + s.z);
        if (o[3] >= 0) {
            // on a step or a slab too: something to stand on a little under the feet, nothing at the height of the chest
            return Loaded.at(level, feet) && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()
                    && !(level.getBlockState(feet).getCollisionShape(level, feet).isEmpty() && level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()
                    && level.getBlockState(feet.below(2)).getCollisionShape(level, feet.below(2)).isEmpty());
        }
        return Loaded.at(level, feet) && !level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()
                && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty();
    }

    private static void place(Body b, int[] o, CityLife.Spot s) {
        float yaw = (float) Math.toDegrees(-s.yaw);
        b.e.setPos(o[0] + s.x + b.ox, o[1] + s.y, o[2] + s.z + b.oz);
        b.e.setYRot(yaw);
        b.e.yBodyRot = yaw;
        b.e.setYHeadRot(yaw);
        b.e.setDeltaMovement(Vec3.ZERO);
    }

    // One tick of a body; false: it is over (given back to the crowd, or gone).
    private static boolean step(ServerLevel level, City c, Body b, double t, CityLife.Spot s, long now) {
        Pedestre e = b.e;
        int[] o = origin(c, e);
        if (o == null) {
            e.discard();
            return false;
        }
        if (e.isRemoved() || !e.isAlive()) {
            c.missing.put(key(o, b.person), now + MISSING);
            return false;
        }
        Player near = level.getNearestPlayer(e.getX(), e.getY(), e.getZ(), 60, false);
        if (b.flee > 0) {
            b.flee--;
            if (near == null || Incursoes.vazio(level, e.getX(), e.getZ()) || b.flee == 0 || near.distanceToSqr(e) > 45 * 45) {
                c.missing.put(key(o, b.person), now + MISSING);
                e.discard();
                return false;
            }
            run(level, b);
            return true;
        }
        if (near == null || near.distanceToSqr(e) > BACK * BACK || Incursoes.vazio(level, e.getX(), e.getZ())) {
            e.discard();
            return false;
        }
        life(o).at(b.person, t, s);
        if (!stands(level, o, s)) {
            frighten(b, e.getX() - Math.sin(s.yaw), e.getZ() - Math.cos(s.yaw));
            return true;
        }
        // a step aside for the player in the way, and back
        double dx = o[0] + s.x + b.ox - near.getX(), dz = o[2] + s.z + b.oz - near.getZ(), d = Math.hypot(dx, dz);
        b.ox *= 0.94;
        b.oz *= 0.94;
        if (d < 0.95 && Math.abs(near.getY() - e.getY()) < 1.8) {
            double k = (0.95 - d) * 0.5 / Math.max(d, 0.05);
            b.ox = Mth.clamp(b.ox + dx * k, -0.9, 0.9);
            b.oz = Mth.clamp(b.oz + dz * k, -0.9, 0.9);
        }
        place(b, o, s);
        return true;
    }

    private static int[] origin(City c, Pedestre e) {
        int[] best = null;
        double far = 1e9;
        for (int[] o : c.near.values()) {
            double d = Math.max(Math.abs(e.getX() - o[0]), Math.abs(e.getZ() - o[2]));
            if (d < far) {
                far = d;
                best = o;
            }
        }
        return best;
    }

    private static void frighten(Body b, double x, double z) {
        double dx = b.e.getX() - x, dz = b.e.getZ() - z, d = Math.max(0.1, Math.hypot(dx, dz)), turn = (b.e.getRandom().nextDouble() - 0.5) * 0.9;
        dx /= d;
        dz /= d;
        b.fx = dx * Math.cos(turn) - dz * Math.sin(turn);
        b.fz = dx * Math.sin(turn) + dz * Math.cos(turn);
        if (b.flee == 0) {
            b.e.setNoGravity(false);
            b.e.setFleeing(true);
        }
        b.flee = 200 + b.e.getRandom().nextInt(80);
    }

    private static void run(ServerLevel level, Body b) {
        Pedestre e = b.e;
        if (!e.onGround()) {
            return; // thrown by a blow: only gravity moves it
        }
        double v = 0.26;
        Vec3 before = e.position();
        e.move(MoverType.SELF, new Vec3(b.fx * v, 0, b.fz * v));
        if (e.position().subtract(before).horizontalDistance() < v * 0.6) {
            // along the wall, one way or the other
            double a = (e.getId() % 2 == 0 ? 1 : -1) * 0.7, x = b.fx * Math.cos(a) - b.fz * Math.sin(a);
            b.fz = b.fx * Math.sin(a) + b.fz * Math.cos(a);
            b.fx = x;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-b.fx, b.fz));
        e.setYRot(yaw);
        e.yBodyRot = yaw;
        e.setYHeadRot(yaw);
    }

    private static void hear(ServerLevel level, City c, long now) {
        c.told.removeIf(n -> n[3] < now);
        for (double[] n : c.noises) {
            for (Body b : c.bodies.values()) {
                if (b.e.isAlive() && b.e.distanceToSqr(n[0], n[1], n[2]) < FIGHT * FIGHT) {
                    frighten(b, n[0], n[2]);
                }
            }
            boolean said = false;
            for (double[] q : c.told) {
                said |= Math.abs(q[0] - n[0]) < 8 && Math.abs(q[2] - n[2]) < 8;
            }
            if (!said) {
                c.told.add(new double[] {n[0], n[1], n[2], now + 20});
                PacketDistributor.sendToPlayersNear(level, null, n[0], n[1], n[2], 160, new ModPayloads.CityFright(BlockPos.containing(n[0], n[1], n[2])));
            }
        }
        c.noises.clear();
    }
}
