// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Brilho;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Sennen Goroshi (Shift+V): gone in the white cloud of a summoning with leaves turning, crouched behind them, silence, a glint on the
// tips of his fingers; and they go up like a rocket, a spiral of smoke behind, until they are a star. The title is the one of before.
final class AtoSennen extends AtoKakashi {
    private final int alvo;
    private final Fumo puf = fumo(Fumo.branca()), sai = fumo(Fumo.clara());
    private final Brilho dedo = new Brilho(), estrela = new Brilho();
    private final Cacos folha = cacos(new Cacos(46, 6, 0, true, new float[][] {{.24f, .46f, .13f}, {.33f, .55f, .16f}, {.45f, .52f, .15f}}));
    private final Nucleo olho = olho();
    private float some = -1, chega = -1, cutuca = -1, est = -1, cai = -1;
    private Vector3f de = new Vector3f(pe), tras = new Vector3f(pe), onde = new Vector3f(pe);
    private int solto;

    AtoSennen(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(KakashiNet.SENNEN, dono, pos, dir, 6, agora);
        this.alvo = alvo;
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.EYES && id == dono || kind == SubNet.KK_SENNEN && id == alvo;
    }

    private void nuvem(Vector3f p, int n, float raio, float esp, float g) {
        for (int i = 0; i < n(n); i++) {
            double a = i * 2.4 + r.d();
            puf.um(t, mais(p, cos(a) * .25, (r.d() - .3) * .8, sin(a) * .25), KakashiPecas.v3(cos(a) * (1.4 + 1.6 * r.d()) * esp, .3 + 1.3 * r.d(), sin(a) * (1.4 + 1.6 * r.d()) * esp), t + .03f * r.f(), .55f + .65f * r.f(), raio * (.6f + .7f * r.f()), g + .03f);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Vector3f p = rel(pos);
        if (fase == 1) {
            some = t;
            de = p;
            nuvem(mais(p, 0, .9, 0), 13, .62f, 1, p.y);
        } else if (fase == 2) {
            chega = t;
            tras = p;
            nuvem(mais(p, 0, .6, 0), 9, .48f, .8f, p.y);
        } else if (fase == 3) {
            cutuca = t;
            onde = p;
            float g = chao(p.x, p.z, p.y - 1, 2);
            for (int i = 0; i < n(18); i++) {
                double a = i * 2.4, k = 3.4 + 1.5 * r.d();
                sai.um(t, KakashiPecas.v3(p.x + cos(a) * .4, g + .12, p.z + sin(a) * .4), KakashiPecas.v3(cos(a) * k, .3 + .4 * r.d(), sin(a) * k), t + .02f * r.f(), .6f + .5f * r.f(), .30f + .35f * r.f(), g + .03f);
            }
        } else if (fase == 4) {
            est = t;
        }
    }

    @Override
    float fim() {
        return cutuca >= 0 ? cutuca + 4.2f : falou + 2.4f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        LivingEntity dele = vivo(alvo);
        float a = (t - INI) * 20, q = ticks(cutuca);
        boolean viva = !cortado();
        if (dele != null && q > 0) {
            Vector3f p = rel(dele.getPosition(UltCena.parcial()));
            // the smoke it leaves, turning round its way up: thick at first
            for (; solto < 60 && q > .3f + 17 * (float) Math.pow(solto / 60f, 1.65); solto++) {
                double g = q * 1.15 + solto * .2;
                float base = UltCena.chao(ancora, p.x, p.z, p.y);
                sai.um(t, mais(p, cos(g) * .42, .3, sin(g) * .42), KakashiPecas.v3(cos(g) * .9, -1.2 * r.d(), sin(g) * .9), t + .02f, .7f + .7f * r.f(), .20f + .26f * r.f() + .006f * solto, Math.min(base, p.y) + .03f);
            }
            if (cai < 0 && q > 24 && dele.onGround()) {
                cai = t;
                for (int i = 0; i < 8; i++) {
                    double g = i * .8;
                    sai.um(t, mais(p, cos(g) * .4, .1, sin(g) * .4), KakashiPecas.v3(cos(g) * 2.4, .4, sin(g) * 2.4), t + .03f * r.f(), .6f + .5f * r.f(), .3f + .3f * r.f(), p.y + .03f);
                }
            }
        }
        float w = viva && chega >= 0 ? (a - 36) / 9 : -1;
        if (q > 0 && q < 6) {
            dedo.em(onde, 2.4f * eo(q / 2, 3), .4f + q * .06f, 1 - su((q - 2) / 4));
        } else if (w > 0 && w < 1 && q < 0) {
            float k = sin(w * Math.PI);
            dedo.em(mao(-12.5f), .75f * k * (olhos() ? .5f : 1), w * 1.6f, k);
        } else {
            dedo.em(null, 0, 0, 0);
        }
        float s = est < 0 ? -1 : (t - est) * 20 / 12;
        estrela.em(dele == null ? null : meio(dele), s > 0 && s < 1 ? .1f + 3.4f * sin(s * Math.PI) : 0, .3f + s * 1.8f, s > 0 && s < 1 ? 1 : 0);
        poeOlho(olho, .3f, viva && a > 12 && a < 52 ? .8f * su((a - 14) / 5) : 0);
        folha.em(t, (i, o) -> {
            boolean b = i % 2 == 1;
            float t0 = b ? chega : some, u = t - t0 - .02f * h(i, 71), vi = .9f + 1.1f * h(i, 72);
            if (t0 < 0 || u < 0 || u > vi) {
                return false;
            }
            float an = h(i, 73) * 6.283f + 3.4f * u * (b ? -1 : 1), k = .3f + 1.7f * (1 - exp(-u * 2.6f)) * (.5f + .7f * h(i, 74));
            Vector3f c = b ? tras : de;
            o[0] = c.x + cos(an) * k;
            o[1] = c.y + Math.max(.04f, .5f + 1.5f * h(i, 75) + 1.3f * u - 1.5f * u * u);
            o[2] = c.z + sin(an) * k;
            o[3] = (.05f + .05f * h(i, 76)) * (1 - su((u / vi - .75f) / .25f));
            return true;
        });
        luz(onde, .4f, 4, q > 0 ? .5f * exp(-q * .3f) : 0);
        v.set("uCorL", 1, .85f, .5f).set("uVento", q > 0 ? exp(-q * .16f) : 0);
    }

    @Override
    void frente() {
        super.frente();
        dedo.desenha(this);
        estrela.desenha(this);
    }

    @Override
    Vec3 centro() {
        return mundo(chega >= 0 ? tras : de);
    }

    @Override
    void livra() {
        super.livra();
        dedo.livra();
        estrela.livra();
    }
}
