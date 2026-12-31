// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// The passive shield: the sand stands up by itself toward the blow and takes it, sinking where it was hit. The same wall and the same
// times as ever, and one that is still up takes the next blow from that side too.
final class AtoEscudo extends AtoGaara {
    private static final float RAIO = 1.35f;
    private final Pele muro = dura(new Pele("ga_onda", 60, 100, false, .34f)), cai = veu(GaaraPecas.queda(104, .8f)), giro = dura(GaaraPecas.redemoinho(.06f, .2f, 3, 30, 60));
    private final Vector3f amassa = new Vector3f();
    private float bateu = -1, desce = INI + 1.6f, desceu = -1;
    private int golpes;

    AtoEscudo(int id, Vec3 pos, Vec3 de, double agora) {
        super(SubNet.SAND_WALL, id, id, pos, de, 90, .55f, agora);
        muro.u.set("uG", (float) Math.atan2(rz, rx), 1.25f, .30f, 0).set("uRa", .8f).set("uD", 0, 0, 0, 0);
        le.um(t, perto(pe, 0, .02, 0), t + .06f, angulo(), 1.4f, 3.2f, .55f, .6f, .12f, RAIO, 4, 16);
        po.leva(r, t, n(9), perto(pe, 0, 0, .3), t + .1f, .05f, 1.3f, true, 2.6f, .5f, .8f, .24f, 2.4f, angulo(), .05f);
        golpe(t + .16f);
    }

    // The next blow, from more or less the same side while it stands.
    @Override
    boolean ouve(int fluxo, int id, Vec3 dir) {
        double l = dir.horizontalDistance();
        return super.ouve(fluxo, id, dir) && desceu < 0 && (l < 1.0e-4 || (dir.x * rx + dir.z * rz) / l > .5);
    }

    @Override
    void recebe(Vec3 pos, Vec3 dir, float a, float b, float c) {
        boolean outro = this.pos != null;
        super.recebe(pos, dir, a, b, 0);
        if (outro && t - bateu > .08f) {
            desce = Math.max(desce, t + 1.1f);
            golpe(t);
        }
    }

    private void golpe(float em) {
        bateu = em;
        golpes++;
        double x = (r.d() - .5) * .9;
        Vector3f p = perto(pe, x, .95 + .7 * r.d(), Math.cos(Math.asin(x / (RAIO + .1))) * (RAIO + .16));
        amassa.set(p);
        le.um(t, p, em, angulo() + (float) x * .7f, .9f + .2f * (golpes % 3), 2.4f + .4f * (golpes % 3), .35f + .2f * (golpes % 3), .6f, .1f, .04f, 11 + golpes * 9, 16);
        gr.punhado(r, t, n(46), p, gira(x * .5, .4, 1), 3.6f, em, .9f, .06f, .1f, .1f, .9f, 1, pe.y + .02f);
    }

    @Override
    void anda() {
        float q = t - INI, d = t - desce;
        if (desceu < 0 && d > 0) {
            desceu = t;
            for (int i = n(380); i > 0; i--) {
                double k = (r.d() * 2 - 1) * 1.15, y = 2.2 * r.d(), x = Math.sin(k), z = Math.cos(k);
                gr.um(t, perto(pe, x * RAIO, y, z * RAIO), gira(x * .8 * r.d(), .2, z * .8 * r.d()), t + .6f * (1 - (float) y / 2.3f) + .08f * r.f(), .8f + .6f * r.f(), tam() * .9f, 11, pe.y + .02f);
            }
            po.leva(r, t, n(12), perto(pe, 0, 0, .2), t + .25f, .4f, 1.4f, true, 1.8f, .4f, 1, .30f, 2.6f, angulo(), .05f);
        }
        float h = su((q - .06f) / .20f) * (1 - su(d / .7f)), f = t > bateu ? exp(-(t - bateu) * 4.5f) : 0;
        muro.u.set("uD", amassa.x, amassa.y, amassa.z, f * .8f);
        // through his own eyes it stops short of them
        GaaraPecas.onda(muro, cai, t, new Vector3f(pe).sub(0, .05f, 0), RAIO, (olhos ? 1.35f : 2.4f) * h, .10f + .10f * sin(t * 1.7f), 1, su((d - .15f) / .5f) * .75f);
        GaaraPecas.redemoinho(giro, t, perto(pe, 0, .02, .2), 1.9f, su(q / .2f) * (1 - su((d - .3f) / .5f)), .5f, -t * 5);
    }

    @Override
    boolean continua() {
        return false;
    }

    @Override
    float fim() {
        return desce + 2;
    }
}
