// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Cobra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Stop (Z): the order reaches somebody and becomes a written snake that winds round the body and tightens; its two ends are the snake
// eyes he has at his mouth.
final class AtoPare extends AtoInumaki {
    private static final float[] VOLTAS = {2.6f, 2.1f, 3}, GIRO = {.4f, 2, 4.1f};

    // somebody held: since when, until when, when it was last tightened
    private static final class Preso {
        final int id, i;
        final float t;
        float solta, aperto;
        final Cobra co;
        final Vector3f c = new Vector3f();
        float alto = 1, largo = 1;

        Preso(int id, int i, float t, float dura, Cobra co) {
            this.id = id;
            this.i = i;
            this.t = aperto = t;
            solta = t + dura;
            this.co = co;
        }
    }

    private final List<Preso> presos = new ArrayList<>();

    AtoPare(int dono, Vec3 pos, Vec3 dir, boolean mega, double agora) {
        super(InumakiNet.PARE, dono, pos, dir, mega, InumakiPecas.ORDEM, new Palavra("止まれ", InumakiPecas.ORDEM, 0), 41, agora);
        if (mega) {
            berra(66, .85f, .03f);
        } else {
            on.fala(r, t, rel(pos), rumo.z(), (float) dir.length(), .10f, 1.25f, t, new Jeito(n(8), 70, .62f, .022f, .22f, .10f, .5f, 1, .05f, pal));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 3) {
            // said again, lower: he is still at it
            dita = t;
            aponta(rel(pos), dir);
            on.fala(r, t, rel(pos), rumo.z(), (float) dir.length(), .10f, 1.1f, t, new Jeito(n(4), 70, .5f, .03f, .3f, .09f, .5f, .6f, .05f, pal));
            return;
        }
        for (Preso p : presos) {
            if (p.id == (int) b) {
                p.solta = Math.max(p.solta, t + c / 20);
                p.aperto = t;
                return;
            }
        }
        if (fase != 1) {
            return;
        }
        int i = presos.size();
        Preso p = new Preso((int) b, i, t, c / 20, new Cobra("止まれ", pal, mega ? VOLTAS[i % 3] : 2.6f, mega ? .32f : .34f, 1.75f));
        p.c.set(rel(pos));
        LivingEntity e = vivo(p.id);
        if (e != null) {
            p.alto = e.getBbHeight() / 1.8f;
            p.largo = e.getBbWidth() / .6f;
        }
        presos.add(p);
        Vector3f d = new Vector3f(rx, 0, rz);
        on.uma(t, new Onda(new Vector3f(p.c).add(0, 1.1f * p.alto, 0).sub(new Vector3f(d).mul(.1f)), d, .7f, .5f * p.largo, 1.9f * p.largo, t, 9, .42f).jeito(mega ? 5 + i % 4 : 6, 11, .10f, .1f, .8f, pal));
    }

    @Override
    float acaba() {
        float f = dita + 1.6f;
        for (Preso p : presos) {
            f = Math.max(f, p.solta + .8f);
        }
        return f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        float q = t - INI, u = t - dita;
        rosto(u < .75f, su(u / .05f) * (1 - su((u - .4f) / .15f)), su(u / .06f) * exp(-Math.max(0, u - .3f) * 3));
        for (Preso p : presos) {
            LivingEntity e = vivo(p.id);
            if (e != null) {
                p.c.set(onde(e));
            } else if (p.solta > t) {
                p.solta = t;
            }
        }
        Preso p = presos.isEmpty() ? null : presos.get(0);
        if (mega && q < .9f) {
            berrando(q);
        } else if (p != null) {
            float b = t - p.aperto;
            ilumina(new Vector3f(p.c).add(-rx * .9f, 1.2f * p.alto, -rz * .9f), .34f * exp(-b * 4) + .10f * (1 - su((t - p.solta) / .3f)), 3.2f);
        } else {
            ilumina(rumo.em(0, 1.5, .8), .28f * (1 - su((q - .8f) / .4f)), 3);
        }
        if (!mega && q < .25f) {
            float k = cl(q / .12f, 0, 1);
            dobra(rumo.em(0, 1.45, mx(.6f, Math.max(2, p == null ? 6 : p.c.distance(rumo.o())), k)), mx(.5f, 1.7f, k), .7f * (1 - q / .25f), 2, .75f);
        }
        for (Preso x : presos) {
            float b = t - x.t;
            if (b < .3f) {
                dobra(new Vector3f(x.c).add(0, 1.1f * x.alto, 0), 1.9f * x.largo, .55f * (1 - b / .3f), 2, eo(b / .3f, 2) * .9f);
            }
        }
    }

    @Override
    void frente() {
        super.frente();
        on.l.desenha(this, t);
        for (Preso p : presos) {
            float b = t - p.t, g = mega ? GIRO[p.i % 3] : -2.2f;
            p.co.desenha(this, t, p.c, mx(1.35f, mega ? .58f : .56f, eo(b / .22f, 3)) * p.largo, p.alto, eo(b / .20f, 2), g + (mega && p.i % 2 == 1 ? -1 : 1) * (5.5f * eo(b / .3f, 3) + .12f * b), su((t - p.solta) / .35f),
                    exp(-(t - p.aperto) * 7), su((t - p.solta) / .4f) * .5f);
        }
        paira(t - INI, mega ? 1.15f : .66f, mega ? 2.75f : 2.12f, dita - INI + (mega ? .8f : .62f), 0);
    }

    @Override
    void livra() {
        super.livra();
        presos.forEach(p -> p.co.livra());
    }
}
