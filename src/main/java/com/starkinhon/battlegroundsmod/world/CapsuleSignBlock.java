// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// The painted CAPSULE CORP. sign, one picture over 12 x 2 blocks: PARTE counts from the top left, row by row (tools/mundo/letreiro.py).
public class CapsuleSignBlock extends Block {
    public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, 23);

    public CapsuleSignBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PARTE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PARTE);
    }
}
