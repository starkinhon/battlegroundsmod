// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;

// A ridge of sand running over the ground from one place to another, following the hills on the way.
final class Trilha {
    final Pele p;
    private final float alto, larg;
    private final float[] hs = new float[16];
    private float vista = -9;

    Trilha(float alto, float larg, float balanco, float sem) {
        this.alto = alto;
        this.larg = larg;
        p = GaaraPecas.corrida(balanco, sem);
    }

    // cabeca: blocks from a its head has got to
    void em(AtoGaara de, float t, Vector3f a, Vector3f b, float cabeca, float some) {
        float longe = a.distance(b);
        p.ve = cabeca > .05f && some < 1 && longe > .2f;
        if (!p.ve) {
            return;
        }
        if (t - vista > .1f) {
            vista = t;
            float lx = (b.x - a.x) / longe, lz = (b.z - a.z) / longe;
            for (int i = 0; i < 16; i++) {
                float k = i / 15f, x = UltAto.mx(a.x, b.x, k), y = UltAto.mx(a.y, b.y, k), z = UltAto.mx(a.z, b.z, k);
                // between its two sides: a hole of one block on the way fills up with sand
                float m = de.chao(x, z, y, 5), e = de.chao(x - lz * 1.8f, z + lx * 1.8f, y, 5), d = de.chao(x + lz * 1.8f, z - lx * 1.8f, y, 5);
                hs[i] = Math.max(Math.min(m, e), Math.min(Math.max(m, e), d)) - y;
            }
        }
        p.u.set("uK", t).set("uHs", hs).set("uA", a.x, a.y, a.z).set("uB", b.x, b.y, b.z).set("uF", cabeca, some, alto, larg);
    }
}
