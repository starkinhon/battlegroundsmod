// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// Senbonzakura in his hand while its blade is petals: SenbonzakuraRenderer asks how much of it is there and tells where it is.
public final class ByakuyaEspada {
    // the blade in the item's own space: the guard and the point
    private static final float GUARDA = .04f, PONTA = .74f;

    private record Lugar(Vector3f guarda, Vector3f ponta, Vec3 cam, long quando) {
    }

    private static final Map<Integer, Lugar> LUGARES = new HashMap<>();
    // whose body the game is drawing now
    private static int agora = -1;

    private ByakuyaEspada() {
    }

    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        agora = event.isCanceled() ? -1 : event.getEntity().getId();
    }

    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        agora = -1;
    }

    // {how much of the blade, how much light, how white}, or null: just the sword.
    public static float[] como(boolean primeira) {
        Minecraft mc = Minecraft.getInstance();
        int id = primeira ? mc.getCameraEntity() == null ? -1 : mc.getCameraEntity().getId() : agora;
        return id < 0 ? null : UltCena.espada(id);
    }

    // It is being drawn in this body's hand, here.
    public static void aqui(PoseStack pose) {
        if (agora < 0 || !UltCena.temByakuya(agora) || com.starkinhon.battlegroundsmod.client.fx.Aura.redrawing()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Matrix4f m = pose.last().pose();
        if (LUGARES.size() > 64) {
            LUGARES.clear();
        }
        LUGARES.put(agora, new Lugar(m.transformPosition(new Vector3f(GUARDA, 0, 0)), m.transformPosition(new Vector3f(PONTA, 0, 0)), mc.gameRenderer.getMainCamera().getPosition(), mc.level == null ? 0 : mc.level.getGameTime()));
    }

    // A point of his blade in the world, k 0 the guard to 1 the point. null = it wasn't drawn lately
    static Vec3 ponto(int id, float k) {
        Lugar l = LUGARES.get(id);
        Minecraft mc = Minecraft.getInstance();
        if (l == null || mc.level == null || Math.abs(mc.level.getGameTime() - l.quando) > 2) {
            return null;
        }
        return l.cam.add(l.guarda.x + (l.ponta.x - l.guarda.x) * k, l.guarda.y + (l.ponta.y - l.guarda.y) * k, l.guarda.z + (l.ponta.z - l.guarda.z) * k);
    }
}
