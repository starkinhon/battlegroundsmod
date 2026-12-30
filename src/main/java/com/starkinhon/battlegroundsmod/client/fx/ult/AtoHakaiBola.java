// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.bills.HakaiBola;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Bills' Hakai ball (V) as in the approved preview (forja/bills-remake/site/golpes/hakai.js, "a bola"): a deep violet sphere with a
// rim that is almost black, energy running inside and a white star in the middle, dark blades going round it. It grows up out of
// his hand, whoever it catches is seen through it, each hit makes the star beat, and it closes to a point before it bursts.
final class AtoHakaiBola extends AtoDestruicao {
    static final String SKILL = HakaiBola.SKILL;

    private UltCena.Bola bola;
    private final UltGl.Sorte dado = new UltGl.Sorte(37);
    private final Energia.Orbe orbe = new Energia.Orbe(Energia.NUCLEO, Energia.HAKAI, 1.55f, 0, .9f);
    private final Energia.Foices foices = new Energia.Foices(dado, 7, Energia.HAKAI, .95f);
    private final Fogo.Fios entra = new Fogo.Fios(5, 0, true).pal(Energia.HAKAI);
    private final Fogo.Brasas pele = new Fogo.Brasas(6, .3f).pal(Energia.HAKAI, 1), brasa = new Fogo.Brasas(7, .3f).pal(Energia.HAKAI, 0), po = new Fogo.Brasas(8, 1).pal(Energia.HAKAI, 1);
    private Energia.Estouro estouro;
    // this scene's time when it was let go, caught someone, is due to burst and burst; -1 until then
    private float solta = -1, pega = -1, marcado = -1, bum = -1, sumiu = -1, girou, raio, maior = 2.7f;
    private int preso = -1;
    private Vector3f c = new Vector3f(), fim = new Vector3f();

    AtoHakaiBola(int dono, Vec3 pes, double agora) {
        super("hakaibola", dono, pes, agora);
        bloom = .26f;
        c = rel(pes).add(0, 3.2f, 0);
        for (int i = 0; i < 90; i++) {
            float q = 4.6f * i / 90, r = 2.7f * (.15f + .85f * su((q + .3f) / 4.8f));
            Vector3f d = solto(dado);
            entra.poe(new Vector3f(d).mul(r * 1.2f + .8f + 1.4f * dado.f()), new Vector3f(d).mul(r * .8f), 2.4f + 2.4f * dado.f(), q, .4f + .35f * dado.f(), .5f + .3f * dado.f(), .018f + .035f * dado.f());
        }
    }

    // ---------- the server ----------

    boolean espera(Vec3 onde) {
        return bola == null && !cortado() && ancora.distanceToSqr(onde) < 100;
    }

    void recebe(UltCena.Bola b) {
        bola = b;
    }

    boolean viva() {
        return bum < 0 && !cortado();
    }

    void momento(String m, Vec3 pos, int id, int ticks, double agora) {
        tempo(agora);
        switch (m) {
            case "lancar" -> {
                solta = t;
                maior = bola == null ? maior : Math.max(1, bola.raio());
            }
            case "prender" -> {
                pega = t;
                marcado = t + ticks / 20f;
                preso = id;
                arranca(ticks / 5);
            }
            case "explosao" -> explode(pos);
            case "sumir" -> corta(agora);
            default -> {
            }
        }
    }

    // Dust torn off the body at each hit.
    private void arranca(int golpes) {
        for (int i = 0; i < n(700); i++) {
            int h = (int) (golpes * dado.d());
            Vector3f q = Energia.pele(dado).sub(0, .95f, 0), d = solto(dado);
            pele.poe(q, d.mul(1.2f + 2.6f * dado.f()).add(0, .5f, 0), .1f + h * .25f + .04f * dado.f(), .3f + .45f * dado.f(), .02f + .035f * dado.f(), .5f);
        }
    }

    private void explode(Vec3 pos) {
        if (bum >= 0) {
            return;
        }
        bum = t;
        fim = rel(pos);
        c = fim;
        float y = chao(new Vector3f(fim).sub(0, maior, 0), 3.5f);
        boolean noChao = y != fim.y - maior;
        poe("uImp", new Vector3f(fim.x, noChao ? y : fim.y - 40, fim.z));
        estouro = new Energia.Estouro(new Vector3f(fim).sub(0, noChao ? Math.min(1.25f, Math.max(0, fim.y - y - 1.2f)) : 0, 0), t, 7 / 1.15f, 1.2f, .71f, noChao ? .8f : 1, Energia.HAKAI);
        for (int i = 0; i < n(200); i++) {
            Vector3f d = solto(dado);
            if (noChao) {
                d.y = Math.abs(d.y) * .9f;
            }
            brasa.poe(new Vector3f(d).mul(.6f).add(fim), d.mul(10 + 22 * dado.f()), t + .05f * dado.f(), .5f + .9f * dado.f(), .04f + .15f * dado.f() * dado.f(), 1);
        }
        if (noChao) {
            Energia.po(po, dado, n(700), new Vector3f(fim.x, y + .05f, fim.z), 6.4f, t + .3f, 0, 1.6f, 1.4f, 1.5f, .13f);
            Tinta.anel(mundo(new Vector3f(fim.x, y + .2f, fim.z)), 1.2, 11, 1.2);
        }
    }

    // ---------- the frame ----------

    @Override
    float fim() {
        return bum < 0 ? t + 5 : bum + 3.6f;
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
    boolean camada() {
        return true;
    }

    @Override
    Vec3 centro() {
        return mundo(c);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        girou += dt * (.9f + .9f * su(t / 5) + (pega < 0 ? 0 : 1.4f * su((t - pega) / .4f)));
    }

    private float fecha() {
        return marcado < 0 ? 0 : su((t - marcado + .16f) / .15f);
    }

    private float batida() {
        return pega < 0 || bum >= 0 ? 0 : exp(-((t - pega) % .25f) * 11);
    }

    @Override
    void quadro(double agora) {
        if (bola == null ? t > 1.5f && bum < 0 : bum < 0 && sumiu >= 0 && t - sumiu > .4f) {
            corta(agora);
        }
        if (bola != null && bum < 0) {
            bola.em(agora * 20);
            if (bola.viva()) {
                raio = bola.raio();
                c = rel(bola.pos());
                // it grows up out of the hand instead of swallowing him; let go, it comes down to where the server has it
                c.y += raio * .85f * (solta < 0 ? 1 : 1 - lento((t - solta) / 1.6f));
            } else if (sumiu < 0) {
                sumiu = t;
            }
        }
        float q = bum < 0 ? -1 : t - bum, r = raio(), pul = batida(), v1 = su(t / .5f) * (bola == null ? 0 : 1);
        Entity e = pega < 0 || bum >= 0 || cortado() || Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(preso);
        if (e != null) {
            Vector3f p = rel(e.getPosition(UltCena.parcial()));
            v.set("uHk", .55f + .45f * pul, t).set("uHv", p.x, p.y, p.z, e.getBbHeight());
        } else {
            v.set("uHk", 0, 0);
        }
        if (q < 0) {
            v.set("uBola", c.x, c.y, c.z).set("uBr", Math.max(.1f, r)).set("uAlc", 3 + r * 1.7f).set("uLuz", 1.25f * v1 * (1 + .4f * pul) * corta).set("uOndaF", 0);
            if (t > .5f && bola != null && !cortado()) {
                Tinta.dobra(mundo(c), r * 1.7, .10, 1, 0);
            }
            return;
        }
        v.set("uBola", fim.x, fim.y, fim.z).set("uBr", 3).set("uAlc", 11).set("uLuz", 2.1f * exp(-q * 2.6f)).set("uOnda", q * 24).set("uOndaF", exp(-q * 4));
        if (q < .45f) {
            Tinta.dobra(mundo(fim), 15, .8 * (1 - q / .45), 2, eo(q / .45f, 2) * .95);
        }
    }

    private float raio() {
        return raio * eo(t / .35f, 3) * (1 - .88f * fecha()) * corta;
    }

    @Override
    void malhas() {
        solidas = true;
        float q = bum < 0 ? -1 : t - bum, fe = fecha(), pul = batida(), r = raio();
        Matrix4f aqui = new Matrix4f().translation(c);
        if (bola != null && q < .02f) {
            foices.desenha(this, c, cl((t - .5f) / 3, 0, 1), girou, Math.max(fe * .7f, 1 - corta), r);
            entra.desenha(this, t, aqui, new Vector3f(), solta >= 0 ? solta : cortado() ? tc : -1);
            if (pega >= 0) {
                pele.desenha(this, t - pega, aqui, cortado() ? tc - pega : -1);
            }
            orbe.desenha(this, c, r * (1 + .035f * pul), null, 0, .43f, girou, .10f * pul + .4f * fe, 1, pega < 0 ? 0 : su((t - pega) / .25f), true);
        }
        if (q >= 0) {
            estouro.desenha(this, t);
            brasa.desenha(this, t, Fogo.MUNDO, -1);
            po.desenha(this, t, Fogo.MUNDO, -1);
        }
    }

    @Override
    void livra() {
        super.livra();
        orbe.livra();
        foices.livra();
        entra.livra();
        pele.livra();
        brasa.livra();
        po.livra();
        if (estouro != null) {
            estouro.livra();
        }
    }

    @Override
    void camera(Lente l, float n) {
        float g = n * lento((t - .6f) / 3) * (solta < 0 ? 1 : 1 - lento((t - solta - .4f) / 2));
        l.d = 4 + 4.2f * g;
        l.lado = .95f + 1.5f * g;
        l.alto = .15f + .5f * g;
        l.sobe = 5 * g;
    }
}
