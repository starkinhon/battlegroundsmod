package net.minecraft.network.protocol.common.custom;

import net.minecraft.resources.ResourceLocation;

// Port 1.20.1: o CustomPacketPayload da 1.21, levado pelo canal único do port (com.starkinhon.battlegroundsmod.port.Net).
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}
