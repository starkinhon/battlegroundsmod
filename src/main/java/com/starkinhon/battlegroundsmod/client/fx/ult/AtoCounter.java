// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// B: Counter. He holds the fist and its force goes by on both sides of him and opens the ground behind; then the flick: a snap
// on the forehead, a disk of air standing up, and whoever it was flies off and opens the crater where he comes down.
final class AtoCounter extends AtoSaitama {
    private static final float TC = INICIO + .4f, ZT = 1.13f, YT = 1.62f, ZC = 23;
    private static final int NU = 90, NV = 10;

    private final int alvo;
    // the page's times of the flick and of the fall, once the server said so
    private float tp = 99, tq = 99;
    private final Sorte r = new Sorte(23);
    private final Palco defesa;
    private final boolean noChao;
    private Palco testa;
    private final Vals di = new Vals();
    private Mesh disco;
    private final Sopros ar = peca(new Sopros(this, null, 12, .65f, 18));
    private final Cacos terra = peca(new Cacos(this, null, 2));
    private final Estalos luzes = peca(new Estalos(this, null, 61));
    private final Vector3f punho;
    private Vector3f antes;
    private float quandoAntes, proximo;
    private Vec3 meio;
    private boolean assentou;

    AtoCounter(int id, int alvo, Vec3 punho, Vec3 dir, double agora) {
        super("sa_counter", "opm.counter", id, punho, agora, TC);
        this.alvo = alvo;
        this.punho = rel(punho);
        bloom = .18f;
        meio = punho;
        v.set("uCorL", 1, .93f, .8f);
        rumo(dir.x, dir.z);
        Vec3 pes = punho.subtract(dir.x * .95, 1.45, dir.z * .95);
        noChao = pisa(pes, 1.6);
        defesa = palco = new Palco(this, noChao ? noChao(pes) : pes, dir.x, dir.z);
        luzes.mais(new Vector3f(this.punho), TC, .13f, .8f, 16, null, 0);
        for (int i = 0; noChao && i < Cacos.quantos(60); i++) {
            float s = r.f() < .5f ? -1 : 1, z = 1 + 9 * r.f();
            Vector3f c = defesa.no(s * (.6f + .36f * z), 0, .9f - z);
            terra.mais(c.x, .05f, c.z, defesa.rumo(s * (1 + 3 * r.f()), 2 + 3 * r.f(), -4 - 7 * r.f()), TC + z / 34, 1.1f + .5f * r.f(), .05f + .12f * r.f() * r.f());
        }
    }

    @Override
    boolean minha(String s) {
        return s.startsWith("opm.counter");
    }

    @Override
    boolean cobre(String s) {
        return s.startsWith("opm.counter");
    }

    // The flick, on the forehead.
    void peteleco(Vec3 onde, Vec3 dir) {
        tp = p();
        proximo = tp;
        meio = onde;
        testa = new Palco(this, onde.subtract(dir.x * ZT, YT, dir.z * ZT), dir.x, dir.z);
        luzes.mais(rel(onde), tp, .3f, 1.5f, 38, testa.rumo(0, 0, 1), .35f);
        float[] g = new float[(NU + 1) * (NV + 1) * 3];
        for (int i = 0, o = 0; i <= NU; i++) {
            for (int j = 0; j <= NV; j++, o += 3) {
                g[o] = i / (float) NU;
                g[o + 1] = j / (float) NV;
            }
        }
        disco = malha(SaitamaPecas.grade(g, NU, NV, 0));
    }

    // Where he comes down.
    @Override
    void acerto(int id, Vec3 onde, float quanto) {
        if (id != alvo || tp > 98 || tq < 99 || quanto < 1.1f) {
            return;
        }
        tq = p();
        meio = onde;
        Vec3 c = noChao(onde);
        // the server may have dug it already
        c = new Vec3(c.x, Math.max(c.y, onde.y - .5), c.z);
        palco = new Palco(this, c.subtract(rx * ZC, 0, rz * ZC), rx, rz);
        Vector3f o = rel(c);
        for (int i = 0; i < Cacos.quantos(140); i++) {
            float a = r.f() * VOLTA, q = 3 * raiz(r.d()), s = 2 + 5 * r.f(), f = 4 + 4 * r.f();
            terra.mais(o.x + cos(a) * q, .1f, o.z + sin(a) * q, v3(cos(a) * s + rx * f, 5 + 9 * r.f(), sin(a) * s + rz * f), tq + .03f * r.f(), 1.8f + .7f * r.f(), .06f + .22f * r.f() * r.f());
        }
    }

    @Override
    float fim() {
        return (tq < 99 ? tq + 2.6f : tp < 99 ? tp + 3.4f : TC + 2) + ANTES;
    }

    // Short strands turning round whoever flies.
    private void voa(float p) {
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(alvo);
        if (e == null || p < tp || tq < 99 || p > tp + 1.6f) {
            return;
        }
        Vector3f aqui = rel(e.getPosition(UltCena.parcial()));
        if (antes != null && p > quandoAntes + .001f) {
            Vector3f vel = new Vector3f(aqui).sub(antes).div(p - quandoAntes);
            float v = vel.length();
            for (; v > 6 && proximo < p; proximo += .018f) {
                Vector3f anda = new Vector3f(vel).mul(.12f);
                float an = r.f() * VOLTA, q = .35f + .5f * r.f();
                ar.mais(volta(an, q).add(aqui), volta(an + 1.2f, q).add(aqui).add(anda.x / 2, anda.y / 2, anda.z / 2), volta(an + 2.4f, q).add(aqui).add(anda), p, .22f + .16f * r.f(), .8f,
                        .06f + .1f * r.f(), 0, 3);
            }
            proximo = Math.max(proximo, p);
        }
        antes = aqui;
        quandoAntes = p;
    }

    private Vector3f volta(float an, float q) {
        float x = cos(an) * q;
        return v3(x * rz, 1.2f + sin(an) * q, -x * rx);
    }

    @Override
    void quadro(double agora) {
        float p = p(), a = p - TC, b = p - tp, c = p - tq;
        voa(p);
        if (!assentou && c > .25f) {
            assentou = true;
            terra.assenta();
        }
        volLiga = false;
        if (c > 0 && c < 2) {
            volume(28, 0, 2.5f, ZC + 2, 13, -3);
        } else if (c < 0 && noChao && a < 1.5f) {
            volume(28, 0, 1, -6, 10.5f, -.4f);
        }
        v.set("uCt", a, b, Math.max(c, 0), 0);
        luz(c > 0 ? palco.no(0, 0, ZC) : b > 0 ? testa.no(0, YT, ZT) : new Vector3f(punho), .2f, c > 0 ? 6 : 3, c > 0 ? .7f * exp(-c * 8) : b > 0 ? 1.1f * exp(-b * 8) : .5f * exp(-a * 12));
        v.set("uVento", b > 0 ? 1.4f * exp(-b * 2) : 1.5f * exp(-a * 3));
        di.set("uDi", .2f + 3.6f * eo(b / .3f, 2.4f), ZT + .22f + 1.6f * b, su((b - .04f) / .5f), 0);
    }

    @Override
    void frente() {
        float b = p() - tp;
        if (disco != null && b < .55f) {
            desenha("sa_disco", disco, 0, UltGl.ALFA, testa.daqui(di));
        }
        super.frente();
    }

    @Override
    Vec3 centro() {
        return meio;
    }

    @Override
    void camera(Lente c, float k) {
        float p = p(), q = p - tp, a = lento((p - TC) / .5f) * (q > 0 ? 1 - su(q / .1f) : 1) * k, b = q > 0 ? su(q / .12f) * (1 - lento((q - 1.45f) / 1.1f)) * k : 0;
        c.d = 4 - 1.1f * a + .6f * b;
        c.lado = .95f + .25f * a + .5f * b;
        c.alto = .15f - .1f * a + .5f * b;
        c.fov = 70 - 6 * a + 7 * b;
    }
}
