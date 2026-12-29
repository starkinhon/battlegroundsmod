// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.BATE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.DESCE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.ERROU;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.FIM;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.FS;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.INI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.LONGE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.NASCE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.PERTO;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.PETE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.SOBE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.TIRA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom.TRAVA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.GIGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaterniond;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Freedom;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// The Giant's Z: Gomu Gomu no Fist of Freedom (golpes/fist_of_freedom.js). He punches up, the arm is lost in the clouds and
// the fist comes down out of the sky on them. When he lifts it they are stuck to the knuckles: he brings them to his face,
// has a look, and flicks them away.
final class G5Freedom extends G5Ceu {
    private static final double NUNCA = 1e5;

    // the shadow's way, a tick apart from NASCE on
    private final List<V3> trilha = new ArrayList<>();
    private int pego = -1;
    private boolean bateu, ok;
    private double solta = NUNCA;
    private V3 alvoP;
    private List<Chave> pose = pose(true);
    private static final List<Chave> PR = preso();
    private final V3[] rabo = new V3[15];

    private final Braco braco;
    private final Peca punho;
    private final Fitas fi = P.new Fitas();
    private final Onda onB = P.new Onda(.27), on2 = P.new Onda(.77, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f}),
            onP = P.new Onda(.41, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1});
    private final Clarao cla = P.new Clarao(211);
    private final Nuvem nuC = P.new Nuvem(31.1), nuB = P.new Nuvem(32.7, TERRA, TERRA_E), nuS = P.new Nuvem(33.9);
    private final Carta kaboom = P.palavra(G5Pecas.KABOOM), boing = P.palavra(G5Pecas.BOING2), thwack = P.palavra(G5Pecas.THWACK), brilho = P.rabisco(G5Pecas.BRILHO),
            susto = P.rabisco(G5Pecas.SUSTO);

    G5Freedom(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        G5Pecas.Pele pele = G5Cena.pele(dono);
        braco = P.new Braco(pele, true, true);
        punho = P.mao(pele, true);
        alvoP = temAlvo() ? alvoPes() : v(0, 0, 23);
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave olhar(double q) {
        return K(q).hip(0, 11, 0).fr(-3.4, 0, -2).fl(3.4, 0, 2).lean(6).R(-.8, .3, .6);
    }

    private static List<Chave> pose(boolean ok) {
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(3.4).hip(0, 8.6, 0).fr(-4, 0, -2).fl(4, 0, 2.4).cy(-34).lean(16).R(-.6, -.8, -.4).L(.4, .3, .9).hp(10).ease(OUT),
                K(tq(SOBE)).hip(0, 8.2, 0).fr(-4, 0, -2).fl(4, 0, 2.4).cy(-38).lean(18).R(-.6, -.8, -.4).L(.4, .3, .9).hp(12).ease(LINEAR),
                K(tq(SOBE) + 1.6).hip(0, 12, 0).fr(-3.4, 0, -2).fl(3.4, 1, 2.4).cy(20).lean(-14).R(-.1, 1, .1).L(.6, -.7, .2).hp(34).ease(IN),
                K(tq(DESCE) + 2).hip(0, 11.8, 0).fr(-3.4, 0, -2).fl(3.4, 0, 2.4).cy(20).lean(-14).R(-.1, 1, .1).L(.6, -.7, .2).hp(34).ease(LINEAR),
                K(tq(BATE)).hip(0, 9.4, 1).fr(-4, 0, -3).fl(4, 0, 3.4).cy(26).lean(26).R(-.1, .9, .6).L(.7, -.2, -.7).hp(-6).ease(IN),
                K(tq(TIRA)).hip(0, 9.2, 1).fr(-4, 0, -3).fl(4, 0, 3.4).cy(28).lean(28).R(-.1, .9, .6).L(.7, -.2, -.7).hp(-8).ease(LINEAR),
                olhar(tq(PERTO)).L(.6, -.6, .4).hp(4).ease(INOUT)));
        if (ok) {
            k.add(olhar(tq(PERTO) + 6).tilt(8).L(.6, -.5, .5).hp(2).ease(INOUT));
            k.add(olhar(tq(PETE) - 5).tilt(-6).cy(26).L(.85, .3, .35).hp(2).ease(INOUT));
            k.add(olhar(tq(PETE) - 1).cy(34).L(.8, .36, .2).hp(2).ease(INOUT));
            k.add(olhar(tq(PETE) + .6).cy(-14).lean(12).L(-.3, .26, 1).hp(0).ease(IN));
            k.add(olhar(tq(PETE) + 6).cy(-16).lean(10).L(-.2, .3, 1).hp(4).ease(OUT));
            // watches them go
            k.add(K(tq(LONGE)).hip(0, 11.8, 0).fr(-3, 0, -1).fl(3, 0, 1).cy(0).lean(-4).R(-.6, -.8, .1).L(.12, .62, .5).hp(14).ease(INOUT));
            k.add(parado(tq(FIM)));
        } else {
            // nobody on it: looks at his own fist, one side and the other
            k.add(olhar(tq(PERTO) + 5).tilt(10).L(.6, -.6, .4).hp(4).ease(INOUT));
            k.add(olhar(tq(PERTO) + 10).tilt(-6).L(.6, -.6, .4).hp(4).ease(INOUT));
            k.add(K(tq(ERROU) + 9).hip(0, 11.8, 0).fr(-3, 0, -1).fl(3, 0, 1).cy(0).lean(2).R(-.6, -.8, .1).L(.6, -.8, .2).hp(0).ease(INOUT));
            k.add(parado(tq(ERROU + 1.1)));
        }
        return G5Boneco.fill(k);
    }

    private static List<Chave> preso() {
        return G5Boneco.fill(parado(0).fr(-2.8, 0, -1.4).fl(2.8, 0, 1.6), K(tq(BATE)).hip(0, 12, 0).fr(-6.4, 1, 0).fl(6.4, 1, 0).lean(0).R(-1, .6, 0).L(1, .6, 0).hp(0).ease(IN), new Tomba(9999));
    }

    // ---------- what the server tells ----------

    @Override
    void rastro(int i, V3 p, V3 dir) {
        int n = i - (int) Math.round(tk(NASCE));
        while (trilha.size() < n) {
            trilha.add(p);
        }
        if (n >= 0 && trilha.size() == n) {
            trilha.add(p);
        }
    }

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.BATE) {
            bateu = true;
            pego = (int) n;
            ok = pego >= 0;
            alvoP = p;
            solta = ok ? PETE : ERROU;
            pose = pose(ok);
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
        return bateu && !ok ? ERROU + 1.1 : FIM;
    }

    @Override
    double fimCeu() {
        return fim();
    }

    @Override
    double livre() {
        return bateu && !ok ? ERROU + .2 : PETE + .45;
    }

    // ---------- the fist ----------

    // where the shadow is
    private V3 mira(double t) {
        if (trilha.isEmpty()) {
            return alvoP;
        }
        double x = cl((t - NASCE) * 20, 0, trilha.size() - 1);
        int i = (int) Math.min(x, Math.max(0, trilha.size() - 2));
        return trilha.get(i).clone().lerp(trilha.get(Math.min(i + 1, trilha.size() - 1)), x - i);
    }

    private V3 cai() {
        return bateu ? alvoP : mira(TRAVA);
    }

    private record Mao(V3 p, V3 d, V3 cima, double fs, List<V3> meio, double hk, double comp) {
    }

    // where the fist is, where it points and where the arm goes through (om = his shoulder)
    private Mao mao(double t, V3 om) {
        V3 topo = v(om.x + .5, 58, om.z + 6), cima = v(0, 0, 1), a = cai();
        if (t < SOBE || t > solta + .55) {
            return null;
        }
        if (t < DESCE) {
            double k = (t - SOBE) / (DESCE - SOBE);
            V3 p = om.clone().add(0, 3, .5).lerp(topo, Math.pow(k, .8));
            return new Mao(p, v(0, 1, 0), v(0, 0, -1), mx(1.4, 3, k), List.of(om.clone().lerp(p, .5)), su(k * 2), 1);
        }
        if (t < BATE) {
            double k = Math.pow((t - DESCE) / (BATE - DESCE), 1.7);
            V3 m = mira(t), p = v(m.x, mx(62, m.y + FS * .5, k), m.z);
            return new Mao(p, v(0, -1, 0), cima, FS, List.of(v(om.x, 30, om.z + 2), v(om.x * .5, 78, 11), v(p.x, Math.max(70, p.y + 24), p.z)), 1, 1 + .25 * k);
        }
        if (t < TIRA) {
            double w = t - BATE;
            V3 p = Freedom.punho(t, a).add(Math.sin(t * 150) * .07, 0, Math.cos(t * 131) * .07);
            return new Mao(p, v(0, -1, 0), cima, FS,
                    List.of(v(om.x, mx(30, 20, su(w / .1)), om.z + 3), v(om.x * .4, mx(66, 34, su(w / .12)), 12), v(a.x, a.y + mx(50, 26, su(w / .12)), a.z)), 1, .74 + .12 * su(w / .2));
        }
        double k = su((t - TIRA) / (PERTO - TIRA)), f = 1 - su((t - solta - .25) / .3);
        V3 p = Freedom.punho(t, a);
        return new Mao(v(-5.4, 7.2, 5.2).lerp(p, f), Freedom.dir(t), v(0, k, 1 - k + .001), mx(1.5, mx(FS, 3.6, k), f),
                List.of(om.clone().lerp(p, .3).add(-3.4 * k - 1, mx(12, .2, k), mx(2, 1.5, k)), v(mx(a.x, -4.6, k), mx(a.y + 26, 8.2, k), mx(a.z, 9.6, k))), 1 - k, 1);
    }

    // ---------- the frame ----------

    @Override
    void quadro(double t) {
        fi.zera();
        luffy.pose(pose, tq(t));
        luffy.poe(0, 0, 0, 0);
        double w = bateu ? t - BATE : -1, so = t - SOBE;
        cresce(GIGA, 1 + (so > 0 ? .1 * Math.sin(so * 24) * Math.exp(-so * 6) : 0) + (w > 0 ? -.07 * Math.sin(w * 24) * Math.exp(-w * 6) : 0));
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0);
        Mao h = mao(t, om);
        if (h != null) {
            estica(luffy.armR, braco, punho, h.meio, h.p, h.d, new Estica(h.fs, h.cima, h.comp, h.hk, h.hk * .5, h.hk > .5 ? .72 : 2, u -> mx(GIGA, h.fs * 3, Math.pow(u, 2.2)), 0, 0));
        }
        dele(t, h);
        if (h != null && t > DESCE && t < BATE) {
            Sorte r = new Sorte(3);
            for (int i = 0; i < 16; i++) {
                double a = r.d() * 6.283, l = FS * (.5 + r.d() * .35), c = 6 + r.d() * 12, y0 = h.p.y + r.d() * 6 - 1;
                fi.risco(v(h.p.x + Math.cos(a) * l, y0 + c, h.p.z + Math.sin(a) * l), v(h.p.x + Math.cos(a) * l, y0, h.p.z + Math.sin(a) * l), .10 + r.d() * .1, .85);
            }
        }
        V3 a = cai(), nu = a.clone().add(0, .8, 0), cima = v(0, 1, 0);
        double nc = t - SOBE - .2, ab = nc > 0 ? 5 + 5 * eo(nc / .5) : 0;
        nuC.poe(v(om.x + .5, 46, om.z + 6), ab, nc > 0 ? 2 + 1.4 * eo(nc / .5) : 0, ab, nc > 0 ? su((nc - .1) / .6) : 1);
        cla.poe(nu, 4.6, w / .2);
        onB.poe(nu, cima, 4 + (ok ? 14 : 3) * eo(w / .5), 1 + 2.6 * eo(w / .4), w / .55);
        on2.poe(a.clone().add(0, .6, 0), cima, 5 + (ok ? 20 : 2) * eo((w - .08) / .6), 1.2, w > .08 ? (w - .08) / .62 : -1);
        fuma(nuB, a.clone().add(0, .1, 0), w, ok ? 8.4 : 5.2, .32, .55);
        double pe = ok ? t - PETE : -1, lo = ok ? t - LONGE : -1;
        onP.poe(v(1.4, 8.2, 5.8), v(.5, .3, 1), .6 + 3.4 * eo(pe / .3), .7, pe / .32);
        kaboom.pula(w - .03, .85, a.clone().add(-7.5, 9, -1), 6, .1);
        boing.pula(ok ? t - TIRA - .06 : -1, .45, v(5, 7, 18), 3, -.1);
        thwack.pula(pe, .6, v(3.6, 10.6, 6), 3.2, -.12);
        susto.pula(t - DESCE - .02, .4, temAlvo() ? alvoPes().add(0, alvoAlto() + 1, 0) : a.clone().add(0, 2.9, 0), 1.2);
        if (lo > 0 && rabo[0] != null) {
            // where they were last seen
            fuma(nuS, rabo[0], lo, 5, .9, .5);
            brilho.pula(lo, .35, rabo[0], 7);
        }
        rei(fi, a.clone().add(0, 2, 0), w, 2.6, 3, 15, v(0, 0, 0), a.y, 7300);
        treme(SOBE, v(0, 0, 0), .5);
        if (bateu) {
            treme(BATE, a, 2.1);
        }
        if (ok) {
            treme(PETE, v(0, 0, 0), .5);
        }
        fi.manda();
    }

    // squashed flat on the knuckles, looked at, and gone spinning
    private void dele(double t, Mao h) {
        if (!ok || t < BATE || entidade(pego) == null) {
            return;
        }
        inim.pose(PR, tk(t));
        if (t < TIRA) {
            inimQuanto = SUMIU;
            return;
        }
        double tam = 1.5;
        if (t < PETE && h != null) {
            Quaterniond q = G5Pecas.rumo(h.d, v(0, 1, .2));
            inim.scale.set(tam * 1.15, tam, tam * .16);
            inim.q.set(q);
            V3 m = v(0, .95 * tam, 0).gira(q);
            inim.pos.copy(h.p).mais(h.d, h.fs * h.comp * .5 + .06).sub(m);
            inim.pos.x += t > PERTO ? Math.sin((t - PERTO) * 22) * .03 : 0;
            inimQuanto = 2;
            rabo[0] = null;
            return;
        }
        double w = t - PETE, u = cl(w / (LONGE - PETE));
        if (u >= 1) {
            return;
        }
        // from here the game throws them: ours is the spin and how they get their shape back
        V3 p = dentro(entidade(pego).getPosition(G5Cena.parcial)).add(0, .95, 0).lerp(v(1.2, 8.2, 5.6), 1 - su(w / .12));
        double z = mx(1.5, 1, su(u * 3));
        inim.scale.set(z, z, mx(.16, z, elas(w / .3, 2)));
        double f = 1 - su((u - .7) / .3);
        inim.q.rotationXYZ(u * 26 * f, u * 9 * f, 0);
        inim.pos.copy(p).sub(v(0, .95, 0).gira(inim.q));
        inimQuanto = 2;
        if (rabo[0] == null) {
            java.util.Arrays.setAll(rabo, i -> p.clone());
        }
        // the trail: where they have been, a sixtieth of a second apart
        while (passo < w) {
            passo += 1 / 60.0;
            System.arraycopy(rabo, 0, rabo, 1, rabo.length - 1);
            rabo[0] = p.clone();
        }
        for (int i = 1; i < rabo.length; i++) {
            fi.trecho(rabo[i], rabo[i - 1], .8 * (1 - i / 15.0), .8 * (1 - (i - 1) / 15.0), .75, .75, G5Pecas.BRANCO, true);
        }
    }

    private double passo;

    // ---------- the sky ----------

    @Override
    void ceu(AtoGigante a) {
        double w = bateu ? t - BATE : -1, s = t < BATE + .05 ? su((t - NASCE) / .3) : 0, so = t - SOBE;
        Vector3f p = a.la(mira(t));
        a.v.set("uSomb", p.x, p.y + 30, p.z, (float) mx(1.5, FS * .62, s)).set("uSombD", 0, -1, 0).set("uSombF", (float) (.85 * s));
        a.poe("uBola", cai().clone().add(0, .8, 0));
        a.v.set("uCorL", 1, .62f, .24f).set("uAlc", 14).set("uLuz", (float) (w > 0 ? .5 * Math.exp(-w * 6) : 0));
        a.v.set("uVento", (float) (w > 0 ? 3 * Math.exp(-w * 3) : so > 0 ? 1.2 * Math.exp(-so * 5) : 0));
        luz.copy(cai());
        luzF = a.v.get("uLuz");
        luzAlc = 14;
    }

    @Override
    Ola ola(double t) {
        return nova(t, Ola.passo(SOBE, v(0, 0, 0), .4, 2.4), Ola.passo(bateu ? BATE : NUNCA, cai(), 1.5, 3.4));
    }

    // ---------- the camera ----------

    @Override
    void camera(Lente c, double t) {
        double s = su((t - SOBE) / .25) * (1 - su((t - BATE + .22) / .22)), b = t > BATE ? Math.exp(-(t - BATE) * 4) * su((t - BATE) / .05) : 0, l = ok ? su((t - PETE) / .3) * (1 - su((t - LONGE - .2) / .5)) : 0;
        lente(c, 13.5 + 2.5 * s + 1.2 * b, 5.4, 2.4, 72 + 5 * s - 5 * b);
        c.sobe = (float) (9 * s + 9 * l);
        c.orb = .1f;
    }
}
