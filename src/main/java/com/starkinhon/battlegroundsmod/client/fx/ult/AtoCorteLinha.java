// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Esteira;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Linha;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.phys.Vec3;

// Line Cut (C): eight blocks in one stroke. A thread of light stays in the air, shakes like a string and breaks into drops; a slit with its
// rim lit stays in the ground. Who it went through only opens after the click.
final class AtoCorteLinha extends AtoMiwa {
    private static final float CORRE = .15f;

    private final Vector3f chegada, o;
    private final float z;
    private float clique = -1, abriu = -1;

    AtoCorteLinha(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(MiwaNet.LINHA, dono, pos, dir, 29, agora);
        o = rel(pos);
        z = (float) dir.length();
        chegada = vai(0, 0, z).add(pe);
        luz(INI, vai(0, 1, z * .5).add(o), .7f, 5, 5);
        if (z > .5f) {
            linhas.add(new Linha(vai(0, PEITO, -.3).add(o), vai(0, PEITO, z + .3).add(o), INI, CORRE, .75f));
            esteiras.add(new Esteira(vai(0, 0, .2).add(pe), new Vector3f(chegada), INI, z / CORRE, 1, true));
            for (int i = n(90); i > 0; i--) {
                float g = gotas.r.f();
                gotas.uma(t, vai((gotas.r.f() - .5) * .08, PEITO + (gotas.r.f() - .5) * .08, z * gotas.r.f()).add(o), vai((gotas.r.f() - .5) * 1.6, (gotas.r.f() - .3) * 1.5, .5 + 1.5 * gotas.r.f()),
                        INI + .3f + .45f * gotas.r.f(), .3f + .5f * gotas.r.f(), .005f + .010f * g * g, 7);
            }
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            cortes.add(new Corte((int) b, INI + .1f, -.29f, 5.5f, 1, .86f, 1.2f, 7.7f + cortes.size()));
        } else if (fase == 2) {
            Corte x = corte((int) b);
            if (x == null) {
                cortes.add(x = new Corte((int) b, t - .05f, -.29f, 5.5f, 1, .86f, 1.2f, 7.7f));
            }
            x.abre(t, 1.6f);
            if (x.acha(this)) {
                gotas.respingo(t, x, t, 90, 7);
                if (abriu < 0) {
                    abriu = t;
                    luz(t, new Vector3f(x.p).fma(.4f, x.fora), 1, 5, 4.4f);
                    ripa(t, vai(0, 0, .4).add(x.p), 1.9f, .24f, .18f);
                }
            }
        } else if (fase == 3) {
            clique = t;
        }
    }

    @Override
    void corta(double agora) {
        super.corta(agora);
        cortes.removeIf(c -> c.abre > t);
    }

    @Override
    float fim() {
        // (the closed ones wait for the server to open them; one it never opened goes)
        return Math.max(INI + 2.7f, abriu < 0 ? 0 : abriu + 1.7f);
    }

    @Override
    void quadro(double agora) {
        if (abriu < 0 && t > INI + 1) {
            cortes.clear();
        }
        bainha = clique < 0 ? 0 : .9f * cai(t - clique, 6);
        lamina = 1.5f * exp(-(t - INI) * 5);
        anel(chegada, t - INI - CORRE, .5f, 1.2f, .34f, 12);
        claro(pe, 0, 5);
    }

    @Override
    Vec3 centro() {
        return mundo(vai(0, 0, z * .5).add(pe));
    }
}
