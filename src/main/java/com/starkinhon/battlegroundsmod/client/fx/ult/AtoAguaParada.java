// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.phys.Vec3;

// Simple Domain (X): still water on the ground that goes with her, its rim burning low and white. Whoever steps in makes a wave, and the
// blade answers by itself, once from each side.
final class AtoAguaParada extends AtoMiwa {
    private static final float R0 = 4;

    // a step in the water
    private record Passo(float x, float z, float t, float forca) {
    }

    private final List<Passo> passos = new ArrayList<>();
    private final Vector3f pisou = new Vector3f();
    private float fecha = -1, bateu = -9;
    private int vez;

    AtoAguaParada(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(MiwaNet.DOMINIO, dono, pos, dir, 83, agora);
        pisa(pe, INI, 1);
        pisou.set(pe);
    }

    private void pisa(Vector3f p, float quando, float forca) {
        passos.add(0, new Passo(p.x, p.z, quando, forca));
        if (passos.size() > 6) {
            passos.remove(6);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 3) {
            fecha = fecha < 0 ? t : fecha;
            return;
        }
        rumo(dir.x, dir.z);
        Vector3f peito = new Vector3f(pes()).add(0, PEITO, 0), p = rel(pos);
        int lado = vez++ % 2 == 0 ? 1 : -1;
        bateu = t;
        pisa(pe, t + .02f, .45f);
        talhos.removeIf(x -> x.foi(t));
        cortes.removeIf(x -> t > x.fim);
        gotas.chao(pe.y);
        if (fase == 1) {
            pisa(p, t - .05f, .9f);
            talhos.add(new Talho(peito, vai(0, 0, 1), incl(.46f * lado), 2.4f, 2, lado > 0 ? .62f : .74f, t, .07f, .26f, lado, 3 + vez * 2.7f));
            Corte x = new Corte((int) b, t + .02f, .61f * lado, 5.5f, 1, .80f, 1.2f, 1 + vez * 3).abre(t + .08f, 1.07f);
            cortes.add(x);
            if (x.acha(this)) {
                gotas.respingo(t, x, t + .08f, 60 + 20 * (vez % 2), 5.5f);
            }
            luz(t, vai(0, PEITO, 2.6).add(pe), .85f, 6, 4);
        } else {
            boolean feixe = b > .5f;
            for (int i = 0; i < (feixe ? 2 : 1); i++) {
                talhos.add(new Talho(new Vector3f(peito).add(0, .2f, 0), vai(0, 0, 1), incl(feixe ? (i == 0 ? .30f : -.30f) : .12f * lado), feixe ? 1.8f : 2.2f, feixe ? 2.6f : 2, .40f, t, .07f, .26f, feixe && i == 1 ? -1 : lado, 3 + vez * 2.7f + i));
            }
            for (int i = n(34); i > 0; i--) {
                Vector3f d = VegetaPecas.un(gotas.r).mul(.9f).add(vai(0, .3, 1)).normalize().mul(2 + 5 * gotas.r.f());
                float g = gotas.r.f();
                gotas.uma(t, p, d, t + .02f * gotas.r.f(), .2f + .4f * gotas.r.f(), .005f + .012f * g * g, 7);
            }
            luz(t, p, .6f, 7, 3);
        }
    }

    @Override
    void corta(double agora) {
        fecha = fecha < 0 ? t : fecha;
    }

    @Override
    float fim() {
        return fecha < 0 ? INI + 8.8f : fimDosCortes(fecha + .6f);
    }

    // Between one cut and the next there is only the water: nothing to light the place with.
    @Override
    boolean quieto() {
        return fecha < 0 && t > INI + .9f && t - bateu > .9f;
    }

    @Override
    void quadro(double agora) {
        if (entidade() == null && fecha < 0) {
            fecha = t;
        }
        Vector3f c = fecha < 0 ? poca() : pe;
        if (c.distanceSquared(pisou) > 1.2f) {
            pisa(c, t, .4f);
            pisou.set(c);
        }
        float bat = cai(t - bateu + .001f, 5), some = fecha < 0 ? 0 : su((t - fecha) / .5f);
        circulo.em(t, c, R0 * eo((t - INI) / .2f, 2) + .5f * some, 1, 1 + .45f * bat, some, 1, .46f + .28f * bat, .85f);
        for (Passo p : passos) {
            circulo.onda(p.x, p.z, t - p.t, p.forca);
        }
        bainha = .8f * cai(t - bateu - .15f, 6);
        lamina = (.12f + 1.4f * cai(t - bateu + .001f, 7)) * (1 - some);
        volLiga = false;
        claro(new Vector3f(c).add(0, .4f, 0), .3f * (1 - su((t - INI - .4f) / .4f)), 5);
    }
}
