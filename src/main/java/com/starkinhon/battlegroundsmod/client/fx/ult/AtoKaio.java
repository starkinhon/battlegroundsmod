// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Kaioken x3, x10 and x20 (B): the aura and the outline are the game's; each level throws the dust out harder and lifts more of the
// ground, x10 and x20 go on throwing sparks. Once the burst of a level is over it stops touching the world and only its few
// pieces are left, so sixteen seconds of it weigh next to nothing.
final class AtoKaio extends AtoGoku {
    private static final float[] TAM = {1.15f, 1.35f, 1.6f};
    private static final float ESTOURO = 1.3f;

    private final UltGl.Sorte r = new UltGl.Sorte(91);
    private final Poeira poeira = new Poeira(8);
    private final Gotas gotas = new Gotas(GokuPecas.VERMELHO);
    private Lascas pedras;
    private Vec3 onde;
    private float subiu, apaga = -1;
    private double pulso;
    private int nivel;

    AtoKaio(int dono, Vec3 pos, int nivel, double agora) {
        super(GokuNet.KAIO, dono, pos, null, agora);
        vermelho();
        bloom = .27f;
        lote(poeira.l);
        lote(gotas.l);
        sobe(pos, nivel);
    }

    private void sobe(Vec3 pos, int qual) {
        nivel = Math.max(0, Math.min(2, qual - 1));
        subiu = t;
        pulso = 0;
        onde = pos;
        Vector3f p = chaoDele();
        if (p != null) {
            poeira.roda(r, t, n(16 + 10 * nivel), p, t + .02f, .05f, .8f, 5 + 3 * nivel, 1.2f, 1.1f + .2f * nivel, .28f + .1f * nivel);
        }
        pedras = new Lascas(91 + nivel, pos, n(new int[] {14, 30, 46}[nivel]), 2.5f + nivel, t, .7f, .4f, .8f + .6f * nivel, .06f, .08f + .07f * nivel);
        Tinta.treme(pos, .05 + .05 * nivel, 6);
    }

    // The ground he is on, or null in the air.
    private Vector3f chaoDele() {
        Vector3f p = pes();
        if (!temChao(p, 1.2f)) {
            return null;
        }
        p.y = chao(p.x, p.z, p.y, 1.3f);
        return p;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            apaga = apaga < 0 ? t : apaga;
        } else if (fase == 2 && apaga < 0) {
            sobe(pos, (int) valor);
        }
    }

    @Override
    float fim() {
        return apaga < 0 ? falou + 17 : apaga + 1;
    }

    @Override
    boolean quieto() {
        return t > subiu + ESTOURO;
    }

    @Override
    Vec3 centro() {
        return entidade() == null ? ancora : entidade().position();
    }

    @Override
    boolean blocos(Vec3 cam) {
        float s = t - subiu;
        if (s > ESTOURO) {
            return false;
        }
        // they fall back before the scene lets go of the world
        pedras.desenha(cam, t, Math.min(t, subiu + .85f), s < .85f ? -1 : s - .85f);
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float s = t - subiu;
        if (s < ESTOURO) {
            float tam = mx(nivel > 0 ? TAM[nivel - 1] : .3f, TAM[nivel], eo(s / .25f, 3)) * (1 + .38f * exp(-s * 5) * su(s / .06f));
            luz(pes().add(0, 1.1f, 0), .4f, 3.2f * tam, (.55f + .12f * nivel + .5f * exp(-s * 5)) * (.94f + .06f * sin(t * 21)) * (1 - su((s - .7f) / .55f)));
            v.set("uVento", .4f + 1.2f * exp(-s * 3));
            Vector3f p = chaoDele();
            if (p != null) {
                anel(rel(onde), s, 1.1f, 2.8f + 1.8f * nivel, .5f + .22f * nivel, 12);
            }
            onda(rel(onde).add(0, 1.2f, 0), 4 + 2 * nivel, s, .35f);
        }
        if (nivel == 0 || apaga >= 0 || dt <= 0) {
            return;
        }
        Vector3f p = pes();
        for (int i = agora(r, nivel > 1 ? 45 : 20); i > 0; i--) {
            double a = r.d() * 6.283, q = .5 + .5 * r.d();
            gotas.um(t, GokuPecas.v3(p.x + Math.cos(a) * q, p.y + .2 + 1.4 * r.d(), p.z + Math.sin(a) * q), GokuPecas.v3(Math.cos(a) * 1.2, 4 + 3.5 * r.d(), Math.sin(a) * 1.2), t, .4f + .4f * r.f(), .018f + .035f * r.f() * r.f(), -2);
        }
        Vector3f c = chaoDele();
        if (c == null) {
            return;
        }
        for (int i = agora(r, nivel > 1 ? 16 : 8); i > 0; i--) {
            double a = r.d() * 6.283, q = 1 + .4 * r.d();
            poeira.um(t, GokuPecas.v3(c.x + Math.cos(a) * q, c.y + .08, c.z + Math.sin(a) * q), GokuPecas.v3(Math.cos(a) * 3, .8 * r.d(), Math.sin(a) * 3), t, .8f + .4f * r.f(), nivel > 1 ? .2f + .16f * r.f() : .16f, c.y + .05f);
        }
        // x20 beats: a ring of dust goes out each time
        if (nivel > 1 && s > 1.1f && (pulso += dt / .668) >= 1) {
            pulso -= 1;
            poeira.roda(r, t, n(12), c, t, .03f, .7f, 7, .5f, .7f, .26f);
        }
    }

    @Override
    void malhas() {
        solidas = !quieto() && !gotas.l.vazio();
        soltos(gotas.l);
    }

    @Override
    void frente() {
        soltos(poeira.l);
    }
}
