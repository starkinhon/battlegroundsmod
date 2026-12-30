// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Voam;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Vulto;

import net.minecraft.world.phys.Vec3;

// Z: Sumiço. Nobody sees him move, only what he leaves: his picture for an instant, taken apart by the wind of his leaving, the
// air torn along the way and the roof sinking under each step. The kick opens a straight cut through the buildings.
final class AtoSumico extends AtoToji {
    private static final float INICIO = .5f, TS = INICIO + .25f, TA = INICIO + 1.5f, TC = INICIO + 1.6f, VEL = 210;
    private final Vector3f atras = new Vector3f(), alvo = new Vector3f(), dir = new Vector3f(0, 0, 1);
    private boolean chutou;

    AtoSumico(int id, Vec3 pos, Vec3 dir, double agora) {
        super(0, id, pos, dir, agora, INICIO, 31);
        teto = TS;
    }

    // when his i-th step is (0 = he leaves the ground, 7 = behind them)
    private static float passo(int i) {
        return i == 0 ? TS : i < 7 ? INICIO + (5 + 4 * i) / 20f : TA;
    }

    @Override
    float fim() {
        return TC + 3.6f;
    }

    @Override
    float entra() {
        return .2f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 d, float b, double agora) {
        Vector3f p = rel(pos);
        if (fase == 1) {
            int i = (int) b;
            marco(agora, passo(i), passo(i + 1) + .05f);
            some(i, p, new Vector3f(p).add((float) d.x, (float) d.y, (float) d.z));
        } else if (fase == 2) {
            marco(agora, TA, TC);
            atras.set(p);
            dir.set((float) d.x, 0, (float) d.z).normalize();
            alvo.set(p).fma(1.8f, dir);
            pe();
        } else if (fase == 3) {
            marco(agora, TC, 1.0e9f);
            chuta();
        }
    }

    private void some(int i, Vector3f a, Vector3f b) {
        Vector3f d = new Vector3f(b).sub(a).normalize();
        vultos.add(new Vulto(a, yaw(d.x, d.z), new Vector3f(d).mul(2.6f), passo(i), i > 0 ? .75f : .95f, i % 2 == 1 ? "jj.dash_run" : "nr.salto", i % 2 == 1 ? 6 : 5, i * 3.3f + 1));
        // the way there: an arc over the roofs
        float t0 = passo(i) + (i > 0 ? .05f : 0), t1 = passo(i + 1), du = t1 - t0;
        Vector3f m = new Vector3f(a).lerp(b, .5f);
        m.y = Math.max(a.y, b.y) + 3 + a.distance(b) * .06f;
        float lx = b.z - a.z, lz = a.x - b.x, ll = Math.max(.01f, (float) Math.hypot(lx, lz));
        for (int k = 0; k < 2; k++) {
            boolean lado = k == 1;
            float w = lado ? i > 0 ? 7 : 4 : i > 0 ? 9 : 5.5f;
            rasgos.add(new Rasgo(t0, t1, du, .55f, i * 3.1f + k * 4, (tt, p, q) -> {
                float u = cl((tt - t0) / du, 0, 1);
                arco(a, m, b, u, p);
                p.y += lado ? .4f : 1.9f;
                if (lado) {
                    q.set(lx / ll, 0, lz / ll);
                } else {
                    q.set(0, -1, 0);
                }
                return w * (.6f + 1.2f * sin(PI * u));
            }));
        }
        for (int k = 0; k < quantos(13); k++) {
            float u = r.f() * .7f;
            Vector3f q = v3((r.f() - .5f) * 3, r.f() * 3, (r.f() - .5f) * 3), p0 = new Vector3f(), p1 = new Vector3f(), p2 = new Vector3f();
            arco(a, m, b, u, p0);
            arco(a, m, b, u + .15f, p1);
            arco(a, m, b, Math.min(1, u + .3f), p2);
            sopros.mais(p0.add(q), p1.add(q), p2.add(q), t0 + u * du, .32f + .25f * r.f(), .9f, .22f + .3f * r.f(), 0, 2 * r.f());
        }
        vento.baque(a, i > 0 ? 9.5f : 6.5f, i > 0 ? 9 : 4.2f, passo(i));
        jorra(a, i > 0 ? 80 : 70, passo(i), i > 0 ? 9 : 7, i > 0 ? 10 : 7, i > 0 ? .42f : .28f);
        // the roof itself
        Voam q = blocos();
        for (int k = 0; k < quantos(i > 0 ? 44 : 20); k++) {
            float an = VOLTA * r.f(), R = (i > 0 ? 6.5f : 4.5f) * raiz(r.f()), l = 4 + 9 * r.f();
            q.mais(a.x + cos(an) * R, a.y - .5f - (i > 0 ? 3 : 1) * r.f(), a.z + sin(an) * R, v3(cos(an) * l, 5 + 8 * r.f(), sin(an) * l), passo(i) + .02f * r.f(), r.f() < .5f ? 1 : .5f,
                    Math.max(rua(a.x, a.z), a.y - 7), r.f());
        }
        q.fecha();
    }

    private static void arco(Vector3f a, Vector3f m, Vector3f b, float u, Vector3f out) {
        float w = 1 - u;
        out.set(a).mul(w * w).fma(2 * u * w, m).fma(u * u, b);
    }

    private void jorra(Vector3f c, int n, float quando, float v, float up, float g) {
        float piso = c.y > 5 ? c.y - 7 : c.y - 1;
        for (int i = 0; i < quantos(n); i++) {
            float a = VOLTA * r.f(), q = raiz(r.f());
            caco(v3(c.x + cos(a) * 4 * q, c.y + .2f, c.z + sin(a) * 4 * q), piso, v3(cos(a) * v * (.3f + r.f()), up * (.3f + r.f()), sin(a) * v * (.3f + r.f())), quando + .03f * r.f(),
                    1.6f + .9f * r.f(), g * (.3f + r.f() * r.f()));
        }
    }

    // the foot that comes round
    private void pe() {
        float ex = -dir.z, ez = dir.x;
        rasgos.add(new Rasgo(TA + .02f, TC, .16f, .3f, 7.7f, (tt, p, d) -> {
            float u = cl((tt - TA) / (TC - TA), 0, 1), a = mx(2.5f, -.35f, u * u);
            p.set(atras.x + dir.x * 1.7f * cos(a) + ex * 1.7f * sin(a), atras.y + .9f + .5f * u, atras.z + dir.z * 1.7f * cos(a) + ez * 1.7f * sin(a));
            d.set(atras.x - p.x, .1f, atras.z - p.z).normalize();
            return 1.3f;
        }));
    }

    private void chuta() {
        chutou = true;
        float dx = dir.x, dz = dir.z, ex = -dz, ez = dx, y0 = alvo.y;
        for (int k = 0; k < 5; k++) {
            float g = k / 5f * VOLTA + .3f;
            Vector3f d = v3(ex * cos(g), sin(g), ez * cos(g));
            rasgos.add(new Rasgo(TC, TC + 120 / VEL, .42f, .55f, 11 + k * 2.3f, (tt, p, q) -> {
                float a = (tt - TC) * VEL;
                p.set(alvo.x + dx * a, y0 + 1.7f, alvo.z + dz * a).fma(.25f, d);
                q.set(d);
                return .6f + 1.36f * su(1 - a / 120) + Math.min(a, 14) * .15f;
            }).pele(.85f, .07f, 1));
        }
        for (int i = 0; i < quantos(90); i++) {
            float a = 2 + 112 * r.f(), l = r.f() < .5f ? -1 : 1, o = 1 + 2.4f * r.f(), y = y0 + .4f + 7 * r.f();
            sopros.mais(faixa(a, l * o, y), faixa(a + 7, l * (o + .4f), y), faixa(a + 13, l * (o + 2.5f), y + 1), TC + a / VEL, .4f + .3f * r.f(), .8f, .16f + .2f * r.f(), 0, 0);
        }
        for (int i = 0; i < quantos(380); i++) {
            float a = 118 * r.f(), sd = r.f() < .5f ? -1 : 1, o = 2.6f * r.f(), w = 5 + 12 * r.f();
            Vector3f p = faixa(a, sd * o, 0);
            float h = rua(p.x, p.z);
            p.y = h + .3f + r.f() * r.f() * 12;
            caco(p, h, v3(ex * sd * w + dx * 11 * r.f(), 3 + 12 * r.f(), ez * sd * w + dz * 11 * r.f()), TC + a / VEL + .02f * r.f(), 1.7f + r.f(), .12f + .42f * r.f() * r.f());
        }
        estalo(new Vector3f(alvo).add(0, 1.2f, 0), TC, .2f, 2.6f, 34, new Vector3f(dir), .5f);
        vento.baque(atras, 5, 2.6f, TC);
        vento.corte(alvo, dx, dz, 118, VEL, 5, 9, TC);
        for (float a : cruza(alvo, dx, dz, 118, 5)) {
            vento.baque(faixa(a, 0, y0), a > 100 ? 14 : 10, a > 100 ? 14 : 15, TC + a / VEL);
        }
        vala(alvo, dx, dz, 118, 3, 17, quantos(300), TC, VEL, 15, 12, 11);
    }

    // a along the kick, w to its side
    private Vector3f faixa(float a, float w, float y) {
        return v3(alvo.x + dir.x * a - dir.z * w, y, alvo.z + dir.z * a + dir.x * w);
    }

    @Override
    void quadro(double agora) {
        float q = t - TC;
        vento(chutou && q > 0 ? 1.4f * exp(-q * 2) : 0);
        if (chutou) {
            dobra(new Vector3f(alvo).add(0, 1.4f, 0), 7, .7f, q, .3f);
        }
    }
}
