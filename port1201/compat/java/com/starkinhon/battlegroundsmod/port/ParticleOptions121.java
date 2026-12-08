package com.starkinhon.battlegroundsmod.port;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

// Port 1.20.1: ParticleOptions da 1.21 só têm getType(); o 1.20.1 quer também escrever na rede e em texto.
public interface ParticleOptions121 extends ParticleOptions {
    @Override
    @SuppressWarnings("unchecked")
    default void writeToNetwork(FriendlyByteBuf buf) {
        ((ParticleType121<ParticleOptions121>) getType()).streamCodec().encode(buf, this);
    }

    @Override
    default String writeToString() {
        return String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(getType()));
    }
}
