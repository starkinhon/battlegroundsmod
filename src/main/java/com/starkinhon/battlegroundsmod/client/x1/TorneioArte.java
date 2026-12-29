// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Palco.hash;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Alma;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The pictures of the tournament's screens (preview torneio.js, loved by Stark 2026-12-29): the bracket is a stone pyramid, each
// step a round, under a sky that goes from day to night as the final comes. The pixels are worked out on other threads.
final class TorneioArte {
    static final int PEDRA = 660;
    static final int[] BRASA = Alma.rampa(28, .5f);

    // A time of the day: 7 tones of sky, 5 of stone, the sun (or moon) and its rim, how high it is, 3 of clouds.
    record Ceu(int[] c, int[] p, int s, int s2, int sy, int[] n) {
    }

    // by rounds left: the final at night, the semifinal at sunset, and so on
    static final Ceu[] CEUS = {
            new Ceu(new int[] {0x06081E, 0x0C1034, 0x141E50, 0x223070, 0x384C94, 0x5C74B8, 0x96ACD8}, new int[] {0x0E1026, 0x24284C, 0x363C66, 0x4E5886, 0x8692C2}, 0xE2E8FA,
                    0xB8C4E8, 84, new int[] {0x2C3A76, 0x465898, 0x7086BE}),
            new Ceu(new int[] {0x2C1A56, 0x58226C, 0x962A6C, 0xD44256, 0xF46C46, 0xFD9E4E, 0xFFD47E}, new int[] {0x241430, 0x523050, 0x76445A, 0xA05C62, 0xEC9874}, 0xFFEEAA,
                    0xFFD070, 120, new int[] {0x963468, 0xD65860, 0xFFA26C}),
            new Ceu(new int[] {0x2260AA, 0x4688BE, 0x7EAEBE, 0xC4CCA6, 0xFAD478, 0xFFE292, 0xFFF2C4}, new int[] {0x382A32, 0x705850, 0x967862, 0xBE9C74, 0xF6DA9E}, 0xFFFAD6,
                    0xFFE896, 96, new int[] {0xCEA678, 0xF4CE8E, 0xFFEEBE}),
            new Ceu(new int[] {0x1C54BE, 0x2A70D6, 0x4290E8, 0x66B0F4, 0x94CEFA, 0xC4E6FC, 0xECF8FC}, new int[] {0x32364C, 0x60667A, 0x828898, 0xA6ACB4, 0xE2E6E2}, 0xFFFCE2,
                    0xFFF0A6, 74, new int[] {0x96BEE2, 0xCAE2F4, 0xF6FCFF})};

    static int periodo(int faltam) {
        return Mth.clamp(faltam - 1, 0, 3);
    }

    // ---------------------------------------------------------------- the measures of the pyramid

    // h = the size of a head on each step, Y = the middle of its squares, topo and hw = the top and half the width of each step,
    // e = how wide the channels are.
    static final class Geo {
        final int n, R, e;
        final int[] h, Y, topo, hw;
        private final float vao;

        Geo(int n) {
            this.n = n;
            h = switch (n) {
                case 4 -> new int[] {38, 34, 34};
                case 8 -> new int[] {32, 28, 28, 32};
                case 16 -> new int[] {24, 24, 26, 28, 30};
                default -> new int[] {15, 17, 20, 24, 28, 30};
            };
            vao = switch (n) {
                case 4 -> 124;
                case 8 -> 72;
                case 16 -> 38;
                default -> 19.6f;
            };
            R = h.length - 1;
            e = n == 32 ? 3 : 5;
            Y = new int[R + 1];
            topo = new int[R + 1];
            hw = new int[R + 1];
            for (int r = 0; r <= R; r++) {
                Y[r] = Math.round(mix(253 - h[0] / 2f, 80, r / (float) R));
                topo[r] = Math.round(Y[r] - h[r] / 2f - (r == R ? 7 : 6));
                hw[r] = Math.round(Math.abs(x(r, 0)) + h[r] / 2f + (r == R ? 12 : n == 32 ? 7 : 15));
            }
        }

        // from the middle of the pyramid
        int x(int r, int i) {
            return Math.round((i - ((n >> r) - 1) / 2f) * vao * (1 << r));
        }

        // The way from a square to the one above: up, across, up. Its three lengths, and where it bends.
        Canal canal(int r, int i) {
            int a = x(r, i), b = x(r + 1, i >> 1);
            float y0 = Y[r] - h[r] / 2f - 1, y1 = Y[r + 1] + h[r + 1] / 2f + 1;
            int m = Math.round((y0 + y1) / 2);
            return new Canal(a, b, y0, y1, m, Integer.signum(b - a), y0 - m, Math.abs(b - a), m - y1);
        }

        // The straight pieces of a way between u0 and u1 (0 to 1), from the middle of the pyramid.
        List<Trecho> trechos(int r, int i, float u0, float u1) {
            Canal c = canal(r, i);
            float L = c.comp(), a = 0;
            float[][] q = {{c.la, c.a, c.y0, 0, -1}, {c.lb, c.a, c.m, c.d, 0}, {c.lc, c.b, c.m, 0, -1}};
            List<Trecho> o = new ArrayList<>(3);
            for (float[] k : q) {
                float s = Math.max(0, u0 * L - a), f = Math.min(k[0], u1 * L - a);
                if (f > s) {
                    o.add(new Trecho(k[1] + k[3] * s, k[2] + k[4] * s, k[1] + k[3] * f, k[2] + k[4] * f, a + s, (int) k[3], (int) k[4], f - s));
                }
                a += k[0];
            }
            return o;
        }
    }

    record Canal(int a, int b, float y0, float y1, int m, int d, float la, float lb, float lc) {
        float comp() {
            return la + lb + lc;
        }

        // where the two ways meet
        float meio() {
            return (la + lb) / comp();
        }
    }

    record Trecho(float x0, float y0, float x1, float y1, float d0, int dx, int dy, float l) {
    }

    private static final Map<Integer, Geo> GEO = new java.util.concurrent.ConcurrentHashMap<>();

    static Geo geo(int n) {
        return GEO.computeIfAbsent(n, Geo::new);
    }

    // ---------------------------------------------------------------- pictures

    // Pixels being worked out: 0xAARRGGBB.
    private static final class Tela {
        final int w, h;
        final int[] px;

        Tela(int w, int h) {
            this.w = w;
            this.h = h;
            px = new int[w * h];
        }

        void p(int x, int y, int rgb) {
            px[y * w + x] = 0xFF000000 | rgb;
        }

        void caixa(int rgb, float x, float y, float l, float a, float forca) {
            int X = Math.round(x), Y = Math.round(y), W = Math.round(l), H = Math.round(a);
            for (int j = Math.max(0, Y); j < Math.min(h, Y + H); j++) {
                for (int i = Math.max(0, X); i < Math.min(w, X + W); i++) {
                    int k = j * w + i, o = px[k];
                    px[k] = o >>> 24 == 0 ? Math.round(forca * 255) << 24 | rgb : o & 0xFF000000 | mist(o & 0xFFFFFF, rgb, forca) & 0xFFFFFF;
                }
            }
        }
    }

    private static final class Imagem {
        final ResourceLocation id;

        Imagem(String nome, NativeImage px) {
            id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, com.starkinhon.battlegroundsmod.client.livro.Tela.unico("torneio_" + nome));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(px));
        }

        void fecha() {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    // worked out once and kept: the same for every screen
    private static final Map<String, CompletableFuture<Tela>> CONTAS = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<String, Imagem> prontas = new LinkedHashMap<>(32, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Imagem> e) {
            if (size() > 44) {
                e.getValue().fecha();
                return true;
            }
            return false;
        }
    };
    private final com.starkinhon.battlegroundsmod.client.livro.Pincel p;

    TorneioArte(com.starkinhon.battlegroundsmod.client.livro.Pincel p) {
        this.p = p;
    }

    private static CompletableFuture<Tela> conta(String k, java.util.function.Supplier<Tela> f) {
        return CONTAS.computeIfAbsent(k, q -> CompletableFuture.supplyAsync(f, Util.backgroundExecutor()));
    }

    private ResourceLocation imagem(String k, java.util.function.Supplier<Tela> f) {
        Imagem o = prontas.get(k);
        if (o == null) {
            Tela t = conta(k, f).join();
            NativeImage px = new NativeImage(t.w, t.h, true);
            for (int y = 0; y < t.h; y++) {
                for (int x = 0; x < t.w; x++) {
                    int c = t.px[y * t.w + x];
                    px.setPixelRGBA(x, y, c & 0xFF00FF00 | (c & 0xFF) << 16 | c >> 16 & 0xFF);
                }
            }
            p.solta();
            o = new Imagem(k + "_" + Integer.toHexString(hashCode()), px);
            prontas.put(k, o);
        }
        return o.id;
    }

    // Starts on the skies and the stones of a bracket, so that nothing waits for them.
    static void adianta(int n) {
        int R = geo(n).R;
        for (int f = R; f >= 1; f--) {
            int q = periodo(f);
            conta("ceu" + q, () -> ceuDe(q));
            for (int k = 0; k < 3; k++) {
                int v = k;
                conta("nuvem" + q + k, () -> nuvemDe(q, v));
            }
            for (int r = 0; r <= R; r++) {
                int d = r;
                conta("pedra" + n + "_" + r + "_" + q, () -> pedraDe(n, d, q));
            }
        }
    }

    ResourceLocation ceu(int q) {
        return imagem("ceu" + q, () -> ceuDe(q));
    }

    ResourceLocation nuvem(int q, int f) {
        return imagem("nuvem" + q + f, () -> nuvemDe(q, f));
    }

    ResourceLocation pedra(int n, int r, int q) {
        return imagem("pedra" + n + "_" + r + "_" + q, () -> pedraDe(n, r, q));
    }

    ResourceLocation muro(int i, int[] r) {
        return imagem("muro" + i, () -> muroDe(r));
    }

    void fecha() {
        p.solta();
        prontas.values().forEach(Imagem::fecha);
        prontas.clear();
    }

    // The skin of whoever is out, in grays.
    ResourceLocation cinza(ResourceLocation pele) {
        String k = "cinza_" + pele.getPath().replaceAll("[^a-z0-9]", "_");
        Imagem o = prontas.get(k);
        if (o == null) {
            NativeImage px;
            try (var in = Minecraft.getInstance().getResourceManager().open(pele)) {
                px = NativeImage.read(in);
            } catch (Exception e) {
                return pele;
            }
            for (int y = 0; y < px.getHeight(); y++) {
                for (int x = 0; x < px.getWidth(); x++) {
                    int c = px.getPixelRGBA(x, y);
                    float l = ((c & 255) * .35f + (c >> 8 & 255) * .5f + (c >> 16 & 255) * .15f) * .42f + 18;
                    px.setPixelRGBA(x, y, c & 0xFF000000 | Math.min(255, (int) (l * 1.08f)) << 16 | (int) (l * .96f) << 8 | (int) l);
                }
            }
            p.solta();
            o = new Imagem(k + "_" + Integer.toHexString(hashCode()), px);
            prontas.put(k, o);
        }
        return o.id;
    }

    private static Tela ceuDe(int p) {
        Ceu q = CEUS[p];
        Tela o = new Tela(GW, GH);
        for (int y = 0; y < GH; y++) {
            for (int x = 0; x < GW; x++) {
                float l = Math.max(0, 1 - (float) Math.hypot((x - 320) / 330f, (y - q.sy) / 170f)), h = lim(y / 262f) * 4.6f + l * l * 2 + ((x + y * 2 & 3) / 3f - .5f) * .34f;
                int k = Mth.clamp((int) h, 0, 5);
                o.p(x, y, mist(q.c[k], q.c[k + 1], lim(Math.round((h - k) * 4) / 4f)));
            }
        }
        if (p < 2) {
            for (int j = 0; j < (p == 1 ? 50 : 150); j++) {
                float b = hash(j, 3, 7);
                o.caixa(q.s, hash(j, 1, 7) * GW, hash(j, 2, 7) * (p == 1 ? 90 : 200), b > .93f ? 2 : 1, b > .93f ? 2 : 1, Math.min(1, .35f + b * .6f));
            }
        }
        // the sun or the moon, with the top of the pyramid in front of it
        int R = 54;
        for (int y = -R - 9; y <= R + 9; y++) {
            for (int x = -R - 9; x <= R + 9; x++) {
                double d = Math.hypot(x, y);
                if (d <= R) {
                    boolean furo = p == 0 && (Math.hypot(x + 22, y + 12) < 11 || Math.hypot(x - 20, y - 22) < 15 || Math.hypot(x - 26, y + 24) < 7);
                    o.caixa(furo || d > R - 5 ? q.s2 : q.s, 320 + x, q.sy + y, 1, 1, 1);
                } else if (d < R + 9 && (x + y & 1) != 0) {
                    o.caixa(q.s2, 320 + x, q.sy + y, 1, 1, .5f);
                }
            }
        }
        return o;
    }

    private static Tela nuvemDe(int p, int f) {
        int[] q = CEUS[p].n;
        Tela o = new Tela(GW, 150);
        float[][] B = new float[30][];
        for (int j = 0; j < 30; j++) {
            B[j] = new float[] {j / 30f * GW + hash(j, f, 11) * 26, 52 + hash(j, f, 12) * 34 - (hash(j, f, 14) > .72f ? 20 : 0), 17 + hash(j, f, 13) * 20};
        }
        for (int y = 0; y < 150; y++) {
            for (int x = 0; x < GW; x++) {
                boolean m = false;
                float l = 0;
                for (float[] b : B) {
                    for (int s = -GW; s <= GW; s += GW) {
                        float dx = x - b[0] - s, dy = y - b[1], r = b[2];
                        if (Math.abs(dx) > r) {
                            continue;
                        }
                        float d = r * r - dx * dx - dy * dy;
                        if (d >= 0 || y > b[1] && Math.abs(dx) < r) {
                            m = true;
                            float t = y > b[1] ? -(y - b[1]) / 40 : Mth.sqrt(Math.max(0, d)) / r * .2f - dy / r * .9f - dx / r * .25f;
                            l = Math.max(l, t + .25f);
                        }
                    }
                }
                if (m) {
                    o.p(x, y, q[Mth.clamp(Mth.floor(f + l * 1.7f - .9f + (x + y & 1) * .14f), 0, 2)]);
                }
            }
        }
        return o;
    }

    private static Tela pedraDe(int n, int r, int p) {
        Geo g = geo(n);
        int[] P = CEUS[p].p;
        int M = PEDRA / 2, w = Math.min(M, g.hw[r]), t = g.topo[r], fim = r == 0 ? GH : g.topo[r - 1] + 14;
        Tela o = new Tela(PEDRA, GH);
        for (int y = t; y < fim; y++) {
            for (int x = M - w; x < M + w; x++) {
                int dx = x - M, al = (y - t - 4) / 9;
                float of = al % 2 * 10 + hash(al, r, 5) * 5;
                int bl = Mth.floor((dx + 400 + of) / 20);
                float fx = dx + 400 + of - bl * 20, fy = y - t - 4 - al * 9, lado = Math.abs(dx) / (float) w;
                if (w < M && w - Math.abs(dx) <= (hash(al, r, dx > 0 ? 21 : 22) > .6f ? 2 : 0) + (y - t < 4 ? 0 : 1)) {
                    continue;
                }
                int c;
                if (y - t < 1) {
                    c = P[4];
                } else if (y - t < 4) {
                    c = hash(dx + 400 >> 4, r, 31) > .18f ? mist(P[4], P[3], .45f) : P[3];
                } else if (y - t < 6) {
                    c = P[0];
                } else if (fx < 1 || fy < 1) {
                    c = mist(P[0], P[1], .4f);
                } else {
                    float h = hash(bl, al, r + 3);
                    c = mist(P[1], P[3], h * .62f + .1f);
                    if (fy < 2 || fx < 2) {
                        c = mist(c, P[4], .2f);
                    }
                    if (fy > 7.5f) {
                        c = mist(c, P[0], .25f);
                    }
                    if (h > .9f && hash(x, y, 2) > .6f) {
                        c = P[1];
                    }
                }
                o.p(x, y, mist(c, P[0], lado * lado * .42f));
            }
        }
        // moss hanging from the edge
        if (p > 1) {
            for (int j = 0; j < w / 9f; j++) {
                float x = M - w + hash(j, r, 41) * w * 2, l = 2 + hash(j, r, 42) * 9;
                for (int y = 0; y < l; y++) {
                    o.caixa(y < 2 ? 0x80AC4A : 0x54803E, x + (y % 3 == 2 ? 1 : 0), t + y, hash(j, r, 43) > .5f && y < 3 ? 4 : 2, 1, 1);
                }
            }
        }
        // the channels (the ones that go into the step above are cut on it)
        for (int rr = r - 1; rr <= r; rr++) {
            if (rr >= 0 && rr < g.R) {
                for (int i = 0; i < n >> rr; i++) {
                    for (Trecho c : g.trechos(rr, i, 0, 1)) {
                        cava(o, c, M, g.e, P);
                    }
                }
            }
        }
        // only the stone holds a channel
        for (int y = 0; y < t; y++) {
            java.util.Arrays.fill(o.px, y * PEDRA, (y + 1) * PEDRA, 0);
        }
        return o;
    }

    private static void cava(Tela o, Trecho c, int M, int e, int[] P) {
        int h = e >> 1;
        float x = M + Math.min(c.x0, c.x1) - h, y = Math.min(c.y0, c.y1) - h, w = Math.abs(c.x1 - c.x0) + e, a = Math.abs(c.y1 - c.y0) + e;
        o.caixa(P[4], x, y + 1, w + 1, a, .35f);
        o.caixa(mist(P[0], 0, .45f), x, y, w, a, 1);
        o.caixa(0, x, y, w, 1, .4f);
    }

    // The top of the pyramid under the champion.
    private static Tela muroDe(int[] R) {
        int[] P = CEUS[0].p;
        Tela o = new Tela(392, 70);
        for (int y = 0; y < 70; y++) {
            for (int x = 0; x < 392; x += 2) {
                int al = (int) ((y - 6) / 13f), bl = (x + al % 2 * 17) / 34, fx = (x + al % 2 * 17) % 34;
                int c = y < 2 ? R[6] : y < 5 ? mist(P[4], R[5], .4f) : y < 7 ? P[0] : fx < 2 || (y - 6) % 13 < 1 ? P[0] : mist(P[1], P[3], hash(bl, al, 4) * .6f);
                o.p(x, y, c);
                o.p(x + 1, y, c);
            }
        }
        return o;
    }
}
