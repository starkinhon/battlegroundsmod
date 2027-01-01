// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.MedoTemNome;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// "O medo tem nome": Piccolo feels one ki coming from everywhere. Freeza is on a roof, and on another, and in the alley, and they finish each
// other's sentence. When they close in, one of them breaks like glass, and the sky with him: it was Aizen, and the crack was over the
// village all along.
final class CenaMedo extends Cena {
    private static final double KI = 3, TELHADO = 6.6, OUTRO = 9, BECO = 11.2, CERCO = 13.2, CARA = 17.2, QUEBRA = 19.9, CEU = 23.6, NOME = 27, MISTURA = 29.6;
    private static final float[] TOM = {1.1f, .78f, 1.42f}, AMB = {.62f, .66f, .62f}, AMB2 = {.44f, .40f, .55f};
    // where the six land, and where three of them were first
    private static final double[][] RODA = {{-5.4, -10.5}, {4.6, -11}, {1, 6.4}, {8.2, -4.4}, {7, 3}, {-9, -2.4}};
    private final Vec3 telhado, outro, beco;
    private final List<double[]> po = new ArrayList<>();

    CenaMedo(Palco p, ClientLevel level, double fim) {
        super("medo", p, level, fim);
        telhado = p.pe(level, -18, -15, p.o.getY(), 30);
        outro = p.pe(level, 12.5, -23.5, p.o.getY(), 30);
        beco = pe(1, 13);
        Random q = new Random(4);
        for (int k = 0; k < 6; k++) {
            Vec3 at = pe(RODA[k][0], RODA[k][1]);
            for (int i = 0; i < 16; i++) {
                double a = i / 16. * 6.283, v = 3 + r(q) * 3;
                po.add(new double[] {at.x + Math.cos(a) * .4, at.y + .1, at.z + Math.sin(a) * .4, .3 + r(q) * .45, Math.cos(a) * v, .4 + r(q) * .6, Math.sin(a) * v, pousa(k), .7 + r(q) * .6,
                        r(q), 2.4, 0});
            }
        }
    }

    private static double pousa(int k) {
        return CERCO + 1.1 + k * .22;
    }

    @Override
    double racha() {
        return QUEBRA + .25;
    }

    @Override
    Vec3 furo() {
        return em(-48, 96, -72);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    // It was there all along: it only shows.
    @Override
    double aberto(double t) {
        return fase() == com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase.CENA ? lento((t - racha()) / 1.5) : super.aberto(t);
    }

    @Override
    double clarao(double t) {
        return t > QUEBRA ? .55 * Math.exp(-(t - QUEBRA) * 7) : 0;
    }

    @Override
    double tremor(double t) {
        double q = .002;
        for (int k = 0; k < 6; k++) {
            q += t > pousa(k) ? .03 * Math.exp(-(t - pousa(k)) * 7) : 0;
        }
        return q + (t > QUEBRA ? .09 * Math.exp(-(t - QUEBRA) * 4) : 0);
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private static final double[][] TURMA = {{-.6, -3.6}, {1, -3}, {-2.3, -2.7}, {.3, -5}};

    private Vec3 piccolo() {
        return pe(-2.3, -4.8);
    }

    // Where everyone looks: whoever speaks.
    private Vec3 foco(double t) {
        Vec3 roda = pe(RODA[0][0], RODA[0][1]);
        return t < TELHADO - .5 ? em(-11, 9, -14) : t < OUTRO ? telhado : t < BECO ? outro : t < CERCO ? beco : t < NOME ? roda : roda;
    }

    private Corpo olhando(NkPose pose, Vec3 at, Vec3 alvo, double corpo) {
        double yaw = rumo(at, alvo), d = Math.hypot(alvo.x - at.x, alvo.z - at.z);
        return corpo(pose, at.x, at.y, at.z, corpo, 0, Mth.clamp(dg(yaw, corpo), -1.1, 1.1), Mth.clamp(-Math.atan2(alvo.y - at.y, d) * .85, -.8, .5));
    }

    private Corpo jogador(double t, int i) {
        double[] l = TURMA[i % TURMA.length];
        Vec3 at = pe(l[0], l[1]), f0 = foco(t), antes = foco(t - .45);
        double b0 = rumo(at, antes), b1 = rumo(at, f0), k = lento((t - troca(t)) / .45), yaw = b0 + Math.toRadians(Mth.wrapDegrees(Math.toDegrees(b1 - b0))) * k;
        NkPose q = NkPose.mescla(PE, LUTA, su((t - CERCO - .6) / .5));
        // back to back at the end
        if (t > MISTURA) {
            double fora = Math.atan2(l[0] + .8, l[1] + 3.8) + (i == 0 ? Math.PI : 0);
            yaw = yaw + Math.toRadians(Mth.wrapDegrees(Math.toDegrees(fora - yaw))) * (i == 0 ? 0 : lento((t - MISTURA) / .6));
        }
        Corpo c = olhando(q, at, f0, yaw);
        c.hy = (float) Mth.clamp(c.hy, -.8, .8);
        return c;
    }

    private static double troca(double t) {
        double q = 0;
        for (double v : new double[] {TELHADO - .5, OUTRO, BECO, CERCO}) {
            q = t >= v ? v : q;
        }
        return q;
    }

    private Corpo piccolo(double t) {
        Vec3 at = piccolo(), f = foco(t), a = foco(t - .45);
        double b0 = rumo(at, a), yaw = b0 + Math.toRadians(Mth.wrapDegrees(Math.toDegrees(rumo(at, f) - b0))) * lento((t - troca(t)) / .45);
        NkPose q = NkPose.mescla(CRUZA, LUTA, su((t - CERCO - .3) / .5));
        return olhando(q, at, f, yaw);
    }

    // The six come down into the ring; the first is the one that talks, and he is not Freeza.
    private Corpo freeza(double t, int k) {
        Vec3 ate = pe(RODA[k][0], RODA[k][1]), de = k == 0 ? telhado : k == 1 ? outro : k == 2 ? beco : ate.add((ate.x - eu().x) * 1.6, 15 + k, (ate.z - eu().z) * 1.6);
        double ini = CERCO + k * .22, u = cl((t - ini) / (pousa(k) - ini)), e = lento(u);
        Vec3 at = de.lerp(ate, e).add(0, Math.sin(Math.PI * u) * 3, 0);
        // the shuffle: they trade places, going through each other
        if (t > MISTURA) {
            double g = lento((t - MISTURA - .2) / 2.6) * Math.PI * 2 * (k % 2 == 0 ? 1 : -1) + Math.atan2(RODA[k][0] + .6, RODA[k][1] + 3.6);
            double raio = Math.hypot(RODA[k][0] + .6, RODA[k][1] + 3.6);
            at = pe(-.6 + Math.sin(g) * raio, -3.6 + Math.cos(g) * raio);
        }
        NkPose q = NkPose.mescla(VOO, IMPERA, su((t - pousa(k) + .1) / .3));
        q = u <= 0 ? CRUZA : NkPose.mescla(q, APONTA, su((t - pousa(5) - .5 - (k % 3) * .12) / .35));
        return olhando(q, at, eu().add(0, .2, 0), rumo(at, eu()));
    }

    private Corpo aizen(double t) {
        Vec3 at = pe(RODA[0][0], RODA[0][1]);
        NkPose q = NkPose.mescla(CALMO, ESPADA, lento((t - NOME + .3) / .7));
        Corpo c = olhando(q, at, eu().add(0, .1, 0), rumo(at, eu()));
        c.arma = true;
        return c;
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("piccolo", ModEntities.PICCOLO), piccolo(t));
        for (int k = 0; k < 6; k++) {
            boolean mostra = k == 0 ? t > TELHADO - .6 && (t < QUEBRA || t > MISTURA) : k == 1 ? t > OUTRO - .6 : k == 2 ? t > BECO - .6 : t > CERCO + k * .22;
            if (mostra) {
                desenha(boneco("f" + k, ModEntities.FREEZA), freeza(t, k));
            }
        }
        if (t >= QUEBRA && t <= MISTURA) {
            desenha(boneco("aizen", ModEntities.AIZEN), aizen(t));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 eu = eu(), pi = piccolo(), f0 = pe(RODA[0][0], RODA[0][1]);
        double h = p.o.getY();
        if (t < KI) {
            return entre(em(4.9, 1.1, -1.9), em(3.8, 1.5, -2.5), em(-5, 3.2, -10), em(-5, 3.8, -10), lento(t / KI), 62, 56);
        }
        if (t < TELHADO) {
            Vec3 d = em(-11, 0, -14).subtract(pi).multiply(1, 0, 1).normalize(), l = v(-d.z, 0, d.x);
            return entre(pi.add(d.scale(2.7)).add(l.scale(1)).add(0, 1.5, 0), pi.add(d.scale(2.2)).add(l.scale(.8)).add(0, 1.6, 0), pi.add(0, 1.62, 0), pi.add(0, 1.68, 0), lento((t - KI) / 3.6), 44, 38);
        }
        if (t < OUTRO) {
            Vec3 d = eu.subtract(telhado).multiply(1, 0, 1).normalize(), l = v(-d.z, 0, d.x);
            return entre(telhado.add(d.scale(7)).add(l.scale(2.4)).add(0, 1, 0), telhado.add(d.scale(5.4)).add(l.scale(1.8)).add(0, 1.3, 0), telhado.add(0, 1.2, 0), telhado.add(0, 1.35, 0),
                    lento((t - TELHADO) / 2.4), 44, 40);
        }
        if (t < BECO) {
            Vec3 d = eu.subtract(outro).multiply(1, 0, 1).normalize(), l = v(d.z, 0, -d.x);
            return entre(outro.add(d.scale(5.4)).add(l.scale(2.6)).add(0, .5, 0), outro.add(d.scale(4.6)).add(l.scale(2)).add(0, .8, 0), outro.add(0, 1.2, 0), outro.add(0, 1.3, 0), lento((t - OUTRO) / 2.2), 44,
                    40);
        }
        if (t < CERCO) {
            Vec3 d = eu.subtract(beco).multiply(1, 0, 1).normalize(), l = v(-d.z, 0, d.x);
            return entre(beco.add(d.scale(4.2)).add(l.scale(1.2)).add(0, .7, 0), beco.add(d.scale(3.2)).add(l.scale(.9)).add(0, 1, 0), beco.add(0, 1.2, 0), beco.add(0, 1.4, 0), lento((t - BECO) / 2), 46, 42);
        }
        if (t < CARA) {
            return entre(em(-5.4, 5.2, -15.6), em(-4.8, 6.2, -14.6), em(-.2, 1.6, -4.4), em(-.2, 1, -3.6), lento((t - CERCO) / 4), 62, 58);
        }
        Vec3 d = eu.subtract(f0).multiply(1, 0, 1).normalize(), l = v(-d.z, 0, d.x);
        if (t < CEU) {
            return entre(f0.add(d.scale(3.4)).add(l.scale(-1.1)).add(0, 1.15, 0), f0.add(d.scale(2.5)).add(l.scale(-.8)).add(0, 1.5, 0), f0.add(0, 1.3, 0), f0.add(0, 1.55, 0), lento((t - CARA) / 5.6), 44, 40);
        }
        if (t < NOME) {
            return entre(eu.add(d.scale(3)).add(l.scale(2.4)).add(0, 2.7, 0), eu.add(d.scale(3.8)).add(l.scale(2.8)).add(0, 2.6, 0), f0.add(0, 5, 0).add(d.scale(-3)), f0.add(d.scale(-9)).add(0, 11, 0),
                    lento((t - CEU) / 2.6), 64, 84);
        }
        if (t < MISTURA) {
            return entre(f0.add(d.scale(2.1)).add(l.scale(.7)).add(0, 1.5, 0), f0.add(d.scale(1.7)).add(l.scale(.5)).add(0, 1.55, 0), f0.add(0, 1.5, 0), f0.add(0, 1.58, 0), lento((t - NOME) / 2.6), 42, 38);
        }
        return entre(em(6.6, 2.5, -1.6), em(10, 4.8, 2), em(-2, 2.2, -5.5), em(-9, 10, -16), lento((t - MISTURA) / 4.4), 58, 74);
    }

    // ---------------------------------------------------------------- light

    private static float luz(double tem) {
        return (float) (1 - .45 * tem);
    }

    @Override
    void efeitos(double t) {
        double tem = escuro(t);
        poeira(po, cam, t, 1 - .5 * tem, PO_ESCURO, PO_CLARO);
        float[] amb = tem > .3 ? AMB2 : AMB;
        Vec3 f0 = pe(RODA[0][0], RODA[0][1]);
        if (t > QUEBRA && t < QUEBRA + 2.6) {
            Vidro.quebra(f0, rumo(f0, eu()), t - QUEBRA, f0.y, cam, luz(tem), amb, 5);
        } else if (t > MISTURA - .8 && t < MISTURA) {
            Vidro.quebra(f0, rumo(f0, eu()), t - MISTURA, f0.y, cam, luz(tem), amb, 6);
        }
        // the finger's light, held on them
        double k = su((t - pousa(5) - .9) / .5) * (t > QUEBRA ? 1 - su((t - QUEBRA) / .2) : 1);
        for (int i = 0; k > 0 && i < 6; i++) {
            Corpo c = freeza(t, i);
            Vec3 f = v(Math.sin(c.yaw), 0, Math.cos(c.yaw)), l = v(-f.z, 0, f.x), dedo = v(c.x, c.y + 1.33, c.z).add(f.scale(.72)).add(l.scale(.3));
            double b = k * (.85 + .15 * Math.sin(t * 21 + i));
            brilho(dedo, .30, cam, .85 * b, .30 * b, .95 * b, 2.6);
            brilho(dedo, .10, cam, b, .85 * b, b, 1.2);
        }
        if (t > QUEBRA && t < MISTURA) {
            reiatsu(f0, t, su((t - QUEBRA - .3) / 1) * (1 - su((t - MISTURA + .4) / .4)));
        }
    }

    // What leaks at the feet of who is really there.
    private void reiatsu(Vec3 at, double t, double k) {
        if (k <= .01) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            double u = (t * .55 + i / 9.) % 1, a = i * 2.4 + t * .5, raio = .32 + .25 * u, f = Math.sin(Math.PI * u) * k;
            brilho(at.add(Math.cos(a) * raio, .08 + u * .8, Math.sin(a) * raio), .26 * (1 - .4 * u), cam, .34 * f, .10 * f, .58 * f, 2);
        }
    }

    @Override
    void naLuta(double f) {
        double t = (level.getGameTime() + partial) / 20.0 % 1000, tem = escuro(fim + f);
        for (Estilhaco e : estilhacos) {
            double q = (level.getGameTime() - e.quando() + partial) / 20;
            Vidro.quebra(e.onde(), -Math.toRadians(e.yaw()), q, p.chao(level, e.onde().x, e.onde().z, e.onde().y, 3), cam, luz(tem), AMB2, e.quando());
            if (e.tipo() == MedoTemNome.REVELA) {
                double b = Math.exp(-q * 3);
                brilho(e.onde().add(0, 1, 0), 1 + 7 * (1 - Math.exp(-q * 3)), cam, .5 * b, .24 * b, .8 * b, 2);
            }
        }
        // the tell: only now and then, and only at his feet
        Entity certo = st.parte() == 0 ? lutador(1) : null;
        if (certo instanceof LivingEntity l && l.isAlive()) {
            reiatsu(l.getPosition(partial), t, su(1.5 * Math.sin(t * 1.5) + .1));
        }
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .6, 19.9}, {"incursao_j_flutua", TELHADO - .2, .35, OUTRO}, {"incursao_j_flutua", OUTRO, .35, BECO},
            {"incursao_j_flutua", BECO, .35, CERCO}, {"incursao_j_desce", CERCO, .6, CERCO + 2.6}, {"incursao_j_pousa", CERCO + 1.1, .7, 0}, {"incursao_j_pousa", CERCO + 1.55, .6, 0},
            {"incursao_j_pousa", CERCO + 2, .6, 0}, {"freeza_raio", CERCO + 3.1, .0, .1}, {"aizen_kyoka_racha", QUEBRA - .25, 1, 0}, {"aizen_kyoka_quebra", QUEBRA, 1.1, 0},
            {"incursao_j_racha", QUEBRA + .3, .75, 0}, {"incursao_j_buraco", QUEBRA + .9, .5, 33.4}, {"aizen_dedo_ergue", NOME - .3, .7, 0}, {"aizen_kyoka_surge", MISTURA - .6, 1, 0},
            {"incursao_j_trovao", MISTURA + 1.4, .6, 0}};
    private static final double[][] FALAS = {{KI + .3, TELHADO - .1}, {TELHADO + .3, OUTRO - .1}, {OUTRO + .2, BECO - .2}, {BECO + .2, CERCO}, {CARA + .1, QUEBRA - .2}, {QUEBRA + .9, CEU - .1},
            {NOME + .2, MISTURA}, {MISTURA + .9, 33.6}};
    private static final int[] CORES = {0xA9E08A, 0xE9C8FF, 0xE9C8FF, 0xE9C8FF, 0xE9C8FF, 0xC9A6FF, 0xC9A6FF, 0xC9A6FF};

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
