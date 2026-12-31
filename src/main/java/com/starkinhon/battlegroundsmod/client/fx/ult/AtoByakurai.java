// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Raio;

import net.minecraft.world.phys.Vec3;

// B, Byakurai: a straight thin lance out of his finger, white inside and blue at its edge, with lightning wound round it.
final class AtoByakurai extends AtoByakuya {
    private static final float SAI = .15f, BATE = .2f;

    private final boolean pega;
    private final Vector3f para, fim = new Vector3f(), de = new Vector3f(), d = new Vector3f(0, 0, 1);
    private final Raio raio;
    private boolean saiu, bateu;

    // pega: it has a body to go through
    AtoByakurai(int dono, Vec3 pos, int alvo, double agora) {
        super(BYAKURAI, dono, pos, null, 3, .4f, 0, true, agora, KIDO);
        pega = alvo > 0;
        para = rel(pos);
        raio = new Raio(r, n(9));
        rumoDe(entidade());
    }

    @Override
    float fim() {
        return INI + BATE + 1.1f;
    }

    @Override
    boolean quieto() {
        return q() > .95f;
    }

    @Override
    void quadro(double agora) {
        float q = q(), w = q - BATE;
        if (w < .15f) {
            de.set(palma());
            d.set(para).sub(de);
            if (d.lengthSquared() < .01f) {
                d.set(rx, 0, rz);
            }
            d.normalize();
            de.add(new Vector3f(d).mul(.12f));
            fim.set(d).mul(pega ? 6 : .2f).add(para);
        }
        if (!saiu && q >= SAI) {
            saiu = true;
            flores.add(new Flor(new Vector3f(de), olhos ? .45f : .85f, t - .001f, .34f, 1, .2f));
        }
        if (!bateu && w >= 0) {
            bateu = true;
            flores.add(new Flor(new Vector3f(d).mul(pega ? .35f : -.1f).add(para), pega ? 1.7f : 1.1f, t - .001f, .40f, 1, .3f));
            Vector3f x = new Vector3f(Math.abs(d.y) > .93f ? 1 : 0, Math.abs(d.y) > .93f ? 0 : 1, 0).cross(d).normalize(), y = new Vector3f(d).cross(x);
            float s = pega ? 1 : -.6f;
            Vector3f p = new Vector3f(d).mul(.2f * s).add(para);
            for (int i = n(26); i > 0; i--) {
                double a = r.d() * 6.2832, k = .25 + .75 * r.d(), l = 1 + 2.2 * r.d();
                rastros.um(t, p, new Vector3f(d).mul((float) l * s).add(new Vector3f(x).mul((float) (Math.cos(a) * k * l * .7))).add(new Vector3f(y).mul((float) (Math.sin(a) * k * l * .7))).add(p), t + .03f * r.f(), .018f + .022f * r.f());
            }
            treme(para, .05f);
        }
        dobra(para, 2.6f, .4f, w, .18f);
        luz(w > 0 ? new Vector3f(d).mul(-.5f).add(para) : de, .3f, 6, w > 0 ? .6f * exp(-w * 6) : q > SAI ? .4f : 0);
        v.set("uVento", .5f * exp(-Math.max(w, 0) * 3));
    }

    @Override
    void veus() {
        float q = q(), w = q - BATE;
        if (q > SAI && w < .6f) {
            raio.desenha(this, t, de, fim, cl((q - SAI) / .05f, 0, 1) * 1.01f, .9f * (float) Math.pow(cl((w - .12f) / .5f, 0, 1), 1.6), 1 - cl((w - .05f) / .55f, 0, 1), (1 + 1.5f * exp(-Math.max(w, 0) * 14)) * (olhos ? .7f : 1));
        }
    }

    @Override
    void livra() {
        super.livra();
        raio.livra();
    }
}
