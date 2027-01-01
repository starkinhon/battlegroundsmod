// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// The four ways a piece of the remade places can stand (CenaBlocks registers them, tools/mundo/blocos/faz_blocos.py draws them).
public final class PecaBlock {
    // whether a block is one of the props of CenaBlocks
    static boolean is(Block block) {
        return block.getClass().getEnclosingClass() == PecaBlock.class;
    }

    private PecaBlock() {
    }

    // The shape a quarter turn to the right, k times.
    private static VoxelShape turned(VoxelShape shape, int k) {
        VoxelShape out = shape;
        for (int i = 0; i < k; i++) {
            VoxelShape next = Shapes.empty();
            for (AABB b : out.toAabbs()) {
                next = Shapes.or(next, Shapes.create(1 - b.maxZ, b.minY, b.minX, 1 - b.minZ, b.maxY, b.maxX));
            }
            out = next;
        }
        return out;
    }

    public static class Livre extends Block {
        private final VoxelShape shape;

        public Livre(Properties properties, VoxelShape shape) {
            super(properties);
            this.shape = shape;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }

    public static class Lado extends HorizontalDirectionalBlock {
        private static final MapCodec<Lado> CODEC = simpleCodec(p -> new Lado(p, Shapes.block()));
        private final VoxelShape[] shapes = new VoxelShape[4];

        public Lado(Properties properties, VoxelShape north) {
            super(properties);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                shapes[d.get2DDataValue()] = turned(north, (d.get2DDataValue() + 2) % 4);
            }
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        // The front towards whoever places it.
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shapes[state.getValue(FACING).get2DDataValue()];
        }
    }

    public static class Eixo extends RotatedPillarBlock {
        private final VoxelShape alongX;
        private final VoxelShape alongY;
        private final VoxelShape alongZ;

        public Eixo(Properties properties, VoxelShape standing) {
            super(properties);
            AABB b = standing.bounds();
            alongY = standing;
            alongX = Shapes.create(b.minY, b.minX, b.minZ, b.maxY, b.maxX, b.maxZ);
            alongZ = Shapes.create(b.minX, b.minZ, b.minY, b.maxX, b.maxZ, b.maxY);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return switch (state.getValue(AXIS)) {
                case X -> alongX;
                case Z -> alongZ;
                default -> alongY;
            };
        }
    }

    public static class Junta extends Block {
        private static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
        private final VoxelShape[] shapes = new VoxelShape[16];

        public Junta(Properties properties, VoxelShape post, VoxelShape arm) {
            super(properties);
            for (int m = 0; m < 16; m++) {
                VoxelShape s = post;
                for (int k = 0; k < 4; k++) {
                    if ((m >> k & 1) != 0) {
                        s = Shapes.or(s, turned(arm, (k + 2) % 4));
                    }
                }
                shapes[m] = s.optimize();
            }
            BlockState any = stateDefinition.any();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                any = any.setValue(SIDES.get(d), false);
            }
            registerDefaultState(any);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
        }

        private static boolean joins(BlockGetter level, BlockPos pos, BlockState other, Direction to) {
            return other.getBlock() instanceof Junta || !isExceptionForConnection(other) && other.isFaceSturdy(level, pos, to.getOpposite());
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockState state = defaultBlockState();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos at = context.getClickedPos().relative(d);
                state = state.setValue(SIDES.get(d), joins(context.getLevel(), at, context.getLevel().getBlockState(at), d));
            }
            return state;
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction direction, BlockState other, LevelAccessor level, BlockPos pos, BlockPos at) {
            return direction.getAxis().isHorizontal() ? state.setValue(SIDES.get(direction), joins(level, at, other, direction)) : state;
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            BlockState out = state;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                out = out.setValue(SIDES.get(rotation.rotate(d)), state.getValue(SIDES.get(d)));
            }
            return out;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            int m = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                m |= state.getValue(SIDES.get(d)) ? 1 << d.get2DDataValue() : 0;
            }
            return shapes[m];
        }
    }
}
