// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// Sabaku Taisō (V): the wave stands up all round, curls in and comes down; the middle gives back a column of sand that rains on
// everything.
final class AtoFuneral extends AtoGaara {
    private static final int LADOS = GaaraPecas.ONDA;
    private final Pele onda = dura(GaaraPecas.onda(2.6f, 84, LADOS, false)), cai = veu(GaaraPecas.queda(LADOS * 4 / 5, .62f));
    private final Pele coluna = dura(GaaraPecas.onda(1.5f, 70, 130, true)), colunaCai = veu(GaaraPecas.queda(104, .8f));
    private final Pele fundo = dura(GaaraPecas.redemoinho(.5f, .7f, 3, 48, 110));
    private final float raio, g;
    // when it comes down (< 0: not yet)
    private float bate = -1;
    private boolean bateu;

    AtoFuneral(int id, Vec3 pos, float raio, float alta, float em, double agora) {
        super(SubNet.GA_WAVE, id, -1, pos, null, 260, .68f, agora);
        this.raio = raio;
        g = raio / 10;
        po.l.u.set("uFreio", 2.2f);
        if (alta < 3 && em > .9f) {
            le.um(t, perto(pe, 0, .02, 0), t, 0, GaaraPecas.PI, 5, .75f, 1, .3f, 10.4f * g, 71, 16);
            po.leva(r, t, n(40), pe, t, .7f, 11 * g, true, 3, 1.6f, 1.8f, 1.1f, -1, 0, .05f);
        } else if (em < .1f) {
            // seen for the first time when it had already fallen
            bate = t - 10;
            bateu = true;
        }
    }

    @Override
    void anda() {
        float sy = cl((float) dir.z, .05f, 1), k3 = (1 - sy) / .95f;
        if (bate < 0 && sy < .999f && acaba < 0) {
            // the wave has begun to fall: .15 s to the ground
            bate = t + .15f;
        }
        if (bate >= 0 && !bateu && t >= bate && (acaba < 0 || acaba > bate - .02f)) {
            bateu = true;
            cai();
        }
        float w = bate < 0 || !bateu ? -1 : t - bate;
        if (w > 0) {
            k3 = 1;
        }
        float some = w > 0 ? su((w - .04f) / .5f) : acaba >= 0 ? su((t - acaba) / .6f) : 0;
        float alt = a * PU * g * (1 + .10f * k3);
        GaaraPecas.onda(onda, cai, t, new Vector3f(pe).sub(0, .1f, 0), raio, alt, b * .905f + .8f * k3, 1 - .84f * k3 * k3, some);
        if (w < 0) {
            coluna.ve = colunaCai.ve = fundo.ve = false;
            if (acaba < 0) {
                // the crest frays in the wind
                float r2 = raio * (1 - .5f * cl((b - .12f) / 1.15f, 0, 1));
                for (int i = tantos(320); i > 0; i--) {
                    double q = r.d() * 6.283, x = Math.cos(q), z = Math.sin(q);
                    gr.um(t, v3(pe.x + x * r2, pe.y + alt * (.8 + .25 * r.d()), pe.z + z * r2), v3(-x * 2 * r.d(), -1, -z * 2 * r.d()), t, .9f + .7f * r.f(), tam() * 1.4f, 12, pe.y + .05f);
                }
            }
            return;
        }
        GaaraPecas.redemoinho(fundo, t, new Vector3f(pe).add(0, -1.7f + .6f * su(w / 1.4f), 0), 9.3f * g, w < 3.2f ? 1 - su((w - 2.4f) / .8f) : 0, .8f * (1 - su(w / 2.4f)) + .2f, -5 - 1.6f * eo(w / 2.4f, 3));
        float h = w > 1.9f ? 0 : 15 * eo(w / .55f, 3) - 5 * su((w - .7f) / 1.1f);
        GaaraPecas.onda(coluna, colunaCai, t * 2.2f, new Vector3f(pe).add(0, -2.6f * su(w / .2f), 0), (1.5f + .5f * su(w / .8f)) * g, h * g, -.12f - .75f * su(w / .9f), 1, su((w - .55f) / 1.2f));
        dobra(perto(pe, 0, 3, 0), 26 * g, .75f, w, .6f);
    }

    private void cai() {
        float p = GaaraPecas.PI, q = (float) Math.sqrt(g);
        le.um(t, perto(pe, 0, .1, 0), t, 0, p, 21 * q, 1.40f, 2.3f, .55f, 1.4f, 5.3f, 17);
        le.um(t, perto(pe, .4, .1, -.2), t + .05f, 0, p, 15 * q, 1.12f, 2, .40f, 2.4f, 23.1f, 16);
        le.um(t, perto(pe, 0, .1, 0), t, 0, p, 20 * q, .62f, 1.7f, .30f, 7.5f * g, 41.7f, 15);
        le.um(t, perto(pe, 0, .02, 0), t, 0, p, 17 * q, .30f, 1.3f, .22f, 9.6f * g, 60, 12);
        for (int i = n(1300); i > 0; i--) {
            double k = r.d() * 6.283, d = Math.pow(r.d(), .7) * 13 * g, x = Math.cos(k), z = Math.sin(k);
            Vector3f c = v3(pe.x + x * d, pe.y + 9 + 7 * r.d(), pe.z + z * d);
            gr.um(t, c, v3(x * 2, -1 - 2 * r.d(), z * 2), t + .75f + 1.1f * r.f(), 1.6f + .6f * r.f(), tam() * 1.7f, 13, d < 8 * g ? pe.y - 2.6f : chao(c.x, c.z, pe.y, 4) + .05f);
        }
        for (int i = n(620); i > 0; i--) {
            double k = r.d() * 6.283, d = (4 + 7 * r.d()) * g, f = 6 + 13 * r.d(), x = Math.cos(k), z = Math.sin(k);
            grao(v3(pe.x + x * d, pe.y + .3, pe.z + z * d), v3(x * f, 5 + 12 * r.d(), z * f), t + .05f * r.f(), 1.5f + r.f(), tam() * 2, 15, pe.y);
        }
        po.leva(r, t, n(60), pe, t, .12f, 10.5f * g, true, 26, 3.5f, 2.2f, 2, -1, 0, .05f);
        po.leva(r, t, n(16), perto(pe, 0, 1, 0), t + .3f, .7f, 6 * g, false, 4, 5, 2.4f, 2.1f, -1, 0, -3);
    }

    @Override
    float resta() {
        return bate < 0 ? 1.4f : Math.max(1.4f, bate + 4 - acaba);
    }
}
