// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;

import java.util.Arrays;
import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// What lives between a Divine Soul and its page in the Livro das Almas (preview approved by Stark 2026-12-27): the light
// behind it, mist, rising ash, the fire in pixels born on its outline, and something of its own for each one (Madara's
// moon, Pain's Rinnegan and rain, Sukuna's cuts...). Everything is made here, pixel by pixel; there is no picture from
// outside. Times in milliseconds, sizes in the book's units.
public final class Palco {
    public static final int PW = 272, PH = 296;
    // the fire and the light are drawn in cells of 2 x 2
    private static final int FW = PW / 2, FH = PH / 2, LUA = 210;

    private final class Tela {
        final NativeImage px;
        final DynamicTexture tex;
        final ResourceLocation id;

        Tela(String nome, int w, int h) {
            px = new NativeImage(w, h, true);
            tex = new DynamicTexture(px);
            id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "livro_" + nome);
            Minecraft.getInstance().getTextureManager().register(id, tex);
        }

        void limpa() {
            px.fillRect(0, 0, px.getWidth(), px.getHeight(), 0);
        }

        void p(int x, int y, int rgb, int a) {
            px.setPixelRGBA(x, y, a << 24 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
        }

        void fecha() {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    private final Pincel p;
    private final Tela halo, fogoT, coroa, lua, tomoe, olho, portal;
    private final Tela[] nevoa;
    private final Pincel.Alvo giro = new Pincel.Alvo(LUA, LUA, 1);
    private float[] fogo = new float[FW * FH];
    private int daAlma = -1;
    private long coroaEm;

    public Palco(Pincel p) {
        this.p = p;
        halo = new Tela("halo", FW, FH);
        fogoT = new Tela("fogo", FW, FH);
        coroa = new Tela("coroa", FW, FH);
        nevoa = new Tela[] {new Tela("nevoa0", FW * 2, 40), new Tela("nevoa1", FW * 2, 40)};
        lua = new Tela("lua", LUA, LUA);
        tomoe = new Tela("tomoe", LUA, LUA);
        olho = new Tela("olho", 190, 190);
        portal = new Tela("portal", 50, 50);
        pintaLua();
        pintaOlho();
        pintaPortal();
    }

    public void fecha() {
        for (Tela t : List.of(halo, fogoT, coroa, nevoa[0], nevoa[1], lua, tomoe, olho, portal)) {
            t.fecha();
        }
        giro.apaga();
    }

    // The preview's noise: 0..1 from three whole numbers.
    public static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 982451653;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFFFFFFL) / 4294967296f;
    }

    public static float hash(int x, int y) {
        return hash(x, y, 0);
    }

    private static float az(int k, int n) {
        return hash(k * 97 + 13, n * 31 + k % 7);
    }

    private static float sin(double v) {
        return (float) Math.sin(v);
    }

    private static float cos(double v) {
        return (float) Math.cos(v);
    }

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    private static float mod(double v, float m) {
        return (float) (((v % m) + m) % m);
    }

    // ---------------------------------------------------------------- fire

    // One step of the fire: it climbs, drifts and cools; the cells under the body feed it.
    public void queima(boolean[] corpo, float forca) {
        java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
        float[] n = new float[FW * FH];
        for (int y = 0; y < FH; y++) {
            for (int x = 0; x < FW; x++) {
                int i = y * FW + x;
                float f = 0;
                if (y < FH - 1) {
                    float s = r.nextFloat();
                    int xx = x + (s < .3f ? -1 : s > .72f ? 1 : 0);
                    if (xx >= 0 && xx < FW) {
                        f = fogo[(y + 1) * FW + xx] - r.nextFloat() * .1f;
                    }
                }
                if (corpo != null && corpo[i]) {
                    f = Math.max(f, forca * (.8f + r.nextFloat() * .2f));
                }
                n[i] = Math.max(0, f);
            }
        }
        fogo = n;
    }

    public void apaga() {
        Arrays.fill(fogo, 0);
    }

    public void pintaFogo(int[] r, float x, float y, float a) {
        for (int i = 0; i < fogo.length; i++) {
            float f = fogo[i];
            int c = f > .7f ? r[6] : f > .48f ? r[5] : f > .27f ? r[4] : f > .1f ? r[3] : 0;
            fogoT.p(i % FW, i / FW, c, f > .1f ? 255 : 0);
        }
        p.solta();
        fogoT.tex.upload();
        p.imagem(fogoT.id, x, y, PW, PH, a);
    }

    // ---------------------------------------------------------------- light, mist, ash

    private void prepara(Alma s) {
        daAlma = s.i();
        int[] r = s.r();
        for (int y = 0; y < FH; y++) {
            for (int x = 0; x < FW; x++) {
                float u = (float) Math.hypot((x - FW / 2f) / 62, (y - FH * .5f) / 80);
                int n = u < .42f ? 3 : u < .66f ? 2 : u < .92f ? 1 : 0;
                halo.p(x, y, n == 3 ? r[5] : r[4], new int[] {0, 30, 48, 62}[n]);
            }
        }
        halo.tex.upload();
        for (int j = 0; j < 2; j++) {
            int w = FW * 2;
            for (int x = 0; x < w; x++) {
                double q = x / (double) w * Mth.TWO_PI;
                double topo = 16 + Math.sin(q * 3 + j) * 5 + Math.sin(q * 7 + j * 2 + 1) * 4 + Math.sin(q * 17 + 2) * 2 + Math.sin(q * 31 + j) * 1.2;
                for (int y = 0; y < 40; y++) {
                    double f = y - topo;
                    int n = f < 0 ? 0 : f < 4 ? 1 : f < 11 ? 2 : 3;
                    nevoa[j].p(x, y, r[j == 1 ? 2 : 3], new int[] {0, 70, 115, 160}[n]);
                }
            }
            nevoa[j].tex.upload();
        }
    }

    // Behind the figure, on the page at (x, y). a = how much of it already showed.
    public void veu(Alma s, float x, float y, float t, float a) {
        if (daAlma != s.i()) {
            p.solta();
            prepara(s);
        }
        int[] r = s.r();
        p.corta(x, y, x + PW, y + PH);
        extra(s.power().id(), x, y, t, a);
        p.imagem(halo.id, x, y, PW, PH, a * (.85f + .15f * sin(t / 620)));
        faixa(0, x, y + PH - 78, t * .006, a * .55f);
        faixa(1, x, y + PH - 58, t * -.011, a * .9f);
        for (int k = 0; k < 54; k++) {
            float v = .008f + hash(k, 41) * .02f, q = PH + 4 - mod(t * v + hash(k, 42) * PH, PH + 8);
            float xx = hash(k, 43) * PW + sin(t / 900 + k) * 5;
            int z = 1 + (k % 3 == 0 ? 1 : 0) + (k % 11 == 0 ? 1 : 0);
            p.caixa(r[k % 4 == 0 ? 6 : k % 2 == 1 ? 4 : 5], x + xx, y + q, z, z, a * lim(q / 70) * .85f);
        }
        p.livre();
    }

    private void faixa(int j, float x, float y, double anda, float a) {
        float w = PW * 2, o = mod(anda, w);
        for (float k : new float[] {-w, 0}) {
            p.imagem(nevoa[j].id, x + Mth.floor(o / 2) * 2 + k, y, w, 80, a);
        }
    }

    // ---------------------------------------------------------------- discs that turn

    // Turned on its own small grid, so its pixels stay square on the page.
    private void disco(Tela d, float cx, float cy, float tam, double ang, float a) {
        float g = Math.round(ang * 90) / 90f, c = cos(g), s = sin(g), m = tam / 2;
        p.pinta(giro, () -> {
            float[][] v = {{-m, -m, 0, 0}, {-m, m, 0, 1}, {m, m, 1, 1}, {m, -m, 1, 0}};
            p.imagens(d.id, Arrays.stream(v).map(q -> new Pincel.Ponta(LUA / 2f + q[0] * c - q[1] * s, LUA / 2f + q[0] * s + q[1] * c, q[2], q[3], -1)).toList());
        });
        p.alvo(giro, 0, 0, LUA, LUA, Math.round(cx - LUA / 2f), Math.round(cy - LUA / 2f), LUA, LUA, 0xFFFFFF, a);
    }

    private static final int[] BRASA = {0xFFECB0, 0xFF9648, 0xF03422, 0x960E18, 0x540614};

    // The moon of the Tsukuyomi: a red moon with spots and craters, lit from the upper left, in five flat reds.
    private void pintaLua() {
        int[] tons = {0x4E0410, 0x84081A, 0xB81420, 0xE03028, 0xFF6440};
        float c = LUA / 2f;
        for (int y = 0; y < LUA; y++) {
            for (int x = 0; x < LUA; x++) {
                float dx = x + .5f - c, dy = y + .5f - c, d = (float) Math.hypot(dx, dy);
                if (d > c) {
                    continue;
                }
                float mar = ruido(x / 34f, y / 34f, 3) * .6f + ruido(x / 15f, y / 15f, 4) * .28f + ruido(x / 6f, y / 6f, 5) * .12f;
                float l = .62f + (mar - .5f) * 1.5f - (float) Math.pow(d / c, 6) * .42f - (dx + dy) / LUA * .25f;
                for (int k = 0; k < 15; k++) {
                    float a = az(k, 71) * Mth.TWO_PI, q = (float) Math.sqrt(az(k, 72)) * 90, raio = 4 + az(k, 73) * 9;
                    float ex = dx - cos(a) * q, ey = dy - sin(a) * q, e = (float) Math.hypot(ex, ey) / raio;
                    l += e < .75f ? -.13f : e < 1.05f ? (ex + ey < 0 ? -.2f : .22f) : 0;
                }
                lua.p(x, y, tons[Mth.clamp((int) (l * 5), 0, 4)], 255);
            }
        }
        lua.tex.upload();
        // nine tomoes in three rings (3, 3 and 3), each a head with a curved tail
        float[][] aneis = {{27, 9, 0}, {53, 11, .5f}, {83, 14, 0}};
        for (float[] an : aneis) {
            for (int k = 0; k < 3; k++) {
                double a = (k + an[2]) / 3 * Mth.TWO_PI;
                for (int i = 0; i <= 60; i++) {
                    float u = i / 60f, raio = u < .02f ? an[1] : an[1] * .82f * (1 - u) * (1 - u * .25f);
                    double w = a - u * 1.05;
                    float R = an[0] + an[1] * (u < .02f ? 0 : .28f + .55f * sin(u * Math.PI) * .6f);
                    bola(tomoe, c + cos(w) * R, c + sin(w) * R, raio, 0x1C0208);
                }
            }
        }
        tomoe.tex.upload();
    }

    // The Rinnegan: rings and the pupil, lit from above.
    private void pintaOlho() {
        int n = 190;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                float d = (float) Math.hypot(x + .5f - n / 2f, y + .5f - n / 2f);
                if (d > n / 2f) {
                    continue;
                }
                float anel = d % 17.5f;
                int c = d < 8 ? 0x120E26 : anel < 2.6f && d > 12 || d > n / 2f - 3 ? 0x2A2058 : anel < 5 && d > 12 ? 0x6E60B4
                        : y < n * .36f + d * .1f ? 0xBCB0EE : y > n * .68f ? 0x7E72C2 : 0x9C90DA;
                olho.p(x, y, c, 255);
            }
        }
        olho.tex.upload();
    }

    // A gate of the treasury: rings of light on gold, brighter in the middle.
    private void pintaPortal() {
        int n = 50;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                float dx = x + .5f - n / 2f, dy = y + .5f - n / 2f, d = (float) Math.hypot(dx, dy);
                if (d > n / 2f) {
                    continue;
                }
                float v = .5f + .5f * sin(d * 1.15 - Math.atan2(dy, dx) * 2) - d / n * .7f + (d < 6 ? .8f : 0);
                int c = v > .85f ? 0xFFF8CC : v > .55f ? 0xFFDC6A : v > .25f ? 0xF0AE28 : v > -.05f ? 0xB87412 : 0x7C4808;
                portal.p(x, y, c, d > n / 2f - 2 ? 150 : 235);
            }
        }
        portal.tex.upload();
    }

    private static void bola(Tela t, float cx, float cy, float r, int c) {
        for (int y = (int) (cy - r); y <= cy + r; y++) {
            for (int x = (int) (cx - r); x <= cx + r; x++) {
                if (x >= 0 && y >= 0 && x < LUA && y < LUA && Math.hypot(x + .5f - cx, y + .5f - cy) <= r) {
                    t.p(x, y, c, 255);
                }
            }
        }
    }

    public static float ruido(float x, float y, int s) {
        int i = Mth.floor(x), j = Mth.floor(y);
        float u = x - i, v = y - j;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return Mth.lerp(v, Mth.lerp(u, hash(i, j, s), hash(i + 1, j, s)), Mth.lerp(u, hash(i, j + 1, s), hash(i + 1, j + 1, s)));
    }

    // Crown of fire around it, the moon turning, the tomoes lighting up from the inside out and waves leaving it.
    private void tsukuyomi(float x, float y, float t, float a) {
        float cx = x + PW / 2f, cy = y + 104, R = 105, B = t / 1000 % 3.2f, bate = (float) Math.exp(-Math.pow((B - 1.05) / .34, 2));
        long agora = net.minecraft.Util.getMillis();
        if (agora - coroaEm > 30) {
            coroaEm = agora;
            for (int j = 0; j < FH; j++) {
                for (int i = 0; i < FW; i++) {
                    int dx = i * 2 + 1 - FW, dy = j * 2 + 1 - 104, n = -1;
                    float h = Mth.sqrt(dx * dx + dy * dy) - R;
                    if (h >= -4 && h <= 74) {
                        float w = (float) Math.atan2(dy, dx);
                        float f = .5f + .2f * Mth.sin(w * 5 + t / 520) + .17f * Mth.sin(w * 11 - t / 310) + .13f * Mth.sin(w * 23 + t / 190 + h * .12f);
                        float u = h / (16 + f * 30 + bate * 16);
                        n = u < bate * .15f ? 0 : u < .34f ? 1 : u < .62f ? 2 : u < 1 ? 3 : u < 1.5f ? 4 : -1;
                    }
                    coroa.p(i, j, n < 0 ? 0 : BRASA[n], n < 0 ? 0 : new int[] {235, 205, 165, 120, 70}[n]);
                }
            }
            p.solta();
            coroa.tex.upload();
        }
        p.imagem(coroa.id, x, y, PW, PH, a * (.8f + .2f * bate));
        for (int k = 0; k < 2; k++) {
            float u = (B - 1.25f - k * .28f) / 1.1f;
            if (u > 0 && u < 1) {
                for (int j = 0; j < 520; j++) {
                    double w = j / 520.0 * Mth.TWO_PI;
                    p.caixa(BRASA[k + 1], cx + cos(w) * (R + u * 95), cy + sin(w) * (R + u * 95), 3, 3, a * (1 - u) * .8f);
                }
            }
        }
        double ang = t / 3800.0;
        disco(lua, cx, cy, LUA, ang, a);
        disco(tomoe, cx, cy, LUA, ang, a);
        float[][] aneis = {{0, 38, .45f}, {38, 66, .75f}, {66, 105, 1.05f}};
        float acesa = 0;
        for (float[] q : aneis) {
            acesa = Math.max(acesa, (float) Math.exp(-Math.pow((B - q[2]) / .26, 2)));
        }
        if (acesa > .02f) {
            float g = Math.round(ang * 90) / 90f;
            for (float[] q : aneis) {
                float e = (float) Math.exp(-Math.pow((B - q[2]) / .26, 2));
                if (e < .02f) {
                    continue;
                }
                p.pinta(giro, () -> {
                    float c = cos(g), s = sin(g);
                    float[][] v = {{-105, -105, 0, 0}, {-105, 105, 0, 1}, {105, 105, 1, 1}, {105, -105, 1, 0}};
                    p.imagens(tomoe.id, Arrays.stream(v)
                            .map(z -> new Pincel.Ponta(105 + z[0] * c - z[1] * s, 105 + z[0] * s + z[1] * c, z[2], z[3], -1)).toList());
                    p.chapa(0xFFFFFF, LUA, LUA);
                });
                anel(cx, cy, q[0], q[1], 0xFF461E, a * e * .4f, 2);
                anel(cx, cy, q[0], q[1], 0xFFE896, a * e, 0);
            }
        }
        for (int k = 0; k < 46; k++) {
            double w = az(k, 51) * Mth.TWO_PI + t / 2600 * (.6 + az(k, 52));
            float rr = R + 4 + az(k, 53) * 46 + sin(t / 700 + k) * 5;
            int z = 1 + (k % 3 == 0 ? 1 : 0) + (k % 8 == 0 ? 1 : 0);
            p.caixa(BRASA[k % 3], cx + cos(w) * rr, cy + sin(w) * rr, z, z, a * (.55f + .45f * sin(t / 230 + k * 2)));
        }
    }

    // The part of the turned disc between two radii, row by row; brilho > 0 = spread around it.
    private void anel(float cx, float cy, float r0, float r1, int cor, float a, int brilho) {
        int[][] ds = brilho == 0 ? new int[][] {{0, 0}} : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        float x0 = Math.round(cx - 105), y0 = Math.round(cy - 105);
        java.util.ArrayList<Pincel.Ponta> l = new java.util.ArrayList<>();
        int c = Pincel.cor(mist(0, cor, a), a);
        for (int y = 0; y < LUA; y += 3) {
            float dy = y + 1.5f - 105, fora = r1 * r1 - dy * dy, dentro = r0 * r0 - dy * dy;
            if (fora <= 0) {
                continue;
            }
            int e = Math.round((float) Math.sqrt(fora)), i = dentro > 0 ? Math.round((float) Math.sqrt(dentro)) : 0;
            for (int[] s : i == 0 ? new int[][] {{105 - e, 105 + e}} : new int[][] {{105 - e, 105 - i}, {105 + i, 105 + e}}) {
                for (int[] d : ds) {
                    float X0 = x0 + s[0] + d[0], X1 = x0 + s[1] + d[0], Y = y0 + y + d[1], u0 = s[0] / 210f, u1 = s[1] / 210f, v0 = y / 210f, v1 = (y + 3) / 210f;
                    l.add(new Pincel.Ponta(X0, Y, u0, v0, c));
                    l.add(new Pincel.Ponta(X0, Y + 3, u0, v1, c));
                    l.add(new Pincel.Ponta(X1, Y + 3, u1, v1, c));
                    l.add(new Pincel.Ponta(X1, Y, u1, v0, c));
                }
            }
        }
        p.pedacos(giro, l);
    }

    // ---------------------------------------------------------------- each one's own

    private void extra(String id, float x, float y, float t, float a) {
        if (id.equals(Powers.UCHIHA_GHOST.id())) {
            tsukuyomi(x, y, t, a);
        } else if (id.equals(Powers.PAIN.id())) {
            disco(olho, x + PW / 2f, y + 98, 190, 0, a * (.62f + .1f * sin(t / 900)));
            for (int k = 0; k < 70; k++) {
                float yy = cai(k, t, .42f, PH + 30) - 20, xx = az(k, 53) * (PW + 60) - yy * .18f, l = 6 + az(k, 54) * 9;
                for (int j = 0; j < l; j += 3) {
                    p.caixa(k % 4 == 0 ? 0xD6DAF0 : 0x969EC4, x + xx - j * .18f, y + yy + j, 1, 3, a * .6f);
                }
            }
        } else if (id.equals(Powers.GILGAMESH.id())) {
            int[][] ps = {{34, 48, 50, 0}, {238, 48, 50, 2}, {24, 142, 42, 4}, {248, 142, 42, 1}, {52, 226, 34, 3}, {220, 226, 34, 5}};
            for (int[] q : ps) {
                float b = .5f + .5f * sin(t / 700 + q[3]);
                disco(portal, x + q[0], y + q[1], q[2] * (.86f + .14f * b), t / 1600.0 * (q[3] % 2 == 1 ? -1 : 1) + q[3], a * (.72f + .28f * b));
            }
        } else if (id.equals(Powers.STRONGEST.id())) {
            for (int k = 0; k < 70; k++) {
                float u = 1 - mod(t * .00016 * (.6 + az(k, 51)) + az(k, 52), 1), R = 26 + u * 150;
                double w = az(k, 53) * Mth.TWO_PI + (1 - u) * 3.2;
                int z = 1 + (k % 3 == 0 ? 1 : 0) + (k % 9 == 0 ? 1 : 0);
                p.caixa(k % 3 == 0 ? 0x78B0FF : 0xE2F0FF, x + PW / 2f + cos(w) * R, y + 156 + sin(w) * R * .92f, z, z, a * lim((1 - u) * 5) * lim(u * 4) * .95f);
            }
        } else if (id.equals(Powers.MOON_DEMON.id())) {
            for (int k = 0; k < 13; k++) {
                float u = mod(t * .00012 * (.7 + az(k, 51) * .6) + az(k, 52), 1), xx = az(k, 53) * PW, yy = PH - u * (PH + 30) + 10, q = 5 + az(k, 54) * 8;
                double w = t / 1400 * (k % 2 == 1 ? 1 : -1) + k;
                for (int j = -7; j <= 7; j++) {
                    double v = j / 7.0 * 1.35;
                    float e = Math.max(1, (1 - Math.abs(j) / 8f) * q * .42f);
                    p.caixa(Math.abs(j) < 4 ? 0xFFF0BE : 0xDE96FF, x + xx + cos(w + v) * q, y + yy + sin(w + v) * q, e, e, a * sin(u * Math.PI) * .95f);
                }
            }
        } else if (id.equals(Powers.SUKUNA.id())) {
            for (int k = 0; k < 5; k++) {
                float T = t / 1500 + k * .37f, u = T - Mth.floor(T);
                int n = Mth.floor(T);
                if (u > .34f) {
                    continue;
                }
                double w = hash(n, 60 + k) * 2.4 - 1.2 + (k % 2 == 1 ? Math.PI : 0);
                float xx = PW * (.12f + hash(n, 70 + k) * .76f), yy = PH * (.1f + hash(n, 80 + k) * .7f), L = 150, q = lim(u / .08f), f = 1 - lim((u - .1f) / .24f);
                for (float j = -L / 2; j < L / 2 * (2 * q - 1); j += 1.5f) {
                    float e = (1 - Math.abs(j) / (L / 2)) * 3.2f * f;
                    if (e >= .5f) {
                        p.caixa(e > 1.7f ? 0xFFFFFF : 0xFF463C, x + xx + cos(w) * j, y + yy + sin(w) * j - e / 2, 2, Math.max(1, e), a * .95f);
                    }
                }
            }
        } else if (id.equals(Powers.MAKIMA.id())) {
            for (int k = 0; k < 46; k++) {
                float yy = cai(k, t, .022f, PH + 16) - 8, xx = mod(az(k, 53) * PW + t * .012 + Math.sin(t / 700 + k) * 9, PW);
                boolean f = Math.sin(t / 260 + k * 2) > 0;
                p.caixa(new int[] {0xFFB0CC, 0xFFE278, 0xF05C6E}[k % 3], x + xx, y + yy, f ? 3 : 2, f ? 2 : 3, a * .95f);
            }
        } else if (id.equals(Powers.SHIGARAKI.id())) {
            for (int k = 0; k < 110; k++) {
                float u = mod(t * .00022 * (.6 + az(k, 51)) + az(k, 52), 1), xx = az(k, 53) * PW + u * u * 70 - 20, yy = PH - az(k, 54) * 90 - u * 170;
                int z = Math.max(1, Math.round((1 - u) * (2 + az(k, 55) * 4)));
                p.caixa(k % 3 == 0 ? 0xA89E96 : 0x5C5454, x + xx, y + yy, z, z, a * Math.min(1, (1 - u) * 1.6f) * lim(u * 8));
            }
        } else if (id.equals(Powers.ONE_PUNCH.id())) {
            for (int k = 0; k < 17; k++) {
                int q = 4 + (int) (az(k, 54) * 9);
                float xx = mod(az(k, 53) * (PW + 40) + t * .004 * (1 + k % 3), PW + 40) - 20, yy = az(k, 52) * PH + sin(t / 1300 + k) * 5;
                for (int j = 0; j < q; j++) {
                    double b = (j + .5) / q * 2 - 1;
                    int m = (int) Math.round(Math.sqrt(1 - b * b) * q * (.6 + hash(k * 9 + j, 5) * .35));
                    if (m > 0) {
                        p.caixa(0x3A3E4E, x + xx - m / 2f, y + yy + j, m, 1, a);
                        p.caixa(0x929CB4, x + xx - m / 2f, y + yy + j, Math.max(1, m * .35f), 1, a);
                    }
                }
            }
        } else if (id.equals(Powers.RUBBER_BOY.id())) {
            for (int k = 0; k < 5; k++) {
                float xx = mod(az(k, 53) * PW + t * (.013 + k * .002), PW + 50) - 25, yy = 26 + k * 19 + sin(t / 900 + k * 2) * 5;
                int b = Math.round(sin(t / 170 + k) * 3), c = 0x4A120A;
                p.caixa(c, x + xx, y + yy, 3, 2, a);
                for (int d = -1; d <= 1; d += 2) {
                    for (int j = 1; j < 7; j++) {
                        p.caixa(c, x + xx + 1 + d * j, y + yy - (j < 4 ? j * b / 3f : b - (j - 3) * .7f), 2, j < 5 ? 2 : 1, a);
                    }
                }
            }
        } else if (id.equals(Powers.BARBA_NEGRA.id())) {
            for (int k = 0; k < 150; k++) {
                float u = mod(t * .00018 * (.6 + az(k, 51) * .8) + az(k, 52), 1), b = k % 2 == 1 ? az(k, 53) * 76 : PW - az(k, 53) * 76;
                float xx = b + sin(u * 7 + k) * 10, yy = PH + 8 - u * 230, z = (float) Math.ceil((1 - u) * (2 + az(k, 54) * 4));
                p.caixa(k % 4 == 0 ? 0x461A60 : 0x0E0614, x + xx - z / 2, y + yy - z / 2, z, z, a * .8f * lim((1 - u) * 3));
            }
        } else if (id.equals(Powers.JINWOO.id())) {
            for (int k = 0; k < 48; k++) {
                float u = mod(t * .00026 * (.6 + az(k, 51) * .8) + az(k, 52), 1), xx = az(k, 53) * PW + sin(u * 6 + k) * 7, yy = PH + 6 - u * 190;
                int z = Math.round((1 - u) * (4 + az(k, 54) * 7));
                p.caixa(k % 3 == 0 ? 0x6096FF : 0x160C34, x + xx - z / 2f, y + yy - z, Math.max(1, z * .6f), z * 1.7f, a * .85f * lim((1 - u) * 3));
            }
        } else if (id.equals(Powers.MANIPULATOR.id())) {
            for (int k = 0; k < 80; k++) {
                float xx = mod(az(k, 53) * (PW + 30) + t * .05 * (.5 + az(k, 51)), PW + 30) - 15, yy = PH * .52f + az(k, 52) * PH * .48f + sin(t / 800 + k) * 4;
                p.caixa(k % 4 == 0 ? 0xFFFFFF : 0xD6E6F6, x + xx, y + yy, 2 + az(k, 54) * 8, 1, a * .75f);
            }
        }
    }

    private static float cai(int k, float t, float v, float h) {
        return mod(t * v * (.6 + az(k, 51) * .8) + az(k, 52) * h, h);
    }
}
