// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.phys.Vec3;

// Kage Bunshin (X): the seal's chakra lifts a turn of air at his feet; the clones come out of their own smoke (AtoFumo).
final class AtoClones extends AtoNaruto {
    private final Fitas ar = fitas(NarutoPecas.VENTO, 1);
    private final Poeira poeira = poeira(3);

    AtoClones(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NarutoNet.CLONES, dono, pos, dir, 21, agora, AZUL);
        ar.joga(r, t, n(14), new Leva(t + .25f, .5f, .55f, .5f, 1.25f, .7f, .05f, .7f, 0, .05f, .6f));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        Vector3f p = noChao(rel(pos));
        if (temChao(p, .5f)) {
            poeira.leva(r, t, n(9), p, t, .05f, .5f, true, 4.5f, .5f, .6f, .2f, -1, 0, .05f);
        }
    }

    @Override
    float fim() {
        return falou + 1.7f;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void quadro(double agora) {
        luz(pe, .3f, 1, 0);
    }

    @Override
    void frente() {
        ar.desenha(this, t, noChao(pe).add(0, .05f, 0), CIMA, corta, 1);
        po();
    }
}
