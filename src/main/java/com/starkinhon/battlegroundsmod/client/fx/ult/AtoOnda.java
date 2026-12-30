// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.solto;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Aura;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// Onda Imperial (Shift+Z): the bubble of the Nova Strike out of his chest, almost white inside, a magenta fringe in spikes.
final class AtoOnda extends AtoFreeza {
    private final UltGl.Sorte r = new UltGl.Sorte(61);
    private final float raio;
    private final Orbes bolha = new Orbes(4, KI, 1.55f, false, 0, 0, 48);
    private final Aura aura = new Aura(KI, .5f);
    private final Brasas brasas = new Brasas(KI, .5f);
    private final Fios fios = new Fios(KI, true, 20, 0);
    private final Lote marcas;
    private float bum = -1, giro;

    AtoOnda(int dono, Vec3 pos, Vec3 dir, float raio, double agora) {
        super("anel", FzNet.ONDA, dono, pos, dir, agora, INI);
        this.raio = raio;
        luzes(1, .30f, .82f);
        v.set("uAmb", .42f, .28f, .46f).set("uImp", pe.x, pe.y, pe.z).set("uR", 6);
        marcas = lote(FreezaPecas.marcas());
        FreezaPecas.marca(marcas, t, pe, raio, INI, 12 * TK);
        lote(brasas.l);
        lote(fios.l);
        fios.alvo(new Vector3f(pe).add(0, 1.1f, 0));
        for (int i = n(50); i > 0; i--) {
            Vector3f d = solto(r);
            d.y = Math.abs(d.y) + .1f;
            fios.mais(t, new Vector3f(d).mul(4 + 2 * r.f()).add(pe), d.mul(.3f), (r.f() - .5f) * 3, INI + .1f + .35f * r.f(), .22f + .15f * r.f(), .5f, .03f + .05f * r.f());
        }
        pedras(new Lascas(14, pos, n(46), 6, INI, .3f, .6f, 2, .14f, .32f));
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_AURA && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        if (fase != 1) {
            ouve(agora);
            return;
        }
        marco(agora, INI + 12 * TK);
        bum = t;
        for (int i = n(150); i > 0; i--) {
            Vector3f d = solto(r);
            d.y = Math.abs(d.y);
            brasas.mais(t, new Vector3f(d).mul(raio * .8f).add(pe).add(0, .5f, 0), d.mul(5 + 11 * r.f()), bum + .12f + .3f * r.f(), .4f + .8f * r.f(), .04f + .10f * r.f() * r.f(), 1.2f);
        }
    }

    @Override
    float fim() {
        return bum < 0 ? falou + 3 : bum + 2.4f;
    }

    @Override
    float jogou() {
        return bum < 0 ? -1 : t - bum;
    }

    @Override
    float[] joga(float q) {
        return new float[] {19 * (1 - exp(-q * 2.4f)) / 2.4f, 3 * q - 9 * q * q};
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        giro += dt * (1 + 1.5f * su((t - INI) / .5f));
    }

    private float al;

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = bum < 0 ? -1 : t - bum, rb = q < 0 ? 0 : raio * eo(q / .22f, 2.6f) * (1 + .06f * su((q - .2f) / .5f));
        al = q < 0 ? 0 : 1 - su((q - .38f) / .42f);
        Vector3f c = new Vector3f(pe).add(0, 1.1f, 0);
        bolha.comeca();
        if (al > .01f && q > 0) {
            // calor is how whole it still is: it comes apart from the outside in
            bolha.mais(c, rb, null, 0, .4f, giro * .9f, al, al);
        }
        anel(new Vector3f(pe).add(0, .1f, 0), q - .05f, 1.8f, 9, 2.4f, 26);
        luz(c, Math.max(.7f, rb), q < 0 ? 4 : 9, q < 0 ? .9f * su((t - INI) / .5f) : 2.1f * (al * .7f + .3f * exp(-q * 3)));
        escuro(.40f * su((t - INI) / .4f) * (1 - su((q - .5f) / .8f)));
        v.set("uOnda", q > 0 ? q * 26 : -1).set("uOndaF", q > 0 ? .8f * exp(-q * 3) : 0).set("uVento", q > 0 ? 2.2f * exp(-q * 2) : .5f * su((t - INI) / .4f)).set("uBrasa", q > 0 ? .7f * exp(-q * 1.3f) : 0);
    }

    @Override
    void malhas() {
        solidas = true;
        feito(brasas.l);
        feito(fios.l);
        if (!cortado()) {
            marcas.desenha(this, t);
        }
    }

    @Override
    void frente() {
        float q = bum < 0 ? -1 : t - bum;
        aura.desenha(this, pes(), 1, 3.3f, .9f * su((t - INI) / .35f) * (1 - su((q - .1f) / .25f)) * corta, giro * 1.6f);
        bolha.desenha(this);
    }

    @Override
    void livra() {
        super.livra();
        bolha.livra();
        aura.livra();
    }
}
