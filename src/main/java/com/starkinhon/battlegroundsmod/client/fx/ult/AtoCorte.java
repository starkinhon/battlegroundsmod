// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.FOGO;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.solto;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Feixes;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;

import net.minecraft.world.phys.Vec3;

// Corte do Planeta (Shift+C): the beam sweeps the ground, the trench stays lit behind it, and the fire comes out of it, one
// explosion pushing the next one.
final class AtoCorte extends AtoFreeza {
    private static final float V0 = INI + 9 * TK, V1 = V0 + 18 * TK, PS = .075f;
    private static final int N = 11;

    private final UltGl.Sorte r = new UltGl.Sorte(37);
    private final Feixes raio = new Feixes();
    private final Orbes bolas = new Orbes(5, KI, 2.1f, false, 0, 0, 24);
    private final Brasas fagulhas = new Brasas(KI, -2.5f), brasas = new Brasas(FOGO, 1.6f);
    private Vector3f a, ab, meio, fim, mao;
    private float abre = -1, estoura = -1, solta;
    private int feixe = -1;

    AtoCorte(int dono, Vec3 pos, Vec3 dir, int feixe, double agora) {
        super("fz_fila", FzNet.CORTE, dono, pos, dir, agora, INI);
        fluxo(feixe, -1);
        massa(.84f, .68f, .64f, FOGO, cupula, coluna);
        ceu(.060f, .012f, .040f, .48f, .07f, .10f, .95f, .30f, .20f);
        v.set("uAmb", .36f, .18f, .26f).set("uR", 1);
        meio = new Vector3f(pe);
        lote(raio.l);
        lote(fagulhas.l);
        lote(brasas.l);
    }

    @Override
    boolean pequeno() {
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        if (fase == 1) {
            marco(agora, V0);
            abre = t;
            a = rel(pos);
            ab = dir.toVector3f();
            meio = new Vector3f(a).add(new Vector3f(ab).mul(.5f));
            v.set("uVa", a.x, a.z, a.x + ab.x, a.z + ab.z).set("uImp", meio.x, meio.y, meio.z);
            return;
        }
        ouve(agora);
        if (fase != 2 || a == null) {
            return;
        }
        if (estoura < 0) {
            // whichever came first says when the row started
            estoura = t - c * PS;
        }
        Vector3f p = rel(pos).add(0, 1, 0);
        for (int i = n(38); i > 0; i--) {
            Vector3f d = solto(r);
            d.y = Math.abs(d.y);
            brasas.mais(t, new Vector3f(d).mul(b * .5f).add(p), d.mul(b * (1.4f + 2.6f * r.f())).add(0, 7 * r.f(), 0), t + .08f + .1f * r.f(), .9f + 1.9f * r.f(), .10f + .34f * r.f() * r.f(), 2.4f);
        }
    }

    @Override
    float fim() {
        return estoura < 0 ? falou + 4 : estoura + .75f + 4.4f;
    }

    // Where the beam touches the ground now.
    private Vector3f ponto(float u) {
        Vector3f p = new Vector3f(a).add(new Vector3f(ab).mul(u));
        p.y = chao(p.x, p.z, p.y, 9);
        return p;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        if (abre < 0 || cortado() || t > V1) {
            return;
        }
        float u = cl((t - V0) / (V1 - V0), 0, 1);
        fim = ponto(u);
        Vector3f d = new Vector3f(ab).normalize();
        for (solta += dt * n(290); solta > 1; solta--) {
            float volta = -4 - 12 * r.f(), lado = (r.f() - .5f) * 13;
            fagulhas.mais(t, new Vector3f(fim).add(0, .2f, 0), v3(d.x * volta - d.z * lado, 6 + 13 * r.f(), d.z * volta + d.x * lado), t, .4f + .7f * r.f(), .06f + .15f * r.f(), .8f);
        }
    }

    @Override
    void quadro(double agora) {
        float q = estoura < 0 ? -1 : t - estoura, u = cl((t - V0) / (V1 - V0), 0, 1), corre = t - V1, pul = 1 + .05f * sin(t * 23);
        volLiga = false;
        mao = mao(0);
        bolas.comeca();
        bolas.mais(mao, .34f * su((t - INI) / .4f) * (1 - su(corre / .15f)) * (1 + .12f * sin(t * 60)) * corta, null, 0, .3f, t * 4, 0, 0);
        boolean varre = abre >= 0 && fim != null && t < V1 && !cortado();
        if (varre) {
            bolas.mais(new Vector3f(fim).add(0, .3f, 0), 1.5f * (1 + .10f * sin(t * 71)), null, 0, .7f, t * 6, 0, 0);
        }
        if (fim != null) {
            // he is low and far: aimed any deeper it would go under the grass on the way
            Vector3f b = new Vector3f(fim).add(0, -.2f, 0);
            if (feixe < 0) {
                feixe = raio.mais(t, mao, b, V0, 1.5f, .55f, .05f);
            } else {
                raio.muda(feixe, mao, b, V0, 1.5f, .55f, .05f);
            }
        }
        if (q > 0 && q < 4) {
            volLiga = true;
        }
        if (abre < 0) {
            luz(mao, .5f, 4, .6f * su((t - INI) / .4f));
        } else if (q < 0) {
            luz(new Vector3f(varre ? fim : meio).add(0, 1.2f, 0), .8f, varre ? 11 : 16, (varre ? 1.7f : .9f * exp(-Math.max(0, corre) * .8f) + .9f * (float) Math.pow(cl(corre / .45f, 0, 1), 3)) * pul);
            luzes(1, .22f, .62f);
        } else {
            fogo();
            luz(new Vector3f(a).add(new Vector3f(ab).mul(cl(q / .75f, 0, 1) * .8f + .1f)).add(0, 9, 0), 9, 40, 2.8f * exp(-Math.max(0, q - 1) * .85f) * pul);
        }
        escuro(su((t - INI) / .6f) * (1 - su((q - 2.4f) / 1.8f)) * mx(.62f, .92f, su(corre / .5f)));
        v.set("uVb", u * 1.02f, abre < 0 ? 0 : (q < 0 ? 1.1f : .9f) * (1 - su((q - 1.6f) / 2.2f)) * cc, meio.y, 2.6f).set("uFogoC", q > 0 ? .5f * exp(-Math.max(0, q - .8f)) : 0).set("uVento", q > 0 ? 2.2f * exp(-q) : 0)
                .set("uOnda", q > 0 ? q * 60 : -1).set("uOndaF", q > 0 ? .9f * exp(-q * 1.7f) : 0);
    }

    // The row of explosions is worked out along x: the picture turns round the middle of the trench to fit it.
    @Override
    Vals doVolume(Vals own) {
        float q = t - estoura, l = (float) Math.hypot(ab.x, ab.z), g = meio.y;
        Matrix4f m = new Matrix4f().translation(meio).rotateY((float) Math.atan2(-ab.z, ab.x)).translate(-meio.x, -meio.y, -meio.z), vista = new Matrix4f().set(v.all("viewMatrix")).mul(m),
                volta = new Matrix4f(vista).invert();
        float[] b = v.all("uBola");
        Vector3f luz = new Matrix4f(m).invert().transformPosition(new Vector3f(b[0], b[1], b[2]));
        return own.mat("viewMatrix", vista).mat("uIV", volta).set("uCam", volta.m30(), volta.m31(), volta.m32()).set("uBola", luz.x, luz.y, luz.z).set("uCe", meio.x, g - 1, meio.z, 9).set("uKe", q, 0, .05f, 1)
                .set("uFi", meio.x - l / 2, l / (N - 1), N, 0).set("uFt", PS, 9, 14, 1.15f).set("uVS", meio.x, g + 6, meio.z, 58).set("uPiso", g - 12).set("uTeto", g + 28);
    }

    @Override
    void malhas() {
        solidas = true;
        raio.desenha(this, tempoDoRaio(), true);
        feito(fagulhas.l);
        feito(brasas.l);
    }

    private float tempoDoRaio() {
        return cortado() ? V0 + .55f + th * 3 : t < V1 ? Math.min(t, V0 + .55f) : V0 + .55f + (t - V1) * 3;
    }

    @Override
    void frente() {
        raio.desenha(this, tempoDoRaio(), false);
        bolas.desenha(this);
    }

    @Override
    Vec3 centro() {
        return ancora.add(meio.x, meio.y, meio.z);
    }

    @Override
    void livra() {
        super.livra();
        bolas.livra();
    }
}
