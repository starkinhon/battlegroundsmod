// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.world.phys.Vec3;

// B, the throw of the Campo de Flores: seeds of golden light, each with its own arc, that land as the bed comes out (the bed itself is
// AtoMentes').
final class AtoSementes extends AtoIno {
    private static final float POUSA = 17 * TK;

    AtoSementes(int dono, Vec3 mao, Vec3 dir, double agora) {
        super(InoNet.FLORES, dono, mao, dir, 21, agora);
        cor(1.35f, .66f, .16f);
        Vector3f de = rel(mao), ate = rel(mao.add(dir));
        for (int i = 0, n = n(34); i < n; i++) {
            float a = r.f() * 6.28f, q = 2.6f * (float) Math.sqrt(r.d()), g = 11 + 3 * r.f(), quando = INI + .04f * r.f(), dura = POUSA - .06f + .06f * r.f();
            Vector3f pa = new Vector3f(ate).add((float) Math.cos(a) * q, .05f, sin(a) * q);
            pontos.um(t, new Solto(new Vector3f(de), new Vector3f((pa.x - de.x) / dura, (pa.y - de.y) / dura + g * dura / 2, (pa.z - de.z) / dura), quando, dura, .030f + .024f * r.f(), .01f, g, .05f, InoPecas.OURO[i % 3]));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    void quadro(double agora) {
    }

    @Override
    float fim() {
        return INI + POUSA + .3f;
    }
}
