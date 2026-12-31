// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Estouro;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.world.phys.Vec3;

// His papers going off, all of a chain in one act: folded paper that bursts into lobes of fire, turns to round smoke from outside in
// and leaves burnt bits coming down. The fourth one round somebody his shadow holds opens the pit.
final class AtoEstouro extends AtoShika {
    private record Um(Vector3f p, float raio, float t) {
    }

    private final List<Um> l = new ArrayList<>();
    private final Estouro estouro = new Estouro();
    private final Poeira poeira = poeira(6);
    private float ultimo, poco = -1;
    private final Vector3f buraco = new Vector3f();

    AtoEstouro(int dono, Vec3 pos, Vec3 dir, float raio, float seed, double agora) {
        super(ShikaNet.ESTOURO, dono, pos, dir, dono * 7 + (int) seed, agora);
        fase(2, pos, dir, raio, seed);
    }

    @Override
    boolean junta() {
        return true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float raio, float seed) {
        ultimo = t;
        if (fase == 2) {
            Vector3f p = rel(pos), vai = dir.lengthSqr() > .01 ? rel(ancora.add(dir)).normalize(.6f) : new Vector3f(r.f() - .5f, 0, r.f() - .5f).mul(.7f);
            l.add(new Um(p, raio, t));
            estouro.mais(r, t, p, raio, t, vai, ha(seed * .37), FxConfig.effectQuality() > 1 && l.size() < 7, poeira);
            estala(p, 0xFFDB9E, .10f, 2, .18f, 4);
        } else if (fase == 3) {
            poco = t;
            buraco.set(rel(pos));
            poeira.leva(r, t, n(12), buraco, t + .05f, .05f, 2.3f, true, 6.5f, 1.2f, 1.2f, .26f, -1, 0, .05f);
            poeira.leva(r, t, n(7), new Vector3f(buraco).sub(0, 1, 0), t + .55f, .5f, 1.5f, false, 1, 3, 1.5f, .34f, -1, 0, .05f);
        }
    }

    @Override
    float fim() {
        return ultimo + 3.1f;
    }

    @Override
    boolean quieto() {
        return t > ultimo + 1;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        Um m = null;
        float f = 0;
        for (Um u : l) {
            float k = t - u.t, q = exp(-k * 6) * u.raio;
            if (q > f) {
                f = q;
                m = u;
            }
            dobra(new Vector3f(u.p).add(0, .9f, 0), u.raio * 1.9f, .5f, k, .3f);
        }
        l.removeIf(u -> t - u.t > 1.6f);
        if (m != null) {
            luz(new Vector3f(m.p).add(0, m.raio * .55f, 0), .8f, m.raio * 2.3f, 1.35f * exp(-(t - m.t) * 5));
        }
        v.set("uVento", 1.6f * exp(-(t - ultimo) * 2.2f));
        anel(buraco, poco < 0 ? -1 : t - poco - .02f, 1.4f, 5.5f, 1, 14);
    }

    @Override
    void malhas() {
        estouro.desenha(this, t);
    }

    @Override
    void frente() {
        po();
    }

    @Override
    void livra() {
        super.livra();
        estouro.livra();
    }
}
