// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.BlockQuads;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The Decadência's blocks (shig/DecayBlocks) drawn by the card: once a tick the list of them goes there, each one a place, an hour
// and a few numbers, and the shaders do for every frame what DecayBlocks.render does block by block. The Fim do Mundo has
// thousands of them at once, and the processor could not keep up (Stark 2026-12-30). Same picture.
public final class FimBlocos {
    // one kind of block falling apart: its faces, and where each copy is
    private static final class Tipo {
        final BlockQuads.Forma forma;
        final Mesh malha;
        final boolean tinge;
        int cor = -1;
        float[] c = new float[64], d = new float[64];
        int n;

        Tipo(BlockQuads.Forma forma) {
            this.forma = forma;
            malha = forma == null || forma.tinted().length == 0 ? null : malha(forma);
            boolean algum = false;
            for (int i = 0; forma != null && i < forma.tinted().length; i++) {
                algum |= forma.tinted()[i];
            }
            tinge = algum;
        }
    }

    private static final Map<BlockState, Tipo> TIPOS = new HashMap<>();
    private static final Vals V = new Vals();
    private static final float[] LUZ = new float[6];
    private static float[] c = new float[1024], d = new float[1024], caixa = new float[1024], meio = new float[1024];
    private static Mesh cubo;
    private static int n;
    private static BlockPos o = BlockPos.ZERO;
    private static double t0;

    private FimBlocos() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    // A new list, around this place and this hour.
    public static void lista(BlockPos centro, double agora) {
        o = centro;
        t0 = agora;
        n = 0;
        for (Tipo t : TIPOS.values()) {
            t.n = 0;
        }
    }

    // The dry shell of one. faces, quebra, copia, casca: fim_casca.vsh's modo.
    public static void casca(BlockPos p, double hora, float rn, float lum, float luz, int faces, boolean quebra, boolean copia, boolean casca, float hx, float hy, float hz, float ox, float oy,
            float oz) {
        int i = n * 4;
        if (i + 4 > c.length) {
            c = Arrays.copyOf(c, i * 2);
            d = Arrays.copyOf(d, i * 2);
            caixa = Arrays.copyOf(caixa, i * 2);
            meio = Arrays.copyOf(meio, i * 2);
        }
        lugar(c, i, p, hora);
        d[i] = rn;
        d[i + 1] = lum;
        d[i + 2] = luz;
        d[i + 3] = faces + (quebra ? 64 : 0) + (copia ? 128 : 0) + (casca ? 256 : 0);
        caixa[i] = hx;
        caixa[i + 1] = hy;
        caixa[i + 2] = hz;
        meio[i] = ox;
        meio[i + 1] = oy;
        meio[i + 2] = oz;
        n++;
    }

    // Its copy. false: this kind of block has to be drawn the other way (see-through ones).
    public static boolean copia(BlockState st, BlockPos p, double hora, float rn, int luz) {
        Tipo t = TIPOS.get(st);
        if (t == null) {
            t = new Tipo(BlockQuads.forma(Minecraft.getInstance().getBlockRenderer(), st));
            TIPOS.put(st, t);
        }
        if (t.forma == null) {
            return false;
        }
        int i = t.n * 4;
        if (i + 4 > t.c.length) {
            t.c = Arrays.copyOf(t.c, i * 2);
            t.d = Arrays.copyOf(t.d, i * 2);
        }
        lugar(t.c, i, p, hora);
        t.d[i] = rn;
        t.d[i + 1] = luz & 0xFFFF;
        t.d[i + 2] = luz >> 16 & 0xFFFF;
        t.n++;
        return true;
    }

    private static void lugar(float[] q, int i, BlockPos p, double hora) {
        q[i] = p.getX() - o.getX() + .5f;
        q[i + 1] = p.getY() - o.getY() + .5f;
        q[i + 2] = p.getZ() - o.getZ() + .5f;
        q[i + 3] = (float) (hora - t0);
    }

    // The list is whole: it goes to the card at the next draw.
    public static void pronta() {
        if (cubo == null) {
            cubo = cubo();
        }
        if (n > 0) {
            manda(cubo, 6, c, n);
            manda(cubo, 7, d, n);
            manda(cubo, 8, caixa, n);
            manda(cubo, 9, meio, n);
        }
        for (Map.Entry<BlockState, Tipo> e : TIPOS.entrySet()) {
            Tipo t = e.getValue();
            if (t.malha != null && t.n > 0) {
                if (t.tinge) {
                    t.cor = BlockQuads.tint(e.getKey());
                }
                manda(t.malha, 6, t.c, t.n);
                manda(t.malha, 7, t.d, t.n);
            }
        }
    }

    private static void manda(Mesh m, int onde, float[] dado, int quantos) {
        m.each(onde, 4, dado);
        m.change(onde, quantos * 4);
    }

    // fase: the world noise's place for the camera (ShigDraw.origin).
    public static void desenha(Vec3 cam, double agora, float[] fase) {
        boolean algum = n > 0;
        for (Tipo t : TIPOS.values()) {
            algum |= t.n > 0;
        }
        if (!algum) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        int luzes = RenderSystem.getShaderTexture(2);
        // the sun of the blocks drawn by themselves, as the game has it now
        ShaderInstance jogo = GameRenderer.getRendertypeEntitySolidShader();
        if (jogo != null && jogo.LIGHT0_DIRECTION != null && jogo.LIGHT1_DIRECTION != null) {
            RenderSystem.setupShaderLights(jogo);
            for (int i = 0; i < 3; i++) {
                LUZ[i] = jogo.LIGHT0_DIRECTION.getFloatBuffer().get(i);
                LUZ[i + 3] = jogo.LIGHT1_DIRECTION.getFloatBuffer().get(i);
            }
        }
        float[] nevoa = RenderSystem.getShaderFogColor();
        V.mat("viewMatrix", new Matrix4f(RenderSystem.getModelViewMatrix())).mat("projectionMatrix", new Matrix4f(RenderSystem.getProjectionMatrix()))
                .set("uO", (float) (o.getX() - cam.x), (float) (o.getY() - cam.y), (float) (o.getZ() - cam.z)).set("uFase", fase[0], fase[1], fase[2]).set("uAgora", (float) (agora - t0))
                .set("uTreme", (float) (agora % 600)).set("uL0", LUZ[0], LUZ[1], LUZ[2]).set("uL1", LUZ[3], LUZ[4], LUZ[5]).set("uNevoa", nevoa[0], nevoa[1], nevoa[2], nevoa[3])
                .set("uNevoaD", RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd()).set("uForma", RenderSystem.getShaderFogShape() == FogShape.SPHERE ? 0 : 1);
        AbstractTexture atlas = mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
        atlas.setFilter(false, false);
        UltGl.begin();
        try {
            UltGl.texture("uLuzes", luzes);
            UltGl.texture("uAtlas", atlas.getId());
            RenderSystem.enableCull();
            for (Tipo t : TIPOS.values()) {
                if (t.malha != null && t.n > 0) {
                    V.set("uTinta", (t.cor >> 16 & 255) / 255f, (t.cor >> 8 & 255) / 255f, (t.cor & 255) / 255f);
                    UltGl.mesh("fim_bloco", t.malha, t.n, UltGl.SOLIDA, V, null);
                }
            }
            RenderSystem.disableCull();
            if (n > 0) {
                UltGl.mesh("fim_casca", cubo, n, UltGl.ALFA, V, null);
            }
        } finally {
            UltGl.end();
        }
    }

    public static void clear() {
        n = 0;
        for (Tipo t : TIPOS.values()) {
            if (t.malha != null) {
                t.malha.free();
            }
        }
        TIPOS.clear();
        if (cubo != null) {
            cubo.free();
            cubo = null;
        }
    }

    private static Mesh malha(BlockQuads.Forma f) {
        int faces = f.tinted().length;
        float[] pos = new float[faces * 12], nor = new float[faces * 12], uv = new float[faces * 8], a = new float[faces * 16];
        for (int v = 0; v < faces * 4; v++) {
            int q = v / 4;
            for (int k = 0; k < 3; k++) {
                pos[v * 3 + k] = f.at()[v * 5 + k];
                nor[v * 3 + k] = f.normal()[q * 3 + k];
            }
            uv[v * 2] = f.at()[v * 5 + 3];
            uv[v * 2 + 1] = f.at()[v * 5 + 4];
            a[v * 4] = f.tinted()[q] ? 1 : 0;
            a[v * 4 + 1] = f.light()[v] & 0xFFFF;
            a[v * 4 + 2] = f.light()[v] >>> 16;
        }
        return new Mesh(quatro(faces)).data(0, 3, pos).data(1, 3, nor).data(2, 2, uv).data(3, 4, a);
    }

    private static int[] quatro(int faces) {
        int[] ix = new int[faces * 6];
        for (int q = 0, i = 0; q < faces; q++) {
            for (int k : new int[] {0, 1, 2, 2, 3, 0}) {
                ix[i++] = q * 4 + k;
            }
        }
        return ix;
    }

    // From -1 to 1, its faces in the order of DecayBlocks.SIDES.
    private static Mesh cubo() {
        float[][] lados = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        int[][] cantos = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        float[] pos = new float[72], nor = new float[72], a = new float[96];
        int v = 0;
        for (int q = 0; q < 6; q++) {
            float[] f = lados[q], u = f[0] != 0 ? new float[] {0, 1, 0} : new float[] {1, 0, 0};
            float[] w = {f[1] * u[2] - f[2] * u[1], f[2] * u[0] - f[0] * u[2], f[0] * u[1] - f[1] * u[0]};
            for (int[] s : cantos) {
                for (int k = 0; k < 3; k++) {
                    pos[v * 3 + k] = f[k] + u[k] * s[0] + w[k] * s[1];
                    nor[v * 3 + k] = f[k];
                }
                a[v * 4] = q;
                v++;
            }
        }
        return new Mesh(quatro(6)).data(0, 3, pos).data(1, 3, nor).data(3, 4, a);
    }
}
