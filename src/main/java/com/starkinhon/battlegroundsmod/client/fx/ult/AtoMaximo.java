// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Perfurante Maximo (V): the Red Scale runs down his face and up his arms while the blood leaves him in thick threads; the jet is a trunk
// of five twisted cords swept from one side to the other, with a curtain of blood behind it that falls and tears into rags. (The claws
// its trail comes up in are AtoSangue's.)
final class AtoMaximo extends AtoChoso {
    private static final float AB = 28 * Mth.DEG_TO_RAD, AL = 40, VARRE = 1.6f, SOLTA = .4f, SOBE = 2;
    private static final float PX = .9375f / 16;
    private static final int[] PARTES = {5, 0, 1};

    private final int bola;
    private final Casca esfera = ChosoPecas.bola(), fios = ChosoPecas.fios(46, .35f, 1.4f, .36f, .42f), jato = ChosoPecas.jato(260, 44), cortina = new Casca("ch_cortina", 170, 40, 1, UltGl.SOLIDA);
    private final Mesh[] caixas = new Mesh[3];
    private final Espaco e = new Espaco();
    // it fires, the fan closes
    private float tf = -1, td = -1, cp = 1, sp, fundo;
    private int marca;
    private final Vector3f c = new Vector3f(), d = new Vector3f(0, 0, 1);

    AtoMaximo(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super(ChosoNet.MAXIMO, dono, pos, dir, agora);
        this.bola = bola;
        e.poe(new Vector3f(), rx, rz);
        d.set(rx, 0, rz);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float fim) {
        boolean meu = id == bola && (kind == SubNet.BLOOD_BALL || kind == SubNet.BLOOD_SWEEP) || id == dono && (kind == SubNet.MAX_CHARGE || kind == SubNet.SCALE);
        if (meu) {
            falou = t;
        }
        return meu;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float yaw, float pitch) {
        if (fase != 1 || tf >= 0) {
            return;
        }
        tf = t;
        float y = yaw * Mth.DEG_TO_RAD;
        rumo(-Math.sin(y), Math.cos(y));
        cp = Mth.cos(pitch * Mth.DEG_TO_RAD);
        sp = -Mth.sin(pitch * Mth.DEG_TO_RAD);
        e.poe(new Vector3f(), rx, rz);
        if (vivo() != null) {
            c.set(maos(vivo()));
        }
        // the lowest ground the curtain can fall on
        fundo = 1.0e9f;
        for (int i = -1; i <= 1; i++) {
            Vector3f q = raio(i * AB * .8f);
            for (int s = 2; s < 40; s += 6) {
                fundo = Math.min(fundo, chao(c.x + q.x * s, c.z + q.z * s, c.y - 1, 9));
            }
        }
        d.set(raio(-AB));
        lencol(anda(c, d, .2f), new Vector3f(d).add(0, .06f, 0), olhos ? .6f : 1.35f, .12f, 9.4f, .30f, 0);
        punhado(40, c, new Vector3f(rx * .3f, .3f, rz * .3f), t, 6, 1, .05f, .2f, .03f, 1.3f);
        quadros("bi", COR, c);
    }

    @Override
    void corta(double agora) {
        if (tf >= 0) {
            // the fan stops where it is
            td = td < 0 ? t : td;
            return;
        }
        if (!cortado() && n > 3) {
            punhado(40, c, CIMA, t, 3.6f, 1, .055f, .3f, .03f, 1.3f);
        }
        super.corta(agora);
    }

    // The way it points a away from the middle of the fan.
    private Vector3f raio(float a) {
        return e.gira(sin(a) * cp, sp, Mth.cos(a) * cp);
    }

    private float angulo(float quando) {
        return -AB + 2 * AB * su((quando - tf) / VARRE);
    }

    @Override
    float fim() {
        return tf >= 0 ? tf + SOBE + 2.1f : falou + 1.5f;
    }

    @Override
    void quadro(double agora) {
        LivingEntity l = vivo();
        if (l != null) {
            c.set(maos(l));
        }
        if (cortado() || tf < 0) {
            if (l != null) {
                d.set(vec(l.getViewVector(UltCena.parcial())));
            }
            return;
        }
        float q = t - tf;
        boolean inteiro = td < 0 || td >= tf + VARRE - .06f;
        if (td < 0 && q >= VARRE) {
            td = tf + VARRE;
        }
        d.set(raio(angulo(td < 0 ? t : td)));
        empurra(anda(c, d, 1.2f), 2.6f, .7f, q, .35f);
        if (inteiro && q >= SOBE && q - dt < SOBE) {
            quadros("b", COR, anda(c, raio(0), 8));
        }
        if (td >= 0) {
            return;
        }
        Vector3f lado = e.gira(1, 0, 0);
        for (int i = agora(r, 390); i > 0; i--) {
            float s = 1.5f + 38 * (float) Math.pow(r.d(), .8), y = r.f();
            Vector3f vai = new Vector3f(d).mul(4 + 9 * r.f()).add(anda(new Vector3f(), lado, 1 - 5 * r.f())).add(0, -1 + 5 * y * y, 0);
            gotas.uma(t, anda(c, d, s).add(0, (r.f() - .5f) * .6f, 0), vai, t + .03f, 1 + .8f * r.f(), .03f + .10f * (float) Math.pow(r.d(), 3));
        }
        // each time it digs (Choso.cut): the ground it runs over jumps
        for (; marca <= 8 && q >= marca * .2f; marca++) {
            Vector3f m = raio(angulo(tf + marca * .2f));
            for (float s = 2.5f; s <= AL; s += 1.6f) {
                Vector3f p = anda(c, m, s);
                float g = chao(p.x, p.z, p.y, 3);
                if ((int) s % 3 != 0 || g == p.y || g > p.y + 1) {
                    continue;
                }
                p.y = g;
                for (int i = n(7); i > 0; i--) {
                    double a = r.d() * 6.283, f = 1 + 3 * r.d();
                    pedras.uma(t, KamePecas.v3(p.x + Math.cos(a) * .6, g, p.z + Math.sin(a) * .6), KamePecas.v3(Math.cos(a) * f + lado.x * 2, 3 + 5 * r.d(), Math.sin(a) * f + lado.z * 2), t, 1.4f + .5f * r.f(), .05f + .15f * r.f() * r.f(), g);
                }
                po.nuvem(r, t, new Vector3f(p).add(0, .1f, 0), 2, .7f, 2.2f, t, .62f, 1.3f, 2);
            }
        }
    }

    @Override
    void sangue() {
        float k = cl(n / 40, 0, 1), menor = olhos ? .55f : 1;
        if (n > 2 && tf < 0) {
            poe(esfera.u, "uC", anda(c, d, olhos ? .35f : .12f));
            esfera.u.set("uBo", (n < 9 ? .55f * su((n - 2) / 7) : .55f - .25f * k) * (1 + .03f * sin(t * 60) * k) * menor, su((k - .35f) / .6f), t * (2 + 7 * k * k)).set("uE", 1 + .05f * k, 1, 1 + .05f * k);
            esfera.desenha(this, null);
        }
        if (n > 1 && n < 39 && tf < 0 && !olhos) {
            poe(fios.u, "uB", pes());
            poe(fios.u, "uC", anda(c, d, .1f));
            fios.u.set("uK", su((n - 1) / 10) * (1 - su((n - 33) / 6)), t * (.75f + .25f * k), .040f, 1.35f);
            fios.desenha(this, null);
        }
        escama(su((n - 2) / 22) * (tf < 0 ? 1 : 1 - su((t - tf - SOBE - .9f) / 1)));
        if (tf < 0) {
            return;
        }
        float q = t - tf, f = td < 0 ? 0 : t - td;
        if (f < SOLTA) {
            poe(jato.u, "uA", anda(c, d, .05f));
            poe(jato.u, "uD", d);
            jato.u.set("uF", AL, .42f * (olhos ? .55f : 1) * (1 + .07f * sin(t * 31)) * (1 - .5f * su(f / .4f)), Math.min(AL, 1 + q * 260), f * 60).set("uQ", q * 30, cl(f / SOLTA, 0, 1), .55f, 5).set("uTo", 1.15f);
            jato.desenha(this, null);
        }
        if (f < .62f) {
            Vector3f a = e.dentro(c);
            sol(e, cortina.u).set("uA", a.x, a.y, a.z).set("uTf", tf).set("uTm", td < 0 ? 1.0e6f : td).set("uAg", t).set("uCh", fundo).set("uPi", cp, sp);
            cortina.desenha(this, e);
        }
    }

    // The mark on his face and the veins on his arms, on the very model the game drew.
    private void escama(float k) {
        LivingEntity l = vivo();
        if (k < .01f || l == null || l.isInvisible() || olhos) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            Matrix4f m = HandTrack.part(l, PARTES[i], UltCena.parcial());
            if (m == null) {
                continue;
            }
            if (caixas[i] == null) {
                caixas[i] = i == 0 ? ChosoPecas.caixa(-4.5f, -.5f, -4.5f, 4.5f, 8.5f, 4.5f) : i == 1 ? ChosoPecas.caixa(-2.25f, -10.25f, -2.25f, 1.25f, 2.25f, 2.25f) : ChosoPecas.caixa(-1.25f, -10.25f, -2.25f, 2.25f, 2.25f, 2.25f);
            }
            desenha("ch_marca", caixas[i], 0, UltGl.SOLIDA, new Vals().mat("modelMatrix", new Matrix4f().translation(rel(l.getPosition(UltCena.parcial()))).mul(m).scale(PX)).set("uK", k).set("uQ", i * i * 1.5f + i * 1.5f));
        }
    }

    @Override
    void livra() {
        super.livra();
        esfera.livra();
        fios.livra();
        jato.livra();
        cortina.livra();
        for (Mesh m : caixas) {
            if (m != null) {
                m.free();
            }
        }
    }
}
