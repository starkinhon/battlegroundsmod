// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;

// The moment the server sends an entity's speed to the clients (hurtMarked: a blow, a push, a launch), before the
// packet goes: a player thrown hard by a blow of the mod starts breaking the blocks in their way (combat/Hurl). Every
// throw of every move goes through here, whichever way it set the speed.
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void soulsbattlegrounds$beforeMotion(CallbackInfo ci) {
        if (this.entity.hurtMarked && this.entity instanceof net.minecraft.server.level.ServerPlayer) {
            com.starkinhon.battlegroundsmod.combat.Hurl.onMotion(this.entity);
        }
    }
}
