package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.port.Props;

import net.minecraft.world.item.Item;

// Port 1.20.1: liga as Item.Properties marcadas (inquebrável, atributos) ao item criado com elas.
@Mixin(Item.class)
public abstract class PortItemMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void soulsbattlegrounds$props(Item.Properties props, CallbackInfo ci) {
        Props.created((Item) (Object) this, props);
    }
}
