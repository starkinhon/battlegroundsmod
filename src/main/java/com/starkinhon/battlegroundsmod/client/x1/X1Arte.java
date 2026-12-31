// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.SoulSkins;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Boneco;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Sons;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// What the screens and the bars of the Modo X1 are painted with (preview x1.js, approved by Stark 2026-12-28), on the page of
// 640 x 360 units of the Livro das Almas' brush: the fighters, their fields, the plates, the big letters and the ink.
final class X1Arte {
    static final int GW = 640, GH = 360;
    static final int TINTA = 0x120D0E, PAPEL = 0xFCF5E8, OURO = 0xFFCE48, VERM = 0xE02C30, VERDE = 0x5CD05C, CINZA = 0x5C5052;
    // each side's own color, the same on every screen
    static final int[] JOG = {0x4096FF, 0xFF5242}, JOGL = {0x96CEFF, 0xFFA88C};
    private static final List<String> DIVINAS = List.of("gojo", "sukuna", "madara", "bills", "aizen", "saitama", "gilgamesh", "jinwoo", "kokushibo", "joy_boy", "pain", "barbanegra",
            "makima", "shigaraki");

    // One of the souls: its character, colors, skin and arena.
    record Ficha(String id, Alma alma, String curto, String lugar, ResourceLocation pele, boolean slim, boolean divina, int mini) {
        int[] r() {
            return alma.r();
        }

        String nome() {
            return alma.nome();
        }
    }

    private static List<Ficha> fichas = List.of();
    private static String lingua = "";

    // Which kanji of the picture is this soul's, or -1.
    static int letra(String id) {
        return DIVINAS.indexOf(id);
    }

    // Every soul, the divine ones first, in the game's language.
    static List<Ficha> fichas() {
        String l = Minecraft.getInstance().getLanguageManager().getSelected();
        if (fichas.isEmpty() || !l.equals(lingua)) {
            lingua = l;
            List<String> todas = X1.souls(), ordem = new ArrayList<>(DIVINAS);
            ordem.retainAll(todas);
            todas.stream().filter(s -> !DIVINAS.contains(s)).forEach(ordem::add);
            List<String> livro = new ArrayList<>();
            com.starkinhon.battlegroundsmod.skill.ChallengeSpec.get().universos().forEach(u -> u.desafios().forEach(d -> livro.add(d.id())));
            List<Ficha> n = new ArrayList<>();
            for (String id : ordem) {
                Power p = X1.powerOf(id);
                String curto = "power." + BattlegroundsMod.MODID + "." + p.id() + ".short", arena = "arena." + BattlegroundsMod.MODID + "." + id;
                Alma a = Alma.de(n.size(), 0, p, "");
                n.add(new Ficha(id, a, I18n.exists(curto) ? I18n.get(curto) : a.nome(), I18n.get(arena), SoulSkins.texture(p.id()), SoulSkins.slim(p.id()), !Powers.isSub(p.id()),
                        livro.indexOf(id)));
            }
            fichas = List.copyOf(n);
            float[][] cor = {{104, .55f}, {286, .62f}, {158, .42f}};
            List<Ficha> ch = new ArrayList<>();
            for (int k = 0; k < cor.length; k++) {
                String id = X1.INTRUDERS.get(k), nome = I18n.get("entity." + BattlegroundsMod.MODID + "." + id);
                ch.add(new Ficha(id, Alma.chefe(CHEFE + k, nome, cor[k][0], cor[k][1]), nome, "", ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/" + id + ".png"),
                        false, false, -1));
            }
            chefes = List.copyOf(ch);
        }
        return fichas;
    }

    // The final bosses that break into a tournament count from here on, out of the list everybody picks from.
    static final int CHEFE = 200;
    private static List<Ficha> chefes = List.of();

    static Ficha ficha(int i) {
        List<Ficha> l = fichas();
        return i >= CHEFE ? chefes.get(i - CHEFE) : l.get(i);
    }

    static int indice(String id) {
        int c = X1.INTRUDERS.indexOf(id);
        if (c >= 0) {
            return CHEFE + c;
        }
        List<Ficha> l = fichas();
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).id.equals(id)) {
                return i;
            }
        }
        return 0;
    }

    static String tr(String k, Object... a) {
        return I18n.get("screen.soulsbattlegrounds.x1." + k, a);
    }

    // ---------------------------------------------------------------- arithmetic

    static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    static float sai(float t) {
        t = 1 - lim(t);
        return 1 - t * t * t;
    }

    static float entra(float t) {
        t = lim(t);
        return t * t * t;
    }

    static float vai(float t) {
        t = lim(t);
        return t * t * (3 - 2 * t);
    }

    static float passa(float t, float k) {
        t = lim(t) - 1;
        return 1 + (k + 1) * t * t * t + k * t * t;
    }

    static float sen(double v) {
        return (float) Math.sin(v);
    }

    // ---------------------------------------------------------------- frame

    final Pincel p = new Pincel();
    final Sons sons = new Sons("livro");
    private Poses poses;
    private Pincel.Alvo corpo, vulto;
    private Pincel.Alvo[] lados = new Pincel.Alvo[2];
    // the still figures of the crowded walls (Cena.foto)
    final Map<String, Pincel.Alvo> fotos = new HashMap<>();
    // where the page starts on the window, in units, and the edges of the window seen from the page
    float OX, OY;
    int x0, y0, x1, y1;
    // how much of the page is past the top (and as much past the bottom) and past each side of a window a little smaller than
    // it: a maximized 1080p window has 336 units and the page has 360 (Stark 2026-12-28, the names cut at the top)
    int fora, lado;
    // the clock, in ms
    float t;
    private long antes = -1;

    // The page fitted to the window; real pixels per unit are always whole.
    void mede() {
        com.mojang.blaze3d.platform.Window w = Minecraft.getInstance().getWindow();
        int s = Math.max(1, Math.min(w.getWidth() / 620, w.getHeight() / 336));
        if (s != p.S) {
            solta();
            p.S = s;
        }
        OX = Mth.floor((w.getWidth() - GW * s) / 2f) / (float) s;
        OY = Mth.floor((w.getHeight() - GH * s) / 2f) / (float) s;
        x0 = Math.min(0, Mth.floor(-OX));
        y0 = Math.min(0, Mth.floor(-OY));
        x1 = Math.max(GW, Mth.ceil(w.getWidth() / (float) s - OX));
        y1 = Math.max(GH, Mth.ceil(w.getHeight() / (float) s - OY));
        fora = Math.max(0, Mth.ceil(-OY));
        lado = Math.max(0, Mth.ceil(-OX));
    }

    // The corner of the window, for what stays over the game: never bigger than the size the player picked for the interface.
    void medeCanto() {
        com.mojang.blaze3d.platform.Window w = Minecraft.getInstance().getWindow();
        int s = Math.max(1, Math.min((int) w.getGuiScale(), Math.min(w.getWidth() / 620, w.getHeight() / 336)));
        if (s != p.S) {
            solta();
            p.S = s;
        }
        OX = OY = 0;
        x0 = y0 = fora = lado = 0;
        x1 = Mth.ceil(w.getWidth() / (float) s);
        y1 = Mth.ceil(w.getHeight() / (float) s);
    }

    // ms since the last frame
    float anda() {
        long agora = net.minecraft.Util.getMillis();
        float d = antes < 0 ? 0 : Math.min(100, agora - antes);
        antes = agora;
        t += d;
        sons.passo(d);
        return d;
    }

    // what is being painted on (Cena.item draws the game's items with it)
    GuiGraphics g;

    void comeca(GuiGraphics g) {
        this.g = g;
        float k = (float) (p.S / Minecraft.getInstance().getWindow().getGuiScale());
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(OX, OY, 0);
        p.comeca(g, p.S);
    }

    void termina(GuiGraphics g) {
        p.termina();
        g.pose().popPose();
    }

    float mouseX() {
        Minecraft mc = Minecraft.getInstance();
        com.mojang.blaze3d.platform.Window w = mc.getWindow();
        return (float) (mc.mouseHandler.xpos() * w.getWidth() / w.getScreenWidth() / p.S) - OX;
    }

    float mouseY() {
        Minecraft mc = Minecraft.getInstance();
        com.mojang.blaze3d.platform.Window w = mc.getWindow();
        return (float) (mc.mouseHandler.ypos() * w.getHeight() / w.getScreenHeight() / p.S) - OY;
    }

    void toca(String nome, float db, float tom) {
        sons.toca(nome, db, tom, .03f, 0);
    }

    void toca(String nome, float db) {
        toca(nome, db, 1);
    }

    private void solta() {
        for (Pincel.Alvo a : new Pincel.Alvo[] {corpo, vulto, lados[0], lados[1]}) {
            if (a != null) {
                a.apaga();
            }
        }
        corpo = vulto = lados[0] = lados[1] = null;
        fotos.values().forEach(Pincel.Alvo::apaga);
        fotos.clear();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    // Frees the still figures of a page that is gone.
    void largaFotos() {
        fotos.values().forEach(Pincel.Alvo::apaga);
        fotos.clear();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    void fecha() {
        solta();
        if (poses != null) {
            poses.fecha();
            poses = null;
        }
        sons.fecha();
        campos.values().forEach(Quadro::fecha);
        campos.clear();
        ceus.values().forEach(Quadro::fecha);
        ceus.clear();
        p.fecha();
    }

    // ---------------------------------------------------------------- simple shapes

    void placa(float x, float y, float w, float h, int c, float a, float inc) {
        for (int j = 0; j < h; j++) {
            p.caixa(c, x + (h - j) * inc, y + j, w, 1, a);
        }
    }

    void placa(float x, float y, float w, float h, int c) {
        placa(x, y, w, h, c, 1, .3f);
    }

    // Letters with a shadow (som < 0 = none).
    void esc(String s, float x, float y, int c, float k, int al, float a, boolean n, int som) {
        if (som >= 0) {
            p.texto(s, x + p.passo(k), y + p.passo(k), som, k, al, a, n);
        }
        p.texto(s, x, y, c, k, al, a, n);
    }

    void esc(String s, float x, float y, int c) {
        esc(s, x, y, c, 3, -1, 1, false, -1);
    }

    // A big title round its middle.
    void titulo(String s, float x, float y, float k, int cor, int luz, int borda, float a) {
        if (a > .03f) {
            p.titulo(s, x - p.larg(s, k, true) / 2, y - 3.5f * p.passo(k), k, cor, luz, TINTA, borda, a);
        }
    }

    // The biggest size from k down to min in which it fits.
    float cabe(String s, float w, float k, float min) {
        while (k > min && p.larg(s, k, true) > w) {
            k--;
        }
        return k;
    }

    void cabeca(ResourceLocation pele, float x, float y, float s, float a) {
        float q = s / 24;
        p.imagem(pele, x, y, s, s, .125f, .125f, .25f, .25f, BRANCO, a);
        p.imagem(pele, x - q, y - q, s + q * 2, s + q * 2, .625f, .125f, .75f, .25f, BRANCO, a);
    }

    static int dente(int y, int l) {
        return Math.round((Palco.hash(y >> 2, l, 1) - .5f) * 3 + sen(y * .09 + l) * 2 + (Palco.hash(y >> 4, l, 2) > .8f ? 3 : 0));
    }

    static float corte(float y) {
        return 320 + (150 - y) * .24f;
    }

    // The ink crossing the screen: q 0 to .5 closes, .5 to 1 opens.
    void rasgo(float q) {
        float larg = x1 - x0 + 260;
        for (int y = y0; y < y1; y++) {
            float d = dente(y, 7) * 2 + (180 - y) * .5f, a = q < .5f ? x0 - 120 : mix(x0 - 120, x0 - 120 + larg, vai((q - .5f) * 2)),
                    b = q < .5f ? mix(x0 - 120, x0 - 120 + larg, vai(q * 2)) : x1 + 140;
            if (q < .5f) {
                p.caixa(TINTA, x0 - 1, y, b + d - x0 + 1, 1);
                p.caixa(PAPEL, b + d, y, 5, 1);
            } else {
                p.caixa(TINTA, a + d, y, x1 - a - d + 1, 1);
                p.caixa(PAPEL, a + d - 5, y, 5, 1);
            }
        }
    }

    void cobre(int c, float a) {
        p.caixa(c, x0, y0, x1 - x0, y1 - y0, a);
    }

    // ---------------------------------------------------------------- pictures made once

    private static final class Quadro {
        final NativeImage px;
        final DynamicTexture tex;
        final ResourceLocation id;

        Quadro(String nome, int w, int h) {
            px = new NativeImage(w, h, true);
            tex = new DynamicTexture(px);
            id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, com.starkinhon.battlegroundsmod.client.livro.Tela.unico("x1_" + nome));
            Minecraft.getInstance().getTextureManager().register(id, tex);
        }

        void p(int x, int y, int rgb) {
            px.setPixelRGBA(x, y, 0xFF000000 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
        }

        void fecha() {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    private static <K> Map<K, Quadro> guarda(int n) {
        return new LinkedHashMap<>(16, .75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, Quadro> e) {
                if (size() > n) {
                    e.getValue().fecha();
                    return true;
                }
                return false;
            }
        };
    }

    private final Map<Integer, Quadro> campos = guarda(8), ceus = guarda(4);
    // the kanji of the divine souls, 260 x 260 each, 5 in a row
    private static NativeImage kanji;

    static NativeImage kanji() {
        if (kanji == null) {
            try (var in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/ilhas/kanji.png"))) {
                kanji = NativeImage.read(in);
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("kanji.png", e);
                kanji = new NativeImage(1300, 780, true);
            }
        }
        return kanji;
    }

    // The colors of the two teams: their fields are always blue and red, whatever the soul.
    private static final int[][] RT = {Alma.rampa(214, .62f), Alma.rampa(2, .62f)};
    // the fields are the teams' (campos)
    boolean times;

    private int[] tons(int i, int n) {
        return times ? RT[n] : ficha(i).r();
    }

    // The field of a soul on its side (l = -1 left, 1 right).
    private ResourceLocation campo(int i, int l) {
        boolean time = times;
        return campos.computeIfAbsent(i * 4 + (time ? 2 : 0) + (l > 0 ? 1 : 0), k -> {
            Ficha f = ficha(i);
            int[] r = time ? RT[l > 0 ? 1 : 0] : f.r();
            Quadro q = new Quadro("campo" + k + "_" + p.hashCode(), GW, GH);
            int cx = l < 0 ? 176 : 464, cy = 132, kj = DIVINAS.indexOf(f.id), kx = l < 0 ? -6 : 386, ky = 6;
            int meio = mist(r[4], r[3], .65f);
            NativeImage letra = kj < 0 ? null : kanji();
            for (int y = 0; y < GH; y++) {
                for (int x = 0; x < GW; x++) {
                    float dx = x - cx, dy = y - cy, d = Mth.sqrt(dx * dx + dy * dy * 1.1025f);
                    int c = d < 74 ? r[4] : d < 142 ? meio : r[3];
                    float u = (x + y) / 7f, v = (x - y) / 7f, ru = (u - Math.round(u)) * 7, rv = (v - Math.round(v)) * 7, ra = lim((d - 60) / 190) * 3.1f + (y > 230 ? (y - 230) / 60f : 0);
                    if (ru * ru + rv * rv < ra * ra) {
                        c = r[2];
                    }
                    if (f.divina) {
                        float an = (float) Mth.atan2(dy, dx) * 26, fa = an - Mth.floor(an);
                        int st = Mth.floor(an);
                        float ini = 104 + Palco.hash(st, 7) * 80;
                        if (Palco.hash(st, 3) > .52f && d > ini && Math.abs(fa - .5f) < lim((d - ini) / 200) * .34f) {
                            c = Palco.hash(st, 5) > .5f ? r[1] : r[5];
                        }
                    }
                    if (letra != null && x >= kx && x < kx + 260 && y >= ky && y < ky + 260
                            && letra.getPixelRGBA(kj % 5 * 260 + x - kx, kj / 5 * 260 + y - ky) >>> 24 > 128) {
                        c = mist(c, r[6], .647f);
                    }
                    q.p(x, y, c);
                }
            }
            p.solta();
            q.tex.upload();
            return q;
        }).id;
    }

    private void linhas(ResourceLocation im, List<Pincel.Ponta> l) {
        p.imagens(im, l);
        l.clear();
    }

    private static void linha(List<Pincel.Ponta> l, float a, float b, int y, int ty) {
        // one row of a field: what is past its edges repeats the last pixel
        float v0 = (ty + .02f) / GH, v1 = (ty + .98f) / GH, u0 = a / GW, u1 = b / GW;
        l.add(new Pincel.Ponta(a, y, u0, v0, -1));
        l.add(new Pincel.Ponta(a, y + 1, u0, v1, -1));
        l.add(new Pincel.Ponta(b, y + 1, u1, v1, -1));
        l.add(new Pincel.Ponta(b, y, u1, v0, -1));
    }

    // One field over the whole window (the end screen).
    void campoInteiro(int i) {
        cobre(ficha(i).r()[3], 1);
        List<Pincel.Ponta> l = new ArrayList<>();
        for (int y = y0; y < y1; y++) {
            linha(l, 0, GW, y, Mth.clamp(y, 0, GH - 1));
        }
        linhas(campo(i, -1), l);
    }

    // The two fields with the ragged cut between them. de = the soul that is leaving a side (-1 = none), fr = how much of the
    // new one already covered it; abre 0 = closed in the middle, 1 = out of the window.
    void campos(int[] sel, int[] de, float[] fr, float abre, float q) {
        if (abre >= 1) {
            return;
        }
        float fora = abre * (x1 - 210);
        for (int l = -1; l < 2; l += 2) {
            int n = l < 0 ? 0 : 1;
            int[] r = tons(sel[n], n);
            ResourceLocation tex = campo(sel[n], l), velho = de[n] < 0 ? null : campo(de[n], l);
            int[] rv = de[n] < 0 ? r : tons(de[n], n);
            List<Pincel.Ponta> a = new ArrayList<>(), b = new ArrayList<>();
            // past the page: the plain color of the field
            for (int y = y0; y < y1; y++) {
                int c = Math.round(corte(y) + dente(y, l + 3) + l * (fora + q)), i0 = l < 0 ? x0 : Math.max(x0, c), i1 = l < 0 ? Math.min(x1, c) : x1;
                if (i1 <= i0) {
                    continue;
                }
                if (l < 0 && x0 < 0) {
                    p.caixa(rv[3], x0, y, Math.min(0, i1) - x0, 1);
                } else if (l > 0 && x1 > GW) {
                    int m = Math.max(GW, i0);
                    p.caixa(rv[3], m, y, x1 - m, 1);
                }
                int ty = Mth.clamp(y, 0, GH - 1);
                float g0 = Math.max(0, i0), g1 = Math.min(GW, i1);
                if (g1 <= g0) {
                    continue;
                }
                linha(velho == null ? a : b, g0, g1, y, ty);
                if (velho != null) {
                    float L = fr[n] * 430 + dente(y, 9) * 2;
                    float k = l < 0 ? Math.max(g0, g1 - L) : Math.min(g1, g0 + L);
                    if (l < 0 && k < g1) {
                        linha(a, k, g1, y, ty);
                    } else if (l > 0 && k > g0) {
                        linha(a, g0, k, y, ty);
                    }
                }
            }
            if (velho != null) {
                linhas(velho, b);
            }
            linhas(tex, a);
            for (int y = y0; y < y1; y++) {
                int c = Math.round(corte(y) + dente(y, l + 3) + l * (fora + q));
                if (velho != null) {
                    float k = c + l * (fr[n] * 430 + dente(y, 9) * 2);
                    if (k > x0 && k < x1) {
                        p.caixa(r[6], k - 2, y, 4, 1);
                    }
                }
                int w = 4 + Math.round(Palco.hash(y >> 1, l, 4) * 2) + (Palco.hash(y >> 3, l, 6) > .72f ? 3 : 0);
                p.caixa(TINTA, l < 0 ? c - w : c, y, w, 1);
            }
        }
    }

    // A slice of the page between two slanted edges, with the field of a soul round cx: e and f give the edges of each row, dy is
    // how far it still is from its place.
    void fatia(int i, float cx, float dy, java.util.function.IntToDoubleFunction e, java.util.function.IntToDoubleFunction f) {
        ResourceLocation tex = campo(i, 1);
        int[] r = ficha(i).r();
        List<Pincel.Ponta> l = new ArrayList<>();
        for (int y = y0; y < y1; y++) {
            float a = Math.max(x0, (float) e.applyAsDouble(y)), b = Math.min(x1, (float) f.applyAsDouble(y)), Y = Math.round(y + dy);
            if (b <= a || Y < y0 || Y >= y1) {
                continue;
            }
            p.caixa(r[3], a, Y, b - a, 1);
            int ty = Mth.clamp(y, 0, GH - 1);
            float d = 464 - cx, m0 = Math.max(a, -d), m1 = Math.min(b, GW - d), v0 = (ty + .02f) / GH, v1 = (ty + .98f) / GH;
            if (m1 > m0) {
                l.add(new Pincel.Ponta(m0, Y, (m0 + d) / GW, v0, -1));
                l.add(new Pincel.Ponta(m0, Y + 1, (m0 + d) / GW, v1, -1));
                l.add(new Pincel.Ponta(m1, Y + 1, (m1 + d) / GW, v1, -1));
                l.add(new Pincel.Ponta(m1, Y, (m1 + d) / GW, v0, -1));
            }
        }
        linhas(tex, l);
    }

    // One side of the cut darkened.
    void apaga(int n, float a) {
        if (a <= .01f) {
            return;
        }
        for (int y = y0; y < y1; y++) {
            int b = Math.round(corte(y) + dente(y, n == 1 ? 4 : 2));
            if (n == 1) {
                p.caixa(TINTA, b, y, x1 - b, 1, a);
            } else {
                p.caixa(TINTA, x0, y, b - x0, 1, a);
            }
        }
    }

    // The sky of an arena, in flat bands of the color of whoever lives there.
    void ceu(int i, float dx) {
        Quadro q = ceus.computeIfAbsent(i, k -> {
            int[] r = ficha(i).r();
            Quadro o = new Quadro("ceu" + k + "_" + p.hashCode(), 320, 180);
            for (int y = 0; y < 180; y++) {
                for (int x = 0; x < 320; x++) {
                    float l = Math.max(0, 1 - (float) Math.hypot((x - 160) / 190f, (y - 92) / 110f)), h = 1.1f + y / 180f * 1.2f + l * l * 2.6f + ((x * 2 + y * 3 & 3) / 3f - .5f) * .2f;
                    int n = Math.min(5, (int) h);
                    o.p(x, y, mist(r[n], r[n + 1], Math.round((h - n) * 5) / 5f));
                }
            }
            p.solta();
            o.tex.upload();
            return o;
        });
        int[] r = ficha(i).r();
        cobre(r[1], 1);
        // a little bigger than the page, so it reaches the edges of the window
        float k = Math.max(1, Math.max((x1 - x0) / (float) GW, (y1 - y0) / (float) GH)), w = GW * k, h = GH * k;
        p.imagem(q.id, GW / 2f - w / 2 + dx, GH / 2f - h / 2, w, h, 1);
    }

    // The arena in miniature, with the feet of whoever is on it at (x, y).
    void ilha(int i, float x, float y, float k, boolean frente) {
        float w = 780 * k, h = 690 * k;
        p.imagem(Poses.ilha(ficha(i).id, frente), x - w / 2, y - h * 400 / 690, w, h, 1);
    }

    void mini(int i, float x, float y, float w, float h) {
        int m = ficha(i).mini;
        float u = m % 8 / 8f, v = m / 8 / 5f;
        p.imagem(Poses.lisa("mini"), x - w / 2, y - h / 2, w, h, u, v, u + 1 / 8f, v + 1 / 5f, BRANCO, 1);
    }

    // ---------------------------------------------------------------- the letters drawn by hand (V, S, X, K, O, 1 to 5)

    private static final Map<Character, float[][]> LETRA = Map.ofEntries(
            Map.entry('V', pol(0, 0, 17, 0, 25, 34, 33, 0, 50, 0, 34, 58, 17, 58)),
            Map.entry('S', pol(13, 0, 52, 0, 48, 15, 21, 15, 18, 23, 41, 23, 46, 30, 39, 58, -2, 58, 2, 43, 24, 43, 27, 36, 5, 36, 0, 29, 7, 6)),
            Map.entry('X', pol(0, 0, 17, 0, 25, 17, 33, 0, 50, 0, 35, 28, 50, 58, 33, 58, 25, 40, 17, 58, 0, 58, 15, 28)),
            Map.entry('K', pol(0, 0, 16, 0, 16, 21, 31, 0, 50, 0, 31, 27, 51, 58, 32, 58, 16, 34, 16, 58, 0, 58)),
            Map.entry('O', pol(11, 0, 40, 0, 51, 11, 51, 47, 40, 58, 11, 58, 0, 47, 0, 11, 11, 0, 17, 15, 17, 43, 34, 43, 34, 15, 17, 15)),
            Map.entry('.', pol(18, 42, 34, 42, 34, 58, 18, 58)),
            Map.entry('2', pol(10, 0, 40, 0, 50, 9, 50, 27, 22, 44, 50, 44, 50, 58, 0, 58, 0, 42, 32, 22, 32, 14, 18, 14, 18, 21, 0, 21, 0, 9)),
            Map.entry('3', pol(4, 0, 40, 0, 49, 8, 49, 23, 43, 29, 50, 35, 50, 49, 40, 58, 2, 58, 2, 44, 31, 44, 31, 35, 14, 35, 14, 23, 31, 23, 31, 14, 4, 14)),
            Map.entry('1', pol(9, 0, 28, 0, 28, 44, 37, 44, 37, 58, 1, 58, 1, 44, 11, 44, 11, 16, 0, 21, 0, 7)),
            Map.entry('4', pol(24, 0, 42, 0, 42, 33, 51, 33, 51, 46, 42, 46, 42, 58, 26, 58, 26, 46, 0, 46, 0, 33)),
            Map.entry('5', pol(2, 0, 47, 0, 47, 14, 18, 14, 18, 21, 39, 21, 50, 30, 50, 48, 39, 58, 0, 58, 0, 44, 32, 44, 32, 34, 2, 34)));

    private static float[][] pol(int... v) {
        float[][] o = new float[v.length / 2][];
        for (int i = 0; i < o.length; i++) {
            o[i] = new float[] {v[i * 2], v[i * 2 + 1]};
        }
        return o;
    }

    // rows of a letter: tone (0 light, 1 dark, 2 ink, 3 outline), x, y, width
    private record Feita(int w, int h, int[][] l) {
    }

    private static final Map<String, Feita> FEITAS = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Feita> e) {
            return size() > 60;
        }
    };

    private static Feita faz(char c, float k) {
        float[][] P = LETRA.get(c);
        int m = 6, w = Mth.ceil(56 * k) + m * 2, h = Mth.ceil(58 * k) + m * 2, r1 = k > .7f ? 3 : 2, r2 = r1 + (k > .7f ? 2 : 1);
        boolean[] d = new boolean[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float X = x - m - 2 * k + .5f, Y = y - m + .5f;
                boolean in = false;
                for (int i = 0, j = P.length - 1; i < P.length; j = i++) {
                    float a = P[i][0] * k, b = P[i][1] * k, e = P[j][0] * k, f = P[j][1] * k;
                    if (b > Y != f > Y && X < (e - a) * (Y - b) / (f - b) + a) {
                        in = !in;
                    }
                }
                d[y * w + x] = in;
            }
        }
        List<int[]> l = new ArrayList<>();
        for (int y = 0; y < h; y++) {
            int[] corre = null;
            for (int x = 0; x < w; x++) {
                float q = 99;
                if (d[y * w + x]) {
                    q = 0;
                } else {
                    for (int b = -r2; b <= r2; b++) {
                        for (int a = -r2; a <= r2; a++) {
                            if (y + b >= 0 && y + b < h && x + a >= 0 && x + a < w && d[(y + b) * w + x + a]) {
                                q = Math.min(q, Mth.sqrt(a * a + b * b));
                            }
                        }
                    }
                }
                int tom = q > r2 + .3f ? -1 : q == 0 ? y - m < 29 * k - (x - m) * .12f ? 0 : 1 : q <= r1 + .3f ? 2 : 3;
                if (corre != null && corre[0] == tom) {
                    corre[3]++;
                } else {
                    corre = tom < 0 ? null : new int[] {tom, x, y, 1};
                    if (corre != null) {
                        l.add(corre);
                    }
                }
            }
        }
        return new Feita(w, h, l.toArray(new int[0][]));
    }

    void letrao(char c, float x, float y, float k, int cor, int luz, int clara, float a) {
        if (k <= 0 || a <= 0) {
            return;
        }
        float q = Math.round(k * 50) / 50f;
        Feita f = FEITAS.computeIfAbsent(c + "" + q, z -> faz(c, q));
        int[] cs = {luz, cor, TINTA, clara};
        float X = Math.round(x - f.w / 2f), Y = Math.round(y - f.h / 2f);
        for (int[] l : f.l) {
            p.solto(cs[l[0]], X + l[1], Y + l[2], l[3], 1, a);
        }
    }

    // ---------------------------------------------------------------- the fighters

    static final Poses.P JAB = Poses.pose("raiz -8 0 0, t -6 -34 0, c 4 28 0, be 1 22.5 15, bd -5 19 3, pd -3 .4 -6, pe 3 .4 5"),
            SOLTA = Poses.pose("raiz -14 0 0, t -12 30 0, c 8 -24 0, bd -1 22.5 15, be 6 17 -4, pd -3 1 -8, pe 3 .4 7");
    // the picture each figure is painted on, and where its feet stand in it
    private static final float QW = 460, QH = 440, QB = 370;

    // How a figure is shown: a = opacity, tinta = how much of it is covered in the color cor, coisa and rosto = Poses.boneco,
    // golpe = going into a blow, fx = with what stands around it, bt = ms since it arrived.
    static final class Modo {
        float a = 1, tinta, coisa, rosto, golpe, bt = 9999;
        int cor = TINTA, contorno = 2, corContorno = TINTA;
        // how thick the outline is, in units
        float fio = 4f / 3;
        boolean fx = true, atras = true;

        Modo a(float v) {
            a = v;
            return this;
        }

        Modo tinta(float v) {
            tinta = v;
            return this;
        }

        Modo golpe(float v) {
            golpe = v;
            return this;
        }

        Modo bt(float v) {
            bt = v;
            return this;
        }

        // What stands behind it (temple, portals, soldiers) was already painted, under everybody.
        Modo semAtras() {
            atras = false;
            return this;
        }

        Modo semFx() {
            fx = false;
            return this;
        }
    }

    // Side n's fighter (the right one never turns its back), feet at (x, y). q null = the pose of the Livro das Almas.
    float[] lutador(ResourceLocation pele, boolean slim, String id, String livro, int[] r, int n, float x, float y, float esc, float yaw, Poses.P q, Modo m) {
        float[] maos = new float[4];
        if (m.a <= 0) {
            return maos;
        }
        if (corpo == null) {
            corpo = p.novo((int) QW, (int) QH);
            vulto = p.novo((int) QW, (int) QH);
        }
        Poses.P pose = q != null && n == 1 ? q.comGiro(Math.min(0, Math.max(q.giro(), -42 - yaw))) : q;
        Runnable faz;
        if (pose != null) {
            faz = () -> System.arraycopy(Poses.boneco(p, id, pele, slim, QW / 2, QB, esc, yaw, pose, m.coisa, m.rosto), 0, maos, 0, 4);
        } else {
            List<Boneco.Face> fs = Boneco.faces(slim, QW / 2, QB, esc, yaw, Boneco.pose(livro), .5f + .5f * sen(t / 620 + n));
            faz = () -> Boneco.desenha(p, pele, fs);
        }
        p.pinta(corpo, faz);
        p.pinta(vulto, () -> {
            p.alvo(corpo, 0, 0, QW, QH, 0, 0, QW, QH, BRANCO, 1);
            p.chapa(BRANCO, QW, QH);
        });
        float X = Math.round((x - QW / 2) * p.S) / (float) p.S, Y = Math.round((y - QB) * p.S) / (float) p.S, b = m.fio;
        if (m.contorno > 0) {
            if (m.contorno > 1) {
                p.alvo(vulto, 0, 0, QW, QH, X + (n == 1 ? 5 : -5), Y + 2, QW, QH, r[1], m.a);
            }
            for (int i = 0; i < 8; i++) {
                float an = i * Mth.HALF_PI / 2;
                p.alvo(vulto, 0, 0, QW, QH, X + Mth.cos(an) * b, Y + Mth.sin(an) * b, QW, QH, m.corContorno, m.a);
            }
        }
        p.alvo(corpo, 0, 0, QW, QH, X, Y, QW, QH, BRANCO, m.a);
        if (m.tinta > 0) {
            p.alvo(vulto, 0, 0, QW, QH, X, Y, QW, QH, m.cor, m.a * Math.min(1, m.tinta));
        }
        for (int i = 0; i < 4; i += 2) {
            maos[i] += x - QW / 2;
            maos[i + 1] += y - QB;
        }
        return maos;
    }

    // A soul standing: the divine ones in their own pose, with what comes with it; the others as in the Livro das Almas.
    // Only what stands behind a soul, for whoever has others at its side: the temple goes under all of them (Stark 2026-12-29).
    void atras(int i, float x, float y, float esc, float bt) {
        Ficha f = ficha(i);
        if (Poses.tem(f.id)) {
            if (poses == null) {
                poses = new Poses(p);
            }
            poses.atras(f.id, f.r(), x, y, esc, lim(bt / 500), t);
        }
    }

    void parado(int i, int n, float x, float y, float esc, float yaw, Modo m) {
        Ficha f = ficha(i);
        float w = sen(t / 520 + n * 1.9), q = m.golpe;
        Poses.P golpe = n == 1 ? JAB : SOLTA;
        if (!Poses.tem(f.id)) {
            lutador(f.pele, f.slim, f.id, f.alma.pose(), f.r(), n, x, y, esc, yaw, q > 0 ? Poses.mistura(Poses.GUARDA.respira(w), golpe, q) : null, m);
            return;
        }
        if (poses == null) {
            poses = new Poses(p);
        }
        float fx = m.fx ? lim(m.bt / 500) * (1 - lim(q * 2)) * (1 - lim(m.tinta)) * m.a : 0;
        if (m.atras) {
            poses.atras(f.id, f.r(), x, y, esc, fx, t);
        }
        m.coisa = lim(m.bt / 300) * (1 - q);
        m.rosto = f.id.equals("jinwoo") ? 1 : m.coisa;
        float[] maos = lutador(f.pele, f.slim, f.id, "", f.r(), n, x, y, esc, yaw, Poses.mistura(Poses.poseDe(f.id, t, m.bt, 0), golpe, q), m);
        poses.frente(f.id, f.r(), x, y, esc, fx, maos, t);
    }

    // The shape of somebody who has not picked yet.
    void ninguem(ResourceLocation pele, boolean slim, int n, float x, float y, float esc, float yaw) {
        Modo m = new Modo();
        m.tinta = 1;
        m.cor = 0x221A1E;
        m.contorno = 0;
        lutador(pele, slim, "", "", null, n, x, y, esc, yaw, Poses.CALMO, m);
    }

    // What r paints shows only on side n of the cut.
    void lado(int n, Runnable r) {
        entre(n, r, y -> n == 0 ? -100 : corte(y), y -> n == 0 ? corte(y) : GW + 100);
    }

    private interface Borda {
        float x(float y);
    }

    // The same between two straight slanted edges, given at the top and at the bottom of the page.
    void entre(float a0, float a1, float b0, float b1, Runnable r) {
        entre(0, r, y -> mix(a0, a1, y / GH), y -> mix(b0, b1, y / GH));
    }

    private void entre(int n, Runnable r, Borda de, Borda ate) {
        int w = GW + 200, h = GH + 40;
        if (lados[n] == null) {
            lados[n] = p.novo(w, h);
        }
        p.pinta(lados[n], () -> {
            p.ps.translate(100, 20, 0);
            r.run();
        });
        float a = -20, b = GH + 20;
        List<Pincel.Ponta> q = new ArrayList<>();
        // in rows, so the picture never bends along the cut
        for (float y = a; y < b; y += 4) {
            float e = Math.max(-100, de.x(y)), f = Math.min(GW + 100, ate.x(y)), e1 = Math.max(-100, de.x(y + 4)), f1 = Math.min(GW + 100, ate.x(y + 4));
            if (f <= e && f1 <= e1) {
                continue;
            }
            q.add(new Pincel.Ponta(e, y, (e + 100) / w, (y + 20) / h, -1));
            q.add(new Pincel.Ponta(e1, y + 4, (e1 + 100) / w, (y + 24) / h, -1));
            q.add(new Pincel.Ponta(f1, y + 4, (f1 + 100) / w, (y + 24) / h, -1));
            q.add(new Pincel.Ponta(f, y, (f + 100) / w, (y + 20) / h, -1));
        }
        p.pedacos(lados[n], q);
    }

    // ---------------------------------------------------------------- the button

    // The X1's band: Gojo against Sukuna, wherever the button is (pause menu, title). z = how much the mouse is on it.
    void faixa(float x, float y, float w, float h, boolean hv) {
        Ficha f = ficha(indice("gojo")), g = ficha(indice("sukuna"));
        int[] A = f.r(), B = g.r();
        float cw = x + w / 2, k = h / 48f;
        p.caixa(hv ? PAPEL : TINTA, x - 2, y - 2, w + 4, h + 4);
        for (int j = 0; j < h; j++) {
            float m = Math.round(cw + (h / 2 - j) * .5f + dente(j + 40, 2) * .6f);
            boolean alto = j < h * .5f;
            p.caixa(alto ? A[4] : A[3], x, y + j, m - x, 1);
            p.caixa(alto ? B[4] : B[3], m, y + j, x + w - m, 1);
            if (j % 2 == 1 && j > h * .45f) {
                for (float X = x + j * 3 % 6; X < x + w - 1; X += 6) {
                    p.caixa(X < m ? A[2] : B[2], X, y + j, 2, 1);
                }
            }
            p.caixa(TINTA, m - 2, y + j, 4, 1);
        }
        float q = sen(t / 300) * 1.2f + (hv ? 5 : 0), c = 36 * k;
        p.corta(x, y, x + w, y + h);
        cabeca(f.pele, x + 10 + q, y + h - 31 * k, c, 1);
        cabeca(g.pele, x + w - 10 - c - q, y + h - 31 * k, c, 1);
        p.livre();
        int ouro = mist(PAPEL, OURO, .55f);
        letrao('X', cw - 14 * k, y + h / 2, .55f * k, ouro, BRANCO, TINTA, 1);
        letrao('1', cw + 17 * k, y + h / 2, .55f * k, ouro, BRANCO, TINTA, 1);
        float b = t % 2800 / 2800 * 5;
        if (b < 1) {
            for (int j = 0; j < h; j++) {
                float X = x + b * (w + 30) - 14 + (h - j) * .3f, e0 = Math.max(x, X), e1 = Math.min(x + w, X + 8);
                if (e1 > e0) {
                    p.caixa(BRANCO, e0, y + j, e1 - e0, 1, .35f);
                }
            }
        }
    }
}
