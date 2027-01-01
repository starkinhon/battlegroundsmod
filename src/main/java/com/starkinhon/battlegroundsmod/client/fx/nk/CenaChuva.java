// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.ChuvaQueEnxerga;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// "A chuva que enxerga": now it is the players who come out of the crack, with Jiraiya, over the village where it never stops raining. Up on
// his tower Pain already knows: the rain told him. He steps off the balcony and comes down to them without hurry.
final class CenaChuva extends Cena {
    private static final double POUSA = 3, TORRE = 6.9, ROSTO = 10.2, DESCE = 14, CHAO = 18.6, MESTRE = 19, FALA = 22.8, ABRE = 26.6, FORCA = 30, TITULO = 31.2;
    private static final float[] TOM = {.74f, .80f, 1.3f}, PO_E = {.34f, .36f, .42f}, PO_C = {.66f, .70f, .78f};
    private static final double[][] TURMA = {{.5, 9}, {2.4, 10.2}, {-3.4, 10}, {4.2, 11.4}};
    private final List<double[]> po = new ArrayList<>();
    private final double[][] gotas = new double[150][];

    CenaChuva(Palco p, ClientLevel level, double fim) {
        super("chuva", p, level, fim);
        Random q = new Random(6);
        for (int k = 0; k < 5; k++) {
            Vec3 at = k < 4 ? pe(TURMA[k][0], TURMA[k][1]) : jiraiya();
            for (int i = 0; i < 12; i++) {
                double a = i / 12. * 6.283, v = 2.5 + r(q) * 3;
                po.add(new double[] {at.x + Math.cos(a) * .4, at.y + .1, at.z + Math.sin(a) * .4, .25 + r(q) * .35, Math.cos(a) * v, .5 + r(q) * .6, Math.sin(a) * v, POUSA + (k == 4 ? .1 : k * .07), .6 + r(q) * .5, r(q), 2.6, 0});
            }
        }
        for (int i = 0; i < gotas.length; i++) {
            double a = r(q) * 6.283, raio = 30 * Math.sqrt(r(q));
            gotas[i] = new double[] {.5 + Math.cos(a) * raio, .5 + Math.sin(a) * raio, r(q), .7 + r(q) * .5};
        }
    }

    @Override
    double racha() {
        return -3;
    }

    @Override
    Vec3 furo() {
        return em(6, 92, 78);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    // The way they came by: open from the start, and it stays open only until the fight.
    @Override
    double aberto(double t) {
        return fase() == Fase.CENA ? 1 - .999 * lento((t - MESTRE) / 3) : 0;
    }

    @Override
    double escuro(double t) {
        return fase() == Fase.FIM ? .45 * (1 - su((naFase() - 2) / 3)) : .45;
    }

    @Override
    double tremor(double t) {
        return .002 + (t > POUSA ? .05 * Math.exp(-(t - POUSA) * 5) : 0) + (t > FORCA + .4 ? .09 * Math.exp(-(t - FORCA - .4) * 2.6) : 0);
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 jiraiya() {
        return pe(-1.9, 7.8);
    }

    private static final Vec3 SACADA = new Vec3(.5, 84, -72.5);

    private Vec3 pain(double t) {
        Vec3 alto = em(SACADA.x, SACADA.y, mx(-77, SACADA.z + 6, lento((t - TORRE - .2) / 2.4)));
        if (t < DESCE) {
            return alto;
        }
        double u = cl((t - DESCE) / (CHAO - DESCE)), k = lento(u);
        Vec3 ate = pe(.5, -8);
        return new Vec3(mx(alto.x, ate.x, k), mx(alto.y, ate.y, Math.pow(u, 1.25) * (1 - .12 * Math.sin(Math.PI * u))), mx(alto.z, ate.z, k));
    }

    // All of them fall out of the crack.
    private Vec3 cai(Vec3 at, double t, double atraso) {
        double u = cl((t - atraso) / (POUSA - .1));
        Vec3 f = furo().add(0, -6, -4);
        return u >= 1 ? at : new Vec3(mx(f.x, at.x, Math.pow(u, .8)), mx(f.y, at.y, u * u), mx(f.z, at.z, Math.pow(u, .8)));
    }

    private NkPose queda(double t, double atraso) {
        double q = t - atraso - POUSA + .1;
        return q < 0 ? VOO : NkPose.mescla(NkPose.mescla(VOO, ESC, su(q / .12)), PE, su((q - .8) / .6));
    }

    private Vec3 foco(double t) {
        return t < DESCE ? em(.5, t < TORRE - 1.4 ? 12 : 34, -60) : pain(t);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        NkPose q = NkPose.mescla(queda(t, i * .07), LUTA, su((t - CHAO + .2 - i * .1) / .5));
        return olhando(q, cai(at, t, i * .07), foco(t), vira(at, t, x -> x < MESTRE || x > FALA - .2 ? foco(x) : jiraiya(), MESTRE, FALA - .2));
    }

    private Corpo jiraiyaC(double t) {
        Vec3 at = jiraiya();
        java.util.function.DoubleFunction<Vec3> f = q -> q < TORRE || q > ABRE && q < FORCA - .4 ? eu() : foco(q);
        NkPose q = NkPose.mescla(queda(t, .1), CRUZA, su((t - TORRE + 2) / .5));
        q = NkPose.mescla(q, SELO, su((t - ABRE - .1) / .3) * (1 - su((t - FORCA) / .5)));
        q = NkPose.mescla(q, LUTA, su((t - FORCA) / .5));
        return olhando(q, cai(at, t, .1), t < POUSA + .8 ? em(.5, 10, -50) : f.apply(t), t < POUSA + .8 ? rumo(at, em(.5, 0, -50)) : vira(at, t, x -> x < POUSA + .8 ? em(.5, 0, -50) : f.apply(x), POUSA + .8, TORRE, ABRE, FORCA - .4));
    }

    private Corpo painC(double t) {
        Vec3 at = pain(t);
        NkPose q = t < DESCE ? NkPose.mescla(anda(t * .8, 2.6), CALMO, su((t - TORRE - 2.2) / .5)) : NkPose.mescla(NkPose.mescla(CALMO, VOO, su((t - DESCE) / .5)), CALMO, su((t - CHAO + .5) / .5));
        q = NkPose.mescla(q, IMPERA, su((t - FORCA + .1) / .45));
        return olhando(q, at, eu(), rumo(at, eu()));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("jiraiya", ModEntities.NPC_JIRAIYA), jiraiyaC(t));
        if (t > TORRE - .4) {
            desenha(boneco("pain", ModEntities.PAIN), painC(t));
        }
    }

    // He goes down on his knees and then on his face, where the last blow found him.
    @Override
    boolean esconde(Entity e) {
        return fase() == Fase.FIM && e == lutador(0);
    }

    @Override
    void corposNaLuta(double f) {
        if (fase() != Fase.FIM || !(lutador(0) instanceof LivingEntity l)) {
            return;
        }
        Vec3 at = l.getPosition(partial);
        double yaw = -Math.toRadians(l.yBodyRot), ch = p.chao(level, at.x, at.z, at.y, 3), k = lento((f - 2.4) / .9);
        NkPose q = NkPose.mescla(NkPose.mescla(LUTA, ESC, su(f / .5)), PE, k);
        Corpo c = corpo(q, at.x + Math.sin(yaw) * .7 * k, mx(at.y, ch + .12 * k, su(f / .4)), at.z + Math.cos(yaw) * .7 * k, yaw, 1.5 * k, 0, mx(.5, .1, k));
        desenha(l, c);
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 eu = eu(), j = jiraiya(), a = pain(t);
        if (t < POUSA + .9) {
            return entre(em(5.5, 1, -3), em(4, 1.4, -1.5), em(4, 42, 50), em(0, 1.3, 9), Math.pow(cl(t / POUSA), 2.2), 74, 56);
        }
        if (t < TORRE) {
            return entre(em(4.2, 1.1, 15), em(3.2, 1.5, 13.6), em(-1.6, 9, -20), em(-1.4, 21, -40), lento((t - POUSA - .9) / 3.2), 64, 70);
        }
        if (t < ROSTO) {
            return entre(a.add(2.2, 2.3, -5), a.add(1.5, 1.9, -3.8), a.add(-1.6, -1.2, 9), a.add(-1.2, -.4, 9), lento((t - TORRE) / 3.3), 62, 56);
        }
        if (t < DESCE) {
            return entre(a.add(1.3, 1.2, 3.1), a.add(.85, 1.5, 2.1), a.add(0, 1.45, 0), a.add(0, 1.6, 0), lento((t - ROSTO) / 3.8), 44, 36);
        }
        if (t < DESCE + 2.3) {
            return entre(a.add(2.4, .2, 5), a.add(4.6, 1.4, 8.5), a.add(0, 1.1, 0), a.add(0, .9, 0), lento((t - DESCE) / 2.3), 52, 58);
        }
        if (t < MESTRE) {
            return entre(em(3.4, 1, 14.4), em(2.6, 1.4, 13.2), pain(t).add(-.5, 1, 0), pain(t).add(-.5, 1, 0), lento((t - DESCE - 2.3) / 2.7), 56, 48);
        }
        if (t < FALA) {
            return entre(j.add(1.9, 1.2, -3), j.add(1.4, 1.5, -2.2), j.add(.1, 1.45, 0), j.add(.1, 1.58, 0), lento((t - MESTRE) / 3.8), 46, 40);
        }
        if (t < ABRE) {
            return entre(a.add(-1.9, .9, 3.4), a.add(-1.3, 1.3, 2.4), a.add(0, 1.4, 0), a.add(0, 1.58, 0), lento((t - FALA) / 3.8), 46, 39);
        }
        if (t < FORCA) {
            return entre(em(5.6, 1.6, .6), em(7.4, 2.2, -1.4), em(-1, 2, 8.4), em(-1, 2.8, 8.4), lento((t - ABRE) / 3.2), 56, 62);
        }
        return entre(em(2.6, 1.5, 15.6), em(4.4, 3.4, 18.4), em(0, 2.4, -6), em(0, 9, -24), lento((t - FORCA) / 5.6), 60, 70);
    }

    // ---------------------------------------------------------------- rain, umbrella and his strength

    private void chove(double t, double k, Vec3 seco) {
        if (k <= .01) {
            return;
        }
        chuva(cam, t, k, cam.x, cam.z, 46, cam.y + 36, p.o.getY() - 1, 900, -1e9);
        // where each drop lands a small crown of water
        for (double[] g : gotas) {
            double u = (t * g[3] * 1.6 + g[2]) % 1;
            Vec3 at = em(g[0], .04, g[1]);
            if (u < .35 && at.distanceToSqr(cam) < 700 && (seco == null || Math.hypot(at.x - seco.x, at.z - seco.z) > GuardaChuva.RAIO)) {
                double b = .16 * k * (1 - u / .35);
                brilho(at, .10 + u * .5, cam, .6 * b, .72 * b, b, 1.2);
            }
        }
    }

    @Override
    void efeitos(double t) {
        poeira(po, cam, t, .6, PO_E, PO_C);
        double ab = eo((t - ABRE - .35) / .5, 3);
        if (t > ABRE + .3) {
            GuardaChuva.desenha(jiraiya(), ab, t, cam, .8f);
        }
        chove(t, 1, t > ABRE + .6 ? jiraiya() : null);
        double w = t - FORCA - .4;
        if (w > 0 && w < 1.8) {
            onda(pain(t).add(0, 1, 0), 1 + 22 * (1 - Math.exp(-w * 2.2)), cam, .9 * Math.exp(-w * 2.2));
        }
    }

    @Override
    void naLuta(double f) {
        double t = (level.getGameTime() + partial) / 20.0 % 1000;
        Entity j = lutador(1);
        Vec3 seco = j == null ? null : j.getPosition(partial);
        double aberta = 1;
        for (Estilhaco e : estilhacos) {
            double q = (level.getGameTime() - e.quando() + partial) / 20;
            if (e.tipo() == ChuvaQueEnxerga.ABRE) {
                aberta = Math.min(aberta, eo((q - .1) / .45, 3));
            } else if (q < 1.4) {
                onda(e.onde().add(0, 1, 0), 1 + 9 * (1 - Math.exp(-q * 3)), cam, .9 * Math.exp(-q * 3));
            }
        }
        if (seco != null) {
            GuardaChuva.desenha(seco, aberta, t, cam, .8f);
        }
        double k = fase() == Fase.FIM ? 1 - su((f - 2) / 2.4) : 1;
        // the surer he is, the harder it falls
        chove(t, k * (.7 + .5 * st.medidor()), seco);
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_j_chuva", 0, .8, 35.4}, {"incursao_j_desce", .3, .8, POUSA}, {"incursao_j_pousa", POUSA, 1, 0}, {"incursao_j_trovao", POUSA + 1.6, .6, 0},
            {"incursao_i_olho", ROSTO + .2, .8, 0}, {"incursao_j_trovao2", DESCE - .2, .7, 0}, {"incursao_j_flutua", DESCE + .1, .7, CHAO}, {"incursao_j_pousa", CHAO, .5, 0}, {"kakashi_puf", ABRE + .25, 1, 0},
            {"gaara_solta", ABRE + .4, .5, 0}, {"pain_shinra_carga", FORCA - .4, .6, FORCA + .5}, {"incursao_j_shinra", FORCA + .4, .9, 0}, {"incursao_j_trovao", FORCA + 2, .6, 0}};
    private static final double[][] FALAS = {{POUSA + 1.1, TORRE - .2}, {TORRE + .8, ROSTO - .1}, {ROSTO + .3, DESCE - .2}, {MESTRE + .3, FALA - .2}, {FALA + .2, ABRE - .2}, {ABRE + .3, FORCA - .1}, {TITULO + .5, 35.6}};
    private static final int[] CORES = {0xFFC36B, 0xC9A6FF, 0xC9A6FF, 0xFFC36B, 0xC9A6FF, 0xFFC36B, 0xC9A6FF};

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
