// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Bolas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Mamona;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Hellzone Grenade (C): twenty balls, no two alike, stop in the air round the target; he closes his hands, they all dive, and the
// blast is one shell of twenty petals of fire, each going out opposite to where its ball came in.
final class AtoHellzone extends AtoPiccolo {
    private static final int MAX = 20;

    private static final class Uma {
        final int id;
        final float nasceu, fq, ph;
        final Vector3f p = new Vector3f(), vel = new Vector3f();
        boolean some;

        Uma(int id, int i, Vector3f onde, float t) {
            this.id = id;
            nasceu = t;
            fq = 1.3f + 1.6f * PiccoloPecas.ha(i + 80);
            ph = PiccoloPecas.ha(i + 90) * 6.283f;
            p.set(onde);
        }
    }

    private final List<Uma> uma = new ArrayList<>();
    private final List<Vector3f> lados = new ArrayList<>();
    private final Bolas bolas = new Bolas(PiccoloPecas.HELLZONE, MAX + 1, 10, 2.4f, .7f);
    private final Agulhas fogo = agulhas(PiccoloPecas.HELLZONE), ar = agulhas(PiccoloPecas.AR);
    private final Vector3f c = new Vector3f(), meio = new Vector3f();
    private Mamona mamona;
    private float fecha = -1, est = -1, pisca = -1, chaoC;

    AtoHellzone(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(GokuNet.HELLZONE, dono, pos, dir, 53, agora, 1, .66f, .22f);
        c.set(rel(pos));
        chaoC = chao(c.x, c.z, c.y - .9f, 6);
    }

    @Override
    boolean guarda(int kind, int id) {
        if (kind == SubNet.KI_BALL) {
            for (Uma u : uma) {
                if (u.id == id) {
                    return true;
                }
            }
        }
        return false;
    }

    // How far into showing up again he is (1 = all there): his body comes out of a streak.
    float chegou() {
        return pisca < 0 || cortado() ? 1 : cl((t - pisca) / .1f, 0, 1);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        Vector3f p = rel(pos);
        switch (fase) {
            case 1 -> {
                if (uma.size() < MAX) {
                    uma.add(new Uma((int) valor, (int) outro, p, t));
                    Vector3f d = new Vector3f(c).sub(p).normalize().add(0, .4f, 0).normalize();
                    fogo.leva(r, t, n(4), p, d, .8f, false, t, .02f, .16f, .5f, .03f, .1f, .4f);
                }
            }
            case 2 -> salta(p, new Vector3f((float) dir.x, (float) dir.y, (float) dir.z), pos.add(dir), valor);
            case 3 -> {
                fecha = t;
                for (Uma u : uma) {
                    Vector3f d = new Vector3f(c).sub(u.p);
                    if (d.lengthSquared() < .01f) {
                        d.set(0, 1, 0);
                    }
                    d.normalize();
                    d.y = d.y * .8f + .18f;
                    lados.add(d.normalize());
                }
            }
            case 4 -> {
                if (est < 0) {
                    explode(p);
                }
            }
            case 5 -> fogo.leva(r, t, n(10), p, null, 1, false, t, .02f, .22f, .9f, .05f, .2f, 1);
            default -> {
            }
        }
    }

    // He is a streak of wind from one point to the other.
    private void salta(Vector3f de, Vector3f d, Vec3 para, float yaw) {
        float l = d.length();
        if (l > .3f) {
            d.div(l);
            for (int i = n(16); i > 0; i--) {
                ar.uma(t, new Vector3f(de).add((r.f() - .5f) * .6f, .2f + 1.6f * r.f(), (r.f() - .5f) * .6f), new Vector3f(d), t - .02f + .05f * r.f(), .20f + .14f * r.f(), l * (.35f + .3f * r.f()),
                        .018f + .035f * r.f(), 0, l * (.45f + .3f * r.f()));
            }
        }
        Vector3f p = new Vector3f(de);
        p.y = chao(p.x, p.z, p.y, 1.2f);
        if (temChao(p, .8f)) {
            saias.mais(p, t, 1.5f, .24f, .55f, .1f + r.f());
        }
        pisca = t;
        salta(entidade(), para, yaw);
    }

    private void explode(Vector3f p) {
        est = t;
        c.set(p);
        float h = borda(p, 3.5f);
        boolean baixo = p.y - h < 5 && h - p.y < 5;
        chaoC = baixo ? h : p.y - 1.5f;
        meio.set(p.x, baixo ? Math.max(h + 1.5f, p.y) : p.y, p.z);
        if (lados.isEmpty()) {
            for (int i = 0; i < MAX; i++) {
                lados.add(FreezaPecas.solto(r));
            }
        }
        mamona = new Mamona(lados, 6.5f);
        for (Vector3f d : lados) {
            fogo.uma(t, new Vector3f(c), new Vector3f(d), t + .02f * r.f(), .4f + .3f * r.f(), 2 + 1.6f * r.f(), .11f, 3, 8 + 4 * r.f());
        }
        if (baixo) {
            Vector3f g = new Vector3f(p.x, h, p.z);
            saias.mais(g, t + .02f, 7.4f, 1.05f, 1.5f, .27f);
            terraLeve.leva(r, t, n(26), g, t + .05f, .05f, 3, 10, 4, 1.6f, .85f, -1, 0);
        }
        impacto(meio, 0xFF730F, 23, 24);
        estala(meio, 0xFFE09E, .24f, 2, 0, 0);
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.2f : est + 2.2f;
    }

    @Override
    void quadro(double agora) {
        float s = t - INI, f = est < 0 ? -1 : t - est;
        Vector3f soma = new Vector3f();
        int quantas = 0;
        for (int i = 0; i < MAX; i++) {
            bolas.some(i);
            if (i >= uma.size() || f > 0) {
                continue;
            }
            Uma u = uma.get(i);
            DbFx.Ponto p = DbFx.ponto(SubNet.KI_BALL, u.id, UltCena.parcial());
            if (p == null || p.fim()) {
                continue;
            }
            falou = t;
            Vector3f onde = rel(p.pos());
            float a = t - u.nasceu;
            if (dt > .0005f) {
                // (what it had before weighs less the longer this frame was)
                Vector3f vai = new Vector3f(onde).sub(u.p).div(dt);
                u.vel.lerp(vai, 1 - exp(-dt * 40));
                u.p.set(onde);
            }
            float ve = u.vel.length(), k = fecha < 0 ? 0 : cl((t - fecha) / .3f, 0, 1), para = a > .36f ? exp(-(a - .36f) * 9) : 0;
            bolas.em(i, onde, p.raio() * su(a / .08f + .3f) * (1 + .35f * para) * corta, ve > .5f ? new Vector3f(u.vel).div(ve) : CIMA, ve > 1.2f ? Math.min(6, ve * .30f) : 0, PiccoloPecas.ha(i + 7), s * (1.5f + u.fq), .12f * k,
                    .22f);
            soma.add(onde);
            quantas++;
        }
        bolas.some(MAX);
        if (f > 0) {
            bolas.em(MAX, meio, 3 * eo(f / .1f, 2) * (1 - su((f - .06f) / .34f)), f * 3, .4f - f, .2f);
            luz(new Vector3f(meio).add(0, .9f, 0), 2, 12, f < .1f ? .06f : 1.6f * exp(-(f - .1f) * 3));
            dobra(c, 8, .75f, f, .34f);
            v.set("uVento", 1.7f * exp(-f * 2.2f));
        } else if (quantas > 0) {
            soma.div(quantas);
            soma.y = chaoC + 2.4f;
            luz(soma, 1.2f, 5.5f, Math.min(1, quantas * .045f) * .6f * (1 + .06f * sin(s * 31)) + (fecha < 0 ? 0 : .5f * cl((t - fecha) / .4f, 0, 1)));
            v.set("uVento", 0);
        } else {
            luz(c, 1, 5, 0);
        }
    }

    @Override
    void malhas() {
        bolas.corpo(this);
        soltos(fogo.l, ar.l);
    }

    @Override
    void frente() {
        poeiras();
        if (est > 0) {
            mamona.desenha(this, meio, (t - est) / 1.55f);
        }
        bolas.halo(this);
    }

    @Override
    Vec3 centro() {
        return mundo(c);
    }

    @Override
    void livra() {
        super.livra();
        bolas.livra();
        if (mamona != null) {
            mamona.livra();
        }
    }
}
