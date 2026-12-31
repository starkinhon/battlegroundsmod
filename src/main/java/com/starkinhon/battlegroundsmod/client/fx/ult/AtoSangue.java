// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Caroco;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Sangue;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.phys.Vec3;

// Sangue Perfurante (V) and the Convergence (V held): liquid blood, no light of its own. A ball trembles between the palms and goes
// out in a thread so fast it tears the air; held, threads leave his body and wind into the ball, and the jet is a river with ropes
// of blood round it that rakes the ground.
final class AtoSangue extends AtoItadori {
    private static final float[] VELOZ = {160, 130};

    private final Caroco bola = new Caroco("it_bola", 12);
    private final Sangue dedos = new Sangue(20, 8), jato = new Sangue(90, 14), fios = new Sangue(26, 8), cordas = new Sangue(150, 7);
    private final Luzes ar = luzes(ItadoriPecas.AR, .15f);
    private float cresce = -1, solta = -1, acaba = -1, disse;
    private boolean grosso;
    // the jet's two ends at the last two words of the server
    private final Vector3f de = new Vector3f(), ate = new Vector3f(), ate0 = new Vector3f();

    AtoSangue(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(ItadoriNet.SANGUE, dono, pos, dir, 61, .5f, agora, CARNE);
        lote(dedos.l);
        lote(jato.l);
        lote(fios.l);
        lote(cordas.l);
        de.set(pe);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            cresce = cresce < 0 ? t : cresce;
        } else if (fase == 2) {
            rumoDo(dir);
            grosso = b > .5f;
            solta = t;
            disse = t;
            de.set(rel(pos));
            ate.set(new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).add(de));
            ate0.set(ate);
            Vector3f d = new Vector3f(ate).sub(de), z = new Vector3f(d).normalize(), x = new Vector3f(CIMA).cross(z).normalize(), y = new Vector3f(z).cross(x);
            float comp = d.length();
            for (int i = n(grosso ? 60 : 26); i > 0; i--) {
                double a = r.d() * 6.283;
                float q = 1 + Math.min(comp * .6f, grosso ? 24 : 18) * r.f(), raio = grosso ? .7f + .5f * r.f() : .14f + .2f * r.f(), vai = (grosso ? 4 : 3) * (1 + r.f());
                Vector3f lado = new Vector3f(x).mul((float) Math.cos(a) * raio).add(new Vector3f(y).mul((float) Math.sin(a) * raio)), p = new Vector3f(z).mul(q).add(de).add(lado);
                ar.um(t, p, new Vector3f(z).mul(vai).add(p).add(lado.mul(grosso ? .2f : .5f)), (grosso ? .035f : .02f) + (grosso ? .03f : .02f) * r.f(), t + q / VELOZ[grosso ? 1 : 0] + (grosso ? .63f : .16f) * r.f(), .16f + .14f * r.f(), 0, 1, null, 0);
            }
            ar.joga(r, t, n(grosso ? 30 : 16), de, new Vector3f(z).mul(-.2f), t, Jato.ar(1, grosso ? 2.6f : 1.2f, grosso ? .04f : .025f, .2f));
            sangra(de, new Vector3f(z).mul(.4f).add(0, .15f, 0), grosso ? 30 : 16, grosso ? 5 : 3, grosso ? .06f : .035f, 1, 0x9E1416);
            Vector3f p = noChao(pes());
            saias.mais(p, t, grosso ? 4.2f : 2.4f, grosso ? .5f : .28f, grosso ? 1 : .6f, .3f);
            leva(grosso ? 16 : 9, p, t, .5f, grosso ? 5 : 3.4f, 1.6f, grosso ? .9f : .6f, grosso ? .32f : .2f, 2.3f, true);
            treme(de, grosso ? .9f : .4f);
        } else if (fase == 3 && solta > 0) {
            ate0.set(ponta());
            disse = t;
            de.set(rel(pos));
            ate.set(new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).add(de));
            acaba = b > .5f ? t : acaba;
        } else if (fase == 4) {
            Vector3f d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).normalize(), p = rel(pos);
            sangra(new Vector3f(d).mul(.35f).add(p), d, grosso ? 60 : 46, grosso ? 11 : 10, grosso ? .10f : .055f, grosso ? .6f : .42f, c);
            sangra(new Vector3f(d).mul(-.3f).add(p), new Vector3f(d).mul(-1).add(0, .4f, 0), grosso ? 34 : 20, grosso ? 5 : 4, grosso ? .07f : .045f, .95f, c);
            ar.joga(r, t, n(14), p, d, t, Jato.ar(.5f, 2.4f, .03f, .24f));
        } else if (fase == 5) {
            Vector3f p = rel(pos);
            sangra(new Vector3f(p).add(0, .15f, 0), gira(0, 1, .5), 10, 7, .10f, .9f, 0x9E1416);
            for (int i = n(6); i > 0; i--) {
                float l = r.f() < .5f ? 1 : -1;
                torroes.um(t, perto(p, l * .8, .1, 0), gira(l * (2 + 4 * r.d()), 2 + 4 * r.d(), 2 * r.d()), t + .05f * r.f(), .8f + .7f * r.f(), .35f + .4f * r.f(), p.y);
            }
        }
    }

    // where the jet ends now, between two of the server's ticks
    private Vector3f ponta() {
        return new Vector3f(ate0).lerp(ate, cl((t - disse) / .05f, 0, 1));
    }

    @Override
    float fim() {
        return solta < 0 ? (cresce < 0 ? INI + 1.6f : cresce + 2.2f) : (acaba > 0 ? acaba : t) + 1.6f;
    }

    // between his palms, or in front of his own eyes
    private Vector3f palmas(float raio) {
        Vector3f a = mao(true, 11), b = mao(false, 11);
        if (a != null && b != null) {
            return a.add(b).mul(.5f).add(gira(0, 0, .14 + .7 * raio));
        }
        if (olhos) {
            return diante(0, -.62f, 1.25f + raio);
        }
        return new Vector3f(pes()).add(gira(0, 1.2, .8));
    }

    @Override
    void quadro(double agora) {
        float q = solta < 0 ? -1 : t - solta;
        if (q < 0) {
            rumoDe(entidade());
        }
        clareia(de, 0, 5);
        v.set("uVento", q > 0 && acaba < 0 ? grosso ? 1.1f : .5f : 0);
        dobra(de, grosso ? 4 : 1.8f, grosso ? .55f : .4f, q, grosso ? .22f : .12f);
    }

    @Override
    void malhas() {
        float s = t - INI, q = solta < 0 ? -1 : t - solta, k2 = cresce < 0 ? 0 : su((t - cresce) / 1.05f), k = su(s / .3f), raio = (.22f * k + .14f * k2) * corta, so = acaba < 0 ? 0 : su((t - acaba) / (grosso ? .22f : .16f));
        // in his own eyes everything near is smaller, or it would cover who he aims at
        float perto = olhos ? .5f : 1;
        Vector3f bo = palmas(.22f * k + .14f * k2);
        if (s > 0) {
            bola.desenha(this, t, bo, perto * (q < 0 ? raio : grosso ? raio * 1.15f * (1 - so) : raio * Math.max(0, 1 - q / .3f)), .8f + .9f * Math.max(k2, su(s / .45f)));
        }
        dedos.comeca();
        fios.comeca();
        if (s > 0 && q < .05f) {
            for (int j = 0; j < 2; j++) {
                Vector3f h = mao(j == 0, 11);
                float l = j == 0 ? -1 : 1;
                for (int i = 0; h != null && i < 2; i++) {
                    dedos.fio(new Vector3f(h).add(0, (i - .5f) * .12f, 0), bo, .035f * k * corta, .05f * k * corta, perto(h, l * .10, .10 * Math.sin(s * 13 + i * 3), .05), new Vector3f(bo).add(0, .12f * sin(s * 17 + i + 1.571f), 0), 0, 1, 0, 0, 0, 0, false);
                }
            }
            dedos.desenha(this, t);
        }
        if (cresce > 0 && q < .1f && !olhos) {
            // threads out of his body, round him and into the ball
            Vector3f p0 = pes();
            float some = (1 - (q > 0 ? q / .1f : 0)) * corta;
            for (int i = 0; i < 16; i++) {
                float u = (t - cresce + .1f - ItadoriPecas.ha(i + 20) * .5f) / .28f, l = i % 2 == 0 ? -1 : 1;
                if (u <= 0) {
                    continue;
                }
                float g = (.022f + .03f * ItadoriPecas.ha(i + 30)) * some * (1 + .2f * sin(s * 9 + i)), ab = .75f + .3f * sin(s * 2 + i), w = s * 2.4f + i * 1.3f, cw = sin(w + 1.571f), sw = sin(w);
                Vector3f p = perto(p0, (ItadoriPecas.ha(i) - .5) * .7, .35 + 1.3 * ItadoriPecas.ha(i + 9), (ItadoriPecas.ha(i + 5) - .5) * .2);
                fios.fio(p, perto(bo, cw * raio * .5, sw * raio * .5, 0), g * .7f, g * 1.2f, perto(p, l * ab, .35 * cw, -.25 + .3 * sw), perto(bo, l * .75 * Math.cos(w * .7), .65 * sw, .45 * cw), 0, eo(u, 3), .035f, 5, i, 9, false);
            }
            fios.desenha(this, t);
        }
        if (q > 0 && so < 1) {
            Vector3f a = bo, b = ponta();
            float comp = a.distance(b), vai = Math.max(Math.min(1, q * VELOZ[grosso ? 1 : 0] / Math.max(1, comp)), so);
            jato.comeca();
            cordas.comeca();
            if (grosso) {
                float pu = (1 + .06f * sin(q * 70)) * corta;
                jato.fio(a, b, (olhos ? .13f : .40f) * pu, .47f * pu, null, null, so, vai, 0, 0, 0, 0, true);
                for (int i = 0; i < 5; i++) {
                    cordas.fio(a, b, (.12f + .05f * ItadoriPecas.ha(i)) * perto * corta, (.15f + .05f * ItadoriPecas.ha(i + 3)) * corta, null, null, so, vai, (.30f + .22f * ItadoriPecas.ha(i + 7)) * (olhos ? .35f : 1), .45f + .75f * ItadoriPecas.ha(i * 3 + 1), i * 1.257f, 26, true);
                }
            } else {
                jato.fio(a, b, .065f * (1 + .2f * sin(q * 90)) * corta, .05f * corta, null, null, so, vai, 0, 0, 0, 0, true);
                for (int i = 0; i < 2; i++) {
                    cordas.fio(a, b, .018f * corta, .012f * corta, null, null, so, vai, .085f, 3.2f, i * 3.1416f, 40, true);
                }
            }
            jato.desenha(this, t);
            cordas.desenha(this, t);
        }
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
