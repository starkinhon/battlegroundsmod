// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.phys.Vec3;

// Sage Mode (V): silence. Nature comes out of the ground in golden threads, the leaves slow down until they hang in the air, the
// eyes open (NarutoCorpo) and the gust takes it all away. The aura afterwards is the mod's own.
final class AtoSabio extends AtoNaruto {
    private static final int FOLHAS = 64;
    // when the eyes open, unless the server says otherwise
    private static final float OLHOS = INI + 2.7f;

    private final Folhas folhas = new Folhas();
    private final float[][] folha = new float[n(FOLHAS)][];
    private final Fitas natureza = fitas(NarutoPecas.NATUREZA, 2), sai = fitas(NarutoPecas.NATUREZA, 5);
    private final Uzumaki gira = giro(NarutoPecas.NATUREZA, 3), rajada = giro(NarutoPecas.VENTO, 1.7f), piso = giro(NarutoPecas.TERRA, 2.2f);
    private final Poeira poeira = poeira(7);
    private final Vector3f c;
    private final float luzAqui;
    private float abriu = -1, olho = -1;

    AtoSabio(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NarutoNet.SABIO, dono, pos, dir, 51, agora, 1, .60f, .16f);
        c = noChao(pe);
        luzAqui = luzDo(new Vector3f(c).add(0, 1, 0));
        for (int i = 0; i < folha.length; i++) {
            // angle, how far, how high, size, phase, its own number, when it shows, colour
            folha[i] = new float[] {i * 2.39996f, 1.1f + 2.6f * (float) Math.sqrt(r.d()), .35f + 2.1f * r.f(), .055f + .055f * r.f(), r.f() * 9, r.f(), INI + .1f + 1.3f * r.f(), (int) (r.f() * 4.99f)};
        }
        natureza.joga(r, t, n(30), new Leva(INI + .15f, 1.75f, 1.15f, 2.5f, .22f, .42f, .06f, 1.05f, .05f, .5f, .042f, .6f, 1));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            olho = t;
        } else if (fase == 2) {
            abriu = t;
            sai.joga(r, t, n(16), new Leva(t, .05f, .60f, .5f, 4.6f, .34f, .5f, .9f, .9f, .13f, .55f))
                    .joga(r, t, n(8), new Leva(t + .02f, .1f, .8f, .55f, .95f, 1.2f, .1f, 3, 0, .07f, .6f));
            poeira.leva(r, t, n(34), c, t, .05f, 1, true, 10, 1.2f, .95f, .34f, -1, 0, .05f);
            estala(new Vector3f(c).add(0, 1, 0), 0xFFF2D1, .12f, 3, .18f, 3);
        }
    }

    // How much of the paint round the eyes is there, and how bright they shine (NarutoCorpo).
    float pigmento() {
        return cortado() ? 0 : su((t - INI - 1.7f) / .5f);
    }

    float brilho() {
        return olho < 0 ? 0 : 2.2f * exp(-(t - olho) * 3.2f) + .5f;
    }

    @Override
    float fim() {
        return abriu < 0 ? Math.max(falou, INI + 2.7f) + 1 : abriu + 2.5f;
    }

    @Override
    boolean quieto() {
        return abriu > 0 && t > abriu + 1.6f;
    }

    // The page's slowing clock: it runs less and less until the eyes open.
    private float calma() {
        float l = OLHOS - INI, u = cl((t - INI) / l, 0, 1);
        return l * (u - u * u * u / 3) * .9f;
    }

    @Override
    void quadro(double agora) {
        float w = abriu < 0 ? -1 : t - abriu, k = su((t - INI - .4f) / 1.4f);
        luz(perto(c, 0, .9, .5), .4f, 4.5f, w > 0 ? 1.7f * exp(-w * 3.2f) : .55f * k * corta);
        v.set("uVento", w > 0 ? 1.8f * exp(-w * 1.5f) : .35f * (1 - su((t - INI - 1.2f) / 1.2f)));
        dobra(new Vector3f(c).add(0, 1, 0), 5.2f, .6f, w, .4f);
    }

    @Override
    void malhas() {
        float calma = calma(), w = abriu < 0 ? -1 : t - abriu, cai = cortado() ? th : 0, junta = 1 - .42f * lento((t - INI) / 2.4f);
        folhas.comeca();
        for (float[] d : folha) {
            float q = t - d[6];
            if (q < 0) {
                continue;
            }
            float f = d[4], n = d[5], a = d[0] + calma * (.75f + .5f * n), raio = d[1] * junta, y = d[2] * eo(q / 1.6f, 2) + .06f * sin(calma * 2 + f), s = d[3] * su(q / .3f);
            float x = calma * (1.6f + n) + f, g = calma * 1.2f + f * 2, z = .5f * sin(calma * 2 + f);
            Vector3f p;
            if (w > 0) {
                float e = 1 - exp(-w * 2.6f), l = 3.6f + 4.5f * n, b = a + .5f * e;
                p = new Vector3f(sin(b) * (raio + l * e), Math.max(.05f, y + (.9f + 1.6f * n) * e - 1.1f * w * w * (.6f + n)), (float) Math.cos(b) * (raio + l * e));
                x += e * 9;
                g += e * 14;
                z += e * 19;
                s *= 1 - su((w - 1.7f) / .7f);
            } else {
                // broken: they fall where they were
                p = new Vector3f(sin(a) * raio, Math.max(.05f, y - 2.2f * cai * cai), (float) Math.cos(a) * raio);
                s *= 1 - su((cai - .9f) / .5f);
            }
            if (olhos && p.lengthSquared() < 1.2f) {
                continue;
            }
            folhas.uma(p.add(c), x, g, z, s, (int) d[7]);
        }
        folhas.desenha(this, t, luzAqui);
    }

    @Override
    void frente() {
        float calma = calma(), w = abriu < 0 ? -1 : t - abriu, k = su((t - INI - .4f) / 1.4f), o = (olho < 0 ? OLHOS : olho);
        gira.desenha(this, t, new Vector3f(c).add(0, .05f, 0), CIMA, w < 0 ? 1 + 1.3f * k : 0, .01f, .30f - .10f * k, -calma * 1.6f, .5f * k * corta, .22f);
        if (w > 0) {
            piso.desenha(this, t, new Vector3f(c).add(0, .07f, 0), CIMA, 1 + 4.6f * eo(w / .7f, 2), .01f, .15f + .85f * cl(w / .95f, 0, 1), t * 5 - w * 2, .8f, .25f + .5f * cl(w / .9f, 0, 1));
            rajada.desenha(this, t, new Vector3f(c).add(0, .55f, 0), CIMA, .7f + 4.4f * eo(w / .42f, 3), .03f, cl(w / .5f, 0, 1), t * 7, .5f, .2f + .6f * cl(w / .45f, 0, 1));
        }
        natureza.desenha(this, t, new Vector3f(c).add(0, .04f, 0), CIMA, (1 - .85f * su((t - o + .3f) / .3f)) * corta, 1);
        sai.desenha(this, t, new Vector3f(c).add(0, .05f, 0), CIMA);
        po();
    }

    @Override
    void livra() {
        super.livra();
        folhas.livra();
    }
}
