// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

// Solid chains of the incursions: each link is an open ring of iron, turned a quarter from the one before it.
final class Elos {
    private static final Vec3 LONGE = new Vec3(0, -9999, 0);
    private static final float[] AMB = {.60f, .56f, .56f};

    private final BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
    private final ShaderInstance sh;
    private final Vec3 cam;

    Elos(Vec3 cam, float luz) {
        this.cam = cam;
        sh = pinta(cam, LONGE, -1, luz, AMB);
    }

    // From a to c, hanging by so much; only the first part of it (0 to 1) is out. cor: the iron; quente: how red hot it is.
    void corrente(Vec3 a, Vec3 c, double cai, double sai, double t, double tam, double quente) {
        double longe = a.distanceTo(c), passo = tam * .72;
        int n = (int) Math.ceil(longe / passo);
        for (int i = 0; i < n * sai; i++) {
            double u = (i + .5) / n, v = u + .5 / n, w = 4 * cai;
            Vec3 p = ponto(a, c, u, w, t, cai), d = ponto(a, c, v, w, t, cai).subtract(p).normalize();
            float q = (float) quente;
            elo(p, d, (i & 1) * Math.PI / 2 + .4, tam, new float[] {.34f + .5f * q, .33f - .12f * q, .36f - .2f * q});
        }
    }

    private static Vec3 ponto(Vec3 a, Vec3 c, double u, double w, double t, double cai) {
        double treme = Math.sin(u * 9 - t * 7) * .05 * Math.min(1, cai * 3);
        return a.lerp(c, u).add(treme, -w * u * (1 - u), -treme);
    }

    private void elo(Vec3 p, Vec3 d, double gira, double s, float[] c) {
        Vector3f z = new Vector3f((float) d.x, (float) d.y, (float) d.z), x = new Vector3f(0, 1, 0).cross(z);
        if (x.lengthSquared() < 1e-4) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(z).cross(x);
        Matrix4f m = new Matrix4f().translation((float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z)).mul(new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, 0, 0, 0, 1)).rotateZ((float) gira);
        double g = s * .17, l = s * .30;
        barra(m, -l, 0, g, g, s * .8, c);
        barra(m, l, 0, g, g, s * .8, c);
        barra(m, 0, -s * .42, l * 2 - g * .2, g, g, c);
        barra(m, 0, s * .42, l * 2 - g * .2, g, g, c);
    }

    private void barra(Matrix4f m, double x, double z, double w, double h, double d, float[] c) {
        for (int f = 0; f < 6; f++) {
            Vector3f n = m.transformDirection(new Vector3f(NORMAL[f][0], NORMAL[f][1], NORMAL[f][2]));
            for (int i = 0; i < 4; i++) {
                int[] k = CUBO[f][i];
                Vector3f p = m.transformPosition(new Vector3f((float) (x + k[0] * w / 2), (float) (k[1] * h / 2), (float) (z + k[2] * d / 2)));
                b.addVertex(p.x, p.y, p.z).setUv(.4f, .4f).setColor(c[0], c[1], c[2], .5f).setNormal(n.x, n.y, n.z);
            }
        }
    }

    void solta() {
        NkArte.solta(b, sh);
    }
}
