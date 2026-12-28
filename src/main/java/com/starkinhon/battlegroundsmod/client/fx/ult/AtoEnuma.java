// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.gg.GgUlt;

import net.minecraft.world.phys.Vec3;

// Gilgamesh's Enuma Elish (forja/ults-camera/site/golpes/gilgamesh.js): the storm closes from the eye outwards and turns round
// it, the whirl and the beam light the place in red, and the blast at the end lifts a ring of earth. Ea, the portal, the crowns
// of blood and the tear are GgUlt's, as they were.
final class AtoEnuma extends UltAto {
    private static final float LB = 104, BL = 28 * .0586f;

    private GgUlt.Espada ea;
    // when each thing of the server's came, in seconds since the call
    private float corte = -1, chega = -1, rasga = -1, fecha = -1, t0 = -1;
    private Vector3f fim = new Vector3f(), fenda = new Vector3f(), guarda = new Vector3f(), ponta = new Vector3f();
    private float giraA, correA, giraC, antes = -1;
    private int abriu = -1, cavou = -1;

    AtoEnuma(int dono, Vec3 onde, double agora) {
        super("enuma", dono, onde, agora);
        bloom = .34f;
        pe = rel(onde);
        v.set("uAmb", .62f, .36f, .42f).set("uFogE", .36f, .10f, .12f).set("uDes", .3f).set("uOndaC", 1, .4f, .32f).set("uFog", 150, 215).set("uEsc", .8f)
                .set("uBl", BL).set("uRx", 65).set("uHead", 1e5f).set("uTail", -99);
        rumoDe(entidade());
    }

    void marca(int qual, Vec3 pos, double agora) {
        tempo(agora);
        float T = t - INI;
        switch (qual) {
            case 3 -> {
                chega = T;
                fim = rel(pos).sub(0, 9, 0);
            }
            case 4 -> {
                rasga = T;
                fenda = rel(pos);
            }
            case 5 -> {
                fecha = T;
                fenda = rel(pos);
            }
            default -> {
            }
        }
    }

    @Override
    float fim() {
        return INI + (fecha >= 0 ? fecha + 3.45f : corte >= 0 ? corte + 10 : 16.4f);
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("gilgamesh.enuma");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("gilgamesh.enuma");
    }

    @Override
    boolean semAnel() {
        return true;
    }

    @Override
    Vec3 centro() {
        return ancora.add(rx * 40, 0, rz * 40);
    }

    private static float cresce(float T) {
        return T < 3 ? 0 : .86f * eo((T - 3) / .62f, 2.6f) + .14f * su((T - 3.3f) / 2);
    }

    private static float ei(float x, float p) {
        return (float) Math.pow(cl(x, 0, 1), p);
    }

    private static float cab(float s) {
        return LB * 1.12f * eo(s / 1.15f, 2);
    }

    private void lugar(Vector3f o, Vector3f para, float comprido, float raio) {
        Vector3f z = new Vector3f(para).normalize(), x = new Vector3f(0, 1, 0).cross(z);
        if (x.lengthSquared() < 1.0e-3f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        poe("uO", o);
        poe("uX", x);
        poe("uY", new Vector3f(z).cross(x));
        poe("uZ", z);
        v.set("uL", comprido).set("uRv", raio);
    }

    @Override
    void quadro(double agora) {
        GgUlt.Espada e = GgUlt.espada(dono);
        if (e != null) {
            if (ea == null) {
                rumo(-Math.sin(e.yaw()), Math.cos(e.yaw()));
                pe = rel(e.pe());
            }
            ea = e;
            if (e.parou()) {
                corta(agora);
            } else if (Math.abs(t - INI - e.t()) > .08f && !cortado()) {
                acerta(agora, INI + (float) e.t());
                tempo(agora);
            }
            if (e.corte() >= 0 && corte < 0) {
                corte = (float) (e.t() - e.corte());
                rumo(e.rumo().x, e.rumo().z);
                fim = la(0, 0, 82);
                fenda = la(0, 13, 58);
            }
            guarda = rel(e.guarda());
            ponta = rel(e.ponta());
        } else if (t > INI + 1 && corte < 0) {
            corta(agora);
        }
        boolean veio = !cortado();
        float T = t - INI, Tc = tc - INI, dt = antes < 0 ? 0 : cl(T - antes, 0, .1f), s = corte < 0 ? -1 : T - corte;
        antes = T;
        float gr = cresce(T), out = 1 - ei((T - 5.5f) / .6f, 2.4f);
        float k = su(fecha < 0 ? (Tc - 2.75f) * .42f : 1 - (Tc - fecha) * .32f) * cc;
        giraC += dt * k * .9f;
        giraA += dt * (T < 2 ? 0 : 3 + 6 * gr + 9 * (1 - out));
        correA += dt * (T < 2 ? 0 : 2 + 2.6f * gr + (T < 3 ? 2.5f * su((T - 2.72f) / .22f) : 0));
        v.set("uK", k).set("uGi", giraC % 6283).set("uDark", k * .95f);

        // the volumes: the whirl on the blade and up, then the beam, then the blast
        v.set("uFade", 0).set("uVt", 0).set("uPoe", 0);
        if (T > 2 && T < 6.42f && s < 0) {
            float hug = su((T - 2) / .7f), aq = T < 3 ? .5f * su((T - 2.72f) / .22f) : .5f * Math.max(0, 1 - (T - 3) * 5), g2 = gr * out, sm = Math.max(T - 6.1f, 0) * 2 + aq;
            Vector3f dir = ea == null ? new Vector3f(0, 1, 0) : new Vector3f(ea.dir());
            lugar(guarda, dir.lerp(new Vector3f(0, 1, 0), .75f * g2), BL * 1.25f + 72 * g2, .16f + 31 * (float) Math.pow(g2, 1.25));
            v.set("uMode", 0).set("uSpin", giraA).set("uFlow", correA).set("uHead", 1e5f).set("uTail", -99)
                    .set("uFade", hug * (.42f + .58f * su((T - 2.7f) / .3f)) * (1 + sm) * corta).set("uHeat", .75f + .4f * gr + .5f * (1 - out));
        } else if (veio && s >= 0 && s < 2.62f) {
            float sq = ei((s - 2.34f) / .28f, 2.2f), raio = 18.5f * (.45f + .55f * eo(s / .9f, 2)) * (1 + .05f * (float) Math.sin(T * 23)) * (1 - .86f * sq);
            Vector3f ate = ea == null || ea.de() == null ? la(0, 2.7f + .03f * LB, 2.4f + LB * 1.12f)
                    : rel(ea.de()).add(new Vector3f(ea.rumo()).mul(ea.longe() * 1.12f));
            lugar(guarda, ate.sub(guarda), LB * 1.12f, raio * 1.12f);
            v.set("uMode", 1).set("uHead", Math.max(2, cab(s))).set("uTail", -30).set("uSpin", s * 6.5f).set("uFlow", s * 5.5f).set("uHeat", 1.05f + 1.2f * sq)
                    .set("uFade", 1 + sq);
        }
        float qx = chega < 0 ? -1 : T - chega;
        if (veio && qx > 0 && qx < 8) {
            v.set("uVt", qx).set("uKx", Math.min(1, qx / 3.45f)).set("uPoe", su(qx / .3f) * (1 - su((qx - 2.5f) / 5)));
            poe("uE", new Vector3f(fim).add(0, .1f, 0));
        }
        volLiga = v.get("uFade") > .003f || v.get("uVt") > 0;
        // smoke has no light of its own at night, fire does
        ganhoVol = 1;

        // light: on the sword, then running with the beam, then in the tear
        v.set("uLuz", 0).set("uBr", .8f).set("uCorL", 1, .2f, .17f);
        float oq = rasga < 0 ? -1 : T - rasga, of = fecha < 0 ? -1 : T - fecha;
        if (T > 1.7f && s < 0 && T < 7) {
            poe("uBola", T > 3 ? new Vector3f(ponta).add(0, 6 * gr * out, 0) : ponta);
            v.set("uLuz", (.3f + .45f * gr) * su((T - 1.7f) / .8f) * (1 - .55f * su((T - 5.5f) / .5f)) * corta).set("uAlc", 7 + 15 * gr);
        } else if (veio && s >= 0 && oq < 0 && s < 3.2f) {
            poe("uBola", la(0, 8, Math.min(cab(s) * .7f, 62)));
            v.set("uBr", 5).set("uLuz", 1.5f * (.55f + .6f * exp(-s * 4)) * (.25f + .75f * su(s / .25f)) * (1 - su((s - 2.7f) / .5f))).set("uAlc", 30);
        } else if (veio && oq >= 0) {
            poe("uBola", fenda);
            v.set("uBr", 5).set("uAlc", 32).set("uLuz", (su(oq / .2f) + .7f * exp(-oq * 3)) * (1 - su((oq - 3.6f) / .5f)) + (of > 0 ? 1.9f * exp(-of * 1.7f) : 0));
        } else if (T > .4f && T < 1.7f && ea != null) {
            float op = T < .25f ? 0 : T < 1.6f ? eo((T - .25f) / .45f, 3) : 1 - su((T - 1.6f) / .5f);
            poe("uBola", rel(ea.portal()));
            v.set("uCorL", 1, .68f, .25f).set("uLuz", .9f * op * corta).set("uAlc", 5);
        }

        // the canyon's walls cool from the entrance to the end; the bowl at its end glows block by block
        poe("uDe", pe);
        v.set("uEixo", rx, 0, rz).set("uForma", 2);
        if (s > .5f && abriu < 0) {
            abriu = solido(la(0, -2, 20)) || solido(la(0, -3, 24)) ? 0 : 1;
        }
        if (qx > .8f && cavou < 0) {
            cavou = solido(new Vector3f(fim).add(0, -4, 0)) && solido(new Vector3f(fim).add(3, -6, 2)) ? 0 : 1;
        }
        float frente = s < 0 ? -1 : s < 1.15f ? Math.max(.5f, cab(s)) : cab(1.15f) + (s - 1.15f) * 52, kq = .12f + .88f * su(frente / 34);
        v.set("uFrente", !veio || abriu == 0 || frente > 420 ? -1 : frente).set("uQ1", .62f * kq, .04f * kq, .05f * kq).set("uQ2", kq, .62f * kq, .5f * kq);
        v.set("uR", 40).set("uBrasa", veio && qx > 0 && cavou != 0 ? exp(-qx * .45f) : 0);

        // the wave over the ground: the newest one that is still running
        float[] w = null;
        Vector3f de = fim;
        if (veio && of > 0 && of < 2.4f) {
            w = new float[] {105 * eo(of / 2.4f, 2), 1 - of / 2.4f};
            de = fenda;
        } else if (veio && oq > 0 && oq < 1.7f) {
            w = new float[] {95 * eo(oq / 1.7f, 2), 1 - oq / 1.7f};
            de = fenda;
        } else if (veio && qx > 0 && qx < 2.6f) {
            w = new float[] {110 * eo(qx / 2.6f, 2), 1 - qx / 2.6f};
        } else if (T > 3 && T < 4.2f && (veio || th < .2f)) {
            w = new float[] {30 * eo((T - 3) / 1.2f, 2), 1 - (T - 3) / 1.2f};
            de = pe;
        }
        v.set("uOnda", w == null ? -1 : w[0]).set("uOndaF", w == null ? 0 : .6f * w[1]);
        v.set("uImp", de.x, qx > 0 ? fim.y : pe.y, de.z);
        float d = mx(1, .34f, noite);
        v.set("uFogE", .36f * d, .10f * d, .12f * d);
    }

    @Override
    void camera(Lente c, float n) {
        float T = t - INI, s = corte < 0 ? T - 6.4f : T - corte;
        float perto = n * su(T / .9f) * (1 - lento((T - 2.75f) / .5f)), abre = n * lento((T - 2.9f) / .9f) * (1 - lento((s + .95f) / .8f)),
                junta = n * lento((s + .95f) / .8f) * (1 - su(s / .12f)), cor = n * eo(s / 1.5f, 2.6f) * (1 - lento((s - 3.6f) / 2.2f)),
                fica = n * lento((s - 3.2f) / 2) * (1 - lento((s - 7.15f) / 2.4f));
        float tr = n * (tranco(s, 3.2f) + .7f * tranco(chega < 0 ? -1 : T - chega, 3) + .5f * tranco(fecha < 0 ? -1 : T - fecha, 3));
        c.d = 4 - .7f * perto + 5.4f * abre + 1.2f * junta + 7.5f * cor + 1.8f * fica + 1.4f * tr;
        c.lado = .95f + .25f * perto + abre + .4f * junta + 1.4f * cor + .5f * fica;
        c.alto = .15f - .05f * perto + .6f * abre + .3f * junta + 8.6f * cor + 1.2f * fica;
        c.sobe = 17 * abre;
        c.orb = .12f;
        c.fov = 70 - 4 * perto + 14 * abre - 5 * junta + 12 * cor + 4 * fica + 9 * tr;
    }
}
