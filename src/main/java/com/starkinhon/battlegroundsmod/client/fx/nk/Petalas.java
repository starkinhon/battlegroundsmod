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

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

// A thousand blades that look like cherry petals, and the sand that stops them: loose solid pieces, lit as the blocks around.
final class Petalas {
    private static final float[] AMB = {.66f, .62f, .66f};
    private static final float[][] ROSA = {{.98f, .66f, .78f}, {.94f, .52f, .68f}, {1, .80f, .88f}, {.84f, .42f, .60f}}, AREIA = {{.80f, .66f, .44f}, {.72f, .58f, .38f}, {.86f, .74f, .52f}, {.62f, .49f, .31f}};
    private final BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
    private final ShaderInstance sh;
    private final Vec3 cam;

    Petalas(Vec3 cam, float luz) {
        this.cam = cam;
        sh = pinta(cam, cam, -1, luz, AMB);
    }

    void petala(Vec3 p, double tam, double giro, int cor) {
        Matrix4f m = new Matrix4f().rotateXYZ((float) giro, (float) (giro * 1.7 + cor), (float) (giro * .6));
        float s = (float) tam;
        Vector3f[] q = {new Vector3f(-s, 0, 0), new Vector3f(0, s * .18f, -s * .55f), new Vector3f(s, 0, 0), new Vector3f(0, s * .18f, s * .55f)};
        Vector3f n = m.transformDirection(new Vector3f(0, 1, 0));
        float[] c = ROSA[cor & 3];
        for (int lado = 0; lado < 2; lado++) {
            float l = lado == 0 ? 1 : -1;
            for (int i = 0; i < 4; i++) {
                Vector3f v = m.transformPosition(new Vector3f(q[lado == 0 ? i : 3 - i]));
                b.addVertex((float) (p.x - cam.x) + v.x, (float) (p.y - cam.y) + v.y, (float) (p.z - cam.z) + v.z).setUv(.4f, .4f).setColor(c[0], c[1], c[2], .5f).setNormal(n.x * l, Math.abs(n.y) * .6f + .4f, n.z * l);
            }
        }
    }

    void grao(Vec3 p, double tam, double giro, int cor) {
        cubo(b, p.x - cam.x, p.y - cam.y, p.z - cam.z, tam, giro, AREIA[cor & 3]);
    }

    // Petals going round a middle, in a wall as high as alto and as thick as grosso.
    void anel(Vec3 o, double raio, double alto, double grosso, double t, int n, long seed) {
        Random q = new Random(seed);
        for (int i = 0; i < n; i++) {
            double a = r(q) * 6.2832 + t * (1.6 + r(q) * 1.4), y = Math.pow(r(q), 1.3) * alto, d = raio + (r(q) - .5) * grosso + Math.sin(a * 5 + t * 3) * .35;
            petala(o.add(Math.cos(a) * d, y + .15 * Math.sin(t * 4 + i), Math.sin(a) * d), .10 + r(q) * .12, t * (4 + r(q) * 5) + i, i);
        }
    }

    // A river of them along a curve: how much of it has come (0 to 1), and how much has gone by.
    void rio(java.util.function.DoubleFunction<Vec3> onde, double de, double ate, double grosso, double t, int n, long seed) {
        Random q = new Random(seed);
        for (int i = 0; i < n; i++) {
            double u = mx(de, ate, (r(q) + t * .35) % 1), a = r(q) * 6.2832 + t * 3, d = grosso * Math.sqrt(r(q)) * (.5 + .5 * Math.sin(u * 3.14));
            petala(onde.apply(u).add(Math.cos(a) * d, Math.sin(a) * d * .8, Math.sin(a + 1) * d), .11 + r(q) * .13, t * (5 + r(q) * 5) + i, i);
        }
    }

    // A shell of sand around a spot, open at the back of who made it: k 0 down in the ground, 1 whole.
    void cupula(Vec3 o, double raio, double k, double t, long seed) {
        if (k <= .01) {
            return;
        }
        Random q = new Random(seed);
        int voltas = 19;
        for (int i = 0; i < voltas; i++) {
            double alto = (i + .5) / voltas * 1.5, y = Math.sin(alto) * raio, rr = Math.cos(alto) * raio;
            int n = (int) Math.ceil(rr * 6.2832 / .36);
            for (int j = 0; j < n; j++) {
                double a = (j + .5 * (i & 1)) / n * 6.2832, s = .36 + r(q) * .2, falta = r(q), sobe = su((k * 1.5 - i / (double) voltas * .5 - falta * .3) / .6);
                // windows one sees out by
                boolean janela = i >= 3 && i <= 6 && Math.floorMod((int) Math.round(a / 6.2832 * 24), 6) < 2;
                if (sobe <= 0 || janela) {
                    continue;
                }
                grao(o.add(Math.cos(a) * rr, mx(-1.2, y, sobe) + .03 * Math.sin(t * 5 + j), Math.sin(a) * rr), s, a + i * .7 + .1 * Math.sin(t * 2 + j), i * 7 + j);
            }
        }
    }

    // A wall of sand between two places.
    void muro(Vec3 o, double yaw, double largo, double alto, double k, double t, long seed) {
        Random q = new Random(seed);
        Vec3 l = new Vec3(Math.cos(yaw), 0, -Math.sin(yaw)), f = new Vec3(Math.sin(yaw), 0, Math.cos(yaw));
        for (int i = 0; k > .01 && i < 1900; i++) {
            double x = (r(q) - .5) * 2, y = r(q), teto = alto * (1 - .55 * x * x) * k, curva = -1.6 * x * x + .9 * y * y * k;
            grao(o.add(l.scale(x * largo / 2)).add(f.scale(curva + (r(q) - .5) * 1.1)).add(0, y * teto - .2, 0), .14 + r(q) * .26, i + t * .3, i);
        }
    }

    void solta() {
        NkArte.solta(b, sh);
    }
}
