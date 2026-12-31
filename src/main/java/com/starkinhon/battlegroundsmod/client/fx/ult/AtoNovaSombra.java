// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// New Shadow Counter (B): she waits inside a small circle. The blow only finds her image in the water, that ripples and runs off, and she
// is already at the back of whoever threw it; the cut opens from behind.
final class AtoNovaSombra extends AtoMiwa {
    private final float janelaDura;
    private float levou = -1, atras = -1, abriu = -1, vazio = -1;
    private int quem = -1;
    private Corpo reflexo;
    private boolean tirou;
    private final Vector3f la = new Vector3f();

    AtoNovaSombra(int dono, Vec3 pos, Vec3 dir, int ticks, double agora) {
        super(MiwaNet.CONTRA, dono, pos, dir, 47, agora);
        janelaDura = Math.max(1, ticks) / 20f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && levou < 0) {
            levou = t;
            quem = (int) b;
            gotas.chao(pe.y);
            Vector3f p = pes();
            for (int i = n(110); i > 0; i--) {
                double a = gotas.r.d() * 6.283;
                float g = gotas.r.f();
                gotas.uma(t, new Vector3f(p).add((float) Math.cos(a) * .22f, .1f + 1.65f * gotas.r.f(), (float) Math.sin(a) * .16f),
                        vai(Math.cos(a) * 1.6 * gotas.r.d(), .8 * gotas.r.d(), -1.2 * gotas.r.d() + Math.sin(a)), t + .06f + .35f * gotas.r.f(), .35f + .5f * gotas.r.f(), .006f + .014f * g * g, 9);
            }
            luz(t, vai(0, PEITO, .5).add(p), .8f, 7, 3);
        } else if (fase == 2 && levou >= 0) {
            atras = t;
            rumo(dir.x, dir.z);
            la.set(rel(pos));
            float y = la.y;
            la.y = chao(la.x, la.z, la.y, 3);
            salta(entidade(), pos, yaw(dir.x, dir.z));
            talhos.add(new Talho(new Vector3f(la.x, y + PEITO, la.z), vai(0, 0, 1), incl(-.34f), 2.6f, 2.4f, .85f, t, .07f, .28f, 1, 5.5f));
            cortes.add(new Corte(quem, t + .05f, .74f, 5.5f, -1, .84f, 1.3f, 2.9f));
            luz(t, vai(0, PEITO, .8).add(la), .8f, 7, 3.6f);
        } else if (fase == 3) {
            vazio = t;
        } else if (fase == 4) {
            Corte x = corte((int) b);
            if (x == null) {
                return;
            }
            abriu = t;
            x.abre(t, 2.2f);
            if (x.acha(this)) {
                gotas.respingo(t, x, t, 90, 7);
                luz(t, new Vector3f(x.p).fma(.4f, x.fora), 1, 5, 4);
                ripa(t, vai(0, 0, .4).add(x.p), 1.8f, .24f, .18f);
            }
        }
    }

    @Override
    boolean sumiu(int id) {
        return id == dono && tirou && levou >= 0 && t > levou + .02f && t < levou + .4f && atras < 0;
    }

    @Override
    float fim() {
        return abriu >= 0 ? abriu + 2.3f : atras >= 0 ? atras + 1.1f : levou >= 0 ? levou + 1.2f : vazio >= 0 ? vazio + .5f : INI + janelaDura + .8f;
    }

    @Override
    void quadro(double agora) {
        if (levou >= 0 && !tirou && entidade() instanceof LivingEntity e) {
            reflexo = Corpo.de(e);
            tirou = true;
        }
        if (abriu < 0 && atras >= 0 && t > atras + .6f) {
            cortes.clear();
        }
        if (levou < 0 && !cortado()) {
            poca();
        }
        float a = levou < 0 ? 0 : t - levou, some = levou >= 0 ? su((a - .1f) / .5f) : vazio >= 0 ? su((t - vazio) / .3f) : cortado() ? su(th / .25f) : 0;
        circulo.em(t, pe, 1.1f * (1.4f - .4f * su((Math.min(t, levou < 0 ? t : levou) - INI) / janelaDura)) * su((t - INI) / .08f) + (levou >= 0 ? .5f * eo(a / .5f, 2) : 0),
                .9f, 1 + (levou >= 0 ? .8f * exp(-a * 7) : 0), some, .7f, .26f, 1).onda(pe.x, pe.z, a, 1);
        float c = atras < 0 ? -1 : t - atras;
        if (c > 0 && c < .7f) {
            outro.em(t, la, .5f + .8f * eo(c / .4f, 2), .5f, .8f, su((c - .1f) / .5f), .4f, .2f, 1).onda(la.x, la.z, c, .8f);
        } else {
            outro.apaga();
        }
        bainha = atras >= 0 ? .9f * cai(t - atras - .1f, 6) : levou < 0 ? .28f * su((t - INI) / .3f) * (1 - some) : 0;
        lamina = atras >= 0 ? 1.5f * exp(-(t - atras) * 4.5f) : 0;
        volLiga = false;
        claro(new Vector3f(pe).add(0, .5f, 0), .2f * (1 - some), 2);
    }

    @Override
    void frente() {
        super.frente();
        float q = levou < 0 ? -1 : t - levou - .02f;
        // (through her own eyes only once she has left it)
        if (reflexo != null && q > 0 && q < .62f && (atras >= 0 || !FxAnchor.firstPersonSelf(dono))) {
            float k = q / .62f;
            reflexo.agua(this, q, .25f + 1.2f * k, su((k - .15f) / .85f));
        }
    }

    @Override
    void livra() {
        super.livra();
        if (reflexo != null) {
            reflexo.livra();
        }
    }
}
