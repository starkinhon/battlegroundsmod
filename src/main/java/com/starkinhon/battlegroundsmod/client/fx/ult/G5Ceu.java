// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import com.starkinhon.battlegroundsmod.client.GearCamera;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Braco;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// One move of the Gear 5's Giant (forja/luffy-g5-kit gigante.js): a move like the others, five times the size, that also
// answers in the sky and in the ground (AtoGigante draws those from what it says here).
abstract class G5Ceu extends G5Golpe {
    static final double ALT = Subida.OLHO;
    static final float[] TERRA = {.80f, .68f, .50f}, TERRA_E = {.52f, .40f, .28f};
    // the cartoon lightning: clear blue inside, deep blue round it
    static final float[] AZUL = {.75f, 1.3f, 1.5f}, AZUL_F = {.05f, .5f, 1.3f};
    static final double NUNCA = 1e5;

    // The ground lifting in a ring from c at t: how high, how wide, from which radius, how fast, how it dies and shakes,
    // the ring of light on it (how far, how long, how strong), and between which radii the real ground is read for it.
    record Ola(double t, V3 c, double alto, double largo, double raio, double vel, double morre, double balanca, double luz, double dura, double forca, int de, int ate) {
        // a step, a hit: the page's pisa
        static Ola passo(double t, V3 c, double alto, double largo) {
            return new Ola(t, c, alto, largo, .8, 22, 3, 12, 22, .7, Math.min(.2, alto * .2), 0, 30);
        }
    }

    // it is his own client
    final boolean eu;

    G5Ceu(int dono, int alvo, Vec3 pes, Vec3 dir, double ini, double now) {
        super(dono, alvo, pes, dir, ini, now);
        eu = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == dono;
    }

    // What the sky and the volumes are this frame (the scene's own names, as the page's uniforms).
    abstract void ceu(AtoGigante a);

    // until when, in the page's time
    abstract double fimCeu();

    // The newest wave on the ground that already started, or null.
    abstract Ola ola(double t);

    // Its volume goes over the pieces that don't write depth (the storm hides him); false = under them.
    boolean nuvemPorCima() {
        return true;
    }

    // about where it all happens, for who is far away
    Vec3 centro() {
        return ancora.add(0, 10, 0);
    }

    static Ola nova(double t, Ola... l) {
        Ola a = null;
        for (Ola o : l) {
            if (t > o.t && (a == null || o.t > a.t)) {
                a = o;
            }
        }
        return a;
    }

    @Override
    double longe() {
        return 420;
    }

    @Override
    float perto() {
        return 9;
    }

    // his size, squashed or stretched
    void cresce(double k, double s) {
        double l = 1 / Math.sqrt(s);
        luffy.scale.set(k * l, k * s, k * l);
    }

    // The page's camera is measured whole; the Gear's own has part of it already (GearCamera), as much as it is open right now.
    static void lente(Lente c, double d, double lado, double alto, double fov) {
        double[] tem = GearCamera.share();
        c.d = (float) (d - tem[0]);
        c.lado = (float) (lado - tem[1]);
        c.alto = (float) (alto - tem[2]);
        c.fov = (float) fov;
        c.orb = .15f;
    }

    // smoke that is born fast, grows and tears: w = seconds since it started
    static void fuma(Nuvem n, V3 p, double w, double tam, double alt, double dur) {
        double g = w > 0 ? tam * (.35 + .65 * eo(w / .35)) : 0;
        n.poe(p, g, g * alt, g, w > 0 ? su((w - .06) / dur) : 1);
    }

    // A whole rubber limb: hides the puppet's arm, goes through the points and puts the fist at the end of it.
    // gr(u) = how thick along it; comp = how long the fist is; preto, brilho = how black with haki and how lit the fist is;
    // hk = from where on the arm is black (2 = nowhere).
    record Estica(double fs, V3 cima, double comp, double preto, double brilho, double hk, DoubleUnaryOperator gr, double torce, double gira) {
        static Estica de(double fs) {
            return new Estica(fs, v(0, 1, 0), 1, 0, 0, 2, u -> Subida.GIGA, 0, 0);
        }
    }

    // gives back where the shoulder is
    V3 estica(G5Boneco.Parte parte, Braco b, Peca m, List<V3> meio, V3 fim, V3 dir, Estica o) {
        parte.visible = false;
        V3 om = luffy.naMao(parte, parte == luffy.armL ? .5 : -.5, 0, 0), d = dir.clone().norm();
        List<V3> pts = new ArrayList<>();
        pts.add(om);
        pts.addAll(meio);
        pts.add(fim.clone().mais(d, -o.fs * .42));
        b.faz(pts, o.gr, o.hk, o.torce);
        m.visible = true;
        m.pos.copy(fim);
        m.q.set(G5Pecas.rumo(d, o.cima));
        if (o.gira != 0) {
            m.q.rotateZ(o.gira);
        }
        m.scale.set(o.fs, o.fs, o.fs * o.comp);
        m.u.set("uHk", (float) o.preto).set("uBri", (float) o.brilho);
        return om;
    }

    static boolean q20(double t) {
        return (int) Math.floor(t * 20) % 3 != 2;
    }

    // The Conqueror's haki bursting out of a blow as big as he is: red and gold, w seconds after it.
    void rei(Fitas fi, V3 c, double w, double s, double r0, int n, V3 d, double piso, int id) {
        if (w < 0 || w > 1) {
            return;
        }
        int q = (int) Math.floor(t * 20);
        Sorte r = new Sorte(id * 7 + 3);
        fi.piso = piso;
        for (int i = 0; i < n; i++) {
            double a = i * 2.39996 + r.d() * .8, el = (r.d() - .24) * 1.35, l = (1.7 + 3.4 * r.d()) * s, vida = .4 + .36 * r.d(), nasce = r.d() * .07, gr = (.10 + .08 * r.d()) * s;
            float[] cor = r.d() < .55 ? G5Pecas.VERM : G5Pecas.OURO;
            double u = (w - nasce) / vida;
            if (u < 0 || u > 1) {
                continue;
            }
            V3 out = v(Math.cos(a) * Math.cos(el), Math.sin(el), Math.sin(a) * Math.cos(el)).mais(d, .5).norm();
            V3 x = c.clone().mais(out, r0 + l * .85 * su((u - .5) / .5)), y = c.clone().mais(out, r0 + l * eo(u / .24));
            x.y = Math.max(piso + .08, x.y);
            y.y = Math.max(piso + .08, y.y);
            Sorte b = new Sorte(id + i * 131 + q * 977);
            if (x.dist(y) > .2) {
                fi.raio(x, y, gr * (1 - .5 * u), .72 + .28 * b.d(), cor, .3, .26, 0, b);
            }
        }
        fi.piso = -1e9;
    }
}
