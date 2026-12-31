// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Letra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Explode (Shift+V): the one order in red. The letters go into the body one by one, its veins light up from inside while it swells, and in
// the burst the word comes out of it, huge, a letter to each side.
final class AtoExploda extends AtoInumaki {
    // the five sprays of the burst (x aside, y up, z the way he spoke) and where each letter goes
    private static final float[][] JATOS = {{0, .1f, -1}, {.9f, .35f, -.3f}, {-.9f, .4f, -.2f}, {.1f, 1, -.1f}, {.2f, .2f, 1}}, SAEM = {{1.6f, .75f, -.55f}, {.15f, 2.1f, -.25f}, {-1.55f, 1.15f, -.5f}};
    private static final float[] LARGOS = {2.9f, 2.1f, 2.3f, 1.9f, 1.6f};

    private static final class Alvo {
        final int id;
        final float t, dura;
        float estourou = -1;
        final Vector3f c = new Vector3f();
        float alto = 1, largo = 1;
        final Palavra sai = new Palavra("爆ぜろ", InumakiPecas.ESTOURO, 0);

        Alvo(int id, float t, float dura) {
            this.id = id;
            this.t = t;
            this.dura = dura;
        }
    }

    private final Palavra pa = new Palavra("爆ぜろ", InumakiPecas.ESTOURO, 0);
    private final List<Alvo> alvos = new ArrayList<>();
    // where the letters go until somebody is said to be swelling
    private final Vector3f longe;

    AtoExploda(int dono, Vec3 pos, Vec3 dir, boolean mega, double agora) {
        super(InumakiNet.EXPLODA, dono, pos, dir, mega, InumakiPecas.ESTOURO, null, 96, agora);
        longe = rel(mega ? pos.add(dir.normalize().scale(6)) : pos.add(dir)).sub(0, 1.1f, 0);
        if (mega) {
            berra(55, 1, .03f);
        } else {
            on.fala(r, t, rel(pos), rumo.z(), (float) dir.length(), .12f, 1.45f, t, new Jeito(n(8), 55, .62f, .024f, .2f, .12f, .5f, 1, .05f, pal));
            Tinta.treme(pos, .06, 9);
        }
    }

    @Override
    float engasga() {
        return .9f;
    }

    @Override
    int gotas() {
        return 40;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            Alvo a = new Alvo((int) b, t, Math.max(.1f, c / 20));
            a.c.set(rel(pos));
            LivingEntity e = vivo(a.id);
            if (e != null) {
                a.alto = e.getBbHeight() / 1.8f;
                a.largo = e.getBbWidth() / .6f;
            }
            alvos.add(a);
        } else if (fase == 2) {
            for (Alvo a : alvos) {
                if (a.id == (int) b && a.estourou < 0) {
                    a.estourou = t;
                    a.c.set(rel(pos)).sub(0, .9f * a.alto, 0);
                    Vector3f m = new Vector3f(a.c).add(0, 1.1f * a.alto, 0);
                    for (int i = 0; i < 5; i++) {
                        on.uma(t, new Onda(m, GokuPecas.vira(JATOS[i][0], JATOS[i][1], JATOS[i][2], rx, rz), 1 + .3f * i, .5f * a.largo, LARGOS[i] * a.largo, t + .012f * i, 12, .5f + .05f * i).jeito(4 + i, 9 + i, .15f, .35f, 1 - .1f * i, pal));
                    }
                }
            }
        }
    }

    @Override
    float acaba() {
        float f = INI + 2;
        for (Alvo a : alvos) {
            f = Math.max(f, a.estourou < 0 ? a.t + a.dura + .6f : a.estourou + 1.5f);
        }
        return f;
    }

    // how full they are, 0 to 1
    private float cheio(Alvo a) {
        float s = a.estourou < 0 ? cl((t - a.t) / a.dura, 0, 1) : 0;
        return s * s * .7f + s * .3f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        float q = t - INI;
        rosto(q < 1.9f, 1.1f * su(q / .05f) * (1 - .75f * su((q - .75f) / .15f)) * (1 - su((q - 1.6f) / .2f)), exp(-Math.max(0, q - .5f) * 2));
        for (Alvo a : alvos) {
            LivingEntity e = vivo(a.id);
            if (e != null && a.estourou < 0) {
                a.c.set(onde(e));
            }
            Vector3f m = new Vector3f(a.c).add(0, 1.1f * a.alto, 0);
            float b = a.estourou < 0 ? -1 : t - a.estourou;
            if (b >= 0 && b < .28f) {
                dobra(m, 3.4f * a.largo, .9f * (1 - b / .28f), 2, eo(b / .28f, 2) * .9f);
            } else if (b < 0) {
                dobra(m, 1.3f * a.largo, .35f * cheio(a), 0, 0);
            }
        }
        Alvo a = alvos.isEmpty() ? null : alvos.get(0);
        if (mega && q < .3f) {
            berrando(q);
        } else if (a == null) {
            ilumina(rumo.em(0, 1.5, .8), .28f * (1 - su((q - .6f) / .4f)), 3);
        } else {
            float b = a.estourou < 0 ? -1 : t - a.estourou;
            ilumina(new Vector3f(a.c).add(-rx * .9f, 1.15f * a.alto, -rz * .9f), b >= 0 ? .7f * exp(-b * 6) : .12f + .34f * cheio(a), b >= 0 ? 3.6f : 2.8f);
        }
    }

    @Override
    void frente() {
        super.frente();
        for (Alvo a : alvos) {
            float b = a.estourou < 0 ? -1 : t - a.estourou, k = b < 0 ? 1.15f * su((t - a.t) / .12f) * (.35f + .65f * cheio(a)) : .5f * exp(-b * 5);
            LivingEntity e = k > .01f ? vivo(a.id) : null;
            Corpo c = e == null || e.isInvisible() || FxAnchor.firstPersonSelf(a.id) ? null : Corpo.de(e);
            if (c != null) {
                c.veias(this, t, k, pal);
                c.livra();
            }
        }
        on.l.desenha(this, t);
        float q = t - INI;
        if (q < .8f) {
            Vector3f anda = andou(), alvo = alvos.isEmpty() ? longe : alvos.get(0).c;
            float alto = alvos.isEmpty() ? 1 : alvos.get(0).alto, fica = olhos() ? 1.9f : 0, sobe = (olhos() ? .55f : 0) + (mega ? .5f : 0), g = mega ? 1.6f : 1;
            // they stand a moment in front of him and go into the body, one at a time
            pa.desenha(this, t, i -> {
                float k = eo(q / .16f, 3), u = cl((q - .20f - .09f * i) / .20f, 0, 1), w = u * u * (3 - 2 * u), arco = sin(w * Math.PI);
                if (u >= 1) {
                    return null;
                }
                Vector3f de = rumo.em(-(i - 1) * .66f * g * k, 2.16f + sobe + .07f * sin(i * 2.3) + .014f * sin(t * 57 + i * 2), .55f + fica + 1.1f * k).add(anda), para = GokuPecas.vira((i - 1) * -.10, (1.35 - .22 * i) * alto, -.30, rx, rz).add(alvo);
                return new Letra(de.lerp(para, w).add(0, .35f * arco, 0), InumakiPecas.quat(rumo.vai(.1f * (i - 1) + .5f * arco * (i - 1), .03f, -1), rumo.y()), .68f * g * (.35f + .65f * eo((q - .012f * i) / .1f, 3)) * (1 - .55f * w), 0, corta, .35f + exp(-q * 9) + .8f * w);
            });
        }
        for (Alvo a : alvos) {
            float b = a.estourou < 0 ? -1 : t - a.estourou, k = eo(b / .5f, 3);
            if (b < 0 || b > 1) {
                continue;
            }
            a.sai.desenha(this, t, i -> {
                float[] d = SAEM[i];
                return new Letra(GokuPecas.vira(d[0] * k * a.largo, (1.15f + d[1] * k) * a.alto, -.2f + d[2] * k, rx, rz).add(a.c), InumakiPecas.quat(GokuPecas.vira(-d[0] * .22f * k, -.12f + .1f * i, -1, rx, rz), GokuPecas.vira(d[0] * .22f * k, 1, 0, rx, rz)),
                        mx(.5f, 1.75f - .15f * i, k) * a.alto, su((b - .22f - .05f * i) / .55f), 1, .45f + 1.2f * exp(-b * 8));
            });
        }
    }

    @Override
    void livra() {
        super.livra();
        pa.livra();
        alvos.forEach(a -> a.sai.livra());
    }
}
