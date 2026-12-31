// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.Map;

import com.starkinhon.battlegroundsmod.client.livro.Palco;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// Pieces of the fight's HUD (preview hud.js, approved by Stark 2026-12-31) that other screens show too: the little drawings,
// the slanted bar, and life and food, either Minecraft's own or the bars of the "HUD RPG" option.
final class HudArte {
    private static final Map<String, String[]> DES = Map.of(
            "inv", new String[] {".#...#...", ".##..##..", ".###.###.", ".########", ".########", ".###.###.", ".##..##..", ".#...#..."},
            "forte", new String[] {"#...#...#", ".#..#..#.", "..#####..", "..#####..", "########.", "..#####..", "..#####..", ".#..#..#.", "#...#...#"},
            "barra", new String[] {"####.....", ".........", "..######.", "..######.", ".........", "#####....", ".........", "...######", "........."},
            "fome", new String[] {"...###.", "..#####", "..#####", "..####.", ".###...", "##.....", "#......"},
            "escudo", new String[] {"#######", "#######", "#######", ".#####.", "..###..", "...#..."},
            "cadeado", new String[] {"..#####..", ".##...##.", ".##...##.", "#########", "#########", "####.####", "####.####", "#########", "#########"});

    private HudArte() {
    }

    static void des(X1Arte a, String n, float x, float y, int c, float al) {
        des(a, DES.get(n), x, y, c, al);
    }

    // Runs of # as boxes.
    static void des(X1Arte a, String[] d, float x, float y, int c, float al) {
        for (int j = 0; j < d.length; j++) {
            String l = d[j];
            for (int i = 0; i < l.length(); i++) {
                if (l.charAt(i) == '#') {
                    int k = i;
                    while (k < l.length() && l.charAt(k) == '#') {
                        k++;
                    }
                    a.p.caixa(c, Math.round(x) + i, Math.round(y) + j, k - i, 1, al);
                    i = k;
                }
            }
        }
    }

    // A slanted bar: ink under it, what has just left it (r), and its color in three bands. c = dark, middle, light.
    static void barra(X1Arte a, float x, float y, float w, float h, float v, float r, int[] c, float inc, boolean vira) {
        a.placa(x - 2, y - 2, w + 4, h + 4, TINTA, 1, inc);
        a.placa(x, y, w, h, 0x382A30, 1, inc);
        float q = Math.round(w * lim(v)), R = Math.round(w * lim(r));
        if (r > v) {
            a.placa(vira ? x + w - R : x, y, R, h, PAPEL, .9f, inc);
        }
        if (v > 0) {
            float X = vira ? x + w - q : x;
            int cima = Math.max(1, Math.round(h * .3f)), pe = Math.max(1, Math.round(h * .25f));
            for (int k = 0; k < h; k++) {
                a.p.caixa(k >= h - pe ? c[0] : k < cima ? c[2] : c[1], X + (h - k) * inc, y + k, q, 1);
            }
        }
    }

    // What the body is like. From 0 to 1 but for vida, vt (the life it had a moment ago) and max; pancada = ms since the last
    // hit; px, py = how much the hit shakes it; fome under 0 = no food bar.
    record Corpo(float vida, float vt, float max, float absorve, float fome, float armadura, float ar, float pancada, float px, float py) {
    }

    static void rpg(X1Arte a, float hx, float y, Corpo v, int tom) {
        float vf = v.vida / v.max, p = .5f + .5f * sen(a.t / 130), px = v.px, py = v.py;
        int[] cv = vf < .25f ? new int[] {0x96141E, mist(0xEC2830, BRANCO, p * .35f), 0xFF968C}
                : tom == 1 ? new int[] {0x4E5A10, 0x93A021, 0xD3DC6A} : tom == 2 ? new int[] {0x18121A, 0x3E343E, 0x7C6E7C} : new int[] {0xA41A26, 0xE83038, 0xFF8478};
        barra(a, hx + px, y + py, 86, 8, vf, v.vt / v.max, cv, .5f, false);
        if (v.absorve > 0) {
            a.placa(hx + px, y + py + 6, Math.round(86 * lim(v.absorve)), 2, 0xFFCE48, 1, .5f);
        }
        if (v.fome >= 0) {
            barra(a, hx + 96, y, 86, 8, v.fome, 0, new int[] {0x8C4E22, 0xD6883C, 0xFAC474}, .5f, true);
        }
        if (v.armadura > 0) {
            a.placa(hx + 4 + px, y - 5 + py, Math.round(88 * v.armadura) + 2, 4, TINTA, 1, .5f);
            a.placa(hx + 5 + px, y - 4 + py, Math.round(86 * v.armadura), 2, 0xB2C4D8, 1, .5f);
        }
        if (v.ar < 1) {
            a.placa(hx + 97, y - 5, 88, 4, TINTA, 1, .5f);
            a.placa(hx + 98 + 86 * (1 - v.ar), y - 4, 86 * v.ar, 2, 0x5CBEFF, 1, .5f);
        }
        String t = String.valueOf(Mth.ceil(v.vida));
        a.esc(t, hx + 7 + px, y + .6f + py, PAPEL, 3, -1, 1, false, TINTA);
        a.esc("/" + Mth.ceil(v.max), hx + 8 + px + a.p.larg(t), y + .6f + py, 0xFFC4BC, 3, -1, 1, false, 0x6E101A);
        if (v.fome >= 0) {
            des(a, "fome", hx + 172, y, TINTA, 1);
            des(a, "fome", hx + 171, y - 1, 0xFFE8BE, 1);
        }
    }

    private static void mc(GuiGraphics g, String n, float x, float y) {
        g.blitSprite(ResourceLocation.withDefaultNamespace("hud/" + n), Math.round(x), Math.round(y), 9, 9);
    }

    // Minecraft's own, for the picture of the option (in the game the game draws them).
    static void minecraft(X1Arte a, GuiGraphics g, float hx, float y, Corpo v) {
        a.p.solta();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        boolean pisca = v.pancada < 600 && (int) (v.pancada / 100) % 2 == 0;
        int m = Mth.ceil(v.vida / v.max * 20), mt = Mth.ceil(v.vt / v.max * 20), f = Math.round(v.fome * 20), r = Math.round(v.armadura * 20);
        String b = pisca ? "_blinking" : "";
        for (int i = 0; i < 10; i++) {
            float x = hx + i * 8, X = hx + 173 - i * 8, yy = y + (m <= 4 ? Math.round(Palco.hash(i, (int) (a.t / 50))) : 0);
            mc(g, "heart/container" + b, x, yy);
            if (pisca && mt > i * 2) {
                mc(g, mt > i * 2 + 1 ? "heart/full_blinking" : "heart/half_blinking", x, yy);
            }
            if (m > i * 2) {
                mc(g, m > i * 2 + 1 ? "heart/full" : "heart/half", x, yy);
            }
            mc(g, "food_empty", X, y);
            if (f > i * 2) {
                mc(g, f > i * 2 + 1 ? "food_full" : "food_half", X, y);
            }
            if (v.armadura > 0) {
                mc(g, r > i * 2 + 1 ? "armor_full" : r > i * 2 ? "armor_half" : "armor_empty", x, y - 10);
            }
        }
        a.esc(Mth.ceil(v.vida) + "/" + Mth.ceil(v.max), hx - 3, y + 1, 0xFF5555, 3, 1, 1, false, 0x3F1515);
    }
}
