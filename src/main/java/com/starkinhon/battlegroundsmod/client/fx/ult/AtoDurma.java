// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Letra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Ondas;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Sleep (C): the same voice, whispered: wide slow waves the colour of milk. The letters melt; one of them settles on a head and runs down
// as a thin veil that breathes with the body.
final class AtoDurma extends AtoInumaki {
    private static final int[] GOMOS = {6, 5, 8, 4, 7};

    private static final class Sono {
        final int id;
        final float t;
        float acorda;
        final Vector3f c = new Vector3f();
        float alto = 1, largo = 1;
        int caiu;
        final Palavra letra = new Palavra("眠", InumakiPecas.SONO, 1);
        final Ondas veu = new Ondas();

        Sono(int id, float t, float dura) {
            this.id = id;
            this.t = t;
            acorda = t + dura;
        }
    }

    private final List<Sono> sonos = new ArrayList<>();

    AtoDurma(int dono, Vec3 pos, Vec3 dir, boolean mega, double agora) {
        super(InumakiNet.DURMA, dono, pos, dir, mega, InumakiPecas.SONO, new Palavra("眠れ", InumakiPecas.SONO, 1), 63, agora);
        if (mega) {
            berra(24, 1.7f, .06f);
        } else {
            on.fala(r, t, rel(pos), rumo.z(), (float) dir.length(), .14f, 1.45f, t, new Jeito(n(6), 22, 1.15f, .06f, .30f, .06f, .7f, .85f, .05f, pal));
        }
    }

    // They were hit: awake.
    @Override
    boolean recebe(int kind, int id, float valor) {
        if (kind == SubNet.SLEEP && valor <= 0) {
            for (Sono s : sonos) {
                if (s.id == id) {
                    s.acorda = Math.min(s.acorda, t);
                    return true;
                }
            }
            return false;
        }
        return super.recebe(kind, id, valor);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            Sono s = new Sono((int) b, t, c / 20);
            s.c.set(rel(pos));
            LivingEntity e = vivo(s.id);
            if (e != null) {
                s.alto = e.getBbHeight() / 1.8f;
                s.largo = e.getBbWidth() / .6f;
            }
            sonos.add(s);
            lote(s.veu.l);
        }
    }

    @Override
    float acaba() {
        float f = INI + 1.9f;
        for (Sono s : sonos) {
            f = Math.max(f, s.acorda + 1);
        }
        return f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        float q = t - INI;
        rosto(q < .9f, .55f * su(q / .1f) * (1 - su((q - .5f) / .2f)), .7f * su(q / .12f) * exp(-Math.max(0, q - .4f) * 2.5f));
        for (Sono s : sonos) {
            LivingEntity e = vivo(s.id);
            if (e != null) {
                s.c.set(onde(e));
            } else {
                s.acorda = Math.min(s.acorda, t);
            }
            s.veu.segue(new Vector3f(s.c).add(0, 1.8f * (s.alto - 1), 0));
            // the veil: ring after ring slides down off the head
            for (int i = s.caiu; t >= s.t + .02f + .36f * i && s.t + .36f * i < s.acorda - .4f; i = ++s.caiu) {
                int k = i % 5;
                Onda w = new Onda(new Vector3f(0, 2.45f, 0), new Vector3f(.05f * sin(i * 2.4), -1, .05f * (float) Math.cos(i * 3.1)), (.75f + .12f * k) * s.alto, .34f * s.largo, (.74f + .07f * (i % 3)) * s.largo, t, .85f, .85f + .08f * k);
                w.jeito(GOMOS[k], 5 + k, .05f, -1.15f - .1f * k, .62f - .07f * k, pal);
                w.sem = r.f();
                s.veu.uma(t, w);
            }
        }
        Sono s = sonos.isEmpty() ? null : sonos.get(0);
        float b = s == null ? -1 : t - s.t, k = s == null ? 0 : su(b / .4f) * (1 - su((t - s.acorda) / .35f));
        if (mega && q < .9f) {
            berrando(q);
        } else if (s != null) {
            ilumina(new Vector3f(s.c).add(-rx * .7f, 1.9f * s.alto, -rz * .7f), .15f * k, 2.6f);
        } else {
            ilumina(rumo.em(0, 1.5, .8), .16f * (1 - su((q - .9f) / .4f)), 3);
        }
        if (k > .1f) {
            dobra(new Vector3f(s.c).add(0, 1.75f * s.alto, 0), .85f * s.largo, .22f * k * (.7f + .3f * sin(3.4 * b)), 0, 0);
        }
    }

    @Override
    void frente() {
        super.frente();
        on.l.desenha(this, t);
        for (Sono s : sonos) {
            float b = t - s.t, k = su((b + .05f) / .5f);
            s.veu.l.desenha(this, t);
            if (b < 1.5f) {
                Vector3f olha = GokuPecas.vira(.12 * Math.sin(t * 2), .1, -1, rx, rz), p = new Vector3f(s.c).add(-rx * .05f, mx(2.75f, 2.28f, k) + 1.8f * (s.alto - 1), -rz * .05f);
                s.letra.desenha(this, t, i -> new Letra(p, InumakiPecas.quat(olha, CIMA), .52f * s.largo * su((b + .05f) / .15f), su((b - .35f) / 1), 1, .35f));
            }
        }
        paira(t - INI, mega ? 1.15f : .70f, mega ? 2.75f : 2.12f, mega ? .9f : .75f, 0);
    }

    @Override
    void livra() {
        super.livra();
        sonos.forEach(s -> s.letra.livra());
    }
}
