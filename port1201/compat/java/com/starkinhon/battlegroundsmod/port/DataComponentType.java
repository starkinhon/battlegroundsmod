package com.starkinhon.battlegroundsmod.port;

// Port 1.20.1: só a chave de um componente de item (o 1.20.1 guarda tudo no NBT do ItemStack).
public final class DataComponentType<T> {
    final String name;

    DataComponentType(String name) {
        this.name = name;
    }
}
