// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Marca na Alma (B), kept by the one who is marked: their soul shows where the body is, trembling out of step, the very person made
// of light. The next strong blow tears it out of their back, stretched in threads, and it hangs there until it goes back in.
final class AtoAlma extends AtoItadori {
    private final Luzes fagulhas = luzes(ItadoriPecas.ALMA, .9f), ar = luzes(ItadoriPecas.AR, .5f), fio = vivas(ItadoriPecas.ALMA, .7f, 14), sobe = vivas(ItadoriPecas.ALMA, .8f, 8);
    private float arranca = -1, volta = -1;
    private boolean voltou;
    private Vector3f p = new Vector3f();
    private float alto = 1.8f;

    AtoAlma(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(ItadoriNet.ALMA, dono, pos, dir, 83, .35f, agora, PALIDO);
        p.set(pe);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase != 1) {
            return;
        }
        rumoDo(dir);
        arranca = t;
        volta = t + Math.max(.9f, b / 20 - .1f);
        lugar();
        Vector3f ct = perto(p, 0, alto * .68, -.25);
        fagulhas.joga(r, t, n(6), ct, gira(0, 0, 1), t, Jato.lingua(.7f, 1.7f, .07f, .26f).torto(.35f));
        fagulhas.joga(r, t, n(44), ct, gira(0, .15, .8), t, Jato.faisca(.9f, 3.4f, .03f, .6f));
        ar.joga(r, t, n(24), ct, gira(0, 0, 1), t, Jato.ar(.5f, 4, .03f, .24f));
        Vector3f g = noChao(p);
        leva(12, g, t, .5f, 5, 1.6f, .8f, .28f, 1.8f, false);
        saias.mais(g, t, 3, .34f, .8f, .5f);
        treme(ct, .7f);
    }

    private void lugar() {
        Entity e = entidade();
        if (e != null) {
            p = rel(e.getPosition(UltCena.parcial()));
            alto = e.getBbHeight();
        }
    }

    @Override
    float fim() {
        return arranca < 0 ? INI + 8.6f : volta + 1;
    }

    private float preso() {
        return volta < 0 ? 1 : 1 - su((t - volta) / .16f);
    }

    @Override
    void quadro(double agora) {
        lugar();
        float s = t - INI, f = arranca < 0 ? -1 : t - arranca;
        if (volta > 0 && t > volta && !voltou) {
            voltou = true;
            fagulhas.joga(r, t, n(24), new Vector3f(p).add(0, alto * .66f, 0), CIMA, t, Jato.faisca(1.2f, 1.3f, .024f, .5f));
        }
        if (f < 0) {
            clareia(new Vector3f(p).add(0, 1.4f, 0), corta * (.18f + .8f * exp(-s * 7)) * su(s / .12f), 4.5f);
        } else if (t < volta + .16f) {
            clareia(perto(p, 0, 1.6, longe()), .19f + 1.2f * exp(-f * 5), 4.5f);
        } else {
            clareia(new Vector3f(p).add(0, 1.4f, 0), .8f * exp(-(t - volta - .16f) * 6), 4.5f);
        }
        dobra(perto(p, 0, alto * .68, -.25), 4, .5f, f, .22f);
        v.set("uVento", f > 0 ? .7f * exp(-f * 4) : 0);
    }

    // how far out of the body it is
    private float longe() {
        return 2.3f * eo((t - arranca) / .32f, 3) * preso();
    }

    @Override
    void malhas() {
        fio.comeca();
        sobe.comeca();
    }

    @Override
    void meio() {
        float s = t - INI, f = arranca < 0 ? -1 : t - arranca, preso = preso();
        if (f >= 0 && preso > 0) {
            Vector3f d = solta();
            for (int i = 0; i < 14; i++) {
                float h = (.5f + 1.15f * ItadoriPecas.ha(i + 3)) * alto / 1.8f, x = (ItadoriPecas.ha(i) - .5f) * .5f;
                fio.poe(perto(p, x, h * .8, .2), perto(p, x * .8, h, -.1).add(d), (.012f + .016f * ItadoriPecas.ha(i + 9)) * preso * su(f / .08f), 1, .7f, gira(.22 * Math.sin(t * 3 + i * 2), .16 * Math.cos(t * 2.3 + i) - .1, 0), i * .1f);
            }
        } else if (f < 0) {
            float o = su(s / .12f) * corta;
            for (int i = 0; i < 22; i++) {
                float w = t * (.7f + .5f * ItadoriPecas.ha(i)) + ItadoriPecas.ha(i * 3), q = w - (float) Math.floor(w), a = ItadoriPecas.ha(i * 7) * 6.28f;
                Vector3f b = perto(p, Math.cos(a) * .36, (.3 + 1.5 * ItadoriPecas.ha(i + 4)) * alto / 1.8 + q * .3, Math.sin(a) * .26);
                sobe.poe(b, perto(b, Math.cos(a) * .1, .35 + .2 * ItadoriPecas.ha(i), Math.sin(a) * .1), .03f * sin(q * 3.1416f) * o, 2, 1, gira(.06 * Math.sin(t * 4 + i), 0, .06 * Math.cos(t * 3 + i)), i * .1f);
            }
        }
        almas(s, f, preso);
        super.meio();
        quadros.brilho(this, t, ItadoriPecas.ALMA, perto(p, 0, alto * .68, -.25), f > 0 ? .50f * exp(-f * 18) : 0, 1, .8f);
    }

    // where the torn soul hangs, from the body
    private Vector3f solta() {
        float f = t - arranca, k = eo(f / .32f, 3) * preso();
        return gira(.10 * Math.sin(t * 2.1) * k, (.35 + .14 * Math.sin(t * 1.7)) * k, longe());
    }

    private void almas(float s, float f, float preso) {
        if (preso <= 0 || FxAnchor.firstPersonSelf(dono) || !(entidade() instanceof LivingEntity e) || e.isInvisible()) {
            return;
        }
        Corpo c = Corpo.de(e);
        if (c == null) {
            return;
        }
        if (f < 0) {
            float o = su(s / .12f) * corta;
            Vector3f tr = new Vector3f(.045f * sin(t * 23) + .03f * sin(t * 41), .03f * sin(t * 31), .03f * sin(t * 27 + 1.571f));
            c.alma(this, t, new Vector3f(tr).mul(-2.2f).add(0, .03f, 0), .5f * o * (.8f + .2f * sin(t * 5.2f)), 1.5f, NADA, .25f);
            c.alma(this, t, tr, .86f * o, .8f, NADA, .95f);
        } else {
            Vector3f d = solta(), puxa = gira(0, 0, (1.6 * Math.exp(-f * 4) + .25) * preso);
            c.alma(this, t, new Vector3f(d).mul(.28f), .4f * preso * exp(-f * 2.4f) * corta, 3, NADA, .15f);
            c.alma(this, t, new Vector3f(d).mul(.62f), .55f * preso * (.35f + .65f * exp(-f * 2)) * corta, 2.4f, new Vector3f(puxa).mul(1.2f), .25f);
            c.alma(this, t, d, .95f * (.7f + .3f * preso) * corta, 1.1f + 2 * exp(-f * 5), new Vector3f(puxa).mul(.8f), .95f);
        }
        c.livra();
    }
}
