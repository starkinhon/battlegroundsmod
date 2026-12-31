// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Cristal;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Rukia's C, Shirafune: the blade turns to crystal from the guard and shoots out as one long white blade with a ribbon of snow round
// it. In the wound a snow crystal of glass opens; in a block its tip stays 8 s, with blades of crystal grown round it.
// It shoots at tick 7, breaks at 22; whoever it hit breaks at 2.95 s (AtoEstatuas).
final class AtoShirafune extends AtoRukia {
    private static final float TS = tk(7), TQ = tk(22), TE = INI + 2.95f, MAX = 17, TF = TS + .06f, ESPERA = 8;
    private final Peca lanca = new Peca("lanca", 130, 20, 1, false), fita = RukiaPecas.fita(), estaca = new Peca("estaca", 26, 10, 7, true);
    private final Cristal frente = new Cristal(.8f), costas = new Cristal(.6f);
    // the long splinters of the lance, and where it stands
    private final Lote ponta;
    private final Vector3f a, d;
    private final float para, vai;
    // 0 somebody, 1 a block, 2 the air
    private final int modo;
    private final Espaco cravo = new Espaco();
    private boolean noChao, juntou, saiu, cravou, quebrou, partiu;
    private float ferida = -1;

    AtoShirafune(int dono, Vec3 base, Vec3 dir, float para, int modo, double agora) {
        super(dono, pesDe(dono, base), dir, "rukia.shirafune", 41, agora, RukiaPecas.cacos(15, .6f, 0), RukiaPecas.neve(.6f), RukiaPecas.bruma(.42f, .5f));
        ponta = lote(RukiaPecas.cacos(15, .7f, 0));
        this.para = para;
        this.modo = modo;
        a = rel(base);
        d = v(dir.x, dir.y, dir.z).normalize();
        BlockHitResult h = Minecraft.getInstance().level == null || entidade() == null ? null
                : Minecraft.getInstance().level.clip(new ClipContext(base, base.add(dir.normalize().scale(MAX + .2)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entidade()));
        boolean bloco = h != null && h.getType() == HitResult.Type.BLOCK;
        // it goes on through whoever it hit
        vai = modo == 1 ? para : bloco ? (float) Math.min(MAX, h.getLocation().distanceTo(base)) : MAX;
        if (modo == 1) {
            Vector3f n = bloco ? v(h.getDirection().getStepX(), h.getDirection().getStepY(), h.getDirection().getStepZ()) : v(0, 1, 0), p = mais(a, d, para);
            noChao = n.y > .5f;
            // the page's y goes out of the block; ahead is where the lance was going
            Vector3f z = new Vector3f(d).sub(new Vector3f(n).mul(d.dot(n)));
            if (z.lengthSquared() < 1.0e-4f) {
                z.set(Math.abs(n.y) > .5f ? v(rx, 0, rz) : v(0, 1, 0));
            }
            z.normalize();
            Vector3f x = new Vector3f(n).cross(z);
            cravo.poe(new Matrix4f(x.x, x.y, x.z, 0, n.x, n.y, n.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1));
        }
        lanca.u.set("uA", a.x, a.y, a.z).set("uD", d.x, d.y, d.z);
        fita.u.set("uB", a.x, a.y, a.z).set("uD", d.x, d.y, d.z);
        estaca.u.set("uP", 0, 0, 0);
        // everything but the stake is measured from the anchor
        e.poe(new Vector3f(), 0, 1);
    }

    private static Vec3 pesDe(int dono, Vec3 base) {
        net.minecraft.world.entity.Entity q = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(dono);
        return q == null ? base.subtract(0, 1.2, 0) : q.position();
    }

    @Override
    float solo(float x, float z) {
        return 0;
    }

    private float piso(Vector3f p) {
        return (float) (ShikaPecas.piso(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z) - ancora.y);
    }

    @Override
    void caco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double e) {
        l.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(l.quantos() * 1.73 + 5), v.x, v.y, v.z, t, (float) g, piso(p), (float) dura, (float) e);
    }

    @Override
    void floco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double s) {
        l.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(l.quantos() * 2.17 + 5), v.x, v.y, v.z, t, (float) dura, (float) g, (float) s, piso(p));
    }

    @Override
    void rolo(Vector3f p, Vector3f v, float t, double dura, double g) {
        bs.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(bs.quantos() * 1.91 + 3), v.x, v.y, v.z, t, (float) dura, (float) g, piso(p));
    }

    // Somebody froze out of its wound just now: when they break. The nearest of these moves is the one.
    float fere(Vec3 onde) {
        if (modo != 0 || ferida >= 0 || Math.abs(t - TS) > .8f || rel(onde).distance(mais(a, d, para)) > 3) {
            return -1;
        }
        ferida = t;
        Vector3f p = mais(a, d, para - .18);
        punhado(ns, n(46), p, mais(v(0, .1, 0), d, -.4), t, 5, 1, .035, 1.2, 0);
        punhado(ns, n(46), mais(p, d, .4), mais(v(0, .1, 0), d, 1), t, 7, .5, .03, 1.2, 0);
        punhado(cs, 14, p, mais(v(0, .2, 0), d, -.3), t, 4, 1, .05, 1.4, 1.7);
        nuvem(9, new Vector3f(p.x, piso(p), p.z), t + .02f, new Nuvem(.5, 2.2, .42, 1.3));
        return TE - t;
    }

    private void sai() {
        for (int i = 1; i < 120; i += n(2) == 1 ? 4 : 2) {
            double s = vai * (i + r.d()) / 120;
            floco(ns, mais(a, d, s), mais(v((r.d() - .5) * 3, 1.6 * r.d(), (r.d() - .5) * 3), d, 2), TS + .13f * pow(s / 17, 2), .7 + .7 * r.d(), .02 + .02 * r.d(), 1);
        }
        nuvem(8, new Vector3f(pe), TS, new Nuvem(.5, 1.8, .34, .9));
        treme(a, .10f, 7);
    }

    private void quebra() {
        for (int i = 0; i < 120; i++) {
            double s = vai * (i + r.d()) / 120;
            if (i % 2 == 1 || r.d() < .6) {
                caco(cs, mais(a, d, s).add(v((r.d() - .5) * .2, (r.d() - .5) * .34, (r.d() - .5) * .2)), v((r.d() - .5) * 2.6, 1.8 * r.d(), (r.d() - .5) * 2.6), (float) (TQ + .06 * s / 17 + .03 * r.d()), 1.1 + .6 * r.d(),
                        .05 + .11 * r.d() * r.d(), 1.4 + 1.6 * r.d());
            }
            floco(ns, mais(a, d, s), v((r.d() - .5) * 2, 1.4 * r.d() - .3, (r.d() - .5) * 2), (float) (TQ + .06 * s / 17), 1 + r.d(), .016 + .03 * r.d() * r.d(), 1);
        }
        treme(mais(a, d, Math.min(para, 6)), .05f, 8);
    }

    // The tip goes into the block.
    private void crava() {
        Vector3f p = cravo.fora(0, .1f, 0), n = cravo.gira(0, 1, 0);
        punhado(ns, n(60), p, mais(new Vector3f(n).mul(1.1f), d, .1), TF, 5, .75, .035, 1.2, 0);
        punhado(ponta, 14, p, n, TF, 4.4, .8, .055, 1.4, 1.6);
        if (noChao) {
            nuvem(9, cravo.fora(0, 0, 0), TF, new Nuvem(.5, 2.4, .4, 1.3));
        }
        treme(p, .09f, 8);
    }

    // The stake is over: it goes to pieces.
    private void parte(float quando) {
        for (int i = n(60); i > 0; i--) {
            double k = r.d() * 6.283, y = 2.2 * Math.pow(r.d(), 1.4), q = .15 + .4 * r.d();
            caco(ponta, cravo.fora((float) (Math.cos(k) * q), (float) y, (float) (Math.sin(k) * q)), cravo.gira((float) (Math.cos(k) * 3 * r.d()), (float) (1 + 2.4 * r.d()), (float) (Math.sin(k) * 3 * r.d())),
                    (float) (quando + .03 * r.d()), 1.1 + .6 * r.d(), .07 + .16 * r.d() * r.d(), 1.5 + r.d());
        }
        treme(cravo.fora(0, 0, 0), .05f, 7);
    }

    // The crystals in the wound go with the statue.
    private void soltaFerida() {
        Vector3f p = mais(a, d, para - .18), x = new Vector3f(d).cross(0, 1, 0).add(1.0e-4f, 0, 0).normalize(), y = new Vector3f(x).cross(d);
        for (int i = 0; i < 26; i++) {
            double k = r.d() * 6.283, q = .5 + .9 * r.d();
            caco(cs, mais(mais(mais(p, x, Math.cos(k) * q), y, Math.sin(k) * q), d, -.1), mais(v(0, 1, 0).add(mais(new Vector3f(x).mul((float) (Math.cos(k) * 2)), y, Math.sin(k) * 1.6)), d, -1.2 * r.d()),
                    (float) (TE + .03 * r.d()), 1 + .5 * r.d(), .05 + .10 * r.d() * r.d(), 1.6);
        }
    }

    private float fimEstaca() {
        return TQ + ESPERA;
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, q = t - TS, te = modo == 1 ? fimEstaca() : TE;
        if (!cortado()) {
            if (!juntou && n > .2f) {
                juntou = true;
                Vector3f p = olhos ? null : ponta(13);
                junta(p == null ? mais(a, d, .4) : p, INI, n(70));
            }
            if (!saiu && q >= 0) {
                saiu = true;
                sai();
            }
            if (!cravou && modo == 1 && t >= TF) {
                cravou = true;
                crava();
            }
            if (!quebrou && t >= TQ) {
                quebrou = true;
                quebra();
            }
            if (!partiu && t >= te) {
                partiu = true;
                if (modo == 1) {
                    parte(te);
                } else if (ferida > 0) {
                    soltaFerida();
                }
            }
            if (cravou && noChao && t < te) {
                // it breathes cold while it waits
                for (int i = agora(r, 13); i > 0; i--) {
                    double k = r.d() * 6.283, w = 1.2 * Math.sqrt(r.d());
                    floco(ns, cravo.fora((float) (Math.cos(k) * w), (float) (.1 + 1.6 * r.d()), (float) (Math.sin(k) * w)), v(0, .25 * r.d(), 0), t, 1.4 + r.d(), .014 + .018 * r.d(), 1.2);
                }
            }
        }
        float so = (1 - su((t - TE - .6f) / .8f)) * corta;
        geada.limpa();
        geada.mancha(pe, 1.5f * su(n / 7), so * .75f);
        if (cravou && noChao) {
            geada.mancha(cravo.fora(0, 0, 0), .3f + 1.5f * eo((t - TF) / .45f), (1 - su((t - te - .6f) / .8f)) * corta, 1.55f, 4.1f, 1);
        }
        Vector3f p = q > 0 ? mais(a, d, para - .8) : mais(a, d, .4);
        if (modo == 1 && q > 0) {
            p = cravo.fora(0, .9f, 0);
        }
        luz(p, .3f, modo == 1 ? 7 : 8, .5f * su(n / 6) * (1 - su(q / .1f)) + (ferida > 0 ? cauda(t, ferida, 1.1f, 4) : 0) + (modo == 1 ? cauda(t, TF, .8f, 5) + .22f * su((t - TF) / .3f) * (1 - su((t - te) / .2f)) : 0));
    }

    private Vector3f ponta(float px) {
        return RukiaPecas.Espada.ponta(this, px);
    }

    @Override
    void pecas() {
        float n = (t - INI) / .05f, q = t - TS;
        if (!olhos) {
            espada.desenha(this, su(n / 6.5f) * (1 - su((t - TQ) / .12f) * .999f) * corta, 0);
        }
        desenha(cs);
        desenha(ponta);
        desenha(ns);
        if (cravou && t < fimEstaca() + .02f && !cortado()) {
            estaca.u.set("uF", su((t - TF) / .5f) * 1.05f, su((t - fimEstaca() + .5f) / .5f), 0, 0);
            estaca.desenha(this, cravo);
        }
        if (saiu && !cortado()) {
            if (t < TQ + .02f) {
                lanca.u.set("uF", Math.min(vai, 17 * eo(q / .13f)), 17, .105f, pow(c1((t - TQ + .3f) / .3f), 1.2));
                lanca.desenha(this, null);
            }
            if (ferida > 0 && t < TE + .02f) {
                Vector3f p = mais(a, d, para - .18);
                frente.desenha(this, null, mais(p, d, -.12), mais(v(.06, .04, 0), d, -1).normalize(), 1.55f, eo((t - ferida) / .32f), .25f, 6.2f, .25f * su((t - TE + .3f) / .3f));
                if (t > ferida + .05f) {
                    costas.desenha(this, null, mais(p, d, .62), mais(v(-.12, .10, 0), d, 1).normalize(), .95f, eo((t - ferida - .05f) / .3f), .9f, 3.4f, 0);
                }
            }
            if (q > .01f && t < TQ + .35f) {
                float some = su((t - TQ) / .3f), ca = modo == 1 ? Math.max(.4f, vai - .4f) * eo(q / .12f) : (vai - 1.5f) * eo(q / .22f);
                fita.u.set("uF", ca, Math.max(.3f, modo == 1 ? ca - 7 + 3 * some : ca - 14 + 5 * some), modo == 1 ? .34f : .40f, modo == 1 ? .075f : .085f).set("uH", modo == 1 ? 1 : .95f, -q * 5, .025f, 1 - su((t - TQ) / .35f));
                fita.desenha(this, null);
            }
        }
        desenha(bs);
    }

    @Override
    Vec3 centro() {
        return mundo(modo == 1 ? cravo.fora(0, 0, 0) : mais(a, d, Math.min(para, 8)));
    }

    @Override
    Vector3f claro() {
        return modo == 1 ? cravo.fora(0, .4f, 0) : pe;
    }

    @Override
    float solta() {
        return TS;
    }

    // Its light is over long before the stake is.
    @Override
    boolean quieto() {
        return t > (modo == 1 ? TF + 2.5f : TE + .5f);
    }

    @Override
    float fim() {
        return (modo == 1 ? fimEstaca() : ferida > 0 ? TE : TQ + .8f) + 1.8f;
    }
}
