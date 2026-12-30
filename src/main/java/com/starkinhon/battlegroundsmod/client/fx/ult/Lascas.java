// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Stones that come loose from the ground and rise while an attack is being called, each one in its own time and turn (the
// approved previews). They are pieces of the very blocks under them, drawn into the world before the scene repaints it.
final class Lascas {
    private record Pedra(BlockState bloco, Vec3 de, float nasce, float sobe, float tam, float g0, float g1, float g2, int luz) {
    }

    private final List<Pedra> pedras = new ArrayList<>();

    // Round a point of the ground: how many, how far out, when the first one starts (each later the further it is).
    Lascas(int semente, Vec3 meio, int quantas, float raio, float comeca) {
        this(semente, meio, quantas, raio, comeca, 1, 1);
    }

    // tam, alto: smaller stones that don't go so high (1 = the big attacks')
    Lascas(int semente, Vec3 meio, int quantas, float raio, float comeca, float tam, float alto) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        UltGl.Sorte r = new UltGl.Sorte(semente);
        for (int i = 0; i < quantas; i++) {
            double a = r.d() * 6.283, l = Math.sqrt(r.d()) * raio;
            int x = Mth.floor(meio.x + Math.cos(a) * l), z = Mth.floor(meio.z + Math.sin(a) * l);
            float n = r.f() * 1.6f, h = 1.5f + r.f() * r.f() * 13, s = .18f + r.f() * .5f, g0 = (r.f() - .5f) * 2, g1 = (r.f() - .5f) * 2, g2 = r.f() * 6;
            int y = ClientHeights.noLeaves(level, x, z) - 1;
            BlockPos p = new BlockPos(x, y, z);
            if (Math.abs(y - meio.y) > 24 || !level.isLoaded(p)) {
                continue;
            }
            BlockState b = level.getBlockState(p);
            if (b.isAir() || !b.getFluidState().isEmpty()) {
                continue;
            }
            pedras.add(new Pedra(b, new Vec3(x + .5, y + .5, z + .5), comeca + n * alto + (float) l * .012f, h * alto, s * tam, g0, g1, g2, LevelRenderer.getLightColor(level, p.above())));
        }
    }

    // t: the attack's time; tc: the same, stopped where it was cut; th: since the cut (-1 = not cut)
    void desenha(Vec3 cam, float t, float tc, float th) {
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        float some = th < 0 ? 1 : 1 - UltAto.su((th - .6f) / .6f), cai = th < 0 ? 0 : 10 * th * th;
        for (Pedra o : pedras) {
            float k = tc - o.nasce, s = k <= 0 ? 0 : o.tam * UltAto.su(k / .3f) * some;
            if (s <= .01f) {
                continue;
            }
            float u = UltAto.eo(k / 2.6f, 2), a = t * o.g0 + o.g2;
            double y = Math.max(o.de.y - .3, o.de.y + o.sobe * u + Math.sin(t * 1.4 + o.g2) * .3 * u - cai);
            pose.pushPose();
            pose.translate(o.de.x - cam.x, y - cam.y, o.de.z - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(a, t * o.g1, a * .6f));
            pose.scale(s, s, s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), o.bloco, pose, source, o.luz);
            pose.popPose();
        }
        source.endBatch();
    }
}
