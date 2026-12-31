// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Warm;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.TentacleSpine;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The five tentacles of the V in the anime's flesh (forja/shigaraki-remake/site/golpes: carne.js Tentaculo, tentaculos.js): some
// hundreds of hands each, no two the same, around a dark core, growing from the root to the tip. The hands are made once, away
// from the drawing, and stay on the card; each frame only sends the forty points of each spine (TentacleSpine, the same the
// server hits with). What has not grown yet is not even asked for.
final class ShigTenta {
    private static final int KK = TentacleSpine.KK;
    // the mod's tentacles are thicker than the page's (Stark, 2026-11-13): the hands go with them
    private static final double MAO = 1.18 * 1.2;

    private static final class Feita {
        float[] pos = new float[1 << 19], nor = new float[1 << 19], anc = new float[1 << 19], q = new float[1 << 19];
        int[] idx = new int[1 << 20], ate;
        int nv, ni;

        void vert(double x, double y, double z, double nx, double ny, double nz, double u, double sem, double a, double b, float q0, float q1, float q2, float q3) {
            if (nv * 4 + 4 > anc.length) {
                pos = Arrays.copyOf(pos, pos.length * 2);
                nor = Arrays.copyOf(nor, nor.length * 2);
                anc = Arrays.copyOf(anc, anc.length * 2);
                q = Arrays.copyOf(q, q.length * 2);
            }
            int i = nv * 3, j = nv * 4;
            pos[i] = (float) x;
            pos[i + 1] = (float) y;
            pos[i + 2] = (float) z;
            nor[i] = (float) nx;
            nor[i + 1] = (float) ny;
            nor[i + 2] = (float) nz;
            anc[j] = (float) u;
            anc[j + 1] = (float) sem;
            anc[j + 2] = (float) a;
            anc[j + 3] = (float) b;
            q[j] = q0;
            q[j + 1] = q1;
            q[j + 2] = q2;
            q[j + 3] = q3;
            nv++;
        }

        void tri(int a) {
            if (ni >= idx.length) {
                idx = Arrays.copyOf(idx, idx.length * 2);
            }
            idx[ni++] = a;
        }
    }

    private record Pronta(Mesh[] malhas, int[][] ate) {
    }

    private static CompletableFuture<Pronta> fazendo;
    private static Mesh[] malhas;
    private static int[][] ate;
    private static boolean falhou;

    static void prepara() {
        if (fazendo == null && malhas == null && !falhou) {
            fazendo = CompletableFuture.supplyAsync(() -> junta(Arrays.stream(TentacleSpine.DEFS).parallel().map(ShigTenta::faz).toArray(Feita[]::new)));
        }
    }

    // Somebody with this soul is around (Warm): one of them per frame goes to the card.
    static void aquece() {
        prepara();
        for (int i = 0; i < TentacleSpine.DEFS.length; i++) {
            int k = i;
            Warm.add(() -> {
                if (falhou) {
                    return true;
                }
                if (!pronto()) {
                    return false;
                }
                malhas[k].sobe();
                return true;
            });
        }
    }

    private static Pronta junta(Feita[] f) {
        Mesh[] m = new Mesh[f.length];
        int[][] ate = new int[f.length][];
        for (int i = 0; i < f.length; i++) {
            Feita x = f[i];
            m[i] = new Mesh(Arrays.copyOf(x.idx, x.ni)).data(0, 3, Arrays.copyOf(x.pos, x.nv * 3)).data(1, 3, Arrays.copyOf(x.nor, x.nv * 3)).data(4, 4, Arrays.copyOf(x.anc, x.nv * 4))
                    .data(3, 4, Arrays.copyOf(x.q, x.nv * 4));
            ate[i] = x.ate;
        }
        return new Pronta(m, ate);
    }

    // How many indices are out when d blocks of it are (one entry per block).
    private static Feita faz(TentacleSpine.Def c) {
        Sorte r = new Sorte(c.seed);
        Feita f = new Feita();
        int blocos = (int) Math.ceil(c.L) + 2;
        f.ate = new int[blocos];
        int N = (int) Math.ceil(c.L / .6) + 1;
        for (int k = 0; k < N; k++) {
            float d = (float) Math.min(k * .6, c.L);
            double R = c.radius(d) * .62;
            for (int a = 0; a < 10; a++) {
                double g = a / 10.0 * ShigPecas.PI2, co = Math.cos(g), si = Math.sin(g);
                f.vert(0, co * R, si * R, 0, co, si, d / c.L, -1, 0, 0, 0, 0, 0, -1);
            }
        }
        for (int k = 0; k < N - 1; k++) {
            for (int a = 0; a < 10; a++) {
                int b = (a + 1) % 10, x = k * 10 + a, y = k * 10 + b;
                for (int i : new int[] {x, y, x + 10, y, y + 10, x + 10}) {
                    f.tri(i);
                }
            }
        }
        Arrays.fill(f.ate, f.ni);
        for (double d = .6; d < c.L + .6;) {
            double R = c.radius((float) Math.min(d, c.L)), tz = Tinta.su((d / c.L - .85) / .15), sm = (.62 + .66 * Math.min(R / 2, 1.2)) * MAO;
            int nc = (int) Math.max(4, Math.round(ShigPecas.PI2 * R * .8 / (sm * .66)));
            double f0 = r.d() * ShigPecas.PI2;
            for (int h = 0; h < nc; h++) {
                double s = sm * (.72 + r.d() * .6), th = f0 + (h + (r.d() - .5) * .7) / nc * ShigPecas.PI2, dd = Math.max(.3, Math.min(c.L + .3, d + (r.d() - .5) * .7));
                double rr = c.radius((float) Math.min(dd, c.L)) * (.45 + r.d() * .42), co = Math.cos(th), si = Math.sin(th);
                double fr = (r.d() < .12 - tz * .1 ? -1 : 1) * (.45 + r.d() * .75 + tz * 1.2), po = .35 + r.d() * .75 - tz * .2, ta = (r.d() - .5) * .9;
                Vector3f fora = new Vector3f(0, (float) co, (float) si), dir = new Vector3f((float) fr, (float) (co * po + si * ta), (float) (si * po - co * ta)).normalize();
                Vector3f cima = new Vector3f(dir).mul(-fora.dot(dir)).add(fora);
                if (cima.lengthSquared() < 1e-3) {
                    cima.set(0, 1, 0).cross(dir);
                }
                cima.normalize().rotateAxis((float) ((r.d() - .5) * 2.4), dir.x, dir.y, dir.z);
                Vector3f lado = new Vector3f(cima).cross(dir).normalize();
                Forma g = ShigPecas.mao(r, Jeito.LONGE);
                double sem = r.d();
                int base = f.nv;
                float[] p = g.pos(), n = g.nrm(), q = g.q();
                for (int i = 0; i < g.nv; i++) {
                    double x = p[i * 3] * s, y = p[i * 3 + 1] * s, z = p[i * 3 + 2] * s, a = n[i * 3], b = n[i * 3 + 1], e = n[i * 3 + 2];
                    f.vert(lado.x * x + cima.x * y + dir.x * z, lado.y * x + cima.y * y + dir.y * z, lado.z * x + cima.z * y + dir.z * z, lado.x * a + cima.x * b + dir.x * e,
                            lado.y * a + cima.y * b + dir.y * e, lado.z * a + cima.z * b + dir.z * e, dd / c.L, sem, co * rr, si * rr, q[i * 4], q[i * 4 + 1], q[i * 4 + 2], q[i * 4 + 3]);
                }
                for (int i : g.idx()) {
                    f.tri(base + i);
                }
            }
            d += (.55 + r.d() * .3) * sm;
            // these hands may stand up to .35 before this ring: they are asked for from there on
            for (int b = (int) Math.max(0, Math.floor(d - 1.5)); b < blocos; b++) {
                f.ate[b] = f.ni;
            }
        }
        return f;
    }

    private static boolean pronto() {
        if (malhas != null) {
            return true;
        }
        prepara();
        if (falhou || fazendo == null || !fazendo.isDone()) {
            return false;
        }
        try {
            Pronta f = fazendo.join();
            ate = f.ate();
            malhas = f.malhas();
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Could not build Shigaraki's tentacles", e);
            falhou = true;
        }
        fazendo = null;
        return malhas != null;
    }

    // ---------- one cast ----------

    private final int marca;
    private final float[][][] S = new float[TentacleSpine.DEFS.length][KK][3];
    private final float[] cresce = new float[TentacleSpine.DEFS.length];
    private final float[][] n = new float[KK][], b = new float[KK][], us = new float[TentacleSpine.DEFS.length][KK * 3], un = new float[TentacleSpine.DEFS.length][KK * 3],
            ub = new float[TentacleSpine.DEFS.length][KK * 3];

    // marca: who they go after (+1; 0 = nobody).
    ShigTenta(int marca) {
        this.marca = marca;
        prepara();
    }

    void anda(UnaryOperator<Vec3> local, double t, double corte) {
        float[] mira = null;
        var level = Minecraft.getInstance().level;
        if (marca > 0 && level != null && level.getEntity(marca - 1) instanceof LivingEntity m && m.isAlive()) {
            Vec3 p = local.apply(m.getPosition(UltCena.parcial()).add(0, .4, 0));
            mira = new float[] {(float) p.x, (float) p.y, (float) p.z};
        }
        double c = corte < 0 ? 1 : 1 - Tinta.su((t - corte) / .8);
        for (int i = 0; i < S.length; i++) {
            TentacleSpine.Def d = TentacleSpine.DEFS[i];
            cresce[i] = (float) (d.grow((float) t) * c);
            if (cresce[i] <= .001f) {
                continue;
            }
            TentacleSpine.spine(d, (float) t, mira, S[i]);
            TentacleSpine.frames(S[i], n, b);
            for (int k = 0; k < KK; k++) {
                System.arraycopy(S[i][k], 0, us[i], k * 3, 3);
                System.arraycopy(n[k], 0, un[i], k * 3, 3);
                System.arraycopy(b[k], 0, ub[i], k * 3, 3);
            }
        }
    }

    // Where the end of one is, or null while it is not all out.
    Vec3 ponta(int i) {
        float[] p = S[i][KK - 1];
        return cresce[i] < .9f ? null : new Vec3(p[0], p[1], p[2]);
    }

    void desenha(double t, Vals cena) {
        if (!pronto()) {
            return;
        }
        for (int i = 0; i < malhas.length; i++) {
            float g = cresce[i];
            if (g <= .001f) {
                continue;
            }
            TentacleSpine.Def d = TentacleSpine.DEFS[i];
            malhas[i].usa = ate[i][Math.min(ate[i].length - 1, (int) Math.ceil(g * d.L) + 1)];
            UltGl.mesh("shig_tenta", malhas[i], 0, UltGl.SOLIDA, cena, new Vals().set("uP", us[i]).set("uN", un[i]).set("uB", ub[i]).set("uL", d.L).set("uGrow", g * (1 + 2.6f / d.L)).set("uK", (float) t)
                    .set("uRad", d.Rr, d.Rm, d.tipK).set("uDis", 0));
        }
    }
}
