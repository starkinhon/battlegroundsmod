// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.solto;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Feixes;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;

import net.minecraft.world.phys.Vec3;

// Rajada Mortal (C): six Death Beams in a fan, the server's order, one a tick; its lines on the ground warn before.
final class AtoRajada extends AtoFreeza {
    private static final float TIRO = INI + 15 * TK;
    private static final int[] ORDEM = {0, 5, 2, 3, 1, 4};

    private final UltGl.Sorte r = new UltGl.Sorte(71);
    private final Feixes raios = new Feixes();
    private final Orbes orbes = new Orbes(5, KI, 2.1f, false, 0, 0, 24);
    private final Estouros estouros = new Estouros(KI, 40);
    private final Brasas brasas = new Brasas(KI, .3f);
    private final Lote miras;
    private final float[] tiros = {-9, -9, -9, -9, -9, -9};
    private final Vector3f meio;

    AtoRajada(int dono, Vec3 pos, Vec3 dir, double agora) {
        super("anel", FzNet.RAJADA, dono, pos, dir, agora, INI);
        v.set("uAmb", .42f, .26f, .40f);
        miras = lote(FreezaPecas.miras());
        lote(raios.l);
        lote(estouros.l);
        lote(brasas.l);
        meio = la(0, 1.6f, 15);
        double base = Math.atan2(rx, rz);
        for (int i = 0; i < 6; i++) {
            int k = ORDEM[i];
            // the server's fan, turned half a gap so that one line runs right at the target
            double a = base + (k / 5.0 - .5) * .84 + .084;
            float t0 = INI + (2.4f + k * .6f) * TK, t1 = TIRO + i * TK;
            miras.mais(t, t0, t1 - t0 + .1f, pe.x, pe.y, pe.z, t0, (float) Math.sin(a) * 22, 0, (float) Math.cos(a) * 22, t1);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        if (fase != 1) {
            ouve(agora);
            return;
        }
        int n = (int) b;
        if (n == 0) {
            marco(agora, TIRO);
        } else {
            ouve(agora);
        }
        Vector3f a = rel(pos), f = new Vector3f(a).add(dir.toVector3f());
        tiros[Math.min(5, Math.max(0, n))] = t;
        raios.mais(t, a, f, t, .42f, .17f, .07f);
        estouros.mais(t, new Vector3f(f).add(0, .3f, 0), t + .06f, 1.9f, .75f, n * .17f + .1f, 1);
        faiscas(brasas, r, new Vector3f(f).add(0, .2f, 0), 26, 4, 8, .3f, t + .07f, 0, .5f, .8f, .05f, .09f, 1);
        for (int i = 0; i < 4; i++) {
            brasas.mais(t, a, solto(r).mul(2 + 3 * r.f()), t, .2f + .3f * r.f(), .03f + .03f * r.f(), .5f);
        }
    }

    @Override
    float fim() {
        return tiros[0] < 0 ? falou + 3 : falou + 2;
    }

    @Override
    void quadro(double agora) {
        float car = su((t - INI) / .7f), tr = cl((t - TIRO) / TK, 0, 9), l = 0;
        Vector3f m = mao(.3f);
        orbes.comeca();
        if (t > INI && t < TIRO + .5f) {
            float k = tr > 0 && tr < 6 ? .09f * exp(-Math.abs((tr % 1) * TK - .01f) * 60) : 0;
            orbes.mais(m, (.05f + .13f * car + k) * (1 - su((t - TIRO - .28f) / .2f)) * 1.25f * corta, null, 0, .3f, t * 3, 0, 0);
        }
        for (float q : tiros) {
            l += q < 0 ? 0 : bate(t - q - .03f, .8f, 5);
        }
        if (tiros[0] < 0) {
            luz(m, .5f, 3, t < INI ? 0 : .9f * car);
        } else {
            luz(meio, .5f, 13, Math.min(2.2f, l));
        }
        escuro(.42f * su((t - INI) / .5f) * (1 - su((t - TIRO - .5f) / .9f)));
        Vector3f i = la(0, 0, 21);
        v.set("uImp", i.x, i.y, i.z).set("uR", 10).set("uBrasa", tiros[0] < 0 ? 0 : exp(-Math.max(0, t - TIRO - .2f) * 1.1f));
    }

    @Override
    void malhas() {
        solidas = true;
        raios.desenha(this, t, true);
        feito(estouros.l);
        feito(brasas.l);
        if (!cortado()) {
            miras.desenha(this, t);
        }
    }

    @Override
    void frente() {
        raios.desenha(this, t, false);
        orbes.desenha(this);
    }

    @Override
    void livra() {
        super.livra();
        orbes.livra();
    }
}
