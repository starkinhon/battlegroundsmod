// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.ui.UiIcons;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

// What the third part of the interface of 2026-12-31 shares (preview geral.js, approved by Stark): the mod's own places in
// few colors behind the screens, figures standing and walking, prizes, arrows and strokes of the brush.
final class Cena {
    static final int[] DB = Alma.rampa(36, .8f), NR = Alma.rampa(205, .66f), JJ = Alma.rampa(276, .62f), FIM = Alma.rampa(4, .72f);
    final X1Arte a;
    final Pincel p;

    Cena(X1Arte a) {
        this.a = a;
        p = a.p;
    }

    static int[] rampa(String uni) {
        return switch (uni) {
            case "naruto" -> NR;
            case "jujutsu" -> JJ;
            case "fim" -> FIM;
            default -> DB;
        };
    }

    // ---------------------------------------------------------------- the place behind

    private static ResourceLocation lugar(String k) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/cena/" + k + ".png");
    }

    // A place over the whole window, z times bigger than it needs and dx units aside.
    void fundo(String k, float z, float dx, float alfa) {
        float w = Math.max(a.x1 - a.x0, (a.y1 - a.y0) * 16 / 9f) * z, h = w * 9 / 16f;
        p.imagem(lugar(k), GW / 2f - w / 2 + dx, GH / 2f - h / 2, w, h, alfa);
    }

    // The same covering what was there from left to right, q 0 to 1, in strips.
    void cortina(String k, float q) {
        float w = Math.max(a.x1 - a.x0, (a.y1 - a.y0) * 16 / 9f), h = w * 9 / 16f, x = GW / 2f - w / 2, y = GH / 2f - h / 2;
        List<Pincel.Ponta> l = new ArrayList<>();
        for (int j = 0; j < 60; j++) {
            float u = lim(q * 1.5f - j / 60f * .5f), v0 = j / 60f, v1 = (j + 1) / 60f;
            if (u > 0) {
                l.add(new Pincel.Ponta(x, y + h * v0, 0, v0, -1));
                l.add(new Pincel.Ponta(x, y + h * v1, 0, v1, -1));
                l.add(new Pincel.Ponta(x + w * u, y + h * v1, u, v1, -1));
                l.add(new Pincel.Ponta(x + w * u, y + h * v0, u, v0, -1));
            }
        }
        p.imagens(lugar(k), l);
    }

    // One color fading from the top to the bottom.
    void grad(float y0, float y1, int c, float a0, float a1) {
        int c0 = Pincel.cor(c, a0), c1 = Pincel.cor(c, a1);
        p.quatro(new float[] {a.x0, y0, a.x0, y1, a.x1, y1, a.x1, y0}, c0, c1, c1, c0);
    }

    // ---------------------------------------------------------------- figures

    private static float[][] calmo() {
        return Poses.CALMO.v().clone();
    }

    // The arms and legs trade places and the body rises in the middle of each step.
    static Poses.P andando(float t) {
        float s = sen(t / 95), c = Math.abs(Mth.cos(t / 95));
        float[][] v = calmo();
        v[1] = new float[] {0, c * .7f - .3f, 0};
        v[2] = new float[] {5, s * 5, 0};
        v[3] = new float[] {2, -s * 4, 0};
        v[4] = new float[] {-7, 13.4f, 1 - s * 5};
        v[5] = new float[] {7, 13.4f, 1 + s * 5};
        v[6] = new float[] {-2.2f, Math.max(0, s) * 1.8f, s * 4.6f};
        v[7] = new float[] {2.2f, Math.max(0, -s) * 1.8f, -s * 4.6f};
        return new Poses.P(v);
    }

    // Somebody talking: the hands and the head go with the words.
    static Poses.P falando(float t, float q) {
        float s = sen(t / 260), r = sen(t / 410 + 1);
        float[][] v = calmo();
        v[2] = new float[] {2, -8 + r * 2 * q, 0};
        v[3] = new float[] {3 + s * 3 * q, 8 + r * 4 * q, 0};
        v[4] = new float[] {-8.6f, 17 + s * 2.6f * q, 6 + r * 1.6f * q};
        v[5] = new float[] {8, 14 + r * 1.4f * q, 3.4f + s * 1.2f * q};
        return new Poses.P(v);
    }

    // CALMO with another trunk and head.
    static Poses.P calmo(float[] tronco, float[] cabeca) {
        return Poses.CALMO.com(tronco, cabeca);
    }

    // Outlined in one color.
    static X1Arte.Modo modo(float fio, int cor) {
        X1Arte.Modo m = new X1Arte.Modo();
        m.contorno = 1;
        m.fio = fio;
        m.corContorno = cor;
        return m;
    }

    // Somebody with the feet at (x, y).
    void gente(Dono d, float x, float y, float esc, float yaw, Poses.P q, X1Arte.Modo m) {
        a.lutador(d.pele(), d.slim(), d.id(), "", d.r(), 0, x, y, esc, yaw, q, m);
    }

    // A figure that stands still, painted once: walls full of them cost one picture each.
    void foto(String chave, Dono d, float x, float y, float esc, float yaw, Supplier<Poses.P> q, X1Arte.Modo m, float alfa, float z) {
        if (alfa <= .01f) {
            return;
        }
        int w = Math.max(8, Mth.ceil(esc * 30)), h = Math.max(8, Mth.ceil(esc * 40));
        Pincel.Alvo o = a.fotos.computeIfAbsent(d.id() + d.ficha() + chave + esc, k -> {
            Pincel.Alvo n = p.novo(w, h);
            p.pinta(n, () -> gente(d, w / 2f, h - 3, esc, yaw, q.get(), m));
            return n;
        });
        p.alvo(o, 0, 0, w, h, x - w * z / 2, y - (h - 3) * z, w * z, h * z, BRANCO, alfa);
    }

    // ---------------------------------------------------------------- signs

    // A pixel arrow: d 0 = ahead, clockwise in eighths.
    void seta(float x, float y, int d, int c, float t) {
        float g = d * Mth.PI / 4;
        for (int k = -5; k <= 5; k++) {
            p.caixa(c, x + sen(g) * k * t - t * .5f, y - Mth.cos(g) * k * t - t * .5f, 2 * t, 2 * t);
        }
        for (int l = -1; l < 2; l += 2) {
            for (int k = 0; k < 5; k++) {
                float b = g + l * 2.45f;
                p.caixa(c, x + (sen(g) * 5 + sen(b) * k) * t - t * .5f, y + (-Mth.cos(g) * 5 - Mth.cos(b) * k) * t - t * .5f, 2 * t, 2 * t);
            }
        }
    }

    static String direcao(int d) {
        return I18n.get("screen.soulsbattlegrounds.diario.dir." + d);
    }

    // A stroke of the brush, thin and broken at its ends.
    void pincel(float x, float y, int w, int c, float h, int l) {
        for (int k = 0; k < w; k++) {
            float u = k / (float) Math.max(1, w), e = sen(Math.min(1, u * 8) * Mth.HALF_PI) * sen(Math.min(1, (1 - u) * 5) * Mth.HALF_PI);
            if (e < .5f && Palco.hash(k, l) > e + .3f) {
                continue;
            }
            p.caixa(c, x + k, y - h * e / 2 + dente(k, l) * .2f, 1, Math.max(1, h * e));
        }
    }

    void visto(float x, float y, int c) {
        for (int k = 0; k < 4; k++) {
            p.caixa(c, x + k, y + 3 + k, 2, 2);
        }
        for (int k = 0; k < 7; k++) {
            p.caixa(c, x + 4 + k, y + 5 - k, 2, 2);
        }
    }

    private static final String[] TRANCA = {".###.", "#...#", "#...#", "#####", "##.##", "#####"};

    void cadeado(float x, float y, int c) {
        for (int j = 0; j < 6; j++) {
            for (int i = 0; i < 5; i++) {
                if (TRANCA[j].charAt(i) == '#') {
                    p.caixa(c, x + i - 2, y + j - 3, 1, 1);
                }
            }
        }
    }

    // ---------------------------------------------------------------- prizes

    // One of the game's items, t units big.
    void item(ItemStack s, float x, float y, float t) {
        if (s.isEmpty()) {
            return;
        }
        p.solta();
        var o = a.g.pose();
        o.pushPose();
        o.translate(Math.round(x), Math.round(y), 0);
        o.scale(t / 16, t / 16, t / 16);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        a.g.renderItem(s, 0, 0);
        a.g.flush();
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
        o.popPose();
    }

    // A prize of the missions: the item itself, or a flame of its color for power, techniques and what is not an item.
    void premio(String id, ItemStack s, int n, float x, float y, float t, int[] r) {
        if (UiIcons.special(id) || s.isEmpty()) {
            int[] q = switch (id) {
                case UiIcons.MARCA -> Folha.SANGUE;
                case UiIcons.VOO -> NR;
                case UiIcons.RARO -> Folha.ROXO;
                default -> r;
            };
            Traco.fogo(p::caixa, x + t / 2, y + t - 1, t * .36f, t * .8f, q, a.t * .6f + x * 9, 1);
        } else {
            item(s, x, y, t);
        }
        if (n > 1) {
            a.esc(String.valueOf(n), x + t + 1, y + t - 6, X1Arte.PAPEL, 3, 1, 1, false, TINTA);
        }
    }

    static int entre(int[] r, int i, int j, float t) {
        return mist(r[i], r[j], t);
    }
}
