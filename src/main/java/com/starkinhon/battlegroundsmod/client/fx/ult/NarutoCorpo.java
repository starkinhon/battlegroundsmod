// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashSet;
import java.util.Set;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Aura;
import com.starkinhon.battlegroundsmod.client.fx.NrFx;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// What Naruto's moves do to bodies and to the world itself: whoever takes a Rasengan turns like a drill as they fly, the Sage's eyes,
// and the false rock, which is made of the game's own blocks so that nobody tells it from the map.
public final class NarutoCorpo {
    private static final Set<Integer> VIRADOS = new HashSet<>();
    private static final ResourceLocation BRANCO = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final float[] PIGMENTO = {.95f, .36f, .05f}, IRIS = {1, .80f, .10f}, PUPILA = {.10f, .05f, .02f};
    // x, y, z, size, turn and which block: 0 stone, 1 cobblestone, 2 leaves (the page's rock)
    private static final float[][] PEDRA = {{0, .42f, 0, .95f, .2f, 0}, {.42f, .30f, .18f, .68f, .7f, 1}, {-.44f, .26f, .12f, .60f, -.5f, 0}, {.08f, .86f, -.06f, .62f, .5f, 0},
            {-.16f, .30f, -.42f, .64f, 1, 1}, {.34f, .70f, -.20f, .44f, -.3f, 1}, {.62f, .14f, -.30f, .34f, .3f, 0}, {-.66f, .12f, -.20f, .30f, .9f, 1}, {-.20f, 1.14f, -.02f, .30f, .2f, 2},
            {.10f, .16f, .52f, .36f, 1.2f, 0}, {-.40f, .56f, .10f, .26f, .1f, 2}};

    private NarutoCorpo() {
    }

    // ---------- bodies ----------

    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (event.isCanceled()) {
            return;
        }
        Quaternionf gira = UltCena.giraNaruto(e, event.getPartialTick());
        Vector3f treme = UltCena.tremeNaruto(e);
        float fino = UltCena.apertaGaara(e);
        if (gira == null && treme == null && fino >= 1) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (treme != null) {
            pose.translate(treme.x, treme.y, treme.z);
        }
        if (fino < 1) {
            pose.scale(fino, 1, fino);
        }
        if (gira != null) {
            float meio = e.getBbHeight() * .5f;
            pose.translate(0, meio, 0);
            pose.mulPose(gira);
            pose.translate(0, -meio, 0);
        }
        VIRADOS.add(e.getId());
    }

    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        if (VIRADOS.remove(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
    }

    // ---------- the Sage's eyes ----------

    // Is the new look drawing this one's eyes? (Then the old glow over them stays out.)
    public static boolean sabio() {
        return UltCena.freeza();
    }

    // A body is being drawn (AuraEyesLayer): orange paint round the eyes, yellow iris and the toad's lying pupil, on the face itself.
    public static void olhos(LivingEntity e, PoseStack pose, HumanoidModel<?> modelo, MultiBufferSource buffers, int luz) {
        float modo = NrFx.sabio(e.getId());
        AtoSabio a = UltCena.sabio(e.getId());
        float pinta = Math.max(modo, a == null ? 0 : a.pigmento());
        if (pinta < .01f || e.isInvisible() || Aura.redrawing() || !sabio()) {
            return;
        }
        float brilha = a == null ? .5f : a.brilho(), claro = 1 + brilha * .38f;
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(BRANCO));
        pose.pushPose();
        modelo.head.translateAndRotate(pose);
        pose.scale(1 / 16f, -1 / 16f, -1 / 16f);
        // a player's own skin has its eyes one pixel tall and higher up than the souls' skins
        boolean baixo = !(e instanceof AbstractClientPlayer p) || p.getSkin().texture().getNamespace().equals(BattlegroundsMod.MODID);
        for (int s = -1; s <= 1; s += 2) {
            if (baixo) {
                quadro(out, pose, s * 2.2f, 3.28f, 2.5f, .56f, 4.03f, PIGMENTO, 1, pinta, luz);
                quadro(out, pose, s * 3.27f, 2.1f, .54f, 1.9f, 4.03f, PIGMENTO, 1, pinta, luz);
                quadro(out, pose, s * 2.3f, .84f, 1.7f, .32f, 4.03f, PIGMENTO, 1, pinta, luz);
            } else {
                quadro(out, pose, s * 2.2f, 4.22f, 2.4f, .44f, 4.03f, PIGMENTO, 1, pinta, luz);
                quadro(out, pose, s * 3.2f, 3.5f, .4f, 1, 4.03f, PIGMENTO, 1, pinta, luz);
                quadro(out, pose, s * 2.2f, 2.88f, 1.8f, .24f, 4.03f, PIGMENTO, 1, pinta, luz);
            }
            if (modo > .01f) {
                quadro(out, pose, s * 1.72f, baixo ? 1.98f : 3.5f, 1.4f, baixo ? 1.72f : 1, 4.05f, IRIS, claro, modo, LightTexture.FULL_BRIGHT);
                quadro(out, pose, s * 1.72f, baixo ? 1.95f : 3.5f, 1.1f, baixo ? .46f : .3f, 4.07f, PUPILA, 1, modo, LightTexture.FULL_BRIGHT);
            }
        }
        pose.popPose();
    }

    private static void quadro(VertexConsumer out, PoseStack pose, float x, float y, float w, float h, float z, float[] cor, float claro, float al, int luz) {
        PoseStack.Pose p = pose.last();
        for (int i = 0; i < 4; i++) {
            float a = i == 1 || i == 2 ? .5f : -.5f, b = i > 1 ? .5f : -.5f;
            // straight up: the light of the game would darken a face turned from its lamp
            out.addVertex(p.pose(), x + a * w, y + b * h, z).setColor(Math.min(1, cor[0] * claro), Math.min(1, cor[1] * claro), Math.min(1, cor[2] * claro), al).setUv(a + .5f, b + .5f)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(0, 1, 0);
        }
    }

    // ---------- the false rock ----------

    public static void onStage(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || mc.level == null || !UltCena.freeza()) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        UltCena.pedrasNaruto(cam);
        var rochas = NrFx.pedras();
        if (rochas.isEmpty()) {
            return;
        }
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        BlockState[] blocos = {Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)};
        for (Vec3 p : rochas) {
            if (p.distanceToSqr(cam) > 128 * 128) {
                continue;
            }
            int luz = LevelRenderer.getLightColor(mc.level, BlockPos.containing(p.x, p.y + .6, p.z));
            for (int i = 0; i < PEDRA.length; i++) {
                float[] q = PEDRA[i];
                pose.pushPose();
                pose.translate(p.x + q[0] - cam.x, p.y + q[1] - cam.y, p.z + q[2] - cam.z);
                pose.mulPose(new Quaternionf().rotationXYZ(.16f * (float) Math.sin(i * 3), q[4], .14f * (float) Math.cos(i * 5)));
                pose.scale(q[3], q[3], q[3]);
                pose.translate(-.5, -.5, -.5);
                WorldBlocks.single(mc.getBlockRenderer(), blocos[(int) q[5]], pose, source, luz);
                pose.popPose();
            }
        }
        source.endBatch();
    }
}
