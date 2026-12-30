// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.KaiohFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Espiral;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Raio;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.KaiohNet;

import net.minecraft.world.phys.Vec3;

// Mini Genki Dama (Shift+V): the energy of the ground turns its way up to the hand, the glass ball grows forward from the palm,
// sinks into the target pulling the dust and becomes a column of light.
final class AtoMini extends AtoGoku {
    private static final float AFUNDA = .2f;

    private final int id;
    private final UltGl.Sorte r = new UltGl.Sorte(77);
    private final Espiral espiral = new Espiral(), sobe = new Espiral();
    private final Bola bola = new Bola(GokuPecas.GENKI, 2.5f, .62f, true), clarao = new Bola(GokuPecas.GENKI, 3.4f, 0);
    private final Raio coluna = new Raio(GokuPecas.GENKI, 2.8f, true);
    private final Lote jatos = lote(GokuPecas.jatos(GokuPecas.GENKI));
    private final Poeira poeira = new Poeira(5);
    private final Gotas gotas = new Gotas(GokuPecas.GENKI);
    private final Lascas pedras;
    private float lanca = -1, bate = -1, raio, ultimo, tam = 1, carga;
    private boolean baixo;
    // the ball as it is drawn, where it hit, the foot of the column
    private final Vector3f p = new Vector3f(), hit = new Vector3f(), c = new Vector3f(), foi = new Vector3f();

    AtoMini(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(GokuNet.MINI, dono, pos, dir, agora);
        this.id = id;
        cor(.16f, .60f, 1);
        bloom = .28f;
        lote(espiral.l);
        lote(sobe.l);
        lote(poeira.l);
        lote(gotas.l);
        p.set(pe);
        Vec3 pes = entidade() == null ? pos : entidade().position();
        pedras = new Lascas(77, pes, n(34), 4.4f, t + .4f, 1.5f, .4f, 1.2f, .07f, .11f);
    }

    @Override
    boolean guarda(int kind, int qual) {
        return kind == KaiohNet.MINI_GENKI && qual == id;
    }

    // 1 thrown; 2 it hit: pos where, dir.x the foot of the column, valor its size, outro how full it was
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            lanca = t;
            Vector3f e = pes();
            if (temChao(e, 1.2f)) {
                poeira.roda(r, t, n(10), e, t, .05f, .5f, 4, .6f, .8f, .26f);
            }
        } else if (fase == 2 && bate < 0) {
            acerta(rel(pos), (float) (dir.x - ancora.y), valor, outro);
        }
    }

    private void acerta(Vector3f onde, float pe, float tamanho, float cheio) {
        bate = t;
        if (lanca < 0) {
            lanca = t;
        }
        tam = tamanho;
        carga = cheio;
        hit.set(raio > 0 ? p : onde);
        c.set(onde.x, pe, onde.z);
        baixo = temChao(c, 1.5f);
        float est = t + AFUNDA, cr = 2.6f + 1.6f * carga, z = tam / 1.2f;
        if (baixo) {
            for (int i = n(34); i > 0; i--) {
                double a = r.d() * 6.283, q = 3 + 3 * r.d(), k = Math.cos(a), s = Math.sin(a);
                poeira.um(t, GokuPecas.v3(c.x + k * q, c.y + .15, c.z + s * q), GokuPecas.v3(-k * q * 4.6, 1.2 * r.d(), -s * q * 4.6), t + .01f + .05f * r.f(), .42f, .26f + .2f * r.f(), c.y + .05f);
            }
            poeira.roda(r, t, n(40), c, est + .06f, .16f, cr, 14 * z, 1.4f, 1.6f, .85f * z);
            poeira.leva(r, t, n(12), new Vector3f(c).add(0, .2f, 0), est + .95f, .5f, 2.4f * z, false, 1.8f, 4, 1.7f, z, -1, 0, .05f);
        }
        GokuPecas.parte(jatos, r, n(10), new Vector3f(c).add(0, .5f, 0), 3.4f * z, rx, rz, est + .02f, .95f, .34f * z, true, (x, w) -> baixo ? chao(x, w, c.y, 5) + .1f : c.y - 1.5f);
        for (int i = n(26); i > 0; i--) {
            sobe.um(t, r.f() * 6.283f, 2.2f * tam * (1.5f + .9f * r.f()), 1 + .8f * r.f(), est + .02f + .75f * r.f(), .6f + .35f * r.f(), .06f + .12f * r.f() * r.f());
        }
        for (int i = n(90); i > 0; i--) {
            double a = r.d() * 6.283, f = (4 + 7 * r.d()) * z;
            gotas.um(t, GokuPecas.v3(c.x + Math.cos(a) * 1.5, c.y + .3, c.z + Math.sin(a) * 1.5), GokuPecas.v3(Math.cos(a) * f, (7 + 12 * r.d()) * z, Math.sin(a) * f), est + .02f + .12f * r.f(), .6f + .6f * r.f(), .05f + .13f * r.f() * r.f(), 15);
        }
    }

    @Override
    float fim() {
        return bate < 0 ? falou + 1 : bate + AFUNDA + 2.9f;
    }

    @Override
    Vec3 centro() {
        return bate < 0 && raio > 0 ? mundo(p) : bate < 0 ? ancora : mundo(c);
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = lanca < 0 ? cortado() ? th : -1 : t - lanca;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, lanca < 0 ? tc : lanca, q);
        return true;
    }

    private boolean estalou;

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = t - INI, w = bate < 0 ? -1 : t - bate - AFUNDA, k = cl(q / 2.2f, 0, 1);
        if (bate < 0) {
            KaiohFx.Onde o = KaiohFx.onde(id, UltCena.parcial());
            if (o != null) {
                falou = t;
                ultimo = o.raio();
                float s = lanca < 0 ? 0 : su((t - lanca) / .2f);
                raio = ultimo * su(q / .12f) * (1 + .03f * sin(t * 18)) * corta;
                // the ball touches the palm and grows forward, away from his head
                rumoDele();
                p.set(rel(o.pos())).add(GokuPecas.vira(.04, .16, .97, rx, rz).mul(ultimo * .97f * (1 - s)));
                if (FxAnchor.firstPersonSelf(dono)) {
                    // lower and further through his own eyes, so that he still sees whom he aims at
                    p.add(GokuPecas.vira(0, -.35 - ultimo * .9, .5 + ultimo * .3, rx, rz).mul(1 - s));
                }
            } else {
                raio *= Math.max(0, 1 - dt * 12);
            }
            if (lanca < 0 && !cortado()) {
                for (int i = q < 2.1f || o != null ? agora(r, 45) : 0; i > 0; i--) {
                    espiral.um(t, r.f() * 6.283f, 1.6f + 4.6f * r.f(), .55f + .55f * r.f(), t, .75f + .35f * r.f(), .05f + .10f * r.f() * r.f());
                }
            } else if (lanca >= 0 && foi.distanceSquared(p) > .01f) {
                Vector3f d = new Vector3f(p).sub(foi).normalize(3);
                for (int i = agora(r, 40); i > 0; i--) {
                    gotas.um(t, new Vector3f(foi).lerp(p, r.f()), GokuPecas.v3((r.d() - .5) * 2 + d.x, (r.d() - .5) * 2 + d.y, (r.d() - .5) * 2 + d.z), t, .3f + .25f * r.f(), .03f + .05f * r.f() * r.f(), 3);
                }
            }
            foi.set(p);
        } else {
            float u = cl((t - bate) / AFUNDA, 0, 1);
            p.set(hit).lerp(new Vector3f(c).add(0, .2f, 0), u);
            raio = w > 0 ? 0 : Math.max(.2f, ultimo) * (1 - .62f * u * u);
        }
        if (w > 0) {
            if (!estalou) {
                estalou = true;
                estala(c, 0xDBF7FF, .15f, 3, .25f, 4);
            }
            float some = su((w - .75f) / .65f);
            luz(new Vector3f(c).add(0, 3, 0), 1.4f, 10 * tam, 1.25f * (1 - some) * (1 + .3f * exp(-w * 8)));
            if (baixo) {
                anel(c, w - .03f, 1.4f, 7.5f * tam, 1.17f * tam, 14);
            }
            onda(new Vector3f(c).add(0, 1.5f, 0), 10 * tam, w, .45f);
            v.set("uVento", 1.7f * exp(-w * 2));
        } else {
            luz(p, raio, 5 + 5 * k, .85f * su(q / .4f) * (.35f + .65f * k) * (.95f + .05f * sin(t * 15)));
            v.set("uVento", .4f * k);
        }
    }

    private void rumoDele() {
        if (lanca < 0 && entidade() != null) {
            rumo(entidade().getLookAngle().x, entidade().getLookAngle().z);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        if (lanca < 0 || t < lanca + .1f) {
            Vector3f e = pes();
            e.y = chao(e.x, e.z, e.y, 3) + .02f;
            espiral.desenha(this, t, e, p);
        }
        if (bate >= 0) {
            sobe.desenha(this, t, c, new Vector3f(c).add(0, 14 * tam * .92f, 0));
        }
        soltos(gotas.l);
    }

    @Override
    void frente() {
        float w = bate < 0 ? -1 : t - bate - AFUNDA;
        bola.desenha(this, t * 1.1f + (lanca < 0 ? 0 : (t - lanca) * 3), p, raio, 0);
        if (w > 0) {
            float hc = 14 * tam, some = su((w - .75f) / .65f);
            if (some < 1) {
                float rr = 2.2f * tam * (.30f + .70f * eo(w / .12f, 2)) * (1 + .35f * exp(-w * 9)) * (1 - .82f * some) * .62f;
                coluna.desenha(this, t, new Vector3f(c).add(0, -.6f, 0), new Vector3f(c).add(0, hc, 0), rr, hc * .75f * some * some, hc * eo(w / .24f, 2.2f) + 5 * some, 1.25f, 1);
            }
            if (w < .3f) {
                clarao.desenha(this, t * 2, new Vector3f(c).add(0, .7f, 0), 2.6f * tam * eo(w / .07f, 2) * (1 - su((w - .05f) / .25f)), 0);
            }
            soltos(jatos);
        }
        soltos(poeira.l);
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
        clarao.livra();
        coluna.livra();
    }
}
