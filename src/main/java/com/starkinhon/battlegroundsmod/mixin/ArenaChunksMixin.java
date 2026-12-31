// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;

// The game sends the map slowly to a guest whose connection is slow (about a seventh of what it can take), so playing goes on
// meanwhile. Whoever is only waiting to enter an arena has nothing else to receive: it comes at a steady pace (Stark 2026-12-30, LAN).
@Mixin(PlayerChunkSender.class)
public abstract class ArenaChunksMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final float SOULSBATTLEGROUNDS$ARRIVING = 4f;

    @Shadow
    private float desiredChunksPerTick;

    @Inject(method = "sendNextChunks", at = @At("HEAD"), require = 0)
    private void soulsbattlegrounds$arriving(ServerPlayer player, CallbackInfo ci) {
        if (this.desiredChunksPerTick < SOULSBATTLEGROUNDS$ARRIVING && ChallengeArenas.arriving(player)) {
            this.desiredChunksPerTick = SOULSBATTLEGROUNDS$ARRIVING;
        }
    }
}
