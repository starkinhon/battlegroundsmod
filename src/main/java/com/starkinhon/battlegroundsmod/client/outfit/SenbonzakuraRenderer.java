// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.outfit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaEspada;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Custom 3D renderer for Senbonzakura using the baked GLB mesh and Sode no Shirayuki's calibrated hand transforms.
 */
public class SenbonzakuraRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            BattlegroundsMod.MODID, "textures/models/senbonzakura.png");

    private static MeshModel mesh;
    private static boolean broken;

    public SenbonzakuraRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static boolean ready() {
        if (broken) {
            return false;
        }
        if (mesh == null) {
            try {
                mesh = MeshModel.load("senbonzakura");
            } catch (RuntimeException e) {
                broken = true;
                BattlegroundsMod.LOGGER.error("Failed to load senbonzakura mesh", e);
                return false;
            }
        }
        return true;
    }

    public static void toThirdPerson(PoseStack poseStack) {
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90f));
        poseStack.translate(-0.01f, 0.01f, -0.02f);
        poseStack.mulPose(new Quaternionf().rotationYXZ(
                (float) Math.toRadians(91f),
                (float) Math.toRadians(2f),
                (float) Math.toRadians(-8f)));
        poseStack.scale(2f, 2f, 2f);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        if (!ready()) {
            return;
        }
        poseStack.pushPose();
        if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            toThirdPerson(poseStack);
        } else if (context.firstPerson()) {
            poseStack.translate(0.5f, 0.5f, 0.5f);
            poseStack.translate(0.43f, -0.06f, 0.25f);
            poseStack.mulPose(new Quaternionf().rotationYXZ(
                    (float) Math.toRadians(167f),
                    (float) Math.toRadians(-1f),
                    (float) Math.toRadians(94f)));
            poseStack.scale(1.26f, 1.26f, 1.26f);
        } else {
            poseStack.translate(0.5f, 0.5f, 0.5f);
            poseStack.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(45f)));
            poseStack.scale(1.22f, 1.22f, 1.22f);
            poseStack.translate(-0.232f, -0.006f, 0f);
        }
        boolean terceira = context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        float[] como = terceira || context.firstPerson() ? ByakuyaEspada.como(context.firstPerson()) : null;
        if (terceira) {
            ByakuyaEspada.aqui(poseStack);
        }
        if (como == null || como[0] > .999f && como[1] < .01f) {
            mesh.emit(buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), poseStack.last(), light, overlay);
        } else {
            petalas(como, poseStack.last(), buffer, light, overlay);
        }
        poseStack.popPose();
    }

    private static final ResourceLocation BRANCO = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    // where the blade starts and how long it is, in the item's own space, and how slanted the cut through it is
    private static final float GUARDA = .05f, LAMINA = .69f, TORTO = .9f;

    // The sword with its blade coming apart from the point (como: how much of it is left, how much light it is, how white).
    private static void petalas(float[] como, PoseStack.Pose pose, MultiBufferSource buffer, int light, int overlay) {
        float corte = GUARDA + LAMINA * (como[0] * 1.12f - .04f);
        float[] d = mesh.data();
        List<float[]> inteira = new ArrayList<>();
        for (int i = 0; i < d.length; i += 24) {
            apara(d, i, como[0] > .999f ? 9 : corte, inteira);
        }
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (float[] v : inteira) {
            out.addVertex(pose, v[0], v[1], v[2]).setColor(1f, 1f, 1f, 1f).setUv(v[3], v[4]).setOverlay(overlay).setLight(light).setNormal(pose, v[5], v[6], v[7]);
        }
        // light over the blade: all of it while it turns, and always where it is coming apart
        float b = como[2];
        VertexConsumer luz = buffer.getBuffer(RenderType.entityTranslucentEmissive(BRANCO));
        for (int i = 0; i < inteira.size(); i += 4) {
            float x = Math.max(inteira.get(i)[0], Math.max(inteira.get(i + 1)[0], inteira.get(i + 2)[0]));
            if (x < GUARDA + .01f) {
                continue;
            }
            for (int k = 0; k < 4; k++) {
                float[] v = inteira.get(i + k);
                float beira = como[0] > .999f ? 0 : Mth.clamp(1 - (corte - v[0] - v[1] * TORTO) / .12f, 0, 1), al = v[0] < GUARDA ? 0 : Mth.clamp(como[1] * .9f + beira * .95f, 0, 1);
                luz.addVertex(pose, v[0] + v[5] * .002f, v[1] + v[6] * .002f, v[2] + v[7] * .002f).setColor(1f, Mth.lerp(b, .72f, .97f), Mth.lerp(b, .88f, 1), al).setUv(.5f, .5f).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, v[5], v[6], v[7]);
            }
        }
    }

    // The part of a triangle this side of the cut, as quads.
    private static void apara(float[] d, int o, float corte, List<float[]> para) {
        List<float[]> p = new ArrayList<>(4);
        for (int k = 0; k < 3; k++) {
            float[] a = Arrays.copyOfRange(d, o + k * 8, o + k * 8 + 8), b = Arrays.copyOfRange(d, o + (k + 1) % 3 * 8, o + (k + 1) % 3 * 8 + 8);
            float x = corte - a[0] - a[1] * TORTO, y = corte - b[0] - b[1] * TORTO;
            if (x >= 0) {
                p.add(a);
            }
            if (x >= 0 != y >= 0) {
                float[] c = new float[8];
                for (int i = 0; i < 8; i++) {
                    c[i] = a[i] + (b[i] - a[i]) * x / (x - y);
                }
                p.add(c);
            }
        }
        if (p.size() < 3) {
            return;
        }
        for (int k = 0; k < 4; k++) {
            para.add(p.get(Math.min(k, p.size() - 1)));
        }
    }
}
