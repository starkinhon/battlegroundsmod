// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Bolas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Coroa;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Estrela;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Feixe;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Masenko (Z): the ball boils between his palms, the fat beam presses on whoever it finds, and where it ends a crown of points of
// light comes out of the ground.
final class AtoMasenko extends AtoPiccolo {
    private final int bola, feixe;
    private final Bolas bolas = new Bolas(PiccoloPecas.MASENKO, 2, 18, 2.5f, .75f);
    private final Feixe raio = new Feixe();
    private final Coroa volta = new Coroa(1.7f, 1.5f, 13, .4f, true), coroa = new Coroa(5.2f, 7.6f, 23, .62f, false);
    private final Agulhas agulhas = agulhas(PiccoloPecas.MASENKO);
    private final Estrela estrela;
    private final Vector3f mao = new Vector3f(), a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), meio = new Vector3f(), rumo = new Vector3f(0, 0, 1);
    private float solta = -1, est = -1, grosso, viva, encosta;
    private boolean baixo;

    AtoMasenko(int dono, Vec3 pos, Vec3 dir, int bola, int feixe, double agora) {
        super(GokuNet.MASENKO, dono, pos, dir, 31, agora, 1, .80f, .30f);
        this.bola = bola;
        this.feixe = feixe;
        estrela = new Estrela(r, PiccoloPecas.MASENKO, 14, .5f, .4f, .045f, 0, .22f, 4, 4);
        mao.set(rel(pos)).add(0, 2.2f, 0);
        a.set(mao);
        b.set(mao);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_BALL && id == bola || kind == SubNet.KI_BEAM && id == feixe;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1 && solta < 0) {
            solta = t;
            a.set(rel(pos));
            b.set(a);
            rumo(dir.x, dir.z);
            rumo.set((float) dir.x, (float) dir.y, (float) dir.z);
            // (through his own eyes what flies round the ball would only cover whom he aims at)
            agulhas.leva(r, t, olhos ? 0 : n(24), new Vector3f(rumo).mul(.15f).add(a), new Vector3f(rumo).mul(-.1f), 1, false, t, .02f, .26f, 1.3f, .06f, .35f, .8f);
            Vector3f p = pesNoChao();
            if (temChao(p, .6f)) {
                saias.mais(new Vector3f(p).add(gira(0, 0, .2)), t, 3.2f, .42f, .8f, .2f);
                terra.leva(r, t, n(12), new Vector3f(p).add(gira(0, 0, -.2)), t, .05f, .5f, 4, 1.6f, .8f, .3f, 2.4f, angulo() + 3.1416f);
            }
        } else if (fase == 2 && est < 0) {
            explode(rel(pos));
        }
    }

    private void explode(Vector3f p) {
        est = t;
        if (solta < 0) {
            solta = t - 1;
        }
        b.set(p);
        float h = borda(p, 3.5f);
        // as the crater: only this near the ground
        baixo = p.y - h < 5 && h - p.y < 5;
        c.set(p.x, baixo ? h : p.y, p.z);
        meio.set(p.x, baixo ? c.y + Math.max(.9f, (p.y - c.y) * .6f) : p.y, p.z);
        if (baixo) {
            coroa.pende(gira(0, 0, .32));
            saias.mais(c, t + .03f, 7.6f, 1.05f, 1.5f, .71f);
            terraLeve.leva(r, t, n(26), c, t + .04f, .05f, 3, 11, 5, 1.6f, 1, -1, 0);
            terraLeve.leva(r, t, n(10), c, t + .12f, .3f, 2, 3, 7, 1.9f, 1.3f, -1, 0);
        } else {
            coroa.eixo(rumo);
        }
        agulhas.leva(r, t, n(30), meio, gira(0, .25, .15), 1, baixo, t, .05f, .5f, 2.6f, .10f, 1.5f, 7);
        impacto(meio, 0xFFBD1F, 23, 24);
        estala(meio, 0xFFF2BF, .22f, 2, 0, 0);
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.2f : est + 2.3f;
    }

    @Override
    void quadro(double agora) {
        float s = t - INI, q = solta < 0 ? -1 : t - solta, f = est < 0 ? -1 : t - est;
        bolas.some(0);
        bolas.some(1);
        viva = 0;
        grosso = 0;
        encosta = 0;
        if (q < .1f && f < 0) {
            DbFx.Ponto p = DbFx.ponto(SubNet.KI_BALL, bola, UltCena.parcial());
            if (p != null && !p.fim()) {
                falou = t;
            }
            Vector3f d = naMao(true, -1, -11), e = naMao(false, 1, -11), od = naMao(true, -1, 0), oe = naMao(false, 1, 0);
            if (d != null && e != null && od != null && oe != null) {
                d.add(e).mul(.5f);
                od.add(oe).mul(.5f);
                mao.set(d).sub(od).normalize(.30f).add(d);
            } else if (p != null) {
                mao.set(rel(p.pos()));
            }
            float k = su(s * 20 / 18), rb = (.07f + .29f * k + .03f * sin(s * 41) + .015f * sin(s * 67)) * su(s / .06f) * (q > 0 ? (1 + 3 * q) * (q > .04f ? 1 - (q - .04f) / .06f : 1) : 1) * corta;
            bolas.em(0, mao, olhos ? rb * .6f : rb, s * 3.2f, .05f, .5f + .5f * k);
            viva = (q < 0 ? cl(s * 4, 0, 1) * (.35f + .65f * k) : cl(1 - q / .08f, 0, 1)) * corta * (olhos ? .5f : 1);
            luz(mao, .3f, 3, .15f + .38f * k);
            if (q < 0 && !olhos && !cortado() && s > .05f && s < .85f) {
                for (int i = agora(r, 58); i > 0; i--) {
                    agulhas.puxa(r, t, mao, 1.7f, .035f);
                }
            }
        }
        if (q > 0) {
            raio(q, f);
        }
        if (f > 0) {
            bolas.em(1, meio, f < .7f ? 2.9f * eo(f / .12f, 2) * (1 - su((f - .10f) / .55f)) : 0, f * 2, .35f - f * .9f, .25f);
            luz(new Vector3f(meio).add(0, 1.3f, 0), 2, 12, f < .1f ? .06f : 1.5f * exp(-(f - .1f) * 3.4f));
            dobra(meio, 7, .7f, f, .32f);
            v.set("uVento", 1.6f * exp(-f * 2.2f));
        } else {
            v.set("uVento", q > 0 ? .8f * corta : 0);
        }
    }

    private void raio(float q, float f) {
        if (f < 0) {
            DbFx.Feixe x = DbFx.feixe(feixe, UltCena.parcial());
            if (x != null && !x.fim()) {
                falou = t;
                a.set(rel(x.de()));
                b.set(rel(x.ate()));
                if (olhos) {
                    // through his own eyes it leaves from lower down and thinner, or he would see nothing else
                    a.y -= .85f;
                }
            }
        }
        Vector3f d = new Vector3f(b).sub(a);
        float l = d.length(), so = f > 0 ? cl(f / .16f, 0, 1) : cortado() ? cl(th / .16f, 0, 1) : 0;
        if (l < .3f || so >= 1) {
            return;
        }
        rumo.set(d.div(l));
        grosso = (.60f + .05f * sin(q * 9)) * su(q / .06f + .3f) * (1 + .15f * exp(-q * 9)) * (olhos ? .6f : 1) * com.starkinhon.battlegroundsmod.client.fx.ClashFx.grossura(feixe);
        // it stopped before it had to: it is pressing on something
        encosta = l < Math.min(23.4f, q * 32 - 1.4f) || f > 0 ? 1 : 0;
        luz(new Vector3f(rumo).mul(l * .7f).add(a), .3f, 6, .62f + .10f * sin(q * 40));
        if (f < 0 && !cortado() && l > 3) {
            for (int i = agora(r, 24); i > 0; i--) {
                float z = 2 + (l - 2.5f) * r.f(), lado = r.f() < .5f ? 1 : -1;
                Vector3f p = new Vector3f(rumo).mul(z).add(a).add(gira(lado * 1.5, 0, 0));
                float h = UltCena.chao(ancora, p.x, p.z, -9000);
                if (p.y - h < 2.6f && h < p.y + 1) {
                    p.y = h + .1f;
                    terra.um(t, p, gira(lado * (2 + 2.5 * r.d()), 1.6 + 1.6 * r.d(), 1.5 * r.d()), t, .6f + .5f * r.f(), .22f + .26f * r.f(), h);
                }
            }
        }
    }

    @Override
    void malhas() {
        float q = solta < 0 ? -1 : t - solta, f = est < 0 ? -1 : t - est;
        bolas.corpo(this);
        estrela.desenha(this, t, mao, viva);
        if (grosso > 0) {
            raio.desenha(this, a, b, grosso, q, f > 0 ? cl(f / .16f, 0, 1) : cortado() ? cl(th / .16f, 0, 1) : 0, encosta);
            if (encosta > 0 && f < 0 && !cortado()) {
                volta.eixo(new Vector3f(rumo).negate().add(0, .12f, 0));
                volta.semente(.3f + (float) Math.floor(q * 13) * .137f);
                volta.desenha(this, new Vector3f(rumo).mul(.15f).add(b), .16f + .05f * sin(q * 60));
            }
        }
        if (f > 0) {
            coroa.desenha(this, baixo ? new Vector3f(c).add(0, -.4f, 0) : c, f / 1.15f);
        }
        soltos(agulhas.l);
    }

    @Override
    void frente() {
        poeiras();
        bolas.halo(this);
    }

    @Override
    void livra() {
        super.livra();
        bolas.livra();
        raio.livra();
        volta.livra();
        coroa.livra();
        estrela.livra();
    }
}
