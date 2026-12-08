package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.port.Att;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

// Port 1.20.1: os attachments (na memória) vão pro NBT persistente antes de qualquer entidade ser salva.
@Mixin(Entity.class)
public abstract class PortEntityMixin {
    @Inject(method = "saveWithoutId", at = @At("HEAD"))
    private void soulsbattlegrounds$attachments(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        Att.save((Entity) (Object) this);
    }
}
