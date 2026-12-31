// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Tela;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// What the interface of 2026-12-31 (preview "Interface nova", approved by Stark) paints everywhere: the soul's field with its
// dots and kanji, fire in pixels, sparks and discs. Everything with a shape of its own is painted once into a picture.
public final class Traco {
    // A place to put boxes: the brush of a page, or the game's own grid.
    public interface Caixas {
        void caixa(int rgb, float x, float y, float w, float h, float a);
    }

    private static final Map<String, Tela> FEITAS = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Tela> e) {
            if (size() > 14) {
                e.getValue().fecha();
                return true;
            }
            return false;
        }
    };

    private Traco() {
    }

    // How a soul's field is laid out: size, the middle of its light, and the middle and side of its kanji.
    // e = how big its rings are (1.25 on the whole page).
    public record Forma(int w, int h, float e, int cx, int cy, int kx, int ky, int kt) {
        public Forma(int w, int h, int cx, int cy, int kx, int ky, int kt) {
            this(w, h, w / 640f + .25f, cx, cy, kx, ky, kt);
        }
    }

    static boolean temKanji(String id) {
        return X1Arte.letra(id) >= 0;
    }

    // Whether the soul's kanji is on the cell (x, y) of a square of this side.
    private static boolean tinta(int letra, int x, int y, int lado) {
        if (letra < 0 || x < 0 || y < 0 || x >= lado || y >= lado) {
            return false;
        }
        NativeImage im = X1Arte.kanji();
        return im.getPixelRGBA(letra % 5 * 260 + x * 260 / lado, letra / 5 * 260 + y * 260 / lado) >>> 24 > 128;
    }

    public static int cor(Dono d, Forma f, int x, int y) {
        int[] r = d.r();
        float dx = x - f.cx, dy = (y - f.cy) * 1.05f, q = Mth.sqrt(dx * dx + dy * dy) / f.e;
        int c = q < 74 ? r[4] : q < 142 ? mist(r[4], r[3], .65f) : r[3];
        float u = (x + y) / 7f, v = (x - y) / 7f, ru = (u - Math.round(u)) * 7, rv = (v - Math.round(v)) * 7, ra = lim((q - 60) / 190) * 3.1f;
        if (ru * ru + rv * rv < ra * ra) {
            c = r[2];
        }
        return tinta(X1Arte.letra(d.id()), x - f.kx + f.kt / 2, y - f.ky + f.kt / 2, f.kt) ? mist(c, r[6], .47f) : c;
    }

    static ResourceLocation campo(Pincel p, Dono d, Forma f) {
        return FEITAS.computeIfAbsent("campo" + d.id() + d.r()[4] + f, k -> {
            Tela t = new Tela("campo", f.w, f.h);
            for (int y = 0; y < f.h; y++) {
                for (int x = 0; x < f.w; x++) {
                    t.p(x, y, cor(d, f, x, y), 255);
                }
            }
            p.solta();
            t.sobe();
            return t;
        }).id;
    }

    // The kanji alone, 150 x 150 cells of one color; null when the soul has none.
    static ResourceLocation kanji(Pincel p, Dono d, int cor) {
        int l = X1Arte.letra(d.id());
        return l < 0 ? null : FEITAS.computeIfAbsent("kanji" + l + cor, k -> {
            Tela t = new Tela("kanji", 150, 150);
            for (int y = 0; y < 150; y++) {
                for (int x = 0; x < 150; x++) {
                    t.p(x, y, cor, tinta(l, x, y, 150) ? 255 : 0);
                }
            }
            p.solta();
            t.sobe();
            return t;
        }).id;
    }

    // Fire standing on (x, y), w to each side and h high.
    public static void fogo(Caixas g, float x, float y, float w, float h, int[] r, float t, float forca) {
        int z = 2;
        for (int j = 0; j < h; j += z) {
            float v = j / h, on = sen(v * 6 - t / 130 + x) * .22f * v + sen(v * 13 - t / 80 + 1) * .09f * v, larg = v < .16f ? .62f + v * 2.4f : 1.1f - (v - .16f) * 1.16f;
            for (int i = -(int) w; i < w; i += z) {
                float L = larg + (Palco.hash(i >> 1, Mth.floor(j - t / 22) >> 2, 3) - .5f) * .42f * v;
                if (L <= 0) {
                    continue;
                }
                float d = Math.abs(i / w - on) / L, c = d + v * .55f;
                if (d <= 1) {
                    g.caixa(c < .34f ? BRANCO : c < .62f ? r[6] : c < .9f ? r[5] : c < 1.18f ? r[4] : r[3], x + i, y - j - z, z, z, forca);
                }
            }
        }
        for (int k = 0; k < 7; k++) {
            float f = t / 900 + Palco.hash(k, 5), q = f - Mth.floor(f);
            g.caixa(r[5], x + (Palco.hash(k, Mth.floor(f), 6) - .5f) * w * 2.2f, y - q * h * 1.5f - 4, z, z, (1 - q) * forca);
        }
    }

    // A skill's icon in dark gray (cooling down, asleep), made once from the picture itself; null when there is none.
    private static final Map<ResourceLocation, Tela> CINZAS = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ResourceLocation, Tela> e) {
            if (size() > 40) {
                e.getValue().fecha();
                return true;
            }
            return false;
        }
    };

    public static ResourceLocation cinza(Pincel p, ResourceLocation de) {
        Tela t = CINZAS.get(de);
        if (t == null) {
            p.solta();
            try (var in = net.minecraft.client.Minecraft.getInstance().getResourceManager().open(de); NativeImage im = NativeImage.read(in)) {
                t = new Tela("cinza", im.getWidth(), im.getHeight());
                for (int y = 0; y < im.getHeight(); y++) {
                    for (int x = 0; x < im.getWidth(); x++) {
                        int c = im.getPixelRGBA(x, y);
                        int l = Math.round(((c & 0xFF) * .213f + (c >> 8 & 0xFF) * .715f + (c >> 16 & 0xFF) * .072f) * .42f);
                        t.p(x, y, l << 16 | l << 8 | l, c >>> 24);
                    }
                }
                t.sobe();
            } catch (java.io.IOException e) {
                return de;
            }
            CINZAS.put(de, t);
        }
        return t.id;
    }

    // Pictures made from the resources go when they are loaded again.
    public static void esquece() {
        CINZAS.values().forEach(Tela::fecha);
        CINZAS.clear();
    }

    static void bola(Pincel p, float x, float y, float r, int c, float a) {
        int n = Mth.ceil(r);
        for (int j = -n; j <= n; j++) {
            float l = Mth.sqrt(Math.max(0, r * r - j * j));
            p.caixa(c, x - l, y + j, l * 2, 1, a);
        }
    }

    static void estalo(Pincel p, float x, float y, float q, int[] r, float k) {
        if (q <= 0 || q >= 1) {
            return;
        }
        for (int i = 0; i < 12; i++) {
            float an = i / 12f * Mth.TWO_PI + .2f, d = (6 + sai(q) * 26) * k * (i % 2 == 1 ? 1 : .7f), l = (1 - q) * (i % 2 == 1 ? 7 : 4) * k;
            for (int j = 0; j < l; j++) {
                p.caixa(i % 3 == 0 ? BRANCO : r[6], x + Mth.cos(an) * (d - j), y + Mth.sin(an) * (d - j), 2, 2, 1);
            }
        }
    }

    static void sombra(Pincel p, float x, float y, float w) {
        for (int j = -2; j <= 2; j++) {
            float l = w * Mth.sqrt(1 - j * j / 7.29f);
            p.caixa(0, x - l, y + j, l * 2, 1, .35f);
        }
    }

    // Words on a slanted plate; al as in Pincel.texto.
    static float rotulo(X1Arte a, String s, float x, float y, float k, int al, int c, int fundo) {
        float h = k == 3 ? 13 : k * 3 + 5, w = a.p.larg(s, k, false) + 14, X = al > 0 ? x - w : al == 0 ? x - w / 2 : x;
        a.placa(X - h * .15f, y, w, h, fundo);
        a.esc(s, X + 7, y + h / 2 - k * 1.3f, c, k, -1, 1, false, -1);
        return w;
    }
}
