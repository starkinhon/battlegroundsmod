// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Costura;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Tesouras;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriWeb;

import net.minecraft.world.phys.Vec3;

// Teia de Tesoura (X): the manga's "cut here" line spreads from his palm, scissors of steel run along it opening and closing, and
// the ground opens like cloth where they go. Then every thread bursts.
final class AtoTeia extends AtoItadori {
    private static final float ESPERA = .95f;

    private final List<ItadoriWeb.Line> fios;
    private final List<ItadoriWeb.Line> soltas = new ArrayList<>();
    private final float raio;
    private final Costura costura = new Costura();
    private final Tesouras tesouras = new Tesouras();
    private final Luzes linguas = luzes(ItadoriPecas.ENERGIA, .9f), faiscas = luzes(ItadoriPecas.FIO, .5f), corre = vivas(ItadoriPecas.ENERGIA, .3f, 6);
    private float estoura = -1;

    AtoTeia(int dono, Vec3 pos, Vec3 dir, int semente, boolean grande, double agora) {
        super(ItadoriNet.TEIA, dono, pos, dir, semente, .5f, agora, AZUL);
        fios = ItadoriWeb.lines(semente, grande);
        raio = ItadoriWeb.radius(grande);
        lote(costura.l);
        lote(tesouras.l);
        float th = grande ? 1.2f : 1;
        int aneis = 0;
        for (ItadoriWeb.Line l : fios) {
            int lado = l.spoke() ? 0 : aneis++ % 2;
            costura.linha(ponto(l, 0), ponto(l, 1), guia(l.r0()) + .05f * lado, passa(l.r0()) + .07f * lado, l.spoke() ? .45f * (l.r1() - l.r0()) / raio : .07f, l.spoke() ? l.thick() * .85f : .23f * th);
            if (!l.spoke() && aneis % 8 == 3 && soltas.size() < 6) {
                soltas.add(l);
            }
        }
        for (int i = n(grande ? 130 : 90); i > 0; i--) {
            ItadoriWeb.Line l = fios.get((int) (r.f() * (grande ? 12 : 8)));
            float u = r.f();
            faiscas.joga(r, t, 1, ponto(l, u).add(0, .12f, 0), CIMA, passa(mx(l.r0(), l.r1(), u)), Jato.faisca(.9f, .7f, .016f, .24f).cai(4));
        }
        saias.mais(pe, t, 2.4f, .28f, .6f, .3f);
        leva(8, pe, t, .5f, 3, 1.6f, .55f, .2f, -1, false);
        treme(pe, .35f);
    }

    private Vector3f ponto(ItadoriWeb.Line l, float u) {
        return new Vector3f(pe.x + mx(l.ax(), l.bx(), u), pe.y, pe.z + mx(l.az(), l.bz(), u));
    }

    // when the dashed line gets this far, and the scissors
    private float guia(float d) {
        return INI + .40f * (float) Math.pow(d / raio, .8);
    }

    private float passa(float d) {
        return INI + .36f + .45f * d / raio;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            estoura = t;
            for (ItadoriWeb.Line l : fios) {
                int q = n(l.spoke() ? 9 : 2);
                for (int k = 0; k < q; k++) {
                    Vector3f p = ponto(l, (k + r.f()) / q).add(0, .1f, 0);
                    float quando = t + .01f * p.distance(pe);
                    linguas.joga(r, t, 1, p, CIMA, quando, Jato.lingua(.28f, 1.3f + 1.3f * r.f(), .09f, .30f).torto(.1f));
                    faiscas.joga(r, t, l.spoke() ? 2 : 1, p, CIMA, quando, Jato.faisca(.5f, 3, .026f, .5f).cai(3));
                }
            }
            for (int i = n(60); i > 0; i--) {
                Vector3f p = ponto(fios.get((int) (r.f() * fios.size())), r.f());
                torroes.um(t, p, ItadoriPecas.v3((r.d() - .5) * 2, 2 + 4 * r.d(), (r.d() - .5) * 2), t + .05f * r.f(), .7f + .6f * r.f(), .26f + .3f * r.f(), pe.y);
            }
            treme(pe, raio > 7 ? 1.4f : .8f);
        } else if (fase == 2) {
            rumoDo(dir);
            sangra(rel(pos), gira(0, .8, .3), 34, 5, .055f, .8f, c);
        }
    }

    @Override
    float fim() {
        return estoura < 0 ? INI + ESPERA + 1 : estoura + 1.6f;
    }

    @Override
    void quadro(double agora) {
        float s = t - INI, f = estoura < 0 ? -1 : t - estoura;
        clareia(new Vector3f(pe).add(0, .9f, 0), corta * (f > 0 ? 1.7f * exp(-f * 4) : .25f + .9f * exp(-s * 7) + .35f * su((s - .4f) / .4f)), f > 0 ? raio * 1.5f : raio);
        dobra(new Vector3f(pe).add(0, .5f, 0), raio + 1, .5f, f, .24f);
        v.set("uVento", f > 0 ? 1.2f * exp(-f * 3) : 0);
    }

    @Override
    void malhas() {
        float s = t - INI, f = estoura < 0 ? -1 : t - estoura, junta = 1 - su((s - ESPERA + .12f) / .08f), some = Math.max(f > 0 ? f / .1f : 0, 1 - corta);
        tesouras.comeca();
        corre.comeca();
        if (some < 1) {
            // each pair runs its own spoke, biting as it goes
            for (ItadoriWeb.Line l : fios) {
                if (!l.spoke()) {
                    continue;
                }
                float q = (t - passa(l.r0())) / (.45f * (l.r1() - l.r0()) / raio), u = cl(q, 0, 1);
                if (q < -.12f) {
                    continue;
                }
                float ap = su((q + .12f) / .14f);
                Vector3f p = ponto(l, u), d = ponto(l, 1).sub(ponto(l, 0)).normalize();
                tesouras.poe(new Vector3f(p).add(0, .30f, 0), new Vector3f(d).add(0, -.10f, 0), CIMA, .92f * ap, q < 1 ? .10f + .42f * Math.abs(sin(u * 11)) : .52f * junta, Math.max(some, 1 - ap));
                if (q > 0 && q < 1) {
                    corre.poe(new Vector3f(d).mul(-1.5f).add(p).add(0, .12f, 0), new Vector3f(d).mul(.3f).add(p).add(0, .20f, 0), .08f, 2, .8f, null, 0);
                }
            }
            for (ItadoriWeb.Line l : soltas) {
                float q = (t - passa(l.r0())) / .15f;
                if (q > -.4f) {
                    Vector3f d = ponto(l, 1).sub(ponto(l, 0));
                    tesouras.poe(new Vector3f(d).mul(cl(q, 0, 1) * 2).add(ponto(l, 0)).add(0, .22f, 0), d, CIMA, .55f * su((q + .4f) / .3f), q < 1 ? .1f + .45f * Math.abs(sin(q * 6)) : .45f * junta, some);
                }
            }
            tesouras.desenha(this, t);
        }
    }

    @Override
    void meio() {
        float s = t - INI, f = estoura < 0 ? -1 : t - estoura;
        costura.desenha(this, t, pe.y + .01f, Math.max(f > 0 ? f / .22f : 0, 1 - corta));
        super.meio();
        quadros.brilho(this, t, ItadoriPecas.ENERGIA, new Vector3f(pe).add(0, .15f, 0), corta * (.42f * exp(-s * 6) + (f < 0 ? .10f : .10f * exp(-f * 9))), 1, .6f);
    }
}
