// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Três Dragões de Madeira (V): each digs with its back out, bursts from a crater, climbs in a spiral, roars and dives, under a dark
// green sky. The dragons are HsDragon's, drawn before the scene so that its light falls on them.
final class AtoDragoes extends AtoHashirama {
    private static final float CAVA = INICIO + .45f;
    private final Sorte r = new Sorte(64);
    private final Dragao[] ds = new Dragao[3];
    private final Folhas folhas;
    private int ultimo = -1;

    private static final class Dragao {
        Vector3f de, sa, c;
        float t0 = -1, cava, t1 = -1, tc = -1;
    }

    AtoDragoes(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_DRAGONS, dono, onde, dir, agora, INICIO);
        bloom = .22f;
        v.set("uAmb", .48f, .60f, .57f).set("uFogE", .10f, .19f, .18f).set("uDes", .22f).set("uRim", .25f).set("uFog", 150, 270).set("uCorL", 1, .93f, .70f);
        ceu(new float[] {.16f, .30f, .28f}, new float[] {.035f, .10f, .11f}, new float[] {.045f, .10f, .10f}, new float[] {.34f, .50f, .44f}, 1);
        v.set("uMc", pe.x + rx * 46, pe.z + rz * 46);
        folhas = peca(new Folhas(this, pal, 3));
        for (int i = 0; i < 3; i++) {
            ds[i] = new Dragao();
        }
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        int k = Math.floorMod((int) b, 3);
        Dragao d = ds[k];
        switch ((int) a % 10) {
            case 1 -> {
                if (k == 0) {
                    marco(agora, CAVA);
                } else {
                    agora(agora);
                }
                d.t0 = t;
                d.de = pal.local(pos);
                d.sa = pal.local(dir);
                Vector3f w = new Vector3f(d.sa).sub(d.de);
                d.cava = Math.max(.2f, w.length() / 45);
                w.y = 0;
                w.normalize();
                Lascas l = temporaria(new Lascas(this, pal, 12 + k, HashiramaPecas.TERRA, 22));
                for (int i = 0; i < n(170); i++) {
                    float u = r.f(), s = r.f() < .5f ? -1 : 1, q = 2 + 1.5f * r.f(), f = 3 + 8 * r.f(), g = 4 * r.f(), y = mx(d.de.y, d.sa.y, u);
                    l.mais(mx(d.de.x, d.sa.x, u) + w.z * s * q, y, mx(d.de.z, d.sa.z, u) - w.x * s * q, w.z * s * f + w.x * g, 7 + 11 * r.f(), -w.x * s * f + w.z * g, t + u * d.cava, 2.4f + r.f(), .16f + .7f * r.f() * r.f(), y);
                }
            }
            case 2 -> {
                d.t1 = agora(agora);
                d.sa = pal.local(pos);
                jato(d.sa, 220, 3, 5, 5, 14, 12, 24, t + .12f, .1f, 1.1f, 15 + k);
                for (int i = 0; i < 40; i++) {
                    float te = .3f + 2 * r.f(), e = 1 - pow(1 - Math.min(1, Math.max(te - .25f * r.f(), .1f)), 3), an = .8f + 5.2f * e + k, rr = 1 + 9 * e;
                    folhas.mais(d.sa.x + cos(an) * rr, Math.max(1, d.sa.y - 25 + 66 * e), d.sa.z + sin(an) * rr, (r.f() - .5f) * 7, 1 + 3 * r.f(), (r.f() - .5f) * 7, t + te, 4 + 2 * r.f(), .15f + .16f * r.f(), d.sa.y, false);
                }
            }
            case 3 -> {
                d.tc = agora(agora);
                d.c = pal.local(pos);
                ultimo = k;
                jato(d.c, 260, 2, 7, 9, 22, 10, 26, t, .05f, 1.2f, 18 + k);
                Lascas l = temporaria(new Lascas(this, pal, 13 + k, CASCA, 22));
                for (int i = 0; i < n(90); i++) {
                    float an = r.f() * 6.28f;
                    l.mais(d.c.x + cos(an) * 3, d.c.y + 2 + 3 * r.f(), d.c.z + sin(an) * 3, cos(an) * (6 + 16 * r.f()), 8 + 18 * r.f(), sin(an) * (6 + 16 * r.f()), t + .04f * r.f(), 3, .2f + .5f * r.f(), d.c.y);
                }
            }
            default -> {
            }
        }
    }

    private static final float[][] CASCA = {{.40f, .50f, .40f}, {.55f, .62f, .48f}, {.25f, .33f, .26f}};

    private void jato(Vector3f c, int n, float q0, float q1, float v0, float v1, float s0, float s1, float t0, float dt, float g, float sem) {
        Lascas l = temporaria(new Lascas(this, pal, sem, HashiramaPecas.TERRA, 22));
        for (int i = 0; i < n(n); i++) {
            float a = r.f() * 6.28f, q = q0 + q1 * r.f();
            l.mais(c.x + cos(a) * q, c.y, c.z + sin(a) * q, cos(a) * (v0 + v1 * r.f()), s0 + s1 * r.f(), sin(a) * (v0 + v1 * r.f()), t0 + dt * r.f(), 3.4f + r.f(), .2f + g * r.f() * r.f(), c.y);
        }
    }

    @Override
    void quadro(double agora) {
        List<Nuvem> a = new ArrayList<>(), b = new ArrayList<>(), c = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            Dragao d = ds[k];
            if (d.tc >= 0) {
                float q = t - d.tc;
                a.add(new Nuvem(d.c, q, 4.4f, 4 + 24 * (1 - exp(-q * 2.2f)), 7 + 3 * Math.min(q, 1), 10 + 9 * (1 - exp(-q * 2)), false, 1.1f, .8f, k * 9 + 4));
            }
            if (d.t1 >= 0) {
                float q = t - d.t1 - .1f;
                b.add(new Nuvem(d.sa, q, 3, 3 + 9 * (1 - exp(-q * 3)), 5.5f, 8 + 5 * (1 - exp(-q * 2)), true, .75f, .8f, k * 7 + 2));
            }
            if (d.t0 >= 0) {
                float q = t - d.t0;
                c.add(new Nuvem(new Vector3f(d.de).lerp(d.sa, Math.min(1, q / d.cava)), q, d.cava + .9f, 1.5f, 5, 5, true, .5f, .8f, k * 5));
            }
        }
        a.addAll(b);
        a.addAll(c);
        HashiramaPecas.poeira(this, a, 34);
        float f = su((tc - INICIO) / 1) * (1 - su((t - fim() + 1.4f) / 1.2f));
        fecha(f, t, 0, 1);
        escuro(.80f * f);
        if (ultimo >= 0) {
            Dragao d = ds[ultimo];
            luz(d.c.x, d.c.y + 7, d.c.z, 3, 26, .9f * exp(-(t - d.tc) * 4));
            v.set("uVento", 2 * exp(-(t - d.tc)));
        } else {
            v.set("uLuz", 0).set("uVento", 0);
        }
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {.30f, .52f, .44f};
    }

    @Override
    float fim() {
        return ds[0].t0 < 0 ? INICIO + 1.8f : ultimo >= 0 ? falou + 5.6f : falou + 9;
    }
}
