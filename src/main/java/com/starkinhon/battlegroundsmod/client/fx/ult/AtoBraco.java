// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Braco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Stretched Arm (X): his own arm grows in a straight line, the hand closes on whoever it finds and drags them, heels in the dirt,
// into his knee.
final class AtoBraco extends AtoPiccolo {
    private final Braco braco = new Braco();
    private final Agulhas ar = agulhas(PiccoloPecas.AR);
    private final Vector3f ombro = new Vector3f(), ponta = new Vector3f(), k = new Vector3f();
    private float pega = -1, joelho = -1, vazio = -1, onda;
    private int alvo = -1;
    private boolean fora;

    AtoBraco(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(GokuNet.BRACO, dono, pos, dir, 47, agora, 1, .97f, .9f);
        Vector3f p = pesNoChao();
        if (temChao(p, .6f)) {
            saias.mais(new Vector3f(p).add(gira(0, 0, .2)), t, 1.6f, .22f, .5f, .9f);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.ARM && id == dono;
    }

    // His own arm is not drawn while this one is out.
    boolean esticado() {
        return fora && !cortado();
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1 && pega < 0) {
            pega = t;
            alvo = (int) valor;
            Vector3f d = new Vector3f(rel(pos)).sub(ombro);
            d = d.lengthSquared() < .01f ? gira(0, 0, 1) : d.normalize();
            funis.mais(PiccoloPecas.AR, new Vector3f(d).mul(.1f).add(rel(pos)), d, 1.7f, .3f, .95f, t, .28f, .5f);
        } else if (fase == 2 && joelho < 0) {
            joelho = t;
            rumoDe(entidade());
            k.set(rel(pos));
            funis.mais(PiccoloPecas.AR, new Vector3f(k).add(0, .05f, 0).add(gira(0, 0, .05)), gira(0, .62, 1), 3.6f, .28f, 1.75f, t, .5f, .13f);
            ar.leva(r, t, n(22), k, null, 1, false, t, .02f, .24f, 1.2f, .06f, .3f, 1.4f);
            Vector3f p = new Vector3f(k);
            p.y = chao(p.x, p.z, p.y - 1.1f, 2);
            if (temChao(p, .5f)) {
                saias.mais(new Vector3f(p).add(gira(0, 0, -.6)), t, 3.4f, .5f, .9f, .33f);
                terra.leva(r, t, n(14), new Vector3f(p).add(gira(0, 0, -.4)), t, .05f, .5f, 4.5f, 2, .8f, .32f, -1, 0);
            }
            impacto(k, 0x9EF27A, 23, 24, 23);
            estala(k, 0xFFFFF5, .15f, 2, 0, 0);
        } else if (fase == 3) {
            vazio = t;
        }
    }

    @Override
    float fim() {
        return joelho < 0 ? falou + 1 : joelho + 1.4f;
    }

    @Override
    void quadro(double agora) {
        fora = false;
        float f = joelho < 0 ? -1 : t - joelho;
        luz(k, .3f, 3.5f, f > 0 ? .9f * exp(-f * 11) : 0);
        dobra(k, 2.8f, .6f, f, .24f);
        v.set("uVento", f > 0 ? .6f * exp(-f * 5) : 0);
        DbFx.Ponto p = DbFx.ponto(SubNet.ARM, dono, UltCena.parcial());
        Entity e = entidade();
        if (p == null || p.fim() || e == null || f > 0 || cortado()) {
            return;
        }
        fora = true;
        falou = t;
        Vec3 olha = e.getViewVector(UltCena.parcial());
        rumo(olha.x, olha.z);
        Vector3f o = naMao(true, -1, 1), centro = pes().add(0, e.getBbHeight() * .75f, 0);
        ombro.set(o != null ? o : new Vector3f(centro).add(gira(-.33, 0, 0)));
        ponta.set(rel(p.pos()));
        float q = pega < 0 ? 0 : t - pega;
        Entity preso = pega < 0 || Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(alvo);
        if (preso != null) {
            ponta.set(rel(preso.getPosition(UltCena.parcial()))).add(0, preso.getBbHeight() * .5f + .3f * su(q / .1f), 0);
        }
        Vector3f d = new Vector3f(ponta).sub(ombro);
        float l = d.length();
        if (l > .1f) {
            // the claw is on the chest, not in the middle of the body; near him the arm leaves the shoulder straight ahead
            ponta.sub(d.div(l).mul(pega < 0 ? .1f : .3f));
            ponta.add(gira(-.33, 0, 0).mul(1 - cl(l / 4, 0, 1)));
        }
        onda += dt * (pega < 0 && vazio < 0 ? 26 : -20);
        d.set(ponta).sub(ombro);
        l = d.length();
        if (l < 1) {
            return;
        }
        d.div(l);
        Vector3f x = new Vector3f(CIMA).cross(d).normalize(), y = new Vector3f(d).cross(x);
        float perto = olhos ? Math.min(4, l * .6f) : 1;
        for (int i = agora(r, (pega < 0 ? 60 : 45) * (olhos ? .5f : 1)); i > 0; i--) {
            double a = r.d() * 6.283;
            Vector3f onde = new Vector3f(d).mul(perto + Math.max(0, l - perto - .5f) * r.f()).add(ombro).add(new Vector3f(x).mul((float) Math.cos(a) * .42f)).add(new Vector3f(y).mul((float) Math.sin(a) * .42f));
            ar.uma(t, onde, pega < 0 ? new Vector3f(d) : new Vector3f(d).negate(), t, .16f + .12f * r.f(), 1.2f + 1.6f * r.f(), .022f + .02f * r.f(), 0, 1.6f);
        }
        if (preso != null) {
            // the heels plough the ground
            Vector3f pe = rel(preso.getPosition(UltCena.parcial()));
            float h = chao(pe.x, pe.z, pe.y, 1.2f);
            if (Math.abs(UltCena.chao(ancora, pe.x, pe.z, -9000) - pe.y) < 1.2f) {
                for (int i = agora(r, 68); i > 0; i--) {
                    double z = r.f() < .5f ? .22 : -.22;
                    terra.um(t, new Vector3f(pe.x, h + .05f, pe.z).add(gira(z, 0, 0)), gira(z * 6 * r.d() + r.d() - .5, .7 + 1.3 * r.d(), 1.5 + 2 * r.d()), t, .45f + .45f * r.f(), .13f + .19f * r.f(), h);
                }
            }
        }
    }

    @Override
    void malhas() {
        if (fora) {
            float q = pega < 0 ? -1 : t - pega;
            braco.desenha(this, entidade(), ombro, ponta, gira(1, 0, 0), onda, q > 0 ? 1 : 0, q < 0 ? 1 : 1 - .95f * su(q / .06f), Tinta.luz(mundo(new Vector3f(ombro).lerp(ponta, .5f))));
        }
        funis.desenha(this, t);
        soltos(ar.l);
    }

    @Override
    void frente() {
        poeiras();
    }

    @Override
    void livra() {
        super.livra();
        braco.livra();
    }
}
