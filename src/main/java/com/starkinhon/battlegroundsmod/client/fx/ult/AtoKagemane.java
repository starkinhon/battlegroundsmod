// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Faixa;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Garras;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Tira;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Kagemane (Z): the shadow runs in three lunges with its teeth ahead, opens claws round the target and holds the legs. Kubishibari
// (Z again): it comes off the ground, twists up the body and a hand of five claws closes on the neck.
final class AtoKagemane extends AtoShika {
    private final int alvo;
    private final float leva;
    private final boolean longe;
    private final Faixa faixa = faixa(2.2f, 0);
    private final Garras perna = garras(3, 34, .016f), mao = garras(7, 34, .014f);
    private final Lote gota = lote(ShikaPecas.gotas(ShikaPecas.CINZA));
    private final Poeira poeira = poeira(3);
    // where the target stood last, and how far the shadow had gone when it let go
    private final Vector3f la = new Vector3f();
    private float pego = -1, sobe = -1, sol = -1, ate, ap, bateu = -9;
    private int vinheta;

    AtoKagemane(int dono, Vec3 pos, Vec3 dir, int alvo, int ticks, double agora) {
        super(ShikaNet.KAGEMANE, dono, pos, dir, 11, agora);
        this.alvo = alvo;
        longe = ticks < 0;
        leva = Math.max(1, Math.abs(ticks)) / 20f;
        la.set(rel(pos.add(dir)));
    }

    @Override
    boolean corre() {
        return sol < 0;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            pego = t;
            la.set(rel(pos));
            Vector3f chao = new Vector3f(la.x, ShikaPecas.chao(this, la), la.z);
            if (Math.abs(chao.y - la.y) < 1.5f) {
                poeira.leva(r, t, n(12), chao, t, .05f, .9f, true, 2.2f, .7f, .8f, .16f, -1, 0, .04f);
            }
        } else if (fase == 2) {
            sobe = t;
        } else if (fase == 3) {
            bateu = t;
            Vector3f p = pescoco();
            for (int i = 0; i < 7; i++) {
                double w = r.d() * 6.283;
                ShikaPecas.gota(gota, r, t, new Vector3f(p.x + .3f * cos(w), p.y, p.z + .3f * sin(w)), NarutoPecas.v3(Math.cos(w) * (1.5 + 2 * r.d()), 1 + 1.6 * r.d(), Math.sin(w) * 2), t, .25f + .3f * r.f(), .02f + .02f * r.f(), 9);
            }
        } else if (fase == 4) {
            sol = t;
        }
    }

    private Vector3f pescoco() {
        Entity e = quem(alvo);
        return new Vector3f(la).add(0, e == null ? 1.45f : e.getBbHeight() * .8f, 0);
    }

    private float fecha() {
        return sobe < 0 ? 0 : su(((t - sobe) * 20 - 16) / 28) * (sol < 0 ? 1 : 1 - su((t - sol) / .3f));
    }

    @Override
    float fim() {
        return sol > 0 ? sol + 1.1f : falou + 6;
    }

    @Override
    Vec3 centro() {
        return mundo(new Vector3f(la).add(pes()).mul(.5f));
    }

    // held up by the neck, kicking
    @Override
    Vector3f treme(Entity e) {
        if (e.getId() != alvo || pego < 0) {
            return null;
        }
        float w = t - pego, k = fecha();
        return new Vector3f(rz, 0, -rx).mul(.03f * sin(t * 70) * exp(-w * 7) + .012f * sin(t * 47) * k).add(0, .16f * k, 0);
    }

    @Override
    Quaternionf corpo(Entity e, float parcial) {
        float k = fecha();
        return e.getId() != alvo || k < .01f ? null : inclina(e, parcial, -5 * k - 7 * ap, 1.5f * sin(t * 47) * k);
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        Entity e = quem(alvo);
        if (e != null && sol < 0) {
            la.set(rel(e.getPosition(UltCena.parcial())));
        }
        ap = sol > 0 ? 0 : exp(-(t - bateu) * 5.5f);
        if (pego > 0) {
            dobra(new Vector3f(la).add(0, .7f, 0), 2.6f, .35f, t - pego, .25f);
            dobra(pescoco(), 1.8f, .28f, t - bateu, .2f);
        }
        if (fecha() > .1f && ++vinheta % 6 == 1 && (eu(alvo) || eu(dono))) {
            ScreenFx.vignette(0x050505, .25f * fecha(), 12);
        }
    }

    @Override
    void malhas() {
        Vector3f de = pes();
        float q = t - INI, w = pego < 0 ? -1 : t - pego, s = sol < 0 ? -1 : t - sol, l = (float) Math.hypot(la.x - de.x, la.z - de.z), sb = sobe < 0 ? 0 : cl((t - sobe) / .8f, 0, 1), f;
        if (s < 0) {
            f = w >= 0 ? l : Math.max(l * ShikaPecas.botes(q / leva), longe ? Math.min(Math.min(8, l * .6f), 60 * q) : 0);
            ate = f;
        } else {
            f = ate * (1 - eo(s / .45f, 2));
        }
        float solta = s < 0 ? 1 : 1 - su(s / .25f), g = w >= 0 ? eo(w / .2f, 3) * solta : 0, some = s < 0 ? 1 : 1 - su((s - .3f) / .4f);
        Entity e = quem(alvo);
        faixa.desenha(this, de, la, (longe ? .42f : .3f) + .10f * sb, f, s < 0 ? 1 : 1 - su((s - .45f) / .3f), f * .8f + t * (.25f + 1.2f * sb), g, .95f * su(q / .12f) * some, 1.55f * Math.min(2, corpulento(e)) + .25f * ap,
                1 + (w >= 0 ? 1.4f * exp(-w * 5) : 0) + .8f * ap);
        if (w < 0) {
            return;
        }
        List<Tira> tiras = new ArrayList<>();
        pernas(tiras, e, la, 3, s < 0 ? w / .45f : 1 - s / .2f);
        perna.desenha(this, tiras, 1 + exp(-w * 6) + ap);
        float so = s < 0 ? 1 : 1 - su(s / .28f);
        if (sobe > 0 && so > .02f && e instanceof LivingEntity v) {
            tiras.clear();
            float de0 = (t - sobe) * 20 - 16;
            ShikaPecas.mao(tiras, parte(v, 4), sb * so, de0 * so - (s < 0 ? 0 : 30 * (1 - so)), ap, t);
            mao.desenha(this, tiras, 1 + .9f * ap);
        }
        gota.desenha(this, t);
    }

    @Override
    void frente() {
        po();
    }
}
