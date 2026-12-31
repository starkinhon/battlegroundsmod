// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Espiral;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// X, Shinranshin: one ribbon in a spiral, born on her forehead, that opens and fills the cone it always had. What it does to a head is
// AtoMentes'.
final class AtoShinranshin extends AtoIno {
    private static final float AP = 6 * TK;
    // how long the front takes to the end of the cone, and how long the cone is
    private static final float CORRE = .35f, LONGE = 12;

    private final Espiral espiral = new Espiral();
    private final Vector3f f = new Vector3f(), d = new Vector3f();
    private float foi = -1;

    AtoShinranshin(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(InoNet.SHINRAN, dono, pos, dir, 5, agora);
        d.set(rx, 0, rz);
        peca(espiral, espiral::livra);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase != 1) {
            return;
        }
        foi = t;
        d.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
        Vector3f o = rel(pos), x = new Vector3f(d).cross(Math.abs(d.y) > .93f ? new Vector3f(1, 0, 0) : CIMA).normalize(), y = new Vector3f(x).cross(d);
        for (int i = 0, n = n(40); i < n; i++) {
            float z = 1 + 11 * r.f(), a = r.f() * 6.28f, raio = z * .7f * (float) Math.sqrt(r.d()), c0 = (float) Math.cos(a), s0 = sin(a);
            Vector3f p = new Vector3f(o).add(new Vector3f(d).mul(z)).add(new Vector3f(x).mul(c0 * raio)).add(new Vector3f(y).mul(s0 * raio));
            pontos.um(t, new Solto(p, new Vector3f(x).mul(-s0 * 2).add(new Vector3f(y).mul(c0 * 2)).add(new Vector3f(d).mul(3 * r.f())), t + z / LONGE * CORRE + .05f * r.f(), .35f + .5f * r.f(),
                    .02f + .03f * r.f() * r.f(), 2, 0, .4f, InoPecas.LUZ[i % 3]));
        }
    }

    private float frenteDela(float q) {
        return q > 0 ? eo(q / CORRE, 1.6f) : 0;
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        if (e != null) {
            f.set(testa(e));
        }
        float q = foi < 0 ? -1 : t - foi, k = frenteDela(q);
        if (q > 0 && q < .6f) {
            for (float o : new float[] {.35f, .8f}) {
                amassa(new Vector3f(d).mul(LONGE * k * o).add(f), 9 * k * o + .5f, .10f * (1 - q / .6f), 2, .8f);
            }
            acende(new Vector3f(d).mul(9 * k).add(f), .55f * (1 - q / .6f), 1);
        } else if (s > 0 && q <= 0) {
            acende(new Vector3f(d).mul(.5f).add(f), .4f * su(s / AP) * corta, .3f);
        }
    }

    @Override
    void frente() {
        float q = foi < 0 ? -1 : t - foi;
        espiral.desenha(this, t, f, d, frenteDela(q), q > 0 ? (1 - su((q - .32f) / .42f)) * corta : 0, LONGE);
        if (s > .05f && q < .5f && !porDentro(dono)) {
            clarao.desenha(this, f, .25f + .55f * su(s / AP) + .5f * sai(q * 5), (q < 0 ? .7f * su(s / AP) : .9f * (1 - q / .5f)) * corta);
        }
        super.frente();
    }

    @Override
    float fim() {
        return foi < 0 ? INI + 1.2f : foi + 1.3f;
    }
}
