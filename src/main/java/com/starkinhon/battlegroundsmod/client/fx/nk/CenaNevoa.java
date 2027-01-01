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
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Navio;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;
import com.starkinhon.battlegroundsmod.universe.incursao.PonteNaNevoa;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// "A ponte na névoa": a horn where no ship should be. The crack opens low over the sea, a black ship comes out of it and lies beside the
// bridge, and the one on its deck finds the place to his taste. His men jump first, into the fog.
final class CenaNevoa extends Cena {
    private static final double RASGA = 4.4, CHEGA = 8, LADO = 12.2, BARBA = 14.6, KAKA = 19.4, PULAM = 23, MANDA = 26.2, TITULO = 30;
    private static final float[] TOM = {.80f, .66f, 1.35f}, PO_E = {.40f, .36f, .30f}, PO_C = {.82f, .76f, .66f};
    private static final double[][] TURMA = {{.5, .5}, {-1.6, -1.4}, {-1.8, 2}, {-3.6, .2}}, PIRATAS = {{7.5, -3}, {4, -3.5}, {-5, -3}, {-2.5, -4}};
    private final List<double[]> po = new ArrayList<>(), cacos = new ArrayList<>();
    private NkMalha navio;
    private int vistos;

    CenaNevoa(Palco p, ClientLevel level, double fim) {
        super("nevoa", p, level, fim);
    }

    @Override
    public void close() {
        super.close();
        if (navio != null) {
            navio.close();
        }
    }

    @Override
    double racha() {
        return RASGA;
    }

    @Override
    Vec3 furo() {
        return em(96, 20, 62);
    }

    @Override
    double escala() {
        return .5;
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
        return .55 * super.escuro(t);
    }

    @Override
    double tremor(double t) {
        double x = .002;
        for (Estilhaco e : estilhacos) {
            double q = (level.getGameTime() - e.quando() + partial) / 20;
            x = Math.max(x, .03 * Math.exp(-q * 2));
        }
        return x;
    }

    // While his men hunt nobody sees further than a few steps; when he comes, it opens.
    @Override
    double[] neblina() {
        if (fase() == Fase.CENA) {
            double t = naFase(), perto = su((t - PULAM - .6) / 2.6);
            return new double[] {mx(14, 2, perto), mx(150, 34, perto)};
        }
        double k = st.parte() == 0 ? 0 : st.parte() == 1 && fase() == Fase.LUTA ? su(naFase() / 3) : 1;
        return new double[] {mx(1.5, 16, k), mx(17, 110, k)};
    }

    // ---------------------------------------------------------------- who is where

    private Vec3 eu() {
        return pe(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 kakashi() {
        return pe(1.8, 2.4);
    }

    // The ship's middle, at the water: out of the crack and along the bridge, slower and slower.
    private Vec3 casco(double t) {
        double u = cl((t - RASGA - 1) / (LADO + 1.6 - RASGA - 1)), k = 1 - Math.pow(1 - u, 2.2);
        return em(mx(104, PonteNaNevoa.NAVIO_X, k), PonteNaNevoa.NAVIO_Y + .05 * Math.sin(t * 1.3) * (1 - k), mx(44, PonteNaNevoa.NAVIO_Z, 1 - Math.pow(1 - u, 3)));
    }

    // Where somebody on board is, from the ship's own middle (its bow is to -x, its stern castle as high as the bridge).
    private Vec3 bordo(double t, double x, double alto, double z) {
        return casco(t).add(x, Navio.CONVES + 1 + alto, z);
    }

    private Vec3 barba(double t) {
        return bordo(t, 15.5, Navio.CASTELO - Navio.CONVES, -2.5);
    }

    private Vec3 pirata(double t, int i) {
        Vec3 a = bordo(t, PIRATAS[i][0], 0, PIRATAS[i][1]);
        double u = cl((t - PULAM - .5 - i * .28) / 1.1);
        if (u <= 0) {
            return a;
        }
        Vec3 c = pe(PIRATAS[i][0] > 0 ? 9 + i * 3.5 : -4 - i * 3, -1 + i * 1.3);
        return a.lerp(c, u).add(0, 6.5 * Math.sin(Math.PI * u), 0);
    }

    private Vec3 foco(double t) {
        return t < RASGA - .6 ? em(30, 2, 1) : t < CHEGA ? em(80, 8, 50) : t < BARBA ? casco(t).add(0, 9, 0) : t < PULAM + .6 ? barba(t).add(0, 1, 0) : t < MANDA ? pirata(t, 0) : barba(t).add(0, 1, 0);
    }

    private Corpo jogador(double t, int i) {
        Vec3 at = pe(TURMA[i % 4][0], TURMA[i % 4][1]);
        return olhando(NkPose.mescla(PE, LUTA, su((t - PULAM + .4 - i * .1) / .5)), at, foco(t), vira(at, t, this::foco, RASGA - .6, CHEGA, BARBA));
    }

    private Corpo kakashiC(double t) {
        Vec3 at = kakashi();
        java.util.function.DoubleFunction<Vec3> f = q -> q < RASGA - .6 ? eu().add(0, 1.4, 0) : q > KAKA && q < KAKA + 1.9 ? eu().add(0, 1.5, 0) : foco(q);
        NkPose q = NkPose.mescla(CALMO, LUTA, su((t - PULAM + .6) / .5));
        return olhando(q, at, f.apply(t), vira(at, t, f, RASGA - .6, KAKA, KAKA + 1.9));
    }

    private Corpo barbaC(double t) {
        NkPose q = NkPose.mescla(CRUZA, IMPERA, su((t - BARBA - 1) / .5) * (1 - su((t - KAKA + .4) / .5)));
        q = NkPose.mescla(q, APONTA, su((t - MANDA - .2) / .4) * (1 - su((t - TITULO) / .5)));
        Vec3 at = barba(t);
        return olhando(q, at, eu().add(0, 1, 0), rumo(at, eu()));
    }

    private Corpo pirataC(double t, int i) {
        Vec3 at = pirata(t, i);
        double u = t - PULAM - .5 - i * .28;
        NkPose q = NkPose.mescla(NkPose.mescla(i % 2 == 0 ? PE : CRUZA, VOO, su((u + .1) / .2)), ESC, su((u - 1) / .15));
        return olhando(NkPose.mescla(q, LUTA, su((u - 1.5) / .4)), at, eu().add(0, 1, 0), rumo(at, eu()));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("kakashi", ModEntities.KAKASHI), kakashiC(t));
        if (t > RASGA + 1) {
            if (navio == null) {
                Map<BlockPos, BlockState> m = Navio.blocos();
                int luz = LightTexture.pack(4, 13);
                navio = NkMalha.faz(new ArrayList<>(m.keySet()), m::get, b -> luz, false);
            }
            Vec3 c = casco(t);
            navio.desenha(new Matrix4f().translation((float) (c.x - cam.x), (float) (c.y - cam.y), (float) (c.z - cam.z)));
            if (t > CHEGA - 1) {
                desenha(boneco("barba", ModEntities.BARBA_NEGRA), barbaC(t));
                for (int i = 0; i < PIRATAS.length; i++) {
                    desenha(boneco("pirata" + i, ModEntities.PIRATA), pirataC(t, i));
                }
            }
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 k = kakashi(), b = barba(t);
        if (t < RASGA) {
            return entre(em(7.5, .6, -2.4), em(6, 1.5, -1.8), em(.5, 1.5, 1.6), em(.6, 1.7, 1.4), lento(t / RASGA), 58, 50);
        }
        if (t < CHEGA) {
            return entre(em(-5, 3.4, -4), em(-3.6, 3, -2.6), em(60, 6, 42), em(60, 9, 42), lento((t - RASGA) / 3.6), 62, 54);
        }
        if (t < LADO) {
            return entre(em(-9, 1.7, -4.6), em(-12, 2.6, -5), casco(t).add(0, 9, 0), casco(t).add(0, 11, 0), lento((t - CHEGA) / 4.2), 62, 74);
        }
        if (t < BARBA) {
            return entre(em(-3.2, .7, -3.6), em(-2.6, 1.2, -2.8), b.add(0, 4, 0), b.add(0, 1.4, 0), lento((t - LADO) / 2.4), 64, 48);
        }
        if (t < KAKA) {
            return entre(b.add(-1.9, 1.1, -4), b.add(-1.2, 1.5, -2.9), b.add(0, 1.6, 0), b.add(0, 1.9, 0), lento((t - BARBA) / 4.6), 50, 42);
        }
        if (t < PULAM) {
            return entre(k.add(3, 1.1, 1.2), k.add(2.4, 1.4, .7), k.add(-.5, 1.4, -.5), k.add(-.4, 1.55, -.4), lento((t - KAKA) / 3.4), 50, 44);
        }
        if (t < MANDA) {
            return entre(em(-3.5, 1, -5.4), em(-5, 1.8, -5.6), em(1, 3, 12), em(2, 2.5, 3), lento((t - PULAM) / 3), 70, 66);
        }
        if (t < TITULO) {
            return entre(b.add(-2.2, 2, -3.2), b.add(-1.5, 2, -2.4), b.add(0, 1.6, 0), b.add(0, 1.85, 0), lento((t - MANDA) / 3.6), 50, 43);
        }
        return entre(em(-5.6, 2, -4.8), em(-9.6, 4.4, -5.6), em(3, 3, 8), em(4, 5.5, 14), lento((t - TITULO) / 4), 66, 76);
    }

    // ---------------------------------------------------------------- foam, pieces, dust

    @Override
    void efeitos(double t) {
        // the wake along the hull
        double v = cl((LADO + 1.6 - t) / 4);
        if (t > RASGA + 1 && v > 0) {
            Vec3 c = casco(t);
            Random q = new Random((long) (t * 12));
            for (int i = 0; i < 34; i++) {
                double l = (i & 1) == 0 ? -1 : 1, x = -19 + 38 * r(q);
                brilho(c.add(x, .9 + r(q) * .5, l * (5.5 + r(q) * 1.6)), .5 + r(q) * .6, cam, .20 * v, .23 * v, .26 * v, 1.4);
            }
        }
    }

    private static final float[][] TABUA = {{.42f, .32f, .22f}, {.34f, .26f, .18f}, {.52f, .50f, .47f}, {.30f, .29f, .28f}};

    @Override
    void naLuta(double f) {
        double agora = level.getGameTime() + partial;
        for (; vistos < estilhacos.size(); vistos++) {
            Estilhaco e = estilhacos.get(vistos);
            Random q = new Random(vistos * 31L + 5);
            boolean cai = e.tipo() == PonteNaNevoa.QUEDA;
            double t0 = e.quando() / 20.;
            for (int i = 0; cai && i < 20; i++) {
                cacos.add(new double[] {e.onde().x + r(q) - .5, e.onde().y - r(q) * 1.5, e.onde().z + (r(q) - .5) * 14, (r(q) - .5) * 2, r(q) * 1.5, (r(q) - .5) * 2, t0, .5 + r(q) * .9, (r(q) - .5) * 7, i % 4});
            }
            for (int i = 0; i < (cai ? 3 : 26); i++) {
                double a = r(q) * 6.283, v = cai ? 1 : 3.5;
                po.add(new double[] {e.onde().x + (cai ? 0 : Math.cos(a) * .5), e.onde().y, e.onde().z + (cai ? (r(q) - .5) * 12 : Math.sin(a) * .5), .5 + r(q) * .6, Math.cos(a) * v, .6 + r(q), Math.sin(a) * v, t0, 1 + r(q), r(q), 2.2, 0});
            }
        }
        double s = agora / 20;
        cacos.removeIf(c -> s - c[6] > 2.4);
        po.removeIf(c -> s - c[7] > 3);
        if (!cacos.isEmpty()) {
            var sh = NkArte.pinta(cam, cam, -1, .8f, new float[] {.6f, .6f, .62f});
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
            for (double[] c : cacos) {
                double q = s - c[6], y = c[1] + c[4] * q - 9 * q * q;
                if (q >= 0 && y > p.o.getY() - 12) {
                    cubo(b, c[0] + c[3] * q - cam.x, y - cam.y, c[2] + c[5] * q - cam.z, c[7], c[8] * q, TABUA[(int) c[9]]);
                }
            }
            solta(b, sh);
        }
        poeira(po, cam, s, .8, PO_E, PO_C);
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .7, 12}, {"incursao_n_apito", RASGA - 1, 1, 0}, {"incursao_j_racha", RASGA, .8, 0}, {"incursao_j_arrasta", CHEGA - .6, .5, LADO + 1.4}, {"incursao_n_apito", CHEGA + .4, 1, 0},
            {"incursao_j_trovao", BARBA - .3, .5, 0}, {"barbanegra_afunda", BARBA + .6, .8, KAKA}, {"incursao_n_vento", KAKA, .6, 33.4}, {"barbanegra_chao_pula", PULAM + .5, .8, 0}, {"incursao_j_pousa", PULAM + 1.6, .6, 0},
            {"incursao_j_pousa", PULAM + 2.1, .6, 0}, {"barbanegra_engole", MANDA + .2, .8, 0}, {"incursao_j_trovao2", TITULO, .7, 0}};
    private static final double[][] FALAS = {{.5, RASGA - .8}, {BARBA + .5, KAKA - .2}, {KAKA + .3, PULAM - .1}, {MANDA + .2, TITULO - .1}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0xC9D6DE, 0xB48CFF, 0xC9D6DE, 0xB48CFF, 0xB48CFF};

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
