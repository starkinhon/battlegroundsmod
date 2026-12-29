// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

// Pain's Shinra Tensei: a Vila (forja/ults-camera/site/golpes/pain.js): the clouds close in as he rises and freeze when the world
// stops; let go, the shell pushes the whole layer of cloud outwards and a wall of dust runs over the ground with it. The shell,
// the ring and the grey are PnFx's, as they were.
final class AtoVila extends UltAto {
    private static final float RM = 92, RC = 84;

    private float para = -1, solta = -1, casca = 2.7f, raioMax = RM;
    private Vector3f o = new Vector3f(0, 40.6f, 0);

    AtoVila(int dono, Vec3 onde, double agora) {
        super("vila", dono, onde, agora);
        bloom = .3f;
        v.set("uAmb", .62f, .64f, .78f).set("uFogE", .5f, .53f, .63f).set("uDes", .35f).set("uCorL", .84f, .78f, 1).set("uR", RC).set("uOndaC", .8f, .72f, 1)
                .set("uEsc", 1).set("uFog", 140, 205);
    }

    // The ring on the ground (PnNet.RING): the world stops.
    void para(double agora) {
        if (para < 0 && !cortado()) {
            tempo(agora);
            para = t;
        }
    }

    // The shell (PnNet.SHELL).
    void solta(Vec3 centro, float raio, float ticks, double agora) {
        if (solta >= 0 || cortado()) {
            return;
        }
        centro = UltCena.piso(this, centro);
        muda(UltCena.embaixo(centro));
        tempo(agora);
        solta = t;
        para = para < 0 ? t : para;
        raioMax = raio;
        casca = ticks / 20;
        o = rel(centro);
    }

    boolean espera() {
        return solta < 0 && !cortado();
    }

    private float q() {
        return solta < 0 ? -1 : t - solta;
    }

    private float raio() {
        return .4f + raioMax * eo(q() / casca, 2.2f);
    }

    @Override
    float fim() {
        return solta < 0 ? t + 10 : solta + 8.2f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("pain.vila");
    }

    @Override
    boolean cobre(String skill) {
        return !cortado() && skill.equals("pain.vila");
    }

    @Override
    void poseCortou(double agora) {
        if (solta < 0) {
            corta(agora);
        }
    }

    @Override
    boolean relogioProprio() {
        return true;
    }

    @Override
    Vec3 centro() {
        return solta < 0 ? ancora : ancora.add(0, 20, 0);
    }

    @Override
    void quadro(double agora) {
        if (solta < 0 && t > (para < 0 ? INI + 2.6f : para + 1.3f)) {
            corta(agora);
        }
        float q = q(), r = raio(), chao = q > 0 && r > o.y ? Math.min(RC, (float) Math.sqrt(r * r - o.y * o.y)) : 0;
        boolean sol = q > 0;
        // clouds and wind hold still with the world, and come back all at once
        float tp = para < 0 ? t : solta < 0 ? para + (1 - exp(-(t - para) * 5)) * .2f : t - (solta - para) + .2f;
        v.set("uT", tp).set("uTc", tp);
        v.set("uDark", .78f * su((tc - INI) / 1.5f) * cc * (sol ? 1 - su((q - 3.2f) / 2.6f) : 1));
        v.set("uImp", o.x, o.y, o.z).set("uBola", o.x, o.y, o.z).set("uBr", sol ? Math.min(r, 14) : 1).set("uAlc", 46)
                .set("uLuz", sol ? 1.25f * exp(-q * 1.15f) + .3f * exp(-q * .5f) : 0);
        boolean enc = para >= 0 && !sol && !cortado();
        v.set("uOnda", enc ? mx(70, 6, eo((t - para) / .9f, 2)) : sol ? chao : -1)
                .set("uOndaF", enc ? su((t - para) / .3f) * .9f : sol && chao > 0 ? .8f * (1 - su(q - 2)) : 0);
        v.set("uFuro", sol ? r * 1.126f + 60 * eo((q - 1.4f) / 5, 2) : 0).set("uClar", sol ? exp(-q * .55f) : 0);
        // seconds since the shell came down to the ground
        float tb = q - casca * (1 - (float) Math.pow(1 - cl((o.y - .4f) / raioMax, 0, 1), 1 / 2.2f));
        volLiga = sol && tb > 0 && tb < 6;
        ganhoVol = v.get("uCeuN") == 0 ? 1 : mx(1, .4f, noite);
        if (volLiga) {
            float rg = chao + 14 * eo((q - casca) / 4, 2);
            v.set("uRg", rg).set("uPo", su(tb / .25f) * (1 - su((tb - 1.9f) / 3.6f))).set("uTd", tb).set("uVS", 0, 4, 0, rg + 20).set("uPiso", -26);
            passos = 90;
        }
        float d = mx(1, .34f, noite);
        v.set("uFogE", .5f * d, .53f * d, .63f * d);
    }

    @Override
    void camera(Lente c, float n) {
        float q = q(), sobe = n * lento((t - INI - .1f) / 1.6f), pa = para < 0 ? 0 : n * lento((t - para) / .9f) * (1 - su(q / .12f));
        float k = n * eo(q / 2.6f, 2.4f), volta = solta < 0 ? 0 : n * lento((q - 3) / 2.4f), w = 1 - volta, tr = tranco(q, 3);
        float vel = n * exp(-(float) Math.pow((t - INI - .35f) / .35f, 2));
        c.d = 4 + (1.6f * sobe - 1.2f * pa + 5.6f * k) * w + 1.6f * n * tr;
        c.lado = .95f + (.5f * sobe - .2f * pa + 1.5f * k) * w;
        c.alto = .15f + (.5f * sobe + 2.6f * k) * w;
        c.fov = 70 + (5 * sobe - 7 * pa + 14 * k) * w + 8 * vel + 8 * n * tr;
    }
}
