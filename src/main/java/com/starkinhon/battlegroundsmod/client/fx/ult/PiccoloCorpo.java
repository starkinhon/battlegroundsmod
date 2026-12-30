// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashSet;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// What Piccolo's moves do to his own body: the arm that stretches is drawn by its act (AtoBraco), and he comes out of a streak when
// he shows up somewhere else (AtoHellzone).
public final class PiccoloCorpo {
    private static final Set<Integer> SEM_BRACO = new HashSet<>(), ESPREMIDOS = new HashSet<>();

    private PiccoloCorpo() {
    }

    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        AtoPiccolo a = UltCena.piccolo(event.getEntity().getId());
        if (a instanceof AtoBraco b && b.esticado() && event.getRenderer().getModel() instanceof HumanoidModel<?> m) {
            m.rightArm.visible = false;
            if (m instanceof PlayerModel<?> p) {
                p.rightSleeve.visible = false;
            }
            SEM_BRACO.add(event.getEntity().getId());
        } else if (a instanceof AtoHellzone h && h.chegou() < 1) {
            float k = 1 - h.chegou();
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.scale(1 - .75f * k, 1 + .5f * k, 1 - .75f * k);
            ESPREMIDOS.add(event.getEntity().getId());
        }
    }

    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        int id = event.getEntity().getId();
        if (SEM_BRACO.remove(id) && event.getRenderer().getModel() instanceof HumanoidModel<?> m) {
            m.rightArm.visible = true;
            if (m instanceof PlayerModel<?> p) {
                p.rightSleeve.visible = true;
            }
        }
        if (ESPREMIDOS.remove(id)) {
            event.getPoseStack().popPose();
        }
    }
}
