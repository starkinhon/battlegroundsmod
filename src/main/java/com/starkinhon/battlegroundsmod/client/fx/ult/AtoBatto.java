// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Esteira;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Linha;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.phys.Vec3;

// Batto (Z): the circle closes round her, and as it touches the inner one the water lights up and light leaks from the scabbard: the moment
// to let go. The draw is a thin moon, the ground opens in a V behind her, the cut opens on the click.
final class AtoBatto extends AtoMiwa {
    private final float toca;
    private float saque = -1, pulo = .1f;
    private boolean perfeito;
    private Vector3f chegada;

    AtoBatto(int dono, Vec3 pos, Vec3 dir, int ticks, double agora) {
        super(MiwaNet.BATTO, dono, pos, dir, 37, agora);
        toca = Math.max(1, ticks) / 20f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            saca(pos, dir, b > .5f, c / 20);
        } else if (fase == 2 && saque >= 0) {
            corta((int) b);
        }
    }

    private void saca(Vec3 pos, Vec3 dir, boolean perfeito, float pulo) {
        this.perfeito = perfeito;
        this.pulo = pulo;
        saque = t;
        rumo(dir.x, dir.z);
        pe.set(rel(pos));
        float y = pe.y;
        pe.y = chao(pe.x, pe.z, pe.y, 3);
        Vector3f o = new Vector3f(pe.x, y, pe.z), peito = vai(0, PEITO, .1).add(o);
        talhos.add(new Talho(peito, vai(0, 0, 1), incl(perfeito ? -.36f : -.24f), perfeito ? 3.6f : 3, 2.3f, perfeito ? 1.05f : .68f, t, .07f, perfeito ? .34f : .24f, 1, 2.3f));
        if (perfeito) {
            talhos.add(new Talho(new Vector3f(peito).add(0, .05f, 0), vai(0, 0, 1), incl(-.12f), 2.88f, 2.4f, .42f, t + .02f, .08f, .26f, 1, 6.1f));
        }
        float z = (float) dir.length();
        chegada = vai(0, 0, z).add(o);
        luz(t, vai(0, PEITO, Math.min(z, 5) * .4).add(o), .9f, 9, 5);
        if (z < .5f) {
            return;
        }
        linhas.add(new Linha(new Vector3f(o).add(0, PEITO, 0), vai(0, PEITO, z - .2).add(o), t, pulo, perfeito ? .55f : .4f));
        esteiras.add(new Esteira(new Vector3f(pe), vai(0, 0, z).add(pe), t, z / pulo, perfeito ? .9f : .65f, false));
        gotas.chao(pe.y);
        for (int i = n(perfeito ? 60 : 30); i > 0; i--) {
            float q = z * gotas.r.f(), g = gotas.r.f();
            gotas.uma(t, vai((gotas.r.f() - .5) * .1, PEITO + (gotas.r.f() - .5) * .08, q).add(o), vai((gotas.r.f() - .5) * 2.4, (gotas.r.f() - .2) * 2, 1 + 2.5 * gotas.r.f()),
                    t + pulo * q / z + .05f + .16f * gotas.r.f(), .25f + .45f * gotas.r.f(), .005f + .009f * g * g, 7);
        }
    }

    private void corta(int quem) {
        Corte c = new Corte(quem, t - .001f, .9f, 5.5f, 1, perfeito ? 1.12f : .86f, perfeito ? 1.7f : 1.25f, 4.4f + cortes.size()).abre(t + .05f, perfeito ? 1.85f : 1.35f);
        cortes.add(c);
        if (c.acha(this)) {
            gotas.respingo(t, c, t + .05f, perfeito ? 120 : 46, perfeito ? 8 : 5);
            if (cortes.size() == 1) {
                luz(t + .05f, new Vector3f(c.p).fma(.5f, c.fora), perfeito ? 1.15f : .7f, 5, perfeito ? 5 : 3.4f);
                if (perfeito) {
                    ripa(t + .05f, vai(0, 0, .4).add(c.p), 2.2f, .28f, .2f);
                }
            }
        }
    }

    @Override
    float fim() {
        return saque < 0 ? INI + toca + 1.4f : fimDosCortes(saque + pulo + 1.1f) + .1f;
    }

    @Override
    void quadro(double agora) {
        Vector3f c = saque < 0 && !cortado() ? poca() : pe;
        float a = t - INI, k = a - toca, jan = exp(-(k / .10f) * (k / .10f)), some = saque >= 0 ? su((t - saque) / .28f) : cortado() ? su(th / .25f) : 0;
        float r = mx(2.3f, .6f, cl(a / toca, 0, 1)) - .12f * Math.max(0, Math.min(t, saque < 0 ? t : saque) - INI - toca);
        circulo.em(t, c, r * su(a / .10f) + .5f * some, .85f, 1 + .9f * jan, some, .7f, .34f + .40f * jan, .9f).onda(c.x, c.z, k, 1);
        if (k < .02f && some < 1) {
            outro.em(t, new Vector3f(c).add(0, .006f, 0), .6f, .25f, .5f + .4f * su((a - toca * .57f) / .3f), Math.max(some, 1 - su(a / .2f)), 0, .13f, 1.2f);
        } else {
            outro.apaga();
        }
        float clique = saque < 0 ? 0 : (perfeito ? 1.15f : .8f) * cai(t - saque - pulo - .1f, 6);
        janela = saque < 0 && !cortado() ? jan : 0;
        float carga = saque >= 0 || cortado() ? 0 : .30f * su((a - .1f) / .4f) + .75f * jan;
        bainha = Math.max(carga, clique);
        lamina = saque >= 0 ? 1.5f * exp(-Math.max(0, t - saque - pulo - .1f) * 5) : .35f * carga;
        ate = saque >= 0 ? .9f : .02f + .22f * carga;
        if (chegada != null) {
            anel(chegada, t - saque - pulo, .5f, perfeito ? 1.5f : 1, .34f, 12);
        } else {
            volLiga = false;
        }
        claro(vai(0, .8, .4).add(c), (.25f + .9f * jan) * (1 - some), 2.6f + jan);
    }
}
