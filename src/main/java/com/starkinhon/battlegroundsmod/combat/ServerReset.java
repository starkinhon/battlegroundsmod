// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// Static state of the moves that PowerEvents.onServerStopped did not clear. In single player the game keeps running
// between worlds, so those maps carried the old world over: timed states stored as the old world's game time (a SubAlma
// state set at tick 2,000,000 stayed "on" in a newer world until it got there), and the old entities and levels themselves
// (memory held for good).
public final class ServerReset {
    private ServerReset() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ServerReset::onStopped);
    }

    private static void onStopped(ServerStoppedEvent event) {
        com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.hashirama.Hashirama.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.freezaboss.FreezaTotal.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzShip.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.toji.TojiHunt.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Kakashi.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Naruto.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Sasuke.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon.resetStatics();
        com.starkinhon.battlegroundsmod.animal.dbmob.DbMobMoves.resetStatics();
        com.starkinhon.battlegroundsmod.animal.jjmob.JjMob.resetJj();
        com.starkinhon.battlegroundsmod.power.powers.gojo.Azul.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Gilgamesh.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.pain.Bansho.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.pain.Chibaku.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.pain.Preta.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.shigaraki.Decay.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.shigaraki.Esfarelar.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.opm.OpmSerious.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.SubDefense.clear();
        com.starkinhon.battlegroundsmod.power.powers.makima.Corrente.clear();
        com.starkinhon.battlegroundsmod.power.powers.makima.Puppets.clear();
        com.starkinhon.battlegroundsmod.power.powers.makima.Ratos.clear();
        com.starkinhon.battlegroundsmod.power.powers.makima.Ritual.clear();
        RepeatHits.resetStatics();
        AirFight.resetStatics();
        com.starkinhon.battlegroundsmod.universe.Flight.resetStatics();
        com.starkinhon.battlegroundsmod.boss.BossFlightLock.resetStatics();
        com.starkinhon.battlegroundsmod.movement.SuperJump.resetStatics();
        com.starkinhon.battlegroundsmod.universe.SkyPassers.resetStatics();
        com.starkinhon.battlegroundsmod.universe.StructureMissions.resetStatics();
        com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.resetStatics();
        com.starkinhon.battlegroundsmod.universe.namek.Incursao.resetStatics();
        com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.resetStatics();
        com.starkinhon.battlegroundsmod.universe.DbActivities.resetStatics();
        com.starkinhon.battlegroundsmod.universe.NarutoActivities.resetStatics();
        com.starkinhon.battlegroundsmod.universe.JujutsuActivities.resetStatics();
        com.starkinhon.battlegroundsmod.universe.UniverseBiomes.resetStatics();
        com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.resetStatics();
        com.starkinhon.battlegroundsmod.challenge.X1.resetStatics();
        com.starkinhon.battlegroundsmod.challenge.Torneio.resetStatics();
        com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku.resetStatics();
        com.starkinhon.battlegroundsmod.world.TimeChamber.resetStatics();
        com.starkinhon.battlegroundsmod.universe.KaiohTraining.resetStatics();
        com.starkinhon.battlegroundsmod.universe.GuidedPath.resetStatics();
        com.starkinhon.battlegroundsmod.world.ColoniaDomeSync.resetStatics();
        com.starkinhon.battlegroundsmod.universe.EnergyControl.resetStatics();
    }
}
