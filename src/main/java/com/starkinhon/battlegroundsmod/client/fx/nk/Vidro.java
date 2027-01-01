// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;

import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.world.phys.Vec3;

// A body that was never there breaking like glass (Kyoka Suigetsu): thick slivers with the colours it had, thrown out from where each was.
final class Vidro {
    // what a Freeza looks like by height: feet to head, in parts of his height
    private static final float[] BRANCO = {.93f, .91f, .95f}, ROXO = {.42f, .22f, .58f}, ROSA = {.80f, .66f, .78f};

    private Vidro() {
    }

    private static float[] cor(double u, double x, double z, Random q) {
        float[] c = u > .88 || u > .62 && u < .74 && Math.abs(x) > .22 || u < .2 && q.nextInt(3) == 0 ? ROXO : u > .42 && u < .6 && q.nextInt(4) == 0 ? ROSA : BRANCO;
        return c;
    }

    // q: seconds since it broke (under 0: the other way, coming together until 0).
    static void quebra(Vec3 at, double yaw, double q, double chao, Vec3 cam, float luz, float[] amb, long semente) {
        double junta = q < 0 ? -q * 1.3 : q, some = q < 0 ? 1 : 1 - su((q - 1.5) / 1);
        if (junta > 2.6 || some <= 0) {
            return;
        }
        var sh = pinta(cam, at, -1, luz, amb);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        Random r = new Random(semente);
        double c = Math.cos(yaw), s = Math.sin(yaw);
        for (int i = 0; i < 130; i++) {
            double u = r.nextDouble(), larga = u > .76 ? .26 : u > .4 ? .42 : .24, lx = (r.nextDouble() - .5) * 2 * larga, lz = (r.nextDouble() - .5) * (u > .76 ? .5 : .28);
            double a = Math.atan2(lx, lz) + (r.nextDouble() - .5) * 1.2, v = 1.2 + r.nextDouble() * 3.8, vy = 1.2 + r.nextDouble() * 3.2;
            double e = (1 - Math.exp(-junta * 1.5)) / 1.5, px = lx + Math.sin(a) * v * e, pz = lz + Math.cos(a) * v * e, py = u * 1.82 + vy * junta - 5.2 * junta * junta;
            double x = at.x + px * c + pz * s, z = at.z - px * s + pz * c, y = at.y + py, piso = chao + .03;
            boolean caido = y < piso;
            double t = .07 + r.nextDouble() * .11, comp = t * (1.1 + r.nextDouble() * 1.2), g = (caido ? 0 : junta) * (3 + r.nextDouble() * 6) + r.nextDouble() * 6;
            lasca(b, x - cam.x, Math.max(piso, y) - cam.y, z - cam.z, t * some, comp * some, .025 * some, caido ? 1.5708 : g, g * .6, r.nextDouble() * 6, cor(u, lx, lz, r));
        }
        solta(b, sh);
    }

    // One sliver: a prism with a pointed end.
    static void lasca(BufferBuilder b, double x, double y, double z, double w, double h, double d, double gx, double gy, double gz, float[] c) {
        Matrix4f m = new Matrix4f().rotateXYZ((float) gx, (float) gy, (float) gz);
        for (int f = 0; f < 6; f++) {
            Vector3f n = m.transformDirection(new Vector3f(NORMAL[f][0], NORMAL[f][1], NORMAL[f][2]));
            for (int i = 0; i < 4; i++) {
                int[] k = CUBO[f][i];
                float ponta = k[1] > 0 ? .12f : 1;
                Vector3f p = m.transformPosition(new Vector3f((float) (k[0] * w / 2 * ponta + (k[1] > 0 ? w * .3 : 0)), (float) (k[1] * h / 2), (float) (k[2] * d / 2)));
                float claro = f == 0 ? 1.12f : 1;
                b.addVertex((float) x + p.x, (float) y + p.y, (float) z + p.z).setUv(.4f, .4f).setColor(Math.min(1, c[0] * claro), Math.min(1, c[1] * claro), Math.min(1, c[2] * claro), .5f)
                        .setNormal(n.x, n.y, n.z);
            }
        }
    }
}
