package com.starkinhon.battlegroundsmod.port.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.starkinhon.battlegroundsmod.port.ForeignFight;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.ForgeHooks;

// Port 1.20.1: golpe dos nossos personagens em mob de outro mod (ForeignFight). Pula o LivingAttackEvent (onde o
// JujutsuCraft cancela e troca o golpe), ignora armadura/Resistência/Proteção do alvo e aplica as gamerules de %.
@Mixin(LivingEntity.class)
public abstract class PortForeignFightMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$foreignScale(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (ForeignFight.rescaling == self) {
            return;
        }
        float scaled = ForeignFight.scale(self, source, amount);
        if (scaled == amount) {
            return;
        }
        LivingEntity previous = ForeignFight.rescaling;
        ForeignFight.rescaling = self;
        try {
            cir.setReturnValue(self.hurt(source, scaled));
        } finally {
            ForeignFight.rescaling = previous;
        }
    }

    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/ForgeHooks;onLivingAttack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            remap = false), require = 0)
    private boolean soulsbattlegrounds$foreignAttackEvent(LivingEntity entity, DamageSource source, float amount) {
        if (ForeignFight.skipAttackEvent(entity, source)) {
            return true;
        }
        return ForgeHooks.onLivingAttack(entity, source, amount);
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$foreignArmor(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (ForeignFight.oursOnForeign((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(amount);
        }
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$foreignResistance(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (ForeignFight.oursOnForeign((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(amount);
        }
    }
}
