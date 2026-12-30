// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.solto;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Discos;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Foices;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// Kienzan Duplo (Z): two saws of ki, teeth on the rim, drawn where the server's discs are.
final class AtoKienzan extends AtoFreeza {
    private static final float SOLTA = INI + 15 * TK;

    private record Corte(Vector3f p, float t) {
    }

    private final UltGl.Sorte r = new UltGl.Sorte(31);
    private final Discos discos = new Discos();
    private final Brasas brasas = new Brasas(KI, .1f);
    private final Estouros estouros = new Estouros(KI, 40);
    private final Orbes orbes = new Orbes(5, KI, 2.1f, false, 0, 0, 24);
    private final Foices corte;
    private final List<Corte> cortes = new ArrayList<>();
    private final Vector3f[] onde = new Vector3f[2];
    private final float[] raio = new float[2], rumo = new float[2], sobra = new float[2], sumiu = {-1, -1};
    private float giro;

    AtoKienzan(int dono, Vec3 pos, Vec3 dir, int a, int b, double agora) {
        super("anel", FzNet.KIENZAN, dono, pos, dir, agora, INI);
        fluxo(a, b);
        v.set("uAmb", .44f, .30f, .44f);
        lote(brasas.l);
        lote(estouros.l);
        corte = new Foices(KI, 2).mais(v3(.16, 1, .1), 2.3f, .30f, .025f, 2.6f, 1, .2f).mais(v3(-.3, 1, .05), 1.7f, .22f, .02f, 2.2f, 1.1f, 3.3f);
        for (int i = 0; i < 2; i++) {
            onde[i] = maos(i);
            for (int k = n(60); k > 0; k--) {
                Vector3f d = solto(r);
                brasas.mais(t, new Vector3f(onde[i]).add(new Vector3f(d).mul(.9f)), v3(-d.z, .3, d.x).mul(2.6f), INI + .7f * r.f(), .25f + .3f * r.f(), .018f + .03f * r.f(), .3f);
            }
        }
    }

    private Vector3f maos(int i) {
        return pes().add(para(i == 0 ? -.42f : .42f, 2.9f, .05f));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        ouve(agora);
        if (fase != 1) {
            return;
        }
        Vector3f p = rel(pos);
        cortes.add(new Corte(p, t));
        estouros.mais(t, p, t, c > 0 ? 1.1f : 1.5f, .5f, .4f, 1);
        faiscas(brasas, r, p, c > 0 ? 45 : 90, 5, 9, -1, t, .03f, .4f, .7f, .035f, .06f, 1);
    }

    @Override
    float fim() {
        return falou + (t < SOLTA + .2f || sumiu[0] < 0 || sumiu[1] < 0 ? 5 : 1.6f);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        giro += dt * (6 + 20 * su((t - INI) / .6f));
        for (int i = 0; i < 2; i++) {
            DbFx.Ponto p = ponto(SubNet.SAW, i);
            if (p == null || p.fim()) {
                if (t > INI + .3f && sumiu[i] < 0) {
                    sumiu[i] = t;
                    falou = t;
                }
                if (t < SOLTA) {
                    onde[i] = maos(i);
                }
                continue;
            }
            falou = t;
            Vector3f novo = rel(p.pos()), foi = new Vector3f(novo).sub(onde[i]);
            if (t > SOLTA && foi.x * foi.x + foi.z * foi.z > 1.0e-5) {
                rumo[i] = (float) Math.atan2(foi.x, foi.z);
            }
            onde[i] = novo;
            if (t > SOLTA) {
                for (sobra[i] += dt * n(50); sobra[i] > 1; sobra[i]--) {
                    float a = r.f() * 6.283f, ca = cos(a), sa = sin(a);
                    brasas.mais(t, new Vector3f(novo).add(ca * .85f, 0, sa * .85f), v3(-sa * 5, (r.f() - .3) * 2, ca * 5), t, .2f + .45f * r.f(), .02f + .04f * r.f(), .6f);
                }
            }
        }
    }

    @Override
    void quadro(double agora) {
        float q = t - SOLTA, vivo = 0, hit = cortes.isEmpty() ? -1 : t - cortes.get(cortes.size() - 1).t;
        orbes.comeca();
        for (int i = 0; i < 2; i++) {
            float forma = t < INI + .1f ? 0 : .9f * eo((t - INI - .1f) / .6f, 2.2f) * (1 + .16f * exp(-Math.abs(t - INI - .5f) * 14)), some = sumiu[i] < 0 ? 1 : 1 - su((t - sumiu[i]) / .25f);
            raio[i] = forma * some * corta;
            vivo = Math.max(vivo, su((t - INI) / .4f) * some);
            float a = t > INI && t < INI + .55f ? .20f * su((t - INI) / .15f) * (1 - su((t - INI - .3f) / .25f)) : 0;
            orbes.mais(onde[i], a, null, 0, .2f + i * .3f, t * 3, 0, 0);
        }
        poe("uBola", onde[0]);
        v.set("uBr", .6f).set("uAlc", 6).set("uLuz", 1.1f * su(raio[0] / .9f) * cc);
        luz2(onde[1], 6, 1.1f * su(raio[1] / .9f));
        if (hit >= 0 && hit < .6f) {
            luz(cortes.get(cortes.size() - 1).p, .6f, 6, 1.1f * su(raio[0] / .9f) + bate(hit, 1.4f, 6));
        }
        escuro(.34f * Math.max(vivo, 1 - su((hit < 0 ? 9 : hit - .3f) / .5f)));
        cortes.removeIf(c -> t - c.t > .5f);
    }

    @Override
    void malhas() {
        solidas = true;
        float q = t - SOLTA;
        for (int i = 0; i < 2; i++) {
            disco(i, q, true);
        }
        feito(brasas.l);
        feito(estouros.l);
        for (Corte c : cortes) {
            float qb = t - c.t;
            corte.desenha(this, c.p, cl(qb / .1f, 0, 1), qb * 3, cl((qb - .08f) / .3f, 0, 1), 1);
        }
    }

    private void disco(int i, float q, boolean solida) {
        discos.desenha(this, onde[i], raio[i], (i == 1 ? -1 : 1) * giro, q > 0 ? (i == 1 ? .22f : -.22f) * exp(-q * 1.4f) : .05f * sin(t * 9 + i), q > 0 ? rumo[i] : 0, i * 7, solida);
    }

    @Override
    void frente() {
        for (int i = 0; i < 2; i++) {
            disco(i, t - SOLTA, false);
        }
        orbes.desenha(this);
    }

    @Override
    Vec3 centro() {
        return ancora.add((onde[0].x + onde[1].x) / 2, onde[0].y, (onde[0].z + onde[1].z) / 2);
    }

    @Override
    void livra() {
        super.livra();
        discos.livra();
        orbes.livra();
        corte.livra();
    }
}
