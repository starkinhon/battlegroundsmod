// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Foices;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;

import net.minecraft.world.phys.Vec3;

// Blitz da Cauda (B): gone in a streak, the ring closes behind the target, the tail leaves a thin arc, the heel comes down.
final class AtoBlitz extends AtoFreeza {
    private final UltGl.Sorte r = new UltGl.Sorte(83);
    private final Fios riscos = new Fios(KI, false, 26, 0);
    private final Estouros estouros = new Estouros(KI, 44);
    private final Brasas brasas = new Brasas(KI, .2f);
    private final Lote marcas;
    private Foices cauda, calcanhar;
    private Vector3f costas, bate;
    private float virou, some = -1, rabo = -1, hit = -1, chute = -1, alto;

    AtoBlitz(int dono, Vec3 pos, Vec3 dir, double agora) {
        super("anel", FzNet.BLITZ, dono, pos, dir, agora, INI);
        luzes(.86f, .28f, .95f);
        v.set("uAmb", .46f, .34f, .50f).set("uR", 3);
        marcas = lote(FreezaPecas.marcas());
        lote(riscos.l);
        lote(estouros.l);
        lote(brasas.l);
        bate = la(0, 1.2f, 6);
    }

    // The body turns to streaks along the way he went (or comes out of them).
    private void risca(Vector3f p, Vector3f d, boolean chega) {
        for (int i = 0; i < 26; i++) {
            Vector3f a = new Vector3f(p).add(para((r.f() - .5f) * .8f, .15f + 1.9f * r.f(), (r.f() - .5f) * .3f)), b = new Vector3f(a).add(new Vector3f(d).mul(1.2f + 2.6f * r.f()));
            riscos.mais(t, chega ? b : a, chega ? a : b, 0, t + .06f * r.f(), .14f + .12f * r.f(), .7f, .02f + .03f * r.f());
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        ouve(agora);
        Vector3f p = rel(pos);
        switch (fase) {
            case 1 -> {
                rumo(dir.x, dir.z);
                some = t;
                costas = p;
                bate = new Vector3f(p).add(para(0, 1.2f, -1.7f));
                risca(pe, para(0, 0, 1), false);
                FreezaPecas.marca(marcas, t, p, 1.5f, t, 10 * TK);
            }
            case 2 -> {
                rabo = t;
                costas = p;
                virou = (float) Math.atan2(dir.x, dir.z);
                rumo(dir.x, dir.z);
                risca(p, para(0, 0, 1), true);
                cauda = new Foices(KI, 2).mais(para(.10f, 1, 0), 2.5f, .34f, .03f, 3.6f, 1, 0).mais(para(-.06f, 1, .08f), 2.15f, .16f, .02f, 3, 1, -.35f);
                calcanhar = new Foices(KI, 1).mais(para(-1, .06f, 0), 2, .26f, .025f, 2.7f, 1, 0);
            }
            case 3 -> {
                hit = t;
                bate = p;
                estouros.mais(t, p, t, 1.3f, .45f, .2f, 1);
                faiscas(brasas, r, p, 60, 3.2f, 8, -1, t, .03f, .35f, .6f, .03f, .06f, .8f);
            }
            case 4 -> risca(p, v3(0, 1, 0), false);
            case 5 -> risca(p, v3(0, 1, 0), true);
            case 6 -> {
                chute = t;
                alto = (float) dir.y;
                bate = new Vector3f(p).add(0, .8f, 0);
                Vector3f em = new Vector3f(p).add(dir.toVector3f());
                estouros.mais(t, em, t, 1.2f, .4f, .6f, 1);
                estouros.mais(t, new Vector3f(p).add(0, .2f, 0), t + .1f, 2.4f, .8f, .9f, .7f);
                faiscas(brasas, r, em, 40, 2.8f, 7, -1, t, .03f, .35f, .6f, .03f, .06f, .8f);
                faiscas(brasas, r, new Vector3f(p).add(0, .2f, 0), 90, 4.4f, 11, 0, t + .1f, .03f, .35f, .6f, .03f, .06f, .8f);
                v.set("uImp", p.x, p.y, p.z);
            }
            default -> {
            }
        }
    }

    @Override
    float fim() {
        return falou + (chute >= 0 ? 2 : 1.3f);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float qc = chute < 0 ? -1 : t - chute;
        if (qc > .1f) {
            anel(new Vector3f(bate).add(0, -.7f, 0), qc - .1f, 1.5f, 7, 2, 18);
        }
        float l = (hit < 0 ? 0 : bate(t - hit, 1.4f, 7)) + bate(qc, 2, 4.5f) + (some >= 0 && hit < 0 ? .5f * su((t - some) / .3f) * (1 - su((t - falou - .5f) / .5f)) : 0);
        luz(bate, .6f, 7, l);
        escuro(some < 0 ? 0 : .30f * su((t - some) / .2f) * (1 - su((t - falou - .5f) / .7f)));
    }

    @Override
    void malhas() {
        solidas = true;
        feito(riscos.l);
        feito(estouros.l);
        feito(brasas.l);
        if (rabo >= 0) {
            float h = t - rabo - .06f;
            cauda.desenha(this, new Vector3f(costas).add(0, 1.25f, 0), h > 0 ? cl(h / .14f, 0, 1) : 0, virou - 1.2f + 5.2f * su(h / .24f), cl((h - .16f) / .24f, 0, 1), 1);
        }
        if (chute >= 0) {
            float c = t - chute + .05f;
            calcanhar.desenha(this, new Vector3f(bate).add(0, .8f + alto * (1 - su(c / .15f)), 0), cl(c / .1f, 0, 1), -1.6f + 2.6f * su(c / .16f), cl((c - .12f) / .28f, 0, 1), 1);
        }
        if (!cortado()) {
            marcas.desenha(this, t);
        }
    }

    @Override
    Vec3 centro() {
        return mundo(bate);
    }

    private Vec3 mundo(Vector3f p) {
        return ancora.add(p.x, p.y, p.z);
    }

    @Override
    void livra() {
        super.livra();
        if (cauda != null) {
            cauda.livra();
            calcanhar.livra();
        }
    }
}
