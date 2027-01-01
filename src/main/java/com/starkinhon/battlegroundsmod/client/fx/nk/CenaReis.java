// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.Arma;
import com.starkinhon.battlegroundsmod.universe.incursao.DoisReis;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// "Os dois reis": Sukuna falls out of the crack like somebody who comes home. Then the sky opens in gold, a sword as big as a house nails
// itself in the crater and the King of Heroes is standing on its hilt. Neither of them had seen the players yet.
final class CenaReis extends Cena {
    private static final double RASGA = 1.4, BATE = 4.6, SUK = 6.4, OURO = 10.4, CRAVA = 12.6, GIL = 14.4, REI = 19, CHOQUE = 23, OLHAM = 26.6, TITULO = 30.2;
    private static final float[] TOM = {1.5f, .62f, .34f}, PO_E = {.20f, .17f, .17f}, PO_C = {.52f, .44f, .40f};
    private static final double[][] TURMA = {{.5, 10}, {2.5, 11}, {-1.7, 11.2}, {4.3, 12.4}};
    // the sword he comes on: where its point goes in, climbing to -x and its hilt there
    private static final int[] ESPADA = {20, -7, 2};
    private final List<double[]> po = new ArrayList<>();
    private final Map<Integer, NkMalha> armas = new java.util.HashMap<>();
    private NkMalha lava;
    private int vistos;

    CenaReis(Palco p, ClientLevel level, double fim) {
        super("reis", p, level, fim);
        Random q = new Random(3);
        junta(q, sukunaFim(), BATE, 30, 4.5);
        junta(q, pe(ESPADA[0] - 1, ESPADA[1]), CRAVA, 40, 5);
        junta(q, pe(.5, -5), CHOQUE + .75, 30, 6);
    }

    private void junta(Random q, Vec3 at, double quando, int n, double v) {
        for (int i = 0; i < n; i++) {
            double a = r(q) * 6.283, f = v * (.5 + r(q));
            po.add(new double[] {at.x + Math.cos(a) * .5, at.y + .1 + r(q) * .3, at.z + Math.sin(a) * .5, .3 + r(q) * .6, Math.cos(a) * f, .5 + r(q), Math.sin(a) * f, quando, .8 + r(q) * .8, r(q), 2.2, 0});
        }
    }

    @Override
    public void close() {
        super.close();
        armas.values().forEach(NkMalha::close);
        if (lava != null) {
            lava.close();
        }
    }

    @Override
    double racha() {
        return RASGA;
    }

    @Override
    Vec3 furo() {
        return em(.5, 95, -58);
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
        double x = .002;
        for (double b : new double[] {BATE, CRAVA, CHOQUE + .75}) {
            x += t > b ? .09 * Math.exp(-(t - b) * 4) : 0;
        }
        return x + .012 * su((t - CHOQUE - 1) / .5) * (1 - su((t - TITULO) / 2));
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 sukunaFim() {
        return pe(-5.5, -5);
    }

    private Vec3 sukuna(double t) {
        Vec3 a = sukunaFim();
        double u = cl((t - RASGA - 1) / (BATE - RASGA - 1));
        Vec3 f = furo();
        return new Vec3(mx(f.x, a.x, u), mx(f.y - 6, a.y, u * u), mx(f.z, a.z, Math.sqrt(u)));
    }

    // up on the hilt, until they clash
    private Vec3 gilgamesh(double t) {
        Vec3 alto = em(ESPADA[0] - 18.5, 5, ESPADA[1] + .5), fim = pe(6.5, -5);
        if (t < CRAVA) {
            return alto.add(arma(t));
        }
        double u = cl((t - REI + .6) / .8);
        return alto.lerp(fim, u).add(0, 1.6 * Math.sin(Math.PI * u), 0);
    }

    // how far the sword still is from where it goes in
    private static Vec3 arma(double t) {
        double k = cl((CRAVA - t) / .9);
        return new Vec3(-26 * k, 34 * k, 0);
    }

    private Vec3 foco(double t) {
        return t < RASGA + 1 ? em(.5, 40, -50) : t < OURO ? sukuna(t).add(0, 1, 0) : t < REI ? gilgamesh(t).add(0, 1, 0) : t < CHOQUE ? sukuna(t).add(0, 1, 0) : em(.5, 3, -5);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        return olhando(NkPose.mescla(PE, LUTA, su((t - OLHAM - 1 - i * .1) / .5)), at, foco(t), vira(at, t, this::foco, OURO, REI, CHOQUE));
    }

    private Corpo sukunaC(double t) {
        Vec3 at = sukuna(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < OURO ? eu().add(0, 1.4, 0) : q < OLHAM ? gilgamesh(Math.max(q, CRAVA)).add(0, 1.5, 0) : eu().add(0, 1.4, 0);
        NkPose q = NkPose.mescla(NkPose.mescla(VOO, ESC, su((t - BATE) / .1)), CALMO, su((t - BATE - 1) / .6));
        q = NkPose.mescla(q, APONTA, su((t - CHOQUE - .1) / .3) * (1 - su((t - OLHAM + .6) / .5)));
        return olhando(q, at, f.apply(t), vira(at, t, f, OURO, OLHAM));
    }

    private Corpo gilgameshC(double t) {
        Vec3 at = gilgamesh(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < OLHAM ? sukuna(q).add(0, 1, 0) : eu().add(0, 1.4, 0);
        NkPose q = NkPose.mescla(CRUZA, VOO, su((t - REI + .6) / .2) * (1 - su((t - REI - .2) / .3)));
        q = NkPose.mescla(q, MAO_, su((t - CHOQUE) / .35) * (1 - su((t - OLHAM + .6) / .5)));
        return olhando(q, at, f.apply(t), vira(at, t, f, OLHAM));
    }

    private NkMalha espada(int giro) {
        return armas.computeIfAbsent(giro & 3, g -> {
            Map<BlockPos, BlockState> m = Arma.blocos(g);
            int luz = LightTexture.pack(8, 13);
            return NkMalha.faz(new ArrayList<>(m.keySet()), m::get, b -> luz, false);
        });
    }

    private void espada(Vec3 at, int giro) {
        espada(giro).desenha(new Matrix4f().translation((float) (at.x - cam.x), (float) (at.y - cam.y), (float) (at.z - cam.z)));
    }

    private void lago(double alto) {
        if (lava == null) {
            lava = NkMalha.lava(61);
        }
        Vec3 o = em(0, alto, 0);
        lava.desenha(new Matrix4f().translation((float) (Math.floor(o.x) - cam.x), (float) (o.y - cam.y), (float) (Math.floor(o.z) - cam.z)));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        if (t > RASGA + 1) {
            desenha(boneco("sukuna", ModEntities.SUKUNA), sukunaC(t));
        }
        if (t > CRAVA - .9) {
            desenha(boneco("gilgamesh", ModEntities.GILGAMESH), gilgameshC(t));
            espada(Vec3.atLowerCornerOf(p.bloco(ESPADA[0], p.o.getY(), ESPADA[1])).add(arma(t)), ESPADA[2] + p.rot);
        }
        // the volcano answers
        if (t > CHOQUE + 1) {
            lago(mx(DoisReis.FUNDO, -5.5, lento((t - CHOQUE - 1) / 6)));
        }
    }

    @Override
    void corposNaLuta(double f) {
        double agora = level.getGameTime() + partial, alto = -99;
        for (Estilhaco e : estilhacos) {
            double q = agora - e.quando();
            if (e.tipo() == DoisReis.LAVA) {
                alto = DoisReis.altura(q / 20);
            } else if (q < DoisReis.QUEDA + 2) {
                double k = Math.max(0, 1 - q / DoisReis.QUEDA);
                int g = (int) e.yaw() & 3;
                double x = g == 0 ? 1 : g == 2 ? -1 : 0, z = g == 1 ? 1 : g == 3 ? -1 : 0;
                espada(e.onde().add(x * 30 * k, 40 * k, z * 30 * k), g);
            }
        }
        if (fase() == Fase.FIM) {
            alto = mx(Math.max(alto, DoisReis.FUNDO), DoisReis.FUNDO, su(f / 3));
        }
        if (alto > DoisReis.FUNDO + .15) {
            lago(alto);
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 u = sukuna(t), g = gilgamesh(t);
        if (t < BATE - .5) {
            return entre(em(5, 1.1, 17), em(3.6, 1.5, 15.4), em(0, 9, -20), em(0, 30, -34), lento(t / 2.6), 64, 72);
        }
        if (t < SUK) {
            return entre(em(1, 1.2, 3.4), em(.2, 1.6, 2), em(-5.5, 3.4, -5), em(-5.5, 1.2, -5), lento((t - BATE + .5) / 1.2), 62, 56);
        }
        if (t < OURO) {
            return entre(u.add(1.6, .9, 3.2), u.add(1, 1.35, 2.2), u.add(0, 1.4, 0), u.add(0, 1.6, 0), lento((t - SUK) / 3.8), 48, 40);
        }
        if (t < GIL) {
            return entre(em(-3, 1.3, 7), em(-2, 1.8, 6), em(3, 20, -9), em(7, 4, -7), lento((t - OURO) / 2.1), 70, 62);
        }
        if (t < REI - .7) {
            return entre(g.add(-3.3, .8, 2.3), g.add(-2.4, 1.3, 1.6), g.add(0, 1.2, 0), g.add(0, 1.55, 0), lento((t - GIL) / 4), 50, 42);
        }
        if (t > REI + 1 && t < CHOQUE - .5) {
            return entre(u.add(2.3, 1.05, 1.8), u.add(1.7, 1.35, 1.3), u.add(0, 1.4, 0), u.add(0, 1.58, 0), lento((t - REI - 1) / 2.6), 48, 41);
        }
        if (t < CHOQUE) {
            return entre(em(.5, 1.4, 6), em(.5, 1.8, 4.2), em(.5, 1.7, -5), em(.5, 1.5, -5), lento((t - REI + .7) / 4), 78, 74);
        }
        if (t < OLHAM) {
            return entre(em(-3, 9, 14), em(-6, 19, 21), em(.5, 1, -4), em(.5, -2, -6), lento((t - CHOQUE - .4) / 3), 66, 74);
        }
        if (t < TITULO) {
            return entre(em(2.4, 1.2, 6.2), em(1.9, 1.5, 7), em(.4, 1.5, 10), em(.4, 1.6, 10), lento((t - OLHAM) / 3.4), 52, 46);
        }
        return entre(em(2.4, 1.8, 14.6), em(4, 4.6, 18.5), em(.5, 2, -4), em(.5, 2, -6), lento((t - TITULO) / 3.6), 68, 78);
    }

    // ---------------------------------------------------------------- gold and slashes

    // A gate of his treasury: a round sheet of gold rippling from its middle.
    private void porta(Vec3 at, Vec3 d, double raio, double k, double t) {
        if (k <= .01) {
            return;
        }
        soma();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Vec3 l = new Vec3(0, 1, 0).cross(d).normalize(), h = d.cross(l);
        for (int i = 0; i < 8; i++) {
            double u0 = i / 8., u1 = (i + 1) / 8.;
            for (int j = 0; j < 28; j++) {
                double a0 = j * 6.2832 / 28, a1 = (j + 1) * 6.2832 / 28;
                double[][] q = {{u0, a0}, {u1, a0}, {u1, a1}, {u0, a1}};
                for (double[] v : q) {
                    Vec3 p = at.add(l.scale(Math.cos(v[1]) * v[0] * raio * k)).add(h.scale(Math.sin(v[1]) * v[0] * raio * k)).subtract(cam);
                    double c = k * (.30 + .34 * Math.pow(.5 + .5 * Math.sin(v[0] * 17 - t * 7), 2)) * (1 - Math.pow(v[0], 5));
                    b.addVertex((float) p.x, (float) p.y, (float) p.z).setColor((float) c, (float) (c * .68), (float) (c * .20), 1);
                }
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    @Override
    void efeitos(double t) {
        poeira(po, cam, t, .7, PO_E, PO_C);
        // the gates: the big one the sword comes by, and the ones behind him
        if (t > OURO && t < CRAVA + 1.4) {
            Vec3 d = new Vec3(-26, 34, 0).normalize();
            porta(em(ESPADA[0] - 26, 42, ESPADA[1] + .5), d, 9, eo((t - OURO - .3) / .6, 3) * (1 - su((t - CRAVA - .5) / .7)), t);
        }
        double abre = su((t - GIL + 1) / .5) * (1 - su((t - OLHAM + .6) / .8));
        Random q = new Random(9);
        for (int i = 0; i < 7; i++) {
            Vec3 at = em(12 + r(q) * 9, 4 + r(q) * 8, -14 + r(q) * 12), alvo = sukuna(t).add(0, 1, 0);
            porta(at, alvo.subtract(at).normalize(), 1.5 + r(q), abre * su((t - GIL + 1 - i * .12) / .4), t + i);
            // what comes out of them when they clash
            double w = t - CHOQUE - .25 - i * .12;
            if (w > 0 && w < .5) {
                Vec3 m = at.lerp(em(-1 + i * .5, 1.5, -5), w / .5);
                cauda(m, alvo.subtract(at).normalize(), 3.5, .28, cam, .9);
            }
        }
        double c = t - CHOQUE - .7;
        if (c > 0 && c < 1.6) {
            Vec3 m = em(.5, 1.6, -5);
            brilho(m, 3.4, cam, 1 * Math.exp(-c * 3), .7 * Math.exp(-c * 3), .35 * Math.exp(-c * 3), 2);
            onda(m, 1 + 20 * (1 - Math.exp(-c * 2.4)), cam, .8 * Math.exp(-c * 2.4));
        }
    }

    @Override
    void naLuta(double f) {
        for (; vistos < estilhacos.size(); vistos++) {
            Estilhaco e = estilhacos.get(vistos);
            if (e.tipo() == DoisReis.ARMA) {
                junta(new Random(vistos), e.onde(), (e.quando() + DoisReis.QUEDA) / 20., 26, 4);
            }
        }
        poeira(po, cam, (level.getGameTime() + partial) / 20., .8, PO_E, PO_C);
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_j_arrasta", 0, .35, 9}, {"incursao_j_racha", RASGA, 1, 0}, {"incursao_j_buraco", RASGA + .5, .7, 8}, {"sukuna_cravada_crava", BATE, 1, 0}, {"incursao_j_pousa", BATE, 1, 0},
            {"gilgamesh_portal", OURO + .2, 1, 0}, {"gilgamesh_c_queda", CRAVA - 1, .9, 0}, {"gilgamesh_crava", CRAVA, 1, 0}, {"incursao_j_explode", CRAVA, .5, 0}, {"gilgamesh_portal", GIL - .8, .7, 0}, {"gilgamesh_pouso", REI + .2, .7, 0},
            {"gilgamesh_tiro", CHOQUE + .2, 1, 0}, {"sukuna_desm_rajada", CHOQUE + .25, 1, 0}, {"gilgamesh_acerta", CHOQUE + .7, 1, 0}, {"incursao_j_torre_cai", CHOQUE + 1, .8, 0}, {"incursao_j_arrasta", CHOQUE + 1.2, .7, 33.6}};
    private static final double[][] FALAS = {{SUK + .2, OURO - .2}, {GIL + .2, REI - .9}, {REI - .4, CHOQUE - .1}, {OLHAM + .3, TITULO - .1}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0xFF8A7A, 0xFFD84A, 0xFF8A7A, 0xFFD84A, 0xFFB347};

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
