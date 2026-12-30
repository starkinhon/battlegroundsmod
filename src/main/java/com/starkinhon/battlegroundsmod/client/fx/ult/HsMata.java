// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.hs.HsWood;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsEpic;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

// Hashirama's wood that stays in the world: the trees, the stakes, the tower and the stump. The server puts blocks (you stand on
// them, hide behind them, break them); with the new look on those blocks aren't drawn and the living wood of the preview stands in
// their place, growing as they come. Where a blow breaks some of them the wood is torn open. It lives apart from the moves (they
// last ten seconds, the wood forty), and is drawn before anything else so every sky and light falls on it like on the ground.
public final class HsMata {
    private static final int FUROS = 16;
    private static final double LONGE = 210;
    private static final List<Grupo> GRUPOS = new ArrayList<>();
    // the hidden blocks, a bit each, by section. Read by the threads that build the chunks.
    private static final ConcurrentHashMap<Long, long[]> SUMIDOS = new ConcurrentHashMap<>();
    private static volatile boolean algum;
    private static ClientLevel mundo;
    // the stakes that arrived in this tick, before they become one mesh
    private static Grupo aberto;
    private static double abertoEm;

    private HsMata() {
    }

    private static final class Grupo {
        final Vec3 zero;
        final boolean torre;
        final double nasceu = UltCena.agora();
        final List<Galho> l = new ArrayList<>();
        // the paths, thick as they are: x, y, z, r
        final List<float[]> linhas = new ArrayList<>();
        final float[] furos = new float[FUROS * 4];
        double morre = 1.0e9;
        float dura = 1.3f, x0 = 1.0e9f, y0 = 1.0e9f, z0 = 1.0e9f, x1 = -1.0e9f, y1 = -1.0e9f, z1 = -1.0e9f;
        int quantos;
        Galhos malha;

        Grupo(Vec3 zero, boolean torre) {
            this.zero = zero;
            this.torre = torre;
        }

        void mais(Galho g) {
            l.add(g);
            float comp = 0;
            for (int i = 1; i < g.p.length; i++) {
                comp += g.p[i].distance(g.p[i - 1]);
            }
            int m = Math.max(2, Math.min(40, (int) comp));
            float[] f = new float[(m + 1) * 4];
            for (int i = 0; i <= m; i++) {
                Vector3f p = HashiramaPecas.curva(g.p, i / (float) m);
                float r = g.r.em(i / (float) m);
                SaitamaPecas.poe(f, i * 4, p.x, p.y, p.z, r);
                x0 = Math.min(x0, p.x - r - 2);
                y0 = Math.min(y0, p.y - r - 2);
                z0 = Math.min(z0, p.z - r - 2);
                x1 = Math.max(x1, p.x + r + 2);
                y1 = Math.max(y1, p.y + r + 2);
                z1 = Math.max(z1, p.z + r + 2);
            }
            linhas.add(f);
        }

        // The server's straight stake: the drawn one bends away from it, and its blocks still have to hide.
        void reta(Vector3f de, Vector3f d, float len, float raio) {
            int m = Math.max(2, (int) len);
            float[] f = new float[(m + 1) * 4];
            for (int i = 0; i <= m; i++) {
                float u = i / (float) m, r = raio * (u < .15f ? 1.15f - u : 1 - (float) Math.pow((u - .15f) / .85f, 1.35)), x = de.x + d.x * len * u + .5f, y = de.y + d.y * len * u, z = de.z + d.z * len * u + .5f;
                SaitamaPecas.poe(f, i * 4, x, y, z, r + .3f);
                x0 = Math.min(x0, x - r - 3);
                y0 = Math.min(y0, y - r - 3);
                z0 = Math.min(z0, z - r - 3);
                x1 = Math.max(x1, x + r + 3);
                y1 = Math.max(y1, y + r + 3);
                z1 = Math.max(z1, z + r + 3);
            }
            linhas.add(f);
        }

        // Is this block one of its own?
        boolean tem(BlockPos b) {
            float x = (float) (b.getX() + .5 - zero.x), y = (float) (b.getY() + .5 - zero.y), z = (float) (b.getZ() + .5 - zero.z);
            if (x < x0 || y < y0 || z < z0 || x > x1 || y > y1 || z > z1) {
                return false;
            }
            if (torre) {
                return true;
            }
            for (float[] f : linhas) {
                for (int i = 0; i < f.length; i += 4) {
                    float dx = f[i] - x, dy = f[i + 1] - y, dz = f[i + 2] - z, r = f[i + 3] + 1.7f;
                    if (dx * dx + dy * dy + dz * dz < r * r) {
                        return true;
                    }
                }
            }
            return false;
        }

        // A block of it broke: the hole there grows, or a new one opens.
        void fura(BlockPos b) {
            float x = (float) (b.getX() + .5 - zero.x), y = (float) (b.getY() + .5 - zero.y), z = (float) (b.getZ() + .5 - zero.z), menor = 1.0e9f;
            int qual = -1;
            for (int i = 0; i < quantos; i++) {
                int o = i * 4;
                float d = (float) Math.sqrt((furos[o] - x) * (furos[o] - x) + (furos[o + 1] - y) * (furos[o + 1] - y) + (furos[o + 2] - z) * (furos[o + 2] - z)) - furos[o + 3];
                if (d < menor) {
                    menor = d;
                    qual = i;
                }
            }
            if (menor <= -.6f) {
                return;
            }
            if (quantos < FUROS && (menor > 1.6f || furos[qual * 4 + 3] > 6)) {
                SaitamaPecas.poe(furos, quantos++ * 4, x, y, z, 1);
                return;
            }
            int o = qual * 4;
            float r = furos[o + 3], d = menor + r, novo = Math.min((d + r + .7f) / 2, 14), k = d < 1.0e-3f ? 0 : Math.max(novo - r, 0) / d;
            furos[o] += (x - furos[o]) * k;
            furos[o + 1] += (y - furos[o + 1]) * k;
            furos[o + 2] += (z - furos[o + 2]) * k;
            furos[o + 3] = Math.max(novo, r);
        }
    }

    // ---------- what the server plants ----------

    // One piece of wood that stays (HsNet.TREE, STAKE, TOWER, STUMP); its blocks come right after.
    public static void planta(int kind, int atraso, Vec3 pos, Vec3 dir, float a, float b, float c) {
        Minecraft mc = Minecraft.getInstance();
        if (!UltCena.freeza() || mc.level == null) {
            return;
        }
        confere(mc);
        double agora = UltCena.agora();
        if (kind == HsNet.TOWER && a == 1) {
            // the tower comes down: it dries and falls apart instead of being torn
            for (Grupo g : GRUPOS) {
                if (g.torre && g.zero.distanceToSqr(pos) < 4) {
                    g.morre = agora;
                    g.dura = 1.7f;
                }
            }
            return;
        }
        float t = atraso * .05f;
        if (kind == HsNet.STAKE) {
            if (aberto == null || agora - abertoEm > .04 || aberto.zero.distanceToSqr(pos) > 900) {
                fecha();
                aberto = new Grupo(pos, false);
                abertoEm = agora;
                GRUPOS.add(aberto);
            }
            int keep = (int) c / 1000;
            aberto.morre = Math.min(aberto.morre, agora + (keep + atraso) * .05);
            estaca(aberto, pos.subtract(aberto.zero).toVector3f(), dir, a, b, c - keep * 1000, t);
            return;
        }
        Grupo g = new Grupo(pos, kind == HsNet.TOWER);
        g.morre = kind == HsNet.TOWER ? 1.0e9 : agora + c * .05 + t;
        switch (kind) {
            case HsNet.TREE -> {
                arvore(g, (int) a, b, t);
                UltCena.arvore(pos, t, b);
            }
            case HsNet.TOWER -> torre(g);
            default -> toco(g);
        }
        g.malha = new Galhos(null, g.l, 1 + (float) (Math.abs(pos.x * 3.1 + pos.z * 1.7) % 40));
        GRUPOS.add(g);
    }

    private static void fecha() {
        if (aberto != null) {
            aberto.malha = new Galhos(null, aberto.l, 3 + (float) (Math.abs(aberto.zero.x + aberto.zero.z * 2.3) % 40));
            aberto = null;
        }
    }

    private static int n(int cheio) {
        return FxConfig.effectQuality() < 2 ? Math.max(6, cheio * 2 / 3) : cheio;
    }

    // The server's own tree (HsEpic.colossal), number by number, in the page's look.
    private static void arvore(Grupo g, int seed, double hmax, float t) {
        HsEpic.RandomSourceHolder R = new HsEpic.RandomSourceHolder();
        R.seed(seed);
        int ht = (int) Math.round(hmax * (.75 + R.next() * .45));
        float r0 = (float) (1.6 + R.next() * 1.2), vy = (float) (55 + R.next() * 20), l0 = (float) ((R.next() - .5) * .35), l1 = (float) ((R.next() - .5) * .35), ph = (float) (R.next() * 6.28), tw = (float) (.08 + R.next() * .06);
        Sorte r = new Sorte(seed);
        Vector3f[] p = new Vector3f[9];
        for (int i = 0; i <= 8; i++) {
            p[i] = eixo(l0, l1, ph, tw, -3 + (ht + 3) * i / 8f);
        }
        g.mais(new Galho(t, vy, u -> {
            float y = (ht + 3) * u - 3;
            return r0 * 1.12f * (1 + 1.4f * UltAto.exp(-Math.max(y, 0) / 3)) * (1 - .55f * u) * (u > .985f ? .3f : 1);
        }, p).n(n(22)).passo(1.1f).gomos(7).torce(.055f + .05f * r.f()).nos(.13f).ponta(7));
        int nr = 4 + (int) (R.next() * 3);
        for (int k = 0; k < nr; k++) {
            float a = (float) (k / (double) nr * 6.283 + R.next() * .6), L = (float) (7 + R.next() * 7), b = r0 * 1.1f, sg = (r.f() - .5f) * .5f;
            Vector3f[] q = new Vector3f[6];
            for (int i = 0; i <= 5; i++) {
                float u = i / 5f, d = b + (L + r0 * .4f) * u, an = a + sg * u * u, x = Mth.cos(an) * d, z = Mth.sin(an) * d;
                q[i] = new Vector3f(x, chao(g.zero, x, z) + (i > 0 ? 0 : 2.2f) + (i == 5 ? -2.2f : .55f + 1.5f * Mth.sin(u * 3.1f) * (.4f + .6f * r.f())), z);
            }
            float g0 = r0 * (.55f + .3f * r.f());
            g.mais(new Galho(t + .05f + .05f * r.f(), 34 + 14 * r.f(), u -> g0 * (1 - .72f * u), q).n(n(12)).passo(.7f).gomos(4).torce(.14f).ponta(3.5f));
        }
        int nb = 3 + (int) (R.next() * 3);
        for (int k = 0; k < nb; k++) {
            int y0 = (int) Math.round(ht * (.5 + .4 * R.next()));
            Vector3f o = eixo(l0, l1, ph, tw, y0);
            float a = (float) (R.next() * 6.283), L = (float) (7 + R.next() * 8), up = (float) (.45 + R.next() * .5);
            // the crown takes its own number before the next branch
            R.next();
            Vector3f[] q = new Vector3f[5];
            q[0] = o;
            for (int i = 1; i <= 4; i++) {
                float u = i / 4f;
                q[i] = new Vector3f(o.x + Mth.cos(a) * L * u, o.y + up * L * u * (.65f + .35f * u) + (i == 2 ? -.3f : 0), o.z + Mth.sin(a) * L * u);
            }
            g.mais(new Galho(t + y0 / vy, 40, u -> r0 * .46f * (1 - .66f * u), q).n(n(9)).passo(.9f).gomos(4).torce(.1f).ponta(3));
        }
    }

    private static Vector3f eixo(float l0, float l1, float ph, float tw, float y) {
        return new Vector3f(l0 * y + Mth.sin(y * tw + ph) * 2.2f + .5f, y, l1 * y + Mth.cos(y * tw * .8f + ph) * 2.2f + .5f);
    }

    // One colossal stake (HsNew.stake): it leans, bends a little, ends in a point, with roots wound round its foot.
    private static void estaca(Grupo gr, Vector3f base, Vec3 dir, float len, float raio, float v, float t) {
        Sorte r = new Sorte((int) (Math.abs(base.x * 71 + base.z * 131 + len * 1000) + gr.l.size() * 7));
        double h = Math.hypot(dir.x, dir.z);
        float n = h < 1.0e-6 ? 1 : (float) h, s = (float) Math.sin(dir.y), g0 = raio * .92f;
        boolean grossa = raio > 2;
        Vector3f d = new Vector3f((float) dir.x / n * s, (float) Math.cos(dir.y), (float) dir.z / n * s), lat = new Vector3f((float) -dir.z / n, 0, (float) dir.x / n), pe = new Vector3f(base).fma(-4, d);
        float cv = (r.f() - .5f) * len * .09f, bal = (r.f() - .35f) * len * .07f, ov = r.f() * .5f, k0 = 4 / (len + 4);
        Vector3f[] p = new Vector3f[5];
        float[] us = {0, .3f, .62f, .86f, 1};
        for (int i = 0; i < 5; i++) {
            p[i] = new Vector3f(pe).fma(us[i] * (len + 4), d).fma(cv * Mth.sin(us[i] * 3.1f), lat).add(0, -bal * Mth.sin(us[i] * 2.6f), 0);
        }
        gr.mais(new Galho(t, v, u -> {
            float q = Math.max(0, (u - k0) / (1 - k0));
            return g0 * (1 + .45f * UltAto.exp(-q * 9)) * (float) Math.pow(Math.max(1 - Math.pow(q, 1.35 + ov), 0), .82) + (u > .995f ? 0 : .03f);
        }, p).n(n(grossa ? 18 : 12)).passo(.75f).gomos(4 + (int) (3 * r.f())).torce(.05f + .09f * r.f()).nos(.13f).tipo(r.f() < .5f ? 1 : 0).ponta(g0 * 2.8f));
        gr.reta(base, d, len, raio);
        int nv = grossa ? 4 : r.f() < .6f ? 2 : 1;
        Vector3f Y = new Vector3f(d).cross(lat);
        for (int k = 0; k < nv; k++) {
            float a0 = r.f() * 6.28f, alt = .30f + .32f * r.f(), vo = (r.f() < .5f ? -1 : 1) * (2.4f + 2 * r.f()), g1 = g0 * (.20f + .12f * r.f());
            Vector3f[] q = new Vector3f[9];
            for (int i = 0; i <= 8; i++) {
                float u = i / 8f, al = u * alt, rr = g0 * (1.35f - al) + (i == 8 ? .9f + r.f() : 0) + (i == 0 ? 1.6f : 0), a = a0 + vo * u;
                q[i] = new Vector3f(pe).fma(3 + al * len, d).fma(cv * Mth.sin(al * 3.1f) + Mth.cos(a) * rr, lat).fma(Mth.sin(a) * rr, Y).add(0, i == 0 ? -1.5f : 0, 0);
            }
            gr.mais(new Galho(t + .06f + .06f * r.f(), v * .55f, u -> g1 * (1 - .8f * u), q).n(n(7)).passo(.6f).gomos(3).torce(.2f).tipo(r.f() < .4f ? 2 : 0).ponta(1.6f));
        }
    }

    // The stump that stays where he stood (Substituição de Madeira).
    private static void toco(Grupo g) {
        Sorte r = new Sorte(158);
        g.mais(new Galho(-.02f, 60, u -> .92f * (1.18f - .30f * u) * (u > .985f ? .82f : 1), new Vector3f(0, -.5f, 0), new Vector3f(.04f, .8f, 0), new Vector3f(.10f, 1.95f, .02f)).n(18).passo(.16f).gomos(7).torce(.35f).nos(.12f).ponta(.6f));
        for (int i = 0; i < 9; i++) {
            float a = r.f() * 6.28f, q = .15f + .6f * r.f(), h = .35f + .75f * r.f(), x = Mth.cos(a) * q, z = Mth.sin(a) * q;
            g.mais(new Galho(0, 40, u -> .15f * (1 - u) + .006f, new Vector3f(x, 1.7f, z), new Vector3f(x * 1.1f, 1.9f + h * .5f, z * 1.1f), new Vector3f(x * 1.3f, 1.95f + h, z * 1.3f)).n(5).passo(.15f).gomos(2).tipo(1).ponta(.3f));
        }
        for (int i = 0; i < 9; i++) {
            float a = i * .698f + r.f() * .4f, L = 1.3f + 1.8f * r.f(), w = .20f + .10f * r.f();
            Vector3f[] p = new Vector3f[5];
            for (int j = 0; j <= 4; j++) {
                float u = j / 4f, d = .7f + L * u, x = Mth.cos(a + u * .6f) * d, z = Mth.sin(a + u * .6f) * d;
                p[j] = new Vector3f(x, chao(g.zero, x, z) + (j == 4 ? -.5f : .55f * (1 - u) * (1 - u) + .10f + .12f * r.f()), z);
            }
            g.mais(new Galho(0, 16, u -> w * (1.25f - u), p).n(8).passo(.2f).gomos(3).torce(.4f).tipo(r.f() < .4f ? 2 : 0).ponta(.7f));
        }
    }

    // The tower of the Prisão Gigante: four trunks that lean in and wind round each other, walls woven like a basket.
    private static void torre(Grupo g) {
        Sorte r = new Sorte(733);
        float H = 8, HT = 24, AP = 33, V = 55, pi = (float) Math.PI;
        int[][] cantos = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}, lados = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int k = 0; k < 4; k++) {
            float sx = cantos[k][0] * H, sz = cantos[k][1] * H, f = r.f() * 6, w = .4f + .2f * r.f(), a0 = (float) Math.atan2(sz, sx);
            List<Vector3f> p = new ArrayList<>();
            p.add(new Vector3f(sx, -4, sz));
            for (int i = 0; i <= 5; i++) {
                float y = HT * i / 5;
                p.add(new Vector3f(sx + Mth.sin(y * .22f + f) * w, y, sz + Mth.cos(y * .19f + f) * w));
            }
            for (float[] q : new float[][] {{.35f, 7.6f}, {.7f, 3.6f}, {1, 1.5f}, {1.25f, .9f}}) {
                float a = a0 + q[0] * q[0] * 1.7f, rr = q[1] * (q[0] < .5f ? 1.25f : 1);
                p.add(new Vector3f(Mth.cos(a) * rr, HT + (AP - HT) * q[0], Mth.sin(a) * rr));
            }
            g.mais(new Galho(.02f * k, V * 1.25f, u -> 2.3f * (1 + .75f * UltAto.exp(-Math.max(u * 47 - 4, 0) / 2.6f)) * (1 - .66f * (float) Math.pow(u, 1.6)) * (u > .985f ? .3f : 1), p.toArray(new Vector3f[0])).n(n(20)).passo(.9f).gomos(6).torce(.09f).nos(.14f).ponta(7));
            for (int i = 0; i < 5; i++) {
                float a = r.f() * 6.28f, L = 4 + 5 * r.f(), w1 = .6f + .5f * r.f();
                Vector3f[] q = new Vector3f[5];
                q[0] = new Vector3f(sx, 1.6f, sz);
                for (int j = 1; j <= 4; j++) {
                    float u = j / 4f, d = 2 + L * u, x = sx + Mth.cos(a + u * .6f) * d, z = sz + Mth.sin(a + u * .6f) * d;
                    q[j] = new Vector3f(x, chao(g.zero, x, z) + (j == 4 ? -2 : .5f + Mth.sin(u * 3) * r.f()), z);
                }
                if (Math.abs(q[2].x) < H - 1 && Math.abs(q[2].z) < H - 1) {
                    continue;
                }
                g.mais(new Galho(.06f, 30, u -> w1 * (1 - .7f * u), q).n(n(9)).passo(.6f).gomos(4).torce(.15f).ponta(2.5f));
            }
        }
        for (int[] l : lados) {
            float nx = l[0], nz = l[1], tx = -nz, tz = nx;
            for (int i = 0; i < 6; i++) {
                float a = -5 + 2 * i + (r.f() - .5f) * .5f, f = (i & 1) == 1 ? 1 : -1, w = (r.f() - .5f) * 1.1f, a2 = (a + w) * .45f, w1 = .40f + .16f * r.f();
                List<Vector3f> p = new ArrayList<>();
                p.add(muro(H, nx, nz, tx, tz, a, -2.5f, 0));
                for (float y = 0; y <= HT; y += 2.4f) {
                    p.add(muro(H, nx, nz, tx, tz, a + Mth.sin(y * .3f + i * 2) * .28f + w * y / HT, y, f * .42f * Mth.cos(y / 2.4f * pi)));
                }
                p.add(muro(H, nx, nz, tx, tz, a2 * 1.5f, HT + 3.4f, -2.6f));
                p.add(muro(H, nx, nz, tx, tz, a2 * .7f, HT + 6.6f, -5.4f));
                p.add(muro(H, nx, nz, tx, tz, a2 * .3f, AP - 1, -7.1f));
                g.mais(new Galho(.03f + .05f * r.f(), V * (1 + .2f * r.f()), u -> w1 * (1.25f - .55f * u), p.toArray(new Vector3f[0])).n(n(8)).passo(.7f).gomos(3).torce(.22f).tipo(r.f() < .3f ? 2 : 0).ponta(2.5f));
            }
            for (int j = 0; j < 10; j++) {
                float y = 1.2f + j * 2.4f + (r.f() - .5f) * .5f, f = (j & 1) == 1 ? 1 : -1, ca = (r.f() - .5f) * 1.4f, inv = r.f() < .5f ? -1 : 1, w1 = .34f + .16f * r.f();
                Vector3f[] p = new Vector3f[9];
                for (int i = 0; i <= 8; i++) {
                    float a = -8.4f + 2.1f * i;
                    p[i] = muro(H, nx, nz, tx, tz, a * inv, y + ca * a / 16 + Mth.sin(a * .5f + j) * .22f, f * .42f * Mth.cos((a + 5) / 2 * pi));
                }
                g.mais(new Galho(.06f + y / V, 46, u -> w1, p).n(n(8)).passo(.7f).gomos(3).torce(.22f).tipo(r.f() < .35f ? 2 : 0).ponta(2));
            }
        }
        for (int k = 0; k < 3; k++) {
            float y = HT + 2.4f + k * 2.5f, rr = new float[] {7.4f, 5.1f, 2.9f}[k] * 1.08f;
            Vector3f[] p = new Vector3f[13];
            for (int i = 0; i <= 12; i++) {
                float a = i / 12f * 6.6f + k * 1.3f;
                p[i] = new Vector3f(Mth.cos(a) * rr, y + Mth.sin(a * 2) * .5f, Mth.sin(a) * rr);
            }
            g.mais(new Galho(.1f + y / V, 80, u -> .55f * (1 - .5f * u), p).n(n(8)).passo(.7f).gomos(3).torce(.2f).ponta(2.5f));
        }
    }

    private static Vector3f muro(float H, float nx, float nz, float tx, float tz, float a, float y, float o) {
        return new Vector3f(nx * (H + o) + tx * a, y, nz * (H + o) + tz * a);
    }

    // The ground there, from that place's own height (the wood of these moves doesn't count).
    private static float chao(Vec3 zero, float x, float z) {
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int X = Mth.floor(zero.x + x), Z = Mth.floor(zero.z + z), de = Mth.floor(zero.y);
        for (int y = de + 6; y > de - 9; y--) {
            BlockState s = level.getBlockState(p.set(X, y, Z));
            if (!madeira(s) && s.isSolidRender(level, p)) {
                return (float) (y + 1 - zero.y);
            }
        }
        return 0;
    }

    // ---------- the blocks ----------

    private static boolean madeira(BlockState s) {
        Block b = s.getBlock();
        return b == Blocks.SPRUCE_WOOD || b == Blocks.JUNGLE_WOOD || b == Blocks.DARK_OAK_WOOD || b == Blocks.STRIPPED_OAK_WOOD;
    }

    // A block changed (LevelRendererMixin), before its section is built again.
    static void bloco(BlockPos p, BlockState era, BlockState vira) {
        if (GRUPOS.isEmpty()) {
            return;
        }
        boolean entra = madeira(vira);
        if (entra && !madeira(era)) {
            double agora = UltCena.agora();
            for (Grupo g : GRUPOS) {
                if (agora < g.morre && g.tem(p)) {
                    marca(p, true);
                    return;
                }
            }
        } else if (!entra && madeira(era) && sumido(p.getX(), p.getY(), p.getZ())) {
            marca(p, false);
            double agora = UltCena.agora();
            for (Grupo g : GRUPOS) {
                if (g.tem(p)) {
                    if (agora > g.morre - 3) {
                        g.morre = Math.min(g.morre, agora);
                    } else if (!g.torre || agora > g.nasceu + 1.5) { // the four pits under the prison's corners open as it rises: they take no bite of the roots
                        g.fura(p);
                    }
                }
            }
        }
    }

    private static int bit(int x, int y, int z) {
        return (y & 15) << 8 | (z & 15) << 4 | x & 15;
    }

    private static void marca(BlockPos p, boolean some) {
        long[] s = SUMIDOS.computeIfAbsent(SectionPos.asLong(p), k -> new long[64]);
        int b = bit(p.getX(), p.getY(), p.getZ());
        if (some) {
            s[b >> 6] |= 1L << (b & 63);
            algum = true;
        } else {
            s[b >> 6] &= ~(1L << (b & 63));
        }
    }

    // Is this block one the living wood stands in for? Asked for every block of every section being built.
    public static boolean sumido(int x, int y, int z) {
        if (!algum) {
            return false;
        }
        long[] s = SUMIDOS.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4));
        if (s == null) {
            return false;
        }
        int b = bit(x, y, z);
        return (s[b >> 6] & 1L << (b & 63)) != 0;
    }

    // The blocks come back into sight (the new look was turned off, or this world is gone).
    private static void mostra(boolean refaz) {
        if (refaz) {
            for (long s : SUMIDOS.keySet()) {
                Minecraft.getInstance().levelRenderer.setSectionDirty(SectionPos.x(s), SectionPos.y(s), SectionPos.z(s));
            }
        }
        SUMIDOS.clear();
        algum = false;
    }

    private static void confere(Minecraft mc) {
        if (mundo != mc.level) {
            limpa(false);
            mundo = mc.level;
        }
    }

    private static void limpa(boolean refaz) {
        for (Grupo g : GRUPOS) {
            if (g.malha != null) {
                g.malha.livra();
            }
        }
        GRUPOS.clear();
        aberto = null;
        mostra(refaz);
    }

    // ---------- the frame ----------

    public static boolean active() {
        return !GRUPOS.isEmpty();
    }

    private static final Vals COMUM = new Vals();

    // Into the finished world, before any scene repaints it (FxWorld).
    public static void desenha(RenderLevelStageEvent event) {
        if (GRUPOS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        confere(mc);
        if (!UltCena.on() || mc.level == null) {
            limpa(true);
            return;
        }
        double agora = UltCena.agora();
        if (aberto != null && agora - abertoEm > .04) {
            fecha();
        }
        Vec3 cam = event.getCamera().getPosition();
        float dia = Mth.clamp((mc.level.getSkyDarken(1) - .2f) / .8f, 0, 1), r = mc.gameRenderer.getRenderDistance();
        float[] nevoa = RenderSystem.getShaderFogColor();
        boolean comecou = false;
        for (Iterator<Grupo> it = GRUPOS.iterator(); it.hasNext();) {
            Grupo g = it.next();
            float some = (float) ((agora - g.morre) / g.dura);
            if (some >= 1 || agora < g.nasceu - 1) {
                if (g.malha != null) {
                    g.malha.livra();
                }
                it.remove();
                continue;
            }
            if (g.malha == null || g.zero.distanceTo(cam) > LONGE + 60 || !event.getFrustum().isVisible(new net.minecraft.world.phys.AABB(g.zero.x + g.x0, g.zero.y + g.y0, g.zero.z + g.z0, g.zero.x + g.x1, g.zero.y + g.y1, g.zero.z + g.z1))) {
                continue;
            }
            Mesh m = g.malha.pronta((float) (agora - g.nasceu), Math.max(some, 0), 0);
            if (m == null) {
                continue;
            }
            if (!comecou) {
                comecou = true;
                UltGl.begin();
                COMUM.mat("projectionMatrix", event.getProjectionMatrix()).set("uT", (float) (agora % 3600)).set("uDia", 1).set("uCru", 1).set("uFog", r - Mth.clamp(r / 10, 4, 64), r).set("uFogD", nevoa[0], nevoa[1], nevoa[2]);
            }
            float b = HsWood.bright(g.zero.add(0, 3, 0));
            COMUM.mat("viewMatrix", new Matrix4f(event.getModelViewMatrix()).translate((float) (g.zero.x - cam.x), (float) (g.zero.y - cam.y), (float) (g.zero.z - cam.z)))
                    .set("uCam", (float) (cam.x - g.zero.x), (float) (cam.y - g.zero.y), (float) (cam.z - g.zero.z)).set("uBri", b * UltAto.mx(.86f, 1, dia), b * UltAto.mx(.92f, 1, dia), b);
            g.malha.u.set("uFuro", g.furos).set("uFuros", g.quantos);
            UltGl.mesh("hs_galho", m, 0, UltGl.SOLIDA, COMUM, g.malha.u);
        }
        if (comecou) {
            UltGl.end();
        }
        if (GRUPOS.isEmpty()) {
            mostra(true);
        }
    }
}
