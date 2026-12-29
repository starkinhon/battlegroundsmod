// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.Risco;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.CravadaWeb;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.SukunaCuts;

import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Sukuna's cutting moves in ink: what each one draws with Tinta, with the numbers of the approved page
// (forja/sukuna-remake/site/golpes: desmantelar, canto, perto, clivar, cravada).
public final class TintaGolpes {
    private static final RandomSource SORTE = RandomSource.createThreadSafe();
    private static final double TAU = Math.PI * 2;

    private TintaGolpes() {
    }

    private static double r() {
        return SORTE.nextDouble();
    }

    private static float sem(int seed) {
        return (seed & 0xFFFF) / 6553.6f;
    }

    // ---------- clique (M1) ----------

    // velocity in blocks a tick; span: its size along the way the hand slashed.
    public static void tapa(Vec3 o, Vec3 velocity, Vec3 span, double reach, int seed) {
        double speed = Math.max(.05, velocity.length()), tam = Math.max(.05, span.length());
        Vec3 d = velocity.scale(1 / speed), a = atravessa(span, d);
        boolean forte = tam > 2;
        Tinta.lamina(o, d, a, .8 * tam, speed * 20, reach, sem(seed), forte ? Jeito.FORTE : Jeito.TAPA, false);
        Tinta.treme(o, .028, 16);
        if (forte) {
            // it goes about three blocks past whom it was thrown at (SukunaMelee): if someone is there, the big hit
            double ate = Math.max(1, reach - 3);
            Tinta.depois(ate / (speed * 20), () -> {
                Vec3 p = o.add(d.scale(ate));
                if (alguem(p, 1.8)) {
                    Tinta.baque(p, 3.2, .5, 1, .17, 8);
                    Tinta.anel(p, .8, 2.4, .7);
                }
            });
        }
    }

    private static boolean alguem(Vec3 p, double r) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && !mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(r), LivingEntity::isAlive).isEmpty();
    }

    private static Vec3 atravessa(Vec3 v, Vec3 d) {
        Vec3 a = v.subtract(d.scale(v.dot(d)));
        return a.lengthSqr() < 1.0E-6 ? new Vec3(-d.z, 0, d.x).normalize() : a.normalize();
    }

    // ---------- Desmantelar (Z), o segurado, o Corte Mundial ----------

    public static void corte(Vec3 o, Vec3 dir, Vec3 across, double S, double speed, double reach, int seed, int flags) {
        Vec3 d = dir.normalize(), a = atravessa(across, d);
        boolean emPe = Math.abs(a.y) > .5;
        if ((flags & SukunaCuts.WORLD) != 0) {
            Tinta.lamina(o, d, a, S, speed * 20, reach, sem(seed), Jeito.MUNDO, true);
            if (emPe) {
                Tinta.poeira(o, d, 1, 2.1, 3.4, 90, speed * 20, 2);
                Tinta.fresta(o, d, speed * 20 * 2.2);
            }
            Tinta.baque(o.add(d.scale(2)), 7, .8, 3, .5, 3.2);
            return;
        }
        Tinta.lamina(o, d, a, S, speed * 20, reach, sem(seed), Jeito.z(S), false);
        Tinta.treme(o, .045, 14);
        double k = Mth01((S - 3.6) / 5.5);
        if (k > 0 && emPe) {
            Tinta.poeira(o, d, .5 + 1.7 * k, .95 + .3 * k, 1 + .7 * k, reach + 1, speed * 20, 1.5);
        } else if ((flags & SukunaCuts.GROOVE) != 0) {
            Tinta.poeira(o, d, .5, .95, 1, reach, speed * 20, 1.5);
        } else {
            Tinta.alarga(o, 1.5);
        }
    }

    private static double Mth01(double x) {
        return Math.max(0, Math.min(1, x));
    }

    public static void grade(Vec3 o, Vec3 dir, Vec3 upright, double lado, double acima, double speed, double reach, int seed) {
        Vec3 d = dir.normalize(), up = atravessa(upright, d);
        Tinta.grade(o, d, d.cross(up).normalize(), up, lado, acima, speed * 20, reach, sem(seed));
        Tinta.poeira(o, d, 1, 2.1, 3.4, 90, speed * 20, 20);
        Tinta.baque(o.add(d.scale(2)), 7, .8, 3, .5, 3.2);
    }

    // A cut went into someone (SukunaStar.golpe): 1 a Z, 2 the rajada's last or the held one, 3 the World Cutting Slash.
    public static void acerto(Vec3 p, int golpe) {
        switch (golpe) {
            case 0 -> Tinta.treme(p, .13, 9);
            case 1 -> Tinta.baque(p, 3.4, .55, 0, .1, 9);
            case 2 -> Tinta.baque(p, 6, .7, 2, .16, 7);
            default -> Tinta.baque(p, 7, .8, 0, .2, 5);
        }
    }

    // ---------- Shift+Z ----------

    public static void alvo(Vec3 c, Vec3 d, double L, double g, int seed) {
        // the last of the twenty is the only one this long and this thick (DesmantelarShift.layout)
        boolean ultimo = L > 6 && g > .28;
        Tinta.risco(new Risco(c, d.normalize(), null, L, g * (L > 6.6 ? 1.15 : .8), Tinta.agora(), ultimo ? .4 : .25, (Tinta.ha(seed * 2.7) - .5) * .05, 0, 0, 0), false);
        Tinta.corta(c, L * .5 + 1, .4);
        if (ultimo) {
            Tinta.baque(c, 4.5, .7, 2, .19, 7);
            Tinta.anel(c, 1.1, 4.5, 1);
        } else {
            Tinta.baque(c, 2.2, .3, 0, .055, 12);
        }
    }

    // ---------- Clivar (X) ----------

    // The wind along his body as he runs, one needle.
    public static void vento(Vec3 pes, Vec3 frente, double altura, int dono) {
        double a = r() * TAU, h = r(), q = .5 + .45 * r();
        Vec3 lado = new Vec3(-frente.z, 0, frente.x);
        Vec3 c = pes.add(lado.scale(Math.cos(a) * q)).add(0, (.95 + Math.sin(a) * .75) * altura / 1.8, 0).add(frente.scale(-.4));
        Tinta.risco(new Risco(c, frente, null, 1.6 + 2.2 * h, .018 + .022 * r(), Tinta.agora(), .05 + .06 * r(), .02, 0, 0, dono), false);
    }

    // One of the twelve cuts leaving the body at the snap: through c along d, n across it.
    public static void sai(Vec3 c, Vec3 d, Vec3 n, double meia, double h, double escala, int i, double espera) {
        Tinta.risco(new Risco(c.add(n.scale((h - .5) * .12)), d, n, meia * 2, (.1 + .08 * h) * escala, Tinta.agora() + espera + h * .06, .22 + .15 * h,
                (Tinta.ha(i * 5.1) - .5) * .06, 0, 0, 0), false);
    }

    // A cut drawn on the wall behind the body, until it breaks.
    public static void naParede(Vec3 c, Vec3 d, Vec3 n, double g, double dura, int dono) {
        Tinta.risco(new Risco(c, d, n, 3.2, g, Tinta.agora(), dura, 0, 0, 0, dono), false);
    }

    // The wind behind a body thrown at vel (blocks a tick).
    public static void voa(Vec3 centro, Vec3 vel) {
        if (vel.lengthSqr() < .02) {
            return;
        }
        rasto(centro, vel.normalize(), .4, .3, 1.5, 1.8, .02, .02, 0);
    }

    private static void rasto(Vec3 centro, Vec3 d, double r0, double r1, double L0, double L1, double g0, double g1, int dono) {
        double a = r() * TAU, q = r0 + r1 * r();
        Vec3 u = Math.abs(d.y) > .9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0), x = d.cross(u).normalize(), y = d.cross(x);
        Vec3 w = x.scale(Math.cos(a)).add(y.scale(Math.sin(a)));
        Tinta.risco(new Risco(centro.add(w.scale(q)).add(d.scale(-.8)), d.add(w.scale(.06)).normalize(), null, L0 + L1 * r(), g0 + g1 * r(), Tinta.agora(),
                .05 + .06 * r(), .03, 0, 0, dono), false);
    }

    // ---------- Cravada (B) ----------

    public static void soco(Vec3 p, Vec3 frente) {
        double t = Tinta.agora();
        for (int i = 0; i < 9; i++) {
            double a = r() * TAU, k = .12 + .4 * r(), L = 1.8 + 2.6 * r();
            Vec3 d = new Vec3(Math.cos(a) * k, 1, Math.sin(a) * k).add(frente.scale(.2)).normalize();
            Tinta.risco(new Risco(p.add(d.scale(L * .45)), d, null, L, .05 + .09 * r(), t + .05 * r(), .08 + .1 * r(), (r() - .5) * .16, 0, 0, 0), false);
        }
        Tinta.baque(p.add(0, .5, 0), 2.6, .5, 0, 0, 8);
        Tinta.anel(p, .7, 2.4, .7);
    }

    public static void voo(Vec3 centro, Vec3 d) {
        rasto(centro, d, .4, .55, 1.8, 2.4, .025, .035, 0);
    }

    public static void pega(Vec3 p, double raio, double forca) {
        Tinta.baque(p.add(0, .5, 0), raio, forca, 0, 0, 8);
    }

    private static void coroa(Vec3 c, int n, double L0, double L1, double g, double alto) {
        double t = Tinta.agora();
        for (int i = 0; i < n; i++) {
            double a = (i + r() * .8) / n * TAU, L = L0 + (L1 - L0) * r() * r();
            Vec3 d = new Vec3(Math.cos(a), alto + r() * .7, Math.sin(a)).normalize();
            Tinta.risco(new Risco(c.add(d.scale(.4 + L * .5)), d, null, L, g * (.5 + r()), t + .03 * r(), .1 + .12 * r(), (r() - .5) * .14, 0, 0, 0), false);
        }
    }

    public static void crava(Vec3 chao) {
        coroa(chao, 15, 1.6, 4.4, .11, .25);
        Tinta.baque(chao.add(0, .5, 0), 5, .75, 1, 0, 5);
        Tinta.anel(chao, 1.1, 6, 1.5);
    }

    // The stomp: the whole web is written now, each stroke with the moment it is drawn (ticks after the landing), when the web
    // flashes white (corta) and when it opens (estoura). y: the ground under each stroke of CravadaWeb.WEB.
    public static void teia(Vec3 c, Vec3 left, Vec3 fwd, double chao, double[] y, double corta, double estoura, int dono) {
        double t0 = Tinta.agora(), clara = t0 + corta / 20, fim = t0 + estoura / 20;
        List<CravadaWeb.Stroke> web = CravadaWeb.WEB;
        for (int i = 0; i < web.size(); i++) {
            CravadaWeb.Stroke w = web.get(i);
            Vec3 d = left.scale(w.dirX()).add(fwd.scale(w.dirZ())).normalize(), m = c.add(left.scale(w.midX())).add(fwd.scale(w.midZ()));
            double t = t0 + w.t0() / 20;
            Tinta.risco(new Risco(new Vec3(m.x, y[i] + .05, m.z), d, new Vec3(-d.z, 0, d.x), w.len(), w.thick() * .5, t,
                    fim - t + Math.sqrt(w.midX() * w.midX() + w.midZ() * w.midZ()) / 60, w.spoke() ? (Tinta.ha(w.seed()) - .5) * .05 : 0, 0, clara, dono), true);
        }
        for (int i = 0; i < 4; i++) {
            double t = clara + i * .0175;
            Vec3 d = grandeRumo(left, fwd, i), n = new Vec3(-d.z, 0, d.x), m = c.add(n.scale(CravadaWeb.cutOffset(i)));
            Tinta.risco(new Risco(new Vec3(m.x, chao + .3, m.z), d, n, CravadaWeb.CUT_LEN, .72, t, fim - t, 0, 0, 0, dono), true);
        }
        Vec3 pe = new Vec3(c.x, chao, c.z);
        coroa(pe, 11, 1.2, 3.4, .09, .15);
        Tinta.baque(pe.add(0, .5, 0), 4.2, .6, 0, 0, 5);
        Tinta.anel(pe, .9, 5, 1.1);
    }

    private static Vec3 grandeRumo(Vec3 left, Vec3 fwd, int i) {
        double a = CravadaWeb.cutAngle(i);
        return left.scale(Math.cos(a)).add(fwd.scale(Math.sin(a))).normalize();
    }

    // The ground gives way in the web's shape: a spike of ink out of every piece of it.
    public static void estoura(Vec3 c, Vec3 left, Vec3 fwd, double chao, double[] y) {
        double t0 = Tinta.agora();
        Vec3 pe = new Vec3(c.x, chao, c.z);
        List<CravadaWeb.Stroke> web = CravadaWeb.WEB;
        for (int i = 0; i < web.size(); i++) {
            CravadaWeb.Stroke w = web.get(i);
            if (!w.spoke() && i % 3 != 0) {
                continue;
            }
            for (int k = 0; k < (w.spoke() ? 2 : 1); k++) {
                double u = (r() - .5) * w.len() * .8;
                Vec3 q = pe.add(left.scale(w.midX() + w.dirX() * u)).add(fwd.scale(w.midZ() + w.dirZ() * u));
                q = new Vec3(q.x, y == null ? chao : y[i], q.z);
                Vec3 fora = new Vec3(q.x - pe.x, 0, q.z - pe.z);
                double R = fora.length(), L = 1.3 + 4.2 * r() * r() + 2 * Math.exp(-R / 4);
                Vec3 d = fora.scale(.35 / Math.max(1, R)).add((r() - .5) * .4, 1, (r() - .5) * .4).normalize();
                Tinta.risco(new Risco(q.add(d.scale(L * .42)), d, null, L, .07 + .13 * r(), t0 + R / 60 + .04 * r(), .1 + .22 * r(), (r() - .5) * .16, 0, 0, 0), true);
            }
        }
        for (int g = 0; g < 4; g++) {
            Vec3 rumo = grandeRumo(left, fwd, g), m = pe.add(new Vec3(-rumo.z, 0, rumo.x).scale(CravadaWeb.cutOffset(g)));
            for (int i = 0; i < 7; i++) {
                Vec3 q = m.add(rumo.scale(((i + .2 + .6 * r()) / 7 - .5) * 26)), d = new Vec3((r() - .5) * .5, 1, (r() - .5) * .5).normalize();
                double L = 3 + 5 * r();
                Tinta.risco(new Risco(q.add(d.scale(L * .42)), d, null, L, .14 + .16 * r(), t0 + q.distanceTo(pe) / 60, .14 + .2 * r(), (r() - .5) * .12, 0, 0, 0), true);
            }
        }
        Tinta.corta(pe, 17, .8);
        Tinta.baque(pe.add(0, .5, 0), 11, .8, 2, 0, 4);
        Tinta.anel(pe, 1.7, 13, 2.2);
    }
}
