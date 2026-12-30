// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FzFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Foices;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;

import net.minecraft.world.phys.Vec3;

// Ilha Colossal (X): the blocks are the server's island (FzFx); here is the ki that holds it, its shadow, the dust and the light.
final class AtoIlha extends AtoFreeza {
    private static final float RASGA = INI + 12 * TK, SOLTA = INI + 60 * TK;

    private final UltGl.Sorte r = new UltGl.Sorte(55);
    private final int ilha;
    private final float raio;
    private final Vector3f chao;
    private final Foices ki = new Foices(KI, 5);
    private final Fios lig = new Fios(KI, true, 22, 0);
    private final Brasas brasas = new Brasas(KI, 1.4f);
    private final Estouros estouros = new Estouros(KI, 48);
    private final Lote marcas;
    private Vector3f alvo, c;
    private float bate = -1, quebra = -1;

    AtoIlha(int dono, Vec3 s, Vec3 dir, int ilha, float raio, double agora) {
        super("anel", FzNet.ILHA, dono, s, dir, agora, INI);
        this.ilha = ilha;
        fluxo(ilha, -1);
        this.raio = raio;
        chao = rel(s);
        c = new Vector3f(chao);
        luzes(.80f, .26f, 1);
        v.set("uAmb", .42f, .30f, .50f);
        float k = raio / 11;
        for (int i = 0; i < 5; i++) {
            ki.mais(v3(Math.sin(i * 2.4) * .55, 1, Math.cos(i * 2.4) * .55), (11.6f + .5f * (i % 2)) * k, .75f, .16f, 1.7f + .5f * (i % 3), (i % 2 == 1 ? -1 : 1) * (.7f + .2f * i), i * 1.9f);
        }
        marcas = lote(FreezaPecas.marcas());
        FreezaPecas.marca(marcas, t, chao, raio + .6f, INI, .6f);
        lote(lig.l);
        lote(brasas.l);
        lote(estouros.l);
        for (int i = n(130); i > 0; i--) {
            float a = r.f() * 6.283f, q = raio * (.85f + .2f * r.f());
            brasas.mais(t, new Vector3f(chao).add(cos(a) * q, .1f, sin(a) * q), v3(0, 3 + 6 * r.f(), 0), INI + .1f + .8f * r.f(), .5f + .7f * r.f(), .05f + .10f * r.f(), .6f);
        }
    }

    private int fios;

    // the locks of ki from his hand to the island, born as time goes (he may move meanwhile)
    @Override
    void passa(double agora) {
        super.passa(agora);
        while (fios < 17 && !cortado() && quebra < 0 && t > INI + .15f + (SOLTA - INI) * fios / 17) {
            Vector3f h = pes().add(para(-.36f, 2.75f, .1f));
            lig.mais(t, h, v3((r.f() - .5) * 14, -3 - 5 * r.f(), (r.f() - .5) * 14), (r.f() - .5f) * 5, t, .4f + .25f * r.f(), .5f, .12f + .12f * r.f());
            fios++;
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float cc, double agora) {
        switch (fase) {
            case 1 -> {
                marco(agora, INI + 32 * TK);
                alvo = rel(pos);
                FreezaPecas.marca(marcas, t, alvo, 16, t, 46 * TK);
            }
            case 2 -> {
                ouve(agora);
                alvo = rel(pos);
                bate = t;
                faiscas(brasas, r, new Vector3f(alvo).add(0, .5f, 0), 60, 6, 12, .3f, t, .05f, .5f, .8f, .06f, .12f, 1.2f);
            }
            case 3 -> {
                ouve(agora);
                quebra = t;
                c = rel(pos);
                estouros.mais(t, c, t, 5.5f, .8f, .3f, 1);
                faiscas(brasas, r, c, 120, 7, 14, -1, t, .06f, .5f, .9f, .06f, .14f, 1.2f);
            }
            default -> ouve(agora);
        }
    }

    @Override
    float fim() {
        return bate >= 0 ? bate + 3.6f : quebra >= 0 ? quebra + 1.8f : falou + 5;
    }

    @Override
    void quadro(double agora) {
        FzFx.Ilha i = FzFx.ilha(ilha, UltCena.parcial());
        if (i != null) {
            c = rel(i.pos());
        }
        boolean voa = t > RASGA && bate < 0 && quebra < 0 && !cortado();
        float qb = bate < 0 ? -1 : t - bate, vivo = su((t - INI) / .5f) * (bate >= 0 ? 1 - su(qb) : quebra >= 0 ? 1 - su((t - quebra) / .8f) : 1);
        lig.alvo(c);
        v.set("uImp", (voa || bate < 0 ? chao : alvo).x, (bate < 0 ? chao : alvo).y, (bate < 0 ? chao : alvo).z).set("uR", 16);
        volLiga = false;
        if (qb > 0) {
            anel(new Vector3f(alvo).add(0, .1f, 0), qb, 3.2f, 26, 7, 26);
        } else {
            anel(new Vector3f(chao).add(0, .1f, 0), t - RASGA, 1.3f, 7, 3.2f, 20);
        }
        v.set("uSomb", c.x, c.y - 4, c.z, raio).set("uSombF", voa ? .8f * su((t - RASGA) / .5f) : 0);
        luz(new Vector3f(c).add(0, -12, 0), 5, 13, bate < 0 ? 1.1f * vivo : 0);
        if (quebra >= 0) {
            luz(c, 3, 16, bate(t - quebra, 1.8f, 3.4f));
        }
        escuro(.55f * vivo);
        v.set("uVento", qb > 0 ? 2.4f * exp(-qb * 1.4f) : voa ? .5f : 0).set("uAro", c.x, c.z, 26, .5f * vivo * cc);
        v.set("uOnda", qb > 0 ? qb * 50 : -1).set("uOndaF", 0);
    }

    @Override
    void malhas() {
        solidas = true;
        float pr = bate >= 0 || quebra >= 0 ? 0 : su((t - RASGA - .1f) / .7f) * corta;
        ki.desenha(this, new Vector3f(c).add(0, -3.5f, 0), pr, t * .9f, 0, 1);
        feito(lig.l);
        feito(brasas.l);
        feito(estouros.l);
        if (!cortado() && quebra < 0) {
            marcas.desenha(this, t);
        }
    }

    @Override
    Vec3 centro() {
        return alvo == null ? ancora : ancora.add((alvo.x + chao.x) / 2, alvo.y, (alvo.z + chao.z) / 2);
    }

    @Override
    void livra() {
        super.livra();
        ki.livra();
    }
}
