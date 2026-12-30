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

// Shift+C: Pulo. A thin trail of steam along the arc of the jump; where he lands the wave runs under the ground lifting it, and
// only then the whole ring goes up in tongues of earth.
final class AtoPulo extends AtoSaitama {
    private static final float T0 = INICIO + .25f, ZC = 22;

    // the page's times of the fist in the ground and of the blow-up, once the server said so
    private float tl = 99, te = 99;
    private final Sorte r = new Sorte(17);
    private final Sopros ar = peca(new Sopros(this, null, 9, .75f, 22));
    private final Cacos terra = peca(new Cacos(this, null, 5));
    private final Estalos luzes = peca(new Estalos(this, null, 51));
    private Vec3 meio;
    private boolean assentou;

    // from: where he stands; land: where he comes down, in landAt ticks since the key
    AtoPulo(int id, Vec3 from, Vec3 land, int landAt, double agora) {
        super("sa_pulo", "opm.pulo", id, land, agora, INICIO);
        meio = from;
        v.set("uCorL", 1, .93f, .8f);
        Vec3 d = land.subtract(from);
        double dist = Math.hypot(d.x, d.z);
        rumo(d.x, d.z);
        float voo = Math.max(.2f, (landAt - 5) / 20f), alto = (float) Math.min(7.5, 1.6 + .2 * dist);
        Vector3f p0 = rel(from), p1 = rel(land);
        // few long strands that follow the jump
        for (int i = 0; i < 26; i++) {
            float k0 = .02f + .8f * r.f(), k1 = Math.min(1, k0 + .22f + .2f * r.f());
            Vector3f a = arco(p0, p1, alto, k0), b = arco(p0, p1, alto, k1), m = arco(p0, p1, alto, (k0 + k1) / 2).mul(2).sub(new Vector3f(a).add(b).mul(.5f));
            float x = (r.f() - .5f) * 1.1f, y = .7f + (r.f() - .5f) * 1.2f;
            Vector3f o = v3(x * rz, y, -x * rx);
            ar.mais(a.add(o), m.add(o), b.add(o), T0 + k0 * voo, .45f + .3f * r.f(), .9f, .07f + .13f * r.f(), 0, 2 * r.f());
        }
        if (!pisa(from, 1.6)) {
            return;
        }
        for (int i = 0; i < 18; i++) {
            float a = r.f() * VOLTA, c = cos(a), q = sin(a);
            ar.mais(v3(c * .5f, .1f, q * .5f).add(p0), v3(c * 1.9f, .2f, q * 1.9f).add(p0), v3(c * 2.7f, .9f + r.f(), q * 2.7f).add(p0), T0, .3f + .2f * r.f(), .8f, .16f + .12f * r.f(), 1, 0);
        }
        for (int i = 0; i < Cacos.quantos(60); i++) {
            float a = r.f() * VOLTA, s = 2 + 4 * r.f();
            terra.mais(p0.x + cos(a) * .6f * r.f(), 0, p0.z + sin(a) * .6f * r.f(), v3(cos(a) * s, 2 + 5 * r.f(), sin(a) * s), T0 + .02f * r.f(), 1.2f + .5f * r.f(), .05f + .12f * r.f() * r.f());
        }
        luzes.mais(v3(0, .1f, 0).add(p0), T0, .12f, 1.5f, 18, v3(0, 1, 0), .9f);
    }

    private static Vector3f arco(Vector3f a, Vector3f b, float alto, float k) {
        return new Vector3f(a).lerp(b, k).add(0, 4 * alto * k * (1 - k), 0);
    }

    @Override
    boolean minha(String s) {
        return s.startsWith("opm.pulo");
    }

    @Override
    boolean cobre(String s) {
        return s.startsWith("opm.pulo");
    }

    // The fist in the ground.
    void cai(Vec3 onde, Vec3 dir) {
        if (tl < 99) {
            return;
        }
        meio = onde;
        tl = p();
        palco = new Palco(this, noChao(onde).subtract(dir.x * ZC, 0, dir.z * ZC), dir.x, dir.z);
        Vector3f c = rel(noChao(onde));
        onda(c, 4, 18);
        luzes.mais(v3(0, .3f, 0).add(c), tl, .3f, 3.4f, 42, v3(0, 1, 0), .45f);
        for (int i = 0; i < Cacos.quantos(150); i++) {
            float a = r.f() * VOLTA, q = 3.4f * raiz(r.d()), s = 3 + 8 * r.f();
            terra.mais(c.x + cos(a) * q, 0, c.z + sin(a) * q, v3(cos(a) * s, 5 + 9 * r.f(), sin(a) * s), tl + .03f * r.f(), 1.8f + .8f * r.f(), .07f + .22f * r.f() * r.f());
        }
    }

    // The cracked ground blows up.
    void estoura() {
        if (te < 99 || tl > 98) {
            return;
        }
        te = p();
        Vector3f c = palco.no(0, 0, ZC);
        for (int i = 0; i < Cacos.quantos(340); i++) {
            float a = r.f() * VOLTA, q = 14.6f + 3 * r.f(), s = 1 + 6 * r.f();
            terra.mais(c.x + cos(a) * q, 0, c.z + sin(a) * q, v3(cos(a) * s, 6 + 11 * r.f(), sin(a) * s), te + .07f * r.f(), 2 + .9f * r.f(), .08f + .3f * r.f() * r.f());
        }
    }

    @Override
    float fim() {
        return (te < 99 ? te + 3 : tl < 99 ? tl + 3.5f : T0 + 3) + ANTES;
    }

    @Override
    void quadro(double agora) {
        float p = p(), q = p - tl, w = p - te, frente = 2 + 16 * cl(q / .4f, 0, 1);
        if (!assentou && w > .2f) {
            assentou = true;
            terra.assenta();
        }
        volLiga = false;
        if (q > 0 && w < 2.3f) {
            volume(w > 0 ? 44 : 26, 0, 2, ZC, w > 0 ? 28 : 11, -3.4f);
            v.set("uCr", frente, q, w > 0 ? w : -1, 0);
        }
        luz(q > 0 ? palco.no(0, 1.2f, ZC) : new Vector3f(), 1, 8, 1.1f * Math.max(q > 0 ? exp(-q * 7) : 0, w > 0 ? .5f * exp(-w * 6) : 0));
        v.set("uVento", q > 0 ? 1.8f * exp(-q * 1.4f) : 0);
        onda(frente, q > 0 && q < .7f ? .9f * (1 - su((q - .35f) / .3f)) : 0, 1.7f);
    }

    @Override
    Vec3 centro() {
        return meio;
    }

    @Override
    void camera(Lente c, float k) {
        float p = p(), q = p - tl, b = q > 0 ? su(q / .12f) * (1 - lento((q - 1.85f) / 1.1f)) * k : 0, voa = su((p - T0) / .4f) * (q > 0 ? 1 - su(q / .2f) : 1) * k;
        c.d = 4 + 1.6f * voa + 7 * b;
        c.lado = .95f + .6f * b;
        c.alto = .15f + .4f * voa + 4.8f * b;
        c.fov = 70 + 6 * b;
    }
}
