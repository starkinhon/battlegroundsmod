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
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.ALTO;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.ENTRA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.EST;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.GIGA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.INI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.LEV;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.PISA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.R1;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.R2;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.R3;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.SAI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.VAI;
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
import com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// B in the Gear 5: the Giant (golpes/gigante.js). He jumps and is lost in the clouds that close behind him; the sky goes dark
// and still; three bolts show the shape of him, each time somewhere else; then he shoves the clouds aside with his whole body
// and comes straight down, foot first, on whoever he chose, like somebody stepping on a cockroach.
//
// The page's frame starts at the key and, once he has chosen, moves to where the foot will land as on the page. In between,
// up over the clouds, he and the bolts are placed round where he really hangs, turned the way he is looking.
class G5Gigante extends G5Ceu {
    static final double RI = PISA + 2.15, P1 = RI + 1.05, P2 = P1 + .5, FIM = P2 + .5,
            // the target is unstuck from the ground
            DESGRUDA = INI + (Subida.PISOU + 37) / 20.0;
    static final double NUV = 92, GN = 30, HN = NUV / 2, Z0 = Subida.FICA, ALVO = Subida.ALVO, FR = 4.4;
    // each bolt: when, where behind him it lights up, how strong; and where he is standing
    private static final double[] TROV = {R1, R2, R3}, FORTE = {2.7, 2.9, 3.3};
    private static final V3[] ATRAS = {v(-9, 1, 0), v(9, -4, 0), v(-6, 5, 0)};
    private static final double[][] ONDE = {{-30, -96}, {30, -72}, {0, -44}};
    private static final List<Chave> POSE = pose(), CHATO = G5Boneco.fill(K(0).hip(0, 12, 0).fr(-5, 0, 0).fl(5, 0, 0).lean(0).R(-1, .2, 0).L(1, .2, 0).hp(0), new Tomba(99));

    final Subida sub;
    // how much lower than on the page everything of the sky is (a roof over him), and how much of its height is left
    private final double dy, ka;
    private boolean travou;
    private boolean disse;
    private Vec3 nuvem;
    private double giro, pisado = -1, visto = -1;
    private final double inicio;
    private double desceu, subiu;

    // this frame's
    double k, solo;
    private double luzZ;
    private V3 peG = new V3(), lampada = new V3();
    private final V3[] atras = {new V3(), new V3(), new V3()};

    final Braco perna;
    final Peca pe;
    final Fitas fi = P.new Fitas();
    private final Onda[] onN = new Onda[4];
    private final Onda onF = P.new Onda(.93, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f}), onE = P.new Onda(.33, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}),
            onP = P.new Onda(.71, new float[] {1.15f, 1.1f, 1}, new float[] {.8f, .66f, .45f}), onC = P.new Onda(.13, new float[] {1.1f, 1.1f, 1.1f}, new float[] {.75f, .82f, 1}),
            onG = P.new Onda(.49, new float[] {1.1f, 1.25f, 1.35f}, new float[] {.25f, .75f, 1.2f});
    private final Nuvem nuE = P.new Nuvem(4.4), nuC = P.new Nuvem(7.7, TERRA, TERRA_E);
    private final Clarao cla = P.new Clarao(201);
    private final Carta boing = P.palavra(G5Pecas.BOING), kaboom = P.palavra(G5Pecas.KABOOM), susto = P.rabisco(G5Pecas.SUSTO), anel = P.rabisco(G5Pecas.ANEL);

    G5Gigante(int dono, int alvo, Vec3 pes, Vec3 dir, double alto, double now) {
        this(dono, alvo, pes, dir, alto, INI, now);
    }

    // ini = the time of its page the scene starts at
    G5Gigante(int dono, int alvo, Vec3 pes, Vec3 dir, double alto, double ini, double now) {
        super(dono, alvo, pes, dir, ini, now);
        sub = new Subida(pes, dir, alto);
        dy = alto - ALTO;
        ka = alto / ALTO;
        nuvem = pes;
        G5Pecas.Pele pele = G5Cena.pele(dono);
        perna = P.new Braco(pele, true);
        pe = P.pe(pele);
        double[] sem = {.21, .57, .83, .42};
        for (int i = 0; i < 4; i++) {
            onN[i] = P.new Onda(sem[i], new float[] {.42f, .46f, .72f}, new float[] {.16f, .18f, .36f});
        }
        Entity e = entidade(alvo);
        inicio = e == null ? 30 : Math.max(8, e.position().subtract(pes).horizontalDistance());
        luzCor = AZUL;
    }

    // ---------- the poses ----------

    private static double tq(double t) {
        return tk(t, INI);
    }

    private static Chave passo(double q, int d) {
        return K(q).hip(0, 9.3, 0).fr(-3.4, 0, d * 7.4).fl(3.4, 0, -d * 7.4).lean(10).tilt(-5 * d).R(-.9, .15 - .3 * d, .3 - .5 * d).L(.9, .15 + .3 * d, .3 + .5 * d).hp(-14).ease(IN);
    }

    private static Chave meio(double q, int d) {
        return K(q).hip(0, 12, 0).fr(-3.4, d < 0 ? 0 : 7, d < 0 ? 0 : 3.4).fl(3.4, d < 0 ? 7 : 0, d < 0 ? 3.4 : 0).lean(-4).tilt(6 * d).R(-.8, .6, .3).L(.8, .6, .3).hp(2).ease(OUT);
    }

    private static List<Chave> pose() {
        List<Chave> k = new ArrayList<>(List.of(parado(0),
                K(tq(EST) - 1.6).hip(0, 5.4, -1).fr(-3.4, 0, -1).fl(3.4, 0, 1).lean(34).R(-.5, -.5, -.8).L(.5, -.5, -.8).hp(34).ease(OUT),
                K(tq(EST) - .3).hip(0, 5, -1).fr(-3.4, 0, -1).fl(3.4, 0, 1).lean(36).R(-.5, -.5, -.85).L(.5, -.5, -.85).hp(38).ease(LINEAR),
                K(tq(EST) + 2).hip(0, 12, 0).fr(-2, .2, -1).fl(2, .2, -1.6).lean(0).R(-.2, 1, 0).L(.2, 1, 0).hp(40).ease(OUT),
                K(tq(ENTRA) + 1).hip(0, 12, 0).fr(-2, .2, -1).fl(2, .2, -1.6).lean(0).R(-.2, 1, 0).L(.2, 1, 0).hp(40),
                K(tq(2.35)).hip(0, 12, 0).fr(-3.4, 5, 3.4).fl(3.4, 0, 0).lean(-6).tilt(4).R(-.8, .3, .1).L(.8, .3, .1).hp(-6),
                K(tq(R1) - 5).hip(0, 12, 0).fr(-3.4, 7, 3.4).fl(3.4, 0, 0).lean(-10).tilt(6).R(-.7, .8, .1).L(.7, .8, .1).hp(10)));
        k.add(passo(tq(R1), 1));
        k.add(meio(tq(R1) + 6, -1));
        k.add(K(tq(R2)).hip(0, 7.6, 0).fr(-6.4, 0, 1).fl(5.6, 5, 1).lean(-8).tilt(14).R(-.85, .75, .1).L(.9, -.35, .3).hp(-10).ease(IN));
        k.add(meio(tq(R2) + 6, 1));
        k.add(passo(tq(R3), 1));
        k.add(K(tq(SAI)).hip(0, 12, 0).fr(-3.4, 9, 6).fl(3.4, 4, -6).lean(6).tilt(6).R(-.8, .7, -.2).L(.8, .4, .2).hp(-10).ease(INOUT));
        k.add(K(tq(SAI) + 6).hip(0, 12, 0).fr(-3.4, 9, 6).fl(3.4, 6, -8).lean(-4).tilt(9).R(-1, .35, -.2).L(1, .5, 0).hp(-16).ease(OUT));
        k.add(K(tq(SAI) + 12).hip(0, 12, 0).fr(-3.4, 9, 6).fl(3.6, 6.6, -8).lean(-8).tilt(12).R(-.95, .15, -.5).L(.75, .85, .1).hp(-18).ease(INOUT));
        k.add(K(tq(PISA) + 1).hip(0, 9.6, 0).fr(-3.4, 0, 4).fl(4, 0, -4).lean(24).R(-.85, .1, -.5).L(.85, .25, -.4).hp(-26).ease(IN));
        k.add(K(tq(PISA) + 5).hip(0, 8.8, 0).fr(-3.4, 0, 4).fl(4, 0, -4).lean(30).R(-.8, -.4, -.3).L(.8, -.3, -.3).hp(-28).ease(OUT));
        for (int i = 0; i < 3; i++) {
            // grinds it in
            boolean m = i % 2 == 1;
            k.add(K(tq(PISA) + 17 + i * 3.2).hip(m ? .7 : -.7, 9, 0).fr(-3.4, 0, 4).fl(4, 0, -4).lean(28).tilt(m ? 5 : -5).R(-.7, -.6, .2).L(.7, -.6, .2).hp(-28).ease(INOUT));
        }
        k.add(K(tq(LEV)).hip(0, 9.4, 0).fr(-3.4, 0, 4).fl(4, 0, -4).lean(24).R(-.7, -.6, .2).L(.7, -.6, .2).hp(-28));
        // lifts the foot: got it?
        k.add(K(tq(LEV) + 6).hip(0, 11.6, 0).fr(-3.4, 5.4, 4.6).fl(3.4, 0, 0).lean(20).tilt(6).R(-.9, .1, .3).L(.9, .2, .3).hp(-30).ease(INOUT));
        k.add(K(tq(LEV) + 10).hip(0, 11.6, 0).fr(-3.4, 5, 4.4).fl(3.4, 0, 0).lean(22).tilt(6).R(-.9, .1, .3).L(.9, .2, .3).hp(-30));
        for (int i = 0; i < 5; i++) {
            boolean m = i % 2 == 1;
            k.add(K(tq(RI) + 4 + i * 3.6).hip(0, m ? 11.4 : 10.4, 0).fr(-3.6, 0, 0).fl(3.6, 0, .6).lean(m ? -22 : -10).R(.3, -.6, .5).L(-.3, -.6, .5).hp(m ? 24 : 10).ease(INOUT));
        }
        k.add(K(tq(P1) - 2.5).hip(0, 11.4, 0).fr(-3.4, 5.4, 3).fl(3, 0, 0).tilt(8).lean(-4).R(-.8, .4, .4).L(.8, -.2, .3).ease(INOUT));
        k.add(K(tq(P1)).hip(0, 10, 1).fr(-3.4, 0, 3).fl(3, 0, -2).lean(8).R(-.6, -.7, .3).L(.8, .3, .4).ease(IN));
        k.add(K(tq(P2) - 2.5).hip(0, 11.4, 1).fr(-3.4, 0, 1).fl(3.2, 5.4, 3).tilt(-8).lean(-4).R(-.8, -.2, .3).L(.8, .4, .4).ease(INOUT));
        k.add(K(tq(P2)).hip(0, 10, 1).fr(-3.4, 0, -2).fl(3.2, 0, 3).lean(8).R(-.8, .3, .4).L(.6, -.7, .3).ease(IN));
        k.add(parado(tq(FIM)));
        return G5Boneco.fill(k);
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.LUGAR) {
            if (n > 0 || !eu) {
                Vec3 onde = fora(p), rumo = dir.clone().giraY(yaw).mc();
                travou = n > 0;
                // (n past 2 = how deep the foot goes)
                sub.mira(onde, rumo, onde.y - Math.max(0, n - 2));
            }
            disse = true;
        } else if (qual == LuffyG5.BATE) {
            pisado = n;
        }
    }

    @Override
    G5Boneco corpo(int id) {
        return id == pisado ? inim : null;
    }

    @Override
    int quanto(int id) {
        return id == pisado ? inimQuanto : 0;
    }

    @Override
    boolean persegue(int id) {
        return id == pisado;
    }

    @Override
    double fim() {
        return FIM;
    }

    @Override
    double fimCeu() {
        return PISA + 3.4;
    }

    @Override
    double livre() {
        return INI + Subida.ANDA / 20.0;
    }

    @Override
    V3 leva(double tk) {
        return dentro(sub.onde(INI + tk / 20));
    }

    @Override
    Vec3 centro() {
        return t < SAI ? nuvem.add(0, 50, 0) : sub.alvo.add(0, 20, 0);
    }

    // his haki only runs round him once he is standing there
    @Override
    boolean ativo() {
        return super.ativo() && t > PISA + 1;
    }

    // ---------- his view ----------

    @Override
    void vista(LocalPlayer p, double t, float partial) {
        if (t < SAI && t > ENTRA) {
            G5Cena.olhaComACamera(p);
        }
        // from up there the fight is far below: his view comes down to it by itself, once, and back up behind the foot
        double a = su((t - EST) / .75), b = su((t - VAI) / .5);
        if (a > desceu) {
            G5Cena.inclina(p, (float) Math.toDegrees(Math.atan2(sub.alto + 8, Subida.RECUA * ka + inicio)), (float) ((a - desceu) / Math.max(.001, 1 - desceu)));
            desceu = a;
        }
        if (b > subiu) {
            G5Cena.inclina(p, 16, (float) ((b - subiu) / Math.max(.001, 1 - subiu)));
            subiu = b;
        }
    }

    @Override
    void arruma(double t) {
        double dt = visto < 0 ? 0 : cl(t - visto, 0, .2);
        visto = t;
        LocalPlayer p = Minecraft.getInstance().player;
        if (eu && !travou && t > ENTRA && p != null) {
            Vec3 o = Kaminari.aim(p.level(), p, sub.pes, p.getEyePosition(G5Cena.parcial), p.getViewVector(G5Cena.parcial), 260), d = o.subtract(sub.poleiro());
            d = new Vec3(d.x, 0, d.z);
            sub.mira(o, d.lengthSqr() < 9 ? sub.frente : d.normalize(), o.y);
            disse = true;
        }
        if (t >= SAI) {
            ancora = sub.base();
            yaw = Math.atan2(sub.rumo.x, sub.rumo.z);
            nuvem = ancora;
        } else if (t > ENTRA + .6) {
            // the storm gathers over whoever is chosen
            Vec3 b = sub.base();
            nuvem = nuvem.lerp(b, Math.max(1 - Math.exp(-dt * 1.6), su((t - R3) / .9)));
        }
        double quer = eu && p != null ? -Math.toRadians(p.getViewYRot(G5Cena.parcial)) : Math.atan2(sub.rumo.x, sub.rumo.z);
        double falta = Math.IEEEremainder(quer - yaw - giro, Math.PI * 2);
        giro += falta * (eu ? su((t - ENTRA) / .8) : 1 - Math.exp(-dt * 5));
    }

    // a place round where he hangs (+z = the way he looks; the page's heights), in the scene
    private V3 la(double x, double y, double z) {
        V3 p = dentro(sub.poleiro()), q = v(x, 0, z + 72).giraY(giro);
        return v(p.x + q.x, y + dy, p.z + q.z);
    }

    // flickers, goes out and comes back: two flashes and what is left of the glow
    private static double lampejo(double w) {
        return w < 0 ? 0 : w < .05 ? 1 : w < .1 ? .35 : w < .36 ? .9 : .9 * Math.exp(-(w - .36) * 9);
    }

    private static double anda(double t, int j) {
        double a = ONDE[0][j];
        a = mx(a, ONDE[1][j], su((t - R2 + .26) / .18));
        return mx(a, ONDE[2][j], su((t - R3 + .26) / .18));
    }

    private static double zN(double t) {
        return anda(t, 1);
    }

    private static double xN(double t) {
        return anda(t, 0) * su((t - ENTRA) / .8);
    }

    // Only the way down and the stomp are its own (the moon scene, G5Lua): no storm, no lightning on the way.
    boolean daLua() {
        return false;
    }

    // Where the foot starts from and the middle of its curve.
    V3[] desce() {
        return new V3[] {v(-2, 95 * ka, -18), v(-13, 52 * ka, 0)};
    }

    // What else a scene built on this one draws with the ribbons.
    void riscos() {
    }

    double tam(double t) {
        return t < EST ? 1 : t < SAI ? GN : t < PISA ? mx(24, 13, ei((t - VAI) / (PISA - VAI), 1.5)) : mx(13, GIGA, su((t - LEV) / .5));
    }

    // ---------- the frame ----------

    @Override
    void quadro(double t) {
        fi.zera();
        k = tam(t);
        solo = sub.solo - sub.alvo.y;
        boolean ceu = t > ENTRA + .06 && t < SAI, sai = t >= SAI && t < LEV + .36, sobe = t > EST && t <= ENTRA + .06;
        luzZ = 0;
        for (double q : TROV) {
            luzZ = Math.max(luzZ, lampejo(t - q));
        }
        if (t > SAI) {
            luzZ = 0;
        }
        luffy.pose(POSE, tq(t));
        double w = t - PISA, s = t < EST ? 1 - .3 * su((t - INI - .05) / .2) : sobe ? 1.9 - .5 * su((t - EST) / .4) : ceu ? 1
                : 1 + (w > 0 ? -.20 * Math.sin(w * 20) * Math.exp(-w * 6) : .10 * su((t - VAI) / .1)) + mola(P1, -.05, 22, 7) + mola(P2, -.05, 22, 7);
        cresce(sobe ? 1.25 : t < EST ? 1 : k, s);
        double y = 0;
        if (sobe) {
            y = NUV * ka * 1.15 * Math.pow((t - EST) / (ENTRA - EST), .8);
        }
        if (ceu) {
            V3 p = la(xN(t), NUV, zN(t));
            luffy.poe(p.x, p.y, p.z, giro * su((t - ENTRA) / .8));
        } else if (t >= SAI) {
            luffy.poe(0, solo, Z0, 0);
        } else {
            luffy.poe(0, y, 0, 0);
        }
        // in the dark there is nothing to see of him: only the lightning shows him (who is up there sees through the cloud)
        sumido = ceu && (eu ? t < ENTRA + .5 : luzZ < .10);
        sombra = ceu || t >= SAI && t < SAI + .1;
        luffy.legR.visible = !sai;
        if (sai) {
            pisao(t);
        }
        if (!daLua()) {
            raios(t, ceu);
        }
        vento(t, y, sobe);
        impacto(t);
        if (eu && t > ENTRA + .5 && t < PISA && disse) {
            marcaNoChao(t);
        }
        alvoDoGolpe(t);
        riscos();
        fi.manda();
    }

    // out of the cloud with his whole body: the foot goes ahead, the rest right behind it, nothing stretches
    private void pisao(double t) {
        double qd = Math.pow(cl((t - SAI) / (PISA - SAI)), 1.45), b = ei((t - VAI) / (PISA - VAI), 1.8), l = su((t - LEV) / .36), w = t - PISA;
        V3[] de = desce();
        V3 p0 = de[0], p1 = de[1], p2 = v(0, solo, ALVO);
        V3 f = p0.vezes((1 - qd) * (1 - qd)).mais(p1, 2 * qd * (1 - qd)).mais(p2, qd * qd);
        double roda = w > .85 && t < LEV ? .30 * Math.sin((w - .85) * 21) * su((LEV - t) / .1) : 0, ro = mx(-.95, 0, su(b * 1.15)), mole = w > 0 ? 1 - .34 * Math.sin(Math.min(w * 24, 3.14)) : 1.06;
        double fs = k * .44 * mx(1.32, 1.3, b), L = k * .0586 * 15;
        Quaterniond q = new Quaterniond().rotateY(roda).rotateX(ro);
        V3 torn = v(0, fs * .72 * mole, -fs * .40).gira(q).add(f);
        luffy.q.rotationXYZ(.62 * (1 - b), -.12 * (1 - b), -.16 * (1 - b));
        luffy.pos.set(0, 0, 0);
        V3 h0 = luffy.naMao(luffy.legR, 0, 0, 0);
        V3 ar = torn.clone().add(.66 * L, .50 * L, -.62 * L).sub(h0), ch = v(-h0.x, solo, ALVO - .30 * k);
        luffy.pos.copy(ar.lerp(ch, b).lerp(v(0, solo, Z0), l));
        V3 hip = luffy.naMao(luffy.legR, 0, 0, 0), pf = luffy.naMao(luffy.legR, 0, -11.4, 0), pc = luffy.naMao(luffy.legR, 0, -6, 0), tn = torn.clone().lerp(pf, l), fr = v(0, 0, 1).gira(luffy.q);
        V3 jo = hip.clone().lerp(tn, .5).mais(fr, .16 * L * (1 - .3 * b)).add(-.05 * L, .10 * L, 0).lerp(pc, l);
        fs = mx(fs, k * .25, l);
        perna.faz(List.of(hip, jo, tn), u -> k * mx(1, 1.32, u * (1 - b * .4) * (1 - l)), 2);
        perna.u.set("uBri", (float) (.3 * (1 - b)));
        pe.visible = true;
        pe.pos.copy(f.lerp(pf.add(0, -.04 * k, .08 * k), l));
        pe.q.set(q);
        pe.scale.set(fs / Math.sqrt(mole), fs * mole, fs / Math.sqrt(mole));
        // all the way down he stares at whoever is under the foot, as at a cockroach (Stark 2026-12-29)
        luffy.encara(v(0, 1, ALVO), 1 - su((w - .35) / .5));
    }

    private void raios(double t, boolean ceu) {
        peG = ceu ? la(xN(t), NUV + 28, zN(t)) : v(0, NUV + 28 + dy, Z0);
        V3 dv = peG.clone().sub(P.cam).y(0).norm();
        lampada = null;
        for (int i = 0; i < 3; i++) {
            V3 p = ATRAS[i];
            atras[i] = peG.clone().mais(dv, 60).add(-dv.z * p.x * 2, p.y * 2, dv.x * p.x * 2);
            if (lampada == null || lampejo(t - TROV[i]) > .02) {
                lampada = atras[i];
            }
        }
        if (t < SAI) {
            for (int i = 0; i < 3; i++) {
                double w = t - TROV[i];
                if (w < 0 || w > .3 || !q20(t)) {
                    continue;
                }
                double br = 1 - su((w - .1) / .2);
                Sorte r = new Sorte(i * 97 + (int) Math.floor(t * 20) * 13);
                int lado = i % 2 == 1 ? 1 : -1;
                V3 sx = v(-dv.z, 0, dv.x).vezes(lado), p = atras[i];
                fi.raioC(p.clone().mais(sx, 28).y(NUV + 90 + dy), p.clone().mais(sx, 58 + i * 12).y(i == 1 ? 2 : NUV - 4 + dy), .95, br, AZUL, AZUL_F, r);
                for (int j = 0; j < 3; j++) {
                    double a = r.d() * 6.283, l = 28 + r.d() * 28;
                    V3 pp = la(ONDE[i][0] + (i % 2 == 1 ? 3 : -3), NUV + 1, ONDE[i][1] + 13);
                    fi.raioC(pp, pp.clone().add(-dv.z * Math.cos(a) * l + dv.x * Math.abs(Math.sin(a)) * l, 1 + r.d() * 10, dv.x * Math.cos(a) * l + dv.z * Math.abs(Math.sin(a)) * l), .38, br, AZUL, AZUL_F, r);
                }
            }
        }
        if (t > SAI + .2 && t < VAI && q20(t)) {
            for (int i = 0; i < 3; i++) {
                Sorte r = new Sorte((int) Math.floor(t * 10) * 37 + i * 91);
                double a = r.d() * 6.283, l = 28 + r.d() * 12;
                fi.raioC(v(Math.cos(a) * l, NUV - 10 + dy, -6 + Math.sin(a) * l * .7), v(Math.cos(a + .5) * l * .75, (46 + r.d() * 16) * ka, Math.sin(a + .5) * l * .6), .42, .9, AZUL, AZUL_F, r);
            }
        }
        // the grin and the eyes lit up in the shadow
        if (ceu && t > R1 - .02 && luzZ > .10) {
            double br = Math.min(1, .25 + luzZ);
            float[] cr = {1.5f, 1.35f, 1.05f};
            for (int s = -1; s <= 1; s += 2) {
                fi.trecho(rosto(s * 2.7, 4.1), rosto(s * 1.3, 3.7), .62, .62, br, br, cr, true);
            }
            V3 a = rosto(-2.8, 2.5);
            for (int i = 1; i <= 10; i++) {
                double u = i / 10.0 * 2 - 1, q = u - .2;
                V3 b = rosto(u * 2.8, 1.1 + 1.5 * u * u);
                fi.trecho(a, b, .15 + .75 * (1 - q * q), .15 + .75 * (1 - u * u), br, br, cr, true);
                a = b;
            }
        }
    }

    private V3 rosto(double x, double y) {
        return luffy.naMao(luffy.head, x, y, FR);
    }

    private void vento(double t, double y, boolean sobe) {
        // the air turning round the hole his leg comes out of
        double w = t - SAI, al = su(w / .08) * (1 - su((t - VAI - .05) / .3));
        if (w > 0 && al > .01 && !daLua()) {
            for (int i = 0; i < 13; i++) {
                Sorte r = new Sorte(i * 43 + 11);
                double r0 = 29 + r.d() * 17, a0 = r.d() * 6.283 + 5 * eo(w / .4) + w * (1.6 + r.d() * 1.6), le = .7 + r.d() * 1.6, y0 = NUV - 32 + r.d() * 24 + dy, gr = .7 + r.d() * 1.1;
                V3 ant = null;
                for (int j = 0; j <= 12; j++) {
                    double u = j / 12.0, a = a0 - u * le, l = r0 * (.55 + .55 * eo(w / .4)) * (1 + .12 * u);
                    V3 b = v(Math.cos(a) * l, y0 + 4.8 * u, -1 + Math.sin(a) * l);
                    if (ant != null) {
                        fi.trecho(ant, b, gr * fio((j - 1) / 12.0), gr * fio(u), al * .8, al * .8, new float[] {.72f, .86f, 1.15f}, true);
                    }
                    ant = b;
                }
            }
        }
        if (t > VAI && t < PISA + .08) {
            for (int i = 0; i < 14; i++) {
                Sorte r = new Sorte(i * 61 + 19);
                double a = r.d() * 6.283, l = 8 + r.d() * 13, h = 66 * ka * (1 - cl((t - VAI) / (PISA - VAI))) + 4 + r.d() * 16;
                fi.risco(v(Math.cos(a) * l, h + 13 + r.d() * 16, 11 + Math.sin(a) * l), v(Math.cos(a) * l, h, 12 + Math.sin(a) * l), .25 + .25 * r.d(), .8);
            }
        }
        // the trail of the way up
        if (sobe || t > ENTRA && t < ENTRA + .25) {
            double f = 1 - su((t - ENTRA) / .25), top = Math.min(y > 0 ? y : NUV * ka, NUV * ka);
            for (int i = 0; i < 9; i++) {
                Sorte r = new Sorte(i * 31 + 7);
                double a = r.d() * 6.283, l = .4 + r.d() * 1.8, b = top - r.d() * 6;
                fi.risco(v(Math.cos(a) * l, Math.max(.2, b - 8 - r.d() * 14), Math.sin(a) * l), v(Math.cos(a) * l, Math.max(.4, b), Math.sin(a) * l), .10 + .12 * r.d(), f);
            }
        }
    }

    private static double fio(double q) {
        return Math.pow(Math.max(0, Math.sin(Math.PI * q)), .8);
    }

    private void impacto(double t) {
        V3 cima = v(0, 1, 0);
        double p = t - PISA, e = t - EST;
        if (t < SAI) {
            onE.poe(v(0, .5, 0), cima, .8 + 6 * eo(e / .4), 1, e / .42);
            fuma(nuE, v(0, .1, 0), e, 3, .4, .45);
            onN[0].poe(v(0, NUV - 6 + dy, 0), cima, 6 + 34 * eo((t - ENTRA) / .5), 2.4, (t - ENTRA) / .6);
            if (!eu) {
                for (int i = 0; i < 3; i++) {
                    double q = t - TROV[i];
                    onN[i + 1].poe(la(ONDE[i][0], NUV + 1.5, ONDE[i][1] + 13), cima, 21 + 32 * eo(q / .5), 2.4, q / .56);
                }
            }
            boing.pula(t - EST - .04, .5, v(-2.6, 3.4, 1), 1.7, .12);
            treme(EST, v(0, 0, 0), .16 * 3);
            treme(R1, v(0, 0, 0), .3);
            treme(R2, v(0, 0, 0), .4);
            treme(R3, v(0, 0, 0), .5);
            return;
        }
        cla.poe(v(0, 2, ALVO), 19, p / .22);
        onP.poe(v(0, 2, ALVO), cima, 12 + 78 * eo(p), 6, p / 1.1);
        onG.poe(v(0, 44 * ka, ALVO), cima, 16 + 80 * eo((p - .06) / .9), 3.5, (p - .06) / 1);
        onF.poe(v(0, 7, ALVO), cima, 9 + 42 * eo((p - .08) / .6), 14, (p - .08) / .6);
        double wp = t > P2 ? t - P2 : t - P1;
        V3 sola = v(t > P2 ? 1.6 : -1.6, solo + .1, Z0 + 1.4);
        if (saiu < 0) {
            fuma(nuC, sola, wp, 3, .3, .4);
            onC.poe(sola, cima, 1.4 + 5 * eo(wp / .4), .7, wp / .42);
            treme(P1, sola, .5);
            treme(P2, sola, .5);
        }
        kaboom.pula(p - .06, 1.2, v(17, 30, 9), 19, -.1);
        if (alvo >= 0 && temAlvo() && t < PISA) {
            susto.pula(t - SAI - .1, .5, alvoPes().add(0, alvoAlto() + .6, 0), 1.1);
        }
        treme(SAI + .06, v(0, 0, ALVO), .8);
        treme(PISA, v(0, 0, ALVO), 3.2);
        rei(fi, v(0, 2, ALVO), p, 7, 15, 18, v(0, 0, 0), .4, 7200);
        // the lightning that came with him runs along the ground and still falls round about
        double f = 1 - su((p - .5) / .8);
        Sorte r = new Sorte((int) Math.floor(t * 16) * 977 + 13);
        if (p > .03 && f > 0) {
            fi.chato = .3;
            for (int i = 0; i < 13; i++) {
                if (r.d() > f) {
                    continue;
                }
                double a = i * .4833 + r.d() * .4, r0 = 5 + r.d() * 12, r1 = Math.min(64, 18 + 80 * eo(p / .8, 2)) * (.6 + r.d() * .4);
                V3 x = noChao(a, r0), y = noChao(a + (r.d() - .5) * .5, r1);
                if (y.dist(P.cam) < 14 || x.dist(P.cam) < 14) {
                    continue;
                }
                fi.piso = Math.min(x.y, y.y);
                fi.raio(x, y, .55, f, i % 3 != 0 ? new float[] {.2f, .75f, 1.4f} : new float[] {.9f, 1.2f, 1.4f}, .32, .2, 0, r);
            }
            fi.chato = 1;
            fi.piso = -1e9;
        }
        for (int i = 0; i < 6; i++) {
            double q = p - .14 - i * .15;
            if (q < 0 || q > .16) {
                continue;
            }
            Sorte l = new Sorte(i * 131 + 7);
            double a = i * 2.4 + l.d(), ra = 20 + l.d() * 26;
            V3 b = noChao(a, ra);
            fi.raioC(v(b.x * .8 + 14 * (l.d() - .5), NUV + 6 + dy, b.z * .8), b, .8, 1 - su((q - .08) / .08), AZUL, AZUL_F, new Sorte(i * 131 + 7 + (int) Math.floor(q * 20)));
        }
    }

    private V3 noChao(double a, double r) {
        double x = Math.cos(a) * r, z = ALVO + Math.sin(a) * r;
        return v(x, chao(x, 6, z) + .6, z);
    }

    // where the foot is going to land, for who is choosing: the outline of the sandal
    private void marcaNoChao(double t) {
        V3 c = dentro(sub.alvo), d = vira(sub.rumo);
        double g = Math.atan2(d.x, d.z), fs = 7.4 * mx(1.25, 1, su((t - ENTRA - .5) / .4)), br = su((t - ENTRA - .5) / .3) * (travou ? 1 : .75 + .25 * Math.sin(t * 9));
        float[] cor = travou ? new float[] {1.4f, .35f, .2f} : new float[] {1.3f, 1.05f, .55f};
        for (int lado = -1; lado <= 1; lado += 2) {
            V3 a = null;
            for (int i = 0; i <= 22; i++) {
                V3 b = G5Pecas.naSola(lado, 0, i / 22.0).add(0, 0, -.15).vezes(fs).giraY(g).add(c).add(0, .5, 0);
                if (a != null) {
                    fi.trecho(a, b, .3, .3, br, br, cor, true);
                }
                a = b;
            }
        }
    }

    private void alvoDoGolpe(double t) {
        inimQuanto = 0;
        Entity e = entidade((int) pisado);
        if (e == null || t < PISA || !e.isAlive()) {
            return;
        }
        double wi = t - DESGRUDA;
        inim.pose(CHATO, 5);
        if (wi < 0) {
            // flat as paper in the bottom of the footprint
            double al = .12 + .5 * su((wi + .12) / .12);
            inim.pos.set(0, solo + .06 + .14 * al, ALVO - 1.1);
            inim.q.rotationY(Math.PI).rotateX(-Math.PI / 2);
            inim.scale.set(1.35, 1.2, al);
            inimQuanto = 2;
            anel.pula(t - RI, .3, v(0, 11 + solo, Z0), 3);
        } else if (wi < .5) {
            double al = elas(wi / .5, 1.5);
            V3 p = dentro(e.getPosition(G5Cena.parcial));
            inim.poe(p.x, p.y, p.z, Math.atan2(-p.x, Z0 - p.z));
            inim.scale.set(mx(1.35, 1, al), mx(.6, 1, al), mx(1.35, 1, al));
            inimQuanto = 2;
        }
    }

    // ---------- the sky ----------

    private float[] nuvemDe(V3 p) {
        Vec3 w = fora(p);
        return new float[] {(float) (w.x - nuvem.x) / 2, (float) (w.y - nuvem.y - dy) / 2, (float) (w.z - nuvem.z) / 2};
    }

    @Override
    void ceu(AtoGigante a) {
        if (t >= SAI) {
            a.centra(sub.alvo);
        }
        double p = t - PISA, forma = su((t - INI - .15) / 1.0) * a.cc, abre = p > 0 ? eo(p / 1.5, 2.2) : 0;
        Vector3f nu = a.rel(nuvem.add(0, dy, 0));
        a.volLiga = forma > .01 && abre < .985;
        a.passos = 96;
        boolean ceu = t > ENTRA + .06 && t < SAI;
        a.v.set("uNuvem0", nu.x, nu.y, nu.z).set("uVS", nu.x, nu.y + (float) NUV + 28, nu.z, 240).set("uPiso", nu.y + 36);
        a.v.set("uTe", (float) forma, (float) (2.6 * eo((t - INI) / 2.6, 2) + .1 * t), abre > 0 ? (float) (6 + 128 * abre) : 0, (float) (.5 * su((p - .1) / .6)));
        // he goes through the roof on the way up, and shoves it aside on the way down
        double wf = t - ENTRA + .06, wp = t - SAI;
        float[] f = nuvemDe(wp > 0 ? v(0, 0, -6) : v(0, 0, 0));
        a.v.set("uFu", f[0], f[2], (float) (wp > 0 ? 25 * eo(wp / .30, 2.4) : wf > 0 && t < SAI - .6 ? 11 * eo(wf / .18) * (1 - su((wf - .1) / .5)) : 0));
        a.v.set("uBo", (float) (15 * su((wp + .42) / .42)));
        float[] g = nuvemDe(peG);
        a.v.set("uG", g[0], g[1], g[2], ceu ? (float) (eu ? su((t - R1 + .5) / .3) : su(luzZ * 2.4)) : 0);
        Vec3 m = sub.alvo.subtract(nuvem);
        a.v.set("uMi", (float) m.x, (float) (m.y - dy), (float) m.z, eu ? (float) (su((t - ENTRA) / .4) * (1 - su(p / .3))) : 0);
        float[] rl = new float[12];
        for (int i = 0; i < 3; i++) {
            float[] o = nuvemDe(atras[i]);
            System.arraycopy(o, 0, rl, i * 4, 3);
            rl[i * 4 + 3] = t > SAI ? 0 : (float) (lampejo(t - TROV[i]) * FORTE[i]);
        }
        // in the silence only a weak glow runs inside the clouds; on the way out the light is behind him
        double quieto = su((t - ENTRA - .3) / .4) * (1 - su((t - R1 + .25) / .15)), paira = su((t - SAI) / .1) * (1 - su((t - VAI - .1) / .16));
        if (quieto > .01) {
            rl[0] = (float) (34 * Math.sin(t * 1.9 + 1));
            rl[1] = (float) HN + 12;
            rl[2] = (float) (-30 + 14 * Math.cos(t * 1.3));
            rl[3] = (float) (.30 * quieto * (.5 + .5 * Math.sin(t * 5.1)) * (.5 + .5 * Math.sin(t * 2.3 + 1)));
        }
        if (paira > .01) {
            float[] o = nuvemDe(v(0, 2 * (HN + 14) + dy, -40));
            System.arraycopy(o, 0, rl, 8, 3);
            rl[11] = (float) (1.5 * paira);
            lampada = v(8, 44 * ka, 22);
        }
        a.v.set("uRl", rl);
        a.vol2 = "vol_gigante2";
        a.vol2Liga = p > 0 && p < 2.1;
        if (a.vol2Liga) {
            Vector3f i = a.rel(sub.alvo);
            a.passos2 = 80;
            a.v2.set("uTb", (float) p).set("uVS", i.x, i.y + 12, i.z, 92).set("uPiso", i.y + (float) solo - 1).set("uImp0", i.x, i.y, i.z);
        }
        double esc = forma * (1 - su((p - .1) / 1.1));
        float n = (float) (1 + 2.4 * Math.max(luzZ, .35 * paira));
        a.v.set("uDark", (float) (.9 * esc)).set("uFogE", .09f * n, .10f * n, .20f * n).set("uAmb", .30f, .33f, .52f).set("uCorL", .38f, .78f, 1.15f).set("uNoite", .20f, .20f, .34f);
        a.poe("uBola", p > 0 ? v(0, 5, 12) : lampada);
        a.v.set("uAlc", p > 0 ? 58 : 110).set("uLuz", (float) (p > 0 ? .9 * Math.exp(-p * 3.2) : Math.max(.95 * luzZ, .8 * paira)));
        a.v.set("uVento", (float) ((t > EST && t <= ENTRA + .06 ? 1.6 : 0) + (ceu ? .35 : 0) + (p > 0 ? 3.6 * Math.exp(-p * 1.7) : 0)));
        double sm = su((t - SAI + .1) / (PISA - SAI)), mira = eu && !sumido ? .5 * su((t - ENTRA - .5) / .4) : 0;
        Vector3f s = a.rel(sub.alvo);
        a.v.set("uSomb", s.x, s.y + 90, s.z, (float) mx(mira > 0 ? 6 : 4, 10, sm)).set("uSombF", t < PISA + .02 ? (float) Math.max(mira, .9 * sm) : 0);
        Vector3f c = a.la(peG);
        a.v.set("uVulto", c.x, c.y - (t >= SAI ? 30 : 0), c.z, t > ENTRA && t < SAI + .22 ? 64 : 0).set("uVultoT", (float) mx(.10, 1, su((t - SAI) / .22)));
        luz.copy(p > 0 ? v(0, 5, 12) : lampada);
        luzF = a.v.get("uLuz");
        luzAlc = p > 0 ? 58 : 110;
    }

    @Override
    Ola ola(double t) {
        return nova(t, Ola.passo(EST, v(0, 0, 0), .3, 2), new Ola(PISA, v(0, 0, ALVO), 4, 6, 20, 44, 1.9, 0, 66, 1.2, .2, 18, 92),
                saiu < 0 ? Ola.passo(P1, v(-1.6, solo, Z0 + 1.4), .4, 2) : new Ola(NUNCA, v(0, 0, 0), 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1),
                saiu < 0 ? Ola.passo(P2, v(1.6, solo, Z0 + 1.4), .4, 2) : new Ola(NUNCA, v(0, 0, 0), 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1));
    }

    // ---------- the camera ----------

    // goes up with him, sits on the shadow's shoulder and comes down with the foot
    @Override
    void camera(Lente c, double t) {
        double s = su((t - EST) / .75), g = su((t - SAI + .1) / .4), d = su((t - VAI - .04) / .52), ex = su((t - PISA + .28) / .34) * (1 - su((t - PISA - 1.2) / .9)), w = t > PISA ? Math.exp(-(t - PISA) * 5) : 0;
        double longe = mx(mx(mx(4, 62, s), 50, g), 13.5, d) + 46 * ex, lado = mx(mx(mx(1.15, 24, s), 20, g), 5.6, d) + 5 * ex, alto = mx(mx(mx(.3, 6, s), 8, g), 2.6, d) + 34 * ex;
        lente(c, longe, lado, alto, 70 + 4 * s + 6 * w);
        LocalPlayer p = Minecraft.getInstance().player;
        double q = s * (1 - g);
        if (q <= 0 || p == null) {
            return;
        }
        // he aims far down, but the picture is his shadow over the clouds, seen from behind and a little above: the view
        // stays there and only the footprint goes where he looks
        double olha = p.getViewXRot(G5Cena.parcial), sobe = cl(olha - 36, -8, 27), a = Math.toRadians(olha), tras = -21 - zN(t), cima = 41;
        double d2 = tras * Math.cos(a) + cima * Math.sin(a), alto2 = cima * Math.cos(a) - tras * Math.sin(a);
        lente(c, mx(longe, d2, q), lado, mx(alto, alto2, q), 74);
        c.sobe = (float) (sobe * q);
    }
}
