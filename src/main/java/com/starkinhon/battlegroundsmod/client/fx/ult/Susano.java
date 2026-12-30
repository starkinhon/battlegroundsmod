// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.SusanooArm;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

// The new paint of the Susanoo's arm (forja/madara-remake/site/golpes/susanoo.js) on the model it always had (SusanooArm): the arm
// itself, the sleeve of chakra round it and the shell of a blow. One mesh of each for everybody, never given back.
final class Susano {
    private static Mesh braco, manto, estouro;

    private Susano() {
    }

    // One blow: where, how wide, how long it lasts, which way it is squeezed or pulled.
    record Pancada(float t0, Vector3f c, float raio, float dura, Vector3f eixo, float puxa, float sem) {
        void desenha(UltAto a) {
            float k = (a.t - t0) / dura;
            if (k <= 0 || k >= 1) {
                return;
            }
            if (estouro == null) {
                estouro = UltGl.ball(18, false);
            }
            a.desenha("madara_estouro", estouro, 0, UltGl.FUNDO, new Vals().set("uEs", raio, k, sem, puxa).set("uCe", c.x, c.y, c.z).set("uEx", eixo.x, eixo.y, eixo.z));
        }
    }

    // forma: how far from the shoulder it has formed (blocks); escudo null = no shield; quanto: how much of the sleeve
    static void desenha(UltAto a, SusanooArm.Pose p, Matrix4f escudo, boolean lamina, float forma, float opaco, float pancada, float quanto) {
        if (forma <= .02f || opaco <= .01f) {
            return;
        }
        if (braco == null) {
            braco = modelo();
            manto = grade(48, 28, 1, (float) Math.PI * 2);
        }
        float[] m = new float[SusanooArm.BONES * 16];
        for (int b = 0; b < SusanooArm.BONES; b++) {
            Matrix4f q = b == SusanooArm.SHIELD ? escudo : b == SusanooArm.BLADE && !lamina ? null : p.bones()[b];
            if (q != null) {
                q.get(m, b * 16);
            }
        }
        Vector3f o = p.shoulder(), c = p.elbow(), u = p.wrist();
        Vals v = new Vals().set("uM", m).set("uOm", o.x, o.y, o.z).set("uInf", 0).set("uSu", forma, opaco, pancada, 0).set("uSoP", 1);
        a.desenha("madara_braco", braco, 0, UltGl.FUNDURA, v);
        a.desenha("madara_braco", braco, 0, UltGl.ALFA, v.set("uSoP", 0));
        if (quanto > .01f) {
            a.desenha("madara_manto", manto, 0, UltGl.ALFA, new Vals().set("uA", o.x, o.y, o.z).set("uB", c.x, c.y, c.z).set("uC", u.x, u.y, u.z).set("uMa", p.scale(), forma, quanto, pancada));
        }
    }

    // Every triangle of the arm with its bone and how far each corner is from the edges that take the light line.
    private static Mesh modelo() {
        int n = SusanooArm.MESH.stream().mapToInt(List::size).sum(), o = 0;
        float[] p = new float[n * 9], g = new float[n * 9], e = new float[n * 9], b = new float[n * 3];
        int[] ix = new int[n * 3];
        for (int bone = 0; bone < SusanooArm.BONES; bone++) {
            for (float[] t : SusanooArm.MESH.get(bone)) {
                Vector3f[] q = {new Vector3f(t[0], t[1], t[2]), new Vector3f(t[3], t[4], t[5]), new Vector3f(t[6], t[7], t[8])};
                float area = new Vector3f(q[1]).sub(q[0]).cross(new Vector3f(q[2]).sub(q[0])).length();
                float[] lado = {q[1].distance(q[2]), q[2].distance(q[0]), q[0].distance(q[1])};
                for (int i = 0; i < 3; i++, o++) {
                    ix[o] = o;
                    b[o] = bone;
                    for (int k = 0; k < 3; k++) {
                        p[o * 3 + k] = q[i].get(k);
                        g[o * 3 + k] = t[9 + k];
                        e[o * 3 + k] = t[12 + k] == 0 ? 9 : k == i ? area / lado[k] : 0;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, g).data(4, 3, e).data(5, 1, b);
    }

    // A sheet of points for the shaders that bend it: x goes to a, y to b.
    static Mesh grade(int nx, int ny, float a, float b) {
        float[] p = new float[(nx + 1) * (ny + 1) * 3];
        int o = 0;
        for (int i = 0; i <= nx; i++) {
            for (int j = 0; j <= ny; j++) {
                p[o++] = i * a / nx;
                p[o++] = j * b / ny;
                o++;
            }
        }
        return new Mesh(malha(nx, ny, 1)).data(0, 3, p);
    }

    static int[] malha(int nx, int ny, int folhas) {
        int[] ix = new int[nx * ny * 6 * folhas];
        int o = 0;
        for (int f = 0; f < folhas; f++) {
            for (int i = 0; i < nx; i++) {
                for (int j = 0; j < ny; j++) {
                    int a = f * (nx + 1) * (ny + 1) + i * (ny + 1) + j;
                    for (int k : new int[] {a, a + ny + 1, a + 1, a + 1, a + ny + 1, a + ny + 2}) {
                        ix[o++] = k;
                    }
                }
            }
        }
        return ix;
    }
}
