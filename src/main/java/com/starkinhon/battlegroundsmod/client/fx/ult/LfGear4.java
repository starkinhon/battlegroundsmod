// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.POEIRA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.VAPOR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.anel;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.b;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estica;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estouro;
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
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

// Gear 4 (forja/luffy-remake golpes/gear4.js): compression. The black fist goes into its own arm, leaves with a jet of steam
// at the elbow, and the blow doesn't stop at the target. The king's lightning is HakiFx's, red, only where it hits.
final class LfGear4 {
    private static final float[] CLARO = {1, .95f, .93f};
    private static final V3 Y = v(0, 1, 0);

    private LfGear4() {
    }

    // the steam the elbow throws back when the fist goes
    private static List<It> cotovelo(Sorte r, int n, V3 p, double t, double f) {
        List<It> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            V3 a = p.clone().add((r.d() - .5) * .25, (r.d() - .5) * .25, 0), w = v((r.d() - .5) * 2.4 * f, (r.d() - .3) * 2.2 * f, (-9 - 9 * r.d()) * f);
            double q = t + .10 * r.d(), dura = .35 + .4 * r.d();
            l.add(gomo(a, w, (.13 + .2 * r.d()) * f, q, dura).cresce(1.7));
        }
        return l;
    }

    // ---------- Z: Kong Gun ----------
    static final class Kong extends LfGolpe {
        private static final double EMP = .30, ENC = .35;
        private final V3 C = v(0, 1.45, Zt - .9);
        private G5Pecas.Braco br;
        private LfPecas.PunhoK pu;

        Kong(Pedido p) {
            super(p, 43, .07, 2.4);
            perto = 3.2f;
            cor = new float[] {1, .35f, .28f};
        }

        @Override
        void arma() {
            V3 A = v(-.9, 1.75, .8);
            br = P.new Braco(pele, true, false);
            pu = P.new PunhoK(5);
            treme(new double[] {B, .42, 5});
            P.jatos(9, 0, List.of(jato(A, C.clone(), 1, 0, .5).vai(.07).rabo(1).boca(.85).sem(2.4), jato(C.clone(), v(0, 1.6, Zt + 9), 1.9, B, .6).vai(.2).rabo(.8).boca(.4).sem(6.6)));
            P.roscas(9, 0, List.of(anel(A.clone().add(0, 0, .8), v(.05, -.02, 1).norm(), 1.5, .01, .4).g(.15).pua(.8).corre(2).sem(4.1), anel(C.clone().add(0, 0, .6), Z, 3.3, B, .56).g(.13).pua(.95).corre(3).sem(8.6),
                    anel(v(0, 1.5, Zt + 3.4), Z, 2.1, EMP - .02, .44).g(.15).pua(.6).corre(6).sem(1.4)));
            P.roscas(7, 0, List.of(anel(C.clone().add(0, 0, .8), Z, 2.1, B, .3).g(.085).pua(1.1).corre(5).sem(5.2)));
            P.estouros(9, 30, List.of(estouro(C.clone().add(0, 0, .8), 1.4, B, .34, .72)));
            P.brasas(7, 3, 0, lascas(r, 46, C, Z, o(B).vel(9).frente(20).g(.07)));
            P.fios(9, 4, riscos(r, 20, A, v(0, 1.5, Zt + 2), o(0).r0(.8).r1(1).vai(.06).g(.08).dura(.24).giro(.25).de(.8)));
            P.vapor(VAPOR, 6, .7, .9, cotovelo(r, 30, v(-1.05, 1.8, -.7), .01, 1));
            List<It> g = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                g.addAll(leva(r, 5, v(i % 2 == 1 ? .25 : -.25, 0, 2 + i * 2.2), o(B + i * .025).forca(5.5).raio(.9 + .12 * i).R(.40 + .03 * i).dura(1).vy(3.4)));
            }
            g.addAll(leva(r, 14, v(0, 0, Zt), o(B + .06).forca(10).leque(1.1).R(.5).dura(1).vy(2)));
            P.vapor(POEIRA, 2, .45, .9, assenta(g)).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double q = s - B, tr = q > 0 ? exp(-q * 4.2) : 0;
            soma(c, 1.1 * tr, 0, 0, 10 * tr);
        }

        @Override
        void anda(double s) {
            double q = s - B;
            br.visible = false;
            pu.some();
            if (s < EMP + ENC) {
                tira(true, false);
                V3 de = ombro(-1), ate;
                double inf, sq = 0, tam;
                if (s < EMP) {
                    double e = eo(cl(s / B), 1.6);
                    ate = de.clone().add(-.2, -.2, 0).lerp(C, e);
                    ate.z += q > 0 ? 3.4 * eo(cl(q / (EMP - B)), 2) : 0;
                    tam = 1.3 + .3 * (q > 0 ? exp(-q * 12) : 0);
                    sq = q > 0 ? .55 * exp(-q * 14) : .25 * (1 - e);
                    inf = 2.2;
                } else {
                    double k = eo((s - EMP) / ENC, 2);
                    ate = C.clone().add(0, 0, 3.4).lerp(de.clone().add(-.3, -.3, .5), k);
                    inf = mx(2.2, 1.7, k);
                    tam = mx(1.3, .75, k);
                }
                V3 d = rumo(de, ate);
                if (ate.dist(de) > .5) {
                    estica(br, de, ate.clone().mais(d, -.5 * tam), b().g(1.7).fino(1).mao(inf).hk(.30).calo(q < .1 ? 1.1 : 0, cl(s / B)).am(s > EMP ? .5 * sin(cl((s - EMP) / ENC) * PI) : 0, 2, s * 40));
                }
                pu.poe(ate, d, tam, sq);
            }
            if (q > 0) {
                ilumina(C, 1.9 * exp(-q * 8), 7);
                dobra(C, 7, 1, q, .4);
            }
            if (em(B, s)) {
                borra(C, .4, 5);
            }
            if (em(B + .25, s)) {
                clarao(C, CLARO, .22, 3);
            }
        }
    }

    // level, from the shoulder to where the fist is
    private static V3 rumo(V3 de, V3 ate) {
        V3 d = ate.clone().sub(de).y(0);
        return d.len() < .05 ? v(0, 0, 1) : d.norm();
    }

    // ---------- X: Kong Organ ----------
    private record Tubo(double t, int l, V3 boca, V3 aim, double tam) {
        static final double VI = .24;

        double bate() {
            return t + VI * .55;
        }
    }

    static final class Organ extends LfGolpe {
        private static final double D = 1.1;
        private static final int N = 8;
        private static final double[][] BOCAS = {{-1.7, 2.6}, {1.5, 1.1}, {-.7, 3.3}, {1.9, 2.3}, {-1.9, 1.3}, {.8, 3.0}, {-1.2, .8}, {1.2, 3.5}, {-2.2, 2.0}, {2.1, 1.6}, {0, 2.7}};
        private final V3 C = v(0, 1.4, Zt - .9);
        private final List<Tubo> tubos = new ArrayList<>();
        private final List<G5Pecas.Braco> br = new ArrayList<>();
        private final List<LfPecas.PunhoK> pu = new ArrayList<>();

        Organ(Pedido p) {
            super(p, 67, D, 2.6);
            perto = 3.2f;
            cor = new float[] {1, .5f, .42f};
        }

        @Override
        void arma() {
            for (int i = 0; i < 27; i++) {
                double[] f = BOCAS[i % 11];
                V3 boca = v(f[0] + (r.d() - .5) * .5, f[1] + (r.d() - .5) * .4, 1.5 + .7 * r.d()), aim = v((r.d() - .5) * 1.3, .55 + 1.45 * r.d(), Zt - .75);
                Tubo k = new Tubo(-.04 + i / 25.0, i % 2 == 1 ? 1 : -1, boca, aim, .72 + .2 * r.d());
                if (k.bate() < D - .05) {
                    tubos.add(k);
                }
            }
            for (int i = 0; i < N; i++) {
                br.add(P.new Braco(pele, i % 2 == 0, false));
                pu.add(P.new PunhoK(i * 2.3 + 1));
            }
            double[][] tr = new double[8][];
            tr[0] = new double[] {D, .42, 5};
            for (int i = 0; i < 7; i++) {
                tr[i + 1] = new double[] {.1 + .15 * i, .13, 9};
            }
            treme(tr);
            List<It> a = new ArrayList<>(), j = new ArrayList<>(), e = new ArrayList<>(), V = new ArrayList<>(), g = new ArrayList<>(), l = lascas(r, 44, C, Z, o(D).vel(9).frente(18).g(.07));
            for (int i = 0; i < tubos.size(); i++) {
                Tubo k = tubos.get(i);
                double R = .62 + .25 * r.d(), dura = .2 + .08 * r.d();
                // the ring of steam left where each one came out
                a.add(anel(k.boca.clone(), k.aim.clone().sub(k.boca).norm(), R, k.t + Tubo.VI * .3, dura).g(.19).pua(.6).corre(-1.5).sem(r.d() * 9));
                if (i % 3 == 0) {
                    V3 d = v((r.d() - .5) * .7, (r.d() - .5) * .7, 1).norm();
                    a.add(anel(k.aim.clone(), d, .85 + .35 * r.d(), k.bate(), .22).g(.14).pua(.9).corre(2).sem(r.d() * 9));
                }
                if (i % 3 == 1) {
                    j.add(jato(k.boca.clone(), k.aim.clone(), .6, k.t + Tubo.VI * .3, .22).vai(.06).rabo(.8).boca(.8).sem(r.d() * 9));
                }
                if (i % 2 == 0) {
                    double x = .42 + .25 * r.d();
                    e.add(estouro(k.aim.clone().add(0, 0, .5), x, k.bate(), .18, r.d()));
                }
                l.addAll(lascas(r, 4, k.aim, Z, o(k.bate()).vel(6).frente(7).g(.055)));
                V.addAll(cotovelo(r, 2, v(k.l * 1.05, 1.8, -.7), k.t, .7));
            }
            a.add(anel(C.clone().add(0, 0, .5), Z, 3, D, .56).g(.13).pua(.95).corre(3).sem(3.2));
            P.roscas(9, 0, 180, a);
            P.roscas(7, 0, List.of(anel(C.clone().add(0, 0, .7), Z, 1.9, D, .3).g(.085).pua(1.1).corre(5).sem(6.1)));
            j.add(jato(v(-.9, 1.75, .8), C, 1, D - .07, .45).vai(.07).rabo(1).boca(.85).sem(7));
            j.add(jato(C, v(0, 1.7, Zt + 8), 1.7, D, .55).vai(.18).rabo(.8).boca(.4).sem(4.3));
            P.jatos(9, 0, 36, 34, j);
            e.add(estouro(C.clone().add(0, 0, .7), 1.3, D, .34, .41));
            P.estouros(9, 14, e);
            P.brasas(7, 8, 0, l);
            V.addAll(cotovelo(r, 24, v(-1.05, 1.8, -.7), D - .06, 1));
            P.vapor(VAPOR, 3, .7, .88, V);
            g.addAll(leva(r, 26, v(0, 0, Zt), o(D + .02).forca(10).leque(1.5).R(.52).dura(1.05).vy(2.4)));
            for (int i = 0; i < 16; i++) {
                g.addAll(leva(r, 1, v(0, 0, Zt), o(.1 + i * .06).forca(4.5).R(.3).dura(.6)));
            }
            P.vapor(POEIRA, 7, .4, .88, assenta(g)).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double k = su(s / .25) * (1 - su((s - D - .4) / .5)), q = s - D, tr = q > 0 ? exp(-q * 4.2) : 0;
            soma(c, .5 * k + tr, .5 * k, .3 * k, 3 * k + 9 * tr);
        }

        @Override
        void anda(double s) {
            double q = s - D;
            br.forEach(G5Pecas.Peca::some);
            pu.forEach(LfPecas.PunhoK::some);
            if (q < .36) {
                tira(true, true);
            }
            int k = 0;
            for (Tubo w : tubos) {
                double u = (s - w.t) / Tubo.VI;
                if (u <= 0 || u >= 1 || k >= N - 1) {
                    continue;
                }
                V3 de = ombro(w.l), ate;
                double sq, tam = w.tam;
                if (u < .28) {
                    double e = su(u / .28);
                    ate = de.clone().lerp(w.boca, e);
                    sq = e;
                    tam *= .45 + .55 * e;
                } else if (u < .55) {
                    double e = pow((u - .28) / .27, .8);
                    ate = w.boca.clone().lerp(w.aim, e);
                    sq = .5 * (1 - e);
                } else {
                    double e = su((u - .55) / .45);
                    ate = w.aim.clone().lerp(de, e);
                    sq = .5 * exp(-(u - .55) * 20);
                    tam *= 1 - .7 * e;
                }
                V3 d = w.aim.clone().sub(w.boca).norm();
                if (ate.dist(de) > .7) {
                    estica(br.get(k), de, ate.clone().mais(d, -.5 * tam), b().g(1.35).fino(1).mao(1.5).hk(.3).calo(.5 * sin(u * PI), cl(u / .55)).arco((w.boca.y - 1.8) * .55 * (u < .28 ? 0 : 1) * sin(cl((u - .1) / .9) * PI)));
                }
                pu.get(k++).poe(ate, d, tam, sq);
            }
            if (s > D - .16 && q < .36) {
                V3 de = ombro(-1), ate;
                double sq, tam = 1.3;
                if (s < D - .07) {
                    double e = su((s - D + .16) / .09);
                    ate = de.clone().add(-.35, -.3, .5 - .8 * e);
                    sq = e;
                    tam = 1.05;
                } else if (q < .1) {
                    ate = de.clone().add(-.35, -.3, -.3).lerp(C, eo(cl((s - D + .07) / .07), 1.6));
                    ate.z += q > 0 ? 1.4 * eo(q / .1, 2) : 0;
                    sq = q > 0 ? .5 * exp(-q * 14) : .2;
                } else {
                    double e = eo((q - .1) / .26, 2);
                    ate = C.clone().add(0, 0, 1.4).lerp(de.clone().add(-.3, -.3, .5), e);
                    sq = 0;
                    tam = mx(1.3, .75, e);
                }
                if (ate.dist(de) > .9) {
                    estica(br.get(N - 1), de, ate.clone().add(0, 0, -.5 * tam), b().g(1.7).fino(1).mao(2.1).hk(.3));
                }
                pu.get(N - 1).poe(ate, Z, tam, sq);
            }
            if (q < 0 && s > .08) {
                ilumina(v(0, 1.4, Zt - 1), .4 + .2 * sin(s * 70), 4);
            }
            if (q > 0) {
                ilumina(C, 1.9 * exp(-q * 8), 7);
                dobra(C, 6.5, 1, q, .4);
            }
            if (em(D, s)) {
                borra(C, .35, 5);
            }
            if (em(D + .25, s)) {
                clarao(C, CLARO, .22, 3);
            }
        }
    }

    // ---------- C: Leo Bazooka: both hands up through the sky in four corners and down on the target ----------
    static final class Leo extends LfGolpe {
        private static final double T0 = .16, SEG = .22, VOL = .4;
        private static final double[] Q = {0, .22, .44, .68, 1};
        private final V3 C = v(0, 1.35, Zt - .4);
        private final G5Pecas.Braco[] br = new G5Pecas.Braco[2];
        private final G5Pecas.Peca[] ma = new G5Pecas.Peca[2];
        private final V3[][] rota = new V3[2][];

        Leo(Pedido p) {
            super(p, 73, .5, 3.2, true);
            perto = 3.2f;
            cor = new float[] {1, .42f, .32f};
            ceu = true;
        }

        private double hora(int i) {
            return T0 + (B - T0) * Q[i];
        }

        // how far along its way a hand is: which stretch
        private static int trecho(double k) {
            int j = 0;
            while (j < 3 && k > Q[j + 1]) {
                j++;
            }
            return j;
        }

        private V3 lugar(int i, double k) {
            int j = trecho(k);
            return rota[i][j].clone().lerp(rota[i][j + 1], cl((k - Q[j]) / (Q[j + 1] - Q[j])));
        }

        @Override
        void arma() {
            treme(new double[] {B, .5, 4.4});
            List<It> R = new ArrayList<>(), J = new ArrayList<>(), V = new ArrayList<>(), l = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                int d = i == 0 ? -1 : 1;
                br[i] = P.new Braco(pele, i == 0, false);
                ma[i] = P.maoHaki(3.3);
                V3[] p = rota[i] = new V3[] {v(d, 1.75, 0), v(d * 3, 2.6, -1.6), v(d * 6.2, 5.2, 1.4), v(d * 3.6, 7.6, 6.4), v(d * .72, 1.55, Zt - .75)};
                for (int j = 0; j < 4; j++) {
                    V3 vai = p[j + 1].clone().sub(p[j]).norm();
                    J.add(jato(p[j], p[j + 1], .8 + .12 * j, hora(j), .42 + .06 * j).vai(hora(j + 1) - hora(j)).rabo(.85).boca(.8).sem(j * 2.1 + i * 4.7));
                    if (j == 0) {
                        continue;
                    }
                    // the corner: the air it was pushing goes on without it
                    V3 g = p[j].clone().sub(p[j - 1]).norm().sub(vai).norm();
                    R.add(anel(p[j].clone(), g, 1.45 + .2 * j, hora(j), .42).g(.16).pua(.85).corre(3).sem(j * 3.3 + i * 1.9));
                    for (int n = 0; n < 7; n++) {
                        V3 w = g.clone().vezes(5 + 4 * r.d()).add((r.d() - .5) * 4, (r.d() - .5) * 4, (r.d() - .5) * 4);
                        double t = hora(j) + .03 * r.d(), dura = .4 + .4 * r.d();
                        V.add(gomo(p[j].clone(), w, .2 + .22 * r.d(), t, dura).cresce(1.4));
                    }
                    l.addAll(lascas(r, 8, p[j], g, o(hora(j)).vel(5).frente(8).g(.06)));
                }
            }
            P.jatos(9, 0, 40, 40, J);
            R.add(anel(C.clone(), Z, 4.2, B, .62).g(.12).pua(.95).corre(3).sem(2.9));
            R.add(anel(v(0, .5, Zt), Y, 5, B + .03, .7).g(.10).pua(.6).corre(1.2).sem(6.8));
            P.roscas(9, 0, R);
            P.roscas(7, 0, List.of(anel(C.clone(), Z, 2.6, B, .32).g(.08).pua(1.1).corre(5).sem(7.7)));
            P.jatos(9, 0, List.of(jato(C, v(0, 1.9, Zt + 12), 2.4, B, .7).vai(.24).rabo(.8).boca(.45).sem(3.8)));
            P.estouros(9, 32, List.of(estouro(C, 1.8, B, .4, .16)));
            l.addAll(lascas(r, 60, C, Z, o(B).vel(11).frente(20).g(.08)));
            P.brasas(7, 4, 0, l);
            P.vapor(VAPOR, 5, .5, .88, V);
            P.vapor(POEIRA, 8, .45, .9, assenta(junta(leva(r, 34, v(0, 0, Zt), o(B + .02).forca(11).raio(1.6).R(.6).dura(1.2).vy(3)), leva(r, 12, v(0, 0, 4), o(B + .02).forca(5).raio(1.4).R(.42).dura(1).vy(3.6))))).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double sb = su((s - .05) / .3) * (1 - su((s - B + .12) / .14)), q = s - B, tr = q > 0 ? exp(-q * 3.8) : 0, k = su(s / .25) * (1 - su((q - .6) / .6));
            soma(c, 1.6 * k + 1.3 * tr, .4 * k, -.4 * sb + .2 * k, 6 * sb + 11 * tr);
            // it follows the hands up
            c.sobe += (float) (Math.toDegrees(Math.atan(2.3 / (Zt + 8))) * sb);
        }

        @Override
        void ceu(AtoTarde a, double s) {
            double q = s - B;
            a.tarde(.52 * su((s - .02) / .3) * (1 - su((q - .35) / 1.1)));
            a.v.set("uZen", .16f, .22f, .46f).set("uHor", .62f, .44f, .48f).set("uNuv", .90f, .66f, .62f);
            a.onda(q > 0 ? q * 22 : -1, .4 * exp(-q * 5));
            a.ola(q * 26, q > 0 ? .30 * exp(-q * 4) : 0, 2.4);
        }

        @Override
        void anda(double s) {
            double q = s - B;
            boolean on = s < B + SEG + VOL;
            escuro = .52 * su((s - .02) / .3) * (1 - su((q - .35) / 1.1));
            for (int i = 0; i < 2; i++) {
                br[i].visible = ma[i].visible = false;
                if (!on) {
                    continue;
                }
                tira(true, true);
                int l = i == 0 ? -1 : 1;
                V3 de = ombro(l), d, p;
                List<V3> pts = null;
                double tam;
                if (s < T0) {
                    // pushed into the shoulder
                    double k = su(s / T0);
                    p = de.clone().add(l * (.7 - .5 * k), -.1, .5 - .7 * k);
                    d = v(l * .5, .3, 1).norm();
                    tam = mx(.75, .5, k);
                } else {
                    double volta = q < SEG ? 0 : pow((q - SEG) / VOL, 1.2), k = q < SEG ? cl((s - T0) / (B - T0)) : max(1 - volta, .001);
                    int j = trecho(k);
                    p = lugar(i, k);
                    d = rota[i][j + 1].clone().sub(rota[i][j]).norm();
                    if (volta > 0) {
                        p.lerp(de, su((volta - .8) / .2));
                        tam = mx(1.15, .6, volta);
                    } else {
                        if (q > 0) {
                            p.x -= l * .12 * eo(q / .06, 2);
                            d = v(-l * .55, -.35, 1).norm();
                        }
                        tam = mx(.6, 1.15, k);
                    }
                    pts = new ArrayList<>(List.of(de.clone()));
                    for (int n = 1; n <= j; n++) {
                        pts.add(rota[i][n].clone().lerp(de, .25 * volta));
                    }
                    pts.add(p.clone());
                }
                if (pts != null && pts.get(0).dist(pts.get(pts.size() - 1)) > .6) {
                    // straight stretches, tight corners
                    List<V3> den = new ArrayList<>();
                    for (int n = 0; n < pts.size(); n++) {
                        V3 a = pts.get(n);
                        passo(den, a);
                        if (n < pts.size() - 1 && a.dist(pts.get(n + 1)) > .5) {
                            passo(den, a.clone().lerp(pts.get(n + 1), .12));
                            passo(den, a.clone().lerp(pts.get(n + 1), .88));
                        }
                    }
                    double pul = s * 9;
                    br[i].faz(den, u -> 1.55 + .35 * exp(-pow((((u * 3 - pul) % 1 + 1) % 1 - .5) / .16, 2)) - (u < .06 ? .2 : 0), .30, 0);
                }
                double bt = q > 0 ? exp(-q * 12) : 0, x = tam * (1 + .25 * bt);
                ma[i].visible = true;
                ma[i].scale.set(x, x, x);
                ma[i].pos.copy(p).mais(d, .1 * tam);
                ma[i].q.set(G5Pecas.rumo(d, Math.abs(d.y) > .9 ? v(0, 0, -1) : Y));
            }
            if (q > 0) {
                ilumina(C, 2.3 * exp(-q * 6), 9);
                dobra(C, 9, 1, q, .5);
            }
            if (em(B, s)) {
                borra(C, .4, 6);
                poeira(C, 1.6, 9, 1.5);
            }
            if (em(B + .25, s)) {
                clarao(C, CLARO, .24, 3);
            }
        }

        private static void passo(List<V3> l, V3 p) {
            if (l.isEmpty() || l.get(l.size() - 1).dist(p) > .04) {
                l.add(p);
            }
        }
    }

    // ---------- V: King Kong Gun ----------
    static final class King extends LfGolpe {
        private static final double EMP = .34, FIC = .62, ENC = .5, G = 2.5;
        private final V3 C = v(0, 2.9, Zt - 2.4);
        private G5Pecas.Braco br;
        private LfPecas.PunhoK pu;

        King(Pedido p) {
            super(p, 79, .07, 4.4, true);
            perto = 3.2f;
            cor = new float[] {1, .34f, .26f};
            ceu = true;
        }

        @Override
        void arma() {
            V3 A = v(-.9, 1.9, .6);
            br = P.new Braco(pele, true, false);
            pu = P.new PunhoK(7);
            treme(new double[] {B, .8, 2.6});
            P.jatos(9, 0, 70, 70, List.of(jato(A, C.clone(), 3.4, 0, .7).vai(.07).rabo(1).boca(.95).sem(2.8), jato(C.clone(), v(0, 3.2, Zt + 24), 5.6, B, 1.15).vai(.4).rabo(.8).boca(.5).sem(7.4)));
            P.roscas(9, 0, 400, List.of(anel(v(-.4, 2.3, 2), v(.05, .08, 1).norm(), 3.4, .02, .5).g(.12).pua(.8).corre(1.5).sem(4.9), anel(C.clone().add(0, 0, 2.6), Z, 7.6, B, .85).g(.11).pua(1).corre(4).sem(1.8),
                    anel(v(0, 3, Zt + 8), v(.05, 0, 1).norm(), 5.4, B + .2, .7).g(.12).pua(.7).corre(7).sem(8.3), anel(v(0, .6, Zt), Y, 9.5, B + .04, 1).g(.08).pua(.6).corre(1.5).sem(5.7)));
            P.roscas(7, 0, 340, List.of(anel(C.clone().add(0, 0, 2.7), Z, 5, B, .42).g(.08).pua(1.1).corre(7).sem(3.6)));
            P.estouros(9, 40, List.of(estouro(C.clone().add(0, -.4, 2.6), 3.6, B, .6, .52)));
            P.brasas(7, 6, 0, lascas(r, 130, C.clone().add(0, 0, 2), Z, o(B).vel(16).frente(34).g(.13)));
            P.fios(9, 3, riscos(r, 34, A, v(0, 3, Zt + 16), o(0).r0(2.6).r1(2.6).vai(.22).g(.15).dura(.32).giro(.2).de(.8)));
            P.vapor(VAPOR, 9, .9, .9, cotovelo(r, 44, v(-1.1, 1.9, -.8), .01, 1.6));
            List<It> g = new ArrayList<>();
            // along the trench the server opens
            for (int i = 0; i < 10; i++) {
                List<It> x = leva(r, 8, v(i % 2 == 1 ? .5 : -.5, 0, 3 + i * 3), o(B + .02 + i * .045).forca(8).raio(1.5 + .15 * i).R(.8 + .06 * i).dura(1.6).vy(6));
                x.forEach(k -> k.v.z += 4);
                g.addAll(x);
            }
            g.addAll(leva(r, 16, v(0, 0, -.5), o(.04).forca(7).R(.4).dura(.8)));
            P.vapor(POEIRA, 1, .55, .92, assenta(g)).chao();
        }

        @Override
        void camera(Lente c, double s) {
            double q = s - B, tr = q > 0 ? exp(-q * 2.8) : 0, k = su(s / .12) * (1 - su((q - 1.3) / .9));
            soma(c, 3.2 * k + 1.6 * tr, .1 + 1.6 * k, 1.1 * k, 14 * tr);
            c.sobe += (float) (Math.toDegrees(Math.atan(1.3 / (Zt + 9.6))) * k);
        }

        private double apaga(double q) {
            return q <= 0 ? 0 : .92 * su(q / .05) * (1 - su((q - 1.5) / 1.6));
        }

        @Override
        void ceu(AtoTarde a, double s) {
            double q = s - B;
            a.tarde(apaga(q));
            a.v.set("uZen", .055f, .045f, .12f).set("uHor", .42f, .13f, .12f).set("uNuv", .74f, .24f, .20f);
            if (q > 0) {
                a.furo(fora(v(0, 0, Zt + 6)), 24 + 120 * eo(q / 1.9, 2), exp(-q * .9));
            }
            a.onda(q > 0 ? q * 34 : -1, .6 * exp(-q * 3));
            a.ola(q * 36, q > 0 ? .7 * exp(-q * 2.2) : 0, 3.4);
        }

        @Override
        void anda(double s) {
            double q = s - B;
            br.visible = false;
            pu.some();
            escuro = apaga(q);
            if (s < FIC + ENC) {
                tira(true, false);
                V3 de = ombro(-1), ate;
                double tam, sq = 0, g;
                if (s < FIC) {
                    double e = eo(cl(s / B), 1.4);
                    ate = de.clone().add(-.35, -.2, -.2).lerp(C, e);
                    ate.z += q > 0 ? 4 * eo(cl(q / (EMP - B)), 2) : 0;
                    tam = mx(1.1, G, pow(cl(s / B), .8)) + .5 * (q > 0 ? exp(-q * 9) * cos(q * 26) : 0);
                    sq = q > 0 ? .5 * exp(-q * 9) : .3 * (1 - e);
                    g = mx(1.7, 4.6, e);
                } else {
                    double k = pow((s - FIC) / ENC, 1.3);
                    ate = C.clone().add(0, 0, 4).lerp(de.clone().add(-.3, -.3, .5), k);
                    tam = mx(G, .75, su(k * 1.1));
                    g = mx(4.6, 1.7, k);
                }
                V3 d = rumo(de, ate);
                if (ate.dist(de) > .8) {
                    estica(br, de, ate.clone().mais(d, -.6 * tam), b().g(mx(1.7, g, .45)).fino(1).mao(g).hk(.22).calo(q < .14 ? 2.2 : 0, cl(s / B)).am(s > FIC ? .7 * sin(cl((s - FIC) / ENC) * PI) : 0, 2, s * 30));
                }
                pu.poe(ate, d, tam, sq);
            }
            if (q > 0) {
                ilumina(C.clone().add(0, 0, 3), 3.2 * exp(-q * 2.6), 17);
                dobra(v(0, 2.6, Zt), 17, 1, q, .7);
            }
            if (em(B, s)) {
                borra(C, .5, 9);
                poeira(v(0, 0, Zt + 5), 2.4, 16, 2.8);
            }
            if (em(B + .45, s)) {
                clarao(C, CLARO, .3, 4);
            }
        }
    }
}
