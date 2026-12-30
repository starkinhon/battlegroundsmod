// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Contorno;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Raiozinhos;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Telekinesis (X): still no wire. The one held has a purple rim that trembles in tongues, and his forearm lights up the same, so
// it shows where the strength comes from; the ground lets go of small stones, and dust follows what is dragged.
final class AtoFsTele extends AtoFreezaSub {
    private final int alvo;
    private final Contorno corpo = new Contorno(), braco = new Contorno();
    private final Raiozinhos raios = new Raiozinhos();
    private final Lascas pedras;
    private float solta = -1, parede = -9, esmaga = -9, forte;
    private boolean caiu;
    private final Vector3f p = new Vector3f(), foi = new Vector3f(), ve = new Vector3f(), baque = new Vector3f();

    AtoFsTele(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(GokuNet.FZ_TELE, FreezaSubPecas.ROXO, 23, dono, pos, dir, agora);
        this.alvo = alvo;
        v.set("uR", 2.6f);
        p.set(rel(pos));
        foi.set(p);
        pedras = new Lascas(23, pos, n(26), 1.8f, t + .1f, .25f, .5f, 2.3f, .07f, .16f);
        if (temChao(p, 1.2f)) {
            terra.roda(r, t, n(12), p, t + .04f, .05f, .5f, 2.2f, 1.6f, .8f, .24f, -1, 0);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.TELEKINESIS && id == alvo;
    }

    // 1 through a wall (dir its way, b how much of it broke); 2 crushed on the ground (b how wide); 3 let go; 4 dragged on it
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Vector3f a = rel(pos), d = dir.toVector3f();
        if (d.lengthSquared() > 1.0e-6f) {
            d.normalize();
        }
        if (fase == 1) {
            // it goes through a thick one for several ticks: only the first opens the whole cloud
            float k = t - parede > .4f ? 1 : .3f;
            parede = t;
            terra.novelo(r, t, n((int) (14 * k)), a, 1.1f, 4, t, .06f, 1.1f, .5f, 0, new Vector3f(d).mul(5));
            ce.salta(r, t, n((int) (40 * k)), a, 5, d, 9, t, .02f, .5f, .035f, 1, 9, FreezaSubPecas.SEM_CHAO);
        } else if (fase == 2) {
            float z = cl(b / 2.7f, .45f, 1);
            esmaga = t;
            forte = z;
            baque.set(a);
            terra.roda(r, t, n(28), a, t + .01f, .05f, 2 * z, 9 * z, 4.6f * z, 1.4f, .78f * z, -1, 0);
            Vector3f q = new Vector3f(a).add(0, .2f, 0);
            ag.ouri(r, t, n(26), q, SOBE, .5f, 2.6f * z, .06f, t, .03f, .34f, 16, .3f, 0);
            ce.salta(r, t, n(50), q, 7 * z, SOBE, 6 * z, t, .02f, .7f, .04f, 1, 9, a.y);
            estala(a, 0xEDDBFF, .15f * z, 2, .2f * z, 4);
        } else if (fase == 3) {
            solta = t;
        } else if (fase == 4) {
            terra.roda(r, t, n(6), a, t, .08f, .5f, 3, 3, 1, .42f, 2.6f, angulo(-d.x, -d.z));
        }
    }

    @Override
    float fim() {
        return solta < 0 ? Math.max(falou + 1, INI + 5.5f) : Math.max(solta + 2.2f, esmaga + 1.7f);
    }

    @Override
    boolean quieto() {
        return solta >= 0 && t - solta > .4f && t - esmaga > 1.7f && t - parede > 1.2f;
    }

    @Override
    Vec3 centro() {
        return mundo(p);
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = solta < 0 ? cortado() ? th : -1 : t - solta;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, solta < 0 ? tc : solta, q);
        return true;
    }

    private float f, im;

    @Override
    void quadro(double agora) {
        LivingEntity e = vivo(alvo);
        if (e != null) {
            p.set(dele(e));
        }
        if (dt > 0) {
            ve.set(p).sub(foi).div(dt);
            foi.set(p);
        }
        float s = t - INI;
        f = (solta < 0 ? su(s / .22f) : Math.max(0, 1 - (t - solta) / .3f)) * corta;
        im = Math.max(exp(-(t - parede) * 7), exp(-(t - esmaga) * 6));
        float alto = e == null ? 1.8f : e.getBbHeight();
        if (solta < 0 && !cortado()) {
            for (int i = agora(r, 11 + 1.8f * Math.min(30, ve.length())); i > 0; i--) {
                Vector3f de = FreezaPecas.v3(p.x + (r.d() - .5) * .5, p.y + alto * r.d(), p.z + (r.d() - .5) * .4);
                ce.salta(r, t, 1, de, .7f, ve, -.05f, t, .02f, .45f, .022f, 1, -1.2f, FreezaSubPecas.SEM_CHAO);
            }
        } else if (solta >= 0 && !caiu && e != null && e.onGround()) {
            caiu = true;
            if (t - esmaga > .5f && temChao(p, 1)) {
                terra.roda(r, t, n(12), p, t, .05f, .5f, 3, 1.5f, .8f, .34f, -1, 0);
            }
        }
        raios.zera();
        if (f > .05f) {
            voltas(raios, p, alto, t, f);
        }
        brilha(new Vector3f(p).add(0, alto * .55f, 0), 1.1f * f + 1.2f * im * Math.max(f, su(1.5f - (t - esmaga))), 4, .5f);
        float q = t - esmaga;
        volLiga = false;
        if (q < 1.7f) {
            anel(baque, q, 1.6f, 8 * forte, 1.4f * forte, 12);
            dobra(new Vector3f(baque).add(0, .8f, 0), 5.5f * forte, .7f, q, .4f);
            v.set("uOnda", q * 20).set("uOndaF", .3f * forte * exp(-q * 4)).set("uVento", 1.4f * forte * exp(-q * 2.4f));
            poe("uImp", baque);
        } else {
            v.set("uOndaF", 0).set("uVento", 0);
        }
    }

    // The small bolts round who is held, all in other places every tick.
    static void voltas(Raiozinhos raios, Vector3f pes, float alto, float t, float f) {
        int tk = (int) (t * 20);
        for (int i = 0; i < 6; i++) {
            if (Math.sin((t * 20 + i * 3.7) * .9 + i) < -.2) {
                continue;
            }
            Vector3f de = FreezaPecas.v3(pes.x + (FreezaPecas.ha(tk + i) - .5) * .8, pes.y + .2 + (alto - .2) * FreezaPecas.ha(tk * 3 + i), pes.z + (FreezaPecas.ha(tk * 5 + i) - .5) * .6);
            raios.torto(de, tk, i, .55f + .35f * FreezaPecas.ha(tk + i * 7), .016f * f, .75f + .3f * FreezaPecas.ha(i + tk));
        }
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(ag.l, ce.l);
        raios.desenha(this);
    }

    @Override
    void frente() {
        if (f > .02f) {
            if (!FxAnchor.firstPersonSelf(alvo) && corpo.pega(this, vivo(alvo), false)) {
                corpo.desenha(this, cl(f * (.85f + .25f * sin(t * 31) + .5f * im), 0, 1.3f), 0);
            }
            if (!FxAnchor.firstPersonSelf(dono) && braco.pega(this, vivo(dono), true)) {
                braco.desenha(this, f * .75f, 0);
            }
        }
        soltos(terra.l);
    }

    @Override
    void livra() {
        super.livra();
        corpo.livra();
        braco.livra();
        raios.livra();
    }
}
