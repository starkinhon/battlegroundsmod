// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.SkillAnimations;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

// Hooks skill body poses in after the vanilla player pose, then refreshes the outer skin layers to match.
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    // Every player with the same skin type is drawn with one shared model, and Minecraft's own pose never puts back the x
    // and z of the head, body and legs, the side tilt of the head and body, nor the scale of any part. Anything that
    // moved them for one draw and was cut off before putting them back (a skill stopped by a stun, an afterimage, the
    // flight letting go) left the body in pieces for good (Stark 2026-11-28: "o boneco fica com a animação toda
    // quebrada"). So every pose starts from the model's own resting place, whatever the last draw left.
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void soulsbattlegrounds$restPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        com.starkinhon.battlegroundsmod.client.SkillAnimations.rest(model);
        com.starkinhon.battlegroundsmod.client.fx.jw.JwBolso.rest(model);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void soulsbattlegrounds$skillPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        SkillAnimations.apply(entity, model, ageInTicks);
        com.starkinhon.battlegroundsmod.client.FlightPose.apply(entity, model);
        com.starkinhon.battlegroundsmod.client.WallRun.apply(entity, model, ageInTicks);
        com.starkinhon.battlegroundsmod.client.outfit.KokushiboSheathLayer.holdArm(entity, model, ageInTicks);
        com.starkinhon.battlegroundsmod.client.fx.LuffyFx.cpmPose(entity, model, ageInTicks);
        com.starkinhon.battlegroundsmod.client.fx.jw.JwBody.apply(entity, model, ageInTicks);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightSleeve.copyFrom(model.rightArm);
        model.jacket.copyFrom(model.body);
        model.leftPants.copyFrom(model.leftLeg);
        model.rightPants.copyFrom(model.rightLeg);
        // the smear frames of the anime-style poses stretch a part for a tick: the outer layer stretches with it
        soulsbattlegrounds$scale(model.leftSleeve, model.leftArm);
        soulsbattlegrounds$scale(model.rightSleeve, model.rightArm);
        soulsbattlegrounds$scale(model.jacket, model.body);
        soulsbattlegrounds$scale(model.leftPants, model.leftLeg);
        soulsbattlegrounds$scale(model.rightPants, model.rightLeg);
        // where the fists ended up, for effects that burn on them (client/fx/HandTrack)
        com.starkinhon.battlegroundsmod.client.fx.HandTrack.capture(entity, model);
    }

    private static void soulsbattlegrounds$scale(ModelPart layer, ModelPart part) {
        layer.xScale = part.xScale;
        layer.yScale = part.yScale;
        layer.zScale = part.zScale;
    }
}
