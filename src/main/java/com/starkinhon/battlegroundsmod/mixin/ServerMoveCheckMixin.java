// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.starkinhon.battlegroundsmod.ModAttachments;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

// Vanilla's "moved too quickly!" check pulls a player back to where the server last had them when their client moves
// them more than about 10 blocks between two packets. The host of a LAN world is never checked, so only the friends who
// join felt it (Stark 2026-11-30, a LAN friend: "no meio da luta começa a ter um atraso, aí o jogo só volta do nada";
// the host's log had him pulled back 26 times in one evening, most of them in the fights). The souls' dashes, launches,
// throws and teleports move bodies much faster than that on purpose, so a player with a soul gets the host's treatment.
// Players without a soul are still checked as in vanilla.
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerMoveCheckMixin {
    @Redirect(method = "handleMovePlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isSingleplayerOwner()Z"))
    private boolean soulsbattlegrounds$soulsMoveFast(ServerGamePacketListenerImpl self) {
        ServerPlayer player = self.player;
        // what vanilla's isSingleplayerOwner() answers
        if (player.server.isSingleplayerOwner(player.getGameProfile())) {
            return true;
        }
        String power = player.getData(ModAttachments.POWER).power;
        return power != null && !power.isEmpty();
    }

    // Vanilla's "floating too long" kick: on a dedicated server without allow-flight (the default), a player who stays
    // off the ground for 4 s without mayfly is disconnected ("Flying is not enabled on this server"). The souls hang
    // people in the air on purpose (Izanami, charges, launches, air combat), so the rule-of-thumb is the same as above:
    // a player with a soul counts as if the server allowed flight. LAN and single player already allow it.
    // Found in the pre-CurseForge test round (2026-12-03): Madara's Shift+X kicked the player off a dedicated server.
    @Redirect(method = "handleMovePlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;isFlightAllowed()Z"))
    private boolean soulsbattlegrounds$soulsMayFloat(MinecraftServer server) {
        if (server.isFlightAllowed()) {
            return true;
        }
        String power = ((ServerGamePacketListenerImpl) (Object) this).player.getData(ModAttachments.POWER).power;
        return power != null && !power.isEmpty();
    }
}
