// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;
import static com.starkinhon.battlegroundsmod.client.fx.nk.Poses.*;
import static com.starkinhon.battlegroundsmod.universe.namek.Ponto.*;

import java.util.Random;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// The turn of the fight in Namek (Stark 2027-01-01: the way out was only him vanishing): the crack pulls Pain back, with the rain and
// the ground he broke going up after him, it closes in jerks until nothing is left of it, and Freeza turns to the player.
// s: seconds since it began. The ground here is the one the fight left, holes and all.
final class Saida {
    // the rain stops in the air, he leaves the ground, goes through, the three pulls that close it, the cut to Freeza, he turns
    static final double PARA = 1.3, SOBE = 2.3, PASSA = 5.0, FECHA = 6.5, CORTE = 7.9, VIRA = 8.3;
    private static final double[] PUXOES = {5.25, 5.85, FECHA};
    private static final float[][] CORES = {{.27f, .56f, .62f}, {.62f, .55f, .50f}, {.56f, .46f, .44f}, {.62f, .55f, .50f}};
    private static final float[][] CEU = {{.55f, .5f, .75f}, {.30f, .34f, .48f}, {.20f, .23f, .33f}, {.85f, .82f, 1}};

    // name, second, volume, second it is cut
    static final Object[][] SONS = {{"j_buraco", 0., .4, FECHA}, {"j_chuva", 0., .22, PARA}, {"j_mao", 1.7, .6, PASSA}, {"j_flutua", SOBE, .5, 0.}, {"j_arrasta", SOBE, .45, 0.},
            {"j_voa", 3.3, .6, 0.}, {"j_trovao", PASSA - .05, .6, 0.}, {"j_vila", PASSA + .1, .5, 0.}, {"j_racha", PUXOES[0], .7, 0.}, {"j_racha", PUXOES[1], .85, 0.},
            {"j_racha", FECHA - .12, 1., 0.}, {"j_explode", FECHA, .9, 0.}, {"j_trovao2", FECHA + .35, .55, 0.}, {"n_vento", FECHA + .8, .45, 0.}, {"i_olho", VIRA + .1, .35, 0.}};
    static final double[][] FALAS = {{.5, 2.9}, {VIRA + .35, SAIDA - .1}};
    static final String[] TEXTOS = {"fala.soulsbattlegrounds.pain.incursao_volta", "fala.soulsbattlegrounds.freeza.incursao_trai"};

    private Saida() {
    }

    static double piso(double x, double z) {
        var level = Minecraft.getInstance().level;
        double c = chao(x, z);
        return level == null ? c : Math.max(c - 30, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)));
    }

    // never under the edge of a hole
    private static Vec3 livre(double x, double y, double z) {
        double c = y;
        for (int i = -1; i <= 1; i++) {
            for (int k = -1; k <= 1; k++) {
                c = Math.max(c, piso(x + i * .6, z + k * .6) + .35);
            }
        }
        return new Vec3(x, c, z);
    }

    // ---- the crack

    // It opens a little more to take him in, and shuts in three pulls.
    static double aberto(double s) {
        double k = .38 + .16 * lento((s - 1.5) / 3) + .012 * Math.sin(s * 9) * su((s - 1.5) / 2);
        k *= 1 - .34 * puxa(s, 0);
        k *= 1 - .48 * puxa(s, 1);
        return k * (1 - puxa(s, 2));
    }

    private static double puxa(double s, int i) {
        double u = cl((s - PUXOES[i] + .22) / .24);
        return u * u * u;
    }

    // the village on the other side goes back up with each pull, or it would hang out of what is left of the hole
    static double vila(double s) {
        return 30 * puxa(s, 0) + 42 * puxa(s, 1) + 60 * puxa(s, 2);
    }

    static double corre(double s) {
        return s < PUXOES[0] ? .3 : s < FECHA ? .3 + .6 * su((s - PUXOES[0]) / .5) : .9 * (1 - lento((s - FECHA) / .55));
    }

    static double escuro(double s) {
        return 1 - .75 * su((s - FECHA - .1) / 1.5);
    }

    static double raio(double s) {
        double r = 0;
        for (double q : new double[] {2.35, PASSA, PUXOES[0], PUXOES[1], FECHA}) {
            r = Math.max(r, s > q ? Math.exp(-(s - q) * 7) * (q == FECHA ? 1.3 : .8) : 0);
        }
        return r;
    }

    // The rain's own clock: it falls slower, stands in the air and goes up.
    static double chuva(double s) {
        double a = .7, b = 1.5, t = s < a ? s : s < b ? a + (s - a) - (s - a) * (s - a) / (2 * (b - a)) : a + (b - a) / 2;
        return 400 + t - (s > b + .2 ? 1.1 * (s - b - .2) * (s - b - .2) : 0);
    }

    // ---- the bodies

    private static Vec3 pe() {
        return new Vec3(PX, piso(PX, PZ), PZ);
    }

    private static Vec3 pain(double s) {
        Vec3 a = pe(), b = rasgo().add(0, 6, 0);
        double f = su((s - SOBE) / 1.1) * 1.5, u = cl((s - SOBE - .7) / (PASSA - SOBE - .7)), k = u * u * u;
        return new Vec3(mx(a.x, b.x, k), a.y + f + (b.y - a.y - f) * k, mx(a.z, b.z, k));
    }

    private static double rumo(Vec3 de, Vec3 para) {
        return Math.atan2(para.x - de.x, para.z - de.z);
    }

    static Corpo corpoPain(double s) {
        Vec3 p = pain(s), h = lugar(0);
        double so = su((s - SOBE + .1) / .5), puxado = su((s - SOBE - .8) / .7);
        NkPose q = NkPose.mescla(NkPose.mescla(PE, VOO, so), CRUCIFICA, puxado * .55);
        q.lean -= (float) (16 * puxado);
        Corpo c = corpo(q, p.x, p.y, p.z, rumo(pe(), h), -.35 * puxado, 0, .1 - .75 * su((s - 1.2) / .6) * (1 - so) - .1 * so);
        c.some = s >= PASSA;
        return c;
    }

    // In the air, a little over the ground the player is on: there may be a hole under him.
    private static Vec3 freeza(double s) {
        Vec3 h = lugar(0);
        return new Vec3(VX, Math.max(piso(VX, VZ), piso(h.x, h.z)) + .9 + .05 * Math.sin(s * 2.2), VZ);
    }

    static Corpo corpoFreeza(double s) {
        Vec3 f = freeza(s), h = lugar(0);
        double vi = lento((s - VIRA) / .75), ab = su((s - CORTE - .1) / .5), ceu = rumo(f, rasgo()), eu = rumo(f, h);
        NkPose p = NkPose.mescla(VOO.braco(-62, -24, 58, -30), IMPERA, su((s - VIRA - .8) / .5) * .8);
        return corpo(p, f.x, f.y, f.z, ang(ceu, eu, vi), 0, .5 * su((s - VIRA + .1) / .3) * (1 - vi) * Math.signum(dg(eu, ceu)), -.6 * (1 - ab) + .06);
    }

    static Corpo corpoJogador(double s, int i) {
        Vec3 l = lugar(i);
        double y = piso(l.x, l.z), a = rumo(l, pe()), b = rumo(l, new Vec3(VX, 0, VZ));
        double olha = su((s - SOBE - .2) / .9) * (1 - su((s - CORTE) / .4));
        return corpo(NkPose.mescla(PE, LUTA, su((s - VIRA - 1) / .4)), l.x, y, l.z, ang(a, b, su((s - CORTE + .3) / .3)), 0, 0, -.6 * olha);
    }

    // ---- the camera

    static Plano plano(double s) {
        Vec3 p = pe(), h = lugar(0);
        if (s < 2.05) {
            double a = rumo(p, h), u = lento(s / 2.2), d = mx(4.6, 3.3, u), l = mx(1.3, .9, u);
            Vec3 c = livre(p.x + Math.sin(a) * d + Math.cos(a) * l, p.y + 1.35, p.z + Math.cos(a) * d - Math.sin(a) * l);
            return new Plano(c, p.add(0, mx(1.3, 1.55, u), 0), mx(46, 42, u));
        }
        if (s < CORTE) {
            // behind him, low: he goes up over the whole sky of the crack
            Vec3 r = rasgo();
            double a = rumo(r, p);
            Vec3 c = livre(p.x + Math.sin(a) * 6.4 + Math.cos(a) * 1.6, p.y + .7, p.z + Math.cos(a) * 6.4 - Math.sin(a) * 1.6);
            Vec3 alvo = li(pain(Math.min(s, PASSA)).add(0, 1.1, 0), r, su((s - 3.9) / 1.1));
            double fov = mx(mx(62, 56, lento((s - 2) / 2.4)), 64, su((s - FECHA) / .5));
            return new Plano(c, alvo, fov);
        }
        Vec3 f = freeza(0), l = new Vec3(h.x, piso(h.x, h.z), h.z);
        double a = rumo(l, f), u = lento((s - CORTE) / 2.3);
        Vec3 de = new Vec3(l.x - Math.sin(a) * 2.3 + Math.cos(a) * 1.05, l.y + 2, l.z - Math.cos(a) * 2.3 - Math.sin(a) * 1.05);
        Vec3 ate = new Vec3(f.x - Math.sin(a) * 2.9 + Math.cos(a) * .75, f.y + 1.45, f.z - Math.cos(a) * 2.9 - Math.sin(a) * .75);
        Vec3 c = li(de, ate, u);
        return new Plano(livre(c.x, c.y, c.z), f.add(0, mx(1.2, 1.5, u), 0), mx(52, 40, u));
    }

    static double tremor(double s) {
        double a = .004 + .035 * su((s - 1.6) / 2.5) * (s < FECHA ? 1 : 0);
        for (double q : PUXOES) {
            a += s > q ? (q == FECHA ? .34 : .13) * Math.exp(-(s - q) * 3) : 0;
        }
        return s > CORTE ? .003 : a;
    }

    // ---- what goes up after him, and the light it ends in

    static void desenha(Vec3 cam, double s, float luz, float[] amb) {
        Vec3 furo = rasgo();
        if (s > SOBE - .5 && s < FECHA) {
            ShaderInstance sh = pinta(cam, furo, -1, luz, amb);
            BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
            Random q = new Random(31);
            Vec3 p = pe();
            // the ground round him: it shivers, comes loose and is swallowed
            for (int i = 0; i < 260; i++) {
                double a = r(q) * 6.2832, d = 1.6 + Math.sqrt(r(q)) * 17, at = SOBE - .4 + r(q) * 2.3, dura = 1.9 + r(q) * .9, tam = .16 + Math.pow(r(q), 2) * .8, gi = (r(q) - .5) * 9, k = s - at;
                if (k <= 0 || k >= dura) {
                    continue;
                }
                double x = p.x + Math.cos(a) * d, z = p.z + Math.sin(a) * d, u = k / dura, v = Math.pow(u, 3.2), solto = 2.4 * su(k / 1.1), volta = 5 * u * (1 - v);
                Vec3 o = new Vec3(x + Math.cos(a + 1.57 + k * 2) * volta, piso(x, z) + solto, z + Math.sin(a + 1.57 + k * 2) * volta), f = li(o, furo, v);
                cubo(buf, f.x - cam.x, f.y - cam.y, f.z - cam.z, tam * su(k / .15) * (1 + 2.5 * v), gi * k, CORES[i % 4]);
            }
            // the rim of the crack breaks off and falls into it
            for (int i = 0; i < 150; i++) {
                double at = PUXOES[i % 3] - .3 - r(q) * .25, a = r(q) * 6.2832, k = (s - at) / (.45 + r(q) * .35), tam = 1.4 + r(q) * 4.2, gi = (r(q) - .5) * 12, fora = .9 + r(q) * .35;
                if (k <= 0 || k >= 1) {
                    continue;
                }
                double d = 84 * aberto(at) * fora * (1 - k * k * k), y = furo.y - 14 * Math.sin(Math.PI * k) * r(q);
                cubo(buf, furo.x + Math.cos(a + k * .8) * d - cam.x, y - cam.y, furo.z + Math.sin(a + k * .8) * d - cam.z, tam * su(k / .12) * (1 - .6 * k), gi * k, CEU[i % 4]);
            }
            solta(buf, sh);
        }
        // he goes through
        double b = s - PASSA;
        if (b > -.25 && b < .7) {
            double k = b < 0 ? su((b + .25) / .25) : Math.exp(-b * 6);
            brilho(furo, 9 + 16 * eo(cl(b / .5), 2), cam, 1.0 * k, .9 * k, 1.3 * k, 1.5);
        }
        // all the light of it drawn into one point, and let go
        double j = s - FECHA;
        if (j > -.6 && j < 0) {
            double k = su((j + .6) / .5);
            brilho(furo, mx(46, 9, k), cam, .9 * k, .8 * k, 1.3 * k, 1.8);
        } else if (j >= 0 && j < 1.3) {
            double k = Math.exp(-j * 5);
            brilho(furo, 12 + 60 * eo(cl(j / .5), 2), cam, 1.7 * k, 1.6 * k, 2 * k, 1.3);
            onda(furo, 8 + 190 * eo(cl(j / 1.3), 2), cam, 1.5 * (1 - j / 1.3));
        }
    }
}
