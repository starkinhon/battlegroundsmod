// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Floresta Profunda (Z): palm on the ground, a wave of earth, and a forest of colossal trees behind it under a wine-red sky. The trees
// themselves are HsMata's (they stay); here are the sky, the dust, and what they throw: earth, bark and leaves.
final class AtoFloresta extends AtoHashirama {
    private static final float BATE = INICIO + .65f, VEL = 42, FIM = 9.2f;
    private final Sorte r = new Sorte(31);
    private final Lascas terra, casca;
    private final Folhas folhas;
    private boolean bateu;
    // the tree that burst nearest in front of him
    private Vector3f perto;
    private float quando = -1;

    AtoFloresta(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_FOREST, dono, onde, dir, agora, INICIO);
        bloom = .16f;
        v.set("uAmb", .70f, .56f, .54f).set("uFogE", .46f, .25f, .25f).set("uDes", .12f).set("uRim", .18f).set("uEsc", .25f).set("uFog", 150, 270).set("uCorL", .85f, 1, .55f);
        ceu(new float[] {.62f, .30f, .26f}, new float[] {.23f, .10f, .20f}, new float[] {.20f, .085f, .13f}, new float[] {.80f, .40f, .30f}, .7f);
        v.set("uMc", pe.x + rx * 20, pe.z + rz * 20);
        terra = peca(new Lascas(this, pal, 4, HashiramaPecas.TERRA, 22));
        casca = peca(new Lascas(this, pal, 9, HashiramaPecas.LENHA, 22));
        folhas = peca(new Folhas(this, pal, 5));
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        if (a % 10 == 1) {
            marco(agora, BATE);
            bateu = true;
            for (int i = 0; i < n(150); i++) {
                float an = r.f() * 6.28f, d = 6 + 34 * r.f();
                folhas.mais(cos(an) * d, 9 + 24 * r.f(), sin(an) * d + 12, (r.f() - .5f) * 2, -.4f, (r.f() - .5f) * 2, BATE + 2.2f + 3 * r.f(), 4.5f + 2 * r.f(), .14f + .12f * r.f(), 0, false);
            }
        }
    }

    // One of its trees comes out there in so many seconds.
    void arvore(Vec3 pos, float atraso, float alto) {
        Vector3f p = pal.local(pos);
        float t = this.t + atraso, g = 2.2f, y = p.y;
        if (p.z > 4 && (perto == null || Math.abs(p.x) + p.z * .3f < Math.abs(perto.x) + perto.z * .3f)) {
            perto = p;
            quando = t;
        }
        for (int i = 0; i < n(38); i++) {
            float a = r.f() * 6.28f, d = g * (1 + 1.4f * r.f());
            terra.mais(p.x + cos(a) * d, y + .3f, p.z + sin(a) * d, cos(a) * (3 + 9 * r.f()), 9 + 15 * r.f(), sin(a) * (3 + 9 * r.f()), t + .06f * r.f(), 2.6f + r.f(), .2f + 1.1f * r.f() * r.f(), y);
        }
        for (int i = 0; i < 12; i++) {
            float a = r.f() * 6.28f, h = alto * r.f() * .6f;
            casca.mais(p.x + cos(a) * g, y + h, p.z + sin(a) * g, cos(a) * (4 + 7 * r.f()), 2 + 6 * r.f(), sin(a) * (4 + 7 * r.f()), t + h / 65 + .05f, 3, .15f + .35f * r.f(), y);
        }
        for (int i = 0; i < 22; i++) {
            float a = r.f() * 6.28f, h = alto * (.6f + .5f * r.f()), R = 4 + 5 * r.f();
            folhas.mais(p.x + cos(a) * R, y + h, p.z + sin(a) * R, cos(a) * (5 + 7 * r.f()), 3 + 5 * r.f(), sin(a) * (5 + 7 * r.f()), t + h / 65 + .15f + .2f * r.f(), 4 + 3 * r.f(), .16f + .14f * r.f(), y, false);
        }
    }

    @Override
    void quadro(double agora) {
        float q = bateu ? t - BATE : -1, h = quando < 0 ? -1 : t - quando;
        if (q > 0) {
            poeira(36, new Nuvem(0, 0, 0, q, 3.1f, Math.min(VEL * q, 34 + 34 * (1 - exp(-Math.max(q - .8f, 0) * 1.4f))), 4 + 7 * (1 - exp(-q * 2)), 3.5f + 6 * (1 - exp(-q * 2.2f)), false, .9f, .7f, 3),
                    new Nuvem(perto == null ? v3(0, 0, 0) : perto, h, 2.4f, 2 + 5 * (1 - exp(-h * 4)), 5, 9, true, .55f, .8f, 8));
        }
        float f = su((tc - INICIO) / .9f) * (1 - su((t - FIM + 1.4f) / 1.2f));
        fecha(f, t, 0, .7f);
        escuro(.62f * f);
        luz(0, 1, 0, .5f, 5, .55f * su((t - INICIO) / .5f) * (q < 0 ? 1 : exp(-q * 3)));
        v.set("uVento", q > 0 ? 2.2f * exp(-q * 1.3f) : 0);
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {.86f, .42f, .34f};
    }

    @Override
    float fim() {
        return bateu ? FIM : INICIO + 1.6f;
    }
}
