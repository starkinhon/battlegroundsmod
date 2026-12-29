// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.BATE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.CAI2;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.CAI3;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.CAIU;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.CALA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.CHEGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.FIM;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.FUMA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.FURA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.INI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.LARGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.LINHA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.PADRAO;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.SOLTA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.TOMBA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.TORCE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle.TRAVA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.GIGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Parte;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Massa;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Rifle;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Giant's V: Gomu Gomu no Dawn Thor Rifle (golpes/thor_rifle.js), with the weight of an ult. The sky closes and thunders,
// three bolts fall on his fist and with each the arm is wrung once more. Everything goes quiet and he lets go: the punch
// stops on the target, whose bones show, and the lightning comes out of their back like a bullet, opens a furrow, cuts
// whatever is in the way and tears the clouds in a straight line. At the end of it the spring of lightning that was round
// his arm unwinds up to the sky. The target is still standing, burnt, on the bit of ground that was left.
final class G5Rifle extends G5Ceu {
    private static final double SOLTO = LARGA - .3;
    private static final List<Chave> POSE = pose(), PR = dele();
    // the bolts that fall along the furrow: when, how far ahead of him with the target at 26, on which side of it
    private static final double[][] CAEM = new double[6][];
    // the thunder of the back: when, x, z, how strong. It stops for the silence before the shot
    private static final double[][] TROV;
    private static final float[] LUZ = {1.2f, 1.12f, 1}, LUZ_F = {.66f, .46f, 1}, RAIO = {1.25f, 1.15f, .72f}, RAIO_F = {1.1f, .62f, .12f};
    static {
        for (int i = 0; i < 6; i++) {
            CAEM[i] = new double[] {CHEGA + .16 + i * .11, 38 + i * 12 + i % 2 * 4, i % 2 == 1 ? 3.4 : -3};
        }
        List<double[]> t = new ArrayList<>(List.of(new double[][] {{.98, -46, 92, 1.5}, {1.16, 34, 60, 1.3}, {CAIU, 0, 6, 2.6}, {1.58, 58, 104, 1.5}, {CAI2, -8, 14, 2.6}, {1.93, -52, 70, 1.6},
                {CAI3, 6, 20, 3.2}, {2.3, 20, 120, 1.4}, {FURA, 0, 50, 2.6}, {CHEGA, 0, 112, 3.4}, {LARGA + .3, -60, 110, 1.2}, {FUMA + .3, 64, 80, .9}}));
        for (int i = 0; i < 6; i++) {
            t.add(new double[] {CAEM[i][0], i % 2 == 1 ? 26 : -26, CAEM[i][1], 2.3});
        }
        TROV = t.toArray(new double[0][]);
    }

    // where the fist stops and the ground at the end of the line, in the world, once the server says so
    private Vec3 alvoW, fimW;
    private int pego = -1;
    private double rumo, visto = -1;
    private boolean travou;
    // this frame's
    private V3 a = v(0, 0, PADRAO), z = v(0, 0, PADRAO + LINHA), punho = new V3();
    private double cala, en;

    private final Braco braco;
    private final Peca mao;
    private final Fitas fi = P.new Fitas(5600);
    private static final float[] C1 = {1.25f, 1.2f, .9f}, C2 = {1, .62f, .14f};
    private final Onda[] onR = {P.new Onda(.23, C1, C2), P.new Onda(.61, C1, C2), P.new Onda(.41, C1, C2)}, onS = new Onda[4],
            onF = {P.new Onda(.17, new float[] {1.3f, 1.22f, .95f}, new float[] {1, .62f, .16f}), P.new Onda(.67, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f}),
                    P.new Onda(.39, new float[] {1.3f, 1.22f, .95f}, new float[] {1, .62f, .16f})};
    private final Onda onB = P.new Onda(.87, C1, C2), onC = P.new Onda(.51);
    private final Clarao cla = P.new Clarao(231), claM = P.new Clarao(237), claF = P.new Clarao(251);
    private final Nuvem nuL = P.new Nuvem(63.1, TERRA, TERRA_E);
    private final Nuvem[] puf = new Nuvem[4];
    private final Osso[] ossos;
    private final Carta kaboom = P.palavra(G5Pecas.KABOOM), wham = P.palavra(G5Pecas.WHAM), thwack = P.palavra(G5Pecas.THWACK), poof = P.palavra(G5Pecas.POOF), susto = P.rabisco(G5Pecas.SUSTO);

    G5Rifle(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        rumo = yaw;
        G5Pecas.Pele pele = G5Cena.pele(dono);
        braco = P.new Braco(pele, true, true);
        mao = P.mao(pele, true);
        double[] s = {.19, .55, .73, .31};
        for (int i = 0; i < 4; i++) {
            onS[i] = P.new Onda(s[i], new float[] {1.25f, 1.2f, 1}, new float[] {1, .66f, .24f});
            puf[i] = P.new Nuvem(65 + i * 1.9, new float[] {.36f, .34f, .36f}, new float[] {.16f, .15f, .18f});
        }
        ossos = esqueleto();
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave alto(double q) {
        return K(q).fr(-4, 0, -1).fl(4, 0, 1);
    }

    private static Chave puxa(double q) {
        return K(q).fr(-4.4, 0, -4).fl(4.4, 0, 4).cy(-52).lean(10).L(.1, .1, 1);
    }

    private static Chave soco(double q) {
        return K(q).fr(-4, 0, -6).fl(4, 0, 6).R(0, -.1, 1).L(.7, .1, -.8);
    }

    private static Chave cano(double q) {
        return K(q).fr(-3.4, 0, -2).fl(3.4, 0, 1.6).cy(10).R(.35, .45, .8).L(.7, -.6, .1);
    }

    private static List<Chave> pose() {
        List<Chave> k = new ArrayList<>(List.of(parado(0), alto(5).hip(0, 11.6, 0).lean(-8).R(-.25, 1, .1).L(.7, -.5, .3).hp(34).ease(OUT)));
        for (double q : new double[] {CAIU, CAI2, CAI3}) {
            // each bolt pushes him into the ground
            k.add(alto(tq(q) - .6).hip(0, 11.8, 0).lean(-8).R(-.2, 1, .1).L(.7, -.5, .3).hp(36).ease(INOUT));
            k.add(alto(tq(q) + 1.4).hip(0, 8.9, 0).lean(5).R(-.25, .95, .1).L(.8, -.2, .4).hp(24).ease(IN));
        }
        k.add(puxa(tq(TORCE) + 6).hip(0, 9.2, -1.6).R(-.5, .15, -1).hp(4).ease(INOUT));
        k.add(puxa(tq(SOLTA) - 1.2).hip(0, 8.2, -3).cy(-64).R(-.4, .1, -1).hp(2).ease(INOUT));
        k.add(puxa(tq(SOLTA)).hip(0, 8.2, -2.8).cy(-64).R(-.4, .1, -1).hp(2).ease(LINEAR));
        k.add(soco(tq(BATE) - .6).hip(0, 9.6, 3).cy(46).lean(22).hp(-4).ease(IN));
        k.add(soco(tq(FURA)).hip(0, 9, 3.6).cy(54).lean(28).hp(-6).ease(LINEAR));
        k.add(soco(tq(FURA) + 1.6).hip(0, 9.8, 1.4).cy(44).lean(12).L(.8, .3, -.6).hp(4).ease(OUT));
        k.add(soco(tq(LARGA)).hip(0, 9.6, 2.2).cy(48).lean(18).hp(0).ease(INOUT));
        // blows the smoke off the barrel
        k.add(cano(tq(LARGA) + 6).hip(0, 11.6, 0).lean(-4).hp(0).ease(INOUT));
        k.add(cano(tq(TOMBA)).hip(0, 11.4, 0).lean(2).hp(-6).ease(INOUT));
        k.add(parado(tq(FIM)));
        return G5Boneco.fill(k);
    }

    private static Chave choque(double q) {
        return K(q).hip(0, 12, 0).fr(-5.4, 2, 1).fl(5.4, 2, 1).lean(-6).R(-1, .5, .2).L(1, .5, .2).hp(10);
    }

    private static Chave duro(double q) {
        return K(q).hip(0, 12, 0).fr(-3, 0, 0).fl(3, 0, .4).lean(0).R(-.9, .2, .1).L(.9, .2, .1).hp(0);
    }

    // the target from the hit on: spread by the shock, then stiff as a board
    private static List<Chave> dele() {
        return G5Boneco.fill(parado(0), choque(tq(BATE) - .1), choque(tq(LARGA) - 6), duro(tq(LARGA) - 3).ease(OUT), duro(9999));
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.LUGAR || qual == LuffyG5.BATE) {
            V3 d = dir.clone().giraY(yaw);
            alvoW = fora(p);
            rumo = Math.atan2(d.x, d.z);
            travou = true;
            if (qual == LuffyG5.BATE) {
                pego = (int) n;
            }
        } else if (qual == LuffyG5.SOLTA) {
            fimW = fora(p);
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

    // burnt: how much of its colours is left
    @Override
    float queimado(int id) {
        return id == pego && inimQuanto > 0 ? t < SOLTO ? t < BATE + .1 ? 1 : .5f : .17f : 1;
    }

    @Override
    boolean persegue(int id) {
        return id == alvo || id == pego;
    }

    @Override
    double fim() {
        return FIM;
    }

    @Override
    double fimCeu() {
        return FIM;
    }

    @Override
    double livre() {
        return LARGA + .45;
    }

    @Override
    boolean nuvemPorCima() {
        return false;
    }

    @Override
    Vec3 centro() {
        return ancora.add(0, 10, 0);
    }

    // he turns with his look until the third bolt, then to where the server says
    @Override
    void arruma(double t) {
        double dt = visto < 0 ? 0 : cl(t - visto, 0, .2);
        visto = t;
        Entity e = entidade(dono);
        if (!travou && t < TRAVA && e != null) {
            rumo = -Math.toRadians(e.getViewYRot(G5Cena.parcial));
        }
        yaw += Math.IEEEremainder(rumo - yaw, Math.PI * 2) * (1 - Math.exp(-dt * (travou ? 26 : 9)));
    }

    // ---------- the frame ----------

    // a cartoon bolt of his: gold round white
    private void raio(V3 de, V3 ate, double w, Sorte r, double br) {
        fi.raioC(de, ate, w, br, RAIO, RAIO_F, r);
    }

    private static double ni(double w) {
        return w > 0 ? elas(w / .3, 1.4) : 0;
    }

    private void lugares(double t) {
        if (alvoW != null) {
            a = dentro(alvoW);
        } else {
            V3 p = temAlvo() ? alvoPes() : null;
            boolean serve = p != null && p.z > Rifle.PERTO && p.z < Rifle.LONGE && Math.abs(p.x) < 3;
            a = serve ? p : v(0, 0, PADRAO);
        }
        z = fimW != null ? dentro(fimW) : v(0, a.y, a.z + LINHA);
    }

    @Override
    void quadro(double t) {
        fi.zera();
        lugares(t);
        double w = t - BATE, g = t - FURA, k = t - CHEGA;
        luffy.pose(POSE, tq(t));
        luffy.poe(0, 0, 0, 0);
        double am = 1;
        for (double q : new double[] {CAIU, CAI2, CAI3}) {
            am += t > q ? -.09 * Math.sin((t - q) * 24) * Math.exp(-(t - q) * 7) : 0;
        }
        am += w > 0 ? .05 * Math.sin(w * 24) * Math.exp(-w * 6) : 0;
        am += g > 0 ? -.07 * Math.sin(g * 22) * Math.exp(-g * 5) : 0;
        cresce(GIGA, am);
        int qd = (int) Math.floor(t * 20);
        Sorte r = new Sorte(qd * 733 + 11);
        double pis = 1 - (t * 20 % 1) * .35;
        cala = su((t - CALA) / .08) * (1 - su((t - SOLTA + .03) / .03));
        en = (ni(t - CAIU) + ni(t - CAI2) + ni(t - CAI3)) / 3;
        punho = luffy.naMao(luffy.armR, 0, -11, 0);
        if (t > CAIU && t < LARGA + .28) {
            braco(t, w, g, r, pis);
        }
        raiosNaMao(t, qd, pis);
        raiosNoCeu(t, pis);
        if (w > 0 && g < 0) {
            for (int i = 0; i < 12; i++) {
                double q = r.d() * 6.283, l = 4 + r.d() * 9;
                V3 c = a.clone().add(0, 1.6, 0);
                raio(c, c.clone().add(Math.cos(q) * l, Math.max(-1, Math.sin(q) * l * .7), (r.d() - .2) * l), .14, r, pis);
            }
        }
        bala(t, g, r, pis);
        caem(t, qd, pis);
        explode(t, k, r, pis);
        dele(t, w, g, qd);
        V3 frente = v(0, 0, 1);
        cla.poe(a.clone().add(0, 1.7, -.6), g > 0 ? 3.4 : 2, (g > 0 ? g : w) / .2);
        double so = t - SOLTA + .04;
        onC.poe(v(0, 5, 10), v(0, -.2, 1), 2 + 5.6 * eo(so / .3), 1.6, so / .34);
        onB.poe(a.clone().add(0, 1.7, .5), v(0, .1, 1), 2 + 9 * eo(w / .4), 2, w / .44);
        fuma(nuL, a.clone().add(0, .1, 0), g, 5.4, .3, .5);
        thwack.pula(t - CAI3, .5, v(6.5, 14, 2), 4.6, -.1);
        wham.pula(w - .02, .4, a.clone().add(-7, 7.5, -2), 5, .1);
        kaboom.pula(k - .05, 1.15, z.clone().add(-34, 40, -24), 32, .08);
        susto.pula(t - TORCE, .5, (temAlvo() ? alvoPes() : a.clone()).add(0, alvoAlto() + 1, 0), 1.1);
        // the Conqueror's haki out of the two blows
        if (k < 0) {
            rei(fi, a.clone().add(0, 1.8, 0), w, 2.4, 1.6, 14, frente, a.y, 8100);
        } else {
            rei(fi, z.clone().add(0, 2, 0), k, 9, 12, 16, v(0, 0, 0), z.y, 8200);
        }
        fi.manda();
        treme(CAIU, v(0, 0, 0), .26);
        treme(CAI2, v(0, 0, 0), .32);
        treme(CAI3, v(0, 0, 0), .42);
        treme(BATE, a, .6);
        treme(FURA, a.clone().add(0, 0, 4), .85);
        treme(CHEGA, a.clone().add(0, 0, 24), 1.25);
    }

    // With each bolt the arm is wrung once more and the fist swells; in the silence the spring tightens.
    private void braco(double t, double w, double g, Sorte r, double pis) {
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0), br = luffy.praOnde(luffy.armR, 0, -1, 0);
        double so = t < SOLTA ? 0 : t < BATE ? Math.pow((t - SOLTA) / (BATE - SOLTA), .8) : 1 - su((t - LARGA) / .26);
        double fs = mx(1.5, 3.3, en) * (1 - .12 * cala) * (1 + .45 * so) * (t > LARGA ? mx(1, .5, su((t - LARGA) / .26)) : 1);
        V3 hp = om.clone().mais(br, mx(3.2, 4.4, en) - .7 * cala).lerp(v(a.x, a.y + 2, a.z - fs * .5 + .3), so);
        if (g > 0 && t < LARGA) {
            hp.z -= 1.6 * Math.exp(-g * 5) * Math.sin(Math.min(1, g * 9) * 3.14);
        }
        double tor = -34 * en * (t < SOLTA ? 1 : t < BATE ? 1 - .3 * so : Math.max(0, .7 - w * 1.2));
        V3 d = t < SOLTA ? br : hp.clone().sub(om).norm();
        if (w > 0 && g < 0) {
            hp.add(Math.sin(t * 190) * .09, Math.cos(t * 160) * .09, 0);
        }
        double preto = cl(en), fino = fs, hk = mx(2, .55, preto) > 1 ? 2 : .55;
        estica(luffy.armR, braco, mao, List.of(om.clone().lerp(hp, .5)), hp, d, new Estica(fs, v(0, 1, 0), 1, preto, 1, hk,
                u -> mx(GIGA, mx(GIGA, fino * 2.4, u), preto) * (1 - .18 * preto * Math.abs(Math.sin(u * tor * .9))), tor, t < SOLTA ? tor * .5 : -t * 46));
        double forca = t < LARGA ? 1 : 1 - su((t - LARGA) / .2), aperta = mx(1.35, 1.14, cala);
        mola(om, hp, new Mola(mx(1, 6, en) + 2 * cala + 5 * so, t * 22, u -> mx(.75, fino * .52, u) * aperta, .4 * (1 - cala), .13 + .05 * en, pis * forca * (g > .1 ? .6 : 1), 80, 2, u -> 1, u -> 1), r);
        if (cala < .3 && t < LARGA) {
            for (int i = 0; i < 6 + 5 * en; i++) {
                double q = r.d() * 6.283, l = fs * (.9 + r.d() * 1.5);
                raio(hp, hp.clone().add(Math.cos(q) * l, Math.sin(q) * l, (r.d() - .5) * l), .08, r, pis);
            }
        }
        punho = hp;
    }

    // A spring of lightning round a line: turns, how far it has turned, how wide, how shaky, how thick, how bright, in how many
    // bits, how many threads, and how bright and thick along it. The same one on the arm, on the bullet and at the end.
    private record Mola(double voltas, double gira, DoubleUnaryOperator r, double treme, double w, double br, int n, int fios, DoubleUnaryOperator vivo, DoubleUnaryOperator grossa) {
    }

    private void mola(V3 de, V3 ate, Mola o, Sorte s) {
        V3 ax = ate.clone().sub(de);
        double l = ax.len();
        ax.norm();
        V3 x = ax.clone().cross(Math.abs(ax.y) > .9 ? v(1, 0, 0) : v(.2, 1, .1)).norm(), y = ax.clone().cross(x);
        for (int f = 0; f < o.fios; f++) {
            V3 a0 = null;
            double g0 = 0, b0 = 0;
            for (int i = 0; i <= o.n; i++) {
                double u = i / (double) o.n, q = u * o.voltas * 6.283 + f * 6.283 / o.fios - o.gira, raio = o.r.applyAsDouble(u) + (s.d() - .5) * o.treme;
                V3 b = de.clone().mais(ax, l * u).mais(x, Math.cos(q) * raio).mais(y, Math.sin(q) * raio);
                double g = o.w * o.grossa.applyAsDouble(u), k = o.br * o.vivo.applyAsDouble(u);
                if (a0 != null && (k > .02 || b0 > .02)) {
                    fi.trecho(a0, b, g0 * 2.3, g * 2.3, b0 * .4, k * .4, RAIO_F, true);
                    fi.trecho(a0, b, g0, g, b0, k, new float[] {1.3f, 1.22f, .85f}, true);
                }
                a0 = b;
                g0 = g;
                b0 = k;
            }
        }
    }

    // the three bolts that fall on his hand, each thicker than the last, with branches
    private void raiosNaMao(double t, int qd, double pis) {
        double[][] l = {{CAIU, -10, 18, .5}, {CAI2, 12, 10, .7}, {CAI3, -3, 22, 1.05}};
        for (int i = 0; i < 3; i++) {
            double q = t - l[i][0];
            if (q > -.03 && q < .3) {
                Sorte s = new Sorte(qd * 91 + 3 + i);
                double f = l[i][3] * (1 - su((q - .12) / .18)) + .05;
                V3 topo = v(l[i][1], 72, l[i][2]);
                for (int j = 0; j < 2 + i; j++) {
                    raio(topo.clone().add(j * 3 - 3, 0, j * 2), punho, f * (j > 0 ? .22 : .55), s, pis);
                }
                for (int j = 0; j < 2 + i; j++) {
                    V3 m = topo.clone().lerp(punho, .25 + s.d() * .45);
                    raio(m, m.clone().add((s.d() - .5) * 34, -10 - s.d() * 12, (s.d() - .5) * 26), f * .3, s, pis * .8);
                }
            }
            onR[i].poe(v(0, .6, 0), v(0, 1, 0), 2 + (8 + 4 * i) * eo(q / .4), 1.4, q / .44);
        }
        double u = t > CAI3 ? CAI3 : t > CAI2 ? CAI2 : CAIU;
        claM.poe(luffy.naMao(luffy.armR, 0, -12, 0), (1.5 + (u == CAI3 ? .9 : u == CAI2 ? .4 : 0)) * (G5Cena.nosOlhos(dono) ? .3 : 1), (t - u) / .2);
    }

    // lightning running under the clouds, far away
    private void raiosNoCeu(double t, double pis) {
        if (!(t > INI + .25 && t < CALA || t > CHEGA + .1 && t < TOMBA)) {
            return;
        }
        Sorte s = new Sorte((int) Math.floor(t * 7) * 57 + 5);
        if (s.d() < .62) {
            V3 p = v(-80 + s.d() * 160, 62, 40 + s.d() * 110), h = p.clone().add((s.d() - .5) * 90, -4 - s.d() * 8, (s.d() - .5) * 50);
            fi.raioC(p, h, .28, pis * .9, LUZ, LUZ_F, s);
            if (s.d() < .45) {
                fi.raioC(p, v(p.x + (s.d() - .5) * 20, 14, p.z + 30), .34, pis * .8, LUZ, LUZ_F, s);
            }
        }
    }

    // a point of the line, u from the fist to the end of it, h over the ground
    private V3 naLinha(double u, double h) {
        return a.clone().lerp(z, u).add(0, h, 0);
    }

    // The bullet: comes out of their back like a drill, and its trail opens and fades from the start to the end.
    private void bala(double t, double g, Sorte r, double pis) {
        double u1 = cl(g / (CHEGA - FURA));
        if (g > 0 && g < .95) {
            V3 ra = naLinha(1 / LINHA, 2.2), rb = naLinha(Math.max(u1, 1.2 / LINHA), 2.2);
            double so = g / .95, l = rb.dist(ra), abre = .45 + .55 * eo(g / .5);
            DoubleUnaryOperator vivo = u -> 1 - su((so * 1.5 - u * .5 - .05) / .55);
            mola(ra, rb, new Mola(l / 11, t * 16, u -> 1.2 + Math.min(7.5, l * u * .12) * abre, .7, .30, pis, 150, 3, vivo, u -> .5 + .9 * vivo.applyAsDouble(u)), r);
            nucleo(ra, rb, 2.1 * Math.exp(-Math.max(0, g - .2) * 7), .05, 12, .5, .5, new float[] {1.2f, .74f, .22f});
        }
        for (int i = 0; i < 4; i++) {
            double d = 20 + i * 17, q = t - FURA - d / LINHA * (CHEGA - FURA);
            onS[i].poe(naLinha(d / LINHA, 3), v(0, 0, 1), 3 + (9 + i * 2.6) * eo(q / .5), 2.6, q / .55);
        }
    }

    // a thick beam: its colour and the white inside; from "de" to "de + cresce" times as thick
    private void nucleo(V3 p, V3 q, double w, double menos, int n, double de, double cresce, float[] cor) {
        if (w <= menos) {
            return;
        }
        for (int i = 0; i < n; i++) {
            V3 x = p.clone().lerp(q, i / (double) n), y = p.clone().lerp(q, (i + 1) / (double) n);
            double e = w * (de + cresce * i / n), f = w * (de + cresce * (i + 1) / n);
            fi.trecho(x, y, e, f, 1, 1, cor, true);
            fi.trecho(x, y, e * .45, f * .45, 1, 1, new float[] {1.4f, 1.35f, 1.1f}, true);
        }
    }

    // the sky answers: bolts fall out of the tear, one after the other, walking along the furrow
    private void caem(double t, int qd, double pis) {
        for (int i = 0; i < CAEM.length; i++) {
            double q = t - CAEM[i][0];
            if (q <= 0 || q >= .26) {
                continue;
            }
            Sorte s = new Sorte(qd * 71 + i * 13);
            double f = .75 * (1 - su((q - .08) / .18)) + .05, u = (CAEM[i][1] - 26) / LINHA;
            V3 pe = naLinha(u, -4).add(CAEM[i][2], 0, 0), topo = v((i % 2 == 1 ? 1 : -1) * 20, 68, pe.z + 8);
            raio(topo, pe, f * .6, s, pis);
            raio(topo.clone().add(3, 0, 2), pe, f * .25, s, pis);
            for (int j = 0; j < 5; j++) {
                double an = s.d() * 6.283, l = 4 + s.d() * 7;
                raio(pe, pe.clone().add(Math.cos(an) * l, 1 + s.d() * 5, Math.sin(an) * l), .12, s, pis);
            }
        }
    }

    // the end of the line: the spring of his arm, giant, unwinds from the hole to the sky
    private void explode(double t, double k, Sorte r, double pis) {
        if (k > 0 && k < 1.6) {
            double ab = eo(k / .5, 2.6), so = su((k - .62) / .95);
            V3 pe = z.clone().add(0, -8, 0);
            mola(pe, pe.clone().add(0, 92 * eo(k / .34, 2), 0), new Mola(5.5 - 1.6 * ab, t * 13, u -> (5 + 31 * ab) * (.35 + .75 * u * u + .55 * Math.pow(1 - u, 3)), 2.4, 1.75 * (1 - .6 * so), pis, 170, 2,
                    u -> 1 - su((so * 1.6 - (1 - u) * .6) / .5), u -> 1.15 - .5 * u), r);
            for (int i = 0; i < 9; i++) {
                double q = r.d() * 6.283, l = (20 + r.d() * 24) * ab;
                if (r.d() > so) {
                    raio(z.clone().add(Math.cos(q) * 9, 0, Math.sin(q) * 9), z.clone().add(Math.cos(q) * l, 5 + r.d() * 26, Math.sin(q) * l), .42, r, pis);
                }
            }
            nucleo(pe, pe.clone().add(0, 94, 0), 9 * Math.exp(-k * 3.6), .7, 1, 1, -.3, new float[] {1.2f, .76f, .24f});
        }
        V3 cima = v(0, 1, 0);
        claF.poe(z.clone().add(0, 6, -8), 19, k / .3);
        onF[0].poe(z.clone().add(0, 24, 0), cima, 20 + 62 * eo(k / .7), 4, k / .85);
        onF[1].poe(z.clone().add(0, 21, 0), cima, 18 + 44 * eo((k - .12) / .9), 7, k > .12 ? (k - .12) / 1.05 : -1);
        onF[2].poe(z.clone().add(0, 50, 0), cima, 12 + 34 * eo((k - .06) / .6), 4, k > .06 ? (k - .06) / .75 : -1);
    }

    // ---------- the target ----------

    // One bone, hung from a part of the puppet. The body's own shape is drawn inside out behind them, black: an x-ray.
    private record Osso(Peca junta, Parte parte) {
    }

    private Peca bloco(Peca pai, String nome, double w, double h, double d, double x, double y, double z, float claro) {
        Peca p = P.liso(nome, () -> new Massa().caixa(w, h, d, .05, null).pronta(), claro, claro * .98, claro * .86);
        p.pos.set(x, y, z);
        p.pai = pai;
        return p;
    }

    private Osso[] esqueleto() {
        Parte[] partes = {inim.head, inim.body, inim.armR, inim.armL, inim.legR, inim.legL};
        Osso[] o = new Osso[6];
        for (int i = 0; i < 6; i++) {
            Peca g = P.grupo();
            o[i] = new Osso(g, partes[i]);
            double[] c = i == 0 ? new double[] {8, 8, 8, 4} : i == 1 ? new double[] {8, 12, 4, -6} : new double[] {4, 12, 4, -6};
            Peca corpo = P.new Peca("g5_liso", P.forma("rx_corpo" + Math.min(i, 2), () -> new Massa().caixa(c[0] + .5, c[1] + .5, c[2] + .5, .05, null).pronta()), UltGl.CONTORNO, 0, false);
            corpo.u.set("uC", .02f, .02f, .04f).set("uBr2", 0);
            corpo.pos.set(0, c[3], 0);
            corpo.pai = g;
            corpo.visible = true;
            if (i == 0) {
                bloco(g, "rx_cranio", 6.4, 5, 6, 0, 4.9, 0, 1.25f);
                bloco(g, "rx_queixo", 4.4, 1.8, 5, 0, 1.5, .4, 1.25f);
                bloco(g, "rx_olho", 1.7, 1.9, .3, 1.6, 4.4, 3.2, .02f);
                bloco(g, "rx_olho", 1.7, 1.9, .3, -1.6, 4.4, 3.2, .02f);
                bloco(g, "rx_nariz", .8, .9, .3, 0, 2.9, 3.2, .02f);
            } else if (i == 1) {
                bloco(g, "rx_espinha", 1.2, 11, 1.2, 0, -6, 0, 1.25f);
                for (int j = 0; j < 4; j++) {
                    bloco(g, "rx_costela" + j, 6.8 - j * .7, .9, 2, 0, -1.6 - j * 2, .4, 1.25f);
                }
                bloco(g, "rx_bacia", 5, 1.4, 2, 0, -11, 0, 1.25f);
            } else {
                bloco(g, "rx_osso1", 1.1, 4.4, 1.1, 0, -2.6, 0, 1.25f);
                bloco(g, "rx_junta1", 1.7, 1.2, 1.7, 0, -5.2, 0, 1.25f);
                bloco(g, "rx_osso2", 1.1, 4.2, 1.1, 0, -8, 0, 1.25f);
                bloco(g, "rx_junta2", 2, 1.3, 2, 0, -10.6, 0, 1.25f);
            }
        }
        return o;
    }

    // shows its bones, turns black, and falls over stiff
    private void dele(double t, double w, double g, int qd) {
        Entity e = entidade(pego);
        if (e == null || w < 0) {
            return;
        }
        V3 p = dentro(e.getPosition(G5Cena.parcial));
        if (t > SOLTO && p.dist(a) > .7) {
            // the game has taken them somewhere else
            return;
        }
        boolean ch = t < SOLTO, xis = ch && (g < 0 ? qd % 2 == 0 : qd % 4 == 0);
        double k = e.getBbHeight() / 1.8, tombo = t - TOMBA;
        if (tombo > .75) {
            return;
        }
        inim.pose(PR, tq(t));
        inim.poe(p.x + (ch ? Math.sin(t * 170) * .06 : 0), p.y + (ch ? .5 : mx(.5, 0, su((t - SOLTO) / .12))), p.z, Math.PI);
        if (tombo > 0) {
            double q = Math.min(1.5, 1.5 * Math.pow(tombo / .3, 2)) - (tombo > .3 ? .12 * Math.abs(Math.sin((tombo - .3) * 14)) * Math.exp(-(tombo - .3) * 7) : 0);
            inim.q.rotateX(-q);
            inim.pos.y += .14 * su(q / 1.5);
        }
        inimQuanto = xis && G5Cena.gente(e) ? SUMIU : 2;
        if (inimQuanto == SUMIU) {
            for (Osso o : ossos) {
                o.junta.visible = true;
                o.junta.pos.copy(inim.naMao(o.parte, 0, 0, 0));
                o.junta.q.set(inim.q).mul(o.parte.q);
                o.junta.scale.set(G5Boneco.S * k, G5Boneco.S * k, G5Boneco.S * k);
            }
        }
        V3 cab = inim.naMao(inim.head, 0, 9, 0);
        for (int i = 0; i < 4; i++) {
            double q = t - (SOLTO + .2 + i * .32);
            fuma(puf[i], cab.clone().add(.25 * Math.sin(i * 2.4 + q * 2), .2 + q * 1.3, 0), q, .34 + .07 * i, 1.1, .8);
        }
        poof.pula(t - FUMA, .5, cab.clone().add(1.5, .5, 0), 1.2, -.1);
    }

    // ---------- the sky ----------

    private static double pisca(double w) {
        return w < 0 ? 0 : w < .05 ? 1 : w < .09 ? .3 : w < .2 ? .85 : .85 * Math.exp(-(w - .2) * 8);
    }

    @Override
    void ceu(AtoGigante o) {
        double w = t - BATE, g = t - FURA, k = t - CHEGA, dz = a.z - 26;
        double fe = su((t - INI + .1) / .75) * (1 - su((t - FUMA - .1) / 1.5)) * o.cc, ab = g > 0 ? eo((g - .04) / .8, 2.2) : 0;
        float[] ch = {(float) fe, (float) (19 * ab), (float) (g > 0 ? 20 + 240 * cl(g / .42) : 0), (float) (k > 0 ? 34 * eo(k / .7, 2.4) : 0)};
        o.v.set("uCh", ch);
        double[][] l = new double[TROV.length][];
        for (int i = 0; i < l.length; i++) {
            l[i] = new double[] {pisca(t - TROV[i][0]) * TROV[i][3] * (1 - cala), TROV[i][1], TROV[i][2]};
        }
        Arrays.sort(l, (p, q) -> Double.compare(q[0], p[0]));
        Vector3f pe = o.rel(ancora);
        float[] rl = new float[16];
        for (int i = 0; i < 4; i++) {
            Vector3f q = o.la(v(l[i][1], 74, l[i][2] + dz)).sub(pe);
            rl[i * 4] = q.x;
            rl[i * 4 + 1] = q.y;
            rl[i * 4 + 2] = q.z;
            rl[i * 4 + 3] = (float) l[i][0];
        }
        o.vol2 = "vol_gigante3";
        o.vol2Liga = fe > .02;
        o.passos2 = 64;
        o.v2.set("uCh", ch).set("uRl", rl).set("uNuvem0", pe.x, pe.y, pe.z).set("uRumo", (float) Math.sin(yaw), (float) Math.cos(yaw), (float) dz);
        o.bloom = .34f;
        double lamp = Math.min(1, l[0][0] / 3), esc = su((t - INI) / .55);
        o.v.set("uDark", (float) cl(.93 * esc * (1 - .42 * su((g - .5) / .7)) * (1 - su((t - FUMA - .1) / 1.4)) * (1 - .30 * lamp) + .05 * cala));
        o.v.set("uAmb", .36f, .35f, .54f).set("uFogE", .17f, .165f, .255f).set("uCorL", 1, .82f, .40f).set("uCorL2", 1, .74f, .30f).set("uNoite", .30f, .30f, .44f);
        double on = t > CAIU && t < LARGA + .28 ? .6 + .3 * en + .25 * new Sorte((int) (t * 20) * 31 + 7).d() : 0;
        luz.copy(g > 0 && g < .3 ? naLinha(cl(g / (CHEGA - FURA)), 4) : w > 0 ? a.clone().add(0, 3, 0) : punho);
        o.poe("uBola", luz);
        luzF = (float) (on * (1 - .72 * cala) * (g > 0 ? 1.5 * Math.exp(-g * 2.2) + .2 : 1) * (t > LARGA ? 1 - su((t - LARGA) / .26) : 1));
        luzAlc = (float) (g > 0 && g < .4 ? 30 : 18 + 8 * en);
        luzCor = COR;
        o.v.set("uLuz", luzF).set("uAlc", luzAlc);
        o.poe("uBola2", z.clone().add(0, 14, -6));
        o.v.set("uAlc2", 46).set("uLuz2", (float) (k > 0 ? 2.1 * Math.exp(-k * 1.9) : 0));
        o.v.set("uVento", (float) ((on > 0 ? .5 + .8 * en : 0) * (1 - cala) + (g > 0 ? 3.4 * Math.exp(-g * 2) : 0)));
        if (g > 0) {
            // the furrow still burning behind the bullet
            V3 d = z.clone().sub(a).norm().giraY(yaw);
            o.poe("uDe", a.clone().add(0, .5, 0));
            o.v.set("uEixo", (float) d.x, (float) d.y, (float) d.z).set("uR", 11).set("uQ1", 1, .36f, .06f).set("uQ2", 1.25f, 1, .5f);
            o.v.set("uFrente", (float) (k < 0 ? 1.5 + 86 * g / (CHEGA - FURA) : k < 3 ? 87.5 + k * 60 : 999));
        }
    }

    private static final float[] COR = {1, .82f, .40f};

    @Override
    Ola ola(double t) {
        V3 o = v(0, 0, 0);
        return nova(t, Ola.passo(CAIU, o, .4, 2.6), Ola.passo(CAI2, o, .55, 2.6), Ola.passo(CAI3, o, .8, 3), Ola.passo(BATE, a, 1, 3), new Ola(FURA, a, 2.4, 5, 4, 52, 2.2, 0, 80, 1.2, .16, 0, 74));
    }

    // ---------- the camera ----------

    // steps back and looks up while the bolts fall, comes close in the silence, and goes up with the ruin
    @Override
    void camera(Lente c, double t) {
        double s = su((t - INI - .1) / .55) * (1 - su((t - CALA + .12) / .3)), q = su((t - CALA) / .2) * (1 - su((t - SOLTA) / .1)), b = t > BATE ? Math.exp(-(t - BATE) * 5) * su((t - BATE) / .05) : 0;
        double f = su((t - FURA) / .5) * (1 - su((t - LARGA - .1) / .8)), k = t > FURA ? Math.exp(-(t - FURA) * 4) * su((t - FURA) / .05) : 0;
        lente(c, 13.5 + 7 * s + 2.5 * q - 1.5 * b + 15 * f, 5.4 + 2.4 * s + 2.2 * q + .6 * f, 2.4 + 8.5 * f + 1.2 * q, 72 + 7 * s - 10 * q + 8 * b + 10 * k + 9 * f);
        c.sobe = (float) (13 * s + 8 * f);
        c.orb = .1f;
    }
}
