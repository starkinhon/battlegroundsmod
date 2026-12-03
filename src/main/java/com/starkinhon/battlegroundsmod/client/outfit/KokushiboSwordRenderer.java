// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.outfit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Draws Kokushibo's sword item with the 3D model Stark sent (KokushiboSword.blend, baked to models/mesh/kokushibo_*.bin
// with its own texture). Laid out like AizenSwordRenderer: in hand the fist holds the handle just under the guard, tip
// forward and up in third person; in the inventory, on the ground and in frames it is shrunk to fit, centred. The
// sheath is baked in the same space, so drawing both with no move puts the blade exactly inside it.
public class KokushiboSwordRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/models/kokushibo_sword.png");
    // Sword space: 1 = one pixel of the player model, 0 = the guard, +y the tip.
    public static final float GRIP = -3.6f, BLADE_BASE = 1.2f, TIP = 34.4f, BUTT = -10.6f;
    // Where the fist holds the grip, in the frame ItemInHandLayer draws the held item in (third person display transform
    // and toSword applied to (0, GRIP, 0); tools/espada/guardar.js uses the same). The sword moves turn the wrist about
    // it, so the grip stays in the fist (about the item's own pivot it slid out, Stark 2026-11-07).
    private static final org.joml.Vector3f GRIP_PIVOT = new org.joml.Vector3f(0f, -0.125f, 0.0875f);
    // The same for Minecraft's own swords (item/handheld display, the fist at 3/16, 3/16 of the item square). Aizen's
    // sword used it too until it was held like this one (2026-12-03); now it turns about GRIP_PIVOT.
    private static final float VANILLA_LIFT = 0.2f;
    private static final org.joml.Vector3f AIZEN_GRIP_PIVOT = new org.joml.Vector3f(0f, -0.11994f, 0.09648f);

    // Minecraft's own swords and axes (and other mods' ones, drawn the same way): the item/handheld display is the one
    // Aizen's sword copies and their handle sits where his fist is (3/16, 3/16 of the item square), so they turn about
    // the same point. About the item's own pivot they left the hand in every sword move (Stark, 2026-11-27: "fixa a
    // espada normal do mine na mao do player").
    private static boolean vanillaHandheld(ItemStack stack) {
        net.minecraft.world.item.Item item = stack.getItem();
        return (item instanceof net.minecraft.world.item.SwordItem || item instanceof net.minecraft.world.item.AxeItem)
                && !BattlegroundsMod.MODID.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace());
    }

    // Turns the held item about the wrist by a sword move's wrist angles (SkillAnimations.wrist).
    public static void turnWrist(PoseStack pose, float[] wrist, ItemStack stack) {
        org.joml.Quaternionf turn = new org.joml.Quaternionf().rotationZYX(wrist[2], wrist[1], wrist[0]);
        if (vanillaHandheld(stack)) {
            pose.translate(AIZEN_GRIP_PIVOT.x, AIZEN_GRIP_PIVOT.y, AIZEN_GRIP_PIVOT.z);
            pose.mulPose(turn);
            if (wrist.length > 3) {
                // The common sword moves are baked for Kokushibo's grip (toSword: 0.2 rad up from the item's own
                // diagonal); a vanilla sword sprite lies on that diagonal, so it is lifted the same 0.2 rad (about the
                // hand's x, which is the item's z after the handheld display), fading out with the move.
                pose.mulPose(Axis.XP.rotation(VANILLA_LIFT * wrist[3]));
            }
            pose.translate(-AIZEN_GRIP_PIVOT.x, -AIZEN_GRIP_PIVOT.y, -AIZEN_GRIP_PIVOT.z);
        } else if (isKokushibo(stack)
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.AizenSwordItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.SodeNoShirayukiItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.SenbonzakuraItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.MiwaSwordItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.NobaraHammerItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.NanamiBladeItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.InvertedSpearItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.PlayfulCloudItem
                || stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.NichirinSwordItem
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.KUNAI.get())
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.HIRAISHIN_KUNAI.get())
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.KUSANAGI.get())
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.SHURIKEN.get())
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.KUBIKIRIBOCHO.get())
                || stack.is(com.starkinhon.battlegroundsmod.ModItems.GUNBAI.get())) {
            pose.translate(GRIP_PIVOT.x, GRIP_PIVOT.y, GRIP_PIVOT.z);
            pose.mulPose(turn);
            pose.translate(-GRIP_PIVOT.x, -GRIP_PIVOT.y, -GRIP_PIVOT.z);
        } else {
            pose.mulPose(turn);
        }
    }

    // The stretched sword (H, SwordStretch): the blade stretched to LONG_TIP, three blades branching off it. The same item
    // (Stark, 2026-11-08: one sword, not two).
    public static final float LONG_TIP = 39.4f;

    private static MeshModel katana;
    private static MeshModel katanaLong;
    private static MeshModel saya;
    private static boolean broken;

    public KokushiboSwordRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    // Kokushibo's sword, plain or stretched: its own grip, so it is held and turned its own way.
    public static boolean isKokushibo(ItemStack stack) {
        return stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.KokushiboSwordItem;
    }

    // False once loading or drawing failed: the sword and its sheath stay invisible instead of crashing every frame.
    static boolean ready() {
        if (broken) {
            return false;
        }
        if (katana == null) {
            try {
                katana = MeshModel.load("kokushibo_katana");
                katanaLong = MeshModel.load("kokushibo_katana_long");
                saya = MeshModel.load("kokushibo_saya");
            } catch (RuntimeException e) {
                fail(e);
                return false;
            }
        }
        return true;
    }

    // The meshes, once ready() said true (FleshSheathe bends them).
    static MeshModel katana() {
        return katana;
    }

    static MeshModel katanaLong() {
        return katanaLong;
    }

    static MeshModel saya() {
        return saya;
    }

    static void fail(RuntimeException e) {
        broken = true;
        BattlegroundsMod.LOGGER.error("Drawing Kokushibo's sword failed; it is invisible until the game restarts", e);
    }

    // Blade, guard and handle (and the sheath too when sheathed), in sword space through pose.
    static void emit(PoseStack.Pose pose, MultiBufferSource buffer, int light, int overlay, boolean sword, boolean sheath) {
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        if (sword) {
            katana.emit(out, pose, light, overlay);
        }
        if (sheath) {
            saya.emit(out, pose, light, overlay);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        if (!ready()) {
            return;
        }
        poseStack.pushPose();
        try {
            boolean firstPerson = context.firstPerson();
            boolean thirdPerson = context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            if (firstPerson || thirdPerson) {
                toSword(poseStack, thirdPerson);
            } else {
                poseStack.translate(0.5f, 0.5f, 0.5f);
                toSwordSpace(poseStack, 0.45f, (TIP + BUTT) / 2);
            }
            // Kokushibo's own sword in his hand while H has it stretched (SwordStretch): changing, or long at rest.
            LivingEntity holder = SwordStretch.holder();
            float stretch = holder != null && (firstPerson || thirdPerson)
                    ? SwordStretch.tick(holder, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) : -1;
            if (stretch >= SwordStretch.LENGTH) {
                katanaLong.emit(buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), poseStack.last(), light, overlay);
            } else if (stretch >= 0) {
                float clock = (holder.tickCount + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20f;
                if (!SwordStretch.render(stretch, clock, poseStack.last(), buffer, light)) {
                    katanaLong.emit(buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), poseStack.last(), light, overlay);
                }
            } else {
                emit(poseStack.last(), buffer, light, overlay, true, false);
            }
        } catch (RuntimeException e) {
            fail(e);
        } finally {
            poseStack.popPose();
        }
    }

    // In hand: from the item's 0..1 square (after its display transform) to sword space. Also where
    // client/fx/SwordFx finds the blade.
    // Third person (Stark, 2026-11-07): a bit lower, a bit closer to the body, pointing straight ahead and laid
    // flatter (about 11 degrees up instead of the Aizen sword's 36).
    public static void toSword(PoseStack poseStack, boolean thirdPerson) {
        if (thirdPerson) {
            // The grip in the middle of the fist (Stark, 2026-11-07: it sat off to the side of the hand).
            poseStack.translate(2.825f / 16, 3.084f / 16, 0.5f);
            poseStack.mulPose(Axis.ZP.rotation(-0.2f));
        } else {
            poseStack.translate(3 / 16f, 3 / 16f, 0.5f);
        }
        toSwordSpace(poseStack, thirdPerson ? 1.15f : 1.0f, GRIP);
    }

    private static void toSwordSpace(PoseStack poseStack, float scale, float anchor) {
        poseStack.mulPose(Axis.ZP.rotation((float) -Math.PI / 4));
        poseStack.mulPose(Axis.YP.rotation((float) Math.PI));
        poseStack.scale(scale / 16, scale / 16, scale / 16);
        poseStack.translate(0, -anchor, 0);
    }
}
