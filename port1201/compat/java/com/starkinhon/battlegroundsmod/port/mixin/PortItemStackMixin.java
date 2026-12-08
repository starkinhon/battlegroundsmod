package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.port.Props;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// Port 1.20.1: itens com DataComponents.UNBREAKABLE na 1.21 não levam dano.
@Mixin(ItemStack.class)
public abstract class PortItemStackMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$unbreakable(CallbackInfoReturnable<Boolean> cir) {
        if (Props.isUnbreakable(getItem())) {
            cir.setReturnValue(false);
        }
    }
}
