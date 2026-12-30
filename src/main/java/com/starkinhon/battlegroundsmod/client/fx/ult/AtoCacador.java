// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Placas;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Vulto;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// V: Caçador de Feiticeiros. He is gone, the street shakes far off and he comes tearing the asphalt. Of the leap only his shadow
// is left, growing on the ground. When the spear goes in the crater opens in a wave, the wind goes up in a spiral and the
// buildings round it fall outward whole and come apart on the street.
final class AtoCacador extends AtoToji {
    private static final float INICIO = .7f, TC = INICIO + .8f, TL = INICIO + 1.55f, TQ = INICIO + 2.6f, TI = INICIO + 2.95f, DEITA = 1.3f;
    // the end of the street, where he leaps, where he comes down
    private final Vector3f longe = new Vector3f(), salto = new Vector3f(), alvo = new Vector3f();
    private boolean correu, saltou, cravou;
    private Placas placas;

    AtoCacador(int id, Vec3 pos, Vec3 dir, double agora) {
        super(4, id, pos, dir, agora, INICIO, 71);
        teto = TC;
        longe.set(pe).add((float) dir.x, (float) dir.y, (float) dir.z);
        vultos.add(new Vulto(new Vector3f(pe), yaw(-rx, -rz), v3(rx * 3, .3f, rz * 3), INICIO, .8f, "jj.dash_charge", 0, 1));
        vento.baque(pe, 4.5f, 3, INICIO);
        for (int i = 0; i < 4; i++) {
            vento.baque(longe, 4.5f + i * .7f, 2.2f + i * .4f, INICIO + .08f + i * .2f);
        }
    }

    @Override
    float fim() {
        return TI + 5.2f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 d, float b, double agora) {
        if (fase == 1) {
            marco(agora, TC, TL);
            longe.set(rel(pos));
            salto.set(longe).add((float) d.x, (float) d.y, (float) d.z);
            rumo(d.x, d.z);
            corre();
        } else if (fase == 2) {
            marco(agora, TL, TI);
            salto.set(rel(pos));
            alvo.set(salto).add((float) d.x, (float) d.y, (float) d.z);
            salta();
        } else if (fase == 3) {
            marco(agora, TI, 1.0e9f);
            alvo.set(rel(pos));
            crava();
        }
    }

    private Vector3f naRua(float quando) {
        return new Vector3f(longe).lerp(salto, cl((quando - TC) / .7f, 0, 1));
    }

    // ---------- the run ----------

    private void corre() {
        correu = true;
        float ex = -rz, ez = rx;
        vultos.add(new Vulto(new Vector3f(longe), yaw(rx, rz), v3(rx * 4, 0, rz * 4), TC, .7f, "jj.dash_run", 3, 4.3f));
        for (int s = 1; s >= -1; s -= 2) {
            int l = s;
            rasgos.add(new Rasgo(TC, TL + .08f, .34f, .5f, 4.4f - s * 2, (tt, p, d) -> {
                corpo.em(tt, p);
                p.add(ex * l * .5f, 1.7f, ez * l * .5f);
                d.set(ex * l, -.25f, ez * l).normalize();
                return 3.6f;
            }).pele(1, .06f, 1));
        }
        rasgos.add(new Rasgo(TC, TL + .08f, .28f, .45f, 8.4f, (tt, p, d) -> {
            corpo.em(tt, p);
            p.y += 2.6f;
            d.set(0, -1, 0);
            return 1.6f;
        }));
        for (int i = 0; i < quantos(40); i++) {
            float quando = mx(TC, TL, r.f()), sd = r.f() < .5f ? -1 : 1, x = sd * (1 + 3 * r.f()), y = .3f + 2.5f * r.f();
            Vector3f c = naRua(quando);
            sopros.mais(aqui(c, x, y, 3), aqui(c, x * 1.1f, y, -4), aqui(c, x * 1.3f, y + .5f, -10 - 6 * r.f()), quando, .22f + .15f * r.f(), .5f, .3f + .4f * r.f(), 0, 0);
        }
        for (int i = 0; i < quantos(200); i++) {
            float quando = mx(TC, TL, r.f()), sd = r.f() < .5f ? -1 : 1, w = 4 + 10 * r.f(), f = -6 * r.f();
            Vector3f p = aqui(naRua(quando), sd * 2 * r.f(), 0, 0);
            float h = rua(p.x, p.z);
            p.y = h + .2f;
            caco(p, h, v3(ex * sd * w + rx * f, 5 + 9 * r.f(), ez * sd * w + rz * f), quando, 1.3f + .8f * r.f(), .14f + .5f * r.f() * r.f());
        }
        vento.baque(aqui(longe, 0, 0, -2), 8, 5.5f, TC + .04f);
        for (int i = 1; i < 8; i++) {
            float quando = mx(TC, TL, i / 8f);
            vento.baque(aqui(naRua(quando), 0, 0, -1), 6, 4.6f, quando + .13f);
        }
        float L = (float) Math.hypot(salto.x - longe.x, salto.z - longe.z);
        vala(longe, rx, rz, L, 3, 14, quantos(220), TC, L / .7f, 13, -5, 15);
    }

    // x to the side of the run, z along it
    private Vector3f aqui(Vector3f c, float x, float y, float z) {
        return v3(c.x - rz * x + rx * z, c.y + y, c.z + rx * x + rz * z);
    }

    // ---------- the leap ----------

    private void salta() {
        saltou = true;
        vultos.add(new Vulto(new Vector3f(salto), yaw(rx, rz), v3(0, 5, 0), TL, .7f, "jj.slam_leap", 4, 7.6f));
        for (int k = 0; k < 3; k++) {
            float g = k / 3f * VOLTA + .4f;
            Vector3f d = v3(cos(g), 0, sin(g));
            rasgos.add(new Rasgo(TL, INICIO + 2.15f, .4f, .7f, 12 + k * 3, (tt, p, q) -> {
                corpo.em(tt, p);
                p.add(d.x * .4f, .8f, d.z * .4f);
                q.set(d);
                return 3.4f;
            }).pele(1, .07f, 1));
        }
        for (int k = 0; k < 6; k++) {
            float g = k / 6f * VOLTA + .2f;
            Vector3f d = v3(cos(g), .35f, sin(g)).normalize();
            rasgos.add(new Rasgo(TQ + .06f, TI + .05f, .24f, .55f, 22 + k * 3, (tt, p, q) -> {
                corpo.em(tt, p);
                p.add(d.x * .3f, -.4f, d.z * .3f);
                q.set(d);
                return 1 + 6 * cl((tt - TQ) / .35f, 0, 1);
            }).aco(k % 3 != 0 ? 0 : .8f, .12f).pele(1, .06f, .6f));
        }
        estalo(new Vector3f(salto).add(0, .6f, 0), TL, .22f, 5, 40, cima(), .75f);
        vento.baque(salto, 12, 9, TL);
        placas = new Placas(this, alvo, 6, 40, .3f, 2);
    }

    // ---------- it goes in ----------

    private void crava() {
        cravou = true;
        float ax = alvo.x, ay = alvo.y, az = alvo.z;
        for (int i = 0; i < quantos(36); i++) {
            float a = VOLTA * r.f(), gi = (r.f() < .5f ? -1 : 1) * (.012f + .02f * r.f()), q = 4 + 10 * r.f(), y = .5f + 9 * r.f() * r.f();
            sopros.mais(raio(a, gi, y, q), raio(a, gi, y, q + 16), raio(a, gi, y, q + 34), TI + .02f + .1f * r.f(), .4f + .3f * r.f(), .8f, .6f + .8f * r.f(), 0, 0);
        }
        for (int i = 0; i < quantos(420); i++) {
            float a = VOLTA * r.f(), q = 24 * raiz(r.f()), w = 10 + 30 * r.f();
            caco(v3(ax + cos(a) * q, ay + .5f + 3 * r.f(), az + sin(a) * q), ay, v3(cos(a) * w, 10 + 28 * r.f(), sin(a) * w), TI + q / 170, 2.2f + 1.4f * r.f(), .2f + 1.1f * r.f() * r.f());
        }
        estalo(new Vector3f(alvo).add(0, 1, 0), TI, .32f, 13, 70, cima(), .75f);
        vento.baque(v3(ax, ay - 1, az), 46, 17, TI);
        vento.espiral(v3(ax, ay - 2, az), 26, 47, 4, TI + .06f);
        tigela(alvo, 25, quantos(700), TI, 170, 34, 12, 22);
    }

    private Vector3f raio(float a, float gi, float y, float k) {
        return v3(alvo.x + cos(a + gi * k) * k, alvo.y + y + k * .06f, alvo.z + sin(a + gi * k) * k);
    }

    // ---------- the buildings ----------

    @Override
    Peca arranca(int[] b) {
        return TojiBlocos.arranca(this, b[0], b[2], b[3], b[5], b[4], (x, z) -> b[1]);
    }

    // The server lets one go: the one read for that corner falls to that side (0 +x, 1 -x, 2 +z, 3 -z).
    boolean tomba(Vec3 canto, int lado, float espera) {
        int x = Mth.floor(canto.x), z = Mth.floor(canto.z);
        for (Peca q : predios) {
            if (q.bx0 != x || q.bz0 != z || q.solta || t < TI - 1) {
                continue;
            }
            q.solta = true;
            q.t = TI + espera / 20;
            q.rumo.set(lado == 0 ? 1 : lado == 1 ? -1 : 0, 0, lado == 2 ? 1 : lado == 3 ? -1 : 0);
            q.eixo.set(0, 1, 0).cross(q.rumo);
            float base = (float) (canto.y - ancora.y);
            q.pivo.set(lado == 0 ? q.x1 : lado == 1 ? q.x0 : q.c.x, base, lado == 2 ? q.z1 : lado == 3 ? q.z0 : q.c.z);
            float h = q.y1 - base, largo = lado < 2 ? q.z1 - q.z0 : q.x1 - q.x0;
            // what it raises where it lies down
            for (int i = 0; i < 3; i++) {
                vento.baque(deitado(q, h * (i + .6f) / 3, (r.f() - .5f) * 5, 0), 13 + 4 * r.f(), 14 + 5 * r.f(), q.t + DEITA + .03f * i);
            }
            vento.baque(v3((q.x0 + q.x1) / 2, base, (q.z0 + q.z1) / 2), 13, 7, q.t);
            for (int i = 0; i < quantos(70); i++) {
                float w = 5 + 15 * r.f(), a = VOLTA * r.f();
                caco(deitado(q, h * r.f(), (r.f() - .5f) * largo, 1 + 5 * r.f()), base, v3(cos(a) * w, 5 + 13 * r.f(), sin(a) * w), q.t + DEITA + .05f * r.f(), 1.6f + r.f(), .2f + .9f * r.f() * r.f());
            }
            return true;
        }
        return false;
    }

    // s along where it lies, w across, y over the street
    private static Vector3f deitado(Peca q, float s, float w, float y) {
        return v3(q.pivo.x + q.rumo.x * s + q.rumo.z * w, q.pivo.y + y, q.pivo.z + q.rumo.z * s + q.rumo.x * w);
    }

    @Override
    boolean pecas() {
        boolean fez = false;
        for (Peca q : predios) {
            float k = t - q.t;
            if (!q.solta || k < 0 || k > 3) {
                continue;
            }
            float u = cl(k / DEITA, 0, 1), f = Math.max(0, k - DEITA);
            Matrix4f onde = TojiPecas.vira(q.pivo, q.eixo, PI / 2 * u * u * .985f, v3(0, -.6f * su(u * 3) - f * f * 2.4f, 0));
            q.desenha(this, onde, k == 0 ? 0 : .12f * u + 1.55f * su(f / 1.5f), q.pivo.y, .03f);
            fez = true;
        }
        if (cravou && placas != null && t - TI < 40 / 70f + 2) {
            placas.desenha(this, t - TI, 70);
            fez = true;
        }
        return fez;
    }

    // ---------- the frame ----------

    @Override
    void quadro(double agora) {
        vento(cravou ? 1.8f * exp(-(t - TI) * 1.1f) : saltou ? 1.1f * exp(-(t - TL) * 2) : correu ? 1.1f : 0);
        // his shadow: it is born with the leap and closes as he comes down
        float s = saltou && !cravou && !cortado() ? cl((t - TL - .1f) / .8f, 0, 1) : 0, lado = t > TQ ? mx(1, .55f, (float) Math.pow(cl((t - TQ) / .35f, 0, 1), 2)) : .7f + .3f * su((t - TL) / .8f);
        v.set("uSomb", alvo.x, alvo.y + 45, alvo.z, 12 * lado).set("uSombF", .72f * s * (1 - .45f * noite));
        poe("uBola", new Vector3f(alvo).add(0, 2, 0));
        if (cravou) {
            dobra(new Vector3f(alvo).add(0, 2, 0), 20, .9f, t - TI, .45f);
        }
    }

    @Override
    Vec3 centro() {
        Vector3f p = saltou ? alvo : correu ? naRua(t) : pe;
        return new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
    }

    @Override
    void livra() {
        super.livra();
        if (placas != null) {
            placas.livra();
        }
    }
}
