// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Z: Socos Normais Consecutivos. Each punch is the smear of his own arm, in the colours of his own skin, and it leaves from
// wherever he is and looks when it goes: he walks and turns while he punches. The air of the punches tears the ground on both
// sides behind the target; the last one snaps and opens it.
final class AtoSocos extends AtoSaitama {
    private static final float S0 = INICIO + .3f, SD = .045f, ULT = S0 + 29 * SD, D0 = 2.35f;
    private static final int N = 30;

    // everything the barrage will throw, in the space of who throws it: t, then the numbers of each kind
    private record Sopro(Vector3f a, Vector3f m, Vector3f b, float t, float dura, float comp, float g, float gira) {
    }

    private record Caco(float x, float z, Vector3f v, float t, float dura, float g) {
    }

    private record Estalo(Vector3f p, float t, float dura, float raio, int q, float plano) {
    }

    private final Sopro[] sopros = new Sopro[96];
    private final Caco[] cacos = new Caco[Cacos.quantos(150)];
    private final Estalo[] estalos = new Estalo[N / 2 + 1];
    private final Sopro[] socos = new Sopro[(N - 1) * 3 + 1];
    private int iSopro, iCaco, iEstalo, iSoco;

    private final Sopros ar = peca(new Sopros(this, null, 7, .8f, 18));
    private final Cacos terra = peca(new Cacos(this, null, 9));
    private final Estalos luzes = peca(new Estalos(this, null, 5));
    private final Bracos bracos = peca(new Bracos(this));
    // where he is now, and how he looks
    private Vector3f aqui = new Vector3f();
    private float arfada = 0;
    private Vec3 pes;
    private boolean noChao;

    AtoSocos(int id, Vec3 onde, Vec3 olha, double agora) {
        super("sa_socos", "opm.socos", id, onde, agora, INICIO);
        bloom = .16f;
        pes = onde;
        rumo(olha.x, olha.z);
        Sorte r = new Sorte(311);
        for (int i = 0, k = 0; i < N; i++) {
            boolean last = i == N - 1;
            float t = S0 + i * SD;
            for (int j = 0; j < (last ? 1 : 3); j++) {
                float la = (i + j) % 2 == 1 ? 1 : -1, a = r.f() * VOLTA, q = raiz(r.d());
                Vector3f h = last ? v3(0, 1.18f, D0 - .12f) : v3(cos(a) * q * .46f, 1.12f + sin(a) * q * .72f, D0 - .15f - .2f * r.f());
                float ab = last ? .3f : .5f + 1.5f * r.f(), b = a + (r.f() - .5f) * 1.4f;
                Vector3f m = v3(la * -.25f + cos(b) * ab, 1.3f + sin(b) * ab * .75f, D0 * (.32f + .3f * r.f()));
                float dura = last ? .42f : .19f + .1f * r.f(), g = last ? .24f : .125f + .045f * r.f();
                socos[k++] = new Sopro(v3(la * -.33f, 1.32f, .15f), m, h, t - .022f + j * .013f, dura, 0, g, 0);
            }
        }
        for (int i = 0; i < sopros.length; i++) {
            boolean ul = i > 58;
            float t = ul ? ULT + .01f + .05f * r.f() : S0 + i / 58f * (ULT - S0), a = r.f() * VOLTA, q = .3f + .55f * r.f(), ca = cos(a), sa = sin(a);
            float Lz = ul ? 6 + 9 * r.f() : 4 + 4.5f * r.f(), ab = ul ? 1.2f + 2.4f * r.f() : .5f + r.f();
            sopros[i] = new Sopro(v3(ca * q, 1.15f + sa * q * .9f, D0 + .1f),
                    v3(ca * (q + ab * .7f) - sa * ab * .5f, Math.max(.25f, 1.15f + sa * (q + ab * .6f) + ca * ab * .4f), D0 + Lz * .45f),
                    v3(cos(a + .9f) * (q + ab), Math.max(.2f, 1.2f + sin(a + .9f) * (q + ab * .8f)), D0 + Lz), t, ul ? .32f + .2f * r.f() : .17f + .1f * r.f(),
                    .5f + .4f * r.f(), ul ? .16f + .3f * r.f() : .09f + .13f * r.f(), 5 * (r.f() - .5f));
        }
        for (int i = 0; i < N; i += 2) {
            estalos[i / 2] = new Estalo(v3((r.f() - .5f) * .6f, 1.15f + (r.f() - .5f), D0 - .22f), S0 + i * SD + .02f, .09f, .42f + .25f * r.f(), 9, .8f);
        }
        estalos[N / 2] = new Estalo(v3(0, 1.18f, D0 - .15f), ULT, .26f, 2.1f, 40, .85f);
        int cedo = cacos.length * 2 / 5;
        for (int i = 0; i < cacos.length; i++) {
            boolean ul = i > cedo;
            float z = ul ? 1 + 11 * r.f() : 1 + 6 * r.f(), sd = r.f() < .5f ? -1 : 1;
            cacos[i] = new Caco(sd * (.3f + .8f * r.f()), D0 + z, v3(sd * (1 + 4 * r.f()), 3 + (ul ? 7 : 4) * r.f(), 3 + 8 * r.f()),
                    ul ? ULT + z / 50 + .02f * r.f() : S0 + i / (float) cedo * (ULT - S0), 1.5f + .8f * r.f(), .06f + .17f * r.f() * r.f());
        }
        Arrays.sort(cacos, (x, y) -> Float.compare(x.t, y.t));
        Arrays.sort(sopros, (x, y) -> Float.compare(x.t, y.t));
    }

    @Override
    float fim() {
        return ULT + 2.3f + ANTES;
    }

    @Override
    void poseCortou(double agora) {
        if (p() < ULT) {
            corta(agora);
        }
    }

    // From the space of who punches to the world, leaning with his eyes from the shoulder on.
    private Vector3f vai(Vector3f p) {
        float c = cos(arfada), s = sin(arfada), y = 1.3f + (p.y - 1.3f) * c + p.z * s, z = p.z * c - (p.y - 1.3f) * s;
        return new Vector3f(aqui.x + p.x * rz + z * rx, aqui.y + Math.max(y, .15f), aqui.z - p.x * rx + z * rz);
    }

    private Vector3f gira(Vector3f p) {
        return new Vector3f(p.x * rz + p.z * rx, p.y, -p.x * rx + p.z * rz);
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        float p = p();
        if (e != null && !cortado() && p < ULT + .02f) {
            aqui = pes();
            pes = e.getPosition(UltCena.parcial());
            Vec3 o = e.getViewVector(UltCena.parcial());
            rumo(o.x, o.z);
            arfada = (float) Math.asin(cl((float) o.y, -.9f, .9f));
            float y = UltCena.chao(ancora, aqui.x, aqui.z, aqui.y);
            noChao = Math.abs(aqui.y - y) < 1.6f;
            palco = new Palco(this, new Vec3(pes.x, noChao ? ancora.y + y : pes.y, pes.z), rx, rz);
        }
        solta(p);
        float q = p - ULT;
        boolean corte = cortado();
        volLiga = false;
        float li = corte ? 0 : q > 0 ? exp(-q * 9) : p > S0 ? .16f : 0;
        luz(vai(v3(0, 1.3f, D0 - .5f)), .2f, 3.4f, .9f * li);
        v.set("uCorL", 1, .92f, .78f).set("uVento", corte ? 0 : q > 0 ? 1.7f * exp(-q * 2.4f) : p > S0 ? .8f : 0);
        if (palco != null && noChao && p > S0 && q < 1.75f && !(corte && th > .5f)) {
            volume(26, 0, 1.5f, D0 + 9, 13, -1.6f);
            v.set("uTe", 1).set("uSo", D0 - 1.2f, su((p - S0) / .5f) * (corte ? 1 - su(th / .5f) : 1 - su((q - .1f) / .5f)), corte ? 0 : Math.max(0, q), p);
        }
    }

    // What this moment throws leaves from where he is now.
    private void solta(float p) {
        if (cortado()) {
            return;
        }
        for (; iSoco < socos.length && p >= socos[iSoco].t - .02f; iSoco++) {
            Sopro s = socos[iSoco];
            bracos.mais(vai(s.a), vai(s.m), vai(s.b), Math.max(s.t, p - .03f), s.dura, s.g);
        }
        for (; iSopro < sopros.length && p >= sopros[iSopro].t; iSopro++) {
            Sopro s = sopros[iSopro];
            ar.mais(vai(s.a), vai(s.m), vai(s.b), s.t, s.dura, s.comp, s.g, 0, s.gira);
        }
        for (; iEstalo < estalos.length && p >= estalos[iEstalo].t; iEstalo++) {
            Estalo s = estalos[iEstalo];
            luzes.mais(vai(s.p), s.t, s.dura, s.raio, s.q, gira(v3(0, 0, 1)), s.plano);
        }
        for (; iCaco < cacos.length && p >= cacos[iCaco].t; iCaco++) {
            Caco s = cacos[iCaco];
            if (noChao) {
                Vector3f c = new Vector3f(aqui.x + s.x * rz + s.z * rx, 0, aqui.z - s.x * rx + s.z * rz);
                terra.mais(c.x, -.1f, c.z, gira(s.v), s.t, s.dura, s.g);
            }
        }
    }

    @Override
    void frente() {
        bracos.desenha(p());
        super.frente();
    }

    @Override
    Vec3 centro() {
        return pes;
    }

    @Override
    void camera(Lente c, float k) {
        float p = p(), a = su((p - S0) / .3f) * (1 - lento((p - ULT - .9f) / .9f)) * k, b = su((p - ULT) / .08f) * (1 - lento(p - ULT - .5f)) * k;
        c.d = 4 - .5f * a + 1.2f * b;
        c.lado = .95f + .75f * a;
        c.alto = .15f + .1f * a + .5f * b;
        c.fov = 70 + 6 * b;
    }

    // The arms, as smears.
    private static final class Bracos extends Peca {
        Bracos(UltAto ato) {
            super(ato, null);
        }

        void mais(Vector3f p0, Vector3f p1, Vector3f p2, float t, float dura, float g) {
            int i = n, o = abre();
            SaitamaPecas.poe(a, o, p0.x, p0.y, p0.z, SaitamaPecas.ha(i + 5));
            SaitamaPecas.poe(b, o, p1.x, p1.y, p1.z, t);
            SaitamaPecas.poe(c, o, p2.x, p2.y, p2.z, dura);
            SaitamaPecas.poe(d, o, g, 0, 0, 0);
            vale(t, dura);
        }

        @Override
        Mesh forma() {
            return SaitamaPecas.tubo(16, 16);
        }

        @Override
        void liga(Mesh m) {
            m.each(6, 4, a).each(7, 4, b).each(8, 4, c).each(9, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {6, 7, 8, 9};
        }

        void desenha(float t) {
            Entity e = ato.entidade();
            Mesh m = e == null ? null : pronta(t);
            if (m == null) {
                return;
            }
            UltGl.texture("uSkin", Olhos.pele(e));
            Vals w = u.set("uFino", e instanceof AbstractClientPlayer j && j.getSkin().model() == PlayerSkin.Model.SLIM ? 1 : 0);
            ato.solidas = true;
            // the nearest arm covers the ones behind it
            ato.desenha("sa_braco", m, n, UltGl.FUNDURA, w);
            ato.desenha("sa_braco", m, n, UltGl.ALFA, w);
        }
    }
}
