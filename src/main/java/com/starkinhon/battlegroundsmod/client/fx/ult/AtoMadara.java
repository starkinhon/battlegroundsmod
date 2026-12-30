// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// What Madara's attacks share (forja/madara-remake): the one scene they are all drawn in (cena_madara), his fire's colours, the
// light that tints what it touches instead of turning it white, and the ground it leaves burned. The sky stays as it is.
abstract class AtoMadara extends UltAto {
    Torra torra;
    private double antes = -1;
    // seconds since the last frame drawn (tempo may run more than once a frame: the camera asks for it too)
    float dt;

    AtoMadara(String nome, int dono, Vec3 onde, double agora) {
        super(nome, dono, onde, agora);
        cena = "madara";
        acerta(agora, 0);
        rumoDe(entidade());
        pe = rel(onde);
        v.set("uPele", 1).set("uTinge", 1).set("uCorL", 1, .47f, .10f).set("uAmb", .60f, .19f, .11f).set("uFogE", .62f, .09f, .02f).set("uDes", .15f).set("uQ1", .8f, .1f, .02f)
                .set("uQ2", 1.1f, .6f, .08f).set("uOndaC", 1.1f, .42f, .06f);
    }

    @Override
    void passa(double agora) {
        dt = antes < 0 ? 0 : (float) Math.max(0, Math.min(.1, agora - antes));
        antes = agora;
    }

    @Override
    float peso() {
        return su(t / .3f) * (cortado() ? 1 - su((th - 1.1f) / .5f) : 1 - su((t - fim() + .6f) / .6f));
    }

    @Override
    boolean bolaCerta() {
        return true;
    }

    boolean primeiraPessoa() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getCameraEntity() != null && mc.getCameraEntity().getId() == dono && mc.options.getCameraType().isFirstPerson();
    }

    static Vector3f solto(UltGl.Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return new Vector3f((float) (Math.cos(a) * q), (float) y, (float) (Math.sin(a) * q));
    }

    Vec3 mundo(Vector3f p) {
        return ancora.add(p.x, p.y, p.z);
    }

    @Override
    void livra() {
        if (torra != null) {
            torra.livra();
        }
    }
}
