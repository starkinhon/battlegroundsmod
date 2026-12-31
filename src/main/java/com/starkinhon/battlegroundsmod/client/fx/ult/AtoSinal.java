// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Estrela;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Homem;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.world.phys.Vec3;

// Signal flare (B): burning magnesium hanging behind him, dripping sparks. Its warm light falls on the ground and never on the sky, and
// his own shadow stretches away from it with the shape of his body.
final class AtoSinal extends AtoShika {
    private static final float ACENDE = INI + .3f, CHEGA = INI + .4f;

    private final Estrela estrela = new Estrela();
    private final Homem homem = new Homem();
    private final Lote pingo = lote(ShikaPecas.gotas(ShikaPecas.FOGO)), fumo = lote(ShikaPecas.fumos());
    private final float apaga;
    private float corre;
    private boolean abriu;

    AtoSinal(int dono, Vec3 pos, Vec3 dir, float ticks, double agora) {
        super(ShikaNet.SINAL, dono, pos, dir, 61, agora);
        cor(1, .70f, .36f);
        bloom = .34f;
        apaga = INI + ticks / 20 - 1;
        for (float q = INI + .02f; q < CHEGA; q += .012f) {
            double a = r.d() * 6.283, f = r.d() * 1.5;
            ShikaPecas.gota(pingo, r, t, luz(q), NarutoPecas.v3(Math.cos(a) * f, -1 - r.d(), Math.sin(a) * f), q, .25f + .35f * r.f(), .02f + .03f * r.f(), 8);
        }
        for (int i = 0; i < 16; i++) {
            float q = INI + .03f + .36f * i / 16;
            ShikaPecas.fumo(fumo, r, t, luz(q), NarutoPecas.v3((r.d() - .5) * .3, .1, (r.d() - .5) * .3), q + .04f, .7f + .7f * r.f(), .07f + .09f * r.f() + .008f * i, -9000);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    // where it is at this moment: thrown over his shoulder, five behind and nine and a half up, and then it sinks
    private Vector3f luz(float q) {
        float k = 1 - cl((q - INI) / .4f, 0, 1);
        k = 1 - (float) Math.pow(k, 1.8);
        Vector3f p = gira(-.45f * (1 - k), 1.9f + 7.6f * k, -.3f - 4.7f * k).add(pe);
        p.y += sin(cl((q - INI) / .4f, 0, 1) * Math.PI) - .24f * Math.max(q - CHEGA, 0);
        return p;
    }

    private float vive() {
        return (1 - su((t - apaga) / .9f)) * corta;
    }

    @Override
    float fim() {
        return apaga + 1.6f;
    }

    @Override
    boolean quieto() {
        return t > apaga + 1;
    }

    @Override
    Vec3 centro() {
        return mundo(new Vector3f(pe).add(0, 3, 0));
    }

    @Override
    void quadro(double agora) {
        Vector3f p = luz(t);
        float ab = su((t - ACENDE) / .3f), f = vive() * (.93f + .07f * sin(t * 37) * sin(t * 23));
        luz(p, .3f, 13, ((.10f + .52f * ab) * f + .7f * exp(-Math.abs(t - CHEGA) * 9)) * mx(2.6f, 1, v.get("uDia")));
        if (!abriu && t > ACENDE) {
            abriu = true;
            for (int i = n(26); i > 0; i--) {
                double a = r.d() * 6.283, q = 3 + 6 * r.d();
                ShikaPecas.gota(pingo, r, t, luz(CHEGA), NarutoPecas.v3(Math.cos(a) * q, 5 * (r.d() - .3), Math.sin(a) * q), t + .02f, .3f + .5f * r.f(), .02f + .05f * r.f() * r.f(), 9);
            }
        }
        if (t > CHEGA && t < apaga && !cortado()) {
            for (int i = agora(r, 22); i > 0; i--) {
                double a = r.d() * 6.283, q = r.d() * 1.6;
                ShikaPecas.gota(pingo, r, t, new Vector3f(p), NarutoPecas.v3(Math.cos(a) * q, .8 * r.d(), Math.sin(a) * q), t, .6f + .7f * r.f(), .018f + .035f * r.f() * r.f(), 7);
            }
        }
        dobra(p, 4, .3f, t - ACENDE, .3f);
        // the Kagemane runs out of it: the strip takes its place
        corre = cl(corre + (UltCena.sombra(dono) ? dt : -dt) / .15f, 0, 1);
    }

    @Override
    void malhas() {
        Vector3f p = luz(t), de = pes();
        float ab = su((t - ACENDE) / .3f), f = vive() * (.93f + .07f * sin(t * 37) * sin(t * 23)), dx = de.x - p.x, dz = de.z - p.z, l = (float) Math.hypot(dx, dz);
        if (l > .3f) {
            homem.desenha(this, de, dx / l, dz / l, 9 * eo((t - ACENDE - .05f) / .6f, 2.4f) * (.75f + .25f * vive()), su((t - ACENDE) / .15f) * vive() * (1 - su(corre)));
        }
        fumo.desenha(this, t);
        pingo.desenha(this, t);
        estrela.fogo(this, p, (.07f + .30f * ab + .22f * exp(-Math.abs(t - CHEGA) * 14)) * f);
    }

    @Override
    void frente() {
        float ab = su((t - ACENDE) / .3f), f = vive() * (.93f + .07f * sin(t * 37) * sin(t * 23));
        estrela.clarao(this, luz(t), (.07f + .30f * ab + .22f * exp(-Math.abs(t - CHEGA) * 14)) * f, (.35f + .65f * ab) * f);
    }

    @Override
    void livra() {
        super.livra();
        estrela.livra();
        homem.livra();
    }
}
