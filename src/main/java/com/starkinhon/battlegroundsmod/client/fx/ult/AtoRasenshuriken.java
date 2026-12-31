// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Esfera;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Laminas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Fuuton: Rasenshuriken (V in the mode): a disc lying flat over the hand, four blades of wind turning round a Rasengan. Where it
// lands a clear sphere of needles opens with whoever is in it to be seen, and at the end it winds up into the middle and lets go.
final class AtoRasenshuriken extends AtoNaruto {
    private static final float RAIO = 9;

    private final int id;
    private final Bola bola = new Bola(1.9f);
    private final Laminas laminas = new Laminas();
    private final Esfera esfera = new Esfera();
    private final Fitas entra = fitas(NarutoPecas.VENTO, 3), rasto = fitas(NarutoPecas.VENTO, 6, true), fim = fitas(NarutoPecas.VENTO, 8);
    private final Uzumaki sob = giro(NarutoPecas.TERRA, 2.5f), piso = giro(NarutoPecas.TERRA, 2.6f), fecha = giro(NarutoPecas.VENTO, 1.9f);
    private final Poeira poeira = poeira(5), solo = poeira(3);
    private final Agulhas agulhas;
    private final Vector3f p = new Vector3f(), o0 = new Vector3f(), d = new Vector3f(0, 0, 1), c = new Vector3f();
    private float lanca = -1, toca = -1, acaba, sumiu = -1, giroE, chao;
    private boolean temChao, abriu, soltou;

    AtoRasenshuriken(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(NarutoNet.RASENSHURIKEN, dono, pos, dir, 61, agora, .55f, .82f, 1);
        this.id = id;
        agulhas = new Agulhas(r, n(150));
        lote(agulhas.l);
        entra.joga(r, t, n(30), new Leva(t + .5f, 1.7f, .8f, 3, .35f, .62f, 0, 0, 1.3f, .05f, .075f, .5f, 1))
                .joga(r, t, n(12), new Leva(t + .9f, 1.4f, .9f, 2.6f, .3f, .7f, -2.3f, 0, .3f, .05f, .07f, .5f, 1));
        rasto.joga(r, t, n(14), new Leva(0, .6f, .30f, .9f, 1.3f, .5f, 0, -5.5f, .6f, .10f, .7f));
        o0.set(perto(pe, -.3, 2.82, .05));
        p.set(o0);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            lanca = t;
            if (dir.lengthSqr() > 1.0e-6) {
                d.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
                rumo(dir.x, dir.z);
            }
        } else if (fase == 2) {
            toca = t;
            acaba = t + outro / 20;
            c.set(rel(pos));
            chao = (float) (valor - ancora.y);
            temChao = c.y - chao < 7 && c.y - chao > -2;
            estala(c, 0xEBF7FF, .20f, 3, .24f, 5);
        } else if (fase == 3) {
            sumiu = t;
        }
    }

    @Override
    Vec3 centro() {
        return toca > 0 ? mundo(c) : super.centro();
    }

    @Override
    float fim() {
        return sumiu > 0 ? sumiu + .8f : toca > 0 ? acaba + 1.9f : falou + (lanca > 0 ? 2.2f : 3.8f);
    }

    @Override
    boolean quieto() {
        return toca > 0 && t > acaba + 1.3f;
    }

    private float inteira() {
        return toca > 0 ? 0 : cortado() ? corta : sumiu > 0 ? 1 - su((t - sumiu) / .15f) : 1;
    }

    // whoever the wind holds sways in it
    @Override
    Quaternionf corpo(Entity e, float parcial) {
        if (toca < 0 || t > acaba + .1f || e.getId() == dono) {
            return null;
        }
        Vector3f q = rel(e.getPosition(parcial)).add(0, 1, 0);
        float k = su((RAIO - q.distance(c)) / 1.5f) * su((t - toca) / .3f) * (1 - su((t - acaba) / .1f));
        if (k < .01f) {
            return null;
        }
        return new Quaternionf().rotationAxis(.35f * k * sin(t * 4.2f + e.getId()), new Vector3f(rx, .25f, rz).normalize()).rotateY(.5f * k * sin(t * 5));
    }

    @Override
    Vector3f treme(Entity e) {
        return toca > 0 && t < acaba && e.getId() != dono && rel(e.position()).distance(c) < RAIO ? new Vector3f(.05f * sin(t * 71), 0, .05f * sin(t * 83)) : null;
    }

    @Override
    void quadro(double agora) {
        float s = lanca < 0 ? -1 : t - lanca, w = toca < 0 ? -1 : t - toca, f = toca < 0 ? -9 : t - acaba, k = su(((t - INI) * 20 - 18) / 30);
        if (toca < 0) {
            if (lanca < 0) {
                rumoDe(entidade());
            }
            Vector3f q = fluxo(SubNet.RASENSHURIKEN, id);
            if (q != null) {
                // the server's ball sits a little lower than where the hand holds it
                p.set(q).add(0, .27f * (1 - su(s / .3f)), 0);
            }
            if (lanca < 0) {
                o0.set(p);
            } else if (s > .02f) {
                poSolo();
            }
            luz(p, .5f, 5.5f + 3 * k, (.35f + .85f * k) * (.95f + .05f * sin(t * 33)) * inteira());
            v.set("uVento", .3f + .6f * k);
            return;
        }
        giroE += dt * (2.9f + 3 * exp(-w * 3) + 4 * su((f + .6f) / .6f));
        Vector3f e = bojo();
        luz(e, 2, 24, f > 0 ? 1.7f * exp(-f * 3) : 1.05f + .7f * exp(-w * 5) + .08f * sin(t * 37));
        v.set("uVento", f > 0 ? 1.8f * exp(-f * 1.4f) : 1.5f);
        dobra(e, 13, .55f, w, .5f);
        dobra(e, 15, .7f, f - .1f, .5f);
        Vector3f g = new Vector3f(c.x, chao, c.z);
        if (!abriu && w > .2f) {
            abriu = true;
            if (temChao) {
                poeira.leva(r, t, n(44), g, t, .05f, 7.5f, true, 13, 4, 1.6f, 1.1f, -1, 0, .1f);
            }
        }
        if (!soltou && f > .1f) {
            soltou = true;
            estala(e, 0xEBF7FF, .16f, 3, .22f, 5);
            fim.joga(r, t, n(22), new Leva(t, .06f, .75f, 1, 11, .36f, .3f, 6.5f, 1.5f, .40f, .55f));
            if (temChao) {
                poeira.leva(r, t, n(34), g, t, .05f, 7, true, 13, 8, 1.7f, 1.25f, -1, 0, .1f);
            }
        }
    }

    // the wind of the flying disc opens the dust to both sides
    private void poSolo() {
        float y = UltCena.chao(ancora, p.x, p.z, -9000);
        if (p.y - y > 3 || p.y < y) {
            return;
        }
        for (int i = agora(r, 38); i > 0; i--) {
            int lado = r.f() < .5f ? 1 : -1;
            solo.um(t, perto(new Vector3f(p.x, y + .08f, p.z), lado * .4, 0, 0), gira(lado * (2 + 3 * r.d()), 1 + 1.4 * r.d(), 1.5), t, .6f + .5f * r.f(), .22f + .24f * r.f(), y + .05f);
        }
    }

    private Vector3f bojo() {
        return new Vector3f(c).add(0, 1.2f * su((t - toca) / .6f), 0);
    }

    @Override
    void frente() {
        float tk = (t - INI) * 20, s = lanca < 0 ? -1 : t - lanca, k = su((tk - 18) / 30), vale = inteira();
        if (s < .5f) {
            sob.desenha(this, t, noChao(pe).add(0, .05f, 0), CIMA, 1.2f + 1.9f * k, .01f, s > 0 ? .1f + .9f * cl(s / .5f, 0, 1) : .15f, t * 6, .7f * k * corta, .3f);
        }
        if (toca > 0) {
            float w = t - toca, f = t - acaba;
            Vector3f e = bojo();
            if (temChao && f < .7f) {
                piso.desenha(this, t, new Vector3f(c.x, chao + (w > .2f ? .35f : .1f), c.z), CIMA, 3 + 9.5f * eo(w / .6f, 2), .01f, f > 0 ? cl(f / .7f, 0, 1) : .12f, giroE * .5f, .85f, .42f);
            }
            float raio = Math.max(.05f, RAIO * eo(w / .45f, 3) * (1 - .80f * lento((f + .30f) / .42f)));
            // the page's hole is this deep under the ground
            float fundo = temChao ? chao - 3.4f : -9000;
            esfera.desenha(this, e, raio, giroE, f > .12f ? cl((f - .12f) / .1f, 0, 1) : 0, .95f * su(w / .05f), fundo);
            agulhas.desenha(this, t, e, raio / RAIO, su(w / .3f) * (1 - su((f + .1f) / .2f)), fundo);
            if (f > -.32f) {
                fecha.desenha(this, t, e, CIMA, f < .1f ? 10 * (1 - .75f * lento((f + .32f) / .42f)) : 2.5f + 10 * eo((f - .1f) / .5f, 3), .05f,
                        f > .1f ? cl((f - .1f) / .6f, 0, 1) : .3f * (1 - su((f + .32f) / .2f)), giroE * 1.3f, .9f * su((f + .32f) / .2f), f > .1f ? .15f + .5f * cl(f / .6f, 0, 1) : .05f);
            }
            fim.desenha(this, t, new Vector3f(e.x, temChao ? chao + .4f : e.y, e.z), CIMA);
        } else if (vale > .01f) {
            float q = Math.max(0, t - INI - .4f), gi = -(q < 1.6f ? 7 * q * q / 1.6f + 3 * q : 16 + 17 * (q - 1.6f));
            entra.desenha(this, t, o0, CIMA, (1 - su(s / .1f)) * vale, olhos ? .6f : 1);
            rasto.desenha(this, t, p, d, s > .02f ? vale : 0, 1);
            Vector3f cima = new Vector3f(.05f * sin(t * 7), 1, .05f * (float) Math.cos(t * 6) + (s > 0 ? .10f : 0)).normalize();
            laminas.desenha(this, t, p, cima, 1.2f * k * (1 + .02f * sin(t * 60)) * vale, gi, 1);
            bola.desenha(this, t, p, .26f * (.3f + .7f * su((tk - 6) / 18)) * (1 + .03f * sin(t * 47)), su((tk - 5) / 6), 1 - vale, .6f);
        }
        po();
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
        laminas.livra();
        esfera.livra();
    }
}
