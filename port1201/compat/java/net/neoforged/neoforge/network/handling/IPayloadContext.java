package net.neoforged.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;

import net.minecraft.world.entity.player.Player;

// Port 1.20.1: contexto do pacote (ver port.Net).
public interface IPayloadContext {
    Player player();

    CompletableFuture<Void> enqueueWork(Runnable work);
}
