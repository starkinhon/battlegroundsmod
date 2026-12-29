// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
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
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Quica;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

// Shift+C: Okaeshi, "right back at you" (golpes/okaeshi.js). The ground comes up like a sheet, swallows the blow, stretches
// to his belly and spits it back; he bounces off the walls like a pinball and lands sitting on whoever threw it.
final class G5Okaeshi extends G5Golpe {
    private static final double INI = .7, SOBE = INI + .1, NUNCA = 1e5, Z0 = 2, FUNDO = 6;

    // the page's times: the blow sinks in, goes back and lands, once the server has told
    private double pega = NUNCA, solta = NUNCA, bate = NUNCA, desce = NUNCA, errou = NUNCA;
    private int quem = -1;
    private V3 onde = v(0, 0, 10), dele = v(0, 0, 10), d = v(0, 0, 1);
    private final V3[] parede = new V3[2], normal = new V3[2];
    private V3 fica;
    private Quica quica;
    private G5Blocos lencol, buraco;
    private List<Chave> pose = pose(), inimPose;
    private final Fitas fitas = P.new Fitas();
    private final Peca bola = P.new Peca("g5_bola", G5Pecas.forma("bola", () -> UltGl.sphere(48, 32)), UltGl.SOLIDA, 2, false);
    private static final float[] AR = {1.1f, 1.1f, 1.1f}, AR_E = {.75f, .82f, 1};
    private static final float[] PO = {.80f, .68f, .50f}, PO_E = {.52f, .40f, .28f}, RISCO = {1, .86f, .55f};
    private final Onda entra = P.new Onda(.33, AR, AR_E), sai = P.new Onda(.61), acerta = P.new Onda(.15, new float[] {1.3f, 1.12f, .8f}, new float[] {1.1f, .5f, .12f});
    private final Onda[] quicos = {P.new Onda(.5), P.new Onda(.9)};
    private final Clarao[] claroes = {P.new Clarao(91), P.new Clarao(97), P.new Clarao(101), P.new Clarao(103)};
    private final Nuvem fumo = P.new Nuvem(6.1), po = P.new Nuvem(8.3, PO, PO_E);
    private final Nuvem[] poQuico = {P.new Nuvem(2.9), P.new Nuvem(3.3)};
    private final Carta boing = P.palavra(G5Pecas.BOING), kaboom = P.palavra(G5Pecas.KABOOM), boing2 = P.palavra(G5Pecas.BOING2), wham = P.palavra(G5Pecas.WHAM), susto = P.rabisco(G5Pecas.SUSTO);
    private final Carta[] tontas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};

    G5Okaeshi(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, INI, now);
        bola.u.set("uS", .6f).set("uA", 1, .22f, .05f).set("uB", 1.5f, .72f, .14f);
        luzCor = new float[] {1, .62f, .2f};
        luzBr = .5f;
        luzAlc = 6;
        tece();
    }

    // The ground in front of him, as it is.
    private void tece() {
        List<BlockPos> l = new ArrayList<>();
        BlockPos c = BlockPos.containing(fora(v(0, 0, Z0 + FUNDO / 2)));
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                V3 p = dentro(new Vec3(c.getX() + x + .5, ancora.y, c.getZ() + z + .5));
                if (Math.abs(p.x) > 3.5 || p.z < Z0 || p.z > Z0 + FUNDO) {
                    continue;
                }
                double y = chao(p.x, 0, p.z);
                if (Math.abs(y) < 2.1) {
                    l.add(BlockPos.containing(fora(v(p.x, y - .5, p.z))));
                }
            }
        }
        lencol = new G5Blocos(this, l, true);
        buraco = G5Blocos.buraco(this, l);
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave pe(double t, double r, double l) {
        return K(t).fr(-3.6, 0, r).fl(3.6, 0, l);
    }

    private static Chave bolinha(double t) {
        return K(t).hip(0, 9, 0).fr(-2, 6, 4).fl(2, 6, 4).lean(40).R(-.3, -.5, .8).L(.3, -.5, .8).hp(-30);
    }

    private static Chave firme(double t) {
        return pe(t, -4, 2).hip(0, 10.6, -.6).lean(-10).R(-.34, 1, .5).L(.34, 1, .5).hp(8);
    }

    private List<Chave> pose() {
        List<Chave> k = new ArrayList<>(List.of(parado(0), K(1.8).hip(0, 6.6, 1).fr(-4.4, 0, -2).fl(4.4, 0, -1).lean(52).R(-.35, -1, .45).L(.35, -1, .45).hp(-34).ease(OUT)));
        double s = tq(pega);
        if (s > tq(SOBE) + 4) {
            k.add(pe(tq(SOBE) + 4, -4, 2).hip(0, 11, -1).lean(-18).R(-.3, 1, .4).L(.3, 1, .4).hp(14).ease(IN));
        }
        if (desce < NUNCA) {
            double q = tq(desce);
            k.add(firme(q));
            k.add(pe(q + 3, -2, 2).hip(0, 9.4, 1).lean(24).R(-.4, -.8, .6).L(.4, -.8, .6).hp(-10));
            k.add(parado(q + 9));
            return G5Boneco.fill(k);
        }
        if (pega >= NUNCA) {
            k.add(firme(tq(SOBE) + 9));
            k.add(firme(9999));
            return G5Boneco.fill(k);
        }
        double q = tq(solta);
        if (s > tq(SOBE) + 5) {
            k.add(firme(s - .4));
        }
        k.add(pe(Math.max(s + 3.4, 5), -4, 2).hip(0, 9.6, -3.4).lean(-44).R(-.8, .7, .3).L(.8, .7, .3).hp(30).ease(OUT));
        k.add(pe(q - .4, -4, 2).hip(0, 9.2, -3.6).lean(-50).R(-.85, .6, .3).L(.85, .6, .3).hp(34).ease(LINEAR));
        k.add(pe(q + 1.2, -4, 2).hip(0, 10.4, 2).lean(26).R(-.3, .1, 1).L(.3, .1, 1).hp(-14).ease(IN));
        if (quica == null) {
            k.add(pe(q + 7, -3, 2).hip(0, 11.4, .6).lean(8).R(-.3, .2, 1).L(.3, .2, 1).hp(0).ease(OUT));
            k.add(parado(q + 16));
            return G5Boneco.fill(k);
        }
        double b = tq(bate);
        k.add(K(b).hip(0, 7.4, 0).fr(-3, 0, -1).fl(3, 0, 1).lean(24).R(-.6, -.6, -.6).L(.6, -.6, -.6).hp(-14));
        k.add(bolinha(b + 2).ease(OUT));
        k.add(bolinha(b + Quica.Q2 + 2).ease(LINEAR));
        k.add(K(b + Quica.SENTA - 1).hip(0, 9, 0).fr(-3.4, 7.4, 9.6).fl(3.4, 7.4, 9.6).lean(-14).R(-.7, .8, .1).L(.7, .8, .1).hp(10));
        k.add(K(b + Quica.LARGA).hip(0, 8.6, 0).fr(-3.6, 6.8, 9.8).fl(3.6, 6.8, 9.8).lean(-4).R(-.8, .5, .2).L(.8, .5, .2).hp(0).ease(LINEAR));
        k.add(K(b + Quica.LARGA + 4).hip(0, 12, 0).fr(-3, 3, -2).fl(3, 4, 2).lean(6).R(-.7, .6, .2).L(.7, .6, .2).hp(0).ease(OUT));
        double c = b + Quica.CHAO;
        k.add(K(c).hip(0, 11, 0).fr(-3.4, 0, -1).fl(3.4, 0, 1).lean(0).R(-.8, .1, .3).L(.8, .1, .3).ease(IN));
        k.add(K(c + 2).hip(0, 8, 0).fr(-3.6, 0, -1).fl(3.6, 0, 1).lean(18).R(-.8, -.2, .3).L(.8, -.2, .3).hp(-8).ease(OUT));
        // a bow: "okaeshi!"
        k.add(K(c + 8).hip(0, 11.8, 0).fr(-3, 0, 0).fl(3, 0, .6).lean(30).R(-.25, -1, .3).L(.25, -1, .3).hp(20));
        k.add(K(c + 15).hip(0, 11.8, 0).fr(-3, 0, 0).fl(3, 0, .6).lean(32).R(-.25, -1, .3).L(.25, -1, .3).hp(22));
        k.add(K(c + 21).hip(0, 11.6, 0).fr(-3, 0, 0).fl(3, 0, .6).lean(-8).R(-.5, -.8, .1).L(.5, -.8, .1).hp(4));
        k.add(parado(c + 33));
        return G5Boneco.fill(k);
    }

    // who threw it, from when it comes back (ticks since then)
    private static final List<Chave> DELE = G5Boneco.fill(parado(0), K(.6).hip(0, 10.6, -2).fr(-3.4, 2, 2).fl(3.4, 1, 3).lean(-36).R(-1, .4, .4).L(1, .4, .4).hp(24).ease(IN),
            K(5).hip(1.6, 10.8, 0).fr(-3.4, 0, -1).fl(3.4, 0, 1).lean(-6).tilt(15).R(-.9, .1, .3).L(.7, -.5, .3).hp(10),
            K(10).hip(-1.6, 10.8, 0).fr(-3.4, 0, -1).fl(3.4, 0, 1).lean(4).tilt(-15).R(-.7, -.5, .3).L(.9, .1, .3).hp(-4),
            K(Quica.SENTA - 1.4).hip(0, 11.2, 0).fr(-3, 0, -1).fl(3, 0, 1).lean(-4).tilt(4).R(-.6, -.6, .3).L(.6, -.6, .3).hp(34),
            K(Quica.SENTA).hip(0, 11.6, 0).fr(-3, 0, 0).fl(3, 0, 0).R(-1, .05, 0).L(1, .05, 0).hp(0).ease(LINEAR),
            K(Quica.CHAO).hip(0, 11.6, 0).fr(-3, 0, 0).fl(3, 0, 0).R(-1, .05, 0).L(1, .05, 0), K(9999).hip(0, 11.4, 0).fr(-3, 0, 0).fl(3, 0, 0).lean(6).R(-1, -.2, 0).L(1, -.2, 0).hp(-8).ease(LINEAR));

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        switch (qual) {
            case LuffyG5.JOGA -> {
                quem = (int) n;
                dele = p;
                pega = quando;
                solta = pega + 7 / 20.0;
                bate = pega + 11 / 20.0;
                V3 q = p.clone().y(0);
                d = q.len2() < .01 ? v(0, 0, 1) : q.norm();
                pose = pose();
            }
            case LuffyG5.PAREDE -> {
                parede[(int) n - 1] = p;
                normal[(int) n - 1] = dir.clone().norm();
            }
            case LuffyG5.LUGAR -> fica = p;
            case LuffyG5.BATE -> {
                onde = p;
                bate = quando;
                V3 q = p.clone().y(0);
                d = q.len2() < .01 ? d : q.norm();
                if (fica != null && parede[1] != null) {
                    quica = new Quica(v(0, 0, 0), parede[0], parede[1], onde, fica);
                    pose = pose();
                }
                inimPose = DELE;
            }
            case LuffyG5.PERDE -> {
                if (n > .5) {
                    errou = quando;
                } else {
                    desce = quando;
                    pose = pose();
                }
            }
            default -> {
            }
        }
    }

    @Override
    G5Boneco corpo(int id) {
        return id == quem ? inim : null;
    }

    @Override
    int quanto(int id) {
        return id == quem ? inimQuanto : 0;
    }

    @Override
    boolean persegue(int id) {
        return id == quem || quem < 0 && id == alvo;
    }

    private double senta() {
        return quica == null ? NUNCA : bate + Quica.SENTA / 20;
    }

    private double chaoEm() {
        return quica == null ? NUNCA : bate + Quica.CHAO / 20;
    }

    @Override
    double fim() {
        return desce < NUNCA ? desce + .6 : errou < NUNCA ? errou + .8 : quica != null ? chaoEm() + 1.7 : inimPose != null ? bate + 1.7 : INI + 5;
    }

    // he has to see who he is waiting for through the sheet
    @Override
    float perto() {
        return 6;
    }

    @Override
    double livre() {
        return desce < NUNCA ? desce + .3 : quica != null ? bate + 31 / 20.0 : pega < NUNCA ? bate + .3 : INI + 36 / 20.0;
    }

    @Override
    V3 leva(double tk) {
        return quica == null ? null : quica.em(tk - tq(bate));
    }

    // ---------- the frame ----------

    private double ergue(double t) {
        if (t < SOBE) {
            return 0;
        }
        double up = elas((t - SOBE) / .3, 1.2);
        return t > desce ? up * (1 - su((t - desce) / .28)) : t < solta ? up : t < solta + .2 ? 1 - ei((t - solta) / .2, 1.5) : 0;
    }

    private double barriga(double t) {
        return t < pega ? 0 : t < solta ? 2.75 * eo((t - pega) / .26, 2.4) + .06 * Math.sin(t * 90) * su((t - pega - .2) / .1)
                : 2.75 * (1 - su((t - solta) / .05)) - 1.3 * Math.sin(cl((t - solta) / .16) * 3.14);
    }

    // the row s blocks up the sheet: where it is and how it leans
    private static double[] curva(double s, double up) {
        double y = -.5, z = Z0, a = 0;
        for (int i = 0; i < 12; i++) {
            a = up * 1.86 * su(s * (i + .5) / 12 / 3.2 + .12);
            y += Math.sin(a) * s / 12;
            z += Math.cos(a) * s / 12;
        }
        return new double[] {y, z, a};
    }

    private void lencol(double t) {
        if (t < SOBE || t > solta + .62 || t > desce + .28 || lencol.vazio()) {
            return;
        }
        double up = ergue(t), ba = barriga(t), ass = t - solta - .2;
        double[][] fila = new double[33][];
        for (int i = 0; i < 33; i++) {
            fila[i] = curva(i * (FUNDO + 1) / 32 - .5, up);
        }
        lencol.molda(p -> {
            double s = p.z - Z0, f = cl((s + .5) / (FUNDO + 1), 0, .9999) * 32, k = f % 1;
            double[] m = fila[(int) f], n = fila[(int) f + 1];
            double y = mx(m[0], n[0], k), z = mx(m[1], n[1], k), a = mx(m[2], n[2], k), dy = y - 2.1, g = Math.exp(-(p.x * p.x + dy * dy) / 3.6);
            double h = (p.y + .5) * (1 + .13 * g * Math.max(0, ba));
            double on = ass > 0 ? .22 * Math.exp(-ass * 7) * Math.sin(s * .55 - ass * 24) * Math.sin(cl(s / FUNDO) * 3.14) : 0;
            p.set(p.x - p.x * .04 * g * ba, y + Math.cos(a) * h + on + ba * g * .12, z - Math.sin(a) * h - Math.sin(a) * ba * g);
        });
        buraco.peca.visible = up > .04 && !buraco.vazio();
    }

    @Override
    void quadro(double t) {
        fitas.zera();
        double q = (t - bate) * 20;
        boolean quicando = quica != null && q > 0;
        V3 p = quicando ? quica.em(q) : v(0, 0, 0);
        double vira = Math.atan2(d.x, d.z) * su((t - solta + .1) / .15), senta = senta(), chao = chaoEm();
        luffy.pose(pose, tq(t));
        double s = 1 + mola(INI, -.14, 20, 6) + mola(solta, .16, 28, 7) + mola(chao, -.24, 26, 6);
        boolean voa = quicando && q < Quica.SENTA - 1.6;
        if (quicando) {
            for (double w : new double[] {Quica.Q1, Quica.Q2}) {
                double x = Math.abs(q - w - .4) / 20;
                if (x < .07) {
                    s = .55 + 6 * x;
                }
            }
            if (q > Quica.SENTA && q < Quica.LARGA) {
                s = .62 + .3 * su((t - senta) / .16);
            }
        }
        if (voa) {
            double w = q < Quica.Q1 ? q * 1.3 : q < Quica.Q2 ? 7 - (q - Quica.Q1) * 1.5 : -1 + (q - Quica.Q2) * 1.3, g = q < Quica.Q1 ? .5 : q < Quica.Q2 ? -1.1 : .9;
            luffy.poe(p.x, p.y + .5 - .8 * s, p.z, 0);
            luffy.tomba(new Quaterniond().rotationY(g + vira).rotateX(w), .8 * s);
        } else {
            luffy.poe(p.x, p.y, p.z, vira);
        }
        luffy.amassa(s);

        lencol(t);
        oGolpe(t);
        boolean bateu = inimPose != null;
        double w0 = t - pega, w1 = bateu ? t - bate : -1, w2 = t - senta, ws = t - solta - .04;
        entra.poe(v(0, 2, 4.4), v(0, 0, 1), .8 + 2.4 * eo(w0 / .3), .6, w0 / .34);
        sai.poe(v(0, 2, 0).mais(d, 4), d, 1.2 + 2.8 * eo(ws / .3), .9, ws / .32);
        boing.pula(t - solta + .02, .6, v(-3.4, 4.6, 3), 1.8, .12);
        treme(SOBE, v(0, 0, 3), .3);
        treme(pega, v(0, 0, 3), .6);
        if (bateu) {
            V3 meio = dele.clone().add(0, 1.4, 0);
            claroes[0].poe(meio.clone().mais(d, -.3), 1.2, w1 / .22);
            acerta.poe(meio, d.clone().add(0, .25, 0).norm(), .8 + 3.8 * eo(w1 / .4), 1.3, w1 / .44);
            double g = eo(w1 / .3);
            fumo.poe(meio.clone().mais(d, .2), .6 + 1.5 * g, .6 + 1.3 * g, .6 + 1.4 * g, w1 > 0 ? su((w1 - .03) / .34) : 1);
            kaboom.pula(w1 - .02, .55, dele.clone().add(d.z * 2.6, 3.8, -d.x * 2.6), 1.9, -.08);
            treme(bate, dele, 1.2);
        }
        if (quica != null) {
            for (int i = 0; i < 2; i++) {
                double w = (q - (i == 0 ? Quica.Q1 : Quica.Q2)) / 20, e = .4 + .8 * eo(w / .25);
                V3 n = normal[i], c = parede[i].clone().mais(n, -.45 * (1 - n.y)).add(0, .5 * (1 - n.y) + .1, 0);
                quicos[i].poe(c, n, .5 + 1.5 * eo(w / .26), .4, w / .28);
                claroes[2 + i].poe(c, .55 + .15 * i, w / .15);
                poQuico[i].poe(c, mx(e, .25, Math.abs(n.x)), mx(e, .25, n.y), mx(e, .25, Math.abs(n.z)), w > 0 ? su(w / .34) : 1);
                treme(bate + (i == 0 ? Quica.Q1 : Quica.Q2) / 20, parede[i], .35);
            }
            boing2.pula((q - Quica.Q1) / 20, .42, parede[0].clone().mais(normal[0], 1.3).add(0, 1.9, 0), 1.2, .15);
            claroes[1].poe(onde.clone().add(0, .5, 0), 1, w2 / .2);
            double g = eo(w2 / .4);
            po.poe(onde.clone().add(0, .12, 0), .8 + 2 * g, .2 + .35 * g, .8 + 2 * g, w2 > 0 ? su((w2 - .06) / .46) : 1);
            wham.pula(w2 - .02, .6, onde.clone().add(-d.z * 2.4, 3.3, d.x * 2.4), 1.9, .08);
            treme(senta, onde, 1.25);
            if (q > 1 && q < Quica.SENTA) {
                V3 a = p.clone().add(0, .5, 0);
                for (int i = 1; i <= 9; i++) {
                    double x = q - i * .36;
                    if (x < 0 || q > Quica.Q1 && x < Quica.Q1 && q < Quica.Q2 || q > Quica.Q2 && x < Quica.Q2) {
                        break;
                    }
                    V3 b = quica.em(x).add(0, .5, 0);
                    fitas.trecho(b, a, .34 * (1 - i / 9.0), .34 * (1 - (i - 1) / 9.0), .5 * (1 - i / 9.0), .5 * (1 - (i - 1) / 9.0), G5Pecas.BRANCO, true);
                    a = b;
                }
            }
        }
        quemJogou(t, q);
        fitas.manda();
        luz.copy(w1 > 0 ? dele.clone().add(0, 1.4, 0) : bola.pos);
        luzF = (float) (w1 > 0 ? .5 * Math.exp(-w1 * 7) : bola.visible ? .3 : 0);
    }

    // what sank in, and goes back bigger
    private void oGolpe(double t) {
        V3 pano = v(0, 2.1, 3.7), p;
        double r, k;
        if (t < pega || t > Math.min(bate + (errou < NUNCA ? .35 : 0), 9999)) {
            return;
        }
        if (t < solta) {
            p = pano.clone().add(0, 0, -barriga(t) + .75);
            r = .35 + .8 * su((t - pega) / .3);
            k = .72;
        } else {
            V3 e = entidade(quem) == null ? dele : dentro(entidade(quem).getPosition(G5Cena.parcial));
            if (t < bate) {
                dele = e.clone();
            }
            p = pano.clone().lerp(dele.clone().add(0, 1.5, 0).mais(d, -.5), Math.min((t - solta) / (bate - solta), 2.5));
            r = 1.25;
            k = 1.45;
            for (int i = 0; i < 6; i++) {
                Sorte s = new Sorte(5 + i);
                double a = i * 1.047 + s.d(), w = r * (.6 + .5 * s.d()), L = 3 * (1 + s.d());
                V3 o = p.clone().add(d.z * Math.cos(a) * w, Math.sin(a) * w, -d.x * Math.cos(a) * w);
                fitas.risco(o.clone().mais(d, -L), o.clone().mais(d, -.2), .05 + .03 * s.d(), .75, RISCO);
            }
        }
        bola.visible = true;
        bola.pos.copy(p);
        bola.q.set(G5Pecas.rumo(t < solta ? v(0, 0, 1) : d));
        bola.scale.set(r / Math.sqrt(k), r / Math.sqrt(k), r * k);
    }

    private void quemJogou(double t, double q) {
        inimQuanto = 0;
        if (inimPose == null || q < 0) {
            return;
        }
        double w = t - bate;
        if (quica == null) {
            voa(w, v(0, 0, 0), 1 + .2 * Math.sin(w * 30) * Math.exp(-w * 6));
            return;
        }
        double w2 = t - senta(), w3 = t - bate - Quica.LARGA / 20;
        if (w3 > 1.05) {
            return;
        }
        V3 p = dele.clone().lerp(onde, eo(w / .3));
        p.y += 2.2 * Math.max(0, w * (.28 - w) * 6);
        if (w3 > .6) {
            // the game has them again
            var e = entidade(quem);
            p = e == null ? p : dentro(e.getPosition(G5Cena.parcial));
        }
        preso(p, v(0, p.y, 0), inimPose, q);
        if (w2 > -.01) {
            // a footstool, until they spring back up
            double k = su((w2 + .01) / .05), vo = w3 > .55 ? elas((w3 - .55) / .5, 2) : 0, tre = w3 > 0 && vo == 0 ? .05 * Math.sin(w3 * 40) * Math.exp(-w3 * 5) : 0;
            double sy = Math.max(.05, mx(mx(1, .09, k), 1, vo) + tre), sx = mx(mx(1, 1.75, k), 1, vo);
            inim.scale.set(sx, sy, sx);
        } else {
            inim.amassa(1 + .2 * Math.sin(w * 30) * Math.exp(-w * 6));
        }
        V3 cab = inim.naMao(inim.head, 0, 9, 0);
        susto.pula(w, .24, cab.clone().add(0, .5, 0), 1, 0);
        for (int i = 0; i < 3; i++) {
            boolean dep = w3 > 0;
            double g = t * 4.6 + i * 2.094;
            V3 c = dep ? v(p.x, Math.max(p.y + .7, cab.y + .2), p.z) : cab;
            tontas[i].pula((dep ? w3 - .1 : w - .24) - i * .04, dep ? .9 : .4, c.clone().add(Math.cos(g) * .62, .3 + .06 * Math.sin(t * 7 + i), Math.sin(g) * .62), .36, Math.sin(t * 5 + i) * .3);
        }
    }

    @Override
    void camera(Lente c, double t) {
        double k = su((t - SOBE) / .2) * (1 - su((t - Math.min(Math.min(desce, errou), quica != null ? chaoEm() - .1 : inimPose != null ? bate + .3 : NUNCA)) / .4)), b = queda(t, senta(), 5, .04);
        c.d = (float) (4 + 2.8 * k + .5 * b);
        c.lado = (float) (1.15 + .9 * k);
        c.alto = (float) (.3 + k);
        c.fov = (float) (70 + 5 * k);
        c.orb = .25f;
    }
}
