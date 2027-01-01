// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;
import com.starkinhon.battlegroundsmod.universe.incursao.UltimaEstacao;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// "A última estação": Gojo waits with the players by the stopped train. Over the crossing the sky cracks and somebody falls out of it.
// Shigaraki walks in from the dark end of the platform and lays his hand on the last car: it all turns to dust, car by car, until Gojo
// lifts a hand and it stops there.
final class CenaEstacao extends Cena {
    private static final double CEU = 3.8, OLHA = 7.3, CHEGA = 9.9, MAO = 12.8, PO = 15, GOJO = 19.4, SAI = 22.6, PRONTO = 26.4, TITULO = 29;
    private static final float[] TOM = {1.05f, .55f, .62f}, ESC = {.10f, .10f, .11f}, CLA = {.42f, .41f, .42f};
    private static final double[][] TURMA = {{-31.5, -4}, {-30, -2.4}, {-29.6, -4.6}, {-28.4, -3.2}};
    private final List<double[]> teto = new ArrayList<>(), muro = new ArrayList<>();

    CenaEstacao(Palco p, ClientLevel level, double fim) {
        super("estacao", p, level, fim);
        Random q = new Random(8);
        // what shakes loose from the ceiling when he lands over there
        for (int i = 0; i < 70; i++) {
            Vec3 at = em(-46 + r(q) * 24, 4.8, -6 + r(q) * 10);
            teto.add(new double[] {at.x, at.y, at.z, .25 + r(q) * .5, (r(q) - .5) * .6, -2.6 - r(q) * 2, (r(q) - .5) * .6, OLHA - .1 + r(q) * .5, 1.2 + r(q) * .8, r(q), .8, 0});
        }
        // the dust that the Infinity holds: where in the wall, and its own turn
        for (int i = 0; i < 120; i++) {
            muro.add(new double[] {-r(q) * r(q) * 16, -1.6 + r(q) * 6.4, -15 + r(q) * 21, 1.6 + r(q) * 1.9, r(q) * 6.28, 2.2 + r(q) * 2.4, r(q)});
        }
    }

    @Override
    double racha() {
        return CEU + .5;
    }

    @Override
    Vec3 furo() {
        return em(.5, 126, -46);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    private static boolean rua(double t) {
        return t >= CEU && t < OLHA;
    }

    // All of it is under the street: the sky only counts while it is seen.
    @Override
    double escuro(double t) {
        return rua(t) ? .8 * su((t - racha() - .3) / 1.6) : 0;
    }

    @Override
    double aberto(double t) {
        return fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.CENA ? rua(t) ? lento((t - racha() - .3) / 1.6) : 0 : 1;
    }

    @Override
    double clarao(double t) {
        return 0;
    }

    @Override
    double tremor(double t) {
        return .002 + (t > OLHA ? .07 * Math.exp(-(t - OLHA) * 2.6) : 0) + .035 * su((t - UltimaEstacao.TOQUE) / .6) * (1 - su((t - 18.2) / .5));
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 gojo(double t) {
        return pe(mx(-35.4, UltimaEstacao.FRENTE[0] + 3, lento((t - 16.4) / 1.5)), mx(-1.6, -3.6, lento((t - 16.4) / 1.5)));
    }

    private Vec3 shiga(double t) {
        double u = cl((t - CHEGA) / 2.5);
        return t < GOJO ? pe(mx(-71, -64.3, u), mx(-4.2, -5.6, u)) : pe(mx(-48, -42.4, cl((t - SAI + .3) / 3)), -3.9);
    }

    private Vec3 foco(double t) {
        Vec3 fundo = pe(-62, -5).add(0, .2, 0);
        return t < CEU ? gojo(t) : t < 8.6 ? em(-40, 5, -3) : t < GOJO ? fundo : shiga(t);
    }

    private double vira(Vec3 at, double t) {
        double b0 = rumo(at, foco(t - .5)), b1 = rumo(at, foco(t)), q = 0;
        for (double v : new double[] {CEU, 8.6, GOJO}) {
            q = t >= v ? v : q;
        }
        return b0 + dg(b1, b0) * lento((t - q) / .5);
    }

    private Corpo mirando(NkPose pose, Vec3 at, Vec3 alvo, double corpo) {
        double yaw = rumo(at, alvo), d = Math.hypot(alvo.x - at.x, alvo.z - at.z);
        return corpo(pose, at.x, at.y, at.z, corpo, 0, Mth.clamp(dg(yaw, corpo), -1.1, 1.1), Mth.clamp(-Math.atan2(alvo.y - at.y, d) * .6, -.42, .4));
    }

    private Corpo jogador(double t, int i) {
        double[] l = TURMA[i % TURMA.length];
        Vec3 at = pe(l[0], l[1]);
        return mirando(NkPose.mescla(PE, LUTA, su((t - 15.6 - i * .1) / .5)), at, foco(t), vira(at, t));
    }

    private Corpo gojoC(double t) {
        Vec3 at = gojo(t);
        double k = (t - 16.4) / 1.5;
        NkPose q = k > 0 && k < 1 ? anda(k * 1.5, 3) : CALMO;
        q = NkPose.mescla(q, SEGURA, su((t - 17.6) / .45));
        Vec3 alvo = t < CEU ? pe(TURMA[0][0], TURMA[0][1]) : t < 9.4 ? em(-40, 5.4, -3) : pe(-62, -4.5);
        double corpo = t < CEU ? rumo(at, alvo) : rumo(at, pe(-62, -4.5));
        return mirando(q, at, alvo, corpo);
    }

    private Corpo shigaC(double t) {
        if (rua(t)) {
            Vec3 f = furo(), at = f.add(0, -2 - 92 * Math.pow(cl((t - 5.6) / 1.7), 1.6), 0);
            return corpo(VOO, at.x, at.y, at.z, 0, .5, 0, .3);
        }
        Vec3 at = shiga(t);
        if (t < GOJO) {
            double u = (t - CHEGA) / 2.5, k = su((t - MAO) / .6);
            NkPose q = NkPose.mescla(u < 1 ? anda(t * .85, 3) : PE, TOCA, k);
            Vec3 alvo = k > 0 ? em(-62.6, 1.3, -6.4) : em(-58, .3, -6);
            return mirando(q, at, alvo, ang(rumo(at, em(-58, 0, -6)), rumo(at, em(-62.6, 0, -6.6)), k));
        }
        double u = (t - SAI + .3) / 3;
        NkPose q = NkPose.mescla(u < 1 ? anda(t * .85, 3) : IMPERA, LUTA, su((t - TITULO) / .5));
        return mirando(q, at, gojo(t), rumo(at, gojo(t)));
    }

    // The station was emptied before: the city draws its crowd by itself (client/fx/cidade, from its own pull request), so each one is told
    // to be away for a while.
    private static java.lang.reflect.Field fora, relogio;
    private static boolean semCidade;

    private static void esvazia() {
        if (semCidade) {
            return;
        }
        try {
            if (fora == null) {
                Class<?> c = Class.forName("com.starkinhon.battlegroundsmod.client.fx.cidade.CityClient");
                fora = c.getDeclaredField("missing");
                relogio = c.getDeclaredField("clock");
                fora.setAccessible(true);
                relogio.setAccessible(true);
            }
            long[] m = (long[]) fora.get(null);
            if (m != null) {
                java.util.Arrays.fill(m, relogio.getLong(null) + 60);
            }
        } catch (ReflectiveOperationException e) {
            semCidade = true;
        }
    }

    @Override
    void corpos(double t) {
        esvazia();
        if (!rua(t)) {
            turma(i -> jogador(t, i));
            desenha(boneco("gojo", ModEntities.GOJO), gojoC(t));
        }
        if (rua(t) ? t > 5.6 : t > CHEGA - .2) {
            desenha(boneco("shigaraki", ModEntities.SHIGARAKI), shigaC(t));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 g = gojo(t), s = shiga(t);
        if (t < CEU) {
            return entre(em(-22.6, 1.3, -2.6), em(-25.4, 1.6, -2.3), em(-36, 1.3, -3.6), em(-36, 1.5, -3), lento(t / 3.8), 58, 50);
        }
        if (t < OLHA) {
            return entre(em(.5, 18.2, 7), em(.5, 18.4, 5.6), em(.5, 46, -19), em(.5, 60, -21), lento((t - CEU) / 3.4), 74, 66);
        }
        if (t < CHEGA) {
            return entre(g.add(-2.6, 1.3, -1.7), g.add(-2.1, 1.45, -1.4), g.add(0, 1.55, 0), g.add(0, 1.68, 0), lento((t - OLHA) / 2.6), 46, 42);
        }
        if (t < MAO) {
            return entre(em(-58.4, .8, -3.2), em(-59.6, 1.1, -3.2), em(-69, 1.4, -5), em(-65, 1.35, -5.4), lento((t - CHEGA) / 2.9), 50, 46);
        }
        if (t < PO) {
            return entre(em(-61.2, 1.9, -3.9), em(-61.6, 1.7, -4.4), em(-63.8, 1.35, -6.1), em(-63.4, 1.35, -6.3), lento((t - MAO) / 2.2), 46, 40);
        }
        if (t < GOJO) {
            return t < 17.4 ? entre(em(-50, 2.3, -2.4), em(-42, 2.3, -2.6), em(-60, 1.3, -8), em(-53, 1.3, -8), lento((t - PO) / 2.6), 66, 62)
                    : entre(em(-28, 2.4, -1.9), em(-30.4, 2.2, -1.8), em(-40, 1.4, -5), em(-39, 1.5, -5), lento((t - 17.4) / 2.2), 58, 52);
        }
        if (t < SAI) {
            return entre(g.add(-2.5, 1.35, 1.9), g.add(-1.9, 1.5, 1.55), g.add(0, 1.45, -.25), g.add(0, 1.58, -.2), lento((t - GOJO) / 3.2), 48, 42);
        }
        if (t < PRONTO) {
            return entre(s.add(3.3, .7, .7), s.add(2.5, 1, .5), s.add(0, 1.3, 0), s.add(0, 1.55, 0), lento((t - SAI) / 3.6), 46, 42);
        }
        if (t < TITULO) {
            Vec3 j = pe(TURMA[0][0], TURMA[0][1]);
            return entre(j.add(-3.6, .8, 1.5), j.add(-3, 1.1, 1.2), j.add(.6, 1.3, .2), j.add(.6, 1.4, .2), lento((t - PRONTO) / 2.6), 52, 48);
        }
        return entre(em(-25.6, 2.1, -2.2), em(-19.4, 3.4, -3), em(-40, 1.3, -4), em(-42, 1.2, -6), lento((t - TITULO) / 4.6), 60, 68);
    }

    // ---------------------------------------------------------------- dust and the Infinity

    // The wall of dust, held at x = f: it churns and does not come.
    private void muro(double f, double t, double k) {
        if (k <= .01) {
            return;
        }
        List<double[]> vivas = new ArrayList<>();
        for (double[] m : muro) {
            double idade = (t / m[5] + m[6]) % 1, gira = m[4] + t * .5;
            Vec3 at = em(f + m[0] + .5 * Math.sin(gira), m[1] + .4 * Math.cos(gira), m[2]);
            if (t > GOJO && t < PRONTO + .4 && fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.CENA && at.x > shiga(t).x - 3.4 && at.distanceTo(shiga(t)) < 7.5) {
                continue;
            }
            vivas.add(new double[] {at.x, at.y, at.z, m[3] * k, 0, .15, 0, t - idade * m[5], m[5], m[6], 1, 0});
        }
        poeira(vivas, cam, t, .25, ESC, CLA);
        // where it is stopped: the blue that leaks around his hand
        boolean cena = fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.CENA;
        k *= cena ? su((t - 17.7) / .4) : 1;
        double perto = cena && t > GOJO && t < SAI ? .5 : 1, p = .8 + .2 * Math.sin(t * 5);
        brilho(em(f + 1.7, 1.45, -3.6), .9 * perto, cam, .10 * k * p, .30 * k * p, .62 * k * p, 2.2);
        brilho(em(f + 1.9, 1.45, -3.6), .22 * perto, cam, .5 * k, .8 * k, k, 1.4);
    }

    @Override
    void efeitos(double t) {
        poeira(teto, cam, t, .2, ESC, CLA);
        double chega = cl((t - UltimaEstacao.TOQUE) / 4.4);
        if (t > UltimaEstacao.TOQUE) {
            muro(mx(UltimaEstacao.RABO + 1, UltimaEstacao.FRENTE[0], chega) - 13 * (1 - su((t - 17.5) / .6)), t, su((t - PO + .1) / .8));
        }
        double w = t - 18;
        if (w > 0 && w < 1.2) {
            onda(em(UltimaEstacao.FRENTE[0] + 2, 1.45, -3.6), 1 + 13 * (1 - Math.exp(-w * 3)), cam, .8 * Math.exp(-w * 3.4));
        }
    }

    @Override
    void naLuta(double f) {
        esvazia();
        double t = (level.getGameTime() + partial) / 20.0 % 1000;
        for (Estilhaco e : estilhacos) {
            double q = (level.getGameTime() - e.quando() + partial) / 20;
            Random r = new Random(e.quando());
            List<double[]> vivas = new ArrayList<>();
            for (int i = 0; i < 60; i++) {
                vivas.add(new double[] {e.onde().x + (r(r) - .5) * .7, e.onde().y + r(r) * 1.8, e.onde().z + (r(r) - .5) * .7, .3 + r(r) * .5, (r(r) - .5) * 2.4, r(r) * 1.4, (r(r) - .5) * 2.4, r(r) * .7,
                        1.6 + r(r) * 1.4, r(r), 1.2, 0});
            }
            poeira(vivas, cam, q, .3, ESC, CLA);
        }
        if (fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.LUTA) {
            // (where Gojo stands is where it stands)
            muro(st.parte() < 2 && lutador(0) != null ? lutador(0).getPosition(partial).x - p.o.getX() - 3 : UltimaEstacao.FRENTE[2], t, 1);
        }
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .35, CEU}, {"incursao_j_racha", CEU + .5, .9, OLHA}, {"incursao_j_buraco", CEU + 1, .6, OLHA}, {"incursao_j_desce", 5.6, .6, OLHA},
            {"incursao_j_pousa", OLHA, 1.1, 0}, {"gaara_cai_corre", OLHA + .1, .35, 9.4}, {"shigaraki_c_plantar", 13.5, 1, 0}, {"shigaraki_decay_bloco", 13.9, 1, 0}, {"shigaraki_x_onda", 15, .8, 0},
            {"shigaraki_decay_bloco", 15.8, .9, 0}, {"shigaraki_decay_bloco", 17, .8, 0}, {"gojo_azul_para", 18, 1, 0}, {"gojo_vazio_sinal", 18.1, .6, 0}, {"gaara_cai_corre", 18.6, .3, 33.4},
            {"shigaraki_z_pega", SAI + 1.2, .5, 0}, {"gojo_azul_carga", TITULO + .2, .5, 33.5}};
    private static final double[][] FALAS = {{.7, CEU - .1}, {OLHA + .9, CHEGA - .1}, {CHEGA + .4, MAO}, {18.3, GOJO + 2.1}, {SAI + .5, PRONTO - .2}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0x9FDCFF, 0x9FDCFF, 0xE8B4B4, 0x9FDCFF, 0xE8B4B4, 0xE8B4B4};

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
        return CORES[i];
    }
}
