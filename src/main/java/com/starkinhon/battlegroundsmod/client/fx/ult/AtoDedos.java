// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.FOGO;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;

import net.minecraft.world.phys.Vec3;

// Dois Dedos (Shift+B): the ground lights up under them, its stones float, and the column of fire comes out whole.
final class AtoDedos extends AtoFreeza {
    private static final float RAC = INI + 6 * TK, BUM = INI + 36 * TK, R0 = 18, AREA = 25;
    private static final float[] CUPULA = {1.12f, .85f, .7f, .22f}, COLUNA = {3.5f, 1.15f, .60f, 0};

    private final UltGl.Sorte r = new UltGl.Sorte(43);
    private final Orbes bola = new Orbes(5, KI, 2.1f, false, 0, 0, 24);
    private final Brasas brasas = new Brasas(FOGO, 1.2f);
    private final Lote marcas, jorros;
    private float bum = -1;

    AtoDedos(int dono, Vec3 pos, Vec3 dir, double agora) {
        super("fz_fogo", FzNet.DEDOS, dono, pos, dir, agora, INI);
        fogo();
        massa(.84f, .69f, .62f, FOGO, CUPULA, COLUNA);
        ceu(.050f, .012f, .040f, .46f, .08f, .06f, .92f, .30f, .14f);
        v.set("uAmb", .34f, .19f, .22f).set("uFogE", .44f, .13f, .06f).set("uImp", pe.x, pe.y, pe.z).set("uR", AREA);
        marcas = lote(FreezaPecas.marcas());
        FreezaPecas.marca(marcas, t, pe, AREA, RAC, BUM - RAC);
        jorros = lote(FreezaPecas.colunas());
        for (int i = 0; i < 26; i++) {
            float a = r.f() * 6.283f, q = 4 + 19 * (float) Math.sqrt(r.d()), n = RAC + .35f + 1.05f * (float) Math.sqrt(r.d());
            FreezaPecas.coluna(jorros, t, noChao(a, q, 0), n, .45f + .35f * r.f(), 3.5f + 5 * (n - RAC) * r.f(), .35f + .35f * r.f());
        }
        lote(brasas.l);
        for (int i = n(150); i > 0; i--) {
            brasas.mais(t, noChao(r.f() * 6.283f, 24 * (float) Math.sqrt(r.d()), .1f), v3(0, 3 + 8 * r.f(), 0), RAC + .2f + 1.2f * r.f(), .6f + .7f * r.f(), .05f + .12f * r.f(), .8f);
        }
        pedras(new Lascas(43, pos, n(110), 24, RAC, .9f, 1.5f, 6, .25f, .85f));
    }

    private Vector3f noChao(float a, float q, float acima) {
        float x = pe.x + cos(a) * q, z = pe.z + sin(a) * q;
        return new Vector3f(x, chao(x, z, pe.y, 10) + acima, z);
    }

    @Override
    boolean pequeno() {
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        if (fase == 1) {
            marco(agora, RAC);
        } else if (fase == 2) {
            marco(agora, BUM);
            bum = t;
            for (int i = n(380); i > 0; i--) {
                float a = r.f() * 6.283f, q = 15 * r.f(), v = 10 + 22 * r.f();
                brasas.mais(t, new Vector3f(pe).add(cos(a) * q, 2 + 14 * r.f(), sin(a) * q), v3(cos(a) * v, 22 + 62 * r.f(), sin(a) * v), t + .05f + .5f * r.f(), 1.3f + 2.4f * r.f(), .12f + .42f * r.f() * r.f(), 4);
            }
        } else {
            ouve(agora);
        }
    }

    @Override
    float fim() {
        return bum < 0 ? falou + 3.5f : bum + 6.4f;
    }

    @Override
    float jogou() {
        return bum < 0 ? -1 : t - bum;
    }

    @Override
    float[] joga(float q) {
        return new float[] {22 * q, 46 * q - 12 * q * q};
    }

    @Override
    void quadro(double agora) {
        float q = bum < 0 ? -1 : t - bum, pul = 1 + .05f * sin(t * 23) + .04f * sin(t * 37), ac = su((t - RAC) / 1.4f), vivo = su(t - INI) * (1 - su((q - 3.4f) / 2.6f));
        volLiga = false;
        bola.comeca();
        if (t > INI + .1f && q < .1f) {
            bola.mais(dedos(), .13f * su((t - INI - .1f) / .3f) * (1 + .3f * su((t - BUM + .3f) / .3f)) * corta, null, 0, .5f, t * 4, 0, 0);
        }
        if (q > 0 && q < 6.3f) {
            explosao(new Vector3f(pe).add(0, -1, 0), R0, q + .02f, su((q - 3) / 3.2f) * .98f, .05f, 1, pe.y - 15);
        }
        luz(new Vector3f(pe).add(0, q > 0 ? 16 : -1 + 2 * ac, 0), q > 0 ? 12 : 9, q > 0 ? 50 : 18, (q > 0 ? 3.3f * exp(-Math.max(0, q - .9f) * .7f) * (1 - su((q - 4) / 2)) : .95f * ac) * pul);
        escuro(.93f * vivo);
        v.set("uFogoC", q > 0 ? .7f * exp(-Math.max(0, q - .8f) * .85f) : 0).set("uAro", pe.x, pe.z, q > 0 ? 24 + 120 * eo(q / 3, 2) : 0, q > 0 ? exp(-q * .6f) : 0)
                .set("uRacha", t > RAC ? Math.min(36, 6 + 24 * (t - RAC)) + (q > 0 ? Math.min(50, 60 * q) : 0) : 0).set("uRachaF", su((t - RAC) / .4f) * (1 - su((q - 3) / 3)) * cc).set("uOnda", q > 0 ? q * 60 : -1)
                .set("uOndaF", q > 0 ? 1.2f * exp(-q * 1.4f) : 0).set("uVento", q > 0 ? 2.6f * exp(-q * .9f) : .5f * ac * cc).set("uBrasa", q > 0 ? exp(-Math.max(0, q - 2) * .45f) * (1 - su((q - 4.8f) / 1.5f)) : 0);
    }

    // his two fingers, up
    private Vector3f dedos() {
        net.minecraft.world.entity.Entity e = entidade();
        return e == null ? LONGE : rel(e.getPosition(UltCena.parcial())).add(para(-.36f, e.getBbHeight() * 1.27f, .1f));
    }

    @Override
    void malhas() {
        solidas = true;
        feito(brasas.l);
        if (!cortado() && bum < 0) {
            jorros.desenha(this, t);
            marcas.desenha(this, t);
        }
    }

    @Override
    void frente() {
        bola.desenha(this);
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
