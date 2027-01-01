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

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.FreezaSobreFolha;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Nave;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// "Freeza sobre a Folha": a shadow goes over the village. The ship of Namek comes down through the crack until it covers the square, and who
// stands on it already has a finger pointed down. Two jump up to it; Gohan stays for the street.
final class CenaFreeza extends Cena {
    private static final double RASGA = 3.2, SOMBRA = 4.4, PARA = 10.6, DEDO = 12.4, GOHAN = 17, KAKA = 20.4, PULA = 24, CHEGA = 26.4, TITULO = 30.4;
    private static final int CHAO = -FreezaSobreFolha.ALTO;
    private static final float[] TOM = {1.05f, .66f, 1.3f}, PO_E = {.34f, .30f, .26f}, PO_C = {.78f, .72f, .62f};
    private static final double[][] TURMA = {{.5, 8}, {2.5, 9.2}, {4.3, 8.6}, {3.4, 11}}, CIMA = {{-9, 24}, {-11, 26}, {-12, 22}, {-14, 25}};
    private final List<double[]> po = new ArrayList<>();
    private NkMalha nave;

    CenaFreeza(Palco p, ClientLevel level, double fim) {
        super("freeza", p, level, fim);
        Random q = new Random(3);
        for (int i = 0; i < 120; i++) {
            double a = r(q) * 6.283, d = 4 + r(q) * 22, v = 5 + r(q) * 5;
            po.add(new double[] {em(.5 + Math.cos(a) * d, 0, .5).x, baixo(0, 0).y + .2, em(0, 0, .5 + Math.sin(a) * d).z, .5 + r(q), Math.cos(a) * v, .4 + r(q), Math.sin(a) * v, SOMBRA + 3.6 + r(q) * 2.4, 1.4 + r(q), r(q), 2.6, 0});
        }
    }

    @Override
    public void close() {
        super.close();
        if (nave != null) {
            nave.close();
        }
    }

    @Override
    double racha() {
        return RASGA;
    }

    @Override
    Vec3 furo() {
        return em(.5, 78, -60);
    }

    @Override
    double escala() {
        return .9;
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
        return .7 * super.escuro(t);
    }

    @Override
    double tremor(double t) {
        double x = .002 + .02 * su((t - SOMBRA) / 1.5) * (1 - su((t - PARA) / 1.5)) + (t > CHEGA ? .05 * Math.exp(-(t - CHEGA) * 5) : 0);
        return x;
    }

    // ---------------------------------------------------------------- who is where

    // On the village's ground.
    private Vec3 baixo(double x, double z) {
        return p.pe(level, x, z, p.o.getY() + CHAO, 7);
    }

    // On the hull as it will stand: its disc is round and the same on every side.
    private Vec3 casco(double x, double z) {
        double d = Math.hypot(x, z), y = 24;
        int cx = (int) Math.floor(x), cz = (int) Math.floor(z);
        Map<BlockPos, BlockState> m = Nave.blocos();
        for (int i = 31; i >= 0; i--) {
            if (m.containsKey(new BlockPos(cx, i, cz))) {
                y = i;
                break;
            }
        }
        return em(x, FreezaSobreFolha.CASCO + y + 1, z);
    }

    private Vec3 eu() {
        return baixo(TURMA[0][0], TURMA[0][1]);
    }

    private Vec3 kakashi(double t) {
        return sobe(baixo(-2, 7), casco(-7, 27), t, 0);
    }

    private Vec3 gohan() {
        return baixo(.5, 3);
    }

    private static Vec3 sobe(Vec3 a, Vec3 c, double t, double atraso) {
        double u = cl((t - PULA - .5 - atraso) / (CHEGA - PULA - .6));
        // past the edge of the disc and over it
        Vec3 meio = new Vec3(mx(a.x, c.x, .7), c.y + 9, c.z + 34);
        return u <= 0 ? a : u >= 1 ? c : a.scale((1 - u) * (1 - u)).add(meio.scale(2 * u * (1 - u))).add(c.scale(u * u));
    }

    // How far the ship still is from where it stops.
    private Vec3 falta(double t) {
        double k = 1 - lento((t - SOMBRA) / (PARA - SOMBRA));
        return new Vec3(0, 92 * k, -58 * k * k);
    }

    private Vec3 freeza(double t) {
        double k = lento((t - PULA) / 1.6);
        return casco(.5, 31).lerp(casco(9, 24), k).add(falta(t));
    }

    private Vec3 foco(double t) {
        return t < SOMBRA - .8 ? kakashi(t).add(0, 1.4, 0) : t < PARA ? em(.5, mx(50, -18, su((t - SOMBRA) / 5)), -14) : t < GOHAN ? freeza(t) : t < KAKA ? gohan().add(0, 1.4, 0) : t < PULA ? kakashi(t).add(0, 1.4, 0) : freeza(t).add(0, 1.4, 0);
    }

    private Corpo jogador(double t, int i) {
        Vec3 a = baixo(TURMA[i % 4][0], TURMA[i % 4][1]), at = sobe(a, casco(CIMA[i % 4][0], CIMA[i % 4][1]), t, .1 + i * .08);
        NkPose q = NkPose.mescla(NkPose.mescla(PE, ESC, su((t - PULA) / .3)), VOO, su((t - PULA - .5) / .2));
        q = NkPose.mescla(NkPose.mescla(q, ESC, su((t - CHEGA + .05) / .12)), LUTA, su((t - CHEGA - .7) / .5));
        return olhando(q, at, foco(t), t > PULA + .6 ? rumo(at, freeza(t)) : vira(a, t, this::foco, SOMBRA - .8, GOHAN, KAKA));
    }

    private Corpo kakashiC(double t) {
        Vec3 a = baixo(-2, 7), at = kakashi(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < SOMBRA - .8 ? eu().add(0, 1.4, 0) : q > KAKA && q < KAKA + 1.8 ? gohan().add(0, 1.4, 0) : q >= KAKA + 1.8 && q < PULA ? eu().add(0, 1.4, 0) : foco(Math.min(q, GOHAN - .1));
        NkPose q = NkPose.mescla(NkPose.mescla(CALMO, ESC, su((t - PULA) / .3)), VOO, su((t - PULA - .4) / .2));
        q = NkPose.mescla(NkPose.mescla(q, ESC, su((t - CHEGA - .05) / .12)), LUTA, su((t - CHEGA - .8) / .5));
        return olhando(q, at, t > PULA ? freeza(t).add(0, 1.4, 0) : f.apply(t), t > PULA + .5 ? rumo(at, freeza(t)) : vira(a, t, f, SOMBRA - .8, KAKA, KAKA + 1.8));
    }

    private Corpo gohanC(double t) {
        Vec3 at = gohan();
        java.util.function.DoubleFunction<Vec3> f = q -> q < SOMBRA - .8 ? eu().add(0, 1.4, 0) : q > KAKA + .3 && q < PULA ? kakashi(q).add(0, 1.4, 0) : freeza(Math.max(q, PARA)).add(0, -2, 0);
        return olhando(NkPose.mescla(PE, LUTA, su((t - GOHAN - .4) / .5)), at, f.apply(t), vira(at, t, f, SOMBRA - .8, KAKA + .3));
    }

    private Corpo freezaC(double t) {
        Vec3 at = freeza(t);
        java.util.function.DoubleFunction<Vec3> f = q -> q < CHEGA - .3 ? eu().add(0, 1, 0) : casco(-9, 24).add(0, 1.4, 0);
        NkPose q = NkPose.mescla(CRUZA, APONTA, su((t - DEDO - 1.2) / .5) * (1 - su((t - CHEGA + .3) / .5)));
        Corpo c = olhando(NkPose.mescla(q, CALMO, su((t - CHEGA + .3) / .5)), at, f.apply(t), t < PULA ? 0 : vira(at, t, x -> x < CHEGA - .3 ? at.add(0, 0, 5) : f.apply(x), CHEGA - .3));
        return c;
    }

    private void nave(Vec3 mais) {
        if (nave == null) {
            Map<BlockPos, BlockState> m = Nave.blocos();
            int luz = LightTexture.pack(5, 14);
            nave = NkMalha.faz(new ArrayList<>(m.keySet()), m::get, b -> luz, false);
        }
        Vec3 o = em(0, FreezaSobreFolha.CASCO, 0).add(mais);
        // a hair bigger than the real one that is being put in its place at the end, so the two never fight for a pixel
        float e = 1.0012f;
        nave.desenha(new Matrix4f().translation((float) (o.x - cam.x), (float) (o.y - cam.y), (float) (o.z - cam.z)).scale(e, e, e));
    }

    @Override
    void corpos(double t) {
        turma(i -> jogador(t, i));
        desenha(boneco("kakashi", ModEntities.KAKASHI), kakashiC(t));
        desenha(boneco("gohan", ModEntities.NPC_GOHAN), gohanC(t));
        if (t > SOMBRA - .5) {
            nave(falta(t));
        }
        if (t > PARA - 2) {
            desenha(boneco("freeza", ModEntities.FREEZA), freezaC(t));
        }
    }

    // It goes the way it came, with him.
    @Override
    void corposNaLuta(double f) {
        if (fase() != Fase.FIM) {
            return;
        }
        double u = Math.pow(cl((f - .5) / 4.2), 2.2);
        if (u < 1) {
            nave(new Vec3(0, 92 * u, -58 * u));
        }
    }

    // ---------------------------------------------------------------- cameras

    @Override
    Plano plano(double t) {
        Vec3 k = kakashi(t), g = gohan(), f = freeza(t);
        if (t < SOMBRA - .6) {
            return entre(em(5, CHAO + 1.1, 14), em(3.8, CHAO + 1.5, 13), em(-.4, CHAO + 2, 2), em(-.4, CHAO + 2.4, 0), lento(t / 3.8), 60, 54);
        }
        if (t < PARA - 2) {
            return entre(em(3.4, CHAO + 1, 17), em(2, CHAO + 1.4, 15.4), em(0, CHAO + 40, -34), em(0, CHAO + 46, -10), lento((t - SOMBRA + .6) / 4.8), 74, 82);
        }
        if (t < DEDO) {
            return entre(em(46, CHAO + 20, 62), em(40, CHAO + 24, 70), em(0, CHAO + 36, 0), em(0, CHAO + 42, 0), lento((t - PARA + 2) / 3.8), 66, 62);
        }
        if (t < GOHAN) {
            return entre(f.add(2, .9, 3.4), f.add(1.3, 1.1, 2.5), f.add(0, 1.2, 0), f.add(0, 1.35, 0), lento((t - DEDO) / 4.6), 48, 42);
        }
        if (t < KAKA) {
            return entre(g.add(1.7, .8, 2.9), g.add(1.2, 1.1, 2.1), g.add(0, 1.3, 0), g.add(0, 1.45, 0), lento((t - GOHAN) / 3.4), 50, 43);
        }
        if (t < PULA) {
            return entre(k.add(2.1, 1, -1.7), k.add(1.7, 1.35, -1.4), k.add(-.1, 1.35, 0), k.add(0, 1.52, 0), lento((t - KAKA) / 3.6), 52, 46);
        }
        if (t < CHEGA - .3) {
            return entre(em(7, CHAO + 1.4, 18), em(8, CHAO + 4, 22), k.add(1, 1.5, 0), k.add(1, 1.5, 0), lento((t - PULA) / 2), 66, 60);
        }
        if (t < TITULO) {
            if (t > CHEGA + 1.5) {
                return entre(f.add(-2.9, .7, 2), f.add(-2.2, 1, 1.5), f.add(0, 1.15, 0), f.add(0, 1.3, 0), lento((t - CHEGA - 1.5) / 2.6), 50, 43);
            }
            Vec3 c = casco(-9, 24);
            return entre(c.add(-4.4, 2.6, 3.4), c.add(-3.6, 2.2, 2.6), c.add(9, 1.2, -.6), c.add(12, 1.3, -.4), lento((t - CHEGA + .3) / 4), 58, 46);
        }
        return entre(em(-20, 9, 44), em(-34, 18, 62), em(0, 1, 20), em(0, -8, 8), lento((t - TITULO) / 3.5), 62, 72);
    }

    // ---------------------------------------------------------------- light and dust

    @Override
    void efeitos(double t) {
        poeira(po, cam, t, .8, PO_E, PO_C);
        double k = su((t - DEDO - 1.8) / 1) * (1 - su((t - CHEGA + .2) / .4));
        if (k > .01) {
            Corpo c = freezaC(t);
            Vec3 f = new Vec3(Math.sin(c.yaw), 0, Math.cos(c.yaw)), l = new Vec3(-f.z, 0, f.x), dedo = new Vec3(c.x, c.y + 1.02, c.z).add(f.scale(.78)).add(l.scale(.25));
            brilho(dedo, .42, cam, .75 * k, .18 * k, .55 * k, 2.2);
            brilho(dedo, .14, cam, k, .7 * k, .95 * k, 1.2);
        }
    }

    @Override
    void naLuta(double f) {
        double agora = level.getGameTime() + partial;
        for (Estilhaco e : estilhacos) {
            double q = (agora - e.quando()) / 20;
            if (e.tipo() != FreezaSobreFolha.BOLA || q > 4) {
                continue;
            }
            // down past the edge of the hull, and struck away to the side
            Vec3 alvo = baixo(.5, 6).add(0, 3, 0), lado = em(140, 30, 110), at;
            if (q < 1.3) {
                double u = q / 1.3;
                Vec3 meio = new Vec3(mx(e.onde().x, alvo.x, .4), e.onde().y + 4, p.em(0, 0, 50).z);
                at = e.onde().add(0, 2, 0).scale((1 - u) * (1 - u)).add(meio.scale(2 * u * (1 - u))).add(alvo.scale(u * u));
            } else {
                at = alvo.lerp(lado, Math.min(1, (q - 1.3) / 1.3));
            }
            if (q < 2.6) {
                brilho(at, 5, cam, .55, .10, .30, 2.4);
                brilho(at, 2.2, cam, 1, .55, .70, .9);
            } else {
                double k = Math.exp(-(q - 2.6) * 2.4);
                brilho(lado, 10 + 46 * (1 - k), cam, k, .6 * k, .7 * k, 1.6);
            }
            if (q > 1.3 && q < 2.4) {
                onda(alvo, 2 + 26 * (1 - Math.exp(-(q - 1.3) * 3)), cam, .9 * Math.exp(-(q - 1.3) * 3));
            }
        }
    }

    // ---------------------------------------------------------------- sound and lines

    private static final Object[][] SONS = {{"incursao_n_vento", 0, .5, 5}, {"incursao_j_racha", RASGA, 1, 0}, {"incursao_j_buraco", RASGA + .5, .7, 9}, {"incursao_j_nave", SOMBRA, 1, 13.4}, {"incursao_j_arrasta", SOMBRA + 1, .5, PARA},
            {"freeza_nova_carga", DEDO + 1.4, .6, GOHAN}, {"incursao_j_voa", PULA + .45, 1, 0}, {"incursao_j_voa", PULA + .6, .8, 0}, {"incursao_j_pousa", CHEGA - .05, .8, 0}, {"incursao_j_pousa", CHEGA + .05, .7, 0}, {"incursao_n_vento", CHEGA, .7, 33.6},
            {"incursao_j_trovao2", TITULO, .7, 0}};
    private static final double[][] FALAS = {{.5, SOMBRA - .9}, {DEDO + .4, GOHAN - .2}, {GOHAN + .2, KAKA - .1}, {KAKA + .2, PULA - .1}, {CHEGA + .5, TITULO - .1}, {TITULO + .5, 33.6}};
    private static final int[] CORES = {0xC9D6DE, 0xC79BFF, 0x9AD6FF, 0xC9D6DE, 0xC79BFF, 0xC79BFF};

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
