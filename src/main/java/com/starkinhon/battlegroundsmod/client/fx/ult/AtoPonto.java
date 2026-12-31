// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.world.phys.Vec3;

// The 7:3 point (page: ponto.js). The ruler is painted in front of the target, the dot runs measuring and locks on the seven; his
// blow on it breaks the ruler in ten. The act is the target's.
final class AtoPonto extends AtoNanami {
    private static final float VAI = .2f;
    private final Regua re = regua(new Regua(1.7f, NanamiPecas.ANG));
    private final Corte corte = corte(new Corte(NanamiPecas.Z, 1.25f, .42f, .26f, .35f, 1, 2.2f, .05f));
    private final Alvo alvo;
    private Regua rua;
    private float mede = INI + .02f, dura, solta = -1, avanca = -1, bate = -1;

    AtoPonto(int dono, Vec3 pos, Vec3 dir, int ticks, int quem, double agora) {
        super(NanamiNet.PONTO, dono, pos, dir, 21, agora);
        this.quem = quem;
        alvo = new Alvo(dono, NanamiPecas.ANG);
        dura = ticks / 20f;
    }

    // Is the ruler on them?
    boolean marcado() {
        return bate < 0 && solta < 0 && !cortado();
    }

    // Did it break just now?
    boolean quebrou() {
        return bate > 0 && t - bate < .1f;
    }

    @Override
    boolean continua() {
        return marcado();
    }

    @Override
    boolean guarda(int kind, int id) {
        return avanca > 0 && kind == SubNet.DASH_TRAIL && id == quem;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == NanamiNet.DE_NOVO) {
            mede = t;
            dura = b / 20f;
            quem = (int) c;
        } else if (fase == NanamiNet.AVANCA && bate < 0) {
            // he steps in: a ruler down the street, as long as his way
            avanca = t;
            pe.set(rel(pos));
            rumo(dir.x, dir.z);
            float comp = (float) dir.horizontalDistance();
            rua = comp < .8f ? null : regua(new Regua(this, -.55f, comp / 2, false, 0, comp, .06f, .22f, 0, 0, 4.1f));
            corte.em(t + VAI);
        } else if (fase == NanamiNet.SAIU) {
            solta = t;
        } else if (fase == NanamiNet.ACERTOU && bate < 0) {
            bate = t;
            alvo.onde(pos, dir);
            bate(alvo, new Vector3f(alvo.eixo).negate(), 3.1f, .12f, .5f, 2.3f, .32f, 20, 3);
            clarao(NanamiPecas.mais(alvo.sete, alvo.d, -.3f), 1.05f, 6, 3.6f);
            borra(alvo.sete, .22f, 4);
            sacode(alvo.p, .9f, 8);
        }
    }

    @Override
    float fim() {
        return bate > 0 ? bate + 1.4f : solta > 0 ? Math.max(solta + .3f, avanca + .7f) : mede + dura + .5f;
    }

    // The ruler alone asks for nothing of the scene, and neither does what is left after the light.
    @Override
    boolean quieto() {
        return bate < 0 || t > bate + .9f;
    }

    @Override
    void quadro(double agora) {
        clareia();
        float q = bate < 0 ? -1 : t - bate;
        v.set("uVento", q > 0 ? 1.2f * exp(-q * 3) : 0);
        if (bate < 0) {
            alvo.onde();
        }
    }

    @Override
    void malhas() {
        if (rua != null) {
            float q = t - avanca;
            rente(() -> rua.desenha(this, su(q / VAI), -1, su((q - .12f) / .08f), su((q - VAI - .15f) / .5f)));
        }
    }

    @Override
    void frente() {
        if (bate < 0) {
            float[] m = NanamiPecas.mede(t, mede, mede + .78f);
            // the second press does not wait for the dot
            alvo.regua(re, m[0], m[1], avanca > 0 ? Math.max(m[2], su((t - avanca) / .08f)) : m[2], solta < 0 ? 1 - corta : su((t - solta) / .25f));
        }
        corte.desenha(this, t);
        golpes();
    }
}
