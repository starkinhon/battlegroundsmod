package com.starkinhon.battlegroundsmod.port;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

// Port 1.20.1: o HolderLookup.Provider que a 1.21 passa pra save/load. Aqui vem do servidor (ou do mundo do cliente).
public final class Regs {
    private Regs() {
    }

    public static HolderLookup.Provider get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.dist.isClient()) {
            RegistryAccess client = ClientRegs.get();
            if (client != null) {
                return client;
            }
        }
        return RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
    }

    private static final class ClientRegs {
        static RegistryAccess get() {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            return mc.level != null ? mc.level.registryAccess() : null;
        }
    }
}
