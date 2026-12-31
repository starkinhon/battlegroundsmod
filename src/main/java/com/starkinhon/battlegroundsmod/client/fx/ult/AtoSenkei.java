// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;

import net.minecraft.world.phys.Vec3;

// V again, Senkei: whole swords of pink light in three rows round the target. They turn their points, draw back and fly, each at its
// own time, until all of them stand in it; then they flower.
final class AtoSenkei extends AtoByakuya {
    private static final float VOA = 1.3f, BATE = 1.85f, FLORESCE = 2.4f;

    private final Lote espadas = lote(ByakuyaPecas.espadas());
    // angle, height, how far, length, how deep
    private final List<float[]> fila = new ArrayList<>();
    private final Vector3f c;
    private boolean bateu, abriu;

    AtoSenkei(int dono, Vec3 pos, double agora) {
        super(SENKEI, dono, pos, null, 23, .55f, 0, false, agora, ROSA);
        Vector3f p = pes();
        rumo(pe.x - p.x, pe.z - p.z);
        c = new Vector3f(pe).add(0, 1.05f, 0);
        float[][] andar = {{20, 1.45f, 3.3f, 1.9f}, {26, 3.45f, 4.2f, 2.1f}, {32, 5.55f, 5.1f, 2.3f}};
        for (int j = 0; j < 3; j++) {
            int n = (int) andar[j][0];
            for (int i = 0; i < n; i++) {
                double a = (i + .3 * (r.d() - .5) + j * .37) / n * 6.2832;
                float voa = INI + VOA + .39f * (float) Math.pow(r.d(), .55), y = andar[j][1] + .14f * (r.f() - .5f), raio = andar[j][2] * (.97f + .06f * r.f()), l = andar[j][3] * (.92f + .16f * r.f()), crava = .15f + .45f * r.f();
                fila.add(new float[] {(float) a, y, raio, l, crava});
                espadas.mais(t, 0, 1.0e6f, (float) a, y, raio, l, INI + .06f + .22f * j + .42f * (i * 7 % n / (float) n), voa, r.f(), crava);
                if (i % 2 == 0) {
                    float x = (float) Math.cos(a), z = (float) Math.sin(a);
                    rastros.um(t, v3(pe.x + x * raio, pe.y + y, pe.z + z * raio), v3(pe.x + x * .4, pe.y + 1.05 + (y - 1.05) * .3, pe.z + z * .4), voa + .02f, .06f);
                }
            }
        }
        // (the shader counts their height from the middle's own)
        espadas.u.set("uCe", c.x, c.y, c.z, 1.05f);
        float h = piso(pe.x, pe.z, pe.y);
        ondas.um(t, pe.x, pe.z, h, 6.2f, INI + .1f, 1.2f);
        ondas.um(t, pe.x, pe.z, h, 5, INI + BATE, .8f);
        for (int i = n(34); i > 0; i--) {
            double a = r.d() * 6.2832;
            riscos.um(t, v3(c.x + Math.cos(a) * .35, c.y + (r.d() - .5) * 1.2, c.z + Math.sin(a) * .35), v3(Math.cos(a), (r.d() - .3) * .8, Math.sin(a)), .4f + .9f * r.f(), .03f + .03f * r.f(), INI + BATE - .16f + .18f * r.f(), .14f + .14f * r.f());
        }
    }

    @Override
    float fim() {
        return INI + FLORESCE + 2.2f;
    }

    @Override
    boolean quieto() {
        return q() > FLORESCE + 1;
    }

    @Override
    void quadro(double agora) {
        float q = q(), w = q - BATE, f = q - FLORESCE;
        if (!bateu && w >= -.02f) {
            bateu = true;
            flores.add(new Flor(perto(c, 0, 0, -.5), 2.9f, t - .001f, .4f, 0, .31f));
            treme(c, .13f);
        }
        if (!abriu && f >= 0) {
            abriu = true;
            for (int i = n(2100); i > 0; i--) {
                float[] e = fila.get((int) (r.d() * fila.size()));
                Vector3f d = v3(Math.cos(e[0]), (e[1] - 1.05) * .78 / e[2], Math.sin(e[0])).normalize();
                float k = r.f() * (e[3] - e[4]);
                Vector3f p = new Vector3f(d).mul(k).add(c.x, c.y + (e[1] - 1.05f) * .22f, c.z);
                Vector3f s = new Vector3f(d).mul(2 + 8 * r.f() * (.4f + k)).add(v3(-Math.sin(e[0]) * 2.4, .8 + 2 * r.d(), Math.cos(e[0]) * 2.4));
                soltas.um(t, p, s, t + .16f * r.f() + .12f * k, 1 + 1.2f * r.f(), .07f + .06f * r.f(), 3.2f, .5f + .8f * r.f(), piso(p.x, p.z, pe.y));
            }
        }
        dobra(c, 5, .5f, w, .26f);
        luz(c, .3f, 7, w < 0 ? .30f * su(q / .6f) : Math.max(.8f * exp(-w * 6), Math.max(.34f * (1 - su(f / .5f)), f > 0 ? .6f * exp(-f * 5) : 0)));
        v.set("uVento", w > 0 ? 1.2f * exp(-w * 3) : .3f);
    }

    @Override
    void corpos() {
        float some = Math.max(cl((q() - FLORESCE) / .42f, 0, 1), 1 - corta);
        if (some < 1) {
            espadas.u.set("uT4", .30f * Math.min(q(), 1.3f), .16f, some, 0);
            espadas.desenha(this, t);
        }
    }
}
