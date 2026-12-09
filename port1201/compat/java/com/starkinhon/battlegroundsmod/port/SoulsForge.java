package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

// Port 1.20.1: a entrada do mod no Forge. Na NeoForge o construtor do @Mod recebe o barramento do mod e o
// container; no Forge 47 não, então esta classe pega os dois e cria as classes de entrada da main.
@Mod(BattlegroundsMod.MODID)
public final class SoulsForge {
    public SoulsForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        EventBridge.init(modBus);
        Att.init();
        Net.init(modBus);
        ForeignFight.init();
        PortProgress.init();
        BossReverse.init();
        PortCharge.init();
        new BattlegroundsMod(modBus, container);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Client.init(modBus, container);
        }
    }

    // Separado pra classe de cliente nunca carregar no servidor dedicado.
    private static final class Client {
        static void init(IEventBus modBus, ModContainer container) {
            ClientEventBridge.init(modBus);
            new com.starkinhon.battlegroundsmod.BattlegroundsModClient(modBus, container);
            modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(Srg::check));
        }
    }
}
