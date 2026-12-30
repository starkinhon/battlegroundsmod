// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// X serious: Socos Omnidirecionais. The slam lifts a crown of earth; up there a streak of light crosses the target on every hop,
// and more and more light runs in arcs round him, closer and closer, until the 50 close the dome (Stark 2026-12-30: "mais luz
// correndo entre os golpes, ao decorrer do movimento irem aparecendo mais, até se juntarem na redoma"). The pressure leaves as
// a ball, sinks the ring in the ground and opens the sky. The rocks and his bodies are OpmFx's.
final class AtoOmni extends AtoSerio {
    private static final float OS = INICIO + 1, OH = INICIO + 2.2f, HD = .038f, OR = INICIO + 5.75f, OF = INICIO + 6.25f, OA = OR + .35f, B0 = OF + .45f, ZS = 3.3f;
    private static final int HN = 72;

    private final Sorte r = new Sorte(71);
    // where the target hangs, and whether anybody was caught
    private Vector3f peito;
    private boolean bateu, pegou;
    private Vec3 chao;
    private Riscos riscos;
    private Sopros ar;
    private Cacos terra;
    private Estalos luzes;
    private Mesh casca;
    private final Vals ca = new Vals();
    private boolean assentou;

    AtoOmni(int id, Vec3 soco, Vec3 dir, double agora) {
        super("sa_omni", "opm.omni", id, soco, agora, INICIO, 1);
        bloom = .22f;
        v.set("uCorL", 1, .95f, .82f).set("uFog", 175, 300).set("uR", 19);
        lugar(soco, dir);
    }

    private void lugar(Vec3 soco, Vec3 dir) {
        chao = noChao(soco);
        if (Math.abs(chao.y - soco.y) > 3) {
            chao = soco;
        }
        Vec3 zero = chao.subtract(dir.x * ZS, 0, dir.z * ZS);
        palco = new Palco(this, zero, dir.x, dir.z);
        aponta(zero, dir);
        poe("uImp", rel(chao));
    }

    // The fist in the ground; alto: how high the target was thrown (0 = nobody was there).
    void bate(Vec3 soco, Vec3 dir, float alto, double agora) {
        if (bateu) {
            return;
        }
        bateu = true;
        pegou = alto > 0;
        acerta(agora, OS + ANTES);
        tempo(agora);
        lugar(soco, new Vec3(dir.x, 0, dir.z).normalize());
        peito = rel(soco.add(0, alto, 0));
        Vector3f c = rel(chao);
        ar = peca(new Sopros(this, null, 12, .8f, 18));
        terra = peca(new Cacos(this, null, 5));
        luzes = peca(new Estalos(this, null, 8));
        onda(c, 20, 66);
        luzes.mais(v3(0, .4f, 0).add(c), OS, .3f, 6, 46, v3(0, 1, 0), .3f);
        for (int i = 0; i < Cacos.quantos(230); i++) {
            float a = r.f() * VOLTA, q = 12 * raiz(r.d()), s = 5 + 14 * r.f();
            terra.mais(c.x + cos(a) * q, 0, c.z + sin(a) * q, v3(cos(a) * s, 10 + 20 * r.f(), sin(a) * s), OS + .05f * r.f(), 2.4f + r.f(), .15f + .6f * r.f() * r.f());
        }
        for (int i = 0; i < 34; i++) {
            float a = r.f() * VOLTA, q = 2 + 9 * r.f(), y = 4 + 30 * r.f();
            ar.mais(v3(cos(a) * q, y, sin(a) * q).add(c), v3(cos(a + .5f) * q * .9f, y + 12, sin(a + .5f) * q * .9f).add(c), v3(cos(a + 1) * q * .7f, y + 26, sin(a + 1) * q * .7f).add(c),
                    OS + .05f + .35f * r.f(), .5f + .3f * r.f(), .6f, .25f + .35f * r.f(), r.f() < .5f ? 1 : 0, r.f());
        }
        if (pegou) {
            corre();
        }
    }

    private Vector3f lado() {
        return v3(r.f() - .5f, r.f() - .5f, r.f() - .5f).normalize();
    }

    // The lights that add up, the 50's, the way back, and the air of the blow.
    private void corre() {
        riscos = peca(new Riscos(this));
        boolean leve = FxConfig.effectQuality() < 2;
        // the hops keep the first places: each is written when it happens
        for (int i = 0; i < HN; i++) {
            riscos.mais(peito, peito, peito, 1.0e6f, .2f, .3f);
        }
        riscos.zera();
        int arcos = leve ? 200 : 380, raios = leve ? 60 : 110;
        for (int i = 0; i < arcos; i++) {
            float k = (float) Math.pow((i + r.d()) / arcos, .42), t = OH + .15f + k * (OR - OH - .3f);
            // the rocks stand further here than on the page, so the first ones start wider
            float R = mx(19, 3.3f, (float) Math.pow(k, 1.5)) * (.82f + .36f * r.f());
            Vector3f n = v3(r.f() - .5f, (r.f() - .5f) * 1.3f, r.f() - .5f).normalize(), u = lado().cross(n).normalize(), w = new Vector3f(n).cross(u);
            float h = .55f + .4f * r.f();
            riscos.mais(arco(u, w, -h, R), arco(u, w, 0, R / cos(h)), arco(u, w, h, R * (1 - .16f * k)), t, .26f + .16f * r.f() + .22f * k, (.2f + .26f * r.f()) * mx(1.25f, .8f, k));
        }
        for (int i = 0; i < raios; i++) {
            float k = (float) Math.pow((i + r.d()) / raios, .6), R = mx(19, 7, k) * (.8f + .4f * r.f());
            Vector3f d = lado(), o = v3(-d.z, r.f() - .5f, d.x).mul(1 + 2.2f * r.f());
            riscos.mais(new Vector3f(d).mul(-R).add(peito), new Vector3f(o).add(peito), new Vector3f(d).mul(R).sub(o.x * .6f, o.y * .6f, o.z * .6f).add(peito), OH + 1 + k * (OR - OH - 1.12f),
                    .24f + .28f * k, .26f + .3f * r.f());
        }
        for (int i = 0; i < 50; i++) {
            float y = 1 - 2 * (i + .5f) / 50, a = i * 2.39996f, q = raiz(1 - y * y), R = 20 + 6 * r.f(), c1 = 3 * (r.f() - .5f), c2 = 4 * (r.f() - .5f);
            Vector3f d = v3(cos(a) * q, y, sin(a) * q), c = v3(-d.z, .3f, d.x);
            riscos.mais(new Vector3f(d).mul(R).add(c.x * c1, c.y * c1, c.z * c1).add(peito), new Vector3f(d).mul(R * .5f).add(c.x * c2, c.y * c2, c.z * c2).add(peito),
                    new Vector3f(d).mul(1.6f).add(peito), OR - .46f + .08f * r.f(), .78f, .34f + .16f * r.f());
        }
        Vector3f casa = palco.no(0, .9f, 0);
        riscos.mais(peito, new Vector3f(peito).lerp(casa, .5f).add(1.5f, 0, 1), casa, B0 - .02f, .45f, 1.1f);
        luzes.mais(peito, OR, .5f, 9, 70, null, 0);
        luzes.mais(peito, OF, .4f, 17, 80, null, 0);
        for (int i = 0; i < 90; i++) {
            Vector3f d = lado(), c = v3(-d.z, .2f, d.x);
            float R = 16 + 34 * r.f(), t = r.f() < .5f ? OR + .03f * r.f() : OF + .05f * r.f(), a = R * .2f * (r.f() - .5f), b = R * .35f * (r.f() - .5f);
            ar.mais(new Vector3f(d).mul(3).add(peito), new Vector3f(d).mul(R * .5f).add(c.x * a, c.y * a, c.z * a).add(peito), new Vector3f(d).mul(R).add(c.x * b, c.y * b, c.z * b).add(peito), t,
                    .45f + .4f * r.f(), .5f, .3f + .8f * r.f(), 0, 3 * (r.f() - .5f));
        }
        casca = malha(UltGl.sphere(72, 40));
    }

    private Vector3f arco(Vector3f u, Vector3f w, float x, float R) {
        return new Vector3f(u).mul(cos(x)).add(w.x * sin(x), w.y * sin(x), w.z * sin(x)).mul(R).add(peito);
    }

    // Hop i, from rock to rock right through the target (where they really are now).
    void salta(int i, Vec3 de, Vec3 para) {
        if (riscos == null || i < 0 || i >= HN) {
            return;
        }
        float k = i / (float) (HN - 1), t = Math.max(p() - .02f, OH);
        Vector3f a = rel(de), b = rel(para), o = v3((r.f() - .5f) * .9f, (r.f() - .5f) * 1.3f, (r.f() - .5f) * .9f);
        // the curve goes through the target half way
        Vector3f m = new Vector3f(peito).add(o).mul(2).sub(new Vector3f(a).add(b).mul(.5f));
        riscos.poe(i, a, m, b, t, .2f + .12f * r.f() + .34f * (float) Math.pow(k, 1.6), .3f + .26f * r.f());
        if (i % 2 == 0) {
            luzes.mais(new Vector3f(peito).add((r.f() - .5f) * .8f, (r.f() - .5f) * 1.4f, (r.f() - .5f) * .8f), t + .04f, .11f, .9f + .7f * r.f(), 9, null, 0);
        }
    }

    @Override
    float fim() {
        return (bateu && !pegou ? OS + 3.4f : B0 + 2.95f) + ANTES;
    }

    @Override
    void cena() {
        float p = p(), a = bateu && !cortado() ? p - OS : -1, w = pegou && !cortado() ? p - OA : -1, q = p - OR, c = pegou && !cortado() ? p - OF : a - .1f;
        if (!bateu && p > OS + .6f) {
            corta(agora0());
        }
        if (terra != null && !assentou && a > .4f) {
            assentou = true;
            terra.assenta();
        }
        if (a > 0 && a < 2.5f || w > 0 && w < 3) {
            // from the crown to the carpet the numbers are the page's; the ball holds what is really there
            volume(w > 0 ? 30 : 28, 0, w > 0 ? 4 : 9, ZS, w > 0 ? 75 : 38, -9);
            v.set("uOm", a, Math.max(0, w), 0, 0);
        }
        float f = su((pc() - INICIO) / .9f) * volta(), ab = c > 0 ? 1 - su((c - 1) / 1.8f) : 1;
        ceu(f, c > 0 ? 12 + 330 * eo(c / 1.9f, 2) + 90 * c : 0, 0, 0, ZS);
        v.set("uDark", .85f * f * ab).set("uVento", w > 0 ? 2.2f * exp(-w * 1.2f) : a > 0 ? 2 * exp(-a * 1.6f) : 0);
        if (pegou && !cortado() && p > OH - .1f) {
            float k = cl((p - OH) / (OR - OH), 0, 1);
            luz(new Vector3f(peito), 2, c > 0 ? 60 : 14 + 16 * k, c > 0 ? 1.5f * exp(-c * 2.6f) : q > 0 ? .9f : (.45f + .75f * (float) Math.pow(k, 1.5)) * (.85f + .15f * sin(p * 60)));
        } else {
            luz(palco.no(0, 2, ZS), 2, 20, a > 0 ? 1.1f * exp(-a * 4) : 0);
        }
        onda(w > 0 ? 8 + 58 * (1 - (float) Math.pow(1 - Math.min(w / 1.5f, 1), 2.2)) : 8, w > 0 ? 1.1f * exp(-w * 2) : 0, 4);
    }

    private double agora0() {
        return (com.starkinhon.battlegroundsmod.client.fx.ScreenFx.now() + UltCena.parcial()) / 20.0;
    }

    @Override
    void frente() {
        super.frente();
        if (cortado() || casca == null) {
            return;
        }
        float p = p(), q = p - OR, c = p - OF, x = c / .95f;
        if (q > 0 && c < 0 || c > 0 && x < 1) {
            float k = q / .55f;
            desenha("sa_casca", casca, 0, UltGl.ALFA, ca.set("uCe", peito.x, peito.y, peito.z).set("uRa", c > 0 ? 3 + 67 * (1 - (float) Math.pow(1 - x, 2.2)) : 2 + 9 * eo(k, 2))
                    .set("uQ", c > 0 ? x * .95f : .15f + k * .75f));
        }
        if (p < fim()) {
            riscos.desenha("sa_risco", p, UltGl.ALFA);
        }
    }

    @Override
    Vec3 centro() {
        return chao;
    }

    @Override
    void camera(Lente l, float k) {
        float p = p(), s = pegou ? lento((p - OS - .12f) / 1.35f) : 0, v = lento(p - OF - .28f), h = s * (1 - v) * k, f = pegou ? lento((p - OR + .55f) / .5f) * (1 - v) * k : 0,
                z = pegou ? lento((p - OF) / .5f) * (1 - v) * k : 0;
        // he is already kept 14 blocks away from the target up there
        l.d = 4 + 3 * h - 1.5f * f + 10 * z;
        l.lado = .95f + .3f * h;
        l.alto = .15f + 2.2f * h + 5 * z;
        l.fov = 70 + 8 * h + 4 * z;
    }

    // The streaks of light.
    private static final class Riscos extends Peca {
        Riscos(UltAto ato) {
            super(ato, null);
        }

        void mais(Vector3f p0, Vector3f p1, Vector3f p2, float t, float dura, float g) {
            poe(abre() / 4, p0, p1, p2, t, dura, g);
        }

        void zera() {
            ini = 1.0e9f;
            fim = -1;
        }

        void poe(int i, Vector3f p0, Vector3f p1, Vector3f p2, float t, float dura, float g) {
            int o = i * 4;
            SaitamaPecas.poe(a, o, p0.x, p0.y, p0.z, SaitamaPecas.ha(i + 3));
            SaitamaPecas.poe(b, o, p1.x, p1.y, p1.z, t);
            SaitamaPecas.poe(c, o, p2.x, p2.y, p2.z, dura);
            SaitamaPecas.poe(d, o, g, 0, 0, 0);
            vale(t, dura);
            mudou();
        }

        @Override
        Mesh forma() {
            return SaitamaPecas.tubo(18, 6);
        }

        @Override
        void liga(Mesh m) {
            m.each(6, 4, a).each(7, 4, b).each(8, 4, c).each(9, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {6, 7, 8, 9};
        }
    }
}
