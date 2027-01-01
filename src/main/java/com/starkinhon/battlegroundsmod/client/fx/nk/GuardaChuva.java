// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.world.phys.Vec3;

// The Sábio dos Sapos' paper umbrella, as big as a tent: a dozen panels of oiled paper over wooden ribs. Under it the rain of the village
// does not know who you are.
final class GuardaChuva {
    static final double RAIO = 5.4;
    private static final int LADOS = 12;
    private static final float[] AMB = {.60f, .60f, .66f}, MADEIRA = {.36f, .22f, .13f};

    private GuardaChuva() {
    }

    // abre: 0 shut, 1 open.
    static void desenha(Vec3 pe, double abre, double t, Vec3 cam, float luz) {
        if (abre <= .01) {
            return;
        }
        var sh = pinta(cam, cam, -1, luz, AMB);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        double x = pe.x - cam.x, y = pe.y - cam.y, z = pe.z - cam.z, r = RAIO * (.06 + .94 * abre), topo = 5.6, cai = mx(4.6, 1.75, abre);
        caixa(b, x, y + topo / 2 + .1, z, .22, topo + .5, .22, MADEIRA, .4);
        caixa(b, x, y + topo + .45, z, .5, .3, .5, new float[] {.16f, .12f, .12f}, .4);
        double giro = t * .12;
        for (int i = 0; i < LADOS; i++) {
            double a0 = giro + i * 6.2832 / LADOS, a1 = giro + (i + 1) * 6.2832 / LADOS, am = (a0 + a1) / 2;
            for (int k = 0; k < 3; k++) {
                double u0 = k / 3., u1 = (k + 1) / 3.;
                float[] c = k == 1 ? new float[] {.93f, .86f, .72f} : (i & 1) == 0 ? new float[] {.78f, .16f, .13f} : new float[] {.68f, .12f, .11f};
                double[][] q = {ponto(a0, u0, r, topo, cai), ponto(a0, u1, r, topo, cai), ponto(a1, u1, r, topo, cai), ponto(a1, u0, r, topo, cai)};
                float nx = (float) (Math.cos(am) * .4), nz = (float) (Math.sin(am) * .4);
                for (int lado = 0; lado < 2; lado++) {
                    float s = lado == 0 ? 1 : -1, tom = lado == 0 ? 1 : .8f;
                    for (int j = 0; j < 4; j++) {
                        double[] v = q[lado == 0 ? j : 3 - j];
                        b.addVertex((float) (x + v[0]), (float) (y + v[1] - lado * .03), (float) (z + v[2])).setUv(.4f, .4f).setColor(c[0] * tom, c[1] * tom, c[2] * tom, .5f).setNormal(nx * s, .9f * s, nz * s);
                    }
                }
            }
            double[] p = ponto(a0, 1, r, topo, cai);
            vara(b, x, y + topo - .1, z, x + p[0], y + p[1] - .06, z + p[2], .07);
            vara(b, x, y + topo - 2.2 - 1.4 * (1 - abre), z, x + p[0] * .55, y + mx(topo, p[1], .55) - .12, z + p[2] * .55, .05);
        }
        solta(b, sh);
    }

    private static double[] ponto(double a, double u, double r, double topo, double cai) {
        return new double[] {Math.cos(a) * r * u, topo - cai * (.35 * u + .65 * u * u), Math.sin(a) * r * u};
    }

    private static void vara(BufferBuilder b, double x0, double y0, double z0, double x1, double y1, double z1, double e) {
        vara(b, x0, y0, z0, x1, y1, z1, e, MADEIRA);
    }

    // A rod between two places (from the camera), e thick to each side.
    static void vara(BufferBuilder b, double x0, double y0, double z0, double x1, double y1, double z1, double e, float[] c) {
        Vec3 d = new Vec3(x1 - x0, y1 - y0, z1 - z0).normalize(), l = new Vec3(0, 1, 0).cross(d).normalize().scale(e), h = d.cross(l);
        Vec3[] o = {l.add(h), l.subtract(h), l.scale(-1).subtract(h), h.subtract(l)};
        for (int i = 0; i < 4; i++) {
            Vec3 a = o[i], d1 = o[(i + 1) % 4], n = a.add(d1).normalize();
            double[][] q = {{x0 + a.x, y0 + a.y, z0 + a.z}, {x0 + d1.x, y0 + d1.y, z0 + d1.z}, {x1 + d1.x, y1 + d1.y, z1 + d1.z}, {x1 + a.x, y1 + a.y, z1 + a.z}};
            for (double[] v : q) {
                b.addVertex((float) v[0], (float) v[1], (float) v[2]).setUv(.4f, .4f).setColor(c[0], c[1], c[2], .5f).setNormal((float) n.x, (float) n.y, (float) n.z);
            }
        }
    }
}
