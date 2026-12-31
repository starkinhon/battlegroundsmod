// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.boss.WorldBossCooldown;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// A beam that runs into blocks bores through them on its way to the target (Stark 2026-12-03: "com a gamerule ativada o
// feixe deveria conseguir destruir blocos a frente dele até chegar no seu alvo, com exceção de blocos resistentes tipo
// obsidiana e bedrock" and "fazer um rombo de raio de 3, 4 blocos, dependendo do quanto ele foi carregado, do tamanho
// real dele in-game"). Called every tick the beam is out (DbCommon.beamEnd), before it finds where it stops: the ball
// where it meets the wall is torn out and a few blocks deeper, so the beam eats through a wall in a few ticks, never all
// at once (a budget a beam and a budget for the whole server each tick).
// - Only with soulsBlockDestruction and mobGriefing (BlockRules.canBreak: the Dungeon's and the introduction's arenas and
//   the Sala do Tempo never break; the challenge arenas do, and grow back).
// - Tough blocks hold: explosion resistance of obsidian or more (obsidian, crying obsidian, bedrock, netherite, ancient
//   debris, anvils, reinforced deepslate), the unbreakable ones (barriers, the arenas' walls) and the ones holding a block
//   entity (BlockRules.keeps). The beam stops on them as before.
// - The hole: the beam's own radius (it grows with the charge) x2.4, at least 1.5, x1.25 for a divine soul and x1.5 for
//   the end-game bosses, at most 6. A rough edge, no decals: the blocks break with their bits (BlockBreakFx) and some fly
//   as real blocks while soulsBlocosVoando is on.
// - Only on the way to someone: a beam that reaches its target first (or anyone it hurts) bores nothing behind them.
// - Wild enemies of the universes (Cell Jr., the androids, Tao Pai Pai) don't bore: only players with a soul and the
//   SoulBosses.
public final class BeamBore {
    private BeamBore() {
    }

    // whatever stands up to an explosion like obsidian (1200) or better holds
    private static final float TOUGH = 600f;
    // blocks every beam together may break a tick, and each beam by tier
    private static final int WORLD_PER_TICK = 700;
    private static final int SUB_PER_TICK = 180, DIVINE_PER_TICK = 320, BOSS_PER_TICK = 460;
    // how far past the wall's face it digs a tick (blocks): the speed it eats through
    private static final double SUB_DEPTH = 2.0, DIVINE_DEPTH = 3.0, BOSS_DEPTH = 4.0;
    // one block in FLY_EVERY flies as a real block (soulsBlocosVoando)
    private static final int FLY_EVERY = 6;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private static long worldTick = -1;
    private static int worldLeft = WORLD_PER_TICK;
    // what each beam has broken this tick (a beam may be asked for its end more than once a tick)
    private static final Map<UUID, int[]> SPENT = new HashMap<>();

    private enum Tier {
        SUB(1.0, SUB_DEPTH, SUB_PER_TICK),
        DIVINE(1.25, DIVINE_DEPTH, DIVINE_PER_TICK),
        BOSS(1.5, BOSS_DEPTH, BOSS_PER_TICK);

        final double scale, depth;
        final int perTick;

        Tier(double scale, double depth, int perTick) {
            this.scale = scale;
            this.depth = depth;
            this.perTick = perTick;
        }
    }

    // How big a hole this caster's beams open (null: they bore nothing).
    private static Tier tierOf(LivingEntity caster) {
        if (caster instanceof SoulBoss boss) {
            String id = boss.bossId();
            if (WorldBossCooldown.FREEZA.equals(id) || WorldBossCooldown.HASHIRAMA.equals(id) || WorldBossCooldown.TOJI.equals(id)) {
                return Tier.BOSS;
            }
        }
        String power = caster.getData(ModAttachments.POWER).power;
        if (power != null) {
            if (Powers.isSub(power)) {
                return Tier.SUB;
            }
            Power p = Powers.get(power);
            if (p != null && Powers.divine().contains(p)) {
                return Tier.DIVINE;
            }
            return Tier.SUB;
        }
        return caster instanceof SoulBoss ? Tier.SUB : null;
    }

    // A block the beam can't break: it stops there.
    public static boolean tough(ServerLevel level, BlockPos pos, BlockState s) {
        return BlockRules.keeps(s) || s.is(Blocks.BARRIER) || s.getDestroySpeed(level, pos) < 0
                || s.getExplosionResistance(level, pos, null) >= TOUGH;
    }

    // The radius of the hole a beam of the given hit radius opens.
    private static double hole(double radius, Tier tier) {
        return Math.min(6.0, Math.max(1.5, radius * 2.4) * tier.scale);
    }

    // Bores into the first block the beam from `from` along `dir` meets within range (see the class). radius: the beam's
    // own (the one it hurts with).
    public static void bore(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 dir, double range, double radius) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        Tier tier = tierOf(caster);
        if (tier == null) {
            return;
        }
        long now = level.getGameTime();
        if (now != worldTick) {
            worldTick = now;
            worldLeft = WORLD_PER_TICK;
            SPENT.clear();
        }
        int[] spent = SPENT.computeIfAbsent(caster.getUUID(), u -> new int[1]);
        int left = Math.min(worldLeft, tier.perTick - spent[0]);
        if (left <= 0) {
            return;
        }
        Vec3 far = from.add(dir.scale(range));
        BlockHitResult hit = Sight.clip(level, new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (hit.getType() == HitResult.Type.MISS) {
            return;
        }
        BlockPos first = hit.getBlockPos();
        if (tough(level, first, level.getBlockState(first))) {
            return;
        }
        Vec3 wall = hit.getLocation();
        double reach = from.distanceTo(wall);
        // someone in the way first: the beam is on them, nothing behind them breaks
        if (anyoneBefore(level, from, wall, radius, caster)) {
            return;
        }
        double r = hole(radius, tier);
        double depth = Math.min(tier.depth, range - reach);
        int r1 = (int) Math.ceil(r);
        Vec3 feet = caster.position();
        boolean fly = BlocosVoando.on(level);
        Set<BlockPos> done = new HashSet<>();
        int broken = 0;
        // along the axis from the wall's face to `depth` past it, half a block to a block a step (the big holes); stops at a tough block on the axis
        double step = Math.max(0.5, Math.min(1.0, r * 0.3));
        int steps = Math.max(1, (int) Math.ceil(depth / step));
        for (int s = 0; s <= steps && broken < left; s++) {
            Vec3 p = wall.add(dir.scale(s * step));
            BlockPos axis = BlockPos.containing(p);
            BlockState onAxis = level.getBlockState(axis);
            if (s > 0 && !onAxis.isAir() && tough(level, axis, onAxis)) {
                break;
            }
            for (int x = -r1; x <= r1 && broken < left; x++) {
                for (int y = -r1; y <= r1 && broken < left; y++) {
                    for (int z = -r1; z <= r1 && broken < left; z++) {
                        BlockPos bp = BlockPos.containing(p.x + x, p.y + y, p.z + z);
                        if (!done.add(bp) || !level.isLoaded(bp)) {
                            continue;
                        }
                        Vec3 c = Vec3.atCenterOf(bp);
                        // a ragged edge: each block a little in or out of the ball
                        double rr = r * (0.82 + 0.26 * Ruin.noise(bp.getX() * 0.7, bp.getY() * 0.7, bp.getZ() * 0.7, 17));
                        if (c.distanceToSqr(p) > rr * rr) {
                            continue;
                        }
                        // never behind the wall's face (the caster's side), nor the ground right under the caster
                        if (c.subtract(wall).dot(dir) < -r * 0.5) {
                            continue;
                        }
                        if (Math.abs(c.x - feet.x) < 1.6 && Math.abs(c.z - feet.z) < 1.6 && c.y < feet.y + 0.5 && c.y > feet.y - 3) {
                            continue;
                        }
                        BlockState state = level.getBlockState(bp);
                        if (state.isAir()) {
                            continue;
                        }
                        if (BlockRules.dissolve(level, bp, state)) {
                            broken++;
                            continue;
                        }
                        if (!state.getFluidState().isEmpty() || tough(level, bp, state)) {
                            continue;
                        }
                        boolean flown = false;
                        if (fly && Math.floorMod(bp.hashCode() + now, FLY_EVERY) == 0) {
                            Vec3 out = c.subtract(p);
                            Vec3 side = out.subtract(dir.scale(out.dot(dir)));
                            side = side.lengthSqr() < 1.0E-4 ? Vec3.ZERO : side.normalize();
                            Vec3 v = dir.scale(0.5 + 0.5 * BlocosVoando.random()).add(side.scale(0.25 + 0.35 * BlocosVoando.random()))
                                    .add(0, 0.2 + 0.3 * BlocosVoando.random(), 0);
                            flown = BlocosVoando.tear(level, bp, state, v);
                        }
                        if (!flown) {
                            BlockBreakFx.erase(level, bp, state, FLAGS);
                        }
                        if (level.getBlockState(bp).isAir()) {
                            broken++;
                        }
                    }
                }
            }
        }
        spent[0] += broken;
        worldLeft -= broken;
    }

    // Whether someone the beam can hurt stands on the line before the wall.
    private static boolean anyoneBefore(ServerLevel level, Vec3 from, Vec3 wall, double radius, LivingEntity caster) {
        return !level.getEntitiesOfClass(LivingEntity.class, new AABB(from, wall).inflate(radius), e -> {
            if (e == caster || !e.isAlive() || !Combat.isTarget(e, caster)) {
                return false;
            }
            AABB box = e.getBoundingBox().inflate(radius);
            return box.contains(from) || box.clip(from, wall).isPresent();
        }).isEmpty();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        SPENT.remove(caster.getUUID());
    }
}
