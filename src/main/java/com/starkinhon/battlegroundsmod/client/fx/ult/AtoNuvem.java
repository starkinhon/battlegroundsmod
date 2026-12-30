// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Entulho;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Placas;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rastro;
import com.starkinhon.battlegroundsmod.client.outfit.PlayfulCloudRenderer;
import com.starkinhon.battlegroundsmod.combat.Ruin;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// X: Nuvem Brincalhona. The spin opens a blade of air on a slant and the top of every building comes off whole, flies the way of
// the spin and breaks up on the ground; the slam tears the street in a line; the typhoon drags the pieces to him until he lets
// everything go at once.
final class AtoNuvem extends AtoToji {
    private static final float INICIO = .5f, TG = INICIO + .35f, TG1 = INICIO + .85f, TB = INICIO + 2.1f, TF = INICIO + 2.8f, TS = INICIO + 4.6f, VEL = 250;
    private final float a0;
    // the slam: where it starts and its way
    private final Vector3f onde = new Vector3f(), dir = new Vector3f(0, 0, 1);
    private boolean girou, bateu, tufao, soltou;
    private final Placas placas;
    private Entulho entulho;
    // the caps and rings of the two loose staffs
    private final Rastro[] pontas = {new Rastro(), new Rastro(), new Rastro(), new Rastro()};

    AtoNuvem(int id, Vec3 pos, Vec3 dir, double agora) {
        super(1, id, pos, dir, agora, INICIO, 53);
        a0 = (float) Math.atan2(rz, rx);
        teto = TG;
        this.dir.set(rx, 0, rz);
        placas = new Placas(this, pe, 5, 34, .3f, 1.4f);
        PlayfulCloudRenderer.watched = id;
        PlayfulCloudRenderer.takeTips();
    }

    @Override
    float fim() {
        return TS + 4;
    }

    @Override
    float entra() {
        return .25f;
    }

    // how high the spin cuts at that distance, and when it gets to that angle
    private float corte(float d) {
        return pe.y + 3.6f + .16f * d;
    }

    private float passaEm(double a) {
        return TG + .5f * (float) (((a0 - a) % VOLTA + VOLTA) % VOLTA) / VOLTA;
    }

    // how far the typhoon has turned
    private static float ganho(float t) {
        float x = Math.min(t, TS) - TF, k = .3f;
        return x <= 0 ? 0 : 13.96f * (x < k ? x * x / 2 / k : x - k / 2);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 d, float b, double agora) {
        if (fase == 1) {
            marco(agora, TG, TB);
            gira();
        } else if (fase == 2) {
            marco(agora, TB, TF);
            onde.set(rel(pos));
            dir.set((float) d.x, 0, (float) d.z).normalize();
            bate();
        } else if (fase == 3) {
            marco(agora, TF, TS);
            puxa();
        } else if (fase == 4) {
            marco(agora, TS, 1.0e9f);
            solta();
        }
    }

    // ---------- the tops of the buildings ----------

    @Override
    Peca arranca(int[] b) {
        // the same height the server cuts each column at (Ruin.shear)
        int cx = Mth.floor(ancora.x + pe.x), cz = Mth.floor(ancora.z + pe.z), rua = Mth.floor(ancora.y + pe.y - .5);
        Peca q = TojiBlocos.arranca(this, b[0] - 1, b[2] - 1, b[3] + 1, b[5] + 1, b[4], (x, z) -> {
            double d = Math.sqrt((double) (x - cx) * (x - cx) + (double) (z - cz) * (z - cz));
            return d < 12 || d > 44 ? Integer.MAX_VALUE : (int) Math.round(rua + 3 + .16 * d + (Ruin.noise(x * .2, 0, z * .2, 3) - .5) * 3) + 1;
        });
        if (q == null) {
            return null;
        }
        float ultima = 0;
        for (float x = q.x0 + .5f; x < q.x1; x++) {
            for (float z = q.z0 + .5f; z < q.z1; z++) {
                if (Math.hypot(x - pe.x, z - pe.z) <= 44) {
                    float p = passaEm(Math.atan2(z - pe.z, x - pe.x));
                    ultima = Math.max(ultima, p);
                    q.ini = Math.min(q.ini, p);
                }
            }
        }
        float a = (float) Math.atan2(q.c.z - pe.z, q.c.x - pe.x), giro = 8 + 5 * r.f(), fora = 3 + 3 * r.f(), ca = cos(a), sa = sin(a);
        q.t = Math.min(ultima, passaEm(a) + .09f);
        q.ini = Math.min(q.ini, q.t);
        q.vel.set(sa * giro + ca * fora, 5.5f + 2.5f * r.f(), -ca * giro + sa * fora);
        q.eixo.set(q.vel.z, 0, -q.vel.x).normalize();
        q.w = 1.05f + .35f * r.f();
        float meia = (q.y1 - q.y0) / 2, lar = Math.min(q.x1 - q.x0, q.z1 - q.z0) / 2, tc = 0;
        while (tc < 3) {
            float g = tomba(q, tc);
            if (q.c.y - pe.y + q.vel.y * tc - 13 * tc * tc <= (meia * Math.abs(cos(g)) + lar * Math.abs(sin(g))) * .86f) {
                break;
            }
            tc += .01f;
        }
        q.cai = tc;
        // where it lands, and what that raises
        Vector3f p = v3(q.c.x + q.vel.x * tc, pe.y, q.c.z + q.vel.z * tc);
        float tam = cl((float) Math.cbrt(q.k) * .62f, 6, 15);
        vento.baque(p, tam * 1.25f, tam * 1.05f, q.t + tc);
        vento.baque(v3(q.c.x, corte((float) Math.hypot(q.c.x - pe.x, q.c.z - pe.z)) - .5f, q.c.z), 9.5f, 4.5f, q.t);
        for (int i = 0; i < quantos(46); i++) {
            float an = VOLTA * r.f(), s = 5 + 13 * r.f();
            caco(v3(p.x + (r.f() - .5f) * tam, pe.y + 1 + 4 * r.f(), p.z + (r.f() - .5f) * tam), pe.y, v3(cos(an) * s + q.vel.x * .6f, 4 + 12 * r.f(), sin(an) * s + q.vel.z * .6f),
                    q.t + tc + .06f * r.f(), 1.5f + r.f(), .2f + .8f * r.f() * r.f());
        }
        for (int i = 0; i < quantos(26); i++) {
            float x = mx(q.x0, q.x1, r.f()), z = mx(q.z0, q.z1, r.f()), d = (float) Math.hypot(x - pe.x, z - pe.z);
            if (d < 44) {
                caco(v3(x, corte(d), z), pe.y, v3(q.vel.x * (.6f + 1.6f * r.f()), 3 + 7 * r.f(), q.vel.z * (.6f + 1.6f * r.f())), q.t + .02f * r.f(), 1.4f + .8f * r.f(), .14f + .4f * r.f());
            }
        }
        return q;
    }

    private static float tomba(Peca q, float k) {
        return q.w * k * Math.min(1, k * 1.6f);
    }

    @Override
    boolean pecas() {
        boolean fez = false;
        for (Peca q : predios) {
            float k = t - q.t;
            if (!girou || t < q.ini || k > q.cai + 1.5f) {
                continue;
            }
            k = Math.max(k, 0);
            float m = Math.min(k, q.cai), f = Math.max(0, k - q.cai), es = 1 - exp(-f * 4);
            Matrix4f onde = new Matrix4f().translation(q.c.x + q.vel.x * (m + .16f * es), Math.max(q.c.y + q.vel.y * m - 13 * m * m, pe.y) - f * f * 3, q.c.z + q.vel.z * (m + .16f * es))
                    .rotate(tomba(q, m) + .08f * es, q.eixo).translate(-q.c.x, -q.c.y, -q.c.z);
            q.desenha(this, onde, k <= 0 ? 0 : .10f * su(k / .5f) + 1.5f * su(f / 1.3f), pe.y, .035f);
            fez = true;
        }
        if (bateu && t - TB < 34 / 60f + 2) {
            placas.desenha(this, t - TB, 60);
            fez = true;
        }
        if (entulho != null && t > TF && t < TS + 1.8f && !(cortado() && !soltou)) {
            entulho.desenha(this, t, ganho(t), soltou ? TS : 1.0e6f, pe);
            fez = true;
        }
        return fez;
    }

    // ---------- the three blows ----------

    private Rasgo disco(float de, float ate, float comp, float vida, float sem, float R, float larg) {
        return new Rasgo(de, ate, comp, vida, sem, (tt, p, d) -> {
            float a = a0 - VOLTA * (tt - TG) / .5f;
            p.set(pe.x + cos(a) * R, corte(R) + .4f, pe.z + sin(a) * R);
            d.set(-cos(a), -.158f, -sin(a));
            return larg;
        });
    }

    // behind the cap of a loose staff (0 the one that strikes, 1 the other)
    private Rasgo ponta(float de, float ate, float comp, float vida, float sem, int qual, float larg) {
        Vector3f anel = new Vector3f();
        return new Rasgo(de, ate, comp, vida, sem, (tt, p, d) -> {
            if (pontas[qual * 2 + 1].vazio()) {
                p.set(pe);
                d.set(0, 1, 0);
                return 0;
            }
            pontas[qual * 2 + 1].em(tt, p);
            pontas[qual * 2].em(tt, anel);
            d.set(anel).sub(p);
            if (d.lengthSquared() < 1.0e-6f) {
                d.set(0, 1, 0);
            }
            d.normalize();
            return larg;
        });
    }

    private void gira() {
        girou = true;
        rasgos.add(disco(TG, TG1, .30f, .62f, 2.2f, 44, 30).pele(1.1f, .06f, 1));
        rasgos.add(disco(TG + .02f, TG1 + .02f, .22f, .5f, 7.1f, 23, 15).pele(.9f, .05f, 1));
        rasgos.add(ponta(TG, TG1 + .05f, .16f, .3f, 4.4f, 0, 1.5f).aco(1, .5f));
        rasgos.add(ponta(INICIO + 1.7f, TB + .1f, .16f, .36f, 9.3f, 0, 2.2f).aco(1, .35f));
    }

    private void bate() {
        bateu = true;
        float dx = dir.x, dz = dir.z, ex = -dz, ez = dx;
        for (int s = 1; s >= -1; s -= 2) {
            int l = s;
            rasgos.add(new Rasgo(TB, TB + 98 / VEL, .4f, .6f, 14 + s, (tt, p, d) -> {
                float a = (tt - TB) * VEL;
                p.set(onde.x + dx * a + ex * l * 3, onde.y + .8f, onde.z + dz * a + ez * l * 3);
                d.set(ex * l * .8f, .75f, ez * l * .8f).normalize();
                return 3 + 6 * sin(PI * cl(a / 120, 0, 1));
            }));
        }
        for (int i = 0; i < quantos(260); i++) {
            float a = 96 * r.f(), sd = r.f() < .5f ? -1 : 1, o = 5 * r.f(), w = 5 + 14 * r.f(), x = onde.x + dx * a + ex * sd * o, z = onde.z + dz * a + ez * sd * o, h = rua(x, z);
            caco(v3(x, h + .3f + 5 * r.f() * r.f(), z), h, v3(ex * sd * w + dx * 10 * r.f(), 5 + 14 * r.f(), ez * sd * w + dz * 10 * r.f()), TB + a / VEL + .02f * r.f(), 1.6f + r.f(),
                    .16f + .7f * r.f() * r.f());
        }
        estalo(new Vector3f(onde).add(0, .8f, 0), TB, .24f, 5, 46, cima(), .7f);
        vento.baque(onde, 15, 12, TB);
        vento.corte(onde, dx, dz, 96, VEL, 7, 10, TB);
        vala(onde, dx, dz, 96, 5.5f, 11, quantos(420), TB, VEL, 17, 9, 19);
        entulho = new Entulho(this, TF);
    }

    private void puxa() {
        tufao = true;
        rasgos.add(ponta(TF + .1f, TS, .13f, .22f, 3.9f, 0, 1.1f).aco(.9f, .5f));
        rasgos.add(ponta(TF + .1f, TS, .13f, .22f, 6.9f, 1, 1.1f).aco(.9f, .5f));
        // belts of air, wider the higher they are
        for (int i = 0; i < 5; i++) {
            float h = i / 4f, R = 7 + 15 * h, y = 2 + 26 * h, f = i * 2.1f;
            rasgos.add(new Rasgo(TF + .2f + .1f * i, TS, .5f, .45f, 20 + i * 1.7f, (tt, p, d) -> {
                float a = a0 + ganho(tt) * (.62f - .16f * h) + f, k = su((tt - TF) / .7f);
                p.set(pe.x + cos(a) * R * k, pe.y + y * k + sin(a * 1.3f + f), pe.z + sin(a) * R * k);
                d.set(-cos(a) * .35f, -.9f, -sin(a) * .35f).normalize();
                return 5 + 3 * h;
            }).pele(.8f, .06f, .12f));
        }
        for (int i = 0; i < quantos(46); i++) {
            float quando = TF + .1f + 1.75f * r.f(), a = VOLTA * r.f(), R = 14 + 30 * r.f(), g = .9f + .8f * r.f(), y = pe.y + .4f + 3 * r.f();
            sopros.mais(espira(a, g, R, 0, y), espira(a, g, R, .5f, y + .6f), espira(a, g, R, 1, y + 3 + 3 * r.f()), quando, .45f + .3f * r.f(), .7f, .55f + .6f * r.f(), 0, r.f());
        }
        vento.tufao(v3(pe.x, pe.y - .3f, pe.z), 19, 32, 2.15f, TF);
        for (int i = 0; i < 7; i++) {
            float a = VOLTA * r.f(), q = 14 + 20 * r.f();
            vento.baque(v3(pe.x + cos(a) * q, pe.y, pe.z + sin(a) * q), 7, 5, TF + .15f + i * .23f);
        }
    }

    private Vector3f espira(float a, float g, float R, float k, float y) {
        float q = R * (1 - .62f * k);
        return v3(pe.x + cos(a + g * k) * q, y, pe.z + sin(a + g * k) * q);
    }

    private void solta() {
        soltou = true;
        for (int i = 0; i < quantos(36); i++) {
            float a = VOLTA * r.f(), gi = (r.f() < .5f ? -1 : 1) * (.012f + .02f * r.f()), y = .4f + 8 * r.f() * r.f(), q = 5 + 10 * r.f();
            sopros.mais(raio(a, gi, y, q), raio(a, gi, y, q + 14), raio(a, gi, y, q + 30), TS + .02f + .12f * r.f(), .35f + .3f * r.f(), .8f, .6f + .7f * r.f(), 0, 0);
        }
        for (int i = 0; i < quantos(300); i++) {
            float a = VOLTA * r.f(), q = 22 * raiz(r.f()), w = 10 + 24 * r.f();
            caco(v3(pe.x + cos(a) * q, pe.y + .5f + 3 * r.f(), pe.z + sin(a) * q), pe.y, v3(cos(a) * w, 8 + 20 * r.f(), sin(a) * w), TS + q / 150, 2 + 1.2f * r.f(), .2f + .9f * r.f() * r.f());
        }
        estalo(v3(pe.x, pe.y + 1.5f, pe.z), TS, .3f, 10, 60, cima(), .75f);
        vento.baque(v3(pe.x, pe.y - 1, pe.z), 42, 25, TS);
        tigela(pe, 23, quantos(520), TS, 150, 28, 10, 16);
    }

    private Vector3f raio(float a, float gi, float y, float k) {
        return v3(pe.x + cos(a + gi * k) * k, pe.y + y + k * .10f, pe.z + sin(a + gi * k) * k);
    }

    // ---------- the frame ----------

    @Override
    void passa(double agora) {
        super.passa(agora);
        Vector3f[] p = PlayfulCloudRenderer.takeTips();
        if (p != null) {
            Vector3f c = rel(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
            for (int i = 0; i < 4; i++) {
                pontas[i].grava(t, p[i].add(c));
            }
        }
    }

    @Override
    void quadro(double agora) {
        vento.gira = -ganho(t) * .42f;
        vento(soltou ? 1.6f * exp(-(t - TS) * 1.6f) : tufao ? 1.3f * su((t - TF) / .5f) : bateu ? 1.2f * exp(-(t - TB) * 2) : girou ? 1.2f * exp(-(t - TG) * 1.5f) : 0);
        if (soltou) {
            dobra(v3(pe.x, pe.y + 2, pe.z), 16, .8f, t - TS, .4f);
        }
    }

    @Override
    void livra() {
        super.livra();
        placas.livra();
        if (entulho != null) {
            entulho.livra();
        }
        if (PlayfulCloudRenderer.watched == dono) {
            PlayfulCloudRenderer.watched = -1;
        }
    }
}
