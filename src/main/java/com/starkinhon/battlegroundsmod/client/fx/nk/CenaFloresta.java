// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.Random;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.CincoDias;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

// "Cinco dias na floresta": petals fall where no cherry tree grows. Byakuya steps out of them, finds the forest loud and lets his sword go;
// the river of blades breaks on a wall of sand.
final class CenaFloresta extends Cena {
    private static final double PETALA = 4.4, DESCE = 7.6, ROSTO = 11.2, ESPADA_ = 15, RIO = 19, MURO = 20.6, GAARA = 23.6, VOLTA = 27.4, TITULO = 30;
    private static final float[] TOM = {1.35f, .72f, 1.05f};
    private static final double[][] TURMA = {{.5, 8}, {2.5, 9.2}, {4.3, 8.4}, {3.6, 10.8}};

    CenaFloresta(Palco p, ClientLevel level, double fim) {
        super("floresta", p, level, fim);
    }

    @Override
    double racha() {
        return PETALA - 1;
    }

    @Override
    Vec3 furo() {
        return em(-30, 88, -62);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    @Override
    double escuro(double t) {
        return .6 * super.escuro(t);
    }

    @Override
    double tremor(double t) {
        return .002 + .03 * su((t - MURO) / .2) * (1 - su((t - GAARA + .2) / .6));
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 gaara() {
        return pe(-2.2, 6.4);
    }

    private Vec3 byakuya(double t) {
        double k = lento((t - DESCE) / 2.8);
        return pe(.5, -9).add(-5 * (1 - k), 15 * (1 - k), -6 * (1 - k));
    }

    private Vec3 foco(double t) {
        return t < PETALA - 1.2 ? gaara().add(0, 1.4, 0) : t < DESCE ? em(-12, 26, -28) : byakuya(t).add(0, 1.4, 0);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        return olhando(NkPose.mescla(PE, LUTA, su((t - ESPADA_ - 1.4 - i * .1) / .5)), at, foco(t), vira(at, t, this::foco, PETALA - 1.2, DESCE));
    }

    private Corpo gaaraC(double t) {
        Vec3 at = gaara();
        java.util.function.DoubleFunction<Vec3> f = q -> q < PETALA - 1.2 || q > GAARA + .3 && q < VOLTA - .6 ? eu().add(0, 1.4, 0) : foco(q);
        NkPose q = NkPose.mescla(CRUZA, SEGURA, su((t - RIO - .6) / .35) * (1 - su((t - VOLTA) / .5)));
        q = NkPose.mescla(q, LUTA, su((t - VOLTA) / .5));
        return olhando(q, at, f.apply(t), vira(at, t, x -> x < PETALA - 1.2 ? eu() : foco(x), PETALA - 1.2));
    }

    private Corpo byakuyaC(double t) {
        NkPose q = NkPose.mescla(VOO, CALMO, su((t - DESCE - 2.3) / .6));
        q = NkPose.mescla(q, ESPADA, su((t - ESPADA_ - .3) / .5));
        q = NkPose.mescla(q, CALMO, su((t - VOLTA) / .6));
        Vec3 at = byakuya(t);
        return olhando(q, at, eu().add(0, 1.4, 0), rumo(at, eu()));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("gaara", ModEntities.GAARA), gaaraC(t));
        if (t > DESCE - .1) {
            var b = boneco("byakuya", ModEntities.BYAKUYA);
            // the sword in his hand, until it comes apart
            boolean tem = t > ESPADA_ && t < ESPADA_ + 2.2;
            b.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, tem ? com.starkinhon.battlegroundsmod.ModItems.SENBONZAKURA.get().getDefaultInstance() : net.minecraft.world.item.ItemStack.EMPTY);
            desenha(b, byakuyaC(t));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 g = gaara(), b = byakuya(t);
        if (t < PETALA - .6) {
            return entre(em(2.6, .8, 1.6), em(1.6, 1.3, 2.6), g.add(.9, 1.3, 1), g.add(.8, 1.5, 1), lento(t / 3.8), 58, 50);
        }
        if (t < DESCE) {
            return entre(em(3.4, 1, 13.6), em(2.6, 1.3, 12.6), em(-6, 12, -20), em(-14, 34, -36), lento((t - PETALA + .6) / 2.6), 64, 72);
        }
        if (t < ROSTO) {
            return entre(em(4.4, 1.3, 1), em(3.2, 1.5, -1.4), b.add(0, 1, 0), b.add(0, 1.2, 0), lento((t - DESCE) / 3.4), 62, 52);
        }
        if (t < ESPADA_) {
            return entre(b.add(-1.5, .9, 3), b.add(-.9, 1.35, 2.1), b.add(0, 1.4, 0), b.add(0, 1.6, 0), lento((t - ROSTO) / 3.8), 48, 40);
        }
        if (t < RIO) {
            return entre(b.add(1.7, 1.3, 2.6), b.add(1.5, 1.5, 2.9), b.add(0, 1.5, .2), b.add(0, 2, .2), lento((t - ESPADA_) / 3.6), 46, 56);
        }
        if (t < GAARA) {
            return entre(em(9, 2.2, 7), em(10.4, 3, 4.6), em(-1, 3, -3), em(-1, 2.4, 1.6), lento((t - RIO) / 3), 66, 62);
        }
        if (t < VOLTA) {
            return entre(g.add(-2.9, 1.1, .2), g.add(-2.3, 1.4, -.2), g.add(0, 1.3, .2), g.add(0, 1.5, .2), lento((t - GAARA) / 3.6), 50, 42);
        }
        return entre(em(2.4, 1.7, 12.6), em(4.4, 4.4, 17), em(-.4, 2, -4), em(-.4, 3.4, -8), lento((t - VOLTA) / 6), 62, 74);
    }

    // ---------------------------------------------------------------- petals and sand

    @Override
    void efeitos(double t) {
        Petalas f = new Petalas(cam, (float) (1 - .2 * escuro(t)));
        // a few falling everywhere from the crack on
        double cai = su((t - PETALA + .4) / 1.5);
        Random q = new Random(4);
        for (int i = 0; i < 420 * cai; i++) {
            double x = (r(q) - .5) * 52, z = (r(q) - .5) * 52, v = .09 + r(q) * .05, u = (r(q) + t * v) % 1;
            f.petala(em(x + Math.sin(t + i) * .8, 20 * (1 - u), z + Math.cos(t * .8 + i) * .8), .07 + r(q) * .08, t * 2.4 + i, i);
        }
        // the whirl he comes down in
        double d = su((t - DESCE + .6) / .5) * (1 - su((t - DESCE - 2.6) / .9));
        if (d > .01) {
            f.anel(byakuya(t).add(0, -.4, 0), 1.2 + 2.2 * (1 - d), 3.4, 1, t * 2.2, (int) (420 * d), 8);
        }
        // the blade comes apart
        Vec3 b = byakuya(t), mao = b.add(.15, 1.5, .75);
        double solta = su((t - ESPADA_ - 1.5) / 1.6);
        if (solta > 0 && t < GAARA + 1) {
            Random w = new Random(21);
            int n = (int) (520 * solta * (1 - su((t - RIO - 1) / 1.5)));
            for (int i = 0; i < n; i++) {
                double a = r(w) * 6.283 + t * 1.6, k = r(w), s = k * solta;
                f.petala(mao.add(Math.cos(a) * s * 3.4, r(w) * .9 + s * 3.6 * r(w), Math.sin(a) * s * 3.4), .06 + .10 * r(w), t * 5 + i, i);
            }
        }
        // the river, and the sand it breaks on
        double vem = cl((t - RIO) / (MURO - RIO)), passa = su((t - GAARA - .6) / 2);
        Vec3 alvo = em(-.8, 1.9, 3.6), topo = b.add(1, 7, 2);
        if (t > RIO && passa < 1) {
            f.rio(u -> mao.scale((1 - u) * (1 - u)).add(topo.scale(2 * u * (1 - u))).add(alvo.scale(u * u)), passa, vem, 1.5, t, 1500, 5);
            // what breaks goes off to the sides
            double bate = su((t - MURO) / .3) * (1 - passa);
            Random w = new Random(33);
            for (int i = 0; i < 420 * bate; i++) {
                double u = (r(w) + t * 1.5) % 1, l = (r(w) - .5) * 2;
                f.petala(alvo.add(l * 6 * u, (r(w) - .2) * 4 * u, -u * 2.6 * r(w)), .08 + .12 * r(w), t * 7 + i, i);
            }
        }
        double m = eo((t - RIO - .7) / .7, 3) * (1 - lento((t - VOLTA + .8) / 1.4));
        f.muro(pe(-.8, 4.6), Math.PI, 9, 4.2, m, t, 6);
        f.solta();
    }

    @Override
    void naLuta(double x) {
        double agora = level.getGameTime() + partial, t = agora / 20 % 1000;
        Estilhaco onda = null, areia = null;
        for (Estilhaco e : estilhacos) {
            onda = e.tipo() == CincoDias.ONDA ? e : onda;
            areia = e.tipo() == CincoDias.CUPULA ? e : areia;
        }
        Petalas f = new Petalas(cam, .9f);
        Random q = new Random(4);
        for (int i = 0; i < 200; i++) {
            double a = (r(q) - .5) * 52, z = (r(q) - .5) * 52, u = (r(q) + t * (.09 + r(q) * .05)) % 1;
            f.petala(em(a + Math.sin(t + i) * .8, 20 * (1 - u), z + Math.cos(t * .8 + i) * .8), .07 + r(q) * .08, t * 2.4 + i, i);
        }
        if (onda != null && areia != null) {
            boolean dupla = onda.yaw() > .5;
            double s = (agora - onda.quando()) / 20, raio = CincoDias.muro(s, dupla), dura = CincoDias.dura(dupla);
            if (s < dura + 1) {
                if (raio >= 0) {
                    double k = su(s / 1.6);
                    f.anel(em(.5, 0, .5), Math.max(.4, raio), 5.5 * k, 1.8, t, (int) (k * (700 + 60 * raio)), 9);
                }
                f.cupula(areia.onde(), CincoDias.RAIO, Math.min(su(s / 1.1), 1 - su((s - dura) / .8)), t, 2);
            }
        }
        f.solta();
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .5, 9}, {"incursao_j_racha", PETALA - 1, .7, 0}, {"byakuya_bankai_petalas", PETALA, .5, DESCE + 2}, {"byakuya_senka_some", DESCE, .7, 0}, {"incursao_j_pousa", DESCE + 2.7, .3, 0},
            {"byakuya_bankai_ergue", ESPADA_ + .4, .7, 0}, {"byakuya_senbon_solta", ESPADA_ + 1.5, 1, 0}, {"byakuya_senbon_rio", RIO, 1, GAARA + 1}, {"gaara_escudo", RIO + .7, 1, 0}, {"gaara_mao_tapa", MURO, .7, 0}, {"byakuya_senbon_corta", MURO + .1, .8, 0},
            {"gaara_solta", VOLTA - .8, .7, 0}, {"byakuya_senbon_volta", VOLTA - .4, .6, 0}, {"incursao_j_trovao2", TITULO, .5, 0}};
    private static final double[][] FALAS = {{.5, PETALA - .7}, {PETALA + .6, DESCE - .1}, {ROSTO + .2, ESPADA_ - .1}, {ESPADA_ + 1, RIO - .2}, {GAARA + .3, VOLTA - .2}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0xE2C48A, 0xE2C48A, 0xF7A8C4, 0xF7A8C4, 0xE2C48A, 0xF7A8C4};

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
