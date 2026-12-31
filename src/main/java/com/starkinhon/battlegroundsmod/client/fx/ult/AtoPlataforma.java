// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.Iterator;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Plataforma de Areia (C): a cushion of sand that turns inside, drips, stretches back as he speeds up and gathers again as he brakes.
final class AtoPlataforma extends AtoGaara {
    private final Pele nuvem = dura(new Pele("ga_nuvem", 48, 88, true, .34f));
    private final Fita fi = fita(.62f, 5, .42f, .85f), f2 = fita(.26f, 7, .7f, .7f);
    // where he has been: time, place and the way he was going
    private final ArrayDeque<float[]> foi = new ArrayDeque<>();
    private final Matrix4f base = new Matrix4f();
    private Vector3f p = new Vector3f();
    private Vec3 daqui, antes;
    private float corre, some;
    private boolean pousou;

    AtoPlataforma(int id, Vec3 pos, float forma, double agora) {
        super(SubNet.GA_PLAT, id, id, pos, null, 120, .55f, agora);
        daqui = pos;
        p.set(pe);
        float h = chao(pe.x, pe.z, pe.y, 1.6f);
        if (forma < .5f && temChao(pe, 1.6f)) {
            Vector3f c = new Vector3f(pe.x, h, pe.z);
            le.um(t, perto(c, 0, .02, 0), t, 0, GaaraPecas.PI, 4.4f, .62f, .8f, .16f, .8f, 2, 16);
            le.um(t, perto(c, 0, .02, 0), t + .08f, 0, GaaraPecas.PI, 3, 1.2f, .9f, .3f, 1, 11, 16);
            gr.punhado(r, t, n(110), perto(c, 0, .1, 0), CIMA, 4, t, 1, .3f, 1.1f, .3f, 1, 1, h + .02f);
            po.leva(r, t, n(16), c, t, .05f, 1, true, 4, .8f, 1.1f, .38f, -1, 0, .05f);
        }
    }

    @Override
    void anda() {
        Entity e = entidade();
        daqui = e == null ? pos : e.getPosition(UltCena.parcial());
        p = rel(daqui);
        if (antes != null && dt > 1.0e-4f) {
            float v = (float) daqui.distanceTo(antes) / dt;
            corre += (cl(v / 15, 0, 1) - corre) * Math.min(1, dt * 7);
        }
        antes = daqui;
        float k = corre, yaw = (float) dir.x;
        rumo(Math.sin(yaw), Math.cos(yaw));
        some = acaba < 0 ? b : Math.max(b, su((t - acaba) / .3f));
        // it leans forward with the speed and into the turn
        base.identity().rotateY(yaw).rotateX(.16f * k).rotateZ(cl((float) dir.z * .36f, -.16f, .16f));
        nuvem.ve = a > .02f && some < 1;
        nuvem.u.set("uK", t).mat("uB", base).set("uC", p.x, p.y - .02f, p.z).set("uF", .95f * a, k, some, t * 2.2f + 3 * k);
        foi.addFirst(new float[] {t, p.x, p.y, p.z, yaw});
        while (foi.size() > 2 && t - foi.peekLast()[0] > .6f) {
            foi.removeLast();
        }
        float solta = 1 - some;
        fi.em(t, k * .95f * solta, tras(0, -.28f, .16f, .38f));
        f2.em(t, k * .8f * solta, tras(.75f, -.10f, .10f, .30f));
        if (some < .05f) {
            for (int i = tantos(a > .9f ? 177 : 60); i > 0; i--) {
                double g = r.d() * 6.283, q = Math.sqrt(r.d());
                Vector3f s = new Vector3f(p).add((float) (Math.cos(g) * q - rx * k * .7), -.3f - .2f * r.f(), (float) (Math.sin(g) * q - rz * k * .7));
                gr.um(t, s, v3(rx * k * 5.2 + r.d() - .5, -.6 * r.d(), rz * k * 5.2 + r.d() - .5), t, .7f + .7f * r.f(), tam() * .85f, 9, chao(s.x, s.z, s.y - 40, 60) + .02f);
            }
        } else if (!pousou) {
            pousou = true;
            for (int i = n(340); i > 0; i--) {
                double g = r.d() * 6.283, q = 1.2 * Math.sqrt(r.d());
                Vector3f s = new Vector3f(p).add((float) (Math.cos(g) * q), -.1f - .4f * r.f(), (float) (Math.sin(g) * q));
                gr.um(t, s, v3((r.d() - .5) * .8, -.3, (r.d() - .5) * .8), t + .5f * (1 - (float) q / 1.4f) + .1f * r.f(), 1 + .5f * r.f(), tam(), 12, chao(s.x, s.z, s.y - 40, 60) + .02f);
            }
            Vector3f c = new Vector3f(p.x, chao(p.x, p.z, p.y, 4), p.z);
            if (temChao(p, 4)) {
                po.leva(r, t, n(9), c, t + .45f, .05f, .5f, true, 2.6f, .5f, .9f, .32f, -1, 0, .05f);
            }
        }
    }

    // The trail: where he was that long ago, o to a side, h up.
    private Fita.Caminho tras(float o, float h, float f, float d) {
        return u -> {
            float[] q = quando(t - .05f - u * d);
            float w = o + f * sin(u * 5 + t * 7);
            return v3(q[1] + Math.cos(q[4]) * w, q[2] + h - .25 * u, q[3] - Math.sin(q[4]) * w);
        };
    }

    private float[] quando(float em) {
        float[] novo = null;
        for (Iterator<float[]> it = foi.iterator(); it.hasNext();) {
            float[] q = it.next();
            if (q[0] <= em) {
                if (novo == null) {
                    return q;
                }
                float k = cl((em - q[0]) / Math.max(1.0e-4f, novo[0] - q[0]), 0, 1);
                return new float[] {em, mx(q[1], novo[1], k), mx(q[2], novo[2], k), mx(q[3], novo[3], k), q[4]};
            }
            novo = q;
        }
        return novo;
    }

    @Override
    Vec3 centro() {
        return daqui == null ? ancora : daqui;
    }

    @Override
    float resta() {
        return 1.8f;
    }
}
