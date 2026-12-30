// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Cascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Contorno;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Raiozinhos;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Death Psycho Bomb (B): the telekinesis' rim holds the target and lifts it. As he closes the hand, light cracks the body from
// inside, leaks in needles and swells it, and it bursts as glass does: plates that turn as they fly, purple smoke in the middle.
// When it kills, a second shell is born out of the smoke of the first.
final class AtoFsPsycho extends AtoFreezaSub {
    private final int alvo, bolaId;
    private final Contorno corpo = new Contorno(), braco = new Contorno();
    private final Raiozinhos raios = new Raiozinhos();
    private final Bola bola = new Bola(2.1f);
    private final Cascas casca = new Cascas(72, 3), segunda = new Cascas(80, 8);
    private final Lascas pedras;
    private float prende = -1, fecha = -1, bate = -1, f, den, alto = 1.8f;
    private boolean fim, caiu;
    private final Vector3f p = new Vector3f(), c = new Vector3f();

    AtoFsPsycho(int dono, Vec3 pos, Vec3 dir, int alvo, int bolaId, double agora) {
        super(GokuNet.FZ_PSYCHO, FreezaSubPecas.ROXO, 61, dono, pos, dir, agora);
        this.alvo = alvo;
        this.bolaId = bolaId;
        p.set(rel(pos));
        de(casca, casca.l);
        de(segunda, segunda.l);
        for (var l : new FreezaPecas.Lote[] {ag.l, ce.l, roxa.l}) {
            l.u.set("uPal", FreezaSubPecas.ROSA);
        }
        pedras = new Lascas(61, pos, n(18), 1.5f, t + .3f, .2f, .8f, 3, .06f, .15f);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.TELEKINESIS && id == alvo || kind == SubNet.KI_BALL && id == bolaId;
    }

    // 1 held; 2 he closes the hand; 3 it bursts (b = it killed)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float o) {
        if (fase == 1) {
            prende = t;
            if (temChao(p, 1.2f)) {
                terra.roda(r, t, n(12), p, t + .05f, .05f, .5f, 2, 1.2f, .8f, .22f, -1, 0);
            }
        } else if (fase == 2) {
            fecha = t;
            rosa();
        } else if (fase == 3 && bate < 0) {
            bate = t;
            fecha = fecha < 0 ? t : fecha;
            fim = b > .5f;
            rosa();
            c.set(rel(pos));
            float q = fim ? 8 : 3.2f, k = q / 3.2f;
            casca.uma(t, c, q, t, .15f, fim ? 1.9f : 1.5f, q * 1.2f);
            ag.ouri(r, t, n(60), c, null, 0, q * 1.75f, .12f * k, t + .02f, .05f, .6f, 12, .7f, q * .3f);
            ce.salta(r, t, n(fim ? 190 : 110), c, q * 3.4f, null, 0, t + .05f, .02f, fim ? 2.2f : 1.6f, .055f * (float) Math.sqrt(k), 1.5f, 9, FreezaSubPecas.SEM_CHAO);
            roxa.novelo(r, t, n(fim ? 32 : 26), c, q * .38f, q * 1.15f, t + .10f, .06f, fim ? 2 : 1.6f, q * .28f, 6, null);
            if (fim) {
                segunda.uma(t, c, 6, t + .25f, .16f, 1.6f, 9);
                ag.ouri(r, t, n(40), c, null, 0, 12, .22f, t + .25f, .03f, .6f, 12, .8f, 2);
            }
            estala(c, 0xFFE0F7, fim ? .4f : .28f, 4, 0, 0);
            if (fim) {
                quadros(c, 0xFF8CE6, 4, 3, 4);
            } else {
                quadros(c, 0xFF8CE6, 4, 3);
            }
        }
    }

    @Override
    float incha(int id) {
        return id == alvo && bate < 0 ? 1 + .22f * den * corta : 1;
    }

    @Override
    float fim() {
        return bate < 0 ? Math.max(falou + 1, INI + 3.4f) : bate + (fim ? 2.9f : 2.3f);
    }

    @Override
    Vec3 centro() {
        return mundo(bate < 0 ? p : c);
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = fecha < 0 ? cortado() ? th : -1 : t - fecha;
        if (q > 1.6f) {
            return false;
        }
        pedras.desenha(cam, t, fecha < 0 ? tc : fecha, q);
        return true;
    }

    @Override
    void quadro(double agora) {
        LivingEntity e = vivo(alvo);
        if (e != null) {
            p.set(dele(e));
            alto = e.getBbHeight();
        }
        float q = t - bate;
        raios.zera();
        if (bate < 0) {
            f = prende < 0 ? 0 : su((t - prende) / .25f) * corta;
            den = fecha < 0 ? 0 : (float) Math.pow(cl((t - fecha) / .45f, 0, 1), 1.3);
            c.set(p).add(0, alto * .5f, 0);
            if (f > .05f) {
                AtoFsTele.voltas(raios, p, alto, t, f * (1 + 1.6f * den));
            }
            if (fecha >= 0 && !cortado()) {
                float u = cl((t - fecha) / .4f, 0, 1);
                for (int i = agora(r, 75); i > 0; i--) {
                    Vector3f de = FreezaPecas.v3(c.x + (r.d() - .5) * .3, c.y + (r.d() - .5) * alto * .6, c.z);
                    ag.ouri(r, t, 1, de, null, 0, .8f + 1.5f * u, .03f + .03f * u, t, .01f, .22f, 13, .3f, 0);
                }
            }
            brilha(c, .5f * f + 1.4f * den * corta, 3.6f + 5 * den, .5f);
            return;
        }
        f = den = 0;
        float raio = fim ? 8 : 3.2f;
        brilha(c, 2.7f * exp(-q * 3.2f) + (fim && q > .25f ? 1.8f * exp(-(q - .25f) * 3) : 0), raio * 3.2f, 1.5f);
        v.set("uVento", (fim ? 2 : 1.2f) * exp(-q * 2));
        dobra(c, raio * 2.8f, .9f, q, .5f);
        if (!caiu && q > .3f && e != null && e.onGround()) {
            caiu = true;
            if (temChao(p, 1)) {
                terra.roda(r, t, n(14), p, t, .05f, .5f, 3, 1.5f, .9f, .36f, -1, 0);
            }
        }
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(ag.l, ce.l);
        raios.desenha(this);
    }

    @Override
    void frente() {
        if (f > .02f) {
            if (!FxAnchor.firstPersonSelf(alvo) && corpo.pega(this, vivo(alvo), false)) {
                corpo.desenha(this, f * (.9f + .2f * sin(t * 31)), den * corta);
            }
            if (!FxAnchor.firstPersonSelf(dono) && braco.pega(this, vivo(dono), true)) {
                braco.desenha(this, f * .8f, 0);
            }
        }
        soltos(terra.l, roxa.l, casca.l, segunda.l);
        if (den > 0 && !FxAnchor.firstPersonSelf(alvo)) {
            bola.desenha(this, c, (.25f + 1.1f * den * den) * corta, .4f * den);
        }
    }

    @Override
    void livra() {
        super.livra();
        corpo.livra();
        braco.livra();
        raios.livra();
        bola.livra();
    }
}
