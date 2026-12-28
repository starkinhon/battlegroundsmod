// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.barbanegra.Terremoto;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Barba Negra's Terremoto das Trevas (forja/ults-camera/site/golpes/barbanegra.js): the black hole drinks the light of the sky,
// the tremor's punch CRACKS that sky like glass, and it falls in pieces with the day behind it, while the ground itself rolls
// outwards in one wave.
final class AtoTerremoto extends UltAto {
    private static final float NASCE = INI + .2f, TREVAS = INI + 2.2f, LUZ = INI + 2.55f, ESTOURA = INI + 3, FIMONDA = ESTOURA + 4.4f, DOMO = 15;

    private Vector3f g = new Vector3f(0, 0, 2.4f);
    private int fase;
    private int quebrou = -1;
    private Vector3f furo = new Vector3f(0, 7.1f, 0);
    private float tam, visto;
    private Mesh domo, cacos, quadro;
    private Terra terra;

    AtoTerremoto(int dono, Vec3 onde, double agora) {
        super("terremoto", dono, onde, agora);
        bloom = .28f;
        pe = rel(onde);
        rumoDe(entidade());
        g = la(0, 0, 2.4f);
        v.set("uAmb", .34f, .27f, .5f).set("uFogE", .13f, .07f, .19f).set("uDes", .45f).set("uOndaC", .6f, .8f, 1).set("uFog", 120, 200).set("uEsc", 0).set("uR", DOMO);
        poe("uImp", g);
    }

    // 0 the hole (every tick), 1 it is gone: the first punch, or he was stopped; 2 the dome (every tick); 3 the wave (every tick)
    void marca(int qual, Vec3 pos, double agora) {
        tempo(agora);
        if (qual == 1 && fase == 0) {
            // the punch leaves the hole on the ground in front of him; stopped, it says goodbye from where he stands. By the
            // place and not by the time: a computer that choked for a moment is behind the server
            Entity e = entidade();
            if (e == null ? t < TREVAS - .2f : Math.hypot(e.getX() - pos.x, e.getZ() - pos.z) < 1.2) {
                corta(agora);
                return;
            }
            fase = 1;
            acerta(agora, TREVAS);
            g = rel(pos);
            poe("uImp", g);
            double[][] w = Terremoto.ways(pos, 10);
            float[] a = new float[20];
            for (int i = 0; i < 10; i++) {
                a[i * 2] = (float) Math.atan2(Math.sin(w[i][0]), Math.cos(w[i][0]));
                a[i * 2 + 1] = (float) w[i][1];
            }
            v.set("uFisA", a);
        } else if (qual == 2 && fase == 1) {
            fase = 2;
            acerta(agora, LUZ);
        } else if (qual == 3 && fase < 3 && fase > 0) {
            fase = 3;
            acerta(agora, ESTOURA);
        }
        tempo(agora);
    }

    @Override
    float fim() {
        return ESTOURA + 8.2f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("barbanegra.terremoto");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("barbanegra.terremoto");
    }

    private static float onda(float t) {
        return 10 + 112 * cl((t - ESTOURA) / 4.4f, 0, 1);
    }

    @Override
    void quadro(double agora) {
        float q = t - ESTOURA;
        if (fase == 0 && t > TREVAS + .5f || fase < 3 && q > .5f) {
            corta(agora);
        }
        boolean no = cortado() && fase < 1, veio = !no, sol = fase == 3 && q > 0;
        BnFx.Furo f = BnFx.furo(dono);
        if (f != null) {
            furo = rel(f.pos());
            tam = f.r();
            visto = t;
        }
        // it is still there for a moment between two packets, and closes softly when he is stopped
        float vb = t < NASCE || fase > 0 ? 0 : su((t - NASCE) / .1f) * (no ? 1 - su(th / .3f) : t - visto < .3f ? 1 : 0);
        v.set("uFuroP", furo.x, furo.y, furo.z).set("uFuroS", vb <= .004f ? 0 : tam * 4.2f * (1 + .03f * (float) Math.sin(t * 16)) * (no ? 1 - su(th / .3f) : 1));
        v.set("uDark", .93f * su((tc - INI) / 1.1f) * (cortado() ? cc : 1) * (1 - su((q - 2.2f) / 3)));
        v.set("uBebe", (float) Math.pow(Math.max(0, Math.min(t, ESTOURA) - INI), 1.4) * .16f)
                .set("uSuga", (t < TREVAS ? su((t - NASCE) / .8f) : 1 - su((t - TREVAS) / .2f)) * (no ? cc : 1));
        boolean l2 = veio && fase >= 2 && t > LUZ;
        v.set("uTrinca", l2 ? .42f * eo((t - LUZ) / .22f, 2) + .62f * eo((q + .02f) / .3f, 2) : 0)
                .set("uBrV", l2 ? .5f + .9f * exp(-(t - LUZ) * 2) + (q > 0 ? 1.2f * exp(-q * 1.6f) : 0) : 0).set("uQueda", sol ? Math.max(0, (q - .5f) / 4.4f) : 0);
        if (l2) {
            v.set("uCorL", .72f, .9f, 1).set("uBola", g.x, g.y + 4 + (q > 0 ? 6 * su(q) : 0), g.z).set("uBr", 2).set("uAlc", q > 0 ? 44 : 22)
                    .set("uLuz", (q > 0 ? 1.5f * exp(-q * 1.7f) : .75f + .5f * exp(-(t - LUZ) * 9)) * corta);
        } else {
            v.set("uCorL", .55f, .3f, .95f).set("uBr", Math.max(.4f, tam)).set("uAlc", 15).set("uLuz", fase == 0 ? .75f * vb : veio ? .5f * exp(-(t - TREVAS) * 5) : 0);
            poe("uBola", furo);
        }
        if (fase >= 1 && t > TREVAS + 1.2f && quebrou < 0) {
            quebrou = solido(new Vector3f(g).sub(0, 2, 0)) ? 0 : 1;
        }
        v.set("uFis", veio && fase >= 1 ? 6 + 112 * cl((t - TREVAS) / 4.9f, 0, 1) : 0,
                veio && fase >= 1 && quebrou != 0 ? (1 - su((t - FIMONDA - .3f) / 2.6f)) * (cortado() ? cc : 1) : 0);
        v.set("uOnda", sol ? DOMO + 32 * eo(q / .9f, 2) : -1).set("uOndaF", sol ? .9f * (1 - su(q / .9f)) : 0);

        float r = onda(t), tb = t - TREVAS;
        volLiga = veio && fase >= 1 && tb > 0 && t < FIMONDA + 2 && !(cortado() && cc <= 0);
        ganhoVol = v.get("uCeuN") == 0 ? 1 : mx(1, .55f, noite);
        if (volLiga) {
            float rg = q > 0 ? Math.max(9 + 8 * eo(q / .3f, 2), r - 1) : 2 + 8 * eo(tb / .7f, 2);
            v.set("uRg", rg).set("uPo", su(tb / .2f) * (q > 0 ? .72f + .28f * su(q / .3f) : .72f) * (1 - su((q - 3.6f) / 2.4f)) * (cortado() ? cc : 1)).set("uTd", tb)
                    .set("uTinta", q > 0 ? 1.1f - .75f * su(q / 2) : 1.4f).set("uVS", g.x, g.y + 2, g.z, rg + 16).set("uPiso", g.y - 12);
            passos = 90;
        }
        float d = mx(1, .4f, noite);
        v.set("uFogE", .13f * d, .07f * d, .19f * d);
    }

    // The ground under the wave, before the scene is painted.
    @Override
    boolean terra() {
        float q = t - ESTOURA;
        if (fase < 2 || q > 4.6f || cortado()) {
            if (terra != null) {
                terra.livra();
                terra = null;
            }
            return false;
        }
        if (terra == null) {
            terra = new Terra(ancora, g, quebrou == 0 ? 0 : 12, 134);
        }
        float r = onda(t);
        terra.anda(r);
        if (fase < 3 || q <= 0) {
            return false;
        }
        terra.desenha(v, r + 1.5f, 10 * (1 - r / 170) * su(q / .25f) * (1 - su((q - 3.9f) / .6f)), 7.5f, quebrou != 0);
        return true;
    }

    @Override
    void malhas() {
        float q = t - ESTOURA;
        if (v.get("uFuroS") > .01f) {
            if (quadro == null) {
                quadro = UltGl.quad();
            }
            desenha("bn_furo", quadro, 0, UltGl.ALFA, new Vals().set("uP", furo.x, furo.y, furo.z).set("uS", v.get("uFuroS")).set("uA", 1).set("uTb", t - NASCE));
        }
        float k = (t - LUZ) / .5f, z = q > 0 ? q / .7f : -1;
        if (fase >= 2 && k > 0 && z < 1 && !cortado()) {
            if (domo == null) {
                domo = UltGl.sphere(96, 64);
            }
            float R = z < 0 ? 1 + (DOMO - 1) * eo(k, 2.4f) : DOMO + 30 * eo(z, 2);
            desenha("bn_domo", domo, 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(g).scale(R, R * (z < 0 ? .62f : .62f - .12f * z), R))
                    .set("uA", z < 0 ? Math.min(1, k * 5) : Math.max(0, 1 - (float) Math.pow(z, 1.3))).set("uK", eo((t - LUZ - .12f) / .33f, 2)));
        }
        if (fase == 3 && q > 0 && q < 2.7f) {
            if (cacos == null) {
                cacos = estilhaco();
            }
            desenha("bn_caco", cacos, 0, UltGl.ALFA, new Vals().set("uTc", q));
        }
    }

    // The dome in pieces: each one with its own shape, size, turn and life.
    private static Mesh estilhaco() {
        UltGl.Sorte r = new UltGl.Sorte(12);
        int n = 420;
        float[] p = new float[n * 9], a = new float[n * 12], ve = new float[n * 12], gi = new float[n * 9];
        int[] ix = new int[n * 3];
        for (int i = 0; i < n; i++) {
            double an = r.d() * 6.283, e = .04 + r.d() * 1.35;
            float dx = (float) (Math.cos(an) * Math.cos(e)), dy = (float) Math.sin(e), dz = (float) (Math.sin(an) * Math.cos(e));
            float s = .25f + (float) Math.pow(r.d(), 3) * 2.2f, pw = 16 + r.f() * 34, vida = 1.1f + r.f() * 1.5f, r0 = r.f() * 6, r1 = (r.f() - .5f) * 11, r2 = r.f() * 6;
            for (int j = 0; j < 3; j++) {
                int o = i * 3 + j;
                double w = j * 2.094 + (r.d() - .5) * 1.3, l = .45 + r.d() * .75;
                p[o * 3] = (float) (Math.cos(w) * l);
                p[o * 3 + 1] = (float) (Math.sin(w) * l);
                a[o * 4] = dx * DOMO;
                a[o * 4 + 1] = dy * DOMO * .62f;
                a[o * 4 + 2] = dz * DOMO;
                a[o * 4 + 3] = s;
                ve[o * 4] = dx * pw;
                ve[o * 4 + 1] = 5 + dy * pw * .8f;
                ve[o * 4 + 2] = dz * pw;
                ve[o * 4 + 3] = vida;
                gi[o * 3] = r0;
                gi[o * 3 + 1] = r1;
                gi[o * 3 + 2] = r2;
                ix[o] = o;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(3, 4, a).data(4, 4, ve).data(5, 3, gi);
    }

    @Override
    void livra() {
        for (Mesh m : new Mesh[] {domo, cacos, quadro}) {
            if (m != null) {
                m.free();
            }
        }
        domo = cacos = quadro = null;
        if (terra != null) {
            terra.livra();
            terra = null;
        }
    }

    @Override
    void camera(Lente c, float n) {
        float abre = n * lento((t - INI - .05f) / .9f) * (1 - lento((t - INI - 1.9f) / .5f)), k = n * eo((t - ESTOURA) / 2.4f, 2.2f), w = 1 - lento((t - FIMONDA + 1) / 2.2f);
        float p1 = n * tranco(t - TREVAS, 6), p2 = n * tranco(t - LUZ, 6), tr = t > ESTOURA ? n * exp(-(t - ESTOURA) * 3.2f) * su((t - ESTOURA) / .06f) : 0;
        c.d = 4 + 3.1f * abre + 7 * k * w - .7f * p1 - .9f * p2;
        c.lado = .95f + .5f * abre + .5f * k * w;
        c.alto = .15f - .1f * abre + 4.6f * k * w;
        c.sobe = 15 * abre;
        c.orb = .55f;
        c.fov = 70 + 5 * abre + 12 * k * w - 5 * p1 - 6 * p2 + 7 * tr;
    }
}
