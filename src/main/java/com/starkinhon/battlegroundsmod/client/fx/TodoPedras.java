// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;

// Todo's stones as in the approved preview (forja/todo-remake, 2026-12-31): a piece of the ground made of little blocks with its
// corners broken off, no two the same, and his energy running in its cracks. That energy is what lets him swap with it, so it shows
// from afar which stones are his. The cracks are worked out once for each shape and kept in a small picture.
public final class TodoPedras {
    // One little block's side: which block of the grid, which way it looks. tile: its place in the shape's own picture.
    public record Face(int x, int y, int z, Direction d, int tile) {
        // the four corners, from -1 to 1
        public float[] cantos() {
            return CANTOS[d.ordinal()];
        }

        // where in the block's picture this side starts (0 to 1), c = how big a little block is
        public float u0(float c) {
            return (x + z * 2) * c % 1;
        }

        public float v0(float c) {
            return (y * c + z * .13f) % 1;
        }
    }

    // fora: the sides that can be seen while it is whole. todas: every side of every little block.
    public record Forma(int n, List<Face> fora, List<Face> todas, ResourceLocation rachas) {
    }

    // which corner of the picture goes to each corner of a side
    public static final float[] U = {0, 1, 1, 0}, V = {1, 1, 0, 0};
    private static final int SEMENTES = 6, PIXELS = 8, POR_LINHA = 16;
    private static final float[][] CANTOS = new float[6][];
    private static final Map<Integer, Forma> FORMAS = new HashMap<>();
    // not one of the types the game keeps for the end of the entities: the cracks are added over the stone, so it has to be drawn before them
    private static final RenderType PEDRA = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
    private static final RandomSource SORTE = RandomSource.create(7);

    static {
        for (Direction d : Direction.values()) {
            // across and up, so that across x up points out
            float[] n = {d.getStepX(), d.getStepY(), d.getStepZ()}, up = d.getAxis() == Direction.Axis.Y ? new float[] {0, 0, 1} : new float[] {0, 1, 0};
            float[] a = {up[1] * n[2] - up[2] * n[1], up[2] * n[0] - up[0] * n[2], up[0] * n[1] - up[1] * n[0]};
            float[] c = new float[12];
            for (int i = 0; i < 4; i++) {
                float s = U[i] * 2 - 1, t = 1 - V[i] * 2;
                for (int j = 0; j < 3; j++) {
                    c[i * 3 + j] = n[j] + a[j] * s + up[j] * t;
                }
            }
            CANTOS[d.ordinal()] = c;
        }
    }

    private TodoPedras() {
    }

    private static float ha(double n) {
        double s = Math.sin(n * 91.7 + 47.3) * 24634.6345;
        return (float) (s - Math.floor(s));
    }

    // A stone always has the same shape: semente is its entity's id.
    public static Forma forma(float tam, int semente) {
        int n = tam > 1.1f ? 4 : tam > .6f ? 3 : 2, s = Math.floorMod(semente, SEMENTES);
        return FORMAS.computeIfAbsent(n * 100 + s, k -> pronta(cria(n, s)));
    }

    // Every shape there is, worked out on another thread before the first stone: the first three on screen stopped the game (52 ms).
    static void aquece() {
        for (int n = 2; n <= 4; n++) {
            for (int s = 0; s < SEMENTES; s++) {
                int lado = n, qual = s;
                Warm.read(() -> {
                    Crua c = cria(lado, qual);
                    Warm.later(() -> {
                        if (FORMAS.containsKey(lado * 100 + qual)) {
                            // it was needed before
                            c.im.close();
                        } else {
                            FORMAS.put(lado * 100 + qual, pronta(c));
                        }
                        return true;
                    });
                });
            }
        }
    }

    // A shape whose picture is not on the graphics card yet.
    private record Crua(int n, int s, List<Face> fora, List<Face> todas, NativeImage im) {
    }

    private static Forma pronta(Crua c) {
        ResourceLocation nome = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "todo_rachas_" + c.n + "_" + c.s);
        Minecraft.getInstance().getTextureManager().register(nome, new DynamicTexture(c.im));
        return new Forma(c.n, c.fora, c.todas, nome);
    }

    private static boolean cheio(int n, double sem, int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= n || y >= n || z >= n) {
            return false;
        }
        if (n < 3) {
            return ha(sem + x * 3 + y * 5 + z * 7) > .16f;
        }
        double k = 0;
        for (int q : new int[] {x, y, z}) {
            double e = Math.abs((q + .5) / n * 2 - 1);
            k += e * e * e;
        }
        return k < 1.05 + (ha(sem * 3.3 + x * 1.7 + y * 4.1 + z * 9.7) - .5) * .95;
    }

    private static Crua cria(int n, int s) {
        double sem = 3.17 * s + 40;
        List<Face> fora = new ArrayList<>(), todas = new ArrayList<>();
        for (int x = 0; x < n; x++) {
            for (int y = 0; y < n; y++) {
                for (int z = 0; z < n; z++) {
                    if (!cheio(n, sem, x, y, z)) {
                        continue;
                    }
                    for (Direction d : Direction.values()) {
                        Face f = new Face(x, y, z, d, fora.size());
                        todas.add(f);
                        if (!cheio(n, sem, x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()) && fora.size() < POR_LINHA * POR_LINHA) {
                            fora.add(f);
                        }
                    }
                }
            }
        }
        return new Crua(n, s, fora, todas, rachas(n, s, fora));
    }

    // The cracks: thin lines where a noise in the stone's own space crosses zero, with a glow that dies off round them.
    private static NativeImage rachas(int n, int s, List<Face> fora) {
        int lado = POR_LINHA * PIXELS;
        NativeImage im = new NativeImage(lado, lado, true);
        ImprovedNoise ruido = new ImprovedNoise(new LegacyRandomSource(9001 + s * 31L));
        float c = PIXELS / 24f, meio = n * c / 2;
        for (Face f : fora) {
            float[] v = f.cantos();
            for (int i = 0; i < PIXELS; i++) {
                for (int j = 0; j < PIXELS; j++) {
                    float a = (i + .5f) / PIXELS, b = (j + .5f) / PIXELS;
                    float[] q = new float[3];
                    int[] g = {f.x, f.y, f.z};
                    for (int k = 0; k < 3; k++) {
                        // corners 3 (0, 0), 2 (1, 0) and 0 (0, 1) of the picture
                        float p = v[9 + k] + (v[6 + k] - v[9 + k]) * a + (v[k] - v[9 + k]) * b;
                        q[k] = (float) (Math.floor(((g[k] + .5f + p * .5f) * c - meio) * 24) + .5) / 24;
                    }
                    double r = Math.abs(ruido.noise(q[0] * 1.55 + 5, q[1] * 1.55, q[2] * 1.55) + .22 * ruido.noise(q[0] * 4.6, q[1] * 4.6 + 9, q[2] * 4.6));
                    float z = Mth.clamp((float) (ruido.noise(q[0] * 1.1 + 31, q[1] * 1.1, q[2] * 1.1) + .30) / .30f, 0, 1);
                    float l = 1 - Mth.clamp(((float) r - .012f) / .045f, 0, 1), h = (float) Math.exp(-r * 11);
                    l *= l * (3 - 2 * l) * z;
                    h *= z * .42f;
                    int red = Math.round(255 * Math.min(1, l * .62f + h * .02f)), green = Math.round(255 * Math.min(1, l * .95f + h * .55f)), blue = Math.round(255 * Math.min(1, l + h * .85f));
                    im.setPixelRGBA(f.tile % POR_LINHA * PIXELS + i, f.tile / POR_LINHA * PIXELS + j, 0xFF000000 | blue << 16 | green << 8 | red);
                }
            }
        }
        return im;
    }

    // The picture of each side of a block.
    public static TextureAtlasSprite[] lados(BlockState b) {
        BakedModel m = Minecraft.getInstance().getBlockRenderer().getBlockModel(b);
        TextureAtlasSprite[] s = new TextureAtlasSprite[6];
        for (Direction d : Direction.values()) {
            SORTE.setSeed(42);
            List<BakedQuad> q = m.getQuads(b, d, SORTE);
            s[d.ordinal()] = q.isEmpty() ? m.getParticleIcon() : q.get(0).getSprite();
        }
        return s;
    }

    // Whole, its middle at the pose's origin. veia: how lit its cracks are, up to about 1.2.
    public static void desenha(BlockState b, float tam, int semente, float veia, PoseStack pose, MultiBufferSource buffer, int luz) {
        Forma f = forma(tam, semente);
        TextureAtlasSprite[] s = lados(b);
        float lado = tam * .9f, c = lado / f.n(), c2 = Math.min(c, .99f);
        PoseStack.Pose p = pose.last();
        VertexConsumer v = buffer.getBuffer(PEDRA);
        for (Face q : f.fora()) {
            TextureAtlasSprite x = s[q.d.ordinal()];
            float u0 = q.u0(c) * (1 - c2), v0 = q.v0(c) * (1 - c2);
            canto(v, p, q, c, lado, 1, i -> x.getU(u0 + U[i] * c2), i -> x.getV(v0 + V[i] * c2), 255, luz);
        }
        int forte = Math.round(255 * Mth.clamp(veia, 0, 1));
        if (forte > 4) {
            VertexConsumer e = buffer.getBuffer(RenderType.eyes(f.rachas()));
            for (Face q : f.fora()) {
                float a = q.tile % POR_LINHA, d = q.tile / POR_LINHA;
                canto(e, p, q, c, lado, 1.003f, i -> (a + .02f + U[i] * .96f) / POR_LINHA, i -> (d + .02f + V[i] * .96f) / POR_LINHA, forte, 0xF000F0);
            }
        }
    }

    private interface Onde {
        float em(int canto);
    }

    private static void canto(VertexConsumer v, PoseStack.Pose p, Face q, float c, float lado, float gorda, Onde u, Onde w, int claro, int luz) {
        float[] k = q.cantos();
        for (int i = 0; i < 4; i++) {
            float x = ((q.x + .5f) * c - lado / 2 + k[i * 3] * c / 2) * gorda, y = ((q.y + .5f) * c - lado / 2 + k[i * 3 + 1] * c / 2) * gorda, z = ((q.z + .5f) * c - lado / 2 + k[i * 3 + 2] * c / 2) * gorda;
            v.addVertex(p, x, y, z).setColor(claro, claro, claro, 255).setUv(u.em(i), w.em(i)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, q.d.getStepX(), q.d.getStepY(), q.d.getStepZ());
        }
    }
}
