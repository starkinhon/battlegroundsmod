// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// The sand that leaves him under the ground: thick and winding to whoever the Sabaku Kyū is after (X), thin and low to where the
// quicksand will be (B).
final class AtoCorre extends AtoGaara {
    private final Trilha trilha;
    private float foi;

    AtoCorre(int id, Vec3 pos, Vec3 vai, float quanto, boolean fina, double agora) {
        super(SubNet.GA_STREAM, id, -1, pos, vai, 90, .55f, agora);
        trilha = fina ? new Trilha(.30f, .55f, .9f, 5.1f) : new Trilha(.40f, .70f, 1.1f, 1.9f);
        dura(trilha.p);
        pe.y = chao(pe.x, pe.z, pe.y, 1.5f);
        foi = quanto;
        if (quanto < .3f) {
            foi = 0;
            le.um(t, perto(pe, 0, .02, .1), t, 0, GaaraPecas.PI, fina ? 2.8f : 2.4f, fina ? .6f : .8f, .6f, .12f, fina ? .15f : .2f, fina ? 3 : 7, 16);
            if (fina) {
                gr.punhado(r, t, n(40), perto(pe, 0, .05, .1), gira(0, 1, .3), 3, t, .6f, .06f, .3f, .3f, .8f, 1, pe.y + .02f);
                po.leva(r, t, n(8), perto(pe, 0, 0, .1), t, .05f, .3f, true, 2.4f, .5f, .8f, .24f, -1, 0, .05f);
            }
        }
    }

    @Override
    void anda() {
        Vector3f alvo = rel(pos.add(dir));
        float longe = alvo.distance(pe);
        rumo(alvo.x - pe.x, alvo.z - pe.z);
        trilha.em(this, t, pe, alvo, a * (longe + .3f), acaba < 0 ? b : Math.max(b, su((t - acaba) / .3f)));
        float passo = (a - foi) * longe;
        if (passo > 0 && acaba < 0) {
            for (int i = tantos(passo / Math.max(dt, .004f) * 10); i > 0; i--) {
                float k = mx(foi, a, r.f());
                int l = r.d() < .5 ? -1 : 1;
                Vector3f p = perto(new Vector3f(pe).lerp(alvo, k), l * .5 * r.d(), 0, 0);
                p.y = chao(p.x, p.z, p.y, 4) + .15f;
                grao(p, gira(l * 2 * r.d(), 1.5 + 1.8 * r.d(), 2.8), t, .6f + .5f * r.f(), tam() * .9f, 14, p.y - .15f);
            }
        }
        foi = Math.max(foi, a);
    }

    @Override
    float resta() {
        return .9f;
    }
}
