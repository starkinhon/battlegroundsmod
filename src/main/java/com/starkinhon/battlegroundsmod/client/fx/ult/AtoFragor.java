// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Fragor (V in the evolved form, golpes/fragor.js): a purple flame over his hand with its tips running down, thrown; where it
// lands a golden ball that rises into an amber mushroom under a sky of embers.
final class AtoFragor extends AtoAizen {
    static final String SKILL = "aizen.fragor";
    private static final float INI = .4f, LANCA = INI + .95f, BUM = LANCA + .8f, FIM = BUM + 6.6f, ZB = 48, RR = 24;
    private static final Vector3f MAO = new Vector3f(-.42f, 2.75f, .15f);

    private final Espaco golpe = espaco();
    private final Peca chama;
    private final Fios suga;
    private final Brasas rabo, brasa;
    // in the page round him: where it lands
    private final Vector3f alvo;
    private final Vector3f c;
    private final float s, arco;
    private final boolean chao;

    AtoFragor(int dono, Vec3 mao, Vec3 fim, float raio, double agora) {
        super("fragor", dono, mao, agora, INI);
        s = Math.max(4, raio) / RR;
        Vector3f e = rel(fim), m = rel(mao);
        rumo(e.x - m.x, e.z - m.z);
        pe = entidade() == null ? new Vector3f(m.x, m.y - MAO.y, m.z) : pes();
        casa.em(pe, rx, rz, 1);
        alvo = casa.dentro(e);
        arco = 4.6f * Math.min(1.2f, e.distance(m) / ZB);
        float y = chao(e);
        chao = !Float.isNaN(y);
        c = new Vector3f(e.x, chao ? y : e.y - 1, e.z);
        poeEm(golpe, c, rx, rz, ZB, s);
        golpe.piso = chao ? 0 : -1000;
        bloom = .24f;
        v.set("uCorL", .55f, .26f, 1).set("uCorL2", 1, .56f, .14f).set("uQ1", .85f, .16f, .02f).set("uQ2", 1.12f, .72f, .16f).set("uR", 22 * s).set("uEsc", .5f).set("uRaso", c.y - .5f).set("uCeuT", 1);
        poe("uImp", c);
        vol.set("uEsq", 7.5f).set("uPal", 3);
        Sorte r = new Sorte(59);
        chama = bota("aizen_chama", UltGl.ball(Reiatsu.leve() ? 12 : 20, false), 0, UltGl.SOLIDA, 7, casa);
        chama.u.set("uPal", 0);
        List<Fio> f = new ArrayList<>();
        for (int i = 0; i < 46; i++) {
            Vector3f d = Reiatsu.un(r);
            f.add(new Fio(new Vector3f(MAO).fma(1 + 1.6f * r.f(), d), new Vector3f(d).mul(.15f), 2.5f + 2.5f * r.f(), INI + .7f * r.f(), .22f + .18f * r.f(), .5f, .012f + .022f * r.f()));
        }
        suga = new Fios(this, casa, f, 26, 5, true, 0, 0);
        List<Brasa> l = new ArrayList<>(), b = new ArrayList<>();
        for (int i = 0; i < 130; i++) {
            float q = LANCA + (BUM - LANCA) * r.f();
            Vector3f p = onde(q), v = onde(q + .02f).sub(p).mul(50);
            p.fma(.3f, Reiatsu.un(r));
            l.add(new Brasa(p, v.mul(.12f + .15f * r.f()).fma(1.6f, Reiatsu.un(r)), q, .4f + .7f * r.f(), .02f + .07f * r.f() * r.f(), 1));
        }
        rabo = new Brasas(this, casa, l, .7f, 3, 0, 0);
        for (int i = 0; i < 420; i++) {
            Vector3f d = Reiatsu.un(r);
            d.y = Math.abs(d.y) * .9f + .1f;
            Vector3f p = new Vector3f(0, 0, ZB).fma(6 + 14 * r.f(), d);
            b.add(new Brasa(p, d.mul(14 + 40 * r.f()).add(0, 10 * r.f(), 0), BUM + .05f + .5f * r.f() * r.f(), 2 + 4 * r.f(), .10f + .34f * r.f() * r.f(), 3));
        }
        brasa = new Brasas(this, golpe, b, 1.6f, 8, 0, 3);
        voam(7, 21, 190, .05f, golpe, BUM - .1f, BUM + 1.4f);
    }

    // where the flame is, on the page round him
    private Vector3f onde(float t) {
        float k = cl((t - LANCA) / (BUM - LANCA), 0, 1);
        return new Vector3f(MAO).lerp(alvo, k).add(0, arco * Mth.sin(Mth.PI * k) * (1 - .25f * k), 0);
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        float x = p.x, z = p.z - ZB, q = (float) Math.hypot(x, z) + .1f;
        return new Vector3f(x / q * (10 + 18 * r.f()), 16 + 22 * r.f(), z / q * (10 + 18 * r.f()));
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(t < BUM ? casa.fora(onde(t)) : c);
    }

    @Override
    void quadro(double agora) {
        if (t < BUM && entidade() != null && !entidade().isAlive()) {
            corta(agora);
        }
        float q = cortado() ? -1 : t - BUM, k = eo((t - INI) / .8f, 1.8f);
        if (t < LANCA && entidade() != null) {
            pe = pes();
            casa.o.set(pe);
        }
        Vector3f p = t < LANCA ? new Vector3f(MAO) : onde(t), d = t < LANCA ? new Vector3f(0, -1, .0001f) : onde(t + .02f).sub(onde(t - .02f)).normalize();
        chama.ve = t > INI && t < BUM + .03f && corta > .01f;
        chama.u.set("uO", p.x, p.y + (t < LANCA ? .02f * Mth.sin(t * 9) : 0), p.z, .40f * k * (1 + .06f * Mth.sin(t * 23)) * (t > LANCA ? 1.25f : 1) * corta).set("uDi", d.x, d.y, d.z).set("uQ", t, su((t - LANCA) / .15f));
        suga.em(t, MAO);
        suga.m.ve &= !cortado();
        rabo.em(t);
        rabo.m.ve &= !cortado();
        brasa.em(t);
        brasa.m.ve &= !cortado();
        if (q > 0 && q < 6.3f) {
            fumo(golpe, new Vector3f(0, RR * .55f, ZB), RR * 1.62f, 92);
            vol.set("uO", 0, -1.5f * su(q), ZB, RR).set("uK", q, su((q - 2.6f) / 3.6f), 0, 0).set("uPiso", chao ? -13 : -1000);
        }
        float f = su((t - INI) / .8f) * (1 - su(q / .06f)) * corta, g = q > 0 ? exp(-q * .55f) * su(q / .08f) : 0;
        luz(casa, p, .4f, 7.5f, t < BUM + .03f ? 1.05f * k * (1 + .1f * Mth.sin(t * 31)) * corta : 0);
        luz2(golpe, new Vector3f(0, 7 + 13 * su(q / 2), ZB), 46, 3.1f * g * (1 + .05f * Mth.sin(t * 23)));
        v.set("uDark", q > 0 ? .62f * (1 - su((q - 2.6f) / 2.8f)) : .42f * f + .2f * su((t - BUM + .1f) / .1f) * corta).set("uBrasa", q > 0 && chao ? exp(-q * .45f) : 0);
        if (q > 0) {
            if (chao) {
                queima(c, Math.min(24 * s, 60 * q), 1, 9 * su(q / .8f));
            }
            if (q < .7f) {
                Tinta.dobra(mundo(golpe.fora(0, 6, ZB)), 44 * s, .9f * (1 - q / .7f), 2, eo(q / .7f, 2) * .95f);
            }
        }
    }

    @Override
    void camera(Lente l, float k) {
        float q = t - BUM, f = su((t - INI) / .7f) * (1 - su((t - LANCA) / .4f)), g = lento((q + .25f) / 1.1f) * (1 - lento((q - 4.6f) / 1.6f)) * mx(.4f, 1, s) * k;
        l.d = 4 - .3f * k * f + 5.5f * g;
        l.lado = .95f + .5f * g;
        l.alto = .15f - .35f * k * f + 5.5f * g;
        l.sobe = 7 * g;
        l.fov = 70 + 8 * g;
    }
}
