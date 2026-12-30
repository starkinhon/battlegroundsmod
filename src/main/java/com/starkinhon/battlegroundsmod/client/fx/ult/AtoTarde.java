// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

// The sky and the light of Luffy's Leo Bazooka and King Kong Gun (forja/luffy-remake golpes/gear4.js): the day goes for as
// long as the blow lasts, the ground jumps like rubber under it. The move itself is LfGear4's; this only follows it.
final class AtoTarde extends UltAto {
    private final LfGolpe g;
    private Terra terra;
    private float olaFrente, olaAlta, olaLarga;

    AtoTarde(LfGolpe g, double agora) {
        super("tarde", g.dono, g.fora(g.chao(), new com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3(0, 0, g.Zt)), agora);
        this.g = g;
        cena = "luffy";
        bloom = .22f;
        acerta(agora, (float) Math.max(0, agora - g.t0));
        pe = rel(g.origem);
        v.set("uAmb", .15f, .225f, .46f).set("uFogE", .135f, .17f, .36f).set("uDes", .4f).set("uOndaC", .92f, .84f, .72f).set("uCorL", g.cor).set("uEsc", 0).set("uR", 0).set("uAro", 0, 0, 0, 0);
        Vector3f p = rel(ancora);
        p.y = UltCena.chao(ancora, 0, 0, pe.y);
        poe("uImp", p);
    }

    // ---------- what the move says ----------

    void tarde(double quanto) {
        v.set("uDark", (float) quanto);
    }

    void onda(double onde, double forca) {
        v.set("uOnda", (float) onde).set("uOndaF", onde < 0 ? 0 : (float) forca);
    }

    // the hump the ground makes: how far it has got, how high, how wide
    void ola(double frente, double alta, double larga) {
        olaFrente = (float) frente;
        olaAlta = (float) alta;
        olaLarga = (float) larga;
    }

    // the clouds torn open over the target
    void furo(Vec3 meio, double raio, double borda) {
        Vector3f p = rel(meio);
        v.set("uAro", p.x, p.z, (float) raio, (float) borda);
    }

    @Override
    void quadro(double agora) {
        g.ceu(this, t);
        v.set("uLuz", (float) g.luz).set("uAlc", (float) Math.max(1, g.alcance)).set("uBr", .8f);
        if (g.luzEm != null) {
            poe("uBola", rel(g.fora(g.luzEm)));
        }
    }

    @Override
    boolean terra() {
        if (olaAlta < .03f) {
            if (terra != null && t > g.B) {
                terra.livra();
                terra = null;
            }
            // read ahead: the blow comes right after the key
            if (terra == null && t < g.B) {
                terra = new Terra(ancora, new Vector3f(rel(ancora)), 0, 46);
                terra.anda(3);
            }
            return false;
        }
        if (terra == null) {
            terra = new Terra(ancora, new Vector3f(rel(ancora)), 0, 46);
        }
        terra.anda(olaFrente);
        terra.desenha(v, olaFrente, olaAlta, olaLarga, false);
        return true;
    }

    @Override
    float peso() {
        return 1 - su((t - fim() + .5f) / .5f);
    }

    @Override
    float fim() {
        return (float) g.fim;
    }

    @Override
    boolean semCamera() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return false;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    void camera(Lente c, float nivel) {
    }

    @Override
    void livra() {
        if (terra != null) {
            terra.livra();
            terra = null;
        }
    }
}
