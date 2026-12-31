// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

// What Shikamaru's moves are made of (forja/shikamaru-remake/site/golpes/sombra.js, approved 2026-12-31). His shadow is a real one:
// neutral black, no colour, no light of its own; only the papers and the flare burn.
final class ShikaPecas {
    static final int FOGO = 3, CINZA = 4;
    private static final ResourceLocation SELO = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/shika_selo.png");
    private static final float PI = Mth.PI;

    private ShikaPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        return GokuPecas.ha(n);
    }

    static float sin(double x) {
        return (float) Math.sin(x);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    // the run of his shadow: three lunges (Shikamaru.lunges)
    static float botes(float x) {
        x = UltAto.cl(x, 0, 1);
        float i = Math.min(2, (float) Math.floor(x * 3)), f = 1 - (x * 3 - i);
        return (i + 1 - f * f * f) / 3;
    }

    private static float imagem() {
        AbstractTexture t = Minecraft.getInstance().getTextureManager().getTexture(SELO);
        t.setFilter(true, false);
        return t.getId();
    }

    // ---------- the ground under a shadow ----------

    private static final Long2FloatOpenHashMap PISO = new Long2FloatOpenHashMap();
    private static ClientLevel pisoDe;
    private static long pisoEm;

    // The top of what one stands on near the height y (all in the world): under a roof too, on slabs and paths too. A shadow climbs
    // one block at a time and goes down as far as it takes.
    static double piso(double x, double y, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return y;
        }
        long now = level.getGameTime() / 5;
        if (level != pisoDe || now != pisoEm || PISO.size() > 60000) {
            PISO.clear();
            pisoDe = level;
            pisoEm = now;
        }
        int bx = Mth.floor(x), bz = Mth.floor(z), alto = Mth.floor(y + .2);
        long k = BlockPos.asLong(bx, alto, bz);
        float h = PISO.getOrDefault(k, Float.NaN);
        if (Float.isNaN(h)) {
            h = acha(level, bx, alto, bz);
            PISO.put(k, h);
        }
        return h < -9000 ? y : h;
    }

    private static float acha(ClientLevel level, int x, int alto, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = alto; y > alto - 12; y--) {
            BlockState s = level.getBlockState(p.set(x, y, z));
            if (!s.getFluidState().isEmpty()) {
                return y + s.getFluidState().getHeight(level, p);
            }
            VoxelShape f = s.getCollisionShape(level, p);
            if (!f.isEmpty()) {
                return y + (float) f.max(Direction.Axis.Y);
            }
        }
        return -9999;
    }

    // ---------- the shadow on the ground ----------

    // One strip that runs from one point to another; the whole shape is the shader's, the heights are the world's.
    static final class Faixa {
        private static final int A = 90, B = 6;
        private final Mesh m;
        private final float[] p = new float[(A + 1) * (B + 1) * 3];
        private final Vals u = new Vals();
        private final float sem, solto;
        float torto = 1;

        // i: which of the strips of a move, so that two never fight for the same height
        Faixa(float sem, int i) {
            this.sem = sem;
            solto = i * .003f;
            m = grade(A, B, p);
        }

        // largo: its half width; frente: how far it has run; corre: how far its teeth have; pega: 0 to 1 the claws round whoever it
        // caught, raio their size; pe: the blot at his feet
        void desenha(UltAto a, Vector3f de, Vector3f ate, float largo, float frente, float al, float corre, float pega, float pe, float raio, float br) {
            if (al < .01f) {
                return;
            }
            float ex = ate.x - de.x, ez = ate.z - de.z, l = Math.max((float) Math.hypot(ex, ez), .02f), dx = ex / l, dz = ez / l, meia = largo * 3 + 1.7f;
            double y = a.ancora.y + de.y;
            for (int i = 0, o = 2; i <= A; i++) {
                float s = UltAto.mx(-2, l + 2.6f, i / (float) A);
                double cx = a.ancora.x + de.x + dx * s, cz = a.ancora.z + de.z + dz * s;
                y = s < 0 ? a.ancora.y + de.y : piso(cx, y, cz);
                for (int j = 0; j <= B; j++, o += 3) {
                    float n = (j / (float) B * 2 - 1) * meia;
                    double h = piso(cx + dz * n, y, cz - dx * n);
                    // a ledge at its side: it does not hang down the wall
                    p[o] = (float) ((Math.abs(h - y) > 2.2 ? y : h) - a.ancora.y);
                }
            }
            m.change(0, p.length);
            a.desenha("shk_faixa", m, 0, UltGl.ALFA, u.set("uFA", de.x, de.z, ate.x, ate.z).set("uFB", largo, sem, de.y, solto).set("uFC", frente, al, corre, pega).set("uFD", pe, torto, raio, br));
        }

        void livra() {
            m.free();
        }
    }

    // (0 to 1, -1 to 1, a height)
    private static Mesh grade(int a, int b, float[] p) {
        int[] ix = new int[a * b * 6];
        for (int i = 0, o = 0, q = 0; i <= a; i++) {
            for (int j = 0; j <= b; j++) {
                p[o++] = i / (float) a;
                p[o++] = j / (float) b * 2 - 1;
                p[o++] = 0;
                if (i < a && j < b) {
                    int k = i * (b + 1) + j;
                    for (int x : new int[] {k, k + b + 1, k + 1, k + 1, k + b + 1, k + b + 2}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // His own shadow, stretched away from the flare with the shape of his body.
    static final class Homem {
        private static final int A = 36, B = 6;
        private final Mesh m;
        private final float[] p = new float[(A + 1) * (B + 1) * 3];
        private final Vals u = new Vals();

        Homem() {
            m = grade(A, B, p);
            // the page's order: across (-.5 to .5) and then along
            for (int i = 0; i < p.length; i += 3) {
                float along = p[i];
                p[i] = p[i + 1] * .5f;
                p[i + 1] = along;
            }
        }

        void desenha(UltAto a, Vector3f pe, float dx, float dz, float comp, float al) {
            if (al < .01f || comp < .05f) {
                return;
            }
            double y = a.ancora.y + pe.y;
            for (int i = 0, o = 0; i <= A; i++) {
                float vy = i / (float) A * 1.12f - .03f, s = .1f + vy * comp;
                double cx = a.ancora.x + pe.x + dx * s, cz = a.ancora.z + pe.z + dz * s;
                y = piso(cx, y, cz);
                for (int j = 0; j <= B; j++, o += 3) {
                    float n = p[o] * 2.2f * (.85f + .8f * Math.max(vy, 0));
                    double h = piso(cx + dz * n, y, cz - dx * n);
                    p[o + 2] = (float) ((Math.abs(h - y) > 2.2 ? y : h) - a.ancora.y);
                }
            }
            m.change(0, p.length);
            a.desenha("shk_homem", m, 0, UltGl.ALFA, u.set("uHo", pe.x, pe.z, comp, al).set("uRu", dx, dz));
        }

        void livra() {
            m.free();
        }
    }

    // The sea of the Xeque-mate, laid on the ground as it is.
    static final class Mar {
        private static final int L = 76;
        private static final float MEIO = 19;
        private final Mesh m;
        private final float[] p = new float[(L + 1) * (L + 1) * 3];
        private final float[] alto = new float[(L + 1) * (L + 1)];
        private final Vals u = new Vals();
        private float lido = -9;

        Mar() {
            m = grade(L, L, p);
            for (int i = 0; i < p.length; i += 3) {
                p[i] = (p[i] * 2 - 1) * MEIO;
                p[i + 1] *= MEIO;
            }
        }

        // casas: five houses lit (which, across and along, how much, 1 = orange); tab: how it stirs, how the board shows, its turn
        void desenha(UltAto a, float t, Vector3f c, float raio, float mexe, float tab, float gira, float[] casas) {
            if (raio < .02f) {
                return;
            }
            // the blasts dig it: read again now and then
            if (t - lido > .2f) {
                lido = t;
                for (int i = 0; i < p.length; i += 3) {
                    double x = a.ancora.x + c.x + p[i], z = a.ancora.z + c.z + p[i + 1], y = a.ancora.y + c.y;
                    float h = (float) (piso(x, y + 2, z) - a.ancora.y);
                    alto[i / 3] = h - c.y > 2.9f ? c.y : h;
                }
                // the highest of its neighbours: the ground is not left bare along the rim of a hole or of a step
                for (int i = 0; i <= L; i++) {
                    for (int j = 0; j <= L; j++) {
                        int k = i * (L + 1) + j;
                        float h = alto[k];
                        h = i > 0 ? Math.max(h, alto[k - L - 1]) : h;
                        h = i < L ? Math.max(h, alto[k + L + 1]) : h;
                        h = j > 0 ? Math.max(h, alto[k - 1]) : h;
                        p[k * 3 + 2] = j < L ? Math.max(h, alto[k + 1]) : h;
                    }
                }
                m.change(0, p.length);
            }
            a.desenha("shk_mar", m, 0, UltGl.ALFA, u.set("uMar", c.x, c.z, c.y, raio).set("uTab", mexe, tab, gira, 1).set("uCasa", casas));
        }

        void livra() {
            m.free();
        }
    }

    // ---------- the shadow as a solid ----------

    // One strip of it, u from 0 (its root) to 1 (its tip).
    abstract static class Tira {
        // how much of it has grown, its length in blocks, the size of its teeth
        float g = 1, comp = 3, cel = .3f, sem, ponta = .2f, dente = .9f;

        abstract void ponto(float u, Vector3f o);

        // away from the body
        abstract void fora(float u, Vector3f o);

        abstract float largo(float u);

        abstract float grosso(float u);
    }

    static final class Garras {
        private static final int K = 8;
        private final int n, s;
        private final float casca;
        private final Mesh m;
        private final float[] p, q, i4;
        private final Vals dentro = new Vals(), fora = new Vals();

        Garras(int n, int s, float casca) {
            this.n = n;
            this.s = s;
            this.casca = casca;
            int v = n * (s + 1) * K, w = 0;
            p = new float[v * 3];
            q = new float[v * 3];
            i4 = new float[v * 4];
            int[] ix = new int[n * s * K * 6];
            for (int c = 0; c < n; c++) {
                for (int i = 0; i < s; i++) {
                    for (int j = 0; j < K; j++) {
                        int b = c * (s + 1) * K, a = b + i * K + j, e = b + i * K + (j + 1) % K;
                        for (int x : new int[] {a, a + K, e, e, a + K, e + K}) {
                            ix[w++] = x;
                        }
                    }
                }
            }
            m = new Mesh(ix).data(0, 3, p).data(1, 3, q).data(4, 4, i4);
        }

        void desenha(UltAto o, List<Tira> l, float br) {
            int c = 0;
            Vector3f a = new Vector3f(), b = new Vector3f(), t = new Vector3f(), f = new Vector3f(), x = new Vector3f();
            for (Tira r : l) {
                if (r.g <= .004f || c == n) {
                    continue;
                }
                int base = c * (s + 1) * K;
                for (int i = 0; i <= s; i++) {
                    float u = r.g * i / s, falta = Math.max(r.g - u, 0), po = Math.min(1, (float) Math.pow(falta / r.ponta, .8)), se = u * r.comp / r.cel + r.sem, w = r.largo(u) * po, h = r.grosso(u) * po;
                    r.ponto(u, a);
                    r.ponto(Math.min(u + .004f, 1.02f), b);
                    b.sub(a, t).normalize();
                    r.fora(u, f);
                    t.cross(f, x).normalize();
                    x.cross(t, f).normalize();
                    for (int j = 0; j < K; j++) {
                        double an = j / (double) K * 2 * Math.PI;
                        float cx = cos(an), cy = sin(an), sj = se + (cx < 0 ? .5f : 0), fj = sj - (float) Math.floor(sj),
                                d = Math.abs(cx) > .9f ? 1 + r.dente * (float) Math.pow(fj, 1.8) * (.3f + .7f * ha(Math.floor(sj) * 3.1 + c)) : 1, xx = cx * w * d, yy = cy * h * (Math.abs(cx) < .1f ? 1.15f : 1),
                                nx = cx * h, ny = cy * w, nl = (float) Math.hypot(nx, ny);
                        nl = nl < 1.0e-9f ? 1 : nl;
                        int k = base + i * K + j;
                        p[k * 3] = a.x + x.x * xx + f.x * yy;
                        p[k * 3 + 1] = a.y + x.y * xx + f.y * yy;
                        p[k * 3 + 2] = a.z + x.z * xx + f.z * yy;
                        q[k * 3] = (x.x * nx + f.x * ny) / nl;
                        q[k * 3 + 1] = (x.y * nx + f.y * ny) / nl;
                        q[k * 3 + 2] = (x.z * nx + f.z * ny) / nl;
                        i4[k * 4] = u * r.comp * .5f;
                        i4[k * 4 + 1] = cx;
                        i4[k * 4 + 2] = w;
                        i4[k * 4 + 3] = c * 1.7f + r.sem;
                    }
                }
                c++;
            }
            if (c == 0) {
                return;
            }
            int v = c * (s + 1) * K;
            m.change(0, v * 3);
            m.change(1, v * 3);
            m.change(4, v * 4);
            m.usa = c * s * K * 6;
            // a hair of grey behind it, so that it is told from the dark
            o.desenha("shk_garra", m, 0, UltGl.FUNDO, fora.set("uCasca", casca).set("uBrG", br));
            o.desenha("shk_garra", m, 0, UltGl.SOLIDA, dentro.set("uCasca", 0).set("uBrG", br));
        }

        void livra() {
            m.free();
        }
    }

    // Three fingers of shadow round the legs of whoever was caught. quanto: how much of them; corpo: how big the body is next to a player's
    static void pernas(List<Tira> l, Vector3f pe, float sem, float quanto, float t, float corpo) {
        if (quanto <= 0) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            int k = i;
            float a0 = k * 2.1f + ha(sem + k) * .8f, top = .62f + .42f * ha(sem + k * 3 + 1), vo = (.55f + .45f * ha(sem + k * 5)) * (k % 2 == 1 ? -1 : 1);
            Tira r = new Tira() {
                @Override
                void ponto(float u, Vector3f o) {
                    float a = a0 + u * vo * 2 * PI + .05f * sin(t * 5 + u * 9 + k), q = .56f - .20f * UltAto.su(u * 1.6f) + .02f * sin(u * 11 + k);
                    o.set(sin(a) * q, .01f + u * u * top * .4f + u * top * .6f, cos(a) * q * .86f).mul(corpo).add(pe);
                }

                @Override
                void fora(float u, Vector3f o) {
                    float a = a0 + u * vo * 2 * PI;
                    o.set(sin(a), .25f, cos(a));
                }

                @Override
                float largo(float u) {
                    return (.075f - .035f * u) * corpo;
                }

                @Override
                float grosso(float u) {
                    return .026f * corpo;
                }
            };
            float q = 1 - UltAto.cl(quanto * 1.25f - k * .12f, 0, 1);
            r.g = 1 - q * q * q;
            r.comp = 1.9f;
            r.cel = .26f;
            r.sem = sem + k * 2.3f;
            l.add(r);
        }
    }

    private static final float[][] BRACO = {{2.2f, -24, 15}, {2.9f, -23.6f, 8.5f}, {2.4f, -19, 4.6f}, {-1.9f, -14, 3.7f}, {-1.2f, -9.4f, 3.7f}, {0, -5.4f, 4.1f}, {0, -2, 4.5f}};
    private static final float[][] VOLTA = {{-5, -24, -7}, {-6.6f, -19.5f, -1}, {-5.2f, -14, -3.8f}, {1, -11, -4.4f}, {6, -8.4f, -1}, {4.4f, -5.6f, 3.6f}, {.4f, -3.6f, 4.4f}};
    // each finger: from which angle and height to which, and its width
    private static final float[][] DEDOS = {{-.75f, -3.4f, -2.5f, .6f, .125f}, {-.42f, -2.6f, -1.25f, 3.9f, .112f}, {-.02f, -2.4f, -.22f, 5, .115f}, {.40f, -2.6f, .86f, 4.3f, .108f}, {.78f, -3.2f, 2.35f, 1.3f, .13f}};

    private static void curva(float[][] q, float u, Vector3f o) {
        int n = q.length - 1;
        float x = UltAto.cl(u, 0, 1) * n;
        int i = Math.min(n - 1, (int) x);
        float f = x - i;
        float[] a = q[Math.max(0, i - 1)], b = q[i], c = q[i + 1], d = q[Math.min(n, i + 2)], r = new float[3];
        for (int k = 0; k < 3; k++) {
            r[k] = .5f * (2 * b[k] + (c[k] - a[k]) * f + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * f * f + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * f * f * f);
        }
        o.set(r[0], r[1], r[2]);
    }

    // a point of the chest (pixels of the model, from the neck) and a direction of it, in this place
    private static void noPeito(Matrix4f peito, Vector3f o) {
        peito.transformPosition(o.mul(.9375f / 16));
    }

    // The hand of the Kubishibari: two strips twist up the body and five claws close round the neck, one by one.
    // sobe 0 to 1; dedo: ticks since the first claw; aperta: 1 as it squeezes
    static void mao(List<Tira> l, Matrix4f peito, float sobe, float dedo, float aperta, float t) {
        for (int i = 0; i < 2; i++) {
            int k = i;
            float[][] q = k == 0 ? BRACO : VOLTA;
            float w0 = k == 0 ? .17f : .085f, w1 = k == 0 ? .25f : .07f;
            Tira r = new Tira() {
                @Override
                void ponto(float u, Vector3f o) {
                    curva(q, u, o);
                    noPeito(peito, o.add(.25f * sin(t * 4 + u * 8 + k * 2), 0, .3f * k));
                }

                @Override
                void fora(float u, Vector3f o) {
                    if (k == 0) {
                        o.set(.12f * sin(u * 7), .05f, 1);
                    } else {
                        curva(q, u, o);
                        o.set(o.x, 0, o.z + .01f).normalize();
                    }
                    peito.transformDirection(o);
                }

                @Override
                float largo(float u) {
                    return UltAto.mx(w0 * (1 - .35f * sin(u * PI)), w1, UltAto.su((u - .68f) / .3f)) * (.12f + .88f * UltAto.su(u / .16f));
                }

                @Override
                float grosso(float u) {
                    return .055f;
                }
            };
            r.g = 1.02f * UltAto.eo(UltAto.cl(sobe * 1.12f - k * .10f, 0, 1), 1.6f);
            r.comp = 2.3f;
            r.cel = .42f;
            r.sem = k * 1.9f + 3;
            r.ponta = .10f;
            r.dente = .62f;
            l.add(r);
        }
        for (int i = 0; i < 5; i++) {
            float[] f = DEDOS[i];
            float g = UltAto.su((dedo - i * 5 + 1) / 8), ab = 1 - UltAto.su((dedo - i * 5 - 3) / 6);
            if (dedo < -1 || g < .02f) {
                continue;
            }
            Tira r = new Tira() {
                @Override
                void ponto(float u, Vector3f o) {
                    float a = UltAto.mx(f[0], f[2], (float) Math.pow(u, 1.15)), e = sin(Math.min(1, u * 1.05f) * PI), quina = 1 / (float) Math.pow(Math.max(Math.abs(sin(a)), Math.abs(cos(a))), .75),
                            q = UltAto.mx(4.6f, 5, u) * UltAto.mx(1, quina, UltAto.su(u * 3)) + e * (1.1f + 3.4f * ab) - .5f * aperta * u + .25f * (1 - u);
                    noPeito(peito, o.set(sin(a) * q, UltAto.mx(f[1], f[3], u) + e * 1.1f, cos(a) * q));
                }

                @Override
                void fora(float u, Vector3f o) {
                    float a = UltAto.mx(f[0], f[2], u);
                    peito.transformDirection(o.set(sin(a), .25f, cos(a)));
                }

                @Override
                float largo(float u) {
                    float q = (u - .42f) / .12f;
                    return f[4] * (1 - .62f * u * u) * (.82f + .3f * (float) Math.exp(-q * q));
                }

                @Override
                float grosso(float u) {
                    return .072f - .03f * u;
                }
            };
            r.g = .08f + .94f * g;
            r.comp = 1.3f;
            r.cel = .5f;
            r.sem = i * 3.7f;
            r.ponta = .75f;
            r.dente = .22f;
            l.add(r);
        }
    }

    // ---------- the kunai and its paper ----------

    private static Mesh kunai() {
        List<float[]> f = new ArrayList<>();
        float w = .085f, e = .028f;
        float[][] anel = {{w, 0}, {0, e}, {-w, 0}, {0, -e}};
        for (int i = 0; i < 4; i++) {
            float[] a = anel[i], b = anel[(i + 1) % 4];
            f.add(new float[] {0, -.42f, 0, a[0], -.14f, a[1], b[0], -.14f, b[1]});
            f.add(new float[] {a[0], -.14f, a[1], 0, .03f, 0, b[0], -.14f, b[1]});
        }
        for (int k = 0; k < 5; k++) {
            float y0 = k * .048f, y1 = y0 + .040f, r = .022f * (k % 2 == 1 ? 1.05f : 1.25f);
            for (int i = 0; i < 6; i++) {
                double a = i / 6.0 * 2 * Math.PI, b = (i + 1) / 6.0 * 2 * Math.PI;
                quadro(f, new float[] {cos(a) * r, y0, sin(a) * r}, new float[] {cos(a) * r, y1, sin(a) * r}, new float[] {cos(b) * r, y1, sin(b) * r}, new float[] {cos(b) * r, y0, sin(b) * r});
            }
        }
        for (int i = 0; i < 10; i++) {
            float[][] a = argola(i / 10.0 * 2 * Math.PI), b = argola((i + 1) / 10.0 * 2 * Math.PI);
            for (int j = 0; j < 4; j++) {
                quadro(f, a[j], b[j], b[(j + 1) % 4], a[(j + 1) % 4]);
            }
        }
        float[] p = new float[f.size() * 9], n = new float[f.size() * 9];
        int[] ix = new int[f.size() * 3];
        for (int i = 0; i < f.size(); i++) {
            float[] q = f.get(i);
            Vector3f a = new Vector3f(q[0], q[1], q[2]), c = new Vector3f(q[3], q[4], q[5]).sub(a).cross(new Vector3f(q[6], q[7], q[8]).sub(a)).normalize();
            System.arraycopy(q, 0, p, i * 9, 9);
            for (int j = 0; j < 3; j++) {
                n[i * 9 + j * 3] = c.x;
                n[i * 9 + j * 3 + 1] = c.y;
                n[i * 9 + j * 3 + 2] = c.z;
                ix[i * 3 + j] = i * 3 + j;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    private static float[][] argola(double t) {
        float[][] l = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        for (int i = 0; i < 4; i++) {
            float r = .052f + l[i][0] * .013f;
            l[i] = new float[] {cos(t) * r, .29f + sin(t) * r, l[i][1] * .013f};
        }
        return l;
    }

    private static void quadro(List<float[]> f, float[] a, float[] b, float[] c, float[] d) {
        f.add(new float[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2]});
        f.add(new float[] {a[0], a[1], a[2], c[0], c[1], c[2], d[0], d[1], d[2]});
    }

    private static Mesh folha() {
        int a = 4, b = 9;
        float[] p = new float[(a + 1) * (b + 1) * 3], n = new float[p.length];
        int[] ix = new int[a * b * 6];
        for (int j = 0, o = 0, q = 0; j <= b; j++) {
            for (int i = 0; i <= a; i++, o += 3) {
                p[o] = i / (float) a - .5f;
                p[o + 1] = 1 - j / (float) b;
                n[o + 2] = 1;
                if (i < a && j < b) {
                    int k = j * (a + 1) + i;
                    for (int x : new int[] {k, k + a + 1, k + 1, k + a + 1, k + a + 2, k + 1}) {
                        ix[q++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    // Filled again every frame: each one moves its own way.
    static final class Bombas {
        private final Lote ferro = new Lote("shk_kunai", UltGl.SOLIDA, 0, ShikaPecas::kunai, 9, 4, 10, 4, 6, 4, 7, 4), papel = new Lote("shk_kunai", UltGl.SOLIDA, 0, ShikaPecas::folha, 9, 4, 10, 4, 6, 4, 7, 4);

        Bombas() {
            ferro.u.set("uPapel", 0);
            papel.u.set("uPapel", 1);
        }

        void zera() {
            ferro.zera();
            papel.zera();
        }

        // ponta: where the tip is; dir: the way it points; cai: the way the paper hangs; face: the way the paper looks; e: its size
        void mais(float t, Vector3f ponta, Vector3f dir, Vector3f cai, float face, float e, float queima, float sem, float aceso, float vento, float luz) {
            float[] v = {ponta.x, ponta.y, ponta.z, e, dir.x, dir.y, dir.z, face, cai.x, cai.y, cai.z, luz, queima, sem, aceso, vento};
            ferro.mais(t, t - 1, 2, v);
            papel.mais(t, t - 1, 2, v);
        }

        void desenha(UltAto a, float t) {
            ferro.desenha(a, t);
            papel.u.set("uIm", imagem());
            papel.desenha(a, t);
        }

        void livra() {
            ferro.livra();
            papel.livra();
        }
    }

    static Lote selos() {
        return new Lote("shk_selo", UltGl.ALFA, 0, () -> new Mesh(new int[] {0, 1, 2, 2, 1, 3}).data(0, 3, -1, -1, 0, 1, -1, 0, -1, 1, 0, 1, 1, 0), 3, 4, 5, 4);
    }

    // giro: how it lies; al: how lit; abre: how much of it is drawn already
    static void selo(Lote l, float t, Vector3f p, float raio, float giro, float al, float abre) {
        l.u.set("uIm", imagem());
        l.mais(t, t - 1, 2, p.x, p.y, p.z, raio, giro, al, abre, 0);
    }

    static Lote fios() {
        return new Lote("shk_fio", UltGl.SOLIDA, 0, () -> Fogo.tubo(24, 4), 9, 4, 10, 4, 6, 4);
    }

    // brasa: how far along the ember is (0 = none); estica: how much of the wire there is
    static void fio(Lote l, float t, Vector3f a, Vector3f b, float brasa, float estica) {
        l.mais(t, t - 1, 2, a.x, a.y, a.z, .008f, b.x, b.y, b.z, brasa, estica, 0, 0, 0);
    }

    static Lote gotas(int pal) {
        return new Lote("shk_gota", UltGl.SOLIDA, pal, () -> Fogo.tubo(7, 6), 3, 4, 5, 4, 4, 3);
    }

    static void gota(Lote l, Sorte r, float agora, Vector3f p, Vector3f v, float t, float dura, float g, float peso) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, peso, dura, g, r.f());
    }

    static Lote fumos() {
        return new Lote("shk_fumo", UltGl.SOLIDA, 0, () -> UltGl.ball(5, false), 3, 4, 5, 4, 4, 4);
    }

    static void fumo(Lote l, Sorte r, float agora, Vector3f p, Vector3f v, float t, float dura, float raio, float piso) {
        l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, raio, r.f(), piso, 0);
    }

    // ---------- a paper going off ----------

    static final class Estouro {
        final Lote bolo = new Lote("shk_papel", UltGl.SOLIDA, 0, () -> UltGl.ball(13, false), 3, 4, 5, 4, 4, 4), gomo = new Lote("shk_papel", UltGl.SOLIDA, 0, () -> UltGl.ball(6, false), 3, 4, 5, 4, 4, 4),
                farpa = new Lote("shk_farpa", UltGl.SOLIDA, FOGO, () -> Fogo.tubo(9, 5), 3, 4, 5, 4, 4, 3), faisca = gotas(FOGO), fumaca = fumos(),
                cinza = new Lote("shk_cinza", UltGl.SOLIDA, 0, Estouro::tira, 3, 4, 5, 4, 4, 3);

        private static Mesh tira() {
            float[] p = new float[24];
            int[] ix = new int[18];
            for (int i = 0, o = 0; i < 4; i++) {
                for (int s = 1; s >= -1; s -= 2) {
                    p[o++] = i / 1.5f - 1;
                    p[o++] = s;
                    p[o++] = 0;
                }
                if (i < 3) {
                    System.arraycopy(new int[] {i * 2, i * 2 + 1, i * 2 + 2, i * 2 + 1, i * 2 + 3, i * 2 + 2}, 0, ix, i * 6, 6);
                }
            }
            return new Mesh(ix).data(0, 3, p);
        }

        // c: on the ground; k: how much of everything (the effects' quality)
        void mais(Sorte r, float agora, Vector3f c, float raio, float t, Vector3f vai, float sem, boolean cheio, Poeira po) {
            float piso = c.y, q = 1.15f + .45f * r.f();
            bolo.mais(agora, t, q, c.x, c.y + raio * .16f, c.z, t, raio * .80f, q, sem * 23, 0, vai.x, vai.y, vai.z, piso);
            for (int i = 0; i < 4; i++) {
                double a = r.d() * 6.283, s = raio * (.45 + .4 * r.d());
                float em = t + .03f + .07f * r.f(), dura = .75f + .6f * r.f();
                gomo.mais(agora, em, dura, c.x + (float) (Math.cos(a) * s), c.y + raio * (.05f + .35f * r.f()), c.z + (float) (Math.sin(a) * s), em, raio * (.20f + .24f * r.f()), dura, r.f() * 23, 0, cos(a) * 1.6f, .64f * r.f(), sin(a) * 1.6f, piso);
            }
            Vector3f e = new Vector3f(.2f * (r.f() - .5f), 1, .2f * (r.f() - .5f)).normalize(), x = new Vector3f(1, 0, 0).cross(e).normalize(), y = new Vector3f(e).cross(x);
            for (int i = 0, n = 13; i < n; i++) {
                double a = (i + .7 * r.d()) / n * 6.283, z = .45 + (r.d() - .5) * 1.1;
                Vector3f d = new Vector3f(x).mul(cos(a)).add(new Vector3f(y).mul(sin(a))).add(new Vector3f(e).mul((float) z)).normalize();
                float g = (float) Math.pow(r.d(), 2.2), em = t + .015f * r.f(), dura = .16f * (.7f + .6f * r.f());
                farpa.mais(agora, em, dura, c.x, c.y + .3f, c.z, em, d.x, d.y, d.z, dura, raio * 1.15f * (.35f + .95f * g), raio * .045f * (.5f + .8f * g), r.f());
            }
            for (int i = 0, n = cheio ? 11 : 6; i < n; i++) {
                double a = i * 2.4 + r.d(), f = raio * (.6 + 1.5 * r.d()), al = r.d();
                fumo(fumaca, r, agora, new Vector3f(c.x + cos(a) * raio * .25f, c.y + raio * (.1f + .3f * (float) al), c.z + sin(a) * raio * .25f), GokuPecas.v3(Math.cos(a) * f * (1.1 - .6 * al), raio * (.3 + 1.7 * al), Math.sin(a) * f * (1.1 - .6 * al)),
                        t + .10f + .16f * r.f(), .9f + .9f * r.f(), raio * (.15f + .17f * r.f()), piso);
            }
            for (int i = 0, n = cheio ? 26 : 12; i < n; i++) {
                double a = r.d() * 6.283, f = raio * (1.4 + 3 * r.d());
                gota(faisca, r, agora, new Vector3f(c.x, c.y + .3f, c.z), GokuPecas.v3(Math.cos(a) * f, raio * (1.2 + 3.4 * r.d()), Math.sin(a) * f), t + .02f + .05f * r.f(), .45f + .7f * r.f(), (.018f + .05f * r.f() * r.f()) * raio / 3, 15);
            }
            for (int i = 0, n = cheio ? 15 : 7; i < n; i++) {
                double a = r.d() * 6.283, f = raio * (.8 + 2.6 * r.d());
                float dura = 1.5f + 1.5f * r.f();
                cinza.mais(agora, t + .04f, dura, c.x, c.y + .4f, c.z, t + .04f, (float) (Math.cos(a) * f), raio * (1.6f + 2.8f * r.f()), (float) (Math.sin(a) * f), dura, .05f + .09f * r.f(), r.f(), piso);
            }
            po.leva(r, agora, 5, c, t + .02f, .05f, raio * .5f, true, raio * 5.2f, .7f, .95f, raio * .10f, -1, 0, .04f);
        }

        void desenha(UltAto a, float t) {
            for (Lote l : new Lote[] {fumaca, bolo, gomo, cinza, faisca, farpa}) {
                l.desenha(a, t);
            }
        }

        void livra() {
            for (Lote l : new Lote[] {fumaca, bolo, gomo, cinza, faisca, farpa}) {
                l.livra();
            }
        }
    }

    // ---------- the flare ----------

    static final class Estrela {
        private final Malha fogo = new Malha(() -> UltGl.ball(8, false)), luz = new Malha(() -> UltGl.ball(5, false));
        private final Vals u = new Vals();

        void fogo(UltAto a, Vector3f p, float raio) {
            if (raio > .004f) {
                a.desenha("shk_estrela", fogo.da(), 0, UltGl.SOLIDA, u.set("uE", p.x, p.y, p.z, raio));
            }
        }

        void clarao(UltAto a, Vector3f p, float raio, float forca) {
            if (raio > .004f) {
                a.desenha("shk_clarao", luz.da(), 0, UltGl.ALFA, u.set("uE", p.x, p.y, p.z, raio).set("uFe", forca));
            }
        }

        void livra() {
            fogo.livra();
            luz.livra();
        }
    }

    // A point of the world from an act's own.
    static float chao(UltAto a, Vector3f p) {
        Vec3 o = a.ancora;
        return (float) (piso(o.x + p.x, o.y + p.y, o.z + p.z) - o.y);
    }
}
