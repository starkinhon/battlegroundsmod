// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Estouro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Galick Impact (B): blue copies of him left on the way that go in little blocks, the splash of ki of each blow the way it went, and
// the point-blank ball that bounces off the bottom of the crater as a column.
final class AtoImpacto extends AtoVegeta {
    // the belly, four punches, the uppercut, the hammer: how strong each looks and which way it throws (the page's x, y, z)
    private static final float[] FORCA = {1, .55f, .55f, .55f, .6f, 1.05f, 1.3f};
    private static final float[][] PRA = {{0, .1f, 1}, {-.5f, .2f, 1}, {.5f, .1f, 1}, {-.4f, .35f, 1}, {.4f, 0, 1}, {0, 1, .15f}, {0, -1, .8f}};

    private record Copia(Corpo corpo, float t) {
    }

    private final int alvo, bola;
    private final UltGl.Sorte r = new UltGl.Sorte(151);
    private final Bola palma = new Bola(0, VegetaPecas.OURO);
    private final Gotas puxa = new Gotas(VegetaPecas.OURO, 0, true), gotas = new Gotas(VegetaPecas.OURO, 13, false);
    private final Estouro petalas = new Estouro(Forma.PETALA, VegetaPecas.OURO), geiser = new Estouro(Forma.GEISER, VegetaPecas.OURO);
    private final Fumaca fumo = Fumaca.terra(17);
    private final List<Copia> copias = new ArrayList<>();
    private int tirou;
    private float golpeou = -9, forca, chao = -1, sobe = -9, cai = -9, raio;
    private final Vector3f bateu = new Vector3f(), p = new Vector3f(), cova = new Vector3f();

    AtoImpacto(int dono, Vec3 pos, Vec3 dir, int alvo, int bola, double agora) {
        super(VegetaNet.IMPACTO, dono, pos, dir, VegetaPecas.OURO, agora);
        this.alvo = alvo;
        this.bola = bola;
        lote(puxa.l);
        lote(gotas.l);
        lote(petalas.l);
        lote(geiser.l);
        lote(fumo.l);
        if (temChao(pe, 1)) {
            for (int i = 0; i < 14; i++) {
                double a = i / 14.0 * 6.283 + r.d() * .3, x = Math.cos(a), z = Math.sin(a);
                fumo.um(t, perto(pe, x * .4, .05, z * .4), vai(x * 2.6, .3, z * 2.6 - 2), t + .02f * r.f(), .2f + .22f * r.f(), .5f + .4f * r.f());
            }
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_BALL && id == bola || kind == SubNet.AFTERIMAGE && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        switch (fase) {
            case 1 -> soco(rel(pos), Math.max(0, Math.min(6, (int) valor)));
            // he goes: one more copy stays there
            case 2 -> copia();
            case 3 -> aterra(rel(pos));
            case 4 -> {
                if (est < 0) {
                    explode(rel(pos));
                }
            }
            default -> {
            }
        }
    }

    // c: the middle of whoever takes it
    private void soco(Vector3f c, int i) {
        float k = FORCA[i];
        Vector3f o = perto(c, 0, i == 0 ? .05 : i == 6 ? .2 : .35, -.25), d = vai(PRA[i][0], PRA[i][1], PRA[i][2]).normalize();
        golpeou = t;
        forca = .8f * k;
        bateu.set(o);
        petalas.um(t, o, t, .55f + .75f * k, .17f + .12f * k, .15f);
        for (int q = n((int) (12 + 22 * k)); q > 0; q--) {
            gotas.joga(t, o, new Vector3f(d).mul(5 + 9 * r.f()).add(VegetaPecas.un(r).mul(2.6f + 2.4f * k)).mul(.6f + .5f * k), t + .01f * r.f(), .22f + .35f * r.f(), (.025f + .05f * r.f()) * (.7f + .5f * k), .12f);
        }
        if (i == 5) {
            sobe = t;
            Vector3f g = new Vector3f(c.x, UltCena.chao(ancora, c.x, c.z, c.y - 1), c.z);
            if (Math.abs(g.y - c.y) < 2.5f) {
                for (int q = 0; q < 16; q++) {
                    double a = q / 16.0 * 6.283 + r.d() * .3, x = Math.cos(a), z = Math.sin(a);
                    fumo.um(t, VegetaPecas.v3(g.x + x * .5, g.y + .05, g.z + z * .5), VegetaPecas.v3(x * 3.4, .5 + .6 * r.d(), z * 3.4), t + .1f + .02f * r.f(), .25f + .3f * r.f(), .6f + .5f * r.f());
                }
            }
        } else if (i == 6) {
            cai = t;
        }
    }

    private void copia() {
        if (!olhos() && entidade() instanceof LivingEntity e && !e.isInvisible() && copias.size() < 5) {
            Corpo c = Corpo.de(e);
            if (c != null) {
                copias.add(new Copia(c, t));
            }
        }
    }

    // driven into the ground
    private void aterra(Vector3f p) {
        chao = t;
        cova.set(p);
        for (int i = 0, n = n(26); i < n; i++) {
            double a = i * 2.4 + r.d(), q = 1.2 + 1.4 * r.d(), x = Math.cos(a), z = Math.sin(a), f = 2 + 3 * r.d();
            fumo.um(t, VegetaPecas.v3(p.x + x * q, p.y + .05, p.z + z * q), VegetaPecas.v3(x * f, .6 + r.d(), z * f), t + .02f + .06f * r.f(), .35f + .5f * r.f(), .55f + .5f * r.f());
        }
    }

    private void explode(Vector3f b) {
        if (chao < 0) {
            aterra(b);
        }
        est = t;
        baixo = true;
        c.set(cova);
        v.set("uImp", c.x, c.y, c.z);
        geiser.um(t, new Vector3f(c).add(0, -1.6f, 0), est, 3.4f, 1.15f, .25f, .38f, CIMA);
        for (int i = n(90); i > 0; i--) {
            double a = r.d() * 6.283, k = 2 + 8 * r.d(), x = Math.cos(a), z = Math.sin(a);
            gotas.joga(t, VegetaPecas.v3(c.x + x * .7, c.y + .2, c.z + z * .7), VegetaPecas.v3(x * k, 9 + 13 * r.d(), z * k), est + .02f + .12f * r.f(), .6f + .8f * r.f(), .05f + .12f * r.f() * r.f(), .1f);
        }
        for (int i = 0, n = n(32); i < n; i++) {
            double a = i * 2.4 + r.d(), q = 3.6 * Math.sqrt(r.d()), x = Math.cos(a), z = Math.sin(a);
            fumo.um(t, VegetaPecas.v3(c.x + x * q, c.y - .9 + .5 * r.d(), c.z + z * q), VegetaPecas.v3(x * 1.8, .8 + 1.3 * r.d(), z * 1.8), est + .45f + .45f * r.f(), .5f + .8f * r.f(), 1 + r.f());
        }
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.6f : est + 2.6f;
    }

    @Override
    Vec3 centro() {
        return est < 0 ? mundo(pes()) : mundo(c);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = t - INI;
        // three copies on the way there
        if (tirou < 3 && !cortado() && q > .05f * (tirou + 1)) {
            tirou++;
            copia();
        }
        // the dust of whoever goes up and of whoever is driven down
        Entity e = Minecraft.getInstance().level.getEntity(alvo);
        if (e != null && !cortado()) {
            boolean desce = cai > 0 && t > cai + .12f && chao < 0;
            if (desce || t > sobe + .12f && t < sobe + .45f) {
                Vector3f o = rel(e.getPosition(UltCena.parcial()));
                for (int i = agora(r, 32); i > 0; i--) {
                    fumo.um(t, VegetaPecas.v3(o.x + (r.d() - .5) * .5, o.y + (desce ? .9 : .5), o.z + (r.d() - .5) * .5), desce ? vai(0, -1, .8) : VegetaPecas.v3(0, 1.4, 0), t + .02f, .18f + .2f * r.f(), .35f + .33f * r.f());
                }
            }
        }
        DbFx.Ponto o = est < 0 ? DbFx.ponto(SubNet.KI_BALL, bola, UltCena.parcial()) : null;
        raio = 0;
        if (o != null && !o.fim()) {
            falou = t;
            p.set(rel(o.pos()));
            raio = o.raio() * corta;
            for (int i = o.raio() < .39f && !cortado() ? agora(r, 90) : 0; i > 0; i--) {
                puxa.puxa(t, VegetaPecas.un(r).mul(.5f + .8f * r.f()), 2 + 2 * r.f(), t, .14f + .12f * r.f(), .016f + .03f * r.f(), .2f);
            }
        }
        puxa.alvo(p);
        brasa(3.4f, 1.2f);
        float w = est < 0 ? -1 : t - est, g = chao < 0 ? -1 : t - chao;
        if (w > 0) {
            clareia(new Vector3f(c).add(0, 1.5f, 0), 1.2f * exp(-w * 2.8f) + .25f * (1 - su((w - .4f) / .7f)), 7, 1.5f);
            onda(new Vector3f(c).add(0, .6f, 0), 7, w, .3f);
            anel(c, w - .03f, 1.4f, 7, 1.25f, 14);
        } else {
            if (raio > .01f) {
                clareia(p, .3f + raio, 3, .4f);
            } else {
                clareia(bateu, forca * exp(-(t - golpeou) * 13), 3, .4f);
            }
            if (g > 0) {
                anel(cova, g - .02f, .8f, 4.5f, .8f, 14);
            }
        }
        v.set("uVento", w > 0 ? 1.2f * exp(-w * 2.5f) : g > 0 ? 1.2f * exp(-g * 2.5f) : 0);
    }

    @Override
    void malhas() {
        solidas = true;
        for (Copia x : copias) {
            x.corpo.copia(this, cl((t - x.t - .04f) / .42f, 0, 1));
        }
        soltos(fumo.l, petalas.l, geiser.l, gotas.l);
        if (raio > 0) {
            soltos(puxa.l);
        }
    }

    @Override
    void frente() {
        palma.desenha(this, p, raio, t * 3, .1f, 1);
    }

    @Override
    void livra() {
        super.livra();
        palma.livra();
        copias.forEach(x -> x.corpo.livra());
    }
}
