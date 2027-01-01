// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.Random;

import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

// "O irmao": the sky over the crater blinks. It opens for a breath, the rain of another place falls through, and it shuts as if nothing had
// happened; the floor is still wet.
final class CenaSinal extends Cena {
    private static final double RASGA = 2, ABRE = 2.5, FECHA = 5.6, ROSTO = 6.2, PINGO = 7.4;
    private static final float[] TOM = {.74f, .80f, 1.3f};
    private static final double[][] TURMA = {{.5, 9.5}, {2.3, 10.4}, {-1.5, 10.2}, {.9, 11.8}};
    private final double[][] gotas = new double[170][];

    CenaSinal(Palco p, ClientLevel level, double fim) {
        super("irmao", p, level, fim);
        Random q = new Random(8);
        for (int i = 0; i < gotas.length; i++) {
            double a = r(q) * 6.283, raio = 12 * Math.sqrt(r(q));
            gotas[i] = new double[] {.5 + Math.cos(a) * raio, 1 + Math.sin(a) * raio, r(q), .8 + r(q) * .6};
        }
    }

    @Override
    double racha() {
        return RASGA;
    }

    @Override
    Vec3 furo() {
        return em(.5, 88, -52);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    // A blink: it opens at once and shuts harder.
    @Override
    double aberto(double t) {
        return fase() == Fase.CENA ? .8 * su((t - ABRE) / .5) * (1 - su((t - FECHA + .3) / .3)) : 0;
    }

    @Override
    double escuro(double t) {
        return fase() == Fase.CENA ? .6 * su((t - RASGA - .2) / .6) * (1 - su((t - FECHA) / .7)) : 0;
    }

    @Override
    double tremor(double t) {
        return .002 + (t > RASGA ? .035 * Math.exp(-(t - RASGA) * 3) : 0) + (t > FECHA ? .05 * Math.exp(-(t - FECHA) * 5) : 0);
    }

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        Vec3 alvo = t < RASGA + .2 ? pe(.5, 0).add(0, .6, 0) : t > PINGO + .5 && i == 0 ? at.add(.1, .5, -1) : em(.5, 60, -46);
        return olhando(NkPose.mescla(PE, ESC, .35 * su((t - RASGA) / .15) * (1 - su((t - RASGA - .9) / .6))), at, alvo, rumo(at, em(.5, 0, -20)));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
    }

    @Override
    Plano plano(double t) {
        Vec3 e = eu();
        if (t < ROSTO) {
            return entre(e.add(1.9, .8, 4.6), e.add(1.5, .5, 3.9), e.add(0, 1.1, -5), e.add(0, 9, -11), lento((t - RASGA + .2) / 1.3), 62, 74);
        }
        return entre(e.add(1.6, .95, -1.9), e.add(1.3, 1.2, -1.5), e.add(0, 1.35, 0), e.add(0, 1.5, 0), lento((t - ROSTO) / 4.5), 48, 40);
    }

    @Override
    void efeitos(double t) {
        // it falls while it is open, and what was on its way still comes down after
        double chao = p.o.getY() - 4, alto = em(0, 88, 0).y, k = su((t - ABRE) / .3) * (1 - su((t - FECHA - .1) / .7));
        if (k > .01) {
            chuva(cam, t, k, em(.5, 0, 0).x, em(.5, 0, -6).z, 19, alto, chao, 700, Math.max(chao, alto - (t - ABRE) * 130));
        }
        for (double[] g : gotas) {
            double u = (t * g[3] * 1.6 + g[2]) % 1;
            if (t > ABRE + .7 && t < FECHA + .5 && u < .35) {
                double b = .16 * k * (1 - u / .35);
                brilho(pe(g[0], g[1]).add(0, .05, 0), .10 + u * .5, cam, .6 * b, .72 * b, b, 1.2);
            }
        }
        // one last drop, on the face
        if (t > PINGO && t < PINGO + .32) {
            brilho(eu().add(0, 1.85 + 5 * (1 - (t - PINGO) / .32), -.3), .06, cam, .5, .6, .8, 1.2);
        }
    }

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .5, RASGA + .6}, {"incursao_j_racha", RASGA, .9, 0}, {"incursao_j_chuva", ABRE + .2, .7, FECHA + .6}, {"incursao_j_trovao", ABRE + .3, .5, 0},
            {"incursao_j_buraco", ABRE, .5, FECHA}, {"incursao_j_pousa", FECHA, .8, 0}, {"incursao_n_vento", FECHA + .6, .4, 11}};
    private static final double[][] FALAS = {{ROSTO + .5, 10.4}};

    @Override
    Object[][] sons() {
        return SONS;
    }

    @Override
    double[][] falas() {
        return FALAS;
    }

    @Override
    int corFala(int i) {
        return 0xC9D6F2;
    }
}
