// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Tesouras;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Clivar (C held): the scissors open and shut in his hand while he charges, he runs and lays his palm on them, the "cut here" line
// goes round the body with three pairs walking on it, and when they shut the whole cut comes out at their back.
final class AtoClivar extends AtoItadori {
    private static final float VOLTA = 6.2832f, ALCANCE = 8.5f;

    private final float carga;
    private final Tesouras tesouras = new Tesouras();
    private final Luzes puxa = luzes(ItadoriPecas.ENERGIA, .5f), ar = luzes(ItadoriPecas.AR, .15f), folhas = luzes(ItadoriPecas.ENERGIA, .22f), linguas = luzes(ItadoriPecas.ENERGIA, .9f),
            faiscas = luzes(ItadoriPecas.FIO, .5f), linha = vivas(ItadoriPecas.FIO, .05f, 4);
    private float corre = -1, palma = -1, corte = -1, largo = .6f, alto = 1.8f;
    private int alvo = -1;
    private final Vector3f ct = new Vector3f(), lugar = new Vector3f();

    AtoClivar(int dono, Vec3 pos, Vec3 dir, float carga, double agora) {
        super(ItadoriNet.CLIVAR, dono, pos, dir, 41, .4f, agora, AZUL);
        this.carga = carga;
        lote(tesouras.l);
        lugar.set(pe);
        ct.set(pe).add(0, 1.1f, 0);
        for (int i = n(26); i > 0; i--) {
            Vector3f p = la(-.42f, .95f, .55f), d = ItadoriPecas.un(r);
            puxa.um(t, new Vector3f(d).mul(1.3f + .7f * r.f()).add(p), p, .02f + .02f * r.f(), t + (carga - .2f) * r.f(), .3f, 2, 1, ItadoriPecas.un(r).mul(.3f), 0);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        rumoDo(dir);
        if (fase == 1) {
            corre = t;
            Vector3f p = rel(pos);
            for (int i = n(34); i > 0; i--) {
                float z = -1 + (b - 1) * r.f();
                Vector3f a = perto(p, (r.d() - .5) * 1.5, .2 + 1.7 * r.d(), z);
                ar.um(t, a, perto(a, 0, 0, 2 + 2.5 * r.d()), .022f + .02f * r.f(), t + .175f * cl(z / Math.max(1, b), 0, 1), .22f + .12f * r.f(), 0, 1, null, 0);
            }
            for (int i = 0, q = n(24); i < q; i++) {
                float z = b * i / q, l = i % 2 == 0 ? -1 : 1;
                Vector3f a = noChao(perto(p, .2 * l, 0, z));
                torroes.um(t, new Vector3f(a).add(0, .05f, 0), gira(l * (1 + r.d()), .6 + r.d(), -1.4), t + .2f * i / q, .5f + .3f * r.f(), .16f + .2f * r.f(), a.y);
            }
            saias.mais(noChao(p), t, 2.2f, .3f, .6f, .4f);
        } else if (fase == 2) {
            palma = t;
            alvo = (int) b;
            largo = c;
            ar.joga(r, t, n(14), centroDele(), gira(0, 0, 1), t, Jato.ar(.6f, 1.8f, .03f, .24f));
            treme(centroDele(), .3f);
        } else if (fase == 3) {
            centroDele();
            ct.set(rel(pos)).add(0, .1f, 0);
            corte = t;
            float y = ct.y - lugar.y;
            for (int l = -1; l <= 1; l += 2) {
                for (float h = .65f; h < 1.3f; h += .55f) {
                    folhas.um(t, perto(lugar, -.2 * l, y * h, -.7), perto(lugar, l * .85, y * h * .6 + .1, ALCANCE * .92), .15f, t + .01f, .34f, 0, 1, gira(l * .25, .1, 0), 0);
                }
                for (int k = 0; k < 16; k++) {
                    float u = (k + r.f()) / 16;
                    Vector3f p = noChao(perto(lugar, l * mx(.35f, .9f, u), 0, ALCANCE * u));
                    linguas.joga(r, t, 1, p, CIMA, t + .12f * u, Jato.lingua(.25f, 1.7f - .6f * u, .15f, .34f).torto(.1f));
                }
            }
            folhas.um(t, perto(ct, -2.1, .06, 0), perto(ct, 2.1, -.08, 0), .15f, t, .34f, 0, 1, null, 0);
            faiscas.joga(r, t, n(50), ct, gira(0, .15, 1), t, Jato.faisca(.7f, 5.5f, .034f, .5f).cai(2));
            ar.joga(r, t, n(34), ct, gira(0, 0, 1), t, Jato.ar(.5f, 7, .05f, .32f));
            sangra(ct, gira(0, .3, .9), 100, 11, .085f, .8f, c);
            sangra(ct, gira(0, .25, .8), 40, 7, .07f, .75f, c);
            sangra(ct, gira(0, .5, -.3), 26, 3.5f, .05f, 1, c);
            for (int i = 0, q = n(46); i < q; i++) {
                float u = r.f(), l = i % 2 == 0 ? -1 : 1;
                Vector3f p = noChao(perto(lugar, l * mx(.35f, .9f, u), 0, ALCANCE * u));
                torroes.um(t, new Vector3f(p).add(0, .1f, 0), gira(l * (1 + 2 * r.d()), 2.5 + 3.5 * r.d(), 2 + 2 * r.d()), t + .12f * u, .8f + .6f * r.f(), .3f + .35f * r.f(), p.y);
            }
            saias.mais(noChao(lugar), t, 4, .5f, .9f, .7f);
            estala(ct, 0xD9F0FF, .14f, 2, .2f, 4);
            treme(ct, 1.2f);
        }
    }

    // the middle of whoever he holds
    private Vector3f centroDele() {
        Entity e = quem(alvo);
        if (e != null && corte < 0) {
            lugar.set(rel(e.getPosition(UltCena.parcial())));
            alto = e.getBbHeight();
            ct.set(lugar).add(0, alto * .61f, 0);
        }
        return ct;
    }

    @Override
    float fim() {
        return corte > 0 ? corte + 1.6f : palma > 0 ? palma + 1.5f : corre > 0 ? corre + 1.2f : INI + carga + 1;
    }

    @Override
    void quadro(double agora) {
        if (corte > 0) {
            float f = t - corte;
            clareia(perto(ct, 0, 0, 1.5), 2 * exp(-f * 5), 9);
            dobra(ct, 5.5f, .6f, f, .26f);
            v.set("uVento", 1.4f * exp(-f * 2.6f));
        } else if (palma > 0) {
            clareia(centroDele(), corta * (.35f + .5f * fecho()), 4);
        } else {
            clareia(new Vector3f(pes()).add(0, 1.2f, 0), corta * (.25f + .35f * cl((t - INI) / carga, 0, 1)), 4);
        }
    }

    private float fecho() {
        return cl((t - palma - .3f) / .2f, 0, 1);
    }

    // the line round them
    private Vector3f volta(float a, float raio) {
        return perto(ct, Math.cos(a) * raio, .10 * Math.sin(a * 2 + .6), Math.sin(a) * raio);
    }

    @Override
    void malhas() {
        tesouras.comeca();
        linha.comeca();
        float s = t - INI;
        if (palma < 0) {
            Vector3f h = mao(true, 11.5f), o = mao(true, 3);
            float tam = .85f;
            if (olhos) {
                // held up at the corner of his own eyes
                h = diante(.62f, -.52f, 1.05f);
                o = diante(.80f, -.95f, .75f);
                tam = .5f;
            }
            if (h != null) {
                Vector3f d = new Vector3f(h).sub(o).normalize();
                float ab = .10f + .50f * (float) Math.pow(Math.abs(sin(s * (12 + 6 * Math.min(s, carga)))), .8), k = su(s / .2f);
                tesouras.poe(new Vector3f(d).mul(.33f * tam).add(h), d, olhos ? new Vector3f(v.all("uCam")).sub(h).cross(d).normalize() : new Vector3f(0, 1, .2f), tam * k, corre < 0 ? ab : .5f, Math.max(1 - corta, 1 - k));
            }
        } else if (corte < 0 || t < corte + .06f) {
            centroDele();
            float li = t - palma, da = cl((li - .02f) / .22f, 0, 1), k = fecho(), ap = Math.max(1 - corta, corte > 0 ? (t - corte) / .06f : 0), raio = (largo * .75f + .15f) * (1 - .25f * su((li - .42f) / .08f)), a0 = -1.5708f;
            for (int i = 0; i < 24 && i / 24f <= da; i++) {
                float a = a0 + i / 24f * VOLTA, at = cl(k * 3.2f - i / 8f % 1 * 2.2f, 0, 1);
                linha.poe(volta(a, raio), volta(a + .095f, raio), (.020f + .022f * at) * (1 - ap), 0, .8f + .3f * at, null, i * .37f);
            }
            for (int j = 0; j < 3; j++) {
                float a = a0 + (j / 3f + .02f + .29f * k) * VOLTA, ap2 = su((li - .10f - .05f * j) / .1f);
                Vector3f p = volta(a, raio), d = volta(a + .1f, raio).sub(p).normalize();
                p.add(gira(Math.cos(a), 0, Math.sin(a)).mul(.10f));
                tesouras.poe(p, d, CIMA, .50f * ap2, k < 1 ? .12f + .42f * Math.abs(sin(k * 7.85f + li * 9)) : .02f, Math.max(ap, 1 - ap2));
            }
        }
        tesouras.desenha(this, t);
    }

    @Override
    void meio() {
        super.meio();
        float s = t - INI;
        Vector3f h = palma < 0 ? mao(true, 11.5f) : null, o = h == null ? null : mao(true, 3);
        if (h != null) {
            quadros.brilho(this, t, ItadoriPecas.ENERGIA, new Vector3f(h).sub(o).normalize().mul(.25f).add(h), corta * (.10f * su(s / .2f) + .10f * su(s / carga)), .8f, .6f);
        } else if (corte > 0) {
            quadros.brilho(this, t, ItadoriPecas.ENERGIA, ct, exp(-(t - corte) * 12), 1, .6f);
        }
    }
}
