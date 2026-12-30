// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Danku (B against something from afar), Bakudo 81 (golpes/danku.js): a plate of blue light with a body; what hits it opens in
// a dark flower of eight petals while its fire runs off the sides, and it breaks in shards of light.
final class AtoDanku extends AtoAizen {
    static final String SKILL = "aizen.danku";
    private static final float INI = .75f, HIT = INI + .22f, QB = INI + 1.35f, FIM = QB + 2.1f, Z = 2.3f, LX = 3.4f, LY = 4.4f, HX = -.25f, HY = -.55f;
    private static final Vector3f PT = new Vector3f(HX, LY / 2 + HY, Z);

    private final Peca placa, prato;
    private final Brasas brasa, casca;
    private boolean bateu, quebrou;

    static final Reiatsu.Pronta PLACA = new Reiatsu.Pronta(19, (r, leve) -> Reiatsu.cacos(r, LX, LY, 84, HX, HY, .035).malha());

    AtoDanku(int dono, Vec3 pe, Vec3 rosto, double agora) {
        super("danku", dono, pe.subtract(rosto.x * Z, 0, rosto.z * Z), agora, INI);
        rumo(rosto.x, rosto.z);
        casa.em(this.pe, rx, rz, 1);
        bloom = .20f;
        v.set("uCorL", .30f, .62f, 1).set("uTinge", 0).set("uCorL2", 1, .72f, .2f);
        Sorte r = PLACA.dado();
        placa = bota("aizen_placa", PLACA.malha(), 0, UltGl.VEU, 20, casa);
        placa.fica = true;
        placa.u.set("uPal", 6);
        prato = bota("aizen_prato", UltGl.ball(Reiatsu.leve() ? 14 : 22, false), 0, UltGl.SOLIDA, 6, casa);
        prato.u.set("uPal", 2);
        List<Brasa> l = new ArrayList<>(), m = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            float a = r.f() * 6.283f, c = Mth.cos(a), s = Mth.sin(a);
            l.add(new Brasa(new Vector3f(PT).add(c * .4f, s * .4f, .2f), new Vector3f(c * (4 + 11 * r.f()), s * (3 + 9 * r.f()), 1 + 4 * r.f()), HIT + .18f * r.f(), .35f + .9f * r.f(), .02f + .05f * r.f(), .8f));
        }
        brasa = new Brasas(this, casa, l, -1, 4, 0, 2);
        for (int i = 0; i < 150; i++) {
            float x = (r.f() - .5f) * LX, y = r.f() * LY;
            m.add(new Brasa(new Vector3f(x, y, Z), new Vector3f((x - HX) * (1 + 2 * r.f()), 1 + 2.5f * r.f(), -1 - 4 * r.f()), QB + .04f * r.f(), .5f + 1.1f * r.f(), .008f + .02f * r.f(), .3f));
        }
        casca = new Brasas(this, casa, m, -2.2f, 8, 1, 6);
    }

    void bate(double agora) {
        if (!bateu && !quebrou) {
            bateu = true;
            acerta(agora, HIT);
        }
    }

    void quebra(double agora) {
        if (!quebrou) {
            quebrou = true;
            acerta(agora, QB);
            Tinta.anel(mundo(casa.fora(0, 0, Z)), .5, 1.6, .3);
        }
    }

    @Override
    float fim() {
        return quebrou ? FIM : 1e6f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    void quadro(double agora) {
        if (!quebrou && t > INI + 3.5f) {
            quebra(agora);
            t = QB;
        }
        float q = bateu ? t - HIT : -1, b = quebrou ? t - QB : -1;
        placa.ve = t > INI && b < 2;
        placa.u.set("uSo", eo((t - INI) / .16f, 1.6f)).set("uHi", q > .1f ? .5f + 3.6f * pot(cl((q - .1f) / 1, 0, 1), 1.7f) : 0).set("uEst", q > 0 ? eo(q / .22f, 2.5f) * (1 + .06f * Mth.sin(q * 9)) : 0)
                .set("uQb", Math.max(0, b));
        prato.ve = q > 0 && q < 1.15f;
        prato.u.set("uO", PT.x, PT.y, Z + .1f, .5f + 2.7f * eo(q / .35f, 2.2f)).set("uQ", Math.max(0, q), su((q - .12f) / 1.05f));
        brasa.em(t);
        brasa.m.ve &= bateu;
        casca.em(t);
        casca.m.ve &= quebrou;
        luz(casa, new Vector3f(0, 2, Z - .4f), 1, 5.5f, b > 0 ? exp(-b * 4) : .95f * su((t - INI) / .15f));
        luz2(casa, new Vector3f(0, 2, 3.4f), 6, q > 0 ? 2 * exp(-q * 3.2f) : 0);
        if (q > 0) {
            queima(casa.fora(0, 0, Z + 2.1f), Math.min(1.7f, 8 * q), 1, 1.2f * su(q / .5f));
        }
        if (q > 0 && q < .3f) {
            Tinta.dobra(mundo(casa.fora(PT)), 4, .4f * (1 - q / .3f), 2, eo(q / .3f, 2) * .9f);
        }
    }

    private static float pot(float a, float b) {
        return (float) Math.pow(a, b);
    }

    @Override
    void camera(Lente l, float k) {
        float f = lento((t - INI) / .4f) * (quebrou ? 1 - lento((t - QB - .5f) / .8f) : 1), q = bateu ? t - HIT : -1;
        l.d = 4 + .9f * k * f;
        l.lado = .95f + .9f * k * f;
        l.fov = 70 - 5 * k * su(q / .05f) * (1 - su((q - .2f) / .4f));
    }
}
