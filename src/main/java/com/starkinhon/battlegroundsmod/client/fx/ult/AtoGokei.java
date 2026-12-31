// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Esfera;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;

import net.minecraft.world.phys.Vec3;

// X, Gokei: the petals leave his palm and weave nine bands round the target, tighter while he holds; when his fist closes they all
// go to the middle and open in a cherry flower made of blades.
final class AtoGokei extends AtoByakuya {
    private final Esfera esfera = new Esfera();
    private final Vector3f c, mao = new Vector3f();
    // when he let go, how closed it was by then
    private float sol = -1, fechou;
    private boolean abriu, desfez;

    AtoGokei(int dono, Vec3 pos, double agora) {
        super(GOKEI, dono, pos, null, 21, .55f, 0, false, agora, ROSA);
        c = rel(pos);
        Vector3f p = pes();
        rumo(c.x - p.x, c.z - p.z);
        mao.set(palma());
    }

    // 1 let go (b above 0: it was broken)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float a, float b) {
        if (b > .5f) {
            corta(ancoraAgora);
        } else if (sol < 0) {
            sol = t;
            fechou = fecha();
        }
    }

    private double ancoraAgora;

    private float fecha() {
        return su(q() / 2.2f);
    }

    @Override
    boolean aceita() {
        return super.aceita() && sol < 0;
    }

    @Override
    void ouve(double agora) {
        super.ouve(agora);
        ancoraAgora = agora;
    }

    @Override
    float fim() {
        return sol > 0 ? sol + 2.7f : falou + 4;
    }

    @Override
    boolean quieto() {
        return abriu && t > sol + 1.2f;
    }

    @Override
    void quadro(double agora) {
        float w = sol < 0 ? -1 : t - sol, h = sol < 0 ? fecha() : fechou, e = w - .15f;
        if (q() < .5f) {
            mao.set(palma());
        }
        if (cortado() && !desfez && !abriu) {
            // broken: the bands come apart where they are
            desfez = true;
            float raio = mx(3.2f, 1.25f, h);
            for (int i = n((int) (900 * cl(q() / .5f, .1f, 1))); i > 0; i--) {
                double a = r.d() * 6.2832, y = r.d() * 2 - 1, x = Math.sqrt(1 - y * y);
                Vector3f d = v3(Math.cos(a) * x, y, Math.sin(a) * x), p = new Vector3f(d).mul(raio).add(c);
                soltas.um(t, p, new Vector3f(d).mul(1.4f).add(v3(-d.z * 3, .4, d.x * 3)), t + .04f * r.f(), 1 + r.f(), .07f + .06f * r.f(), 2.4f, .7f + .8f * r.f(), piso(p.x, p.z, c.y - 1));
            }
        }
        if (e >= 0 && !abriu) {
            abriu = true;
            Vector3f n = gira(-.12, .10, -1).normalize(), f = new Vector3f(c).add(0, .35f, 0);
            ByakuyaPecas.flor(soltas, r, t, f, n, n((int) (1500 + 800 * h)), t, 11.5f + 4 * h, .5f, .5f, 2.2f, .115f, 4, (x, z) -> piso(x, z, c.y - 1));
            for (int i = n(26); i > 0; i--) {
                double a = r.d() * 6.2832;
                riscos.um(t, perto(c, (r.d() - .5) * .5, (r.d() - .5) * 1.3, -.3), gira(Math.cos(a), Math.sin(a), (r.d() - .5) * .5), .5f + .8f * r.f(), .03f + .03f * r.f(), t + .02f * r.f(), .16f + .16f * r.f());
            }
            flores.add(new Flor(perto(c, 0, 0, -.6), 2.2f + .5f * h, t - .001f, .34f, 0, .31f));
            treme(c, .13f);
        }
        dobra(c, 5, .55f, e, .28f);
        luz(c, .3f, 6, q() < .3f ? 0 : e < 0 ? .32f * h + .5f * cl(w / .15f, 0, 1) : .7f * exp(-e * 6));
        v.set("uVento", e > 0 ? 1.4f * exp(-e * 3) : .2f);
    }

    private void esfera(boolean petalas) {
        float w = sol < 0 ? 0 : t - sol, h = sol < 0 ? fecha() : fechou;
        if (!abriu && !cortado() && q() > .06f) {
            esfera.desenha(this, t, c, mx(3.2f, 1.25f, h) * (1 + .02f * sin(t * 30) * h), h, cl(w / .15f, 0, 1), cl((q() - .06f) / .5f, 0, 1), mao, petalas);
        }
    }

    @Override
    void corpos() {
        esfera(true);
    }

    @Override
    void veus() {
        esfera(false);
    }
}
