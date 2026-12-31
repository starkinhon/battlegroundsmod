// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Talho;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// C, Senka: his body goes to petals where he stood and he is already cutting the target's back: two thin moons, and a flower of
// light where they cross.
final class AtoSenka extends AtoByakuya {
    private static final float SOME = .05f, UM = .1f, DOIS = .2f;

    private final int alvo;
    private final Vector3f onde = new Vector3f();
    private boolean saiu, chegou, abriu;

    AtoSenka(int dono, Vec3 pos, int alvo, double agora) {
        super(SENKA, dono, pos, null, 31, .4f, 0, false, agora, ROSA);
        this.alvo = alvo;
        LivingEntity e = vivo(alvo);
        onde.set(e == null ? perto(pe, 0, 0, 3) : rel(e.position()));
        rumo(onde.x - pe.x, onde.z - pe.z);
    }

    // A point of a standing body.
    private Vector3f corpo() {
        float k = r.f(), lado = r.d() < .5 ? -1 : 1;
        return k < .16f ? v3((r.d() - .5) * .46, 1.42 + r.d() * .46, (r.d() - .5) * .46) : k < .52f ? v3((r.d() - .5) * .48, .72 + r.d() * .7, (r.d() - .5) * .26)
                : k < .72f ? v3(lado * (.28 + .12 * r.d()), .75 + r.d() * .65, (r.d() - .5) * .24) : v3(lado * (.03 + .2 * r.d()), r.d() * .72, (r.d() - .5) * .24);
    }

    @Override
    float fim() {
        return INI + DOIS + 2.4f;
    }

    @Override
    boolean quieto() {
        return q() > 1.1f;
    }

    @Override
    Vec3 centro() {
        return mundo(onde);
    }

    @Override
    float[] espada() {
        return new float[] {1, .6f * exp(-Math.abs(q() - DOIS) * 8), 0};
    }

    // the middle of the back he cuts
    private Vector3f costas() {
        LivingEntity e = vivo(alvo);
        return perto(onde, 0, e == null ? 1.15 : Math.max(.5, e.getBbHeight() * .62), e == null ? .28 : e.getBbWidth() * .5);
    }

    @Override
    void quadro(double agora) {
        float q = q();
        if (!saiu && q > .02f) {
            saiu = true;
            for (int i = n(1500); i > 0; i--) {
                Vector3f p = corpo();
                double a = r.d() * 6.2832, s = r.d();
                float y = p.y;
                // the chest leads and the head and feet trail: a comet, not a box
                Vector3f d = gira(Math.cos(a) * .8 + r.d() - .5, .5 + 1.5 * r.d() + (1 - y) * .9, Math.sin(a) * .8 + (s < .55 ? (3 + 12 * r.d()) * (1 - .7 * Math.abs(y - 1)) : (r.d() - .3) * 2));
                p = perto(pe, p.x, p.y, p.z);
                soltas.um(t, p, d, INI + SOME + .12f * y / 2 * r.f() + .03f * r.f(), .7f + 1.3f * r.f(), .055f + .05f * r.f(), 2.6f, .4f + .8f * r.f(), piso(p.x, p.z, pe.y));
            }
        }
        if (!chegou && q >= UM - .025f) {
            chegou = true;
            LivingEntity e = vivo(alvo), eu = vivo(dono);
            if (e != null) {
                onde.set(rel(e.getPosition(UltCena.parcial())));
            }
            // he is where the server left him: behind it, or in front when there was a wall
            if (eu != null) {
                Vector3f p = rel(eu.position());
                float x = p.x - onde.x, z = p.z - onde.z;
                if (x * x + z * z > .3f && x * x + z * z < 9) {
                    rumo(x, z);
                }
            }
            for (int i = n(420); i > 0; i--) {
                Vector3f p = corpo();
                p = perto(onde, p.x, p.y, p.z + 1.4);
                double a = r.d() * 6.2832;
                soltas.um(t, p, gira(Math.cos(a) * 2.2, (r.d() - .2) * 2, Math.sin(a) * 1.4 + 1.6), t + .03f * r.f(), .5f + .8f * r.f(), .05f + .04f * r.f(), 3.4f, .7f, piso(p.x, p.z, onde.y));
            }
            Vector3f c = costas(), f = gira(0, 0, -1), m = perto(c, .05, 0, 1.17);
            talhos.add(new Talho(m, gira(.60, .80, .02), f, 1.85f, 2.9f, .85f, .06f, .30f, INI + UM - .02f, 3, 1, false));
            talhos.add(new Talho(m, gira(-.60, .80, .02), f, 1.95f, 3, 1, .06f, .42f, INI + DOIS - .02f, 8, -1, false));
            riscos.um(t, c, gira(.8, -.6, 0), .8f, .055f, INI + UM, .5f);
            riscos.um(t, c, gira(-.8, -.6, 0), .95f, .065f, INI + DOIS, .55f);
            treme(c, .04f);
        }
        if (!abriu && q >= DOIS) {
            abriu = true;
            Vector3f c = costas();
            ByakuyaPecas.flor(soltas, r, t, c, gira(.05, .1, 1).normalize(), n(900), t, 9, .2f, .8f, 1.9f, .09f, 3.8f, (x, z) -> piso(x, z, onde.y));
            for (int i = n(14); i > 0; i--) {
                double a = r.d() * 6.2832;
                riscos.um(t, c, gira(Math.cos(a), Math.sin(a), .4 * r.d()), .25f + .5f * r.f(), .02f + .015f * r.f(), t + .02f * r.f(), .15f + .15f * r.f());
            }
            flores.add(new Flor(perto(c, 0, 0, .15), 1.5f, t - .001f, .42f, 0, .31f));
            treme(c, .06f);
        }
        luz(perto(costas(), 0, 0, .4), .3f, 4, q > UM ? .5f * exp(-(q - (q > DOIS ? DOIS : UM)) * 6) : 0);
        v.set("uVento", .4f * exp(-Math.max(q - SOME, 0) * 3));
    }
}
