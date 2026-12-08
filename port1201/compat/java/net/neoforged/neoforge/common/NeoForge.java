package net.neoforged.neoforge.common;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

// Port 1.20.1: o barramento de eventos do jogo é o do Forge. Os eventos que só existem na NeoForge são
// disparados nele pela ponte (com.starkinhon.battlegroundsmod.port.EventBridge).
public final class NeoForge {
    public static final IEventBus EVENT_BUS = MinecraftForge.EVENT_BUS;

    private NeoForge() {
    }
}
