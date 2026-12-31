// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// Sangue Perfurante (Z): the blood leaves his body in threads, winds up between the palms and is pressed until it is a small tight ball;
// let go, the jet is a cable of three twisted cords, and at the end it comes loose from his hands, breaks into beads and falls.
final class AtoPerfurante extends AtoChoso {
    private static final float VEL = 120, SOLTA = .42f;

    private final int bola;
    private final Casca esfera = ChosoPecas.bola(), fios = ChosoPecas.fios(26), jato = ChosoPecas.jato(230, 18);
    // fired and over; how full the charge was; how far it gets
    private float tf = -1, td = -1, dura, cheio, alcance = 25, longe = 25;
    private final Segue mira = new Segue();
    private final Vector3f c = new Vector3f(), d = new Vector3f(0, 0, 1);

    AtoPerfurante(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super(ChosoNet.PERFURANTE, dono, pos, dir, agora);
        this.bola = bola;
        falou = t;
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float fim) {
        if (id != bola || kind != SubNet.BLOOD_BALL && kind != SubNet.BLOOD_SWEEP) {
            return false;
        }
        falou = t;
        if (kind == SubNet.BLOOD_SWEEP && tf >= 0 && td < 0) {
            if (dir.lengthSqr() > .01) {
                mira.vai(t, vec(dir));
                longe = (float) dir.length();
            }
            if (fim >= 1) {
                termina();
            }
        }
        return true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float quanto) {
        if (fase == 1 && tf < 0) {
            tf = t;
            dura = b * .05f;
            cheio = quanto;
            olha(vivo());
            d.set(vec(dir));
            lencol(anda(c, d, .12f), new Vector3f(d).add(0, .08f, 0), olhos ? .3f : .52f, .15f, 4.2f, .22f, 0);
            punhado(22, anda(c, d, .1f), new Vector3f(d).mul(.55f).add(0, .25f, 0), t, 4.2f, 1, .032f, .2f, .03f, .9f);
            quadros("b", COR, c);
        }
    }

    @Override
    void corta(double agora) {
        if (!cortado() && tf < 0 && n > 3) {
            punhado(26, c, CIMA, t, 3.2f, 1, .045f, .2f, .03f, 1.2f);
        }
        super.corta(agora);
    }

    private void termina() {
        td = t;
        for (int i = n(90); i > 0; i--) {
            float s = alcance * r.f();
            gotas.uma(t, anda(c, d, s).add(0, -.05f, 0), new Vector3f(d).mul(3 + 5 * r.f()).add((r.f() - .5f) * .8f, .4f - .8f * r.f(), (r.f() - .5f) * .8f), t + .10f + .12f * r.f(), 1.2f + .5f * r.f(),
                    .03f + .045f * r.f() * r.f(), .6f);
        }
    }

    @Override
    float fim() {
        return td >= 0 ? td + 2 : falou + 1.5f;
    }

    private void olha(LivingEntity e) {
        if (e == null) {
            return;
        }
        c.set(maos(e));
        if (td < 0) {
            // a player's own eyes say it every frame, a mob aims for itself
            Vector3f m = e instanceof Player || !mira.tem() ? vec(e.getViewVector(UltCena.parcial())) : mira.onde(t);
            if (m.lengthSquared() > 1.0e-4f) {
                d.set(m.normalize());
            }
        }
    }

    @Override
    void quadro(double agora) {
        olha(vivo());
        if (cortado() || tf < 0) {
            return;
        }
        if (td < 0 && t > tf + dura + .5f) {
            termina();
        }
        float q = t - tf;
        alcance += (longe - alcance) * Math.min(1, dt * 25);
        empurra(anda(c, d, .6f), 1.3f, .5f, q, .3f);
        if (td >= 0 || q < .1f) {
            return;
        }
        // what it sprays on its way, and where it ends
        Vector3f lado = new Vector3f(d.z, 0, -d.x);
        for (int i = agora(r, 80); i > 0; i--) {
            float a = r.f() * 6.283f, s = 1 + (alcance - 1) * r.f();
            gotas.uma(t, anda(c, d, s), new Vector3f(d).mul(4 + 7 * r.f()).add(anda(new Vector3f(), lado, (float) Math.cos(a) * 1.4f)).add(0, sin(a) * 1.3f, 0), t, 1 + .5f * r.f(), .014f + .040f * (float) Math.pow(r.d(), 2.4));
        }
        boolean parede = alcance < 24.5f;
        int k = agora(r, parede ? 90 : 44);
        if (k > 0) {
            punhado(k, anda(c, d, alcance - (parede ? .15f : .8f * r.f())), parede ? new Vector3f(d).mul(-.6f).add(0, .3f, 0) : d, t, parede ? 5 : 9, parede ? .8f : .5f, .05f, .2f, .02f, 1.2f);
        }
    }

    @Override
    void sangue() {
        float menor = olhos ? .6f : 1, k = cl(n / 40, 0, 1);
        if (n > 2 && tf < 0) {
            Vector3f p = anda(c, d, olhos ? .5f : .06f).add(0, olhos ? .08f : 0, 0);
            poe(esfera.u, "uC", p);
            esfera.u.set("uBo", (n < 8 ? .32f * su((n - 2) / 6) : .32f - .18f * k) * (1 + .02f * sin(t * 70) * k) * menor, su((k - .3f) / .6f), t * (2 + 6 * k * k)).set("uE", 1 + .08f * k, 1 + .06f * k, 1 + .08f * k);
            esfera.desenha(this, null);
        }
        float sai = su((n - 1) / 6) * (1 - su((n - 30) / 9)) * (tf < 0 ? 1 : 1 - (t - tf) / .08f);
        if (n > 1 && sai > .01f && !olhos) {
            poe(fios.u, "uB", pes());
            poe(fios.u, "uC", c);
            fios.u.set("uK", sai, t * 1.15f, .034f, 1.1f);
            fios.desenha(this, null);
        }
        float f = td < 0 ? 0 : t - td;
        if (tf >= 0 && f < SOLTA) {
            float q = t - tf, cab = Math.min(alcance, .6f + q * VEL);
            poe(jato.u, "uA", anda(c, d, .05f));
            poe(jato.u, "uD", d);
            jato.u.set("uF", alcance, (.075f + .04f * cheio) * (1 + .10f * sin(t * 37)) * (1 - .3f * su(f / .4f)), cab + f * 6, f * 18).set("uQ", q * 26, cl(f / SOLTA, 0, 1), .9f, 3).set("uTo", 3.2f);
            jato.desenha(this, null);
        }
    }

    @Override
    void livra() {
        super.livra();
        esfera.livra();
        fios.livra();
        jato.livra();
    }
}
