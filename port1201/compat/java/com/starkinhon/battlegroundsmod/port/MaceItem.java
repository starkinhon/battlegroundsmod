package com.starkinhon.battlegroundsmod.port;

import net.minecraft.world.item.Item;

// Port 1.20.1: a maça (Mace) não existe no 1.20.1. Classe vazia só pra "instanceof MaceItem" compilar (nunca é verdade).
public final class MaceItem extends Item {
    private MaceItem(Properties properties) {
        super(properties);
    }
}
