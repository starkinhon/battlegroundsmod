// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.fx.SwordFx;
import com.starkinhon.battlegroundsmod.client.outfit.KokushiboSheathLayer;
import com.starkinhon.battlegroundsmod.client.outfit.KokushiboSwordRenderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// The sword moves turn the held sword about the wrist (the "Item" bone of their keyframe animations), which Minecraft's
// arms can't do on their own; and the blade's trail (client/fx/SwordFx) is taken from right here, where it is drawn.
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    // Kokushibo's sword in the right hand is not drawn while it rests in the sheath (out of combat mode), or while
    // KokushiboSheathLayer puts it away; and whatever was just switched to stays out of the hand until the sword is home.
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void soulsbattlegrounds$puttingAway(LivingEntity entity, ItemStack stack, ItemDisplayContext context, HumanoidArm arm,
            PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (arm == HumanoidArm.RIGHT && KokushiboSheathLayer.hidesHand(entity)) {
            ci.cancel();
            return;
        }
        if (com.starkinhon.battlegroundsmod.client.fx.nk.IncursaoScene.maosVazias(entity)) {
            ci.cancel();
            return;
        }
        // Jinwoo's hands are in his pockets
        if (com.starkinhon.battlegroundsmod.client.fx.jw.JwBolso.busy(entity)) {
            ci.cancel();
            return;
        }
        // Lock Playful Cloud's middle section (Staff 2) mathematically between BOTH hands in 3rd person.
        if (stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.PlayfulCloudItem
                && arm == entity.getMainArm()
                && ((ItemInHandLayer<?, ?>) (Object) this).getParentModel() instanceof net.minecraft.client.model.HumanoidModel<?> model) {
            com.starkinhon.battlegroundsmod.client.outfit.PlayfulCloudRenderer.renderBetweenHands(entity, model, pose, buffers, light);
            ci.cancel();
        }
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void soulsbattlegrounds$wrist(LivingEntity entity, ItemStack stack, ItemDisplayContext context, HumanoidArm arm, PoseStack pose,
            MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (arm != HumanoidArm.RIGHT || stack != entity.getMainHandItem()) {
            return;
        }
        float[] wrist = SkillAnimations.wrist(entity);
        if (wrist != null) {
            KokushiboSwordRenderer.turnWrist(pose, wrist, stack);
            SwordFx.atWrist(entity, stack, pose);
        }
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.espada(entity, stack, pose);
    }
}
