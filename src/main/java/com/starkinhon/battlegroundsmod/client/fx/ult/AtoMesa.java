// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.world.phys.Vec3;

// C serious: Virada de Mesa. Earth pours off the slab while it goes up (the slab itself is OpmBlocks'); when it lands, the air
// caught under it gets out by the four sides and becomes a wall of dust. The sky closes before and opens on the blow.
final class AtoMesa extends AtoSerio {
    private static final float MG = INICIO + 1, MF = INICIO + 1.5f, MC = INICIO + 3.3f, HZ = 68, XM = 36, Z0 = 2;

    private final Cacos terra;
    private boolean caiu;
    private final Vec3 meio;

    AtoMesa(int id, Vec3 pes, Vec3 dir, double agora) {
        super("sa_mesa", "opm.mesa", id, pes, agora, INICIO, 1);
        bloom = .14f;
        v.set("uCorL", 1, .96f, .88f);
        palco = new Palco(this, pes, dir.x, dir.z);
        aponta(pes, dir);
        meio = palco.mundo(0, 0, 60);
        poe("uImp", la(0, 0, 100));
        terra = peca(new Cacos(this, palco, 16));
        Sorte r = new Sorte(5);
        for (int i = 0; i < Cacos.quantos(90); i++) {
            float x = (r.f() - .5f) * 2.4f, z = Z0 + (r.f() - .3f) * 1.4f;
            terra.mais(x, 0, z, v3(x * 2 + (r.f() - .5f) * 3, 3 + 6 * r.f(), -1 - 3 * r.f()), (r.f() < .6f ? MG : MF) + .04f * r.f(), 1.3f, .05f + .16f * r.f() * r.f());
        }
    }

    private void estilhaca() {
        caiu = true;
        Sorte r = new Sorte(6);
        for (int i = 0; i < Cacos.quantos(240); i++) {
            boolean s = r.f() < .5f;
            float x = s ? (r.f() < .5f ? -1 : 1) * (XM + 1) : -XM + 72 * r.f(), z = s ? HZ + 66 * r.f() : r.f() < .5f ? HZ : 2 * HZ - 2, f = 10 + 26 * r.f();
            terra.mais(x, .5f, z, v3((s ? Math.signum(x) * f : 0) + (r.f() - .5f) * 8, 8 + 20 * r.f(), (s ? 0 : z > 100 ? f : -f) + (r.f() - .5f) * 8), MC + .06f * r.f(), 3 + r.f(),
                    .3f + 1.1f * r.f() * r.f());
        }
        if (FxConfig.effectQuality() > 1) {
            onda(la(0, 0, 100), 48, 84);
        }
    }

    @Override
    float fim() {
        return MC + 4.6f + ANTES;
    }

    @Override
    void cena() {
        float p = p(), b = cortado() ? -1 : p - MF, c = cortado() ? -1 : p - MC;
        if (c > 0 && !caiu) {
            estilhaca();
        }
        if (b > 0 && c < 4.4f) {
            if (c > 0) {
                volume(42, 0, 8, 101, 118, -14);
            } else {
                volume(40, 0, 26, 48, 76, -14);
            }
            v.set("uMe", (float) com.starkinhon.battlegroundsmod.power.powers.opm.OpmShape.slabAngle(p - INICIO), b, Math.max(0, c), 0);
        }
        float f = su((pc() - INICIO) / 1.1f) * volta(), ab = c > 0 ? 1 - su((c - 1.6f) / 2.6f) : 1;
        ceu(f * (c > 3.9f ? 1 - su((c - 3.9f) / .6f) : 1), c > 0 ? 20 + 420 * eo(c / 2.2f, 2) + 60 * c : 0, 0, 0, 100);
        v.set("uDark", .8f * f * ab).set("uVento", c > 0 ? 2.2f * exp(-c * 1.1f) : b > 0 ? 1.2f : 0);
        luz(la(0, 14, 101), 8, 40, c > 0 ? .8f * exp(-c * 3) : 0);
        onda(c > 0 ? 30 + 70 * c : 0, c > 0 ? 1.6f * exp(-c * 2.4f) * su(c / .06f) : 0, 6);
    }

    @Override
    Vec3 centro() {
        return meio;
    }

    @Override
    void camera(Lente l, float k) {
        float p = p(), a = lento((p - INICIO) / .9f) * (1 - lento((p - MF + .1f) / .5f)) * k, b = lento((p - MF + .15f) / .9f) * (1 - lento((p - MC - 2.4f) / 1.6f)) * k;
        l.d = 4 - 1.2f * a + 9 * b;
        l.lado = .95f + .4f * b;
        l.alto = .15f - .5f * a + 6.5f * b;
        l.fov = 70 - 6 * a + 14 * b;
    }
}
