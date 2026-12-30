// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Pieces of the real ground that fly: each with its own block, size and turn, they fall on whatever is under them and shrink away.
final class Voo {
    private static final float MEIA = (float) Math.PI / 2;

    private static final class Peca {
        BlockState bloco;
        Vector3f p, ve, gira;
        float t0, tam, caiu = -1, fica;
        int luz;
    }

    private final List<Peca> pecas = new ArrayList<>();
    private final UltGl.Sorte dado;
    private final float peso;

    Voo(int semente, float peso) {
        dado = new UltGl.Sorte(semente);
        this.peso = peso;
    }

    int quantas() {
        return pecas.size();
    }

    // p, ve: from the attack's anchor, blocks a second. t0: when it goes, in the attack's own time.
    void poe(Vec3 ancora, BlockState bloco, Vector3f p, Vector3f ve, float t0, float tam) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || bloco.isAir() || !bloco.getFluidState().isEmpty()) {
            return;
        }
        Peca q = new Peca();
        q.bloco = bloco;
        q.p = p;
        q.ve = ve;
        q.gira = new Vector3f(vira(), vira(), vira());
        q.t0 = t0;
        q.tam = tam;
        q.fica = 1.2f + 1.6f * dado.f();
        q.luz = LevelRenderer.getLightColor(level, BlockPos.containing(ancora.x + p.x, ancora.y + p.y + 1, ancora.z + p.z));
        pecas.add(q);
    }

    private float vira() {
        return (dado.f() - .5f) * 9;
    }

    void anda(Vec3 ancora, float t, float dt) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        for (Peca q : pecas) {
            if (t < q.t0 || q.caiu >= 0) {
                continue;
            }
            BlockPos onde = BlockPos.containing(ancora.x + q.p.x, ancora.y + q.p.y, ancora.z + q.p.z);
            if (!level.getBlockState(onde).canOcclude()) {
                q.luz = LevelRenderer.getLightColor(level, onde);
            }
            q.ve.y -= peso * dt;
            q.p.add(q.ve.x * dt, q.ve.y * dt, q.ve.z * dt);
            if (q.ve.y < 0) {
                double y = ancora.y + q.p.y - q.tam / 2;
                BlockPos b = BlockPos.containing(ancora.x + q.p.x, y, ancora.z + q.p.z);
                if (level.isLoaded(b) && level.getBlockState(b).blocksMotion()) {
                    q.p.y = (float) (b.getY() + 1 - ancora.y) + q.tam / 2 - .02f;
                    q.caiu = t;
                }
            }
        }
        pecas.removeIf(q -> t - q.t0 > 7 || q.caiu >= 0 && t - q.caiu > q.fica + .5f);
    }

    void desenha(Vec3 ancora, Vec3 cam, float t) {
        if (pecas.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        for (Peca q : pecas) {
            float v = (q.caiu < 0 ? t : q.caiu) - q.t0;
            if (v < 0) {
                continue;
            }
            float s = q.tam * (q.caiu < 0 ? 1 : 1 - UltAto.su((t - q.caiu - q.fica) / .5f));
            // it comes to rest on one of its faces
            float pousa = q.caiu < 0 ? 0 : UltAto.su((t - q.caiu) / .12f);
            pose.pushPose();
            pose.translate(ancora.x + q.p.x - cam.x, ancora.y + q.p.y - cam.y - (q.tam - s) / 2, ancora.z + q.p.z - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(assenta(q.gira.x * v, pousa), assenta(q.gira.y * v, pousa), assenta(q.gira.z * v, pousa)));
            pose.scale(s, s, s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), q.bloco, pose, source, q.luz);
            pose.popPose();
        }
        source.endBatch();
    }

    private static float assenta(float a, float k) {
        return Mth.lerp(k, a, Math.round(a / MEIA) * MEIA);
    }
}
