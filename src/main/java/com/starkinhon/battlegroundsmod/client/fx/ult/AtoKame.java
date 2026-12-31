// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Raio;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Kamehameha (Z), blue, and red and twice as big in the Kaioken: a beam of light that comes apart in jets where it ends. The rays
// and threads of the charge are GokuFx's, as they were.
final class AtoKame extends AtoGoku {
    private final boolean kaio;
    private final int bola, feixe, pal;
    // its beam was seen
    private boolean saiu;
    private final UltGl.Sorte r;
    private final Raio raio;
    private final Bola ponta, mao, clarao;
    private final Lote jatos;
    private final Poeira poeira = new Poeira(5);
    private final Gotas gotas;
    private final Lascas pedras;
    private float solta = -1, est = -1, bl, grosso;
    private final Vector3f a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), rumo = new Vector3f(0, 0, 1);
    private boolean baixo, olhos;
    private float rf, fr;

    AtoKame(boolean kaio, int dono, Vec3 pos, Vec3 dir, int bola, int feixe, double agora) {
        super(kaio ? GokuNet.KAME_KAIO : GokuNet.KAME, dono, pos, dir, agora);
        this.kaio = kaio;
        this.bola = bola;
        this.feixe = feixe;
        pal = kaio ? GokuPecas.VERMELHO : GokuPecas.AZUL;
        r = new UltGl.Sorte(41 + pal);
        if (kaio) {
            cor(1, .10f, .04f);
        }
        bloom = kaio ? .26f : .32f;
        raio = new Raio(pal, 3.6f, false);
        ponta = new Bola(pal, 3.4f, 1);
        mao = new Bola(pal, 3.4f, 0);
        clarao = new Bola(pal, 3, 0);
        jatos = lote(GokuPecas.jatos(pal));
        gotas = new Gotas(pal);
        lote(poeira.l);
        lote(gotas.l);
        a.set(pe);
        b.set(pe);
        Vec3 pes = entidade() == null ? pos : entidade().position();
        pedras = new Lascas(41 + pal, pes, n(kaio ? 64 : 34), kaio ? 5.2f : 4.4f, t + (kaio ? .1f : 1.1f), 1.5f, .5f, 1.6f, .08f, .13f);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_BALL && id == bola || kind == SubNet.KI_BEAM && id == feixe;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float grosso) {
        if (fase == 1) {
            solta = t;
            estala(rel(pos), kaio ? 0xFFCCB3 : 0xCCF2FF, .12f, 2, 0, 0);
            Vector3f p = pes();
            if (temChao(p, 2)) {
                poeira.roda(r, t, n(18), p, t + .02f, .05f, .7f, kaio ? 9 : 6, 1, .9f, kaio ? .48f : .34f);
            }
        } else if (fase == 2 && est < 0) {
            explode(rel(pos), valor, grosso);
        }
    }

    // bl: how far the blast reaches; g: how thick the beam got
    private void explode(Vector3f p, float alcance, float g) {
        est = t;
        bl = alcance;
        if (solta < 0) {
            solta = t - 1;
        }
        b.set(p);
        float h = borda(p, 3 + g);
        baixo = p.y - h < 4 && h - p.y < 6;
        c.set(p.x, baixo ? h : p.y - .5f, p.z);
        Vector3f d = new Vector3f(b).sub(a);
        rumo(d.x, d.z);
        float cr = (3.2f + 1.4f * g) * (kaio ? 1.3f : 1);
        GokuPecas.parte(jatos, r, n(kaio ? 19 : 15), new Vector3f(c).add(0, .6f, 0), bl, rx, rz, est, 1.15f, bl * (kaio ? .085f : .125f), false,
                (x, z) -> baixo ? chao(x, z, c.y, 7) + .1f : c.y - bl * .9f);
        if (baixo) {
            poeira.roda(r, t, n(40), c, est + .10f, .2f, cr * 1.05f, bl * 3.3f, 1.2f, 1.7f, bl * .17f);
            poeira.leva(r, t, n(14), new Vector3f(c).add(0, .2f, 0), est + .75f, .5f, cr * .6f, false, 2, 4.5f, 1.9f, bl * .24f, -1, 0, .05f);
        }
        for (int i = n(70); i > 0; i--) {
            double an = r.d() * 6.283, f = bl * (1 + 1.6 * r.d()), s = Math.sin(an), k = Math.cos(an);
            gotas.um(t, GokuPecas.v3(c.x + k * cr * .4, c.y + .4, c.z + s * cr * .4), GokuPecas.v3(k * f, bl * (1.8 + 2.6 * r.d()), s * f), est + .04f + .12f * r.f(), .7f + .6f * r.f(),
                    (.05f + .15f * r.f() * r.f()) * bl / 4, bl * 3.4f);
        }
        estala(c, kaio ? 0xFFD9C7 : 0xD9F7FF, .16f, 3, .25f, 4);
        Tinta.treme(mundo(c), kaio ? .22 : .16, 5);
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.2f : est + 2.7f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = solta < 0 ? cortado() ? th : -1 : t - solta;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, solta < 0 ? tc : solta, q);
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = solta < 0 ? -1 : t - solta, w = est < 0 ? -1 : t - est;
        rf = 0;
        if (w < 0 && q < 0) {
            DbFx.Ponto p = DbFx.ponto(SubNet.KI_BALL, bola, UltCena.parcial());
            if (p != null && !p.fim()) {
                a.set(rel(p.pos()));
                falou = t;
            }
            float k = su((t - INI) * .4f), big = kaio ? 2 : 1;
            grosso = (.06f + .16f * k) * big * (1 + .05f * sin(t * 40)) * su((t - INI) / .15f) * corta;
            // in the Kaioken his own aura is the light there
            luz(a, .2f, 5 + 9 * k * k, (.05f + .95f * k * k) * (kaio ? .08f : .85f) * (.94f + .06f * sin(t * 23)));
            v.set("uVento", .35f * k);
            return;
        }
        if (w < 0) {
            DbFx.Feixe f = DbFx.feixe(feixe, UltCena.parcial());
            if (f != null && !f.fim()) {
                falou = t;
                a.set(rel(f.de()));
                b.set(rel(f.ate()));
                grosso = f.raio() * (kaio ? .36f : .42f) * com.starkinhon.battlegroundsmod.client.fx.ClashFx.grossura(feixe);
                saiu = true;
                // through his own eyes it leaves from lower down and thinner, or he would see nothing else
                olhos = FxAnchor.firstPersonSelf(dono);
                if (olhos) {
                    grosso *= .6f;
                    a.y -= .45f + grosso * .8f;
                }
            }
        }
        rumo.set(b).sub(a);
        float l = rumo.length();
        if (l > .05f) {
            rumo.div(l);
        }
        fr = l;
        // a clash took it: it goes out without a blast of its own
        float some = saiu && w < 0 ? 1 - cl((t - falou - .06f) / .16f, 0, 1) : 1;
        rf = grosso * su(q / .06f + .3f) * (1 + .05f * sin(t * 61)) * corta * some;
        if (w < 0) {
            if (!cortado() && fr > 4) {
                rasto(fr);
            }
            luz(new Vector3f(rumo).mul(Math.min(fr, 9)).add(a), Math.max(.2f, rf), 11, .85f + .5f * exp(-q * 9));
            luz2(new Vector3f(rumo).mul(Math.max(0, fr - 1.5f)).add(a).add(0, 1.2f, 0), 8, .45f);
            v.set("uVento", .9f);
        } else {
            luz(new Vector3f(c).add(0, 1.5f + bl * .5f, 0), 1, bl * 2.4f, 1.35f * exp(-w * 3.4f));
            v.set("uVento", 1.8f * exp(-w * 2));
            if (baixo) {
                anel(c, w - .04f, 1.5f, bl * 1.9f, 1 + bl * .12f, 14);
            }
            onda(new Vector3f(c).add(0, 1.5f, 0), bl * 2.6f, w, .5f);
        }
    }

    // The beam drags the dust of the ground it runs over.
    private void rasto(float ate) {
        float big = kaio ? 2 : 1;
        for (int i = agora(r, 22); i > 0; i--) {
            float z = 3 + (ate - 4) * r.f(), s = r.f() < .5f ? 1 : -1;
            Vector3f p = new Vector3f(rumo).mul(z).add(a);
            float lado = s * (.5f + .5f * r.f()) * big * .7f, fora = s * (3 + 3 * r.f());
            // beside the furrow it opens, not down in it
            Vector3f beira = GokuPecas.vira(s * (1 + big), 0, 0, rx, rz).add(p);
            float h = UltCena.chao(ancora, beira.x, beira.z, -9000);
            if (p.y - h > 2.2f + big * .5f || h > p.y + 1) {
                continue;
            }
            poeira.um(t, GokuPecas.vira(lado, 0, 0, rx, rz).add(p.x, h + .1f, p.z), GokuPecas.vira(fora, 1.5 * r.d(), 3 * r.d(), rx, rz), t, .8f + .5f * r.f(), (.28f + .3f * r.f()) * (kaio ? 1.5f : 1), h + .05f);
        }
    }

    @Override
    void malhas() {
        solidas = !gotas.l.vazio();
        soltos(gotas.l);
    }

    @Override
    void frente() {
        float q = solta < 0 ? -1 : t - solta, w = est < 0 ? -1 : t - est;
        if (q < 0) {
            mao.desenha(this, t * 1.6f, a, grosso, 0);
            return;
        }
        float sai = su(w / .22f);
        if (w < .22f) {
            // where it ends it lets go of his hands and runs in
            raio.desenha(this, t, a, b, rf * (1 - .55f * sai), w < 0 ? olhos ? 1.2f : 0 : Math.min(fr, fr * eo(w / .22f, 1.6f)), fr, .5f, 1);
        }
        if (w < .06f && fr > .3f) {
            ponta.rumo(rumo);
            ponta.desenha(this, t * 2, b, rf * 1.6f * (w > 0 ? 1 + w * 8 : 1), 0);
        }
        if (w < .1f && !olhos) {
            mao.desenha(this, t * 3, a, rf * 1.35f * (1 + .6f * exp(-q * 14)) * (1 - su(w / .1f)), 0);
        }
        if (w > 0) {
            if (w < .7f) {
                clarao.desenha(this, t * 2, new Vector3f(c).add(0, .5f + bl * .12f, 0), bl * .40f * eo(w / .09f, 2) * (1 - .6f * su((w - .1f) / .8f)), su((w - .1f) / .58f));
            }
            soltos(jatos);
        }
        soltos(poeira.l);
    }

    @Override
    void livra() {
        super.livra();
        raio.livra();
        ponta.livra();
        mao.livra();
        clarao.livra();
    }
}
