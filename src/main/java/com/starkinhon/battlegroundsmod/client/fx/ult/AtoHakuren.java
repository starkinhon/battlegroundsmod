// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Cristal;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;

import net.minecraft.world.phys.Vec3;

// Rukia's X, Hakuren: four stabs that open a snow crystal each, and the wave of snow that grows, curls over and freezes in the air
// as it was about to break. It leaves at tick 13, runs 18 blocks and all of it breaks 2.25 s later.
final class AtoHakuren extends AtoRukia {
    private static final float TS = tk(13), Z0 = 1.2f;
    static final float TP = TS + 2.25f;
    private static final float[] FT = {tk(.6f), tk(2.6f), tk(5.2f), tk(7.8f)}, FA = {-.75f, -.25f, .25f, .75f};
    private final Peca onda = new Peca("onda", 130, 96, 1, false);
    private final Cristal[] flocos = {new Cristal(.5f), new Cristal(.5f), new Cristal(.5f), new Cristal(.5f)};
    private final Vector3f[] furos = new Vector3f[4];
    // the ground along its way, block by block
    private final float[] piso = new float[24];
    private float baixo, alto;
    private int furou;
    private boolean saiu, partiu;

    AtoHakuren(int dono, Vec3 pes, Vec3 dir, double agora) {
        super(dono, pes, dir, "rukia.hakuren", 23, agora, RukiaPecas.cacos(15, 1, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.6f, .6f));
        for (int i = 1; i < 24; i++) {
            piso[i] = cl(degrau(0, i, piso[i - 1]), -4, 4);
            baixo = Math.min(baixo, piso[i]);
            alto = Math.max(alto, piso[i]);
        }
        for (int i = 0; i < 4; i++) {
            furos[i] = v(-Math.sin(FA[i]) * 1.7, 0, Math.cos(FA[i]) * 1.7);
        }
        onda.u.set("uZ0", Z0).set("uAl", piso);
    }

    // to the side it is as high as in the middle: the wave is one sheet
    @Override
    float solo(float x, float z) {
        if (piso == null || z < 0) {
            return 0;
        }
        float q = Math.min(z, 22.99f);
        return mx(piso[(int) q], piso[(int) q + 1], q - (int) q);
    }

    private static float frente(float s) {
        return Z0 + .6f + 18 * eo(s / .55f);
    }

    private void fura(int i) {
        Vector3f p = new Vector3f(furos[i]).add(0, .1f, 0);
        punhado(ns, n(34), p, v(0, 1.5, 0), FT[i], 3.6, .42, .032, 1, 0);
        punhado(cs, 5, p, v(0, 1.1, 0), FT[i], 3, .7, .045, .9, 1.6);
        nuvem(4, furos[i], FT[i], new Nuvem(.25, 1.1, .26, .9));
        treme(furos[i], .025f, 14);
    }

    private void sai() {
        for (int i = 0; i < 44; i++) {
            double s = .5 * Math.pow(i / 44., 1.2), z = frente((float) s), w = 1.2 + 2.6 * c1((float) (z - Z0) / 18), b = r.d() * 2 - 1;
            rolo(v(b * w, .2 + .8 * r.d(), z - .5), v(b * 2.4, .5 + r.d(), 6 * (1 - s / .6) + 1), (float) (TS + s), .7 + .6 * r.d(), .42 + .55 * (z / 20));
            for (int j = n(6); j > 0; j--) {
                floco(ns, v((r.d() * 2 - 1) * w, .4 + 2.4 * r.d() * z / 14, z), v((r.d() - .5) * 4, 1 + 4 * r.d(), 9 * (1 - s / .55) * r.d() + 1), (float) (TS + s), 1 + 1.1 * r.d(), .02 + .045 * r.d() * r.d(), 1);
            }
        }
        treme(v(0, 0, 3), .13f, 3.6f);
    }

    private void parte() {
        for (int i = n(230); i > 0; i--) {
            double z = Z0 + 1 + 17.2 * Math.pow(r.d(), .8), k = (z - Z0) / 18, b = r.d() * 2 - 1, w = 1.2 + 2.6 * k, y = r.d() * (1 + 2 * k) * Math.sqrt(1 - b * b * .9);
            caco(cs, v(b * w * .9, y, z), v(b * 2.2 + (r.d() - .5), 1 + 2.6 * r.d(), (r.d() - .3) * 2.4), (float) (TP + .10 * r.d() + .10 * k), 1.2 + .7 * r.d(), .08 + .34 * Math.pow(r.d(), 2.2), 1.1 + 1.1 * r.d());
        }
        for (int i = n(230); i > 0; i--) {
            double z = Z0 + 1 + 17.4 * r.d(), k = (z - Z0) / 18, b = r.d() * 2 - 1;
            floco(ns, v(b * (1.2 + 2.6 * k), .1 + 2.6 * r.d() * (.3 + k), z), v(b * 1.6, .6 + 1.6 * r.d(), (r.d() - .4) * 2), (float) (TP + .12 * r.d()), 1.3 + 1.2 * r.d(), .02 + .045 * r.d() * r.d(), 1);
        }
        for (int i = 0; i < 16; i++) {
            rolo(v((r.d() - .5) * 3, .2, 3 + 15 * (i + r.d()) / 16), v((r.d() - .5) * 5, .4, (r.d() - .5) * 2), (float) (TP + .04 + .1 * r.d()), 1.1 + .6 * r.d(), .6 + .5 * r.d());
        }
        treme(v(0, 0, 8), .11f, 5);
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, s = t - TS, so = (1 - su((t - TP - .7f) / .9f)) * corta, luz = 0;
        if (!cortado()) {
            for (; furou < 4 && t >= FT[furou]; furou++) {
                fura(furou);
            }
            if (!saiu && s >= 0) {
                saiu = true;
                sai();
            }
            if (!partiu && t >= TP) {
                partiu = true;
                parte();
            }
        }
        for (int i = 0; i < furou; i++) {
            luz += cauda(t, FT[i], .35f, 9);
        }
        geada.limpa();
        geada.mancha(e.fora(0, 0, .9f), 1.9f * eo((n - .6f) / 8), so * su(n / 2) * .9f);
        if (saiu) {
            geada.faixa(e.fora(0, 0, Z0), frente(s) - Z0 + .7f, so, rx, rz, 18, pe.y + baixo - 1.2f, pe.y + alto + 1.6f);
        }
        float z = Math.max(1.7f, Math.min(frente(s), 16));
        luzEm(v(0, 1.4 + solo(0, z), z), (saiu ? .9f * exp(-s * 2.2f) : 0) + luz + .3f * su((t - TP + .4f) / .4f) * (1 - su((t - TP) / .4f)), 11);
    }

    @Override
    void pecas() {
        float n = (t - INI) / .05f, s = t - TS;
        if (!olhos) {
            espada.desenha(this, su(n / 2) * (1 - su((n - 20) / 10)), 0);
        }
        desenha(cs);
        desenha(ns);
        for (int i = 0; i < furou && s < 1.1f; i++) {
            Vector3f f = furos[i];
            flocos[i].desenha(this, e, v(f.x, .05 + solo(f.x, f.z), f.z), v(0, 1, 0), .62f + .1f * i, eo((t - FT[i]) / .22f) * corta, i * .7f, 1.7f + i * 3.1f, su((s - .5f) / .6f));
        }
        if (saiu && t < TP + .05f && !cortado()) {
            onda.u.set("uF", frente(s), su((s - .42f) / .42f), pow(c1((t - TP + .5f) / .5f), 1.3), 1 + .05f * sin(Math.min(s, .8f) * 9) * exp(-s * 3));
            onda.desenha(this, e);
        }
        desenha(bs);
    }

    @Override
    Vec3 centro() {
        return mundo(e.fora(0, 1, 9));
    }

    @Override
    Vector3f claro() {
        return e.fora(0, solo(0, 6), 6);
    }

    @Override
    float solta() {
        return TS;
    }

    @Override
    boolean quieto() {
        return t > TP + .8f;
    }

    @Override
    float fim() {
        return TP + 1.8f;
    }
}
