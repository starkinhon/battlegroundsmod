// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Buda de Mil Mãos (Shift+V): the statue tears itself out of the ground among roots and a wall of dust, light opens behind its fan of
// arms, hands rain down, and the palm from the top blows the painted sky open. The statue is HsBuddha's, drawn before the scene so
// that its light falls on it. The page's zero is where he called it.
final class AtoBuda extends AtoHashirama {
    private static final float NASCE = INICIO + 1, SOBE = 3.2f, EE = 2.52f, BZ = -18.2f;
    private final Sorte r = new Sorte(88);
    private final List<Mao> maos = new ArrayList<>();
    private float nasceu = -1, volta = -1, abriu = -99;
    private Vector3f topo = v3(0, 0, 40);

    // a hand on its way: where it lands and when its warning began
    private record Mao(Vector3f p, float t, boolean big, int i) {
        float bate() {
            return t + (big ? 1.86f : .9f);
        }
    }

    AtoBuda(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_BUDDHA, dono, onde, dir, agora, INICIO);
        bloom = .2f;
        v.set("uAmb", .74f, .64f, .52f).set("uFogE", .44f, .30f, .20f).set("uDes", .12f).set("uRim", .2f).set("uFog", 190, 330).set("uCorL2", 1, .80f, .48f);
        ceu(new float[] {.60f, .38f, .24f}, new float[] {.19f, .115f, .13f}, new float[] {.155f, .09f, .10f}, new float[] {.74f, .46f, .27f}, .55f);
        Sopros s = temporaria(new Sopros(this, pal, 5, .8f, 6));
        for (int i = 0; i < 26; i++) {
            float a = r.f() * 6.28f, R = 3 + 4 * r.f(), y = .3f + 2.4f * r.f(), g = 1.5f;
            s.mais(v3(cos(a) * R, y * .3f, sin(a) * R), v3(cos(a + g) * R * .6f, y + 1, sin(a + g) * R * .6f), v3(cos(a + g * 1.8f) * .5f, 1 + y * .3f, sin(a + g * 1.8f) * .5f), INICIO + .05f + .4f * r.f(), .55f + .3f * r.f(), .7f, .06f + .09f * r.f(), 0, 0);
        }
        Folhas f = temporaria(new Folhas(this, pal, 7));
        for (int i = 0; i < 60; i++) {
            float a = r.f() * 6.28f, R = 1.5f + 4 * r.f();
            f.mais(cos(a) * R, .2f + r.f(), sin(a) * R, -sin(a) * 4, 4 + 5 * r.f(), cos(a) * 4, INICIO + .1f + .5f * r.f(), 3, .10f + .08f * r.f(), 0, false);
        }
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        if (kind == HsNet.SLAM) {
            float t = agora(agora);
            Mao m = new Mao(pal.local(pos), t, a > .5f, (int) b);
            maos.add(m);
            if (m.big) {
                topo = m.p;
                abriu = m.bate();
            }
            Lascas l = temporaria(new Lascas(this, pal, 21 + m.i % 9, HashiramaPecas.TERRA, 22));
            float L = m.big ? 24 : 7, w = m.big ? 1 : .5f;
            for (int i = 0; i < n(m.big ? 420 : 46); i++) {
                float an = r.f() * 6.28f, q = L * (.25f + .3f * r.f());
                l.mais(m.p.x + cos(an) * q, m.p.y + .2f, m.p.z + sin(an) * q, cos(an) * (8 + 30 * r.f()) * w, (9 + 27 * r.f()) * w * 1.15f, sin(an) * (8 + 30 * r.f()) * w, m.bate() + .03f * r.f(), 3 + r.f(), (m.big ? .3f : .16f) + (m.big ? 1.6f : .7f) * r.f() * r.f(), m.p.y);
            }
        } else if (kind == HsNet.BUDDHA && a == 0) {
            // the page's zero goes where the server drew the statue from
            pal = new SaitamaPecas.Palco(this, pos, dir.x, dir.z);
            marco(agora, NASCE);
            nasceu = t;
            Vector3f h = pal.no(0, 58, -60), m = pal.no(0, 0, -20);
            v.set("uHaP", h.x, h.y, h.z).set("uMc", m.x, m.z);
            nasce();
        } else if (kind == HsNet.BUDDHA && a == 2 && volta < 0) {
            volta = agora(agora);
            Lascas l = temporaria(new Lascas(this, pal, 22, HashiramaPecas.LENHA, 16));
            for (int i = 0; i < n(300); i++) {
                float an = r.f() * 6.28f, q = 48 * (float) Math.sqrt(r.f()), y = 6 + 80 * r.f();
                l.mais(cos(an) * q, y, BZ + sin(an) * 12, (r.f() - .5f) * 6, 2 * r.f(), (r.f() - .5f) * 6, t + 1.3f * r.f() * (1 - y / 180), 3, .2f + .7f * r.f(), 0);
            }
        }
    }

    private void nasce() {
        List<Galho> G = new ArrayList<>();
        for (int i = 0; i < 22; i++) {
            float a = i / 22f * 6.283f + (r.f() - .5f) * .25f, R0 = 12 + 3 * r.f(), LR = 12 + 16 * r.f(), sg = (r.f() - .5f) * 1.1f;
            if (sin(a) > .93f) {
                continue;
            }
            Vector3f[] p = new Vector3f[7];
            for (int k = 0; k <= 6; k++) {
                float u = k / 6f, d = R0 + LR * u, an = a + sg * u * u;
                p[k] = v3(cos(an) * d, k == 0 ? -7 : k == 6 ? -3 : .6f + (3 + 4 * r.f()) * sin(u * 3) * (1 - .4f * u), BZ + sin(an) * d);
            }
            float g = 1.5f + 1.5f * r.f();
            G.add(new Galho(NASCE + .15f + .9f * r.f(), 17 + 8 * r.f(), u -> g * (1 - .7f * u), p).n(16).passo(.9f).gomos(5).torce(.09f).ponta(5));
        }
        madeira(G, 5);
        Lascas l = temporaria(new Lascas(this, pal, 21, HashiramaPecas.TERRA, 22));
        for (int i = 0; i < n(420); i++) {
            float a = r.f() * 6.28f, q = 8 + 10 * r.f();
            l.mais(cos(a) * q, 0, BZ + sin(a) * q, cos(a) * (4 + 14 * r.f()), 9 + 20 * r.f(), sin(a) * (4 + 14 * r.f()), NASCE + (r.f() < .5f ? .05f * r.f() : 1.6f * r.f()), 3.4f + r.f(), .25f + 1.5f * r.f() * r.f(), 0);
        }
        Lascas c = temporaria(new Lascas(this, pal, 22, HashiramaPecas.LENHA, 16));
        for (int i = 0; i < n(260); i++) {
            float te = .3f + 3 * r.f(), h = 27 * (1 - pow(1 - Math.min(1, te / SOBE), 3)), y = Math.max(1, (h - 27 + 40 * r.f()) * EE), a = (float) Math.PI * (.5f + 1.1f * (r.f() - .5f)), q = 14 + 20 * r.f();
            c.mais(cos(a) * q, Math.min(y, 80), BZ + sin(a) * q * .7f, (r.f() - .5f) * 5, 1 + 2 * r.f(), 2 + 4 * r.f(), NASCE + te, 4, .25f + .8f * r.f() * r.f(), 0);
        }
        Folhas f = temporaria(new Folhas(this, pal, 8));
        for (int i = 0; i < n(160); i++) {
            float a = r.f() * 6.28f, R = 60 * (float) Math.sqrt(r.f());
            f.mais(cos(a) * R, 14 + 46 * r.f(), 20 + sin(a) * R, (r.f() - .5f) * 3, 0, 2 + 2 * r.f(), NASCE + 1.8f + 8 * r.f(), 6 + 3 * r.f(), .16f + .14f * r.f(), 0, false);
        }
    }

    @Override
    void quadro(double agora) {
        float s = nasceu < 0 ? -1 : t - nasceu, b = t - abriu, v0 = volta < 0 ? -1 : t - volta, so = su(v0 / 1.6f);
        some = su((v0 - .2f) / 1.6f);
        maos.removeIf(m -> t > m.bate() + 6);
        List<Nuvem> l = new ArrayList<>();
        Mao perto = null;
        float warn = 0;
        for (int i = maos.size() - 1; i >= 0; i--) {
            Mao m = maos.get(i);
            float q = t - m.bate();
            if (m.big) {
                l.add(0, new Nuvem(m.p.x, m.p.y + 15, m.p.z, q, 1.3f, 5 + 66 * (1 - exp(-q * 2.2f)), 5, 3.4f, false, .5f, .2f, 44));
                l.add(0, new Nuvem(m.p, q, 5.6f, 6 + 38 * (1 - exp(-q * 1.7f)), 8 + 7 * (1 - exp(-q * 1.5f)), 13 + 17 * (1 - exp(-q * 1.8f)), false, 1.2f, 1.1f, 31));
                warn = Math.max(warn, su(t - m.t) * (1 - su((q - .1f) / .8f)));
            } else {
                l.add(new Nuvem(m.p, q, 2.2f, 2 + 9 * (1 - exp(-q * 4)), 3.6f, 5.5f, false, .9f, .8f, m.i % 12 * 5));
            }
            if (q < .1f && q > -2) {
                perto = m;
            }
        }
        l.add(new Nuvem(0, 0, BZ, s, 6.4f, 12 + 24 * (1 - exp(-s * 1.1f)), 7 + 5 * (1 - exp(-s)), 9 + 13 * (1 - exp(-s * 1.3f)), false, 1, 1, 2));
        HashiramaPecas.poeira(this, l, 28);
        float f = su((tc - INICIO) / 1) * (1 - su((v0 - .7f) / 1.3f));
        // the palm from the top blows the sky open from where it lands; it closes again before the next one
        float fecho = b > 0 ? su((b - 5) / 2.5f) : 1, k = b / 2.6f;
        if (b > 0 && fecho < .5f) {
            Vector3f m = pal.no(topo.x, 0, topo.z);
            v.set("uMc", m.x, m.z);
            fecha(f * (1 - 2 * fecho), t, 26 + 260 * (1 - pow(1 - Math.min(1, k), 2)), .55f);
        } else {
            Vector3f m = pal.no(0, 0, -20);
            v.set("uMc", m.x, m.z);
            fecha(b > 0 ? f * (2 * fecho - 1) : f, t, 0, .55f);
        }
        v.set("uHa", su((s - 1.4f) / 1.6f) * f * mx(1, .55f, warn) * cc);
        escuro(mx(.55f, .74f, warn) * f);
        v.set("uCorL", 1, .86f, .56f);
        if (b > 0 && b < 3) {
            luz(topo.x, topo.y + 14, topo.z, 4, 44, exp(-b * 3.4f));
        } else {
            luz(0, 1.4f, 0, .5f, 6, .8f * su((t - INICIO - .2f) / .4f) * (1 - su(s / .4f)));
        }
        // the light behind the fan
        Vector3f h = pal.no(0, 74, BZ - 34);
        v.set("uBola2", h.x, h.y, h.z).set("uAlc2", 60).set("uLuz2", .55f * su((s - 1.6f) / 1.4f) * (1 - so) * cc);
        if (perto != null) {
            float q = (t - perto.t) / (perto.big ? 1.6f : .75f);
            Vector3f p = pal.no(perto.p.x, perto.p.y + 60, perto.p.z);
            v.set("uSomb", p.x, p.y, p.z, (perto.big ? 15 : 4.6f) * (1.35f - .35f * su(q))).set("uSombD", 0, -1, 0).set("uSombF", (perto.big ? .95f : .8f) * su(q * 1.2f) * cc);
        } else {
            v.set("uSombF", 0);
        }
        v.set("uVento", b > 0 && b < 6 ? 3 * exp(-b) : s > 0 ? 1.8f * exp(-s * .8f) : 0);
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {.86f, .58f, .34f};
    }

    @Override
    float fim() {
        return volta >= 0 ? volta + 2.1f : nasceu >= 0 ? falou + 16 : INICIO + 2.6f;
    }
}
