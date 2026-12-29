// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.rumo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaterniond;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fogo;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Estrela;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// Shift+X: Star Gun (golpes/star_gun.js). A spinning top with a fist that catches fire, an uppercut that knocks cartoon
// stars out of whoever takes it, a twinkle in the sky, and head first into the ground.
final class G5Star extends G5Golpe {
    private static final double INI = .7, FOGO = INI + .26, BATE = INI + .72, LARGA = BATE + .13, BRILHA = LARGA + .85, VOLTA = BRILHA + .22, FINCA = VOLTA + .42, SAI = FINCA + .75,
            FIM = SAI + 1.2, VOLTAS = 3.15, NUNCA = 1e5;

    private record Dado(double s, V3 ve, double g, double r, double y, double gorda, double vida) {
    }

    private final double anda;
    private int pego = -1;
    // it missed; there was no sky to send them to; they died up there
    private double perde = NUNCA, morreu = NUNCA;
    private Estrela voo;
    // where the blow lands (the target's feet)
    private V3 onde;
    private double alto;
    private V3 queda;
    private final Braco braco;
    private final Peca punho;
    private final Fogo roda = P.new Fogo(.2), sobe = P.new Fogo(.7);
    private final Fitas fitas = P.new Fitas();
    private final G5Pecas.Estrela[] estrelas = new G5Pecas.Estrela[13];
    private final Dado[] dados = new Dado[13];
    private final G5Pecas.Estrela plim = P.new Estrela(.3);
    private final Onda bate = P.new Onda(.39), bate2 = P.new Onda(.81, new float[] {1.15f, 1.12f, 1.05f}, new float[] {1, .72f, .30f}),
            piao = P.new Onda(.19, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1});
    private final Clarao clarao = P.new Clarao(151);
    private static final float[] PO = {.80f, .68f, .50f}, PO_E = {.52f, .40f, .28f};
    private final Nuvem po = P.new Nuvem(11.3, PO, PO_E), poFinca = P.new Nuvem(12.1, PO, PO_E);
    private final Carta kaboom = P.palavra(G5Pecas.KABOOM), thwack = P.palavra(G5Pecas.THWACK), boing = P.palavra(G5Pecas.BOING);
    private final Carta[] tontas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};
    private static final List<Chave> POSE = pose(), DELE = dele();

    G5Star(int dono, int alvo, Vec3 pes, Vec3 dir, double anda, double now) {
        super(dono, alvo, pes, dir, INI, now);
        this.anda = anda;
        G5Pecas.Pele pele = G5Cena.pele(dono);
        braco = P.new Braco(pele, true, false);
        punho = P.mao(pele, true);
        onde = v(0, 0, anda + 2.7);
        Sorte r = new Sorte(77);
        for (int i = 0; i < 13; i++) {
            double a = i / 13.0 * 6.283 + r.d() * .5, vz = 1.5 + r.d() * 5, s = .20 + r.d() * .34;
            V3 ve = v(Math.cos(a) * (3 + r.d() * 5), 5 + r.d() * 8, vz + Math.sin(a) * 4);
            dados[i] = new Dado(s, ve, 14 + r.d() * 5, (r.d() - .5) * 14, (r.d() - .5) * 9, .44 + r.d() * .16, 1.1 + r.d() * .8);
            estrelas[i] = P.new Estrela(dados[i].gorda);
        }
        luzCor = new float[] {1, .52f, .16f};
        luzBr = .5f;
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave pe(double t, double r, double l) {
        return K(t).fr(-3.4, 0, r).fl(3.4, 0, l);
    }

    private static Chave gira(double t) {
        return K(t).fr(-1.6, 0, 0).fl(1.6, 0, 0);
    }

    private static List<Chave> pose() {
        List<Chave> k = new ArrayList<>(List.of(parado(0), pe(2, -1.6, 1.6).hip(0, 10, 0).cy(52).lean(8).R(.75, -.1, .6).L(-.4, .1, -.8).hp(0).ease(OUT),
                pe(3.2, -1.6, 1.6).hip(0, 9.8, 0).cy(56).lean(10).R(.78, -.1, .55).L(-.4, .1, -.8).hp(0).ease(LINEAR),
                gira(5.4).hip(0, 11.4, 0).cy(0).lean(6).tilt(10).R(-1, .12, 0).L(1, .3, 0).hp(0).ease(IN),
                gira(tq(BATE) - 3).hip(0, 11, 0).cy(0).lean(8).tilt(12).R(-1, -.1, 0).L(1, .4, 0).hp(0).ease(LINEAR),
                pe(tq(BATE) - 1, -2, 2.6).hip(0, 8.6, 0).cy(-40).lean(14).tilt(6).R(-.9, -.6, .1).L(.6, .2, .6).hp(0),
                pe(tq(BATE) + .4, -3, 3).hip(0, 10.6, 1.6).cy(30).lean(-4).tilt(-6).R(0, .35, 1).L(.5, -.3, -.8).hp(6).ease(IN),
                pe(tq(LARGA), -3, 3).hip(0, 10.8, 1.8).cy(34).lean(-6).tilt(-6).R(.05, .45, 1).L(.5, -.3, -.8).hp(8).ease(LINEAR)));
        k.add(K(tq(LARGA) + 2).hip(0, 12, 1).fr(-3, 3, -2).fl(3, 5, 2).cy(60).lean(-16).R(.4, 1, .3).L(.5, -.8, -.4).hp(20).ease(OUT));
        k.add(K(tq(LARGA) + 6).hip(0, 12, 0).fr(-3, 0, -1).fl(3, 2, 2).cy(50).lean(-14).R(.2, 1, .1).L(.5, -.8, -.3).hp(26));
        k.add(olha(tq(BRILHA) - 1).hip(0, 11.6, 0).lean(-12).tilt(0).R(-.02, .62, .5).L(.6, -.75, .2).hp(34));
        k.add(olha(tq(VOLTA) + 2).hip(0, 11.6, 0).lean(-13).R(-.02, .64, .5).L(.6, -.75, .2).hp(38));
        k.add(olha(tq(FINCA)).hip(0, 11.4, 0).lean(0).R(-.05, .6, .5).L(.6, -.75, .2).hp(4));
        for (int i = 0; i < 5; i++) {
            boolean m = i % 2 == 1;
            k.add(K(tq(FINCA) + 6 + i * 3.6).hip(0, m ? 11 : 10, 0).fr(-3.2, 0, 0).fl(3.2, 0, .6).lean(m ? 20 : 10).R(-.05, .3, 1).L(.3, -.55, .75).hp(m ? 0 : -8));
        }
        k.add(parado(tq(FIM) - 1));
        return G5Boneco.fill(k);
    }

    private static Chave olha(double t) {
        return K(t).fr(-3, 0, -.6).fl(3, 0, .8);
    }

    private static List<Chave> dele() {
        List<Chave> k = new ArrayList<>(List.of(parado(0), K(tq(BATE)).hip(0, 10.6, -1).fr(-3, 0, -3).fl(3, 0, 1).lean(-4).R(-.3, .5, .8).L(.2, .5, .8),
                K(tq(BATE) + .6).hip(0, 12, -1).fr(-3, 2, 1).fl(3, 3, 2).lean(-34).R(-.8, -.2, .5).L(.8, -.2, .5).hp(40).ease(IN),
                K(tq(LARGA)).hip(0, 12.4, -1.4).fr(-3, 3, 2).fl(3, 4, 3).lean(-40).R(-.8, -.3, .5).L(.8, -.3, .5).hp(46).ease(LINEAR),
                K(tq(LARGA) + 3).hip(0, 12, 0).fr(-3.4, 8, 6).fl(3.4, 12, 5).lean(-80).R(-.8, -.6, -.2).L(.8, -.6, -.2).hp(20).ease(OUT), tabua(tq(VOLTA)), tabua(tq(FINCA))));
        for (int i = 0; i < 6; i++) {
            boolean m = i % 2 == 1;
            // legs kicking in the air
            k.add(K(tq(FINCA) + 1.5 + i * 2.2).hip(0, 12, 0).fr(-3, m ? 3 : .6, m ? 4 : -4).fl(3, m ? .6 : 3, m ? -4 : 4).lean(0).R(-.7, .6, .2).L(.7, .6, .2).hp(0));
        }
        k.add(K(tq(SAI)).hip(0, 12, 0).fr(-3, 1, 0).fl(3, 1, 0).R(-.6, .8, 0).L(.6, .8, 0));
        k.add(K(tq(SAI) + 7).hip(0, 3.2, -2).fr(-3.6, 0, 9).fl(3.8, 0, 9.6).lean(0).R(-.5, -.85, .1).L(.5, -.85, .1).hp(-6));
        k.add(K(9999).hip(0, 3.2, -2).fr(-3.6, 0, 9).fl(3.8, 0, 9.6).lean(4).tilt(4).R(-.5, -.85, .1).L(.5, -.85, .1).hp(-10));
        return G5Boneco.fill(k);
    }

    // stiff as a board, arms over the head
    private static Chave tabua(double t) {
        return K(t).hip(0, 12, 0).fr(-3, 1, 0).fl(3, 1, 0).lean(0).R(-.35, 1, 0).L(.35, 1, 0).hp(0);
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        switch (qual) {
            case LuffyG5.LUGAR -> {
                queda = p;
                alto = n;
            }
            case LuffyG5.BATE -> {
                pego = (int) n;
                onde = p;
                voo = queda == null ? null : new Estrela(p, queda, dir.clone().norm(), alto);
            }
            case LuffyG5.PERDE -> {
                if (n > 1) {
                    morreu = quando;
                } else {
                    perde = quando;
                }
            }
            default -> {
            }
        }
    }

    @Override
    G5Boneco corpo(int id) {
        return id == pego ? inim : null;
    }

    @Override
    int quanto(int id) {
        return id == pego ? inimQuanto : 0;
    }

    @Override
    boolean persegue(int id) {
        return id == alvo || id == pego;
    }

    @Override
    double fim() {
        return perde < NUNCA ? LARGA + 1.4 : FIM;
    }

    @Override
    float perto() {
        return 3.2f;
    }

    @Override
    double livre() {
        return INI + 25 / 20.0;
    }

    private double z(double t) {
        return anda * su((t - INI - .2) / .48);
    }

    @Override
    V3 leva(double tk) {
        return v(0, 0, z(INI + tk / 20));
    }

    // ---------- the frame ----------

    private static double giro(double t) {
        double k = (t - INI - .14) / (BATE - INI - .14);
        return k <= 0 || k >= 1 ? 0 : (1 - Math.pow(k, 1.35)) * VOLTAS * 6.2832;
    }

    @Override
    void quadro(double t) {
        fitas.zera();
        double z = z(t), gy = giro(t), q = pego >= 0 ? t - BATE : -1;
        boolean rod = t > INI + .16 && t < BATE;
        luffy.pose(POSE, tq(t));
        luffy.poe(0, rod ? .12 : 0, z, gy);
        if (rod) {
            // the top wobbles
            luffy.tomba(new Quaterniond().setAngleAxis(.1, Math.cos(t * 9), 0, Math.sin(t * 9)), 0);
        }
        luffy.amassa(1 + mola(INI, -.14, 20, 6) + mola(BATE, .16, 28, 7));

        double vol = su((t - INI - .1) / .45) * (1 - su((t - LARGA - .3) / .3)), al = 0, fs = .27;
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0), dir = luffy.praOnde(luffy.armR, 0, -1, 0), hp = om.clone(), cima = v(0, 1, 0);
        luffy.armR.visible = vol <= .02;
        if (vol > .02) {
            fs = mx(.27, 1.35, vol) * (t > BATE && t < LARGA ? 1.08 : 1);
            hp.mais(dir, mx(.62, 2.1, vol));
            hp.y = Math.max(hp.y, fs * .45);
            if (t > BATE - .02 && t < LARGA) {
                hp.lerp(v(pego >= 0 ? onde.x : 0, onde.y + 1.35, onde.z - .7), .75);
            }
            V3 d = rod ? dir.clone().cross(cima).lerp(dir, .35).norm() : t > LARGA ? dir : v(0, .45, .9).norm();
            float hk = (float) (su((t - FOGO + .12) / .16) * (1 - su((t - LARGA - .3) / .2)));
            al = su((t - FOGO) / .14) * (1 - su((t - LARGA - .12) / .3));
            punho.visible = true;
            punho.pos.copy(hp);
            punho.q.set(rumo(d));
            punho.scale.set(fs, fs, fs);
            punho.u.set("uHk", hk).set("uBri", (float) (.6 * al));
            V3 pul = hp.clone().mais(d, -fs * .42);
            braco.faz(List.of(om, om.clone().lerp(pul, .5).add(0, .08, 0), pul), u -> 1 + (1.1 * vol + 1.2 * vol * u) * Math.sin(Math.min(1, u * 1.4 + .15) * 1.57), hk > .5 ? .45 : 2);
        }
        // the fire lies round him while he spins and stands up in the uppercut
        if (rod && al > 0) {
            V3 c = v(0, hp.y, z);
            double x = hp.x, y = hp.z - z;
            roda.poe(c, v(1, 0, 0), v(0, 0, -1), Math.max(.6, Math.hypot(x, y)), -Math.atan2(y, x), -mx(.3, 3.4, su((t - FOGO) / .25)), fs * .52, al);
        }
        if (t >= BATE - .03 && t < LARGA + .42) {
            sobe.poe(v(.1, onde.y + 2.3, onde.z - 2.3), v(0, 0, 1), cima, 1.75, mx(-.5, 1.15, su((t - LARGA) / .12)), mx(.6, 2.6, su((t - BATE + .03) / .05)), .85, al);
        }
        if (rod) {
            Sorte r = new Sorte(8);
            double f = .8 * su((t - INI - .16) / .15);
            for (int i = 0; i < 11; i++) {
                double l = .7 + r.d() * 1.7, y = .15 + r.d() * 2.2, L = 1 + r.d() * 1.6, a0 = gy + r.d() * 6.283;
                V3 an = null;
                for (int j = 0; j <= 7; j++) {
                    double a = a0 + L * j / 7;
                    V3 c = v(Math.sin(a) * l, y, z + Math.cos(a) * l);
                    if (an != null) {
                        fitas.trecho(an, c, .05 * (1 - (j - 1) / 7.0), .05 * (1 - j / 7.0), f, f, G5Pecas.BRANCO, true);
                    }
                    an = c;
                }
            }
        }
        double wp = rod ? (t - INI - .16) / .4 % 1 : -1;
        piao.poe(v(0, .2 + wp * .8, z), cima, 1.2 + wp * 1.1, .35, wp);

        V3 nu = onde.clone().add(0, 1.75, -.2);
        if (pego >= 0) {
            clarao.poe(nu, .8, q / .2);
            bate.poe(nu, v(0, .75, .65), .8 + 3 * eo(q / .4), .25 + .9 * eo(q / .4), q / .44);
            bate2.poe(nu.clone().add(0, 1.4, .5), v(0, 1, .3), .8 + 2.6 * eo((q - .1) / .35), .8, q > .1 ? (q - .1) / .38 : -1);
            double g = eo(q / .4);
            po.poe(onde.clone().add(0, .12, -.8), .8 + 1.6 * g, .18 + .3 * g, .8 + 1.6 * g, q > 0 ? su((q - .06) / .46) : 1);
            kaboom.pula(q - .03, .75, onde.clone().add(-2.5, 3.9, 0), 2.3, .1);
            chove(t - LARGA + .06);
            treme(BATE, onde, 1.4);
        }
        alvoDoGolpe(t, q);
        fitas.manda();
        luz.copy(q > 0 ? nu : hp);
        luzAlc = q > 0 ? 8 : 5;
        luzF = (float) (q > 0 ? .28 * Math.exp(-q * 6) : .55 * al);
    }

    // the stars: each one of its own size, they bounce on the ground
    private void chove(double ws) {
        for (int i = 0; i < 13; i++) {
            Dado d = dados[i];
            Peca g = estrelas[i].g;
            double w = ws - i * .004;
            g.visible = w > 0 && w < d.vida;
            if (!g.visible) {
                continue;
            }
            double vy = d.ve.y, y = 1.8 + vy * w - d.g * w * w / 2, h = d.s * .6, t1 = (vy + Math.sqrt(vy * vy + 2 * d.g * (1.8 - h))) / d.g;
            if (w > t1) {
                double v2 = (d.g * t1 - vy) * .55, k = w - t1;
                y = h + (k < 2 * v2 / d.g ? v2 * k - d.g * k * k / 2 : 0);
            }
            double kx = Math.min(w, t1 + .5), s = Math.max(.001, d.s * elas(w / .2, 1.4) * (1 - su((w - d.vida + .2) / .2)));
            g.pos.set(onde.x + d.ve.x * kx, onde.y + y, onde.z - .2 + d.ve.z * kx);
            g.q.rotationXYZ(d.y * w * .4, d.y * w, d.r * w);
            g.scale.set(s, s, s);
        }
    }

    private void alvoDoGolpe(double t, double q) {
        inimQuanto = 0;
        if (q < 0 || t > morreu) {
            return;
        }
        double lv = t - LARGA;
        if (voo == null) {
            // nowhere to go up to: only thrown
            if (lv < 0) {
                preso(onde.clone().add(Math.sin(t * 170) * .04, .25 * su(q / .05), .1), v(0, 0, 0), DELE, tq(t));
            } else {
                voa(lv, v(0, 0, 0), 1 + .25 * Math.sin(lv * 26) * Math.exp(-lv * 6));
            }
            return;
        }
        if (t > SAI + 1) {
            return;
        }
        inim.pose(DELE, tq(t));
        V3 p = voo.onde(tq(t));
        double s = 1, k = 1, inv = 0;
        inimQuanto = 2;
        if (lv < 0) {
            p.add(Math.sin(t * 170) * .04, 0, .1);
        } else if (t < BRILHA) {
            s = 1 - .75 * ei(lv / (BRILHA - LARGA), 3);
            k = 1 + .25 * Math.sin(lv * 26) * Math.exp(-lv * 6);
        } else if (t < VOLTA) {
            inimQuanto = SUMIU;
        } else {
            inv = 1;
            // the head goes into the ground
            p.y -= .75 * cl((t - VOLTA) / (FINCA - VOLTA));
            if (t > SAI) {
                double w = cl((t - SAI) / .35);
                V3 a = alvoReal();
                p = voo.queda.clone().add(0, -.75, 0).lerp(a, w).add(0, 2 * w * (1 - w), 0);
                inv = 1 - su(w);
            }
        }
        inim.poe(p.x, p.y, p.z, Math.PI);
        if (lv > 0 && t < BRILHA) {
            V3 e = v(1, 0, .25).norm();
            inim.tomba(new Quaterniond().setAngleAxis(lv * 15, e.x, e.y, e.z), 1);
        }
        if (inv > 0) {
            double tre = t > FINCA && t < SAI ? .16 * Math.sin((t - FINCA) * 40) * Math.exp(-(t - FINCA) * 6) : 0;
            inim.tomba(new Quaterniond().rotationX(Math.PI * inv + tre), .95);
        }
        inim.scale.set(s, s * k, s);
        if (lv > .02 && t < BRILHA) {
            V3 a = p.clone().add(0, 1, 0);
            for (int i = 1; i <= 12; i++) {
                V3 b = voo.onde(tq(LARGA + Math.max(0, lv - i * .022))).add(0, 1, 0);
                fitas.trecho(b, a, .38 * (1 - i / 12.0) * s, .38 * (1 - (i - 1) / 12.0) * s, .75, .75, G5Pecas.BRANCO, true);
                a = b;
            }
        }
        if (t > VOLTA && t < FINCA + .06) {
            for (int i = 0; i < 5; i++) {
                Sorte r = new Sorte(i + 40);
                V3 o = p.clone().add((r.d() - .5) * 1.2, 0, (r.d() - .5) * 1.2);
                fitas.risco(o.clone().add(0, 4 + r.d() * 5, 1), o.clone().add(0, 1.6, .1), .05 + .04 * r.d(), .8);
            }
        }
        double w = t - BRILHA;
        plim.g.visible = w > 0 && w < .34;
        if (plim.g.visible) {
            double e = 8 * Math.sin(w / .34 * 3.14) * cl(P.cam.dist(voo.ceu) / 40, .4, 1.6);
            plim.g.pos.copy(voo.ceu).add(0, 1, 0);
            plim.g.q.set(P.camQ).rotateZ(w * 5);
            plim.g.scale.set(e, e, e);
        }
        double wf = t - FINCA, g = eo(wf / .35);
        V3 c = voo.queda;
        poFinca.poe(c.clone().add(0, .1, 0), .7 + 1.4 * g, .25 + .4 * g, .7 + 1.4 * g, wf > 0 ? su((wf - .04) / .42) : 1);
        thwack.pula(wf - .02, .55, c.clone().add(2.4, 3, 0), 1.8, -.1);
        boing.pula(t - SAI, .45, c.clone().add(-1.6, 2.8, 0), 1.2, .1);
        treme(FINCA, c, .9);
        V3 cab = inim.naMao(inim.head, 0, 9, 0);
        for (int i = 0; i < 3; i++) {
            double a = t * 4.2 + i * 2.094;
            tontas[i].pula(t - SAI - .42 - i * .05, .55, cab.clone().add(Math.cos(a) * .6, .35 + .06 * Math.sin(t * 7 + i), Math.sin(a) * .6), .36, Math.sin(t * 5 + i) * .3);
        }
    }

    // where the game has them
    private V3 alvoReal() {
        var e = entidade(pego);
        return e == null ? voo.queda.clone() : dentro(e.getPosition(G5Cena.parcial));
    }

    @Override
    void camera(Lente c, double t) {
        double b = pego >= 0 ? queda(t, BATE, 5, .04) : 0, s = voo == null ? 0 : su((t - LARGA) / .4) * (1 - su((t - VOLTA) / .45)), g = su((t - INI) / .3) * (1 - su((t - BATE) / .3));
        c.sobe = (float) (17 * s);
        c.d = (float) (4 + 1.3 * g - .4 * b);
        c.lado = (float) (1.15 + .3 * g);
        c.alto = (float) (.3 + .3 * g);
        c.fov = (float) (70 + 5 * g - 7 * b);
        c.orb = .15f;
    }
}
