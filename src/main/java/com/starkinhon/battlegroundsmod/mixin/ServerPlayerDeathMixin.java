// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

// A dead player stays dead until the respawn. Vanilla's heal() already skips the dead, but setHealth doesn't: a Senzu
// finished after dying (Stark 2026-12-25), a tier gained from a boss that fell right after the player... put the life
// back on the corpse, and then vanilla refuses the respawn (it only takes players with no life). The player was left
// walking around lying down and red, until something rebuilt the body (changing dimension).
// Deaths the mod cancels (Dungeon, Izanami, Vida Eterna, the sparring) never reach the end of die(), so those still heal.
// The respawn makes a new ServerPlayer, with the mark off.
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDeathMixin extends Player {
    @Unique
    private boolean soulsbattlegrounds$died;

    private ServerPlayerDeathMixin(Level level, BlockPos pos, float yRot, GameProfile profile) {
        super(level, pos, yRot, profile);
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void soulsbattlegrounds$markDead(DamageSource cause, CallbackInfo ci) {
        soulsbattlegrounds$died = true;
    }

    @Override
    public void setHealth(float health) {
        if (soulsbattlegrounds$died && health > 0) {
            return;
        }
        super.setHealth(health);
    }
}
