// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.ha;
import static com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.poe;

// The skin of Hashirama's kit (forja/hashirama-remake/site/golpes/madeira.js, approved 2026-12-30): living wood that really grows,
// loose leaves, chips and the earth it throws up.
final class HashiramaPecas {
    static final int CASCA = 0, LIMPA = 1, RAIZ = 2;
    static final float[][] LENHA = {{.62f, .46f, .28f}, {.44f, .31f, .19f}, {.78f, .62f, .40f}, {.30f, .25f, .17f}, {.36f, .38f, .20f}},
            TERRA = {{.47f, .33f, .22f}, {.40f, .28f, .19f}, {.55f, .40f, .27f}, {.50f, .50f, .51f}, {.36f, .55f, .22f}},
            FOLHA = {{.36f, .55f, .18f}, {.45f, .62f, .22f}, {.27f, .44f, .15f}, {.60f, .64f, .24f}, {.52f, .44f, .18f}},
            PETALA = {{.96f, .42f, .34f}, {.90f, .30f, .27f}, {1, .58f, .46f}, {.86f, .24f, .26f}, {1, .72f, .58f}};

    private HashiramaPecas() {
    }

    interface Grossura {
        float em(float u);
    }

    // One piece: a path with a thickness. The tip runs along it (v blocks a second from t) and the body fattens behind it.
    static final class Galho {
        final Vector3f[] p;
        final Grossura r;
        final float t, v;
        int n = 10, tipo;
        float gomos = 5, torce = .10f, nos = .10f, passo, treme = 1, ponta;

        Galho(float t, float v, Grossura r, Vector3f... p) {
            this.t = t;
            this.v = v;
            this.r = r;
            this.p = p;
        }

        Galho n(int n) {
            this.n = n;
            return this;
        }

        Galho tipo(int tipo) {
            this.tipo = tipo;
            return this;
        }

        Galho gomos(float g) {
            gomos = g;
            return this;
        }

        Galho torce(float g) {
            torce = g;
            return this;
        }

        Galho nos(float g) {
            nos = g;
            return this;
        }

        Galho passo(float g) {
            passo = g;
            return this;
        }

        Galho treme(float g) {
            treme = g;
            return this;
        }

        Galho ponta(float g) {
            ponta = g;
            return this;
        }
    }

    // Many pieces in one mesh, worked out away from the game's own thread.
    static final class Galhos {
        final Vals u = new Vals();
        final Palco palco;
        float ini = 1.0e9f, fim = -1.0e9f;
        // how much of it is gone, and how much went back where it came from
        float some, sai;
        private CompletableFuture<Forma> conta;
        private Mesh malha;
        private boolean solta;

        private record Forma(int[] ix, float[] c, float[] o, float[] nn, float[] i, float[] l, float[] j) {
        }

        Galhos(Palco palco, List<Galho> l, float sem) {
            this.palco = palco;
            for (Galho g : l) {
                ini = Math.min(ini, g.t);
                fim = Math.max(fim, g.t + 4);
            }
            List<Galho> lista = List.copyOf(l);
            u.set("uSei", .55f, .95f, .30f).set("uSeg", 0, 0, 0).set("uFuros", 0);
            conta = lista.isEmpty() ? null : CompletableFuture.supplyAsync(() -> faz(lista, sem), Util.backgroundExecutor());
        }

        // null while it is still being worked out or has nothing to show
        Mesh pronta(float t, float some, float sai) {
            if (t <= ini || some >= .98f || solta) {
                return null;
            }
            if (malha == null) {
                if (conta == null || !conta.isDone() || conta.isCompletedExceptionally()) {
                    return null;
                }
                Forma f = conta.join();
                conta = null;
                malha = new Mesh(f.ix).data(0, 3, f.o).data(1, 3, f.nn).data(4, 4, f.c).data(6, 4, f.i).data(5, 3, f.l).data(7, 4, f.j);
            }
            u.set("uK", t).set("uSome", some).set("uSai", sai);
            return malha;
        }

        void desenha(UltAto ato, float t, float morre) {
            Mesh m = pronta(t, Math.max(some, morre), sai);
            if (m != null) {
                ato.desenha("hs_galho", m, 0, UltGl.SOLIDA, palco == null ? u : palco.daqui(u));
            }
        }

        void livra() {
            solta = true;
            conta = null;
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }

        private static Forma faz(List<Galho> l, float sem) {
            int nv = 0, ni = 0;
            float[][] comp = new float[l.size()][];
            Vector3f[][] fino = new Vector3f[l.size()][];
            int[] ms = new int[l.size()];
            for (int g = 0; g < l.size(); g++) {
                Galho q = l.get(g);
                fino[g] = fino(q.p);
                comp[g] = comprimentos(fino[g]);
                float L = comp[g][80], ps = q.passo > 0 ? q.passo : Math.max(.5f, L / 60);
                ms[g] = Math.max(4, (int) Math.ceil(L / ps));
                nv += (ms[g] + 1) * (q.n + 1);
                ni += ms[g] * q.n * 6;
            }
            float[] C = new float[nv * 4], O = new float[nv * 3], N = new float[nv * 3], I = new float[nv * 4], Lo = new float[nv * 3], J = new float[nv * 4];
            int[] ix = new int[ni];
            int base = 0, k = 0;
            for (int gi = 0; gi < l.size(); gi++) {
                Galho g = l.get(gi);
                int m = ms[gi], n = g.n;
                float L = comp[gi][80], sd = ha(gi * 3.71f + sem), dur = L / g.v, pt = g.ponta > 0 ? g.ponta : Math.max(1.2f, g.r.em(.3f) * 3.2f);
                Vector3f[] pts = new Vector3f[m + 1];
                for (int i = 0; i <= m; i++) {
                    pts[i] = em(g.p, fino[gi], comp[gi], (float) i / m);
                }
                Vector3f x = null, t = new Vector3f(), y = new Vector3f();
                Vector3f[][] li = new Vector3f[m + 1][n + 1];
                for (int i = 0; i <= m; i++) {
                    float u = (float) i / m, R = Math.max(g.r.em(u), 0);
                    t.set(pts[Math.min(m, i + 1)]).sub(pts[Math.max(0, i - 1)]).normalize();
                    if (x == null) {
                        x = Math.abs(t.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0).cross(t);
                    }
                    x.fma(-x.dot(t), t).normalize();
                    y.set(t).cross(x);
                    for (int j = 0; j <= n; j++) {
                        double an = (j % n) / (double) n * 2 * Math.PI, a2 = an + g.torce * u * L + sd * 6;
                        double go = Math.pow(Math.abs(Math.cos(a2 * g.gomos / 2 + Math.sin(u * L * .22 + sd * 9) * .7)), .75);
                        double ir = 1 + g.nos * (Math.sin(an * 2 + u * L * .55 + sd * 20) * .6 + Math.sin(an * 3 - u * L * .9 + sd * 40) * .4);
                        float rr = (float) (R * (.80 + .27 * go) * ir), ca = (float) Math.cos(an), sa = (float) Math.sin(an);
                        li[i][j] = new Vector3f(x).mul(ca * rr).fma(sa * rr, y);
                        int o = base + i * (n + 1) + j;
                        poe(C, o * 4, pts[i].x, pts[i].y, pts[i].z, u * L);
                        poe(I, o * 4, g.t, dur, L, sd);
                        poe(J, o * 4, pt, g.treme, g.tipo, 0);
                        Lo[o * 3] = ca * Math.max(rr, .3f);
                        Lo[o * 3 + 1] = sa * Math.max(rr, .3f);
                        Lo[o * 3 + 2] = (float) Math.pow(Math.max(1 - go, 0), 2.2);
                    }
                }
                Vector3f du = new Vector3f(), dv = new Vector3f();
                for (int i = 0; i <= m; i++) {
                    int a = Math.max(0, i - 1), b = Math.min(m, i + 1);
                    for (int j = 0; j <= n; j++) {
                        Vector3f q = li[i][j];
                        du.set(li[b][j]).add(pts[b]).sub(li[a][j]).sub(pts[a]);
                        dv.set(li[i][(j + 1) % n]).sub(li[i][(j + n - 1) % n]);
                        if (dv.lengthSquared() < 1.0e-8f) {
                            dv.set(q);
                        } else {
                            dv.cross(du);
                        }
                        if (dv.dot(q) < 0) {
                            dv.negate();
                        }
                        if (dv.lengthSquared() < 1.0e-9f) {
                            dv.set(pts[b]).sub(pts[a]);
                        }
                        dv.normalize();
                        int o = (base + i * (n + 1) + j) * 3;
                        O[o] = q.x;
                        O[o + 1] = q.y;
                        O[o + 2] = q.z;
                        N[o] = dv.x;
                        N[o + 1] = dv.y;
                        N[o + 2] = dv.z;
                    }
                }
                for (int i = 0; i < m; i++) {
                    for (int j = 0; j < n; j++) {
                        int a = base + i * (n + 1) + j, b = a + n + 1;
                        ix[k++] = a;
                        ix[k++] = a + 1;
                        ix[k++] = b;
                        ix[k++] = a + 1;
                        ix[k++] = b + 1;
                        ix[k++] = b;
                    }
                }
                base += (m + 1) * (n + 1);
            }
            return new Forma(ix, C, O, N, I, Lo, J);
        }
    }

    // ---------- the page's curve: a centripetal Catmull-Rom, walked by its length ----------

    private static Vector3f[] fino(Vector3f[] p) {
        Vector3f[] r = new Vector3f[81];
        for (int i = 0; i <= 80; i++) {
            r[i] = curva(p, i / 80f);
        }
        return r;
    }

    private static float[] comprimentos(Vector3f[] f) {
        float[] c = new float[f.length];
        for (int i = 1; i < f.length; i++) {
            c[i] = c[i - 1] + f[i].distance(f[i - 1]);
        }
        return c;
    }

    private static Vector3f em(Vector3f[] p, Vector3f[] f, float[] c, float u) {
        float q = u * c[80];
        int i = 0;
        while (i < 79 && c[i + 1] < q) {
            i++;
        }
        float d = c[i + 1] - c[i];
        return curva(p, (i + (d < 1.0e-6f ? 0 : Math.min((q - c[i]) / d, 1))) / 80f);
    }

    static Vector3f curva(Vector3f[] p, float t) {
        int l = p.length;
        if (l == 2) {
            return new Vector3f(p[0]).lerp(p[1], t);
        }
        float q = (l - 1) * t;
        int i = (int) Math.floor(q);
        float w = q - i;
        if (w == 0 && i == l - 1) {
            i = l - 2;
            w = 1;
        }
        Vector3f p1 = p[i], p2 = p[i + 1];
        Vector3f p0 = i > 0 ? p[i - 1] : new Vector3f(p[0]).mul(2).sub(p[1]), p3 = i + 2 < l ? p[i + 2] : new Vector3f(p[l - 1]).mul(2).sub(p[l - 2]);
        float d0 = (float) Math.sqrt(p0.distance(p1)), d1 = (float) Math.sqrt(p1.distance(p2)), d2 = (float) Math.sqrt(p2.distance(p3));
        if (d1 < 1.0e-4f) {
            d1 = 1;
        }
        if (d0 < 1.0e-4f) {
            d0 = d1;
        }
        if (d2 < 1.0e-4f) {
            d2 = d1;
        }
        return new Vector3f(eixo(p0.x, p1.x, p2.x, p3.x, d0, d1, d2, w), eixo(p0.y, p1.y, p2.y, p3.y, d0, d1, d2, w), eixo(p0.z, p1.z, p2.z, p3.z, d0, d1, d2, w));
    }

    private static float eixo(float a, float b, float c, float d, float d0, float d1, float d2, float t) {
        float t1 = ((b - a) / d0 - (c - a) / (d0 + d1) + (c - b) / d1) * d1, t2 = ((c - b) / d1 - (d - b) / (d1 + d2) + (d - c) / d2) * d1;
        return b + t1 * t + (-3 * b + 3 * c - 2 * t1 - t2) * t * t + (2 * b - 2 * c + t1 + t2) * t * t * t;
    }

    // ---------- loose leaves and petals ----------

    static final class Folhas extends Peca {
        private final float sem;

        Folhas(UltAto ato, Palco palco, float sem) {
            super(ato, palco);
            this.sem = sem;
        }

        void mais(float x, float y, float z, float vx, float vy, float vz, float t, float dura, float g, float chao, boolean petala) {
            int i = n, o = abre();
            float[] cor = (petala ? PETALA : FOLHA)[(int) (ha(i * 4.1f + 2) * 5) % 5];
            poe(a, o, x, y, z, ha(i * 2.37f + sem));
            poe(b, o, vx, vy, vz, t);
            poe(c, o, cor[0], cor[1], cor[2], dura);
            poe(d, o, g, chao, petala ? 1 : 0, 0);
            vale(t, dura);
        }

        @Override
        Mesh forma() {
            return plano(2, 3);
        }

        @Override
        void liga(Mesh m) {
            m.each(3, 4, a).each(6, 4, b).each(4, 4, c).each(5, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {3, 4, 5, 6};
        }

        void desenha(float t) {
            desenha("hs_folha", t, UltGl.SOLIDA);
        }
    }

    // ---------- chips of wood ----------

    static final class Lascas extends Peca {
        private final float sem;
        private final float[][] cores;

        Lascas(UltAto ato, Palco palco, float sem, float[][] cores, float queda) {
            super(ato, palco);
            this.sem = sem;
            this.cores = cores;
            u.set("uGr", queda);
        }

        void mais(float x, float y, float z, float vx, float vy, float vz, float t, float dura, float g, float chao) {
            int i = n, o = abre();
            float[] cor = cores[(int) (ha(i * 3.3f + 1) * 4.6f) % cores.length];
            poe(a, o, x, y, z, ha(i * 2.11f + sem));
            poe(b, o, vx, vy, vz, t);
            poe(c, o, cor[0], cor[1], cor[2], dura);
            poe(d, o, g, chao, 0, 0);
            vale(t, dura);
        }

        @Override
        Mesh forma() {
            return cubo();
        }

        @Override
        void liga(Mesh m) {
            m.each(3, 4, a).each(4, 4, b).each(9, 4, c).each(5, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {3, 4, 5, 9};
        }

        void desenha(float t) {
            desenha("hs_lasca", t, UltGl.SOLIDA);
        }
    }

    // ---------- leaves in blocks ---------- they sprout at the tip of a branch and sway together; the scene lights them like the world
    static final class Copa {
        private record Bloco(Vec3 p, float t, float s, float h, BlockState bloco) {
        }

        private final Palco palco;
        private final List<Bloco> l = new ArrayList<>();
        float some;

        Copa(Palco palco) {
            this.palco = palco;
        }

        void mais(float x, float y, float z, float t, float s, BlockState bloco) {
            l.add(new Bloco(palco.mundo(x, y, z), t, s, ha(l.size() * 1.93 + 4), bloco));
        }

        boolean desenha(Vec3 cam, float t, float tc, float morre) {
            float some = Math.max(this.some, morre);
            if (l.isEmpty() || some >= 1) {
                return false;
            }
            Minecraft mc = Minecraft.getInstance();
            MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
            PoseStack pose = new PoseStack();
            for (Bloco b : l) {
                float q = tc - b.t, k = q <= 0 ? 0 : 1 - (float) (Math.exp(-q * 7) * Math.cos(q * 13));
                k *= b.s * (1 - UltAto.su((some - b.h * .7f) / .3f));
                if (k < .01f) {
                    continue;
                }
                double v = .1 + .05 * b.h, x = b.p.x + Math.sin(t * 1.5 + b.p.x * .2 + b.p.z * .16) * v, y = b.p.y + Math.sin(t * 1.9 + b.p.x * .3) * .5 * v, z = b.p.z + Math.cos(t * 1.3 + b.p.z * .22) * v;
                pose.pushPose();
                pose.translate(x - cam.x, y - cam.y, z - cam.z);
                pose.scale(k, k, k);
                pose.translate(-.5, -.5, -.5);
                WorldBlocks.single(mc.getBlockRenderer(), b.bloco, pose, source, LevelRenderer.getLightColor(mc.level, BlockPos.containing(b.p)));
                pose.popPose();
            }
            source.endBatch();
            return true;
        }
    }

    // A cube of side 1 with the normals of its faces (UltGl.cube has none).
    static Mesh cubo() {
        float[] p = new float[72], nn = new float[72];
        int[] ix = new int[36];
        for (int f = 0; f < 6; f++) {
            int e = f / 2, u = (e + 1) % 3, w = (e + 2) % 3;
            float l = (f & 1) * 2 - 1;
            for (int i = 0; i < 4; i++) {
                int o = f * 12 + i * 3;
                p[o + e] = l * .5f;
                p[o + u] = (i & 1) - .5f;
                p[o + w] = (i >> 1) - .5f;
                nn[o + e] = l;
            }
            int[] q = l > 0 ? new int[] {0, 1, 2, 1, 3, 2} : new int[] {0, 2, 1, 1, 2, 3};
            for (int i = 0; i < 6; i++) {
                ix[f * 6 + i] = f * 4 + q[i];
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, nn);
    }

    // A flat sheet from -1 to 1 cut in nx by ny, with its uv.
    static Mesh plano(int nx, int ny) {
        float[] p = new float[(nx + 1) * (ny + 1) * 3], uv = new float[(nx + 1) * (ny + 1) * 2];
        for (int i = 0, o = 0, q = 0; i <= nx; i++) {
            for (int j = 0; j <= ny; j++, o += 3) {
                uv[q++] = i / (float) nx;
                uv[q++] = j / (float) ny;
                p[o] = i * 2f / nx - 1;
                p[o + 1] = j * 2f / ny - 1;
            }
        }
        return SaitamaPecas.grade(p, nx, ny, 0).data(2, 2, uv);
    }

    // ---------- the earth ---------- up to four clouds at once, the biggest needs drawn first

    // c, how old it is, how long it lives, its front, how thick, how high, full or a ring, how strong, how fast it climbs, seed
    record Nuvem(float x, float y, float z, float q, float dura, float R, float E, float H, boolean cheia, float f, float sobe, float s) {
        Nuvem(Vector3f c, float q, float dura, float R, float E, float H, boolean cheia, float f, float sobe, float s) {
            this(c.x, c.y, c.z, q, dura, R, E, H, cheia, f, sobe, s);
        }
    }

    // false = nothing of it in the air now
    static boolean poeira(AtoHashirama ato, List<Nuvem> l, int passos) {
        float[] a = new float[16], b = new float[16], c = new float[16];
        float x0 = 1.0e9f, x1 = -1.0e9f, z0 = 1.0e9f, z1 = -1.0e9f, y0 = 1.0e9f, y1 = -1.0e9f;
        List<Nuvem> vivas = new ArrayList<>();
        for (Nuvem e : l) {
            if (e.q > 0 && e.q < e.dura && vivas.size() < 4) {
                vivas.add(e);
            }
        }
        for (int i = 0; i < vivas.size(); i++) {
            Nuvem e = vivas.get(i);
            poe(a, i * 4, e.x, e.y, e.z, e.R);
            poe(b, i * 4, e.E, e.H, e.q / e.dura, e.q);
            poe(c, i * 4, e.cheia ? 1 : 0, e.f * UltAto.su(e.q / .12f), e.sobe, e.s);
            float L = e.R + e.E * 2.2f;
            x0 = Math.min(x0, e.x - L);
            x1 = Math.max(x1, e.x + L);
            z0 = Math.min(z0, e.z - L);
            z1 = Math.max(z1, e.z + L);
            y0 = Math.min(y0, e.y - 2);
            y1 = Math.max(y1, e.y + e.H * 2.1f);
        }
        if (vivas.isEmpty()) {
            return false;
        }
        ato.volLiga = true;
        ato.passos = passos;
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        ato.v.set("uPa", a).set("uPb", b).set("uPc", c).set("uPt", .86f, .88f, .80f)
                .set("uVS", (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, (float) Math.sqrt(dx * dx + dy * dy + dz * dz) / 2).set("uPiso", y0);
        return true;
    }
}
