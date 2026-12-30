// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.world.phys.Vec3;

// X: Gancho. The uppercut pulls the air up with it: two sheets of steam twisted round each other, 26 blocks high, with the
// earth coming up out of the hole at their foot.
final class AtoGancho extends AtoSaitama {
    private static final float T0 = INICIO + .35f, ZA = 1.7f, H = 26, SOBE = .42f;

    private final boolean noChao;
    private Cacos terra;
    private boolean assentou;

    AtoGancho(int id, Vec3 alvo, Vec3 dir, double agora) {
        super("sa_gancho", "opm.gancho", id, alvo, agora, T0);
        bloom = .14f;
        noChao = pisa(alvo, 1.6);
        Vec3 base = noChao ? noChao(alvo) : alvo;
        palco = new Palco(this, base.subtract(dir.x * ZA, 0, dir.z * ZA), dir.x, dir.z);
        Sorte r = new Sorte(91);
        if (noChao) {
            terra = peca(new Cacos(this, palco, 8));
            for (int i = 0; i < Cacos.quantos(150); i++) {
                float a = r.f() * VOLTA, q = 2.6f * raiz(r.d()), s = 1 + 3.4f * r.f();
                terra.mais(cos(a) * q, -.2f, ZA + sin(a) * q, v3(cos(a + .8f) * s, 7 + 17 * r.f() * r.f(), sin(a + .8f) * s), T0 + .05f * r.f(), 2.3f + .7f * r.f(),
                        .06f + .2f * r.f() * r.f());
            }
        }
        Sopros ar = peca(new Sopros(this, palco, 3, .6f, 22));
        for (int i = 0; i < 40; i++) {
            float y = 24 * (float) Math.pow(r.d(), 1.2), a = r.f() * VOLTA, R = 1.6f + .07f * y + .6f * r.f();
            ar.mais(v3(cos(a) * R, y, ZA + sin(a) * R), v3(cos(a + 1.3f) * R * 1.45f, y + 2.2f, ZA + sin(a + 1.3f) * R * 1.45f),
                    v3(cos(a + 2.5f) * R * 1.1f, y + 4 + 2 * r.f(), ZA + sin(a + 2.5f) * R * 1.1f),
                    T0 + SOBE * (1 - (float) Math.pow(1 - y / H, .45)) + .04f * r.f() + .3f * r.f() * r.f(), .38f + .25f * r.f(), .75f, .08f + .15f * r.f(), 0, 2);
        }
        peca(new Estalos(this, palco, 33)).mais(v3(0, 1.45f, ZA - .3f), T0, .24f, 1.9f, 32, v3(0, 1, 0), .2f);
    }

    @Override
    float fim() {
        return T0 + 3.4f + ANTES;
    }

    @Override
    void quadro(double agora) {
        float q = p() - T0;
        if (terra != null && !assentou && q > .25f) {
            assentou = true;
            terra.assenta();
        }
        volLiga = false;
        if (q > 0 && q < 2.05f) {
            volume(40, 0, 11.5f, ZA, 17, -2.6f);
            // how far it turned so far
            float gira = 19 / 1.5f * (1 - exp(-q * 1.5f)) + 2.5f * q;
            v.set("uGa", H * eo(q / SOBE, 2.2f), gira, su((q - .55f) / 1.35f), q).set("uTe", noChao ? 1 : 0);
        }
        luz(palco.no(0, 1.5f, ZA - .3f), .3f, 4, .9f * exp(-q * 9));
        v.set("uVento", 1.6f * exp(-q * 1.6f));
    }

    @Override
    Vec3 centro() {
        return palco.mundo(0, 2, ZA);
    }

    @Override
    void camera(Lente c, float k) {
        float q = p() - T0, b = su(q / .14f) * (1 - lento((q - 1.7f) / 1.1f)) * k;
        c.d = 4 + 2.4f * b;
        c.lado = .95f + .7f * b;
        c.alto = .15f - .55f * b;
        c.fov = 70 + 10 * b;
    }
}
