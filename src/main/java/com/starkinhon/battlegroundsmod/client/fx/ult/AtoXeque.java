// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Bombas;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Garras;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Mar;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Tira;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Xeque-mate (V): the sea of shadow runs out in points and opens his shogi board inside, whose lines are gaps where the ground shows.
// The house of each one it caught lights up as a paper climbs their body, and they go off in order (AtoEstouro).
final class AtoXeque extends AtoShika {
    private static final float RAIO = 16, CASA = 3.56f, AJOELHA = 1;

    private static final class Preso {
        int id, i;
        final Vector3f pe = new Vector3f();
        float bum;
        boolean foi;
    }

    private final Mar mar = new Mar();
    private final Bombas bombas = new Bombas();
    private final Garras perna = garras(24, 30, .016f);
    private final Lote selo = lote(ShikaPecas.selos()), pio = lote(ShikaPecas.gotas(ShikaPecas.FOGO));
    private final List<Preso> presos = new ArrayList<>();
    private float pego = -1, some = -1;

    AtoXeque(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(ShikaNet.XEQUE, dono, pos, dir, 53, agora);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            pego = pego < 0 ? t : pego;
            Preso p = new Preso();
            p.id = (int) b;
            p.i = presos.size();
            p.pe.set(rel(pos));
            p.bum = pego + c / 20;
            presos.add(p);
            for (int k = 0, n = n(16); k < n; k++) {
                double a = r.d() * 6.283;
                ShikaPecas.gota(pio, r, t, new Vector3f(p.pe).add(frente(p).mul(-.4f)).add(0, .3f + 1.2f * k / n, 0), NarutoPecas.v3(Math.cos(a) * (1 + 2 * r.d()), 1 + 2.5 * r.d(), Math.sin(a) * (1 + 2 * r.d())), t + .1f + (p.bum - t - .1f) * k / n,
                        .2f + .25f * r.f(), .014f + .02f * r.f(), 9);
            }
        } else if (fase == 2) {
            for (Preso p : presos) {
                p.foi |= p.id == (int) b;
            }
        } else if (fase == 3) {
            some = t;
        }
    }

    // from him to this one
    private Vector3f frente(Preso p) {
        Vector3f d = new Vector3f(p.pe.x - pe.x, 0, p.pe.z - pe.z);
        return d.lengthSquared() < .01f ? d.set(rx, 0, rz) : d.normalize();
    }

    @Override
    float fim() {
        return some > 0 ? some + .8f : falou + 4;
    }

    @Override
    boolean acabou() {
        return cortado() ? th > .5f : t > fim();
    }

    private boolean acesos() {
        for (Preso p : presos) {
            if (!p.foi) {
                return true;
            }
        }
        return false;
    }

    // the papers' own light is all it asks of the scene
    @Override
    boolean quieto() {
        return !acesos();
    }

    @Override
    Quaternionf corpo(Entity e, float parcial) {
        for (Preso p : presos) {
            if (p.id == e.getId() && !p.foi) {
                return inclina(e, parcial, sin(t * 57 + p.i) * (.5f + 2 * exp(-(t - pego) * 6)), 0);
            }
        }
        return null;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        float w = pego < 0 ? -1 : t - pego;
        if (acesos()) {
            Vector3f c = new Vector3f();
            int n = 0;
            for (Preso p : presos) {
                if (!p.foi) {
                    c.add(p.pe);
                    n++;
                }
            }
            luz(c.div(n).add(0, 1.2f, 0), 1, 7, .28f * su(w / .4f));
        }
        if (w > 0) {
            dobra(new Vector3f(pe).add(0, .3f, 0), 12, .25f, w, .3f);
        }
    }

    @Override
    void malhas() {
        float q = t - INI, w = pego < 0 ? -1 : t - pego, f = (some < 0 ? 1 : 1 - su((t - some) / .6f)) * corta;
        float[] casas = new float[20];
        int n = 0;
        bombas.zera();
        selo.zera();
        List<Tira> tiras = new ArrayList<>();
        for (Preso p : presos) {
            if (p.foi) {
                continue;
            }
            if (n < 5) {
                casas[n * 4] = Math.round((p.pe.x - pe.x) / CASA);
                casas[n * 4 + 1] = Math.round((p.pe.z - pe.z) / CASA);
                casas[n * 4 + 2] = cl(w / .22f, 0, 1);
                casas[n * 4 + 3] = su((w - .05f) / .5f);
                n++;
            }
            Entity e = quem(p.id);
            Vector3f d = frente(p);
            float h = cl(w / .6f, 0, 1), y = 1.5f * eo(h, 2), a = (float) Math.atan2(-d.x, -d.z), folga = .32f + .3f * corpulento(e);
            if (h > .02f) {
                bombas.mais(t, new Vector3f(p.pe).add(-d.x * folga, y - .55f, -d.z * folga), new Vector3f(.10f * sin(t * 5 + p.i), -1, .08f * cos(t * 4 + p.i)).normalize(),
                        new Vector3f(d).mul(-.35f).add(.12f * sin(t * 7 + p.i), -.9f, 0).normalize(), a, 1.8f * su(h * 5), .6f * h + .35f * su((t - p.bum + .2f) / .2f), ha(p.i * 5.1 + 2), .4f + .6f * h, .9f, luzDo(new Vector3f(p.pe).add(0, 1, 0)));
            }
            if (w > .25f) {
                Vector3f chao = new Vector3f(p.pe);
                chao.y = ShikaPecas.chao(this, chao) + .02f;
                ShikaPecas.selo(selo, t, chao, 1.7f, a + .3f * p.i, su((w - .25f) / .2f), eo((w - .25f) / .4f, 3));
            }
            pernas(tiras, e, p.pe, p.i * 5 + 2, w / .3f);
        }
        float raio = (.6f + 15.4f * su(q / AJOELHA)) * f, pulso = w < 0 ? 0 : .9f * exp(-w * 5);
        mar.desenha(this, t, pe, raio, w < 0 && some < 0 ? sin(cl(q, 0, 1) * Math.PI) : some > 0 ? .8f * f : .10f, su((q - .25f) / .5f) * (some > 0 ? f : 1) * (.75f + pulso), t * .06f, casas);
        perna.desenha(this, tiras, 1.2f);
        bombas.desenha(this, t);
        pio.desenha(this, t);
        selo.desenha(this, t);
    }

    @Override
    Vec3 centro() {
        return mundo(pe);
    }

    @Override
    void livra() {
        super.livra();
        mar.livra();
        bombas.livra();
    }
}
