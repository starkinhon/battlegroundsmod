package com.starkinhon.battlegroundsmod.port;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;

// Port 1.20.1: ParticleType da 1.21 (MapCodec + StreamCodec). O 1.20.1 quer Codec + Deserializer; aqui um vira o outro.
// O conversor troca "new ParticleType<>(x) { MapCodec codec() ... }" por esta classe com mapCodec().
public abstract class ParticleType121<T extends ParticleOptions> extends ParticleType<T> {
    private static final SimpleCommandExceptionType NO_COMMAND = new SimpleCommandExceptionType(
            Component.literal("Particula do Souls: sem forma de comando"));

    @SuppressWarnings({"unchecked", "deprecation"})
    protected ParticleType121(boolean overrideLimiter) {
        super(overrideLimiter, new ParticleOptions.Deserializer<T>() {
            @Override
            public T fromCommand(ParticleType<T> type, StringReader reader) throws CommandSyntaxException {
                throw NO_COMMAND.create();
            }

            @Override
            public T fromNetwork(ParticleType<T> type, FriendlyByteBuf buf) {
                return ((ParticleType121<T>) type).streamCodec().decode(buf);
            }
        });
    }

    public abstract MapCodec<T> mapCodec();

    public abstract StreamCodec<? super FriendlyByteBuf, T> streamCodec();

    @Override
    public Codec<T> codec() {
        return mapCodec().codec();
    }
}
