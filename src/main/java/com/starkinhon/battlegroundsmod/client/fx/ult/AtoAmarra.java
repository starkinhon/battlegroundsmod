// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Amarra Carmesim (C): a thick braid of three cords flies with its end open in three prongs, that close round the body and become the
// turns that hold the arms; the second C drags them in along it and drives them into the ground, and the rope breaks into beads.
final class AtoAmarra extends AtoChoso {
    private static final float PUXA = .3f;

    private final Casca corda = new Casca("ch_corda", 130, 18, 1, UltGl.SOLIDA), garra = new Casca("ch_garra", 92, 12, 3, UltGl.SOLIDA);
    private final Espaco e = new Espaco();
    private final Segue ponta = new Segue();
    private int fio, alvo, novo = -1;
    // it holds, he pulls, they land, it comes loose
    private float tp = -1, tx = -1, tc = -1, solta = -1, alto = 1.8f;
    private final Vector3f m = new Vector3f(), de = new Vector3f(), para = new Vector3f(), corpo = new Vector3f(), rumo = new Vector3f(0, 0, 1), fimEm = new Vector3f();
    // the way they face
    private float fx, fz = 1;

    AtoAmarra(int dono, Vec3 pos, Vec3 dir, int fio, int alvo, double agora) {
        super(ChosoNet.AMARRA, dono, pos, dir, agora);
        this.fio = fio;
        this.alvo = alvo;
        fx = -rx;
        fz = -rz;
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float fim) {
        if (kind != SubNet.ROPE || id != fio && id != novo) {
            return false;
        }
        falou = t;
        if (fim >= 1) {
            // (the rope it was ends when he pulls, and the pulled one when they land)
            if (tc < 0 && solta < 0 && (tx < 0 || id == novo)) {
                if (tx < 0 || dir.lengthSqr() < 1.0e-6) {
                    solta = t;
                    contas(30);
                }
            }
        } else if (tp < 0) {
            ponta.vai(t, rel(pos.add(dir)));
        }
        return true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && tp < 0) {
            tp = t;
            alvo = (int) b;
            segue();
            Vector3f meio = new Vector3f(corpo).add(0, alto * .5f, 0), volta = new Vector3f(m).sub(meio).normalize();
            punhado(26, anda(meio, volta, .3f), new Vector3f(volta).mul(.2f).add(0, .2f, 0), t, 3.6f, 1, .04f, .5f, .03f, 1.3f);
            lencol(anda(meio, volta, .25f), new Vector3f(volta).add(0, .3f, 0), .6f, .3f, 1.7f, .24f, 0);
        } else if (fase == 2 && tx < 0) {
            tx = t;
            novo = (int) b;
            alvo = (int) c;
            if (tp < 0) {
                tp = t - 1;
            }
            LivingEntity l = vivo(alvo);
            de.set(l == null ? corpo : rel(l.getPosition(UltCena.parcial())));
            para.set(rel(pos));
        } else if (fase == 3 && tc < 0) {
            tc = t;
            crava(rel(pos));
        }
    }

    private void crava(Vector3f p) {
        para.set(p);
        Vector3f baixo = new Vector3f(p).add(0, .15f, 0);
        punhado(70, baixo, new Vector3f(rx * .1f, .6f, rz * .1f), t, 7.5f, 1.1f, .085f, .5f, .04f, 1.6f);
        contas(26);
        lencol(new Vector3f(p).add(0, .06f, 0), new Vector3f(.1f, 1, .12f), 2.2f, .85f, 6.1f, .6f, .4f);
        po.nuvem(r, t, new Vector3f(p).add(0, .1f, 0), 22, .8f, 5, t, .42f, .9f, .9f);
        for (int i = n(40); i > 0; i--) {
            double a = r.d() * 6.283, f = 2 + 4 * r.d();
            pedras.uma(t, KamePecas.v3(p.x + Math.cos(a) * .7, p.y, p.z + Math.sin(a) * .7), KamePecas.v3(Math.cos(a) * f, 2.5 + 4 * r.d(), Math.sin(a) * f), t, 1.3f + .4f * r.f(), .05f + .12f * r.f() * r.f(), p.y);
        }
        quadros("b", COR, baixo);
    }

    // The rope breaks into beads all along.
    private void contas(int q) {
        Vector3f b = pontaAgora();
        for (int i = n(q); i > 0; i--) {
            gotas.uma(t, new Vector3f(m).lerp(b, r.f()), new Vector3f((r.f() - .5f) * 2, r.f(), (r.f() - .5f) * 2), t + .05f + .08f * r.f(), 1.2f, .03f + .03f * r.f());
        }
    }

    @Override
    float fim() {
        return tc >= 0 ? tc + 1.9f : solta >= 0 ? solta + 1.5f : falou + 1.2f;
    }

    // Where they are on the way in: on the rope's own curve, the game brings them a few ticks late.
    private Vector3f curva() {
        float k = 1 - (float) Math.pow(1 - cl((t - tx) / PUXA, 0, 1), 3);
        return new Vector3f(de).lerp(para, k).add(0, sin(k * Math.PI) * 1.2f, 0);
    }

    private void segue() {
        LivingEntity l = vivo(alvo);
        if (l != null) {
            alto = l.getBbHeight();
            Vector3f f = corpoFrente(l);
            fx = f.x;
            fz = f.z;
            corpo.set(tx < 0 ? rel(l.getPosition(UltCena.parcial())) : tc >= 0 ? para : curva());
        }
    }

    private Vector3f pontaAgora() {
        if (tp >= 0) {
            Vector3f volta = new Vector3f(m.x - corpo.x, 0, m.z - corpo.z);
            float l = volta.length(), s = alto / 1.8f;
            return new Vector3f(corpo).add(0, .98f * s, 0).add(l < .01f ? new Vector3f() : volta.mul(.24f * s / l));
        }
        return ponta.tem() ? ponta.onde(t) : new Vector3f(m);
    }

    @Override
    void quadro(double agora) {
        LivingEntity eu = vivo();
        if (eu != null) {
            m.set(mao(eu));
        }
        segue();
        if (solta < 0) {
            fimEm.set(pontaAgora());
        }
        Vector3f d = new Vector3f(fimEm).sub(m);
        if (tp < 0 && d.length() > .5f) {
            rumo.set(d.normalize());
        }
        if (cortado() || tc >= 0 || solta >= 0 || tp < 0) {
            return;
        }
        // it drips while it holds, and trails as he pulls
        for (int i = agora(r, tx < 0 ? 50 : 80); i > 0; i--) {
            float u = .1f + .9f * r.f();
            gotas.uma(t, new Vector3f(m).lerp(fimEm, u), tx < 0 ? new Vector3f((r.f() - .5f) * .3f, -.1f, (r.f() - .5f) * .3f) : new Vector3f((r.f() - .5f) * 2, r.f(), (r.f() - .5f) * 2), t, 1 + .5f * r.f(),
                    .018f + .026f * r.f());
        }
    }

    // While he pulls, whoever is on the rope is drawn where the rope has them.
    @Override
    boolean molda(LivingEntity l, PoseStack pose, float partial) {
        if (l.getId() != alvo || tx < 0 || cortado() || solta >= 0 || tc >= 0 && t > tc + .3f) {
            return false;
        }
        float k = tc < 0 ? 1 : 1 - su((t - tc) / .3f);
        Vector3f la = (tc < 0 ? curva() : new Vector3f(para)).sub(rel(l.getPosition(partial)));
        if (la.length() > 16) {
            return false;
        }
        pose.pushPose();
        pose.translate(la.x * k, la.y * k, la.z * k);
        return true;
    }

    @Override
    void sangue() {
        if (!ponta.tem() && tp < 0) {
            return;
        }
        float larga = tc >= 0 ? cl((t - tc) / .4f, 0, 1) : solta >= 0 ? cl((t - solta) / .4f, 0, 1) : 0, te = tp < 0 ? 0 : su((t - tp) / .3f), s2 = KamePecas.ha(Math.floor(t * 14)) - .5f, piso = piso(fimEm.x, fimEm.z, fimEm.y);
        piso = Math.min(piso, piso(m.x, m.z, m.y));
        if (larga < 1) {
            poe(corda.u, "uA", m);
            poe(corda.u, "uB", tc >= 0 ? new Vector3f(para).add(0, .4f, 0) : fimEm);
            corda.u.set("uF", .105f * (1 - .12f * te) * (olhos ? .6f : 1), mx(.42f, .03f, te) * (tx < 0 ? 1 : -1.5f), mx(.13f, .012f + .012f * Math.abs(s2), te), larga).set("uC", t * 2).set("uCh", piso);
            corda.desenha(this, null);
        }
        float abre = tc >= 0 ? cl((t - tc) / .2f, 0, 1) : solta >= 0 ? cl((t - solta) / .25f, 0, 1) : 0;
        if (abre < 1) {
            // in the space of who it holds, so that the turns go round their own body
            float s = alto / 1.8f;
            Vector3f pes = tp >= 0 ? corpo : new Vector3f(fimEm).sub(0, .98f * s, 0);
            e.poe(pes, fx, fz, s);
            Vector3f b = e.dentro(fimEm), d = e.dentro(new Vector3f(pes).add(rumo)).normalize();
            sol(e, garra.u).set("uB", b.x, b.y, b.z).set("uD", d.x, d.y, d.z).set("uP", 0, 0, 0).set("uK", tp < 0 ? 0 : cl((t - tp) / .16f, 0, 1), abre, tc >= 0 ? 1 - .72f * su((t - tc) / .1f) : 1).set("uC", t * 2)
                    .set("uCh", (piso(pes.x, pes.z, pes.y) - pes.y) / s);
            garra.desenha(this, e);
        }
    }

    @Override
    void livra() {
        super.livra();
        corda.livra();
        garra.livra();
    }
}
