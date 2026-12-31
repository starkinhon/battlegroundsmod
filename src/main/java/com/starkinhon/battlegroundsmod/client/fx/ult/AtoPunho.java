// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Caroco;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.RaioNegro;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Punho Divergente (Z): the fist lands dry, only air; three ticks later the energy arrives and tears out of their back in blue. The
// ring closes on them and turns red when it is time. The Black Flash is born in the fist and goes through them, with a strong red
// light on the place.
final class AtoPunho extends AtoItadori {
    private static final float[] LADO = {.10f, -.10f, 0, 0}, ALTO = {0, .02f, .55f, -.1f};

    private final Luzes ar = luzes(ItadoriPecas.AR, .2f), energia = luzes(ItadoriPecas.ENERGIA, 1.1f), rubra = luzes(ItadoriPecas.VERMELHO, 1), maos = vivas(ItadoriPecas.ENERGIA, 1, 10);
    private final RaioNegro raios = new RaioNegro();
    private final Caroco nucleo = new Caroco("it_nucleo", 10);
    // where each fist was, from his feet: time, x, y, z
    private final ArrayDeque<float[]>[] rastro = novos();
    private final Vector3f ct = new Vector3f(), alvo = new Vector3f();
    private int socos, quem = -1;
    private float soco = -9, eco = -9, anel = -1, fecha = .8f, janela = .2f, solto = -1, bate = -1, larga = -1, acaba = -1, pontos;

    AtoPunho(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(ItadoriNet.PUNHO, dono, pos, dir, 11, .35f, agora, AZUL);
    }

    @SuppressWarnings("unchecked")
    private static ArrayDeque<float[]>[] novos() {
        return new ArrayDeque[] {new ArrayDeque<float[]>(), new ArrayDeque<float[]>()};
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            rumoDo(dir);
            ct.set(rel(pos));
            soco = t;
            int i = socos++ % 4;
            ar.joga(r, t, n(12), ct, gira(-.2 * LADO[i], -.2 * ALTO[i], -.2), t, Jato.ar(1, .75f, .022f, .16f));
            sangra(ct, gira(0, .3, .8), 5, 3, .035f, .8f, c);
        } else if (fase == 2) {
            rumoDo(dir);
            Vector3f p = rel(pos), d;
            int i = Math.max(0, socos - 1) % 4;
            d = gira(LADO[i], ALTO[i], 1).normalize();
            alvo.set(p);
            ct.set(perto(p, 0, 0, -.3));
            eco = t;
            float g = 1 + .12f * i;
            energia.joga(r, t, n(5), new Vector3f(d).mul(-.15f).add(ct), d, t, Jato.lingua(.16f, 1.5f * g, .15f * g, .26f));
            energia.joga(r, t, n(9), perto(p, 0, 0, .12), d, t + .03f, Jato.lingua(.62f, 1.75f * g, .15f * g, .42f).torto(.35f));
            energia.joga(r, t, n(18), p, d, t, Jato.faisca(.9f, 2, .028f, .38f));
            leva(5, noChao(perto(p, 0, -1.1, 0)), t, .5f, 2.4f, 1.6f, .5f, .16f, 2, false);
            treme(p, .3f);
        } else if (fase == 3) {
            quem = (int) dir.x;
            anel = t;
            solto = -1;
            fecha = b / 20;
            janela = c / 20;
        } else if (fase == 4) {
            solto = t;
        } else if (fase == 5) {
            rumoDo(dir);
            ct.set(rel(pos));
            bate = t;
            solto = solto < 0 ? t : solto;
            for (int i = 0; i < 11; i++) {
                raios.um(r, ct, ItadoriPecas.un(r).add(gira(0, .12, .45)).normalize(), 1.5f + 1.5f * r.f(), .07f + .05f * r.f(), t + .02f * r.f(), .2f + .1f * r.f(), .16f);
            }
            for (int i = 0; i < 5; i++) {
                raios.um(r, ct, ItadoriPecas.un(r).add(gira(0, .1, .3)).normalize(), 1 + 1.1f * r.f(), .045f, t + .4f + .04f * r.f(), .10f, .16f);
            }
            rubra.joga(r, t, n(26), ct, gira(0, .2, .4), t, Jato.faisca(1.2f, 2.2f, .03f, .4f));
            saias.mais(noChao(perto(ct, 0, -1.18, .3)), t + .01f, 2.6f, .3f, .6f, .2f);
            estala(ct, 0xFFDBDB, .12f, 2, 0, 0);
            treme(ct, 1.3f);
        } else if (fase == 6) {
            rumoDo(dir);
            larga = t;
            for (int i = 0; i < 13; i++) {
                raios.um(r, perto(ct, 0, 0, .2), ItadoriPecas.un(r).mul(.75f).add(gira(0, .16, 1)).normalize(), 2.6f + 3.2f * r.f(), .12f + .08f * r.f(), t + .02f * r.f(), .24f + .14f * r.f(), .22f);
            }
            for (int w = 5; w < 18; w += 6) {
                for (int i = 0; i < 4; i++) {
                    raios.um(r, perto(ct, (r.d() - .5) * 1.4, -1.08 + .5 * r.d(), .3 + 1.4 * r.d()), ItadoriPecas.un(r).add(gira(0, .7, .5)).normalize(), .8f + .9f * r.f(), .04f, t + w / 20f + .06f * r.f(), .10f, .16f);
                }
            }
            rubra.joga(r, t, n(9), ct, gira(0, .05, 1), t, Jato.lingua(.4f, 4.4f, .15f, .34f).torto(.2f));
            rubra.joga(r, t, n(46), ct, gira(0, .25, .8), t, Jato.faisca(1, 5, .04f, .6f).cai(2));
            ar.joga(r, t, n(40), perto(ct, 0, 0, .3), gira(0, 0, 1), t, Jato.ar(.42f, 7, .05f, .3f));
            sangra(ct, gira(0, .3, 1), 44, 9, .07f, .6f, c);
            Vector3f p = noChao(perto(ct, 0, -1.18, .3));
            saias.mais(p, t + .01f, 5, .5f, 1, .6f);
            leva(16, p, t + .02f, 1.2f, 7, 4, 1.1f, .5f, -1, false);
            leva(16, perto(p, 0, 0, 1), t + .03f, .5f, 12, 2, 1, .45f, 1.2f, false);
            estala(ct, 0xFFDBDB, .16f, 2, .25f, 4);
            treme(ct, 1.1f);
        } else if (fase == 7) {
            acaba = t;
        }
    }

    @Override
    float fim() {
        return larga > 0 ? larga + 1.7f : bate > 0 ? bate + 2 : acaba > 0 ? acaba + 1 : INI + 11;
    }

    private Vector3f atras(int j, float quanto) {
        float[] h = null;
        for (float[] x : rastro[j]) {
            h = x;
            if (t - x[0] >= quanto) {
                break;
            }
        }
        return new Vector3f(h[1], h[2], h[3]);
    }

    // The energy holds on to each fist and its tail stays behind when the hand goes.
    private void punhos(float on) {
        maos.comeca();
        pontos = 0;
        if (on < .01f) {
            return;
        }
        Vector3f pes = pes();
        for (int j = 0; j < 2; j++) {
            Vector3f h = mao(j == 0, 9);
            if (h == null) {
                continue;
            }
            Vector3f daqui = new Vector3f(h).sub(pes);
            if (rastro[j].isEmpty() || t - rastro[j].peekFirst()[0] > .012f) {
                rastro[j].addFirst(new float[] {t, daqui.x, daqui.y, daqui.z});
                if (rastro[j].size() > 12) {
                    rastro[j].removeLast();
                }
            }
            Vector3f w = daqui.sub(atras(j, .05f));
            float corre = Math.min(1.2f, w.length() * 2);
            pontos = on;
            for (int i = 0; i < 10; i++) {
                float q = t * (2.1f + ItadoriPecas.ha(i) * 1.4f) + ItadoriPecas.ha(i * 3.1 + j), f = q - (float) Math.floor(q), a = ItadoriPecas.ha(i * 7 + j) * 6.28f + (float) Math.floor(t * 2.6f + i) * 2.4f;
                Vector3f o = new Vector3f(h).add(sin(a + 1.571f) * .12f, sin(a * 1.7f) * .10f - .02f, sin(a) * .12f);
                Vector3f p = new Vector3f(o).add(sin(a + 1.571f) * .08f, .16f + .26f * ItadoriPecas.ha(i + 5), sin(a) * .08f).add(new Vector3f(w).mul(-1.4f));
                maos.poe(o, p, on * (.034f + .03f * ItadoriPecas.ha(i * 5)) * sin(f * 3.1416f) * (1 + corre), 2, .9f, new Vector3f(sin(a * 2 + 1.571f) * .06f, 0, sin(a * 2) * .06f), i * .1f + j);
            }
        }
    }

    @Override
    void quadro(double agora) {
        float e = t - eco, s = t - soco, q = t - bate, g = larga < 0 ? -1 : t - larga;
        punhos(su((t - INI) / .25f) * (bate > 0 ? 1 - su(q / .08f) : 1) * (acaba > 0 ? 1 - su((t - acaba) / .35f) : 1) * corta);
        if (bate > 0) {
            cor(1, .015f, .03f);
            v.set("uTinge", 1).set("uVento", g > 0 ? 1.5f * exp(-g * 2.4f) : .3f);
            clareia(g > 0 ? new Vector3f(ct).add(0, .5f * su(g / .1f), 0) : ct, g < 0 ? cortado() ? 0 : 2 + .5f * sin(q * 53) : 6 * exp(-g * 2.4f), g > 0 ? 30 : 15);
            if (g < 0) {
                Tinta.dobra(mundo(ct), 1.6, .5 * Math.max(0, 1 - q / .7), 3, .3);
            } else {
                dobra(ct, 5.5f, .65f, g, .26f);
            }
            return;
        }
        dobra(ct, .9f, .3f, s, .1f);
        dobra(alvo, 1.7f, .35f, e, .14f);
        float hora = hora();
        if (hora > .3f && solto < 0) {
            cor(mx(.22f, 1, hora), mx(.52f, .1f, hora), mx(1, .14f, hora));
            clareia(peito(quem), .35f, 4);
        } else {
            cor(AZUL);
            clareia(e < .5f ? alvo : new Vector3f(pes()).add(0, 1.3f, 0), e < .5f ? 1.1f * exp(-e * 10) : 0, 4);
        }
    }

    private float hora() {
        return anel < 0 ? 0 : su((t - anel - fecha + janela + .02f) / .12f);
    }

    private Vector3f peito(int id) {
        Entity e = quem(id);
        return e == null ? alvo : rel(e.getPosition(UltCena.parcial())).add(0, e.getBbHeight() * .62f, 0);
    }

    @Override
    void malhas() {
        if (bate > 0) {
            float q = t - bate, g = larga < 0 ? -1 : t - larga;
            raios.desenha(this, t, false);
            raios.desenha(this, t, true);
            nucleo.desenha(this, t, ct, corta * (g < 0 ? .20f * eo(q / .04f, 3) * (1 + .16f * sin(q * 60)) * (1 + .5f * su((q - .36f) / .12f)) : .55f * (1 - su(g / .12f))), 1);
        }
    }

    @Override
    void meio() {
        super.meio();
        float e = t - eco, q = t - bate, g = larga < 0 ? -1 : t - larga;
        if (pontos > 0) {
            for (int j = 0; j < 2; j++) {
                Vector3f h = mao(j == 0, 9);
                if (h != null) {
                    quadros.brilho(this, t, ItadoriPecas.ENERGIA, h, .13f * pontos * (1 + .1f * sin(t * 37 + j)), .9f, .7f);
                }
            }
        }
        if (e < .3f) {
            quadros.brilho(this, t, ItadoriPecas.ENERGIA, perto(alvo, 0, 0, .1), .34f * eo(e / .05f, 3) * (1 - su((e - .04f) / .22f)), 1, .9f);
        }
        if (bate > 0) {
            quadros.brilho(this, t, ItadoriPecas.VERMELHO, ct, corta * (g < 0 ? .30f * (1 + .2f * sin(q * 47)) * su(q / .04f) : 1.15f * exp(-g * 7)), g < 0 ? .8f : 1, 1);
        }
    }

    @Override
    void frente() {
        super.frente();
        float s = t - anel, f = solto < 0 ? 0 : t - solto;
        Entity e = quem(quem);
        if (anel > 0 && s > 0 && f < .12f && e != null) {
            Vector3f p = peito(quem), olho = new Vector3f(v.all("uCam")).sub(p).normalize();
            p.add(olho.mul(Math.max(0, e.getBbWidth() * .9f - .4f)));
            quadros.anel(this, t, p, Math.max(1, e.getBbHeight() / 1.8f), mx(2.3f, .62f, cl(s / fecha, 0, 1)), hora(), su(s / .12f) * (1 - f / .12f) * corta);
        }
    }

    // is his Black Flash drawn here?
    @Override
    boolean guarda(int kind, int id) {
        return kind == ItadoriNet.FLASH && id == dono;
    }

    @Override
    void livra() {
        super.livra();
        raios.livra();
        nucleo.livra();
    }
}
