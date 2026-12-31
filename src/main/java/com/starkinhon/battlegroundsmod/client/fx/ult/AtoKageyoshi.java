// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Rio;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;

import net.minecraft.world.phys.Vec3;

// V, the Bankai: his sword sinks into the ground as into a lake, two rows of giant katana come out of it and go to petals from the
// point down, and three rivers wheel round him for as long as it lasts, with gaps to see the fight through.
final class AtoKageyoshi extends AtoByakuya {
    private static final float AFUNDA = .2f, SOBE = .45f, PRONTA = 1.5f, DESFAZ = 2.1f, TEMPESTADE = 2.55f, CALMA = TEMPESTADE + 2.2f;
    private static final float[] ALTURA = {.55f, 1.55f, 2.55f};

    private final Lote laminas = lote(ByakuyaPecas.laminas());
    // x, z, height, turn, leaning x and z, when it comes, its dice, the ground
    private final List<float[]> fila = new ArrayList<>();
    private final Vector3f c = new Vector3f();
    private float acaba = -1, desfaz = INI + DESFAZ, some = -1;
    private boolean virou, largou, afundou;

    AtoKageyoshi(int dono, Vec3 pos, double agora) {
        super(KAGEYOSHI, dono, pos, null, 19, .5f, 0, false, agora, ROSA);
        c.set(pe);
        soltas.roda(pe.x, pe.z, 1.9f, 4.2f);
        int[] n = {21, 29};
        for (int j = 0; j < 2; j++) {
            for (int i = 0; i < n[j]; i++) {
                double a = (i + (r.d() - .5) * .45 + j * .5) / n[j] * 6.2832, raio = (j == 0 ? 4.1 : 6.1) * (.93 + .14 * r.d()), h = (j == 0 ? 4.0 : 5.2) * (.80 + .42 * r.d()), x = Math.cos(a), z = Math.sin(a);
                float gx = (float) (pe.x + x * raio), gz = (float) (pe.z + z * raio), chao = chao(gx, gz, pe.y, 3.2f);
                float[] e = {gx, gz, (float) h, (float) (1.5708 - a + (r.d() - .5) * .5), (float) (x * .05 + (r.d() - .5) * .07), (float) (z * .05 + (r.d() - .5) * .07), (float) (.62 * Math.min(1, .10 + .25 * j + .55 * r.d())), r.f(), chao};
                fila.add(e);
                laminas.mais(t, 0, 1.0e6f, e[0], e[1], e[2], e[3], e[4], e[5], e[6], e[7], e[8], 0);
                ondas.um(t, gx, gz, chao, 1.1f + .7f * r.f(), INI + SOBE + e[6] * 1.05f + .02f, .8f + .4f * r.f());
            }
        }
        for (int i = 0; i < 3; i++) {
            rios.add(new Rio(1750, 24, .4f + .15f * i, .134f, 1.25f, 0));
        }
    }

    // 1 it is over
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float a, float b) {
        if (acaba < 0) {
            acaba = t;
            desfaz = Math.min(desfaz, Math.max(t, INI + SOBE));
        }
    }

    // The wings take the storm in (AtoHakuteiken draws it going).
    void entrega() {
        if (some < 0) {
            some = t;
        }
    }

    @Override
    boolean aceita() {
        return super.aceita() && acaba < 0;
    }

    @Override
    boolean corta() {
        return aceita() && some < 0;
    }

    @Override
    boolean dura() {
        return true;
    }

    @Override
    float fim() {
        return acaba > 0 ? acaba + (some > 0 ? .1f : 2.4f) : INI + 22;
    }

    @Override
    boolean quieto() {
        // it turns for almost 20 s: once its light on the ground has gone, only the petals are drawn
        return acaba > 0 && t > acaba + 1.2f || some > 0 && t > some + .4f || q() > CALMA;
    }

    @Override
    Vec3 centro() {
        return mundo(c);
    }

    @Override
    float[] espada() {
        float k = q() * 20;
        return k > 45 || acaba > 0 ? null : new float[] {k < 11 ? 1 : Math.max(1 - su((k - 11) / 4), su((k - 33) / 8)), .5f * su((k - 4) / 3) * (1 - su((k - 14) / 4)), 0};
    }

    // An open turn round him: height, where it starts, how many turns, how thick.
    private float[][] volta(int i, float a0, float voltas) {
        int n = 64;
        float[][] l = new float[n + 1][];
        for (int k = 0; k <= n; k++) {
            float u = k / (float) n, a = a0 + u * voltas * 6.2832f, f = i * 2.4f, raio = (4.25f + .5f * (i - 1)) * (1 + .09f * sin(a * 2.3f + f + t * .8f));
            l[k] = new float[] {c.x + (float) Math.cos(a) * raio, c.y + Math.max(ALTURA[i] + .35f * u + .32f * sin(a * 1.7f + f * 2 + t * 1.3f), .25f), c.z + sin(a) * raio,
                    (.62f - .06f * i) * (.45f + .55f * sin(Math.PI * u)) * (1 + .22f * sin(u * 17 + f - t * 3))};
        }
        return l;
    }

    @Override
    void quadro(double agora) {
        float q = q(), w = Math.max(q - TEMPESTADE, 0), ab = su((q - TEMPESTADE + .15f) / .6f), fe = Math.max(acaba > 0 ? su((t - acaba) / .5f) : 0, some > 0 ? su((t - some) / .22f) : 0);
        if (entidade() != null) {
            c.lerp(pes(), q < TEMPESTADE ? 0 : 1 - exp(-dt * 12));
        }
        if (!afundou && q > AFUNDA) {
            afundou = true;
            Vector3f p = perto(pe, .1, 0, .55);
            float h = piso(p.x, p.z, pe.y);
            ondas.um(t, p.x, p.z, h, 5.2f, t + .05f, 1.3f);
            ondas.um(t, p.x, p.z, h, 3.2f, t + .2f, 1.1f);
            treme(pe, .03f);
        }
        if (!virou && t >= desfaz) {
            virou = true;
            boolean cedo = acaba > 0;
            for (float[] e : fila) {
                for (int i = n(cedo ? 24 : 56); i > 0; i--) {
                    float u = r.f(), y = e[2] * u, b = .085f * u * u * e[2] * 1.5f;
                    Vector3f p = v3(e[0] + e[4] * y + Math.cos(e[3]) * b, e[8] + y, e[1] + e[5] * y - Math.sin(e[3]) * b);
                    soltas.um(t, p, v3((r.d() - .5) * 2.4, .4 + 1.8 * r.d(), (r.d() - .5) * 2.4), t + .8f * (1.12f - u) / 1.42f + .06f * r.f(), 1.2f + 1.3f * r.f(), .08f + .07f * r.f(), 2, .3f + .8f * r.f(), e[8]);
                }
            }
        }
        boolean gira = q > TEMPESTADE - .15f && fe < 1;
        for (int i = 0; i < 3; i++) {
            if (!gira) {
                rios.get(i).para();
                continue;
            }
            float s = i == 1 ? -1 : 1;
            float[][] l = volta(i, i * 2.2f + s * (1.5f + .25f * i) * w * .62f, s * (.62f + .06f * i));
            if (acaba > 0 && !largou) {
                for (int k = n(170); k > 0; k--) {
                    float[] p = l[(int) (r.d() * 64)];
                    Vector3f o = v3(p[0] + (r.d() - .5) * .8, p[1] + (r.d() - .5) * .8, p[2] + (r.d() - .5) * .8);
                    soltas.um(t, o, v3((r.d() - .5) * 2, .4 + r.d(), (r.d() - .5) * 2), t + .25f * r.f(), 1.2f + r.f(), .08f + .06f * r.f(), 2, .5f + .8f * r.f(), piso(o.x, o.z, c.y));
                }
            }
            rios.get(i).em(l, 0, ab * (1 - fe * .98f), 9 * w + 4 * (1 - exp(-w * 2)), t * 1.2f, .8f * ab * (olhos ? .75f : 1));
        }
        if (acaba > 0 && !largou) {
            largou = true;
            soltas.roda(c.x, c.z, 1.2f, 4.4f);
        }
        luz(perto(c, 0, .4, 0), .3f, 9, (q < AFUNDA ? 0 : q < DESFAZ ? .5f * su((q - AFUNDA) / .2f) : .40f * (1 - su((q - CALMA + 1.2f) / 1.2f))) * (1 - fe));
        v.set("uVento", .2f + .8f * ab * (1 - fe));
    }

    @Override
    void corpos() {
        float q = q(), d = cl((t - desfaz) / .8f, 0, 1);
        if (q > SOBE && d < 1) {
            laminas.u.set("uL", (q - SOBE) / 1.05f, d, Math.max((q - SOBE - .5f) / 1.3f, 0), .5f + .5f * exp(-Math.max(q - PRONTA, 0) * 2));
            laminas.desenha(this, t);
        }
    }
}
