// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.NrFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Veias;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Raiju Tsuiga (Z held): a hound that is nothing but lightning (Stark 2026-12-31: "o cachorro totalmente feito de raio"), every stroke a
// bolt with a job of its own: spine, snout, jaw, belly, ears, galloping legs, ribs, tail and the fur crackling back. Bolts caught in
// the furrow tie it to his hand; biting, it comes apart inside them and the shock stays running over the body.
final class AtoRaiju extends AtoKakashi {
    // half the size of a real one is not enough to be feared: the page's
    private static final float TAM = 1.53f;

    private record Passo(Vector3f p, float t) {
    }

    private final int cao, bola;
    private final Nucleo peito = nucleo(new Nucleo(.02f, .1f, 14)), mao = nucleo(new Nucleo()), golpe = nucleo(new Nucleo(.10f, .2f, 20));
    private final Fumo po = fumo(Fumo.terra(.5f));
    private final List<Passo> vala = new ArrayList<>();
    private float nasce = -1, morde = -1;
    private int alvo = -1;
    // the hound now: where, which way, its gallop, its mouth
    private final Vector3f onde = new Vector3f();
    private float dx, dz = 1, galope, chao;
    private boolean ha;
    private Vector3f onde0;

    AtoRaiju(int dono, Vec3 pos, Vec3 dir, int cao, int bola, double agora) {
        super(KakashiNet.RAIJU, dono, pos, dir, 77, agora);
        this.cao = cao;
        this.bola = bola;
        veias = new Veias(5200);
        chao = pe.y;
        dx = rx;
        dz = rz;
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KK_HOUND && id == cao || kind == SubNet.CHIDORI && id == bola || kind == SubNet.PARALYZE && alvo >= 0 && id == alvo;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            nasce = t;
            onde0 = rel(pos);
            onde.set(onde0);
            for (int i = 0, n = n(16); i < n; i++) {
                double a = i * 2.4 + r.d();
                po.um(t, mais(onde0, cos(a) * .9, .1, sin(a) * .9), KakashiPecas.v3(cos(a) * 3, .5 + r.d(), sin(a) * 3), t + .04f * r.f(), .6f + .5f * r.f(), .4f + .45f * r.f(), onde0.y + .03f);
            }
        } else if (fase == 2 && morde < 0) {
            morde = t;
            alvo = (int) b;
        }
    }

    @Override
    float fim() {
        return morde >= 0 ? morde + (alvo >= 0 ? 2.6f : 1.4f) : falou + (nasce < 0 ? 1.2f : 2.4f);
    }

    // a point of the hound: x to its side, y up, z ahead, in its own size
    private Vector3f w(double x, double y, double z, float s) {
        return KakashiPecas.v3(onde.x + (x * dz + z * dx) * s, onde.y + y * s, onde.z + (-x * dx + z * dz) * s);
    }

    private float s, solto, grosso, k;

    // y, z and x as the page writes a stroke of it
    private Vector3f f(double z, double y, double x) {
        return w(x, y, z, s);
    }

    private Vector3f f(double z, double y) {
        return w(0, y, z, s);
    }

    private void traco(int semente, double grossura, double abre, double per, double ponta, Vector3f... l) {
        for (int i = 0; i < l.length - 1; i++) {
            double ep = piso(t * 20 / per + h(semente, i) * 3);
            Jeito o = j(semente + i * 1.37 + (ep % 97) * .61, grossura * (.86 + .28 * h(semente + i, ep))).fixo().abre(abre).passo(.10).niv(4).galhos(0).ponta(i == l.length - 2 ? ponta : 1).agarra();
            veias.raio(t, l[i], l[i + 1], o);
        }
    }

    private static float ss(double a, double b, double x) {
        return su((float) ((x - a) / (b - a)));
    }

    private void desenhaCao(float g, float boca) {
        float so = solto, ab = .13f + .5f * so, bo = sin(g * 2) * .05f, st = sin(g) * .12f, w = .050f * k, ta = .12f * sin(g * 1.7), tx = .08f * sin(g * 2.3);
        grosso = w;
        Vector3f anca = f(-.6 - st * .5, .64 + bo), ombro = f(.45 + st * .5, .76 - bo), nariz = f(1.44, .98 + .05 * boca);
        traco(401, w * 1.5, ab * .8, 1.6, .9, anca, f(-.1, .74), ombro, f(.70, 1.02), f(.90, 1.22), f(1.13, 1.16), nariz);
        traco(421, w * 1.1, ab, 2.3, .9, anca, f(-.08, .66), f(.40, .64), f(.68, .80), f(.94, 1.02), f(1.16, 1.0), nariz);
        traco(441, w * 1.25, ab * .7, 1.6, .4, f(.94, .92), f(1.14, .86 - .10 * boca), f(1.36, .84 - .26 * boca));
        traco(451, w * 1.15, ab, 1.6, .9, f(.94, .92), f(.86, .70), f(.60, .42), f(.1, .44), f(-.3, .47 + bo), f(-.62, .52), anca);
        traco(471, w * 1.35, ab * 1.3, 1.6, .1, anca, f(-.84, .70 + ta * .5, tx * .5), f(-1.08, .80 + ta, tx), f(-1.36, .84 + ta, tx * 1.6));
        // the ribs: each leaps from back to belly somewhere else at every drawing
        for (int i = 0; i < 9; i++) {
            double ep = piso(t * 8 + h(i, 61) * 3), z = -.56 + .15 * i + .12 * h(i, ep, 62);
            int l = i % 2 == 1 ? 1 : -1;
            traco(481 + i * 7, w * .8, .2 + so * .4, 2.7, .9, f(z, .74), f(z + .05, .60, .19 * l), f(z + .12 * (h(i, ep, 63) - .3), .47, .04 * l));
        }
        for (int l = -1; l <= 1; l += 2) {
            double a = g + (l > 0 ? .6 : 0), b = g + Math.PI + (l > 0 ? .5 : 0);
            int q = 520 + l * 9;
            traco(q, w * .95, ab * .5, 1.6, .9, f(.80, 1.20, .09 * l), f(.76, 1.47, .17 * l), f(.97, 1.23, .12 * l));
            traco(q + 40, w * 1.15, ab, 1.6, .9, f(.45, .68, .12 * l), f(.5 + .25 * sin(a), .34 + .08 * cos(a), .16 * l), f(.55 + .47 * sin(a), Math.max(.03, .12 * cos(a) + .05), .16 * l),
                    f(.66 + .47 * sin(a), Math.max(.02, .12 * cos(a) + .03), .16 * l));
            traco(q + 80, w * 1.15, ab, 1.6, .9, f(-.55, .62, .12 * l), f(-.42 + .20 * sin(b), .40, .17 * l), f(-.68 + .32 * sin(b), .23 + .05 * cos(b), .17 * l),
                    f(-.60 + .44 * sin(b), Math.max(.03, .12 * cos(b) + .05), .17 * l), f(-.49 + .44 * sin(b), Math.max(.02, .12 * cos(b) + .03), .17 * l));
            traco(q + 120, w, .05, 5, .9, f(.95, 1.10, .13 * l), f(1.12, 1.08, .12 * l), f(1.38, .96, .05 * l));
        }
        // the fur: short crackles thrown back, tallest on the neck
        for (int i = 0, n = n(22); i < n; i++) {
            double ep = piso(t * (7 + 9 * h(i, 71)) + h(i, 72) * 4), u = h(i, ep, 73), nuca = ss(.35, .75, u) * ss(1.15, .8, u), z = -.62 + 1.55 * u, y = .72 + .36 * ss(.62, .95, u), L = (.10 + .15 * h(i, ep, 74) + .20 * nuca) * (1 + so);
            veias.raio(t, f(z, y, (h(i, ep, 75) - .5) * .18), f(z - L * 1.1, y + L * (.55 + .5 * h(i, ep, 76)), (h(i, ep, 77) - .5) * (.45 + so)),
                    j(700 + i * 3 + ep % 89, w * .62).fixo().abre(.3).passo(.09).niv(3).galhos(i % 3 != 0 ? 0 : 1).ponta(.1));
        }
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        veias.zera();
        LivingEntity e = eu(), dele = vivo(alvo);
        boolean sai = nasce >= 0;
        // before the hand hits the ground there is nothing to let go of
        float vivo = cortado() && !sai ? Math.max(0, 1 - th / .12f) : 1, dm = ticks(morde);
        NrFx.Fluxo o = NrFx.fluxo(SubNet.KK_HOUND, cao, UltCena.parcial());
        if (o != null) {
            ha = !o.fim();
            if (ha) {
                falou = t;
                onde.set(rel(o.pos()));
                galope = o.a();
                double l = Math.hypot(o.dir().x, o.dir().z);
                if (l > 1.0e-3) {
                    // turns as smoothly as it runs
                    float q = dt <= 0 ? 0 : 1 - exp(-dt * 22);
                    dx = mx(dx, (float) (o.dir().x / l), q);
                    dz = mx(dz, (float) (o.dir().z / l), q);
                    float n = (float) Math.max(1.0e-3, Math.hypot(dx, dz));
                    dx /= n;
                    dz /= n;
                }
                if (morde < 0 && (vala.isEmpty() || vala.get(vala.size() - 1).p().distance(onde) > .7f)) {
                    vala.add(new Passo(new Vector3f(onde), t));
                    for (int i = 0; i < n(2); i++) {
                        po.um(t, mais(onde, (r.d() - .5) * .8, .1, (r.d() - .5) * .8), KakashiPecas.v3(-dx * 1.5 + (r.d() - .5) * 2, .5 + .8 * r.d(), -dz * 1.5), t + .04f, .5f + .5f * r.f(), .25f + .4f * r.f(), onde.y + .03f);
                    }
                }
            }
        } else {
            ha = false;
        }
        Vector3f m = mao(-11.5f);
        if (e != null && !sai) {
            Vector3f p = rel(e.getPosition(UltCena.parcial()));
            chao = chao(p.x, p.z, p.y, 2.5f);
        }
        float tam = !sai ? 1 : 1.1f * (1 - su((t - nasce) / .3f));
        tam *= vivo;
        if (tam > .02f) {
            float fino = olhos() ? .55f : 1;
            for (int i = 0, n = n(8); i < n; i++) {
                double ep = piso(t * 20 / 3 + h(i, 2) * 3), a = i / (double) n * 6.283 + h(i, ep) * 1.6, L = .7 + 2.4 * h(i, ep, 1) * tam;
                veias.raio(t, m, KakashiPecas.v3(m.x + cos(a) * L, chao + .03, m.z + sin(a) * L), j(210 + i, .03 * tam * fino * (.6 + .8 * h(i, 3))).per(3).chao(chao).ponta(.35));
            }
        }
        boolean anda = ha && sai && dm < 13;
        solto = su((dm - 5) / 8);
        if (anda) {
            float nas = eo((t - nasce) / .16f, 3), so = solto, g = galope, boca = dm < 0 ? .45f + .25f * sin(t * 14) : dm < 2.4f ? su(dm / 2.4f) : 1 - su((dm - 2.4f) / 1.2f);
            s = TAM * mx(.35f, 1, nas);
            k = 1 - so;
            solto = Math.max(so, .4f * (1 - nas));
            desenhaCao(g, boca);
            peito.em(f(.30, .74), 2.1f * (1 - .5f * so), .80f * (1 - so) * (.92f + .14f * (float) (piso(t * 20) % 2)));
            s = TAM;
            double[][] patas = {{.16, .55 + .48 * sin(g), g}, {-.16, .55 + .48 * sin(g + .6), g + .6}, {.17, -.58 + .46 * sin(g + Math.PI), g + Math.PI}, {-.17, -.58 + .46 * sin(g + Math.PI + .5), g + Math.PI + .5}};
            for (int i = 0; i < 4; i++) {
                if (cos(patas[i][2]) > .15f || so > .3f) {
                    continue;
                }
                Vector3f a = f(patas[i][1], .05, patas[i][0]);
                double v = h(i, piso(t * 12)) * 6.28;
                for (int q = 0; q < 2; q++) {
                    veias.raio(t, a, mais(a, cos(v + q * 2.4) * (.5 + .7 * h(i, q)), 0, sin(v + q * 2.4) * (.5 + .7 * h(q, i))), j(230 + i * 3 + q, .024).galhos(1).per(2).chao(onde.y));
                }
            }
            for (int i = 0, n = n(6); i < n; i++) {
                double ep = piso(t * 9 + h(i)), z = -.7 + 1.5 * h(i, ep);
                veias.raio(t, f(z, .82, (h(i, ep, 2) - .5) * .2), f(z - .5 - .5 * h(i, ep, 5), 1.05 + .35 * h(i, ep, 4), (h(i, ep, 3) - .5) * .8), j(250 + i, .018 * (1 - so)).abre(.28).galhos(1).per(2).passo(.1));
            }
            if (dm < 4) {
                for (int i = 0; i < 2; i++) {
                    double ep = piso(t * 10);
                    veias.raio(t, f(-.6, .55), f(-2 - 1.2 * h(i, ep, 3), .03, (h(i, ep) - .5) * 1.2), j(260 + i, .04).galhos(3).per(2.4).chao(onde.y - .9));
                }
            }
        } else {
            peito.apaga();
        }
        // what stayed in the furrow, tying it to his hand
        for (int i = 2; i < vala.size(); i++) {
            Passo a = vala.get(i - 2), b = vala.get(i);
            float ui = t - b.t(), dura = .42f + .35f * h(i, 8);
            if (ui >= 0 && ui <= dura) {
                veias.raio(t, mais(a.p(), (h(i, 1) - .5) * .5, -.5 + .35 * h(i, 3), 0), mais(b.p(), (h(i, 2) - .5) * .5, -.4 + .5 * h(i, 4), 0), j(270 + i, .042 * (1 - ui / dura)).abre(.20).per(2 + 2 * h(i, 6)).chao(a.p().y - .9));
            }
        }
        Vector3f alma = dele != null ? meio(dele) : w(0, .7, 1.2, TAM);
        if (dm > 0 && dm < 42 && dele != null) {
            float f = dm < 26 ? 1 : 1 - (dm - 26) / 16;
            choque(dele, 300, n(6), f, .024f);
            float g = rel(dele.getPosition(UltCena.parcial())).y;
            for (int i = 0; i < 4; i++) {
                double ep = piso(t * 7 + h(i, 3) * 2), a = h(i, ep, 7) * 6.28;
                veias.raio(t, corpo(dele, cos(a) * 5, -8, sin(a) * 4), KakashiPecas.v3(alma.x + cos(a) * (1 + h(i, ep)), g + .03, alma.z + sin(a) * (1 + h(i, ep))), j(310 + i, .022 * f).per(2.6).chao(g));
            }
            if (dm < 7) {
                for (int i = 0; i < 9; i++) {
                    double a = i * 2.4, b = h(i, 3) * 2 - .8, L = 1.4 + 1.8 * h(i, 4);
                    veias.raio(t, alma, mais(alma, cos(a) * cos(b) * L, sin(b) * L, sin(a) * cos(b) * L), j(320 + i, .06 * (1 - dm / 7)).abre(.18).galhos(3).per(3).inteiro().chao(g));
                }
            }
        }
        mao.em(m, (.55f + .7f * tam) * (olhos() ? .42f : 1), tam > .02f ? 1 : 0);
        if (sai && t < nasce + .3f && dm < 0) {
            golpe.em(mais(onde0, 0, .3, 0), 2.2f, 1 - su((t - nasce) / .3f));
        } else {
            golpe.em(alma, 2.5f, dm > 0 && alvo >= 0 ? exp(-dm * .45f) : 0);
        }
        if (dm > 0 && alvo >= 0) {
            clareia(alma, Math.max(1.2f * exp(-dm * .2f), dm < 40 ? .28f + .12f * sin(t * 70) : 0), 4.5f);
        } else if (anda) {
            clareia(mais(onde, 0, 1, 0), .75f * (1 - solto), 4.2f);
        } else {
            clareia(new Vector3f(m.x, Math.max(m.y, chao + .5f), m.z), .62f * tam, 3.4f);
        }
        if (onde0 != null) {
            brasa(onde0, 1.25f, .5f, t - nasce, 1.2f);
        }
        v.set("uVento", .2f);
    }

    @Override
    Vec3 centro() {
        return nasce >= 0 ? mundo(onde) : ancora;
    }
}
