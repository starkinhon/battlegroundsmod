// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.LINEAR;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.S;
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
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Foguete;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+Z: Dawn Rocket (golpes/dawn_rocket.js). He grabs what is on both sides (it stretches with him), pulls himself back,
// the goggles come down out of his hair, and he shoots himself. The fist goes into the belly and comes out behind stretched.
final class G5Rocket extends G5Golpe {
    private static final double INI = .7, PEGA = INI + Foguete.PEGA / 20.0, OCULOS = INI + Foguete.OCULOS / 20.0, LANCA = INI + Foguete.LANCA / 20.0, NUNCA = 1e5;

    private final Foguete f;
    // the page's times: the blow, the fist all the way in, he lets go, he lands, the target lands
    private double bate = NUNCA, fundo = NUNCA, larga = NUNCA, chao = NUNCA, cai = NUNCA, perde = NUNCA, fimT = NUNCA;
    private int pego = -1;
    private List<Chave> pose, dele;

    // what each hand holds: left, right
    private final V3[] garra = new V3[2], puxao = new V3[2];
    private final G5Blocos[] casa = new G5Blocos[2];
    private final Braco[] br;
    private final Peca[] maos;
    private final Peca punho, oculos, barriga;
    private final Fitas fitas = P.new Fitas();
    private final Onda sai = P.new Onda(.27, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}), acerto = P.new Onda(.73),
            costas = P.new Onda(.47, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1});
    private final Clarao clarao = P.new Clarao(131);
    private static final float[] PO = {.80f, .68f, .50f}, PO_E = {.52f, .40f, .28f};
    private final Nuvem poLanca = P.new Nuvem(9.1, PO, PO_E), boca = P.new Nuvem(9.7), poCai = P.new Nuvem(10.3, PO, PO_E);
    private final Carta boing = P.palavra(G5Pecas.BOING), kapow = P.palavra(G5Pecas.KAPOW), boing2 = P.palavra(G5Pecas.BOING2), wham = P.palavra(G5Pecas.WHAM),
            susto = P.rabisco(G5Pecas.SUSTO), brilho = P.rabisco(G5Pecas.BRILHO);
    private final Carta[] estrelas = {P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA), P.rabisco(G5Pecas.ESTRELA)};

    // the walls he goes through
    private record Parede(int i, double t, V3 p, V3 d) {
    }

    private final List<Parede> paredes = new ArrayList<>();
    private final Onda[] aneis = new Onda[4];

    G5Rocket(int dono, int alvo, Vec3 pes, Vec3 dir, double tras, double now) {
        super(dono, alvo, pes, dir, INI, now);
        f = new Foguete(new V3(), v(0, 0, 1), tras);
        G5Pecas.Pele pele = G5Cena.pele(dono);
        br = new Braco[] {P.new Braco(pele, false, true), P.new Braco(pele, true, true)};
        maos = new Peca[] {P.mao(pele, true), P.mao(pele, true)};
        punho = P.mao(pele, true);
        punho.u.set("uHk", 1).set("uBri", .5f);
        oculos = oculos();
        barriga = P.new Peca("g5_barriga", G5Pecas.forma("barriga", G5Rocket::barrigaG), UltGl.SOLIDA, 0, false);
        for (int i = 0; i < 4; i++) {
            aneis[i] = P.new Onda(.13 + .25 * i, new float[] {1.1f, 1.05f, .95f}, new float[] {.9f, .7f, .5f});
        }
        luzAlc = 7;
        luzBr = .5f;
        luzCor = new float[] {1, .72f, .34f};
        agarra(0, 1);
        agarra(1, -1);
        poses();
    }

    // ---------- the poses ----------

    private static Chave puxa(double t) {
        return K(t).fr(-2.8, 0, 6).fl(2.8, 0, 7.4);
    }

    private static Chave voo(double t) {
        return K(t).hip(0, 12, 0).fr(-2.4, 13, -10).fl(2.6, 11.4, -10.4).cy(0).lean(78).R(-.08, 0, 1).L(.5, -.2, -1).hp(-58);
    }

    private static Chave dobra(double t) {
        return K(t).hip(0, 11, 3).fr(-3.4, 4, -9).fl(3.4, 5, -9).lean(74).R(-.4, -.1, -1).L(.4, -.1, -1).hp(40);
    }

    private static Chave alto(double t) {
        return K(t).hip(0, 11.6, 0).fr(-3, 0, 0).fl(3, 0, 1);
    }

    private void poses() {
        double lanca = tk(LANCA);
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(2).hip(0, 10.4, 1).fr(-3, 0, -3).fl(3, 0, 3).lean(12).R(-.65, .2, .8).L(.6, .2, .8).hp(-6).ease(IN),
                K(tk(PEGA)).hip(0, 10.4, 1).fr(-3, 0, -3).fl(3, 0, 3).lean(12).R(-.65, .2, .8).L(.6, .2, .8).hp(-6).ease(LINEAR),
                puxa(tk(PEGA) + 3).hip(0, 9.4, -2).lean(-24).R(-.5, .3, .9).L(.45, .3, .9).hp(6),
                puxa(tk(OCULOS) + 2).hip(0, 8.4, -3).lean(-36).R(-.42, .36, .9).L(.38, .36, .9).hp(22),
                puxa(lanca - 2).hip(0, 7.8, -3.4).lean(-40).R(-.4, .38, .9).L(.36, .38, .9).hp(30),
                puxa(lanca).hip(0, 7.6, -3.6).lean(-42).R(-.4, .38, .9).L(.36, .38, .9).hp(32).ease(LINEAR), voo(lanca + 1.6).ease(IN)));
        double solta = larga < NUNCA ? larga : perde < NUNCA ? perde + .12 : ini + 6;
        k.add(voo(tk(solta)).lean(74).ease(LINEAR));
        if (chao < NUNCA) {
            double c = tk(chao), p = tk(cai < NUNCA ? Math.max(cai, chao) : chao);
            k.add(K(tk(solta) + 4).hip(0, 12, 0).fr(-3, 4, 1).fl(3, 6, 3).lean(-10).R(-.7, .7, .1).L(.7, .7, .1).hp(0).ease(OUT));
            k.add(K(Math.max(tk(solta) + 4.1, c)).hip(0, 10.8, 0).fr(-3.2, 0, -1).fl(3.2, 0, 2).lean(4).R(-.8, .1, .3).L(.8, .1, .3).ease(IN));
            k.add(K(c + 2).hip(0, 8, 0).fr(-3.4, 0, -1).fl(3.4, 0, 2).lean(16).R(-.8, -.3, .3).L(.8, -.3, .3).hp(-8).ease(OUT));
            k.add(alto(p + 6).lean(-6).tilt(6).R(-.05, .72, .55).L(.5, -.85, -.1).hp(2));
            k.add(alto(p + 11).lean(-8).tilt(6).R(-.05, .95, .4).L(.5, -.85, -.1).hp(6));
            k.add(alto(p + 19).hip(0, 11.4, 0).lean(-12).tilt(-4).R(-.6, -.7, .2).L(.6, -.7, .2).hp(6));
            k.add(parado(tk(fimT) - 1));
        }
        pose = G5Boneco.fill(k);
        if (bate < NUNCA) {
            double b = tk(bate), l = tk(larga), q = tk(cai);
            dele = G5Boneco.fill(parado(0), K(b).hip(0, 11, -1).fr(-3, 0, -2).fl(3, 0, 2).lean(-8).R(-.7, .6, .6).L(.7, .6, .6).hp(6), dobra(b + .7).lean(40).ease(IN),
                    dobra(tk(fundo)).ease(OUT), dobra(l).lean(80).ease(LINEAR),
                    K(l + 3).hip(0, 12, 0).fr(-3.4, 12, 9).fl(3.4, 14, 8).lean(-60).R(-.7, .4, .7).L(.7, .5, .7).hp(10).ease(OUT),
                    K(l + 11).hip(0, 12, 0).fr(-3, 14, 7).fl(3, 11, 10).lean(-100).R(-.8, .2, -.4).L(.8, .4, -.2).hp(20),
                    K(q).hip(0, 4, 0).fr(-3, 7, 9).fl(3, 9, 8).lean(-96).R(-.95, .1, .2).L(.95, .1, .2).hp(0),
                    K(q + 4).hip(0, 2.6, 0).fr(-3, 0, 10.4).fl(3.4, 0, 10.2).lean(-90).R(-.95, -.1, .2).L(.95, -.1, .2).hp(0).ease(OUT), new Tomba(9999).ease(LINEAR));
        }
    }

    // ---------- what the server tells ----------

    @Override
    void rastro(int i, V3 p, V3 dir) {
        int ate = (i - Foguete.LANCA) * Foguete.PASSOS;
        if (chao == NUNCA && (f.trilha.isEmpty() || ate > f.passos())) {
            f.anda(p, dir.clone().norm(), ate - f.passos());
        }
    }

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        double k = tk(quando);
        switch (qual) {
            case LuffyG5.PAREDE -> paredes.add(new Parede((int) n, quando, p, v(dir.x, 0, dir.z).norm()));
            case LuffyG5.BATE, LuffyG5.PERDE -> {
                f.anda(p, dir.clone().norm(), Math.max(1, (int) Math.round((k - Foguete.LANCA) * Foguete.PASSOS) - f.passos()));
                if (qual == LuffyG5.BATE) {
                    bate = quando;
                    pego = (int) n;
                } else {
                    perde = quando;
                }
            }
            case LuffyG5.LUGAR -> {
                if (bate < NUNCA) {
                    f.bateu(tk(bate), p, n, dir);
                    fundo = bate + .1;
                    larga = em(f.larga);
                    cai = larga + 1.05;
                } else {
                    f.perdeu(tk(perde), p, dir);
                }
                chao = em(f.chao);
                fimT = (cai < NUNCA ? Math.max(cai, chao) : chao) + 1.6;
                poses();
            }
            default -> {
            }
        }
    }

    @Override
    G5Boneco corpo(int id) {
        return id == (bate < NUNCA ? pego : alvo) ? inim : null;
    }

    @Override
    int quanto(int id) {
        return bate < NUNCA && id == pego ? inimQuanto : 0;
    }

    @Override
    boolean persegue(int id) {
        return id == alvo || id == pego;
    }

    @Override
    double fim() {
        return fimT == NUNCA ? ini + 5 : fimT;
    }

    @Override
    double livre() {
        return chao == NUNCA ? ini + 5 : chao;
    }

    @Override
    V3 leva(double tk) {
        return f.pes(tk);
    }

    // ---------- what his hands grab ----------

    // The nearest thing to where the page's houses stand on that side, or the ground itself.
    private void agarra(int i, int lado) {
        V3 quer = v(lado * 7, 2.7, 9), melhor = null;
        double nota = 1e9;
        for (int a = 12; a <= 78; a += 6) {
            for (double y = 1.6; y <= 3.6; y += 1) {
                double x = Math.sin(a * Math.PI / 180) * lado, z = Math.cos(a * Math.PI / 180);
                for (double s = 4; s < 14; s += .25) {
                    if (duro(lado + x * s, y, z * s)) {
                        V3 q = v(lado + x * (s - .2), y, z * (s - .2));
                        if (s > 4.5 && q.dist(quer) < nota) {
                            nota = q.dist(quer);
                            melhor = q;
                        }
                        break;
                    }
                }
            }
        }
        boolean terra = melhor == null;
        if (terra) {
            melhor = v(lado * 5.2, 0, 6.6);
            melhor.y = chao(melhor.x, 0, melhor.z) + .1;
        }
        double k = .35 + .65 * f.tras / Foguete.TRAS;
        garra[i] = melhor;
        puxao[i] = (terra ? v(-lado * .9, 1.5, -2.4) : lado > 0 ? v(-1.1, .1, -3.4) : v(1.6, .1, -3.6)).vezes(k);
        // the blocks round it, that come along
        List<BlockPos> l = new ArrayList<>();
        BlockPos c = BlockPos.containing(fora(melhor));
        int r = terra ? 3 : 5;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
            if (p.distSqr(c) <= r * r + 1) {
                l.add(p.immutable());
            }
        }
        casa[i] = new G5Blocos(this, l, false);
        raio[i] = terra ? 1.7 : 2.6;
        solo[i] = terra ? -99 : chao(melhor.x, 0, melhor.z);
    }

    private final double[] raio = new double[2], solo = new double[2];

    // ---------- the pieces of its own ----------

    private Peca oculos() {
        Peca g = P.grupo();
        Peca[] ps = {P.liso("oculos_faixa", () -> new G5Pecas.Massa().caixa(9.5, 1.5, 9.5, .4, null).pronta(), .93, .94, 1), null, null, null, null, null, null};
        for (int i = 0; i < 2; i++) {
            double s = i * 2 - 1;
            ps[1 + i * 3] = P.liso("oculos_aro", () -> rolha(2.35, 2.15, 1.4), .93, .94, 1);
            ps[2 + i * 3] = P.liso("oculos_borda", () -> rolha(1.72, 1.72, .3), .10, .08, .12);
            ps[3 + i * 3] = P.liso("oculos_lente", () -> rolha(1.45, 1.45, .3), .30, .72, .95);
            ps[3 + i * 3].u.set("uBr2", 1);
            ps[1 + i * 3].pos.set(s * 2.2, 0, 5.1);
            ps[2 + i * 3].pos.set(s * 2.2, 0, 5.75);
            ps[3 + i * 3].pos.set(s * 2.2, 0, 5.9);
        }
        for (Peca p : ps) {
            p.pai = g;
        }
        return g;
    }

    // a short cylinder along z, r0 behind and r1 ahead
    private static UltGl.Mesh rolha(double r0, double r1, double h) {
        int n = 20, k = 0, q = 0;
        float[] p = new float[(n + 1) * 4 * 3 + 6], nm = new float[p.length];
        int[] ix = new int[n * 12];
        double[][] an = {{r0, -h / 2, 0}, {r1, h / 2, 0}, {r0, -h / 2, -1}, {r1, h / 2, 1}};
        for (double[] a : an) {
            for (int i = 0; i <= n; i++) {
                double g = i * 6.28318 / n, x = Math.cos(g), y = Math.sin(g);
                float[] at = {(float) (x * a[0]), (float) (y * a[0]), (float) a[1]}, no = a[2] == 0 ? new float[] {(float) x, (float) y, 0} : new float[] {0, 0, (float) a[2]};
                System.arraycopy(at, 0, p, k, 3);
                System.arraycopy(no, 0, nm, k, 3);
                k += 3;
            }
        }
        for (int s = 0; s < 2; s++, k += 3) {
            p[k + 2] = (float) (s == 0 ? -h / 2 : h / 2);
            nm[k + 2] = s == 0 ? -1 : 1;
        }
        int m = n + 1, c = m * 4;
        for (int i = 0; i < n; i++) {
            for (int e : new int[] {i, i + 1, i + m, i + 1, i + m + 1, i + m, c, i + 2 * m + 1, i + 2 * m, c + 1, i + 3 * m, i + 3 * m + 1}) {
                ix[q++] = e;
            }
        }
        return new UltGl.Mesh(ix).data(0, 3, p).data(1, 3, nm);
    }

    // along it and round it: the shader makes the shape
    private static UltGl.Mesh barrigaG() {
        int n = 40, k = 0, q = 0;
        float[] p = new float[(n + 1) * (n + 1) * 3];
        int[] ix = new int[n * n * 6];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++, k++) {
                p[k * 3] = i / (float) n;
                p[k * 3 + 1] = j / (float) n * 6.28318f;
                if (i < n && j < n) {
                    for (int e : new int[] {k, k + n + 1, k + 1, k + 1, k + n + 1, k + n + 2}) {
                        ix[q++] = e;
                    }
                }
            }
        }
        return new UltGl.Mesh(ix).data(0, 3, p);
    }

    // ---------- the frame ----------

    @Override
    void quadro(double t) {
        boolean ok = bate < NUNCA && larga < NUNCA;
        double ate = ok ? larga : perde < NUNCA ? perde + .1 : NUNCA, tq = tk(t);
        boolean voa = t > LANCA + .03 && t < ate;
        fitas.zera();
        V3 pes = f.pes(tq), D = f.em(Math.min(tq, Math.min(f.bate, f.perde))).d();
        luffy.pose(pose, tq);
        double giro = t < LANCA ? 0 : t < Math.min(bate, perde) ? Math.atan2(D.x, D.z) : Math.atan2(f.rumo.x, f.rumo.z);
        if (t < LANCA) {
            // his arms shake at the end of the pull
            pes.z += .05 * Math.sin(t * 110) * su((t - LANCA + .25) / .1);
        }
        luffy.poe(pes.x, pes.y, pes.z, giro);
        luffy.amassa(1 + mola(INI, -.12, 20, 6) + mola(chao, -.24, 26, 6));
        if (voa) {
            // lying along the way he goes, spinning about it
            double w = (Math.min(t, Math.min(bate, perde)) - LANCA) * 24, sobe = t < Math.min(bate, perde) ? Math.asin(cl(D.y, -1, 1)) : 0;
            V3 lado = v(D.z, 0, -D.x).norm(), c = v(0, 1.1, 0);
            Quaterniond q = new Quaterniond().setAngleAxis(w, D.x, D.y, D.z).mul(new Quaterniond().setAngleAxis(-sobe, lado.x, lado.y, lado.z));
            luffy.pos.add(c.clone().sub(c.clone().gira(q)));
            luffy.q.premul(q);
        }
        oculosDele(t);
        boolean estica = t > INI + .05 && t < LANCA + .16;
        luffy.armL.visible = !estica;
        luffy.armR.visible = !estica && !(t > LANCA && t < ate);
        puxando(t, estica);
        alvoDoGolpe(t, ok);
        soco(t, ok, ate, estica, D);
        vento(t, ok ? bate : perde < NUNCA ? perde + .1 : NUNCA);
        for (Onda o : aneis) {
            o.visible = false;
        }
        for (Parede p : paredes) {
            double w = t - p.t;
            aneis[p.i % 4].poe(p.p, p.d, 1 + (2.6 + .5 * (p.i % 4)) * eo(w / .3), .8, w > 0 && P.cam.dist(p.p) > 3.5 ? w / .34 : -1);
            treme(p.t, p.p, 1);
            if (p.i == 0) {
                wham.pula(w, .7, p.p.clone().add(0, 5, 0), 3.2, -.08);
            }
        }
        V3 de = f.inicio();
        double w0 = t - LANCA;
        sai.poe(de.clone().add(0, .25, 2), f.trilha.isEmpty() ? v(0, 0, 1) : f.trilha.get(0).d(), .7 + 2.6 * eo((w0 - .03) / .3), .7, (w0 - .03) / .34);
        poeira(poLanca, de.clone().add(0, -1, -.4), w0, 1, .5, 1.4, .5, .25, .6, .35, .05, .5);
        boing.pula(w0, .5, de.clone().add(-2.4, 2.25, 1), 1.6, .12);
        treme(LANCA, de, .46);
        if (chao < NUNCA) {
            double wk = t - (ok ? cai : chao);
            V3 onde = ok ? alvoDele() : pes;
            poeira(poCai, onde.clone().add(0, .1, 0), wk, .8, .25, .8, .4, .15, .4, .3, .05, .4);
            treme(ok ? cai : chao, onde, .35);
        }
        if (ok) {
            double q = t - bate, wb = t - larga;
            acerto.poe(f.noAlvo(1.4, .1), f.rumo.clone().vezes(-1), .9 + 3.6 * eo(q / .4), 1.2, q / .44);
            V3 c = f.noAlvo(1.4, 5);
            costas.poe(c, f.rumo, .5 + 2 * eo((t - fundo) / .3), .6, P.cam.dist(c) > 4.5 ? (t - fundo) / .32 : -1);
            clarao.poe(f.noAlvo(1.4, -.7), .85, q / .2);
            poeira(boca, f.noAlvo(1.4, .4), wb - .04, .4, .4, .5, .3, .3, .3, .3, .02, .34);
            V3 lado = v(f.rumo.z, 0, -f.rumo.x);
            kapow.pula(q - .03, .7, f.noAlvo(4, 0).mais(lado, -2.2), 2.2, .1);
            boing2.pula(wb - .05, .5, f.noAlvo(3.2, 2).mais(lado, 2), 1.4, -.12);
            treme(bate, f.alvo, 1.4);
            treme(larga, f.alvo, .55);
            luz.copy(f.noAlvo(1.4, 0));
            luzF = q > 0 ? (float) (.4 * Math.exp(-q * 7)) : 0;
        } else {
            luzF = 0;
        }
        if (alvo >= 0) {
            susto.pula(w0 - .02, .26, alvoPes().add(0, alvoAlto() + .7, 0), 1);
        }
        brilho.pula(t - OCULOS - .3, .3, luffy.naMao(luffy.head, 4.4, 6.5, 7), .5);
        fitas.manda();
    }

    // grows from a0 to a0 + a (and the same up and along), then falls apart
    private static void poeira(Nuvem n, V3 p, double w, double ax, double ay, double az, double x0, double y0, double z0, double cresce, double espera, double some) {
        double g = eo(w / cresce);
        n.poe(p, x0 + ax * g, y0 + ay * g, z0 + az * g, w > 0 ? su((w - espera) / some) : 1);
    }

    // They are born out of his hair, come down over his eyes, and go up again at the end.
    private void oculosDele(double t) {
        double nas = su((t - OCULOS) / .1) * (1 - su((t - fim() + .45) / .25));
        double desce = elas((t - OCULOS - .1) / .28, 1.5) * (1 - su((t - (cai < NUNCA ? Math.max(cai, chao) : chao) - .4) / .2));
        oculos.visible = nas > .01;
        oculos.pos.copy(luffy.naMao(luffy.head, 0, mx(8, 4.1, desce), mx(-.4, 0, desce)));
        oculos.q.set(luffy.q).mul(luffy.head.q).rotateX(mx(-.35, 0, desce));
        double s = S * Math.max(.01, nas * (1 + .12 * Math.sin((t - OCULOS) * 40) * Math.exp(-Math.max(0, t - OCULOS) * 8)));
        oculos.scale.set(s, s, s);
    }

    // Both arms out to what they grab, and it comes with him.
    private void puxando(double t, boolean estica) {
        double vai = eo((t - INI - .05) / (PEGA - INI - .05), 2), forca = Foguete.puxa(tk(t)), solto = t > LANCA ? Math.exp(-(t - LANCA) * 6) * Math.cos((t - LANCA) * 26) : 1;
        double pux = t > PEGA && t < LANCA + .25 ? forca * solto : 0;
        for (int i = 0; i < 2; i++) {
            int s = 1 - i * 2, k = i;
            V3 d = puxao[i].clone().vezes(pux), g = garra[i];
            if (pux > .02 && !casa[i].vazio()) {
                casa[i].molda(p -> {
                    double e = Math.exp(-(sq(p.x - g.x) + sq(p.y - g.y) + sq(p.z - g.z)) / sq(raio[k])) * cl((p.y - solo[k]) / 1.4);
                    p.mais(d, e);
                });
            }
            if (!estica) {
                continue;
            }
            V3 om = luffy.naMao(i == 0 ? luffy.armL : luffy.armR, s * .5, 0, 0);
            V3 fim = om.clone().lerp(g.clone().add(d).add(-s * .25, 0, -.2), vai * (1 - su((t - LANCA) / .12))), dir = fim.clone().sub(om).norm();
            double on = (t < LANCA ? .05 + .12 * (1 - vai) : .5) * Math.sin(t * 60), v = vai * (1 - su((t - LANCA) / .12));
            List<V3> l = new ArrayList<>(List.of(om));
            for (double u : new double[] {.33, .66}) {
                l.add(om.clone().lerp(fim, u).add(on * Math.sin(u * 6), on * Math.cos(u * 6) - .25 * Math.sin(u * 3.14) * (1 - forca), 0));
            }
            l.add(fim);
            br[i].faz(l, u -> mx(1, mx(1.05, .62, forca), Math.sin(u * 3.14)), 2, forca * 1.5);
            maos[i].visible = true;
            maos[i].pos.copy(fim);
            maos[i].q.set(rumo(dir));
            double e = mx(.27, .62, v);
            maos[i].scale.set(e, e, e);
            maos[i].u.set("uHk", 0);
        }
    }

    private static double sq(double x) {
        return x * x;
    }

    private V3 alvoDele() {
        LivingEntity e = entidade(pego) instanceof LivingEntity l ? l : null;
        return e == null ? f.alvo.clone() : dentro(e.getPosition(G5Cena.parcial));
    }

    // how far the fist sticks out behind them
    private double esticado(double t) {
        double w = t - larga;
        return t < larga ? 4.5 * eo((t - bate) / (fundo - bate), 2.2) + .12 * Math.sin(t * 120) * su((t - fundo) / .04)
                : 4.5 * (1 - su(w / .07)) + (w > .07 ? Math.exp(-(w - .07) * 9) * Math.max(0, Math.sin((w - .07) * 34)) : 0);
    }

    private void alvoDoGolpe(double t, boolean ok) {
        inimQuanto = 0;
        if (!ok || t < bate) {
            return;
        }
        double w = t - larga, a = su((t - bate) / .08);
        V3 p = w < 0 ? f.noAlvo(.25 * a, .55 * a) : alvoDele();
        inim.pose(dele, tk(t));
        inim.poe(p.x, p.y, p.z, Math.atan2(-f.rumo.x, -f.rumo.z));
        inim.amassa(w > 0 ? 1 + .2 * Math.sin(w * 26) * Math.exp(-w * 5) : 1);
        inimQuanto = w < 1.6 ? 2 : 0;
        double l = esticado(t);
        if (t < larga + .3 && l > .06 && entidade(pego) instanceof LivingEntity e
                && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> r
                && r.getModel() instanceof net.minecraft.client.model.HumanoidModel<?>) {
            Quaterniond b = new Quaterniond(inim.q).mul(inim.body.q);
            barriga.textura = pele(e);
            barriga.visible = true;
            barriga.pos.copy(inim.naMao(inim.body, 0, -6.5, -1.6));
            barriga.q.set(rumo(w < .08 ? f.rumo : v(0, 0, -1).gira(b), v(0, 1, 0).gira(b)));
            barriga.u.set("uL", (float) l).set("uTr", (float) t);
        }
        for (int i = 0; i < 3; i++) {
            double g = t * 4.2 + i * 2.094;
            estrelas[i].pula(t - cai - .15 - i * .05, 1.2, inim.naMao(inim.head, 0, 4, 0).add(Math.cos(g) * .6, .75 + .06 * Math.sin(t * 7 + i), Math.sin(g) * .6), .36, Math.sin(t * 5 + i) * .3);
        }
    }

    private static net.minecraft.resources.ResourceLocation pele(LivingEntity e) {
        return e instanceof AbstractClientPlayer p ? p.getSkin().texture() : Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
    }

    // The fist ahead of him in the flight; in the blow it goes inside the belly.
    private void soco(double t, boolean ok, double ate, boolean estica, V3 D) {
        double cres = su((t - LANCA) / .12) * (1 - su((t - ate - .02) / .14));
        if (cres <= .02) {
            return;
        }
        double dentro = ok ? su((t - bate) / (fundo - bate)) * (1 - su((t - larga + .02) / .1)) : 0, s = mx(.27, 1.02, cres) * (1 - .22 * dentro);
        V3 om = luffy.naMao(luffy.armR, -.5, 0, 0), p = om.clone().mais(D, mx(.75, 1.35, cres) + 4.4 * dentro);
        punho.visible = true;
        if (barriga.visible) {
            double l = esticado(t);
            p.copy(barriga.pos).mais(f.rumo, Math.max(-.6, l - .75));
            punho.visible = l < .6;
        }
        punho.pos.copy(p);
        punho.scale.set(s, s, s * 1.15);
        punho.q.set(rumo(D));
        if (t > LANCA + .16 && !estica) {
            br[1].faz(List.of(om, om.clone().lerp(p, .5), p.clone().mais(D, -s * .5)), u -> 1 + .4 * u * u, .35);
        }
    }

    // the wind along the way he came
    private void vento(double t, double fv) {
        if (t <= LANCA || t >= fv + .12 || f.trilha.size() < 2) {
            return;
        }
        Sorte r = new Sorte(23);
        double some = 1 - su((t - fv) / .12);
        for (int i = 0; i < 14; i++) {
            double a = r.d() * 6.283, l = .7 + r.d() * 1.3, du = .05 + r.d() * .1, at = r.d() * .025, w = .05 + r.d() * .05, wa = 0;
            V3 de = null;
            for (int j = 0; j <= 6; j++) {
                Foguete.No q = f.em(tk(Math.max(LANCA, Math.min(t, fv) - at - du * (1 - j / 6.0))));
                V3 x = v(q.d().z, 0, -q.d().x).norm(), y = q.d().clone().cross(x), p = q.p().clone().mais(x, Math.cos(a) * l).mais(y, Math.sin(a) * l * .8);
                p.y = Math.max(q.p().y - 1, p.y);
                double wb = w * Math.sin(3.1 * j / 6);
                if (de != null && de.dist(p) > .01) {
                    fitas.trecho(de, p, wa, wb, .85 * some, .85 * some, G5Pecas.BRANCO, true);
                }
                de = p;
                wa = wb;
            }
        }
    }

    @Override
    void camera(Lente c, double t) {
        double q = su((t - PEGA) / .5) * (1 - su((t - LANCA) / .2)), l = queda(t, LANCA, 4, .05), b = queda(t, bate, 5, .04);
        c.d = (float) (4 + 1.6 * q - .4 * b + 1.1 * l);
        c.lado = (float) (1.15 + .4 * q);
        c.alto = (float) (.3 + .5 * q);
        c.fov = (float) (70 - 5 * q + 14 * l - 6 * b);
        c.orb = .25f;
    }
}
