// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// The sky, the clouds, the light and the moving ground of the Gear 5 Giant's moves. The move itself (his body, the rubber, the
// bolts) is a G5Ceu running in G5Cena: this one goes by its clock and by its frame.
final class AtoGigante extends UltAto {
    private final G5Ceu g;
    private Terra terra;
    private double qualTerra = -1;

    AtoGigante(G5Ceu g, double agora) {
        super("gigante", g.dono, g.ancora, agora);
        this.g = g;
        v.set("uAmb", .62f, .48f, .52f).set("uDes", .15f).set("uOndaC", 1, .9f, .7f).set("uBr", .5f).set("uNoite", .30f, .30f, .44f)
                .set("uCh", 0, 0, 0, 0).set("uVulto", 0, 0, 0, 0).set("uVultoT", 1).set("uCorL2", 0, 0, 0).set("uLuz2", 0);
        bloom = .3f;
    }

    // Everything is measured from here now (the height map and the ground with it).
    void centra(Vec3 p) {
        if (ancora.distanceToSqr(p) > 9) {
            muda(p);
        }
    }

    Vector3f la(V3 p) {
        return rel(g.fora(p));
    }

    void poe(String nome, V3 p) {
        poe(nome, la(p));
    }

    @Override
    void tempo(double agora) {
        if (g.corta >= 0) {
            corta(agora);
        }
        super.tempo(agora);
        t = (float) (g.ini + agora - g.nasc / 20);
    }

    @Override
    void quadro(double agora) {
        G5Cena.atualiza(UltCena.parcial());
        volLiga = vol2Liga = false;
        v.set("uDark", 0).set("uLuz", 0).set("uSombF", 0).set("uOndaF", 0).set("uCinza", 0).set("uVento", 0).set("uFrente", -1).set("uCh", 0, 0, 0, 0).set("uLuz2", 0);
        g.ceu(this);
        G5Ceu.Ola o = cortado() ? null : g.ola(g.t);
        if (o != null) {
            double w = g.t - o.t();
            poe("uImp", o.c());
            v.set("uOnda", (float) (o.raio() + o.luz() * G5Conta.eo(w / o.dura(), 2))).set("uOndaF", (float) (o.forca() * (1 - G5Conta.su(w / o.dura()))));
        }
        for (String s : new String[] {"uDark", "uLuz", "uSombF"}) {
            v.set(s, v.get(s) * cc);
        }
    }

    @Override
    boolean terra() {
        G5Ceu.Ola o = cortado() ? null : g.ola(g.t);
        double w = o == null ? 0 : g.t - o.t();
        if (o != null && w > 2.4) {
            o = null;
        }
        double qual = o == null ? -1 : o.t();
        if (qual != qualTerra) {
            qualTerra = qual;
            livra();
            if (o != null) {
                terra = new Terra(ancora, la(o.c()), o.de(), o.ate());
            }
        }
        if (terra == null) {
            return false;
        }
        float r = (float) (o.raio() + w * o.vel()), h = (float) Math.max(0, o.alto() * Math.cos(w * o.balanca()) * Math.exp(-w * o.morre()));
        if (h < .03f) {
            return false;
        }
        terra.anda(r);
        terra.desenha(v, r, h, (float) o.largo(), false);
        return true;
    }

    @Override
    boolean blocos(Vec3 cam) {
        return !cortado() && peso() < 1 && com.starkinhon.battlegroundsmod.client.fx.LuffyMesh.under(UltCena.vista, UltCena.lente);
    }

    @Override
    void malhas() {
        if (!cortado() && com.starkinhon.battlegroundsmod.client.fx.LuffyMesh.early(UltCena.vista, UltCena.lente)) {
            solidas = true;
        }
        if (cortado() || g.corta >= 0 || g.pintado > 0) {
            return;
        }
        boolean tudo = g.nuvemPorCima();
        g.P.desenha(G5Cena.comuns(g, UltCena.vista, UltCena.lente), false, tudo ? G5Pecas.TODAS : G5Pecas.SOLIDAS);
        g.pintado = tudo ? 2 : 1;
        solidas = true;
    }

    @Override
    void frente() {
        if (g.pintado == 1 && !cortado() && g.corta < 0) {
            g.P.desenha(G5Cena.comuns(g, UltCena.vista, UltCena.lente), false, G5Pecas.LEVES);
            g.pintado = 2;
        }
    }

    @Override
    void livra() {
        if (terra != null) {
            terra.livra();
            terra = null;
        }
    }

    @Override
    Vec3 centro() {
        return g.centro();
    }

    @Override
    float fim() {
        return (float) g.fimCeu();
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean semAnel() {
        return true;
    }

    @Override
    boolean semCamera() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    void camera(Lente c, float nivel) {
    }
}
