// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.jw.JwDominio;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// Sung Jinwoo's Domínio do Monarca (forja/ults-camera/site/golpes/jinwoo.js): his shadow climbs the sky too, and up there the
// army goes on, as tall as mountains, as far as the eye goes. The ground and the soldiers in the circle are jw/JwDominio's. It
// stays for as long as the circle does; the camera is only led while it opens.
final class AtoDominio extends UltAto {
    private static final float ESP = INI + 1.35f, LEVA = 2.7f, OLHOS = INI + 5, PE = INI + 5.75f, FECHA = 2.5f;

    private float dura = 55, raio;
    private boolean tropa;
    private float exercito;
    private double antes;

    AtoDominio(int dono, Vec3 onde, double agora) {
        super("dominio", dono, onde, agora);
        bloom = .34f;
        pe = rel(onde);
        rumoDe(entidade());
        poe("uImp", pe);
        v.set("uAmb", .24f, .34f, .62f).set("uDes", .45f).set("uCorL", .16f, .55f, 1).set("uOndaC", .2f, .65f, 1.2f).set("uFog", 90, 170).set("uR", 40)
                .set("uBola", pe.x, pe.y + 2.6f, pe.z).set("uBr", 1).set("uAlc", 16);
    }

    @Override
    float fim() {
        return INI + dura;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("jinwoo.dominio");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("jinwoo.dominio");
    }

    // Who is far from the circle gets the day back once it is open, and any other ult near takes the sky over.
    @Override
    float vale() {
        return t > INI + 9.6f ? .35f : 1;
    }

    private float perto() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float d = (float) Math.hypot(cam.x - ancora.x, cam.z - ancora.z);
        return mx(1, 1 - su((d - 46) / 55), su((t - INI - 9.6f) / 3));
    }

    @Override
    void quadro(double agora) {
        JwDominio.Estado e = JwDominio.estado(dono);
        if (e == null) {
            corta(agora);
        } else {
            if (Math.abs(e.t() - t + INI) > .15f) {
                acerta(agora, INI + e.t());
                tempo(agora);
            }
            dura = e.ate();
            tropa = e.tropa();
            raio = e.raio();
        }
        float dt = antes == 0 ? 0 : cl((float) (agora - antes), 0, .1f);
        antes = agora;
        exercito = cl(exercito + (tropa ? dt : -dt) / 1.5f, 0, 1);
        if (tropa && t < INI + 3.3f) {
            exercito = 1;
        }
        float T = t - INI, fe = su((T - dura + FECHA + .5f) / FECHA) * 1, p = perto();
        fe = Math.max(fe, 1 - cc);
        v.set("uDark", .94f * su((t - ESP + .2f) / 1.5f) * (1 - .55f * fe) * p).set("uSobe", cl((t - ESP - .15f) / 2.7f, 0, 1) * (1 - fe))
                .set("uErgue", (.42f * su((T - 3.3f) / 1.6f) + .58f * su((t - PE) / 2.4f)) * su(exercito)).set("uAcende", tropa ? cl((t - OLHOS) / .95f, 0, 1) : 0);
        v.set("uLuz", (T < .9f ? 0 : .35f * su((T - .9f) / .3f) + (t > ESP ? 1.1f * exp(-(t - ESP) * 2.2f) : 0) + (t > OLHOS && tropa ? .9f * exp(-(t - OLHOS) * 2) : 0)) * (1 - fe) * p);
        boolean olha = tropa && t > OLHOS;
        v.set("uOnda", olha ? (t - OLHOS) * 62 : -1).set("uOndaF", olha ? .3f * (1 - su((t - OLHOS) / .8f)) : 0);
        volLiga = !cortado() && t > ESP - .5f && t < ESP + LEVA + 1;
        if (volLiga) {
            v.set("uRg", raio - 1).set("uPo", su((t - ESP + .5f) / .8f) * (1 - su((t - ESP - LEVA + .5f) / 1.4f))).set("uTd", T)
                    .set("uVS", pe.x, pe.y + 3, pe.z, raio + 8).set("uPiso", pe.y - 12);
            passos = 64;
        }
        float d = mx(1, .5f, noite);
        v.set("uFogE", .035f * d, .11f * d, .27f * d);
    }

    @Override
    void pesa(float w) {
        v.set("uSobe", v.get("uSobe") * w * perto());
    }

    @Override
    void camera(Lente l, float n) {
        float a = n * lento((t - INI - .1f) / 1.1f) * (1 - lento((t - ESP) / .9f)), b = n * lento((t - ESP) / 2.2f) * (1 - lento((t - OLHOS + 1.05f) / 1.2f)),
                c = n * lento((t - OLHOS + 1.05f) / 1.2f) * (1 - lento((t - PE - 1.2f) / 1.5f));
        l.d = 4 - .9f * a + 9.5f * b + 2.4f * c;
        l.lado = .95f + .2f * a - .4f * b + .7f * c;
        l.alto = .15f - .3f * a + 5.6f * b - .35f * c;
        l.sobe = -5 * a - 15 * b + 13 * c;
        l.orb = .3f;
        l.fov = 70 - 5 * a + 10 * b + 9 * c;
    }
}
