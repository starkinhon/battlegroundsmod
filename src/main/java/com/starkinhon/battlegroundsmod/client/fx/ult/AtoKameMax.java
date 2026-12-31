// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Kamehameha Max (X again): three skins of light one inside the other, a huge round head, the earth lifted at both sides, and a
// bud of light that opens in petals where it ends (no spikes: those are Gilgamesh's).
final class AtoKameMax extends AtoMestre {
    // where the page's beam leaves from, and how high it runs
    private static final float MA = 1.25f, ALTO = 1.62f, CORRE = 1.5f;

    private final int bola, feixe;
    private final Casca luz = new Casca("km_feixe", 150, 44, 1), carga = new Casca("km_bola", 26, 34, 3), petalas = new Casca("km_estouro", 62, 110, 1);
    private final Vals capa = new Vals(), halo = new Vals(), clarao = new Vals();
    private final Riscos suga = new Riscos(.95f, true), corre = new Riscos(.85f, true);
    private final Pedrinhas pedras = new Pedrinhas(this, 15), lascas = new Pedrinhas(this, 22);
    private final Espaco corpo = new Espaco(), raio = new Espaco(), fimE = new Espaco();
    private final Vector3f c = new Vector3f(), a = new Vector3f(), b = new Vector3f();
    private float solta = -1, est = -1, ponta = MA + .3f, plano = 1;
    private boolean olhos, baixo, temFeixe;

    AtoKameMax(int dono, Vec3 pos, Vec3 dir, int bola, int feixe, double agora) {
        super("kame", GokuNet.KAME_MAX, dono, pos, dir, 52 + dono, agora);
        this.bola = bola;
        this.feixe = feixe;
        bloom = .27f;
        parte = 3;
        passos = passos2 = 32;
        vol2 = "vol_kame";
        lote(suga.l);
        lote(corre.l);
        lote(pedras.l);
        lote(lascas.l);
        c.set(pe).add(0, 1.1f, 0);
        a.set(c);
        b.set(c);
        v2.set("uCo", 1, 1, 0, 0).set("uBo", new float[12]).set("uFe", 0, 0, 0, 0).set("uLo", -8.5f, -3, -8.5f).set("uHi", 8.5f, 8.5f, 8.5f).set("uVS", 0, 2, 0, 12).set("uPiso", -4);
    }

    @Override
    boolean guarda(int kind, int id) {
        return (kind == SubNet.KI_BALL || kind == GokuNet.CHARGE) && id == bola || kind == SubNet.KI_BEAM && id == feixe || kind == CargaNet.KAME_MAX && id == dono;
    }

    // 1 it leaves the hands; 2 it ends: pos where
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            solta = t;
            quadros("b", 0xE6F7FF, c);
            clarao(0xEBFAFF, .22f, 3, c);
        } else if (fase == 2 && est < 0) {
            explode(rel(pos));
        }
    }

    private void explode(Vector3f p) {
        est = t;
        if (solta < 0) {
            solta = t - 1;
        }
        b.set(p);
        float h = borda(p, 5.5f);
        baixo = p.y - h < 4 && h - p.y < 6;
        Vector3f d = new Vector3f(b).sub(a);
        rumo(d.x, d.z);
        fimE.poe(new Vector3f(p.x, baixo ? h : p.y - 1.4f, p.z), rx, rz);
        for (int i = baixo ? n(130) : 0; i > 0; i--) {
            double w = r.d() * 6.283, q = 3 * Math.sqrt(r.d()), f = 5 + 11 * r.d();
            Vector3f de = fimE.fora((float) (Math.cos(w) * q), 0, (float) (Math.sin(w) * q));
            lascas.uma(t, de, fimE.gira((float) (Math.cos(w) * f), (float) (7 + 13 * r.d() * r.d()), (float) (Math.sin(w) * f + 2)), t + .04f * r.f(), 1.8f + .8f * r.f(), (float) (.07 + .24 * r.d() * r.d()), h);
        }
        Vector3f o = fimE.fora(0, 2, 0);
        quadros("bib", 0xE6F7FF, o);
        clarao(0xE6F7FF, .28f, 4, o);
        borra(o, .35f, 5);
        Tinta.treme(mundo(o), .34, 4.5);
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.6f : est + 2.7f;
    }

    @Override
    boolean quieto() {
        return est >= 0 && t > est + 2.5f;
    }

    @Override
    void quadro(double agora) {
        LivingEntity l = vivo();
        float s = solta < 0 ? -1 : t - solta, q = est < 0 ? -1 : t - est, bt = s * 20;
        boolean on = s >= 0;
        if (l != null) {
            pe.set(pes());
        }
        olhos = FxAnchor.firstPersonSelf(dono);
        corpo.poe(pe, rx, rz);
        if (!on) {
            DbFx.Ponto p = DbFx.ponto(SubNet.KI_BALL, bola, UltCena.parcial());
            if (p != null && !p.fim()) {
                falou = t;
            }
            c.set(olhos && p != null ? rel(p.pos()) : maos(l));
            if (l != null) {
                Vec3 v0 = l.getViewVector(UltCena.parcial());
                rumo(v0.x, v0.z);
                corpo.poe(pe, rx, rz);
            }
            if (!cortado()) {
                carrega();
            }
        } else if (q < 0) {
            DbFx.Feixe f = DbFx.feixe(feixe, UltCena.parcial());
            if (f != null && !f.fim()) {
                falou = t;
                temFeixe = true;
                a.set(rel(f.de()));
                b.set(rel(f.ate()));
                if (olhos) {
                    // through his own eyes it leaves from lower down, or he would see nothing else
                    a.y -= .95f;
                }
                Vector3f d = new Vector3f(b).sub(a);
                if (d.x * d.x + d.z * d.z > .01f) {
                    rumo(d.x, d.z);
                }
            }
            corpo.poe(pe, rx, rz);
            if (temFeixe) {
                float antes = ponta;
                ponta = Math.max(MA + .3f, raio.estica(new Vector3f(0, ALTO, MA), CORRE, a, b) - .5f);
                plano = 1 - su((Math.abs(b.y - a.y + ALTO - CORRE) - 1.2f) / 3);
                if (!cortado()) {
                    arrasta(antes, s);
                }
            }
        }
        // the light of the place
        Vector3f onde = !on ? c : q >= 0 ? fimE.fora(0, 1.8f, 0) : raio.fora(0, 1.8f, Math.max(4, ponta - 2));
        luz(onde, on ? 1.2f : .4f, q >= 0 ? 9 : on ? 7 : 3.6f, q >= 0 ? 2 * exp(-q * 4) : on ? .62f + .08f * sin(t * 41) : .55f * su((n - 4) / 18));
        if (on && q < 0) {
            luz2(raio.fora(0, 1.8f, 3), 5, .5f + .06f * sin(t * 37));
        }
        v.set("uVento", cortado() ? 0 : q > 0 ? 2.2f * exp(-q * 1.8f) : on ? 1.1f : -.35f * su(n / 12));
        if (!cortado()) {
            if (q >= 0) {
                empurra(fimE.fora(0, 2, 0), 10, .9f, q, .4f);
            } else if (on) {
                empurra(a, 4, .7f, s, .35f);
            } else if (n > 6) {
                Tinta.dobra(mundo(c), 1.6f, .35f * su((n - 6) / 12), 0, 0);
            }
        }
        // the steam of his body, the dust at the sides of the beam and what the blast leaves
        float vapor = (.42f + .06f * sin(t * 9)) * su((t - INI) / .3f) * (1 - su(q / .7f)) * corta, fe = on ? su((bt - 1) / 4) * (1 - su(q / .7f)) * plano * corta : 0, ate = Math.min(ponta, 44);
        v.set("uCo", l == null ? 1.4f : l.getScale(), 1, vapor, on ? 1.6f * su(bt / 4) * (1 - su(q / .3f)) : 0).set("uBo", on && s < 1.3f ? Math.max(.001f, s) : 0, on ? .95f : 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
                .set("uFe", on ? ate : 0, fe, 0, 0).set("uEx", 0, 0, 0, 0).set("uLo", -4.6f, -1.2f, -5).set("uHi", 4.6f, on ? 5 : 5.6f, on && fe > .02f ? ate + 2 : 4.6f).set("uPiso", -3);
        volLiga = vapor > .02f || fe > .02f;
        vol2Liga = baixo && q > 0 && q < 2.5f;
        if (vol2Liga) {
            v2.set("uEx", 0, q, 0, 0);
        }
    }

    // Threads of light run into the ball and pebbles lift round him.
    private void carrega() {
        if (n > 5 && n < 24) {
            for (int i = agora(r, 78); i > 0; i--) {
                Vector3f d = KamePecas.esfera(r);
                d.y = r.f() * 1.7f - .7f;
                d.normalize();
                Vector3f de = new Vector3f(d).mul(1.3f + 2.1f * r.f()).add(c);
                de.y = Math.max(pe.y + .06f, de.y);
                float[] cor = r.f() < .5f ? new float[] {1.1f, 1.18f, 1.25f} : new float[] {.42f, .80f, 1.15f};
                suga.um(t, de, new Vector3f(d).mul(.3f).add(c), t, .2f + .2f * r.f(), .012f + .02f * r.f(), cor);
            }
        }
        if (n > 3 && n < 23 && temChao(pe, .8f)) {
            for (int i = agora(r, 60); i > 0; i--) {
                double w = r.d() * 6.283, q = .9 + 2.2 * r.d();
                Vector3f de = new Vector3f(pe).add(KamePecas.v3(Math.cos(w) * q, 0, Math.sin(w) * q));
                de.y = chao(de.x, de.z, pe.y, 1.5f);
                pedras.uma(t, new Vector3f(de).add(0, .02f, 0), KamePecas.v3(0, 1.6 + 2 * r.d(), 0), t, .8f + .4f * r.f(), (float) (.04 + .08 * r.d() * r.d()), de.y);
            }
        }
    }

    // What the beam throws up where its head goes by, and the lines that run with it.
    private void arrasta(float antes, float s) {
        for (int i = agora(r, 60); i > 0 && s > .1f; i--) {
            double w = r.d() * 6.283, q = 1.6 + 1.3 * r.d() * r.d();
            float x = (float) (Math.cos(w) * q), y = (float) (CORRE + Math.sin(w) * q), z = 1.5f + Math.max(1, ponta - 6) * r.f();
            float[] cor = r.f() < .55f ? new float[] {1.1f, 1.15f, 1.2f} : new float[] {.5f, .82f, 1.15f};
            corre.um(t, raio.fora(x, y, z), raio.fora(x * 1.05f, y, z + 3 + 4 * r.f()), t, .14f + .1f * r.f(), (float) (.016 + .026 * r.d() * r.d()), cor);
        }
        int quantos = ponta > antes + .5f ? n(Math.round(Math.min(12, ponta - antes) * 5)) : agora(r, 16);
        for (int i = quantos; i > 0; i--) {
            float z = quantos > 3 ? mx(Math.max(3, antes), ponta, r.f()) : Math.max(3, ponta - 3 * r.f()), lado = r.f() < .5f ? -1 : 1;
            Vector3f p = raio.fora(lado * (1 + .5f * r.f()), ALTO, z);
            float h = UltCena.chao(ancora, p.x, p.z, -9000);
            if (p.y - h > 3 || h > p.y + .5f) {
                continue;
            }
            p.y = h + .1f;
            pedras.uma(t, p, corpo.gira(lado * (1.5f + 4 * r.f()), 3 + 5 * r.f(), 3 + 4 * r.f()), (float) (t + .5 * r.d() * r.d() * .3), 1.1f + .5f * r.f(), (float) (.06 + .16 * r.d() * r.d()), h);
        }
    }

    @Override
    Vals doVolume(Vals own) {
        float zc = v.all("uFe")[1] > .02f ? v.all("uFe")[0] / 2 : 0;
        return corpo.olha(this, own).set("uVS", 0, 1.6f, zc, zc + 8);
    }

    @Override
    void malhas() {
        if (vol2Liga) {
            fimE.olha(this, v2);
        }
        solidas = !pedras.l.vazio() || !lascas.l.vazio();
        soltos(pedras.l, lascas.l);
    }

    @Override
    void frente() {
        float s = solta < 0 ? -1 : t - solta, q = est < 0 ? -1 : t - est, bt = s * 20;
        soltos(suga.l);
        if (bt < 1.2f && n > 3) {
            float g = (.06f + .36f * su((n - 3) / 19) + .02f * sin(t * 40)) * (1 + 1.6f * su((bt + .5f) / 1.2f) * (s < 0 ? 0 : 1)) * corta;
            carga.u.set("uC", c.x, c.y, c.z).set("uRa", olhos ? g * .6f : g, 0, 0, 0).set("uCob", .8f);
            carga.desenha(this, null);
        }
        if (s >= 0 && temFeixe && q < .28f) {
            float rab = q > 0 ? mx(MA, Math.max(MA, ponta - .6f), eo(q / .26f, 1.6f)) : MA - .15f, k = (q > 0 ? 1 - su(q / .28f) : eo(bt / 3, 2)) * (1 + .06f * sin(t * 26));
            float g = Math.max(.25f, 1.75f * eo(bt / 4.5f, 1.5f) * (1 + .04f * sin(t * 33))) * (q > 0 ? 1 - .6f * su(q / .28f) : 1) * corta * (olhos ? .6f : 1) * com.starkinhon.battlegroundsmod.client.fx.ClashFx.grossura(feixe), p = Math.max(ponta, rab + .3f);
            if (g > .02f) {
                luz.desenha(this, raio, halo.set("uJ", rab, p, CORRE, k).set("uRa", g, 1, 2, 0).set("uCob", .45f));
                luz.desenha(this, raio, capa.set("uJ", rab, p, CORRE, k).set("uRa", g, 1, 1, 0).set("uCob", .85f));
                luz.desenha(this, raio, luz.u.set("uJ", rab, p, CORRE, k).set("uRa", g, 1, 0, 0).set("uCob", .8f));
            }
        }
        if (s >= 0 && q < .1f) {
            soltos(corre.l);
        }
        if (q >= 0 && q < .7f) {
            carga.desenha(this, fimE, clarao.set("uC", 0, 1.2f, 0).set("uRa", 1.4f + 1.9f * eo(q / .22f, 2.4f), 1, .28f * (1 - su((q - .1f) / .6f)), 0).set("uCob", .4f));
        }
        if (q >= 0 && q < .95f) {
            petalas.u.set("uC", 0, .1f, 0).set("uE", 1.6f + 3.2f * eo(q / .22f, 2.4f) + .8f * q, su((q - .12f) / .6f), cl((q - .16f) / .74f, 0, 1), 1);
            petalas.desenha(this, fimE);
        }
    }

    @Override
    void livra() {
        super.livra();
        luz.livra();
        carga.livra();
        petalas.livra();
    }
}
