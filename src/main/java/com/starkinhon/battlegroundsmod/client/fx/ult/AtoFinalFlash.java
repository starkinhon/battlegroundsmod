// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Estouro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Raio;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Risco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.world.phys.Vec3;

// Final Flash (V): a golden ball in each open hand throwing thick bolts, dust rolling round him; hands together, a huge beam in a
// braid of light, threads turning round it, blue bolts and dust on both sides, that leaves a hot furrow and ends in long tongues blown
// the way it went. He has no aura in it.
final class AtoFinalFlash extends AtoVegeta {
    private static final float R = 1.5f, BLAST = 8.6f, JUNTA = INI + 4.2f, VOLTA = .8f;

    private final int direita;
    private final UltGl.Sorte r = new UltGl.Sorte(91);
    private final Bola mao = new Bola(0, VegetaPecas.OURO), mao2 = new Bola(0, VegetaPecas.OURO);
    private final Clarao luz = new Clarao(), luz2 = new Clarao();
    private final Gotas puxa = new Gotas(VegetaPecas.OURO, 0, true), puxa2 = new Gotas(VegetaPecas.OURO, 0, true), gotas = new Gotas(VegetaPecas.OURO, 14, false);
    private final Fumaca fumo = new Fumaca(12, new float[] {.90f, .75f, .54f}, new float[] {.52f, .37f, .25f}, new float[] {1, .62f, .12f});
    private final Estouro sopro = new Estouro(Forma.SOPRO, VegetaPecas.OURO);
    private final Raio raio = new Raio(VegetaPecas.OURO, .20f, .9f, 46, .035f, 150, 44);
    private final Fios fios = new Fios(r, 26, 34, 9, .5f, new float[] {1.28f, .74f, .02f});
    private final Raios carga;
    private Raios volta;
    private final Lascas pedras;
    private float solta = -1, acaba = -1, longe, grosso, base, r0;
    private boolean olhos, junto, vala, poeira;
    private final Vector3f a = new Vector3f(), e = new Vector3f(), b = new Vector3f(), d = new Vector3f(0, 0, 1);

    AtoFinalFlash(int dono, Vec3 pos, Vec3 dir, int direita, double agora) {
        super(VegetaNet.FINAL_FLASH, dono, pos, dir, VegetaPecas.OURO, agora);
        this.direita = direita;
        lote(puxa.l);
        lote(puxa2.l);
        lote(gotas.l);
        lote(fumo.l);
        lote(sopro.l);
        a.set(vai(-.95, 1.3, 0)).add(pe);
        e.set(vai(.95, 1.3, 0)).add(pe);
        suga(r, puxa, n(130), INI + .2f, 3.6f, .6f, 1.3f, 2, 2.2f, .25f, .045f);
        suga(r, puxa2, n(130), INI + .2f, 3.6f, .6f, 1.3f, -2, -2.2f, .25f, .045f);
        List<Risco> l = new ArrayList<>();
        for (int k = 0; k < 90; k++) {
            float q = k / 90f, j = k > 78 ? 1 : 0, taxa = .30f + 1.3f * q + .9f * j;
            for (int i = (int) taxa + (r.f() < taxa % 1 ? 1 : 0); i > 0; i--) {
                Vector3f x = r.f() < .2f ? VegetaPecas.un(r).mul(.6f).add(0, -1.4f, 0).normalize() : VegetaPecas.un(r);
                // few go back at him
                if (x.z < -.2f) {
                    x.z *= -.5f;
                }
                l.add(new Risco(new Vector3f(), r.f() < .5f ? 1 : 2, vai(x.x, x.y, x.z).normalize(), (3.2f + 7 * r.f()) * (.5f + .8f * q) * (1 + .4f * j), (.045f + .06f * r.f()) * (.6f + .6f * q) * (1 + .35f * j),
                        INI + .15f + k * .048f, .11f + .09f * r.f()));
            }
        }
        carga = new Raios(r, l, .75f, .95f, new float[] {1.2f, .92f, .08f}, new float[] {1.1f, .72f, .02f}, false);
        Vec3 pes = entidade() == null ? pos : entidade().position();
        pedras = new Lascas(91, pes, n(64), 6, INI + .6f, 3, .9f, 2, .07f, .16f);
        poeira = temChao(pe, 1.5f);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_BALL && (id == direita || id == direita + 1) || kind == SubNet.KI_BEAM && id == direita + 2 || kind == CargaNet.FINAL_FLASH && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            solta = t;
            // blue bolts round the beam: a few of them that come back at other places, so that the clash may hold it for long
            List<Risco> l = new ArrayList<>();
            for (int i = 0, n = n(110); i < n; i++) {
                double g = r.d() * 6.283, q = 2.15 + .8 * r.d();
                l.add(new Risco(VegetaPecas.v3(Math.cos(g) * q, Math.max(Math.sin(g) * q, -1.2), 37 * r.d()), 0,
                        VegetaPecas.v3(-Math.sin(g) * .7, Math.cos(g) * .7, r.f() < .5f ? 1 : -1).normalize(), 2.5f + 4.5f * r.f(), .075f + .075f * r.f(), VOLTA * i / n, .10f + .09f * r.f()));
            }
            volta = new Raios(r, l, .6f, .8f, new float[] {.04f, .40f, 1.45f}, new float[] {0, .20f, 1.35f}, true);
            Vector3f p = pes();
            base = p.y;
            vala = temChao(p, 3);
            if (vala) {
                // (not over his own eyes)
                for (int i = olhos() ? 16 : 0; i < 16; i++) {
                    double g = i / 16.0 * 6.283 + r.d() * .3, x = Math.cos(g), z = Math.sin(g);
                    fumo.um(t, VegetaPecas.v3(p.x + x * .8, p.y + .05, p.z + z * .8), VegetaPecas.v3(x * 5, .3 + .4 * r.d(), z * 5), t + .02f * r.f(), .7f + .5f * r.f(), .3f + .35f * r.f());
                }
            }
        } else if (fase == 2 && est < 0) {
            explode(rel(pos), valor);
        } else if (fase == 3 && acaba < 0) {
            acaba = t;
        }
    }

    private void explode(Vector3f p, float chao) {
        onde(p, chao, BLAST);
        acaba = t;
        b.set(p);
        sopro.um(t, new Vector3f(c).add(0, .6f, 0), est, BLAST * .84f, 2, .26f, .44f, vai(0, .30, 1));
        for (int i = n(240); i > 0; i--) {
            double g = r.d() * 6.283, k = r.d(), x = Math.cos(g), z = Math.sin(g);
            gotas.joga(t, perto(c, x * 3, 1.5 + 2 * r.d(), z * 3), vai(x * 14 * k, 6 + 14 * r.d(), 8 + 20 * r.d()), est + .03f + .15f * r.f(), .7f + r.f(), .08f + .22f * r.f() * r.f(), .1f);
        }
        if (baixo) {
            for (int i = 0, n = n(60); i < n; i++) {
                double g = i * 2.4 + r.d(), q = 9 * Math.sqrt(r.d()), x = Math.cos(g), z = Math.sin(g);
                fumo.um(t, perto(c, x * q, -1 + .8 * r.d(), z * q + 1), vai(x * 3, .9 + 2 * r.d(), z * 3 + 2), est + .6f + .7f * r.f(), 1.3f + 1.5f * r.f(), .9f + 1.5f * r.f());
            }
        }
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.2f : est + 4;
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
        brasa(BLAST, 3.4f);
        if (q < 0) {
            float k = su((t - INI - .3f) / 3);
            junto = t > JUNTA;
            DbFx.Ponto o = DbFx.ponto(SubNet.KI_BALL, direita, UltCena.parcial()), m = junto ? o : DbFx.ponto(SubNet.KI_BALL, direita + 1, UltCena.parcial());
            if (o != null && !o.fim()) {
                falou = t;
                a.set(rel(o.pos()));
            }
            if (m != null && !m.fim()) {
                e.set(rel(m.pos()));
            }
            r0 = (junto ? mx(.32f, .6f, su((t - JUNTA) / .25f)) : (.12f + .20f * k) * su((t - INI) / .3f)) * corta;
            float g = (t - INI - .3f) / 4;
            for (int i = poeira && g > 0 && g < 1 && !cortado() ? agora(r, 17 + 12 * g) : 0; i > 0; i--) {
                // the dust rolling round him, more and more of it
                double n = r.d() * 6.283, s = 1.1 + 1.6 * r.d(), x = Math.cos(n), z = Math.sin(n), h = 1.6 + 3.4 * r.d();
                fumo.um(t, VegetaPecas.v3(pe.x + x * s, pe.y + .1, pe.z + z * s), VegetaPecas.v3(x * h - z * 1.4, .25 + .7 * r.d() * g, z * h + x * 1.4), t, .9f + .9f * r.f(), (.22f + .5f * r.f()) * (.6f + .7f * g));
            }
            puxa.alvo(a);
            puxa2.alvo(e);
            clareia(junto ? a : new Vector3f(a).lerp(e, .5f), (.18f + .95f * k * k + (junto ? .25f : 0)) * corta, 4.5f + 6 * k, .5f);
            v.set("uVento", 0).set("uValaQ", 0, 1, 0);
            return;
        }
        if (acaba < 0) {
            DbFx.Feixe f = DbFx.feixe(direita + 2, UltCena.parcial());
            if (f != null && !f.fim()) {
                falou = t;
                a.set(rel(f.de()));
                b.set(rel(f.ate()));
                olhos = olhos();
                if (olhos) {
                    // lower and thinner through his own eyes, or he would see nothing else
                    a.y -= 1.25f;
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
        float rr = R * (olhos ? .6f : 1), mo = su((t - ate()) / .34f);
        grosso = rr * su(q / .08f + .25f) * (1 + .05f * sin(t * 20)) * com.starkinhon.battlegroundsmod.client.fx.ClashFx.grossura(direita + 2);
        if (acaba < 0 && !cortado() && longe > 4) {
            for (int i = agora(r, 75); i > 0; i--) {
                float z = 3 + (longe - 4) * r.f(), s = r.f() < .5f ? 1 : -1;
                Vector3f p = new Vector3f(d).mul(z).add(a);
                float h = beira(p, s * 2.6f);
                if (p.y - h < 4) {
                    p.y = h + .3f + .8f * r.f();
                    gotas.joga(t, perto(p, s * 1.3, 0, 0), vai(s * (3 + 6 * r.d()), 3 + 6 * r.d(), 5 + 9 * r.d()), t, .35f + .4f * r.f(), .05f + .1f * r.f(), .12f);
                }
            }
            float perto = olhos ? Math.min(8, longe) : 2;
            for (int i = agora(r, q < .35f ? 170 : 44); i > 0; i--) {
                rasto(r, fumo, a, d, perto + (longe - perto) * r.f(), 1.8f + .8f * r.f(), 2.2f + 3.8f * r.f(), .5f + 1.4f * r.f(), 2, t, .9f + r.f(), .42f + .8f * r.f());
            }
        }
        // the furrow comes out of it hot and cools on the ground
        float quente = !vala ? 0 : .8f * su(q / .3f) * (1 - su((t - ate() - .2f) / 3));
        v.set("uVala", a.x + rx * 2, a.z + rz * 2, a.x + d.x * Math.min(longe, 40), a.z + d.z * Math.min(longe, 40)).set("uValaQ", quente, 1.9f, base - .7f);
        if (w > 0) {
            clareia(new Vector3f(c).add(0, 4, 0), 1.3f * exp(-w * 1.8f) + .35f * (1 - su((w - .8f) / 1)), 15, 4);
            onda(new Vector3f(c).add(0, 2, 0), 16, w, .4f);
            if (baixo) {
                anel(c, w - .06f, 1.9f, 15, 2.2f, 16);
            }
        } else {
            clareia(new Vector3f(d).mul(Math.max(3, longe * .45f)).add(a), (1.15f + .5f * exp(-q * 6)) * (1 - su((t - ate()) / .3f)), 19, 1.5f);
        }
        v.set("uVento", w > 0 ? 1.9f * exp(-w * 1.6f) : mo > 0 ? 0 : .7f);
    }

    // when the beam stopped being fed
    private float ate() {
        return acaba >= 0 ? acaba : cortado() ? tc : 1e9f;
    }

    @Override
    void malhas() {
        solidas = true;
        if (solta < 0 && !cortado() && !olhos()) {
            soltos(puxa.l);
            if (!junto) {
                soltos(puxa2.l);
            }
        }
        soltos(fumo.l, sopro.l, gotas.l);
    }

    @Override
    void frente() {
        if (solta < 0) {
            float k = su((t - INI - .3f) / 3), k2 = k * k, l = (.14f + .22f * k2) * corta;
            mao.desenha(this, a, r0, t * 2.4f + 2 * k2, .1f * k, .8f + .5f * k);
            if (!junto) {
                mao2.desenha(this, e, r0, -t * 2.2f - 2 * k2, .1f * k, .8f + .5f * k);
            }
            if (!cortado()) {
                carga.desenha(this, t, a, junto ? a : e);
            }
            luz.desenha(this, a, 1.6f + (junto ? 3.4f : 2.4f) * k2, l, pe.y);
            if (!junto) {
                luz2.desenha(this, e, 1.6f + 2.4f * k2, l, pe.y);
            }
            return;
        }
        float f = ate(), mo = su((t - f) / .34f);
        if (mo < 1) {
            raio.desenha(this, t, a, d, mo > 0 ? longe * .96f * su((t - f) / .3f) : olhos ? 1.4f : 0, longe, grosso, mo);
        }
        if (volta != null) {
            volta.feixe(this, t - solta, a, d, longe, grosso / R, VOLTA, f - solta);
        }
        if (mo < 1) {
            fios.feixe(this, t, a, d, longe, olhos ? 0 : grosso, su((t - f) / .25f));
        }
    }

    @Override
    void livra() {
        super.livra();
        mao.livra();
        mao2.livra();
        luz.livra();
        luz2.livra();
        raio.livra();
        fios.livra();
        carga.livra();
        if (volta != null) {
            volta.livra();
        }
    }
}
