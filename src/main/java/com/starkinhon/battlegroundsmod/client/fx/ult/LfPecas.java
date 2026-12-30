// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

// What Luffy's moves before the Gear 5 share (forja/luffy-remake, golpes/borracha.js and energia.js, the page Stark approved
// 2026-12-30): the torn ring of air, the hollow jet that follows a punch, steam and dust, streaks, chips, the burst of a
// blow and the squeezed haki fist. On top of what the Gear 5 already has (G5Pecas: the rubber arm in his own skin, hands,
// bolts). Each kind is one draw call for all its copies, and the card moves them: nothing is sent again after the start.
class LfPecas extends G5Pecas {
    // The frame of what stands on the ground: the same place without the tilt of the aim.
    Vals comumChao;

    static double ha(double n) {
        return Tinta.ha(n);
    }

    static double ou(double x, double se) {
        return Double.isNaN(x) ? se : x;
    }

    // One copy of a piece, or the recipe for many of them (leva, riscos, lascas). Times are in seconds from the key.
    static final class It {
        V3 p, d, v, a, b, arco;
        double t, R = Double.NaN, dura = Double.NaN, g = Double.NaN, sem = Double.NaN, pua = .8, corre, vai = Double.NaN, torce, boca = .45, rabo = 1, cresce = .9, piso = -99, giro = Double.NaN,
                comp = .45, chato = 1;
        // recipes only
        double forca = 5, leque = Double.NaN, raio = .6, fundo, vy = 1.6, espalha = .05, r0 = .25, r1 = .6, de = .55, volta, vel = 6, frente = 4;

        It t(double x) {
            t = x;
            return this;
        }

        It R(double x) {
            R = x;
            return this;
        }

        It dura(double x) {
            dura = x;
            return this;
        }

        It g(double x) {
            g = x;
            return this;
        }

        It sem(double x) {
            sem = x;
            return this;
        }

        It pua(double x) {
            pua = x;
            return this;
        }

        It corre(double x) {
            corre = x;
            return this;
        }

        It vai(double x) {
            vai = x;
            return this;
        }

        It torce(double x) {
            torce = x;
            return this;
        }

        It boca(double x) {
            boca = x;
            return this;
        }

        It rabo(double x) {
            rabo = x;
            return this;
        }

        It arco(V3 x) {
            arco = x;
            return this;
        }

        It cresce(double x) {
            cresce = x;
            return this;
        }

        It piso(double x) {
            piso = x;
            return this;
        }

        It giro(double x) {
            giro = x;
            return this;
        }

        It comp(double x) {
            comp = x;
            return this;
        }

        It chato(double x) {
            chato = x;
            return this;
        }

        It forca(double x) {
            forca = x;
            return this;
        }

        It leque(double x) {
            leque = x;
            return this;
        }

        It raio(double x) {
            raio = x;
            return this;
        }

        It fundo(double x) {
            fundo = x;
            return this;
        }

        It vy(double x) {
            vy = x;
            return this;
        }

        It espalha(double x) {
            espalha = x;
            return this;
        }

        It r0(double x) {
            r0 = x;
            return this;
        }

        It r1(double x) {
            r1 = x;
            return this;
        }

        It de(double x) {
            de = x;
            return this;
        }

        It volta(double x) {
            volta = x;
            return this;
        }

        It vel(double x) {
            vel = x;
            return this;
        }

        It frente(double x) {
            frente = x;
            return this;
        }
    }

    static It o(double t) {
        return new It().t(t);
    }

    // a ring at p looking along d
    static It anel(V3 p, V3 d, double R, double t, double dura) {
        It i = new It().t(t).R(R).dura(dura);
        i.p = p.clone();
        i.d = d.clone();
        return i;
    }

    // a jet from a to b
    static It jato(V3 a, V3 b, double R, double t, double dura) {
        It i = new It().t(t).R(R).dura(dura);
        i.a = a.clone();
        i.b = b.clone();
        return i;
    }

    // a puff at p going v
    static It gomo(V3 p, V3 v, double R, double t, double dura) {
        It i = new It().t(t).R(R).dura(dura);
        i.p = p.clone();
        i.v = v.clone();
        return i;
    }

    // a burst at p
    static It estouro(V3 p, double R, double t, double dura, double sem) {
        It i = new It().t(t).R(R).dura(dura).sem(sem);
        i.p = p.clone();
        return i;
    }

    // a streak from a to b
    static It fio(V3 a, V3 b, double giro, double t, double dura, double comp, double g) {
        It i = new It().t(t).dura(dura).giro(giro).comp(comp).g(g);
        i.a = a.clone();
        i.b = b.clone();
        return i;
    }

    @SafeVarargs
    static List<It> junta(List<It>... l) {
        List<It> r = new ArrayList<>();
        for (List<It> x : l) {
            r.addAll(x);
        }
        return r;
    }

    // ---------- many of them at once (the page's own dice, in the same order) ----------

    static V3 un(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    // his body in boxes: middle, half sizes, how much of it there is
    private static final double[][] CORPO = {{0, 1.64, 0, .25, .25, .25, 1.6}, {0, 1.05, 0, .24, .36, .13, 2}, {-.35, 1.05, 0, .11, .36, .12, 1}, {.35, 1.05, 0, .11, .36, .12, 1},
            {-.12, .35, 0, .12, .35, .12, 1.1}, {.12, .35, 0, .12, .35, .12, 1.1}};

    // a point on his skin
    static V3 pele(Sorte r) {
        double k = r.d() * 7.8;
        double[] c = CORPO[0];
        for (double[] b : CORPO) {
            c = b;
            if ((k -= b[6]) < 0) {
                break;
            }
        }
        int f = (int) Math.floor(r.d() * 6);
        double[] q = {r.d() * 2 - 1, r.d() * 2 - 1, r.d() * 2 - 1};
        q[f % 3] = f > 2 ? 1 : -1;
        return v(c[0] + q[0] * c[3], c[1] + q[1] * c[4], c[2] + q[2] * c[5]);
    }

    // dust thrown up: all round, or in a fan ahead (leque)
    static List<It> leva(Sorte r, int n, V3 c, It o) {
        List<It> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double a = Double.isNaN(o.leque) ? i * 2.39996 + r.d() : (r.d() - .5) * o.leque, q = o.raio * Math.sqrt(r.d()), f = o.forca * (.4 + .8 * r.d());
            It k = new It();
            k.p = c.clone().add(Math.sin(a) * q, .1 + .3 * r.d(), Math.cos(a) * q + o.fundo * r.d());
            k.v = v(Math.sin(a) * f, o.vy * r.d(), Math.cos(a) * f);
            k.t = o.t + o.espalha * r.d();
            k.dura = ou(o.dura, .9) * (.6 + .7 * r.d());
            k.R = ou(o.R, .4) * (.55 + .8 * r.d());
            k.piso = o.piso == -99 ? .05 : o.piso;
            l.add(k);
        }
        return l;
    }

    // streaks of wind round a line
    static List<It> riscos(Sorte r, int n, V3 a, V3 b, It o) {
        V3 d = b.clone().sub(a);
        double L = d.len();
        d.vezes(1 / L);
        V3 x = (Math.abs(d.y) > .93 ? v(1, 0, 0) : v(0, 1, 0)).cross(d).norm(), y = d.clone().cross(x);
        List<It> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double w = i * 2.39996 + r.d(), q = o.r0 + o.r1 * r.d(), u = r.d() * o.de, k = Math.min(1.25, u + .3 + .5 * r.d());
            It e = new It();
            e.a = a.clone().mais(d, L * u).mais(x, Math.cos(w) * q).mais(y, Math.sin(w) * q);
            e.b = a.clone().mais(d, L * k).mais(x, Math.cos(w + o.volta) * q).mais(y, Math.sin(w + o.volta) * q);
            e.giro = ou(o.giro, .8) * (r.d() - .5);
            e.t = o.t + ou(o.vai, .06) * u + .03 * r.d();
            e.dura = ou(o.dura, .22) * (.7 + .7 * r.d());
            e.comp = .5 + .3 * r.d();
            e.g = ou(o.g, .05) * (.5 + r.d());
            l.add(e);
        }
        return l;
    }

    // light chips that jump from where a punch lands
    static List<It> lascas(Sorte r, int n, V3 p, V3 d, It o) {
        List<It> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            It e = new It();
            e.v = un(r);
            e.v.vezes(o.vel * (.5 + r.d())).mais(d, o.frente * r.d());
            e.p = p.clone();
            e.t = o.t + .02 * r.d();
            e.dura = .2 + .35 * r.d();
            e.g = ou(o.g, .05) * (.35 + r.d());
            e.vai = .6;
            l.add(e);
        }
        return l;
    }

    // ---------- the pieces ----------

    // Numbers of a shape, made once: each move only makes its own copies' list.
    private static final Map<String, float[]> PONTOS = new HashMap<>();
    private static final Map<String, int[]> FACES = new HashMap<>();

    private static Mesh casca(int ns, int nc, boolean volta) {
        String k = ns + "x" + nc + volta;
        float[] p = PONTOS.computeIfAbsent(k, q -> {
            float[] f = new float[(ns + 1) * (nc + 1) * 3];
            for (int i = 0, o = 0; i <= ns; i++) {
                for (int j = 0; j <= nc; j++, o += 3) {
                    f[o] = i / (float) ns;
                    f[o + 1] = (float) (j / (double) nc * (volta ? 6.28318 : 1));
                }
            }
            return f;
        });
        int[] ix = FACES.computeIfAbsent(k, q -> {
            int[] f = new int[ns * nc * 6];
            for (int i = 0, o = 0; i < ns; i++) {
                for (int j = 0; j < nc; j++) {
                    int e = i * (nc + 1) + j;
                    for (int w : new int[] {e, e + 1, e + nc + 1, e + 1, e + nc + 2, e + nc + 1}) {
                        f[o++] = w;
                    }
                }
            }
            return f;
        });
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh bola(int det) {
        String k = "b" + det;
        float[] p = PONTOS.get(k);
        if (p == null) {
            Mesh m = UltGl.ball(det, false);
            PONTOS.put(k, p = m.pontos());
            FACES.put(k, m.faces());
        }
        return new Mesh(FACES.get(k)).data(0, 3, p);
    }

    private static final Mesh octaedro() {
        return new Mesh(new int[] {0, 2, 4, 0, 4, 3, 0, 3, 5, 0, 5, 2, 1, 2, 5, 1, 5, 3, 1, 3, 4, 1, 4, 2}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }

    // medium quality: fewer copies of what is only air
    static boolean media() {
        return FxConfig.effectQuality() < 2;
    }

    // Copies of one shape, each with its own clock.
    class Leva extends Peca {
        final int n;
        double ini = 1e9, fim = -1e9;
        boolean chao;

        Leva(String shader, Mesh mesh, int modo, double ordem, List<It> l) {
            super(shader, mesh, modo, ordem, true);
            n = l.size();
            for (It i : l) {
                ini = Math.min(ini, i.t);
                fim = Math.max(fim, i.t + i.dura);
            }
        }

        void em(double s) {
            visible = n > 0 && s > ini && s < fim;
            u.set("uK", (float) s);
        }

        // stands on the ground, whatever the aim's tilt
        Leva chao() {
            chao = true;
            return this;
        }

        @Override
        void desenha(Vals comum) {
            UltGl.mesh(shader, mesh, n, modo, chao ? comumChao : comum, u);
        }
    }

    private interface Conta {
        double[] de(It i, int n);
    }

    private static float[] lista(List<It> l, Conta c) {
        float[] f = null;
        int k = 0;
        for (int i = 0; i < l.size(); i++) {
            double[] q = c.de(l.get(i), i);
            if (f == null) {
                f = new float[l.size() * q.length];
            }
            for (double x : q) {
                f[k++] = (float) x;
            }
        }
        return f == null ? new float[4] : f;
    }

    private static List<It> menos(List<It> l, int cada) {
        if (!media() || l.size() < 4) {
            return l;
        }
        List<It> r = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) {
            if (i % cada == 0) {
                r.add(l.get(i));
            }
        }
        return r;
    }

    Leva roscas(int pal, double sem, List<It> l) {
        return roscas(pal, sem, 240, l);
    }

    Leva roscas(int pal, double sem, int n, List<It> l) {
        Mesh m = casca(media() ? n * 2 / 3 : n, media() ? 7 : 9, true);
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.p.x, r.p.y, r.p.z, r.t})).each(7, 4, lista(l, (r, i) -> new double[] {r.d.x, r.d.y, r.d.z, r.R}))
                .each(8, 4, lista(l, (r, i) -> new double[] {r.dura, ou(r.g, .2), ou(r.sem, ha(i * 3.1 + sem) * 9), r.pua})).each(9, 4, lista(l, (r, i) -> new double[] {r.corre, 0, 0, 0}));
        return usa(new Leva("luffy_rosca", m, UltGl.SOLIDA, 8, l), pal);
    }

    Leva jatos(int pal, double sem, List<It> l) {
        return jatos(pal, sem, 44, 36, l);
    }

    Leva jatos(int pal, double sem, int n, int volta, List<It> l) {
        Mesh m = casca(media() ? n * 2 / 3 : n, media() ? volta * 2 / 3 : volta, true);
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.a.x, r.a.y, r.a.z, r.t})).each(7, 4, lista(l, (r, i) -> new double[] {r.b.x, r.b.y, r.b.z, r.R}))
                .each(8, 4, lista(l, (r, i) -> new double[] {ou(r.vai, .06), r.dura, r.torce, r.boca})).each(9, 4, lista(l, (r, i) -> new double[] {ou(r.sem, ha(i * 5.3 + sem) * 7), 0, r.rabo, 0}))
                .each(10, 3, lista(l, (r, i) -> r.arco == null ? new double[3] : new double[] {r.arco.x, r.arco.y, r.arco.z}));
        return usa(new Leva("luffy_jato", m, UltGl.SOLIDA, 7, l), pal);
    }

    static final int VAPOR = 0, ROSA = 1, POEIRA = 2, VINHO = 3;
    private static final float[][][] TOM = {{{1.02f, 1, 1}, {.72f, .74f, .84f}}, {{1.05f, .97f, .97f}, {.86f, .63f, .69f}}, {{.90f, .84f, .75f}, {.50f, .43f, .36f}}, {{.96f, .90f, .92f}, {.46f, .34f, .40f}}};

    Leva vapor(int tom, double sem, double sobe, double al, List<It> l) {
        return vapor(tom, sem, sobe, al, 4, 2.4, l);
    }

    // det: how round each puff is; the big near ones ask for more
    Leva vapor(int tom, double sem, double sobe, double al, int det, double freio, List<It> tudo) {
        List<It> l = menos(tudo, 2);
        double maior = l.size() < tudo.size() ? 1.22 : 1;
        Mesh m = bola(media() ? Math.min(3, det) : det);
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.p.x, r.p.y, r.p.z, r.t})).each(7, 4, lista(l, (r, i) -> new double[] {r.v.x, r.v.y, r.v.z, r.dura}))
                .each(8, 4, lista(l, (r, i) -> new double[] {r.R * maior, ha(i * 1.93 + sem + .7), r.cresce, r.piso}));
        Leva p = usa(new Leva("luffy_vapor", m, UltGl.ALFA, 12, l), 0);
        p.u.set("uSobe", (float) sobe).set("uFreio", (float) freio).set("uAl", (float) al).set("uCl", TOM[tom][0]).set("uEs", TOM[tom][1]);
        return p;
    }

    Leva fios(int pal, double sem, List<It> l) {
        return fios(pal, sem, 26, l);
    }

    Leva fios(int pal, double sem, int ns, List<It> tudo) {
        List<It> l = menos(tudo, 2);
        Mesh m = casca(media() ? ns / 2 : ns, 6, true);
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.a.x, r.a.y, r.a.z, ha(i * 1.37 + sem + 2)})).each(7, 4, lista(l, (r, i) -> new double[] {r.b.x, r.b.y, r.b.z, ou(r.giro, 0)}))
                .each(8, 4, lista(l, (r, i) -> new double[] {r.t, r.dura, r.comp, r.g}));
        Leva p = usa(new Leva("luffy_fio", m, UltGl.SOLIDA, 7, l), pal);
        p.u.set("uAlvo", 0, 0, 0).set("uPresa", 0).set("uFrio", 0);
        return p;
    }

    Leva brasas(int pal, double sem, double sobe, List<It> tudo) {
        List<It> l = menos(tudo, 2);
        Mesh m = octaedro();
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.p.x, r.p.y, r.p.z, ha(i * 2.11 + sem + 5)})).each(7, 4, lista(l, (r, i) -> new double[] {r.v.x, r.v.y, r.v.z, r.t}))
                .each(8, 3, lista(l, (r, i) -> new double[] {r.dura, r.g, ou(r.vai, .5)}));
        Leva p = usa(new Leva("luffy_brasa", m, UltGl.SOLIDA, 8, l), pal);
        p.u.set("uSobe", (float) sobe).set("uFica", 0);
        return p;
    }

    Leva estouros(int pal, int det, List<It> l) {
        Mesh m = bola(Math.max(8, media() ? det / 2 : det * 3 / 4));
        m.each(6, 4, lista(l, (r, i) -> new double[] {r.p.x, r.p.y, r.p.z, r.t})).each(7, 4, lista(l, (r, i) -> new double[] {r.R, r.dura, ou(r.sem, ha(i + 3.3)), 0}))
                .each(8, 1, lista(l, (r, i) -> new double[] {r.chato}));
        return usa(new Leva("luffy_estouro", m, UltGl.SOLIDA, 6, l), pal);
    }

    private Leva usa(Leva l, int pal) {
        l.u.set("uTom", pal);
        return l;
    }

    // How far the last copy goes: the move is over after it.
    double acaba() {
        double f = 0;
        for (Peca p : pecas) {
            f = p instanceof Leva l && l.n > 0 ? Math.max(f, l.fim) : f;
        }
        return f;
    }

    void em(double s) {
        for (Peca p : pecas) {
            if (p instanceof Leva l) {
                l.em(s);
            }
        }
    }

    // ---------- the rubber arm between two points ----------

    // How an arm looks right now.
    static final class Braco4 {
        double g = 1, mao = Double.NaN, fino = Double.NaN, calo, onde, am, n = 2, f, arco, dobra, hk = 2, torce;

        Braco4 g(double x) {
            g = x;
            return this;
        }

        Braco4 mao(double x) {
            mao = x;
            return this;
        }

        Braco4 fino(double x) {
            fino = x;
            return this;
        }

        // the force running inside it, as a lump at onde (0 shoulder .. 1 fist)
        Braco4 calo(double x, double em) {
            calo = x;
            onde = em;
            return this;
        }

        // the sway: how wide, how many bends, where they are
        Braco4 am(double x, double vezes, double fase) {
            am = x;
            n = vezes;
            f = fase;
            return this;
        }

        Braco4 arco(double x) {
            arco = x;
            return this;
        }

        Braco4 dobra(double x) {
            dobra = x;
            return this;
        }

        Braco4 hk(double x) {
            hk = x;
            return this;
        }

        Braco4 torce(double x) {
            torce = x;
            return this;
        }
    }

    static Braco4 b() {
        return new Braco4();
    }

    // Gives back which way the fist looks.
    static V3 estica(Braco m, V3 de, V3 ate, Braco4 o) {
        V3 d = ate.clone().sub(de);
        double L = d.len();
        if (L < .15) {
            m.visible = false;
            return v(0, 0, 1);
        }
        d.vezes(1 / L);
        V3 x = (Math.abs(d.y) > .93 ? v(1, 0, 0) : v(0, 1, 0)).cross(d).norm(), y = d.clone().cross(x);
        List<V3> pts = new ArrayList<>();
        for (int i = 0; i <= 14; i++) {
            double u = i / 14.0, w = Math.sin(u * Math.PI) * o.am * Math.min(1, L / 4);
            pts.add(de.clone().lerp(ate, u).mais(y, Math.sin(u * o.n * 6.283 - o.f) * w + o.arco * Math.sin(u * Math.PI)).mais(x, Math.cos(u * o.n * 5.1 - o.f * .8 + 1) * w * .6));
        }
        double ma = ou(o.mao, o.g * 1.12), fi = ou(o.fino, Math.max(.8, 1 / Math.sqrt(Math.max(1, L * .2))));
        return m.faz(pts, u -> {
            double g = mx(o.g * fi, o.g, su((.06 - u) / .06)) + o.calo * Math.exp(-Math.pow((u - o.onde) / .055, 2));
            if (o.dobra != 0) {
                g *= 1 + o.dobra * Math.abs(Math.sin(u * L * 3.2));
            }
            return mx(g, ma, su((u - .93) / .05));
        }, o.hk, o.torce);
    }

    // ---------- the Kong Gun's fist: haki squeezed into itself ----------

    private static final double[][] PERFIL = {{0, -1.02, 0}, {.30, -1.02, 0}, {.62, -.99, 0}, {.66, -.90, 1}, {.84, -.86, 0}, {.97, -.62, 0}, {1.02, -.20, 0}, {1.0, .16, 0}, {.94, .34, 0}, {.86, .43, 0},
            {.80, .44, 1}, {.80, .50, .2}, {.76, .60, 0}, {.68, .64, 0}, {.63, .63, 1}, {.63, .69, .2}, {.60, .78, 0}, {.53, .81, 0}, {.49, .79, 1}, {.48, .72, 1}, {0, .70, 1}};

    private static Mesh punhoMalha() {
        int N = 72, C = (PERFIL.length - 1) * 3 + 1;
        float[] p = new float[C * (N + 1) * 3], n = new float[p.length], g = new float[C * (N + 1)];
        int[] ix = new int[(C - 1) * N * 6];
        int o = 0, k = 0;
        for (int i = 0; i < C; i++) {
            double[] a = PERFIL[i / 3], b = PERFIL[Math.min(PERFIL.length - 1, i / 3 + 1)];
            double w = i % 3 / 3.0, r = mx(a[0], b[0], w), z = mx(a[1], b[1], w), f = mx(a[2], b[2], w);
            for (int j = 0; j <= N; j++, o += 3) {
                double t = j / (double) N * 6.28318, c = Math.cos(t), s = Math.sin(t), q = 1 / Math.pow(Math.pow(Math.abs(c), 4) + Math.pow(Math.abs(s), 4), .25);
                p[o] = (float) (c * q * r);
                p[o + 1] = (float) (s * q * r * .94);
                p[o + 2] = (float) z;
                g[k++] = (float) f;
            }
        }
        k = 0;
        for (int i = 0; i < C - 1; i++) {
            for (int j = 0; j < N; j++) {
                int e = i * (N + 1) + j;
                for (int q : new int[] {e, e + 1, e + N + 1, e + 1, e + N + 2, e + N + 1}) {
                    ix[k++] = q;
                }
            }
        }
        for (int i = 0; i < ix.length; i += 3) {
            int a = ix[i] * 3, b = ix[i + 1] * 3, c = ix[i + 2] * 3;
            double ux = p[c] - p[b], uy = p[c + 1] - p[b + 1], uz = p[c + 2] - p[b + 2], vx = p[a] - p[b], vy = p[a + 1] - p[b + 1], vz = p[a + 2] - p[b + 2];
            double[] q = {uy * vz - uz * vy, uz * vx - ux * vz, ux * vy - uy * vx};
            for (int e : new int[] {a, b, c}) {
                for (int f = 0; f < 3; f++) {
                    n[e + f] += (float) q[f];
                }
            }
        }
        for (int i = 0; i < n.length; i += 3) {
            double l = Math.sqrt(n[i] * n[i] + n[i + 1] * n[i + 1] + n[i + 2] * n[i + 2]);
            for (int f = 0; f < 3 && l > 1e-9; f++) {
                n[i + f] /= (float) l;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n).data(3, 1, g);
    }

    private static Mesh dedosMalha() {
        Massa m = new Massa();
        double[] h = {.56, .62, .60, .52}, y = {.02, .04, .03, 0}, z = {0, .035, .025, -.02};
        for (int i = 0; i < 4; i++) {
            m.caixa(.205, h[i], .5, .07, em(-.33 + i * .22, y[i], .74 + z[i]));
        }
        return m.caixa(.52, .17, .3, .07, em(.06, -.34, .80, 0, 0, .14)).pronta();
    }

    final class PunhoK {
        private final Peca corpo, dedos;

        PunhoK(double sem) {
            corpo = new Peca("luffy_haki", forma("lf_punho", LfPecas::punhoMalha), UltGl.SOLIDA, 0, false);
            dedos = new Peca("luffy_haki", forma("lf_dedos", LfPecas::dedosMalha), UltGl.SOLIDA, 0, false);
            for (Peca p : new Peca[] {corpo, dedos}) {
                p.u.set("uSe", (float) sem).set("uQe", 1);
            }
        }

        // aperta: squeezed by the blow, 0 to 1
        void poe(V3 c, V3 d, double tam, double aperta) {
            for (Peca p : new Peca[] {corpo, dedos}) {
                p.visible = tam > .01;
                p.pos.copy(c);
                p.q.set(rumo(d));
                p.scale.set(tam * (1 + .22 * aperta), tam * (1 + .22 * aperta), tam * (1 - .42 * aperta));
            }
        }

        void some() {
            corpo.visible = dedos.visible = false;
        }
    }

    // His giant hands take the night like the arm they end.
    @Override
    Peca mao(Pele pele, boolean punho) {
        Peca p = super.mao(pele, punho);
        p.u.set("uAmb", -.30f, -.28f, -.12f);
        return p;
    }

    // His open hand gone black (the Leo Bazooka).
    Peca maoHaki(double sem) {
        Peca p = new Peca("luffy_haki", forma("palma", G5Pecas::palmaG), UltGl.SOLIDA, 0, false);
        p.u.set("uSe", (float) sem).set("uQe", 1);
        return p;
    }

    // The Fusen: his own shirt blown up round him.
    Peca balao(Pele pele) {
        Peca b = new Peca("luffy_balao", bola(media() ? 22 : 34), UltGl.SOLIDA, 0, true);
        b.textura = pele.tex();
        return b;
    }

    // ---------- the Rifle's own air ----------

    final class Helice extends Peca {
        Helice(double sem) {
            super("luffy_helice", casca(media() ? 100 : 150, media() ? 6 : 8, true), UltGl.SOLIDA, 8, true);
            u.set("uSe", (float) sem).set("uTom", 5);
        }

        void em(double s, V3 a, V3 b) {
            visible = s > .01 && s < .5;
            u.set("uA", (float) a.x, (float) a.y, (float) a.z).set("uB", (float) b.x, (float) b.y, (float) b.z).set("uF", (float) (su(s / .13) * .98 + .02))
                    .set("uI", (float) (.06 + .8 * su((s - .14) / .34))).set("uGi", (float) (s * 30)).set("uId", (float) su((s - .16) / .34));
        }
    }

    final class Flor extends Peca {
        Flor() {
            super("luffy_flor", casca(110, 14, false), UltGl.SOLIDA, 9, true);
            u.set("uTom", 5);
        }

        void em(double q, V3 c) {
            visible = q > 0 && q < .5;
            u.set("uQ", (float) q).set("uC", (float) c.x, (float) c.y, (float) c.z);
        }
    }

}
