// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Placas;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Vulto;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// B: Lança Invertida do Céu. Caught in an expansion, he touches it with the spear and the whole shell turns to glass and breaks,
// no two shards alike. The thrust is a single hole: the steel is gone in a line and the air opens round it through the buildings.
final class AtoLancaInvertida extends AtoToji {
    private static final float INICIO = 1.1f, TE = INICIO + .3f, VEL = 300;
    private final Placas placas;
    // the target, and the middle of the shell when there was one
    private final Vector3f onde = new Vector3f(), alvo = new Vector3f();
    private Vector3f casca;
    private final Vals vidro = new Vals();
    private boolean furou;

    AtoLancaInvertida(int id, Vec3 pos, Vec3 dir, float perto, double agora) {
        super(3, id, pos, dir, agora, INICIO, 61);
        teto = TE;
        alvo.set(pe).add(rx * (perto + 3.2f), 0, rz * (perto + 3.2f));
        placas = new Placas(this, v3(pe.x + rx * perto, pe.y, pe.z + rz * perto), 3, 16, .3f, 1.1f);
        vultos.add(new Vulto(new Vector3f(pe), yaw(rx, rz), v3(rx * 3, 0, rz * 3), INICIO + .04f, .6f, "sub.estocada", 0, 1));
        rasgos.add(new Rasgo(INICIO + .03f, TE + .08f, .22f, .5f, 2.4f, (tt, p, d) -> {
            corpo.em(tt, p);
            p.y += 2.1f;
            d.set(0, -1, 0);
            return 2.2f;
        }));
        float ex = -rz, ez = rx;
        for (int s = 1; s >= -1; s -= 2) {
            int l = s;
            rasgos.add(new Rasgo(INICIO + .03f, TE + .08f, .2f, .45f, 5 + s, (tt, p, d) -> {
                corpo.em(tt, p);
                p.add(ex * l * .5f, .9f, ez * l * .5f);
                d.set(ex * l, -.35f, ez * l).normalize();
                return 2;
            }).pele(.8f, .05f, 1));
        }
        vento.baque(pe, 5.5f, 3.4f, INICIO + .02f);
    }

    @Override
    float fim() {
        return TE + 3.8f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, double agora) {
        if (fase == 2) {
            casca = rel(pos);
            vidro.set("uMeio", casca.x, casca.y, casca.z).set("uRo", rx, rz).set("uPiso", casca.y);
        } else if (fase == 1) {
            marco(agora, TE, 1.0e9f);
            onde.set(rel(pos));
            rumo(dir.x, dir.z);
            alvo.set(onde).add(rx * 2, 0, rz * 2);
            fura();
        }
    }

    // a along the thrust, that high over the street, o out of its middle along d
    private Vector3f eixo(float a, float y, Vector3f d, float o) {
        return v3(onde.x + rx * a, onde.y + y, onde.z + rz * a).fma(o, d);
    }

    private void fura() {
        furou = true;
        float ex = -rz, ez = rx;
        for (int k = 0; k < 8; k++) {
            float g = k / 8f * VOLTA + .2f;
            int n = k;
            Vector3f d = v3(ex * cos(g), sin(g) * .85f + .15f, ez * cos(g));
            rasgos.add(new Rasgo(TE - .01f, TE + 140 / VEL, .40f, .7f, 11 + k * 2.3f, (tt, p, q) -> {
                float a = Math.max(0, (tt - TE) * VEL);
                p.set(onde.x + rx * a, onde.y + 1.6f + Math.min(a, 30) * .06f, onde.z + rz * a).fma(.3f + a * .008f, d);
                q.set(d);
                return 1 + 6.5f * (1 - exp(-a / 16)) * (.8f + .3f * sin(a * .09f + n));
            }).aco(k % 3 != 0 ? 0 : .9f, .10f).pele(.95f, .06f, .5f));
        }
        for (int i = 0; i < quantos(170); i++) {
            float a = 1 + 128 * r.f(), g = VOLTA * r.f(), o = 1.2f + 5 * r.f(), L = 8 + 14 * r.f();
            Vector3f d = v3(ex * cos(g), Math.abs(sin(g)), ez * cos(g));
            sopros.mais(eixo(a, 1.5f, d, o), eixo(a + L * .5f, 1.5f, d, o + .5f), eixo(a + L, 1.5f, d, o + 2.5f), TE + a / VEL, .35f + .3f * r.f(), .8f, .18f + .34f * r.f(), 0, 0);
        }
        for (int i = 0; i < quantos(520); i++) {
            float a = 136 * r.f(), sd = r.f() < .5f ? -1 : 1, o = 6 * r.f(), w = 6 + 16 * r.f(), x = onde.x + rx * a + ex * sd * o, z = onde.z + rz * a + ez * sd * o, h = rua(x, z);
            caco(v3(x, h + .3f + 11 * r.f() * r.f(), z), h, v3(ex * sd * w + rx * 16 * r.f(), 4 + 13 * r.f(), ez * sd * w + rz * 16 * r.f()), TE + a / VEL + .02f * r.f(), 1.7f + r.f(),
                    .14f + .6f * r.f() * r.f());
        }
        estalo(new Vector3f(alvo).add(0, 1.5f, 0), TE, .24f, 4.5f, 46, v3(rx, 0, rz), .6f);
        vento.baque(v3(onde.x - rx * 1.2f, onde.y, onde.z - rz * 1.2f), 9, 5.5f, TE);
        vento.corte(onde, rx, rz, 136, VEL, 8, 12, TE);
        for (int i = 0; i < 9; i++) {
            float a = 8 + i * 15.5f;
            vento.baque(eixo(a, 0, new Vector3f(), 0), 9 + .9f * i, 9 + .5f * i, TE + a / VEL + .02f * i);
        }
        vala(onde, rx, rz, 138, 6, 14, quantos(620), TE, VEL, 18, 16, 15);
    }

    @Override
    void quadro(double agora) {
        float q = t - TE;
        poe("uBola", alvo);
        vento(furou ? 1.4f * exp(-Math.max(q, 0) * 2) : .8f);
        if (furou) {
            dobra(new Vector3f(alvo).add(0, 1.5f, 0), 8, .7f, q, .3f);
        }
    }

    @Override
    boolean pecas() {
        float q = t - TE;
        if (!furou || q <= 0 || q > 16 / 40f + 2) {
            return false;
        }
        placas.desenha(this, q, 40);
        return true;
    }

    @Override
    void frente() {
        if (casca != null && t < INICIO + 2.8f) {
            solidas = true;
            desenha("tj_vidro", TojiPecas.VIDRO.malha(), 0, UltGl.VEU, vidro.set("uQ", Math.max(0, t - INICIO)));
        }
        super.frente();
    }

    @Override
    void livra() {
        super.livra();
        placas.livra();
    }
}
