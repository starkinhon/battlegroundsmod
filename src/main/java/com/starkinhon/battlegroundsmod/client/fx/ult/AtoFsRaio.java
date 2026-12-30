// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Cascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Raios;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Death Beam (Z): each shot a needle of light whose lilac veil comes off and breaks up. On a body the ki does not blow up, it
// cracks: splinters of light leave by its back. The ones that miss hole the ground.
final class AtoFsRaio extends AtoFreezaSub {
    private final Raios raios = new Raios();
    private final Cascas cacos = new Cascas(16, 0);
    private final Bola bola = new Bola(2.6f);
    // the last shot, what it hit, the last hole
    private float tiro = -9, pega = -9, fura = -9, peso, ultimo = -9;
    private final Vector3f mao = new Vector3f(), onde = new Vector3f(), buraco = new Vector3f(), empurra = new Vector3f();

    AtoFsRaio(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(GokuNet.FZ_BEAM, FreezaSubPecas.ROSA, 11, dono, pos, dir, agora);
        v.set("uR", 1.2f);
        de(raios, raios.l);
        de(cacos, cacos.l);
        mao.set(rel(pos));
    }

    // 1 a shot: pos the finger, dir all the way to its end, b the last one, c it holes the ground; 2 it hit someone
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Vector3f a = rel(pos), d = dir.toVector3f(), f = new Vector3f(d).add(a);
        if (d.lengthSquared() < 1.0e-6f) {
            return;
        }
        d.normalize();
        boolean fim = b > .5f;
        if (fase == 1) {
            tiro = t;
            mao.set(a);
            ultimo = fim ? t : ultimo;
            // through his own eyes it leaves lower, further out and thinner: whom he aims at stays in sight
            boolean eu = FxAnchor.firstPersonSelf(dono);
            Vector3f de = eu ? FreezaSubPecas.mais(a, d, .9f).sub(0, .12f, 0) : a;
            raios.um(t, de, f, t, fim ? .46f : .30f + .06f * r.f(), (fim ? .105f : .062f + .018f * r.f()) * (eu ? .6f : 1), r.f());
            ag.ouri(r, t, n(9), a, d, .3f, fim ? .8f : .5f, .022f, t, .03f, .14f, 26, .3f, 0);
            if (c > .5f) {
                fura = t;
                buraco.set(f);
                Vector3f cima = new Vector3f(-d.x * .3f, 1, -d.z * .3f);
                ag.ouri(r, t, n(20), f, cima, .9f, 1.5f, .05f, t + .01f, .03f, .34f, 18, .3f, 0);
                cacos.uma(t, new Vector3f(f).add(0, .1f, 0), .5f, t + .01f, .06f, .5f, 2.4f);
                ce.salta(r, t, n(26), f, 4, cima, 5, t + .01f, .02f, .6f, .035f, 1, 9, f.y);
                terra.roda(r, t, n(10), f, t + .02f, .05f, .3f, 2.6f, 2.6f, .9f, .3f, -1, 0);
            }
        } else if (fase == 2) {
            float k = fim ? 1.8f : 1;
            pega = t;
            peso = fim ? 1.6f : .9f;
            onde.set(a);
            empurra.set(d);
            Vector3f q = FreezaSubPecas.mais(a, d, .2f);
            ag.ouri(r, t, n(fim ? 34 : 14), q, d, 1.1f, .85f * k, .034f * k, t + .01f, .03f, fim ? .36f : .22f, 20, .3f, 0);
            if (fim) {
                cacos.uma(t, FreezaSubPecas.mais(a, d, -.1f), .34f * k, t + .01f, .05f, .6f, 1.7f * k);
            }
            ce.salta(r, t, n(fim ? 46 : 12), q, 2.6f * k, d, 6 * k, t + .01f, .02f, .45f * k, .03f, 1, 9, FreezaSubPecas.SEM_CHAO);
            roxa.novelo(r, t, fim ? n(8) : 2, q, .15f, 1.4f * k, t + .04f, .06f, .5f * k, .15f * k, 0, null);
            if (fim) {
                estala(a, 0xFFE0F7, .13f, 2, 0, 0);
            }
        }
    }

    @Override
    float fim() {
        return falou + (fura > falou - .2f ? 1.6f : 1.1f);
    }

    @Override
    Vec3 centro() {
        return pega > 0 ? mundo(onde) : ancora;
    }

    @Override
    void quadro(double agora) {
        LivingEntity eu = vivo(dono);
        Vec3 dedo = eu == null || FxAnchor.firstPersonSelf(dono) ? null : HandTrack.fist(eu, true, UltCena.parcial());
        if (dedo != null) {
            mao.set(rel(dedo));
        }
        float f = exp(-(t - tiro) * 16), k = exp(-(t - pega) * 9) * peso;
        brilha(mao, 1.3f * f, 4, .1f);
        luz2(onde, 4.5f, .35f * k);
        poe("uImp", buraco);
        v.set("uBrasa", fura > 0 ? 1.1f * exp(-(t - fura) * 1.8f) : 0);
        dobra(onde, 2.4f, .5f, peso > 1 ? t - pega : -1, .25f);
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(ag.l, ce.l);
    }

    @Override
    void frente() {
        soltos(cacos.l, terra.l, roxa.l, raios.l);
        if (!FxAnchor.firstPersonSelf(dono)) {
            float solta = Math.max(ultimo > 0 ? t - ultimo : -1, t - falou - .2f);
            bola.desenha(this, mao, (.045f * su((t - INI) / .1f) + .075f * exp(-(t - tiro) * 16)) * (1 - su(solta / .12f)) * corta, .3f);
        }
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
