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
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Hastes;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Raio;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.world.phys.Vec3;

// Big Bang Attack (X): a ball of blue light in the open palm, threads turning round it and straight beams out of it as the charge
// ends; where it lands it swells into seven rings turning against each other that part, rise and thin out.
final class AtoBigBang extends AtoVegeta {
    private static final float R = 6.4f;

    private final int id;
    private final UltGl.Sorte r = new UltGl.Sorte(31);
    private final Bola bola = new Bola(1, VegetaPecas.AZUL);
    private final Fios fios = new Fios(r, 6, .24f, .62f, 1.35f);
    private final Hastes hastes = new Hastes(.14f, .50f, 1.35f);
    private final Raio rasto = new Raio(VegetaPecas.AZUL, .9f, .6f, 30, 0, 70, 24);
    private final Estouro aneis = lote2(new Estouro(Forma.ANEIS, VegetaPecas.AZUL));
    private final Gotas puxa = new Gotas(VegetaPecas.AZUL, 0, true), gotas = new Gotas(VegetaPecas.AZUL, 13, false);
    private final Fumaca fumo = Fumaca.terra(4, .45f, .8f, 1.1f);
    private float solta = -1, sumiu = -1, raio;
    private final Vector3f p = new Vector3f(), de = new Vector3f(), rumo = new Vector3f(0, 0, 1), mira = new Vector3f(0, 0, 1);

    AtoBigBang(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(VegetaNet.BIG_BANG, dono, pos, dir, VegetaPecas.AZUL, agora);
        this.id = id;
        lote(puxa.l);
        lote(gotas.l);
        lote(fumo.l);
        lote(hastes.l);
        p.set(pe).add(0, 1.4f, 0);
        mira.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
        for (int i = n(46); i > 0; i--) {
            Vector3f d = VegetaPecas.un(r);
            d.z = d.z * .6f + .25f;
            puxa.puxa(t, vai(d.x, d.y, d.z).mul(.9f + 1.5f * r.f()), 1.2f + 1.6f * r.f(), INI + .04f + .55f * r.f(), .22f + .2f * r.f(), .025f + .05f * r.f(), .22f);
        }
        for (int i = 0; i < 26; i++) {
            float e = i / 26f;
            double a = r.d() * 6.283;
            boolean cunha = r.f() < .45f;
            double y = (Math.sin(a) < -.35 && r.f() < .6f ? -1 : 1) * Math.sin(a);
            hastes.um(vai(Math.cos(a), y, (r.d() - .5) * 1.1).normalize(), INI + .55f + .25f * e, .3f + .3f * r.f(), (cunha ? .032f + .034f * r.f() : .013f + .012f * r.f()) * (.6f + .4f * e),
                    (3 + 5 * r.f()) * (.6f + .4f * e), cunha ? 2.6f : 1.4f);
        }
    }

    private Estouro lote2(Estouro e) {
        lote(e.l);
        return e;
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.BIG_BANG && id == this.id || kind == CargaNet.BIG_BANG && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            solta = t;
            de.set(rel(pos));
        } else if (fase == 2 && est < 0) {
            explode(rel(pos), valor);
        }
    }

    private void explode(Vector3f b, float chao) {
        if (solta < 0) {
            solta = t;
            de.set(p);
        }
        onde(b, chao, R);
        p.set(b);
        aneis.um(t, new Vector3f(c).add(0, .8f, 0), est, R, 1.7f, .16f, .23f, CIMA);
        Vector3f m = new Vector3f(c).add(0, 1.1f, 0);
        for (int i = n(150); i > 0; i--) {
            Vector3f d = VegetaPecas.un(r);
            d.y = Math.abs(d.y) * .9f + .1f;
            gotas.joga(t, new Vector3f(d).mul(2.5f).add(m), d.mul(9 + 16 * r.f()), est + .02f + .08f * r.f(), .5f + .9f * r.f(), .06f + .16f * r.f() * r.f(), .1f);
        }
        if (baixo) {
            for (int i = 0, n = n(54); i < n; i++) {
                double a = i * 2.4 + r.d(), q = 2 + 5 * Math.sqrt(r.d()), x = Math.cos(a), z = Math.sin(a);
                fumo.um(t, VegetaPecas.v3(c.x + x * q, c.y - .4 + .6 * r.d(), c.z + z * q), VegetaPecas.v3(x * (1 + 3 * r.d()), .9 + 1.8 * r.d(), z * (1 + 3 * r.d())), est + .5f + .6f * r.f(),
                        1.2f + 1.3f * r.f(), .6f + 1.25f * r.f());
            }
        }
    }

    @Override
    float fim() {
        return est < 0 ? falou + .8f : est + 3.4f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = est < 0 ? -1 : t - est, k = su((t - INI) / .8f);
        if (est < 0) {
            DbFx.Ponto o = DbFx.ponto(SubNet.BIG_BANG, id, UltCena.parcial());
            if (o != null && !o.fim()) {
                falou = t;
                p.set(rel(o.pos()));
                if (solta < 0) {
                    mira();
                    if (olhos()) {
                        // through his own eyes it sits lower, or he would see nothing else
                        p.add(0, -.5f * k, 0);
                    }
                }
            } else if (solta >= 0 && sumiu < 0 && t > falou + .1f) {
                sumiu = t;
            }
            raio = (.03f + .67f * k) * corta * (sumiu < 0 ? 1 : 1 - su((t - sumiu) / .15f));
        } else {
            raio = 0;
        }
        puxa.alvo(p);
        rumo.set(p).sub(de);
        brasa(R, .55f);
        if (q > 0) {
            clareia(new Vector3f(c).add(0, 2.5f, 0), 1.35f * exp(-q * 2.6f) + .3f * (1 - su((q - .5f) / .9f)), 11, 3);
            onda(new Vector3f(c).add(0, 1.1f, 0), 12, q, .35f);
            if (baixo) {
                anel(c, q - .05f, 1.7f, 12, 1.9f, 16);
            }
        } else {
            clareia(p, .55f * k * (sumiu < 0 ? 1 : 0), 3.6f, .7f);
        }
        v.set("uVento", q > 0 ? 1.8f * exp(-q * 2) : 0);
    }

    private void mira() {
        if (entidade() != null) {
            Vec3 o = entidade().getLookAngle();
            mira.set((float) o.x, (float) o.y, (float) o.z);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        if (solta < 0 && !cortado() && !olhos()) {
            soltos(puxa.l);
        }
        soltos(fumo.l, aneis.l, gotas.l);
    }

    @Override
    void frente() {
        float giro = t * 1.6f + 1.5f * su((t - INI) / .8f), k = su((t - INI) / .8f), l = rumo.length();
        if (solta >= 0 && l > .5f) {
            rasto.desenha(this, t, de, rumo.div(l), Math.max(0, l - 9), l, .46f, est >= 0 ? su((t - est + .02f) / .2f) : sumiu >= 0 ? su((t - sumiu) / .2f) : 1 - corta);
        }
        bola.desenha(this, p, raio, giro, -.05f + .12f * k, .5f + .5f * k);
        fios.bola(this, t, p, raio, INI, solta < 0 ? 1 - corta : cl((t - solta) / .9f, 0, 1));
        if (!cortado() || solta >= 0) {
            hastes.desenha(this, t, solta < 0 ? INI + 9 : solta, p, raio, 2.2f * (t - INI), mira);
        }
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
        fios.livra();
        rasto.livra();
    }
}
