// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.CAI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.DESCE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.ESTICA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.FIM;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.GIRA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.INI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.JOGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.LARGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.PEGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.SALTA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda.SOLTA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.GIGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;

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
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Corda;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Giant's C: Gomu Gomu no Nawatobi (golpes/nawatobi.js). A slap from below sends them up, he jumps after them, grabs them
// up there and they become the rope: he jumps it floating, so fast the rope is a blur. At the end the rope goes up to the top
// and both come down with everything: they crack the ground.
final class G5Nawatobi extends G5Ceu {
    private static final double NUNCA = 1e5, MX = 4.9, MY = 5.6, MZ = 1.2, R0 = 5.35;

    private final Corda c;
    private int pego = -1;
    private boolean bateu, ok;
    private List<Chave> pose = pose(true);
    private static final List<Chave> PR = dele();

    private final Braco bR, bL;
    private final Peca mR, mL;
    // their arms and legs, made into rope
    private Braco[] corda;
    private boolean viu;
    private final Fitas fi = P.new Fitas();
    private final Onda[] ond = new Onda[Corda.N];
    private final Nuvem[] nuv = new Nuvem[Corda.N];
    private final Onda onS = P.new Onda(.57, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}), dst = P.new Onda(.91, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f});
    private final Clarao cla = P.new Clarao(221);
    private final Nuvem nuC = P.new Nuvem(51.7, TERRA, TERRA_E);
    private final Carta[] pals = {P.palavra(G5Pecas.BOING), P.palavra(G5Pecas.WHAP), P.palavra(G5Pecas.BOING2), P.palavra(G5Pecas.WHAM)},
            est = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};
    private final Carta thwack = P.palavra(G5Pecas.THWACK), kaboom = P.palavra(G5Pecas.KABOOM), susto = P.rabisco(G5Pecas.SUSTO);

    G5Nawatobi(int dono, int alvo, Vec3 pes, Vec3 dir, double k, double now) {
        super(dono, alvo, pes, dir, INI, now);
        c = new Corda(k, v(0, 0, 14));
        if (temAlvo()) {
            V3 a = alvoPes();
            double d = Math.hypot(a.x, a.z), z = cl(d, 9, 17);
            c.alvo.set(0, a.y, z);
        }
        G5Pecas.Pele pele = G5Cena.pele(dono);
        bR = P.new Braco(pele, true, true);
        bL = P.new Braco(pele, false, true);
        mR = P.mao(pele, true);
        mL = P.mao(pele, true);
        for (int i = 0; i < Corda.N; i++) {
            ond[i] = i % 2 == 0 ? P.new Onda(.17 + i * .21) : P.new Onda(.17 + i * .21, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f});
            nuv[i] = P.new Nuvem(41.3 + i * 2.3);
        }
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave seg(double q) {
        return K(q).R(-.95, -.12, .35).L(.95, -.12, .35);
    }

    private static List<Chave> pose(boolean ok) {
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(3).hip(0, 8.2, 0).fr(-3.8, 0, -3).fl(3.8, 0, 3).cy(-26).lean(30).R(-.3, -.75, .5).L(.7, .2, .2).hp(-6).ease(OUT),
                K(tq(JOGA) - 2).hip(0, 7.8, 0).fr(-3.8, 0, -3).fl(3.8, 0, 3).cy(-30).lean(32).R(-.2, -.6, .8).L(.7, .2, .2).hp(-4).ease(LINEAR),
                K(tq(JOGA) + 1.4).hip(0, 11.6, 1).fr(-3.8, 0, -3).fl(3.8, 0, 3).cy(14).lean(-10).R(-.15, .8, .7).L(.8, -.3, -.3).hp(26).ease(IN)));
        if (!ok) {
            // hit nothing: his own arm swings him round
            k.add(K(tq(JOGA) + 5).hip(0, 10.6, 0).fr(-3.6, 0, -2).fl(3.6, 0, 2).cy(30).lean(-6).tilt(8).R(-.3, .9, .2).L(.8, -.1, -.2).hp(16).ease(OUT));
            k.add(parado(tq(Corda.ERROU + .5)));
            return G5Boneco.fill(k);
        }
        k.add(K(tq(SALTA)).hip(0, 7.6, 0).fr(-3.6, 0, -1).fl(3.6, 0, 1).lean(14).R(-.4, -.3, .6).L(.4, -.3, .6).hp(30).ease(INOUT));
        k.add(K(tq(SALTA) + 3).hip(0, 12, 0).fr(-3, 1, -2).fl(3, 1, -3).lean(-4).R(-.3, .9, .3).L(.3, .9, .3).hp(34).ease(OUT));
        k.add(K(tq(PEGA) + 1).hip(0, 12, 0).fr(-3.4, 5, 3).fl(3.4, 1, -4).lean(-6).R(-.3, .9, .35).L(.3, .9, .35).hp(26).ease(LINEAR));
        k.add(seg(tq(ESTICA)).hip(0, 12, 0).fr(-3.6, 3, 1).fl(3.6, 3, 1).lean(-8).hp(6).ease(INOUT));
        k.add(seg(tq(GIRA)).hip(0, 12, 0).fr(-3.4, 3, 3).fl(3.4, 1, -3).lean(2).hp(0).ease(INOUT));
        for (int i = 0; i < Corda.N; i++) {
            double p = tq(Corda.passo(i));
            boolean m = i % 2 == 1;
            k.add(seg(p - 2.6).hip(0, 12, 0).fr(-3.2, 3, m ? -3 : 3).fl(3.2, 1, m ? 3 : -3).lean(6).hp(-4).ease(INOUT));
            k.add(seg(p).hip(0, 12, 0).fr(-3.4, 7, m ? 1 : 5).fl(3.4, 7, m ? 5 : 1).lean(-6).tilt(m ? 5 : -5).hp(10).ease(OUT));
            k.add(seg(p + 3).hip(0, 12, 0).fr(-3.2, 1.6, m ? 3 : -3).fl(3.2, 2.4, m ? -3 : 3).lean(4).hp(-2).ease(INOUT));
        }
        k.add(K(tq(SOLTA)).hip(0, 12, 0).fr(-3.8, 4, -4).fl(3.8, 5, -4).lean(-14).R(-.6, .8, 0).L(.6, .8, 0).hp(24).ease(INOUT));
        k.add(K(tq(DESCE)).hip(0, 12, -1).fr(-3.8, 6, -6).fl(3.8, 5, -7).lean(-26).R(-.4, 1, -.25).L(.4, 1, -.25).hp(26).ease(OUT));
        k.add(K(tq(CAI) + .6).hip(0, 7.4, 2).fr(-4.6, 0, -4).fl(4.6, 0, 4).lean(44).R(-.18, -.5, 1).L(.18, -.5, 1).hp(-14).ease(IN));
        k.add(K(tq(LARGA)).hip(0, 7.8, 2).fr(-4.6, 0, -4).fl(4.6, 0, 4).lean(42).R(-.18, -.5, 1).L(.18, -.5, 1).hp(-14).ease(LINEAR));
        for (int i = 0; i < 5; i++) {
            // once more?
            boolean m = i % 2 == 1;
            k.add(K(tq(CAI) + 15 + i * 3.6).hip(0, m ? 11.8 : 10.4, 0).fr(-3.2, 0, 0).fl(3.2, 0, .6).lean(m ? -12 : 2).R(-.7, m ? .9 : .2, .3).L(.7, m ? .9 : .2, .3).hp(m ? 16 : 0).ease(INOUT));
        }
        k.add(parado(tq(FIM)));
        return G5Boneco.fill(k);
    }

    private static Chave voa(double q) {
        return K(q).hip(0, 12, 0).fr(-4, 5, 5).fl(4, 2, 6).lean(-20).R(-1, .3, .2).L(1, .3, .2).hp(20);
    }

    private static Chave reto(double q) {
        return K(q).hip(0, 12, 0).fr(-2.2, 0, 0).fl(2.2, 0, 0).lean(0).R(-.3, 1, 0).L(.3, 1, 0).hp(0);
    }

    private static Chave xis(double q) {
        return K(q).hip(0, 12, 0).fr(-6.4, 1.4, 0).fl(6.4, 1.4, 0).lean(0).R(-1, .55, 0).L(1, .55, 0).hp(0);
    }

    private static List<Chave> dele() {
        return G5Boneco.fill(parado(0).fr(-2.8, 0, -1.4).fl(2.8, 0, 1.6), voa(tq(JOGA) + 1).ease(OUT), voa(tq(PEGA) - 2).fr(-4, 2, 6).fl(4, 5, 5).lean(10).ease(INOUT),
                reto(tq(PEGA) + 1).ease(INOUT), reto(tq(DESCE)), xis(tq(CAI)).ease(IN), xis(tq(CAI + Corda.CHATO)), parado(tq(CAI + Corda.CHATO + .4)));
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.BATE) {
            bateu = true;
            pego = (int) n;
            ok = pego >= 0;
            if (ok) {
                c.alvo.copy(p);
            }
            pose = pose(ok);
        } else if (qual == LuffyG5.LUGAR) {
            c.fundo = n;
        }
    }

    @Override
    V3 leva(double tk) {
        return ok ? v(0, c.pula(INI + tk / 20), 0) : null;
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
        return bateu && !ok ? Corda.ERROU + .5 : FIM;
    }

    @Override
    double fimCeu() {
        return fim();
    }

    @Override
    double livre() {
        return bateu && !ok ? Corda.ERROU : LARGA + .3;
    }

    // ---------- the frame ----------

    private void poeMao(boolean dir, V3 o, V3 p) {
        V3 meio = o.clone().lerp(p, .5).add(dir ? -.3 : .3, .3, 0);
        estica(dir ? luffy.armR : luffy.armL, dir ? bR : bL, dir ? mR : mL, List.of(meio), p, p.clone().sub(o), Estica.de(1.35));
    }

    @Override
    void quadro(double t) {
        fi.zera();
        boolean vai = ok || !bateu && t < JOGA + .1;
        luffy.pose(pose, tq(t));
        double y = ok ? c.pula(t) : 0, sq = 1;
        if (ok) {
            if (t < SALTA + .3 && t > SALTA - .1) {
                sq = 1 + .14 * su((t - SALTA) / .08) * Math.exp(-Math.max(0, t - SALTA) * 5);
            }
            for (int i = 0; i < Corda.N; i++) {
                double q = (t - Corda.passo(i) + .12) / .24, w = t - bate(i);
                if (q > 0 && q < 1) {
                    y += 1.7 * 4 * q * (1 - q);
                }
                if (w > 0 && w < Corda.VOLTA) {
                    sq = 1 + .07 * Math.sin(w * 24) * Math.exp(-w * 8);
                }
            }
            if (t > DESCE && t < CAI) {
                sq = 1.16;
            }
            if (t > CAI) {
                sq = 1 - .22 * Math.sin((t - CAI) * 20) * Math.exp(-(t - CAI) * 7);
            }
        }
        luffy.poe(0, y, 0, 0);
        cresce(GIGA, sq);

        // the rope: angle 0 = under his feet
        boolean lig = ok && t > PEGA && t < CAI;
        double k = su((t - PEGA) / (ESTICA - PEGA)), ba = ei((t - DESCE) / (CAI - DESCE), 1.7), alto = su((t - SOLTA) / (DESCE - SOLTA)), fundoX = c.alvo.z - 1, fundoY = 7.8 - c.alvo.y,
                cai = Math.atan2(fundoX, fundoY), longe = Math.hypot(fundoX, fundoY);
        double ang = t < GIRA ? mx(1.9, Math.PI, su((t - ESTICA) / (GIRA - ESTICA))) : t < SOLTA ? Math.PI + (t - GIRA) / Corda.VOLTA * 6.2832 : mx(Math.PI + .22 * alto, cai, ba), hy = MY + y;
        V3 hR = v(-MX, hy, MZ), hL = v(MX, hy, MZ), om = luffy.naMao(luffy.armR, -.5, 0, 0), oL = luffy.naMao(luffy.armL, .5, 0, 0), eixo = v(0, -Math.cos(ang), Math.sin(ang)), no = c.noAr(),
                pe = no.clone().add(-1.1, -1, 0), ma = no.clone().add(1.1, 1.2, 0), cenB = v(c.alvo.x * ba, 8 + y, 1).mais(eixo, mx(mx(3, 6, alto), longe, ba));
        cenB.y = Math.max(cenB.y, c.alvo.y + .5);
        if (t >= SOLTA) {
            double ab = mx(MX, 2.1, ba);
            hR.lerp(cenB.clone().mais(eixo, mx(-R0, -1.2, ba)).add(-ab, 0, 0), alto);
            hL.lerp(cenB.clone().mais(eixo, mx(-R0, -1.2, ba)).add(ab, 0, 0), alto);
        }
        double volta = su((t - LARGA) / .3);
        if (t > INI + .1 && t < (ok ? SALTA + .02 : Corda.ERROU)) {
            double ida = eo((t - INI - .1) / (JOGA - INI - .16), 2), le = ei((t - JOGA + .06) / .1), vo = su((t - JOGA - .06) / (ok ? .12 : .3));
            V3 p = om.clone().add(0, -2.4, 1).lerp(v(c.alvo.x, c.alvo.y + .75, c.alvo.z), ida).lerp(v(0, c.alvo.y + 9.5, c.alvo.z - 1.5), le).lerp(om.clone().add(0, -2.4, .6), vo);
            poeMao(true, om, p);
            if (t > INI + .2 && vo < .1) {
                mR.q.set(G5Pecas.rumo(v(0, 1, .25), v(0, 0, -1)));
            }
        }
        if (ok && t > SALTA + .1 && t < LARGA + .3) {
            double re = eo((t - SALTA - .1) / (PEGA - SALTA - .12), 2);
            for (int s = -1; s <= 1; s += 2) {
                V3 o = s < 0 ? om : oL, al = s < 0 ? pe : ma, h = s < 0 ? hR : hL, q = t < PEGA ? o.clone().add(0, 2.4, 1).lerp(al, re) : al.clone().lerp(h, k);
                q.lerp(o.clone().add(0, -2.4, .6), volta);
                poeMao(s < 0, o, q);
                h.copy(q);
            }
        }
        if (ok && entidade(pego) != null) {
            dele(t, lig, k, ba, ang, hy, hR, hL, eixo, no);
        }
        enfeita(t, y, no, ang, longe, vai);
        fi.manda();
    }

    private static double bate(int i) {
        return Corda.passo(i) + .15;
    }

    private void dele(double t, boolean lig, double k, double ba, double ang, double hy, V3 hR, V3 hL, V3 eixo, V3 no) {
        Entity e = entidade(pego);
        if (!viu) {
            viu = true;
            G5Pecas.Pele pele = G5Cena.peleDe(e);
            if (pele != null) {
                corda = new Braco[] {P.new Braco(pele, true, false), P.new Braco(pele, false, false), P.new Braco(pele, true), P.new Braco(pele, false)};
            }
        }
        inim.pose(PR, tq(t));
        inimQuanto = 2;
        if (t < JOGA) {
            inimQuanto = 0;
            return;
        }
        if (t < PEGA) {
            double u = (t - JOGA) / (PEGA - JOGA), z = 1 + .9 * u, s = 1 + .5 * Math.exp(-u * 5);
            inim.q.rotationXYZ(-u * 12.566, Math.PI, 0);
            inim.scale.set(z / Math.sqrt(s), z * s, z / Math.sqrt(s));
            inim.pos.copy(c.onde(t)).add(0, .95 * z, 0).sub(v(0, .95 * z * s, 0).gira(inim.q));
            return;
        }
        if (lig) {
            double ar = mx(R0 * su((t - ESTICA + .1) / .25), 1.2, ba), z = mx(mx(1.9, 2.4, k), 1.9, ba);
            V3 cen = hR.clone().add(hL).vezes(.5).mais(eixo, t >= SOLTA ? ar : mx(0, ar, k));
            cen.y = Math.max(cen.y, c.alvo.y + .32);
            V3 X = hL.clone().sub(hR).norm(), F = eixo.clone().mais(X, -eixo.dot(X)).norm(), rosto = k < 1 ? F.clone().lerp(v(0, 0, -1), 1 - k).norm() : F, L = X.clone().cross(rosto).norm();
            inim.q.set(G5Pecas.base(L, X, L.clone().cross(X)));
            inim.scale.set(z * .82, z * (corda == null ? 2.2 : 1.2), z * .82);
            inim.pos.copy(cen).sub(v(0, (corda == null ? 2 : 1.3) * z, 0).gira(inim.q));
            if (corda != null) {
                V3 lado = v(1, 0, 0).gira(inim.q);
                for (int i = 0; i < 4; i++) {
                    G5Boneco.Parte p = new G5Boneco.Parte[] {inim.armR, inim.armL, inim.legR, inim.legL}[i];
                    boolean braco = i < 2;
                    V3 h = braco ? hL : hR, a = inim.naMao(p, 0, 0, 0), d = lado.clone().vezes((i % 2 == 0 ? -1 : 1) * (braco ? .28 : .24));
                    p.visible = false;
                    double g0 = braco ? 1.55 : 1.6, g1 = braco ? 1.05 : 1.1;
                    corda[i].faz(List.of(a, arco(cen, h, eixo, ar, braco ? .35 : .4).mais(d, .9), arco(cen, h, eixo, ar, .7).mais(d, braco ? .5 : .6), h.clone().mais(d, .4)), u -> mx(g0, g1, Math.sin(u * 3.14)), 2);
                }
            }
            // the blur of the rope
            double fo = su((t - GIRA) / .3) * (1 - su((t - SOLTA) / .1));
            for (int r = 0; r < 9 && fo > 0; r++) {
                Sorte s = new Sorte(r * 29 + 5);
                double px = (r - 4) * 1.05 + (s.d() - .5) * .6, r1 = ar * Math.cos(px / 5.6) + .2 + s.d() * .7, le = 1.5 + s.d() * 2.2, at = s.d() * .3, gr = .10 + s.d() * .16;
                V3 A = null;
                for (int i = 0; i <= 16; i++) {
                    double u = i / 16.0, a = ang - at - u * le;
                    V3 b = v(px, hy - Math.cos(a) * r1, MZ + Math.sin(a) * r1);
                    if (A != null) {
                        fi.trecho(A, b, gr * fio((i - 1) / 16.0), gr * fio(u), fo * .8, fo * .8, r % 3 != 0 ? G5Pecas.BRANCO : new float[] {.66f, .92f, 1.1f}, true);
                    }
                    A = b;
                }
            }
            return;
        }
        // stamped in the bottom of the hole, flat as a pancake; then unsticks and is back with a snap
        double w = t - CAI, solta = w - Corda.CHATO, al = elas((solta - .05) / .6, 1.6), z = mx(1.9, 1, su(solta / .3)), gr = mx(.12, 1, al);
        if (solta > .75) {
            inimQuanto = 0;
            return;
        }
        V3 p = solta < 0 ? c.alvo.clone().add(0, -c.fundo * su(w / .08), 0) : dentro(e.getPosition(G5Cena.parcial));
        p.y += .06 + 1.2 * Math.sin(Math.PI * cl(solta / .45));
        inim.q.rotationY(Math.PI).rotateX(-Math.PI / 2 * (1 - su((solta - .1) / .35)));
        inim.scale.set(z * 1.15, z * 1.05, z * gr);
        double em = 1 - su((solta - .1) / .35);
        inim.pos.copy(p).add(0, .14 * z * gr * em, 0).sub(v(0, .95 * z * em, 0).gira(inim.q));
        for (int i = 0; i < 3; i++) {
            double a = t * 4.2 + i * 2.094;
            est[i].pula(w - .55 - i * .05, 1.7, p.clone().add(Math.cos(a) * 1.1, 1.7, -.6 + Math.sin(a) * 1.1), .55, Math.sin(t * 5 + i) * .3);
        }
    }

    // the rope bows outwards
    private static V3 arco(V3 cen, V3 h, V3 eixo, double ar, double u) {
        return cen.clone().lerp(h, u).mais(eixo, ar * .30 * Math.sin(u * 3.14));
    }

    private static double fio(double q) {
        return Math.pow(1 - q, .7) * Math.min(1, q * 8 + .2);
    }

    private void enfeita(double t, double y, V3 no, double ang, double longe, boolean vai) {
        V3 cima = v(0, 1, 0), a = c.alvo;
        double al = Corda.ALTO * c.k, wj = vai ? t - JOGA : -1, wc = ok ? t - CAI : -1, ws = ok ? t - SALTA : -1;
        for (int i = 0; i < Corda.N; i++) {
            double w = ok ? t - bate(i) : -1;
            ond[i].poe(v(0, al - .4, 0), cima, 2.4 + (5 + i) * eo(w / .42), .7, w / .44);
            fuma(nuv[i], v(i % 2 == 1 ? 1.2 : -1.2, al - .3, 0), w, 2.6 + .3 * i, .4, .3);
            pals[i].pula(w + .02, .42, v(i % 2 == 1 ? 7.5 : -7.5, al + 7 + (i > 1 ? 2.4 : 0), 2), 3 + .4 * i, i % 2 == 1 ? -.12 : .12);
        }
        onS.poe(v(a.x, a.y + 1 + 6 * eo(wj / .3), a.z), cima, 1 + 4 * eo(wj / .3), .9, wj / .34);
        if (wc < 0) {
            cla.poe(t < PEGA ? a.clone().add(0, 1, 0) : no, t < PEGA ? 1.7 : 1.2, t < PEGA ? ok ? wj / .15 : -1 : ok ? (t - PEGA) / .14 : -1);
            dst.poe(v(0, .5, 0), cima, 2 + 9 * eo(ws / .4), 1.2, ws / .45);
        } else {
            cla.poe(a.clone().add(0, .6, 0), 4.2, wc / .15);
            dst.poe(a.clone().add(0, .8, 0), cima, 4 + 20 * eo(wc / .55), 2.4, wc / .6);
        }
        thwack.pula(ok ? wj : -1, .4, v(4.5, a.y + 7, a.z), 3, .1);
        kaboom.pula(wc - .03, .9, v(6.5, a.y + 9.5, a.z - 3), 6, .1);
        fuma(nuC, a.clone().add(0, .1, 0), wc, 8, .22, .5);
        if (ok && t > JOGA && t < PEGA) {
            Sorte r = new Sorte(23);
            double u = (t - JOGA) / (PEGA - JOGA), yt = mx(a.y, no.y, eo(u, 2));
            for (int i = 0; i < 7; i++) {
                double g = r.d() * 6.283, l = .5 + r.d() * 1.1;
                fi.risco(v(Math.cos(g) * l, Math.max(a.y + .3, yt - 5 - r.d() * 6), a.z - 4 * u + Math.sin(g) * l), v(Math.cos(g) * l, yt - r.d() * 2, a.z - 6 * u + Math.sin(g) * l), .16, 1 - u * .6);
            }
        }
        if (ok && t > DESCE && t < CAI + .06) {
            double fim = Math.atan2(a.z - 1, 7.8 - a.y);
            for (int r = 0; r < 6; r++) {
                double px = (r - 2.5) * .8;
                V3 A = null;
                for (int i = 0; i <= 10; i++) {
                    double g = Math.min(Math.PI + .2, ang + i * .16), r1 = mx(longe, 9, cl((g - fim) / 2.1));
                    V3 b = v(px, 8 + y - Math.cos(g) * r1, 1 + Math.sin(g) * r1);
                    if (A != null) {
                        fi.trecho(A, b, .3 * (1 - (i - 1) / 10.0), .3 * (1 - i / 10.0), .7, .7, G5Pecas.BRANCO, true);
                    }
                    A = b;
                }
            }
        }
        if (temAlvo()) {
            susto.pula(t - INI - .14, .24, alvoPes().add(0, alvoAlto() + .9, 0), 1);
        }
        rei(fi, a.clone().add(0, 1, 0), wc, 2.6, .8, 15, v(0, 0, 0), a.y, 7400);
        if (ok) {
            treme(JOGA, a, .6);
            for (int i = 0; i < Corda.N; i++) {
                treme(bate(i), v(0, al, 0), .15);
            }
            treme(CAI, a, 2.8);
        }
    }

    // ---------- the sky ----------

    @Override
    void ceu(AtoGigante a) {
        double ws = ok ? t - SALTA : -1, wc = ok ? t - CAI : -1;
        a.v.set("uVento", (float) ((ws > 0 ? 2 * Math.exp(-ws * 5) : 0) + (wc > 0 ? 3 * Math.exp(-wc * 3) : 0)));
    }

    @Override
    Ola ola(double t) {
        return nova(t, Ola.passo(bateu ? JOGA : NUNCA, c.alvo, .5, 2), Ola.passo(ok ? SALTA : NUNCA, v(0, 0, 0), .5, 2.4), Ola.passo(ok ? CAI : NUNCA, c.alvo, 1.6, 3.4));
    }

    // ---------- the camera ----------

    @Override
    void camera(Lente l, double t) {
        double p = su((t - ESTICA + .2) / .4) * (1 - su((t - CAI) / .5)), a = su((t - SALTA) / .3) * (1 - su((t - ESTICA) / .35)), b = 0;
        if (!ok) {
            p = a = 0;
        }
        for (int i = 0; i < Corda.N; i++) {
            b = t > bate(i) ? Math.exp(-(t - bate(i)) * 7) : b;
        }
        lente(l, 13.5 + 7 * p + 4 * a - .6 * b * p, 5.4 + p, 2.4, 72 + 4 * p);
        l.sobe = (float) (7 * a);
        l.orb = .1f;
    }
}
