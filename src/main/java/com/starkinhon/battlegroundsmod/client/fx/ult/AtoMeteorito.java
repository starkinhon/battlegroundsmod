// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Meteorito de Sangue (B): the blood climbs from his arm and clots over the palm in plates of dark crust with wet cracks; it turns in the
// air letting ribbons go, and where it falls the crust breaks into real pieces and the wet heart bursts along the ground.
final class AtoMeteorito extends AtoChoso {
    private static final float MAOS = 7;
    private static final Vector3f EIXO = new Vector3f(.86f, .3f, -.4f).normalize();

    private final int bola;
    private final Casca pedra = new Casca("ch_meteoro", 40, 56, 1, UltGl.SOLIDA), rabo = new Casca("ch_rabo", 60, 16, 3, UltGl.SOLIDA), fios = ChosoPecas.fios(16, 0, .8f, .12f, .22f);
    // thrown, down, gone with no blow
    private float tf = -1, tc = -1, some = -1, dura = 1, pico;
    private final Vector3f de = new Vector3f(), para = new Vector3f(), vai = new Vector3f(), c = new Vector3f(), antes = new Vector3f(), sai = new Vector3f();
    private final Segue visto = new Segue();
    // held in the air by another power
    private boolean preso;

    AtoMeteorito(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super(ChosoNet.METEORITO, dono, pos, dir, agora);
        this.bola = bola;
        pedra.u.set("uEi", EIXO.x, EIXO.y, EIXO.z);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float fim) {
        if (kind != SubNet.METEOR || id != bola) {
            return false;
        }
        falou = t;
        if (tf >= 0 && tc < 0) {
            Vector3f p = rel(pos);
            visto.vai(t, p);
            if (dir.lengthSqr() > .01) {
                preso = false;
                vai.set(vec(dir)).add(de);
            } else if (fim < 1) {
                preso = true;
            }
        }
        if (fim >= 1 && tc < 0 && some < 0) {
            some = t;
            if (n > 2) {
                punhado(70, c, CIMA, t, 5, 1, .09f, .6f, .04f, 1.5f);
                cascas(c, 22, 4);
            }
        }
        return true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float alto) {
        if (fase == 1 && tf < 0) {
            tf = t;
            sai.set(c);
            de.set(rel(pos));
            vai.set(vec(dir)).add(de);
            para.set(vai);
            dura = Math.max(1, b) * .05f;
            pico = alto;
        } else if (fase == 2 && tc < 0) {
            tc = t;
            c.set(rel(pos));
            cai(b > .5f);
        }
    }

    private void cascas(Vector3f p, int q, float forca) {
        for (int i = n(q); i > 0; i--) {
            double a = r.d() * 6.283, f = forca * (.45 + r.d());
            Vector3f o = KamePecas.v3(p.x + Math.cos(a) * .4, p.y + .3 + .5 * r.d(), p.z + Math.sin(a) * .4), v = KamePecas.v3(Math.cos(a) * f, forca * (.45 + r.d()), Math.sin(a) * f);
            pedras.uma(t, o, v, t, 2 + .5f * r.f(), .07f + .17f * r.f() * r.f(), piso(o.x + v.x * .6f, o.z + v.z * .6f, o.y), r.f() < .75f ? new float[] {.17f, .030f, .030f} : new float[] {.34f, .020f, .028f});
        }
    }

    // The hole it digs, that is only there a moment later.
    private boolean furo;

    @Override
    float piso(float x, float z, float y) {
        float g = super.piso(x, z, y);
        float d = (x - c.x) * (x - c.x) + (z - c.z) * (z - c.z);
        return furo && tc >= 0 && t - tc < .1f && d < 5 && g > c.y - .5f ? g - 1.3f * (1 - d / 5) : g;
    }

    private void cai(boolean abre) {
        furo = abre;
        Vector3f p = new Vector3f(c).add(0, .3f, 0);
        punhado(190, p, new Vector3f(0, .55f, 0), t, 11, 1.1f, .12f, .8f, .05f, 1.8f);
        cascas(c, 64, 7);
        for (int i = n(70); i > 0; i--) {
            double a = r.d() * 6.283, f = 2 + 6 * r.d(), x = Math.cos(a), z = Math.sin(a);
            Vector3f o = KamePecas.v3(c.x + x * 1.4, c.y, c.z + z * 1.4);
            pedras.uma(t, o, KamePecas.v3(x * f, 4 + 6 * r.d(), z * f), t, 1.7f + .5f * r.f(), .06f + .16f * r.f() * r.f(), piso(o.x + (float) x * 2, o.z + (float) z * 2, o.y));
        }
        // (they open from the rim of the hole)
        lencois.um(new Vector3f(c).add(0, .1f, 0), new Vector3f(.08f, 1, -.1f), 3.7f, .62f, 5.7f, t, .75f, .45f, c.y);
        lencois.um(new Vector3f(c).add(.1f, .2f, 0), new Vector3f(-.25f, 1, .2f), 2.1f, 1.35f, 14.2f, t + .02f, .65f, .5f, c.y);
        po.nuvem(r, t, new Vector3f(c).add(0, .1f, 0), 34, 1.6f, 8.5f, t, .75f, 1.3f, .9f);
        po.nuvem(r, t, p, 10, .9f, 2, t, .8f, 1.5f, 7);
        quadros("b", COR, p);
    }

    @Override
    void corta(double agora) {
        if (tf < 0 && !cortado()) {
            super.corta(agora);
        }
    }

    @Override
    float fim() {
        return tc >= 0 ? tc + 2.6f : some >= 0 ? some + 2 : falou + 1.2f;
    }

    private float u() {
        return cl((t - tf) / dura, 0, 1);
    }

    private Vector3f arco(float u) {
        return new Vector3f(de).lerp(para, u).add(0, 4 * pico * u * (1 - u), 0);
    }

    @Override
    Vec3 ondeLuz() {
        return mundo(c).add(0, 1, 0);
    }

    @Override
    void quadro(double agora) {
        antes.set(c);
        LivingEntity e = vivo();
        if (tf < 0) {
            if (e != null) {
                Vector3f m = osso(e, 0, 0, -10, 0);
                if (m == null) {
                    // through his own eyes it grows up and to the right, out of the way
                    Vec3 o = e.getViewVector(UltCena.parcial()), l = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
                    c.set(rel(e.getEyePosition(UltCena.parcial()))).add((float) (o.x * 1.5 - l.z * .95), (float) o.y * 1.5f + .25f, (float) (o.z * 1.5 + l.x * .95));
                } else {
                    c.set(m).add(0, mx(.35f, .72f, su(n / MAOS)), 0);
                }
            }
            return;
        }
        if (tc < 0 && some < 0) {
            para.lerp(vai, Math.min(1, dt * 18));
            c.set(preso ? visto.onde(t) : arco(u()));
            // from where his hand was drawn
            float k = 1 - su((t - tf) / .18f);
            if (k > 0 && !preso) {
                c.add((sai.x - de.x) * k, (sai.y - de.y) * k, (sai.z - de.z) * k);
            }
            Vector3f vel = dt > .001f ? new Vector3f(c).sub(antes).div(dt) : new Vector3f();
            for (int i = agora(r, 110); i > 0; i--) {
                gotas.uma(t, new Vector3f(c).add((r.f() - .5f) * .8f, (r.f() - .5f) * .8f, (r.f() - .5f) * .8f), new Vector3f(vel).mul(.35f).add((r.f() - .5f) * 1.4f, (r.f() - .5f) * 1.4f, (r.f() - .5f) * 1.4f), t, 1.6f, .025f + .055f * r.f() * r.f());
            }
        } else if (tc >= 0) {
            empurra(new Vector3f(c).add(0, .6f, 0), 4, .6f, t - tc, .3f);
        }
    }

    @Override
    void sangue() {
        if (tc >= 0 || some >= 0) {
            return;
        }
        if (n > .6f) {
            float r0 = tf < 0 ? .12f + .58f * su(n / MAOS) : .7f, perto = olhos ? tf < 0 ? .45f : mx(.45f, 1, su((t - tf) / .25f)) : 1;
            poe(pedra.u, "uC", c);
            pedra.u.set("uBo", r0 * perto, su((n - 2.5f) / 5), t * 7.5f);
            pedra.desenha(this, null);
        }
        if (tf >= 0 && !preso && !(olhos && t < tf + .15f)) {
            poe(rabo.u, "uDe", de);
            poe(rabo.u, "uPa", para);
            rabo.u.set("uI", u(), pico, su((t - tf) / .2f), 0);
            rabo.desenha(this, null);
        }
        if (tf < 0 && n > .3f && !olhos) {
            poe(fios.u, "uB", new Vector3f(c).add(-rx * .25f, -1.4f, -rz * .25f));
            poe(fios.u, "uC", c);
            fios.u.set("uK", su(n / 1.5f) * (1 - su((n - 5) / 2)), t * 2.4f, .045f, 1.4f);
            fios.desenha(this, null);
        }
    }

    @Override
    void livra() {
        super.livra();
        pedra.livra();
        rabo.livra();
        fios.livra();
    }
}
