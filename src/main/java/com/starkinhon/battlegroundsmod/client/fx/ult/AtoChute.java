// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// C: Chute. The leg lets go a blade of air lying flat, almost clear but for its edge, and the earth comes up behind it in a
// curtain with the same curve.
final class AtoChute extends AtoSaitama {
    private static final float T0 = INICIO + .3f, TV = .4f, ZA = 1.9f;
    private static final int NU = 60, NV = 14;

    private final boolean noChao;
    private final Mesh lamina;
    private final Vals la = new Vals();
    private final Estalos luzes;
    private Cacos terra;
    private boolean assentou;

    AtoChute(int id, Vec3 pes, Vec3 dir, double agora) {
        super("sa_chute", "opm.chute", id, pes, agora, T0);
        v.set("uCorL", 1, .97f, .92f);
        noChao = pisa(pes, 1.6);
        palco = new Palco(this, noChao ? noChao(pes) : pes, dir.x, dir.z);
        float[] g = new float[(NU + 1) * (NV + 1) * 6];
        for (int l = 0, o = 0; l < 2; l++) {
            for (int i = 0; i <= NU; i++) {
                for (int j = 0; j <= NV; j++, o += 3) {
                    g[o] = i / (float) NU;
                    g[o + 1] = (float) Math.pow(j / (double) NV, 1.6);
                    g[o + 2] = 1 - 2 * l;
                }
            }
        }
        lamina = malha(SaitamaPecas.grade(g, NU, NV, 1));
        Sorte r = new Sorte(191);
        if (noChao) {
            terra = peca(new Cacos(this, palco, 14));
            for (int i = 0; i < Cacos.quantos(150); i++) {
                float z = 1.6f + 15.6f * r.f(), s = r.f() < .5f ? -1 : 1, f = (z - 1.2f) / 16;
                terra.mais(s * (.2f + .9f * r.f()), -.1f, z, v3(s * (1.5f + 4.5f * r.f()), 2.5f + 5.5f * r.f(), 3 + 8 * r.f()),
                        T0 + TV * (1 - (float) Math.pow(Math.max(1 - f, 0), .741)) + .02f * r.f(), 1.3f + .8f * r.f(), .05f + .17f * r.f() * r.f());
            }
        }
        luzes = peca(new Estalos(this, null, 41));
    }

    @Override
    float fim() {
        return T0 + 2.7f + ANTES;
    }

    private static float zF(float p) {
        return 1.2f + 16 * (1 - (float) Math.pow(1 - cl((p - T0) / TV, 0, 1), 1.35));
    }

    @Override
    void acerto(int id, Vec3 onde, float quanto) {
        luzes.mais(rel(onde), p(), .2f, 1.7f, 26, v3(0, 1, 0), .85f);
    }

    @Override
    void quadro(double agora) {
        float q = p() - T0, z = zF(p());
        if (terra != null && !assentou && q > .5f) {
            assentou = true;
            terra.assenta();
        }
        la.set("uLa", z + (q > TV ? (q - TV) * 5 : 0), 1.1f + .19f * z, su((q - TV + .06f) / .5f), su(q / .2f));
        volLiga = false;
        if (noChao && q > 0 && q < 2) {
            volume(30, 0, 1, 9.5f, 12.5f, -1.6f);
            v.set("uCo", z, q, 0, 0).set("uTe", 1);
        }
        luz(palco.no(0, 1, z), .5f, 3, .6f * exp(-q * 8));
        v.set("uVento", 1.7f * exp(-q * 2.6f));
        if (q < TV) {
            dobra(palco.mundo(0, .8f, z + .3f), 3.2f, .25f, q);
        }
    }

    @Override
    void frente() {
        if (p() - T0 < TV + .55f) {
            desenha("sa_lamina", lamina, 0, UltGl.ALFA, palco.daqui(la));
        }
        super.frente();
    }

    @Override
    Vec3 centro() {
        return palco.mundo(0, 1, zF(p()) / 2);
    }

    @Override
    void camera(Lente c, float k) {
        float q = p() - T0, b = su(q / .1f) * (1 - lento(q - .8f)) * k;
        c.d = 4 + .9f * b;
        c.lado = .95f + .9f * b;
        c.alto = .15f + .75f * b;
        c.fov = 70 + 6 * b;
    }
}
