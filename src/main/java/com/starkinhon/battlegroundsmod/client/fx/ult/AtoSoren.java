// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Rukia's B held, Soren Sokatsui: two blue flames are born in her palms and go round each other through the chant, leave braided and
// open into a wheel of fire that climbs turning. The server says when they leave (tick 15) and where to; they get there in 0.2 s.
final class AtoSoren extends AtoRukia {
    private static final float VOO = .2f;
    private final Peca orbes = new Peca("orbes", 26, 26, 2, false), dupla = new Peca("dupla", 120, 34, 2, false), roda = new Peca("roda", 84, 40, 4, false), anel = new Peca("anel", 14, 120, 1, false);
    private final Lote brasas;
    // from her hands to the target, from the anchor
    private Vector3f maos, alvo;
    private float saiu = 999;
    private boolean juntou, abriu, noChao;

    AtoSoren(int dono, Vec3 pos, double agora) {
        super(dono, pos, null, "rukia.soren", 71, agora, RukiaPecas.cacos(15, 1, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.4f, .4f));
        brasas = lote(RukiaPecas.fagulhas(false));
        cor(FOGO);
        // fire over dark grass reads as paint without more glow than the ice has
        bloom = .5f;
        e.poe(new Vector3f(), 0, 1);
        maos = maos();
    }

    private Vector3f maos() {
        if (!olhos && entidade() instanceof LivingEntity l) {
            Vector3f b = new Vector3f(0, -11 * RukiaPecas.PX, 0);
            return parte(l, 0).transformPosition(new Vector3f(b)).lerp(parte(l, 1).transformPosition(b), .5f);
        }
        Entity x = entidade();
        return x == null ? new Vector3f(pe).add(0, 1.25f, 0) : rel(x.getEyePosition(UltCena.parcial()).add(x.getViewVector(UltCena.parcial()).scale(1.2))).add(0, -.5f, 0);
    }

    private void brasa(Vector3f p, Vector3f v, float t, double dura, double g, double s) {
        brasas.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(brasas.quantos() * 2.1), v.x, v.y, v.z, t, (float) dura, (float) g, (float) s);
    }

    // c: 1 they leave for pos, -1 the chant was broken
    void solta(Vec3 pos, float c, double agora) {
        tempo(agora);
        if (c < 0) {
            corta(agora);
            return;
        }
        saiu = t;
        maos = maos();
        alvo = rel(pos);
        Vector3f d = new Vector3f(alvo).sub(maos);
        for (int i = n(40); i > 0; i--) {
            float s = r.f();
            brasa(mais(maos, d, s), v((r.d() - .5) * 2, 1.5 * r.d(), (r.d() - .5) * 2), t + VOO * s, .4 + .4 * r.d(), .02 + .03 * r.d(), 1);
        }
        Tinta.treme(mundo(maos), .05, 8);
    }

    boolean saiu() {
        return saiu < 900;
    }

    // The wheel opens on the ground, or in the air round a point far from it.
    private void abre() {
        float h = (float) (ShikaPecas.piso(ancora.x + alvo.x, ancora.y + alvo.y, ancora.z + alvo.z) - ancora.y);
        noChao = alvo.y - h < 1.9f && alvo.y - h > -.5f;
        alvo.y = noChao ? h : alvo.y - 1.1f;
        for (int i = n(150); i > 0; i--) {
            double a = r.d() * 6.283, q = 3 * Math.sqrt(r.d());
            brasa(v(alvo.x + Math.cos(a) * q, alvo.y + .2 + 1.4 * r.d(), alvo.z + Math.sin(a) * q), v(-Math.sin(a) * 3 + Math.cos(a) * 1.5, 3 + 8 * r.d(), Math.cos(a) * 3 + Math.sin(a) * 1.5),
                    (float) (saiu + VOO + .55 * r.d()), .6 + .8 * r.d(), .025 + .045 * r.d() * r.d(), 2);
        }
        Tinta.treme(mundo(alvo), .17, 5);
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, q = t - saiu - VOO;
        if (!cortado()) {
            if (q < -VOO) {
                maos = maos();
            }
            if (!juntou && t > INI + .05f) {
                juntou = true;
                for (int i = 0; i < 46; i++) {
                    Vector3f d = esfera(r);
                    float w = .5f + .5f * r.f();
                    brasa(mais(maos, d, w), d.mul(-w * 3), (float) (INI + .1 + .5 * r.d()), .35 + .1 * r.d(), .02 + .02 * r.d(), 0);
                }
            }
            if (!abriu && q >= 0) {
                abriu = true;
                abre();
            }
        }
        geada.limpa();
        Vector3f p = q > 0 ? new Vector3f(alvo).add(0, 1.4f, 0) : q > -VOO ? new Vector3f(maos).lerp(alvo, c1(1 + q / VOO)) : maos;
        luz(p, .3f, 10, (q > 0 ? .8f * exp(-q * 2.2f) : .4f * su(n / 10)) * corta);
        if (abriu) {
            dobra(new Vector3f(alvo).add(0, 1.2f, 0), 3.4f, .35f, q, .3f);
        }
    }

    @Override
    void pecas() {
        float n = (t - INI) / .05f, s = t - saiu, q = s - VOO;
        desenha(brasas);
        if (cortado()) {
            return;
        }
        if (n > 2 && s < .06f) {
            float m = Math.min(n, 20);
            orbes.u.set("uA", maos.x, maos.y + .04f, maos.z).set("uF", .13f * su((n - 2) / 8) * (1 - su(s / .06f)) * (olhos ? .7f : 1), m * .32f + pow(m / 15, 3) * 3, su((n - 11) / 4), 0);
            orbes.desenha(this, null);
        }
        if (s > 0 && q < .22f) {
            Vector3f ate = abriu ? new Vector3f(alvo).add(0, 1.1f, 0) : alvo, d = new Vector3f(ate).sub(maos);
            float l = Math.max(.5f, d.length());
            d.div(l);
            dupla.u.set("uA", maos.x, maos.y, maos.z).set("uD", d.x, d.y, d.z).set("uF", l * Math.min(1, s / VOO), l * pow(c1((s - .10f) / .30f), 1.3) * .98f, .40f, s * 9);
            dupla.desenha(this, null);
        }
        if (abriu && q < 1.25f) {
            float ab = eo(q / .22f), qu = pow(c1((q - .25f) / .95f), 1.1);
            if (noChao && q < 1.1f) {
                anel.u.set("uP", alvo.x, alvo.y, alvo.z).set("uF", ab, .9f, qu * 1.15f, 0);
                anel.desenha(this, null);
            }
            roda.u.set("uP", alvo.x, alvo.y, alvo.z).set("uF", .2f + .8f * ab, .25f + .75f * eo(q / .32f, 2), qu, 1.2f - q * 4.6f + 1.3f * q * q);
            roda.desenha(this, null);
        }
    }

    @Override
    Vec3 centro() {
        return mundo(alvo == null ? maos == null ? pe : maos : alvo);
    }

    // The server answers by itself when the chant breaks.
    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    float fim() {
        return saiu > 900 ? INI + 2.5f : saiu + VOO + 2.1f;
    }
}
