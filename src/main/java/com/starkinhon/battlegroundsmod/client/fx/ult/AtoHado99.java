// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AizenDragao;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Hado 99, Goryutenmetsu (Shift+V in the evolved form, golpes/hado99.js): golden cracks run over the ground where the five
// dragons will land, they break out of it one after the other, roar and come down together, and what they leave is a braided
// column with its dust rolling out.
final class AtoHado99 extends AtoAizen {
    static final String SKILL = "aizen.hado99";
    private static final float INI = .4f, SAI = INI + 2, CHEGA = 2.4f, BUM = SAI + CHEGA, FIM = BUM + 6.4f, ZT = 50, RR = 32;
    private static final float[] COM = {0, .16f, .30f, .42f, .55f};
    private static final Vector3f ALVO = new Vector3f(0, 0, ZT);
    private static final Soma GIROU = new Soma(t -> t < BUM ? 0 : 7.5 * Math.exp(-(t - BUM) * .55) + .8, FIM);
    // one mesh for all five, made the first time and kept
    private static Mesh malha;
    private static AizenDragao.Malha feita;

    private final Espaco golpe = espaco();
    private final Brasas sai, brasa;
    private final Dragao[] dr = new Dragao[5];
    private final Vector3f c;
    private final float s;
    private final boolean chao;
    private Lascas pedras;

    AtoHado99(int dono, Vec3 pes, Vec3 alvo, float raio, double agora) {
        super("hado99", dono, pes, agora, INI);
        s = Math.max(8, raio) / RR;
        Vector3f e = rel(alvo);
        rumo(e.x - pe.x, e.z - pe.z);
        float y = chao(e);
        chao = !Float.isNaN(y);
        c = new Vector3f(e.x, chao ? y : e.y, e.z);
        poeEm(golpe, c, rx, rz, ZT, s);
        golpe.piso = chao ? 0 : -1000;
        bloom = .24f;
        v.set("uCorL", 1, .72f, .22f).set("uCorL2", .86f, .28f, 1).set("uR", 32 * s).set("uEsc", .5f).set("uRaso", c.y - .5f).set("uCeuT", 2);
        poe("uImp", c);
        vol.set("uEsq", 11).set("uPal", 4);
        AizenDragao.aquece();
        for (int i = 0; i < 5; i++) {
            dr[i] = new Dragao(i);
        }
        Sorte r = new Sorte(71);
        List<Brasa> l = new ArrayList<>(), f = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            for (int k = 0; k < 70; k++) {
                Vector3f d = Reiatsu.un(r);
                d.y = Math.abs(d.y) + .4f;
                Vector3f p = new Vector3f(dr[i].sp).add(d.x * 3, .3f, d.z * 3);
                l.add(new Brasa(p, d.mul(8 + 20 * r.f()), SAI + COM[i] + .12f * r.f(), .7f + 1.2f * r.f(), .08f + .24f * r.f() * r.f(), 1.5f));
            }
        }
        sai = new Brasas(this, golpe, l, -4, 3, 0, 4);
        for (int i = 0; i < 360; i++) {
            Vector3f d = Reiatsu.un(r);
            d.y = Math.abs(d.y) * 1.3f;
            Vector3f p = new Vector3f(ALVO).fma(6 + 14 * r.f(), d);
            f.add(new Brasa(p, d.mul(18 + 46 * r.f()), BUM + .02f + .5f * r.f() * r.f(), 1.6f + 3.4f * r.f(), .12f + .36f * r.f() * r.f(), 3));
        }
        brasa = new Brasas(this, golpe, f, .8f, 8, 0, 4);
        voam(7, 21, 190, .04f, golpe, BUM - .1f, BUM + 1.6f);
    }

    // One dragon: the line it follows, its thirty bones and the deep blue fire round it.
    private final class Dragao {
        private static final int NF = 34, N = 400;
        final int i;
        final float tam, len, boca, vel, l;
        final Vector3f sp, lado;
        private final Vector3f[] tab = new Vector3f[N + 1];
        private final float[] ossos = new float[30 * 16], linha = new float[NF * 4];
        private Matrix4f[] m;
        private Peca corpo;
        private final Peca manto;
        // how far its nose has gone
        float pv;

        Dragao(int i) {
            this.i = i;
            tam = 3.4f + 1.4f * r(1);
            len = 36 + 14 * r(2);
            boca = .45f + .25f * r(3);
            float a = Mth.PI / 2 + (i - 2) * 1.05f + (Reiatsu.ha(i * 3.3 + 3) - .5f) * .35f, rr = 28 + 8 * Reiatsu.ha(i * 5.1 + 4), h = 30 + 12 * Reiatsu.ha(i * 7.7 + 5);
            sp = new Vector3f(Mth.cos(a) * rr * 1.15f, 0, ZT - Mth.sin(a) * rr * .75f);
            Vector3f s = new Vector3f(sp).sub(ALVO).normalize(), pe = new Vector3f(-s.z, 0, s.x).mul(r(4) > .5f ? 1 : -1);
            l = curva(new Vector3f[] {alto(sp, -12), alto(sp, 4), alto(new Vector3f(sp).fma(4, s).fma(6, pe), h * .75f), alto(new Vector3f(sp).lerp(ALVO, .35f).fma(8, pe), h),
                    alto(new Vector3f(sp).lerp(ALVO, .75f).fma(3, pe), h * .7f), new Vector3f(0, 1.5f, ZT), new Vector3f(0, -12, ZT)});
            lado = new Vector3f(0, 1, 0).cross(new Vector3f(s).negate()).normalize();
            vel = (l * .86f + 1.5f) / (CHEGA - COM[i]);
            manto = bota("aizen_manto", Reiatsu.tubo(Reiatsu.leve() ? 70 : 120, Reiatsu.leve() ? 10 : 14), 0, UltGl.FUNDO, 5, golpe);
            manto.u.set("uPal", 4).set("uL", linha);
        }

        private float r(double k) {
            return Reiatsu.ha(101 + i * 17 + k * 3.7);
        }

        private static Vector3f alto(Vector3f p, float y) {
            return new Vector3f(p.x, y, p.z);
        }

        // The smooth line through the points, cut in even steps; gives how long it is.
        private float curva(Vector3f[] p) {
            int d = 500;
            float[] soma = new float[d + 1];
            Vector3f antes = ponto(p, 0);
            for (int k = 1; k <= d; k++) {
                Vector3f q = ponto(p, k / (float) d);
                soma[k] = soma[k - 1] + q.distance(antes);
                antes = q;
            }
            for (int k = 0, j = 0; k <= N; k++) {
                float quer = soma[d] * k / N;
                while (j < d - 1 && soma[j + 1] < quer) {
                    j++;
                }
                float vao = soma[j + 1] - soma[j];
                tab[k] = ponto(p, (j + (vao <= 0 ? 0 : cl((quer - soma[j]) / vao, 0, 1))) / d);
            }
            return soma[d];
        }

        // centripetal Catmull-Rom, open at both ends
        private static Vector3f ponto(Vector3f[] q, float t) {
            int n = q.length, i = Math.min(n - 2, (int) Math.floor((n - 1) * t));
            float w = (n - 1) * t - i;
            Vector3f a = i > 0 ? q[i - 1] : new Vector3f(q[0]).mul(2).sub(q[1]), b = q[i], c = q[i + 1], d = i + 2 < n ? q[i + 2] : new Vector3f(q[n - 1]).mul(2).sub(q[n - 2]);
            float d0 = (float) Math.sqrt(a.distance(b)), d1 = (float) Math.sqrt(b.distance(c)), d2 = (float) Math.sqrt(c.distance(d));
            d1 = d1 < 1e-4f ? 1 : d1;
            d0 = d0 < 1e-4f ? d1 : d0;
            d2 = d2 < 1e-4f ? d1 : d2;
            return new Vector3f(eixo(a.x, b.x, c.x, d.x, d0, d1, d2, w), eixo(a.y, b.y, c.y, d.y, d0, d1, d2, w), eixo(a.z, b.z, c.z, d.z, d0, d1, d2, w));
        }

        private static float eixo(float a, float b, float c, float d, float d0, float d1, float d2, float w) {
            float t1 = ((b - a) / d0 - (c - a) / (d0 + d1) + (c - b) / d1) * d1, t2 = ((c - b) / d1 - (d - b) / (d1 + d2) + (d - c) / d2) * d1;
            return b + w * (t1 + w * (-3 * b + 3 * c - 2 * t1 - t2 + w * (2 * b - 2 * c + t1 + t2)));
        }

        // Where the line goes by, d blocks behind its nose.
        Vector3f em(float d, float frente, float t, float urra, float desce) {
            float D = frente - d, k = cl(D / l, 0, 1) * N;
            int j = Math.min(N - 1, (int) k);
            Vector3f p = new Vector3f(tab[j]).lerp(tab[j + 1], k - j);
            p.y += D < 0 ? D : D > l ? l - D : 0;
            float s = d / len, w = Mth.sin(s * 11 - t * 5 + i * 17) * .32f * tam * su(s * 4) * (1 + .5f * urra - .55f * desce);
            return p.add(w * .7f, 0, w * .7f * Mth.cos(i * 17));
        }

        boolean ve() {
            return manto.ve;
        }

        void anda(float t) {
            float q = t - SAI - COM[i], t0 = CHEGA - COM[i];
            boolean ve = q > -.05f && t < BUM + .75f && corta > .01f;
            manto.ve = ve;
            if (corpo == null && feita != null) {
                corpo = bota("aizen_dragao", malha, 0, UltGl.SOLIDA, 6, golpe);
                corpo.fica = true;
                corpo.u.set("uPal", 4).set("uO", ossos);
                m = new Matrix4f[feita.ossos().size()];
            }
            if (corpo != null) {
                corpo.ve = ve;
            }
            if (!ve) {
                return;
            }
            float k = cl(q / t0, 0, 1), urra = su((k - .26f) / .12f) * (1 - su((k - .62f) / .14f)), desce = su((k - .66f) / .2f), pas = Math.max(0, t - BUM);
            float fr = pv = (q + .10f * Mth.sin(k * 2 * Mth.PI) * t0) * vel - 1.5f + pas * 10;
            for (int j = 0; j < NF; j++) {
                Vector3f p = em(-tam * .5f + len * .92f * j / (NF - 1), fr, t, urra, desce);
                linha[j * 4] = p.x;
                linha[j * 4 + 1] = p.y;
                linha[j * 4 + 2] = p.z;
                linha[j * 4 + 3] = tam * .98f;
            }
            float some = Math.max(su(pas / .7f), 1 - corta);
            manto.u.set("uD", i, t, urra, some);
            if (corpo == null) {
                return;
            }
            corpo.u.set("uD", i, t, urra, some);
            List<AizenDragao.Osso> os = feita.ossos();
            Vector3f x = new Vector3f(lado);
            // the head first, then down the spine: each one keeps the turn of the one before
            for (int j = -1; j < 17; j++) {
                int qual = j < 0 ? 1 : 5 + j;
                m[qual] = junta(os.get(qual), j < 0 ? .2f : .35f + j * .65f, x, fr, t, urra, desce);
            }
            float a = i * 17;
            for (int j = 0; j < m.length; j++) {
                AizenDragao.Osso o = os.get(j);
                if (j != 1 && (j < 5 || j > 21)) {
                    Quaternionf g = new Quaternionf();
                    switch (o.nome()) {
                        case "jaw" -> g.rotationX(boca * (.55f + .1f * Mth.sin(t * 5 + a)) + (.62f + .04f * Mth.sin(t * 46 + a)) * urra + .34f * desce);
                        case "bE" -> g.rotationZYX(Mth.sin(t * 6.1f) * .12f, Mth.sin(t * 4.1f + a) * .2f, Mth.sin(t * 5.3f) * .14f);
                        case "bD" -> g.rotationZYX(Mth.sin(t * 5.7f + 1) * .12f, Mth.sin(t * 4.4f + a + 2) * .2f, Mth.sin(t * 4.7f + 1) * .14f);
                        default -> {
                        }
                    }
                    Matrix4f n = new Matrix4f().translation(o.x(), o.y(), o.z()).rotate(g).translate(-o.x(), -o.y(), -o.z());
                    m[j] = o.pai() >= 0 ? new Matrix4f(m[o.pai()]).mul(n) : n;
                }
                m[j].get(ossos, j * 16);
            }
        }

        private Matrix4f junta(AizenDragao.Osso o, float d, Vector3f x, float fr, float t, float urra, float desce) {
            Vector3f z = em(Math.max(d - .3f, -.4f) * tam, fr, t, urra, desce).sub(em((d + .3f) * tam, fr, t, urra, desce));
            if (z.lengthSquared() < 1e-6f) {
                z.set(0, 1, 0);
            }
            z.normalize();
            x.fma(-x.dot(z), z).normalize();
            Vector3f y = new Vector3f(z).cross(x), p = em(d * tam, fr, t, urra, desce);
            return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1).scale(tam).translate(-o.x(), -o.y(), -o.z());
        }
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        float x = p.x, z = p.z - ZT, q = (float) Math.hypot(x, z) + .1f;
        return new Vector3f(x / q * (12 + 22 * r.f()), 20 + 24 * r.f(), z / q * (12 + 22 * r.f()));
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(c);
    }

    @Override
    void quadro(double agora) {
        if (t < BUM && entidade() != null && !entidade().isAlive()) {
            corta(agora);
        }
        if (feita == null && (feita = AizenDragao.pega()) != null) {
            malha = new Mesh(feita.ix()).data(0, 3, feita.pos()).data(4, 4, feita.mascara()).data(5, 4, feita.osso()).data(6, 3, feita.nor());
        }
        for (Dragao d : dr) {
            d.anda(t);
        }
        float q = cortado() ? -1 : t - BUM, canto = su((t - INI) / 1.8f) * corta;
        sai.em(t);
        brasa.em(t);
        brasa.m.ve &= !cortado();
        if (q > 0 && q < 6.2f) {
            fumo(golpe, new Vector3f(0, 46, ZT), 84, 96);
            vol.set("uO", 0, -1, ZT, RR).set("uK", q, su((q - 1.1f) / 4.9f), GIROU.em(t), 0).set("uPiso", chao ? -14 : -1000);
        }
        v.set("uRacha", 60 * s * eo((tc - INI - .1f) / 1.8f, 2)).set("uRachaF", chao ? su((t - INI) / .3f) * (1 - su(q / .5f)) * corta : 0);
        if (q < 0) {
            v.set("uQ1", 1, .46f, .04f).set("uQ2", 1.22f, 1, .52f);
        } else {
            v.set("uQ1", .42f, .05f, .62f).set("uQ2", 1.1f, .62f, 1.15f);
        }
        luz(golpe, new Vector3f(0, 2.5f, ZT), 1, 26, q < 0 ? canto * (1 + .06f * Mth.sin(t * 13)) : 0);
        Vector3f p = dr[2].ve() && q < 0 ? dr[2].em(2, dr[2].pv, t, 0, 0) : new Vector3f(0, 16, ZT);
        p.y = Math.max(4, p.y);
        luz2(golpe, p, q > 0 ? 52 : 30, q > 0 ? 3 * exp(-q * .62f) * (1 + .05f * Mth.sin(t * 23)) : 1.1f * su((t - SAI) / .8f) * corta);
        v.set("uDark", .66f * canto * (1 - su((q - 1.8f) / 3))).set("uBrasa", q > 0 && chao ? exp(-q * .5f) : 0);
        if (q > 0 && q < .7f) {
            Tinta.dobra(mundo(golpe.fora(0, 6, ZT)), 56 * s, .9f * (1 - q / .7f), 2, eo(q / .7f, 2) * .95f);
        }
    }

    // While he recites, the stones round there leave the ground.
    @Override
    boolean blocos(Vec3 cam) {
        boolean voam = super.blocos(cam);
        if (!chao || t < INI || t > BUM + 1.2f && !cortado() || cortado() && th > 1.2f) {
            return voam;
        }
        if (pedras == null) {
            pedras = new Lascas(8, mundo(c), (int) ((Reiatsu.leve() ? 85 : 170) * mx(.5f, 1, s)), Math.max(14, 34 * s), INI + .5f);
        }
        pedras.desenha(cam, t, tc, cortado() ? th : t > BUM ? t - BUM : -1);
        return true;
    }

    @Override
    void camera(Lente l, float k) {
        float s0 = t - SAI, q = t - BUM, a = lento((s0 + .2f) / 1) * (1 - lento((q - 4.4f) / 1.6f)) * k, m = su((s0 - 1.5f) / .8f), g = lento((q + .1f) / 1.1f), e = mx(.45f, 1, s), c = k * su((t - INI) / 1.6f) * (1 - (k > 0 ? a / k : 0));
        l.d = 4 - .6f * c + a * (5 + 7 * g) * e;
        l.lado = .95f + .5f * a;
        l.alto = .15f - .3f * c + a * (.6f + 6 * g) * e;
        l.sobe = a * (float) Math.toDegrees(Math.atan((15 - 8 * m * (1 - g) + 7 * g - 5 * g) / (ZT * .8f)));
        l.fov = 70 + a * 10;
    }
}
