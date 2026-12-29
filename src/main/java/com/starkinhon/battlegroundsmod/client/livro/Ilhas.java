// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

// The floating islands of the Livro dos Desafios (Stark 2026-12-27): each arena in miniature, made of its own blocks, as a
// ready picture (textures/gui/ilhas, never built on the screen). A picture is read and prepared off the render thread and
// only uploaded here, so walking the trail does not stutter; the ones not seen for a while are let go.
public final class Ilhas {
    // The picture's size and where the figure's feet go on it, in its own pixels (3 of them are one unit at scale 1).
    public static final int W = 780, H = 690, FX = 390, FY = 400;
    // The sheet with all of them small: 8 columns.
    public static final int MW = 130, MH = 115, COLUNAS = 8;
    // The grid of the flames around a boss's island: the island at the book's usual size plus this much around it.
    public static final int CM = 48, CW = Math.round(W * .88f * 1.22f / 3), CH = Math.round(H * .88f * 1.22f / 3), LG = CW + CM * 2, LH = CH + CM * 2;
    private static final int GUARDA = 14;

    // Where each cell around the island is: its place in the grid, how far from the edge (less upwards, where the fire is
    // taller) and its angle.
    public record Borda(int[] p, float[] r, float[] a) {
    }

    // cor = the picture; forma = its shape in white, half the size. cores = some colors of its blocks.
    public record Ilha(ResourceLocation cor, ResourceLocation forma, int[] cores, Borda borda) {
    }

    private record Crua(NativeImage cor, NativeImage forma, int[] cores, Borda borda) {
        void fecha() {
            cor.close();
            forma.close();
        }
    }

    private static final class Foto extends AbstractTexture {
        Foto(NativeImage im, boolean menor) {
            TextureUtil.prepareImage(getId(), menor ? 3 : 0, im.getWidth(), im.getHeight());
            im.upload(0, 0, 0, false);
            setFilter(true, menor);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
            if (menor) {
                GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            }
            im.close();
        }

        @Override
        public void load(ResourceManager rm) {
        }
    }

    private final Map<String, CompletableFuture<Crua>> vindo = new HashMap<>();
    private final Map<String, Ilha> prontas = new LinkedHashMap<>(16, .75f, true);

    private static ResourceLocation arquivo(String nome) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/ilhas/" + nome + ".png");
    }

    private static ResourceLocation registra(String nome, NativeImage im, boolean menor) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, Tela.unico("ilha_" + nome));
        Minecraft.getInstance().getTextureManager().register(id, new Foto(im, menor));
        return id;
    }

    // The island, or null while it is still being read. n = the challenger's number; the flames are only for a boss.
    public Ilha pega(String id, int n, boolean chefe) {
        return pega(id, () -> le(id, n, chefe));
    }

    // Every island small, on one sheet; its shape has the same size.
    public Ilha mini() {
        return pega("mini", Ilhas::leMini);
    }

    private Ilha pega(String id, java.util.function.Supplier<Crua> le) {
        Ilha o = prontas.get(id);
        if (o != null) {
            return o;
        }
        CompletableFuture<Crua> f = vindo.computeIfAbsent(id, k -> CompletableFuture.supplyAsync(le, Util.backgroundExecutor()));
        if (!f.isDone()) {
            return null;
        }
        Crua c = f.getNow(null);
        if (c == null) {
            return null;
        }
        vindo.remove(id);
        o = new Ilha(registra(id, c.cor, true), registra(id + "_forma", c.forma, false), c.cores, c.borda);
        prontas.put(id, o);
        Iterator<Map.Entry<String, Ilha>> i = prontas.entrySet().iterator();
        while (prontas.size() > GUARDA && i.hasNext()) {
            Map.Entry<String, Ilha> e = i.next();
            if (!e.getKey().equals("mini") && !e.getKey().equals(id)) {
                larga(e.getValue());
                i.remove();
            }
        }
        return o;
    }

    private static void larga(Ilha o) {
        Minecraft.getInstance().getTextureManager().release(o.cor);
        Minecraft.getInstance().getTextureManager().release(o.forma);
    }

    public void fecha() {
        prontas.values().forEach(Ilhas::larga);
        prontas.clear();
        vindo.values().forEach(f -> f.thenAccept(c -> {
            if (c != null) {
                c.fecha();
            }
        }));
        vindo.clear();
    }

    // ---------------------------------------------------------------- off the render thread

    private static NativeImage abre(String nome) throws IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(arquivo(nome))) {
            return NativeImage.read(in);
        }
    }

    // Color times alpha: the picture is drawn smaller than it is, and see-through pixels must not darken its edge.
    private static int vezes(int abgr) {
        int a = abgr >>> 24;
        if (a == 255 || a == 0) {
            return a == 0 ? 0 : abgr;
        }
        return a << 24 | (abgr >> 16 & 255) * a / 255 << 16 | (abgr >> 8 & 255) * a / 255 << 8 | (abgr & 255) * a / 255;
    }

    private static int sobre(int frente, int fundo) {
        int k = 255 - (frente >>> 24);
        return k == 255 ? fundo : k == 0 ? frente
                : (frente >>> 24) + (fundo >>> 24) * k / 255 << 24 | (frente >> 16 & 255) + (fundo >> 16 & 255) * k / 255 << 16
                        | (frente >> 8 & 255) + (fundo >> 8 & 255) * k / 255 << 8 | (frente & 255) + (fundo & 255) * k / 255;
    }

    private static Crua le(String id, int n, boolean chefe) {
        try (NativeImage a = abre(id + "_a"); NativeImage f = abre(id + "_f")) {
            if (a.getWidth() != W || a.getHeight() != H || f.getWidth() != W || f.getHeight() != H) {
                throw new IOException("wrong size");
            }
            // the half behind and the half in front are always painted together here: the island never covers the feet
            NativeImage cor = new NativeImage(W, H, false), forma = new NativeImage(W / 2, H / 2, false);
            int[] alfa = new int[W / 2 * (H / 2)];
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    int c = sobre(vezes(f.getPixelRGBA(x, y)), vezes(a.getPixelRGBA(x, y)));
                    cor.setPixelRGBA(x, y, c);
                    alfa[y / 2 * (W / 2) + x / 2] += c >>> 24;
                }
            }
            for (int i = 0; i < alfa.length; i++) {
                int v = alfa[i] / 4;
                forma.setPixelRGBA(i % (W / 2), i / (W / 2), v << 24 | v << 16 | v << 8 | v);
            }
            int[] cores = new int[12];
            int q = 0;
            for (int k = 0; q < 12 && k < 600; k++) {
                int c = cor.getPixelRGBA((60 + (int) (Palco.hash(k, 1, n) * 270)) * 2, (150 + (int) (Palco.hash(k, 2, n) * 110)) * 2);
                int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255;
                if (c >>> 24 > 250 && r + g + b > 120) {
                    cores[q++] = r << 16 | g << 8 | b;
                }
            }
            return new Crua(cor, forma, q == 0 ? new int[] {0x8A8494} : java.util.Arrays.copyOf(cores, q), chefe ? borda(cor) : null);
        } catch (IOException e) {
            BattlegroundsMod.LOGGER.warn("Livro dos Desafios: island {} not read ({})", id, e.toString());
            return null;
        }
    }

    private static Crua leMini() {
        try (NativeImage m = abre("mini")) {
            NativeImage cor = new NativeImage(m.getWidth(), m.getHeight(), false), forma = new NativeImage(m.getWidth(), m.getHeight(), false);
            for (int y = 0; y < m.getHeight(); y++) {
                for (int x = 0; x < m.getWidth(); x++) {
                    int c = vezes(m.getPixelRGBA(x, y)), v = c >>> 24;
                    cor.setPixelRGBA(x, y, c);
                    forma.setPixelRGBA(x, y, v << 24 | v << 16 | v << 8 | v);
                }
            }
            return new Crua(cor, forma, new int[] {m.getWidth(), m.getHeight()}, null);
        } catch (IOException e) {
            BattlegroundsMod.LOGGER.warn("Livro dos Desafios: small islands not read ({})", e.toString());
            return null;
        }
    }

    // How far each cell around the island is from it, in two passes over the grid.
    private static Borda borda(NativeImage im) {
        int n = LG * LH;
        float[] d = new float[n];
        java.util.Arrays.fill(d, 999);
        for (int y = 0; y < CH; y++) {
            for (int x = 0; x < CW; x++) {
                if (im.getPixelRGBA(x * W / CW, y * H / CH) >>> 24 > 110) {
                    d[(y + CM) * LG + x + CM] = 0;
                }
            }
        }
        for (int y = 1; y < LH - 1; y++) {
            for (int x = 1; x < LG - 1; x++) {
                int p = y * LG + x;
                d[p] = Math.min(Math.min(d[p], d[p - 1] + 1), Math.min(d[p - LG] + 1, Math.min(d[p - LG - 1], d[p - LG + 1]) + 1.41f));
            }
        }
        for (int y = LH - 2; y > 0; y--) {
            for (int x = LG - 2; x > 0; x--) {
                int p = y * LG + x;
                d[p] = Math.min(Math.min(d[p], d[p + 1] + 1), Math.min(d[p + LG] + 1, Math.min(d[p + LG + 1], d[p + LG - 1]) + 1.41f));
            }
        }
        int q = 0;
        for (float v : d) {
            q += v > 0 && v < CM ? 1 : 0;
        }
        int[] onde = new int[q];
        float[] r = new float[q], a = new float[q];
        q = 0;
        for (int p = 0; p < n; p++) {
            if (d[p] > 0 && d[p] < CM) {
                double an = Math.atan2(p / LG - LH * .52, p % LG - LG / 2.);
                onde[q] = p;
                r[q] = d[p] / (1 - .42f * (float) Math.sin(an));
                a[q++] = (float) (an / (Math.PI * 2) + .5) * 64;
            }
        }
        return new Borda(onde, r, a);
    }
}
