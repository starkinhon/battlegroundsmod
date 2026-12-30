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
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Quebra;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Raio;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Raikoho (C), Hado 63 (golpes/raikoho.js): golden arcs wind round his hand, a thick crooked bolt with branches goes out, and a
// bunch of golden balls swells one after the other where it lands. When it goes and where it lands come from the server.
final class AtoRaikoho extends AtoAizen {
    static final String SKILL = "aizen.raikoho";
    private static final float INI = .4f, T0 = INI + .7f, HIT = T0 + .1f, FIM = HIT + 5.2f, ZB = 32, RE = 10;
    private static final int NB = 15;

    // the landing point's: the page with its (0, 0, 32) there
    private final Espaco golpe = espaco();
    private final Nucleo nuc;
    private final Fios puxa;
    private final Raio arcos;
    private final Sorte r = new Sorte(41);
    private Brasas brasa;
    private Raio raio, varre;
    private boolean foi, chao;
    // from the anchor: the hand when it went, and the ground under where it lands
    private Vector3f de = new Vector3f(), c = new Vector3f();
    private float longe = 31;

    AtoRaikoho(int dono, Vec3 pes, double agora) {
        super("raikoho", dono, pes, agora, INI);
        v.set("uCorL", 1, .70f, .20f).set("uCorL2", 1, .78f, .26f).set("uQ1", .9f, .38f, .02f).set("uQ2", 1.12f, .92f, .4f).set("uEsc", .5f).set("uOndaC", 1.1f, .85f, .35f).set("uR", RE);
        bloom = .20f;
        float[] bl = new float[NB * 4], bt = new float[NB];
        for (int i = 0; i < NB; i++) {
            double a = i * 2.4 + r.d() * .6, el = i == 0 ? 0 : i < 7 ? .15 + .35 * r.d() : .75 + .6 * r.d(), d = i == 0 ? 0 : RE * (.42 + .24 * r.d());
            bl[i * 4] = (float) (Math.cos(a) * Math.cos(el) * d);
            bl[i * 4 + 1] = (float) (i == 0 ? 1.5 : Math.sin(el) * d * 1.05 + .6);
            bl[i * 4 + 2] = (float) (Math.sin(a) * Math.cos(el) * d);
            bl[i * 4 + 3] = (float) (i == 0 ? 5.4 : 2.1 + 2.3 * r.d());
            bt[i] = (float) (i == 0 ? 0 : .03 + .30 * r.d());
        }
        vol.set("uBl", bl).set("uBt", bt).set("uEsq", 5).set("uPal", 2);
        nuc = new Nucleo(this, casa, 4, 5, 2);
        arcos = new Raio(this, casa, 200, 2, 8);
        List<Fio> f = new ArrayList<>();
        Sorte s = new Sorte(42);
        // round the hand, wherever that is: they are drawn to it (presa)
        for (int i = 0; i < 40; i++) {
            float quando = INI + .62f * i / 40;
            Vector3f d = Reiatsu.un(s);
            f.add(new Fio(new Vector3f(-.32f, 1.42f, 1).fma(.9f + .9f * s.f(), d), new Vector3f(), 3 * (s.f() - .5f), quando, .16f + .14f * s.f(), .5f, .008f + .014f * s.f()));
        }
        puxa = new Fios(this, casa, f, 26, 2, true, 0, 2);
    }

    boolean espera() {
        return !foi && !cortado();
    }

    void dispara(Vec3 mao, Vec3 fim, double agora) {
        foi = true;
        acerta(agora, T0);
        de = rel(mao);
        Vector3f e = rel(fim);
        float y = chao(e);
        chao = !Float.isNaN(y);
        c = new Vector3f(e.x, chao ? y : e.y - .7f, e.z);
        rumo(e.x - de.x, e.z - de.z);
        poeEm(golpe, c, rx, rz, ZB, 1);
        golpe.piso = chao ? 0 : -1000;
        longe = de.distance(e);
        poe("uImp", c);
        v.set("uRaso", c.y - .5f);
        raio = new Raio(this, golpe, 900, 2, 8);
        varre = new Raio(this, golpe, 400, 2, 8);
        List<Brasa> l = new ArrayList<>();
        for (int i = 0; i < 280; i++) {
            Vector3f d = Reiatsu.un(r);
            d.y = Math.abs(d.y);
            Vector3f p = new Vector3f(0, 0, ZB).fma(4 * r.f(), d);
            l.add(new Brasa(p, d.mul(14 + 30 * r.f()).add(0, 6 * r.f(), 0), HIT + .05f + (i < 120 ? .1f : .5f) * r.f(), .7f + 1.6f * r.f(), .06f + .20f * r.f() * r.f(), 2));
        }
        brasa = new Brasas(this, golpe, l, -1.5f, 9, 0, 2);
        voam(18, 21, 100, .22f, golpe, HIT - .06f, HIT + .8f);
        if (chao) {
            Tinta.depois(HIT - T0, () -> Tinta.anel(mundo(c), 1.6, 16, 2.2));
        }
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        if (p.z < ZB - 9) {
            return r.f() < .7f ? null : new Vector3f(Math.signum(p.x + .01f) * (3 + 4 * r.f()), 4 + 5 * r.f(), 3 * r.f());
        }
        Vector3f d = new Vector3f(p.x, Math.abs(p.y + 6) + 2, p.z - ZB).normalize();
        if (d.z < 0) {
            d.z *= .45f;
        }
        return d.mul(12 + 16 * r.f()).add(0, 5 + 7 * r.f(), 0);
    }

    @Override
    float fim() {
        return foi ? FIM : 1e6f;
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
        return mundo(foi ? c : pe);
    }

    @Override
    void quadro(double agora) {
        if (!foi) {
            pe = pes();
            rumoDe(entidade());
            casa.em(pe, rx, rz, 1);
            if (t > T0 + .9f) {
                // it never went: he was stopped
                corta(agora);
            }
        }
        float tt = foi ? t : Math.min(t, T0 - .02f), q = foi ? t - HIT : -1, qt = foi ? t - T0 : -1, k = cl((tt - INI) / .7f, 0, 1), viva = foi || !cortado() ? 1 : corta;
        Vector3f m = casa.dentro(foi ? de : mao());
        nuc.em(m, (t < INI ? 0 : !foi ? .05f + .27f * su(k) * (1 + .1f * Mth.sin(t * 60)) : .5f * (1 - su((qt - .1f) / .4f))) * viva * (olhos(entidade()) ? .45f : 1), .1f);
        puxa.em(tt, m);
        puxa.m.ve &= !foi && !cortado();
        int ea = (int) Math.floor(t * 14);
        arcos.em(ea, ep -> lacos(ep, m, k), t > INI + .06f && (!foi || qt < .1f) ? viva : 0, 0, .05f);
        float pul = 1 + .10f * Mth.sin(t * 43) + .07f * Mth.sin(t * 71);
        v.set("uLuz2", 0).set("uOnda", -1).set("uOndaF", 0).set("uBrasa", 0);
        if (!foi) {
            luz(casa, m, .3f, 5, (t < INI ? 0 : k * pul * (.8f + .4f * Reiatsu.ha(ea))) * viva);
            return;
        }
        raio.em((int) Math.floor(qt * 10), this::tronco, qt > 0 && qt < .95f ? eo(qt / .07f, 3) * (1 - .35f * su((qt - .4f) / .5f)) * (1 + .25f * Mth.sin(t * 70)) : 0, su((qt - .42f) / .5f), .22f * exp(-qt * 5) - .05f);
        varre.em((int) Math.floor(q * 11), AtoRaikoho::rente, chao && q > .04f && q < 1.5f ? 1 - .5f * su(q / 1.5f) : 0, .6f * su((q - .8f) / .7f), .05f);
        brasa.em(t);
        if (q > 0 && q < 5) {
            fumo(golpe, new Vector3f(0, 5, ZB), 18.5f, 58);
            vol.set("uPiso", chao ? -5 : -1000).set("uK1", 0, 0, ZB, q + .02f).set("uK2", su((q - 1.7f) / 3.2f), 0);
        }
        if (q < 0) {
            luz(casa, m, .3f, 5, pul);
        } else {
            luz(golpe, new Vector3f(0, 8, ZB), 6, 26, 1.9f * exp(-Math.max(0, q - .35f) * 1.1f) * pul);
        }
        luz2(golpe, golpe.dentro(new Vector3f(de).lerp(c, .37f)).add(0, 1.5f, 0), 12, qt > 0 && qt < .9f ? .55f * (1 - su((qt - .3f) / .6f)) * pul : 0);
        if (chao) {
            v.set("uOnda", q > 0 ? q * 48 : -1).set("uOndaF", q > 0 ? .35f * exp(-q * 3) : 0).set("uBrasa", q > .1f ? exp(-Math.max(0, q - 1) * .8f) : 0);
            if (q > 0) {
                queima(c, Math.min(12, 60 * q), .7f * exp(-Math.max(0, q - .6f)), 5 * su(q));
            }
        }
        if (q > 0 && q < .5f) {
            Tinta.dobra(mundo(golpe.fora(0, 3, ZB)), 34, .7f * (1 - q / .5f), 2, eo(q / .5f, 2) * .95f);
        }
    }

    // Loops that leave the ball in his hand and come back to it, and two that lick the ground.
    private List<Galho> lacos(int ep, Vector3f m, float c) {
        Sorte r = new Sorte(900 + ep);
        List<Galho> l = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Vector3f a = Reiatsu.un(r), b = Reiatsu.un(r), n = new Vector3f(a).cross(b).normalize();
            float r0 = (.30f + .55f * r.f()) * (.4f + .6f * c), ab = 1.6f + 2.6f * r.f();
            List<Vector3f> p = new ArrayList<>();
            for (int k = 0; k <= 12; k++) {
                float s = k / 12f;
                p.add(new Vector3f(a).rotateAxis(s * ab, n.x, n.y, n.z).mul(r0 * (.45f + 1.1f * Mth.sin(Mth.PI * s)) * (.86f + .28f * r.f())).add(m));
            }
            l.add(new Galho(p, .035f + .03f * r.f(), true, i % 2 == 1 ? .4f : 0));
        }
        if (m.y < 3) {
            for (int i = 0; i < 2; i++) {
                Vector3f p = new Vector3f(m).add((r.f() - .5f) * 2.6f, 0, .2f + r.f() * 1.6f);
                p.y = .03f;
                l.addAll(Reiatsu.quebra(r, new Vector3f(m), p, .16, .22, 1, .028, new Quebra(true, 1, 1, .03f)));
            }
        }
        return l;
    }

    // The bolt: three that twist together, with branches to every side.
    private List<Galho> tronco(int ep) {
        Sorte r = new Sorte(300 + ep);
        Vector3f a = golpe.dentro(de), b = new Vector3f(0, 1, ZB);
        double k = Math.max(.3, Math.min(1, longe / 31)), p = Math.max(.6, k);
        float piso = chao ? .2f : Float.NaN;
        List<Galho> l = Reiatsu.quebra(r, a, b, 1.5 * k, 1.7 * p, 12, .62, new Quebra(false, .75f, 1.3f, piso));
        l.addAll(Reiatsu.quebra(r, a, b, 2.3 * k, 1.5 * p, 7, .24, new Quebra(false, .8f, 1.2f, piso)));
        l.addAll(Reiatsu.quebra(r, a, b, 2.9 * k, 1.9 * p, 5, .15, new Quebra(false, .8f, 1, piso)));
        return l;
    }

    // Bolts that sweep the ground round the burst.
    private static List<Galho> rente(int ep) {
        Sorte r = new Sorte(700 + ep);
        List<Galho> l = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            float a = r.f() * 6.283f, d0 = 6 + 3 * r.f(), d1 = d0 + 6 + 9 * r.f();
            Vector3f p = new Vector3f(Mth.cos(a) * d0, 3 + 5 * r.f(), ZB + Mth.sin(a) * d0);
            float x = Mth.cos(a + .3f * (r.f() - .5f)) * d1;
            l.addAll(Reiatsu.quebra(r, p, new Vector3f(x, .1f, ZB + Mth.sin(a + .3f * (r.f() - .5f)) * d1), 1.1, 1.1, 3, .17, new Quebra(true, 1, 1, .1f)));
        }
        return l;
    }

    @Override
    void camera(Lente l, float k) {
        float tt = foi ? t : Math.min(t, T0), q = foi ? t - HIT : -1, qt = tt - T0, g = lento((tt - INI) / .7f) * (1 - su(qt / .12f)), volta = 1 - lento((q - 3.6f) / 1.5f);
        l.d = 4 - .9f * k * g + 2.2f * k * su(qt / .15f) * volta;
        l.alto = .15f + .5f * k * su(q / .5f) * volta;
        l.sobe = 4.5f * k * lento(q) * volta;
        l.fov = 70 - 5 * k * g + 9 * k * su(qt / .06f) * (1 - su((q - .3f) / 1));
    }
}
