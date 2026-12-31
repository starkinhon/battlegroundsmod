// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;

import net.minecraft.world.phys.Vec3;

// Rukia's Z, Tsukishiro: she turns once and the blade draws the circle on the ground, with a snow crystal in it; the column that
// comes up is a whirl of water that froze halfway round, whoever was in it to be seen inside; it cracks and comes down in pieces.
// The circle closes at tick 6, the column rises at 8, breaks at 1.85 s, and the statues at 2.85 s (AtoEstatuas).
final class AtoTsukishiro extends AtoRukia {
    private static final float TC = tk(8), TR = INI + 1.6f, TP = INI + 1.85f, TE = INI + 2.85f, H = 10;
    private static final Vector3f C = new Vector3f();
    private final Peca coluna = new Peca("coluna", 110, 120, 1, false), feixe = new Peca("feixe", 40, 48, 1, false), fita = RukiaPecas.fita();
    // the page's circle is 3 wide
    private final float raio;
    private boolean subiu, partiu;

    AtoTsukishiro(int dono, Vec3 centro, Vec3 dir, float raio, double agora) {
        super(dono, centro, dir, "rukia.tsukishiro", 11, agora, RukiaPecas.cacos(15, 1, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.42f, .62f));
        this.raio = raio;
        coluna.u.set("uP", 0, 0, 0);
        feixe.u.set("uP", 0, 0, 0);
        fita.u.set("uB", 0, .1f, 0).set("uD", 0, 1, 0);
    }

    private void sobe() {
        for (int i = n(110); i > 0; i--) {
            double a = r.d() * 6.283, q = 2.2 + .9 * r.d();
            floco(ns, v(Math.cos(a) * q, .1 + r.d() * .6, Math.sin(a) * q), v(-Math.sin(a) * 3.2, 4 + 9 * r.d(), Math.cos(a) * 3.2), (float) (TC + .22 * r.d()), 1.2 + r.d(), .02 + .04 * r.d() * r.d(), 1);
        }
        nuvem(13, C, TC, new Nuvem(2.4, 3.4, .62, 1.3));
        treme(C, .13f, 5);
    }

    private void parte() {
        for (int i = n(150); i > 0; i--) {
            double y = Math.pow(r.d(), .9) * 9.4, a = r.d() * 6.283, q = 1.55 + (y < 1.6 ? .9 * (1 - y / 1.6) : 0) + .4 * r.d(), g = .10 + .42 * Math.pow(r.d(), 2.2);
            caco(cs, v(Math.cos(a) * q, y, Math.sin(a) * q), v(Math.cos(a) * (.6 + 2.6 * r.d()), 1.6 * r.d() - .3, Math.sin(a) * (.6 + 2.6 * r.d())), (float) (TP + .16 * r.d() * (1 - y / 11) + .02 * y),
                    1.5 + .8 * r.d(), g, 1.3 + 1.2 * r.d());
        }
        for (int i = n(200); i > 0; i--) {
            double y = r.d() * 9.5, a = r.d() * 6.283, q = 1.9 * Math.sqrt(r.d());
            floco(ns, v(Math.cos(a) * q, y, Math.sin(a) * q), v(Math.cos(a) * 1.8 * r.d(), 1.2 * r.d(), Math.sin(a) * 1.8 * r.d()), (float) (TP + .1 * r.d() + .02 * y), 1.6 + 1.4 * r.d(),
                    .02 + .045 * r.d() * r.d(), 1);
        }
        nuvem(14, C, TP + .22f, new Nuvem(1.7, 4, .75, 1.6, .22, .12, .1, .05));
        treme(C, .10f, 5);
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, q = t - TC;
        if (!subiu && q >= 0 && !cortado()) {
            subiu = true;
            sobe();
        }
        if (!partiu && t >= TP && !cortado()) {
            partiu = true;
            parte();
        }
        float g = c1((n - 1.8f) / 4.8f), so = (1 - su((t - TE - .6f) / .9f)) * corta;
        geada.limpa();
        geada.mancha(pe, (.3f + 2.9f * eo((n - 3) / 6)) * raio / 3, so * su((n - 2) / 3), 2.85f * raio / 3, 2.3f, 1);
        if (q > 0) {
            geada.mancha(pe, (1 + 3.8f * eo(q / .6f)) * raio / 3, so * .8f);
        }
        if (g > 0 && t < TP + .6f) {
            geada.risco(pe, raio, g, c1(1 - su((q - .1f) / .5f) * .75f - .25f * su((t - TP) / .5f)) * corta);
        }
        luzEm(v(0, 2.2, 0), (q > 0 ? exp(-q * 3) : 0) + .35f * su(g) * (1 - su(q / .4f)) + .30f * su((t - TR + .2f) / .3f) * (1 - su((t - TP) / .4f)), 12);
    }

    @Override
    void pecas() {
        float n = (t - INI) / .05f, q = t - TC;
        if (!olhos) {
            espada.desenha(this, .9f * su(n / 5) * (1 - su((n - 16) / 9)), 0);
        }
        desenha(cs);
        desenha(ns);
        if (subiu && !cortado()) {
            if (t < TP + .03f) {
                coluna.u.set("uF", H, .04f + .96f * eo(q / .26f, 2.6f), pow(c1((t - TR + .15f) / (TP - TR + .15f)), 1.2), 1);
                coluna.desenha(this, e);
            }
            if (q < .75f) {
                feixe.u.set("uF", 42, eo(q / .22f), 2, exp(-q * 5.5f) * .75f);
                feixe.desenha(this, e);
            }
            if (q > .02f && t < TP + .25f) {
                float ca = 11.5f * eo(q / .55f, 2);
                fita.u.set("uF", ca, Math.max(0, ca - 8.5f) * .5f, 2.35f, .17f).set("uH", .92f, -q * 2.2f - 1.6f * eo(q / .5f), .012f, .95f * (1 - su((t - TP) / .25f)));
                fita.desenha(this, e);
            }
        }
        desenha(bs);
    }

    @Override
    float solta() {
        return TC;
    }

    @Override
    boolean quieto() {
        return t > TP + .8f;
    }

    @Override
    float fim() {
        return TE + 1.6f;
    }
}
