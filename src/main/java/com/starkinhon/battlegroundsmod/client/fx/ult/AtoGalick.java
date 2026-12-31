// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Estouro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Raio;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.world.phys.Vec3;

// Galick Gun (C): purple ki boiling between his hands; let go, a braided beam with threads turning round it (thin when quick, thick
// when charged) that ends in a crown of torn petals.
final class AtoGalick extends AtoVegeta {
    private final int bola, feixe;
    private final UltGl.Sorte r = new UltGl.Sorte(43);
    private final Bola mao = new Bola(2, VegetaPecas.ROXO);
    private final Gotas puxa = new Gotas(VegetaPecas.ROXO, 0, true), gotas = new Gotas(VegetaPecas.ROXO, 15, false);
    private final Estouro coroa = new Estouro(Forma.COROA, VegetaPecas.ROXO);
    private final Fumaca fumo = Fumaca.terra(9, .8f, .45f, 1);
    private final Lascas pedras;
    private Raio raio;
    private Fios fios;
    private boolean grande, olhos;
    private float solta = -1, acaba = -1, blast, grosso, longe;
    private final Vector3f a = new Vector3f(), b = new Vector3f(), d = new Vector3f(0, 0, 1);

    AtoGalick(int dono, Vec3 pos, Vec3 dir, int bola, int feixe, double agora) {
        super(VegetaNet.GALICK, dono, pos, dir, VegetaPecas.ROXO, agora);
        this.bola = bola;
        this.feixe = feixe;
        lote(puxa.l);
        lote(gotas.l);
        lote(coroa.l);
        lote(fumo.l);
        a.set(pe).add(0, 1.2f, 0);
        b.set(a);
        Vec3 pes = entidade() == null ? pos : entidade().position();
        pedras = new Lascas(41, pes, n(42), 4.2f, INI + .4f, 1.4f, .7f, 1.5f, .07f, .16f);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_BALL && id == bola || kind == SubNet.KI_BEAM && id == feixe || kind == CargaNet.GALICK && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float chao) {
        if (fase == 1) {
            solta = t;
            grande = valor > .5f;
            raio = new Raio(VegetaPecas.ROXO, grande ? .55f : 1.1f, 1, grande ? 34 : 44, grande ? .07f : .04f, 120, 32);
            fios = new Fios(r, grande ? 20 : 12, grande ? 26 : 34, grande ? 6 : 4.5f, grande ? .7f : 1, new float[] {.52f, .05f, 1.25f});
        } else if (fase == 2 && est < 0) {
            explode(rel(pos), valor, chao);
        } else if (fase == 3 && acaba < 0) {
            // a clash took it
            acaba = t;
        }
    }

    private void explode(Vector3f p, float alcance, float chao) {
        blast = alcance;
        onde(p, chao, alcance);
        acaba = t;
        b.set(p);
        float e = blast / 4.4f, rb = grande ? 3.2f : 1.4f;
        if (grande) {
            coroa.um(t, new Vector3f(c).add(0, -.2f, 0), est, blast, 1.45f, .22f, .37f, vai(.05, 1, .22));
            coroa.um(t, new Vector3f(c).add(0, -.5f, 0), est + .05f, blast * .62f, .95f, .15f, .71f, vai(-.1, 1, .05));
        } else {
            coroa.um(t, new Vector3f(c).add(0, .3f, 0), est, blast, .8f, .15f, .52f, vai(0, 1, .3));
        }
        for (int i = n(grande ? 150 : 40); i > 0; i--) {
            double n = r.d() * 6.283, k = .35 + .65 * r.d(), x = Math.cos(n), z = Math.sin(n);
            gotas.joga(t, perto(c, x * .6 * e, .6, z * .6 * e), vai(x * k * 13, 8 + 12 * r.d(), z * k * 13 + 3).mul(.45f + .55f * e), est + .02f + .1f * r.f(), .6f + .8f * r.f(),
                    (.05f + .15f * r.f() * r.f()) * (.5f + .5f * e), .11f);
        }
        if (baixo) {
            for (int i = 0, n = n(grande ? 34 : 9); i < n; i++) {
                double n2 = i * 2.4 + r.d(), q = rb * Math.sqrt(r.d()), x = Math.cos(n2), z = Math.sin(n2);
                fumo.um(t, VegetaPecas.v3(c.x + x * q, c.y - .3 + .5 * r.d(), c.z + z * q), VegetaPecas.v3(x * 2 * e, .8 + 1.4 * r.d(), z * 2 * e), est + .3f + .4f * r.f(), 1 + 1.1f * r.f(),
                        (.6f + .9f * r.f()) * (.35f + .65f * e));
            }
        }
    }

    @Override
    float fim() {
        return est < 0 ? falou + .9f : est + (grande ? 2.9f : 2.2f);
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
        if (q < 0) {
            DbFx.Ponto o = DbFx.ponto(SubNet.KI_BALL, bola, UltCena.parcial());
            if (o != null && !o.fim()) {
                falou = t;
                a.set(rel(o.pos()));
                if (olhos()) {
                    // at the hip, out of his own eyes' way
                    a.y -= .4f;
                }
            }
            float k = su((t - INI) / 2);
            grosso = (.26f + .3f * k + .03f * sin(t * 32)) * su((t - INI) / .12f) * corta;
            // what gathers round his hands goes on for as long as he holds
            if (!cortado()) {
                for (int i = agora(r, 56); i > 0; i--) {
                    puxa.puxa(t, VegetaPecas.un(r).mul(.7f + (.8f + .7f * k) * r.f()), 2 + 2.4f * r.f(), t, .22f + .25f * r.f(), .02f + .05f * r.f(), .2f);
                }
            }
            puxa.alvo(a);
            clareia(a, (.2f + .4f * k) * corta, 2 + 1.6f * k, .5f);
            v.set("uVento", 0);
            return;
        }
        if (acaba < 0) {
            DbFx.Feixe f = DbFx.feixe(feixe, UltCena.parcial());
            if (f != null && !f.fim()) {
                falou = t;
                a.set(rel(f.de()));
                b.set(rel(f.ate()));
                olhos = olhos();
                if (olhos) {
                    a.y -= grande ? .8f : .45f;
                }
            } else if (t > falou + .25f) {
                acaba = t;
            }
        }
        d.set(b).sub(a);
        longe = d.length();
        if (longe > .05f) {
            d.div(longe);
            rumo(d.x, d.z);
        }
        float rr = (grande ? .82f : .3f) * (olhos ? .6f : 1);
        grosso = rr * su(q / .06f + .3f) * (1 + .05f * sin(t * 18)) * com.starkinhon.battlegroundsmod.client.fx.ClashFx.grossura(feixe);
        float mo = morre();
        if (acaba < 0 && !cortado() && longe > 2) {
            // what splashes off whoever is in front of it
            for (int i = q > (grande ? .2f : .1f) ? agora(r, grande ? 100 : 66) : 0; i > 0; i--) {
                double n = r.d() * 6.283;
                gotas.joga(t, perto(b, Math.cos(n) * rr * .8, Math.sin(n) * rr * .7, -.4), vai(Math.cos(n) * (5 + 6 * r.d()), Math.sin(n) * 5 + 3, -4 - 7 * r.d()), t, .25f + .3f * r.f(), .04f + .08f * r.f(), .14f);
            }
            for (int i = agora(r, grande ? 34 : 24); i > 0; i--) {
                rasto(r, fumo, a, d, 1.6f + (longe - 2) * r.f(), .7f + rr * .5f, 1 + 1.6f * r.f(), .35f + .5f * r.f(), .8f, t, .7f + .7f * r.f(), (.25f + .4f * r.f()) * (grande ? 1 : .6f));
            }
        }
        brasa(grande ? 3.2f : 1.4f, .7f);
        if (w > 0) {
            clareia(new Vector3f(c).add(0, 1.8f, 0), (1.25f * exp(-w * 3) + .25f * (1 - su((w - .4f) / .7f))) * (grande ? 1 : .6f), grande ? 8 : 3.5f, 1.5f);
            onda(new Vector3f(c).add(0, 1, 0), grande ? 8 : 3.5f, w, .3f);
            if (baixo) {
                anel(c, w - .04f, grande ? 1.4f : .8f, grande ? 7.5f : 3, grande ? 1.3f : .6f, 14);
            }
        } else {
            clareia(new Vector3f(d).mul(longe * .75f).add(a), .75f * (1 - mo), grande ? 6 : 3, .8f);
        }
        v.set("uVento", w > 0 ? 1.2f * exp(-w * 2) : 0);
    }

    // how far gone the beam is
    private float morre() {
        float f = acaba >= 0 ? acaba : cortado() ? tc : 1e9f;
        return su((t - f) / (grande ? .26f : .18f));
    }

    @Override
    void malhas() {
        solidas = true;
        if (solta < 0 && !cortado() && !olhos()) {
            soltos(puxa.l);
        }
        soltos(fumo.l, coroa.l, gotas.l);
    }

    @Override
    void frente() {
        if (solta < 0) {
            float k = su((t - INI) / 2);
            mao.desenha(this, a, grosso, t * 2.2f + 2 * k * k, .1f * k, .7f + .6f * k);
            return;
        }
        float mo = morre(), f = acaba >= 0 ? acaba : tc;
        if (mo < 1 && raio != null) {
            raio.desenha(this, t, a, d, mo > 0 ? (longe - .3f) * su((t - f) / .2f) : olhos ? 1 : 0, longe, grosso, mo);
            fios.feixe(this, t, a, d, longe, olhos ? 0 : grosso, mo);
        }
    }

    @Override
    void livra() {
        super.livra();
        mao.livra();
        if (raio != null) {
            raio.livra();
            fios.livra();
        }
    }
}
