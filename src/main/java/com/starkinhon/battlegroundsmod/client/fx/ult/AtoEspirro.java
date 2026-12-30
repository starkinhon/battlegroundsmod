// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.world.phys.Vec3;

// V serious: Espirro. Each "ha" pulls the air in to his face; the sneeze is a clear spine of air in the middle, the earth rears
// up in a wall that runs to the horizon and the two edges of the fan turn into curtains. The clouds tear in the same fan.
final class AtoEspirro extends AtoSerio {
    private static final float E1 = INICIO + 1, E2 = INICIO + 1.45f, EX = INICIO + 2, SH = EX + .2f, FAN = .62f, BY = 1.45f, BZ = .55f;

    private final Sopros puxa;
    private boolean solto;
    private Cacos terra;
    private boolean assentou;

    AtoEspirro(int id, Vec3 pes, Vec3 dir, double agora) {
        super("sa_espirro", "opm.espirro", id, pes, agora, INICIO, 1);
        bloom = .18f;
        v.set("uCorL", 1, .8f, .46f).set("uAmb", .66f, .69f, .75f).set("uDes", .28f).set("uFog", 190, 330);
        palco = new Palco(this, pes, dir.x, dir.z);
        aponta(pes, dir);
        puxa = peca(new Sopros(this, palco, 4, .7f, 14));
        Sorte r = new Sorte(23);
        for (int i = 0; i < 74; i++) {
            float a = (r.f() - .5f) * 1.7f, h = (r.f() - .35f) * 1.2f, L = 2.2f + 3.6f * r.f(), k = (r.f() - .5f) * 1.6f;
            Vector3f d = v3(sin(a) * cos(h), sin(h), cos(a) * cos(h)), c = v3(d.z, r.f() - .5f, -d.x);
            Vector3f longe = v3(d.x * L, Math.max(BY + d.y * L, .15f), BZ + d.z * L);
            puxa.mais(longe, v3(d.x * L * .5f + c.x * k, BY + d.y * L * .5f + c.y * k, BZ + d.z * L * .5f + c.z * k), v3(d.x * .12f, BY + d.y * .12f, BZ + d.z * .12f),
                    (i > 28 ? E2 : E1) + .22f * r.f(), .26f + .16f * r.f(), .55f, .035f + .06f * r.f(), 0, 3 * r.f());
        }
    }

    // It leaves, this way.
    void espirra(Vec3 pes, Vec3 dir, double agora) {
        if (solto) {
            return;
        }
        solto = true;
        acerta(agora, EX + ANTES);
        tempo(agora);
        palco = new Palco(this, pes, dir.x, dir.z);
        aponta(pes, dir);
        Sorte r = new Sorte(24);
        Sopros ar = peca(new Sopros(this, palco, 14, .8f, 18));
        for (int i = 0; i < 150; i++) {
            float a = (r.f() - .5f) * 2 * FAN * .92f, z0 = 1.5f + 110 * (float) Math.pow(r.d(), 1.7), L = 9 + z0 * .42f + 12 * r.f(), h = 1 + z0 * .05f * r.f(), s = sin(a), c = cos(a),
                    k1 = (r.f() - .5f) * L * .22f, k2 = (r.f() - .5f) * L * .3f;
            ar.mais(v3(s * z0, h, c * z0), v3(s * (z0 + L * .5f) + c * k1, h + L * .06f * r.f(), c * (z0 + L * .5f) - s * k1), v3(s * (z0 + L) + c * k2, h + L * .16f * r.f(), c * (z0 + L) - s * k2),
                    SH + passaEm(z0) + .05f * r.f(), .28f + .3f * r.f(), .6f, .1f + z0 * .009f + .2f * r.f(), 0, 4 * (r.f() - .5f));
        }
        terra = peca(new Cacos(this, palco, 6));
        for (int i = 0; i < Cacos.quantos(520); i++) {
            float sd = r.f() < .5f ? -1 : 1, R = 2.5f + 150 * (float) Math.pow(r.d(), 1.8), a = sd * FAN * (r.f() < .7f ? .75f + .3f * r.f() : r.f()), e = 1 + R * .022f;
            terra.mais(sin(a) * R, 0, cos(a) * R, v3(sd * (3 + 13 * r.f()), 6 + 16 * r.f(), 6 + 16 * r.f()), SH + passaEm(R) + .05f * r.f(), 1.8f + 1.4f * r.f(), (.08f + .32f * r.f() * r.f()) * e);
        }
        Estalos luzes = peca(new Estalos(this, palco, 3));
        luzes.u.set("uQue", .8f, .9f, 1.05f);
        luzes.mais(v3(0, BY, BZ), EX, .22f, 1.5f, 26, v3(0, 0, 1), .2f);
    }

    // When the front gets R blocks away.
    private static float passaEm(float R) {
        return 1.6f * (1 - raiz(Math.max(0, 1 - R / 300)));
    }

    @Override
    float fim() {
        return SH + 5.6f + ANTES;
    }

    @Override
    void cena() {
        float p = p();
        if (!solto && !cortado() && p > EX + .5f) {
            corta((com.starkinhon.battlegroundsmod.client.fx.ScreenFx.now() + UltCena.parcial()) / 20.0);
        }
        boolean vai = solto && !cortado();
        float q = vai ? p - SH : -1, x = vai ? p - EX : -1, F = Math.max(0, 300 * (1 - (float) Math.pow(1 - cl(q / 1.6f, 0, 1), 2)));
        if (terra != null && !assentou && q > .5f) {
            assentou = true;
            terra.assenta();
        }
        if (q > 0 && q < 4.4f) {
            float l = Math.min(F, 200);
            volume(44, 0, 5, l / 2, l * .62f + 20, -21);
            v.set("uEp", F, q, 0, 0);
        }
        float f = su((pc() - INICIO)) * volta(), ab = q > 0 ? 1 - su((q - 1.4f) / 2.2f) : 1;
        ceu(f * (1 - su((q - 4.2f) / 1.2f)), x > .1f ? 6 + 900 * (float) Math.pow(cl((x - .1f) / 1.8f, 0, 1), 1.4) : 0, 1, 0, 0);
        v.set("uDark", .82f * f * ab);
        luz(la(0, 3, mx(3, 90, eo(q / 1.2f, 2))), 3, q > 0 ? 12 + 60 * su(q / .8f) : 5, x > 0 ? 1.25f * su(x / .06f) * exp(-Math.max(0, q) * 1.15f) : 0);
        float pux = Math.max(su((p - E1) / .1f) * (1 - su((p - E1 - .3f) / .15f)), su((p - E2) / .1f) * (1 - su((p - EX) / .05f)));
        v.set("uVento", x > 0 ? 2.3f * exp(-x * .9f) : -.7f * pux * volta());
    }

    // cut before it leaves: the air he was pulling in goes with it
    @Override
    float relogio() {
        return cortado() && !solto ? 99 : p();
    }

    @Override
    Vec3 centro() {
        return ancora.add(rx * (solto ? 40 : 2), 0, rz * (solto ? 40 : 2));
    }

    @Override
    void camera(Lente l, float k) {
        float p = p(), a = lento((p - E1) / .4f) * (1 - lento((p - EX) / .14f)) * k, b = solto ? lento((p - EX) / .75f) * (1 - lento((p - SH - 3.4f) / 1.6f)) * k : 0;
        l.d = 4 - 1.3f * a + 8 * b;
        l.lado = .95f - .3f * a + .8f * b;
        l.alto = .15f - .15f * a + 5.4f * b;
        l.fov = 70 - 8 * a + 15 * b;
    }
}
