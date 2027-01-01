// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.OrgulhoDoPrincipe;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// "O orgulho do príncipe": Dabura welcomes them in front of the ship, Vegeta hangs by four chains on the wall and wants no help. The sky
// opens and Makima comes down as if by stairs. Dabura marks her; the mark goes out like a match, and he kneels. Then she calls the prince.
final class CenaPrincipe extends Cena {
    private static final double DAB = 4.2, PRESO = 7.7, CEU = 11.3, MARCA = 15.4, BATE = 17.3, ELA = 18.6, JOELHO = 22.4, PUXA = 25, SOLTA = 27.3, CHEGA = 30.4, TITULO = 31.4;
    private static final float[] TOM = {1.5f, .46f, .40f}, PO_E = {.42f, .26f, .18f}, PO_C = {.86f, .60f, .42f};
    private static final double[][] TURMA = {{.5, 9}, {2.6, 10.2}, {-1.8, 10.4}, {4.4, 11.6}};
    private final List<double[]> po = new ArrayList<>();

    CenaPrincipe(Palco p, ClientLevel level, double fim) {
        super("principe", p, level, fim);
        Random q = new Random(11);
        junta(q, dabura(0), JOELHO + .35, 26, 2.2);
        junta(q, parede(), SOLTA + .1, 14, 1.9);
        junta(q, pe(-3, 0), CHEGA + .55, 40, 3.4);
    }

    private void junta(Random q, Vec3 at, double quando, int n, double v) {
        for (int i = 0; i < n; i++) {
            double a = r(q) * 6.283, f = v * (.5 + r(q));
            po.add(new double[] {at.x + Math.cos(a) * .4, at.y + .1 + r(q) * .3, at.z + Math.sin(a) * .4, .3 + r(q) * .5, Math.cos(a) * f, .5 + r(q) * .8, Math.sin(a) * f, quando, .9 + r(q) * .9, r(q), 2.2, 0});
        }
    }

    @Override
    double racha() {
        return CEU + .3;
    }

    @Override
    Vec3 furo() {
        return em(12, 100, -96);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    @Override
    double aberto(double t) {
        return fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.CENA ? lento((t - racha() - .2) / 1.7) : super.aberto(t);
    }

    @Override
    double tremor(double t) {
        return .002 + (t > JOELHO + .3 ? .05 * Math.exp(-(t - JOELHO - .3) * 5) : 0) + (t > SOLTA ? .06 * Math.exp(-(t - SOLTA) * 4) : 0) + (t > CHEGA + .5 ? .08 * Math.exp(-(t - CHEGA - .5) * 4) : 0)
                + .02 * su((t - racha()) / .3) * (1 - su((t - racha() - 1.6) / .6));
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 dabura(double t) {
        return pe(-1, -9);
    }

    private Vec3 parede() {
        return pe(-33.5, .5);
    }

    private Vec3 makima(double t) {
        Vec3 ate = pe(7, -9);
        double u = cl((t - CEU - 1.5) / 3.4);
        return ate.add(1.5 * (1 - u), 17 * (1 - lento(u)), -9 * (1 - lento(u)));
    }

    private Vec3 vegeta(double t) {
        Vec3 w = parede().add(0, 1.1, 0);
        if (t < SOLTA) {
            return w;
        }
        double k = cl((t - SOLTA) / .35);
        if (t < CHEGA) {
            return w.add(.7 * k, -1.1 * k * k, 0);
        }
        // one leap to between her and them
        double u = cl((t - CHEGA) / .55);
        return w.add(.7, -1.1, 0).lerp(pe(-3, 0), u).add(0, 4.5 * Math.sin(Math.PI * u), 0);
    }

    private Vec3 foco(double t) {
        return t < PRESO ? dabura(t) : t < CEU ? parede().add(0, 1, 0) : t < 14.9 ? makima(t) : t < BATE ? dabura(t) : t < JOELHO ? makima(t) : t < PUXA ? dabura(t) : t < CHEGA ? parede() : vegeta(t);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        return olhando(NkPose.mescla(PE, LUTA, su((t - CHEGA + .3 - i * .08) / .4)), at, foco(t), vira(at, t, this::foco, PRESO, CEU, 14.9, BATE, JOELHO, PUXA, CHEGA));
    }

    private Corpo daburaC(double t) {
        Vec3 at = dabura(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < CEU ? eu() : makima(q);
        NkPose q = NkPose.mescla(CRUZA, APONTA, su((t - MARCA - .4) / .4) * (1 - su((t - BATE - .5) / .5)));
        q = NkPose.mescla(q, PE, su((t - BATE - .5) / .5));
        q = NkPose.mescla(q, ESC, su((t - JOELHO) / .35));
        return olhando(q, at, t > JOELHO + .3 ? at.add(makima(t).subtract(at).normalize()).add(0, -1, 0) : f.apply(t), vira(at, t, f, CEU));
    }

    private Corpo makimaC(double t) {
        Vec3 at = makima(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < PUXA - .2 ? dabura(q) : q < CHEGA + .8 ? vegeta(q) : eu();
        NkPose q = NkPose.mescla(VOO, CALMO, su((t - CEU - 4.4) / .6));
        q = NkPose.mescla(q, MAO_, su((t - PUXA - .1) / .4) * (1 - su((t - CHEGA) / .6)));
        return olhando(q, at, f.apply(t), vira(at, t, f, PUXA - .2, CHEGA + .8));
    }

    private Corpo vegetaC(double t) {
        Vec3 at = vegeta(t);
        if (t < SOLTA) {
            Corpo c = olhando(CRUCIFICA, at, t > CEU && t < PUXA ? makima(t) : eu(), Math.PI / 2);
            // the head falls when she calls
            double k = su((t - PUXA - .7) / .5);
            c.hp = (float) mx(c.hp, .75, k);
            return c;
        }
        NkPose q = NkPose.mescla(CRUCIFICA, ESC, su((t - SOLTA) / .3));
        q = NkPose.mescla(q, PE, su((t - SOLTA - 1.5) / .7));
        q = NkPose.mescla(q, DESLIZA, su((t - CHEGA + .1) / .15));
        q = NkPose.mescla(q, LUTA, su((t - CHEGA - .55) / .3));
        Corpo c = olhando(q, at, eu(), rumo(at, eu()));
        c.hp = (float) mx(.7, c.hp, su((t - SOLTA - 1.9) / .5));
        return c;
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("dabura", ModEntities.DABURA), daburaC(t));
        desenha(boneco("vegeta", ModEntities.VEGETA), vegetaC(t));
        if (t > CEU + 1.3) {
            desenha(boneco("makima", ModEntities.MAKIMA), makimaC(t));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 d = dabura(t), m = makima(t), w = parede();
        if (t < DAB) {
            return entre(em(7, 8.5, 27), em(4.2, 3.4, 16.5), em(0, 6, -20), em(0, 4.2, -20), lento(t / DAB), 62, 56);
        }
        if (t < PRESO) {
            return entre(d.add(1.5, 1.1, 4), d.add(1.1, 1.35, 3.1), d.add(0, 1.35, 0), d.add(0, 1.5, 0), lento((t - DAB) / 3.5), 48, 43);
        }
        if (t < CEU) {
            return entre(w.add(6.2, 1.2, 2.6), w.add(4.3, 1.9, 1.7), w.add(0, 2.1, 0), w.add(0, 2.45, 0), lento((t - PRESO) / 3.6), 52, 44);
        }
        if (t < MARCA) {
            return entre(em(-3.4, 1, 15.5), em(-2.6, 1.3, 14.4), em(5, 24, -40), em(6, 12, -30), lento((t - CEU) / 4), 72, 62);
        }
        if (t < ELA) {
            return entre(d.add(-2.6, 2, 3.4), d.add(-2.2, 1.9, 2.8), m.add(-2, 1, 1), m.add(-1.6, 1.2, .6), lento((t - MARCA) / 3.2), 52, 46);
        }
        if (t < JOELHO) {
            return entre(m.add(-2.7, 1.3, 1.5), m.add(-1.9, 1.5, 1.05), m.add(0, 1.5, 0), m.add(0, 1.6, 0), lento((t - ELA) / 3.8), 44, 38);
        }
        if (t < PUXA) {
            return entre(d.add(-3.4, .7, 2.6), d.add(-3, .9, 2.2), d.add(3, 1.2, 0), d.add(3.2, 1.3, 0), lento((t - JOELHO) / 2.6), 56, 50);
        }
        if (t < SOLTA) {
            return entre(m.add(3.2, 2.4, 2.6), m.add(2.8, 2.2, 2.2), m.add(-9, 1, 2.2), m.add(-10, 1, 2.4), lento((t - PUXA) / 2.3), 60, 52);
        }
        if (t < CHEGA) {
            return entre(w.add(4.2, .6, 3.4), w.add(2.9, 1.1, 2.7), w.add(.7, 1, 0), w.add(.7, 1.5, 0), lento((t - SOLTA) / 3.1), 50, 42);
        }
        return entre(em(3.6, 1.2, 14.4), em(6.4, 2.9, 16.6), em(-1, 1.4, -3), em(0, 3, -6), lento((t - CHEGA) / 5.2), 62, 68);
    }

    // ---------------------------------------------------------------- chains, the mark

    private static Vec3 mao(Corpo c, double lado, double alto, double frente) {
        Vec3 f = v(Math.sin(c.yaw), 0, Math.cos(c.yaw)), l = v(-f.z, 0, f.x);
        return v(c.x, c.y + alto, c.z).add(f.scale(frente)).add(l.scale(lado));
    }

    @Override
    void efeitos(double t) {
        double tem = escuro(t);
        float luz = (float) (1 - .35 * tem);
        Elos e = new Elos(cam, luz);
        Corpo v = vegetaC(t);
        if (t < SOLTA + .25) {
            // the wall's own four
            double cai = .05 + .5 * su((t - SOLTA) / .25);
            for (int i = 0; i < 4; i++) {
                double l = (i & 1) == 0 ? -1 : 1;
                Vec3 mao = i < 2 ? v(v.x + .05, v.y + 1.42, v.z + l * .82) : v(v.x, v.y + .1, v.z + l * .2), base = v(v.x - 1.1, parede().y + (i < 2 ? 4.3 : .5), v.z + l * (i < 2 ? 2.6 : 1.7));
                e.corrente(base, mao, cai, 1, t, .34, 0);
            }
        }
        double vai = eo((t - PUXA - .35) / .75, 2);
        if (t > PUXA + .3) {
            Corpo m = makimaC(t);
            Vec3 mao = mao(m, .32, 1.35, .72), peito = v(v.x, v.y + 1.2, v.z);
            for (int i = 0; i < OrgulhoDoPrincipe.CORRENTES; i++) {
                double a = i * 1.571 + .6;
                e.corrente(mao.add(Math.cos(a) * .06, Math.sin(a) * .06, 0), peito.add(.05, Math.sin(a) * .22, Math.cos(a) * .24), .5 + .22 * i, vai, t + i, .3, .55 * Math.exp(-Math.max(0, t - PUXA - 1.1) * 1.6));
            }
        }
        e.solta();
        poeira(po, cam, t, 1 - .4 * tem, PO_E, PO_C);
        // the mark leaves his finger, and dies on her
        if (t > MARCA + .9 && t < BATE + .5) {
            Corpo d = daburaC(t);
            Vec3 dedo = mao(d, .3, 1.36, .8), alvo = makima(t).add(0, 1.5, 0), at = dedo.lerp(alvo, eo((t - BATE + .45) / .45, 2));
            double k = su((t - MARCA - .9) / .5) * (1 - su((t - BATE) / .4)), g = t > BATE ? 1 + 3 * (t - BATE) : 1;
            brilho(at, .55 * g, cam, .75 * k, .10 * k, .55 * k, 2.2);
            brilho(at, .18 * g, cam, k, .6 * k, .9 * k, 1.2);
        }
    }

    @Override
    void naLuta(double f) {
        if (fase() != com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.LUTA || st.parte() != 0 && st.parte() != 2) {
            return;
        }
        // hers on him, as many as are left
        if (lutador(0) instanceof LivingEntity m && lutador(1) instanceof LivingEntity v) {
            double t = (level.getGameTime() + partial) / 20.0 % 1000;
            Vec3 a = m.getPosition(partial).add(0, 1.3, 0), b = v.getPosition(partial).add(0, 1.15, 0);
            Elos e = new Elos(cam, .72f);
            int n = st.parte() == 2 ? 2 : (int) Math.round(st.medidor() * OrgulhoDoPrincipe.CORRENTES);
            for (int i = 0; i < n; i++) {
                double g = i * 1.571 + .6;
                e.corrente(a, b.add(Math.cos(g) * .2, Math.sin(g) * .22, 0), Math.min(.9, .3 + .2 * i), st.parte() == 2 ? eo(f / .6, 2) : 1, t + i, .3, .18 + .12 * Math.sin(t * 3 + i));
            }
            e.solta();
        }
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .6, CEU + .4}, {"makima_corrente_aperta", PRESO + .2, .6, 0}, {"incursao_j_racha", CEU + .3, .9, 0}, {"incursao_j_buraco", CEU + .9, .55, 34},
            {"incursao_j_trovao", CEU + 1.4, .6, 0}, {"makima_ordem_anda", CEU + 2.2, .5, MARCA}, {"makima_bang_mira", MARCA + .9, .7, BATE}, {"makima_ordem_apaga", BATE, 1, 0},
            {"makima_ordem_ajoelha", JOELHO, 1, 0}, {"makima_corrente_lanca", PUXA + .3, 1, 0}, {"makima_corrente_prende", PUXA + 1.1, 1, 0}, {"makima_chao_rompe", SOLTA, .8, 0},
            {"vegeta_ip_avanca", CHEGA - .05, 1, 0}, {"vegeta_ip_chao", CHEGA + .5, .8, 0}, {"vegeta_ef_carga", CHEGA + 1.1, .5, 35.4}};
    private static final double[][] FALAS = {{DAB + .3, PRESO - .1}, {PRESO + .4, CEU - .2}, {MARCA + .2, BATE}, {ELA + .3, JOELHO - .1}, {JOELHO + .5, PUXA - .2}, {PUXA + .3, SOLTA}, {SOLTA + 1, CHEGA - .1}, {TITULO + .5, 35.6}};
    private static final int[] CORES = {0xE5A0D8, 0x9FC2FF, 0xE5A0D8, 0xF0A79A, 0xF0A79A, 0xF0A79A, 0x9FC2FF, 0xF0A79A};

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
