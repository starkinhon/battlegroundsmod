// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// Mundo das Árvores Floridas (Shift+Z): red buds come up on thick green roots under an orange evening sky, open petal by petal, and
// their pollen hangs over the clearing. Whoever falls asleep is woken by stakes. The page's zero is the middle of the clearing.
final class AtoFlores extends AtoHashirama {
    private static final float NASCE = INICIO + .4f, ABRE = NASCE + 1.3f, POLEN = NASCE + 2.3f, SECA = POLEN + 6.5f, FIM = SECA + 2.4f;
    private final Sorte r = new Sorte(459);
    private final Petalas petalas;
    private final Polen polen;
    private final Lascas lascas;
    private final Folhas soltas;
    private final List<Galhos> estacas = new ArrayList<>();
    private float bateu = -1;
    private Vector3f onde = v3(0, 0, 0);

    AtoFlores(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(HsNet.FLOWERS, dono, pos, dir, agora, NASCE);
        bloom = .18f;
        v.set("uAmb", 1.02f, .74f, .52f).set("uFogE", .95f, .60f, .32f).set("uDes", 0).set("uRim", .25f).set("uEsc", .2f).set("uFog", 130, 250).set("uCorL", 1, .72f, .34f);
        ceu(new float[] {.98f, .74f, .36f}, new float[] {.80f, .42f, .22f}, new float[] {.40f, .14f, .22f}, new float[] {.86f, .42f, .28f}, .8f);
        v.set("uMc", pe.x, pe.z);
        petalas = peca(new Petalas(this));
        polen = peca(new Polen(this));
        lascas = peca(new Lascas(this, pal, 81, HashiramaPecas.TERRA, 22));
        soltas = peca(new Folhas(this, pal, 82));
        List<Galho> G = new ArrayList<>(), B = new ArrayList<>();
        float pi = (float) Math.PI;
        float[][] lug = new float[9][];
        lug[0] = new float[] {0, 9.4f, 7.6f, 5.4f, .1f};
        for (int i = 0; i < 8; i++) {
            float a = pi / 2 + (i + 1) / 9f * 6.283f + (r.f() - .5f) * .22f, q = 5.2f + 2.6f * r.f();
            boolean frente = sin(a) < -.45f;
            lug[i + 1] = new float[] {cos(a) * q * (frente ? 1.25f : 1.05f), sin(a) * q, frente ? 1.9f + 1.2f * r.f() : 3 + 3.8f * r.f(), frente ? 2.7f + .5f * r.f() : 3.1f + 1.3f * r.f(), r.f()};
        }
        for (int i = 0; i < 9; i++) {
            flor(G, i, lug[i]);
        }
        for (int i = 0; i < 30; i++) {
            float a = r.f() * 6.28f, q = 2.6f + 9.5f * (float) Math.sqrt(r.f()), x = cos(a) * q, z = sin(a) * q, lr = 4 + 6 * r.f(), d = a + pi / 2 + (r.f() - .5f) * 2.2f, sg = (r.f() - .5f) * 1.8f;
            Vector3f[] p = new Vector3f[6];
            for (int k = 0; k <= 5; k++) {
                float u = k / 5f, px = x + cos(d + sg * u) * lr * u, pz = z + sin(d + sg * u) * lr * u;
                p[k] = v3(px, pal.chao(px, pz) + (k == 0 || k == 5 ? -1.2f : .08f + .85f * r.f() * sin(u * 3.1f)), pz);
            }
            float g = .22f + .34f * r.f();
            B.add(new Galho(NASCE + q * .035f + .1f * r.f(), 13, u -> g * (1.15f - .6f * u), p).n(9).passo(.4f).gomos(4).torce(.25f).nos(.15f).tipo(r.f() < .65f ? 2 : 0).ponta(1.6f));
        }
        madeira(G, 5);
        madeira(B, 9);
    }

    private void flor(List<Galho> G, int i, float[] l) {
        float x = l[0], z = l[1], L0 = l[3], a = (float) Math.atan2(z, x), t0 = NASCE + .05f + .28f * r.f(), h = l[2], piso = pal.chao(x, z), incl = i > 0 ? .30f + .25f * r.f() : .22f;
        Vector3f c = v3(x, h + piso, z), ax = v3(-cos(a) * sin(incl), cos(incl), -sin(a) * sin(incl)).add(0, 0, -.22f).normalize();
        Quaternionf qt = new Quaternionf().rotationTo(0, 1, 0, ax.x, ax.y, ax.z);
        float b = a + (r.f() - .5f) * 1.8f, R0 = 3.5f + 2.5f * r.f(), px = x + cos(b) * R0, pz = z + sin(b) * R0, fundo = pal.chao(px, pz), g = .16f * L0 + .1f;
        G.add(new Galho(t0, 17 + 5 * r.f(), u -> g * (1.55f - .95f * su(u * 1.2f)) + .16f * L0 * su((u - .9f) / .1f), v3(px, fundo - 1.6f, pz), v3(mx(px, x, .16f), mx(fundo, piso, .2f) + h * .42f + .6f, mx(pz, z, .16f)),
                v3(mx(px, x, .55f) + (r.f() - .5f), piso + h * .98f + .5f * r.f(), mx(pz, z, .55f)), mais(c, ax, -L0 * .42f).add(0, -.25f, 0), new Vector3f(c)).n(14).passo(.35f).torce(.24f).nos(.16f).tipo(2).ponta(2.2f));
        for (int k = 0; k < 3; k++) {
            Vector3f[] p = new Vector3f[8];
            float a0 = r.f() * 6;
            for (int j = 0; j <= 7; j++) {
                float u = j / 7f, an = a0 + u * 5;
                p[j] = v3(mx(px, x, u * .8f) + cos(an) * g * 1.5f, mx(fundo, piso, u) + h * .75f * sin(Math.min(u * 1.7f, 1.57f)) * (.7f + .3f * u) + sin(an) * g * 1.2f, mx(pz, z, u * .8f) + sin(an) * g);
            }
            G.add(new Galho(t0 + .06f, 15, u -> .16f * (1.2f - u), p).n(6).passo(.3f).gomos(3).torce(.3f).tipo((k & 1) == 1 ? 0 : 2).ponta(1));
        }
        float te = t0 + .42f + .1f * r.f(), ta = ABRE + .05f + .45f * r.f() * (i > 0 ? 1 : .2f);
        for (float[] m : new float[][] {{7, 0, 1}, {7, 1, .90f}, {5, 2, .74f}}) {
            for (int j = 0; j < m[0]; j++) {
                petalas.mais(c, te, qt, j / m[0] * 6.283f + m[1] * .52f + (r.f() - .5f) * .14f + l[4], m[1], L0 * m[2] * (.95f + .1f * r.f()), r.f(), ta + m[1] * .10f + .12f * r.f());
            }
        }
        for (int j = 0; j < 26; j++) {
            petalas.mais(c, te, qt, j * 2.4f + r.f() * .3f, 3, L0 * (.34f + .20f * r.f()), r.f(), ta + .35f + .15f * r.f());
        }
        for (int j = 0; j < 16; j++) {
            float an = r.f() * 6.28f;
            lascas.mais(px + cos(an) * .8f, fundo + .2f, pz + sin(an) * .8f, cos(an) * (2 + 5 * r.f()), 5 + 8 * r.f(), sin(an) * (2 + 5 * r.f()), t0 + .05f * r.f(), 2, .1f + .4f * r.f() * r.f(), fundo);
        }
        for (int j = 0; j < 9; j++) {
            Vector3f o = mais(c, ax, L0 * .6f).add((r.f() - .5f) * L0, 0, (r.f() - .5f) * L0);
            soltas.mais(o.x, o.y, o.z, (r.f() - .5f) * 5, 3 + 3 * r.f(), (r.f() - .5f) * 5, ta + .3f + 5.5f * r.f() * r.f(), 5, .16f + .13f * r.f(), piso, true);
        }
        for (int j = 0; j < 13; j++) {
            soltas.mais(c.x + (r.f() - .5f) * L0, c.y + r.f(), c.z + (r.f() - .5f) * L0, (r.f() - .5f) * 2, .5f, (r.f() - .5f) * 2, SECA + .1f + r.f(), 2.4f, .15f + .15f * r.f(), piso, true);
        }
        Vector3f o = mais(c, ax, L0 * .25f);
        for (int j = 0; j < n(95); j++) {
            polen.mais(o, Math.max(POLEN - .2f, ta + .5f) + 4.5f * r.f(), r);
        }
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
    }

    // The stakes under somebody who was asleep.
    boolean estaca(Vec3 pos, double agora) {
        if (cortado() || pos.distanceTo(pal.mundo(0, 0, 0)) > 14) {
            return false;
        }
        tempo(agora);
        float t = bateu = this.t;
        Vector3f o = onde = pal.local(pos);
        List<Galho> S = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            float an = i * .898f + r.f() * .3f, q = i > 0 ? 1.15f : 0, len = i > 0 ? 3.6f + 2.2f * r.f() : 5, inc = i > 0 ? .30f : .05f, g = i > 0 ? .36f : .5f;
            Vector3f d = v3(-cos(an) * sin(inc), cos(inc), -sin(an) * sin(inc)), p = v3(o.x + cos(an) * q, o.y - 1.6f, o.z + sin(an) * q);
            S.add(new Galho(t - .03f + .012f * i, 62, u -> g * pow(1 - pow(u, 1.5), .85) + .01f, p, mais(p, d, len * .6f).add((r.f() - .5f) * .3f, 0, (r.f() - .5f) * .3f), mais(p, d, len + 1.6f)).n(9).passo(.35f).gomos(4).torce(.2f).nos(.14f).tipo(i & 1).ponta(1.6f));
        }
        estacas.add(madeira(S, 11));
        Lascas l = peca(new Lascas(this, pal, 83 + estacas.size(), HashiramaPecas.LENHA, 22));
        for (int i = 0; i < 46; i++) {
            float an = r.f() * 6.28f;
            (i % 2 == 0 ? l : lascas).mais(o.x + cos(an), o.y + .2f, o.z + sin(an), cos(an) * (2 + 8 * r.f()), 6 + 10 * r.f(), sin(an) * (2 + 8 * r.f()), t, 2.2f, .08f + .3f * r.f(), o.y);
        }
        for (int i = 0; i < 40; i++) {
            float an = r.f() * 6.28f, q = 9 * (float) Math.sqrt(r.f());
            soltas.mais(cos(an) * q, 4 + 6 * r.f(), sin(an) * q, (r.f() - .5f) * 6, 2, (r.f() - .5f) * 6, t + .4f * r.f(), 4, .16f + .12f * r.f(), 0, true);
        }
        return true;
    }

    @Override
    void quadro(double agora) {
        float q = t - NASCE, h = bateu < 0 ? -1 : t - bateu, mu = su((t - SECA) / 1.7f), dou = su((t - POLEN + .2f) / .3f);
        some = su((t - SECA - .3f) / 1.5f);
        for (Galhos e : estacas) {
            e.some = su((t - SECA) / 1.5f);
        }
        float mc = cortado() ? Math.max(mu, th) : mu;
        petalas.u.set("uMurcha", Math.min(mc, 1)).set("uAc", .22f * su((t - POLEN + .5f) / .8f) * (1 - mu));
        petalas.some = mc >= .99f;
        polen.u.set("uFim", cortado() ? tc : SECA);
        poeira(34, new Nuvem(0, 0, 0, q, 2, 4 + 6 * (1 - exp(-q * 2)), 3.4f, 3 + 2 * (1 - exp(-q * 3)), false, .85f, .8f, 3),
                new Nuvem(onde, h, 1.6f, .8f + 3 * (1 - exp(-h * 4)), 1.8f, 2.6f, false, .8f, .8f, 13));
        v.set("uPt", mx(.9f, 1.35f, dou), mx(.88f, 1.10f, dou), mx(.76f, .62f, dou));
        float f = su((tc - NASCE + .1f) / 1.1f) * (1 - su((t - FIM + 1.3f) / 1.2f)), tp = su((t - POLEN) / 1.4f) * (1 - su((t - SECA) / 1.4f));
        fecha(f, t, 0, .8f);
        escuro(.42f * f);
        luz(0, 3.4f, 0, 2, 9, .34f * tp);
        v.set("uVento", q > 0 ? .5f + exp(-q) : 0);
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {1.05f, .62f, .30f};
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    void malhas() {
        super.malhas();
        petalas.desenha(t);
    }

    @Override
    void frente() {
        super.frente();
        polen.desenha("hs_polen", t, UltGl.ALFA);
    }

    // The petals, one by one: where their flower is and turned to, their place in it, and when they open.
    private static final class Petalas extends Peca {
        boolean some;

        Petalas(AtoFlores ato) {
            super(ato, ato.pal);
        }

        void mais(Vector3f onde, float t, Quaternionf q, float angulo, float camada, float L, float s, float abre) {
            int o = abre();
            SaitamaPecas.poe(a, o, q.x, q.y, q.z, q.w);
            SaitamaPecas.poe(b, o, angulo, camada, L, s);
            SaitamaPecas.poe(c, o, onde.x, onde.y, onde.z, t);
            SaitamaPecas.poe(d, o, abre, 0, 0, 0);
            vale(t, 60);
        }

        @Override
        Mesh forma() {
            return HashiramaPecas.plano(n(8), n(16));
        }

        @Override
        void liga(Mesh m) {
            m.each(3, 4, a).each(4, 4, b).each(5, 4, c).each(6, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {3, 4, 5, 6};
        }

        void desenha(float t) {
            if (!some) {
                desenha("hs_petala", t, UltGl.SOLIDA);
            }
        }
    }

    // Each grain leaves the heart of a flower, climbs, opens out and hangs in the air of the clearing.
    private static final class Polen extends Peca {
        Polen(AtoFlores ato) {
            super(ato, ato.pal);
        }

        void mais(Vector3f onde, float t, Sorte r) {
            int o = abre();
            SaitamaPecas.poe(a, o, onde.x, onde.y, onde.z, t);
            SaitamaPecas.poe(b, o, r.f(), r.f(), r.f(), r.f());
            vale(t, 60);
        }

        @Override
        Mesh forma() {
            return UltGl.quad();
        }

        @Override
        void liga(Mesh m) {
            m.each(3, 4, a).each(4, 4, b);
        }

        @Override
        int[] lugares() {
            return new int[] {3, 4};
        }
    }
}
