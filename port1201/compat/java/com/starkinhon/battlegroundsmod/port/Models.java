package com.starkinhon.battlegroundsmod.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

// Port 1.20.1: na 1.21 modelos/partes recebem a cor em ARGB int; no 1.20.1 em quatro floats.
public final class Models {
    private Models() {
    }

    public static void renderToBuffer(Model model, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        model.renderToBuffer(pose, out, light, overlay, (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f,
                (argb >>> 24) / 255f);
    }

    public static void render(ModelPart part, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        part.render(pose, out, light, overlay, (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }
}
