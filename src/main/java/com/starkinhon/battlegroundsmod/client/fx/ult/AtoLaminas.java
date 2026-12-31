// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Pano;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Tecido;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.world.phys.Vec3;

// The three cuts (page: laminas.js). Each cut has a drawing of its own, almost white air, then gold, then the whole ruler, and the
// cloth of the cleaver unrolls a little more with each: two turns of it always hold on to the blade, and at the end it rolls back.
final class AtoLaminas extends AtoNanami {
    // when each lands (the server's ticks 4, 8 and 12)
    private static final float[] T = {INI + .2f, INI + .4f, INI + .6f};
    // where the loose end of the cloth leaves the blade
    private static final float PX0 = .50f, PY0 = .057f, LARG = .12f;

    private final Corte[] cortes = {corte(new Corte(NanamiPecas.UM, 1, .35f, .20f, .10f, .55f, 3.1f, .03f)).em(T[0]), corte(new Corte(NanamiPecas.DOIS, 1.15f, .45f, .22f, .45f, .8f, 8.4f, .10f)).em(T[1]),
            corte(new Corte(NanamiPecas.TRES, 1.45f, .55f, .30f, .75f, 1, 12.7f, .06f)).em(T[2])};
    private final Regua re = regua(new Regua(7.3f, NanamiPecas.ANG));
    private final Fita volta = fita(new Fita(Tecido.PANO, 64)), fita = fita(new Fita(Tecido.PANO, 90));
    private final Pano pano = new Pano(30, 7);
    private final Alvo alvo;
    private final float[] bateu = {-1, -1, -1};
    private Matrix4f faca;
    private float comp, claro = 1;

    AtoLaminas(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(NanamiNet.LAMINAS, dono, pos, dir, 33, agora);
        this.alvo = new Alvo(alvo, NanamiPecas.ANG);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        int i = fase - 1;
        if (i < 0 || i > 2 || bateu[i] >= 0) {
            return;
        }
        bateu[i] = t;
        alvo.onde(pos, dir);
        Vector3f rumo = giraCorpo(cortes[i].rumo(), t).normalize();
        // the point someone measured before breaks by itself, with all of its own
        if (i > 0 || !UltCena.quebrou(alvo.id)) {
            bate(alvo, rumo, new float[] {1.7f, 2.1f, 3.4f}[i], new float[] {.06f, .075f, .13f}[i], new float[] {.26f, .28f, .5f}[i], new float[] {1.05f, 1.35f, 2.4f}[i],
                    new float[] {.22f, .24f, .34f}[i], i == 2 ? 20 : 10, i == 2 ? 6 : 0);
        }
        clarao(NanamiPecas.mais(alvo.sete, alvo.d, -.3f), new float[] {.40f, .55f, 1.05f}[i], 7, 3.4f);
        sacode(alvo.p, i == 2 ? .9f : .4f, i == 2 ? 8 : 4);
        if (i == 2) {
            borra(alvo.sete, .2f, 4);
        }
    }

    @Override
    float fim() {
        return T[2] + 1.8f;
    }

    @Override
    boolean quieto() {
        return bateu[0] < 0 || t > Math.max(bateu[2], T[2]) + .8f;
    }

    @Override
    void quadro(double agora) {
        clareia();
        v.set("uVento", bateu[2] > 0 ? 1.2f * exp(-(t - bateu[2]) * 3) : 0);
        if (bateu[2] < 0) {
            alvo.onde();
        }
        faca = lamina();
        if (faca == null) {
            return;
        }
        comp = (.10f + .55f * su((t - T[0] + .04f) / .1f) + .60f * su((t - T[1] + .04f) / .1f) + .75f * su((t - T[2] + .06f) / .14f)) * (1 - .8f * su((t - T[2] - .7f) / .9f)) * Math.max(.05f, corta);
        Vector3f preso = faca.transformPosition(new Vector3f(PX0, PY0, 0));
        claro = luzDo(preso);
        pano.anda(t, preso, comp, chao(preso.x, preso.z, preso.y - 1.2f, 3) + .03f);
    }

    @Override
    void malhas() {
        if (faca == null) {
            return;
        }
        solidas = true;
        // at the end it goes into the blade's own wrap
        float larg = LARG * su((fim() - .1f - t) / .3f) * su((t - INI + .05f) / .12f);
        Vector3f x = faca.transformDirection(new Vector3f(1, 0, 0)).normalize(), preso = faca.transformPosition(new Vector3f(PX0, PY0, 0));
        volta.desenha(this, (u, p, l, n) -> {
            double a = u * 4 * Math.PI, c = Math.cos(a), s = Math.sin(a);
            faca.transformPosition(p.set(PX0 - .13f * (1 - u), -.05f + .107f * raiz(c, .55), .024f * raiz(s, .35)));
            l.set(x);
            faca.transformDirection(n.set(0, (float) c * .3f, (float) s)).normalize();
        }, larg, 1, claro);
        if (t > T[0] - .06f && pano.ha()) {
            Vector3f d = new Vector3f();
            fita.desenha(this, (u, p, l, n) -> {
                pano.em(t, 1, u, p, l, n);
                if (u == 0) {
                    d.set(preso).sub(p);
                }
                // the first span of it lies along the blade, held
                float k = 1 - su(u * comp / .3f);
                p.add(d.x * k, d.y * k, d.z * k);
                float s = x.dot(l) < 0 ? -k : k;
                l.mul(1 - k).add(x.x * s, x.y * s, x.z * s).normalize();
            }, larg, comp, claro);
        }
    }

    private static float raiz(double v, double e) {
        return (float) (Math.signum(v) * Math.pow(Math.abs(v), e));
    }

    @Override
    void frente() {
        if (bateu[2] < 0 && t < T[2] + .15f && !UltCena.medido(alvo.id)) {
            float tr = (bateu[0] < 0 ? 0 : .42f * su((t - bateu[0]) / .05f)) + (bateu[1] < 0 ? 0 : .28f * su((t - bateu[1]) / .05f));
            alvo.regua(re, su((t - INI + .02f) / .2f), -1, tr, 1 - corta);
        }
        for (Corte c : cortes) {
            if (!cortado()) {
                c.desenha(this, t);
            }
        }
        golpes();
    }
}
