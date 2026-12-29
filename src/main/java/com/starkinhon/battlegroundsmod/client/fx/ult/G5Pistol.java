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
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Olhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Punho;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// Z: Dawn Pistol (golpes/moldavel.js). The server flies the fist (Punho) and tells where it is every tick; the arm is the
// trail of it, stretched like rubber.
final class G5Pistol extends G5Golpe {
    private static final double INI = .5, SOLTA = INI + .3, DT = Punho.DT, LONGE = 1e3;
    private static final int NB = 26;

    // the fist, a step of 1/120 s each
    private record No(V3 p, V3 d, double g) {
    }

    private final List<No> trilha = new ArrayList<>();
    private double fimPunho = LONGE, larga = LONGE, reco = LONGE, fimT = LONGE, perde = LONGE;
    private boolean bate, dash;
    private List<Chave> pose;
    private V3 caiu;
    private final Braco braco = P.new Braco(G5Cena.pele(dono), true, false);
    private final Peca punho = P.mao(G5Cena.pele(dono), true);
    private final Olhos olhos = P.new Olhos();
    private final Fitas fitas = P.new Fitas();
    private final Nuvem nuvem = P.new Nuvem(1.3);
    private final Onda sai = P.new Onda(.2, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}), acerto = P.new Onda(.7);
    private final Clarao clarao = P.new Clarao(31);
    private final Carta kapow = P.palavra(G5Pecas.KAPOW), boing = P.palavra(G5Pecas.BOING), susto = P.rabisco(G5Pecas.SUSTO);
    private final Carta[] estrelas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};

    G5Pistol(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        poses();
    }

    private static Chave lanca(double t) {
        return K(t).hip(0, 10.4, 2.4).fr(-3, 0, -7.2).fl(2.8, 0, 7.4).cy(46).lean(20).R(.03, .06, 1).L(.55, .1, -.85).hp(-14);
    }

    private void poses() {
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(2.2).hip(0, 10, -2).fr(-3.6, 0, -4.4).fl(2.8, 0, 4).cy(-50).lean(-12).R(-.35, .35, -1).L(.15, .15, 1).hp(6).ease(OUT),
                K(4.8).hip(0, 9.8, -2.4).fr(-3.6, 0, -4.4).fl(2.8, 1.4, 5).cy(-62).lean(-18).tilt(6).R(-.3, .1, -1).L(.1, .25, 1).hp(10).ease(LINEAR),
                lanca(6.2).ease(IN), lanca(8).hip(0, 10, 3).cy(54).lean(26).ease(OUT), lanca(Math.max(9.5, tk(Math.min(fimPunho, ini + 1.6)))).hip(0, 10.4, 2).cy(44).lean(16)));
        if (fimPunho < LONGE) {
            double r = tk(reco);
            k.add(K(Math.max(10, tk(fimPunho)) + 2.2).hip(0, 10.8, -2.2).fr(-3, 0, -5).fl(3, 2, 5.4).cy(-10).lean(-20).R(-.05, .12, 1).L(.7, -.3, -.6).hp(8).ease(OUT));
            k.add(K(r + .5).hip(0, 11, -2.6).fr(-3.2, 0, -5).fl(3, 0, 2.6).cy(-40).lean(-14).R(-.6, .5, -.8).L(.6, -.4, .5).hp(6));
            k.add(K(r + 5).hip(0, 11.4, 0).fr(-3, 0, -2).fl(3, 0, 1.6).lean(-6).R(-.6, -.7, .1).L(.6, -.7, .1).hp(4));
            for (int i = 0; bate && i < 6; i++) {
                boolean m = i % 2 == 1;
                k.add(K(r + 10 + i * 3.4).hip(0, m ? 11.2 : 10.4, 0).fr(-3.4, 0, -.6).fl(3.4, 0, 1).lean(m ? -20 : -8).R(.42, -.42, .72).L(-.42, -.55, .72).hp(m ? -26 : -12));
            }
            k.add(parado(tk(fimT) - 2));
        }
        pose = G5Boneco.fill(k);
    }

    // ---------- what the server tells ----------

    // from the last point to this one, in steps
    private void anda(V3 p, V3 d, int passos) {
        if (trilha.isEmpty()) {
            trilha.add(new No(p, d, 0));
            return;
        }
        No a = trilha.get(trilha.size() - 1);
        double l = a.p.dist(p), giro = Math.acos(cl(a.d.dot(d), -1, 1)) / Math.max(1, passos) / DT;
        for (int i = 1; i <= passos; i++) {
            double k = i / (double) passos, k2 = k * k, k3 = k2 * k;
            V3 q = a.p.clone().vezes(2 * k3 - 3 * k2 + 1).mais(a.d, (k3 - 2 * k2 + k) * l).mais(p, 3 * k2 - 2 * k3).mais(d, (k3 - k2) * l);
            trilha.add(new No(i == passos ? p : q, a.d.clone().lerp(d, k).norm(), giro));
        }
    }

    @Override
    void rastro(int i, V3 p, V3 dir) {
        int alvo = (i - 6) * Punho.PASSOS;
        if (fimPunho == LONGE && alvo >= trilha.size() - 1) {
            anda(p, dir.clone().norm(), alvo - (trilha.size() - 1));
        }
    }

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.PERDE) {
            perde = quando;
            dash = n > .5f;
            return;
        }
        int ate = (int) Math.round((quando - SOLTA) / DT);
        anda(p, dir.clone().norm(), Math.max(1, ate - (trilha.size() - 1)));
        fimPunho = quando;
        bate = qual == LuffyG5.BATE;
        double comp = 0;
        for (int i = 1; i < trilha.size(); i++) {
            comp += trilha.get(i).p.dist(trilha.get(i - 1).p);
        }
        larga = fimPunho + (bate ? .13 : .34);
        reco = larga + cl(comp / 95, .2, .42);
        fimT = larga + (bate ? 2.7 : 2.2);
        if (bate) {
            pego = (int) n;
        }
        poses();
    }

    // who it landed on
    private int pego = -1;

    @Override
    double fim() {
        return fimT == LONGE ? ini + 4 : fimT;
    }

    @Override
    double livre() {
        return reco == LONGE ? ini + 4 : reco;
    }

    // ---------- the arm ----------

    private No no(double t) {
        int n = trilha.size();
        if (n == 1) {
            return trilha.get(0);
        }
        double x = cl((t - SOLTA) / DT, 0, n - 1.001);
        int i = (int) x;
        No a = trilha.get(i), b = trilha.get(i + 1);
        double k = x - i;
        return new No(a.p.clone().lerp(b.p, k), a.d.clone().lerp(b.d, k).norm(), mx(a.g, b.g, k));
    }

    private boolean folga(V3 p) {
        return !duro(p.x + .45, p.y, p.z) && !duro(p.x - .45, p.y, p.z) && !duro(p.x, p.y, p.z + .45) && !duro(p.x, p.y, p.z - .45) && !duro(p.x, p.y - .5, p.z)
                && !(Math.hypot(p.x, p.z) < .75 && p.y < 2.1 && p.y > 0);
    }

    // The whole arm at a moment: the trail of the fist, pulled as straight as the walls let it. ate = what is left of it on
    // the way back.
    private List<V3> corda(double t, V3 om, double ate) {
        double x = cl((t - SOLTA) / DT, 0, trilha.size() - 1.001);
        List<V3> l = new ArrayList<>();
        l.add(om.clone());
        for (int i = 6; i < x - 2; i += 3) {
            l.add(trilha.get(i).p);
        }
        l.add(no(t).p);
        double[] ac = new double[l.size()];
        for (int i = 1; i < ac.length; i++) {
            ac[i] = ac[i - 1] + l.get(i).dist(l.get(i - 1));
        }
        double tot = ac[ac.length - 1];
        V3[] q = new V3[NB];
        for (int i = 0, j = 0; i < NB; i++) {
            double s = tot * i / (NB - 1);
            while (j < l.size() - 2 && ac[j + 1] < s) {
                j++;
            }
            q[i] = l.get(j).clone().lerp(l.get(j + 1), cl((s - ac[j]) / Math.max(1e-5, ac[j + 1] - ac[j])));
        }
        V3 w = new V3();
        for (int k = 0; k < 14; k++) {
            for (int i = 1; i < NB - 1; i++) {
                w.copy(q[i - 1]).add(q[i + 1]).vezes(.5).sub(q[i]).vezes(.55 * cl((NB - 1 - i) / 5.0)).add(q[i]);
                if (folga(w)) {
                    q[i].copy(w);
                }
            }
        }
        for (int i = 1; i < NB - 1; i++) {
            double u = i / (NB - 1.0), m = .11 * Math.sin(u * 3.14) * cl(tot / 12), a = t * 30 - u * 13;
            q[i].add(m * Math.cos(a * .8), m * Math.sin(a), m * Math.sin(a * .7 + 2));
        }
        List<V3> r = new ArrayList<>(List.of(q));
        if (ate < 1) {
            double n = Math.max(1.001, ate * (NB - 1));
            int i = (int) n;
            r = new ArrayList<>(r.subList(0, i + 1));
            if (n - i > .05) {
                r.add(q[i].clone().lerp(q[Math.min(NB - 1, i + 1)], n - i));
            }
        }
        return r;
    }

    // ---------- the frame ----------

    @Override
    void quadro(double t) {
        double b = fimPunho;
        luffy.pose(pose, tk(t));
        luffy.poe(0, 0, 0, 0);
        luffy.amassa(1 + mola(INI, -.16, 22, 7) + mola(SOLTA, .14, 30, 8) + mola(reco, -.24, 28, 6));
        fitas.zera();
        Sorte r = sorte(13);
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0), dir = luffy.praOnde(luffy.armR, 0, -1, 0);
        double arma = su((t - INI - .02) / .2);
        boolean tem = t > INI + .02 && t < reco + .3, voando = tem && t >= SOLTA && t < reco && !trilha.isEmpty(), bat = bate && t > b;
        V3 pF = om, peito = alvoPes().y(alvoPes().y + alvoAlto() * .75);
        luffy.armR.visible = !tem;
        if (tem) {
            V3 p, d;
            double fs, k = 1, olho = 0;
            if (!voando) {
                double vol = t >= reco ? 1 - su((t - reco) / .28) : arma, l = mx(.62, 1.05, vol);
                d = dir.clone();
                p = om.clone().mais(d, l);
                fs = mx(.27, .95, vol);
                punho.u.set("uHk", (float) (t >= reco ? vol : su(arma * 1.4 - .3)));
                braco.faz(List.of(om, om.clone().mais(d, l * .5).add(0, -.08 * vol, 0), p.clone().mais(d, -fs * .4)), u -> 1 + .25 * vol * u, 1 - .55 * vol);
            } else {
                boolean vai = t < b;
                double w = t - b;
                No h = no(Math.min(t, b));
                fs = mx(1, 1.45, su((t - SOLTA) / .1));
                List<V3> l;
                if (t < larga) {
                    p = h.p.clone();
                    d = h.d;
                    k = vai ? 1 + .45 * su((t - SOLTA) / .08) * (1 - cl(h.g / 40)) : bate ? .62 + .2 * su(w / .13) : 1 - .3 * Math.exp(-w * 9) * Math.cos(w * 30);
                    if (bate && !vai) {
                        p.mais(d, .35 * su(w / .08));
                    }
                    if (!bate && !vai) {
                        // where did they go? it shakes its head
                        d = d.clone().giraY(.8 * Math.sin(cl(w / .32) * 6.283));
                    }
                    l = corda(Math.min(t, b), om, 1);
                } else {
                    double u = su((t - larga) / (reco - larga));
                    l = corda(b, om, 1 - u * .97);
                    p = l.get(l.size() - 1).clone();
                    d = p.clone().sub(l.get(Math.max(0, l.size() - 3))).norm();
                    fs = mx(1.45, 1, u);
                }
                V3 pul = p.clone().mais(d, -fs * .52 * k);
                while (l.size() > 2 && l.get(l.size() - 1).dist(p) < fs * .75 * k) {
                    l.remove(l.size() - 1);
                }
                l.add(pul);
                punho.u.set("uHk", 1);
                braco.faz(l, u -> mx(1, .85, Math.sin(u * 3.14)) * (1.35 + .45 * Math.pow(u, 6)), .32);
                olho = t > SOLTA + .05 ? 1 - su((t - larga) / .1) : 0;
            }
            pF = p;
            punho.visible = true;
            punho.pos.copy(p);
            punho.q.set(rumo(d));
            double l = 1 / Math.sqrt(k);
            punho.scale.set(fs * l, fs * l, fs * k);
            float bri = voando && t < larga ? .75f : .15f;
            punho.u.set("uBri", bri);
            braco.u.set("uBri", bri);
            if (olho > .02) {
                double w = t - SOLTA - .05;
                V3 cima = v(0, 1, 0).gira(punho.q), al = peito.clone().sub(p).gira(new Quaterniond(punho.q).invert()).norm();
                olhos.g.visible = true;
                olhos.g.pos.copy(p).mais(cima, fs * .66).mais(d, fs * .05);
                olhos.g.q.set(punho.q);
                double s = Math.max(.001, fs * .82 * elas(cl(w / .2), 1.5) * olho);
                olhos.g.scale.set(s, s, s);
                olhos.olha(cl(al.x * 1.6, -1, 1), cl(al.y, -1, 1) * .7, t > perde ? 0 : su(w / .1));
            }
            if (t > INI + .16 && t < reco) {
                for (int i = 0; i < 3; i++) {
                    if (r.d() < .3) {
                        continue;
                    }
                    double a = r.d() * 6.283, c = r.d() * 6.283, e = fs * (.55 + .25 * r.d());
                    V3 x = p.clone().add(Math.cos(a) * e, Math.sin(a) * e, (r.d() - .5) * fs);
                    V3 y = p.clone().add(Math.cos(c) * e * 1.7, Math.sin(c) * e * 1.6, (r.d() - .5) * fs * 2.6);
                    fitas.raio(x, y, .085 * fs, pisca(), r.d() < .7 ? G5Pecas.VERM : G5Pecas.OURO, .25, .42, 3, r);
                }
            }
        }
        if (!trilha.isEmpty()) {
            vento(t, b);
            sai.poe(om.clone().add(0, 0, 1.2), trilha.get(0).d, .5 + 2.2 * eo((t - SOLTA) / .3), .5, (t - SOLTA) / .32);
        }
        double q = t - b, wf = t - perde - .1;
        if (b < LONGE) {
            No h = no(b);
            V3 pv = h.p;
            if (!bate && wf > 0) {
                double g = eo(wf / .3);
                nuvem.poe(pv.clone().mais(h.d, -.4).add(0, -.7, 0), .3 + .75 * g, .25 + .42 * g, .5 + .8 * g, su((wf - .06) / .45));
            }
            if (bat) {
                clarao.poe(pv, 1.05, q / .24);
                acerto.poe(pv.clone().mais(h.d, .4 + 1.4 * eo(q / .4)), h.d, .7 + 4 * eo(q / .42), 1.5, q / .46);
                kapow.pula(q - .03, .8, pv.clone().add(0, 2.4, 0), 2, .1);
            } else if (!bate) {
                boing.pula(wf, .55, pv.clone().add(0, 1.8, 0), 1.4, .12);
            }
        }
        fitas.manda();
        if (voando && t < reco) {
            luffy.olha(pF, .55);
        }
        alvoDoGolpe(t, q, bat);
        treme(SOLTA, om, .35);
        if (bate) {
            treme(b, pF, 1.35);
        }
        luz.copy(pF);
        luzAlc = bat ? 9 : 4;
        luzF = (float) (bat ? .4 * Math.exp(-q * 7) : voando ? .35 : t < SOLTA ? .2 * arma : 0);
    }

    // the wind runs along the same curve: each streak has a distance, a length and a delay of its own
    private void vento(double t, double b) {
        if (t <= SOLTA + .03 || t >= b + .12) {
            return;
        }
        Sorte s = new Sorte(71);
        double f = 1 - su((t - b) / .12);
        for (int i = 0; i < 8; i++) {
            double a = s.d() * 6.283, r = .8 + s.d() * .55, at = .01 + s.d() * .05, du = .06 + s.d() * .1, wa = 0;
            V3 de = null;
            for (int j = 0; j <= 7; j++) {
                No q = no(Math.max(SOLTA, Math.min(t, b) - at - du * (1 - j / 7.0)));
                V3 x = v(q.d.z, 0, -q.d.x).norm(), y = q.d.clone().cross(x);
                V3 p = q.p.clone().mais(x, Math.cos(a) * r).mais(y, Math.sin(a) * r);
                double w = (.035 + .03 * (i % 3)) * Math.sin(3.1 * j / 7);
                if (de != null) {
                    fitas.trecho(de, p, wa, w, .8 * f, .8 * f, G5Pecas.BRANCO, true);
                }
                de = p;
                wa = w;
            }
        }
    }

    private void alvoDoGolpe(double t, double q, boolean bat) {
        if (alvo < 0 && !bate) {
            return;
        }
        V3 pes = alvoPes(), cab = pes.clone().add(0, alvoAlto() + .15, 0);
        if (pego == alvo || pego < 0) {
            double l = t - larga;
            if (bat && l < 0) {
                // stopped on the fist, squashed
                if (caiu == null) {
                    caiu = pes;
                }
                preso(caiu, V3.v(0, 0, 0), DOR, 4 + q * 20);
                inim.amassa(.82 + .06 * Math.sin(t * 120));
            } else if (bat) {
                voa(l, caiu == null ? V3.v(0, 0, 0) : caiu.clone().mais(no(fimPunho).d, -4), 1 + .16 * Math.sin(l * 26) * Math.exp(-l * 5));
            }
        }
        if (alvo >= 0) {
            susto.pula(t - SOLTA - .08, .4, cab.clone().add(0, .6, 0), .9);
        }
        for (int i = 0; bate && i < 3; i++) {
            double g = t * 4.2 + i * 2.094;
            estrelas[i].pula(t - larga - 1.05 - i * .05, 1.3, cab.clone().add(Math.cos(g) * .62, .7, Math.sin(g) * .62), .36, Math.sin(t * 5 + i) * .3);
        }
    }

    @Override
    void camera(Lente c, double t) {
        double s = queda(t, SOLTA, 6, .05), b = bate ? queda(t, fimPunho, 4.5, .04) : 0;
        c.d = (float) (4.4 + .6 * s - .5 * b);
        c.lado = 1.15f;
        c.alto = .5f;
        c.fov = (float) (70 + 6 * s - 7 * b);
        c.orb = .25f;
    }
}
