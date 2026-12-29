// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.client.fx.SwordFx;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwBody;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;


import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.neoforge.client.event.RenderHandEvent;

// While a hand-made keyframe animation plays (SkillAnimations), the first person hands show the same arms as the
// third person body instead of the vanilla hand: each arm is drawn where it really is, seen from the eyes. So an arm
// the animation raises in front of the face shows up there, and one hanging at the side stays out of view.
public final class FirstPersonAnimation {
    // PlayerRenderer scales the model by 0.9375; its neck (model y 0) then sits 1.501 * 0.9375 blocks up, under the
    // eyes at 1.62.
    private static final float SCALE = 0.9375f;
    private static final float NECK_BELOW_EYES = 1.62f - 1.501f * SCALE;

    private FirstPersonAnimation() {
    }

    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.player instanceof AbstractClientPlayer player)) {
            return;
        }
        // Sukuna's domain: no arm over the black, the eyes and the pink of the fast version (test 2026-11-09).
        // The combat flight's camera (AirFightClient) sits behind the shoulder even in first person: the
        // first-person arm would hang in front of it (Stark 2026-11-19, intro's desert).
        // Luffy in a Gear 5 move: his arms are the rubber ones, out there in the world.
        if (com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.hidesHud() || com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.cutscene() || AirFightClient.active()
                || com.starkinhon.battlegroundsmod.client.fx.ult.G5Cena.usa(player.getId())) {
            event.setCanceled(true);
            return;
        }
        float partial = event.getPartialTick();
        float age = player.tickCount + partial;
        // Kokushibo's sword resting in its sheath though selected (out of combat mode): nothing in the hand.
        boolean hidden = event.getHand() == InteractionHand.MAIN_HAND
                && com.starkinhon.battlegroundsmod.client.outfit.KokushiboSheathLayer.hidesHand(player);
        if (hidden && !SkillAnimations.keyframed(player, age)) {
            event.setCanceled(true);
            return;
        }
        // Jinwoo's daggers are drawn by client/fx/jw/JwBody, one in each hand: each arm comes up to its own.
        boolean daggers = player.getMainHandItem().is(com.starkinhon.battlegroundsmod.ModItems.JINWOO_DAGGERS.get())
                && com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.is(player);
        if (daggers && !player.isInvisible() && !SkillAnimations.keyframed(player, age)
                && mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer) {
            event.setCanceled(true);
            if (JwBody.smoke(player) < 1) {
                daggerArm(event, player, renderer, partial);
            } else if (event.getHand() == InteractionHand.MAIN_HAND && !com.starkinhon.battlegroundsmod.client.fx.jw.JwBolso.busy(player)) {
                bareArm(event, player, renderer);
            }
            return;
        }
        if (!SkillAnimations.keyframed(player, age)
                || !(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        event.setCanceled(true);
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        ResourceLocation skin = player.getSkin().texture();
        MultiBufferSource buffers = event.getMultiBufferSource();
        // With Customizable Player Models: the player's CPM arm and skin, not the vanilla skin (Stark 2026-11-26). Bound
        // before the parts are read: CPM swaps them for its own while bound.
        com.starkinhon.battlegroundsmod.client.compat.CpmCompat.Bound cpm = com.starkinhon.battlegroundsmod.client.compat.CpmCompat.bind(model,
                player, skin, buffers, RenderType::entityTranslucent);
        try {
            draw(event, player, model, cpm, skin, buffers, age, partial, hidden || daggers, daggers, mc);
        } finally {
            if (cpm != null) {
                cpm.end();
            }
        }
    }

    // Where the arms were last drawn in a move with keyframes, from the eye, turned as in HandTrack.held: right, left.
    private static final Matrix4f[] ARMS = new Matrix4f[2];
    private static final long[] SEEN = new long[2];

    public static Matrix4f arm(boolean right) {
        int i = right ? 0 : 1;
        return ARMS[i] == null || net.minecraft.Util.getMillis() - SEEN[i] > 60 ? null : new Matrix4f(ARMS[i]);
    }

    // The hands are always drawn with the same lens, the daggers with the world's.
    private static void asTheWorld(PoseStack pose) {
        float r = JwBody.lens / RenderSystem.getProjectionMatrix().m11();
        pose.scale(r, r, 1);
    }

    // The arm from below up to the grip of its dagger, the fist closed round it.
    private static void daggerArm(RenderHandEvent event, AbstractClientPlayer player, PlayerRenderer renderer, float partial) {
        boolean right = (event.getHand() == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float s = right ? 1 : -1;
        Vector3f grip = JwBody.eyes(player, right, partial).getTranslation(new Vector3f());
        Vector3f y = new Vector3f(grip).sub(s * 1.1f, -1.2f, -.2f).normalize(), z = new Vector3f(y).mul(y.y).sub(0, 1, 0).normalize();
        Matrix3f turn = new Matrix3f(new Vector3f(y).cross(z), y, z);
        ModelPart arm = right ? renderer.getModel().rightArm : renderer.getModel().leftArm;
        boolean slim = player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        asTheWorld(pose);
        pose.translate(0, -JwBody.smoke(player) * .8f, 0);
        pose.translate(grip.x, grip.y, grip.z);
        pose.mulPose(new Quaternionf().setFromNormalized(turn));
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate((s * (slim ? .5f : 1) + s * 5) / 16, -(arm.getInitialPose().y + 9) / 16, 0);
        if (right) {
            renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        pose.popPose();
    }

    // Vanilla's empty hand (ItemInHandRenderer.renderPlayerArm), which it doesn't draw when the hand holds an item.
    private static void bareArm(RenderHandEvent event, AbstractClientPlayer player, PlayerRenderer renderer) {
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        float f = right ? 1 : -1, swing = event.getSwingProgress(), root = Mth.sqrt(swing);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(f * (-.3f * Mth.sin(root * Mth.PI) + .64000005f), .4f * Mth.sin(root * Mth.TWO_PI) - .6f - event.getEquipProgress() * .6f,
                -.4f * Mth.sin(swing * Mth.PI) - .71999997f);
        pose.mulPose(Axis.YP.rotationDegrees(f * 45));
        pose.mulPose(Axis.YP.rotationDegrees(f * Mth.sin(root * Mth.PI) * 70));
        pose.mulPose(Axis.ZP.rotationDegrees(f * Mth.sin(swing * swing * Mth.PI) * -20));
        pose.translate(-f, 3.6f, 3.5f);
        pose.mulPose(Axis.ZP.rotationDegrees(f * 120));
        pose.mulPose(Axis.XP.rotationDegrees(200));
        pose.mulPose(Axis.YP.rotationDegrees(f * -135));
        pose.translate(f * 5.6f, 0, 0);
        if (right) {
            renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        pose.popPose();
    }

    private static void draw(RenderHandEvent event, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
            com.starkinhon.battlegroundsmod.client.compat.CpmCompat.Bound cpm, ResourceLocation skin, MultiBufferSource buffers, float age,
            float partial, boolean hidden, boolean daggers, Minecraft mc) {
        HumanoidArm side = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        model.attackTime = 0;
        model.crouching = false;
        model.swimAmount = 0;
        model.riding = false;
        // A real age makes PlayerModelMixin run the keyframes (age 0 is how vanilla poses its own first person hand).
        model.setupAnim(player, 0, 0, age, 0, 0);
        boolean right = side == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        ModelPart sleeve = right ? model.rightSleeve : model.leftSleeve;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (daggers) {
            asTheWorld(pose);
        }
        // From the camera to the body: the body does not pitch with the view, and may be turned from where the head looks.
        pose.mulPose(Axis.XP.rotationDegrees(player.getViewXRot(partial)));
        float headYaw = Mth.rotLerp(partial, player.yHeadRotO, player.yHeadRot);
        float bodyYaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.wrapDegrees(headYaw - bodyYaw)));
        pose.translate(0, -NECK_BELOW_EYES, 0);
        // Model space has y down and the player's left on +x; the camera has y up and right on +x. Both face -z.
        pose.scale(-SCALE, -SCALE, SCALE);
        if (daggers) {
            ARMS[right ? 0 : 1] = new Matrix4f().rotateX(player.getViewXRot(partial) * Mth.DEG_TO_RAD).rotateY(Mth.wrapDegrees(headYaw - bodyYaw) * Mth.DEG_TO_RAD)
                    .translate(0, -NECK_BELOW_EYES, 0).scale(-SCALE, -SCALE, SCALE).translate(arm.x / 16, arm.y / 16, arm.z / 16)
                    .rotate(new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot)).scale(1 / SCALE, -1 / SCALE, -1 / SCALE);
            SEEN[right ? 0 : 1] = net.minecraft.Util.getMillis();
        }
        int light = event.getPackedLight();
        arm.visible = true;
        arm.render(pose, buffers.getBuffer(cpm != null ? cpm.renderType() : RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        if (player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE)) {
            sleeve.visible = true;
            sleeve.render(pose, buffers.getBuffer(cpm != null ? cpm.renderType() : RenderType.entityTranslucent(skin)), light,
                    OverlayTexture.NO_OVERLAY);
        }
        // What the hand holds (the sword moves / two-handed Playful Cloud), the way the third person body holds it.
        ItemStack held = player.getMainHandItem();
        if (right && event.getHand() == InteractionHand.MAIN_HAND && !held.isEmpty() && !hidden) {
            if (held.getItem() instanceof com.starkinhon.battlegroundsmod.item.PlayfulCloudItem) {
                com.starkinhon.battlegroundsmod.client.outfit.PlayfulCloudRenderer.renderBetweenHands(player, model, pose, buffers, light);
            } else {
                pose.pushPose();
                arm.translateAndRotate(pose);
                toHand(pose, player);
                mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(player, held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false,
                        pose, buffers, light);
                pose.popPose();
                if (SkillAnimations.swordMove(player, age)) {
                    trail(player, arm, held, partial, bodyYaw);
                }
            }
        }
        pose.popPose();
    }

    // ItemInHandLayer's steps from the arm to where the item is drawn, plus the sword move's wrist turn.
    private static void toHand(PoseStack pose, AbstractClientPlayer player) {
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate(1 / 16f, 0.125f, -0.625f);
        float[] wrist = SkillAnimations.wrist(player);
        if (wrist != null) {
            com.starkinhon.battlegroundsmod.client.outfit.KokushiboSwordRenderer.turnWrist(pose, wrist, player.getMainHandItem());
        }
    }

    // In first person the body isn't drawn, so the blade's trail is found here: the same steps the body would be drawn
    // with (LivingEntityRenderer, PlayerRenderer), from the feet.
    private static void trail(AbstractClientPlayer player, ModelPart arm, ItemStack held, float partial, float bodyYaw) {
        PoseStack world = new PoseStack();
        float scale = player.getScale();
        world.scale(scale, scale, scale);
        world.mulPose(Axis.YP.rotationDegrees(180 - bodyYaw));
        world.scale(-1, -1, 1);
        world.scale(SCALE, SCALE, SCALE);
        world.translate(0, -1.501f, 0);
        arm.translateAndRotate(world);
        toHand(world, player);
        SwordFx.atWristFirstPerson(player, held, world, player.getPosition(partial));
    }
}
