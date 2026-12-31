// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The swap with a clone (X again): both ends go up in the same smoke (AtoFumo) and the punch opens a short snail of wind.
final class AtoTroca extends AtoNaruto {
    private final Uzumaki giro = giro(NarutoPecas.VENTO, 1.5f);
    private final Fitas risco = fitas(NarutoPecas.VENTO, 4);
    private final Poeira poeira = poeira(5);
    private final Vector3f c = new Vector3f(), d = new Vector3f(0, 0, 1);
    private float soco = -1, toca = -1;
    private int alvo = -1;

    AtoTroca(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NarutoNet.TROCA, dono, pos, dir, 23, agora, AZUL);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        soco = t;
        alvo = (int) valor;
        rumo(dir.x, dir.z);
        d.set(gira(0, .1, 1)).normalize();
        c.set(perto(rel(pos), 0, .15, -.35));
        risco.joga(r, t, n(11), new Leva(t, .05f, .30f, .15f, .75f, .5f, 0, 2.3f, 0, .07f, .6f));
        Vector3f p = noChao(pes());
        if (temChao(p, .5f)) {
            poeira.leva(r, t, n(12), p, t, .05f, .3f, false, 4, .6f, .6f, .2f, 2.4f, angulo() + 3.1416f, .05f);
        }
        estala(c, 0xF2F7FF, .10f, 2, .18f, 3);
    }

    @Override
    float fim() {
        return soco < 0 ? falou + .9f : (toca < 0 ? soco + 1 : toca) + 1;
    }

    @Override
    boolean quieto() {
        return soco < 0 || t > soco + .5f;
    }

    @Override
    void quadro(double agora) {
        float s = soco < 0 ? -1 : t - soco;
        luz(c, .3f, 1, 0);
        v.set("uVento", s > 0 ? exp(-s * 3) : .3f);
        dobra(c, 2.4f, .5f, s, .25f);
        Entity e = s > .25f && s < 1 && toca < 0 ? quem(alvo) : null;
        if (e != null && e.onGround()) {
            toca = t;
            Vector3f p = noChao(rel(e.position()));
            if (temChao(p, .5f)) {
                poeira.leva(r, t, n(14), p, t, .05f, .5f, true, 4, 1, .8f, .3f, -1, 0, .05f);
            }
        }
    }

    @Override
    void frente() {
        float s = soco < 0 ? -1 : t - soco;
        if (s >= 0) {
            giro.desenha(this, t, new Vector3f(d).mul(.5f * eo(s / .2f, 2)).add(c), new Vector3f(d).negate(), .35f + 1.05f * eo(s / .16f, 3), .35f, cl(s / .30f, 0, 1), t * 14, 1, .12f + .5f * cl(s / .3f, 0, 1));
            risco.desenha(this, t, c, d);
        }
        po();
    }
}
