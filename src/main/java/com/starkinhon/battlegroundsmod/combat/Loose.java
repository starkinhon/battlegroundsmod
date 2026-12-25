// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.HashMap;
import java.util.Map;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

// Nothing left hanging where a skill broke the ground. The skills take blocks out without neighbour updates (flag 16, so
// a crater of thousands of blocks does not freeze the server), and without them the grass, flowers, torches, vines and
// snow that stood on those blocks stayed in the air (Stark 2026-12-25, Pain's Shinra Tensei: "os ataques nao destroem as
// plantas"). Every block changed that way is noted here; at the end of the server tick whatever touches it and can no
// longer stand goes too, quietly and with no drops, and so on up a tall plant. Shallow water or lava left over a hole
// goes as well (BlockRules.LIQUIDS_GO).
public final class Loose {
    private static final int FLAGS = 2 | 16;
    // noted blocks looked at per tick and level; the rest wait for the next tick
    private static final int PER_TICK = 12000;
    // liquid this deep or less over a broken block goes with it; a deeper lake or the sea stays
    private static final int SHALLOW = 6;
    private static final Direction[] AROUND = Direction.values();

    private static final Map<ServerLevel, LongLinkedOpenHashSet> NOTED = new HashMap<>();

    private Loose() {
    }

    // A block was just taken out or swapped with flag 16.
    public static void note(ServerLevel level, BlockPos pos) {
        NOTED.computeIfAbsent(level, l -> new LongLinkedOpenHashSet()).add(pos.asLong());
    }

    // End of the server tick, after every skill dug.
    public static void flush() {
        if (NOTED.isEmpty()) {
            return;
        }
        NOTED.entrySet().removeIf(e -> {
            sweep(e.getKey(), e.getValue());
            return e.getValue().isEmpty();
        });
    }

    private static void sweep(ServerLevel level, LongLinkedOpenHashSet noted) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(), p = new BlockPos.MutableBlockPos();
        for (int n = 0; n < PER_TICK && !noted.isEmpty(); n++) {
            at.set(noted.removeFirstLong());
            for (Direction side : AROUND) {
                p.setWithOffset(at, side);
                if (!level.hasChunk(p.getX() >> 4, p.getZ() >> 4)) {
                    continue;
                }
                BlockState s = level.getBlockState(p);
                if (s.isAir() || s.getBlock() instanceof LiquidBlock || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0 || stands(level, p, s)) {
                    continue;
                }
                // a water plant leaves its water behind
                if (level.setBlock(p, s.getFluidState().createLegacyBlock(), FLAGS)) {
                    noted.add(p.asLong());
                }
            }
            if (BlockRules.LIQUIDS_GO && level.getBlockState(at).isAir()) {
                puddle(level, at, p);
            }
        }
    }

    private static boolean stands(ServerLevel level, BlockPos p, BlockState s) {
        // the lower half of a tall plant or a door does not mind losing the upper one: only its updates did
        if (s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
                && !level.getBlockState(p.above()).is(s.getBlock())) {
            return false;
        }
        return s.canSurvive(level, p);
    }

    private static void puddle(ServerLevel level, BlockPos hole, BlockPos.MutableBlockPos p) {
        int deep = 0;
        p.setWithOffset(hole, Direction.UP);
        while (deep <= SHALLOW && level.getBlockState(p).getBlock() instanceof LiquidBlock) {
            deep++;
            p.move(Direction.UP);
        }
        if (deep > SHALLOW) {
            return;
        }
        for (int i = 1; i <= deep; i++) {
            BlockRules.dissolve(level, hole.above(i), level.getBlockState(hole.above(i)));
        }
    }

    public static void clear() {
        NOTED.clear();
    }
}
