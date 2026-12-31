// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.LinkedHashMap;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Batto: Lua Partida (V): the circle is a still lake and a moon shows in it, on the ground (the sky is never touched). One draw all the way
// round, silence, the click, and the moon parts in two together with everyone who was inside.
final class AtoLuaPartida extends AtoMiwa {
    // how often whoever is marked makes a ring in the water again
    private static final float DE_NOVO = 1.3f;

    private final float raio, k, espera;
    private final Map<Integer, Float> marcados = new LinkedHashMap<>();
    private float saque = -1;

    AtoLuaPartida(int dono, Vec3 pos, Vec3 dir, float raio, int ticks, double agora) {
        super(MiwaNet.LUA, dono, pos, dir, 101, agora);
        this.raio = raio;
        k = raio / 12;
        espera = ticks / 20f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            marcados.putIfAbsent((int) b, t);
        } else if (fase == 2 && saque < 0) {
            saque = t;
            rumo(dir.x, dir.z);
            pe.set(rel(pos));
            Vector3f m = new Vector3f(pe).add(0, 1, 0);
            pe.y = chao(pe.x, pe.z, pe.y, 3);
            float w = (float) Math.sqrt(k);
            talhos.add(new Talho(m, vai(-1, 0, .2), new Vector3f(CIMA), raio, 6.28318f, 1.5f * w, t, .12f, .42f, 1, 3.7f));
            talhos.add(new Talho(new Vector3f(m).add(0, .06f, 0), vai(-1, 0, .2), incl(.07f), raio * .55f, 6.28318f, w, t, .10f, .30f, 1, 8.8f));
            int i = 0;
            for (int id : marcados.keySet()) {
                cortes.add(new Corte(id, t + .06f, (i % 4 - 1.5f) * .05f, 8, 1, .95f, 1.6f, 1.7f + 2.3f * i++));
            }
            luz(t, m, .8f, 8, 10 * k);
            luz(t + .2f, vai(0, .6, 2).add(pe), 1.25f, 2.4f, 11 * k);
            ripa(t, m, 9 * k, .18f, .3f);
            gotas.chao(pe.y);
            for (i = n((int) (150 * k)); i > 0; i--) {
                float s = (gotas.r.f() * 2 - 1) * 6.6f * k, g = gotas.r.f(), h = gotas.r.f();
                gotas.uma(t, vai(s * .94, .05, s * .34).add(pe), new Vector3f((gotas.r.f() - .5f) * 2, 2.5f + 4.5f * h * h, (gotas.r.f() - .5f) * 3), t + .22f + .12f * gotas.r.f(), .5f + .6f * gotas.r.f(), .010f + .022f * g * g, 9);
            }
        } else if (fase == 3 && saque >= 0) {
            Corte x = corte((int) b);
            if (x == null) {
                cortes.add(x = new Corte((int) b, t - .05f, 0, 8, 1, .95f, 1.6f, 1.7f + 2.3f * c));
            }
            x.abre(t + .02f * c, 2.4f);
            if (x.acha(this)) {
                gotas.respingo(t, x, t + .02f * c, c < 1 ? 80 : c < 8 ? 55 : 20, 7);
            }
        }
    }

    @Override
    float fim() {
        return saque < 0 ? INI + espera + 1.5f : saque + 2.9f;
    }

    @Override
    void quadro(double agora) {
        if (saque < 0 && entidade() == null) {
            corta(agora);
        }
        Vector3f c = saque < 0 && !cortado() ? poca() : pe;
        // whoever wasn't there any more when it came down has no cut to open
        if (saque >= 0 && t > saque + .5f) {
            cortes.removeIf(x -> x.abre > 1.0e5f);
        }
        float a = saque < 0 ? -1 : t - saque - .2f, some = saque >= 0 ? su((a - 1.5f) / 1.1f) : cortado() ? su(th / .5f) : 0, lu = lento((t - INI - .35f) / 1.1f);
        circulo.em(t, c, raio * eo((t - INI) / .7f, 3), 1, 1.05f + .8f * cai(a, 5), some, 1, .85f + .5f * cai(a, 4), .7f);
        circulo.lua(6.4f * k, lu * (1 - some), a > 0 ? 1.5f * k * eo(a / .9f, 3) : 0, a > 0 ? (.02f + .50f * eo(a / .8f, 3)) * k : saque >= 0 && t > saque + .06f ? .004f : 0, .94f * rz + .34f * rx, -.94f * rx + .34f * rz);
        if (saque >= 0) {
            circulo.onda(c.x, c.z, t - saque, 1.2f).onda(c.x, c.z, a, 1.2f);
        } else {
            for (Map.Entry<Integer, Float> m : marcados.entrySet()) {
                LivingEntity e = AtoSasuke.vivo(m.getKey());
                if (e != null) {
                    Vector3f p = rel(e.getPosition(UltCena.parcial()));
                    circulo.onda(p.x, p.z, (t - m.getValue()) % DE_NOVO, .7f);
                }
            }
        }
        bainha = saque >= 0 ? 1.15f * cai(t - saque - .15f, 5) : (.12f + .34f * su((t - INI - espera + .9f) / .8f)) * (1 - some);
        lamina = saque >= 0 ? 1.6f * exp(-(t - saque) * 4) : 0;
        volLiga = false;
        claro(vai(0, .6, 2).add(c), .42f * su((t - INI) / .8f) * (1 - some), 9 * k);
    }
}
