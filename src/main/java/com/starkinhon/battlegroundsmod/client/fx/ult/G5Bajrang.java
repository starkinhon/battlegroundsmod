// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.BATE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.CAI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.DESCE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.ENCHE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.FIM;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.FS;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.FUNDO;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.INI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.MURCHA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.PADRAO;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.PEQ;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.SOBE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang.VOLTA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.GIGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Massa;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Bajrang;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Giant's Shift+V: Gomu Gomu no Bajrang Gun (golpes/bajrang_gun.js), the size of Onigashima. He jumps, runs in the air
// up there while the fist fills until it covers the sky, and comes down hitting with it. Then the air is over: he shrinks,
// falls, and the Gear 5 ends. In the bottom of the print only a little white flag shows.
final class G5Bajrang extends G5Ceu {
    private static final double NUV = 92;
    private static final List<Chave> POSE = pose(), PR = dele();
    private static final double[] PASSOS = {SOBE + .02, ENCHE, ENCHE + .34, ENCHE + .68, ENCHE + 1.02, ENCHE + 1.36};

    private final double k;
    private Vec3 alvoW;
    private double fundo = FUNDO, rumo, visto = -1, desceu, subiu, leito = Double.NaN;
    private int pego = -1;
    // this frame's
    private V3 a = v(0, 0, PADRAO);

    private final Braco braco;
    private final Peca mao;
    private final Fitas fi = P.new Fitas();
    private static final float[] TERRA1 = {1.15f, 1.1f, 1}, TERRA2 = {.8f, .66f, .45f}, NUV1 = {1.05f, 1.05f, 1.08f}, NUV2 = {.80f, .84f, .96f};
    private final Onda onB = P.new Onda(.37), on2 = P.new Onda(.83, TERRA1, TERRA2), on3 = P.new Onda(.11, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}), onS = P.new Onda(.47, TERRA1, TERRA2);
    private final Onda[] nuA = {P.new Onda(.29, NUV1, NUV2), P.new Onda(.63, NUV1, NUV2)};
    private final Clarao cla = P.new Clarao(241);
    private final Nuvem nuP = P.new Nuvem(73.1, TERRA, TERRA_E), nuQ = P.new Nuvem(74.9);
    private final Nuvem[] pas = new Nuvem[6], puf = new Nuvem[6];
    private final Carta kaboom = P.palavra(G5Pecas.KABOOM), poof = P.palavra(G5Pecas.POOF), wham = P.palavra(G5Pecas.WHAM), susto = P.rabisco(G5Pecas.SUSTO);
    private final Bandeira bandeira = new Bandeira();

    G5Bajrang(int dono, int alvo, Vec3 pes, Vec3 dir, double k, double now) {
        super(dono, alvo, pes, dir, INI, now);
        this.k = k;
        rumo = yaw;
        G5Pecas.Pele pele = G5Cena.pele(dono);
        braco = P.new Braco(pele, true, true);
        mao = P.mao(pele, true);
        for (int i = 0; i < 6; i++) {
            pas[i] = P.new Nuvem(91 + i * 1.7);
            puf[i] = P.new Nuvem(76 + i * 1.3);
        }
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static List<Chave> pose() {
        List<Chave> l = new ArrayList<>(List.of(parado(0),
                K(5).hip(0, 6.8, 0).fr(-4.6, 0, -2).fl(4.6, 0, 2).lean(34).R(-.6, -.6, -.7).L(.6, -.6, -.7).hp(30).ease(OUT),
                K(tq(SOBE) - .4).hip(0, 6.4, 0).fr(-4.6, 0, -2).fl(4.6, 0, 2).lean(36).R(-.6, -.6, -.75).L(.6, -.6, -.75).hp(34).ease(LINEAR),
                K(tq(SOBE) + 2).hip(0, 12, 0).fr(-2.6, .4, -2).fl(2.6, .4, -3).lean(0).R(-.2, 1, .1).L(.3, -.9, 0).hp(30).ease(OUT)));
        for (int i = 0; i < 9; i++) {
            // runs in the air
            boolean m = i % 2 == 1;
            l.add(K(tq(ENCHE) + i * 3.4).hip(0, 12, 0).fr(-3, m ? 6 : 1.5, m ? 5 : -5).fl(3, m ? 1.5 : 6, m ? -5 : 5).lean(-14).R(-.25, 1, .1).L(.8, .3, .4).hp(26).ease(INOUT));
        }
        l.add(K(tq(DESCE) + 5).hip(0, 12, 0).fr(-4, 5, -5).fl(4, 6, -4).lean(-34).R(-.2, 1, -.5).L(.6, .2, .9).hp(20).ease(INOUT));
        l.add(K(tq(BATE)).hip(0, 12, 0).fr(-3.4, 6, -8).fl(3.4, 3, -9).cy(20).lean(62).R(-.1, -.7, .8).L(.8, .5, -.8).hp(-18).ease(IN));
        l.add(K(tq(MURCHA)).hip(0, 12, 0).fr(-3.4, 6, -8).fl(3.4, 3, -9).cy(22).lean(60).R(-.1, -.7, .8).L(.8, .5, -.8).hp(-18).ease(LINEAR));
        l.add(K(tq(VOLTA)).hip(0, 12, 0).fr(-3.4, 2, -1).fl(3.4, 3, 1).cy(0).lean(8).R(-.6, .5, .5).L(.6, .5, .3).hp(-20).ease(INOUT));
        l.add(K(tq(PEQ) + 3).hip(0, 12, 0).fr(-3.4, 4, 4).fl(3.4, 5, 3).lean(-30).R(-.6, .9, .3).L(.6, .9, .3).hp(10).ease(INOUT));
        l.add(K(tq(CAI)).hip(0, 6, -1).fr(-3.4, 0, 6).fl(3.4, 0, 6).lean(-44).R(-.8, .4, .3).L(.8, .4, .3).hp(10).ease(IN));
        l.add(new Tomba(tq(CAI) + 3).hip(0, 2.4, 0).fr(-3.4, 0, 11).fl(3.4, 0, 11).lean(-86).ra(84, 6).la(-84, 6).hp(0).ease(OUT));
        l.add(new Tomba(tq(FIM)).hip(0, 2.4, 0).fr(-3.4, 0, 11).fl(3.4, 0, 11).lean(-88).ra(84, 6).la(-84, 6).hp(0).ease(INOUT));
        return G5Boneco.fill(l);
    }

    private static Chave buraco(double q) {
        return K(q).hip(0, 11.6, 0).fr(-3, 0, 0).fl(3, 0, .4).lean(4).L(.4, .3, .6);
    }

    // from the bottom of the hole: waves a white flag
    private static List<Chave> dele() {
        List<Chave> l = new ArrayList<>(List.of(parado(0), K(tq(BATE)).hip(0, 6, 0).fr(-4.4, 0, 0).fl(4.4, 0, 1).lean(8).R(-.25, 1, .1).L(.25, 1, .1).hp(40), buraco(tq(VOLTA)).R(-.2, 1, 0)));
        for (int i = 0; i < 8; i++) {
            l.add(buraco(tq(VOLTA) + 6 + i * 4).R(i % 2 == 1 ? -.5 : .3, 1, 0).ease(INOUT));
        }
        l.add(buraco(9999).R(-.2, 1, 0));
        return G5Boneco.fill(l);
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.LUGAR) {
            V3 d = dir.clone().giraY(yaw);
            alvoW = fora(p);
            fundo = n;
            rumo = Math.atan2(d.x, d.z);
        } else if (qual == LuffyG5.BATE) {
            pego = (int) n;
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
    boolean haki() {
        return t < MURCHA;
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
        return CAI + 1;
    }

    @Override
    V3 leva(double q) {
        return Bajrang.voo(INI + q / 20, k);
    }

    @Override
    Vec3 centro() {
        return fora(v(0, 20, PADRAO * .5));
    }

    // He turns to where the fist will fall once the server says it.
    @Override
    void arruma(double t) {
        double dt = visto < 0 ? 0 : cl(t - visto, 0, .2);
        visto = t;
        yaw += Math.IEEEremainder(rumo - yaw, Math.PI * 2) * (1 - Math.exp(-dt * 14));
        a = alvoW == null ? temAlvo() ? v(0, alvoPes().y, cl(alvoPes().z, Bajrang.PERTO, Bajrang.LONGE)) : v(0, 0, PADRAO) : dentro(alvoW);
    }

    // his own view goes down to where the fist falls, and comes back up when he does
    @Override
    void vista(LocalPlayer p, double t, float partial) {
        double x = su((t - SOBE - .1) / .7), y = su((t - PEQ) / .6);
        if (x > desceu) {
            G5Cena.inclina(p, (float) Math.toDegrees(Math.atan2(Bajrang.ALTO * k + 6, a.z + 8)), (float) ((x - desceu) / Math.max(.001, 1 - desceu)));
            desceu = x;
        }
        if (y > subiu) {
            G5Cena.inclina(p, 30, (float) ((y - subiu) / Math.max(.001, 1 - subiu)));
            subiu = y;
        }
    }

    // ---------- the frame ----------

    private static double depois(double t, double q, double morre) {
        return t > q ? Math.exp(-(t - q) * morre) : 0;
    }

    @Override
    void quadro(double t) {
        fi.zera();
        double w = t - BATE, so = t - SOBE, tam = t < VOLTA ? GIGA : mx(GIGA, 1, elas((t - VOLTA) / .5, 1.5));
        int qd = (int) Math.floor(t * 20);
        luffy.pose(POSE, tq(t));
        V3 ar = Bajrang.voo(t, k);
        if (t < CAI - .1) {
            leito = Double.NaN;
        } else if (Double.isNaN(leito)) {
            // he lies across the broken stones of his own hole, not inside it
            leito = 0;
            for (int i = -2; i <= 2; i++) {
                for (int j = -1; j <= 1; j++) {
                    leito = Math.max(leito, Math.min(2, chao(j * .3, 0, i * .45)));
                }
            }
        }
        luffy.poe(ar.x, ar.y + (t < CAI - .1 ? 0 : leito * su((t - CAI + .1) / .15)), ar.z, 0);
        cresce(tam, (so < 0 ? 1 - .2 * su((t - INI) / .3) : 1) + .1 * Math.sin(so * 24) * depois(t, SOBE, 6) + .4 * depois(t, SOBE, 7) - .3 * depois(t, CAI, 8) * Math.cos((t - CAI) * 26)
                - .08 * Math.sin(w * 20) * depois(t, BATE, 4));
        V3 hp = null;
        if (t > SOBE + .2 && t < VOLTA) {
            hp = punho(t, w, tam);
        }
        sobe(t, so, ar);
        double fs = mao.scale.x;
        if (hp != null && t > ENCHE + .3 && t < MURCHA) {
            // the Conqueror's haki round the fist
            Sorte r = new Sorte(qd * 517 + 3);
            double br = 1 - (t * 20 % 1) * .5;
            fi.piso = a.y - fundo;
            for (int i = 0; i < 9; i++) {
                if (r.d() < .25) {
                    continue;
                }
                double q = r.d() * 6.283, b = (r.d() - .5) * 2, raio = fs * .5;
                V3 x = hp.clone().add(Math.cos(q) * raio, b * raio * .8, Math.sin(q) * raio);
                double l = fs * (.25 + r.d() * .4);
                fi.raio(x, x.clone().add(Math.cos(q) * l, (r.d() - .7) * l, Math.sin(q) * l), fs * .017, br, i % 3 != 0 ? G5Pecas.VERM : G5Pecas.OURO, .35, .3, 0, r);
            }
            fi.piso = -1e9;
        }
        if (hp != null && t > DESCE + .1 && t < BATE) {
            Sorte r = new Sorte(17);
            double f = su((t - DESCE - .1) / .2);
            for (int i = 0; i < 30; i++) {
                double q = r.d() * 6.283, raio = FS * (.52 + r.d() * .2), y0 = hp.y - 14 + r.d() * 40, l = 18 + r.d() * 34, x = Math.cos(q) * raio, z = a.z + Math.sin(q) * raio;
                fi.risco(v(x, y0 + l, z), v(x, y0, z), .35 + r.d() * .4, .8 * f);
            }
        }
        dele(t, w);
        V3 cima = v(0, 1, 0);
        nuA[0].poe(a.clone().y(alto() - 16), cima, 30 + 50 * eo((t - ENCHE - .2) / 1.4), 4, (t - ENCHE - .2) / 1.7);
        nuA[1].poe(a.clone().add(0, 52, 0), cima, 44 + 40 * eo((t - DESCE - .35) / .7), 2.5, (t - DESCE - .35) / .9);
        cla.poe(a.clone().add(0, 2, -30), 9, w / .2);
        onB.poe(a.clone().add(0, 3, 0), cima, 38 + 60 * eo(w / .9), 2.5 + 4 * eo(w / .5), w);
        on2.poe(a.clone().add(0, 1.4, 0), cima, 36 + 80 * eo((w - .15) / 1.1), 4, w > .15 ? (w - .15) / 1.15 : -1);
        on3.poe(a.clone().add(0, 40, 0), cima, 46 + 46 * eo((w - .05) / .8), 2.5, w > .05 ? (w - .05) / .9 : -1);
        fuma(nuP, a.clone().add(0, -1, 0), w, 52, .22, 1.2);
        V3 fica = Bajrang.voo(VOLTA, k);
        fuma(nuQ, fica.clone().add(0, 3, 0), t - VOLTA, 5.5, .7, .5);
        for (int i = 0; i < 6; i++) {
            double u = i / 5.0;
            fuma(puf[i], v(mx(6, -3, u) + 4 * Math.sin(i * 2.3), mx(48, 60, u) * k, mx(a.z - 14, 8, u)), t - (MURCHA + .05 + i * .11), mx(9, 3, u), .8, .55);
        }
        kaboom.pula(w - .04, 1.3, a.clone().add(-24, 34, -28), 26, .1);
        wham.pula(w - .35, .9, a.clone().add(26, 22, -28), 16, -.1);
        poof.pula(t - VOLTA - .05, .5, fica.clone().add(4, 6, 0), 3, .1);
        susto.pula(t - ENCHE - .5, .7, (temAlvo() ? alvoPes() : a.clone()).add(0, alvoAlto() + 1, 0), 1.2);
        rei(fi, a.clone().add(0, 4, 0), w, 9, 30, 18, v(0, 0, 0), a.y - fundo, 9100);
        fi.manda();
        treme(SOBE, v(0, 0, 0), .2);
        treme(BATE, a.clone().add(0, 0, -12), 1.15);
    }

    private double alto() {
        return a.y + Math.max(FS * .8, (NUV + 24) * k);
    }

    // The fist: up with him, fills in four breaths until it covers the sky, comes down, and empties back to his hand.
    private V3 punho(double t, double w, double tam) {
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0);
        double en = t < ENCHE ? 0 : 1;
        if (t > ENCHE && t < DESCE) {
            double n = (t - ENCHE) / (DESCE - ENCHE) * 4;
            int i = Math.min(3, (int) n);
            en = Math.min(1, (i + elas(n - i, 1.2)) / 4);
        }
        double mu = su((t - MURCHA) / (VOLTA - MURCHA)), sob = eo((t - SOBE - .2) / (ENCHE - SOBE - .2), 2), des = t < DESCE ? 0 : Math.pow(cl((t - DESCE) / (BATE - DESCE)), 1.9);
        double hk = su((t - ENCHE) / .5) * (1 - su((t - MURCHA) / .4)), fs = mx(mx(1.4, 5, sob), FS, en) * (1 - .975 * mu);
        V3 hp = v(mx(om.x, a.x, en), mx(om.y + mx(2, 14, sob), alto(), en), mx(om.z, a.z, en)).lerp(v(a.x, a.y + FS * .5 - fundo + 1.5, a.z), des);
        if (w > 0 && mu <= 0) {
            double f = .3 * Math.exp(-w * 2);
            hp.add(Math.sin(t * 90) * f, 0, Math.cos(t * 77) * f);
        }
        hp.lerp(om.clone().add(-.4, -1.6, 3), mu);
        hp.y += 14 * Math.sin(mu * 3.14);
        double vi = su((t - ENCHE + .1) / .5), comp = w > 0 ? 1 - .2 * Math.exp(-w * 3) : 1 + .18 * des, yb = hp.y + fs * .75, z = fs;
        V3 d = v(0, mx(1, -1, vi) * (1 - mu) - .3 * mu, .02 + mu).norm();
        List<V3> meio = vi < .5 ? List.of(om.clone().lerp(hp, .5))
                : List.of(om.clone().add(-1.5, mx(mx(10, 5, des), -1, mu), 3), v(mx(-2, 0, des), mx(Math.max(om.y + 16, yb + 14), om.y - 3, mu), mx(mx(om.z, hp.z, .45), om.z + 2, mu)),
                        v(0, mx(yb + 26, om.y - 2, mu), hp.z - fs * .1));
        estica(luffy.armR, braco, mao, meio, hp, d, new Estica(fs, v(0, .01, 1), comp, hk, hk * (.4 + .5 * des), hk > .5 ? .62 : 2, u -> mx(tam, Math.max(tam, z * 2.9), Math.pow(u, 3)), 0, 0));
        return hp;
    }

    // the jump and the steps he takes on nothing
    private void sobe(double t, double so, V3 ar) {
        for (int i = 0; i < 6; i++) {
            V3 p = Bajrang.voo(PASSOS[i], k);
            fuma(pas[i], v(i % 2 == 1 ? 1.6 : -1.6, p.y + .3, p.z), t - PASSOS[i], i > 0 ? 2.6 : 7, i > 0 ? .5 : .3, .4);
        }
        onS.poe(v(0, .5, 0), v(0, 1, 0), 2 + 13 * eo(so / .45), 1.4, so / .5);
        if (t > SOBE && t < ENCHE) {
            for (int i = 0; i < 9; i++) {
                Sorte r = new Sorte(i * 37 + 3);
                double q = r.d() * 6.283, raio = 1.5 + r.d() * 4, x = Math.cos(q) * raio, z = ar.z + Math.sin(q) * raio;
                fi.risco(v(x, Math.max(.3, ar.y - 14 - r.d() * 22), z), v(x, ar.y - r.d() * 6, z), .25 + .2 * r.d(), 1 - su((t - ENCHE + .2) / .2));
            }
        }
    }

    // gone under the fist; in the bottom of the hole, only the little flag
    private void dele(double t, double w) {
        Entity e = entidade(pego);
        if (e == null || w < 0 || t > CAI) {
            return;
        }
        if (t < MURCHA) {
            inimQuanto = SUMIU;
            return;
        }
        V3 p = dentro(e.getPosition(G5Cena.parcial));
        inim.pose(PR, tq(t));
        inim.poe(p.x, p.y, p.z, Math.PI);
        inim.amassa(mx(.55, 1, su((t - CAI + .3) / .3)));
        inimQuanto = 2;
        if (t < CAI - .15) {
            bandeira.balanca(t);
        }
    }

    // A white cloth on a stick, in their right hand.
    private final class Bandeira {
        private static final int NX = 14, NY = 6;
        private final Peca mao = P.grupo(), pau = P.liso("bandeira_pau", () -> new Massa().caixa(.7, 13, .7, .1, null).pronta(), .52, .36, .22), pano;
        private final float[] p = new float[(NX + 1) * (NY + 1) * 6], n = new float[p.length];

        Bandeira() {
            int[] ix = new int[NX * NY * 12];
            int q = 0, lado = (NX + 1) * (NY + 1);
            for (int j = 0; j < NY; j++) {
                for (int i = 0; i < NX; i++) {
                    int o = j * (NX + 1) + i;
                    for (int e : new int[] {o, o + 1, o + NX + 1, o + 1, o + NX + 2, o + NX + 1}) {
                        ix[q++] = e;
                    }
                    for (int e : new int[] {o, o + NX + 1, o + 1, o + 1, o + NX + 1, o + NX + 2}) {
                        ix[q++] = lado + e;
                    }
                }
            }
            pano = P.new Peca("g5_liso", new Mesh(ix).data(0, 3, p).data(1, 3, n), UltGl.SOLIDA, 0, true);
            pano.u.set("uC", .97f, .97f, 1).set("uBr2", 0);
            pau.pai = pano.pai = mao;
            pau.pos.set(0, -12, 0);
        }

        void balanca(double t) {
            int meia = p.length / 2;
            for (int j = 0; j <= NY; j++) {
                for (int i = 0; i <= NX; i++) {
                    double u = i / (double) NX;
                    int o = (j * (NX + 1) + i) * 3;
                    double inclina = (Math.cos(u * 6 - t * 9) * 6 * u + Math.sin(u * 6 - t * 9)) * 1.1 / 9, l = Math.hypot(1, inclina);
                    for (int s = 0; s < 2; s++) {
                        int c = o + s * meia;
                        p[c] = (float) (.3 + u * 9);
                        p[c + 1] = (float) (-17.5 + j);
                        p[c + 2] = (float) (Math.sin(u * 6 - t * 9) * 1.1 * u);
                        n[c] = (float) (-inclina / l * (1 - 2 * s));
                        n[c + 1] = 0;
                        n[c + 2] = (float) (1 / l * (1 - 2 * s));
                    }
                }
            }
            pano.mesh.change(0, p.length);
            pano.mesh.change(1, n.length);
            mao.visible = true;
            mao.pos.copy(inim.naMao(inim.armR, 0, 0, 0));
            mao.q.set(inim.q).mul(inim.armR.q);
            mao.scale.set(G5Boneco.S, G5Boneco.S, G5Boneco.S);
        }
    }

    // ---------- the sky ----------

    @Override
    void ceu(AtoGigante o) {
        if (alvoW != null) {
            o.centra(alvoW);
        }
        double w = t - BATE, s = su((t - ENCHE) / (DESCE - ENCHE)) * (t < BATE ? 1 : 1 - su((t - MURCHA) / .5));
        Vector3f c = o.la(a);
        // the shadow that covers the whole village
        o.v.set("uSomb", c.x, c.y + 200, c.z, (float) mx(3, 37, s)).set("uSombD", 0, -1, 0).set("uSombF", (float) (.62 * su(s * 3)));
        o.v.set("uDark", (float) (.34 * su(t - ENCHE) * (1 - su((w - .5) / 1.1)))).set("uOndaC", 1, .7f, .5f).set("uCorL", 1, .62f, .24f);
        o.bloom = .32f;
        luz.copy(a.clone().add(0, 1, 0));
        luzF = (float) (w > 0 ? .6 * Math.exp(-w * 4) : 0);
        luzAlc = 60;
        o.poe("uBola", luz);
        o.v.set("uAlc", 60).set("uLuz", luzF);
        o.v.set("uVento", (float) (t > ENCHE && t < BATE ? mx(.5, 2, su((t - DESCE) / .8)) : w > 0 ? 3.4 * Math.exp(-w * 1.6) : 0));
    }

    @Override
    Ola ola(double t) {
        return nova(t, Ola.passo(SOBE, v(0, 0, 0), .7, 2.4), new Ola(BATE, a, 4.2, 6, 30, 42, 1.9, 0, 70, 1.2, .2, 26, 104));
    }

    // ---------- the camera ----------

    @Override
    void camera(Lente c, double t) {
        double p = su((t - PEQ) / .5), r = su((t - SOBE) / .5) * (1 - p), b = t > BATE ? Math.exp(-(t - BATE) * 2.2) * su((t - BATE) / .05) : 0, chao = su((t - CAI + .35) / .35);
        lente(c, mx(13.5 + 13 * r + 2 * b, 9, p * chao), mx(5.4 + 4.5 * r, 1.2, p), mx(2.4 + 2 * r, mx(2.4, .9, chao), p), 72 + 12 * r);
        c.sobe = (float) (12 * r * (1 - su((t - DESCE) / .5)));
        c.orb = .06f;
    }
}
