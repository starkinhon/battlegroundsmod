// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.starkinhon.battlegroundsmod.boss.BossRules;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.command.BossCommand;
import com.starkinhon.battlegroundsmod.command.SoulCommand;
import com.starkinhon.battlegroundsmod.fx.ModParticles;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.fight.FightRod;
import com.starkinhon.battlegroundsmod.power.PowerEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(BattlegroundsMod.MODID)
public class BattlegroundsMod {
    public static final String MODID = "soulsbattlegrounds";
    public static final Logger LOGGER = LogUtils.getLogger();

    // Registers for everything the mod adds. New items, blocks, etc. go here.
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // The creative tabs themselves live in ModCreativeTabs.

    public BattlegroundsMod(IEventBus modEventBus, ModContainer modContainer) {
        raiseHealthCap();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModPayloads::register);
        modEventBus.addListener(ModEntities::onAttributes);
        modEventBus.addListener(ModEntities::onSpawnPlacements);

        ModBlocks.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.init();
        ModCreativeTabs.init();
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        com.starkinhon.battlegroundsmod.world.ModWorldgen.register(modEventBus);
        com.starkinhon.battlegroundsmod.world.RareChestWeapons.register(modEventBus);

        BossRules.init();
        com.starkinhon.battlegroundsmod.combat.clash.Clash.init();
        com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.init();
        com.starkinhon.battlegroundsmod.power.powers.MoonDemon.init();
        BlockRules.init();
        com.starkinhon.battlegroundsmod.combat.Hurl.init();
        com.starkinhon.battlegroundsmod.combat.BlocosVoando.init();
        com.starkinhon.battlegroundsmod.boss.BossFlightLock.init();
        com.starkinhon.battlegroundsmod.combat.TickBatch.register();
        PowerEvents.register();
        com.starkinhon.battlegroundsmod.power.powers.bills.Esfera.register();
        com.starkinhon.battlegroundsmod.combat.Blood.register();
        com.starkinhon.battlegroundsmod.power.Progression.register();
        com.starkinhon.battlegroundsmod.power.WorldOrigin.register();
        com.starkinhon.battlegroundsmod.power.Achievements.register();
        com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.register();
        com.starkinhon.battlegroundsmod.challenge.Universes.register();
        com.starkinhon.battlegroundsmod.universe.DragonBallWorld.register();
        com.starkinhon.battlegroundsmod.boss.WorldBossLeash.register();
        com.starkinhon.battlegroundsmod.item.ScouterItem.register();
        com.starkinhon.battlegroundsmod.universe.CapsuleHouses.register();
        com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.register();
        com.starkinhon.battlegroundsmod.universe.namek.Incursao.register();
        com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.register();
        com.starkinhon.battlegroundsmod.item.KeptOnDeath.register();
        com.starkinhon.battlegroundsmod.universe.DbQuests.register();
        com.starkinhon.battlegroundsmod.universe.Flight.register();
        com.starkinhon.battlegroundsmod.combat.AirFight.register();
        com.starkinhon.battlegroundsmod.boss.AirCombat.register();
        com.starkinhon.battlegroundsmod.universe.SkyPassers.register();
        com.starkinhon.battlegroundsmod.universe.NarutoWorld.register();
        com.starkinhon.battlegroundsmod.universe.SageMode.register();
        com.starkinhon.battlegroundsmod.universe.EnergyControl.register();
        com.starkinhon.battlegroundsmod.universe.MasterTraining.register();
        com.starkinhon.battlegroundsmod.universe.KaiohTraining.register();
        com.starkinhon.battlegroundsmod.npc.NpcGuard.register();
        com.starkinhon.battlegroundsmod.universe.UniverseSpawns.register();
        com.starkinhon.battlegroundsmod.npc.PedestreCrowd.register();
        com.starkinhon.battlegroundsmod.animal.naruto.NarutoMob.register();
        com.starkinhon.battlegroundsmod.animal.jjmob.JjMob.registerJj();
        com.starkinhon.battlegroundsmod.animal.dbmob.DbMobMoves.register();
        com.starkinhon.battlegroundsmod.universe.UniverseBiomes.register();
        com.starkinhon.battlegroundsmod.universe.RoamingSouls.register();
        com.starkinhon.battlegroundsmod.world.MapBorder.register();
        com.starkinhon.battlegroundsmod.world.MapPlaces.register();
        com.starkinhon.battlegroundsmod.world.TimeChamber.register();
        com.starkinhon.battlegroundsmod.universe.JujutsuWorld.register();
        com.starkinhon.battlegroundsmod.world.ColoniaDomeSync.register();
        com.starkinhon.battlegroundsmod.power.powers.sub.SubHud.register();
        com.starkinhon.battlegroundsmod.power.PressAgain.register();
        com.starkinhon.battlegroundsmod.universe.ReverseCurse.register();
        com.starkinhon.battlegroundsmod.universe.NichirinWounds.register();
        com.starkinhon.battlegroundsmod.item.SoulCandyItem.register();
        FightRod.register();
        com.starkinhon.battlegroundsmod.fight.Pacific.register();
        com.starkinhon.battlegroundsmod.fight.TeamFight.register();
        com.starkinhon.battlegroundsmod.combat.Freeze.register();
        com.starkinhon.battlegroundsmod.combat.Hover.register();
        com.starkinhon.battlegroundsmod.combat.Hurl.register();
        com.starkinhon.battlegroundsmod.combat.ServerReset.register();
        com.starkinhon.battlegroundsmod.power.powers.makima.MakimaEvents.register();
        com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra.register();
        com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Gilgamesh.register();
        com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.register();
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.combat.DamageDebug::command);
        SoulCommand.addSubcommand(BossCommand::boss);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.power.Progression::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.power.SoulSync::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.challenge.ChallengeArenas::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.challenge.X1::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.challenge.Torneio::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.universe.DragonBallWorld::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.universe.namek.Incursao::command);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.universe.DragonBallWorld::ballsCommand);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.command.StaminaCommand::build);
        SoulCommand.addSubcommand(com.starkinhon.battlegroundsmod.domain.MalevolentShrine::command);
        NeoForge.EVENT_BUS.addListener(SoulCommand::register);
        NeoForge.EVENT_BUS.addListener(com.starkinhon.battlegroundsmod.boss.SoulCeremony::onPickup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Battlegrounds Mod carregado! (c) 2026 Stark e Claude - All Rights Reserved.");
        event.enqueueWork(com.starkinhon.battlegroundsmod.world.DragonRegion::register);
        event.enqueueWork(com.starkinhon.battlegroundsmod.world.NarutoRegion::register);
        event.enqueueWork(com.starkinhon.battlegroundsmod.world.JujutsuRegion::register);
    }

    // Max health past vanilla's 1024 (the attribute clamps to it on both sides): the tiers go up to 1800 (padrao.tiers.json) and
    // a boss in a group fight to several times its own life. Runs on the client too, which clamps the synced value as well.
    public static final double MAX_HEALTH_CAP = 100000;

    private static void raiseHealthCap() {
        if (net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()
                instanceof net.minecraft.world.entity.ai.attributes.RangedAttribute ranged) {
            ((com.starkinhon.battlegroundsmod.mixin.RangedAttributeAccessor) ranged).battlegrounds$setMaxValue(MAX_HEALTH_CAP);
        }
    }
}
