// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AizenKit;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// Aizen's Hadō 99, Goryūtenmetsu (forja/ults-camera/site/golpes/aizen.js): the sky turns into a japanese scroll, its clouds
// edged in gold, golden scales run over the ground where the five dragons will land, and the column they leave opens a hole in
// the middle of that sky for the day to come back through. The dragons themselves are AizenKit's.
final class AtoHado extends UltAto {
    private static final float CANTO = INI + 2, BATEU = CANTO + 2.4f;

    private final float r, s;
    private final Vector3f c;
    private Mesh coluna;
    private Lascas pedras;
    private int cavou = -1;

    AtoHado(int dono, Vec3 pes, Vec3 alvo, float raio, double agora) {
        super("hado", dono, alvo, agora);
        r = Math.max(8, raio);
        s = r / 32;
        c = rel(alvo);
        bloom = .26f;
        pe = rel(pes);
        rumoDe(entidade());
        rumo(alvo.x - pes.x, alvo.z - pes.z);
        v.set("uAmb", .66f, .42f, .56f).set("uDes", .25f).set("uOndaC", 1, .55f, 1).set("uQ1", .36f, .06f, .6f).set("uQ2", 1, .6f, .95f)
                .set("uFog", 130, 215).set("uR", r).set("uQs", 1 / s).set("uCorL", .9f, .4f, 1).set("uCorL2", 1, .66f, .28f);
        poe("uImp", c);
    }

    @Override
    float fim() {
        return BATEU + 7.6f;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("aizen.hado99");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("aizen.hado99");
    }

    @Override
    void quadro(double agora) {
        AizenKit.Voo voo = AizenKit.voo(dono);
        if (voo != null && !cortado()) {
            float deles = voo.bateu() >= 0 ? BATEU + voo.bateu() : Math.min(BATEU, INI + voo.t());
            if (voo.caiu()) {
                corta(agora);
            } else if (Math.abs(deles - t) > .06f && t < BATEU + 1) {
                acerta(agora, deles);
            }
            tempo(agora);
        }
        boolean bum = !cortado() && t > BATEU;
        float q = t - BATEU, viva = 1 - (cortado() ? su(th / .7f) : 0);
        v.set("uDark", su((tc - INI) / 1.2f) * viva * (bum ? 1 - su((q - 2.2f) / 3) : 1));
        v.set("uNuv", su((tc - INI) / 2.2f), t, bum ? .75f * eo(q / 1.1f, 2.4f) : .16f * su((t - CANTO - .5f) / 1.2f) * viva, viva)
                .set("uAbre", bum ? -.2f + 3.6f * (float) Math.pow(cl((q - 1.1f) / 4.2f, 0, 1), 1.4) : -1);
        v.set("uEscama", 50 * s * eo((tc - INI - .2f) / 1.8f, 2.2f), t < INI ? 0 : viva * (bum ? 1 - su(q / .35f) : 1));
        if (bum) {
            v.set("uBola", c.x, c.y + 14 * s, c.z).set("uBr", 6 * s).set("uAlc", 62 * s).set("uLuz", 1.15f * exp(-q * 1.1f));
        } else {
            Vector3f m = voo == null || voo.meio() == null ? new Vector3f(c).add(0, 1.5f, 0) : rel(voo.meio());
            v.set("uBola", m.x, Math.max(c.y + 1.5f, m.y), m.z).set("uBr", 3 * s).set("uAlc", 34 * mx(.5f, 1, s)).set("uLuz", viva * .75f * su((t - CANTO) / .7f));
        }
        v.set("uBola2", c.x, c.y + 1.2f, c.z).set("uAlc2", 24 * mx(.5f, 1, s)).set("uLuz2", viva * .55f * su((tc - INI - .3f) / 1.2f) * (bum ? 1 - su(q / .3f) : 1));
        v.set("uOnda", bum ? (20 + 80 * eo(q / 1.6f, 2)) * mx(.4f, 1, s) : -1).set("uOndaF", bum ? .5f * (1 - su(q / 1.6f)) : 0);
        if (bum && q > 1.3f && cavou < 0) {
            cavou = solido(new Vector3f(c).sub(0, 2.5f, 0)) ? 0 : 1;
        }
        v.set("uBrasa", bum && cavou != 0 ? exp(-q * .6f) * (1 - su((q - 4.5f) / 2)) : 0);
        volLiga = bum && q < 7;
        ganhoVol = mx(1, .6f, noite);
        if (volLiga) {
            v.set("uRg", 10 + 21 * eo(q / 1.3f, 2.2f)).set("uTd", q).set("uPo", .95f * (1 - su(q / .25f)) + 1.7f * su((q - 1.7f) / 3.6f))
                    .set("uVS", c.x, c.y + 26 * s, c.z, 74 * s).set("uPiso", c.y - 18);
            passos = 90;
        }
        float d = mx(1, .3f, noite);
        v.set("uFogE", .86f * d, .46f * d, .46f * d);
    }

    // While he recites the stones round there leave the ground.
    @Override
    boolean blocos(Vec3 cam) {
        if (t < INI || t > BATEU + .1f && !cortado() || cortado() && th > 1.2f) {
            return false;
        }
        if (pedras == null) {
            pedras = new Lascas(8, ancora.add(c.x, c.y, c.z), (int) (90 + 170 * s), Math.max(14, 42 * s), INI + .5f);
        }
        pedras.desenha(cam, t, tc, th);
        return true;
    }

    @Override
    void malhas() {
        float q = t - BATEU;
        if (cortado() || q <= 0 || q >= 1.8f) {
            return;
        }
        if (coluna == null) {
            coluna = UltGl.tube(64, 40);
        }
        desenha("hado_coluna", coluna, 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(c)).set("uH", 164 * mx(.5f, 1, s) * eo(q / .4f, 3))
                .set("uW", 12 * s * (.5f + .5f * eo(q / .5f, 3)) * (1 - su((q - 1) / .8f))).set("uA", 1 - su((q - 1.3f) / .5f)).set("uTc", q));
    }

    @Override
    void livra() {
        if (coluna != null) {
            coluna.free();
            coluna = null;
        }
    }

    @Override
    void camera(Lente l, float n) {
        float canto = n * lento((t - INI) / 1.4f) * (1 - lento((t - CANTO + .1f) / .9f)), voo = n * lento((t - CANTO + .1f) / 1.1f) * (1 - lento((t - BATEU + .62f) / .62f)),
                k = n * eo((t - BATEU) / 1.6f, 2.2f) * (1 - lento((t - BATEU - 4.4f) / 2)), tr = n * tranco(t - BATEU, 3);
        l.d = 4 - .7f * canto + 3.4f * voo + 5.4f * k;
        l.lado = .95f + .1f * canto + .4f * voo + .5f * k;
        l.alto = .15f - .35f * canto + .1f * voo + 2.6f * k;
        l.sobe = 15 * voo + 9 * k;
        l.orb = .4f;
        l.fov = 70 - 5 * canto + 10 * voo + 9 * k + 7 * tr;
    }
}
