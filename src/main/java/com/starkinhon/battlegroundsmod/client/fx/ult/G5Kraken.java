// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.rumo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Pele;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// X: Dawn Kraken Gatling (golpes/dawn_kraken.js). Both arms turn into eight tentacles that hit everywhere at once and at
// the end spin together, sweeping whoever is around. The server says who each tentacle hits, a moment before.
final class G5Kraken extends G5Golpe {
    private static final double INI = .7, SAI = INI + .26, GIRA = SAI + 1.42, VARRE = GIRA + .14, FIMG = GIRA + .42, RECO = FIMG + .22, FIM = RECO + 1.9;
    private static final int NT = 8;
    // to the side and up: where each tentacle waits
    private static final double[][] DIRS = {{-.95, .55}, {-.55, 1.0}, {-1.45, .12}, {-2.4, .75}, {.95, .55}, {.55, 1.0}, {2.5, .62}, {-2.75, .2}};

    // one blow: which tentacle, on whom (or where) and which way
    private record Bate(int i, boolean tiro, int id, V3 ponto, V3 vai, double t, int k) {
    }

    // somebody caught in it
    private static final class Pego {
        final G5Boneco b = new G5Boneco();
        final List<Double> ts = new ArrayList<>();
        List<Chave> pose;
        int quanto;
        boolean varrido, atras;
        double desde;
        V3 pes = new V3();
        double alto = 1.8;
    }

    private final List<Bate> bates = new ArrayList<>();
    private final Map<Integer, Pego> pegos = new LinkedHashMap<>();
    private final Braco[] br = new Braco[NT];
    private final Peca[] pu = new Peca[NT];
    private final Fitas fitas = P.new Fitas();
    private final Onda[] ondas = new Onda[4];
    private final Clarao[] claroes = new Clarao[4];
    private final Nuvem estouro = P.new Nuvem(1.7), po = P.new Nuvem(3.9, new float[] {.80f, .68f, .50f}, new float[] {.52f, .40f, .28f});
    private final Onda gira1 = P.new Onda(.42), gira2 = P.new Onda(.77, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1});
    private final Carta whap = P.palavra(G5Pecas.WHAP), boing = P.palavra(G5Pecas.BOING2), kaboom = P.palavra(G5Pecas.KABOOM), susto = P.rabisco(G5Pecas.SUSTO);
    private final Carta[] estrelas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};
    private static final List<Chave> POSE = pose();

    G5Kraken(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        Pele pele = G5Cena.pele(dono);
        for (int i = 0; i < NT; i++) {
            br[i] = P.new Braco(pele, i < 4, true);
            pu[i] = P.mao(pele, true);
            pu[i].u.set("uHk", 0);
        }
        for (int i = 0; i < 4; i++) {
            ondas[i] = P.new Onda(.13 + i * .21, new float[] {1.15f, 1.12f, 1.05f}, new float[] {1, .72f, .30f});
            claroes[i] = P.new Clarao(61 + i * 7);
        }
        luzCor = new float[] {1, .72f, .34f};
        luzBr = .5f;
        luzAlc = 9;
    }

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave pe(double t) {
        return K(t).fr(-4, 0, -1.6).fl(4, 0, 1.6);
    }

    private static Chave solto(double t) {
        return K(t).fr(-3, 0, 0).fl(3, 0, .6);
    }

    private static List<Chave> pose() {
        List<Chave> k = new ArrayList<>(List.of(parado(0), pe(2).hip(0, 9.8, 0).cy(-48).lean(16).R(.8, -.2, .5).L(-.8, -.2, .5).hp(-12).ease(OUT),
                pe(4.2).hip(0, 9.4, 0).cy(-58).lean(20).R(.85, -.25, .4).L(-.85, -.25, .4).hp(-14).ease(LINEAR),
                pe(tq(SAI) + .6).hip(0, 10.4, 0).cy(14).lean(-16).R(-1, .3, .1).L(1, .3, .1).hp(12).ease(IN)));
        for (int i = 0; i < 7; i++) {
            boolean m = i % 2 == 1;
            k.add(pe(tq(SAI) + 4 + i * 3.6).hip(m ? 1 : -1, 9.9 + (i % 3) * .3, m ? .6 : -.4).cy(m ? 20 : -20).lean(m ? 6 : 13).tilt(m ? 7 : -7).R(-1, .2, .3).L(1, .2, .3)
                    .hp(m ? -2 : 6));
        }
        k.add(pe(tq(GIRA)).hip(0, 9.2, 0).cy(-70).lean(10).R(-.6, .1, -.8).L(.9, .1, .2).hp(-4));
        k.add(K(tq(VARRE) + 1).hip(0, 10, 0).fr(-3, 0, -2).fl(3, 0, 2).cy(40).lean(6).R(-1, .05, .3).L(1, .05, -.3).ease(IN));
        k.add(K(tq(FIMG)).hip(0, 10.4, 0).fr(-3, 0, -2).fl(3, 0, 2).cy(20).R(-1, .1, 0).L(1, .1, 0).ease(LINEAR));
        k.add(K(tq(RECO) + 1).hip(0, 11, 0).fr(-3, 0, -1).fl(3, 0, 1).lean(-10).R(-.9, .5, 0).L(.9, .5, 0).hp(8).ease(OUT));
        k.add(solto(tq(RECO) + 5).hip(1.6, 11, 0).lean(4).tilt(13).R(-.9, -.1, .2).L(.7, -.5, .3).hp(-6));
        k.add(solto(tq(RECO) + 10).hip(-1.6, 11, 0).lean(-2).tilt(-13).R(-.7, -.6, .3).L(.9, .0, .2).hp(6));
        // thumbs up
        k.add(solto(tq(RECO) + 16).hip(0, 11.6, 0).lean(-6).R(-.12, .1, 1).L(.35, -.9, -.2).hp(4));
        k.add(solto(tq(RECO) + 26).hip(0, 11.5, 0).lean(-7).R(-.12, .14, 1).L(.35, -.9, -.2).hp(6));
        k.add(parado(tq(FIM) - 1));
        return G5Boneco.fill(k);
    }

    // who takes the blows: thrown about by each one, then swept off
    private static List<Chave> apanha(List<Double> ts, boolean varrido) {
        List<Chave> k = new ArrayList<>(List.of(parado(0).fr(-2.8, 0, -1.4).fl(2.8, 0, 1.6).ra(20, -10).la(-14, -20).re(.7).le(.7)));
        for (int i = 0; i < ts.size(); i++) {
            boolean m = i % 2 == 1;
            k.add(K(tq(ts.get(i)) + .5).hip(m ? 1 : -1, 10.4, -1.6).fr(-3, 0, -2.6).fl(3, 0, 1.6).cy(m ? 34 : -34).lean(new double[] {-20, 14, -10, 22}[i % 4]).tilt(m ? 14 : -14)
                    .R(-.7, m ? .7 : -.3, .3).L(.7, m ? -.3 : .7, .3).hp(new double[] {16, -14, 20, -8}[i % 4]).ease(OUT));
        }
        if (varrido) {
            double q = tq(VARRE);
            k.add(K(q + .4).hip(2, 11, -1).fr(-3, 1, 0).fl(3, 3, 1).tilt(60).R(-.8, .5, .2).L(.8, .7, .2).ease(IN));
            k.add(K(q + 5).hip(0, 12, 0).fr(-4, 10, -8).fl(4, 13, -8).lean(-70).tilt(20).R(-.7, .4, .7).L(.7, .5, .7).hp(10).ease(OUT));
            k.add(K(q + 13).hip(0, 5, 0).fr(-3, 8, 8).fl(3, 12, 7).lean(-100).R(-.9, .1, .3).L(.9, .1, .3).hp(10).ease(INOUT));
            k.add(K(q + 17).hip(0, 3, 0).fr(-3, 1, 10).fl(3, 3, 10).lean(-92).R(-.95, -.1, .2).L(.95, -.1, .2).ease(OUT));
            k.add(K(9999).hip(0, 2.6, 0).fr(-3, 0, 10.4).fl(3.4, 0, 10.2).lean(-90).R(-.95, -.1, .2).L(.95, -.1, .2));
        } else {
            k.add(parado(tq(ts.isEmpty() ? INI : ts.get(ts.size() - 1)) + 8));
        }
        return G5Boneco.fill(k);
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        int id = (int) n;
        if (qual >= LuffyG5.TENTACULO) {
            int i = (qual - LuffyG5.TENTACULO) % 100;
            boolean tiro = qual - LuffyG5.TENTACULO >= 100;
            bates.add(new Bate(i, tiro, id, p, dir.clone().norm(), quando, bates.size()));
            if (id >= 0 && !tiro) {
                Pego g = pegos.computeIfAbsent(id, x -> new Pego());
                if (g.ts.isEmpty()) {
                    g.desde = quando - .05;
                    g.atras = p.z < 0;
                }
                g.ts.add(quando);
                g.pose = apanha(g.ts, false);
            }
        } else if (qual == LuffyG5.BATE) {
            Pego g = pegos.computeIfAbsent(id, x -> new Pego());
            if (g.ts.isEmpty()) {
                g.desde = VARRE - .02;
            }
            g.varrido = true;
            g.pose = apanha(g.ts, true);
        }
    }

    @Override
    double fim() {
        return FIM;
    }

    @Override
    double livre() {
        return RECO;
    }

    @Override
    G5Boneco corpo(int id) {
        Pego g = pegos.get(id);
        return g == null ? null : g.b;
    }

    @Override
    int quanto(int id) {
        Pego g = pegos.get(id);
        return g == null ? 0 : g.quanto;
    }

    @Override
    boolean persegue(int id) {
        return pegos.containsKey(id);
    }

    // ---------- the frame ----------

    private V3 lugar(Bate b) {
        Pego g = b.tiro ? null : pegos.get(b.id);
        return g != null && entidade(b.id) != null ? g.pes.clone().add(0, g.alto * .86, 0) : b.ponto.clone();
    }

    @Override
    void quadro(double t) {
        luffy.pose(POSE, tk(t));
        double w = t - GIRA, ang = su(w / (FIMG - GIRA)) * 6.2832 * 2;
        luffy.poe(0, 0, 0, w > 0 && t < FIMG ? ang : 0);
        luffy.amassa(1 + mola(INI, -.16, 18, 5) + mola(SAI, .18, 26, 7) + mola(RECO, -.16, 26, 6));
        fitas.zera();
        apanham(t);
        tentaculos(t, ang);
        if (t > VARRE - .1 && t < FIMG + .06) {
            double f = su((t - VARRE + .1) / .08) * (1 - su((t - FIMG + .04) / .1));
            Sorte s = new Sorte(4);
            for (int j = 0; j < 14; j++) {
                double r = 3 + s.d() * 3.6, y = .35 + s.d() * 1.5, l = .5 + s.d() * .9, a0 = ang + (j % 2 == 1 ? 0 : Math.PI) + Math.PI / 2 - .1 - s.d() * .3;
                V3 ant = null;
                for (int q = 0; q <= 5; q++) {
                    double a = a0 - l * q / 5;
                    V3 c = v(Math.sin(a) * r, y, Math.cos(a) * r);
                    if (ant != null) {
                        fitas.trecho(ant, c, .06 * (1 - (q - 1) / 5.0), .06 * (1 - q / 5.0), .85 * f, .85 * f, G5Pecas.BRANCO, true);
                    }
                    ant = c;
                }
            }
        }
        pancadas(t);
        double g = t - VARRE;
        gira1.poe(v(0, .9, 0), v(0, 1, .04), 2.5 + 7.5 * eo(g / .5), 1.1, g > 0 ? g / .55 : -1);
        gira2.poe(v(0, 1.4, 0), v(.06, 1, 0), 2 + 5.5 * eo((g - .1) / .5), .7, g > 0 ? (g - .1) / .5 : -1);
        double ws = t - SAI, e = eo((ws + .04) / .2);
        if (ws > -.04) {
            estouro.poe(v(0, 1.35, 0), .5 + 1.3 * e, .4 + .7 * e, .5 + e, su((ws - .02) / .3));
        }
        fitas.manda();
        letras(t, g);
        treme(VARRE, luffy.pos, 1.25);
        luz.set(0, 1.3, 0);
        luzF = (float) (g > 0 ? .3 * Math.exp(-g * 7) : 0);
    }

    private void apanham(double t) {
        pegos.forEach((id, g) -> {
            Entity e = entidade(id);
            g.quanto = 0;
            if (e == null) {
                return;
            }
            g.pes = dentro(e.getPosition(G5Cena.parcial));
            g.alto = e.getBbHeight();
            double ult = -9;
            for (double x : g.ts) {
                ult = x <= t ? x : ult;
            }
            double q = t - VARRE;
            boolean voa = g.varrido && q > 0;
            if (t < g.desde || (voa ? q > 1.5 : t - Math.max(ult, g.desde) > .4)) {
                return;
            }
            g.quanto = 2;
            g.b.pose(g.pose, tk(t));
            V3 p = g.pes.clone(), fora = v(p.x, 0, p.z).norm();
            if (!voa) {
                p.mais(fora, .25 * Math.exp(-(t - ult) * 9));
            }
            g.b.poe(p.x, p.y, p.z, Math.atan2(-fora.x, -fora.z));
            g.b.amassa(voa ? 1 + .2 * Math.sin(q * 24) * Math.exp(-q * 5) : 1 - .16 * Math.exp(-(t - ult) * 16));
        });
    }

    private void tentaculos(double t, double ang) {
        boolean on = t > SAI - .05 && t < RECO + .14;
        luffy.armR.visible = luffy.armL.visible = !on;
        if (!on) {
            return;
        }
        double sai = su((t - SAI + .05) / .16) * (1 - su((t - RECO + .06) / .2)), junta = su((t - GIRA) / .1) * (1 - su((t - FIMG) / .12));
        V3 cima = v(0, 1, 0);
        for (int i = 0; i < NT; i++) {
            int s = i < 4 ? -1 : 1;
            V3 om = luffy.naMao(i < 4 ? luffy.armR : luffy.armL, s * .5, 0, 0);
            double a = DIRS[i][0] + .22 * Math.sin(t * (6.1 + i * .43) + i * 2.1), h = DIRS[i][1] + .2 * Math.sin(t * (7.3 - i * .31) + i);
            double r0 = 2.5 + .5 * Math.sin(t * 5.2 + i * 1.7), str = 0, puxa = 0, fs = .62, w = 9;
            V3 p = v(Math.sin(a) * r0 * Math.cos(h * .7), 1.7 + Math.sin(h) * 1.7, Math.cos(a) * r0 * Math.cos(h * .7));
            V3 d = v(Math.sin(a + .9 * s), .5 * Math.cos(t * 6 + i), Math.cos(a + .9 * s));
            Bate b = null;
            for (Bate x : bates) {
                if (x.i == i && Math.abs(t - x.t) < Math.abs(w)) {
                    b = x;
                    w = t - x.t;
                }
            }
            if (b != null && w > -.15 && w < .15 && t < GIRA) {
                V3 al = lugar(b), vem = al.clone().sub(om).norm();
                puxa = su((w + .15) / .07) * (1 - su((w + .08) / .08));
                str = w < 0 ? ei((w + .09) / .09, 2) : 1 - su((w - .03) / .12);
                p.mais(vem, -.8 * puxa).lerp(al.mais(vem, -.35), str);
                d.lerp(vem, Math.max(str, puxa)).norm();
                fs = mx(.62, .95, str);
            }
            if (junta > 0) {
                int k = i % 4;
                double aa = ang + (s > 0 ? 0 : Math.PI) + (k - 1.5) * .07, l = 6.4 - k * .25;
                p.lerp(v(Math.sin(aa + Math.PI / 2) * l, .95 + (k - 1.5) * .42, Math.cos(aa + Math.PI / 2) * l), junta);
                d.lerp(v(-Math.sin(aa + Math.PI), 0, -Math.cos(aa + Math.PI)), junta).norm();
                fs = mx(fs, .85, junta);
            }
            p = om.clone().lerp(p, sai);
            p.y = Math.max(.5, p.y);
            double reto = Math.max(str, junta * .75);
            V3 pul = p.clone().mais(d, -fs * .5), eixo = pul.clone().sub(om), la = v(eixo.z, 0, -eixo.x).norm();
            double l = eixo.len();
            List<V3> pts = new ArrayList<>(List.of(om));
            for (double u = .2; u < .9; u += .2) {
                double f = t * 13 - u * 8 + i * 1.3, am = (1 - reto) * .5 * Math.sin(u * 3.14) * Math.min(1, l);
                V3 c = om.clone().lerp(pul, u).mais(la, Math.sin(f) * am).mais(cima, Math.cos(f) * am * .9 + .3 * Math.sin(u * 3.14) * (1 - reto));
                if (junta > 0 && t < FIMG) {
                    // the arms trail behind the spin
                    c.sub(om).gira(cima, -u * (1 - u) * 1.6 * junta).add(om);
                }
                pts.add(c);
            }
            pts.add(pul);
            double st = str, re = reto;
            int n = i;
            br[i].faz(pts, u -> mx(1.05, .82 + .25 * st, u) * (1 + .12 * Math.sin(u * 16 - t * 22 + n) * (1 - re)), 2, .8);
            pu[i].visible = true;
            pu[i].pos.copy(p);
            pu[i].q.set(rumo(d));
            double es = w > 0 && w < .06 ? .7 : 1 + .35 * str;
            pu[i].scale.set(fs / Math.sqrt(es), fs / Math.sqrt(es), fs * es);
            pu[i].u.set("uBri", (float) (.5 * str));
            if (str > .15 && w < 0) {
                for (int j = 0; j < 2; j++) {
                    fitas.risco(p.clone().mais(d, -2.2 - j * .8).add(.25 - j * .5, .3 - j * .45, 0), p.clone().mais(d, -.2).add(.2 - j * .4, .3 - j * .4, 0), .05, .75 * str);
                }
            }
        }
    }

    // four pairs of ring and star, each with a shape of its own
    private void pancadas(double t) {
        for (Bate b : bates) {
            double w = t - b.t;
            if (passou(b.t) && b.id >= 0) {
                G5Cena.treme(fora(lugar(b)), b.tiro ? .3 : .22);
            }
            if (w < 0 || w > .22 || b.id < 0) {
                continue;
            }
            int j = b.k % 4;
            V3 p = lugar(b), d = b.tiro ? b.vai : b.vai.clone().add((b.k % 3 - 1) * .5, .2, 0);
            if (!b.tiro) {
                p.add(0, -.35 + (b.k * .37 % .8) - .25, 0).mais(b.vai, -.4);
            }
            ondas[j].poe(p, d, .35 + 1.25 * eo(w / .2), .45, w / .22);
            claroes[j].poe(p, .5 + .12 * (b.k % 3), w / .13);
        }
    }

    private void letras(double t, double g) {
        Bate um = null, tiro = null;
        for (Bate b : bates) {
            if (b.tiro) {
                tiro = tiro == null ? b : tiro;
            } else if (b.id >= 0 && (um == null || um.k == 0)) {
                um = b;
            }
        }
        if (um != null) {
            whap.pula(t - um.t, .55, lugar(um).add(1.2, 1.5, 0), 1.5, -.12);
        }
        if (tiro != null) {
            boing.pula(t - tiro.t, .6, tiro.ponto.clone().add(-.6, 1.6, 0), 1.3, .14);
        }
        kaboom.pula(g - .02, .75, v(0, 4.3, 1), 2.4, .06);
        Pego cai = null;
        for (Pego x : pegos.values()) {
            if (x.atras) {
                susto.pula(t - Math.max(SAI + .02, x.desde - .12), .3, x.pes.clone().add(0, x.alto + .6, 0), .9);
            }
            cai = x.varrido && (cai == null || !x.atras) ? x : cai;
        }
        double q = g - .72, e = eo(q / .3);
        if (cai != null) {
            if (q > 0) {
                po.poe(cai.pes.clone().add(0, .1, 0), .4 + .8 * e, .15 + .25 * e, .4 + .8 * e, su((q - .05) / .4));
            }
            for (int i = 0; i < 3; i++) {
                double k = t * 4.2 + i * 2.094;
                estrelas[i].pula(q - .15 - i * .05, 1.2, cai.pes.clone().add(Math.cos(k) * .6, .9 + .06 * Math.sin(t * 7 + i), Math.sin(k) * .6), .36, Math.sin(t * 5 + i) * .3);
            }
        }
    }

    @Override
    void camera(Lente c, double t) {
        double k = su((t - INI) / .3) * (1 - su((t - RECO) / .5)), b = queda(t, VARRE, 5, .04);
        c.d = (float) (4 + 3.2 * k + .6 * b);
        c.lado = (float) (1.15 - .5 * k);
        c.alto = (float) (.3 + .9 * k);
        c.fov = (float) (70 + 6 * k);
        c.orb = .25f;
    }
}
