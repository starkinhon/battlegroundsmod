// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.base;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.rumo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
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
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Pele;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// C: Dawn Cymbal (golpes/dawn_cymbal.js). Two giant palms close on the target like cymbals and flatten them into a disc,
// which he spins on his finger. C again: a frisbee that slices the houses in its way and sticks in a wall.
final class G5Cymbal extends G5Golpe {
    private static final double INI = .7, ABRE = INI + .16, POSTO = INI + .36, BATE = INI + .64, ROLA = BATE + .1, SOLTAM = ROLA + .34, PEGA = SOLTAM + .36, VEL = 44, RD = 1.18, LONGE = 1e3;

    private double c2 = LONGE, joga = LONGE, finca = LONGE, poof = LONGE, fimT = LONGE;
    private boolean pegou, errou, parede, morreu;
    // where the palms close, and the disc's flight
    private V3 lugar, vaiPra, de = v(-.9, 1.55, 1.3), ate = v(0, 1.5, 40), eixo = v(0, 0, 1), caiu;
    private List<Chave> pose, poseAlvo;
    private final Braco[] br = new Braco[2];
    private final Peca[] maos = new Peca[2];
    private final G5Disco disco;
    private final Fitas fitas = P.new Fitas();
    private final Onda estalo = P.new Onda(.3), estalo2 = P.new Onda(.8, new float[] {1.15f, 1.12f, 1.05f}, new float[] {1, .72f, .30f});
    private final Onda sai = P.new Onda(.55, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1});
    private final Nuvem poeira = P.new Nuvem(2.2, new float[] {.80f, .68f, .50f}, new float[] {.52f, .40f, .28f}), puf = P.new Nuvem(5.3),
            reboco = P.new Nuvem(7.7, new float[] {.72f, .58f, .40f}, new float[] {.46f, .35f, .24f});
    private final Clarao clarao = P.new Clarao(53);
    private final Carta wham = P.palavra(G5Pecas.WHAM), thwack = P.palavra(G5Pecas.THWACK), poofW = P.palavra(G5Pecas.POOF);
    private final Carta susto = P.rabisco(G5Pecas.SUSTO), brilho = P.rabisco(G5Pecas.BRILHO);
    private final Carta[] estrelas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};
    // who is in the disc
    private int preso = -1;

    G5Cymbal(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        Pele pele = G5Cena.pele(dono);
        for (int i = 0; i < 2; i++) {
            br[i] = P.new Braco(pele, i == 0, false);
            maos[i] = P.mao(pele, false);
            maos[i].u.set("uHk", 0);
        }
        disco = new G5Disco(P);
        luzCor = new float[] {1, .72f, .34f};
        luzBr = .5f;
        luzAlc = 9;
        lugar = alvo < 0 ? v(0, 0, 9) : alvoPes();
        poses();
    }

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave gira(double t) {
        return K(t).fr(-3.4, 0, -3).fl(3.4, 0, 2.6);
    }

    private static Chave firme(double t) {
        return K(t).fr(-4.4, 0, -2.4).fl(4.4, 0, 2);
    }

    private static Chave largo(double t) {
        return K(t).fr(-3.6, 0, 6.4).fl(3.2, 0, -5.4);
    }

    private void poses() {
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(2.4).hip(0, 10.8, -.8).fr(-3.2, 0, -2).fl(3.2, 0, 1.6).lean(-14).R(-.5, -.3, .7).L(.5, -.3, .7).hp(10).ease(OUT),
                firme(5.2).hip(0, 10.2, .4).lean(-20).R(-1, .22, -.12).L(1, .22, -.12).hp(8).ease(OUT),
                firme(tq(BATE) - 3).hip(0, 9.8, .2).lean(-26).R(-1, .3, -.3).L(1, .3, -.3).hp(14),
                firme(tq(BATE)).hip(0, 10, 1.6).fr(-4.4, 0, -3).fl(4.4, 0, 2.6).lean(26).R(-.28, .1, 1).L(.28, .1, 1).hp(-18).ease(IN),
                firme(tq(ROLA)).hip(0, 9.8, 1.8).fr(-4.4, 0, -3).fl(4.4, 0, 2.6).lean(30).R(-.26, .1, 1).L(.26, .1, 1).hp(-18).ease(OUT)));
        if (!errou) {
            for (int i = 0; i < 4; i++) {
                boolean m = i % 2 == 1;
                k.add(firme(tq(ROLA) + 1.4 + i * 1.7).hip(0, 10, 1).fr(-4.4, 0, -3).fl(4.4, 0, 2.6).lean(16).cy(m ? 24 : -24).tilt(m ? 6 : -6).R(-.26, m ? .3 : -.05, 1).L(.26, m ? -.05 : .3, 1)
                        .hp(-12));
            }
        }
        k.add(gira(tq(SOLTAM) + 2.6).hip(0, 11, 0).R(-.7, .1, .7).L(.7, .1, .7).ease(OUT));
        if (errou) {
            k.add(parado(tq(SOLTAM) + 9));
            pose = G5Boneco.fill(k);
            return;
        }
        k.add(gira(tq(PEGA) - 1.6).hip(0, 10.8, .8).lean(14).cy(-8).R(-.2, .2, 1).L(.8, -.2, .3).hp(-8));
        double ate = Math.min(Math.min(c2, poof), PEGA + 6);
        k.add(gira(tq(PEGA) + 2.4).hip(0, 11.4, 0).lean(-8).cy(-14).R(-.34, 1, .16).L(.62, -.35, .5).hp(24).ease(OUT));
        for (int i = 0; PEGA + .3 + i * .3 < ate - .1; i++) {
            boolean m = i % 2 == 1;
            k.add(gira(tq(PEGA) + 6 + i * 6).hip(m ? -.4 : .6, m ? 11.3 : 11, 0).lean(-8).cy(m ? -14 : -10).tilt(m ? -3 : 5).R(m ? -.36 : -.3, 1, .18).L(.63, -.33, .5).hp(25));
        }
        double ri = poof;
        if (c2 < LONGE) {
            double c = tq(c2), j = tq(c2 + .2), f = tq(finca);
            k.add(K(c + 2.4).hip(-.8, 9.6, -1.6).fr(-3.6, 0, 4).fl(3.2, 0, -3.6).cy(72).lean(10).tilt(6).R(.75, -.1, -.55).L(.4, .1, -.9).hp(-4));
            k.add(K(j - .9).hip(-.8, 9.4, -1.8).fr(-3.6, 0, 4).fl(3.2, 0, -3.6).cy(78).lean(12).tilt(6).R(.72, -.1, -.6).L(.4, .1, -.9).hp(-4).ease(LINEAR));
            k.add(largo(j + .2).hip(0, 9.8, 2.6).fl(3.2, .4, -6).cy(-34).lean(16).R(.1, .0, 1).L(.8, .1, -.5).hp(-8).ease(IN));
            k.add(largo(j + 2.6).hip(0, 9.8, 3).fl(3.2, .8, -6.2).cy(-62).lean(18).tilt(-5).R(-.95, .1, .4).L(.6, .1, -.7).hp(-8).ease(OUT));
            k.add(largo(j + 6).hip(0, 10, 2.6).cy(-58).lean(14).R(-.95, .0, .35).L(.6, -.1, -.6).hp(-6));
            if (finca < LONGE) {
                // hand over the eyes: did it stick?
                k.add(K(Math.max(j + 9, f - 1)).hip(0, 11, .4).fr(-3.4, 0, 1.6).fl(3.2, 0, -1).cy(10).lean(8).R(.02, .62, .5).L(.6, -.7, .1).hp(-2));
                k.add(K(Math.max(j + 12, f + 11.4)).hip(0, 11, .4).fr(-3.4, 0, 1.6).fl(3.2, 0, -1).cy(12).lean(10).R(.02, .66, .5).L(.6, -.7, .1).hp(-2));
                ri = Math.max(finca + .62, c2 + .8);
            }
        }
        if (ri < LONGE) {
            for (int i = 0; i < 7; i++) {
                boolean m = i % 2 == 1;
                k.add(K(tq(ri) + 5 + i * 3.4).hip(0, m ? 10.6 : 9.6, 0).fr(-3.4, 0, .6).fl(3.4, 0, -.4).lean(m ? 26 : 16).R(.35, -.72, .45).L(-.35, -.75, .45).hp(m ? 20 : 4));
            }
            k.add(parado(tq(ri) + 40));
        }
        pose = G5Boneco.fill(k);
    }

    // who takes it: sees both palms, tries to hold one on each side; after the poof wakes up dizzy and sits
    private List<Chave> doAlvo() {
        double p = tq(Math.min(poof, LONGE));
        List<Chave> k = new ArrayList<>(List.of(parado(0).fr(-2.8, 0, -1).fl(2.8, 0, 1.4).ra(24, -30).la(-18, -24).re(.4).le(.4),
                K(tq(ABRE)).hip(0, 11.6, 0).fr(-3, 0, -1).fl(3, 0, 1).R(-.6, -.4, .6).L(.6, -.4, .6),
                K(tq(POSTO) - 1).hip(0, 10, 0).fr(-4, 0, -1).fl(4, 0, 1).cy(40).lean(4).R(-.8, .3, .4).L(.9, .2, .2).ease(OUT),
                K(tq(POSTO) + 2).hip(0, 10, 0).fr(-4, 0, -1).fl(4, 0, 1).cy(-40).R(-.9, .3, .2).L(.8, .3, .4),
                K(tq(BATE) - 1.2).hip(0, 10.4, 0).fr(-3.4, 0, 0).fl(3.4, 0, .4).lean(-6).R(-1, .25, .1).L(1, .25, .1).hp(12),
                K(tq(BATE)).hip(0, 11.6, 0).fr(-1.6, 0, 0).fl(1.6, 0, 0).R(-.3, 1, 0).L(.3, 1, 0).ease(IN)));
        if (poof < LONGE) {
            k.add(K(p).hip(0, 11, 0).fr(-3, 0, -1).fl(3, 0, 1).lean(-4).R(-1, .1, .1).L(1, .1, .1).hp(6));
            k.add(K(p + 4).hip(1.6, 11, 0).fr(-3, 0, -1).fl(4, 0, 1).lean(-8).tilt(16).R(-.9, .4, .2).L(.8, -.2, .3).hp(10));
            k.add(K(p + 8).hip(-1.6, 10.6, 0).fr(-4, 0, -1).fl(3, 0, 1).lean(-2).tilt(-18).R(-.8, -.2, .3).L(.9, .4, .2));
            k.add(K(p + 13).hip(0, 3.2, -2).fr(-3.6, 0, 9).fl(3.8, 0, 9.6).lean(-10).R(-.5, -.8, -.3).L(.5, -.8, -.3).hp(14).ease(IN));
            k.add(K(p + 18).hip(0, 3.2, -2).fr(-3.6, 0, 9).fl(3.8, 0, 9.6).lean(4).tilt(5).R(-.5, -.85, .2).L(.5, -.85, .2).hp(-14));
            k.add(K(9999).hip(0, 3.2, -2).fr(-3.6, 0, 9).fl(3.8, 0, 9.6).lean(4).tilt(-4).R(-.5, -.85, .2).L(.5, -.85, .2).hp(-14));
        }
        return G5Boneco.fill(k);
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        switch (qual) {
            case LuffyG5.LUGAR -> {
                vaiPra = p;
                if (n > 0) {
                    return;
                }
                lugar = p.clone();
            }
            case LuffyG5.BATE -> {
                vaiPra = p;
                pegou = true;
                preso = (int) n;
                if (entidade(preso) instanceof net.minecraft.world.entity.LivingEntity e) {
                    disco.pinta(e);
                }
            }
            case LuffyG5.PERDE -> {
                vaiPra = p;
                errou = true;
                fimT = SOLTAM + .8;
            }
            case LuffyG5.DENOVO -> {
                c2 = quando;
                joga = quando + .2;
            }
            case LuffyG5.JOGA -> {
                joga = quando;
                c2 = quando - .2;
                parede = n > 0;
                double d = Math.abs(n);
                eixo = dir.clone().norm();
                ate = p;
                de = p.clone().mais(eixo, -d);
                finca = quando + d / VEL;
            }
            default -> {
                poof = quando;
                morreu = n > 0;
                caiu = p;
                fimT = poof + 2.1;
            }
        }
        poses();
        poseAlvo = null;
    }

    @Override
    double fim() {
        return fimT == LONGE ? Math.min(ini + 9, 99) : fimT;
    }

    @Override
    double livre() {
        return errou ? SOLTAM + .1 : joga < LONGE ? joga + .3 : poof < LONGE ? poof + .1 : LONGE;
    }

    @Override
    boolean ativo() {
        return corta < 0 && t < Math.min(livre(), LONGE) + .3;
    }

    @Override
    boolean persegue(int id) {
        return id == (preso >= 0 ? preso : alvo);
    }

    @Override
    G5Boneco corpo(int id) {
        return persegue(id) ? inim : null;
    }

    @Override
    int quanto(int id) {
        return persegue(id) ? inimQuanto : 0;
    }

    // ---------- the frame ----------

    private static Quaterniond giraN(Quaterniond q, double a) {
        return new Quaterniond(q).rotateZ(a);
    }

    // where the disc is: the place, the turn (its face = +z) and how much it wobbles
    private double balanca;

    private void disco(double t, V3 dedo, V3 fr, V3 lat) {
        V3 c = lugar.clone().add(0, 1.75, 0), p;
        Quaterniond q, qx = rumo(lat.clone().vezes(-1)), qf = rumo(fr.clone().vezes(-1).add(0, .06, 0));
        double raio = RD;
        if (t < SOLTAM) {
            p = c;
            q = giraN(qx, t > ROLA ? Math.sin((t - ROLA) * 26) * .5 : 0);
            balanca = 0;
        } else if (t < PEGA) {
            double w = t - SOLTAM, vai = su((w - .2) / (PEGA - SOLTAM - .2));
            Quaterniond m = new Quaterniond().rotateY(.5 * Math.sin(w * 30) * Math.exp(-w * 8)).mul(new Quaterniond(qx).slerp(qf, su(w / .16)));
            p = c.lerp(dedo, vai).add(0, 1.5 * Math.sin(vai * 3.14), 0);
            q = giraN(m, -vai * 7);
            balanca = .32 * Math.exp(-w * 5);
        } else if (t < joga) {
            double w = Math.min(t, c2) - PEGA, k = t < c2 ? 0 : su((t - c2) / .1);
            Quaterniond qd = rumo(v(.12, .78, .62).giraY(giro));
            if (t < c2) {
                p = dedo.clone().add(.04 * Math.sin(w * 11), .06 + .02 * Math.sin(w * 17), .04 * Math.cos(w * 11));
                q = giraN(new Quaterniond().setAngleAxis(.13 * Math.sin(w * 9), .958, 0, .287).mul(qd), -7 - w * 17);
            } else {
                p = dedo.clone().add(0, .06 * (1 - k), 0);
                V3 ponta = luffy.praOnde(luffy.armR, 0, -1, 0);
                p.mais(v(ponta.x, 0, ponta.z).norm(), .95 * k);
                q = giraN(new Quaterniond(qd).slerp(rumo(v(.10, 1, -.08)), k), -7 - w * 17);
            }
            balanca = .06;
        } else if (t < finca) {
            double k = (t - joga) / (finca - joga);
            p = de.clone().lerp(ate, k);
            if (t < joga + .06) {
                p.lerp(dedo.clone().mais(eixo, 1), 1 - (t - joga) / .06);
            }
            // flat, along the way it flies
            V3 cima = v(0, 1, 0).mais(eixo, -eixo.y).mais(v(eixo.z, 0, -eixo.x), -.18 * Math.sin(k * 3.14)).norm();
            q = giraN(rumo(cima), -t * 34);
            raio = RD * (1 + .12 * Math.sin(k * 3.14));
            balanca = .05;
        } else {
            double z = t - finca, tr = Math.exp(-z * 5) * Math.sin(z * 62);
            p = ate.clone().mais(eixo, .28).add(0, .03 * tr, 0);
            V3 lado = v(eixo.z, 0, -eixo.x).norm(), cima = eixo.clone().vezes(-.54).add(0, .84, 0);
            q = parede ? new Quaterniond().setAngleAxis(.24 * tr, lado.x, 0, lado.z).mul(rumo(cima, eixo)) : giraN(rumo(v(0, 1, 0)), -t * 14 * Math.exp(-z * 3));
            balanca = .28 * tr;
        }
        disco.visible = true;
        disco.pos.copy(p);
        disco.q.set(q);
        disco.scale.set(raio, RD, 1);
        disco.u.set("uMo", (float) balanca, (float) (t * 22), 0, 0);
    }

    // how much he turned since the key (he follows his own eyes while the disc is on his finger)
    private double giro;

    @Override
    void quadro(double t) {
        boolean tem = pegou && t > BATE && t < poof;
        if (alvo >= 0 && t < POSTO + .05 && !pegou && !errou) {
            lugar = alvoPes();
        }
        if (vaiPra != null) {
            // the palms slide after whoever runs
            lugar.lerp(vaiPra, cl((t - antes) * 22));
        }
        V3 fr = v(lugar.x, 0, lugar.z).norm(), lat = v(fr.z, 0, -fr.x);
        double vira = Math.atan2(fr.x, fr.z);
        if (t < PEGA || errou) {
            giro = vira;
        } else if (joga < LONGE && finca < LONGE) {
            giro += Mth.wrapDegrees((Math.atan2(eixo.x, eixo.z) - giro) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * cl((t - antes) * 14);
        } else if (entidade(dono) != null) {
            double olha = -entidade(dono).getViewYRot(G5Cena.parcial) * Mth.DEG_TO_RAD - yaw;
            giro += Mth.wrapDegrees((olha - giro) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * cl((t - antes) * 12);
        }
        luffy.pose(pose, tk(t));
        luffy.poe(0, 0, 0, giro);
        luffy.amassa(1 + mola(INI, .16, 20, 6) + mola(BATE, -.18, 30, 7) + mola(joga, .12, 28, 7));
        fitas.zera();
        palmas(t, lat, fr);
        double q = t - BATE;
        V3 c0 = lugar.clone().add(0, 1.8, 0);
        if (t > BATE - .13 && t < BATE + .06) {
            Sorte s = new Sorte(31);
            for (int i = 0; i < 12; i++) {
                int l = i % 2 == 1 ? 1 : -1;
                double y = .5 + s.d() * 3, z = (s.d() - .5) * 4, c = 1.6 + s.d() * 2.6, x = mx(5.6, .9, ei((t - BATE + .13) / .13, 2.4));
                V3 a = lugar.clone().mais(lat, l * (x + .5)).mais(fr, z).add(0, y, 0), b = lugar.clone().mais(lat, l * (x + .5 + c)).mais(fr, z - s.d()).add(0, y + (s.d() - .5) * .4, 0);
                fitas.risco(a, b, .05 + s.d() * .05, .85);
            }
        }
        if (q > 0) {
            double e = eo(q / .4);
            clarao.poe(c0, 1.35, q / .22);
            estalo.poe(c0, lat, 1.4 + 5.4 * eo(q / .42), 1.5, q / .46);
            estalo2.poe(c0, lat.clone().add(0, .12, 0).mais(fr, .05), 1 + 3.6 * eo((q - .05) / .36), .9, (q - .05) / .4);
            poeira.poe(lugar.clone().add(0, .15, 0), 1.2 + 2.1 * e, .2 + .4 * e, 1.2 + 2.1 * e, su((q - .06) / .5));
            wham.pula(q - .03, .7, lugar.clone().mais(lat, -2.6).mais(fr, -.5).add(0, 4.6, 0), 2.1, .1);
        }
        V3 dedo = t < c2 ? luffy.naMao(luffy.armR, -.5, -12.5, 0).add(0, .12, 0) : luffy.naMao(luffy.armR, -.5, -11, 0);
        if (tem) {
            disco(t, dedo, fr, lat);
        }
        voo(t);
        if (poof < LONGE) {
            double w = t - poof, e = eo((w + .03) / .22);
            if (w > -.03) {
                puf.poe(caiu.clone().add(0, 1.1, 0), .5 + 1.1 * e, .5 + e, .5 + 1.1 * e, su((w - .1) / .55));
            }
            poofW.pula(w, .6, caiu.clone().add(-1.2, 3.3, 0), 1.7, .1);
        }
        fitas.manda();
        alvoDoGolpe(t, tem, fr);
        if (t < c2 && t < poof && tem) {
            brilho.pula(t - PEGA - .08, .4, dedo.clone().add(.9, .75, .1), .55);
        }
        treme(BATE, c0, 1.4);
        treme(joga, de, .3);
        if (parede) {
            treme(finca, ate, .9);
        }
        luz.copy(c0);
        luzF = (float) (q > 0 ? .45 * Math.exp(-q * 7) : 0);
    }

    private void palmas(double t, V3 lat, V3 fr) {
        boolean on = t > INI + .08 && t < PEGA + .08;
        luffy.armR.visible = luffy.armL.visible = !on;
        if (!on) {
            return;
        }
        double vol = su((t - INI - .1) / .24) * (1 - su((t - SOLTAM - .16) / (PEGA - SOLTAM - .12)));
        double vai = su((t - ABRE) / (POSTO - ABRE)) * (1 - su((t - SOLTAM - .14) / (PEGA - SOLTAM - .16)));
        double k = t < BATE ? ei((t - BATE + .13) / .13, 2.4) : 1, ab = su((t - SOLTAM) / .12), tre = t > POSTO && t < BATE - .13 ? .07 * Math.sin(t * 130) : 0;
        double rol = !errou && t > ROLA && t < SOLTAM ? Math.sin((t - ROLA) * 26) : 0, quic = t > BATE ? .5 * Math.exp(-(t - BATE) * 14) * Math.abs(Math.sin((t - BATE) * 34)) : 0;
        double esc = mx(.27, 3.3, vol), jx = mx(mx(4.9, 5.7, su((t - POSTO) / (BATE - .13 - POSTO))), .62, k) + 3.4 * ab + tre + quic * .4;
        for (int i = 0; i < 2; i++) {
            int s = i == 0 ? -1 : 1;
            G5Boneco.Parte b = i == 0 ? luffy.armR : luffy.armL;
            V3 om = luffy.naMao(b, s * .5, 0, 0), dir = luffy.praOnde(b, 0, -1, 0), perto = om.clone().mais(dir, .72 + .5 * vol);
            V3 longe = lugar.clone().mais(lat, s * jx).mais(fr, rol * s * .6).add(0, 1.95 + rol * s * .55, 0), p = perto.lerp(longe, vai);
            V3 face = lat.clone().vezes(-s).lerp(fr.clone().mais(lat, -s * .1), (1 - vai) * .6).norm();
            V3 dedos = dir.clone().lerp(fr.clone().vezes(.9).add(0, .42 + .2 * (1 - k), 0), vai).norm();
            V3 x = dedos.clone().cross(face).norm(), f = x.clone().cross(dedos);
            maos[i].visible = true;
            maos[i].pos.copy(p);
            maos[i].q.set(base(x, dedos, f));
            maos[i].scale.set(esc * (s > 0 ? -1 : 1), esc, esc * (t > BATE && t < ROLA + .1 ? .8 : 1));
            maos[i].u.set("uAma", (float) (t > BATE ? quic : 0), 0, (float) (t < BATE && t > BATE - .13 ? -.9 * Math.sin(k * 3.14) : 0));
            V3 pul = p.clone().mais(dedos, -esc * .62);
            List<V3> pts = new ArrayList<>(List.of(om));
            if (vai > .02) {
                pts.add(om.clone().lerp(pul, .3).mais(lat, s * 3.6 * vai * (1 - .5 * k * (1 - ab))).add(0, .5 * vai, 0));
                pts.add(om.clone().lerp(pul, .68).mais(lat, s * 2.4 * vai * (1 - .55 * k * (1 - ab))).add(0, .25 * vai, 0));
            } else {
                pts.add(om.clone().lerp(pul, .5));
            }
            pts.add(pul);
            br[i].faz(pts, u -> 1 + (esc * 1.05 - 1) * Math.pow(u, 5) * cl(vol * 1.4), 2);
        }
    }

    // the wind of the frisbee, and the wall it sticks in
    private void voo(double t) {
        if (finca == LONGE || t <= joga) {
            return;
        }
        if (t < finca + .2) {
            Sorte s = new Sorte(9);
            double w = 1 - su((t - finca) / .2), k = Math.min(1, (t - joga) / (finca - joga)), dist = de.dist(ate);
            V3 p = de.clone().lerp(ate, k), lat = v(eixo.z, 0, -eixo.x).norm();
            for (int i = 0; i < 6; i++) {
                double o = (i / 5.0 - .5) * 2.1 + (s.d() - .5) * .3, l = Math.min(k * dist, 3 + s.d() * 7);
                fitas.risco(p.clone().mais(lat, o).mais(eixo, -l * (.3 + .7 * w)).add(0, (s.d() - .5) * .3, 0), p.clone().mais(lat, o * .9).mais(eixo, -.3), .04 + s.d() * .05, .8 * w);
            }
        }
        sai.poe(de, eixo, .5 + 1.7 * eo((t - joga) / .3), .5, (t - joga) / .3);
        double f = t - finca;
        if (parede && f > 0) {
            double e = eo(f / .3);
            thwack.pula(f - .02, .55, ate.clone().mais(eixo, -1.2).add(0, 2, 0), 2, -.08);
            reboco.poe(ate.clone().add(0, -.4, 0), .8 + e, .2 + .25 * e, .8 + e, su((f - .02) / .4));
        }
    }

    private void alvoDoGolpe(double t, boolean tem, V3 fr) {
        int id = preso >= 0 ? preso : alvo;
        Entity e = entidade(id);
        if (e == null) {
            return;
        }
        if (poseAlvo == null) {
            poseAlvo = doAlvo();
        }
        V3 p = dentro(e.getPosition(G5Cena.parcial));
        double alto = e.getBbHeight(), costas = Math.atan2(-fr.x, -fr.z);
        if (tem) {
            inimQuanto = SUMIU;
        } else if (poof < LONGE && !morreu && t >= poof && t < poof + 1.6) {
            double w = t - poof;
            V3 ca = caiu.dist(p) < 1.5 ? caiu : p;
            inim.pose(poseAlvo, tk(t));
            inim.poe(ca.x, ca.y, ca.z, costas + .25);
            inim.amassa(1 + .3 * Math.sin(w * 24) * Math.exp(-w * 6));
            inimQuanto = 2;
        } else if (t < BATE && t > ABRE - .06 && Math.hypot(e.getX() - e.xo, e.getZ() - e.zo) < .03 && lugar.dist(p) < 1.6) {
            // standing there, scared; whoever runs keeps their own legs
            double k = ei((t - BATE + .045) / .045);
            inim.pose(poseAlvo, tk(t));
            inim.poe(p.x, p.y, p.z, costas);
            inim.scale.set(mx(1, .22, k), mx(1, 1.12, k), mx(1, 1.3, k));
            inimQuanto = 2;
        }
        V3 cab = p.clone().add(0, alto + .15, 0);
        if (t < BATE) {
            susto.pula(t - POSTO + .08, .42, cab.clone().add(0, .5, 0), .9);
        }
        for (int i = 0; poof < LONGE && !morreu && i < 3; i++) {
            double g = t * 4.2 + i * 2.094;
            estrelas[i].pula(t - poof - .25 - i * .05, 1.7, cab.clone().add(Math.cos(g) * .6, .1 + .06 * Math.sin(t * 7 + i), Math.sin(g) * .6), .36, Math.sin(t * 5 + i) * .3);
        }
    }

    @Override
    void camera(Lente c, double t) {
        double b = queda(t, BATE, 5, .04), j = queda(t, joga, 3, .06);
        c.d = (float) (4 - .5 * b + .5 * j);
        c.lado = 1.15f;
        c.alto = .35f;
        c.fov = (float) (70 - 6 * b + 6 * j);
        c.orb = .25f;
    }
}
