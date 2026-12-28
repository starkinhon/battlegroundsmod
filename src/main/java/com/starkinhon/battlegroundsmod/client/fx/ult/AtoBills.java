// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Bills' Destruição Planetária (forja/ults-camera/site/golpes/bills.js): everything goes dark but the little ball coming down;
// then the light comes from the cracks in the ground, then from the plasma, and the sky turns with it. The server's own
// moments (SkillEffects: soltar, toque, pilares, explosao) set the times.
final class AtoBills extends UltAto {
    private static final float RP = 110;
    private static final int N = 24, PILARES = 110;
    private static Mesh cartao;

    private Vector3f dedo, alvo;
    // this attack's time at each of the server's moments, -1 until it comes
    private float solta = -1, toca = -1, pil = -1, bum = -1, cai = 2;
    private Vector3f p = new Vector3f();
    private float nasce;
    private Mesh rastro, pilares;
    private final float[] fita = new float[N * 6];

    AtoBills(int dono, Vec3 onde, double agora) {
        super("bills", dono, onde, agora);
        bloom = .4f;
        v.set("uAmb", .17f, .13f, .25f).set("uFogE", .05f, .022f, .08f).set("uDes", .45f).set("uEsc", .5f).set("uR", 52).set("uFog", 130, 200);
    }

    // One piece of the skill's own list has just come from the server (FxWorld.spawn).
    void peca(String tipo, Vec3 pos, Vec3 dir, int life, double agora) {
        if (cortado()) {
            return;
        }
        tempo(agora);
        switch (tipo) {
            case "bolinha" -> {
                if (solta < 0) {
                    solta = t;
                    cai = life / 20f;
                    dedo = rel(pos);
                    alvo = rel(pos.add(dir.normalize().scale(.5 * life)));
                }
            }
            case "rachaduras" -> {
                if (toca < 0) {
                    toca = t;
                    alvo = rel(pos);
                    ergue();
                }
            }
            case "pilares" -> pil = pil < 0 ? t : pil;
            case "plasma" -> {
                if (bum < 0) {
                    bum = t;
                    alvo = rel(pos);
                    pil = pil < 0 ? t : pil;
                    toca = toca < 0 ? t : toca;
                }
            }
            default -> {
            }
        }
    }

    // Pulverized in the air.
    void apaga(double agora) {
        if (toca < 0) {
            corta(agora);
        }
    }

    // 110 pillars of light out of the cracks, each with a width and a moment of its own, out to 120 blocks.
    private void ergue() {
        UltGl.Sorte r = new UltGl.Sorte(19);
        float[] a = new float[PILARES * 4], b = new float[PILARES * 3];
        Vector3f eu = pes();
        int n = 0;
        while (n < PILARES) {
            double an = r.d() * 6.283, d = 3 + Math.pow(r.d(), .75) * 117, x = alvo.x + Math.cos(an) * d, z = alvo.z + Math.sin(an) * d;
            double w = (.7 + Math.pow(r.d(), 2) * 2.5) * (1 + d * .006);
            if (Math.hypot(x - eu.x, z - eu.z) < 9) {
                continue;
            }
            a[n * 4] = (float) x;
            a[n * 4 + 1] = UltCena.chao(ancora, x, z, alvo.y) - 1;
            a[n * 4 + 2] = (float) z;
            a[n * 4 + 3] = (float) w;
            b[n * 3] = (float) (d / 120 * .55 + r.d() * .35);
            b[n * 3 + 1] = (float) (1.5 - d / 120 * .3);
            b[n * 3 + 2] = r.f();
            n++;
        }
        int s = 20;
        float[] v = new float[(s + 1) * 6];
        int[] ix = new int[s * 6];
        for (int i = 0; i <= s; i++) {
            float y = i / (float) s * i / s;
            v[i * 6] = -1;
            v[i * 6 + 1] = y;
            v[i * 6 + 3] = 1;
            v[i * 6 + 4] = y;
            if (i < s) {
                int k = i * 6, o = i * 2;
                ix[k] = o;
                ix[k + 1] = o + 1;
                ix[k + 2] = o + 2;
                ix[k + 3] = o + 1;
                ix[k + 4] = o + 3;
                ix[k + 5] = o + 2;
            }
        }
        pilares = new Mesh(ix).data(0, 3, v).each(3, 4, a).each(4, 3, b);
    }

    private float q() {
        return bum < 0 ? -1 : t - bum;
    }

    private float plana() {
        return bum + 1.5f;
    }

    @Override
    float fim() {
        return bum < 0 ? t + 10 : plana() + 5.4f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("bills.destruction_touch");
    }

    @Override
    boolean cobre(String skill) {
        return !cortado() && skill.equals("bills.destruction_touch");
    }

    @Override
    void poseCortou(double agora) {
        if (solta < 0) {
            corta(agora);
        }
    }

    @Override
    Vec3 centro() {
        return alvo == null ? ancora : ancora.add(alvo.x, alvo.y, alvo.z);
    }

    // The tip of his finger.
    private Vector3f ponta() {
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(0, 1, 0);
        }
        float yaw = (float) Math.toRadians(e.getViewYRot(UltCena.parcial()));
        return pes().add((float) -Math.sin(yaw) * .75f, .95f, (float) Math.cos(yaw) * .75f);
    }

    @Override
    void quadro(double agora) {
        if (solta < 0 && t > INI + 4 || solta >= 0 && toca < 0 && t > solta + cai + .4f || toca >= 0 && bum < 0 && t > toca + 6) {
            corta(agora);
        }
        float q = q(), tt = toca < 0 ? -1 : t - toca;
        boolean boom = q > 0, caiu = tt >= 0;
        float volta = bum < 0 ? 1 : 1 - su((t - plana() - .6f) / 3);
        v.set("uDark", .95f * su((tc - INI) / 1.3f) * cc * volta);
        nasce = su((t - INI - 1.05f) / .4f) * corta;
        p = solta < 0 ? ponta() : new Vector3f(dedo).lerp(alvo, cl((t - solta) / cai, 0, 1));
        Vector3f a = alvo == null ? new Vector3f() : alvo;
        v.set("uImp", a.x, a.y, a.z);

        // where the light comes from: only the little ball, then the ground, then the plasma
        if (!caiu) {
            v.set("uBola", p.x, Math.max(p.y, (alvo == null ? 0 : alvo.y) + 3.4f), p.z).set("uBr", 1.4f).set("uAlc", 11).set("uCorL", 1, .82f, .95f).set("uLuz", .95f * nasce);
        } else if (!boom) {
            float k = su(tt / .5f), s = pil < 0 ? 0 : su((t - pil) / .8f);
            v.set("uBola", a.x, a.y + 3 + 16 * s, a.z).set("uBr", 2 + 10 * s).set("uAlc", 16 + 34 * s).set("uCorL", 1, .55f + .1f * s, .16f)
                    .set("uLuz", (.5f * k + .28f * s + .5f * exp(-tt * 7)) * cc);
        } else {
            float k = su(q / 3);
            v.set("uBola", a.x, a.y + 24 + 14 * su(q), a.z).set("uBr", 14).set("uAlc", 62).set("uCorL", 1, mx(.5f, .6f, k), mx(.78f, .5f, k))
                    .set("uLuz", 1.05f * exp(-q * .6f) * (1 - su((q - 3) / 2.5f)));
        }
        v.set("uRacha", caiu ? 150 * eo(tt / 2.2f, 2.2f) : 0).set("uRachaF", caiu ? su(tt / .12f) * (boom ? 1 - su((q - .8f) / 2.6f) : 1) * cc : 0);
        if (boom) {
            v.set("uQ1", .62f, .06f, .26f).set("uQ2", 1.15f, .6f, .42f).set("uOndaC", 1, .54f, .88f);
        } else {
            v.set("uQ1", 1, .36f, .03f).set("uQ2", 1.25f, .95f, .42f).set("uOndaC", 1, .8f, .5f);
        }
        v.set("uOnda", boom ? 280 * q : caiu ? 60 * tt : -1).set("uOndaF", boom ? 1.3f * (1 - su((q - .5f) / .5f)) : caiu ? 1 - su((60 * tt - 30) / 24) : 0)
                .set("uBrasa", boom ? exp(-Math.max(0, q - 1) * .35f) * (1 - .5f * su((q - 3) / 3)) : 0);
        float fx = caiu ? su(tt / 1.2f) * (.35f + .65f * (pil < 0 ? 0 : su(t - pil))) * (1 - su(q / .3f)) : 0, fe = boom ? su(q / .35f) : 0;
        v.set("uFogo", fx, fe, boom ? 20 + 330 * eo(q / 5, 2.4f) : 0, boom ? exp(-q * .5f) : 0);
        v.set("uFogE", mx(.05f, .74f, fe) + .12f * fx, mx(.022f, .36f, fe) + .05f * fx, mx(.08f, .42f, fe)).set("uAmb", mx(.17f, .7f, fe), mx(.13f, .42f, fe), mx(.25f, .56f, fe));
        volLiga = boom && q < 8;
        ganhoVol = mx(1, .8f, noite);
        if (volLiga) {
            float rp = 3 + RP * eo(q / 1.7f, 2.6f) + 10 * su((q - 1.5f) / 5);
            v.set("uRp", rp).set("uTb", q).set("uNv", su((q - 1.5f) / 2)).set("uCol2", 1 - su((q - 2) / 2.6f)).set("uPiso", a.y - 21).set("uVS", a.x, a.y, a.z, rp * 1.2f);
            passos = 96;
        }
    }

    @Override
    void malhas() {
        if (cartao == null) {
            cartao = UltGl.quad();
        }
        if (pilares != null && pil >= 0 && q() < .4f && !cortado()) {
            desenha("pilar", pilares, PILARES, UltGl.ALFA, new Vals().set("uTp", t - pil));
        }
        if (solta >= 0 && toca < 0 && !cortado()) {
            if (rastro == null) {
                float[] uv = new float[N * 4], k = new float[N * 2];
                int[] ix = new int[(N - 1) * 6];
                for (int i = 0; i < N; i++) {
                    uv[i * 4] = uv[i * 4 + 2] = i / (N - 1f);
                    uv[i * 4 + 3] = 1;
                    k[i * 2] = k[i * 2 + 1] = 1 - i / (N - 1f);
                    if (i < N - 1) {
                        int o = i * 2, j = i * 6;
                        ix[j] = o;
                        ix[j + 1] = o + 1;
                        ix[j + 2] = o + 2;
                        ix[j + 3] = o + 1;
                        ix[j + 4] = o + 3;
                        ix[j + 5] = o + 2;
                    }
                }
                rastro = new Mesh(ix).data(0, 3, fita).data(2, 2, uv).data(6, 1, k);
            }
            Vector3f d = new Vector3f(alvo).sub(dedo).normalize(), c = new Vector3f(v.all("uCam")), s = new Vector3f(d).cross(new Vector3f(c).sub(p));
            if (s.lengthSquared() > 1.0e-6f) {
                s.normalize();
            }
            float comp = Math.min(3, (t - solta) * 10);
            for (int i = 0; i < N; i++) {
                float f = i / (N - 1f), w = .2f * (1 - f) + .015f;
                Vector3f o = new Vector3f(d).mul(-comp * f).add(p);
                for (int l = 0; l < 2; l++) {
                    float g = l == 0 ? -w : w;
                    fita[i * 6 + l * 3] = o.x + s.x * g;
                    fita[i * 6 + l * 3 + 1] = o.y + s.y * g;
                    fita[i * 6 + l * 3 + 2] = o.z + s.z * g;
                }
            }
            rastro.change(0, fita.length);
            desenha("rastro", rastro, 0, UltGl.SOMA, new Vals().set("uA", 1));
        }
        if (nasce > .01f && toca < 0) {
            desenha("bolinha", cartao, 0, UltGl.ALFA, new Vals().set("uP", p.x, p.y, p.z).set("uS", 2.6f * nasce).set("uA", 1));
        }
    }

    @Override
    void livra() {
        if (rastro != null) {
            rastro.free();
            rastro = null;
        }
        if (pilares != null) {
            pilares.free();
            pilares = null;
        }
    }

    @Override
    void camera(Lente c, float n) {
        float q = q(), tt = toca < 0 ? -1 : t - toca;
        float sobe = n * lento((t - INI) / 1.4f), desce = solta < 0 ? 0 : n * lento((t - solta) / (cai + .2f)) * (1 - lento(tt / .8f));
        float luz = toca < 0 ? 0 : n * lento((tt - .95f) / 1.4f), k = n * eo(q / 1.7f, 2.6f), volta = bum < 0 ? 0 : n * lento((t - plana()) / 2.6f), w = 1 - volta;
        float tr = tranco(q, 3) + .25f * tranco(tt, 3);
        c.d = 4 + (1.6f * sobe - 1.3f * desce + 1.8f * luz + 5.5f * k) * w + 2 * n * tr;
        c.lado = .95f + (.5f * sobe + .35f * luz + .9f * k) * w;
        c.alto = .15f + (.5f * sobe - .2f * desce + .6f * luz + 2.4f * k) * w;
        // the look is down at the little ball: when it blows up the camera lifts to the sky that opens
        Entity e = entidade();
        c.sobe = e == null ? 0 : Math.min(20, Math.max(0, e.getViewXRot(UltCena.parcial()) - 8)) * k * w;
        c.fov = 70 + (4 * sobe - 9 * desce + 6 * luz + 9 * k) * w + 9 * n * tr;
    }
}
