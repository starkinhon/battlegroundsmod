// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Escama Vermelha (Shift+Z): the beat leaves the heart and runs under the skin to the tips of his fingers, once, and goes out. Then
// each punch lights the veins of the arms for a moment and lets go red where it lands.
final class AtoEscama extends AtoItadori {
    private final boolean soco;
    private final Luzes linguas = luzes(ItadoriPecas.VERMELHO, .8f), ar = luzes(ItadoriPecas.AR, .5f), vapor = vivas(ItadoriPecas.AR, 1.4f, 8);

    AtoEscama(int dono, Vec3 pos, Vec3 dir, boolean soco, float cor, double agora) {
        super(ItadoriNet.ESCAMA, dono, pos, dir, 97, .35f, agora, VERMELHO);
        this.soco = soco;
        if (soco) {
            linguas.joga(r, t, n(8), pe, gira(0, 0, 1), t, Jato.lingua(.8f, 1.35f, .085f, .28f).torto(.25f));
            linguas.joga(r, t, n(22), pe, gira(0, 0, 1), t, Jato.faisca(1, 2.2f, .028f, .34f).cai(2));
            ar.joga(r, t, n(14), pe, gira(0, 0, 1), t, Jato.ar(.7f, 2.2f, .03f, .24f));
            sangra(pe, gira(0, .3, .8), 8, 4, .035f, .8f, cor);
            treme(pe, .25f);
        } else {
            Vector3f p = noChao(pe);
            saias.mais(p, t, 2.4f, .24f, .7f, .4f);
            leva(9, p, t, .5f, 2.6f, 1.6f, .6f, .16f, -1, false);
            treme(pe, .4f);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    float fim() {
        return INI + (soco ? .6f : 1.45f);
    }

    // how lit the veins are
    private float aceso() {
        float b = t - INI;
        return corta * (soco ? exp(-b * 7) * .9f : su(b / .05f) * (1 - su((b - .45f) / .48f)));
    }

    @Override
    void quadro(double agora) {
        float b = t - INI;
        if (soco) {
            clareia(pe, 1.1f * exp(-b * 10), 3.4f);
            dobra(pe, 1.6f, .4f, b, .12f);
        } else {
            Vector3f p = new Vector3f(pes()).add(0, 1.2f, 0);
            clareia(perto(p, 0, 0, .7), .8f * aceso() * (.6f + .4f * exp(-b * 5)), 3.4f);
            dobra(p, 2.4f, .22f, b, .3f);
            v.set("uVento", .4f * exp(-b * 4));
        }
    }

    @Override
    void malhas() {
        vapor.comeca();
        float b = t - INI;
        if (!soco && b > .1f && b < 1.3f && !olhos) {
            Vector3f p0 = pes();
            for (int i = 0; i < 16; i++) {
                float w = b * 1.1f + ItadoriPecas.ha(i), q = w - (float) Math.floor(w), a = ItadoriPecas.ha(i * 5) * 6.28f;
                Vector3f p = perto(p0, Math.cos(a) * .42, .8 + .7 * ItadoriPecas.ha(i + 2) + q * .4, Math.sin(a) * .34);
                vapor.poe(p, new Vector3f(p).add(.05f * sin(i), .30f, .05f * sin(i + 1.571f)), .09f * sin(q * 3.1416f) * (1 - su((b - .8f) / .5f)) * corta, 1, .22f, null, i * .1f);
            }
        }
    }

    @Override
    void meio() {
        float fo = aceso(), b = t - INI;
        if (fo > .02f && !olhos && entidade() instanceof LivingEntity e && !e.isInvisible()) {
            Corpo c = Corpo.de(e);
            if (c != null) {
                c.veias(this, soco ? 2.4f : b * 1.35f + .05f, fo, soco);
                c.livra();
            }
        }
        super.meio();
        if (soco) {
            quadros.brilho(this, t, ItadoriPecas.CALOR, pe, .26f * exp(-b * 14), 1, .8f);
        }
    }
}
