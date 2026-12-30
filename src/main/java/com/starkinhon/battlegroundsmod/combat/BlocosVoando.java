// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Real blocks flying off the destruction (Stark 2026-11-29: "os golpes do saitama quebram blocos 3d q somem, o vermelho
// do gojo faz os blocos de verdade voarem e cairem longe"). The torn-up ground of Saitama's and Luffy's blows and the
// flying blocks of the bosses' and the divines' craters (Aizen, Bills, Toji, Hashirama, Freeza Poder Total) were copies
// drawn only on the screen (client/fx/OpmBlocks, client/fx/epic/EpicFx) that sank away; with this on they are falling
// blocks, like the Red's: they fly, land far off and stay there.
// The ground lifting and waving (Luffy's plates, Saitama's Mesa slab and floating Saltos pieces, the shock waves,
// the trees, the islands) is not touched, nor Todo's stones.
//
// To go back to the old look: /gamerule soulsBlocosVoando false (also a row in the O menu > Mundo). Off, the server
// throws nothing and the clients draw their copies again, exactly as before.
//
// Cost: a budget of new blocks per tick and a cap of blocks in the air per level, so a crater of thousands of blocks
// still throws only a few dozen; the rest of the ground goes as before (BlockBreakFx, Ruin).
public final class BlocosVoando {
    public static final GameRules.Key<GameRules.BooleanValue> RULE =
            GameRules.register("soulsBlocosVoando", GameRules.Category.MISC, GameRules.BooleanValue.create(true));

    // new flying blocks per tick per level, and how many may be in the air at once per level
    private static final int PER_TICK = 70, LIVE_MAX = 360;
    // the fastest a block leaves (blocks a tick): no block across the map
    private static final double MAX_SPEED = 2.2;
    private static final RandomSource RANDOM = RandomSource.createThreadSafe();

    private static final class Live {
        final List<FallingBlockEntity> blocks = new ArrayList<>();
        long tick = Long.MIN_VALUE;
        int spent;
    }

    private static final Map<ServerLevel, Live> LIVE = new HashMap<>();
    // what each player's client was last told (the clients hide their copies only while it is on)
    private static final Map<UUID, Boolean> TOLD = new HashMap<>();

    private BlocosVoando() {
    }

    // Loads the class so the rule is registered at startup.
    public static void init() {
    }

    public static boolean on(Level level) {
        return level.getGameRules().getBoolean(RULE) && BlockRules.canBreak(level);
    }

    // Whether one more block may fly now (budget of this tick, blocks in the air).
    private static boolean room(ServerLevel level) {
        Live live = LIVE.computeIfAbsent(level, l -> new Live());
        long now = level.getGameTime();
        if (now != live.tick) {
            live.tick = now;
            live.spent = 0;
            live.blocks.removeIf(FallingBlockEntity::isRemoved);
        }
        return live.spent < PER_TICK && live.blocks.size() < LIVE_MAX;
    }

    // A block with a body of its own, that may fly off and land somewhere. Grass, flowers and torches may not: thrown, they
    // landed and stood in the middle of the destruction again (half a tall grass, a flower in the air once the ground moved).
    public static boolean solid(BlockState s) {
        return !s.canBeReplaced() && !s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
    }

    private static boolean flies(BlockState s) {
        return !s.isAir() && s.getFluidState().isEmpty() && s.getRenderShape() == RenderShape.MODEL && solid(s)
                && !BlockRules.keeps(s);
    }

    private static Vec3 cap(Vec3 v) {
        double l = v.length();
        return l > MAX_SPEED ? v.scale(MAX_SPEED / l) : v;
    }

    // A block of the given kind leaving (x, y, z) (its middle) with velocity v in blocks a tick. Nothing in the world
    // changes where it leaves from. False when it may not fly now (no room, a kind that does not fly).
    public static boolean launch(ServerLevel level, double x, double y, double z, BlockState s, Vec3 v) {
        if (!flies(s) || !room(level)) {
            return false;
        }
        // grass flying shows more of its dirt (as the clients' copies did)
        if (s.is(Blocks.GRASS_BLOCK) && RANDOM.nextFloat() < 0.5f) {
            s = Blocks.DIRT.defaultBlockState();
        }
        FallingBlockEntity block = new FallingBlockEntity(level, x, y - 0.5, z, s);
        block.dropItem = false;
        block.setDeltaMovement(cap(v));
        block.hurtMarked = true;
        if (!level.addFreshEntity(block)) {
            return false;
        }
        Live live = LIVE.get(level);
        live.spent++;
        live.blocks.add(block);
        return true;
    }

    // Takes the block at pos out of the ground (quietly, like the digs) and throws it with v. False (and nothing changed)
    // when it may not fly now: the caller then breaks it its own way.
    public static boolean tear(ServerLevel level, BlockPos pos, BlockState s, Vec3 v) {
        if (!flies(s) || !room(level)) {
            return false;
        }
        BlockRules.air(level, pos);
        return launch(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s, v);
    }

    // The ground's top block at (x, z) near y (plants and liquids looked through), or null.
    private static BlockPos top(ServerLevel level, int x, int z, double y) {
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
        }
        int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        // a roof far over the blast (an arena's barrier, a cave's ceiling): look from the blast down
        int from = Math.min(h, Mth.floor(y) + 4);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, from, z);
        for (int i = 0; i < 24 && p.getY() > level.getMinBuildHeight(); i++) {
            BlockState s = level.getBlockState(p);
            if (flies(s)) {
                return p.immutable();
            }
            if (!s.isAir() && !s.canBeReplaced() && s.getFluidState().isEmpty() && !s.is(Blocks.BARRIER)) {
                // something that does not fly (a chest, bedrock): no block here
                return null;
            }
            p.move(0, -1, 0);
        }
        return null;
    }

    // The flight of a block thrown off a blast, from the clients' numbers (blocks a second, their gravity 30 and light
    // drag) to a falling block's (blocks a tick, gravity 16 a second and 2% drag a tick): about as far, a bit lower.
    private static Vec3 flight(double vx, double vy, double vz) {
        return new Vec3(vx * 0.07, vy * 0.04, vz * 0.07);
    }

    // Blocks torn out of a crater of the given radius, thrown out and up (speed in blocks a second at the middle): in
    // place of RuinNet.debris (the same spread as the clients' EpicFx.crater). count is the copies the clients drew; real
    // blocks are fewer and bigger in the eye, so a share of them flies.
    public static void crater(ServerLevel level, Vec3 at, double radius, double speed, int count) {
        crater(level, at, radius, speed, count, s -> true);
    }

    // The same, only with the blocks that are asked for.
    public static void crater(ServerLevel level, Vec3 at, double radius, double speed, int count, java.util.function.Predicate<BlockState> which) {
        int n = Math.min(64, Math.max(3, (int) Math.round(count * 0.3)));
        for (int i = 0; i < n; i++) {
            double a = RANDOM.nextDouble() * Math.PI * 2, u = Math.sqrt(RANDOM.nextDouble());
            int x = Mth.floor(at.x + Math.cos(a) * u * radius), z = Mth.floor(at.z + Math.sin(a) * u * radius);
            BlockPos p = top(level, x, z, at.y);
            if (p == null || !which.test(level.getBlockState(p))) {
                continue;
            }
            double sp = speed * (0.55 + 0.45 * (1 - u)) * (0.3 + 0.7 * RANDOM.nextDouble());
            double up = speed * (1 - u * 0.5) * (0.6 + RANDOM.nextDouble() * 0.8);
            if (!tear(level, p, level.getBlockState(p), flight(Math.cos(a) * sp, up, Math.sin(a) * sp))) {
                return;
            }
        }
    }

    // Blocks thrown up to both sides of a line (a furrow running): in place of RuinNet.debrisLine.
    public static void line(ServerLevel level, Vec3 from, Vec3 d, int count, double speed) {
        Vec3 f = new Vec3(d.x, 0, d.z);
        double L = f.length();
        if (L < 1.0E-3) {
            return;
        }
        Vec3 dir = f.scale(1 / L), side = new Vec3(-dir.z, 0, dir.x);
        int n = Math.min(48, Math.max(2, (int) Math.round(count * 0.3)));
        for (int i = 0; i < n; i++) {
            double s = RANDOM.nextDouble() * L, k = RANDOM.nextBoolean() ? 1 : -1, w = RANDOM.nextDouble() * 2.5;
            int x = Mth.floor(from.x + dir.x * s + side.x * k * w), z = Mth.floor(from.z + dir.z * s + side.z * k * w);
            BlockPos p = top(level, x, z, from.y + d.y * (s / L));
            if (p == null) {
                continue;
            }
            // the clients' line() speeds are slow for a block of the world: at least a good hop
            double sp = Math.max(8, speed);
            double out = (0.35 + 0.65 * RANDOM.nextDouble()) * sp * 0.6;
            Vec3 v = flight(side.x * k * out + dir.x * sp * 0.15, sp * (0.6 + 0.6 * RANDOM.nextDouble()), side.z * k * out + dir.z * sp * 0.15);
            if (!tear(level, p, level.getBlockState(p), v)) {
                return;
            }
        }
    }

    // A block of the ground torn off by a blow at from: thrown out from it (and along dir, when there is one) and up.
    // out and up in blocks a tick. Used by the digs of Saitama's and Luffy's blows (OpmSerious).
    public static Vec3 away(BlockPos pos, Vec3 from, Vec3 dir, double out, double up) {
        Vec3 rel = new Vec3(pos.getX() + 0.5 - from.x, 0, pos.getZ() + 0.5 - from.z);
        Vec3 o = rel.lengthSqr() < 1.0E-4 ? new Vec3(RANDOM.nextDouble() - 0.5, 0, RANDOM.nextDouble() - 0.5).normalize() : rel.normalize();
        Vec3 v = o.scale(out * (0.5 + RANDOM.nextDouble()));
        if (dir != null) {
            v = v.add(dir.scale(out * (0.4 + 0.8 * RANDOM.nextDouble())));
        }
        return v.add(0, up * (0.6 + 0.8 * RANDOM.nextDouble()), 0);
    }

    public static double random() {
        return RANDOM.nextDouble();
    }

    // ---------- telling the clients ----------

    // Every second (PowerEvents' server tick): each player's client learns whether its world throws real blocks now
    // (the rule, the arenas that keep their blocks), and only when that changed.
    public static void sync(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean on = on(player.serverLevel());
            Boolean was = TOLD.put(player.getUUID(), on);
            if (was == null || was != on) {
                PacketDistributor.sendToPlayer(player, new ModPayloads.BlocosVoandoSync(on));
            }
        }
    }

    // A player logging in is told again.
    public static void forget(UUID id) {
        TOLD.remove(id);
    }

    public static void clear() {
        LIVE.clear();
        TOLD.clear();
    }
}
