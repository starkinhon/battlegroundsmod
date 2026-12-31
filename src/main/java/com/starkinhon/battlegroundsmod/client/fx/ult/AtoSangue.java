// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ChosoPecas.Espinhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.world.phys.Vec3;

// Choso's blood that is on its own in a place: the pools his blows leave, the claws they come up in, what bursts out of whoever is hit.
// One for all of it round there; it lasts while there is any.
final class AtoSangue extends AtoChoso {
    private static final float LONGE = 90;

    private static final class Poca {
        final Vector3f p;
        final float raio, sem, t;
        final Vals u = new Vals();
        float some, leva, cai, olhou;

        Poca(Vector3f p, float raio, float sem, float t, float dura) {
            this.p = p;
            this.raio = raio;
            this.sem = sem;
            this.t = t;
            some = t + dura;
            leva = 1;
        }
    }

    private final Map<Integer, Poca> pocas = new HashMap<>();
    private final Casca poca = new Casca("ch_poca", 22, 60, 1, UltGl.SOLIDA);
    private final Espinhos garras = new Espinhos();
    private float ultima;
    private Vec3 luz;

    AtoSangue(Vec3 pos, double agora) {
        super(-1, -1, pos, null, agora);
        luz = pos;
        lote(garras.l);
    }

    static boolean meu(int kind) {
        return kind == SubNet.BLOOD_POOL || kind == SubNet.GROUND_SPIKES || kind == SubNet.BLOOD_SPLASH;
    }

    // Only the end of something this one never saw?
    static boolean acaba(int kind, float a) {
        return kind == SubNet.BLOOD_POOL && a <= 0;
    }

    boolean perto(Vec3 p) {
        return ancora.distanceToSqr(p) < LONGE * LONGE;
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    Vec3 ondeLuz() {
        return luz.add(0, .6, 0);
    }

    void vem(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        ouve(agora);
        Vector3f p = rel(pos), d = vec(dir);
        luz = pos;
        ultima = Math.max(ultima, t + 3.2f);
        if (kind == SubNet.BLOOD_POOL) {
            Poca x = pocas.get(id);
            if (a > 0) {
                pocas.put(id, new Poca(p, b * 1.1f, 1 + 9 * KamePecas.ha(id * .37), t, a * .05f - .8f));
            } else if (x != null && t < x.some) {
                x.some = t;
                x.leva = .12f;
            }
        } else if (kind == SubNet.GROUND_SPIKES) {
            // his giant jet's trail; a pool the Meteorite falls on; a pool of the Supernova
            boolean rastro = c > 2, alto = d.y > .5f;
            float quando = t + (rastro ? .07f * r.f() : alto ? .10f : .02f);
            garras.moita(r, t, p, rastro ? 1.35f : alto ? 1.9f : .95f, rastro ? 6 : alto ? 17 : 11, rastro ? 2.55f : alto ? 3.3f : 1.55f, quando, rastro ? 1.95f : alto ? 1.9f : 1.75f, (x, z, y) -> chao(x, z, y, 2.6f));
            punhado(rastro ? 9 : 20, new Vector3f(p).add(0, .12f, 0), CIMA, quando + .02f, rastro ? 7.5f : 5.5f, .5f, rastro ? .06f : .05f, rastro ? 1 : .8f, .03f, 1.35f);
        } else {
            estoura(p, d.lengthSquared() < 1.0e-6f ? new Vector3f(CIMA) : d.normalize(), a, (int) b);
        }
    }

    private void estoura(Vector3f p, Vector3f d, float a, int como) {
        Vector3f volta = new Vector3f(d).negate();
        switch (como) {
            case ChosoNet.VARA -> {
                // the jet goes through: out behind them, and a little back at him
                float s = .55f + .35f * a;
                punhado(46, anda(p, d, .2f), new Vector3f(d).add(0, .16f, 0), t, 10 * s, .48f, .06f * s, .2f, .12f, 1.5f);
                punhado(16, anda(p, volta, .25f), new Vector3f(volta).add(0, .5f, 0), t, 3.6f, .9f, .042f, .2f, .03f, 1.3f);
                lencol(anda(p, d, .15f), new Vector3f(d).add(0, .05f, 0), .95f * s, 1.5f, 8.8f + r.f(), .42f, .4f);
                lencol(anda(p, volta, .18f), new Vector3f(volta).add(.1f, .25f, 0), .55f * s, .5f, 2.9f + r.f(), .26f, 0);
            }
            case ChosoNet.PRESSAO -> punhado(12, anda(p, d, .3f), new Vector3f(d).add(0, .1f, 0), t, 8, .5f, .05f, .2f, .08f, 1.2f);
            case ChosoNet.RASGA -> {
                punhado(60, p, new Vector3f(d).add(0, .2f, 0), t, 11, .6f, .08f, .2f, .03f, 1.6f);
                lencol(anda(p, d, .2f), d, 1.7f, .9f, 3.7f + r.f(), .45f, .5f);
            }
            case ChosoNet.POCA -> punhado(14, p, CIMA, t, 5, .7f, .045f, .4f, .03f, 1.2f);
            default -> punhado(18, p, new Vector3f(d).add(0, .3f, 0), t, 5, .8f, .05f, .2f, .03f, 1.3f);
        }
    }

    @Override
    float fim() {
        float f = ultima;
        for (Poca p : pocas.values()) {
            f = Math.max(f, p.some + p.leva);
        }
        return f;
    }

    @Override
    void quadro(double agora) {
        pocas.values().removeIf(p -> t > p.some + p.leva);
    }

    @Override
    void sangue() {
        for (Poca p : pocas.values()) {
            float q = t - p.t, s = su((t - p.some) / p.leva);
            // the ground under it may be gone by now: it goes down with it
            if (t > p.olhou) {
                p.olhou = t + .15f;
                p.cai = chao(p.p.x, p.p.z, p.p.y + .1f, 6);
            }
            if (p.cai < p.p.y - .1f) {
                p.p.y = Math.max(p.cai + .02f, p.p.y - 9 * dt);
            }
            poe(p.u, "uP", p.p);
            p.u.set("uF", p.raio * (1 - exp(-q * 9)) * (1 - s), .25f * su(q / 9), p.sem, exp(-q * 4) + (p.leva < .5f ? s : 0));
            poca.desenha(this, null, p.u);
        }
        soltos(garras.l);
    }

    @Override
    void livra() {
        super.livra();
        poca.livra();
    }
}
