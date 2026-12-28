// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// Saitama's Soco Sério (forja/ults-camera/site/golpes/saitama.js): the sky closes in silence while he winds up, and the punch
// splits the clouds in two to the horizon. The tube of air, its rings of steam and the two walls of dust of the trench too.
final class AtoSoco extends UltAto {
    private static final float ARMA = INI + 1, SOCO = INI + 2.1f, VAI = SOCO + .24f, TF = 1.4f;
    // each ring of steam: how far it is, how long it lasts, how wide it opens
    private static final float[][] ANEIS = {{7, .55f, .9f}, {19, .5f, 1.35f}, {36, .62f, 1}, {61, .8f, 1.5f}, {96, 1, 1.15f}, {142, 1.15f, 1.45f}};
    // each tube of air: how wide, its own noise
    private static final float[][] TUBOS = {{1.32f, 3.1f}, {1, 0}, {.5f, 1.7f}};

    private Mesh tubo, anel;
    private boolean bateu;

    AtoSoco(int dono, Vec3 onde, Vec3 frente, double agora) {
        super("soco", dono, onde, agora);
        bloom = .2f;
        v.set("uAmb", .6f, .64f, .72f).set("uDes", .35f).set("uCorL", .95f, .97f, 1).set("uQ1", .2f, .17f, .14f).set("uQ2", .62f, .56f, .48f).set("uFog", 150, 235)
                .set("uR", 21);
        mira(onde, frente);
    }

    private void mira(Vec3 onde, Vec3 frente) {
        pe = rel(onde);
        rumo(frente.x, frente.z);
        poe("uPe", pe);
        v.set("uImp", pe.x, pe.y + 1.4f, pe.z).set("uEixo", rx, 0, rz);
    }

    // The fist lands: from here on it goes this way.
    void soca(Vec3 onde, Vec3 frente, double agora) {
        mira(onde, frente);
        bateu = true;
        acerta(agora, SOCO);
        tempo(agora);
    }

    @Override
    float fim() {
        return VAI + 8.4f;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("opm.soco_serio");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("opm.soco_serio");
    }

    @Override
    Vec3 centro() {
        return ancora.add(rx * 40, 0, rz * 40);
    }

    private static float ate(float t) {
        return 200 * (1 - (float) Math.pow(1 - cl((t - VAI) / TF, 0, 1), 2.5));
    }

    private static float chega(float z) {
        return VAI + TF * (1 - (float) Math.pow(1 - Math.min(z / 200, 1), .4));
    }

    @Override
    void quadro(double agora) {
        if (!bateu && t > SOCO + .5f) {
            corta(agora);
            tempo(agora);
        }
        float q = t - VAI, volta = cortado() ? 1 - su(th / 1.2f) : 1;
        boolean vai = bateu && !cortado() && q > 0;
        v.set("uFecha", su((tc - INI) / 1.9f)).set("uDark", su((tc - INI) / 1.6f) * volta * (vai ? 1 - su((q - .5f) / 4.6f) : 1));
        if (vai) {
            float k = cl(q / .9f, 0, 1);
            v.set("uCorte", 3 + 40 * eo(q / .8f, 2.4f) + 20 * q + 13 * q * q, 60 + 12000 * k * k, su(q / .5f) * (1 - su((q - 3.4f) / 2.6f)), 1 - su((q - 3) / 3));
        } else {
            v.set("uCorte", 0, 0, 0, 0);
        }
        float F = Math.min(ate(t), 150);
        poe("uBola", la(0, 1.4f + .05f * F, F));
        v.set("uBr", 2).set("uAlc", 40).set("uLuz", vai ? .75f * exp(-q * 1.5f) : 0);
        volLiga = vai && q < 7.6f;
        ganhoVol = mx(1, .5f, noite);
        if (volLiga) {
            v.set("uTp", q).set("uPiso", pe.y - 14);
            var m = la(0, 6, 100);
            v.set("uVS", m.x, m.y, m.z, 112);
            passos = 100;
        }
        float d = mx(1, .28f, noite);
        v.set("uFogE", .58f * d, .62f * d, .67f * d);
    }

    @Override
    void pesa(float w) {
        float[] c = v.all("uCorte");
        v.set("uCorte", c[0], c[1], c[2] * w, c[3] * w);
    }

    @Override
    void malhas() {
        float q = t - VAI;
        if (!bateu || cortado() || q <= 0) {
            return;
        }
        Matrix4f m = new Matrix4f().translation(pe).rotateY((float) Math.atan2(rx, rz));
        // the light of day on it: at night the air is only a little brighter than the sky
        float claro = mx(1, .45f, noite);
        if (q < 2.9f) {
            if (tubo == null) {
                tubo = UltGl.tube(56, 70);
            }
            for (int i = 0; i < 3; i++) {
                desenha("soco_tubo", tubo, 0, UltGl.ALFA, new Vals().mat("modelMatrix", m).set("uF", Math.max(1, ate(t))).set("uS", TUBOS[i][0]).set("uSe", TUBOS[i][1])
                        .set("uTp", q).set("uA", (i == 0 ? .55f : 1) * claro * (1 - su((q - 2.1f) / .7f))));
            }
        }
        for (int i = 0; i < ANEIS.length; i++) {
            float k = (t - chega(ANEIS[i][0])) / ANEIS[i][1] / 1.5f;
            if (k > 0 && k < 1) {
                if (anel == null) {
                    anel = UltGl.tube(96, 14);
                }
                desenha("soco_anel", anel, 0, UltGl.ALFA, new Vals().mat("modelMatrix", m).set("uZ", ANEIS[i][0]).set("uK", k).set("uR0", ANEIS[i][2]).set("uSe", i * .371f));
            }
        }
    }

    @Override
    void livra() {
        for (Mesh m : new Mesh[] {tubo, anel}) {
            if (m != null) {
                m.free();
            }
        }
        tubo = anel = null;
    }

    @Override
    void camera(Lente l, float n) {
        float arma = n * lento((t - INI - .3f) / 1.6f) * (1 - su((t - VAI) / .12f)), para = n * su((t - SOCO) / .06f) * (1 - su((t - VAI) / .08f)), tr = n * tranco(t - VAI, 2),
                k = n * eo((t - VAI) / 1.9f, 2.6f) * (1 - lento((t - VAI - 5) / 2.2f));
        l.d = 4 - 1.3f * arma - .25f * para + 5.6f * k;
        l.lado = .95f - .1f * arma + 1.1f * k;
        l.alto = .15f - .75f * arma + 4.6f * k;
        l.sobe = 3.5f * arma + 7 * k;
        l.orb = .1f;
        l.fov = 70 - 8 * arma - 5 * para + 10 * k + 15 * tr;
    }
}
