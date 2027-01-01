// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.world.Loaded;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

// How far every spot around is from one, on foot: through doors, up and down stairs, a step up or a small drop. The missions of the
// Jujutsu structures use it for the trail to follow and to put their curses only where the player can get to (so none of them is
// ever out of reach), and the test that plays them walks by it.
public final class JjTrilha {
    private final Long2IntOpenHashMap steps = new Long2IntOpenHashMap();
    private final List<BlockPos> order = new ArrayList<>();

    private JjTrilha() {
        steps.defaultReturnValue(-1);
    }

    // From a spot outwards, at most so many blocks away in a straight line and so many spots.
    public static JjTrilha from(ServerLevel level, BlockPos goal, int reach, int most) {
        JjTrilha t = new JjTrilha();
        BlockPos start = stand(level, goal);
        if (start == null) {
            return t;
        }
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        t.add(start, 0, queue);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty() && t.steps.size() < most) {
            long at = queue.dequeueLong();
            int x = BlockPos.getX(at), y = BlockPos.getY(at), z = BlockPos.getZ(at), d = t.steps.get(at);
            for (int i = 0; i < 4; i++) {
                int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
                if (Math.abs(nx - goal.getX()) > reach || Math.abs(nz - goal.getZ()) > reach || !Loaded.at(level, nx, nz)) {
                    continue;
                }
                // who walks from there to here: a step up at the most, or a drop that does not hurt
                for (int dy = -1; dy <= 3; dy++) {
                    p.set(nx, y + dy, nz);
                    if (t.steps.get(p.asLong()) < 0 && stands(level, p) && free(level, x, y, z, nx, y + dy, nz)) {
                        t.add(p.immutable(), d + 1, queue);
                    }
                }
            }
        }
        return t;
    }

    private void add(BlockPos p, int d, LongArrayFIFOQueue queue) {
        steps.put(p.asLong(), d);
        order.add(p);
        queue.enqueue(p.asLong());
    }

    // Nothing in the way of the head while going from one height to the other.
    private static boolean free(ServerLevel level, int x, int y, int z, int nx, int ny, int nz) {
        int top = Math.max(y, ny) + 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        if (ny < y) {
            return open(level, p.set(nx, top, nz));
        }
        for (int h = y + 2; h <= top; h++) {
            if (!open(level, p.set(x, h, z))) {
                return false;
            }
        }
        return true;
    }

    // Steps left from a spot, -1 when there is no way.
    public int left(BlockPos p) {
        int d = steps.get(p.asLong());
        for (int i = 1; d < 0 && i <= 2; i++) {
            d = steps.get(p.below(i).asLong());
            if (d < 0 && i == 1) {
                d = steps.get(p.above().asLong());
            }
        }
        return d;
    }

    // Every spot it got to, the nearest first.
    public List<BlockPos> spots() {
        return order;
    }

    // The way from a spot to where it all starts (empty when there is none), at most so many steps of it.
    public List<BlockPos> way(BlockPos from, int most) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos at = null;
        for (int dy : new int[] {0, -1, 1, -2}) {
            if (steps.get(from.above(dy).asLong()) >= 0) {
                at = from.above(dy);
                break;
            }
        }
        while (at != null && out.size() < most) {
            out.add(at);
            int d = steps.get(at.asLong());
            BlockPos next = null;
            for (int i = 0; i < 4 && next == null && d > 0; i++) {
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos p = at.offset(i == 0 ? 1 : i == 1 ? -1 : 0, dy, i == 2 ? 1 : i == 3 ? -1 : 0);
                    if (steps.get(p.asLong()) == d - 1) {
                        next = p;
                        break;
                    }
                }
            }
            at = next;
        }
        return out;
    }

    // The nearest spot to stand on, a little up or down of this one or beside it, or null.
    public static BlockPos stand(ServerLevel level, BlockPos p) {
        for (int r = 0; r <= 2; r++) {
            for (int dy = 0; dy <= 3; dy++) {
                for (int s = dy == 0 ? 1 : -1; s <= 1; s += 2) {
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (Math.max(Math.abs(dx), Math.abs(dz)) == r && stands(level, p.offset(dx, dy * s, dz))) {
                                return p.offset(dx, dy * s, dz);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    private static double top(ServerLevel level, BlockPos p, BlockState s) {
        VoxelShape shape = s.getCollisionShape(level, p);
        return shape.isEmpty() ? 0 : shape.max(net.minecraft.core.Direction.Axis.Y);
    }

    private static boolean open(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.getBlock() instanceof DoorBlock || s.getCollisionShape(level, p).isEmpty();
    }

    // Feet here and the head above, on something that holds.
    public static boolean stands(ServerLevel level, BlockPos p) {
        BlockState feet = level.getBlockState(p);
        double low = feet.isAir() || feet.getBlock() instanceof DoorBlock ? 0 : top(level, p, feet);
        if (low > 0.57 || !open(level, p.above())) {
            return false;
        }
        if (low > 0) {
            return true;
        }
        BlockPos down = p.below();
        BlockState s = level.getBlockState(down);
        if (s.isAir() || s.getBlock() instanceof DoorBlock) {
            return false;
        }
        double t = top(level, down, s);
        return t > 0.57 && t <= 1;
    }
}
