// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Supernova (X): five orbs boil round him with a tail of blood; the one that takes a blow comes apart where it is; pressed again each one
// shrinks into an urchin and long thin needles shoot out of it.
final class AtoSupernova extends AtoChoso {
    private static final float GIRO = 1.8f;

    private final Casca orbes = new Casca("ch_orbes", 56, 72, 5, UltGl.SOLIDA), fios = ChosoPecas.fios(14);
    private final Lote agulhas = new Lote("ch_agulha", UltGl.SOLIDA, 0, () -> Fogo.tubo(10, 6), 3, 4, 5, 4, 4, 4);
    private final Espaco e = new Espaco();
    private int tem = 31;
    // how far they have turned; burst and over
    private float giro, tb = -1, acabou = -1, alto = 1.04f;
    private final Vector3f pe0 = new Vector3f();

    AtoSupernova(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(ChosoNet.SUPERNOVA, dono, pos, dir, agora);
        lote(agulhas);
        pe0.set(pes());
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float fim) {
        if (kind != SubNet.BLOOD_ORBS || id != dono) {
            return false;
        }
        falou = t;
        if (fim >= 1) {
            if (tb < 0 && acabou < 0) {
                // he was stopped: what is left of them falls
                acabou = t;
                larga();
            }
        } else if (tb < 0) {
            tem &= (int) a;
            float erro = b - giro;
            giro += Math.abs(erro) > .5f ? erro : erro * .2f;
        }
        return true;
    }

    private Vector3f orbe(int i) {
        double a = giro + i / 5.0 * Math.PI * 2;
        return new Vector3f(pe0).add((float) Math.cos(a) * 1.3f, alto, (float) Math.sin(a) * 1.3f);
    }

    private void larga() {
        for (int i = 0; i < 5; i++) {
            if ((tem & 1 << i) != 0 && nasce(i) > .3f) {
                punhado(16, orbe(i), CIMA, t, 2, 1, .055f, .3f, .03f, 1.3f);
            }
        }
        tem = 0;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && (tem & 1 << (int) b) != 0) {
            Vector3f o = orbe((int) b), fora = new Vector3f(o).sub(pe0.x, o.y, pe0.z).normalize();
            tem &= ~(1 << (int) b);
            punhado(40, o, new Vector3f(fora).mul(.55f).add(0, .2f, 0), t, 5.5f, .9f, .055f, .2f, .05f, 1.3f);
            lencol(o, new Vector3f(fora).add(0, .15f, 0), .85f, .35f, 3.3f, .34f, .5f);
        } else if (fase == 2 && tb < 0) {
            tb = t;
            tem = (int) b;
            giro = c;
            estoura();
        }
    }

    private void estoura() {
        for (int i = 0; i < 5; i++) {
            if ((tem & 1 << i) == 0) {
                continue;
            }
            Vector3f o = orbe(i);
            float piso = piso(o.x, o.z, o.y);
            for (int j = 0, q = n(26); j < q; j++) {
                double y = 1 - 2 * (j + .5) / q, s = Math.sqrt(1 - y * y), a = j * 2.39996 + i * 1.3 + r.d() * .4;
                Vector3f d = KamePecas.v3(Math.cos(a) * s, y * .62 + .06, Math.sin(a) * s).normalize();
                float l = 1 + 2.6f * (float) Math.pow(r.d(), 1.5);
                if (d.y < 0) {
                    l = Math.min(l, Math.max(.2f, (o.y - piso - .03f) / -d.y));
                }
                float quando = t + .035f + .05f * r.f(), dura = .34f + .2f * r.f();
                agulhas.mais(t, quando, dura, o.x, o.y, o.z, r.f(), d.x, d.y, d.z, quando, l, dura, .034f + .034f * r.f(), 0);
                if (r.f() < .8f) {
                    for (int k = 0; k < 3; k++) {
                        gotas.uma(t, anda(o, d, l * (.35f + .65f * r.f())), new Vector3f(d).mul(2 + 5 * r.f()).add(0, .6f, 0), t + .14f + .14f * r.f(), 1 + .5f * r.f(), .018f + .035f * r.f() * r.f());
                    }
                }
            }
            punhado(12, o, new Vector3f(0, .3f, 0), t + .02f, 5, 1, .05f, .2f, .03f, 1.3f);
        }
        quadros("b", COR, new Vector3f(pe0).add(0, 1, 0));
    }

    @Override
    void corta(double agora) {
        if (!cortado()) {
            larga();
        }
        super.corta(agora);
    }

    @Override
    float fim() {
        return tb >= 0 ? tb + 1.9f : acabou >= 0 ? acabou + 1.6f : falou + 1.5f;
    }

    private float nasce(int i) {
        return su((n - 3 - i * 2) / 9);
    }

    @Override
    void quadro(double agora) {
        LivingEntity l = vivo();
        if (tb < 0) {
            giro += GIRO * dt;
            if (l != null) {
                pe0.set(pes());
                alto = l.getBbHeight() * .578f;
            }
        } else {
            empurra(new Vector3f(pe0).add(0, alto, 0), 4.6f, .55f, t - tb, .3f);
        }
        e.poe(pe0, 0, 1);
    }

    @Override
    void sangue() {
        LivingEntity l = vivo();
        Vector3f m = l == null ? new Vector3f(0, alto, 0) : maos(l).sub(pe0);
        float q = t - tb;
        if (n > 3 && tem != 0 && (tb < 0 || q < .2f)) {
            float[] vida = new float[5];
            for (int i = 0; i < 5; i++) {
                vida[i] = (tem & 1 << i) != 0 ? nasce(i) : 0;
            }
            orbes.u.set("uV", vida[0], vida[1], vida[2], vida[3]).set("uV5", vida[4]).set("uAn", giro).set("uH", m.x, m.y, m.z).set("uZ", tb < 0 ? 0 : su(q / .16f * 1.5f) * (olhos ? .5f : 1)).set("uY", alto);
            orbes.desenha(this, e);
        }
        if (n > 1 && n < 18 && tb < 0 && !olhos) {
            poe(fios.u, "uB", pe0);
            fios.u.set("uC", pe0.x + rx * .25f, pe0.y + alto + .1f, pe0.z + rz * .25f).set("uK", su(n / 4) * (1 - su((n - 11) / 6)), t * 1.6f, .03f, 1.2f);
            fios.desenha(this, null);
        }
        soltos(agulhas);
    }

    @Override
    void livra() {
        super.livra();
        orbes.livra();
        fios.livra();
    }
}
