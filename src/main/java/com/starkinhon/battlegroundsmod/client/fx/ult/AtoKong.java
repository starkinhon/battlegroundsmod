// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// Luffy's King Kong Gun (forja/ults-camera/site/golpes/luffy.js): the king's haki closes the sky in red and black for a
// moment, the ground shakes like rubber under the blow, and far away who was hit goes through the clouds and leaves a hole in
// them with the shape of the fist. The arm and the fist are LuffyFx's.
final class AtoKong extends UltAto {
    private static final float BATE = INI + .07f, VOLTA = INI + .65f;
    private static final int RAIOS = 18, GOMOS = 12;

    private Vector3f alvo;
    private float longe = 16.4f;
    private boolean bateu;
    private Terra terra;
    private Mesh raios;
    private float[] rp, rl;

    AtoKong(int dono, Vec3 onde, Vec3 frente, double agora) {
        super("kong", dono, onde, agora);
        bloom = .2f;
        pe = rel(onde);
        rumo(frente.x, frente.z);
        alvo = la(0, 1.4f, longe);
        v.set("uAmb", .62f, .4f, .42f).set("uDes", .4f).set("uOndaC", 1, .8f, .7f).set("uCorL", 1, .36f, .24f).set("uFog", 130, 215).set("uEsc", 0).set("uR", 0)
                .set("uPunho", 0, 0, 0, 0);
        poe("uPe", pe);
        lugar();
    }

    private void lugar() {
        Vector3f g = new Vector3f(alvo.x, pe.y, alvo.z);
        g.y = UltCena.chao(ancora, g.x, g.z, pe.y);
        poe("uImp", g);
        v.set("uJz", longe - 4.4f);
    }

    // The fist got there.
    void bate(Vec3 onde, double agora) {
        if (bateu) {
            return;
        }
        bateu = true;
        acerta(agora, BATE);
        tempo(agora);
        alvo = rel(onde);
        float dx = alvo.x - pe.x, dz = alvo.z - pe.z;
        if (dx * dx + dz * dz > 1) {
            rumo(dx, dz);
        }
        longe = cl((float) Math.hypot(dx, dz), 3, 40);
        lugar();
    }

    @Override
    float fim() {
        return INI + 7;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("luffy.v4");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("luffy.v4");
    }

    @Override
    void quadro(double agora) {
        // (with room for a slow computer: the blow is told by the client's own clock)
        if (!bateu && t > BATE + 1.2f) {
            corta(agora);
            tempo(agora);
        }
        float q = t - BATE, qf = q - .75f;
        boolean bum = bateu && !cortado() && q > 0;
        v.set("uDark", .95f * su((t - INI) / .05f) * (1 - su((q - .32f) / .95f)) * corta);
        // the wall of clouds is already there when the haki lets the sky go, and at the end it sinks back past the horizon
        v.set("uNu", bum ? 1 - su((q - 4.5f) / 2.1f) : 0);
        float punho = !bum || qf <= 0 ? 0
                : .3f * (1 + (qf < 2 ? 1.05f * exp(-qf * 3.6f) * (float) Math.sin(qf * 15 - 1.35f) : 0)) * su(qf / .07f) * (1 + .1f * qf) * (1 - su((qf - 3.6f) / 1.4f));
        v.set("uPunho", punho, Math.max(0, q), exp(-Math.max(0, qf) * 1.7f), exp(-Math.max(0, qf) * 1.1f));
        Vector3f b = new Vector3f(alvo).add(0, 1, 0);
        poe("uBola", b);
        v.set("uBr", 1.5f).set("uAlc", 24).set("uLuz", bum ? 1.25f * exp(-q * 3.2f) : .5f * corta);
        v.set("uOnda", bum ? 4 + 60 * eo(q / .9f, 2) : -1).set("uOndaF", bum ? .14f * (1 - su(q / .9f)) : 0);
        volLiga = bum && q < 4;
        ganhoVol = mx(1, .55f, noite);
        if (volLiga) {
            Vector3f m = la(0, 6, longe + 29);
            v.set("uTd", q).set("uVS", m.x, m.y, m.z, 56).set("uPiso", pe.y - 4);
            passos = 80;
        }
        float d = mx(1, .4f, noite);
        v.set("uFogE", .42f * d, .07f * d, .08f * d);
    }

    @Override
    void pesa(float w) {
        v.set("uNu", v.get("uNu") * w);
    }

    // The ground jumps like rubber: a hump that runs out and bounces.
    @Override
    boolean terra() {
        float q = t - BATE;
        if (!bateu || cortado() || q > 2) {
            if (terra != null) {
                terra.livra();
                terra = null;
            }
            return false;
        }
        if (terra == null) {
            terra = new Terra(ancora, new Vector3f(alvo.x, pe.y, alvo.z), 0, 60);
        }
        float frente = 3 + Math.max(0, q) * 26;
        terra.anda(frente);
        if (q <= 0) {
            return false;
        }
        float a = 1.7f * (float) Math.cos(q * 13) * exp(-q * 1.9f);
        terra.desenha(v, frente, Math.max(0, a), 4.2f, false);
        return a > .03f;
    }

    // The king's lightning, drawn again every 0.06 s: round the fist and out of the ground where it hit.
    @Override
    void malhas() {
        if (cortado() || t < INI || t > BATE + 1.1f) {
            return;
        }
        if (raios == null) {
            int n = RAIOS * GOMOS * 4;
            rp = new float[n * 3];
            rl = new float[n * 2];
            int[] ix = new int[RAIOS * GOMOS * 6];
            for (int i = 0, o = 0; i < n; i += 4) {
                ix[o++] = i;
                ix[o++] = i + 1;
                ix[o++] = i + 2;
                ix[o++] = i;
                ix[o++] = i + 2;
                ix[o++] = i + 3;
            }
            raios = new Mesh(ix).data(0, 3, rp).data(3, 2, rl);
        }
        float q = t - BATE;
        boolean bum = q > 0, sai = t < VOLTA;
        Vector3f mao = la(0, 1.6f, .6f).lerp(new Vector3f(alvo), sai ? cl((t - INI) / .07f, 0, 1) : 0);
        float[] cam = v.all("uCam");
        Vector3f olho = new Vector3f(cam[0], cam[1], cam[2]), A = new Vector3f(), B = new Vector3f(), W = new Vector3f();
        int passo = (int) (t / .06f), k = 0, j = 0;
        for (int i = 0; i < RAIOS; i++) {
            UltGl.Sorte R = new UltGl.Sorte(passo * 31 + i * 7 + 1);
            double a = R.d() * 6.283;
            boolean no = i < 7 && sai;
            Vector3f de = no ? mao : la((R.f() - .5f) * 3, .3f, longe - 3.4f + R.f() * 6);
            float tam = (no ? 3 + R.f() * 3 : 6 + R.f() * 12) * (bum ? 1 + q * .5f : .4f);
            boolean rente = R.d() < .35, liga = R.d() < cl(1.25f - q, 0, 1);
            float dx = (float) Math.cos(a), dz = (float) Math.sin(a), dy = rente ? 0 : .1f + R.f() * .9f, esp = .1f + R.f() * .22f, chao = pe.y + .15f;
            B.set(de);
            for (int g = 0; g < GOMOS; g++) {
                float f = g / (float) GOMOS, d = tam / GOMOS * (.5f + R.f());
                A.set(B);
                float vx = dx + (R.f() - .5f) * 2.6f, vy = dy + (R.f() - .5f) * 2.2f, vz = dz + (R.f() - .5f) * 2.6f, n = Math.max(.01f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz));
                B.add(vx / n * d, vy / n * d, vz / n * d);
                B.y = Math.max(chao, B.y);
                W.set(B).sub(A).cross(new Vector3f(olho).sub(A));
                float l = W.length();
                W.mul(l < 1.0e-5f || !liga ? 0 : esp * (1.15f - f) * cl((A.distance(olho) - 5) / 5, 0, 1) / l);
                for (int c = 0; c < 4; c++) {
                    Vector3f p = c < 2 ? A : B;
                    float lado = c == 0 || c == 3 ? -1 : 1;
                    rp[k++] = p.x + W.x * lado;
                    rp[k++] = p.y + W.y * lado;
                    rp[k++] = p.z + W.z * lado;
                    rl[j++] = lado;
                    rl[j++] = 1 - f * .6f;
                }
            }
        }
        raios.change(0, rp.length);
        raios.change(3, rl.length);
        desenha("kong_raio", raios, 0, UltGl.ALFA, new Vals().set("uA", 1 - su((q - .7f) / .4f)));
    }

    @Override
    void livra() {
        if (terra != null) {
            terra.livra();
            terra = null;
        }
        if (raios != null) {
            raios.free();
            raios = null;
        }
    }

    @Override
    void camera(Lente l, float n) {
        float c = n * tranco(t - INI, 3.2f), k = n * eo((t - INI) / .8f, 2.4f) * (1 - lento((t - INI - 3.6f) / 2)),
                s = n * lento((t - BATE - .12f) / .9f) * (1 - lento((t - INI - 3.4f) / 2));
        l.d = 4 + 1.2f * c + 3.2f * k;
        l.lado = .95f + .7f * k;
        l.alto = .15f + .3f * k - .5f * s;
        l.sobe = 15 * s;
        l.orb = .25f;
        l.fov = 70 + 15 * c + 7 * k;
    }
}
