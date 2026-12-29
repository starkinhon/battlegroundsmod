// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4fStack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// The World Cutting Slash goes through the clouds as well: a slit along its way that runs ahead with the blade, stays open a
// moment and closes. Nothing is painted on the sky: after the particles and before the game draws its clouds, the slit's shape
// is written into the depth only, so the clouds don't show there (as OpmFx.onRenderLevel does for its hole).
public final class Fresta {
    private static final double ABERTA = 2.6, FECHA = .9;

    // o: under the clouds where it starts; dx, dz: the way it runs; vel: blocks a second.
    private record Corte(double t0, double x, double z, double dx, double dz, double vel) {
    }

    private static final List<Corte> CORTES = new ArrayList<>();

    private Fresta() {
    }

    static void abre(Vec3 o, Vec3 d, double vel) {
        double l = Math.sqrt(d.x * d.x + d.z * d.z);
        if (l > .5) {
            CORTES.add(new Corte(Tinta.agora(), o.x, o.z, d.x / l, d.z / l, vel));
        }
    }

    static void clear() {
        CORTES.clear();
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CORTES.isEmpty()) {
            return;
        }
        double t = Tinta.agora();
        CORTES.removeIf(c -> t - c.t0 > ABERTA + FECHA || t < c.t0 - 60);
        Minecraft mc = Minecraft.getInstance();
        float y = mc.level == null ? Float.NaN : mc.level.effects().getCloudHeight();
        if (CORTES.isEmpty() || Float.isNaN(y) || Minecraft.useShaderTransparency() || !Tinta.on()) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (Corte c : CORTES) {
            double q = t - c.t0, ate = Math.min(700, q * c.vel), meia = (7 + 5 * Tinta.su(q / 2)) * (1 - Tinta.su((q - ABERTA) / FECHA));
            for (double camada : new double[] {y + .2, y + 4.2}) {
                for (double s = 0; s < ate; s += 9) {
                    double e = Math.min(ate, s + 9);
                    ponto(b, c, s, -borda(c, s, 1) * meia, camada, cam);
                    ponto(b, c, s, borda(c, s, 2) * meia, camada, cam);
                    ponto(b, c, e, borda(c, e, 2) * meia, camada, cam);
                    ponto(b, c, e, -borda(c, e, 1) * meia, camada, cam);
                }
            }
        }
        MeshData mesh = b.build();
        if (mesh == null) {
            return;
        }
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.colorMask(false, false, false, false);
        BufferUploader.drawWithShader(mesh);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.enableCull();
        RenderSystem.restoreProjectionMatrix();
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    // Its edges are torn, each side its own way, and it narrows to a point at both ends.
    private static double borda(Corte c, double s, int lado) {
        return (.6 + .55 * Tinta.ha(Math.floor(s / 9 + .5) * 3.7 + lado * 41)) * Math.min(1, s / 60 + .1);
    }

    private static void ponto(BufferBuilder b, Corte c, double s, double lado, double y, Vec3 cam) {
        b.addVertex((float) (c.x + c.dx * s - c.dz * lado - cam.x), (float) (y - cam.y), (float) (c.z + c.dz * s + c.dx * lado - cam.z));
    }
}
