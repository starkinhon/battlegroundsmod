// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// Mão de Areia (Z) and the hand that grabs (Z held). The sculpted hand itself is NrFx's, as it was approved on 2026-12-27; this is all
// the sand it moves: the geyser it comes out of, the bow wave it pushes, the slap and its falling apart.
final class AtoMao extends AtoGaara {
    private final Pele giro = dura(GaaraPecas.redemoinho(.16f, .30f, 3, 36, 72));
    private final Trilha rastro = new Trilha(.50f, 1.05f, 0, 2.7f);
    private final Vector3f base, antes = new Vector3f();
    private final boolean inteiro;
    private float andou, proximo = .7f, correu = -1, tapa = -1, desfaz = -1;
    private int lado = 1;
    // how much its own holes would have sunk it
    private float sobe, altura = Float.NaN;

    AtoMao(int id, Vec3 pos, float yaw, float subiu, double agora) {
        super(SubNet.GA_HAND, id, -1, pos, new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), 120, .72f, agora);
        base = new Vector3f(pe);
        antes.set(pe);
        dura(rastro.p);
        inteiro = subiu < 1.5f;
        if (inteiro) {
            Vector3f c = perto(base, 0, .02, 0);
            le.um(t, c, t, 0, GaaraPecas.PI, 6.2f, 1.12f, 1.15f, .22f, .55f, 1.3f, 16);
            le.um(t, c, t + .08f, 0, GaaraPecas.PI, 8, .60f, .95f, .14f, .7f, 8.1f, 16);
            gr.punhado(r, t, n(150), perto(base, 0, .1, 0), CIMA, 5.2f, t, .8f, .3f, .8f, .3f, 1.3f, 1, base.y + .02f);
            po.leva(r, t, n(14), base, t, .05f, .8f, true, 3.6f, 1.4f, 1.1f, .42f, -1, 0, .05f);
        }
    }

    @Override
    void anda() {
        Vector3f p = rel(pos);
        // smoothed as a height in the world: when the slap digs the ground away under it, the hand stays where it was
        float alto = p.y + (acaba >= 0 ? sobe : cl(borda(p, 2.6f) - p.y, 0, 2.5f));
        altura = Float.isNaN(altura) ? alto : altura + (alto - altura) * Math.min(1, dt * 14);
        sobe = cl(altura - p.y, 0, 2.5f);
        p.y += sobe;
        float yaw = a, q = t - INI, lean = (float) dir.x, fecha = (float) dir.y;
        float passo = (float) Math.hypot(p.x - antes.x, p.z - antes.z);
        if (passo > .002f && tapa < 0 && desfaz < 0 && acaba < 0) {
            rumo(p.x - base.x, p.z - base.z);
            correu = correu < 0 ? t : correu;
            corre(p, passo);
        } else {
            rumo(Math.sin(yaw), Math.cos(yaw));
        }
        antes.set(p);
        if (acaba < 0 && tapa < 0 && lean > 1.32f && fecha < .25f) {
            bate(p);
        }
        if (desfaz < 0 && (b > .001f || acaba >= 0)) {
            desmancha(p, fecha > .5f);
        }
        float so = correu < 0 ? 0 : su((t - correu - .15f) / .7f), k = inteiro ? su((q + .06f) / .2f) : 0;
        if (acaba >= 0) {
            so = Math.max(so, su((t - acaba) / .5f));
        }
        GaaraPecas.redemoinho(giro, t, perto(base, 0, .02, 0), 2.5f - .5f * k, k * (1 - so), .75f * k, -(q + .3f) * 6);
        float longe = (float) Math.hypot(p.x - base.x, p.z - base.z);
        Vector3f frente = gira(0, 0, 1);
        if (longe > .3f) {
            frente.set(p.x - base.x, 0, p.z - base.z).normalize();
        }
        rastro.em(this, t, new Vector3f(base).sub(frente.x * .2f, 0, frente.z * .2f), new Vector3f(p).add(frente.x * .4f, 0, frente.z * .4f), correu < 0 ? 0 : longe + .3f, desfaz < 0 ? 0 : su((t - desfaz - .25f) / 1.1f));
        if (tapa >= 0) {
            dobra(perto(ondeBateu, 0, 1, 0), 6, .5f, t - tapa, .35f);
        }
    }

    private final Vector3f ondeBateu = new Vector3f();

    // The bow wave: every bit of the way throws its own sand to a side.
    private void corre(Vector3f p, float passo) {
        andou += passo;
        float forte = cl(passo / Math.max(dt, .004f) / 22, 0, 1);
        while (andou > proximo) {
            lado = -lado;
            Vector3f c = perto(p, lado * (.55 + .2 * r.d()), .02, -.2);
            c.y = chao(c.x, c.z, p.y, 1.5f) + .02f;
            le.um(t, c, t, angulo() + lado * (.75f + .5f * r.f()), .55f + .35f * r.f(), 5 + 4 * r.f() * (.5f + forte), .50f + .45f * r.f(), .55f + .3f * r.f(), .10f + .1f * r.f(), .25f, proximo * 3.7f, 16);
            proximo += .75f + .7f * r.f();
        }
        for (int i = tantos(passo / Math.max(dt, .004f) * 30); i > 0; i--) {
            int l = r.d() < .5 ? 1 : -1;
            Vector3f g = perto(p, l * (.3 + .6 * r.d()), .1 + .4 * r.d(), .2 + .4 * r.d());
            grao(g, gira(l * (1 + 4 * r.d()), 1.5 + 3.5 * r.d(), 2 + 4 * r.d()), t + .05f * r.f(), .7f + .7f * r.f(), tam(), 14, p.y);
        }
        for (int i = tantos(passo / Math.max(dt, .004f) * 3); i > 0; i--) {
            int l = r.d() < .5 ? 1 : -1;
            po.um(t, perto(p, l * .8, .15, 0), gira(l * (1 + 2.4 * r.d()), .8 * r.d(), 1.2 * r.d()), t + .05f * r.f(), .9f + .6f * r.f(), .30f + .28f * r.f(), p.y + .05f);
        }
    }

    private void bate(Vector3f p) {
        tapa = t;
        Vector3f c = ondeBateu.set(perto(p, 0, 0, PU));
        float g = angulo();
        le.um(t, perto(c, 0, .02, -.7), t, g, 1.0f, 19, .52f, 1.35f, .42f, .5f, 31, 18);
        le.um(t, perto(c, 0, .02, -.7), t + .02f, g, GaaraPecas.PI, 10, .30f, .85f, .16f, .9f, 44, 16);
        le.um(t, perto(c, 0, .02, -.3), t + .05f, g - .12f, .42f, 14, 1.0f, 1.5f, .36f, .4f, 57, 18);
        gr.punhado(r, t, n(900), perto(c, 0, .4, -.4), gira(0, .62, 1), 12, t, .75f, .06f, .9f, .3f, 1.6f, 1.25f, c.y + .02f);
        po.leva(r, t, n(18), c, t + .05f, .05f, .9f, false, 11, 1.0f, 1.3f, .46f, 2.4f, g, .05f);
        po.leva(r, t, n(20), perto(c, 0, 0, -.4), t, .04f, .6f, true, 9, .35f, .8f, .34f, -1, 0, .05f);
        po.leva(r, t, n(10), perto(c, 0, .1, -.4), t + .5f, .5f, 1.1f, false, 1, .8f, 1.6f, .55f, -1, 0, .05f);
    }

    // It comes apart from the top down: the grains leave from where the hand is.
    private void desmancha(Vector3f p, boolean fechada) {
        desfaz = t;
        float dd = acaba >= 0 ? .25f : fechada ? .45f : .7f, alto = fechada ? 2.2f : tapa >= 0 ? 1.5f : 2.6f;
        for (int i = n(fechada ? 300 : 380); i > 0; i--) {
            double k = r.d(), g = r.d() * 6.283, q = .9 * Math.sqrt(r.d());
            Vector3f c = perto(p, Math.cos(g) * q * 1.1, (1 - k) * alto + .1, (fechada ? .9 : .3) + Math.sin(g) * q * 1.3 - k * .5);
            gr.um(t, c, v3((r.d() - .5) * 1.2, -.4 + .8 * r.d(), (r.d() - .5) * 1.2), t + dd * (float) k * .9f + .06f * r.f(), .9f + .8f * r.f(), tam() * 1.1f, 11, p.y + .02f);
        }
    }

    float[] jeito() {
        float k = 1 - v.get("uDia");
        return new float[] {sobe, lugar, mx(1, .34f, k), mx(1, .41f, k), mx(1, .62f, k)};
    }

    @Override
    float resta() {
        return 1.9f;
    }

    @Override
    Vec3 centro() {
        return pos == null ? ancora : pos;
    }
}
