// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Areia Movediça (B): armed it is a shallow turn that only a careful eye finds; under someone's feet it wakes, a funnel that climbs to
// their waist. The great burial (V) opens with the same sand, the size of a square.
final class AtoMovedica extends AtoGaara {
    private final boolean grande;
    private final Pele giro, saia = dura(new Pele("ga_saia", 26, 64, true, .34f));
    private final float raio;
    private LivingEntity quem;
    private float volta, acordou = -1, funda, forca;

    AtoMovedica(int id, Vec3 pos, float raio, float forma, double agora) {
        super(SubNet.GA_QUICK, id, -1, pos, null, 120, .55f, agora);
        this.raio = raio;
        grande = raio > 6;
        giro = dura(grande ? GaaraPecas.redemoinho(.42f, .8f, 3, 68, 150) : GaaraPecas.redemoinho(.24f, .42f, 2, 54, 100));
        volta = r.f() * 6;
    }

    @Override
    void anda() {
        float s = acaba < 0 ? 0 : t - acaba, so = su(s / (grande ? .08f : .6f));
        volta += dt * (grande ? 1.2f + 1.5f * b : .7f + 4.2f * su(b * 4));
        // armed it hardly shows
        forca = a * (grande ? 1 : .74f + .26f * su(b * 3)) * (1 - so);
        GaaraPecas.redemoinho(giro, t, new Vector3f(pe).add(0, .02f, 0), grande ? raio * 1.01f * (.35f + .65f * b) : raio * 1.08f, forca, b * (1 - so), -volta);
        if (grande) {
            return;
        }
        if (acordou < 0 && b > .001f && acaba < 0) {
            acorda(b < .5f);
        }
        if (acordou < 0) {
            return;
        }
        if (acaba < 0) {
            quem = preso(pe, raio, quem);
        }
        funda = b * (1 - su(s / .5f));
        Vector3f c = quem != null && acaba < 0 ? rel(quem.getPosition(UltCena.parcial())) : ultimo;
        ultimo.set(c.x, pe.y, c.z);
        float g = quem == null ? 1 : Math.max(1, quem.getBbWidth() / .6f * .8f);
        GaaraPecas.saia(saia, t, ultimo, 1.15f * g, .44f * g, b * .62f * (1 - so), so);
        if (acaba < 0) {
            for (int i = tantos(130 * exp(-(t - acordou) * .9f) + 30); i > 0; i--) {
                double k = r.d() * 6.283, q = (.5 + 1.8 * r.d()) * raio / 2.52, x = Math.cos(k), z = Math.sin(k);
                gr.um(t, v3(pe.x + x * q, pe.y + .12, pe.z + z * q), v3(z * 1.8 - x * 1.2, 1 + 2.4 * r.d(), -x * 1.8 - z * 1.2), t, .5f + .5f * r.f(), tam() * .9f, 12, pe.y + .02f);
            }
        }
    }

    private final Vector3f ultimo = new Vector3f(pe);

    private void acorda(boolean agora) {
        acordou = t;
        if (agora) {
            le.um(t, perto(pe, 0, .02, 0), t, 0, GaaraPecas.PI, 3.6f, .95f, .9f, .2f, 1, 15, 16);
            le.um(t, perto(pe, 0, .02, 0), t + .42f, 0, GaaraPecas.PI, 2.4f, 1.05f, .7f, .18f, .5f, 27, 16);
            po.leva(r, t, n(18), pe, t, .3f, 1.6f, true, 2.4f, .9f, 1.2f, .40f, -1, 0, .05f);
        }
    }

    @Override
    void ultima(Vec3 dir, float a, float b) {
        if (acordou >= 0 && !grande) {
            po.leva(r, t, n(9), pe, t, .3f, 1.4f, false, 1, .5f, 1.1f, .42f, -1, 0, .05f);
        }
    }

    // Whoever is in it goes down to the waist.
    @Override
    Vector3f treme(Entity e) {
        return e == quem && !grande && funda > .001f ? new Vector3f(.03f * sin(t * 11) * funda, -.86f * funda * e.getBbHeight() / 1.8f, 0) : null;
    }

    @Override
    float resta() {
        return grande ? .2f : 1.6f;
    }
}
