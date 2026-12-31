// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

// Long looks (an ult's aim, a beam). Level.clip reads every block on the way, and on the server a chunk that isn't loaded is
// generated right there, with everybody waiting (Stark 2026-12-30, LAN: Luffy's giant aiming at the horizon held the tick for it).
// Here the look goes through what isn't loaded as if it were air: nobody sees that far anyway.
public final class Sight {
    private Sight() {
    }

    // Level.clip, without loading anything.
    public static BlockHitResult clip(Level level, ClipContext context) {
        return BlockGetter.traverseBlocks(context.getFrom(), context.getTo(), context, (c, pos) -> {
            if (!level.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
                return null;
            }
            BlockState state = level.getBlockState(pos);
            FluidState fluid = level.getFluidState(pos);
            Vec3 from = c.getFrom(), to = c.getTo();
            BlockHitResult block = level.clipWithInteractionOverride(from, to, pos, c.getBlockShape(state, level, pos), state);
            BlockHitResult water = c.getFluidShape(fluid, level, pos).clip(from, to, pos);
            double a = block == null ? Double.MAX_VALUE : from.distanceToSqr(block.getLocation());
            double b = water == null ? Double.MAX_VALUE : from.distanceToSqr(water.getLocation());
            return a <= b ? block : water;
        }, c -> {
            Vec3 back = c.getFrom().subtract(c.getTo());
            return BlockHitResult.miss(c.getTo(), Direction.getNearest(back.x, back.y, back.z), BlockPos.containing(c.getTo()));
        });
    }
}
