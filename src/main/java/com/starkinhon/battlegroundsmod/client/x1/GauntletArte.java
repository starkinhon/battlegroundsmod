// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Palco.hash;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Tela;

import net.minecraft.Util;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The pictures of the Gauntlet's screens (preview gauntlet.js): the flat sky in the color of whoever rules the screen, its clouds,
// the wheel and the stones. The skies are worked out on another thread; until then the page is of one color.
final class GauntletArte {
    static final int[] CEU = Alma.rampa(186, .5f), OUROR = Alma.rampa(32, .62f);
    // the players' colors, and the bots' stones
    private static final int[] CP = {0x4096FF, 0x5CD05C, 0xFFCE48, 0xFF78D2}, PEDRA = {0xBA704E, 0x688468, 0x707AA4, 0xA4748E, 0x9E8C6C};

    // A slice of the wheel: from a0 to a1 (radians, clockwise from the top), in these tones.
    record Fatia(float a0, float a1, int[] r) {
    }

    private record Conta(int w, int h, int[] px) {
    }

    private static final Map<String, CompletableFuture<Conta>> CONTAS = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CompletableFuture<Conta>> e) {
            return size() > 18;
        }
    };

    private final X1Arte a;
    private final TorneioArte outra;
    private final Map<String, Tela> prontas = new HashMap<>();
    private Tela roda;
    private String rodaDe = "";

    GauntletArte(X1Arte a) {
        this.a = a;
        outra = new TorneioArte(a.p);
    }

    static int[] tom(int c) {
        return new int[] {mist(c, 0, .9f), mist(c, 0, .76f), mist(c, 0, .55f), mist(c, 0, .27f), c, mist(c, BRANCO, .38f), mist(c, BRANCO, .76f)};
    }

    static int cor(boolean bot, int n) {
        return bot ? PEDRA[n % PEDRA.length] : CP[Math.min(n, CP.length - 1)];
    }

    // A bot's face: one of the game's own people, of stone.
    ResourceLocation bot(String nome) {
        return outra.cinza(DefaultPlayerSkin.get(UUID.nameUUIDFromBytes(nome.getBytes(java.nio.charset.StandardCharsets.UTF_8))).texture());
    }

    ResourceLocation cinza(ResourceLocation pele) {
        return outra.cinza(pele);
    }

    void fecha() {
        a.p.solta();
        prontas.values().forEach(Tela::fecha);
        prontas.clear();
        if (roda != null) {
            roda.fecha();
            roda = null;
        }
        outra.fecha();
    }

    // null = still being worked out
    private ResourceLocation imagem(String k, Supplier<Conta> f) {
        Tela o = prontas.get(k);
        if (o == null) {
            CompletableFuture<Conta> c = CONTAS.computeIfAbsent(k, q -> CompletableFuture.supplyAsync(f, Util.backgroundExecutor()));
            if (!c.isDone() || c.isCompletedExceptionally()) {
                return null;
            }
            Conta t = c.join();
            a.p.solta();
            o = new Tela("gauntlet", t.w, t.h);
            for (int i = 0; i < t.px.length; i++) {
                int v = t.px[i];
                o.p(i % t.w, i / t.w, v & 0xFFFFFF, v >>> 24);
            }
            o.sobe();
            prontas.put(k, o);
        }
        return o.id;
    }

    // ---------------------------------------------------------------- the sky

    private static Conta ceuDe(int[] r) {
        int[] p = new int[GW * GH];
        for (int y = 0; y < GH; y++) {
            for (int x = 0; x < GW; x++) {
                float l = Math.max(0, 1 - (float) Math.hypot((x - 320) / 360f, (y - 250) / 210f)), h = .75f + y / (float) GH * 1.5f + l * l * 2.5f + ((x + y * 2 & 3) / 3f - .5f) * .3f;
                int q = Math.min(5, (int) h);
                p[y * GW + x] = 0xFF000000 | mist(r[q], r[q + 1], Math.round((h - q) * 4) / 4f);
            }
        }
        for (int j = 0; j < 110; j++) {
            float b = hash(j, 3, 7);
            int x = (int) (hash(j, 1, 7) * GW), y = (int) (hash(j, 2, 7) * 170), n = b > .92f ? 2 : 1;
            for (int i = 0; i < n * n; i++) {
                int k = Math.min(GH - 1, y + i / n) * GW + Math.min(GW - 1, x + i % n);
                p[k] = 0xFF000000 | mist(p[k] & 0xFFFFFF, r[6], Math.min(1, .25f + b * .5f));
            }
        }
        return new Conta(GW, GH, p);
    }

    private static Conta nuvemDe(int[] r, int f) {
        int[] q = {r[2], mist(r[2], r[3], .7f), mist(r[3], r[4], .5f)}, p = new int[GW * 150];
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
                        float dx = x - b[0] - s, dy = y - b[1], R = b[2];
                        if (Math.abs(dx) > R) {
                            continue;
                        }
                        float d = R * R - dx * dx - dy * dy;
                        if (d >= 0 || y > b[1]) {
                            m = true;
                            float t = y > b[1] ? -(y - b[1]) / 40 : Mth.sqrt(Math.max(0, d)) / R * .2f - dy / R * .9f - dx / R * .25f;
                            l = Math.max(l, t + .25f);
                        }
                    }
                }
                if (m) {
                    p[y * GW + x] = 0xFF000000 | q[Mth.clamp(Mth.floor(f * .6f + l * 1.7f - .9f + (x + y & 1) * .14f), 0, 2)];
                }
            }
        }
        return new Conta(GW, 150, p);
    }

    static void adianta(int[] r) {
        String k = "" + r[4];
        CONTAS.computeIfAbsent("ceu" + k, q -> CompletableFuture.supplyAsync(() -> ceuDe(r), Util.backgroundExecutor()));
        for (int f = 0; f < 2; f++) {
            int v = f;
            CONTAS.computeIfAbsent("nuvem" + v + k, q -> CompletableFuture.supplyAsync(() -> nuvemDe(r, v), Util.backgroundExecutor()));
        }
    }

    // dy = how much lower the clouds are.
    void fundo(int[] r, float al, float dy) {
        a.cobre(r[2], al);
        ResourceLocation c = imagem("ceu" + r[4], () -> ceuDe(r));
        if (c == null) {
            return;
        }
        float k = Math.max(1, Math.max((a.x1 - a.x0) / (float) GW, (a.y1 - a.y0) / (float) GH)), w = GW * k, h = GH * k;
        a.p.imagem(c, 320 - w / 2, 180 - h / 2, w, h, al);
        float[][] v = {{.005f, 168}, {.011f, 206}};
        for (int f = 0; f < 2; f++) {
            int n = f;
            ResourceLocation u = imagem("nuvem" + f + r[4], () -> nuvemDe(r, n));
            if (u == null) {
                continue;
            }
            float x = Math.round((a.t * v[f][0] + f * 210) % GW * a.p.S) / (float) a.p.S;
            for (int s = -2; s <= 1; s++) {
                if (x + s * GW < a.x1 && x + s * GW + GW > a.x0) {
                    a.p.imagem(u, x + s * GW, v[f][1] + dy, GW, 150, al);
                }
            }
        }
    }

    // The stones everybody stands on in the end screen (n = 0) and under the wheel (1).
    ResourceLocation chao(int n) {
        return imagem("chao" + n, () -> {
            int w = GW, h = 60;
            int[] p = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int c, bw = n == 0 ? 28 : 26, bh = n == 0 ? 11 : 10, al = y < 6 ? 0 : (y - 6) / bh, fx = (x + al % 2 * (bw / 2)) % bw, X = (x + al % 2 * (bw / 2)) / bw;
                    if (n == 0) {
                        c = y < 1 ? TINTA : y < 5 ? 0xE8CC9E : fx < 2 || (y - 6 + bh) % bh < 1 ? 0x5C3E34 : mist(0x8C624A, 0xBA8A62, hash(X, al, 3));
                    } else {
                        c = y < 1 ? TINTA : y < 4 ? 0xBAA692 : fx < 2 || (y - 4 + bh) % bh < 1 ? 0x342A2A : mist(0x60524E, 0x86746A, hash(X, al, 4));
                    }
                    p[y * w + x] = 0xFF000000 | c;
                }
            }
            return new Conta(w, h, p);
        });
    }

    // ---------------------------------------------------------------- the wheel

    // the picture's radius, in its own pixels
    private static final int RT = 224, LADO = RT * 2;
    private static float[] angulo, longe;

    private static void mede() {
        if (angulo == null) {
            float[] an = new float[LADO * LADO], lo = new float[LADO * LADO];
            for (int y = 0; y < LADO; y++) {
                for (int x = 0; x < LADO; x++) {
                    float dx = x - RT + .5f, dy = y - RT + .5f;
                    lo[y * LADO + x] = (float) Math.sqrt(dx * dx + dy * dy);
                    an[y * LADO + x] = mod((float) Math.atan2(dx, -dy));
                }
            }
            longe = lo;
            angulo = an;
        }
    }

    static float mod(float v) {
        v %= Mth.TWO_PI;
        return v < 0 ? v + Mth.TWO_PI : v;
    }

    private static int fatia(List<Fatia> l, float an) {
        int k = 0;
        while (k < l.size() - 1 && an >= l.get(k).a1) {
            k++;
        }
        return k;
    }

    // The disc of the wheel, not turned yet; turning into other slices (depois) up to vira (0 to 1), as seen with it turned by rot.
    ResourceLocation disco(List<Fatia> agora, List<Fatia> depois, float vira, float rot) {
        StringBuilder sb = new StringBuilder();
        for (Fatia f : agora) {
            sb.append(Math.round(f.a1 * 300)).append('_').append(f.r[4]).append(' ');
        }
        String k = sb.append(depois == null ? "" : vira + " " + rot).toString();
        if (roda != null && k.equals(rodaDe)) {
            return roda.id;
        }
        a.p.solta();
        mede();
        if (roda == null) {
            roda = new Tela("roda", LADO, LADO);
        }
        rodaDe = k;
        float hub = RT * .17f, corte = vira * Mth.TWO_PI;
        for (int y = 0; y < LADO; y++) {
            for (int x = 0; x < LADO; x++) {
                int i = y * LADO + x;
                float d = longe[i];
                if (d > RT) {
                    continue;
                }
                float an = angulo[i], dx = x - RT, dy = y - RT;
                int c;
                if (d < hub) {
                    float e = d / hub;
                    c = e > .9f ? TINTA : e > .72f ? dy < dx * .4f ? 0xCEBAA4 : 0x70605A : e > .64f ? TINTA
                            : e > .3f ? Math.abs(an * 8 / Mth.TWO_PI % 1 - .5f) < .28f ? 0xFFE282 : OURO : 0xD68C28;
                } else {
                    float tela = depois == null ? 0 : mod(an + rot);
                    boolean novo = depois != null && tela < corte;
                    List<Fatia> l = novo ? depois : agora;
                    Fatia s = l.get(fatia(l, an));
                    float bo = Math.min(an - s.a0, s.a1 - an) * d, m = (an - (s.a0 + s.a1) / 2) * d, e = d / RT;
                    if (l.size() > 1 && bo < 2.6f) {
                        c = TINTA;
                    } else if (l.size() > 1 && bo < 5) {
                        c = s.r[5];
                    } else {
                        c = e > .93f ? s.r[2] : e > .905f ? s.r[5] : e > .42f ? s.r[4] : s.r[3];
                        if (e > .42f && e <= .905f) {
                            float u = (d * .7f + m) / 15, v = (d * .7f - m) / 15, fu = u - Math.round(u), fv = v - Math.round(v), z = (1 - e) * 5.2f / 9;
                            if (fu * fu + fv * fv < z * z) {
                                c = s.r[3];
                            }
                        }
                    }
                    if (depois != null && Math.abs(tela - corte) * d < 7) {
                        c = BRANCO;
                    }
                }
                roda.p(x, y, c, 255);
            }
        }
        roda.sobe();
        return roda.id;
    }

    // The rim: forty stones, gold on one of every four.
    void aro(float cx, float cy, float R, float rot) {
        int[] P = {0x463A38, 0x70605A, 0x9E8A7C, 0xCEBAA4};
        anel(cx, cy, R - 1, R + 13, 0, Mth.TWO_PI, TINTA, 72);
        for (int k = 0; k < 40; k++) {
            float a0 = rot + k * Mth.TWO_PI / 40 + 1.2f / R, a1 = rot + (k + 1) * Mth.TWO_PI / 40, m = (a0 + a1) / 2, dx = Mth.sin(m), dy = -Mth.cos(m);
            float lz = (-dy * .8f - dx * .35f) * .5f + .5f + (hash(k, 4) - .5f) * .3f;
            anel(cx, cy, R + 1.6f, R + 11, a0, a1, P[Mth.clamp((int) (lz * 3.2f), 0, 3)], 1);
            anel(cx, cy, R + 9.4f, R + 11, a0, a1, P[Mth.clamp(1 + (int) (lz * 3), 0, 3)], 1);
            if (k % 4 == 0) {
                float w = 2.6f / R;
                anel(cx, cy, R + 3.6f, R + 8.6f, m - w, m + w, OURO, 1);
            }
        }
    }

    private void anel(float cx, float cy, float r0, float r1, float a0, float a1, int c, int n) {
        int q = com.starkinhon.battlegroundsmod.client.livro.Pincel.cor(c, 1);
        for (int i = 0; i < n; i++) {
            float b0 = a0 + (a1 - a0) * i / n, b1 = a0 + (a1 - a0) * (i + 1) / n, s0 = Mth.sin(b0), c0 = -Mth.cos(b0), s1 = Mth.sin(b1), c1 = -Mth.cos(b1);
            a.p.quatro(new float[] {cx + s0 * r0, cy + c0 * r0, cx + s0 * r1, cy + c0 * r1, cx + s1 * r1, cy + c1 * r1, cx + s1 * r0, cy + c1 * r0}, q, q, q, q);
        }
    }

    // The claw that points at the slice; pino = how far a slice pushed it (0 to 1).
    void garra(float cx, float y, float pino) {
        for (int j = 0; j < 27; j++) {
            float w = j < 7 ? 11 : 11 * (1 - (j - 7) / 20f) + 1, o = pino * 7 * (float) Math.pow(j / 27f, 1.5);
            a.p.solto(TINTA, cx - w - 1.5f - o, y + j, w * 2 + 3, 1, 1);
        }
        for (int j = 1; j < 24; j++) {
            float w = j < 7 ? 9.5f : 9.5f * (1 - (j - 7) / 18f) + .4f, o = pino * 7 * (float) Math.pow(j / 27f, 1.5);
            a.p.solto(j < 3 ? BRANCO : X1Arte.VERM, cx - w - o, y + j, w * 2, 1, 1);
            a.p.solto(0xFF8C6E, cx - w - o, y + j, w * .7f, 1, 1);
        }
    }

    // The stone legs the wheel hangs on; al fades as the camera goes near.
    void cavalete(float cx, float cy, float R) {
        int[] P = {0x342A2A, 0x60524E, 0x86746A, 0xBAA692};
        ResourceLocation c = chao(1);
        for (int Y = Math.round(cy - 10); Y < 330; Y++) {
            float q = (Y - cy) / (330 - cy);
            for (int l = -1; l <= 1; l += 2) {
                float x = cx + l * (8 + q * R * .82f);
                a.p.caixa(TINTA, x - 10, Y, 20, 1);
                a.p.caixa(Y % 16 < 1 ? P[0] : P[1], x - 8, Y, 16, 1);
                if (Y % 16 != 0) {
                    a.p.caixa(P[3], x - 8, Y, 2, 1);
                }
            }
        }
        if (c != null) {
            for (int s = -1; s <= 1; s++) {
                if (s * GW < a.x1 && s * GW + GW > a.x0) {
                    a.p.imagem(c, s * GW, 322, GW, 60, 1);
                }
            }
        }
    }

    // Whoever lost: their face in stone inside a flame.
    void apagado(ResourceLocation pele, float x, float y, float t, int[] r, float ms) {
        Traco.fogo(a.p::caixa, x, y + 14, 13, 38, r, ms, .85f);
        a.p.caixa(TINTA, x - t / 2 - 2, y - t / 2 - 2, t + 4, t + 4);
        a.cabeca(cinza(pele), x - t / 2, y - t / 2, t, lim(1));
    }
}
