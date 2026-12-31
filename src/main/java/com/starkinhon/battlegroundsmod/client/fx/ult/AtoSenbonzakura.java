// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Rio;
import com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Z, Senbonzakura: the blade comes apart from the point to the guard and is a river; it winds round the target and goes back to be
// a sword again. In the Bankai there are three. With nobody to chase it follows his aim, the far end later than the near one.
final class AtoSenbonzakura extends AtoByakuya {
    private static final float SAI = .15f, VELOZ = 45;
    // how many points the way has: up to the target, and round it
    private static final int IDA = 44, VOLTAS = 70, N = IDA + VOLTAS;

    private final boolean bankai;
    private final int nr;
    private final float[][][] via, antes;
    private final ArrayDeque<float[]> miras = new ArrayDeque<>();
    private final Vector3f alvoEm = new Vector3f();
    private int alvo = -1;
    // since when it chases this one, when the way last changed, when it was let go
    private float desde, mudou = -9, sol = -1, andou, vaiSolto = 1;
    private boolean temAntes, tinha, chegou;
    private float alto = 1.8f, largo = .6f;

    AtoSenbonzakura(int dono, Vec3 pos, boolean bankai, double agora) {
        super(SENBON, dono, pos, null, bankai ? 41 : 11, .4f, 0, false, agora, ROSA);
        this.bankai = bankai;
        nr = bankai ? 3 : 1;
        via = new float[nr][N][4];
        antes = new float[nr][N][4];
        for (int i = 0; i < nr; i++) {
            rios.add(new Rio(bankai ? 3400 : 6200, 25, .55f + .12f * i, bankai ? .092f : .098f, 1.25f, 0));
        }
        desde = q();
    }

    // 1 let go, 2 another target (b its id, below 0 none)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float a, float b) {
        if (fase == 1) {
            solta();
        } else if (sol < 0 && (int) a != alvo) {
            // from the way it has now to the new one, without a jump; the very first one just leaves for its target
            if (q() > SAI + .05f) {
                for (int i = 0; i < nr; i++) {
                    for (int k = 0; k < N; k++) {
                        System.arraycopy(via[i][k], 0, antes[i][k], 0, 4);
                    }
                }
                temAntes = true;
                mudou = t;
            }
            alvo = (int) a;
            desde = q();
            chegou = false;
            LivingEntity e = alvo < 0 ? null : vivo(alvo);
            if (e != null) {
                alvoEm.set(rel(e.getPosition(UltCena.parcial())));
                alto = Math.max(1, e.getBbHeight());
                largo = e.getBbWidth();
            }
        }
    }

    private void solta() {
        if (sol >= 0) {
            return;
        }
        sol = t;
        // some stay behind and come down slowly
        float[][] v = via[0];
        for (int i = n(bankai ? 620 : 420); i > 0; i--) {
            boolean roda = tinha && r.d() < .6;
            float[] p = via[(int) (r.d() * nr)][roda ? IDA + (int) (r.d() * VOLTAS) : 6 + (int) (r.d() * (tinha ? IDA - 6 : N - 8) * vaiSolto)];
            if (v[0][3] == 0) {
                return;
            }
            Vector3f c = v3(p[0] + (r.d() - .5) * .5, p[1] + (r.d() - .5) * .5, p[2] + (r.d() - .5) * .5), d;
            if (roda) {
                Vector3f e = new Vector3f(c).sub(alvoEm);
                e.y = 0;
                e.normalize();
                d = v3(e.x * 2.6 - e.z * 4, 1.2 + 2.4 * r.d(), e.z * 2.6 + e.x * 4);
            } else {
                d = gira((r.d() - .5) * 2, r.d() * 1.4, -3 - 5 * r.d());
            }
            soltas.um(t, c, d, t + .12f * r.f() + (roda ? 0 : .1f), 1.3f + r.f(), .06f + .06f * r.f(), 2.2f, .6f + .8f * r.f(), piso(c.x, c.z, tinha ? alvoEm.y : pes().y));
        }
    }

    @Override
    boolean aceita() {
        return !cortado() && sol < 0;
    }

    @Override
    boolean corta() {
        return !cortado() && sol < 0;
    }

    @Override
    float fim() {
        return sol > 0 ? sol + 2.4f : falou + 8;
    }

    @Override
    boolean quieto() {
        return sol > 0 && t > sol + 1.1f;
    }

    @Override
    Vec3 centro() {
        return tinha ? mundo(alvoEm) : super.centro();
    }

    @Override
    float[] espada() {
        float some = su((q() - SAI + .06f) / .22f), w = sol < 0 ? -1 : t - sol;
        return new float[] {Math.max(1 - some, w < 0 ? 0 : su((w - .28f) / .30f)), .5f * exp(-Math.abs(q() - SAI) * 12) + (w < 0 ? 0 : .6f * exp(-Math.abs(w - .5f) * 9)), 0};
    }

    // ---------- the way it goes ----------

    private static float cr(float a, float b, float c, float d, float f) {
        return .5f * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f * f * f);
    }

    private static Vector3f curva(Vector3f[] l, float k) {
        float x = cl(k, 0, 1) * (l.length - 1);
        int i = Math.min(l.length - 2, (int) x);
        Vector3f a = l[Math.max(0, i - 1)], b = l[i], c = l[i + 1], d = l[Math.min(l.length - 1, i + 2)];
        return new Vector3f(cr(a.x, b.x, c.x, d.x, x - i), cr(a.y, b.y, c.y, d.y, x - i), cr(a.z, b.z, c.z, d.z, x - i));
    }

    // Round the target: k 0 where it gets there, 1 its end.
    private Vector3f roda(int i, float k, float la, float tempo) {
        float a = i * 2.09f - .4f + tempo * 1.6f * la + la * k * (nr > 1 ? 1.5f : 1.85f) * 6.2832f, g = alto / 1.8f, raio = Math.max(1.12f, largo * .5f + .82f) + .16f * i;
        float y = (nr > 1 ? .35f + .62f * i : .35f) + (nr > 1 ? .7f : 1.75f) * k;
        return perto(alvoEm, Math.cos(a) * raio * (1 + .12f * sin(k * 9 + t * 3)), y * g + .12f * sin(k * 7 + t * 2.4f), Math.sin(a) * raio * (1 + .12f * sin(k * 8 - t * 2.6f + 1.57f)));
    }

    private void perseguindo(int i, Vector3f o) {
        float tempo = q() - desde, w = su((tempo - .6f) / .5f), f = i * 2.1f + .4f, la = i == 1 ? -1 : 1, am = nr > 1 ? 1.5f : .95f, dx = alvoEm.x - o.x, dz = alvoEm.z - o.z, d = Math.max(.6f, (float) Math.hypot(dx, dz)),
                g = cl(d / 10.5f, .12f, 1.5f), sobe = alvoEm.y + alto * .6f - o.y;
        rumo(dx, dz);
        Vector3f[] l = {o, perto(o, la * .45 * g, (.45 + .25 * i) * Math.min(1, g * 1.4) + sobe * .1, .13 * d), perto(o, la * am * g * (1 + .25 * w * sin(t * 1.7f + f)), (1 + .5 * i + .35 * w * sin(t * 2.3f + f)) * g + sobe * .4, .4 * d),
                perto(o, -la * am * .55 * g * (1 + .4 * w * sin(t * 1.4f + f + 1)), (.35 + .3 * w * sin(t * 1.9f + f)) * g + sobe * .75, .705 * d), roda(i, 0, la, tempo), roda(i, .06f, la, tempo)};
        for (int k = 0; k < IDA; k++) {
            float u = k / (IDA - 1f) * .86f;
            poe(i, k, curva(l, u), .10f + (nr > 1 ? .30f : .40f) * su(u * 2.2f) * (1 + .18f * sin(u * 13 - t * 5 + f)));
        }
        float c = via[i][IDA - 1][3];
        for (int k = 1; k <= VOLTAS; k++) {
            poe(i, IDA - 1 + k, roda(i, k / (float) VOLTAS, la, tempo), mx(c, .26f + .05f * sin(k * .4f - t * 6), Math.min(k / 12f, 1)));
        }
    }

    // Straight along his aim: the further out, the older the aim it still follows.
    private void livre(int i, Vector3f o) {
        for (int k = 0; k < N; k++) {
            float u = k / (N - 1f), s = u * Byakuya.SENBON_RANGE, f = i * 2.09f, so = su(s / 5);
            Vector3f m = mirava(t - s / 70), x = new Vector3f(m.z, 0, -m.x);
            if (x.lengthSquared() < 1.0e-4f) {
                x.set(rz, 0, -rx);
            }
            x.normalize();
            Vector3f y = new Vector3f(m).cross(x);
            float a = f + s * .24f - t * 2.2f, e = nr > 1 ? .85f * so : 0;
            Vector3f p = new Vector3f(m).mul(s).add(o).add(x.mul(e * (float) Math.cos(a) + .55f * so * sin(s * .42f - t * 3.1f + f))).add(y.mul(e * sin(a) + .34f * so * sin(s * .55f - t * 2.3f + f + 2)));
            poe(i, k, p, .10f + (nr > 1 ? .34f : .52f) * su(s / 6) * (1 + .22f * sin(s * .9f - t * 5 + f)));
        }
    }

    private void poe(int i, int k, Vector3f p, float raio) {
        float[] q = via[i][k];
        q[0] = p.x;
        q[1] = p.y;
        q[2] = p.z;
        q[3] = raio;
    }

    private Vector3f mirava(float quando) {
        float[] a = null;
        for (float[] m : miras) {
            if (m[0] <= quando || a == null) {
                a = m;
            }
            if (m[0] > quando) {
                float k = m == a ? 0 : cl((quando - a[0]) / Math.max(1.0e-4f, m[0] - a[0]), 0, 1);
                return v3(mx(a[1], m[1], k), mx(a[2], m[2], k), mx(a[3], m[3], k)).normalize();
            }
        }
        return a == null ? mira() : v3(a[1], a[2], a[3]);
    }

    @Override
    void quadro(double agora) {
        float q = q(), w = sol < 0 ? -1 : t - sol;
        Vector3f m = mira(), o = lamina(.4f);
        miras.addLast(new float[] {t, m.x, m.y, m.z});
        while (miras.size() > 2 && miras.peekFirst()[0] < t - .7f) {
            miras.removeFirst();
        }
        LivingEntity e = alvo < 0 ? null : vivo(alvo);
        if (e != null && sol < 0) {
            alvoEm.lerp(rel(e.getPosition(UltCena.parcial())), 1 - exp(-dt * 9));
        }
        tinha = alvo >= 0;
        boolean liga = q > SAI && w < .55f;
        if (!liga) {
            rios.forEach(Rio::para);
        }
        float muda = temAntes ? su((t - mudou) / .32f) : 1;
        temAntes &= muda < 1;
        andou += dt * 14;
        float an = andou + 7 * (1 - exp(-Math.max(0, q - SAI) * 3)) - (w > 0 ? 14 * w + 34 * (float) Math.pow(w, 1.6) : 0);
        for (int i = 0; liga && i < nr; i++) {
            if (tinha) {
                perseguindo(i, o);
            } else {
                livre(i, o);
            }
            float s = 0, ida = 0;
            for (int k = 1; k < N; k++) {
                if (muda < 1) {
                    for (int c = 0; c < 4; c++) {
                        via[i][k][c] = mx(antes[i][k][c], via[i][k][c], muda);
                    }
                }
                float[] a = via[i][k - 1], b = via[i][k];
                s += (float) Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2]));
                ida = k == IDA - 1 ? s : ida;
            }
            // 45 blocks a second to the target, a third of one to coil
            float at = Math.max(0, q - SAI - i * .03f), vai = !tinha || at < ida / VELOZ ? Math.min(1, at * VELOZ / s) : mx(ida / s, 1, 1 - (float) Math.pow(1 - cl((at - ida / VELOZ) / .35f, 0, 1), 1.5));
            if (w < 0) {
                vaiSolto = vai;
            } else {
                vai = vaiSolto * (1 - (float) Math.pow(cl(w / .5f, 0, 1), 1.4));
            }
            if (!chegou && tinha && w < 0 && at > ida / VELOZ && muda >= 1) {
                chegou = true;
                flores.add(new Flor(perto(alvoEm, 0, alto * .62, -.5), 1.6f, t, .32f, 0, .3f));
                treme(alvoEm, .03f);
            }
            rios.get(i).em(via[i], 0, vai, an + i * 7.3f, t * 1.5f, .75f * su((q - SAI) / .15f) * (olhos ? .7f : 1));
        }
        luz(tinha ? perto(alvoEm, 0, alto * .66, -.3) : new Vector3f(o).add(m.mul(4)), .3f, 4.5f, (tinha ? chegou ? .34f : 0 : .22f) * su((q - SAI) / .2f) * (w < 0 ? 1 : 1 - su(w / .4f)));
        v.set("uVento", liga ? .5f : .1f);
    }
}
