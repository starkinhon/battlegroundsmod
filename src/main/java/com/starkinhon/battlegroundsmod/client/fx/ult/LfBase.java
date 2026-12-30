// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.POEIRA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.anel;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.b;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estica;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.estouro;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.fio;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.jato;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.junta;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.lascas;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.leva;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.o;
import static com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.riscos;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;
import static java.lang.Math.PI;
import static java.lang.Math.exp;
import static java.lang.Math.max;
import static java.lang.Math.pow;
import static java.lang.Math.sin;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.It;
import com.starkinhon.battlegroundsmod.client.fx.ult.LuffyPele.Pedido;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

// Luffy with no Gear (forja/luffy-remake golpes/base.js): pure rubber. The arm is his own skin stretched, the force runs
// inside it as a lump until the fist, and there is air only where the punch went.
final class LfBase {
    private static final float[] CLARO = {1, .98f, .9f};

    private LfBase() {
    }

    // ---------- Z: Pistol ----------
    static final class Pistol extends LfGolpe {
        private G5Pecas.Braco br;

        Pistol(Pedido p) {
            super(p, 71, .12, 2);
        }

        @Override
        void arma() {
            V3 A = v(-.36, 1.35, .4), C = alvo, m = A.clone().lerp(C, .35);
            br = P.new Braco(pele, true, false);
            treme(new double[] {B, .10, 9});
            P.jatos(5, 0, List.of(jato(m, C, .42, .035, .30).vai(.085).rabo(.55).boca(.5).sem(2.2)));
            P.roscas(5, 0, List.of(anel(C, Z, .95, B, .34).g(.15).pua(.75).corre(1.5).sem(1.7)));
            P.estouros(5, 22, List.of(estouro(C.clone().add(0, 0, .1), .46, B, .28, .31)));
            P.brasas(5, 4, 0, lascas(r, 22, C, Z, o(B).vel(5).frente(7).g(.045)));
            P.fios(5, 1, riscos(r, 12, A.clone().lerp(C, .4), C, o(.03).r0(.3).r1(.35).g(.03).dura(.2)));
            P.vapor(POEIRA, 2, .3, .8, assenta(junta(leva(r, 9, v(0, 0, Zt), o(B).forca(3).R(.26).dura(.6).vy(.8)), leva(r, 5, v(0, 0, -.4), o(.02).forca(1.6).R(.2).dura(.5).vy(.5))))).chao();
            P.roscas(5, 0, List.of(anel(v(-.36, 1.35, .15), v(-.2, .1, 1), .42, .53, .22).g(.14).pua(.5).sem(4)));
        }

        @Override
        void anda(double s) {
            br.visible = false;
            if (s >= 0 && s < .67) {
                tira(true, false);
                V3 de = ombro(-1);
                double q = s - .2, k = s < B ? su(s / B) : q < 0 ? 1 : volta(q), fl = s - B;
                V3 ate = de.clone().lerp(alvo, max(.055, k));
                if (s < B) {
                    ate.y += .25 * sin(k * PI);
                }
                estica(br, de, ate, b().mao(1.18 + .5 * exp(-pow((s - B) / .05, 2)))
                        .calo(s < B ? .75 : fl < .1 ? .75 * (1 - fl / .1) : q > 0 ? .3 * (1 - k) : 0, s < B ? cl(s / B * 1.02) : q > 0 ? 1 - cl(q / .3) : 1 - fl * 6)
                        .am(s < B ? .10 * (1 - k) : q < 0 ? .16 * exp(-fl * 9) : .55 * sin(cl(q / .45) * PI), 1.6, s * (q > 0 ? 34 : 60)));
            }
            double f = s - B;
            if (f > 0) {
                ilumina(alvo, .9 * exp(-f * 14), 3);
                dobra(alvo, 2.1, .55, f, .22);
            }
            if (em(B, s)) {
                clarao(alvo, CLARO, .08, 2);
            }
        }
    }

    // ---------- X: Gatling ----------
    // One punch of the rain.
    private record Soco(double t, double vi, int l, V3 aim, double arco, double lado, double n) {
        double bate() {
            return t + vi * .42;
        }
    }

    static final class Gatling extends LfGolpe {
        private static final double D = 1;
        private static final int N = 12;
        private final List<Soco> socos = new ArrayList<>();
        private final List<G5Pecas.Braco> br = new ArrayList<>();
        private final V3 C = v(0, 1.1, Zt - .28);

        Gatling(Pedido p) {
            super(p, 19, D, 2.4);
        }

        @Override
        void arma() {
            for (int i = 0; i < 46; i++) {
                double q = i / 48.0;
                int l = i % 2 == 1 ? 1 : -1;
                double vi = .20 * (.85 + .4 * r.d());
                Soco k = new Soco(q, vi, l, v((r.d() - .5) * .95, .55 + 1.15 * r.d(), Zt - .25 + .1 * r.d()), (r.d() - .35) * 1.3, (r.d() - .5) * 1.5 + l * .45, .5 + r.d());
                if (k.bate() < D - .05) {
                    socos.add(k);
                }
            }
            for (int i = 0; i < N; i++) {
                br.add(P.new Braco(pele, i % 2 == 0, false));
            }
            treme(new double[][] {{D, .13, 8}, {.15, .045, 9}, {.35, .045, 9}, {.55, .045, 9}, {.75, .045, 9}, {.9, .045, 9}});
            List<It> e = new ArrayList<>(), a = new ArrayList<>(), f = new ArrayList<>(), g = new ArrayList<>();
            for (int i = 0; i < socos.size(); i += 2) {
                Soco k = socos.get(i);
                double R = .22 + .16 * r.d(), dura = .16 + .08 * r.d();
                e.add(estouro(k.aim, R, k.bate(), dura, r.d()));
            }
            P.estouros(5, 10, e);
            for (int i = 1; i < socos.size(); i += 4) {
                Soco k = socos.get(i);
                V3 d = v(k.lado * -.2, (r.d() - .5) * .5, 1).norm();
                double R = .45 + .3 * r.d(), dura = .2 + .06 * r.d();
                a.add(anel(k.aim, d, R, k.bate(), dura).g(.13).pua(.7).corre(1).sem(r.d() * 9));
            }
            P.roscas(5, 0, 170, a);
            for (Soco k : socos) {
                f.addAll(riscos(r, 2, v(k.l * .4 + k.lado * .6, 1.4 + k.arco * .5, Math.min(2.2, Zt * .4)), k.aim, o(k.t + .03).r0(.05).r1(.22).g(.05).dura(.16).vai(.04).de(.4)));
            }
            P.fios(5, 8, 14, f);
            P.jatos(5, 0, List.of(jato(v(-.36, 1.4, Math.min(1.6, Zt * .3)), C, .5, D - .07, .3).vai(.07).rabo(.7).sem(1.2)));
            P.roscas(5, 0, List.of(anel(C, Z, 1.15, D, .36).g(.16).pua(.85).corre(2).sem(5.1)));
            P.estouros(5, 22, List.of(estouro(C.clone().add(0, 0, .15), .62, D, .3, .77)));
            P.brasas(5, 9, 0, lascas(r, 30, C, Z, o(D).vel(6).frente(8)));
            g.addAll(leva(r, 10, v(0, 0, Zt), o(D).forca(3.6).R(.3).dura(.7)));
            for (int i = 0; i < 9; i++) {
                g.addAll(leva(r, 1, v(0, 0, Zt), o(.1 + i * .1).forca(2.2).R(.2).dura(.5)));
            }
            P.vapor(POEIRA, 6, .3, .8, assenta(g)).chao();
        }

        @Override
        void anda(double s) {
            br.forEach(G5Pecas.Peca::some);
            if (s > 0 && s < D + .3) {
                tira(true, true);
            }
            int k = 0;
            for (Soco w : socos) {
                double q = (s - w.t) / w.vi;
                if (q <= 0 || q >= 1 || k >= N - 1) {
                    continue;
                }
                double e = q < .42 ? su(q / .42) : 1 - su((q - .42) / .58);
                if (e < .06) {
                    k++;
                    continue;
                }
                V3 de = ombro(w.l), ate = de.clone().lerp(w.aim, e);
                ate.x += w.lado * sin(e * PI) * .8;
                estica(br.get(k++), de, ate, b().mao(1.18).calo(.35 * (1 - e), e).arco(w.arco * e * .8).am(.18, w.n, w.t * 40 + s * 20));
            }
            if (s > D - .1 && s < D + .3) {
                V3 de = ombro(-1);
                double e = s < D ? su((s - D + .1) / .1) : 1 - eo((s - D - .1) / .2, 2) * (s > D + .1 ? 1 : 0);
                if (e > .06) {
                    estica(br.get(N - 2), de, de.clone().lerp(C, e), b().mao(1.3).calo(.7 * (1 - e) + .1, e).am(.1 * (1 - e), 1.5, s * 40));
                }
            }
            double f = s - D;
            if (f > 0) {
                ilumina(C, 1.1 * exp(-f * 12), 3.4);
                dobra(C, 2.6, .6, f, .24);
            }
            if (em(D, s)) {
                clarao(C, CLARO, .1, 2);
            }
        }
    }

    // ---------- C: Bazooka ----------
    static final class Bazooka extends LfGolpe {
        private static final double T1 = .22;
        private final G5Pecas.Braco[] br = new G5Pecas.Braco[2];
        private final G5Pecas.Peca[] ma = new G5Pecas.Peca[2];
        private final V3 C = v(0, 1.12, Zt - .32);

        Bazooka(Pedido p) {
            super(p, 33, .32, 2.3);
        }

        @Override
        void arma() {
            for (int i = 0; i < 2; i++) {
                br[i] = P.new Braco(pele, i == 0, false);
                ma[i] = P.mao(pele, false);
                ma[i].u.set("uHk", 0);
            }
            treme(new double[] {B, .16, 7});
            List<It> f = new ArrayList<>();
            for (int l = -1; l <= 1; l += 2) {
                f.addAll(riscos(r, 8, v(l * .9, 1.7, -2.6), v(l * .3, 1.2, Zt - .6), o(T1).r0(.12).r1(.3).vai(.09).g(.075).dura(.17).de(.75).giro(.15)));
            }
            P.fios(5, 3, f);
            P.roscas(5, 0, List.of(anel(C.clone().add(0, 0, .2), Z, 2.1, B, .46).g(.13).pua(.5).corre(5).sem(2.6), anel(C.clone().add(0, 0, 1.6), Z, 1.25, B + .05, .4).g(.17).pua(.35).corre(8).sem(7.7)));
            P.estouros(5, 26, List.of(estouro(C.clone().add(0, 0, .25), .95, B, .34, .12).chato(1.1)));
            P.vapor(POEIRA, 3, .35, .85, assenta(junta(leva(r, 22, v(0, 0, Zt), o(B).forca(8).leque(1.3).R(.42).dura(.9).vy(1.4)), leva(r, 8, v(0, 0, -.3), o(B - .04).forca(2.4).R(.26).dura(.6))))).chao();
            P.brasas(5, 2, 0, lascas(r, 34, C, Z, o(B).vel(6).frente(12)));
        }

        @Override
        void anda(double s) {
            boolean vis = s > 0 && s < B + .56;
            for (int i = 0; i < 2; i++) {
                br[i].visible = false;
                ma[i].visible = vis;
                if (!vis) {
                    continue;
                }
                tira(true, true);
                int l = i == 0 ? -1 : 1;
                V3 de = ombro(l), tr = v(l * 1.05, 1.95, -3.4), al = C.clone().add(l * .24, 0, -.12), ate;
                if (s < T1) {
                    ate = de.clone().lerp(tr, max(.2, eo(s / T1, 2)));
                } else if (s < B) {
                    double k = pow((s - T1) / (B - T1), 1.5);
                    ate = tr.clone().lerp(al, k);
                    ate.y += .5 * sin(k * PI);
                    ate.x += l * .5 * sin(k * PI);
                } else if (s < B + .16) {
                    ate = al.clone().add(0, 0, .3 * sin(cl((s - B) / .16) * PI));
                } else {
                    ate = de.clone().lerp(al, max(.07, volta((s - B - .16) * 1.15)));
                }
                double q = s - B - .16;
                V3 d = estica(br[i], de, ate, b().mao(.95).am(s < T1 ? .12 * sin(s * 60) : q > 0 ? .5 * sin(cl(q / .4) * PI) : .06, 1.4, s * 30 + i * 2)
                        .calo(s > T1 && s < B ? .5 : 0, cl((s - T1) / (B - T1))));
                float am = (float) (s > B && s < B + .16 ? exp(-(s - B) * 14) : 0);
                ma[i].pos.copy(ate).mais(d, .1);
                ma[i].q.set(G5Pecas.rumo(s < T1 ? v(0, .4, 1).norm() : Z));
                ma[i].scale.set(.36, .36, .36);
                ma[i].u.set("uAma", am, 0, -am);
            }
            double f = s - B;
            if (f > 0) {
                ilumina(C, 1.3 * exp(-f * 11), 4.5);
                dobra(C, 4, .8, f, .32);
            }
            if (em(B, s)) {
                clarao(C, CLARO, .12, 3);
                borra(C, .18, 4);
            }
        }
    }

    // ---------- V: Rifle ----------
    static final class Rifle extends LfGolpe {
        private G5Pecas.Braco br;
        private LfPecas.Helice he;
        private LfPecas.Flor fl;

        Rifle(Pedido p) {
            super(p, 55, .13, 2.2);
        }

        @Override
        void arma() {
            V3 C = alvo, A = v(-.36, 1.35, .5);
            br = P.new Braco(pele, true, false);
            he = P.new Helice(.4);
            fl = P.new Flor();
            treme(new double[] {B, .15, 7});
            P.jatos(5, 0, 90, 44, List.of(jato(A, C, .62, .02, .42).vai(.11).rabo(.8).torce(26).boca(.3).sem(3.4)));
            P.estouros(5, 24, List.of(estouro(C.clone().add(0, 0, .1), .62, B, .3, .52)));
            List<It> gi = new ArrayList<>();
            for (int i = 0; i < 46; i++) {
                double w = i * 2.4 + r.d(), q = .35 + .9 * r.d(), e = 1.7 + 1.4 * r.d(), z = C.z - .3 + 1.8 * r.d(), vai = 1.2 + 1.1 * r.d(), t = B + .05 * r.d(), dura = .24 + .22 * r.d();
                gi.add(fio(v(Math.cos(w) * q, C.y + sin(w) * q, z), v(Math.cos(w + e) * q * 1.9, C.y + sin(w + e) * q * 1.9, z + vai), 1.6, t, dura, .6, .05 + .06 * r.d()));
            }
            P.fios(5, 4, gi);
            P.brasas(5, 2, 0, lascas(r, 30, C, Z, o(B).vel(6).frente(10)));
            P.vapor(POEIRA, 8, .4, .85, assenta(leva(r, 16, v(0, 0, Zt), o(B).forca(5).R(.34).dura(.8).vy(1.6)))).chao();
        }

        @Override
        void anda(double s) {
            br.visible = false;
            if (s >= 0 && s < B + .69) {
                tira(true, false);
                V3 de = ombro(-1);
                double q = s - B - .22, k = s < B ? su(s / B) : q < 0 ? 1 : volta(q), tw = s < B ? 34 * (1 - .4 * k) : 20 * (1 - su((s - B) / .24));
                estica(br, de, de.clone().lerp(alvo, max(.055, k)), b().g(1.25).mao(1.5).fino(.85).torce(tw + (q < 0 ? s * 40 : 0)).am(q > 0 ? .5 * sin(cl(q / .45) * PI) : .05, 1.5, s * 34)
                        .dobra(s < B + .2 ? .18 : 0));
            }
            he.em(s, ombro(-1), alvo);
            fl.em(s - B, alvo);
            double f = s - B;
            if (f > 0) {
                ilumina(alvo, 1.2 * exp(-f * 11), 4);
                dobra(alvo, 3, .6, f, .28);
            }
            if (em(B, s)) {
                clarao(alvo, CLARO, .1, 2);
            }
        }
    }
}
