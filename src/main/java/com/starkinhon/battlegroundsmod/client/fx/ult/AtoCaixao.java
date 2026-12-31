// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Sabaku Kyū (X, or the hand that grabbed): the sand winds up the legs and closes on the whole body but the face. X again wrings it
// like a wet cloth and it bursts; left alone it crumbles.
final class AtoCaixao extends AtoGaara {
    private final Pele casca = dura(new Pele("ga_caixao", 70, 90, true, .34f)), saia = dura(new Pele("ga_saia", 26, 64, true, .34f));
    private final Fita fa = fita(.20f, 5, .7f, .85f), fb = fita(.13f, 6, .8f, .85f);
    private final boolean inteiro;
    private LivingEntity quem;
    private float larg = 1, alto = 1, estouro = -1, aperto = -1, rostoX, rostoZ = -1;

    AtoCaixao(int id, Vec3 pos, Vec3 tam, float subiu, double agora) {
        super(SubNet.GA_COFFIN, id, -1, pos, null, 150, .70f, agora);
        inteiro = subiu < .5f;
        mede((float) Math.max(.5, tam.x));
        if (inteiro) {
            po.leva(r, t, n(14), pe, t, .5f, .8f * larg, true, 1.8f, .7f, 1, .34f, -1, 0, .05f);
        }
    }

    // As tall as whoever is in it (the face has to come out at the window) and as wide as the server says.
    private void mede(float diz) {
        quem = preso(pe, 1.3f, quem);
        larg = quem == null ? diz : Math.max(diz, quem.getBbWidth() / .6f * .85f);
        alto = quem == null ? diz : Math.max(.5f, quem.getBbHeight() / 1.8f);
    }

    @Override
    void anda() {
        float w = t - INI + (inteiro ? 0 : 1), sq = (float) dir.y, x = estouro < 0 ? -1 : t - estouro;
        if (acaba < 0) {
            mede((float) Math.max(.5, dir.x));
        }
        // idle, the server's squeeze only breathes (up to .04)
        float ap = su(cl((sq - .05f) / .9f, 0, 1));
        aperto = estouro >= 0 ? 1 : ap;
        if (quem != null) {
            float yaw = (quem instanceof net.minecraft.world.entity.player.Player && FxAnchor.firstPersonSelf(quem.getId()) ? quem.getViewYRot(UltCena.parcial()) : Mth.rotLerp(UltCena.parcial(), quem.yBodyRotO, quem.yBodyRot)) * Mth.DEG_TO_RAD;
            rostoX = -Mth.sin(yaw);
            rostoZ = Mth.cos(yaw);
        }
        float some = estouro >= 0 ? su(x / .16f) : acaba >= 0 ? su((t - acaba) / .55f) : 0;
        casca.ve = a > .01f && some < 1;
        casca.u.set("uK", t).set("uC", pe.x, pe.y, pe.z).set("uF", larg, a, aperto, some).set("uJ", rostoX, rostoZ, su((w - .5f) / .2f) * (1 - su(aperto / .6f)), alto);
        GaaraPecas.saia(saia, t, pe, 1.45f * larg, .70f * larg, .5f * su(w / .3f), acaba < 0 ? 0 : su((t - acaba) / .4f));
        float li = inteiro && acaba < 0 ? su((w + .05f) / .15f) * (1 - su((w - .62f) / .25f)) : 0;
        fa.em(t, li, vira(w, 0, 1.5f, 2.2f, 1));
        fb.em(t, li, vira(w, 2.6f, 1.15f, 1.7f, .9f));
        if (acaba < 0) {
            for (int i = tantos(90); i > 0; i--) {
                double g = r.d() * 6.283, y = 2.1 * r.d() * alto * a;
                gr.um(t, v3(pe.x + Math.cos(g) * .72 * larg, pe.y + y, pe.z + Math.sin(g) * .72 * larg), v3(Math.cos(g) * .6, .3 * r.d(), Math.sin(g) * .6), t, .8f + .6f * r.f(), tam() * .8f, 10, pe.y + .02f);
            }
        }
        if (x >= 0) {
            dobra(perto(pe, 0, 1.3 * alto, 0), 6 * larg, .6f, x, .35f);
        }
    }

    // One of the two tongues of sand that climb round the legs while it closes.
    private Fita.Caminho vira(float w, float f, float raio, float sobe, float achata) {
        return u -> {
            float g = Math.max(0, w * 1.25f - u * .55f), y = sobe * cl(g / .75f, 0, 1), an = f + g * 9.5f, q = mx(raio, .62f, cl(g / .5f, 0, 1)) * larg;
            return v3(pe.x + Math.cos(an) * q, pe.y + .05 + y * alto, pe.z + Math.sin(an) * q * achata);
        };
    }

    @Override
    void ultima(Vec3 dir, float a, float b) {
        if (dir.y > .9) {
            estoura();
            return;
        }
        for (int i = n((int) (420 * this.a)); i > 0; i--) {
            double y = 2.3 * r.d() * this.a, g = r.d() * 6.283;
            gr.um(t, v3(pe.x + Math.cos(g) * .7 * larg, pe.y + y * alto, pe.z + Math.sin(g) * .7 * larg), v3(Math.cos(g) * .7 * r.d(), -.3, Math.sin(g) * .7 * r.d()), t + .45f * (1 - (float) y / 2.3f) + .1f * r.f(), .9f + .8f * r.f(), tam(), 12, pe.y + .02f);
        }
        po.leva(r, t, n(12), perto(pe, 0, .1, 0), t + .2f, .3f, .7f * larg, true, 2, .6f, 1.3f, .42f, -1, 0, .05f);
    }

    // Three sheets, each from a height of its own, and what is left rains down.
    private void estoura() {
        estouro = t;
        float g = (float) Math.sqrt(larg);
        le.um(t, perto(pe, 0, 1.25 * alto, 0), t, 0, GaaraPecas.PI, 14 * g, .34f, 1.15f, .30f, .35f * larg, 3.1f, 15);
        le.um(t, perto(pe, 0, .7 * alto, 0), t + .02f, 0, GaaraPecas.PI, 10 * g, .80f, 1.35f, .34f, .4f * larg, 17.7f, 15);
        le.um(t, perto(pe, .05, 1.6 * alto, 0), t + .01f, 0, GaaraPecas.PI, 11 * g, 1.30f, 1.6f, .38f, .2f * larg, 29.3f, 15);
        le.um(t, perto(pe, 0, .03, 0), t + .05f, 0, GaaraPecas.PI, 5.4f * g, .14f, .8f, .16f, .7f * larg, 40.9f, 16);
        for (int i = n(1100); i > 0; i--) {
            double k = r.d() * 6.283, y = .1 + 2.1 * r.d(), f = (1.5 + 8 * r.d() * r.d()) * g;
            Vector3f p = v3(pe.x + Math.cos(k) * .4 * larg, pe.y + y * alto, pe.z + Math.sin(k) * .4 * larg);
            grao(p, v3(Math.cos(k) * f, (y - .6) * 3.4 + 4 * r.d(), Math.sin(k) * f), t + .03f * r.f(), 1.1f + 1.2f * r.f(), tam() * 1.2f, 13, pe.y);
        }
        po.leva(r, t, n(30), perto(pe, 0, .1, 0), t + .02f, .05f, .8f * larg, true, 8 * g, 1.2f, 1.3f, .46f, -1, 0, .05f);
        po.leva(r, t, n(9), perto(pe, 0, .5, 0), t + .15f, .4f, .8f * larg, false, .8f, 2.6f, 1.8f, .75f, -1, 0, .05f);
    }

    @Override
    float aperta(Entity e) {
        return e == quem && (acaba < 0 || estouro >= 0 && t - estouro < .1f) ? 1 - .62f * Math.max(0, aperto) : 1;
    }

    @Override
    Vector3f treme(Entity e) {
        return e == quem && acaba < 0 && t > INI + .05f ? new Vector3f(.012f * sin(t * 60), 0, .009f * sin(t * 47)) : null;
    }

    @Override
    float resta() {
        return 2.5f;
    }
}
