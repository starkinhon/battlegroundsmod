// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.POEIRA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.ROSA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.anel;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estouro;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.fio;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.gomo;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.jato;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.junta;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.lascas;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.leva;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.o;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.riscos;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.exp;
import static java.lang.Math.pow;
import static java.lang.Math.sin;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.It;
import com.starkinhon.battlegroundsmod.client.fx.ult.LuffyPele.Pedido;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

// Gear 2 (forja/luffy-remake golpes/gear2.js): nobody sees the arm, only the air it left: the torn ring with nothing in the
// middle, a hollow tunnel all the way and the pink steam off his hot body.
final class LfGear2 {
    private static final float[] CLARO = {1, .95f, .95f};

    private LfGear2() {
    }

    // His hot body steams while the move lasts (after it, LuffyFx's own steam of the Gear goes on).
    private abstract static class Quente extends LfGolpe {
        Quente(Pedido p, int semente, double B, double fim, boolean plano) {
            super(p, semente, B, fim, plano);
        }

        void corpo(double ate) {
            List<It> l = new ArrayList<>();
            for (double t = -.5; t < ate; t += .042) {
                V3 p = LfPecas.pele(r);
                if ((p.y < .4 || p.y > 1.4) && r.d() < .7) {
                    continue;
                }
                double forte = t > -.05 && t < .5 ? 1.35 : 1;
                V3 w = v((r.d() - .5) * .5, .5 + .7 * r.d(), -.25 - .4 * r.d());
                double dura = .55 + .5 * r.d();
                l.add(gomo(p, w, (.06 + .10 * r.d()) * forte, t, dura).cresce(1.5));
            }
            P.vapor(ROSA, 3, .55, .62, l).chao();
        }
    }

    // ---------- Z: Jet Pistol: it lands in the tick of the key ----------
    static final class Pistol extends Quente {
        Pistol(Pedido p) {
            super(p, 81, .02, 2, false);
        }

        @Override
        void arma() {
            corpo(.9);
            V3 C = alvo, A = v(-.4, 1.35, .7);
            treme(new double[] {.02, .20, 7});
            P.jatos(6, 0, List.of(jato(A, C.clone().add(0, 0, .5), .50, -.03, .46).vai(.05).boca(.55).sem(1.3), jato(C.clone().add(0, 0, .3), C.clone().add(.1, .15, 6), 1.15, .03, .42).vai(.09).rabo(.85).boca(.25).sem(5.9)));
            P.roscas(6, 0, List.of(anel(A.clone().add(0, 0, .5), v(.04, -.02, 1), .72, -.01, .34).g(.20).pua(.7).corre(1.2).sem(3.1), anel(C, Z, 1.75, .02, .52).g(.22).pua(.9).corre(1.6).sem(7.4)));
            P.estouros(6, 24, List.of(estouro(C.clone().add(0, 0, .5), .62, .02, .26, .83)));
            P.brasas(6, 5, 0, lascas(r, 46, C, Z, o(.02).vel(7).frente(18).g(.055)));
            P.fios(6, 2, riscos(r, 22, A, C.clone().add(0, 0, 3), o(0).r0(.45).r1(.7).g(.05).dura(.24).vai(.05).giro(.2).de(.8)));
            P.vapor(POEIRA, 4, .35, .85, assenta(junta(leva(r, 20, v(0, 0, Zt), o(.04).forca(9).leque(.9).R(.4).dura(.9).vy(1.4).fundo(3)), leva(r, 6, v(0, 0, -.4), o(0).forca(4).R(.16).dura(.45).vy(.6))))).chao();
        }

        @Override
        void anda(double s) {
            double f = s - .02;
            if (s < .2) {
                tira(true, false);
            }
            if (f > 0) {
                ilumina(alvo, 1.5 * exp(-f * 11), 4.5);
                dobra(alvo, 3.6, .9, f, .3);
                dobra(v(-.4, 1.35, 1.2), 1.6, .6, f, .2);
            }
            if (em(.02, s)) {
                borra(alvo, .3, 4);
            }
            if (em(.17, s)) {
                clarao(alvo, CLARO, .1, 2);
            }
        }
    }

    // ---------- X: Jet Gatling ----------
    static final class Gatling extends Quente {
        private static final double D = .9;
        private final V3 C = v(0, 1.1, Zt - .3);

        Gatling(Pedido p) {
            super(p, 23, D, 2.4, false);
        }

        @Override
        void arma() {
            corpo(1.4);
            List<It> R = new ArrayList<>(), J = new ArrayList<>(), F = new ArrayList<>(), S = new ArrayList<>(), g = new ArrayList<>();
            double perto = Math.min(1, (Zt - 1.6) / 5.9);
            for (int i = 0; i < 34; i++) {
                double q = .02 + i * .0245, w = i * 2.4 + r.d(), e = .35 + .95 * r.d();
                int l = i % 2 == 1 ? 1 : -1;
                V3 A = v(l * .4 + cos(w) * e * .6, 1.35 + sin(w) * e * .5, (1.4 + .9 * r.d()) * perto), B = v((r.d() - .5) * 1.1, .55 + 1.15 * r.d(), Zt - .9 + .5 * r.d()), d = B.clone().sub(A);
                double L = d.len();
                d.vezes(1 / L);
                double m = r.d(), du = .22 + .12 * r.d();
                V3 p = A.clone().mais(d, L * (.15 + .8 * m));
                p.x += cos(w) * .5 * sin(m * PI);
                p.y += sin(w) * .35 * sin(m * PI);
                V3 vai = d.clone().add((r.d() - .5) * .8, (r.d() - .5) * .8, 0).norm();
                double raio = .22 + .36 * r.d() * (.6 + m), gr = .24 + .12 * r.d(), pua = .45 + .4 * r.d();
                R.add(anel(p, vai, raio, q + .02 * m, du).g(gr).pua(pua).corre(9 * (1 - m) + 1).sem(r.d() * 9));
                if (i % 2 == 1) {
                    double giro = (r.d() - .5) * 5, dura = .22 + .1 * r.d();
                    F.add(fio(A, p.clone().mais(d, 1.2), giro, q - .01, dura, .75, .06 + .05 * r.d()));
                }
                if (i % 3 == 0) {
                    double x = .26 + .2 * r.d();
                    S.add(estouro(B, x, q + .03, .17, r.d()));
                }
                if (i % 5 == 2) {
                    double x = .24 + .1 * r.d();
                    J.add(jato(A, B, x, q - .02, .24).vai(.05).rabo(.9).boca(.5).sem(r.d() * 9));
                }
            }
            double[][] tr = new double[6][];
            tr[0] = new double[] {D, .22, 7};
            for (int i = 0; i < 5; i++) {
                tr[i + 1] = new double[] {.1 + .15 * i, .06, 7};
            }
            treme(tr);
            P.roscas(6, 0, 120, R);
            P.fios(6, 4, F);
            P.jatos(6, 0, 28, 26, J);
            P.estouros(6, 10, S);
            P.roscas(6, 0, List.of(anel(C, Z, 2.3, D, .56).g(.21).pua(.95).corre(2.4).sem(2.2), anel(C.clone().add(0, 0, 1.4), v(.05, .06, 1), 1.2, D + .05, .42).g(.26).pua(.5).corre(8).sem(6.1)));
            P.jatos(6, 0, List.of(jato(v(0, 1.35, .8), C.clone().add(0, 0, .4), .75, D - .04, .4).vai(.05).sem(8.1), jato(C, C.clone().add(0, .4, 6), 1.35, D + .02, .42).vai(.1).rabo(.8).boca(.25).sem(4.4)));
            P.brasas(6, 7, 0, lascas(r, 54, C, Z, o(D).vel(8).frente(17).g(.055)));
            g.addAll(leva(r, 24, v(0, 0, Zt), o(D).forca(9).leque(1.2).R(.42).dura(1).vy(1.6).fundo(2)));
            for (int i = 0; i < 14; i++) {
                g.addAll(leva(r, 1, v(0, 0, Zt - .1), o(.06 + i * .06).forca(3).R(.24).dura(.5)));
            }
            P.vapor(POEIRA, 9, .35, .85, assenta(g)).chao();
        }

        @Override
        void anda(double s) {
            double f = s - D;
            if (f < .15) {
                tira(true, true);
            }
            if (f < 0 && s > 0) {
                ilumina(C, .5 + .3 * sin(s * 80), 3);
                double k = s * 6 % 1;
                Tinta.dobra(fora(C), 2, .35 * (1 - k), 2, (1 - pow(1 - k, 2)) * .9);
            }
            if (f > 0) {
                ilumina(C, 1.7 * exp(-f * 10), 5);
                dobra(C, 4.2, .95, f, .32);
            }
            if (em(D, s)) {
                borra(C, .3, 4);
            }
            if (em(D + .1, s)) {
                clarao(C, CLARO, .1, 2);
            }
        }
    }

    // ---------- C: Jet Bazooka: two round holes in the air, side by side ----------
    static final class Bazooka extends Quente {
        private static final double T0 = .1;
        private final V3 C = v(0, 1.2, Zt - .3);

        Bazooka(Pedido p) {
            super(p, 47, .14, 2.2, false);
        }

        @Override
        void arma() {
            corpo(.9);
            treme(new double[] {B, .24, 6.5});
            List<It> Ro = new ArrayList<>(), Ja = new ArrayList<>(), Fi = new ArrayList<>(), g = new ArrayList<>();
            for (int l = -1; l <= 1; l += 2) {
                V3 A = v(l * .42, 1.35, .8), b = C.clone().add(l * .62, l * .05, 0);
                Ja.add(jato(A, b.clone().add(0, 0, .3), .42 + .04 * l, T0 - .02, .44).vai(.06).sem(3 + l * 1.7));
                Ro.add(anel(v(l * .62, 1.38, 1.7), v(l * .12, 0, 1).norm(), .82 + .08 * l, T0, .46).g(.25).pua(.85).corre(1.6).sem(5 + l * 2.3));
                Ro.add(anel(b, v(l * .10, 0, 1).norm(), 1.2 - .1 * l, B, .58).g(.27).pua(1).corre(1.2).sem(2 + l * 1.1));
                Fi.addAll(riscos(r, 14, A, b, o(T0).r0(.4).r1(.5).g(.055).dura(.24).giro(.2).de(.8)));
            }
            Ja.add(jato(C.clone().add(0, 0, .5), C.clone().add(0, .5, 8), 1.9, B + .02, .5).vai(.12).rabo(.85).boca(.3).sem(6.6));
            P.jatos(6, 0, Ja);
            P.roscas(6, 0, Ro);
            P.fios(6, 3, Fi);
            P.estouros(6, 28, List.of(estouro(C.clone().add(0, 0, .4), .95, B, .3, .19)));
            P.brasas(6, 8, 0, lascas(r, 64, C, Z, o(B).vel(8).frente(20).g(.06)));
            for (int l = -1; l <= 1; l += 2) {
                List<It> x = leva(r, 15, v(l * .8, 0, Zt - .4), o(B + .02).forca(8).leque(1.7).R(.48).dura(1.05).vy(1.6).fundo(4));
                for (It i : x) {
                    i.v.x += l * 4;
                }
                g.addAll(x);
            }
            g.addAll(leva(r, 8, v(0, 0, -.5), o(.08).forca(5).R(.18).dura(.5).vy(.6)));
            P.vapor(POEIRA, 5, .4, .88, assenta(g)).chao();
        }

        @Override
        void anda(double s) {
            double f = s - B, q = s - T0;
            if (q > -.02 && q < .2) {
                tira(true, true);
            }
            if (q > 0 && q < .5) {
                for (int l = -1; l <= 1; l += 2) {
                    Tinta.dobra(fora(v(l * .62, 1.38, 1.8)), .8, .9 * (1 - q / .5), 0, 0);
                }
            }
            if (f > 0) {
                ilumina(C, 1.8 * exp(-f * 10), 5.5);
                dobra(C, 5, 1, f, .34);
            }
            if (em(B, s)) {
                borra(C, .35, 5);
            }
            if (em(B + .15, s)) {
                clarao(C, CLARO, .1, 2);
            }
        }
    }

    // ---------- V: Jet Mergulho ----------
    static final class Mergulho extends Quente {
        private static final double SOME = .02, CIMA = .05, DESCE = .24;

        Mergulho(Pedido p) {
            super(p, 13, .3, 2.8, true);
        }

        // where he is
        private V3 onde(double s) {
            if (s < SOME) {
                return v(0, 0, 0);
            }
            if (s < B + .45) {
                return v(0, (s < DESCE ? 6.2 : s < B ? mx(6.2, 2.15, pow((s - DESCE) / (B - DESCE), 1.6)) : 2.15), Zt - .2);
            }
            double k = su((s - B - .45) / .5);
            return v(0, mx(2.15, 0, k) + sin(k * PI) * 3, mx(Zt - .2, Zt - 4, k));
        }

        @Override
        void arma() {
            V3 G = v(0, 0, Zt), Q = v(0, 7.6, Zt - .2), D = v(0, -1, 0), Y = v(0, 1, 0);
            treme(new double[] {B, .42, 5});
            P.roscas(6, 0, List.of(anel(v(0, .9, 0), v(0, .7, 1).norm(), 1.05, .01, .4).g(.26).pua(.9).corre(1).sem(4.2), anel(Q.clone().add(0, .7, 0), Y, .9, CIMA, .3).g(.22).pua(.6).corre(2).sem(1.9),
                    anel(Q.clone().add(0, -.6, 0), D, 1.35, DESCE, .36).g(.20).pua(.9).corre(3).sem(8.8), anel(G.clone().add(0, .8, 0), Y, 3.3, B, .6).g(.15).pua(.8).corre(1.4).sem(6.3)));
            P.jatos(6, 0, List.of(jato(v(0, 1, 0), Q, .6, .01, .5).vai(.045).arco(v(0, 2.2, -1.6)).sem(2), jato(Q.clone().add(0, .8, 0), G.clone().add(0, -1, 0), 1.15, DESCE - .01, .5).vai(.07).boca(.35).sem(3.3)));
            P.fios(6, 6, riscos(r, 26, Q.clone().add(0, 1.5, 0), G, o(DESCE).r0(.7).r1(1.1).g(.07).dura(.26).vai(.05).giro(.2).de(.8)));
            P.estouros(6, 32, List.of(estouro(G.clone().add(0, .3, 0), 1.7, B, .42, .47).chato(.75)));
            P.vapor(POEIRA, 2, .5, .9, 4, 2.4, assenta(junta(leva(r, 10, v(0, 0, 0), o(.02).forca(5).R(.22).dura(.6).vy(.7)), leva(r, 30, v(0, 0, Zt), o(B + .02).forca(8).raio(2).R(.62).dura(1.3).vy(5)),
                    leva(r, 7, v(0, 0, Zt - 4), o(B + .95).forca(2.4).R(.26).dura(.6))))).chao();
            // the steam of his body is born where he is at each moment
            List<It> l = new ArrayList<>();
            for (double s = -.5; s < 1.5; s += .04) {
                if (s > SOME && s < CIMA) {
                    continue;
                }
                V3 p = LfPecas.pele(r);
                if (s > CIMA && s < B + .5) {
                    p.y = 2 - p.y;
                }
                V3 w = v((r.d() - .5) * .5, .5 + .7 * r.d(), -.3 * r.d());
                double dura = .5 + .45 * r.d();
                l.add(gomo(p.add(onde(s)), w, .07 + .10 * r.d(), s, dura).cresce(1.4));
            }
            P.vapor(ROSA, 3, .5, .62, l);
            P.brasas(6, 1, -1, lascas(r, 60, G.clone().add(0, .5, 0), Y, o(B).vel(9).frente(9).g(.07)));
        }

        @Override
        void anda(double s) {
            double f = s - B;
            V3 G = v(0, .4, Zt);
            if (s > DESCE && s < B + .12) {
                tira(true, false);
            }
            dobra(v(0, 1, 0), 2.4, .8, s, .2);
            if (f > 0) {
                ilumina(v(0, 1.2, Zt), 2.2 * exp(-f * 8), 6);
                dobra(G, 7, 1, f, .4);
            }
            if (em(B, s)) {
                borra(G, .35, 5);
                poeira(G, 1.6, 8, 1.4);
            }
            if (em(B + .25, s)) {
                clarao(G, CLARO, .12, 3);
            }
        }
    }
}
