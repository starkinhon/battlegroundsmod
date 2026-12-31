// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Parede;

import net.minecraft.world.phys.Vec3;

// B held, Danku: five leaves come up and melt into one thick plate of glass with the kido's formula inside. Each blow it takes sends
// waves through it, lights the letters round it and opens cracks that close by themselves.
final class AtoVidro extends AtoByakuya {
    private static final float CAI = 4.4f;
    private static final float[] FRIA = {.80f, .80f, 1}, QUENTE = {1, .62f, .52f};

    private final Vector3f c;
    private final Parede parede;
    // where on it, where it came from, when
    private final List<float[]> hits = new ArrayList<>();
    private float acaba = INI + CAI;
    private final Vector3f onde = new Vector3f();

    AtoVidro(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(DANKU, dono, pos, dir, 6, .4f, 0, true, agora, FRIA);
        c = perto(pe, 0, 1.6, 3.2);
        parede = new Parede(c, rx, rz, 5.2f, 3.2f, .18f);
    }

    // 1 something hit it (pos), 2 it is gone
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float a, float b) {
        if (fase >= 2) {
            acaba = Math.min(acaba, t);
            return;
        }
        Vector3f p = rel(pos).sub(c);
        float x = cl(p.x * rz - p.z * rx + (r.f() - .5f) * 1.2f, -2.3f, 2.3f), y = cl(p.y + (r.f() - .5f) * .5f, -1.4f, 1.4f), lado = p.x * rx + p.z * rz < 0 ? -1 : 1;
        hits.add(new float[] {x, y, t});
        if (hits.size() > 6) {
            hits.remove(0);
        }
        onde.set(perto(c, x, y, .28 * lado));
        Vector3f o = perto(c, x, y, .12 * lado);
        for (int i = n(12); i > 0; i--) {
            double k = r.d() * 6.2832, l = .5 + 1.1 * r.d();
            rastros.um(t, o, perto(o, Math.cos(k) * l, Math.sin(k) * l, (.2 + .8 * r.d()) * lado), t + .02f * r.f(), .02f + .015f * r.f());
        }
        treme(onde, .05f);
    }

    @Override
    float fim() {
        return acaba + 1;
    }

    @Override
    boolean quieto() {
        return t > acaba + .65f;
    }

    @Override
    void quadro(double agora) {
        float bate = hits.isEmpty() ? 0 : .7f * exp(-(t - hits.get(hits.size() - 1)[2]) * 5), de = q() - .25f, on = su((de + .1f) / .2f) * (1 - su((t - acaba) / .4f));
        boolean quente = bate > .15f;
        cor(quente ? QUENTE : FRIA);
        luz(quente ? onde : c, .3f, 5, Math.max(bate, .22f * on + .5f * exp(-Math.abs(de - .15f) * 8)));
    }

    @Override
    void veus() {
        if (q() > .12f) {
            parede.desenha(this, t, (q() - .15f) / .42f, Math.max(cl((t - acaba) / .55f, 0, 1), 1 - corta), hits);
        }
    }
}
