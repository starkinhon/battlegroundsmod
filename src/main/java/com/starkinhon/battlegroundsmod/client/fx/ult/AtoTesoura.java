// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Jato;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Tesouras;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Corte de Tesoura (C): each wave of his hand calls a big pair of scissors round the target that bites and shuts on them; the third
// time both shut at once in an X. The cut is a slit of light along the blade.
final class AtoTesoura extends AtoItadori {
    private static final float ANTES = .11f;
    private static final float[] LADO = {1, -1};

    private final Luzes fendas = luzes(ItadoriPecas.ENERGIA, .18f), faiscas = luzes(ItadoriPecas.FIO, .5f), ar = luzes(ItadoriPecas.AR, .5f);
    private final Tesouras tesouras = new Tesouras();
    private final int alvo;
    // when each cut lands: where it should be until the server says it did
    private final float[] corte = {INI + .20f, INI + .35f, INI + .50f};
    private int foram;
    private final Vector3f ct = new Vector3f();

    AtoTesoura(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(ItadoriNet.CORTE, dono, pos, dir, 37, .35f, agora, AZUL);
        this.alvo = alvo;
        ct.set(pe);
        lote(tesouras.l);
    }

    private Vector3f lamina(int i) {
        return gira(LADO[i], -.85, 0).normalize();
    }

    private void fenda(Vector3f d, float comp, float g, float dura) {
        Vector3f a = new Vector3f(d).mul(-comp / 2).add(ct), b = new Vector3f(d).mul(comp / 2).add(ct);
        fendas.um(t, a, b, g, t, dura, 0, 1, null, 0);
        fendas.um(t, a, b, g * .45f, t + .01f, dura * 1.7f, 0, .8f, null, 0);
        faiscas.joga(r, t, n(22), ct, d, t, Jato.faisca(.25f, 2.4f, .024f, .3f));
        faiscas.joga(r, t, n(14), ct, new Vector3f(d).negate(), t, Jato.faisca(.25f, 2, .022f, .3f));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase < 1 || fase > 3) {
            return;
        }
        rumoDo(dir);
        ct.set(perto(rel(pos), 0, .1, -.15));
        corte[fase - 1] = t;
        foram = fase;
        if (fase < 3) {
            Vector3f d = lamina(fase - 1);
            fenda(d, 2.5f, .085f, .24f);
            sangra(ct, new Vector3f(d).mul(.7f).add(gira(0, .3, .7)), 24, 5, .05f, .8f, c);
            ar.joga(r, t, n(10), ct, gira(0, 0, 1), t, Jato.ar(.8f, 2, .035f, .24f));
            treme(ct, .35f);
        } else {
            fenda(lamina(0), 4.4f, .15f, .36f);
            fenda(lamina(1), 4.4f, .15f, .36f);
            sangra(ct, gira(0, .35, .8), 60, 8, .075f, 1, c);
            ar.joga(r, t, n(22), ct, gira(0, 0, 1), t, Jato.ar(.8f, 4, .035f, .24f));
            Vector3f p = noChao(perto(ct, 0, -1.1, .1));
            saias.mais(p, t, 3, .36f, .8f, .5f);
            leva(14, p, t, .5f, 6, 1.6f, .8f, .3f, 1.7f, false);
            treme(ct, .55f);
        }
    }

    @Override
    float fim() {
        return corte[2] + 1.3f;
    }

    // what is still to come follows whoever it is for
    private Vector3f onde(int i) {
        Entity e = i < foram ? null : quem(alvo);
        return e == null ? ct : perto(rel(e.getPosition(UltCena.parcial())), 0, e.getBbHeight() * .5 + .1, -.15);
    }

    @Override
    void quadro(double agora) {
        float lz = 0;
        for (int i = 0; i < foram; i++) {
            float w = t - corte[i];
            lz = Math.max(lz, (i > 1 ? 1.5f : .8f) * exp(-w * 8));
            dobra(ct, i > 1 ? 3.4f : 1.6f, .45f, w, .16f);
        }
        clareia(ct, lz, 5);
        v.set("uVento", foram > 2 ? .7f * exp(-(t - corte[2]) * 4) : 0);
    }

    private void tesoura(int i, int lado, float tam, float vem, float fica) {
        float q = t - corte[i];
        if (q > 0 && i >= foram) {
            // the word is a little late: it waits, almost shut
            q = 0;
        }
        if (q < -vem || q > fica) {
            return;
        }
        float u = cl((q + vem) / vem, 0, 1), fecha = q < 0 ? mx(.75f, .62f, u) : .62f * (1 - eo(q / .06f, 2)), recua = (1 - su(u)) * .9f + (q > 0 ? q * .6f : 0);
        Vector3f d = lamina(lado);
        tesouras.poe(new Vector3f(d).mul(-tam * .52f - recua).add(onde(i)).add(gira(0, 0, -.32)), new Vector3f(d).add(gira(0, 0, .22)), gira(-d.y, LADO[lado] * .762, 0), tam * (.7f + .3f * su(u * 2)), Math.max(fecha, .015f),
                Math.max(1 - corta, q > .06f ? su((q - .06f) / (fica - .06f)) : 1 - su(u * 2.2f)));
    }

    @Override
    void malhas() {
        tesouras.comeca();
        tesoura(0, 0, 1.75f, ANTES, .15f);
        tesoura(1, 1, 1.75f, ANTES, .15f);
        tesoura(2, 0, 2.5f, .14f, .3f);
        tesoura(2, 1, 2.5f, .14f, .3f);
        tesouras.desenha(this, t);
    }

    @Override
    void meio() {
        super.meio();
        float br = 0;
        for (int i = 0; i < foram; i++) {
            br = Math.max(br, (i > 1 ? .42f : .24f) * exp(-(t - corte[i]) * 13));
        }
        quadros.brilho(this, t, ItadoriPecas.ENERGIA, ct, br > .02f ? br : 0, 1, .5f);
    }
}
