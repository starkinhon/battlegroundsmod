// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

// The Corpo bone of the skill animations (KeyframeAnimation.corpo): the whole player leans and shifts around the hips,
// in the body's own facing, before Minecraft draws it. Players through RenderPlayerEvent, the souls from SoulBossRenderer.
public final class CorpoPose {
    // The hips (the model's y 12) above the feet, after Minecraft's 0.9375 scale and 1.501 shift.
    private static final float HIP = (1.501f - 12f / 16f) * 0.9375f;
    private static final float PX = 0.9375f / 16f;
    private static boolean pushed;

    private CorpoPose() {
    }

    public static void onRenderPre(RenderPlayerEvent.Pre event) {
        pushed = push(event.getEntity(), event.getPoseStack(), event.getPartialTick());
    }

    public static void onRenderPost(RenderPlayerEvent.Post event) {
        if (pushed) {
            event.getPoseStack().popPose();
            pushed = false;
        }
    }

    // True when it pushed a pose (pop it after drawing).
    public static boolean push(LivingEntity entity, PoseStack pose, float partial) {
        float[] c = SkillAnimations.corpo(entity, partial);
        if (c == null) {
            return false;
        }
        // Into the body's facing (Minecraft turns the model by 180 - body yaw right after this), turn, and back out.
        float body = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot);
        Quaternionf facing = new Quaternionf().rotateY((float) Math.toRadians(180f - body));
        pose.pushPose();
        pose.translate(0, HIP, 0);
        pose.mulPose(facing);
        pose.translate(c[3] * PX, c[4] * PX, c[5] * PX);
        pose.mulPose(new Quaternionf().rotateZ(c[2]).rotateY(c[1]).rotateX(c[0]));
        pose.mulPose(new Quaternionf(facing).invert());
        pose.translate(0, -HIP, 0);
        return true;
    }
}
