// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.POEIRA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.VAPOR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.anel;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.b;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estica;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estouro;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.fio;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.gomo;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.jato;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.junta;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.lascas;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.leva;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.o;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.riscos;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.exp;
import static java.lang.Math.max;
import static java.lang.Math.pow;
import static java.lang.Math.sin;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.It;
import com.starkinhon.battlegroundsmod.client.fx.ult.LuffyPele.Pedido;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// Gear 3 (forja/luffy-remake golpes/gear3.js): weight. The air goes in and down the arm to the hand, the giant fist falls
// pushing a wall of wind, buries the target, and only then it empties, blowing the air back.
final class LfGear3 {
    private static final float[] CLARO = {1, .99f, .95f};
    private static final V3 Y = v(0, 1, 0);

    private LfGear3() {
    }

    // A giant hand at the end of an arm: the wrist at ate, the rest ahead of it.
    private static void poeMao(G5Pecas.Peca m, V3 ate, V3 d, double tam, V3 cima) {
        m.visible = tam > .05;
        m.scale.set(tam, tam, tam);
        m.q.set(cima == null ? G5Pecas.rumo(d) : G5Pecas.rumo(d, cima));
        m.pos.copy(ate).mais(d, .52 * tam);
    }

    // ---------- Z: Gigant Pistol ----------
    static final class Pistol extends LfGolpe {
        private static final double FICA = .9, ENC = .45;
        private final V3 C = v(0, .8, Zt);
        private G5Pecas.Braco br;
        private G5Pecas.Peca ma;

        Pistol(Pedido p) {
            super(p, 37, .42, 3.4, true);
            perto = 3;
        }

        @Override
        void arma() {
            br = P.new Braco(pele, true, false);
            ma = P.mao(pele, true);
            ma.u.set("uHk", 0);
            treme(new double[] {B, .55, 4.2}, new double[] {B + FICA, .12, 7});
            P.jatos(9, 0, 54, 60, List.of(jato(v(.6, 8.2, 1), C.clone().add(0, .4, -.6), 2.5, .24, .62).arco(v(.2, 1.5, .4)).vai(.17).rabo(.9).boca(.8).sem(2.7)));
            P.roscas(9, 0, 340, List.of(anel(v(.4, 6.6, Zt * .46), v(0, -.35, 1).norm(), 2.4, .33, .5).g(.11).pua(.55).corre(-1).sem(6.3), anel(C.clone().add(0, .3, 0), v(0, -.42, 1).norm(), 4.1, B, .62).g(.13).pua(.8).corre(1.5).sem(1.1),
                    anel(v(0, .5, Zt), Y, 6.2, B + .03, .8).g(.09).pua(.5).corre(1.2).sem(9.2)));
            P.estouros(9, 34, List.of(estouro(C, 2.3, B, .5, .61).chato(.8)));
            P.fios(9, 5, riscos(r, 26, v(.6, 8.5, .5), C, o(.27).r0(1.7).r1(1.4).vai(.14).g(.10).dura(.26).giro(.3).de(.7)));
            P.brasas(8, 7, -4, lascas(r, 70, C, Y, o(B).vel(12).frente(10).g(.10)));
            List<It> V = new ArrayList<>();
            for (int i = 0; i < 46; i++) {
                double q = i / 46.0;
                int l = r.d() < .5 ? -1 : 1;
                V3 p = v(-.4 + l * .5 + (r.d() - .5) * .5, 1.5 + (r.d() - .5) * .5, .8 + mx(5, .4, q)), w = v(l * (3 + 4 * r.d()), 1.5 + 2.5 * r.d(), -2 - 3 * r.d());
                double dura = .5 + .5 * r.d();
                V.add(gomo(p, w, .22 + .3 * r.d(), B + .5 + q * .42, dura).cresce(1.4));
            }
            P.vapor(VAPOR, 8, 1.2, .85, V);
            P.vapor(POEIRA, 4, .5, .92, 5, 2.4, assenta(junta(leva(r, 40, v(0, 0, Zt), o(B + .02).forca(11).raio(2.6).R(.85).dura(1.5).vy(5.5)), leva(r, 12, v(0, 0, 0), o(B + .06).forca(4).R(.28).dura(.7)),
                    leva(r, 12, v(0, 0, Zt), o(B + FICA).forca(6).leque(1.2).R(.5).dura(.9))))).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double k = su(s / .25) * (1 - su((s - B - .6) / .6)), q = s - B, tr = q > 0 ? exp(-q * 4) : 0;
            soma(c, .9 * k + 1.1 * tr, .4 * k, .3 * k, 5 * k + 7 * tr);
        }

        @Override
        void anda(double s) {
            double q = s - B;
            br.visible = ma.visible = false;
            if (s > 0 && s < B + .5 + ENC) {
                tira(true, false);
                V3 de = ombro(-1), up = v(-1.5, 5.4, -2.2), al = C.clone().add(0, .5, -2.3), ate, d;
                double inf, tam, calo, onde;
                if (s < B) {
                    double k0 = eo(cl(s / .2), 2), k = pow(su((s - .13) / (B - .13)), 1.6);
                    inf = mx(1, 7.2, su(s / .24));
                    tam = mx(.5, 3.3, pow(su((s - .04) / .22), 1.3));
                    ate = de.clone().lerp(up, k0).lerp(al, k);
                    ate.y += sin(k * PI) * 4.2;
                    calo = 3 * (1 - su((s - .16) / .1));
                    onde = cl(s / .2);
                    d = v(0, 1, .2).norm().lerp(v(0, -.42, 1).norm(), su((s - .14) / .2)).norm();
                } else {
                    double e = su((q - .5) / ENC);
                    ate = al.clone().lerp(de.clone().add(-.1, -.2, .5), pow(e, 1.3));
                    inf = mx(7.2, 1, su(e * 1.15));
                    tam = mx(3.3, .5, su(e * 1.2));
                    calo = e > 0 ? 1.6 * sin(e * PI) : 0;
                    onde = 1 - e;
                    d = v(0, -.42 * (1 - e), 1).norm();
                    ate.y += .25 * sin(cl(q / .3) * PI) * (e > 0 ? 0 : 1);
                }
                double am = max(0, q > 0 && q < .5 ? .75 * exp(-q * 9) * cos(q * 40) : 0), e2 = q > .5 ? su((q - .5) / ENC) : 0;
                estica(br, de, ate, b().g(mx(1, inf, .55)).fino(1).mao(inf * .78).calo(calo, onde).arco(s < B ? 1.2 * (1 - su(s / B)) : 0).am(e2 > 0 ? .7 * sin(e2 * PI) : 0, 2, s * 30).dobra(e2 > 0 ? .22 * sin(e2 * PI) : 0));
                poeMao(ma, ate, d, tam, null);
                ma.u.set("uAma", (float) (am * 1.4), 0, 0);
                ma.scale.z *= 1 - .22 * am * 1.3;
            }
            if (q > 0) {
                ilumina(v(0, 1.6, Zt - 1), 2.2 * exp(-q * 7), 9);
                dobra(v(0, 1, Zt), 10, 1, q, .5);
            }
            if (em(B, s)) {
                borra(C, .35, 5);
                poeira(C, 2, 12, 2);
            }
            if (em(B + .25, s)) {
                clarao(C, CLARO, .13, 3);
            }
        }
    }

    // ---------- X: Elephant Gatling ----------
    private record Soco(double t, int l, V3 aim, double lado, double arco, double tam, double gira) {
        double bate() {
            return t + .42 * .6;
        }
    }

    static final class Gatling extends LfGolpe {
        private static final double D = 1.3, VI = .42;
        private static final int N = 6;
        private final V3 C = v(0, .95, Zt);
        private final List<Soco> socos = new ArrayList<>();
        private final List<G5Pecas.Braco> br = new ArrayList<>();
        private final List<G5Pecas.Peca> ma = new ArrayList<>();

        Gatling(Pedido p) {
            super(p, 53, D, 3.2, true);
            perto = 3;
        }

        @Override
        void arma() {
            for (int i = 0; i < 15; i++) {
                int l = i % 2 == 1 ? 1 : -1;
                double w = i * 2.4 + r.d();
                V3 aim = v(cos(w) * (.5 + 1.1 * r.d()), .7 + r.d(), Zt - 1.7 + .5 * sin(w));
                double lado = l * (1.2 + 1.7 * r.d()), arco = .9 + 2.6 * r.d(), tam = 1.85 + .45 * r.d();
                Soco k = new Soco(-.02 + i * .083, l, aim, lado, arco, tam, (r.d() - .5) * 1.2);
                if (k.t + VI * .62 < D - .04) {
                    socos.add(k);
                }
            }
            for (int i = 0; i < N; i++) {
                br.add(P.new Braco(pele, i % 2 == 0, false));
                ma.add(P.mao(pele, true));
            }
            double[][] tr = new double[8][];
            tr[0] = new double[] {D, .5, 4.5};
            for (int i = 0; i < 7; i++) {
                tr[i + 1] = new double[] {.28 + .148 * i, .17, 8};
            }
            treme(tr);
            List<It> a = new ArrayList<>(), j = new ArrayList<>(), e = new ArrayList<>(), g = new ArrayList<>();
            for (Soco k : socos) {
                double R = 1.35 + .55 * r.d(), dura = .3 + .1 * r.d();
                a.add(anel(k.aim.clone().add(0, 0, 1.2), v(-k.lado * .16, -.3, 1).norm(), R, k.bate(), dura).g(.13).pua(.75).corre(1.4).sem(r.d() * 9));
            }
            a.add(anel(C.clone().add(0, .2, 0), v(0, -.2, 1).norm(), 4, D, .62).g(.13).pua(.85).corre(1.8).sem(3.9));
            a.add(anel(v(0, .5, Zt), Y, 6, D + .03, .8).g(.09).pua(.5).corre(1.2).sem(7.3));
            P.roscas(9, 0, 220, a);
            for (int i = 0; i < socos.size(); i += 2) {
                Soco k = socos.get(i);
                j.add(jato(v(k.l * .6 + k.lado * .8, 1.6 + k.arco * .8, Math.min(2.2, Zt * .3)), k.aim, 1.25, k.t + .10, .36).arco(v(k.lado * .3, k.arco * .35, 0)).vai(.15).rabo(.8).boca(.8).sem(r.d() * 9));
            }
            P.jatos(9, 0, 30, 34, j);
            P.jatos(9, 0, List.of(jato(v(0, 2.2, 1.6), C, 2.1, D - .12, .55).vai(.12).rabo(.9).boca(.8).sem(5)));
            for (Soco k : socos) {
                double R = .75 + .4 * r.d();
                e.add(estouro(k.aim.clone().add(0, 0, 1.4), R, k.bate(), .24, r.d()));
            }
            e.add(estouro(C, 2.2, D, .5, .27).chato(.8));
            P.estouros(9, 20, e);
            List<It> br8 = lascas(r, 60, C, Y, o(D).vel(12).frente(10).g(.1));
            for (Soco k : socos) {
                br8.addAll(lascas(r, 6, k.aim, Y, o(k.bate()).vel(8).frente(5).g(.08)));
            }
            P.brasas(8, 6, -4, br8);
            for (Soco k : socos) {
                g.addAll(leva(r, 3, v(k.aim.x, 0, k.aim.z + 1.5), o(k.bate()).forca(6).R(.42).dura(.7).vy(2.5)));
            }
            g.addAll(leva(r, 38, v(0, 0, Zt), o(D + .02).forca(11).raio(2.6).R(.82).dura(1.4).vy(5.5)));
            P.vapor(POEIRA, 5, .5, .9, 5, 2.4, assenta(g)).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double k = su(s / .3) * (1 - su((s - D - .5) / .6)), q = s - D, tr = q > 0 ? exp(-q * 4) : 0;
            soma(c, .8 * k + 1.1 * tr, .8 * k, .7 * k, 3 * k + 7 * tr);
        }

        @Override
        void anda(double s) {
            double q = s - D;
            br.forEach(G5Pecas.Peca::some);
            ma.forEach(G5Pecas.Peca::some);
            if (s > 0 && q < .42) {
                tira(true, true);
            }
            int k = 0;
            for (Soco w : socos) {
                double u = (s - w.t) / VI;
                if (u <= 0 || u >= 1 || k >= N - 1) {
                    continue;
                }
                double e = u < .6 ? pow(su(u / .6), 1.25) : 1 - su((u - .6) / .4), inc = u < .6 ? su(u / .34) : 1 - .75 * su((u - .66) / .34);
                V3 de = ombro(w.l), ate = de.clone().lerp(w.aim, max(e, .07));
                ate.x += w.lado * sin(e * PI);
                ate.y += w.arco * sin(e * PI) * .9;
                V3 d = w.aim.clone().sub(ate).add(-w.lado * .1, -.15, 1.1).norm();
                estica(br.get(k), de, ate, b().g(mx(1, 2.4, inc)).fino(1).mao(mx(1, 3.6, inc)).hk(.60).calo(u < .6 ? 1.2 * (1 - e) : 0, e).arco(w.arco * e * .5));
                G5Pecas.Peca m = ma.get(k++);
                m.u.set("uAma", (float) (u > .6 ? exp(-(u - .6) * 14) * .7 : 0), 0, 0);
                poeMao(m, ate, d, w.tam * mx(.25, 1, inc), v(sin(w.gira), cos(w.gira), 0));
            }
            if (s > D - .24 && q < .42) {
                double e = q < 0 ? pow(su((s - D + .24) / .24), 1.5) : 1 - pow(su((q - .16) / .26), 1.2), inc = q < 0 ? su((s - D + .24) / .15) : 1 - .85 * su((q - .16) / .24);
                V3 de = ombro(-1), al = C.clone().add(0, .35, -2.1), ate = de.clone().add(-.6, .8, -.6).lerp(al, e);
                ate.y += sin(e * PI) * 1.4;
                estica(br.get(N - 2), de, ate, b().g(mx(1, 3.2, inc)).fino(1).mao(mx(1, 4.6, inc)).hk(.55).calo(q < 0 ? 1.5 * (1 - e) : 0, e).dobra(q > .16 ? .15 : 0));
                G5Pecas.Peca m = ma.get(N - 2);
                m.u.set("uAma", (float) (q > 0 ? exp(-q * 14) : 0), 0, 0);
                poeMao(m, ate, v(0, -.2, 1).norm(), 2.75 * mx(.2, 1, inc), null);
            }
            if (q < 0 && s > .25) {
                ilumina(v(0, 1.4, Zt - 1), .5, 5);
            }
            if (q > 0) {
                ilumina(v(0, 1.6, Zt - 1), 2.2 * exp(-q * 7), 9);
                dobra(v(0, 1, Zt), 9, 1, q, .5);
            }
            if (em(D, s)) {
                borra(C, .35, 5);
                poeira(C, 1.9, 11, 1.9);
            }
            if (em(D + .25, s)) {
                clarao(C, CLARO, .13, 3);
            }
        }
    }

    // ---------- C: Grizzly Magnum ----------
    static final class Magnum extends LfGolpe {
        private static final double T1 = .45;
        private final V3 C = v(0, 1.9, Zt - .5);
        private final G5Pecas.Braco[] br = new G5Pecas.Braco[2];
        private final G5Pecas.Peca[] ma = new G5Pecas.Peca[2];

        Magnum(Pedido p) {
            super(p, 61, .67, 3.4, true);
            perto = 3;
        }

        @Override
        void arma() {
            for (int i = 0; i < 2; i++) {
                br[i] = P.new Braco(pele, i == 0, false);
                ma[i] = P.mao(pele, false);
            }
            treme(new double[] {B, .55, 3.8});
            // where the ground goes with it: six holes in a row
            double[][] rumo = new double[6][];
            for (int i = 0; i < 6; i++) {
                rumo[i] = new double[] {i == 0 ? 0 : i % 2 == 1 ? .7 : -.7, Zt + 2 + i * 3.2, 1.4 + .2 * i};
            }
            List<It> j = new ArrayList<>(), a = new ArrayList<>(), f = new ArrayList<>(), g = new ArrayList<>(), V = new ArrayList<>();
            for (int l = -1; l <= 1; l += 2) {
                j.add(jato(v(l * 1.9, 3.4, -4.6), v(l * 1.35, 1.9, Zt - 1), 1.7, T1 + .03, .6).arco(v(l * .8, 1.2, 0)).vai(.19).rabo(.85).boca(.75).sem(3 + l));
            }
            j.add(jato(v(0, 1.7, Zt), v(0, 1.4, Zt + 19), 2.9, B, .95).vai(.36).rabo(.75).boca(.5).sem(8.2));
            P.jatos(9, 0, 60, 60, j);
            a.add(anel(C.clone().add(0, 0, .4), Z, 4.3, B, .6).g(.12).pua(.85).corre(3).sem(5.5));
            for (int i = 0; i < 5; i++) {
                double[] w = rumo[i + 1];
                double gr = .10 + .02 * r.d(), pua = .6 + .3 * r.d();
                a.add(anel(v(w[0], 1.2, w[1]), v(w[0] * .1, .06 * i, 1).norm(), 2.4 + .28 * i, B + .07 + i * .055, .44 + .04 * i).g(gr).pua(pua).corre(4).sem(r.d() * 9));
            }
            P.roscas(9, 0, 300, a);
            P.estouros(9, 34, List.of(estouro(C.clone().add(0, 0, .6), 2.2, B, .5, .39)));
            for (int l = -1; l <= 1; l += 2) {
                f.addAll(riscos(r, 14, v(l * 1.9, 3.2, -4), v(l * 1.3, 1.9, Zt), o(T1 + .03).r0(1.3).r1(1).vai(.16).g(.1).dura(.24).giro(.3).de(.7)));
            }
            f.addAll(riscos(r, 20, v(0, 1.6, Zt), v(0, 1.6, Zt + 17), o(B).r0(1.2).r1(2).vai(.3).g(.11).dura(.3).giro(.3).de(.8)));
            P.fios(9, 6, f);
            P.brasas(8, 2, -3, lascas(r, 80, C, v(0, .25, 1), o(B).vel(10).frente(26).g(.1)));
            for (int i = 0; i < 6; i++) {
                double[] w = rumo[i];
                List<It> x = leva(r, 8, v(w[0], 0, w[1]), o(B + .04 + i * .055).forca(7).raio(w[2] * .8).R(.62 + .06 * i).dura(1.25).vy(5));
                x.forEach(k -> k.v.z += 5);
                g.addAll(x);
            }
            g.addAll(leva(r, 14, v(0, 0, 0), o(B).forca(5).R(.3).dura(.7)));
            g.addAll(leva(r, 14, v(0, 0, -5), o(.1).espalha(.3).forca(3).R(.34).dura(.7)));
            P.vapor(POEIRA, 3, .5, .9, 5, 2.4, assenta(g)).chao();
            for (int i = 0; i < 40; i++) {
                int l = i % 2 == 1 ? 1 : -1;
                double q = i / 40.0;
                V3 p = v(l * (.7 + .4 * r.d()), 1.6 + .3 * r.d(), mx(6, .6, q)), w = v(l * (3 + 3 * r.d()), 1 + 2 * r.d(), -2 - 3 * r.d());
                double dura = .45 + .4 * r.d();
                V.add(gomo(p, w, .2 + .24 * r.d(), B + .2 + q * .36, dura).cresce(1.4));
            }
            P.vapor(VAPOR, 7, 1.1, .82, V);
        }

        @Override
        void camera(Lente c, double s) {
            double tr0 = su(s / .35) * (1 - su((s - T1) / .2)), q = s - B, tr = q > 0 ? exp(-q * 3.4) : 0, k = su(s / .3) * (1 - su((q - .7) / .6));
            soma(c, 2.6 * tr0 + 1.4 * k + 1.2 * tr, 1.9 * tr0 + .7 * k, 1.3 * tr0 + .5 * k, -2 * tr0 + 9 * tr);
        }

        @Override
        void anda(double s) {
            double q = s - B;
            boolean on = s > 0 && s < B + .56;
            for (int i = 0; i < 2; i++) {
                br[i].visible = false;
                ma[i].visible = on;
                if (!on) {
                    continue;
                }
                tira(true, true);
                int l = i == 0 ? -1 : 1;
                V3 de = ombro(l), tr = v(l * 2.1, 2.9, -5.2), al = v(l * 1.32, 1.95, Zt - 1.1), ate, d;
                double inc = su((s - .08) / .32), e = 0;
                if (s < T1) {
                    ate = de.clone().lerp(tr, max(.12, eo(s / T1, 2.4)));
                    ate.y += .10 * sin(s * 44 + i) * inc;
                    d = v(0, .35, 1).norm();
                } else if (q < 0) {
                    double k = pow((s - T1) / (B - T1), 1.7);
                    ate = tr.clone().lerp(al, k);
                    ate.y += .9 * sin(k * PI);
                    ate.x += l * 1.1 * sin(k * PI);
                    d = v(0, .35 * (1 - k), 1).norm();
                } else {
                    e = su((q - .16) / .4);
                    ate = al.clone().add(0, 0, .5 * sin(cl(q / .16) * PI)).lerp(de.clone().add(l * .1, -.1, .5), pow(e, 1.3));
                    inc = 1 - su(e * 1.1);
                    d = Z.clone();
                }
                double bt = q > 0 ? exp(-q * 12) : 0, tam = mx(.4, 2.5, inc);
                estica(br[i], de, ate, b().g(mx(1, 3.4, inc)).fino(1).mao(mx(1, 3.6, inc)).hk(mx(1.05, .42, inc)).calo(s < .3 ? 2.2 * (1 - s / .3) : 0, cl(s / .26)).am(e > 0 ? .6 * sin(e * PI) : 0, 2, s * 30 + i)
                        .dobra(e > 0 ? .2 * sin(e * PI) : 0));
                G5Pecas.Peca m = ma[i];
                m.q.set(G5Pecas.rumo(d)).rotateZ(l * -.16);
                m.scale.set(tam, tam, tam);
                m.pos.copy(ate).mais(d, .15 * tam).add(0, .12 * tam, 0);
                m.u.set("uAma", (float) (bt * .8), 0, (float) (s > T1 && q < 0 ? -.5 : bt * .6)).set("uHk", (float) (su((s - .1) / .22) * (1 - su((e - .55) / .4))));
            }
            if (q > 0) {
                ilumina(v(0, 2, Zt), 2.4 * exp(-q * 6), 11);
                dobra(v(0, 1.8, Zt + 14 * eo(q / .55, 1.6)), 8, .9, q, .55);
            }
            if (em(B, s)) {
                borra(C, .4, 6);
                poeira(v(0, 0, Zt + 8), 2, 11, 2.2);
            }
            if (em(B + .25, s)) {
                clarao(C, CLARO, .14, 3);
            }
        }
    }

    // ---------- V: Fusen: his belly is a balloon; what hits it sinks in and goes back ----------
    static final class Fusen extends LfGolpe {
        private static final double R = 1.75, ENCHE = .24, MUR = 1.25, ACABA = 1.5, Y0 = 1.95, PRESO = .13;
        private G5Pecas.Peca ba;
        // what sank in: when, from which side
        private final double[] quando = {-9, -9, -9};
        private final V3[] onde = {v(0, 0, 1), v(0, 0, 1), v(0, 0, 1)};
        private int proximo, tiros;
        private double agora;

        Fusen(Pedido p) {
            super(p, 29, 0, 2.6, true);
            nivela();
        }

        @Override
        void arma() {
            ba = P.balao(pele);
            treme(new double[] {.2, .06, 9});
            P.roscas(9, 0, List.of(anel(v(0, .35, 0), Y, 2.7, .10, .5).g(.13).pua(.5).corre(.8).sem(3.3)));
            // a breath in, and the air out of his mouth at the end
            List<It> F = new ArrayList<>(), V = new ArrayList<>();
            for (int i = 0; i < 18; i++) {
                double w = i * 2.4 + r.d(), q = .8 + 1.3 * r.d();
                V3 a = v(cos(w) * q, 1.7 + sin(w) * q * .8, 2.4 + 1.2 * r.d());
                double giro = (r.d() - .5) * 3;
                F.add(fio(a, v(0, 1.62, .35), giro, -.12 + .2 * r.d(), .22, .6, .05));
            }
            P.fios(9, 2, F);
            P.jatos(9, 0, List.of(jato(v(0, 2.2, .4), v(.5, 3.6, 5.2), .75, MUR, .5).vai(.1).boca(.25).sem(6.2)));
            for (int i = 0; i < 34; i++) {
                V3 w = v((r.d() - .5) * 4, 1 + 3 * r.d(), 7 + 6 * r.d());
                double dura = .5 + .5 * r.d();
                V.add(gomo(v(0, 2.1, .5), w, .16 + .22 * r.d(), MUR + .3 * i / 34, dura).cresce(1.7));
            }
            P.vapor(VAPOR, 5, .8, .85, V);
            P.vapor(POEIRA, 9, .4, .88, assenta(leva(r, 18, v(0, 0, 0), o(.1).forca(6).raio(1).R(.36).dura(.8).vy(1)))).chao();
        }

        // something hits it at p and leaves along d
        void devolve(Vec3 p, Vec3 d) {
            Vec3 c = centro();
            V3 n = dentro(origem.add(p.subtract(c))).norm(), h = v(0, Y0, 0).mais(n, R * .95), vai = dentro(origem.add(d)).norm();
            quando[proximo] = agora;
            onde[proximo].copy(n);
            proximo = (proximo + 1) % 3;
            Tinta.treme(p, .14, 8);
            // a hail of arrows gives one ring for a few of them
            if (++tiros > 12) {
                return;
            }
            double t = agora + PRESO;
            P.roscas(9, tiros, List.of(anel(h.clone().mais(n, .3), n, 1.25 + .1 * (tiros % 3), t, .36).g(.16).pua(.8).corre(5)));
            P.jatos(9, tiros, List.of(jato(h, h.clone().mais(vai, 9), .5, t, .4).vai(.15).rabo(.7).boca(.5)));
        }

        private Vec3 centro() {
            return (pes == null ? origem : pes).add(0, Y0, 0);
        }

        @Override
        void camera(Lente c, double s) {
            double k = su(s / .2) * (1 - su((s - 1.6) / .5));
            soma(c, .8 * k, 1.1 * k, k, 0);
        }

        @Override
        void anda(double s) {
            agora = s;
            ba.visible = s > 0 && s < ACABA && !solto;
            incha = 0;
            if (pes != null) {
                // the balloon goes with him
                origem = pes;
            }
            if (!ba.visible) {
                return;
            }
            double passa = s < ENCHE ? su(s / ENCHE) * (1 + .12 * sin(cl(s / ENCHE) * PI)) : 1 + .05 * exp(-(s - ENCHE) * 7) * cos((s - ENCHE) * 34), K = passa * (1 - su((s - MUR) / (ACABA - MUR)));
            incha = K;
            ba.pos.set(0, mx(1.05, Y0, K) + .04 * sin(s * 9) * K, 0);
            if (G5Cena.nosOlhos(dono)) {
                // from his own eyes: he looks over his belly, not from inside it
                ba.pos.add(0, -2.2 * K, 1.2 * K);
            }
            ba.u.set("uR", (float) mx(.36, R, K)).set("uMu", (float) (s > MUR ? sin(cl((s - MUR) / .25) * PI) : .5 * (1 - su(s / .16)))).set("uT2", (float) s);
            for (int i = 0; i < 3; i++) {
                double q = s - quando[i], w = q <= 0 || q > .6 ? 0 : q < PRESO ? .52 * sin(cl(q / PRESO) * PI * .5) : .52 * exp(-(q - PRESO) * 13) * cos((q - PRESO) * 40);
                ba.u.set("uD" + i, (float) onde[i].x, (float) onde[i].y, (float) onde[i].z, (float) w).set("uO" + i, (float) (q > .03 && q < .8 ? .030 * exp(-(q - .03) * 5) : 0), (float) (q * 30), 0);
                if (q > PRESO && q < PRESO + .22) {
                    dobra(v(0, Y0, 0).mais(onde[i], R * .95), 2.4, .6, q - PRESO, .22);
                }
            }
        }
    }
}
