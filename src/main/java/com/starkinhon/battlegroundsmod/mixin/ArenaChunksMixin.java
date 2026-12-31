// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;

// How the map goes to whoever is only waiting to enter an arena.
// A guest: the game sends it slowly to a slow connection (about a seventh of what it can take), so playing goes on meanwhile. They
// have nothing else to receive, so it comes at a steady pace (Stark 2026-12-30, LAN).
// The host: the game hands over all of it at once, some 600 chunks in one frame (about 100 ms on Stark's PC, 2026-12-31). It comes in
// parts, the nearest first, all of it in half a second.
@Mixin(PlayerChunkSender.class)
public abstract class ArenaChunksMixin {
    @Unique
    private static final float SOULSBATTLEGROUNDS$ARRIVING = 4f;
    @Unique
    private static final float SOULSBATTLEGROUNDS$HOST = 64f;
    // parts the host has not answered yet: more than this and they would pile up in one frame again
    @Unique
    private static final int SOULSBATTLEGROUNDS$AHEAD = 2;
    @Unique
    private static final long SOULSBATTLEGROUNDS$REST = 40;

    @Shadow
    @Final
    private boolean memoryConnection;
    @Shadow
    private float desiredChunksPerTick;
    @Shadow
    private int unacknowledgedBatches;
    @Unique
    private boolean soulsbattlegrounds$arriving;
    @Unique
    private long soulsbattlegrounds$last;

    @Inject(method = "sendNextChunks", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$arriving(ServerPlayer player, CallbackInfo ci) {
        this.soulsbattlegrounds$arriving = ChallengeArenas.arriving(player);
        if (!this.soulsbattlegrounds$arriving) {
            return;
        }
        if (this.memoryConnection) {
            // (by the clock too: a server making up for lost ticks runs several at once)
            long now = net.minecraft.Util.getMillis();
            if (this.unacknowledgedBatches >= SOULSBATTLEGROUNDS$AHEAD || now - this.soulsbattlegrounds$last < SOULSBATTLEGROUNDS$REST) {
                ci.cancel();
                return;
            }
            this.soulsbattlegrounds$last = now;
        }
        this.desiredChunksPerTick = Math.max(this.desiredChunksPerTick, this.memoryConnection ? SOULSBATTLEGROUNDS$HOST : SOULSBATTLEGROUNDS$ARRIVING);
    }

    @ModifyExpressionValue(method = "collectChunksToSend", require = 0, at = @At(value = "FIELD",
            target = "Lnet/minecraft/server/network/PlayerChunkSender;memoryConnection:Z"))
    private boolean soulsbattlegrounds$inParts(boolean all) {
        return all && !this.soulsbattlegrounds$arriving;
    }
}
