// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.NrFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Selo;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiRig;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Ninken (B): the seal is written, strokes of blood running from his hand to the place he aims, closing a wheel and opening eight arms,
// one for each dog. Somebody steps on it, the earth shakes and each dog breaks the ground at the end of its arm in the white smoke of a
// summoning. The dogs themselves are the ones of before (NrFx).
final class AtoCaes extends AtoKakashi {
    private static final float PU = KakashiRig.BLOCK;
    private static final float[] TAM = {.55f, 1.25f, .85f, .8f, .82f, .9f, .88f, .86f};
    private final int id;
    private final Vector3f c = new Vector3f(pe);
    private final Fumo sobe = fumo(Fumo.branca()), some = fumo(Fumo.branca()), terra = fumo(Fumo.terra(.6f));
    private final Cacos chuta = cacos(new Cacos(130, 10, 0, false, TERRA));
    private final float[] alto = new float[8];
    private Selo selo;
    private float bate = -1, pega = -1, sai = -1;

    AtoCaes(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(KakashiNet.CAES, dono, pos, dir, 12, agora);
        this.id = id;
        // the ground of each dog as it was, not the hole it digs
        for (int i = 0; i < 8; i++) {
            Vector3f q = cova(i);
            alto[i] = chao(q.x, q.z, c.y, 1.6f);
        }
    }

    private static double ang(int i) {
        return i / 8.0 * Math.PI * 2 + .3;
    }

    private static float atraso(int i) {
        return .04f * i + .02f * (i * 5 % 3);
    }

    private Vector3f cova(int i) {
        return mais(c, cos(ang(i)) * 2.6 * PU, 0, sin(ang(i)) * 2.6 * PU);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KK_SEAL && id == this.id;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float o) {
        if (fase == 1) {
            bate = t;
            Vector3f m = rel(pos);
            m.y = chao(m.x, m.z, m.y, 2);
            selo = new Selo(this, m, c);
            for (int i = 0; i < 7; i++) {
                double a = i * .9;
                terra.um(t, mais(m, cos(a) * .3, .06, sin(a) * .3), KakashiPecas.v3(cos(a) * 2, .3, sin(a) * 2), t + .02f * r.f(), .5f + .3f * r.f(), .2f + .2f * r.f(), m.y + .03f);
            }
        } else if (fase == 2) {
            pega = t;
            for (int i = 0; i < 8; i++) {
                Vector3f q = cova(i);
                q.y = alto[i];
                float s = .75f + .35f * TAM[i];
                for (int k = 0; k < n(6); k++) {
                    double a = k * 2.4 + i;
                    sobe.um(t, mais(q, cos(a) * .3, .25 + .3 * r.d(), sin(a) * .3), KakashiPecas.v3(cos(a) * (1.2 + r.d()), .8 + 1.8 * r.d(), sin(a) * (1.2 + r.d())), t + atraso(i) + .02f * k * r.f(), .45f + .5f * r.f(), (.30f + .36f * r.f()) * s, q.y + .03f);
                }
                for (int k = 0; k < n(3); k++) {
                    double a = r.d() * 6.28;
                    terra.um(t, mais(q, cos(a) * .4, .1, sin(a) * .4), KakashiPecas.v3(cos(a) * 2.2 + cos(ang(i)), .4 + .5 * r.d(), sin(a) * 2.2 + sin(ang(i))), t + atraso(i) + .04f * r.f(), .7f + .6f * r.f(), .25f + .3f * r.f(), q.y + .03f);
                }
            }
            for (int i = 0; i < n(12); i++) {
                double a = r.d() * 6.28;
                terra.um(t, mais(c, cos(a) * .8, .08, sin(a) * .8), KakashiPecas.v3(cos(a) * 1.2, .3, sin(a) * 1.2), t + .5f + 2.3f * r.f(), .6f + .5f * r.f(), .18f + .22f * r.f(), c.y + .03f);
            }
        } else if (fase == 3) {
            sai = t;
            Vector3f q = rel(pos);
            for (int i = 0; i < 8; i++) {
                float s = .75f + .35f * TAM[i];
                Vector3f p = i == 0 ? mais(q, 0, 1.9, 0) : mais(q, cos(ang(i)) * 1.25 * PU, .4, sin(ang(i)) * 1.25 * PU);
                for (int k = 0; k < n(6); k++) {
                    double a = k * 2.4 + i;
                    some.um(t, mais(p, cos(a) * .25, .3 * r.d(), sin(a) * .25), KakashiPecas.v3(cos(a) * (1 + r.d()), .5 + 1.2 * r.d(), sin(a) * (1 + r.d())), t + .02f * i * r.f(), .5f + .6f * r.f(), (.28f + .34f * r.f()) * s, q.y + .03f);
                }
            }
        }
    }

    @Override
    float fim() {
        return sai >= 0 ? sai + 1.6f : falou + (pega >= 0 ? 5 : 1.6f);
    }

    // written and waiting for somebody: nothing of the place changes
    @Override
    boolean quieto() {
        return bate >= 0 && pega < 0 && t > bate + .8f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        NrFx.Ponto o = NrFx.ponto(SubNet.KK_SEAL, id, UltCena.parcial());
        if (o != null && !o.fim() && pega < 0) {
            falou = t;
        }
        chuta.em(t, (i, p) -> {
            int k = i % 8;
            Vector3f q = cova(k);
            if (bate < 0) {
                return false;
            }
            if (i < 40) {
                // the earth stirs where each will come from
                float u = t - bate - .55f - .33f * h(i, 41), vi = .16f + .1f * h(i, 42);
                if (u < 0 || u > vi || cortado()) {
                    return false;
                }
                float a = h(i, 43) * 6.28f;
                p[0] = q.x + cos(a) * (.15f + u);
                p[1] = alto[k] + .04f + 2.2f * u - 9 * u * u;
                p[2] = q.z + sin(a) * (.15f + u);
                p[3] = .025f + .03f * h(i, 44);
                return true;
            }
            float u = t - pega - atraso(k) - .03f * h(i, 45), vi = .8f + .6f * h(i, 46);
            if (pega < 0 || u < 0 || u > vi) {
                return false;
            }
            float a = h(i, 47) * 6.28f, V = 1 + 3 * h(i, 48);
            p[0] = q.x + cos(a) * V * u;
            p[1] = alto[k] + Math.max(.04f, .1f + (3 + 4 * h(i, 49)) * u - 10 * u * u);
            p[2] = q.z + sin(a) * V * u;
            p[3] = (.03f + .06f * h(i, 50)) * (1 - Math.max(0, u / vi - .7f) / .3f);
            return true;
        });
        v.set("uLuz", 0).set("uVento", 0);
    }

    @Override
    void frente() {
        if (selo != null) {
            float qt = t - pega;
            for (int i = 0; i < 8; i++) {
                selo.cava(i, pega >= 0 && qt > atraso(i) && !solido(cova(i).add(0, -.5f, 0)));
            }
            float op = (cortado() ? Math.max(0, 1 - th / .25f) : 1) * (pega >= 0 ? 1 - .7f * su(qt / 3) : 1) * (sai >= 0 ? 1 - su((t - sai) / .5f) : 1);
            selo.desenha(this, su((t - bate) / .5f), pega >= 0 && sai < 0 ? 1 : pega < 0 && t > bate + .5f ? .18f : 0, op);
        }
        super.frente();
    }

    @Override
    void livra() {
        super.livra();
        if (selo != null) {
            selo.livra();
        }
    }
}
