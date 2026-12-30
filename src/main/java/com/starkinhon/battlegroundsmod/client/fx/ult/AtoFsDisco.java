// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Cascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Disco;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Rastro;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Death Saucer (C): a real saw. It is born from a point over the finger, throws sparks along its edge when it cuts and opens
// a slit in the stone; back it comes, for him too.
final class AtoFsDisco extends AtoFreezaSub {
    private static final float R = .6f, RABO = .264f;

    private record Lugar(Vector3f p, float t) {
    }

    private final int id;
    private final Disco disco = new Disco();
    private final Rastro rastro = new Rastro();
    private final Bola semente = new Bola(2.2f);
    private final Cascas cacos = new Cascas(16, 0);
    private final ArrayDeque<Lugar> passou = new ArrayDeque<>();
    private float lanca = -1, foi = -1, corte = -9, giro, vira;
    private boolean tem;
    private final Vector3f p = new Vector3f(), antes = new Vector3f(), d = new Vector3f(0, 0, 1), onde = new Vector3f();
    private final Quaternionf deita = new Quaternionf();

    AtoFsDisco(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(GokuNet.FZ_DISCO, FreezaSubPecas.ROSA, 37, dono, pos, dir, agora);
        this.id = id;
        p.set(rel(pos));
        d.set(rx, 0, rz);
        de(cacos, cacos.l);
    }

    @Override
    boolean guarda(int kind, int qual) {
        return kind == SubNet.SAW && qual == id;
    }

    // 1 thrown; 2 it cut someone (dir its way, b = how much, more when it is him); 3 it is gone (b = he blew it up); 4 in stone
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Vector3f a = rel(pos), v = dir.toVector3f();
        if (v.lengthSquared() > 1.0e-6f) {
            v.normalize();
        }
        if (fase == 1) {
            lanca = t;
            ag.ouri(r, t, n(18), a, null, 0, 1.1f, .03f, t, .03f, .22f, 20, .3f, 0);
        } else if (fase == 2) {
            corta(a, v, b);
        } else if (fase == 3 && foi < 0) {
            foi = t;
            float k = b > .5f ? 1.5f : 1;
            Vector3f q = tem ? p : a;
            onde.set(q);
            corte = b > .5f ? t : corte;
            cacos.uma(t, q, .7f * k, t, .06f, .7f, 2 * k);
            ag.ouri(r, t, n(b > .5f ? 34 : 18), q, null, 0, 1.4f * k, .04f * k, t, .03f, .3f, 14, .3f, 0);
            if (b > .5f) {
                ce.salta(r, t, n(40), q, 6, null, 0, t, .02f, .6f, .035f, 1, 9, FreezaSubPecas.SEM_CHAO);
                roxa.novelo(r, t, n(10), q, .35f, 2.6f, t + .03f, .06f, .8f, .34f, 3, null);
            }
        } else if (fase == 4) {
            Vector3f lado = new Vector3f(-v.z, 0, v.x);
            for (int s = -1; s <= 1; s += 2) {
                Vector3f vai = FreezaPecas.v3(lado.x * s - v.x * .9, .5, lado.z * s - v.z * .9);
                ce.salta(r, t, n(s < 0 ? 7 : 4), FreezaSubPecas.mais(a, lado, s * R * .8f), 1.6f, vai, 7, t, .05f, .5f, .03f, 1, 9, FreezaSubPecas.SEM_CHAO);
            }
            terra.roda(r, t, 1, new Vector3f(a).sub(v.x * .7f, .3f, v.z * .7f), t, .05f, .3f, 2, 1.2f, .8f, .26f, 1.6f, angulo(-v.x, -v.z));
        }
    }

    // Along the edge: a sheet of sparks on the side it turns to, fewer on the other, and long needles both ways.
    private void corta(Vector3f a, Vector3f v, float k) {
        corte = t;
        onde.set(a);
        Vector3f q = new Vector3f(-v.z, 0, v.x);
        ce.salta(r, t, n((int) (34 * k)), a, 2.2f, FreezaSubPecas.mais(q, v, .6f), 9, t, .02f, .55f, .036f, 1, 9, FreezaSubPecas.SEM_CHAO);
        ce.salta(r, t, n((int) (16 * k)), a, 2.4f, new Vector3f(q).negate(), 4, t, .02f, .4f, .03f, 1, 9, FreezaSubPecas.SEM_CHAO);
        for (int i = n((int) (16 * k)); i > 0; i--) {
            Vector3f vai = new Vector3f(q).mul(r.f() < .5f ? -1 : 1).add(new Vector3f(v).mul((r.f() - .5f) * 1.44f)).add(0, (r.f() - .5f) * .16f, 0).normalize();
            ag.uma(t, a, vai, (1 + 1.6f * r.f()) * (k > 1 ? 1.2f : 1), .035f + .03f * r.f(), t, .24f + .12f * r.f(), 20, 0);
        }
        cacos.uma(t, a, .38f * k, t, .05f, .45f, 2.2f);
        roxa.novelo(r, t, 5, a, .2f, 1.6f, t + .03f, .06f, .6f, .2f, 0, null);
        estala(a, 0xFFD9F5, .12f, 2, 0, 0);
    }

    @Override
    float fim() {
        return foi < 0 ? falou + 1 : foi + 1.3f;
    }

    @Override
    Vec3 centro() {
        return mundo(p);
    }

    @Override
    void quadro(double agora) {
        float s = t - INI;
        DbFx.Ponto o = foi < 0 ? DbFx.ponto(SubNet.SAW, id, UltCena.parcial()) : null;
        if (o != null && !o.fim()) {
            falou = t;
            tem = true;
            p.set(rel(o.pos()));
        }
        float vai = 0;
        if (lanca >= 0 && foi < 0 && dt > 0) {
            Vector3f n = new Vector3f(p).sub(antes);
            if (n.lengthSquared() > 1.0e-5f) {
                n.normalize();
                vai = cl((d.z * n.x - d.x * n.z) / dt / 3.5f, -1, 1);
                d.lerp(n, Math.min(1, dt * 20)).normalize();
            }
            passou.addFirst(new Lugar(new Vector3f(p), t));
        }
        antes.set(p);
        vira += (vai - vira) * Math.min(1, dt * 8);
        while (!passou.isEmpty() && t - passou.peekLast().t > RABO + .1f) {
            passou.removeLast();
        }
        giro += dt * (lanca < 0 ? 5 + 26 * su(s / 1.2f) : 34);
        if (lanca < 0) {
            deita.rotationYXZ(0, .10f * sin(s * 5), .12f * sin(s * 4 + 1.57));
            // the strokes that gather into it
            for (int i = s > .12f && s < 1.15f && !cortado() ? agora(r, 66) : 0; i > 0; i--) {
                double a = r.d() * 6.28, q = .5 + 1.3 * r.d(), x = Math.cos(a), z = Math.sin(a);
                ag.uma(t, FreezaPecas.v3(p.x + x * q * 1.6, p.y + (r.d() - .5) * .9, p.z + z * q * 1.6), FreezaPecas.v3(-x + .7 * z, 0, -z - .7 * x).normalize(), (float) q * 1.1f, .012f + .014f * r.f(), t, .26f + .1f * r.f(), 9, (r.f() - .5f) * .5f);
            }
        } else {
            deita.rotationY((float) Math.atan2(d.x, d.z)).rotateX(cl(-d.y, -.3f, .3f) + .05f * sin(s * 9)).rotateZ(-.10f * sin(s * 6) - .5f * vira);
        }
        float c = exp(-(t - corte) * 8);
        brilha(p, (foi < 0 ? .65f * raio() / R : .65f * exp(-(t - foi) * 7)) + .45f * c, 4.4f, .5f);
        dobra(onde, 2.6f, .5f, t - corte, .3f);
    }

    private float raio() {
        return !tem ? 0 : (lanca < 0 ? .02f + (R - .02f) * su((t - INI - .1f) / 1) : R) * corta;
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(ag.l, ce.l);
    }

    @Override
    void frente() {
        float s = t - INI, c = exp(-(t - corte) * 8);
        List<Vector3f> l = new ArrayList<>();
        for (Lugar x : passou) {
            if (t - x.t <= RABO) {
                l.add(x.p);
            }
        }
        rastro.desenha(this, l, R * .92f, .05f, foi < 0 ? 1 - corta : (t - foi) / .2f);
        if (foi < 0) {
            disco.desenha(this, p, raio(), giro, deita, .25f * c + (lanca < 0 ? .15f * (1 - su(s / 1.2f)) : 0));
            if (tem && s < .5f && lanca < 0) {
                semente.desenha(this, p, .07f * su(s / .1f) * (1 - su((s - .3f) / .2f)), .3f);
            }
        }
        soltos(cacos.l, terra.l, roxa.l);
    }

    @Override
    void livra() {
        super.livra();
        disco.livra();
        rastro.livra();
        semente.livra();
    }
}
