// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.CemPontos;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// "Madara no Jogo do Abate": Maki explains the game, the sky cracks over the colony and somebody lands on the edge of the crater who likes the
// rules at once. One breath of fire takes every curse in sight; he keeps the points.
final class CenaJogo extends Cena {
    private static final double RASGA = 5, POUSA = 8.4, ROSTO = 9.8, FOGO = 15, JIRA = 20, MAKI = 23.6, CEM = 26.8, TITULO = 30.4;
    private static final float[] TOM = {1.5f, .52f, .44f}, PO_E = {.30f, .28f, .28f}, PO_C = {.70f, .66f, .62f}, FO_E = {1.1f, .30f, .06f}, FO_C = {2.2f, 1.25f, .42f};
    private static final double[][] TURMA = {{.5, 9}, {2.3, 10.4}, {.6, 11.6}, {-1.4, 11.2}}, BICHOS = {{-7, -13}, {4, -11}, {9, -16}, {-2, -18}, {-11, -7}};
    private final List<double[]> po = new ArrayList<>(), fogo = new ArrayList<>();
    private int vistos;

    CenaJogo(Palco p, ClientLevel level, double fim) {
        super("jogo", p, level, fim);
        Random q = new Random(3);
        for (int i = 0; i < 40; i++) {
            double a = r(q) * 6.283, v = 3 + r(q) * 4;
            Vec3 at = beira();
            po.add(new double[] {at.x + Math.cos(a) * .5, at.y + .2, at.z + Math.sin(a) * .5, .3 + r(q) * .6, Math.cos(a) * v, .5 + r(q), Math.sin(a) * v, POUSA, .9 + r(q) * .8, r(q), 2.2, 0});
        }
        // the fire goes out of his mouth and opens over the crater
        for (int i = 0; i < 760; i++) {
            // (each puff starts where the front of the fire is when it gets there: thin at his mouth, a wall over the floor)
            double longe = 1 + 30 * Math.pow(r(q), .8), lado = (r(q) - .5) * 1.25, u = longe / 31, quando = FOGO + 1.05 + longe / 24 + r(q) * 1.7;
            Vec3 b = beira();
            double chao = mx(b.y + 1.5, p.o.getY() + .6 + r(q) * 3.4, Math.min(1, u * 1.7));
            fogo.add(new double[] {b.x + lado * longe, chao, b.z + .6 + longe * (1 - lado * lado * .3), .3 + 2.1 * u + r(q) * .5, lado * 7, .4 + r(q) * 1.6, 9, quando, .7 + r(q) * .6, r(q), 2.2, 0});
        }
    }

    @Override
    double racha() {
        return RASGA;
    }

    @Override
    Vec3 furo() {
        return em(.5, 92, -70);
    }

    @Override
    float[] tom() {
        return TOM;
    }

    @Override
    double aberto(double t) {
        return fase() == Fase.CENA ? lento((t - racha() - .2) / 1.5) : super.aberto(t);
    }

    @Override
    double escuro(double t) {
        return .75 * super.escuro(t);
    }

    @Override
    double tremor(double t) {
        return .002 + (t > POUSA ? .06 * Math.exp(-(t - POUSA) * 4) : 0) + .03 * su((t - FOGO - 1) / .3) * (1 - su((t - FOGO - 3.4) / .8));
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 beira() {
        return p.pe(level, CemPontos.BEIRA[0], CemPontos.BEIRA[1], p.o.getY() + 6, 4);
    }

    private Vec3 maki() {
        return pe(-1.9, 7.6);
    }

    private Vec3 jiraiya() {
        return pe(3.2, 7.4);
    }

    private Vec3 madara(double t) {
        Vec3 a = beira(), f = furo();
        double u = cl((t - RASGA - 1.4) / (POUSA - RASGA - 1.4));
        return new Vec3(mx(f.x, a.x, u), mx(f.y - 6, a.y, u * u), mx(f.z, a.z, Math.sqrt(u)));
    }

    private Vec3 foco(double t) {
        return t < RASGA - .4 ? maki().add(0, 1.4, 0) : t < RASGA + 1.4 ? em(.5, 60, -60) : madara(t).add(0, 1.4, 0);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        return olhando(NkPose.mescla(PE, LUTA, su((t - FOGO - 1.2 - i * .1) / .5)), at, foco(t), vira(at, t, this::foco, RASGA - .4));
    }

    private Corpo makiC(double t) {
        Vec3 at = maki();
        java.util.function.DoubleFunction<Vec3> f = q -> q < RASGA - .4 || q > MAKI && q < CEM ? eu().add(0, 1.4, 0) : foco(Math.max(q, RASGA));
        NkPose q = NkPose.mescla(CRUZA, LUTA, su((t - FOGO - 1.1) / .4) * (1 - su((t - MAKI + .2) / .5)));
        q = NkPose.mescla(q, LUTA, su((t - CEM + .4) / .5));
        return olhando(q, at, f.apply(t), vira(at, t, f, RASGA - .4, MAKI, CEM));
    }

    private Corpo jiraiyaC(double t) {
        Vec3 at = jiraiya();
        java.util.function.DoubleFunction<Vec3> f = q -> q < RASGA - .4 ? maki().add(0, 1.4, 0) : foco(q);
        NkPose q = NkPose.mescla(CALMO, CRUZA, su((t - JIRA + .6) / .5));
        return olhando(NkPose.mescla(q, LUTA, su((t - CEM + .2) / .5)), at, f.apply(t), vira(at, t, f, RASGA - .4));
    }

    private Corpo madaraC(double t) {
        Vec3 at = madara(t);
        NkPose q = NkPose.mescla(NkPose.mescla(VOO, ESC, su((t - POUSA) / .1)), CRUZA, su((t - POUSA - .7) / .5));
        q = NkPose.mescla(q, SELO, su((t - FOGO - .1) / .3) * (1 - su((t - FOGO - 3.6) / .6)));
        q = NkPose.mescla(q, CALMO, su((t - FOGO - 3.6) / .6));
        q = NkPose.mescla(q, APONTA, su((t - CEM - .3) / .5) * (1 - su((t - TITULO) / .6)));
        return olhando(q, at, eu().add(0, 1.2, 0), rumo(at, eu()));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("maki", ModEntities.NPC_MAKI), makiC(t));
        desenha(boneco("jiraiya", ModEntities.NPC_JIRAIYA), jiraiyaC(t));
        for (int i = 0; i < BICHOS.length && t < FOGO + 1.8 + i * .1; i++) {
            Vec3 a = pe(BICHOS[i][0], BICHOS[i][1]), at = a.add(0, 0, cl((t - 3) / 12) * 3.5);
            desenha(boneco("bicho" + i, i == 1 ? ModEntities.MALDICAO_GRAU2 : ModEntities.MALDICAO_MENOR), olhando(anda(t * .9 + i * .3, 1.8), at, eu().add(0, .8, 0), rumo(at, eu())));
        }
        if (t > RASGA + 1.3) {
            desenha(boneco("madara", ModEntities.MADARA), madaraC(t));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 m = madara(t), k = maki(), j = jiraiya();
        if (t < RASGA - .3) {
            return entre(em(3.6, 1.1, 12.6), em(2.6, 1.5, 11.6), em(-1.4, 1.5, 6), em(-1.6, 1.7, 5), lento(t / 4.7), 60, 52);
        }
        if (t < ROSTO) {
            return entre(em(3.6, 1, 15.6), em(2.6, 1.5, 14), em(.5, 34, -50), em(.5, 8, -35), lento((t - RASGA - .8) / 2.6), 70, 56);
        }
        if (t < FOGO) {
            return entre(m.add(-2, .5, 3.6), m.add(-1.2, 1.1, 2.4), m.add(0, 1.4, 0), m.add(0, 1.6, 0), lento((t - ROSTO) / 5), 50, 40);
        }
        if (t < FOGO + 1) {
            return entre(m.add(1.3, 1.5, 2.3), m.add(1.1, 1.55, 2), m.add(0, 1.45, 0), m.add(0, 1.5, 0), t - FOGO, 44, 40);
        }
        if (t < JIRA) {
            return entre(em(13, 5.4, 6), em(17, 8.4, 9), em(0, 4, -24), em(0, 2.6, -14), lento((t - FOGO - 1) / 3.8), 66, 74);
        }
        if (t < MAKI) {
            return entre(j.add(1.7, 1.1, -3), j.add(1.2, 1.4, -2.2), j.add(0, 1.4, 0), j.add(0, 1.58, 0), lento((t - JIRA) / 3.5), 48, 41);
        }
        if (t < CEM) {
            return entre(k.add(-1.9, 1, 2.9), k.add(-1.3, 1.35, 2.2), k.add(0, 1.4, 0), k.add(0, 1.55, 0), lento((t - MAKI) / 3.2), 48, 41);
        }
        if (t < TITULO) {
            return entre(m.add(1.8, .3, 3.8), m.add(1.1, .9, 2.8), m.add(0, 1.3, 0), m.add(0, 1.5, 0), lento((t - CEM) / 3.5), 50, 43);
        }
        return entre(m.add(1.3, 2.1, -3), m.add(1.9, 3.1, -4.6), em(.5, 1.5, 4), em(.5, 2.4, 2), lento((t - TITULO) / 3.5), 50, 58);
    }

    // ---------------------------------------------------------------- fire, spear, oil

    @Override
    void efeitos(double t) {
        poeira(po, cam, t, .8, PO_E, PO_C);
        if (t > FOGO + 1 && t < JIRA + .8) {
            poeira(fogo, cam, t, 1, FO_E, FO_C);
            double k = su((t - FOGO - 1) / .3) * (1 - su((t - FOGO - 3.2) / .6));
            Vec3 b = beira().add(0, 1.5, .9);
            brilho(b, 2.2, cam, 1.0 * k, .5 * k, .16 * k, 2);
            brilho(em(.5, 2, -18), 20, cam, .42 * k, .16 * k, .04 * k, 2.2);
        }
    }

    @Override
    void naLuta(double f) {
        double agora = (level.getGameTime() + partial) / 20;
        for (; vistos < estilhacos.size(); vistos++) {
            Estilhaco e = estilhacos.get(vistos);
            if (e.tipo() == CemPontos.FOGO) {
                Random q = new Random(vistos);
                for (int i = 0; i < 46; i++) {
                    double a = r(q) * 6.283, v = 1 + r(q) * 3;
                    fogo.add(new double[] {e.onde().x, e.onde().y + .4, e.onde().z, .3 + r(q) * .5, Math.cos(a) * v, 1.5 + r(q) * 3, Math.sin(a) * v, e.quando() / 20., .7 + r(q) * .6, r(q), 2.4, 0});
                }
            }
        }
        if (fogo.size() > 1400) {
            fogo.subList(0, 600).clear();
        }
        fogo.removeIf(c -> agora - c[7] > 3);
        poeira(fogo, cam, agora, 1, FO_E, FO_C);
        BufferBuilder b = null;
        for (Estilhaco e : estilhacos) {
            double q = agora - e.quando() / 20.;
            if (e.tipo() == CemPontos.LANCA && q < 2.4) {
                // in from where Maki is, and it stays stuck for a moment
                Vec3 alvo = e.onde().add(0, .9, 0), de = maki(alvo.add(12, 8, 12)).add(0, 1.6, 0), d = alvo.subtract(de).normalize(), at = de.lerp(alvo, Math.min(1, q / .22));
                if (b == null) {
                    pinta = NkArte.pinta(cam, cam, -1, .9f, new float[] {.62f, .62f, .64f});
                    b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
                }
                Vec3 p = at.subtract(cam), c = p.subtract(d.scale(2.6)), g = p.subtract(d.scale(.5));
                GuardaChuva.vara(b, c.x, c.y, c.z, g.x, g.y, g.z, .06, new float[] {.34f, .16f, .14f});
                GuardaChuva.vara(b, g.x, g.y, g.z, p.x, p.y, p.z, .10, new float[] {.80f, .83f, .88f});
            }
        }
        if (b != null) {
            solta(b, pinta);
        }
        for (Estilhaco e : estilhacos) {
            double q = agora - e.quando() / 20.;
            if (e.tipo() == CemPontos.OLEO && q < 1.2) {
                onda(e.onde().add(0, 1, 0), .6 + 2.6 * q, cam, .7 * Math.exp(-q * 3));
            }
        }
    }

    private net.minecraft.client.renderer.ShaderInstance pinta;

    // Where Maki stands in the fight.
    private Vec3 maki(Vec3 senao) {
        for (int id : st.lutadores()) {
            Entity e = level.getEntity(id);
            if (e != null && e.getType() == ModEntities.NPC_MAKI.get()) {
                return e.getPosition(partial);
            }
        }
        return senao;
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .4, 6}, {"incursao_j_racha", RASGA, 1, 0}, {"incursao_j_buraco", RASGA + .5, .7, 10}, {"incursao_j_pousa", POUSA, 1, 0}, {"incursao_j_trovao", ROSTO, .5, 0},
            {"madara_katon_carga", FOGO + .1, .9, FOGO + 1.2}, {"madara_katon_lanca", FOGO + 1, 1, 0}, {"madara_katon_explode", FOGO + 1.9, .8, 0}, {"incursao_j_arrasta", JIRA, .3, CEM}, {"incursao_j_trovao2", TITULO, .7, 0}};
    private static final double[][] FALAS = {{.5, RASGA - .5}, {ROSTO + .2, FOGO - .2}, {FOGO + 2.6, JIRA - .1}, {JIRA + .2, MAKI - .1}, {MAKI + .2, CEM - .1}, {CEM + .2, TITULO - .1}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0x9ADBB0, 0xFF8A7A, 0xFF8A7A, 0xFFC36B, 0x9ADBB0, 0xFF8A7A, 0xFF6A4A};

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
