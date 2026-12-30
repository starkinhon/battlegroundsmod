// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Chuva de Ki (V): thirty balls of ki, one hand at a time, each with its own mark on the ground and its own burst.
final class AtoChuvaKi extends AtoFreeza {
    private static final float VOO = 12 * TK;

    private record Tiro(Vector3f de, Vector3f ate, float t, int i) {
    }

    private final UltGl.Sorte r = new UltGl.Sorte(97);
    private final Orbes bolas = new Orbes(5, KI, 2, true, .1f, .92f, 20);
    private final Estouros estouros = new Estouros(KI, 36);
    private final Brasas brasas = new Brasas(KI, .3f);
    private final Lote marcas;
    private final List<Tiro> tiros = new ArrayList<>();
    private float acaba = -1;

    AtoChuvaKi(int dono, Vec3 pos, Vec3 dir, double agora) {
        super("anel", FzNet.CHUVA, dono, pos, dir, agora, INI);
        v.set("uAmb", .40f, .24f, .40f);
        marcas = lote(FreezaPecas.marcas());
        lote(estouros.l);
        lote(brasas.l);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        ouve(agora);
        if (fase == 2) {
            acaba = t;
        }
        if (fase != 1) {
            return;
        }
        Vector3f a = rel(pos), p = new Vector3f(a).add(dir.toVector3f());
        int i = (int) b;
        tiros.add(new Tiro(a, p, t, i));
        FreezaPecas.marca(marcas, t, p, 1.2f, t, VOO);
        estouros.mais(t, new Vector3f(p).add(0, .3f, 0), t + VOO, 1.75f, .62f, i * .137f % 1, 1);
        faiscas(brasas, r, p, 16, 4, 7, .25f, t + VOO, .02f, .35f, .6f, .04f, .07f, .9f);
    }

    @Override
    float fim() {
        return falou + (acaba < 0 && tiros.isEmpty() ? 4 : 2);
    }

    private Vector3f mao(boolean esquerda) {
        if (entidade() instanceof LivingEntity e) {
            Vec3 h = (esquerda ? DbCommon.handLeft(e) : DbCommon.hand(e)).subtract(e.position()).add(e.getPosition(UltCena.parcial()));
            return rel(h);
        }
        return LONGE;
    }

    @Override
    void quadro(double agora) {
        bolas.comeca();
        float l = 0, forte = 0;
        Vector3f onde = null;
        for (Tiro s : tiros) {
            float u = (t - s.t) / VOO;
            if (u >= 0 && u <= 1) {
                Vector3f d = new Vector3f(s.ate).sub(s.de), c = new Vector3f(s.de).add(new Vector3f(d).mul(u));
                bolas.mais(c, .30f * su(u / .06f + .3f), d.normalize(), 2.6f * su(u / .3f), s.i * .23f % 1, t * 5, 0, 0);
            }
            float b = bate(t - s.t - VOO, 1.4f, 6);
            l += b;
            if (b > forte) {
                forte = b;
                onde = s.ate;
            }
        }
        tiros.removeIf(s -> t - s.t > VOO + 1);
        boolean atira = t > INI + .3f && acaba < 0 && !cortado();
        if (atira) {
            for (int i = 0; i < 2; i++) {
                float s = sin(t * 31 + i * 3);
                bolas.mais(mao(i == 1), .13f + .07f * s * s, null, 0, .4f * i, t * 4, 0, 0);
            }
        }
        if (onde != null) {
            luz(new Vector3f(onde).add(0, .9f, 0), .5f, 6, Math.min(1.9f, l));
        } else {
            luz(pes(), .5f, 6, 0);
        }
        luz2(pes().add(0, 1.4f, 0), 6, .55f * su((t - INI) / .5f) * (acaba < 0 ? 1 : 1 - su((t - acaba) / .4f)));
        escuro(.40f * su((t - INI) / .5f) * (1 - su((t - falou - 1) / .9f)));
    }

    @Override
    void malhas() {
        solidas = true;
        feito(estouros.l);
        feito(brasas.l);
        marcas.desenha(this, t);
    }

    @Override
    void frente() {
        bolas.desenha(this);
    }

    @Override
    void livra() {
        super.livra();
        bolas.livra();
    }
}
